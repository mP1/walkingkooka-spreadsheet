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

import walkingkooka.Cast;
import walkingkooka.collect.list.Lists;
import walkingkooka.naming.Name;
import walkingkooka.net.http.server.hateos.HateosResourceName;
import walkingkooka.plugin.PluginName;
import walkingkooka.plugin.PluginNameLike;
import walkingkooka.spreadsheet.compare.SpreadsheetComparator;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnOrRowReferenceOrRange;
import walkingkooka.text.CharSequences;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Objects;

/**
 * The {@link Name} of a {@link SpreadsheetComparator}. Note comparator names are case-sensitive.
 */
final public class SpreadsheetComparatorName implements PluginNameLike<SpreadsheetComparatorName> {

    public static final String HATEOS_RESOURCE_NAME_STRING = "comparator";

    public static final HateosResourceName HATEOS_RESOURCE_NAME = HateosResourceName.with(HATEOS_RESOURCE_NAME_STRING);

    public static boolean isChar(final int pos,
                                 final char c) {
        return PluginName.isChar(pos, c);
    }

    /**
     * The minimum valid length
     */
    public final static int MIN_LENGTH = 1;

    /**
     * The maximum valid length
     */
    public final static int MAX_LENGTH = PluginName.MAX_LENGTH;

    private final static String PLUGIN_NAME_LABEL = SpreadsheetComparatorName.class.getSimpleName();

    // constants........................................................................................................

    final static String BACKGROUND_COLOR_STRING = "background-color";

    public final static SpreadsheetComparatorName BACKGROUND_COLOR = registerConstant(BACKGROUND_COLOR_STRING);

    final static String BORDER_BOTTOM_COLOR_STRING = "border-bottom-color";

    public final static SpreadsheetComparatorName BORDER_BOTTOM_COLOR = registerConstant(BORDER_BOTTOM_COLOR_STRING);

    final static String BORDER_COLOR_STRING = "border-color";

    public final static SpreadsheetComparatorName BORDER_COLOR = registerConstant(BORDER_COLOR_STRING);

    final static String BORDER_LEFT_COLOR_STRING = "border-left-color";

    public final static SpreadsheetComparatorName BORDER_LEFT_COLOR = registerConstant(BORDER_LEFT_COLOR_STRING);

    final static String BORDER_RIGHT_COLOR_STRING = "border-right-color";

    public final static SpreadsheetComparatorName BORDER_RIGHT_COLOR = registerConstant(BORDER_RIGHT_COLOR_STRING);

    final static String BORDER_TOP_COLOR_STRING = "border-top-color";

    public final static SpreadsheetComparatorName BORDER_TOP_COLOR = registerConstant(BORDER_TOP_COLOR_STRING);

    final static String COLOR_STRING = "color";

    public final static SpreadsheetComparatorName COLOR = registerConstant(COLOR_STRING);

    final static String CURRENCY_STRING = "currency";

    public final static SpreadsheetComparatorName CURRENCY = registerConstant(CURRENCY_STRING);

    final static String CUSTOM_LIST_STRING = "custom-list";

    public final static SpreadsheetComparatorName CUSTOM_LIST = registerConstant(CUSTOM_LIST_STRING);

    final static String CUSTOM_LIST_CASE_INSENSITIVE_STRING = "custom-list-case-insensitive";

    public final static SpreadsheetComparatorName CUSTOM_LIST_CASE_INSENSITIVE = registerConstant(CUSTOM_LIST_CASE_INSENSITIVE_STRING);

    private final static String DATE_STRING = "date";

    public final static SpreadsheetComparatorName DATE = registerConstant(DATE_STRING);

    private final static String DATE_TIME_STRING = "date-time";

    public final static SpreadsheetComparatorName DATE_TIME = registerConstant(DATE_TIME_STRING);

    private final static String DAY_OF_MONTH_STRING = "day-of-month";

    public final static SpreadsheetComparatorName DAY_OF_MONTH = registerConstant(DAY_OF_MONTH_STRING);

