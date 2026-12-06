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

package walkingkooka.spreadsheet.format;

import org.junit.jupiter.api.Test;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.collect.map.Maps;
import walkingkooka.color.Color;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.text.CharSequences;
import walkingkooka.text.HasTextTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;
import walkingkooka.tree.text.HasTextNodeTesting;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStylePropertyName;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetTextTest implements PublicClassTesting<SpreadsheetText>,
    HashCodeEqualsDefinedTesting2<SpreadsheetText>,
    HasTextTesting,
    HasTextNodeTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetText, JsonNodeMarshallContext>, SpreadsheetText, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<SpreadsheetText>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetText, JsonNodeMarshallUnmarshallContext>,
    ToStringTesting,
    TreePrintableTesting {

    private final static Optional<Color> COLOR = Optional.of(Color.BLACK);
    private final static String TEXT = "1/1/2000";

    // setColor..........................................................................................................

    @SuppressWarnings("OptionalAssignedToNull")
    @Test
    public void testSetColorNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createFormattedText()
                .setColor(null)
        );
    }

    @Test
    public void testSetColorSame() {
        final SpreadsheetText formatted = this.createFormattedText()
            .setColor(COLOR);
        assertSame(
            formatted,
            formatted.setColor(COLOR)
        );
    }

    @Test
    public void testSetColorDifferent() {
        final Optional<Color> differentColor = Optional.of(Color.fromRgb(123));
        final SpreadsheetText formatted = this.createFormattedText();
        final SpreadsheetText different = formatted.setColor(differentColor);
        assertNotSame(formatted, different);
        this.checkEquals(differentColor, different.color(), "color");
        this.textAndCheck(
            different,
            TEXT
        );
    }

    // HasTextNode......................................................................................................

    @Test
    public void testTextNodeWithoutColor() {
        final String text = "abc123";

        this.textNodeAndCheck(
            SpreadsheetText.EMPTY.setText(text),
            TextNode.text(text));
    }

    @Test
    public void testTextNodeWithColor() {
        final String text = "abc123";
        final Color color = Color.fromRgb(0x123456);

        this.textNodeAndCheck(
            SpreadsheetText.EMPTY.setText(text)
                .setColor(Optional.of(color)),
            TextNode.text(text)
                .setAttributes(
                    Maps.of(
                        TextStylePropertyName.COLOR,
                        color
                    )
                )
        );
    }

    // HashCodeEqualsDefined ..................................................................................................

    @Test
    public void testEqualsDifferentColor() {
        this.checkNotEquals(
            SpreadsheetText.EMPTY.setText(TEXT)
                .setColor(Optional.of(Color.WHITE))
        );
    }

    @Test
    public void testEqualsDifferentColor2() {
        this.checkNotEquals(
            SpreadsheetText.EMPTY.setText(TEXT)
        );
    }

    @Test
    public void testEqualsDifferentText() {
        this.checkNotEquals(
            SpreadsheetText.EMPTY.setText("different")
                .setColor(COLOR));
    }

    @Override
    public SpreadsheetText createObject() {
        return SpreadsheetText.EMPTY.setText(TEXT)
            .setColor(COLOR);
    }

    // toString ........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetText.EMPTY.setText(TEXT),
            CharSequences.quote(TEXT).toString()
        );
    }

    @SuppressWarnings("OptionalGetWithoutIsPresent")
    @Test
    public void testToStringWithColor() {
        this.toStringAndCheck(
            SpreadsheetText.EMPTY.setText(TEXT)
                .setColor(COLOR),
            COLOR.get() + " " + CharSequences.quote(TEXT)
        );
    }

    // factory..........................................................................................................

    private SpreadsheetText createFormattedText() {
        return SpreadsheetText.EMPTY.setText(TEXT);
    }

    // json ............................................................................................................

    @Test
    public void testUnmarshallTextOnly() {
        this.unmarshallAndCheck(
            "{ \"text\":  \"1/1/2000\"}",
            SpreadsheetText.EMPTY.setText(TEXT));
    }

    @Test
    public void testUnmarshallColorAndText() {
        this.unmarshallAndCheck(
            "{ \"color\": \"#000000\", \"text\":  \"1/1/2000\"}",
            SpreadsheetText.EMPTY.setText(TEXT).setColor(COLOR));
    }

    @Test
    public void testMarshallTextOnly() {
        this.marshallAndCheck(
            SpreadsheetText.EMPTY.setText(TEXT),
            "{ \"text\":  \"1/1/2000\"}"
        );
    }

    @Test
    public void testMarshallColorAndText() {
        this.marshallAndCheck(
            SpreadsheetText.EMPTY.setText(TEXT)
                .setColor(COLOR),
            "{ \"color\": \"black\", \"text\":  \"1/1/2000\"}"
        );
    }

    @Test
    public void testMarshallUnmarshall() {
        this.marshallUnmarshallTwiceAndCheck(
            SpreadsheetText.EMPTY.setText("text-abc-123")
                .setColor(Optional.of(Color.fromRgb(0x123456)))
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetText, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetText spreadsheetText,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetText);
    }

    @Override
    public SpreadsheetText unmarshall(final JsonNode from,
                                      final JsonNodeUnmarshallContext context) {
        return SpreadsheetText.unmarshall(from, context);
    }

    @Override
    public SpreadsheetText createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<SpreadsheetText> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrintEmptyText() {
        this.treePrintAndCheck(
            SpreadsheetText.EMPTY,
            "SpreadsheetText\n"
        );
    }

    @Test
    public void testTreePrintText() {
        this.treePrintAndCheck(
            SpreadsheetText.EMPTY.setText("hello123"),
            "SpreadsheetText\n" +
                "  hello123\n"
        );
    }

    @Test
    public void testTreePrintColorAndText() {
        this.treePrintAndCheck(
            SpreadsheetText.EMPTY.setText("hello123")
                .setColor(Optional.of(Color.fromRgb(12345678))),
            "SpreadsheetText\n" +
                "  #bc614e\n" +
                "    hello123\n"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetText> type() {
        return SpreadsheetText.class;
    }
}
