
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

package walkingkooka.spreadsheet.value;

import org.junit.jupiter.api.Test;
import walkingkooka.HashCodeEqualsDefinedTesting2;
import walkingkooka.ToStringTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.reference.HasSpreadsheetReferenceTesting;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnOrRowReference;
import walkingkooka.spreadsheet.reference.SpreadsheetReferenceKind;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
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

import java.util.Optional;

public abstract class SpreadsheetColumnOrRowTestCase<T extends SpreadsheetColumnOrRow<R>,
    R extends SpreadsheetSelection & Comparable<R>>
    implements PublicClassTesting<T>,
    HashCodeEqualsDefinedTesting2<T>,
    HasSpreadsheetReferenceTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<T, JsonNodeMarshallContext>, T, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<T, JsonNodeUnmarshallContext>, T, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<T, JsonNodeMarshallUnmarshallContext>,
    ToStringTesting,
    TreePrintableTesting {

    final static boolean DIFFERENT_HIDDEN = true;

    SpreadsheetColumnOrRowTestCase() {
        super();
    }

    final void referenceAndCheck(final T columnOrRow,
                                 final R reference) {
        HasSpreadsheetReferenceTesting.super.referenceAndCheck(
            columnOrRow,
            reference
        );
        this.checkEquals(
            SpreadsheetReferenceKind.RELATIVE,
            ((SpreadsheetColumnOrRowReference) columnOrRow.reference())
                .referenceKind()
        );
        this.checkEquals(
            Optional.of(reference),
            columnOrRow.id(),
            "id"
        );
    }

    final void hiddenAndCheck(final T columnOrRow,
                              final boolean hidden) {
        this.checkEquals(
            hidden,
            columnOrRow.hidden(),
            "hidden"
        );
    }

    // JsonNodeMarshallerUnmarshallerTesting.......................................................................................

    @Test
    public final void testUnmarshallStringFails() {
        this.unmarshallFails(JsonNode.string("fails"));
    }

    @Override
    public final T createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public final Class<T> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public final JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // TreePrintable....................................................................................................

    @Test
    public final void testTreePrintable() {
        final T columnOrRow = this.createObject();

        this.treePrintAndCheck(
            columnOrRow,
            columnOrRow.reference().toString() + LINE_ENDING
        );
    }
}
