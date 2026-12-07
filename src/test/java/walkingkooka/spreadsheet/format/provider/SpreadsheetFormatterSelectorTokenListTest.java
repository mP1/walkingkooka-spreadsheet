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

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SpreadsheetFormatterSelectorTokenListTest implements ListTesting2<SpreadsheetFormatterSelectorTokenList, SpreadsheetFormatterSelectorToken>,
    PublicClassTesting<SpreadsheetFormatterSelectorTokenList>,
    ImmutableListTesting<SpreadsheetFormatterSelectorTokenList, SpreadsheetFormatterSelectorToken>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetFormatterSelectorTokenList, JsonNodeMarshallContext>, SpreadsheetFormatterSelectorTokenList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetFormatterSelectorTokenList, JsonNodeUnmarshallContext>, SpreadsheetFormatterSelectorTokenList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetFormatterSelectorTokenList, JsonNodeMarshallUnmarshallContext>,
    ThrowableTesting {

    private final static SpreadsheetFormatterSelectorToken TOKEN1 = SpreadsheetFormatterSelectorToken.with(
        "label111",
        "text111",
        Lists.of(
            SpreadsheetFormatterSelectorTokenAlternative.with(
                "alternative-label-111",
                "alternative-text-111"
            )
        )
    );

    private final static SpreadsheetFormatterSelectorToken TOKEN2 = SpreadsheetFormatterSelectorToken.with(
        "label222",
        "text222",
        SpreadsheetFormatterSelectorToken.NO_ALTERNATIVES
    );

    private final static SpreadsheetFormatterSelectorToken TOKEN3 = SpreadsheetFormatterSelectorToken.with(
        "label333",
        "text333",
        SpreadsheetFormatterSelectorToken.NO_ALTERNATIVES
    );

    private final static SpreadsheetFormatterSelectorToken TOKEN4 = SpreadsheetFormatterSelectorToken.with(
        "label444",
        "text444",
        SpreadsheetFormatterSelectorToken.NO_ALTERNATIVES
    );

    private final static SpreadsheetFormatterSelectorToken TOKEN5 = SpreadsheetFormatterSelectorToken.with(
        "label555",
        "text555",
        SpreadsheetFormatterSelectorToken.NO_ALTERNATIVES
    );

    @Test
    public void testGet() {
        this.getAndCheck(
            this.createList(),
            0, // index
            TOKEN1 // expected
        );
    }

    @Test
    public void testGet2() {
        this.getAndCheck(
            this.createList(),
            1, // index
            TOKEN2 // expected
        );
    }

    @Test
    public void testSetFails() {
        this.setFails(
            this.createList(),
            0, // index
            TOKEN1 // expected
        );
    }

    @Test
    public void testRemoveIndexFails() {
        final SpreadsheetFormatterSelectorTokenList list = this.createList();

        this.removeIndexFails(
            list,
            0
        );
    }

    @Test
    public void testRemoveElementFails() {
        final SpreadsheetFormatterSelectorTokenList list = this.createList();

        this.removeFails(
            list,
            list.get(0)
        );
    }

    @Test
    public void testSetElementsIncludesNullFails() {
        final NullPointerException thrown = assertThrows(
            NullPointerException.class,
            () -> this.createList()
                .setElements(
                    Lists.of(
                        TOKEN1,
                        null
                    )
                )
        );
        this.getMessageAndCheck(
            thrown,
            "Includes null token"
        );
    }

    // subList..........................................................................................................

    private final static List<SpreadsheetFormatterSelectorToken> ELEMENTS = Lists.of(
        TOKEN1,
        TOKEN2,
        TOKEN3,
        TOKEN4,
        TOKEN5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            new SpreadsheetFormatterSelectorTokenList(ELEMENTS),
            0,
            2,
            new SpreadsheetFormatterSelectorTokenList(
                Lists.of(
                    TOKEN1,
                    TOKEN2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            new SpreadsheetFormatterSelectorTokenList(ELEMENTS),
            2,
            4,
            new SpreadsheetFormatterSelectorTokenList(
                Lists.of(
                    TOKEN3,
                    TOKEN4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            new SpreadsheetFormatterSelectorTokenList(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new SpreadsheetFormatterSelectorTokenList(
                Lists.of(
                    TOKEN3,
                    TOKEN4
                )
            )
        );
    }

    @Test
    public void testSetElementsDoesntDoubleWrap() {
        final SpreadsheetFormatterSelectorTokenList list = this.createList();
        assertSame(
            list,
            list.setElements(list)
        );
    }

    @Override
    public SpreadsheetFormatterSelectorTokenList createList() {
        return new SpreadsheetFormatterSelectorTokenList(
            Lists.of(
                TOKEN1,
                TOKEN2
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
                "    \"text\": \"text111\",\n" +
                "    \"alternatives\": [\n" +
                "      {\n" +
                "        \"label\": \"alternative-label-111\",\n" +
                "        \"text\": \"alternative-text-111\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  {\n" +
                "    \"label\": \"label222\",\n" +
                "    \"text\": \"text222\"\n" +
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
                "    \"text\": \"text111\",\n" +
                "    \"alternatives\": [\n" +
                "      {\n" +
                "        \"label\": \"alternative-label-111\",\n" +
                "        \"text\": \"alternative-text-111\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  {\n" +
                "    \"label\": \"label222\",\n" +
                "    \"text\": \"text222\"\n" +
                "  }\n" +
                "]",
            this.createList()
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetFormatterSelectorTokenList, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetFormatterSelectorTokenList list,
                final JsonNodeMarshallContext context) -> context.marshall(list);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetFormatterSelectorTokenList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetFormatterSelectorTokenList::unmarshall;
    }

    @Override
    public SpreadsheetFormatterSelectorTokenList createJsonNodeMarshallingValue() {
        return this.createList();
    }

    @Override
    public Class<SpreadsheetFormatterSelectorTokenList> jsonNodeMarshallingValueType() {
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
            SpreadsheetFormatterSelectorTokenList.EMPTY
        );
    }

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        this.firstOrEmptyAndCheck(
            this.createList(),
            TOKEN1
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetFormatterSelectorTokenList> type() {
        return SpreadsheetFormatterSelectorTokenList.class;
    }
}
