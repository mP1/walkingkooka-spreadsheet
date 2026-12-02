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

import walkingkooka.collect.list.Lists;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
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
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.SortedSet;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A container for cells within a {@link SpreadsheetCellRangeReference}.
 */
public final class SpreadsheetCellRange implements HasSpreadsheetCellValueKind,
    TreePrintable {

    public static SpreadsheetCellRange with(final SpreadsheetCellRangeReference range) {
        Objects.requireNonNull(range, "range");

        return new SpreadsheetCellRange(
            range,
            Sets.empty(), // cells
            SpreadsheetCellValueKind.CELL
        );
    }

    private SpreadsheetCellRange(final SpreadsheetCellRangeReference range,
                                 final Set<SpreadsheetCell> cells,
                                 final SpreadsheetCellValueKind spreadsheetCellValueKind) {
        this.range = range;
        this.cells = cells;
        this.spreadsheetCellValueKind = spreadsheetCellValueKind;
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

            final Set<SpreadsheetCell> cells = this.cells;

            if (false == range.containsAll(this.range)) {
                checkCellsWithinBounds(
                    range,
                    cells
                );
            }

            return new SpreadsheetCellRange(
                range,
                cells,
                this.spreadsheetCellValueKind
            );
        }

        return spreadsheetCellRange;
    }

    // cells............................................................................................................

    private final SpreadsheetCellRangeReference range;

    public Set<SpreadsheetCell> cells() {
        return this.cells;
    }

    public SpreadsheetCellRange setCells(final Set<SpreadsheetCell> cells) {
        Objects.requireNonNull(cells, "cells");

        final SortedSet<SpreadsheetCell> treeSet = SortedSets.tree(SpreadsheetCell.REFERENCE_COMPARATOR);
        treeSet.addAll(cells);

        final Set<SpreadsheetCell> copy = SortedSets.immutable(treeSet);
        checkCellsWithinBounds(
            this.range,
            copy
        );

        return this.cells.equals(copy) ?
            this :
            new SpreadsheetCellRange(
                this.range,
                copy,
                this.spreadsheetCellValueKind
            );
    }

    private final Set<SpreadsheetCell> cells;

    /**
     * Verifies that each {@link SpreadsheetCell} is within the {@link SpreadsheetCellRangeReference}.
     */
    private static void checkCellsWithinBounds(final SpreadsheetCellRangeReference range,
                                               final Set<SpreadsheetCell> cells) {
        final Set<SpreadsheetCellReference> outOfBounds = cells.stream()
            .map(SpreadsheetCell::reference)
            .filter(c -> false == range.testCell(c))
            .collect(Collectors.toCollection(SortedSets::tree));

        if (false == outOfBounds.isEmpty()) {
            throw new IllegalArgumentException(
                "Found " +
                    outOfBounds.size() +
                    " cells out of range " +
                    range +
                    " got " +
                    outOfBounds.stream()
                        .map(Object::toString)
                        .collect(Collectors.joining(", "))
            );
        }
    }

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
            movedCells,
            this.spreadsheetCellValueKind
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
            this.cells,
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
            this.cells.equals(other.cells) &&
            this.spreadsheetCellValueKind.equals(other.spreadsheetCellValueKind);
    }

    @Override
    public String toString() {
        return this.range + " " + this.spreadsheetCellValueKind + " " + this.cells;
    }

    // TreePrintable....................................................................................................

    @Override
    public void printTree(final IndentingPrinter printer) {
        printer.println(this.range.toStringMaybeStar());

        printer.indent();
        {
            printer.println(this.spreadsheetCellValueKind.name());

            printer.indent();
            {
                for (final SpreadsheetCell cell : this.cells) {
                    cell.printTree(printer);
                }
            }
            printer.outdent();
        }
        printer.outdent();
    }
}
