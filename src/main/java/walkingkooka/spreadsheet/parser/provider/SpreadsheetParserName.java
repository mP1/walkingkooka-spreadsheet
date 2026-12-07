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

package walkingkooka.spreadsheet.parser.provider;

import walkingkooka.Cast;
import walkingkooka.naming.Name;
import walkingkooka.net.http.server.hateos.HateosResourceName;
import walkingkooka.plugin.PluginName;
import walkingkooka.plugin.PluginNameLike;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPatternKind;
import walkingkooka.text.cursor.parser.Parser;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Objects;

/**
 * The {@link Name} of a {@link Parser}. Note parser names are case-sensitive.
 */
final public class SpreadsheetParserName implements PluginNameLike<SpreadsheetParserName> {

    public static final String HATEOS_RESOURCE_NAME_STRING = "parser";

    public static final HateosResourceName HATEOS_RESOURCE_NAME = HateosResourceName.with(HATEOS_RESOURCE_NAME_STRING);

    public static boolean isChar(final int pos,
                                 final char c) {
        return PluginNameLike.isChar(pos, c);
    }

    /**
     * The minimum valid length
     */
    public final static int MIN_LENGTH = 1;

    /**
     * The maximum valid length
     */
    public final static int MAX_LENGTH = PluginName.MAX_LENGTH;

    private final static String PLUGIN_NAME_LABEL = SpreadsheetParserName.class.getSimpleName();

    // SpreadsheetParserName instances...............................................................................

    final static String DATE_STRING = "date";

    /**
     * The name of the date {@link Parser}
     */
    public final static SpreadsheetParserName DATE = new SpreadsheetParserName(
        DATE_STRING,
        SpreadsheetPatternKind.DATE_PARSE_PATTERN
    );

    final static String DATE_TIME_STRING = "date-time";

    /**
     * The name of the date-time {@link Parser}
     */
    public final static SpreadsheetParserName DATE_TIME = new SpreadsheetParserName(
        DATE_TIME_STRING,
        SpreadsheetPatternKind.DATE_TIME_PARSE_PATTERN
    );

    final static String FULL_DATE_STRING = "full-date";

    /**
     * The name of the full-date {@link Parser}
     */
    public final static SpreadsheetParserName FULL_DATE = new SpreadsheetParserName(
        FULL_DATE_STRING,
        SpreadsheetPatternKind.DATE_PARSE_PATTERN
    );

    final static String FULL_DATE_TIME_STRING = "full-date-time";

    /**
     * The name of the full-date-time {@link Parser}
     */
    public final static SpreadsheetParserName FULL_DATE_TIME = new SpreadsheetParserName(
        FULL_DATE_TIME_STRING,
        SpreadsheetPatternKind.DATE_TIME_PARSE_PATTERN
    );
    
    final static String FULL_TIME_STRING = "full-time";

    /**
     * The name of the full-time {@link Parser}
     */
    public final static SpreadsheetParserName FULL_TIME = new SpreadsheetParserName(
        FULL_TIME_STRING,
        SpreadsheetPatternKind.TIME_PARSE_PATTERN
    );
    
    final static String GENERAL_STRING = "general";

    public final static SpreadsheetParserName GENERAL = new SpreadsheetParserName(
        GENERAL_STRING,
        null
    );

    final static String LONG_DATE_STRING = "long-date";

    /**
     * The name of the long-date {@link Parser}
     */
    public final static SpreadsheetParserName LONG_DATE = new SpreadsheetParserName(
        LONG_DATE_STRING,
        SpreadsheetPatternKind.DATE_PARSE_PATTERN
    );

    final static String LONG_DATE_TIME_STRING = "long-date-time";

    /**
     * The name of the long-date-time {@link Parser}
     */
    public final static SpreadsheetParserName LONG_DATE_TIME = new SpreadsheetParserName(
        LONG_DATE_TIME_STRING,
        SpreadsheetPatternKind.DATE_TIME_PARSE_PATTERN
    );

    final static String LONG_TIME_STRING = "long-time";

    /**
     * The name of the long-time {@link Parser}
     */
    public final static SpreadsheetParserName LONG_TIME = new SpreadsheetParserName(
        LONG_TIME_STRING,
        SpreadsheetPatternKind.TIME_PARSE_PATTERN
    );
    
    final static String MEDIUM_DATE_STRING = "medium-date";
    
    /**
     * The name of the medoum-date {@link Parser}
     */
    public final static SpreadsheetParserName MEDIUM_DATE = new SpreadsheetParserName(
        MEDIUM_DATE_STRING,
        SpreadsheetPatternKind.DATE_PARSE_PATTERN
    );

    final static String MEDIUM_DATE_TIME_STRING = "medium-date-time";

    /**
     * The name of the medium-date-time {@link Parser}
     */
    public final static SpreadsheetParserName MEDIUM_DATE_TIME = new SpreadsheetParserName(
        MEDIUM_DATE_TIME_STRING,
        SpreadsheetPatternKind.DATE_TIME_PARSE_PATTERN
    );

    final static String MEDIUM_TIME_STRING = "medium-time";

    /**
     * The name of the medoum-time {@link Parser}
     */
    public final static SpreadsheetParserName MEDIUM_TIME = new SpreadsheetParserName(
        MEDIUM_TIME_STRING,
        SpreadsheetPatternKind.TIME_PARSE_PATTERN
    );
    
    final static String NUMBER_PARSER_PATTERN_STRING = "number";

    /**
     * The name of the number {@link Parser}
     */
    public final static SpreadsheetParserName NUMBER = new SpreadsheetParserName(
        NUMBER_PARSER_PATTERN_STRING,
        SpreadsheetPatternKind.NUMBER_PARSE_PATTERN
    );

