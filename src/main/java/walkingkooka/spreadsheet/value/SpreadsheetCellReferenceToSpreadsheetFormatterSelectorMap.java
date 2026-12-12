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
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link SpreadsheetFormatterSelector >} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap extends SpreadsheetCellReferenceToMap<Optional<SpreadsheetFormatterSelector>> {

    public final static SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap EMPTY = new SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap(final Map<SpreadsheetCellReference, Optional<SpreadsheetFormatterSelector>> cellReferenceToSpreadsheetFormatterSelector) {
        super(cellReferenceToSpreadsheetFormatterSelector);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap setMap(final Map<SpreadsheetCellReference, Optional<SpreadsheetFormatterSelector>> map) {
        final SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap spreadsheetCellReferenceToSpreadsheetFormatterSelectorMap;

        if (map instanceof SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap) {
            spreadsheetCellReferenceToSpreadsheetFormatterSelectorMap = (SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<SpreadsheetFormatterSelector>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToSpreadsheetFormatterSelectorMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap(copy);
        }
        return spreadsheetCellReferenceToSpreadsheetFormatterSelectorMap;
    }

    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<SpreadsheetFormatterSelector> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap unmarshall(final JsonNode jsonNode,
                                                                                final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        SpreadsheetFormatterSelector.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.class),
            SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap::unmarshall,
            SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap::marshall,
            SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.FORMATTER;
    }
}
