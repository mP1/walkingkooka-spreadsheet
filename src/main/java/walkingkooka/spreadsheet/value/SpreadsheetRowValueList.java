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

import walkingkooka.Cast;
import walkingkooka.collect.list.AutoExpandArrayList;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableList;
import walkingkooka.collect.list.Lists;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetRowReference;

import java.util.AbstractList;
import java.util.List;
import java.util.Objects;

/**
 * A mutable {@link List} that holds nullable values within a {@link SpreadsheetCellRangeReference}.
 */
final class SpreadsheetRowValueList<T> extends AbstractList<T> {

    static <T> SpreadsheetRowValueList<T> with(final SpreadsheetCellRangeReference spreadsheetCellRangeReference) {
        Objects.requireNonNull(spreadsheetCellRangeReference, "spreadsheetCellRangeReference");

        final int height = spreadsheetCellRangeReference.height();
        if (height != 1) {
            // Invalid row count 2 in A1:B2 expected 1
            throw new IllegalArgumentException("Invalid row count " + height + " in " + spreadsheetCellRangeReference + " expected 1");
        }

        return new SpreadsheetRowValueList<>(
            spreadsheetCellRangeReference.toRelative()
        );
    }

    private SpreadsheetRowValueList(final SpreadsheetCellRangeReference range) {
        super();
        this.range = range;
        this.values = Lists.autoExpand();
    }

    /**
     * Computes the index of the {@link #values} given the {@link SpreadsheetColumnReference}.
     */
    private int toIndex(final SpreadsheetColumnReference column) {
        Objects.requireNonNull(column, "column");

        final SpreadsheetCellRangeReference range = this.range;

        // Invalid column A not within B1:B99
        if (false == range.testColumn(column)) {
            throw new IllegalArgumentException("Invalid column " + column + " not within " + range.toStringMaybeStar());
        }

        return column.value() - range.begin()
            .column()
            .value();
    }

    T getColumn(final SpreadsheetColumnReference spreadsheetColumnReference) {
        return this.get(
            this.toIndex(spreadsheetColumnReference)
        );
    }

    void setColumn(final SpreadsheetColumnReference spreadsheetColumnReference,
                   final T value) {
        this.values.set(
            this.toIndex(spreadsheetColumnReference),
            value
        );
    }

    /**
     * Getter that returns the current {@link SpreadsheetRowReference row}
     */
    SpreadsheetRowReference row() {
        return this.range.begin()
            .row();
    }

    /**
     * Returns a read-only {@link List} with all trailing nulls removed.
     */
    List<T> removeTrailingNulls() {
        final AutoExpandArrayList<T> values = this.values;
        values.removeTrailingNulls();
        return Lists.readOnly(values);
    }

    // toDelimiterStringList............................................................................................

    /**
     * Helpful for converting the values which may include null into a {@link DelimiterStringList} using the corresponding
     * {@link List}, such as {@link SpreadsheetCellList} for {@link SpreadsheetCellValueKind#CELL}.
     */
    <DSL extends DelimiterStringList<DSL>> DSL toDelimiterStringList(final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                     final SpreadsheetCellValueKind spreadsheetCellValueKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");
        Objects.requireNonNull(spreadsheetCellValueKind, "spreadsheetCellValueKind");

        ImmutableList<T> list = Cast.to(
            spreadsheetCellValueKind.emptyList()
        );

        list = list.setElements(
            this.removeTrailingNulls()
        );

        return ((HasCsvStringListPipeStringListSemiColonStringListTsvStringList) list)
            .toDelimiterStringList(delimiterSeparatedValuesKind);
    }

    // List.............................................................................................................

    @Override
    public T get(final int index) {
        final List<T> values = this.values;

        final int size = this.size();
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index " + index + " < 0 or >= " + size);
        }

        // let values.get handle with negative index throw IndexOutOfBoundsException
        return values.get(index);
    }

    @Override
    public int size() {
        return (int) this.range.count();
    }

    /**
     * The bounds of all cells.
     */
    private final SpreadsheetCellRangeReference range;

    /**
     * A list that contains the actual values.
     */
    private final AutoExpandArrayList<T> values;
}
