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

package walkingkooka.spreadsheet.convert.provider;

import walkingkooka.Binary;
import walkingkooka.Either;
import walkingkooka.collect.list.BooleanList;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.collect.list.SemiColonStringList;
import walkingkooka.collect.list.StringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.collect.map.Maps;
import walkingkooka.collect.set.Sets;
import walkingkooka.color.Color;
import walkingkooka.color.ColorProperties;
import walkingkooka.color.HslColor;
import walkingkooka.color.HsvColor;
import walkingkooka.color.RgbColor;
import walkingkooka.convert.Converter;
import walkingkooka.convert.Converters;
import walkingkooka.convert.provider.ConverterName;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.currency.CurrencyCode;
import walkingkooka.currency.CurrencyValue;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.datetime.LocalDateList;
import walkingkooka.datetime.LocalDateTimeList;
import walkingkooka.datetime.LocalTimeList;
import walkingkooka.environment.AuditInfo;
import walkingkooka.environment.Environment;
import walkingkooka.environment.EnvironmentValueName;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.logging.LoggerPath;
import walkingkooka.logging.LoggingLevel;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.math.NumberList;
import walkingkooka.net.AbsoluteUrl;
import walkingkooka.net.HasHostAddress;
import walkingkooka.net.MailToUrl;
import walkingkooka.net.RelativeUrl;
import walkingkooka.net.Url;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.header.CharsetName;
import walkingkooka.net.header.MediaType;
import walkingkooka.predicate.Predicates;
import walkingkooka.props.Properties;
import walkingkooka.spreadsheet.SpreadsheetStrings;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorSelector;
import walkingkooka.spreadsheet.convert.FakeSpreadsheetConverterContext;
import walkingkooka.spreadsheet.convert.SpreadsheetConverterContext;
import walkingkooka.spreadsheet.format.SpreadsheetText;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.SpreadsheetName;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelName;
import walkingkooka.spreadsheet.reference.SpreadsheetRowRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetRowReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.validation.SpreadsheetValidationReference;
import walkingkooka.spreadsheet.validation.form.SpreadsheetForms;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetError;
import walkingkooka.spreadsheet.value.SpreadsheetValueType;
import walkingkooka.storage.StorageBinary;
import walkingkooka.storage.StoragePath;
import walkingkooka.storage.StorageValue;
import walkingkooka.storage.StorageValueInfo;
import walkingkooka.storage.StorageValueInfoList;
import walkingkooka.template.TemplateValueName;
import walkingkooka.text.CharSequences;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;
import walkingkooka.text.MultiLineText;
import walkingkooka.tree.expression.Expression;
import walkingkooka.tree.expression.ExpressionNumber;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.expression.HasExpression;
import walkingkooka.tree.json.JsonArray;
import walkingkooka.tree.json.JsonBoolean;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonNull;
import walkingkooka.tree.json.JsonNumber;
import walkingkooka.tree.json.JsonObject;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.JsonString;
import walkingkooka.tree.json.pointer.JsonPointer;
import walkingkooka.tree.json.select.JsonSelector;
import walkingkooka.tree.text.Border;
import walkingkooka.tree.text.BoxEdge;
import walkingkooka.tree.text.Flag;
import walkingkooka.tree.text.Hyperlink;
import walkingkooka.tree.text.Image;
import walkingkooka.tree.text.Margin;
import walkingkooka.tree.text.Padding;
import walkingkooka.tree.text.Styleable;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStylePropertyName;
import walkingkooka.validation.ValidationCheckbox;
import walkingkooka.validation.ValidationChoice;
import walkingkooka.validation.ValidationChoiceList;
import walkingkooka.validation.ValidationError;
import walkingkooka.validation.ValidationErrorList;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.form.FormName;
import walkingkooka.validation.provider.ValidatorSelector;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Helper that may be used to validate a submitted {@link Converter} is able to convert required types.
 * Note if a {@link UnsupportedOperationException} is thrown, it will be rethrown and the converter test not marked as a
 * FAIL. This is useful particularly in tests which may be using a {@link FakeSpreadsheetConverterContext} with some
 * unimplemented methods.
 */
final class MissingConverterVerifier {

    private final static List<Class<?>> NUMBER_TYPES = Lists.of(
        ExpressionNumber.class,
        Byte.class,
        Short.class,
        Integer.class,
        Long.class,
        Float.class,
        Double.class,
        BigInteger.class,
        BigDecimal.class
    );

    static {
        final List<Class<?>> types = Lists.array();
        types.addAll(NUMBER_TYPES);
        types.remove(Byte.class);
        types.remove(Short.class);

        NUMBER_TYPES_WITHOUT_BYTE_SHORT = types;
    }

    private final static List<Class<?>> NUMBER_TYPES_WITHOUT_BYTE_SHORT;

    private final static Predicate<Object> IS_BIG_DECIMAL = (v) -> v instanceof BigDecimal;

    private final static Predicate<Object> IS_DOUBLE = (v) -> v instanceof Double;

    private final static LocalDate DATE = LocalDate.of(
        1999,
        12,
        31
    );

    private final static LocalTime TIME = LocalTime.of(
        12,
        58,
        0 // formatting patterns often dont include seconds.
    );

    private final static LocalTime TIME_WITH_SECONDS = LocalTime.of(
        12,
        58,
        59
    );

    // time component must be zero for non decimal number types
    private final static LocalDateTime DATE_TIME = LocalDateTime.of(
        DATE,
        TIME
    );

    private final static LocalDateTime DATE_TIME_MIDNIGHT = LocalDateTime.of(
        DATE,
        LocalTime.MIDNIGHT
    );

    // value constants..................................................................................................

    private final static String BOOLEAN_LIST_STRING = "TRUE, FALSE, true";

    private final static BooleanList BOOLEAN_LIST = BooleanList.EMPTY.setElements(
        Lists.of(
            true,
            false,
            true
        )
    );

    private final static CsvStringList CSV_STRING_LIST = CsvStringList.EMPTY.setElements(
        Lists.of(
            "Apple 1",
            "Banana 2"
        )
    );

    private final static Expression EXPRESSION = Expression.value("Expression String Value");

    private final static HasExpression HAS_EXPRESSION = SpreadsheetSelection.A1.setFormula(
        SpreadsheetFormula.EMPTY.setExpression(
            Optional.of(EXPRESSION)
        )
    );

    private final static LocalDateList LOCAL_DATE_LIST = LocalDateList.EMPTY.setElements(
        Lists.of(
            DATE,
            null
        )
    );

    private final static LocalDateTimeList LOCAL_DATE_TIME_LIST = LocalDateTimeList.EMPTY.setElements(
        Lists.of(
            DATE_TIME,
            null
        )
    );

    private final static LocalTimeList LOCAL_TIME_LIST = LocalTimeList.EMPTY.setElements(
        Lists.of(
            TIME,
            null
        )
    );

    private final static PipeStringList PIPE_STRING_LIST = PipeStringList.EMPTY.setElements(
        Lists.of(
            "Pipe 1",
            "Pipe 2"
        )
    );

    private final static SemiColonStringList SEMI_COLON_STRING_LIST = SemiColonStringList.EMPTY.setElements(
        Lists.of(
            "SemiColon 1",
            "SemiColon 2"
        )
    );

    private final static String STRING_LIST_TEXT = "Apple 1, Banana 2";

    private final static StringList STRING_LIST = StringList.EMPTY.setElements(
        Lists.of(
            "Apple 1",
            "Banana 2"
        )
    );

    private final static TsvStringList TSV_STRING_LIST = TsvStringList.EMPTY.setElements(
        Lists.of(
            "Apple 1",
            "Banana 2"
        )
    );

    private final static String TEXT = "Hello World Text 123";

    private final static Binary BINARY = Binary.with(
        "Hello World Binary".getBytes(StandardCharsets.UTF_8)
    );

    private final static Binary UNKNOWN_BINARY_FILE = Binary.with(
        new byte[] {
            0,
            1,
            2
        }
    );

    private final static Indentation INDENTATION = Indentation.SPACES2;

    private final static Indentation INDENTATION2 = Indentation.SPACES4;

    private final static String EXPRESSION_TEXT = "1+2";

    private final static JsonArray JSON_ARRAY = JsonNode.array()
        .append(true)
        .append(1);

    private final static JsonBoolean JSON_BOOLEAN = JsonNode.booleanNode(true);

    private final static JsonNull JSON_NULL = JsonNode.nullNode();

    private final static JsonNumber JSON_NUMBER = JsonNode.number(123);

    private final static JsonObject JSON_OBJECT = JsonNode.object()
        .set(
            JsonPropertyName.with("hello"),
            "world"
        );

    private final static JsonString JSON_STRING = JsonNode.string("HelloWorld");

    private final static JsonPointer JSON_POINTER = JsonPointer.parse("/json1/pointer2/");

    private final static JsonSelector JSON_SELECTOR = JsonSelector.parse("//*/json1/pointer2/.");

    private final static ColorProperties COLOR_PROPERTIES = ColorProperties.parse("hello=BLACK\n");
    private final static Properties PROPERTIES = Properties.parse("hello=world");

    private final static SpreadsheetCellReference CELL = SpreadsheetSelection.A1;
    private final static SpreadsheetCellRangeReference CELL_RANGE = SpreadsheetSelection.parseCellRange("B2:C3");
    private final static SpreadsheetColumnReference COLUMN = SpreadsheetSelection.parseColumn("A");
    private final static SpreadsheetColumnRangeReference COLUMN_RANGE = SpreadsheetSelection.parseColumnRange("B:C");
    private final static SpreadsheetRowReference ROW = SpreadsheetSelection.parseRow("1");
    private final static SpreadsheetRowRangeReference ROW_RANGE = SpreadsheetSelection.parseRowRange("2:3");

    private final static SpreadsheetLabelName LABEL = SpreadsheetSelection.labelName("Label123");
    private final static SpreadsheetError ERROR = SpreadsheetError.referenceNotFound(CELL);

    private final static SpreadsheetComparatorSelector COMPARATOR_SELECTOR = SpreadsheetComparatorSelector.parse("test-comparator");
    private final static ConverterSelector CONVERTER_SELECTOR = ConverterSelector.parse("test-converter");
    private final static CurrencyExchangeRaterSelector CURRENCY_EXCHANGE_RATER_SELECTOR = CurrencyExchangeRaterSelector.parse("test-currency-exchange-rater");
    private final static SpreadsheetFormatterSelector FUNCTION_SELECTOR = SpreadsheetFormatterSelector.parse("test-function");
    private final static SpreadsheetFormatterSelector FORMATTER_SELECTOR = SpreadsheetFormatterSelector.parse("test-formatter");
    private final static SpreadsheetParserSelector PARSER_SELECTOR = SpreadsheetParserSelector.parse("test-parser");
    private final static ValidatorSelector VALIDATOR_SELECTOR = ValidatorSelector.parse("test-validator");

    private final static AbsoluteUrl ABSOLUTE_URL = Url.parseAbsolute("https://example.com/123");
    private final static EmailAddress EMAIL_ADDRESS = EmailAddress.parse("user@example.com");
    private final static MailToUrl MAIL_TO_URL = Url.parseMailTo("mailto:user@example.com");
    private final static MediaType MEDIA_TYPE = MediaType.TEXT_PLAIN.setCharset(CharsetName.UTF_8);
    private final static RelativeUrl RELATIVE_URL = Url.parseRelative("/path1/path2?k1=v1#fragment111");

