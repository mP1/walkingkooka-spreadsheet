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
import walkingkooka.validation.provider.ValidatorSelector;

import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link ValidatorSelector} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToValidatorSelectorMap extends SpreadsheetCellReferenceToMap<Optional<ValidatorSelector>> {

    public final static SpreadsheetCellReferenceToValidatorSelectorMap EMPTY = new SpreadsheetCellReferenceToValidatorSelectorMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToValidatorSelectorMap(final Map<SpreadsheetCellReference, Optional<ValidatorSelector>> cellReferenceToValidatorSelector) {
        super(cellReferenceToValidatorSelector);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToValidatorSelectorMap setMap(final Map<SpreadsheetCellReference, Optional<ValidatorSelector>> map) {
        final SpreadsheetCellReferenceToValidatorSelectorMap spreadsheetCellReferenceToValidatorSelectorMap;

        if (map instanceof SpreadsheetCellReferenceToValidatorSelectorMap) {
            spreadsheetCellReferenceToValidatorSelectorMap = (SpreadsheetCellReferenceToValidatorSelectorMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<ValidatorSelector>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToValidatorSelectorMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToValidatorSelectorMap(copy);
        }
        return spreadsheetCellReferenceToValidatorSelectorMap;
    }
    
    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<ValidatorSelector> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToValidatorSelectorMap unmarshall(final JsonNode jsonNode,
                                                                     final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToValidatorSelectorMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        ValidatorSelector.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToValidatorSelectorMap.class),
            SpreadsheetCellReferenceToValidatorSelectorMap::unmarshall,
            SpreadsheetCellReferenceToValidatorSelectorMap::marshall,
            SpreadsheetCellReferenceToValidatorSelectorMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.VALIDATOR;
    }
}
