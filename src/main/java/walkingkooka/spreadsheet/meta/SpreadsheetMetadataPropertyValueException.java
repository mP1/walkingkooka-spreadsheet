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

import walkingkooka.HasValue;
import walkingkooka.naming.HasName;
import walkingkooka.text.CharSequences;

import java.util.Objects;

public class SpreadsheetMetadataPropertyValueException extends IllegalArgumentException
    implements HasName<SpreadsheetMetadataPropertyName<?>>,
    HasValue<Object> {

    private static final long serialVersionUID = 1L;

    public SpreadsheetMetadataPropertyValueException(final SpreadsheetMetadataPropertyName<?> name,
                                                     final Object value,
                                                     final String message) {
        super((String) null);

        this.name = Objects.requireNonNull(name, "name");
        this.value = value;
        this.message = CharSequences.failIfNullOrEmpty(message, "message");
    }

    public SpreadsheetMetadataPropertyValueException(final SpreadsheetMetadataPropertyName<?> name,
                                                     final Object value,
                                                     final String message,
                                                     final Throwable cause) {
        super(
            Objects.requireNonNull(cause, "cause")
        );

        this.name = Objects.requireNonNull(name, "name");
        this.value = value;
        this.message = CharSequences.failIfNullOrEmpty(message, "message");
    }

    @Override
    public String getMessage() {
        // Invalid Metadata frozen-column A:B: Column range must begin at 'A'
        final StringBuilder message = new StringBuilder();

        message.append("Invalid Metadata ")
            .append(this.name);

        final Object value = this.value;
        if (null != value) {
            message.append('=')
                .append(CharSequences.quoteIfChars(value));
        }

        message.append(", ")
            .append(this.message);

        return message.toString();
    }

    private final String message;

    // HasName..........................................................................................................

    @Override
    public SpreadsheetMetadataPropertyName<?> name() {
        return this.name;
    }

    private final SpreadsheetMetadataPropertyName<?> name;

    // HasValue.........................................................................................................

    @Override
    public Object value() {
        return this.value;
    }

    private final Object value;
}
