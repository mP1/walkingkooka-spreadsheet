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
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.map.MapTesting2;
import walkingkooka.collect.map.Maps;
import walkingkooka.net.HasUrlFragmentTesting;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallableTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public abstract class SpreadsheetCellReferenceToMapTestCase<M extends SpreadsheetCellReferenceToMap<V>, V> implements MapTesting2<M, SpreadsheetCellReference, V>,
    PublicClassTesting<M>,
    JsonNodeMarshallableTesting2<M, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<M, JsonNodeUnmarshallContext>, M, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<M, JsonNodeMarshallUnmarshallContext>,
    HasSpreadsheetMetadataTesting,
    HasSpreadsheetCellValueKindTesting,
    HasUrlFragmentTesting {

    final static SpreadsheetCellReference KEY1 = SpreadsheetCellReference.A1;

    final static SpreadsheetCellReference KEY2 = KEY1.addRow(1); // B1
    
    SpreadsheetCellReferenceToMapTestCase() {
        super();
    }

    @Test
    public final void testSetMapWithNullMapFails() {
        assertThrows(
            NullPointerException.class,
            () -> this.createMap()
                .setMap(null)
        );
    }

    @Test
    public final void testSetMapIncludesNullSpreadsheetCellFails() {
        final Map<SpreadsheetCellReference, V> map = SpreadsheetSelectionMaps.cell();
        map.put(KEY1, this.value1());
        map.put(KEY2, null);

        assertThrows(
            NullPointerException.class,
            () -> this.createMap()
                .setMap(map)
        );
    }

    @Test
    public final void testSetMapWithSpreadsheetCellReferenceToOutputMapDoesntWrap() {
        final M map = this.createMap();

        assertSame(
            map,
            this.createMap()
                .setMap(map)
        );
    }

    @Test
    public final void testSetMapWithMap() {
        final Map<SpreadsheetCellReference, V> map = Maps.of(
            KEY1,
            this.value1(),
            KEY2,
            this.value2()
        );

        this.checkEquals(
            this.createMap()
                .setMap(map),
            map
        );
    }
    
    @Test
    public final void testGetWithNonSpreadsheetCellReferenceFails() {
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
    public final void testSize() {
        this.sizeAndCheck(
            this.createMap(),
            2
        );
    }

    @Test
    public final void testGet() {
        this.getAndCheck(
            KEY1,
            this.value1()
        );
    }

    @Test
    public final void testGet2() {
        this.getAndCheck(
            KEY2,
            this.value2()
        );
    }

    @Test
    public final void testGetDifferentSpreadsheetCellReferenceKind() {
        final SpreadsheetCellReference reference = KEY1.toAbsolute();
        this.checkNotEquals(
            KEY1,
            reference
        );

        this.getAndCheck(
            this.createMap()
                .setMap(
                    Maps.of(
                        KEY1,
                        this.value1()
                    )
                ),
            reference,
            this.value1()
        );
    }

    @Test
    public final void testPutFails() {
        this.putFails(
            this.createMap(),
            KEY1,
            this.value2()
        );
    }

    @Test
    public final void testRemoveFails() {
        this.removeFails(
            this.createMap(),
            KEY1
        );
    }

    @Test
    public final void testIteratorRemoveFails() {
        final Iterator<Entry<SpreadsheetCellReference, V>> iterator = this.createMap()
            .entrySet()
            .iterator();
        iterator.next();

        assertThrows(
            UnsupportedOperationException.class,
            iterator::remove
        );
    }

    // Map..............................................................................................................

    @Override
    public final M createMap() {
        return this.createMap(
            Maps.of(
                KEY1,
                this.value1(),
                KEY2,
                this.value2()
            )
        );
    }

    abstract M createMap(final Map<SpreadsheetCellReference, V> map);

    abstract V value1();

    abstract V value2();

    // toDelimiterStringList............................................................................................

    final static SpreadsheetCellReference C3 = SpreadsheetSelection.parseCell("C3");
    final static SpreadsheetCellReference D3 = SpreadsheetSelection.parseCell("D3");
    final static SpreadsheetCellReference E3 = SpreadsheetSelection.parseCell("E3");
    final static SpreadsheetCellReference C4 = SpreadsheetSelection.parseCell("C4");
    final static SpreadsheetCellReference E4 = SpreadsheetSelection.parseCell("E4");
    final static SpreadsheetCellReference C7 = SpreadsheetSelection.parseCell("C7");
    final static SpreadsheetCellReference F7 = SpreadsheetSelection.parseCell("F7");

    final static SpreadsheetCellRangeReference RANGE = SpreadsheetSelection.parseCellRange("C3:F7");

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final Map<SpreadsheetCellReference, V> map,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final String expected) {
        this.toDelimiterStringListAndCheck(
            map,
            delimiterSeparatedValuesKind,
            delimiterSeparatedValuesKind.parse(expected)
        );
    }

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final Map<SpreadsheetCellReference, V> map,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final DSL expected) {
        this.toDelimiterStringListAndCheck(
            this.createMap(map),
            RANGE,
            delimiterSeparatedValuesKind,
            expected
        );
    }

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final M map,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final String expected) {
        this.toDelimiterStringListAndCheck(
            map,
            delimiterSeparatedValuesKind,
            delimiterSeparatedValuesKind.parse(expected)
        );
    }

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final M map,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final DSL expected) {
        this.toDelimiterStringListAndCheck(
            map,
            RANGE,
            delimiterSeparatedValuesKind,
            expected
        );
    }

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final Map<SpreadsheetCellReference, V> map,
                                                                                    final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final String expected) {
        this.toDelimiterStringListAndCheck(
            map,
            spreadsheetCellRangeReference,
            delimiterSeparatedValuesKind,
            delimiterSeparatedValuesKind.parse(expected)
        );
    }

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final Map<SpreadsheetCellReference, V> map,
                                                                                    final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final DSL expected) {
        this.toDelimiterStringListAndCheck(
            map,
            spreadsheetCellRangeReference,
            delimiterSeparatedValuesKind,
            expected
        );
    }

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final M map,
                                                                                    final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final String expected) {
        this.toDelimiterStringListAndCheck(
            map,
            spreadsheetCellRangeReference,
            delimiterSeparatedValuesKind,
            delimiterSeparatedValuesKind.parse(expected)
        );
    }

    final <DSL extends DelimiterStringList<DSL>> void toDelimiterStringListAndCheck(final M map,
                                                                                    final SpreadsheetCellRangeReference spreadsheetCellRangeReference,
                                                                                    final DelimiterSeparatedValuesKind<DSL> delimiterSeparatedValuesKind,
                                                                                    final DSL expected) {
        this.checkEquals(
            expected,
            map.toDelimiterStringList(
                spreadsheetCellRangeReference,
                delimiterSeparatedValuesKind
            ),
            () -> spreadsheetCellRangeReference + " " + delimiterSeparatedValuesKind
        );
    }

    // json.............................................................................................................

    @Override
    public final M createJsonNodeMarshallable() {
        return this.createJsonNodeMarshallingValue();
    }

    @Override
    public final M createJsonNodeMarshallingValue() {
        return this.createMap();
    }

    @Override
    public final Class<M> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public final JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public final void testSpreadsheetCellValueKindMapClassMatch() {
        final M map = this.createMap();
        final SpreadsheetCellValueKind kind = map.spreadsheetCellValueKind();

        this.checkNotEquals(
            null,
            kind
        );

        this.checkEquals(
            map.getClass()
                .getName(),
            kind.map(Maps.empty())
                .getClass()
                .getName()
        );
    }

    // toString.........................................................................................................

    @Test
    public final void testToString() {
        this.toStringAndCheck(
            this.createMap(),
            Maps.of(
                KEY1,
                this.value1(),
                KEY2,
                this.value2()
            ).toString()
        );
    }
}
