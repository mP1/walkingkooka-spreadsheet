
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
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.text.TextNode;

import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToTextNodeMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToTextNodeMap, Optional<TextNode>> {

    @Override
    SpreadsheetCellReferenceToTextNodeMap createMap(final Map<SpreadsheetCellReference, Optional<TextNode>> map) {
        return new SpreadsheetCellReferenceToTextNodeMap(map);
    }

    @Override
    Optional<TextNode> value1() {
        return OPTIONAL_OUTPUT;
    }

    @Override
    Optional<TextNode> value2() {
        return Optional.empty();
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_OUTPUT,
                E4,
                OPTIONAL_DIFFERENT_OUTPUT
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\n" +
                "\",,\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_OUTPUT,
                E4,
                OPTIONAL_DIFFERENT_OUTPUT
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\n" +
                "\"||\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_OUTPUT,
                E4,
                OPTIONAL_DIFFERENT_OUTPUT
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\n" +
                "\";;\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_OUTPUT,
                E4,
                OPTIONAL_DIFFERENT_OUTPUT
            ),
            DelimiterSeparatedValuesKind.TAB,
            "\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\n" +
                "\"\t\t\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"\"\n"
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.OUTPUT
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"*output*\"\n" +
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
                "    \"type\": \"text\",\n" +
                "    \"value\": \"*output*\"\n" +
                "  },\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToTextNodeMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToTextNodeMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22type%22:%20%22text%22,%0A%20%20%20%20%22value%22:%20%22*output*%22%0A%20%20%7D,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToTextNodeMap> type() {
        return SpreadsheetCellReferenceToTextNodeMap.class;
    }
}
