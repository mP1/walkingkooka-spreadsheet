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

package walkingkooka.spreadsheet.formula;

import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.DelimiterSeparatedValuesKind;
import walkingkooka.collect.list.DelimiterStringList;
import walkingkooka.collect.list.HasCsvStringListPipeStringListSemiColonStringListTsvStringList;
import walkingkooka.collect.list.ImmutableListDefaults;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.StringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.spreadsheet.value.HasSpreadsheetCellValueKind;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.text.HasText;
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
 * An {@link walkingkooka.collect.list.ImmutableList} that may contain nullable {@link SpreadsheetFormula}.
 * The returned {@link SpreadsheetFormula} will only have text all other properties will be absent.
 */
public final class SpreadsheetFormulaList extends AbstractList<SpreadsheetFormula>
    implements ImmutableListDefaults<SpreadsheetFormulaList, SpreadsheetFormula>,
    HasCsvStringListPipeStringListSemiColonStringListTsvStringList,
    HasSpreadsheetCellValueKind,
    HasText {

    /**
     * Empty singleton
     */
    public final static SpreadsheetFormulaList EMPTY = new SpreadsheetFormulaList(Lists.empty());

    public static SpreadsheetFormulaList fromCsvStringList(final CsvStringList csvStringList) {
        Objects.requireNonNull(csvStringList, "csvStringList");

        return fromDelimiterSeparatedValues(
            csvStringList,
            csvStringList.delimiterSeparatedValuesKind()
        );
    }

    public static SpreadsheetFormulaList fromTsvStringList(final TsvStringList tsvStringList) {
        Objects.requireNonNull(tsvStringList, "tsvStringList");

        return fromDelimiterSeparatedValues(
            tsvStringList,
            tsvStringList.delimiterSeparatedValuesKind()
        );
    }

    private static SpreadsheetFormulaList fromDelimiterSeparatedValues(final List<String> strings,
                                                                       final DelimiterSeparatedValuesKind<?> kind) {

        return new SpreadsheetFormulaList(
            strings.stream()
                .map(
                    (final String string) -> {
                        final String decoded;

                        if (string.isEmpty()) {
                            decoded = null;
                        } else {
                            decoded = kind.unescape(string);
                        }

                        return decoded;
                    }
                ).collect(Collectors.toList())
        );
    }

    // @VisibleForTesting
    SpreadsheetFormulaList(final List<String> formulas) {
        super();
        this.formulas = formulas;
    }

    @Override
    public SpreadsheetFormula get(final int index) {
        final String text = this.formulas.get(index);
        return null != text ?
            SpreadsheetFormula.EMPTY.setText(text) :
            null;
    }

    @Override
    public int size() {
        return this.formulas.size();
    }

    private final List<String> formulas;

    @Override
    public SpreadsheetFormulaList setElements(final Collection<SpreadsheetFormula> elements) {
        final SpreadsheetFormulaList spreadsheetFormulaList;

        if (elements instanceof SpreadsheetFormulaList) {
            spreadsheetFormulaList = (SpreadsheetFormulaList) elements;
        } else {
            Objects.requireNonNull(elements, "elements");

            final List<String> copy = Lists.array();
            for (final SpreadsheetFormula each : elements) {
                this.elementCheck(each);
                copy.add(
                    null != each ?
                        each.text() :
                        null
                );
            }

            spreadsheetFormulaList = this.formulas.equals(copy) ?
                this :
                new SpreadsheetFormulaList(copy);
        }

        return spreadsheetFormulaList;
    }

    @Override
    public SpreadsheetFormulaList subList(final int from,
                                          final int to) {
        return (SpreadsheetFormulaList)
            this.subListMaybeSame(
                from,
                to,
                () -> this.replaceSpreadsheetFormulas(
                    this.formulas.subList(
                        from,
                        to
                    )
                )
            );
    }

    private SpreadsheetFormulaList replaceSpreadsheetFormulas(final List<String> spreadsheetFormulas) {
        return spreadsheetFormulas.isEmpty() ?
            EMPTY :
            new SpreadsheetFormulaList(spreadsheetFormulas);
    }

    @Override
    public void elementCheck(final SpreadsheetFormula spreadsheetFormula) {
        // allow nulls
    }

    // HasCsvStringListPipeStringListSemiColonStringListTsvStringList...................................................

    /**
     * Note empty string values are encoded as an empty pair of double quotes, and null becomes an empty String. This is
     * necessary so that null and empty string have different representations.
     */
    @Override
    public <T extends DelimiterStringList<T>> T toDelimiterStringList(final DelimiterSeparatedValuesKind<T> delimiterSeparatedValuesKind) {
        Objects.requireNonNull(delimiterSeparatedValuesKind, "delimiterSeparatedValuesKind");

        return (T) delimiterSeparatedValuesKind.empty()
            .setElements(
                this.formulas.stream()
                    .map(
                        (final String string) ->
                            null == string ?
                                "" :
                                string.isEmpty() ?
                                    "\"\"" :
                                    DelimiterSeparatedValuesKind.COMMA.escape(string)
                    ).collect(Collectors.toList())
            );
    }

    // HasText..........................................................................................................

    @Override
    public String text() {
        return this.csvStringList()
            .text();
    }

    // json.............................................................................................................

    static SpreadsheetFormulaList unmarshall(final JsonNode node,
                                             final JsonNodeUnmarshallContext context) {
        return new SpreadsheetFormulaList(
            context.unmarshall(
                node,
                StringList.class
            )
        );
    }

    private JsonNode marshall(final JsonNodeMarshallContext context) {
        return context.marshall(this.formulas);
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetFormulaList.class),
            SpreadsheetFormulaList::unmarshall,
            SpreadsheetFormulaList::marshall,
            SpreadsheetFormulaList.class
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Override
    public SpreadsheetCellValueKind spreadsheetCellValueKind() {
        return SpreadsheetCellValueKind.FORMULA;
    }
}
