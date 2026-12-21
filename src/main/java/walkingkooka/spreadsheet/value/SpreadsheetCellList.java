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
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * An {@link walkingkooka.collect.list.ImmutableList} that may contain nullable {@link SpreadsheetCell}.
 */
public final class SpreadsheetCellList extends AbstractList<SpreadsheetCell>
    implements ImmutableListDefaults<SpreadsheetCellList, SpreadsheetCell>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    HasSpreadsheetCellValueKind,
    JsonNodeMarshallable<JsonNodeMarshallContext> {

    /**
     * Empty singleton
     */
    public final static SpreadsheetCellList EMPTY = new SpreadsheetCellList(Lists.empty());

    // @VisibleForTesting
    SpreadsheetCellList(final List<SpreadsheetCell> values) {
        super();
        this.values = values;
    }

    @Override
    public SpreadsheetCell get(final int index) {
        return this.values.get(index);
    }

    @Override
    public int size() {
        return this.values.size();
    }

    private final List<SpreadsheetCell> values;

    @Override
    public SpreadsheetCellList setElements(final Collection<SpreadsheetCell> elements) {
        return (SpreadsheetCellList)
            this.setElementsMaybeCreate(
                elements,
                (final Collection<SpreadsheetCell> maybe) -> maybe instanceof SpreadsheetCellList,
                this::elementCheck,
                this::replaceValues
            );
    }

    @Override
    public SpreadsheetCellList subList(final int from,
                                       final int to) {
        return (SpreadsheetCellList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceValues(
                    this.values.subList(
                        from,
                        to
                    )
                )
            );
    }

    private SpreadsheetCellList replaceValues(final List<SpreadsheetCell> spreadsheetCells) {
        return spreadsheetCells.isEmpty() ?
            EMPTY :
            new SpreadsheetCellList(spreadsheetCells);
    }

    @Override
    public void elementCheck(final SpreadsheetCell spreadsheetCell) {
        // allow nulls
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.CELL;
    }

    // json.............................................................................................................

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellList.class),
            SpreadsheetCellList::unmarshall,
            SpreadsheetCellList::marshall,
            SpreadsheetCellList.class
        );
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return context.marshallCollection(this);
    }

    static SpreadsheetCellList unmarshall(final JsonNode node,
                                          final JsonNodeUnmarshallContext context) {
        return EMPTY.setElements(
            context.unmarshallList(
                node,
                SpreadsheetCell.class
            )
        );
    }

    // fromDelimiterStringList..........................................................................................

    public static SpreadsheetCellList fromDelimiterStringList(final DelimiterStringList<?> delimiterStringList) {
        Objects.requireNonNull(delimiterStringList, "delimiterStringList");

        final DelimiterSeparatedValuesKind<?> kind = delimiterStringList.delimiterSeparatedValuesKind();

        return EMPTY.setElements(
            delimiterStringList.stream()
                .map(
                    (final String string) -> CharSequences.isNullOrEmpty(string) ?
                        null :
                        SpreadsheetCell.fromDelimiterStringList(
                            kind.parse(string)
                        )
                ).collect(Collectors.toList())
        );
    }
    
    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        final T list = (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        (final SpreadsheetCell spreadsheetCell) -> null == spreadsheetCell ?
                            "" :
                            spreadsheetCell.toDelimiterStringList(delimiterSeparatedValuesKind)
                                .text()
                    ).collect(Collectors.toList())
            );

        // each SpreadsheetCell per line
        return list.setAllLineBreaks();
    }
}
