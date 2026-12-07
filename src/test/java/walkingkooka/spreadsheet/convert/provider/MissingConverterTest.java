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
import walkingkooka.collect.iterator.IteratorTesting;
import walkingkooka.collect.set.Sets;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.compare.ComparableTesting2;
import walkingkooka.convert.provider.ConverterName;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class MissingConverterTest implements PublicClassTesting<MissingConverter>,
    HashCodeEqualsDefinedTesting2<MissingConverter>,
    ComparableTesting2<MissingConverter>,
    IteratorTesting,
    ToStringTesting,
    TreePrintableTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<MissingConverter, JsonNodeMarshallContext>, MissingConverter, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<MissingConverter, JsonNodeUnmarshallContext>, MissingConverter, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<MissingConverter, JsonNodeMarshallUnmarshallContext> {

    private final static ConverterName NAME = ConverterName.BOOLEAN_TO_NUMBER;

    private final static Set<MissingConverterValue> VALUES = Sets.of(
        MissingConverterValue.with(
            "Hello",
            String.class.getName(),
            MissingConverterValue.NO_MESSAGE
        )
    );

    @Test
    public void testWithNullNameFails() {
        assertThrows(
            NullPointerException.class,
            () -> MissingConverter.with(
                null,
                VALUES
            )
        );
    }

    @Test
    public void testWithNullValuesFails() {
        assertThrows(
            NullPointerException.class,
            () -> MissingConverter.with(
                NAME,
                null
            )
        );
    }

    @Test
    public void testWith() {
        final MissingConverter missing = MissingConverter.with(
            NAME,
            VALUES
        );

        this.checkEquals(
            NAME,
            missing.name(),
            "name"
        );
        this.checkEquals(
            VALUES,
            missing.values(),
            "values"
        );
    }

    // hashcode/equals..................................................................................................

    @Test
    public void testEqualsDifferentName() {
        this.checkNotEquals(
            MissingConverter.with(
                ConverterName.with("different"),
                VALUES
            )
        );
    }

    @Test
    public void testEqualsDifferentValues() {
        this.checkNotEquals(
            MissingConverter.with(
                NAME,
                Sets.of(
                    MissingConverterValue.with(
                        "Different",
                        String.class.getName(),
                        MissingConverterValue.NO_MESSAGE
                    )
                )
            )
        );
    }

    @Override
    public MissingConverter createObject() {
        return MissingConverter.with(
            NAME,
            VALUES
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            this.createObject(),
            "boolean-to-number \"Hello\" java.lang.String"
        );
    }

    // Comparable.......................................................................................................

    @Test
    public void testComparableSort() {
        final MissingConverter apple = MissingConverter.with(
            ConverterName.with("apple"),
            VALUES
        );

        final MissingConverter banana = MissingConverter.with(
            ConverterName.with("banana"),
            VALUES
        );

        final MissingConverter carrot = MissingConverter.with(
            ConverterName.with("carrot"),
            VALUES
        );

        final Set<MissingConverter> treeSet = SortedSets.tree();
        treeSet.add(apple);
        treeSet.add(carrot);
        treeSet.add(banana);

        this.iterateAndCheck(
            treeSet.iterator(),
            apple,
            banana,
            carrot
        );
    }

    @Override
    public MissingConverter createComparable() {
        return this.createObject();
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrintable() {
        this.treePrintAndCheck(
            this.createComparable(),
            "MissingConverter\n" +
                "  boolean-to-number\n" +
                "    MissingConverterValue\n" +
                "      value\n" +
                "        \"Hello\"\n" +
                "          java.lang.String\n" +
                "      type\n" +
                "        java.lang.String\n"
        );
    }

    @Test
    public void testTreePrintableManyValues() {
        this.treePrintAndCheck(
            MissingConverter.with(
                NAME,
                Sets.of(
                    MissingConverterValue.with(
                        true,
                        Boolean.class.getName(),
                        MissingConverterValue.NO_MESSAGE
                    ),
                    MissingConverterValue.with(
                        1,
                        Integer.class.getName(),
                        MissingConverterValue.NO_MESSAGE
                    ),
                    MissingConverterValue.with(
                        LocalDate.of(
                            1999,
                            12,
                            31
                        ),
                        LocalDate.class.getName(),
                        Optional.of("Message 333")
                    )
                )
            ),
            "MissingConverter\n" +
                "  boolean-to-number\n" +
                "    MissingConverterValue\n" +
                "      value\n" +
                "        true\n" +
                "          java.lang.Boolean\n" +
                "      type\n" +
                "        java.lang.Boolean\n" +
                "    MissingConverterValue\n" +
                "      value\n" +
                "        1\n" +
                "          java.lang.Integer\n" +
                "      type\n" +
                "        java.lang.Integer\n" +
                "    MissingConverterValue\n" +
                "      value\n" +
                "        1999-12-31\n" +
                "          java.time.LocalDate\n" +
                "      type\n" +
                "        java.time.LocalDate\n" +
                "      message\n" +
                "        \"Message 333\"\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "{\n" +
                "  \"name\": \"boolean-to-number\",\n" +
                "  \"values\": [\n" +
                "    {\n" +
                "      \"value\": \"Hello\",\n" +
                "      \"type\": \"java.lang.String\"\n" +
                "    }\n" +
                "  ]\n" +
                "}"
        );
    }

    @Override
    public JsonNodeMarshaller<MissingConverter, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final MissingConverter missingConverter,
                final JsonNodeMarshallContext context) -> context.marshall(missingConverter);
    }

    @Override
    public JsonNodeUnmarshaller<MissingConverter, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return MissingConverter::unmarshall;
    }

    @Override
    public MissingConverter createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<MissingConverter> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<MissingConverter> type() {
        return MissingConverter.class;
    }
}
