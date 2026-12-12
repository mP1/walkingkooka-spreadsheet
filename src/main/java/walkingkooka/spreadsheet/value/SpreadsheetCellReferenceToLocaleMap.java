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

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

/**
 * An immutable {@link Map} with {@link SpreadsheetCellReference} keys and {@link Optional} {@link Locale >} values.
 * Its primary utility is for marshalling/unmarshalling to JSON.
 */
public final class SpreadsheetCellReferenceToLocaleMap extends SpreadsheetCellReferenceToMap<Optional<Locale>> {

    public final static SpreadsheetCellReferenceToLocaleMap EMPTY = new SpreadsheetCellReferenceToLocaleMap(Maps.empty());

    // @VisibleForTesting
    SpreadsheetCellReferenceToLocaleMap(final Map<SpreadsheetCellReference, Optional<Locale>> cellReferenceToLocale) {
        super(cellReferenceToLocale);
    }

    // setMap...........................................................................................................

    @Override
    public SpreadsheetCellReferenceToLocaleMap setMap(final Map<SpreadsheetCellReference, Optional<Locale>> map) {
        final SpreadsheetCellReferenceToLocaleMap spreadsheetCellReferenceToLocaleMap;

        if (map instanceof SpreadsheetCellReferenceToLocaleMap) {
            spreadsheetCellReferenceToLocaleMap = (SpreadsheetCellReferenceToLocaleMap) map;
        } else {
            final Map<SpreadsheetCellReference, Optional<Locale>> copy = copy(
                map,
                Function.identity()
            );

            spreadsheetCellReferenceToLocaleMap = copy.isEmpty() ?
                EMPTY :
                new SpreadsheetCellReferenceToLocaleMap(copy);
        }
        return spreadsheetCellReferenceToLocaleMap;
    }

    // Json.............................................................................................................

    @Override
    JsonNode marshallValue(final Optional<Locale> value,
                           final JsonNodeMarshallContext context) {
        return context.marshallOptional(value);
    }

    static SpreadsheetCellReferenceToLocaleMap unmarshall(final JsonNode jsonNode,
                                                          final JsonNodeUnmarshallContext context) {
        return (SpreadsheetCellReferenceToLocaleMap)
            EMPTY.setMap(
                unmarshallMap(
                    jsonNode,
                    (JsonNode value) -> context.unmarshallOptional(
                        value,
                        Locale.class
                    ),
                    context
                )
            );
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellReferenceToLocaleMap.class),
            SpreadsheetCellReferenceToLocaleMap::unmarshall,
            SpreadsheetCellReferenceToLocaleMap::marshall,
            SpreadsheetCellReferenceToLocaleMap.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.LOCALE;
    }
}
