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
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.ImmutableList;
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
import walkingkooka.net.header.MediaType;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelectorList;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.formula.SpreadsheetFormulaList;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelectorList;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetRowReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.text.CaseKind;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonObject;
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
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Directive that controls what part of a cell to export or when importing what part of a cell to replace.
 */
public enum SpreadsheetCellValueKind implements HasFileExtension,
    HasSpreadsheetCellValueKind {

    CELL(
        SpreadsheetCell.class,
        SpreadsheetCellReferenceToSpreadsheetCellMap.class,
        SpreadsheetCellList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            Objects.requireNonNull(spreadsheetCellRangeReference, "spreadsheetCellRangeReference");
            Objects.requireNonNull(delimiterStringList, "delimiterStringList");

            final DelimiterSeparatedValuesKind<?> kind = delimiterStringList.delimiterSeparatedValuesKind();
            final Map<SpreadsheetCellReference, SpreadsheetCell> referenceToCell = SpreadsheetSelectionMaps.cell();

            for (final DSL line : delimiterStringList.lines()) {
                final SpreadsheetCell spreadsheetCell = SpreadsheetCell.fromDelimiterStringList(
                    kind.parse(
                        line.getStringOrEmpty(0)
                    )
                );

                referenceToCell.put(
                    spreadsheetCell.reference(),
                    spreadsheetCell
                );
            }

            return Cast.to(
                SpreadsheetCellReferenceToSpreadsheetCellMap.EMPTY.setMap(referenceToCell)
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetCellMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        SpreadsheetCell checkMapValue(final Object value) {
            this.requireMapValue(
                (v) -> v instanceof SpreadsheetCell,
                value,
                SpreadsheetCell.class
            );
            return (SpreadsheetCell) value;
        }

        @Override
        public SpreadsheetCell spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell;
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            Objects.requireNonNull(value, "value");

            SpreadsheetCell spreadsheetCell = (SpreadsheetCell) value;

            final SpreadsheetCellReference spreadsheetCellReference = spreadsheetCell.reference();
            if (false == reference.equalsIgnoreReferenceKind(spreadsheetCellReference)) {
                throw new IllegalArgumentException("Different SpreadsheetCell " + spreadsheetCellReference + " and " + reference);
            }

            return spreadsheetCell;
        }
    },

    CURRENCY(
        Currency.class,
        SpreadsheetCellReferenceToCurrencyMap.class,
        CurrencyList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                CurrencyList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToCurrencyMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<Currency> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof Currency,
                value,
                Currency.class
            );
            return Cast.to(value);
        }

        @Override
        public Currency spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.currency()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrency(
                    Cast.to(value)
                );
        }
    },

    CURRENCY_EXCHANGE_RATER(
        CurrencyExchangeRaterSelector.class,
        SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.class,
        CurrencyExchangeRaterSelectorList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                CurrencyExchangeRaterSelectorList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<CurrencyExchangeRaterSelector> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof CurrencyExchangeRaterSelector,
                value,
                CurrencyExchangeRaterSelector.class
            );
            return Cast.to(value);
        }

        @Override
        public CurrencyExchangeRaterSelector spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.currencyExchangeRater()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrencyExchangeRater(
                    Cast.to(value)
                );
        }
    },

    DATE_TIME_SYMBOLS(
        DateTimeSymbols.class,
        SpreadsheetCellReferenceToDateTimeSymbolsMap.class,
        DateTimeSymbolsList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                DateTimeSymbolsList::fromDelimiterStringList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToDateTimeSymbolsMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<DateTimeSymbols> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof DateTimeSymbols,
                value,
                DateTimeSymbols.class
            );
            return Cast.to(value);
        }

        @Override
        public DateTimeSymbols spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.dateTimeSymbols()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setDateTimeSymbols(
                    Cast.to(value)
                );
        }
    },

    DECIMAL_NUMBER_SYMBOLS(
        DecimalNumberSymbols.class,
        SpreadsheetCellReferenceToDecimalNumberSymbolsMap.class,
        DecimalNumberSymbolsList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                DecimalNumberSymbolsList::fromDelimiterStringList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToDecimalNumberSymbolsMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<DecimalNumberSymbols> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof DecimalNumberSymbols,
                value,
                DecimalNumberSymbols.class
            );
            return Cast.to(value);
        }

        @Override
        public DecimalNumberSymbols spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.decimalNumberSymbols()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setDecimalNumberSymbols(
                    Cast.to(value)
                );
        }
    },

    FORMATTER(
        SpreadsheetFormatterSelector.class,
        SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.class,
        SpreadsheetFormatterSelectorList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                SpreadsheetFormatterSelectorList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<SpreadsheetFormatterSelector> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof SpreadsheetFormatterSelector,
                value,
                SpreadsheetFormatterSelector.class
            );

            return Cast.to(value);
        }

        @Override
        public SpreadsheetFormatterSelector spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.formatter()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setFormatter(
                    Cast.to(value)
                );
        }
    },

    FORMULA(
        SpreadsheetFormula.class,
        SpreadsheetCellReferenceToSpreadsheetFormulaMap.class,
        SpreadsheetFormulaList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                SpreadsheetFormulaList::fromStringLikeList,
                (final SpreadsheetFormula spreadsheetFormula) -> spreadsheetFormula
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetFormulaMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        SpreadsheetFormula checkMapValue(final Object value) {
            this.requireMapValue(
                (v) -> v instanceof SpreadsheetFormula,
                value,
                SpreadsheetFormula.class
            );
            return null != value ?
                ((SpreadsheetFormula) value).clearNotText() :
                null;
        }

        /**
         * Only returns a {@link SpreadsheetFormula} with text, all other properties will be cleared/missing.
         */
        @Override
        public SpreadsheetFormula spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.formula()
                .clearNotText();
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(
                null != value ?
                    (SpreadsheetFormula) value :
                    SpreadsheetFormula.EMPTY
            );
        }
    },

    LOCALE(
        Locale.class,
        SpreadsheetCellReferenceToLocaleMap.class,
        LocaleList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                LocaleList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<Locale> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof Locale,
                value,
                Locale.class
            );
            return Cast.to(value);
        }

        @Override
        public Locale spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.locale()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setLocale(
                    Cast.to(value)
                );
        }
    },

    OUTPUT(
        TextNode.class,
        SpreadsheetCellReferenceToTextNodeMap.class,
        TextNodeList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                TextNodeList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToTextNodeMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<TextNode> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof TextNode,
                value,
                TextNode.class
            );
            return Cast.to(value);
        }

        @Override
        public TextNode spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.output()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setOutput(
                    Cast.to(value)
                );
        }
    },

    PARSER(
        SpreadsheetParserSelector.class,
        SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.class,
        SpreadsheetParserSelectorList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                SpreadsheetParserSelectorList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<SpreadsheetParserSelector> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof SpreadsheetParserSelector,
                value,
                SpreadsheetParserSelector.class
            );
            return Cast.to(value);
        }

        @Override
        public SpreadsheetParserSelector spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.parser()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setParser(
                    Cast.to(value)
                );
        }
    },

    STYLE(
        TextStyle.class,
        SpreadsheetCellReferenceToTextStyleMap.class,
        TextStyleList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                TextStyleList::fromStringLikeList,
                (final TextStyle textStyle) -> textStyle
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToTextStyleMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        TextStyle checkMapValue(final Object value) {
            this.requireMapValue(
                (v) -> v instanceof TextStyle,
                value,
                TextStyle.class
            );
            return (TextStyle) value;
        }

        @Override
        public TextStyle spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.style();
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setStyle(
                    Cast.to(value)
                );
        }
    },

    VALIDATOR(
        ValidatorSelector.class,
        SpreadsheetCellReferenceToValidatorSelectorMap.class,
        ValidatorSelectorList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                ValidatorSelectorList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToValidatorSelectorMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<ValidatorSelector> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof ValidatorSelector,
                value,
                ValidatorSelector.class
            );
            return Cast.to(value);
        }

        @Override
        public ValidatorSelector spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.validator()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(SpreadsheetFormula.EMPTY)
                .setValidator(
                    Cast.to(value)
                );
        }
    },

    VALUE(
        Object.class,
        SpreadsheetCellReferenceToObjectMap.class,
        SpreadsheetCellValueList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                SpreadsheetCellValueList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
        public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToObjectMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<Object> checkMapValue(final Object value) {
            return Cast.to(value);
        }

        @Override
        public Object spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.formula()
                .value()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Cast.to(value)
                )
            );
        }
    },

    VALUE_TYPE(
        ValueType.class,
        SpreadsheetCellReferenceToValueTypeMap.class,
        ValueTypeList.EMPTY
    ) {
        @Override
        <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                             final DSL delimiterStringList) {
            return this.fromDelimiterStringListNonSpreadsheetCell(
                spreadsheetCellRangeReference,
                delimiterStringList,
                ValueTypeList::fromStringLikeList,
                Optional::of
            );
        }

        @Override
            public SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map) {
            return SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(
                Cast.to(map)
            );
        }

        @Override
        Optional<ValueType> checkMapValue(final Object value) {
            this.requireOptionalMapValue(
                (v) -> v instanceof ValueType,
                value,
                ValueType.class
            );
            return Cast.to(value);
        }

        @Override
        public ValueType spreadsheetCellValue(final SpreadsheetCell cell) {
            return cell.formula()
                .valueType()
                .orElse(null);
        }

        @Override
        SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                final Object value) {
            return reference.setFormula(
                SpreadsheetFormula.EMPTY.setValueType(
                    Cast.to(value)
                )
            );
        }
    };

    // fromCellValueType................................................................................................

    /**
     * Useful to find the {@link SpreadsheetCellValueKind} that contains the given {@link SpreadsheetCellValueKind#cellValueType}.
     * This is useful to match the {@link MediaType#suffix()} against {@link SpreadsheetCellValueKind#cellValueType()}
     * assuming the {@link MediaType} has been tested.
     */
    public static Optional<SpreadsheetCellValueKind> fromCellValueType(final String cellValueType) {
        Objects.requireNonNull(cellValueType, "cellValueType");

        return Arrays.stream(values())
            .filter((SpreadsheetCellValueKind k) -> k.cellValueType.getName().equals(cellValueType))
            .findFirst();
    }

    SpreadsheetCellValueKind(final Class<?> cellValueType,
                             final Class<? extends SpreadsheetCellReferenceToMap<?>> valueMapType,
                             final ImmutableList<?> emptyList) {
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

        this.valueMapType = valueMapType;

        this.emptyList = emptyList;
    }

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

    // cellValueType....................................................................................................

    /**
     * The {@link Class} for the {@link SpreadsheetCell} property without {@link Optional} wrapping it.
     */
    public final Class<?> cellValueType() {
        return this.cellValueType;
    }

    private final Class<?> cellValueType;

    // valueMapType....................................................................................................

    final Class<?> valueMapType() {
        return this.valueMapType;
    }

    private final Class<?> valueMapType;

    // fromDelimiterStringList..........................................................................................

    abstract <DSL extends DelimiterStringList<DSL>> Map<SpreadsheetCellReference, Object> fromDelimiterStringList(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                                  final DSL delimiterStringList);

    final <DSL extends DelimiterStringList<DSL>, VALUE> Map<SpreadsheetCellReference, Object> fromDelimiterStringListNonSpreadsheetCell(final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                                                                        final DSL delimiterStringList,
                                                                                                                                        final Function<DSL, List<VALUE>> valueFromDelimiterStringList,
                                                                                                                                        final Function<VALUE, Object> toMapValue) {
        Objects.requireNonNull(spreadsheetCellRangeReference, "spreadsheetCellRangeReference");
        Objects.requireNonNull(delimiterStringList, "delimiterStringList");

        final Map<SpreadsheetCellReference, Object> referenceToValue = SpreadsheetSelectionMaps.cell();
        final SpreadsheetCellReference topLeft = spreadsheetCellRangeReference.begin();

        final SpreadsheetColumnReference left = topLeft.column();
        SpreadsheetRowReference row = topLeft.row();

        for (final DSL line : delimiterStringList.lines()) {
            SpreadsheetColumnReference column = left;

            for (final VALUE value : valueFromDelimiterStringList.apply(line)) {
                if (null != value) {
                    final Object valueMaybeNull = toMapValue.apply(value);
                    if (null != valueMaybeNull) {
                        referenceToValue.put(
                            column.setRow(row),
                            valueMaybeNull
                        );
                    }
                }

                column = column.add(1);
            }

            row = row.add(1);
        }

        return Cast.to(
            this.map(referenceToValue)
        );
    }

    // Map..............................................................................................................

    /**
     * Returns a {@link Map} with the given {@link Map} values.
     */
    public abstract SpreadsheetCellReferenceToMap<?> map(final Map<SpreadsheetCellReference, Object> map);

    // checkMapValue....................................................................................................

    /**
     * Checks the nullability and type of the value is correct, throwing an exception on failures.}
     */
    abstract Object checkMapValue(final Object value);

    final void requireOptionalMapValue(final Predicate<Object> predicate,
                                       final Object value,
                                       final Class<?> requiredType) {
        if(value.getClass() != Optional.class) {
            throw new IllegalArgumentException("Required Optional<" + requiredType.getSimpleName() + "> got " + value.getClass().getSimpleName());
        }
        ((Optional<Object>) value)
            .ifPresent(
                (final Object v) -> this.requireMapValue(
                    predicate,
                    v,
                    requiredType
                )
            );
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

    // spreadsheetCellValue.............................................................................................

    /**
     * Getter that returns the property or the entire {@link SpreadsheetCell} using this {@link SpreadsheetCellValueKind}
     * to select. If a property is absent or {@link Optional#empty()} null will be returned
     */
    public abstract Object spreadsheetCellValue(final SpreadsheetCell cell);

    // spreadsheetCellSetValue..........................................................................................

    /**
     * Uses the non null {@link SpreadsheetCellReference} and value to return a {@link SpreadsheetCell}. If this
     * is a {@link #CELL} it will cast the value to {@link SpreadsheetCell}. For other {@link SpreadsheetCellValueKind}
     * such as {@link #CURRENCY}, expect an {@link Optional} with or without a {@link Currency}.
     */
    abstract SpreadsheetCell spreadsheetCellSetValue(final SpreadsheetCellReference reference,
                                                     final Object value);

    // emptyList........................................................................................................

    public final ImmutableList<? super Object> emptyList() {
        return Cast.to(this.emptyList);
    }

    private final ImmutableList<?> emptyList;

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

    // fileExtension....................................................................................................

    /**
     * Parses the given file extension trying to match a {@link SpreadsheetCellValueKind}.
     */
    public static SpreadsheetCellValueKind parseFileExtension(final String fileExtension) {
        Objects.requireNonNull(fileExtension, "fileExtension");

        final SpreadsheetCellValueKind spreadsheetCellValueKind = fromFileExtensionOrNull(fileExtension);

        if (null == spreadsheetCellValueKind) {
            throw new IllegalArgumentException("Unknown file extension " + CharSequences.quote(fileExtension));
        }

        return spreadsheetCellValueKind;
    }

    private final String fileExtensionText;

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
            jsonNode = context.marshall(
                spreadsheetCellRange2.value()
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
                Cast.to(
                    context.unmarshall(
                        jsonNode,
                        this.valueMapType()
                    )
                )
            );
    }
}
