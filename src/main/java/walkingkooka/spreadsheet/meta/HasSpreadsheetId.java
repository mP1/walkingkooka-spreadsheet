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

import java.util.Optional;

/**
 * Supports a getter to return a {@link SpreadsheetId}.
 */
public interface HasSpreadsheetId {

    Optional<SpreadsheetId> NO_SPREADSHEET_ID = Optional.empty();

    Optional<SpreadsheetId> spreadsheetId();

    /**
     * Fails if the {@link SpreadsheetId} is missing.
     */
    default SpreadsheetId spreadsheetIdOrFail() {
        return this.spreadsheetId()
            .orElseThrow(this::missingSpreadsheetIdException);
    }

    RuntimeException missingSpreadsheetIdException();
}
