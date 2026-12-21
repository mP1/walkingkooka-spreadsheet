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
import walkingkooka.Cast;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.collect.list.SemiColonStringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.ImmutableSortedSetTesting;
import walkingkooka.collect.set.Sets;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.net.HasUrlFragmentTesting;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.SortedSet;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellSetTest implements ImmutableSortedSetTesting<SpreadsheetCellSet, SpreadsheetCell>,
    TreePrintableTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetCellSet, JsonNodeMarshallContext>, SpreadsheetCellSet, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetCellSet, JsonNodeUnmarshallContext>, SpreadsheetCellSet, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetCellSet, JsonNodeMarshallUnmarshallContext>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<SpreadsheetCellSet>,
    HashCodeEqualsDefinedTesting2<SpreadsheetCellSet>,
    HasSpreadsheetCellTesting,
    HasSpreadsheetCellValueKindTesting,
    HasUrlFragmentTesting {

    @Test
    public void testDeleteBecomesEmpty() {
        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1")
        );

        final SortedSet<SpreadsheetCell> set = SortedSets.tree(SpreadsheetCell.REFERENCE_COMPARATOR);
        set.add(cell);

        assertSame(
            SpreadsheetCellSet.EMPTY,
            SpreadsheetCellSet.EMPTY.setElements(set)
                .delete(cell)
        );
    }

    @Test
    public void testSetElementsWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createSet()
                .setElements(
                    Arrays.asList(null)
                )
        );
    }

    @Test
    public void testSetElementsWithInvalidElementTypeFails() {
        assertThrows(
            ClassCastException.class,
            () -> this.createSet()
                .setElements(
                    Cast.to(
                        Arrays.asList("Invalid")
                    )
                )
        );
    }

    @Override
    public SpreadsheetCellSet createSet() {
        final SortedSet<SpreadsheetCell> set = SortedSets.tree(SpreadsheetCell.REFERENCE_COMPARATOR);
        set.add(SPREADSHEET_CELL);
        set.add(DIFFERENT_SPREADSHEET_CELL);

        return SpreadsheetCellSet.EMPTY.setElements(set);
    }

// TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createSet(),
            "Cell A1\n" +
                "  Formula\n" +
                "    valueType:\n" +
                "      text/Text\n" +
                "  currency:\n" +
                "    AUD (java.util.Currency)\n" +
                "  currencyExchangeRater:\n" +
                "    test-currency-exchange-rater-111\n" +
                "  dateTimeSymbols:\n" +
                "    DateTimeSymbols\n" +
                "      ampms\n" +
                "        am\n" +
                "        pm\n" +
                "      monthNames\n" +
                "        January\n" +
                "        February\n" +
                "        March\n" +
                "        April\n" +
                "        May\n" +
                "        June\n" +
                "        July\n" +
                "        August\n" +
                "        September\n" +
                "        October\n" +
                "        November\n" +
                "        December\n" +
                "      monthNameAbbreviations\n" +
                "        Jan.\n" +
                "        Feb.\n" +
                "        Mar.\n" +
                "        Apr.\n" +
                "        May\n" +
                "        Jun.\n" +
                "        Jul.\n" +
                "        Aug.\n" +
                "        Sep.\n" +
                "        Oct.\n" +
                "        Nov.\n" +
                "        Dec.\n" +
                "      weekDayNames\n" +
                "        Sunday\n" +
                "        Monday\n" +
                "        Tuesday\n" +
                "        Wednesday\n" +
                "        Thursday\n" +
                "        Friday\n" +
                "        Saturday\n" +
                "      weekDayNameAbbreviations\n" +
                "        Sun.\n" +
                "        Mon.\n" +
                "        Tue.\n" +
                "        Wed.\n" +
                "        Thu.\n" +
                "        Fri.\n" +
                "        Sat.\n" +
                "  decimalNumberSymbols:\n" +
                "    DecimalNumberSymbols\n" +
                "      negativeSign\n" +
                "        '-'\n" +
                "      positiveSign\n" +
                "        '+'\n" +
                "      zeroDigit\n" +
                "        '0'\n" +
                "      currencySymbol\n" +
                "        \"$\"\n" +
                "      decimalSeparator\n" +
                "        '.'\n" +
                "      exponentSymbol\n" +
                "        \"e\"\n" +
                "      groupSeparator\n" +
                "        ','\n" +
                "      infinitySymbol\n" +
                "        \"∞\"\n" +
                "      monetaryDecimalSeparator\n" +
                "        '.'\n" +
                "      nanSymbol\n" +
                "        \"NaN\"\n" +
                "      percentSymbol\n" +
                "        '%'\n" +
                "      permillSymbol\n" +
                "        '‰'\n" +
                "  formatter:\n" +
                "    formatter-selector-111\n" +
                "  locale:\n" +
                "    en_AU (java.util.Locale)\n" +
                "  output:\n" +
                "    Text \"*output*\"\n" +
                "  parser:\n" +
                "    parser-selector-111\n" +
                "  style:\n" +
                "    TextStyle\n" +
                "      color=black\n" +
                "  validator:\n" +
                "    absolute-url\n" +
                "Cell B2\n" +
                "  Formula\n" +
                "    valueType:\n" +
                "      number/Number\n" +
                "  currency:\n" +
                "    NZD (java.util.Currency)\n" +
                "  currencyExchangeRater:\n" +
                "    test-different-currency-exchange-rater-222\n" +
                "  dateTimeSymbols:\n" +
                "    DateTimeSymbols\n" +
                "      ampms\n" +
                "        AM\n" +
                "        PM\n" +
                "      monthNames\n" +
                "        January\n" +
                "        February\n" +
                "        March\n" +
                "        April\n" +
                "        May\n" +
                "        June\n" +
                "        July\n" +
                "        August\n" +
                "        September\n" +
                "        October\n" +
                "        November\n" +
                "        December\n" +
                "      monthNameAbbreviations\n" +
                "        Jan\n" +
                "        Feb\n" +
                "        Mar\n" +
                "        Apr\n" +
                "        May\n" +
                "        Jun\n" +
                "        Jul\n" +
                "        Aug\n" +
                "        Sep\n" +
                "        Oct\n" +
                "        Nov\n" +
                "        Dec\n" +
                "      weekDayNames\n" +
                "        Sunday\n" +
                "        Monday\n" +
                "        Tuesday\n" +
                "        Wednesday\n" +
                "        Thursday\n" +
                "        Friday\n" +
                "        Saturday\n" +
                "      weekDayNameAbbreviations\n" +
                "        Sun\n" +
                "        Mon\n" +
                "        Tue\n" +
                "        Wed\n" +
                "        Thu\n" +
                "        Fri\n" +
                "        Sat\n" +
                "  decimalNumberSymbols:\n" +
                "    DecimalNumberSymbols\n" +
                "      negativeSign\n" +
                "        '-'\n" +
                "      positiveSign\n" +
                "        '+'\n" +
                "      zeroDigit\n" +
                "        '0'\n" +
                "      currencySymbol\n" +
                "        \"$\"\n" +
                "      decimalSeparator\n" +
                "        '.'\n" +
                "      exponentSymbol\n" +
                "        \"E\"\n" +
                "      groupSeparator\n" +
                "        ','\n" +
                "      infinitySymbol\n" +
                "        \"∞\"\n" +
                "      monetaryDecimalSeparator\n" +
                "        '.'\n" +
                "      nanSymbol\n" +
                "        \"NaN\"\n" +
                "      percentSymbol\n" +
                "        '%'\n" +
                "      permillSymbol\n" +
                "        '‰'\n" +
                "  formatter:\n" +
                "    different-formatter-selector-222\n" +
                "  locale:\n" +
                "    en_NZ (java.util.Locale)\n" +
                "  output:\n" +
                "    Text \"*different-output*\"\n" +
                "  parser:\n" +
                "    different-parser-selector-222\n" +
                "  style:\n" +
                "    TextStyle\n" +
                "      color=white\n" +
                "  validator:\n" +
                "    email-address\n"
        );
    }

