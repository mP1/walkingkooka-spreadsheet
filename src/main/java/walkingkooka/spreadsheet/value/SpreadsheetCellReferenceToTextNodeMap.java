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
import walkingkooka.tree.text.TextNode;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link TextNode} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToTextNodeMap extends SpreadsheetCellReferenceToMap<Optional<TextNode>> {

    public final static SpreadsheetCellReferenceToTextNodeMap EMPTY = new SpreadsheetCellReferenceToTextNodeMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToTextNodeMap(final Map<SpreadsheetCellReference, Optional<TextNode>> cellReferenceToOutput) {
        super(cellReferenceToOutput);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToTextNodeMap setMap(final Map<SpreadsheetCellReference, Optional<TextNode>> map) {
        final SpreadsheetCellReferenceToTextNodeMap spreadsheetCellReferenceToTextNodeMap;

        if (map instanceof SpreadsheetCellReferenceToTextNodeMap) {
            spreadsheetCellReferenceToTextNodeMap = (SpreadsheetCellReferenceToTextNodeMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<TextNode>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToTextNodeMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToTextNodeMap(copy);
        }

        return spreadsheetCellReferenceToTextNodeMap;
    }

    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<TextNode> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptionalWithType(value);
    }

    static SpreadsheetCellReferenceToTextNodeMap unmarshall(final JsonNode jsonNode,
                                                            final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToTextNodeMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    context::unmarshallOptionalWithType,
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToTextNodeMap.class),
            SpreadsheetCellReferenceToTextNodeMap::unmarshall,
            SpreadsheetCellReferenceToTextNodeMap::marshall,
            SpreadsheetCellReferenceToTextNodeMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.OUTPUT;
    }
}
