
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

import org.junit.jupiter.api.Test;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.map.Maps;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.validation.provider.ValidatorSelector;

import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToValidatorSelectorMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToValidatorSelectorMap, Optional<ValidatorSelector>> {

    @Override
    public SpreadsheetCellReferenceToValidatorSelectorMap createMap(final Map<SpreadsheetCellReference, Optional<ValidatorSelector>> map) {
        return new SpreadsheetCellReferenceToValidatorSelectorMap(map);
    }

    @Override
    Optional<ValidatorSelector> value1() {
        return OPTIONAL_VALIDATOR_SELECTOR;
    }

    @Override
    Optional<ValidatorSelector> value2() {
        return Optional.empty();
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALIDATOR_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_VALIDATOR_SELECTOR
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"absolute-url\"\n" +
                "\",,email-address\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALIDATOR_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_VALIDATOR_SELECTOR
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "\"absolute-url\"\n" +
                "\"||email-address\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALIDATOR_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_VALIDATOR_SELECTOR
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"absolute-url\"\n" +
                "\";;email-address\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_VALIDATOR_SELECTOR,
                E4,
                OPTIONAL_DIFFERENT_VALIDATOR_SELECTOR
            ),
            DelimiterSeparatedValuesKind.TAB,
            "\"absolute-url\"\n" +
                "\"\t\temail-address\"\n"
        );
    }
    
    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.VALIDATOR
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                    "  \"A1\": \"absolute-url\",\n" +
                "  \"A2\": null\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": \"absolute-url\",\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToValidatorSelectorMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToValidatorSelectorMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%22absolute-url%22,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToValidatorSelectorMap> type() {
        return SpreadsheetCellReferenceToValidatorSelectorMap.class;
    }
}
