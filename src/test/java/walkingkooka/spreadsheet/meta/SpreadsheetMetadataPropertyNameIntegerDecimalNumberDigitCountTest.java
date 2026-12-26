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

import org.junit.jupiter.api.Test;

public final class SpreadsheetMetadataPropertyNameIntegerDecimalNumberDigitCountTest extends SpreadsheetMetadataPropertyNameIntegerTestCase<SpreadsheetMetadataPropertyNameIntegerDecimalNumberDigitCount> {

    @Test
    public void testCheckValueWithNegativeValueFails() {
        this.checkValueFails(
            -1,
            "Invalid Metadata decimalNumberDigitCount=-1, < 0"
        );
    }

    @Test
    public void testCheckValueWithZeroValue() {
        this.checkValue(0);
    }

    @Test
    public void testCheckValueWithEightValue() {
        this.checkValue(8);
    }

    @Test
    public void testToString() {
        this.toStringAndCheck(
            SpreadsheetMetadataPropertyNameIntegerDecimalNumberDigitCount.instance(),
            "decimalNumberDigitCount"
        );
    }

    @Override
    SpreadsheetMetadataPropertyNameIntegerDecimalNumberDigitCount createName() {
        return SpreadsheetMetadataPropertyNameIntegerDecimalNumberDigitCount.instance();
    }

    // ClassTesting.....................................................................................................

    @Override
    public Class<SpreadsheetMetadataPropertyNameIntegerDecimalNumberDigitCount> type() {
        return SpreadsheetMetadataPropertyNameIntegerDecimalNumberDigitCount.class;
    }
}
