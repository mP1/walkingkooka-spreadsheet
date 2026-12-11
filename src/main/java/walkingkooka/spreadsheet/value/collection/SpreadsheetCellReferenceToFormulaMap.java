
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

package walkingkooka.spreadsheet.value.collection;

import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link String} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToFormulaMap extends SpreadsheetCellReferenceToMap<SpreadsheetFormula> {

    public static SpreadsheetCellReferenceToFormulaMap with(final Map<SpreadsheetCellReference, SpreadsheetFormula> cellReferenceToFormula) {
        SpreadsheetCellReferenceToFormulaMap spreadsheetCellReferenceToFormulaMap;

        if (cellReferenceToFormula instanceof SpreadsheetCellReferenceToFormulaMap) {
            spreadsheetCellReferenceToFormulaMap = (SpreadsheetCellReferenceToFormulaMap) cellReferenceToFormula;
        } else {
            final Map<SpreadsheetCellReference, SpreadsheetFormula> copy = SpreadsheetSelectionMaps.cell();
            for (final Entry<SpreadsheetCellReference, SpreadsheetFormula> referenceAndFormula : cellReferenceToFormula.entrySet()) {
                copy.put(
                    referenceAndFormula.getKey()
                        .toRelative(),
                    Objects.requireNonNull(
                        referenceAndFormula.getValue(),
                        "null included"
                    ).clearNotText()
                );
            }

            spreadsheetCellReferenceToFormulaMap = new SpreadsheetCellReferenceToFormulaMap(copy);
        }

        return spreadsheetCellReferenceToFormulaMap;
    }

    private SpreadsheetCellReferenceToFormulaMap(final Map<SpreadsheetCellReference, SpreadsheetFormula> cellReferenceToFormula) {
        super(cellReferenceToFormula);
    }

    @Override
    JsonNode marshallValue(final SpreadsheetFormula value,
                           final JsonNodeMarshallContext context) {
        return context.marshall(value);
    }

    // Json.............................................................................................................

    static SpreadsheetCellReferenceToFormulaMap unmarshall(final JsonNode jsonNode,
                                                           final JsonNodeUnmarshallContext context) {
        return with(
            unmarshallMap(
                jsonNode,
                (JsonNode value) -> context.unmarshall(
                    value,
                    SpreadsheetFormula.class
                ),
                context
            )
        );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToFormulaMap.class),
            SpreadsheetCellReferenceToFormulaMap::unmarshall,
            SpreadsheetCellReferenceToFormulaMap::marshall,
            SpreadsheetCellReferenceToFormulaMap.class
        );
    }
}
