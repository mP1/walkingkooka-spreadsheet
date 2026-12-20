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

package walkingkooka.spreadsheet.formula;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.iterator.IteratorTesting;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.spreadsheet.value.HasSpreadsheetCellValueKindTesting;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.text.HasTextTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetFormulaListTest implements ImmutableListTesting<SpreadsheetFormulaList, SpreadsheetFormula>,
    IteratorTesting,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<SpreadsheetFormulaList>,
    HasSpreadsheetCellValueKindTesting,
    HasTextTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetFormulaList, JsonNodeMarshallContext>, SpreadsheetFormulaList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetFormulaList, JsonNodeUnmarshallContext>, SpreadsheetFormulaList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetFormulaList, JsonNodeMarshallUnmarshallContext> {

    private final static SpreadsheetFormula SPREADSHEET_FORMULA1 = SpreadsheetFormula.EMPTY.setText("111");

    private final static SpreadsheetFormula SPREADSHEET_FORMULA2 = SpreadsheetFormula.EMPTY.setText("222");

    private final static SpreadsheetFormula SPREADSHEET_FORMULA3 = SpreadsheetFormula.EMPTY.setText("333");

    private final static SpreadsheetFormula SPREADSHEET_FORMULA4 = SpreadsheetFormula.EMPTY.setText("444");

    private final static SpreadsheetFormula SPREADSHEET_FORMULA5 = SpreadsheetFormula.EMPTY.setText("555");

    // get..............................................................................................................

    @Test
    public void testGet() {
        this.getAndCheck(
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA1.text(),
                    SPREADSHEET_FORMULA2.text()
                )
            ),
            0,
            SPREADSHEET_FORMULA1
        );
    }

    @Test
    public void testGetEmptyString() {
        this.getAndCheck(
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA1.text(),
                    ""
                )
            ),
            1,
            SpreadsheetFormula.EMPTY
        );
    }

    @Test
    public void testGetNull() {
        this.getAndCheck(
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA1.text(),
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
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    SPREADSHEET_FORMULA2,
                    SPREADSHEET_FORMULA3,
                    SPREADSHEET_FORMULA4,
                    SPREADSHEET_FORMULA5
                )
            ).iterator(),
            SPREADSHEET_FORMULA1,
            SPREADSHEET_FORMULA2,
            SPREADSHEET_FORMULA3,
            SPREADSHEET_FORMULA4,
            SPREADSHEET_FORMULA5
        );
    }


    @Test
    public void testIteratorIncludesNull() {
        this.iterateAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    null,
                    SPREADSHEET_FORMULA3,
                    SPREADSHEET_FORMULA4,
                    SPREADSHEET_FORMULA5
                )
            ).iterator(),
            SPREADSHEET_FORMULA1,
            null,
            SPREADSHEET_FORMULA3,
            SPREADSHEET_FORMULA4,
            SPREADSHEET_FORMULA5
        );
    }

    // setElements......................................................................................................

    @Test
    public void testSetElementsWithListIncludesNull() {
        this.setElementsAndCheck(
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA1.text()
                )
            ),
            Lists.of(
                SPREADSHEET_FORMULA2,
                null
            ),
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA2.text(),
                    null
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferent() {
        this.setElementsAndCheck(
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA1.text()
                )
            ),
            Lists.of(SPREADSHEET_FORMULA2),
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA2.text()
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferentEmpty() {
        this.setElementsAndCheck(
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA1.text()
                )
            ),
            Lists.empty(),
            SpreadsheetFormulaList.EMPTY
        );
    }

    // subList..........................................................................................................

    private final static List<SpreadsheetFormula> ELEMENTS = Lists.of(
        SPREADSHEET_FORMULA1,
        SPREADSHEET_FORMULA2,
        SPREADSHEET_FORMULA3,
        SPREADSHEET_FORMULA4,
        SPREADSHEET_FORMULA5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            0,
            2,
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA1.text(),
                    SPREADSHEET_FORMULA2.text()
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            2,
            4,
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA3.text(),
                    SPREADSHEET_FORMULA4.text()
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new SpreadsheetFormulaList(
                Lists.of(
                    SPREADSHEET_FORMULA3.text(),
                    SPREADSHEET_FORMULA4.text()
                )
            )
        );
    }

    @Override
    public SpreadsheetFormulaList createList() {
        return SpreadsheetFormulaList.EMPTY;
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            "[\"111\", \"222\", \"333\", \"444\", \"555\"]"
        );
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringList() {
        this.csvStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            "111,222,333,444,555"
        );
    }

    @Test
    public void testCsvStringListIncludesNull() {
        this.csvStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    null,
                    SPREADSHEET_FORMULA3
                )
            ),
            "111,,333"
        );
    }

    // HasPipeStringList................................................................................................

    @Test
    public void testPipeStringList() {
        this.pipeStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            "111|222|333|444|555"
        );
    }

    @Test
    public void testPipeStringListIncludesNull() {
        this.pipeStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    null,
                    SPREADSHEET_FORMULA3
                )
            ),
            "111||333"
        );
    }

    // HasSemiColonStringList...........................................................................................

    @Test
    public void testSemiColonStringList() {
        this.semiColonStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            "111;222;333;444;555"
        );
    }

    @Test
    public void testSemiColonStringListIncludesNull() {
        this.semiColonStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    null,
                    SPREADSHEET_FORMULA3
                )
            ),
            "111;;333"
        );
    }

    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringList() {
        this.tsvStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            "111\t222\t333\t444\t555"
        );
    }

    @Test
    public void testTsvStringListIncludesNull() {
        this.tsvStringListAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    null,
                    SPREADSHEET_FORMULA3
                )
            ),
            "111\t\t333"
        );
    }

    @Override
    public SpreadsheetFormulaList createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return this.createList();
    }

    // HasText..........................................................................................................

    @Test
    public void testText() {
        this.textAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS),
            "111,222,333,444,555"
        );
    }

    @Test
    public void testTextIncludesNull() {
        this.textAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    null,
                    SPREADSHEET_FORMULA3
                )
            ),
            "111,,333"
        );
    }

    @Test
    public void testTextIncludesEmptyString() {
        this.textAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    SpreadsheetFormula.EMPTY,
                    SPREADSHEET_FORMULA3
                )
            ),
            "111,\"\"\"\"\"\",333" // empty double quoted inside double quotes
        );
    }

    @Test
    public void testTextIncludesQuotedEmptyString() {
        this.textAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    SpreadsheetFormula.EMPTY.setText("\"\""),
                    SPREADSHEET_FORMULA3
                )
            ),
            "111,\"\"\"\"\"\"\"\"\"\"\"\"\"\",333"
        );
    }

    @Test
    public void testTextIncludesQuoted() {
        this.textAndCheck(
            SpreadsheetFormulaList.EMPTY.setElements(
                Lists.of(
                    SPREADSHEET_FORMULA1,
                    SpreadsheetFormula.EMPTY.setText("\"hello\""),
                    SPREADSHEET_FORMULA3
                )
            ),
            "111,\"\"\"\"\"\"\"hello\"\"\"\"\"\"\",333"
        );
    }

    // fromDelimiterStringList..........................................................................................

    @Test
    public void testFromDelimiterStringListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetFormulaList.fromDelimiterStringList(null)
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringListEmpty() {
        this.fromDelimiterStringList(
            CsvStringList.EMPTY,
            SpreadsheetFormulaList.EMPTY
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringList() {
        final SpreadsheetFormulaList spreadsheetFormulaList = SpreadsheetFormulaList.EMPTY.concat(SPREADSHEET_FORMULA1)
            .concat(SPREADSHEET_FORMULA2);

        this.fromDelimiterStringList(
            spreadsheetFormulaList.csvStringList(),
            spreadsheetFormulaList
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringListNotEmptyWithEmptyString() {
        final SpreadsheetFormulaList spreadsheetFormulaList = SpreadsheetFormulaList.EMPTY.concat(SPREADSHEET_FORMULA1)
            .concat(SpreadsheetFormula.EMPTY)
            .concat(SPREADSHEET_FORMULA2);

        this.fromDelimiterStringList(
            spreadsheetFormulaList.csvStringList(),
            spreadsheetFormulaList
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringListNotEmptyWithEmptyQuotedString() {
        final SpreadsheetFormulaList spreadsheetFormulaList = SpreadsheetFormulaList.EMPTY.concat(SPREADSHEET_FORMULA1)
            .concat(SpreadsheetFormula.EMPTY.setText("\"\""))
            .concat(SPREADSHEET_FORMULA2);

        this.fromDelimiterStringList(
            spreadsheetFormulaList.csvStringList(),
            spreadsheetFormulaList
        );
    }

    @Test
    public void testFromDelimiterStringListWithCsvStringListWithFormulaExpression() {
        final SpreadsheetFormulaList spreadsheetFormulaList = SpreadsheetFormulaList.EMPTY.concat(SPREADSHEET_FORMULA1)
            .concat(SpreadsheetFormula.EMPTY.setText("1+2+concat(\"hello\").concat(\"world\")"))
            .concat(SPREADSHEET_FORMULA2);

        this.fromDelimiterStringList(
            spreadsheetFormulaList.csvStringList(),
            spreadsheetFormulaList
        );
    }

    @Test
    public void testFromDelimiterStringListWithPipeStringListWithFormulaExpression() {
        final SpreadsheetFormulaList spreadsheetFormulaList = SpreadsheetFormulaList.EMPTY.concat(SPREADSHEET_FORMULA1)
            .concat(SpreadsheetFormula.EMPTY.setText("1+2+concat(\"hello\").concat(\"world\")"))
            .concat(SPREADSHEET_FORMULA2);

        this.fromDelimiterStringList(
            spreadsheetFormulaList.pipeStringList(),
            spreadsheetFormulaList
        );
    }

    @Test
    public void testFromDelimiterStringListWithSemiColonStringListWithFormulaExpression() {
        final SpreadsheetFormulaList spreadsheetFormulaList = SpreadsheetFormulaList.EMPTY.concat(SPREADSHEET_FORMULA1)
            .concat(SpreadsheetFormula.EMPTY.setText("1+2+concat(\"hello\").concat(\"world\")"))
            .concat(SPREADSHEET_FORMULA2);

        this.fromDelimiterStringList(
            spreadsheetFormulaList.semiColonStringList(),
            spreadsheetFormulaList
        );
    }

    @Test
    public void testFromDelimiterStringListWithTsvStringListWithFormulaExpression() {
        final SpreadsheetFormulaList spreadsheetFormulaList = SpreadsheetFormulaList.EMPTY.concat(SPREADSHEET_FORMULA1)
            .concat(SpreadsheetFormula.EMPTY.setText("1+2+concat(\"hello\").concat(\"world\")"))
            .concat(SPREADSHEET_FORMULA2);

        this.fromDelimiterStringList(
            spreadsheetFormulaList.tsvStringList(),
            spreadsheetFormulaList
        );
    }

    private void fromDelimiterStringList(final DelimiterStringList<?> delimiterStringList,
                                         final SpreadsheetFormulaList expected) {
        this.checkEquals(
            expected,
            SpreadsheetFormulaList.fromDelimiterStringList(delimiterStringList),
            delimiterStringList::toString
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "[\n" +
                "  \"111\",\n" +
                "  \"222\",\n" +
                "  \"333\",\n" +
                "  \"444\",\n" +
                "  \"555\",\n" +
                "  null,\n" +
                "  \"\"\n" +
                "]"
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetFormulaList, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetFormulaList spreadsheetFormulaList,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetFormulaList);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetFormulaList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetFormulaList::unmarshall;
    }

    @Override
    public SpreadsheetFormulaList createJsonNodeMarshallingValue() {
        return SpreadsheetFormulaList.EMPTY.setElements(ELEMENTS)
            .concat(null)
            .concat(SpreadsheetFormula.EMPTY);
    }

    @Override
    public Class<SpreadsheetFormulaList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKind() {
        this.spreadsheetCellValueKindAndCheck(
            this.createList(),
            SpreadsheetCellValueKind.FORMULA
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetFormulaList> type() {
        return SpreadsheetFormulaList.class;
    }
}
