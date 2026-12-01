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
import walkingkooka.HasValueTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.set.Sets;
import walkingkooka.currency.CurrencyList;
import walkingkooka.currency.HasCurrencyTesting;
import walkingkooka.currency.HasOptionalCurrency;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelectorList;
import walkingkooka.currency.provider.HasOptionalCurrencyExchangeRaterSelectorTesting;
import walkingkooka.datetime.DateTimeSymbolsList;
import walkingkooka.datetime.HasDateTimeSymbolsTesting;
import walkingkooka.io.FileExtension;
import walkingkooka.io.HasFileExtensionTesting;
import walkingkooka.locale.LocaleList;
import walkingkooka.math.DecimalNumberSymbolsList;
import walkingkooka.math.HasDecimalNumberSymbolsTesting;
import walkingkooka.net.header.HasContentTypeTesting;
import walkingkooka.net.header.MediaType;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.format.provider.HasOptionalSpreadsheetFormatterSelectorTesting;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelectorList;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.formula.SpreadsheetFormulaList;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.parser.provider.HasOptionalSpreadsheetParserSelectorTesting;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelectorList;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.text.TextNodeList;
import walkingkooka.tree.text.TextStyleList;
import walkingkooka.validation.HasOptionalValueType;
import walkingkooka.validation.HasOptionalValueTypeTesting;
import walkingkooka.validation.ValueTypeList;
import walkingkooka.validation.provider.HasOptionalValidatorSelectorTesting;
import walkingkooka.validation.provider.ValidatorSelectorList;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellValueKindTest implements TreePrintableTesting,
    HasContentTypeTesting,
    HasCurrencyTesting,
    HasDateTimeSymbolsTesting,
    HasDecimalNumberSymbolsTesting,
    HasFileExtensionTesting,
    HasOptionalCurrencyExchangeRaterSelectorTesting,
    HasOptionalSpreadsheetFormatterSelectorTesting,
    HasOptionalSpreadsheetParserSelectorTesting,
    HasOptionalValidatorSelectorTesting,
    HasOptionalValueTypeTesting,
    HasSpreadsheetCellTesting,
    HasSpreadsheetCellValueKindTesting,
    HasValueTesting,
    ParseStringTesting<SpreadsheetCellValueKind>,
    PublicClassTesting<SpreadsheetCellValueKind> {

    @Test
    public void testCellValue() {
        final Set<Object> values = Sets.hash();
        for (final SpreadsheetCellValueKind kind : SpreadsheetCellValueKind.values()) {
            final Object value = values.add(
                kind.cellValue(SPREADSHEET_CELL)
            );
            this.checkNotEquals(
                Optional.empty(),
                value,
                () -> kind + " value missing returned Optional#empty"
            );

            this.checkEquals(
                true,
                value,
                () -> kind + " returned duplicate value (must be returning wrong property"
            );
        }
    }

    @Test
    public void testCellValueWithCell() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.CELL,
            SPREADSHEET_CELL
        );
    }

    @Test
    public void testCellValueWithCurrency() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            CURRENCY
        );
    }

    @Test
    public void testCellValueWithCurrencyMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SPREADSHEET_CELL.setCurrency(HasOptionalCurrency.NO_CURRENCY),
            null
        );
    }

    @Test
    public void testCellValueWithCurrencyExchangeRater() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            CURRENCY_EXCHANGE_RATER_SELECTOR
        );
    }

    @Test
    public void testCellValueWithCurrencyExchangeRaterMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SPREADSHEET_CELL.setCurrencyExchangeRater(SpreadsheetCell.NO_CURRENCY_EXCHANGE_RATER),
            null
        );
    }

    @Test
    public void testCellValueWithDateTimeSymbols() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testCellValueWithDateTimeSymbolsMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SPREADSHEET_CELL.setDateTimeSymbols(SpreadsheetCell.NO_DATETIME_SYMBOLS),
            null
        );
    }

    @Test
    public void testCellValueWithDecimalNumberSymbols() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testCellValueWithDecimalNumberSymbolsMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SPREADSHEET_CELL.setDecimalNumberSymbols(SpreadsheetCell.NO_DECIMAL_NUMBER_SYMBOLS),
            null
        );
    }

    @Test
    public void testCellValueWithFormula() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SPREADSHEET_CELL.formula()
        );
    }

    @Test
    public void testCellValueWithFormatter() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            FORMATTER_SELECTOR
        );
    }

    @Test
    public void testCellValueWithFormatterMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SPREADSHEET_CELL.setFormatter(SpreadsheetCell.NO_FORMATTER),
            null
        );
    }

    @Test
    public void testCellValueWithLocale() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            LOCALE
        );
    }

    @Test
    public void testCellValueWithLocaleMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SPREADSHEET_CELL.setLocale(SpreadsheetCell.NO_LOCALE),
            null
        );
    }

    @Test
    public void testCellValueWithOutput() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SPREADSHEET_CELL.output()
                .orElse(null)
        );
    }

    @Test
    public void testCellValueWithOutputMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SPREADSHEET_CELL.setOutput(SpreadsheetCell.NO_OUTPUT),
            null
        );
    }

    @Test
    public void testCellValueWithParser() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            PARSER_SELECTOR
        );
    }

    @Test
    public void testCellValueWithParserMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SPREADSHEET_CELL.setParser(SpreadsheetCell.NO_PARSER),
            null
        );
    }

    @Test
    public void testCellValueWithStyle() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SPREADSHEET_CELL.style()
        );
    }

    @Test
    public void testCellValueWithValidator() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            VALIDATOR_SELECTOR
        );
    }

    @Test
    public void testCellValueWithValidatorMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SPREADSHEET_CELL.setValidator(SpreadsheetCell.NO_VALIDATOR),
            null
        );
    }

    @Test
    public void testCellValueWithValue() {
        final Object value = "*OUTPUT*";

        this.cellValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SPREADSHEET_CELL.setFormula(
                SPREADSHEET_CELL.formula()
                    .setValue(
                        Optional.of(value)
                    )
            ),
            value
        );
    }

    @Test
    public void testCellValueWithValueMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SPREADSHEET_CELL.setFormula(
                SpreadsheetFormula.EMPTY
            ),
            null
        );
    }

    @Test
    public void testCellValueWithValueType() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            VALUE_TYPE
        );
    }

    @Test
    public void testCellValueWithValueTypeMissing() {
        this.cellValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SPREADSHEET_CELL.setFormula(
                SPREADSHEET_CELL.formula()
                    .setValueType(HasOptionalValueType.NO_VALUE_TYPE)
            ),
            null
        );
    }

    private void cellValueAndCheck(final SpreadsheetCellValueKind kind,
                                   final Object expected) {
        this.cellValueAndCheck(
            kind,
            SPREADSHEET_CELL,
            expected
        );
    }

    private void cellValueAndCheck(final SpreadsheetCellValueKind kind,
                                   final SpreadsheetCell cell,
                                   final Object expected) {
        this.checkEquals(
            expected,
            kind.cellValue(cell),
            cell::toString
        );
    }

    // fileExtension....................................................................................................

    @Test
    public void testFileExtensionWithCell() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.CELL
        );
    }

    @Test
    public void testFileExtensionWithCurrency() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            "currency"
        );
    }

    @Test
    public void testFileExtensionWithCurrencyExchangeRater() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            "currencyExchangeRater"
        );
    }

    @Test
    public void testFileExtensionWithDateTimeSymbols() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            "dateTimeSymbols"
        );
    }

    @Test
    public void testFileExtensionWithDecimalNumberSymbols() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            "decimalNumberSymbols"
        );
    }

    @Test
    public void testFileExtensionWithFormatter() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            "formatter"
        );
    }

    @Test
    public void testFileExtensionWithFormula() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            "formula"
        );
    }

    @Test
    public void testFileExtensionWithLocale() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            "locale"
        );
    }

    @Test
    public void testFileExtensionWithOutput() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            "output"
        );
    }

    @Test
    public void testFileExtensionWithParser() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.PARSER,
            "parser"
        );
    }

    @Test
    public void testFileExtensionWithStyle() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.STYLE,
            "style"
        );
    }

    @Test
    public void testFileExtensionWithValidator() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            "validator"
        );
    }

    @Test
    public void testFileExtensionWithValue() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.VALUE,
            "value"
        );
    }

    @Test
    public void testFileExtensionWithValueType() {
        this.fileExtensionAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            "valueType"
        );
    }

    // parse............................................................................................................

    @Override
    public void testParseStringEmptyFails() {
        throw new UnsupportedOperationException();
    }

    @Test
    public void testParseWithEmptyString() {
        this.parseStringAndCheck(
            "",
            SpreadsheetCellValueKind.CELL
        );
    }

    @Test
    public void testParseWithCurrencyExchangeRaterString() {
        this.parseStringAndCheck(
            "currencyExchangeRater",
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER
        );
    }

    @Test
    public void testParseWithFormatter() {
        this.parseStringAndCheck(
            "formatter",
            SpreadsheetCellValueKind.FORMATTER
        );
    }

    @Test
    public void testParseWithOutputString() {
        this.parseStringAndCheck(
            "output",
            SpreadsheetCellValueKind.OUTPUT
        );
    }

    @Test
    public void testParseWithValueType() {
        this.parseStringAndCheck(
            "valueType",
            SpreadsheetCellValueKind.VALUE_TYPE
        );
    }

    @Test
    public void testParseWithValueTypeMixedCase() {
        this.parseStringAndCheck(
            "valueTYPE",
            SpreadsheetCellValueKind.VALUE_TYPE
        );
    }

    @Override
    public SpreadsheetCellValueKind parseString(final String text) {
        return SpreadsheetCellValueKind.parse(text);
    }

    // fromFileExtension................................................................................................

    @Test
    public void testFromFileExtensionWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.fromFileExtension(null)
        );
    }

    @Test
    public void testFromFileExtensionWithEmpty() {
        this.fromFileExtensionAndCheck();
    }

    @Test
    public void testFromFileExtensionWithJson() {
        this.fromFileExtensionAndCheck(
            FileExtension.JSON
        );
    }

    @Test
    public void testFromFileExtensionWithTxt() {
        this.fromFileExtensionAndCheck(
            FileExtension.TXT
        );
    }

    @Test
    public void testFromFileExtensionWithSomethingTxt() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("something.txt")
        );
    }

    @Test
    public void testFromFileExtensionWithCurrency() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("currency"),
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    @Test
    public void testFromFileExtensionWithCurrencyMixedCase() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("CuRrEnCy"),
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    @Test
    public void testFromFileExtensionWithCurrencyUpperCase() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("CURRENCY"),
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    @Test
    public void testFromFileExtensionWithCurrencyJson() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("currency.json"),
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    @Test
    public void testFromFileExtensionWithSomethingCurrencyJson() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("something.currency.json"),
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    @Test
    public void testFromFileExtensionWithDateTimeSymbols() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("dateTimeSymbols"),
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testFromFileExtensionWithDecimalNumberSymbols() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("decimalNumberSymbols"),
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testFromFileExtensionWithFormula() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("formula"),
            SpreadsheetCellValueKind.FORMULA
        );
    }

    @Test
    public void testFromFileExtensionWithFormatter() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("formatter"),
            SpreadsheetCellValueKind.FORMATTER
        );
    }

    @Test
    public void testFromFileExtensionWithLocale() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("locale"),
            SpreadsheetCellValueKind.LOCALE
        );
    }

    @Test
    public void testFromFileExtensionWithOutput() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("output"),
            SpreadsheetCellValueKind.OUTPUT
        );
    }

    @Test
    public void testFromFileExtensionWithParser() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("parser"),
            SpreadsheetCellValueKind.PARSER
        );
    }

    @Test
    public void testFromFileExtensionWithStyle() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("style"),
            SpreadsheetCellValueKind.STYLE
        );
    }

    @Test
    public void testFromFileExtensionWithValidator() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("validator"),
            SpreadsheetCellValueKind.VALIDATOR
        );
    }

    @Test
    public void testFromFileExtensionWithValue() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("value"),
            SpreadsheetCellValueKind.VALUE
        );
    }

    @Test
    public void testFromFileExtensionWithValueType() {
        this.fromFileExtensionAndCheck(
            FileExtension.parse("valueType"),
            SpreadsheetCellValueKind.VALUE_TYPE
        );
    }

    private void fromFileExtensionAndCheck() {
        this.fromFileExtensionAndCheck(
            Optional.empty(),
            Optional.empty()
        );
    }

    private void fromFileExtensionAndCheck(final FileExtension fileExtension) {
        this.fromFileExtensionAndCheck(
            Optional.of(fileExtension),
            Optional.empty()
        );
    }

    private void fromFileExtensionAndCheck(final FileExtension fileExtension,
                                           final SpreadsheetCellValueKind expected) {
        this.fromFileExtensionAndCheck(
            Optional.of(fileExtension),
            expected
        );
    }

    private void fromFileExtensionAndCheck(final Optional<FileExtension> fileExtension,
                                           final SpreadsheetCellValueKind expected) {
        this.fromFileExtensionAndCheck(
            fileExtension,
            Optional.of(expected)
        );
    }

    private void fromFileExtensionAndCheck(final Optional<FileExtension> fileExtension,
                                           final Optional<SpreadsheetCellValueKind> expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellValueKind.fromFileExtension(fileExtension),
            fileExtension::toString
        );
    }

    // HasContentType...................................................................................................

    @Test
    public void testContentTypeWithCell() {
        this.contentTypeAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetMediaTypes.MEMORY_CELL
        );
    }

    @Test
    public void testContentTypesForEach() throws Exception {
        for (final SpreadsheetCellValueKind kind : SpreadsheetCellValueKind.values()) {
            this.contentTypeAndCheck(
                kind,
                MediaType.class.cast(
                    SpreadsheetMediaTypes.class.getField(
                        "MEMORY_" +
                            (
                                kind == SpreadsheetCellValueKind.OUTPUT ?
                                    "OUTPUT" :
                                    kind.name()
                            )
                    ).get(null)
                )
            );
        }
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindWhenCell() {
        this.spreadsheetCellValueKindAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellValueKind.CELL
        );
    }

    @Test
    public void testSpreadsheetCellValueKindWhenCurrency() {
        this.spreadsheetCellValueKindAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    // fromList.........................................................................................................

    @Test
    public void testFromListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.fromList(null)
        );
    }

    @Test
    public void testFromListWithArrayList() {
        this.fromListAndCheck(
            Lists.array()
        );
    }

    @Test
    public void testFromListWithSpreadsheetCellList() {
        this.fromListAndCheck(
            SpreadsheetCellList.EMPTY,
            SpreadsheetCellValueKind.CELL
        );
    }

    @Test
    public void testFromListWithCurrencyList() {
        this.fromListAndCheck(
            CurrencyList.EMPTY,
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    @Test
    public void testFromListWithCurrencyExchangeRaterSelectorList() {
        this.fromListAndCheck(
            CurrencyExchangeRaterSelectorList.EMPTY,
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER
        );
    }

    @Test
    public void testFromListWithDateTimeSymbolsList() {
        this.fromListAndCheck(
            DateTimeSymbolsList.EMPTY,
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testFromListWithDecimalNumberSymbolsList() {
        this.fromListAndCheck(
            DecimalNumberSymbolsList.EMPTY,
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testFromListWithSpreadsheetFormatterSelectorList() {
        this.fromListAndCheck(
            SpreadsheetFormatterSelectorList.EMPTY,
            SpreadsheetCellValueKind.FORMATTER
        );
    }

    @Test
    public void testFromListWithSpreadsheetFormulaList() {
        this.fromListAndCheck(
            SpreadsheetFormulaList.EMPTY,
            SpreadsheetCellValueKind.FORMULA
        );
    }

    @Test
    public void testFromListWithLocaleList() {
        this.fromListAndCheck(
            LocaleList.EMPTY,
            SpreadsheetCellValueKind.LOCALE
        );
    }

    @Test
    public void testFromListWithTextNodeList() {
        this.fromListAndCheck(
            TextNodeList.EMPTY,
            SpreadsheetCellValueKind.OUTPUT
        );
    }

    @Test
    public void testFromListWithSpreadsheetParserSelectorList() {
        this.fromListAndCheck(
            SpreadsheetParserSelectorList.EMPTY,
            SpreadsheetCellValueKind.PARSER
        );
    }

    @Test
    public void testFromListWithTextStyleList() {
        this.fromListAndCheck(
            TextStyleList.EMPTY,
            SpreadsheetCellValueKind.STYLE
        );
    }

    @Test
    public void testFromListWithValidatorSelectorList() {
        this.fromListAndCheck(
            ValidatorSelectorList.EMPTY,
            SpreadsheetCellValueKind.VALIDATOR
        );
    }

    @Test
    public void testFromListWithSpreadsheetCellValueList() {
        this.fromListAndCheck(
            SpreadsheetCellValueList.EMPTY,
            SpreadsheetCellValueKind.VALUE
        );
    }

    @Test
    public void testFromListWithValueTypeList() {
        this.fromListAndCheck(
            ValueTypeList.EMPTY,
            SpreadsheetCellValueKind.VALUE_TYPE
        );
    }

    private void fromListAndCheck(final List<?> list) {
        this.fromListAndCheck(
            list,
            Optional.empty()
        );
    }

    private void fromListAndCheck(final List<?> list,
                                  final SpreadsheetCellValueKind expected) {
        this.fromListAndCheck(
            list,
            Optional.of(expected)
        );
    }

    private void fromListAndCheck(final List<?> list,
                                  final Optional<SpreadsheetCellValueKind> expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellValueKind.fromList(list),
            list::toString
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellValueKind> type() {
        return SpreadsheetCellValueKind.class;
    }
}