// json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Text\"\n" +
                "    },\n" +
                "    \"currency\": \"AUD\",\n" +
                "    \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"am\",\n" +
                "        \"pm\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan.\",\n" +
                "        \"Feb.\",\n" +
                "        \"Mar.\",\n" +
                "        \"Apr.\",\n" +
                "        \"May\",\n" +
                "        \"Jun.\",\n" +
                "        \"Jul.\",\n" +
                "        \"Aug.\",\n" +
                "        \"Sep.\",\n" +
                "        \"Oct.\",\n" +
                "        \"Nov.\",\n" +
                "        \"Dec.\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun.\",\n" +
                "        \"Mon.\",\n" +
                "        \"Tue.\",\n" +
                "        \"Wed.\",\n" +
                "        \"Thu.\",\n" +
                "        \"Fri.\",\n" +
                "        \"Sat.\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"e\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"formatter-selector-111\",\n" +
                "    \"locale\": \"en-AU\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*output*\"\n" +
                "    },\n" +
                "    \"parser\": \"parser-selector-111\",\n" +
                "    \"style\": \"color: black\",\n" +
                "    \"validator\": \"absolute-url\"\n" +
                "  },\n" +
                "  \"B2\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Number\"\n" +
                "    },\n" +
                "    \"currency\": \"NZD\",\n" +
                "    \"currencyExchangeRater\": \"test-different-currency-exchange-rater-222\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"AM\",\n" +
                "        \"PM\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan\",\n" +
                "        \"Feb\",\n" +
                "        \"Mar\",\n" +
                "        \"Apr\",\n" +
                "        \"May\",\n" +
                "        \"Jun\",\n" +
                "        \"Jul\",\n" +
                "        \"Aug\",\n" +
                "        \"Sep\",\n" +
                "        \"Oct\",\n" +
                "        \"Nov\",\n" +
                "        \"Dec\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun\",\n" +
                "        \"Mon\",\n" +
                "        \"Tue\",\n" +
                "        \"Wed\",\n" +
                "        \"Thu\",\n" +
                "        \"Fri\",\n" +
                "        \"Sat\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"different-formatter-selector-222\",\n" +
                "    \"locale\": \"en-NZ\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*different-output*\"\n" +
                "    },\n" +
                "    \"parser\": \"different-parser-selector-222\",\n" +
                "    \"style\": \"color: white\",\n" +
                "    \"validator\": \"email-address\"\n" +
                "  }\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Text\"\n" +
                "    },\n" +
                "    \"currency\": \"AUD\",\n" +
                "    \"currencyExchangeRater\": \"test-currency-exchange-rater-111\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"am\",\n" +
                "        \"pm\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan.\",\n" +
                "        \"Feb.\",\n" +
                "        \"Mar.\",\n" +
                "        \"Apr.\",\n" +
                "        \"May\",\n" +
                "        \"Jun.\",\n" +
                "        \"Jul.\",\n" +
                "        \"Aug.\",\n" +
                "        \"Sep.\",\n" +
                "        \"Oct.\",\n" +
                "        \"Nov.\",\n" +
                "        \"Dec.\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun.\",\n" +
                "        \"Mon.\",\n" +
                "        \"Tue.\",\n" +
                "        \"Wed.\",\n" +
                "        \"Thu.\",\n" +
                "        \"Fri.\",\n" +
                "        \"Sat.\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"e\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"formatter-selector-111\",\n" +
                "    \"locale\": \"en-AU\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*output*\"\n" +
                "    },\n" +
                "    \"parser\": \"parser-selector-111\",\n" +
                "    \"style\": \"color: black\",\n" +
                "    \"validator\": \"absolute-url\"\n" +
                "  },\n" +
                "  \"B2\": {\n" +
                "    \"formula\": {\n" +
                "      \"valueType\": \"Number\"\n" +
                "    },\n" +
                "    \"currency\": \"NZD\",\n" +
                "    \"currencyExchangeRater\": \"test-different-currency-exchange-rater-222\",\n" +
                "    \"dateTimeSymbols\": {\n" +
                "      \"ampms\": [\n" +
                "        \"AM\",\n" +
                "        \"PM\"\n" +
                "      ],\n" +
                "      \"monthNames\": [\n" +
                "        \"January\",\n" +
                "        \"February\",\n" +
                "        \"March\",\n" +
                "        \"April\",\n" +
                "        \"May\",\n" +
                "        \"June\",\n" +
                "        \"July\",\n" +
                "        \"August\",\n" +
                "        \"September\",\n" +
                "        \"October\",\n" +
                "        \"November\",\n" +
                "        \"December\"\n" +
                "      ],\n" +
                "      \"monthNameAbbreviations\": [\n" +
                "        \"Jan\",\n" +
                "        \"Feb\",\n" +
                "        \"Mar\",\n" +
                "        \"Apr\",\n" +
                "        \"May\",\n" +
                "        \"Jun\",\n" +
                "        \"Jul\",\n" +
                "        \"Aug\",\n" +
                "        \"Sep\",\n" +
                "        \"Oct\",\n" +
                "        \"Nov\",\n" +
                "        \"Dec\"\n" +
                "      ],\n" +
                "      \"weekDayNames\": [\n" +
                "        \"Sunday\",\n" +
                "        \"Monday\",\n" +
                "        \"Tuesday\",\n" +
                "        \"Wednesday\",\n" +
                "        \"Thursday\",\n" +
                "        \"Friday\",\n" +
                "        \"Saturday\"\n" +
                "      ],\n" +
                "      \"weekDayNameAbbreviations\": [\n" +
                "        \"Sun\",\n" +
                "        \"Mon\",\n" +
                "        \"Tue\",\n" +
                "        \"Wed\",\n" +
                "        \"Thu\",\n" +
                "        \"Fri\",\n" +
                "        \"Sat\"\n" +
                "      ]\n" +
                "    },\n" +
                "    \"decimalNumberSymbols\": {\n" +
                "      \"negativeSign\": \"-\",\n" +
                "      \"positiveSign\": \"+\",\n" +
                "      \"zeroDigit\": \"0\",\n" +
                "      \"currencySymbol\": \"$\",\n" +
                "      \"decimalSeparator\": \".\",\n" +
                "      \"exponentSymbol\": \"E\",\n" +
                "      \"groupSeparator\": \",\",\n" +
                "      \"infinitySymbol\": \"∞\",\n" +
                "      \"monetaryDecimalSeparator\": \".\",\n" +
                "      \"nanSymbol\": \"NaN\",\n" +
                "      \"percentSymbol\": \"%\",\n" +
                "      \"permillSymbol\": \"‰\"\n" +
                "    },\n" +
                "    \"formatter\": \"different-formatter-selector-222\",\n" +
                "    \"locale\": \"en-NZ\",\n" +
                "    \"output\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"*different-output*\"\n" +
                "    },\n" +
                "    \"parser\": \"different-parser-selector-222\",\n" +
                "    \"style\": \"color: white\",\n" +
                "    \"validator\": \"email-address\"\n" +
                "  }\n" +
                "}",
            this.createJsonNodeMarshallingValue()
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetCellSet, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetCellSet spreadsheetCellSet,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetCellSet);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellSet, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellSet::unmarshall;
    }

    @Override
    public SpreadsheetCellSet createJsonNodeMarshallingValue() {
        return this.createSet();
    }

    @Override
    public Class<SpreadsheetCellSet> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // map..............................................................................................................


    private final static Optional<Object> OPTIONAL_VALUE = Optional.of("HelloWorldValue");

    private final static SpreadsheetCell MAP_SPREADSHEET_CELL = SPREADSHEET_CELL.setFormula(
        SPREADSHEET_CELL.formula()
            .setValue(OPTIONAL_VALUE)
    );

    @Test
    public void testMapWithCell() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.CELL,
            SpreadsheetCellReferenceToSpreadsheetCellMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    MAP_SPREADSHEET_CELL
                )
            )
        );
    }

    @Test
    public void testMapWithCurrency() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.CURRENCY,
            SpreadsheetCellReferenceToCurrencyMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_CURRENCY
                )
            )
        );
    }

    @Test
    public void testMapWithCurrencyExchangeRater() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER,
            SpreadsheetCellReferenceToCurrencyExchangeRaterSelectorMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_CURRENCY_EXCHANGE_RATER_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithDateTimeSymbols() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.DATE_TIME_SYMBOLS,
            SpreadsheetCellReferenceToDateTimeSymbolsMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_DATE_TIME_SYMBOLS
                )
            )
        );
    }

    @Test
    public void testMapWithDecimalNumberSymbols() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetCellReferenceToDecimalNumberSymbolsMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_DECIMAL_NUMBER_SYMBOLS
                )
            )
        );
    }

    @Test
    public void testMapWithFormatter() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.FORMATTER,
            SpreadsheetCellReferenceToSpreadsheetFormatterSelectorMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_FORMATTER_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithLocale() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_LOCALE
                )
            )
        );
    }

    @Test
    public void testMapWithOutput() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.LOCALE,
            SpreadsheetCellReferenceToLocaleMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_LOCALE
                )
            )
        );
    }

    @Test
    public void testMapWithParser() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.PARSER,
            SpreadsheetCellReferenceToSpreadsheetParserSelectorMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_PARSER_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithStyle() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.STYLE,
            SpreadsheetCellReferenceToTextStyleMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    TEXT_STYLE
                )
            )
        );
    }

    @Test
    public void testMapWithValidator() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.VALIDATOR,
            SpreadsheetCellReferenceToValidatorSelectorMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_VALIDATOR_SELECTOR
                )
            )
        );
    }

    @Test
    public void testMapWithValue() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.VALUE,
            SpreadsheetCellReferenceToObjectMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_VALUE
                )
            )
        );
    }

    @Test
    public void testMapWithValueType() {
        this.mapAndCheck(
            SpreadsheetCellValueKind.VALUE_TYPE,
            SpreadsheetCellReferenceToValueTypeMap.EMPTY.setMap(
                Maps.of(
                    SpreadsheetSelection.A1,
                    OPTIONAL_VALUE_TYPE
                )
            )
        );
    }

    private <T> void mapAndCheck(final SpreadsheetCellValueKind kind,
                                 final SpreadsheetCellReferenceToMap<T> map) {
        this.mapAndCheck(
            kind,
            new HashMap<>(map),
            Cast.to(map)
        );
    }

    private <T> void mapAndCheck(final SpreadsheetCellValueKind kind,
                                 final Map<SpreadsheetCellReference, T> map,
                                 final SpreadsheetCellReferenceToMap<T> expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellSet.EMPTY.concat(
                MAP_SPREADSHEET_CELL
            ).map(kind)
        );
    }

    // UrlFragment......................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createSet(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22formula%22:%20%7B%0A%20%20%20%20%20%20%22valueType%22:%20%22Text%22%0A%20%20%20%20%7D,%0A%20%20%20%20%22currency%22:%20%22AUD%22,%0A%20%20%20%20%22currencyExchangeRater%22:%20%22test-currency-exchange-rater-111%22,%0A%20%20%20%20%22dateTimeSymbols%22:%20%7B%0A%20%20%20%20%20%20%22ampms%22:%20[%0A%20%20%20%20%20%20%20%20%22am%22,%0A%20%20%20%20%20%20%20%20%22pm%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22monthNames%22:%20[%0A%20%20%20%20%20%20%20%20%22January%22,%0A%20%20%20%20%20%20%20%20%22February%22,%0A%20%20%20%20%20%20%20%20%22March%22,%0A%20%20%20%20%20%20%20%20%22April%22,%0A%20%20%20%20%20%20%20%20%22May%22,%0A%20%20%20%20%20%20%20%20%22June%22,%0A%20%20%20%20%20%20%20%20%22July%22,%0A%20%20%20%20%20%20%20%20%22August%22,%0A%20%20%20%20%20%20%20%20%22September%22,%0A%20%20%20%20%20%20%20%20%22October%22,%0A%20%20%20%20%20%20%20%20%22November%22,%0A%20%20%20%20%20%20%20%20%22December%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22monthNameAbbreviations%22:%20[%0A%20%20%20%20%20%20%20%20%22Jan.%22,%0A%20%20%20%20%20%20%20%20%22Feb.%22,%0A%20%20%20%20%20%20%20%20%22Mar.%22,%0A%20%20%20%20%20%20%20%20%22Apr.%22,%0A%20%20%20%20%20%20%20%20%22May%22,%0A%20%20%20%20%20%20%20%20%22Jun.%22,%0A%20%20%20%20%20%20%20%20%22Jul.%22,%0A%20%20%20%20%20%20%20%20%22Aug.%22,%0A%20%20%20%20%20%20%20%20%22Sep.%22,%0A%20%20%20%20%20%20%20%20%22Oct.%22,%0A%20%20%20%20%20%20%20%20%22Nov.%22,%0A%20%20%20%20%20%20%20%20%22Dec.%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22weekDayNames%22:%20[%0A%20%20%20%20%20%20%20%20%22Sunday%22,%0A%20%20%20%20%20%20%20%20%22Monday%22,%0A%20%20%20%20%20%20%20%20%22Tuesday%22,%0A%20%20%20%20%20%20%20%20%22Wednesday%22,%0A%20%20%20%20%20%20%20%20%22Thursday%22,%0A%20%20%20%20%20%20%20%20%22Friday%22,%0A%20%20%20%20%20%20%20%20%22Saturday%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22weekDayNameAbbreviations%22:%20[%0A%20%20%20%20%20%20%20%20%22Sun.%22,%0A%20%20%20%20%20%20%20%20%22Mon.%22,%0A%20%20%20%20%20%20%20%20%22Tue.%22,%0A%20%20%20%20%20%20%20%20%22Wed.%22,%0A%20%20%20%20%20%20%20%20%22Thu.%22,%0A%20%20%20%20%20%20%20%20%22Fri.%22,%0A%20%20%20%20%20%20%20%20%22Sat.%22%0A%20%20%20%20%20%20]%0A%20%20%20%20%7D,%0A%20%20%20%20%22decimalNumberSymbols%22:%20%7B%0A%20%20%20%20%20%20%22negativeSign%22:%20%22-%22,%0A%20%20%20%20%20%20%22positiveSign%22:%20%22+%22,%0A%20%20%20%20%20%20%22zeroDigit%22:%20%220%22,%0A%20%20%20%20%20%20%22currencySymbol%22:%20%22$%22,%0A%20%20%20%20%20%20%22decimalSeparator%22:%20%22.%22,%0A%20%20%20%20%20%20%22exponentSymbol%22:%20%22e%22,%0A%20%20%20%20%20%20%22groupSeparator%22:%20%22,%22,%0A%20%20%20%20%20%20%22infinitySymbol%22:%20%22%E2%88%9E%22,%0A%20%20%20%20%20%20%22monetaryDecimalSeparator%22:%20%22.%22,%0A%20%20%20%20%20%20%22nanSymbol%22:%20%22NaN%22,%0A%20%20%20%20%20%20%22percentSymbol%22:%20%22%25%22,%0A%20%20%20%20%20%20%22permillSymbol%22:%20%22%E2%80%B0%22%0A%20%20%20%20%7D,%0A%20%20%20%20%22formatter%22:%20%22formatter-selector-111%22,%0A%20%20%20%20%22locale%22:%20%22en-AU%22,%0A%20%20%20%20%22output%22:%20%7B%0A%20%20%20%20%20%20%22type%22:%20%22text%22,%0A%20%20%20%20%20%20%22value%22:%20%22*output*%22%0A%20%20%20%20%7D,%0A%20%20%20%20%22parser%22:%20%22parser-selector-111%22,%0A%20%20%20%20%22style%22:%20%22color:%20black%22,%0A%20%20%20%20%22validator%22:%20%22absolute-url%22%0A%20%20%7D,%0A%20%20%22B2%22:%20%7B%0A%20%20%20%20%22formula%22:%20%7B%0A%20%20%20%20%20%20%22valueType%22:%20%22Number%22%0A%20%20%20%20%7D,%0A%20%20%20%20%22currency%22:%20%22NZD%22,%0A%20%20%20%20%22currencyExchangeRater%22:%20%22test-different-currency-exchange-rater-222%22,%0A%20%20%20%20%22dateTimeSymbols%22:%20%7B%0A%20%20%20%20%20%20%22ampms%22:%20[%0A%20%20%20%20%20%20%20%20%22AM%22,%0A%20%20%20%20%20%20%20%20%22PM%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22monthNames%22:%20[%0A%20%20%20%20%20%20%20%20%22January%22,%0A%20%20%20%20%20%20%20%20%22February%22,%0A%20%20%20%20%20%20%20%20%22March%22,%0A%20%20%20%20%20%20%20%20%22April%22,%0A%20%20%20%20%20%20%20%20%22May%22,%0A%20%20%20%20%20%20%20%20%22June%22,%0A%20%20%20%20%20%20%20%20%22July%22,%0A%20%20%20%20%20%20%20%20%22August%22,%0A%20%20%20%20%20%20%20%20%22September%22,%0A%20%20%20%20%20%20%20%20%22October%22,%0A%20%20%20%20%20%20%20%20%22November%22,%0A%20%20%20%20%20%20%20%20%22December%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22monthNameAbbreviations%22:%20[%0A%20%20%20%20%20%20%20%20%22Jan%22,%0A%20%20%20%20%20%20%20%20%22Feb%22,%0A%20%20%20%20%20%20%20%20%22Mar%22,%0A%20%20%20%20%20%20%20%20%22Apr%22,%0A%20%20%20%20%20%20%20%20%22May%22,%0A%20%20%20%20%20%20%20%20%22Jun%22,%0A%20%20%20%20%20%20%20%20%22Jul%22,%0A%20%20%20%20%20%20%20%20%22Aug%22,%0A%20%20%20%20%20%20%20%20%22Sep%22,%0A%20%20%20%20%20%20%20%20%22Oct%22,%0A%20%20%20%20%20%20%20%20%22Nov%22,%0A%20%20%20%20%20%20%20%20%22Dec%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22weekDayNames%22:%20[%0A%20%20%20%20%20%20%20%20%22Sunday%22,%0A%20%20%20%20%20%20%20%20%22Monday%22,%0A%20%20%20%20%20%20%20%20%22Tuesday%22,%0A%20%20%20%20%20%20%20%20%22Wednesday%22,%0A%20%20%20%20%20%20%20%20%22Thursday%22,%0A%20%20%20%20%20%20%20%20%22Friday%22,%0A%20%20%20%20%20%20%20%20%22Saturday%22%0A%20%20%20%20%20%20],%0A%20%20%20%20%20%20%22weekDayNameAbbreviations%22:%20[%0A%20%20%20%20%20%20%20%20%22Sun%22,%0A%20%20%20%20%20%20%20%20%22Mon%22,%0A%20%20%20%20%20%20%20%20%22Tue%22,%0A%20%20%20%20%20%20%20%20%22Wed%22,%0A%20%20%20%20%20%20%20%20%22Thu%22,%0A%20%20%20%20%20%20%20%20%22Fri%22,%0A%20%20%20%20%20%20%20%20%22Sat%22%0A%20%20%20%20%20%20]%0A%20%20%20%20%7D,%0A%20%20%20%20%22decimalNumberSymbols%22:%20%7B%0A%20%20%20%20%20%20%22negativeSign%22:%20%22-%22,%0A%20%20%20%20%20%20%22positiveSign%22:%20%22+%22,%0A%20%20%20%20%20%20%22zeroDigit%22:%20%220%22,%0A%20%20%20%20%20%20%22currencySymbol%22:%20%22$%22,%0A%20%20%20%20%20%20%22decimalSeparator%22:%20%22.%22,%0A%20%20%20%20%20%20%22exponentSymbol%22:%20%22E%22,%0A%20%20%20%20%20%20%22groupSeparator%22:%20%22,%22,%0A%20%20%20%20%20%20%22infinitySymbol%22:%20%22%E2%88%9E%22,%0A%20%20%20%20%20%20%22monetaryDecimalSeparator%22:%20%22.%22,%0A%20%20%20%20%20%20%22nanSymbol%22:%20%22NaN%22,%0A%20%20%20%20%20%20%22percentSymbol%22:%20%22%25%22,%0A%20%20%20%20%20%20%22permillSymbol%22:%20%22%E2%80%B0%22%0A%20%20%20%20%7D,%0A%20%20%20%20%22formatter%22:%20%22different-formatter-selector-222%22,%0A%20%20%20%20%22locale%22:%20%22en-NZ%22,%0A%20%20%20%20%22output%22:%20%7B%0A%20%20%20%20%20%20%22type%22:%20%22text%22,%0A%20%20%20%20%20%20%22value%22:%20%22*different-output*%22%0A%20%20%20%20%7D,%0A%20%20%20%20%22parser%22:%20%22different-parser-selector-222%22,%0A%20%20%20%20%22style%22:%20%22color:%20white%22,%0A%20%20%20%20%22validator%22:%20%22email-address%22%0A%20%20%7D%0A%7D"
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKind() {
        this.spreadsheetCellValueKindAndCheck(
            this.createSet(),
            SpreadsheetCellValueKind.CELL
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringList() {
        this.csvStringListAndCheck(
            this.createSet(),
            "\"A1,,AUD,test-currency-exchange-rater-111,\"\"\"\"\"\"am,pm\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan.,Feb.,Mar.,Apr.,May,Jun.,Jul.,Aug.,Sep.,Oct.,Nov.,Dec.\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun.,Mon.,Tue.,Wed.,Thu.,Fri.,Sat.\"\"\"\"\"\",\"\"-,+,0,$,.,e,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\",formatter-selector-111,en-AU,\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\",parser-selector-111,color: black,absolute-url,,Text\"\n" +
                "\"B2,,NZD,test-different-currency-exchange-rater-222,\"\"\"\"\"\"AM,PM\"\"\"\",\"\"\"\"January,February,March,April,May,June,July,August,September,October,November,December\"\"\"\",\"\"\"\"Jan,Feb,Mar,Apr,May,Jun,Jul,Aug,Sep,Oct,Nov,Dec\"\"\"\",\"\"\"\"Sunday,Monday,Tuesday,Wednesday,Thursday,Friday,Saturday\"\"\"\",\"\"\"\"Sun,Mon,Tue,Wed,Thu,Fri,Sat\"\"\"\"\"\",\"\"-,+,0,$,.,E,\"\"\"\",\"\"\"\",∞,.,NaN,%,‰\"\",different-formatter-selector-222,en-NZ,\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\",different-parser-selector-222,color: white,email-address,,Number\""
        );
    }

    @Test
    public void testPipeStringList() {
        this.pipeStringListAndCheck(
            this.createSet(),
            "\"A1||AUD|test-currency-exchange-rater-111|\"\"\"\"\"\"am|pm\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan.|Feb.|Mar.|Apr.|May|Jun.|Jul.|Aug.|Sep.|Oct.|Nov.|Dec.\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun.|Mon.|Tue.|Wed.|Thu.|Fri.|Sat.\"\"\"\"\"\"|\"\"-|+|0|$|.|e|,|∞|.|NaN|%|‰\"\"|formatter-selector-111|en-AU|\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\"|parser-selector-111|color: black|absolute-url||Text\"\n" +
                "\"B2||NZD|test-different-currency-exchange-rater-222|\"\"\"\"\"\"AM|PM\"\"\"\"|\"\"\"\"January|February|March|April|May|June|July|August|September|October|November|December\"\"\"\"|\"\"\"\"Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec\"\"\"\"|\"\"\"\"Sunday|Monday|Tuesday|Wednesday|Thursday|Friday|Saturday\"\"\"\"|\"\"\"\"Sun|Mon|Tue|Wed|Thu|Fri|Sat\"\"\"\"\"\"|\"\"-|+|0|$|.|E|,|∞|.|NaN|%|‰\"\"|different-formatter-selector-222|en-NZ|\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"|different-parser-selector-222|color: white|email-address||Number\"\n"
        );
    }

    @Test
    public void testSemiColonStringList() {
        this.semiColonStringListAndCheck(
            this.createSet(),
            "\"A1;;AUD;test-currency-exchange-rater-111;\"\"\"\"\"\"am;pm\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan.;Feb.;Mar.;Apr.;May;Jun.;Jul.;Aug.;Sep.;Oct.;Nov.;Dec.\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun.;Mon.;Tue.;Wed.;Thu.;Fri.;Sat.\"\"\"\"\"\";\"\"-;+;0;$;.;e;,;∞;.;NaN;%;‰\"\";formatter-selector-111;en-AU;\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\";parser-selector-111;color: black;absolute-url;;Text\"\n" +
                "\"B2;;NZD;test-different-currency-exchange-rater-222;\"\"\"\"\"\"AM;PM\"\"\"\";\"\"\"\"January;February;March;April;May;June;July;August;September;October;November;December\"\"\"\";\"\"\"\"Jan;Feb;Mar;Apr;May;Jun;Jul;Aug;Sep;Oct;Nov;Dec\"\"\"\";\"\"\"\"Sunday;Monday;Tuesday;Wednesday;Thursday;Friday;Saturday\"\"\"\";\"\"\"\"Sun;Mon;Tue;Wed;Thu;Fri;Sat\"\"\"\"\"\";\"\"-;+;0;$;.;E;,;∞;.;NaN;%;‰\"\";different-formatter-selector-222;en-NZ;\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\";different-parser-selector-222;color: white;email-address;;Number\"\n"
        );
    }

    @Test
    public void testTsvStringList() {
        this.tsvStringListAndCheck(
            this.createSet(),
            "\"A1\t\tAUD\ttest-currency-exchange-rater-111\t\"\"\"\"\"\"am\tpm\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan.\tFeb.\tMar.\tApr.\tMay\tJun.\tJul.\tAug.\tSep.\tOct.\tNov.\tDec.\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun.\tMon.\tTue.\tWed.\tThu.\tFri.\tSat.\"\"\"\"\"\"\t\"\"-\t+\t0\t$\t.\te\t,\t∞\t.\tNaN\t%\t‰\"\"\tformatter-selector-111\ten-AU\t\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*output*\"\"\"\"\n}\"\"\tparser-selector-111\tcolor: black\tabsolute-url\t\tText\"\n" +
                "\"B2\t\tNZD\ttest-different-currency-exchange-rater-222\t\"\"\"\"\"\"AM\tPM\"\"\"\"\t\"\"\"\"January\tFebruary\tMarch\tApril\tMay\tJune\tJuly\tAugust\tSeptember\tOctober\tNovember\tDecember\"\"\"\"\t\"\"\"\"Jan\tFeb\tMar\tApr\tMay\tJun\tJul\tAug\tSep\tOct\tNov\tDec\"\"\"\"\t\"\"\"\"Sunday\tMonday\tTuesday\tWednesday\tThursday\tFriday\tSaturday\"\"\"\"\t\"\"\"\"Sun\tMon\tTue\tWed\tThu\tFri\tSat\"\"\"\"\"\"\t\"\"-\t+\t0\t$\t.\tE\t,\t∞\t.\tNaN\t%\t‰\"\"\tdifferent-formatter-selector-222\ten-NZ\t\"\"{\n  \"\"\"\"type\"\"\"\": \"\"\"\"text\"\"\"\",\n  \"\"\"\"value\"\"\"\": \"\"\"\"*different-output*\"\"\"\"\n}\"\"\tdifferent-parser-selector-222\tcolor: white\temail-address\t\tNumber\"\n"
        );
    }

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
    public SpreadsheetCellSet createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return this.createObject();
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
            SpreadsheetCellSet.EMPTY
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
        final SpreadsheetCellSet spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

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
        final SpreadsheetCellSet spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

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
        final SpreadsheetCellSet spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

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
        final SpreadsheetCellSet spreadsheetCellList = this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList();

        this.fromDelimiterStringList(
            spreadsheetCellList.tsvStringList(),
            spreadsheetCellList
        );
    }

    private void fromDelimiterStringList(final DelimiterStringList<?> delimiterStringList,
                                         final SpreadsheetCellSet expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellSet.fromDelimiterStringList(delimiterStringList),
            delimiterStringList::toString
        );
    }
    
    // hashCode/equals...................................................................................................

    @Test
    public void testEqualsEmptySet() {
        this.checkEquals(
            SpreadsheetCellSet.EMPTY,
            Sets.empty()
        );
    }

    @Test
    public void testEqualsNonEmptySet() {
        final SpreadsheetCellSet spreadsheetCellSet = this.createSet();

        this.checkEquals(
            spreadsheetCellSet,
            new HashSet<>(spreadsheetCellSet)
        );
    }

    @Override
    public SpreadsheetCellSet createObject() {
        return this.createSet();
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellSet> type() {
        return SpreadsheetCellSet.class;
    }
}