    private final static String DAY_OF_WEEK_STRING = "day-of-week";

    public final static SpreadsheetComparatorName DAY_OF_WEEK = registerConstant(DAY_OF_WEEK_STRING);

    final static String ERROR_STRING = "error";

    public final static SpreadsheetComparatorName ERROR = registerConstant(ERROR_STRING);

    final static String FORMATTER_STRING = "formatter";

    public final static SpreadsheetComparatorName FORMATTER = registerConstant(FORMATTER_STRING);

    private final static String HOUR_OF_AMPM_STRING = "hour-of-am-pm";

    public final static SpreadsheetComparatorName HOUR_OF_AMPM = registerConstant(HOUR_OF_AMPM_STRING);

    private final static String HOUR_OF_DAY_STRING = "hour-of-day";

    public final static SpreadsheetComparatorName HOUR_OF_DAY = registerConstant(HOUR_OF_DAY_STRING);

    final static String LOCALE_STRING = "locale";

    public final static SpreadsheetComparatorName LOCALE = registerConstant(LOCALE_STRING);

    private final static String MINUTE_OF_HOUR_STRING = "minute-of-hour";

    public final static SpreadsheetComparatorName MINUTE_OF_HOUR = registerConstant(MINUTE_OF_HOUR_STRING);

    private final static String MONTH_OF_YEAR_STRING = "month-of-year";

    public final static SpreadsheetComparatorName MONTH_OF_YEAR = registerConstant(MONTH_OF_YEAR_STRING);

    private final static String NANO_OF_SECOND_STRING = "nano-of-second";

    public final static SpreadsheetComparatorName NANO_OF_SECOND = registerConstant(NANO_OF_SECOND_STRING);

    private final static String NUMBER_STRING = "number";

    public final static SpreadsheetComparatorName NUMBER = registerConstant(NUMBER_STRING);

    final static String OUTLINE_COLOR_STRING = "outline-color";

    public final static SpreadsheetComparatorName OUTLINE_COLOR = registerConstant(OUTLINE_COLOR_STRING);

    final static String PARSER_STRING = "parser";

    public final static SpreadsheetComparatorName PARSER = registerConstant(PARSER_STRING);
    
    private final static String SECONDS_OF_MINUTE_STRING = "seconds-of-minute";

    public final static SpreadsheetComparatorName SECONDS_OF_MINUTE = registerConstant(SECONDS_OF_MINUTE_STRING);

    private final static String TEXT_STRING = "text";

    public final static SpreadsheetComparatorName TEXT = registerConstant(TEXT_STRING);

    private final static String TEXT_CASE_INSENSITIVE_STRING = "text-case-insensitive";

    public final static SpreadsheetComparatorName TEXT_CASE_INSENSITIVE = registerConstant(TEXT_CASE_INSENSITIVE_STRING);

    final static String TEXT_DECORATION_COLOR_STRING = "text-decoration-color";

    public final static SpreadsheetComparatorName TEXT_DECORATION_COLOR = registerConstant(TEXT_DECORATION_COLOR_STRING);

    private final static String TEXT_WITH_NUMBERS_STRING = "text-with-numbers";

    public final static SpreadsheetComparatorName TEXT_WITH_NUMBERS = registerConstant(TEXT_WITH_NUMBERS_STRING);

    private final static String TEXT_WITH_NUMBERS_CASE_INSENSITIVE_STRING = "text-with-numbers-case-insensitive";

    public final static SpreadsheetComparatorName TEXT_WITH_NUMBERS_CASE_INSENSITIVE = registerConstant(TEXT_WITH_NUMBERS_CASE_INSENSITIVE_STRING);

    private final static String TIME_STRING = "time";

    public final static SpreadsheetComparatorName TIME = registerConstant(TIME_STRING);

    private final static String VALIDATOR_STRING = "validator";

    public final static SpreadsheetComparatorName VALIDATOR = registerConstant(VALIDATOR_STRING);

    private final static String VALUE_TYPE_STRING = "value-type";

