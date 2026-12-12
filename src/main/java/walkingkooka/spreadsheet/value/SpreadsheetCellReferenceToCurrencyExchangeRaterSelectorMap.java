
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

import walkingkooka.collect.map.Maps;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link CurrencyExchangeRaterSelector >} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap extends SpreadsheetCellReferenceToMap<Optional<CurrencyExchangeRaterSelector>> {

    public final static SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap EMPTY = new SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap(final Map<SpreadsheetCellReference, Optional<CurrencyExchangeRaterSelector>> cellReferenceToCurrencyExchangeRaterSelector) {
        super(cellReferenceToCurrencyExchangeRaterSelector);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap setMap(final Map<SpreadsheetCellReference, Optional<CurrencyExchangeRaterSelector>> map) {
        final SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap spreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap;

        if (map instanceof SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap) {
            spreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap = (SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<CurrencyExchangeRaterSelector>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap(copy);
        }
        return spreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap;
    }

    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<CurrencyExchangeRaterSelector> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap unmarshall(final JsonNode jsonNode,
                                                                                 final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        CurrencyExchangeRaterSelector.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.class),
            SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap::unmarshall,
            SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap::marshall,
            SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER;
    }
}
