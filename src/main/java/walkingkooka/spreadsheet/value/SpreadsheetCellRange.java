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

import walkingkooka.CanBeEmpty;
import walkingkooka.Cast;
import walkingkooka.HasValue;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.spreadsheet.compare.SpreadsheetComparatorContext;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetColumnOrRowSpreadsheetComparatorNamesList;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetColumnOrRowSpreadsheetComparators;
import walkingkooka.spreadsheet.reference.CanReplaceReferences;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnOrRowReferenceKind;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnOrRowReferenceOrRange;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellSet;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonObject;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.MissingPropertyJsonNodeException;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A container for cells within a {@link SpreadsheetCellRangeReference}.
 */
public final class SpreadsheetCellRange implements CanBeEmpty,
    HasSpreadsheetCellValueKind,
    HasValue<Map<SpreadsheetCellReference, Object>>,
    JsonNodeMarshallable<JsonNodeMarshallContext>,
    TreePrintable {

    public final static SpreadsheetCellRange EMPTY = new SpreadsheetCellRange(
        SpreadsheetCellRangeReference.ALL_CELLS,
        SpreadsheetCellValueKind.CELL,
        SpreadsheetCellSet.EMPTY, // no cells
        null // values
    );

    // @VisibleForTesting
    SpreadsheetCellRange(final SpreadsheetCellRangeReference range,
                         final SpreadsheetCellValueKind spreadsheetCellValueKind,
                         final Set<SpreadsheetCell> cells,
                         final Map<SpreadsheetCellReference, Object> value) {
        this.range = range;

        this.spreadsheetCellValueKind = spreadsheetCellValueKind;

        this.cells = cells;
        this.value = value;
    }

    // range............................................................................................................

    public SpreadsheetCellRangeReference range() {
        return this.range;
    }

    public SpreadsheetCellRange setRange(final SpreadsheetCellRangeReference range) {
        final SpreadsheetCellRange spreadsheetCellRange;

        if (this.range.equals(range)) {
            spreadsheetCellRange = this;
        } else {
            Objects.requireNonNull(range, "range");

            Set<SpreadsheetCell> cells = this.cells;
            Map<SpreadsheetCellReference, Object> value = this.value;

            if (false == range.containsAll(this.range)) {
                if (null != cells) {
                    cells = SpreadsheetCellSet.EMPTY.setElements(
                        cells.stream()
                            .filter(
                                (SpreadsheetCell spreadsheetCell) -> range.testCell(spreadsheetCell.reference())
                            ).collect(Collectors.toList())
                    );
                    value = null;
                } else {
                    value = Maps.sorted(SpreadsheetSelection.IGNORES_REFERENCE_KIND_COMPARATOR);

                    for (final Entry<SpreadsheetCellReference, Object> cellAndValue : this.value.entrySet()) {
                        final SpreadsheetCellReference spreadsheetCellReference = cellAndValue.getKey();

                        if (range.testCell(spreadsheetCellReference)) {
                            value.put(
                                spreadsheetCellReference,
                                cellAndValue.getValue()
                            );
                        }
                    }

                    cells = null;
                }
            }

            return new SpreadsheetCellRange(
                range,
                this.spreadsheetCellValueKind,
                cells,
                value
            );
        }

        return spreadsheetCellRange;
    }

    // cells............................................................................................................

    private final SpreadsheetCellRangeReference range;

    public Set<SpreadsheetCell> cells() {
        Set<SpreadsheetCell> cells = this.cells;

        if (null == cells) {
            // recreate #cells from #value
            final SpreadsheetCellValueKind kind = this.spreadsheetCellValueKind;

            cells = SortedSets.tree(SpreadsheetCell.REFERENCE_COMPARATOR);

            for (final Entry<SpreadsheetCellReference, Object> cellAndValue : this.value.entrySet()) {
                cells.add(
                    kind.spreadsheetCell(
                        cellAndValue.getKey(),
                        cellAndValue.getValue()
                    )
                );
            }

            this.cells = SpreadsheetCellSet.EMPTY.setElements(cells);
        }

        return this.cells;
    }

    public SpreadsheetCellRange setCells(final Set<SpreadsheetCell> cells) {
        Objects.requireNonNull(cells, "cells");

        final SpreadsheetCellSet copy = SpreadsheetCellSet.EMPTY.setElements(
            cells.stream()
                .filter(
                    (final SpreadsheetCell spreadsheetCell) -> this.range.testCell(spreadsheetCell.reference())
                ).collect(Collectors.toList())
        );

        return this.cells.equals(copy) ?
            this :
            new SpreadsheetCellRange(
                this.range,
                this.spreadsheetCellValueKind,
                copy,
                null // recreate value later
            );
    }

    private Set<SpreadsheetCell> cells;

    // HasValue.........................................................................................................

    @Override
    public Map<SpreadsheetCellReference, Object> value() {
        if (null == this.value) {
            this.value = this.filterCells(this.spreadsheetCellValueKind);
        }

        return this.value;
    }

    /**
     * Assumes {@link #cells()} is not null and filters each and every {@link SpreadsheetCell} using {@link }
     */
    private Map<SpreadsheetCellReference, Object> filterCells(final SpreadsheetCellValueKind kind) {
        final Map<SpreadsheetCellReference, Object> value = Maps.sorted(SpreadsheetSelection.IGNORES_REFERENCE_KIND_COMPARATOR);

        for (final SpreadsheetCell cell : this.cells) {
            value.put(
                cell.reference(),
                kind.cellValue(cell)
            );
        }

        return value;
    }

    public SpreadsheetCellRange setValue(final Map<SpreadsheetCellReference, Object> value) {
        Objects.requireNonNull(value, "value");

        final SpreadsheetCellValueKind kind = this.spreadsheetCellValueKind;

        final Map<SpreadsheetCellReference, Object> copy = Maps.sorted(SpreadsheetSelection.IGNORES_REFERENCE_KIND_COMPARATOR);

        for (final Entry<SpreadsheetCellReference, Object> cellAndValue : value.entrySet()) {
            final SpreadsheetCellReference cell = cellAndValue.getKey()
                .toRelative();

            final Object cellValue = cellAndValue.getValue();
            kind.checkMapValue(cellValue);

            copy.put(
                cell,
                cellValue
            );
        }

        return copy.equals(this.value()) ?
            this :
            new SpreadsheetCellRange(
                this.range,
                kind,
                null, // cells
                copy
            );
    }

    private Map<SpreadsheetCellReference, Object> value;

    // move.............................................................................................................

    /**
     * Moves all the values from this range to the new given {@link SpreadsheetCellRangeReference}.
     * This will be used by a PASTE from the clipboard to a new range. The target could be smaller and the extra
     * cells will be clipped and lost.
     */
    public SpreadsheetCellRange move(final SpreadsheetCellRangeReference range) {
        Objects.requireNonNull(range, "range");
        this.requireCellOrFail("MOVE");

        return this.range.equalsIgnoreReferenceKind(range) ?
            this.setRange(range) :
            this.move0(
                range,
                this.range.replaceReferencesMapper(range)
                    .orElse(CanReplaceReferences.NULL_REPLACE_REFERENCE_MAPPER)
            );
    }

    private SpreadsheetCellRange move0(final SpreadsheetCellRangeReference to,
                                       final Function<SpreadsheetCellReference, Optional<SpreadsheetCellReference>> mapper) {
        final Set<SpreadsheetCell> movedCells = SortedSets.tree(SpreadsheetCell.REFERENCE_COMPARATOR);

        for (final SpreadsheetCell cell : this.cells) {
            final Optional<SpreadsheetCellReference> maybeMoved = mapper.apply(cell.reference());

            // destination could be out of bounds, ignore those.
            if (maybeMoved.isPresent()) {
                final SpreadsheetCellReference moved = maybeMoved.get();

                // destination range could be smaller, ignore values outside
                if (to.testCell(moved)) {
                    movedCells.add(
                        cell.replaceReferences(mapper)
                    );
                }
            }
        }

        return new SpreadsheetCellRange(
            to,
            this.spreadsheetCellValueKind,
            movedCells,
            null // recreate value later
        );
    }

    // sort.............................................................................................................

    /**
     * Uses the provided {@link SpreadsheetColumnOrRowSpreadsheetComparators} to sort the selected columns or rows.
     * The {@link BiConsumer} will receive all cells that were moved by the sort. Moved cells will lose their value
     * and will need to be re-evaluated.
     */
    public SpreadsheetCellRange sort(final List<SpreadsheetColumnOrRowSpreadsheetComparators> comparators,
                                     final BiConsumer<SpreadsheetCell, SpreadsheetCell> movedCells,
                                     final SpreadsheetComparatorContext context) {
        Objects.requireNonNull(comparators, "comparators");
        Objects.requireNonNull(movedCells, "movedCells");
        Objects.requireNonNull(context, "context");

        this.requireCellOrFail("SORT");

        return this.sort0(
            SpreadsheetColumnOrRowSpreadsheetComparators.list(comparators),
            movedCells,
            context
        );
    }

    private SpreadsheetCellRange sort0(final List<SpreadsheetColumnOrRowSpreadsheetComparators> comparators,
                                       final BiConsumer<SpreadsheetCell, SpreadsheetCell> movedCellsConsumer,
                                       final SpreadsheetComparatorContext context) {
        final SpreadsheetColumnOrRowReferenceKind widthKind = comparators.get(0)
            .columnOrRow()
            .columnOrRowReferenceKind();

        final SpreadsheetCellRangeReference cellRange = this.range();
        cellRange.comparatorNamesBoundsCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                comparators.stream()
                    .map(SpreadsheetColumnOrRowSpreadsheetComparators::toSpreadsheetColumnOrRowSpreadsheetComparatorNames)
                    .collect(Collectors.toList())
            )
        );

        final SpreadsheetCellReference home = cellRange.toCell();
        final int base = widthKind.value(home);

        final int width = widthKind.length(cellRange);

        final SpreadsheetColumnOrRowReferenceKind heightKind = widthKind.flip();

        final Map<SpreadsheetSelection, SpreadsheetCellRangeSortList> yToCells = Maps.sorted();

        // when sorting columns this will hold rows of cells
        // when sorting rows this will hold columns of cells
        // this allows the comparator to loop thru the cells when the first column/row is equal
        final List<SpreadsheetCellRangeSortList> allCells = Lists.array(); // this will the list that is sorted.

        for (final SpreadsheetCell cell : this.cells) {
            final SpreadsheetColumnOrRowReferenceOrRange y = heightKind.columnOrRow(
                cell.reference()
            );
            SpreadsheetCellRangeSortList cells = yToCells.get(y);
            if (null == cells) {
                cells = SpreadsheetCellRangeSortList.with(
                    y,
                    width
                );
                yToCells.put(
                    y,
                    cells
                );
                allCells.add(cells);
            }

            final SpreadsheetSelection x = widthKind.columnOrRow(
                cell.reference()
            );

            cells.set(
                widthKind.value(x) - base,
                cell
            );
        }

        // sort $rows
        allCells.sort(
            SpreadsheetCellRangeComparator.with(
                comparators,
                context
            )
        );

        final Set<SpreadsheetCell> newCells = SortedSets.tree(SpreadsheetCell.REFERENCE_COMPARATOR);
        SpreadsheetSelection actualY = heightKind.columnOrRow(home);

        for (final SpreadsheetCellRangeSortList yCells : allCells) {
            final SpreadsheetSelection y = yCells.columnOrRow;

            final Optional<Function<SpreadsheetCellReference, Optional<SpreadsheetCellReference>>> referenceMapper = y.replaceReferencesMapper(actualY);

            if (referenceMapper.isPresent()) {
                for (final SpreadsheetCell cell : yCells) {
                    if (null != cell) {
                        final SpreadsheetCell movedCell = cell.replaceReferences(
                            referenceMapper.get()
                        );
                        // did cell move ?
                        if (false == cell.equals(movedCell)) {
                            movedCellsConsumer.accept(
                                cell,
                                movedCell
                            );
                        }
                        // always copy movedCell
                        newCells.add(movedCell);
                    }
                }
            } else {
                // just copy any cells in the row.
                for (final SpreadsheetCell cell : yCells) {
                    if (null != cell) {
                        newCells.add(cell);
                    }
                }
            }

            actualY = actualY.add(1);
        }

        return this.setCells(newCells);
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return this.spreadsheetCellValueKind;
    }

    private final SpreadsheetCellValueKind spreadsheetCellValueKind;

    public SpreadsheetCellRange setSpreadsheetCellValueKind(final SpreadsheetCellValueKind spreadsheetCellValueKind) {
        final SpreadsheetCellRange spreadsheetCellRange;

        final SpreadsheetCellValueKind old = this.spreadsheetCellValueKind;
        if (old.equals(spreadsheetCellValueKind)) {
            spreadsheetCellRange = this;
        } else {
            Objects.requireNonNull(spreadsheetCellValueKind, "spreadsheetCellValueKind");

            if (false == old.contains(spreadsheetCellValueKind)) {
                // Cannot convert CURRENCY to CURRENCY_EXCHANGE_RATER
                throw new IllegalArgumentException("Cannot convert " + old + " to " + spreadsheetCellValueKind);
            }

            final Set<SpreadsheetCell> cells = this.cells;
            final Map<SpreadsheetCellReference, Object> newValue;

            if (null != cells) {
                newValue = this.filterCells(spreadsheetCellValueKind);
            } else {
                newValue = Maps.sorted(SpreadsheetSelection.IGNORES_REFERENCE_KIND_COMPARATOR);

                for (final Entry<SpreadsheetCellReference, Object> referenceAndValue : this.value.entrySet()) {
                    final SpreadsheetCellReference spreadsheetCellReference = referenceAndValue.getKey();

                    newValue.put(
                        spreadsheetCellReference,
                        spreadsheetCellValueKind.spreadsheetCell(
                            spreadsheetCellReference,
                            referenceAndValue.getValue()
                        )
                    );
                }
            }

            spreadsheetCellRange = new SpreadsheetCellRange(
                this.range,
                spreadsheetCellValueKind,
                cells,
                newValue
            );
        }

        return spreadsheetCellRange;
    }

    /**
     * Checks that this range contains {@link SpreadsheetCellValueKind#CELL}, as required by moving and sort.
     */
    // @VisibleForTesting
    void requireCellOrFail(final String operation) {
        final SpreadsheetCellValueKind kind = this.spreadsheetCellValueKind;
        if (SpreadsheetCellValueKind.CELL != kind) {
            // Unable to SORT A1:B2 with FORMULA require CELL"
            throw new IllegalStateException("Unable to " + operation + " " + this.range.toStringMaybeStar() + " with " + kind + " require " + SpreadsheetCellValueKind.CELL);
        }
    }

    // Object...........................................................................................................

    @Override
    public int hashCode() {
        return Objects.hash(
            this.range,
            // cells and value are lazy so dont include
            this.spreadsheetCellValueKind
        );
    }

    @Override
    public boolean equals(final Object other) {
        return this == other ||
            other instanceof SpreadsheetCellRange &&
                this.equals0((SpreadsheetCellRange) other);
    }

    private boolean equals0(final SpreadsheetCellRange other) {
        return this.range.equals(other.range) &&
            this.spreadsheetCellValueKind.equals(other.spreadsheetCellValueKind) &&
            // each instance must have a non null cells or value, both will never be null
            equalsNotNullOrTrue(
                this.cells,
                other.cells
            ) &&
            equalsNotNullOrTrue(
                this.value,
                other.value
            );
    }

    /**
     * Because {@link #cells} and {@link #value} are lazy and could be null, equals only when both are non null.
     */
    private static boolean equalsNotNullOrTrue(final Object left,
                                               final Object right) {
        return null != left && null != right ?
            left.equals(right) :
            true; // one or two were null return true
    }

    @Override
    public String toString() {
        return this.range + " " + this.spreadsheetCellValueKind + " " + this.cells;
    }

    // CanBeEmpty.......................................................................................................

    @Override
    public boolean isEmpty() {
        boolean empty;

        final Set<SpreadsheetCell> cells = this.cells;
        if (null != cells) {
            empty = cells.isEmpty();
        } else {
            empty = this.value.isEmpty();
        }

        return empty;
    }

    // TreePrintable....................................................................................................

    @Override
    public void printTree(final IndentingPrinter printer) {
        printer.println(this.range.toStringMaybeStar());

        printer.indent();
        {
            final SpreadsheetCellValueKind kind = this.spreadsheetCellValueKind;
            printer.println(kind.name());

            printer.indent();
            {
                if (SpreadsheetCellValueKind.CELL == kind) {
                    for (final SpreadsheetCell cell : this.cells) {
                        cell.printTree(printer);
                    }
                } else {
                    for (final Entry<SpreadsheetCellReference, Object> referenceAndValue : this.value().entrySet()) {
                        printer.println(
                            referenceAndValue.getKey()
                                .toString()
                        );
                        TreePrintable.printTreeOrToString(
                            referenceAndValue.getValue(),
                            printer
                        );
                        printer.lineStart();
                    }
                }
            }
            printer.outdent();
        }
        printer.outdent();
    }

    // json.............................................................................................................

    static SpreadsheetCellRange unmarshall(final JsonNode jsonNode,
                                           final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        SpreadsheetCellRangeReference range = SpreadsheetSelection.ALL_CELLS;
        SpreadsheetCellValueKind kind = null;
        Set<SpreadsheetCell> cells = null;
        JsonNode value = null;

        for (final JsonNode child : jsonNode.objectOrFail().children()) {
            final JsonPropertyName name = child.name();
            switch (name.value()) {
                case RANGE_PROPERTY_STRING:
                    range = context.unmarshall(
                        child,
                        SpreadsheetCellRangeReference.class
                    );
                    break;
                case SPREADSHEET_CELL_VALUE_KIND_PROPERTY_STRING:
                    kind = SpreadsheetCellValueKind.valueOf(
                        context.unmarshall(
                            child,
                            String.class
                        )
                    );
                    break;
                case CELLS_PROPERTY_STRING:
                    cells = context.unmarshall(
                        child,
                        SpreadsheetCellSet.class
                    );
                    break;
                case VALUE_PROPERTY_STRING:
                    value = child;
                    break;
                default:
                    JsonNodeUnmarshallContext.unknownPropertyPresent(
                        name,
                        jsonNode
                    );
                    break;
            }
        }

        if(null == kind) {
            throw new MissingPropertyJsonNodeException(
                SPREADSHEET_CELL_VALUE_KIND_PROPERTY,
                jsonNode
            );
        }

        if(null == cells && null == value) {
            throw new MissingPropertyJsonNodeException(
                CELLS_PROPERTY,
                jsonNode
            );
        }

        return new SpreadsheetCellRange(
            range,
            kind,
            cells,
            null != value ?
                Cast.to(
                    kind.unmarshallMap(
                        value,
                        context
                    )
                ) :
                null
        );
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        final SpreadsheetCellValueKind kind = this.spreadsheetCellValueKind;
        final boolean isCell = SpreadsheetCellValueKind.CELL.equals(kind);

        JsonObject jsonObject = JsonNode.object();

        SpreadsheetCellRangeReference range = this.range;
        if (false == range.isAll()) {
            jsonObject = jsonObject.set(
                RANGE_PROPERTY,
                context.marshall(range)
            );
        }

        return jsonObject.set(
                SPREADSHEET_CELL_VALUE_KIND_PROPERTY,
                context.marshall(kind.name())
            ).set(
                isCell ?
                    CELLS_PROPERTY :
                    VALUE_PROPERTY,
                isCell ?
                    context.marshall(this.cells()) :
                    kind.marshallMap(
                        this.value(),
                        context
                    )
            );
    }

    private final static String RANGE_PROPERTY_STRING = "range";

    private final static String SPREADSHEET_CELL_VALUE_KIND_PROPERTY_STRING = "spreadsheetCellValueKind";

    private final static String CELLS_PROPERTY_STRING = "cells";

    private final static String VALUE_PROPERTY_STRING = "value";

    final static JsonPropertyName RANGE_PROPERTY = JsonPropertyName.with(RANGE_PROPERTY_STRING);

    final static JsonPropertyName SPREADSHEET_CELL_VALUE_KIND_PROPERTY = JsonPropertyName.with(SPREADSHEET_CELL_VALUE_KIND_PROPERTY_STRING);

    final static JsonPropertyName CELLS_PROPERTY = JsonPropertyName.with(CELLS_PROPERTY_STRING);

    final static JsonPropertyName VALUE_PROPERTY = JsonPropertyName.with(VALUE_PROPERTY_STRING);

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellRange.class),
            SpreadsheetCellRange::unmarshall,
            SpreadsheetCellRange::marshall,
            SpreadsheetCellRange.class
        );
    }
}