    private final static TextStyle STYLE = TextStyle.EMPTY.set(
        TextStylePropertyName.COLOR,
        Color.BLACK
    );
    private final static Border BORDER = Border.parse("BLACK SOLID 1.0px");

    private final static Margin MARGIN = TextStyle.EMPTY.setMargin(
        Optional.of(
            Margin.parse("1px")
        )
    ).margin(BoxEdge.ALL);

    private final static Padding PADDING = TextStyle.EMPTY.setPadding(
        Optional.of(
            Padding.parse("1px")
        )
    ).padding(BoxEdge.ALL);

    private final static  SpreadsheetText SPREADSHEET_TEXT = SpreadsheetText.EMPTY.setText("Text123");

    private final static Hyperlink HYPERLINK = Hyperlink.hyperlink(ABSOLUTE_URL);
    private final static Image IMAGE = Image.image(ABSOLUTE_URL);

    private final static SpreadsheetId SPREADSHEET_ID = SpreadsheetId.with(123);

    private final static SpreadsheetMetadata METADATA = SpreadsheetMetadata.EMPTY.set(
        SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
        SPREADSHEET_ID
    ).set(
        SpreadsheetMetadataPropertyName.SPREADSHEET_NAME,
        SpreadsheetName.with("Spreadsheet111")
    );

    private final static StoragePath STORAGE_PATH = StoragePath.parse("/path1/file2.txt");

    private final static StorageValue STORAGE_VALUE = StorageValue.with(
        STORAGE_PATH
    ).setValue(
        Optional.of("StorageValue123")
    );

    private final static StoragePath STORAGE_PATH_BINARY = StoragePath.parse("/file.bin");
    private final static StorageBinary STORAGE_BINARY_UNKNOWN_BINARY = StorageBinary.with(
        STORAGE_PATH_BINARY,
        UNKNOWN_BINARY_FILE
    );

    private final static StoragePath STORAGE_PATH_CSV = StoragePath.parse("/file.csv");

    private final static StoragePath STORAGE_PATH_ENVIRONMENT = StoragePath.parse("/EnvironmentContext.env");

    private final static StoragePath STORAGE_PATH_EXPRESSION = StoragePath.parse("/formula.expression.txt");

    private final static StoragePath STORAGE_PATH_TXT = StoragePath.parse("/file1.file2.txt");

    private final static StoragePath STORAGE_PATH_JSON = StoragePath.parse("/file1/file2.json");

    private final static StoragePath STORAGE_PATH_PIPE_STRING_LIST = StoragePath.parse("/file1/file2.psv");

    private final static StoragePath STORAGE_PATH_PROPERTIES = StoragePath.parse("/file1/file2.properties");

    private final static StoragePath STORAGE_PATH_SEMI_COLON_STRING_LIST = StoragePath.parse("/file1/file2.ssv");

    private final static StoragePath STORAGE_PATH_TSV = StoragePath.parse("/file.tsv");

    private final static StorageValue STORAGE_VALUE_BINARY = StorageValue.with(STORAGE_PATH_BINARY)
        .setValue(
            Optional.of(BINARY)
        );

    private final static StorageBinary STORAGE_BINARY_BINARY = StorageBinary.with(
        STORAGE_PATH_BINARY,
        BINARY
    );

    private final static AuditInfo AUDIT_INFO = AuditInfo.create(
        EMAIL_ADDRESS,
        DATE_TIME
    );

    private final static FormName FORM_NAME = FormName.with("Form123");

    private final static ValidationChoiceList VALIDATION_CHOICE_LIST = ValidationChoiceList.EMPTY.setElements(
        Lists.of(
            ValidationChoice.with(
                "Choice1",
                Optional.of(111)
            ),
            ValidationChoice.with(
                "Choice2",
                Optional.of(222
                )
            )
        )
    );

    private final static ValidationError<SpreadsheetValidationReference> VALIDATION_ERROR = SpreadsheetForms.error(CELL)
        .setMessage("Error message 123");

    private final static ValidationErrorList<SpreadsheetValidationReference> VALIDATION_ERROR_LIST = SpreadsheetForms.errorList()
        .concat(
            VALIDATION_ERROR
        );

    private final static Predicate<Object> IS_BINARY = v -> v instanceof Binary;

    private final static Predicate<Object> IS_CURRENCY_VALUE = v -> v instanceof CurrencyValue;

    private final static Predicate<Object> IS_DATE = v -> v instanceof LocalDate;

    private final static Predicate<Object> IS_ERROR = v -> v instanceof SpreadsheetError;

    private final static Predicate<Object> IS_EXPRESSION = v -> v instanceof Expression;

    private final static Predicate<Object> IS_JSON = v -> v instanceof JsonNode;

    private final static Predicate<Object> IS_LOCAL_DATE_TIME_LIST = v -> v instanceof LocalDateTimeList;

    private final static Predicate<Object> IS_NOT_NULL = v -> null != v;

    private final static Predicate<Object> IS_NUMBER = v -> v instanceof Number;

    private final static Predicate<Object> IS_NUMBER_LIST = v -> v instanceof NumberList;

    private final static Predicate<Object> IS_STORAGE_BINARY = v -> v instanceof StorageBinary;

    private final static Predicate<Object> IS_STORAGE_VALUE = v -> v instanceof StorageValue;

    private final static Predicate<Object> IS_STRING = v -> v instanceof String;

    private final static Predicate<Object> IS_TIME = v -> v instanceof LocalTime;

    private final static Predicate<Object> IS_VALIDATION_CHECKBOX = v -> v instanceof ValidationCheckbox;

    private final static Predicate<Object> IS_VALIDATION_CHOICE = v -> v instanceof ValidationChoice;

    /**
     * Note no tests actually involve converting {@link CharSequence} to something else, because marshalling
     * does not support the {@link CharSequence} interface types like {@link StringBuilder} etc.
     */
    static Set<MissingConverter> verify(final Converter<SpreadsheetConverterContext> converter,
                                        final SpreadsheetMetadataPropertyName<ConverterSelector> propertyName,
                                        final SpreadsheetConverterContext context) {
        Objects.requireNonNull(converter, "converter");
        Objects.requireNonNull(propertyName, "propertyName");
        Objects.requireNonNull(context, "context");

        return context.logEnterAndExit(
            CONVERTER_VERIFIER_LOGGER,
            () -> {
                if (context.isInfoEnabled()) {
                    context.info(propertyName + ": " + converter);
                }
                final Set<MissingConverter> missingConverters = verify0(
                    converter,
                    propertyName,
                    context
                );
                if (context.isInfoEnabled()) {
                    context.info(propertyName + ": " + converter + " " + missingConverters.size() + "=" + missingConverters);
                }

                return missingConverters;
            }
        );
    }

    private final static LoggerPath CONVERTER_VERIFIER_LOGGER = LoggerPath.parse("converter.verify");

    private static Set<MissingConverter> verify0(final Converter<SpreadsheetConverterContext> converter,
                                                 final SpreadsheetMetadataPropertyName<ConverterSelector> propertyName,
                                                 final SpreadsheetConverterContext context) {
        final boolean formatting = SpreadsheetMetadataPropertyName.FORMATTING_CONVERTER.equals(propertyName);
        final boolean formula = SpreadsheetMetadataPropertyName.FORMULA_CONVERTER.equals(propertyName);
        final boolean query = SpreadsheetMetadataPropertyName.QUERY_CONVERTER.equals(propertyName);
        final boolean scripting = SpreadsheetMetadataPropertyName.SCRIPTING_CONVERTER.equals(propertyName);
        final boolean sort = SpreadsheetMetadataPropertyName.SORT_CONVERTER.equals(propertyName);
        final boolean validation = SpreadsheetMetadataPropertyName.VALIDATION_CONVERTER.equals(propertyName);

        final MissingConverterVerifier verifier = new MissingConverterVerifier(
            converter,
            context
        );

        final Charset charset = context.charset();

        final CurrencyCode currencyCode = context.currencyCode();

        final Currency currency = context.currencyForCurrencyCodeOrFail(currencyCode);

        final DateTimeSymbols dateTimeSymbols = context.dateTimeSymbols();

        final DecimalNumberSymbols decimalNumberSymbols = context.decimalNumberSymbols();

        final Indentation indentation = context.indentation();

        final ExpressionNumberKind expressionNumberKind = context.expressionNumberKind();

        final LineEnding lineEnding = context.lineEnding();

        final Locale locale = context.locale();
        final LocaleLanguageTag languageTag = LocaleLanguageTag.fromLocale(locale);

        final ValueType valueType = ValueType.TEXT;

        final SpreadsheetCell spreadsheetCell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1+2+3")
                .setValueType(
                    Optional.of(valueType)
                )
        ).setCurrencyExchangeRater(
            Optional.of(CURRENCY_EXCHANGE_RATER_SELECTOR)
        ).setDateTimeSymbols(
            Optional.of(dateTimeSymbols)
        ).setDecimalNumberSymbols(
            Optional.of(decimalNumberSymbols)
        ).setFormatter(
            Optional.of(FORMATTER_SELECTOR)
        ).setLocale(
            Optional.of(locale)
        ).setParser(
            Optional.of(PARSER_SELECTOR)
        ).setValidator(
            Optional.of(VALIDATOR_SELECTOR)
        ).setStyle(STYLE);

        // boolean......................................................................................................
        verifier.addIfConversionFail(
            Lists.of(
                0,
                expressionNumberKind.zero(),
                SpreadsheetStrings.BOOLEAN_FALSE
            ),
            Boolean.class,
            SpreadsheetConvertersConverterProvider.BOOLEAN,
            false
        );

        verifier.addIfConversionFail(
            Lists.of(
                1,
                expressionNumberKind.one(),
                SpreadsheetStrings.BOOLEAN_TRUE
            ),
            Boolean.class,
            SpreadsheetConvertersConverterProvider.BOOLEAN,
            true
        );

        verifier.addIfConversionFailTest(
            Lists.of(
                SpreadsheetStrings.BOOLEAN_TRUE,
                SpreadsheetStrings.BOOLEAN_FALSE
            ),
            String.class,
            SpreadsheetConvertersConverterProvider.BOOLEAN,
            IS_STRING
        );

        // collection-to-list...........................................................................................
        {
            verifier.addIfConversionFail(
                (Object)
                    new ArrayList<>(BOOLEAN_LIST),
                BooleanList.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO_LIST, // COLLECTION_TO_LIST
                BOOLEAN_LIST
            );

            verifier.addIfConversionFail(
                (Object)
                    new ArrayList<>(CSV_STRING_LIST),
                CsvStringList.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO_LIST, // COLLECTION_TO_LIST
                CSV_STRING_LIST
            );

            verifier.addIfConversionFail(
                (Object)
                    new ArrayList<>(LOCAL_DATE_LIST),
                LocalDateList.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO_LIST, // COLLECTION_TO_LIST
                LOCAL_DATE_LIST
            );

            verifier.addIfConversionFail(
                (Object)
                    new ArrayList<>(LOCAL_DATE_TIME_LIST),
                LocalDateTimeList.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO_LIST, // COLLECTION_TO_LIST
                LOCAL_DATE_TIME_LIST
            );

            verifier.addIfConversionFail(
                (Object)
                    new ArrayList<>(LOCAL_TIME_LIST),
                LocalTimeList.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO_LIST, // COLLECTION_TO_LIST
                LOCAL_TIME_LIST
            );

            {
                final List<Number> numberList = Lists.of(
                    expressionNumberKind.create(1),
                    expressionNumberKind.create(22),
                    expressionNumberKind.create(333.5),
                    null
                );
                verifier.addIfConversionFailTest(
                    numberList,
                    NumberList.class,
                    SpreadsheetConvertersConverterProvider.COLLECTION_TO_LIST, // COLLECTION_TO_LIST
                    IS_NUMBER_LIST
                );
            }

            verifier.addIfConversionFail(
                (Object)
                    new ArrayList<>(STRING_LIST),
                StringList.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO_LIST, // COLLECTION_TO_LIST
                STRING_LIST
            );
        }

