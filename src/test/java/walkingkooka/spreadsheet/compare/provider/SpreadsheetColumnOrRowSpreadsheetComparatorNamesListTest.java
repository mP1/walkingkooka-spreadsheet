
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

package walkingkooka.spreadsheet.compare.provider;

import org.junit.jupiter.api.Test;
import walkingkooka.Cast;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.ListTesting2;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.set.Sets;
import walkingkooka.net.HasUrlFragmentTesting;
import walkingkooka.net.UrlFragment;
import walkingkooka.reflect.PublicClassTesting;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.spreadsheet.compare.SpreadsheetComparators;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.test.ParseStringTesting;
import walkingkooka.text.HasTextTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerTesting2;
import walkingkooka.tree.json.marshall.JsonNodeMarshallerUnmarshallerTesting;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallerTesting2;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetColumnOrRowSpreadsheetComparatorNamesListTest implements ListTesting2<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, SpreadsheetColumnOrRowSpreadsheetComparatorNames>,
    PublicClassTesting<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList>,
    HasTextTesting,
    HasUrlFragmentTesting,
    ImmutableListTesting<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, SpreadsheetColumnOrRowSpreadsheetComparatorNames>,
    JsonNodeMarshallerTesting2<JsonNodeMarshaller<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, JsonNodeMarshallContext>, SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, JsonNodeMarshallContext>,
    JsonNodeUnmarshallerTesting2<JsonNodeUnmarshaller<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, JsonNodeUnmarshallContext>, SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, JsonNodeUnmarshallContext>,
    JsonNodeMarshallerUnmarshallerTesting<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, JsonNodeMarshallUnmarshallContext>,
    ParseStringTesting<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList>,
    ThrowableTesting {

    @Test
    public void testWithNullFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(null)
        );
    }

    @Test
    public void testWithEmptyFails() {
        assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.empty()
            )
        );
    }

    @Test
    public void testWithColumnGivenRowFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("A"),
                        Lists.of(SpreadsheetComparatorName.TEXT)
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("12"),
                        Lists.of(SpreadsheetComparatorName.TEXT)
                    )
                )
            )
        );
        this.getMessageAndCheck(
            thrown,
            "Got Row 12 expected Column"
        );
    }

    @Test
    public void testWithRowGivenColumnFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("1"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("AB"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("CD"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
        this.getMessageAndCheck(
            thrown,
            "Got Column AB expected Row"
        );
    }

    @Test
    public void testWithDuplicateColumnFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("A"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("B"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("A"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
        this.getMessageAndCheck(
            thrown,
            "Duplicate column A"
        );
    }

    @Test
    public void testWithDuplicateColumnFails2() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("A"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("$A"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("B"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
        this.getMessageAndCheck(
            thrown,
            "Duplicate column $A"
        );
    }

    @Test
    public void testWithDuplicateRowFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("1"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("2"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("$1"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
        this.getMessageAndCheck(
            thrown,
            "Duplicate row $1"
        );
    }

    @Test
    public void testWithDuplicateRowFails2() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("1"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("$1"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("$1"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
        this.getMessageAndCheck(
            thrown,
            "Duplicate row $1"
        );
    }

    @Test
    public void testWithSpreadsheetColumnOrRowSpreadsheetComparatorNamesListDoesntWrap() {
        final SpreadsheetColumnOrRowSpreadsheetComparatorNamesList list = this.createList();
        assertSame(
            list,
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(list)
        );
    }

    @Test
    public void testGet() {
        this.getAndCheck(
            this.createList(),
            0, // index
            SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                SpreadsheetSelection.parseColumn("A"),
                Lists.of(
                    SpreadsheetComparators.text()
                        .name()
                )
            ) // expected
        );
    }

    @Test
    public void testSetFails() {
        this.setFails(
            this.createList(),
            0, // index
            SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                SpreadsheetSelection.parseColumn("A"),
                Lists.of(
                    SpreadsheetComparators.text()
                        .name()
                )
            ) // expected
        );
    }

    @Test
    public void testRemoveIndexFails() {
        final SpreadsheetColumnOrRowSpreadsheetComparatorNamesList list = this.createList();

        this.removeIndexFails(
            list,
            0
        );
    }

    @Test
    public void testRemoveElementFails() {
        final SpreadsheetColumnOrRowSpreadsheetComparatorNamesList list = this.createList();

        this.removeFails(
            list,
            list.get(0)
        );
    }

    @Test
    public void testSetElementsIncludesNullFails() {
        final NullPointerException thrown = assertThrows(
            NullPointerException.class,
            () -> this.createList()
                .setElements(
                    Lists.of(
                        SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                            SpreadsheetSelection.parseRow("1"),
                            Lists.of(
                                SpreadsheetComparatorName.TEXT
                            )
                        ),
                        null
                    )
                )
        );
        this.getMessageAndCheck(
            thrown,
            "Includes null names"
        );
    }

    // subList..........................................................................................................

    private final static SpreadsheetColumnOrRowSpreadsheetComparatorNames NAMES1 = SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
        SpreadsheetSelection.parseRow("1"),
        Lists.of(
            SpreadsheetComparatorName.TEXT
        )
    );

    private final static SpreadsheetColumnOrRowSpreadsheetComparatorNames NAMES2 = SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
        SpreadsheetSelection.parseRow("2"),
        Lists.of(
            SpreadsheetComparatorName.TEXT
        )
    );

    private final static SpreadsheetColumnOrRowSpreadsheetComparatorNames NAMES3 = SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
        SpreadsheetSelection.parseRow("3"),
        Lists.of(
            SpreadsheetComparatorName.TEXT
        )
    );

    private final static SpreadsheetColumnOrRowSpreadsheetComparatorNames NAMES4 = SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
        SpreadsheetSelection.parseRow("4"),
        Lists.of(
            SpreadsheetComparatorName.TEXT
        )
    );

    private final static SpreadsheetColumnOrRowSpreadsheetComparatorNames NAMES5 = SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
        SpreadsheetSelection.parseRow("5"),
        Lists.of(
            SpreadsheetComparatorName.TEXT
        )
    );
    
    private final static List<SpreadsheetColumnOrRowSpreadsheetComparatorNames> ELEMENTS = Lists.of(
        NAMES1,
        NAMES2,
        NAMES3,
        NAMES4,
        NAMES5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            new SpreadsheetColumnOrRowSpreadsheetComparatorNamesList(ELEMENTS),
            0,
            2,
            new SpreadsheetColumnOrRowSpreadsheetComparatorNamesList(
                Lists.of(
                    NAMES1,
                    NAMES2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            new SpreadsheetColumnOrRowSpreadsheetComparatorNamesList(ELEMENTS),
            2,
            4,
            new SpreadsheetColumnOrRowSpreadsheetComparatorNamesList(
                Lists.of(
                    NAMES3,
                    NAMES4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            new SpreadsheetColumnOrRowSpreadsheetComparatorNamesList(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new SpreadsheetColumnOrRowSpreadsheetComparatorNamesList(
                Lists.of(
                    NAMES3,
                    NAMES4
                )
            )
        );
    }

    @Override
    public SpreadsheetColumnOrRowSpreadsheetComparatorNamesList createList() {
        return Cast.to(
            SpreadsheetColumnOrRowSpreadsheetComparatorNames.parseList("A=text")
        );
    }

    // parse............................................................................................................

    @Test
    public void testParseInvalidColumnFails() {
        this.parseStringInvalidCharacterFails(
            "A!=text;B=text-case-insensitive",
            '!'
        );
    }

    @Test
    public void testParseInvalidSpreadsheetComparatorNameFails() {
        this.parseStringInvalidCharacterFails(
            "A=!text;B=text-case-insensitive",
            '!'
        );
    }

    @Test
    public void testParseInvalidSpreadsheetComparatorNameFails2() {
        this.parseStringInvalidCharacterFails(
            "A=text,!invalid;B=text-case-insensitive",
            '!'
        );
    }

    @Test
    public void testParseInvalidSecondColumnFails() {
        this.parseStringInvalidCharacterFails(
            "A=text;!B=text-case-insensitive",
            '!'
        );
    }

    @Test
    public void testParseInvalidSecondSpreadsheetComparatorNameFails() {
        this.parseStringInvalidCharacterFails(
            "A=good;B=!bad",
            '!'
        );
    }

    @Test
    public void testParseInvalidSecondSpreadsheetComparatorNameFails2() {
        this.parseStringInvalidCharacterFails(
            "A=text;B=good2,!bad2",
            '!'
        );
    }

    @Test
    public void testParseColumns() {
        this.parseStringAndCheck(
            "A=text;B=text-case-insensitive",
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("A"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("B"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testParseColumnsTrailingSeparator() {
        this.parseStringAndCheck(
            "A=text;B=text-case-insensitive;",
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("A"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("B"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
    }

    @Test
    public void testParseRows() {
        this.parseStringAndCheck(
            "1=text;23=text-case-insensitive",
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("1"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT
                        )
                    ),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseRow("23"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            )
        );
    }

    @Override
    public SpreadsheetColumnOrRowSpreadsheetComparatorNamesList parseString(final String text) {
        return SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse(text);
    }

    // HasText..........................................................................................................

    @Test
    public void testTextOne() {
        final String string = "A=day-of-month,month-of-year";

        this.textAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse(string),
            string
        );
    }

    @Test
    public void testTextMany() {
        final String string = "A=day-of-month,month-of-year;B=year;C=text";

        this.textAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse(string),
            string
        );
    }

    // HasUrlFragment...................................................................................................

    @Test
    public void testUrlFragmentOne() {
        final String string = "A=day-of-month,month-of-year,year";

        this.urlFragmentAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse(string),
            UrlFragment.with(string)
        );
    }

    @Test
    public void testUrlFragmentMany() {
        final String string = "A=day-of-month,month-of-year;B=year;C=text;D=year";

        this.urlFragmentAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse(string),
            UrlFragment.with(string)
        );
    }

    // names............................................................................................................

    @Test
    public void testNamesWithNoDuplicates() {
        this.namesAndCheck(
            "A=month-of-year;B=year",
            SpreadsheetComparatorName.MONTH_OF_YEAR,
            SpreadsheetComparatorName.YEAR);
    }

    @Test
    public void testNamesIncludesDuplicates() {
        this.namesAndCheck(
            "A=month-of-year,year;B=year",
            SpreadsheetComparatorName.MONTH_OF_YEAR,
            SpreadsheetComparatorName.YEAR
        );
    }

    @Test
    public void testNamesWithDuplicates() {
        this.namesAndCheck(
            "A=day-of-month,month-of-year,year;B=month-of-year,year;C=year",
            SpreadsheetComparatorName.DAY_OF_MONTH,
            SpreadsheetComparatorName.MONTH_OF_YEAR,
            SpreadsheetComparatorName.YEAR
        );
    }

    private void namesAndCheck(final String parse,
                               final SpreadsheetComparatorName... names) {
        this.namesAndCheck(
            parse,
            Sets.of(names)
        );
    }

    private void namesAndCheck(final String parse,
                               final Set<SpreadsheetComparatorName> names) {
        this.namesAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse(parse),
            names
        );
    }

    private void namesAndCheck(final SpreadsheetColumnOrRowSpreadsheetComparatorNamesList list,
                               final Set<SpreadsheetComparatorName> names) {
        this.checkEquals(
            names,
            list.names(),
            list::toString
        );
    }

    // Json...........................................................................................................

    @Test
    public void testMarshall() {
        this.marshallAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse("AB=text123"),
            "\"AB=text123\""
        );
    }

    @Test
    public void testMarshallDefault() {
        this.marshallAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse("AB=text123"),
            "\"AB=text123\""
        );
    }

    @Test
    public void testUnmarshall() {
        this.unmarshallAndCheck(
            "\"AB=text123,abc456\"",
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.parse("AB=text123,abc456")
                )
            )
        );
    }

    @Test
    public void testUnmarshall2() {
        this.unmarshallAndCheck(
            "\"AB=text123\"",
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.parse("AB=text123")
                )
            )
        );
    }


    @Test
    public void testUnmarshall3() {
        this.unmarshallAndCheck(
            "\"AB=text123,abc456;C=hello456\"",
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.parse("AB=text123,abc456"),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.parse("C=hello456")
                )
            )
        );
    }

    @Override
    public JsonNodeMarshaller<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, JsonNodeMarshallContext> createJsonNodeMarshaller() {
        return (final SpreadsheetColumnOrRowSpreadsheetComparatorNamesList list,
                final JsonNodeMarshallContext context) -> context.marshall(list);
    }

    @Override
    public JsonNodeUnmarshaller<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList, JsonNodeUnmarshallContext> createJsonNodeUnmarshaller() {
        return SpreadsheetColumnOrRowSpreadsheetComparatorNamesList::unmarshall;
    }

    @Override
    public SpreadsheetColumnOrRowSpreadsheetComparatorNamesList createJsonNodeMarshallingValue() {
        return Cast.to(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse("A=day-of-month;B=month-of-year;C=year")
        );
    }

    @Override
    public Class<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList> jsonNodeMarshallingValueType() {
        return this.type();
    }

    @Override
    public JsonNodeMarshallUnmarshallContext createContext() {
        return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT;
    }

    // firstOrEmpty.....................................................................................................

    @Test
    public void testFirstOrEmptyWhenNotEmpty() {
        final SpreadsheetColumnOrRowSpreadsheetComparatorNames first = SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
            SpreadsheetSelection.parseColumn("A"),
            Lists.of(
                SpreadsheetComparatorName.TEXT
            )
        );

        this.firstOrEmptyAndCheck(
            SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.with(
                Lists.of(
                    first,
                    SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
                        SpreadsheetSelection.parseColumn("B"),
                        Lists.of(
                            SpreadsheetComparatorName.TEXT_CASE_INSENSITIVE
                        )
                    )
                )
            ),
            first
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetColumnOrRowSpreadsheetComparatorNamesList> type() {
        return SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.class;
    }
}
