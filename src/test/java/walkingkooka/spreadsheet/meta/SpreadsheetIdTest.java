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

package walkingkooka.spreadsheet.meta;

import org.junit.jupiter.api.Test;
import walkingkooka.HasNotFoundTextTesting;
import walkingkooka.HasValueTesting;
import walkingkooka.ToStringTesting;
import walkingkooka.compare.ComparableTesting2;
import walkingkooka.net.HasUrlFragmentTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

public final class SpreadsheetIdTest implements PublicClassTesting<SpreadsheetId>,
    ComparableTesting2<SpreadsheetId>,
    HasNotFoundTextTesting,
    HasSpreadsheetIdTesting,
    HasTextTesting,
    HasUrlFragmentTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetId, JsonNodeMarshallContext>, SpreadsheetId, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetId, JsonNodeUnmarshallContext>, SpreadsheetId, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetId, JsonNodeMarshallUnmarshallContext>,
    ParseStringTesting<SpreadsheetId>,
    TreePrintableTesting,
    ToStringTesting,
    HasValueTesting {

    private final static Long VALUE = 123L;

    @Test
    public void testWith() {
        final SpreadsheetId id = SpreadsheetId.with(VALUE);
        this.valueAndCheck(
            id,
            VALUE
        );
        this.checkEquals(
            VALUE,
            id.id(),
            "id"
        );
    }

    // HasNotFoundText..................................................................................................

    @Test
    public void testNotFoundText() {
        this.notFoundTextAndCheck(
            SpreadsheetId.with(0x123456),
            "Spreadsheet \"123456\" not found"
        );
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            SpreadsheetId.with(0x123456),
            "123456"
        );
    }

    // HasText..........................................................................................................

    @Test
    public void testText() {
        this.textAndCheck(
            SpreadsheetId.with(0x123456),
            "123456"
        );
    }

    // ParseString......................................................................................................

    @Test
    public void testParseInvalidFails() {
        this.parseStringFails(
            "XYZ",
            IllegalArgumentException.class
        );
    }

    @Test
    public void testParse() {
        this.parseStringAndCheck(
            "1A",
            SpreadsheetId.with(0x1a)
        );
    }

    @Override
    public SpreadsheetId parseString(final String text) {
        return SpreadsheetId.parse(text);
    }

    // equals...........................................................................................................

    @Test
    public void testEqualsDifferentSpreadsheetId() {
        this.checkNotEquals(SpreadsheetId.with(999));
    }

    // Compare..........................................................................................................

    @Test
    public void testCompareLess() {
        this.compareToAndCheckLess(SpreadsheetId.with(VALUE * 2));
    }

    @Test
    public void testCompareArraySort() {
        final SpreadsheetId id1 = SpreadsheetId.with(1);
        final SpreadsheetId id2 = SpreadsheetId.with(2);
        final SpreadsheetId id3 = SpreadsheetId.with(3);

        this.compareToArraySortAndCheck(id3, id1, id2,
            id1, id2, id3);
    }

    @Override
    public SpreadsheetId createComparable() {
        return SpreadsheetId.with(VALUE);
    }

    // ToString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(SpreadsheetId.with(VALUE),
            Long.toHexString(VALUE));
    }

    // HasSpreadsheetId.................................................................................................

    @Test
    public void testSpreadsheetId() {
        final SpreadsheetId spreadsheetId = this.createObject();

        this.spreadsheetIdAndCheck(
            spreadsheetId,
            spreadsheetId
        );
    }

    // JsonNodeMarshallerUnmarshallerTesting.......................................................................................

    @Test
    public void testUnmarshallInvalidStringFails() {
        this.unmarshallFails(
            JsonNode.string("123xyz")
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            JsonNode.string("1f"),
            SpreadsheetId.with(0x1f)
        );
    }

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            SpreadsheetId.with(0x1f),
            JsonNode.string("1f")
        );
    }

    @Test
    public void testMarshallJsonNodeUnmarshallUnmarshall() {
        this.marshallUnmarshallTwiceAndCheck(SpreadsheetId.with(VALUE));
    }

    @Test
    public void testMarshallJsonNodeUnmarshallUnmarshall2() {
        this.marshallUnmarshallTwiceAndCheck(
            SpreadsheetId.with(0xabcd)
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetId, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetId spreadsheetId,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetId);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetId, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetId::unmarshall;
    }

    @Override
    public SpreadsheetId createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<SpreadsheetId> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // Class............................................................................................................

    @Override
    public Class<SpreadsheetId> type() {
        return SpreadsheetId.class;
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createObject(),
            "7b\n"
        );
    }
}
