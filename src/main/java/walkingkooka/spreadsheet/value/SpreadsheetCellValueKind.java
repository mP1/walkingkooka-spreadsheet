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
import walkingkooka.collect.map.Maps;
import walkingkooka.currency.CurrencyList;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelectorList;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.datetime.DateTimeSymbolsList;
import walkingkooka.io.FileExtension;
import walkingkooka.io.HasFileExtension;
import walkingkooka.locale.LocaleList;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.math.DecimalNumberSymbolsList;
import walkingkooka.net.header.HasContentType;
import walkingkooka.net.header.MediaType;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToCurrencyMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToDateTimeSymbolsMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToDecimalNumberSymbolsMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToLocaleMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToObjectMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetCellMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetFormulaMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToSpreadsheetParserSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToTextNodeMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToTextStyleMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToValidatorSelectorMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellReferenceToValueTypeMap;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellSet;
import walkingkooka.text.CaseKind;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonObject;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextNodeList;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStyleList;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.ValueTypeList;
import walkingkooka.validation.provider.ValidatorSelector;
import walkingkooka.validation.provider.ValidatorSelectorList;

import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Directive that controls what part of a cell to export or when importing what part of a cell to replace.
 */
public enum SpreadsheetCellValueKind implements HasContentType,
    HasFileExtension,
    HasSpreadsheetCellValueKind {

    CELL(
        SpreadsheetMediaTypes.MEMORY_CELL,
        SpreadsheetCell.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetCellMap.with(
                Cast.to(map)
            );
        }

        @Override
        public SpreadsheetCell cellValue(final SpreadsheetCell cell) {
            return cell;
        }

        @Override
        public SpreadsheetCell checkMapValue(final Object value) {
            this.requireMapValue(
                (v) -> v instanceof SpreadsheetCell,
                value,
                SpreadsheetCell.class
            );
            return (SpreadsheetCell) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            Objects.requireNonNull(value, "value");

            SpreadsheetCell spreadsheetCell = (SpreadsheetCell) value;

            final SpreadsheetCellReference spreadsheetCellReference = spreadsheetCell.reference();
            if (false == reference.equalsIgnoreReferenceKind(spreadsheetCellReference)) {
                throw new IllegalArgumentException("Different SpreadsheetCell " + spreadsheetCellReference + " and " + reference);
            }

            return spreadsheetCell;
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            throw new UnsupportedOperationException();
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            throw new UnsupportedOperationException();
        }
    },

    CURRENCY(
        SpreadsheetMediaTypes.MEMORY_CURRENCY,
        Currency.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToCurrencyMap.with(
                Cast.to(map)
            );
        }

        @Override
        public Currency cellValue(final SpreadsheetCell cell) {
            return cell.currency()
                .orElse(null);
        }

        @Override
        public Currency checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof Currency,
                value,
                Currency.class
            );
            return (Currency) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrency(
                    Optional.ofNullable(
                        (Currency) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    CURRENCY_EXCHANGE_RATER(
        SpreadsheetMediaTypes.MEMORY_CURRENCY_EXCHANGE_RATER,
        CurrencyExchangeRaterSelector.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.with(
                Cast.to(map)
            );
        }

        @Override
        public CurrencyExchangeRaterSelector cellValue(final SpreadsheetCell cell) {
            return cell.currencyExchangeRater()
                .orElse(null);
        }

        @Override
        public CurrencyExchangeRaterSelector checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof CurrencyExchangeRaterSelector,
                value,
                CurrencyExchangeRaterSelector.class
            );
            return (CurrencyExchangeRaterSelector) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrencyExchangeRater(
                    Optional.ofNullable(
                        (CurrencyExchangeRaterSelector) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    DATE_TIME_SYMBOLS(
        SpreadsheetMediaTypes.MEMORY_DATE_TIME_SYMBOLS,
        DateTimeSymbols.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToDateTimeSymbolsMap.with(
                Cast.to(map)
            );
        }

        @Override
        public DateTimeSymbols cellValue(final SpreadsheetCell cell) {
            return cell.dateTimeSymbols()
                .orElse(null);
        }

        @Override
        public DateTimeSymbols checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof DateTimeSymbols,
                value,
                DateTimeSymbols.class
            );
            return (DateTimeSymbols) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setDateTimeSymbols(
                    Optional.ofNullable(
                        (DateTimeSymbols) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    DECIMAL_NUMBER_SYMBOLS(
        SpreadsheetMediaTypes.MEMORY_DECIMAL_NUMBER_SYMBOLS,
        DecimalNumberSymbols.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToDecimalNumberSymbolsMap.with(
                Cast.to(map)
            );
        }

        @Override
        public DecimalNumberSymbols cellValue(final SpreadsheetCell cell) {
            return cell.decimalNumberSymbols()
                .orElse(null);
        }

        @Override
        public DecimalNumberSymbols checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof DecimalNumberSymbols,
                value,
                DecimalNumberSymbols.class
            );
            return (DecimalNumberSymbols) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setDecimalNumberSymbols(
                    Optional.ofNullable(
                        (DecimalNumberSymbols) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    FORMATTER(
        SpreadsheetMediaTypes.MEMORY_FORMATTER,
        SpreadsheetFormatterSelector.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.with(
                Cast.to(map)
            );
        }

        @Override
        public SpreadsheetFormatterSelector cellValue(final SpreadsheetCell cell) {
            return cell.formatter()
                .orElse(null);
        }

        @Override
        public SpreadsheetFormatterSelector checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof SpreadsheetFormatterSelector,
                value,
                SpreadsheetFormatterSelector.class
            );

            return (SpreadsheetFormatterSelector) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setFormatter(
                    Optional.ofNullable(
                        (SpreadsheetFormatterSelector) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    FORMULA(
        SpreadsheetMediaTypes.MEMORY_FORMULA,
        SpreadsheetFormula.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetFormulaMap.with(
                Cast.to(map)
            );
        }

        /**
         * Only returns a {@link SpreadsheetFormula} with text, all other properties will be cleared/missing.
         */

        @Override
        public SpreadsheetFormula cellValue(final SpreadsheetCell cell) {
            return cell.formula()
                .clearNotText();
        }

        @Override
        public SpreadsheetFormula checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof SpreadsheetFormula,
                value,
                SpreadsheetFormula.class
            );
            return null != value ?
                ((SpreadsheetFormula) value).clearNotText() :
                null;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(
                null != value ?
                    (SpreadsheetFormula) value :
                    SpreadsheetFormula.EMPTY
            );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            final Map<SpreadsheetCellReference, Object> map = SpreadsheetSelectionMaps.cell();

            // only want to marshall SpreadsheetFormula#text not other properties
            for (final Entry<SpreadsheetCellReference, Object> cellAndValue : value.entrySet()) {
                final SpreadsheetFormula spreadsheetFormula = (SpreadsheetFormula) cellAndValue.getValue();

                map.put(
                    cellAndValue.getKey(),
                    null != spreadsheetFormula ?
                        spreadsheetFormula.clearNotText() :
                        null
                );
            }

            return context.marshallMap(map);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            final Map<SpreadsheetCellReference, Object> map = this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );

            // only keep SpreadsheetFormula.TEXT other properties such as valueType etc are lost
            for (final Entry<SpreadsheetCellReference, Object> cellAndValue : map.entrySet()) {
                final SpreadsheetFormula spreadsheetFormula = (SpreadsheetFormula) cellAndValue.getValue();
                cellAndValue.setValue(
                    null != spreadsheetFormula ?
                        spreadsheetFormula.clearNotText() :
                        null
                );
            }

            return map;
        }
    },

    LOCALE(
        SpreadsheetMediaTypes.MEMORY_LOCALE,
        Locale.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToLocaleMap.with(
                Cast.to(map)
            );
        }

        @Override
        public Locale cellValue(final SpreadsheetCell cell) {
            return cell.locale()
                .orElse(null);
        }

        @Override
        public Locale checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof Locale,
                value,
                Locale.class
            );
            return (Locale) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setLocale(
                    Optional.ofNullable(
                        (Locale) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    OUTPUT(
        SpreadsheetMediaTypes.MEMORY_OUTPUT,
        TextNode.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToTextNodeMap.with(
                Cast.to(map)
            );
        }

        @Override
        public TextNode cellValue(final SpreadsheetCell cell) {
            return cell.output()
                .orElse(null);
        }

        @Override
        public TextNode checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof TextNode,
                value,
                TextNode.class
            );
            return (TextNode) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setOutput(
                    Optional.ofNullable(
                        (TextNode) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return this.marshallMapWithValueType(
                value,
                context
            );
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithValueType(
                jsonNode,
                context
            );
        }
    },

    PARSER(
        SpreadsheetMediaTypes.MEMORY_PARSER,
        SpreadsheetParserSelector.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.with(
                Cast.to(map)
            );
        }

        @Override
        public SpreadsheetParserSelector cellValue(final SpreadsheetCell cell) {
            return cell.parser()
                .orElse(null);
        }

        @Override
        public SpreadsheetParserSelector checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof SpreadsheetParserSelector,
                value,
                SpreadsheetParserSelector.class
            );
            return (SpreadsheetParserSelector) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setParser(
                    Optional.ofNullable(
                        (SpreadsheetParserSelector) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    STYLE(
        SpreadsheetMediaTypes.MEMORY_STYLE,
        TextStyle.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToTextStyleMap.with(
                Cast.to(map)
            );
        }

        @Override
        public TextStyle cellValue(final SpreadsheetCell cell) {
            return cell.style();
        }

        @Override
        public TextStyle checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof TextStyle,
                value,
                TextStyle.class
            );
            return (TextStyle) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setStyle(
                    value instanceof TextStyle ?
                        (TextStyle) value :
                        TextStyle.EMPTY
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    VALIDATOR(
        SpreadsheetMediaTypes.MEMORY_VALIDATOR,
        ValidatorSelector.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToValidatorSelectorMap.with(
                Cast.to(map)
            );
        }
        
        @Override
        public ValidatorSelector cellValue(final SpreadsheetCell cell) {
            return cell.validator()
                .orElse(null);
        }

        @Override
        public ValidatorSelector checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof ValidatorSelector,
                value,
                ValidatorSelector.class
            );
            return (ValidatorSelector) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setValidator(
                    Optional.ofNullable(
                        (ValidatorSelector) value
                    )
                );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    },

    VALUE(
        SpreadsheetMediaTypes.MEMORY_VALUE,
        Object.class
    ) {
        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToObjectMap.with(
                Cast.to(map)
            );
        }
        
        @Override
        public Object cellValue(final SpreadsheetCell cell) {
            return cell.formula()
                .value()
                .orElse(null);
        }

        @Override
        public Object checkMapValue(final Object value) {
            // any value can be null
            return value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Optional.ofNullable(value)
                )
            );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return this.marshallMapWithValueType(
                value,
                context
            );
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithValueType(
                jsonNode,
                context
            );
        }
    },

    VALUE_TYPE(
        SpreadsheetMediaTypes.MEMORY_VALUE_TYPE,
        ValueType.class
    ) {
        @Override
            public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToValueTypeMap.with(
                Cast.to(map)
            );
        }
        
        @Override
        public ValueType cellValue(final SpreadsheetCell cell) {
            return cell.formula()
                .valueType()
                .orElse(null);
        }

        @Override
        public ValueType checkMapValue(final Object value) {
            this.requireMaybeNullableMapValue(
                (v) -> v instanceof ValueType,
                value,
                ValueType.class
            );
            return (ValueType) value;
        }

        @Override
        SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                         final Object value) {
            return reference.setFormula(
                SpreadsheetFormula.EMPTY.setValueType(
                    Optional.ofNullable(
                        (ValueType) value
                    )
                )
            );
        }

        @Override
        JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                             final JsonNodeMarshallContext context) {
            return context.marshallMap(value);
        }

        @Override
        Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
            return this.unmarshallMapWithCellValueType(
                jsonNode,
                context
            );
        }
    };

    SpreadsheetCellValueKind(final MediaType contentType,
                             final Class<?> cellValueType) {
        this.contentType = Optional.of(contentType);

        final String name = this.name();

        final String fileExtensionText = "CELL".equals(name) ?
            "" :
            CaseKind.SNAKE.change(
                name,
                CaseKind.CAMEL
            );

        this.fileExtensionText = fileExtensionText;

        this.fileExtension = Optional.ofNullable(
            fileExtensionText.isEmpty() ?
                null :
                FileExtension.parse(fileExtensionText)
        );

        this.cellValueType = cellValueType;
    }

    // cellValueType....................................................................................................

    /**
     * Getter that returns the {@link SpreadsheetCell} property type which is never {@link Optional}. Optional properties
     * will return the actual type rather than {@link Optional}, such as {@link DateTimeSymbols}.
     */
    public final Class<?> cellValueType() {
        return this.cellValueType;
    }

    private final Class<?> cellValueType;

    // contains.........................................................................................................

    /**
     * Tests if this {@link SpreadsheetCellValueKind} contains the value for given {@link SpreadsheetCellValueKind}.
     * This will be used to disable PASTE menu items, for example if the clipboard contains a {@link #CELL},
     * then all {@link SpreadsheetCellValueKind} are available. If the clipboard contains a {@link #CURRENCY} then only
     * {@link #CELL} or {@link #CURRENCY} should be enabled.
     */
    public final boolean contains(final SpreadsheetCellValueKind contains) {
        return null != contains &&
            (
                CELL.equals(this) ||
                    CELL.equals(contains) ||
                    this.equals(contains)
            );
    }

    // Map..............................................................................................................

    /**
     * Returns a {@link Map} with the given {@link Map} values.
     */
    public abstract SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map);

    // cellValue........................................................................................................

    /**
     * Getter that returns the property or the entire {@link SpreadsheetCell} using this {@link SpreadsheetCellValueKind}
     * to select. If a property is absent or {@link Optional#empty()} null will be returned
     */
    public abstract Object cellValue(final SpreadsheetCell cell);

    // checkValue.......................................................................................................

    /**
     * Checks the nullability and type of the value is correct, throwing an exception on failures.}
     */
    public abstract Object checkMapValue(final Object value);

    final void requireMaybeNullableMapValue(final Predicate<Object> predicate,
                                            final Object value,
                                            final Class<?> requiredType) {
        if (null != value) {
            this.requireMapValue(
                predicate,
                value,
                requiredType
            );
        }
    }

    final void requireMapValue(final Predicate<Object> predicate,
                               final Object value,
                               final Class<?> requiredType) {
        if (false == predicate.test(value)) {
            if (null == value) {
                throw new NullPointerException("Missing " + requiredType.getSimpleName());
            }
            throw new IllegalArgumentException("Required " + requiredType.getSimpleName() + " got " + value.getClass().getSimpleName());
        }
    }

    // spreadsheetCell..................................................................................................

    /**
     * Returns or creates a {@link SpreadsheetCell}, using the nullable {@link SpreadsheetCellReference} and cell component.
     * Note for {@link #CELL} does not allow null {@link SpreadsheetCell}.
     */
    public final SpreadsheetCell spreadsheetCell(final SpreadsheetCellReference reference,
                                                 final Object value) {
        Objects.requireNonNull(reference, "reference");

        return spreadsheetCell0(
            reference.toAbsolute(),
            value
        );
    }

    /**
     * Sub-classes should create a {@link SpreadsheetCell} with the provided {@link SpreadsheetCellReference}.
     */
    abstract SpreadsheetCell spreadsheetCell0(final SpreadsheetCellReference reference,
                                              final Object value);

    // HasContentType...................................................................................................

    @Override
    public final Optional<MediaType> contentType() {
        return this.contentType;
    }

    private final Optional<MediaType> contentType;

    // fileExtension....................................................................................................

    /**
     * Parses the given file extension trying to match a {@link SpreadsheetCellValueKind}.
     */
    public static SpreadsheetCellValueKind parse(final String fileExtension) {
        Objects.requireNonNull(fileExtension, "fileExtension");

        final SpreadsheetCellValueKind spreadsheetCellValueKind = fromFileExtensionOrNull(fileExtension);

        if (null == spreadsheetCellValueKind) {
            throw new IllegalArgumentException("Unknown file extension " + CharSequences.quote(fileExtension));
        }

        return spreadsheetCellValueKind;
    }

    private final String fileExtensionText;

    // fromList.........................................................................................................

    /**
     * Because different list types belong to other projects, it is not possible for all of them to implement
     * {@link HasSpreadsheetCellValueKind}, so the body of this method must also include some instanceof checks.
     * Passing an unknown or invalid list type will return {@link Optional#empty()}.
     */
    public static Optional<SpreadsheetCellValueKind> fromList(final List<?> list) {
        Objects.requireNonNull(list, "list");

        final SpreadsheetCellValueKind spreadsheetCellValueKind;

        if (list instanceof HasSpreadsheetCellValueKind) {
            spreadsheetCellValueKind = ((HasSpreadsheetCellValueKind) list)
                .spreadsheetCellValueKind();
        } else {
            if (list instanceof CurrencyList) {
                spreadsheetCellValueKind = CURRENCY;
            } else {
                if (list instanceof CurrencyExchangeRaterSelectorList) {
                    spreadsheetCellValueKind = CURRENCY_EXCHANGE_RATER;
                } else {
                    if (list instanceof DateTimeSymbolsList) {
                        spreadsheetCellValueKind = DATE_TIME_SYMBOLS;
                    } else {
                        if (list instanceof DecimalNumberSymbolsList) {
                            spreadsheetCellValueKind = DECIMAL_NUMBER_SYMBOLS;
                        } else {
                            if (list instanceof LocaleList) {
                                spreadsheetCellValueKind = LOCALE;
                            } else {
                                if (list instanceof TextNodeList) {
                                    spreadsheetCellValueKind = OUTPUT;
                                } else {
                                    if (list instanceof TextStyleList) {
                                        spreadsheetCellValueKind = STYLE;
                                    } else {
                                        if (list instanceof ValidatorSelectorList) {
                                            spreadsheetCellValueKind = VALIDATOR;
                                        } else {
                                            if (list instanceof ValueTypeList) {
                                                spreadsheetCellValueKind = VALUE_TYPE;
                                            } else {
                                                spreadsheetCellValueKind = null;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return Optional.ofNullable(spreadsheetCellValueKind);
    }

    // fromFileExtension................................................................................................

    /**
     * From a {@link FileExtension} matches the appropriate {@link SpreadsheetCellValueKind}. If the file extension is
     * unknown {@link Optional#empty()} is returned.
     * <pre>
     * a1.json -> {@link SpreadsheetCellValueKind#CELL}
     * a1.style -> {@link SpreadsheetCellValueKind#STYLE}
     * a1.style.json -> {@link SpreadsheetCellValueKind#STYLE}
     * </pre>
     */
    public static Optional<SpreadsheetCellValueKind> fromFileExtension(final Optional<FileExtension> fileExtension) {
        Objects.requireNonNull(fileExtension, "fileExtension");

        SpreadsheetCellValueKind spreadsheetCellValueKind = null;

        FileExtension fileExtensionOrNull = fileExtension.orElse(null);
        if (null != fileExtensionOrNull) {
            final String fileExtensionText = fileExtensionOrNull.value();

            final int length = fileExtensionText.length();

            int i = 0;
            while (i < length) {
                final int next = fileExtensionText.indexOf(
                    FileExtension.SEPARATOR,
                    i
                );
                if (-1 == next) {
                    spreadsheetCellValueKind = fromFileExtensionOrNull(
                        fileExtensionText.substring(
                            i
                        )
                    );
                    break;
                }

                spreadsheetCellValueKind = fromFileExtensionOrNull(
                    fileExtensionText.substring(
                        i,
                        next
                    )
                );

                if (null != spreadsheetCellValueKind) {
                    break;
                }
                i = next + 1;
            }
        }

        return Optional.ofNullable(spreadsheetCellValueKind);
    }

    private static SpreadsheetCellValueKind fromFileExtensionOrNull(final String fileExtension) {
        return Arrays.stream(values())
            .filter((SpreadsheetCellValueKind kind) -> FileExtension.CASE_SENSITIVITY.equals(
                kind.fileExtensionText,
                fileExtension
            )).findFirst()
            .orElse(null);
    }

    // HasFileExtension.................................................................................................

    /**
     * Some examples of file extensions include:
     * <pre>
     * a1 NOT a1.cell
     * a1.style
     * a1.value
     * al.value-type
     * </pre>
     */
    @Override
    public final Optional<FileExtension> fileExtension() {
        return this.fileExtension;
    }

    private final Optional<FileExtension> fileExtension;

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public final SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return this;
    }

    // marshall.........................................................................................................

    /**
     * Returns a {@link JsonObject} with the values belonging to this {@link SpreadsheetCellValueKind}.
     * <pre>
     * {
     *   "A1": "test-currency-exchange-rater-111",
     *   "B2": null
     * }
     * </pre>
     */
    public final JsonNode marshall(final SpreadsheetCellRange spreadsheetCellRange,
                                   final JsonNodeMarshallContext context) {
        Objects.requireNonNull(spreadsheetCellRange, "spreadsheetCellRange");
        Objects.requireNonNull(context, "context");

        final SpreadsheetCellRange spreadsheetCellRange2 = spreadsheetCellRange.setSpreadsheetCellValueKind(this);

        final JsonNode jsonNode;
        if (CELL == this) {
            jsonNode = context.marshall(
                spreadsheetCellRange2.cells()
            );
        } else {
            jsonNode = this.marshallMap(
                spreadsheetCellRange2.value(),
                context
            );
        }

        return jsonNode;
    }

    // unmarshall.......................................................................................................

    /**
     * Unmarshalls the given {@link JsonNode} returning a {@link SpreadsheetCellRange} with {@link SpreadsheetSelection#ALL_CELLS},
     * and this {@link SpreadsheetCellValueKind}.
     */
    public final SpreadsheetCellRange unmarshall(final JsonNode jsonNode,
                                                 final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        final SpreadsheetCellRange spreadsheetCellRange = SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(this);

        return CELL == this ?
            spreadsheetCellRange.setCells(
                context.unmarshall(
                    jsonNode,
                    SpreadsheetCellSet.class
                )
            ) :
            spreadsheetCellRange.setValue(
                this.unmarshallMap(
                    jsonNode,
                    context
                )
            );
    }

    // marshallMap......................................................................................................

    /**
     * Marshalls the given {@link Map} except if this is a {@link #CELL} which will throw a {@link UnsupportedOperationException}.
     */
    abstract JsonNode marshallMap(final Map<SpreadsheetCellReference, Object> value,
                                  final JsonNodeMarshallContext context);

    final JsonObject marshallMapWithValueType(final Map<SpreadsheetCellReference, Object> value,
                                              final JsonNodeMarshallContext context) {
        return JsonNode.object()
            .setChildren(
                value.entrySet()
                    .stream()
                    .map(
                        (final Entry<SpreadsheetCellReference, Object> spreadsheetCellReferenceAndValue) -> context.marshallWithType(
                            spreadsheetCellReferenceAndValue.getValue()
                        ).setName(
                            JsonPropertyName.with(
                                spreadsheetCellReferenceAndValue.getKey()
                                    .toString()
                            )
                        )
                    ).collect(Collectors.toList())
            );
    }

    // unmarshallMap....................................................................................................

    abstract Map<SpreadsheetCellReference, Object> unmarshallMap(final JsonNode jsonNode,
                                                                 final JsonNodeUnmarshallContext context);

    final Map<SpreadsheetCellReference, Object> unmarshallMapWithCellValueType(final JsonNode jsonNode,
                                                                               final JsonNodeUnmarshallContext context) {
        return Cast.to(
            context.unmarshallMap(
                jsonNode,
                SpreadsheetCellReference.class,
                this.cellValueType()
            )
        );
    }

    /**
     * Provided only for {@link #OUTPUT} and {@link #VALUE} which may accept polymorphic values.
     */
    final Map<SpreadsheetCellReference, Object> unmarshallMapWithValueType(final JsonNode jsonNode,
                                                                           final JsonNodeUnmarshallContext context) {
        final Map<SpreadsheetCellReference, Object> spreadsheetCellReferenceToValue = Maps.sorted(
            SpreadsheetSelection.IGNORES_REFERENCE_KIND_COMPARATOR
        );

        for (final JsonNode spreadsheetCellReferenceAndValue : jsonNode.children()) {
            spreadsheetCellReferenceToValue.put(
                SpreadsheetSelection.parseCell(
                    spreadsheetCellReferenceAndValue.name()
                        .text()
                ),
                context.unmarshallWithType(spreadsheetCellReferenceAndValue)
            );
        }

        return spreadsheetCellReferenceToValue;
    }
}
