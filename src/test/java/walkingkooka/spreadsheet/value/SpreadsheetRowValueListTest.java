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

import org.junit.jupiter.api.Test;
import walkingkooka.Cast;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.collect.iterator.IteratorTesting;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.ListTesting2;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.currency.HasCurrencyTesting;
import walkingkooka.reflect.PackagePrivateClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.text.CharSequences;
import walkingkooka.util.HasLocaleTesting;

import java.util.Currency;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetRowValueListTest implements ListTesting2<SpreadsheetRowValueList<String>, String>,
    IteratorTesting,
    HashCodeEqualsDefinedTesting2<SpreadsheetRowValueList<String>>,
    PackagePrivateClassTesting<SpreadsheetRowValueList<String>>,
    HasCurrencyTesting,
    HasLocaleTesting,
    ThrowableTesting {

    // C D E F G
    private final static SpreadsheetCellRangeReference RANGE = SpreadsheetSelection.parseCellRange("C3:G3");

    @Test
    public void testWithNullSpreadsheetCellReferenceRangeFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetRowValueList.with(null)
        );
    }

    @Test
    public void testWithSeveralRowsSpreadsheetCellReferenceRangeFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> SpreadsheetRowValueList.with(
                    SpreadsheetSelection.parseCellRange("C3:Z99")
                )
            ),
            "Invalid row count 97 in C3:Z99 expected 1"
        );
    }

    @Test
    public void testWith() {
        final SpreadsheetRowValueList<String> list = this.createList();
        this.checkEquals(
            SpreadsheetSelection.parseRow("3"),
            list.row(),
            "row"
        );
    }

    // size.............................................................................................................

    @Test
    public void testSize() {
        this.sizeAndCheck(
            this.createList(),
            5
        );
    }

    // setColumn........................................................................................................

    @Test
    public void testSetColumnBeforeFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> this.createList()
                    .setColumn(
                        SpreadsheetSelection.parseColumn("B"),
                        "Never"
                    )
            ),
            "Invalid column B not within C3:G3"
        );
    }

    @Test
    public void testSetColumnAfterFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> this.createList()
                    .setColumn(
                        SpreadsheetSelection.parseColumn("ZZ"),
                        "Never"
                    )
            ),
            "Invalid column ZZ not within C3:G3"
        );
    }

    @Test
    public void testSetColumnFirstColumn() {
        this.setColumnAndCheck(
            RANGE.begin()
                .column(),
            "CC",
            "CC", null, null, null, null
        );
    }

    @Test
    public void testSetColumnSecondColumn() {
        this.setColumnAndCheck(
            RANGE.begin()
                .column()
                .add(1),
            "DD",
            null, "DD", null, null, null
        );
    }

    @Test
    public void testSetColumnLastColumn() {
        this.setColumnAndCheck(
            RANGE.end()
                .column(),
            "GG",
            null, null, null, null, "GG"
        );
    }

    private void setColumnAndCheck(final SpreadsheetColumnReference column,
                                   final String value,
                                   final String... expected) {
        this.setColumnAndCheck(
            column,
            value,
            Lists.of(expected)
        );
    }

    private void setColumnAndCheck(final SpreadsheetColumnReference column,
                                   final String value,
                                   final List<String> expected) {
        this.setColumnAndCheck(
            this.createList(),
            column,
            value,
            expected
        );
    }

    private void setColumnAndCheck(final SpreadsheetRowValueList<String> list,
                                   final SpreadsheetColumnReference column,
                                   final String value,
                                   final String... expected) {
        this.setColumnAndCheck(
            list,
            column,
            value,
            Lists.of(expected)
        );
    }

    private void setColumnAndCheck(final SpreadsheetRowValueList<String> list,
                                   final SpreadsheetColumnReference column,
                                   final String value,
                                   final List<String> expected) {
        list.setColumn(
            column,
            value
        );

        this.checkEquals(
            expected,
            list,
            () -> list + " setColumn " + column + " " + CharSequences.quoteAndEscape(value)
        );
    }

    // getColumn.......................................................................................................

    @Test
    public void testGetColumnBeforeFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> this.createList()
                    .getColumn(
                        SpreadsheetSelection.parseColumn("B")
                    )
            ),
            "Invalid column B not within C3:G3"
        );
    }

    @Test
    public void testGetColumnAfterFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> this.createList()
                    .getColumn(
                        SpreadsheetSelection.parseColumn("ZZ")
                    )
            ),
            "Invalid column ZZ not within C3:G3"
        );
    }

    @Test
    public void testGetColumnWithFirstColumn() {
        this.getColumnAndCheck(
            RANGE.begin()
                .column()
        );
    }

    @Test
    public void testGetColumnWithLastColumn() {
        this.getColumnAndCheck(
            RANGE.end()
                .column()
        );
    }

    @Test
    public void testGetColumnWithFirstColumnAfterSet() {
        final SpreadsheetRowValueList<String> list = this.createList();

        final SpreadsheetColumnReference column = RANGE.begin()
            .column();

        final String value = "ZZ";

        this.setColumnAndCheck(
            list,
            column,
            value,
            value, null, null, null, null
        );

        this.getColumnAndCheck(
            list,
            column,
            value
        );
    }

    @Test
    public void testGetColumnWithFirstColumnAbsoluteAfterSet() {
        final SpreadsheetRowValueList<String> list = this.createList();

        final SpreadsheetColumnReference column = SpreadsheetSelection.parseColumn("$C");

        final String value = "ZZ";

        this.setColumnAndCheck(
            list,
            column,
            value,
            value, null, null, null, null
        );

        this.getColumnAndCheck(
            list,
            column,
            value
        );
    }

    @Test
    public void testGetColumnWithSecondColumnAfterSet() {
        final SpreadsheetRowValueList<String> list = this.createList();

        final SpreadsheetColumnReference column = RANGE.begin()
            .column()
            .add(1);

        final String value = "ZZ";

        this.setColumnAndCheck(
            list,
            column,
            value,
            null, value, null, null, null
        );

        this.getColumnAndCheck(
            list,
            column,
            value
        );

        this.getColumnAndCheck(
            list,
            column.add(-1),
            null
        );
    }

    @Test
    public void testGetColumnWithLastColumnAfterSet() {
        final SpreadsheetRowValueList<String> list = this.createList();

        final SpreadsheetColumnReference column = RANGE.end()
            .column();

        final String value = "ZZ";

        this.setColumnAndCheck(
            list,
            column,
            value,
            null, null, null, null, value
        );

        this.getColumnAndCheck(
            list,
            column,
            value
        );

        this.getColumnAndCheck(
            list,
            column.add(-1),
            null
        );
    }

    private void getColumnAndCheck(final SpreadsheetColumnReference column) {
        this.getColumnAndCheck(
            this.createList(),
            column,
            null
        );
    }

    private void getColumnAndCheck(final SpreadsheetRowValueList<String> list,
                                   final SpreadsheetColumnReference column,
                                   final String expected) {
        this.checkEquals(
            expected,
            list.getColumn(column)
        );
    }

    // iterator.........................................................................................................

    @Test
    public void testIteratorNoneFilled() {
        final SpreadsheetRowValueList<String> list = this.createList();

        this.iterateAndCheck(
            list.iterator(),
            null,
            null,
            null,
            null,
            null
        );
    }

    @Test
    public void testIteratorSomeFilled() {
        final SpreadsheetRowValueList<String> list = this.createList();
        list.setColumn(
            RANGE.begin()
                .column(),
            "CC"
        );
        list.setColumn(
            RANGE.begin()
                .column()
                .add(1),
            "DD"
        );

        this.iterateAndCheck(
            list.iterator(),
            "CC",
            "DD",
            null,
            null,
            null
        );
    }

    @Test
    public void testIteratorAllFilled() {
        final SpreadsheetRowValueList<String> list = this.createList();
        list.setColumn(
            SpreadsheetSelection.parseColumn("C"),
            "CC"
        );
        list.setColumn(
            SpreadsheetSelection.parseColumn("D"),
            "DD"
        );
        list.setColumn(
            SpreadsheetSelection.parseColumn("E"),
            "EE"
        );
        list.setColumn(
            SpreadsheetSelection.parseColumn("F"),
            "FF"
        );
        list.setColumn(
            SpreadsheetSelection.parseColumn("G"),
            "GG"
        );

        this.iterateAndCheck(
            list.iterator(),
            "CC",
            "DD",
            "EE",
            "FF",
            "GG"
        );
    }

    @Override
    public SpreadsheetRowValueList<String> createList() {
        return SpreadsheetRowValueList.with(RANGE);
    }

    // removeTrailingNulls..............................................................................................

    @Test
    public void testRemoveTrailingNullsWhenEmpty() {
        this.removeTrailingNullsAndCheck(
            SpreadsheetRowValueList.with(RANGE)
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenNotEmpty() {
        final SpreadsheetRowValueList<String> list = this.createList();

        list.setColumn(
            SpreadsheetSelection.parseColumn("G"),
            "GG"
        );

        this.removeTrailingNullsAndCheck(
            list,
            null, // C
            null, // D
            null, // E
            null, // F
            "GG"
        );
    }

    @Test
    public void testRemoveTrailingNullsWhenSomeTrailingNulls() {
        final SpreadsheetRowValueList<String> list = this.createList();

        list.setColumn(
            SpreadsheetSelection.parseColumn("E"),
            "EE"
        );

        this.removeTrailingNullsAndCheck(
            list,
            null, // C
            null, // D
            "EE" // E
        );
    }

    private void removeTrailingNullsAndCheck(final SpreadsheetRowValueList<String> list,
                                             final String... expected) {
        this.removeTrailingNullsAndCheck(
            list,
            Lists.of(expected)
        );
    }

    private void removeTrailingNullsAndCheck(final SpreadsheetRowValueList<String> list,
                                             final List<String> expected) {
        this.checkEquals(
            expected,
            list.removeTrailingNulls()
        );
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListWhenCommaAndCurrency() {
        final SpreadsheetRowValueList<Currency> spreadsheetRowValueList = SpreadsheetRowValueList.with(RANGE);

        spreadsheetRowValueList.setColumn(
            RANGE.begin()
                .column(),
            CURRENCY
        );
        spreadsheetRowValueList.setColumn(
            RANGE.begin()
                .column()
                .add(1),
            DIFFERENT_CURRENCY
        );

        this.toDelimiterStringListAndCheck(
            spreadsheetRowValueList,
            DelimiterSeparatedValuesKind.COMMA,
            SpreadsheetCellValueKind.CURRENCY,
            CsvStringList.parse("AUD,NZD")
        );
    }

    @Test
    public void testToDelimiterStringListWhenPipeAndLocale() {
        final SpreadsheetRowValueList<Locale> spreadsheetRowValueList = SpreadsheetRowValueList.with(RANGE);

        spreadsheetRowValueList.setColumn(
            RANGE.begin()
                .column(),
            LOCALE
        );
        spreadsheetRowValueList.setColumn(
            RANGE.begin()
                .column()
                .add(2),
            DIFFERENT_LOCALE
        );

        this.toDelimiterStringListAndCheck(
            spreadsheetRowValueList,
            DelimiterSeparatedValuesKind.PIPE,
            SpreadsheetCellValueKind.LOCALE,
            PipeStringList.parse("en-AU||en-NZ")
        );
    }

    private <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final SpreadsheetRowValueList<?> spreadsheetRowValueList,
                                                                                      final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                      final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                                                                      final DSL expected) {
        this.checkEquals(
            expected,
            spreadsheetRowValueList.toDelimiterStringList(
                delimiterSeparatedValuesKind,
                spreadsheetCellValueKind
            ),
            () -> spreadsheetRowValueList + " " + delimiterSeparatedValuesKind + " " + spreadsheetCellValueKind
        );
    }

    // hashCode/equals..................................................................................................

    @Test
    public void testEqualsSomeFilled() {
        final SpreadsheetRowValueList<String> list = this.createList();
        list.setColumn(
            RANGE.begin()
                .column(),
            "CC"
        );
        list.setColumn(
            RANGE.begin()
                .column()
                .add(1),
            "DD"
        );

        this.checkEquals(
            Lists.of(
                "CC",
                "DD",
                null,
                null,
                null
            ),
            list
        );
    }

    @Test
    public void testEqualsAllFilled() {
        final SpreadsheetRowValueList<String> list = this.createList();
        list.setColumn(
            RANGE.begin()
                .column(),
            "CC"
        );
        list.setColumn(
            RANGE.end()
                .column(),
            "GG"
        );

        this.checkEquals(
            Lists.of(
                "CC",
                null,
                null,
                null,
                "GG"
            ),
            list
        );
    }

    @Override
    public SpreadsheetRowValueList<String> createObject() {
        return this.createList();
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetRowValueList<String>> type() {
        return Cast.to(SpreadsheetRowValueList.class);
    }
}