    public final static SpreadsheetComparatorName VALUE_TYPE = registerConstant(VALUE_TYPE_STRING);

    private final static String YEAR_STRING = "year";

    public final static SpreadsheetComparatorName YEAR = registerConstant(YEAR_STRING);

    private static SpreadsheetComparatorName registerConstant(final String name) {
        return new SpreadsheetComparatorName(
            PluginName.with(
                PLUGIN_NAME_LABEL,
                name
            )
        );
    }

    /**
     * Factory that creates a {@link SpreadsheetComparatorName}
     */
    public static SpreadsheetComparatorName with(final String name) {
        Objects.requireNonNull(name, "name");

        final SpreadsheetComparatorName spreadsheetComparatorName;

        switch (name) {
            case BACKGROUND_COLOR_STRING:
                spreadsheetComparatorName = BACKGROUND_COLOR;
                break;
            case BORDER_COLOR_STRING:
                spreadsheetComparatorName = BORDER_COLOR;
                break;
            case BORDER_BOTTOM_COLOR_STRING:
                spreadsheetComparatorName = BORDER_BOTTOM_COLOR;
                break;
            case BORDER_LEFT_COLOR_STRING:
                spreadsheetComparatorName = BORDER_LEFT_COLOR;
                break;
            case BORDER_RIGHT_COLOR_STRING:
                spreadsheetComparatorName = BORDER_RIGHT_COLOR;
                break;
            case BORDER_TOP_COLOR_STRING:
                spreadsheetComparatorName = BORDER_TOP_COLOR;
                break;
            case COLOR_STRING:
                spreadsheetComparatorName = COLOR;
                break;
            case CURRENCY_STRING:
                spreadsheetComparatorName = CURRENCY;
                break;
            case CUSTOM_LIST_STRING:
                spreadsheetComparatorName = CUSTOM_LIST;
                break;
            case CUSTOM_LIST_CASE_INSENSITIVE_STRING:
                spreadsheetComparatorName = CUSTOM_LIST_CASE_INSENSITIVE;
                break;
            case DATE_STRING:
                spreadsheetComparatorName = DATE;
                break;
            case DATE_TIME_STRING:
                spreadsheetComparatorName = DATE_TIME;
                break;
            case DAY_OF_MONTH_STRING:
                spreadsheetComparatorName = DAY_OF_MONTH;
                break;
            case DAY_OF_WEEK_STRING:
                spreadsheetComparatorName = DAY_OF_WEEK;
                break;
            case ERROR_STRING:
                spreadsheetComparatorName = ERROR;
                break;
            case FORMATTER_STRING:
                spreadsheetComparatorName = FORMATTER;
                break;
            case HOUR_OF_AMPM_STRING:
                spreadsheetComparatorName = HOUR_OF_AMPM;
                break;
            case HOUR_OF_DAY_STRING:
                spreadsheetComparatorName = HOUR_OF_DAY;
                break;
            case LOCALE_STRING:
                spreadsheetComparatorName = LOCALE;
                break;
            case MINUTE_OF_HOUR_STRING:
                spreadsheetComparatorName = MINUTE_OF_HOUR;
                break;
            case MONTH_OF_YEAR_STRING:
                spreadsheetComparatorName = MONTH_OF_YEAR;
                break;
            case NANO_OF_SECOND_STRING:
                spreadsheetComparatorName = NANO_OF_SECOND;
                break;
            case NUMBER_STRING:
                spreadsheetComparatorName = NUMBER;
                break;
            case OUTLINE_COLOR_STRING:
                spreadsheetComparatorName = OUTLINE_COLOR;
                break;
            case PARSER_STRING:
                spreadsheetComparatorName = PARSER;
                break;
            case SECONDS_OF_MINUTE_STRING:
                spreadsheetComparatorName = SECONDS_OF_MINUTE;
                break;
            case TEXT_STRING:
                spreadsheetComparatorName = TEXT;
                break;
            case TEXT_CASE_INSENSITIVE_STRING:
                spreadsheetComparatorName = TEXT_CASE_INSENSITIVE;
                break;
            case TEXT_DECORATION_COLOR_STRING:
                spreadsheetComparatorName = TEXT_DECORATION_COLOR;
                break;
            case TEXT_WITH_NUMBERS_STRING:
                spreadsheetComparatorName = TEXT_WITH_NUMBERS;
                break;
            case TEXT_WITH_NUMBERS_CASE_INSENSITIVE_STRING:
                spreadsheetComparatorName = TEXT_WITH_NUMBERS_CASE_INSENSITIVE;
                break;
            case TIME_STRING:
                spreadsheetComparatorName = TIME;
                break;
            case VALIDATOR_STRING:
                spreadsheetComparatorName = VALIDATOR;
                break;
            case VALUE_TYPE_STRING:
                spreadsheetComparatorName = VALUE_TYPE;
                break;
            case YEAR_STRING:
                spreadsheetComparatorName = YEAR;
                break;
            default:
                spreadsheetComparatorName = new SpreadsheetComparatorName(
                    PluginName.with(
                        PLUGIN_NAME_LABEL,
                        name
                    ).checkLength("comparator")
                );
                break;
        }

        return spreadsheetComparatorName;
    }

