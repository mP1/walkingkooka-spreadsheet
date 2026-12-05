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
import walkingkooka.convert.Converter;
import walkingkooka.convert.Converters;
import walkingkooka.spreadsheet.format.FakeSpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserContext;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParsers;
import walkingkooka.spreadsheet.format.parser.TimeSpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.formula.parser.SpreadsheetFormulaParserToken;
import walkingkooka.spreadsheet.formula.parser.TimeSpreadsheetFormulaParserToken;
import walkingkooka.text.cursor.parser.Parser;
import walkingkooka.text.cursor.parser.ParserToken;
import walkingkooka.tree.expression.convert.TreeConverters;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonString;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SpreadsheetTimeParsePatternTest extends SpreadsheetParsePatternTestCase<SpreadsheetTimeParsePattern,
    TimeSpreadsheetFormatParserToken,
    TimeSpreadsheetFormulaParserToken,
    LocalTime> {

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
    public void testWithNumberFails() {
        this.withInvalidCharacterFails(this.number());
    }

    @Test
    public void testWithPercentSymbolFails() {
        this.withInvalidCharacterFails(this.percentSymbol());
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

    // parser...........................................................................................................

    @Test
    public void testParserToString2() {
        final String pattern = "hh:mm:ss";
        this.toStringAndCheck(
            SpreadsheetTimeParsePattern.parseTimeParsePattern(pattern).parser(),
            '"' + pattern + '"'
        );
    }

    @Test
    public void testParseHour9() {
        this.parseAndCheck2(
            "h",
            "9",
            hour9()
        );
    }

    @Test
    public void testParseHourHour9() {
        this.parseAndCheck2(
            "hh",
            "9",
            hour9()
        );
    }

    @Test
    public void testParseHour9Colon() {
        this.parseAndCheck2(
            "h:",
            "9:",
            hour9(),
            colon()
        );
    }

    @Test
    public void testParseHour11() {
        this.parseAndCheck2(
            "hh",
            "11",
            hour11()
        );
    }

    @Test
    public void testParseHourMinutes() {
        this.parseAndCheck2(
            "hh:mm",
            "11:58",
            hour11(),
            colon(),
            minute58()
        );
    }

    @Test
    public void testParseHourMinutesSeconds() {
        this.parseAndCheck2(
            "hh:mm:ss",
            "11:58:59",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59()
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal() {
        this.parseAndCheck2(
            "hh:mm:ss.",
            "9:58:59" + DECIMAL,
            hour9(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator()
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal2() {
        this.parseAndCheck2(
            "hh:mm:ss.",
            "13:58:59" + DECIMAL,
            hour13(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator()
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal1Millis() {
        this.parseAndCheck2(
            "hh:mm:ss.0",
            "11:58:59" + DECIMAL + "1",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            milli(100_000_000, "1")
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal1Millis2() {
        this.parseAndCheck2(
            "hh:mm:ss.0",
            "11:58:59" + DECIMAL,
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator()
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal2Millis() {
        this.parseAndCheck2(
            "hh:mm:ss.00",
            "11:58:59" + DECIMAL + "12",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            SpreadsheetFormulaParserToken.millisecond(120_000_000, "12")
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal3Millis() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
            "11:58:59" + DECIMAL + "123",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            SpreadsheetFormulaParserToken.millisecond(123_000_000, "123")
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal3Millis2() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
            "11:58:59" + DECIMAL + "12",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            SpreadsheetFormulaParserToken.millisecond(120_000_000, "12")
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal3Millis3() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
            "11:58:59" + DECIMAL + "1",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            SpreadsheetFormulaParserToken.millisecond(100_000_000, "1")
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal3Millis4() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
            "11:58:59" + DECIMAL,
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator()
        );
    }

    @Test
    public void testParseHourMinutesSecondsDecimal3Millis5() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
            "11:58:59",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59()
        );
    }

    @Test
    public void testParseHourMinutesAm() {
        this.parseAndCheck2(
            "hh:mm AM/PM",
            "11:58 AM",
            hour11(),
            colon(),
            minute58(),
            whitespace1(),
            am()
        );
    }

    @Test
    public void testParseHourMinutesPm() {
        this.parseAndCheck2(
            "hh:mm AM/PM",
            "11:58 PM",
            hour11(),
            colon(),
            minute58(),
            whitespace1(),
            pm()
        );
    }

    @Test
    public void testParseHourMinutesSecondsAmpm() {
        this.parseAndCheck2(
            "hh:mm:ss AM/PM",
            "11:58:59 PM",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            whitespace1(),
            pm()
        );
    }

    @Test
    public void testParseHourMinutesSecondsMillisAmpm() {
        this.parseAndCheck2(
            "hh:mm:ss.0 AM/PM",
            "11:58:59" + DECIMAL + "1 PM",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            milli(100_000_000, "1"),
            whitespace1(),
            pm()
        );
    }

    @Test
    public void testParseHourDefaultsMinutes() {
        this.parseAndCheck2(
            "hh",
            "11",
            hour11()
        );
    }

    @Test
    public void testParsePatternTrailingSeparator() {
        this.parseAndCheck2(
            "hh;",
            "11",
            hour11()
        );
    }

    @Test
    public void testParseHourMultiplePatterns() {
        this.parseAndCheck2(
            "\"A\"hhmmss;\"B\"hhmmss",
            "B115859",
            textLiteral("B"),
            hour11(),
            minute58(),
            second59()
        );
    }

    @Test
    public void testParseHourMultiplePatternsTrailingSeparator() {
        this.parseAndCheck2(
            "\"A\"hhmmss;\"B\"hhmmss;",
            "B115859",
            textLiteral("B"),
            hour11(),
            minute58(),
            second59()
        );
    }

    @Test
    public void testParseHourCommaMinutesCommaSecondsCommaSeparator() {
        this.parseAndCheck2(
            "hh,mm,ss;",
            "11,58,59",
            hour11(),
            comma(),
            minute58(),
            comma(),
            second59()
        );
    }

    @Test
    public void testParseHourCommaMinutesCommaSecondsComma() {
        this.parseAndCheck2(
            "hh,mm,ss",
            "11,58,59",
            hour11(),
            comma(),
            minute58(),
            comma(),
            second59()
        );
    }

    @Test
    public void testParseHourBackslashEscaped() {
        this.parseAndCheck2(
            "hh\\hmm\\mss\\s",
            "11h58m59s",
            hour11(),
            textLiteral("h"),
            minute58(),
            textLiteral("m"),
            second59(),
            textLiteral("s")
        );
    }

    @Test
    public void testParseSeconds9() {
        this.parseAndCheck2(
            "s",
            "9",
            second9()
        );
    }

    @Test
    public void testParseSeconds59() {
        this.parseAndCheck2(
            "ss",
            "59",
            second59()
        );
    }

    @Test
    public void testParseSecondsDecimalSeparator() {
        this.parseAndCheck2(
            "s.",
            "9" + DECIMAL,
            second9(),
            decimalSeparator()
        );
    }

    // general........................................................................................................

    @Test
    public void testConvertTimeFails() {
        this.convertFails2("hhmmss",
            "12345!");
    }

    @Test
    public void testConvertHourMinutesOnlyPattern() {
        this.convertAndCheck2("hh:mm",
            "11:59",
            LocalTime.of(11, 59));
    }

    @Test
    public void testConvertHourMinutesSecondsOnlyPattern() {
        this.convertAndCheck2("hh:mm:ss",
            "11:58:59",
            LocalTime.of(11, 58, 59));
    }

    @Test
    public void testConvertHourMinutesSecondsAmpmOnlyPattern() {
        this.convertAndCheck2("hh:mm:ss AM/PM",
            "11:58:59 PM",
            LocalTime.of(23, 58, 59));
    }

    @Test
    public void testConvertHourDefaultsMinutes() {
        this.convertAndCheck2("hh",
            "11",
            LocalTime.of(11, 0, 0));
    }

    @Test
    public void testConvertHourMultiplePatterns() {
        this.convertAndCheck2("\"A\"hhmmss;\"B\"hhmmss",
            "B115859",
            LocalTime.of(11, 58, 59));
    }

    // parse............................................................................................................

    @Test
    public void testParseTime() {
        this.checkEquals(
            LocalTime.of(12, 58, 59),
            this.createPattern("hh/mm/ss AM/PM")
                .parse(
                    "12/58/59 AM",
                    this.parserContext()
                )
        );
    }

    @Test
    public void testParseTimeWithArabicSpreadsheetParserContext() {
        this.checkEquals(
            LocalTime.of(12, 58, 59),
            this.createPattern("hh/mm/ss")
                .parse(
                    arabicDigits(12) +
                        "/" +
                        arabicDigits(58) +
                        "/" +
                        arabicDigits(59),
                    this.parserContext(ARABIC_DECIMAL_NUMBER_CONTEXT)
                )
        );
    }

    @Test
    public void testParseTimeWithTwoPatterns() {
        this.checkEquals(
            LocalTime.of(12, 58, 59),
            this.createPattern("hh;hh/mm/ss AM/PM")
                .parse(
                    "12/58/59 AM",
                    this.parserContext()
                )
        );
    }

    @Test
    public void testParseTimeWithTwoPatterns2() {
        this.checkEquals(
            LocalTime.of(12, 58, 59),
            this.createPattern("hh/mm/ss AM/PM;hh")
                .parse(
                    "12/58/59 AM",
                    this.parserContext()
                )
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            SpreadsheetPattern.parseTimeParsePattern("hhmm"),
            "time-parse-pattern\n" +
                "  \"hhmm\"\n"
        );
    }

    @Test
    public void testTreePrintWithSeparator() {
        final String pattern = "hhmmss;";

        this.treePrintAndCheck(
            this.createPattern(pattern),
            "time-parse-pattern\n" +
                "  \"hhmmss\" ;\n"
        );
    }

    @Test
    public void testTreePrintSeveralPatterns() {
        final String pattern = "hhmm;hhmmss";

        this.treePrintAndCheck(
            this.createPattern(pattern),
            "time-parse-pattern\n" +
                "  \"hhmm\" ;\n" +
                "  \"hhmmss\"\n"
        );
    }

    @Test
    public void testTreePrintSeveralPatternsAndSeparator() {
        final String pattern = "hhmm;hhmmss;";

        this.treePrintAndCheck(
            this.createPattern(pattern),
            "time-parse-pattern\n" +
                "  \"hhmm\" ;\n" +
                "  \"hhmmss\" ;\n"
        );
    }

    // patterns..........................................................................................................

    @Test
    public void testPatterns() {
        final SpreadsheetTimeParsePattern pattern = this.createPattern("hh:mm:ss");

        this.patternsAndCheck2(
            pattern,
            Lists.of(pattern)
        );
    }

    @Test
    public void testPatternsTwo() {
        final SpreadsheetTimeParsePattern pattern = this.createPattern("hh:mm:ss;hh:mm");

        this.patternsAndCheck(
            pattern,
            "hh:mm:ss",
            "hh:mm"
        );
    }

    @Test
    public void testPatternsThree() {
        final SpreadsheetTimeParsePattern pattern = this.createPattern("hh:mm:ss;hh:mm;hh");

        this.patternsAndCheck(
            pattern,
            "hh:mm:ss",
            "hh:mm",
            "hh"
        );
    }

    // formatter........................................................................................................

    @Test
    public void testFormatter() {
        this.formatAndCheck2(
            "hmmss.000;",
            LocalTime.of(12, 58, 59, 123000000),
            "125859D123"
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
            public char decimalSeparator() {
                return 'D';
            }

            @Override
            public char zeroDigit() {
                return zeroDigit;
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

    // helpers..........................................................................................................

    @Override
    SpreadsheetTimeParsePattern createPattern(final ParserToken token) {
        return SpreadsheetTimeParsePattern.with(token);
    }

    @Override
    String patternText() {
        return "hh:mm:ss.000 A/P \"text-literal\" \\!";
    }

    @Override
    Parser<SpreadsheetFormatParserContext> parser() {
        return SpreadsheetFormatParsers.timeParse();
    }

    @Override
    TimeSpreadsheetFormatParserToken createFormatParserToken(final List<ParserToken> tokens,
                                                             final String text) {
        return SpreadsheetFormatParserToken.time(tokens, text);
    }

    @Override
    TimeSpreadsheetFormulaParserToken parent(final List<ParserToken> tokens,
                                             final String text) {
        return SpreadsheetFormulaParserToken.time(tokens, text);
    }

    @Override
    Class<LocalTime> targetType() {
        return LocalTime.class;
    }

    // ClassTesting.....................................................................................................

    @Override
    public Class<SpreadsheetTimeParsePattern> type() {
        return SpreadsheetTimeParsePattern.class;
    }

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<SpreadsheetTimeParsePattern, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetTimeParsePattern pattern,
                final JsonNodeMarshallContext context) -> context.marshall(pattern);
    }

    @Override
    public SpreadsheetTimeParsePattern unmarshall(final JsonNode jsonNode,
                                                  final JsonNodeUnmarshallContext context) {
        return SpreadsheetTimeParsePattern.unmarshallTimeParsePattern(jsonNode, context);
    }

    // ParseStringTesting...............................................................................................

    @Override
    public SpreadsheetTimeParsePattern parseString(final String text) {
        return SpreadsheetTimeParsePattern.parseTimeParsePattern(text);
    }
}

