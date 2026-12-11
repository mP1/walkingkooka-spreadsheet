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
import walkingkooka.HasValueTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.currency.CurrencyList;
import walkingkooka.currency.HasCurrencyTesting;
import walkingkooka.currency.HasOptionalCurrency;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelectorList;
import walkingkooka.currency.provider.HasOptionalCurrencyExchangeRaterSelectorTesting;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.datetime.DateTimeSymbolsList;
import walkingkooka.datetime.HasDateTimeSymbolsTesting;
import walkingkooka.io.FileExtension;
import walkingkooka.io.HasFileExtensionTesting;
import walkingkooka.locale.LocaleList;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.math.DecimalNumberSymbolsList;
import walkingkooka.math.HasDecimalNumberSymbolsTesting;
import walkingkooka.net.header.HasContentTypeTesting;
import walkingkooka.net.header.MediaType;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.format.provider.HasOptionalSpreadsheetFormatterSelectorTesting;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelectorList;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.formula.SpreadsheetFormulaList;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.parser.provider.HasOptionalSpreadsheetParserSelectorTesting;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelectorList;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToCurrencyMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToDateTimeSymbolsMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToDecimalNumberSymbolsMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToLocaleMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToObjectMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetCellMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetParserSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToTextStyleMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToValidatorSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToValueTypeMap;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.expression.HasExpressionNumberKindTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContextTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContextTesting;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextNodeList;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStyleList;
import walkingkooka.validation.HasOptionalValueType;
import walkingkooka.validation.HasOptionalValueTypeTesting;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.ValueTypeList;
import walkingkooka.validation.provider.HasOptionalValidatorSelectorTesting;
import walkingkooka.validation.provider.ValidatorSelector;
import walkingkooka.validation.provider.ValidatorSelectorList;

