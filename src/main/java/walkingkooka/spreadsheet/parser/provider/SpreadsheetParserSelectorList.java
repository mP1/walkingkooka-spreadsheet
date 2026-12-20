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

package walkingkooka.spreadsheet.parser.provider;

import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringLikeList;
import walkingkooka.spreadsheet.value.HasSpreadsheetCellValueKind;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.AbstractList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * A {@link List} that holds nullable {@link SpreadsheetParserSelector spreadsheetParserSelector}.
 */
public final class SpreadsheetParserSelectorList extends AbstractList<SpreadsheetParserSelector>
    implements ImmutableListDefaults<SpreadsheetParserSelectorList, SpreadsheetParserSelector>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    HasSpreadsheetCellValueKind {

    public static SpreadsheetParserSelectorList fromStringLikeList(final StringLikeList stringLikeList) {
        Objects.requireNonNull(stringLikeList, "stringLikeList");

        return EMPTY.setElements(
            stringLikeList.stream()
                .map(
                    (final String string) -> CharSequences.isNullOrEmpty(string) ?
                    null :
                    SpreadsheetParserSelector.parse(string)
                ).collect(Collectors.toList())
        );
    }

    public final static SpreadsheetParserSelectorList EMPTY = new SpreadsheetParserSelectorList(Lists.empty());

    // @VisibleForTesting
    SpreadsheetParserSelectorList(final List<SpreadsheetParserSelector> list) {
        super();
        this.list = list;
    }

    @Override
    public SpreadsheetParserSelector get(final int index) {
        return this.list.get(index);
    }

    @Override
    public int size() {
        return this.list.size();
    }

    @Override
    public SpreadsheetParserSelectorList setElements(final Collection<SpreadsheetParserSelector> elements) {
        return (SpreadsheetParserSelectorList)
            this.setElementsMaybeCreate(
                elements,
                (final Collection<SpreadsheetParserSelector> collection) -> collection instanceof SpreadsheetParserSelectorList,
                this::elementCheck,
                this::replaceSpreadsheetParserSelectors
            );
    }

    @Override
    public SpreadsheetParserSelectorList subList(final int from,
                                                 final int to) {
        return (SpreadsheetParserSelectorList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceSpreadsheetParserSelectors(
                    this.list.subList(
                        from,
                        to
                    )
                )
            );
    }

    private SpreadsheetParserSelectorList replaceSpreadsheetParserSelectors(final List<SpreadsheetParserSelector> spreadsheetParserSelectors) {
        return spreadsheetParserSelectors.isEmpty() ?
            EMPTY :
            new SpreadsheetParserSelectorList(spreadsheetParserSelectors);
    }

    @Override
    public void elementCheck(final SpreadsheetParserSelector spreadsheetParserSelector) {
        // allow null
    }

    private final List<SpreadsheetParserSelector> list;

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.stream()
                    .map(
                        (final SpreadsheetParserSelector selector) -> null == selector ?
                            "" :
                            selector.text()
                    ).collect(Collectors.toList())
            );
    }

    // json.............................................................................................................

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetParserSelectorList.class),
            SpreadsheetParserSelectorList::unmarshall,
            SpreadsheetParserSelectorList::marshall,
            SpreadsheetParserSelectorList.class
        );
    }

    private JsonNode marshall(final JsonNodeMarshallContext context) {
        return context.marshall(this.csvStringList());
    }

    static SpreadsheetParserSelectorList unmarshall(final JsonNode node,
                                                    final JsonNodeUnmarshallContext context) {
        return SpreadsheetParserSelectorList.fromStringLikeList(
            context.unmarshall(
                node,
                CsvStringList.class
            )
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.PARSER;
    }
}
