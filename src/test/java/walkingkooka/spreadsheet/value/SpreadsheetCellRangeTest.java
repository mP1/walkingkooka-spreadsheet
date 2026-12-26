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
import walkingkooka.CanBeEmptyTesting;
import walkingkooka.Cast;
import walkingkooka.HasValueTesting;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.collect.list.SemiColonStringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.spreadsheet.compare.SpreadsheetComparatorContext;
import walkingkooka.spreadsheet.compare.SpreadsheetComparatorContexts;
import walkingkooka.spreadsheet.compare.SpreadsheetComparators;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetColumnOrRowSpreadsheetComparators;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorProviders;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallableTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.provider.ValidatorSelector;

import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiConsumer;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellRangeTest implements PublicClassTesting<SpreadsheetCellRange>,
    CanBeEmptyTesting,
    HashCodeEqualsDefinedTesting2<SpreadsheetCellRange>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<SpreadsheetCellRange>,
    HasSpreadsheetMetadataTesting,
    HasSpreadsheetCellValueKindTesting,
    JsonNodeMarshallableTesting2<SpreadsheetCellRange, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetCellRange, JsonNodeUnmarshallContext>, SpreadsheetCellRange, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetCellRange, JsonNodeMarshallUnmarshallContext>,
    ThrowableTesting,
    TreePrintableTesting,
    HasValueTesting,
    ToStringTesting {

    private final static SpreadsheetCellRangeReference RANGE = SpreadsheetSelection.parseCellRange("A1:b2");

    private final static Object VALUE = "***value***";

    private final static Optional<Object> OPTIONAL_VALUE = Optional.of(VALUE);

    private final static SpreadsheetFormula FORMULA = SPREADSHEET_CELL.formula()
        .clearNotText();

    // all properties will not be null
    private final static SpreadsheetCell A1_CELL = SPREADSHEET_CELL.setFormula(
        SPREADSHEET_CELL.formula()
            .setValue(OPTIONAL_VALUE)
    ).setOutput(OPTIONAL_OUTPUT);

    private final static SpreadsheetCellReference B2 = SpreadsheetSelection.parseCell("B2");

    // all properties except for FORMULA will be null
    private final static SpreadsheetCell B2_CELL = B2.setFormula(SpreadsheetFormula.EMPTY.setText("=22"));

    private final static SpreadsheetCellReference C3 = SpreadsheetSelection.parseCell("C3");

    private final static SpreadsheetCellSet CELLS = SpreadsheetCellSet.EMPTY.setElements(
        Sets.of(
            A1_CELL,
            B2_CELL
        )
    );

    // empty............................................................................................................

    @Test
    public void testEmpty() {
        final SpreadsheetCellRange spreadsheetCellRange = SpreadsheetCellRange.EMPTY;

        this.rangeAndCheck(
            spreadsheetCellRange,
            SpreadsheetSelection.ALL_CELLS
        );

        this.spreadsheetCellValueKindAndCheck(
            spreadsheetCellRange,
            SpreadsheetCellValueKind.CELL
        );

        this.cellsAndCheck(
            spreadsheetCellRange,
            SpreadsheetCellSet.EMPTY
        );

        this.valueAndCheck(
            spreadsheetCellRange,
            Maps.empty()
        );

        this.isEmptyAndCheck(
            spreadsheetCellRange,
            true
        );
    }

    // setRange.........................................................................................................

    @Test
    public void testSetRangeNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject().setRange(null)
        );
    }

    @Test
    public void testSetRangeSame() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();

        assertSame(
            spreadsheetCellRange,
            spreadsheetCellRange.setRange(RANGE)
        );
    }

    @Test
    public void testSetRangeDifferentLarger() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();
        final SpreadsheetCellRangeReference differentRange = SpreadsheetSelection.parseCellRange("A1:C3");

        final SpreadsheetCellRange different = spreadsheetCellRange.setRange(differentRange);

        assertNotSame(
            spreadsheetCellRange,
            different
        );

        this.rangeAndCheck(different, differentRange);
        this.cellsAndCheck(different);
        this.spreadsheetCellValueKindAndCheck(
            different,
            SpreadsheetCellValueKind.CELL
        );

        this.rangeAndCheck(spreadsheetCellRange);
        this.cellsAndCheck(spreadsheetCellRange);
        this.valueAndCheck(spreadsheetCellRange);
    }

    @Test
    public void testSetRangeDifferentSmaller() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();
        final SpreadsheetCellRangeReference differentRange = SpreadsheetSelection.parseCellRange("A1:C3");

        final SpreadsheetCellRange different = spreadsheetCellRange.setRange(differentRange)
            .setRange(RANGE);

        assertNotSame(
            spreadsheetCellRange,
            different
        );

        this.rangeAndCheck(different);
        this.cellsAndCheck(different);
        this.spreadsheetCellValueKindAndCheck(
            different,
            SpreadsheetCellValueKind.CELL
        );
        this.valueAndCheck(different);

        this.rangeAndCheck(spreadsheetCellRange);
        this.cellsAndCheck(spreadsheetCellRange);
        this.valueAndCheck(spreadsheetCellRange);
    }

    @Test
    public void testSetRangeDifferentSmaller2() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();
        final SpreadsheetCellRangeReference differentRange = SpreadsheetSelection.parseCellRange("A1");

        final SpreadsheetCellRange different = spreadsheetCellRange.setRange(differentRange);

        assertNotSame(
            spreadsheetCellRange,
            different
        );

        this.rangeAndCheck(
            different,
            differentRange
        );
        this.cellsAndCheck(
            different,
            A1_CELL
        );
        this.spreadsheetCellValueKindAndCheck(
            different,
            SpreadsheetCellValueKind.CELL
        );
        this.valueAndCheck(
            different,
            Maps.of(
                A1_CELL.reference(),
                A1_CELL
            )
        );

        this.rangeAndCheck(spreadsheetCellRange);
        this.cellsAndCheck(spreadsheetCellRange);
        this.valueAndCheck(spreadsheetCellRange);
    }

    @Test
    public void testSetRangeDifferentSmaller3() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();
        final SpreadsheetCellRangeReference differentRange = SpreadsheetSelection.parseCellRange("B2");

        final SpreadsheetCellRange different = spreadsheetCellRange.setRange(differentRange);

        assertNotSame(
            spreadsheetCellRange,
            different
        );

        this.rangeAndCheck(
            different,
            differentRange
        );
        this.cellsAndCheck(
            different,
            B2_CELL
        );
        this.spreadsheetCellValueKindAndCheck(
            different,
            SpreadsheetCellValueKind.CELL
        );
        this.valueAndCheck(
            different,
            Maps.of(
                B2_CELL.reference(),
                B2_CELL
            )
        );

        this.rangeAndCheck(spreadsheetCellRange);
        this.cellsAndCheck(spreadsheetCellRange);
        this.valueAndCheck(spreadsheetCellRange);
    }

    // cells............................................................................................................

    @Test
    public void testCells() {
        this.cellsAndCheck(
            this.createObject(),
            CELLS
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindCellAndNullCells() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CELL,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetCellMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            A1_CELL,
                            B2,
                            B2_CELL
                        )
                    )
                )
            ),
            CELLS
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindCurrency() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CURRENCY,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToCurrencyMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_CURRENCY,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrency(OPTIONAL_CURRENCY),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindCurrencyExchangeRater() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrencyExchangeRater(OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindDateTimeSymbols() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToDateTimeSymbolsMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_DATE_TIME_SYMBOLS,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setDateTimeSymbols(OPTIONAL_DATE_TIME_SYMBOLS),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindDecimalNumberSymbols() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToDecimalNumberSymbolsMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setDecimalNumberSymbols(OPTIONAL_DECIMAL_NUMBER_SYMBOLS),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindFormatter() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.FORMATTER,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_FORMATTER_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setFormatter(OPTIONAL_FORMATTER_SELECTOR),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindFormula() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.FORMULA,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetFormulaMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            FORMULA,
                            B2,
                            SpreadsheetFormula.EMPTY
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setFormula(FORMULA),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindLocale() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.LOCALE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_LOCALE,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setLocale(OPTIONAL_LOCALE),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindOutput() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.OUTPUT,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToTextNodeMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_OUTPUT,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setOutput(OPTIONAL_OUTPUT),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindParser() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.PARSER,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_PARSER_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setParser(OPTIONAL_PARSER_SELECTOR),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindStyle() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.STYLE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToTextStyleMap.EMPTY.setMap(
                        Cast.to(
                            Maps.of(
                                SpreadsheetSelection.A1,
                                TEXT_STYLE,
                                B2,
                                TextStyle.EMPTY
                            )
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setStyle(TEXT_STYLE),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindValidator() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALIDATOR,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToValidatorSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_VALIDATOR_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setValidator(OPTIONAL_VALIDATOR_SELECTOR),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindValue() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALUE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToObjectMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_VALUE,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValue(OPTIONAL_VALUE)
            ),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    @Test
    public void testCellsWhenSpreadsheetCellValueKindValueType() {
        this.cellsAndCheck(
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALUE_TYPE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_VALUE_TYPE,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            ),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValueType(OPTIONAL_VALUE_TYPE)
            ),
            B2.setFormula(SpreadsheetFormula.EMPTY)
        );
    }

    private void cellsAndCheck(final SpreadsheetCellRange spreadsheetCellRange) {
        this.cellsAndCheck(
            spreadsheetCellRange,
            CELLS
        );
    }

    private void cellsAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                               final SpreadsheetCell... expected) {
        this.cellsAndCheck(
            spreadsheetCellRange,
            Sets.of(
                expected
            )
        );
    }

    private void cellsAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                               final Set<SpreadsheetCell> expected) {
        this.checkEquals(
            expected,
            spreadsheetCellRange.cells(),
            spreadsheetCellRange::toString
        );

        this.checkEquals(
            SpreadsheetCellSet.class,
            spreadsheetCellRange.cells().getClass()
        );
    }

    // setCells.........................................................................................................

    @Test
    public void testSetCellsNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .setCells(null)
        );
    }

    @Test
    public void testSetCellsSame() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();

        assertSame(
            spreadsheetCellRange,
            spreadsheetCellRange.setCells(CELLS)
        );
    }

    @Test
    public void testSetCellsWithDifferent() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();
        final Set<SpreadsheetCell> differentCells = Sets.of(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("'different")
            )
        );

        final SpreadsheetCellRange different = spreadsheetCellRange.setCells(differentCells);

        assertNotSame(
            spreadsheetCellRange,
            different
        );

        this.rangeAndCheck(different);
        this.cellsAndCheck(different, differentCells);
        this.spreadsheetCellValueKindAndCheck(
            different,
            SpreadsheetCellValueKind.CELL
        );

        this.rangeAndCheck(spreadsheetCellRange);
        this.cellsAndCheck(spreadsheetCellRange);

        this.isEmptyAndCheck(
            spreadsheetCellRange,
            false
        );

        this.isEmptyAndCheck(
            different,
            false
        );
    }

    @Test
    public void testSetCellsWithEmpty() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();
        final Set<SpreadsheetCell> differentCells = Sets.empty();

        final SpreadsheetCellRange different = spreadsheetCellRange.setCells(differentCells);

        this.rangeAndCheck(different);
        this.cellsAndCheck(different, differentCells);
        this.spreadsheetCellValueKindAndCheck(
            different,
            SpreadsheetCellValueKind.CELL
        );

        this.isEmptyAndCheck(
            different,
            true
        );
    }

    // helpers..........................................................................................................

    private void rangeAndCheck(final SpreadsheetCellRange spreadsheetCellRange) {
        this.rangeAndCheck(
            spreadsheetCellRange,
            RANGE
        );
    }

    private void rangeAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                               final SpreadsheetCellRangeReference range) {
        this.checkEquals(
            range,
            spreadsheetCellRange.range()
        );
    }

    // setSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSetSpreadsheetCellValueKindWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .setSpreadsheetCellValueKind(null)
        );
    }

    @Test
    public void testSetSpreadsheetCellValueKindWithIncompatible() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> new SpreadsheetCellRange(
                    RANGE,
                    SpreadsheetCellValueKind.CURRENCY,
                    CELLS,
                    null
                ).setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER)
            ),
            "Cannot convert CURRENCY to CURRENCY_EXCHANGE_RATER"
        );
    }

    @Test
    public void testSetSpreadsheetCellValueKindWithIncompatible2() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> new SpreadsheetCellRange(
                    RANGE,
                    SpreadsheetCellValueKind.LOCALE,
                    CELLS,
                    null
                ).setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE)
            ),
            "Cannot convert LOCALE to VALUE_TYPE"
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithSame() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.CELL
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithCurrency() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.CURRENCY,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CURRENCY,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToCurrencyMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_CURRENCY,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithCurrencyExchangeRater() {

        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithDateTimeSymbols() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToDateTimeSymbolsMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_DATE_TIME_SYMBOLS,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithDecimalNumberSymbols() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToDecimalNumberSymbolsMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithFormatter() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.FORMATTER,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.FORMATTER,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_FORMATTER_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithFormula() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.FORMULA,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.FORMULA,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetFormulaMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            SpreadsheetFormula.EMPTY.setText(
                                A1_CELL.formula()
                                    .text()
                            ),
                            B2,
                            B2_CELL.formula()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithLocale() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.LOCALE,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.LOCALE,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_LOCALE,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithOutput() {
        final Optional<TextNode> output = A1_CELL.output();

        this.checkNotEquals(
            SpreadsheetCell.NO_OUTPUT,
            output
        );

        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.OUTPUT,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.OUTPUT,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToTextNodeMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            output,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithParser() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.PARSER,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.PARSER,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_PARSER_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithStyle() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.STYLE,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.STYLE,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToTextStyleMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            TEXT_STYLE,
                            B2,
                            TextStyle.EMPTY
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithValidator() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.VALIDATOR,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALIDATOR,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToValidatorSelectorMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_VALIDATOR_SELECTOR,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithValue() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.VALUE,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALUE,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToObjectMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_VALUE,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetSpreadsheetCellValueWithValueType() {
        this.setSpreadsheetCellValueKindAndCheck(
            this.createObject(),
            SpreadsheetCellValueKind.VALUE_TYPE,
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALUE_TYPE,
                CELLS,
                Cast.to(
                    SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(
                        Maps.of(
                            SpreadsheetSelection.A1,
                            OPTIONAL_VALUE_TYPE,
                            B2,
                            Optional.empty()
                        )
                    )
                )
            )
        );
    }
    
    private void setSpreadsheetCellValueKindAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                                                     final SpreadsheetCellValueKind spreadsheetCellValueKind) {
        this.setSpreadsheetCellValueKindAndCheck(
            spreadsheetCellRange,
            spreadsheetCellValueKind,
            spreadsheetCellRange
        );
    }

    private void setSpreadsheetCellValueKindAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                                                     final SpreadsheetCellValueKind spreadsheetCellValueKind,
                                                     final SpreadsheetCellRange expected) {
        final SpreadsheetCellRange actual = spreadsheetCellRange.setSpreadsheetCellValueKind(spreadsheetCellValueKind);

        if (expected.equals(spreadsheetCellRange)) {
            assertSame(
                expected,
                actual,
                () -> "setSpreadsheetCellValueKind " + spreadsheetCellValueKind
            );
        } else {
            this.checkEquals(
                expected,
                actual,
                () -> "setSpreadsheetCellValueKind " + spreadsheetCellValueKind
            );
        }

        this.spreadsheetCellValueKindAndCheck(
            actual,
            spreadsheetCellValueKind
        );
    }

    // setValue.........................................................................................................

    @Test
    public void testSetValueWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellRange.EMPTY.setValue(null)
        );
    }

    @Test
    public void testSetValueWithInvalidValueFails() {
        this.getMessageAndCheck(
            assertThrows(
                IllegalArgumentException.class,
                () -> SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CELL)
                    .setValue(
                        Maps.of(
                            A1_CELL.reference(),
                            (Object) "***Not SpreadsheetCell ***"
                        )
                    )
            ),
            "Required SpreadsheetCell got String"
        );
    }

    @Test
    public void testSetValueWithSame() {
        final SpreadsheetCellRange spreadsheetCellRange = this.createObject();

        this.setValueAndCheck(
            spreadsheetCellRange,
            spreadsheetCellRange.value(),
            spreadsheetCellRange
        );
    }

    @Test
    public void testSetValueWithDifferent() {
        final Map<SpreadsheetCellReference, SpreadsheetCell> value = Map.of(
            B2_CELL.reference(),
            B2_CELL
        );

        this.setValueAndCheck(
            this.createObject(),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CELL,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetCellMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentCurrency() {
        final Map<SpreadsheetCellReference, Optional<Currency>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_CURRENCY
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CURRENCY,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToCurrencyMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentCurrencyExchangeRater() {
        final Map<SpreadsheetCellReference, Optional<CurrencyExchangeRaterSelector>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_CURRENCY_EXCHANGE_RATER_SELECTOR
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentDateTimeSymbol() {
        final Map<SpreadsheetCellReference, Optional<DateTimeSymbols>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_DATE_TIME_SYMBOLS
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DATE_TIME_SYMBOLS),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToDateTimeSymbolsMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentDecimalNumberSymbol() {
        final Map<SpreadsheetCellReference, Optional<DecimalNumberSymbols>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_DECIMAL_NUMBER_SYMBOLS
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToDecimalNumberSymbolsMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentFormatter() {
        final Map<SpreadsheetCellReference, Optional<SpreadsheetFormatterSelector>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_FORMATTER_SELECTOR
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMATTER),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.FORMATTER,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentFormulaWithOnlyText() {
        final SpreadsheetFormula spreadsheetFormula = SpreadsheetFormula.EMPTY.setText("=1+2");

        final Map<SpreadsheetCellReference, SpreadsheetFormula> value = Map.of(
            B2,
            spreadsheetFormula
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA)
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1.setFormula(spreadsheetFormula),
                        B2.setFormula(SpreadsheetFormula.EMPTY)
                    )
                ),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.FORMULA,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetFormulaMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentFormulaWithManyProperties() {
        final String formulaText = "=1+2";

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA),
            Map.of(
                B2,
                SpreadsheetFormula.EMPTY.setText(formulaText)
                    .setValueType(OPTIONAL_DIFFERENT_VALUE_TYPE)
            ),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.FORMULA,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetFormulaMap.EMPTY.setMap(
                        Map.of(
                            B2,
                            SpreadsheetFormula.EMPTY.setText(formulaText)
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentLocale() {
        final Map<SpreadsheetCellReference, Optional<Locale>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_LOCALE
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.LOCALE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentOutput() {
        final Map<SpreadsheetCellReference, Optional<TextNode>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_OUTPUT
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.OUTPUT),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.OUTPUT,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToTextNodeMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentParser() {
        final Map<SpreadsheetCellReference, Optional<SpreadsheetParserSelector>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_PARSER_SELECTOR
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.PARSER),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.PARSER,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentStyle() {
        final Map<SpreadsheetCellReference, TextStyle> value = Map.of(
            B2_CELL.reference(),
            DIFFERENT_TEXT_STYLE
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.STYLE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToTextStyleMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentValidator() {
        final Map<SpreadsheetCellReference, Optional<ValidatorSelector>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_VALIDATOR_SELECTOR
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALIDATOR),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALIDATOR,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToValidatorSelectorMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueWithDifferentValue() {
        final Map<SpreadsheetCellReference, Optional<Object>> value = Map.of(
            B2_CELL.reference(),
            OPTIONAL_VALUE
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE),
            Cast.to(value),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALUE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToObjectMap.EMPTY.setMap(value)
                )
            )
        );
    }

    @Test
    public void testSetValueTypeWithDifferentValueType() {
        final Map<SpreadsheetCellReference, Optional<ValueType>> valueType = Map.of(
            B2_CELL.reference(),
            OPTIONAL_DIFFERENT_VALUE_TYPE
        );

        this.setValueAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE),
            Cast.to(valueType),
            new SpreadsheetCellRange(
                RANGE,
                SpreadsheetCellValueKind.VALUE_TYPE,
                null,
                Cast.to(
                    SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(valueType)
                )
            )
        );
    }

    private void setValueAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                                  final Map<SpreadsheetCellReference, ? super Object> value,
                                  final SpreadsheetCellRange expected) {
        final SpreadsheetCellRange actual = spreadsheetCellRange.setValue(value);

        if (expected.equals(spreadsheetCellRange)) {
            assertSame(
                expected,
                actual,
                () -> "setValue " + value
            );
        } else {
            this.checkEquals(
                expected,
                actual,
                () -> "setValue " + value
            );
        }
    }

    // setDelimiterStringList...........................................................................................

    @Test
    public void testSetDelimiterStringListWithNullDelimiterStringListFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .setDelimiterStringList(null)
        );
    }

    @Test
    public void testSetDelimiterStringListWithSameCsvStringList() {
        this.setDelimiterStringListAndCheck(
            SpreadsheetCellRange.EMPTY,
            CsvStringList.EMPTY
        );
    }

    @Test
    public void testSetDelimiterStringListWithSamePipeStringList() {
        this.setDelimiterStringListAndCheck(
            SpreadsheetCellRange.EMPTY,
            PipeStringList.EMPTY
        );
    }

    @Test
    public void testSetDelimiterStringListWithSameSemiColonStringList() {
        this.setDelimiterStringListAndCheck(
            SpreadsheetCellRange.EMPTY,
            SemiColonStringList.EMPTY
        );
    }

    @Test
    public void testSetDelimiterStringListWithSameTsvStringList() {
        this.setDelimiterStringListAndCheck(
            SpreadsheetCellRange.EMPTY,
            TsvStringList.EMPTY
        );
    }

    private final static SpreadsheetCellRangeReference DIFFERENT_RANGE = SpreadsheetSelection.parseCellRange("C3:E5");

    private final static SpreadsheetCellReference E5 = DIFFERENT_RANGE.end();

    @Test
    public void testSetDelimiterStringListWithSameCsvStringList2() {
        this.setDelimiterStringListAndCheck(
            SpreadsheetCellRange.EMPTY.setRange(DIFFERENT_RANGE)
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY)
                .setValue(
                    Maps.of(
                        C3,
                        OPTIONAL_CURRENCY,
                        E5,
                        OPTIONAL_DIFFERENT_CURRENCY
                    )
                ),
            CsvStringList.parse(
                "AUD\n" + // 3
                    "\n" + // 4
                    ",,NZD"
            )
        );
    }

    @Test
    public void testSetDelimiterStringListWithDifferentCsvStringList() {
        this.setDelimiterStringListAndCheck(
            SpreadsheetCellRange.EMPTY.setRange(DIFFERENT_RANGE)
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY)
                .setValue(
                    Maps.of(
                        C3,
                        OPTIONAL_CURRENCY
                    )
                ),
            CsvStringList.parse(
                "AUD\n" + // 3
                    "\n" + // 4
                    ",,NZD"
            ),
            SpreadsheetCellRange.EMPTY.setRange(DIFFERENT_RANGE)
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY)
                .setValue(
                    Maps.of(
                        C3,
                        OPTIONAL_CURRENCY,
                        E5,
                        OPTIONAL_DIFFERENT_CURRENCY
                    )
                )
        );
    }

    private <DSL extends DelimiterStringList<DSL>> void setDelimiterStringListAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                                                                                       final DSL delimiterStringList) {
        this.setDelimiterStringListAndCheck(
            spreadsheetCellRange,
            delimiterStringList,
            spreadsheetCellRange
        );
    }

    private <DSL extends DelimiterStringList<DSL>> void setDelimiterStringListAndCheck(final SpreadsheetCellRange spreadsheetCellRange,
                                                                                       final DSL delimiterStringList,
                                                                                       final SpreadsheetCellRange expected) {
        final SpreadsheetCellRange actual = spreadsheetCellRange.setDelimiterStringList(delimiterStringList);
        if (expected.equals(spreadsheetCellRange)) {
            assertSame(
                expected,
                actual,
                () -> "setDelimiterStringList " + delimiterStringList
            );
        } else {
            this.checkEquals(
                expected,
                actual,
                () -> "setDelimiterStringList " + delimiterStringList
            );

            this.rangeAndCheck(
                expected,
                actual.range()
            );

            this.spreadsheetCellValueKindAndCheck(
                expected,
                actual.spreadsheetCellValueKind()
            );
        }
    }

    // move.............................................................................................................

    @Test
    public void testMoveNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject().move(null)
        );
    }

    @Test
    public void testMoveSame() {
        final SpreadsheetCellRange range = this.createObject();

        assertSame(
            range,
            range.move(RANGE)
        );
    }

    @Test
    public void testMoveSame2() {
        final SpreadsheetCellRangeReference moveToRange = SpreadsheetSelection.parseCellRange("$A1:B2");

        this.moveAndCheck(
            this.createObject(),
            moveToRange,
            moveToRange.setCells(CELLS)
        );
    }

    @Test
    public void testMoveSameOriginSmallerDimensions() {
        final SpreadsheetCellRangeReference moveTo = SpreadsheetSelection.parseCellRange("A1:A2");

        this.moveAndCheck(
            this.createObject(),
            moveTo,
            moveTo.setCells(
                Sets.of(
                    A1_CELL
                )
            )
        );
    }

    @Test
    public void testMoveCell() {
        final SpreadsheetCellRangeReference moveTo = SpreadsheetSelection.parseCellRange("B2:C3");

        this.moveAndCheck(
            SpreadsheetCellRange.EMPTY.setRange(RANGE)
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                HasSpreadsheetMetadataTesting.parseFormula("=100+B2")
                            ),
                        B2.setFormula(
                            HasSpreadsheetMetadataTesting.parseFormula("=200+B3")
                        )
                    )
                ),
            moveTo,
            moveTo.setCells(
                Sets.of(
                    B2.setFormula(
                        HasSpreadsheetMetadataTesting.parseFormula("=100+C3")
                    ),
                    C3.setFormula(
                        HasSpreadsheetMetadataTesting.parseFormula("=200+C4")
                    )
                )
            )
        );
    }

    @Test
    public void testMoveCellSmallerRange() {
        final SpreadsheetCellRangeReference moveTo = B2.toCellRange();

        this.moveAndCheck(
            SpreadsheetCellRange.EMPTY.setRange(RANGE)
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1
                            .setFormula(
                                HasSpreadsheetMetadataTesting.parseFormula("=100+B2")
                            ),
                        B2.setFormula(
                            HasSpreadsheetMetadataTesting.parseFormula("=200+B3")
                        )
                    )
                ),
            moveTo,
            moveTo.setCells(
                Sets.of(
                    B2.setFormula(
                        HasSpreadsheetMetadataTesting.parseFormula("=100+C3")
                    )
                )
            )
        );
    }

    private void moveAndCheck(final SpreadsheetCellRange from,
                              final SpreadsheetCellRangeReference moveTo,
                              final SpreadsheetCellRange expected) {
        final SpreadsheetCellRange moved = from.move(moveTo);
        assertNotSame(
            expected,
            moved
        );

        this.rangeAndCheck(from);

        this.checkEquals(
            expected,
            moved
        );

        this.spreadsheetCellValueKindAndCheck(
            expected,
            SpreadsheetCellValueKind.CELL
        );
    }

    // sort.............................................................................................................

    private final static BiConsumer<SpreadsheetCell, SpreadsheetCell> MOVED_CELLS_BICONSUMER = (from, to) -> {
        throw new UnsupportedOperationException();
    };

    @Test
    public void testSortWithNullComparatorsFails() {
        this.sortFails(
            null,
            MOVED_CELLS_BICONSUMER,
            SpreadsheetComparatorContexts.fake()
        );
    }

    @Test
    public void testSortWithColumnComparatorsOutOfBoundsFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createObject()
                .sort(
                    Lists.of(
                        SpreadsheetColumnOrRowSpreadsheetComparators.with(
                            SpreadsheetSelection.parseColumn("B"),
                            Lists.of(
                                SpreadsheetComparators.text()
                            )
                        ),
                        SpreadsheetColumnOrRowSpreadsheetComparators.with(
                            SpreadsheetSelection.parseColumn("C"),
                            Lists.of(
                                SpreadsheetComparators.text()
                            )
                        ),
                        SpreadsheetColumnOrRowSpreadsheetComparators.with(
                            SpreadsheetSelection.parseColumn("ZZ"),
                            Lists.of(
                                SpreadsheetComparators.text()
                            )
                        )
                    ),
                    MOVED_CELLS_BICONSUMER,
                    SpreadsheetComparatorContexts.fake()
                )
        );

        this.getMessageAndCheck(
            thrown,
            "Invalid column(s) C, ZZ are not within A1:B2"
        );
    }

    @Test
    public void testSortWithRowComparatorsOutOfBoundsFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createObject()
                .sort(
                    Lists.of(
                        SpreadsheetColumnOrRowSpreadsheetComparators.with(
                            SpreadsheetSelection.parseRow("2"),
                            Lists.of(
                                SpreadsheetComparators.text()
                            )
                        ),
                        SpreadsheetColumnOrRowSpreadsheetComparators.with(
                            SpreadsheetSelection.parseRow("3"),
                            Lists.of(
                                SpreadsheetComparators.text()
                            )
                        ),
                        SpreadsheetColumnOrRowSpreadsheetComparators.with(
                            SpreadsheetSelection.parseRow("99"),
                            Lists.of(
                                SpreadsheetComparators.text()
                            )
                        )
                    ),
                    MOVED_CELLS_BICONSUMER,
                    SpreadsheetComparatorContexts.fake()
                )
        );

        this.getMessageAndCheck(
            thrown,
            "Invalid row(s) 3, 99 are not within A1:B2"
        );
    }

    @Test
    public void testSortWithNullMovedCellsBiConsumerFails() {
        this.sortFails(
            SpreadsheetColumnOrRowSpreadsheetComparators.parse(
                "A=text",
                SpreadsheetComparatorProviders.spreadsheetComparators(),
                PROVIDER_CONTEXT
            ),
            null,
            SpreadsheetComparatorContexts.fake()
        );
    }

    @Test
    public void testSortWithNullContextFails() {
        this.sortFails(
            SpreadsheetColumnOrRowSpreadsheetComparators.parse(
                "A=text",
                SpreadsheetComparatorProviders.spreadsheetComparators(),
                PROVIDER_CONTEXT
            ),
            MOVED_CELLS_BICONSUMER,
            null
        );
    }

    private void sortFails(final List<SpreadsheetColumnOrRowSpreadsheetComparators> comparators,
                           final BiConsumer<SpreadsheetCell, SpreadsheetCell> movedCells,
                           final SpreadsheetComparatorContext context) {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .sort(
                    comparators,
                    movedCells,
                    context
                )
        );
    }

    @Test
    public void testSortColumnNoChanges() {
        final Set<SpreadsheetCell> cells = Sets.of(
            cellWithValue("A1", "1a"),
            cellWithValue("B2", "2b")
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        this.sortAndCheck(
            cellRange,
            "A=text",
            MOVED_CELLS_BICONSUMER,
            cellRange
        );
    }

    @Test
    public void testSortColumnNoChanges2() {
        final Set<SpreadsheetCell> cells = Sets.of(
            cell("A1"),
            cell("B2")
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        this.sortAndCheck(
            cellRange,
            "A=text",
            MOVED_CELLS_BICONSUMER,
            cellRange
        );
    }

    @Test
    public void testSortRowNoChanges() {
        final Set<SpreadsheetCell> cells = Sets.of(
            cellWithValue("A1", "1a"),
            cellWithValue("B2", "2b")
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        this.sortAndCheck(
            cellRange,
            "1=text",
            MOVED_CELLS_BICONSUMER,
            cellRange
        );
    }

    @Test
    public void testSortRowNoChanges2() {
        final Set<SpreadsheetCell> cells = Sets.of(
            cell("A1"),
            cell("B2")
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        this.sortAndCheck(
            cellRange,
            "1=text",
            MOVED_CELLS_BICONSUMER,
            cellRange
        );
    }

    @Test
    public void testSortColumnRowSwapped() {
        final SpreadsheetCell a1 = cellWithValue("A1", "BBB");
        final SpreadsheetCell a2 = cellWithValue("A2", "AAA");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            a2
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA");
        final SpreadsheetCell newA2 = this.cellWithValue("A2", "BBB");

        final Map<SpreadsheetCell, SpreadsheetCell> remapped = Maps.sorted(SpreadsheetCell.REFERENCE_COMPARATOR);

        this.sortAndCheck(
            cellRange,
            "A=text",
            remapped::put,
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newA2
                )
            )
        );

        this.checkEquals(
            Maps.of(
                a1, newA2,
                a2, newA1
            ),
            remapped,
            "remapped"
        );
    }

    @Test
    public void testSortRowColumnSwapped() {
        final SpreadsheetCell a1 = cellWithValue("A1", "BBB");
        final SpreadsheetCell b1 = cellWithValue("B1", "AAA");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            b1
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "BBB");

        final Map<SpreadsheetCell, SpreadsheetCell> remapped = Maps.sorted(SpreadsheetCell.REFERENCE_COMPARATOR);

        this.sortAndCheck(
            cellRange,
            "1=text",
            remapped::put,
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newB1
                )
            )
        );

        this.checkEquals(
            Maps.of(
                a1, newB1,
                b1, newA1
            ),
            remapped,
            "remapped"
        );
    }

    @Test
    public void testSortColumnRowSwapped2() {
        final SpreadsheetCell a1 = cellWithValue("A1", "BBB1");
        final SpreadsheetCell b1 = cellWithValue("B1", "BBB2");
        final SpreadsheetCell a2 = cellWithValue("A2", "AAA1");
        final SpreadsheetCell b2 = cellWithValue("B2", "AAA2");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            b1,
            a2,
            b2
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA1");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "AAA2");
        final SpreadsheetCell newA2 = this.cellWithValue("A2", "BBB1");
        final SpreadsheetCell newB2 = this.cellWithValue("B2", "BBB2");

        this.sortAndCheck(
            cellRange,
            "A=text",
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newB1,
                    newA2,
                    newB2
                )
            ),
            Maps.of(
                a1, newA2,
                b1, newB2,
                a2, newA1,
                b2, newB1
            )
        );
    }

    @Test
    public void testSortRowColumnSwapped2() {
        final SpreadsheetCell a1 = cellWithValue("A1", "BBB1");
        final SpreadsheetCell a2 = cellWithValue("A2", "BBB2");
        final SpreadsheetCell b1 = cellWithValue("B1", "AAA1");
        final SpreadsheetCell b2 = cellWithValue("B2", "AAA2");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            a2,
            b1,
            b2
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:B2")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA1");
        final SpreadsheetCell newA2 = this.cellWithValue("A2", "AAA2");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "BBB1");
        final SpreadsheetCell newB2 = this.cellWithValue("B2", "BBB2");

        this.sortAndCheck(
            cellRange,
            "1=text",
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newA2,
                    newB1,
                    newB2
                )
            ),
            Maps.of(
                a1, newB1,
                a2, newB2,
                b1, newA1,
                b2, newA2
            )
        );
    }

    @Test
    public void testSortColumnRowSwappedEmptyRow() {
        final SpreadsheetCell a1 = cellWithValue("A1", "BBB1");
        final SpreadsheetCell b1 = cellWithValue("B1", "BBB2");
        final SpreadsheetCell a2 = cellWithValue("A2", "AAA1");
        final SpreadsheetCell b2 = cellWithValue("B2", "AAA2");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            b1,
            a2,
            b2
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:C3")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA1");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "AAA2");
        final SpreadsheetCell newA2 = this.cellWithValue("A2", "BBB1");
        final SpreadsheetCell newB2 = this.cellWithValue("B2", "BBB2");

        this.sortAndCheck(
            cellRange,
            "A=text",
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newB1,
                    newA2,
                    newB2
                )
            ),
            Maps.of(
                a1, newA2,
                b1, newB2,
                a2, newA1,
                b2, newB1
            )
        );
    }

    @Test
    public void testSortColumnRowSwappedUnmovedRow() {
        final SpreadsheetCell a1 = cellWithValue("A1", "BBB1");
        final SpreadsheetCell b1 = cellWithValue("B1", "BBB2");
        final SpreadsheetCell a2 = cellWithValue("A2", "AAA1");
        final SpreadsheetCell b2 = cellWithValue("B2", "AAA2");

        final SpreadsheetCell a3 = cellWithValue("A3", "ZZZ");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            b1,
            a2,
            b2,
            a3
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:C3")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA1");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "AAA2");
        final SpreadsheetCell newA2 = this.cellWithValue("A2", "BBB1");
        final SpreadsheetCell newB2 = this.cellWithValue("B2", "BBB2");

        this.sortAndCheck(
            cellRange,
            "A=text",
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newB1,
                    newA2,
                    newB2,
                    a3
                )
            ),
            Maps.of(
                a1, newA2,
                b1, newB2,
                a2, newA1,
                b2, newB1
            )
        );
    }

    @Test
    public void testSortColumnRowSwappedUnmovedRow2() {
        final SpreadsheetCell a1 = cellWithValue("A1", "ZZZ1");
        final SpreadsheetCell b1 = cellWithValue("B1", "ZZZ2");

        final SpreadsheetCell a2 = cellWithValue("a2", "MMM");

        final SpreadsheetCell a3 = cellWithValue("A3", "AAA1");
        final SpreadsheetCell b3 = cellWithValue("B3", "AAA2");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            b1,
            a2,
            a3,
            b3
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:C3")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA1");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "AAA2");
        final SpreadsheetCell newA3 = this.cellWithValue("A3", "ZZZ1");
        final SpreadsheetCell newB3 = this.cellWithValue("B3", "ZZZ2");

        this.sortAndCheck(
            cellRange,
            "A=text",
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newB1,
                    a2,
                    newA3,
                    newB3
                )
            ),
            Maps.of(
                a1, newA3,
                b1, newB3,
                a3, newA1,
                b3, newB1
            )
        );
    }

    @Test
    public void testSortColumnRowSwappedFormulaExpressionReferencesUpdated() {
        final SpreadsheetCell a1 = cellWithFormula("A1", "=B1", "BBB1");
        final SpreadsheetCell b1 = cellWithValue("B1", "BBB2");
        final SpreadsheetCell a2 = cellWithValue("A2", "AAA1");
        final SpreadsheetCell b2 = cellWithValue("B2", "AAA2");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            b1,
            a2,
            b2
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:C3")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA1");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "AAA2");
        final SpreadsheetCell newA2 = this.cellWithFormula("A2", "=B2"); // value lost because formula rewritten
        final SpreadsheetCell newB2 = this.cellWithValue("B2", "BBB2");

        this.sortAndCheck(
            cellRange,
            "A=text",
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newB1,
                    newA2,
                    newB2
                )
            ),
            Maps.of(
                a1, newA2,
                b1, newB2,
                a2, newA1,
                b2, newB1
            )
        );
    }

    @Test
    public void testSortColumnRowSwappedFormulaExpressionAbsoluteReferences() {
        final SpreadsheetCell a1 = cellWithFormula("A1", "=$B$1", "BBB1");
        final SpreadsheetCell b1 = cellWithValue("B1", "BBB2");
        final SpreadsheetCell a2 = cellWithValue("A2", "AAA1");
        final SpreadsheetCell b2 = cellWithValue("B2", "AAA2");

        final Set<SpreadsheetCell> cells = Sets.of(
            a1,
            b1,
            a2,
            b2
        );

        final SpreadsheetCellRange cellRange = SpreadsheetSelection.parseCellRange("A1:C3")
            .setCells(cells);

        final SpreadsheetCell newA1 = this.cellWithValue("A1", "AAA1");
        final SpreadsheetCell newB1 = this.cellWithValue("B1", "AAA2");
        final SpreadsheetCell newA2 = this.cellWithFormula("A2", "=$B$1", "BBB1"); // value not LOST
        final SpreadsheetCell newB2 = this.cellWithValue("B2", "BBB2");

        this.sortAndCheck(
            cellRange,
            "A=text",
            cellRange.setCells(
                Sets.of(
                    newA1,
                    newB1,
                    newA2,
                    newB2
                )
            ),
            Maps.of(
                a1, newA2,
                b1, newB2,
                a2, newA1,
                b2, newB1
            )
        );
    }

    private SpreadsheetCell cell(final String reference) {
        return this.cellWithValue(
            reference,
            Optional.empty()
        );
    }

    private SpreadsheetCell cellWithValue(final String reference,
                                          final Object value) {
        return this.cellWithValue(
            reference,
            Optional.of(value)
        );
    }

    private SpreadsheetCell cellWithValue(final String reference,
                                          final Optional<Object> value) {
        return SpreadsheetSelection.parseCell(reference)
            .setFormula(SpreadsheetFormula.EMPTY.setValue(
                value
            ));
    }

    private SpreadsheetCell cellWithFormula(final String reference,
                                            final String formula) {
        return this.cellWithFormula(
            reference,
            formula,
            Optional.empty()
        );
    }

    private SpreadsheetCell cellWithFormula(final String reference,
                                            final String formula,
                                            final Object value) {
        return this.cellWithFormula(
            reference,
            formula,
            Optional.of(value)
        );
    }

    private SpreadsheetCell cellWithFormula(final String reference,
                                            final String formula,
                                            final Optional<Object> value) {
        return SpreadsheetSelection.parseCell(reference)
            .setFormula(
                HasSpreadsheetMetadataTesting.parseFormula(formula)
                    .setValue(
                        value
                    )
            );
    }

    private void sortAndCheck(final SpreadsheetCellRange range,
                              final String comparators,
                              final SpreadsheetCellRange expected,
                              final Map<SpreadsheetCell, SpreadsheetCell> expectedMovedCells) {
        final Map<SpreadsheetCell, SpreadsheetCell> remapped = Maps.sorted(SpreadsheetCell.REFERENCE_COMPARATOR);

        this.sortAndCheck(
            range,
            comparators,
            remapped::put,
            SPREADSHEET_COMPARATOR_CONTEXT,
            expected
        );

        this.checkEquals(
            expectedMovedCells,
            remapped,
            "remapped"
        );
    }

    private void sortAndCheck(final SpreadsheetCellRange range,
                              final String comparators,
                              final BiConsumer<SpreadsheetCell, SpreadsheetCell> movedCells,
                              final SpreadsheetCellRange expected) {
        this.sortAndCheck(
            range,
            comparators,
            movedCells,
            SPREADSHEET_COMPARATOR_CONTEXT,
            expected
        );
    }

    private void sortAndCheck(final SpreadsheetCellRange range,
                              final String comparators,
                              final BiConsumer<SpreadsheetCell, SpreadsheetCell> movedCells,
                              final SpreadsheetComparatorContext context,
                              final SpreadsheetCellRange expected) {
        this.sortAndCheck(
            range,
            SpreadsheetColumnOrRowSpreadsheetComparators.parse(
                comparators,
                SpreadsheetComparatorProviders.spreadsheetComparators(),
                PROVIDER_CONTEXT
            ),
            movedCells,
            context,
            expected
        );
    }

    private void sortAndCheck(final SpreadsheetCellRange range,
                              final List<SpreadsheetColumnOrRowSpreadsheetComparators> comparators,
                              final BiConsumer<SpreadsheetCell, SpreadsheetCell> movedCells,
                              final SpreadsheetComparatorContext context,
                              final SpreadsheetCellRange expected) {
        final SpreadsheetCellRange actual = range.sort(
            comparators,
            movedCells,
            context
        );

        this.checkEquals(
            expected,
            actual,
            () -> range.range() + " sort " + comparators
        );

        this.spreadsheetCellValueKindAndCheck(
            actual,
            SpreadsheetCellValueKind.CELL
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrintWhenSpreadsheetCellValueKindCell() {
        this.treePrintAndCheck(
            this.createObject(),
            "A1:B2\n" +
                "  CELL\n" +
                "    Cell A1\n" +
                "      Formula\n" +
                "        valueType:\n" +
                "          text/Text\n" +
                "        value:\n" +
                "          \"***value***\"\n" +
                "      currency:\n" +
                "        AUD (java.util.Currency)\n" +
                "      currencyExchangeRater:\n" +
                "        test-currency-exchange-rater-111\n" +
                "      dateTimeSymbols:\n" +
                "        DateTimeSymbols\n" +
                "          ampms\n" +
                "            am\n" +
                "            pm\n" +
                "          monthNames\n" +
                "            January\n" +
                "            February\n" +
                "            March\n" +
                "            April\n" +
                "            May\n" +
                "            June\n" +
                "            July\n" +
                "            August\n" +
                "            September\n" +
                "            October\n" +
                "            November\n" +
                "            December\n" +
                "          monthNameAbbreviations\n" +
                "            Jan.\n" +
                "            Feb.\n" +
                "            Mar.\n" +
                "            Apr.\n" +
                "            May\n" +
                "            Jun.\n" +
                "            Jul.\n" +
                "            Aug.\n" +
                "            Sep.\n" +
                "            Oct.\n" +
                "            Nov.\n" +
                "            Dec.\n" +
                "          weekDayNames\n" +
                "            Sunday\n" +
                "            Monday\n" +
                "            Tuesday\n" +
                "            Wednesday\n" +
                "            Thursday\n" +
                "            Friday\n" +
                "            Saturday\n" +
                "          weekDayNameAbbreviations\n" +
                "            Sun.\n" +
                "            Mon.\n" +
                "            Tue.\n" +
                "            Wed.\n" +
                "            Thu.\n" +
                "            Fri.\n" +
                "            Sat.\n" +
                "      decimalNumberSymbols:\n" +
                "        DecimalNumberSymbols\n" +
                "          negativeSign\n" +
                "            '-'\n" +
                "          positiveSign\n" +
                "            '+'\n" +
                "          zeroDigit\n" +
                "            '0'\n" +
                "          currencySymbol\n" +
                "            \"$\"\n" +
                "          decimalSeparator\n" +
                "            '.'\n" +
                "          exponentSymbol\n" +
                "            \"e\"\n" +
                "          groupSeparator\n" +
                "            ','\n" +
                "          infinitySymbol\n" +
                "            \"∞\"\n" +
                "          monetaryDecimalSeparator\n" +
                "            '.'\n" +
                "          nanSymbol\n" +
                "            \"NaN\"\n" +
                "          percentSymbol\n" +
                "            '%'\n" +
                "          permillSymbol\n" +
                "            '‰'\n" +
                "      formatter:\n" +
                "        formatter-selector-111\n" +
                "      locale:\n" +
                "        en_AU (java.util.Locale)\n" +
                "      output:\n" +
                "        Text \"*output*\"\n" +
                "      parser:\n" +
                "        parser-selector-111\n" +
                "      style:\n" +
                "        TextStyle\n" +
                "          color=black\n" +
                "      validator:\n" +
                "        absolute-url\n" +
                "    Cell B2\n" +
                "      Formula\n" +
                "        text:\n" +
                "          \"=22\"\n"
        );
    }

    @Test
    public void testTreePrintWhenSpreadsheetCellValueKindCurrency() {
        this.treePrintAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY),
            "A1:B2\n" +
                "  CURRENCY\n" +
                "    A1\n" +
                "    AUD\n" +
                "    B2\n" +
                "    null\n"
        );
    }

    @Test
    public void testTreePrintWhenSpreadsheetCellValueKindLocale() {
        this.treePrintAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE),
            "A1:B2\n" +
                "  LOCALE\n" +
                "    A1\n" +
                "    en_AU\n" +
                "    B2\n" +
                "    null\n"
        );
    }

    @Test
    public void testTreePrintWhenSpreadsheetCellValueKindStyle() {
        this.treePrintAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE),
            "A1:B2\n" +
                "  STYLE\n" +
                "    A1\n" +
                "    TextStyle\n" +
                "      color=black\n" +
                "    B2\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindCell() {
        this.marshallAndCheck(
            this.createObject(),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"CELL\",\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"value\": \"***value***\",\n" +
                "        \"valueType\": \"Text\"\n" +
                "      },\n" +
                "      \"currency\": \"AUD\",\n" +
                "      \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "      \"dateTimeSymbols\": {\n" +
                "        \"ampms\": [\n" +
                "          \"am\",\n" +
                "          \"pm\"\n" +
                "        ],\n" +
                "        \"monthNames\": [\n" +
                "          \"January\",\n" +
                "          \"February\",\n" +
                "          \"March\",\n" +
                "          \"April\",\n" +
                "          \"May\",\n" +
                "          \"June\",\n" +
                "          \"July\",\n" +
                "          \"August\",\n" +
                "          \"September\",\n" +
                "          \"October\",\n" +
                "          \"November\",\n" +
                "          \"December\"\n" +
                "        ],\n" +
                "        \"monthNameAbbreviations\": [\n" +
                "          \"Jan.\",\n" +
                "          \"Feb.\",\n" +
                "          \"Mar.\",\n" +
                "          \"Apr.\",\n" +
                "          \"May\",\n" +
                "          \"Jun.\",\n" +
                "          \"Jul.\",\n" +
                "          \"Aug.\",\n" +
                "          \"Sep.\",\n" +
                "          \"Oct.\",\n" +
                "          \"Nov.\",\n" +
                "          \"Dec.\"\n" +
                "        ],\n" +
                "        \"weekDayNames\": [\n" +
                "          \"Sunday\",\n" +
                "          \"Monday\",\n" +
                "          \"Tuesday\",\n" +
                "          \"Wednesday\",\n" +
                "          \"Thursday\",\n" +
                "          \"Friday\",\n" +
                "          \"Saturday\"\n" +
                "        ],\n" +
                "        \"weekDayNameAbbreviations\": [\n" +
                "          \"Sun.\",\n" +
                "          \"Mon.\",\n" +
                "          \"Tue.\",\n" +
                "          \"Wed.\",\n" +
                "          \"Thu.\",\n" +
                "          \"Fri.\",\n" +
                "          \"Sat.\"\n" +
                "        ]\n" +
                "      },\n" +
                "      \"decimalNumberSymbols\": {\n" +
                "        \"negativeSign\": \"-\",\n" +
                "        \"positiveSign\": \"+\",\n" +
                "        \"zeroDigit\": \"0\",\n" +
                "        \"currencySymbol\": \"$\",\n" +
                "        \"decimalSeparator\": \".\",\n" +
                "        \"exponentSymbol\": \"e\",\n" +
                "        \"groupSeparator\": \",\",\n" +
                "        \"infinitySymbol\": \"∞\",\n" +
                "        \"monetaryDecimalSeparator\": \".\",\n" +
                "        \"nanSymbol\": \"NaN\",\n" +
                "        \"percentSymbol\": \"%\",\n" +
                "        \"permillSymbol\": \"‰\"\n" +
                "      },\n" +
                "      \"formatter\": \"formatter-selector-111\",\n" +
                "      \"locale\": \"en-AU\",\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"*output*\"\n" +
                "      },\n" +
                "      \"parser\": \"parser-selector-111\",\n" +
                "      \"style\": \"color: black\",\n" +
                "      \"validator\": \"absolute-url\"\n" +
                "    },\n" +
                "    \"B2\": {\n" +
                "      \"formula\": \"=22\"\n" +
                "    }\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindCurrency() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"CURRENCY\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"AUD\",\n" +
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindCurrencyExchangeRater() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"CURRENCY_EXCHANGE_RATER\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"test-currency-exchange-rater-111\",\n" +
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindDateTimeSymbols() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DATE_TIME_SYMBOLS),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"DATE_TIME_SYMBOLS\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": {\n" +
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
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindDecimalNumberSymbols() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"DECIMAL_NUMBER_SYMBOLS\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": {\n" +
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
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindFormatter() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMATTER),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"FORMATTER\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"formatter-selector-111\",\n" +
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindFormula() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"FORMULA\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"\",\n" +
                "    \"B2\": \"=22\"\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindLocale() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"LOCALE\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"en-AU\",\n" +
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindOutput() {
        this.marshallAndCheck(
            SpreadsheetCellRange.EMPTY.setRange(
                SpreadsheetSelection.parseCellRange("A1:C3")
            ).setCells(
                Sets.of(
                    A1_CELL,
                    B2_CELL,
                    C3.setFormula(SpreadsheetFormula.EMPTY)
                        .setOutput(
                            Optional.of(
                                TextNode.text("*Output*")
                                    .setTextStyle(TEXT_STYLE)
                            )
                        )
                )
            ).setSpreadsheetCellValueKind(SpreadsheetCellValueKind.OUTPUT),
            "{\n" +
                "  \"range\": \"A1:C3\",\n" +
                "  \"spreadsheetCellValueKind\": \"OUTPUT\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*output*\"\n" +
                "    },\n" +
                "    \"B2\": null,\n" +
                "    \"C3\": {\n" +
                "      \"type\": \"text-style-node\",\n" +
                "      \"value\": {\n" +
                "        \"styles\": {\n" +
                "          \"color\": \"black\"\n" +
                "        },\n" +
                "        \"children\": [\n" +
                "          {\n" +
                "            \"type\": \"text\",\n" +
                "            \"value\": \"*Output*\"\n" +
                "          }\n" +
                "        ]\n" +
                "      }\n" +
                "    }\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindParser() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.PARSER),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"PARSER\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"parser-selector-111\",\n" +
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindStyle() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"STYLE\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"color: black\",\n" +
                "    \"B2\": \"\"\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindValidator() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALIDATOR),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"VALIDATOR\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"absolute-url\",\n" +
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindValue() {
        this.marshallAndCheck(
            SpreadsheetCellRange.EMPTY.setRange(
                SpreadsheetSelection.parseCellRange("A1:C3")
            ).setCells(
                Sets.of(
                    A1_CELL,
                    B2_CELL,
                    C3.setFormula(
                        SpreadsheetFormula.EMPTY.setValue(
                            Optional.of(
                                EXPRESSION_NUMBER_KIND.create(456)
                            )
                        )
                    )
                )
            ).setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE),
            "{\n" +
                "  \"range\": \"A1:C3\",\n" +
                "  \"spreadsheetCellValueKind\": \"VALUE\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"***value***\",\n" +
                "    \"B2\": null,\n" +
                "    \"C3\": {\n" +
                "      \"type\": \"expression-number\",\n" +
                "      \"value\": \"456\"\n" +
                "    }\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellValueKindValueType() {
        this.marshallAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE),
            "{\n" +
                "  \"range\": \"A1:B2\",\n" +
                "  \"spreadsheetCellValueKind\": \"VALUE_TYPE\",\n" +
                "  \"value\": {\n" +
                "    \"A1\": \"Text\",\n" +
                "    \"B2\": null\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWhenSpreadsheetCellRangeAllCells() {
        this.marshallAndCheck(
            this.createObject()
                .setRange(SpreadsheetSelection.ALL_CELLS),
            "{\n" +
                "  \"spreadsheetCellValueKind\": \"CELL\",\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"value\": \"***value***\",\n" +
                "        \"valueType\": \"Text\"\n" +
                "      },\n" +
                "      \"currency\": \"AUD\",\n" +
                "      \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "      \"dateTimeSymbols\": {\n" +
                "        \"ampms\": [\n" +
                "          \"am\",\n" +
                "          \"pm\"\n" +
                "        ],\n" +
                "        \"monthNames\": [\n" +
                "          \"January\",\n" +
                "          \"February\",\n" +
                "          \"March\",\n" +
                "          \"April\",\n" +
                "          \"May\",\n" +
                "          \"June\",\n" +
                "          \"July\",\n" +
                "          \"August\",\n" +
                "          \"September\",\n" +
                "          \"October\",\n" +
                "          \"November\",\n" +
                "          \"December\"\n" +
                "        ],\n" +
                "        \"monthNameAbbreviations\": [\n" +
                "          \"Jan.\",\n" +
                "          \"Feb.\",\n" +
                "          \"Mar.\",\n" +
                "          \"Apr.\",\n" +
                "          \"May\",\n" +
                "          \"Jun.\",\n" +
                "          \"Jul.\",\n" +
                "          \"Aug.\",\n" +
                "          \"Sep.\",\n" +
                "          \"Oct.\",\n" +
                "          \"Nov.\",\n" +
                "          \"Dec.\"\n" +
                "        ],\n" +
                "        \"weekDayNames\": [\n" +
                "          \"Sunday\",\n" +
                "          \"Monday\",\n" +
                "          \"Tuesday\",\n" +
                "          \"Wednesday\",\n" +
                "          \"Thursday\",\n" +
                "          \"Friday\",\n" +
                "          \"Saturday\"\n" +
                "        ],\n" +
                "        \"weekDayNameAbbreviations\": [\n" +
                "          \"Sun.\",\n" +
                "          \"Mon.\",\n" +
                "          \"Tue.\",\n" +
                "          \"Wed.\",\n" +
                "          \"Thu.\",\n" +
                "          \"Fri.\",\n" +
                "          \"Sat.\"\n" +
                "        ]\n" +
                "      },\n" +
                "      \"decimalNumberSymbols\": {\n" +
                "        \"negativeSign\": \"-\",\n" +
                "        \"positiveSign\": \"+\",\n" +
                "        \"zeroDigit\": \"0\",\n" +
                "        \"currencySymbol\": \"$\",\n" +
                "        \"decimalSeparator\": \".\",\n" +
                "        \"exponentSymbol\": \"e\",\n" +
                "        \"groupSeparator\": \",\",\n" +
                "        \"infinitySymbol\": \"∞\",\n" +
                "        \"monetaryDecimalSeparator\": \".\",\n" +
                "        \"nanSymbol\": \"NaN\",\n" +
                "        \"percentSymbol\": \"%\",\n" +
                "        \"permillSymbol\": \"‰\"\n" +
                "      },\n" +
                "      \"formatter\": \"formatter-selector-111\",\n" +
                "      \"locale\": \"en-AU\",\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"*output*\"\n" +
                "      },\n" +
                "      \"parser\": \"parser-selector-111\",\n" +
                "      \"style\": \"color: black\",\n" +
                "      \"validator\": \"absolute-url\"\n" +
                "    },\n" +
                "    \"B2\": {\n" +
                "      \"formula\": \"=22\"\n" +
                "    }\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshallWhenMissingSpreadsheetCellRange() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"spreadsheetCellValueKind\": \"CELL\",\n" +
                "  \"cells\": {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"value\": \"***value***\",\n" +
                "        \"valueType\": \"Text\"\n" +
                "      },\n" +
                "      \"currency\": \"AUD\",\n" +
                "      \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "      \"dateTimeSymbols\": {\n" +
                "        \"ampms\": [\n" +
                "          \"am\",\n" +
                "          \"pm\"\n" +
                "        ],\n" +
                "        \"monthNames\": [\n" +
                "          \"January\",\n" +
                "          \"February\",\n" +
                "          \"March\",\n" +
                "          \"April\",\n" +
                "          \"May\",\n" +
                "          \"June\",\n" +
                "          \"July\",\n" +
                "          \"August\",\n" +
                "          \"September\",\n" +
                "          \"October\",\n" +
                "          \"November\",\n" +
                "          \"December\"\n" +
                "        ],\n" +
                "        \"monthNameAbbreviations\": [\n" +
                "          \"Jan.\",\n" +
                "          \"Feb.\",\n" +
                "          \"Mar.\",\n" +
                "          \"Apr.\",\n" +
                "          \"May\",\n" +
                "          \"Jun.\",\n" +
                "          \"Jul.\",\n" +
                "          \"Aug.\",\n" +
                "          \"Sep.\",\n" +
                "          \"Oct.\",\n" +
                "          \"Nov.\",\n" +
                "          \"Dec.\"\n" +
                "        ],\n" +
                "        \"weekDayNames\": [\n" +
                "          \"Sunday\",\n" +
                "          \"Monday\",\n" +
                "          \"Tuesday\",\n" +
                "          \"Wednesday\",\n" +
                "          \"Thursday\",\n" +
                "          \"Friday\",\n" +
                "          \"Saturday\"\n" +
                "        ],\n" +
                "        \"weekDayNameAbbreviations\": [\n" +
                "          \"Sun.\",\n" +
                "          \"Mon.\",\n" +
                "          \"Tue.\",\n" +
                "          \"Wed.\",\n" +
                "          \"Thu.\",\n" +
                "          \"Fri.\",\n" +
                "          \"Sat.\"\n" +
                "        ]\n" +
                "      },\n" +
                "      \"decimalNumberSymbols\": {\n" +
                "        \"negativeSign\": \"-\",\n" +
                "        \"positiveSign\": \"+\",\n" +
                "        \"zeroDigit\": \"0\",\n" +
                "        \"currencySymbol\": \"$\",\n" +
                "        \"decimalSeparator\": \".\",\n" +
                "        \"exponentSymbol\": \"e\",\n" +
                "        \"groupSeparator\": \",\",\n" +
                "        \"infinitySymbol\": \"∞\",\n" +
                "        \"monetaryDecimalSeparator\": \".\",\n" +
                "        \"nanSymbol\": \"NaN\",\n" +
                "        \"percentSymbol\": \"%\",\n" +
                "        \"permillSymbol\": \"‰\"\n" +
                "      },\n" +
                "      \"formatter\": \"formatter-selector-111\",\n" +
                "      \"locale\": \"en-AU\",\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"*output*\"\n" +
                "      },\n" +
                "      \"parser\": \"parser-selector-111\",\n" +
                "      \"style\": \"color: black\",\n" +
                "      \"validator\": \"absolute-url\"\n" +
                "    },\n" +
                "    \"B2\": {\n" +
                "      \"formula\": \"=22\"\n" +
                "    }\n" +
                "  }\n" +
                "}",
            this.createObject()
                .setRange(SpreadsheetSelection.ALL_CELLS)
        );
    }

    @Override
    public SpreadsheetCellRange createJsonNodeMarshallable() {
        return this.createJsonNodeMarshallingValue();
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellRange, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellRange::unmarshall;
    }

    @Override
    public SpreadsheetCellRange createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<SpreadsheetCellRange> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    private void valueAndCheck(final SpreadsheetCellRange spreadsheetCellRange) {
        this.valueAndCheck(
            spreadsheetCellRange,
            Maps.of(
                A1_CELL.reference(),
                A1_CELL,
                B2,
                B2_CELL
            )
        );
    }

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Test
    public void testCsvStringListWhenCell() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable(),
            "\"A1,,AUD,test-currency-exchange-rater-111,\"\"\"\"\"\"\"\"\"\"\"\"am,pm\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\"\"\"\"\"\"\"\"\"\"\"\",\"\"\"\"-,+,0,$,.,e,\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\",∞,.,NaN,%,‰\"\"\"\",formatter-selector-111,en-AU,\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*output*\"\"\"\"\"\"\"\"\n}\"\"\"\",parser-selector-111,color: black,absolute-url,\"\"\"\"\"\"\"\"\"\"\"\"***value***\"\"\"\"\"\"\"\"\"\"\"\",Text\"\n" +
                "\",\"\"B2,=22,,,,,,,,,,,,\"\"\"\n"
        );
    }

    @Test
    public void testCsvStringListWhenCurrency() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY),
            "\"AUD\"\n"
        );
    }

    @Test
    public void testCsvStringListWhenCurrencyExchangeRater() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER),
                "test-currency-exchange-rater-111"
        );
    }

    @Test
    public void testCsvStringListWhenDateTimeSymbols() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DATE_TIME_SYMBOLS),
            "\"\"\"\"\"\"\"am,pm\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\"\"\"\"\"\"\"\n"
        );
    }

    @Test
    public void testCsvStringListWhenDecimalNumberSymbols() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS),
            "\"-,+,0,$,.,e,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\n"
        );
    }

    @Test
    public void testCsvStringListWhenFormatter() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMATTER),
            "formatter-selector-111"
        );
    }

    @Test
    public void testCsvStringListWhenFormula() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA),
            "\"\"\n" +
                "\",=22\"\n"
        );
    }

    @Test
    public void testCsvStringListWhenLocale() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE),
            "en-AU"
        );
    }

    @Test
    public void testCsvStringListWhenOutput() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.OUTPUT),
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\""
        );
    }

    @Test
    public void testCsvStringListWhenParser() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.PARSER),
            "parser-selector-111"
        );
    }

    @Test
    public void testCsvStringListWhenStyle() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE),
            "color: black"
        );
    }

    @Test
    public void testCsvStringListWhenValidator() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALIDATOR),
            "absolute-url"
        );
    }

    @Test
    public void testCsvStringListWhenValue() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE),
            "\"\"\"\"\"\"\"***value***\"\"\"\"\"\"\"\n"
        );
    }

    @Test
    public void testCsvStringListWhenValueType() {
        this.csvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE),
            "text/Text"
        );
    }

    @Test
    public void testPipeStringListWhenValueType() {
        this.pipeStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE),
            "text/Text"
        );
    }

    @Test
    public void testSemiColonStringListWhenValueType() {
        this.semiColonStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE),
            "text/Text"
        );
    }

    @Test
    public void testTsvStringListWhenValueType() {
        this.tsvStringListAndCheck(
            this.createJsonNodeMarshallable()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE),
            "text/Text"
        );
    }

    @Override
    public SpreadsheetCellRange createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return this.createJsonNodeMarshallingValue();
    }

    @Override
    public void testCsvStringListAndTsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void testPipeStringListAndTsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void testSemiColonStringListAndTsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void testTsvStringListAndCsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }


    // toString.........................................................................................................

    @Test
    public void testToStringWhenCell() {
        this.toStringAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CELL),
            "A1:B2 CELL [A1 valueType=text/Text value=\"***value***\" currency=\"AUD\" currencyExchangeRater=\"test-currency-exchange-rater-111\" dateTimeSymbols=\"ampms=\"am\", \"pm\" monthNames=\"January\", \"February\", \"March\", \"April\", \"May\", \"June\", \"July\", \"August\", \"September\", \"October\", \"November\", \"December\" monthNameAbbreviations=\"Jan.\", \"Feb.\", \"Mar.\", \"Apr.\", \"May\", \"Jun.\", \"Jul.\", \"Aug.\", \"Sep.\", \"Oct.\", \"Nov.\", \"Dec.\" weekDayNames=\"Sunday\", \"Monday\", \"Tuesday\", \"Wednesday\", \"Thursday\", \"Friday\", \"Saturday\" weekDayNameAbbreviations=\"Sun.\", \"Mon.\", \"Tue.\", \"Wed.\", \"Thu.\", \"Fri.\", \"Sat.\"\" decimalNumberSymbols=\"negativeSign='-' positiveSign='+' zeroDigit='0' currencySymbol=\"$\" decimalSeparator='.' exponentSymbol=\"e\" groupSeparator=',' infinitySymbol=\"∞\" monetaryDecimalSeparator='.' nanSymbol=\"NaN\" percentSymbol='%' permillSymbol='‰'\" formatter=\"formatter-selector-111\" output=\"*output*\" locale=\"en_AU\" parser=\"parser-selector-111\" style={color=black} validator=\"absolute-url\", B2 \"=22\"]"
        );
    }

    @Test
    public void testToStringWhenCurrency() {
        this.toStringAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY),
            "A1:B2 CURRENCY {A1=Optional[AUD], B2=Optional.empty}"
        );
    }

    @Test
    public void testToStringWhenLocale() {
        this.toStringAndCheck(
            this.createObject()
                .setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE),
            "A1:B2 LOCALE {A1=Optional[en_AU], B2=Optional.empty}"
        );
    }

    // Class............................................................................................................

    @Override
    public Class<SpreadsheetCellRange> type() {
        return SpreadsheetCellRange.class;
    }

    // HashCodeEqualsDefinedTesting2...................................................................................

    @Override
    public SpreadsheetCellRange createObject() {
        return new SpreadsheetCellRange(
            RANGE,
            SpreadsheetCellValueKind.CELL,
            CELLS,
            null
        );
    }
}