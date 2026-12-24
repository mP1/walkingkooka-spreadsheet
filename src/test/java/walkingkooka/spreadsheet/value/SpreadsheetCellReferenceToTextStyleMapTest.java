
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
import walkingkooka.tree.text.TextStyle;

import java.util.Map;

public final class SpreadsheetCellReferenceToTextStyleMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToTextStyleMap, TextStyle> {

    @Override
    public SpreadsheetCellReferenceToTextStyleMap createMap(final Map<SpreadsheetCellReference, TextStyle> map) {
        return new SpreadsheetCellReferenceToTextStyleMap(map);
    }

    @Override
    public TextStyle value1() {
        return TEXT_STYLE;
    }

    @Override
    public TextStyle value2() {
        return TextStyle.EMPTY;
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                TEXT_STYLE,
                E4,
                DIFFERENT_TEXT_STYLE
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"color: black\"\n" +
                "\",,color: white\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowCommaAndEmpty() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                TEXT_STYLE,
                C4,
                TextStyle.EMPTY
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"color: black\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                TEXT_STYLE,
                E4,
                DIFFERENT_TEXT_STYLE
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "\"color: black\"\n" +
                "\"||color: white\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                TEXT_STYLE,
                E4,
                DIFFERENT_TEXT_STYLE
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"color: black\"\n" +
                "\";;color: white\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                TEXT_STYLE,
                E4,
                DIFFERENT_TEXT_STYLE
            ),
            DelimiterSeparatedValuesKind.TAB,
            "\"color: black\"\n" +
                "\"\t\tcolor: white\"\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": \"color: black\",\n" +
                "  \"A2\": \"\"\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": \"color: black\",\n" +
                "  \"A2\": \"\"\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToTextStyleMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToTextStyleMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%22color:%20black%22,%0A%20%20%22A2%22:%20%22%22%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToTextStyleMap> type() {
        return SpreadsheetCellReferenceToTextStyleMap.class;
    }
}
