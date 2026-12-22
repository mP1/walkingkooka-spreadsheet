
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
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToObjectMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToObjectMap, Optional<Object>> {

    private final static Optional<Object> OPTIONAL_VALUE = Optional.of(
        NOW.toLocalDate()
    );

    private final static Optional<Object> OPTIONAL_DIFFERENT_VALUE = Optional.empty();
    
    @Override
    public SpreadsheetCellReferenceToObjectMap createMap(final Map<SpreadsheetCellReference, Optional<Object>> map) {
        return new SpreadsheetCellReferenceToObjectMap(map);
    }

    @Override
    Optional<Object> value1() {
        return OPTIONAL_VALUE;
    }

    @Override
    Optional<Object> value2() {
        return OPTIONAL_DIFFERENT_VALUE;
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALUE,
                E4,
                OPTIONAL_DIFFERENT_VALUE
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"local-date\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"1999-12-31\"\"\"\"\n}\"\n" +
                "\",,\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALUE,
                E4,
                OPTIONAL_DIFFERENT_VALUE
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"local-date\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"1999-12-31\"\"\"\"\n}\"\n" +
                "\"||\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALUE,
                E4,
                OPTIONAL_DIFFERENT_VALUE
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"local-date\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"1999-12-31\"\"\"\"\n}\"\n" +
                "\";;\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALUE,
                E4,
                OPTIONAL_DIFFERENT_VALUE
            ),
            DelimiterSeparatedValuesKind.TAB,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"local-date\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"1999-12-31\"\"\"\"\n}\"\n" +
                "\"\t\t\"\n"
        );
    }
    
    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.VALUE
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"local-date\",\n" +
                "    \"value\": \"1999-12-31\"\n" +
                "  },\n" +
                "  \"A2\": null\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"local-date\",\n" +
                "    \"value\": \"1999-12-31\"\n" +
                "  },\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Test
    public void testUnmarshallEmptyObject() {
        this.unmarshallAndCheck(
            JsonNode.object(),
            SpreadsheetCellReferenceToObjectMap.EMPTY
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToObjectMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToObjectMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22type%22:%20%22local-date%22,%0A%20%20%20%20%22value%22:%20%221999-12-31%22%0A%20%20%7D,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToObjectMap> type() {
        return SpreadsheetCellReferenceToObjectMap.class;
    }
}
