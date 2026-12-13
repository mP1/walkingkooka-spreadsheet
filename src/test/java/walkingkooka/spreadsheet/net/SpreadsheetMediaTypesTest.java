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

package walkingkooka.spreadsheet.net;

import org.junit.jupiter.api.Test;
import walkingkooka.ToStringTesting;
import walkingkooka.net.header.MediaType;
import walkingkooka.reflect.FieldAttributes;
import walkingkooka.reflect.PublicStaticHelperTesting;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetMediaTypesTest implements ToStringTesting,
    PublicStaticHelperTesting<SpreadsheetMediaTypes> {

    // json.............................................................................................................

    @Test
    public void testJson() {
        this.toStringAndCheck(
            SpreadsheetMediaTypes.JSON,
            "application/json"
        );
    }

    @Test
    public void testJsonCells() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_CELL,
            "application/json+walkingkooka.spreadsheet.value.SpreadsheetCell"
        );
    }

    @Test
    public void testJsonCurrency() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_CURRENCY,
            "application/json+java.util.Currency"
        );
    }

    @Test
    public void testJsonDateTimeSymbols() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_DATE_TIME_SYMBOLS,
            "application/json+walkingkooka.datetime.DateTimeSymbols"
        );
    }

    @Test
    public void testJsonDecimalNumberSymbols() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_DECIMAL_NUMBER_SYMBOLS,
            "application/json+walkingkooka.math.DecimalNumberSymbols"
        );
    }

    @Test
    public void testJsonForm() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_FORM,
            "application/json+walkingkooka.validation.form.Form"
        );
    }

    @Test
    public void testJsonFormula() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_FORMULA,
            "application/json+walkingkooka.spreadsheet.formula.SpreadsheetFormula"
        );
    }

    @Test
    public void testJsonFormatters() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_FORMATTER,
            "application/json+walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector"
        );
    }

    @Test
    public void testJsonLocale() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_LOCALE,
            "application/json+java.util.Locale"
        );
    }

    @Test
    public void testJsonOutput() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_OUTPUT,
            "application/json+walkingkooka.tree.text.TextNode"
        );
    }

    @Test
    public void testJsonParser() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_PARSER,
            "application/json+walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector"
        );
    }

    @Test
    public void testJsonStyle() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_STYLE,
            "application/json+walkingkooka.tree.text.TextStyle"
        );
    }

    @Test
    public void testJsonValidator() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_VALIDATOR,
            "application/json+walkingkooka.validation.provider.ValidatorSelector"
        );
    }

    @Test
    public void testJsonValue() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_VALUE,
            "application/json+java.lang.Object"
        );
    }

    @Test
    public void testJsonValueType() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.JSON_VALUE_TYPE,
            "application/json+walkingkooka.validation.ValueType"
        );
    }

    @Test
    public void testJsonAll() {
        this.checkEquals(
            SpreadsheetMediaTypes.JSON_ALL,
            Arrays.stream(SpreadsheetMediaTypes.class.getDeclaredFields())
                .filter(FieldAttributes.STATIC::is)
                .filter((final Field field) -> field.getType() == MediaType.class)
                .filter((final Field field) -> field.getName().startsWith("JSON_"))
                .filter((final Field field) -> false == field.getName().equals("JSON_FORM"))
                .sorted(
                    (final Field left, final Field right) -> left.getName().compareTo(right.getName())
                ).map((final Field field) -> {
                    try {
                        return (MediaType) field.get(null);
                    } catch (final Exception rethrow) {
                        throw new RuntimeException(rethrow.getMessage(), rethrow);
                    }
                }).collect(Collectors.toList())
        );
    }

    // memory...........................................................................................................

    @Test
    public void testMemoryCell() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.MEMORY_CELL,
            "application/memory+walkingkooka.spreadsheet.value.SpreadsheetCell"
        );
    }

    @Test
    public void testMemoryForm() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.MEMORY_FORM,
            "application/memory+walkingkooka.validation.form.Form"
        );
    }

    @Test
    public void testMemoryLabel() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.MEMORY_LABEL,
            "application/memory+walkingkooka.spreadsheet.reference.SpreadsheetLabelName"
        );
    }

    @Test
    public void testMemoryMetadata() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.MEMORY_SPREADSHEET_METADATA,
            "application/memory+walkingkooka.spreadsheet.meta.SpreadsheetMetadata"
        );
    }

    @Test
    public void testMemoryOutput() {
        this.mediaTypeAndCheck(
            SpreadsheetMediaTypes.MEMORY_OUTPUT,
            "application/memory+walkingkooka.tree.text.TextNode"
        );
    }

    @Test
    public void testMemoryWithNullClassFails() {
        assertThrows(
            NullPointerException.class,
            () -> SpreadsheetMediaTypes.object(null)
        );
    }

    // helper...........................................................................................................

    private void mediaTypeAndCheck(final MediaType mediaType,
                                   final String expected) {
        this.mediaTypeAndCheck(
            mediaType,
            MediaType.parse(expected)
        );
    }

    private void mediaTypeAndCheck(final MediaType mediaType,
                                   final MediaType expected) {
        this.checkEquals(
            expected,
            mediaType
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetMediaTypes> type() {
        return SpreadsheetMediaTypes.class;
    }

    @Override
    public boolean canHavePublicTypes(final Method method) {
        return false;
    }
}