import java.util.Currency;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellValueKindTest implements TreePrintableTesting,
    HasContentTypeTesting,
    HasCurrencyTesting,
    HasDateTimeSymbolsTesting,
    HasDecimalNumberSymbolsTesting,
    HasExpressionNumberKindTesting,
    HasFileExtensionTesting,
    HasOptionalCurrencyExchangeRaterSelectorTesting,
    HasOptionalSpreadsheetFormatterSelectorTesting,
    HasOptionalSpreadsheetParserSelectorTesting,
    HasOptionalValidatorSelectorTesting,
    HasOptionalValueTypeTesting,
    HasSpreadsheetCellTesting,
    HasSpreadsheetCellValueKindTesting,
    HasValueTesting,
    JsonNodeMarshallContextTesting,
    JsonNodeUnmarshallContextTesting,
    ParseStringTesting<SpreadsheetCellValueKind>,
    PublicClassTesting<SpreadsheetCellValueKind> {

    // map..............................................................................................................

    @Test
    public void testMapWithCell() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellReferenceToSpreadsheetCellMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    SPREADSHEET_CELL
                )
            )
        );
    }

    @Test
    public void testMapWithCurrency() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellReferenceToCurrencyMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_CURRENCY
                )
            )
        );
    }

    @Test
    public void testMapWithCurrencyExchangeRater() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithDateTimeSymbols() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetCellReferenceToDateTimeSymbolsMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_DATE_TIME_SYMBOLS
                )
            )
        );
    }

    @Test
    public void testMapWithDecimalNumberSymbols() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetCellReferenceToDecimalNumberSymbolsMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_DECIMAL_NUMBER_SYMBOLS
                )
            )
        );
    }

    @Test
    public void testMapWithFormatter() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_FORMATTER_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithLocale() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetCellReferenceToLocaleMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_LOCALE
                )
            )
        );
    }

    @Test
    public void testMapWithOutput() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetCellReferenceToLocaleMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_LOCALE
                )
            )
        );
    }

    @Test
    public void testMapWithParser() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_PARSER_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithStyle() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetCellReferenceToTextStyleMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    TEXT_STYLE
                )
            )
        );
    }

    @Test
    public void testMapWithValidator() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetCellReferenceToValidatorSelectorMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_VALIDATOR_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithValue() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetCellReferenceToObjectMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    Optional.of("Hello")
                )
            )
        );
    }

    @Test
    public void testMapWithValueType() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetCellReferenceToValueTypeMap.with(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_VALUE_TYPE
                )
            )
        );
    }
    
    private <T> void mapAndCheck(final SpreadsheetCellValueKind kind,
                                 final SpreadsheetCellReferenceToMap<T> map) {
        this.mapAndCheck(
            kind,
            new HashMap<>(map),
            Cast.to(map)
        );
    }

    private <T> void mapAndCheck(final SpreadsheetCellValueKind kind,
                                 final Map<SpreadsheetCellReference, T> map,
                                 final SpreadsheetCellReferenceToMap<T> expected) {
        this.checkEquals(
            expected,
            kind.map(
                Cast.to(map)
            )
        );
    }

    // contain..........................................................................................................

    @Test
    public void testContainsWithNull() {
        this.containsAndCheck(
            SpreadsheetCellValueKind.CELL,
            null,
            false
        );
    }

    @Test
    public void testContainsWithCellAndCell() {
        this.containsAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellValueKind.CELL,
            true
        );
    }

    @Test
    public void testContainsWithCellAndCurrency() {
        this.containsAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellValueKind.CURRENCY,
            true
        );
    }

    @Test
    public void testContainsWithCellAndCurrencyExchangeRater() {
        this.containsAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            true
        );
    }

    @Test
    public void testContainsWithCellAndValues() {
        for(final SpreadsheetCellValueKind kind : SpreadsheetCellValueKind.values()) {
            this.containsAndCheck(
                SpreadsheetCellValueKind.CELL,
                kind,
                true
            );
        }
    }

    @Test
    public void testContainsWithCurrencyAndCell() {
        this.containsAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellValueKind.CELL,
            true
        );
    }

    @Test
    public void testContainsWithCurrencyAndCurrency() {
        this.containsAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellValueKind.CURRENCY,
            true
        );
    }

    @Test
    public void testContainsWithCurrencyAndDateTimeSymbols() {
        this.containsAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            false
        );
    }

    private void containsAndCheck(final SpreadsheetCellValueKind kind,
                                  final SpreadsheetCellValueKind contains,
                                  final boolean expected) {
        this.checkEquals(
            expected,
            kind.contains(contains),
            () -> kind + " contains " + contains
        );
    }

    // cellValueType....................................................................................................

    @Test
    public void testCellValueTypeWithCell() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCell.class
        );
    }

    @Test
    public void testCellValueTypeWithCurrency() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            Currency.class
        );
    }

    @Test
    public void testCellValueTypeWithCurrencyExchangeRater() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            CurrencyExchangeRaterSelector.class
        );
    }

    @Test
    public void testCellValueTypeWithDateTimeSymbols() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            DateTimeSymbols.class
        );
    }

    @Test
    public void testCellValueTypeWithDecimalNumberSymbols() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            DecimalNumberSymbols.class
        );
    }

    @Test
    public void testCellValueTypeWithFormatter() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetFormatterSelector.class
        );
    }

    @Test
    public void testCellValueTypeWithFormula() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetFormula.class
        );
    }

    @Test
    public void testCellValueTypeWithLocale() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            Locale.class
        );
    }

    @Test
    public void testCellValueTypeWithOutput() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            TextNode.class
        );
    }

    @Test
    public void testCellValueTypeWithParser() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetParserSelector.class
        );
    }

    @Test
    public void testCellValueTypeWithStyle() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TextStyle.class
        );
    }

    @Test
    public void testCellValueTypeWithValidator() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            ValidatorSelector.class
        );
    }

    @Test
    public void testCellValueTypeWithValue() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Object.class
        );
    }

    @Test
    public void testCellValueTypeWithValueType() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            ValueType.class
        );
    }

    private void cellValueTypeAndCheck(final SpreadsheetCellValueKind kind,
                                       final Class<?> expected) {
        this.checkEquals(
            expected,
            kind.cellValueType(),
            kind::toString
        );
    }

    // cellValue........................................................................................................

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
    public void testCellValueWithFormulaWithOnlyText() {
        final SpreadsheetFormula spreadsheetFormula = SpreadsheetFormula.EMPTY.setText("=1+2");

        this.cellValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetSelection.A1.setFormula(spreadsheetFormula),
            spreadsheetFormula
        );
    }

    @Test
    public void testCellValueWithFormulaWithMoreThanText() {
        final SpreadsheetFormula spreadsheetFormula = SPREADSHEET_CELL.formula();

        // must have value/valuetype etc...
        this.checkNotEquals(
            spreadsheetFormula,
            SpreadsheetFormula.EMPTY.setText(
                spreadsheetFormula.text()
            )
        );

        this.valueTypeAndCheck(
            spreadsheetFormula,
            VALUE_TYPE
        );

        this.cellValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetFormula.EMPTY.setText(
                spreadsheetFormula.text()
            )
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

    // checkValue.......................................................................................................

    @Test
    public void testCheckMapValueCellWithNullFails() {
        this.checkNullValueFails(
            SpreadsheetCellValueKind.CELL,
            "Missing SpreadsheetCell"
        );
    }

    @Test
    public void testCheckMapValueCellWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.CELL,
            "String123",
            "Required SpreadsheetCell got String"
        );
    }

    @Test
    public void testCheckMapValueCellWithCell() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CELL,
            SPREADSHEET_CELL
        );
    }

    @Test
    public void testCheckMapValueCurrencyWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.CURRENCY,
            "String123",
            "Required Currency got String"
        );
    }

    @Test
    public void testCheckMapValueCurrencyWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            null
        );
    }

    @Test
    public void testCheckMapValueCurrencyWithCurrency() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            CURRENCY
        );
    }

    @Test
    public void testCheckMapValueCurrencyExchangeRateWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            "String123",
            "Required CurrencyExchangeRaterSelector got String"
        );
    }

    @Test
    public void testCheckMapValueCurrencyExchangeRateWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            null
        );
    }

    @Test
    public void testCheckMapValueCurrencyExchangeRateWithCurrencyExchangeRateSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            CURRENCY_EXCHANGE_RATER_SELECTOR
        );
    }

    @Test
    public void testCheckMapValueDateTimeSymbolsWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            "String123",
            "Required DateTimeSymbols got String"
        );
    }

    @Test
    public void testCheckMapValueDateTimeSymbolsWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            null
        );
    }

    @Test
    public void testCheckMapValueDateTimeSymbolsWithDateTimeSymbols() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testCheckMapValueDecimalNumberSymbolsWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            "String123",
            "Required DecimalNumberSymbols got String"
        );
    }

    @Test
    public void testCheckMapValueDecimalNumberSymbolsWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            null
        );
    }

    @Test
    public void testCheckMapValueDecimalNumberSymbolsWithDecimalNumberSymbols() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testCheckMapValueFormatterWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.FORMATTER,
            "String123",
            "Required SpreadsheetFormatterSelector got String"
        );
    }

    @Test
    public void testCheckMapValueFormatterWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            null
        );
    }

    @Test
    public void testCheckMapValueFormatterWithSpreadsheetFormatterSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            FORMATTER_SELECTOR
        );
    }

    @Test
    public void testCheckMapValueFormulaWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.FORMULA,
            "String123",
            "Required SpreadsheetFormula got String"
        );
    }

    @Test
    public void testCheckMapValueFormulaWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            null
        );
    }

    @Test
    public void testCheckMapValueFormulaWithSpreadsheetFormula() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetFormula.EMPTY
        );
    }

    @Test
    public void testCheckMapValueLocaleWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.LOCALE,
            "String123",
            "Required Locale got String"
        );
    }

    @Test
    public void testCheckMapValueLocaleWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            null
        );
    }

    @Test
    public void testCheckMapValueLocaleWithLocale() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            LOCALE
        );
    }

    @Test
    public void testCheckMapValueOutputWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.OUTPUT,
            "String123",
            "Required TextNode got String"
        );
    }

    @Test
    public void testCheckMapValueOutputWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            null
        );
    }

    @Test
    public void testCheckMapValueOutputWithTextNode() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            TextNode.text("***OUTPUT***")
        );
    }

    @Test
    public void testCheckMapValueParserWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.PARSER,
            "String123",
            "Required SpreadsheetParserSelector got String"
        );
    }

    @Test
    public void testCheckMapValueParserWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            null
        );
    }

    @Test
    public void testCheckMapValueParserWithSpreadsheetParserSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            PARSER_SELECTOR
        );
    }

    @Test
    public void testCheckMapValueStyleWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.STYLE,
            "String123",
            "Required TextStyle got String"
        );
    }

    @Test
    public void testCheckMapValueStyleWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.STYLE,
            null
        );
    }

    @Test
    public void testCheckMapValueStyleWithSpreadsheetStyleSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TEXT_STYLE
        );
    }

    @Test
    public void testCheckMapValueValidatorWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.VALIDATOR,
            "String123",
            "Required ValidatorSelector got String"
        );
    }

    @Test
    public void testCheckMapValueValidatorWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            null
        );
    }

    @Test
    public void testCheckMapValueValidatorWithSpreadsheetValidatorSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            VALIDATOR_SELECTOR
        );
    }

    @Test
    public void testCheckMapValueValueWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            null
        );
    }

    @Test
    public void testCheckMapValueValueWithNonNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            "***VALUE***"
        );
    }

    @Test
    public void testCheckMapValueValueTypeWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.VALUE_TYPE,
            "String123",
            "Required ValueType got String"
        );
    }

    @Test
    public void testCheckMapValueValueTypeWithNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            null
        );
    }

    @Test
    public void testCheckMapValueValueTypeWithValueType() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            VALUE_TYPE
        );
    }

    private void checkNullValueFails(final SpreadsheetCellValueKind kind,
                                     final String expected) {
        this.getMessageAndCheck(
            assertThrows(
                NullPointerException.class,
                () -> kind.checkMapValue(null)
            ),
            expected
        );
    }

    private void checkMapValueFails(final SpreadsheetCellValueKind kind,
                                    final Object value,
                                    final String expected) {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> kind.checkMapValue(value)
            ),
            expected
        );
    }

    private void checkMapValueAndCheck(final SpreadsheetCellValueKind kind,
                                       final Object value) {
        kind.checkMapValue(value);
    }

    // spreadsheetCell..................................................................................................

    @Test
    public void testSpreadsheetCellWithNullSpreadsheetCellReferenceFails() {
        for(final SpreadsheetCellValueKind kind : SpreadsheetCellValueKind.values()) {
            assertThrows(
                NullPointerException.class,
                () -> kind.spreadsheetCell(
                    null,
                    null
                )
            );
        }
    }

    @Test
    public void testSpreadsheetCellWithDifferentSpreadsheetCellReferenceFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> SpreadsheetCellValueKind.CELL.spreadsheetCell(
                    SpreadsheetSelection.A1,
                    SpreadsheetSelection.parseCell("B2")
                        .setFormula(SpreadsheetFormula.EMPTY)
                )
            ),
            "Different SpreadsheetCell B2 and $A$1"
        );
    }

    @Test
    public void testSpreadsheetCellWithCellAndSpreadsheetCell() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetSelection.A1,
            SPREADSHEET_CELL,
            SPREADSHEET_CELL
        );
    }

    @Test
    public void testSpreadsheetCellWithCellAndNullSpreadsheetCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.CELL.spreadsheetCell(
                SpreadsheetSelection.A1,
                null
            )
        );
    }

    @Test
    public void testSpreadsheetCellWithCurrency() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetSelection.A1,
            CURRENCY,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrency(OPTIONAL_CURRENCY)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullCurrency() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithCurrencyExchangeRater() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetSelection.A1,
            CURRENCY_EXCHANGE_RATER_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrencyExchangeRater(OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullCurrencyExchangeRater() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithDateTimeSymbols() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetSelection.A1,
            DATE_TIME_SYMBOLS,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setDateTimeSymbols(OPTIONAL_DATE_TIME_SYMBOLS)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullDateTimeSymbols() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithDecimalNumberSymbols() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetSelection.A1,
            DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setDecimalNumberSymbols(OPTIONAL_DECIMAL_NUMBER_SYMBOLS)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullDecimalNumberSymbols() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithFormatter() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetSelection.A1,
            FORMATTER_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setFormatter(OPTIONAL_FORMATTER_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullFormatter() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithFormula() {
        final SpreadsheetFormula formula = SpreadsheetFormula.EMPTY.setText("=1+2+3");

        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetSelection.A1,
            formula,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setFormula(formula)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullFormula() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithLocale() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetSelection.A1,
            LOCALE,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setLocale(OPTIONAL_LOCALE)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullLocale() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithOutput() {
        final TextNode output = TextNode.text("**OUTPUT**");
        
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SpreadsheetSelection.A1,
            output,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setOutput(
                    Optional.of(output)
                )
        );
    }

    @Test
    public void testSpreadsheetCellWithNullOutput() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithParser() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetSelection.A1,
            PARSER_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setParser(OPTIONAL_PARSER_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullParser() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithStyle() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetSelection.A1,
            TEXT_STYLE,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setStyle(TEXT_STYLE)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullStyle() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithValidator() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetSelection.A1,
            VALIDATOR_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setValidator(OPTIONAL_VALIDATOR_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellWithNullValidator() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithValue() {
        final Object value = "***value***";
        
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetSelection.A1,
            value,
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Optional.of(value)
                )
            )
        );
    }

    @Test
    public void testSpreadsheetCellWithNullValue() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellWithValueType() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetSelection.A1,
            VALUE_TYPE,
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValueType(OPTIONAL_VALUE_TYPE)
            )
        );
    }

    @Test
    public void testSpreadsheetCellWithNullValueType() {
        this.spreadsheetCellReferenceAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }
    
    private void spreadsheetCellReferenceAndCheck(final SpreadsheetCellValueKind kind,
                                                  final SpreadsheetCellReference spreadsheetCellReference,
                                                  final Object value,
                                                  final SpreadsheetCell expected) {
        this.checkEquals(
            expected,
            kind.spreadsheetCell(
                spreadsheetCellReference,
                value
            ),
            () -> kind + " spreadsheetCellReference " + spreadsheetCellReference + " AND " + value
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
    public void testParseWithUnknownFileExtensionFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> SpreadsheetCellValueKind.parse("unknown")
            ),
            "Unknown file extension \"unknown\""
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

    // marshall.........................................................................................................

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindCellFails() {
        assertThrows(
            UnsupportedOperationException.class,
            () -> SpreadsheetCellValueKind.CELL.marshallMap(
                Maps.empty(),
                JSON_NODE_MARSHALL_CONTEXT
            )
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindCurrency() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            CURRENCY,
            null,
            "{\n" +
                "  \"A1\": \"AUD\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindCurrencyExchangeRater() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            CURRENCY_EXCHANGE_RATER_SELECTOR,
            null,
            "{\n" +
                "  \"A1\": \"test-currency-exchange-rater-111\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindDateTimeSymbols() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            DATE_TIME_SYMBOLS,
            null,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"ampms\": [\n" +
                "      \"am\",\n" +
                "      \"pm\"\n" +
                "    ],\n" +
                "    \"monthNames\": [\n" +
                "      \"January\",\n" +
                "      \"February\",\n" +
                "      \"March\",\n" +
                "      \"April\",\n" +
                "      \"May\",\n" +
                "      \"June\",\n" +
                "      \"July\",\n" +
                "      \"August\",\n" +
                "      \"September\",\n" +
                "      \"October\",\n" +
                "      \"November\",\n" +
                "      \"December\"\n" +
                "    ],\n" +
                "    \"monthNameAbbreviations\": [\n" +
                "      \"Jan.\",\n" +
                "      \"Feb.\",\n" +
                "      \"Mar.\",\n" +
                "      \"Apr.\",\n" +
                "      \"May\",\n" +
                "      \"Jun.\",\n" +
                "      \"Jul.\",\n" +
                "      \"Aug.\",\n" +
                "      \"Sep.\",\n" +
                "      \"Oct.\",\n" +
                "      \"Nov.\",\n" +
                "      \"Dec.\"\n" +
                "    ],\n" +
                "    \"weekDayNames\": [\n" +
                "      \"Sunday\",\n" +
                "      \"Monday\",\n" +
                "      \"Tuesday\",\n" +
                "      \"Wednesday\",\n" +
                "      \"Thursday\",\n" +
                "      \"Friday\",\n" +
                "      \"Saturday\"\n" +
                "    ],\n" +
                "    \"weekDayNameAbbreviations\": [\n" +
                "      \"Sun.\",\n" +
                "      \"Mon.\",\n" +
                "      \"Tue.\",\n" +
                "      \"Wed.\",\n" +
                "      \"Thu.\",\n" +
                "      \"Fri.\",\n" +
                "      \"Sat.\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindDecimalNumberSymbols() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            DECIMAL_NUMBER_SYMBOLS,
            null,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindFormatter() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            FORMATTER_SELECTOR,
            null,
            "{\n" +
                "  \"A1\": \"formatter-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindFormulaWithOnlyText() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetFormula.EMPTY.setText("=1+2"),
            null,
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindFormulaWithManyProperties() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetFormula.EMPTY.setText("=1+2")
                .setValue(
                    Optional.of("*** VALUE ***")
                ).setValueType(OPTIONAL_VALUE_TYPE),
            null,
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindLocale() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            LOCALE,
            null,
            "{\n" +
                "  \"A1\": \"en-AU\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindOutput() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            TextNode.text("Hello"),
            null,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindOutput2() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            TextNode.text("Hello"),
            TextNode.text("World")
                .setTextStyle(TEXT_STYLE),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  \"B2\": {\n" +
                "    \"type\": \"text-style-node\",\n" +
                "    \"value\": {\n" +
                "      \"styles\": {\n" +
                "        \"color\": \"black\"\n" +
                "      },\n" +
                "      \"children\": [\n" +
                "        {\n" +
                "          \"type\": \"text\",\n" +
                "          \"value\": \"World\"\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindParser() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.PARSER,
            PARSER_SELECTOR,
            null,
            "{\n" +
                "  \"A1\": \"parser-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindStyle() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.PARSER,
            TEXT_STYLE,
            null,
            "{\n" +
                "  \"A1\": \"color: black\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindValidator() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            VALIDATOR_SELECTOR,
            null,
            "{\n" +
                "  \"A1\": \"absolute-url\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindValue() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.VALUE,
            EXPRESSION_NUMBER_KIND.create(123.5),
            null,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"expression-number\",\n" +
                "    \"value\": \"123.5\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallMapWhenSpreadsheetCellValueKindValueType() {
        this.marshallMapAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            VALUE_TYPE,
            null,
            "{\n" +
                "  \"A1\": \"Text\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    private void marshallMapAndCheck(final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                     final Object value1,
                                     final Object value2,
                                     final String expected) {
        this.marshallMapAndCheck(
            spreadsheetCellValueKind,
            Maps.of(
                SpreadsheetSelection.A1,
                value1,
                SpreadsheetSelection.parseCell("B2"),
                value2
            ),
            expected
        );
    }

    private void marshallMapAndCheck(final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                     final Map<SpreadsheetCellReference, Object> map,
                                     final String expected) {
        this.marshallMapAndCheck(
            spreadsheetCellValueKind,
            map,
            JsonNode.parse(expected)
        );
    }

    private void marshallMapAndCheck(final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                     final Map<SpreadsheetCellReference, Object> map,
                                     final JsonNode expected) {
        this.checkEquals(
            expected,
            spreadsheetCellValueKind.marshallMap(
                map,
                JSON_NODE_MARSHALL_CONTEXT
            ),
            () -> spreadsheetCellValueKind + " " + map
        );
    }

    // unmarshallMap....................................................................................................

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindCellFails() {
        assertThrows(
            UnsupportedOperationException.class,
            () -> SpreadsheetCellValueKind.CELL.unmarshallMap(
                JsonNode.object(),
                JSON_NODE_UNMARSHALL_CONTEXT
            )
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindCurrency() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            "{\n" +
                "  \"A1\": \"AUD\",\n" +
                "  \"B2\": null\n" +
                "}",
            CURRENCY,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindCurrencyExchangeRater() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            "{\n" +
                "  \"A1\": \"test-currency-exchange-rater-111\",\n" +
                "  \"B2\": null\n" +
                "}",
            CURRENCY_EXCHANGE_RATER_SELECTOR,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindDateTimeSymbols() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"ampms\": [\n" +
                "      \"am\",\n" +
                "      \"pm\"\n" +
                "    ],\n" +
                "    \"monthNames\": [\n" +
                "      \"January\",\n" +
                "      \"February\",\n" +
                "      \"March\",\n" +
                "      \"April\",\n" +
                "      \"May\",\n" +
                "      \"June\",\n" +
                "      \"July\",\n" +
                "      \"August\",\n" +
                "      \"September\",\n" +
                "      \"October\",\n" +
                "      \"November\",\n" +
                "      \"December\"\n" +
                "    ],\n" +
                "    \"monthNameAbbreviations\": [\n" +
                "      \"Jan.\",\n" +
                "      \"Feb.\",\n" +
                "      \"Mar.\",\n" +
                "      \"Apr.\",\n" +
                "      \"May\",\n" +
                "      \"Jun.\",\n" +
                "      \"Jul.\",\n" +
                "      \"Aug.\",\n" +
                "      \"Sep.\",\n" +
                "      \"Oct.\",\n" +
                "      \"Nov.\",\n" +
                "      \"Dec.\"\n" +
                "    ],\n" +
                "    \"weekDayNames\": [\n" +
                "      \"Sunday\",\n" +
                "      \"Monday\",\n" +
                "      \"Tuesday\",\n" +
                "      \"Wednesday\",\n" +
                "      \"Thursday\",\n" +
                "      \"Friday\",\n" +
                "      \"Saturday\"\n" +
                "    ],\n" +
                "    \"weekDayNameAbbreviations\": [\n" +
                "      \"Sun.\",\n" +
                "      \"Mon.\",\n" +
                "      \"Tue.\",\n" +
                "      \"Wed.\",\n" +
                "      \"Thu.\",\n" +
                "      \"Fri.\",\n" +
                "      \"Sat.\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            DATE_TIME_SYMBOLS,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindDecimalNumberSymbols() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            DECIMAL_NUMBER_SYMBOLS,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindFormatter() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            "{\n" +
                "  \"A1\": \"formatter-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}",
            FORMATTER_SELECTOR,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindFormulaOnlyText() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetFormula.EMPTY.setText("=1+2"),
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindFormula() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"text\": \"=1+2\",\n" +
                "    \"valueType\": \"Text\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetFormula.EMPTY.setText("=1+2"),
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindLocale() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            "{\n" +
                "  \"A1\": \"en-AU\",\n" +
                "  \"B2\": null\n" +
                "}",
            LOCALE,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindOutput() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            TextNode.text("Hello"),
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindOutput2() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  \"B2\": {\n" +
                "    \"type\": \"text-style-node\",\n" +
                "    \"value\": {\n" +
                "      \"styles\": {\n" +
                "        \"color\": \"black\"\n" +
                "      },\n" +
                "      \"children\": [\n" +
                "        {\n" +
                "          \"type\": \"text\",\n" +
                "          \"value\": \"World\"\n" +
                "        }\n" +
                "      ]\n" +
                "    }\n" +
                "  }\n" +
                "}",
            TextNode.text("Hello"),
            TextNode.text("World")
                .setTextStyle(TEXT_STYLE)
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindParser() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.PARSER,
            "{\n" +
                "  \"A1\": \"parser-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}",
            PARSER_SELECTOR,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindStyle() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.STYLE,
            "{\n" +
                "  \"A1\": \"color: black\",\n" +
                "  \"B2\": null\n" +
                "}",
            TEXT_STYLE,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindValidator() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            "{\n" +
                "  \"A1\": \"absolute-url\",\n" +
                "  \"B2\": null\n" +
                "}",
            VALIDATOR_SELECTOR,
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindValue() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.VALUE,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"expression-number\",\n" +
                "    \"value\": \"123.5\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            EXPRESSION_NUMBER_KIND.create(123.5),
            null
        );
    }

    @Test
    public void testUnmarshallMapWhenSpreadsheetCellValueKindValueType() {
        this.unmarshallMapAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            "{\n" +
                "  \"A1\": \"Text\",\n" +
                "  \"B2\": null\n" +
                "}",
            VALUE_TYPE,
            null
        );
    }

    private void unmarshallMapAndCheck(final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                       final String json,
                                       final Object expectedValue1,
                                       final Object expectedValue2) {
        this.unmarshallMapAndCheck(
            spreadsheetCellValueKind,
            json,
            Maps.of(
                SpreadsheetSelection.A1,
                expectedValue1,
                SpreadsheetSelection.parseCell("B2"),
                expectedValue2
            )
        );
    }

    private void unmarshallMapAndCheck(final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                       final String json,
                                       final Map<SpreadsheetCellReference, Object> expected) {
        this.unmarshallMapAndCheck(
            spreadsheetCellValueKind,
            JsonNode.parse(json),
            expected
        );
    }

    private void unmarshallMapAndCheck(final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                       final JsonNode jsonNode,
                                       final Map<SpreadsheetCellReference, Object> expected) {
        this.checkEquals(
            expected,
            spreadsheetCellValueKind.unmarshallMap(
                jsonNode,
                JSON_NODE_UNMARSHALL_CONTEXT
            ),
            () -> spreadsheetCellValueKind + " " + jsonNode
        );
    }

    // unmarshall.......................................................................................................

    @Test
    public void testUnmarshallWithNullJsonNodeFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.CELL.unmarshall(
                null,
                JSON_NODE_UNMARSHALL_CONTEXT
            )
        );
    }

    @Test
    public void testUnmarshallWithNullContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.CELL.unmarshall(
                JsonNode.nullNode(),
                null
            )
        );
    }

    @Test
    public void testUnmarshallCell() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.CELL,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Text\"\n" +
                "    },\n" +
                "    \"currency\": \"AUD\",\n" +
                "    \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"am\",\n" +
                "        \"pm\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan.\",\n" +
                "        \"Feb.\",\n" +
                "        \"Mar.\",\n" +
                "        \"Apr.\",\n" +
                "        \"May\",\n" +
                "        \"Jun.\",\n" +
                "        \"Jul.\",\n" +
                "        \"Aug.\",\n" +
                "        \"Sep.\",\n" +
                "        \"Oct.\",\n" +
                "        \"Nov.\",\n" +
                "        \"Dec.\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun.\",\n" +
                "        \"Mon.\",\n" +
                "        \"Tue.\",\n" +
                "        \"Wed.\",\n" +
                "        \"Thu.\",\n" +
                "        \"Fri.\",\n" +
                "        \"Sat.\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"e\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"formatter-selector-111\",\n" +
                "    \"locale\": \"en-AU\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*output*\"\n" +
                "    },\n" +
                "    \"parser\": \"parser-selector-111\",\n" +
                "    \"style\": \"color: black\",\n" +
                "    \"validator\": \"absolute-url\"\n" +
                "  },\n" +
                "  \"B2\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Number\"\n" +
                "    },\n" +
                "    \"currency\": \"NZD\",\n" +
                "    \"currencyExchangeRater\": \"test-different-currency-exchange-rater-222\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"AM\",\n" +
                "        \"PM\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan\",\n" +
                "        \"Feb\",\n" +
                "        \"Mar\",\n" +
                "        \"Apr\",\n" +
                "        \"May\",\n" +
                "        \"Jun\",\n" +
                "        \"Jul\",\n" +
                "        \"Aug\",\n" +
                "        \"Sep\",\n" +
                "        \"Oct\",\n" +
                "        \"Nov\",\n" +
                "        \"Dec\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun\",\n" +
                "        \"Mon\",\n" +
                "        \"Tue\",\n" +
                "        \"Wed\",\n" +
                "        \"Thu\",\n" +
                "        \"Fri\",\n" +
                "        \"Sat\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"different-formatter-selector-222\",\n" +
                "    \"locale\": \"en-NZ\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*different-output*\"\n" +
                "    },\n" +
                "    \"parser\": \"different-parser-selector-222\",\n" +
                "    \"style\": \"color: white\",\n" +
                "    \"validator\": \"email-address\"\n" +
                "  }\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setCells(
                Sets.of(
                    SPREADSHEET_CELL,
                    DIFFERENT_SPREADSHEET_CELL
                )
            )
        );
    }

    private final static SpreadsheetCellReference B2 = SpreadsheetSelection.parseCell("B2");

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindCurrency() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            "{\n" +
                "  \"A1\": \"AUD\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        CURRENCY,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindCurrencyExchangeRater() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            "{\n" +
                "  \"A1\": \"test-currency-exchange-rater-111\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        CURRENCY_EXCHANGE_RATER_SELECTOR,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindDateTimeSymbols() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"ampms\": [\n" +
                "      \"am\",\n" +
                "      \"pm\"\n" +
                "    ],\n" +
                "    \"monthNames\": [\n" +
                "      \"January\",\n" +
                "      \"February\",\n" +
                "      \"March\",\n" +
                "      \"April\",\n" +
                "      \"May\",\n" +
                "      \"June\",\n" +
                "      \"July\",\n" +
                "      \"August\",\n" +
                "      \"September\",\n" +
                "      \"October\",\n" +
                "      \"November\",\n" +
                "      \"December\"\n" +
                "    ],\n" +
                "    \"monthNameAbbreviations\": [\n" +
                "      \"Jan.\",\n" +
                "      \"Feb.\",\n" +
                "      \"Mar.\",\n" +
                "      \"Apr.\",\n" +
                "      \"May\",\n" +
                "      \"Jun.\",\n" +
                "      \"Jul.\",\n" +
                "      \"Aug.\",\n" +
                "      \"Sep.\",\n" +
                "      \"Oct.\",\n" +
                "      \"Nov.\",\n" +
                "      \"Dec.\"\n" +
                "    ],\n" +
                "    \"weekDayNames\": [\n" +
                "      \"Sunday\",\n" +
                "      \"Monday\",\n" +
                "      \"Tuesday\",\n" +
                "      \"Wednesday\",\n" +
                "      \"Thursday\",\n" +
                "      \"Friday\",\n" +
                "      \"Saturday\"\n" +
                "    ],\n" +
                "    \"weekDayNameAbbreviations\": [\n" +
                "      \"Sun.\",\n" +
                "      \"Mon.\",\n" +
                "      \"Tue.\",\n" +
                "      \"Wed.\",\n" +
                "      \"Thu.\",\n" +
                "      \"Fri.\",\n" +
                "      \"Sat.\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DATE_TIME_SYMBOLS)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        DATE_TIME_SYMBOLS,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindDecimalNumberSymbols() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        DECIMAL_NUMBER_SYMBOLS,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindFormatter() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            "{\n" +
                "  \"A1\": \"formatter-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMATTER)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        FORMATTER_SELECTOR,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindFormula() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        SpreadsheetFormula.EMPTY.setText("=1+2"),
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindFormulaWithTextAndOtherProperties() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"text\": \"=1+2\",\n" +
                "    \"valueType\": \"text\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        SpreadsheetFormula.EMPTY.setText("=1+2"),
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindLocale() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            "{\n" +
                "  \"A1\": \"en-AU\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        LOCALE,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindOutput() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.OUTPUT)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        TextNode.text("Hello"),
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindParser() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.PARSER,
            "{\n" +
                "  \"A1\": \"parser-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.PARSER)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        PARSER_SELECTOR,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindStyle() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.STYLE,
            "{\n" +
                "  \"A1\": \"color: black\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        TEXT_STYLE,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindValidator() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            "{\n" +
                "  \"A1\": \"absolute-url\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALIDATOR)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        VALIDATOR_SELECTOR,
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindValue() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.VALUE,
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"expression-number\",\n" +
                "    \"value\": \"123.5\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        EXPRESSION_NUMBER_KIND.create(123.5),
                        B2,
                        null
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindValueType() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            "{\n" +
                "  \"A1\": \"Text\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        VALUE_TYPE,
                        B2,
                        null
                    )
                )
        );
    }

    private void unmarshallAndCheck(final SpreadsheetCellValueKind kind,
                                    final String json,
                                    final SpreadsheetCellRange expected) {
        this.unmarshallAndCheck(
            kind,
            JsonNode.parse(json),
            expected
        );
    }

    private void unmarshallAndCheck(final SpreadsheetCellValueKind kind,
                                    final JsonNode jsonNode,
                                    final SpreadsheetCellRange expected) {
        this.checkEquals(
            expected,
            kind.unmarshall(
                jsonNode,
                JSON_NODE_UNMARSHALL_CONTEXT
            )
        );
    }

    // marshall.........................................................................................................

    @Test
    public void testMarshallWithNullJsonNodeFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.CELL.marshall(
                null,
                JSON_NODE_MARSHALL_CONTEXT
            )
        );
    }

    @Test
    public void testMarshallWithNullContextFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.CELL.marshall(
                SpreadsheetCellRange.EMPTY,
                null
            )
        );
    }

    @Test
    public void testMarshallCell() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellRange.EMPTY.setCells(
                Sets.of(
                    SPREADSHEET_CELL,
                    DIFFERENT_SPREADSHEET_CELL
                )
            ),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Text\"\n" +
                "    },\n" +
                "    \"currency\": \"AUD\",\n" +
                "    \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"am\",\n" +
                "        \"pm\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan.\",\n" +
                "        \"Feb.\",\n" +
                "        \"Mar.\",\n" +
                "        \"Apr.\",\n" +
                "        \"May\",\n" +
                "        \"Jun.\",\n" +
                "        \"Jul.\",\n" +
                "        \"Aug.\",\n" +
                "        \"Sep.\",\n" +
                "        \"Oct.\",\n" +
                "        \"Nov.\",\n" +
                "        \"Dec.\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun.\",\n" +
                "        \"Mon.\",\n" +
                "        \"Tue.\",\n" +
                "        \"Wed.\",\n" +
                "        \"Thu.\",\n" +
                "        \"Fri.\",\n" +
                "        \"Sat.\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"e\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"formatter-selector-111\",\n" +
                "    \"locale\": \"en-AU\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*output*\"\n" +
                "    },\n" +
                "    \"parser\": \"parser-selector-111\",\n" +
                "    \"style\": \"color: black\",\n" +
                "    \"validator\": \"absolute-url\"\n" +
                "  },\n" +
                "  \"B2\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Number\"\n" +
                "    },\n" +
                "    \"currency\": \"NZD\",\n" +
                "    \"currencyExchangeRater\": \"test-different-currency-exchange-rater-222\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"AM\",\n" +
                "        \"PM\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan\",\n" +
                "        \"Feb\",\n" +
                "        \"Mar\",\n" +
                "        \"Apr\",\n" +
                "        \"May\",\n" +
                "        \"Jun\",\n" +
                "        \"Jul\",\n" +
                "        \"Aug\",\n" +
                "        \"Sep\",\n" +
                "        \"Oct\",\n" +
                "        \"Nov\",\n" +
                "        \"Dec\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun\",\n" +
                "        \"Mon\",\n" +
                "        \"Tue\",\n" +
                "        \"Wed\",\n" +
                "        \"Thu\",\n" +
                "        \"Fri\",\n" +
                "        \"Sat\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"different-formatter-selector-222\",\n" +
                "    \"locale\": \"en-NZ\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*different-output*\"\n" +
                "    },\n" +
                "    \"parser\": \"different-parser-selector-222\",\n" +
                "    \"style\": \"color: white\",\n" +
                "    \"validator\": \"email-address\"\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindCurrency() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        CURRENCY,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"AUD\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindCurrencyExchangeRater() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        CURRENCY_EXCHANGE_RATER_SELECTOR,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"test-currency-exchange-rater-111\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindDateTimeSymbols() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DATE_TIME_SYMBOLS)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        DATE_TIME_SYMBOLS,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"ampms\": [\n" +
                "      \"am\",\n" +
                "      \"pm\"\n" +
                "    ],\n" +
                "    \"monthNames\": [\n" +
                "      \"January\",\n" +
                "      \"February\",\n" +
                "      \"March\",\n" +
                "      \"April\",\n" +
                "      \"May\",\n" +
                "      \"June\",\n" +
                "      \"July\",\n" +
                "      \"August\",\n" +
                "      \"September\",\n" +
                "      \"October\",\n" +
                "      \"November\",\n" +
                "      \"December\"\n" +
                "    ],\n" +
                "    \"monthNameAbbreviations\": [\n" +
                "      \"Jan.\",\n" +
                "      \"Feb.\",\n" +
                "      \"Mar.\",\n" +
                "      \"Apr.\",\n" +
                "      \"May\",\n" +
                "      \"Jun.\",\n" +
                "      \"Jul.\",\n" +
                "      \"Aug.\",\n" +
                "      \"Sep.\",\n" +
                "      \"Oct.\",\n" +
                "      \"Nov.\",\n" +
                "      \"Dec.\"\n" +
                "    ],\n" +
                "    \"weekDayNames\": [\n" +
                "      \"Sunday\",\n" +
                "      \"Monday\",\n" +
                "      \"Tuesday\",\n" +
                "      \"Wednesday\",\n" +
                "      \"Thursday\",\n" +
                "      \"Friday\",\n" +
                "      \"Saturday\"\n" +
                "    ],\n" +
                "    \"weekDayNameAbbreviations\": [\n" +
                "      \"Sun.\",\n" +
                "      \"Mon.\",\n" +
                "      \"Tue.\",\n" +
                "      \"Wed.\",\n" +
                "      \"Thu.\",\n" +
                "      \"Fri.\",\n" +
                "      \"Sat.\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindDecimalNumberSymbols() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        DECIMAL_NUMBER_SYMBOLS,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindFormatter() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMATTER)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        FORMATTER_SELECTOR,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"formatter-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindFormula() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        SpreadsheetFormula.EMPTY.setText("=1+2"),
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindLocale() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        LOCALE,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"en-AU\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindOutput() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.OUTPUT)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        TextNode.text("Hello"),
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindParser() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.PARSER)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        PARSER_SELECTOR,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"parser-selector-111\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindStyle() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        TEXT_STYLE,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"color: black\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindValidator() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALIDATOR)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        VALIDATOR_SELECTOR,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"absolute-url\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindValue() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        EXPRESSION_NUMBER_KIND.create(123.5),
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"expression-number\",\n" +
                "    \"value\": \"123.5\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindValueType() {
        this.marshallAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        VALUE_TYPE,
                        B2,
                        null
                    )
                ),
            "{\n" +
                "  \"A1\": \"Text\",\n" +
                "  \"B2\": null\n" +
                "}"
        );
    }

    private void marshallAndCheck(final SpreadsheetCellValueKind kind,
                                  final SpreadsheetCellRange spreadsheetCellRange,
                                  final String expected) {
        this.marshallAndCheck(
            kind,
            spreadsheetCellRange,
            JsonNode.parse(expected)
        );
    }

    private void marshallAndCheck(final SpreadsheetCellValueKind kind,
                                  final SpreadsheetCellRange spreadsheetCellRange,
                                  final JsonNode expected) {
        this.checkEquals(
            expected,
            kind.marshall(
                spreadsheetCellRange,
                JSON_NODE_MARSHALL_CONTEXT
            ),
            () -> kind + " " + spreadsheetCellRange
        );
    }

    // marshallUnmarshall...............................................................................................

    @Test
    public void testMarshallUnmarshallCell() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.CELL);
    }

    @Test
    public void testMarshallUnmarshallCurrency() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.CURRENCY);
    }

    @Test
    public void testMarshallUnmarshallCurrencyExchangeRater() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER);
    }

    @Test
    public void testMarshallUnmarshallDateTimeSymbols() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.DATE_TIME_SYMBOLS);
    }

    @Test
    public void testMarshallUnmarshallDecimalNumberSymbols() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS);
    }

    @Test
    public void testMarshallUnmarshallFormatter() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.FORMATTER);
    }

    @Test
    public void testMarshallUnmarshallFormula() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.FORMULA);
    }

    @Test
    public void testMarshallUnmarshallLocale() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.LOCALE);
    }

    @Test
    public void testMarshallUnmarshallOutput() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.OUTPUT);
    }

    @Test
    public void testMarshallUnmarshallParser() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.PARSER);
    }

    @Test
    public void testMarshallUnmarshallStyle() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.STYLE);
    }

    @Test
    public void testMarshallUnmarshallValidator() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.VALIDATOR);
    }

    @Test
    public void testMarshallUnmarshallValue() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.VALUE);
    }

    @Test
    public void testMarshallUnmarshallValueType() {
        this.marshallUnmarshallAndCheck(SpreadsheetCellValueKind.VALUE_TYPE);
    }

    private void marshallUnmarshallAndCheck(final SpreadsheetCellValueKind kind) {
        this.marshallUnmarshallAndCheck(
            kind,
            SpreadsheetCellRange.EMPTY.setCells(
                Sets.of(
                    SPREADSHEET_CELL,
                    DIFFERENT_SPREADSHEET_CELL
                )
            ).setSpreadsheetCellValueKind(kind)
        );
    }

    private void marshallUnmarshallAndCheck(final SpreadsheetCellValueKind kind,
                                            final SpreadsheetCellRange spreadsheetCellRange) {
        this.checkEquals(
            spreadsheetCellRange,
            kind.unmarshall(
                kind.marshall(
                    spreadsheetCellRange,
                    JSON_NODE_MARSHALL_CONTEXT
                ),
                JSON_NODE_UNMARSHALL_CONTEXT
            )
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellValueKind> type() {
        return SpreadsheetCellValueKind.class;
    }
}
