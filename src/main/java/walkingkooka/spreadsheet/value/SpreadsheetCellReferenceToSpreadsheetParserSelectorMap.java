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
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link SpreadsheetParserSelector >} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToSpreadsheetParserSelectorMap extends SpreadsheetCellReferenceToMap<Optional<SpreadsheetParserSelector>> {

    public final static SpreadsheetCellReferenceToSpreadsheetParserSelectorMap EMPTY = new SpreadsheetCellReferenceToSpreadsheetParserSelectorMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToSpreadsheetParserSelectorMap(final Map<SpreadsheetCellReference, Optional<SpreadsheetParserSelector>> cellReferenceToSpreadsheetParserSelector) {
        super(cellReferenceToSpreadsheetParserSelector);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToSpreadsheetParserSelectorMap setMap(final Map<SpreadsheetCellReference, Optional<SpreadsheetParserSelector>> map) {
        final SpreadsheetCellReferenceToSpreadsheetParserSelectorMap spreadsheetCellReferenceToSpreadsheetParserSelectorMap;

        if (map instanceof SpreadsheetCellReferenceToSpreadsheetParserSelectorMap) {
            spreadsheetCellReferenceToSpreadsheetParserSelectorMap = (SpreadsheetCellReferenceToSpreadsheetParserSelectorMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<SpreadsheetParserSelector>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToSpreadsheetParserSelectorMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToSpreadsheetParserSelectorMap(copy);
        }
        return spreadsheetCellReferenceToSpreadsheetParserSelectorMap;
    }
    
    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<SpreadsheetParserSelector> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToSpreadsheetParserSelectorMap unmarshall(final JsonNode jsonNode,
                                                                             final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToSpreadsheetParserSelectorMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        SpreadsheetParserSelector.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.class),
            SpreadsheetCellReferenceToSpreadsheetParserSelectorMap::unmarshall,
            SpreadsheetCellReferenceToSpreadsheetParserSelectorMap::marshall,
            SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.PARSER;
    }
}
