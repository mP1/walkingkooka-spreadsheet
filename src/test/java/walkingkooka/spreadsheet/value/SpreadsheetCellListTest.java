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
import walkingkooka.collect.iterator.IteratorTesting;
import walkingkooka.collect.list.ImmutableListTesting;
import walkingkooka.collect.list.Lists;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;

import java.util.List;

public final class SpreadsheetCellListTest implements ImmutableListTesting<SpreadsheetCellList, SpreadsheetCell>,
    IteratorTesting,
    HasSpreadsheetCellTesting,
    HasSpreadsheetCellValueKindTesting {

    private final static SpreadsheetCell CELL1 = SPREADSHEET_CELL;

    private final static SpreadsheetCell CELL2 = DIFFERENT_SPREADSHEET_CELL;

    private final static SpreadsheetCell CELL3 = SpreadsheetSelection.parseCell("C3").setFormula(SpreadsheetFormula.EMPTY);

    private final static SpreadsheetCell CELL4 = SpreadsheetSelection.parseCell("D4").setFormula(SpreadsheetFormula.EMPTY);

    private final static SpreadsheetCell CELL5 = SpreadsheetSelection.parseCell("E5").setFormula(SpreadsheetFormula.EMPTY);

    // get..............................................................................................................

    @Test
    public void testGet() {
        this.getAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1,
                    CELL2
                )
            ),
            0,
            CELL1
        );
    }

    @Test
    public void testGetNull() {
        this.getAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1,
                    null
                )
            ),
            1,
            null
        );
    }

    // iterator.........................................................................................................

    @Test
    public void testIterator() {
        this.iterateAndCheck(
            SpreadsheetCellList.EMPTY.setElements(
                Lists.of(
                    CELL1,
                    CELL2,
                    CELL3,
                    CELL4,
                    CELL5
                )
            ).iterator(),
            CELL1,
            CELL2,
            CELL3,
            CELL4,
            CELL5
        );
    }


    @Test
    public void testIteratorIncludesNull() {
        this.iterateAndCheck(
            SpreadsheetCellList.EMPTY.setElements(
                Lists.of(
                    CELL1,
                    null,
                    CELL3,
                    CELL4,
                    CELL5
                )
            ).iterator(),
            CELL1,
            null,
            CELL3,
            CELL4,
            CELL5
        );
    }

    // setElements......................................................................................................

    @Test
    public void testSetElementsWithListIncludesNull() {
        this.setElementsAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1
                )
            ),
            Lists.of(
                CELL2,
                null
            ),
            new SpreadsheetCellList(
                Lists.of(
                    CELL2,
                    null
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferent() {
        this.setElementsAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1
                )
            ),
            Lists.of(CELL2),
            new SpreadsheetCellList(
                Lists.of(
                    CELL2
                )
            )
        );
    }

    @Test
    public void testSetElementsWithDifferentEmpty() {
        this.setElementsAndCheck(
            new SpreadsheetCellList(
                Lists.of(
                    CELL1
                )
            ),
            Lists.empty(),
            SpreadsheetCellList.EMPTY
        );
    }

    // subList..........................................................................................................

    private final static List<SpreadsheetCell> ELEMENTS = Lists.of(
        CELL1,
        CELL2,
        CELL3,
        CELL4,
        CELL5
    );

    @Test
    public void testSubList() {
        this.subListAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS),
            0,
            2,
            new SpreadsheetCellList(
                Lists.of(
                    CELL1,
                    CELL2
                )
            )
        );
    }

    @Test
    public void testSubList2() {
        this.subListAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS),
            2,
            4,
            new SpreadsheetCellList(
                Lists.of(
                    CELL3,
                    CELL4
                )
            )
        );
    }

    @Test
    public void testSubListSubList() {
        this.subListAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS)
                .subList(
                    1,
                    4
                ), // 2, 3, 4
            1,
            3,
            new SpreadsheetCellList(
                Lists.of(
                    CELL3,
                    CELL4
                )
            )
        );
    }

    @Override
    public SpreadsheetCellList createList() {
        return SpreadsheetCellList.EMPTY;
    }

    // toString.........................................................................................................

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetCellList.EMPTY.setElements(ELEMENTS),
            "[A1 valueType=text/Text currency=\"AUD\" currencyExchangeRater=\"test-currency-exchange-rater-111\" dateTimeSymbols=\"ampms=\"am\", \"pm\" monthNames=\"January\", \"February\", \"March\", \"April\", \"May\", \"June\", \"July\", \"August\", \"September\", \"October\", \"November\", \"December\" monthNameAbbreviations=\"Jan.\", \"Feb.\", \"Mar.\", \"Apr.\", \"May\", \"Jun.\", \"Jul.\", \"Aug.\", \"Sep.\", \"Oct.\", \"Nov.\", \"Dec.\" weekDayNames=\"Sunday\", \"Monday\", \"Tuesday\", \"Wednesday\", \"Thursday\", \"Friday\", \"Saturday\" weekDayNameAbbreviations=\"Sun.\", \"Mon.\", \"Tue.\", \"Wed.\", \"Thu.\", \"Fri.\", \"Sat.\"\" decimalNumberSymbols=\"negativeSign='-' positiveSign='+' zeroDigit='0' currencySymbol=\"$\" decimalSeparator='.' exponentSymbol=\"e\" groupSeparator=',' infinitySymbol=\"∞\" monetaryDecimalSeparator='.' nanSymbol=\"NaN\" percentSymbol='%' permillSymbol='‰'\" formatter=\"formatter-selector-111\" output=\"*output*\" locale=\"en_AU\" parser=\"parser-selector-111\" style={color=black} validator=\"absolute-url\", B2 valueType=number/Number currency=\"NZD\" currencyExchangeRater=\"test-different-currency-exchange-rater-222\" dateTimeSymbols=\"ampms=\"AM\", \"PM\" monthNames=\"January\", \"February\", \"March\", \"April\", \"May\", \"June\", \"July\", \"August\", \"September\", \"October\", \"November\", \"December\" monthNameAbbreviations=\"Jan\", \"Feb\", \"Mar\", \"Apr\", \"May\", \"Jun\", \"Jul\", \"Aug\", \"Sep\", \"Oct\", \"Nov\", \"Dec\" weekDayNames=\"Sunday\", \"Monday\", \"Tuesday\", \"Wednesday\", \"Thursday\", \"Friday\", \"Saturday\" weekDayNameAbbreviations=\"Sun\", \"Mon\", \"Tue\", \"Wed\", \"Thu\", \"Fri\", \"Sat\"\" decimalNumberSymbols=\"negativeSign='-' positiveSign='+' zeroDigit='0' currencySymbol=\"$\" decimalSeparator='.' exponentSymbol=\"E\" groupSeparator=',' infinitySymbol=\"∞\" monetaryDecimalSeparator='.' nanSymbol=\"NaN\" percentSymbol='%' permillSymbol='‰'\" formatter=\"different-formatter-selector-222\" output=\"*different-output*\" locale=\"en_NZ\" parser=\"different-parser-selector-222\" style={color=white} validator=\"email-address\", C3, D4, E5]"
        );
    }

    // HasSpreadsheetCellValueKind......................................................................................

    @Test
    public void testSpreadsheetCellValueKind() {
        this.spreadsheetCellValueKindAndCheck(
            SpreadsheetCellList.EMPTY,
            SpreadsheetCellValueKind.CELL
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetCellList> type() {
        return SpreadsheetCellList.class;
    }
}
