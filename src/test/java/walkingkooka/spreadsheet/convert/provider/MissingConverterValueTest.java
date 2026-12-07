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

package walkingkooka.spreadsheet.convert.provider;

import org.junit.jupiter.api.Test;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.net.Url;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class MissingConverterValueTest implements PublicClassTesting<MissingConverterValue>,
    HashCodeEqualsDefinedTesting2<MissingConverterValue>,
    ToStringTesting,
    TreePrintableTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<MissingConverterValue, JsonNodeMarshallContext>, MissingConverterValue, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<MissingConverterValue, JsonNodeUnmarshallContext>, MissingConverterValue, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<MissingConverterValue, JsonNodeMarshallUnmarshallContext> {

    private final static Object VALUE = "Hello";

    private final static String TYPE = String.class.getName();

    private final static Optional<String> MESSAGE = Optional.of("Message123");

    @Test
    public void testWithNullTypeFails() {
        assertThrows(
            NullPointerException.class,
            () -> MissingConverterValue.with(
                VALUE,
                null,
                MESSAGE
            )
        );
    }

    @Test
    public void testWithEmptyTypeFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> MissingConverterValue.with(
                VALUE,
                "",
                MESSAGE
            )
        );
    }

    @Test
    public void testWithNullMessageFails() {
        assertThrows(
            NullPointerException.class,
            () -> MissingConverterValue.with(
                VALUE,
                TYPE,
                null
            )
        );
    }

    @Test
    public void testWith() {
        final MissingConverterValue missing = MissingConverterValue.with(
            VALUE,
            TYPE,
            MESSAGE
        );

        this.checkEquals(
            VALUE,
            missing.value(),
            "value"
        );
        this.checkEquals(
            TYPE,
            missing.type(),
            "type"
        );

        this.checkEquals(
            MESSAGE,
            missing.message(),
            "message"
        );
    }

    @Test
    public void testWithNullValue() {
        final MissingConverterValue missing = MissingConverterValue.with(
            null,
            TYPE,
            MESSAGE
        );

        this.checkEquals(
            null,
            missing.value(),
            "value"
        );
        this.checkEquals(
            TYPE,
            missing.type(),
            "type"
        );

        this.checkEquals(
            MESSAGE,
            missing.message(),
            "message"
        );
    }

    // hashcode/equals..................................................................................................

    @Test
    public void testEqualsDifferentValye() {
        this.checkNotEquals(
            MissingConverterValue.with(
                "different",
                TYPE,
                MESSAGE
            )
        );
    }

    @Test
    public void testEqualsDifferentValues() {
        this.checkNotEquals(
            MissingConverterValue.with(
                VALUE,
                Void.class.getName(),
                MESSAGE
            )
        );
    }

    @Test
    public void testEqualsDifferentMessage() {
        this.checkNotEquals(
            MissingConverterValue.with(
                VALUE,
                TYPE,
                Optional.of("different")
            )
        );
    }

    @Override
    public MissingConverterValue createObject() {
        return MissingConverterValue.with(
            VALUE,
            TYPE,
            MESSAGE
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToStringWithString() {
        this.toStringAndCheck(
            this.createObject(),
            "\"Hello\" java.lang.String \"Message123\""
        );
    }

    @Test
    public void testToStringWithCharacter() {
        this.toStringAndCheck(
            MissingConverterValue.with(
                'A',
                String.class.getName(),
                MissingConverterValue.NO_MESSAGE
            ),
            "'A' java.lang.String"
        );
    }

    @Test
    public void testToStringWithNumber() {
        this.toStringAndCheck(
            MissingConverterValue.with(
                123,
                String.class.getName(),
                MissingConverterValue.NO_MESSAGE
            ),
            "123 java.lang.String"
        );
    }

    // treePrintable....................................................................................................

    @Test
    public void testTreePrintableWithAbsoluteUrl() {
        this.treePrintAndCheck(
            MissingConverterValue.with(
                Url.parseAbsolute("https://www.example.com/123"),
                String.class.getName(),
                MissingConverterValue.NO_MESSAGE
            ),
            "MissingConverterValue\n" +
                "  value\n" +
                "    https://www.example.com/123\n" +
                "      walkingkooka.net.AbsoluteUrl\n" +
                "  type\n" +
                "    java.lang.String\n"
        );
    }

    @Test
    public void testTreePrintableWithString() {
        this.treePrintAndCheck(
            this.createObject(),
            "MissingConverterValue\n" +
                "  value\n" +
                "    \"Hello\"\n" +
                "      java.lang.String\n" +
                "  type\n" +
                "    java.lang.String\n" +
                "  message\n" +
                "    \"Message123\"\n"
        );
    }

    @Test
    public void testTreePrintableWithTreePrintable() {
        this.treePrintAndCheck(
            MissingConverterValue.with(
                new TreePrintable() {
                    @Override
                    public void printTree(final IndentingPrinter printer) {
                        printer.print("Hello");
                    }
                },
                String.class.getName(),
                MESSAGE
            ),
            "MissingConverterValue\n" +
                "  value\n" +
                "    Hello\n" +
                "      walkingkooka.spreadsheet.convert.provider.MissingConverterValueTest$1\n" +
                "  type\n" +
                "    java.lang.String\n" +
                "  message\n" +
                "    \"Message123\"\n"
        );
    }

    @Test
    public void testTreePrintableWithNullValueAndNoMessage() {
        this.treePrintAndCheck(
            MissingConverterValue.with(
                null,
                String.class.getName(),
                MissingConverterValue.NO_MESSAGE
            ),
            "MissingConverterValue\n" +
                "  value\n" +
                "    null\n" +
                "  type\n" +
                "    java.lang.String\n"
        );
    }

    @Test
    public void testTreePrintable() {
        this.treePrintAndCheck(
            MissingConverterValue.with(
                VALUE,
                String.class.getName(),
                MESSAGE
            ),
            "MissingConverterValue\n" +
                "  value\n" +
                "    \"Hello\"\n" +
                "      java.lang.String\n" +
                "  type\n" +
                "    java.lang.String\n" +
                "  message\n" +
                "    \"Message123\"\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshallWithNullValue() {
        this.marshallAndCheck(
            MissingConverterValue.with(
                null,
                Void.class.getName(),
                MissingConverterValue.NO_MESSAGE
            ),
            "{\n" +
                "  \"type\": \"java.lang.Void\"\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWithNonNullValue() {
        this.marshallAndCheck(
            MissingConverterValue.with(
                VALUE,
                Void.class.getName(),
                MissingConverterValue.NO_MESSAGE
            ),
            "{\n" +
                "  \"value\": \"Hello\",\n" +
                "  \"type\": \"java.lang.Void\"\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWithNonNullValue2() {
        this.marshallAndCheck(
            MissingConverterValue.with(
                Url.parse("https://example.com/123"),
                Void.class.getName(),
                MissingConverterValue.NO_MESSAGE
            ),
            "{\n" +
                "  \"value\": {\n" +
                "    \"type\": \"absolute-url\",\n" +
                "    \"value\": \"https://example.com/123\"\n" +
                "  },\n" +
                "  \"type\": \"java.lang.Void\"\n" +
                "}"
        );
    }

    @Test
    public void testMarshallWithValueAndMessage() {
        this.marshallAndCheck(
            MissingConverterValue.with(
                Url.parse("https://example.com/123"),
                Void.class.getName(),
                MESSAGE
            ),
            "{\n" +
                "  \"value\": {\n" +
                "    \"type\": \"absolute-url\",\n" +
                "    \"value\": \"https://example.com/123\"\n" +
                "  },\n" +
                "  \"type\": \"java.lang.Void\",\n" +
                "  \"message\": \"Message123\"\n" +
                "}"
        );
    }

    @Override
    public JsonNodeMarshaller<MissingConverterValue, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final MissingConverterValue missingConverterValue,
                final JsonNodeMarshallContext context) -> context.marshall(missingConverterValue);
    }

    @Override
    public JsonNodeUnmarshaller<MissingConverterValue, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return MissingConverterValue::unmarshall;
    }

    @Override
    public MissingConverterValue createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<MissingConverterValue> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<MissingConverterValue> type() {
        return MissingConverterValue.class;
    }
}
