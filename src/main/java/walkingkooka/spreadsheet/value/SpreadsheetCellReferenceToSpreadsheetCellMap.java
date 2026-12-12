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

import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Objects;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link SpreadsheetCell} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToSpreadsheetCellMap extends SpreadsheetCellReferenceToMap<SpreadsheetCell> {

    public static SpreadsheetCellReferenceToSpreadsheetCellMap with(final Map<SpreadsheetCellReference, SpreadsheetCell> cellReferenceToCell) {
        return cellReferenceToCell instanceof SpreadsheetCellReferenceToSpreadsheetCellMap ?
            (SpreadsheetCellReferenceToSpreadsheetCellMap) cellReferenceToCell :
            new SpreadsheetCellReferenceToSpreadsheetCellMap(
                copy(cellReferenceToCell)
            );
    }

    private static Map<SpreadsheetCellReference, SpreadsheetCell> copy(final Map<SpreadsheetCellReference, SpreadsheetCell> cellReferenceToCell) {
        Objects.requireNonNull(cellReferenceToCell, "cellReferenceToCell");

        final Map<SpreadsheetCellReference, SpreadsheetCell> copy = SpreadsheetSelectionMaps.cell();
        for (final Entry<SpreadsheetCellReference, SpreadsheetCell> referenceAndCell : cellReferenceToCell.entrySet()) {
            copy.put(
                referenceAndCell.getKey(),
                Objects.requireNonNull(
                    referenceAndCell.getValue(),
                    "null cell included"
                )
            );
        }
        return copy;
    }

    private SpreadsheetCellReferenceToSpreadsheetCellMap(final Map<SpreadsheetCellReference, SpreadsheetCell> cellReferenceToCell) {
        super(cellReferenceToCell);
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

        return new SpreadsheetCellReferenceToSpreadsheetCellMap(referenceToCell);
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
