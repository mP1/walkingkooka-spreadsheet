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

package walkingkooka.spreadsheet.meta;

import walkingkooka.text.printer.TreePrintableTesting;

import java.util.Optional;

public interface HasSpreadsheetIdTesting extends TreePrintableTesting {

    SpreadsheetId SPREADSHEET_ID = SpreadsheetId.with(0x123);

    Optional<SpreadsheetId> OPTIONAL_SPREADSHEET_ID = Optional.of(SPREADSHEET_ID);

    default void spreadsheetIdAndCheck(final HasSpreadsheetId has) {
        this.spreadsheetIdAndCheck(
            has,
            Optional.empty()
        );
    }

    default void spreadsheetIdAndCheck(final HasSpreadsheetId has,
                                       final SpreadsheetId expected) {
        this.spreadsheetIdAndCheck(
            has,
            Optional.of(expected)
        );
    }

    default void spreadsheetIdAndCheck(final HasSpreadsheetId has,
                                       final Optional<SpreadsheetId> expected) {
        this.checkEquals(
            expected,
            has.spreadsheetId(),
            has::toString
        );
    }
}