        // collection-to................................................................................................
        {
            verifier.addIfConversionFail(
                (Object)
                    Lists.of(
                    false
                    ),
                Boolean.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO, // COLLECTION_TO
                false
            );

            verifier.addIfConversionFail(
                (Object)
                    Lists.of(
                    true
                    ),
                Boolean.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO, // COLLECTION_TO
                true
            );

            verifier.addIfConversionFailTest(
                (Object)
                    Lists.of(
                    123
                    ),
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO, // COLLECTION_TO
                IS_NUMBER
            );

            verifier.addIfConversionFail(
                (Object)
                    Lists.of(DATE),
                LocalDate.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO, // COLLECTION_TO
                DATE
            );

            verifier.addIfConversionFail(
                (Object)
                    Lists.of(DATE_TIME),
                LocalDateTime.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO, // COLLECTION_TO
                DATE_TIME
            );

            verifier.addIfConversionFail(
                (Object)
                    Lists.of(
                    "Hello"
                    ),
                String.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO, // COLLECTION_TO
                "[Hello]"
            );

            verifier.addIfConversionFail(
                (Object)
                    Lists.of(TIME),
                LocalTime.class,
                SpreadsheetConvertersConverterProvider.COLLECTION_TO, // COLLECTION_TO
                TIME
            );
        }

        // color........................................................................................................
        if (formatting || formula || scripting) {
            // color-to-color...........................................................................................
            verifier.addIfConversionFail(
                Color.BLACK,
                HslColor.class,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_COLOR
                Color.BLACK.toHsl()
            );

            verifier.addIfConversionFail(
                Color.BLACK,
                HsvColor.class,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_COLOR
                Color.BLACK.toHsv()
            );

            verifier.addIfConversionFail(
                Color.BLACK,
                RgbColor.class,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_COLOR
                Color.BLACK
            );

            // color-to-number..........................................................................................
            verifier.addIfConversionFailTest(
                Color.BLACK,
                NUMBER_TYPES_WITHOUT_BYTE_SHORT,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_NUMBER
                IS_NUMBER
            );

            final RgbColor rgbWithAlpha = Color.parseRgb("#12345678");
            final RgbColor rgb = Color.parseRgb("#123456");

            verifier.addIfConversionFailTest(
                rgbWithAlpha.alpha(),
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_NUMBER
                IS_NUMBER
            );

            verifier.addIfConversionFailTest(
                rgbWithAlpha.red(),
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_NUMBER
                IS_NUMBER
            );

            verifier.addIfConversionFailTest(
                rgbWithAlpha.green(),
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_NUMBER
                IS_NUMBER
            );

            verifier.addIfConversionFailTest(
                rgbWithAlpha.blue(),
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.COLOR, // COLOR_TO_NUMBER
                IS_NUMBER
            );

            // number-to-color..........................................................................................

            final int colorIndex = 12;

            verifier.addIfConversionFail(
                colorIndex,
                Color.class,
                SpreadsheetConvertersConverterProvider.NUMBER_TO_COLOR,
                context.indexedColor(colorIndex)
            );

            verifier.addIfConversionFail(
                rgb.value(),
                Color.class,
                SpreadsheetConvertersConverterProvider.NUMBER_TO_COLOR,
                rgb
            );

            verifier.addIfConversionFail(
                rgb.value(),
                RgbColor.class,
                SpreadsheetConvertersConverterProvider.NUMBER_TO_COLOR,
                rgb
            );

            // text-to-color............................................................................................
            final String color = "#123456";

            verifier.addIfConversionFail(
                color,
                Color.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_COLOR,
                Color.parseRgb(color)
            );

            // to-color-properties......................................................................................
            verifier.addIfConversionFail(
                COLOR_PROPERTIES.text(),
                ColorProperties.class,
                SpreadsheetConvertersConverterProvider.TO_COLOR_PROPERTIES,
                COLOR_PROPERTIES
            );
        }

        // currency.....................................................................................................
        {
            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    currencyCode.value(),
                    CurrencyCode.class,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // to-currency
                    currencyCode
                );

                verifier.addIfConversionFail(
                    currencyCode.value(),
                    Currency.class,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // text-to-currency
                    currency
                );

                verifier.addIfConversionFail(
                    currencyCode.value(),
                    CurrencyCode.class,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // text-to-currency-code
                    currencyCode
                );

                verifier.addIfConversionFailTest(
                    CurrencyValue.with(
                        1,
                        currencyCode
                    ),
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // currency-value-to-number
                    IS_NUMBER
                );

                verifier.addIfConversionFailTest(
                    CurrencyValue.with(
                        2L,
                        currencyCode
                    ),
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // currency-value-to-number
                    IS_NUMBER
                );

                verifier.addIfConversionFailTest(
                    CurrencyValue.with(
                        3.0f,
                        currencyCode
                    ),
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // currency-value-to-number
                    IS_NUMBER
                );

                verifier.addIfConversionFailTest(
                    CurrencyValue.with(
                        4.0f,
                        currencyCode
                    ),
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // currency-value-to-number
                    IS_NUMBER
                );

                verifier.addIfConversionFailTest(
                    Lists.of(
                        "AUD 1.5",
                        "1.5 AUD",
                        "1.5"
                    ),
                    CurrencyValue.class,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // text-to-currency-value
                    IS_CURRENCY_VALUE
                );

                verifier.addIfConversionFail(
                    currencyCode,
                    Currency.class,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // currency-code-to-currency
                    currency
                );

