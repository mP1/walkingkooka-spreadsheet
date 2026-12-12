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
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;

public final class SpreadsheetCellReferenceToSpreadsheetCellMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToSpreadsheetCellMap, SpreadsheetCell> {

    @Override
    public SpreadsheetCellReferenceToSpreadsheetCellMap createMap(final Map<SpreadsheetCellReference, SpreadsheetCell> map) {
        return SpreadsheetCellReferenceToSpreadsheetCellMap.with(map);
    }

    @Override
    public SpreadsheetCell value1() {
        return KEY1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1")
        );
    }

    @Override
    public SpreadsheetCell value2() {
        return KEY2.setFormula(
            SpreadsheetFormula.EMPTY.setText("=2")
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": \"=1\"\n" +
                "  },\n" +
                "  \"A2\": {\n" +
                "    \"formula\": \"=2\"\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": \"=1\"\n" +
                "  },\n" +
                "  \"A2\": {\n" +
                "    \"formula\": \"=2\"\n" +
                "  }\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToSpreadsheetCellMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToSpreadsheetCellMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22formula%22:%20%22=1%22%0A%20%20%7D,%0A%20%20%22A2%22:%20%7B%0A%20%20%20%20%22formula%22:%20%22=2%22%0A%20%20%7D%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToSpreadsheetCellMap> type() {
        return SpreadsheetCellReferenceToSpreadsheetCellMap.class;
    }
}
