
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
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap, Optional<CurrencyExchangeRaterSelector>> {

    @Override
    public SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap createMap(final Map<SpreadsheetCellReference, Optional<CurrencyExchangeRaterSelector>> map) {
        return SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.with(map);
    }

    @Override
    Optional<CurrencyExchangeRaterSelector> value1() {
        return Optional.of(
            CurrencyExchangeRaterSelector.parse("hello-currency-exchange-rater")
        );
    }

    @Override
    Optional<CurrencyExchangeRaterSelector> value2() {
        return Optional.empty();
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": \"hello-currency-exchange-rater\",\n" +
                "  \"A2\": null\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": \"hello-currency-exchange-rater\",\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%22hello-currency-exchange-rater%22,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap> type() {
        return SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.class;
    }
}
