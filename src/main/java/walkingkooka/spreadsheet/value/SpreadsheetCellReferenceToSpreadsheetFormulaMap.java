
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
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Map;
import java.util.Optional;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link String} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToSpreadsheetFormulaMap extends SpreadsheetCellReferenceToMap<SpreadsheetFormula> {

    public final static SpreadsheetCellReferenceToSpreadsheetFormulaMap EMPTY = new SpreadsheetCellReferenceToSpreadsheetFormulaMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToSpreadsheetFormulaMap(final Map<SpreadsheetCellReference, SpreadsheetFormula> cellReferenceToFormula) {
        super(cellReferenceToFormula);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToSpreadsheetFormulaMap setMap(final Map<SpreadsheetCellReference, SpreadsheetFormula> map) {
        final SpreadsheetCellReferenceToSpreadsheetFormulaMap spreadsheetCellReferenceToSpreadsheetFormulaMap;

        if (map instanceof SpreadsheetCellReferenceToSpreadsheetFormulaMap) {
            spreadsheetCellReferenceToSpreadsheetFormulaMap = (SpreadsheetCellReferenceToSpreadsheetFormulaMap) map;
        } else {
            final Map<SpreadsheetCellReference, SpreadsheetFormula> copy = copy(
                map,
                SpreadsheetFormula::clearNotText
            );

            spreadsheetCellReferenceToSpreadsheetFormulaMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToSpreadsheetFormulaMap(copy);
        }
        return spreadsheetCellReferenceToSpreadsheetFormulaMap;
    }
    
    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final SpreadsheetFormula value,
                           final JsonNodeMarshallContext context) {
        return context.marshall(value);
    }

    static SpreadsheetCellReferenceToSpreadsheetFormulaMap unmarshall(final JsonNode jsonNode,
                                                                      final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToSpreadsheetFormulaMap)
            EMPTY.setMap(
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
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToSpreadsheetFormulaMap.class),
            SpreadsheetCellReferenceToSpreadsheetFormulaMap::unmarshall,
            SpreadsheetCellReferenceToSpreadsheetFormulaMap::marshall,
            SpreadsheetCellReferenceToSpreadsheetFormulaMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.FORMULA;
    }
}
