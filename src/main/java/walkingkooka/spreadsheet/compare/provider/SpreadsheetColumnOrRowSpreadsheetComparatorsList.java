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

package walkingkooka.spreadsheet.compare.provider;

import walkingkooka.collect.iterable.Iterables;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnOrRowReferenceKind;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnOrRowReferenceOrRange;
import walkingkooka.text.HasText;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;

/**
 * {@link List} that holds multiple {@link SpreadsheetColumnOrRowSpreadsheetComparators} typically one for each sortable
 * column with a range sort.
 */
final class SpreadsheetColumnOrRowSpreadsheetComparatorsList extends AbstractList<SpreadsheetColumnOrRowSpreadsheetComparators>
    implements ImmutableListDefaults<SpreadsheetColumnOrRowSpreadsheetComparatorsList, SpreadsheetColumnOrRowSpreadsheetComparators>,
    HasText {

    static SpreadsheetColumnOrRowSpreadsheetComparatorsList with(final Collection<SpreadsheetColumnOrRowSpreadsheetComparators> columnOrRows,
                                                                 final SpreadsheetColumnOrRowSpreadsheetComparatorsList setter) {
        final SpreadsheetColumnOrRowSpreadsheetComparatorsList spreadsheetColumnOrRowSpreadsheetComparatorsList;

        if (columnOrRows instanceof SpreadsheetColumnOrRowSpreadsheetComparatorsList) {
            spreadsheetColumnOrRowSpreadsheetComparatorsList = (SpreadsheetColumnOrRowSpreadsheetComparatorsList) columnOrRows;
        } else {
            Objects.requireNonNull(columnOrRows, "columnOrRows");

            final List<SpreadsheetColumnOrRowSpreadsheetComparators> copy = Lists.array();

            SpreadsheetColumnOrRowReferenceKind first = null;
            int i = 0;

            for (final SpreadsheetColumnOrRowSpreadsheetComparators columnOrRowComparators : columnOrRows) {
                elementNullCheck(columnOrRowComparators);

                final SpreadsheetColumnOrRowReferenceOrRange columnOrRow = columnOrRowComparators.columnOrRow();
                if (null == first) {
                    first = columnOrRow.columnOrRowReferenceKind();
                } else {
                    if (first != columnOrRow.columnOrRowReferenceKind()) {
                        throw new IllegalArgumentException(
                            "All sorted columns/rows must be " +
                                first +
                                " but " +
                                i +
                                " is " +
                                first.flip()
                        );
                    }
                }

                i++;

                copy.add(columnOrRowComparators);
            }

            if (copy.isEmpty()) {
                throw new IllegalArgumentException("Empty list");
            }

            spreadsheetColumnOrRowSpreadsheetComparatorsList = copy.equals(setter) ?
                setter :
                new SpreadsheetColumnOrRowSpreadsheetComparatorsList(copy);
        }

        return spreadsheetColumnOrRowSpreadsheetComparatorsList;
    }

    SpreadsheetColumnOrRowSpreadsheetComparatorsList(final List<SpreadsheetColumnOrRowSpreadsheetComparators> comparators) {
        super();
        this.comparators = comparators;
    }

    @Override
    public SpreadsheetColumnOrRowSpreadsheetComparators get(final int index) {
        return this.comparators.get(index);
    }

    @Override
    public int size() {
        return this.comparators.size();
    }

    private final List<SpreadsheetColumnOrRowSpreadsheetComparators> comparators;

    // ImmutableListDefaults............................................................................................

    @Override
    public void elementCheck(final SpreadsheetColumnOrRowSpreadsheetComparators comparators) {
        elementNullCheck(comparators);
    }

    private static SpreadsheetColumnOrRowSpreadsheetComparators elementNullCheck(final SpreadsheetColumnOrRowSpreadsheetComparators comparators) {
        return Objects.requireNonNull(comparators, "Includes null names");
    }

    @Override
    public SpreadsheetColumnOrRowSpreadsheetComparatorsList setElements(final Collection<SpreadsheetColumnOrRowSpreadsheetComparators> spreadsheetColumnOrRowSpreadsheetComparators) {
        return with(
            spreadsheetColumnOrRowSpreadsheetComparators,
            this
        );
    }

    @Override
    public SpreadsheetColumnOrRowSpreadsheetComparatorsList subList(final int from,
                                                                    final int to) {
        return (SpreadsheetColumnOrRowSpreadsheetComparatorsList)
            this.subListMaybeSame(
                from,
                to,
                () -> new SpreadsheetColumnOrRowSpreadsheetComparatorsList(
                    this.comparators.subList(
                        from,
                        to
                    )
                )
            );
    }

    // HasText..........................................................................................................

    @Override
    public String text() {
        return SpreadsheetColumnOrRowSpreadsheetComparatorNames.COLUMN_ROW_COMPARATOR_NAMES_SEPARATOR.toDelimiteredString(
            Iterables.mapping(
                this,
                Object::toString
            ),
            SpreadsheetColumnOrRowSpreadsheetComparatorNames.COLUMN_ROW_COMPARATOR_NAMES_SEPARATOR.constantSeparator()
        );
    }
}
