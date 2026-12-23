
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
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap, Optional<SpreadsheetFormatterSelector>> {

    @Override
    public SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap createMap(final Map<SpreadsheetCellReference, Optional<SpreadsheetFormatterSelector>> map) {
        return new SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap(map);
    }

    @Override
    Optional<SpreadsheetFormatterSelector> value1() {
        return OPTIONAL_FORMATTER_SELECTOR;
    }

    @Override
    Optional<SpreadsheetFormatterSelector> value2() {
        return Optional.empty();
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_FORMATTER_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_FORMATTER_SELECTOR
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "formatter-selector-111\n" +
                "\",,different-formatter-selector-222\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_FORMATTER_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_FORMATTER_SELECTOR
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "formatter-selector-111\n" +
                "\"||different-formatter-selector-222\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_FORMATTER_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_FORMATTER_SELECTOR
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "formatter-selector-111\n" +
                "\";;different-formatter-selector-222\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_FORMATTER_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_FORMATTER_SELECTOR
            ),
            DelimiterSeparatedValuesKind.TAB,
            "formatter-selector-111\n" +
                "\"\t\tdifferent-formatter-selector-222\"\n"
        );
    }
    
    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.FORMATTER
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
                "{\n" +
                "  \"A1\": \"formatter-selector-111\",\n" +
                "  \"A2\": null\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": \"formatter-selector-111\",\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%22formatter-selector-111%22,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap> type() {
        return SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.class;
    }
}
