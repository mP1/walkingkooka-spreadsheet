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
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link DateTimeSymbols>} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToDateTimeSymbolsMap extends SpreadsheetCellReferenceToMap<Optional<DateTimeSymbols>> {

    public final static SpreadsheetCellReferenceToDateTimeSymbolsMap EMPTY = new SpreadsheetCellReferenceToDateTimeSymbolsMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToDateTimeSymbolsMap(final Map<SpreadsheetCellReference, Optional<DateTimeSymbols>> cellReferenceToDateTimeSymbols) {
        super(cellReferenceToDateTimeSymbols);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToDateTimeSymbolsMap setMap(final Map<SpreadsheetCellReference, Optional<DateTimeSymbols>> map) {
        final SpreadsheetCellReferenceToDateTimeSymbolsMap spreadsheetCellReferenceToDateTimeSymbolsMap;

        if (map instanceof SpreadsheetCellReferenceToDateTimeSymbolsMap) {
            spreadsheetCellReferenceToDateTimeSymbolsMap = (SpreadsheetCellReferenceToDateTimeSymbolsMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<DateTimeSymbols>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToDateTimeSymbolsMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToDateTimeSymbolsMap(copy);
        }
        return spreadsheetCellReferenceToDateTimeSymbolsMap;
    }

    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<DateTimeSymbols> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToDateTimeSymbolsMap unmarshall(final JsonNode jsonNode,
                                                                   final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToDateTimeSymbolsMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        DateTimeSymbols.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToDateTimeSymbolsMap.class),
            SpreadsheetCellReferenceToDateTimeSymbolsMap::unmarshall,
            SpreadsheetCellReferenceToDateTimeSymbolsMap::marshall,
            SpreadsheetCellReferenceToDateTimeSymbolsMap.class
        );
    }


    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.DATE_TIME_SYMBOLS;
    }
}
