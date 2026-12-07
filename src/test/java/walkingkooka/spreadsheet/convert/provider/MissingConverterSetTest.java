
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
import walkingkooka.collect.set.ImmutableSortedSetTesting;
import walkingkooka.collect.set.Sets;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.convert.provider.ConverterName;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertSame;

public final class MissingConverterSetTest implements ImmutableSortedSetTesting<MissingConverterSet, MissingConverter>,
    TreePrintableTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<MissingConverterSet, JsonNodeMarshallContext>, MissingConverterSet, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<MissingConverterSet, JsonNodeUnmarshallContext>, MissingConverterSet, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<MissingConverterSet, JsonNodeMarshallUnmarshallContext> {

    @Test
    public void testDeleteBecomesEmpty() {
        final MissingConverter missing = MissingConverter.with(
            ConverterName.BOOLEAN_TO_NUMBER,
            Sets.of(
                MissingConverterValue.with(
                    "Hello",
                    String.class.getName(),
                    MissingConverterValue.NO_MESSAGE
                )
            )
        );

        assertSame(
            MissingConverterSet.EMPTY,
            MissingConverterSet.EMPTY.setElements(
                SortedSets.of(missing)
            ).delete(missing)
        );
    }

    @Test
    public void testSetElementsWithMissingConverterSet() {
        final MissingConverterSet set = this.createSet();

        assertSame(
            set,
            set.setElements(
                new TreeSet<>(set)
            )
        );
    }

    @Override
    public MissingConverterSet createSet() {
        return MissingConverterSet.EMPTY.setElements(
            SortedSets.of(
                MissingConverter.with(
                    ConverterName.with("converter1"),
                    Sets.of(
                        MissingConverterValue.with(
                            "Hello1",
                            String.class.getName(),
                            MissingConverterValue.NO_MESSAGE
                        )
                    )
                ),
                MissingConverter.with(
                    ConverterName.with("converter2"),
                    Sets.of(
                        MissingConverterValue.with(
                            "Hello2",
                            String.class.getName(),
                            MissingConverterValue.NO_MESSAGE
                        )
                    )
                ),
                MissingConverter.with(
                    ConverterName.with("converter3"),
                    Sets.of(
                        MissingConverterValue.with(
                            "Hello2",
                            String.class.getName(),
                            MissingConverterValue.NO_MESSAGE
                        )
                    )
                )
            )
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createSet(),
            "MissingConverterSet\n" +
                "  MissingConverter\n" +
                "    converter1\n" +
                "      MissingConverterValue\n" +
                "        value\n" +
                "          \"Hello1\"\n" +
                "            java.lang.String\n" +
                "        type\n" +
                "          java.lang.String\n" +
                "  MissingConverter\n" +
                "    converter2\n" +
                "      MissingConverterValue\n" +
                "        value\n" +
                "          \"Hello2\"\n" +
                "            java.lang.String\n" +
                "        type\n" +
                "          java.lang.String\n" +
                "  MissingConverter\n" +
                "    converter3\n" +
                "      MissingConverterValue\n" +
                "        value\n" +
                "          \"Hello2\"\n" +
                "            java.lang.String\n" +
                "        type\n" +
                "          java.lang.String\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "[\n" +
                "  {\n" +
                "    \"name\": \"converter1\",\n" +
                "    \"values\": [\n" +
                "      {\n" +
                "        \"value\": \"Hello1\",\n" +
                "        \"type\": \"java.lang.String\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  {\n" +
                "    \"name\": \"converter2\",\n" +
                "    \"values\": [\n" +
                "      {\n" +
                "        \"value\": \"Hello2\",\n" +
                "        \"type\": \"java.lang.String\"\n" +
                "      }\n" +
                "    ]\n" +
                "  },\n" +
                "  {\n" +
                "    \"name\": \"converter3\",\n" +
                "    \"values\": [\n" +
                "      {\n" +
                "        \"value\": \"Hello2\",\n" +
                "        \"type\": \"java.lang.String\"\n" +
                "      }\n" +
                "    ]\n" +
                "  }\n" +
                "]"
        );
    }

    @Override
    public JsonNodeMarshaller<MissingConverterSet, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final MissingConverterSet missingConverterSet,
                final JsonNodeMarshallContext context) -> context.marshall(missingConverterSet);
    }

    @Override
    public JsonNodeUnmarshaller<MissingConverterSet, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return MissingConverterSet::unmarshall;
    }

    @Override
    public MissingConverterSet createJsonNodeMarshallingValue() {
        return this.createSet();
    }

    @Override
    public Class<MissingConverterSet> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<MissingConverterSet> type() {
        return MissingConverterSet.class;
    }
}