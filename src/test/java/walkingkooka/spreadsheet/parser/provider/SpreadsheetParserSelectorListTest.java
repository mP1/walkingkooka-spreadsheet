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

package walkingkooka.spreadsheet.parser.provider;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.collect.list.StringList;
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

public final class SpreadsheetParserSelectorListTest implements ImmutableListTesting<SpreadsheetParserSelectorList, SpreadsheetParserSelector>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringListTesting2<SpreadsheetParserSelectorList>,
    HasOptionalSpreadsheetParserSelectorTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetParserSelectorList, JsonNodeMarshallContext>, SpreadsheetParserSelectorList, JsonNodeMarshallContext>,

    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetParserSelectorList, JsonNodeUnmarshallContext>, SpreadsheetParserSelectorList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetParserSelectorList, JsonNodeMarshallUnmarshallContext> {

    // fromStringLikeList................................................................................................

    @Test
    public void testFromStringLikeListWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetParserSelectorList.fromStringLikeList(null)
        );
    }

    @Test
    public void testFromStringLikeListWithEmpty() {
        this.fromStringLikeListAndCheck(
            CsvStringList.EMPTY,
            SpreadsheetParserSelectorList.EMPTY
        );
    }

    @Test
    public void testFromStringLikeListWithNotEmpty() {
        this.fromStringLikeListAndCheck(
            CsvStringList.EMPTY.concat(PARSER_SELECTOR.text())
                .concat(DIFFERENT_PARSER_SELECTOR.text()),
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(DIFFERENT_PARSER_SELECTOR)
        );
    }

    @Test
    public void testFromStringLikeListWithNotEmptyListIncludesNull() {
        this.fromStringLikeListAndCheck(
            StringList.EMPTY.concat(PARSER_SELECTOR.text())
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR.text()),
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR)
        );
    }

    @Test
    public void testFromStringLikeListWithNotEmptyListIncludesEmptyString() {
        this.fromStringLikeListAndCheck(
            StringList.EMPTY.concat(PARSER_SELECTOR.text())
                .concat("")
                .concat(DIFFERENT_PARSER_SELECTOR.text()),
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR)
        );
    }

    private void fromStringLikeListAndCheck(final StringLikeList stringLikeList,
                                            final SpreadsheetParserSelectorList expected) {
        this.checkEquals(
            expected,
            SpreadsheetParserSelectorList.fromStringLikeList(stringLikeList)
        );
    }

    // setElements......................................................................................................

    @Test
    public void testSetElementsWithDifferent() {
        this.setElementsAndCheck(
            new SpreadsheetParserSelectorList(
                Lists.of(PARSER_SELECTOR)
            ),
            Lists.of(DIFFERENT_PARSER_SELECTOR),
            new SpreadsheetParserSelectorList(
                Lists.of(DIFFERENT_PARSER_SELECTOR)
            )
        );
    }

    @Test
    public void testSetElementsWithDifferentEmpty() {
        this.setElementsAndCheck(
            new SpreadsheetParserSelectorList(
                Lists.of(PARSER_SELECTOR)
            ),
            Lists.empty(),
            SpreadsheetParserSelectorList.EMPTY
        );
    }

    @Test
    public void testSetElementsWithDifferentListIncludesNull() {
        final List<SpreadsheetParserSelector> list = Lists.of(
            null,
            DIFFERENT_PARSER_SELECTOR
        );
        this.setElementsAndCheck(
            new SpreadsheetParserSelectorList(
                Lists.of(PARSER_SELECTOR)
            ),
            list,
            new SpreadsheetParserSelectorList(list)
        );
    }

    @Override
    public SpreadsheetParserSelectorList createList() {
        return SpreadsheetParserSelectorList.EMPTY;
    }

    // HasCsvStringList.................................................................................................

    @Test
    public void testCsvStringListWithEmpty() {
        this.csvStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY,
            ""
        );
    }

    @Test
    public void testCsvStringListWithNotEmpty() {
        this.csvStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(DIFFERENT_PARSER_SELECTOR),
            "\"parser-selector-111\"\n" +
                "\"different-parser-selector-222\""
        );
    }

    @Test
    public void testCsvStringListWithNotEmptyListIncludesNull() {
        this.csvStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR),
            "\"parser-selector-111\"\n" +
                "\n" +
                "\"different-parser-selector-222\""
        );
    }

    // HasPipeStringList................................................................................................

    @Test
    public void testPipeStringListWithNotEmptyIncludesNull() {
        this.pipeStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR),
            "\"parser-selector-111\"\n" +
                "\n" +
                "\"different-parser-selector-222\""
        );
    }

    // HasSemiColonStringList...........................................................................................

    @Test
    public void testSemiColonStringListWithNotEmptyIncludesNull() {
        this.semiColonStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR),
            "\"parser-selector-111\"\n" +
                "\n" +
                "\"different-parser-selector-222\""
        );
    }
    
    // HasTsvStringList.................................................................................................

    @Test
    public void testTsvStringListWithEmpty() {
        this.tsvStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY,
            ""
        );
    }

    @Test
    public void testTsvStringListWithNotEmpty() {
        this.tsvStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(DIFFERENT_PARSER_SELECTOR),
            "\"parser-selector-111\"\n" +
                "\"different-parser-selector-222\""
        );
    }

    @Test
    public void testTsvStringListWithNotEmptyIncludesNull() {
        this.tsvStringListAndCheck(
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR),
            "\"parser-selector-111\"\n" +
                "\n" +
                "\"different-parser-selector-222\""
        );
    }

    @Override
    public SpreadsheetParserSelectorList createHasCsvStringListPipeStringListSemiColonStringListTsvStringList() {
        return this.createList();
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            SpreadsheetParserSelectorList.EMPTY.concat(PARSER_SELECTOR)
                .concat(null)
                .concat(DIFFERENT_PARSER_SELECTOR),
            "\"parser-selector-111,,different-parser-selector-222\""
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetParserSelectorList, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetParserSelectorList spreadsheetParserSelectorList,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetParserSelectorList);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetParserSelectorList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetParserSelectorList::unmarshall;
    }

    @Override
    public SpreadsheetParserSelectorList createJsonNodeMarshallingValue() {
        return this.createList();
    }

    @Override
    public Class<SpreadsheetParserSelectorList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetParserSelectorList> type() {
        return SpreadsheetParserSelectorList.class;
    }
}
