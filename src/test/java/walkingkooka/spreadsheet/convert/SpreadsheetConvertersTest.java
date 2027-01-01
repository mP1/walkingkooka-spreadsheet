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

package walkingkooka.spreadsheet.convert;

import org.junit.jupiter.api.Test;
import walkingkooka.Binary;
import walkingkooka.Cast;
import walkingkooka.Either;
import walkingkooka.HasCharsetTesting;
import walkingkooka.collect.list.BooleanList;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.HasCsvStringList;
import walkingkooka.collect.list.HasPipeStringList;
import walkingkooka.collect.list.HasTsvStringList;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.PipeStringList;
import walkingkooka.collect.list.SemiColonStringList;
import walkingkooka.collect.list.StringList;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.color.Color;
import walkingkooka.color.ColorContexts;
import walkingkooka.color.ColorProperties;
import walkingkooka.color.RgbColor;
import walkingkooka.convert.BinaryNumberConverterFunctions;
import walkingkooka.convert.Converter;
import walkingkooka.convert.ConverterContext;
import walkingkooka.convert.ConverterContexts;
import walkingkooka.convert.ConverterTesting;
import walkingkooka.convert.Converters;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.currency.CurrencyCode;
import walkingkooka.currency.CurrencyExchange;
import walkingkooka.currency.CurrencyLocaleContexts;
import walkingkooka.currency.CurrencyValue;
import walkingkooka.currency.HasCurrencyTesting;
import walkingkooka.datetime.DateTimeContextTesting;
import walkingkooka.datetime.DateTimeContexts;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.datetime.HasDateTimeSymbols;
import walkingkooka.datetime.HasDateTimeSymbolsTesting;
import walkingkooka.datetime.HasOptionalDateTimeSymbols;
import walkingkooka.datetime.LocalDateList;
import walkingkooka.datetime.LocalDateTimeList;
import walkingkooka.datetime.LocalTimeList;
import walkingkooka.environment.Environment;
import walkingkooka.environment.EnvironmentValueName;
import walkingkooka.environment.HasEnvironment;
import walkingkooka.locale.LocaleContexts;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.logging.LoggingLevel;
import walkingkooka.math.DecimalNumberContext;
import walkingkooka.math.DecimalNumberContextTesting;
import walkingkooka.math.DecimalNumberContexts;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.math.HasDecimalNumberSymbols;
import walkingkooka.math.HasDecimalNumberSymbolsTesting;
import walkingkooka.math.HasOptionalDecimalNumberSymbols;
import walkingkooka.math.NumberList;
import walkingkooka.net.AbsoluteUrl;
import walkingkooka.net.Url;
import walkingkooka.net.header.MediaType;
import walkingkooka.net.header.MediaTypeDetectorTesting;
import walkingkooka.props.HasProperties;
import walkingkooka.props.Properties;
import walkingkooka.reflect.ClassTesting2;
import walkingkooka.reflect.MethodAttributes;
import walkingkooka.reflect.PublicStaticHelperTesting;
import walkingkooka.spreadsheet.SpreadsheetStrings;
import walkingkooka.spreadsheet.color.SpreadsheetColorContexts;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorSelector;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContextTesting;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterSelector;
import walkingkooka.spreadsheet.format.SpreadsheetText;
import walkingkooka.spreadsheet.format.pattern.SpreadsheetPattern;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterSelector;
import walkingkooka.spreadsheet.meta.HasSpreadsheetMetadataTesting;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataLoaders;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.SpreadsheetName;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetColumnReference;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelName;
import walkingkooka.spreadsheet.reference.SpreadsheetLabelNameResolvers;
import walkingkooka.spreadsheet.reference.SpreadsheetRowRangeReference;
import walkingkooka.spreadsheet.reference.SpreadsheetRowReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.validation.SpreadsheetValidationReference;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetCellSet;
import walkingkooka.spreadsheet.value.SpreadsheetError;
import walkingkooka.spreadsheet.value.SpreadsheetErrorKind;
import walkingkooka.spreadsheet.value.SpreadsheetValueType;
import walkingkooka.storage.HasUserDirectorieses;
import walkingkooka.storage.StorageBinary;
import walkingkooka.storage.StoragePath;
import walkingkooka.storage.StorageValue;
import walkingkooka.storage.convert.StorageConverterContexts;
import walkingkooka.template.TemplateValueName;
import walkingkooka.text.BinaryTextContextTesting;
import walkingkooka.text.HasText;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;
import walkingkooka.text.MultiLineText;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.tree.expression.Expression;
import walkingkooka.tree.expression.ExpressionNumber;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.expression.HasExpression;
import walkingkooka.tree.expression.convert.ExpressionNumberBinaryNumberConverterFunctions;
import walkingkooka.tree.expression.convert.TreeConverterContexts;
import walkingkooka.tree.expression.convert.TreeConverters;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.JsonString;
import walkingkooka.tree.json.convert.JsonNodeConverterContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContextTesting;
import walkingkooka.tree.json.marshall.JsonNodeMarshallUnmarshallContexts;
import walkingkooka.tree.text.Image;
import walkingkooka.tree.text.Styleable;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.tree.text.TextStylePropertyName;
import walkingkooka.util.HasLocale;
import walkingkooka.util.HasOptionalLocale;
import walkingkooka.validation.HasOptionalValueTypeTesting;
import walkingkooka.validation.ValidationCheckbox;
import walkingkooka.validation.ValidationChoice;
import walkingkooka.validation.ValidationChoiceList;
import walkingkooka.validation.ValidationError;
import walkingkooka.validation.ValidationErrorList;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.form.FormName;
import walkingkooka.validation.provider.ValidatorSelector;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.MathContext;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public final class SpreadsheetConvertersTest implements ClassTesting2<SpreadsheetConverters>,
    ConverterTesting,
    BinaryTextContextTesting,
    DateTimeContextTesting,
    DecimalNumberContextTesting,
    HasCharsetTesting,
    HasCurrencyTesting,
    HasDateTimeSymbolsTesting,
    HasDecimalNumberSymbolsTesting,
    HasOptionalValueTypeTesting,
    JsonNodeMarshallUnmarshallContextTesting,
    MediaTypeDetectorTesting,
    PublicStaticHelperTesting<SpreadsheetConverters>,
    SpreadsheetEnvironmentContextTesting {

    @Test
    public void testConverterCollectionWithAllConvertersPrintTree() throws Exception {
        final List<Converter<ConverterContext>> converters = Lists.array();

        for (final Method method : SpreadsheetConverters.class.getMethods()) {
            if (false == MethodAttributes.STATIC.is(method)) {
                continue;
            }

            if (false == method.getReturnType().equals(Converter.class)) {
                continue;
            }

            if (method.getParameterCount() != 0) {
                continue;
            }

            if (method.getName().equals("fake")) {
                continue;
            }

            converters.add(
                (Converter<ConverterContext>) method.invoke(null)
            );
        }

        converters.sort(
            (Converter<?> left, Converter<?> right) -> left.toString().compareTo(right.toString())
        );

        this.treePrintAndCheck(
            (TreePrintable) Converters.collection(converters),
            "ConverterCollection\n" +
                "  * to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterToJsonNode)\n" +
                "  * to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueBinary)\n" +
                "  * to String (walkingkooka.convert.ConverterObjectToString)\n" +
                "  *.csv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedCsv)\n" +
                "  *.csv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedCsv)\n" +
                "  *.env to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedEnvironment)\n" +
                "  *.env to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedEnvironment)\n" +
                "  *.expression.txt to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedExpression)\n" +
                "  *.expression.txt to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedExpression)\n" +
                "  *.json to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedJson)\n" +
                "  *.json to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedJson)\n" +
                "  *.properties to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedProperties)\n" +
                "  *.properties to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedProperties)\n" +
                "  *.psv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedPipeStringList)\n" +
                "  *.psv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedPipeStringList)\n" +
                "  *.ssv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedSemiColonStringList)\n" +
                "  *.ssv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedSemiColonStringList)\n" +
                "  *.tsv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedTsv)\n" +
                "  *.tsv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedTsv)\n" +
                "  *.txt to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedTxt)\n" +
                "  *.txt to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedTxt)\n" +
                "  ConverterCustomToString\n" +
                "    \"BINARY\"\n" +
                "      ConverterCollection\n" +
                "        to Binary (walkingkooka.convert.ConverterToBinary)\n" +
                "        Binary to TEXT (walkingkooka.convert.ConverterBinaryToString)\n" +
                "        TEXT to Binary (walkingkooka.convert.ConverterTextToBinary)\n" +
                "  ConverterCustomToString\n" +
                "    \"BOOLEAN\"\n" +
                "      ConverterCollection\n" +
                "        to Boolean (walkingkooka.spreadsheet.convert.SpreadsheetConverterToBoolean)\n" +
                "        Boolean to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterBooleanToText)\n" +
                "  Binary to TEXT (walkingkooka.convert.ConverterBinaryToString)\n" +
                "  Boolean to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterBooleanToText)\n" +
                "  ConverterCustomToString\n" +
                "    \"COLOR\"\n" +
                "      ConverterCollection\n" +
                "        to Color (walkingkooka.color.convert.ColorConverterToColor)\n" +
                "        TEXT to Color (walkingkooka.color.convert.ColorConverterTextToColor)\n" +
                "        Color to Number (walkingkooka.color.convert.ColorConverterColorToNumber)\n" +
                "        Number to Color (walkingkooka.color.convert.ColorConverterNumberToColor)\n" +
                "        to ColorProperties (walkingkooka.color.convert.ColorConverterToColorProperties)\n" +
                "        TEXT to SpreadsheetMetadata Color (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataColor)\n" +
                "  ConverterCustomToString\n" +
                "    \"CSV\"\n" +
                "      ConverterCollection\n" +
                "        to CsvStringList (walkingkooka.convert.ConverterToCsvStringList)\n" +
                "        TEXT to CsvStringList (walkingkooka.convert.ConverterTextToCollectionListCsvStringList)\n" +
                "  ConverterCustomToString\n" +
                "    \"CURRENCY\"\n" +
                "      ConverterCollection\n" +
                "        to Currency (walkingkooka.convert.ConverterToCurrency)\n" +
                "        to CurrencyCode (walkingkooka.convert.ConverterToCurrencyCode)\n" +
                "        CurrencyCode to Currency (walkingkooka.convert.ConverterCurrencyCodeToCurrency)\n" +
                "        CurrencyValue to Number (walkingkooka.convert.ConverterCurrencyValueToNumber)\n" +
                "        CurrencyValue to (walkingkooka.convert.ConverterCurrencyValueTo)\n" +
                "        to CurrencyValue (walkingkooka.convert.ConverterToCurrencyValue)\n" +
                "        Number to CurrencyValue (walkingkooka.convert.ConverterNumberToCurrencyValue)\n" +
                "        TEXT to Currency (walkingkooka.convert.ConverterTextToCurrency)\n" +
                "        TEXT to CurrencyCode (walkingkooka.convert.ConverterTextToCurrencyCode)\n" +
                "        TEXT to CurrencyValue (walkingkooka.convert.ConverterTextToCurrencyValue)\n" +
                "  Character or CharSequence or HasText or String to Character or CharSequence or String (walkingkooka.convert.ConverterCharacterOrCharSequenceOrHasTextOrStringToCharacterOrCharSequenceOrString)\n" +
                "  Collection to (walkingkooka.convert.ConverterCollectionTo)\n" +
                "  Collection to List (walkingkooka.convert.ConverterCollectionToList)\n" +
                "  Color to Number (walkingkooka.color.convert.ColorConverterColorToNumber)\n" +
                "  CurrencyCode to Currency (walkingkooka.convert.ConverterCurrencyCodeToCurrency)\n" +
                "  CurrencyValue to (walkingkooka.convert.ConverterCurrencyValueTo)\n" +
                "  CurrencyValue to Number (walkingkooka.convert.ConverterCurrencyValueToNumber)\n" +
                "  ConverterCustomToString\n" +
                "    \"ENVIRONMENT\"\n" +
                "      ConverterCollection\n" +
                "        to Environment (walkingkooka.environment.convert.EnvironmentConverterToEnvironment)\n" +
                "        Environment to Binary (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToBinary)\n" +
                "        Environment to TEXT (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToString)\n" +
                "        TEXT to Environment (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironment)\n" +
                "        TEXT to EnvironmentValueName (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironmentValueName)\n" +
                "  ConverterCustomToString\n" +
                "    \"EXPRESSION\"\n" +
                "      ConverterCollection\n" +
                "        TEXT to Expression (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpression)\n" +
                "        to Expression (walkingkooka.tree.expression.convert.TreeConverterToExpression)\n" +
                "  Environment to Binary (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToBinary)\n" +
                "  Environment to TEXT (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToString)\n" +
                "  ConverterCustomToString\n" +
                "    \"FORM-AND-VALIDATION\"\n" +
                "      ConverterCollection\n" +
                "        to ValidationCheckbox (walkingkooka.validation.convert.ValidationConverterValidationCheckbox)\n" +
                "        to ValidationChoice (walkingkooka.validation.convert.ValidationConverterToValidationChoice)\n" +
                "        to ValidationChoiceList (walkingkooka.validation.convert.ValidationConverterValidationChoiceList)\n" +
                "        to ValidationErrorList (walkingkooka.validation.convert.ValidationConverterValidationErrorList)\n" +
                "        TEXT to FormName (walkingkooka.validation.convert.ValidationConverterTextToFormName)\n" +
                "        TEXT to ValidationError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToValidationError)\n" +
                "  HasSpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetId)\n" +
                "  HasSpreadsheetReference (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetSelection)\n" +
                "  HasValue to (walkingkooka.convert.ConverterToValue)\n" +
                "  ConverterCustomToString\n" +
                "    \"JSON\"\n" +
                "      ConverterCollection\n" +
                "        JsonNode to type (walkingkooka.tree.json.convert.JsonNodeConverterJsonNodeTo)\n" +
                "        Json TEXT to Object (walkingkooka.tree.json.convert.JsonNodeConverterTextToObject)\n" +
                "        * to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterToJsonNode)\n" +
                "        TEXT to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonNode)\n" +
                "        TEXT to JsonPointer (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonPointer)\n" +
                "        TEXT to JsonSelector (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonSelector)\n" +
                "  Json TEXT to Object (walkingkooka.tree.json.convert.JsonNodeConverterTextToObject)\n" +
                "  JsonNode to type (walkingkooka.tree.json.convert.JsonNodeConverterJsonNodeTo)\n" +
                "  ConverterCustomToString\n" +
                "    \"LOCALE\"\n" +
                "      ConverterCollection\n" +
                "        Locale to String (walkingkooka.convert.ConverterLocaleToString)\n" +
                "        LocaleLike to Locale (walkingkooka.convert.ConverterLocaleToLocale)\n" +
                "        LocaleLike to LocaleLanguageTag (walkingkooka.convert.ConverterLocaleToLocaleLanguageTag)\n" +
                "        ConverterCollection\n" +
                "          to DateTimeSymbols (walkingkooka.convert.ConverterToDateTimeSymbols)\n" +
                "          LocaleLike to DateTimeSymbols (walkingkooka.convert.ConverterLocaleToDateTimeSymbols)\n" +
                "          Properties to DateTimeSymbols (walkingkooka.convert.ConverterPropertiesToDateTimeSymbols)\n" +
                "        ConverterCollection\n" +
                "          to DecimalNumberSymbols (walkingkooka.convert.ConverterToDecimalNumberSymbols)\n" +
                "          LocaleLike to DecimalNumberSymbols (walkingkooka.convert.ConverterLocaleToDecimalNumberSymbols)\n" +
                "          Properties to DecimalNumberSymbols (walkingkooka.convert.ConverterPropertiesToDecimalNumberSymbols)\n" +
                "        TEXT to LocaleLanguageTag (walkingkooka.convert.ConverterTextToLocaleLanguageTag)\n" +
                "  ConverterCustomToString\n" +
                "    \"LOGGING\"\n" +
                "      TEXT to LoggingLevel (walkingkooka.convert.ConverterTextToLoggingLevel)\n" +
                "  Locale to String (walkingkooka.convert.ConverterLocaleToString)\n" +
                "  LocaleLike to Locale (walkingkooka.convert.ConverterLocaleToLocale)\n" +
                "  LocaleLike to LocaleLanguageTag (walkingkooka.convert.ConverterLocaleToLocaleLanguageTag)\n" +
                "  ConverterCustomToString\n" +
                "    \"NUMBER\"\n" +
                "      ConverterCollection\n" +
                "        Number to Number (walkingkooka.tree.expression.convert.TreeConverterNumberToNumber)\n" +
                "        to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterToNumber)\n" +
                "        Number to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterNumberToText)\n" +
                "  Number to Color (walkingkooka.color.convert.ColorConverterNumberToColor)\n" +
                "  Number to CurrencyValue (walkingkooka.convert.ConverterNumberToCurrencyValue)\n" +
                "  Number to Number (walkingkooka.tree.expression.convert.TreeConverterNumberToNumber)\n" +
                "  Number to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterNumberToText)\n" +
                "  Optional to (walkingkooka.convert.ConverterOptionalTo)\n" +
                "  ConverterCustomToString\n" +
                "    \"PIPE STRING LIST\"\n" +
                "      ConverterCollection\n" +
                "        to PipeStringList (walkingkooka.convert.ConverterToPipeStringList)\n" +
                "        TEXT to PipeStringList (walkingkooka.convert.ConverterTextToCollectionListPipeStringList)\n" +
                "  ConverterCustomToString\n" +
                "    \"PLUGINS\"\n" +
                "      ConverterCollection\n" +
                "        to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetFormatterSelector)\n" +
                "        to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetParserSelector)\n" +
                "        to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterToValidatorSelector)\n" +
                "        TEXT to ConverterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToConverterSelector)\n" +
                "        TEXT to CurrencyExchangeRaterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToCurrencyExchangeRaterSelector)\n" +
                "        TEXT to ExpressionFunctionSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpressionFunctionSelector)\n" +
                "        TEXT to SpreadsheetComparatorSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetComparatorSelector)\n" +
                "        TEXT to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetFormatterSelector)\n" +
                "        TEXT to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetParserSelector)\n" +
                "        TEXT to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterTextToValidatorSelector)\n" +
                "  ConverterCustomToString\n" +
                "    \"PROPERTIES\"\n" +
                "      ConverterCollection\n" +
                "        to Properties (walkingkooka.convert.ConverterToProperties)\n" +
                "        TEXT to Properties (walkingkooka.convert.ConverterTextToProperties)\n" +
                "  Properties to DateTimeSymbols (walkingkooka.convert.ConverterPropertiesToDateTimeSymbols)\n" +
                "  Properties to DecimalNumberSymbols (walkingkooka.convert.ConverterPropertiesToDecimalNumberSymbols)\n" +
                "  Properties to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterPropertiesToSpreadsheetMetadata)\n" +
                "  Properties to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterPropertiesToTextStyle)\n" +
                "  SELECTION to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToSpreadsheetSelection)\n" +
                "  SELECTION to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToText)\n" +
                "  ConverterCustomToString\n" +
                "    \"SEMI-COLON STRING LIST\"\n" +
                "      ConverterCollection\n" +
                "        to SemiColonStringList (walkingkooka.convert.ConverterToSemiColonStringList)\n" +
                "        TEXT to SemiColonStringList (walkingkooka.convert.ConverterTextToCollectionListSemiColonStringList)\n" +
                "  ConverterCustomToString\n" +
                "    \"SPREADSHEET METADATA\"\n" +
                "      ConverterCollection\n" +
                "        HasSpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetId)\n" +
                "        Properties to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterPropertiesToSpreadsheetMetadata)\n" +
                "        TEXT to SpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetId)\n" +
                "        SpreadsheetId to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetIdToSpreadsheetMetadata)\n" +
                "        SpreadsheetMetadata to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetMetadataToText)\n" +
                "        TEXT to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadata)\n" +
                "        TEXT to SpreadsheetMetadataPropertyName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataPropertyName)\n" +
                "        TEXT to SpreadsheetName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetName)\n" +
                "  ConverterCustomToString\n" +
                "    \"SPREADSHEET SELECTION\"\n" +
                "      ConverterCollection\n" +
                "        HasSpreadsheetReference (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetSelection)\n" +
                "        SELECTION to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToSpreadsheetSelection)\n" +
                "        SELECTION to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToText)\n" +
                "        TEXT to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetSelection)\n" +
                "  ConverterCustomToString\n" +
                "    \"STORAGE\"\n" +
                "      ConverterCollection\n" +
                "        TEXT to StoragePath (walkingkooka.storage.convert.StorageConverterTextToStoragePath)\n" +
                "        TEXT to Path (walkingkooka.convert.ConverterTextToPath)\n" +
                "        StorageBinary *.csv | text/csv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedCsv)\n" +
                "        StorageBinary *.env | text/x-env to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedEnvironment)\n" +
                "        StorageBinary *.expression.txt | text/expression to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedExpression)\n" +
                "        StorageBinary *.json | application/json to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedJson)\n" +
                "        StorageBinary *.psv | text/psv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedPipeStringList)\n" +
                "        StorageBinary *.properties | text/x-java-properties to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedProperties)\n" +
                "        StorageBinary *.ssv | text/ssv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedSemiColon)\n" +
                "        StorageBinary *.tsv | text/tsv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedTsv)\n" +
                "        StorageBinary *.txt | text/plain to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedTxt)\n" +
                "        * to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueBinary)\n" +
                "        *.csv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedCsv)\n" +
                "        *.env to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedEnvironment)\n" +
                "        *.expression.txt to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedExpression)\n" +
                "        *.json to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedJson)\n" +
                "        *.psv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedPipeStringList)\n" +
                "        *.properties to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedProperties)\n" +
                "        *.ssv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedSemiColonStringList)\n" +
                "        *.tsv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedTsv)\n" +
                "        *.txt to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedTxt)\n" +
                "        *.csv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedCsv)\n" +
                "        *.env to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedEnvironment)\n" +
                "        *.expression.txt to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedExpression)\n" +
                "        *.json to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedJson)\n" +
                "        *.psv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedPipeStringList)\n" +
                "        *.properties to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedProperties)\n" +
                "        *.ssv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedSemiColonStringList)\n" +
                "        *.tsv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedTsv)\n" +
                "        *.txt to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedTxt)\n" +
                "        StorageValue to Binary to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinaryBinary)\n" +
                "        StorageValue to MultiLineText to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinaryMultiLineText)\n" +
                "  ConverterCustomToString\n" +
                "    \"STYLE\"\n" +
                "      ConverterCollection\n" +
                "        to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterToTextStyle)\n" +
                "        to Styleable (walkingkooka.tree.text.convert.TreeTextConverterToStyleable)\n" +
                "        Properties to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterPropertiesToTextStyle)\n" +
                "        TEXT to Border (walkingkooka.tree.text.convert.TreeTextConverterTextToBorder)\n" +
                "        TEXT to Margin (walkingkooka.tree.text.convert.TreeTextConverterTextToMargin)\n" +
                "        TEXT to Padding (walkingkooka.tree.text.convert.TreeTextConverterTextToPadding)\n" +
                "        TEXT to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStyle)\n" +
                "        TEXT to TextStylePropertyName (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStylePropertyName)\n" +
                "  SpreadsheetCellSet (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetCellSet)\n" +
                "  SpreadsheetError to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToNumber)\n" +
                "  SpreadsheetError to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToSpreadsheetError)\n" +
                "  SpreadsheetId to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetIdToSpreadsheetMetadata)\n" +
                "  SpreadsheetMetadata to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetMetadataToText)\n" +
                "  StorageBinary *.csv | text/csv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedCsv)\n" +
                "  StorageBinary *.env | text/x-env to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedEnvironment)\n" +
                "  StorageBinary *.expression.txt | text/expression to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedExpression)\n" +
                "  StorageBinary *.json | application/json to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedJson)\n" +
                "  StorageBinary *.properties | text/x-java-properties to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedProperties)\n" +
                "  StorageBinary *.psv | text/psv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedPipeStringList)\n" +
                "  StorageBinary *.ssv | text/ssv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedSemiColon)\n" +
                "  StorageBinary *.tsv | text/tsv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedTsv)\n" +
                "  StorageBinary *.txt | text/plain to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedTxt)\n" +
                "  StorageValue to Binary to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinaryBinary)\n" +
                "  StorageValue to MultiLineText to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinaryMultiLineText)\n" +
                "  StorageValueInfoList -> Text (walkingkooka.storage.convert.StorageConverterStorageValueInfoListToText)\n" +
                "  ConverterCustomToString\n" +
                "    \"TEMPLATE\"\n" +
                "      TEXT to TemplateValueName (walkingkooka.template.convert.TextToTemplateValueNameConverter)\n" +
                "  ConverterCustomToString\n" +
                "    \"TEXT\"\n" +
                "      ConverterCollection\n" +
                "        ConverterCustomToString\n" +
                "          \"CSV\"\n" +
                "            ConverterCollection\n" +
                "              to CsvStringList (walkingkooka.convert.ConverterToCsvStringList)\n" +
                "              TEXT to CsvStringList (walkingkooka.convert.ConverterTextToCollectionListCsvStringList)\n" +
                "        ConverterCustomToString\n" +
                "          \"PIPE STRING LIST\"\n" +
                "            ConverterCollection\n" +
                "              to PipeStringList (walkingkooka.convert.ConverterToPipeStringList)\n" +
                "              TEXT to PipeStringList (walkingkooka.convert.ConverterTextToCollectionListPipeStringList)\n" +
                "        ConverterCustomToString\n" +
                "          \"SEMI-COLON STRING LIST\"\n" +
                "            ConverterCollection\n" +
                "              to SemiColonStringList (walkingkooka.convert.ConverterToSemiColonStringList)\n" +
                "              TEXT to SemiColonStringList (walkingkooka.convert.ConverterTextToCollectionListSemiColonStringList)\n" +
                "        ConverterCustomToString\n" +
                "          \"TSV\"\n" +
                "            ConverterCollection\n" +
                "              to TsvStringList (walkingkooka.convert.ConverterToTsvStringList)\n" +
                "              TEXT to TsvStringList (walkingkooka.convert.ConverterTextToCollectionListTsvStringList)\n" +
                "        Binary to TEXT (walkingkooka.convert.ConverterBinaryToString)\n" +
                "        to MultiLineText (walkingkooka.convert.ConverterToMultiLineText)\n" +
                "        to Text (walkingkooka.convert.ConverterToText)\n" +
                "        TEXT to Charset (walkingkooka.convert.ConverterTextToCharset)\n" +
                "        TEXT to Indentation (walkingkooka.convert.ConverterTextToIndentation)\n" +
                "        TEXT to LineEnding (walkingkooka.convert.ConverterTextToLineEnding)\n" +
                "        * to String (walkingkooka.convert.ConverterObjectToString)\n" +
                "  TEXT to Binary (walkingkooka.convert.ConverterTextToBinary)\n" +
                "  TEXT to BooleanList (walkingkooka.convert.ConverterTextToCollectionListBooleanList)\n" +
                "  TEXT to Border (walkingkooka.tree.text.convert.TreeTextConverterTextToBorder)\n" +
                "  TEXT to Charset (walkingkooka.convert.ConverterTextToCharset)\n" +
                "  TEXT to Color (walkingkooka.color.convert.ColorConverterTextToColor)\n" +
                "  TEXT to ConverterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToConverterSelector)\n" +
                "  TEXT to CsvStringList (walkingkooka.convert.ConverterTextToCollectionListCsvStringList)\n" +
                "  TEXT to Currency (walkingkooka.convert.ConverterTextToCurrency)\n" +
                "  TEXT to CurrencyCode (walkingkooka.convert.ConverterTextToCurrencyCode)\n" +
                "  TEXT to CurrencyExchangeRaterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToCurrencyExchangeRaterSelector)\n" +
                "  TEXT to CurrencyValue (walkingkooka.convert.ConverterTextToCurrencyValue)\n" +
                "  TEXT to EmailAddress (walkingkooka.net.convert.NetConverterTextToEmailAddress)\n" +
                "  TEXT to Environment (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironment)\n" +
                "  TEXT to EnvironmentValueName (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironmentValueName)\n" +
                "  TEXT to Expression (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpression)\n" +
                "  TEXT to ExpressionFunctionSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpressionFunctionSelector)\n" +
                "  TEXT to Flag (walkingkooka.tree.text.convert.TreeTextConverterTextToFlag)\n" +
                "  TEXT to FormName (walkingkooka.validation.convert.ValidationConverterTextToFormName)\n" +
                "  TEXT to HasHostAddress (walkingkooka.net.convert.NetConverterTextToHasHostAddress)\n" +
                "  TEXT to HostAddress (walkingkooka.net.convert.NetConverterTextToHostAddress)\n" +
                "  TEXT to Indentation (walkingkooka.convert.ConverterTextToIndentation)\n" +
                "  TEXT to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonNode)\n" +
                "  TEXT to JsonPointer (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonPointer)\n" +
                "  TEXT to JsonSelector (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonSelector)\n" +
                "  TEXT to LineEnding (walkingkooka.convert.ConverterTextToLineEnding)\n" +
                "  TEXT to LocalDateList (walkingkooka.convert.ConverterTextToCollectionListLocalDateList)\n" +
                "  TEXT to LocalDateTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalDateTimeList)\n" +
                "  TEXT to LocalTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalTimeList)\n" +
                "  TEXT to Locale (walkingkooka.convert.ConverterTextToLocale)\n" +
                "  TEXT to LocaleLanguageTag (walkingkooka.convert.ConverterTextToLocaleLanguageTag)\n" +
                "  TEXT to LoggingLevel (walkingkooka.convert.ConverterTextToLoggingLevel)\n" +
                "  TEXT to Margin (walkingkooka.tree.text.convert.TreeTextConverterTextToMargin)\n" +
                "  TEXT to MediaType (walkingkooka.net.convert.NetConverterTextToMediaType)\n" +
                "  TEXT to NumberList (walkingkooka.convert.ConverterTextToCollectionListNumberList)\n" +
                "  TEXT to Padding (walkingkooka.tree.text.convert.TreeTextConverterTextToPadding)\n" +
                "  TEXT to Path (walkingkooka.convert.ConverterTextToPath)\n" +
                "  TEXT to PipeStringList (walkingkooka.convert.ConverterTextToCollectionListPipeStringList)\n" +
                "  TEXT to Properties (walkingkooka.convert.ConverterTextToProperties)\n" +
                "  TEXT to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetSelection)\n" +
                "  TEXT to SemiColonStringList (walkingkooka.convert.ConverterTextToCollectionListSemiColonStringList)\n" +
                "  TEXT to SpreadsheetComparatorSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetComparatorSelector)\n" +
                "  TEXT to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetError)\n" +
                "  TEXT to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetFormatterSelector)\n" +
                "  TEXT to SpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetId)\n" +
                "  TEXT to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadata)\n" +
                "  TEXT to SpreadsheetMetadata Color (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataColor)\n" +
                "  TEXT to SpreadsheetMetadataPropertyName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataPropertyName)\n" +
                "  TEXT to SpreadsheetName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetName)\n" +
                "  TEXT to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetParserSelector)\n" +
                "  TEXT to SpreadsheetText (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetText)\n" +
                "  TEXT to StoragePath (walkingkooka.storage.convert.StorageConverterTextToStoragePath)\n" +
                "  TEXT to StringList (walkingkooka.convert.ConverterTextToCollectionListStringList)\n" +
                "  TEXT to TemplateValueName (walkingkooka.template.convert.TextToTemplateValueNameConverter)\n" +
                "  TEXT to TextNode (walkingkooka.tree.text.convert.TreeTextConverterTextToTextNode)\n" +
                "  TEXT to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStyle)\n" +
                "  TEXT to TextStylePropertyName (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStylePropertyName)\n" +
                "  TEXT to TsvStringList (walkingkooka.convert.ConverterTextToCollectionListTsvStringList)\n" +
                "  TEXT to Url (walkingkooka.net.convert.NetConverterTextToUrl)\n" +
                "  TEXT to UrlFragment (walkingkooka.net.convert.NetConverterTextToUrlFragment)\n" +
                "  TEXT to UrlQueryString (walkingkooka.net.convert.NetConverterTextToUrlQueryString)\n" +
                "  TEXT to ValidationError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToValidationError)\n" +
                "  TEXT to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterTextToValidatorSelector)\n" +
                "  TEXT to ValueType (walkingkooka.validation.convert.ValidationConverterTextToValueType)\n" +
                "  TEXT to WebColorName (walkingkooka.color.convert.ColorConverterTextToWebColorName)\n" +
                "  TEXT to ZoneOffset (walkingkooka.convert.ConverterTextToZoneOffset)\n" +
                "  ConverterCustomToString\n" +
                "    \"TEXTNODE\"\n" +
                "      ConverterCollection\n" +
                "        to TextNode (walkingkooka.tree.text.convert.TreeTextConverterToTextNode)\n" +
                "        Url to Hyperlink (walkingkooka.tree.text.convert.TreeTextConverterUrlToHyperlink)\n" +
                "        Url to Image (walkingkooka.tree.text.convert.TreeTextConverterUrlToImage)\n" +
                "        TEXT to Flag (walkingkooka.tree.text.convert.TreeTextConverterTextToFlag)\n" +
                "        TEXT to SpreadsheetText (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetText)\n" +
                "        TEXT to TextNode (walkingkooka.tree.text.convert.TreeTextConverterTextToTextNode)\n" +
                "  ConverterCustomToString\n" +
                "    \"TSV\"\n" +
                "      ConverterCollection\n" +
                "        to TsvStringList (walkingkooka.convert.ConverterToTsvStringList)\n" +
                "        TEXT to TsvStringList (walkingkooka.convert.ConverterTextToCollectionListTsvStringList)\n" +
                "  ConverterCustomToString\n" +
                "    \"URL\"\n" +
                "      ConverterCollection\n" +
                "        TEXT to Url (walkingkooka.net.convert.NetConverterTextToUrl)\n" +
                "        Url to Hyperlink (walkingkooka.tree.text.convert.TreeTextConverterUrlToHyperlink)\n" +
                "        Url to Image (walkingkooka.tree.text.convert.TreeTextConverterUrlToImage)\n" +
                "  Url to Hyperlink (walkingkooka.tree.text.convert.TreeTextConverterUrlToHyperlink)\n" +
                "  Url to Image (walkingkooka.tree.text.convert.TreeTextConverterUrlToImage)\n" +
                "  ConverterCustomToString\n" +
                "    \"VALUE\"\n" +
                "      ConverterCollection\n" +
                "        SpreadsheetError to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToNumber)\n" +
                "        null to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterNullToNumber)\n" +
                "        ConverterCustomToString\n" +
                "          \"SPREADSHEET SELECTION\"\n" +
                "            ConverterCollection\n" +
                "              HasSpreadsheetReference (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetSelection)\n" +
                "              SELECTION to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToSpreadsheetSelection)\n" +
                "              SELECTION to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToText)\n" +
                "              TEXT to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetSelection)\n" +
                "        SpreadsheetError to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToSpreadsheetError)\n" +
                "        TEXT to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetError)\n" +
                "        to ValueType (walkingkooka.validation.convert.ValidationConverterToValueType)\n" +
                "        TEXT to ValueType (walkingkooka.validation.convert.ValidationConverterTextToValueType)\n" +
                "        TEXT to ZoneOffset (walkingkooka.convert.ConverterTextToZoneOffset)\n" +
                "        SpreadsheetCellSet (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetCellSet)\n" +
                "        Collection to List (walkingkooka.convert.ConverterCollectionToList)\n" +
                "        TEXT to BooleanList (walkingkooka.convert.ConverterTextToCollectionListBooleanList)\n" +
                "        TEXT to LocalDateList (walkingkooka.convert.ConverterTextToCollectionListLocalDateList)\n" +
                "        TEXT to LocalDateTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalDateTimeList)\n" +
                "        TEXT to NumberList (walkingkooka.convert.ConverterTextToCollectionListNumberList)\n" +
                "        TEXT to LocalTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalTimeList)\n" +
                "        TEXT to StringList (walkingkooka.convert.ConverterTextToCollectionListStringList)\n" +
                "  ConverterCustomToString\n" +
                "    \"collection (null-to-number, simple, boolean, number, date-time, locale, value, color, expression, environment, currency, logging, plugins, spreadsheet-metadata, style, text-node, template, net, form-and-validation, optional-to, collection-to, text, json, error-throwing)\"\n" +
                "      ConverterCollection\n" +
                "        ConverterCustomToString\n" +
                "          \"null-to-number\"\n" +
                "            null to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterNullToNumber)\n" +
                "        simple (walkingkooka.convert.ConverterSimple)\n" +
                "        ConverterCustomToString\n" +
                "          \"boolean\"\n" +
                "            ConverterCollection\n" +
                "              to Boolean (walkingkooka.spreadsheet.convert.SpreadsheetConverterToBoolean)\n" +
                "              Boolean to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterBooleanToText)\n" +
                "        ConverterCustomToString\n" +
                "          \"number\"\n" +
                "            ConverterCollection\n" +
                "              Number to Number (walkingkooka.tree.expression.convert.TreeConverterNumberToNumber)\n" +
                "              to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterToNumber)\n" +
                "              Number to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterNumberToText)\n" +
                "        ConverterCustomToString\n" +
                "          \"date-time\"\n" +
                "            dateTime (walkingkooka.spreadsheet.convert.SpreadsheetConverterDateTime)\n" +
                "        ConverterCustomToString\n" +
                "          \"locale\"\n" +
                "            ConverterCollection\n" +
                "              Locale to String (walkingkooka.convert.ConverterLocaleToString)\n" +
                "              LocaleLike to Locale (walkingkooka.convert.ConverterLocaleToLocale)\n" +
                "              LocaleLike to LocaleLanguageTag (walkingkooka.convert.ConverterLocaleToLocaleLanguageTag)\n" +
                "              ConverterCollection\n" +
                "                to DateTimeSymbols (walkingkooka.convert.ConverterToDateTimeSymbols)\n" +
                "                LocaleLike to DateTimeSymbols (walkingkooka.convert.ConverterLocaleToDateTimeSymbols)\n" +
                "                Properties to DateTimeSymbols (walkingkooka.convert.ConverterPropertiesToDateTimeSymbols)\n" +
                "              ConverterCollection\n" +
                "                to DecimalNumberSymbols (walkingkooka.convert.ConverterToDecimalNumberSymbols)\n" +
                "                LocaleLike to DecimalNumberSymbols (walkingkooka.convert.ConverterLocaleToDecimalNumberSymbols)\n" +
                "                Properties to DecimalNumberSymbols (walkingkooka.convert.ConverterPropertiesToDecimalNumberSymbols)\n" +
                "              TEXT to LocaleLanguageTag (walkingkooka.convert.ConverterTextToLocaleLanguageTag)\n" +
                "        ConverterCustomToString\n" +
                "          \"value\"\n" +
                "            ConverterCollection\n" +
                "              SpreadsheetError to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToNumber)\n" +
                "              null to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterNullToNumber)\n" +
                "              ConverterCustomToString\n" +
                "                \"SPREADSHEET SELECTION\"\n" +
                "                  ConverterCollection\n" +
                "                    HasSpreadsheetReference (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetSelection)\n" +
                "                    SELECTION to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToSpreadsheetSelection)\n" +
                "                    SELECTION to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToText)\n" +
                "                    TEXT to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetSelection)\n" +
                "              SpreadsheetError to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToSpreadsheetError)\n" +
                "              TEXT to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetError)\n" +
                "              to ValueType (walkingkooka.validation.convert.ValidationConverterToValueType)\n" +
                "              TEXT to ValueType (walkingkooka.validation.convert.ValidationConverterTextToValueType)\n" +
                "              TEXT to ZoneOffset (walkingkooka.convert.ConverterTextToZoneOffset)\n" +
                "              SpreadsheetCellSet (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetCellSet)\n" +
                "              Collection to List (walkingkooka.convert.ConverterCollectionToList)\n" +
                "              TEXT to BooleanList (walkingkooka.convert.ConverterTextToCollectionListBooleanList)\n" +
                "              TEXT to LocalDateList (walkingkooka.convert.ConverterTextToCollectionListLocalDateList)\n" +
                "              TEXT to LocalDateTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalDateTimeList)\n" +
                "              TEXT to NumberList (walkingkooka.convert.ConverterTextToCollectionListNumberList)\n" +
                "              TEXT to LocalTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalTimeList)\n" +
                "              TEXT to StringList (walkingkooka.convert.ConverterTextToCollectionListStringList)\n" +
                "        ConverterCustomToString\n" +
                "          \"color\"\n" +
                "            ConverterCollection\n" +
                "              to Color (walkingkooka.color.convert.ColorConverterToColor)\n" +
                "              TEXT to Color (walkingkooka.color.convert.ColorConverterTextToColor)\n" +
                "              Color to Number (walkingkooka.color.convert.ColorConverterColorToNumber)\n" +
                "              Number to Color (walkingkooka.color.convert.ColorConverterNumberToColor)\n" +
                "              to ColorProperties (walkingkooka.color.convert.ColorConverterToColorProperties)\n" +
                "              TEXT to SpreadsheetMetadata Color (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataColor)\n" +
                "        ConverterCustomToString\n" +
                "          \"expression\"\n" +
                "            ConverterCollection\n" +
                "              TEXT to Expression (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpression)\n" +
                "              to Expression (walkingkooka.tree.expression.convert.TreeConverterToExpression)\n" +
                "        ConverterCustomToString\n" +
                "          \"environment\"\n" +
                "            ConverterCollection\n" +
                "              to Environment (walkingkooka.environment.convert.EnvironmentConverterToEnvironment)\n" +
                "              Environment to Binary (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToBinary)\n" +
                "              Environment to TEXT (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToString)\n" +
                "              TEXT to Environment (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironment)\n" +
                "              TEXT to EnvironmentValueName (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironmentValueName)\n" +
                "        ConverterCustomToString\n" +
                "          \"currency\"\n" +
                "            ConverterCollection\n" +
                "              to Currency (walkingkooka.convert.ConverterToCurrency)\n" +
                "              to CurrencyCode (walkingkooka.convert.ConverterToCurrencyCode)\n" +
                "              CurrencyCode to Currency (walkingkooka.convert.ConverterCurrencyCodeToCurrency)\n" +
                "              CurrencyValue to Number (walkingkooka.convert.ConverterCurrencyValueToNumber)\n" +
                "              CurrencyValue to (walkingkooka.convert.ConverterCurrencyValueTo)\n" +
                "              to CurrencyValue (walkingkooka.convert.ConverterToCurrencyValue)\n" +
                "              Number to CurrencyValue (walkingkooka.convert.ConverterNumberToCurrencyValue)\n" +
                "              TEXT to Currency (walkingkooka.convert.ConverterTextToCurrency)\n" +
                "              TEXT to CurrencyCode (walkingkooka.convert.ConverterTextToCurrencyCode)\n" +
                "              TEXT to CurrencyValue (walkingkooka.convert.ConverterTextToCurrencyValue)\n" +
                "        ConverterCustomToString\n" +
                "          \"logging\"\n" +
                "            TEXT to LoggingLevel (walkingkooka.convert.ConverterTextToLoggingLevel)\n" +
                "        ConverterCustomToString\n" +
                "          \"plugins\"\n" +
                "            ConverterCollection\n" +
                "              to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetFormatterSelector)\n" +
                "              to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetParserSelector)\n" +
                "              to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterToValidatorSelector)\n" +
                "              TEXT to ConverterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToConverterSelector)\n" +
                "              TEXT to CurrencyExchangeRaterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToCurrencyExchangeRaterSelector)\n" +
                "              TEXT to ExpressionFunctionSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpressionFunctionSelector)\n" +
                "              TEXT to SpreadsheetComparatorSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetComparatorSelector)\n" +
                "              TEXT to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetFormatterSelector)\n" +
                "              TEXT to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetParserSelector)\n" +
                "              TEXT to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterTextToValidatorSelector)\n" +
                "        ConverterCustomToString\n" +
                "          \"spreadsheet-metadata\"\n" +
                "            ConverterCollection\n" +
                "              HasSpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetId)\n" +
                "              Properties to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterPropertiesToSpreadsheetMetadata)\n" +
                "              TEXT to SpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetId)\n" +
                "              SpreadsheetId to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetIdToSpreadsheetMetadata)\n" +
                "              SpreadsheetMetadata to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetMetadataToText)\n" +
                "              TEXT to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadata)\n" +
                "              TEXT to SpreadsheetMetadataPropertyName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataPropertyName)\n" +
                "              TEXT to SpreadsheetName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetName)\n" +
                "        ConverterCustomToString\n" +
                "          \"style\"\n" +
                "            ConverterCollection\n" +
                "              to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterToTextStyle)\n" +
                "              to Styleable (walkingkooka.tree.text.convert.TreeTextConverterToStyleable)\n" +
                "              Properties to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterPropertiesToTextStyle)\n" +
                "              TEXT to Border (walkingkooka.tree.text.convert.TreeTextConverterTextToBorder)\n" +
                "              TEXT to Margin (walkingkooka.tree.text.convert.TreeTextConverterTextToMargin)\n" +
                "              TEXT to Padding (walkingkooka.tree.text.convert.TreeTextConverterTextToPadding)\n" +
                "              TEXT to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStyle)\n" +
                "              TEXT to TextStylePropertyName (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStylePropertyName)\n" +
                "        ConverterCustomToString\n" +
                "          \"text-node\"\n" +
                "            ConverterCollection\n" +
                "              to TextNode (walkingkooka.tree.text.convert.TreeTextConverterToTextNode)\n" +
                "              Url to Hyperlink (walkingkooka.tree.text.convert.TreeTextConverterUrlToHyperlink)\n" +
                "              Url to Image (walkingkooka.tree.text.convert.TreeTextConverterUrlToImage)\n" +
                "              TEXT to Flag (walkingkooka.tree.text.convert.TreeTextConverterTextToFlag)\n" +
                "              TEXT to SpreadsheetText (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetText)\n" +
                "              TEXT to TextNode (walkingkooka.tree.text.convert.TreeTextConverterTextToTextNode)\n" +
                "        ConverterCustomToString\n" +
                "          \"template\"\n" +
                "            TEXT to TemplateValueName (walkingkooka.template.convert.TextToTemplateValueNameConverter)\n" +
                "        ConverterCustomToString\n" +
                "          \"net\"\n" +
                "            ConverterCollection\n" +
                "              to HasHostAddress (walkingkooka.net.convert.NetConverterToHasHostAddress)\n" +
                "              to HostAddress (walkingkooka.net.convert.NetConverterToHostAddress)\n" +
                "              TEXT to HasHostAddress (walkingkooka.net.convert.NetConverterTextToHasHostAddress)\n" +
                "              TEXT to EmailAddress (walkingkooka.net.convert.NetConverterTextToEmailAddress)\n" +
                "              TEXT to HostAddress (walkingkooka.net.convert.NetConverterTextToHostAddress)\n" +
                "              TEXT to MediaType (walkingkooka.net.convert.NetConverterTextToMediaType)\n" +
                "              TEXT to Url (walkingkooka.net.convert.NetConverterTextToUrl)\n" +
                "              TEXT to UrlFragment (walkingkooka.net.convert.NetConverterTextToUrlFragment)\n" +
                "              TEXT to UrlQueryString (walkingkooka.net.convert.NetConverterTextToUrlQueryString)\n" +
                "        ConverterCustomToString\n" +
                "          \"form-and-validation\"\n" +
                "            ConverterCollection\n" +
                "              to ValidationCheckbox (walkingkooka.validation.convert.ValidationConverterValidationCheckbox)\n" +
                "              to ValidationChoice (walkingkooka.validation.convert.ValidationConverterToValidationChoice)\n" +
                "              to ValidationChoiceList (walkingkooka.validation.convert.ValidationConverterValidationChoiceList)\n" +
                "              to ValidationErrorList (walkingkooka.validation.convert.ValidationConverterValidationErrorList)\n" +
                "              TEXT to FormName (walkingkooka.validation.convert.ValidationConverterTextToFormName)\n" +
                "              TEXT to ValidationError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToValidationError)\n" +
                "        ConverterCustomToString\n" +
                "          \"optional-to\"\n" +
                "            Optional to (walkingkooka.convert.ConverterOptionalTo)\n" +
                "        ConverterCustomToString\n" +
                "          \"collection-to\"\n" +
                "            Collection to (walkingkooka.convert.ConverterCollectionTo)\n" +
                "        ConverterCustomToString\n" +
                "          \"text\"\n" +
                "            ConverterCollection\n" +
                "              ConverterCustomToString\n" +
                "                \"CSV\"\n" +
                "                  ConverterCollection\n" +
                "                    to CsvStringList (walkingkooka.convert.ConverterToCsvStringList)\n" +
                "                    TEXT to CsvStringList (walkingkooka.convert.ConverterTextToCollectionListCsvStringList)\n" +
                "              ConverterCustomToString\n" +
                "                \"PIPE STRING LIST\"\n" +
                "                  ConverterCollection\n" +
                "                    to PipeStringList (walkingkooka.convert.ConverterToPipeStringList)\n" +
                "                    TEXT to PipeStringList (walkingkooka.convert.ConverterTextToCollectionListPipeStringList)\n" +
                "              ConverterCustomToString\n" +
                "                \"SEMI-COLON STRING LIST\"\n" +
                "                  ConverterCollection\n" +
                "                    to SemiColonStringList (walkingkooka.convert.ConverterToSemiColonStringList)\n" +
                "                    TEXT to SemiColonStringList (walkingkooka.convert.ConverterTextToCollectionListSemiColonStringList)\n" +
                "              ConverterCustomToString\n" +
                "                \"TSV\"\n" +
                "                  ConverterCollection\n" +
                "                    to TsvStringList (walkingkooka.convert.ConverterToTsvStringList)\n" +
                "                    TEXT to TsvStringList (walkingkooka.convert.ConverterTextToCollectionListTsvStringList)\n" +
                "              Binary to TEXT (walkingkooka.convert.ConverterBinaryToString)\n" +
                "              to MultiLineText (walkingkooka.convert.ConverterToMultiLineText)\n" +
                "              to Text (walkingkooka.convert.ConverterToText)\n" +
                "              TEXT to Charset (walkingkooka.convert.ConverterTextToCharset)\n" +
                "              TEXT to Indentation (walkingkooka.convert.ConverterTextToIndentation)\n" +
                "              TEXT to LineEnding (walkingkooka.convert.ConverterTextToLineEnding)\n" +
                "              * to String (walkingkooka.convert.ConverterObjectToString)\n" +
                "        ConverterCustomToString\n" +
                "          \"json\"\n" +
                "            ConverterCollection\n" +
                "              JsonNode to type (walkingkooka.tree.json.convert.JsonNodeConverterJsonNodeTo)\n" +
                "              Json TEXT to Object (walkingkooka.tree.json.convert.JsonNodeConverterTextToObject)\n" +
                "              * to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterToJsonNode)\n" +
                "              TEXT to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonNode)\n" +
                "              TEXT to JsonPointer (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonPointer)\n" +
                "              TEXT to JsonSelector (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonSelector)\n" +
                "        ConverterCustomToString\n" +
                "          \"error-throwing\"\n" +
                "            throws SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorThrowing)\n" +
                "  ConverterCustomToString\n" +
                "    \"net\"\n" +
                "      ConverterCollection\n" +
                "        to HasHostAddress (walkingkooka.net.convert.NetConverterToHasHostAddress)\n" +
                "        to HostAddress (walkingkooka.net.convert.NetConverterToHostAddress)\n" +
                "        TEXT to HasHostAddress (walkingkooka.net.convert.NetConverterTextToHasHostAddress)\n" +
                "        TEXT to EmailAddress (walkingkooka.net.convert.NetConverterTextToEmailAddress)\n" +
                "        TEXT to HostAddress (walkingkooka.net.convert.NetConverterTextToHostAddress)\n" +
                "        TEXT to MediaType (walkingkooka.net.convert.NetConverterTextToMediaType)\n" +
                "        TEXT to Url (walkingkooka.net.convert.NetConverterTextToUrl)\n" +
                "        TEXT to UrlFragment (walkingkooka.net.convert.NetConverterTextToUrlFragment)\n" +
                "        TEXT to UrlQueryString (walkingkooka.net.convert.NetConverterTextToUrlQueryString)\n" +
                "  never (walkingkooka.convert.ConverterNever)\n" +
                "  null to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterNullToNumber)\n" +
                "  simple (walkingkooka.convert.ConverterSimple)\n" +
                "  throws SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorThrowing)\n" +
                "  to Binary (walkingkooka.convert.ConverterToBinary)\n" +
                "  to Boolean (walkingkooka.spreadsheet.convert.SpreadsheetConverterToBoolean)\n" +
                "  to Color (walkingkooka.color.convert.ColorConverterToColor)\n" +
                "  to ColorProperties (walkingkooka.color.convert.ColorConverterToColorProperties)\n" +
                "  to CsvStringList (walkingkooka.convert.ConverterToCsvStringList)\n" +
                "  to Currency (walkingkooka.convert.ConverterToCurrency)\n" +
                "  to CurrencyCode (walkingkooka.convert.ConverterToCurrencyCode)\n" +
                "  to CurrencyValue (walkingkooka.convert.ConverterToCurrencyValue)\n" +
                "  to DateTimeSymbols (walkingkooka.convert.ConverterToDateTimeSymbols)\n" +
                "  ConverterCollection\n" +
                "    to DateTimeSymbols (walkingkooka.convert.ConverterToDateTimeSymbols)\n" +
                "    LocaleLike to DateTimeSymbols (walkingkooka.convert.ConverterLocaleToDateTimeSymbols)\n" +
                "    Properties to DateTimeSymbols (walkingkooka.convert.ConverterPropertiesToDateTimeSymbols)\n" +
                "  to DecimalNumberSymbols (walkingkooka.convert.ConverterToDecimalNumberSymbols)\n" +
                "  ConverterCollection\n" +
                "    to DecimalNumberSymbols (walkingkooka.convert.ConverterToDecimalNumberSymbols)\n" +
                "    LocaleLike to DecimalNumberSymbols (walkingkooka.convert.ConverterLocaleToDecimalNumberSymbols)\n" +
                "    Properties to DecimalNumberSymbols (walkingkooka.convert.ConverterPropertiesToDecimalNumberSymbols)\n" +
                "  to Environment (walkingkooka.environment.convert.EnvironmentConverterToEnvironment)\n" +
                "  to Expression (walkingkooka.tree.expression.convert.TreeConverterToExpression)\n" +
                "  to HasHostAddress (walkingkooka.net.convert.NetConverterToHasHostAddress)\n" +
                "  to HostAddress (walkingkooka.net.convert.NetConverterToHostAddress)\n" +
                "  to MultiLineText (walkingkooka.convert.ConverterToMultiLineText)\n" +
                "  to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterToNumber)\n" +
                "  to PipeStringList (walkingkooka.convert.ConverterToPipeStringList)\n" +
                "  to Properties (walkingkooka.convert.ConverterToProperties)\n" +
                "  to SemiColonStringList (walkingkooka.convert.ConverterToSemiColonStringList)\n" +
                "  to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetFormatterSelector)\n" +
                "  to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetParserSelector)\n" +
                "  to Styleable (walkingkooka.tree.text.convert.TreeTextConverterToStyleable)\n" +
                "  to Text (walkingkooka.convert.ConverterToText)\n" +
                "  to TextNode (walkingkooka.tree.text.convert.TreeTextConverterToTextNode)\n" +
                "  to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterToTextStyle)\n" +
                "  to TsvStringList (walkingkooka.convert.ConverterToTsvStringList)\n" +
                "  to ValidationCheckbox (walkingkooka.validation.convert.ValidationConverterValidationCheckbox)\n" +
                "  to ValidationChoice (walkingkooka.validation.convert.ValidationConverterToValidationChoice)\n" +
                "  to ValidationChoiceList (walkingkooka.validation.convert.ValidationConverterValidationChoiceList)\n" +
                "  to ValidationErrorList (walkingkooka.validation.convert.ValidationConverterValidationErrorList)\n" +
                "  to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterToValidatorSelector)\n" +
                "  to ValueType (walkingkooka.validation.convert.ValidationConverterToValueType)\n"
        );
    }

    // binary..........................................................................................................

    @Test
    public void testBinaryConvertBinaryToString() {
        final String text = "HelloWorld123";

        this.binaryConvertAndCheck(
            Binary.with(
                text.getBytes(CHARSET)
            ),
            text
        );
    }

    @Test
    public void testBinaryConvertStringToBinary() {
        final String text = "HelloWorld123";

        this.binaryConvertAndCheck(
            text,
            Binary.with(
                text.getBytes(CHARSET)
            )
        );
    }

    private void binaryConvertAndCheck(final Object value,
                                       final Object expected) {
        this.binaryConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void binaryConvertAndCheck(final Object value,
                                           final Class<T> type,
                                           final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.binary(),
            value,
            type,
            new FakeSpreadsheetConverterContext() {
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
                public <TT> Either<TT, String> convert(final Object value,
                                                       final Class<TT> target) {
                    return this.converter.convert(
                        value,
                        target,
                        this
                    );
                }

                private final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.collection(
                    Lists.of(
                        SpreadsheetConverters.text(),
                        SpreadsheetConverters.binary()
                    )
                );

                @Override
                public Charset charset() {
                    return CHARSET;
                }
            },
            expected
        );
    }

    @Test
    public void testBinaryPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.binary(),
            "ConverterCustomToString\n" +
                "  \"BINARY\"\n" +
                "    ConverterCollection\n" +
                "      to Binary (walkingkooka.convert.ConverterToBinary)\n" +
                "      Binary to TEXT (walkingkooka.convert.ConverterBinaryToString)\n" +
                "      TEXT to Binary (walkingkooka.convert.ConverterTextToBinary)\n"
        );
    }

    // boolean..........................................................................................................

    @Test
    public void testBooleanConvertBooleanTrueToString() {
        this.booleanConvertAndCheck(
            Boolean.TRUE,
            SpreadsheetStrings.BOOLEAN_TRUE
        );
    }

    @Test
    public void testBooleanConvertBooleanFalseToString() {
        this.booleanConvertAndCheck(
            Boolean.FALSE,
            SpreadsheetStrings.BOOLEAN_FALSE
        );
    }

    @Test
    public void testBooleanConvertStringTrueCapitalisedToBoolean() {
        this.booleanConvertAndCheck(
            "True",
            Boolean.TRUE
        );
    }

    @Test
    public void testBooleanConvertStringFalseCapitalisedToBoolean() {
        this.booleanConvertAndCheck(
            "False",
            Boolean.FALSE
        );
    }

    @Test
    public void testBooleanConvertStringTrueUppercaseToBoolean() {
        this.booleanConvertAndCheck(
            "TRUE",
            Boolean.TRUE
        );
    }

    @Test
    public void testBooleanConvertStringFalseUppercaseToBoolean() {
        this.booleanConvertAndCheck(
            "FALSE",
            Boolean.FALSE
        );
    }

    @Test
    public void testBooleanConvertStringTrueLowercaseToBoolean() {
        this.booleanConvertAndCheck(
            "false",
            Boolean.FALSE
        );
    }

    private void booleanConvertAndCheck(final Object value,
                                        final Object expected) {
        this.booleanConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void booleanConvertAndCheck(final Object value,
                                            final Class<T> type,
                                            final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.booleans(),
            value,
            type,
            new FakeSpreadsheetConverterContext() {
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
                public <TT> Either<TT, String> convert(final Object value,
                                                       final Class<TT> target) {
                    return this.converter.convert(
                        value,
                        target,
                        this
                    );
                }

                private final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.text();
            },
            expected
        );
    }

    @Test
    public void testBooleanPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.booleans(),
            "ConverterCustomToString\n" +
                "  \"BOOLEAN\"\n" +
                "    ConverterCollection\n" +
                "      to Boolean (walkingkooka.spreadsheet.convert.SpreadsheetConverterToBoolean)\n" +
                "      Boolean to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterBooleanToText)\n"
        );
    }

    // color.............................................................................................................

    @Test
    public void testColorConvertToColor() {
        final Color rgb = RgbColor.BLACK;

        this.colorConvertAndCheck(
            rgb,
            rgb.toHsv()
        );
    }

    @Test
    public void testColorConvertColorToNumber() {
        final RgbColor color = Color.parseRgb("#123456");

        this.colorConvertAndCheck(
            color,
            color.value()
        );
    }

    @Test
    public void testColorConvertColorToString() {
        final RgbColor color = Color.parseRgb("#123456");

        this.colorConvertAndCheck(
            color,
            color.toString()
        );
    }

    @Test
    public void testColorConvertColorBlackToString() {
        final RgbColor color = Color.BLACK;

        this.colorConvertAndCheck(
            color,
            color.toString()
        );
    }

    @Test
    public void testColorConvertNumberToColor() {
        final RgbColor color = Color.parseRgb("#123456");

        this.colorConvertAndCheck(
            color.value(),
            color
        );
    }

    @Test
    public void testColorConvertStringToColor() {
        final String text = "#123";

        this.colorConvertAndCheck(
            text,
            Color.class,
            Color.parseRgb(text)
        );
    }

    @Test
    public void testColorConvertStringToColorProperties() {
        final String text = "hello.world=BLACK";

        this.colorConvertAndCheck(
            text,
            Properties.class,
            Properties.parse(text)
        );

        this.colorConvertAndCheck(
            text,
            ColorProperties.class,
            ColorProperties.parse(text)
        );
    }

    @Test
    public void testColorConvertStringToRgbColor() {
        final String text = "#123";

        this.colorConvertAndCheck(
            text,
            Color.parseRgb(text)
        );
    }

    private final static String NAMED_COLOR = "HelloColor";
    private final static Color COLOR10 = Color.parse("#101010");

    @Test
    public void testColorConvertSpreadsheetMetadataColorToString() {
        this.colorConvertAndCheck(
            "[" + NAMED_COLOR + "]",
            COLOR10
        );
    }

    private void colorConvertAndCheck(final Object value,
                                      final Object expected) {
        this.colorConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void colorConvertAndCheck(final Object value,
                                          final Class<T> type,
                                          final T expected) {
        final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.collection(
            Lists.of(
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text(),
                SpreadsheetConverters.properties(),
                SpreadsheetConverters.numberToNumber(),
                SpreadsheetConverters.color()
            )
        );

        this.convertAndCheck(
            converter,
            value,
            type,
            new FakeSpreadsheetConverterContext() {
                @Override
                public boolean canConvert(final Object value,
                                          final Class<?> type) {
                    return converter.canConvert(
                        value,
                        type,
                        this
                    );
                }

                @Override
                public <TT> Either<TT, String> convert(final Object value,
                                                       final Class<TT> target) {
                    return converter.convert(
                        value,
                        target,
                        this
                    );
                }

                @Override
                public Optional<SpreadsheetMetadata> spreadsheetMetadata() {
                    return Optional.of(
                        HasSpreadsheetMetadataTesting.SPREADSHEET_METADATA
                            .set(
                                SpreadsheetMetadataPropertyName.namedColor(
                                    Color.named(NAMED_COLOR)
                                ),
                                Color.indexed(10)
                            ).set(
                                SpreadsheetMetadataPropertyName.numberedColor(
                                    Color.indexed(10)
                                ),
                                COLOR10
                            )
                    );
                }

                @Override
                public Color parseColor(final String text) {
                    return SpreadsheetColorContexts.empty()
                        .parseColor(text);
                }
            },
            expected
        );
    }

    @Test
    public void testColorPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.color(),
            "ConverterCustomToString\n" +
                "  \"COLOR\"\n" +
                "    ConverterCollection\n" +
                "      to Color (walkingkooka.color.convert.ColorConverterToColor)\n" +
                "      TEXT to Color (walkingkooka.color.convert.ColorConverterTextToColor)\n" +
                "      Color to Number (walkingkooka.color.convert.ColorConverterColorToNumber)\n" +
                "      Number to Color (walkingkooka.color.convert.ColorConverterNumberToColor)\n" +
                "      to ColorProperties (walkingkooka.color.convert.ColorConverterToColorProperties)\n" +
                "      TEXT to SpreadsheetMetadata Color (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataColor)\n"
        );
    }

    // csv..............................................................................................................

    @Test
    public void testCsvConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.csv(),
            Color.BLACK.value(),
            Color.class,
            CSV_CONVERTER_CONTEXT
        );
    }

    final CsvStringList CSV_STRING_LIST = CsvStringList.parse("a,b,c");

    @Test
    public void testCsvConvertStringToCsv() {
        this.csvConvertAndCheck(
            CSV_STRING_LIST.text(),
            CSV_STRING_LIST
        );
    }

    @Test
    public void testCsvConvertCsvStringListToCsv() {
        this.csvConvertAndCheck(
            CSV_STRING_LIST.text(),
            CSV_STRING_LIST
        );
    }

    private void csvConvertAndCheck(final Object value,
                                    final CsvStringList expected) {
        this.convertAndCheck(
            SpreadsheetConverters.csv(),
            value,
            CsvStringList.class,
            CSV_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext CSV_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    @Test
    public void testCsvPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.csv(),
            "ConverterCustomToString\n" +
                "  \"CSV\"\n" +
                "    ConverterCollection\n" +
                "      to CsvStringList (walkingkooka.convert.ConverterToCsvStringList)\n" +
                "      TEXT to CsvStringList (walkingkooka.convert.ConverterTextToCollectionListCsvStringList)\n"
        );
    }

    // currency.........................................................................................................

    private final static CurrencyCode FROM_CURRENCY_CODE = CurrencyCode.parse("AUD");
    private final static CurrencyCode TO_CURRENCY_CODE = CurrencyCode.parse("NZD");

    @Test
    public void testCurrencyConvertCurrencyValueToExpressionNumber() {
        this.currencyConvertAndCheck(
            CurrencyValue.with(
                1.5,
                FROM_CURRENCY_CODE
            ),
            ExpressionNumber.class,
            EXPRESSION_NUMBER_KIND.create(
                1.5 * 2
            )
        );
    }

    @Test
    public void testCurrencyConvertSpreadsheetCellToCurrency() {
        this.currencyConvertAndCheck(
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setCurrency(OPTIONAL_CURRENCY),
            Currency.class,
            CURRENCY
        );
    }

    @Test
    public void testCurrencyConvertStringToCurrencyValue() {
        this.currencyConvertAndCheck(
            "12",
            CurrencyValue.class,
            CurrencyValue.with(
                EXPRESSION_NUMBER_KIND.create(12),
                TO_CURRENCY_CODE
            )
        );
    }

    private <T> void currencyConvertAndCheck(final Object value,
                                             final Class<T> type,
                                             final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.currency(),
            value,
            type,
            new FakeSpreadsheetConverterContext() {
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
                                                     final Class<T> type) {
                    return this.converter.convert(
                        value,
                        type,
                        this
                    );
                }

                private final Converter<SpreadsheetConverterContext> converter = Converters.collection(
                    Lists.of(
                        SpreadsheetConverters.objectToText(),
                        TreeConverters.numberToNumber(),
                        new SpreadsheetConverter() {

                            @Override
                            public boolean canConvert(final Object value,
                                                      final Class<?> type,
                                                      final SpreadsheetConverterContext context) {
                                return value instanceof CharSequence &&
                                    Number.class == type;
                            }

                            @Override
                            public <T> Either<T, String> doConvert(final Object value,
                                                                   final Class<T> type,
                                                                   final SpreadsheetConverterContext context) {
                                return this.successfulConversion(
                                    EXPRESSION_NUMBER_KIND.parse(
                                        context.convertOrFail(
                                            value,
                                            String.class
                                        )
                                    ),
                                    type
                                );
                            }

                            @Override
                            public String toString() {
                                return "String to Number";
                            }
                        }
                    )
                );

                @Override
                public CurrencyCode currencyCode() {
                    return DIFFERENT_CURRENCY_CODE;
                }

                @Override
                public Optional<Number> currencyExchangeRate(final CurrencyExchange currencyExchange,
                                                             final Optional<LocalDateTime> dateTime) {
                    return CURRENCY_EXCHANGE_RATER.currencyExchangeRate(
                        currencyExchange,
                        dateTime,
                        CURRENCY_CONTEXT
                    );
                }

                @Override
                public ExpressionNumberKind expressionNumberKind() {
                    return EXPRESSION_NUMBER_KIND;
                }

                @Override
                public MathContext mathContext() {
                    return MATH_CONTEXT;
                }

                @Override
                public <N extends Number> N multiply(final Number left,
                                                     final Number right,
                                                     final Class<N> type) {
                    return ExpressionNumberBinaryNumberConverterFunctions.multiply()
                        .apply(
                            left,
                            right,
                            type,
                            this
                        );
                }
            },
            expected
        );
    }

    @Test
    public void testCurrencyPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.currency(),
            "ConverterCustomToString\n" +
                "  \"CURRENCY\"\n" +
                "    ConverterCollection\n" +
                "      to Currency (walkingkooka.convert.ConverterToCurrency)\n" +
                "      to CurrencyCode (walkingkooka.convert.ConverterToCurrencyCode)\n" +
                "      CurrencyCode to Currency (walkingkooka.convert.ConverterCurrencyCodeToCurrency)\n" +
                "      CurrencyValue to Number (walkingkooka.convert.ConverterCurrencyValueToNumber)\n" +
                "      CurrencyValue to (walkingkooka.convert.ConverterCurrencyValueTo)\n" +
                "      to CurrencyValue (walkingkooka.convert.ConverterToCurrencyValue)\n" +
                "      Number to CurrencyValue (walkingkooka.convert.ConverterNumberToCurrencyValue)\n" +
                "      TEXT to Currency (walkingkooka.convert.ConverterTextToCurrency)\n" +
                "      TEXT to CurrencyCode (walkingkooka.convert.ConverterTextToCurrencyCode)\n" +
                "      TEXT to CurrencyValue (walkingkooka.convert.ConverterTextToCurrencyValue)\n"
        );
    }

    // dateTimeSymbols..................................................................................................

    @Test
    public void testDateTimeSymbolsConvertSpreadsheetCellToDateTimeSymbols() {
        this.convertAndCheck(
            SpreadsheetConverters.dateTimeSymbols(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            ).setDateTimeSymbols(
                OPTIONAL_DATE_TIME_SYMBOLS
            ),
            DateTimeSymbols.class,
            DATE_TIME_SYMBOLS_CONTEXT,
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testDateTimeSymbolsConvertStringToDateTimeSymbols() {
        this.convertAndCheck(
            SpreadsheetConverters.dateTimeSymbols(),
            DATE_TIME_SYMBOLS_CONTEXT.locale()
                .toLanguageTag(),
            DateTimeSymbols.class,
            DATE_TIME_SYMBOLS_CONTEXT,
            DATE_TIME_SYMBOLS_CONTEXT.dateTimeSymbolsForLocale(DATE_TIME_SYMBOLS_CONTEXT.locale())
                .get()
        );
    }

    private final static SpreadsheetConverterContext DATE_TIME_SYMBOLS_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.text(),
                Converters.toLocale()
            )
        );

        @Override
        public Locale locale() {
            return LOCALE;
        }

        @Override
        public Optional<DateTimeSymbols> dateTimeSymbolsForLocale(final Locale locale) {
            return LocaleContexts.jre(locale)
                .dateTimeSymbolsForLocale(locale);
        }

        @Override
        public Optional<Locale> localeForLanguageTag(final LocaleLanguageTag languageTag) {
            return Optional.of(
                Locale.forLanguageTag(
                    languageTag.value()
                )
            );
        }
    };

    @Test
    public void testDateTimeSymbolsPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.dateTimeSymbols(),
            "ConverterCollection\n" +
                "  to DateTimeSymbols (walkingkooka.convert.ConverterToDateTimeSymbols)\n" +
                "  LocaleLike to DateTimeSymbols (walkingkooka.convert.ConverterLocaleToDateTimeSymbols)\n" +
                "  Properties to DateTimeSymbols (walkingkooka.convert.ConverterPropertiesToDateTimeSymbols)\n"
        );
    }

    // decimalNumberSymbols.............................................................................................

    @Test
    public void testDecimalNumberSymbolsConvertSpreadsheetCellToDecimalNumberSymbols() {
        this.convertAndCheck(
            SpreadsheetConverters.decimalNumberSymbols(),
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY
            ).setDecimalNumberSymbols(
                OPTIONAL_DECIMAL_NUMBER_SYMBOLS
            ),
            DecimalNumberSymbols.class,
            DECIMAL_NUMBER_SYMBOLS_CONTEXT,
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testDecimalNumberSymbolsConvertStringToDecimalNumberSymbols() {
        this.convertAndCheck(
            SpreadsheetConverters.decimalNumberSymbols(),
            DECIMAL_NUMBER_SYMBOLS_CONTEXT.locale()
                .toLanguageTag(),
            DecimalNumberSymbols.class,
            DECIMAL_NUMBER_SYMBOLS_CONTEXT,
            DECIMAL_NUMBER_SYMBOLS_CONTEXT.decimalNumberSymbolsForLocaleOrFail(
                DECIMAL_NUMBER_SYMBOLS_CONTEXT.locale()
            )
        );
    }

    private final static SpreadsheetConverterContext DECIMAL_NUMBER_SYMBOLS_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.text(),
                Converters.toLocale()
            )
        );

        @Override
        public Locale locale() {
            return LOCALE;
        }

        @Override
        public Optional<DecimalNumberSymbols> decimalNumberSymbolsForLocale(final Locale locale) {
            return LocaleContexts.jre(locale)
                .decimalNumberSymbolsForLocale(locale);
        }

        @Override
        public Optional<Locale> localeForLanguageTag(final LocaleLanguageTag languageTag) {
            return Optional.of(
                Locale.forLanguageTag(
                    languageTag.value()
                )
            );
        }
    };

    @Test
    public void testDecimalNumberSymbolsPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.decimalNumberSymbols(),
            "ConverterCollection\n" +
                "  to DecimalNumberSymbols (walkingkooka.convert.ConverterToDecimalNumberSymbols)\n" +
                "  LocaleLike to DecimalNumberSymbols (walkingkooka.convert.ConverterLocaleToDecimalNumberSymbols)\n" +
                "  Properties to DecimalNumberSymbols (walkingkooka.convert.ConverterPropertiesToDecimalNumberSymbols)\n"
        );
    }

    // environment......................................................................................................

    @Test
    public void testEnvironmentConvertEnvironmentToEnvironment() {
        final Environment environment = ENVIRONMENT_CONTEXT.environment();

        this.environmentConvertAndCheck(
            environment,
            Environment.class,
            environment
        );
    }

    @Test
    public void testEnvironmentConvertEnvironmentToString() {
        final Environment environment = Environment.empty();

        this.environmentConvertAndCheck(
            environment,
            String.class,
            ""
        );
    }

    @Test
    public void testEnvironmentConvertEnvironmentValueNameToEnvironmentValueName() {
        final EnvironmentValueName<?> name = EnvironmentValueName.with(
            "CurrentPath",
            String.class
        );

        this.environmentConvertAndCheck(
            name,
            EnvironmentValueName.class,
            name
        );
    }

    @Test
    public void testEnvironmentConvertStringToEnvironmentValueName() {
        final EnvironmentValueName<?> name = EnvironmentValueName.with(
            "CurrentPath",
            String.class
        );

        this.environmentConvertAndCheck(
            name.value(),
            EnvironmentValueName.class,
            name
        );
    }

    private <T> void environmentConvertAndCheck(final Object value,
                                                final Class<T> targetType,
                                                final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.environment(),
            value,
            targetType,
            ENVIRONMENT_SYMBOLS_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext ENVIRONMENT_SYMBOLS_CONTEXT = new FakeSpreadsheetConverterContext() {

        @Override
        public EnvironmentValueName<?> parseEnvironmentValueName(String name) {
            return SPREADSHEET_ENVIRONMENT_CONTEXT.parseEnvironmentValueName(name);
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
                SpreadsheetConverters.text()
            )
        );

        @Override
        public LineEnding lineEnding() {
            return LINE_ENDING;
        }
    };

    @Test
    public void testEnvironmentPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.environment(),
            "ConverterCustomToString\n" +
                "  \"ENVIRONMENT\"\n" +
                "    ConverterCollection\n" +
                "      to Environment (walkingkooka.environment.convert.EnvironmentConverterToEnvironment)\n" +
                "      Environment to Binary (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToBinary)\n" +
                "      Environment to TEXT (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToString)\n" +
                "      TEXT to Environment (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironment)\n" +
                "      TEXT to EnvironmentValueName (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironmentValueName)\n"
        );
    }

    // expression.......................................................................................................

    private final Expression EXPRESSION = Expression.add(
        Expression.value(
            EXPRESSION_NUMBER_KIND.one()
        ),
        Expression.value(
            EXPRESSION_NUMBER_KIND.create(2)
        )
    );

    @Test
    public void testExpressionConvertStringToTemplateValueNameFails() {
        this.convertFails(
            SpreadsheetConverters.expression(),
            "Template123",
            TemplateValueName.class,
            EXPRESSION_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testExpressionConvertStringToExpression() {
        this.expressionConvertAndCheck(
            "1+2",
            Expression.class,
            EXPRESSION
        );
    }

    @Test
    public void testExpressionConvertHasExpressionToExpression() {
        this.expressionConvertAndCheck(
            new HasExpression() {
                @Override
                public Optional<Expression> expression() {
                    return Optional.of(EXPRESSION);
                }
            },
            Expression.class,
            EXPRESSION
        );
    }

    private void expressionConvertAndCheck(final Object value,
                                           final Object expected) {
        this.expressionConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void expressionConvertAndCheck(final Object value,
                                               final Class<T> type,
                                               final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.expression(),
            value,
            type,
            EXPRESSION_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext EXPRESSION_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {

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
                SpreadsheetConverters.text()
            )
        );

        @Override
        public ExpressionNumberKind expressionNumberKind() {
            return EXPRESSION_NUMBER_KIND;
        }

        @Override
        public String currencySymbol() {
            return DECIMAL_NUMBER_CONTEXT.currencySymbol();
        }

        @Override
        public char decimalSeparator() {
            return DECIMAL_NUMBER_CONTEXT.decimalSeparator();
        }

        @Override
        public String exponentSymbol() {
            return DECIMAL_NUMBER_CONTEXT.exponentSymbol();
        }

        @Override
        public char groupSeparator() {
            return DECIMAL_NUMBER_CONTEXT.groupSeparator();
        }

        @Override
        public String infinitySymbol() {
            return DECIMAL_NUMBER_CONTEXT.infinitySymbol();
        }

        @Override
        public char monetaryDecimalSeparator() {
            return DECIMAL_NUMBER_CONTEXT.monetaryDecimalSeparator();
        }

        @Override
        public String nanSymbol() {
            return DECIMAL_NUMBER_CONTEXT.nanSymbol();
        }

        @Override
        public char negativeSign() {
            return DECIMAL_NUMBER_CONTEXT.negativeSign();
        }

        @Override
        public char percentSymbol() {
            return DECIMAL_NUMBER_CONTEXT.percentSymbol();
        }

        @Override
        public char permillSymbol() {
            return DECIMAL_NUMBER_CONTEXT.permillSymbol();
        }

        @Override
        public char positiveSign() {
            return DECIMAL_NUMBER_CONTEXT.positiveSign();
        }

        @Override
        public char zeroDigit() {
            return DECIMAL_NUMBER_CONTEXT.zeroDigit();
        }

        @Override
        public DecimalNumberSymbols decimalNumberSymbols() {
            return DECIMAL_NUMBER_CONTEXT.decimalNumberSymbols();
        }

        @Override
        public Locale locale() {
            return DECIMAL_NUMBER_CONTEXT.locale();
        }

        @Override
        public MathContext mathContext() {
            return DECIMAL_NUMBER_CONTEXT.mathContext();
        }

        @Override
        public char valueSeparator() {
            return ',';
        }
    };

    @Test
    public void testExpressionPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.expression(),
            "ConverterCustomToString\n" +
                "  \"EXPRESSION\"\n" +
                "    ConverterCollection\n" +
                "      TEXT to Expression (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpression)\n" +
                "      to Expression (walkingkooka.tree.expression.convert.TreeConverterToExpression)\n"
        );
    }

    // formAndValidation................................................................................................

    @Test
    public void testFormAndValidationConvertStringToSpreadsheetErrorFails() {
        this.convertFails(
            SpreadsheetConverters.formAndValidation(),
            SpreadsheetErrorKind.DIV0.setMessage("Divide by zero 123")
                .toString(),
            SpreadsheetError.class,
            FORM_AND_VALIDATION_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testFormAndValidationConvertStringToValidatorSelectorFails() {
        final ValidatorSelector selector = ValidatorSelector.parse("validator-selector-123");

        this.convertFails(
            SpreadsheetConverters.formAndValidation(),
            selector.toString(),
            ValidatorSelector.class,
            FORM_AND_VALIDATION_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testFormAndValidationConvertStringToFormName() {
        final String formName = "FormName123";

        this.formAndValidationConvertAndCheck(
            formName,
            FormName.with(formName)
        );
    }

    @Test
    public void testFormAndValidationConvertEmptyStringToValidationCheckbox() {
        this.formAndValidationConvertAndCheck(
            "",
            ValidationCheckbox.TRUE_FALSE
        );
    }

    @Test
    public void testFormAndValidationConvertStringToValidationCheckbox() {
        this.formAndValidationConvertAndCheck(
            "111,222",
            ValidationCheckbox.with(
                Optional.of("111"),
                Optional.of("222")
            )
        );
    }


    @Test
    public void testFormAndValidationConvertListToValidationCheckbox() {
        this.formAndValidationConvertAndCheck(
            Lists.of(
                333,
                444
            ),
            ValidationCheckbox.with(
                Optional.of(333),
                Optional.of(444)
            )
        );
    }

    @Test
    public void testFormAndValidationConvertNumberToValidationChoice() {
        final ExpressionNumber value = EXPRESSION_NUMBER_KIND.create(123);

        this.formAndValidationConvertAndCheck(
            value,
            ValidationChoice.with(
                "123",
                Optional.ofNullable(value)
            )
        );
    }

    @Test
    public void testFormAndValidationConvertStringToValidationChoice() {
        final String value = "Value1";

        this.formAndValidationConvertAndCheck(
            value,
            ValidationChoice.with(
                value,
                Optional.ofNullable(value)
            )
        );
    }

    @Test
    public void testFormAndValidationConvertListOfStringToValidationChoiceList() {
        final String value = "Value1";

        this.formAndValidationConvertAndCheck(
            Lists.of(value),
            ValidationChoiceList.EMPTY.concat(
                ValidationChoice.with(
                    value,
                    Optional.ofNullable(value)
                )
            )
        );
    }

    @Test
    public void testFormAndValidationConvertStringToValidationError() {
        final ValidationError<SpreadsheetValidationReference> error = SpreadsheetErrorKind.DIV0.setMessage("Divide by zero 123")
            .toValidationError(SpreadsheetSelection.A1);

        this.formAndValidationConvertAndCheck(
            error.text(),
            error
        );
    }

    @Test
    public void testFormAndValidationConvertStringToTextFormAndValidationPropertyName() {
        final ValidationError<SpreadsheetValidationReference> error = SpreadsheetErrorKind.DIV0.setMessage("Divide by zero 123")
            .toValidationError(SpreadsheetSelection.A1);

        this.formAndValidationConvertAndCheck(
            error,
            ValidationErrorList.<SpreadsheetValidationReference>empty()
                .concat(error)
        );
    }

    private void formAndValidationConvertAndCheck(final Object value,
                                                  final Object expected) {
        this.formAndValidationConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void formAndValidationConvertAndCheck(final Object value,
                                                      final Class<T> type,
                                                      final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.formAndValidation(),
            value,
            type,
            FORM_AND_VALIDATION_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext FORM_AND_VALIDATION_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text(),
                Converters.objectToString(),
                SpreadsheetConverters.textToCsvStringList(),
                SpreadsheetConverters.toValidationChoice()
            )
        );

        @Override
        public SpreadsheetValidationReference validationReference() {
            return SpreadsheetSelection.A1;
        }

        @Override
        public char valueSeparator() {
            return ',';
        }
    };

    @Test
    public void testFormAndValidationPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.formAndValidation(),
            "ConverterCustomToString\n" +
                "  \"FORM-AND-VALIDATION\"\n" +
                "    ConverterCollection\n" +
                "      to ValidationCheckbox (walkingkooka.validation.convert.ValidationConverterValidationCheckbox)\n" +
                "      to ValidationChoice (walkingkooka.validation.convert.ValidationConverterToValidationChoice)\n" +
                "      to ValidationChoiceList (walkingkooka.validation.convert.ValidationConverterValidationChoiceList)\n" +
                "      to ValidationErrorList (walkingkooka.validation.convert.ValidationConverterValidationErrorList)\n" +
                "      TEXT to FormName (walkingkooka.validation.convert.ValidationConverterTextToFormName)\n" +
                "      TEXT to ValidationError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToValidationError)\n"
        );
    }

    // json.............................................................................................................

    @Test
    public void testJsonConvertJsonToString() {
        final JsonNode json = JsonNode.object()
            .set(
                JsonPropertyName.with("message"),
                JsonNode.string("Hello World 123")
            );

        this.convertFails(
            SpreadsheetConverters.json(),
            json,
            String.class,
            JSON_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testJsonConvertExpressionNumberToJsonNode() {
        final double value = 123.5;

        this.jsonConvertAndCheck(
            EXPRESSION_NUMBER_KIND.create(123.5),
            JsonNode.class,
            JsonNode.number(value)
        );
    }

    @Test
    public void testJsonConvertJsonToExpressionNumber() {
        final ExpressionNumber number = EXPRESSION_NUMBER_KIND.create(123.5);
        final JsonNode json = JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.marshall(number);

        this.jsonConvertAndCheck(
            json,
            number
        );
    }

    @Test
    public void testJsonConvertStringWithJsonToSpreadsheetCell() {
        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1+2")
        ).setStyle(
            TextStyle.EMPTY.set(
                TextStylePropertyName.COLOR,
                Color.BLACK
            )
        );

        this.jsonConvertAndCheck(
            JsonNodeMarshallContexts.basic()
                .marshall(cell)
                .toString(),
            cell
        );
    }

    private void jsonConvertAndCheck(final Object value,
                                     final Object expected) {
        this.jsonConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void jsonConvertAndCheck(final Object value,
                                         final Class<T> type,
                                         final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.json(),
            value,
            type,
            JSON_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext JSON_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );

        @Override
        public Optional<JsonString> typeName(final Class<?> type) {
            return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.typeName(type);
        }

        @Override
        public JsonNode marshall(final Object object) {
            return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.marshall(object);
        }

        @Override
        public <T> T unmarshall(final JsonNode json,
                                final Class<T> type) {
            return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshall(
                json,
                type
            );
        }
    };

    @Test
    public void testJsonPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.json(),
            "ConverterCustomToString\n" +
                "  \"JSON\"\n" +
                "    ConverterCollection\n" +
                "      JsonNode to type (walkingkooka.tree.json.convert.JsonNodeConverterJsonNodeTo)\n" +
                "      Json TEXT to Object (walkingkooka.tree.json.convert.JsonNodeConverterTextToObject)\n" +
                "      * to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterToJsonNode)\n" +
                "      TEXT to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonNode)\n" +
                "      TEXT to JsonPointer (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonPointer)\n" +
                "      TEXT to JsonSelector (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonSelector)\n"
        );
    }

    // locale...........................................................................................................

    @Test
    public void testLocaleConvertLocaleToDateTimeSymbols() {
        this.localeConvertAndCheck(
            LOCALE,
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasDateTimeSymbolsToDateTimeSymbols() {
        this.localeConvertAndCheck(
            new HasDateTimeSymbols() {
                @Override
                public DateTimeSymbols dateTimeSymbols() {
                    return DATE_TIME_SYMBOLS;
                }
            },
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasOptionalDateTimeSymbolsToDateTimeSymbols() {
        this.localeConvertAndCheck(
            new HasOptionalDateTimeSymbols() {
                @Override
                public Optional<DateTimeSymbols> dateTimeSymbols() {
                    return Optional.of(DATE_TIME_SYMBOLS);
                }
            },
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasLocaleToDateTimeSymbols() {
        this.localeConvertAndCheck(
            new HasLocale() {
                @Override
                public Locale locale() {
                    return LOCALE;
                }
            },
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasOptionalLocaleToDateTimeSymbols() {
        this.localeConvertAndCheck(
            new HasOptionalLocale() {
                @Override
                public Optional<Locale> locale() {
                    return Optional.of(LOCALE);
                }
            },
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertStringToDateTimeSymbols() {
        this.localeConvertAndCheck(
            LOCALE.toLanguageTag(),
            DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertLocaleToDecimalNumberSymbols() {
        this.localeConvertAndCheck(
            LOCALE,
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasDecimalNumberSymbolsToDecimalNumberSymbols() {
        this.localeConvertAndCheck(
            new HasDecimalNumberSymbols() {
                @Override
                public DecimalNumberSymbols decimalNumberSymbols() {
                    return DECIMAL_NUMBER_SYMBOLS;
                }
            },
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasOptionalDecimalNumberSymbolsToDecimalNumberSymbols() {
        this.localeConvertAndCheck(
            new HasOptionalDecimalNumberSymbols() {
                @Override
                public Optional<DecimalNumberSymbols> decimalNumberSymbols() {
                    return Optional.of(DECIMAL_NUMBER_SYMBOLS);
                }
            },
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasLocaleToDecimalNumberSymbols() {
        this.localeConvertAndCheck(
            new HasLocale() {
                @Override
                public Locale locale() {
                    return LOCALE;
                }
            },
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertHasOptionalLocaleToDecimalNumberSymbols() {
        this.localeConvertAndCheck(
            new HasOptionalLocale() {
                @Override
                public Optional<Locale> locale() {
                    return Optional.of(LOCALE);
                }
            },
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertStringToDecimalNumberSymbols() {
        this.localeConvertAndCheck(
            LOCALE.toLanguageTag(),
            DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testLocaleConvertLocaleToLocale() {
        this.localeConvertAndCheck(
            LOCALE,
            LOCALE
        );
    }

    @Test
    public void testLocaleConvertHasLocaleToLocale() {
        this.localeConvertAndCheck(
            new HasLocale() {
                @Override
                public Locale locale() {
                    return LOCALE;
                }
            },
            LOCALE
        );
    }

    @Test
    public void testLocaleConvertHasOptionalLocaleToLocale() {
        this.localeConvertAndCheck(
            new HasOptionalLocale() {
                @Override
                public Optional<Locale> locale() {
                    return OPTIONAL_LOCALE;
                }
            },
            LOCALE
        );
    }

    @Test
    public void testLocaleConvertLocaleToString() {
        this.localeConvertAndCheck(
            LOCALE,
            LOCALE.toLanguageTag()
        );
    }

    @Test
    public void testLocaleConvertStringToLocale() {
        this.localeConvertAndCheck(
            LOCALE.toLanguageTag(),
            LOCALE
        );
    }

    @Test
    public void testLocaleConvertStringToLocaleLanguageTag() {
        this.localeConvertAndCheck(
            LOCALE.toLanguageTag(),
            LocaleLanguageTag.fromLocale(LOCALE)
        );
    }

    private void localeConvertAndCheck(final Object value,
                                       final Object expected) {
        this.localeConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void localeConvertAndCheck(final Object value,
                                           final Class<T> type,
                                           final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.locale(),
            value,
            type,
            LOCALE_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext LOCALE_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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

        private final Converter<SpreadsheetConverterContext> converter = Converters.collection(
            Lists.of(
                SpreadsheetConverters.text(),
                SpreadsheetConverters.locale()
            )
        );

        @Override
        public Optional<DateTimeSymbols> dateTimeSymbolsForLocale(final Locale locale) {
            return LOCALE_CONTEXT.dateTimeSymbolsForLocale(locale);
        }

        @Override
        public Optional<DecimalNumberSymbols> decimalNumberSymbolsForLocale(final Locale locale) {
            return LOCALE_CONTEXT.decimalNumberSymbolsForLocale(locale);
        }

        @Override
        public Optional<Locale> localeForLanguageTag(final LocaleLanguageTag languageTag) {
            return Optional.of(
                Locale.forLanguageTag(
                    languageTag.value()
                )
            );
        }
    };

    @Test
    public void testLocalePrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.locale(),
            "ConverterCustomToString\n" +
                "  \"LOCALE\"\n" +
                "    ConverterCollection\n" +
                "      Locale to String (walkingkooka.convert.ConverterLocaleToString)\n" +
                "      LocaleLike to Locale (walkingkooka.convert.ConverterLocaleToLocale)\n" +
                "      LocaleLike to LocaleLanguageTag (walkingkooka.convert.ConverterLocaleToLocaleLanguageTag)\n" +
                "      ConverterCollection\n" +
                "        to DateTimeSymbols (walkingkooka.convert.ConverterToDateTimeSymbols)\n" +
                "        LocaleLike to DateTimeSymbols (walkingkooka.convert.ConverterLocaleToDateTimeSymbols)\n" +
                "        Properties to DateTimeSymbols (walkingkooka.convert.ConverterPropertiesToDateTimeSymbols)\n" +
                "      ConverterCollection\n" +
                "        to DecimalNumberSymbols (walkingkooka.convert.ConverterToDecimalNumberSymbols)\n" +
                "        LocaleLike to DecimalNumberSymbols (walkingkooka.convert.ConverterLocaleToDecimalNumberSymbols)\n" +
                "        Properties to DecimalNumberSymbols (walkingkooka.convert.ConverterPropertiesToDecimalNumberSymbols)\n" +
                "      TEXT to LocaleLanguageTag (walkingkooka.convert.ConverterTextToLocaleLanguageTag)\n"
        );
    }

    // number...........................................................................................................

    @Test
    public void testNumberConvertNullToNumber() {
        this.numberConvertAndCheck(
            null,
            ExpressionNumber.class,
            null // convert null-to-number not included in number
        );
    }

    @Test
    public void testNumberConvertBooleanTrueToInteger() {
        this.numberConvertAndCheck(
            true,
            1
        );
    }

    @Test
    public void testNumberConvertBooleanTrueToNumber() {
        this.numberConvertAndCheck(
            true,
            EXPRESSION_NUMBER_KIND.one()
        );
    }

    @Test
    public void testNumberConvertBooleanFalseToNumber() {
        this.numberConvertAndCheck(
            false,
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testNumberConvertNumberToStringWithInteger() {
        this.numberConvertAndCheck(
            123,
            "123"
        );
    }

    @Test
    public void testNumberConvertNumberToStringWithExpressionNumber() {
        this.numberConvertAndCheck(
            EXPRESSION_NUMBER_KIND.create(123),
            "123"
        );
    }

    @Test
    public void testNumberConvertStringTrueToBoolean() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            Boolean.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToByte() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            Byte.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToShort() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            Short.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToInteger() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            Integer.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToLong() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            Long.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToFloat() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            Float.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToDouble() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            Double.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToBigInteger() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            BigInteger.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToBigDecimal() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            BigDecimal.class
        );
    }

    @Test
    public void testNumberConvertStringTrueToExpressionNumber() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_TRUE,
            ExpressionNumber.class
        );
    }

    @Test
    public void testNumberConvertStringFalseToBoolean() {
        this.numberConvertAndCheckFails(
            SpreadsheetStrings.BOOLEAN_FALSE,
            Boolean.class
        );
    }

    @Test
    public void testNumberConvertStringToByte() {
        this.numberConvertAndCheck(
            "123",
            (byte) 123
        );
    }

    @Test
    public void testNumberConvertStringToShort() {
        this.numberConvertAndCheck(
            "123",
            (short) 123
        );
    }

    @Test
    public void testNumberConvertStringToInteger() {
        this.numberConvertAndCheck(
            "123",
            123
        );
    }

    @Test
    public void testNumberConvertStringToLong() {
        this.numberConvertAndCheck(
            "123",
            123L
        );
    }

    @Test
    public void testNumberConvertStringToFloat() {
        this.numberConvertAndCheck(
            "123.5",
            123.5f
        );
    }

    @Test
    public void testNumberConvertStringToDouble() {
        this.numberConvertAndCheck(
            "123.5",
            123.5
        );
    }

    @Test
    public void testNumberConvertStringToBigInteger() {
        this.numberConvertAndCheck(
            "123",
            BigInteger.valueOf(123)
        );
    }

    @Test
    public void testNumberConvertStringToBigDecimal() {
        this.numberConvertAndCheck(
            "123.5",
            BigDecimal.valueOf(123.5)
        );
    }

    @Test
    public void testNumberConvertStringToExpressionNumberWithWholeNumber() {
        this.numberConvertAndCheck(
            "123",
            ExpressionNumber.class,
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testNumberConvertStringToExpressionNumberWithDecimalPoints() {
        this.numberConvertAndCheck(
            "456.75",
            ExpressionNumber.class,
            EXPRESSION_NUMBER_KIND.create(456.75)
        );
    }

    @Test
    public void testNumberConvertStringToNumber() {
        this.numberConvertAndCheck(
            "123.5",
            Number.class,
            EXPRESSION_NUMBER_KIND.create(123.5)
        );
    }

    private void numberConvertAndCheckFails(final Object value,
                                            final Class<?> type) {
        this.convertFails(
            SpreadsheetConverters.number(),
            value,
            type,
            NUMBER_CONVERTER_CONTEXT
        );
    }


    private void numberConvertAndCheck(final Object value,
                                       final Object expected) {
        this.numberConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void numberConvertAndCheck(final Object value,
                                           final Class<T> type,
                                           final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.number(),
            value,
            type,
            NUMBER_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext NUMBER_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {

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
                SpreadsheetConverters.text(),
                SpreadsheetConverters.numberToNumber()
            )
        );

        @Override
        public ExpressionNumberKind expressionNumberKind() {
            return EXPRESSION_NUMBER_KIND;
        }

        @Override
        public boolean canNumbersHaveGroupSeparator() {
            return false;
        }

        @Override
        public char valueSeparator() {
            return ',';
        }

        @Override
        public String currencySymbol() {
            return DECIMAL_NUMBER_CONTEXT.currencySymbol();
        }

        @Override
        public char decimalSeparator() {
            return DECIMAL_NUMBER_CONTEXT.decimalSeparator();
        }

        @Override
        public String exponentSymbol() {
            return DECIMAL_NUMBER_CONTEXT.exponentSymbol();
        }

        @Override
        public char groupSeparator() {
            return DECIMAL_NUMBER_CONTEXT.groupSeparator();
        }

        @Override
        public String infinitySymbol() {
            return DECIMAL_NUMBER_CONTEXT.infinitySymbol();
        }

        @Override
        public char monetaryDecimalSeparator() {
            return DECIMAL_NUMBER_CONTEXT.monetaryDecimalSeparator();
        }

        @Override
        public String nanSymbol() {
            return DECIMAL_NUMBER_CONTEXT.nanSymbol();
        }

        @Override
        public char negativeSign() {
            return DECIMAL_NUMBER_CONTEXT.negativeSign();
        }

        @Override
        public char percentSymbol() {
            return DECIMAL_NUMBER_CONTEXT.percentSymbol();
        }

        @Override
        public char permillSymbol() {
            return DECIMAL_NUMBER_CONTEXT.permillSymbol();
        }

        @Override
        public char positiveSign() {
            return DECIMAL_NUMBER_CONTEXT.positiveSign();
        }

        @Override
        public char zeroDigit() {
            return DECIMAL_NUMBER_CONTEXT.zeroDigit();
        }

        @Override
        public DecimalNumberSymbols decimalNumberSymbols() {
            return DECIMAL_NUMBER_CONTEXT.decimalNumberSymbols();
        }

        @Override
        public Locale locale() {
            return DECIMAL_NUMBER_CONTEXT.locale();
        }

        @Override
        public int decimalNumberDigitCount() {
            return DECIMAL_NUMBER_CONTEXT.decimalNumberDigitCount();
        }

        @Override
        public MathContext mathContext() {
            return DECIMAL_NUMBER_CONTEXT.mathContext();
        }

        @Override
        public Optional<SpreadsheetMetadata> spreadsheetMetadata() {
            return Optional.of(
                SpreadsheetMetadata.EMPTY.set(
                    SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_DIGIT_COUNT,
                    DecimalNumberContext.DEFAULT_NUMBER_DIGIT_COUNT
                )
            );
        }
    };

    @Test
    public void testNumberPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.number(),
            "ConverterCustomToString\n" +
                "  \"NUMBER\"\n" +
                "    ConverterCollection\n" +
                "      Number to Number (walkingkooka.tree.expression.convert.TreeConverterNumberToNumber)\n" +
                "      to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterToNumber)\n" +
                "      Number to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterNumberToText)\n"
        );
    }

    // plugins..........................................................................................................

    @Test
    public void testPluginConvertStringToComparatorSelector() {
        final String selector = "hello-comparator";

        this.pluginConvertAndCheck(
            selector,
            SpreadsheetComparatorSelector.parse(selector)
        );
    }

    @Test
    public void testPluginConvertStringToConverterSelector() {
        final String selector = "hello-converter";

        this.pluginConvertAndCheck(
            selector,
            ConverterSelector.parse(selector)
        );
    }

    @Test
    public void testPluginConvertStringToSpreadsheetExporterSelectorFails() {
        final String selector = "hello-exporter";

        this.pluginConvertFails(
            selector,
            SpreadsheetExporterSelector.class
        );
    }

    @Test
    public void testPluginConvertSpreadsheetCellToSpreadsheetFormatterSelector() {
        final SpreadsheetFormatterSelector formatter = SpreadsheetFormatterSelector.parse("hello-formatter");

        this.pluginConvertAndCheck(
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setFormatter(
                    Optional.of(formatter)
                ),
            formatter
        );
    }

    @Test
    public void testPluginConvertStringToSpreadsheetImporterSelectorFails() {
        final String selector = "hello-importer";

        this.pluginConvertFails(
            selector,
            SpreadsheetImporterSelector.class
        );
    }

    @Test
    public void testPluginConvertSpreadsheetCellToSpreadsheetParserSelector() {
        final SpreadsheetParserSelector parser = SpreadsheetParserSelector.parse("hello-parser");

        this.pluginConvertAndCheck(
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setParser(
                    Optional.of(parser)
                ),
            parser
        );
    }

    @Test
    public void testPluginConvertSpreadsheetCellToValidatorSelector() {
        final ValidatorSelector validator = ValidatorSelector.parse("hello-validator");

        this.pluginConvertAndCheck(
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setValidator(
                    Optional.of(validator)
                ),
            validator
        );
    }

    private void pluginConvertFails(final Object value,
                                    final Class<?> type) {
        this.convertFails(
            SpreadsheetConverters.plugins(),
            value,
            type,
            PLUGIN_CONVERTER_CONTEXT
        );
    }


    private void pluginConvertAndCheck(final Object value,
                                       final Object expected) {
        this.pluginConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void pluginConvertAndCheck(final Object value,
                                           final Class<T> type,
                                           final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.plugins(),
            value,
            type,
            PLUGIN_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext PLUGIN_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    @Test
    public void testPluginsPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.plugins(),
            "ConverterCustomToString\n" +
                "  \"PLUGINS\"\n" +
                "    ConverterCollection\n" +
                "      to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetFormatterSelector)\n" +
                "      to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetParserSelector)\n" +
                "      to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterToValidatorSelector)\n" +
                "      TEXT to ConverterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToConverterSelector)\n" +
                "      TEXT to CurrencyExchangeRaterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToCurrencyExchangeRaterSelector)\n" +
                "      TEXT to ExpressionFunctionSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpressionFunctionSelector)\n" +
                "      TEXT to SpreadsheetComparatorSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetComparatorSelector)\n" +
                "      TEXT to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetFormatterSelector)\n" +
                "      TEXT to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetParserSelector)\n" +
                "      TEXT to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterTextToValidatorSelector)\n"
        );
    }

    // pipeStringList...................................................................................................

    @Test
    public void testPipeStringListConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.pipeStringList(),
            Color.BLACK.value(),
            Color.class,
            PIPE_STRING_LIST_CONVERTER_CONTEXT
        );
    }

    final PipeStringList PIPE_STRING_LIST = PipeStringList.parse("a|b|c");

    @Test
    public void testPipeStringListConvertStringToPipeStringList() {
        this.pipeStringListConvertAndCheck(
            PIPE_STRING_LIST.text(),
            PIPE_STRING_LIST
        );
    }

    @Test
    public void testPipeStringListConvertPipeStringListToPipeStringList() {
        this.pipeStringListConvertAndCheck(
            PIPE_STRING_LIST.text(),
            PIPE_STRING_LIST
        );
    }

    private void pipeStringListConvertAndCheck(final Object value,
                                               final PipeStringList expected) {
        this.convertAndCheck(
            SpreadsheetConverters.pipeStringList(),
            value,
            PipeStringList.class,
            PIPE_STRING_LIST_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext PIPE_STRING_LIST_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    @Test
    public void testPipeStringListStringListPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.pipeStringList(),
            "ConverterCustomToString\n" +
                "  \"PIPE STRING LIST\"\n" +
                "    ConverterCollection\n" +
                "      to PipeStringList (walkingkooka.convert.ConverterToPipeStringList)\n" +
                "      TEXT to PipeStringList (walkingkooka.convert.ConverterTextToCollectionListPipeStringList)\n"
        );
    }

    // semiColonStringList..............................................................................................

    @Test
    public void testSemiColonStringListConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.semiColonStringList(),
            Color.BLACK.value(),
            Color.class,
            SEMI_COLON_STRING_LIST_CONVERTER_CONTEXT
        );
    }

    final SemiColonStringList SEMICOLON_STRING_LIST = SemiColonStringList.parse("a;b;c");

    @Test
    public void testSemiColonStringListConvertStringToSemiColonStringList() {
        this.semiColonStringListConvertAndCheck(
            SEMICOLON_STRING_LIST.text(),
            SEMICOLON_STRING_LIST
        );
    }

    @Test
    public void testSemiColonStringListConvertSemiColonStringListToSemiColonStringList() {
        this.semiColonStringListConvertAndCheck(
            SEMICOLON_STRING_LIST.text(),
            SEMICOLON_STRING_LIST
        );
    }

    private void semiColonStringListConvertAndCheck(final Object value,
                                                    final SemiColonStringList expected) {
        this.convertAndCheck(
            SpreadsheetConverters.semiColonStringList(),
            value,
            SemiColonStringList.class,
            SEMI_COLON_STRING_LIST_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext SEMI_COLON_STRING_LIST_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    @Test
    public void testSemiColonStringListStringListPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.semiColonStringList(),
            "ConverterCustomToString\n" +
                "  \"SEMI-COLON STRING LIST\"\n" +
                "    ConverterCollection\n" +
                "      to SemiColonStringList (walkingkooka.convert.ConverterToSemiColonStringList)\n" +
                "      TEXT to SemiColonStringList (walkingkooka.convert.ConverterTextToCollectionListSemiColonStringList)\n"
        );
    }

    // spreadsheetMetadata..............................................................................................

    @Test
    public void testSpreadsheetMetadataConvertStringToSpreadsheetCellReferenceFails() {
        this.convertFails(
            SpreadsheetConverters.spreadsheetMetadata(),
            SpreadsheetSelection.A1.text(),
            SpreadsheetCellReference.class,
            createSpreadsheetMetadataConverterContext(LINE_ENDING)
        );
    }

    private final static SpreadsheetMetadata SPREADSHEET_METADATA = SpreadsheetMetadata.EMPTY.set(
        SpreadsheetMetadataPropertyName.SPREADSHEET_ID,
        SpreadsheetId.with(1)
    );

    @Test
    public void testSpreadsheetMetadataConvertSpreadsheetMetadataToString() {
        this.spreadsheetMetadataConvertAndCheck(
            SPREADSHEET_METADATA,
            String.class,
            LINE_ENDING,
            "{\n" +
                "  \"spreadsheetId\": \"1\"\n" +
                "}"
        );
    }

    @Test
    public void testSpreadsheetMetadataConvertStringToSpreadsheetId() {
        final SpreadsheetId id = SpreadsheetId.with(12345);

        this.spreadsheetMetadataConvertAndCheck(
            id.toString(),
            id
        );
    }

    @Test
    public void testSpreadsheetMetadataConvertStringWithSpreadsheetMetadataToSpreadsheetMetadata() {
        this.spreadsheetMetadataConvertAndCheck(
            JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.marshall(SPREADSHEET_METADATA)
                .toString(),
            SPREADSHEET_METADATA
        );
    }

    @Test
    public void testSpreadsheetMetadataConvertStringToSpreadsheetMetadataPropertyName() {
        final SpreadsheetMetadataPropertyName<?> name = SpreadsheetMetadataPropertyName.SPREADSHEET_ID;

        this.spreadsheetMetadataConvertAndCheck(
            name.toString(),
            name
        );
    }

    @Test
    public void testSpreadsheetMetadataConvertStringToSpreadsheetName() {
        final SpreadsheetName name = SpreadsheetName.with("SpreadsheetName222");

        this.spreadsheetMetadataConvertAndCheck(
            name.toString(),
            name
        );
    }

    @Test
    public void testSpreadsheetMetadataConvertStringWithSpreadsheetIdToSpreadsheetMetadata() {
        this.spreadsheetMetadataConvertAndCheck(
            SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID)
                .toString(),
            SPREADSHEET_METADATA
        );
    }

    @Test
    public void testSpreadsheetMetadataConvertSpreadsheetIdToSpreadsheetMetadata() {
        this.spreadsheetMetadataConvertAndCheck(
            SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID),
            SPREADSHEET_METADATA
        );
    }

    @Test
    public void testSpreadsheetMetadataConvertSpreadsheetMetadataToSpreadsheetId() {
        this.spreadsheetMetadataConvertAndCheck(
            SPREADSHEET_METADATA,
            SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID)
        );
    }

    private void spreadsheetMetadataConvertAndCheck(final Object value,
                                                    final Object expected) {
        this.spreadsheetMetadataConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void spreadsheetMetadataConvertAndCheck(final Object value,
                                                        final Class<T> type,
                                                        final T expected) {
        this.spreadsheetMetadataConvertAndCheck(
            value,
            type,
            LINE_ENDING,
            expected
        );
    }

    private <T> void spreadsheetMetadataConvertAndCheck(final Object value,
                                                        final Class<T> type,
                                                        final LineEnding lineEnding,
                                                        final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.spreadsheetMetadata(),
            value,
            type,
            createSpreadsheetMetadataConverterContext(lineEnding),
            expected
        );
    }

    private static SpreadsheetConverterContext createSpreadsheetMetadataConverterContext(final LineEnding lineEnding) {
        return new FakeSpreadsheetConverterContext() {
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
                    SpreadsheetConverters.simple(),
                    SpreadsheetConverters.text(),
                    SpreadsheetConverters.json(),
                    SpreadsheetConverters.textToSpreadsheetId(),
                    SpreadsheetConverters.toMultiLineText()
                )
            );

            @Override
            public Optional<JsonString> typeName(final Class<?> type) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.typeName(type);
            }

            @Override
            public JsonNode marshall(final Object object) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.marshall(object);
            }

            @Override
            public <T> T unmarshall(final JsonNode json,
                                    final Class<T> type) {
                return JSON_NODE_MARSHALL_UNMARSHALL_CONTEXT.unmarshall(
                    json,
                    type
                );
            }

            @Override
            public Optional<SpreadsheetMetadata> loadMetadata(final SpreadsheetId id) {
                return Optional.ofNullable(
                    SPREADSHEET_METADATA.getOrFail(SpreadsheetMetadataPropertyName.SPREADSHEET_ID)
                        .equals(id) ?
                        SPREADSHEET_METADATA :
                        null
                );
            }

            @Override
            public Indentation indentation() {
                return INDENTATION;
            }

            @Override
            public LineEnding lineEnding() {
                return lineEnding;
            }
        };
    }

    @Test
    public void testSpreadsheetMetadataPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.spreadsheetMetadata(),
            "ConverterCustomToString\n" +
                "  \"SPREADSHEET METADATA\"\n" +
                "    ConverterCollection\n" +
                "      HasSpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetId)\n" +
                "      Properties to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterPropertiesToSpreadsheetMetadata)\n" +
                "      TEXT to SpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetId)\n" +
                "      SpreadsheetId to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetIdToSpreadsheetMetadata)\n" +
                "      SpreadsheetMetadata to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetMetadataToText)\n" +
                "      TEXT to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadata)\n" +
                "      TEXT to SpreadsheetMetadataPropertyName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataPropertyName)\n" +
                "      TEXT to SpreadsheetName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetName)\n"
        );
    }

    // storage..........................................................................................................

    @Test
    public void testStorageConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.storage(),
            Color.BLACK.value(),
            Color.class,
            STORAGE_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testStorageConvertStringToPath() {
        final Path path = Path.of("/path1/storage2");

        this.storageConvertAndCheck(
            path.toString(),
            Path.class,
            path
        );
    }

    @Test
    public void testStorageConvertStringToStoragePath() {
        final StoragePath storagePath = StoragePath.parse("/path1/storage2");

        this.storageConvertAndCheck(
            storagePath.text(),
            storagePath
        );
    }
    
    @Test
    public void testStorageConvertStorageBinaryToStoragePathCsvStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.csv");

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    CSV_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(CSV_STRING_LIST)
                ).setContentType(
                    Optional.of(MediaType.TEXT_CSV)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValueEnvironment() {
        final StoragePath storagePath = StoragePath.parse("/file.env");

        final Environment environment = Environment.empty()
            .set(
                EnvironmentValueName.INDENTATION,
                Indentation.SPACES2
            );

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    environment.text(STORAGE_CONVERTER_CONTEXT)
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(environment)
                ).setContentType(
                    Optional.of(MediaType.TEXT_ENV)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValueExpression() {
        final StoragePath storagePath = StoragePath.parse("/file.expression.txt");

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    EXPRESSION.toString()
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(EXPRESSION)
                ).setContentType(
                    Optional.of(MediaType.EXPRESSION)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValueJson() {
        final StoragePath storagePath = StoragePath.parse("/file.json");
        final JsonNode jsonNode = JsonNode.parse("{ \"a\": \"b\" }");

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    jsonNode.toString()
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(jsonNode)
                ).setContentType(
                    Optional.of(MediaType.APPLICATION_JSON)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValuePipeStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.psv");

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    PIPE_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(PIPE_STRING_LIST)
                ).setContentType(
                    Optional.of(MediaType.TEXT_PIPE_STRING_LIST)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValueProperties() {
        final StoragePath storagePath = StoragePath.parse("/file.properties");
        final Properties properties = Properties.parse("a=b\nc=d");

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    properties.toString()
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(properties)
                ).setContentType(
                    Optional.of(MediaType.TEXT_PROPERTIES)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValueSemiColonStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.ssv");

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    SEMICOLON_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(SEMICOLON_STRING_LIST)
                ).setContentType(
                    Optional.of(MediaType.TEXT_SEMI_COLON_STRING_LIST)
                )
        );
    }
    
    @Test
    public void testStorageConvertStorageBinaryToStorageValueTsvStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.tsv");

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    TSV_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(TSV_STRING_LIST)
                ).setContentType(
                    Optional.of(MediaType.TEXT_TSV)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValueString() {
        final StoragePath storagePath = StoragePath.parse("/file.txt");
        final String text = "Hello\nWorld\r";

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                Binary.with(
                    text.getBytes(CHARSET)
                )
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(text)
                ).setContentType(
                    Optional.of(MediaType.TEXT_PLAIN)
                )
        );
    }

    @Test
    public void testStorageConvertStorageBinaryToStorageValueBinary() {
        final StoragePath storagePath = StoragePath.parse("/file.bin");
        final Binary binary = Binary.with(
            "Hello".getBytes(CHARSET)
        );

        this.storageConvertAndCheck(
            StorageBinary.with(
                storagePath,
                binary
            ),
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(binary)
                ).setContentType(
                    Optional.of(MediaType.BINARY)
                )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryCsvStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.csv");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(CSV_STRING_LIST)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    CSV_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.TEXT_CSV)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryEnvironment() {
        final StoragePath storagePath = StoragePath.parse("/file.env");

        final Environment environment = Environment.empty()
            .set(
                EnvironmentValueName.INDENTATION,
                Indentation.SPACES2
            );

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(environment)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    environment.text(STORAGE_CONVERTER_CONTEXT)
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.TEXT_ENV)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryJson() {
        final StoragePath storagePath = StoragePath.parse("/file.json");

        final JsonNode jsonNode = JsonNode.parse("{ \"a\": \"b\" }");


        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(jsonNode)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    jsonNode.toString()
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.APPLICATION_JSON)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryExpression() {
        final StoragePath storagePath = StoragePath.parse("/file.expression.txt");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(EXPRESSION)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    EXPRESSION.text()
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.EXPRESSION)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryPipeStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.psv");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(PIPE_STRING_LIST)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    PIPE_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.TEXT_PIPE_STRING_LIST)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryProperties() {
        final StoragePath storagePath = StoragePath.parse("/file.properties");

        final Properties properties = Properties.parse("a=b\nc=d");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(properties)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    properties.text()
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.TEXT_PROPERTIES)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinarySemiColonStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.ssv");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(SEMICOLON_STRING_LIST)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    SEMICOLON_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.TEXT_SEMI_COLON_STRING_LIST)
            )
        );
    }
    
    @Test
    public void testStorageConvertStorageValueToStorageBinaryTsvStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.tsv");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(TSV_STRING_LIST)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    TSV_STRING_LIST.text()
                        .getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.TEXT_TSV)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryTxt() {
        final StoragePath storagePath = StoragePath.parse("/file.txt");

        final String text = "Hello\nWorld";

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(text)
                ),
            StorageBinary.with(
                storagePath,
                Binary.with(
                    text.getBytes(CHARSET)
                )
            ).setContentType(
                Optional.of(MediaType.TEXT_PLAIN)
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextCsv() {
        this.storageConvertAndCheck(
            StorageValue.with(StoragePath.parse("/file.csv"))
                .setValue(
                    Optional.of(
                        new HasCsvStringList() {
                            @Override
                            public CsvStringList csvStringList() {
                                return CSV_STRING_LIST;
                            }
                        }
                    )
                ),
            CSV_STRING_LIST.multiLineText(TEXT_CONTEXT)
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextEnvironment() {
        final Environment environment = Environment.empty()
            .set(EnvironmentValueName.LINE_ENDING, LINE_ENDING)
            .set(EnvironmentValueName.LOGGING_LEVEL, LoggingLevel.DEBUG);

        this.storageConvertAndCheck(
            StorageValue.with(StoragePath.parse("/file.env"))
                .setValue(
                    Optional.of(
                        new HasEnvironment() {
                            @Override
                            public Environment environment() {
                                return environment;
                            }
                        }
                    )
                ),
            MultiLineText.EMPTY.setText(
                "lineEnding=\"\\n\"\n" +
                "loggingLevel=DEBUG\n"
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextExpression() {
        this.storageConvertAndCheck(
            StorageValue.with(StoragePath.parse("/file.expression.txt"))
                .setValue(
                    Optional.of(
                        new HasExpression() {
                            @Override
                            public Optional<Expression> expression() {
                                return Optional.of(EXPRESSION);
                            }
                        }
                    )
                ),
            MultiLineText.EMPTY.setText(
                "1+2"
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextJson() {
        final StoragePath storagePath = StoragePath.parse("/file.json");

        final JsonNode jsonNode = JsonNode.parse("{ \"a\": \"b\" }");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(jsonNode)
                ),
            jsonNode.multiLineText(TEXT_CONTEXT)
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextPipeStringList() {
        this.storageConvertAndCheck(
            StorageValue.with(StoragePath.parse("/file.psv"))
                .setValue(
                    Optional.of(
                        new HasPipeStringList() {
                            @Override
                            public PipeStringList pipeStringList() {
                                return PIPE_STRING_LIST;
                            }
                        }
                    )
                ),
            PIPE_STRING_LIST.multiLineText(TEXT_CONTEXT)
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextProperties() {
        final Properties properties = Properties.parse("a=b\nc=d");

        this.storageConvertAndCheck(
            StorageValue.with(
                StoragePath.parse("/file.properties")
            ).setValue(
                Optional.of(
                    new HasProperties() {
                        @Override
                        public Properties properties() {
                            return properties;
                        }
                    }
                )
            ),
            properties.multiLineText(TEXT_CONTEXT)
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextSemiColonStringList() {
        final StoragePath storagePath = StoragePath.parse("/file.ssv");

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(SEMICOLON_STRING_LIST)
                ),
            MultiLineText.class,
            SEMICOLON_STRING_LIST.multiLineText(TEXT_CONTEXT)
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextTsv() {
        this.storageConvertAndCheck(
            StorageValue.with(StoragePath.parse("/file.tsv"))
                .setValue(
                    Optional.of(
                        new HasTsvStringList() {
                            @Override
                            public TsvStringList tsvStringList() {
                                return TSV_STRING_LIST;
                            }
                        }
                    )
                ),
            TSV_STRING_LIST.multiLineText(TEXT_CONTEXT)
        );
    }

    @Test
    public void testStorageConvertStorageValueToMultiLineTextTxt() {
        this.storageConvertAndCheck(
            StorageValue.with(StoragePath.parse("/file.txt"))
                .setValue(
                    Optional.of(TEXT)
                ),
            MultiLineText.EMPTY.setText(TEXT)
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryBinary() {
        final StoragePath storagePath = StoragePath.parse("/file.binary");

        final Binary binary = Binary.with(
            "0123".getBytes(CHARSET)
        );

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(binary)
                ),
            StorageBinary.with(
                storagePath,
                binary
            )
        );
    }

    @Test
    public void testStorageConvertStorageValueToStorageBinaryMultiLineText() {
        final StoragePath storagePath = StoragePath.parse("/file.txt");

        final Binary binary = Binary.with(
            "0123".getBytes(CHARSET)
        );

        this.storageConvertAndCheck(
            StorageValue.with(storagePath)
                .setValue(
                    Optional.of(binary)
                ),
            StorageBinary.with(
                storagePath,
                binary
            ).setContentType(
                Optional.of(MediaType.TEXT_PLAIN)
            )
        );
    }

    private void storageConvertAndCheck(final Object value,
                                        final Object expected) {
        this.storageConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void storageConvertAndCheck(final Object value,
                                            final Class<T> type,
                                            final T expected) {
        this.convertAndCheck(
            STORAGE_CONVERTER_CONTEXT.converter(),
            value,
            type,
            STORAGE_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext STORAGE_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {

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

        @Override
        public Converter<SpreadsheetConverterContext> converter() {
            return this.converter;
        }

        private final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.collection(
            Lists.of(
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.properties(),
                SpreadsheetConverters.environment(),
                SpreadsheetConverters.expression(),
                SpreadsheetConverters.json(),
                SpreadsheetConverters.storage(),
                SpreadsheetConverters.text(),
                SpreadsheetConverters.binary()
            )
        );

        @Override
        public Charset charset() {
            return CHARSET;
        }

        @Override
        public Indentation indentation() {
            return INDENTATION;
        }

        @Override
        public LineEnding lineEnding() {
            return LINE_ENDING;
        }

        @Override
        public char decimalSeparator() {
            return '.';
        }

        @Override
        public char negativeSign() {
            return '-';
        }

        @Override
        public char percentSymbol() {
            return '%';
        }

        @Override
        public char positiveSign() {
            return '+';
        }

        @Override
        public char valueSeparator() {
            return ',';
        }

        @Override
        public char zeroDigit() {
            return '0';
        }

        @Override
        public ExpressionNumberKind expressionNumberKind() {
            return EXPRESSION_NUMBER_KIND;
        }

        @Override
        public EnvironmentValueName<?> parseEnvironmentValueName(String name) {
            return SPREADSHEET_ENVIRONMENT_CONTEXT.parseEnvironmentValueName(name);
        }

        @Override
        public Optional<JsonString> typeName(final Class<?> type) {
            return JSON_NODE_MARSHALL_CONTEXT.typeName(type);
        }

        @Override
        public <T> T unmarshall(final JsonNode jsonNode,
                                final Class<T> type) {
            return JSON_NODE_UNMARSHALL_CONTEXT.unmarshall(
                jsonNode,
                type
            );
        }

        @Override
        public MediaType detect(final String filename,
                                final Binary content) {
            return MEDIA_TYPE_DETECTOR.detect(
                filename,
                content
            );
        }
    };

    @Test
    public void testStoragePrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.storage(),
            "ConverterCustomToString\n" +
                "  \"STORAGE\"\n" +
                "    ConverterCollection\n" +
                "      TEXT to StoragePath (walkingkooka.storage.convert.StorageConverterTextToStoragePath)\n" +
                "      TEXT to Path (walkingkooka.convert.ConverterTextToPath)\n" +
                "      StorageBinary *.csv | text/csv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedCsv)\n" +
                "      StorageBinary *.env | text/x-env to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedEnvironment)\n" +
                "      StorageBinary *.expression.txt | text/expression to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedExpression)\n" +
                "      StorageBinary *.json | application/json to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedJson)\n" +
                "      StorageBinary *.psv | text/psv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedPipeStringList)\n" +
                "      StorageBinary *.properties | text/x-java-properties to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedProperties)\n" +
                "      StorageBinary *.ssv | text/ssv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedSemiColon)\n" +
                "      StorageBinary *.tsv | text/tsv to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedTsv)\n" +
                "      StorageBinary *.txt | text/plain to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueSharedTxt)\n" +
                "      * to StorageValue (walkingkooka.storage.convert.StorageConverterStorageBinaryToStorageValueBinary)\n" +
                "      *.csv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedCsv)\n" +
                "      *.env to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedEnvironment)\n" +
                "      *.expression.txt to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedExpression)\n" +
                "      *.json to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedJson)\n" +
                "      *.psv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedPipeStringList)\n" +
                "      *.properties to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedProperties)\n" +
                "      *.ssv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedSemiColonStringList)\n" +
                "      *.tsv to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedTsv)\n" +
                "      *.txt to MultiLineText (walkingkooka.storage.convert.StorageConverterStorageValueToMultiLineTextSharedTxt)\n" +
                "      *.csv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedCsv)\n" +
                "      *.env to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedEnvironment)\n" +
                "      *.expression.txt to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedExpression)\n" +
                "      *.json to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedJson)\n" +
                "      *.psv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedPipeStringList)\n" +
                "      *.properties to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedProperties)\n" +
                "      *.ssv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedSemiColonStringList)\n" +
                "      *.tsv to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedTsv)\n" +
                "      *.txt to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinarySharedTxt)\n" +
                "      StorageValue to Binary to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinaryBinary)\n" +
                "      StorageValue to MultiLineText to StorageBinary (walkingkooka.storage.convert.StorageConverterStorageValueToStorageBinaryMultiLineText)\n"
        );
    }
    
    // style............................................................................................................

    private final TextStyle STYLE = TextStyle.parse("background-color: red");

    @Test
    public void testStyleConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.style(),
            Color.BLACK.value(),
            Color.class,
            STYLE_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testStyleConvertToTextStyle() {
        this.styleConvertAndCheck(
            STYLE,
            STYLE
        );
    }

    @Test
    public void testStyleConvertHasTextStyleToStyleable() {
        this.styleConvertAndCheck(
            STYLE,
            Styleable.class,
            STYLE
        );
    }

    @Test
    public void testStyleConvertHasTextStyleToStyleWithSpreadsheetCell() {
        this.styleConvertAndCheck(
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setStyle(STYLE),
            STYLE
        );
    }

    @Test
    public void testStyleConvertStringToStyleable() {
        this.styleConvertAndCheck(
            STYLE.text(),
            Styleable.class,
            STYLE
        );
    }

    @Test
    public void testStyleConvertStringToTextStyle() {
        this.styleConvertAndCheck(
            STYLE.text(),
            STYLE
        );
    }

    @Test
    public void testStyleConvertStringToTextStylePropertyName() {
        final TextStylePropertyName<?> propertyName = TextStylePropertyName.COLOR;

        this.styleConvertAndCheck(
            propertyName.text(),
            propertyName
        );
    }

    private void styleConvertAndCheck(final Object value,
                                      final Object expected) {
        this.styleConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void styleConvertAndCheck(final Object value,
                                          final Class<T> type,
                                          final T expected) {
        this.convertAndCheck(
            STYLE_CONVERTER_CONTEXT.converter(),
            value,
            type,
            STYLE_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext STYLE_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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

        @Override
        public Converter<SpreadsheetConverterContext> converter() {
            return this.converter;
        }

        private final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.collection(
            Lists.of(
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text(),
                SpreadsheetConverters.style()
            )
        );
    };

    @Test
    public void testStylePrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.style(),
            "ConverterCustomToString\n" +
                "  \"STYLE\"\n" +
                "    ConverterCollection\n" +
                "      to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterToTextStyle)\n" +
                "      to Styleable (walkingkooka.tree.text.convert.TreeTextConverterToStyleable)\n" +
                "      Properties to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterPropertiesToTextStyle)\n" +
                "      TEXT to Border (walkingkooka.tree.text.convert.TreeTextConverterTextToBorder)\n" +
                "      TEXT to Margin (walkingkooka.tree.text.convert.TreeTextConverterTextToMargin)\n" +
                "      TEXT to Padding (walkingkooka.tree.text.convert.TreeTextConverterTextToPadding)\n" +
                "      TEXT to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStyle)\n" +
                "      TEXT to TextStylePropertyName (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStylePropertyName)\n"
        );
    }

    // system...........................................................................................................

    @Test
    public void testSystemConvertStringTrueToBoolean() {
        this.systemConvertAndCheck(
            "true",
            true
        );
    }

    @Test
    public void testSystemConvertStringFalseToBoolean() {
        this.systemConvertAndCheck(
            "false",
            false
        );
    }

    @Test
    public void testSystemConvertBooleanTrueToString() {
        this.systemConvertAndCheck(
            true,
            SpreadsheetStrings.BOOLEAN_TRUE
        );
    }

    @Test
    public void testSystemConvertBooleanFalseToString() {
        this.systemConvertAndCheck(
            false,
            SpreadsheetStrings.BOOLEAN_FALSE
        );
    }

    @Test
    public void testSystemConvertStringToDate() {
        this.systemConvertAndCheck(
            "1999/12/31",
            LocalDate.of(
                1999,
                12,
                31
            )
        );
    }

    @Test
    public void testSystemConvertDateToString() {
        this.systemConvertAndCheck(
            LocalDate.of(
                1999,
                12,
                31
            ),
            "1999/12/31"
        );
    }

    @Test
    public void testSystemConvertStringToDateTime() {
        this.systemConvertAndCheck(
            "1999/12/31 12:58:59",
            LocalDateTime.of(
                1999,
                12,
                31,
                12,
                58,
                59
            )
        );
    }

    @Test
    public void testSystemConvertDateTimeToString() {
        this.systemConvertAndCheck(
            LocalDateTime.of(
                1999,
                12,
                31,
                12,
                58,
                59
            ),
            "1999/12/31 12:58:59"
        );
    }

    @Test
    public void testSystemConvertStringToNumberInteger() {
        this.systemConvertAndCheck(
            "123",
            EXPRESSION_NUMBER_KIND.create(123)
        );
    }

    @Test
    public void testSystemConvertNumberIntegerToString() {
        this.systemConvertAndCheck(
            EXPRESSION_NUMBER_KIND.create(123),
            "123"
        );
    }

    @Test
    public void testSystemConvertStringToNumberDecimal() {
        this.systemConvertAndCheck(
            "45.75",
            EXPRESSION_NUMBER_KIND.create(45.75)
        );
    }

    @Test
    public void testSystemConvertNumberDecimalToString() {
        this.systemConvertAndCheck(
            EXPRESSION_NUMBER_KIND.create(45.75),
            "45.75"
        );
    }

    @Test
    public void testSystemConvertStringToString() {
        final String text = "Hello World 123";

        this.systemConvertAndCheck(
            text,
            text
        );
    }

    @Test
    public void testSystemConvertStringToTime() {
        this.systemConvertAndCheck(
            "12:58:59",
            LocalTime.of(
                12,
                58,
                59
            )
        );
    }

    @Test
    public void testSystemConvertTimeToString() {
        this.systemConvertAndCheck(
            LocalTime.of(
                12,
                58,
                59
            ),
            "12:58:59"
        );
    }

    @Test
    public void testSystemConvertNumberToRgbColor() {
        final Integer number = 0x123456;

        this.systemConvertAndCheck(
            number,
            RgbColor.class,
            RgbColor.fromRgb(number)
        );
    }

    @Test
    public void testSystemConvertStringToRgbColor() {
        final String text = "#123";

        this.systemConvertAndCheck(
            text,
            RgbColor.class,
            RgbColor.parseRgb(text)
        );
    }

    @Test
    public void testSystemConvertStringToExpression() {
        this.systemConvertAndCheck(
            "1+2",
            Expression.class,
            Expression.add(
                Expression.value(
                    EXPRESSION_NUMBER_KIND.one()
                ),
                Expression.value(
                    EXPRESSION_NUMBER_KIND.create(2)
                )
            )
        );
    }

    @Test
    public void testSystemConvertStringToTextStyle() {
        final String text = "color: #123";

        this.systemConvertAndCheck(
            text,
            TextStyle.class,
            TextStyle.parse(text)
        );
    }

    private void systemConvertAndCheck(final Object value,
                                       final Object expected) {
        this.systemConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void systemConvertAndCheck(final Object value,
                                           final Class<T> type,
                                           final T expected) {
        final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.system();

        this.convertAndCheck(
            converter,
            value,
            type,
            new FakeSpreadsheetConverterContext() {
                @Override
                public boolean canConvert(final Object v,
                                          final Class<?> t) {
                    return converter.canConvert(
                        v,
                        t,
                        this
                    );
                }

                @Override
                public <TT> Either<TT, String> convert(final Object v,
                                                       final Class<TT> t) {
                    return converter.convert(
                        v,
                        t,
                        this
                    );
                }

                @Override
                public ExpressionNumberKind expressionNumberKind() {
                    return EXPRESSION_NUMBER_KIND;
                }

                @Override
                public boolean canNumbersHaveGroupSeparator() {
                    return false;
                }

                @Override
                public char valueSeparator() {
                    return ',';
                }

                @Override
                public String currencySymbol() {
                    return DECIMAL_NUMBER_CONTEXT.currencySymbol();
                }

                @Override
                public char decimalSeparator() {
                    return DECIMAL_NUMBER_CONTEXT.decimalSeparator();
                }

                @Override
                public String exponentSymbol() {
                    return DECIMAL_NUMBER_CONTEXT.exponentSymbol();
                }

                @Override
                public char groupSeparator() {
                    return DECIMAL_NUMBER_CONTEXT.groupSeparator();
                }

                @Override
                public String infinitySymbol() {
                    return DECIMAL_NUMBER_CONTEXT.infinitySymbol();
                }

                @Override
                public char monetaryDecimalSeparator() {
                    return DECIMAL_NUMBER_CONTEXT.monetaryDecimalSeparator();
                }

                @Override
                public String nanSymbol() {
                    return DECIMAL_NUMBER_CONTEXT.nanSymbol();
                }

                @Override
                public char negativeSign() {
                    return DECIMAL_NUMBER_CONTEXT.negativeSign();
                }

                @Override
                public char percentSymbol() {
                    return DECIMAL_NUMBER_CONTEXT.percentSymbol();
                }

                @Override
                public char permillSymbol() {
                    return DECIMAL_NUMBER_CONTEXT.permillSymbol();
                }

                @Override
                public char positiveSign() {
                    return DECIMAL_NUMBER_CONTEXT.positiveSign();
                }

                @Override
                public char zeroDigit() {
                    return DECIMAL_NUMBER_CONTEXT.zeroDigit();
                }

                @Override
                public DecimalNumberSymbols decimalNumberSymbols() {
                    return DECIMAL_NUMBER_CONTEXT.decimalNumberSymbols();
                }

                @Override
                public Locale locale() {
                    return DECIMAL_NUMBER_CONTEXT.locale();
                }

                @Override
                public int decimalNumberDigitCount() {
                    return DECIMAL_NUMBER_CONTEXT.decimalNumberDigitCount();
                }

                @Override
                public MathContext mathContext() {
                    return DECIMAL_NUMBER_CONTEXT.mathContext();
                }

                @Override
                public List<String> ampms() {
                    return DATE_TIME_CONTEXT.ampms();
                }

                @Override
                public String ampm(final int hourOfDay) {
                    return DATE_TIME_CONTEXT.ampm(hourOfDay);
                }

                @Override
                public int defaultYear() {
                    return DATE_TIME_CONTEXT.defaultYear();
                }

                @Override
                public List<String> monthNames() {
                    return DATE_TIME_CONTEXT.ampms();
                }

                @Override
                public String monthName(final int month) {
                    return DATE_TIME_CONTEXT.monthName(month);
                }

                @Override
                public List<String> monthNameAbbreviations() {
                    return DATE_TIME_CONTEXT.monthNameAbbreviations();
                }

                @Override
                public String monthNameAbbreviation(final int month) {
                    return DATE_TIME_CONTEXT.monthNameAbbreviation(month);
                }

                @Override
                public int twoDigitYear() {
                    return DATE_TIME_CONTEXT.twoDigitYear();
                }

                @Override
                public List<String> weekDayNames() {
                    return DATE_TIME_CONTEXT.weekDayNames();
                }

                @Override
                public String weekDayName(final int day) {
                    return DATE_TIME_CONTEXT.weekDayName(day);
                }

                @Override
                public List<String> weekDayNameAbbreviations() {
                    return DATE_TIME_CONTEXT.weekDayNameAbbreviations();
                }

                @Override
                public String weekDayNameAbbreviation(final int day) {
                    return DATE_TIME_CONTEXT.weekDayNameAbbreviation(day);
                }

                @Override
                public DateTimeSymbols dateTimeSymbols() {
                    return DATE_TIME_CONTEXT.dateTimeSymbols();
                }

                @Override
                public long dateOffset() {
                    return Converters.EXCEL_1900_DATE_SYSTEM_OFFSET;
                }

                @Override
                public Optional<SpreadsheetMetadata> spreadsheetMetadata() {
                    return Optional.of(
                        SpreadsheetMetadata.EMPTY.set(
                            SpreadsheetMetadataPropertyName.DECIMAL_NUMBER_DIGIT_COUNT,
                            DecimalNumberContext.DEFAULT_NUMBER_DIGIT_COUNT
                        )
                    );
                }

                @Override
                public <TT> TT unmarshall(final JsonNode json,
                                          final Class<TT> type) {
                    return JSON_NODE_UNMARSHALL_CONTEXT.unmarshall(
                        json,
                        type
                    );
                }

                @Override
                public Optional<JsonString> typeName(final Class<?> type) {
                    return JSON_NODE_UNMARSHALL_CONTEXT.typeName(type);
                }

                @Override
                public Color parseColor(final String text) {
                    return SpreadsheetColorContexts.empty()
                        .parseColor(text);
                }
            },
            Cast.to(expected)
        );
    }

    @Test
    public void testSystemPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.system(),
            "ConverterCustomToString\n" +
                "  \"collection (null-to-number, simple, boolean, number, date-time, locale, value, color, expression, environment, currency, logging, plugins, spreadsheet-metadata, style, text-node, template, net, form-and-validation, optional-to, collection-to, text, json, error-throwing)\"\n" +
                "    ConverterCollection\n" +
                "      ConverterCustomToString\n" +
                "        \"null-to-number\"\n" +
                "          null to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterNullToNumber)\n" +
                "      simple (walkingkooka.convert.ConverterSimple)\n" +
                "      ConverterCustomToString\n" +
                "        \"boolean\"\n" +
                "          ConverterCollection\n" +
                "            to Boolean (walkingkooka.spreadsheet.convert.SpreadsheetConverterToBoolean)\n" +
                "            Boolean to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterBooleanToText)\n" +
                "      ConverterCustomToString\n" +
                "        \"number\"\n" +
                "          ConverterCollection\n" +
                "            Number to Number (walkingkooka.tree.expression.convert.TreeConverterNumberToNumber)\n" +
                "            to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterToNumber)\n" +
                "            Number to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterNumberToText)\n" +
                "      ConverterCustomToString\n" +
                "        \"date-time\"\n" +
                "          dateTime (walkingkooka.spreadsheet.convert.SpreadsheetConverterDateTime)\n" +
                "      ConverterCustomToString\n" +
                "        \"locale\"\n" +
                "          ConverterCollection\n" +
                "            Locale to String (walkingkooka.convert.ConverterLocaleToString)\n" +
                "            LocaleLike to Locale (walkingkooka.convert.ConverterLocaleToLocale)\n" +
                "            LocaleLike to LocaleLanguageTag (walkingkooka.convert.ConverterLocaleToLocaleLanguageTag)\n" +
                "            ConverterCollection\n" +
                "              to DateTimeSymbols (walkingkooka.convert.ConverterToDateTimeSymbols)\n" +
                "              LocaleLike to DateTimeSymbols (walkingkooka.convert.ConverterLocaleToDateTimeSymbols)\n" +
                "              Properties to DateTimeSymbols (walkingkooka.convert.ConverterPropertiesToDateTimeSymbols)\n" +
                "            ConverterCollection\n" +
                "              to DecimalNumberSymbols (walkingkooka.convert.ConverterToDecimalNumberSymbols)\n" +
                "              LocaleLike to DecimalNumberSymbols (walkingkooka.convert.ConverterLocaleToDecimalNumberSymbols)\n" +
                "              Properties to DecimalNumberSymbols (walkingkooka.convert.ConverterPropertiesToDecimalNumberSymbols)\n" +
                "            TEXT to LocaleLanguageTag (walkingkooka.convert.ConverterTextToLocaleLanguageTag)\n" +
                "      ConverterCustomToString\n" +
                "        \"value\"\n" +
                "          ConverterCollection\n" +
                "            SpreadsheetError to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToNumber)\n" +
                "            null to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterNullToNumber)\n" +
                "            ConverterCustomToString\n" +
                "              \"SPREADSHEET SELECTION\"\n" +
                "                ConverterCollection\n" +
                "                  HasSpreadsheetReference (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetSelection)\n" +
                "                  SELECTION to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToSpreadsheetSelection)\n" +
                "                  SELECTION to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToText)\n" +
                "                  TEXT to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetSelection)\n" +
                "            SpreadsheetError to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToSpreadsheetError)\n" +
                "            TEXT to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetError)\n" +
                "            to ValueType (walkingkooka.validation.convert.ValidationConverterToValueType)\n" +
                "            TEXT to ValueType (walkingkooka.validation.convert.ValidationConverterTextToValueType)\n" +
                "            TEXT to ZoneOffset (walkingkooka.convert.ConverterTextToZoneOffset)\n" +
                "            SpreadsheetCellSet (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetCellSet)\n" +
                "            Collection to List (walkingkooka.convert.ConverterCollectionToList)\n" +
                "            TEXT to BooleanList (walkingkooka.convert.ConverterTextToCollectionListBooleanList)\n" +
                "            TEXT to LocalDateList (walkingkooka.convert.ConverterTextToCollectionListLocalDateList)\n" +
                "            TEXT to LocalDateTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalDateTimeList)\n" +
                "            TEXT to NumberList (walkingkooka.convert.ConverterTextToCollectionListNumberList)\n" +
                "            TEXT to LocalTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalTimeList)\n" +
                "            TEXT to StringList (walkingkooka.convert.ConverterTextToCollectionListStringList)\n" +
                "      ConverterCustomToString\n" +
                "        \"color\"\n" +
                "          ConverterCollection\n" +
                "            to Color (walkingkooka.color.convert.ColorConverterToColor)\n" +
                "            TEXT to Color (walkingkooka.color.convert.ColorConverterTextToColor)\n" +
                "            Color to Number (walkingkooka.color.convert.ColorConverterColorToNumber)\n" +
                "            Number to Color (walkingkooka.color.convert.ColorConverterNumberToColor)\n" +
                "            to ColorProperties (walkingkooka.color.convert.ColorConverterToColorProperties)\n" +
                "            TEXT to SpreadsheetMetadata Color (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataColor)\n" +
                "      ConverterCustomToString\n" +
                "        \"expression\"\n" +
                "          ConverterCollection\n" +
                "            TEXT to Expression (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpression)\n" +
                "            to Expression (walkingkooka.tree.expression.convert.TreeConverterToExpression)\n" +
                "      ConverterCustomToString\n" +
                "        \"environment\"\n" +
                "          ConverterCollection\n" +
                "            to Environment (walkingkooka.environment.convert.EnvironmentConverterToEnvironment)\n" +
                "            Environment to Binary (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToBinary)\n" +
                "            Environment to TEXT (walkingkooka.environment.convert.EnvironmentConverterEnvironmentToString)\n" +
                "            TEXT to Environment (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironment)\n" +
                "            TEXT to EnvironmentValueName (walkingkooka.environment.convert.EnvironmentConverterTextToEnvironmentValueName)\n" +
                "      ConverterCustomToString\n" +
                "        \"currency\"\n" +
                "          ConverterCollection\n" +
                "            to Currency (walkingkooka.convert.ConverterToCurrency)\n" +
                "            to CurrencyCode (walkingkooka.convert.ConverterToCurrencyCode)\n" +
                "            CurrencyCode to Currency (walkingkooka.convert.ConverterCurrencyCodeToCurrency)\n" +
                "            CurrencyValue to Number (walkingkooka.convert.ConverterCurrencyValueToNumber)\n" +
                "            CurrencyValue to (walkingkooka.convert.ConverterCurrencyValueTo)\n" +
                "            to CurrencyValue (walkingkooka.convert.ConverterToCurrencyValue)\n" +
                "            Number to CurrencyValue (walkingkooka.convert.ConverterNumberToCurrencyValue)\n" +
                "            TEXT to Currency (walkingkooka.convert.ConverterTextToCurrency)\n" +
                "            TEXT to CurrencyCode (walkingkooka.convert.ConverterTextToCurrencyCode)\n" +
                "            TEXT to CurrencyValue (walkingkooka.convert.ConverterTextToCurrencyValue)\n" +
                "      ConverterCustomToString\n" +
                "        \"logging\"\n" +
                "          TEXT to LoggingLevel (walkingkooka.convert.ConverterTextToLoggingLevel)\n" +
                "      ConverterCustomToString\n" +
                "        \"plugins\"\n" +
                "          ConverterCollection\n" +
                "            to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetFormatterSelector)\n" +
                "            to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetParserSelector)\n" +
                "            to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterToValidatorSelector)\n" +
                "            TEXT to ConverterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToConverterSelector)\n" +
                "            TEXT to CurrencyExchangeRaterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToCurrencyExchangeRaterSelector)\n" +
                "            TEXT to ExpressionFunctionSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToExpressionFunctionSelector)\n" +
                "            TEXT to SpreadsheetComparatorSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetComparatorSelector)\n" +
                "            TEXT to SpreadsheetFormatterSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetFormatterSelector)\n" +
                "            TEXT to SpreadsheetParserSelector (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetParserSelector)\n" +
                "            TEXT to ValidatorSelector (walkingkooka.validation.convert.ValidationConverterTextToValidatorSelector)\n" +
                "      ConverterCustomToString\n" +
                "        \"spreadsheet-metadata\"\n" +
                "          ConverterCollection\n" +
                "            HasSpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetId)\n" +
                "            Properties to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterPropertiesToSpreadsheetMetadata)\n" +
                "            TEXT to SpreadsheetId (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetId)\n" +
                "            SpreadsheetId to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetIdToSpreadsheetMetadata)\n" +
                "            SpreadsheetMetadata to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetMetadataToText)\n" +
                "            TEXT to SpreadsheetMetadata (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadata)\n" +
                "            TEXT to SpreadsheetMetadataPropertyName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetMetadataPropertyName)\n" +
                "            TEXT to SpreadsheetName (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetName)\n" +
                "      ConverterCustomToString\n" +
                "        \"style\"\n" +
                "          ConverterCollection\n" +
                "            to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterToTextStyle)\n" +
                "            to Styleable (walkingkooka.tree.text.convert.TreeTextConverterToStyleable)\n" +
                "            Properties to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterPropertiesToTextStyle)\n" +
                "            TEXT to Border (walkingkooka.tree.text.convert.TreeTextConverterTextToBorder)\n" +
                "            TEXT to Margin (walkingkooka.tree.text.convert.TreeTextConverterTextToMargin)\n" +
                "            TEXT to Padding (walkingkooka.tree.text.convert.TreeTextConverterTextToPadding)\n" +
                "            TEXT to TextStyle (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStyle)\n" +
                "            TEXT to TextStylePropertyName (walkingkooka.tree.text.convert.TreeTextConverterTextToTextStylePropertyName)\n" +
                "      ConverterCustomToString\n" +
                "        \"text-node\"\n" +
                "          ConverterCollection\n" +
                "            to TextNode (walkingkooka.tree.text.convert.TreeTextConverterToTextNode)\n" +
                "            Url to Hyperlink (walkingkooka.tree.text.convert.TreeTextConverterUrlToHyperlink)\n" +
                "            Url to Image (walkingkooka.tree.text.convert.TreeTextConverterUrlToImage)\n" +
                "            TEXT to Flag (walkingkooka.tree.text.convert.TreeTextConverterTextToFlag)\n" +
                "            TEXT to SpreadsheetText (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetText)\n" +
                "            TEXT to TextNode (walkingkooka.tree.text.convert.TreeTextConverterTextToTextNode)\n" +
                "      ConverterCustomToString\n" +
                "        \"template\"\n" +
                "          TEXT to TemplateValueName (walkingkooka.template.convert.TextToTemplateValueNameConverter)\n" +
                "      ConverterCustomToString\n" +
                "        \"net\"\n" +
                "          ConverterCollection\n" +
                "            to HasHostAddress (walkingkooka.net.convert.NetConverterToHasHostAddress)\n" +
                "            to HostAddress (walkingkooka.net.convert.NetConverterToHostAddress)\n" +
                "            TEXT to HasHostAddress (walkingkooka.net.convert.NetConverterTextToHasHostAddress)\n" +
                "            TEXT to EmailAddress (walkingkooka.net.convert.NetConverterTextToEmailAddress)\n" +
                "            TEXT to HostAddress (walkingkooka.net.convert.NetConverterTextToHostAddress)\n" +
                "            TEXT to MediaType (walkingkooka.net.convert.NetConverterTextToMediaType)\n" +
                "            TEXT to Url (walkingkooka.net.convert.NetConverterTextToUrl)\n" +
                "            TEXT to UrlFragment (walkingkooka.net.convert.NetConverterTextToUrlFragment)\n" +
                "            TEXT to UrlQueryString (walkingkooka.net.convert.NetConverterTextToUrlQueryString)\n" +
                "      ConverterCustomToString\n" +
                "        \"form-and-validation\"\n" +
                "          ConverterCollection\n" +
                "            to ValidationCheckbox (walkingkooka.validation.convert.ValidationConverterValidationCheckbox)\n" +
                "            to ValidationChoice (walkingkooka.validation.convert.ValidationConverterToValidationChoice)\n" +
                "            to ValidationChoiceList (walkingkooka.validation.convert.ValidationConverterValidationChoiceList)\n" +
                "            to ValidationErrorList (walkingkooka.validation.convert.ValidationConverterValidationErrorList)\n" +
                "            TEXT to FormName (walkingkooka.validation.convert.ValidationConverterTextToFormName)\n" +
                "            TEXT to ValidationError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToValidationError)\n" +
                "      ConverterCustomToString\n" +
                "        \"optional-to\"\n" +
                "          Optional to (walkingkooka.convert.ConverterOptionalTo)\n" +
                "      ConverterCustomToString\n" +
                "        \"collection-to\"\n" +
                "          Collection to (walkingkooka.convert.ConverterCollectionTo)\n" +
                "      ConverterCustomToString\n" +
                "        \"text\"\n" +
                "          ConverterCollection\n" +
                "            ConverterCustomToString\n" +
                "              \"CSV\"\n" +
                "                ConverterCollection\n" +
                "                  to CsvStringList (walkingkooka.convert.ConverterToCsvStringList)\n" +
                "                  TEXT to CsvStringList (walkingkooka.convert.ConverterTextToCollectionListCsvStringList)\n" +
                "            ConverterCustomToString\n" +
                "              \"PIPE STRING LIST\"\n" +
                "                ConverterCollection\n" +
                "                  to PipeStringList (walkingkooka.convert.ConverterToPipeStringList)\n" +
                "                  TEXT to PipeStringList (walkingkooka.convert.ConverterTextToCollectionListPipeStringList)\n" +
                "            ConverterCustomToString\n" +
                "              \"SEMI-COLON STRING LIST\"\n" +
                "                ConverterCollection\n" +
                "                  to SemiColonStringList (walkingkooka.convert.ConverterToSemiColonStringList)\n" +
                "                  TEXT to SemiColonStringList (walkingkooka.convert.ConverterTextToCollectionListSemiColonStringList)\n" +
                "            ConverterCustomToString\n" +
                "              \"TSV\"\n" +
                "                ConverterCollection\n" +
                "                  to TsvStringList (walkingkooka.convert.ConverterToTsvStringList)\n" +
                "                  TEXT to TsvStringList (walkingkooka.convert.ConverterTextToCollectionListTsvStringList)\n" +
                "            Binary to TEXT (walkingkooka.convert.ConverterBinaryToString)\n" +
                "            to MultiLineText (walkingkooka.convert.ConverterToMultiLineText)\n" +
                "            to Text (walkingkooka.convert.ConverterToText)\n" +
                "            TEXT to Charset (walkingkooka.convert.ConverterTextToCharset)\n" +
                "            TEXT to Indentation (walkingkooka.convert.ConverterTextToIndentation)\n" +
                "            TEXT to LineEnding (walkingkooka.convert.ConverterTextToLineEnding)\n" +
                "            * to String (walkingkooka.convert.ConverterObjectToString)\n" +
                "      ConverterCustomToString\n" +
                "        \"json\"\n" +
                "          ConverterCollection\n" +
                "            JsonNode to type (walkingkooka.tree.json.convert.JsonNodeConverterJsonNodeTo)\n" +
                "            Json TEXT to Object (walkingkooka.tree.json.convert.JsonNodeConverterTextToObject)\n" +
                "            * to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterToJsonNode)\n" +
                "            TEXT to JsonNode (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonNode)\n" +
                "            TEXT to JsonPointer (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonPointer)\n" +
                "            TEXT to JsonSelector (walkingkooka.tree.json.convert.JsonNodeConverterTextToJsonSelector)\n" +
                "      ConverterCustomToString\n" +
                "        \"error-throwing\"\n" +
                "          throws SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorThrowing)\n"
        );
    }

    // template.........................................................................................................

    private final static TemplateValueName TEMPLATE_VALUE_NAME = TemplateValueName.with("Template123");

    @Test
    public void testTemplateConvertTemplateValueNameToTemplateValueName() {
        this.templateConvertAndCheck(
            TEMPLATE_VALUE_NAME,
            TemplateValueName.class,
            TEMPLATE_VALUE_NAME
        );
    }

    @Test
    public void testTemplateConvertStringToTemplateValueName() {
        this.templateConvertAndCheck(
            TEMPLATE_VALUE_NAME.text(),
            TemplateValueName.class,
            TEMPLATE_VALUE_NAME
        );
    }

    private <T> void templateConvertAndCheck(final Object value,
                                             final Class<T> type,
                                             final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.template(),
            value,
            type,
            TEMPLATE_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext TEMPLATE_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    // text.............................................................................................................

    @Test
    public void testTextConvertBinaryToString() {
        final JsonNode jsonNode = JsonNode.parse("{\"hello\":\"world\"}");

        this.textConvertAndCheck(
            jsonNode.binary(CHARSET),
            String.class,
            jsonNode.toString()
        );
    }

    @Test
    public void testTextConvertStringToCsvStringList() {
        this.textConvertAndCheck(
            "Apple,Banana,\"333 444\"",
            CsvStringList.class,
            CsvStringList.EMPTY.setElements(
                Lists.of(
                    "Apple",
                    "Banana",
                    "333 444"
                )
            )
        );
    }

    @Test
    public void testTextConvertStringToPipeStringList() {
        this.textConvertAndCheck(
            "Apple|Banana|\"333 444\"",
            PipeStringList.class,
            PipeStringList.EMPTY.setElements(
                Lists.of(
                    "Apple",
                    "Banana",
                    "333 444"
                )
            )
        );
    }

    @Test
    public void testTextConvertStringToSemiColonStringList() {
        this.textConvertAndCheck(
            "Semi1;Semi2;\"Semi 3 in quotes\"",
            SemiColonStringList.class,
            SemiColonStringList.EMPTY.setElements(
                Lists.of(
                    "Semi1",
                    "Semi2",
                    "Semi 3 in quotes"
                )
            )
        );
    }

    @Test
    public void testTextConvertStringToTsvStringList() {
        final TsvStringList list = TsvStringList.EMPTY.concat("abc")
            .concat("def")
            .concat("gh\t i");

        this.textConvertAndCheck(
            list.text(),
            TsvStringList.class,
            list
        );
    }

    @Test
    public void testTextConvertObjectToCharacterFails() {
        this.textConvertFails(
            Object.class,
            Character.class
        );
    }

    @Test
    public void testTextConvertObjectToCharSequenceFails() {
        this.textConvertFails(
            Object.class,
            CharSequence.class
        );
    }

    @Test
    public void testTextConvertObjectToString() {
        final Object object = new Object();

        this.textConvertAndCheck(
            object,
            String.class,
            object.toString()
        );
    }

    @Test
    public void testTextConvertCharacterToString() {
        this.textConvertAndCheck(
            'A',
            String.class,
            "A"
        );
    }

    @Test
    public void testTextConvertHasTextToString() {
        final String string = "Hello123";

        this.textConvertAndCheck(
            new HasText() {
                @Override
                public String text() {
                    return string;
                }
            },
            String.class,
            string
        );
    }

    @Test
    public void testTextConvertNullToCharacter() {
        this.textConvertAndCheck(
            null,
            Character.class,
            null
        );
    }

    @Test
    public void testTextConvertNullToCharSequence() {
        this.textConvertAndCheck(
            null,
            CharSequence.class,
            null
        );
    }

    @Test
    public void testTextConvertNullToString() {
        this.textConvertAndCheck(
            null,
            String.class,
            null
        );
    }

    @Test
    public void testTextConvertStringToCharacter() {
        final String character = "Z";

        this.textConvertAndCheck(
            character,
            Character.class,
            character.charAt(0)
        );
    }

    @Test
    public void testTextConvertStringToCharSequence() {
        final String string = "Hello";

        this.textConvertAndCheck(
            string,
            CharSequence.class,
            string
        );
    }

    @Test
    public void testTextConvertStringToString() {
        final String string = "Hello";

        this.textConvertAndCheck(
            string,
            String.class,
            string
        );
    }

    @Test
    public void testTextConvertCharSequenceToCharset() {
        final Charset charset = StandardCharsets.UTF_8;

        this.textConvertAndCheck(
            new StringBuilder(
                charset.toString()
            ),
            Charset.class,
            charset
        );
    }

    @Test
    public void testTextConvertStringToCharset() {
        final Charset charset = StandardCharsets.UTF_8;

        this.textConvertAndCheck(
            charset.toString(),
            Charset.class,
            charset
        );
    }

    @Test
    public void testTextConvertStringToCharset2() {
        final Charset charset = StandardCharsets.ISO_8859_1;

        this.textConvertAndCheck(
            charset.toString(),
            Charset.class,
            charset
        );
    }

    @Test
    public void testTextConvertSpreadsheetMetadataToMultiLineText() {
        this.textConvertAndCheck(
            SPREADSHEET_METADATA.properties(),
            MultiLineText.class,
            SPREADSHEET_METADATA.properties()
                .multiLineText(TEXT_CONVERTER_CONTEXT)
        );
    }

    private void textConvertFails(final Object value,
                                  final Class<?> type) {
        this.convertFails(
            SpreadsheetConverters.text(),
            value,
            type,
            TEXT_CONVERTER_CONTEXT
        );
    }

    private <T> void textConvertAndCheck(final Object value,
                                         final Class<T> type,
                                         final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.text(),
            value,
            type,
            TEXT_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext TEXT_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
        public <TT> Either<TT, String> convert(final Object value,
                                               final Class<TT> target) {
            return this.converter.convert(
                value,
                target,
                this
            );
        }

        private final Converter<SpreadsheetConverterContext> converter = SpreadsheetConverters.collection(
            Lists.of(
                SpreadsheetConverters.text(),
                SpreadsheetConverters.text()
            )
        );

        @Override
        public Charset charset() {
            return CHARSET;
        }

        @Override
        public LineEnding lineEnding() {
            return LINE_ENDING;
        }
    };

    // textToDate.......................................................................................................

    @Test
    public void testTextToDateConvertInvalidStringToDateFails() {
        this.convertFails(
            SpreadsheetConverters.textToDate(
                SpreadsheetPattern.parseDateParsePattern("yyyy/mm/dd")
                    .parser()
            ),
            "1999/12", // missing day
            LocalDate.class,
            this.textToDateOrDateTimeOrTimeSpreadsheetConverterContext()
        );
    }

    @Test
    public void testTextToDateConvertStringToDate() {
        this.convertAndCheck(
            SpreadsheetConverters.textToDate(
                SpreadsheetPattern.parseDateParsePattern("yyyy/mm/dd")
                    .parser()
            ),
            "1999/12/31",
            LocalDate.class,
            this.textToDateOrDateTimeOrTimeSpreadsheetConverterContext(),
            LocalDate.of(1999, 12, 31)
        );
    }

    // textToDateTime...................................................................................................

    @Test
    public void testTextToDateTimeConvertFails() {
        this.convertFails(
            SpreadsheetConverters.textToDateTime(
                SpreadsheetPattern.parseDateTimeParsePattern("yyyy/mm/dd hh:mm")
                    .parser()
            ),
            "1999/12", // missing day
            LocalDateTime.class,
            this.textToDateOrDateTimeOrTimeSpreadsheetConverterContext()
        );
    }

    @Test
    public void testTextToDateTimeConvertStringToDateTime() {
        this.convertAndCheck(
            SpreadsheetConverters.textToDateTime(
                SpreadsheetPattern.parseDateTimeParsePattern("yyyy/mm/dd hh:mm")
                    .parser()
            ),
            "1999/12/31 12:59",
            LocalDateTime.class,
            this.textToDateOrDateTimeOrTimeSpreadsheetConverterContext(),
            LocalDateTime.of(1999, 12, 31, 12, 59)
        );
    }

    // textToTime.......................................................................................................

    @Test
    public void testTextToTimeConvertInvalidStringToTimeFails() {
        this.convertFails(
            SpreadsheetConverters.textToTime(
                SpreadsheetPattern.parseTimeParsePattern("hh:mm")
                    .parser()
            ),
            "12:", // missing minutes
            LocalTime.class,
            this.textToDateOrDateTimeOrTimeSpreadsheetConverterContext()
        );
    }

    @Test
    public void testTextToTimeConvertStringToTime() {
        this.convertAndCheck(
            SpreadsheetConverters.textToTime(
                SpreadsheetPattern.parseTimeParsePattern("hh:mm")
                    .parser()
            ),
            "12:59",
            LocalTime.class,
            this.textToDateOrDateTimeOrTimeSpreadsheetConverterContext(),
            LocalTime.of(12, 59)
        );
    }

    private SpreadsheetConverterContext textToDateOrDateTimeOrTimeSpreadsheetConverterContext() {
        return SpreadsheetConverterContexts.basic(
            SpreadsheetConverterContexts.NO_METADATA,
            SpreadsheetConverterContexts.NO_VALIDATION_REFERENCE,
            SpreadsheetConverters.textToText(), // not used
            BinaryNumberConverterFunctions.fake(), // multiplier
            SpreadsheetLabelNameResolvers.fake(), // not required
            SpreadsheetMetadataLoaders.fake(),
            ColorContexts.fake(),
            StorageConverterContexts.basic(
                Converters.fake(), // not used
                HAS_USER_DIRECTORIES,
                MEDIA_TYPE_DETECTOR,
                JsonNodeConverterContexts.basic(
                    TreeConverterContexts.basic(
                        Converters.fake(), // not used
                        EXPRESSION_NUMBER_KIND,
                        BinaryNumberConverterFunctions.fake(), // multiplier
                        ConverterContexts.basic(
                            false, // canNumbersHaveGroupSeparator
                            Converters.JAVA_EPOCH_OFFSET, // dateOffset
                            ',', // valueSeparator
                            Converters.fake(),
                            BinaryNumberConverterFunctions.fake(), // multiplier
                            BINARY_TEXT_CONTEXT,
                            CurrencyLocaleContexts.fake(),
                            DATE_TIME_CONTEXT,
                            DecimalNumberContexts.fake()
                        )
                    ),
                    ENVIRONMENT_CONTEXT,
                    JsonNodeMarshallUnmarshallContexts.fake()
                )
            ),
            LOCALE_CONTEXT,
            LOGGING_CONTEXT
        );
    }

    // textToNumber.....................................................................................................

    @Test
    public void testTextToNumberConvertInvalidStringPatternToExpressionNumberFails() {
        this.convertFails(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("0.00")
                    .parser()
            ),
            "1",
            ExpressionNumber.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL)
        );
    }

    @Test
    public void testTextToNumberConvertCharSequenceToExpressionNumberBigDecimalConvert() {
        this.textToNumberConvertCharSequenceToExpressionNumberAndCheck(
            ExpressionNumberKind.BIG_DECIMAL
        );
    }

    @Test
    public void testTextToNumberConvertCharSequenceToExpressionNumberDoubleConvert() {
        this.textToNumberConvertCharSequenceToExpressionNumberAndCheck(
            ExpressionNumberKind.DOUBLE
        );
    }

    private void textToNumberConvertCharSequenceToExpressionNumberAndCheck(final ExpressionNumberKind kind) {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("0.00")
                    .parser()
            ),
            new StringBuilder("1.25"),
            ExpressionNumber.class,
            this.spreadsheetConverterContext(kind),
            kind.create(1.25)
        );
    }

    @Test
    public void testTextToNumberConvertTextToExpressionNumberBigDecimalConvert() {
        this.textToNumberConvertTextToExpressionNumberAndCheck(
            ExpressionNumberKind.BIG_DECIMAL
        );
    }

    @Test
    public void testTextToNumberConvertTextToExpressionNumberDoubleConvert() {
        this.textToNumberConvertTextToExpressionNumberAndCheck(
            ExpressionNumberKind.DOUBLE
        );
    }

    private void textToNumberConvertTextToExpressionNumberAndCheck(final ExpressionNumberKind kind) {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("0.00")
                    .parser()
            ),
            "1.25",
            ExpressionNumber.class,
            this.spreadsheetConverterContext(kind),
            kind.create(1.25)
        );
    }

    // textToNumber.....................................................................................................

    @Test
    public void testTextToNumberConvertWithStringToByte() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000")
                    .parser()
            ),
            "123",
            Byte.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            (byte) 123
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToShort() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000")
                    .parser()
            ),
            "123",
            Short.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            (short) 123
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToInteger() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000")
                    .parser()
            ),
            "123",
            Integer.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            123
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToLong() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000")
                    .parser()
            ),
            "123",
            Long.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            123L
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToFloat() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000.0")
                    .parser()
            ),
            "123.5",
            Float.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            123.5f
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToDouble() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000.0")
                    .parser()
            ),
            "123.5",
            Double.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            123.5
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToBigInteger() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000")
                    .parser()
            ),
            "123",
            BigInteger.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            BigInteger.valueOf(123)
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToBigDecimal() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000.0")
                    .parser()
            ),
            "123.5",
            BigDecimal.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            BigDecimal.valueOf(123.5)
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToNumber() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000.0")
                    .parser()
            ),
            "123.5",
            Number.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            EXPRESSION_NUMBER_KIND.create(123.5)
        );
    }

    @Test
    public void testTextToNumberConvertWithStringToExpressionNumber() {
        this.convertAndCheck(
            SpreadsheetConverters.textToNumber(
                SpreadsheetPattern.parseNumberParsePattern("000.0")
                    .parser()
            ),
            "123.5",
            ExpressionNumber.class,
            this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL),
            EXPRESSION_NUMBER_KIND.create(123.5)
        );
    }

    @Test
    public void testTextPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.text(),
            "ConverterCustomToString\n" +
                "  \"TEXT\"\n" +
                "    ConverterCollection\n" +
                "      ConverterCustomToString\n" +
                "        \"CSV\"\n" +
                "          ConverterCollection\n" +
                "            to CsvStringList (walkingkooka.convert.ConverterToCsvStringList)\n" +
                "            TEXT to CsvStringList (walkingkooka.convert.ConverterTextToCollectionListCsvStringList)\n" +
                "      ConverterCustomToString\n" +
                "        \"PIPE STRING LIST\"\n" +
                "          ConverterCollection\n" +
                "            to PipeStringList (walkingkooka.convert.ConverterToPipeStringList)\n" +
                "            TEXT to PipeStringList (walkingkooka.convert.ConverterTextToCollectionListPipeStringList)\n" +
                "      ConverterCustomToString\n" +
                "        \"SEMI-COLON STRING LIST\"\n" +
                "          ConverterCollection\n" +
                "            to SemiColonStringList (walkingkooka.convert.ConverterToSemiColonStringList)\n" +
                "            TEXT to SemiColonStringList (walkingkooka.convert.ConverterTextToCollectionListSemiColonStringList)\n" +
                "      ConverterCustomToString\n" +
                "        \"TSV\"\n" +
                "          ConverterCollection\n" +
                "            to TsvStringList (walkingkooka.convert.ConverterToTsvStringList)\n" +
                "            TEXT to TsvStringList (walkingkooka.convert.ConverterTextToCollectionListTsvStringList)\n" +
                "      Binary to TEXT (walkingkooka.convert.ConverterBinaryToString)\n" +
                "      to MultiLineText (walkingkooka.convert.ConverterToMultiLineText)\n" +
                "      to Text (walkingkooka.convert.ConverterToText)\n" +
                "      TEXT to Charset (walkingkooka.convert.ConverterTextToCharset)\n" +
                "      TEXT to Indentation (walkingkooka.convert.ConverterTextToIndentation)\n" +
                "      TEXT to LineEnding (walkingkooka.convert.ConverterTextToLineEnding)\n" +
                "      * to String (walkingkooka.convert.ConverterObjectToString)\n"
        );
    }

    // textNode.........................................................................................................

    private final static String TEXT = "Hello World 123!";

    @Test
    public void testTextNodeConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.textNode(),
            Color.BLACK.value(),
            Color.class,
            TEXT_NODE_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testTextNodeConvertStringToSpreadsheetText() {
        this.textNodeConvertAndCheck(
            TEXT,
            SpreadsheetText.EMPTY.setText(TEXT)
        );
    }

    @Test
    public void testTextNodeConvertStringToTextNode() {
        this.textNodeConvertAndCheck(
            TEXT,
            TextNode.text(TEXT)
        );
    }

    @Test
    public void testTextNodeConvertSpreadsheetCellToTextNode() {
        final TextNode textNode = TextNode.text(TEXT)
            .setTextStyle(STYLE);

        this.textNodeConvertAndCheck(
            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                .setOutput(
                    Optional.of(textNode)
                ),
            textNode
        );
    }

    @Test
    public void testTextNodeConvertUrlToTextNode() {
        final Url url = Url.parseAbsolute("https://www.google.com");

        this.textNodeConvertAndCheck(
            url,
            TextNode.class,
            TextNode.text(url.value())
        );
    }

    @Test
    public void testTextNodeConvertUrlToHyperlink() {
        final Url url = Url.parseAbsolute("https://www.google.com");

        this.textNodeConvertAndCheck(
            url,
            TextNode.hyperlink(url)
        );
    }

    @Test
    public void testTextNodeConvertUrlToImage() {
        final Url url = Url.parseAbsolute("https://www.google.com");

        this.textNodeConvertAndCheck(
            url,
            Image.class,
            TextNode.image(url)
        );
    }

    private void textNodeConvertAndCheck(final Object value,
                                         final Object expected) {
        this.textNodeConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void textNodeConvertAndCheck(final Object value,
                                             final Class<T> type,
                                             final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.textNode(),
            value,
            type,
            TEXT_NODE_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext TEXT_NODE_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    @Test
    public void testTextNodePrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.textNode(),
            "ConverterCustomToString\n" +
                "  \"TEXTNODE\"\n" +
                "    ConverterCollection\n" +
                "      to TextNode (walkingkooka.tree.text.convert.TreeTextConverterToTextNode)\n" +
                "      Url to Hyperlink (walkingkooka.tree.text.convert.TreeTextConverterUrlToHyperlink)\n" +
                "      Url to Image (walkingkooka.tree.text.convert.TreeTextConverterUrlToImage)\n" +
                "      TEXT to Flag (walkingkooka.tree.text.convert.TreeTextConverterTextToFlag)\n" +
                "      TEXT to SpreadsheetText (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetText)\n" +
                "      TEXT to TextNode (walkingkooka.tree.text.convert.TreeTextConverterTextToTextNode)\n"
        );
    }

    // tsv..............................................................................................................

    @Test
    public void testTsvConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.tsv(),
            Color.BLACK.value(),
            Color.class,
            TSV_CONVERTER_CONTEXT
        );
    }

    final TsvStringList TSV_STRING_LIST = TsvStringList.parse("a\tb\tc");

    @Test
    public void testTsvConvertStringToTsvStringList() {
        this.tsvConvertAndCheck(
            TSV_STRING_LIST.text(),
            TSV_STRING_LIST
        );
    }

    @Test
    public void testTsvConvertTsvStringListToTsvStringList() {
        this.tsvConvertAndCheck(
            TSV_STRING_LIST.text(),
            TSV_STRING_LIST
        );
    }

    private void tsvConvertAndCheck(final Object value,
                                    final TsvStringList expected) {
        this.convertAndCheck(
            SpreadsheetConverters.tsv(),
            value,
            TsvStringList.class,
            TSV_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext TSV_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    @Test
    public void testTsvPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.tsv(),
            "ConverterCustomToString\n" +
                "  \"TSV\"\n" +
                "    ConverterCollection\n" +
                "      to TsvStringList (walkingkooka.convert.ConverterToTsvStringList)\n" +
                "      TEXT to TsvStringList (walkingkooka.convert.ConverterTextToCollectionListTsvStringList)\n"
        );
    }
    
    // url..............................................................................................................

    private final static AbsoluteUrl URL = Url.parseAbsolute("https://www.example.com/123");

    @Test
    public void testUrlConvertUrlToString() {
        final String url = "https://www.example.com";
        final SpreadsheetConverterContext context = this.spreadsheetConverterContext(ExpressionNumberKind.BIG_DECIMAL);

        this.convertAndCheck(
            context.converter(),
            Url.parseAbsolute(url),
            String.class,
            context,
            url
        );
    }

    @Test
    public void testUrlConvertStringToColorFails() {
        this.convertFails(
            SpreadsheetConverters.url(),
            Color.BLACK.value(),
            Color.class,
            URL_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testUrlConvertHasTextUrlToUrl() {
        this.urlConvertAndCheck(
            URL,
            URL
        );
    }

    @Test
    public void testUrlConvertStringToUrl() {
        this.urlConvertAndCheck(
            URL.text(),
            URL
        );
    }

    @Test
    public void testUrlConvertStringToHyperlink() {
        this.urlConvertAndCheck(
            URL,
            TextNode.hyperlink(URL)
        );
    }

    @Test
    public void testUrlConvertStringToImage() {
        this.urlConvertAndCheck(
            URL,
            TextNode.image(URL)
        );
    }

    @Test
    public void testUrlPrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.url(),
            "ConverterCustomToString\n" +
                "  \"URL\"\n" +
                "    ConverterCollection\n" +
                "      TEXT to Url (walkingkooka.net.convert.NetConverterTextToUrl)\n" +
                "      Url to Hyperlink (walkingkooka.tree.text.convert.TreeTextConverterUrlToHyperlink)\n" +
                "      Url to Image (walkingkooka.tree.text.convert.TreeTextConverterUrlToImage)\n"
        );
    }

    private void urlConvertAndCheck(final Object value,
                                    final Object expected) {
        this.urlConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void urlConvertAndCheck(final Object value,
                                        final Class<T> type,
                                        final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.url(),
            value,
            type,
            URL_CONVERTER_CONTEXT,
            expected
        );
    }

    private final static SpreadsheetConverterContext URL_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text()
            )
        );
    };

    private SpreadsheetConverterContext spreadsheetConverterContext(final ExpressionNumberKind kind) {
        return SpreadsheetConverterContexts.basic(
            SpreadsheetConverterContexts.NO_METADATA,
            SpreadsheetConverterContexts.NO_VALIDATION_REFERENCE,
            SpreadsheetConverters.textToText(), // not used
            BinaryNumberConverterFunctions.fake(), // multiplier
            SpreadsheetLabelNameResolvers.fake(), // not required
            SpreadsheetMetadataLoaders.fake(),
            ColorContexts.fake(),
            StorageConverterContexts.basic(
                Converters.fake(), // not used
                HasUserDirectorieses.fake(),
                MEDIA_TYPE_DETECTOR,
                JsonNodeConverterContexts.basic(
                    TreeConverterContexts.basic(
                        Converters.fake(), // not used
                        kind,
                        BinaryNumberConverterFunctions.fake(), // multiplier
                        ConverterContexts.basic(
                            false, // canNumbersHaveGroupSeparator
                            Converters.JAVA_EPOCH_OFFSET, // dateOffset
                            ',', // valueSeparator
                            Converters.fake(),
                            BinaryNumberConverterFunctions.fake(), // multiplier
                            BINARY_TEXT_CONTEXT,
                            CurrencyLocaleContexts.fake(),
                            DateTimeContexts.fake(), // unused only doing numbers
                            DecimalNumberContexts.american(MathContext.DECIMAL32)
                        )
                    ),
                    ENVIRONMENT_CONTEXT,
                    JsonNodeMarshallUnmarshallContexts.fake()
                )
            ),
            LocaleContexts.fake(),
            LOGGING_CONTEXT
        );
    }

    // value...........................................................................................................

    @Test
    public void testValueConvertSpreadsheetErrorToNumber() {
        final SpreadsheetError spreadsheetError = SpreadsheetError.selectionNotFound(SpreadsheetSelection.A1);

        this.valueConvertAndCheck(
            spreadsheetError,
            ExpressionNumber.class,
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testValueConvertNullToNumber() {
        this.valueConvertAndCheck(
            null,
            Number.class,
            EXPRESSION_NUMBER_KIND.zero()
        );
    }

    @Test
    public void testValueConvertBinaryToStringFails() {
        this.valueConvertFails(
            JsonNode.array()
                .binary(CHARSET),
            String.class
        );
    }

    @Test
    public void testValueConvertByteToStringFails() {
        final Byte byteValue = 123;

        this.valueConvertFails(
            byteValue,
            String.class
        );
    }

    @Test
    public void testValueConvertDateToStringFails() {
        this.valueConvertFails(
            LocalDate.of(
                1999,
                12,
                31
            ),
            String.class
        );
    }

    @Test
    public void testValueConvertDateTimeToStringFails() {
        this.valueConvertFails(
            LocalDateTime.of(
                1999,
                12,
                31,
                12,
                58,
                59
            ),
            String.class
        );
    }

    @Test
    public void testValueConvertExpressionNumberBigDecimalToStringFails() {
        this.valueConvertFails(
            ExpressionNumberKind.BIG_DECIMAL.create(123),
            String.class
        );
    }

    @Test
    public void testValueConvertExpressionNumberDoubleToStringFails() {
        this.valueConvertFails(
            ExpressionNumberKind.DOUBLE.create(123),
            String.class
        );
    }

    @Test
    public void testValueConvertIntegerToStringFails() {
        this.valueConvertFails(
            123,
            String.class
        );
    }

    @Test
    public void testValueConvertJsonObjectToMultiValueTextFails() {
        this.valueConvertFails(
            JsonNode.parse("{\"Hello\": \"World\" }"),
            MultiLineText.class
        );
    }

    @Test
    public void testValueConvertLongToStringFails() {
        this.valueConvertFails(
            456L,
            String.class
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellReferenceToSpreadsheetCellReference() {
        this.valueConvertAndCheck(
            SpreadsheetSelection.A1,
            SpreadsheetSelection.A1
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellReferenceToSpreadsheetCellRangeReference() {
        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;

        this.valueConvertAndCheck(
            cell,
            cell.toRange()
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellReferenceToSpreadsheetColumnReference() {
        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;

        this.valueConvertAndCheck(
            cell,
            cell.toColumn()
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellReferenceToSpreadsheetRowReference() {
        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;

        this.valueConvertAndCheck(
            cell,
            cell.toRow()
        );
    }

    @Test
    public void testValueConvertSpreadsheetErrorToSpreadsheetError() {
        final SpreadsheetError error = SpreadsheetErrorKind.DIV0.setMessage("Divide by zero is not allowed 123");

        this.valueConvertAndCheck(
            error,
            SpreadsheetError.class,
            error
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetSelectionFails() {
        this.convertFails(
            SpreadsheetConverters.value(),
            SpreadsheetSelection.A1.text(),
            SpreadsheetSelection.class,
            SPREADSHEET_VALUE_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetCellReference() {
        this.valueConvertAndCheck(
            SpreadsheetSelection.A1.text(),
            SpreadsheetSelection.A1
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetCellRangeReference() {
        this.valueConvertAndCheck(
            SpreadsheetSelection.A1.text(),
            SpreadsheetSelection.A1.toRange()
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetCellRangeReferenceWithColumn() {
        this.valueConvertAndCheck(
            SpreadsheetSelection.parseColumn("B"),
            SpreadsheetSelection.parseColumnRange("B")
                .setRowRange(SpreadsheetSelection.ALL_ROWS)
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetCellRangeReferenceWithRow() {
        this.valueConvertAndCheck(
            SpreadsheetSelection.parseRow("3"),
            SpreadsheetSelection.parseRowRange("3")
                .setColumnRange(SpreadsheetSelection.ALL_COLUMNS)
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetColumnReference() {
        final SpreadsheetColumnReference column = SpreadsheetSelection.parseColumn("B");

        this.valueConvertAndCheck(
            column.toString(),
            column
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetColumnRangeReference() {
        final SpreadsheetColumnRangeReference column = SpreadsheetSelection.parseColumnRange("C:D");

        this.valueConvertAndCheck(
            column.toString(),
            column
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetLabelName() {
        final SpreadsheetLabelName label = SpreadsheetSelection.labelName("Label123");

        this.valueConvertAndCheck(
            label.toString(),
            label
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetLabelNameWithRowFails() {
        this.convertFails(
            SpreadsheetConverters.value(),
            "2",
            SpreadsheetLabelName.class,
            SPREADSHEET_VALUE_CONVERTER_CONTEXT
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetRowReference() {
        final SpreadsheetRowReference row = SpreadsheetSelection.parseRow("5");

        this.valueConvertAndCheck(
            row.toString(),
            row
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetRowRangeReference() {
        final SpreadsheetRowRangeReference row = SpreadsheetSelection.parseRowRange("6:77");

        this.valueConvertAndCheck(
            row.toString(),
            row
        );
    }

    @Test
    public void testValueConvertStringToSpreadsheetError() {
        final SpreadsheetError error = SpreadsheetErrorKind.VALUE.setMessage("Value error 123");

        this.valueConvertAndCheck(
            error.toString(),
            error
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellReferenceToString() {
        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;

        this.valueConvertAndCheck(
            cell,
            "A1"
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellReferenceToString2() {
        final SpreadsheetCellReference cell = SpreadsheetSelection.A1.toAbsolute();

        this.valueConvertAndCheck(
            cell,
            "$A$1"
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellRangeReferenceToString() {
        final String text = "B2:C3";

        this.valueConvertAndCheck(
            SpreadsheetSelection.parseCellRange(text),
            text
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellToSpreadsheetSelection() {
        final SpreadsheetCellReference cell = SpreadsheetSelection.A1;
        final SpreadsheetCell spreadsheetCell = cell.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1+2")
        );

        this.valueConvertAndCheck(
            spreadsheetCell,
            cell
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellToSpreadsheetCellSet() {
        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1+2")
        );

        this.valueConvertAndCheck(
            cell,
            SpreadsheetCellSet.class,
            SpreadsheetCellSet.EMPTY.concat(cell)
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellToSpreadsheetCellReference() {
        final SpreadsheetCell cell = SpreadsheetSelection.A1.setFormula(
            SpreadsheetFormula.EMPTY.setText("=1+2")
        );

        this.valueConvertAndCheck(
            cell,
            SpreadsheetCellReference.class,
            cell.reference()
        );
    }

    @Test
    public void testValueConvertSpreadsheetCellToValueType() {
        this.valueConvertAndCheck(
            SpreadsheetSelection.A1.setFormula(
                SpreadsheetFormula.EMPTY.setValueType(OPTIONAL_VALUE_TYPE)
            ),
            VALUE_TYPE
        );
    }

    @Test
    public void testValueType() {
        final ValueType type = SpreadsheetValueType.NUMBER;

        this.valueConvertAndCheck(
            type.toString(),
            type
        );
    }

    @Test
    public void testValueConvertStringToZoneOffsetFails() {
        this.valueConvertFails(
            ZoneOffset.of("+11"),
            String.class
        );
    }

    @Test
    public void testValueConvertListOfBooleanToBooleanList() {
        final List<Boolean> booleans = Lists.of(
            true,
            false,
            true,
            null
        );

        this.valueConvertAndCheck(
            booleans,
            BooleanList.EMPTY.setElements(booleans)
        );
    }

    @Test
    public void testValueConvertListOfStringsToCsvStringList() {
        final List<String> strings = Lists.of(
            "Apple",
            "Banana",
            "333"
        );

        this.valueConvertAndCheck(
            strings,
            CsvStringList.EMPTY.setElements(strings)
        );
    }

    @Test
    public void testValueConvertListOfDateToLocalDateList() {
        final List<LocalDate> dates = Lists.of(
            LocalDate.of(
                1999,
                12,
                31
            ),
            LocalDate.of(
                2000,
                2,
                2
            ),
            null
        );

        this.valueConvertAndCheck(
            dates,
            LocalDateList.EMPTY.setElements(dates)
        );
    }

    @Test
    public void testValueConvertListOfDateTimeToLocalDateTimeList() {
        final List<LocalDateTime> datesTimes = Lists.of(
            LocalDateTime.of(
                1999,
                12,
                31,
                12,
                0,
                0
            ),
            LocalDateTime.of(
                2000,
                2,
                2,
                2,
                22,
                22
            ),
            null
        );

        this.valueConvertAndCheck(
            datesTimes,
            LocalDateTimeList.EMPTY.setElements(datesTimes)
        );
    }

    @Test
    public void testValueConvertListOfTimeToLocalTimeList() {
        final List<LocalTime> times = Lists.of(
            LocalTime.of(
                12,
                58,
                59
            ),
            LocalTime.of(
                2,
                22,
                22
            ),
            null
        );

        this.valueConvertAndCheck(
            times,
            LocalTimeList.EMPTY.setElements(times)
        );
    }

    @Test
    public void testValueConvertListOfNumbersToNumberList() {
        final List<Number> numbers = Lists.of(
            EXPRESSION_NUMBER_KIND.create(1),
            EXPRESSION_NUMBER_KIND.create(22),
            EXPRESSION_NUMBER_KIND.create(333.5),
            null
        );

        this.valueConvertAndCheck(
            numbers,
            NumberList.EMPTY.setElements(numbers)
        );
    }

    @Test
    public void testValueConvertListOfStringsToStringList() {
        final List<String> strings = Lists.of(
            "Apple",
            "Banana",
            null
        );

        this.valueConvertAndCheck(
            strings,
            StringList.EMPTY.setElements(strings)
        );
    }

    @Test
    public void testValueConvertStringToBooleanList() {
        this.valueConvertAndCheck(
            "TRUE, FALSE, true",
            BooleanList.EMPTY.setElements(
                Lists.of(
                    true,
                    false,
                    true
                )
            )
        );
    }

    @Test
    public void testValueConvertStringToCsvStringFails() {
        this.valueConvertFails(
            "Apple,Banana,\"333 444\"",
            CsvStringList.class
        );
    }

    @Test
    public void testValueConvertStringToLocalDateList() {
        this.valueConvertAndCheck(
            "1999/12/31, 2000/2/2",
            LocalDateList.EMPTY.setElements(
                Lists.of(
                    LocalDate.of(
                        1999,
                        12,
                        31
                    ),
                    LocalDate.of(
                        2000,
                        2,
                        2
                    )
                )
            )
        );
    }

    @Test
    public void testValueConvertStringToLocalDateTimeList() {
        this.valueConvertAndCheck(
            "1999/12/31 12:0:0, 2000/2/2 2:22:22",
            LocalDateTimeList.EMPTY.setElements(
                Lists.of(
                    LocalDateTime.of(
                        1999,
                        12,
                        31,
                        12,
                        0,
                        0
                    ),
                    LocalDateTime.of(
                        2000,
                        2,
                        2,
                        2,
                        22,
                        22
                    )
                )
            )
        );
    }

    @Test
    public void testValueConvertStringToLocalTimeList() {
        this.valueConvertAndCheck(
            "12:58:59,2:22:22",
            LocalTimeList.EMPTY.setElements(
                Lists.of(
                    LocalTime.of(
                        12,
                        58,
                        59
                    ),
                    LocalTime.of(
                        2,
                        22,
                        22
                    )
                )
            )
        );
    }

    @Test
    public void testValueConvertStringToNumberList() {
        this.valueConvertAndCheck(
            "1,22,333.5",
            NumberList.EMPTY.setElements(
                Lists.of(
                    EXPRESSION_NUMBER_KIND.create(1),
                    EXPRESSION_NUMBER_KIND.create(22),
                    EXPRESSION_NUMBER_KIND.create(333.5)
                )
            )
        );
    }

    @Test
    public void testValueConvertStringToStringList() {
        this.valueConvertAndCheck(
            "Apple, Banana, Carrot ",
            StringList.EMPTY.setElements(
                Lists.of(
                    "Apple",
                    "Banana",
                    "Carrot"
                )
            )
        );
    }

    @Test
    public void testValueConvertStorageBinaryToStringFails() {
        final JsonNode jsonNode = JsonNode.parse("{\"hello\":\"world\"}");

        final StorageBinary storageBinary = StorageBinary.with(
            StoragePath.parse("/storage1/file2.txt"),
            jsonNode.binary(CHARSET)
        );

        this.valueConvertFails(
            storageBinary,
            String.class
        );
    }

    @Test
    public void testValueConvertTimeFails() {
        this.valueConvertFails(
            LocalTime.of(
                12,
                58,
                59
            ),
            String.class
        );
    }

    private void valueConvertAndCheck(final Object value,
                                      final Object expected) {
        this.valueConvertAndCheck(
            value,
            expected.getClass(),
            Cast.to(expected)
        );
    }

    private <T> void valueConvertAndCheck(final Object value,
                                          final Class<T> type,
                                          final T expected) {
        this.convertAndCheck(
            SpreadsheetConverters.value(),
            value,
            type,
            SPREADSHEET_VALUE_CONVERTER_CONTEXT,
            expected
        );
    }

    private void valueConvertFails(final Object value,
                                   final Class<?> type) {
        this.convertFails(
            SpreadsheetConverters.value(),
            value,
            type,
            SPREADSHEET_VALUE_CONVERTER_CONTEXT
        );
    }

    private final static SpreadsheetConverterContext SPREADSHEET_VALUE_CONVERTER_CONTEXT = new FakeSpreadsheetConverterContext() {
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
                SpreadsheetConverters.simple(),
                SpreadsheetConverters.text(),
                SpreadsheetConverters.numberToNumber(),
                SpreadsheetConverters.toBoolean(),
                SpreadsheetConverters.textToNumber(
                    SpreadsheetPattern.parseNumberParsePattern("#.##;#")
                        .parser()
                ),
                SpreadsheetConverters.textToDate(
                    SpreadsheetPattern.parseDateParsePattern("yyyy/mm/dd")
                        .parser()
                ),
                SpreadsheetConverters.textToDateTime(
                    SpreadsheetPattern.parseDateTimeParsePattern("yyyy/mm/dd hh:mm:ss")
                        .parser()
                ),
                SpreadsheetConverters.textToTime(
                    SpreadsheetPattern.parseTimeParsePattern("hh:mm:ss")
                        .parser()
                )
            )
        );

        @Override
        public ExpressionNumberKind expressionNumberKind() {
            return EXPRESSION_NUMBER_KIND;
        }

        @Override
        public boolean canNumbersHaveGroupSeparator() {
            return false;
        }

        @Override
        public Charset charset() {
            return CHARSET;
        }

        @Override
        public char valueSeparator() {
            return ',';
        }

        @Override
        public String currencySymbol() {
            return DECIMAL_NUMBER_CONTEXT.currencySymbol();
        }

        @Override
        public char decimalSeparator() {
            return DECIMAL_NUMBER_CONTEXT.decimalSeparator();
        }

        @Override
        public String exponentSymbol() {
            return DECIMAL_NUMBER_CONTEXT.exponentSymbol();
        }

        @Override
        public char groupSeparator() {
            return DECIMAL_NUMBER_CONTEXT.groupSeparator();
        }

        @Override
        public String infinitySymbol() {
            return DECIMAL_NUMBER_CONTEXT.infinitySymbol();
        }

        @Override
        public char monetaryDecimalSeparator() {
            return DECIMAL_NUMBER_CONTEXT.monetaryDecimalSeparator();
        }

        @Override
        public String nanSymbol() {
            return DECIMAL_NUMBER_CONTEXT.nanSymbol();
        }

        @Override
        public char negativeSign() {
            return DECIMAL_NUMBER_CONTEXT.negativeSign();
        }

        @Override
        public char percentSymbol() {
            return DECIMAL_NUMBER_CONTEXT.percentSymbol();
        }

        @Override
        public char permillSymbol() {
            return DECIMAL_NUMBER_CONTEXT.permillSymbol();
        }

        @Override
        public char positiveSign() {
            return DECIMAL_NUMBER_CONTEXT.positiveSign();
        }

        @Override
        public char zeroDigit() {
            return DECIMAL_NUMBER_CONTEXT.zeroDigit();
        }

        @Override
        public DecimalNumberSymbols decimalNumberSymbols() {
            return DECIMAL_NUMBER_CONTEXT.decimalNumberSymbols();
        }

        @Override
        public Locale locale() {
            return DECIMAL_NUMBER_CONTEXT.locale();
        }

        @Override
        public MathContext mathContext() {
            return DECIMAL_NUMBER_CONTEXT.mathContext();
        }

        @Override
        public List<String> ampms() {
            return DATE_TIME_CONTEXT.ampms();
        }

        @Override
        public String ampm(final int hourOfDay) {
            return DATE_TIME_CONTEXT.ampm(hourOfDay);
        }

        @Override
        public int defaultYear() {
            return DATE_TIME_CONTEXT.defaultYear();
        }

        @Override
        public List<String> monthNames() {
            return DATE_TIME_CONTEXT.ampms();
        }

        @Override
        public String monthName(final int month) {
            return DATE_TIME_CONTEXT.monthName(month);
        }

        @Override
        public List<String> monthNameAbbreviations() {
            return DATE_TIME_CONTEXT.monthNameAbbreviations();
        }

        @Override
        public String monthNameAbbreviation(final int month) {
            return DATE_TIME_CONTEXT.monthNameAbbreviation(month);
        }

        @Override
        public int twoDigitYear() {
            return DATE_TIME_CONTEXT.twoDigitYear();
        }

        @Override
        public List<String> weekDayNames() {
            return DATE_TIME_CONTEXT.weekDayNames();
        }

        @Override
        public String weekDayName(final int day) {
            return DATE_TIME_CONTEXT.weekDayName(day);
        }

        @Override
        public List<String> weekDayNameAbbreviations() {
            return DATE_TIME_CONTEXT.weekDayNameAbbreviations();
        }

        @Override
        public String weekDayNameAbbreviation(final int day) {
            return DATE_TIME_CONTEXT.weekDayNameAbbreviation(day);
        }

        @Override
        public DateTimeSymbols dateTimeSymbols() {
            return DATE_TIME_CONTEXT.dateTimeSymbols();
        }

        @Override
        public long dateOffset() {
            return Converters.EXCEL_1900_DATE_SYSTEM_OFFSET;
        }

        @Override
        public Indentation indentation() {
            return INDENTATION;
        }

        @Override
        public LineEnding lineEnding() {
            return LINE_ENDING;
        }
    };

    @Test
    public void testValuePrintTree() {
        this.treePrintAndCheck(
            SpreadsheetConverters.value(),
            "ConverterCustomToString\n" +
                "  \"VALUE\"\n" +
                "    ConverterCollection\n" +
                "      SpreadsheetError to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToNumber)\n" +
                "      null to Number (walkingkooka.spreadsheet.convert.SpreadsheetConverterNullToNumber)\n" +
                "      ConverterCustomToString\n" +
                "        \"SPREADSHEET SELECTION\"\n" +
                "          ConverterCollection\n" +
                "            HasSpreadsheetReference (walkingkooka.spreadsheet.convert.SpreadsheetConverterToSpreadsheetSelection)\n" +
                "            SELECTION to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToSpreadsheetSelection)\n" +
                "            SELECTION to TEXT (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetSelectionToText)\n" +
                "            TEXT to SELECTION (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetSelection)\n" +
                "      SpreadsheetError to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetErrorToSpreadsheetError)\n" +
                "      TEXT to SpreadsheetError (walkingkooka.spreadsheet.convert.SpreadsheetConverterTextToSpreadsheetError)\n" +
                "      to ValueType (walkingkooka.validation.convert.ValidationConverterToValueType)\n" +
                "      TEXT to ValueType (walkingkooka.validation.convert.ValidationConverterTextToValueType)\n" +
                "      TEXT to ZoneOffset (walkingkooka.convert.ConverterTextToZoneOffset)\n" +
                "      SpreadsheetCellSet (walkingkooka.spreadsheet.convert.SpreadsheetConverterSpreadsheetCellSet)\n" +
                "      Collection to List (walkingkooka.convert.ConverterCollectionToList)\n" +
                "      TEXT to BooleanList (walkingkooka.convert.ConverterTextToCollectionListBooleanList)\n" +
                "      TEXT to LocalDateList (walkingkooka.convert.ConverterTextToCollectionListLocalDateList)\n" +
                "      TEXT to LocalDateTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalDateTimeList)\n" +
                "      TEXT to NumberList (walkingkooka.convert.ConverterTextToCollectionListNumberList)\n" +
                "      TEXT to LocalTimeList (walkingkooka.convert.ConverterTextToCollectionListLocalTimeList)\n" +
                "      TEXT to StringList (walkingkooka.convert.ConverterTextToCollectionListStringList)\n"
        );
    }

    private void treePrintAndCheck(final Converter<?> converter,
                                   final String expected) {
        this.treePrintAndCheck(
            (TreePrintable) converter,
            expected
        );
    }

    // PublicStaticHelperTesting........................................................................................

    @Test
    public void testPublicStaticMethodsWithoutMathContextParameter() {
        this.publicStaticMethodParametersTypeCheck(MathContext.class);
    }

    @Override
    public Class<SpreadsheetConverters> type() {
        return SpreadsheetConverters.class;
    }

    @Override
    public boolean canHavePublicTypes(final Method method) {
        return false;
    }
}
