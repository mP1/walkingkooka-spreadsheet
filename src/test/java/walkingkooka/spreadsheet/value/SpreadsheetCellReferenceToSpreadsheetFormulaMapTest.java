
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
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.map.Maps;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;

public final class SpreadsheetCellReferenceToSpreadsheetFormulaMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToSpreadsheetFormulaMap, SpreadsheetFormula> {

    private final static SpreadsheetFormula FORMULA = SpreadsheetFormula.EMPTY.setText("=1+2");

    private final static SpreadsheetFormula DIFFERENT_FORMULA = SpreadsheetFormula.EMPTY;

    @Override
    public SpreadsheetCellReferenceToSpreadsheetFormulaMap createMap(final Map<SpreadsheetCellReference, SpreadsheetFormula> map) {
        return new SpreadsheetCellReferenceToSpreadsheetFormulaMap(map);
    }

    @Override
    SpreadsheetFormula value1() {
        return FORMULA;
    }

    @Override
    SpreadsheetFormula value2() {
        return DIFFERENT_FORMULA;
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                FORMULA,
                E4,
                DIFFERENT_FORMULA
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "=1+2\n" +
                "\",,\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                FORMULA,
                E4,
                DIFFERENT_FORMULA
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "=1+2\n" +
                "\"||\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                FORMULA,
                E4,
                DIFFERENT_FORMULA
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "=1+2\n" +
                "\";;\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                FORMULA,
                E4,
                DIFFERENT_FORMULA
            ),
            DelimiterSeparatedValuesKind.TAB,
            "=1+2\n" +
                "\"\t\t\"\n"
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.FORMULA
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
                "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"A2\": \"\"\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"A2\": \"\"\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToSpreadsheetFormulaMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToSpreadsheetFormulaMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%22=1+2%22,%0A%20%20%22A2%22:%20%22%22%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToSpreadsheetFormulaMap> type() {
        return SpreadsheetCellReferenceToSpreadsheetFormulaMap.class;
    }
}
