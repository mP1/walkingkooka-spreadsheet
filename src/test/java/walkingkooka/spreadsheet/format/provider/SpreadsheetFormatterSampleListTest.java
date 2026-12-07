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

package walkingkooka.spreadsheet.format.provider;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.ListTesting2;
import walkingkooka.collect.list.Lists;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;
import walkingkooka.tree.text.TextNode;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SpreadsheetFormatterSampleListTest implements ListTesting2<SpreadsheetFormatterSampleList, SpreadsheetFormatterSample>,
    PublicClassTesting<SpreadsheetFormatterSampleList>,
    ImmutableListTesting<SpreadsheetFormatterSampleList, SpreadsheetFormatterSample>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetFormatterSampleList, JsonNodeMarshallContext>, SpreadsheetFormatterSampleList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetFormatterSampleList, JsonNodeUnmarshallContext>, SpreadsheetFormatterSampleList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetFormatterSampleList, JsonNodeMarshallUnmarshallContext>,
    ThrowableTesting {

    private final static SpreadsheetFormatterSample SAMPLE1 = SpreadsheetFormatterSample.with(
        "label111",
        SpreadsheetFormatterSelector.parse("test-formatter-111"),
        TextNode.text("111")
    );

    private final static SpreadsheetFormatterSample SAMPLE2 = SpreadsheetFormatterSample.with(
        "label222",
        SpreadsheetFormatterSelector.parse("test-formatter-222"),
        TextNode.text("222")
    );

    private final static SpreadsheetFormatterSample SAMPLE3 = SpreadsheetFormatterSample.with(
        "label333",
        SpreadsheetFormatterSelector.parse("test-formatter-333"),
        TextNode.text("333")
    );

    private final static SpreadsheetFormatterSample SAMPLE4 = SpreadsheetFormatterSample.with(
        "label444",
        SpreadsheetFormatterSelector.parse("test-formatter-444"),
        TextNode.text("444")
    );

    private final static SpreadsheetFormatterSample SAMPLE5 = SpreadsheetFormatterSample.with(
        "label555",
        SpreadsheetFormatterSelector.parse("test-formatter-555"),
        TextNode.text("555")
    );
    
    @Test
    public void testGet() {
        this.getAndCheck(
            this.createList(),
            0, // index
            SAMPLE1 // expected
        );
    }

    @Test
    public void testGet2() {
        this.getAndCheck(
            this.createList(),
            1, // index
            SAMPLE2 // expected
        );
    }

    @Test
    public void testSetFails() {
        this.setFails(
            this.createList(),
            0, // index
            SAMPLE1 // expected
        );
    }

    @Test
    public void testRemoveIndexFails() {
        final SpreadsheetFormatterSampleList list = this.createList();

        this.removeIndexFails(
            list,
            0
        );
    }

    @Test
    public void testRemoveElementFails() {
        final SpreadsheetFormatterSampleList list = this.createList();

        this.removeFails(
            list,
            list.get(0)
        );
    }

    @Test
    public void testSetElementsDoesntDoubleWrap() {
        final SpreadsheetFormatterSampleList list = this.createList();
        assertSame(
            list,
            SpreadsheetFormatterSampleList.EMPTY.setElements(list)
        );
    }

    @Test
    public void testSetElementsIncludesNullFails() {
        final NullPointerException thrown = assertThrows(
            NullPointerException.class,
            () -> this.createList()
                .setElements(
                    Lists.of(
                        SAMPLE1,
                        SAMPLE2,
                        null
                    )
                )
        );
        this.getMessageAndCheck(
            thrown,
            "sample"
        );
    }

    // subList..........................................................................................................

    private final static List<SpreadsheetFormatterSample> ELEMENTS = Lists.of(
        SAMPLE1,
        SAMPLE2,
        SAMPLE3,
        SAMPLE4,
        SAMPLE5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            new SpreadsheetFormatterSampleList(ELEMENTS),
            0,
            2,
            new SpreadsheetFormatterSampleList(
                Lists.of(
                    SAMPLE1,
                    SAMPLE2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            new SpreadsheetFormatterSampleList(ELEMENTS),
            2,
            4,
            new SpreadsheetFormatterSampleList(
                Lists.of(
                    SAMPLE3,
                    SAMPLE4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            new SpreadsheetFormatterSampleList(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new SpreadsheetFormatterSampleList(
                Lists.of(
                    SAMPLE3,
                    SAMPLE4
                )
            )
        );
    }
    
    @Override
    public SpreadsheetFormatterSampleList createList() {
        return new SpreadsheetFormatterSampleList(
            Lists.of(
                SAMPLE1,
                SAMPLE2
            )
        );
    }

    // Json...........................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createList(),
            "[\n" +
                "  {\n" +
                "    \"label\": \"label111\",\n" +
                "    \"selector\": \"test-formatter-111\",\n" +
                "    \"value\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"111\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"label\": \"label222\",\n" +
                "    \"selector\": \"test-formatter-222\",\n" +
                "    \"value\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"222\"\n" +
                "    }\n" +
                "  }\n" +
                "]"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "[\n" +
                "  {\n" +
                "    \"label\": \"label111\",\n" +
                "    \"selector\": \"test-formatter-111\",\n" +
                "    \"value\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"111\"\n" +
                "    }\n" +
                "  },\n" +
                "  {\n" +
                "    \"label\": \"label222\",\n" +
                "    \"selector\": \"test-formatter-222\",\n" +
                "    \"value\": {\n" +
                "      \"type\": \"text\",\n" +
                "      \"value\": \"222\"\n" +
                "    }\n" +
                "  }\n" +
                "]",
            this.createList()
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetFormatterSampleList, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetFormatterSampleList spreadsheetFormatterSampleList,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetFormatterSampleList);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetFormatterSampleList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetFormatterSampleList::unmarshall;
    }

    @Override
    public SpreadsheetFormatterSampleList createJsonNodeMarshallingValue() {
        return this.createList();
    }

    @Override
    public Class<SpreadsheetFormatterSampleList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // firstOrEmpty.....................................................................................................

    @Test
    public void testFirstOrEmptyWhenEmpty() {
        this.firstOrEmptyAndCheck(
            SpreadsheetFormatterSampleList.EMPTY
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        this.firstOrEmptyAndCheck(
            this.createList(),
            SAMPLE1
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetFormatterSampleList> type() {
        return SpreadsheetFormatterSampleList.class;
    }
}
