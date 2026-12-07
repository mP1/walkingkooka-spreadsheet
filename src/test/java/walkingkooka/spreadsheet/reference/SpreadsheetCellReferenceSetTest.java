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
import walkingkooka.collect.set.ImmutableSortedSetTesting;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import static org.junit.jupiter.api.Assertions.assertSame;

public final class SpreadsheetCellReferenceSetTest implements ImmutableSortedSetTesting<SpreadsheetCellReferenceSet, SpreadsheetCellReference>,
    HasTextTesting,
    ParseStringTesting<SpreadsheetCellReferenceSet>,
    TreePrintableTesting,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetCellReferenceSet, JsonNodeMarshallContext>, SpreadsheetCellReferenceSet, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetCellReferenceSet, JsonNodeUnmarshallContext>, SpreadsheetCellReferenceSet, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetCellReferenceSet, JsonNodeMarshallUnmarshallContext> {

    @Test
    public void testDeleteBecomesEmpty() {
        final SpreadsheetCellReference reference = SpreadsheetSelection.A1;

        assertSame(
            SpreadsheetCellReferenceSet.EMPTY,
            SpreadsheetCellReferenceSet.EMPTY.concat(reference)
                .delete(reference)
        );
    }

    @Test
    public void testSetElementsWithSpreadsheetCellReferenceSet() {
        final SpreadsheetCellReferenceSet set = SpreadsheetCellReferenceSet.parse("A1,B2,C3");

        assertSame(
            set,
            SpreadsheetCellReferenceSet.parse("D4")
                .setElements(set)
        );
    }

    @Override
    public SpreadsheetCellReferenceSet createSet() {
        return SpreadsheetCellReferenceSet.EMPTY.setElements(
            SortedSets.of(
                SpreadsheetSelection.A1,
                SpreadsheetSelection.parseCell("$A$2")
            )
        );
    }

    // parseString......................................................................................................

    @Override
    public void testParseStringEmptyFails() {
        throw new UnsupportedOperationException();
    }

    @Test
    public void testParseInvalidCharacterFails() {
        this.parseStringInvalidCharacterFails(
            "AB?1, A2",
            '?'
        );
    }

    @Test
    public void testParseInvalidCharacterFails2() {
        this.parseStringInvalidCharacterFails(
            "AB1?3, A2",
            '?'
        );
    }

    @Test
    public void testParseInvalidCharacterSecondSpreadsheetCellReferenceFails() {
        this.parseStringInvalidCharacterFails(
            "A1, A?2",
            '?'
        );
    }

    @Test
    public void testParseEmpty() {
        assertSame(
            SpreadsheetCellReferenceSet.EMPTY,
            this.parseStringAndCheck(
                "",
                SpreadsheetCellReferenceSet.EMPTY
            )
        );
    }

    @Test
    public void testParseOnlySpaces() {
        assertSame(
            SpreadsheetCellReferenceSet.EMPTY,
            this.parseStringAndCheck(
                "   ",
                SpreadsheetCellReferenceSet.EMPTY
            )
        );
    }

    @Test
    public void testParse() {
        this.parseStringAndCheck(
            "A1,$A$2",
            this.createSet()
        );
    }

    @Test
    public void testParseWithExtraSpaces() {
        this.parseStringAndCheck(
            " A1 , $A$2 ",
            this.createSet()
        );
    }

    @Override
    public SpreadsheetCellReferenceSet parseString(final String text) {
        return SpreadsheetCellReferenceSet.parse(text);
    }

    // HasText..........................................................................................................

    @Test
    public void testText() {
        this.textAndCheck(
            this.createSet(),
            "A1,$A$2"
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createSet(),
            "A1\n" +
                "$A$2\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createJsonNodeMarshallingValue(),
            "\"A1,$A$2\""
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetCellReferenceSet, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetCellReferenceSet spreadsheetCellReferenceSet,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetCellReferenceSet);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceSet, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceSet::unmarshall;
    }

    @Override
    public SpreadsheetCellReferenceSet createJsonNodeMarshallingValue() {
        return this.createSet();
    }

    @Override
    public Class<SpreadsheetCellReferenceSet> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceSet> type() {
        return SpreadsheetCellReferenceSet.class;
    }
}