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
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.collect.list.SemiColonStringList;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.collect.list.StringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.net.HasAbsoluteUrlTesting;
import walkingkooka.tree.expression.HasExpressionNumberKindTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellValueListTest implements ImmutableListTesting<SpreadsheetCellValueList, Object>,
    IteratorTesting,
    HasAbsoluteUrlTesting,
    HasExpressionNumberKindTesting,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<SpreadsheetCellValueList>,
    HasSpreadsheetCellValueKindTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetCellValueList, JsonNodeMarshallContext>, SpreadsheetCellValueList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetCellValueList, JsonNodeUnmarshallContext>, SpreadsheetCellValueList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetCellValueList, JsonNodeMarshallUnmarshallContext> {

    private final static Object VALUE1 = "ABC";

    private final static Object VALUE2 = EXPRESSION_NUMBER_KIND.create(222);

    private final static Object VALUE3 = LocalDate.of(2000, 3, 3);

    private final static Object VALUE4 = 444;

    private final static Object VALUE5 = 555.5;

    // get..............................................................................................................

    @Test
    public void testGet() {
        this.getAndCheck(
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE1,
                    VALUE2
                )
            ),
            0,
            VALUE1
        );
    }

    @Test
    public void testGetNull() {
        this.getAndCheck(
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE1,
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
            SpreadsheetCellValueList.EMPTY.setElements(
                Lists.of(
                    VALUE1,
                    VALUE2,
                    VALUE3,
                    VALUE4,
                    VALUE5
                )
            ).iterator(),
            VALUE1,
            VALUE2,
            VALUE3,
            VALUE4,
            VALUE5
        );
    }


    @Test
    public void testIteratorIncludesNull() {
        this.iterateAndCheck(
            SpreadsheetCellValueList.EMPTY.setElements(
                Lists.of(
                    VALUE1,
                    null,
                    VALUE3,
                    VALUE4,
                    VALUE5
                )
            ).iterator(),
            VALUE1,
            null,
            VALUE3,
            VALUE4,
            VALUE5
        );
    }

    // setElements......................................................................................................

    @Test
    public void testSetElementsWithListIncludesNull() {
        this.setElementsAndCheck(
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE1
                )
            ),
            Lists.of(
                VALUE2,
                null
            ),
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE2,
                    null
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferent() {
        this.setElementsAndCheck(
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE1
                )
            ),
            Lists.of(VALUE2),
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE2
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferentEmpty() {
        this.setElementsAndCheck(
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE1
                )
            ),
            Lists.empty(),
            SpreadsheetCellValueList.EMPTY
        );
    }

    // subList..........................................................................................................

    private final static List<Object> ELEMENTS = Lists.of(
        VALUE1,
        VALUE2,
        VALUE3,
        VALUE4,
        VALUE5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            SpreadsheetCellValueList.EMPTY.setElements(ELEMENTS),
            0,
            2,
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE1,
                    VALUE2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            SpreadsheetCellValueList.EMPTY.setElements(ELEMENTS),
            2,
            4,
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE3,
                    VALUE4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            SpreadsheetCellValueList.EMPTY.setElements(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new SpreadsheetCellValueList(
                Lists.of(
                    VALUE3,
                    VALUE4
                )
            )
        );
    }

    @Override
    public SpreadsheetCellValueList createList() {
        return SpreadsheetCellValueList.EMPTY;
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetCellValueList.EMPTY.setElements(ELEMENTS),
            "[ABC, 222, 2000-03-03, 444, 555.5]"
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKind() {
        this.spreadsheetCellValueKindAndCheck(
            SpreadsheetCellValueList.EMPTY.setElements(ELEMENTS),
            SpreadsheetCellValueKind.VALUE
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringListWithEmpty() {
        this.csvStringListAndCheck(
            SpreadsheetCellValueList.EMPTY,
            ""
        );
    }

    @Test
    public void testCsvStringListWithNotEmpty() {
        this.csvStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "ABC," +
                "," +
                "\"{\n  \"\"type\"\": \"\"local-date\"\",\n  \"\"value\"\": \"\"2000-03-03\"\"\n}\"," +
                "\"\""
        );
    }

    // HasPipeStringList................................................................................................

    @Test
    public void testPipeStringList() {
        this.pipeStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "ABC|" +
                "|" +
                "\"{\n  \"\"type\"\": \"\"local-date\"\",\n  \"\"value\"\": \"\"2000-03-03\"\"\n}\"|" +
                "\"\""
        );
    }

    // HasSemiColonStringList...........................................................................................

    @Test
    public void testSemiColonStringList() {
        this.semiColonStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "ABC;" +
                ";" +
                "\"{\n  \"\"type\"\": \"\"local-date\"\",\n  \"\"value\"\": \"\"2000-03-03\"\"\n}\";" +
                "\"\""
        );
    }

    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        this.tsvStringListAndCheck(
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList(),
            "ABC\t" +
                "\t" +
                "\"{\n  \"\"type\"\": \"\"local-date\"\",\n  \"\"value\"\": \"\"2000-03-03\"\"\n}\"\t" +
                "\"\""
        );
    }

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public SpreadsheetCellValueList createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return SpreadsheetCellValueList.EMPTY.concat(VALUE1)
            .concat(null)
            .concat(VALUE3)
            .concat("");
    }

    // toDelimiterString................................................................................................

    @Test
    public void testToDelimiterStringWithNull() {
        this.toDelimiterStringAndCheck(
            null,
            ""
        );
    }

    @Test
    public void testToDelimiterStringWithDouble() {
        this.toDelimiterStringAndCheck(
            12.5,
            "12.5"
        );
    }

    @Test
    public void testToDelimiterStringWithEmptyString() {
        this.toDelimiterStringAndCheck(
            "",
            "\"\""
        );
    }

    @Test
    public void testToDelimiterStringWithNonEmptyString() {
        this.toDelimiterStringAndCheck(
            "Hello",
            "\"Hello\""
        );
    }

    @Test
    public void testToDelimiterStringWithAbsoluteUrl() {
        this.toDelimiterStringAndCheck(
            ABSOLUTE_URL,
            "{\n" +
                "  \"type\": \"absolute-url\",\n" +
                "  \"value\": \"https://example.com\"\n" +
                "}"
        );
    }

    private void toDelimiterStringAndCheck(final Object value,
                                           final String expected) {
        this.checkEquals(
            SpreadsheetCellValueList.toDelimiterString(value),
            expected,
            () -> String.valueOf(value)
        );
    }

    // fromStringLikeList...............................................................................................

    @Test
    public void testFromStringLikeListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellValueList.fromStringLikeList(null)
        );
    }

    @Test
    public void testFromStringLikeListWithEmpty() {
        this.fromStringLikeList(
            StringList.EMPTY,
            SpreadsheetCellValueList.EMPTY
        );
    }

    @Test
    public void testFromStringLikeListWithCsvStringListNotEmpty() {
        this.fromStringLikeList(
            CsvStringList.parse(
                "\"\"\"ABC\"\"\"," +
                    "," +
                    "\"{\n" +
                    "  \"\"type\"\": \"\"local-date\"\",\n" +
                    "  \"\"value\"\": \"\"2000-03-03\"\"\n" +
                    "}\"," +
                    "\"\"\"\"\"\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromStringLikeListWithPipeStringList() {
        this.fromStringLikeList(
            PipeStringList.parse(
                "\"\"\"ABC\"\"\"|" +
                    "|" +
                    "\"{\n" +
                    "  \"\"type\"\": \"\"local-date\"\",\n" +
                    "  \"\"value\"\": \"\"2000-03-03\"\"\n" +
                    "}\"|" +
                    "\"\"\"\"\"\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromStringLikeListWithSemiColonStringList() {
        this.fromStringLikeList(
            SemiColonStringList.parse(
                "\"\"\"ABC\"\"\";" +
                    ";" +
                    "\"{\n" +
                    "  \"\"type\"\": \"\"local-date\"\",\n" +
                    "  \"\"value\"\": \"\"2000-03-03\"\"\n" +
                    "}\";" +
                    "\"\"\"\"\"\""

            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    @Test
    public void testFromStringLikeListWithTsvStringList() {
        this.fromStringLikeList(
            TsvStringList.parse(
                "\"\"\"ABC\"\"\"\t" +
                    "\t" +
                    "\"{\n" +
                    "  \"\"type\"\": \"\"local-date\"\",\n" +
                    "  \"\"value\"\": \"\"2000-03-03\"\"\n" +
                    "}\"\t" +
                    "\"\"\"\"\"\""
            ),
            this.createHasCsvStringListPipeStringListSemiColonStringListTsvStringList()
        );
    }

    private void fromStringLikeList(final StringLikeList strings,
                                    final SpreadsheetCellValueList expected) {
        this.checkEquals(
            expected,
            SpreadsheetCellValueList.fromStringLikeList(strings),
            strings::toString
        );
    }

    @Test
    public void testCsvStringListFromStringLikeList() {
        final CsvStringList csvStringList = CsvStringList.parse(
            "\"\"\"ABC\"\"\"," +
                "," +
                "\"{\n" +
                "  \"\"type\"\": \"\"local-date\"\",\n" +
                "  \"\"value\"\": \"\"2000-03-03\"\"\n" +
                "}\"," +
                "\"\"\"\"\"\""
        );

        this.csvStringListAndCheck(
            SpreadsheetCellValueList.fromStringLikeList(csvStringList),
            csvStringList
        );
    }

    @Test
    public void testPipeStringListFromStringLikeList() {
        final PipeStringList pipeStringList = PipeStringList.parse(
            "\"\"\"ABC\"\"\"|" +
                "|" +
                "\"{\n" +
                "  \"\"type\"\": \"\"local-date\"\",\n" +
                "  \"\"value\"\": \"\"2000-03-03\"\"\n" +
                "}\"|" +
                "\"\"\"\"\"\""
        );

        this.pipeStringListAndCheck(
            SpreadsheetCellValueList.fromStringLikeList(pipeStringList),
            pipeStringList
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "[\n" +
                "  \"ABC\",\n" +
                "  {\n" +
                "    \"type\": \"expression-number\",\n" +
                "    \"value\": \"222\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"type\": \"local-date\",\n" +
                "    \"value\": \"2000-03-03\"\n" +
                "  },\n" +
                "  {\n" +
                "    \"type\": \"int\",\n" +
                "    \"value\": 444\n" +
                "  },\n" +
                "  555.5" +
                "]"
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetCellValueList, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetCellValueList spreadsheetCellValueList,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetCellValueList);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellValueList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellValueList::unmarshall;
    }

    @Override
    public SpreadsheetCellValueList createJsonNodeMarshallingValue() {
        return SpreadsheetCellValueList.EMPTY.setElements(ELEMENTS);
    }

    @Override
    public Class<SpreadsheetCellValueList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellValueList> type() {
        return SpreadsheetCellValueList.class;
    }
}
