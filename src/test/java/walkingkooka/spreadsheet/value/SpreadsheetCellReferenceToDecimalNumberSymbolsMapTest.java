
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
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToDecimalNumberSymbolsMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToDecimalNumberSymbolsMap, Optional<DecimalNumberSymbols>> {

    @Override
    public SpreadsheetCellReferenceToDecimalNumberSymbolsMap createMap(final Map<SpreadsheetCellReference, Optional<DecimalNumberSymbols>> map) {
        return new SpreadsheetCellReferenceToDecimalNumberSymbolsMap(map);
    }

    @Override
    Optional<DecimalNumberSymbols> value1() {
        return OPTIONAL_DECIMAL_NUMBER_SYMBOLS;
    }

    @Override
    Optional<DecimalNumberSymbols> value2() {
        return Optional.empty();
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DECIMAL_NUMBER_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"-,+,0,$,.,e,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\n" +
                "\",,\"\"-,+,0,$,.,E,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DECIMAL_NUMBER_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "\"-|+|0|$|.|e|,|∞|.|NaN|%|‰\"\n" +
                "\"||\"\"-|+|0|$|.|E|,|∞|.|NaN|%|‰\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DECIMAL_NUMBER_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"-;+;0;$;.;e;,;∞;.;NaN;%;‰\"\n" +
                "\";;\"\"-;+;0;$;.;E;,;∞;.;NaN;%;‰\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DECIMAL_NUMBER_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DECIMAL_NUMBER_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.TAB,
            "\"-\t+\t0\t$\t.\te\t,\t∞\t.\tNaN\t%\t‰\"\n" +
                "\"\t\t\"\"-\t+\t0\t$\t.\tE\t,\t∞\t.\tNaN\t%\t‰\"\"\"\n"
        );
    }
    
    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  },\n" +
                "  \"A2\": null\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": {\n" +
                "    \"negativeSign\": \"-\",\n" +
                "    \"positiveSign\": \"+\",\n" +
                "    \"zeroDigit\": \"0\",\n" +
                "    \"currencySymbol\": \"$\",\n" +
                "    \"decimalSeparator\": \".\",\n" +
                "    \"exponentSymbol\": \"e\",\n" +
                "    \"groupSeparator\": \",\",\n" +
                "    \"infinitySymbol\": \"∞\",\n" +
                "    \"monetaryDecimalSeparator\": \".\",\n" +
                "    \"nanSymbol\": \"NaN\",\n" +
                "    \"percentSymbol\": \"%\",\n" +
                "    \"permillSymbol\": \"‰\"\n" +
                "  },\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }
    
    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToDecimalNumberSymbolsMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToDecimalNumberSymbolsMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22negativeSign%22:%20%22-%22,%0A%20%20%20%20%22positiveSign%22:%20%22+%22,%0A%20%20%20%20%22zeroDigit%22:%20%220%22,%0A%20%20%20%20%22currencySymbol%22:%20%22$%22,%0A%20%20%20%20%22decimalSeparator%22:%20%22.%22,%0A%20%20%20%20%22exponentSymbol%22:%20%22e%22,%0A%20%20%20%20%22groupSeparator%22:%20%22,%22,%0A%20%20%20%20%22infinitySymbol%22:%20%22%E2%88%9E%22,%0A%20%20%20%20%22monetaryDecimalSeparator%22:%20%22.%22,%0A%20%20%20%20%22nanSymbol%22:%20%22NaN%22,%0A%20%20%20%20%22percentSymbol%22:%20%22%25%22,%0A%20%20%20%20%22permillSymbol%22:%20%22%E2%80%B0%22%0A%20%20%7D,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToDecimalNumberSymbolsMap> type() {
        return SpreadsheetCellReferenceToDecimalNumberSymbolsMap.class;
    }
}
