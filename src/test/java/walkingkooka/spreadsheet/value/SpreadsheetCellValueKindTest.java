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
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.ListTesting;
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
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.format.provider.HasOptionalSpreadsheetFormatterSelectorTesting;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelectorList;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.formula.SpreadsheetFormulaList;
import walkingkooka.spreadsheet.parser.provider.HasOptionalSpreadsheetParserSelectorTesting;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelectorList;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.CharSequences;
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
    ListTesting,
    JsonNodeMarshallContextTesting,
    JsonNodeUnmarshallContextTesting,
    ParseStringTesting<SpreadsheetCellValueKind>,
    PublicClassTesting<SpreadsheetCellValueKind> {

    private final static Optional<Object> OPTIONAL_VALUE = Optional.of("***value***");

    // emptyList........................................................................................................

    @Test
    public void testListAllEmpty() {
        for (final SpreadsheetCellValueKind kind : SpreadsheetCellValueKind.values()) {
            this.isEmptyAndCheck(
                kind.emptyList(),
                true
            );
        }
    }

    @Test
    public void testListWhenCell() {
        SpreadsheetCellValueKind.CELL.emptyList()
            .concat(SPREADSHEET_CELL);
    }

    @Test
    public void testListWhenCurrency() {
        SpreadsheetCellValueKind.CURRENCY.emptyList()
            .concat(CURRENCY);
    }

    @Test
    public void testListWhenCurrencyExchangeRater() {
        SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER.emptyList()
            .concat(CURRENCY_EXCHANGE_RATER_SELECTOR);
    }

    @Test
    public void testListWhenDateTimeSymbols() {
        SpreadsheetCellValueKind.DATE_TIME_SYMBOLS.emptyList()
            .concat(DATE_TIME_SYMBOLS);
    }

    @Test
    public void testListWhenDecimalNumberSymbols() {
        SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS.emptyList()
            .concat(DECIMAL_NUMBER_SYMBOLS);
    }

    @Test
    public void testListWhenFormatter() {
        SpreadsheetCellValueKind.FORMATTER.emptyList()
            .concat(FORMATTER_SELECTOR);
    }

    @Test
    public void testListWhenFormula() {
        SpreadsheetCellValueKind.FORMULA.emptyList()
            .concat(FORMULA);
    }

    @Test
    public void testListWhenLocale() {
        SpreadsheetCellValueKind.LOCALE.emptyList()
            .concat(LOCALE);
    }

    @Test
    public void testListWhenOutput() {
        SpreadsheetCellValueKind.OUTPUT.emptyList()
            .concat(OUTPUT);
    }

    @Test
    public void testListWhenParser() {
        SpreadsheetCellValueKind.PARSER.emptyList()
            .concat(PARSER_SELECTOR);
    }

    @Test
    public void testListWhenStyle() {
        SpreadsheetCellValueKind.STYLE.emptyList()
            .concat(TEXT_STYLE);
    }

    @Test
    public void testListWhenValidator() {
        SpreadsheetCellValueKind.VALIDATOR.emptyList()
            .concat(VALIDATOR_SELECTOR);
    }

    @Test
    public void testListWhenValue() {
        SpreadsheetCellValueKind.VALUE.emptyList()
            .concat(123);
    }

    @Test
    public void testListWhenValueType() {
        SpreadsheetCellValueKind.VALUE_TYPE.emptyList()
            .concat(VALUE_TYPE);
    }

    // map..............................................................................................................

    @Test
    public void testMapWithCell() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellReferenceToSpreadsheetCellMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToCurrencyMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToDateTimeSymbolsMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToDecimalNumberSymbolsMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToTextStyleMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToValidatorSelectorMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToObjectMap.EMPTY.setMap(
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
            SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(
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

    // fromCellValueType................................................................................................

    @Test
    public void testFromCellValueTypeWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.fromCellValueType(null)
        );
    }

    @Test
    public void testFromCellValueTypeWithEmpty() {
        this.fromCellValueTypeAndCheck("");
    }

    @Test
    public void testFromCellValueTypeWithUnknown() {
        this.fromCellValueTypeAndCheck("???");
    }

    @Test
    public void testFromCellValueTypeWithWrongCase() {
        this.fromCellValueTypeAndCheck("CURRENCY");
    }

    @Test
    public void testFromCellValueTypeWithCell() {
        this.fromCellValueTypeAndCheck(
            SpreadsheetCell.class.getName(),
            SpreadsheetCellValueKind.CELL
        );
    }

    @Test
    public void testFromCellValueTypeWithCurrency() {
        this.fromCellValueTypeAndCheck(
            Currency.class.getName(),
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    private void fromCellValueTypeAndCheck(final String cellValueType) {
        this.fromCellValueTypeAndCheck(
            cellValueType,
            Optional.empty()
        );
    }

    private void fromCellValueTypeAndCheck(final String cellValueType,
                                           final SpreadsheetCellValueKind expected) {
        this.fromCellValueTypeAndCheck(
            cellValueType,
            Optional.of(expected)
        );
    }

    private void fromCellValueTypeAndCheck(final String cellValueType,
                                           final Optional<SpreadsheetCellValueKind> expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellValueKind.fromCellValueType(cellValueType)
        );
    }

    // cellValueType....................................................................................................

    @Test
    public void testSpreadsheetCellValueTypeWithCell() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCell.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithCurrency() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            Currency.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithCurrencyExchangeRater() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            CurrencyExchangeRaterSelector.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithDateTimeSymbols() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            DateTimeSymbols.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithDecimalNumberSymbols() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            DecimalNumberSymbols.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithFormatter() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetFormatterSelector.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithFormula() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetFormula.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithLocale() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            Locale.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithOutput() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            TextNode.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithParser() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetParserSelector.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithStyle() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TextStyle.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithValidator() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            ValidatorSelector.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithValue() {
        this.cellValueTypeAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Object.class
        );
    }

    @Test
    public void testSpreadsheetCellValueTypeWithValueType() {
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

    // valueMapType.....................................................................................................

    @Test
    public void testValueMapTypeWithCell() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellReferenceToSpreadsheetCellMap.class
        );
    }

    @Test
    public void testValueMapTypeWithCurrency() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellReferenceToCurrencyMap.class
        );
    }

    @Test
    public void testValueMapTypeWithCurrencyExchangeRater() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.class
        );
    }

    @Test
    public void testValueMapTypeWithDateTimeSymbols() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetCellReferenceToDateTimeSymbolsMap.class
        );
    }

    @Test
    public void testValueMapTypeWithDecimalNumberSymbols() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetCellReferenceToDecimalNumberSymbolsMap.class
        );
    }

    @Test
    public void testValueMapTypeWithFormatter() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.class
        );
    }

    @Test
    public void testValueMapTypeWithFormula() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetCellReferenceToSpreadsheetFormulaMap.class
        );
    }

    @Test
    public void testValueMapTypeWithLocale() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetCellReferenceToLocaleMap.class
        );
    }

    @Test
    public void testValueMapTypeWithOutput() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SpreadsheetCellReferenceToTextNodeMap.class
        );
    }

    @Test
    public void testValueMapTypeWithParser() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.class
        );
    }

    @Test
    public void testValueMapTypeWithStyle() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetCellReferenceToTextStyleMap.class
        );
    }

    @Test
    public void testValueMapTypeWithValidator() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetCellReferenceToValidatorSelectorMap.class
        );
    }

    @Test
    public void testValueMapTypeWithValue() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetCellReferenceToObjectMap.class
        );
    }

    @Test
    public void testValueMapTypeWithValueType() {
        this.valueMapTypeAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetCellReferenceToValueTypeMap.class
        );
    }

    private void valueMapTypeAndCheck(final SpreadsheetCellValueKind kind,
                                      final Class<? extends SpreadsheetCellReferenceToMap<?>> expected) {
        this.checkEquals(
            expected,
            kind.valueMapType(),
            kind::toString
        );
    }

    // spreadsheetCellValue.............................................................................................

    @Test
    public void testSpreadsheetCellValue() {
        final Set<Object> values = Sets.hash();
        for (final SpreadsheetCellValueKind kind : SpreadsheetCellValueKind.values()) {
            final Object value = values.add(
                kind.spreadsheetCellValue(SPREADSHEET_CELL)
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
    public void testSpreadsheetCellValueWithCell() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.CELL,
            SPREADSHEET_CELL
        );
    }

    @Test
    public void testSpreadsheetCellValueWithCurrency() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            CURRENCY
        );
    }

    @Test
    public void testSpreadsheetCellValueWithCurrencyMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SPREADSHEET_CELL.setCurrency(HasOptionalCurrency.NO_CURRENCY),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithCurrencyExchangeRater() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            CURRENCY_EXCHANGE_RATER_SELECTOR
        );
    }

    @Test
    public void testSpreadsheetCellValueWithCurrencyExchangeRaterMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SPREADSHEET_CELL.setCurrencyExchangeRater(SpreadsheetCell.NO_CURRENCY_EXCHANGE_RATER),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithDateTimeSymbols() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testSpreadsheetCellValueWithDateTimeSymbolsMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SPREADSHEET_CELL.setDateTimeSymbols(SpreadsheetCell.NO_DATETIME_SYMBOLS),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithDecimalNumberSymbols() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testSpreadsheetCellValueWithDecimalNumberSymbolsMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SPREADSHEET_CELL.setDecimalNumberSymbols(SpreadsheetCell.NO_DECIMAL_NUMBER_SYMBOLS),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithFormulaWithOnlyText() {
        final SpreadsheetFormula spreadsheetFormula = SpreadsheetFormula.EMPTY.setText("=1+2");

        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetSelection.A1.setFormula(spreadsheetFormula),
            spreadsheetFormula
        );
    }

    @Test
    public void testSpreadsheetCellValueWithFormulaWithMoreThanText() {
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

        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetFormula.EMPTY.setText(
                spreadsheetFormula.text()
            )
        );
    }

    @Test
    public void testSpreadsheetCellValueWithFormatter() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            FORMATTER_SELECTOR
        );
    }

    @Test
    public void testSpreadsheetCellValueWithFormatterMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SPREADSHEET_CELL.setFormatter(SpreadsheetCell.NO_FORMATTER),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithLocale() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            LOCALE
        );
    }

    @Test
    public void testSpreadsheetCellValueWithLocaleMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SPREADSHEET_CELL.setLocale(SpreadsheetCell.NO_LOCALE),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithOutput() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SPREADSHEET_CELL.output()
                .orElse(null)
        );
    }

    @Test
    public void testSpreadsheetCellValueWithOutputMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SPREADSHEET_CELL.setOutput(SpreadsheetCell.NO_OUTPUT),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithParser() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            PARSER_SELECTOR
        );
    }

    @Test
    public void testSpreadsheetCellValueWithParserMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SPREADSHEET_CELL.setParser(SpreadsheetCell.NO_PARSER),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithStyle() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SPREADSHEET_CELL.style()
        );
    }

    @Test
    public void testSpreadsheetCellValueWithValidator() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            VALIDATOR_SELECTOR
        );
    }

    @Test
    public void testSpreadsheetCellValueWithValidatorMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SPREADSHEET_CELL.setValidator(SpreadsheetCell.NO_VALIDATOR),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithValue() {
        final Object value = "*OUTPUT*";

        this.spreadsheetCellValueAndCheck(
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
    public void testSpreadsheetCellValueWithValueMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SPREADSHEET_CELL.setFormula(
                SpreadsheetFormula.EMPTY
            ),
            null
        );
    }

    @Test
    public void testSpreadsheetCellValueWithValueType() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            VALUE_TYPE
        );
    }

    @Test
    public void testSpreadsheetCellValueWithValueTypeMissing() {
        this.spreadsheetCellValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SPREADSHEET_CELL.setFormula(
                SPREADSHEET_CELL.formula()
                    .setValueType(HasOptionalValueType.NO_VALUE_TYPE)
            ),
            null
        );
    }

    private void spreadsheetCellValueAndCheck(final SpreadsheetCellValueKind kind,
                                              final Object expected) {
        this.spreadsheetCellValueAndCheck(
            kind,
            SPREADSHEET_CELL,
            expected
        );
    }

    private void spreadsheetCellValueAndCheck(final SpreadsheetCellValueKind kind,
                                              final SpreadsheetCell cell,
                                              final Object expected) {
        this.checkEquals(
            expected,
            kind.spreadsheetCellValue(cell),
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
            "Required Optional<Currency> got String"
        );
    }

    @Test
    public void testCheckMapValueCurrencyWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueCurrencyWithCurrency() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            OPTIONAL_CURRENCY
        );
    }

    @Test
    public void testCheckMapValueCurrencyExchangeRateWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            "String123",
            "Required Optional<CurrencyExchangeRaterSelector> got String"
        );
    }

    @Test
    public void testCheckMapValueCurrencyExchangeRateWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueCurrencyExchangeRateWithCurrencyExchangeRateSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR
        );
    }

    @Test
    public void testCheckMapValueDateTimeSymbolsWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            "String123",
            "Required Optional<DateTimeSymbols> got String"
        );
    }

    @Test
    public void testCheckMapValueDateTimeSymbolsWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueDateTimeSymbolsWithDateTimeSymbols() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            OPTIONAL_DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testCheckMapValueDecimalNumberSymbolsWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            "String123",
            "Required Optional<DecimalNumberSymbols> got String"
        );
    }

    @Test
    public void testCheckMapValueDecimalNumberSymbolsWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueDecimalNumberSymbolsWithDecimalNumberSymbols() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            OPTIONAL_DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testCheckMapValueFormatterWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.FORMATTER,
            "String123",
            "Required Optional<SpreadsheetFormatterSelector> got String"
        );
    }

    @Test
    public void testCheckMapValueFormatterWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueFormatterWithSpreadsheetFormatterSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            OPTIONAL_FORMATTER_SELECTOR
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
            "Required Optional<Locale> got String"
        );
    }

    @Test
    public void testCheckMapValueLocaleWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueLocaleWithLocale() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            OPTIONAL_LOCALE
        );
    }

    @Test
    public void testCheckMapValueOutputWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.OUTPUT,
            "String123",
            "Required Optional<TextNode> got String"
        );
    }

    @Test
    public void testCheckMapValueOutputWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueOutputWithTextNode() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            OPTIONAL_OUTPUT
        );
    }

    @Test
    public void testCheckMapValueParserWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.PARSER,
            "String123",
            "Required Optional<SpreadsheetParserSelector> got String"
        );
    }

    @Test
    public void testCheckMapValueParserWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueParserWithSpreadsheetParserSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            OPTIONAL_PARSER_SELECTOR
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
    public void testCheckMapValueStyleWithStyle() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.STYLE,
           TEXT_STYLE
        );
    }

    @Test
    public void testCheckMapValueStyleWithStyleEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TextStyle.EMPTY
        );
    }

    @Test
    public void testCheckMapValueValidatorWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.VALIDATOR,
            "String123",
            "Required Optional<ValidatorSelector> got String"
        );
    }

    @Test
    public void testCheckMapValueValidatorWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueValidatorWithSpreadsheetValidatorSelector() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            OPTIONAL_VALIDATOR_SELECTOR
        );
    }

    @Test
    public void testCheckMapValueValueWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueValueWithNonNull() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Optional.of("***value***")
        );
    }

    @Test
    public void testCheckMapValueValueTypeWithStringFails() {
        this.checkMapValueFails(
            SpreadsheetCellValueKind.VALUE_TYPE,
            "String123",
            "Required Optional<ValueType> got String"
        );
    }

    @Test
    public void testCheckMapValueValueTypeWithOptionalEmpty() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            Optional.empty()
        );
    }

    @Test
    public void testCheckMapValueValueTypeWithValueType() {
        this.checkMapValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            OPTIONAL_VALUE_TYPE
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
        this.checkMapValueAndCheck(
            kind,
            value,
            value
        );
    }

    private void checkMapValueAndCheck(final SpreadsheetCellValueKind kind,
                                       final Object value,
                                       final Object expected) {
        this.checkEquals(
            expected,
            kind.checkMapValue(value),
            () -> kind + " " + CharSequences.quoteIfChars(value)
        );
    }

    // mapValueToDelimiterStringListElement.............................................................................

    @Test
    public void testMapValueToDelimiterStringListElementWhenSpreadsheetCellAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CELL,
            SPREADSHEET_CELL,
            DelimiterSeparatedValuesKind.COMMA,
            SPREADSHEET_CELL.toDelimiterStringList(DelimiterSeparatedValuesKind.COMMA)
                .text()
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenSpreadsheetCellAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CELL,
            SPREADSHEET_CELL,
            DelimiterSeparatedValuesKind.PIPE,
            SPREADSHEET_CELL.toDelimiterStringList(DelimiterSeparatedValuesKind.PIPE)
                .text()
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenSpreadsheetCellAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CELL,
            SPREADSHEET_CELL,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            SPREADSHEET_CELL.toDelimiterStringList(DelimiterSeparatedValuesKind.SEMI_COLON)
                .text()
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenSpreadsheetCellAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CELL,
            SPREADSHEET_CELL,
            DelimiterSeparatedValuesKind.TAB,
            SPREADSHEET_CELL.toDelimiterStringList(DelimiterSeparatedValuesKind.TAB)
                .text()
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            OPTIONAL_CURRENCY,
            DelimiterSeparatedValuesKind.COMMA,
            "AUD"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            OPTIONAL_CURRENCY,
            DelimiterSeparatedValuesKind.PIPE,
            "AUD"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            OPTIONAL_CURRENCY,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "AUD"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            OPTIONAL_CURRENCY,
            DelimiterSeparatedValuesKind.TAB,
            "AUD"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
            DelimiterSeparatedValuesKind.COMMA,
            "test-currency-exchange-rater-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
            DelimiterSeparatedValuesKind.PIPE,
            "test-currency-exchange-rater-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "test-currency-exchange-rater-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
            DelimiterSeparatedValuesKind.TAB,
            "test-currency-exchange-rater-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenCurrencyExchangeRaterNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            OPTIONAL_DATE_TIME_SYMBOLS,
            DelimiterSeparatedValuesKind.COMMA,
            "\"am,pm\",\"January,February,March,April,May,June,July,August,September,October,November,December\",\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\",\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\",\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            OPTIONAL_DATE_TIME_SYMBOLS,
            DelimiterSeparatedValuesKind.PIPE,
            "\"am|pm\"|\"January|February|March|April|May|June|July|August|September|October|November|December\"|\"Jan.|Feb.|Mar.|Apr.|May|Jun.|Jul.|Aug.|Sep.|Oct.|Nov.|Dec.\"|\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"|\"Sun.|Mon.|Tue.|Wed.|Thu.|Fri.|Sat.\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            OPTIONAL_DATE_TIME_SYMBOLS,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"am;pm\";\"January;February;March;April;May;June;July;August;September;October;November;December\";\"Jan.;Feb.;Mar.;Apr.;May;Jun.;Jul.;Aug.;Sep.;Oct.;Nov.;Dec.\";\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\";\"Sun.;Mon.;Tue.;Wed.;Thu.;Fri.;Sat.\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsNoneAndSemDateTimeSymbolsiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            OPTIONAL_DATE_TIME_SYMBOLS,
            DelimiterSeparatedValuesKind.TAB,
            "\"am\tpm\"\t\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\t\"Jan.\tFeb.\tMar.\tApr.\tMay\tJun.\tJul.\tAug.\tSep.\tOct.\tNov.\tDec.\"\t\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\t\"Sun.\tMon.\tTue.\tWed.\tThu.\tFri.\tSat.\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDateTimeSymbolsNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
            DelimiterSeparatedValuesKind.COMMA,
            "-,+,0,$,.,e,\",\",∞,.,NaN,%,‰"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
            DelimiterSeparatedValuesKind.PIPE,
            "-|+|0|$|.|e|,|∞|.|NaN|%|‰"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "-;+;0;$;.;e;,;∞;.;NaN;%;‰"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsNoneAndSemDecimalNumberSymbolsiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
            DelimiterSeparatedValuesKind.TAB,
            "-\t+\t0\t$\t.\te\t,\t∞\t.\tNaN\t%\t‰"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenDecimalNumberSymbolsNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            OPTIONAL_FORMATTER_SELECTOR,
            DelimiterSeparatedValuesKind.COMMA,
            "formatter-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            OPTIONAL_FORMATTER_SELECTOR,
            DelimiterSeparatedValuesKind.PIPE,
            "formatter-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            OPTIONAL_FORMATTER_SELECTOR,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "formatter-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            OPTIONAL_FORMATTER_SELECTOR,
            DelimiterSeparatedValuesKind.TAB,
            "formatter-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormatterNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    private final static SpreadsheetFormula FORMULA = SpreadsheetFormula.EMPTY.setText("=1+2");

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormulaAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            FORMULA,
            DelimiterSeparatedValuesKind.COMMA,
            "=1+2"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormulaAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            FORMULA,
            DelimiterSeparatedValuesKind.PIPE,
            "=1+2"
        );
    }


    @Test
    public void testMapValueToDelimiterStringListElementWhenFormulaAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            FORMULA,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "=1+2"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenFormulaAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            FORMULA,
            DelimiterSeparatedValuesKind.TAB,
            "=1+2"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            OPTIONAL_LOCALE,
            DelimiterSeparatedValuesKind.COMMA,
            "en-AU"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            OPTIONAL_LOCALE,
            DelimiterSeparatedValuesKind.PIPE,
            "en-AU"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            OPTIONAL_LOCALE,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "en-AU"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            OPTIONAL_LOCALE,
            DelimiterSeparatedValuesKind.TAB,
            "en-AU"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenLocaleNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            OPTIONAL_OUTPUT,
            DelimiterSeparatedValuesKind.COMMA,
            "{\n" +
                "  \"type\": \"text\",\n" +
                "  \"value\": \"*output*\"\n" +
                "}"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            OPTIONAL_OUTPUT,
            DelimiterSeparatedValuesKind.PIPE,
            "{\n" +
                "  \"type\": \"text\",\n" +
                "  \"value\": \"*output*\"\n" +
                "}"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            OPTIONAL_OUTPUT,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "{\n" +
                "  \"type\": \"text\",\n" +
                "  \"value\": \"*output*\"\n" +
                "}"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            OPTIONAL_OUTPUT,
            DelimiterSeparatedValuesKind.TAB,
            "{\n" +
                "  \"type\": \"text\",\n" +
                "  \"value\": \"*output*\"\n" +
                "}"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenOutputNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenParserAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.PARSER,
            OPTIONAL_PARSER_SELECTOR,
            DelimiterSeparatedValuesKind.COMMA,
            "parser-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenParserNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.PARSER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenParserAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.PARSER,
            OPTIONAL_PARSER_SELECTOR,
            DelimiterSeparatedValuesKind.PIPE,
            "parser-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenParserNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.PARSER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenParserAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.PARSER,
            OPTIONAL_PARSER_SELECTOR,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "parser-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenParserNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.PARSER,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenParserAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.PARSER,
            OPTIONAL_PARSER_SELECTOR,
            DelimiterSeparatedValuesKind.TAB,
            "parser-selector-111"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenStyleAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TEXT_STYLE,
            DelimiterSeparatedValuesKind.COMMA,
            "color: black"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenStyleAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TEXT_STYLE,
            DelimiterSeparatedValuesKind.PIPE,
            "color: black"
        );
    }


    @Test
    public void testMapValueToDelimiterStringListElementWhenStyleAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TEXT_STYLE,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "color: black"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenStyleAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.STYLE,
            TEXT_STYLE,
            DelimiterSeparatedValuesKind.TAB,
            "color: black"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValidatorAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            OPTIONAL_VALIDATOR_SELECTOR,
            DelimiterSeparatedValuesKind.COMMA,
            "absolute-url"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValidatorNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValidatorAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            OPTIONAL_VALIDATOR_SELECTOR,
            DelimiterSeparatedValuesKind.PIPE,
            "absolute-url"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValidatorNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValidatorAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            OPTIONAL_VALIDATOR_SELECTOR,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "absolute-url"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValidatorNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValidatorAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            OPTIONAL_VALIDATOR_SELECTOR,
            DelimiterSeparatedValuesKind.TAB,
            "absolute-url"
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            OPTIONAL_VALUE,
            DelimiterSeparatedValuesKind.COMMA,
            "\"***value***\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            OPTIONAL_VALUE,
            DelimiterSeparatedValuesKind.PIPE,
            "\"***value***\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            OPTIONAL_VALUE,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"***value***\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            OPTIONAL_VALUE,
            DelimiterSeparatedValuesKind.TAB,
            "\"***value***\""
        );
    }

    @Test
    public void testMapValueToDelimiterStringListElementWhenValueNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            OPTIONAL_VALUE_TYPE,
            DelimiterSeparatedValuesKind.COMMA,
            "Text"
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeNoneAndComma() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.COMMA,
            ""
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            OPTIONAL_VALUE_TYPE,
            DelimiterSeparatedValuesKind.PIPE,
            "Text"
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeNoneAndPipe() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.PIPE,
            ""
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            OPTIONAL_VALUE_TYPE,
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "Text"
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeNoneAndSemiColon() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            ""
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            OPTIONAL_VALUE_TYPE,
            DelimiterSeparatedValuesKind.TAB,
            "Text"
        );
    }

    @Test
    public void testMapValueTypeToDelimiterStringListElementWhenValueTypeNoneAndTab() {
        this.mapValueToDelimiterStringListElementAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            Optional.empty(),
            DelimiterSeparatedValuesKind.TAB,
            ""
        );
    }

    private void mapValueToDelimiterStringListElementAndCheck(final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                                              final Object value,
                                                              final DelimiterSeparatedValuesKind<?> delimiterSeparatedValuesKind,
                                                              final String expected) {
        if (Optional.empty().equals(value)) {
            this.checkEquals(
                "",
                expected,
                "Expect empty string when value is Optional#empty"
            );
        }

        this.checkEquals(
            expected,
            spreadsheetCellValueKind.mapValueToDelimiterStringListElement(
                value,
                delimiterSeparatedValuesKind
            ),
            () -> spreadsheetCellValueKind + " mapValueToDelimiterStringListElement " + CharSequences.quoteIfChars(value) + " " + delimiterSeparatedValuesKind
        );
    }

    // spreadsheetCellSetValue..........................................................................................

    @Test
    public void testSpreadsheetCellSetValueWithNullSpreadsheetCellReferenceFails() {
        for(final SpreadsheetCellValueKind kind : SpreadsheetCellValueKind.values()) {
            assertThrows(
                NullPointerException.class,
                () -> kind.spreadsheetCellSetValue(
                    null,
                    null
                )
            );
        }
    }

    @Test
    public void testSpreadsheetCellSetValueWithDifferentSpreadsheetCellReferenceFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> SpreadsheetCellValueKind.CELL.spreadsheetCellSetValue(
                    SpreadsheetSelection.A1,
                    SpreadsheetSelection.parseCell("B2")
                        .setFormula(SpreadsheetFormula.EMPTY)
                )
            ),
            "Different SpreadsheetCell B2 and A1"
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithCellAndSpreadsheetCell() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetSelection.A1,
            SPREADSHEET_CELL,
            SPREADSHEET_CELL
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithCellAndNullSpreadsheetCellFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueKind.CELL.spreadsheetCellSetValue(
                SpreadsheetSelection.A1,
                null
            )
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithCurrency() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetSelection.A1,
            OPTIONAL_CURRENCY,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrency(OPTIONAL_CURRENCY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithCurrencyOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_CURRENCY,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithCurrencyExchangeRater() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetSelection.A1,
            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrencyExchangeRater(OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithCurrencyExchangeRaterOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_CURRENCY_EXCHANGE_RATER_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithDateTimeSymbols() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetSelection.A1,
            OPTIONAL_DATE_TIME_SYMBOLS,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setDateTimeSymbols(OPTIONAL_DATE_TIME_SYMBOLS)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithDateTimeSymbolsOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_DATETIME_SYMBOLS,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithDecimalNumberSymbols() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetSelection.A1,
            OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setDecimalNumberSymbols(OPTIONAL_DECIMAL_NUMBER_SYMBOLS)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithDecimalNumberSymbolsOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithFormatter() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetSelection.A1,
            OPTIONAL_FORMATTER_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setFormatter(OPTIONAL_FORMATTER_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithFormatterOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_FORMATTER,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithFormula() {
        final SpreadsheetFormula formula = SpreadsheetFormula.EMPTY.setText("=1+2+3");

        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetSelection.A1,
            formula,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setFormula(formula)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithNullFormula() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetSelection.A1,
            null,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithLocale() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetSelection.A1,
            OPTIONAL_LOCALE,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setLocale(OPTIONAL_LOCALE)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithLocaleOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_LOCALE,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithOutput() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SpreadsheetSelection.A1,
            OPTIONAL_OUTPUT,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setOutput(OPTIONAL_OUTPUT)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithOutputOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.OUTPUT,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_OUTPUT,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithParser() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetSelection.A1,
            OPTIONAL_PARSER_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setParser(OPTIONAL_PARSER_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithParserOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_PARSER,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithStyle() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetSelection.A1,
            TEXT_STYLE,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setStyle(TEXT_STYLE)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithValidator() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetSelection.A1,
            OPTIONAL_VALIDATOR_SELECTOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setValidator(OPTIONAL_VALIDATOR_SELECTOR)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithValidatorOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_VALIDATOR,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithValue() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetSelection.A1,
            OPTIONAL_VALUE,
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValue(OPTIONAL_VALUE)
            )
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithValueOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetSelection.A1,
            Optional.empty(),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithValueType() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetSelection.A1,
            OPTIONAL_VALUE_TYPE,
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValueType(OPTIONAL_VALUE_TYPE)
            )
        );
    }

    @Test
    public void testSpreadsheetCellSetValueWithValueTypeOptionalEmpty() {
        this.spreadsheetCellSetValueAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetSelection.A1,
            SpreadsheetCell.NO_VALUE_TYPE,
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
        );
    }
    
    private void spreadsheetCellSetValueAndCheck(final SpreadsheetCellValueKind kind,
                                                 final SpreadsheetCellReference spreadsheetCellReference,
                                                 final Object value,
                                                 final SpreadsheetCell expected) {
        this.checkEquals(
            expected,
            kind.spreadsheetCellSetValue(
                spreadsheetCellReference,
                value
            ),
            () -> kind + " spreadsheetCellSetValue " + spreadsheetCellReference + " AND " + value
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
                        OPTIONAL_CURRENCY,
                        B2,
                        Optional.empty()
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
                        OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_CURRENCY_EXCHANGE_RATER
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
                        OPTIONAL_DATE_TIME_SYMBOLS,
                        B2,
                        SpreadsheetCell.NO_DATETIME_SYMBOLS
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
                        OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                        B2,
                        SpreadsheetCell.NO_DECIMAL_NUMBER_SYMBOLS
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
                        OPTIONAL_FORMATTER_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_FORMATTER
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
                "  \"B2\": \"\"\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        SpreadsheetFormula.EMPTY.setText("=1+2"),
                        B2,
                        SpreadsheetFormula.EMPTY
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
                "  \"B2\": \"\"\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        SpreadsheetFormula.EMPTY.setText("=1+2"),
                        B2,
                        SpreadsheetFormula.EMPTY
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
                        OPTIONAL_LOCALE,
                        B2,
                        SpreadsheetCell.NO_LOCALE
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
                "    \"value\": \"*output*\"\n" +
                "  },\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.OUTPUT)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        OPTIONAL_OUTPUT,
                        B2,
                        SpreadsheetCell.NO_OUTPUT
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
                        OPTIONAL_PARSER_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_PARSER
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
                "  \"B2\": \"\"\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        TEXT_STYLE,
                        B2,
                        SpreadsheetCell.NO_STYLE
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
                        OPTIONAL_VALIDATOR_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_VALIDATOR
                    )
                )
        );
    }

    @Test
    public void testUnmarshallWhenSpreadsheetCellValueKindValue() {
        this.unmarshallAndCheck(
            SpreadsheetCellValueKind.VALUE,
            "{\n" +
                "  \"A1\": \"***value***\",\n" +
                "  \"B2\": null\n" +
                "}",
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE)
                .setValue(
                    Maps.of(
                        SpreadsheetSelection.A1,
                        OPTIONAL_VALUE,
                        B2,
                        SpreadsheetFormula.NO_VALUE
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
                        OPTIONAL_VALUE_TYPE,
                        B2,
                        SpreadsheetCell.NO_VALUE_TYPE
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
                        OPTIONAL_CURRENCY,
                        B2,
                        SpreadsheetCell.NO_CURRENCY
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
                        OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_CURRENCY_EXCHANGE_RATER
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
                        OPTIONAL_DATE_TIME_SYMBOLS,
                        B2,
                        SpreadsheetCell.NO_DATETIME_SYMBOLS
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
                        OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                        B2,
                        SpreadsheetCell.NO_DECIMAL_NUMBER_SYMBOLS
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
                        OPTIONAL_FORMATTER_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_FORMATTER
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
                        SpreadsheetFormula.EMPTY
                    )
                ),
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"B2\": \"\"\n" +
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
                        OPTIONAL_LOCALE,
                        B2,
                        SpreadsheetCell.NO_LOCALE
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
                        OPTIONAL_OUTPUT,
                        B2,
                        SpreadsheetCell.NO_OUTPUT
                    )
                ),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"*output*\"\n" +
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
                        OPTIONAL_PARSER_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_PARSER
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
                        SpreadsheetCell.NO_STYLE
                    )
                ),
            "{\n" +
                "  \"A1\": \"color: black\",\n" +
                "  \"B2\": \"\"\n" +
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
                        OPTIONAL_VALIDATOR_SELECTOR,
                        B2,
                        SpreadsheetCell.NO_VALIDATOR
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
                        OPTIONAL_VALUE,
                        B2,
                        SpreadsheetFormula.NO_VALUE
                    )
                ),
            "{\n" +
                "  \"A1\": \"***value***\",\n" +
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
                        OPTIONAL_VALUE_TYPE,
                        B2,
                        SpreadsheetCell.NO_VALUE_TYPE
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
