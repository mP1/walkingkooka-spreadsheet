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
import walkingkooka.datetime.DateTimeContext;
import walkingkooka.datetime.DateTimeContextTesting;
import walkingkooka.math.DecimalNumberContext;
import walkingkooka.spreadsheet.format.FakeSpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetText;
import walkingkooka.spreadsheet.format.parser.DateSpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserContexts;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParserToken;
import walkingkooka.spreadsheet.format.parser.SpreadsheetFormatParsers;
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
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class SpreadsheetDateFormatPatternTest extends SpreadsheetFormatPatternTestCase<SpreadsheetDateFormatPattern,
    DateSpreadsheetFormatParserToken>
    implements DateTimeContextTesting {

    @Test
    public void testWithAmpmFails() {
        this.withInvalidCharacterFails(this.ampm());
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
        this.withInvalidCharacterFails(this.digitZero());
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
    public void testWithHourFails() {
        this.withInvalidCharacterFails(this.hour());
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
    public void testWithSecondsFails() {
        this.withInvalidCharacterFails(this.second());
    }

    @Test
    public void testWithTimeFails() {
        this.withInvalidCharacterFails(this.time());
    }

    // ParseString......................................................................................................

    @Test
    public void testParseStringDateTimePatternFails() {
        this.parseStringFails(
            "ddmmyyyy hhmmss",
            IllegalArgumentException.class
        );
    }

    @Test
    public void testParseStringNumberPatternFails() {
        this.parseStringFails(
            "0#00",
            IllegalArgumentException.class
        );
    }

    @Test
    public void testParseGeneral() {
        this.parseString("General");
    }

    // HasFormatter.....................................................................................................

    @Test
    public void testFormatterFormatYy() {
        this.formatAndCheck2(
            "yy",
            LocalDate.of(2000, 12, 31),
            "00"
        );
    }

    @Test
    public void testFormatterFormatYy2() {
        this.formatAndCheck2(
            "yy",
            LocalDate.of(1999, 12, 31),
            "99"
        );
    }

    @Test
    public void testFormatterFormatYyyy() {
        this.formatAndCheck2(
            "yyyy",
            LocalDate.of(2000, 12, 31),
            "2000"
        );
    }

    @Test
    public void testFormatterFormatYyyy2() {
        this.formatAndCheck2(
            "yyyy",
            LocalDate.of(1999, 12, 31),
            "1999"
        );
    }

    @Test
    public void testFormatterFormatM() {
        this.formatAndCheck2(
            "m",
            LocalDate.of(2000, 1, 31),
            "1"
        );
    }

    @Test
    public void testFormatterFormatM2() {
        this.formatAndCheck2(
            "m",
            LocalDate.of(2000, 12, 31),
            "12"
        );
    }

    @Test
    public void testFormatterFormatMm() {
        this.formatAndCheck2(
            "mm",
            LocalDate.of(2000, 1, 31),
            "01"
        );
    }

    @Test
    public void testFormatterFormatMm2() {
        this.formatAndCheck2(
            "mm",
            LocalDate.of(2000, 12, 31),
            "12"
        );
    }

    @Test
    public void testFormatterFormatMmm() {
        this.formatAndCheck2(
            "mmm",
            LocalDate.of(2000, 1, 31),
            "Jan."
        );
    }

    @Test
    public void testFormatterFormatMmm2() {
        this.formatAndCheck2(
            "mmm",
            LocalDate.of(2000, 12, 31),
            "Dec."
        );
    }

    @Test
    public void testFormatterFormatMmmm() {
        this.formatAndCheck2(
            "mmmm",
            LocalDate.of(2000, 1, 31),
            "January"
        );
    }

    @Test
    public void testFormatterFormatMmmm2() {
        this.formatAndCheck2(
            "mmmm",
            LocalDate.of(2000, 12, 31),
            "December"
        );
    }

    @Test
    public void testFormatterFormatMmmmm() {
        this.formatAndCheck2(
            "mmmmm",
            LocalDate.of(2000, 1, 31),
            "J"
        );
    }

    @Test
    public void testFormatterFormatMmmmm2() {
        this.formatAndCheck2(
            "mmmmm",
            LocalDate.of(2000, 12, 31),
            "D"
        );
    }

    @Test
    public void testFormatterFormatD() {
        this.formatAndCheck2(
            "d",
            LocalDate.of(2000, 12, 1),
            "1"
        );
    }

    @Test
    public void testFormatterFormatD2() {
        this.formatAndCheck2(
            "d",
            LocalDate.of(2000, 12, 31),
            "31"
        );
    }

    @Test
    public void testFormatterFormatDd() {
        this.formatAndCheck2(
            "dd",
            LocalDate.of(2000, 12, 1),
            "01"
        );
    }

    @Test
    public void testFormatterFormatDd2() {
        this.formatAndCheck2(
            "dd",
            LocalDate.of(2000, 12, 31),
            "31"
        );
    }

    @Test
    public void testFormatterFormatDdd() {
        this.formatAndCheck2(
            "ddd",
            LocalDate.of(2000, 12, 1),
            "Fri."
        );
    }

    @Test
    public void testFormatterFormatDdd2() {
        this.formatAndCheck2(
            "ddd",
            LocalDate.of(2000, 12, 31),
            "Sun."
        );
    }

    @Test
    public void testFormatterFormatDddd() {
        this.formatAndCheck2(
            "dddd",
            LocalDate.of(2000, 12, 1),
            "Friday"
        );
    }

    @Test
    public void testFormatterFormatDddd2() {
        this.formatAndCheck2(
            "dddd",
            LocalDate.of(2000, 12, 31),
            "Sunday"
        );
    }

    @Test
    public void testFormatterFormatDdddd() {
        this.formatAndCheck2(
            "ddddd",
            LocalDate.of(2000, 12, 1),
            "Friday"
        );
    }

    @Test
    public void testFormatterFormatDdddd2() {
        this.formatAndCheck2(
            "ddddd",
            LocalDate.of(2000, 12, 31),
            "Sunday"
        );
    }

    @Test
    public void testFormatterFormatYyyymmdd() {
        this.formatAndCheck2(
            "yyyymmdd",
            LocalDate.of(2000, 12, 31),
            "20001231"
        );
    }

    @Test
    public void testFormatterFormatYyyymmdd2() {
        this.formatAndCheck2(
            "yyyy,mm,dd",
            LocalDate.of(2000, 12, 31),
            "2000,12,31"
        );
    }

    @Test
    public void testFormatterFormatLiteral() {
        this.formatAndCheck2(
            ",",
            LocalDate.of(2000, 12, 31),
            ","
        );
    }

    @Test
    public void testFormatterFormatIncludesColorName() {
        this.formatAndCheck2(
            "[red]yyyymmdd",
            LocalDate.of(2000, 12, 31),
            SpreadsheetText.EMPTY.setText("20001231")
                .setColor(OPTIONAL_NAMED_COLOR_RED)
        );
    }

    @Test
    public void testFormatterFormatIncludesColorNumber() {
        this.formatAndCheck2(
            "[color44]yyyymmdd",
            LocalDate.of(2000, 12, 31),
            SpreadsheetText.EMPTY.setText("20001231")
                .setColor(OPTIONAL_COLOR_INDEX_44)
        );
    }

    @Test
    public void testFormatterFormatIncludesColorNumberUsingArabicZeroDigit() {
        this.formatAndCheck2(
            "[color44]yyyymmdd",
            LocalDate.of(2000, 12, 31),
            ARABIC_ZERO_DIGIT,
            SpreadsheetText.EMPTY.setText(
                arabicDigit(2) +
                    arabicDigit(0) +
                    arabicDigit(0) +
                    arabicDigit(0) +
                    arabicDigit(1) +
                    arabicDigit(2) +
                    arabicDigit(3) +
                    arabicDigit(1)
            ).setColor(OPTIONAL_COLOR_INDEX_44)
        );
    }

    @Test
    public void testFormatterGeneral() {
        this.formatAndCheck2(
            "General",
            LocalDate.of(1999, 12, 31),
            "10956"
        );
    }

    @Test
    public void testFormatterGeneralUsingArabicZeroDigit() {
        this.formatAndCheck2(
            "General",
            LocalDate.of(1999, 12, 31),
            ARABIC_ZERO_DIGIT,
            arabicDigit(1) +
                arabicDigit(0) +
                arabicDigit(9) +
                arabicDigit(5) +
                arabicDigit(6)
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
                        Converters.localDateToNumber()
                    ),
                    Converters.localDateToLocalDateTime()
                )
            );

            @Override
            public long dateOffset() {
                return Converters.JAVA_EPOCH_OFFSET;
            }

            @Override
            public int decimalNumberDigitCount() {
                return DecimalNumberContext.DEFAULT_NUMBER_DIGIT_COUNT;
            }

            @Override
            public char decimalSeparator() {
                return '.';
            }

            @Override
            public ExpressionNumberKind expressionNumberKind() {
                return ExpressionNumberKind.BIG_DECIMAL;
            }

            @Override
            public MathContext mathContext() {
                return MathContext.DECIMAL32;
            }

            @Override
            public List<String> monthNames() {
                return this.dateTimeContext().monthNames();
            }

            @Override
            public String monthName(final int month) {
                return this.dateTimeContext().monthName(month);
            }

            @Override
            public List<String> monthNameAbbreviations() {
                return this.dateTimeContext().monthNameAbbreviations();
            }

            @Override
            public String monthNameAbbreviation(final int month) {
                return this.dateTimeContext().monthNameAbbreviation(month);
            }

            @Override
            public int twoDigitYear() {
                return this.dateTimeContext().twoDigitYear();
            }

            @Override
            public List<String> weekDayNames() {
                return this.dateTimeContext().weekDayNames();
            }

            @Override
            public String weekDayName(final int day) {
                return this.dateTimeContext().weekDayName(day);
            }

            @Override
            public List<String> weekDayNameAbbreviations() {
                return this.dateTimeContext().weekDayNameAbbreviations();
            }

            @Override
            public String weekDayNameAbbreviation(final int day) {
                return this.dateTimeContext().weekDayNameAbbreviation(day);
            }

            @Override
            public char zeroDigit() {
                return zeroDigit;
            }

            private DateTimeContext dateTimeContext() {
                return DATE_TIME_CONTEXT;
            }

            @Override
            public Optional<Color> lookupColor(final Color color) {
                if (color.isIndexed()) {
                    checkEquals(
                        COLOR_INDEX_44,
                        color,
                        "namedColor"
                    );
                    return OPTIONAL_COLOR_RED;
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
            "date-format-pattern\n" +
                "  \"ddmmyyyy \\\"text-literal\\\" \\\\!\"\n"
        );
    }

    // patterns..........................................................................................................

    @Test
    public void testPatterns() {
        final SpreadsheetDateFormatPattern pattern = this.createPattern("dd/mm/yyyy");

        this.patternsAndCheck2(
            pattern,
            Lists.of(pattern)
        );
    }

    @Test
    public void testPatternWithColor() {
        final SpreadsheetDateFormatPattern pattern = this.createPattern("[green]dd/mm/yyyy");

        this.patternsAndCheck(
            pattern,
            "[green]dd/mm/yyyy"
        );
    }

    // removeColor......................................................................................................

    @Test
    public void testRemoveColor() {
        final SpreadsheetDateFormatPattern pattern = this.createPattern("[green]dd/mm/yyyy");

        this.removeColorAndCheck(
            pattern,
            this.createPattern("dd/mm/yyyy")
        );
    }

    // setColorName.....................................................................................................

    @Test
    public void testSetColorName() {
        final SpreadsheetDateFormatPattern pattern = this.createPattern("dd/mm/yyyy");

        this.setColorNameAndCheck(
            pattern,
            NAMED_COLOR_RED,
            "[Red]dd/mm/yyyy"
        );
    }

    @Test
    public void testSetColorNameRemovesPreviousColor() {
        final SpreadsheetDateFormatPattern pattern = this.createPattern("[green]dd/mm/yyyy");

        this.setColorNameAndCheck(
            pattern,
            NAMED_COLOR_RED,
            "[Red]dd/mm/yyyy"
        );
    }

    // setColorNumber.....................................................................................................

    @Test
    public void testSetColorNumber() {
        final SpreadsheetDateFormatPattern pattern = this.createPattern("dd/mm/yyyy");

        this.setColorNumberAndCheck(
            pattern,
            12,
            "[color 12]dd/mm/yyyy"
        );
    }

    @Test
    public void testSetColorNumberRemovesPreviousColor() {
        final SpreadsheetDateFormatPattern pattern = this.createPattern("[green]dd/mm/yyyy");

        this.setColorNumberAndCheck(
            pattern,
            12,
            "[color 12]dd/mm/yyyy"
        );
    }

    // helpers..........................................................................................................

    @Override
    SpreadsheetDateFormatPattern createPattern(final ParserToken token) {
        return SpreadsheetDateFormatPattern.with(token);
    }

    @Override
    String patternText() {
        return "ddmmyyyy \"text-literal\" \\!";
    }

    @Override
    ParserToken parseFormatParserToken(final String text) {
        return SpreadsheetFormatParsers.dateFormat()
            .orFailIfCursorNotEmpty(ParserReporters.basic())
            .parse(
                TextCursors.charSequence(text),
                SpreadsheetFormatParserContexts.basic(
                    CAN_INDEXED_NAMED_COLOR,
                    InvalidCharacterExceptionFactory.POSITION
                )
            ).get();
    }

    @Override
    DateSpreadsheetFormatParserToken createFormatParserToken(final List<ParserToken> tokens,
                                                             final String text) {
        return SpreadsheetFormatParserToken.date(tokens, text);
    }

    // ClassTesting.....................................................................................................

    @Override
    public Class<SpreadsheetDateFormatPattern> type() {
        return SpreadsheetDateFormatPattern.class;
    }

    // Json.............................................................................................................

    @Override
    public JsonNodeMarshaller<SpreadsheetDateFormatPattern, JsonNodeMarshallContext> createJsonMarshaller() {
        return (final SpreadsheetDateFormatPattern pattern,
                final JsonNodeMarshallContext context) -> context.marshall(pattern);
    }

    @Override
    public SpreadsheetDateFormatPattern unmarshall(final JsonNode jsonNode,
                                                   final JsonNodeUnmarshallContext context) {
        return SpreadsheetDateFormatPattern.unmarshallDateFormatPattern(jsonNode, context);
    }

    // ParseStringTesting...............................................................................................

    @Override
    public SpreadsheetDateFormatPattern parseString(final String text) {
        return SpreadsheetDateFormatPattern.parseDateFormatPattern(text);
    }
}

