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
import walkingkooka.convert.Converter;
import walkingkooka.convert.Converters;
import walkingkooka.spreadsheet.format.FakeSpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetText;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserContexts;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParsers;
import walkingkooka.spreadsheet.format.parser.TimeSpreadsheetFormatParserToken;
import walkingkooka.text.cursor.TextCursors;
import walkingkooka.text.cursor.parser.InvalidCharacterExceptionFactory;
import walkingkooka.text.cursor.parser.ParserReporters;
import walkingkooka.text.cursor.parser.ParserToken;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.expression.convert.TreeConverters;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonString;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.math.MathContext;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SpreadsheetTimeFormatPatternTest extends SpreadsheetFormatPatternTestCase<SpreadsheetTimeFormatPattern,
    TimeSpreadsheetFormatParserToken> {

    @Test
    public void testWithDateFails() {
        this.withInvalidCharacterFails(this.date());
    }

    @Test
    public void testWithCurrencyFails() {
        this.withInvalidCharacterFails(this.currency());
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
    public void testWithDigitFails() {
        this.withInvalidCharacterFails(this.digit());
    }

    @Test
    public void testWithDigitSpaceFails() {
        this.withInvalidCharacterFails(this.digitSpace());
    }

    @Test
    public void testWithExponentSymbolFails() {
        this.withInvalidCharacterFails(this.exponentSymbol());
    }

    @Test
    public void testWithGroupSeparatorFails() {
        this.withInvalidCharacterFails(this.groupSeparator());
    }

    @Test
    public void testWithPercentSymbolFails() {
        this.withInvalidCharacterFails(this.percentSymbol());
    }

    @Test
    public void testWithNumberFails() {
        this.withInvalidCharacterFails(this.number());
    }

    @Test
    public void testWithYearFails() {
        this.withInvalidCharacterFails(this.year());
    }

    // Parse............................................................................................................

    @Test
    public void testParseStringDatePatternFails() {
        this.parseStringFails("ddmmyyyy", IllegalArgumentException.class);
    }

    @Test
    public void testParseStringNumberPatternFails() {
        this.parseStringFails("0#00", IllegalArgumentException.class);
    }

    // helpers..........................................................................................................

    @Override
    SpreadsheetTimeFormatPattern createPattern(final ParserToken token) {
        return SpreadsheetTimeFormatPattern.with(token);
    }

    @Override
    String patternText() {
        return "hh:mm:ss.000 A/P \"text-literal\" \\!";
    }

    @Override
    TimeSpreadsheetFormatParserToken createFormatParserToken(final List<ParserToken> tokens,
                                                             final String text) {
        return SpreadsheetFormatParserToken.time(tokens, text);
    }

    @Override
    ParserToken parseFormatParserToken(final String text) {
        return SpreadsheetFormatParsers.timeFormat()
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
    public void testFormatterFormatTextLiteral() {
        this.formatAndCheck2(
            "\"abc\"",
            LocalTime.of(12, 58, 59),
            "abc"
        );
    }

    @Test
    public void testFormatterFormatCharacterLiteral() {
        this.formatAndCheck2(
            ":,",
            LocalTime.of(12, 58, 59),
            ":,"
        );
    }

    @Test
    public void testFormatterH1() {
        this.formatAndCheck2(
            "h",
            LocalTime.of(1, 58, 59),
            "1"
        );
    }

    @Test
    public void testFormatterH2() {
        this.formatAndCheck2(
            "h",
            LocalTime.of(12, 58, 59),
            "12"
        );
    }

    @Test
    public void testFormatterHh1() {
        this.formatAndCheck2(
            "hh",
            LocalTime.of(1, 58, 59),
            "01"
        );
    }

    @Test
    public void testFormatterHh2() {
        this.formatAndCheck2(
            "hh",
            LocalTime.of(12, 58, 59),
            "12"
        );
    }

    @Test
    public void testFormatterHhh() {
        this.formatAndCheck2(
            "hhh",
            LocalTime.of(12, 58, 59),
            "12"
        );
    }

    @Test
    public void testFormatterHM1() {
        this.formatAndCheck2(
            "hm",
            LocalTime.of(12, 1, 59),
            "121"
        );
    }

    @Test
    public void testFormatterHM2() {
        this.formatAndCheck2(
            "hm",
            LocalTime.of(12, 58, 59),
            "1258"
        );
    }

    @Test
    public void testFormatterHMm1() {
        this.formatAndCheck2(
            "hmm",
            LocalTime.of(12, 1, 59),
            "1201"
        );
    }

    @Test
    public void testFormatterHMm2() {
        this.formatAndCheck2(
            "hmm",
            LocalTime.of(12, 58, 59),
            "1258"
        );
    }

    @Test
    public void testFormatterHMmm() {
        this.formatAndCheck2(
            "hmmm",
            LocalTime.of(12, 58, 59),
            "1258"
        );
    }

    @Test
    public void testFormatterHMmmap() {
        this.formatAndCheck2(
            "hmmma/p",
            LocalTime.of(12, 58, 59),
            "1258q"
        );
    }

    @Test
    public void testFormatterHMmmap2() {
        this.formatAndCheck2(
            "hmmma/p",
            LocalTime.of(23, 58, 59),
            "1158r"
        );
    }

    @Test
    public void testFormatterHMmmAP() {
        this.formatAndCheck2(
            "hmmmA/P",
            LocalTime.of(12, 58, 59),
            "1258Q"
        );
    }

    @Test
    public void testFormatterHMmmaP() {
        this.formatAndCheck2(
            "hmmma/P",
            LocalTime.of(12, 58, 59),
            "1258q"
        );
    }

    @Test
    public void testFormatterHMmmampm() {
        this.formatAndCheck2(
            "hmmmam/pm",
            LocalTime.of(12, 58, 59),
            "1258qam"
        );
    }

    @Test
    public void testFormatterHMmmampm2() {
        this.formatAndCheck2(
            "hmmmam/pm",
            LocalTime.of(23, 58, 59),
            "1158rpm"
        );
    }

    @Test
    public void testFormatterS1() {
        this.formatAndCheck2(
            "s",
            LocalTime.of(12, 58, 1),
            "1"
        );
    }

    @Test
    public void testFormatterS2() {
        this.formatAndCheck2(
            "s",
            LocalTime.of(12, 58, 59),
            "59"
        );
    }

    @Test
    public void testFormatterSs1() {
        this.formatAndCheck2(
            "ss",
            LocalTime.of(12, 58, 1),
            "01"
        );
    }

    @Test
    public void testFormatterSs2() {
        this.formatAndCheck2(
            "ss",
            LocalTime.of(12, 58, 59),
            "59"
        );
    }

    @Test
    public void testFormatterSss() {
        this.formatAndCheck2(
            "sss",
            LocalTime.of(12, 58, 59),
            "59"
        );
    }

    @Test
    public void testFormatterSssDot() {
        this.formatAndCheck2(
            "sss.",
            LocalTime.of(12, 58, 59, 12345678),
            "59"
        );
    }

    @Test
    public void testFormatterSssDotZero() {
        this.formatAndCheck2(
            "sss.0",
            LocalTime.of(12, 58, 59, 123456789),
            "59D1"
        );
    }

    @Test
    public void testFormatterSssDotZeroZero() {
        this.formatAndCheck2(
            "sss.00",
            LocalTime.of(12, 58, 59, 123456789),
            "59D12"
        );
    }

    @Test
    public void testFormatterSssDotZeroZero2() {
        this.formatAndCheck2(
            "sss.00",
            LocalTime.of(12, 58, 59),
            "59D00"
        );
    }

    @Test
    public void testFormatterSssDotZeroZeroZero() {
        this.formatAndCheck2(
            "sss.000",
            LocalTime.of(12, 58, 59, 123456789),
            "59D123"
        );
    }

    @Test
    public void testFormatterFormatHhmmssDot0000() {
        this.formatAndCheck2(
            "hhmmss.0000",
            LocalTime.of(12, 58, 59, 123456789),
            "125859D1235"
        );
    }

    @Test
    public void testFormatterFormatIncludesColorName() {
        this.formatAndCheck2(
            "[red]hhmmss",
            LocalTime.of(12, 58, 59),
            SpreadsheetText.EMPTY.setText("125859")
                .setColor(OPTIONAL_NAMED_COLOR_RED)
        );
    }

    @Test
    public void testFormatterFormatIncludesColorNumber() {
        this.formatAndCheck2(
            "[color44]hhmmss",
            LocalTime.of(12, 58, 59),
            SpreadsheetText.EMPTY.setText("125859")
                .setColor(OPTIONAL_COLOR_INDEX_44)
        );
    }

    @Test
    public void testFormatterFormatIncludesColorNumberUsingArabicZeroDigit() {
        this.formatAndCheck2(
            "[color44]hhmmss.000",
            LocalTime.of(12, 58, 59, 123456789),
            ARABIC_ZERO_DIGIT,
            SpreadsheetText.EMPTY.setText(
                    arabicDigit(1) +
                        arabicDigit(2) +
                        arabicDigit(5) +
                        arabicDigit(8) +
                        arabicDigit(5) +
                        arabicDigit(9) +
                        'D' + // decimal separator
                        arabicDigit(1) +
                        arabicDigit(2) +
                        arabicDigit(3)
                )
                .setColor(OPTIONAL_COLOR_INDEX_44)
        );
    }

    @Test
    public void testFormatterGeneral() {
        this.formatAndCheck2(
            "General",
            LocalTime.of(12, 58, 59),
            "0D540960648"
        );
    }

    @Test
    public void testFormatterGeneralWithArabicZeroDigit() {
        this.formatAndCheck2(
            "General",
            LocalTime.of(12, 58, 59),
            ARABIC_ZERO_DIGIT,
            arabicDigit(0) +
                "D" +
                arabicDigit(5) +
                arabicDigit(4) +
                arabicDigit(0) +
                arabicDigit(9) +
                arabicDigit(6) +
                arabicDigit(0) +
                arabicDigit(6) +
                arabicDigit(4) +
                arabicDigit(8)
        );
    }

    @Override
    SpreadsheetFormatterContext createContext(final char zeroDigit) {
        return new FakeSpreadsheetFormatterContext() {

            @Override
            public boolean canConvert(final Object value,
                                      final Class<?> target) {
                return this.converter.canConvert(
                    value,
                    target,
                    this
                );
            }

            @Override
            public <T> Either<T, String> convert(final Object value,
                                                 final Class<T> target) {
                return this.converter.convert(
                    value,
                    target,
                    this
                );
            }

            private final Converter<FakeSpreadsheetFormatterContext> converter = Converters.collection(
                Lists.of(
                    TreeConverters.toNumberOrExpressionNumber(
                        Converters.localTimeToNumber()
                    ),
                    Converters.localTimeToLocalDateTime()
                )
            );

            @Override
            public String ampm(final int hourOfDay) {
                return hourOfDay < 13 ?
                    "QAM" :
                    "RPM";
            }

            @Override
            public int decimalNumberDigitCount() {
                return DEFAULT_NUMBER_DIGIT_COUNT;
            }

            @Override
            public char decimalSeparator() {
                return 'D';
            }

            @Override
            public ExpressionNumberKind expressionNumberKind() {
                return ExpressionNumberKind.BIG_DECIMAL;
            }

            @Override
            public MathContext mathContext() {
                return MathContext.DECIMAL128;
            }

            @Override
            public char zeroDigit() {
                return zeroDigit;
            }

            @Override
            public Optional<Color> lookupColor(final Color color) {
                if (color.isIndexed()) {
                    checkEquals(
                        COLOR_INDEX_44,
                        color,
                        "namedColor"
                    );
                    return OPTIONAL_COLOR_44;
                }
                if (color.isNamed()) {
                    checkEquals(
                        NAMED_COLOR_RED,
                        color,
                        "namedColor"
                    );
                    return OPTIONAL_COLOR_RED;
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

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            this.createPattern(),
            "time-format-pattern\n" +
                "  \"hh:mm:ss.000 A/P \\\"text-literal\\\" \\\\!\"\n"
        );
    }

    // patterns..........................................................................................................

    @Test
    public void testPatterns() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("hh:mm:ss");

        this.patternsAndCheck2(
            pattern,
            Lists.of(pattern)
        );
    }

    @Test
    public void testPatternsWithColor() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("[green]hh:mm:ss");

        this.patternsAndCheck(
            pattern,
            "[green]hh:mm:ss"
        );
    }

    // removeColor.......................................................................................................

    @Test
    public void testRemoveColor() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("[green]hh:mm:ss");

        this.removeColorAndCheck(
            pattern,
            this.createPattern("hh:mm:ss")
        );
    }

    // setColorName.....................................................................................................

    @Test
    public void testSetColorName() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("hh:mm:ss");

        this.setColorNameAndCheck(
            pattern,
            NAMED_COLOR_RED,
            "[Red]hh:mm:ss"
        );
    }

    @Test
    public void testSetColorNameRemovesPreviousColor() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("[green]hh:mm:ss");

        this.setColorNameAndCheck(
            pattern,
            NAMED_COLOR_RED,
            "[Red]hh:mm:ss"
        );
    }

    // setColorNumber.....................................................................................................

    @Test
    public void testSetColorNumber() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("hh:mm:ss");

        this.setColorNumberAndCheck(
            pattern,
            12,
            "[color 12]hh:mm:ss"
        );
    }

    @Test
    public void testSetColorNumberRemovesPreviousColor() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("[green]hh:mm:ss");

        this.setColorNumberAndCheck(
            pattern,
            12,
            "[color 12]hh:mm:ss"
        );
    }

    // removeCondition..................................................................................................

    @Test
    public void testRemoveConditionMissingCondition() {
        final SpreadsheetTimeFormatPattern pattern = this.createPattern("hh:mm:ss");

        this.removeConditionAndCheck(
            pattern
        );
    }

    // ClassTesting.....................................................................................................

    @Override
    public Class<SpreadsheetTimeFormatPattern> type() {
        return SpreadsheetTimeFormatPattern.class;
    }

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<SpreadsheetTimeFormatPattern, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetTimeFormatPattern pattern,
                final JsonNodeMarshallContext context) -> context.marshall(pattern);
    }

    @Override
    public SpreadsheetTimeFormatPattern unmarshall(final JsonNode jsonNode,
                                                   final JsonNodeUnmarshallContext context) {
        return SpreadsheetTimeFormatPattern.unmarshallTimeFormatPattern(jsonNode, context);
    }

    // ParseStringTesting...............................................................................................

    @Override
    public SpreadsheetTimeFormatPattern parseString(final String text) {
        return SpreadsheetTimeFormatPattern.parseTimeFormatPattern(text);
    }
}

