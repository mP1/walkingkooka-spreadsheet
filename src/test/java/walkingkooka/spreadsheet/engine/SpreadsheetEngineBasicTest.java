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

package walkingkooka.spreadsheet.engine;

import org.junit.jupiter.api.Test;
import walkingkooka.Binary;
import walkingkooka.Cast;
import walkingkooka.Either;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.collect.set.SortedSets;
import walkingkooka.color.Color;
import walkingkooka.convert.BinaryNumberConverterFunction;
import walkingkooka.convert.Converter;
import walkingkooka.convert.ConverterContext;
import walkingkooka.convert.Converters;
import walkingkooka.convert.FakeConverter;
import walkingkooka.convert.provider.ConverterAlias;
import walkingkooka.convert.provider.ConverterAliasSet;
import walkingkooka.convert.provider.ConverterName;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.convert.provider.FakeConverterProvider;
import walkingkooka.currency.CurrencyContext;
import walkingkooka.currency.CurrencyContextDelegator;
import walkingkooka.currency.CurrencyValue;
import walkingkooka.datetime.DateTimeContext;
import walkingkooka.datetime.DateTimeContexts;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.environment.EnvironmentContext;
import walkingkooka.environment.EnvironmentValueName;
import walkingkooka.locale.LocaleContext;
import walkingkooka.locale.LocaleContextDelegator;
import walkingkooka.locale.LocaleContexts;
import walkingkooka.math.DecimalNumberContext;
import walkingkooka.math.DecimalNumberContexts;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.math.MathTesting;
import walkingkooka.net.Url;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.header.MediaType;
import walkingkooka.net.http.server.HttpHandler;
import walkingkooka.net.http.server.HttpHandlerContext;
import walkingkooka.net.http.server.HttpRequestAttribute;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.predicate.Predicates;
import walkingkooka.reflect.ThrowableTesting;
import walkingkooka.route.Router;
import walkingkooka.spreadsheet.SpreadsheetContext;
import walkingkooka.spreadsheet.SpreadsheetContextSupplier;
import walkingkooka.spreadsheet.SpreadsheetContexts;
import walkingkooka.spreadsheet.color.SpreadsheetColorContexts;
import walkingkooka.spreadsheet.compare.SpreadsheetComparator;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetColumnOrRowSpreadsheetComparatorNamesList;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorName;
import walkingkooka.spreadsheet.convert.SpreadsheetConverterContext;
import walkingkooka.spreadsheet.convert.SpreadsheetConverters;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContextDelegator;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContextFactory;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContextTesting;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContexts;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContext;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionEvaluationContexts;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions;
import walkingkooka.spreadsheet.format.FakeSpreadsheetFormatter;
import walkingkooka.spreadsheet.format.FakeSpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.SpreadsheetFormatter;
import walkingkooka.spreadsheet.format.SpreadsheetFormatterContext;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPattern;
import walkingkooka.spreadsheet.format.provider.FakeSpreadsheetFormatterProvider;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterAliasSet;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.formula.parser.SpreadsheetFormulaParserToken;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContexts;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStore;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStores;
import walkingkooka.spreadsheet.parser.SpreadsheetParser;
import walkingkooka.spreadsheet.parser.SpreadsheetParserContexts;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.provider.SpreadsheetProvider;
import walkingkooka.spreadsheet.provider.SpreadsheetProviderDelegator;
import walkingkooka.spreadsheet.provider.SpreadsheetProviders;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReferencePath;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReferenceSet;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetExpressionReference;
import walkingkooka.spreadsheet.reference.SpreadsheetExpressionReferenceLoader;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelMapping;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelName;
import walkingkooka.spreadsheet.reference.SpreadsheetReferenceKind;
import walkingkooka.spreadsheet.reference.SpreadsheetRowReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.reference.SpreadsheetSelectionMaps;
import walkingkooka.spreadsheet.store.FakeSpreadsheetCellStore;
import walkingkooka.spreadsheet.store.SpreadsheetCellRangeStores;
import walkingkooka.spreadsheet.store.SpreadsheetCellReferencesStore;
import walkingkooka.spreadsheet.store.SpreadsheetCellReferencesStores;
import walkingkooka.spreadsheet.store.SpreadsheetCellStore;
import walkingkooka.spreadsheet.store.SpreadsheetCellStores;
import walkingkooka.spreadsheet.store.SpreadsheetColumnStore;
import walkingkooka.spreadsheet.store.SpreadsheetColumnStores;
import walkingkooka.spreadsheet.store.SpreadsheetExpressionReferencesStore;
import walkingkooka.spreadsheet.store.SpreadsheetLabelReferencesStore;
import walkingkooka.spreadsheet.store.SpreadsheetLabelReferencesStores;
import walkingkooka.spreadsheet.store.SpreadsheetLabelStore;
import walkingkooka.spreadsheet.store.SpreadsheetLabelStores;
import walkingkooka.spreadsheet.store.SpreadsheetRowStore;
import walkingkooka.spreadsheet.store.SpreadsheetRowStores;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepositories;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepository;
import walkingkooka.spreadsheet.validation.SpreadsheetValidationReference;
import walkingkooka.spreadsheet.validation.SpreadsheetValidatorContext;
import walkingkooka.spreadsheet.validation.form.SpreadsheetFormHandlerContext;
import walkingkooka.spreadsheet.validation.form.SpreadsheetForms;
import walkingkooka.spreadsheet.validation.form.store.SpreadsheetFormStores;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetColumn;
import walkingkooka.spreadsheet.value.SpreadsheetError;
import walkingkooka.spreadsheet.value.SpreadsheetErrorException;
import walkingkooka.spreadsheet.value.SpreadsheetErrorKind;
import walkingkooka.spreadsheet.value.SpreadsheetRow;
import walkingkooka.spreadsheet.value.SpreadsheetValueType;
import walkingkooka.spreadsheet.viewport.AnchoredSpreadsheetSelection;
import walkingkooka.spreadsheet.viewport.SpreadsheetViewport;
import walkingkooka.spreadsheet.viewport.SpreadsheetViewportAnchor;
import walkingkooka.spreadsheet.viewport.SpreadsheetViewportNavigation;
import walkingkooka.spreadsheet.viewport.SpreadsheetViewportNavigationList;
import walkingkooka.spreadsheet.viewport.SpreadsheetViewportRectangle;
import walkingkooka.spreadsheet.viewport.SpreadsheetViewportWindows;
import walkingkooka.storage.StoragePath;
import walkingkooka.store.Store;
import walkingkooka.store.StoreWatcher;
import walkingkooka.text.CaseSensitivity;
import walkingkooka.text.CharSequences;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;
import walkingkooka.text.cursor.parser.InvalidCharacterExceptionFactory;
import walkingkooka.text.cursor.parser.ParserToken;
import walkingkooka.tree.expression.Expression;
import walkingkooka.tree.expression.ExpressionFunctionName;
import walkingkooka.tree.expression.ExpressionNumber;
import walkingkooka.tree.expression.ExpressionNumberContexts;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.expression.ExpressionPurityContext;
import walkingkooka.tree.expression.FakeExpressionEvaluationContext;
import walkingkooka.tree.expression.convert.ExpressionNumberBinaryNumberConverterFunctions;
import walkingkooka.tree.expression.convert.TreeConverters;
import walkingkooka.tree.expression.function.ExpressionFunction;
import walkingkooka.tree.expression.function.ExpressionFunctionParameter;
import walkingkooka.tree.expression.function.ExpressionFunctionParameterKind;
import walkingkooka.tree.expression.function.ExpressionFunctionParameterName;
import walkingkooka.tree.expression.function.FakeExpressionFunction;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionInfo;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionInfoSet;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionProviders;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionSelector;
import walkingkooka.tree.expression.function.provider.FakeExpressionFunctionProvider;
import walkingkooka.tree.text.FontWeight;
import walkingkooka.tree.text.Length;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStylePropertyName;
import walkingkooka.validation.FakeValidator;
import walkingkooka.validation.ValidationChoice;
import walkingkooka.validation.ValidationChoiceList;
import walkingkooka.validation.ValidationError;
import walkingkooka.validation.ValidationErrorList;
import walkingkooka.validation.ValidationReference;
import walkingkooka.validation.Validator;
import walkingkooka.validation.ValidatorContext;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.form.FakeFormHandler;
import walkingkooka.validation.form.Form;
import walkingkooka.validation.form.FormField;
import walkingkooka.validation.form.FormHandler;
import walkingkooka.validation.form.FormHandlerContext;
import walkingkooka.validation.form.FormName;
import walkingkooka.validation.form.provider.FakeFormHandlerProvider;
import walkingkooka.validation.form.provider.FormHandlerAliasSet;
import walkingkooka.validation.form.provider.FormHandlerInfo;
import walkingkooka.validation.form.provider.FormHandlerInfoSet;
import walkingkooka.validation.form.provider.FormHandlerName;
import walkingkooka.validation.form.provider.FormHandlerProviders;
import walkingkooka.validation.form.provider.FormHandlerSelector;
import walkingkooka.validation.provider.FakeValidatorProvider;
import walkingkooka.validation.provider.ValidatorAliasSet;
import walkingkooka.validation.provider.ValidatorSelector;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.text.DateFormatSymbols;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SuppressWarnings("PointlessArithmeticExpression")
public final class SpreadsheetEngineBasicTest extends SpreadsheetEngineBasicTestCase<SpreadsheetEngineBasic>
    implements SpreadsheetEngineTesting2<SpreadsheetEngineBasic>,
    HasSpreadsheetMetadataTesting,
    MathTesting,
    ThrowableTesting {

    private final static String FORMATTED_PATTERN_SUFFIX = "FORMATTED_PATTERN_SUFFIX";

    private final static String DATE_PATTERN = "yyyy/mm/dd";
    private final static String TIME_PATTERN = "hh:mm";
    private final static String DATETIME_PATTERN = DATE_PATTERN + " " + TIME_PATTERN;
    private final static String ERROR_PATTERN = "@";
    private final static String NUMBER_PATTERN = "#";
    private final static String TEXT_PATTERN = "@";

    private final static String CURRENCY_SYMBOL = "$";
    private final static char DECIMAL_SEPARATOR = '.';
    private final static String EXPONENT_SYMBOL = "E";
    private final static char GROUP_SEPARATOR = ',';
    private final static String INFINITY_SYMBOL = "Infinity!";
    private final static char MONETARY_DECIMAL_SEPARATOR = ':';
    private final static String NAN_SYMBOL = "Nan!";
    private final static char NEGATIVE_SIGN = '-';
    private final static char PERCENT_SYMBOL = '%';
    private final static char PERMILL_SYMBOL = '^';
    private final static char POSITIVE_SIGN = '+';
    private final static char ZERO_DIGIT = '0';

    private static class TestSpreadsheetFormatterContext extends FakeSpreadsheetFormatterContext {

        TestSpreadsheetFormatterContext(final DateTimeSymbols dateTimeSymbols,
                                        final DecimalNumberSymbols decimalNumberSymbols) {
            this.dateTimeSymbols = dateTimeSymbols;
            this.decimalNumberSymbols = decimalNumberSymbols;
        }

        @Override
        public boolean canConvert(final Object value,
                                  final Class<?> type) {
            return this.converter.canConvert(
                value,
                type,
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

        private final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.collection(
            Lists.of(
                Converters.simple()
                    .cast(SpreadsheetConverterContext.class),
                SpreadsheetConverters.textToText()
                    .cast(SpreadsheetConverterContext.class),
                SpreadsheetConverters.errorToNumber()
                    .cast(SpreadsheetConverterContext.class),
                Converters.localDateToLocalDateTime()
                    .cast(SpreadsheetConverterContext.class),
                Converters.localTimeToLocalDateTime()
                    .cast(SpreadsheetConverterContext.class),
                TreeConverters.toNumberOrExpressionNumber(
                    Converters.numberToNumber()
                ),
                SpreadsheetConverters.booleanToText(),
                Converters.objectToString()
            )
        );

        @Override
        public ExpressionNumberKind expressionNumberKind() {
            return EXPRESSION_NUMBER_KIND;
        }

        @Override
        public MathContext mathContext() {
            return METADATA.mathContext();
        }

        @Override
        public char decimalSeparator() {
            return this.decimalNumberSymbols().decimalSeparator();
        }

        @Override
        public char negativeSign() {
            return this.decimalNumberSymbols().negativeSign();
        }

        @Override
        public char positiveSign() {
            return this.decimalNumberSymbols().positiveSign();
        }

        @Override
        public char zeroDigit() {
            return this.decimalNumberSymbols().zeroDigit();
        }

        @Override
        public DecimalNumberSymbols decimalNumberSymbols() {
            if (null == this.decimalNumberSymbols) {
                throw new UnsupportedOperationException();
            }
            return this.decimalNumberSymbols;
        }

        private final DecimalNumberSymbols decimalNumberSymbols;


        @Override
        public List<String> ampms() {
            return this.dateTimeSymbols().ampms();
        }

        @Override
        public List<String> monthNames() {
            return this.dateTimeSymbols().monthNames();
        }

        @Override
        public List<String> monthNameAbbreviations() {
            return this.dateTimeSymbols().monthNameAbbreviations();
        }

        @Override
        public List<String> weekDayNames() {
            return this.dateTimeSymbols().weekDayNames();
        }

        @Override
        public List<String> weekDayNameAbbreviations() {
            return this.dateTimeSymbols().weekDayNameAbbreviations();
        }

        @Override
        public DateTimeSymbols dateTimeSymbols() {
            if (null == this.dateTimeSymbols) {
                throw new UnsupportedOperationException();
            }
            return this.dateTimeSymbols;
        }

        private final DateTimeSymbols dateTimeSymbols;
    }

    private final static SpreadsheetFormatterContext TEXT_FORMATTER_CONTEXT = new TestSpreadsheetFormatterContext(
        DateTimeSymbols.fromDateFormatSymbols(
            new DateFormatSymbols(LOCALE)
        ),
        DecimalNumberSymbols.with(
            NEGATIVE_SIGN,
            POSITIVE_SIGN,
            ZERO_DIGIT,
            CURRENCY_SYMBOL,
            DECIMAL_SEPARATOR,
            EXPONENT_SYMBOL,
            GROUP_SEPARATOR,
            INFINITY_SYMBOL,
            MONETARY_DECIMAL_SEPARATOR,
            NAN_SYMBOL,
            PERCENT_SYMBOL,
            PERMILL_SYMBOL
        )
    );

    private final static DateTimeSymbols FRANCE_DATE_TIME_SYMBOLS = DateTimeSymbols.fromDateFormatSymbols(
        new DateFormatSymbols(Locale.FRANCE)
    );

    private final static DecimalNumberSymbols ARABIC_DECIMAL_NUMBER_SYMBOLS = DecimalNumberSymbols.fromDecimalFormatSymbols(
        '+',
        new DecimalFormatSymbols(ARABIC_ZERO_DIGIT_LOCALE)
    );

    private final static SpreadsheetFormatterContext ARABIC_NUMBER_FORMATTER_CONTEXT = new TestSpreadsheetFormatterContext(
        null,
        ARABIC_DECIMAL_NUMBER_SYMBOLS
    );

    private final static SpreadsheetFormatterContext FRANCE_DATE_ARABIC_NUMBER_FORMATTER_CONTEXT = new TestSpreadsheetFormatterContext(
        FRANCE_DATE_TIME_SYMBOLS,
        ARABIC_DECIMAL_NUMBER_SYMBOLS
    );

    private final static int DEFAULT_YEAR = 1900;
    private final static int TWO_DIGIT_YEAR = 20;

    private final static SpreadsheetLabelName LABEL = SpreadsheetLabelName.labelName("Label123");
    private final static SpreadsheetCellReference LABEL_CELL = SpreadsheetSelection.parseCell("Z99");

    private final static double COLUMN_WIDTH = 50;

    /**
     * Helper that converts a references string into a map.
     * <pre>
     * A1=B2,C3:D4,Label5;
     * </pre>
     */
    private static Map<SpreadsheetCellReference, Set<SpreadsheetExpressionReference>> references(final String references) {
        final Map<SpreadsheetCellReference, Set<SpreadsheetExpressionReference>> cellToReferences = SpreadsheetSelectionMaps.cell();

        for (final String entry : references.split(";")) {
            final int equalsSign = entry.indexOf('=');
            if (-1 == equalsSign) {
                throw new IllegalArgumentException("Missing '=' within " + CharSequences.quoteAndEscape(entry));
            }

            cellToReferences.put(
                SpreadsheetSelection.parseCell(entry.substring(0, equalsSign)),
                Arrays.stream(
                        entry.substring(equalsSign + 1)
                            .split(",")
                    ).map(SpreadsheetSelection::parseExpressionReference)
                    .collect(Collectors.toCollection(() -> SortedSets.tree(SpreadsheetSelection.IGNORES_REFERENCE_KIND_COMPARATOR)))
            );
        }

        return cellToReferences;
    }

    private final static Map<SpreadsheetColumnReference, Double> COLUMN_A_WIDTH = columnWidths("A");

    private static final TextStyle STYLE = TextStyle.EMPTY.set(
        TextStylePropertyName.FONT_WEIGHT,
        FontWeight.BOLD
    );

    private static Map<SpreadsheetColumnReference, Double> columnWidths(final String columns) {
        final Map<SpreadsheetColumnReference, Double> map = SpreadsheetSelectionMaps.column();

        Arrays.stream(columns.split(","))
            .forEach(c ->
                map.put(
                    SpreadsheetSelection.parseColumn(c),
                    COLUMN_WIDTH
                )
            );

        return map;
    }

    private final static double ROW_HEIGHT = 30;

    private final static Map<SpreadsheetRowReference, Double> ROW_1_HEIGHT = rowHeights("1");

    private static Map<SpreadsheetRowReference, Double> rowHeights(final String rows) {
        final Map<SpreadsheetRowReference, Double> map = SpreadsheetSelectionMaps.row();

        Arrays.stream(rows.split(","))
            .forEach(r ->
                map.put(
                    SpreadsheetSelection.parseRow(r),
                    ROW_HEIGHT
                )
            );

        return map;
    }

    private final static int VIEWPORT_COLUMN_COUNT = 5;

    private final static double VIEWPORT_WIDTH = COLUMN_WIDTH * VIEWPORT_COLUMN_COUNT;

    private final static int VIEWPORT_ROW_COUNT = 5;

    private final static double VIEWPORT_HEIGHT = ROW_HEIGHT * VIEWPORT_ROW_COUNT;

    private final static String TEST_NUMBER_PARAMETER = "SpreadsheetEngineBasicTestNumberParameter";

    private final static String TEST_STRING_PARAMETER = "SpreadsheetEngineBasicTestStringParameter";

    private final static String TEST_SUM = "SpreadsheetEngineBasicTestSum";

    private final static String TEST_VALUE = "SpreadsheetEngineBasicTestValue";

    private final static SpreadsheetId SPREADSHEET_ID = SpreadsheetId.with(1);

    static {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SpreadsheetEnvironmentContextTesting.SPREADSHEET_ENVIRONMENT_CONTEXT
            .cloneEnvironment();
        spreadsheetEnvironmentContext.setSpreadsheetId(
            Optional.of(SPREADSHEET_ID)
        );
        SPREADSHEET_ENVIRONMENT_CONTEXT = SpreadsheetEnvironmentContexts.readOnly(
            Predicates.always(), // all values are readonly
            spreadsheetEnvironmentContext
        );
    }

    private final static SpreadsheetEnvironmentContext SPREADSHEET_ENVIRONMENT_CONTEXT;

    static {
        final String suffix = " \"" + FORMATTED_PATTERN_SUFFIX + "\"";

        METADATA = SPREADSHEET_METADATA
            .set(SpreadsheetMetadataPropertyName.SPREADSHEET_ID, SPREADSHEET_ID)
            .set(
                SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_SYMBOLS,
                DecimalNumberSymbols.with(
                    NEGATIVE_SIGN,
                    POSITIVE_SIGN,
                    ZERO_DIGIT,
                    CURRENCY_SYMBOL,
                    DECIMAL_SEPARATOR,
                    EXPONENT_SYMBOL,
                    GROUP_SEPARATOR,
                    INFINITY_SYMBOL,
                    MONETARY_DECIMAL_SEPARATOR,
                    NAN_SYMBOL,
                    PERCENT_SYMBOL,
                    PERMILL_SYMBOL
                )
            ).set(SpreadsheetMetadataPropertyName.LOCALE, LOCALE)
            .set(SpreadsheetMetadataPropertyName.VALUE_SEPARATOR, VALUE_SEPARATOR)
            .set(SpreadsheetMetadataPropertyName.DEFAULT_YEAR, DEFAULT_YEAR)
            .set(SpreadsheetMetadataPropertyName.EXPRESSION_NUMBER_KIND, EXPRESSION_NUMBER_KIND)
            .set(SpreadsheetMetadataPropertyName.ROUNDING_MODE, RoundingMode.HALF_UP)
            .set(SpreadsheetMetadataPropertyName.PRECISION, 7)
            .set(SpreadsheetMetadataPropertyName.TWO_DIGIT_YEAR, TWO_DIGIT_YEAR)
            .set(
                SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS,
                SpreadsheetExpressionFunctions.parseAliasSet(
                    TEST_NUMBER_PARAMETER +
                        "," +
                        TEST_STRING_PARAMETER +
                        "," +
                        TEST_SUM +
                        "," +
                        TEST_VALUE
                )
            ).set(
                SpreadsheetMetadataPropertyName.QUERY_FUNCTIONS,
                SpreadsheetExpressionFunctions.EMPTY_ALIAS_SET
            ).set(SpreadsheetMetadataPropertyName.DATE_FORMATTER, SpreadsheetPattern.parseDateFormatPattern(DATE_PATTERN + suffix).spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_PARSER, SpreadsheetPattern.parseDateParsePattern(DATE_PATTERN + ";dd/mm").spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER, SpreadsheetPattern.parseDateTimeFormatPattern(DATETIME_PATTERN + suffix).spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.DATE_TIME_PARSER, SpreadsheetPattern.parseDateTimeParsePattern(DATETIME_PATTERN).spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.ERROR_FORMATTER, SpreadsheetPattern.parseTextFormatPattern(ERROR_PATTERN + suffix).spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.NUMBER_FORMATTER, SpreadsheetPattern.parseNumberFormatPattern(NUMBER_PATTERN + suffix).spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.NUMBER_PARSER, SpreadsheetPattern.parseNumberParsePattern(NUMBER_PATTERN).spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.TEXT_FORMATTER, SpreadsheetPattern.parseTextFormatPattern(TEXT_PATTERN + suffix).spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TIME_FORMATTER, SpreadsheetPattern.parseTimeFormatPattern(TIME_PATTERN + suffix).spreadsheetFormatterSelector())
            .set(SpreadsheetMetadataPropertyName.TIME_PARSER, SpreadsheetPattern.parseTimeParsePattern(TIME_PATTERN).spreadsheetParserSelector())
            .set(SpreadsheetMetadataPropertyName.STYLE, TextStyle.EMPTY
                .set(TextStylePropertyName.WIDTH, Length.parsePixels(COLUMN_WIDTH + "px"))
                .set(TextStylePropertyName.HEIGHT, Length.parsePixels(ROW_HEIGHT + "px"))
            );
    }

    private final static SpreadsheetMetadata METADATA;

    private static Object VALUE;

    private final static class TestSpreadsheetContext implements SpreadsheetContext,
        SpreadsheetEnvironmentContextDelegator,
        CurrencyContextDelegator,
        LocaleContextDelegator,
        SpreadsheetProviderDelegator {

        TestSpreadsheetContext(final SpreadsheetMetadata metadata,
                               final SpreadsheetStoreRepository spreadsheetStoreRepository,
                               final SpreadsheetProvider spreadsheetProvider) {
            this(
                metadata,
                spreadsheetStoreRepository,
                SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment(),
                spreadsheetProvider
            );
        }

        TestSpreadsheetContext(final SpreadsheetMetadata metadata,
                               final SpreadsheetStoreRepository spreadsheetStoreRepository,
                               final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext,
                               final SpreadsheetProvider spreadsheetProvider) {
            this.metadata = metadata;
            this.spreadsheetStoreRepository = spreadsheetStoreRepository;
            this.spreadsheetEnvironmentContext = spreadsheetEnvironmentContext;
            this.spreadsheetProvider = spreadsheetProvider;
        }

        @Override
        public Charset charset() {
            return SpreadsheetEngineBasicTest.CHARSET;
        }

        @Override
        public MediaType detect(final String filename,
                                final Binary content) {
            return MEDIA_TYPE_DETECTOR.detect(filename, content);
        }

        @Override
        public BinaryNumberConverterFunction<SpreadsheetConverterContext> multiplier() {
            return ExpressionNumberBinaryNumberConverterFunctions.multiply();
        }

        @Override
        public SpreadsheetStoreRepository storeRepository() {
            return this.spreadsheetStoreRepository;
        }

        private final SpreadsheetStoreRepository spreadsheetStoreRepository;

        @Override
        public SpreadsheetEngineContext spreadsheetEngineContext() {
            throw new UnsupportedOperationException();
        }

        @Override
        public Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>> httpRouter() {
            throw new UnsupportedOperationException();
        }

        @Override
        public SpreadsheetEngine spreadsheetEngine() {
            throw new UnsupportedOperationException();
        }

        // HasSpreadsheetMetadata.......................................................................................

        @Override
        public Optional<SpreadsheetMetadata> spreadsheetMetadata() {
            return this.loadMetadata(
                this.spreadsheetIdOrFail()
            );
        }

        @Override
        public void setSpreadsheetMetadata(final Optional<SpreadsheetMetadata> spreadsheetMetadata) {
            Objects.requireNonNull(spreadsheetMetadata, "spreadsheetMetadata");
            throw new UnsupportedOperationException();
        }
        
        // SpreadsheetMetadataContext...................................................................................

        @Override
        public SpreadsheetMetadata createMetadata(final EmailAddress user,
                                                  final Optional<Locale> locale) {
            Objects.requireNonNull(user, "user");
            Objects.requireNonNull(locale, "locale");

            throw new UnsupportedOperationException();
        }

        @Override
        public Optional<SpreadsheetMetadata> loadMetadata(final SpreadsheetId id) {
            return Optional.ofNullable(
                this.metadata.get(
                    SpreadsheetMetadataPropertyName.SPREADSHEET_ID
                ).equals(Optional.of(id)) ?
                    this.metadata :
                    null
            );
        }

        @Override
        public SpreadsheetMetadata saveMetadata(final SpreadsheetMetadata metadata) {
            Objects.requireNonNull(metadata, "metadata");

            this.metadata = metadata;
            return metadata;
        }

        private SpreadsheetMetadata metadata;


        @Override
        public void deleteMetadata(final SpreadsheetId id) {
            Objects.requireNonNull(id, "id");
            throw new UnsupportedOperationException();
        }

        @Override
        public List<SpreadsheetMetadata> findMetadataBySpreadsheetName(final String name,
                                                                       final int offset,
                                                                       final int count) {
            Objects.requireNonNull(name, "name");
            Store.checkOffsetAndCount(offset, count);

            throw new UnsupportedOperationException();
        }

        @Override
        public Runnable addMetadataWatcher(final StoreWatcher<SpreadsheetMetadata> watcher) {
            Objects.requireNonNull(watcher, "watcher");

            throw new UnsupportedOperationException();
        }

        @Override
        public Runnable addMetadataWatcherOnce(final StoreWatcher<SpreadsheetMetadata> watcher) {
            Objects.requireNonNull(watcher, "watcher");

            throw new UnsupportedOperationException();
        }

        @Override
        public CurrencyContext currencyContext() {
            return CURRENCY_CONTEXT;
        }

        @Override
        public LocaleContext localeContext() {
            return this.localeContext;
        }

        @Override
        public Locale locale() {
            return this.localeContext.locale();
        }

        @Override
        public void setLocale(final Locale locale) {
            this.localeContext.setLocale(locale);
        }

        private final LocaleContext localeContext = LocaleContexts.jre(HasSpreadsheetMetadataTesting.LOCALE);

        // SpreadsheetContext...........................................................................................

        @Override
        public void setSpreadsheetId(final Optional<SpreadsheetId> id) {
            throw new UnsupportedOperationException();
        }

        // SpreadsheetEnvironmentContextDelegator.......................................................................
        
        @Override
        public SpreadsheetContext cloneEnvironment() {
            return this; // cloning not required as instance only used once within a test
        }

        @Override
        public SpreadsheetContext setEnvironmentContext(final EnvironmentContext environmentContext) {
            Objects.requireNonNull(environmentContext, "environmentContext");

            return new TestSpreadsheetContext(
                this.metadata,
                this.spreadsheetStoreRepository,
                spreadsheetEnvironmentContext,
                this.spreadsheetProvider
            );
        }

        @Override
        public SpreadsheetEnvironmentContext spreadsheetEnvironmentContext() {
            return this.spreadsheetEnvironmentContext;
        }

        @Override
        public Currency currency() {
            return this.environmentValueOrFail(CURRENCY);
        }

        @Override
        public void setCurrency(final Currency currency) {
            this.setEnvironmentValue(
                CURRENCY,
                currency
            );
        }

        private final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext;

        // HasProviderContext...........................................................................................

        @Override
        public ProviderContext providerContext() {
            return PROVIDER_CONTEXT;
        }

        // SpreadsheetProviderDelegator.................................................................................

        @Override
        public SpreadsheetProvider spreadsheetProvider() {
            return this.spreadsheetProvider;
        }

        private final SpreadsheetProvider spreadsheetProvider;
    }

    private final static SpreadsheetProvider SPREADSHEET_PROVIDER = SpreadsheetProviders.basic(
        SPREADSHEET_COMPARATOR_PROVIDER,
        CONVERTER_PROVIDER,
        CURRENCY_EXCHANGE_RATER_PROVIDER,
        SPREADSHEET_EXPORTER_PROVIDER,
        new FakeExpressionFunctionProvider<>() {

            @Override
            public ExpressionFunction<?, SpreadsheetExpressionEvaluationContext> expressionFunction(final ExpressionFunctionName name,
                                                                                                    final List<?> values,
                                                                                                    final ProviderContext context) {
                switch (name.value()) {
                    case TEST_NUMBER_PARAMETER:
                        return new FakeExpressionFunction<>() {

                            @Override
                            public Optional<ExpressionFunctionName> name() {
                                return Optional.of(
                                    ExpressionFunctionName.with(TEST_NUMBER_PARAMETER)
                                );
                            }

                            @Override
                            public Object apply(final List<Object> parameters,
                                                final SpreadsheetExpressionEvaluationContext context) {
                                return NUMBER.getOrFail(
                                    parameters,
                                    0
                                );
                            }

                            private final ExpressionFunctionParameter<ExpressionNumber> NUMBER = ExpressionFunctionParameterName.with("parameters")
                                .required(ExpressionNumber.class)
                                .setKinds(ExpressionFunctionParameterKind.CONVERT_EVALUATE_RESOLVE_REFERENCES);

                            @Override
                            public List<ExpressionFunctionParameter<?>> parameters(final int count) {
                                return Lists.of(NUMBER);
                            }

                            @Override
                            public boolean isPure(final ExpressionPurityContext context) {
                                return false;
                            }
                        };
                    case TEST_STRING_PARAMETER:
                        return new FakeExpressionFunction<>() {

                            @Override
                            public Optional<ExpressionFunctionName> name() {
                                return Optional.of(
                                    ExpressionFunctionName.with(TEST_STRING_PARAMETER)
                                );
                            }

                            @Override
                            public Object apply(final List<Object> parameters,
                                                final SpreadsheetExpressionEvaluationContext context) {
                                return STRING.getOrFail(
                                    parameters,
                                    0
                                );
                            }

                            private final ExpressionFunctionParameter<String> STRING = ExpressionFunctionParameterName.with("parameters")
                                .required(String.class)
                                .setKinds(ExpressionFunctionParameterKind.CONVERT_EVALUATE_RESOLVE_REFERENCES);

                            @Override
                            public List<ExpressionFunctionParameter<?>> parameters(final int count) {
                                return Lists.of(STRING);
                            }

                            @Override
                            public boolean isPure(final ExpressionPurityContext context) {
                                return false;
                            }
                        };
                    case TEST_SUM:
                        return new FakeExpressionFunction<>() {

                            @Override
                            public Optional<ExpressionFunctionName> name() {
                                return Optional.of(
                                    ExpressionFunctionName.with(TEST_SUM)
                                );
                            }

                            @Override
                            public Object apply(final List<Object> parameters,
                                                final SpreadsheetExpressionEvaluationContext context) {
                                return parameters.stream()
                                    .filter(Objects::nonNull)
                                    .map(ExpressionNumber.class::cast)
                                    .reduce(
                                        context.expressionNumberKind()
                                            .zero(),
                                        (l, r) -> l.add(r, context)
                                    );
                            }

                            @Override
                            public List<ExpressionFunctionParameter<?>> parameters(final int count) {
                                return Lists.of(
                                    ExpressionFunctionParameterName.with("parameters")
                                        .variable(Object.class)
                                        .setKinds(ExpressionFunctionParameterKind.CONVERT_EVALUATE_FLATTEN_RESOLVE_REFERENCES)
                                );
                            }
                        };
                    case TEST_VALUE:
                        return new FakeExpressionFunction<>() {

                            @Override
                            public Optional<ExpressionFunctionName> name() {
                                return Optional.of(
                                    ExpressionFunctionName.with(TEST_VALUE)
                                );
                            }

                            @Override
                            public Object apply(final List<Object> parameters,
                                                final SpreadsheetExpressionEvaluationContext context) {
                                return VALUE;
                            }

                            @Override
                            public List<ExpressionFunctionParameter<?>> parameters(final int count) {
                                return Lists.of(
                                    ExpressionFunctionParameterName.with("parameters")
                                        .variable(Object.class)
                                );
                            }

                            @Override
                            public boolean isPure(final ExpressionPurityContext context) {
                                return false;
                            }
                        };
                    default:
                        throw name.unknownExpressionFunctionException();
                }
            }

            @Override
            public ExpressionFunctionInfoSet expressionFunctionInfos() {
                return SpreadsheetExpressionFunctions.infoSet(
                    Sets.of(
                        info(TEST_NUMBER_PARAMETER),
                        info(TEST_STRING_PARAMETER),
                        info(TEST_SUM),
                        info(TEST_VALUE)
                    )
                );
            }

            private ExpressionFunctionInfo info(final String name) {
                return SpreadsheetExpressionFunctions.info(
                    Url.parseAbsolute("https://example.com/" + name),
                    SpreadsheetExpressionFunctions.name(name)
                );
            }

            @Override
            public CaseSensitivity expressionFunctionNameCaseSensitivity() {
                return SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY;
            }
        },
        SPREADSHEET_FORMATTER_PROVIDER,
        FORM_HANDLER_PROVIDER,
        SPREADSHEET_IMPORTER_PROVIDER,
        SPREADSHEET_PARSER_PROVIDER,
        VALIDATOR_PROVIDER
    );

    // evaluate.........................................................................................................

    @Test
    public void testEvaluateIncompleteExpressionWithSpreadsheetContextFails() {
        this.evaluateAndCheck(
            "1+",
            SpreadsheetErrorKind.ERROR.setMessage("End of text, expected LAMBDA_FUNCTION | NAMED_FUNCTION | \"TRUE\" | \"FALSE\" | LABEL | CELL_RANGE | CELL | GROUP | NEGATIVE | \"#.#E+#;#.#%;#.#;#%;#\" | TEXT | \"#NULL!\" | \"#DIV/0!\" | \"#VALUE!\" | \"#REF!\" | \"#NAME?\" | \"#NAME?\" | \"#NUM!\" | \"#N/A\" | \"#ERROR\" | \"#SPILL!\" | \"#CALC!\"")
        );
    }

    @Test
    public void testEvaluateIncompleteExpressionWithSpreadsheetEnvironmentContextFails2() {
        this.evaluateSpreadsheetEnvironmentContextMissingSpreadsheetIdAndCheck(
            "1+",
            SpreadsheetErrorKind.ERROR.setMessage("End of text, expected LAMBDA_FUNCTION | NAMED_FUNCTION | \"TRUE\" | \"FALSE\" | LABEL | CELL_RANGE | CELL | GROUP | NEGATIVE | \"#.#E+#;#.#%;#.#;#%;#\" | TEXT | \"#NULL!\" | \"#DIV/0!\" | \"#VALUE!\" | \"#REF!\" | \"#NAME?\" | \"#NAME?\" | \"#NUM!\" | \"#N/A\" | \"#ERROR\" | \"#SPILL!\" | \"#CALC!\"")
        );
    }

    @Test
    public void testEvaluateStringLiteralWithSpreadsheetContext() {
        this.evaluateAndCheck(
            "\"Hello World String Literal\"",
            "Hello World String Literal"
        );
    }

    @Test
    public void testEvaluateStringLiteralWithSpreadsheetEnvironmentContext() {
        this.evaluateSpreadsheetEnvironmentContextMissingSpreadsheetIdAndCheck(
            "\"Hello World String Literal\"",
            "Hello World String Literal"
        );
    }

    @Test
    public void testEvaluateNumberLiteralWithSpreadsheetContext() {
        this.evaluateAndCheck(
            "1",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateNumberLiteralWithSpreadsheetEnvironmentContext() {
        this.evaluateSpreadsheetEnvironmentContextMissingSpreadsheetIdAndCheck(
            "1",
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testEvaluateWithDivideByZeroWithSpreadsheetContext() {
        this.evaluateAndCheck(
            "1/0",
            SpreadsheetErrorKind.DIV0.setMessage("Division by zero")
        );
    }

    @Test
    public void testEvaluateWithDivideByZeroWithSpreadsheetEnvironmentContext() {
        this.evaluateSpreadsheetEnvironmentContextMissingSpreadsheetIdAndCheck(
            "1/0",
            SpreadsheetErrorKind.DIV0.setMessage("Division by zero")
        );
    }

    @Test
    public void testEvaluateWithAdditionWithSpreadsheetContext() {
        this.evaluateAndCheck(
            "1+2",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateWithAdditionWithSpreadsheetEnvironmentContextMissingSpreadsheetId() {
        this.evaluateSpreadsheetEnvironmentContextMissingSpreadsheetIdAndCheck(
            "1+2",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateWithAdditionWithMissingCellReferenceWithSpreadsheetContext() {
        this.evaluateAndCheck(
            "1+2+A1",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateWithAdditionWithMissingCellReferenceWithSpreadsheetEnvironmentContext() {
        this.evaluateSpreadsheetEnvironmentContextMissingSpreadsheetIdAndCheck(
            "1+2+A1",
            EXPRESSION_NUMBER_KIND.create(3)
        );
    }

    @Test
    public void testEvaluateCellReferenceWithSpreadsheetContext() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveCell(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Optional.of(
                        EXPRESSION_NUMBER_KIND.create(1000)
                    )
                )
            ),
            context
        );

        this.evaluateAndCheck(
            engine,
            "1+2+A1",
            context,
            EXPRESSION_NUMBER_KIND.create(1 + 2 + 1000)
        );
    }

    @Test
    public void testEvaluateCellReferenceWithSpreadsheetEnvironmentContextMissingSpreadsheetId() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createSpreadsheetEnvironmentContextEngineContext(false); // includeSpreadsheetId=false

        this.evaluateAndCheck(
            engine,
            "1+2+A1",
            context,
            EXPRESSION_NUMBER_KIND.create(1 + 2 + 0)
        );
    }

    @Test
    public void testEvaluateCellReferenceWithSpreadsheetEnvironmentContextWithSpreadsheetId() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createSpreadsheetEnvironmentContextEngineContext(true); // includeSpreadsheetId=true

        engine.saveCell(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Optional.of(
                        EXPRESSION_NUMBER_KIND.create(1000)
                    )
                )
            ),
            context
        );

        this.evaluateAndCheck(
            engine,
            "1+2+A1",
            context,
            EXPRESSION_NUMBER_KIND.create(1 + 2 + 1000)
        );
    }

    @Test
    public void testEvaluateCellReferenceWithSpreadsheetEnvironmentContextWithSpreadsheetId2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createSpreadsheetEnvironmentContextEngineContext(true); // includeSpreadsheetId=true

        engine.saveCell(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=10*100")
            ),
            context
        );

        this.evaluateAndCheck(
            engine,
            "1+2+A1",
            context,
            EXPRESSION_NUMBER_KIND.create(1 + 2 + 1000)
        );
    }

    private void evaluateAndCheck(final String expression,
                                  final SpreadsheetEngineContext context,
                                  final Object expected) {
        this.evaluateAndCheck(
            this.createSpreadsheetEngine(),
            expression,
            context,
            expected
        );
    }

    private void evaluateSpreadsheetEnvironmentContextMissingSpreadsheetIdAndCheck(final String expression,
                                                                                   final Object expected) {

        this.evaluateAndCheck(
            expression,
            this.createSpreadsheetEnvironmentContextEngineContext(false), // environmentIncludesSpreadsheetId=false
            expected
        );
    }

    private void evaluateSpreadsheetEnvironmentContextWithSpreadsheetIdAndCheck(final String expression, 
                                                                                final Object expected) {

        this.evaluateAndCheck(
            expression,
            this.createSpreadsheetEnvironmentContextEngineContext(true), // environmentIncludesSpreadsheetId=true
            expected
        );
    }

    private SpreadsheetEngineContext createSpreadsheetEnvironmentContextEngineContext(final boolean environmentIncludesSpreadsheetId) {
        final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext = SPREADSHEET_ENVIRONMENT_CONTEXT.cloneEnvironment();
        SpreadsheetMetadata metadata = METADATA;

        for (final EnvironmentValueName<?> name : SpreadsheetEnvironmentContextFactory.ENVIRONMENT_VALUE_NAMES) {
            if (name.equals(SpreadsheetEnvironmentContextFactory.CONVERTER) || name.equals(EnvironmentContext.LOCALE)) {
                continue;
            }

            final SpreadsheetMetadataPropertyName<?> metadataPropertyName = SpreadsheetMetadataPropertyName.fromEnvironmentValueName(name);

            spreadsheetEnvironmentContext.setEnvironmentValue(
                name,
                Cast.to(
                    metadata.getOrFail(metadataPropertyName)
                )
            );
        }

        spreadsheetEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContextFactory.CONVERTER,
            metadata.getOrFail(
                SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER
            )
        );
        spreadsheetEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContextFactory.DECIMAL_NUMBER_DIGIT_COUNT,
            DECIMAL_NUMBER_DIGIT_COUNT
        );
        spreadsheetEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContextFactory.FUNCTIONS,
            SpreadsheetExpressionFunctions.parseAliasSet("")
        );

        metadata.remove(SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER);

        final SpreadsheetMetadataStore metadataStore = SpreadsheetMetadataStores.treeMap();
        metadata = metadataStore.save(metadata);

        final SpreadsheetId spreadsheetId = metadata.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID);

        if(environmentIncludesSpreadsheetId) {
            spreadsheetEnvironmentContext.setSpreadsheetId(
                Optional.of(spreadsheetId)
            );
        } else {
            spreadsheetEnvironmentContext.removeEnvironmentValue(SpreadsheetEnvironmentContext.SPREADSHEET_ID);
        }

        return SpreadsheetEngineContexts.spreadsheetEnvironmentContext(
            MEDIA_TYPE_DETECTOR,
            MULTIPLIER,
            SPREADSHEET_ENGINE,
            new SpreadsheetContextSupplier() {
                @Override
                public Optional<SpreadsheetContext> spreadsheetContext(final SpreadsheetId id) {
                    return Optional.ofNullable(
                        spreadsheetId.equals(id) ?
                            SpreadsheetContexts.fixedSpreadsheetId(
                                MEDIA_TYPE_DETECTOR,
                                SPREADSHEET_METADATA_CREATOR,
                                MULTIPLIER,
                                SpreadsheetEngines.fake(),
                                this.repo, // SpreadsheetStoreRepository
                                (c) -> {
                                    throw new UnsupportedOperationException();
                                }, // httpRouterFactory
                                CURRENCY_LOCALE_CONTEXT,
                                spreadsheetEnvironmentContext,
                                SPREADSHEET_PROVIDER,
                                PROVIDER_CONTEXT
                            ) :
                            null
                    );
                }

                private final SpreadsheetStoreRepository repo = SpreadsheetStoreRepositories.treeMap(metadataStore);
            },
            CURRENCY_LOCALE_CONTEXT,
            spreadsheetEnvironmentContext,
            SpreadsheetMetadataContexts.basic(
                (EmailAddress user, Optional<Locale> defaultLocale) -> {
                    throw new UnsupportedOperationException();
                },
                metadataStore
            ),
            TERMINAL_CONTEXT,
            SPREADSHEET_PROVIDER,
            PROVIDER_CONTEXT
        );
    }

    // loadCells........................................................................................................

    @Test
    public void testLoadMultipleCellRangesCellWhenEmpty() {
        this.loadCellFailsCheck(
            this.createSpreadsheetEngine(),
            SpreadsheetSelection.A1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            this.createContext()
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaWithInvalidValueFails() {
        this.loadCellFails(
            "1.X",
            SpreadsheetErrorKind.ERROR.setMessage("Invalid character \'1\' at 0 expected \"\\\'\", [STRING] | EQUALS_EXPRESSION | VALUE")
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaExpressionErrorFails() {
        this.loadCellFails(
            "=1+",
            SpreadsheetErrorKind.ERROR.setMessage(
                "End of text, expected LAMBDA_FUNCTION | NAMED_FUNCTION | \"TRUE\" | \"FALSE\" | LABEL | CELL_RANGE | CELL | GROUP | NEGATIVE | \"#.#E+#;#.#%;#.#;#%;#\" | TEXT | \"#NULL!\" | \"#DIV/0!\" | \"#VALUE!\" | \"#REF!\" | \"#NAME?\" | \"#NAME?\" | \"#NUM!\" | \"#N/A\" | \"#ERROR\" | \"#SPILL!\" | \"#CALC!\""
            )
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaWithInvalidLabelFails() {
        this.loadCellFails(
            "=UnknownLabel",
            SpreadsheetError.selectionNotFound(SpreadsheetSelection.labelName("UnknownLabel"))
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithDivideByZeroFails() {
        this.loadCellFails(
            "=1/0",
            SpreadsheetErrorKind.DIV0.setMessage("Division by zero")
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithUnknownFunctionFails() {
        this.loadCellFails(
            "=unknownFunction()",
            SpreadsheetError.functionNotFound(
                SpreadsheetExpressionFunctions.name("unknownFunction")
            )
        );
    }

    private void loadCellFails(final String formulaText,
                               final SpreadsheetError error) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        context.storeRepository()
            .cells()
            .save(a1.setFormula(SpreadsheetFormula.EMPTY.setText(formulaText)));

        final String errorMessage = error.message();

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            error,
            error.kind().text() + " " + FORMATTED_PATTERN_SUFFIX, // formatted text
            errorMessage
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaMissingCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        context.storeRepository()
            .cells()
            .save(a1.setFormula(SpreadsheetFormula.EMPTY.setText("=Z99")));

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            null,
            " " + FORMATTED_PATTERN_SUFFIX
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaMissingCellReference2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        context.storeRepository()
            .cells()
            .save(a1.setFormula(SpreadsheetFormula.EMPTY.setText("=2+Z99")));

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            EXPRESSION_NUMBER_KIND.create(2),
            "2 " + FORMATTED_PATTERN_SUFFIX
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaUnknownLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();


        final SpreadsheetLabelMapping labelMapping = LABEL.setLabelMappingReference(LABEL_CELL);
        context.storeRepository()
            .labels()
            .save(labelMapping);

        this.checkEquals(
            SpreadsheetDelta.EMPTY.setDeletedCells(
                Sets.of(LABEL_CELL)
            ).setLabels(
                Sets.of(
                    LABEL.setLabelMappingReference(LABEL_CELL)
                )
            ).setReferences(
                references("Z99=" + LABEL)
            ).setColumnWidths(
                columnWidths("Z")
            ).setRowHeights(
                rowHeights("99")
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            ),
            engine.loadCells(
                LABEL_CELL,
                SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
                SpreadsheetDeltaProperties.ALL,
                context
            )
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaFunctionMissingCellNumberParameter() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY
                        .setText("=SpreadsheetEngineBasicTestNumberParameter(A2)")
                )
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            EXPRESSION_NUMBER_KIND.zero(),
            " " + FORMATTED_PATTERN_SUFFIX
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaFunctionMissingCellStringParameter() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY
                        .setText("=SpreadsheetEngineBasicTestStringParameter(A2)")
                )
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            null,
            " " + FORMATTED_PATTERN_SUFFIX
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaLabelToMissingCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.checkEquals(
            Optional.empty(),
            context.storeRepository()
                .cells()
                .load(LABEL_CELL)
        );

        final SpreadsheetLabelMapping labelMapping = context.storeRepository()
            .labels()
            .save(LABEL.setLabelMappingReference(LABEL_CELL));

        this.checkEquals(
            SpreadsheetDelta.EMPTY.setDeletedCells(
                Sets.of(LABEL_CELL)
            ).setLabels(
                Sets.of(labelMapping)
            ).setReferences(
                references("Z99=" + LABEL)
            ).setColumnWidths(
                columnWidths("Z")
            ).setRowHeights(
                rowHeights("99")
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            ),
            engine.loadCells(
                LABEL,
                SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
                SpreadsheetDeltaProperties.ALL,
                context
            )
        );
    }

    @Test
    public void testLoadMultipleCellRangesSkipEvaluate() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(this.cell(b2, "=1+2"));

        this.loadCellAndWithoutValueOrErrorCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context
        );
    }

    @Test
    public void testLoadMultipleCellRangesCellWithoutFormatter() {
        this.cellStoreSaveAndLoadCellAndCheck(
            "=1+2",
            1 + 2,
            SpreadsheetCell.NO_FORMATTER,
            "3 " + FORMATTED_PATTERN_SUFFIX
        );
    }

    @Test
    public void testLoadMultipleCellRangesCellWithFormatter() {
        this.cellStoreSaveAndLoadCellAndCheck(
            "=1+2",
            1 + 2,
            Optional.of(
                SpreadsheetPattern.parseNumberFormatPattern("# \"" + FORMATTED_PATTERN_SUFFIX + "\"")
                    .spreadsheetFormatterSelector()
            ),
            "3 " + FORMATTED_PATTERN_SUFFIX
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithErrorAndFormatter() {
        this.cellStoreSaveAndLoadCellAndCheck(
            "=1/0",
            SpreadsheetErrorKind.DIV0.setMessage("Division by zero"),
            Optional.of(
                SpreadsheetPattern.parseTextFormatPattern("@ \"" + FORMATTED_PATTERN_SUFFIX + "\"")
                    .spreadsheetFormatterSelector()
            ),
            "#DIV/0! " + FORMATTED_PATTERN_SUFFIX
        );
    }

    private void cellStoreSaveAndLoadCellAndCheck(final String formulaText,
                                                  final Object value,
                                                  final Optional<SpreadsheetFormatterSelector> formatter,
                                                  final String formattedText) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(
                this.cell(
                        b2,
                        formulaText
                    )
                    .setFormatter(formatter)
            );
        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            value instanceof Number ?
                EXPRESSION_NUMBER_KIND.create((Number) value) :
                value,
            formattedText
        );
    }

    @Test
    public void testLoadMultipleCellRangesComputeIfNecessaryCachesCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(this.cell(b2, "=1+2"));

        final SpreadsheetCell first = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context
        );

        final SpreadsheetCell second = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context
        );

        assertSame(first, second, "different instances of SpreadsheetCell returned not cached");
    }

    @Test
    public void testLoadMultipleCellRangesParserFails() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(
                this.cell(
                    b2,
                    "=1+2"
                ).setParser(
                    Optional.of(
                        SpreadsheetPattern.parseNumberParsePattern("#")
                            .spreadsheetParserSelector()
                    )
                )
            );

        this.loadCellAndErrorCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            context,
            "Invalid character '=' at 0"
        );
    }

    @Test
    public void testLoadMultipleCellRangesParser() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(
                this.cell(
                    b2,
                    "123"
                ).setParser(
                    Optional.of(
                        SpreadsheetPattern.parseNumberParsePattern("$#;#")
                            .spreadsheetParserSelector()
                    )
                )
            );

        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            context,
            EXPRESSION_NUMBER_KIND.create(123),
            "123 FORMATTED_PATTERN_SUFFIX"
        );
    }

    @Test
    public void testLoadMultipleCellRangesComputeIfNecessaryKeepsExpression() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(this.cell(b2, "1/2"));

        final SpreadsheetCell first = this.loadCellOrFail(engine, b2, SpreadsheetEngineEvaluation.FORCE_RECOMPUTE, context);
        this.cellFormulaErrorOrValueAndCheck(
            first,
            LocalDate.of(
                DEFAULT_YEAR,
                2,
                1
            )
        );

        final int defaultYear = DEFAULT_YEAR + 100;

        final SpreadsheetCell second = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            this.createContext(defaultYear, context.storeRepository()));

        assertSame(first, second, "same instances of SpreadsheetCell returned should have new expression and value");

        this.cellFormulaErrorOrValueAndCheck(
            second,
            LocalDate.of(1900, 2, 1)
        );
        this.cellOutputAndCheck(
            second,
            "1900/02/01 FORMATTED_PATTERN_SUFFIX"
        );
    }

    @Test
    public void testLoadMultipleCellRangesComputeIfNecessaryHonoursExpressionIsPure() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(this.cell(b2, "1/2"));

        final SpreadsheetCell first = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            context
        );
        this.cellFormulaErrorOrValueAndCheck(
            first,
            LocalDate.of(DEFAULT_YEAR, 2, 1)
        );

        final int defaultYear = DEFAULT_YEAR + 100;

        final SpreadsheetCell second = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            this.createContext(defaultYear, context.storeRepository())
        );

        assertSame(first, second, "same instances of SpreadsheetCell returned should have new expression and value");

        this.cellFormulaErrorOrValueAndCheck(
            second,
            LocalDate.of(1900, 2, 1)
        );
        this.cellOutputAndCheck(
            second,
            "1900/02/01 FORMATTED_PATTERN_SUFFIX"
        );
    }

    @Test
    public void testLoadMultipleCellRangesComputeIfNecessaryHonoursFunctionIsPure() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(
                this.cell(
                    b2,
                    "=SpreadsheetEngineBasicTestValue()"
                )
            );

        final Object value = EXPRESSION_NUMBER_KIND.one();
        VALUE = value;

        final SpreadsheetCell first = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context
        );
        this.cellFormulaErrorOrValueAndCheck(
            first,
            value
        );
        this.cellOutputAndCheck(
            first,
            "1 FORMATTED_PATTERN_SUFFIX"
        );

        final Object value2 = EXPRESSION_NUMBER_KIND.create(2);
        VALUE = value2;

        final SpreadsheetCell second = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context
        );
        this.cellFormulaErrorOrValueAndCheck(
            second,
            value2
        );
        this.cellOutputAndCheck(
            second,
            "2 FORMATTED_PATTERN_SUFFIX"
        );
    }

    @Test
    public void testLoadMultipleCellRangesComputeIfNecessaryCachesCellWithInvalidFormulaAndErrorCached() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(this.cell(b2, "=1+2+"));

        final SpreadsheetCell first = this.loadCellOrFail(engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context);
        this.checkNotEquals(
            SpreadsheetFormula.NO_VALUE,
            first.formula()
                .error(),
            () -> "Expected error absent=" + first
        );

        final SpreadsheetCell second = this.loadCellOrFail(engine, b2, SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY, context);
        assertSame(first, second, "different instances of SpreadsheetCell returned not cached");

        this.cellOutputAndCheck(
            second,
            "#ERROR " + FORMATTED_PATTERN_SUFFIX
        );
    }

    @Test
    public void testLoadMultipleCellRangesForceRecomputeIgnoresValue() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(
                this.cell(
                    b2,
                    "1/2"
                )
            );

        final SpreadsheetCell first = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            context
        );
        this.cellFormulaErrorOrValueAndCheck(
            first,
            LocalDate.of(
                DEFAULT_YEAR,
                2,
                1
            )
        );

        final int defaultYear = DEFAULT_YEAR + 100;

        final SpreadsheetCell second = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            this.createContext(
                defaultYear,
                context.storeRepository()
            )
        );

        assertNotSame(first, second, "same instances of SpreadsheetCell returned should have new expression and value");
        this.cellFormulaErrorOrValueAndCheck(
            second,
            LocalDate.of(
                defaultYear,
                2,
                1
            )
        );
        this.cellOutputAndCheck(
            second,
            "2000/02/01 FORMATTED_PATTERN_SUFFIX"
        );
    }

    @Test
    public void testLoadMultipleCellRangesForceRecomputeIgnoresCache() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        cellStore.save(this.cell(b2, "=1"));

        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("$C$3");
        cellStore.save(this.cell(c3, "=" + b2));

        final SpreadsheetCell first = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            context
        );

        cellStore.save(
            this.cell(
                b2,
                "=999"
            )
        );

        final SpreadsheetCell second = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            context
        );
        assertNotSame(
            first,
            second,
            "different instances of SpreadsheetCell returned not cached"
        );
        this.checkEquals(
            Optional.of(
                EXPRESSION_NUMBER_KIND.create(999)
            ),
            second.formula()
                .errorOrValue(),
            "first should have value updated to 999 and not 1 the original value."
        );
    }

    @Test
    public void testLoadMultipleCellRangesForceRecomputeIgnoresPreviousError() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCell unsaved = this.cell(
            a1,
            "=1+$B$2"
        );
        final Set<SpreadsheetCell> saved = engine.saveCell(
            unsaved,
            context
        ).cells();

        this.checkEquals(
            this.formatCell(
                unsaved,
                EXPRESSION_NUMBER_KIND.one()
            ),
            saved.iterator().next()
        );

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("B2");
        context.storeRepository()
            .cells()
            .save(
                this.cell(
                    b2,
                    "=99"
                )
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            context,
            EXPRESSION_NUMBER_KIND.create(1 + 99),
            "100 FORMATTED_PATTERN_SUFFIX"
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithComputeThenSkipEvaluate() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        context.storeRepository()
            .cells()
            .save(this.cell(b2, "=1+2"));

        final SpreadsheetCell first = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context
        );
        final SpreadsheetCell second = this.loadCellOrFail(
            engine,
            b2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context
        );

        assertSame(
            first,
            second,
            "different instances of SpreadsheetCell returned not cached"
        );
    }

    @Test
    public void testLoadMultipleCellRangesManyCellsFormulasWithoutCrossCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("$C$2");
        final SpreadsheetCellReference d2 = SpreadsheetSelection.parseCell("$D$2");

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();
        cellStore.save(this.cell(b2, "=1+2"));
        cellStore.save(this.cell(c2, "=3+4"));
        cellStore.save(this.cell(d2, "=5+6"));

        this.loadCellAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            1 + 2
        );
        this.loadCellAndCheck(
            engine,
            c2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            3 + 4
        );
        this.loadCellAndCheck(
            engine,
            d2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            5 + 6
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaCrossCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("$C$2");

        VALUE = BigDecimal.ZERO;

        final SpreadsheetCell cellB2 = this.cell(
            b2,
            "=1+2+SpreadsheetEngineBasicTestValue()"
        );

        engine.saveCell(
            cellB2,
            context
        );
        final SpreadsheetCell cellC2 = this.cell(
            c2,
            "=3+4+" + b2
        );
        engine.saveCell(
            cellC2,
            context
        );

        // updating this counter results in $A having its value recomputed forcing a cascade update of $b and $c
        VALUE = 100;

        // dont need to load C2, because B2 was unchanged.
        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            cellB2,
                            100 + 3
                        ),
                        this.formatCell(
                            cellC2,
                            3 + 4 + (1 + 2 + 100) // 3+4+(b2)
                        )
                    )
                ).setReferences(
                    references("b2=c2")
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithFormulaCrossCellReferences2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("$C$2");
        final SpreadsheetCellReference d2 = SpreadsheetSelection.parseCell("$D$2");

        VALUE = BigDecimal.ZERO;

        final SpreadsheetCell cellB2 = this.cell(
            b2,
            "=1+2+SpreadsheetEngineBasicTestValue()"
        );

        engine.saveCell(
            cellB2,
            context
        );

        final SpreadsheetCell cellC2 = this.cell(
            c2,
            "=3+4+" + b2
        );

        engine.saveCell(
            cellC2,
            context
        );

        final SpreadsheetCell cellD2 = this.cell(
            d2,
            "=5+6+" + b2
        );

        engine.saveCell(
            cellD2,
            context
        );

        // updating this counter results in $A having its value recomputed forcing a cascade update of $b and $c
        VALUE = 100;

        // should only load B2,
        // C2, D2 will not have changed and shouldnt be loaded.
        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            cellB2,
                            100 + 3
                        ),
                        this.formatCell(
                            cellC2,
                            3 + 4 + 100 + 3
                        ),
                        this.formatCell(
                            cellD2,
                            5 + 6 + 100 + 3
                        )
                    )
                ).setReferences(
                    references("b2=c2,d2")
                ).setColumnWidths(
                    columnWidths("B,C,D")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testLoadMultipleCellRangesWhereValueLabelInvalidFails() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        context.storeRepository()
            .cells()
            .save(
                this.cell(
                    a1,
                    "=INVALIDLABEL"
                )
            );

        this.loadCellAndErrorCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            "Label not found"
        );
    }

    @Test
    public void testLoadMultipleCellRangesWhereValueIsCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();
        cellStore.save(
            this.cell(
                a1,
                "=B1"
            )
        );
        cellStore.save(
            this.cell(
                b1,
                "=3+4"
            )
        );

        // formula
        this.loadCellAndCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            3 + 4
        );

        // reference to B1 which has formula
        this.loadCellAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            3 + 4
        );
    }

    @Test
    public void testLoadMultipleCellRangesWhereValueIsLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");

        final SpreadsheetStoreRepository repository = context.storeRepository();

        final SpreadsheetCellStore cellStore = repository.cells();
        cellStore.save(
            this.cell(
                a1,
                "=" + LABEL.value()
            )
        );
        cellStore.save(
            this.cell(
                b1,
                "=3+4"
            )
        );

        repository.labels()
            .save(
                SpreadsheetLabelMapping.with(LABEL, b1)
            );

        // formula
        this.loadCellAndCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            3 + 4
        );

        // reference to B1 which has formula
        this.loadCellAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            3 + 4
        );
    }

    @Test
    public void testLoadCellWithSpreadsheetDeltaPropertiesCells() {
        this.loadCellAndCheck(
            SpreadsheetDeltaProperties.CELLS
        );
    }

    @Test
    public void testLoadCellWithSpreadsheetDeltaPropertiesCellsLabel() {
        this.loadCellAndCheck(
            SpreadsheetDeltaProperties.CELLS,
            SpreadsheetDeltaProperties.LABELS
        );
    }

    @Test
    public void testLoadCellWithSpreadsheetDeltaPropertiesCellsColumnWidths() {
        this.loadCellAndCheck(
            SpreadsheetDeltaProperties.CELLS,
            SpreadsheetDeltaProperties.COLUMN_WIDTHS
        );
    }

    @Test
    public void testLoadCellWithSpreadsheetDeltaPropertiesCellsRowHeights() {
        this.loadCellAndCheck(
            SpreadsheetDeltaProperties.CELLS,
            SpreadsheetDeltaProperties.ROW_HEIGHTS
        );
    }

    @Test
    public void testLoadCellWithSpreadsheetDeltaPropertiesAll() {
        this.loadCellAndCheck(SpreadsheetDeltaProperties.ALL);
    }

    private void loadCellAndCheck(final SpreadsheetDeltaProperties... deltaProperties) {
        this.loadCellAndCheck(
            Sets.of(deltaProperties)
        );
    }

    private void loadCellAndCheck(final Set<SpreadsheetDeltaProperties> deltaProperties) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetCell cell = this.cell(a1, "=1+2");

        context.storeRepository()
            .cells()
            .save(cell);

        final SpreadsheetLabelMapping label = LABEL.setLabelMappingReference(a1);

        context.storeRepository()
            .labels()
            .save(label);

        final SpreadsheetDelta delta = engine.loadCells(
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            deltaProperties,
            context
        );

        if (deltaProperties.contains(SpreadsheetDeltaProperties.CELLS)) {
            this.checkNotEquals(
                Sets.empty(),
                delta.cells(),
                () -> "SpreadsheetCellReferenceSet.parse should have cell, " + deltaProperties
            );
        } else {
            this.checkEquals(
                Sets.empty(),
                delta.cells(),
                () -> "SpreadsheetCellReferenceSet.parse should be empty, " + deltaProperties
            );
        }

        this.checkEquals(
            deltaProperties.contains(SpreadsheetDeltaProperties.LABELS) ? Sets.of(label) : Sets.empty(),
            delta.labels(),
            () -> "labels, " + deltaProperties
        );

        this.checkEquals(
            deltaProperties.contains(SpreadsheetDeltaProperties.COLUMN_WIDTHS) ?
                Maps.of(a1.column(), COLUMN_WIDTH) :
                SpreadsheetDelta.NO_COLUMN_WIDTHS,
            delta.columnWidths(),
            () -> "columnWidths, " + deltaProperties
        );

        this.checkEquals(
            deltaProperties.contains(SpreadsheetDeltaProperties.ROW_HEIGHTS) ?
                Maps.of(a1.row(), ROW_HEIGHT) :
                SpreadsheetDelta.NO_ROW_HEIGHTS,
            delta.rowHeights(),
            () -> "rowHeights, " + deltaProperties
        );
    }

    @Test
    public void testLoadCellWhenFormulaEmptyTextAndValueWhenSkipEvaluate() {
        final String value = "Hello";

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of(value)
            )
        ).setStyle(STYLE);

        this.loadCellAndCheck(
            cell,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            cell // doesnt format
        );
    }

    @Test
    public void testLoadCellWithFormulaEmptyTextAndValueWhenSkipEvaluateAlreadyFormatted() {
        final String value = "Hello";

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of(value)
            )
        ).setOutput(
            Optional.of(TextNode.text("Formatted Hello"))
        ).setStyle(STYLE);

        this.loadCellAndCheck(
            cell,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            cell // doesnt format
        );
    }

    @Test
    public void testLoadCellWithFormulaEmptyTextAndValueWhenComputeIfNecessary() {
        final String value = "Hello";

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of(value)
            )
        ).setStyle(STYLE);

        this.loadCellAndCheck(
            cell,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            this.formatCell(cell)
        );
    }

    @Test
    public void testLoadCellWithFormulaEmptyTextAndValueWhenForceRecompute() {
        final String value = "Hello";

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of(value)
            )
        ).setOutput(
            Optional.of(TextNode.text("This Formatted must be replaced!"))
        ).setStyle(STYLE);

        this.loadCellAndCheck(
            cell,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            this.formatCell(cell)
        );
    }

    @Test
    public void testLoadCellWithFormulaEmptyTextAndValueWhenClearValueErrorSkipEvaluate() {
        final String value = "Hello";

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of(value)
            )
        ).setStyle(STYLE);

        this.loadCellAndCheck(
            cell,
            SpreadsheetEngineEvaluation.CLEAR_VALUE_ERROR_SKIP_EVALUATE,
            cell
        );
    }

    private void loadCellAndCheck(final SpreadsheetCell cell,
                                  final SpreadsheetEngineEvaluation evaluation,
                                  final SpreadsheetCell expected) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        context.storeRepository()
            .cells()
            .save(cell);

        final SpreadsheetDelta delta = engine.loadCells(
            cell.reference(),
            evaluation,
            Sets.of(
                SpreadsheetDeltaProperties.CELLS
            ),
            context
        );

        this.checkEquals(
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(expected)
            ),
            delta
        );
    }

    @Test
    public void testLoadCellWithNullValue() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setValue(
                        Optional.empty() // null value
                    )
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        null
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithFormulaText() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello")
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        Optional.of("Hello"),
                        STYLE
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithFormulaTextAndValueTypeText() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello")
                        .setValueType(
                            Optional.of(ValueType.TEXT)
                        )
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        Optional.of("Hello"),
                        STYLE
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithFormulaTextAndValueTypeNumber() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setText("12")
                        .setValueType(
                            Optional.of(ValueType.TEXT)
                        )
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        Optional.of("12"),
                        STYLE
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithValue() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final Optional<Object> value = Optional.of("Hello");

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setValue(value)
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        value,
                        STYLE
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithValueTypeTextAndText() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final Optional<Object> value = Optional.of(
            "Hello"
        );

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setValueType(
                        Optional.of(ValueType.TEXT)
                    ).setValue(value)
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    a1Cell.setOutput(
                        Optional.of(
                            TextNode.text("Hello FORMATTED_PATTERN_SUFFIX")
                                .setTextStyle(STYLE)
                        )
                    )
                )
            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithValueTypeNumberAndText() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setValueType(
                        Optional.of(ValueType.NUMBER)
                    ).setText("'12")
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell.setFormula(
                            a1Cell.formula()
                                .setValue(
                                    Optional.of(
                                        EXPRESSION_NUMBER_KIND.create(12)
                                    )
                                )
                        )
                    )
                )
            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithValueTypeCurrencyValueAndCurrencyValue() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final Optional<Object> value = Optional.of(
            CurrencyValue.with(
                12,
                CURRENCY_CODE
            )
        );

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setValueType(
                        Optional.of(ValueType.CURRENCY_VALUE)
                    ).setValue(value)
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    a1Cell.setOutput(
                        Optional.of(
                            TextNode.text("12 FORMATTED_PATTERN_SUFFIX")
                                .setTextStyle(STYLE)
                        )
                    )
                )
            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithValueTypeCurrencyValueAndNumber() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final Optional<Object> value = Optional.of(12);

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setValueType(
                        Optional.of(ValueType.CURRENCY_VALUE)
                    ).setValue(value)
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        value,
                        STYLE
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithCurrencyAndNumber() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final Optional<Object> value = Optional.of(12);

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                        SpreadsheetFormula.EMPTY.setValue(value)
                    ).setCurrency(OPTIONAL_CURRENCY)
                    .setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        value,
                        STYLE
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithCurrencyAndNumber2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final Optional<Object> value = Optional.of(12);

        final SpreadsheetCell a1Cell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(
                        SpreadsheetFormula.EMPTY.setValue(value)
                    ).setCurrency(OPTIONAL_DIFFERENT_CURRENCY)
                    .setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        value,
                        STYLE
                    )
                )

            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithLabels() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetCell savedCell = context.storeRepository()
            .cells()
            .save(
                a1.setFormula(SpreadsheetFormula.EMPTY)
                    .setStyle(STYLE)
            );

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(a1);
        engine.saveLabel(
            mapping,
            context
        );

        this.loadCellsAndCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.FORCE_RECOMPUTE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(savedCell)
                )
            ).setReferences(
                references("A1=LABEL123")
            ).setLabels(
                Sets.of(mapping)
            ).setColumnWidths(columnWidths("A")
            ).setRowHeights(rowHeights("1")
            ).setColumnCount(OptionalInt.of(1)
            ).setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testLoadCellWithFormulaReferencesToMissingCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");

        final SpreadsheetCell b2Cell = context.storeRepository()
            .cells()
            .save(
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=A1+10")
                ).setStyle(STYLE)
            );

        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        b2Cell,
                        0 + 10 // A1 is missing and given a value of 0
                    )
                )
            ).setColumnWidths(columnWidths("B")
            ).setRowHeights(rowHeights("2")
            ).setColumnCount(OptionalInt.of(2)
            ).setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithCellRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCell b2 = cellStore.save(
            this.cell(
                SpreadsheetSelection.parseCell("B2"),
                "=22"
            )
        );

        final SpreadsheetCell c3 = cellStore.save(
            this.cell(
                SpreadsheetSelection.parseCell("c3"),
                "=33"
            )
        );

        this.checkEquals(
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            EXPRESSION_NUMBER_KIND.create(22)
                        ),
                        this.formatCell(
                            c3,
                            EXPRESSION_NUMBER_KIND.create(33)
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B3,C2")
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                ),
            engine.loadCells(
                SpreadsheetSelection.parseCellRange("B2:C3"),
                SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
                SpreadsheetDeltaProperties.ALL,
                context
            )
        );
    }

    // saveCell.........................................................................................................

    @Test
    public void testSaveCellFormulaEmpty() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell("a1", "");
        final SpreadsheetCell a1Formatted = this.formatCell(a1);
        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1Formatted)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(cellStore, a1Formatted);
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(cellReferenceStore, 0);
    }

    @Test
    public void testSaveCellFormulaSelfReferenceCycle() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=A1"
        );
        final SpreadsheetCell a1CellFormatted = this.formatCell(
            a1Cell,
            SpreadsheetError.cycle(a1Cell.reference())
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1CellFormatted)
                ).setReferences(
                    references("A1=A1")
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(cellStore, a1CellFormatted);
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(
            cellReferenceStore,
            1
        );
    }

    @Test
    public void testSaveCellFormulaEmptyTwice() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            ""
        );
        final SpreadsheetCell a1Formatted = this.formatCell(a1Cell);
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(a1Formatted)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(a1Formatted)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    @Test
    public void testSaveCellFormulaInvalidDate() {
        this.saveCellWithErrorAndCheck(
            "1999/99/31",
            SpreadsheetErrorKind.VALUE.setMessage(
                "Invalid value for MonthOfYear (valid values 1 - 12): 99"
            )
        );
    }

    @Test
    public void testSaveCellFormulaInvalidDateTime() {
        this.saveCellWithErrorAndCheck(
            "1999/99/31 12:58",
            SpreadsheetErrorKind.VALUE.setMessage("Invalid value for MonthOfYear (valid values 1 - 12): 99")
        );
    }

    @Test
    public void testSaveCellFormulaInvalidTime() {
        this.saveCellWithErrorAndCheck(
            "12:99",
            SpreadsheetErrorKind.VALUE.setMessage("Invalid value for MinuteOfHour (valid values 0 - 59): 99")
        );
    }

    private void saveCellWithErrorAndCheck(final String formula,
                                           final SpreadsheetError error) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell("a1", formula);
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            error
        );

        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1Formatted
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(cellStore, a1Formatted);
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(cellReferenceStore, 0);
    }

    @Test
    public void testSaveCellFormulaMathExpression() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell("a1", "=1+2");
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            3
        );
        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1Formatted
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(cellStore, a1Formatted);
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(cellReferenceStore, 0);
    }

    @Test
    public void testSaveCellFormulaMathExpression2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        final SpreadsheetCell a1 = this.cell(
            "$A$1",
            "=1+2"
        );
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            3
        );

        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1Formatted)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2 = this.cell(
            "$B$2",
            "=3+4"
        );
        final SpreadsheetCell b2Formatted = this.formatCell(
            b2,
            7
        );

        this.saveCellAndCheck(
            engine,
            b2,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        b2Formatted
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetCell c3 = this.cell(
            "$C$3",
            "=5+6"
        );
        final SpreadsheetCell c3Formatted = this.formatCell(
            c3,
            11
        );

        this.saveCellAndCheck(
            engine,
            c3,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(c3Formatted)
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.loadCellStoreAndCheck(cellStore, a1Formatted, b2Formatted, c3Formatted);
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(cellReferenceStore, 0);

        this.loadReferencesAndCheck(
            cellReferenceStore,
            a1.reference()
        ); // references to A1 -> none
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            a1.reference()
        ); // references parse A1 -> none

        this.loadReferencesAndCheck(
            cellReferenceStore,
            b2.reference()
        ); // references to B2 -> none
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            b2.reference()
        ); // references parse B2 -> none

        this.loadReferencesAndCheck(
            cellReferenceStore,
            c3.reference()
        ); // references to C3 -> none
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            c3.reference()
        ); // references parse C3 -> none
    }

    @Test
    public void testSaveCellValueRecomputedPreviouslyWithErrors() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");

        final SpreadsheetCell cell = this.cell(
            b2,
            SpreadsheetFormula.EMPTY
                .setText("=1+2")
                .setValue(
                    Optional.of(
                        SpreadsheetErrorKind.VALUE.setMessage("error!")
                    )
                )
        );

        this.saveCellAndCheck(
            engine,
            cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            cell,
                            1 + 2
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveCellStyleReformats() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");

        final SpreadsheetCell cell = b2.setFormula(
            SpreadsheetFormula.EMPTY
                .setText("=1+2")
        );

        final SpreadsheetCell cellWithValue = this.formatCell(
            cell,
            1 + 2,
            TextStyle.EMPTY
        );

        this.saveCellAndCheck(
            engine,
            cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        cellWithValue
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final TextStyle newStyle = TextStyle.EMPTY
            .set(
                TextStylePropertyName.COLOR,
                Color.parse("#123456")
            );

        this.saveCellAndCheck(
            engine,
            cellWithValue.setStyle(newStyle),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            cell.setStyle(newStyle),
                            1 + 2,
                            newStyle
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveCellFormulaMissingCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=b2"
        );

        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            null
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellFormulaRefreshesReference1() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=b2"
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=99"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            null
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            99 // refreshed because reference to newly saved b2
                        ),
                        this.formatCell(
                            b2Cell,
                            99
                        )
                    )
                ).setReferences(
                    references("b2=A1")
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveCellFormulaRefreshesReference2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=1"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=200+a1"
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            200 + 1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveCellFormulaRefreshesReference3() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=1"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=200+a1"
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            200 + 1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.loadCellsAndCheck(
            engine,
            a1Cell.reference(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1
                        )
                    )
                ).setReferences(
                    references("A1=B2")
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.loadCellsAndCheck(
            engine,
            b2Cell.reference(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            200 + 1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveCellFormulaRefreshesMissingReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=C3"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            null
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=C3"
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            null
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=99"
        );

        this.saveCellAndCheck(
            engine,
            c3Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            99
                        ),
                        this.formatCell(
                            b2Cell,
                            99
                        ),
                        this.formatCell(
                            c3Cell,
                            99
                        )
                    )
                ).setReferences(
                    references("c3=A1,B2")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );
    }

    @Test
    public void testSaveCellFormulaLabelCycleToSelf() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(SpreadsheetSelection.A1);

        engine.saveLabel(
            mapping,
            context
        );

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "=" + LABEL
        );
        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            SpreadsheetError.cycle(
                                a1.reference()
                            )
                        )
                    )
                ).setReferences(references("A1=Label123")
                ).setLabels(
                    Sets.of(mapping)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellFormulaLabelToSelf() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(SpreadsheetSelection.A1);

        engine.saveLabel(
            mapping,
            context
        );

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "=LABEL123"
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(a1),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            SpreadsheetError.cycle(
                                a1.reference()
                            )
                        )
                    )
                ).setReferences(references("A1=LABEL123")
                ).setLabels(
                    Sets.of(mapping)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellFormulaUnknownLabelReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName unknown = SpreadsheetSelection.labelName("UNKNOWNLABEL");

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=1+" + unknown
        );
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            SpreadsheetError.selectionNotFound(unknown)
        );
        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1Formatted
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();
        final SpreadsheetLabelReferencesStore labelReferencesStore = repository.labelReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1Formatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(cellReferenceStore, 0);

        this.loadReferencesAndCheck(
            labelReferencesStore,
            unknown,
            a1.reference()
        );
    }

    @Test
    public void testSaveLabelRefreshesCellWithUknownLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=10+B2LABEL"
        );

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            SpreadsheetError.referenceNotFound(b2Label)
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetLabelMapping b2Mapping = b2Label.setLabelMappingReference(
            SpreadsheetSelection.parseCell("B2")
        );

        this.saveLabelAndCheck(
            engine,
            b2Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            10 + 0
                        )
                    )
                ).setLabels(
                    Sets.of(b2Mapping)
                ).setReferences(
                    references("B2=B2LABEL")
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellFormulaWithLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "$A$1",
            "=10"
        );

        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1,
                        10
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            SpreadsheetSelection.labelName("A1LABEL"),
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1,
                        10
                    )
                )
            ).setLabels(
                Sets.of(mapping)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetCell b2 = this.cell(
            "$B$2",
            "=5+A1LABEL"
        );

        this.saveCellAndCheck(
            engine,
            b2,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            5 + 10
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveCellRefreshesLabelReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetLabelReferencesStore labelReferencesStore = repository.labelReferences();

        final SpreadsheetCell b2Cell = this.cell(
            "$B$2",
            "=99"
        );

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping b2Mappings = SpreadsheetLabelMapping.with(
            b2Label,
            b2Cell.reference()
        );

        this.saveLabelAndCheck(
            engine,
            b2Mappings,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(b2Mappings)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        final SpreadsheetCell a1Cell = this.cell(
            "$A$1",
            "=1+" + b2Label
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1 + 0 // B2LABEL -> missing B2 = 0
                    )
                )
            ).setLabels(
                Sets.of(b2Mappings)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1 + 99 // 1 + B2LABEL
                    ),
                    this.formatCell(
                        b2Cell,
                        99
                    )
                )
            ).setLabels(
                Sets.of(
                    b2Label.setLabelMappingReference(
                        b2Cell.reference()
                    )
                )
            ).setReferences(references("B2=B2LABEL")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testSaveCellFormulaIndirectCycle() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=b2"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            null
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=a1"
        );

        final SpreadsheetCell a1CellFormatted = this.formatCell(
            a1Cell,
            SpreadsheetError.cycle(
                b2Cell.reference()
            )
        );

        final SpreadsheetCell b2CellFormatted = this.formatCell(
            b2Cell,
            SpreadsheetError.cycle(
                a1Cell.reference()
            )
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    a1CellFormatted,
                    b2CellFormatted
                )
            ).setReferences(
                references("B2=A1")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1CellFormatted,
            b2CellFormatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(
            cellReferenceStore,
            2
        ); // b2 -> a1 & a1 -> b2
    }

    @Test
    public void testSaveCellFormulaDoubleIndirectCycle() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=b2"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            null
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=c3"
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            null
                        )
                    )
                ).setReferences(
                    references("B2=A1")
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=a1"
        );

        final SpreadsheetCell a1CellFormatted = this.formatCell(
            a1Cell,
            SpreadsheetError.cycle(
                c3Cell.reference()
            )
        );

        final SpreadsheetCell b2CellFormatted = this.formatCell(
            b2Cell,
            SpreadsheetError.cycle(
                c3Cell.reference()
            )
        );

        final SpreadsheetCell c3CellFormatted = this.formatCell(
            c3Cell,
            SpreadsheetError.cycle(
                a1Cell.reference()
            )
        );

        this.saveCellAndCheck(
            engine,
            c3Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    a1CellFormatted,
                    b2CellFormatted,
                    c3CellFormatted
                )
            ).setReferences(
                references("C3=B2")
            ).setColumnWidths(
                columnWidths("A,B,C")
            ).setRowHeights(
                rowHeights("1,2,3")
            ).setColumnCount(
                OptionalInt.of(3)
            ).setRowCount(
                OptionalInt.of(3)
            )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1CellFormatted,
            b2CellFormatted,
            c3CellFormatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(
            cellReferenceStore,
            3
        );
    }

    @Test
    public void testSaveCellFormulaRefreshesMultipleCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=1"
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
        final SpreadsheetCell b2Cell = this.cell(
            "B2",
            "=20+A1"
        );
        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            20 + 1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetCell c3Cell = this.cell(
            "C3",
            "=A1+300"
        );
        this.saveCellAndCheck(
            engine,
            c3Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3Cell,
                            1 + 300
                        )
                    )
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        // verify all the references for A1
        this.loadMultipleCellRangesAndCheck(
            engine,
            Sets.of(
                SpreadsheetSelection.parseCellRange("A1:C3")
            ),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1
                    ),
                    this.formatCell(
                        b2Cell,
                        20 + 1
                    ),
                    this.formatCell(
                        c3Cell,
                        1 + 300
                    )
                )
            ).setDeletedCells(
                SpreadsheetCellReferenceSet.parse("B1,C1,A2,C2,A3,B3")
            ).setReferences(
                references("A1=B2,C3")
            ).setColumnWidths(
                columnWidths("A,B,C")
            ).setRowHeights(
                rowHeights("1,2,3")
            ).setColumnCount(
                OptionalInt.of(3)
            ).setRowCount(
                OptionalInt.of(3)
            ).setWindow(
                SpreadsheetViewportWindows.parse("A1:C3")
            )
        );
    }

    @Test
    public void testSaveCellFormulaDifferentReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=1"
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
        final SpreadsheetCell b2Cell = this.cell(
            "B2",
            "=20+A1"
        );
        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            20 + 1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        {
            final SpreadsheetCell c3Cell = this.cell(
                "C3",
                "=A1+300"
            );
            this.saveCellAndCheck(
                engine,
                c3Cell,
                context,
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            this.formatCell(
                                c3Cell,
                                1 + 300
                            )
                        )
                    ).setColumnWidths(
                        columnWidths("C")
                    ).setRowHeights(
                        rowHeights("3")
                    ).setColumnCount(
                        OptionalInt.of(3)
                    ).setRowCount(
                        OptionalInt.of(3)
                    )
            );

            // verify all the references for A1
            this.loadMultipleCellRangesAndCheck(
                engine,
                Sets.of(
                    SpreadsheetSelection.parseCellRange("A1:C3")
                ),
                SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
                SpreadsheetDeltaProperties.ALL,
                context,
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1
                        ),
                        this.formatCell(
                            b2Cell,
                            20 + 1
                        ),
                        this.formatCell(
                            c3Cell,
                            1 + 300
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B1,C1,A2,C2,A3,B3")
                ).setReferences(
                    references("A1=B2,C3")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                ).setWindow(
                    SpreadsheetViewportWindows.parse("A1:C3")
                )
            );
        }

        // save c3 again with a different formula mentioning different cell
        {
            final SpreadsheetCell c3Cell = this.cell(
                "C3",
                "=B2+300"
            );
            this.saveCellAndCheck(
                engine,
                c3Cell,
                context,
                SpreadsheetDelta.EMPTY
                    .setCells(
                        Sets.of(
                            this.formatCell(
                                c3Cell,
                                21 + 300
                            )
                        )
                    ).setColumnWidths(
                        columnWidths("C")
                    ).setRowHeights(
                        rowHeights("3")
                    ).setColumnCount(
                        OptionalInt.of(3)
                    ).setRowCount(
                        OptionalInt.of(3)
                    )
            );

            // verify all the references for A1
            this.loadMultipleCellRangesAndCheck(
                engine,
                Sets.of(
                    SpreadsheetSelection.parseCellRange("A1:C3")
                ),
                SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
                SpreadsheetDeltaProperties.ALL,
                context,
                SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1
                        ),
                        this.formatCell(
                            b2Cell,
                            20 + 1
                        ),
                        this.formatCell(
                            c3Cell,
                            21 + 300
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B1,C1,A2,C2,A3,B3")
                ).setReferences(
                    references("A1=B2;B2=C3")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                ).setWindow(
                    SpreadsheetViewportWindows.parse("A1:C3")
                )
            );
        }
    }

    @Test
    public void testSaveCellAndLoad() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=1"
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetLabelName a1Label = SpreadsheetSelection.labelName("A1LABEL");
        final SpreadsheetLabelMapping a1Mapping = a1Label.setLabelMappingReference(
            a1Cell.reference()
        );

        this.saveLabelAndCheck(
            engine,
            a1Mapping,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1
                    )
                )
            ).setLabels(
                Sets.of(a1Mapping)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "B2",
            "=20"
        );
        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        b2Cell,
                        20
                    )
                )
            ).setColumnWidths(
                columnWidths("B")
            ).setRowHeights(
                rowHeights("2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping b2Mapping = b2Label.setLabelMappingReference(
            b2Cell.reference()
        );

        this.saveLabelAndCheck(
            engine,
            b2Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            20
                        )
                    )
                ).setLabels(
                    Sets.of(b2Mapping)
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetCell c3Cell = this.cell(
            "C3",
            "=A1LABEL+B2LABEL+300"
        );
        this.saveCellAndCheck(
            engine,
            c3Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3Cell,
                            1 + 20 + 300
                        )
                    )
                ).setLabels(
                    Sets.of(
                        a1Mapping,
                        b2Mapping
                    )
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        // verify all the references for labels
        this.loadMultipleCellRangesAndCheck(
            engine,
            Sets.of(
                SpreadsheetSelection.parseCellRange("A1:C3")
            ),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1
                    ),
                    this.formatCell(
                        b2Cell,
                        20
                    ),
                    this.formatCell(
                        c3Cell,
                        1 + 20 + 300
                    )
                )
            ).setLabels(
                Sets.of(
                    a1Mapping,
                    b2Mapping
                )
            ).setDeletedCells(
                SpreadsheetCellReferenceSet.parse("B1,C1,A2,C2,A3,B3")
            ).setReferences(
                references("A1=A1LABEL;B2=B2LABEL")
            ).setColumnWidths(
                columnWidths("A,B,C")
            ).setRowHeights(
                rowHeights("1,2,3")
            ).setColumnCount(
                OptionalInt.of(3)
            ).setRowCount(
                OptionalInt.of(3)
            ).setWindow(
                SpreadsheetViewportWindows.parse("A1:C3")
            )
        );
    }


    // saveCell tests with non expression formula's only value literals.................................................

    @Test
    public void testSaveCellFormulaApostropheString() {
        this.saveCellAndLoadAndFormattedCheck(
            "'Hello",
            "Hello"
        );
    }

    @Test
    public void testSaveCellFormulaDateLiteral() {
        this.saveCellAndLoadAndFormattedCheck(
            "1999/12/31",
            LocalDate.of(1999, 12, 31)
        );
    }

    @Test
    public void testSaveCellFormulaDateLiteralAndArabicDecimalNumberSymbols() {
        this.saveCellAndLoadAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(
                    arabicDigits(31) +
                        "/" +
                        arabicDigits(12) +
                        "/" +
                        arabicDigits(1999)
                )
            ).setDecimalNumberSymbols(
                Optional.of(ARABIC_DECIMAL_NUMBER_SYMBOLS)
            ).setParser(
                Optional.of(
                    SpreadsheetParserSelector.parse("date dd/mm/yyyy")
                )
            ).setStyle(STYLE),
            LocalDate.of(1999, 12, 31),
            ARABIC_NUMBER_FORMATTER_CONTEXT
        );
    }

    @Test
    public void testSaveCellFormulaDateLiteralAndFrenchDateTimeSymbolsAndArabicDecimalNumberSymbols() {
        this.saveCellAndLoadAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(
                    arabicDigits(31) +
                        "/décembre/" +
                        arabicDigits(1999)
                )
            ).setDateTimeSymbols(
                Optional.of(FRANCE_DATE_TIME_SYMBOLS)
            ).setDecimalNumberSymbols(
                Optional.of(ARABIC_DECIMAL_NUMBER_SYMBOLS)
            ).setParser(
                Optional.of(
                    SpreadsheetParserSelector.parse("date dd/mmmm/yyyy")
                )
            ).setStyle(STYLE),
            LocalDate.of(1999, 12, 31),
            FRANCE_DATE_ARABIC_NUMBER_FORMATTER_CONTEXT
        );
    }

    @Test
    public void testSaveCellFormulaDateLiteralAndFrenchDateNumberSymbolsAndArabicDecimalNumberSymbols2() {
        this.saveCellAndLoadAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(
                    arabicDigits(31) +
                        "/décembre/" +
                        arabicDigits(1999)
                )
            ).setDateTimeSymbols(
                Optional.of(FRANCE_DATE_TIME_SYMBOLS)
            ).setDecimalNumberSymbols(
                Optional.of(ARABIC_DECIMAL_NUMBER_SYMBOLS)
            ).setParser(
                Optional.of(
                    SpreadsheetParserSelector.parse("date dd/mmmm/yyyy")
                )
            ).setStyle(STYLE),
            LocalDate.of(1999, 12, 31),
            FRANCE_DATE_ARABIC_NUMBER_FORMATTER_CONTEXT
        );
    }

    @Test
    public void testSaveCellFormulaDateTimeLiteral() {
        this.saveCellAndLoadAndFormattedCheck(
            "1999/12/31 12:34",
            LocalDateTime.of(
                LocalDate.of(1999, 12, 31),
                LocalTime.of(12, 34)
            )
        );
    }

    @Test
    public void testSaveCellFormulaDateTimeLiteralAndArabicDecimalNumberSymbols() {
        this.saveCellAndLoadAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(
                    arabicDigits(12) +
                        ':' +
                        arabicDigits(34) +
                        " " +
                        arabicDigits(31) +
                        "/décembre/" +
                        arabicDigits(1999)
                )
            ).setDateTimeSymbols(
                Optional.of(FRANCE_DATE_TIME_SYMBOLS)
            ).setDecimalNumberSymbols(
                Optional.of(ARABIC_DECIMAL_NUMBER_SYMBOLS)
            ).setParser(
                Optional.of(
                    SpreadsheetParserSelector.parse("date-time hh:mm dd/mmmm/yyyy")
                )
            ).setStyle(STYLE),
            LocalDateTime.of(
                LocalDate.of(1999, 12, 31),
                LocalTime.of(12, 34)
            ),
            FRANCE_DATE_ARABIC_NUMBER_FORMATTER_CONTEXT
        );
    }

    @Test
    public void testSaveCellFormulaNumberLiteral() {
        this.saveCellAndLoadAndFormattedCheck(
            "123",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testSaveCellFormulaNumberLiteralAndArabicDecimalNumberSymbols() {
        this.saveCellAndLoadAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(
                    arabicDigits(12) +
                        ARABIC_DECIMAL_NUMBER_SYMBOLS.decimalSeparator() +
                        arabicDigits(34)
                )
            ).setDecimalNumberSymbols(
                Optional.of(
                    ARABIC_DECIMAL_NUMBER_SYMBOLS
                )
            ).setParser(
                Optional.of(
                    SpreadsheetParserSelector.parse("number 00.00")
                )
            ).setStyle(STYLE),
            EXPRESSION_NUMBER_KIND.create(12.34),
            ARABIC_NUMBER_FORMATTER_CONTEXT
        );
    }

    @Test
    public void testSaveCellFormulaNumber() {
        this.saveCellAndLoadAndFormattedCheck(
            "=123",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testSaveCellFormulaNumberExpression() {
        this.saveCellAndLoadAndFormattedCheck(
            "=123+456.75",
            EXPRESSION_NUMBER_KIND.create(123 + 456.75)
        );
    }

    @Test
    public void testSaveCellFormulaNumberGreaterThan() {
        this.saveCellAndLoadAndFormattedCheck(
            "=123>45",
            true
        );
    }

    @Test
    public void testSaveCellFormulaNumberLessThanEquals() {
        this.saveCellAndLoadAndFormattedCheck(
            "=123<=45",
            false
        );
    }

    @Test
    public void testSaveCellFormulaStringEqualsSameCase() {
        this.saveCellAndLoadAndFormattedCheck(
            "=\"hello\"=\"hello\"",
            true
        );
    }

    @Test
    public void testSaveCellFormulaStringEqualsDifferentCase() {
        this.saveCellAndLoadAndFormattedCheck(
            "=\"hello\"=\"HELLO\"",
            true
        );
    }

    @Test
    public void testSaveCellFormulaStringEqualsDifferent() {
        this.saveCellAndLoadAndFormattedCheck(
            "=\"hello\"=\"different\"",
            false
        );
    }

    @Test
    public void testSaveCellFormulaStringNotEqualsSameCase() {
        this.saveCellAndLoadAndFormattedCheck(
            "=\"hello\"<>\"hello\"",
            false
        );
    }

    @Test
    public void testSaveCellFormulaStringNotEqualsDifferentCase() {
        this.saveCellAndLoadAndFormattedCheck(
            "=\"hello\"<>\"HELLO\"",
            false
        );
    }

    @Test
    public void testSaveCellFormulaStringNotEqualsDifferent() {
        this.saveCellAndLoadAndFormattedCheck(
            "=\"hello\"<>\"different\"",
            true
        );
    }

    @Test
    public void testSaveCellFormulaTimeLiteral() {
        this.saveCellAndLoadAndFormattedCheck(
            "12:34",
            LocalTime.of(12, 34)
        );
    }

    @Test
    public void testSaveCellFormulaTimeLiteralAndArabicDecimalNumberSymbols() {
        this.saveCellAndLoadAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(
                    arabicDigits(12) + ':' + arabicDigits(34)
                )
            ).setDecimalNumberSymbols(
                Optional.of(
                    ARABIC_DECIMAL_NUMBER_SYMBOLS
                )
            ).setParser(
                Optional.of(
                    SpreadsheetParserSelector.parse("time hh:mm")
                )
            ).setStyle(STYLE),
            LocalTime.of(
                12,
                34
            ),
            FRANCE_DATE_ARABIC_NUMBER_FORMATTER_CONTEXT
        );
    }

    private void saveCellAndLoadAndFormattedCheck(final String formula,
                                                  final Object value) {
        this.saveCellAndLoadAndFormattedCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText(formula)
            ).setStyle(STYLE),
            value,
            TEXT_FORMATTER_CONTEXT
        );
    }

    private void saveCellAndLoadAndFormattedCheck(final SpreadsheetCell a1,
                                                  final Object value,
                                                  final SpreadsheetFormatterContext formatterContext) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext engineContext = this.createContext();

        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            Optional.of(value),
            STYLE,
            formatterContext
        );

        final SpreadsheetDelta result = engine.saveCell(a1, engineContext);
        final SpreadsheetCellStore cellStore = engineContext.storeRepository()
            .cells();

        final SpreadsheetDelta expected = SpreadsheetDelta.EMPTY
            .setCells(
                Sets.of(
                    a1Formatted
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(
                    engine.columnCount(engineContext)
                )
            ).setRowCount(
                OptionalInt.of(
                    engine.rowCount(engineContext)
                )
            );
        this.checkEquals(
            expected,
            result,
            () -> "saveCell " + a1
        );

        this.loadCellStoreAndCheck(
            cellStore,
            a1Formatted
        );
    }

    @Test
    public void testSaveCellValue() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final ExpressionNumber value = EXPRESSION_NUMBER_KIND.create(123);

        final SpreadsheetCell a1Cell = SpreadsheetCell.with(
            SpreadsheetSelection.A1,
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of(value)
            )
        ).setStyle(STYLE);

        final SpreadsheetDelta result = engine.saveCell(
            a1Cell,
            context
        );

        final SpreadsheetDelta expected = SpreadsheetDelta.EMPTY
            .setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        value
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(
                    engine.columnCount(context)
                )
            ).setRowCount(
                OptionalInt.of(
                    engine.rowCount(context)
                )
            );
        this.checkEquals(
            expected,
            result,
            () -> "saveCell " + a1Cell
        );
    }

    @Test
    public void testSaveCellValue2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final Optional<Object> value = Optional.of(
            EXPRESSION_NUMBER_KIND.create(123)
        );

        final SpreadsheetCell a1Cell = SpreadsheetCell.with(
            SpreadsheetSelection.A1,
            SpreadsheetFormula.EMPTY.setValue(value)
        ).setStyle(STYLE);

        final SpreadsheetDelta result = engine.saveCell(
            a1Cell,
            context
        );

        final TextNode formatted = METADATA.spreadsheetFormatter(
            SPREADSHEET_FORMATTER_PROVIDER,
            PROVIDER_CONTEXT
        ).format(
            value,
            TEXT_FORMATTER_CONTEXT
        ).get();

        final SpreadsheetDelta expected = SpreadsheetDelta.EMPTY
            .setCells(
                Sets.of(
                    a1Cell.setOutput(
                        Optional.of(
                            STYLE.replace(formatted)
                                .root()
                        )
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(
                    engine.columnCount(context)
                )
            ).setRowCount(
                OptionalInt.of(
                    engine.rowCount(context)
                )
            );
        this.checkEquals(
            expected,
            result,
            () -> "saveCell " + a1Cell
        );
    }

    @Test
    public void testSaveCellValidatorProviderUnknownValidator() {
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-unknown-validator");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.EMPTY
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.EMPTY
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            throw new IllegalArgumentException("Unknown validator " + validatorSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorSelector)
            ).setStyle(STYLE);

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1.setFormula(
                                a1Formula.setError(
                                    Optional.of(
                                        SpreadsheetErrorKind.VALIDATION.setMessage("Unknown validator test-unknown-validator")
                                    )
                                )
                            ).setValidator(
                                Optional.of(validatorSelector)
                            ).setStyle(STYLE)
                            .setOutput(
                                Optional.of(
                                    TextNode.text("#VALUE! " + FORMATTED_PATTERN_SUFFIX)
                                        .setTextStyle(STYLE)
                                )
                            )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellValidatorProviderThrowsSpreadsheetErrorException() {
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-validator-123");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final Object value = "Value123";

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            throw new SpreadsheetErrorException(
                                SpreadsheetErrorKind.VALUE.setMessageAndValue(
                                    "Unable to convert",
                                    value
                                )
                            );
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorSelector)
            ).setStyle(STYLE);

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1.setFormula(
                                a1Formula.setError(
                                    Optional.of(
                                        SpreadsheetErrorKind.VALIDATION.setMessageAndValue(
                                            "Unable to convert",
                                            value
                                        )
                                    )
                                )
                            ).setValidator(
                                Optional.of(validatorSelector)
                            ).setStyle(STYLE)
                            .setOutput(
                                Optional.of(
                                    TextNode.text("#VALUE! " + FORMATTED_PATTERN_SUFFIX)
                                        .setTextStyle(STYLE)
                                )
                            )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }
    
    @Test
    public void testSaveCellValidatorThrows() {
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-validator-123");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (validatorSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            throw new RuntimeException("Validator throws 123");
                                        }
                                    }
                                );
                            }
                            throw new IllegalArgumentException("Unknown validator " + validatorSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorSelector)
            ).setStyle(STYLE);

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        SpreadsheetSelection.A1.setFormula(
                                a1Formula.setError(
                                    Optional.of(
                                        SpreadsheetErrorKind.VALIDATION.setMessage("Validator throws 123")
                                    )
                                )
                            ).setValidator(
                                Optional.of(validatorSelector)
                            ).setStyle(STYLE)
                            .setOutput(
                                Optional.of(
                                    TextNode.text("#VALUE! " + FORMATTED_PATTERN_SUFFIX)
                                        .setTextStyle(STYLE)
                                )
                            )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellValidatorPass() {
        final ConverterSelector formulaConverterSelector = ConverterSelector.parse("null-to-number");
        final ConverterSelector validationConverterSelector = ConverterSelector.parse("fake");
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-validator-123");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
                .concat(
                    ConverterAlias.parse(formulaConverterSelector.text())
                )
        ).set(
            SpreadsheetMetadataPropertyName.FORMULA_CONVERTER,
            formulaConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER,
            validationConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    new FakeConverterProvider() {
                        @Override
                        public <C extends ConverterContext> Converter<C> converter(final ConverterName name,
                                                                                   final List<?> values,
                                                                                   final ProviderContext context) {
                            if (formulaConverterSelector.name().equals(name)) {
                                return Cast.to(
                                    SpreadsheetConverters.nullToNumber()
                                );
                            }
                            if (validationConverterSelector.name().equals(name)) {
                                return Cast.to(
                                    Converters.fake()
                                );
                            }
                            return CONVERTER_PROVIDER.converter(
                                name,
                                values,
                                context
                            );
                        }
                    },
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (validatorSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return this.noValidationErrors();
                                        }
                                    }
                                );
                            }
                            throw new IllegalArgumentException("Unknown validator " + validatorSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorSelector)
            ).setStyle(STYLE);

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(a1Cell)
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellValidatorFails() {
        final ValidationErrorList<SpreadsheetValidationReference> validationError = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(SpreadsheetSelection.A1)
                    .setMessage("ValidationConverterErrorMessage")
            );

        final ConverterSelector formulaConverterSelector = ConverterSelector.parse("null-to-number");
        final ConverterSelector formattingConverterSelector = ConverterSelector.parse("text");
        final ConverterSelector validationConverterSelector = ConverterSelector.parse("fake");
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-validator-123");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
                .concat(
                    ConverterAlias.parse("null-to-number")
                ).concat(
                    ConverterAlias.parse("text")
                )
        ).set(
            SpreadsheetMetadataPropertyName.FORMULA_CONVERTER,
            formulaConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER,
            formattingConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER,
            validationConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    new FakeConverterProvider() {
                        @Override
                        public <C extends ConverterContext> Converter<C> converter(final ConverterName name,
                                                                                   final List<?> values,
                                                                                   final ProviderContext context) {
                            if (formulaConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (formattingConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (validationConverterSelector.name().equals(name)) {
                                return Converters.fake();
                            }
                            throw new IllegalArgumentException("Unknown converter " + name);
                        }
                    },
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (validatorSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return validationError;
                                        }
                                    }
                                );
                            }
                            throw new IllegalArgumentException("Unknown validator " + validatorSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorSelector)
            ).setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Cell.formula()
                .setError(
                    SpreadsheetError.validationErrors(validationError)
                )
        ).setOutput(
            Optional.of(
                TextNode.text("#ERROR " + FORMATTED_PATTERN_SUFFIX)
                    .setTextStyle(STYLE)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellValidatorWithValidationConverter() {
        final Object converterInput = this;
        final ValidationErrorList<SpreadsheetValidationReference> converterOutput = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(SpreadsheetSelection.A1)
                    .setMessage("ValidationConverterErrorMessage")
            );

        final ConverterSelector formulaConverterSelector = ConverterSelector.parse("null-to-number");
        final ConverterSelector formattingConverterSelector = ConverterSelector.parse("text");
        final ConverterSelector validationConverterSelector = ConverterSelector.parse("test-validation-converter");
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-validator-123");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY.concat(
                ConverterAlias.parse(formulaConverterSelector.text())
            ).concat(
                ConverterAlias.parse(formattingConverterSelector.text())
            ).concat(
                ConverterAlias.parse(validationConverterSelector.text())
            )
        ).set(
            SpreadsheetMetadataPropertyName.FORMULA_CONVERTER,
            formulaConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER,
            formattingConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER,
            validationConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.parse(validatorSelector.valueText())
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    new FakeConverterProvider() {
                        @Override
                        public <C extends ConverterContext> Converter<C> converter(final ConverterName name,
                                                                                   final List<?> values,
                                                                                   final ProviderContext context) {
                            if (formulaConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (formattingConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (validationConverterSelector.name().equals(name)) {
                                return new FakeConverter<>() {

                                    @Override
                                    public <T> Either<T, String> convert(final Object value,
                                                                         final Class<T> type,
                                                                         final C context) {


                                        return this.successfulConversion(
                                            type.cast(converterOutput),
                                            type
                                        );
                                    }
                                };
                            }
                            throw new IllegalArgumentException("Unknown converter " + name);
                        }
                    },
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (validatorSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return context.convertOrFail(
                                                converterInput,
                                                ValidationErrorList.class
                                            );
                                        }
                                    }
                                );
                            }
                            throw new IllegalArgumentException("Unknown validator " + validatorSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorSelector)
            ).setStyle(STYLE);

        // https://github.com/mP1/walkingkooka-spreadsheet/issues/6765
        final SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Cell.formula()
                .setError(
                    SpreadsheetError.validationErrors(converterOutput)
                )
        ).setOutput(
            Optional.of(
                TextNode.text(
                    "#ERROR " + FORMATTED_PATTERN_SUFFIX
                ).setTextStyle(STYLE)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellValidatorWithValidationFunction() {
        final ValidationErrorList<SpreadsheetValidationReference> validationErrors = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(SpreadsheetSelection.A1)
                    .setMessage("ValidationConverterErrorMessage")
            );

        final String functionName = "TestValidationFunction";
        final ExpressionFunctionSelector validationFunctionSelector = SpreadsheetExpressionFunctions.parseSelector(functionName);
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-validator-123");

        final SpreadsheetMetadata metadata = METADATA.set(
                SpreadsheetMetadataPropertyName.FUNCTIONS,
                SpreadsheetExpressionFunctions.parseAliasSet(functionName)
            )
            .set(
                SpreadsheetMetadataPropertyName.VALIDATION_FUNCTIONS,
                SpreadsheetExpressionFunctions.parseAliasSet(
                    validationFunctionSelector.text()
                )
            ).set(
                SpreadsheetMetadataPropertyName.VALIDATORS,
                ValidatorAliasSet.parse(validatorSelector.valueText())
            ).set(
                SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
                ValidatorAliasSet.parse(validatorSelector.valueText())
            );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    ExpressionFunctionProviders.basic(
                        Url.parseAbsolute("https://example.com/functions"),
                        SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY,
                        Sets.of(
                            new FakeExpressionFunction<>() {
                                @Override
                                public Object apply(final List<Object> parameters,
                                                    final SpreadsheetExpressionEvaluationContext context) {
                                    return validationErrors;
                                }

                                @Override
                                public Class<Object> returnType() {
                                    return Object.class;
                                }

                                @Override
                                public List<ExpressionFunctionParameter<?>> parameters(int count) {
                                    return NO_PARAMETERS;
                                }

                                @Override
                                public Optional<ExpressionFunctionName> name() {
                                    return Optional.of(
                                        SpreadsheetExpressionFunctions.name(functionName)
                                    );
                                }
                            }
                        )
                    ),
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (validatorSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return Cast.to(
                                                context.expressionEvaluationContext(value)
                                                    .evaluateExpression(
                                                        Expression.call(
                                                            Expression.namedFunction(
                                                                SpreadsheetExpressionFunctions.name(functionName)
                                                            ),
                                                            Lists.empty()
                                                        )
                                                    )
                                            );
                                        }
                                    }
                                );
                            }
                            throw new IllegalArgumentException("Unknown validator " + validatorSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorSelector)
            ).setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Cell.formula()
                .setError(
                    SpreadsheetError.validationErrors(validationErrors)
                )
        ).setOutput(
            Optional.of(
                TextNode.text(
                    SpreadsheetError.validationErrors(validationErrors)
                        .get()
                        .text() +
                        ' ' +
                        FORMATTED_PATTERN_SUFFIX
                ).setTextStyle(STYLE)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellValidatorRefreshesValidatorErrors() {
        final ValidationChoiceList choices = ValidationChoiceList.EMPTY.concat(
            ValidationChoice.with(
                "Label1",
                Optional.of(11)
            )
        ).concat(
            ValidationChoice.with(
                "Label2",
                Optional.of(22)
            )
        );

        final ValidationErrorList<SpreadsheetValidationReference> validationErrorsFail1 = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(
                    SpreadsheetSelection.A1
                ).setMessage("Validation failure 111!!!")
                    .setValue(
                        Optional.of(choices)
                    )
            );

        final ValidationErrorList<SpreadsheetValidationReference> validationErrorsFail2 = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(
                        SpreadsheetSelection.A1
                    ).setMessage("Validation failure 222!!!")
                    .setValue(
                        Optional.of(choices)
                    )
            );

        final ConverterSelector formulaConverterSelector = ConverterSelector.parse("null-to-number");
        final ConverterSelector formattingConverterSelector = ConverterSelector.parse("text");
        final ConverterSelector validationConverterSelector = ConverterSelector.parse("fake");
        final ValidatorSelector validatorFailSelector = ValidatorSelector.parse("test-fail-validator-1");
        final ValidatorSelector validatorPassSelector = ValidatorSelector.parse("test-fail-validator-2");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
                .concat(
                    ConverterAlias.parse("null-to-number")
                ).concat(
                    ConverterAlias.parse("text")
                )
        ).set(
            SpreadsheetMetadataPropertyName.FORMULA_CONVERTER,
            formulaConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER,
            formattingConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER,
            validationConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.parse("test-fail-validator-1, test-fail-validator-2")
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.parse("test-fail-validator-1, test-fail-validator-2")
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    new FakeConverterProvider() {
                        @Override
                        public <C extends ConverterContext> Converter<C> converter(final ConverterName name,
                                                                                   final List<?> values,
                                                                                   final ProviderContext context) {
                            if (formulaConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (formattingConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (validationConverterSelector.name().equals(name)) {
                                return Converters.fake();
                            }
                            throw new IllegalArgumentException("Unknown converter " + name);
                        }
                    },
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (validatorFailSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return validationErrorsFail1;
                                        }
                                    }
                                );
                            }
                            if (validatorPassSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return validationErrorsFail2;
                                        }
                                    }
                                );
                            }
                            throw new IllegalArgumentException("Unknown validator " + validatorFailSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorFailSelector)
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Cell.formula()
                .setValue(
                    Optional.of(value)
                ).setError(
                    SpreadsheetError.validationErrors(validationErrorsFail1)
                )
        ).setOutput(
            Optional.of(
                TextNode.text("#ERROR " + FORMATTED_PATTERN_SUFFIX)
                    .setTextStyle(STYLE)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        a1Cell = a1Cell.setValidator(
                Optional.of(validatorPassSelector)
            );

        a1FormattedCell = a1Cell.setFormula(
            a1Cell.formula()
                .setValue(
                    Optional.of(value)
                ).setError(
                    SpreadsheetError.validationErrors(validationErrorsFail2)
                )
        ).setOutput(
            Optional.of(
                TextNode.text("#ERROR " + FORMATTED_PATTERN_SUFFIX)
                    .setTextStyle(STYLE)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellValidatorRefreshes() {
        final ValidationChoiceList choices = ValidationChoiceList.EMPTY.concat(
            ValidationChoice.with(
                "Label1",
                Optional.of(11)
            )
        ).concat(
            ValidationChoice.with(
                "Label2",
                Optional.of(22)
            )
        );

        final ValidationErrorList<SpreadsheetValidationReference> validationErrorsFail = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(
                        SpreadsheetSelection.A1
                    ).setMessage("Validation failed!!!")
                    .setValue(
                        Optional.of(choices)
                    )
            );

        final ValidationErrorList<SpreadsheetValidationReference> validationErrorsPass = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(
                    SpreadsheetSelection.A1
                ).setValue(
                    Optional.of(choices)
                )
            );

        final ConverterSelector formulaConverterSelector = ConverterSelector.parse("null-to-number");
        final ConverterSelector formattingConverterSelector = ConverterSelector.parse("text");
        final ConverterSelector validationConverterSelector = ConverterSelector.parse("fake");
        final ValidatorSelector validatorFailSelector = ValidatorSelector.parse("test-fail-validator");
        final ValidatorSelector validatorPassSelector = ValidatorSelector.parse("test-pass-validator");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
                .concat(
                    ConverterAlias.parse("null-to-number")
                ).concat(
                    ConverterAlias.parse("text")
                )
        ).set(
            SpreadsheetMetadataPropertyName.FORMULA_CONVERTER,
            formulaConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER,
            formattingConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER,
            validationConverterSelector
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATORS,
            ValidatorAliasSet.parse("test-fail-validator-, test-pass-validator")
        ).set(
            SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
            ValidatorAliasSet.parse("test-fail-validator-, test-pass-validator")
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    new FakeConverterProvider() {
                        @Override
                        public <C extends ConverterContext> Converter<C> converter(final ConverterName name,
                                                                                   final List<?> values,
                                                                                   final ProviderContext context) {
                            if (formulaConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (formattingConverterSelector.name().equals(name)) {
                                return CONVERTER_PROVIDER.converter(name, values, context);
                            }
                            if (validationConverterSelector.name().equals(name)) {
                                return Converters.fake();
                            }
                            throw new IllegalArgumentException("Unknown converter " + name);
                        }
                    },
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (validatorFailSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return validationErrorsFail;
                                        }
                                    }
                                );
                            }
                            if (validatorPassSelector.equals(selector)) {
                                return Cast.to(
                                    new FakeValidator<SpreadsheetValidationReference, SpreadsheetValidatorContext>() {
                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validate(final Object value,
                                                                                                              final SpreadsheetValidatorContext context) {
                                            return validationErrorsPass;
                                        }
                                    }
                                );
                            }
                            throw new IllegalArgumentException("Unknown validator " + validatorFailSelector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final Object value = "Value123";
        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setValidator(
                Optional.of(validatorFailSelector)
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Cell.formula()
                .setValue(
                    Optional.of(value)
                ).setError(
                    SpreadsheetError.validationErrors(validationErrorsFail)
                )
        ).setOutput(
            Optional.of(
                TextNode.text("#ERROR " + FORMATTED_PATTERN_SUFFIX)
                    .setTextStyle(STYLE)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        a1Cell = a1Cell.setValidator(
            Optional.of(validatorPassSelector)
        );

        a1FormattedCell = a1Cell.setFormula(
            a1Cell.formula()
                .setValue(
                    Optional.of(value)
                ).setError(
                    SpreadsheetError.validationErrors(validationErrorsPass)
                )
        ).setOutput(
            Optional.of(
                TextNode.text(value + " " + FORMATTED_PATTERN_SUFFIX)
                    .setTextStyle(STYLE)
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }
    
    @Test
    public void testSaveCellDateTimeSymbols() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.remove(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
            SpreadsheetFormatterSelector.parse("date-time ddd/mmmm/yyyy")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setDateTimeSymbols(
                Optional.of(FRANCE_DATE_TIME_SYMBOLS)
            ).setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("ven./décembre/1999")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDateTimeSymbolsReformats() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.remove(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
            SpreadsheetFormatterSelector.parse("date-time ddd/mmmm/yyyy")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        
        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setDateTimeSymbols(
                Optional.of(FRANCE_DATE_TIME_SYMBOLS)
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("ven./décembre/1999")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        a1Cell = a1Cell.setFormula(a1Formula)
            .setDateTimeSymbols(
                Optional.of(DATE_TIME_SYMBOLS)
            );

        a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("Fri./December/1999") // <--- refreshed
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDateTimeSymbolsMetadataMissing() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.remove(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
            SpreadsheetFormatterSelector.parse("date-time ddd/mmmm/yyyy")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("Fri./December/1999")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDateTimeSymbolsLocaleGermanyMetadataMissingDateTimeSymbols() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.remove(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
            SpreadsheetFormatterSelector.parse("date-time ddd/mmmm/yyyy")
        ).set(
            SpreadsheetMetadataPropertyName.LOCALE,
            Locale.GERMANY
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("Fr./Dezember/1999")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDecimalNumberSymbols() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS,
            DateTimeSymbols.fromDateFormatSymbols(
                new DateFormatSymbols(Locale.GERMANY) // ignored
            )
        ).set(
            SpreadsheetMetadataPropertyName.NUMBER_FORMATTER,
            SpreadsheetFormatterSelector.parse("number $000.00")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final ExpressionNumber value = EXPRESSION_NUMBER_KIND.create(123.75);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setDecimalNumberSymbols(
                Optional.of(
                    DecimalNumberSymbols.fromDecimalFormatSymbols(
                        '+',
                        new DecimalFormatSymbols(Locale.FRANCE)
                    )
                )
            ).setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text(EURO_SYMBOL + "123,75")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDateTimeSymbolsMetadata() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS,
            FRANCE_DATE_TIME_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
            SpreadsheetFormatterSelector.parse("date-time ddd/mmmm/yyyy")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("ven./décembre/1999")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDecimalNumberSymbolsMetadataMissing() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.remove(
            SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.NUMBER_FORMATTER,
            SpreadsheetFormatterSelector.parse("number $000.00")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final ExpressionNumber value = EXPRESSION_NUMBER_KIND.create(123.75);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("$123.75")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDecimalNumberSymbolsLocaleGermanyMetadataMissing() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.remove(
            SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.NUMBER_FORMATTER,
            SpreadsheetFormatterSelector.parse("number $000.00")
        ).set(
            SpreadsheetMetadataPropertyName.LOCALE,
            Locale.GERMANY
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final ExpressionNumber value = EXPRESSION_NUMBER_KIND.create(123.75);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text(EURO_SYMBOL + "123,75") // EURO
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDecimalNumberSymbolsMetadata() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_SYMBOLS,
            DecimalNumberSymbols.fromDecimalFormatSymbols(
                '+',
                new DecimalFormatSymbols(Locale.FRANCE)
            )
        ).set(
            SpreadsheetMetadataPropertyName.NUMBER_FORMATTER,
            SpreadsheetFormatterSelector.parse("number $000.00")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final ExpressionNumber value = EXPRESSION_NUMBER_KIND.create(123.75);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text(EURO_SYMBOL + "123,75") // EURO
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellDecimalNumberSymbolsReformats() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS,
            DateTimeSymbols.fromDateFormatSymbols(
                new DateFormatSymbols(Locale.GERMANY) // ignored
            )
        ).set(
            SpreadsheetMetadataPropertyName.NUMBER_FORMATTER,
            SpreadsheetFormatterSelector.parse("number $000.00")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final ExpressionNumber value = EXPRESSION_NUMBER_KIND.create(123.75);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setDecimalNumberSymbols(
                Optional.of(
                    DecimalNumberSymbols.fromDecimalFormatSymbols(
                        '+',
                        new DecimalFormatSymbols(Locale.FRANCE)
                    )
                )
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text(EURO_SYMBOL + "123,75")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        a1Cell = a1Cell.setFormula(a1Formula)
            .setDecimalNumberSymbols(
                Optional.of(DECIMAL_NUMBER_SYMBOLS)
            ).setStyle(STYLE);

        a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("$123.75")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellLocale() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetMetadata metadata = METADATA.remove(
            SpreadsheetMetadataPropertyName.DATE_TIME_SYMBOLS
        ).set(
            SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
            SpreadsheetFormatterSelector.parse("date-time ddd/mmmm/yyyy")
        );
        final SpreadsheetEngineContext context = this.createContext(metadata);

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );
        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setLocale(
                Optional.of(Locale.FRENCH)
            ).setStyle(STYLE);

        final SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("ven./décembre/1999")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellFormatterUnknown() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetEngineContext context = this.createContext();

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );

        final SpreadsheetFormatterSelector formatter = SpreadsheetFormatterSelector.parse("unknown-formatter");

        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setFormatter(
                Optional.of(formatter)
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Formula.setError(
                Optional.of(
                    SpreadsheetErrorKind.FORMATTING.setMessageAndValue(
                        "Unknown formatter unknown-formatter",
                        formatter
                    )
                )
            )
        ).setOutput(
            Optional.of(
                TextNode.text("#ERROR")
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellFormatterThrows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );

        final SpreadsheetFormatterSelector formatterSelector = SpreadsheetFormatterSelector.parse("throwing-formatter");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.CONVERTERS,
            ConverterAliasSet.EMPTY
        ).set(
            SpreadsheetMetadataPropertyName.FORMATTERS,
            SpreadsheetFormatterAliasSet.parse(formatterSelector.valueText())
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    new FakeSpreadsheetFormatterProvider() {

                        @Override
                        public SpreadsheetFormatter spreadsheetFormatter(final SpreadsheetFormatterSelector selector,
                                                                         final ProviderContext context) {
                            if (formatterSelector.equals(selector)) {
                                return new FakeSpreadsheetFormatter() {

                                    @Override
                                    public Optional<TextNode> format(final Optional<Object> value,
                                                                     final SpreadsheetFormatterContext context) {
                                        throw new RuntimeException("Formatter throws 123");
                                    }
                                };
                            }
                            return SPREADSHEET_FORMATTER_PROVIDER.spreadsheetFormatter(selector, context);
                        }
                    },
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setFormatter(
                Optional.of(formatterSelector)
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Formula.setError(
                Optional.of(
                    SpreadsheetErrorKind.FORMATTING.setMessageAndValue(
                        "Formatter throws 123",
                        formatterSelector
                    )
                )
            )
        ).setOutput(
            Optional.of(
                TextNode.text("#ERROR")
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellFormatterReformats() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetEngineContext context = this.createContext();

        final LocalDateTime value = LocalDateTime.of(1999, 12, 31, 12, 58, 59);

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setValue(
            Optional.of(value)
        );

        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setFormatter(
                Optional.of(
                    SpreadsheetFormatterSelector.parse("date-time d/m/yy")
                )
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("31/12/99")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        a1Cell = a1Cell.setFormatter(
            Optional.of(
                SpreadsheetFormatterSelector.parse("date-time ddddd/mmmm/yyyy")
            )
        );

        a1FormattedCell = a1Cell.setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("Friday/December/1999")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellParserReformats() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();

        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetFormula a1Formula = SpreadsheetFormula.EMPTY.setText("01/02/03");

        LocalDate value = LocalDate.of(2003, 2, 1);

        SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(a1Formula)
            .setFormatter(
                Optional.of(
                    SpreadsheetFormatterSelector.parse("date d/mmmm/yyyy")
                )
            ).setParser(
                Optional.of(
                    SpreadsheetParserSelector.parse("date d/m/yy")
                )
            ).setStyle(STYLE);

        SpreadsheetCell a1FormattedCell = a1Cell.setFormula(
            a1Formula.setToken(
                Optional.of(
                    SpreadsheetFormulaParserToken.date(
                        Lists.<ParserToken>of(
                            SpreadsheetFormulaParserToken.dayNumber(1, "01"),
                            SpreadsheetFormulaParserToken.textLiteral("/", "/"),
                            SpreadsheetFormulaParserToken.monthNumber(2, "02"),
                            SpreadsheetFormulaParserToken.textLiteral("/", "/"),
                            SpreadsheetFormulaParserToken.year(3, "03")
                        ),
                        "01/02/03"
                    )
                )
            ).setExpression(
                Optional.of(
                    Expression.value(value)
                )
            ).setValue(
                Optional.of(value)
            )
        ).setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("1/February/2003")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        a1Cell = a1Cell.setParser(
            Optional.of(
                SpreadsheetParserSelector.parse("date yy/mm/dd")
            )
        );

        value = LocalDate.of(2001, 2, 3);

        a1FormattedCell = a1Cell.setFormula(
            a1Formula.setToken(
                Optional.of(
                    SpreadsheetFormulaParserToken.date(
                        Lists.<ParserToken>of(
                            SpreadsheetFormulaParserToken.year(1, "01"),
                            SpreadsheetFormulaParserToken.textLiteral("/", "/"),
                            SpreadsheetFormulaParserToken.monthNumber(2, "02"),
                            SpreadsheetFormulaParserToken.textLiteral("/", "/"),
                            SpreadsheetFormulaParserToken.dayNumber(3, "03")
                        ),
                        "01/02/03"
                    )
                )
            ).setExpression(
                Optional.of(
                    Expression.value(value)
                )
            ).setValue(
                Optional.of(value)
            )
        ).setOutput(
            Optional.of(
                STYLE.setChildren(
                    Lists.of(
                        TextNode.text("3/February/2001")
                    )
                )
            )
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(a1FormattedCell)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );
    }

    @Test
    public void testSaveCellTwice() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell("a1", "'Hello");
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            "Hello"
        );

        final SpreadsheetDelta saved = SpreadsheetDelta.EMPTY
            .setCells(
                Sets.of(
                    a1Formatted
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            );

        this.saveCellAndCheck(
            engine,
            a1,
            context,
            saved
        );

        this.saveCellAndCheck(
            engine,
            a1,
            context,
            saved
        );

        this.loadCellStoreAndCheck(
            context.storeRepository()
                .cells(),
            a1Formatted
        );
    }

    @Test
    public void testSaveCellFormulaCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");

        final SpreadsheetCell a1Cell = this.cell(
            "$A$1",
            "=1+" + b2
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1 + 0
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetCellReferencesStore cellReferenceStore = context.storeRepository()
            .cellReferences();

        this.loadReferencesAndCheck(
            cellReferenceStore,
            a1Cell.reference()
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            a1Cell.reference()
        );

        this.loadReferencesAndCheck(
            cellReferenceStore,
            b2,
            a1Cell.reference()
        );
    }

    // saveCells........................................................................................................

    @Test
    public void testSaveCellsWithNoCells() {
        this.saveCellsAndCheck(
            this.createSpreadsheetEngine(),
            SpreadsheetDelta.NO_CELLS,
            this.createContext(),
            SpreadsheetDelta.EMPTY.setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testSaveCellsWithOnlyExpressionValues() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell("a1", "=1+2");
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            3
        );

        final SpreadsheetCell b2 = this.cell("b2", "=4+5");
        final SpreadsheetCell b2Formatted = this.formatCell(
            b2,
            9
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1, b2
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1Formatted,
                        b2Formatted
                    )
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1Formatted,
            b2Formatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(cellReferenceStore, 0);
    }

    @Test
    public void testSaveCellsFormulaIndirectCycle() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=b2"
        );
        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=a1"
        );

        final SpreadsheetCell a1CellFormatted = this.formatCell(
            a1Cell,
            SpreadsheetError.cycle(
                b2Cell.reference()
            )
        );

        final SpreadsheetCell b2Formatted = this.formatCell(
            b2Cell,
            SpreadsheetError.cycle(
                b2Cell.reference()
            )
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1Cell,
                b2Cell
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1CellFormatted,
                        b2Formatted
                    )
                ).setReferences(references("A1=B2;B2=A1")
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1CellFormatted,
            b2Formatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(
            cellReferenceStore,
            2
        ); // b2 -> a1 & a1 -> b2
    }

    @Test
    public void testSaveCellsFormulaDoubleIndirectCycle() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=b2"
        );
        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=c3"
        );
        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=a1"
        );

        final SpreadsheetCell a1CellFormatted = this.formatCell(
            a1Cell,
            SpreadsheetError.cycle(
                c3Cell.reference()
            )
        );

        final SpreadsheetCell b2CellFormatted = this.formatCell(
            b2Cell,
            SpreadsheetError.cycle(
                c3Cell.reference()
            )
        );

        final SpreadsheetCell c3CellFormatted = this.formatCell(
            c3Cell,
            SpreadsheetError.cycle(
                a1Cell.reference()
            )
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1Cell, b2Cell, c3Cell
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1CellFormatted,
                        b2CellFormatted,
                        c3CellFormatted
                    )
                ).setReferences(
                    references("A1=C3;B2=A1;C3=B2")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1CellFormatted,
            b2CellFormatted,
            c3CellFormatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(
            cellReferenceStore,
            3
        );
    }

    @Test
    public void testSaveCellsWithOnlyWithCrossReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=100"
        );
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1Cell,
            100
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=a1+2"
        );
        final SpreadsheetCell b2Formatted = this.formatCell(
            b2Cell,
            100 + 2
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1Cell,
                b2Cell
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1Formatted,
                        b2Formatted
                    )
                ).setReferences(
                    references("a1=b2")
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();

        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadReferencesAndCheck(
            cellReferenceStore,
            b2Cell.reference()
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            a1Cell.reference(),
            b2Cell.reference()
        );

        this.loadReferencesAndCheck(
            cellReferenceStore,
            a1Cell.reference(),
            b2Cell.reference()
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            b2Cell.reference()
        );

        this.loadCellStoreAndCheck(
            repository.cells(),
            a1Formatted,
            b2Formatted
        );
        this.loadLabelStoreAndCheck(
            repository.labels()
        );
        this.countAndCheck(
            cellReferenceStore,
            1
        ); // b2 -> a1
    }

    @Test
    public void testSaveCellsWithOnlyWithCrossReferences2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell("a1", "=b2+1");
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            1000 + 1
        );

        final SpreadsheetCell b2 = this.cell("b2", "=1000");
        final SpreadsheetCell b2Formatted = this.formatCell(
            b2,
            1000
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1, b2
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1Formatted,
                        b2Formatted
                    )
                ).setReferences(
                    references("B2=A1")
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1Formatted,
            b2Formatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(cellReferenceStore, 1); // b2 -> a1
    }

    @Test
    public void testSaveCellsWithOnlyWithCrossReferences3() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=b2+100"
        );
        final SpreadsheetCell a1Formatted = this.formatCell(
            a1,
            1000 + 100
        );

        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=1000"
        );
        final SpreadsheetCell b2Formatted = this.formatCell(
            b2,
            1000
        );

        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=a1+1"
        );
        final SpreadsheetCell c3Formatted = this.formatCell(
            c3,
            1000 + 100 + 1
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1, b2, c3
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        a1Formatted,
                        b2Formatted,
                        c3Formatted
                    )
                ).setReferences(references("A1=C3;B2=A1")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1Formatted,
            b2Formatted,
            c3Formatted
        );
        this.loadLabelStoreAndCheck(labelStore);
        this.countAndCheck(
            cellReferenceStore,
            2
        );
    }

    @Test
    public void testSaveCellAfterSaveCellAndSaveLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("LABELA1");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.A1
        );

        this.saveCellAndCheck(
            engine,
            this.cell(
                "A1",
                "=99"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=99",
                            99
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=99",
                            99
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.saveCellAndCheck(
            engine,
            this.cell(
                "B2",
                "=1000"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "B2",
                            "=1000",
                            1000
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveCellAndColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping b2Mapping = SpreadsheetLabelMapping.with(
            b2Label,
            SpreadsheetSelection.parseCell("B2")
        );

        final SpreadsheetColumn a = SpreadsheetSelection.parseColumn("a")
            .column();
        engine.saveColumn(a, context);

        final SpreadsheetColumn b = SpreadsheetSelection.parseColumn("b")
            .column();
        engine.saveColumn(b, context);

        final SpreadsheetColumn c = SpreadsheetSelection.parseColumn("c")
            .column();
        engine.saveColumn(c, context);

        engine.saveCell(
            this.cell(
                "A1",
                "=" + b2Label + "+1"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                "B2",
                "=99"
            ),
            context
        );

        this.saveLabelAndCheck(
            engine,
            b2Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=" + b2Label + "+1",
                            99 + 1
                        ),
                        this.formatCell(
                            "B2",
                            "=99",
                            99
                        )
                    )
                ).setReferences(
                    references("b2=B2LABEL")
                ).setColumns(
                    Sets.of(
                        a,
                        b
                    )
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                ).setLabels(
                    Sets.of(b2Mapping)
                )
        );
    }

    // deleteCell.......................................................................................................

    @Test
    public void testDeleteCellsMatchingCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        engine.saveCell(
            this.cell(
                a1,
                "=123"
            ),
            context
        );

        this.deleteCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(a1)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );
    }

    @Test
    public void testDeleteCellsMatchingCellRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        engine.saveCell(
            this.cell(
                a1, "=111"
            ),
            context
        );

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("A2");
        engine.saveCell(
            this.cell(
                a2,
                "=222"
            ),
            context
        );

        this.deleteCellAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:A2"),
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(a1, a2)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );
    }

    @Test
    public void testDeleteCellsMatchingColumn() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        engine.saveCell(
            this.cell(
                a1, "=111"
            ),
            context
        );

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("A2");
        engine.saveCell(
            this.cell(
                a2,
                "=222"
            ),
            context
        );

        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("C3");
        engine.saveCell(
            this.cell(
                c3,
                "=333"
            ),
            context
        );

        this.deleteCellAndCheck(
            engine,
            SpreadsheetSelection.parseColumn("A"),
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(a1, a2)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );
    }

    @Test
    public void testDeleteCellsWhereCellFormulaWithCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");

        engine.saveCell(
            this.cell(
                a1,
                "=99+" + b2
            ),
            context
        );

        this.deleteCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(a1)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );

        final SpreadsheetCellReferencesStore cellReferenceStore = context.storeRepository()
            .cellReferences();

        this.loadReferencesAndCheck(
            cellReferenceStore,
            a1
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            a1
        );

        this.loadReferencesAndCheck(
            cellReferenceStore,
            b2
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            b2
        );
    }

    @Test
    public void testDeleteCellsWhereCellWithCellExternalReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");

        final SpreadsheetCell a1Cell = this.cell(
            "$A$1",
            "=1+" + b2
        );
        engine.saveCell(
            a1Cell,
            context
        );

        final SpreadsheetCell b2Cell = this.cell(
            b2,
            "=20"
        );
        engine.saveCell(
            b2Cell,
            context
        );

        this.deleteCellAndCheck(
            engine,
            b2Cell.reference(),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1 // https://github.com/mP1/walkingkooka-spreadsheet/issues/2549
                        )
                    )
                ).setReferences(references("B2=A1")
                ).setDeletedCells(
                    Sets.of(
                        b2Cell.reference()
                    )
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCellReferencesStore cellReferenceStore = context.storeRepository()
            .cellReferences();

        this.loadReferencesAndCheck(
            cellReferenceStore,
            a1Cell.reference()
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            a1Cell.reference()
        );

        this.loadReferencesAndCheck(
            cellReferenceStore,
            b2Cell.reference(),
            a1Cell.reference()
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            b2,
            a1Cell.reference()
        );
    }

    @Test
    public void testDeleteCellsIncludesColumn() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetColumnStore columnStore = context.storeRepository()
            .columns();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetColumn a = a1.column()
            .column();

        columnStore.save(a);
        columnStore.save(
            SpreadsheetSelection.parseColumn("B")
                .column()
        );

        engine.saveCell(this.cell(a1, "=123"), context);

        this.deleteCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setColumns(Sets.of(a))
                .setDeletedCells(Sets.of(a1))
                .setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );
    }

    @Test
    public void testDeleteCellWithLabelReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();
        final SpreadsheetLabelReferencesStore labelReferencesStore = repository.labelReferences();

        final SpreadsheetLabelName labelB2 = SpreadsheetSelection.labelName("LABELB2");
        final SpreadsheetCell b2 = this.cell(
            "$B$2",
            "=20"
        );
        labelStore.save(
            SpreadsheetLabelMapping.with(
                labelB2,
                b2.reference()
            )
        );

        final SpreadsheetCell a1 = this.cell(
            "$A$1",
            "=1+" + labelB2
        );
        engine.saveCell(
            a1,
            context
        );

        engine.saveCell(
            b2,
            context
        );

        this.deleteCellAndCheck(
            engine,
            a1.reference(),
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(
                        a1.reference()
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.loadReferencesAndCheck(
            cellReferenceStore,
            a1.reference()
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            a1.reference()
        );
        this.loadReferencesAndCheck(
            cellReferenceStore,
            b2.reference()
        );
        this.findCellsWithReferenceAndCheck(
            cellReferenceStore,
            b2.reference()
        );
        this.loadReferencesAndCheck(
            labelReferencesStore,
            labelB2
        );
    }

    @Test
    public void testDeleteCellWithLabelReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();
        final SpreadsheetLabelReferencesStore labelReferencesStore = repository.labelReferences();

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetCell b2Cell = this.cell(
            "$B$2",
            "=20"
        );
        final SpreadsheetLabelMapping b2LabelMapping = SpreadsheetLabelMapping.with(
            b2Label,
            b2Cell.reference()
        );
        this.saveLabelAndCheck(
            engine,
            b2LabelMapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(
                    b2LabelMapping
                )
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        final SpreadsheetCell a1 = this.cell(
            "$A$1",
            "=1+" + b2Label
        );
        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1,
                        1 + 0
                    )
                )
            ).setLabels(
                Sets.of(
                    b2LabelMapping
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1,
                        1 + 20
                    ),
                    this.formatCell(
                        b2Cell,
                        20
                    )
                )
            ).setLabels(
                Sets.of(
                    b2LabelMapping
                )
            ).setReferences(
                references("B2=B2LABEL")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        this.deleteCellAndCheck(
            engine,
            b2Cell.reference(),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            1 + 0
                        )
                    )
                ).setDeletedCells(
                    Sets.of(
                        b2Cell.reference()
                    )
                ).setLabels(
                    Sets.of(b2LabelMapping)
                ).setReferences(references("B2=B2LABEL")
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.loadReferencesAndCheck(cellReferenceStore, a1.reference());
        this.findCellsWithReferenceAndCheck(cellReferenceStore, a1.reference());

        this.loadReferencesAndCheck(cellReferenceStore, b2Cell.reference());
        this.findCellsWithReferenceAndCheck(cellReferenceStore, b2Cell.reference());

        this.loadReferencesAndCheck(labelReferencesStore, b2Label, a1.reference());
    }

    @Test
    public void testDeleteCellWithRow() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetRowStore rowStore = context.storeRepository()
            .rows();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetRow a = a1.row()
            .row();

        rowStore.save(a);
        rowStore.save(
            SpreadsheetSelection.parseRow("2")
                .row()
        );

        engine.saveCell(this.cell(a1, "=123"), context);

        this.deleteCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setRows(
                    Sets.of(a)
                ).setDeletedCells(
                    Sets.of(a1)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );
    }

    // loadColumn......................................................................................................

    @Test
    public void testLoadColumnMissingColumn() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.checkEquals(
            SpreadsheetDelta.EMPTY,
            engine.loadColumn(
                SpreadsheetSelection.parseColumn("Z"),
                context
            )
        );
    }

    @Test
    public void testLoadColumn() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetColumnReference columnReference = SpreadsheetSelection.parseColumn("Z");
        final SpreadsheetColumn column = columnReference.column()
            .setHidden(true);

        context.storeRepository()
            .columns()
            .save(column);

        this.checkEquals(
            SpreadsheetDelta.EMPTY
                .setColumns(
                    Sets.of(column)
                ),
            engine.loadColumn(
                columnReference,
                context
            )
        );
    }

    // saveColumn......................................................................................................

    @Test
    public void testSaveColumnWithoutCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.addCellWatcherThrowsUOE(context);

        final SpreadsheetColumnReference reference = SpreadsheetSelection.parseColumn("B");

        engine.saveColumn(
            reference.column(),
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .columns(),
            1
        );
    }

    @Test
    public void testSaveColumnWithCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetColumnReference reference = SpreadsheetSelection.parseColumn("B");

        final SpreadsheetCell cell = this.cell(
            reference.setRow(SpreadsheetSelection.parseRow("2")),
            "=1+2"
        );

        context.storeRepository()
            .cells()
            .save(cell);

        engine.saveColumn(
            reference.column(),
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .columns(),
            1
        );

        this.loadCellsAndCheck(
            engine,
            cell.reference(),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            EXPRESSION_NUMBER_KIND.create(3),
            "3 " + FORMATTED_PATTERN_SUFFIX
        );
    }

    // https://github.com/mP1/walkingkooka-spreadsheet/issues/2022
    @Test
    public void testSaveColumnHiddenTheUnhiddenWithCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetColumnReference reference = SpreadsheetSelection.parseColumn("B");

        final SpreadsheetCell cell = this.cell(
            reference.setRow(SpreadsheetSelection.parseRow("2")),
            "=1+2"
        );

        context.storeRepository()
            .cells()
            .save(cell);

        final SpreadsheetColumn column = reference.column();

        engine.saveColumn(
            column.setHidden(true),
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .columns(),
            1
        );

        // cell B2 in hidden column B should not load.
        this.loadCellFailsCheck(
            engine,
            cell.reference(),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context
        );

        this.checkEquals(
            SpreadsheetDelta.EMPTY
                .setColumns(
                    Sets.of(
                        column
                    )
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                ),
            engine.saveColumn(
                column.setHidden(false),
                context
            )
        );

        this.loadCellsAndCheck(
            engine,
            cell.reference(),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            EXPRESSION_NUMBER_KIND.create(3),
            "3 " + FORMATTED_PATTERN_SUFFIX
        );
    }

    // deleteColumn....................................................................................................

    @Test
    public void testDeleteColumnWithZeroNothingDeleted() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("B2");

        engine.saveCell(this.cell(b2, "=99+0"), context);

        this.addCellWatcherThrowsUOE(context);

        this.deleteColumnsAndCheck(
            engine,
            b2.column(),
            0,
            context
        );

        this.countAndCheck(context.storeRepository().cells(), 1);
    }

    @Test
    public void testDeleteColumnWithNoCellsRefreshed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b = SpreadsheetSelection.parseCell("B2"); // B2
        final SpreadsheetCellReference c = SpreadsheetSelection.parseCell("C3"); // C3

        engine.saveCell(
            this.cell(
                a,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c,
                "=5+6"
            ),
            context
        );

        this.deleteColumnsAndCheck(
            engine,
            c.column(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(c)
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.countAndCheck(context.storeRepository().cells(), 2);
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b = SpreadsheetSelection.parseCell("B2"); // B2
        final SpreadsheetCellReference c = SpreadsheetSelection.parseCell("C3"); // C3

        engine.saveCell(
            this.cell(
                a,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b,
                "=3+4"
            ),
            context
        ); // deleted/replaced by $c
        engine.saveCell(
            this.cell(
                c,
                "=5+6"
            ),
            context
        ); // becomes b3

        this.deleteColumnsAndCheck(
            engine,
            b.column(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "b3",
                            "=5+6",
                            5 + 6
                        )
                    )
                ).setDeletedCells(
                    Sets.of(b, c)
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.countAndCheck(context.storeRepository().cells(), 2);
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedAddition() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=5+6",
            5 + 6
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedExpressionNumber() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=55.5",
            55.5
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedExpressionNumber2() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=55",
            55
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedDivision() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=9/3",
            9 / 3
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedEqualsTrue() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8=8",
            true
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedEqualsFalse() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8=7",
            false
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedFunction() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=SpreadsheetEngineBasicTestSum(1,99)",
            1 + 99
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedGreaterThanTrue() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8>7",
            true
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedGreaterThanFalse() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=7>8",
            false
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedGreaterThanEqualsTrue() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8>=7",
            true
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedGreaterThanEqualsFalse() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=7>=8",
            false
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedGroup() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=(99)",
            99
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedLessThanTrue() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8<9",
            true
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedLessThanFalse() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=7<6",
            false
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedLessThanEqualsTrue() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8<=8",
            true
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedLessThanEqualsFalse() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8<=7",
            false
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedMultiplication() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=9*3",
            9 * 3
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedNegative() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=-99",
            -99
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedNotEqualsTrue() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8<>7",
            true
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedNotEqualsFalse() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=8<>8",
            false
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedPercentage() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=120%",
            1.2
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedSubtraction() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=9-7",
            9 - 7
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedText() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=\"ABC123\"",
            "ABC123"
        );
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshedAdditionWithWhitespace() {
        this.deleteColumnColumnsAfterCellsRefreshedAndCheck(
            "=1 + 2",
            1 + 2
        );
    }

    private void deleteColumnColumnsAfterCellsRefreshedAndCheck(final String formula,
                                                                final Object value) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("B2"); // B2
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("C3"); // C3

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b2,
                "=3+4"
            ),
            context
        ); // deleted/replaced by $c
        engine.saveCell(
            this.cell(
                c3,
                formula
            ),
            context
        ); // becomes b3

        this.deleteColumnsAndCheck(
            engine,
            b2.column(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell("b3", formula, value)
                    )
                ).setDeletedCells(
                    Sets.of(b2, c3)
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.countAndCheck(context.storeRepository().cells(), 2);
    }

    @Test
    public void testDeleteColumnWithColumnsAfterCellsRefreshed2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("B2"); //replaced by $c$3
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("C3");
        final SpreadsheetCellReference z99 = SpreadsheetSelection.parseCell("Z99");

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b2,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c3,
                "=5+6"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                z99,
                "=7+8"
            ),
            context
        );

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            b2.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "B3",
                            "=5+6",
                            5 + 6
                        ),
                        this.formatCell(
                            "Y99",
                            "=7+8",
                            7 + 8
                        )
                    )
                ).setDeletedCells(
                    Sets.of(b2, c3, z99)
                ).setColumnWidths(
                    columnWidths("B,C,Y,Z")
                ).setRowHeights(
                    rowHeights("2,3,99")
                ).setColumnCount(
                    OptionalInt.of(25)
                ).setRowCount(
                    OptionalInt.of(99)
                )
        );

        this.countAndCheck(context.storeRepository().cells(), 3);
    }

    @Test
    public void testDeleteColumnWithLabelsToCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference e2 = SpreadsheetSelection.parseCell("E2");

        engine.saveCell(
            this.cell(
                a1,
                "=99+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                e2,
                "=2+0+" + LABEL
            ),
            context
        );

        final SpreadsheetLabelMapping mapping = labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                a1
            )
        );

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            e2.column()
                .add(-1),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            e2.addColumn(-1),
                            "=2+0+" + LABEL,
                            2 + 99
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setDeletedCells(
                    Sets.of(e2)
                ).setColumnWidths(
                    columnWidths("D,E")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.countAndCheck(cellStore, 2);

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a1
        );
    }

    @Test
    public void testDeleteColumnWithLabelsToCellReferencedFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); // replaced by C1
        final SpreadsheetCellReference c1 = SpreadsheetSelection.parseCell("$C$1"); // A3 DELETED
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9");
        final SpreadsheetCellReference o10 = SpreadsheetSelection.parseCell("$O$10");

        engine.saveCell(this.cell(a1, "=1+" + LABEL), context);
        engine.saveCell(this.cell(b1, "=2+0"), context);
        engine.saveCell(this.cell(c1, "=3+0"), context);
        engine.saveCell(this.cell(n9, "=4+" + LABEL), context);
        engine.saveCell(this.cell(o10, "=99+0"), context); // LABEL=

        labelStore.save(SpreadsheetLabelMapping.with(LABEL, o10));

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            "=1+" + LABEL,
                            1 + 99 + 0
                        ),
                        this.formatCell(
                            c1.addColumn(-count),
                            "=3+0",
                            3 + 0
                        ),
                        this.formatCell(
                            n9.addColumn(-count),
                            "=4+" + LABEL,
                            4 + 99 + 0
                        ),
                        this.formatCell(
                            o10.addColumn(-count),
                            "=99+0",
                            99 + 0
                        )
                    )
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(SpreadsheetSelection.parseCell("$N$10"))
                    )
                ).setReferences(references("N10=Label123")
                ).setDeletedCells(
                    Sets.of(c1, n9, o10)
                ).setColumnWidths(
                    columnWidths("A,B,C,M,N,O")
                ).setRowHeights(
                    rowHeights("1,9,10")
                ).setColumnCount(
                    OptionalInt.of(14)
                ).setRowCount(
                    OptionalInt.of(10)
                )
        ); // old $b delete, $c,$d columns -1.

        this.loadLabelAndCheck(labelStore, LABEL, o10.addColumn(-count));

        this.countAndCheck(cellStore, 4);
    }

    @Test
    public void testDeleteColumnWithLabelToDeletedCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference b = SpreadsheetSelection.parseCell("$B$1");

        engine.saveCell(
            this.cell(
                a,
                "=1+0"
            ),
            context
        );
        labelStore.save(
            SpreadsheetLabelMapping.with(LABEL, b)
        );

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            b.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setDeletedLabels(
                Sets.of(LABEL)
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        ); // $b delete, $c columns -1.

        this.loadLabelAndCheck(
            labelStore,
            LABEL
        );

        this.countAndCheck(
            cellStore,
            1
        );
    }

    @Test
    public void testDeleteColumnWithCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // A10 deleted
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9"); // H13 moved
        final SpreadsheetCellReference o10 = SpreadsheetSelection.parseCell("$O$10"); // I14 moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + n9
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=3"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                n9,
                "=4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                o10,
                "=5+" + b1
            ),
            context
        ); // =5+2

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            k1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            "=1+" + n9.addColumn(-count),
                            1 + 4
                        ),
                        this.formatCell(
                            n9.addColumn(-count),
                            "=4",
                            4
                        ),
                        this.formatCell(
                            o10.addColumn(-count),
                            "=5+" + b1,
                            5 + 2
                        )
                    )
                ).setReferences(references("M9=A1")
                ).setDeletedCells(
                    Sets.of(k1, n9, o10)
                ).setColumnWidths(
                    columnWidths("A,K,M,N,O")
                ).setRowHeights(
                    rowHeights("1,9,10")
                ).setColumnCount(
                    OptionalInt.of(14)
                ).setRowCount(
                    OptionalInt.of(10)
                )
        ); // $c delete

        this.countAndCheck(context.storeRepository().cells(), 4);
    }

    @Test
    public void testDeleteColumnWithCellReferences2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // A10 deleted
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9"); // H13 moved
        final SpreadsheetCellReference o10 = SpreadsheetSelection.parseCell("$O$10"); // I14 moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + n9
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=3"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                n9,
                "=4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                o10,
                "=5+" + b1
            ),
            context
        ); // =5+2

        final int count = 2;
        this.deleteColumnsAndCheck(
            engine,
            k1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            "=1+" + n9.addColumn(-count),
                            1 + 4
                        ),
                        this.formatCell(
                            n9.addColumn(-count),
                            "=4",
                            4
                        ),
                        this.formatCell(
                            o10.addColumn(-count),
                            "=5+" + b1,
                            5 + 2
                        )
                    )
                ).setReferences(references("L9=A1")
                ).setDeletedCells(
                    Sets.of(k1, n9, o10)
                ).setColumnWidths(
                    columnWidths("A,K,L,M,N,O")
                ).setRowHeights(
                    rowHeights("1,9,10")
                ).setColumnCount(
                    OptionalInt.of(13)
                ).setRowCount(
                    OptionalInt.of(10)
                )
        ); // $c deleted, old-d & old-e refreshed

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );
    }

    @Test
    public void testDeleteColumnWithCellReferencesToDeletedCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");

        engine.saveCell(this.cell(a1, "=1+" + b1), context);
        engine.saveCell(this.cell(b1, "=2"), context);

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            "=1+#REF!",
                            SpreadsheetError.selectionDeleted()
                        )
                    )
                ).setDeletedCells(
                    Sets.of(b1)
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // $b delete

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            1
        );
    }

    @Test
    public void testDeleteColumnWithSeveral() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // DELETED
        final SpreadsheetCellReference l1 = SpreadsheetSelection.parseCell("$L$1"); // DELETED
        final SpreadsheetCellReference m3 = SpreadsheetSelection.parseCell("$M$3");
        final SpreadsheetCellReference u4 = SpreadsheetSelection.parseCell("$U$4");
        final SpreadsheetCellReference v5 = SpreadsheetSelection.parseCell("$V$5");

        engine.saveCell(
            this.cell(
                a1,
                "=1"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                l1,
                "=3"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                m3,
                "=4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                u4,
                "=5"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                v5,
                "=6"
            ),
            context
        );

        final int count = 5;
        this.deleteColumnsAndCheck(
            engine,
            SpreadsheetReferenceKind.ABSOLUTE.column(8),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            m3.addColumn(-count),
                            "=4",
                            4
                        ),
                        this.formatCell(
                            u4.addColumn(-count),
                            "=5",
                            5
                        ),
                        this.formatCell(
                            v5.addColumn(-count),
                            "=6",
                            6
                        )
                    )
                ).setDeletedCells(
                    Sets.of(k1, l1, m3, u4, v5)
                ).setColumnWidths(
                    columnWidths("H,K,L,M,P,Q,U,V")
                ).setRowHeights(
                    rowHeights("1,3,4,5")
                ).setColumnCount(
                    OptionalInt.of(17)
                ).setRowCount(
                    OptionalInt.of(5)
                )
        ); // $k1 & $c

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );
    }

    // loadRow..........................................................................................................

    @Test
    public void testLoadRowWithMissingRow() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.checkEquals(
            SpreadsheetDelta.EMPTY,
            engine.loadRow(
                SpreadsheetSelection.parseRow("999"),
                context
            )
        );
    }

    @Test
    public void testLoadRow() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetRowReference row999 = SpreadsheetSelection.parseRow("999");
        final SpreadsheetRow row = row999.row()
            .setHidden(true);

        context.storeRepository()
            .rows()
            .save(row);

        this.checkEquals(
            SpreadsheetDelta.EMPTY
                .setRows(
                    Sets.of(row)
                ),
            engine.loadRow(
                row999,
                context
            )
        );
    }

    // saveRow..........................................................................................................

    @Test
    public void testSaveRowWithoutCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.addCellWatcherThrowsUOE(context);

        final SpreadsheetRowReference row2 = SpreadsheetSelection.parseRow("2");

        engine.saveRow(
            row2.row(),
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .rows(),
            1
        );
    }

    @Test
    public void testSaveRowWithCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetRowReference row2 = SpreadsheetSelection.parseRow("2");

        final SpreadsheetCell cell = this.cell(
            row2.setColumn(
                SpreadsheetSelection.parseColumn("B")
            ),
            "=1+2"
        );

        context.storeRepository()
            .cells()
            .save(cell);

        engine.saveRow(
            row2.row(),
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .rows(),
            1
        );

        this.loadCellsAndCheck(
            engine,
            cell.reference(),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            EXPRESSION_NUMBER_KIND.create(3),
            "3 " + FORMATTED_PATTERN_SUFFIX
        );
    }

    // https://github.com/mP1/walkingkooka-spreadsheet/issues/2023
    @Test
    public void testSaveRowHiddenTheUnhiddenWithCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetRowReference row2 = SpreadsheetSelection.parseRow("2");

        final SpreadsheetCell cell = this.cell(
            row2.setColumn(
                SpreadsheetSelection.parseColumn("B")
            ),
            "=1+2"
        );

        context.storeRepository()
            .cells()
            .save(cell);

        final SpreadsheetRow row = row2.row();

        engine.saveRow(
            row.setHidden(true),
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .rows(),
            1
        );

        // cell B2 in hidden row B should not load.
        this.loadCellFailsCheck(
            engine,
            cell.reference(),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context
        );

        this.checkEquals(
            SpreadsheetDelta.EMPTY
                .setRows(
                    Sets.of(
                        row
                    )
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                ),
            engine.saveRow(
                row.setHidden(false),
                context
            )
        );

        this.loadCellsAndCheck(
            engine,
            cell.reference(),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            EXPRESSION_NUMBER_KIND.create(3),
            "3 " + FORMATTED_PATTERN_SUFFIX
        );
    }

    // deleteRow........................................................................................................

    @Test
    public void testDeleteRowsWithNone() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2");

        engine.saveCell(
            this.cell(
                a2,
                "=99+0"
            ),
            context
        );

        this.addCellWatcherThrowsUOE(context);

        this.deleteRowsAndCheck(
            engine,
            a2.row(),
            0,
            context);

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            1
        );
    }

    @Test
    public void testDeleteRowsWithOne() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("A2");
        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("A3");

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a3,
                "=5+6"
            ),
            context
        );

        this.deleteRowsAndCheck(
            engine,
            a2.row(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a3.addRow(-1),
                            "=5+6",
                            5 + 6
                        )
                    )
                ).setDeletedCells(
                    Sets.of(a3)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a3.addRow(-1),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+6",
            5 + 6
        );
    }

    @Test
    public void testDeleteRowsWithOne2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1; //
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("A2"); // replaced by c
        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("A3"); // DELETED
        final SpreadsheetCellReference b10 = SpreadsheetSelection.parseCell("B10"); // moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a3,
                "=5+6"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b10,
                "=7+8"
            ),
            context
        );

        final int count = 1;
        this.deleteRowsAndCheck(
            engine,
            a2.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a3.addRow(-count),
                            "=5+6",
                            5 + 6
                        ),
                        this.formatCell(
                            b10.addRow(-count),
                            "=7+8",
                            7 + 8
                        )
                    )
                ).setDeletedCells(
                    Sets.of(a3, b10)
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("2,3,9,10")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(9)
                )
        ); // $b delete

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );
    }

    @Test
    public void testDeleteRowsWithMany() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute(); //
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2");
        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("$A$3");
        // DELETED
        final SpreadsheetCellReference b10 = SpreadsheetSelection.parseCell("$B$10");
        // moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a3,
                "=5+6"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b10,
                "=7+8"
            ),
            context
        );

        final int count = 2;
        this.deleteRowsAndCheck(
            engine,
            a2.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b10.addRow(-count),
                            "=7+8",
                            7 + 8
                        )
                    )
                ).setDeletedCells(
                    Sets.of(a2, a3, b10)
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("2,3,8,10")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(8)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b10.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=7+8",
            7 + 8
        );
    }

    // delete row with labels to cell references........................................................................

    @Test
    public void testDeleteRowsWithLabelsToCellUnmodified() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2");
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");

        labelStore.save(
            SpreadsheetLabelMapping.with(LABEL, a1)
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=20+0+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a6,
                "=99+0"
            ),
            context
        );

        final int count = 2;
        this.deleteRowsAndCheck(
            engine,
            a2.row().add(count),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$4",
                            "=99+0",
                            99 + 0
                        )
                    )
                ).setDeletedCells(
                    Sets.of(a6)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("4,6")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(4)
                )
        ); // $c moved, $b unmodified label refs $a also unmodified.

        this.countAndCheck(
            cellStore,
            3
        );

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=20+0+" + LABEL,
            20 + 0 + 1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a6.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99+0",
            99
        );
    }

    @Test
    public void testDeleteRowsWithLabelsToCellFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");

        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                a6
            )
        );

        cellStore.save(
            this.cell(
                a1,
                "=1+0+" + LABEL
            )
        );
        cellStore.save(
            this.cell(
                a6,
                "=2+0"
            )
        );

        final int count = 2;
        this.deleteRowsAndCheck(
            engine,
            a1.row().add(1),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(Sets.of(
                        this.formatCell(
                            a1,
                            "=1+0+" + LABEL,
                            1 + 0 + 2 + 0
                        ),
                        this.formatCell(
                            a6.addRow(-count),
                            "=2+0",
                            2 + 0
                        )
                    )
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(SpreadsheetSelection.parseCell("$A$4"))
                    )
                ).setReferences(references("A4=Label123")
                ).setDeletedCells(
                    Sets.of(a6)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1,4,6")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(4)
                )
        ); // $b moved

        this.countAndCheck(cellStore, 2);

        this.loadLabelAndCheck(labelStore, LABEL, a6.addRow(-count));

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            "=1+0+" + LABEL,
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a6.addRow(-count),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            context,
            "=2+0",
            2
        );
    }

    @Test
    public void testDeleteRowsWithLabelToCellReferenceDeleted() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + a6
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a6,
                "=2+0"
            ),
            context
        );

        this.deleteRowsAndCheck(
            engine,
            a6.row(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            "=1+#REF!",
                            SpreadsheetError.selectionDeleted()
                        )
                    )
                ).setDeletedCells(
                    Sets.of(a6)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1,6")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.countAndCheck(context.storeRepository().cells(), 1);

        this.loadCellAndFormulaTextAndErrorOrValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+#REF!",
            SpreadsheetError.selectionDeleted()
        ); // reference should have been fixed.
    }

    @Test
    public void testDeleteRowsWithCellReferencesFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2"); // B1
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11"); // A10 deleted
        final SpreadsheetCellReference i14 = SpreadsheetSelection.parseCell("$I$14"); // H13 moved
        final SpreadsheetCellReference j15 = SpreadsheetSelection.parseCell("$J$15"); // I14 moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + i14
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a11,
                "=3"
            ),
            context
        ); // DELETED
        engine.saveCell(
            this.cell(
                i14,
                "=4"
            ),
            context
        ); // REFRESHED
        engine.saveCell(
            this.cell(
                j15,
                "=5+" + a2
            ),
            context
        ); // REFRESHED =5+2

        final int count = 1;
        this.deleteRowsAndCheck(
            engine,
            a11.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+$I$13",
                            1 + 4
                        ),
                        this.formatCell(
                            "$I$13",
                            "=4",
                            4
                        ),
                        this.formatCell(
                            "$J$14",
                            "=5+$A$2",
                            5 + 2
                        )
                    )
                ).setReferences(references("I13=A1")
                ).setDeletedCells(
                    Sets.of(a11, i14, j15)
                ).setColumnWidths(
                    columnWidths("A,I,J")
                ).setRowHeights(
                    rowHeights("1,11,13,14,15")
                ).setColumnCount(
                    OptionalInt.of(10)
                ).setRowCount(
                    OptionalInt.of(14)
                )
        ); // $a11 delete

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+" + i14.addRow(-count),
            1 + 4
        ); // reference should have been fixed.

        this.loadCellAndCheck(
            engine,
            a2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            2
        );

        this.loadCellAndCheck(
            engine,
            i14.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            j15.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+" + a2,
            5 + 2
        );
    }

    @Test
    public void testDeleteRowsWithCellReferencesFixed2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");// DELETED
        final SpreadsheetCellReference i14 = SpreadsheetSelection.parseCell("$I$14"); // MOVED
        final SpreadsheetCellReference j15 = SpreadsheetSelection.parseCell("$J$15"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + i14
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a11,
                "=3"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                i14,
                "=4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                j15,
                "=5+" + a2
            ),
            context
        ); // =5+2

        final int count = 2;
        this.deleteRowsAndCheck(
            engine,
            a11.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+$I$12",
                            1 + 4
                        ),
                        this.formatCell(
                            "$I$12",
                            "=4",
                            4
                        ),
                        this.formatCell(
                            "$J$13",
                            "=5+$A$2",
                            5 + 2
                        )
                    )
                ).setReferences(references("I12=A1")
                ).setDeletedCells(
                    Sets.of(a11, i14, j15)
                ).setColumnWidths(
                    columnWidths("A,I,J")
                ).setRowHeights(
                    rowHeights("1,11,12,13,14,15")
                ).setColumnCount(
                    OptionalInt.of(10)
                ).setRowCount(
                    OptionalInt.of(13)
                )
        ); // $c delete

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+" + i14.addRow(-count),
            1 + 4
        ); // reference should have been fixed.

        this.loadCellAndCheck(
            engine,
            a2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            2
        );

        this.loadCellAndCheck(
            engine,
            i14.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            j15.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+" + a2,
            5 + 2
        );
    }

    // delete range....................................................................................

    @Test
    public void testDeleteRowsWithLabelsToRangeUnmodified() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");
        final SpreadsheetCellReference a16 = SpreadsheetSelection.parseCell("$A$16");

        final SpreadsheetCellRangeReference ab = a1.cellRange(a6);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                ab
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a11,
                "=20+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a16,
                "=99+0"
            ),
            context
        ); // DELETED

        final int count = 2;
        this.deleteRowsAndCheck(
            engine,
            a16.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(a16)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("16")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );

        this.countAndCheck(
            cellStore,
            2
        ); // a&c
        this.countAndCheck(
            labelStore,
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a11,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=20+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            21
        );

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            ab
        );
    }

    @Test
    public void testDeleteRowsWithLabelsToRangeDeleted() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );

        final SpreadsheetCellRangeReference bc = a6.cellRange(a11);
        labelStore.save(
            SpreadsheetLabelMapping.with(LABEL, bc)
        );

        final int count = a11.row()
            .value()
            - a6.row()
            .value() +
            1;
        this.deleteRowsAndCheck(
            engine,
            a6.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setDeletedLabels(
                    Sets.of(LABEL)
                ).setColumnCount(OptionalInt.of(1))
                .setRowCount(OptionalInt.of(1))
        ); // b..c deleted

        this.countAndCheck(
            cellStore,
            1
        ); // a
        this.countAndCheck(
            labelStore,
            0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );
    }

    @Test
    public void testDeleteRowsWithLabelsToRangeDeleted2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");
        final SpreadsheetCellReference a21 = SpreadsheetSelection.parseCell("$A$21");

        final SpreadsheetCellRangeReference bc = a6.cellRange(a11);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                bc
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a21,
                "=20+0"
            ),
            context
        );

        final int count = a11.row().value() - a6.row().value() + 1;
        this.deleteRowsAndCheck(
            engine,
            a6.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a21.addRow(-count),
                            "=20+0",
                            20 + 0
                        )
                    )
                ).setDeletedCells(
                    Sets.of(a21)
                ).setDeletedLabels(
                    Sets.of(LABEL)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("15,21")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(15)
                )
        ); // b..c deleted, d moved

        this.countAndCheck(
            cellStore,
            2
        ); // a&d
        this.countAndCheck(
            labelStore,
            0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a21.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=20+0",
            20
        );
    }

    @Test
    public void testDeleteRowsWithLabelsToRangeDeleted3() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");

        final SpreadsheetCellRangeReference a6a11 = a6.cellRange(a11);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                a6a11
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+0+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a6,
                "=20+0"
            ),
            context
        );

        final int count = a11.row().value() - a6.row().value() + 1;
        this.deleteRowsAndCheck(
            engine,
            a6.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            "=1+0+" + LABEL,
                            SpreadsheetError.selectionNotFound(LABEL)
                        )
                    )
                ).setDeletedLabels(
                    Sets.of(LABEL)
                ).setDeletedCells(
                    Sets.of(a6)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1,6")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // b..c deleted

        this.countAndCheck(cellStore, 1); // a
        this.countAndCheck(labelStore, 0);

        this.loadCellAndFormulaTextAndErrorOrValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0+" + LABEL,
            SpreadsheetError.selectionNotFound(LABEL)
        );
    }

    @Test
    public void testDeleteRowsWithLabelsToRangeFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");
        final SpreadsheetCellReference a16 = SpreadsheetSelection.parseCell("$A$16");
        final SpreadsheetCellReference a21 = SpreadsheetSelection.parseCell("$A$21");

        final SpreadsheetCellRangeReference a16a21 = a16.cellRange(a21);

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(a16a21);

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a16,
                "=20"
            ),
            context
        );

        final int count = a11.row()
            .value() -
            a6.row()
                .value() +
            1;
        this.deleteRowsAndCheck(
            engine,
            a6.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a16.addRow(-count),
                            "=20",
                            20
                        )
                    )
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$A$10:$A$15")
                        )
                    )
                ).setReferences(references("A10=Label123")
                ).setDeletedCells(
                    Sets.of(a16)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("10,16")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(10)
                )
        ); // b..c deleted, d moved

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();

        this.countAndCheck(
            cellStore,
            2
        ); // a&d

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            1 + 20
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a16.addRow(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=20",
            20
        );

        final SpreadsheetLabelStore labelStore = repository.labels();

        this.countAndCheck(
            labelStore,
            1
        );
        final SpreadsheetCellReference begin = a16.addRow(-count);
        final SpreadsheetCellReference end = a21.addRow(-count);
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            begin.cellRange(end)
        );
    }

    @SuppressWarnings("unused")
    @Test
    public void testDeleteRowsWithLabelsToRangeFixed2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");
        final SpreadsheetCellReference a16 = SpreadsheetSelection.parseCell("$A$16");
        final SpreadsheetCellReference a21 = SpreadsheetSelection.parseCell("$A$21");

        final SpreadsheetCellRangeReference a11a21 = a11.cellRange(a21);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                a11a21
            )
        );

        final int count = a21.row().value() - a16.row().value() + 1;
        this.deleteRowsAndCheck(
            engine,
            a16.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$A$11:$A$16")
                        )
                    )
                ).setColumnCount(OptionalInt.of(0))
                .setRowCount(OptionalInt.of(0))
        ); // b..c deleted, d moved

        this.countAndCheck(
            labelStore,
            1
        );
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a11.cellRange(a16)
        );
    }

    @Test
    public void testDeleteRowsWithLabelsToRangeFixed3() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");
        final SpreadsheetCellReference a16 = SpreadsheetSelection.parseCell("$A$16");

        final SpreadsheetCellRangeReference a6a16 = a6.cellRange(a16);
        labelStore.save(
            SpreadsheetLabelMapping.with(LABEL, a6a16)
        );

        final int count = 1;
        this.deleteRowsAndCheck(
            engine,
            a11.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$A$6:$A$15")
                        )
                    )
                ).setColumnCount(OptionalInt.of(0))
                .setRowCount(OptionalInt.of(0))
        ); // b..c deleted, d moved

        this.countAndCheck(
            labelStore,
            1
        );

        final SpreadsheetCellReference end = a16.addRow(-count);
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a6.cellRange(end)
        );
    }

    @SuppressWarnings("unused")
    @Test
    public void testDeleteRowsWithLabelsToRangeFixed4() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");  // delete
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11"); // range delete
        final SpreadsheetCellReference a16 = SpreadsheetSelection.parseCell("$A$16"); // range delete
        final SpreadsheetCellReference a21 = SpreadsheetSelection.parseCell("$A$21"); // range
        final SpreadsheetCellReference a26 = SpreadsheetSelection.parseCell("$A$26"); // range

        final SpreadsheetCellRangeReference a11ToA26 = a11.cellRange(a26);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                a11ToA26
            )
        );

        final int count = a16.row().value() - a6.row().value();
        this.deleteRowsAndCheck(
            engine,
            a6.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$A$6:$A$11")
                        )
                    )
                ).setColumnCount(OptionalInt.of(0))
                .setRowCount(OptionalInt.of(0))
        );

        this.countAndCheck(
            labelStore,
            1
        );

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a6.cellRange(a11)
        );
    }

    // deleteColumn.....................................................................................................

    @Test
    public void testDeleteColumnsWithNone() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");

        engine.saveCell(
            this.cell(
                b1,
                "=99+0"
            ),
            context
        );

        this.addCellWatcherThrowsUOE(context);

        engine.deleteColumns(
            b1.column(),
            0,
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99+0",
            99
        );
    }

    @Test
    public void testDeleteColumnsWithOne() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A1");
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");
        final SpreadsheetCellReference c1 = SpreadsheetSelection.parseCell("$C$1");

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c1,
                "=5+6"
            ),
            context
        );

        this.deleteColumnsAndCheck(
            engine,
            b1.column(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$B$1",
                            "=5+6",
                            5 + 6
                        )
                    )
                ).setDeletedCells(
                    Sets.of(c1)
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.countAndCheck(context.storeRepository().cells(), 2);

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+6",
            5 + 6
        );
    }

    @Test
    public void testDeleteColumnsWithOne2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); //
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); // replaced by c1
        final SpreadsheetCellReference c1 = SpreadsheetSelection.parseCell("$C$1"); // DELETED
        final SpreadsheetCellReference j2 = SpreadsheetSelection.parseCell("$J$2"); // moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=3+4"
            ),
            context
        ); // DELETE
        engine.saveCell(
            this.cell(
                c1,
                "=5+6"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                j2,
                "=7+8"
            ),
            context
        );

        final int count = 1;

        this.deleteColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$B$1",
                            "=5+6",
                            5 + 6
                        ),
                        this.formatCell(
                            "$I$2",
                            "=7+8",
                            7 + 8
                        )
                    )
                ).setDeletedCells(
                    Sets.of(c1, j2)
                ).setColumnWidths(
                    columnWidths("B,C,I,J")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(9)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        ); // $b delete

        this.countAndCheck(
            context.storeRepository().cells(),
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+6",
            5 + 6
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            j2.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=7+8",
            7 + 8
        );
    }

    @Test
    public void testDeleteColumnsWithMany() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); //
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); // DELETED
        final SpreadsheetCellReference c1 = SpreadsheetSelection.parseCell("$C$1"); // DELETED
        final SpreadsheetCellReference j2 = SpreadsheetSelection.parseCell("$J$2"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c1,
                "=5+6"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                j2,
                "=7+8"
            ),
            context
        );

        final int count = 2;
        this.deleteColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$H$2",
                            "=7+8",
                            7 + 8
                        )
                    )
                ).setDeletedCells(
                    Sets.of(b1, c1, j2)
                ).setColumnWidths(
                    columnWidths("B,C,H,J")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(8)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        ); // $b, $c deleted

        this.countAndCheck(context.storeRepository().cells(), 2);

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            j2.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=7+8",
            7 + 8
        );
    }

    // delete column with labels to cell references.....................................................................

    @Test
    public void testDeleteAndInsertColumnsAndRowsWithLabelToLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();
        final SpreadsheetLabelStore labelStore = context.storeRepository().labels();
        final SpreadsheetLabelMapping alias = SpreadsheetLabelMapping.with(
            SpreadsheetLabelName.labelName("Label456"),
            LABEL
        );
        labelStore.save(SpreadsheetLabelMapping.with(LABEL, SpreadsheetSelection.parseCell("$C$1")));
        labelStore.save(alias);

        engine.deleteColumns(SpreadsheetSelection.parseColumn("A"), 1, context);
        this.loadLabelAndCheck(labelStore, alias.label(), LABEL);
        this.loadLabelAndCheck(labelStore, LABEL, SpreadsheetSelection.parseCell("$B$1"));

        engine.insertColumns(SpreadsheetSelection.parseColumn("A"), 1, context);
        this.loadLabelAndCheck(labelStore, alias.label(), LABEL);
        this.loadLabelAndCheck(labelStore, LABEL, SpreadsheetSelection.parseCell("$C$1"));

        engine.insertRows(SpreadsheetSelection.parseRow("1"), 1, context);
        this.loadLabelAndCheck(labelStore, alias.label(), LABEL);
        this.loadLabelAndCheck(labelStore, LABEL, SpreadsheetSelection.parseCell("$C$2"));

        engine.deleteRows(SpreadsheetSelection.parseRow("1"), 1, context);
        this.loadLabelAndCheck(labelStore, alias.label(), LABEL);
        this.loadLabelAndCheck(labelStore, LABEL, SpreadsheetSelection.parseCell("$C$1"));
    }

    @Test
    public void testDeleteColumnsWithLabelsToCellUnmodified() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");

        labelStore.save(SpreadsheetLabelMapping.with(LABEL, a1));

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=20+0+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                f1,
                "=99+0"
            ),
            context
        );

        final int count = 2;
        this.deleteColumnsAndCheck(
            engine,
            b1.column().add(2),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$D$1",
                            "=99+0",
                            99 + 0
                        )
                    )
                ).setDeletedCells(
                    Sets.of(f1)
                ).setColumnWidths(
                    columnWidths("D,F")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.countAndCheck(
            cellStore,
            3
        );

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=20+0+" + LABEL,
            21
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            f1.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99+0",
            99
        );
    }

    @Test
    public void testDeleteColumnsWithLabelsToCellFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference e1 = SpreadsheetSelection.parseCell("$E$1");

        engine.saveLabel(
            SpreadsheetLabelMapping.with(
                LABEL,
                e1
            ),
            context
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                e1,
                "=2"
            ),
            context
        );

        final int count = 2;
        this.deleteColumnsAndCheck(
            engine,
            SpreadsheetSelection.parseColumn("B"),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell( // A1 cell value did not "change" even though LABEL123 was updated
                            "$C$1",
                            "=2",
                            2
                        )
                    )
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCell("$C$1")
                        )
                    )
                ).setReferences(
                    references("C1=Label123")
                ).setDeletedCells(
                    Sets.of(e1)
                ).setColumnWidths(
                    columnWidths("C,E")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // $b moved

        final SpreadsheetStoreRepository repository = context.storeRepository();

        this.countAndCheck(
            repository.cells(),
            2
        );

        this.loadLabelAndCheck(
            repository.labels(),
            LABEL,
            e1.addColumn(-count)
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+" + LABEL,
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            e1.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2",
            2
        );
    }

    @Test
    public void testDeleteColumnsWithLabelToCellReferenceDeleted() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference e1 = SpreadsheetSelection.parseCell("$E$1");

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + e1
            ),
            context
        );
        engine.saveCell(
            this.cell(
                e1,
                "=2+0"
            ),
            context
        );

        this.deleteColumnsAndCheck(
            engine,
            e1.column(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            "=1+#REF!",
                            SpreadsheetError.selectionDeleted()
                        )
                    )
                ).setDeletedCells(
                    Sets.of(e1)
                ).setColumnWidths(
                    columnWidths("A,E")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // $v delete

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            1
        );

        this.loadCellAndFormulaTextAndErrorOrValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+#REF!",
            SpreadsheetError.selectionDeleted()
        ); // reference should have been fixed.
    }

    @Test
    public void testDeleteColumnsWithCellReferencesFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // DELETED
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9"); // MOVED
        final SpreadsheetCellReference o10 = SpreadsheetSelection.parseCell("$O$10"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + n9
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=3"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                n9,
                "=4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                o10,
                "=5+" + b1
            ),
            context
        ); // =5+2

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            k1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+$M$9",
                            1 + 4
                        ),
                        this.formatCell(
                            "$M$9",
                            "=4",
                            4
                        ),
                        this.formatCell(
                            "$N$10",
                            "=5+" + b1,
                            5 + 2
                        )
                    )
                ).setReferences(references("M9=A1")
                ).setDeletedCells(
                    Sets.of(k1, n9, o10)
                ).setColumnWidths(
                    columnWidths("A,K,M,N,O")
                ).setRowHeights(
                    rowHeights("1,9,10")
                ).setColumnCount(
                    OptionalInt.of(14)
                ).setRowCount(
                    OptionalInt.of(10)
                )
        ); // $c delete

        this.countAndCheck(context.storeRepository().cells(), 4);

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+" + n9.addColumn(-count),

            1 + 4
        ); // reference should have been fixed.

        this.loadCellAndCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            2
        );

        this.loadCellAndCheck(
            engine,
            n9.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            o10.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+" + b1,
            5 + 2
        );
    }

    @Test
    public void testDeleteColumnsWithCellReferencesFixed2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1");
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9");
        final SpreadsheetCellReference o10 = SpreadsheetSelection.parseCell("$O$10");

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + n9
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=3"
            ),
            context
        ); // DELETED
        engine.saveCell(
            this.cell(
                n9,
                "=4"
            ),
            context
        ); // MOVED
        engine.saveCell(
            this.cell(
                o10,
                "=5+" + b1
            ),
            context
        ); // MOVED

        final int count = 2;
        this.deleteColumnsAndCheck(
            engine,
            k1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+$L$9",
                            1 + 4
                        ),
                        this.formatCell(
                            "$L$9",
                            "=4",
                            4
                        ),
                        this.formatCell(
                            "$M$10",
                            "=5+$B$1",
                            5 + 2
                        )
                    )
                ).setReferences(references("L9=A1")
                ).setDeletedCells(
                    Sets.of(k1, n9, o10)
                ).setColumnWidths(
                    columnWidths("A,K,L,M,N,O")
                ).setRowHeights(
                    rowHeights("1,9,10")
                ).setColumnCount(
                    OptionalInt.of(13)
                ).setRowCount(
                    OptionalInt.of(10)
                )
        ); // $c delete

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+" + n9.addColumn(-count),
            1 + 4
        ); // reference should have been fixed.

        this.loadCellAndCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            2
        );

        this.loadCellAndCheck(
            engine,
            n9.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            o10.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+" + b1,
            5 + 2
        );
    }

    // delete range.....................................................................................................

    @Test
    public void testDeleteColumnsWithLabelsToRangeUnmodified() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");
        final SpreadsheetCellReference p1 = SpreadsheetSelection.parseCell("$P$1");

        final SpreadsheetCellRangeReference ab = a1.cellRange(f1);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                ab
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=20+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                p1,
                "=99+0"
            ),
            context
        ); // deleted!!!

        final int count = 2;
        this.deleteColumnsAndCheck(
            engine,
            p1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(p1)
                ).setColumnWidths(
                    columnWidths("P")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // $d moved

        this.countAndCheck(
            cellStore,
            2
        ); // a&c
        this.countAndCheck(
            labelStore,
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            k1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=20+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            21
        );

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            ab
        );
    }

    @Test
    public void testDeleteColumnsWithLabelsToRangeDeleted() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");

        final SpreadsheetCellRangeReference f1k1 = f1.cellRange(k1);
        labelStore.save(
            SpreadsheetLabelMapping.with(LABEL, f1k1)
        );

        engine.saveCell(this.cell(a1, "=1+0"), context);

        final int count = k1.column().value() - f1.column().value() + 1;
        this.deleteColumnsAndCheck(
            engine,
            f1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setDeletedLabels(
                    Sets.of(LABEL)
                ).setColumnCount(OptionalInt.of(1))
                .setRowCount(OptionalInt.of(1))
        ); // b..c deleted, d moved

        this.countAndCheck(cellStore, 1); // a
        this.countAndCheck(labelStore, 0);

        this.loadCellAndFormulaAndNumberValueCheck(engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );
    }

    @Test
    public void testDeleteColumnsWithLabelsToRangeDeleted2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");
        final SpreadsheetCellReference u1 = SpreadsheetSelection.parseCell("$U$1");

        final SpreadsheetCellRangeReference bc = f1.cellRange(k1);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                bc
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                u1,
                "=20+0"
            ),
            context
        );

        final int count = k1.column().value() - f1.column().value() + 1;
        this.deleteColumnsAndCheck(
            engine,
            f1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            u1.addColumn(-count),
                            "=20+0",
                            20 + 0
                        )
                    )
                ).setDeletedCells(
                    Sets.of(u1)
                ).setDeletedLabels(
                    Sets.of(LABEL)
                ).setColumnWidths(
                    columnWidths("O,U")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(15)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // b..c deleted, d moved

        this.countAndCheck(
            cellStore,
            2
        ); // a&d
        this.countAndCheck(
            labelStore,
            0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1
        );
    }

    @Test
    public void testDeleteColumnsWithLabelsToRangeDeleted3() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");

        final SpreadsheetCellRangeReference f1k1 = f1.cellRange(k1);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                f1k1
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+0+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                f1,
                "=20+0"
            ),
            context
        );

        final int count = k1.column().value() - f1.column().value() + 1;
        this.deleteColumnsAndCheck(
            engine,
            f1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+0+" + LABEL,
                            SpreadsheetError.selectionNotFound(LABEL)
                        )
                    )
                ).setDeletedCells(
                    Sets.of(f1)
                ).setDeletedLabels(
                    Sets.of(LABEL)
                ).setColumnWidths(
                    columnWidths("A,F")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // b..c deleted

        this.countAndCheck(
            cellStore,
            1
        ); // a
        this.countAndCheck(
            labelStore,
            0
        );

        this.loadCellAndFormulaTextAndErrorOrValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0+" + LABEL,
            SpreadsheetError.selectionNotFound(LABEL)
        );
    }

    @Test
    public void testDeleteColumnsWithLabelsToRangeFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");
        final SpreadsheetCellReference p1 = SpreadsheetSelection.parseCell("$P$1");
        final SpreadsheetCellReference u1 = SpreadsheetSelection.parseCell("$U$1");

        final SpreadsheetCellRangeReference p1u1 = p1.cellRange(u1);

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(p1u1);

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                p1,
                "=20"
            ),
            context
        );

        final int count = k1.column().value() - f1.column().value() + 1;

        this.deleteColumnsAndCheck(
            engine,
            f1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            p1.addColumn(-count),
                            "=20",
                            20
                        )
                    )
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$J$1:$O$1")
                        )
                    )
                ).setReferences(references("J1=Label123")
                ).setDeletedCells(
                    Sets.of(p1)
                ).setColumnWidths(
                    columnWidths("J,P")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(10)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // b..c deleted, d moved

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();

        this.countAndCheck(
            cellStore,
            2
        ); // a&d

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            1 + 20
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            p1.addColumn(-count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=20",
            20
        );

        final SpreadsheetLabelStore labelStore = repository.labels();

        this.countAndCheck(
            labelStore,
            1
        );

        final SpreadsheetCellReference begin = p1.addColumn(-count);
        final SpreadsheetCellReference end = u1.addColumn(-count);
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            begin.cellRange(end)
        );
    }

    @SuppressWarnings("unused")
    @Test
    public void testDeleteColumnsWithLabelsToRangeFixed2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");
        final SpreadsheetCellReference p1 = SpreadsheetSelection.parseCell("$P$1");
        final SpreadsheetCellReference u1 = SpreadsheetSelection.parseCell("$U$1");

        final SpreadsheetCellRangeReference k1u1 = k1.cellRange(u1);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                k1u1
            )
        );

        final int count = u1.column().value() - p1.column().value() + 1;

        this.deleteColumnsAndCheck(
            engine,
            p1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$K$1:$P$1")
                        )
                    )
                ).setColumnCount(OptionalInt.of(0))
                .setRowCount(OptionalInt.of(0))
        );

        this.countAndCheck(
            labelStore,
            1
        );
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            k1.cellRange(p1)
        );
    }

    @Test
    public void testDeleteColumnsWithLabelsToRangeFixed3() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");
        final SpreadsheetCellReference p1 = SpreadsheetSelection.parseCell("$P$1");

        final SpreadsheetCellRangeReference bd = f1.cellRange(p1);
        labelStore.save(
            SpreadsheetLabelMapping.with(LABEL, bd)
        );

        final int count = 1;
        this.deleteColumnsAndCheck(
            engine,
            k1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$F$1:$O$1")
                        )
                    )
                ).setColumnCount(OptionalInt.of(0))
                .setRowCount(OptionalInt.of(0))
        ); // b..c deleted, d moved

        this.countAndCheck(
            labelStore,
            1
        );

        final SpreadsheetCellReference end = p1.addColumn(-count);
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            f1.cellRange(end)
        );
    }

    @SuppressWarnings("unused")
    @Test
    public void testDeleteColumnsWithLabelsToRangeFixed4() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");// delete
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // range delete
        final SpreadsheetCellReference p1 = SpreadsheetSelection.parseCell("$P$1");// range delete
        final SpreadsheetCellReference u1 = SpreadsheetSelection.parseCell("$U$1");
        final SpreadsheetCellReference z1 = SpreadsheetSelection.parseCell("$Z$1"); // range

        final SpreadsheetCellRangeReference k1z1 = k1.cellRange(z1);
        labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                k1z1
            )
        );

        final int count = p1.column().value() - f1.column().value();
        this.deleteColumnsAndCheck(
            engine,
            f1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$F$1:$K$1")
                        )
                    )
                ).setColumnCount(OptionalInt.of(0))
                .setRowCount(OptionalInt.of(0))
        );

        this.countAndCheck(
            labelStore,
            1
        );

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            f1.cellRange(k1)
        );
    }

    // insertColumn....................................................................................................

    @Test
    public void testInsertColumnsWithZero() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference cv1 = SpreadsheetSelection.parseCell("$CV$1");

        engine.saveCell(
            this.cell(
                cv1,
                "=99+0"
            ),
            context
        );

        this.addCellWatcherThrowsUOE(context);

        this.insertColumnsAndCheck(
            engine,
            cv1.column(),
            0,
            context
        );

        this.countAndCheck(context.storeRepository().cells(), 1);

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            cv1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99+0",
            99
        );
    }

    @Test
    public void testInsertColumn() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); // MOVED
        final SpreadsheetCellReference c1 = SpreadsheetSelection.parseCell("$C$1"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c1,
                "=5+6"
            ),
            context
        );

        final int count = 1;
        this.insertColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$C$1",
                            "=3+4",
                            3 + 4
                        ),
                        this.formatCell(
                            "$D$1",
                            "=5+6",
                            5 + 6
                        )
                    )
                ).setDeletedCells(
                    Sets.of(b1)
                ).setColumnWidths(
                    columnWidths("B,C,D")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );
    }

    @Test
    public void testInsertColumn2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); // MOVED
        final SpreadsheetCellReference c1 = SpreadsheetSelection.parseCell("$C$1"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c1,
                "=5+6"
            ),
            context
        );

        final int count = 1;
        this.insertColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$C$1",
                            "=3+4",
                            3 + 4
                        ),
                        this.formatCell(
                            "$D$1",
                            "=5+6",
                            5 + 6
                        )
                    )
                ).setDeletedCells(
                    Sets.of(b1)
                ).setColumnWidths(
                    columnWidths("B,C,D")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // $b insert

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+4",
            3 + 4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            c1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+6",
            5 + 6
        );
    }

    @Test
    public void testInsertColumnsWithLabelToCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("$C$2"); //
        final SpreadsheetCellReference e4 = SpreadsheetSelection.parseCell("$E$4"); // moved

        final SpreadsheetLabelMapping mapping = labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                c2
            )
        );

        engine.saveCell(
            this.cell(
                c2,
                "=100"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                e4,
                "=2+" + LABEL
            ),
            context
        );

        final int count = 1;
        this.insertColumnsAndCheck(
            engine,
            e4.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$F$4",
                            "=2+" + LABEL,
                            2 + 100
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setDeletedCells(
                    Sets.of(e4)
                ).setColumnWidths(
                    columnWidths("E,F")
                ).setRowHeights(
                    rowHeights("4")
                ).setColumnCount(
                    OptionalInt.of(6)
                ).setRowCount(
                    OptionalInt.of(4)
                )
        ); // $b insert

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            c2
        );

        this.countAndCheck(
            cellStore,
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            c2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=100",
            100
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            e4.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+" + LABEL,
            2 + 100
        );
    }

    @Test
    public void testInsertColumnsWithLabelToCell2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); // moved
        final SpreadsheetCellReference c1 = SpreadsheetSelection.parseCell("$C$1"); // MOVED
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9"); // moved

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(n9);

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c1,
                "=3+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                n9,
                "=99"
            ),
            context
        );

        // A1 not included in SpreadsheetCellReferenceSet.parse because the A1.value did not change
        final int count = 1;
        this.insertColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$C$1",
                            "=2",
                            2
                        ),
                        this.formatCell(
                            "$D$1",
                            "=3+" + LABEL,
                            3 + 99
                        ),
                        this.formatCell(
                            "$O$9",
                            "=99",
                            99
                        )
                    )
                ).setReferences(
                    references("O9=" + LABEL)
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCell("$O$9")
                        )
                    )
                ).setDeletedCells(
                    Sets.of(
                        b1,
                        n9
                    )
                ).setColumnWidths(
                    columnWidths("B,C,D,N,O")
                ).setRowHeights(
                    rowHeights("1,9")
                ).setColumnCount(
                    OptionalInt.of(15)
                ).setRowCount(
                    OptionalInt.of(9)
                )
        ); // $b insert

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            n9.addColumn(count)
        );

        this.countAndCheck(
            cellStore,
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+" + LABEL,
            1 + 99
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2",
            2 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            c1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+" + LABEL,
            3 + 99
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            n9.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99",
            99
        );
    }

    @Test
    public void testInsertColumnsWithLabelToRangeUnchanged() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference f6 = SpreadsheetSelection.parseCell("$F$6"); // moved

        final SpreadsheetCellRangeReference a1b2 = a1.cellRange(a1.add(1, 1));
        final SpreadsheetLabelMapping mapping = labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                a1b2
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=99+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                f6,
                "=2+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );

        final int count = 1;
        this.insertColumnsAndCheck(
            engine,
            f6.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$G$6",
                            "=2+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
                            2 + 0 + 99 + 0
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setDeletedCells(
                    Sets.of(f6)
                ).setColumnWidths(
                    columnWidths("F,G")
                ).setRowHeights(
                    rowHeights("6")
                ).setColumnCount(
                    OptionalInt.of(7)
                ).setRowCount(
                    OptionalInt.of(6)
                )
        ); // $b insert

        this.countAndCheck(labelStore, 1);

        this.loadLabelAndCheck(labelStore, LABEL, a1b2);

        this.countAndCheck(cellStore, 2);

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99+0",
            99 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            f6.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            2 + 99
        );
    }

    @Test
    public void testInsertColumnsWithLabelToRangeUpdated() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference f1 = SpreadsheetSelection.parseCell("$F$1");
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1");
        final SpreadsheetCellReference p1 = SpreadsheetSelection.parseCell("$P$1");
        final SpreadsheetCellReference u1 = SpreadsheetSelection.parseCell("$U$1");

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(
            k1.cellRange(p1)
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=99"
            ),
            context
        );

        this.insertColumnsAndCheck(
            engine,
            f1.column(),
            k1.column().value() - f1.column().value(),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$P$1",
                            "=99",
                            99
                        )
                    )
                ).setReferences(references("P1=Label123")
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$P$1:$U$1")
                        )
                    )
                ).setDeletedCells(
                    Sets.of(k1)
                ).setColumnWidths(
                    columnWidths("K,P")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(16)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // $b insert

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        this.countAndCheck(
            labelStore,
            1
        );
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            p1.cellRange(u1)
        );

        this.countAndCheck(
            cellStore,
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            1 + 99
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            p1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99",
            99
        );
    }

    @Test
    public void testInsertColumnsWithCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); // B1
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // moved
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9"); // moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+0+" + n9
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=2+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=3+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                n9,
                "=4+0+" + b1
            ),
            context
        );

        final int count = 1;
        this.insertColumnsAndCheck(
            engine,
            k1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+0+$O$9",
                            1 + 0 + 4 + 0 + 2 + 0
                        ),
                        this.formatCell(
                            "$L$1",
                            "=3+0",
                            3 + 0
                        ),
                        this.formatCell(
                            "$O$9",
                            "=4+0+" + b1,
                            4 + 0 + 2 + 0
                        )
                    )
                ).setReferences(references("O9=A1")
                ).setDeletedCells(
                    Sets.of(k1, n9)
                ).setColumnWidths(
                    columnWidths("A,K,L,N,O")
                ).setRowHeights(
                    rowHeights("1,9")
                ).setColumnCount(
                    OptionalInt.of(15)
                ).setRowCount(
                    OptionalInt.of(9)
                )
        ); // $c insert

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0+" + n9.addColumn(count),
            1 + 0 + 4 + 2
        ); // reference should have been fixed.

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0",
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            k1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+0",
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            n9.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=4+0+" + b1,
            4 + 2
        );
    }

    @Test
    public void testInsertColumnsWithCellReferences2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("$B$1"); //
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // moved
        final SpreadsheetCellReference n9 = SpreadsheetSelection.parseCell("$N$9"); // moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+0+" + n9
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                "=2+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=3+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                n9,
                "=4+0+" + b1
            ),
            context
        ); // =5+2

        final int count = 2;
        this.insertColumnsAndCheck(
            engine,
            k1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+0+$P$9",
                            1 + 0 + 4 + 0 + 2 + 0
                        ),
                        this.formatCell(
                            "$M$1",
                            "=3+0",
                            3 + 0
                        ),
                        this.formatCell(
                            "$P$9",
                            "=4+0+" + b1,
                            4 + 0 + 2 + 0
                        )
                    )
                ).setReferences(references("P9=A1")
                ).setDeletedCells(
                    Sets.of(k1, n9)
                ).setColumnWidths(
                    columnWidths("A,K,M,N,P")
                ).setRowHeights(
                    rowHeights("1,9")
                ).setColumnCount(
                    OptionalInt.of(16)
                ).setRowCount(
                    OptionalInt.of(9)
                )
        ); // $c insert

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0+" + n9.addColumn(count),
            1 + 0 + 4 + 2
        ); // reference should have been fixed.

        final Number number = 2 + 0;
        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0",
            number
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            k1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+0",
            3 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            n9.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=4+0+" + b1,
            4 + 0 + 2
        );
    }

    @Test
    public void testInsertColumnsWithSeveral() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); //
        final SpreadsheetCellReference k1 = SpreadsheetSelection.parseCell("$K$1"); // MOVED
        final SpreadsheetCellReference l1 = SpreadsheetSelection.parseCell("$L$1"); // MOVED
        final SpreadsheetCellReference m3 = SpreadsheetSelection.parseCell("$M$3"); // MOVED
        final SpreadsheetCellReference u4 = SpreadsheetSelection.parseCell("$U$4"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                k1,
                "=2+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                l1,
                "=3+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                m3,
                "=4+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                u4,
                "=5+0"
            ),
            context
        );

        final int count = 5;
        this.insertColumnsAndCheck(
            engine,
            SpreadsheetReferenceKind.ABSOLUTE.column(7),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$P$1",
                            "=2+0",
                            2 + 0
                        ),
                        this.formatCell(
                            "$Q$1",
                            "=3+0",
                            3 + 0
                        ),
                        this.formatCell(
                            "$R$3",
                            "=4+0",
                            4 + 0
                        ),
                        this.formatCell(
                            "$Z$4",
                            "=5+0",
                            5 + 0
                        )
                    )
                ).setDeletedCells(
                    Sets.of(k1, l1, m3, u4)
                ).setColumnWidths(
                    columnWidths("K,L,M,P,Q,R,U,Z")
                ).setRowHeights(
                    rowHeights("1,3,4")
                ).setColumnCount(
                    OptionalInt.of(26)
                ).setRowCount(
                    OptionalInt.of(4)
                )
        ); // $b & $c

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            5
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            k1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0",
            2 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            l1.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+0",
            3 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            m3.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=4+0",
            4 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            u4.addColumn(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+0",
            5 + 0
        );
    }

    @Test
    public void testInsertColumnsWithColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("B1"); // MOVED

        final SpreadsheetColumn b = b1.column()
            .column();
        engine.saveColumn(b, context);

        final SpreadsheetColumn c = SpreadsheetSelection.parseColumn("c")
            .column();
        engine.saveColumn(c, context);

        engine.saveCell(
            this.cell(
                a1,
                ""
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                ""
            ),
            context
        );

        final int count = 1;
        this.insertColumnsAndCheck(
            engine,
            b1.column(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell("C1", "")
                    )
                ).setColumns(
                    Sets.of(c)
                ).setDeletedCells(
                    Sets.of(b1)
                ).setDeletedColumns(
                    Sets.of(b.reference())
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            2
        );
    }

    @Test
    public void testInsertColumnsWithRows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b1 = SpreadsheetSelection.parseCell("B1"); // MOVED

        final SpreadsheetRow row2 = b1.row()
            .row();
        engine.saveRow(row2, context);

        final SpreadsheetRow row3 = SpreadsheetSelection.parseRow("2")
            .row();
        engine.saveRow(
            row3,
            context
        );

        engine.saveCell(
            this.cell(
                a1,
                ""
            ),
            context
        );
        engine.saveCell(
            this.cell(
                b1,
                ""
            ),
            context
        );

        this.insertColumnsAndCheck(
            engine,
            b1.column(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "C1",
                            ""
                        )
                    )
                ).setRows(
                    Sets.of(row2)
                ).setDeletedCells(
                    Sets.of(b1)
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            2
        );
    }

    // insertRow....................................................................................................

    @Test
    public void testInsertRowsWithZero() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference reference = SpreadsheetSelection.parseCell("$A$100"); // A3

        engine.saveCell(this.cell(reference, "=99+0"), context);

        this.addCellWatcherThrowsUOE(context);

        this.insertRowsAndCheck(
            engine,
            reference.row(),
            0,
            context
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            1
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            reference,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99+0",
            99
        );
    }

    @Test
    public void testInsertRows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2"); // MOVED
        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("$A$3"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a3,
                "=5+6"
            ),
            context
        );

        final int count = 1;
        this.insertRowsAndCheck(
            engine,
            a2.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$3",
                            "=3+4",
                            3 + 4
                        ),
                        this.formatCell(
                            "$A$4",
                            "=5+6",
                            5 + 6
                        )
                    )
                )
                .setDeletedCells(
                    Sets.of(
                        a2
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("2,3,4")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(4)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a2.addRow(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+4",
            3 + 4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a3.addRow(count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+6",
            5 + 6
        );
    }

    @Test
    public void testInsertRows2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2"); // MOVED
        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("$A$3"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=3+4"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a3,
                "=5+6"
            ),
            context
        );

        final int count = 1;
        this.insertRowsAndCheck(
            engine,
            a2.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$3",
                            "=3+4",
                            3 + 4
                        ),
                        this.formatCell(
                            "$A$4",
                            "=5+6",
                            5 + 6
                        )
                    )
                ).setDeletedCells(
                    Sets.of(
                        a2
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("2,3,4")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(4)
                )
        ); // $b insert

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+2",
            1 + 2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a2.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+4",
            3 + 4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a3.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+6",
            5 + 6
        );
    }

    @Test
    public void testInsertRowsWithLabelToCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2Cell = SpreadsheetSelection.parseCell("$B$2"); //
        final SpreadsheetCellReference d4Cell = SpreadsheetSelection.parseCell("$D$4"); // moved

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");

        final SpreadsheetLabelMapping b2Mapping = SpreadsheetLabelMapping.with(
            b2Label,
            b2Cell
        );

        this.saveLabelAndCheck(
            engine,
            b2Mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(b2Mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        engine.saveCell(
            this.cell(
                b2Cell,
                "=100"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                d4Cell,
                "=2+" + b2Label
            ),
            context
        );

        final int count = 1;
        this.insertRowsAndCheck(
            engine,
            d4Cell.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$D$5",
                            "=2+" + b2Label,
                            2 + 100
                        )
                    )
                ).setLabels(
                    Sets.of(b2Mapping)
                ).setDeletedCells(
                    Sets.of(d4Cell)
                ).setColumnWidths(
                    columnWidths("D")
                ).setRowHeights(
                    rowHeights("4,5")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(5)
                )
        ); // $b insert

        final SpreadsheetStoreRepository repository = context.storeRepository();

        this.loadLabelAndCheck(
            repository.labels(),
            b2Label,
            b2Cell
        );

        this.countAndCheck(
            repository.cells(),
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            b2Cell,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=100",
            100
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            d4Cell.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+" + b2Label,
            2 + 100
        );
    }

    @Test
    public void testInsertRowsWithLabelToCell2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2"); // moved
        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("$A$3"); // MOVED
        final SpreadsheetCellReference i14 = SpreadsheetSelection.parseCell("$I$14"); // moved

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(i14);

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=2"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a3,
                "=3+" + LABEL
            ),
            context
        );
        engine.saveCell(
            this.cell(
                i14,
                "=99"
            ),
            context
        );

        final int count = 1;
        this.insertRowsAndCheck(
            engine,
            a2.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$3",
                            "=2",
                            2
                        ),
                        this.formatCell(
                            "$A$4",
                            "=3+" + LABEL,
                            3 + 99
                        ),
                        this.formatCell(
                            "$I$15",
                            "=99",
                            99
                        ) // $b insert
                    )
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCell("$I$15")
                        )
                    )
                ).setReferences(
                    references("I15=Label123")
                ).setDeletedCells(
                    Sets.of(a2, i14)
                ).setColumnWidths(
                    columnWidths("A,I")
                ).setRowHeights(
                    rowHeights("2,3,4,14,15")
                ).setColumnCount(
                    OptionalInt.of(9)
                ).setRowCount(
                    OptionalInt.of(15)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            i14.addRow(+count)
        );

        this.countAndCheck(
            cellStore,
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+" + LABEL,
            1 + 99
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a2.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2",
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a3.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+" + LABEL,
            3 + 99
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            i14.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99",
            99
        );
    }

    @Test
    public void testInsertRowsWithLabelToRangeUnchanged() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); //
        final SpreadsheetCellReference f6 = SpreadsheetSelection.parseCell("$F$6"); // moved

        final SpreadsheetCellRangeReference a1b2 = a1.cellRange(
            a1.add(1, 1)
        );
        final SpreadsheetLabelMapping mapping = labelStore.save(
            SpreadsheetLabelMapping.with(
                LABEL,
                a1b2
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=99+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                f6,
                "=2+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );

        final int count = 1;
        this.insertRowsAndCheck(
            engine,
            f6.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$F$7",
                            "=2+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
                            2 + 0 + 99 + 0
                        ) // $b insert
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setDeletedCells(
                    Sets.of(f6)
                ).setColumnWidths(
                    columnWidths("F")
                ).setRowHeights(
                    rowHeights("6,7")
                ).setColumnCount(
                    OptionalInt.of(6)
                ).setRowCount(
                    OptionalInt.of(7)
                )
        );

        this.countAndCheck(
            labelStore,
            1
        );

        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a1b2
        );

        this.countAndCheck(
            cellStore,
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99+0",
            99 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            f6.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            2 + 99
        );
    }

    @Test
    public void testInsertRowsWithLabelToRangeUpdated() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1.toAbsolute();
        final SpreadsheetCellReference a6 = SpreadsheetSelection.parseCell("$A$6");
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11");
        final SpreadsheetCellReference a16 = SpreadsheetSelection.parseCell("$A$16");
        final SpreadsheetCellReference a21 = SpreadsheetSelection.parseCell("$A$21");

        final SpreadsheetLabelMapping mapping = LABEL.setLabelMappingReference(
            a11.cellRange(a16)
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        engine.saveCell(
            this.cell(
                a1,
                "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a11,
                "=99"
            ),
            context
        );

        this.insertRowsAndCheck(
            engine,
            a6.row(),
            a11.row().value() - a6.row().value(),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$16",
                            "=99",
                            99
                        )// $b insert
                    )
                ).setLabels(
                    Sets.of(
                        LABEL.setLabelMappingReference(
                            SpreadsheetSelection.parseCellRange("$A$16:$A$21")
                        )
                    )
                ).setReferences(
                    references("A16=Label123")
                ).setDeletedCells(
                    Sets.of(a11)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("11,16")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(16)
                )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();

        this.countAndCheck(
            labelStore,
            1
        );
        this.loadLabelAndCheck(
            labelStore,
            LABEL,
            a16.cellRange(a21)
        );

        this.countAndCheck(
            cellStore,
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+SpreadsheetEngineBasicTestSum(" + LABEL + ")",
            1 + 99
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a16,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=99",
            99
        );
    }

    @Test
    public void testInsertRowsWithCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2"); // A2
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11"); // moved
        final SpreadsheetCellReference i14 = SpreadsheetSelection.parseCell("$I$14"); // moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+0+" + i14
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=2+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a11,
                "=3+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                i14,
                "=4+0+" + a2
            ),
            context
        );

        final int count = 1;
        this.insertRowsAndCheck(
            engine,
            a11.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$1",
                            "=1+0+$I$15",
                            3 + 4
                        ),
                        this.formatCell(
                            "$A$12",
                            "=3+0",
                            3 + 0
                        ),
                        this.formatCell(
                            "$I$15",
                            "=4+0+" + a2,
                            4 + 0 + 2 + 0
                        )// $c insert
                    )
                ).setReferences(references("I15=A1")
                ).setDeletedCells(
                    Sets.of(a11, i14)
                ).setColumnWidths(
                    columnWidths("A,I")
                ).setRowHeights(
                    rowHeights("1,11,12,14,15")
                ).setColumnCount(
                    OptionalInt.of(9)
                ).setRowCount(
                    OptionalInt.of(15)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0+" + i14.addRow(+count),
            1 + 0 + 4 + 2
        ); // reference should have been fixed.

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0",
            2
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a11.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+0",
            3
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            i14.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=4+0+" + a2,
            4 + 2
        );
    }

    @Test
    public void testInsertRowsWithCellReferences2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("$A$2"); // A2
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11"); // moved
        final SpreadsheetCellReference i14 = SpreadsheetSelection.parseCell("$I$14"); // moved

        engine.saveCell(
            this.cell(
                a1,
                "=1+0+" + i14
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a2,
                "=2+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a11,
                "=3+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                i14,
                "=4+0+" + a2
            ),
            context
        ); // =5+2

        final int count = 2;
        this.insertRowsAndCheck(
            engine,
            a11.row(),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell("$A$1", "=1+0+$I$16", 1 + 0 + 4 + 0 + 2 + 0),
                        this.formatCell("$A$13", "=3+0", 3 + 0),
                        this.formatCell("$I$16", "=4+0+" + a2, 4 + 0 + 2 + 0)  // $c insert
                    )
                ).setReferences(references("I16=A1")
                ).setDeletedCells(
                    Sets.of(a11, i14)
                ).setColumnWidths(
                    columnWidths("A,I")
                ).setRowHeights(
                    rowHeights("1,11,13,14,16")
                ).setColumnCount(
                    OptionalInt.of(9)
                ).setRowCount(
                    OptionalInt.of(16)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            4
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0+" + i14.addRow(+count),
            1 + 0 + 4 + 2
        ); // reference should have been fixed.

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0",
            2 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a11.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+0",
            3 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            i14.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=4+0+" + a2,
            4 + 0 + 2
        );
    }

    @Test
    public void testInsertRowsWithSeveral() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("$A$1"); // A1
        final SpreadsheetCellReference a11 = SpreadsheetSelection.parseCell("$A$11"); // MOVED
        final SpreadsheetCellReference a12 = SpreadsheetSelection.parseCell("$A$12"); // MOVED
        final SpreadsheetCellReference c13 = SpreadsheetSelection.parseCell("$C$13"); // MOVED
        final SpreadsheetCellReference d21 = SpreadsheetSelection.parseCell("$D$21"); // MOVED

        engine.saveCell(
            this.cell(
                a1,
                "=1+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a11,
                "=2+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                a12,
                "=3+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                c13,
                "=4+0"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                d21,
                "=5+0"
            ),
            context
        );

        final int count = 5;
        this.insertRowsAndCheck(
            engine,
            SpreadsheetReferenceKind.ABSOLUTE.row(7),
            count,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "$A$16",
                            "=2+0",
                            2 + 0
                        ),
                        this.formatCell(
                            "$A$17",
                            "=3+0",
                            3 + 0
                        ),
                        this.formatCell(
                            "$C$18",
                            "=4+0",
                            4 + 0
                        ),
                        this.formatCell(
                            "$D$26",
                            "=5+0",
                            5 + 0
                        )
                    )
                ).setDeletedCells(
                    Sets.of(a11, a12, c13, d21)
                ).setColumnWidths(
                    columnWidths("A,C,D")
                ).setRowHeights(
                    rowHeights("11,12,13,16,17,18,21,26")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(26)
                )
        ); // $b & $c

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            5
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a1,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=1+0",
            1 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a11.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=2+0",
            2 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            a12.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=3+0",
            3 + 0);

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            c13.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=4+0",
            4 + 0
        );

        this.loadCellAndFormulaAndNumberValueCheck(
            engine,
            d21.addRow(+count),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            context,
            "=5+0",
            5 + 0
        );
    }

    @Test
    public void testInsertRowsWithColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetColumn a = a1.column().column();
        engine.saveColumn(
            a,
            context
        );

        engine.saveCell(
            this.cell(
                a1,
                ""
            ),
            context
        );

        this.insertRowsAndCheck(
            engine,
            a1.row(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A2",
                            ""
                        )
                    )
                ).setColumns(
                    Sets.of(a)
                ).setDeletedCells(
                    Sets.of(a1)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.countAndCheck(
            context.storeRepository().cells(),
            1
        );
    }

    @Test
    public void testInsertRowsWithRows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;

        final SpreadsheetRow row1 = a1.row()
            .row();
        engine.saveRow(
            row1,
            context
        );

        final SpreadsheetRow row2 = SpreadsheetSelection.parseRow("2")
            .row();
        engine.saveRow(row2, context);

        final SpreadsheetRow row3 = SpreadsheetSelection.parseRow("3")
            .row();
        engine.saveRow(
            row3,
            context
        );

        engine.saveCell(
            this.cell(
                a1,
                ""
            ),
            context
        );

        this.insertRowsAndCheck(
            engine,
            a1.row(),
            1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A2",
                            ""
                        )
                    )
                ).setRows(
                    Sets.of(row2)
                ).setDeletedCells(
                    Sets.of(a1)
                ).setDeletedRows(
                    Sets.of(
                        row1.reference()
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            1
        );
    }

    // loadMultipleCellRanges...........................................................................................

    @Test
    public void testLoadMultipleCellRangesNothing() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.loadMultipleCellRangesAndCheck(
            engine,
            Sets.of(
                SpreadsheetSelection.parseCellRange("A1:B2")
            ),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setDeletedCells(
                SpreadsheetCellReferenceSet.parse("A1,B1,A2,B2")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            ).setWindow(
                SpreadsheetViewportWindows.parse("A1:B2")
            )
        );
    }

    @Test
    public void testLoadMultipleCellRanges() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=2"
        );
        cellStore.save(b2);

        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=3"
        );
        cellStore.save(c3);

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("b2:c3");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            2
                        ),
                        this.formatCell(
                            c3,
                            3
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B3,C2")
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRanges2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        cellStore.save(
            a1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=1")
            )
        );

        cellStore.save(
            SpreadsheetSelection.parseCell("c3")
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                )
        );

        final SpreadsheetCellReference d4 = SpreadsheetSelection.parseCell("d4");
        cellStore.save(
            d4.setFormula(
                SpreadsheetFormula.EMPTY.setText("=4")
            )
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("A1:B2,D4:E5");

        // c3 must not be returned
        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.loadCellOrFail(
                            engine,
                            a1,
                            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
                            context
                        ),
                        this.loadCellOrFail(
                            engine,
                            d4,
                            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
                            context
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("A2,B1,B2,D5,E4,E5")
                ).setColumnWidths(
                    columnWidths("A,B,D,E")
                ).setRowHeights(
                    rowHeights("1,2,4,5")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(4)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesNothingWithColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetColumnStore columnStore = context.storeRepository()
            .columns();

        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("C3");
        final SpreadsheetColumn c = c3.column()
            .column();

        columnStore.save(
            SpreadsheetSelection.parseColumn("a")
                .column()
        );
        columnStore.save(c);
        columnStore.save(
            SpreadsheetSelection.parseColumn("d")
                .column()
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("B2:C3");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B2,C2,B3,C3")
                ).setColumns(
                    Sets.of(c)
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesNothingWithLabels() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("C3");
        final SpreadsheetLabelName label = SpreadsheetLabelName.labelName("C3LABEL");

        labelStore.save(label.setLabelMappingReference(b2));

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("B2:C3");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(
                    label.setLabelMappingReference(b2)
                )
            ).setDeletedCells(
                SpreadsheetCellReferenceSet.parse("B2,C2,B3,C3")
            ).setReferences(
                references("C3=C3LABEL")
            ).setColumnWidths(
                columnWidths("B,C")
            ).setRowHeights(
                rowHeights("2,3")
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesNothingWithRows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetRowStore rowStore = context.storeRepository()
            .rows();

        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("C3");
        final SpreadsheetRow c = c3.row()
            .row();

        rowStore.save(
            SpreadsheetSelection.parseRow("1")
                .row()
        );
        rowStore.save(c);
        rowStore.save(
            SpreadsheetSelection.parseRow("4")
                .row()
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("B2:C3");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setRows(
                Sets.of(c)
            ).setDeletedCells(
                SpreadsheetCellReferenceSet.parse("B2,C2,B3,C3")
            ).setColumnWidths(
                columnWidths("B,C")
            ).setRowHeights(
                rowHeights("2,3")
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithDivideByZero() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCell z9 = this.cell("z9", "=0/0");
        cellStore.save(z9);

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("z9");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            z9,
                            SpreadsheetErrorKind.DIV0.setMessage("Division by zero")
                        )
                    )
                ).setColumnWidths(
                    columnWidths("Z")
                ).setRowHeights(
                    rowHeights("9")
                ).setColumnCount(
                    OptionalInt.of(26)
                ).setRowCount(
                    OptionalInt.of(9)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=c3*1"
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        b2Cell,
                        0 * 1
                    )
                )
            ).setColumnWidths(
                columnWidths("B")
            ).setRowHeights(
                rowHeights("2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=20"
        );

        this.saveCellAndCheck(
            engine,
            c3Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        b2Cell,
                        20 * 1 // C3=20 refreshed
                    ),
                    this.formatCell(
                        c3Cell,
                        20
                    )
                )
            ).setReferences(
                references("C3=B2")
            ).setColumnWidths(
                columnWidths("B,C")
            ).setRowHeights(
                rowHeights("2,3")
            ).setColumnCount(
                OptionalInt.of(3)
            ).setRowCount(
                OptionalInt.of(3)
            )
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("b2:c3");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            20 * 1
                        ),
                        this.formatCell(
                            c3Cell,
                            20
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("C2,B3")
                ).setReferences(
                    references("C3=B2")
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithReferencesToReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=b2+100"
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=c3+10"
        );

        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=1"
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1Cell,
                b2Cell,
                c3Cell
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1 + 10 + 100
                        ),
                        this.formatCell(
                            b2Cell,
                            1 + 10
                        ),
                        this.formatCell(
                            c3Cell,
                            1
                        )
                    )
                ).setReferences(
                    references("b2=a1;c3=b2")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("a1:c3");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1 + 10 + 100
                        ),
                        this.formatCell(
                            b2Cell,
                            1 + 10
                        ),
                        this.formatCell(
                            c3Cell,
                            1
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B1,C1,A2,C2,A3,B3")
                ).setReferences(
                    references("b2=a1;c3=b2")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithReferencesToReferences2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=c3+100"
        );

        final SpreadsheetCell b2Cell = this.cell(
            "b2",
            "=a1+10"
        );

        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=1"
        );
        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1Cell,
                b2Cell,
                c3Cell
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1 + 100
                        ),
                        this.formatCell(
                            b2Cell,
                            1 + 100 + 10
                        ),
                        this.formatCell(
                            c3Cell,
                            1
                        )
                    )
                ).setReferences(
                    references("A1=B2;C3=A1")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("a1:c3");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            1 + 100
                        ),
                        this.formatCell(
                            b2Cell,
                            1 + 100 + 10
                        ),
                        this.formatCell(
                            c3Cell,
                            1
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B1,C1,A2,C2,A3,B3")
                ).setReferences(
                    references("c3=a1;A1=B2")
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithLabels() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=1"
        );

        final SpreadsheetCell d4Cell = this.cell(
            "D4",
            "=2"
        );
        this.saveCellsAndCheck(
            engine,
            Sets.of(
                c3Cell,
                d4Cell
            ),
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        c3Cell,
                        1
                    ),
                    this.formatCell(
                        d4Cell,
                        2
                    )
                )
            ).setColumnWidths(
                columnWidths("C,D")
            ).setRowHeights(
                rowHeights("3,4")
            ).setColumnCount(
                OptionalInt.of(4)
            ).setRowCount(
                OptionalInt.of(4)
            )
        );

        final SpreadsheetLabelName d4Label = SpreadsheetLabelName.labelName("D4LABEL");
        final SpreadsheetLabelMapping d4Mapping = d4Label.setLabelMappingReference(
            d4Cell.reference()
        );

        this.saveLabelAndCheck(
            engine,
            d4Mapping,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        d4Cell,
                        2
                    )
                )
            ).setLabels(
                Sets.of(d4Mapping)
            ).setColumnWidths(
                columnWidths("D")
            ).setRowHeights(
                rowHeights("4")
            ).setColumnCount(
                OptionalInt.of(4)
            ).setRowCount(
                OptionalInt.of(4)
            )
        );


        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("c3:d4");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3Cell,
                            1
                        ),
                        this.formatCell(
                            d4Cell,
                            2
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("D3,C4")
                ).setLabels(
                    Sets.of(
                        d4Label.setLabelMappingReference(d4Cell.reference())
                    )
                ).setReferences(
                    references("D4=D4LABEL")
                ).setColumnWidths(
                    columnWidths("C,D")
                ).setRowHeights(
                    rowHeights("3,4")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(4)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesOnlyLabelsToCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetLabelName c3Label = SpreadsheetLabelName.labelName("C3Label");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");
        final SpreadsheetLabelMapping c3Mapping = labelStore.save(
            c3Label.setLabelMappingReference(c3)
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("b2:d4");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setLabels(
                    Sets.of(c3Mapping)
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B2,C2,D2,B3,C3,D3,B4,C4,D4")
                ).setReferences(
                    references("C3=C3LABEL")
                ).setColumnWidths(
                    columnWidths("B,C,D")
                ).setRowHeights(
                    rowHeights("2,3,4")
                )
                .setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesOnlyLabelsToRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelStore labelStore = context.storeRepository()
            .labels();

        final SpreadsheetLabelName c3d4Label = SpreadsheetLabelName.labelName("C3D4LABEL");
        final SpreadsheetCellRangeReference c3d4 = SpreadsheetSelection.parseCellRange("c3:d4");
        final SpreadsheetLabelMapping c3d4Mapping = labelStore.save(
            c3d4Label.setLabelMappingReference(c3d4)
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("b2:e5");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setLabels(
                    Sets.of(c3d4Mapping)
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B2,C2,D2,E2,B3,C3,D3,E3,B4,C4,D4,E4,B5,C5,D5,E5")
                ).setReferences(
                    references("C3=C3D4LABEL;D3=C3D4LABEL;C4=C3D4LABEL;D4=C3D4LABEL")
                ).setColumnWidths(
                    columnWidths("B,C,D,E")
                ).setRowHeights(
                    rowHeights("2,3,4,5")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesOnlyLabelsToCellAndRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName c3Label = SpreadsheetLabelName.labelName("C3LABEL");
        final SpreadsheetCellReference c3Cell = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetLabelMapping c3Mapping = c3Label.setLabelMappingReference(c3Cell);

        this.saveLabelAndCheck(
            engine,
            c3Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setLabels(
                    Sets.of(
                        c3Mapping
                    )
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );


        final SpreadsheetLabelName labelC3d4 = SpreadsheetLabelName.labelName("C3D4LABEL");
        final SpreadsheetCellRangeReference c3d4Cell = SpreadsheetSelection.parseCellRange("c3:d4");

        final SpreadsheetLabelMapping c3d4Mapping = labelC3d4.setLabelMappingReference(c3d4Cell);

        this.saveLabelAndCheck(
            engine,
            c3Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setLabels(
                    Sets.of(
                        c3Mapping
                    )
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("b2:e5");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setLabels(
                    Sets.of(c3Mapping)
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("B2,C2,D2,E2,B3,C3,D3,E3,B4,C4,D4,E4,B5,C5,D5,E5")
                ).setReferences(
                    references("C3=C3LABEL")
                ).setColumnWidths(
                    columnWidths("B,C,D,E")
                ).setRowHeights(
                    rowHeights("2,3,4,5")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesWithLabelsLabelWithoutCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell c3Cell = this.cell(
            "c3",
            "=1"
        );
        this.saveCellAndCheck(
            engine,
            c3Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3Cell,
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        final SpreadsheetLabelName d4Label = SpreadsheetLabelName.labelName("D4LABEL");
        final SpreadsheetCellReference d4Cell = SpreadsheetSelection.parseCell("d4");
        final SpreadsheetLabelMapping d4Mapping = d4Label.setLabelMappingReference(d4Cell);

        this.saveLabelAndCheck(
            engine,
            d4Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setLabels(
                    Sets.of(
                        d4Mapping
                    )
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("c3:d4");

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        c3Cell,
                        1
                    )
                )
            ).setLabels(
                Sets.of(
                    d4Label.setLabelMappingReference(d4Cell)
                )
            ).setDeletedCells(
                SpreadsheetCellReferenceSet.parse("D3,C4,D4")
            ).setReferences(
                references("D4=D4LABEL")
            ).setColumnWidths(
                columnWidths("C,D")
            ).setRowHeights(
                rowHeights("3,4")
            ).setColumnCount(
                OptionalInt.of(3)
            ).setRowCount(
                OptionalInt.of(3)
            ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesFiltersHiddenColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        // this must not appear in the loaded result because column:B is hidden.
        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=2"
        );
        cellStore.save(b2);

        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=3"
        );
        cellStore.save(c3);

        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=4"
        );
        cellStore.save(d4);

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("a1:c3");

        final SpreadsheetColumn bHidden = b2.reference()
            .column()
            .column()
            .setHidden(true);
        engine.saveColumn(
            bHidden,
            context
        );

        final SpreadsheetColumn c = c3.reference()
            .column()
            .column()
            .setHidden(false);
        engine.saveColumn(
            c,
            context
        );

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3,
                            3
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("A1,B1,C1,A2,C2,A3,B3")
                ).setColumns(
                    Sets.of(
                        bHidden,
                        c
                    )
                ).setColumnWidths(
                    columnWidths("A,C")
                ).setRowHeights(
                    rowHeights("1,2,3")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(4)
                ).setWindow(window)
        );
    }

    @Test
    public void testLoadMultipleCellRangesFiltersHiddenRows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        // this must not appear in the loaded result because row:2 is hidden.
        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=2"
        );
        cellStore.save(b2);

        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=3"
        );
        cellStore.save(c3);

        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=4"
        );
        cellStore.save(d4);

        final SpreadsheetViewportWindows window = SpreadsheetViewportWindows.parse("a1:c3");

        final SpreadsheetRow row2Hidden = b2.reference()
            .row()
            .row()
            .setHidden(true);
        engine.saveRow(
            row2Hidden,
            context
        );

        final SpreadsheetRow row3 = c3.reference()
            .row()
            .row()
            .setHidden(false);
        engine.saveRow(
            row3,
            context
        );

        this.loadMultipleCellRangesAndCheck(
            engine,
            window.cellRanges(),
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3,
                            3
                        )
                    )
                ).setDeletedCells(
                    SpreadsheetCellReferenceSet.parse("A1,B1,C1,A2,C2,A3,B3")
                ).setRows(
                    Sets.of(
                        row2Hidden,
                        row3
                    )
                ).setColumnWidths(
                    columnWidths("A,B,C")
                ).setRowHeights(
                    rowHeights("1,3")
                ).setColumnCount(
                    OptionalInt.of(4)
                ).setRowCount(
                    OptionalInt.of(4)
                ).setWindow(window)
        );
    }

    // fillCells........................................................................................................

    // fill deletes.....................................................................................................

    @Test
    public void testFillCellsWithDeleteOneCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference f6 = SpreadsheetSelection.parseCell("$F$6");
        final SpreadsheetCell cell = this.cell(
            f6,
            "=1+0"
        );

        cellStore.save(cell);

        final SpreadsheetCellRangeReference f6f6 = f6.cellRange(f6);

        this.fillCellsAndCheck(
            engine,
            SpreadsheetDelta.NO_CELLS,
            f6f6,
            f6f6,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(f6)
                ).setColumnWidths(
                    columnWidths("F")
                ).setRowHeights(
                    rowHeights("6")
                ).setColumnCount(
                    OptionalInt.of(0)
                ).setRowCount(
                    OptionalInt.of(0)
                )
        );

        this.countAndCheck(
            cellStore,
            0
        ); // a deleted
    }

    @Test
    public void testFillCellsWithDeleteOneCell2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference f6 = SpreadsheetSelection.parseCell("$F$6");
        final SpreadsheetCell cellF6 = this.cell(
            f6,
            "=1+0"
        );
        cellStore.save(cellF6);

        final SpreadsheetCellReference k11 = SpreadsheetSelection.parseCell("$K$11");
        final SpreadsheetCell cellK11 = this.cell(
            k11,
            "=2+0"
        );
        cellStore.save(cellK11);

        final SpreadsheetCellRangeReference f6f6 = f6.cellRange(f6);

        this.fillCellsAndCheck(
            engine,
            SpreadsheetDelta.NO_CELLS,
            f6f6,
            f6f6,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(f6)
                ).setColumnWidths(
                    columnWidths("F")
                ).setRowHeights(
                    rowHeights("6")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );

        this.countAndCheck(
            cellStore,
            1
        ); // a deleted

        this.loadCellsAndCheck(
            engine,
            k11,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            k11,
                            "=2+0",
                            2
                        )
                    )
                ).setColumnWidths(
                    columnWidths("K")
                ).setRowHeights(
                    rowHeights("11")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );
    }

    @Test
    public void testFillCellsWithDeletesManyCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference f6 = SpreadsheetSelection.parseCell("$F$6");
        final SpreadsheetCell cellF6 = this.cell(
            f6,
            "=1+0"
        );
        cellStore.save(cellF6);

        final SpreadsheetCellReference g7 = SpreadsheetSelection.parseCell("$g$7");
        final SpreadsheetCell cellG7 = this.cell(
            g7,
            "=2+0"
        );
        cellStore.save(cellG7);

        final SpreadsheetCellRangeReference rangeAtoB = f6.cellRange(g7);

        this.fillCellsAndCheck(
            engine,
            SpreadsheetDelta.NO_CELLS,
            rangeAtoB,
            rangeAtoB,
            context,
            SpreadsheetDelta.EMPTY.setDeletedCells(
                Sets.of(f6, g7)
            ).setColumnWidths(
                columnWidths("F,G")
            ).setRowHeights(
                rowHeights("6,7")
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.countAndCheck(cellStore, 0); // a deleted
    }

    @Test
    public void testFillCellsWithDeletesManyCells2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference f6 = SpreadsheetSelection.parseCell("$F$6");
        final SpreadsheetCell cellF6 = this.cell(
            f6,
            "=1+0"
        );
        cellStore.save(cellF6);

        final SpreadsheetCellReference g7 = SpreadsheetSelection.parseCell("$g$7");
        final SpreadsheetCell cellg7 = this.cell(
            g7,
            "=2+0"
        );
        cellStore.save(cellg7);

        final SpreadsheetCellRangeReference rangeAtoB = f6.cellRange(g7);

        final SpreadsheetCellReference k11 = SpreadsheetSelection.parseCell("$K$11");
        final SpreadsheetCell cellK11 = this.cell(
            k11,
            "=3+0"
        );
        cellStore.save(cellK11);

        this.fillCellsAndCheck(
            engine,
            SpreadsheetDelta.NO_CELLS,
            rangeAtoB,
            rangeAtoB,
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(f6, g7)
                ).setColumnWidths(
                    columnWidths("F,G")
                ).setRowHeights(
                    rowHeights("6,7")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );

        this.countAndCheck(cellStore, 1); // a&b deleted, leaving c

        this.loadCellsAndCheck(
            engine,
            k11,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            k11,
                            "=3+0",
                            3
                        )
                    )
                ).setColumnWidths(
                    columnWidths("K")
                ).setRowHeights(
                    rowHeights("11")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );
    }

    // fill save with missing SpreadsheetCellReferenceSet.parse......................................................................................

    @Test
    public void testFillCellsWithSaveWithMissingCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("$C$3");

        final SpreadsheetCell cellB2 = this.cell(
            b2,
            "=1+0"
        );
        final SpreadsheetCell cellC3 = this.cell(
            c3,
            "=2+0"
        );

        final SpreadsheetCellRangeReference range = b2.cellRange(c3);

        this.fillCellsAndCheck(
            engine,
            Sets.of(cellB2, cellC3),
            range,
            range,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            "=1+0",
                            1
                        ),
                        this.formatCell(
                            c3,
                            "=2+0",
                            2
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            2
        ); // a + b saved

        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            "=1+0",
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.loadCellsAndCheck(
            engine,
            c3,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3,
                            "=2+0",
                            2
                        )
                    )
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );
    }

    @Test
    public void testFillCellsWithSaveWithMissingCells2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("$C$3");

        final SpreadsheetCell cellB2 = this.cell(
            b2,
            "=1+0"
        );
        final SpreadsheetCell cellC3 = this.cell(
            c3,
            "=2+0"
        );

        final SpreadsheetCellRangeReference range = b2.cellRange(c3);

        final SpreadsheetCellReference k11 = SpreadsheetSelection.parseCell("$K$11");
        final SpreadsheetCell cellK11 = this.cell(
            k11,
            "=3+0"
        );
        cellStore.save(cellK11);

        this.fillCellsAndCheck(
            engine,
            Sets.of(cellB2, cellC3),
            range,
            range,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            "=1+0",
                            1
                        ),
                        this.formatCell(
                            c3,
                            "=2+0",
                            2
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2,3")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );

        this.countAndCheck(
            cellStore,
            3
        ); // a + b saved + c

        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            "=1+0",
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        ); // fill should have evaluated.

        this.loadCellsAndCheck(
            engine,
            c3,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3,
                            "=2+0",
                            2
                        )
                    )
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );

        this.loadCellsAndCheck(
            engine,
            k11,
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        cellK11
                    )
                ).setColumnWidths(
                    columnWidths("K")
                ).setRowHeights(
                    rowHeights("11")
                ).setColumnCount(
                    OptionalInt.of(11)
                ).setRowCount(
                    OptionalInt.of(11)
                )
        );
    }

    // fill moves cell..................................................................................................

    @Test
    public void testFillCellsWithRangeOneEmptyCells2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("$C$2");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("$B$3");

        final SpreadsheetCell cellB2 = this.cell(
            b2,
            "=1+0"
        );
        final SpreadsheetCell cellC2 = this.cell(
            c2,
            "=2+0"
        );
        final SpreadsheetCell cellB3 = this.cell(
            b3,
            "=3+0"
        );

        cellStore.save(cellB2);
        cellStore.save(cellC2);
        cellStore.save(cellB3);

        this.fillCellsAndCheck(
            engine,
            SpreadsheetDelta.NO_CELLS,
            b2.cellRange(b2),
            SpreadsheetCellRangeReference.bounds(Lists.of(c2)),
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(c2)
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.countAndCheck(cellStore, 2); // a + c, b deleted

        this.loadCellsAndCheck(
            engine,
            b2,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            "=1+0",
                            1
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.loadCellsAndCheck(
            engine,
            b3,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b3,
                            "=3+0",
                            3
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );
    }

    @Test
    public void testFillCellsWithRangeTwoEmptyCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("$B$2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("$C$2");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("$B$3");

        final SpreadsheetCell cellB2 = this.cell(
            b2,
            "=1+0"
        );
        final SpreadsheetCell cellC2 = this.cell(
            c2,
            "=2+0"
        );
        final SpreadsheetCell cellB3 = this.cell(
            b3,
            "=3+0"
        );

        cellStore.save(cellB2);
        cellStore.save(cellC2);
        cellStore.save(cellB3);

        this.fillCellsAndCheck(
            engine,
            SpreadsheetDelta.NO_CELLS,
            b2.cellRange(b2),
            SpreadsheetCellRangeReference.bounds(
                Lists.of(
                    b2,
                    c2
                )
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setDeletedCells(
                    Sets.of(b2, c2)
                ).setColumnWidths(
                    columnWidths("B,C")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );

        this.countAndCheck(
            cellStore,
            1
        );

        this.loadCellsAndCheck(
            engine,
            b3,
            SpreadsheetEngineEvaluation.COMPUTE_IF_NECESSARY,
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(b3, "=3+0", 3)
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        );
    }

    // fill moves 1 cell................................................................................................

    @Test
    public void testFillCellsWithAddition() {
        this.fillCellsAndCheck(
            "=1+0",
            1 + 0
        );
    }

    @Test
    public void testFillCellsWithExpressionNumber() {
        this.fillCellsAndCheck(
            "=99.5",
            99.5
        );
    }

    @Test
    public void testFillCellsWithExpressionNumber2() {
        this.fillCellsAndCheck(
            "=99",
            99
        );
    }

    @Test
    public void testFillCellsWithDivision() {
        this.fillCellsAndCheck(
            "=10/5",
            10 / 5
        );
    }

    @Test
    public void testFillCellsWithEqualsTrue() {
        this.fillCellsAndCheck(
            "=10=10",
            true
        );
    }

    @Test
    public void testFillCellsWithEqualsFalse() {
        this.fillCellsAndCheck(
            "=10=9",
            false
        );
    }

    @Test
    public void testFillCellsWithGreaterThanTrue() {
        this.fillCellsAndCheck(
            "=10>9",
            true
        );
    }

    @Test
    public void testFillCellsWithGreaterThanFalse() {
        this.fillCellsAndCheck(
            "=10>11",
            false
        );
    }

    @Test
    public void testFillCellsWithGreaterThanEqualsTrue() {
        this.fillCellsAndCheck(
            "=10>=10",
            true
        );
    }

    @Test
    public void testFillCellsWithGreaterThanEqualsFalse() {
        this.fillCellsAndCheck(
            "=10>=11",
            false
        );
    }

    @Test
    public void testFillCellsWithFunction() {
        this.fillCellsAndCheck(
            "=SpreadsheetEngineBasicTestSum(1,99)",
            1 + 99
        );
    }

    @Test
    public void testFillCellsWithGroup() {
        this.fillCellsAndCheck(
            "=(99)",
            99
        );
    }

    @Test
    public void testFillCellsWithLessThanTrue() {
        this.fillCellsAndCheck(
            "=10<11",
            true
        );
    }

    @Test
    public void testFillCellsWithLessThanFalse() {
        this.fillCellsAndCheck(
            "=10<9",
            false
        );
    }

    @Test
    public void testFillCellsWithLessThanEqualsTrue() {
        this.fillCellsAndCheck(
            "=10<=10",
            true
        );
    }

    @Test
    public void testFillCellsWithLessThanEqualsFalse() {
        this.fillCellsAndCheck(
            "=10<=9",
            false
        );
    }

    @Test
    public void testFillCellsWithMultiplication() {
        this.fillCellsAndCheck(
            "=6*7",
            6 * 7
        );
    }

    @Test
    public void testFillCellsWithNegative() {
        this.fillCellsAndCheck(
            "=-123",
            -123
        );
    }

    @Test
    public void testFillCellsWithNotEqualsTrue() {
        this.fillCellsAndCheck(
            "=10<>9",
            true
        );
    }

    @Test
    public void testFillCellsWithNotEqualsFalse() {
        this.fillCellsAndCheck(
            "=10<>10",
            false
        );
    }

    @Test
    public void testFillCellsWithPercentage() {
        this.fillCellsAndCheck(
            "=123.5%",
            123.5 / 100
        );
    }

    @Test
    public void testFillCellsWithSubtraction() {
        this.fillCellsAndCheck(
            "=13-4",
            13 - 4
        );
    }

    @Test
    public void testFillCellsWithText() {
        this.fillCellsAndCheck(
            "=\"abc123\"",
            "abc123"
        );
    }

    @Test
    public void testFillCellsWithAdditionWithWhitespace() {
        this.fillCellsAndCheck(
            "=1 + 2",
            1 + 2
        );
    }

    private void fillCellsAndCheck(final String formulaText, final Object expected) {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference k21 = SpreadsheetSelection.parseCell("$K$21");
        final SpreadsheetCellReference l22 = SpreadsheetSelection.parseCell("$L$22");
        final SpreadsheetCellReference m23 = SpreadsheetSelection.parseCell("$M$23");

        final SpreadsheetCell cellK21 = this.cell(
            k21,
            formulaText
        );
        final SpreadsheetCell cellL22 = this.cell(
            l22,
            "=2+0"
        );
        final SpreadsheetCell cellM23 = this.cell(
            m23,
            "=3+0"
        );

        cellStore.save(cellK21);
        cellStore.save(cellL22);
        cellStore.save(cellM23);

        final SpreadsheetCellReference ae41 = SpreadsheetSelection.parseCell("$AE$41");

        this.fillCellsAndCheck(
            engine,
            Lists.of(cellK21),
            k21.cellRange(k21),
            ae41.cellRange(ae41),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            ae41,
                            formulaText,
                            expected
                        )
                    )
                ).setColumnWidths(
                    columnWidths("AE")
                ).setRowHeights(
                    rowHeights("41")
                ).setColumnCount(
                    OptionalInt.of(31)
                ).setRowCount(
                    OptionalInt.of(41)
                )
        );

        this.countAndCheck(cellStore, 3 + 1);
    }

    @Test
    public void testFillCellsWithRepeatCellInto2x2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference k21 = SpreadsheetSelection.parseCell("$K$21");
        final SpreadsheetCellReference l22 = SpreadsheetSelection.parseCell("$L$22");
        final SpreadsheetCellReference m23 = SpreadsheetSelection.parseCell("$M$23");

        final SpreadsheetCell cellK21 = this.cell(
            k21,
            "=1+0"
        );
        final SpreadsheetCell cellL22 = this.cell(
            l22,
            "=2+0"
        );
        final SpreadsheetCell cellM23 = this.cell(
            m23,
            "=3+0"
        );

        cellStore.save(cellK21);
        cellStore.save(cellL22);
        cellStore.save(cellM23);

        final SpreadsheetCellReference ae41 = SpreadsheetSelection.parseCell("$AE$41");

        this.fillCellsAndCheck(
            engine,
            Lists.of(cellK21, cellL22),
            SpreadsheetCellRangeReference.bounds(Lists.of(k21, l22)),
            ae41.cellRange(ae41.add(2, 2)),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            ae41,
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            ae41.add(1, 1),
                            "=2+0",
                            2 + 0
                        )
                    )
                ).setColumnWidths(
                    columnWidths("AE,AF")
                ).setRowHeights(
                    rowHeights("41,42")
                ).setColumnCount(
                    OptionalInt.of(32)
                ).setRowCount(
                    OptionalInt.of(42)
                )
        );

        this.countAndCheck(cellStore, 3 + 2);
    }

    @Test
    public void testFillCellsWith2x2CellInto1x1() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference k21 = SpreadsheetSelection.parseCell("$K$21");
        final SpreadsheetCellReference l22 = SpreadsheetSelection.parseCell("$L$22");
        final SpreadsheetCellReference m23 = SpreadsheetSelection.parseCell("$M$23");

        final SpreadsheetCell cellK21 = this.cell(
            k21,
            "=1+0"
        );
        final SpreadsheetCell cellL22 = this.cell(
            l22,
            "=2+0"
        );
        final SpreadsheetCell cellM23 = this.cell(
            m23,
            "=3+0"
        );

        cellStore.save(cellK21);
        cellStore.save(cellL22);
        cellStore.save(cellM23);

        final SpreadsheetCellReference d = SpreadsheetSelection.parseCell("$AE$41");

        this.fillCellsAndCheck(
            engine,
            Lists.of(
                cellK21,
                cellL22
            ),
            SpreadsheetCellRangeReference.bounds(
                Lists.of(
                    k21,
                    l22
                )
            ),
            d.cellRange(
                d.add(1, 1)
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            d,
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            d.add(1, 1),
                            "=2+0",
                            2 + 0
                        )
                    )
                ).setColumnWidths(
                    columnWidths("AE,AF")
                ).setRowHeights(
                    rowHeights("41,42")
                ).setColumnCount(
                    OptionalInt.of(32)
                ).setRowCount(
                    OptionalInt.of(42)
                )
        );

        this.countAndCheck(
            cellStore,
            3 + 2
        );
    }

    @Test
    public void testFillCellsWith2x2Into2x2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference k21 = SpreadsheetSelection.parseCell("$K$21");
        final SpreadsheetCellReference l22 = SpreadsheetSelection.parseCell("$L$22");
        final SpreadsheetCellReference m23 = SpreadsheetSelection.parseCell("$M$23");

        final SpreadsheetCell cellK21 = this.cell(
            k21,
            "=1+0"
        );
        final SpreadsheetCell cellL22 = this.cell(
            l22,
            "=2+0"
        );
        final SpreadsheetCell cellM23 = this.cell(
            m23,
            "=3+0"
        );

        cellStore.save(cellK21);
        cellStore.save(cellL22);
        cellStore.save(cellM23);

        final SpreadsheetCellReference d = SpreadsheetSelection.parseCell("$AE$41");

        this.fillCellsAndCheck(
            engine,
            Lists.of(cellK21, cellL22),
            SpreadsheetCellRangeReference.bounds(Lists.of(k21, l22)),
            d.cellRange(d.add(2, 2)),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            d,
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            d.add(1, 1),
                            "=2+0",
                            2 + 0
                        )
                    )
                ).setColumnWidths(
                    columnWidths("AE,AF")
                ).setRowHeights(
                    rowHeights("41,42")
                ).setColumnCount(
                    OptionalInt.of(32)
                ).setRowCount(
                    OptionalInt.of(42)
                )
        );

        this.countAndCheck(
            cellStore,
            3 + 2
        );
    }

    @Test
    public void testFillCellsWith2x2Into7x2Gives6x2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference k21 = SpreadsheetSelection.parseCell("$K$21");
        final SpreadsheetCellReference l22 = SpreadsheetSelection.parseCell("$L$22");
        final SpreadsheetCellReference m23 = SpreadsheetSelection.parseCell("$M$23");

        final SpreadsheetCell cellK21 = this.cell(
            k21,
            "=1+0"
        );
        final SpreadsheetCell cellL22 = this.cell(
            l22,
            "=2+0"
        );
        final SpreadsheetCell cellM23 = this.cell(
            m23,
            "=3+0"
        );

        cellStore.save(cellK21);
        cellStore.save(cellL22);
        cellStore.save(cellM23);

        final SpreadsheetCellReference ae41 = SpreadsheetSelection.parseCell("$AE$41");

        this.fillCellsAndCheck(
            engine,
            Lists.of(
                cellK21,
                cellL22
            ),
            SpreadsheetCellRangeReference.bounds(
                Lists.of(
                    k21,
                    l22
                )
            ),
            ae41.cellRange(
                ae41.add(6, 1)
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            ae41,
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            ae41.add(1, 1),
                            "=2+0",
                            2 + 0
                        ),
                        this.formatCell(
                            ae41.add(2, 0),
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            ae41.add(3, 1),
                            "=2+0",
                            2 + 0
                        ),
                        this.formatCell(
                            ae41.add(4, 0),
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            ae41.add(5, 1),
                            "=2+0",
                            2 + 0
                        )
                    )
                ).setColumnWidths(
                    columnWidths("AE,AF,AG,AH,AI,AJ")
                ).setRowHeights(
                    rowHeights("41,42")
                ).setColumnCount(
                    OptionalInt.of(36)
                ).setRowCount(
                    OptionalInt.of(42)
                )
        );

        this.countAndCheck(
            cellStore,
            3 + 6
        );
    }

    @Test
    public void testFillCellsWith2x2Into2x7Gives2x6() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference k21 = SpreadsheetSelection.parseCell("$K$21");
        final SpreadsheetCellReference l22 = SpreadsheetSelection.parseCell("$L$22");
        final SpreadsheetCellReference m23 = SpreadsheetSelection.parseCell("$M$23");

        final SpreadsheetCell cellK21 = this.cell(
            k21,
            "=1+0"
        );
        final SpreadsheetCell cellL22 = this.cell(
            l22,
            "=2+0"
        );
        final SpreadsheetCell cellM23 = this.cell(
            m23,
            "=3+0"
        );

        cellStore.save(cellK21);
        cellStore.save(cellL22);
        cellStore.save(cellM23);

        final SpreadsheetCellReference d = SpreadsheetSelection.parseCell("$AE$41");

        this.fillCellsAndCheck(
            engine,
            Lists.of(
                cellK21,
                cellL22
            ),
            SpreadsheetCellRangeReference.bounds(
                Lists.of(
                    k21,
                    l22
                )
            ),
            d.cellRange(
                d.add(1, 6)
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            d,
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            d.add(1, 1),
                            "=2+0",
                            2 + 0
                        ),
                        this.formatCell(
                            d.addRow(2),
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            d.add(1, 3),
                            "=2+0",
                            2 + 0
                        ),
                        this.formatCell(
                            d.addRow(4),
                            "=1+0",
                            1 + 0
                        ),
                        this.formatCell(
                            d.add(1, 5),
                            "=2+0",
                            2 + 0
                        )
                    )
                ).setColumnWidths(
                    columnWidths("AE,AF")
                ).setRowHeights(
                    rowHeights("41,42,43,44,45,46")
                ).setColumnCount(
                    OptionalInt.of(32)
                ).setRowCount(
                    OptionalInt.of(46)
                )
        );

        this.countAndCheck(cellStore, 3 + 6);
    }

    @Test
    public void testFillCellsWithAbsoluteCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference k21 = SpreadsheetSelection.parseCell("$K$21");
        final SpreadsheetCellReference l22 = SpreadsheetSelection.parseCell("$L$22");

        final SpreadsheetCell k2CellK = this.cell(
            k21,
            "=1+0"
        );
        final SpreadsheetCell l22CellL = this.cell(
            l22,
            "=" + k21
        );

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                k2CellK,
                l22CellL
            ),
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        k2CellK,
                        1 + 0
                    ),
                    this.formatCell(
                        l22CellL,
                        1 + 0
                    )
                )
            ).setReferences(references("K21=L22")
            ).setColumnWidths(
                columnWidths("K,L")
            ).setRowHeights(
                rowHeights("21,22")
            ).setColumnCount(
                OptionalInt.of(12)
            ).setRowCount(
                OptionalInt.of(22)
            )
        );

        final SpreadsheetCellReference ae41 = SpreadsheetSelection.parseCell("$AE$41");

        this.fillCellsAndCheck(
            engine,
            Lists.of(l22CellL), // SpreadsheetCellReferenceSet.parse
            l22.cellRange(l22), // from
            ae41.cellRange(ae41), // to
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        ae41,
                        "=" + k21,
                        1 + 0
                    )
                )
            ).setColumnWidths(
                columnWidths("AE")
            ).setRowHeights(
                rowHeights("41")
            ).setColumnCount(
                OptionalInt.of(31)
            ).setRowCount(
                OptionalInt.of(41)
            )
        );

        this.countAndCheck(
            context.storeRepository()
                .cells(),
            2 + 1
        );
    }

    @Test
    public void testFillCellsWithExpressionRelativeCellReferenceFixed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCell cellB = this.cell(
            "B2",
            "=2"
        );
        final SpreadsheetCell cellC = this.cell(
            "C3",
            "=3+B2"
        );

        cellStore.save(cellB);
        cellStore.save(cellC);

        this.fillCellsAndCheck(
            engine,
            Lists.of(
                cellB,
                cellC
            ),
            cellB.reference()
                .cellRange(
                    cellC.reference()
                ),
            SpreadsheetSelection.parseCellRange("E5:F6"),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "E5",
                            "=2",
                            2 + 0
                        ),
                        this.formatCell(
                            "F6",
                            "=3+E5",
                            3 + 2
                        )
                    )
                ).setReferences(
                    references("E5=F6")
                ).setColumnWidths(
                    columnWidths("E,F")
                ).setRowHeights(
                    rowHeights("5,6")
                ).setColumnCount(
                    OptionalInt.of(6)
                ).setRowCount(
                    OptionalInt.of(6)
                )
        );

        this.countAndCheck(cellStore, 2 + 2);
    }

    @Test
    public void testFillCellsWithExternalCellReferencesRefreshed() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellStore cellStore = context.storeRepository()
            .cells();

        final SpreadsheetCellReference b = SpreadsheetSelection.parseCell("b1");
        final SpreadsheetCell cellB = this.cell(
            b,
            "=2+0"
        ); // copied to C1
        final SpreadsheetCellReference c = SpreadsheetSelection.parseCell("C1"); // fillCells dest...
        final SpreadsheetCell cellA = this.cell(
            "a1",
            "=10+" + c
        );

        engine.saveCell(
            cellA,
            context
        );
        engine.saveCell(
            cellB,
            context
        );

        this.fillCellsAndCheck(
            engine,
            Lists.of(cellB),
            b.cellRange(b),
            c.cellRange(c),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            cellA.reference(),
                            "=10+" + c,
                            10 + 2 + 0
                        ), // external reference to copied
                        this.formatCell(
                            c,
                            "=2+0",
                            2 + 0
                        )
                    )
                ).setReferences(
                    references("C1=A1")
                ).setColumnWidths(
                    columnWidths("A,C")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        ); // copied

        this.countAndCheck(cellStore, 2 + 1);
    }

    @Test
    public void testFillCellsWithWithColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repo = context.storeRepository();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCell cellB2 = this.cell(b2, "");

        final SpreadsheetColumnStore columnStore = repo.columns();
        final SpreadsheetColumn b = b2.column()
            .column();
        columnStore.save(b);

        final SpreadsheetColumn c = SpreadsheetSelection.parseColumn("c")
            .column();
        columnStore.save(c);

        final SpreadsheetCellStore cellStore = repo.cells();

        engine.saveCell(cellB2, context);

        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        this.fillCellsAndCheck(
            engine,
            Lists.of(cellB2),
            b2.cellRange(b2),
            c3.cellRange(c3),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3,
                            ""
                        )
                    )
                )
                .setColumns(
                    Sets.of(c)
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        ); // copied

        this.countAndCheck(cellStore, 1 + 1);
    }

    @Test
    public void testFillCellsWithWithRows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetStoreRepository repo = context.storeRepository();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCell cellB2 = this.cell(b2, "");

        final SpreadsheetRowStore rowStore = repo.rows();
        final SpreadsheetRow row2 = b2.row()
            .row();
        rowStore.save(row2);

        final SpreadsheetRow row3 = SpreadsheetSelection.parseRow("3")
            .row();
        rowStore.save(row3);

        final SpreadsheetCellStore cellStore = repo.cells();

        engine.saveCell(cellB2, context);

        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        this.fillCellsAndCheck(
            engine,
            Lists.of(cellB2),
            b2.cellRange(b2),
            c3.cellRange(c3),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            c3,
                            ""
                        )
                    )
                )
                .setRows(
                    Sets.of(row3)
                ).setColumnWidths(
                    columnWidths("C")
                ).setRowHeights(
                    rowHeights("3")
                ).setColumnCount(
                    OptionalInt.of(3)
                ).setRowCount(
                    OptionalInt.of(3)
                )
        ); // copied

        this.countAndCheck(cellStore, 1 + 1);
    }

    // filterCells......................................................................................................

    @Test
    public void testFilterCells() {
        final SpreadsheetCell a1 = SpreadsheetSelection.A1
            .setFormula(
                SpreadsheetFormula.EMPTY.setText("true")
            );
        final SpreadsheetCell b2 = SpreadsheetSelection.A1
            .setFormula(
                SpreadsheetFormula.EMPTY.setText("false")
            );

        final String functionName = "TestQuery";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FUNCTIONS,
            SpreadsheetExpressionFunctions.parseAliasSet(functionName)
        ).set(
            SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS,
            SpreadsheetExpressionFunctions.EMPTY_ALIAS_SET
        ).set(
            SpreadsheetMetadataPropertyName.QUERY_FUNCTIONS,
            SpreadsheetExpressionFunctions.parseAliasSet(functionName)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    ExpressionFunctionProviders.basic(
                        Url.parseAbsolute("https://example.com/functions"),
                        SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY,
                        Sets.of(
                            new FakeExpressionFunction<>() {

                                @Override
                                public Object apply(final List<Object> parameters,
                                                    final SpreadsheetExpressionEvaluationContext context) {
                                    return Boolean.parseBoolean(
                                        context.spreadsheetCell()
                                            .map(c -> c.formula().text())
                                            .orElse(null)
                                    );
                                }

                                @Override
                                public Class<Object> returnType() {
                                    return Object.class;
                                }

                                @Override
                                public List<ExpressionFunctionParameter<?>> parameters(int count) {
                                    return NO_PARAMETERS;
                                }

                                @Override
                                public Optional<ExpressionFunctionName> name() {
                                    return Optional.of(
                                        SpreadsheetExpressionFunctions.name(functionName)
                                    );
                                }
                            }
                        )
                    ),
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        this.filterCellsAndCheck(
            this.createSpreadsheetEngine(),
            Sets.of(
                a1,
                b2
            ),
            SpreadsheetValueType.ANY,
            Expression.call(
                Expression.namedFunction(
                    SpreadsheetExpressionFunctions.name(functionName)
                ),
                Expression.NO_CHILDREN
            ),
            context,
            a1
        );
    }

    // queryCells.......................................................................................................

    @Test
    public void testQueryCellsIncludesForwardReferencedCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a1 = SpreadsheetSelection.parseCell("A1");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("B2");

        engine.saveCells(
            Sets.of(
                this.cell(a1, "=1+B2"),
                this.cell(b2, "=999")
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.ALL_CELLS,
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            10, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        this.formatCell(a1, "=1+B2", 1000),
                        this.formatCell(b2, "=999", 999)
                    )
                ).setReferences(
                    references("B2=A1")
                ).setColumnWidths(columnWidths("A,B"))
                .setRowHeights(rowHeights("1,2"))
                .setColumnCount(OptionalInt.of(2))
                .setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testQueryCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("a3");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("b3");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetCellReference a4 = SpreadsheetSelection.parseCell("a4");
        final SpreadsheetCellReference b4 = SpreadsheetSelection.parseCell("b4");
        final SpreadsheetCellReference c4 = SpreadsheetSelection.parseCell("c4");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                SpreadsheetSelection.parseCell("B1")
                    .setFormula(
                        SpreadsheetFormula.EMPTY.setText("=-999")
                    ),
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                ),
                a3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=4")
                ),
                b3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=5")
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=6")
                ),
                a4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=7")
                ),
                b4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=8")
                ),
                c4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=9")
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            10, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(b2).get(),
                        saved.cell(c2).get(),
                        saved.cell(a3).get(),
                        saved.cell(b3).get(),
                        saved.cell(c3).get(),
                        saved.cell(a4).get(),
                        saved.cell(b4).get(),
                        saved.cell(c4).get()
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("2,3,4"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );
    }

    @Test
    public void testQueryCellsSkipsMissingCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:C2"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            20, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(b2).get(),
                        saved.cell(c2).get()
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("2"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testQueryCellsSkipsEmptyCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:C2"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            20, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(b2).get(),
                        saved.cell(c2).get()
                    )
                ).setColumnWidths(columnWidths("B,C"))
                .setRowHeights(rowHeights("2"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testQueryCellsWithLabels() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                )
            ),
            context
        );

        final SpreadsheetLabelMapping mapping1 = LABEL.setLabelMappingReference(a2);
        engine.saveLabel(
            mapping1,
            context
        );

        final SpreadsheetLabelName label2 = SpreadsheetSelection.labelName("Label222");
        final SpreadsheetLabelMapping mapping2 = label2.setLabelMappingReference(b2);

        engine.saveLabel(
            mapping2,
            context
        );

        final SpreadsheetLabelName label3 = SpreadsheetSelection.labelName("Label333");
        final SpreadsheetLabelMapping mapping3 = label3.setLabelMappingReference(c2);

        engine.saveLabel(
            mapping3,
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:C2"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            20, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(b2).get(),
                        saved.cell(c2).get()
                    )
                ).setLabels(
                    Sets.of(
                        mapping1,
                        mapping2,
                        mapping3
                    )
                ).setReferences(
                    Maps.of(
                        a2, Sets.of(LABEL),
                        b2, Sets.of(label2),
                        c2, Sets.of(label3)
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("2"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testFindCellsWithReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=a2+200")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=b2+3000")
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:C2"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            20, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(b2).get(),
                        saved.cell(c2).get()
                    )
                ).setReferences(
                    references("a2=b2;b2=c2")
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("2"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testQueryCellsWithLabelsAndReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=200+a2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3000+b2")
                )
            ),
            context
        );

        final SpreadsheetLabelMapping mapping1 = LABEL.setLabelMappingReference(a2);
        engine.saveLabel(
            mapping1,
            context
        );

        final SpreadsheetLabelName label2 = SpreadsheetSelection.labelName("Label222");
        final SpreadsheetLabelMapping mapping2 = label2.setLabelMappingReference(b2);

        engine.saveLabel(
            mapping2,
            context
        );

        final SpreadsheetLabelName label3 = SpreadsheetSelection.labelName("Label333");
        final SpreadsheetLabelMapping mapping3 = label3.setLabelMappingReference(c2);

        engine.saveLabel(
            mapping3,
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:C2"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            20, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(b2).get(),
                        saved.cell(c2).get()
                    )
                ).setLabels(
                    Sets.of(
                        mapping1,
                        mapping2,
                        mapping3
                    )
                ).setReferences(
                    Maps.of(
                        a2,
                        Sets.of(b2, LABEL),
                        b2,
                        Sets.of(c2, label2),
                        c2,
                        Sets.of(label3)
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("2"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testQueryCellsWithCount() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("a3");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("b3");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetCellReference a4 = SpreadsheetSelection.parseCell("a4");
        final SpreadsheetCellReference b4 = SpreadsheetSelection.parseCell("b4");
        final SpreadsheetCellReference c4 = SpreadsheetSelection.parseCell("c4");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                SpreadsheetSelection.parseCell("B1")
                    .setFormula(
                        SpreadsheetFormula.EMPTY.setText("=-999")
                    ),
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                ),
                a3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=4")
                ),
                b3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=5")
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=6")
                ),
                a4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=7")
                ),
                b4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=8")
                ),
                c4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=9")
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            3, // count
            SpreadsheetValueType.ANY,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(b2).get(),
                        saved.cell(c2).get()
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("2"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );
    }

    @Test
    public void testQueryCellsWithValueTypeFiltering() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("a3");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("b3");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetCellReference a4 = SpreadsheetSelection.parseCell("a4");
        final SpreadsheetCellReference b4 = SpreadsheetSelection.parseCell("b4");
        final SpreadsheetCellReference c4 = SpreadsheetSelection.parseCell("c4");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                SpreadsheetSelection.parseCell("B1")
                    .setFormula(
                        SpreadsheetFormula.EMPTY.setText("=-999")
                            .setValue(
                                Optional.of(999)
                            )
                    ),
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                        .setValue(
                            Optional.of(1)
                        )
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello2\"")
                        .setValue(
                            Optional.of("Hello2")
                        )
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello3\"")
                        .setValue(
                            Optional.of("Hello3")
                        )
                ),
                a3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=4")
                        .setValue(
                            Optional.of(4)
                        )
                ),
                b3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=5")
                        .setValue(
                            Optional.of(5)
                        )
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=6")
                        .setValue(
                            Optional.of(6)
                        )
                ),
                a4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=7")
                        .setValue(
                            Optional.of(7)
                        )
                ),
                b4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=8")
                        .setValue(
                            Optional.of(8)
                        )
                ),
                c4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=9")
                        .setValue(
                            Optional.of(9)
                        )
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            10, // count
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(a3).get(),
                        saved.cell(b3).get(),
                        saved.cell(c3).get(),
                        saved.cell(a4).get(),
                        saved.cell(b4).get(),
                        saved.cell(c4).get()
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("2,3,4"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );
    }

    @Test
    public void testQueryCellsWithValueTypeFilteringAndCount() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("a3");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("b3");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetCellReference a4 = SpreadsheetSelection.parseCell("a4");
        final SpreadsheetCellReference b4 = SpreadsheetSelection.parseCell("b4");
        final SpreadsheetCellReference c4 = SpreadsheetSelection.parseCell("c4");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                SpreadsheetSelection.parseCell("B1")
                    .setFormula(
                        SpreadsheetFormula.EMPTY.setText("=-999")
                            .setValue(
                                Optional.of(999)
                            )
                    ),
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                        .setValue(
                            Optional.of(1)
                        )
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello2\"")
                        .setValue(
                            Optional.of("Hello2")
                        )
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello3\"")
                        .setValue(
                            Optional.of("Hello3")
                        )
                ),
                a3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=4")
                        .setValue(
                            Optional.of(4)
                        )
                ),
                b3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=5")
                        .setValue(
                            Optional.of(5)
                        )
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=6")
                        .setValue(
                            Optional.of(6)
                        )
                ),
                a4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=7")
                        .setValue(
                            Optional.of(7)
                        )
                ),
                b4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=8")
                        .setValue(
                            Optional.of(8)
                        )
                ),
                c4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=9")
                        .setValue(
                            Optional.of(9)
                        )
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            3, //count
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a2).get(),
                        saved.cell(a3).get(),
                        saved.cell(b3).get()
                    )
                ).setColumnWidths(columnWidths("A,B"))
                .setRowHeights(rowHeights("2,3"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );
    }

    @Test
    public void testQueryCellsWithValueTypeFilteringAndCount2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("a3");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("b3");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetCellReference a4 = SpreadsheetSelection.parseCell("a4");
        final SpreadsheetCellReference b4 = SpreadsheetSelection.parseCell("b4");
        final SpreadsheetCellReference c4 = SpreadsheetSelection.parseCell("c4");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                SpreadsheetSelection.parseCell("B1")
                    .setFormula(
                        SpreadsheetFormula.EMPTY.setText("=-999")
                            .setValue(
                                Optional.of(999)
                            )
                    ),
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello1\"")
                        .setValue(
                            Optional.of("Hello1")
                        )
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello2\"")
                        .setValue(
                            Optional.of("Hello2")
                        )
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello3\"")
                        .setValue(
                            Optional.of("Hello3")
                        )
                ),
                a3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=4")
                        .setValue(
                            Optional.of(4)
                        )
                ),
                b3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=5")
                        .setValue(
                            Optional.of(5)
                        )
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=6")
                        .setValue(
                            Optional.of(6)
                        )
                ),
                a4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=7")
                        .setValue(
                            Optional.of(7)
                        )
                ),
                b4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=8")
                        .setValue(
                            Optional.of(8)
                        )
                ),
                c4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=9")
                        .setValue(
                            Optional.of(9)
                        )
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.LRTD,
            0, // offset
            3, // max
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a3).get(),
                        saved.cell(b3).get(),
                        saved.cell(c3).get()
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("3"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );
    }

    @Test
    public void testQueryCellsWithPathRlbuValueTypeFilteringAndCount2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("a3");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("b3");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetCellReference a4 = SpreadsheetSelection.parseCell("a4");
        final SpreadsheetCellReference b4 = SpreadsheetSelection.parseCell("b4");
        final SpreadsheetCellReference c4 = SpreadsheetSelection.parseCell("c4");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                ),
                a3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=4")
                ),
                b3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=5")
                        .setValue(
                            Optional.of(5)
                        )
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello6\"")
                        .setValue(
                            Optional.of("Hello6")
                        )
                ),
                a4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=7")
                        .setValue(
                            Optional.of(7)
                        )
                ),
                b4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello8\"")
                        .setValue(
                            Optional.of("Hello8")
                        )
                ),
                c4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=9")
                        .setValue(
                            Optional.of(9)
                        )
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.RLBU,
            0, // offset
            3, // count
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(c4).get(),
                        saved.cell(a4).get(),
                        saved.cell(b3).get()
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("3,4"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );
    }

    @Test
    public void testQueryCellsWithPathRlbuValueTypeFilteringOffsetAndCount() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference a2 = SpreadsheetSelection.parseCell("a2");
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c2 = SpreadsheetSelection.parseCell("c2");

        final SpreadsheetCellReference a3 = SpreadsheetSelection.parseCell("a3");
        final SpreadsheetCellReference b3 = SpreadsheetSelection.parseCell("b3");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("c3");

        final SpreadsheetCellReference a4 = SpreadsheetSelection.parseCell("a4");
        final SpreadsheetCellReference b4 = SpreadsheetSelection.parseCell("b4");
        final SpreadsheetCellReference c4 = SpreadsheetSelection.parseCell("c4");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                ),
                a3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=4")
                ),
                b3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=5")
                        .setValue(
                            Optional.of(5)
                        )
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello6\"")
                        .setValue(
                            Optional.of("Hello6")
                        )
                ),
                a4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=7")
                        .setValue(
                            Optional.of(7)
                        )
                ),
                b4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=\"Hello8\"")
                        .setValue(
                            Optional.of("Hello8")
                        )
                ),
                c4.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=9")
                        .setValue(
                            Optional.of(9)
                        )
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.RLBU,
            0, // offset
            3, // count
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(c4).get(), // 0
                        saved.cell(a4).get(), // 1
                        saved.cell(b3).get() // 2
                    )
                ).setColumnWidths(columnWidths("A,B,C"))
                .setRowHeights(rowHeights("3,4"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.RLBU,
            1, // offset
            2, // count
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a4).get(), // 1
                        saved.cell(b3).get() // 2
                    )
                ).setColumnWidths(columnWidths("A,B"))
                .setRowHeights(rowHeights("3,4"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.RLBU,
            2, // offset
            1, // count
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(b3).get() // 2
                    )
                ).setColumnWidths(columnWidths("B"))
                .setRowHeights(rowHeights("3"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A2:C4"),
            SpreadsheetCellRangeReferencePath.RLBU,
            3, // offset
            0, // count
            SpreadsheetValueType.NUMBER,
            Expression.value(true), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(4))
        );
    }

    @Test
    public void testQueryCellsWithFunction() {
        final String functionName = "TestFindFunction";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FUNCTIONS,
            SpreadsheetExpressionFunctions.parseAliasSet(functionName)
        ).set(
            SpreadsheetMetadataPropertyName.FORMULA_FUNCTIONS,
            SpreadsheetExpressionFunctions.EMPTY_ALIAS_SET
        ).set(
            SpreadsheetMetadataPropertyName.QUERY_FUNCTIONS,
            SpreadsheetExpressionFunctions.parseAliasSet(functionName)
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    ExpressionFunctionProviders.basic(
                        Url.parseAbsolute("https://example.com/functions"),
                        SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY,
                        Sets.of(
                            new FakeExpressionFunction<>() {
                                @Override
                                public Object apply(final List<Object> parameters,
                                                    final SpreadsheetExpressionEvaluationContext context) {
                                    return SpreadsheetSelection.A1.equalsIgnoreReferenceKind(
                                        context.spreadsheetCell()
                                            .map(SpreadsheetCell::reference)
                                            .orElse(null)
                                    );
                                }

                                @Override
                                public Class<Object> returnType() {
                                    return Object.class;
                                }

                                @Override
                                public List<ExpressionFunctionParameter<?>> parameters(int count) {
                                    return NO_PARAMETERS;
                                }

                                @Override
                                public Optional<ExpressionFunctionName> name() {
                                    return Optional.of(
                                        SpreadsheetExpressionFunctions.name(functionName)
                                    );
                                }
                            }
                        )
                    ),
                    SPREADSHEET_FORMATTER_PROVIDER,
                    FormHandlerProviders.fake(),
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("b2");
        final SpreadsheetCellReference c3 = SpreadsheetSelection.parseCell("C3");

        final SpreadsheetDelta saved = engine.saveCells(
            Sets.of(
                a1.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=1")
                ),
                b2.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=2")
                ),
                c3.setFormula(
                    SpreadsheetFormula.EMPTY.setText("=3")
                )
            ),
            context
        );

        this.queryCellsAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:C3"),
            SpreadsheetCellRangeReferencePath.RLBU,
            0, // offset
            3, // count
            SpreadsheetValueType.NUMBER,
            Expression.call(
                Expression.namedFunction(
                    SpreadsheetExpressionFunctions.name(functionName)
                ),
                Lists.empty() // no parameters
            ), // match everything
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                    Sets.of(
                        saved.cell(a1).get()
                    )
                ).setColumnWidths(columnWidths("A"))
                .setRowHeights(rowHeights("1"))
                .setColumnCount(OptionalInt.of(3))
                .setRowCount(OptionalInt.of(3))
        );
    }

    // findCellWithReferences...........................................................................................

    @Test
    public void testFindCellsWithReferencesWithCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=1"
        );
        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=10+a1"
        );
        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=100+a1"
        );
        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=1000+a1"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                c3,
                d4,
                this.cell(
                    "e5",
                    "=999"
                )
            ),
            context
        );

        this.findCellsWithReferenceAndCheck(
            engine,
            SpreadsheetSelection.A1,
            0, // offset
            10, // count
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        b2,
                        10 + 1
                    ),
                    this.formatCell(
                        c3,
                        100 + 1
                    ),
                    this.formatCell(
                        d4,
                        1000 + 1
                    )
                )
            )
        );
    }

    @Test
    public void testFindCellsWithReferencesWithCellAndOffsetAndCount() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=1"
        );
        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=10+a1"
        );
        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=100+a1"
        );
        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=1000+a1"
        );
        final SpreadsheetCell e5 = this.cell(
            "e5",
            "=10000+a1"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                c3,
                d4,
                e5,
                this.cell(
                    "z99",
                    "=999"
                )
            ),
            context
        );

        // b2 skipped by offset, d4= not included by count
        this.findCellsWithReferenceAndCheck(
            engine,
            SpreadsheetSelection.A1,
            1, // offset skips B2
            2, // count gathers C3,D4 stops before E5
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    // skips b2 because of offset=1, c3, d4 appear in results, e5 ignored because of count
                    this.formatCell(
                        c3,
                        100 + 1
                    ),
                    this.formatCell(
                        d4,
                        1000 + 1
                    )
                )
            )
        );
    }

    @Test
    public void testFindCellsWithReferencesWithCellRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=1"
        );
        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=10"
        );
        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=100+a1"
        );
        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=1000+b2"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                c3,
                d4,
                this.cell(
                    "e5",
                    "=999"
                )
            ),
            context
        );

        this.findCellsWithReferenceAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("A1:B2"),
            0, // offset
            3, // count
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        c3,
                        100 + 1
                    ),
                    this.formatCell(
                        d4,
                        1000 + 10
                    )
                )
            )
        );
    }

    @Test
    public void testFindCellsWithReferencesWithLabelToCellRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=1"
        );
        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=10"
        );
        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=100+a1"
        );
        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=1000+b2"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                c3,
                d4,
                this.cell(
                    "e5",
                    "=999"
                )
            ),
            context
        );

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");

        engine.saveLabel(
            label.setLabelMappingReference(SpreadsheetSelection.parseCellRange("A1:B2")),
            context
        );

        this.findCellsWithReferenceAndCheck(
            engine,
            label,
            0, // offset
            3, // count
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        c3,
                        100 + 1
                    ),
                    this.formatCell(
                        d4,
                        1000 + 10
                    )
                )
            )
        );
    }

    @Test
    public void testFindCellsWithReferencesWithCellWhereFormulaIncludesCycle() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=1+a1"
        );
        final SpreadsheetCell b2 = this.cell(
            "b2",
            "=10+a1"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                this.cell(
                    "c3",
                    "=999"
                )
            ),
            context
        );

        this.findCellsWithReferenceAndCheck(
            engine,
            SpreadsheetSelection.A1,
            0, // offset
            3, // count
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1,
                        SpreadsheetError.cycle(a1.reference())
                    ),
                    this.formatCell(
                        b2,
                        SpreadsheetError.cycle(a1.reference())
                    )
                )
            ).setReferences(
                references("a1=a1,b2")
            )
        );
    }

    // findFormulaReferences............................................................................................

    @Test
    public void testFindFormulaReferencesWheCellAbsent() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        // note the cell reference is not included in the response
        this.findFormulaReferencesAndCheck(
            engine,
            SpreadsheetSelection.A1,
            0, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(OptionalInt.of(0))
                .setRowCount(OptionalInt.of(0))
        );
    }

    @Test
    public void testFindFormulaReferencesWhenWithoutFormulaReferences() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "=111"
        );

        engine.saveCells(
            Sets.of(a1),
            context
        );

        // note the cell reference is not included in the response
        this.findFormulaReferencesAndCheck(
            engine,
            a1.reference(),
            0, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(OptionalInt.of(1))
                .setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testFindFormulaReferencesWithFormulaIncludingLabel() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        // points to cell
        final SpreadsheetLabelMapping mappingLabel123 = LABEL.setLabelMappingReference(
            SpreadsheetSelection.parseCell("B2")
        );

        engine.saveLabel(
            mappingLabel123,
            context
        );

        final SpreadsheetCell a1 = this.cell(
            "a1",
            "=" + LABEL
        );

        engine.saveCells(
            Sets.of(a1),
            context
        );

        this.findFormulaReferencesAndCheck(
            engine,
            SpreadsheetSelection.A1,
            0, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(OptionalInt.of(1))
                .setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testFindFormulaReferencesWithCellFormulaWithLabel() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        // points to cell
        final SpreadsheetLabelMapping mappingLabel123 = LABEL.setLabelMappingReference(SpreadsheetSelection.A1);

        engine.saveLabel(
            mappingLabel123,
            context
        );

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "=111"
        );

        engine.saveCells(
            Sets.of(
                a1
            ),
            context
        );

        this.findFormulaReferencesAndCheck(
            engine,
            SpreadsheetSelection.A1,
            0, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(OptionalInt.of(1))
                .setRowCount(OptionalInt.of(1))
        );
    }

    @Test
    public void testFindFormulaReferencesWithCellHasCellAndLabelTarget() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        // points to cell
        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=B2+111"
        );

        final SpreadsheetCell b2Cell = this.cell(
            "B2",
            "=222"
        );

        engine.saveCells(
            Sets.of(
                a1Cell,
                b2Cell
            ),
            context
        );

        final SpreadsheetLabelMapping b2Mapping = SpreadsheetSelection.labelName("B2LABEL")
            .setLabelMappingReference(
                b2Cell.reference()
            );

        engine.saveLabel(
            b2Mapping,
            context
        );

        this.findFormulaReferencesAndCheck(
            engine,
            b2Cell.reference(),
            0, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "A1",
                        "=B2+111",
                        222 + 111
                    )
                )
            ).setLabels(
                Sets.of(b2Mapping)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testFindFormulaReferencesWithoutReferences() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=111"
        );
        final SpreadsheetCell b2Cell = this.cell(
            "B2",
            "=222+A1"
        );

        engine.saveCells(
            Sets.of(
                a1Cell,
                b2Cell
            ),
            context
        );

        final SpreadsheetLabelMapping a1Mapping = SpreadsheetSelection.labelName("A1LABEL")
            .setLabelMappingReference(SpreadsheetSelection.A1);

        engine.saveLabel(
            a1Mapping,
            context
        );

        // because the SpreadsheetCellReferenceSet.parse were not moved the result should have no SpreadsheetCellReferenceSet.parse.
        this.findFormulaReferencesAndCheck(
            engine,
            b2Cell.reference(),
            0, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(OptionalInt.of(2))
                .setRowCount(OptionalInt.of(2))
        );
    }

    @Test
    public void testFindFormulaReferencesWithManyFormulaCellReferences() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "=111"
        );
        final SpreadsheetCell b2 = this.cell(
            "B2",
            "=222+A1"
        );
        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=333+A1"
        );
        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=444+A1"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                c3,
                d4
            ),
            context
        );

        this.findFormulaReferencesAndCheck(
            engine,
            SpreadsheetSelection.A1,
            0, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "B2",
                        "=222+A1",
                        222 + 111
                    ),
                    this.formatCell(
                        "C3",
                        "=333+A1",
                        333 + 111
                    ),
                    this.formatCell(
                        "D4",
                        "=444+A1",
                        444 + 111
                    )
                )
            ).setColumnWidths(
                columnWidths("B,C,D")
            ).setRowHeights(
                rowHeights("2,3,4")
            ).setColumnCount(
                OptionalInt.of(4)
            ).setRowCount(
                OptionalInt.of(4)
            )
        );
    }

    @Test
    public void testFindFormulaReferencesWithManyFormulaCellReferencesAndOffset() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "=111"
        );
        final SpreadsheetCell b2 = this.cell(
            "B2",
            "=222+A1"
        );
        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=333+A1"
        );
        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=444+A1"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                c3,
                d4
            ),
            context
        );

        this.findFormulaReferencesAndCheck(
            engine,
            SpreadsheetSelection.A1,
            1, // offset
            100, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "C3",
                        "=333+A1",
                        333 + 111
                    ),
                    this.formatCell(
                        "D4",
                        "=444+A1",
                        444 + 111
                    )
                )
            ).setColumnWidths(
                columnWidths("C,D")
            ).setRowHeights(
                rowHeights("3,4")
            ).setColumnCount(
                OptionalInt.of(4)
            ).setRowCount(
                OptionalInt.of(4)
            )
        );
    }

    @Test
    public void testFindFormulaReferencesWithManyFormulaCellReferencesAndOffsetAndCount() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "=111"
        );
        final SpreadsheetCell b2 = this.cell(
            "B2",
            "=222+A1"
        );
        final SpreadsheetCell c3 = this.cell(
            "c3",
            "=333+A1"
        );
        final SpreadsheetCell d4 = this.cell(
            "d4",
            "=444+A1"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2,
                c3,
                d4
            ),
            context
        );

        this.findFormulaReferencesAndCheck(
            engine,
            SpreadsheetSelection.A1,
            1, // offset
            1, // count
            SpreadsheetDeltaProperties.ALL,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "C3",
                        "=333+A1",
                        333 + 111
                    )
                )
            ).setColumnWidths(
                columnWidths("C")
            ).setRowHeights(
                rowHeights("3")
            ).setColumnCount(
                OptionalInt.of(4)
            ).setRowCount(
                OptionalInt.of(4)
            )
        );
    }

    // sortCells........................................................................................................

    @Test
    public void testSortCellsInvalidComparatorFails() {
        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> this.createSpreadsheetEngine()
                .sortCells(
                    SpreadsheetSelection.A1.toCellRange(),
                    SpreadsheetColumnOrRowSpreadsheetComparatorNamesList.parse("A=day-of-month,unknown1,unknown2"),
                    SpreadsheetDeltaProperties.ALL,
                    new FakeSpreadsheetEngineContext() {

                        @Override
                        public SpreadsheetEngineContext setSpreadsheetMetadataMode(final SpreadsheetMetadataMode mode) {
                            return this;
                        }

                        @Override
                        public SpreadsheetStoreRepository storeRepository() {
                            return SpreadsheetStoreRepositories.treeMap(SpreadsheetMetadataStores.fake());
                        }

                        @Override
                        public Optional<SpreadsheetMetadata> spreadsheetMetadata() {
                            return Optional.of(METADATA);
                        }

                        @Override
                        public ProviderContext providerContext() {
                            return PROVIDER_CONTEXT;
                        }

                        @Override
                        public <C extends ConverterContext> Converter<C> converter(final ConverterName name,
                                                                                   final List<?> value,
                                                                                   final ProviderContext context) {
                            return SPREADSHEET_PROVIDER.converter(
                                name,
                                value,
                                context
                            );
                        }

                        @Override
                        public SpreadsheetComparator<?> spreadsheetComparator(final SpreadsheetComparatorName name,
                                                                              final List<?> values,
                                                                              final ProviderContext context) {
                            return SPREADSHEET_PROVIDER.spreadsheetComparator(
                                name,
                                values,
                                context
                            );
                        }

                        @Override
                        public SpreadsheetExpressionEvaluationContext spreadsheetExpressionEvaluationContext(final Optional<SpreadsheetCell> cell,
                                                                                                             final SpreadsheetExpressionReferenceLoader loader) {
                            return SpreadsheetExpressionEvaluationContexts.fake();
                        }

                        @Override
                        public Optional<StoragePath> currentWorkingDirectory() {
                            return NO_CURRENT_WORKING_DIRECTORY;
                        }

                        @Override
                        public Indentation indentation() {
                            return SpreadsheetEngineBasicTest.INDENTATION;
                        }

                        @Override
                        public LineEnding lineEnding() {
                            return SpreadsheetEngineBasicTest.LINE_ENDING;
                        }

                        @Override
                        public Locale locale() {
                            return SpreadsheetEngineBasicTest.LOCALE;
                        }
                    }
                )
        );

        // day-of-month is available others are absent
        this.getMessageAndCheck(
            thrown,
            "Unknown comparator unknown1"
        );
    }

    @Test
    public void testSortCellsWithColumnsNothingChanged() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1 = this.cell(
            "A1",
            "'1a"
        );
        final SpreadsheetCell b2 = this.cell(
            "B2",
            "'2b"
        );

        engine.saveCells(
            Sets.of(
                a1,
                b2
            ),
            context
        );

        // because the SpreadsheetCellReferenceSet.parse were not moved the result should have no SpreadsheetCellReferenceSet.parse.
        this.sortCellsAndCheck(
            engine,
            "A1:B2", // cell-range
            "A=text", // comparators
            SpreadsheetDeltaProperties.ALL, // delta-properties
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testSortCellsWithColumnsRowsSwapped() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveCells(
            Sets.of(
                this.cell(
                    "A1",
                    "'BBB"
                ),
                this.cell(
                    "A2",
                    "'AAA"
                )
            ),
            context
        );

        this.sortCellsAndCheck(
            engine,
            "A1:B2", // cell-range
            "A=text", // comparators
            SpreadsheetDeltaProperties.ALL, // delta-properties
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "A1",
                        "'AAA",
                        "AAA"
                    ),
                    this.formatCell(
                        "A2",
                        "'BBB",
                        "BBB"
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testSortCellsWithRowsColumnsSwapped() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveCells(
            Sets.of(
                this.cell(
                    "A1",
                    "'BBB"
                ),
                this.cell(
                    "B1",
                    "'AAA"
                )
            ),
            context
        );

        this.sortCellsAndCheck(
            engine,
            "A1:B2", // cell-range
            "1=text", // comparators
            SpreadsheetDeltaProperties.ALL, // delta-properties
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "A1",
                        "'AAA",
                        "AAA"
                    ),
                    this.formatCell(
                        "B1",
                        "'BBB",
                        "BBB"
                    )
                )
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    @Test
    public void testSortCellsWithColumnsRowsSwappedIncludesSortedCellReferences() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveCells(
            Sets.of(
                this.cell(
                    "A1",
                    "'BBB"
                ),
                this.cell(
                    "B1",
                    "=A1"
                ),
                this.cell(
                    "A2",
                    "'AAA"
                ),
                this.cell(
                    "B2",
                    "=A2"
                )
            ),
            context
        );

        this.sortCellsAndCheck(
            engine,
            "A1:B2", // cell-range
            "A=text", // comparators
            SpreadsheetDeltaProperties.ALL, // delta-properties
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "A1",
                        "'AAA",
                        "AAA"
                    ),
                    this.formatCell(
                        "B1",
                        "=A1",
                        "AAA"
                    ),
                    this.formatCell(
                        "A2",
                        "'BBB",
                        "BBB"
                    ),
                    this.formatCell(
                        "B2",
                        "=A2",
                        "BBB"
                    )
                )
            ).setReferences(
                references("A1=B1;A2=B2")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testSortCellsWithColumnsRowsSwappedReferencedByCellsOutsideSortRange() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveCells(
            Sets.of(
                this.cell(
                    "A1",
                    "'BBB"
                ),
                this.cell(
                    "A2",
                    "'AAA"
                ),
                this.cell(
                    "B1",
                    "=A1"
                ),
                this.cell(
                    "B2",
                    "=A2"
                )
            ),
            context
        );

        this.sortCellsAndCheck(
            engine,
            "A1:A2", // cell-range
            "A=text", // comparators
            SpreadsheetDeltaProperties.ALL, // delta-properties
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "A1",
                        "'AAA",
                        "AAA"
                    ),
                    this.formatCell(
                        "A2",
                        "'BBB",
                        "BBB"
                    ),
                    this.formatCell(
                        "B1",
                        "=A1",
                        "AAA"
                    ),
                    this.formatCell(
                        "B2",
                        "=A2",
                        "BBB"
                    )
                )
            ).setReferences(
                references("A1=B1;A2=B2")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testSortCellsWithColumnsRowsSwappedLabelNotUpdated() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveCells(
            Sets.of(
                this.cell(
                    "A1",
                    "'BBB"
                ),
                this.cell(
                    "A2",
                    "'AAA"
                )
            ),
            context
        );

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");
        engine.saveLabel(
            label.setLabelMappingReference(SpreadsheetSelection.A1),
            context
        );

        this.sortCellsAndCheck(
            engine,
            "A1:B2", // cell-range
            "A=text", // comparators
            SpreadsheetDeltaProperties.ALL, // delta-properties
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        "A1",
                        "'AAA",
                        "AAA"
                    ),
                    this.formatCell(
                        "A2",
                        "'BBB",
                        "BBB"
                    )
                )
            ).setLabels(
                Sets.of(
                    label.setLabelMappingReference(SpreadsheetSelection.A1)
                )
            ).setReferences(
                references("A1=Label123")
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    //  loadLabel.......................................................................................................

    @Test
    public void testLoadLabelWithUnknownLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("LABELB2");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.parseCell("B2")
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.loadLabelAndCheck(
            engine,
            SpreadsheetSelection.labelName("UnknownLabel"),
            this.createContext(),
            SpreadsheetDelta.EMPTY.setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testLoadLabelWithCellReferences() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=1+B2LABEL"
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        SpreadsheetError.referenceNotFound(b2Label)
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "B2",
            "=10"
        );
        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        b2Cell,
                        10
                    )
                )
            ).setColumnWidths(
                columnWidths("B")
            ).setRowHeights(
                rowHeights("2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        final SpreadsheetLabelMapping b2Mapping = b2Label.setLabelMappingReference(
            SpreadsheetSelection.parseCell("B2")
        );

        this.saveLabelAndCheck(
            engine,
            b2Mapping,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1 + 10
                    ),
                    this.formatCell(
                        b2Cell,
                        10
                    )
                )
            ).setLabels(
                Sets.of(b2Mapping)
            ).setReferences(
                references("B2=B2LABEL")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        this.loadLabelAndCheck(
            engine,
            b2Label,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        b2Cell,
                        10
                    )
                )
            ).setLabels(
                Sets.of(b2Mapping)
            ).setReferences(
                references("B2=B2LABEL")
            ).setColumnWidths(
                columnWidths("B")
            ).setRowHeights(
                rowHeights("2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    //  saveLabel.......................................................................................................

    @Test
    public void testSaveLabelWithMissingCellReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            SpreadsheetSelection.labelName("LABELA1"),
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.loadLabelAndCheck(
            context.storeRepository().labels(),
            mapping.label(),
            mapping
        );
    }

    @Test
    public void testSaveLabelWithMissingLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            SpreadsheetSelection.labelName("LABELA1"),
            SpreadsheetSelection.labelName("UnknownLabel2")
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.loadLabelAndCheck(
            context.storeRepository().labels(),
            mapping.label(),
            mapping
        );
    }

    @Test
    public void testSaveLabelWithMissingLabelTwice() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            SpreadsheetSelection.labelName("LABELA1"),
            SpreadsheetSelection.labelName("UnknownLabel2")
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.loadLabelAndCheck(
            context.storeRepository().labels(),
            mapping.label(),
            mapping
        );
    }

    @Test
    public void testSaveLabelAndUnrelatedSaveCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("LABELA1");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.saveCellAndCheck(
            engine,
            this.formatCell(
                "B2",
                "=222"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "B2",
                            "=222",
                            222
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveLabelAndSaveCellForLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("LABELA1");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.saveCellAndCheck(
            engine,
            this.formatCell(
                "A1",
                "=111"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=111",
                            111
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setReferences(
                    references("A1=LABELA1")
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.findCellsWithReferenceAndCheck(
            context.storeRepository()
                .cellReferences(),
            SpreadsheetSelection.A1
        );
    }

    @Test
    public void testSaveLabelAndSaveCellSaveSecondCellToLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName a1Label = SpreadsheetSelection.labelName("A1LABEL");
        final SpreadsheetLabelMapping a1Mapping = a1Label.setLabelMappingReference(
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            a1Mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(a1Mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.saveCellAndCheck(
            engine,
            this.formatCell(
                "A1",
                "=111"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=111",
                            111
                        )
                    )
                ).setLabels(
                    Sets.of(a1Mapping)
                ).setReferences(
                    references("A1=A1LABEL")
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.saveCellAndCheck(
            engine,
            this.formatCell(
                "B2",
                "=A1LABEL"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "B2",
                            "=A1LABEL",
                            111
                        )
                    )
                ).setLabels(
                    Sets.of(a1Mapping)
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveLabelWithCycleFails() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label1 = SpreadsheetSelection.labelName("Label111");
        final SpreadsheetLabelName label2 = SpreadsheetSelection.labelName("Label222");

        final SpreadsheetLabelMapping mapping1 = label1.setLabelMappingReference(label2);
        final SpreadsheetLabelMapping mapping2 = label2.setLabelMappingReference(label1);

        engine.saveLabel(
            mapping1,
            context
        );

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.saveLabel(
                mapping2,
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Cycle detected for \"Label222\" -> \"Label111\" -> \"Label222\""
        );

        // mapping2 should not have been saved
        this.countAndCheck(
            context.storeRepository()
                .labels(),
            1
        );

        this.loadLabelAndCheck(
            engine,
            label2,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testSaveLabelMissingRefreshesCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("B2");
        final SpreadsheetLabelMapping mapping = SpreadsheetSelection.labelName("B2LABEL")
            .setLabelMappingReference(b2);

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnWidths(Maps.empty()
            ).setRowHeights(Maps.empty()
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        final SpreadsheetCell a1Cell = this.cell(
            "a1",
            "=1+B2LABEL"
        );
        final SpreadsheetCell a1CellFormatted = this.formatCell(
            a1Cell,
            1
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    a1CellFormatted
                )
            ).setLabels(
                Sets.of(mapping)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetStoreRepository repository = context.storeRepository();
        final SpreadsheetCellStore cellStore = repository.cells();
        final SpreadsheetLabelStore labelStore = repository.labels();
        final SpreadsheetCellReferencesStore cellReferenceStore = repository.cellReferences();
        final SpreadsheetLabelReferencesStore labelReferencesStore = repository.labelReferences();

        this.loadCellStoreAndCheck(
            cellStore,
            a1CellFormatted
        );
        this.loadLabelStoreAndCheck(
            labelStore,
            mapping
        );
        this.loadReferencesAndCheck(
            cellReferenceStore,
            SpreadsheetSelection.A1
        );
        this.loadReferencesAndCheck(
            cellReferenceStore,
            b2
        );
        this.loadReferencesAndCheck(
            labelReferencesStore,
            LABEL
        );
    }

    @Test
    public void testSaveLabelWithExistingCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.saveCellAndCheck(
            engine,
            this.cell(
                "A1",
                "=123"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=123",
                            123
                        )
                    )
                ).setColumnWidths(
                    COLUMN_A_WIDTH
                ).setRowHeights(
                    ROW_1_HEIGHT
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("LABELA1");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=123",
                            123
                        )
                    )
                ).setColumnWidths(
                    COLUMN_A_WIDTH
                ).setRowHeights(
                    ROW_1_HEIGHT
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                ).setLabels(
                    Sets.of(mapping)
                )
        );
    }

    @Test
    public void testSaveLabelRefreshesCell2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping b2Mapping = SpreadsheetLabelMapping.with(
            b2Label,
            SpreadsheetSelection.parseCell("B2")
        );

        final SpreadsheetRow row1 = SpreadsheetSelection.parseRow("1")
            .row();
        engine.saveRow(row1, context);

        final SpreadsheetRow row2 = SpreadsheetSelection.parseRow("2")
            .row();
        engine.saveRow(row2, context);

        final SpreadsheetRow row3 = SpreadsheetSelection.parseRow("3")
            .row();
        engine.saveRow(row3, context);

        engine.saveCell(
            this.cell(
                "A1",
                "=" + b2Label + "+1"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                "B2",
                "=99"
            ),
            context
        );

        this.saveLabelAndCheck(
            engine,
            b2Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=B2LABEL+1",
                            99 + 1
                        ),
                        this.formatCell(
                            "B2",
                            "=99",
                            99
                        )
                    )
                ).setReferences(
                    references("B2=B2LABEL")
                ).setRows(
                    Sets.of(
                        row1,
                        row2
                    )
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                ).setLabels(
                    Sets.of(b2Mapping)
                )
        );
    }

    @Test
    public void testSaveLabelAfterSaveCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=1"
        );
        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1
                    )
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final SpreadsheetLabelName a1Label = SpreadsheetSelection.labelName("A1LABEL");
        final SpreadsheetLabelMapping a1Mapping = a1Label.setLabelMappingReference(
            a1Cell.reference()
        );

        this.saveLabelAndCheck(
            engine,
            a1Mapping,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        1
                    )
                )
            ).setLabels(
                Sets.of(a1Mapping)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    @Test
    public void testSaveLabelTwiceSameCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.saveCellAndCheck(
            engine,
            this.cell(
                "A1",
                "=111"
            ),
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=111",
                            111
                        )
                    )
                ).setColumnWidths(
                    COLUMN_A_WIDTH
                ).setRowHeights(
                    ROW_1_HEIGHT
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetLabelName a1Label1 = SpreadsheetSelection.labelName("A1LABEL1");
        final SpreadsheetLabelMapping a1Mapping1 = a1Label1.setLabelMappingReference(
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            a1Mapping1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=111",
                            111
                        )
                    )
                ).setColumnWidths(
                    COLUMN_A_WIDTH
                ).setRowHeights(
                    ROW_1_HEIGHT
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                ).setLabels(
                    Sets.of(a1Mapping1)
                )
        );

        final SpreadsheetLabelName a1Label2 = SpreadsheetSelection.labelName("A1LABEL2");
        final SpreadsheetLabelMapping a1Mapping2 = a1Label2.setLabelMappingReference(
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            a1Mapping2,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=111",
                            111
                        )
                    )
                ).setColumnWidths(
                    COLUMN_A_WIDTH
                ).setRowHeights(
                    ROW_1_HEIGHT
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                ).setLabels(
                    Sets.of(
                        a1Mapping1,
                        a1Mapping2
                    )
                )
        );
    }

    @Test
    public void testSaveLabelSaveCellSaveCellWithLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            SpreadsheetSelection.labelName("A1LABEL"),
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        final SpreadsheetCell a1 = this.cell(
            "$A$1",
            "=10"
        );

        this.saveCellAndCheck(
            engine,
            a1,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1,
                            10
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setReferences(references("A1=A1LABEL")
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2 = this.cell(
            "$B$2",
            "=5+A1LABEL"
        );

        this.saveCellAndCheck(
            engine,
            b2,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2,
                            5 + 10
                        )
                    )
                ).setLabels(
                    Sets.of(mapping)
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    @Test
    public void testSaveLabelWithReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = this.cell(
            "$A$1",
            "=10"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            10
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "$B$2",
            "=5+A1LABEL"
        );

        final SpreadsheetLabelName a1Label = SpreadsheetSelection.labelName("A1LABEL");

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            SpreadsheetError.referenceNotFound(a1Label)
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        final SpreadsheetLabelMapping a1Mapping = SpreadsheetLabelMapping.with(
            a1Label,
            SpreadsheetSelection.A1
        );

        this.saveLabelAndCheck(
            engine,
            a1Mapping,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(
                        a1Cell,
                        10
                    ),
                    this.formatCell(
                        b2Cell,
                        10 + 5
                    )
                )
            ).setLabels(
                Sets.of(a1Mapping)
            ).setReferences(
                references("A1=A1LABEL")
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testSaveLabelRefreshesCell3() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping b2Mapping = SpreadsheetLabelMapping.with(
            b2Label,
            SpreadsheetSelection.parseCell("B2")
        );

        final SpreadsheetCell a1Cell = this.cell(
            "A1",
            "=" + b2Label + "+1"
        );

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            SpreadsheetError.referenceNotFound(b2Label)
                        )
                    )
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        final SpreadsheetCell b2Cell = this.cell(
            "B2",
            "=99"
        );

        this.saveCellAndCheck(
            engine,
            b2Cell,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            b2Cell,
                            99
                        )
                    )
                ).setColumnWidths(
                    columnWidths("B")
                ).setRowHeights(
                    rowHeights("2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.saveLabelAndCheck(
            engine,
            b2Mapping,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            a1Cell,
                            99 + 1
                        ),
                        this.formatCell(
                            b2Cell,
                            99
                        )
                    )
                ).setReferences(
                    references("B2=B2LABEL")
                ).setLabels(
                    Sets.of(b2Mapping)
                ).setColumnWidths(
                    columnWidths("A,B")
                ).setRowHeights(
                    rowHeights("1,2")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );
    }

    //  loadLabels......................................................................................................

    @Test
    public void testLoadLabels() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label1 = SpreadsheetSelection.labelName("LABEL111");
        final SpreadsheetLabelMapping mapping1 = SpreadsheetLabelMapping.with(
            label1,
            SpreadsheetSelection.A1
        );

        engine.saveLabel(
            mapping1,
            context
        );

        final SpreadsheetLabelName label2 = SpreadsheetSelection.labelName("LABEL222");
        final SpreadsheetLabelMapping mapping2 = SpreadsheetLabelMapping.with(
            label2,
            SpreadsheetSelection.A1
        );

        engine.saveLabel(
            mapping2,
            context
        );

        final SpreadsheetLabelName label3 = SpreadsheetSelection.labelName("LABEL333");
        final SpreadsheetLabelMapping mapping3 = SpreadsheetLabelMapping.with(
            label3,
            SpreadsheetSelection.parseCell("c3")
        );

        engine.saveLabel(
            mapping3,
            context
        );

        final SpreadsheetLabelName label4 = SpreadsheetSelection.labelName("LABEL444");
        final SpreadsheetLabelMapping mapping4 = SpreadsheetLabelMapping.with(
            label4,
            SpreadsheetSelection.parseCell("d4")
        );

        engine.saveLabel(
            mapping4,
            context
        );

        this.loadLabelsAndCheck(
            engine,
            0, // offset
            4, // count
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(
                    mapping1,
                    mapping2,
                    mapping3,
                    mapping4
                )
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testLoadLabelsWithOffsetAndCount() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label1 = SpreadsheetSelection.labelName("LABEL111");
        final SpreadsheetLabelMapping mapping1 = SpreadsheetLabelMapping.with(
            label1,
            SpreadsheetSelection.A1
        );

        engine.saveLabel(
            mapping1,
            context
        );

        final SpreadsheetLabelName label2 = SpreadsheetSelection.labelName("LABEL222");
        final SpreadsheetLabelMapping mapping2 = SpreadsheetLabelMapping.with(
            label2,
            SpreadsheetSelection.A1
        );

        engine.saveLabel(
            mapping2,
            context
        );

        final SpreadsheetLabelName label3 = SpreadsheetSelection.labelName("LABEL333");
        final SpreadsheetLabelMapping mapping3 = SpreadsheetLabelMapping.with(
            label3,
            SpreadsheetSelection.parseCell("c3")
        );

        engine.saveLabel(
            mapping3,
            context
        );

        final SpreadsheetLabelName label4 = SpreadsheetSelection.labelName("LABEL444");
        final SpreadsheetLabelMapping mapping4 = SpreadsheetLabelMapping.with(
            label4,
            SpreadsheetSelection.parseCell("d4")
        );

        engine.saveLabel(
            mapping4,
            context
        );

        this.loadLabelsAndCheck(
            engine,
            1, // offset
            2, // count
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(
                    // mapping1 offset=1 skips,
                    mapping2,
                    mapping3
                    //mapping4 // skipped because of count=2
                )
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    //  deleteLabel.......................................................................................................

    @Test
    public void testDeleteLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.parseCell("B2")
        );

        this.saveLabelAndCheck(
            engine,
            mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        this.deleteLabelAndCheck(
            engine,
            label,
            context
        );

        this.loadLabelAndCheck(
            context.storeRepository()
                .labels(),
            label
        );
    }

    @Test
    public void testDeleteLabelRefreshesCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping b2Mapping = SpreadsheetLabelMapping.with(
            b2Label,
            SpreadsheetSelection.parseCell("B2")
        );

        engine.saveCell(
            this.cell(
                "A1",
                "=B2LABEL+1"
            ),
            context
        );

        engine.saveLabel(
            b2Mapping,
            context
        );

        // should refresh A1 because it mentions B2LABEL
        this.deleteLabelAndCheck(
            engine,
            b2Label,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=B2LABEL+1",
                            SpreadsheetError.selectionNotFound(b2Label)
                        )
                    )
                ).setDeletedLabels(
                    Sets.of(b2Label)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(1)
                ).setRowCount(
                    OptionalInt.of(1)
                )
        );

        this.loadLabelAndCheck(
            context.storeRepository()
                .labels(),
            b2Label
        );
    }

    @Test
    public void testDeleteLabelRefreshesCell2() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName b2Label = SpreadsheetSelection.labelName("B2LABEL");
        final SpreadsheetLabelMapping b2Mapping = SpreadsheetLabelMapping.with(
            b2Label,
            SpreadsheetSelection.parseCell("B2")
        );

        engine.saveCell(
            this.cell(
                "A1",
                "=B2LABEL+1"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                "B2",
                "=99"
            ),
            context
        );

        engine.saveLabel(
            b2Mapping,
            context
        );

        // should refresh A1 because it mentions B2LABEL
        this.deleteLabelAndCheck(
            engine,
            b2Label,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=B2LABEL+1",
                            SpreadsheetError.selectionNotFound(b2Label)
                        )
                    )
                ).setDeletedLabels(
                    Sets.of(b2Label)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.loadLabelAndCheck(
            context.storeRepository()
                .labels(),
            b2Label
        );
    }

    @Test
    public void testDeleteLabelRefreshesCellAndColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("LABEL123");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.parseCell("B2")
        );

        final SpreadsheetColumn a = SpreadsheetSelection.parseColumn("A")
            .column();
        engine.saveColumn(a, context);

        final SpreadsheetColumn b = SpreadsheetSelection.parseColumn("B")
            .column();
        engine.saveColumn(b, context);

        engine.saveCell(
            this.cell(
                "A1",
                "=" + label + "+1"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                "B2",
                "=99"
            ),
            context
        );

        engine.saveLabel(mapping, context);

        this.deleteLabelAndCheck(
            engine,
            label,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=" + label + "+1",
                            SpreadsheetError.selectionNotFound(label)
                        )
                    )
                ).setDeletedLabels(
                    Sets.of(label)
                ).setColumns(
                    Sets.of(a)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.loadLabelAndCheck(
            context.storeRepository()
                .labels(),
            label
        );
    }

    @Test
    public void testDeleteLabelRefreshesCellAndRows() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("LABEL123");
        final SpreadsheetLabelMapping mapping = SpreadsheetLabelMapping.with(
            label,
            SpreadsheetSelection.parseCell("B2")
        );

        final SpreadsheetRow row1 = SpreadsheetSelection.parseRow("1")
            .row();
        engine.saveRow(
            row1,
            context
        );

        final SpreadsheetRow row2 = SpreadsheetSelection.parseRow("2")
            .row();
        engine.saveRow(
            row2,
            context
        );

        engine.saveCell(
            this.cell(
                "A1",
                "=" + label + "+1"
            ),
            context
        );
        engine.saveCell(
            this.cell(
                "B2",
                "=99"
            ),
            context
        );

        engine.saveLabel(mapping, context);

        this.deleteLabelAndCheck(
            engine,
            label,
            context,
            SpreadsheetDelta.EMPTY
                .setCells(
                    Sets.of(
                        this.formatCell(
                            "A1",
                            "=" + label + "+1",
                            SpreadsheetError.selectionNotFound(label)
                        )
                    )
                ).setDeletedLabels(
                    Sets.of(label)
                ).setRows(
                    Sets.of(row1)
                ).setColumnWidths(
                    columnWidths("A")
                ).setRowHeights(
                    rowHeights("1")
                ).setColumnCount(
                    OptionalInt.of(2)
                ).setRowCount(
                    OptionalInt.of(2)
                )
        );

        this.loadLabelAndCheck(
            context.storeRepository()
                .labels(),
            label
        );
    }

    // findLabelsByName.................................................................................................

    @Test
    public void testFindLabelsByName() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveLabel(
            SpreadsheetSelection.labelName("Label1")
                .setLabelMappingReference(SpreadsheetSelection.A1),
            context
        );

        engine.saveLabel(
            SpreadsheetSelection.labelName("Label2")
                .setLabelMappingReference(
                    SpreadsheetSelection.parseCell("B2")
                ),
            context
        );

        final SpreadsheetLabelMapping mapping3 = SpreadsheetSelection.labelName("DifferentLabel3")
            .setLabelMappingReference(
                SpreadsheetSelection.parseCell("C3")
            );
        engine.saveLabel(
            mapping3,
            context
        );

        final SpreadsheetLabelMapping mapping4 = SpreadsheetSelection.labelName("DifferentLabel4")
            .setLabelMappingReference(
                SpreadsheetSelection.parseCell("D4")
            );

        engine.saveLabel(
            mapping4,
            context
        );

        final SpreadsheetLabelMapping mapping5 = SpreadsheetSelection.labelName("DifferentLabel5")
            .setLabelMappingReference(
                SpreadsheetSelection.parseCell("E5")
            );

        engine.saveLabel(
            mapping5,
            context
        );

        final SpreadsheetLabelMapping mapping6 = SpreadsheetSelection.labelName("DifferentLabel6")
            .setLabelMappingReference(
                SpreadsheetSelection.parseCell("F6")
            );

        engine.saveLabel(
            mapping6,
            context
        );

        this.findLabelsByNameAndCheck(
            engine,
            "Different",
            1, // offset skips DifferentLabel3
            2, // count doesnt reach mapping6 DifferentLabel6/F6
            context,
            mapping4,
            mapping5
        );
    }

    // findLabelsWithReferenceWithNullReference.........................................................................

    @Test
    public void testFindLabelsWithReference() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveLabel(
            SpreadsheetSelection.labelName("Label1")
                .setLabelMappingReference(SpreadsheetSelection.A1),
            context
        );

        engine.saveLabel(
            SpreadsheetSelection.labelName("Label2")
                .setLabelMappingReference(
                    SpreadsheetSelection.parseCell("B2")
                ),
            context
        );

        final SpreadsheetLabelMapping mapping3 = SpreadsheetSelection.labelName("Label3")
            .setLabelMappingReference(
                SpreadsheetSelection.parseCell("C3")
            );
        engine.saveLabel(
            mapping3,
            context
        );

        engine.saveLabel(
            SpreadsheetSelection.labelName("Label4")
                .setLabelMappingReference(
                    SpreadsheetSelection.parseCell("D4")
                ),
            context
        );

        engine.saveLabel(
            SpreadsheetSelection.labelName("Label5")
                .setLabelMappingReference(
                    SpreadsheetSelection.parseCellRange("E5:F6")
                ),
            context
        );

        this.findLabelsWithReferenceAndCheck(
            engine,
            SpreadsheetSelection.parseCellRange("B2:E5"),
            1, // offset skips mapping 2
            1, // count
            context,
            mapping3
        );
    }

    // columnWidth, rowHeight...........................................................................................

    @Test
    public void testColumnWidth() {
        final SpreadsheetColumnReference column = SpreadsheetSelection.parseColumn("Z");
        final double expected = 150.5;

        this.columnWidthAndCheck2(
            column,
            METADATA,
            expected,
            expected
        );
    }

    @Test
    public void testColumnWidthDefaults() {
        final SpreadsheetColumnReference column = SpreadsheetSelection.parseColumn("Z");
        final double expected = 150.5;

        this.columnWidthAndCheck2(
            column,
            METADATA.set(
                SpreadsheetMetadataPropertyName.STYLE,
                METADATA.getOrFail(SpreadsheetMetadataPropertyName.STYLE)
                    .set(
                        TextStylePropertyName.WIDTH,
                        Length.pixel(expected)
                    )
            ),
            0,
            expected);
    }

    private void columnWidthAndCheck2(final SpreadsheetColumnReference column,
                                      final SpreadsheetMetadata metadata,
                                      final double maxColumnWidth,
                                      final double expected) {
        this.columnWidthAndCheck(
            this.createSpreadsheetEngine(),
            column,
            this.createContext(
                metadata,
                new FakeSpreadsheetCellStore() {
                    @Override
                    public double maxColumnWidth(final SpreadsheetColumnReference c) {
                        checkEquals(column, c);
                        return maxColumnWidth;
                    }
                }),
            expected
        );
    }

    // rowHeight........................................................................................................

    @Test
    public void testRowHeight() {
        this.rowHeightAndCheck2(
            SpreadsheetSelection.parseRow("987"),
            METADATA,
            150.5
        );
    }

    @Test
    public void testRowHeightDefaults() {
        final SpreadsheetRowReference row = SpreadsheetSelection.parseRow("987");
        final double expected = 150.5;

        this.rowHeightAndCheck2(
            row,
            METADATA.set(
                SpreadsheetMetadataPropertyName.STYLE,
                METADATA.getOrFail(SpreadsheetMetadataPropertyName.STYLE)
                    .set(
                        TextStylePropertyName.HEIGHT,
                        Length.pixel(expected)
                    )
            ),
            expected
        );
    }

    private void rowHeightAndCheck2(final SpreadsheetRowReference row,
                                    final SpreadsheetMetadata metadata,
                                    final double expected) {
        this.rowHeightAndCheck(
            this.createSpreadsheetEngine(),
            row,
            this.createContext(
                metadata,
                new FakeSpreadsheetCellStore() {
                    @Override
                    public double maxRowHeight(final SpreadsheetRowReference c) {
                        checkEquals(row, c);
                        return expected;
                    }
                }),
            expected
        );
    }

    // columnCount.... .................................................................................................

    @Test
    public void testColumnCount() {
        final SpreadsheetCellStore cellStore = SpreadsheetCellStores.treeMap();

        final SpreadsheetEngineContext context = this.createContext(
            cellStore
        );

        cellStore.save(
            SpreadsheetSelection.parseCell("B99")
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello")
                )
        );

        this.columnCountAndCheck(
            this.createSpreadsheetEngine(),
            context,
            2
        );
    }

    // rowCount.... .................................................................................................

    @Test
    public void testRowCount() {
        final SpreadsheetCellStore cellStore = SpreadsheetCellStores.treeMap();

        final SpreadsheetEngineContext context = this.createContext(
            cellStore
        );

        cellStore.save(
            SpreadsheetSelection.parseCell("B99")
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello")
                )
        );

        this.rowCountAndCheck(
            this.createSpreadsheetEngine(),
            context,
            99
        );
    }

    // allColumnWidths .................................................................................................

    @Test
    public void testAllColumnWidths() {
        final SpreadsheetCellStore cellStore = SpreadsheetCellStores.treeMap();

        final SpreadsheetEngineContext context = this.createContext(
            METADATA.set(
                SpreadsheetMetadataPropertyName.STYLE,
                TextStyle.EMPTY.set(
                    TextStylePropertyName.WIDTH,
                    Length.pixel(COLUMN_WIDTH)
                )
            ),
            cellStore
        );

        final SpreadsheetStoreRepository repo = context.storeRepository();

        repo.columns()
            .saveColumns(
                Sets.of(
                    SpreadsheetColumn.with(
                        SpreadsheetSelection.parseColumn("A")
                    ).setHidden(true),
                    SpreadsheetColumn.with(
                        SpreadsheetSelection.parseColumn("B")
                    ).setHidden(false)
                )
            );

        final double aWidth = 100;

        cellStore.save(
            SpreadsheetSelection.A1
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'HiddenColumn")
                ).setStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.WIDTH,
                        Length.pixel(aWidth)
                    )
                )
        );

        final double cWidth = 300;
        cellStore.save(
            SpreadsheetSelection.parseCell("C3")
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello")
                ).setStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.WIDTH,
                        Length.pixel(cWidth)
                    )
                )
        );
        cellStore.save(
            SpreadsheetSelection.parseCell("D4")
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello2")
                )
        );
    }

    // allRowHeights ...................................................................................................

    @Test
    public void testAllRowHeights() {
        final SpreadsheetCellStore cellStore = SpreadsheetCellStores.treeMap();

        final SpreadsheetEngineContext context = this.createContext(
            METADATA.set(
                SpreadsheetMetadataPropertyName.STYLE,
                TextStyle.EMPTY.set(
                    TextStylePropertyName.HEIGHT,
                    Length.pixel(ROW_HEIGHT)
                )
            ),
            cellStore
        );

        final SpreadsheetStoreRepository repo = context.storeRepository();

        repo.rows()
            .saveRows(
                Sets.of(
                    SpreadsheetRow.with(
                        SpreadsheetSelection.parseRow("1")
                    ).setHidden(true),
                    SpreadsheetRow.with(
                        SpreadsheetSelection.parseRow("2")
                    ).setHidden(false)
                )
            );

        final double aHeight = 100;

        cellStore.save(
            SpreadsheetSelection.A1
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'HiddenRow")
                ).setStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.HEIGHT,
                        Length.pixel(aHeight)
                    )
                )
        );

        final double cHeight = 300;
        cellStore.save(
            SpreadsheetSelection.parseCell("C3")
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello")
                ).setStyle(
                    TextStyle.EMPTY.set(
                        TextStylePropertyName.HEIGHT,
                        Length.pixel(cHeight)
                    )
                )
        );
        cellStore.save(
            SpreadsheetSelection.parseCell("D4")
                .setFormula(
                    SpreadsheetFormula.EMPTY.setText("'Hello2")
                )
        );
    }

    // widths top left .................................................................................................

    @Test
    public void testWindowWithLeftMostHome() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH,
            ROW_HEIGHT,
            "A1"
        );
    }

    @Test
    public void testWindowWithLeftMostHome2() {
        this.windowAndCheck(
            "A1",
            3 * COLUMN_WIDTH,
            ROW_HEIGHT,
            "A1:C1"
        );
    }

    @Test
    public void testWindowWithLeftMostHome3() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH - 1,
            ROW_HEIGHT,
            "A1"
        );
    }

    @Test
    public void testWindowWithLeftMostHome4() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH + 1,
            ROW_HEIGHT,
            "A1:B1"
        );
    }

    @Test
    public void testWindowWithLeftMostHome5() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 4 - 1,
            ROW_HEIGHT,
            "A1:D1"
        );
    }

    @Test
    public void testWindowWithLeftMostHome6() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 4 + 1,
            ROW_HEIGHT,
            "A1:E1"
        );
    }

    @Test
    public void testWindowWithCenterHome1() {
        this.windowAndCheck(
            "M1",
            COLUMN_WIDTH,
            ROW_HEIGHT,
            "M1"
        );
    }

    @Test
    public void testWindowWithCenterHome2() {
        this.windowAndCheck(
            "M1",
            3 * COLUMN_WIDTH,
            ROW_HEIGHT,
            "M1:O1"
        );
    }

    @Test
    public void testWindowWithCenterHome3() {
        this.windowAndCheck(
            "M1",
            COLUMN_WIDTH - 1,
            ROW_HEIGHT,
            "M1"
        );
    }

    @Test
    public void testWindowWithCenterHome4() {
        this.windowAndCheck(
            "M1",
            COLUMN_WIDTH + 1,
            ROW_HEIGHT,
            "M1:N1"
        );
    }

    @Test
    public void testWindowWithCenterHome5() {
        this.windowAndCheck(
            "M1",
            COLUMN_WIDTH * 4 - 1,
            ROW_HEIGHT,
            "M1:P1"
        );
    }

    @Test
    public void testWindowWithCenterHome6() {
        this.windowAndCheck(
            "M1",
            COLUMN_WIDTH * 4 + 1,
            ROW_HEIGHT,
            "M1:Q1"
        );
    }

    // widths top right .................................................................................................

    @Test
    public void testWindowWithRightMostHome() {
        this.windowAndCheck(
            "XFD1",
            COLUMN_WIDTH,
            ROW_HEIGHT,
            "XFD1"
        );
    }

    @Test
    public void testWindowWithRightMostHome2() {
        this.windowAndCheck(
            "XFD1",
            3 * COLUMN_WIDTH,
            ROW_HEIGHT,
            "XFB1:XFD1"
        );
    }

    @Test
    public void testWindowWithRightMostHome3() {
        this.windowAndCheck(
            "XFD1",
            COLUMN_WIDTH - 1,
            ROW_HEIGHT,
            "XFD1"
        );
    }

    @Test
    public void testWindowWithRightMostHome4() {
        this.windowAndCheck(
            "XFD1",
            COLUMN_WIDTH + 1,
            ROW_HEIGHT,
            "XFC1:XFD1"
        );
    }

    @Test
    public void testWindowWithRightMostHome5() {
        this.windowAndCheck(
            "XFD1",
            COLUMN_WIDTH * 4 - 1,
            ROW_HEIGHT,
            "XFA1:XFD1"
        );
    }

    @Test
    public void testWindowWithRightMostHome6() {
        this.windowAndCheck(
            "XFD1",
            COLUMN_WIDTH * 4 + 1,
            ROW_HEIGHT,
            "XEZ1:XFD1"
        );
    }

    // heights top left .................................................................................................

    @Test
    public void testWindowWithTopMostHome1() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH,
            ROW_HEIGHT,
            "A1"
        );
    }

    @Test
    public void testWindowWithTopMostHome2() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH,
            3 * ROW_HEIGHT,
            "A1:A3"
        );
    }

    @Test
    public void testWindowWithTopMostHome3() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH,
            ROW_HEIGHT - 1,
            "A1"
        );
    }

    @Test
    public void testWindowWithTopMostHome4() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH,
            ROW_HEIGHT + 1,
            "A1:A2"
        );
    }

    @Test
    public void testWindowWithTopMostHome5() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH,
            ROW_HEIGHT * 4 - 1,
            "A1:A4"
        );
    }

    @Test
    public void testWindowWithTopMostHome6() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH,
            ROW_HEIGHT * 4 + 1,
            "A1:A5"
        );
    }

    @Test
    public void testWindowWithMiddleHome1() {
        this.windowAndCheck(
            "A10",
            COLUMN_WIDTH,
            ROW_HEIGHT,
            "A10"
        );
    }

    @Test
    public void testWindowWithMiddleHome2() {
        this.windowAndCheck(
            "A10",
            COLUMN_WIDTH,
            3 * ROW_HEIGHT,
            "A10:A12"
        );
    }

    @Test
    public void testWindowWithMiddleHome3() {
        this.windowAndCheck(
            "A10",
            COLUMN_WIDTH,
            ROW_HEIGHT - 1,
            "A10"
        );
    }

    @Test
    public void testWindowWithMiddleHome4() {
        this.windowAndCheck(
            "A10",
            COLUMN_WIDTH,
            ROW_HEIGHT + 1,
            "A10:A11"
        );
    }

    @Test
    public void testWindowWithMiddleHome5() {
        this.windowAndCheck(
            "A10",
            COLUMN_WIDTH,
            ROW_HEIGHT * 4 - 1,
            "A10:A13"
        );
    }

    @Test
    public void testWindowWithMiddleHome6() {
        this.windowAndCheck(
            "A10",
            COLUMN_WIDTH,
            ROW_HEIGHT * 4 + 1,
            "A10:A14"
        );
    }

    // heights top right ...............................................................................................

    @Test
    public void testWindowWithBottomMostHome() {
        this.windowAndCheck(
            "A1048576",
            COLUMN_WIDTH,
            ROW_HEIGHT,
            "A1048576"
        );
    }

    @Test
    public void testWindowWithBottomMostHome2() {
        this.windowAndCheck(
            "A1048576",
            COLUMN_WIDTH,
            3 * ROW_HEIGHT,
            "A1048574:A1048576"
        );
    }

    @Test
    public void testWindowWithBottomMostHome3() {
        this.windowAndCheck(
            "A1048576",
            COLUMN_WIDTH,
            ROW_HEIGHT - 1,
            "A1048576"
        );
    }

    @Test
    public void testWindowWithBottomMostHome4() {
        this.windowAndCheck(
            "A1048576",
            COLUMN_WIDTH,
            ROW_HEIGHT + 1,
            "A1048575:A1048576"
        );
    }

    @Test
    public void testWindowWithBottomMostHome5() {
        this.windowAndCheck(
            "A1048576",
            COLUMN_WIDTH,
            ROW_HEIGHT * 4 - 1,
            "A1048573:A1048576"
        );
    }

    @Test
    public void testWindowWithBottomMostHome6() {
        this.windowAndCheck(
            "A1048576",
            COLUMN_WIDTH,
            ROW_HEIGHT * 4 + 1,
            "A1048572:A1048576"
        );
    }

    // window with selection within.....................................................................................

    @Test
    public void testWindowWithSelectionCellWithin() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("B2"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellWithin2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("C3"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellWithin3() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("D4"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionColumnWithin() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("B"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionColumnWithin2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("B"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionColumnWithin3() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("C"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionRowWithin() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseRow("2"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionRowWithin2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseRow("3"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionRowWithin3() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseRow("4"),
            "B2:D4"
        );
    }

    // window Selection Outside..........................................................................................

    @Test
    public void testWindowWithSelectionCellOutsideLeft() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("A2"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideLeft2() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("A3"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideRight() {
        // B2:D4 -> 1
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("E2"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideRight2() {
        // B2:D4 -> 2
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("F2"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideTop() {
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("B1"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideTop2() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("C1"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideBottom() {
        // B2:D4 -> 1
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("B5"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideBottom2() {
        // B2:D4 -> 2
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("B6"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideTopLeft() {
        // C3:E5
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("A2"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionCellOutsideBottomRight() {
        // C3:E5
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("G6"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionColumnOutsideLeft() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("A"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionColumnOutsideLeft2() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("A"),
            "C3:E5"////"A3:C5"
        );
    }

    @Test
    public void testWindowWithSelectionColumnOutsideRight() {
        // B2:D4 -> 1
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("E"),
            "B2:D4"////"C2:E4"
        );
    }

    @Test
    public void testWindowWithSelectionColumnOutsideRight2() {
        // B2:D4 -> 2
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("F"),
            "B2:D4"////"D2:F4"
        );
    }

    @Test
    public void testWindowWithSelectionRowOutsideTop() {
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseRow("1"),
            "B2:D4"////"B1:D3"
        );
    }

    @Test
    public void testWindowWithSelectionRowOutsideTop2() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseRow("1"),
            "C3:E5"////"C1:E3"
        );
    }

    @Test
    public void testWindowWithSelectionRowOutsideBottom() {
        // B2:D4 -> 1
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseRow("5"),
            "B2:D4"////"B3:D5"
        );
    }

    @Test
    public void testWindowWithSelectionRowOutsideBottom2() {
        // B2:D4 -> 2
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseRow("6"),
            "B2:D4"////"B4:D6"
        );
    }

    @Test
    public void testWindowWithSelectionColumnRangeOutsideLeft() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumnRange("A:B"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionColumnRangeOutsideLeft2() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumnRange("A:B"),
            "D4:F6"
        );
    }

    @Test
    public void testWindowWithSelectionColumnRangeOutsideRight() {
        // B2:D4 -> 1
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumnRange("E:F"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionColumnRangeOutsideRight2() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumnRange("F:G"),
            "C3:E5"
        );
    }


    @Test
    public void testWindowWithSelectionCellRangeOutsideLeft() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("A1"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideLeft2() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("A1:B2"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideRight() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("E2"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideRight2() {
        // B2:D4 -> 2
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("E5:F6"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideTop() {
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("B1"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideTop2() {
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("C1:C2"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideBottom() {
        // B2:D4 -> 1
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("B5"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideBottom2() {
        // B2:D4 -> 2
        // BCD:234
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("B6:C7"),
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideTopLeft() {
        // C3:E5
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("A1:A2"),
            "C3:E5"
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeOutsideBottomRight() {
        // C3:E5
        this.windowAndCheck(
            "C3",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("G6:H7"),
            "C3:E5"
        );
    }

    // testWindowSelection forces pan...................................................................................

    @Test
    public void testWindowWithSelectionCellInsideTopLeft() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.A1,
            "A1:C3"
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideTopLeft2() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.A1,
            "A1:C3"
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideTopRight() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("C1"),
            "A1:C3"
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideOutsideTopRight() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("C1"),
            "B1:D3" // scroll right by 1
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideOutsideTopRight2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("D2"),
            "C2:E4" // scroll right by 1
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideBottomLeft() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("A3"),
            "A1:C3"
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideBottomLeft2() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("A3"),
            "A1:C3"
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideBottomRight() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCell("C3"),
            "A1:C3"
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideOutsideBottomRight() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseCell("C3"),
            "A2:C4" // scroll down by 1
        );
    }

    @Test
    public void testWindowWithSelectionCellInsideOutsideBottomRight2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseCell("D4"),
            "B3:D5" // scroll down by 1
        );
    }

    @Test
    public void testWindowWithSelectionColumnInsideOutsideRight() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("C"),
            "B1:D3" // scroll right by 1
        );
    }

    @Test
    public void testWindowWithSelectionColumnInsideOutsideRight2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumn("D"),
            "C2:E4" // scroll right by 1
        );
    }

    @Test
    public void testWindowWithSelectionRowInsideOutsideBottom() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseRow("3"),
            "A2:C4" // scroll down by 1
        );
    }

    @Test
    public void testWindowWithSelectionRowInsideOutsideBottom2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseRow("4"),
            "B3:D5" // scroll down by 1
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeInsideOutsideTopRight() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("A1:C3")
                .setAnchor(SpreadsheetViewportAnchor.TOP_LEFT),
            "B1:D3" // forced to scroll right 1
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeInsideOutsideTopRight2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseCellRange("B2:D4")
                .setAnchor(SpreadsheetViewportAnchor.TOP_LEFT),
            "C2:E4" // forced to scroll right 1
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeInsideOutsideBottomRight() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseCellRange("A1:C3")
                .setAnchor(SpreadsheetViewportAnchor.TOP_LEFT),
            "A2:C4" // forced to scroll down 1
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeInsideOutsideBottomRight2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseCellRange("B2:D4")
                .setAnchor(SpreadsheetViewportAnchor.TOP_LEFT),
            "B3:D5" // forced to scroll down 1
        );
    }

    @Test
    public void testWindowWithSelectionCellRangeInsideOutsideBottomRigh3() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseCellRange("B2:D4")
                .setAnchor(SpreadsheetViewportAnchor.TOP_LEFT),
            "C3:E5" // forced to scroll right 1 and down 1
        );
    }

    @Test
    public void testWindowWithSelectionColumnRangeInsideOutside() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumnRange("A:C")
                .setAnchor(SpreadsheetViewportAnchor.LEFT),
            "B1:D3" // forced to scroll right 1
        );
    }

    @Test
    public void testWindowWithSelectionColumnRangeInsideOutside2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3 - 1,
            ROW_HEIGHT * 3,
            SpreadsheetSelection.parseColumnRange("A:D")
                .setAnchor(SpreadsheetViewportAnchor.LEFT),
            "C2:E4" // forced to scroll right 1
        );
    }

    @Test
    public void testWindowWithSelectionRowRangeInsideOutside() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseRowRange("1:3")
                .setAnchor(SpreadsheetViewportAnchor.TOP),
            "A2:C4" // forced to scroll down 1
        );
    }

    @Test
    public void testWindowWithSelectionRowRangeInsideOutside2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3 - 1,
            SpreadsheetSelection.parseRowRange("1:4")
                .setAnchor(SpreadsheetViewportAnchor.TOP),
            "B3:D5" // forced to scroll down 1
        );
    }

    // window column/row hidden.........................................................................................

    @Test
    public void testWindowWithColumnHidden() {
        final SpreadsheetViewportRectangle viewportRectangle = SpreadsheetViewportRectangle.with(
            SpreadsheetSelection.A1,
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 2
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.windowAndCheck(
            engine,
            SpreadsheetViewport.with(viewportRectangle),
            context,
            "A1:D2"
        );

        final SpreadsheetColumnStore columnStore = context.storeRepository()
            .columns();

        columnStore.save(
            SpreadsheetSelection.parseColumn("A")
                .column()
                .setHidden(true)
        );

        columnStore.save(
            SpreadsheetSelection.parseColumn("B")
                .column()
                .setHidden(true)
        );

        this.windowAndCheck(
            engine,
            SpreadsheetViewport.with(viewportRectangle),
            context,
            "A1:F2"
        );
    }

    @Test
    public void testWindowWithRowHidden() {
        final SpreadsheetViewportRectangle viewportRectangle = SpreadsheetViewportRectangle.with(
            SpreadsheetSelection.A1,
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 2
        );

        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.windowAndCheck(
            engine,
            SpreadsheetViewport.with(viewportRectangle),
            context,
            "A1:D2"
        );

        final SpreadsheetRowStore rowStore = context.storeRepository()
            .rows();

        rowStore.save(
            SpreadsheetSelection.parseRow("1")
                .row()
                .setHidden(true)
        );

        rowStore.save(
            SpreadsheetSelection.parseRow("2")
                .row()
                .setHidden(true)
        );

        this.windowAndCheck(
            engine,
            SpreadsheetViewport.with(viewportRectangle),
            context,
            "A1:D4"
        );
    }

    // window helpers...................................................................................................

    private void windowAndCheck(final String home,
                                final double width,
                                final double height,
                                final String expected) {
        this.windowAndCheck(
            home,
            width,
            height,
            SpreadsheetEngine.NO_SELECTION,
            expected
        );
    }

    private void windowAndCheck(final String home,
                                final double width,
                                final double height,
                                final SpreadsheetSelection selection,
                                final String expected) {
        this.windowAndCheck(
            home,
            width,
            height,
            Optional.of(selection),
            expected
        );
    }

    private void windowAndCheck(final String home,
                                final double width,
                                final double height,
                                final Optional<SpreadsheetSelection> selection,
                                final String expected) {
        this.windowAndCheck2(
            home,
            width,
            height,
            selection.map(SpreadsheetSelection::setDefaultAnchor),
            expected
        );
    }

    private void windowAndCheck(final String home,
                                final double width,
                                final double height,
                                final AnchoredSpreadsheetSelection anchoredSpreadsheetSelection,
                                final String expected) {
        this.windowAndCheck2(
            home,
            width,
            height,
            Optional.of(anchoredSpreadsheetSelection),
            expected
        );
    }

    private void windowAndCheck2(final String home,
                                 final double width,
                                 final double height,
                                 final Optional<AnchoredSpreadsheetSelection> anchoredSpreadsheetSelection,
                                 final String expected) {
        this.windowAndCheck(
            this.createSpreadsheetEngine(),
            SpreadsheetViewport.with(
                SpreadsheetSelection.parseCell(home)
                    .viewportRectangle(
                        width,
                        height
                    )
            ).setAnchoredSelection(
                anchoredSpreadsheetSelection
            ),
            this.createContext(),
            expected
        );
    }

    // window with frozen columns / rows.................................................................................

    @Test
    public void testWindowWithIgnoreFrozenColumnsFrozenRows() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 3,
            0, // frozenColumns
            0, // frozenRows
            SpreadsheetEngine.NO_SELECTION,
            "A1:D3"
        );
    }

    @Test
    public void testWindowWithIgnoreFrozenColumnsFrozenRows2() {
        this.windowAndCheck(
            "B2",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 3,
            0, // frozenColumns
            0, // frozenRows
            SpreadsheetEngine.NO_SELECTION,
            "B2:E4"
        );
    }

    // window with frozen columns / rows.................................................................................

    @Test
    public void testWindowWithFrozenColumnsFrozenRows() {
        this.windowAndCheck(
            "Z99",
            COLUMN_WIDTH * 2,
            ROW_HEIGHT * 2,
            2, // frozenColumns
            2, // frozenRows
            "A1:B2"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRows2() {
        this.windowAndCheck(
            "Z99",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            3, // frozenColumns
            3, // frozenRows
            "A1:C3"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsOnly() {
        this.windowAndCheck(
            "Z99",
            COLUMN_WIDTH * 2,
            ROW_HEIGHT * 2,
            9, // frozenColumns
            9, // frozenRows
            "A1:B2"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsOnly2() {
        this.windowAndCheck(
            "Z99",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            9, // frozenColumns
            9, // frozenRows
            "A1:C3"
        );
    }

    // A1
    // A2
    // A3
    @Test
    public void testWindowWithFrozenColumnsOnlyInvalidOverlappingHome() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 1,
            ROW_HEIGHT * 3,
            1, // frozenColumns
            0, // frozenRows
            "A1:A3"
        );
    }

    // A1
    // A2
    // A3
    @Test
    public void testWindowWithFrozenColumnsOnly() {
        this.windowAndCheck(
            "B1",
            COLUMN_WIDTH * 1,
            ROW_HEIGHT * 3,
            1, // frozenColumns
            0, // frozenRows
            "A1:A3"
        );
    }

    // A1 B1
    // A2 B2
    // A3 B3
    @Test
    public void testWindowWithFrozenColumnsOnly2() {
        this.windowAndCheck(
            "B1",
            COLUMN_WIDTH * 2,
            ROW_HEIGHT * 3,
            2, // frozenColumns
            0, // frozenRows
            "A1:B3"
        );
    }

    // A1 B1 C1
    // A2 B2 C2
    // A3 B3 C3
    @Test
    public void testWindowWithFrozenColumnsOnly3() {
        this.windowAndCheck(
            "B1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            3, // frozenColumns
            0, // frozenRows
            "A1:C3"
        );
    }

    // A1 B1 C1
    // A2 B2 C2
    // A3 B3 C3
    @Test
    public void testWindowWithFrozenColumnsOnly4() {
        this.windowAndCheck(
            "B1",
            COLUMN_WIDTH * 3,
            ROW_HEIGHT * 3,
            99, // frozenColumns
            0, // frozenRows
            "A1:C3"
        );
    }

    // A1  b1 c1 d1
    // A2  b2 c2 d2
    // A3  b3 c3 d3
    @Test
    public void testWindowWithFrozenColumns() {
        this.windowAndCheck(
            "B1",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 3,
            1, // frozenColumns
            0, // frozenRows
            "A1:A3,B1:D3"
        );
    }

    // A1 B1  c1 d1
    // A2 B2  c2 d2
    // A3 B3  c3 d3
    @Test
    public void testWindowWithFrozenColumns2() {
        this.windowAndCheck(
            "c1",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 3,
            2, // frozenColumns
            0, // frozenRows
            "A1:B3,C1:D3"
        );
    }

    // A1 B1  f1 g1
    // A2 B2  f2 g2
    // A3 B3  f3 g3
    @Test
    public void testWindowWithFrozenColumnsNonFrozenGap() {
        this.windowAndCheck(
            "f1",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 3,
            2, // frozenColumns
            0, // frozenRows
            "A1:B3,F1:G3"
        );
    }

    // A1 B1 C1 D1
    @Test
    public void testWindowWithFrozenRowsOnlyInvalidOverlappingHome() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 1,
            0, // frozenColumns
            1, // frozenRows
            "A1:D1"
        );
    }

    // A1 B1 C1 D1
    @Test
    public void testWindowWithFrozenRowsOnly() {
        this.windowAndCheck(
            "A2",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 1,
            0, // frozenColumns
            1, // frozenRows
            "A1:D1"
        );
    }

    // A1 B1 C1 D1
    // A2 B2 C2 D2
    @Test
    public void testWindowWithFrozenRowsOnly2() {
        this.windowAndCheck(
            "A2",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 2,
            0, // frozenColumns
            2, // frozenRows
            "A1:D2"
        );
    }

    // A1 B1 C1 D1
    // A2 B2 C2 D2
    @Test
    public void testWindowWithFrozenRowsOnly3() {
        this.windowAndCheck(
            "A2",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 2,
            0, // frozenColumns
            99, // frozenRows
            "A1:D2"
        );
    }

    // A1 B1 C1 D1
    //
    // a2 b2 c2 d2
    // a3 b3 c3 d3
    @Test
    public void testWindowWithFrozenRows() {
        this.windowAndCheck(
            "A2",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 3,
            0, // frozenColumns
            1, // frozenRows
            "A1:D1,A2:D3"
        );
    }


    // A1 B1 C1 D1
    // A2 B2 C2 D2
    //
    // a3 b3 c3 d3
    @Test
    public void testWindowWithFrozenRows2() {
        this.windowAndCheck(
            "a3",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 3,
            0, // frozenColumns
            2, // frozenRows
            "A1:D2,A3:D3"
        );
    }


    // A1 B1 C1 D1
    // A2 B2 C2 D2
    //
    // a3 b3 c3 d3
    // a4 b4 c4 d4
    // a5 b5 c5 d5
    @Test
    public void testWindowWithFrozenRowsNonFrozenGap() {
        this.windowAndCheck(
            "a3",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 5,
            0, // frozenColumns
            2, // frozenRows
            "A1:D2,A3:D5"
        );
    }

    // A1 B1 C1 D1
    // A2 B2 C2 D2
    //
    // a6 b6 c6 d6
    // a7 b7 c7 d7
    // a8 b8 c8 d8
    @Test
    public void testWindowWithFrozenRowsNonFrozenGap2() {
        this.windowAndCheck(
            "a6",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 5,
            0, // frozenColumns
            2, // frozenRows
            "A1:D2,A6:D8"
        );
    }

    // A1 B1 C1 D1
    // A2 B2 C2 D2
    //
    // a3 b3 c3 d3
    // a4 b4 c4 d4
    // a5 b5 c5 d5
    @Test
    public void testWindowWithOnlyFrozenRowsInvalidHome() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 5,
            0, // frozenColumns
            2, // frozenRows
            "A1:D2,A3:D5"
        );
    }

    // A1   B1 C1 D1
    //
    // A2   b2 c2 d2
    // A3   b3 c3 d3
    // A4   b4 c4 d4
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozen() {
        this.windowAndCheck(
            "b2",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4,
            1, // frozenColumns
            1, // frozenRows
            "A1,B1:D1,A2:A4,B2:D4"
        );
    }

    // A1   B1 C1 D1
    // A2   B2 C2 D2
    //
    // A3   b3 c3 d3
    // A4   b4 c4 d4
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozen2() {
        this.windowAndCheck(
            "b3",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4,
            1, // frozenColumns
            2, // frozenRows
            "A1:A2,B1:D2,A3:A4,B3:D4"
        );
    }

    // A1 B1   C1 D1
    //
    // A2 B2   c2 d2
    // A3 B3   c3 d3
    // A4 B4   c4 d4
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozen3() {
        this.windowAndCheck(
            "c2",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4,
            2, // frozenColumns
            1, // frozenRows
            "A1:B1,C1:D1,A2:B4,C2:D4"
        );
    }

    // A1 B1   C1 D1
    // A2 B2   c2 d2
    //
    // A3 B3   c3 d3
    // A4 B4   c4 d4
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozen4() {
        this.windowAndCheck(
            "c3",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4,
            2, // frozenColumns
            2, // frozenRows
            "A1:B2,C1:D2,A3:B4,C3:D4"
        );
    }

    // A1 B1   C1 D1
    // A2 B2   c2 d2
    //
    // A3 B3   c3 d3
    // A4 B4   c4 d4
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenInvalidHome() {
        this.windowAndCheck(
            "A1",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4,
            2, // frozenColumns
            2, // frozenRows
            "A1:B2,C1:D2,A3:B4,C3:D4"
        );
    }

    // A1 B1   C1 D1
    // A2 B2   C2 D2
    // A3 B3   C3 D3
    //
    // A8 B8   c8 d8

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenGap() {
        this.windowAndCheck(
            "c8",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4,
            2, // frozenColumns
            3, // frozenRows
            "A1:B3,C1:D3,A8:B8,C8:D8"
        );
    }

    // A1 B1   C1 D1
    // A2 B2   C2 D2
    // A3 B3   C3 D3
    //
    // A8 B8   c8 d8
    // A9 B9   c9 d9

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenGap2() {
        this.windowAndCheck(
            "c8",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 5,
            2, // frozenColumns
            3, // frozenRows
            "A1:B3,C1:D3,A8:B9,C8:D9"
        );
    }


    private void windowAndCheck(final String home,
                                final double width,
                                final double height,
                                final int frozenColumns,
                                final int frozenRows,
                                final String expected) {
        this.windowAndCheck(
            home,
            width,
            height,
            frozenColumns,
            frozenRows,
            SpreadsheetEngine.NO_SELECTION,
            expected
        );
    }

    // window selection .................................................................................................

    // A1 B1 C1   D1 E1
    // A2 B2 C2   D2 E2
    // A3 B3 C3   D3 E3
    //
    // A4 B4 C4   D4 E4
    // A5 B5 C5   D5 E5
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenFrozenColumn() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseColumn("A"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenNonFrozenColumn() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseColumn("D"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenFrozenRow() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseRow("1"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenNonFrozenRow() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseRow("4"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenFrozenCell() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.A1,
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenNonFrozenCell() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseCell("D4"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenNonFrozenCell2() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseCell("E5"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    // window selection pan.............................................................................................

    // A1 B1 C1   D1 E1
    // A2 B2 C2   D2 E2
    // A3 B3 C3   D3 E3
    //
    // A4 B4 C4   D4 E4 F4
    // A5 B5 C5   D5 E5

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenPanNonFrozenCell() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseCell("F4"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenPanNonFrozenCell2() {
        this.windowAndCheck(
            "D4",
            COLUMN_WIDTH * 5,
            ROW_HEIGHT * 5,
            3, // frozenColumns
            3, // frozenRows
            SpreadsheetSelection.parseCell("G4"),
            "A1:C3,D1:E3,A4:C5,D4:E5"
        );
    }

    // A1 B1   C1  D1 E1
    // A2 B2   C2  D2 E2
    //
    // A3 B3   C3  D3 E3
    //
    // A4 B4   C4  D4 E4
    // A5 B5   C5  D5 E5
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenPanNonFrozenCellPartialWidth() {
        this.windowAndCheck(
            "C4",
            COLUMN_WIDTH * 4 - 2,
            ROW_HEIGHT * 4,
            2, // frozenColumns
            2, // frozenRows
            SpreadsheetSelection.parseCell("D4"),
            "A1:B2,D1:E2,A4:B5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenPanNonFrozenCellPartialWidth2() {
        this.windowAndCheck(
            "C4",
            COLUMN_WIDTH * 4 - 1,
            ROW_HEIGHT * 4,
            2, // frozenColumns
            2, // frozenRows
            SpreadsheetSelection.parseCell("D4"),
            "A1:B2,D1:E2,A4:B5,D4:E5"
        );
    }

    // A1 B1   C1  D1 E1
    // A2 B2   C2  D2 E2
    //
    // A3 B3   C3  D3 E3
    //
    // A4 B4   C4  D4 E4
    // A5 B5   C5  D5 E5
    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenPanNonFrozenCellPartialHeight() {
        this.windowAndCheck(
            "D3",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4 - 2,
            2, // frozenColumns
            2, // frozenRows
            SpreadsheetSelection.parseCell("D4"),
            "A1:B2,D1:E2,A4:B5,D4:E5"
        );
    }

    @Test
    public void testWindowWithFrozenColumnsFrozenRowsNonFrozenPanNonFrozenCellPartialHeight2() {
        this.windowAndCheck(
            "D3",
            COLUMN_WIDTH * 4,
            ROW_HEIGHT * 4 - 1,
            2, // frozenColumns
            2, // frozenRows
            SpreadsheetSelection.parseCell("D4"),
            "A1:B2,D1:E2,A4:B5,D4:E5"
        );
    }

    private void windowAndCheck(final String home,
                                final double width,
                                final double height,
                                final int frozenColumns,
                                final int frozenRows,
                                final SpreadsheetSelection selection,
                                final String window) {
        this.windowAndCheck(
            home,
            width,
            height,
            frozenColumns,
            frozenRows,
            Optional.of(selection),
            window
        );
    }

    private void windowAndCheck(final String home,
                                final double width,
                                final double height,
                                final int frozenColumns,
                                final int frozenRows,
                                final Optional<SpreadsheetSelection> selection,
                                final String window) {
        final SpreadsheetMetadata metadata = METADATA.setOrRemove(
            SpreadsheetMetadataPropertyName.FROZEN_COLUMNS,
            frozenColumns > 0 ?
                SpreadsheetReferenceKind.RELATIVE.firstColumn()
                    .columnRange(
                        SpreadsheetReferenceKind.RELATIVE.column(frozenColumns)
                    ) :
                null
        ).setOrRemove(
            SpreadsheetMetadataPropertyName.FROZEN_ROWS,
            frozenRows > 0 ?
                SpreadsheetReferenceKind.RELATIVE.firstRow()
                    .rowRange(SpreadsheetReferenceKind.RELATIVE.row(frozenRows)
                    ) :
                null
        );

        this.windowAndCheck(
            this.createSpreadsheetEngine(),
            SpreadsheetViewport.with(
                    SpreadsheetSelection.parseCell(home)
                        .viewportRectangle(
                            width,
                            height
                        )
                ).setIncludeFrozenColumnsRows(true)
                .setAnchoredSelection(
                    selection.map(SpreadsheetSelection::setDefaultAnchor)
                ),
            this.createContext(metadata),
            window
        );
    }

    @Test
    public void testWindowWithSelectionLabel() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference home = SpreadsheetSelection.parseCell("B2");
        engine.saveLabel(
            LABEL.setLabelMappingReference(
                home
            ),
            context
        );

        this.windowAndCheck(
            engine,
            SpreadsheetViewport.with(
                home.viewportRectangle(
                    COLUMN_WIDTH * 3,
                    ROW_HEIGHT * 3
                )
            ).setAnchoredSelection(
                Optional.of(LABEL.setDefaultAnchor())
            ), // viewport
            context,
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionLabelToCellRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference home = SpreadsheetSelection.parseCell("B2");
        engine.saveLabel(
            LABEL.setLabelMappingReference(
                home.toCellRange()
            ),
            context
        );

        this.windowAndCheck(
            engine,
            SpreadsheetViewport.with(
                home.viewportRectangle(
                    COLUMN_WIDTH * 3,
                    ROW_HEIGHT * 3
                )
            ).setAnchoredSelection(
                Optional.of(LABEL.setDefaultAnchor())
            ), // selection
            context,
            "B2:D4"
        );
    }

    @Test
    public void testWindowWithSelectionLabelToCellRangeManyCells() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference home = SpreadsheetSelection.parseCell("B2");
        engine.saveLabel(
            LABEL.setLabelMappingReference(
                SpreadsheetSelection.parseCellRange("B2:B3")
            ),
            context
        );

        this.windowAndCheck(
            engine,
            SpreadsheetViewport.with(
                home.viewportRectangle(
                    COLUMN_WIDTH * 3,
                    ROW_HEIGHT * 3
                )
            ).setAnchoredSelection(
                Optional.of(
                    LABEL.setDefaultAnchor()
                )
            ),
            context,
            "B2:D4"
        );
    }

    //  navigate........................................................................................................

    @Test
    public void testNavigateWithCellSelectionHiddenAndMissingNavigation() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetColumnReference column = SpreadsheetSelection.parseColumn("B");

        final SpreadsheetColumnStore store = context.storeRepository()
            .columns();

        store.save(
            column.column()
                .setHidden(true)
        );

        final SpreadsheetViewport viewport = SpreadsheetSelection.A1
            .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
            .viewport()
            .setAnchoredSelection(
                Optional.of(
                    column.setDefaultAnchor()
                )
            );

        this.navigateAndCheck(
            engine,
            viewport,
            context,
            SpreadsheetSelection.A1.viewportRectangle(
                VIEWPORT_WIDTH,
                VIEWPORT_HEIGHT
            ).viewport()
        );
    }

    @Test
    public void testNavigateWithCellSelectionMissingNavigation() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetViewport viewport = SpreadsheetSelection.A1
            .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
            .viewport()
            .setAnchoredSelection(
                Optional.of(
                    SpreadsheetSelection.parseColumn("B")
                        .setDefaultAnchor()
                )
            );

        this.navigateAndCheck(
            engine,
            viewport,
            context,
            Optional.of(viewport)
        );
    }

    @Test
    public void testNavigateWithCellSelectionPartiallyOutsideAndMissingNavigationPans() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;

        final SpreadsheetViewportRectangle rectangle = cell.viewportRectangle(
            VIEWPORT_WIDTH - 1,
            VIEWPORT_HEIGHT
        );

        final SpreadsheetViewport viewport = rectangle.viewport()
            .setAnchoredSelection(
                Optional.of(
                    cell.add(VIEWPORT_COLUMN_COUNT - 1, 0)
                        .setDefaultAnchor()
                )
            );

        this.navigateAndCheck(
            engine,
            viewport,
            context,
            viewport.setRectangle(
                rectangle.setHome(
                    cell.addColumn(1)
                ).setWidth(VIEWPORT_WIDTH)
            )
        );
    }

    @Test
    public void testNavigateWithSelectionLabelEmptyNavigations() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        context.storeRepository()
            .labels()
            .save(LABEL.setLabelMappingReference(SpreadsheetSelection.parseCell("B2")));

        final SpreadsheetViewport viewport = SpreadsheetSelection.A1
            .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
            .viewport()
            .setAnchoredSelection(
                Optional.of(
                    LABEL.setDefaultAnchor()
                )
            );

        this.navigateAndCheck(
            engine,
            viewport,
            context,
            viewport
        );
    }

    @Test
    public void testNavigateWithCellRightColumn() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseCell("B2")
                            .setDefaultAnchor()
                    )
                ).setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.moveRight()
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseCell("C2")
                            .setDefaultAnchor()
                    )
                )
        );
    }

    @Test
    public void testNavigateWithScrollRight() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.scrollRight(
                            3 * (int) COLUMN_WIDTH - 1
                        )
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .addColumn(3)
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()

        );
    }

    @Test
    public void testNavigateWithCellScrollRight() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final Optional<AnchoredSpreadsheetSelection> selection = Optional.of(
            SpreadsheetSelection.parseCell("B2")
                .setDefaultAnchor()
        );

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(selection)
                .setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.scrollRight(
                            3 * (int) COLUMN_WIDTH - 1
                        )
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .addColumn(3)
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(selection)
        );
    }

    @Test
    public void testNavigateWithLabelUnchanged() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference selection = SpreadsheetSelection.A1;

        context.storeRepository()
            .labels()
            .save(LABEL.setLabelMappingReference(selection));

        final SpreadsheetViewport viewport = SpreadsheetSelection.A1
            .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
            .viewport()
            .setAnchoredSelection(
                Optional.of(
                    selection.setDefaultAnchor()
                )
            );

        this.navigateAndCheck(
            engine,
            viewport.setNavigations(
                SpreadsheetViewportNavigationList.EMPTY.concat(
                    SpreadsheetViewportNavigation.moveLeft()
                )
            ),
            context,
            viewport
        );
    }

    @Test
    public void testNavigateWithLabelToCell() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference selection = SpreadsheetSelection.A1;

        context.storeRepository()
            .labels()
            .save(LABEL.setLabelMappingReference(selection));

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        selection.setDefaultAnchor()
                    )
                ).setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.moveRight()
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseCell("B1")
                            .setDefaultAnchor()
                    )
                )
        );
    }

    @Test
    public void testNavigateWithLabelToRange() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellRangeReference selection = SpreadsheetSelection.parseCellRange("A1:B1");

        context.storeRepository()
            .labels()
            .save(LABEL.setLabelMappingReference(selection));

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        selection.setAnchor(SpreadsheetViewportAnchor.TOP_LEFT)
                    )
                ).setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.extendMoveRight()
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseCellRange("A1:C1")
                            .setAnchor(SpreadsheetViewportAnchor.TOP_LEFT)
                    )
                )
        );
    }

    @Test
    public void testNavigateWithHiddenColumns() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetColumnStore store = context.storeRepository()
            .columns();

        store.save(
            SpreadsheetSelection.parseColumn("A")
                .column()
                .setHidden(true)
        );

        store.save(
            SpreadsheetSelection.parseColumn("B")
                .column()
                .setHidden(true)
        );

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseColumn("B")
                            .setDefaultAnchor()
                    )
                ).setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.moveLeft()
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
        );
    }

    @Test
    public void testNavigateWithSkipsHiddenColumn() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        context.storeRepository()
            .columns()
            .save(
                SpreadsheetSelection.parseColumn("B")
                    .column()
                    .setHidden(true)
            );

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseColumn("A")
                            .setDefaultAnchor()
                    )
                )
                .setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.moveRight()
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseColumn("C")
                            .setDefaultAnchor()
                    )
                )
        );
    }

    @Test
    public void testNavigateWithSkipsHiddenRow() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        context.storeRepository()
            .rows()
            .save(
                SpreadsheetSelection.parseRow("3")
                    .row()
                    .setHidden(true)
            );

        this.navigateAndCheck(
            engine,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseRow("2")
                            .setDefaultAnchor()
                    )
                )
                .setNavigations(
                    SpreadsheetViewportNavigationList.EMPTY.concat(
                        SpreadsheetViewportNavigation.moveDown()
                    )
                ),
            context,
            SpreadsheetSelection.A1
                .viewportRectangle(VIEWPORT_WIDTH, VIEWPORT_HEIGHT)
                .viewport()
                .setAnchoredSelection(
                    Optional.of(
                        SpreadsheetSelection.parseRow("4")
                            .setDefaultAnchor()
                    )
                )
        );
    }

    //  LOAD FORM.......................................................................................................

    @Test
    public void testLoadFormWithUnknownFormName() {
        this.loadFormAndCheck(
            this.createSpreadsheetEngine(),
            FormName.with("UnknownForm404"),
            this.createContext(),
            SpreadsheetDelta.EMPTY.setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testLoadForm() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext(
            METADATA.set(
                SpreadsheetMetadataPropertyName.FORM_HANDLERS,
                FormHandlerAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
                FormHandlerSelector.parse("invalid-form-handler")
            ).set(
                SpreadsheetMetadataPropertyName.VALIDATORS,
                ValidatorAliasSet.EMPTY
            ).set(
                SpreadsheetMetadataPropertyName.VALIDATION_VALIDATORS,
                ValidatorAliasSet.parse("invalid-validator")
            )
        );

        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(cell)
                        .setLabel("FormField1")
                        .setType(
                            Optional.of(ValueType.TEXT)
                        ).setValue(
                            Optional.of("InitialFormValue1")
                        ).setValidator(
                            Optional.of(
                                ValidatorSelector.parse("form-field-1-validator")
                            )
                        )
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        // form is returned without field values modified or validated.
        this.loadFormAndCheck(
            engine,
            formName,
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(form)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    //  SAVE FORM.......................................................................................................

    @Test
    public void testSaveFormMissingCell() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(cell)
                        .setLabel("A1Label")
                        .setType(
                            Optional.of(ValueType.TEXT)
                        ).setValue(
                            Optional.of("Initial value")
                        ).setValidator(
                            Optional.of(
                                ValidatorSelector.parse("validator-123")
                            )
                        )
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        this.saveFormAndCheck(
            engine,
            form,
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(form)
            ).setDeletedCells(
                SpreadsheetCellReferenceSet.parse("A1")
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testSaveFormMissingLabel() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("UnknownLabel404");

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(label)
                        .setLabel("TextLabel111")
                        .setType(
                            Optional.of(ValueType.TEXT)
                        ).setValue(
                            Optional.of("Initial value")
                        ).setValidator(
                            Optional.of(ValidatorSelector.parse("validator-111"))
                        )
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        this.saveFormAndCheck(
            engine,
            form,
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(form)
            ).setDeletedLabels(
                Sets.of(label)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testSaveFormExistingCell() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of("Value")
            )
        ).setStyle(STYLE);

        this.saveCellAndCheck(
            engine,
            a1Cell,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(a1Cell)
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(a1Cell.reference())
                        .setLabel("A1Label")
                        .setType(
                            Optional.of(ValueType.TEXT)
                        ).setValue(
                            Optional.of("Initial value")
                        ).setValidator(
                            Optional.of(ValidatorSelector.parse("validator-123"))
                        )
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        this.saveFormAndCheck(
            engine,
            form,
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(form)
            ).setCells(
                Sets.of(
                    this.formatCell(a1Cell)
                )
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    @Test
    public void testSaveFormMissingCellMissingLabelExistingCellExistingLabel() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of("A1Value")
            )
        ).setStyle(STYLE);

        final SpreadsheetCell b2Cell = SpreadsheetSelection.parseCell("B2")
            .setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Optional.of("B2Value")
                )
            ).setStyle(STYLE);

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1Cell,
                b2Cell
            ),
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(a1Cell),
                    this.formatCell(b2Cell)
                )
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        final SpreadsheetLabelMapping a1Label = SpreadsheetSelection.labelName("A1LABEL")
            .setLabelMappingReference(a1Cell.reference());

        this.saveLabelAndCheck(
            engine,
            a1Label,
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(a1Cell)
                )
            ).setLabels(
                Sets.of(a1Label)
            ).setColumnWidths(
                columnWidths("A")
            ).setRowHeights(
                rowHeights("1")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        final FormName formName = FormName.with("Form123");

        final SpreadsheetCellReference c3CellMissing = SpreadsheetSelection.parseCell("C3");
        final SpreadsheetLabelName d4LabelMissing = SpreadsheetSelection.labelName("D4Label");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(
                        a1Label.reference()
                            .toValidationReference()
                        ).setLabel("A1LabelText"),
                    SpreadsheetForms.field(b2Cell.reference())
                        .setLabel("B2LabelText"),
                    SpreadsheetForms.field(c3CellMissing)
                        .setLabel("MissingC3Cell"),
                    SpreadsheetForms.field(d4LabelMissing)
                        .setLabel("MissingD4Label")
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        this.saveFormAndCheck(
            engine,
            form,
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(form)
            ).setCells(
                Sets.of(
                    this.formatCell(a1Cell),
                    this.formatCell(b2Cell)
                )
            ).setLabels(
                Sets.of(a1Label)
            ).setDeletedCells(
                Sets.of(c3CellMissing)
            ).setDeletedLabels(
                Sets.of(d4LabelMissing)
            ).setReferences(
                references("A1=A1LABEL")
            ).setColumnWidths(
                columnWidths("A,B,C")
            ).setRowHeights(
                rowHeights("1,2,3")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );
    }

    @Test
    public void testSaveFormIncludesDuplicateCellReferences() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetCell a1Cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(
                Optional.of("A1Value")
            )
        ).setStyle(STYLE);

        final SpreadsheetCell b2Cell = SpreadsheetSelection.parseCell("B2")
            .setFormula(
                SpreadsheetFormula.EMPTY.setValue(
                    Optional.of("B2Value")
                )
            ).setStyle(STYLE);

        this.saveCellsAndCheck(
            engine,
            Sets.of(
                a1Cell,
                b2Cell
            ),
            context,
            SpreadsheetDelta.EMPTY.setCells(
                Sets.of(
                    this.formatCell(a1Cell),
                    this.formatCell(b2Cell)
                )
            ).setColumnWidths(
                columnWidths("A,B")
            ).setRowHeights(
                rowHeights("1,2")
            ).setColumnCount(
                OptionalInt.of(2)
            ).setRowCount(
                OptionalInt.of(2)
            )
        );

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(a1Cell.reference())
                        .setLabel("A1LabelText1"),
                    SpreadsheetForms.field(a1Cell.reference())
                        .setLabel("A1LabelText2"),
                    SpreadsheetForms.field(b2Cell.reference())
                        .setLabel("B2LabelText3")
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        this.saveFormWithDuplicateFieldsCheck(
            engine,
            form,
            context,
            SpreadsheetSelection.A1
        );
    }

    @Test
    public void testSaveFormIncludesDuplicateLabelsWithCells() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final SpreadsheetLabelName a1Label = SpreadsheetSelection.labelName("A1LABEL");
        final SpreadsheetLabelMapping a1Mapping = a1Label.setLabelMappingReference(SpreadsheetSelection.A1);

        this.saveLabelAndCheck(
            engine,
            a1Mapping,
            context,
            SpreadsheetDelta.EMPTY.setLabels(
                Sets.of(a1Mapping)
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );

        final SpreadsheetCellReference a1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference b2 = SpreadsheetSelection.parseCell("B2");
        final SpreadsheetLabelName label1 = SpreadsheetSelection.labelName("Label1");
        final SpreadsheetLabelName label2 = SpreadsheetSelection.labelName("Label2");

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(a1)
                        .setLabel("A1LabelText1"),
                    SpreadsheetForms.field(a1)
                        .setLabel("A1LabelText2"),
                    SpreadsheetForms.field(b2)
                        .setLabel("B2LabelText3"),
                    SpreadsheetForms.field(label1)
                        .setLabel("B2LabelText4"),
                    SpreadsheetForms.field(label1)
                        .setLabel("B2LabelText5"),
                    SpreadsheetForms.field(label2)
                        .setLabel("B2LabelText6")
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        this.saveFormWithDuplicateFieldsCheck(
            engine,
            form,
            context,
            a1,
            label1
        );
    }

    // DELETE FORM......................................................................................................

    @Test
    public void testDeleteFormWithUnknown() {
        this.deleteFormAndCheck(
            this.createSpreadsheetEngine(),
            FormName.with("UnknownForm404"),
            this.createContext(),
            SpreadsheetDelta.EMPTY.setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testDeleteForm() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        engine.saveCell(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setText("=1")
            ),
            context
        );

        final FormName formName = FormName.with("Form111");
        engine.saveForm(
            SpreadsheetForms.form(formName)
                .setFields(
                    Lists.of(
                        SpreadsheetForms.field(SpreadsheetSelection.A1)
                            .setLabel("FirstField111")
                    )
                ),
            context
        );

        engine.saveForm(
            SpreadsheetForms.form(FormName.with("Form222"))
                .setFields(
                    Lists.of(
                        SpreadsheetForms.field(SpreadsheetSelection.A1)
                            .setLabel("FirstField222")
                    )
                ),
            context
        );

        this.deleteFormAndCheck(
            engine,
            formName,
            context,
            SpreadsheetDelta.EMPTY.setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );

        this.countAndCheck(
            context.storeRepository()
                .forms(),
            1
        );
    }

    // loadForms........................................................................................................

    @Test
    public void testLoadForms() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final List<Form<SpreadsheetValidationReference>> forms = Lists.array();

        for (int i = 1; i < 1 + 5; i++) {
            final FormName formName = FormName.with("Form" + i);

            final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
                .setFields(
                    Lists.of(
                        SpreadsheetForms.field(SpreadsheetSelection.labelName("FormField" + i))
                            .setLabel("TextLabel1")
                            .setType(
                                Optional.of(ValueType.TEXT)
                            ).setValue(
                                Optional.of(i)
                            )
                    )
                );

            forms.add(form);

            context.storeRepository()
                .forms()
                .save(form);
        }

        this.loadFormsAndCheck(
            engine,
            1, // offset
            3, // count
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(
                    forms.get(1), // offset=1
                    forms.get(2),
                    forms.get(3)
                )
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    // prepareForm......................................................................................................

    @Test
    public void testPrepareFormWithUnknownFormNameFails() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                METADATA,
                spreadsheetStoreRepository(),
                SPREADSHEET_PROVIDER
            ),
            TERMINAL_CONTEXT
        );

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.prepareForm(
                FormName.with("Form123"),
                SpreadsheetSelection.A1,
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Form not found"
        );
    }

    @Test
    public void testPrepareFormWithSquareSelectionFails() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                METADATA,
                spreadsheetStoreRepository(),
                SPREADSHEET_PROVIDER
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(
                            SpreadsheetSelection.labelName("UnknownLabel404")
                        ).setLabel("TextLabel111")
                        .setValue(
                            Optional.of("InitialFormFieldValue1")
                        )
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.prepareForm(
                formName,
                SpreadsheetSelection.parseCellRange("B2:C3"),
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Form cell range must be either a column or row"
        );
    }

    @Test
    public void testPrepareFormWithUnknownFormHandler() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "unknown-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/unknown-form-handler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        final FormField<SpreadsheetValidationReference> field = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("UnknownLabel404")
            ).setLabel("TextLabel111")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(field)
            );

        context.storeRepository()
            .forms()
            .save(form);

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.prepareForm(
                formName,
                SpreadsheetSelection.A1, // 1 cells
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Unknown form handler unknown-form-handler"
        );
    }

    @Test
    public void testPrepareFormWithMissingCell() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return new FakeFormHandler<>() {
                                    @Override
                                    public Form<R> prepareForm(final Form<R> form,
                                                               final C context) {
                                        return form.setFields(
                                            form.fields()
                                                .stream()
                                                .map(f -> {
                                                    final Optional<Object> value = context.loadFormFieldValue(f.reference());
                                                    return value.isPresent() ?
                                                        f.setValue(value) :
                                                        f;
                                                }).collect(Collectors.toList())
                                        );
                                    }

                                    @Override
                                    public List<ValidationError<R>> validateForm(final Form<R> form,
                                                                                 final C context) {
                                        return ValidationErrorList.empty();
                                    }
                                };
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        final FormField<SpreadsheetValidationReference> field = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("UnknownLabel404")
            ).setLabel("TextLabel111")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(field)
            );

        context.storeRepository()
            .forms()
            .save(form);

        this.prepareFormAndCheck(
            engine,
            formName,
            SpreadsheetSelection.parseCell("B2"),
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(
                    form.setFields(
                        Lists.of(
                            field.setReference(
                                SpreadsheetSelection.parseCell("B2")
                            )
                        )
                    )
                )
            ).setColumnCount(
                OptionalInt.of(0)
            ).setRowCount(
                OptionalInt.of(0)
            )
        );
    }

    @Test
    public void testPrepareFormWithExistingCell() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final FormField<SpreadsheetValidationReference> field = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("UnknownLabel404")
            ).setLabel("TextLabel111")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final Optional<Object> cellValue = Optional.of("CellValue1");

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {
                                        @Override
                                        public Form<SpreadsheetValidationReference> prepareForm(final Form<SpreadsheetValidationReference> form,
                                                                                                final SpreadsheetFormHandlerContext context) {
                                            return form.setFields(
                                                form.fields()
                                                    .stream()
                                                    .map(f -> f.setValue(cellValue))
                                                    .collect(Collectors.toList())
                                            );
                                        }

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return ValidationErrorList.empty();
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(field)
            );

        context.storeRepository()
            .forms()
            .save(form);

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(cellValue)
        ).setStyle(STYLE);

        context.storeRepository()
            .cells()
            .save(cell);

        this.prepareFormAndCheck(
            engine,
            formName,
            SpreadsheetSelection.A1,
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(
                    form.setFields(
                        Lists.of(
                            field.setReference(SpreadsheetSelection.A1)
                                .setValue(cellValue)
                        )
                    )
                )
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    @Test
    public void testPrepareFormWithCellWithValidator() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";
        final ValidatorSelector validatorSelector = ValidatorSelector.parse("test-validator-selector");

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final FormField<SpreadsheetValidationReference> field = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("UnknownLabel404")
            ).setLabel("TextLabel111")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            ).setValidator(
                Optional.of(validatorSelector)
            );

        final Optional<Object> cellValue = Optional.of("CellValue1");

        final String message = "ValidationErrorMessage1";

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {
                                        @Override
                                        public Form<SpreadsheetValidationReference> prepareForm(final Form<SpreadsheetValidationReference> form,
                                                                                                final SpreadsheetFormHandlerContext context) {
                                            return form.setFields(
                                                form.fields()
                                                    .stream()
                                                    .map(f -> f.setValue(cellValue))
                                                    .collect(Collectors.toList())
                                            );
                                        }

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return context.validateFormFields(
                                                form.fields()
                                            );
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    new FakeValidatorProvider() {
                        @Override
                        public <R extends ValidationReference, C extends ValidatorContext<R>> Validator<R, C> validator(final ValidatorSelector selector,
                                                                                                                        final ProviderContext context) {
                            if (selector.equals(validatorSelector)) {
                                return new FakeValidator<>() {
                                    @Override
                                    public List<ValidationError<R>> validate(final Object value,
                                                                             final C context) {
                                        return Lists.of(
                                            context.validationError()
                                                .setMessage(message)
                                                .setValue(
                                                    Optional.of(value)
                                                )
                                        );
                                    }
                                };
                            }
                            throw new IllegalArgumentException("Unknown Validator " + selector);
                        }
                    }
                )
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(field)
            );

        context.storeRepository()
            .forms()
            .save(form);

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(cellValue)
        ).setStyle(STYLE);

        context.storeRepository()
            .cells()
            .save(cell);

        this.prepareFormAndCheck(
            engine,
            formName,
            SpreadsheetSelection.A1, // 1 cells
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(
                    form.setFields(
                        Lists.of(
                            field.setReference(SpreadsheetSelection.A1)
                                .setValue(cellValue)
                        )
                    ).setErrors(
                        Lists.of(
                            ValidationError.<SpreadsheetValidationReference>with(SpreadsheetSelection.A1)
                                .setMessage(message)
                                .setValue(
                                    Optional.of(cellValue)
                                )
                        )
                    )
                )
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    @Test
    public void testPrepareFormWithColumnSelection() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final FormField<SpreadsheetValidationReference> field1 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("FormField1")
            ).setLabel("TextLabel111")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final FormField<SpreadsheetValidationReference> field2 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("FormField2")
            ).setLabel("TextLabel222")
            .setValue(
                Optional.of("InitialFormFieldValue2")
            );

        final Optional<Object> cellValue1 = Optional.of("CellValue1");

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {
                                        @Override
                                        public Form<SpreadsheetValidationReference> prepareForm(final Form<SpreadsheetValidationReference> form,
                                                                                                final SpreadsheetFormHandlerContext context) {
                                            return form.setFields(
                                                form.fields()
                                                    .stream()
                                                    .map(f -> f.setValue(
                                                            f.value().toString().contains("1") ?
                                                                cellValue1 :
                                                                f.value()
                                                        )
                                                    ).collect(Collectors.toList())
                                            );
                                        }

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return ValidationErrorList.empty();
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        context.storeRepository()
            .forms()
            .save(
                SpreadsheetForms.form(formName)
                    .setFields(
                        Lists.of(
                            field1,
                            field2
                        )
                    )
            );

        final Optional<Object> cellValue = Optional.of("CellValue1");

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(cellValue)
        ).setStyle(STYLE);

        context.storeRepository()
            .cells()
            .save(cell);

        this.prepareFormAndCheck(
            engine,
            formName,
            SpreadsheetSelection.parseCellRange("A1:A2"),
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(
                    SpreadsheetForms.form(formName)
                        .setFields(
                            Lists.of(
                                field1.setReference(SpreadsheetSelection.A1)
                                    .setValue(cellValue1),
                                field2.setReference(
                                    SpreadsheetSelection.parseCell("A2")
                                )
                            )
                        )
                )
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    @Test
    public void testPrepareFormWithRowSelection() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final FormField<SpreadsheetValidationReference> field1 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("FormField1")
            ).setLabel("TextLabel111")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final FormField<SpreadsheetValidationReference> field2 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("FormField2")
            ).setLabel("TextLabel222")
            .setValue(
                Optional.of("InitialFormFieldValue2")
            );

        final Optional<Object> cellValue1 = Optional.of("CellValue1");

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {
                                        @Override
                                        public Form<SpreadsheetValidationReference> prepareForm(final Form<SpreadsheetValidationReference> form,
                                                                                                final SpreadsheetFormHandlerContext context) {
                                            return form.setFields(
                                                form.fields()
                                                    .stream()
                                                    .map(f -> f.setValue(
                                                            f.value().toString().contains("1") ?
                                                                cellValue1 :
                                                                f.value()
                                                        )
                                                    ).collect(Collectors.toList())
                                            );
                                        }

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return ValidationErrorList.empty();
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        context.storeRepository()
            .forms()
            .save(
                SpreadsheetForms.form(formName)
                    .setFields(
                        Lists.of(
                            field1,
                            field2
                        )
                    )
            );

        final Optional<Object> cellValue = Optional.of("CellValue1");

        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setValue(cellValue)
        ).setStyle(STYLE);

        context.storeRepository()
            .cells()
            .save(cell);

        this.prepareFormAndCheck(
            engine,
            formName,
            SpreadsheetSelection.parseCellRange("A1:B1"),
            context,
            SpreadsheetDelta.EMPTY.setForms(
                Sets.of(
                    SpreadsheetForms.form(formName)
                        .setFields(
                            Lists.of(
                                field1.setReference(SpreadsheetSelection.A1)
                                    .setValue(cellValue1),
                                field2.setReference(SpreadsheetSelection.parseCell("B1"))
                            )
                        )
                )
            ).setColumnCount(
                OptionalInt.of(1)
            ).setRowCount(
                OptionalInt.of(1)
            )
        );
    }

    // submitForm.......................................................................................................

    @Test
    public void testSubmitFormWithUnknownFormNameFails() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                METADATA,
                spreadsheetStoreRepository(),
                SPREADSHEET_PROVIDER
            ),
            TERMINAL_CONTEXT
        );

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.submitForm(
                Form.with(
                    FormName.with("UnknownForm123")
                ),
                SpreadsheetSelection.parseCell("B2"),
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Form not found"
        );
    }

    @Test
    public void testSubmitFormWithSquareSelectionFails() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                METADATA,
                spreadsheetStoreRepository(),
                SPREADSHEET_PROVIDER
            ),
            TERMINAL_CONTEXT
        );

        final FormName formName = FormName.with("Form123");

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(formName)
            .setFields(
                Lists.of(
                    SpreadsheetForms.field(
                            SpreadsheetSelection.labelName("FormField1")
                        ).setLabel("TextLabel111")
                        .setValue(
                            Optional.of("InitialFormFieldValue1")
                        )
                )
            );

        context.storeRepository()
            .forms()
            .save(form);

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.submitForm(
                form,
                SpreadsheetSelection.parseCellRange("B2:C3"),
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Form cell range must be either a column or row"
        );
    }

    @Test
    public void testSubmitFormWithUnknownDefaultFormHandler() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "unknown-default-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final Form<SpreadsheetValidationReference> form = Form.with(
            FormName.with("Form123")
        );

        context.storeRepository()
            .forms()
            .save(form);

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.submitForm(
                form,
                SpreadsheetSelection.parseCell("B2"),
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Unknown form handler unknown-default-form-handler"
        );
    }

    @Test
    public void testSubmitFormWithUnknownFormHandler() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "unknown-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.EMPTY
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/unknown-form-handler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(
            FormName.with("Form123")
        ).setHandler(
            Optional.of(
                FormHandlerSelector.parse(formHandler)
            )
        );

        context.storeRepository()
            .forms()
            .save(form);

        final IllegalArgumentException thrown = assertThrows(
            IllegalArgumentException.class,
            () -> engine.submitForm(
                form,
                SpreadsheetSelection.parseCellRange("B2"), // 1 cells
                context
            )
        );

        this.getMessageAndCheck(
            thrown,
            "Unknown form handler unknown-form-handler"
        );
    }

    @Test
    public void testSubmitFormWithValidationError() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetCellReference cellReference = SpreadsheetSelection.A1;

        final ValidationErrorList<SpreadsheetValidationReference> errors = SpreadsheetForms.errorList()
            .concat(
                SpreadsheetForms.error(cellReference)
                    .setMessage("ValidationError1")
            );

        final FormField<SpreadsheetValidationReference> field = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("Field1")
            ).setLabel("TextLabel1")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(
            FormName.with("Form123")
        ).setFields(
            Lists.of(
                field.setReference(cellReference)
                    .setValue(
                        Optional.of("SubmitValue1")
                    )
            )
        );

        final SpreadsheetDelta expected = SpreadsheetDelta.EMPTY.setForms(
            Sets.of(
                form.setErrors(errors)
            )
        ).setColumnCount(
            OptionalInt.of(0)
        ).setRowCount(
            OptionalInt.of(0)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return errors;
                                        }

                                        @Override
                                        public SpreadsheetDelta submitForm(final Form<SpreadsheetValidationReference> form,
                                                                           final SpreadsheetFormHandlerContext context) {
                                            return expected;
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        context.storeRepository()
            .forms()
            .save(form);

        this.submitFormAndCheck(
            engine,
            form,
            cellReference,
            context,
            expected
        );
    }

    @Test
    public void testSubmitFormWithMissingField() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetCellReference cellReference = SpreadsheetSelection.A1;

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(
            FormName.with("Form123")
        );

        final FormField<SpreadsheetValidationReference> field = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("Field1")
            ).setLabel("TextLabel1")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final SpreadsheetDelta expected = SpreadsheetDelta.EMPTY.setForms(
            Sets.of(
                form.setFields(
                    Lists.of(field)
                )
            )
        ).setColumnCount(
            OptionalInt.of(0)
        ).setRowCount(
            OptionalInt.of(0)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return Lists.empty(); // no errors
                                        }

                                        @Override
                                        public SpreadsheetDelta submitForm(final Form<SpreadsheetValidationReference> form,
                                                                           final SpreadsheetFormHandlerContext context) {
                                            return expected;
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        context.storeRepository()
            .forms()
            .save(form);

        this.submitFormAndCheck(
            engine,
            form,
            cellReference,
            context,
            expected
        );

        this.checkNotEquals(
            form,
            expected.form(
                form.name()
            ).get(),
            "returned form will have an extra field that was not submitted"
        );
    }

    @Test
    public void testSubmitFormWithMissingField2() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetCellReference cellReference = SpreadsheetSelection.A1;

        final FormField<SpreadsheetValidationReference> field1 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("Field1")
            ).setLabel("TextLabel1")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(
            FormName.with("Form123")
        ).setFields(
            Lists.of(field1)
        );

        final FormField<SpreadsheetValidationReference> field2 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("Field2")
            ).setLabel("TextLabel2")
            .setValue(
                Optional.of("InitialFormFieldValue2")
            );

        final SpreadsheetDelta expected = SpreadsheetDelta.EMPTY.setForms(
            Sets.of(
                form.setFields(
                    Lists.of(
                        field1.setReference(cellReference), // A1
                        field2.setReference(cellReference.add(0, 1)) // B1
                    )
                )
            )
        ).setColumnCount(
            OptionalInt.of(0)
        ).setRowCount(
            OptionalInt.of(0)
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return Lists.empty(); // no errors
                                        }

                                        @Override
                                        public SpreadsheetDelta submitForm(final Form<SpreadsheetValidationReference> form,
                                                                           final SpreadsheetFormHandlerContext context) {
                                            return expected;
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        context.storeRepository()
            .forms()
            .save(form);

        this.submitFormAndCheck(
            engine,
            form,
            SpreadsheetSelection.parseCellRange("A1:B1"),
            context,
            expected
        );

        this.checkNotEquals(
            form,
            expected.form(
                form.name()
            ).get(),
            "returned form will have an extra field that was not submitted"
        );
    }

    @Test
    public void testSubmitFormWithFields() {
        final SpreadsheetEngine engine = this.createSpreadsheetEngine();

        final String formHandler = "test-form-handler";

        final SpreadsheetMetadata metadata = METADATA.set(
            SpreadsheetMetadataPropertyName.FORM_HANDLERS,
            FormHandlerAliasSet.parse(formHandler)
        ).set(
            SpreadsheetMetadataPropertyName.DEFAULT_FORM_HANDLER,
            FormHandlerSelector.parse(formHandler)
        );

        final SpreadsheetCellReference cellReference1 = SpreadsheetSelection.A1;
        final SpreadsheetCellReference cellReference2 = SpreadsheetSelection.parseCell("B1");

        final String loadedValue1 = "LoadedFormFieldValue1";
        final String loadedValue2 = "LoadedFormFieldValue2";

        final FormField<SpreadsheetValidationReference> field1 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("Field1")
            ).setLabel("TextLabel1")
            .setValue(
                Optional.of("InitialFormFieldValue1")
            );

        final FormField<SpreadsheetValidationReference> field2 = SpreadsheetForms.field(
                SpreadsheetSelection.labelName("Field2")
            ).setLabel("TextLabel2")
            .setValue(
                Optional.of("InitialFormFieldValue2")
            );

        final Form<SpreadsheetValidationReference> form = SpreadsheetForms.form(
            FormName.with("Form123")
        ).setFields(
            Lists.of(
                field1,
                field2
            )
        );

        final String submittedValue1 = "SubmittedFormFieldValue1";
        final String submittedValue2 = "SubmittedFormFieldValue2";

        final Form<SpreadsheetValidationReference> submittedForm = form.setFields(
            Lists.of(
                field1.setReference(cellReference1)
                    .setValue(
                        Optional.of(submittedValue1)
                    ), // A1
                field2.setReference(cellReference2)
                    .setValue(
                        Optional.of(submittedValue2)
                    )// B1
            )
        );

        final SpreadsheetEngineContext context = SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata,
                spreadsheetStoreRepository(),
                SpreadsheetProviders.basic(
                    SPREADSHEET_COMPARATOR_PROVIDER,
                    CONVERTER_PROVIDER,
                    CURRENCY_EXCHANGE_RATER_PROVIDER,
                    SPREADSHEET_EXPORTER_PROVIDER,
                    EXPRESSION_FUNCTION_PROVIDER,
                    SPREADSHEET_FORMATTER_PROVIDER,
                    new FakeFormHandlerProvider() {
                        @Override
                        public <R extends ValidationReference, S, C extends FormHandlerContext<R, S>> FormHandler<R, S, C> formHandler(final FormHandlerSelector selector,
                                                                                                                                       final ProviderContext context) {
                            if (formHandler.equals(selector.toString())) {
                                return Cast.to(
                                    new FakeFormHandler<SpreadsheetValidationReference, SpreadsheetDelta, SpreadsheetFormHandlerContext>() {

                                        @Override
                                        public List<ValidationError<SpreadsheetValidationReference>> validateForm(final Form<SpreadsheetValidationReference> form,
                                                                                                                  final SpreadsheetFormHandlerContext context) {
                                            return Lists.empty(); // no errors
                                        }

                                        @Override
                                        public SpreadsheetDelta submitForm(final Form<SpreadsheetValidationReference> form,
                                                                           final SpreadsheetFormHandlerContext context) {
                                            return context.saveFormFieldValues(
                                                form.fields()
                                            );
                                            //return expected;
                                        }
                                    }
                                );
                            }

                            throw new IllegalArgumentException("Unknown form handler " + selector);
                        }

                        @Override
                        public FormHandlerInfoSet formHandlerInfos() {
                            return FormHandlerInfoSet.EMPTY.setElements(
                                Sets.of(
                                    FormHandlerInfo.with(
                                        Url.parseAbsolute("https://example.com/FormHandler"),
                                        FormHandlerName.with(formHandler)
                                    )
                                )
                            );
                        }
                    },
                    SPREADSHEET_IMPORTER_PROVIDER,
                    SPREADSHEET_PARSER_PROVIDER,
                    VALIDATOR_PROVIDER
                )
            ),
            TERMINAL_CONTEXT
        );

        engine.saveCells(
            Sets.of(
                cellReference1.setFormula(
                    SpreadsheetFormula.EMPTY.setValue(
                        Optional.of(loadedValue1)
                    )
                ).setStyle(STYLE),
                cellReference2.setFormula(
                    SpreadsheetFormula.EMPTY.setValue(
                        Optional.of(loadedValue2)
                    )
                ).setStyle(STYLE)
            ),
            context
        );

        context.storeRepository()
            .forms()
            .save(form);

        final SpreadsheetDelta expected = SpreadsheetDelta.EMPTY.setCells(
            Sets.of(
                this.formatCell(
                    cellReference1.setFormula(
                        SpreadsheetFormula.EMPTY.setValue(
                            Optional.of(submittedValue1)
                        )
                    ).setStyle(STYLE)
                ),
                this.formatCell(
                    cellReference2.setFormula(
                        SpreadsheetFormula.EMPTY.setValue(
                            Optional.of(submittedValue2)
                        )
                    ).setStyle(STYLE)
                )
            )
        ).setColumnWidths(
            columnWidths("A,B")
        ).setRowHeights(
            rowHeights("1")
        ).setColumnCount(
            OptionalInt.of(2)
        ).setRowCount(
            OptionalInt.of(1)
        );

        this.submitFormAndCheck(
            engine,
            submittedForm,
            cellReference1.cellRange(cellReference2),
            context,
            expected
        );

        this.checkNotEquals(
            form,
            submittedForm,
            "returned form will have an extra field that was not submitted"
        );

        this.loadCellsAndCheck(
            engine,
            cellReference1.cellRange(cellReference2),
            SpreadsheetEngineEvaluation.SKIP_EVALUATE,
            SpreadsheetDeltaProperties.ALL,
            context,
            expected
        );
    }

    // findFormsByName..................................................................................................

    @Test
    public void testFindFormsByName() {
        final SpreadsheetEngineBasic engine = this.createSpreadsheetEngine();
        final SpreadsheetEngineContext context = this.createContext();

        final Form<SpreadsheetValidationReference> form1 = SpreadsheetForms.form(
            FormName.with("Different1")
        );

        engine.saveForm(
            form1,
            context
        );

        final Form<SpreadsheetValidationReference> form2 = SpreadsheetForms.form(
            FormName.with("Form2")
        );

        engine.saveForm(
            form2,
            context
        );

        final Form<SpreadsheetValidationReference> form3 = SpreadsheetForms.form(
            FormName.with("Form3")
        );

        engine.saveForm(
            form3,
            context
        );

        final Form<SpreadsheetValidationReference> form4 = SpreadsheetForms.form(
            FormName.with("Form4")
        );

        engine.saveForm(
            form4,
            context
        );


        this.findFormsByNameAndCheck(
            engine,
            "Form",
            1, // offset
            1, // count
            context,
            form3
        );
    }

    //  helpers.........................................................................................................

    @Override
    public SpreadsheetEngineBasic createSpreadsheetEngine() {
        return SpreadsheetEngineBasic.INSTANCE;
    }

    @Override
    public SpreadsheetEngineContext createContext() {
        return this.createContext(METADATA);
    }

    private SpreadsheetEngineContext createContext(final SpreadsheetMetadata metadata) {
        return this.createContext(
            metadata,
            SpreadsheetCellStores.treeMap()
        );
    }

    private SpreadsheetEngineContext createContext(final SpreadsheetCellStore cellStore) {
        return this.createContext(
            METADATA,
            cellStore
        );
    }

    private SpreadsheetEngineContext createContext(final SpreadsheetMetadata metadata,
                                                   final SpreadsheetCellStore cellStore) {
        return this.createContext(
            DEFAULT_YEAR,
            metadata,
            SpreadsheetStoreRepositories.basic(
                cellStore,
                SpreadsheetCellReferencesStores.treeMap(),
                SpreadsheetColumnStores.treeMap(),
                SpreadsheetFormStores.treeMap(),
                SpreadsheetLabelStores.treeMap(),
                SpreadsheetLabelReferencesStores.treeMap(),
                SpreadsheetMetadataStores.fake(),
                SpreadsheetCellRangeStores.treeMap(),
                SpreadsheetRowStores.treeMap()
            )
        );
    }

    private SpreadsheetEngineContext createContext(final int defaultYear,
                                                   final SpreadsheetStoreRepository storeRepository) {
        return this.createContext(
            defaultYear,
            METADATA,
            storeRepository
        );
    }

    private SpreadsheetEngineContext createContext(final int defaultYear,
                                                   final SpreadsheetMetadata metadata, // required by ranges tests with frozen columns/rows.
                                                   final SpreadsheetStoreRepository storeRepository) {
        return SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            new TestSpreadsheetContext(
                metadata.set(
                    SpreadsheetMetadataPropertyName.DEFAULT_YEAR,
                    defaultYear
                ),
                storeRepository,
                SPREADSHEET_PROVIDER
            ),
            TERMINAL_CONTEXT
        );
    }

    private SpreadsheetCell loadCellAndCheck(final SpreadsheetEngine engine,
                                             final SpreadsheetCellReference reference,
                                             final SpreadsheetEngineEvaluation evaluation,
                                             final SpreadsheetEngineContext context,
                                             final Number value) {
        return this.loadCellsAndCheck(
            engine,
            reference,
            evaluation,
            context,
            EXPRESSION_NUMBER_KIND.create(value),
            value + " " + FORMATTED_PATTERN_SUFFIX
        );
    }

    /**
     * The #formattedCell overloads parse the formulaText into tokens, set a default style and format any given value.
     * The parsed formula text is never evaluated to produce a value
     */
    private SpreadsheetCell formatCell(final String cell,
                                       final String formulaText) {
        return this.formatCell(
            SpreadsheetSelection.parseCell(cell),
            formulaText
        );
    }

    private SpreadsheetCell formatCell(final SpreadsheetCellReference cell,
                                       final String formulaText) {
        return this.formatCell(
            this.cell(
                cell,
                formulaText
            ),
            Optional.empty(),
            STYLE
        );
    }

    private SpreadsheetCell formatCell(final String cell,
                                       final String formulaText,
                                       final Object value) {
        return this.formatCell(
            SpreadsheetSelection.parseCell(cell),
            formulaText,
            value
        );
    }

    private SpreadsheetCell formatCell(final SpreadsheetCellReference cell,
                                       final String formulaText,
                                       final Object value) {
        return this.formatCell(
            this.cell(
                cell,
                formulaText
            ),
            value
        );
    }

    /**
     * Makes a {@link SpreadsheetCell} updating the formula expression and expected value and then formats the cell adding styling etc,
     * mimicking the very actions that happen during evaluation.
     */
    private SpreadsheetCell formatCell(final SpreadsheetCell cell) {
        return this.formatCell(
            cell,
            cell.formula()
                .errorOrValue(),
            STYLE
        );
    }

    private SpreadsheetCell formatCell(final SpreadsheetCell cell,
                                       final Object value) {
        return this.formatCell(
            cell,
            value,
            STYLE
        );
    }

    private SpreadsheetCell formatCell(final SpreadsheetCell cell,
                                       final Object value,
                                       final TextStyle style) {
        return this.formatCell(
            cell,
            Optional.ofNullable(
                value instanceof Number ?
                    EXPRESSION_NUMBER_KIND.create((Number) value) :
                    value
            ),
            style
        );
    }

    private SpreadsheetCell formatCell(final SpreadsheetCell cell,
                                       final Optional<Object> value,
                                       final TextStyle style) {
        return formatCell(
            cell,
            value,
            style,
            TEXT_FORMATTER_CONTEXT
        );
    }

    private SpreadsheetCell formatCell(final SpreadsheetCell cell,
                                       final Optional<Object> value,
                                       final TextStyle style,
                                       final SpreadsheetFormatterContext context) {
        final SpreadsheetFormula formula = cell.formula();

        SpreadsheetCell result;

        if (false == formula.text().isEmpty() || formula.value().isPresent()) {
            SpreadsheetParser parser = cell.parser()
                .map(s -> SPREADSHEET_PARSER_PROVIDER.spreadsheetParser(s, PROVIDER_CONTEXT))
                .orElseGet(
                    () -> METADATA.spreadsheetParser(
                        SPREADSHEET_PARSER_PROVIDER,
                        PROVIDER_CONTEXT
                    )
                );

            result = cell.setFormula(
                this.parseFormula(
                    formula,
                    parser,
                    cell.dateTimeSymbols()
                        .map(s -> DateTimeContexts.basic(
                                s,
                                DATE_TIME_CONTEXT.locale(),
                                DATE_TIME_CONTEXT.defaultYear(),
                                DATE_TIME_CONTEXT.twoDigitYear(),
                                DATE_TIME_CONTEXT
                            )
                        ).orElse(DATE_TIME_CONTEXT),
                    cell.decimalNumberSymbols()
                        .map(s -> DecimalNumberContexts.basic(
                                DecimalNumberContext.DEFAULT_NUMBER_DIGIT_COUNT,
                                s,
                                DECIMAL_NUMBER_CONTEXT.locale(),
                                DECIMAL_NUMBER_CONTEXT.mathContext()
                            )
                        ).orElse(DECIMAL_NUMBER_CONTEXT)
                ).setValue(value)
            );
        } else {
            result = cell.setFormula(
                formula.setValue(value)
            );
        }

        final TextNode formattedText = METADATA.spreadsheetFormatter(
            SPREADSHEET_FORMATTER_PROVIDER,
            PROVIDER_CONTEXT
        ).format(
            value,
            context
        ).orElseThrow(
            () -> new AssertionError("Failed to format " + CharSequences.quoteIfChars(value.get()))
        );

        return result.setOutput(
            Optional.of(
                style.replace(formattedText)
                    .root()
            )
        );
    }

    /**
     * Assumes the formula is syntactically correct and updates the cell.
     */
    private SpreadsheetFormula parseFormula(final SpreadsheetFormula formula,
                                            final SpreadsheetParser parser,
                                            final DateTimeContext dateTimeContext,
                                            final DecimalNumberContext decimalNumberContext) {
        final String text = formula.text();

        final SpreadsheetFormulaParserToken token =
            text.isEmpty() ?
                null :
                parser.parseText(
                        text,
                        SpreadsheetParserContexts.basic(
                            SpreadsheetColorContexts.spreadsheetMetadataDefaults(), // CanIndexedNamedColor
                            InvalidCharacterExceptionFactory.POSITION,
                            dateTimeContext,
                            ExpressionNumberContexts.basic(
                                EXPRESSION_NUMBER_KIND,
                                decimalNumberContext
                            ),
                            VALUE_SEPARATOR
                        )
                    )
                    .cast(SpreadsheetFormulaParserToken.class);
        SpreadsheetFormula parsedFormula = formula;
        if (null != token) {
            parsedFormula = parsedFormula.setToken(Optional.of(token));

            try {
                parsedFormula = parsedFormula.setExpression(
                    token.toExpression(
                        new FakeExpressionEvaluationContext() {

                            @Override
                            public int defaultYear() {
                                return DEFAULT_YEAR;
                            }

                            @Override
                            public ExpressionNumberKind expressionNumberKind() {
                                return EXPRESSION_NUMBER_KIND;
                            }

                            @Override
                            public MathContext mathContext() {
                                return METADATA.mathContext();
                            }

                            @Override
                            public int twoDigitYear() {
                                return TWO_DIGIT_YEAR;
                            }
                        }
                    )
                );
            } catch (final Exception fail) {
                parsedFormula = parsedFormula.setValue(
                    Optional.of(
                        SpreadsheetErrorKind.VALUE.setMessage(
                            fail.getMessage()
                        )
                    )
                );
            }
        }

        return parsedFormula;
    }

    private void loadCellStoreAndCheck(final SpreadsheetCellStore store,
                                       final SpreadsheetCell... cells) {
        this.checkEquals(
            Lists.of(cells),
            store.all(),
            () -> "loaded all SpreadsheetCellReferenceSet.parse in " + store
        );
    }

    private void loadLabelStoreAndCheck(final SpreadsheetLabelStore store,
                                        final SpreadsheetLabelMapping... mappings) {
        this.checkEquals(
            Lists.of(mappings),
            store.all(),
            () -> "loaded all label mappings in " + store
        );
    }

    private <E extends SpreadsheetExpressionReference & Comparable<E>> void loadReferencesAndCheck(final SpreadsheetExpressionReferencesStore<E> store,
                                                                                                   final E cell,
                                                                                                   final SpreadsheetCellReference... expected) {
        this.loadReferencesAndCheck(
            store,
            cell,
            Lists.of(expected)
        );
    }

    private <E extends SpreadsheetExpressionReference & Comparable<E>> void loadReferencesAndCheck(final SpreadsheetExpressionReferencesStore<E> store,
                                                                                                   final E cell,
                                                                                                   final List<SpreadsheetCellReference> expected) {
        this.checkEquals(
            expected,
            store.findValuesById(
                cell,
                0,
                Integer.MAX_VALUE
            ),
            () -> "references to " + cell
        );
    }

    private void findCellsWithReferenceAndCheck(final SpreadsheetCellReferencesStore store,
                                                final SpreadsheetCellReference cell,
                                                final SpreadsheetCellReference... expected) {
        this.checkEquals(
            Sets.of(expected),
            store.findValuesById(
                cell,
                0, // offset
                Integer.MAX_VALUE // count
            ),
            () -> "findCellsWithReference with " + cell
        );
    }

    private SpreadsheetCell cell(final String cell,
                                 final String formula) {
        return this.cell(
            SpreadsheetSelection.parseCell(cell),
            formula
        );
    }

    private SpreadsheetCell cell(final SpreadsheetCellReference cell,
                                 final String formula) {
        return this.cell(
            cell,
            SpreadsheetFormula.EMPTY
                .setText(formula)
        );
    }

    private SpreadsheetCell cell(final SpreadsheetCellReference cell,
                                 final SpreadsheetFormula formula) {
        return cell.setFormula(formula)
            .setStyle(STYLE);
    }

    private void addCellWatcherThrowsUOE(final SpreadsheetEngineContext context) {
        final SpreadsheetCellStore store = context.storeRepository()
            .cells();

        store.addStoreWatcher(
            new StoreWatcher<>() {
                @Override
                public void onValueChange(final Optional<SpreadsheetCell> previous,
                                          final Optional<SpreadsheetCell> next) {
                    throw new UnsupportedOperationException();
                }
            }
        );
    }

    private SpreadsheetCell loadCellAndFormulaAndNumberValueCheck(final SpreadsheetEngine engine,
                                                                  final SpreadsheetCellReference reference,
                                                                  final SpreadsheetEngineEvaluation evaluation,
                                                                  final SpreadsheetEngineContext context,
                                                                  final String formulaText,
                                                                  final Number value) {
        return this.loadCellAndFormulaTextAndErrorOrValueCheck(
            engine,
            reference,
            evaluation,
            context,
            formulaText,
            EXPRESSION_NUMBER_KIND.create(value)
        );
    }

    /**
     * Creates a {@link SpreadsheetStoreRepository} with TreeMap stores
     */
    private static SpreadsheetStoreRepository spreadsheetStoreRepository() {
        return SpreadsheetStoreRepositories.treeMap(
            SpreadsheetMetadataStores.fake()
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetEngineBasic> type() {
        return SpreadsheetEngineBasic.class;
    }

    @Override
    public String typeNameSuffix() {
        return "";
    }
}
