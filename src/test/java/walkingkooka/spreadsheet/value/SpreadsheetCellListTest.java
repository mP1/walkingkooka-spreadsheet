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
import walkingkooka.collect.iterator.IteratorTesting;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.collect.list.SemiColonStringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallableTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellListTest implements ImmutableListTesting<SpreadsheetCellList, SpreadsheetCell>,
    IteratorTesting,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<SpreadsheetCellList>,
    HasSpreadsheetCellTesting,
    HasSpreadsheetCellValueKindTesting,
    JsonNodeMarshallableTesting2<SpreadsheetCellList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetCellList, JsonNodeUnmarshallContext>, SpreadsheetCellList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetCellList, JsonNodeMarshallUnmarshallContext> {

    private final static SpreadsheetCell CELL1 = SPREADSHEET_CELL;

    private final static SpreadsheetCell CELL2 = DIFFERENT_SPREADSHEET_CELL;

    private final static SpreadsheetCell CELL3 = SpreadsheetSelection.parseCell("C3").setFormula(SpreadsheetFormula.EMPTY);

    private final static SpreadsheetCell CELL4 = SpreadsheetSelection.parseCell("D4").setFormula(SpreadsheetFormula.EMPTY);

    private final static SpreadsheetCell CELL5 = SpreadsheetSelection.parseCell("E5").setFormula(SpreadsheetFormula.EMPTY);

    // get..............................................................................................................

    @Test
    public void testGet() {
        this.getAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1,
                    CELL2
                )
            ),
            0,
            CELL1
        );
    }

    @Test
    public void testGetNull() {
        this.getAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1,
                    null
                )
            ),
            1,
            null
        );
    }

    // iterator.........................................................................................................

    @Test
    public void testIterator() {
        this.iterateAndCheck(
            SpreadsheetCellList.EMPTY.setElements(
                Lists.of(
                    CELL1,
                    CELL2,
                    CELL3,
                    CELL4,
                    CELL5
                )
            ).iterator(),
            CELL1,
            CELL2,
            CELL3,
            CELL4,
            CELL5
        );
    }


    @Test
    public void testIteratorIncludesNull() {
        this.iterateAndCheck(
            SpreadsheetCellList.EMPTY.setElements(
                Lists.of(
                    CELL1,
                    null,
                    CELL3,
                    CELL4,
                    CELL5
                )
            ).iterator(),
            CELL1,
            null,
            CELL3,
            CELL4,
            CELL5
        );
    }

    // setElements......................................................................................................

    @Test
    public void testSetElementsWithListIncludesNull() {
        this.setElementsAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1
                )
            ),
            Lists.of(
                CELL2,
                null
            ),
            new SpreadsheetCellList(
                Lists.of(
                    CELL2,
                    null
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferent() {
        this.setElementsAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1
                )
            ),
            Lists.of(CELL2),
            new SpreadsheetCellList(
                Lists.of(
                    CELL2
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferentEmpty() {
        this.setElementsAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1
                )
            ),
            Lists.empty(),
            SpreadsheetCellList.EMPTY
        );
    }

    // subList..........................................................................................................

    private final static List<SpreadsheetCell> ELEMENTS = Lists.of(
        CELL1,
        CELL2,
        CELL3,
        CELL4,
        CELL5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS),
            0,
            2,
            new SpreadsheetCellList(
                Lists.of(
                    CELL1,
                    CELL2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS),
            2,
            4,
            new SpreadsheetCellList(
                Lists.of(
                    CELL3,
                    CELL4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new SpreadsheetCellList(
                Lists.of(
                    CELL3,
                    CELL4
                )
            )
        );
    }

    @Override
    public SpreadsheetCellList createList() {
        return SpreadsheetCellList.EMPTY;
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS),
            "[A1 valueType=text/Text currency=\"AUD\" currencyExchangeRater=\"test-currency-exchange-rater-111\" dateTimeSymbols=\"ampms=\"am\", \"pm\" monthNames=\"January\", \"February\", \"March\", \"April\", \"May\", \"June\", \"July\", \"August\", \"September\", \"October\", \"November\", \"December\" monthNameAbbreviations=\"Jan.\", \"Feb.\", \"Mar.\", \"Apr.\", \"May\", \"Jun.\", \"Jul.\", \"Aug.\", \"Sep.\", \"Oct.\", \"Nov.\", \"Dec.\" weekDayNames=\"Sunday\", \"Monday\", \"Tuesday\", \"Wednesday\", \"Thursday\", \"Friday\", \"Saturday\" weekDayNameAbbreviations=\"Sun.\", \"Mon.\", \"Tue.\", \"Wed.\", \"Thu.\", \"Fri.\", \"Sat.\"\" decimalNumberSymbols=\"negativeSign='-' positiveSign='+' zeroDigit='0' currencySymbol=\"$\" decimalSeparator='.' exponentSymbol=\"e\" groupSeparator=',' infinitySymbol=\"∞\" monetaryDecimalSeparator='.' nanSymbol=\"NaN\" percentSymbol='%' permillSymbol='‰'\" formatter=\"formatter-selector-111\" output=\"*output*\" locale=\"en_AU\" parser=\"parser-selector-111\" style={color=black} validator=\"absolute-url\", B2 valueType=number/Number currency=\"NZD\" currencyExchangeRater=\"test-different-currency-exchange-rater-222\" dateTimeSymbols=\"ampms=\"AM\", \"PM\" monthNames=\"January\", \"February\", \"March\", \"April\", \"May\", \"June\", \"July\", \"August\", \"September\", \"October\", \"November\", \"December\" monthNameAbbreviations=\"Jan\", \"Feb\", \"Mar\", \"Apr\", \"May\", \"Jun\", \"Jul\", \"Aug\", \"Sep\", \"Oct\", \"Nov\", \"Dec\" weekDayNames=\"Sunday\", \"Monday\", \"Tuesday\", \"Wednesday\", \"Thursday\", \"Friday\", \"Saturday\" weekDayNameAbbreviations=\"Sun\", \"Mon\", \"Tue\", \"Wed\", \"Thu\", \"Fri\", \"Sat\"\" decimalNumberSymbols=\"negativeSign='-' positiveSign='+' zeroDigit='0' currencySymbol=\"$\" decimalSeparator='.' exponentSymbol=\"E\" groupSeparator=',' infinitySymbol=\"∞\" monetaryDecimalSeparator='.' nanSymbol=\"NaN\" percentSymbol='%' permillSymbol='‰'\" formatter=\"different-formatter-selector-222\" output=\"*different-output*\" locale=\"en_NZ\" parser=\"different-parser-selector-222\" style={color=white} validator=\"email-address\", C3, D4, E5]"
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKind() {
        this.spreadsheetCellValueKindAndCheck(
            SpreadsheetCellList.EMPTY,
            SpreadsheetCellValueKind.CELL
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "[\n" +
                "  {\n" +
                "    \"A1\": {\n" +
                "      \"formula\": {\n" +
                "        \"valueType\": \"Text\"\n" +
                "      },\n" +
                "      \"currency\": \"AUD\",\n" +
                "      \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "      \"dateTimeSymbols\": {\n" +
                "        \"ampms\": [\n" +
                "          \"am\",\n" +
                "          \"pm\"\n" +
                "        ],\n" +
                "        \"monthNames\": [\n" +
                "          \"January\",\n" +
                "          \"February\",\n" +
                "          \"March\",\n" +
                "          \"April\",\n" +
                "          \"May\",\n" +
                "          \"June\",\n" +
                "          \"July\",\n" +
                "          \"August\",\n" +
                "          \"September\",\n" +
                "          \"October\",\n" +
                "          \"November\",\n" +
                "          \"December\"\n" +
                "        ],\n" +
                "        \"monthNameAbbreviations\": [\n" +
                "          \"Jan.\",\n" +
                "          \"Feb.\",\n" +
                "          \"Mar.\",\n" +
                "          \"Apr.\",\n" +
                "          \"May\",\n" +
                "          \"Jun.\",\n" +
                "          \"Jul.\",\n" +
                "          \"Aug.\",\n" +
                "          \"Sep.\",\n" +
                "          \"Oct.\",\n" +
                "          \"Nov.\",\n" +
                "          \"Dec.\"\n" +
                "        ],\n" +
                "        \"weekDayNames\": [\n" +
                "          \"Sunday\",\n" +
                "          \"Monday\",\n" +
                "          \"Tuesday\",\n" +
                "          \"Wednesday\",\n" +
                "          \"Thursday\",\n" +
                "          \"Friday\",\n" +
                "          \"Saturday\"\n" +
                "        ],\n" +
                "        \"weekDayNameAbbreviations\": [\n" +
                "          \"Sun.\",\n" +
                "          \"Mon.\",\n" +
                "          \"Tue.\",\n" +
                "          \"Wed.\",\n" +
                "          \"Thu.\",\n" +
                "          \"Fri.\",\n" +
                "          \"Sat.\"\n" +
                "        ]\n" +
                "      },\n" +
                "      \"decimalNumberSymbols\": {\n" +
                "        \"negativeSign\": \"-\",\n" +
                "        \"positiveSign\": \"+\",\n" +
                "        \"zeroDigit\": \"0\",\n" +
                "        \"currencySymbol\": \"$\",\n" +
                "        \"decimalSeparator\": \".\",\n" +
                "        \"exponentSymbol\": \"e\",\n" +
                "        \"groupSeparator\": \",\",\n" +
                "        \"infinitySymbol\": \"∞\",\n" +
                "        \"monetaryDecimalSeparator\": \".\",\n" +
                "        \"nanSymbol\": \"NaN\",\n" +
                "        \"percentSymbol\": \"%\",\n" +
                "        \"permillSymbol\": \"‰\"\n" +
                "      },\n" +
                "      \"formatter\": \"formatter-selector-111\",\n" +
                "      \"locale\": \"en-AU\",\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"*output*\"\n" +
                "      },\n" +
                "      \"parser\": \"parser-selector-111\",\n" +
                "      \"style\": \"color: black\",\n" +
                "      \"validator\": \"absolute-url\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"B2\": {\n" +
                "      \"formula\": {\n" +
                "        \"valueType\": \"Number\"\n" +
                "      },\n" +
                "      \"currency\": \"NZD\",\n" +
                "      \"currencyExchangeRater\": \"test-different-currency-exchange-rater-222\",\n" +
                "      \"dateTimeSymbols\": {\n" +
                "        \"ampms\": [\n" +
                "          \"AM\",\n" +
                "          \"PM\"\n" +
                "        ],\n" +
                "        \"monthNames\": [\n" +
                "          \"January\",\n" +
                "          \"February\",\n" +
                "          \"March\",\n" +
                "          \"April\",\n" +
                "          \"May\",\n" +
                "          \"June\",\n" +
                "          \"July\",\n" +
                "          \"August\",\n" +
                "          \"September\",\n" +
                "          \"October\",\n" +
                "          \"November\",\n" +
                "          \"December\"\n" +
                "        ],\n" +
                "        \"monthNameAbbreviations\": [\n" +
                "          \"Jan\",\n" +
                "          \"Feb\",\n" +
                "          \"Mar\",\n" +
                "          \"Apr\",\n" +
                "          \"May\",\n" +
                "          \"Jun\",\n" +
                "          \"Jul\",\n" +
                "          \"Aug\",\n" +
                "          \"Sep\",\n" +
                "          \"Oct\",\n" +
                "          \"Nov\",\n" +
                "          \"Dec\"\n" +
                "        ],\n" +
                "        \"weekDayNames\": [\n" +
                "          \"Sunday\",\n" +
                "          \"Monday\",\n" +
                "          \"Tuesday\",\n" +
                "          \"Wednesday\",\n" +
                "          \"Thursday\",\n" +
                "          \"Friday\",\n" +
                "          \"Saturday\"\n" +
                "        ],\n" +
                "        \"weekDayNameAbbreviations\": [\n" +
                "          \"Sun\",\n" +
                "          \"Mon\",\n" +
                "          \"Tue\",\n" +
                "          \"Wed\",\n" +
                "          \"Thu\",\n" +
                "          \"Fri\",\n" +
                "          \"Sat\"\n" +
                "        ]\n" +
                "      },\n" +
                "      \"decimalNumberSymbols\": {\n" +
                "        \"negativeSign\": \"-\",\n" +
                "        \"positiveSign\": \"+\",\n" +
                "        \"zeroDigit\": \"0\",\n" +
                "        \"currencySymbol\": \"$\",\n" +
                "        \"decimalSeparator\": \".\",\n" +
                "        \"exponentSymbol\": \"E\",\n" +
                "        \"groupSeparator\": \",\",\n" +
                "        \"infinitySymbol\": \"∞\",\n" +
                "        \"monetaryDecimalSeparator\": \".\",\n" +
                "        \"nanSymbol\": \"NaN\",\n" +
                "        \"percentSymbol\": \"%\",\n" +
                "        \"permillSymbol\": \"‰\"\n" +
                "      },\n" +
                "      \"formatter\": \"different-formatter-selector-222\",\n" +
                "      \"locale\": \"en-NZ\",\n" +
                "      \"output\": {\n" +
                "        \"type\": \"text\",\n" +
                "        \"value\": \"*different-output*\"\n" +
                "      },\n" +
                "      \"parser\": \"different-parser-selector-222\",\n" +
                "      \"style\": \"color: white\",\n" +
                "      \"validator\": \"email-address\"\n" +
                "    }\n" +
                "  }\n" +
                "]"
        );
    }

    @Override
    public SpreadsheetCellList createJsonNodeMarshallable() {
        return this.createJsonNodeMarshallingValue();
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellList::unmarshall;
    }

    @Override
    public SpreadsheetCellList createJsonNodeMarshallingValue() {
        return SpreadsheetCellList.EMPTY.setElements(
            Lists.of(
                CELL1,
                CELL2
            )
        );
    }

    @Override
    public Class<SpreadsheetCellList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringListWhenEmpty() {
        this.csvStringListAndCheck(
            CsvStringList.EMPTY,
            ""
        );
    }

    @Test
    public void testCsvStringList() {
        this.csvStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"A1,,AUD,test-currency-exchange-rater-111,\"\"\"\"\"\"am,pm\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\"\"\"\"\"\",\"\"-,+,0,$,.,e,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\",formatter-selector-111,en-AU,\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\",parser-selector-111,color: black,absolute-url,,Text\"\n" +
                "\n" +
                "\"B2,,NZD,test-different-currency-exchange-rater-222,\"\"\"\"\"\"AM,PM\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun,Mon,Tue,Wed,Thu,Fri,Sat\"\"\"\"\"\",\"\"-,+,0,$,.,E,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\",different-formatter-selector-222,en-NZ,\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\",different-parser-selector-222,color: white,email-address,,Number\"\n"
        );
    }

    // HasPipeStringList................................................................................................
    
    @Test
    public void testPipeStringList() {
        this.pipeStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"A1||AUD|test-currency-exchange-rater-111|\"\"\"\"\"\"am|pm\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan.|Feb.|Mar.|Apr.|May|Jun.|Jul.|Aug.|Sep.|Oct.|Nov.|Dec.\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun.|Mon.|Tue.|Wed.|Thu.|Fri.|Sat.\"\"\"\"\"\"|\"\"-|+|0|$|.|e|,|∞|.|NaN|%|‰\"\"|formatter-selector-111|en-AU|\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\"|parser-selector-111|color: black|absolute-url||Text\"\n" +
                "\"\"\n" +
                "\"B2||NZD|test-different-currency-exchange-rater-222|\"\"\"\"\"\"AM|PM\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun|Mon|Tue|Wed|Thu|Fri|Sat\"\"\"\"\"\"|\"\"-|+|0|$|.|E|,|∞|.|NaN|%|‰\"\"|different-formatter-selector-222|en-NZ|\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"|different-parser-selector-222|color: white|email-address||Number\"\n"
        );
    }

    // HasSemiColonStringList...........................................................................................

    @Test
    public void testSemiColonStringList() {
        this.semiColonStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"A1;;AUD;test-currency-exchange-rater-111;\"\"\"\"\"\"am;pm\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan.;Feb.;Mar.;Apr.;May;Jun.;Jul.;Aug.;Sep.;Oct.;Nov.;Dec.\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun.;Mon.;Tue.;Wed.;Thu.;Fri.;Sat.\"\"\"\"\"\";\"\"-;+;0;$;.;e;,;∞;.;NaN;%;‰\"\";formatter-selector-111;en-AU;\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\";parser-selector-111;color: black;absolute-url;;Text\"\n" +
                "\"\"\n" +
                "\"B2;;NZD;test-different-currency-exchange-rater-222;\"\"\"\"\"\"AM;PM\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan;Feb;Mar;Apr;May;Jun;Jul;Aug;Sep;Oct;Nov;Dec\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun;Mon;Tue;Wed;Thu;Fri;Sat\"\"\"\"\"\";\"\"-;+;0;$;.;E;,;∞;.;NaN;%;‰\"\";different-formatter-selector-222;en-NZ;\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\";different-parser-selector-222;color: white;email-address;;Number\"\n"
        );
    }

    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        this.tsvStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "\"A1\t\tAUD\ttest-currency-exchange-rater-111\t\"\"\"\"\"\"am\tpm\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan.\tFeb.\tMar.\tApr.\tMay\tJun.\tJul.\tAug.\tSep.\tOct.\tNov.\tDec.\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun.\tMon.\tTue.\tWed.\tThu.\tFri.\tSat.\"\"\"\"\"\"\t\"\"-\t+\t0\t$\t.\te\t,\t∞\t.\tNaN\t%\t‰\"\"\tformatter-selector-111\ten-AU\t\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\"\tparser-selector-111\tcolor: black\tabsolute-url\t\tText\"\n" +
                "\"\"\n" +
                "\"B2\t\tNZD\ttest-different-currency-exchange-rater-222\t\"\"\"\"\"\"AM\tPM\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan\tFeb\tMar\tApr\tMay\tJun\tJul\tAug\tSep\tOct\tNov\tDec\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun\tMon\tTue\tWed\tThu\tFri\tSat\"\"\"\"\"\"\t\"\"-\t+\t0\t$\t.\tE\t,\t∞\t.\tNaN\t%\t‰\"\"\tdifferent-formatter-selector-222\ten-NZ\t\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"\tdifferent-parser-selector-222\tcolor: white\temail-address\t\tNumber\"\n"
        );
    }

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public void testCsvStringListAndTsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void testPipeStringListAndTsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void testSemiColonStringListAndTsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }

    @Override
    public void testTsvStringListAndCsvStringListRoundtrip() {
        throw new UnsupportedOperationException();
    }

    @Override
    public SpreadsheetCellList createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return SpreadsheetCellList.EMPTY.setElements(
            Lists.of(
                CELL1,
                null,
                CELL2
            )
        );
    }

    // fromDelimiterStringList..........................................................................................

    @Test
    public void testFromDelimiterStringListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCell.fromDelimiterStringList(null)
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringListEmpty() {
        this.fromDelimiterStringList(
            CsvStringList.EMPTY,
            SpreadsheetCellList.EMPTY
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringList() {
        this.fromDelimiterStringList(
            CsvStringList.parse(
                "\"A1,,AUD,test-currency-exchange-rater-111,\"\"\"\"\"\"am,pm\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\"\"\"\"\"\",\"\"-,+,0,$,.,e,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\",formatter-selector-111,en-AU,\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n" +
                    "}\"\",parser-selector-111,color: black,absolute-url,,Text\"\n" +
                    "\n" +
                    "\"B2,,NZD,test-different-currency-exchange-rater-222,\"\"\"\"\"\"AM,PM\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun,Mon,Tue,Wed,Thu,Fri,Sat\"\"\"\"\"\",\"\"-,+,0,$,.,E,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\",different-formatter-selector-222,en-NZ,\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n" +
                    "}\"\",different-parser-selector-222,color: white,email-address,,Number\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringListRoundtrip() {
        final SpreadsheetCellList spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.fromDelimiterStringList(
            spreadsheetCellList.csvStringList(),
            spreadsheetCellList
        );
    }

    @Test
    public void testFromDelimiterStringListWithPipeStringList() {
        this.fromDelimiterStringList(
            PipeStringList.parse(
                "\"A1||AUD|test-currency-exchange-rater-111|\"\"\"\"\"\"am|pm\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan.|Feb.|Mar.|Apr.|May|Jun.|Jul.|Aug.|Sep.|Oct.|Nov.|Dec.\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun.|Mon.|Tue.|Wed.|Thu.|Fri.|Sat.\"\"\"\"\"\"|\"\"-|+|0|$|.|e|,|∞|.|NaN|%|‰\"\"|formatter-selector-111|en-AU|\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n" +
                    "}\"\"|parser-selector-111|color: black|absolute-url||Text\"\n" +
                    "\n" +
                    "\"B2||NZD|test-different-currency-exchange-rater-222|\"\"\"\"\"\"AM|PM\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun|Mon|Tue|Wed|Thu|Fri|Sat\"\"\"\"\"\"|\"\"-|+|0|$|.|E|,|∞|.|NaN|%|‰\"\"|different-formatter-selector-222|en-NZ|\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n" +
                    "}\"\"|different-parser-selector-222|color: white|email-address||Number\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromDelimiterStringListWithPipeStringListRoundtrip() {
        final SpreadsheetCellList spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.fromDelimiterStringList(
            spreadsheetCellList.pipeStringList(),
            spreadsheetCellList
        );
    }

    @Test
    public void testFromDelimiterStringListWithSemiColonStringList() {
        this.fromDelimiterStringList(
            SemiColonStringList.parse(
                "\"A1;;AUD;test-currency-exchange-rater-111;\"\"\"\"\"\"am;pm\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan.;Feb.;Mar.;Apr.;May;Jun.;Jul.;Aug.;Sep.;Oct.;Nov.;Dec.\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun.;Mon.;Tue.;Wed.;Thu.;Fri.;Sat.\"\"\"\"\"\";\"\"-;+;0;$;.;e;,;∞;.;NaN;%;‰\"\";formatter-selector-111;en-AU;\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n" +
                    "}\"\";parser-selector-111;color: black;absolute-url;;Text\"\n" +
                    "\n" +
                    "\"B2;;NZD;test-different-currency-exchange-rater-222;\"\"\"\"\"\"AM;PM\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan;Feb;Mar;Apr;May;Jun;Jul;Aug;Sep;Oct;Nov;Dec\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun;Mon;Tue;Wed;Thu;Fri;Sat\"\"\"\"\"\";\"\"-;+;0;$;.;E;,;∞;.;NaN;%;‰\"\";different-formatter-selector-222;en-NZ;\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n" +
                    "}\"\";different-parser-selector-222;color: white;email-address;;Number\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromDelimiterStringListWithSemiColonStringListRoundtrip() {
        final SpreadsheetCellList spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.fromDelimiterStringList(
            spreadsheetCellList.semiColonStringList(),
            spreadsheetCellList
        );
    }

    @Test
    public void testFromDelimiterStringListWithTsvStringList() {
        this.fromDelimiterStringList(
            TsvStringList.parse(
                "\"A1\t\tAUD\ttest-currency-exchange-rater-111\t\"\"\"\"\"\"am\tpm\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan.\tFeb.\tMar.\tApr.\tMay\tJun.\tJul.\tAug.\tSep.\tOct.\tNov.\tDec.\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun.\tMon.\tTue.\tWed.\tThu.\tFri.\tSat.\"\"\"\"\"\"\t\"\"-\t+\t0\t$\t.\te\t,\t∞\t.\tNaN\t%\t‰\"\"\tformatter-selector-111\ten-AU\t\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n" +
                    "}\"\"\tparser-selector-111\tcolor: black\tabsolute-url\t\tText\"\n" +
                    "\n" +
                    "\"B2\t\tNZD\ttest-different-currency-exchange-rater-222\t\"\"\"\"\"\"AM\tPM\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan\tFeb\tMar\tApr\tMay\tJun\tJul\tAug\tSep\tOct\tNov\tDec\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun\tMon\tTue\tWed\tThu\tFri\tSat\"\"\"\"\"\"\t\"\"-\t+\t0\t$\t.\tE\t,\t∞\t.\tNaN\t%\t‰\"\"\tdifferent-formatter-selector-222\ten-NZ\t\"\"{\n" +
                    "  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n" +
                    "  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n" +
                    "}\"\"\tdifferent-parser-selector-222\tcolor: white\temail-address\t\tNumber\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromDelimiterStringListWithTsvStringListRoundtrip() {
        final SpreadsheetCellList spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.fromDelimiterStringList(
            spreadsheetCellList.tsvStringList(),
            spreadsheetCellList
        );
    }

    private void fromDelimiterStringList(final DelimiterStringList<?> delimiterStringList,
                                         final SpreadsheetCellList expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellList.fromDelimiterStringList(delimiterStringList),
            delimiterStringList::toString
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellList> type() {
        return SpreadsheetCellList.class;
    }
}
