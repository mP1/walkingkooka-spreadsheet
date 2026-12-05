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
import walkingkooka.spreadsheet.format.parser.DateTimeSpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserContext;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParsers;
import walkingkooka.spreadsheet.formula.parser.DateTimeSpreadsheetFormulaParserToken;
import walkingkooka.spreadsheet.formula.parser.SpreadsheetFormulaParserToken;
import walkingkooka.text.cursor.parser.Parser;
import walkingkooka.text.cursor.parser.ParserToken;
import walkingkooka.tree.expression.convert.TreeConverters;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonString;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshaller;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SpreadsheetDateTimeParsePatternTest extends SpreadsheetParsePatternTestCase<SpreadsheetDateTimeParsePattern,
    DateTimeSpreadsheetFormatParserToken,
    DateTimeSpreadsheetFormulaParserToken,
    LocalDateTime> {

    @Test
    public void testWithCurrencyFails() {
        this.withInvalidCharacterFails(this.currency());
    }

    @Test
    public void testWithDateFails() {
        this.withInvalidCharacterFails(this.date());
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
    public void testWithTimeFails() {
        this.withInvalidCharacterFails(this.time());
    }

    // ParseString.......................................................................................................

    @Test
    public void testParseStringNumberPatternFails() {
        this.parseStringFails("0#00", IllegalArgumentException.class);
    }

    // parser...........................................................................................................

    @Test
    public void testParseDateTimeFails() {
        this.parseFails2("hhmmss ddmmss",
            "12345!");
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
    public void testParseHourMinutesSecondsMillis() {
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
    public void testParseHourMinutesSeconds2Millis() {
        this.parseAndCheck2(
            "hh:mm:ss.00",
            "11:58:59" + DECIMAL + "12",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            milli(120_000_000, "12")
        );
    }

    @Test
    public void testParseHourMinutesSeconds3Millis() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
            "11:58:59" + DECIMAL + "123",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            milli(123_000_000, "123")
        );
    }

    @Test
    public void testParseHourMinutesSeconds3Millis2() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
            "11:58:59" + DECIMAL + "12",
            hour11(),
            colon(),
            minute58(),
            colon(),
            second59(),
            decimalSeparator(),
            milli(120_000_000, "12")
        );
    }

    @Test
    public void testParseHourMinutesSeconds3Millis3() {
        this.parseAndCheck2(
            "hh:mm:ss.000",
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
    public void testParseHourMinutesSeconds3Millis4() {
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
    public void testParseDateTimeYearMonthDay() {
        this.parseAndCheck2(
            "yyyymmdd",
            "20001231",
            year2000(),
            month12(),
            day31()
        );
    }

    @Test
    public void testParseDateTimeYear() {
        this.parseAndCheck2(
            "yyyy",
            "2000",
            year2000()
        );
    }

    @Test
    public void testParseDateTimeYearMonth() {
        this.parseAndCheck2(
            "yyyymm",
            "200012",
            year2000(),
            month12()
        );
    }

    @Test
    public void testParseDateTrailingSeparator() {
        this.parseAndCheck2(
            "yyyymm;",
            "200012",
            year2000(),
            month12()
        );
    }

    @Test
    public void testParseDateTimeMultiplePatterns() {
        this.parseAndCheck2(
            "\"A\"ddmmyyyy hhmmss;\"B\"ddmmyyyy hhmmss",
            "B31122000 115859",
            textLiteral("B"),
            day31(),
            month12(),
            year2000(),
            whitespace1(),
            hour11(),
            minute58(),
            second59()
        );
    }

    @Test
    public void testParseDateTimeMultiplePatternsTrailingSeparator() {
        this.parseAndCheck2(
            "\"A\"ddmmyyyy hhmmss;\"B\"ddmmyyyy hhmmss;",
            "B31122000 115859",
            textLiteral("B"),
            day31(),
            month12(),
            year2000(),
            whitespace1(),
            hour11(),
            minute58(),
            second59()
        );
    }

    @Test
    public void testParseDateTimeCommas() {
        this.parseAndCheck2(
            "dd,mm,yyyy,hh,mm,ss",
            "31,12,2000,11,58,59",
            day31(),
            comma(),
            month12(),
            comma(),
            year2000(),
            comma(),
            hour11(),
            comma(),
            minute58(),
            comma(),
            second59()
        );
    }

    @Test
    public void testParseDateBackslashEscaped() {
        this.parseAndCheck2(
            "dd\\dmmm\\myyyy\\yhh\\hmm\\mss\\s",
            "31dDecm2000y11h58m59s",
            day31(),
            textLiteral("d"),
            monthDec(),
            textLiteral("m"),
            year2000(),
            textLiteral("y"),
            hour11(),
            textLiteral("h"),
            minute58(),
            textLiteral("m"),
            second59(),
            textLiteral("s")
        );
    }

    // general........................................................................................................

    @Test
    public void testConvertDateTimeFails() {
        this.convertFails2("hhmmss ddmmss",
            "12345!");
    }

    @Test
    public void testConvertHourMinutesOnlyPattern() {
        this.convertAndCheck2("hh:mm",
            "11:59",
            LocalDateTime.of(DEFAULT_YEAR, 1, 1, 11, 59));
    }

    @Test
    public void testConvertHourMinutesSecondsOnlyPattern() {
        this.convertAndCheck2("hh:mm:ss",
            "11:58:59",
            LocalDateTime.of(DEFAULT_YEAR, 1, 1, 11, 58, 59));
    }

    @Test
    public void testConvertHourMinutesSecondsAmpmOnlyPattern() {
        this.convertAndCheck2("hh:mm:ss AM/PM",
            "11:58:59 PM",
            LocalDateTime.of(DEFAULT_YEAR, 1, 1, 23, 58, 59));
    }

    @Test
    public void testConvertHourDefaultsMinutes() {
        this.convertAndCheck2("hh",
            "11",
            LocalDateTime.of(DEFAULT_YEAR, 1, 1, 11, 0, 0));
    }

    @Test
    public void testConvertDateTimeYearMonthDay() {
        this.convertAndCheck2("yyyymmdd",
            "20001231",
            LocalDateTime.of(2000, 12, 31, 0, 0, 0));
    }

    @Test
    public void testConvertDateTimeYear() {
        this.convertAndCheck2("yyyy",
            "2000",
            LocalDateTime.of(2000, 1, 1, 0, 0, 0));
    }

    @Test
    public void testConvertDateTimeYearMonth() {
        this.convertAndCheck2("yyyymm",
            "200012",
            LocalDateTime.of(2000, 12, 1, 0, 0, 0));
    }

    @Test
    public void testConvertDateTimeMultiplePatterns() {
        this.convertAndCheck2("\"A\"ddmmyyyy hhmmss;\"B\"ddmmyyyy hhmmss",
            "B31122000 115859",
            LocalDateTime.of(2000, 12, 31, 11, 58, 59));
    }

    // parse............................................................................................................

    @Test
    public void testParseDateTime() {
        this.checkEquals(
            LocalDateTime.of(1999, 12, 31, 12, 58),
            this.createPattern("yyyy/mm/dd/hh/mm")
                .parse(
                    "1999/12/31/12/58",
                    this.parserContext()
                )
        );
    }

    @Test
    public void testParseDateTimeWithArabicSpreadsheetParserContext() {
        this.checkEquals(
            LocalDateTime.of(1999, 12, 31, 12, 58),
            this.createPattern("yyyy/mm/dd/hh/mm")
                .parse(
                    arabicDigits(1999) +
                        "/" +
                        arabicDigits(12) +
                        "/" +
                        arabicDigits(31) +
                        "/" +
                        arabicDigits(12) +
                        "/" +
                        arabicDigits(58),
                    this.parserContext(ARABIC_DECIMAL_NUMBER_CONTEXT)
                )
        );
    }

    @Test
    public void testParseDateTimeWithTwoPatterns() {
        this.checkEquals(
            LocalDateTime.of(1999, 12, 31, 12, 58),
            this.createPattern("yyyy;yyyy/mm/dd/hh/mm")
                .parse(
                    "1999/12/31/12/58",
                    this.parserContext()
                )
        );
    }

    // TreePrintable....................................................................................................

    @Test
    public void testTreePrint() {
        this.treePrintAndCheck(
            SpreadsheetPattern.parseDateTimeParsePattern("ddmmyyhhmmss"),
            "date-time-parse-pattern\n" +
                "  \"ddmmyyhhmmss\"\n"
        );
    }

    @Test
    public void testTreePrintWithSeparator() {
        final String pattern = "dd/mm/yyyy;";

        this.treePrintAndCheck(
            this.createPattern(pattern),
            "date-time-parse-pattern\n" +
                "  \"dd/mm/yyyy\" ;\n"
        );
    }

    @Test
    public void testTreePrintSeveralPatterns() {
        final String pattern = "dd/mm/yyyy;dd/mmm/yyyy";

        this.treePrintAndCheck(
            this.createPattern(pattern),
            "date-time-parse-pattern\n" +
                "  \"dd/mm/yyyy\" ;\n" +
                "  \"dd/mmm/yyyy\"\n"
        );
    }

    @Test
    public void testTreePrintSeveralPatternsAndSeparator() {
        final String pattern = "dd/mm/yyyy;dd/mmm/yyyy;";

        this.treePrintAndCheck(
            this.createPattern(pattern),
            "date-time-parse-pattern\n" +
                "  \"dd/mm/yyyy\" ;\n" +
                "  \"dd/mmm/yyyy\" ;\n"
        );
    }

    // patterns..........................................................................................................

    @Test
    public void testPatterns() {
        final SpreadsheetDateTimeParsePattern pattern = this.createPattern("dd/mm/yyyy hh:mm:ss");

        this.patternsAndCheck2(
            pattern,
            pattern
        );
    }

    @Test
    public void testPatternsTwo() {
        final SpreadsheetDateTimeParsePattern pattern = this.createPattern("hh:mm:ss;hh:mm");

        this.patternsAndCheck(
            pattern,
            "hh:mm:ss",
            "hh:mm"
        );
    }

    @Test
    public void testPatternsThree() {
        final SpreadsheetDateTimeParsePattern pattern = this.createPattern("hh:mm:ss;hh:mm;hh");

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
            "ddmmyyyyhhmmss;",
            LocalDateTime.of(2000, 12, 31, 12, 58, 59),
            "31122000125859"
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
                        Converters.localDateTimeToNumber()
                    ),
                    Converters.simple()
                )
            );

            @Override
            public char zeroDigit() {
                return '0';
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

    // helpers.........................................................................................................

    @Override
    SpreadsheetDateTimeParsePattern createPattern(final ParserToken token) {
        return SpreadsheetDateTimeParsePattern.with(token);
    }

    @Override
    String patternText() {
        return "dd/mm/yyyy hh:mm:ss.000 A/P \"text-literal\" \\!";
    }

    @Override
    Parser<SpreadsheetFormatParserContext> parser() {
        return SpreadsheetFormatParsers.dateTimeParse();
    }

    @Override
    DateTimeSpreadsheetFormatParserToken createFormatParserToken(final List<ParserToken> tokens,
                                                                 final String text) {
        return SpreadsheetFormatParserToken.dateTime(tokens, text);
    }

    @Override
    DateTimeSpreadsheetFormulaParserToken parent(final List<ParserToken> tokens,
                                                 final String text) {
        return SpreadsheetFormulaParserToken.dateTime(tokens, text);
    }

    @Override
    Class<LocalDateTime> targetType() {
        return LocalDateTime.class;
    }

    // ClassTesting.....................................................................................................

    @Override
    public Class<SpreadsheetDateTimeParsePattern> type() {
        return SpreadsheetDateTimeParsePattern.class;
    }

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<SpreadsheetDateTimeParsePattern, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetDateTimeParsePattern pattern,
                final JsonNodeMarshallContext context) -> context.marshall(pattern);
    }

    @Override
    public SpreadsheetDateTimeParsePattern unmarshall(final JsonNode jsonNode,
                                                      final JsonNodeUnmarshallContext context) {
        return SpreadsheetDateTimeParsePattern.unmarshallDateTimeParsePattern(jsonNode, context);
    }

    // ParseStringTesting...............................................................................................

    @Override
    public SpreadsheetDateTimeParsePattern parseString(final String text) {
        return SpreadsheetDateTimeParsePattern.parseDateTimeParsePattern(text);
    }
}

