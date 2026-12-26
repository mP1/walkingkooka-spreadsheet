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

import walkingkooka.currency.CurrencyCodeLanguageTagContext;
import walkingkooka.currency.CurrencyLocaleContext;

import java.text.DecimalFormatSymbols;
import java.util.Optional;

abstract class SpreadsheetMetadataPropertyNameString extends SpreadsheetMetadataPropertyName<String> {

    /**
     * Package private to limit subclassing.
     */
    SpreadsheetMetadataPropertyNameString(final String name) {
        super(name);
    }

    @Override //
    final String checkValueNonNull(final Object value) {
        final String stringValue = this.checkValueType(value,
            v -> v instanceof String);
        if (stringValue.isEmpty()) {
            throw new SpreadsheetMetadataPropertyValueException(
                this,
                stringValue,
                "Is empty"
            );
        }
        return stringValue;
    }

    @Override final String expected() {
        return String.class.getSimpleName();
    }

    @Override
    public final Class<String> type() {
        return String.class;
    }

    @Override //
    final Optional<String> extractLocaleAwareValue(final CurrencyLocaleContext context) {
        return Optional.of(
            this.extractLocaleValueString(
                DecimalFormatSymbols.getInstance(
                    context.locale()
                )
            )
        );
    }

    abstract String extractLocaleValueString(final DecimalFormatSymbols symbols);

    // parseValueText...................................................................................................

    @Override //
    final String parseValueTextNonNull(final String value,
                                       final CurrencyCodeLanguageTagContext context) {
        return value;
    }
}
