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

import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.currency.CurrencyLocaleContexts;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContexts;

import java.math.MathContext;
import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * An {@link walkingkooka.collect.list.ImmutableList} that may contain nullable {@link Object} and can any value type.
 */
public final class SpreadsheetCellValueList extends AbstractList<Object>
    implements ImmutableListDefaults<SpreadsheetCellValueList, Object>,
    HasSpreadsheetCellValueKind,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    JsonNodeMarshallable<JsonNodeMarshallContext> {

    public static SpreadsheetCellValueList fromStringLikeList(final StringLikeList stringLikeList) {
        Objects.requireNonNull(stringLikeList, "stringLikeList");

        return EMPTY.setElements(
            stringLikeList.stream()
                .map(SpreadsheetCellValueList::fromString)
                .collect(Collectors.toList())
        );
    }

    /**
     * Handles converting individual {@link String} including null / empty into {@link Object} value instance.
     * <br>
     * This exists primarily to support {@link SpreadsheetCell#fromDelimiterStringList}
     */
    public static Object fromString(final String string) {
        return CharSequences.isNullOrEmpty(string) ?
            null :
            JSON_NODE_UNMARSHALL_CONTEXT.unmarshallWithType(
                JsonNode.parse(string)
            );
    }

    private final static JsonNodeUnmarshallContext JSON_NODE_UNMARSHALL_CONTEXT = JsonNodeUnmarshallContexts.basic(
        ExpressionNumberKind.BIG_DECIMAL,
        (final String name) -> {
            throw new UnsupportedOperationException();
        }, // CanParseEnvironmentValueName
        CurrencyLocaleContexts.fake(), // CurrencyCodeLanguageTagContext
        MathContext.DECIMAL32
    );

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

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        SpreadsheetCellValueList::toDelimiterString
                    ).collect(Collectors.toList())
            );
    }

    /**
     * Handles converting individual nullable {@link Object} into a {@link String} which will appear within a
     * {@link DelimiterStringList}.
     * <br>
     * This exists mostly to assist {@link SpreadsheetCell#toDelimiterStringList(DelimiterSeparatedValuesKind)}.
     */
    public static String toDelimiterString(final Object value) {
        return null == value ?
            "" :
            JSON_NODE_MARSHALL_CONTEXT.marshallWithType(value)
                .toString();
    }

    private final static JsonNodeMarshallContext JSON_NODE_MARSHALL_CONTEXT = JsonNodeMarshallContexts.basic();

    // json.............................................................................................................

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCellValueList.class),
            SpreadsheetCellValueList::unmarshall,
            SpreadsheetCellValueList::marshall,
            SpreadsheetCellValueList.class
        );
    }

    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return context.marshallCollectionWithType(this);
    }

    static SpreadsheetCellValueList unmarshall(final JsonNode node,
                                               final JsonNodeUnmarshallContext context) {
        return EMPTY.setElements(
            context.unmarshallListWithType(node)
        );
    }
}
