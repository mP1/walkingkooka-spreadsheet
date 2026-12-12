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
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Currency;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link Currency>} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToCurrencyMap extends SpreadsheetCellReferenceToMap<Optional<Currency>> {

    public final static SpreadsheetCellReferenceToCurrencyMap EMPTY = new SpreadsheetCellReferenceToCurrencyMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToCurrencyMap(final Map<SpreadsheetCellReference, Optional<Currency>> cellReferenceToCurrency) {
        super(cellReferenceToCurrency);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToCurrencyMap setMap(final Map<SpreadsheetCellReference, Optional<Currency>> map) {
        final SpreadsheetCellReferenceToCurrencyMap spreadsheetCellReferenceToCurrencyMap;

        if (map instanceof SpreadsheetCellReferenceToCurrencyMap) {
            spreadsheetCellReferenceToCurrencyMap = (SpreadsheetCellReferenceToCurrencyMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<Currency>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToCurrencyMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToCurrencyMap(copy);
        }
        return spreadsheetCellReferenceToCurrencyMap;
    }

    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<Currency> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToCurrencyMap unmarshall(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToCurrencyMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        Currency.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToCurrencyMap.class),
            SpreadsheetCellReferenceToCurrencyMap::unmarshall,
            SpreadsheetCellReferenceToCurrencyMap::marshall,
            SpreadsheetCellReferenceToCurrencyMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.CURRENCY;
    }
}
