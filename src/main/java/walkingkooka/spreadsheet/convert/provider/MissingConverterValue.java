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

import walkingkooka.HasValue;
import walkingkooka.ToStringBuilder;
import walkingkooka.ToStringBuilderOption;
import walkingkooka.UsesToStringBuilder;
import walkingkooka.text.CharSequences;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonObject;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Objects;
import java.util.Optional;

/**
 * Captures an unsupported value and type, with type being the class name, because GWT doesnt support {@link Class} serialization.
 */
public final class MissingConverterValue implements HasValue<Object>,
    TreePrintable,
    UsesToStringBuilder {

    public final static Optional<String> NO_MESSAGE = Optional.empty();

    public static MissingConverterValue with(final Object value,
                                             final String type,
                                             final Optional<String> message) {
        return new MissingConverterValue(
            value,
            CharSequences.failIfNullOrEmpty(type, "type"),
            Objects.requireNonNull(message, "message")
        );
    }

    private MissingConverterValue(final Object value,
                                  final String type,
                                  final Optional<String> message) {
        this.value = value;
        this.type = type;
        this.message = message;
    }

    @Override
    public Object value() {
        return this.value;
    }

    private final Object value;

    public String type() {
        return this.type;
    }

    private final String type;

    public Optional<String> message() {
        return this.message;
    }

    private final Optional<String> message;

    // Object...........................................................................................................

    @Override
    public int hashCode() {
        return Objects.hash(
            this.value,
            this.type,
            this.message
        );
    }

    @Override
    public boolean equals(final Object other) {
        return this == other ||
            other instanceof MissingConverterValue && this.equals0((MissingConverterValue) other);
    }

    private boolean equals0(final MissingConverterValue other) {
        return Objects.equals(this.value, other.value) &&
            this.type.equals(other.type) &&
            this.message.equals(other.message);
    }

    @Override
    public String toString() {
        return ToStringBuilder.buildFrom(this);
    }

    // UsesToStringBuilder..............................................................................................

    @Override
    public void buildToString(final ToStringBuilder builder) {
        builder.value(this.value)
            .disable(ToStringBuilderOption.QUOTE)
            .value(this.type)
            .enable(ToStringBuilderOption.QUOTE)
            .value(this.message);
    }

    // TreePrintable....................................................................................................

    /**
     * <pre>
     * MissingConverterValue
     *   value
     *     https://www.example.com/123
     *       walkingkooka.net.AbsoluteUrl
     *   type
     *     java.lang.String
     *
     * MissingConverterValue
     *   value
     *     "Hello"
     *       java.lang.String
     *   type
     *     java.lang.String
     *   message
     *     "Message 123"
     * </pre>
     */
    @Override
    public void printTree(final IndentingPrinter printer) {
        printer.println(this.getClass().getSimpleName());
        printer.indent();
        {
            printer.println("value");
            printer.indent();
            {
                final Object value = this.value;

                if (value instanceof TreePrintable) {
                    ((TreePrintable) value).printTree(printer);
                    printer.lineStart();
                } else {
                    printer.println(
                        CharSequences.quoteIfChars(value)
                    );
                }

                if (null != value) {
                    printer.indent();
                    {
                        printer.println(
                            value.getClass()
                                .getName()
                        );
                    }
                    printer.outdent();
                }
            }
            printer.outdent();

            printer.println("type");
            printer.indent();
            {
                printer.println(this.type);
            }
            printer.outdent();

            final String message = this.message.orElse(null);
            if (null != message) {
                printer.println("message");
                printer.indent();
                {
                    printer.println(
                        CharSequences.quoteIfChars(message)
                    );
                }
                printer.outdent();
            }
        }
        printer.outdent();
    }

    // json.............................................................................................................

    static MissingConverterValue unmarshall(final JsonNode jsonNode,
                                            final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        Object value = null;
        String type = null;
        String message = null;

        for (JsonNode child : jsonNode.objectOrFail().children()) {
            final JsonPropertyName name = child.name();
            switch (name.value()) {
                case VALUE_PROPERTY_STRING:
                    value = context.unmarshallWithType(child);
                    break;
                case TYPE_PROPERTY_STRING:
                    type = context.unmarshall(
                        child,
                        String.class
                    );
                    break;
                case MESSAGE_PROPERTY_STRING:
                    message = context.unmarshall(
                        child,
                        String.class
                    );
                    break;
                default:
                    JsonNodeUnmarshallContext.unknownPropertyPresent(name, jsonNode);
                    break;
            }
        }

        return with(
            value,
            type,
            Optional.ofNullable(message)
        );
    }

    private JsonNode marshall(final JsonNodeMarshallContext context) {
        JsonObject object = JsonNode.object();

        final Object value = this.value;
        if (null != value) {
            object = object.set(
                VALUE_PROPERTY,
                context.marshallWithType(value)
            );
        }

        object = object.set(
            TYPE_PROPERTY,
            context.marshall(this.type)
        );

        final String message = this.message.orElse(null);
        if (null != message) {
            object = object.set(
                MESSAGE_PROPERTY,
                context.marshall(message)
            );
        }

        return object;
    }

    private final static String VALUE_PROPERTY_STRING = "value";
    final static JsonPropertyName VALUE_PROPERTY = JsonPropertyName.with(VALUE_PROPERTY_STRING);

    private final static String TYPE_PROPERTY_STRING = "type";
    final static JsonPropertyName TYPE_PROPERTY = JsonPropertyName.with(TYPE_PROPERTY_STRING);

    private final static String MESSAGE_PROPERTY_STRING = "message";
    final static JsonPropertyName MESSAGE_PROPERTY = JsonPropertyName.with(MESSAGE_PROPERTY_STRING);

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(MissingConverterValue.class),
            MissingConverterValue::unmarshall,
            MissingConverterValue::marshall,
            MissingConverterValue.class
        );
    }
}
