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

import walkingkooka.Cast;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.set.Sets;
import walkingkooka.convert.Converter;
import walkingkooka.convert.ConverterContext;
import walkingkooka.convert.provider.ConverterInfo;
import walkingkooka.convert.provider.ConverterInfoSet;
import walkingkooka.convert.provider.ConverterName;
import walkingkooka.convert.provider.ConverterProvider;
import walkingkooka.convert.provider.ConverterSelector;
import walkingkooka.net.AbsoluteUrl;
import walkingkooka.net.Url;
import walkingkooka.net.UrlPath;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.spreadsheet.convert.SpreadsheetConverterContext;
import walkingkooka.spreadsheet.convert.SpreadsheetConverters;
import walkingkooka.text.CharSequences;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.TreePrintable;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * A {@link ConverterProvider} for {@link Converter} in {@link SpreadsheetConverters}.
 */
final class SpreadsheetConvertersConverterProvider implements ConverterProvider,
    TreePrintable {

    // This constant is here to avoid NullPointerExceptions by #converterInfo during a static initializer
    final static AbsoluteUrl BASE_URL = Url.parseAbsolute(
        "https://github.com/mP1/walkingkooka-spreadsheet/" + Converter.class.getSimpleName()
    );

    /**
     * Factory
     */
    static SpreadsheetConvertersConverterProvider with(final Function<ProviderContext, Converter<SpreadsheetConverterContext>> dateTime) {
        return new SpreadsheetConvertersConverterProvider(
            Objects.requireNonNull(dateTime, "dateTime")
        );
    }

    private SpreadsheetConvertersConverterProvider(final Function<ProviderContext, Converter<SpreadsheetConverterContext>> dateTime) {
        super();
        this.dateTime = dateTime;
    }

    @Override
    public <C extends ConverterContext> Converter<C> converter(final ConverterSelector selector,
                                                               final ProviderContext context) {
        Objects.requireNonNull(selector, "selector");

        return selector.evaluateValueText(
            this,
            context
        );
    }

    @Override
    public <C extends ConverterContext> Converter<C> converter(final ConverterName name,
                                                               final List<?> values,
                                                               final ProviderContext context) {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(values, "values");
        Objects.requireNonNull(context, "context");

        Converter<?> converter;

        final List<?> copy = Lists.immutable(values);

        final String nameString = name.value();
        switch (nameString) {
            case BINARY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.binary();
                break;
            case BINARY_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.binaryToText();
                break;
            case BOOLEAN_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.booleans();
                break;
            case BOOLEAN_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.booleanToText();
                break;
            case COLLECTION_STRING:
                converter = SpreadsheetConverters.collection(
                    values.stream()
                        .map(c -> (Converter<C>) c)
                        .collect(Collectors.toList())
                );
                break;
            case COLLECTION_TO_LIST_STRING:
                converter = SpreadsheetConverters.collectionToList();
                break;
            case COLLECTION_TO_STRING:
                converter = SpreadsheetConverters.collectionTo();
                break;
            case COLOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.color();
                break;
            case COLOR_TO_NUMBER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.colorToNumber();
                break;
            case CSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.csv();
                break;
            case CURRENCY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.currency();
                break;
            case CURRENCY_CODE_TO_CURRENCY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.currencyCodeToCurrency();
                break;
            case CURRENCY_VALUE_TO_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.currencyValueTo();
                break;
            case CURRENCY_VALUE_TO_NUMBER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.currencyValueToNumber();
                break;
            case DATE_TIME_STRING:
                this.noParameterCheck(copy);

                converter = this.dateTime.apply(context);
                break;
            case DATE_TIME_SYMBOLS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.dateTimeSymbols();
                break;
            case DECIMAL_NUMBER_SYMBOLS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.decimalNumberSymbols();
                break;
            case ENVIRONMENT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.environment();
                break;
            case ENVIRONMENT_TO_BINARY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.environmentToBinary();
                break;
            case ENVIRONMENT_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.environmentToText();
                break;
            case ERROR_TO_ERROR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.errorToError();
                break;
            case ERROR_THROWING_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.errorThrowing();
                break;
            case ERROR_TO_NUMBER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.errorToNumber();
                break;
            case EXPRESSION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.expression();
                break;
            case FORMAT_PATTERN_TO_STRING_STRING:
                this.parameterCountCheck(
                    copy,
                    1
                );

                converter = SpreadsheetConverters.formatPatternToString(
                    copy.get(0).toString()
                );
                break;
            case FORM_AND_VALIDATION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.formAndValidation();
                break;
            case JSON_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.json();
                break;
            case JSON_NODE_TO_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.jsonNodeTo();
                break;
            case LOCALE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.locale();
                break;
            case LOCALE_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.locale();
                break;
            case LOGGING_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.logging();
                break;
            case NET_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.net();
                break;
            case NEVER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.never();
                break;
            case NUMBER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.number();
                break;
            case NUMBER_TO_COLOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.numberToColor();
                break;
            case NUMBER_TO_CURRENCY_VALUE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.numberToCurrencyValue();
                break;
            case NUMBER_TO_NUMBER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.numberToNumber();
                break;
            case NUMBER_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.numberToText();
                break;
            case NULL_TO_NUMBER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.nullToNumber();
                break;
            case OBJECT_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.objectToText();
                break;
            case OPTIONAL_TO_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.optionalTo();
                break;
            case PIPE_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.pipeStringList();
                break;
            case PLUGINS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.plugins();
                break;
            case PROPERTIES_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.properties();
                break;
            case PROPERTIES_TO_DATE_TIME_SYMBOLS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.propertiesToDateTimeSymbols();
                break;
            case PROPERTIES_TO_DECIMAL_NUMBER_SYMBOLS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.propertiesToDecimalNumberSymbols();
                break;
            case PROPERTIES_TO_SPREADSHEET_METADATA_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.propertiesToSpreadsheetMetadata();
                break;
            case PROPERTIES_TO_TEXT_STYLE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.propertiesToTextStyle();
                break;
            case SEMI_COLON_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.semiColonStringList();
                break;
            case SIMPLE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.simple();
                break;
            case SPREADSHEET_CELL_SET_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.spreadsheetCellSet();
                break;
            case SPREADSHEET_ID_TO_SPREADSHEET_METADATA_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.spreadsheetIdToSpreadsheetMetadata();
                break;
            case SPREADSHEET_METADATA_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.spreadsheetMetadata();
                break;
            case SPREADSHEET_METADATA_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.spreadsheetMetadataToText();
                break;
            case SPREADSHEET_SELECTION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.spreadsheetSelection();
                break;
            case SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.spreadsheetSelectionToSpreadsheetSelection();
                break;
            case SPREADSHEET_SELECTION_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.spreadsheetSelectionToText();
                break;
            case STORAGE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storage();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_BINARY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueBinary();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_CSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueCsv();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_ENVIRONMENT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueEnvironment();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_EXPRESSION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueExpression();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_JSON_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueJson();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_PIPE_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValuePipeStringList();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_PROPERTIES_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueProperties();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_SEMI_COLON_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueSemiColonStringList();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_TSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueTsv();
                break;
            case STORAGE_BINARY_TO_STORAGE_VALUE_TXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageBinaryToStorageValueTxt();
                break;
            case STORAGE_VALUE_INFO_LIST_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueInfoListToText();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_CSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextCsv();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_ENVIRONMENT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextEnvironment();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_EXPRESSION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextExpression();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_JSON_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextJson();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_PIPE_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextPipeStringList();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_PROPERTIES_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextProperties();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_SEMI_COLON_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextSemiColonStringList();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_TSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextTsv();
                break;
            case STORAGE_VALUE_TO_MULTI_LINE_TEXT_TXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToMultiLineTextTxt();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_BINARY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryBinary();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_CSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryCsv();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_ENVIRONMENT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryEnvironment();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_EXPRESSION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryExpression();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_JSON_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryJson();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_MULTI_LINE_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryMultiLineText();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_PIPE_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryPipeStringList();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_PROPERTIES_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryProperties();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_SEMI_COLON_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinarySemiColonStringList();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_TSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryTsv();
                break;
            case STORAGE_VALUE_TO_STORAGE_BINARY_TXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.storageValueToStorageBinaryTxt();
                break;
            case STYLE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.style();
                break;
            case SYSTEM_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.system();
                break;
            case TEMPLATE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.template();
                break;
            case TEXT_NODE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textNode();
                break;
            case TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.text();
                break;
            case TEXT_TO_BINARY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToBinary();
                break;
            case TEXT_TO_BOOLEAN_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToBooleanList();
                break;
            case TEXT_TO_BORDER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToBorder();
                break;
            case TEXT_TO_CHARSET_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToCharset();
                break;
            case TEXT_TO_COLOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToColor();
                break;
            case TEXT_TO_CONVERTER_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToConverterSelector();
                break;
            case TEXT_TO_CSV_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToCsvStringList();
                break;
            case TEXT_TO_CURRENCY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToCurrency();
                break;
            case TEXT_TO_CURRENCY_CODE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToCurrencyCode();
                break;
            case TEXT_TO_CURRENCY_EXCHANGE_RATER_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToCurrencyExchangeRaterSelector();
                break;
            case TEXT_TO_CURRENCY_VALUE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToCurrencyValue();
                break;
            case TEXT_TO_DATE_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToDateList();
                break;
            case TEXT_TO_DATE_TIME_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToDateTimeList();
                break;
            case TEXT_TO_EMAIL_ADDRESS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToEmailAddress();
                break;
            case TEXT_TO_ENVIRONMENT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToEnvironment();
                break;
            case TEXT_TO_ENVIRONMENT_VALUE_NAME_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToEnvironmentValueName();
                break;
            case TEXT_TO_ERROR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetError();
                break;
            case TEXT_TO_EXPRESSION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToExpression();
                break;
            case TEXT_TO_EXPRESSION_FUNCTION_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToExpressionFunctionSelector();
                break;
            case TEXT_TO_FLAG_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToFlag();
                break;
            case TEXT_TO_FORM_NAME_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToFormName();
                break;
            case TEXT_TO_HAS_HOST_ADDRESS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToHasHostAddress();
                break;
            case TEXT_TO_HOST_ADDRESS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToHostAddress();
                break;
            case TEXT_TO_INDENTATION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToIndentation();
                break;
            case TEXT_TO_JSON_NODE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToJsonNode();
                break;
            case TEXT_TO_JSON_POINTER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToJsonPointer();
                break;
            case TEXT_TO_JSON_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToJsonSelector();
                break;
            case TEXT_TO_LINE_ENDING_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToLineEnding();
                break;
            case TEXT_TO_LOCALE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToLocale();
                break;
            case TEXT_TO_LOCALE_LANGUAGE_TAG_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToLocaleLanguageTag();
                break;
            case TEXT_TO_LOGGING_LEVEL_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToLoggingLevel();
                break;
            case TEXT_TO_MARGIN_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToMargin();
                break;
            case TEXT_TO_MEDIA_TYPE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToMediaType();
                break;
            case TEXT_TO_NUMBER_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToNumberList();
                break;
            case TEXT_TO_OBJECT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToObject();
                break;
            case TEXT_TO_PADDING_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToPadding();
                break;
            case TEXT_TO_PATH_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToPath();
                break;
            case TEXT_TO_PIPE_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToPipeStringList();
                break;
            case TEXT_TO_PROPERTIES_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToProperties();
                break;
            case TEXT_TO_SEMI_COLON_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSemiColonStringList();
                break;
            case TEXT_TO_SPREADSHEET_COMPARATOR_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetComparatorSelector();
                break;
            case TEXT_TO_SPREADSHEET_FORMATTER_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetFormatterSelector();
                break;
            case TEXT_TO_SPREADSHEET_ID_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetId();
                break;
            case TEXT_TO_SPREADSHEET_METADATA_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetMetadata();
                break;
            case TEXT_TO_SPREADSHEET_METADATA_COLOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetMetadataColor();
                break;
            case TEXT_TO_SPREADSHEET_METADATA_PROPERTY_NAME_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetMetadataPropertyName();
                break;
            case TEXT_TO_SPREADSHEET_NAME_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetName();
                break;
            case TEXT_TO_SPREADSHEET_PARSER_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetParserSelector();
                break;
            case TEXT_TO_SPREADSHEET_SELECTION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetSelection();
                break;
            case TEXT_TO_SPREADSHEET_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToSpreadsheetText();
                break;
            case TEXT_TO_STORAGE_PATH_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToStoragePath();
                break;
            case TEXT_TO_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToStringList();
                break;
            case TEXT_TO_TEMPLATE_VALUE_NAME_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToTemplateValueName();
                break;
            case TEXT_TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToText();
                break;
            case TEXT_TO_TEXT_NODE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToTextNode();
                break;
            case TEXT_TO_TEXT_STYLE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToTextStyle();
                break;
            case TEXT_TO_TEXT_STYLE_PROPERTY_NAME_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToTextStylePropertyName();
                break;
            case TEXT_TO_TIME_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToTimeList();
                break;
            case TEXT_TO_TSV_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToTsvStringList();
                break;
            case TEXT_TO_URL_FRAGMENT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToUrlFragment();
                break;
            case TEXT_TO_URL_QUERY_STRING_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToUrlQueryString();
                break;
            case TEXT_TO_URL_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToUrl();
                break;
            case TEXT_TO_VALIDATION_ERROR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToValidationError();
                break;
            case TEXT_TO_VALIDATOR_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToValidatorSelector();
                break;
            case TEXT_TO_VALUE_TYPE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToValueType();
                break;
            case TEXT_TO_WEB_COLOR_NAME_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToWebColorName();
                break;
            case TEXT_TO_ZONE_OFFSET_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.textToZoneOffset();
                break;
            case TO_BINARY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toBinary();
                break;
            case TO_BOOLEAN_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toBoolean();
                break;
            case TO_COLOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toColor();
                break;
            case TO_COLOR_PROPERTIES_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toColorProperties();
                break;
            case TO_CSV_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toCsvStringList();
                break;
            case TO_CURRENCY_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toCurrency();
                break;
            case TO_CURRENCY_CODE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toCurrencyCode();
                break;
            case TO_CURRENCY_VALUE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toCurrencyValue();
                break;
            case TO_DATE_TIME_SYMBOLS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toDateTimeSymbols();
                break;
            case TO_DECIMAL_NUMBER_SYMBOLS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toDecimalNumberSymbols();
                break;
            case TO_ENVIRONMENT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toEnvironment();
                break;
            case TO_EXPRESSION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toExpression();
                break;
            case TO_FORMATTER_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toSpreadsheetFormatterSelector();
                break;
            case TO_HAS_HOST_ADDRESS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toHasHostAddress();
                break;
            case TO_HOST_ADDRESS_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toHostAddress();
                break;
            case TO_JSON_NODE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toJsonNode();
                break;
            case TO_LOCALE_LANGUAGE_TAG_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toLocaleLanguageTag();
                break;
            case TO_LOCALE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toLocale();
                break;
            case TO_NUMBER_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toNumber();
                break;
            case TO_MULTI_LINE_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toMultiLineText();
                break;
            case TO_PARSER_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toSpreadsheetParserSelector();
                break;
            case TO_PIPE_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toPipeStringList();
                break;
            case TO_PROPERTIES_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toProperties();
                break;
            case TO_SEMI_COLON_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toSemiColonStringList();
                break;
            case TO_SPREADSHEET_ID_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toSpreadsheetId();
                break;
            case TO_SPREADSHEET_SELECTION_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toSpreadsheetSelection();
                break;
            case TO_STYLE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toStyle();
                break;
            case TO_STYLEABLE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toStyleable();
                break;
            case TO_TEXT_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toText();
                break;
            case TO_TEXT_NODE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toTextNode();
                break;
            case TO_TSV_STRING_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toTsvStringList();
                break;
            case TO_VALIDATION_CHECKBOX_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toValidationCheckbox();
                break;
            case TO_VALIDATION_CHOICE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toValidationChoice();
                break;
            case TO_VALIDATION_CHOICE_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toValidationChoiceList();
                break;
            case TO_VALIDATION_ERROR_LIST_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toValidationErrorList();
                break;
            case TO_VALIDATOR_SELECTOR_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toValidatorSelector();
                break;
            case TO_VALUE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toValue();
                break;
            case TO_VALUE_TYPE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.toValueType();
                break;
            case TSV_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.tsv();
                break;
            case URL_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.url();
                break;
            case URL_TO_HYPERLINK_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.urlToHyperlink();
                break;
            case URL_TO_IMAGE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.urlToImage();
                break;
            case VALUE_STRING:
                this.noParameterCheck(copy);

                converter = SpreadsheetConverters.value();
                break;
            default:
                throw new IllegalArgumentException("Unknown converter " + name);
        }

        return Cast.to(
            converter.setToString(
                values.isEmpty() ?
                    name.value() :
                    name + " (" + values.stream().map(CharSequences::quoteIfChars).collect(Collectors.joining(", ")) + ")"
            )
        );
    }

    /**
     * The {@link Function} that supplies the {@link Converter} when a request comes through for {@link #DATE_TIME}.
     */
    private final Function<ProviderContext, Converter<SpreadsheetConverterContext>> dateTime;

    private final static String BINARY_STRING = "binary";

    final static ConverterName BINARY = ConverterName.with(BINARY_STRING);

    private final static String BINARY_TO_TEXT_STRING = "binary-to-text";

    final static ConverterName BINARY_TO_TEXT = ConverterName.with(BINARY_TO_TEXT_STRING);

    private final static String BOOLEAN_STRING = "boolean";

    final static ConverterName BOOLEAN = ConverterName.with(BOOLEAN_STRING);

    private final static String BOOLEAN_TO_TEXT_STRING = "boolean-to-text";

    final static ConverterName BOOLEAN_TO_TEXT = ConverterName.with(BOOLEAN_TO_TEXT_STRING);

    private final static String COLLECTION_STRING = "collection";

    final static ConverterName COLLECTION = ConverterName.COLLECTION;

    private final static String COLLECTION_TO_STRING = "collection-to";

    final static ConverterName COLLECTION_TO = ConverterName.with(COLLECTION_TO_STRING);

    private final static String COLLECTION_TO_LIST_STRING = "collection-to-list";

    final static ConverterName COLLECTION_TO_LIST = ConverterName.with(COLLECTION_TO_LIST_STRING);

    private final static String COLOR_STRING = "color";

    final static ConverterName COLOR = ConverterName.with(COLOR_STRING);

    private final static String COLOR_TO_NUMBER_STRING = "color-to-number";

    final static ConverterName COLOR_TO_NUMBER = ConverterName.with(COLOR_TO_NUMBER_STRING);

    private final static String CSV_STRING = "csv";

    final static ConverterName CSV = ConverterName.with(CSV_STRING);

    private final static String CURRENCY_STRING = "currency";

    final static ConverterName CURRENCY = ConverterName.with(CURRENCY_STRING);

    private final static String CURRENCY_CODE_TO_CURRENCY_STRING = "currency-code-to-currency";

    final static ConverterName CURRENCY_CODE_TO_CURRENCY = ConverterName.with(CURRENCY_CODE_TO_CURRENCY_STRING);
    
    private final static String CURRENCY_VALUE_TO_STRING = "currency-value-to";

    final static ConverterName CURRENCY_VALUE_TO = ConverterName.with(CURRENCY_VALUE_TO_STRING);

    private final static String CURRENCY_VALUE_TO_NUMBER_STRING = "currency-value-to-number";

    final static ConverterName CURRENCY_VALUE_TO_NUMBER = ConverterName.with(CURRENCY_VALUE_TO_NUMBER_STRING);

    private final static String DATE_TIME_STRING = "date-time";

    final static ConverterName DATE_TIME= ConverterName.with(DATE_TIME_STRING);

    private final static String DATE_TIME_SYMBOLS_STRING = "date-time-symbols";

    final static ConverterName DATE_TIME_SYMBOLS= ConverterName.with(DATE_TIME_SYMBOLS_STRING);

    private final static String DECIMAL_NUMBER_SYMBOLS_STRING = "decimal-number-symbols";

    final static ConverterName DECIMAL_NUMBER_SYMBOLS= ConverterName.with(DECIMAL_NUMBER_SYMBOLS_STRING);

    private final static String ENVIRONMENT_STRING = "environment";

    final static ConverterName ENVIRONMENT = ConverterName.with(ENVIRONMENT_STRING);

    private final static String ENVIRONMENT_TO_BINARY_STRING = "environment-to-binary";

    final static ConverterName ENVIRONMENT_TO_BINARY = ConverterName.with(ENVIRONMENT_TO_BINARY_STRING);

    private final static String ENVIRONMENT_TO_TEXT_STRING = "environment-to-text";

    final static ConverterName ENVIRONMENT_TO_TEXT = ConverterName.with(ENVIRONMENT_TO_TEXT_STRING);

    private final static String ERROR_TO_ERROR_STRING = "error-to-error";

    final static ConverterName ERROR_TO_ERROR = ConverterName.with(ERROR_TO_ERROR_STRING);
    
    private final static String ERROR_THROWING_STRING = "error-throwing";

    final static ConverterName ERROR_THROWING = ConverterName.with(ERROR_THROWING_STRING);

    private final static String ERROR_TO_NUMBER_STRING = "error-to-number";

    final static ConverterName ERROR_TO_NUMBER = ConverterName.with(ERROR_TO_NUMBER_STRING);

    private final static String EXPRESSION_STRING = "expression";

    final static ConverterName EXPRESSION = ConverterName.with(EXPRESSION_STRING);

    private final static String FORMAT_PATTERN_TO_STRING_STRING = "format-pattern-to-string";

    final static ConverterName FORMAT_PATTERN_TO_STRING = ConverterName.with(FORMAT_PATTERN_TO_STRING_STRING);

    private final static String FORM_AND_VALIDATION_STRING = "form-and-validation";

    final static ConverterName FORM_AND_VALIDATION = ConverterName.with(FORM_AND_VALIDATION_STRING);

    private final static String JSON_STRING = "json";

    final static ConverterName JSON = ConverterName.with(JSON_STRING);

    private final static String JSON_NODE_TO_STRING = "json-node-to";

    final static ConverterName JSON_NODE_TO = ConverterName.with(JSON_NODE_TO_STRING);

    private final static String LOCALE_STRING = "locale";

    final static ConverterName LOCALE = ConverterName.with(LOCALE_STRING);

    private final static String LOCALE_TO_TEXT_STRING = "locale-to-text";

    final static ConverterName LOCALE_TO_TEXT = ConverterName.with(LOCALE_TO_TEXT_STRING);

    private final static String LOGGING_STRING = "logging";

    final static ConverterName LOGGING = ConverterName.with(LOGGING_STRING);
    
    private final static String NET_STRING = "net";

    final static ConverterName NET = ConverterName.with(NET_STRING);

    private final static String NEVER_STRING = "never";

    final static ConverterName NEVER = ConverterName.NEVER;

    private final static String NULL_TO_NUMBER_STRING = "null-to-number";

    final static ConverterName NULL_TO_NUMBER = ConverterName.with(NULL_TO_NUMBER_STRING);

    private final static String NUMBER_STRING = "number";

    final static ConverterName NUMBER = ConverterName.with(NUMBER_STRING);

    private final static String NUMBER_TO_COLOR_STRING = "number-to-color";

    final static ConverterName NUMBER_TO_COLOR = ConverterName.with(NUMBER_TO_COLOR_STRING);

    private final static String NUMBER_TO_CURRENCY_VALUE_STRING = "number-to-currency-value";

    final static ConverterName NUMBER_TO_CURRENCY_VALUE = ConverterName.with(NUMBER_TO_CURRENCY_VALUE_STRING);

    private final static String NUMBER_TO_NUMBER_STRING = "number-to-number";

    final static ConverterName NUMBER_TO_NUMBER = ConverterName.with(NUMBER_TO_NUMBER_STRING);

    private final static String NUMBER_TO_TEXT_STRING = "number-to-text";

    final static ConverterName NUMBER_TO_TEXT = ConverterName.with(NUMBER_TO_TEXT_STRING);

    private final static String OBJECT_TO_TEXT_STRING = "object-to-text";

    final static ConverterName OBJECT_TO_TEXT = ConverterName.with(OBJECT_TO_TEXT_STRING);

    private final static String OPTIONAL_TO_STRING = "optional-to";

    final static ConverterName OPTIONAL_TO = ConverterName.with(OPTIONAL_TO_STRING);

    private final static String PIPE_STRING_LIST_STRING = "pipe-string-list";

    final static ConverterName PIPE = ConverterName.with(PIPE_STRING_LIST_STRING);

    private final static String PLUGINS_STRING = "plugins";

    final static ConverterName PLUGINS = ConverterName.with(PLUGINS_STRING);

    private final static String PROPERTIES_STRING = "properties";

    final static ConverterName PROPERTIES = ConverterName.with(PROPERTIES_STRING);

    private final static String PROPERTIES_TO_DATE_TIME_SYMBOLS_STRING = "properties-to-date-time-symbols";

    final static ConverterName PROPERTIES_TO_DATE_TIME_SYMBOLS = ConverterName.with(PROPERTIES_TO_DATE_TIME_SYMBOLS_STRING);

    private final static String PROPERTIES_TO_DECIMAL_NUMBER_SYMBOLS_STRING = "properties-to-decimal-number-symbols";

    final static ConverterName PROPERTIES_TO_DECIMAL_NUMBER_SYMBOLS = ConverterName.with(PROPERTIES_TO_DECIMAL_NUMBER_SYMBOLS_STRING);

    private final static String PROPERTIES_TO_SPREADSHEET_METADATA_STRING = "properties-to-spreadsheet-metadata";

    final static ConverterName PROPERTIES_TO_SPREADSHEET_METADATA = ConverterName.with(PROPERTIES_TO_SPREADSHEET_METADATA_STRING);

    private final static String PROPERTIES_TO_TEXT_STYLE_STRING = "properties-to-text-style";

    final static ConverterName PROPERTIES_TO_TEXT_STYLE = ConverterName.with(PROPERTIES_TO_TEXT_STYLE_STRING);

    private final static String SEMI_COLON_STRING_LIST_STRING = "semi-colon-string-list";

    final static ConverterName SEMI_COLON_STRING_LIST = ConverterName.with(SEMI_COLON_STRING_LIST_STRING);

    private final static String SIMPLE_STRING = "simple";

    final static ConverterName SIMPLE = ConverterName.with(SIMPLE_STRING);

    private final static String SPREADSHEET_CELL_SET_STRING = "spreadsheet-cell-set";

    final static ConverterName SPREADSHEET_CELL_SET = ConverterName.with(SPREADSHEET_CELL_SET_STRING);

    private final static String SPREADSHEET_ID_TO_SPREADSHEET_METADATA_STRING = "spreadsheet-id-to-spreadsheet-metadata";

    final static ConverterName SPREADSHEET_ID_TO_SPREADSHEET_METADATA = ConverterName.with(SPREADSHEET_ID_TO_SPREADSHEET_METADATA_STRING);

    private final static String SPREADSHEET_METADATA_STRING = "spreadsheet-metadata";

    final static ConverterName SPREADSHEET_METADATA = ConverterName.with(SPREADSHEET_METADATA_STRING);

    private final static String SPREADSHEET_METADATA_TO_TEXT_STRING = "spreadsheet-metadata-to-text";

    final static ConverterName SPREADSHEET_METADATA_TO_TEXT = ConverterName.with(SPREADSHEET_METADATA_TO_TEXT_STRING);

    private final static String SPREADSHEET_SELECTION_STRING = "spreadsheet-selection";

    final static ConverterName SPREADSHEET_SELECTION = ConverterName.with(SPREADSHEET_SELECTION_STRING);

    private final static String SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION_STRING = "spreadsheet-selection-to-spreadsheet-selection";

    final static ConverterName SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION = ConverterName.with(SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION_STRING);

    private final static String SPREADSHEET_SELECTION_TO_TEXT_STRING = "spreadsheet-selection-to-text";

    final static ConverterName SPREADSHEET_SELECTION_TO_TEXT = ConverterName.with(SPREADSHEET_SELECTION_TO_TEXT_STRING);
    
    private final static String STORAGE_STRING = "storage";

    final static ConverterName STORAGE = ConverterName.with(STORAGE_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_BINARY_STRING = "storage-binary-to-storage-value-binary";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_BINARY = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_BINARY_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_CSV_STRING = "storage-binary-to-storage-value-csv";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_CSV = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_CSV_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_ENVIRONMENT_STRING = "storage-binary-to-storage-value-environment";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_ENVIRONMENT = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_ENVIRONMENT_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_EXPRESSION_STRING = "storage-binary-to-storage-value-expression";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_EXPRESSION = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_EXPRESSION_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_JSON_STRING = "storage-binary-to-storage-value-json";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_JSON = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_JSON_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_PIPE_STRING_LIST_STRING = "storage-binary-to-storage-value-pipe-string-list";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_PIPE_STRING_LIST = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_PIPE_STRING_LIST_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_PROPERTIES_STRING = "storage-binary-to-storage-value-properties";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_PROPERTIES = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_PROPERTIES_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_SEMI_COLON_STRING_LIST_STRING = "storage-binary-to-storage-value-semi-colon-string-list";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_SEMI_COLON_STRING_LIST = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_SEMI_COLON_STRING_LIST_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_TSV_STRING = "storage-binary-to-storage-value-tsv";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_TSV = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_TSV_STRING);

    private final static String STORAGE_BINARY_TO_STORAGE_VALUE_TXT_STRING = "storage-binary-to-storage-value-txt";

    final static ConverterName STORAGE_BINARY_TO_STORAGE_VALUE_TXT = ConverterName.with(STORAGE_BINARY_TO_STORAGE_VALUE_TXT_STRING);

    private final static String STORAGE_VALUE_INFO_LIST_TO_TEXT_STRING = "storage-value-info-list-to-text";

    final static ConverterName STORAGE_VALUE_INFO_LIST_TO_TEXT = ConverterName.with(STORAGE_VALUE_INFO_LIST_TO_TEXT_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_CSV_STRING = "storage-value-to-multi-line-text-csv";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_CSV = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_CSV_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_ENVIRONMENT_STRING = "storage-value-to-multi-line-text-environment";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_ENVIRONMENT = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_ENVIRONMENT_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_EXPRESSION_STRING = "storage-value-to-multi-line-text-expression";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_EXPRESSION = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_EXPRESSION_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_JSON_STRING = "storage-value-to-multi-line-text-json";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_JSON = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_JSON_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_PIPE_STRING_LIST_STRING = "storage-value-to-multi-line-text-pipe-string-list";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_PIPE_STRING_LIST = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_PIPE_STRING_LIST_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_PROPERTIES_STRING = "storage-value-to-multi-line-text-properties";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_PROPERTIES = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_PROPERTIES_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_SEMI_COLON_STRING_LIST_STRING = "storage-value-to-multi-line-text-semi-colon-string-list";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_SEMI_COLON_STRING_LIST = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_SEMI_COLON_STRING_LIST_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_TSV_STRING = "storage-value-to-multi-line-text-tsv";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_TSV = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_TSV_STRING);

    private final static String STORAGE_VALUE_TO_MULTI_LINE_TEXT_TXT_STRING = "storage-value-to-multi-line-text-txt";

    final static ConverterName STORAGE_VALUE_TO_MULTI_LINE_TEXT_TXT = ConverterName.with(STORAGE_VALUE_TO_MULTI_LINE_TEXT_TXT_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_BINARY_STRING = "storage-value-to-storage-binary-binary";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_BINARY = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_BINARY_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_CSV_STRING = "storage-value-to-storage-binary-csv";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_CSV = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_CSV_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_ENVIRONMENT_STRING = "storage-value-to-storage-binary-environment";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_ENVIRONMENT = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_ENVIRONMENT_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_EXPRESSION_STRING = "storage-value-to-storage-binary-expression";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_EXPRESSION = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_EXPRESSION_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_JSON_STRING = "storage-value-to-storage-binary-json";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_JSON = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_JSON_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_MULTI_LINE_TEXT_STRING = "storage-value-to-storage-binary-multi-line-text";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_MULTI_LINE_TEXT = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_MULTI_LINE_TEXT_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_PIPE_STRING_LIST_STRING = "storage-value-to-storage-binary-pipe-string-list";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_PIPE_STRING_LIST = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_PIPE_STRING_LIST_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_PROPERTIES_STRING = "storage-value-to-storage-binary-properties";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_PROPERTIES = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_PROPERTIES_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_SEMI_COLON_STRING_LIST_STRING = "storage-value-to-storage-binary-semi-colon-string-list";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_SEMI_COLON_STRING_LIST = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_SEMI_COLON_STRING_LIST_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_TSV_STRING = "storage-value-to-storage-binary-tsv";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_TSV = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_TSV_STRING);

    private final static String STORAGE_VALUE_TO_STORAGE_BINARY_TXT_STRING = "storage-value-to-storage-binary-txt";

    final static ConverterName STORAGE_VALUE_TO_STORAGE_BINARY_TXT = ConverterName.with(STORAGE_VALUE_TO_STORAGE_BINARY_TXT_STRING);

    private final static String STYLE_STRING = "style";

    final static ConverterName STYLE = ConverterName.with(STYLE_STRING);

    private final static String SYSTEM_STRING = "system";

    final static ConverterName SYSTEM = ConverterName.with(SYSTEM_STRING);

    private final static String TEMPLATE_STRING = "template";

    final static ConverterName TEMPLATE = ConverterName.with(TEMPLATE_STRING);

    private final static String TEXT_STRING = "text";

    final static ConverterName TEXT = ConverterName.with(TEXT_STRING);

    private final static String TEXT_NODE_STRING = "text-node";

    final static ConverterName TEXT_NODE = ConverterName.with(TEXT_NODE_STRING);

    private final static String TEXT_TO_BINARY_STRING = "text-to-binary";

    final static ConverterName TEXT_TO_BINARY = ConverterName.with(TEXT_TO_BINARY_STRING);
    
    private final static String TEXT_TO_BOOLEAN_LIST_STRING = "text-to-boolean-list";

    final static ConverterName TEXT_TO_BOOLEAN_LIST = ConverterName.with(TEXT_TO_BOOLEAN_LIST_STRING);

    private final static String TEXT_TO_BORDER_STRING = "text-to-border";

    final static ConverterName TEXT_TO_BORDER = ConverterName.with(TEXT_TO_BORDER_STRING);

    private final static String TEXT_TO_CHARSET_STRING = "text-to-charset";

    final static ConverterName TEXT_TO_CHARSET = ConverterName.with(TEXT_TO_CHARSET_STRING);

    private final static String TEXT_TO_COLOR_STRING = "text-to-color";

    final static ConverterName TEXT_TO_COLOR = ConverterName.with(TEXT_TO_COLOR_STRING);

    private final static String TEXT_TO_CONVERTER_SELECTOR_STRING = "text-to-converter-selector";

    final static ConverterName TEXT_TO_CONVERTER_SELECTOR = ConverterName.with(TEXT_TO_CONVERTER_SELECTOR_STRING);

    private final static String TEXT_TO_CSV_STRING_LIST_STRING = "text-to-csv-string-list";

    final static ConverterName TEXT_TO_CSV_STRING_LIST = ConverterName.with(TEXT_TO_CSV_STRING_LIST_STRING);

    private final static String TEXT_TO_CURRENCY_STRING = "text-to-currency";

    final static ConverterName TEXT_TO_CURRENCY = ConverterName.with(TEXT_TO_CURRENCY_STRING);

    private final static String TEXT_TO_CURRENCY_CODE_STRING = "text-to-currency-code";

    final static ConverterName TEXT_TO_CURRENCY_CODE = ConverterName.with(TEXT_TO_CURRENCY_CODE_STRING);

    private final static String TEXT_TO_CURRENCY_EXCHANGE_RATER_SELECTOR_STRING = "text-to-currency-exchange-rater-selector";

    final static ConverterName TEXT_TO_CURRENCY_EXCHANGE_RATER_SELECTOR = ConverterName.with(TEXT_TO_CURRENCY_EXCHANGE_RATER_SELECTOR_STRING);

    private final static String TEXT_TO_CURRENCY_VALUE_STRING = "text-to-currency-value";

    final static ConverterName TEXT_TO_CURRENCY_VALUE = ConverterName.with(TEXT_TO_CURRENCY_VALUE_STRING);

    private final static String TEXT_TO_DATE_LIST_STRING = "text-to-date-list";

    final static ConverterName TEXT_TO_DATE_LIST = ConverterName.with(TEXT_TO_DATE_LIST_STRING);

    private final static String TEXT_TO_DATE_TIME_LIST_STRING = "text-to-date-time-list";

    final static ConverterName TEXT_TO_DATE_TIME_LIST = ConverterName.with(TEXT_TO_DATE_TIME_LIST_STRING);

    private final static String TEXT_TO_EMAIL_ADDRESS_STRING = "text-to-email-address";

    final static ConverterName TEXT_TO_EMAIL_ADDRESS = ConverterName.with(TEXT_TO_EMAIL_ADDRESS_STRING);

    private final static String TEXT_TO_ENVIRONMENT_STRING = "text-to-environment";

    final static ConverterName TEXT_TO_ENVIRONMENT = ConverterName.with(TEXT_TO_ENVIRONMENT_STRING);

    private final static String TEXT_TO_ENVIRONMENT_VALUE_NAME_STRING = "text-to-environment-value-name";

    final static ConverterName TEXT_TO_ENVIRONMENT_VALUE_NAME = ConverterName.with(TEXT_TO_ENVIRONMENT_VALUE_NAME_STRING);

    private final static String TEXT_TO_ERROR_STRING = "text-to-error";

    final static ConverterName TEXT_TO_ERROR = ConverterName.with(TEXT_TO_ERROR_STRING);

    private final static String TEXT_TO_EXPRESSION_STRING = "text-to-expression";

    final static ConverterName TEXT_TO_EXPRESSION = ConverterName.with(TEXT_TO_EXPRESSION_STRING);

    private final static String TEXT_TO_EXPRESSION_FUNCTION_SELECTOR_STRING = "text-to-expression-function-selector";

    final static ConverterName TEXT_TO_EXPRESSION_FUNCTION_SELECTOR = ConverterName.with(TEXT_TO_EXPRESSION_FUNCTION_SELECTOR_STRING);

    private final static String TEXT_TO_FLAG_STRING = "text-to-flag";

    final static ConverterName TEXT_TO_FLAG = ConverterName.with(TEXT_TO_FLAG_STRING);

    private final static String TEXT_TO_FORM_NAME_STRING = "text-to-form-name";

    final static ConverterName TEXT_TO_FORM_NAME = ConverterName.with(TEXT_TO_FORM_NAME_STRING);

    private final static String TEXT_TO_HAS_HOST_ADDRESS_STRING = "text-to-has-host-address";

    final static ConverterName TEXT_TO_HAS_HOST_ADDRESS = ConverterName.with(TEXT_TO_HAS_HOST_ADDRESS_STRING);

    private final static String TEXT_TO_HOST_ADDRESS_STRING = "text-to-host-address";

    final static ConverterName TEXT_TO_HOST_ADDRESS = ConverterName.with(TEXT_TO_HOST_ADDRESS_STRING);

    private final static String TEXT_TO_INDENTATION_STRING = "text-to-indentation";

    final static ConverterName TEXT_TO_INDENTATION = ConverterName.with(TEXT_TO_INDENTATION_STRING);

    private final static String TEXT_TO_JSON_NODE_STRING = "text-to-json-node";

    final static ConverterName TEXT_TO_JSON_NODE = ConverterName.with(TEXT_TO_JSON_NODE_STRING);

    private final static String TEXT_TO_JSON_POINTER_STRING = "text-to-json-pointer";

    final static ConverterName TEXT_TO_JSON_POINTER = ConverterName.with(TEXT_TO_JSON_POINTER_STRING);

    private final static String TEXT_TO_JSON_SELECTOR_STRING = "text-to-json-selector";

    final static ConverterName TEXT_TO_JSON_SELECTOR = ConverterName.with(TEXT_TO_JSON_SELECTOR_STRING);

    private final static String TEXT_TO_LINE_ENDING_STRING = "text-to-line-ending";

    final static ConverterName TEXT_TO_LINE_ENDING = ConverterName.with(TEXT_TO_LINE_ENDING_STRING);

    private final static String TEXT_TO_LOCALE_STRING = "text-to-locale";

    final static ConverterName TEXT_TO_LOCALE = ConverterName.with(TEXT_TO_LOCALE_STRING);

    private final static String TEXT_TO_LOCALE_LANGUAGE_TAG_STRING = "text-to-locale-language-tag";

    final static ConverterName TEXT_TO_LOCALE_LANGUAGE_TAG = ConverterName.with(TEXT_TO_LOCALE_LANGUAGE_TAG_STRING);

    private final static String TEXT_TO_LOGGING_LEVEL_STRING = "text-to-logging-level";

    final static ConverterName TEXT_TO_LOGGING_LEVEL = ConverterName.with(TEXT_TO_LOGGING_LEVEL_STRING);

    private final static String TEXT_TO_MARGIN_STRING = "text-to-margin";

    final static ConverterName TEXT_TO_MARGIN = ConverterName.with(TEXT_TO_MARGIN_STRING);

    private final static String TEXT_TO_MEDIA_TYPE_STRING = "text-to-media-type";

    final static ConverterName TEXT_TO_MEDIA_TYPE = ConverterName.with(TEXT_TO_MEDIA_TYPE_STRING);

    private final static String TEXT_TO_NUMBER_LIST_STRING = "text-to-number-list";

    final static ConverterName TEXT_TO_NUMBER_LIST = ConverterName.with(TEXT_TO_NUMBER_LIST_STRING);

    private final static String TEXT_TO_OBJECT_STRING = "text-to-object";

    final static ConverterName TEXT_TO_OBJECT = ConverterName.with(TEXT_TO_OBJECT_STRING);

    private final static String TEXT_TO_PADDING_STRING = "text-to-padding";

    final static ConverterName TEXT_TO_PADDING = ConverterName.with(TEXT_TO_PADDING_STRING);

    private final static String TEXT_TO_PATH_STRING = "text-to-path";

    final static ConverterName TEXT_TO_PATH = ConverterName.with(TEXT_TO_PATH_STRING);

    private final static String TEXT_TO_PIPE_STRING_LIST_STRING = "text-to-pipe-string-list";

    final static ConverterName TEXT_TO_PIPE_STRING_LIST = ConverterName.with(TEXT_TO_PIPE_STRING_LIST_STRING);

    private final static String TEXT_TO_PROPERTIES_STRING = "text-to-properties";

    final static ConverterName TEXT_TO_PROPERTIES = ConverterName.with(TEXT_TO_PROPERTIES_STRING);

    private final static String TEXT_TO_SEMI_COLON_STRING_LIST_STRING = "text-to-semi-colon-string-list";

    final static ConverterName TEXT_TO_SEMI_COLON_STRING_LIST = ConverterName.with(TEXT_TO_SEMI_COLON_STRING_LIST_STRING);
    
    private final static String TEXT_TO_SPREADSHEET_COMPARATOR_SELECTOR_STRING = "text-to-spreadsheet-comparator-selector";

    final static ConverterName TEXT_TO_SPREADSHEET_COMPARATOR_SELECTOR = ConverterName.with(TEXT_TO_SPREADSHEET_COMPARATOR_SELECTOR_STRING);

    private final static String TEXT_TO_SPREADSHEET_FORMATTER_SELECTOR_STRING = "text-to-spreadsheet-formatter-selector";

    final static ConverterName TEXT_TO_SPREADSHEET_FORMATTER_SELECTOR = ConverterName.with(TEXT_TO_SPREADSHEET_FORMATTER_SELECTOR_STRING);

    private final static String TEXT_TO_SPREADSHEET_ID_STRING = "text-to-spreadsheet-id";

    final static ConverterName TEXT_TO_SPREADSHEET_ID = ConverterName.with(TEXT_TO_SPREADSHEET_ID_STRING);

    private final static String TEXT_TO_SPREADSHEET_METADATA_STRING = "text-to-spreadsheet-metadata";

    final static ConverterName TEXT_TO_SPREADSHEET_METADATA = ConverterName.with(TEXT_TO_SPREADSHEET_METADATA_STRING);

    private final static String TEXT_TO_SPREADSHEET_METADATA_COLOR_STRING = "text-to-spreadsheet-metadata-color";

    final static ConverterName TEXT_TO_SPREADSHEET_METADATA_COLOR = ConverterName.with(TEXT_TO_SPREADSHEET_METADATA_COLOR_STRING);

    private final static String TEXT_TO_SPREADSHEET_METADATA_PROPERTY_NAME_STRING = "text-to-spreadsheet-metadata-property-name";

    final static ConverterName TEXT_TO_SPREADSHEET_METADATA_PROPERTY_NAME = ConverterName.with(TEXT_TO_SPREADSHEET_METADATA_PROPERTY_NAME_STRING);

    private final static String TEXT_TO_SPREADSHEET_NAME_STRING = "text-to-spreadsheet-name";

    final static ConverterName TEXT_TO_SPREADSHEET_NAME = ConverterName.with(TEXT_TO_SPREADSHEET_NAME_STRING);

    private final static String TEXT_TO_SPREADSHEET_PARSER_SELECTOR_STRING = "text-to-spreadsheet-parser-selector";

    final static ConverterName TEXT_TO_SPREADSHEET_PARSER_SELECTOR = ConverterName.with(TEXT_TO_SPREADSHEET_PARSER_SELECTOR_STRING);

    private final static String TEXT_TO_SPREADSHEET_SELECTION_STRING = "text-to-spreadsheet-selection";

    final static ConverterName TEXT_TO_SPREADSHEET_SELECTION = ConverterName.with(TEXT_TO_SPREADSHEET_SELECTION_STRING);

    private final static String TEXT_TO_SPREADSHEET_TEXT_STRING = "text-to-spreadsheet-text";

    final static ConverterName TEXT_TO_SPREADSHEET_TEXT = ConverterName.with(TEXT_TO_SPREADSHEET_TEXT_STRING);

    private final static String TEXT_TO_STORAGE_PATH_STRING = "text-to-storage-path";

    final static ConverterName TEXT_TO_STORAGE_PATH = ConverterName.with(TEXT_TO_STORAGE_PATH_STRING);

    private final static String TEXT_TO_STRING_LIST_STRING = "text-to-string-list";

    final static ConverterName TEXT_TO_STRING_LIST = ConverterName.with(TEXT_TO_STRING_LIST_STRING);

    private final static String TEXT_TO_TEMPLATE_VALUE_NAME_STRING = "text-to-template-value-name";

    final static ConverterName TEXT_TO_TEMPLATE_VALUE_NAME = ConverterName.with(TEXT_TO_TEMPLATE_VALUE_NAME_STRING);

    private final static String TEXT_TO_TEXT_STRING = "text-to-text";

    final static ConverterName TEXT_TO_TEXT = ConverterName.with(TEXT_TO_TEXT_STRING);

    private final static String TEXT_TO_TEXT_NODE_STRING = "text-to-text-node";

    final static ConverterName TEXT_TO_TEXT_NODE = ConverterName.with(TEXT_TO_TEXT_NODE_STRING);

    private final static String TEXT_TO_TEXT_STYLE_STRING = "text-to-text-style";

    final static ConverterName TEXT_TO_TEXT_STYLE = ConverterName.with(TEXT_TO_TEXT_STYLE_STRING);

    private final static String TEXT_TO_TEXT_STYLE_PROPERTY_NAME_STRING = "text-to-text-style-property-name";

    final static ConverterName TEXT_TO_TEXT_STYLE_PROPERTY_NAME = ConverterName.with(TEXT_TO_TEXT_STYLE_PROPERTY_NAME_STRING);

    private final static String TEXT_TO_TIME_LIST_STRING = "text-to-time-list";

    final static ConverterName TEXT_TO_TIME_LIST = ConverterName.with(TEXT_TO_TIME_LIST_STRING);

    private final static String TEXT_TO_TSV_STRING_LIST_STRING = "text-to-tsv-string-list";

    final static ConverterName TEXT_TO_TSV_STRING_LIST = ConverterName.with(TEXT_TO_TSV_STRING_LIST_STRING);

    private final static String TEXT_TO_URL_FRAGMENT_STRING = "text-to-url-fragment";

    final static ConverterName TEXT_TO_URL_FRAGMENT = ConverterName.with(TEXT_TO_URL_FRAGMENT_STRING);

    private final static String TEXT_TO_URL_QUERY_STRING_STRING = "text-to-url-query-string";

    final static ConverterName TEXT_TO_URL_QUERY_STRING = ConverterName.with(TEXT_TO_URL_QUERY_STRING_STRING);

    private final static String TEXT_TO_URL_STRING = "text-to-url";

    final static ConverterName TEXT_TO_URL = ConverterName.with(TEXT_TO_URL_STRING);

    private final static String TEXT_TO_VALIDATION_ERROR_STRING = "text-to-validation-error";

    final static ConverterName TEXT_TO_VALIDATION_ERROR = ConverterName.with(TEXT_TO_VALIDATION_ERROR_STRING);

    private final static String TEXT_TO_VALIDATOR_SELECTOR_STRING = "text-to-validator-selector";

    final static ConverterName TEXT_TO_VALIDATOR_SELECTOR = ConverterName.with(TEXT_TO_VALIDATOR_SELECTOR_STRING);

    private final static String TEXT_TO_VALUE_TYPE_STRING = "text-to-value-type";

    final static ConverterName TEXT_TO_VALUE_TYPE = ConverterName.with(TEXT_TO_VALUE_TYPE_STRING);

    private final static String TEXT_TO_WEB_COLOR_NAME_STRING = "text-to-web-color-name";

    final static ConverterName TEXT_TO_WEB_COLOR_NAME = ConverterName.with(TEXT_TO_WEB_COLOR_NAME_STRING);

    private final static String TEXT_TO_ZONE_OFFSET_STRING = "text-to-zone-offset";

    final static ConverterName TEXT_TO_ZONE_OFFSET = ConverterName.with(TEXT_TO_ZONE_OFFSET_STRING);

    private final static String TO_BINARY_STRING = "to-binary";

    final static ConverterName TO_BINARY = ConverterName.with(TO_BINARY_STRING);

    private final static String TO_BOOLEAN_STRING = "to-boolean";

    final static ConverterName TO_BOOLEAN = ConverterName.with(TO_BOOLEAN_STRING);

    private final static String TO_COLOR_STRING = "to-color";

    final static ConverterName TO_COLOR = ConverterName.with(TO_COLOR_STRING);

    private final static String TO_COLOR_PROPERTIES_STRING = "to-color-properties";

    final static ConverterName TO_COLOR_PROPERTIES = ConverterName.with(TO_COLOR_PROPERTIES_STRING);

    private final static String TO_CSV_STRING_LIST_STRING = "to-csv-string-list";

    final static ConverterName TO_CSV_STRING_LIST = ConverterName.with(TO_CSV_STRING_LIST_STRING);

    private final static String TO_CURRENCY_STRING = "to-currency";

    final static ConverterName TO_CURRENCY = ConverterName.with(TO_CURRENCY_STRING);

    private final static String TO_CURRENCY_CODE_STRING = "to-currency-code";

    final static ConverterName TO_CURRENCY_CODE = ConverterName.with(TO_CURRENCY_CODE_STRING);
    
    private final static String TO_CURRENCY_VALUE_STRING = "to-currency-value";

    final static ConverterName TO_CURRENCY_VALUE = ConverterName.with(TO_CURRENCY_VALUE_STRING);

    private final static String TO_DATE_TIME_SYMBOLS_STRING = "to-date-time-symbols";

    final static ConverterName TO_DATE_TIME_SYMBOLS = ConverterName.with(TO_DATE_TIME_SYMBOLS_STRING);

    private final static String TO_DECIMAL_NUMBER_SYMBOLS_STRING = "to-decimal-number-symbols";

    final static ConverterName TO_DECIMAL_NUMBER_SYMBOLS = ConverterName.with(TO_DECIMAL_NUMBER_SYMBOLS_STRING);

    private final static String TO_ENVIRONMENT_STRING = "to-environment";

    final static ConverterName TO_ENVIRONMENT = ConverterName.with(TO_ENVIRONMENT_STRING);

    private final static String TO_EXPRESSION_STRING = "to-expression";

    final static ConverterName TO_EXPRESSION = ConverterName.with(TO_EXPRESSION_STRING);

    private final static String TO_FORMATTER_SELECTOR_STRING = "to-formatter-selector";

    final static ConverterName TO_FORMATTER_SELECTOR = ConverterName.with(TO_FORMATTER_SELECTOR_STRING);

    private final static String TO_HAS_HOST_ADDRESS_STRING = "to-has-host-address";

    final static ConverterName TO_HAS_HOST_ADDRESS = ConverterName.with(TO_HAS_HOST_ADDRESS_STRING);

    private final static String TO_HOST_ADDRESS_STRING = "to-host-address";

    final static ConverterName TO_HOST_ADDRESS = ConverterName.with(TO_HOST_ADDRESS_STRING);

    private final static String TO_JSON_NODE_STRING = "to-json-node";

    final static ConverterName TO_JSON_NODE = ConverterName.with(TO_JSON_NODE_STRING);

    private final static String TO_LOCALE_STRING = "to-locale";

    final static ConverterName TO_LOCALE = ConverterName.with(TO_LOCALE_STRING);

    private final static String TO_LOCALE_LANGUAGE_TAG_STRING = "to-locale-language-tag";

    final static ConverterName TO_LOCALE_LANGUAGE_TAG = ConverterName.with(TO_LOCALE_LANGUAGE_TAG_STRING);

    private final static String TO_MULTI_LINE_TEXT_STRING = "to-multi-line-text";

    final static ConverterName TO_MULTI_LINE_TEXT = ConverterName.with(TO_MULTI_LINE_TEXT_STRING);

    private final static String TO_NUMBER_STRING = "to-number";

    final static ConverterName TO_NUMBER = ConverterName.with(TO_NUMBER_STRING);

    private final static String TO_PARSER_SELECTOR_STRING = "to-parser-selector";

    final static ConverterName TO_PARSER_SELECTOR = ConverterName.with(TO_PARSER_SELECTOR_STRING);

    private final static String TO_PIPE_STRING_LIST_STRING = "to-pipe-string-list";

    final static ConverterName TO_PIPE_STRING_LIST = ConverterName.with(TO_PIPE_STRING_LIST_STRING);

    private final static String TO_PROPERTIES_STRING = "to-properties";

    final static ConverterName TO_PROPERTIES = ConverterName.with(TO_PROPERTIES_STRING);

    private final static String TO_SEMI_COLON_STRING_LIST_STRING = "to-semi-colon-string-list";

    final static ConverterName TO_SEMI_COLON_STRING_LIST = ConverterName.with(TO_SEMI_COLON_STRING_LIST_STRING);

    private final static String TO_SPREADSHEET_ID_STRING = "to-spreadsheet-id";

    final static ConverterName TO_SPREADSHEET_ID = ConverterName.with(TO_SPREADSHEET_ID_STRING);

    private final static String TO_SPREADSHEET_SELECTION_STRING = "to-spreadsheet-selection";

    final static ConverterName TO_SPREADSHEET_SELECTION = ConverterName.with(TO_SPREADSHEET_SELECTION_STRING);

    private final static String TO_STYLE_STRING = "to-style";

    final static ConverterName TO_STYLE = ConverterName.with(TO_STYLE_STRING);

    private final static String TO_STYLEABLE_STRING = "to-styleable";

    final static ConverterName TO_STYLEABLE = ConverterName.with(TO_STYLEABLE_STRING);

    private final static String TO_TEXT_STRING = "to-text";

    final static ConverterName TO_TEXT = ConverterName.with(TO_TEXT_STRING);

    private final static String TO_TEXT_NODE_STRING = "to-text-node";

    final static ConverterName TO_TEXT_NODE = ConverterName.with(TO_TEXT_NODE_STRING);

    private final static String TO_TSV_STRING_LIST_STRING = "to-tsv-string-list";

    final static ConverterName TO_TSV_STRING_LIST = ConverterName.with(TO_TSV_STRING_LIST_STRING);

    private final static String TO_VALIDATION_CHECKBOX_STRING = "to-validation-checkbox";

    final static ConverterName TO_VALIDATION_CHECKBOX = ConverterName.with(TO_VALIDATION_CHECKBOX_STRING);

    private final static String TO_VALIDATION_CHOICE_STRING = "to-validation-choice";

    final static ConverterName TO_VALIDATION_CHOICE = ConverterName.with(TO_VALIDATION_CHOICE_STRING);

    private final static String TO_VALIDATION_CHOICE_LIST_STRING = "to-validation-choice-list";

    final static ConverterName TO_VALIDATION_CHOICE_LIST = ConverterName.with(TO_VALIDATION_CHOICE_LIST_STRING);
    
    private final static String TO_VALIDATION_ERROR_LIST_STRING = "to-validation-error-list";

    final static ConverterName TO_VALIDATION_ERROR_LIST = ConverterName.with(TO_VALIDATION_ERROR_LIST_STRING);

    private final static String TO_VALIDATOR_SELECTOR_STRING = "to-validator-selector";

    final static ConverterName TO_VALIDATOR_SELECTOR = ConverterName.with(TO_VALIDATOR_SELECTOR_STRING);

    private final static String TO_VALUE_STRING = "to-value";

    final static ConverterName TO_VALUE = ConverterName.with(TO_VALUE_STRING);

    private final static String TO_VALUE_TYPE_STRING = "to-value-type";

    final static ConverterName TO_VALUE_TYPE = ConverterName.with(TO_VALUE_TYPE_STRING);

    private final static String TSV_STRING = "tsv";

    final static ConverterName TSV = ConverterName.with(TSV_STRING);

    private final static String URL_STRING = "url";

    final static ConverterName URL = ConverterName.with(URL_STRING);

    private final static String URL_TO_HYPERLINK_STRING = "url-to-hyperlink";

    final static ConverterName URL_TO_HYPERLINK = ConverterName.with(URL_TO_HYPERLINK_STRING);

    private final static String URL_TO_IMAGE_STRING = "url-to-image";

    final static ConverterName URL_TO_IMAGE = ConverterName.with(URL_TO_IMAGE_STRING);

    private final static String VALUE_STRING = "value";

    final static ConverterName VALUE = ConverterName.with(VALUE_STRING);

    @Override
    public ConverterInfoSet converterInfos() {
        return INFOS;
    }

    // @see SpreadsheetConverters constants
    final static ConverterInfoSet INFOS = ConverterInfoSet.EMPTY.setElements(
        Sets.of(
            converterInfo(BINARY),
            converterInfo(BINARY_TO_TEXT),
            converterInfo(BOOLEAN),
            converterInfo(BOOLEAN_TO_TEXT),
            converterInfo(COLLECTION),
            converterInfo(COLLECTION_TO),
            converterInfo(COLLECTION_TO_LIST),
            converterInfo(COLOR),
            converterInfo(COLOR_TO_NUMBER),
            converterInfo(CSV),
            converterInfo(CURRENCY),
            converterInfo(CURRENCY_CODE_TO_CURRENCY),
            converterInfo(CURRENCY_VALUE_TO),
            converterInfo(CURRENCY_VALUE_TO_NUMBER),
            converterInfo(DATE_TIME),
            converterInfo(DATE_TIME_SYMBOLS),
            converterInfo(DECIMAL_NUMBER_SYMBOLS),
            converterInfo(ENVIRONMENT),
            converterInfo(ENVIRONMENT_TO_BINARY),
            converterInfo(ENVIRONMENT_TO_TEXT),
            converterInfo(ERROR_TO_ERROR),
            converterInfo(ERROR_THROWING),
            converterInfo(ERROR_TO_NUMBER),
            converterInfo(EXPRESSION),
            converterInfo(FORMAT_PATTERN_TO_STRING),
            converterInfo(FORM_AND_VALIDATION),
            converterInfo(TO_SPREADSHEET_SELECTION),
            converterInfo(JSON),
            converterInfo(JSON_NODE_TO),
            converterInfo(LOCALE),
            converterInfo(LOCALE_TO_TEXT),
            converterInfo(LOGGING),
            converterInfo(NET),
            converterInfo(NEVER),
            converterInfo(NULL_TO_NUMBER),
            converterInfo(NUMBER),
            converterInfo(NUMBER_TO_COLOR),
            converterInfo(NUMBER_TO_CURRENCY_VALUE),
            converterInfo(NUMBER_TO_NUMBER),
            converterInfo(NUMBER_TO_TEXT),
            converterInfo(OBJECT_TO_TEXT),
            converterInfo(OPTIONAL_TO),
            converterInfo(PIPE),
            converterInfo(PLUGINS),
            converterInfo(PROPERTIES),
            converterInfo(PROPERTIES_TO_DATE_TIME_SYMBOLS),
            converterInfo(PROPERTIES_TO_DECIMAL_NUMBER_SYMBOLS),
            converterInfo(PROPERTIES_TO_SPREADSHEET_METADATA),
            converterInfo(PROPERTIES_TO_TEXT_STYLE),
            converterInfo(SEMI_COLON_STRING_LIST),
            converterInfo(SIMPLE),
            converterInfo(SPREADSHEET_CELL_SET),
            converterInfo(SPREADSHEET_ID_TO_SPREADSHEET_METADATA),
            converterInfo(SPREADSHEET_METADATA),
            converterInfo(SPREADSHEET_METADATA_TO_TEXT),
            converterInfo(SPREADSHEET_SELECTION),
            converterInfo(SPREADSHEET_SELECTION_TO_SPREADSHEET_SELECTION),
            converterInfo(SPREADSHEET_SELECTION_TO_TEXT),
            converterInfo(STORAGE),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_BINARY),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_CSV),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_ENVIRONMENT),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_EXPRESSION),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_JSON),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_PIPE_STRING_LIST),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_PROPERTIES),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_SEMI_COLON_STRING_LIST),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_TSV),
            converterInfo(STORAGE_BINARY_TO_STORAGE_VALUE_TXT),
            converterInfo(STORAGE_VALUE_INFO_LIST_TO_TEXT),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_CSV),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_ENVIRONMENT),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_EXPRESSION),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_JSON),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_PIPE_STRING_LIST),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_PROPERTIES),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_SEMI_COLON_STRING_LIST),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_TSV),
            converterInfo(STORAGE_VALUE_TO_MULTI_LINE_TEXT_TXT),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_BINARY),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_CSV),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_ENVIRONMENT),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_EXPRESSION),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_JSON),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_MULTI_LINE_TEXT),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_PIPE_STRING_LIST),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_PROPERTIES),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_SEMI_COLON_STRING_LIST),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_TSV),
            converterInfo(STORAGE_VALUE_TO_STORAGE_BINARY_TXT),
            converterInfo(STYLE),
            converterInfo(SYSTEM),
            converterInfo(TEMPLATE),
            converterInfo(TEXT),
            converterInfo(TEXT_NODE),
            converterInfo(TEXT_TO_BINARY),
            converterInfo(TEXT_TO_BOOLEAN_LIST),
            converterInfo(TEXT_TO_BORDER),
            converterInfo(TEXT_TO_CHARSET),
            converterInfo(TEXT_TO_COLOR),
            converterInfo(TEXT_TO_CONVERTER_SELECTOR),
            converterInfo(TEXT_TO_CSV_STRING_LIST),
            converterInfo(TEXT_TO_CURRENCY),
            converterInfo(TEXT_TO_CURRENCY_CODE),
            converterInfo(TEXT_TO_CURRENCY_EXCHANGE_RATER_SELECTOR),
            converterInfo(TEXT_TO_CURRENCY_VALUE),
            converterInfo(TEXT_TO_DATE_LIST),
            converterInfo(TEXT_TO_DATE_TIME_LIST),
            converterInfo(TEXT_TO_EMAIL_ADDRESS),
            converterInfo(TEXT_TO_ENVIRONMENT),
            converterInfo(TEXT_TO_ENVIRONMENT_VALUE_NAME),
            converterInfo(TEXT_TO_ERROR),
            converterInfo(TEXT_TO_EXPRESSION),
            converterInfo(TEXT_TO_EXPRESSION_FUNCTION_SELECTOR),
            converterInfo(TEXT_TO_FLAG),
            converterInfo(TEXT_TO_FORM_NAME),
            converterInfo(TEXT_TO_HAS_HOST_ADDRESS),
            converterInfo(TEXT_TO_HOST_ADDRESS),
            converterInfo(TEXT_TO_INDENTATION),
            converterInfo(TEXT_TO_JSON_NODE),
            converterInfo(TEXT_TO_JSON_POINTER),
            converterInfo(TEXT_TO_JSON_SELECTOR),
            converterInfo(TEXT_TO_LINE_ENDING),
            converterInfo(TEXT_TO_LOCALE),
            converterInfo(TEXT_TO_LOCALE_LANGUAGE_TAG),
            converterInfo(TEXT_TO_LOGGING_LEVEL),
            converterInfo(TEXT_TO_MARGIN),
            converterInfo(TEXT_TO_MEDIA_TYPE),
            converterInfo(TEXT_TO_NUMBER_LIST),
            converterInfo(TEXT_TO_OBJECT),
            converterInfo(TEXT_TO_PADDING),
            converterInfo(TEXT_TO_PATH),
            converterInfo(TEXT_TO_PIPE_STRING_LIST),
            converterInfo(TEXT_TO_PROPERTIES),
            converterInfo(TEXT_TO_SEMI_COLON_STRING_LIST),
            converterInfo(TEXT_TO_SPREADSHEET_COMPARATOR_SELECTOR),
            converterInfo(TEXT_TO_SPREADSHEET_FORMATTER_SELECTOR),
            converterInfo(TEXT_TO_SPREADSHEET_ID),
            converterInfo(TEXT_TO_SPREADSHEET_METADATA),
            converterInfo(TEXT_TO_SPREADSHEET_METADATA_COLOR),
            converterInfo(TEXT_TO_SPREADSHEET_METADATA_PROPERTY_NAME),
            converterInfo(TEXT_TO_SPREADSHEET_NAME),
            converterInfo(TEXT_TO_SPREADSHEET_PARSER_SELECTOR),
            converterInfo(TEXT_TO_SPREADSHEET_SELECTION),
            converterInfo(TEXT_TO_SPREADSHEET_TEXT),
            converterInfo(TEXT_TO_STORAGE_PATH),
            converterInfo(TEXT_TO_STRING_LIST),
            converterInfo(TEXT_TO_TEMPLATE_VALUE_NAME),
            converterInfo(TEXT_TO_TEXT),
            converterInfo(TEXT_TO_TEXT_NODE),
            converterInfo(TEXT_TO_TEXT_STYLE),
            converterInfo(TEXT_TO_TEXT_STYLE_PROPERTY_NAME),
            converterInfo(TEXT_TO_TIME_LIST),
            converterInfo(TEXT_TO_TSV_STRING_LIST),
            converterInfo(TEXT_TO_URL),
            converterInfo(TEXT_TO_URL_FRAGMENT),
            converterInfo(TEXT_TO_URL_QUERY_STRING),
            converterInfo(TEXT_TO_VALIDATION_ERROR),
            converterInfo(TEXT_TO_VALIDATOR_SELECTOR),
            converterInfo(TEXT_TO_VALUE_TYPE),
            converterInfo(TEXT_TO_WEB_COLOR_NAME),
            converterInfo(TEXT_TO_ZONE_OFFSET),
            converterInfo(TO_BINARY),
            converterInfo(TO_BOOLEAN),
            converterInfo(TO_COLOR),
            converterInfo(TO_COLOR_PROPERTIES),
            converterInfo(TO_CSV_STRING_LIST),
            converterInfo(TO_CURRENCY),
            converterInfo(TO_CURRENCY_CODE),
            converterInfo(TO_CURRENCY_VALUE),
            converterInfo(TO_DATE_TIME_SYMBOLS),
            converterInfo(TO_DECIMAL_NUMBER_SYMBOLS),
            converterInfo(TO_ENVIRONMENT),
            converterInfo(TO_EXPRESSION),
            converterInfo(TO_FORMATTER_SELECTOR),
            converterInfo(TO_HAS_HOST_ADDRESS),
            converterInfo(TO_HOST_ADDRESS),
            converterInfo(TO_JSON_NODE),
            converterInfo(TO_LOCALE),
            converterInfo(TO_LOCALE_LANGUAGE_TAG),
            converterInfo(TO_MULTI_LINE_TEXT),
            converterInfo(TO_NUMBER),
            converterInfo(TO_PARSER_SELECTOR),
            converterInfo(TO_PIPE_STRING_LIST),
            converterInfo(TO_PROPERTIES),
            converterInfo(TO_SEMI_COLON_STRING_LIST),
            converterInfo(TO_STYLE),
            converterInfo(TO_SPREADSHEET_ID),
            converterInfo(TO_STYLEABLE),
            converterInfo(TO_TEXT),
            converterInfo(TO_TEXT_NODE),
            converterInfo(TO_TSV_STRING_LIST),
            converterInfo(TO_VALIDATION_CHECKBOX),
            converterInfo(TO_VALIDATION_CHOICE),
            converterInfo(TO_VALIDATION_CHOICE_LIST),
            converterInfo(TO_VALIDATION_ERROR_LIST),
            converterInfo(TO_VALIDATOR_SELECTOR),
            converterInfo(TO_VALUE),
            converterInfo(TO_VALUE_TYPE),
            converterInfo(TSV),
            converterInfo(URL),
            converterInfo(URL_TO_HYPERLINK),
            converterInfo(URL_TO_IMAGE),
            converterInfo(VALUE)
        )
    );

    /**
     * Helper that creates a {@link ConverterInfo} from the given {@link ConverterName} and {@link SpreadsheetConvertersConverterProviders#BASE_URL}.
     */
    private static ConverterInfo converterInfo(final ConverterName name) {
        return ConverterInfo.with(
            BASE_URL.appendPath(
                UrlPath.parse(
                    name.value()
                )
            ),
            name
        );
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }

    // TreePrintable....................................................................................................

    @Override
    public void printTree(final IndentingPrinter printer) {
        printer.println(this.getClass().getSimpleName());

        printer.indent();
        {
            TreePrintable.printTreeOrToString(
                this.converterInfos(),
                printer
            );
        }
        printer.outdent();
    }
}
