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
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Currency;
import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToCurrencyMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToCurrencyMap, Optional<Currency>> {

    @Override
    public SpreadsheetCellReferenceToCurrencyMap createMap(final Map<SpreadsheetCellReference, Optional<Currency>> map) {
        return SpreadsheetCellReferenceToCurrencyMap.with(map);
    }

    @Override
    Optional<Currency> value1() {
        return OPTIONAL_CURRENCY;
    }

    @Override
    Optional<Currency> value2() {
        return Optional.empty();
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.CURRENCY
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
                "{\n" +
                    "  \"A1\": \"AUD\",\n" +
                    "  \"A2\": null\n" +
                    "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": \"AUD\",\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToCurrencyMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToCurrencyMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%22AUD%22,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToCurrencyMap> type() {
        return SpreadsheetCellReferenceToCurrencyMap.class;
    }
}