                verifier.addIfConversionFailTest(
                    Lists.of(
                        1,
                        1.5,
                        expressionNumberKind.create(2.75)
                    ),
                    CurrencyValue.class,
                    SpreadsheetConvertersConverterProvider.CURRENCY, // number-to-currency-value
                    IS_CURRENCY_VALUE
                );
            }
        }

        // date-time....................................................................................................
        {
            // date -> dateTime & number & text & time
            final long dateOffset = context.spreadsheetMetadataOrFail()
                .getOrFail(SpreadsheetMetadataPropertyName.DATE_OFFSET);
            final long dateNumberValue = 36525 - dateOffset + Converters.EXCEL_1900_DATE_SYSTEM_OFFSET;
            final double timeNumberValue = 1.0 * TIME.toSecondOfDay() / (24 * 60 * 60);
            final double dateTimeNumberValue = dateNumberValue + timeNumberValue;

            verifier.addIfConversionFail(
                DATE,
                Boolean.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                true
            );

            verifier.addIfConversionFail(
                DATE,
                LocalDateTime.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                LocalDateTime.of(
                    DATE,
                    LocalTime.MIDNIGHT
                )
            );

            verifier.addIfConversionFail(
                DATE,
                BigDecimal.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                BigDecimal.valueOf(dateNumberValue)
            );

            verifier.addIfConversionFail(
                DATE,
                BigInteger.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                BigInteger.valueOf(dateNumberValue)
            );

            verifier.addIfConversionFail(
                DATE,
                Double.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (double)dateNumberValue
            );

            verifier.addIfConversionFail(
                DATE,
                Float.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (float)dateNumberValue
            );

            verifier.addIfConversionFail(
                DATE,
                Long.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (long)dateNumberValue
            );

            verifier.addIfConversionFail(
                DATE,
                ExpressionNumber.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                expressionNumberKind.create(dateNumberValue)
            );

            verifier.addIfConversionFailTest(
                DATE,
                String.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                IS_STRING
            );

            // datetime ->

            verifier.addIfConversionFail(
                DATE_TIME,
                Boolean.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                true
            );

            verifier.addIfConversionFail(
                DATE_TIME_MIDNIGHT,
                LocalDate.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                DATE
            );

            verifier.addIfConversionFailTest(
                DATE_TIME,
                BigDecimal.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                IS_BIG_DECIMAL
            );

            verifier.addIfConversionFail(
                DATE_TIME_MIDNIGHT,
                BigInteger.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                BigInteger.valueOf((int)dateNumberValue)
            );

            verifier.addIfConversionFailTest(
                DATE_TIME,
                Double.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                IS_DOUBLE
            );

            verifier.addIfConversionFail(
                DATE_TIME,
                Float.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (float)dateTimeNumberValue
            );

            verifier.addIfConversionFail(
                DATE_TIME_MIDNIGHT,
                Long.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (long)dateNumberValue
            );

            verifier.addIfConversionFail(
                DATE_TIME_MIDNIGHT,
                ExpressionNumber.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                expressionNumberKind.create(dateNumberValue)
            );

            verifier.addIfConversionFailTest(
                DATE_TIME,
                String.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                IS_STRING
            );

            // text -> number
            verifier.addIfConversionFailTest(
                "123",
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                IS_NUMBER
            );

            // text -> date
            verifier.addIfConversionFailTest(
                "1999/12/31",
                LocalDate.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                IS_DATE
            );

            // text -> dateTime
            verifier.addIfConversionFail(
                "1999/12/31 12:58",
                LocalDateTime.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                DATE_TIME
            );

            // text -> time
            verifier.addIfConversionFail(
                "12:58",
                LocalTime.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                TIME
            );

            // text -> time
            verifier.addIfConversionFail(
                "12:58:59",
                LocalTime.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                TIME_WITH_SECONDS
            );

            // time ->
            verifier.addIfConversionFail(
                TIME,
                Boolean.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                true
            );
            
            verifier.addIfConversionFail(
                TIME,
                BigDecimal.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                BigDecimal.valueOf(timeNumberValue)
            );

            verifier.addIfConversionFail(
                LocalTime.MIDNIGHT,
                BigInteger.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                BigInteger.ZERO
            );

            verifier.addIfConversionFail(
                TIME,
                Double.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (double)timeNumberValue
            );

            verifier.addIfConversionFail(
                TIME,
                Float.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (float)timeNumberValue
            );

            verifier.addIfConversionFail(
                LocalTime.MIDNIGHT,
                Long.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                0L
            );

            verifier.addIfConversionFail(
                LocalTime.MIDNIGHT,
                Short.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                (short)0
            );

            verifier.addIfConversionFail(
                TIME,
                ExpressionNumber.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                expressionNumberKind.create(timeNumberValue)
            );

            verifier.addIfConversionFailTest(
                DATE_TIME,
                String.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME,
                IS_STRING
            );
        }

        // date-time-symbols............................................................................................
        {
            verifier.addIfConversionFail(
                locale,
                DateTimeSymbols.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME_SYMBOLS, // DATE_TIME_SYMBOLS
                dateTimeSymbols
            );

            verifier.addIfConversionFail(
                spreadsheetCell,
                DateTimeSymbols.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME_SYMBOLS, // DATE_TIME_SYMBOLS
                dateTimeSymbols
            );

            verifier.addIfConversionFail(
                dateTimeSymbols.properties(),
                DateTimeSymbols.class,
                SpreadsheetConvertersConverterProvider.DATE_TIME_SYMBOLS, // DATE_TIME_SYMBOLS
                dateTimeSymbols
            );
        }

        // decimal-number-symbols............................................................................................
        {
            verifier.addIfConversionFail(
                spreadsheetCell,
                DecimalNumberSymbols.class,
                SpreadsheetConvertersConverterProvider.DECIMAL_NUMBER_SYMBOLS, // DECIMAL_NUMBER_SYMBOLS
                spreadsheetCell.decimalNumberSymbols()
                    .get()
            );

            verifier.addIfConversionFail(
                locale,
                DecimalNumberSymbols.class,
                SpreadsheetConvertersConverterProvider.DECIMAL_NUMBER_SYMBOLS, // DECIMAL_NUMBER_SYMBOLS
                decimalNumberSymbols
            );

            verifier.addIfConversionFail(
                decimalNumberSymbols.properties(),
                DecimalNumberSymbols.class,
                SpreadsheetConvertersConverterProvider.DECIMAL_NUMBER_SYMBOLS, // DECIMAL_NUMBER_SYMBOLS
                decimalNumberSymbols
            );
        }

        // environment..................................................................................................
        {
            if (formatting || formula || scripting) {
                final Environment environment = Environment.empty();

                verifier.addIfConversionFail(
                    environment,
                    Environment.class,
                    SpreadsheetConvertersConverterProvider.ENVIRONMENT // TEXT_TO_ENVIRONMENT_VALUE_NAME
                );

                verifier.addIfConversionFail(
                    EnvironmentValueName.CURRENCY.value(),
                    EnvironmentValueName.class,
                    SpreadsheetConvertersConverterProvider.TEXT_TO_ENVIRONMENT_VALUE_NAME,
                    EnvironmentValueName.CURRENCY
                );

                final String environmentString = EnvironmentValueName.CHARSET + "=" + charset.name() + lineEnding +
                    EnvironmentValueName.CURRENCY + "=" + currencyCode + lineEnding;

                verifier.addIfConversionFail(
                    Environment.empty()
                        .set(
                            EnvironmentValueName.CHARSET,
                            charset
                        ).set(
                            EnvironmentValueName.CURRENCY,
                            Currency.getInstance(
                                currencyCode.value()
                            )
                        ),
                    String.class,
                    SpreadsheetConvertersConverterProvider.ENVIRONMENT,
                    environmentString
                );

                verifier.addIfConversionFail(
                    Environment.empty()
                        .set(
                            EnvironmentValueName.CHARSET,
                            charset
                        ).set(
                            EnvironmentValueName.CURRENCY,
                            Currency.getInstance(
                                currencyCode.value()
                            )
                        ),
                    Binary.class,
                    SpreadsheetConvertersConverterProvider.ENVIRONMENT,
                    Binary.with(
                        environmentString.getBytes(charset)
                    )
                );

                verifier.addIfConversionFail(
                    EnvironmentValueName.CURRENCY + "=" + currencyCode,
                    Environment.class,
                    SpreadsheetConvertersConverterProvider.TEXT_TO_ENVIRONMENT,
                    Environment.empty()
                        .set(
                            EnvironmentValueName.CURRENCY,
                            Currency.getInstance(
                                currencyCode.value()
                            )
                        )
                );
            }
        }

        // error........................................................................................................
        {
            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    ERROR,
                    SpreadsheetError.class,
                    SpreadsheetConvertersConverterProvider.VALUE
                );
            }
        }

        // expression...................................................................................................
        {
            if (formatting || formula || query || scripting || validation) {
                verifier.addIfConversionFailTest(
                    "1+sum(2)",
                    Expression.class,
                    SpreadsheetConvertersConverterProvider.EXPRESSION,
                    IS_EXPRESSION
                );

                verifier.addIfConversionFail(
                    HAS_EXPRESSION,
                    Expression.class,
                    SpreadsheetConvertersConverterProvider.EXPRESSION,
                    EXPRESSION
                );
            }
        }

        // json.........................................................................................................
        if (formatting || formula || scripting | validation) {
                verifier.addIfConversionFailTest(
                    "Hello",
                    Lists.of(
                        JsonNode.class,
                        JsonArray.class,
                        JsonBoolean.class,
                        JsonNumber.class,
                        JsonString.class,
                        JsonObject.class
                    ),
                    SpreadsheetConvertersConverterProvider.JSON, // TO_JSON,
                    IS_JSON
                );

                verifier.addIfConversionFail(
                    JSON_ARRAY.toString(),
                    JsonNode.class,
                    SpreadsheetConvertersConverterProvider.JSON,
                    JSON_ARRAY
                );

                verifier.addIfConversionFail(
                    JSON_ARRAY.toString(),
                    JsonArray.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_ARRAY
                );

                verifier.addIfConversionFail(
                    JSON_BOOLEAN.toString(),
                    JsonNode.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_BOOLEAN
                );

                verifier.addIfConversionFail(
                    JSON_BOOLEAN.toString(),
                    JsonBoolean.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_BOOLEAN
                );

                verifier.addIfConversionFail(
                    JSON_NULL.toString(),
                    JsonNode.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_NULL
                );

                verifier.addIfConversionFail(
                    JSON_NULL.toString(),
                    JsonNull.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_NULL
                );

                verifier.addIfConversionFail(
                    JSON_NUMBER.toString(),
                    JsonNode.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_NUMBER
                );

                verifier.addIfConversionFail(
                    JSON_NUMBER.toString(),
                    JsonNumber.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_NUMBER
                );

                verifier.addIfConversionFail(
                    JSON_OBJECT.toString(),
                    JsonNode.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_OBJECT
                );

                verifier.addIfConversionFail(
                    JSON_OBJECT.toString(),
                    JsonString.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_OBJECT
                );

                verifier.addIfConversionFail(
                    JSON_STRING.toString(),
                    JsonNode.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_STRING
                );

                verifier.addIfConversionFail(
                    JSON_STRING.toString(),
                    JsonString.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToJsonNode
                    JSON_STRING
                );

                verifier.addIfConversionFail(
                    context.marshall(spreadsheetCell)
                        .toString(),
                    SpreadsheetCell.class,
                    SpreadsheetConvertersConverterProvider.JSON, // textToObject
                    spreadsheetCell
                );

                // to-json-pointer..........................................................................................
                verifier.addIfConversionFail(
                    JSON_POINTER.toString(),
                    JsonPointer.class,
                    SpreadsheetConvertersConverterProvider.JSON, // TO_JSON,
                    JSON_POINTER
                );

                // to-json-selector..........................................................................................
                verifier.addIfConversionFail(
                    JSON_SELECTOR.toString(),
                    JsonSelector.class,
                    SpreadsheetConvertersConverterProvider.JSON, // TO_JSON,
                    JSON_SELECTOR
                );
            }

        // locale.......................................................................................................
        if (formatting || formula || query || scripting) {
            verifier.addIfConversionFail(
                Lists.of(
                    locale.toLanguageTag(),
                    locale
                ),
                DateTimeSymbols.class,
                SpreadsheetConvertersConverterProvider.LOCALE, // DATE_TIME_SYMBOLS
                dateTimeSymbols
            );

            verifier.addIfConversionFail(
                Lists.of(
                    locale.toLanguageTag(),
                    locale
                ),
                DecimalNumberSymbols.class,
                SpreadsheetConvertersConverterProvider.LOCALE, // DECIMAL_NUMBER_SYMBOLS
                decimalNumberSymbols
            );

            // text-to-locale...............................................................................................
            verifier.addIfConversionFail(
                locale.toLanguageTag(),
                Locale.class,
                SpreadsheetConvertersConverterProvider.LOCALE, // TEXT_TO_LOCALE
                locale
            );

            verifier.addIfConversionFail(
                Lists.of(
                    locale,
                    spreadsheetCell
                ),
                Locale.class,
                SpreadsheetConvertersConverterProvider.LOCALE, // TEXT_TO_LOCALE
                locale
            );

            // text-to-locale-language-tag..............................................................................
            verifier.addIfConversionFail(
                languageTag.value(),
                LocaleLanguageTag.class,
                SpreadsheetConvertersConverterProvider.LOCALE, // text-to-locale-language-tag
                languageTag
            );

            verifier.addIfConversionFail(
                Lists.of(
                    locale,
                    spreadsheetCell
                ),
                LocaleLanguageTag.class,
                SpreadsheetConvertersConverterProvider.LOCALE, // text-to-locale-language-tag
                languageTag
            );
        }

        // logging...................................................................................................
        {
            if (scripting) {
                verifier.addIfConversionFail(
                    "DEBUG",
                    LoggingLevel.class,
                    SpreadsheetConvertersConverterProvider.LOGGING,
                    LoggingLevel.DEBUG
                );

                verifier.addIfConversionFail(
                    "INFO",
                    LoggingLevel.class,
                    SpreadsheetConvertersConverterProvider.LOGGING,
                    LoggingLevel.INFO
                );
            }
        }

        // net..........................................................................................................
        {
            if (formatting | formula | query | scripting) {
                verifier.addIfConversionFail2(
                    Lists.of(
                        ABSOLUTE_URL.text(),
                        MAIL_TO_URL.text(),
                        RELATIVE_URL.text()
                    ),
                    Url.class,
                    SpreadsheetConvertersConverterProvider.NET,
                    Url::parse
                );

                verifier.addIfConversionFail(
                    EMAIL_ADDRESS.text(),
                    EmailAddress.class,
                    SpreadsheetConvertersConverterProvider.NET,
                    EMAIL_ADDRESS
                );

                verifier.addIfConversionFail(
                    MEDIA_TYPE.toString(),
                    MediaType.class,
                    SpreadsheetConvertersConverterProvider.NET,
                    MEDIA_TYPE
                );

                verifier.addIfConversionFail(
                    ABSOLUTE_URL.text(),
                    HasHostAddress.class,
                    SpreadsheetConvertersConverterProvider.NET,
                    ABSOLUTE_URL
                );

                verifier.addIfConversionFail(
                    EMAIL_ADDRESS.text(),
                    HasHostAddress.class,
                    SpreadsheetConvertersConverterProvider.NET,
                    EMAIL_ADDRESS
                );

                verifier.addIfConversionFail(
                    MAIL_TO_URL.text(),
                    HasHostAddress.class,
                    SpreadsheetConvertersConverterProvider.NET,
                    MAIL_TO_URL
                );
            }
        }

        // number.......................................................................................................
        {
            // null-to-number...........................................................................................
            if (formula || formatting || scripting) {
                verifier.addIfConversionFailTest(
                    (Object) null, // dont want List overload
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.NUMBER,
                    IS_NUMBER
                );
            }

            // number-to-number.........................................................................................
            verifier.addIfConversionFailTest(
                1,
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.NUMBER,
                IS_NUMBER
            );
        }

        // optional-to..................................................................................................
        {
            verifier.addIfConversionFail(
                Optional.empty(),
                Boolean.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                (Object)null
            );

            verifier.addIfConversionFail(
                Optional.of(false),
                Boolean.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                false
            );

            verifier.addIfConversionFail(
                Optional.of(true),
                Boolean.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                true
            );

            verifier.addIfConversionFailTest(
                Optional.of(
                    123
                ),
                NUMBER_TYPES,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                IS_NUMBER
            );

            verifier.addIfConversionFail(
                Optional.of(DATE),
                LocalDate.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                DATE
            );

            verifier.addIfConversionFail(
                Optional.of(DATE_TIME),
                LocalDateTime.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO,// OPTIONAL_TO
                DATE_TIME
            );

            verifier.addIfConversionFail(
                Optional.of(DATE_TIME),
                LocalDateTimeList.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                LocalDateTimeList.EMPTY.concat(DATE_TIME)
            );

            verifier.addIfConversionFail(
                Optional.of(
                    "Hello"
                ),
                String.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                "Optional[Hello]"
            );

            verifier.addIfConversionFail(
                Optional.of(TIME),
                LocalTime.class,
                SpreadsheetConvertersConverterProvider.OPTIONAL_TO, // OPTIONAL_TO
                TIME
            );
        }
        
        // plugins......................................................................................................
        {
            // has-spreadsheet-formatter-selector.......................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    spreadsheetCell,
                    SpreadsheetFormatterSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS,
                    spreadsheetCell.formatterSelector()
                        .orElse(null)
                );
            }

            // has-spreadsheet-parser-selector..........................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    spreadsheetCell,
                    SpreadsheetParserSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS,
                    spreadsheetCell.parserSelector()
                        .orElse(null)
                );
            }

            // has-validation-selector..................................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    spreadsheetCell,
                    ValidatorSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS,
                    spreadsheetCell.validator()
                        .orElse(null)
                );
            }

            // text-to-converter-selector..............................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    CONVERTER_SELECTOR.text(),
                    ConverterSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS, // TEXT_TO_CONVERTER_SELECTOR
                    CONVERTER_SELECTOR
                );
            }

            // text-to-currency-exchange-rater-selector.................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    CURRENCY_EXCHANGE_RATER_SELECTOR.text(),
                    CurrencyExchangeRaterSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS, // TEXT_TO_CURRENCY_EXCHANGE_RATER_SELECTOR
                    CURRENCY_EXCHANGE_RATER_SELECTOR
                );
            }

            // text-to-expression-function-selector...................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    FUNCTION_SELECTOR.text(),
                    SpreadsheetFormatterSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS, // TEXT_TO_EXPRESSION_FUNCTION_SELECTOR
                    FUNCTION_SELECTOR
                );
            }

            // text-to-spreadsheet-comparator-selector..................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    COMPARATOR_SELECTOR.text(),
                    SpreadsheetComparatorSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS, // TEXT_TO_SPREADSHEET_COMPARATOR_SELECTOR
                    COMPARATOR_SELECTOR
                );
            }
            
            // text-to-spreadsheet-formatter-selector...................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    FORMATTER_SELECTOR.text(),
                    SpreadsheetFormatterSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS, // TEXT_TO_SPREADSHEET_FORMATTER_SELECTOR
                    FORMATTER_SELECTOR
                );
            }
            
            // text-to-spreadsheet-parser-selector......................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    PARSER_SELECTOR.text(),
                    SpreadsheetParserSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS, // TEXT_TO_SPREADSHEET_PARSER_SELECTOR
                    PARSER_SELECTOR
                );
            }
            
            // text-to-validation-selector..............................................................................
            if (formula || scripting || validation) {
                verifier.addIfConversionFail(
                    VALIDATOR_SELECTOR.text(),
                    ValidatorSelector.class,
                    SpreadsheetConvertersConverterProvider.PLUGINS, // TEXT_TO_VALIDATOR_SELECTOR
                    VALIDATOR_SELECTOR
                );
            }
        }

        // properties...................................................................................................
        if (query || formatting || formula || scripting || validation) {
            verifier.addIfConversionFail(
                METADATA,
                Properties.class,
                SpreadsheetConvertersConverterProvider.PROPERTIES,
                METADATA.properties()
            );
        }

        // spreadsheetMetadata..........................................................................................
        {
            // spreadsheet-id-to-spreadsheet-metadata...................................................................
            if (formula || scripting) {
                final SpreadsheetMetadata metadata = context.spreadsheetMetadataOrFail();

                verifier.addIfConversionFail(
                    metadata.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID)
                        .toString(),
                    SpreadsheetMetadata.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, //
                    metadata
                );

                verifier.addIfConversionFail(
                    metadata.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID),
                    SpreadsheetMetadata.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, //
                    metadata
                );
            }

            // text-to-spreadsheet-id...................................................................................

            // will be enabled by terminal
            if (formula || scripting) {
                verifier.addIfConversionFail(
                    SPREADSHEET_ID.toString(),
                    SpreadsheetId.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, // TEXT_TO_SPREADSHEET_ID
                    SPREADSHEET_ID
                );
            }

            // spreadsheet-spreadsheet-to-spreadsheet-text..............................................................
            if (formula || scripting) {
                final SpreadsheetMetadata metadata = context.spreadsheetMetadataOrFail();

                verifier.addIfConversionFail(
                    metadata,
                    String.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, //
                    metadata.toString()
                );
            }

            // text-to-spreadsheet-metadata.................................................................................
            final SpreadsheetMetadata metadata = SpreadsheetMetadata.EMPTY.set(
                SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
                SPREADSHEET_ID
            );

            if (formula || scripting) {
                verifier.addIfConversionFail(
                    context.marshall(metadata)
                        .toString(),
                    SpreadsheetMetadata.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, // TEXT_TO_SPREADSHEET_METADATA
                    metadata
                );
            }

            // text-to-spreadsheet-name.................................................................................
            final SpreadsheetName spreadsheetName = SpreadsheetName.with("SpreadsheetName123");

            if (formula || scripting) {
                verifier.addIfConversionFail(
                    spreadsheetName.text(),
                    SpreadsheetName.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, // TEXT_TO_SPREADSHEET_NAME
                    spreadsheetName
                );
            }

            // text-to-spreadsheet-property-name........................................................................
            final SpreadsheetMetadataPropertyName<SpreadsheetName> spreadsheetMetadataPropertyName = SpreadsheetMetadataPropertyName.SPREADSHEET_NAME;

            if (formula || scripting) {
                verifier.addIfConversionFail(
                    spreadsheetMetadataPropertyName.value(),
                    SpreadsheetMetadataPropertyName.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, // TEXT_TO_SPREADSHEET_METADATA_PROPERTY_NAME
                    spreadsheetMetadataPropertyName
                );
            }

            // properties-to-spreadsheet-metadata.......................................................................

            if (formula || scripting) {
                verifier.addIfConversionFail(
                    metadata.properties(),
                    SpreadsheetMetadata.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, // text-to-spreadsheet-metadata
                    metadata
                );
            }

            // to-spreadsheet-id........................................................................................
            if (formula || scripting) {
                verifier.addIfConversionFail(
                    metadata,
                    SpreadsheetId.class,
                    SpreadsheetConvertersConverterProvider.SPREADSHEET_METADATA, //
                    metadata.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID)
                );
            }
        }

        // storage......................................................................................................
        {
            if (formatting || formula || scripting) {
                final String text = "BinaryTextContent123";

                final String path = "/tmp/File1.txt";

                verifier.addIfConversionFail(
                    path,
                    Path.class,
                    SpreadsheetConvertersConverterProvider.TEXT_TO_PATH,
                    Path.of(path)
                );

                verifier.addIfConversionFail(
                    BINARY,
                    Binary.class,
                    SpreadsheetConvertersConverterProvider.BINARY,
                    BINARY
                );

                verifier.addIfConversionFailTest(
                    text,
                    Binary.class,
                    SpreadsheetConvertersConverterProvider.BINARY,
                    IS_BINARY
                );

                verifier.addIfConversionFail(
                    Binary.with(
                        text.getBytes(charset)
                    ),
                    String.class,
                    SpreadsheetConvertersConverterProvider.BINARY,
                    text
                );

                {
                    final StorageValue storageValueUnknownBinary = StorageValue.with(
                        STORAGE_PATH_BINARY
                    ).setValue(
                        Optional.of(UNKNOWN_BINARY_FILE)
                    ).setContentType(
                        Optional.of(
                            context.detect(
                                STORAGE_PATH_BINARY.value(),
                                UNKNOWN_BINARY_FILE
                            )
                        )
                    );

                    verifier.addIfConversionFail(
                        STORAGE_BINARY_UNKNOWN_BINARY,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_BINARY,
                        storageValueUnknownBinary
                    );

                    verifier.addIfConversionFail(
                        storageValueUnknownBinary.setContentType(
                            Optional.empty()
                        ),
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_BINARY,
                        STORAGE_BINARY_UNKNOWN_BINARY
                    );
                }

                {
                    final StorageBinary storageBinaryCsv = StorageBinary.with(
                        STORAGE_PATH_CSV,
                        Binary.with(
                            CSV_STRING_LIST.text()
                                .getBytes(charset)
                        )
                    );

                    final StorageValue storageValueCsv = StorageValue.with(
                        STORAGE_PATH_CSV
                    ).setValue(
                        Optional.of(CSV_STRING_LIST)
                    );

                    verifier.addIfConversionFail(
                        storageBinaryCsv,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_CSV,
                        storageValueCsv.setContentType(
                            Optional.of(MediaType.TEXT_CSV)
                        )
                    );

                    verifier.addIfConversionFail(
                        storageValueCsv,
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_CSV,
                        CSV_STRING_LIST.multiLineText(context)
                    );

                    verifier.addIfConversionFail(
                        storageValueCsv,
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_CSV,
                        storageBinaryCsv.setContentType(
                            Optional.of(MediaType.TEXT_CSV)
                        )
                    );
                }

                {
                    final Environment environment = Environment.empty()
                        .set(
                            EnvironmentValueName.CHARSET,
                            charset
                        ).set(
                            EnvironmentValueName.CURRENCY,
                            Currency.getInstance(
                                currencyCode.value()
                            )
                        ).set(
                            EnvironmentValueName.INDENTATION,
                            indentation
                        ).set(
                            EnvironmentValueName.LINE_ENDING,
                            lineEnding
                        ).set(
                            EnvironmentValueName.LOCALE,
                            locale
                        );

                    // charset=UTF-8
                    // currency=AUD
                    // indentation="  "
                    // lineEnding=NL
                    final String environmentText = "charset=" + charset.name() + lineEnding +
                        "currency=" + currencyCode + lineEnding +
                        "indentation=" + CharSequences.quoteAndEscape(indentation) + lineEnding +
                        "lineEnding=" + lineEnding.name() + lineEnding +
                        "locale=" + locale.toLanguageTag();

                    verifier.addIfConversionFailTest(
                        StorageValue.with(
                            STORAGE_PATH_ENVIRONMENT
                        ).setValue(
                            Optional.of(environmentText)
                        ),
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_ENVIRONMENT,
                        IS_STORAGE_BINARY
                    );

                    verifier.addIfConversionFail(
                        StorageValue.with(
                            STORAGE_PATH_ENVIRONMENT
                        ).setValue(
                            Optional.of(environmentText)
                        ),
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_ENVIRONMENT,
                        MultiLineText.EMPTY.setText(
                            "charset=UTF-8\n" +
                            "currency=AUD\n" +
                            "indentation=\"  \"\n" +
                            "lineEnding=\"\\n\"\n" +
                            "locale=en-AU\n".replace(
                                "\n",
                                context.lineEnding()
                            )
                        )
                    );

                    verifier.addIfConversionFail(
                        StorageBinary.with(
                            STORAGE_PATH_ENVIRONMENT,
                            Binary.with(
                                environmentText.getBytes(charset)
                            )
                        ),
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_ENVIRONMENT,
                        StorageValue.with(
                            STORAGE_PATH_ENVIRONMENT
                        ).setValue(
                            Optional.of(environment)
                        )
                    );
                }
                
                {
                    verifier.addIfConversionFailTest(
                        StorageValue.with(
                            STORAGE_PATH_EXPRESSION
                        ).setValue(
                            Optional.of(EXPRESSION_TEXT)
                        ),
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_EXPRESSION,
                        IS_STORAGE_BINARY
                    );

                    verifier.addIfConversionFail(
                        StorageValue.with(
                            STORAGE_PATH_EXPRESSION
                        ).setValue(
                            Optional.of(EXPRESSION)
                        ),
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_EXPRESSION,
                        MultiLineText.EMPTY.setText(
                            EXPRESSION.toString()
                        )
                    );

                    verifier.addIfConversionFailTest(
                        StorageBinary.with(
                            STORAGE_PATH_EXPRESSION,
                            Binary.with(
                                EXPRESSION_TEXT.getBytes(charset)
                            )
                        ),
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_EXPRESSION,
                        IS_STORAGE_VALUE
                    );
                }

                {
                    final StorageBinary storageBinaryJson = StorageBinary.with(
                        STORAGE_PATH_JSON,
                        Binary.with(
                            JSON_OBJECT.toString()
                                .getBytes(charset)
                        )
                    ).setContentType(
                        Optional.of(MediaType.APPLICATION_JSON)
                    );

                    final StorageValue storageValueJson = StorageValue.with(STORAGE_PATH_JSON)
                        .setValue(
                            Optional.of(JSON_OBJECT)
                        ).setContentType(
                            Optional.of(MediaType.APPLICATION_JSON)
                        );

                    verifier.addIfConversionFail(
                        storageBinaryJson,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_JSON,
                        storageValueJson.setContentType(
                            Optional.of(MediaType.APPLICATION_JSON)
                        )
                    );

                    verifier.addIfConversionFail(
                        storageValueJson,
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_JSON,
                        JSON_OBJECT.multiLineText(context)
                    );

                    verifier.addIfConversionFail(
                        storageValueJson,
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_JSON,
                        storageBinaryJson.setContentType(
                            Optional.of(MediaType.APPLICATION_JSON)
                        )
                    );
                }

                {
                    final StorageBinary storageBinaryPipeStringList = StorageBinary.with(
                        STORAGE_PATH_PIPE_STRING_LIST,
                        Binary.with(
                            PIPE_STRING_LIST.text()
                                .getBytes(charset)
                        )
                    );

                    final StorageValue storageValuePipeStringList = StorageValue.with(STORAGE_PATH_PIPE_STRING_LIST)
                        .setValue(
                            Optional.of(PIPE_STRING_LIST)
                        );

                    verifier.addIfConversionFail(
                        storageBinaryPipeStringList,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_PIPE_STRING_LIST,
                        storageValuePipeStringList.setContentType(
                            Optional.of(MediaType.TEXT_PIPE_STRING_LIST)
                        )
                    );

                    verifier.addIfConversionFail(
                        storageValuePipeStringList,
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_PIPE_STRING_LIST,
                        PIPE_STRING_LIST.multiLineText(context)
                    );

                    verifier.addIfConversionFail(
                        storageValuePipeStringList,
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_PIPE_STRING_LIST,
                        storageBinaryPipeStringList.setContentType(
                            Optional.of(MediaType.TEXT_PIPE_STRING_LIST)
                        )
                    );
                }

                {
                    final StorageBinary storageBinaryProperties = StorageBinary.with(
                        STORAGE_PATH_PROPERTIES,
                        Binary.with(
                            PROPERTIES.toString()
                                .getBytes(charset)
                        )
                    );

                    final StorageValue storageValueProperties = StorageValue.with(STORAGE_PATH_PROPERTIES)
                        .setValue(
                            Optional.of(PROPERTIES)
                        );

                    verifier.addIfConversionFail(
                        storageBinaryProperties,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_PROPERTIES,
                        storageValueProperties.setContentType(
                            Optional.of(MediaType.TEXT_PROPERTIES)
                        )
                    );

                    verifier.addIfConversionFail(
                        PROPERTIES,
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_PROPERTIES,
                        PROPERTIES.multiLineText(context)
                    );

                    verifier.addIfConversionFail(
                        storageValueProperties,
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_PROPERTIES,
                        storageBinaryProperties.setContentType(
                            Optional.of(MediaType.TEXT_PROPERTIES)
                        )
                    );
                }

                {
                    final StorageBinary storageBinarySemi_ColonStringList = StorageBinary.with(
                        STORAGE_PATH_SEMI_COLON_STRING_LIST,
                        Binary.with(
                            SEMI_COLON_STRING_LIST.text()
                                .getBytes(charset)
                        )
                    );

                    final StorageValue storageValueSemiColonStringList = StorageValue.with(STORAGE_PATH_SEMI_COLON_STRING_LIST)
                        .setValue(
                            Optional.of(SEMI_COLON_STRING_LIST)
                        );

                    verifier.addIfConversionFail(
                        storageBinarySemi_ColonStringList,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_SEMI_COLON_STRING_LIST,
                        storageValueSemiColonStringList.setContentType(
                            Optional.of(MediaType.TEXT_SEMI_COLON_STRING_LIST)
                        )
                    );

                    verifier.addIfConversionFail(
                        storageValueSemiColonStringList,
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_SEMI_COLON_STRING_LIST,
                        SEMI_COLON_STRING_LIST.multiLineText(context)
                    );

                    verifier.addIfConversionFail(
                        storageValueSemiColonStringList,
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_SEMI_COLON_STRING_LIST,
                        storageBinarySemi_ColonStringList.setContentType(
                            Optional.of(MediaType.TEXT_SEMI_COLON_STRING_LIST)
                        )
                    );
                }

                {
                    final StorageBinary storageBinaryTsv = StorageBinary.with(
                        STORAGE_PATH_TSV,
                        Binary.with(
                            TSV_STRING_LIST.text()
                                .getBytes(charset)
                        )
                    );

                    final StorageValue storageValueTsv = StorageValue.with(STORAGE_PATH_TSV)
                        .setValue(
                            Optional.of(TSV_STRING_LIST)
                        );

                    verifier.addIfConversionFail(
                        storageBinaryTsv,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_TSV,
                        storageValueTsv.setContentType(
                            Optional.of(MediaType.TEXT_TSV)
                        )
                    );

                    verifier.addIfConversionFail(
                        storageValueTsv,
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_TSV,
                        TSV_STRING_LIST.multiLineText(context)
                    );

                    verifier.addIfConversionFail(
                        storageValueTsv,
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_TSV,
                        storageBinaryTsv.setContentType(
                            Optional.of(MediaType.TEXT_TSV)
                        )
                    );
                }

                {
                    final StorageBinary storageBinaryTxt = StorageBinary.with(
                        STORAGE_PATH_TXT,
                        Binary.with(
                            TEXT.getBytes(charset)
                        )
                    );

                    final StorageValue storageValueTxt = StorageValue.with(STORAGE_PATH_TXT)
                        .setValue(
                            Optional.of(TEXT)
                        );

                    verifier.addIfConversionFail(
                        storageBinaryTxt,
                        StorageValue.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_BINARY_TO_STORAGE_VALUE_TXT,
                        storageValueTxt.setContentType(
                            Optional.of(MediaType.TEXT_PLAIN)
                        )
                    );

                    verifier.addIfConversionFail(
                        storageValueTxt,
                        MultiLineText.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_MULTI_LINE_TEXT_TXT,
                        MultiLineText.EMPTY.setText(TEXT)
                    );

                    verifier.addIfConversionFail(
                        storageValueTxt,
                        StorageBinary.class,
                        SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_TXT,
                        storageBinaryTxt.setContentType(
                            Optional.of(MediaType.TEXT_PLAIN)
                        )
                    );
                }

                verifier.addIfConversionFail(
                    STORAGE_VALUE_BINARY,
                    StorageBinary.class,
                    SpreadsheetConvertersConverterProvider.STORAGE_VALUE_TO_STORAGE_BINARY_BINARY,
                    STORAGE_BINARY_BINARY
                );

                verifier.addIfConversionFailTest(
                    StorageValueInfoList.EMPTY.concat(
                        StorageValueInfo.with(
                            StoragePath.parse("/path1/file2.txt"),
                            AuditInfo.create(
                                EMAIL_ADDRESS,
                                LocalDateTime.of(
                                    1999,
                                    12,
                                    31,
                                    12,
                                    58
                                )
                            )
                        )
                    ),
                    String.class,
                    SpreadsheetConvertersConverterProvider.STORAGE_VALUE_INFO_LIST_TO_TEXT,
                    IS_STRING
                );

                verifier.addIfConversionFail(
                    STORAGE_PATH.text(),
                    StoragePath.class,
                    SpreadsheetConvertersConverterProvider.TEXT_TO_STORAGE_PATH,
                    STORAGE_PATH
                );
            }
        }

        // style-.......................................................................................................
        {
            // to-style-...............................................................................................
            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    Lists.of(
                        STYLE,
                        SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                            .setStyle(STYLE)
                    ),
                    TextStyle.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // TO_STYLE
                    STYLE
                );
            }

            // properties-to-text-style.................................................................................

            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    STYLE.properties(),
                    TextStyle.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // PROPERTIES_TO_TEXT_STYLE
                    STYLE
                );

                verifier.addIfConversionFail(
                    STYLE.properties()
                        .toString(),
                    TextStyle.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // PROPERTIES_TO_TEXT_STYLE
                    STYLE
                );
            }

            // text-to-border.................................................................................
            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    BORDER.text(),
                    Border.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // text-to-border
                    BORDER
                );
            }

            // text-to-margin.................................................................................
            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    MARGIN.text(),
                    Margin.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // text-to-margin
                    MARGIN
                );
            }

            // text-to-padding.................................................................................
            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    PADDING.text(),
                    Padding.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // text-to-padding
                    PADDING
                );
            }
            
            // text-to-spreadsheet-text.................................................................................
            if (formatting || formula || scripting) {
                verifier.addIfConversionFail(
                    SPREADSHEET_TEXT.text(),
                    SpreadsheetText.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // TEXT_TO_SPREADSHEET_TEXT
                    SPREADSHEET_TEXT
                );

                // text-to-textStyle....................................................................................
                verifier.addIfConversionFail(
                    STYLE.text(),
                    TextStyle.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // TEXT_TO_TEXT_STYLE
                    STYLE
                );

                // text-to-text-style-property-name.....................................................................
                verifier.addIfConversionFail(
                    TextStylePropertyName.BACKGROUND_COLOR.text(),
                    TextStylePropertyName.class,
                    SpreadsheetConvertersConverterProvider.STYLE, // TEXT_TO_TEXT_STYLE_PROPERTY_NAME
                    TextStylePropertyName.BACKGROUND_COLOR
                );
            }
        }

        // template.....................................................................................................
        {
            // text-to-template-value-name..............................................................................
            if (formatting) {
                verifier.addIfConversionFail(
                    TemplateValueName.with("TemplateValue123"),
                    TemplateValueName.class,
                    SpreadsheetConvertersConverterProvider.TEMPLATE // TEXT_TO_TEMPLATE_VALUE_NAME
                );
            }
        }

        // text.........................................................................................................
        {
            verifier.addIfConversionFail2(
                'A',
                String.class,
                SpreadsheetConvertersConverterProvider.TEXT,
                Object::toString
            );

            verifier.addIfConversionFail2(
                "Text123",
                String.class,
                SpreadsheetConvertersConverterProvider.TEXT,
                Object::toString
            );

            verifier.addIfConversionFail2(
                Url.parseAbsolute("https://example.com/123"),
                String.class,
                SpreadsheetConvertersConverterProvider.TEXT,
                Object::toString
            );

            verifier.addIfConversionFail2(
                spreadsheetCell.formula(),
                String.class,
                SpreadsheetConvertersConverterProvider.TEXT,
                SpreadsheetFormula::text
            );

            // text-to-boolean-list.................................................................................
            verifier.addIfConversionFail(
                BOOLEAN_LIST_STRING,
                BooleanList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_BOOLEAN_LIST,
                BOOLEAN_LIST
            );

            // text-to-csv-string-list..............................................................................
            verifier.addIfConversionFail(
                CSV_STRING_LIST.text(),
                CsvStringList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_CSV_STRING_LIST,
                CSV_STRING_LIST
            );

            // text-to-date-list....................................................................................
            verifier.addIfConversionFail(
                "1999/12/31",
                LocalDateList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_DATE_LIST,
                LocalDateList.EMPTY.concat(DATE)
            );

            // text-to-date-time-list...............................................................................
            verifier.addIfConversionFailTest(
                "1999/12/31 12:58",
                LocalDateTimeList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_DATE_TIME_LIST,
                IS_LOCAL_DATE_TIME_LIST
            );

            if (formatting) {
                verifier.addIfConversionFail2(
                    Lists.of(
                        "",
                        "\n",
                        "\r",
                        "\r\n",
                        "CR",
                        "CRLF",
                        "LF",
                        "NL"
                    ),
                    LineEnding.class,
                    SpreadsheetConvertersConverterProvider.TEXT_TO_LINE_ENDING,
                    LineEnding::parse
                );
            }

            // text-to-number-list..................................................................................
            verifier.addIfConversionFailTest(
                "1, 22, 333.5",
                NumberList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_NUMBER_LIST,
                IS_NUMBER_LIST
            );

            // text-to-pipe-string-list.................................................................................
            verifier.addIfConversionFail(
                PIPE_STRING_LIST.text(),
                PipeStringList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_PIPE_STRING_LIST,
                PIPE_STRING_LIST
            );

            // text-to-semi-colon-string-list.................................................................................
            verifier.addIfConversionFail(
                SEMI_COLON_STRING_LIST.text(),
                SemiColonStringList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_SEMI_COLON_STRING_LIST,
                SEMI_COLON_STRING_LIST
            );

            // text-to-string-list..................................................................................
            verifier.addIfConversionFail(
                STRING_LIST_TEXT,
                StringList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_STRING_LIST,
                STRING_LIST
            );

            // text-to-time-list....................................................................................
            verifier.addIfConversionFail(
                "12:58:59", // "12:58" without seconds fails
                LocalTimeList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_TIME_LIST,
                LocalTimeList.EMPTY.concat(
                    TIME.withSecond(59)
                )
            );

            // text-to-tsv-string-list..............................................................................
            verifier.addIfConversionFail(
                TSV_STRING_LIST.text(),
                TsvStringList.class,
                SpreadsheetConvertersConverterProvider.TEXT_TO_TSV_STRING_LIST,
                TSV_STRING_LIST
            );
        }

        // text-node....................................................................................................
        {
            // text-to-line-ending......................................................................................
            if (formula || scripting) {
                // text-to-flag.........................................................................................
                verifier.addIfConversionFail(
                    "AU",
                    Flag.class,
                    SpreadsheetConvertersConverterProvider.TEXT_TO_FLAG, // TEXT_TO_FLAG
                    TextNode.flag("AU")
                );

                // url-to-hyperlink.....................................................................................
                verifier.addIfConversionFail(
                    ABSOLUTE_URL.text(),
                    Hyperlink.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // URL_TO_HYPERLINK
                    TextNode.hyperlink(ABSOLUTE_URL)
                );

                // url-to-image.........................................................................................
                verifier.addIfConversionFail(
                    ABSOLUTE_URL.text(),
                    Image.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // URL_TO_IMAGE
                    TextNode.image(ABSOLUTE_URL)
                );
            }

            // text-to-url..............................................................................................
            if (formatting || formula || scripting) {
                if (formatting) {
                    verifier.addIfConversionFail(
                        ABSOLUTE_URL.text(),
                        String.class,
                        SpreadsheetConvertersConverterProvider.TEXT_NODE // TEXT_TO_URL
                    );
                }

                // url-to-hyperlink.....................................................................................
                verifier.addIfConversionFail(
                    ABSOLUTE_URL.text(),
                    Hyperlink.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // URL_TO_HYPERLINK
                    HYPERLINK
                );

                // url-to-image.........................................................................................
                verifier.addIfConversionFail(
                    ABSOLUTE_URL.text(),
                    Image.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // URL_TO_IMAGE
                    IMAGE
                );
            }

            if (formatting || formula || scripting) {
                // has-text-node........................................................................................
                verifier.addIfConversionFail(
                    TextNode.text("Text123").setTextStyle(
                        TextStyle.EMPTY.set(
                            TextStylePropertyName.COLOR,
                            Color.BLACK
                        )
                    ),
                    Styleable.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE // TO_STYLEABLE
                );

                verifier.addIfConversionFail(
                    STYLE,
                    Styleable.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE // TO_STYLEABLE
                );

                // text-to-textNode.....................................................................................
                verifier.addIfConversionFail(
                    'A',
                    TextNode.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // HAS_TEXT_NODE
                    TextNode.text("A")
                );

                verifier.addIfConversionFail2(
                    "Text123",
                    TextNode.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // HAS_TEXT_NODE
                    TextNode::text
                );

                verifier.addIfConversionFail(
                    TextNode.text("Text123"),
                    TextNode.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE // HAS_TEXT_NODE
                );

                // url-to-hyperlink.....................................................................................
                verifier.addIfConversionFail(
                    ABSOLUTE_URL.text(),
                    Hyperlink.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // URL_TO_HYPERLINK
                    HYPERLINK
                );

                // url-to-image.........................................................................................
                verifier.addIfConversionFail(
                    ABSOLUTE_URL.text(),
                    Image.class,
                    SpreadsheetConvertersConverterProvider.TEXT_NODE, // URL_TO_IMAGE
                    IMAGE
                );
            }
        }

        {
            // validation...............................................................................................
            {
                if (formula || scripting || validation) {
                    if (validation) {
                        verifier.addIfConversionFail(
                            FORM_NAME.value(),
                            FormName.class,
                            SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TEXT_TO_FORM_NAME
                            FORM_NAME
                        );

                        // text-to-validation-error.....................................................................
                        verifier.addIfConversionFail(
                            VALIDATION_ERROR.text(),
                            ValidationError.class,
                            SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TEXT_TO_VALIDATION_ERROR
                            VALIDATION_ERROR
                        );
                    }
                }

                if (validation) {
                    // to-validation-checkbox.............................................................................
                    verifier.addIfConversionFailTest(
                        Lists.of(
                            Lists.empty(),
                            Lists.of("true"),
                            Lists.of("true111, false222"),
                            Lists.of(
                                "true111"
                            ),
                            Lists.of(
                                "true111",
                                "false222"
                            )
                        ),
                        ValidationCheckbox.class,
                        SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TO_VALIDATION_ERROR_LIST
                        IS_VALIDATION_CHECKBOX
                    );

                    // to-validation-choice.............................................................................
                    verifier.addIfConversionFailTest(
                        Lists.of(
                            111,
                            "Choice1"
                        ),
                        ValidationChoice.class,
                        SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TO_VALIDATION_ERROR_LIST
                        IS_VALIDATION_CHOICE
                    );

                    // to-validation-choice-list........................................................................
                    verifier.addIfConversionFail(
                        (Object)VALIDATION_CHOICE_LIST.toList(),
                        ValidationChoiceList.class,
                        SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TO_VALIDATION_ERROR_LIST
                        VALIDATION_CHOICE_LIST
                    );

                    verifier.addIfConversionFail(
                        (Object)VALIDATION_CHOICE_LIST,
                        ValidationChoiceList.class,
                        SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TO_VALIDATION_ERROR_LIST
                        VALIDATION_CHOICE_LIST
                    );

                    // to-validation-error-list.........................................................................
                    verifier.addIfConversionFail(
                        (Object)Lists.of(VALIDATION_ERROR),
                        ValidationErrorList.class,
                        SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TO_VALIDATION_ERROR_LIST
                        VALIDATION_ERROR_LIST
                    );

                    verifier.addIfConversionFail(
                        (Object)VALIDATION_ERROR_LIST,
                        ValidationErrorList.class,
                        SpreadsheetConvertersConverterProvider.FORM_AND_VALIDATION, // TO_VALIDATION_ERROR_LIST
                        VALIDATION_ERROR_LIST
                    );
                }
            }
        }

        // value........................................................................................................
        {
            // error-to-error...........................................................................................
            if (formula) {
                verifier.addIfConversionFail(
                    ERROR,
                    SpreadsheetError.class,
                    SpreadsheetConvertersConverterProvider.VALUE // ERROR_TO_ERROR
                );
            }

            // error-to-number..........................................................................................
            if (formula) {
                verifier.addIfConversionFailTest(
                    ERROR,
                    ExpressionNumber.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // ERROR_TO_NUMBER
                    IS_NUMBER
                );
            }

            // number-to-number.........................................................................................

            if (formatting || formula || scripting) {
                verifier.addIfConversionFailTest(
                    null, // dont want List overload
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.VALUE, // NULL_TO_NUMBER
                    IS_NUMBER
                );

                verifier.addIfConversionFailTest(
                    1, // dont want List overload
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.VALUE, // NULL_TO_NUMBER
                    IS_NUMBER
                );

                verifier.addIfConversionFailTest(
                    1.0, // dont want List overload
                    NUMBER_TYPES,
                    SpreadsheetConvertersConverterProvider.VALUE, // NULL_TO_NUMBER
                    IS_NUMBER
                );
            }

            // to-multi-line-text.......................................................................................
            if (formula) {
                verifier.addIfConversionFail(
                    JSON_OBJECT,
                    MultiLineText.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TO_MULTI_LINE_TEXT
                    JSON_OBJECT.multiLineText(context)
                );
            }

            // spreadsheet-selection-to-spreadsheet-selection...............................................................
            if (formula) {
                verifier.addIfConversionFail2(
                    Lists.of(
                        CELL,
                        CELL_RANGE
                    ),
                    SpreadsheetCellReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION
                    SpreadsheetSelection::toCell
                );

                verifier.addIfConversionFail2(
                    Lists.of(
                        CELL,
                        CELL_RANGE,
                        COLUMN,
                        COLUMN_RANGE,
                        ROW,
                        ROW_RANGE
                    ),
                    SpreadsheetCellRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION
                    SpreadsheetSelection::toCellRange
                );

                verifier.addIfConversionFail(
                    COLUMN,
                    SpreadsheetColumnReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE // SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION
                );

                verifier.addIfConversionFail(
                    COLUMN,
                    SpreadsheetColumnRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION
                    COLUMN.toColumnRange()
                );

                verifier.addIfConversionFail(
                    COLUMN_RANGE,
                    SpreadsheetColumnRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE // SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION
                );

                verifier.addIfConversionFail(
                    ROW,
                    SpreadsheetRowReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE // SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION
                );

                verifier.addIfConversionFail(
                    ROW_RANGE,
                    SpreadsheetRowRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE // SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION
                );
            }

            // spreadsheet-selection-to-text............................................................................

            if (formula || scripting || validation) {
                verifier.addIfConversionFail2(
                    Lists.of(
                        CELL,
                        CELL_RANGE,
                        COLUMN,
                        COLUMN_RANGE,
                        ROW,
                        ROW_RANGE,
                        LABEL
                    ),
                    String.class,
                    SpreadsheetConvertersConverterProvider.VALUE,
                    SpreadsheetSelection::toString
                );
            }

            // text-to-error............................................................................................
            if (validation) {
                verifier.addIfConversionFailTest(
                    ERROR.text(),
                    SpreadsheetError.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_ERROR
                    IS_ERROR
                );
            }

            // text.....................................................................................................
            final Character character = 'Z';

            verifier.addIfConversionFail(
                character,
                Character.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                character
            );

            verifier.addIfConversionFail(
                character,
                String.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                character.toString()
            );

            verifier.addIfConversionFail(
                character.toString(),
                Character.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                character
            );

            verifier.addIfConversionFail(
                character.toString(),
                String.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                character.toString()
            );

            verifier.addIfConversionFail(
                charset.toString(),
                Charset.class,
                SpreadsheetConvertersConverterProvider.TEXT,
                charset
            );

            verifier.addIfConversionFail(
                INDENTATION.text(),
                Indentation.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                INDENTATION
            );

            verifier.addIfConversionFail(
                INDENTATION2.text(),
                Indentation.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                INDENTATION2
            );

            verifier.addIfConversionFail(
                indentation,
                Indentation.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                indentation
            );

            verifier.addIfConversionFail(
                Lists.of(
                    "\r\n",
                    "crnl"
                ),
                LineEnding.class,
                SpreadsheetConvertersConverterProvider.TEXT, // TEXT
                LineEnding.CRNL
            );

            // text-to-lineEnding.......................................................................................
            verifier.addIfConversionFail(
                LineEnding.NL.text(),
                LineEnding.class,
                SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_LINE_ENDING
                LineEnding.NL
            );

            // text-to-spreadsheet-selection............................................................................
            if (formula || scripting || validation) {
                for (final SpreadsheetSelection selection : Lists.of(
                    CELL,
                    CELL_RANGE,
                    COLUMN,
                    COLUMN_RANGE,
                    LABEL
                )) {
                    verifier.addIfConversionFail(
                        selection.toString(),
                        selection.getClass(),
                        SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                        selection // expected
                    );
                }

                verifier.addIfConversionFail(
                    CELL.toString(),
                    SpreadsheetCellReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    CELL
                );

                verifier.addIfConversionFail(
                    CELL.toString(),
                    SpreadsheetCellRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    CELL.toCellRange()
                );

                verifier.addIfConversionFail(
                    CELL_RANGE.toString(),
                    SpreadsheetCellRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    CELL_RANGE
                );

                verifier.addIfConversionFail(
                    LABEL.toString(),
                    SpreadsheetLabelName.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    LABEL
                );

                verifier.addIfConversionFail(
                    COLUMN.toString(),
                    SpreadsheetColumnReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    COLUMN
                );

                verifier.addIfConversionFail(
                    COLUMN.toString(),
                    SpreadsheetColumnRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    COLUMN.toColumnRange()
                );

                verifier.addIfConversionFail(
                    COLUMN.toString(),
                    SpreadsheetColumnReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    COLUMN
                );

                verifier.addIfConversionFail(
                    COLUMN_RANGE.toString(),
                    SpreadsheetColumnRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    COLUMN_RANGE
                );

                verifier.addIfConversionFail(
                    ROW.toString(),
                    SpreadsheetRowReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    ROW
                );

                verifier.addIfConversionFail(
                    ROW.toString(),
                    SpreadsheetRowRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    ROW.toRowRange()
                );

                verifier.addIfConversionFail(
                    ROW.toString(),
                    SpreadsheetRowReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    ROW
                );

                verifier.addIfConversionFail(
                    ROW_RANGE.toString(),
                    SpreadsheetRowRangeReference.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_SPREADSHEET_SELECTION
                    ROW_RANGE
                );
            }

            // text-to-value-type.......................................................................................
            if (validation) {
                verifier.addIfConversionFail(
                    SpreadsheetValueType.TEXT.value(),
                    ValueType.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_VALUE_TYPE
                    SpreadsheetValueType.TEXT
                );
            }

            // text-to-zone-offset......................................................................................
            if (formula || scripting) {
                final ZoneOffset zoneOffset = ZoneOffset.ofHoursMinutes(12, 59);

                verifier.addIfConversionFail(
                    zoneOffset.toString(),
                    ZoneOffset.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_ZONE_OFFSET
                    zoneOffset
                );
            }

            // to-value-type............................................................................................
            if (formula || formatting || validation || scripting) {
                verifier.addIfConversionFail(
                    spreadsheetCell,
                    ValueType.class,
                    SpreadsheetConvertersConverterProvider.VALUE, // TEXT_TO_ZONE_OFFSET
                    valueType
                );
            }

            // values to text...........................................................................................

            if (formula || scripting || validation) {
                // SpreadsheetCell to CSV String
                verifier.addIfConversionFail(
                    spreadsheetCell,
                    String.class,
                    SpreadsheetConvertersConverterProvider.VALUE,
                    spreadsheetCell.text()
                );

                verifier.addIfConversionFail(
                    STORAGE_VALUE,
                    String.class,
                    SpreadsheetConvertersConverterProvider.VALUE,
                    STORAGE_VALUE.toString() // should be json
                );

                verifier.addIfConversionFail(
                    StorageValueInfo.with(
                        STORAGE_PATH,
                        AUDIT_INFO
                    ),
                    String.class,
                    SpreadsheetConvertersConverterProvider.VALUE,
                    STORAGE_PATH.toString()
                );

                verifier.addIfConversionFailTest(
                    Lists.of(
                        AUDIT_INFO,
                        ERROR,
                        SPREADSHEET_ID,
                        STORAGE_PATH,
                        STYLE,
                        ZoneOffset.UTC
                    ),
                    String.class,
                    SpreadsheetConvertersConverterProvider.VALUE,
                    IS_STRING
                );
            }
        }

        return MissingConverterSet.EMPTY.setElements(
            verifier.missing.values()
        );
    }

    private MissingConverterVerifier(final Converter<SpreadsheetConverterContext> converter,
                                     final SpreadsheetConverterContext context) {
        this.converter = converter;
        this.context = context;

        this.missing = Maps.sorted();
    }

    private <T> void addIfConversionFail(final List<?> values,
                                         final Class<T> type,
                                         final ConverterName name,
                                         final T expected) {
        for (final Object value : values) {
            this.addIfConversionFail(
                value,
                type,
                name,
                expected
            );
        }
    }

    private <VALUE, EXPECTED> void addIfConversionFail2(final VALUE value,
                                                        final Class<EXPECTED> type,
                                                        final ConverterName name,
                                                        final Function<VALUE, EXPECTED> expected) {
        this.addIfConversionFail(
            value,
            type,
            name,
            expected.apply(value)
        );
    }

    private <VALUE, EXPECTED> void addIfConversionFail2(final List<VALUE> values,
                                                        final Class<EXPECTED> type,
                                                        final ConverterName name,
                                                        final Function<VALUE, EXPECTED> expected) {
        for (final VALUE value : values) {
            this.addIfConversionFail2(
                value,
                type,
                name,
                expected
            );
        }
    }

    private void addIfConversionFailTest(final List<Object> values,
                                         final Class<?> type,
                                         final ConverterName name,
                                         final Predicate<Object> answerChecker) {
        for (final Object value : values) {
            this.addIfConversionFailTest(
                value,
                type,
                name,
                answerChecker
            );
        }
    }

    private void addIfConversionFailTest(final Object value,
                                         final List<Class<?>> types,
                                         final ConverterName name,
                                         final Predicate<Object> answerChecker) {
        for (final Class<?> type : types) {
            this.addIfConversionFailTest(
                value,
                type,
                name,
                answerChecker
            );
        }
    }

    private void addIfConversionFail(final Object value,
                                     final Class<?> type,
                                     final ConverterName name) {
        this.addIfConversionFail(
            value,
            type,
            name,
            value
        );
    }

    private void addIfConversionFail(final Object value,
                                     final Class<?> type,
                                     final ConverterName name,
                                     final Object expected) {
        this.addIfConversionFailTest(
            value,
            type,
            name,
            Predicates.is(expected)
        );
    }

    private void addIfConversionFailTest(final Object value,
                                         final Class<?> type,
                                         final ConverterName name,
                                         final Predicate<Object> answerChecker) {
        boolean failed;

        Either<?, String> converted = null;
        Throwable logCause = null;

        try {
            converted = this.converter.convert(
                value,
                type,
                this.context
            );
            failed = converted.isRight();

            if(false == failed) {
                failed = false == answerChecker.test(
                    converted.leftValue()
                );
            }

        } catch (final UnsupportedOperationException rethrow) {
            throw rethrow;
        } catch (final RuntimeException cause) {
            cause.printStackTrace(); // KEEP!
            logCause = cause;
            failed = true;
        } catch (final Error cause) {
            cause.printStackTrace(); // KEEP!
            logCause = cause;
            failed = true;
        }

        if (failed) {
            this.add(
                value,
                type,
                name,
                logCause
            );
        }
    }

    private void add(final Object value,
                     final Class<?> type,
                     final ConverterName name,
                     final Throwable cause) {
        final String message = null != cause ?
            cause.getMessage() :
            null;

        final MissingConverterValue missingConverterValue = MissingConverterValue.with(
            value,
            type.getName(),
            Optional.ofNullable(message)
        );

        final MissingConverter missingConverter = this.missing.get(name);

        this.missing.put(
            name,
            null == missingConverter ?
                MissingConverter.with(
                    name,
                    Sets.of(missingConverterValue)
                ) :
                missingConverter.add(missingConverterValue)
        );

        final SpreadsheetConverterContext context = this.context;
        if (context.isDebugEnabled()) {
            context.debug(
                "from " +
                    (null != value ?
                        value.getClass()
                            .getName() +
                            ": " :
                        ""
                    ) +
                    CharSequences.quoteIfChars(value) +
                    " to " +
                    type.getName(),
                cause
            );
        }
    }

    private final Converter<SpreadsheetConverterContext> converter;

    private final SpreadsheetConverterContext context;

    private final Map<ConverterName, MissingConverter> missing;

    // Object...........................................................................................................

    @Override
    public String toString() {
        return this.missing.toString();
    }
}
