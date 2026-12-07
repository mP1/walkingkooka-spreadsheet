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

package walkingkooka.spreadsheet.engine;

import org.junit.jupiter.api.Test;
import walkingkooka.net.header.LinkRelation;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

public final class SpreadsheetEngineEvaluationTest implements PublicClassTesting<SpreadsheetEngineEvaluation>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetEngineEvaluation, JsonNodeMarshallContext>, SpreadsheetEngineEvaluation, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetEngineEvaluation, JsonNodeUnmarshallContext>, SpreadsheetEngineEvaluation, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetEngineEvaluation, JsonNodeMarshallUnmarshallContext>,
    ParseStringTesting<SpreadsheetEngineEvaluation> {

    // parse............................................................................................................

    @Test
    public void testParseWithComputeIfNecessary() {
        this.parseStringAndCheck(
            "compute-if-necessary",
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY
        );
    }

    @Test
    public void testParseWithForceRecompute() {
        this.parseStringAndCheck(
            "force-recompute",
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE
        );
    }

    @Override
    public SpreadsheetEngineEvaluation parseString(final String text) {
        return SpreadsheetEngineEvaluation.parse(text);
    }

    // JsonNodeMarshallerUnmarshallerTesting.......................................................................................

    @Test
    public void testUnmarshallStringUnknownFails() {
        this.unmarshallFails(JsonNode.string("123"));
    }

    @Test
    public void testMarshallUnmarshall() {
        this.marshallUnmarshallTwiceAndCheck(SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY);
    }

    @Test
    public void testMarshallUnmarshall2() {
        this.marshallUnmarshallTwiceAndCheck(SpreadsheetEngineEvaluation.SKIP_EVALUATE);
    }

    // HasLinkRelation..................................................................................................

    @Test
    public void testToLinkRelationClearValueErrorSkipEvaluate() {
        toLinkRelationAndCheck(SpreadsheetEngineEvaluation.CLEAR_VALUE_ERROR_SKIP_EVALUATE, "clear-value-error-skip-evaluate");
    }

    @Test
    public void testToLinkRelationComputeIfNecessary() {
        toLinkRelationAndCheck(SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY, "compute-if-necessary");
    }

    @Test
    public void testToLinkRelationSkipEvaluate() {
        toLinkRelationAndCheck(SpreadsheetEngineEvaluation.SKIP_EVALUATE, "skip-evaluate");
    }

    private void toLinkRelationAndCheck(final SpreadsheetEngineEvaluation evaluation,
                                        final String linkRelation) {
        this.checkEquals(LinkRelation.with(linkRelation),
            evaluation.toLinkRelation(),
            () -> evaluation + ".toLinkRelation");
    }

    // ClassTesting.....................................................................................................

    @Override
    public Class<SpreadsheetEngineEvaluation> type() {
        return SpreadsheetEngineEvaluation.class;
    }

    // json.............................................................................................................

    @Override
    public JsonNodeMarshaller<SpreadsheetEngineEvaluation, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetEngineEvaluation spreadsheetEngineEvaluation,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetEngineEvaluation);
    }

    @Override
    public SpreadsheetEngineEvaluation createJsonNodeMarshallingValue() {
        return SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY;
    }

    @Override
    public Class<SpreadsheetEngineEvaluation> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetEngineEvaluation, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetEngineEvaluation::unmarshall;
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }
}
