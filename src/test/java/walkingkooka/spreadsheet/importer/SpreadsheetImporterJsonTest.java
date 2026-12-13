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
import walkingkooka.ToStringTesting;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.reflect.PackagePrivateClassTesting;
import walkingkooka.spreadsheet.export.SpreadsheetExporterContexts;
import walkingkooka.spreadsheet.export.SpreadsheetExporters;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.HasSpreadsheetCellTesting;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetCellRange;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;

import java.util.Optional;

public final class SpreadsheetImporterJsonTest implements SpreadsheetImporterTesting2<SpreadsheetImporterJson>,
    HasSpreadsheetMetadataTesting,
    ToStringTesting,
    PackagePrivateClassTesting<SpreadsheetImporterJson> {

    private final static Optional<Object> OPTIONAL_VALUE = Optional.of(
        EXPRESSION_NUMBER_KIND.create(123)
    );

    private final static SpreadsheetCellReference A1 = SpreadsheetSelection.A1;

    private final static SpreadsheetFormula FORMULA_A1 = SpreadsheetFormula.EMPTY.setText("=1")
        .setValueType(OPTIONAL_VALUE_TYPE)
        .setValue(OPTIONAL_VALUE); // setValue AFTER setValueType otherwise value gets cleared

    private final static SpreadsheetCell SPREADSHEET_CELL = HasSpreadsheetCellTesting.SPREADSHEET_CELL.setFormula(FORMULA_A1)
        .setOutput(OPTIONAL_OUTPUT);

    private final static SpreadsheetCellReference A2 = SpreadsheetSelection.parseCell("A2");

    private final static SpreadsheetFormula FORMULA_A2 = SpreadsheetFormula.EMPTY.setText("=2");

    private final static SpreadsheetCell CELL_A2 = A2.setFormula(FORMULA_A2);

    @Test
    public void testDoImportWithCells() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellRange.EMPTY.setCells(
                Sets.of(
                    SPREADSHEET_CELL,
                    CELL_A2
                )
            )
        );
    }

    @Test
    public void testDoImportWithCurrency() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_CURRENCY,
                        A2,
                        SpreadsheetCell.NO_CURRENCY
                    )
                )
        );
    }

    @Test
    public void testDoImportWithCurrencyExchangeRaterSelector() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR,
                        A2,
                        SpreadsheetCell.NO_CURRENCY_EXCHANGE_RATER
                    )
                )
        );
    }

    @Test
    public void testDoImportWithDateTimeSymbols() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DATE_TIME_SYMBOLS)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_DATE_TIME_SYMBOLS,
                        A2,
                        SpreadsheetCell.NO_DATETIME_SYMBOLS
                    )
                )
        );
    }

    @Test
    public void testDoImportWithDecimalNumberSymbols() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                        A2,
                        SpreadsheetCell.NO_DECIMAL_NUMBER_SYMBOLS
                    )
                )
        );
    }

    @Test
    public void testDoImportWithFormatter() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMATTER)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_FORMATTER_SELECTOR,
                        A2,
                        SpreadsheetCell.NO_FORMATTER
                    )
                )
        );
    }

    @Test
    public void testDoImportWithFormula() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.FORMULA,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.FORMULA)
                .setValue(
                    Maps.of(
                        A1,
                        FORMULA_A1.setValueType(SpreadsheetFormula.NO_VALUE_TYPE),
                        A2,
                        FORMULA_A2
                    )
                )
        );
    }

    @Test
    public void testDoImportWithLocale() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.LOCALE)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_LOCALE,
                        A2,
                        SpreadsheetCell.NO_LOCALE
                    )
                )
        );
    }

    @Test
    public void testDoImportWithParser() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.PARSER)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_PARSER_SELECTOR,
                        A2,
                        SpreadsheetCell.NO_PARSER
                    )
                )
        );
    }

    @Test
    public void testDoImportWithStyle() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.STYLE)
                .setValue(
                    Maps.of(
                        A1,
                        TEXT_STYLE,
                        A2,
                        SpreadsheetCell.NO_STYLE
                    )
                )
        );
    }

    @Test
    public void testDoImportWithValidator() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALIDATOR)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_VALIDATOR_SELECTOR,
                        A2,
                        SpreadsheetCell.NO_VALIDATOR
                    )
                )
        );
    }

    @Test
    public void testDoImportWithValue() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_VALUE,
                        A2,
                        SpreadsheetFormula.NO_VALUE
                    )
                )
        );
    }

    @Test
    public void testDoImportWithValueType() {
        this.doImportAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(SpreadsheetCellValueKind.VALUE_TYPE)
                .setValue(
                    Maps.of(
                        A1,
                        OPTIONAL_VALUE_TYPE,
                        A2,
                        SpreadsheetCell.NO_VALUE_TYPE
                    )
                )
        );
    }

    private void doImportAndCheck(final SpreadsheetCellValueKind valueKind,
                                  final SpreadsheetCellRange expected) {
        this.doImportAndCheck(
            SpreadsheetCellRange.EMPTY
                .setCells(
                    Sets.of(
                        SPREADSHEET_CELL,
                        CELL_A2
                    )
                ),
            valueKind,
            expected
        );
    }

    private void doImportAndCheck(final SpreadsheetCellRange cells,
                                  final SpreadsheetCellValueKind valueKind,
                                  final SpreadsheetCellRange expected) {
        this.doImportAndCheck(
            SpreadsheetExporters.json()
                .export(
                    cells,
                    valueKind,
                    SpreadsheetExporterContexts.basic(
                        SpreadsheetMetadata.EMPTY,
                        JSON_NODE_MARSHALL_CONTEXT
                    )
                ),
            expected
        );
    }

    @Override
    public SpreadsheetImporterJson createSpreadsheetImporter() {
        return SpreadsheetImporterJson.INSTANCE;
    }

    @Override
    public SpreadsheetImporterContext createContext() {
        return SpreadsheetImporterContexts.basic(
            JSON_NODE_UNMARSHALL_CONTEXT
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetImporterJson.INSTANCE,
            SpreadsheetImporterJson.class.getSimpleName()
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetImporterJson> type() {
        return SpreadsheetImporterJson.class;
    }
}
