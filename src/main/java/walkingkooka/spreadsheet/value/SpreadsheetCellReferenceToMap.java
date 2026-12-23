/*
 * Copyright 2019 Miroslav Pokorny (github.com/mP1)
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package walkingkooka.spreadsheet.value;

import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.DelimiterStringListBuilder;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.set.Sets;
import walkingkooka.net.HasUrlFragment;
import walkingkooka.net.UrlFragment;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetRowReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link SpreadsheetCell} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
abstract public class SpreadsheetCellReferenceToMap<T> extends AbstractMap<SpreadsheetCellReference, T>
    implements HasUrlFragment,
    HasSpreadsheetCellValueKind,
    JsonNodeMarshallable<JsonNodeMarshallContext> {

    static <T> Map<SpreadsheetCellReference, T> copy(final Map<SpreadsheetCellReference, T> cellReferenceToValue,
                                                     final SpreadsheetCellValueKind spreadsheetCellValueKind) {
        Objects.requireNonNull(cellReferenceToValue, "map");

        final Map<SpreadsheetCellReference, T> copy = SpreadsheetSelectionMaps.cell();
        for (final Entry<SpreadsheetCellReference, T> referenceAndValue : cellReferenceToValue.entrySet()) {
            copy.put(
                referenceAndValue.getKey()
                    .toRelative(),
                (T) spreadsheetCellValueKind.checkMapValue(
                    Objects.requireNonNull(
                        referenceAndValue.getValue(),
                        "null included"
                    )
                )
            );
        }
        return copy;
    }

    SpreadsheetCellReferenceToMap(final Map<SpreadsheetCellReference, T> cellReferenceToValue) {
        this.cellReferenceToValue = cellReferenceToValue;
    }

    /**
     * Builds a {@link DelimiterStringList} selected by the given {@link DelimiterSeparatedValuesKind}. For non {@link SpreadsheetCell}
     * values, a row will hold all values, with empty trailing columns deleted.
     */
    final <DSL extends DelimiterStringList<DSL>> DSL toDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                           final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind) {
        final DelimiterStringListBuilder<DSL> builder = delimiterSeparatedValuesKind.builder();

        final SpreadsheetColumnRangeReference columnRange = spreadsheetCellRangeReference.columnRange();

        final SpreadsheetCellValueKind spreadsheetCellValueKind = this.spreadsheetCellValueKind();

        SpreadsheetRowValueList<String> rowValueList = null;

        for (final Entry<SpreadsheetCellReference, T> cellReferenceAndValue : this.entrySet()) {
            final SpreadsheetCellReference cellReference = cellReferenceAndValue.getKey();
            final SpreadsheetColumnReference columnReference = cellReference.column();
            final SpreadsheetRowReference rowReference = cellReference.row();
            final T value = cellReferenceAndValue.getValue();

            if (null == rowValueList) {
                // insert empty rows
                emptyRows(
                    builder,
                    rowReference.value() -
                        spreadsheetCellRangeReference.begin()
                            .row()
                            .value()
                );

                // save first non empty row
                rowValueList = SpreadsheetRowValueList.with(
                    columnRange.setRowRange(
                        rowReference.toRowRange()
                    )
                );
                rowValueList.setColumn(
                    columnReference,
                    spreadsheetCellValueKind.mapValueToDelimiterStringListElement(
                        value,
                        delimiterSeparatedValuesKind
                    )
                );
                continue;
            }

            // check if $cellReference belongs to $rowValueList
            final SpreadsheetRowReference rowValueListRow = rowValueList.row();
            if (rowReference.equalsIgnoreReferenceKind(rowValueListRow)) {
                rowValueList.setColumn(
                    columnReference,
                    spreadsheetCellValueKind.mapValueToDelimiterStringListElement(
                        value,
                        delimiterSeparatedValuesKind
                    )
                );
                continue;
            }

            // convert $rowValueList to DelimiterStringList
            final DSL rowDelimiterSeparatedList = (DSL) delimiterSeparatedValuesKind.empty()
                .setElements(
                    rowValueList.removeTrailingNulls()
                        .stream()
                        .map(
                            (final String string) -> CharSequences.isNullOrEmpty(string) ?
                                "" :
                                string
                        ).collect(Collectors.toList())
                );

            builder.token(
                rowDelimiterSeparatedList.text()
            );

            // must be different row, insert empty rows
            emptyRows(
                builder,
                rowReference.value() - rowValueListRow.value() - 1
            );

            // start new empty row
            rowValueList = SpreadsheetRowValueList.with(
                columnRange.setRowRange(
                    rowReference.toRowRange()
                )
            );

            // add new value
            rowValueList.setColumn(
                columnReference,
                spreadsheetCellValueKind.mapValueToDelimiterStringListElement(
                    value,
                    delimiterSeparatedValuesKind
                )
            );
        }

        // might have unsaved row
        // convert $rowValueList to DelimiterStringList
        final DSL rowDelimiterSeparatedList = (DSL) delimiterSeparatedValuesKind.empty()
            .setElements(
                rowValueList.removeTrailingNulls()
                    .stream()
                    .map(
                        (final String string) -> CharSequences.isNullOrEmpty(string) ?
                            "" :
                            string
                    ).collect(Collectors.toList())
            );

        builder.token(
            rowDelimiterSeparatedList.text()
        );

        final DSL all = (DSL) builder.build()
            .removeTrailingNullOrEmptyStrings();
        return all.setAllLineBreaks();
    }

    private void emptyRows(final DelimiterStringListBuilder<?> builder,
                           final int count) {
        for (int i = 0; i < count; i++) {
            builder.token("");
        }
    }

    // Map..............................................................................................................

    @Override
    public final int size() {
        return this.cellReferenceToValue.size();
    }

    @Override
    public final T get(final Object key) {
        return key instanceof SpreadsheetCellReference ?
            this.cellReferenceToValue.get(key) :
            null;
    }

    @Override
    public final boolean containsKey(final Object key) {
        return null != this.get(key);
    }

    private final Map<SpreadsheetCellReference, T> cellReferenceToValue;

    @Override
    public final Set<Entry<SpreadsheetCellReference, T>> entrySet() {
        if (null == this.entries) {
            this.entries = Sets.readOnly(
                this.cellReferenceToValue.entrySet()
            );
        }
        return this.entries;
    }

    private Set<Entry<SpreadsheetCellReference, T>> entries;

    /**
     * Would be setter that returns an instance of this class with the given {@link Map}.
     */
    public abstract SpreadsheetCellReferenceToMap<T> setMap(final Map<SpreadsheetCellReference, T> map);

    // Json.............................................................................................................

    @Override
    public final JsonNode marshall(final JsonNodeMarshallContext context) {
        final JsonNode jsonNode;

        if (this instanceof SpreadsheetCellReferenceToSpreadsheetCellMap) {
            jsonNode = SpreadsheetCellSet.marshallCollection(
                ((SpreadsheetCellReferenceToSpreadsheetCellMap) this).values(),
                context
            );
        } else {

            final List<JsonNode> children = Lists.array();

            for (final Entry<SpreadsheetCellReference, T> cellAndValue : this.entrySet()) {
                children.add(
                    this.marshallValue(
                        cellAndValue.getValue(),
                        context
                    ).setName(
                        JsonPropertyName.with(
                            cellAndValue.getKey()
                                .toString()
                        )
                    )
                );
            }

            jsonNode = JsonNode.object()
                .setChildren(children);
        }

        return jsonNode;
    }

    abstract JsonNode marshallValue(final T value,
                                    final JsonNodeMarshallContext context);

    static <T> Map<SpreadsheetCellReference, T> unmarshallMap(final JsonNode jsonNode,
                                                              final Function<JsonNode, T> valueUnmarshaller,
                                                              final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        final Map<SpreadsheetCellReference, T> cellToValue = SpreadsheetSelectionMaps.cell();

        for (final JsonNode cell : jsonNode.children()) {
            cellToValue.put(
                SpreadsheetSelection.parseCell(
                    cell.name()
                        .value()
                ),
                valueUnmarshaller.apply(cell)
            );
        }

        return cellToValue;
    }

    // HasUrlFragment...................................................................................................

    /**
     * The {@link UrlFragment} will contain the cells within this set marshalled to JSON.
     */
    @Override
    public final UrlFragment urlFragment() {
        return UrlFragment.with(
            this.marshall(
                JsonNodeMarshallContexts.basic()
            ).toString()
        );
    }
}
