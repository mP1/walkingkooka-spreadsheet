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
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Objects;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link SpreadsheetCell} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToSpreadsheetCellMap extends SpreadsheetCellReferenceToMap<SpreadsheetCell> {

    public final static SpreadsheetCellReferenceToSpreadsheetCellMap EMPTY = new SpreadsheetCellReferenceToSpreadsheetCellMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToSpreadsheetCellMap(final Map<SpreadsheetCellReference, SpreadsheetCell> cellReferenceToCell) {
        super(cellReferenceToCell);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToSpreadsheetCellMap setMap(final Map<SpreadsheetCellReference, SpreadsheetCell> map) {
        final SpreadsheetCellReferenceToSpreadsheetCellMap spreadsheetCellReferenceToSpreadsheetCellMap;

        if (map instanceof SpreadsheetCellReferenceToSpreadsheetCellMap) {
            spreadsheetCellReferenceToSpreadsheetCellMap = (SpreadsheetCellReferenceToSpreadsheetCellMap) map;
        } else {
            final Map<SpreadsheetCellReference, SpreadsheetCell> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToSpreadsheetCellMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToSpreadsheetCellMap(copy);
        }
        return spreadsheetCellReferenceToSpreadsheetCellMap;
    }
    
    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final SpreadsheetCell value,
                           final JsonNodeMarshallContext context) {
        return context.marshall(value);
    }

    static SpreadsheetCellReferenceToSpreadsheetCellMap unmarshall(final JsonNode jsonNode,
                                                                   final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        final Map<SpreadsheetCellReference, SpreadsheetCell> referenceToCell = SpreadsheetSelectionMaps.cell();

        SpreadsheetCellSet.unmarshallCollection(
            jsonNode,
            context,
            (SpreadsheetCell spreadsheetCell) -> referenceToCell.put(
                spreadsheetCell.reference(),
                spreadsheetCell
            )
        );

        return referenceToCell.isEmpty() ?
            EMPTY :
            new SpreadsheetCellReferenceToSpreadsheetCellMap(referenceToCell);
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToSpreadsheetCellMap.class),
            SpreadsheetCellReferenceToSpreadsheetCellMap::unmarshall,
            SpreadsheetCellReferenceToSpreadsheetCellMap::marshall,
            SpreadsheetCellReferenceToSpreadsheetCellMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.CELL;
    }
}