    /**
     * Private constructor
     */
    private SpreadsheetComparatorName(final PluginName name) {
        super();
        this.name = name;
    }

    @Override
    public String value() {
        return this.name.value();
    }

    private final PluginName name;

    public final static String REVERSED = "-reversed";

    /**
     * Tests if this {@link SpreadsheetComparatorName} identifies a reversed comparator.
     */
    public boolean isReversed() {
        return this.name.value()
            .endsWith(REVERSED);
    }

    /**
     * Appends the {@link #REVERSED} suffix or removes it.
     */
    public SpreadsheetComparatorName reversed() {
        final String name = this.name.value();
        final String reversed;

        if (this.isReversed()) {
            reversed = CharSequences.subSequence(
                name,
                0,
                -REVERSED.length()
            ).toString();
        } else {
            reversed = name.concat(REVERSED);
        }

        return with(reversed);
    }

    /**
     * The inverse of {@link #reversed()} removes the {@link #REVERSED} if necessary.
     */
    public SpreadsheetComparatorName unreversed() {
        final SpreadsheetComparatorName unreversed;

        if (this.isReversed()) {
            unreversed = with(
                CharSequences.subSequence(
                    this.name.value(),
                    0,
                    -REVERSED.length()
                ).toString()
            );
        } else {
            unreversed = this;
        }

        return unreversed;
    }

    // setColumnOrRow...................................................................................................

    /**
     * Setter that creates a new {@link SpreadsheetColumnOrRowSpreadsheetComparatorNames}.
     */
    public SpreadsheetColumnOrRowSpreadsheetComparatorNames setColumnOrRow(final SpreadsheetColumnOrRowReferenceOrRange columnOrRow) {
        return SpreadsheetColumnOrRowSpreadsheetComparatorNames.with(
            columnOrRow,
            Lists.of(
                this
            )
        );
    }

    // Object...........................................................................................................

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public boolean equals(final Object other) {
        return this == other ||
            other instanceof SpreadsheetComparatorName &&
                this.equals0(Cast.to(other));
    }

    private boolean equals0(final SpreadsheetComparatorName other) {
        return this.compareTo(other) == 0;
    }

    @Override
    public String toString() {
        return this.name.toString();
    }

    // Json.............................................................................................................

    static SpreadsheetComparatorName unmarshall(final JsonNode jsonNode,
                                                final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        return with(
            jsonNode.stringOrFail()
        );
    }

    private JsonNode marshall(final JsonNodeMarshallContext context) {
        return JsonNode.string(this.toString());
    }

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetComparatorName.class),
            SpreadsheetComparatorName::unmarshall,
            SpreadsheetComparatorName::marshall,
            SpreadsheetComparatorName.class
        );
    }
}
