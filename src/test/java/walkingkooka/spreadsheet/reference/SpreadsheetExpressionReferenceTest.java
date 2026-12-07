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

package walkingkooka.spreadsheet.reference;

import org.junit.jupiter.api.Test;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.tree.expression.function.ExpressionFunctionParameterName;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

public final class SpreadsheetExpressionReferenceTest implements PublicClassTesting<SpreadsheetExpressionReference>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetExpressionReference, JsonNodeMarshallContext>, SpreadsheetExpressionReference, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetExpressionReference, JsonNodeUnmarshallContext>, SpreadsheetExpressionReference, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetExpressionReference, JsonNodeMarshallUnmarshallContext> {

    // testParameterName...............................................................................................

    @Test
    public void testTestParameterNameLabelEqualSameCase() {
        final String label = "Label123";

        this.testParameterNameAndCheck(
            SpreadsheetSelection.labelName(label),
            label,
            true
        );
    }

    @Test
    public void testTestParameterNameLabelEqualDifferentCase() {
        this.testParameterNameAndCheck(
            SpreadsheetSelection.labelName("Label123"),
            "LABEL123",
            true
        );
    }

    @Test
    public void testTestParameterNameLabelDifferent() {
        this.testParameterNameAndCheck(
            SpreadsheetSelection.labelName("Label123"),
            "different",
            false
        );
    }

    @Test
    public void testTestParameterNameCell() {
        this.testParameterNameAndCheck(
            SpreadsheetSelection.A1,
            "different",
            false
        );
    }

    @Test
    public void testTestParameterNameCellRange() {
        this.testParameterNameAndCheck(
            SpreadsheetSelection.parseCellRange("A1:B2"),
            "different",
            false
        );
    }

    private void testParameterNameAndCheck(final SpreadsheetExpressionReference expressionReference,
                                           final String parameterName,
                                           final boolean expected) {
        this.checkEquals(
            expected,
            expressionReference.testParameterName(
                ExpressionFunctionParameterName.with(parameterName)
            ),
            () -> expressionReference + " testParameterName(" + parameterName + ")"
        );
    }

    // unmarshall.....................................................................................................

    @Test
    public void testUnmarshallWithCellReference() {
        final String reference = "A1";
        this.checkEquals(
            SpreadsheetSelection.parseCell(reference),
            SpreadsheetExpressionReference.unmarshallExpressionReference(
                JsonNode.string(reference),
                JSON_NODE_UNMARSHALL_CONTEXT
            )
        );
    }

    @Test
    public void testUnmarshallWithLabel() {
        final String label = "label123";
        this.checkEquals(
            SpreadsheetSelection.labelName(label),
            SpreadsheetExpressionReference.unmarshallExpressionReference(
                JsonNode.string(label),
                JSON_NODE_UNMARSHALL_CONTEXT
            )
        );
    }

    @Test
    public void testMarshallUnmarshallCellReference() {
        this.marshallUnmarshallTwiceAndCheck(SpreadsheetSelection.A1);
    }

    @Test
    public void testMarshallUnmarshallLabel() {
        this.marshallUnmarshallTwiceAndCheck(SpreadsheetSelection.labelName("Label123"));
    }

    @Test
    public void testMarshallUnmarshallRange() {
        this.marshallUnmarshallTwiceAndCheck(SpreadsheetSelection.parseCellRange("B2:C3"));
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetExpressionReference, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetExpressionReference spreadsheetExpressionReference,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetExpressionReference);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetExpressionReference, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetExpressionReference::unmarshallExpressionReference;
    }

    @Override
    public SpreadsheetExpressionReference createJsonNodeMarshallingValue() {
        return SpreadsheetSelection.parseExpressionReference("A1");
    }

    @Override
    public Class<SpreadsheetExpressionReference> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // Class............................................................................................................

    @Override
    public Class<SpreadsheetExpressionReference> type() {
        return SpreadsheetExpressionReference.class;
    }
}
