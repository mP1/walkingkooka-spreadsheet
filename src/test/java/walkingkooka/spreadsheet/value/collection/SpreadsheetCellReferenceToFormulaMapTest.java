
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

package walkingkooka.spreadsheet.value.collection;

import org.junit.jupiter.api.Test;
import walkingkooka.collect.map.MapTesting2;
import walkingkooka.collect.map.Maps;
import walkingkooka.net.HasUrlFragmentTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Iterator;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetCellReferenceToFormulaMapTest implements MapTesting2<SpreadsheetCellReferenceToFormulaMap, SpreadsheetCellReference, SpreadsheetFormula>,
    PublicClassTesting<SpreadsheetCellReferenceToFormulaMap>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetCellReferenceToFormulaMap, JsonNodeMarshallContext>, SpreadsheetCellReferenceToFormulaMap, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetCellReferenceToFormulaMap, JsonNodeUnmarshallContext>, SpreadsheetCellReferenceToFormulaMap, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetCellReferenceToFormulaMap, JsonNodeMarshallUnmarshallContext>,
    HasUrlFragmentTesting {

    private final static SpreadsheetCellReference KEY1 = SpreadsheetCellReference.A1;

    private final static SpreadsheetFormula VALUE1 = SpreadsheetFormula.EMPTY.setText("=1+2");

    private final static SpreadsheetCellReference KEY2 = SpreadsheetCellReference.parseCell("A2");

    private final static SpreadsheetFormula VALUE2 = SpreadsheetFormula.EMPTY;

    private final static Map<SpreadsheetCellReference, SpreadsheetFormula> MAP = Maps.of(
        KEY1,
        VALUE1,
        KEY2,
        VALUE2
    );

    @Test
    public void testWithNullMapFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellReferenceToFormulaMap.with(null)
        );
    }

    @Test
    public void testWithIncludesNullSpreadsheetCellFails() {
        final Map<SpreadsheetCellReference, SpreadsheetFormula> map = SpreadsheetSelectionMaps.cell();
        map.put(KEY1, VALUE1);
        map.put(KEY2, null);

        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetCellReferenceToFormulaMap.with(map)
        );
    }

    @Test
    public void testWithSpreadsheetCellReferenceToFormulaTextMapDoesntWrap() {
        final SpreadsheetCellReferenceToFormulaMap map = this.createMap();

        assertSame(
            map,
            SpreadsheetCellReferenceToFormulaMap.with(map)
        );
    }

    @Test
    public void testWithMap() {
        final SpreadsheetCellReferenceToFormulaMap map = this.createMap();

        this.checkEquals(
            MAP,
            map
        );
    }

    @Test
    public void testWithMapAbsoluteReferenceMadeRelative() {
        this.checkEquals(
            SpreadsheetCellReferenceToFormulaMap.with(
                Maps.of(
                    KEY1.toAbsolute(),
                    VALUE1,
                    KEY2,
                    VALUE2
                )
            ),
            MAP
        );
    }

    @Test
    public void testGetWithNonSpreadsheetCellReferenceFails() {
        this.getAndCheckAbsent(
            KEY1.toString()
        );
    }

    @Test
    public void testGetWithUnknownSpreadsheetCellReferenceFails() {
        this.getAndCheckAbsent(
            SpreadsheetSelection.parseCell("Z99")
        );
    }

    @Test
    public void testSize() {
        this.sizeAndCheck(
            this.createMap(),
            MAP.size()
        );
    }

    @Test
    public void testGet() {
        this.getAndCheck(
            KEY1,
            VALUE1
        );
    }

    @Test
    public void testGet2() {
        this.getAndCheck(
            KEY2,
            VALUE2
        );
    }

    @Test
    public void testGetDifferentSpreadsheetCellReferenceKind() {
        final SpreadsheetCellReference reference = KEY1.toAbsolute();
        this.checkNotEquals(
            KEY1,
            reference
        );

        this.getAndCheck(
            reference,
            VALUE1
        );
    }

    @Test
    public void testPutFails() {
        this.putFails(
            this.createMap(),
            KEY1,
            VALUE1
        );
    }

    @Test
    public void testRemoveFails() {
        this.removeFails(
            this.createMap(),
            KEY1
        );
    }

    @Test
    public void testIteratorRemoveFails() {
        final Iterator<Map.Entry<SpreadsheetCellReference, SpreadsheetFormula>> iterator = this.createMap()
            .entrySet()
            .iterator();
        iterator.next();

        assertThrows(
            UnsupportedOperationException.class,
            iterator::remove
        );
    }

    @Override
    public SpreadsheetCellReferenceToFormulaMap createMap() {
        return SpreadsheetCellReferenceToFormulaMap.with(MAP);
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            this.createMap(),
            MAP.toString()
        );
    }

    // json.............................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            this.createMap(),
                "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"A2\": \"\"\n" +
                "}"
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "{\n" +
                "  \"A1\": \"=1+2\",\n" +
                "  \"A2\": \"\"\n" +
                "}",
            this.createMap()
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetCellReferenceToFormulaMap, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetCellReferenceToFormulaMap map,
                final JsonNodeMarshallContext context) -> context.marshall(map);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetCellReferenceToFormulaMap, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetCellReferenceToFormulaMap::unmarshall;
    }

    @Override
    public SpreadsheetCellReferenceToFormulaMap createJsonNodeMarshallingValue() {
        return this.createMap();
    }

    @Override
    public Class<SpreadsheetCellReferenceToFormulaMap> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragment() {
        this.urlFragmentAndCheck(
            this.createMap(),
            "%7B%0A%20%20%22A1%22:%20%22=1+2%22,%0A%20%20%22A2%22:%20%22%22%0A%7D"
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellReferenceToFormulaMap> type() {
        return SpreadsheetCellReferenceToFormulaMap.class;
    }
}
