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
import walkingkooka.ToStringTesting;
import walkingkooka.compare.ComparableTesting2;
import walkingkooka.net.http.server.hateos.HateosResourceTesting2;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.text.printer.TreePrintableTesting;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetLabelMappingTest implements PublicClassTesting<SpreadsheetLabelMapping>,
    ComparableTesting2<SpreadsheetLabelMapping>,
    HateosResourceTesting2<SpreadsheetLabelMapping, SpreadsheetLabelName, JsonNodeMarshallUnmarshallContext>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetLabelMapping, JsonNodeMarshallContext>, SpreadsheetLabelMapping, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetLabelMapping, JsonNodeUnmarshallContext>, SpreadsheetLabelMapping, JsonNodeUnmarshallContext>,
    ThrowableTesting,
    TreePrintableTesting,
    ToStringTesting {

    private final static SpreadsheetLabelName LABEL = SpreadsheetSelection.labelName("label123");
    private final static SpreadsheetCellReference REFERENCE = SpreadsheetReferenceKind.ABSOLUTE.column(1)
        .setRow(SpreadsheetReferenceKind.RELATIVE.row(2));

    @Test
    public void testWithNullLabelFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetLabelMapping.with(
                null,
                REFERENCE
            )
        );
    }

    @Test
    public void testWithNullReferenceFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetLabelMapping.with(
                LABEL,
                null
            )
        );
    }

    @Test
    public void testWithReferenceSameAsLabelFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetLabelMapping.with(LABEL, LABEL)
        );
    }

    @Test
    public void testWith() {
        final SpreadsheetLabelMapping mapping = this.createObject();
        this.labelAndCheck(mapping, LABEL);
        this.referenceAndCheck(mapping, REFERENCE);
    }

    // setLabel.......................................................................................................

    @Test
    public void testSetLabelNullFails() {
        assertThrows(NullPointerException.class, () -> this.createObject().setLabel(null));
    }

    @Test
    public void testSetLabelSameAsReferenceFails() {
        final SpreadsheetLabelName different = SpreadsheetLabelName.with("different");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(LABEL, different);

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> mapping.setLabel(different)
        );
        this.getMessageAndCheck(
            thrown,
            "Label \"different\" and reference \"different\" must be different"
        );
    }

    @Test
    public void testSetLabelSame() {
        final SpreadsheetLabelMapping mapping = this.createObject();
        assertSame(mapping, mapping.setLabel(LABEL));
    }

    @Test
    public void testSetLabelDifferent() {
        final SpreadsheetLabelMapping mapping = this.createObject();
        final SpreadsheetLabelName differentLabel = SpreadsheetSelection.labelName("different");
        final SpreadsheetLabelMapping different = mapping.setLabel(differentLabel);

        assertNotSame(mapping, different);
        this.labelAndCheck(different, differentLabel);
        this.referenceAndCheck(different, REFERENCE);
    }

    // setReference.....................................................................................................

    @Test
    public void testSetReferenceWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createObject()
                .setReference(null)
        );
    }

    @Test
    public void testSetReferenceSameLabelFails() {
        final SpreadsheetLabelMapping mapping = this.createObject();
        assertSame(LABEL, mapping.label());

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> mapping.setReference(LABEL)
        );
        this.getMessageAndCheck(
            thrown,
            "Reference \"label123\" must be different to label \"label123\""
        );
    }

    @Test
    public void testSetReferenceSame() {
        final SpreadsheetLabelMapping mapping = this.createObject();
        assertSame(mapping, mapping.setReference(REFERENCE));
    }

    @Test
    public void testSetReferenceDifferent() {
        final SpreadsheetLabelMapping mapping = this.createObject();
        final SpreadsheetExpressionReference differentTarget = REFERENCE.setColumn(
            SpreadsheetReferenceKind.RELATIVE.lastColumn()
        );
        final SpreadsheetLabelMapping different = mapping.setReference(differentTarget);

        assertNotSame(mapping, different);
        this.labelAndCheck(different, LABEL);
        this.referenceAndCheck(different, differentTarget);
    }

    // JsonNodeMarshallerUnmarshallerTesting.......................................................................................

    @Test
    public void testUnmarshallEmptyObjectFails() {
        this.unmarshallFails(JsonNode.object());
    }

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createObject(),
            "{\n" +
                "  \"label\": \"label123\",\n" +
                "  \"reference\": \"$A2\"\n" +
                "}"
        );
    }

    @Test
    public void testMarshallUnmarshallCellReference() {
        this.marshallUnmarshall2(SpreadsheetSelection.A1);
    }

    @Test
    public void testMarshallUnmarshallLabelName() {
        this.marshallUnmarshall2(
            SpreadsheetLabelName.labelName("LABEL456")
        );
    }

    @Test
    public void testMarshallUnmarshallRange() {
        this.marshallUnmarshall2(
            SpreadsheetSelection.parseCellRange("A1:B2")
        );
    }

    private void marshallUnmarshall2(final SpreadsheetExpressionReference reference) {
        this.marshallUnmarshallTwiceAndCheck(
            SpreadsheetLabelName.with("Label234")
                .setLabelMappingReference(reference)
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetLabelMapping, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetLabelMapping spreadsheetLabelMapping,
                final JsonNodeMarshallContext context) -> context.marshall(spreadsheetLabelMapping);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetLabelMapping, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetLabelMapping::unmarshall;
    }

    @Override
    public SpreadsheetLabelMapping createJsonNodeMarshallingValue() {
        return this.createObject();
    }

    @Override
    public Class<SpreadsheetLabelMapping> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HateosResource...................................................................................................

    @Test
    public void testHateosLinkId() {
        final String text = "ABC12345678";
        this.hateosLinkIdAndCheck(SpreadsheetLabelMapping.with(SpreadsheetLabelName.with(text), SpreadsheetSelection.A1),
            text);
    }

    @Override
    public SpreadsheetLabelMapping createHateosResource() {
        return this.createObject();
    }

    // TreePrintableTesting.............................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createComparable(),
            "label123: $A2" + LINE_ENDING
        );
    }

    // equals...........................................................................................................

    @Test
    public void testEqualsDifferentLabel() {
        this.checkNotEquals(
            SpreadsheetLabelMapping.with(
                SpreadsheetSelection.labelName("different"),
                REFERENCE
            )
        );
    }

    @Test
    public void testEqualsDifferentReference() {
        this.checkNotEquals(
            SpreadsheetLabelMapping.with(
                LABEL,
                REFERENCE.setColumn(
                        SpreadsheetReferenceKind.ABSOLUTE.lastColumn()
                )
            )
        );
    }

    // compareTo........................................................................................................

    @Test
    public void testCompareToSameLabelsSameCase() {
        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");

        this.compareToAndCheckEquals(
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.A1
            ),
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.A1
            )
        );
    }

    @Test
    public void testCompareToSameLabelsDifferentCase() {
        this.compareToAndCheckEquals(
            SpreadsheetLabelMapping.with(
                SpreadsheetSelection.labelName("Label123"),
                SpreadsheetSelection.A1
            ),
            SpreadsheetLabelMapping.with(
                SpreadsheetSelection.labelName("LABEL123"),
                SpreadsheetSelection.A1
            )
        );
    }

    @Test
    public void testCompareToDifferentLabels() {
        this.compareToAndCheckLess(
            SpreadsheetLabelMapping.with(
                SpreadsheetSelection.labelName("Before"),
                SpreadsheetSelection.A1
            ),
            SpreadsheetLabelMapping.with(
                SpreadsheetSelection.labelName("ZZZ"),
                SpreadsheetSelection.A1
            )
        );
    }

    @Test
    public void testCompareToSameLabelsDifferentReference() {
        final SpreadsheetLabelName label = SpreadsheetLabelName.with("Label123");

        this.compareToAndCheckLess(
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.parseCell("a1")
            ),
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.parseCell("B2")
            )
        );
    }

    @Test
    public void testCompareToSameLabelsCaseIgnored() {
        final SpreadsheetLabelName label = SpreadsheetLabelName.with("Label123");

        this.compareToAndCheckLess(
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.parseCell("A1")
            ),
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.parseCell("B2")
            )
        );
    }

    @Test
    public void testCompareToSameLabelsKindIgnored() {
        final SpreadsheetLabelName label = SpreadsheetLabelName.with("Label123");

        this.compareToAndCheckLess(
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.parseCell("$A$1")
            ),
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.parseCell("$B$2")
            )
        );
    }

    @Test
    public void testCompareToSameLabelsKindIgnored2() {
        final SpreadsheetLabelName label = SpreadsheetLabelName.with("Label123");

        this.compareToAndCheckEquals(
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.parseCell("$A$1")
            ),
            SpreadsheetLabelMapping.with(
                label,
                SpreadsheetSelection.A1
            )
        );
    }

    @Override
    public SpreadsheetLabelMapping createComparable() {
        return SpreadsheetLabelMapping.with(
            LABEL,
            REFERENCE
        );
    }

    // toString...............................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            this.createObject(),
            LABEL + "=" + REFERENCE
        );
    }

    // helpers...............................................................................................

    private void labelAndCheck(final SpreadsheetLabelMapping mapping,
                               final SpreadsheetLabelName label) {
        this.checkEquals(
            label,
            mapping.label(),
            "label"
        );
    }

    private void referenceAndCheck(final SpreadsheetLabelMapping mapping,
                                   final SpreadsheetExpressionReference reference) {
        this.checkEquals(
            reference,
            mapping.reference(),
            "reference"
        );
    }

    // Class............................................................................................................

    @Override
    public Class<SpreadsheetLabelMapping> type() {
        return SpreadsheetLabelMapping.class;
    }
}
