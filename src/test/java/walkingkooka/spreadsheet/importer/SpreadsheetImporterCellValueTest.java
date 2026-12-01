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

package walkingkooka.spreadsheet.importer;

import org.junit.jupiter.api.Test;
import walkingkooka.HasValueTesting;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.color.Color;
import walkingkooka.currency.HasCurrencyTesting;
import walkingkooka.currency.provider.HasOptionalCurrencyExchangeRaterSelectorTesting;
import walkingkooka.datetime.HasDateTimeSymbolsTesting;
import walkingkooka.math.HasDecimalNumberSymbolsTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.format.provider.HasOptionalSpreadsheetFormatterSelectorTesting;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.parser.provider.HasOptionalSpreadsheetParserSelectorTesting;
import walkingkooka.spreadsheet.reference.HasSpreadsheetReferenceTesting;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.OptionalSpreadsheetValue;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStylePropertyName;
import walkingkooka.util.HasLocaleTesting;
import walkingkooka.validation.HasValueTypeTesting;
import walkingkooka.validation.provider.HasOptionalValidatorSelectorTesting;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetImporterCellValueTest implements HasSpreadsheetReferenceTesting,
    HashCodeEqualsDefinedTesting2<SpreadsheetImporterCellValue>,
    HasCurrencyTesting,
    HasDateTimeSymbolsTesting,
    HasDecimalNumberSymbolsTesting,
    HasOptionalCurrencyExchangeRaterSelectorTesting,
    HasLocaleTesting,
    HasOptionalSpreadsheetFormatterSelectorTesting,
    HasOptionalSpreadsheetParserSelectorTesting,
    HasOptionalValidatorSelectorTesting,
    HasValueTesting,
    HasValueTypeTesting,
    ToStringTesting,
    TreePrintableTesting,
    PublicClassTesting<SpreadsheetImporterCellValue> {
    
    // cell.............................................................................................................

    @Test
    public void testCellWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.cell(null)
        );
    }

    @Test
    public void testCell() {
        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY);

        this.check(
            SpreadsheetImporterCellValue.cell(cell),
            cell.reference(),
            cell
        );
    }

    // formula..........................................................................................................

    @Test
    public void testFormulaWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.formula(
                null,
                SpreadsheetFormula.EMPTY
            )
        );
    }

    @Test
    public void testFormulaWithNullFormulaFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.formula(
                SpreadsheetSelection.A1,
                null
            )
        );
    }

    @Test
    public void testFormula() {
        final SpreadsheetFormula formula = SpreadsheetFormula.EMPTY.setText("=1");

        this.check(
            SpreadsheetImporterCellValue.formula(
                REFERENCE,
                formula
            ),
            formula
        );
    }

    // currency..........................................................................................................

    @Test
    public void testCurrencyWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.currency(
                null,
                CURRENCY
            )
        );
    }

    @Test
    public void testCurrencyWithCurrency() {
        this.check(
            SpreadsheetImporterCellValue.currency(
                REFERENCE,
                CURRENCY
            ),
            CURRENCY
        );
    }

    @Test
    public void testCurrencyWithNullCurrency() {
        this.check(
            SpreadsheetImporterCellValue.currency(
                REFERENCE,
                CURRENCY
            ),
            CURRENCY
        );
    }

    // currencyExchangeRaterSelector....................................................................................

    @Test
    public void testCurrencyExchangeRaterSelectorWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.currencyExchangeRater(
                null,
                CURRENCY_EXCHANGE_RATER_SELECTOR
            )
        );
    }

    @Test
    public void testCurrencyExchangeRaterSelectorWithCurrencyExchangeRaterSelector() {
        this.check(
            SpreadsheetImporterCellValue.currencyExchangeRater(
                REFERENCE,
                CURRENCY_EXCHANGE_RATER_SELECTOR
            ),
            CURRENCY_EXCHANGE_RATER_SELECTOR
        );
    }


    @Test
    public void testCurrencyExchangeRaterSelectorWithNullCurrencyExchangeRaterSelector() {
        this.check(
            SpreadsheetImporterCellValue.currencyExchangeRater(
                REFERENCE,
                null
            ),
            null
        );
    }

    // dateTimeSymbols..................................................................................................

    @Test
    public void testDateTimeSymbolsWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.dateTimeSymbols(
                null,
                DATE_TIME_SYMBOLS
            )
        );
    }

    @Test
    public void testDateTimeSymbols() {
        this.check(
            SpreadsheetImporterCellValue.dateTimeSymbols(
                REFERENCE,
                DATE_TIME_SYMBOLS
            ),
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testDateTimeSymbolsWithNullDateTimeSymbols() {
        this.check(
            SpreadsheetImporterCellValue.dateTimeSymbols(
                REFERENCE,
                null
            ),
            null
        );
    }

    // decimalNumberSymbols.............................................................................................

    @Test
    public void testDecimalNumberSymbolsWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.decimalNumberSymbols(
                null,
                DECIMAL_NUMBER_SYMBOLS
            )
        );
    }

    @Test
    public void testDecimalNumberSymbols() {
        this.check(
            SpreadsheetImporterCellValue.decimalNumberSymbols(
                REFERENCE,
                DECIMAL_NUMBER_SYMBOLS
            ),
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testDecimalNumberSymbolsWithNullDecimalNumberSymbols() {
        this.check(
            SpreadsheetImporterCellValue.decimalNumberSymbols(
                REFERENCE,
                null
            ),
            null
        );
    }

    // formatter........................................................................................................

    @Test
    public void testFormatterWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.formatter(
                null,
                FORMATTER_SELECTOR
            )
        );
    }

    @Test
    public void testFormatter() {
        this.check(
            SpreadsheetImporterCellValue.formatter(
                REFERENCE,
                FORMATTER_SELECTOR
            ),
            FORMATTER_SELECTOR
        );
    }

    @Test
    public void testFormatterWithNull() {
        this.check(
            SpreadsheetImporterCellValue.formatter(
                REFERENCE,
                null
            ),
            null
        );
    }

    // locale..........................................................................................................

    @Test
    public void testLocaleWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.locale(
                null,
                LOCALE
            )
        );
    }

    @Test
    public void testLocale() {
        this.check(
            SpreadsheetImporterCellValue.locale(
                REFERENCE,
                LOCALE
            ),
            LOCALE
        );
    }

    @Test
    public void testLocaleWithNull() {
        this.check(
            SpreadsheetImporterCellValue.locale(
                REFERENCE,
                null
            ),
            null
        );
    }

    // output...........................................................................................................

    @Test
    public void testOutputWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.output(
                null,
                TextNode.EMPTY_TEXT
            )
        );
    }

    @Test
    public void testOutput() {
        final TextNode output = TextNode.text("Hello");

        this.check(
            SpreadsheetImporterCellValue.output(
                REFERENCE,
                output
            ),
            output
        );
    }

    @Test
    public void testOutputWithNull() {
        this.check(
            SpreadsheetImporterCellValue.output(
                REFERENCE,
                null
            ),
            null
        );
    }

    // parser...........................................................................................................

    @Test
    public void testParserWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.parser(
                null,
                PARSER_SELECTOR
            )
        );
    }

    @Test
    public void testParser() {
        this.check(
            SpreadsheetImporterCellValue.parser(
                REFERENCE,
                PARSER_SELECTOR
            ),
            PARSER_SELECTOR
        );
    }

    @Test
    public void testParserWithNullParserSelector() {
        this.check(
            SpreadsheetImporterCellValue.parser(
                REFERENCE,
                null
            ),
            null
        );
    }

    // textStyle........................................................................................................

    @Test
    public void testStyleWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.style(
                null,
                TextStyle.EMPTY.set(
                    TextStylePropertyName.COLOR,
                    Color.BLACK
                )
            )
        );
    }

    @Test
    public void testStyleFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.style(
                SpreadsheetSelection.A1,
                null
            )
        );
    }

    @Test
    public void testStyle() {
        final TextStyle textStyle = TextStyle.EMPTY.set(
            TextStylePropertyName.COLOR,
            Color.BLACK
        );

        this.check(
            SpreadsheetImporterCellValue.style(
                REFERENCE,
                textStyle
            ),
            textStyle
        );
    }

    // validator........................................................................................................

    @Test
    public void testValidatorWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.validator(
                null,
                VALIDATOR_SELECTOR
            )
        );
    }

    @Test
    public void testValidator() {
        this.check(
            SpreadsheetImporterCellValue.validator(
                REFERENCE,
                VALIDATOR_SELECTOR
            ),
            VALIDATOR_SELECTOR
        );
    }

    @Test
    public void testValidatorWithNullValidatorSelector() {
        this.check(
            SpreadsheetImporterCellValue.validator(
                REFERENCE,
                null
            ),
            null
        );
    }
    
    // value............................................................................................................

    @Test
    public void testValueWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.value(
                null,
                OptionalSpreadsheetValue.EMPTY
            )
        );
    }

    @Test
    public void testValue() {
        final Object value = "***Value***";

        this.check(
            SpreadsheetImporterCellValue.value(
                REFERENCE,
                value
            ),
            value
        );
    }

    @Test
    public void testValueWithNullValue() {
        this.check(
            SpreadsheetImporterCellValue.value(
                REFERENCE,
                null
            ),
            null
        );
    }

    // valueType........................................................................................................

    @Test
    public void testValueTypeWithNullCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetImporterCellValue.valueType(
                null,
                null
            )
        );
    }

    @Test
    public void testValueType() {
        this.check(
            SpreadsheetImporterCellValue.valueType(
                REFERENCE,
                VALUE_TYPE
            ),
            VALUE_TYPE
        );
    }

    @Test
    public void testValueTypeWithNullValueType() {
        this.check(
            SpreadsheetImporterCellValue.valueType(
                REFERENCE,
                null
            ),
            null
        );
    }

    // helper...........................................................................................................

    private void check(final SpreadsheetImporterCellValue importCellValue,
                       final Object value) {
        this.check(
            importCellValue,
            REFERENCE,
            value
        );
    }

    private void check(final SpreadsheetImporterCellValue importCellValue,
                       final SpreadsheetCellReference reference,
                       final Object value) {
        this.referenceAndCheck(
            importCellValue,
            reference
        );
        this.valueAndCheck(
            importCellValue,
            value
        );
    }

    // hashCode/equals..................................................................................................

    @Test
    public void testEqualsDifferentValue() {
        this.checkNotEquals(
            SpreadsheetImporterCellValue.formula(
                REFERENCE,
                SpreadsheetFormula.EMPTY.setText("=123+456")
            )
        );
    }

    @Override
    public SpreadsheetImporterCellValue createObject() {
        return SpreadsheetImporterCellValue.cell(
            REFERENCE.setFormula(
                SpreadsheetFormula.EMPTY.setText("=123+456")
            )
        );
    }

    // ToString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetImporterCellValue.cell(
                REFERENCE.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=123+456")
                )
            ),
            "A1=A1 \"=123+456\""
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrintableCell() {
        this.treePrintAndCheck(
            SpreadsheetImporterCellValue.cell(
                REFERENCE.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=123+456")
                )
            ),
            "A1\n" +
                "  Cell A1\n" +
                "    Formula\n" +
                "      text:\n" +
                "        \"=123+456\"\n"
        );
    }

    @Test
    public void testTreePrintableFormula() {
        this.treePrintAndCheck(
            SpreadsheetImporterCellValue.formula(
                REFERENCE,
                SpreadsheetFormula.EMPTY.setText("=123+456")
            ),
            "A1\n" +
                "  Formula\n" +
                "    text:\n" +
                "      \"=123+456\"\n"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetImporterCellValue> type() {
        return SpreadsheetImporterCellValue.class;
    }
}