    final static String SHORT_DATE_STRING = "short-date";

    /**
     * The name of the short-date {@link Parser}
     */
    public final static SpreadsheetParserName SHORT_DATE = new SpreadsheetParserName(
        SHORT_DATE_STRING,
        SpreadsheetPatternKind.DATE_PARSE_PATTERN
    );

    final static String SHORT_DATE_TIME_STRING = "short-date-time";

    /**
     * The name of the short-date {@link Parser}
     */
    public final static SpreadsheetParserName SHORT_DATE_TIME = new SpreadsheetParserName(
        SHORT_DATE_TIME_STRING,
        SpreadsheetPatternKind.DATE_TIME_PARSE_PATTERN
    );

    final static String SHORT_TIME_STRING = "short-time";

    /**
     * The name of the short-time {@link Parser}
     */
    public final static SpreadsheetParserName SHORT_TIME = new SpreadsheetParserName(
        SHORT_TIME_STRING,
        SpreadsheetPatternKind.TIME_PARSE_PATTERN
    );

    final static String TIME_STRING = "time";
    
    /**
     * The name of the time {@link Parser}
     */
    public final static SpreadsheetParserName TIME = new SpreadsheetParserName(
        TIME_STRING,
        SpreadsheetPatternKind.TIME_PARSE_PATTERN
    );

    final static String WHOLE_NUMBER_STRING = "whole-number";

    /**
     * The name of the whole-number {@link Parser}
     */
    public final static SpreadsheetParserName WHOLE_NUMBER = new SpreadsheetParserName(
        WHOLE_NUMBER_STRING,
        null
    );

    /**
     * Factory that creates a {@link SpreadsheetParserName}
     */
    public static SpreadsheetParserName with(final String name) {
        Objects.requireNonNull(name, "name");

        final SpreadsheetParserName parserName;

        switch (name) {
            case DATE_STRING:
                parserName = DATE;
                break;
            case DATE_TIME_STRING:
                parserName = DATE_TIME;
                break;
            case FULL_DATE_STRING:
                parserName = FULL_DATE;
                break;
            case FULL_DATE_TIME_STRING:
                parserName = FULL_DATE_TIME;
                break;
            case FULL_TIME_STRING:
                parserName = FULL_TIME;
                break;
            case GENERAL_STRING:
                parserName = GENERAL;
                break;
            case LONG_DATE_STRING:
                parserName = LONG_DATE;
                break;
            case LONG_DATE_TIME_STRING:
                parserName = LONG_DATE_TIME;
                break;
            case LONG_TIME_STRING:
                parserName = LONG_TIME;
                break;
            case MEDIUM_DATE_STRING:
                parserName = MEDIUM_DATE;
                break;
            case MEDIUM_DATE_TIME_STRING:
                parserName = MEDIUM_DATE_TIME;
                break;
            case MEDIUM_TIME_STRING:
                parserName = MEDIUM_TIME;
                break;
            case NUMBER_PARSER_PATTERN_STRING:
                parserName = NUMBER;
                break;
            case SHORT_DATE_STRING:
                parserName = SHORT_DATE;
                break;
            case SHORT_DATE_TIME_STRING:
                parserName = SHORT_DATE_TIME;
                break;
            case SHORT_TIME_STRING:
                parserName = SHORT_TIME;
                break;
            case TIME_STRING:
                parserName = TIME;
                break;
            case WHOLE_NUMBER_STRING:
                parserName = WHOLE_NUMBER;
                break;
            default:
                parserName = new SpreadsheetParserName(
                    name,
                    null // other SpreadsheetParserNames dont have a SpreadsheetPatternKind
                );
                break;
        }

        return parserName;
    }

    /**
     * Private constructor
     */
    private SpreadsheetParserName(final String name,
                                  final SpreadsheetPatternKind patternKind) {
        super();
        this.name = PluginName.with(
            PLUGIN_NAME_LABEL,
            name
        ).checkLength(PLUGIN_NAME_LABEL);
        this.patternKind = patternKind;
    }

    @Override
    public String value() {
        return this.name.value();
    }

    private final PluginName name;

    // used by ParserSelector.formatter
    final SpreadsheetPatternKind patternKind;

    /**
     * Returns true if the name is actually a {@link walkingkooka.spreadsheet.format.pattern.SpreadsheetParsePattern}
     */
    public boolean isSpreadsheetParsePattern() {
        return null != this.patternKind;
    }

    // Object...........................................................................................................

    @Override
    public int hashCode() {
        return this.name.hashCode();
    }

    @Override
    public boolean equals(final Object other) {
        return this == other ||
            other instanceof SpreadsheetParserName &&
                this.equals0(Cast.to(other));
    }

    private boolean equals0(final SpreadsheetParserName other) {
        return this.compareTo(other) == 0;
    }

    @Override
    public String toString() {
        return this.name.toString();
    }

    // Json.............................................................................................................

    static SpreadsheetParserName unmarshall(final JsonNode jsonNode,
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
            JsonNodeContext.computeTypeName(SpreadsheetParserName.class),
            SpreadsheetParserName::unmarshall,
            SpreadsheetParserName::marshall,
            SpreadsheetParserName.class
        );
    }

    // SpreadsheetParserSelector.....................................................................................

    /**
     * Factory that creates a {@link SpreadsheetParserSelector} with this name and the given text.
     */
    public SpreadsheetParserSelector setValueText(final String text) {
        return SpreadsheetParserSelector.with(
            this,
            text
        );
    }
}
