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

import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;

/**
 * An {@link walkingkooka.collect.list.ImmutableList} that may contain nullable {@link Object} and can any value type.
 */
public final class SpreadsheetCellValueList extends AbstractList<Object>
    implements ImmutableListDefaults<SpreadsheetCellValueList, Object>,
    HasSpreadsheetCellValueKind {

    /**
     * Empty singleton
     */
    public final static SpreadsheetCellValueList EMPTY = new SpreadsheetCellValueList(Lists.empty());

    // @VisibleForTesting
    SpreadsheetCellValueList(final List<Object> values) {
        super();
        this.values = values;
    }

    @Override
    public Object get(final int index) {
        return this.values.get(index);
    }

    @Override
    public int size() {
        return this.values.size();
    }

    private final List<Object> values;

    @Override
    public SpreadsheetCellValueList setElements(final Collection<Object> elements) {
        return (SpreadsheetCellValueList)
            this.setElementsMaybeCreate(
                elements,
                (final Collection<Object> maybe) -> maybe instanceof SpreadsheetCellValueList,
                this::elementCheck,
                this::replaceValues
            );
    }

    @Override
    public SpreadsheetCellValueList subList(final int from,
                                            final int to) {
        return (SpreadsheetCellValueList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceValues(
                    this.values.subList(
                        from,
                        to
                    )
                )
            );
    }

    private SpreadsheetCellValueList replaceValues(final List<Object> values) {
        return values.isEmpty() ?
            EMPTY :
            new SpreadsheetCellValueList(values);
    }

    @Override
    public void elementCheck(final Object value) {
        // allow nulls
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.VALUE;
    }

    // json.............................................................................................................

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellValueList.class),
            SpreadsheetCellValueList::unmarshall,
            SpreadsheetCellValueList::marshall,
            SpreadsheetCellValueList.class
        );
    }

    private JsonNode marshall(final JsonNodeMarshallContext context) {
        return context.marshallCollectionWithType(this);
    }

    static SpreadsheetCellValueList unmarshall(final JsonNode node,
                                               final JsonNodeUnmarshallContext context) {
        return EMPTY.setElements(
            context.unmarshallListWithType(node)
        );
    }
}
