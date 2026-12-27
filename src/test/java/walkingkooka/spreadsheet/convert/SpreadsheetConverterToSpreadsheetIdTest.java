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

package walkingkooka.spreadsheet.convert;

import org.junit.jupiter.api.Test;
import walkingkooka.spreadsheet.meta.HasSpreadsheetIdTesting;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;

public final class SpreadsheetConverterToSpreadsheetIdTest extends SpreadsheetConverterTestCase<SpreadsheetConverterToSpreadsheetId>
    implements HasSpreadsheetMetadataTesting,
    HasSpreadsheetIdTesting {

    @Test
    public void testConvertStringToSpreadsheetIdFails() {
        this.convertFails(
            "1",
            SpreadsheetId.class
        );
    }

    @Test
    public void testConvertSpreadsheetIdToSpreadsheetId() {
        this.convertAndCheck(
            SPREADSHEET_ID,
            SPREADSHEET_ID
        );
    }

    @Test
    public void testConvertSpreadsheetMetadataToSpreadsheetId() {
        final SpreadsheetMetadata metadata = SPREADSHEET_METADATA.set(
            SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
            SPREADSHEET_ID
        );

        this.convertAndCheck(
            metadata,
            SPREADSHEET_ID
        );
    }

    @Override
    public SpreadsheetConverterToSpreadsheetId createConverter() {
        return SpreadsheetConverterToSpreadsheetId.INSTANCE;
    }

    @Override
    public SpreadsheetConverterContext createContext() {
        return new FakeSpreadsheetConverterContext();
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetConverterToSpreadsheetId> type() {
        return SpreadsheetConverterToSpreadsheetId.class;
    }
}
