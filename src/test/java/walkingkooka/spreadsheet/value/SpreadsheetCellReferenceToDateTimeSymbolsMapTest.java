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
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;

import java.util.Map;
import java.util.Optional;

public final class SpreadsheetCellReferenceToDateTimeSymbolsMapTest extends SpreadsheetCellReferenceToMapTestCase<SpreadsheetCellReferenceToDateTimeSymbolsMap, Optional<DateTimeSymbols>> {

    @Override
    public SpreadsheetCellReferenceToDateTimeSymbolsMap createMap(final Map<SpreadsheetCellReference, Optional<DateTimeSymbols>> map) {
        return new SpreadsheetCellReferenceToDateTimeSymbolsMap(map);
    }

    @Override
    Optional<DateTimeSymbols> value1() {
        return OPTIONAL_DATE_TIME_SYMBOLS;
    }

    @Override
    Optional<DateTimeSymbols> value2() {
        return Optional.empty();
    }

    // toDelimiterStringList............................................................................................

    @Test
    public void testToDelimiterStringListFirstRowComma() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DATE_TIME_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DATE_TIME_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.COMMA,
            "\"\"\"\"\"\"\"am,pm\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\"\"\"\"\"\"\"\n" +
                "\",,\"\"\"\"\"\"AM,PM\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun,Mon,Tue,Wed,Thu,Fri,Sat\"\"\"\"\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowPipe() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DATE_TIME_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DATE_TIME_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.PIPE,
            "\"\"\"\"\"\"\"am|pm\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan.|Feb.|Mar.|Apr.|May|Jun.|Jul.|Aug.|Sep.|Oct.|Nov.|Dec.\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun.|Mon.|Tue.|Wed.|Thu.|Fri.|Sat.\"\"\"\"\"\"\"\n" +
                "\"||\"\"\"\"\"\"AM|PM\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun|Mon|Tue|Wed|Thu|Fri|Sat\"\"\"\"\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowSemiColon() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DATE_TIME_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DATE_TIME_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.SEMI_COLON,
            "\"\"\"\"\"\"\"am;pm\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan.;Feb.;Mar.;Apr.;May;Jun.;Jul.;Aug.;Sep.;Oct.;Nov.;Dec.\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun.;Mon.;Tue.;Wed.;Thu.;Fri.;Sat.\"\"\"\"\"\"\"\n" +
                "\";;\"\"\"\"\"\"AM;PM\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan;Feb;Mar;Apr;May;Jun;Jul;Aug;Sep;Oct;Nov;Dec\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun;Mon;Tue;Wed;Thu;Fri;Sat\"\"\"\"\"\"\"\n"
        );
    }

    @Test
    public void testToDelimiterStringListFirstRowTab() {
        this.toDelimiterStringListAndCheck(
            Maps.of(
                C3,
                OPTIONAL_DATE_TIME_SYMBOLS,
                E4,
                OPTIONAL_DIFFERENT_DATE_TIME_SYMBOLS
            ),
            DelimiterSeparatedValuesKind.TAB,
            "\"\"\"\"\"\"\"am\tpm\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan.\tFeb.\tMar.\tApr.\tMay\tJun.\tJul.\tAug.\tSep.\tOct.\tNov.\tDec.\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun.\tMon.\tTue.\tWed.\tThu.\tFri.\tSat.\"\"\"\"\"\"\"\n" +
                "\"\t\t\"\"\"\"\"\"AM\tPM\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan\tFeb\tMar\tApr\tMay\tJun\tJul\tAug\tSep\tOct\tNov\tDec\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun\tMon\tTue\tWed\tThu\tFri\tSat\"\"\"\"\"\"\"\n"
        );
    }
    
    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKindMap() {
        this.spreadsheetCellValueKindAndCheck(
            this.createMap(),
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
                "{\n" +
                    "  \"A1\": {\n" +
                    "    \"ampms\": [\n" +
                    "      \"am\",\n" +
                    "      \"pm\"\n" +
                    "    ],\n" +
                    "    \"monthNames\": [\n" +
                    "      \"January\",\n" +
                    "      \"February\",\n" +
                    "      \"March\",\n" +
                    "      \"April\",\n" +
                    "      \"May\",\n" +
                    "      \"June\",\n" +
                    "      \"July\",\n" +
                    "      \"August\",\n" +
                    "      \"September\",\n" +
                    "      \"October\",\n" +
                    "      \"November\",\n" +
                    "      \"December\"\n" +
                    "    ],\n" +
                    "    \"monthNameAbbreviations\": [\n" +
                    "      \"Jan.\",\n" +
                    "      \"Feb.\",\n" +
                    "      \"Mar.\",\n" +
                    "      \"Apr.\",\n" +
                    "      \"May\",\n" +
                    "      \"Jun.\",\n" +
                    "      \"Jul.\",\n" +
                    "      \"Aug.\",\n" +
                    "      \"Sep.\",\n" +
                    "      \"Oct.\",\n" +
                    "      \"Nov.\",\n" +
                    "      \"Dec.\"\n" +
                    "    ],\n" +
                    "    \"weekDayNames\": [\n" +
                    "      \"Sunday\",\n" +
                    "      \"Monday\",\n" +
                    "      \"Tuesday\",\n" +
                    "      \"Wednesday\",\n" +
                    "      \"Thursday\",\n" +
                    "      \"Friday\",\n" +
                    "      \"Saturday\"\n" +
                    "    ],\n" +
                    "    \"weekDayNameAbbreviations\": [\n" +
                    "      \"Sun.\",\n" +
                    "      \"Mon.\",\n" +
                    "      \"Tue.\",\n" +
                    "      \"Wed.\",\n" +
                    "      \"Thu.\",\n" +
                    "      \"Fri.\",\n" +
                    "      \"Sat.\"\n" +
                    "    ]\n" +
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
                "    \"ampms\": [\n" +
                "      \"am\",\n" +
                "      \"pm\"\n" +
                "    ],\n" +
                "    \"monthNames\": [\n" +
                "      \"January\",\n" +
                "      \"February\",\n" +
                "      \"March\",\n" +
                "      \"April\",\n" +
                "      \"May\",\n" +
                "      \"June\",\n" +
                "      \"July\",\n" +
                "      \"August\",\n" +
                "      \"September\",\n" +
                "      \"October\",\n" +
                "      \"November\",\n" +
                "      \"December\"\n" +
                "    ],\n" +
                "    \"monthNameAbbreviations\": [\n" +
                "      \"Jan.\",\n" +
                "      \"Feb.\",\n" +
                "      \"Mar.\",\n" +
                "      \"Apr.\",\n" +
                "      \"May\",\n" +
                "      \"Jun.\",\n" +
                "      \"Jul.\",\n" +
                "      \"Aug.\",\n" +
                "      \"Sep.\",\n" +
                "      \"Oct.\",\n" +
                "      \"Nov.\",\n" +
                "      \"Dec.\"\n" +
                "    ],\n" +
                "    \"weekDayNames\": [\n" +
                "      \"Sunday\",\n" +
                "      \"Monday\",\n" +
                "      \"Tuesday\",\n" +
                "      \"Wednesday\",\n" +
                "      \"Thursday\",\n" +
                "      \"Friday\",\n" +
                "      \"Saturday\"\n" +
                "    ],\n" +
                "    \"weekDayNameAbbreviations\": [\n" +
                "      \"Sun.\",\n" +
                "      \"Mon.\",\n" +
                "      \"Tue.\",\n" +
                "      \"Wed.\",\n" +
                "      \"Thu.\",\n" +
                "      \"Fri.\",\n" +
                "      \"Sat.\"\n" +
                "    ]\n" +
                "  },\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToDateTimeSymbolsMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToDateTimeSymbolsMap::unmarshall;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22ampms%22:%20[%0A%20%20%20%20%20%20%22am%22,%0A%20%20%20%20%20%20%22pm%22%0A%20%20%20%20],%0A%20%20%20%20%22monthNames%22:%20[%0A%20%20%20%20%20%20%22January%22,%0A%20%20%20%20%20%20%22February%22,%0A%20%20%20%20%20%20%22March%22,%0A%20%20%20%20%20%20%22April%22,%0A%20%20%20%20%20%20%22May%22,%0A%20%20%20%20%20%20%22June%22,%0A%20%20%20%20%20%20%22July%22,%0A%20%20%20%20%20%20%22August%22,%0A%20%20%20%20%20%20%22September%22,%0A%20%20%20%20%20%20%22October%22,%0A%20%20%20%20%20%20%22November%22,%0A%20%20%20%20%20%20%22December%22%0A%20%20%20%20],%0A%20%20%20%20%22monthNameAbbreviations%22:%20[%0A%20%20%20%20%20%20%22Jan.%22,%0A%20%20%20%20%20%20%22Feb.%22,%0A%20%20%20%20%20%20%22Mar.%22,%0A%20%20%20%20%20%20%22Apr.%22,%0A%20%20%20%20%20%20%22May%22,%0A%20%20%20%20%20%20%22Jun.%22,%0A%20%20%20%20%20%20%22Jul.%22,%0A%20%20%20%20%20%20%22Aug.%22,%0A%20%20%20%20%20%20%22Sep.%22,%0A%20%20%20%20%20%20%22Oct.%22,%0A%20%20%20%20%20%20%22Nov.%22,%0A%20%20%20%20%20%20%22Dec.%22%0A%20%20%20%20],%0A%20%20%20%20%22weekDayNames%22:%20[%0A%20%20%20%20%20%20%22Sunday%22,%0A%20%20%20%20%20%20%22Monday%22,%0A%20%20%20%20%20%20%22Tuesday%22,%0A%20%20%20%20%20%20%22Wednesday%22,%0A%20%20%20%20%20%20%22Thursday%22,%0A%20%20%20%20%20%20%22Friday%22,%0A%20%20%20%20%20%20%22Saturday%22%0A%20%20%20%20],%0A%20%20%20%20%22weekDayNameAbbreviations%22:%20[%0A%20%20%20%20%20%20%22Sun.%22,%0A%20%20%20%20%20%20%22Mon.%22,%0A%20%20%20%20%20%20%22Tue.%22,%0A%20%20%20%20%20%20%22Wed.%22,%0A%20%20%20%20%20%20%22Thu.%22,%0A%20%20%20%20%20%20%22Fri.%22,%0A%20%20%20%20%20%20%22Sat.%22%0A%20%20%20%20]%0A%20%20%7D,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToDateTimeSymbolsMap> type() {
        return SpreadsheetCellReferenceToDateTimeSymbolsMap.class;
    }
}
