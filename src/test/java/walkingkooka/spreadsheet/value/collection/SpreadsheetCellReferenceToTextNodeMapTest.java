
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

package walkingkooka.spreadsheet.value.collection;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.map.MapTesting2;
import walkingkooka.collect.map.Maps;
import walkingkooka.net.HasUrlFragmentTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;
import walkingkooka.tree.text.TextNode;

import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellReferenceToTextNodeMapTest implements MapTesting2<SpreadsheetCellReferenceToTextNodeMap, SpreadsheetCellReference, Optional<TextNode>>,
    PublicClassTesting<SpreadsheetCellReferenceToTextNodeMap>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetCellReferenceToTextNodeMap, JsonNodeMarshallContext>, SpreadsheetCellReferenceToTextNodeMap, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetCellReferenceToTextNodeMap, JsonNodeUnmarshallContext>, SpreadsheetCellReferenceToTextNodeMap, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetCellReferenceToTextNodeMap, JsonNodeMarshallUnmarshallContext>,
    HasUrlFragmentTesting {

    private final static SpreadsheetCellReference KEY1 = SpreadsheetCellReference.A1;

    private final static Optional<TextNode> VALUE1 = Optional.of(
        TextNode.text("Hello")
    );

    private final static SpreadsheetCellReference KEY2 = SpreadsheetCellReference.parseCell("A2");

    private final static Optional<TextNode> VALUE2 = Optional.empty();

    private final static Map<SpreadsheetCellReference, Optional<TextNode>> MAP = Maps.of(
        KEY1,
        VALUE1,
        KEY2,
        VALUE2
    );

    @Test
    public void testWithNullMapFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellReferenceToTextNodeMap.with(null)
        );
    }

    @Test
    public void testWithIncludesNullSpreadsheetCellFails() {
        final Map<SpreadsheetCellReference, Optional<TextNode>> map = SpreadsheetSelectionMaps.cell();
        map.put(KEY1, VALUE1);
        map.put(KEY2, null);

        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellReferenceToTextNodeMap.with(map)
        );
    }

    @Test
    public void testWithSpreadsheetCellReferenceToOutputMapDoesntWrap() {
        final SpreadsheetCellReferenceToTextNodeMap map = this.createMap();

        assertSame(
            map,
            SpreadsheetCellReferenceToTextNodeMap.with(map)
        );
    }

    @Test
    public void testWithMap() {
        final SpreadsheetCellReferenceToTextNodeMap map = this.createMap();

        this.checkEquals(
            MAP,
            map
        );
    }

    @Test
    public void testGetWithNonSpreadsheetCellReferenceFails() {
        this.getAndCheckAbsent(
            KEY1.toString()
        );
    }

    @Test
    public void testGetWithUnknownSpreadsheetCellReferenceFails() {
        this.getAndCheckAbsent(
            SpreadsheetSelection.parseCell("Z99")
        );
    }

    @Test
    public void testSize() {
        this.sizeAndCheck(
            this.createMap(),
            MAP.size()
        );
    }

    @Test
    public void testGet() {
        this.getAndCheck(
            KEY1,
            VALUE1
        );
    }

    @Test
    public void testGet2() {
        this.getAndCheck(
            KEY2,
            VALUE2
        );
    }

    @Test
    public void testGetDifferentSpreadsheetCellReferenceKind() {
        final SpreadsheetCellReference reference = KEY1.toAbsolute();
        this.checkNotEquals(
            KEY1,
            reference
        );

        this.getAndCheck(
            reference,
            VALUE1
        );
    }

    @Test
    public void testPutFails() {
        this.putFails(
            this.createMap(),
            KEY1,
            VALUE1
        );
    }

    @Test
    public void testRemoveFails() {
        this.removeFails(
            this.createMap(),
            KEY1
        );
    }

    @Test
    public void testIteratorRemoveFails() {
        final Iterator<Map.Entry<SpreadsheetCellReference, Optional<TextNode>>> iterator = this.createMap()
            .entrySet()
            .iterator();
        iterator.next();

        assertThrows(
            UnsupportedOperationException.class,
            iterator::remove
        );
    }

    @Override
    public SpreadsheetCellReferenceToTextNodeMap createMap() {
        return SpreadsheetCellReferenceToTextNodeMap.with(MAP);
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            this.createMap(),
            MAP.toString()
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
            "{\n" +
                "  \"A1\": {\n" +
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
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
                "    \"type\": \"text\",\n" +
                "    \"value\": \"Hello\"\n" +
                "  },\n" +
                "  \"A2\": null\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetCellReferenceToTextNodeMap, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetCellReferenceToTextNodeMap map,
                final JsonNodeMarshallContext context) -> context.marshall(map);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToTextNodeMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToTextNodeMap::unmarshall;
    }

    @Override
    public SpreadsheetCellReferenceToTextNodeMap createJsonNodeMarshallingValue() {
        return this.createMap();
    }

    @Override
    public Class<SpreadsheetCellReferenceToTextNodeMap> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%7B%0A%20%20%20%20%22type%22:%20%22text%22,%0A%20%20%20%20%22value%22:%20%22Hello%22%0A%20%20%7D,%0A%20%20%22A2%22:%20null%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToTextNodeMap> type() {
        return SpreadsheetCellReferenceToTextNodeMap.class;
    }
}
