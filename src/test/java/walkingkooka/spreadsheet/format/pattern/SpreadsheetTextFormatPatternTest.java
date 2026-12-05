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

package walkingkooka.spreadsheet.format.pattern;

import org.junit.jupiter.api.Test;
import walkingkooka.Either;
import walkingkooka.collect.list.Lists;
import walkingkooka.color.Color;
import walkingkooka.color.IndexedColor;
import walkingkooka.color.NamedColor;
import walkingkooka.spreadsheet.format.FakeSpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetText;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserContexts;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParsers;
import walkingkooka.spreadsheet.format.parser.TextSpreadsheetFormatParserToken;
import walkingkooka.text.cursor.TextCursors;
import walkingkooka.text.cursor.parser.InvalidCharacterExceptionFactory;
import walkingkooka.text.cursor.parser.ParserReporters;
import walkingkooka.text.cursor.parser.ParserToken;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonString;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SpreadsheetTextFormatPatternTest extends SpreadsheetFormatPatternTestCase<SpreadsheetTextFormatPattern,
    TextSpreadsheetFormatParserToken> {

    @Test
    public void testWithAmpmFails() {
        this.withInvalidCharacterFails(this.ampm());
    }

    @Test
    public void testWithCurrencyFails() {
        this.withInvalidCharacterFails(this.currency());
    }

    @Test
    public void testWithDateFails() {
        this.withInvalidCharacterFails(this.date());
    }

    @Test
    public void testWithDateTimeFails() {
        this.withInvalidCharacterFails(this.dateTime());
    }

    @Test
    public void testWithDayFails() {
        this.withInvalidCharacterFails(this.day());
    }

    @Test
    public void testWithDecimalPointFails() {
        this.withInvalidCharacterFails(this.decimalPoint());
    }

    @Test
    public void testWithDigitFails() {
        this.withInvalidCharacterFails(this.digit());
    }

    @Test
    public void testWithDigitSpaceFails() {
        this.withInvalidCharacterFails(this.digitSpace());
    }

    @Test
    public void testWithDigitZeroFails() {
        this.withInvalidCharacterFails(this.digitSpace());
    }

    @Test
    public void testWithExponentSymbolFails() {
        this.withInvalidCharacterFails(this.exponentSymbol());
    }

    @Test
    public void testWithFractionSymbolFails() {
        this.withInvalidCharacterFails(this.fractionSymbol());
    }

    @Test
    public void testWithGroupSeparatorFails() {
        this.withInvalidCharacterFails(this.groupSeparator());
    }

    @Test
    public void testWithHourSymbolFails() {
        this.withInvalidCharacterFails(this.hour());
    }

    @Test
    public void testWithMinuteSymbolFails() {
        this.withInvalidCharacterFails(this.minute());
    }

    @Test
    public void testWithMonthSymbolFails() {
        this.withInvalidCharacterFails(this.month());
    }

    @Test
    public void testWithNumberFails() {
        this.withInvalidCharacterFails(this.number());
    }

    @Test
    public void testWithPercentSymbolFails() {
        this.withInvalidCharacterFails(this.percentSymbol());
    }

    @Test
    public void testWithSecondFails() {
        this.withInvalidCharacterFails(this.second());
    }

    @Test
    public void testWithTimeFails() {
        this.withInvalidCharacterFails(this.time());
    }

    @Test
    public void testWithYearFails() {
        this.withInvalidCharacterFails(this.year());
    }

    // Parse............................................................................................................

    @Test
    public void testParseStringEscapeMissingRepeatingCharacterFails() {
        this.parseStringFails("\\", IllegalArgumentException.class);
    }

    @Test
    public void testParseStringStarMissingRepeatingCharacterFails() {
        this.parseStringFails("*", IllegalArgumentException.class);
    }

    @Test
    public void testParseStringUnderscoreMissingRepeatingCharacterFails() {
        this.parseStringFails("_", IllegalArgumentException.class);
    }

    @Test
    public void testParseStringDatePatternFails() {
        this.parseStringFails("ddmmyyyy", IllegalArgumentException.class);
    }

    @Test
    public void testParseStringNumberPatternFails() {
        this.parseStringFails("0#00", IllegalArgumentException.class);
    }

    @Test
    public void testParseStringMultiplePatternsFails() {
        this.parseStringFails(
            "@;@",
            IllegalArgumentException.class
        );
    }

    @Test
    public void testParseAtSignAt() {
        final String text = "@";

        this.parseStringAndCheck(
            text,
            SpreadsheetTextFormatPattern.with(
                SpreadsheetFormatParserToken.text(
                    Lists.of(
                        textLiteral()
                    ),
                    text
                )
            )
        );
    }

    @Test
    public void testParseAtSignAtSeparatorFails() {
        this.parseStringFails(
            "@;",
            IllegalArgumentException.class
        );
    }

    @Test
    public void testParseAtSignAtSign() {
        final String text = "@@";

        this.parseStringAndCheck(
            text,
            SpreadsheetTextFormatPattern.with(
                SpreadsheetFormatParserToken.text(
                    Lists.of(
                        textLiteral(),
                        textLiteral()
                    ),
                    text
                )
            )
        );
    }

    @Test
    public void testParseDollarDigitDotDigit() {
        final String text = "$0.12";

        this.parseStringAndCheck(
            text,
            SpreadsheetTextFormatPattern.with(
                SpreadsheetFormatParserToken.text(
                    Lists.of(
                        textLiteral(),
                        textLiteral()
                    ),
                    text
                )
            )
        );
    }

    // patterns..........................................................................................................

    @Test
    public void testPatterns() {
        final SpreadsheetTextFormatPattern pattern = this.createPattern();

        this.patternsAndCheck2(
            pattern,
            pattern
        );
    }

    // helpers..........................................................................................................

    @Override
    SpreadsheetTextFormatPattern createPattern(final ParserToken token) {
        return SpreadsheetTextFormatPattern.with(token);
    }

    @Override
    String patternText() {
        return "\"text-literal\" @*_";
    }

    @Override
    TextSpreadsheetFormatParserToken createFormatParserToken(final List<ParserToken> tokens,
                                                             final String text) {
        return SpreadsheetFormatParserToken.text(tokens, text);
    }

    @Override
    ParserToken parseFormatParserToken(final String text) {
        return SpreadsheetFormatParsers.textFormat()
            .orFailIfCursorNotEmpty(ParserReporters.basic())
            .parse(
                TextCursors.charSequence(text),
                SpreadsheetFormatParserContexts.basic(
                    CAN_INDEXED_NAMED_COLOR,
                    InvalidCharacterExceptionFactory.POSITION
                )
            ).get();
    }

    // HasFormatter.....................................................................................................

    @Test
    public void testFormatterFormatTextPlaceholder() {
        final String text = "abc123";

        this.formatAndCheck2(
            "@",
            text,
            text
        );
    }

    // https://github.com/mP1/walkingkooka-spreadsheet/issues/1211 Formatting string with "@@" repeats string 4x should be 2x
    @Test
    public void testFormatterFormatPlaceholderPlaceholder() {
        this.formatAndCheck2(
            "@@",
            "ABC123",
            "ABC123ABC123"
        );
    }

    @Test
    public void testFormatterFormatTextLiteral() {
        this.formatAndCheck2(
            "\"text-literal-123\"",
            "xyz456",
            "text-literal-123"
        );
    }

    @Test
    public void testFormatterFormatTextLiteralTextPlaceholder() {
        this.formatAndCheck2(
            "\"text-literal\" @",
            "ABC123",
            "text-literal ABC123"
        );
    }


    @Test
    public void testFormatterFormatStar() {
        this.formatAndCheck2(
            "*1",
            "abc123",
            "11"
        );
    }

    @Test
    public void testFormatterFormatNonSpecial() {
        this.formatAndCheck2(
            " @",
            "abc123",
            " abc123"
        );
    }

    @Test
    public void testFormatterFormatIncludesColorName() {
        this.formatAndCheck2(
            "[red]@@",
            "Hello",
            SpreadsheetText.EMPTY.setText("HelloHello")
                .setColor(OPTIONAL_NAMED_COLOR_RED)
        );
    }

    @Test
    public void testFormatterFormatIncludesColorNumber() {
        this.formatAndCheck2(
            "[color44]@@",
            "Hello",
            SpreadsheetText.EMPTY.setText("HelloHello")
                .setColor(OPTIONAL_COLOR_RED) // color44 = red
        );
    }

    // zeroDigit is ignore and should never be used when formatting text
    @Override
    SpreadsheetFormatterContext createContext(final char zeroDigit) {
        return new FakeSpreadsheetFormatterContext() {

            @Override
            public boolean canConvert(final Object value,
                                      final Class<?> target) {
                return value instanceof String && target == String.class;
            }

            @Override
            public <T> Either<T, String> convert(final Object value, final Class<T> target) {
                return this.canConvert(value, target) ?
                    this.successfulConversion(
                        value.toString(),
                        target
                    ) :
                    this.failConversion(
                        value,
                        target
                    );
            }

            @Override
            public int cellCharacterWidth() {
                return 2;
            }

            @Override
            public IndexedColor indexedColor(final int index) {
                return Color.indexed(index);
            }

            @Override
            public NamedColor namedColor(final String name) {
                return Color.named(name);
            }

            @Override
            public Optional<Color> lookupColor(final Color color) {
                if (color.isIndexed()) {
                    checkEquals(
                        Color.indexed(44),
                        color,
                        "namedColor"
                    );
                    return OPTIONAL_COLOR_RED;
                }
                if (color.isNamed()) {
                    checkEquals(
                        NamedColor.RED,
                        color,
                        "namedColor"
                    );
                    return OPTIONAL_NAMED_COLOR_RED;
                }

                throw new UnsupportedOperationException();
            }

            @Override
            public JsonNode marshall(final Object value) {
                return JSON_NODE_MARSHALL_CONTEXT.marshall(value);
            }

            @Override
            public JsonNode marshallWithType(final Object value) {
                return JSON_NODE_MARSHALL_CONTEXT.marshallWithType(value);
            }

            @Override
            public JsonNode marshallCollectionWithType(final Collection<?> collection) {
                return JSON_NODE_MARSHALL_CONTEXT.marshallCollectionWithType(collection);
            }

            @Override
            public JsonNode marshallMapWithType(final Map<?, ?> map) {
                return JSON_NODE_MARSHALL_CONTEXT.marshallMapWithType(map);
            }

            @Override
            public JsonNode marshallOptional(final Optional<?> optional) {
                return JSON_NODE_MARSHALL_CONTEXT.marshallOptional(optional);
            }

            @Override
            public <T> T unmarshall(final JsonNode node,
                                    final Class<T> type) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshall(
                    node,
                    type
                );
            }

            @Override
            public <T> Optional<T> unmarshallOptional(final JsonNode node,
                                                      final Class<T> valueType) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallOptional(
                    node,
                    valueType
                );
            }

            @Override
            public <T> Optional<T> unmarshallOptionalWithType(final JsonNode node) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallOptionalWithType(node);
            }

            @Override
            public <T> List<T> unmarshallList(final JsonNode node,
                                              final Class<T> elementType) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallList(
                    node,
                    elementType
                );
            }

            @Override
            public <T> Set<T> unmarshallSet(final JsonNode node,
                                            final Class<T> elementType) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallSet(
                    node,
                    elementType
                );
            }

            @Override
            public <K, V> Map<K, V> unmarshallMap(final JsonNode node,
                                                  final Class<K> keyType,
                                                  final Class<V> valueType) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallMap(
                    node,
                    keyType,
                    valueType
                );
            }

            @Override
            public <T> T unmarshallWithType(final JsonNode node) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallWithType(node);
            }

            @Override
            public <T> List<T> unmarshallListWithType(final JsonNode node) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallListWithType(node);
            }

            @Override
            public <T> Set<T> unmarshallSetWithType(final JsonNode node) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallSetWithType(node);
            }

            @Override
            public <K, V> Map<K, V> unmarshallMapWithType(final JsonNode node) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshallMapWithType(node);
            }

            @Override
            public Optional<Class<?>> registeredType(final JsonString name) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.registeredType(name);
            }

            @Override
            public Optional<JsonString> typeName(final Class<?> type) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.typeName(type);
            }
        };
    }

    // removeColor.......................................................................................................

    @Test
    public void testRemoveColor() {
        final SpreadsheetTextFormatPattern pattern = this.createPattern("[green]@\"Hello\"");

        this.removeColorAndCheck(
            pattern,
            this.createPattern("@\"Hello\"")
        );
    }

    // setColorName.....................................................................................................

    @Test
    public void testSetColorName() {
        final SpreadsheetTextFormatPattern pattern = this.createPattern("@@@");

        this.setColorNameAndCheck(
            pattern,
            NAMED_COLOR_RED,
            "[Red]@@@"
        );
    }

    @Test
    public void testSetColorNameRemovesPreviousColor() {
        final SpreadsheetTextFormatPattern pattern = this.createPattern("[green]@@@");

        this.setColorNameAndCheck(
            pattern,
            NAMED_COLOR_RED,
            "[Red]@@@"
        );
    }

    // setColorNumber.....................................................................................................

    @Test
    public void testSetColorNumber() {
        final SpreadsheetTextFormatPattern pattern = this.createPattern("@@@");

        this.setColorNumberAndCheck(
            pattern,
            12,
            "[color 12]@@@"
        );
    }

    @Test
    public void testSetColorNumberRemovesPreviousColor() {
        final SpreadsheetTextFormatPattern pattern = this.createPattern("[green]@@@");

        this.setColorNumberAndCheck(
            pattern,
            12,
            "[color 12]@@@"
        );
    }

    // removeCondition.......................................................................................................

    @Test
    public void testRemoveConditionMissingCondition() {
        final SpreadsheetTextFormatPattern pattern = this.createPattern("@\"Hello\"");

        this.removeConditionAndCheck(
            pattern
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createPattern(),
            "text-format-pattern\n" +
                "  \"\\\"text-literal\\\" @*_\"\n"
        );
    }

    // toString.........................................................................................................

    @Test
    public void testToString2() {
        this.toStringAndCheck(
            this.createPattern("@\" Hello\""),
            "\"@\\\" Hello\\\"\""
        );
    }

    // ClassTesting.....................................................................................................

    @Override
    public Class<SpreadsheetTextFormatPattern> type() {
        return SpreadsheetTextFormatPattern.class;
    }

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<SpreadsheetTextFormatPattern, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetTextFormatPattern pattern,
                final JsonNodeMarshallContext context) -> context.marshall(pattern);
    }

    @Override
    public SpreadsheetTextFormatPattern unmarshall(final JsonNode jsonNode,
                                                   final JsonNodeUnmarshallContext context) {
        return SpreadsheetTextFormatPattern.unmarshallTextFormatPattern(jsonNode, context);
    }

    // ParseStringTesting...............................................................................................

    @Override
    public SpreadsheetTextFormatPattern parseString(final String text) {
        return SpreadsheetTextFormatPattern.parseTextFormatPattern(text);
    }
}

