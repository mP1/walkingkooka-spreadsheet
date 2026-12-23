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
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;

public final class SpreadsheetCellReferenceToSpreadsheetCellMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToSpreadsheetCellMap, SpreadsheetCell> {

    @Override
    public SpreadsheetCellReferenceToSpreadsheetCellMap createMap(final Map<SpreadsheetCellReference, SpreadsheetCell> map) {
        return new SpreadsheetCellReferenceToSpreadsheetCellMap(map);
    }

    @Override
    public SpreadsheetCell value1() {
        return KEY1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1")
        );
    }

    @Override
    public SpreadsheetCell value2() {
        return KEY2.setFormula(
            SpreadsheetFormula.EMPTY.setText("=2")
        );
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                SPREADSHEET_CELL,
                E4,
                DIFFERENT_SPREADSHEET_CELL
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"A1,,AUD,test-currency-exchange-rater-111,\"\"\"\"\"\"\"\"\"\"\"\"am,pm\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\"\"\"\"\"\"\"\"\"\"\"\",\"\"\"\"-,+,0,$,.,e,\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\",∞,.,NaN,%,‰\"\"\"\",formatter-selector-111,en-AU,\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*output*\"\"\"\"\"\"\"\"\n}\"\"\"\",parser-selector-111,color: black,absolute-url,,Text\"\n" +
                "\",,\"\"B2,,NZD,test-different-currency-exchange-rater-222,\"\"\"\"\"\"\"\"\"\"\"\"AM,PM\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\"Sun,Mon,Tue,Wed,Thu,Fri,Sat\"\"\"\"\"\"\"\"\"\"\"\",\"\"\"\"-,+,0,$,.,E,\"\"\"\"\"\"\"\",\"\"\"\"\"\"\"\",∞,.,NaN,%,‰\"\"\"\",different-formatter-selector-222,en-NZ,\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*different-output*\"\"\"\"\"\"\"\"\n}\"\"\"\",different-parser-selector-222,color: white,email-address,,Number\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                SPREADSHEET_CELL,
                E4,
                DIFFERENT_SPREADSHEET_CELL
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "\"A1||AUD|test-currency-exchange-rater-111|\"\"\"\"\"\"\"\"\"\"\"\"am|pm\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"Jan.|Feb.|Mar.|Apr.|May|Jun.|Jul.|Aug.|Sep.|Oct.|Nov.|Dec.\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"Sun.|Mon.|Tue.|Wed.|Thu.|Fri.|Sat.\"\"\"\"\"\"\"\"\"\"\"\"|\"\"\"\"-|+|0|$|.|e|,|∞|.|NaN|%|‰\"\"\"\"|formatter-selector-111|en-AU|\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*output*\"\"\"\"\"\"\"\"\n}\"\"\"\"|parser-selector-111|color: black|absolute-url||Text\"\n" +
                "\"||\"\"B2||NZD|test-different-currency-exchange-rater-222|\"\"\"\"\"\"\"\"\"\"\"\"AM|PM\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"\"\"\"\"|\"\"\"\"\"\"\"\"Sun|Mon|Tue|Wed|Thu|Fri|Sat\"\"\"\"\"\"\"\"\"\"\"\"|\"\"\"\"-|+|0|$|.|E|,|∞|.|NaN|%|‰\"\"\"\"|different-formatter-selector-222|en-NZ|\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*different-output*\"\"\"\"\"\"\"\"\n}\"\"\"\"|different-parser-selector-222|color: white|email-address||Number\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                SPREADSHEET_CELL,
                E4,
                DIFFERENT_SPREADSHEET_CELL
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"A1;;AUD;test-currency-exchange-rater-111;\"\"\"\"\"\"\"\"\"\"\"\"am;pm\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"Jan.;Feb.;Mar.;Apr.;May;Jun.;Jul.;Aug.;Sep.;Oct.;Nov.;Dec.\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"Sun.;Mon.;Tue.;Wed.;Thu.;Fri.;Sat.\"\"\"\"\"\"\"\"\"\"\"\";\"\"\"\"-;+;0;$;.;e;,;∞;.;NaN;%;‰\"\"\"\";formatter-selector-111;en-AU;\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*output*\"\"\"\"\"\"\"\"\n}\"\"\"\";parser-selector-111;color: black;absolute-url;;Text\"\n" +
                "\";;\"\"B2;;NZD;test-different-currency-exchange-rater-222;\"\"\"\"\"\"\"\"\"\"\"\"AM;PM\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"Jan;Feb;Mar;Apr;May;Jun;Jul;Aug;Sep;Oct;Nov;Dec\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\"\"\"\"\";\"\"\"\"\"\"\"\"Sun;Mon;Tue;Wed;Thu;Fri;Sat\"\"\"\"\"\"\"\"\"\"\"\";\"\"\"\"-;+;0;$;.;E;,;∞;.;NaN;%;‰\"\"\"\";different-formatter-selector-222;en-NZ;\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*different-output*\"\"\"\"\"\"\"\"\n}\"\"\"\";different-parser-selector-222;color: white;email-address;;Number\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                SPREADSHEET_CELL,
                E4,
                DIFFERENT_SPREADSHEET_CELL
            ),
            DelimiterSeparatedValuesKind.TAB,
            "\"A1\t\tAUD\ttest-currency-exchange-rater-111\t\"\"\"\"\"\"\"\"\"\"\"\"am\tpm\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"Jan.\tFeb.\tMar.\tApr.\tMay\tJun.\tJul.\tAug.\tSep.\tOct.\tNov.\tDec.\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"Sun.\tMon.\tTue.\tWed.\tThu.\tFri.\tSat.\"\"\"\"\"\"\"\"\"\"\"\"\t\"\"\"\"-\t+\t0\t$\t.\te\t,\t∞\t.\tNaN\t%\t‰\"\"\"\"\tformatter-selector-111\ten-AU\t\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*output*\"\"\"\"\"\"\"\"\n}\"\"\"\"\tparser-selector-111\tcolor: black\tabsolute-url\t\tText\"\n" +
                "\"\t\t\"\"B2\t\tNZD\ttest-different-currency-exchange-rater-222\t\"\"\"\"\"\"\"\"\"\"\"\"AM\tPM\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"Jan\tFeb\tMar\tApr\tMay\tJun\tJul\tAug\tSep\tOct\tNov\tDec\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\"\"\"\"\t\"\"\"\"\"\"\"\"Sun\tMon\tTue\tWed\tThu\tFri\tSat\"\"\"\"\"\"\"\"\"\"\"\"\t\"\"\"\"-\t+\t0\t$\t.\tE\t,\t∞\t.\tNaN\t%\t‰\"\"\"\"\tdifferent-formatter-selector-222\ten-NZ\t\"\"\"\"{\n  \"\"\"\"\"\"\"\"type\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"text\"\"\"\"\"\"\"\",\n  \"\"\"\"\"\"\"\"value\"\"\"\"\"\"\"\": \"\"\"\"\"\"\"\"*different-output*\"\"\"\"\"\"\"\"\n}\"\"\"\"\tdifferent-parser-selector-222\tcolor: white\temail-address\t\tNumber\"\"\"\n"
        );
    }
    
    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": \"=1\"\n" +
                "  },\n" +
                "  \"A2\": {\n" +
                "    \"formula\": \"=2\"\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": \"=1\"\n" +
                "  },\n" +
                "  \"A2\": {\n" +
                "    \"formula\": \"=2\"\n" +
                "  }\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToSpreadsheetCellMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToSpreadsheetCellMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22formula%22:%20%22=1%22%0A%20%20%7D,%0A%20%20%22A2%22:%20%7B%0A%20%20%20%20%22formula%22:%20%22=2%22%0A%20%20%7D%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToSpreadsheetCellMap> type() {
        return SpreadsheetCellReferenceToSpreadsheetCellMap.class;
    }
}
