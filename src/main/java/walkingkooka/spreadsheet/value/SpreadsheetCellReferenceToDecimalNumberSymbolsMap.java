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
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link DecimalNumberSymbols >} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToDecimalNumberSymbolsMap extends SpreadsheetCellReferenceToMap<Optional<DecimalNumberSymbols>> {

    public final static SpreadsheetCellReferenceToDecimalNumberSymbolsMap EMPTY = new SpreadsheetCellReferenceToDecimalNumberSymbolsMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToDecimalNumberSymbolsMap(final Map<SpreadsheetCellReference, Optional<DecimalNumberSymbols>> cellReferenceToDecimalNumberSymbols) {
        super(cellReferenceToDecimalNumberSymbols);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToDecimalNumberSymbolsMap setMap(final Map<SpreadsheetCellReference, Optional<DecimalNumberSymbols>> map) {
        final SpreadsheetCellReferenceToDecimalNumberSymbolsMap spreadsheetCellReferenceToDecimalNumberSymbolsMap;

        if (map instanceof SpreadsheetCellReferenceToDecimalNumberSymbolsMap) {
            spreadsheetCellReferenceToDecimalNumberSymbolsMap = (SpreadsheetCellReferenceToDecimalNumberSymbolsMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<DecimalNumberSymbols>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToDecimalNumberSymbolsMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToDecimalNumberSymbolsMap(copy);
        }
        return spreadsheetCellReferenceToDecimalNumberSymbolsMap;
    }
    
    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<DecimalNumberSymbols> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToDecimalNumberSymbolsMap unmarshall(final JsonNode jsonNode,
                                                                        final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToDecimalNumberSymbolsMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        DecimalNumberSymbols.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToDecimalNumberSymbolsMap.class),
            SpreadsheetCellReferenceToDecimalNumberSymbolsMap::unmarshall,
            SpreadsheetCellReferenceToDecimalNumberSymbolsMap::marshall,
            SpreadsheetCellReferenceToDecimalNumberSymbolsMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS;
    }
}
