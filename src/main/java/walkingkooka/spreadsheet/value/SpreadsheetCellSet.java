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

import walkingkooka.collect.iterator.Iterators;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.set.ImmutableSortedSetDefaults;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.net.HasUrlFragment;
import walkingkooka.net.UrlFragment;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonObject;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractSet;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.stream.Collectors;

/**
 * An immutable {@link Set} of unique {@link SpreadsheetCell}, with the {@link walkingkooka.spreadsheet.reference.SpreadsheetReferenceKind}
 * ignored.
 */
public final class SpreadsheetCellSet extends AbstractSet<SpreadsheetCell> implements ImmutableSortedSetDefaults<SpreadsheetCellSet, SpreadsheetCell>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    HasSpreadsheetCellValueKind,
    HasUrlFragment,
    JsonNodeMarshallable<JsonNodeMarshallContext>,
    TreePrintable {

    public static SpreadsheetCellSet fromDelimiterStringList(final DelimiterStringList<?> delimiterStringList) {
        Objects.requireNonNull(delimiterStringList, "delimiterStringList");

        final DelimiterSeparatedValuesKind<?> kind = delimiterStringList.delimiterSeparatedValuesKind();

        return EMPTY.setElements(
            delimiterStringList.stream()
                .map(
                    (final String string) -> SpreadsheetCell.fromDelimiterStringList(
                        kind.parse(string)
                    )
                ).collect(Collectors.toList())
        );
    }

    /**
     * Empty constant
     */
    public final static SpreadsheetCellSet EMPTY = new SpreadsheetCellSet(SortedSets.empty());

    private static SpreadsheetCellSet withCopy(final SortedSet<SpreadsheetCell> cells) {
        return cells.isEmpty() ?
            EMPTY :
            new SpreadsheetCellSet(cells);
    }

    // @VisibleForTesting
    private SpreadsheetCellSet(final SortedSet<SpreadsheetCell> cells) {
        super();
        this.cells = cells;
    }

    /**
     * Creates a {@link SpreadsheetCellReferenceToMap} with the {@link SpreadsheetCell} present, using the
     * {@link SpreadsheetCellValueKind} to extract the value.
     */
    SpreadsheetCellReferenceToMap<?> map(final SpreadsheetCellValueKind kind) {
        final Map<SpreadsheetCellReference, Object> cellToValue = SpreadsheetSelectionMaps.cell();

        for(final SpreadsheetCell spreadsheetCell : this) {
            final Object value;

            switch (kind) {
                case CELL:
                    value = spreadsheetCell;
                    break;
                case CURRENCY:
                    value = spreadsheetCell.currency();
                    break;
                case CURRENCY_EXCHANGE_RATER:
                    value = spreadsheetCell.currencyExchangeRater();
                    break;
                case DATE_TIME_SYMBOLS:
                    value = spreadsheetCell.dateTimeSymbols();
                    break;
                case DECIMAL_NUMBER_SYMBOLS:
                    value = spreadsheetCell.decimalNumberSymbols();
                    break;
                case FORMATTER:
                    value = spreadsheetCell.formatter();
                    break;
                case FORMULA:
                    value = spreadsheetCell.formula()
                        .clearNotText();
                    break;
                case LOCALE:
                    value = spreadsheetCell.locale();
                    break;
                case OUTPUT:
                    value = spreadsheetCell.output();
                    break;
                case PARSER:
                    value = spreadsheetCell.parser();
                    break;
                case STYLE:
                    value = spreadsheetCell.style();
                    break;
                case VALIDATOR:
                    value = spreadsheetCell.validator();
                    break;
                case VALUE:
                    value = spreadsheetCell.formula()
                        .value();
                    break;
                case VALUE_TYPE:
                    value = spreadsheetCell.valueType();
                    break;
                default:
                    value = null;
                    break;
            }

            cellToValue.put(
                spreadsheetCell.reference(),
                value
            );
        }

        return kind.map(cellToValue);
    }

    // ImmutableSortedSetDefaults.......................................................................................

    @Override
    public Iterator<SpreadsheetCell> iterator() {
        return Iterators.readOnly(this.cells.iterator());
    }

    @Override
    public int size() {
        return this.cells.size();
    }

    @Override
    public Comparator<? super SpreadsheetCell> comparator() {
        return COMPARATOR;
    }

    private final static Comparator<SpreadsheetCell> COMPARATOR = SpreadsheetCell.REFERENCE_COMPARATOR;

    @Override
    public SpreadsheetCellSet subSet(final SpreadsheetCell from,
                                     final SpreadsheetCell to) {
        return withCopy(
            this.cells.subSet(
                from,
                to
            )
        );
    }

    @Override
    public SpreadsheetCellSet headSet(final SpreadsheetCell cell) {
        return withCopy(
            this.cells.headSet(cell)
        );
    }

    @Override
    public SpreadsheetCellSet tailSet(final SpreadsheetCell cell) {
        return withCopy(
            this.cells.tailSet(cell)
        );
    }

    @Override
    public SpreadsheetCell first() {
        return this.cells.first();
    }

    @Override
    public SpreadsheetCell last() {
        return this.cells.last();
    }

    @Override
    public SpreadsheetCellSet setElements(final Collection<SpreadsheetCell> cells) {
        final SpreadsheetCellSet spreadsheetCellSet;

        if (cells.isEmpty()) {
            spreadsheetCellSet = EMPTY;
        } else {
            if (cells instanceof SpreadsheetCellSet) {
                spreadsheetCellSet = (SpreadsheetCellSet) cells;
            } else {
                final TreeSet<SpreadsheetCell> copy = new TreeSet<>(COMPARATOR);
                for (final SpreadsheetCell cell : cells) {
                    this.elementCheck(cell);
                    copy.add(cell);
                }

                spreadsheetCellSet = this.cells.equals(copy) ?
                    this :
                    withCopy(copy);
            }
        }

        return spreadsheetCellSet;
    }

    @Override
    public void elementCheck(final SpreadsheetCell cell) {
        Objects.requireNonNull(cell, "cell");
    }

    @Override
    public SortedSet<SpreadsheetCell> toSet() {
        return new TreeSet<>(this);
    }

    private final SortedSet<SpreadsheetCell> cells;

    // json.............................................................................................................

    static SpreadsheetCellSet unmarshall(final JsonNode jsonNode,
                                         final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");
        
        final SortedSet<SpreadsheetCell> cells = SortedSets.tree(COMPARATOR);

        unmarshallCollection(
            jsonNode,
            context,
            cells::add
        );

        return withCopy(cells);
    }

    static void unmarshallCollection(final JsonNode jsonNode,
                                     final JsonNodeUnmarshallContext context,
                                     final Consumer<SpreadsheetCell> builder) {
        for (final JsonNode cell : jsonNode.children()) {
            final SpreadsheetCell spreadsheetCell = context.unmarshall(
                JsonNode.object()
                    .set(
                        cell.name(),
                        cell
                    ),
                SpreadsheetCell.class
            );

            builder.accept(
                spreadsheetCell
            );
        }
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        return marshallCollection(
            this,
            context
        );
    }

    static JsonNode marshallCollection(final Collection<SpreadsheetCell> cells,
                                       final JsonNodeMarshallContext context) {
        final List<JsonNode> children = Lists.array();

        for (final SpreadsheetCell cell : cells) {
            final JsonObject json = context.marshall(cell)
                .objectOrFail();
            children.add(
                json.children()
                    .get(0)
            );
        }

        return JsonNode.object()
            .setChildren(children);
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellSet.class),
            SpreadsheetCellSet::unmarshall,
            SpreadsheetCellSet::marshall,
            SpreadsheetCellSet.class
        );
    }

    // HasUrlFragment...................................................................................................

    /**
     * The {@link UrlFragment} will contain the cells within this set marshalled to JSON.
     */
    @Override
    public UrlFragment urlFragment() {
        return UrlFragment.with(
            this.marshall(
                JsonNodeMarshallContexts.basic()
            ).toString()
        );
    }

    // TreePrintable....................................................................................................

    @Override
    public void printTree(final IndentingPrinter printer) {
        for (final SpreadsheetCell cell : this) {
            TreePrintable.printTreeOrToString(
                cell,
                printer
            );
            printer.lineStart();
        }
    }

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        (final SpreadsheetCell spreadsheetCell) -> spreadsheetCell.toDelimiterStringList(delimiterSeparatedValuesKind)
                            .text()
                    ).collect(Collectors.toList())
            );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.CELL;
    }
}
