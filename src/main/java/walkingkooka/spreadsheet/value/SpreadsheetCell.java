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

package walkingkooka.spreadsheet.value;

import walkingkooka.CanBeEmpty;
import walkingkooka.Cast;
import walkingkooka.ToStringBuilder;
import walkingkooka.UsesToStringBuilder;
import walkingkooka.collect.list.CsvStringList;
import walkingkooka.collect.list.HasCsvStringList;
import walkingkooka.collect.list.HasTsvStringList;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.list.TsvStringList;
import walkingkooka.currency.CanHaveCurrencyValue;
import walkingkooka.currency.CurrencyCode;
import walkingkooka.currency.CurrencyCodeLanguageTagContext;
import walkingkooka.currency.CurrencyExchangeRater;
import walkingkooka.currency.HasOptionalCurrency;
import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.currency.provider.HasOptionalCurrencyExchangeRaterSelector;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.datetime.HasOptionalDateTimeSymbols;
import walkingkooka.locale.LocaleLanguageTag;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.math.HasOptionalDecimalNumberSymbols;
import walkingkooka.net.header.HasContentType;
import walkingkooka.net.header.MediaType;
import walkingkooka.net.http.server.hateos.HateosResource;
import walkingkooka.spreadsheet.format.provider.HasOptionalSpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.parser.provider.HasOptionalSpreadsheetParserSelector;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.CanReplaceReferences;
import walkingkooka.spreadsheet.reference.HasSpreadsheetReference;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.text.HasText;
import walkingkooka.text.Indentation;
import walkingkooka.text.LineEnding;
import walkingkooka.text.printer.IndentingPrinter;
import walkingkooka.text.printer.Printer;
import walkingkooka.text.printer.Printers;
import walkingkooka.text.printer.TreePrintable;
import walkingkooka.tree.expression.Expression;
import walkingkooka.tree.expression.ExpressionNumberKind;
import walkingkooka.tree.expression.HasExpression;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.JsonObject;
import walkingkooka.tree.json.JsonPropertyName;
import walkingkooka.tree.json.marshall.JsonNodeContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeMarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeMarshallable;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContexts;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallException;
import walkingkooka.tree.json.patch.Patchable;
import walkingkooka.tree.text.HasTextNode;
import walkingkooka.tree.text.HasTextStyle;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.util.HasOptionalLocale;
import walkingkooka.validation.HasOptionalValueType;
import walkingkooka.validation.HasValidationPromptValue;
import walkingkooka.validation.ValidationPromptValue;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.provider.HasOptionalValidatorSelector;
import walkingkooka.validation.provider.ValidatorSelector;

import java.math.MathContext;
import java.util.Collection;
import java.util.Comparator;
import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * A spreadsheet cell including its formula, and other attributes such as format, text properties(styling) and more.
 */
public final class SpreadsheetCell implements CanBeEmpty,
    CanHaveCurrencyValue,
    CanReplaceReferences<SpreadsheetCell>,
    HasContentType,
    HasCsvStringList,
    HasTsvStringList,
    HasOptionalCurrency,
    HasOptionalCurrencyExchangeRaterSelector,
    HasOptionalDateTimeSymbols,
    HasOptionalDecimalNumberSymbols,
    HasExpression,
    HasOptionalLocale,
    HasOptionalSpreadsheetFormatterSelector,
    HasOptionalSpreadsheetParserSelector,
    HasOptionalValidatorSelector,
    HasOptionalValueType,
    HasSpreadsheetCell,
    HasSpreadsheetReference<SpreadsheetCellReference>,
    HasTextNode,
    HasTextStyle,
    HasText,
    HasValidationPromptValue,
    HateosResource<SpreadsheetCellReference>,
    JsonNodeMarshallable<JsonNodeMarshallContext>,
    Patchable<SpreadsheetCell>,
    TreePrintable,
    UsesToStringBuilder {

    /**
     * A {@link Comparator} that only uses the {@link SpreadsheetCell#reference()}.
     */
    public static final Comparator<SpreadsheetCell> REFERENCE_COMPARATOR = Comparator.comparing(SpreadsheetCell::reference);

    /**
     * Holds an absent {@link CurrencyExchangeRaterSelector}.
     */
    public final static Optional<CurrencyExchangeRaterSelector> NO_CURRENCY_EXCHANGE_RATER = NO_CURRENCY_EXCHANGE_RATER_SELECTOR;

    /**
     * Holds an absent {@link DateTimeSymbols}
     */
    public final static Optional<DateTimeSymbols> NO_DATETIME_SYMBOLS = Optional.empty();

    /**
     * Holds an absent {@link DateTimeSymbols}
     */
    public final static Optional<DecimalNumberSymbols> NO_DECIMAL_NUMBER_SYMBOLS = Optional.empty();

    /**
     * Holds an absent {@link SpreadsheetFormatterSelector}.
     */
    public final static Optional<SpreadsheetFormatterSelector> NO_FORMATTER = Optional.empty();

    /**
     * No {@link Locale}.
     */
    public final static Optional<Locale> NO_LOCALE = Optional.empty();

    /**
     * Holds an absent {@link TextNode}.
     */
    public final static Optional<TextNode> NO_OUTPUT = Optional.empty();

    /**
     * Holds an absent {@link SpreadsheetParserSelector}.
     */
    public final static Optional<SpreadsheetParserSelector> NO_PARSER = Optional.empty();

    /**
     * An empty {@link TextStyle}.
     */
    public final static TextStyle NO_STYLE = TextStyle.EMPTY;

    /**
     * No validator has been defined for this cell.
     */
    public final static Optional<ValidatorSelector> NO_VALIDATOR = Optional.empty();

    /**
     * Factory that creates a new {@link SpreadsheetCell}
     */
    public static SpreadsheetCell with(final SpreadsheetCellReference reference,
                                       final SpreadsheetFormula formula) {
        return new SpreadsheetCell(
            checkReference(reference),
            checkFormula(formula),
            NO_CURRENCY,
            NO_CURRENCY_EXCHANGE_RATER_SELECTOR,
            NO_DATETIME_SYMBOLS,
            NO_DECIMAL_NUMBER_SYMBOLS,
            NO_FORMATTER,
            NO_LOCALE,
            NO_OUTPUT,
            NO_PARSER,
            NO_STYLE,
            NO_VALIDATOR
        );
    }

    /**
     * Private ctor
     */
    private SpreadsheetCell(final SpreadsheetCellReference reference,
                            final SpreadsheetFormula formula,
                            final Optional<Currency> currency,
                            final Optional<CurrencyExchangeRaterSelector> currencyExchangeRater,
                            final Optional<DateTimeSymbols> dateTimeSymbols,
                            final Optional<DecimalNumberSymbols> decimalNumberSymbols,
                            final Optional<SpreadsheetFormatterSelector> formatter,
                            final Optional<Locale> locale,
                            final Optional<TextNode> output,
                            final Optional<SpreadsheetParserSelector> parser,
                            final TextStyle style,
                            final Optional<ValidatorSelector> validator) {
        super();

        this.reference = reference;
        this.formula = formula;
        
        this.currency = currency;
        this.currencyExchangeRater = currencyExchangeRater;
        this.dateTimeSymbols = dateTimeSymbols;
        this.decimalNumberSymbols = decimalNumberSymbols;
        this.locale = locale;
        this.formatter = formatter;
        this.output = output;
        this.parser = parser;
        this.style = style;
        this.validator = validator;
    }

    // HasId ...........................................................................................................

    @Override
    public Optional<SpreadsheetCellReference> id() {
        return Optional.of(this.reference());
    }

    @Override
    public String hateosLinkId() {
        return this.reference().hateosLinkId();
    }

    // HasSpreadsheetReference..........................................................................................

    @Override
    public SpreadsheetCellReference reference() {
        return this.reference;
    }

    public SpreadsheetCell setReference(final SpreadsheetCellReference reference) {
        return this.reference.equals(reference) ?
            this :
            this.replace(
                checkReference(reference),
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                this.parser,
                this.style,
                this.validator
            );
    }

    private static SpreadsheetCellReference checkReference(final SpreadsheetCellReference reference) {
        return Objects.requireNonNull(reference, "reference")
            .toRelative();
    }

    /**
     * The reference that identifies this cell.
     */
    private final SpreadsheetCellReference reference;

    // formula .........................................................................................................

    public SpreadsheetFormula formula() {
        return this.formula;
    }

    public SpreadsheetCell setFormula(final SpreadsheetFormula formula) {
        final SpreadsheetFormula formula1 = checkFormula(formula);
        return this.formula.equals(formula1) ?
            this :
            this.replace(
                this.reference,
                formula1,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                this.parser,
                this.style,
                this.validator
            );
    }

    /**
     * The formula that appears in this cell.
     */
    private final SpreadsheetFormula formula;

    /**
     * Verifies that the {@link SpreadsheetFormula#value()} is not a {@link Collection}. Collections will be turned into a
     * {@link SpreadsheetError} with {@link SpreadsheetErrorKind#VALUE}.
     */
    private static SpreadsheetFormula checkFormula(final SpreadsheetFormula formula) {
        Objects.requireNonNull(formula, "formula");

        // if value is a List formula should have an ERROR of #VALUE!
        return formula.setValue(
            formula.value()
                .map(v -> v instanceof Collection ?
                    SpreadsheetErrorKind.VALUE.spreadsheetError().setValue(
                        Optional.of(v)
                    ) :
                    v
                )
        );
    }

    // currency..................................................................................................

    @Override
    public Optional<Currency> currency() {
        return this.currency;
    }

    /**
     * Returns a {@link SpreadsheetCell} with the given {@link Currency}. If the formula has a token or
     * expression they will be cleared.
     */
    public SpreadsheetCell setCurrency(final Optional<Currency> currency) {
        return this.currency.equals(currency) ?
            this :
            this.replace(
                this.reference,
                this.formula,
                Objects.requireNonNull(currency, "currency"),
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                this.parser,
                this.style,
                this.validator
            );
    }

    /**
     * An optional {@link Currency} which will override the default {@link Currency}.
     */
    private final Optional<Currency> currency;

    // currencyExchangeRater............................................................................................

    public Optional<CurrencyExchangeRaterSelector> currencyExchangeRater() {
        return this.currencyExchangeRater;
    }

    /**
     * Returns a {@link SpreadsheetCell} with the given {@link CurrencyExchangeRaterSelector}. If the formula has a token or
     * expression they will be cleared.
     */
    public SpreadsheetCell setCurrencyExchangeRater(final Optional<CurrencyExchangeRaterSelector> currencyExchangeRater) {
        return this.currencyExchangeRater.equals(currencyExchangeRater) ?
            this :
            this.replace(
                this.reference,
                this.formula,
                this.currency,
                Objects.requireNonNull(currencyExchangeRater, "currencyExchangeRater"),
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                this.parser,
                this.style,
                this.validator
            );
    }

    /**
     * An optional {@link CurrencyExchangeRaterSelector} which will override the default {@link CurrencyExchangeRaterSelector}.
     */
    private final Optional<CurrencyExchangeRaterSelector> currencyExchangeRater;

    // HasOptionalCurrencyExchangeRaterSelector.........................................................................

    @Override
    public Optional<CurrencyExchangeRaterSelector> currencyExchangeRaterSelector() {
        return this.currencyExchangeRater;
    }
    
    // dateTimeSymbols..................................................................................................

    @Override
    public Optional<DateTimeSymbols> dateTimeSymbols() {
        return this.dateTimeSymbols;
    }

    /**
     * Returns a {@link SpreadsheetCell} with the given {@link DateTimeSymbols}. If the formula has a token or
     * expression they will be cleared.
     */
    public SpreadsheetCell setDateTimeSymbols(final Optional<DateTimeSymbols> dateTimeSymbols) {
        return this.dateTimeSymbols.equals(dateTimeSymbols) ?
            this :
            this.replace(
                this.reference,
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                Objects.requireNonNull(dateTimeSymbols, "dateTimeSymbols"),
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                this.parser,
                this.style,
                this.validator
            );
    }

    /**
     * An optional {@link DateTimeSymbols} which will override the default {@link DateTimeSymbols}.
     */
    private final Optional<DateTimeSymbols> dateTimeSymbols;

    // decimalNumberSymbols..................................................................................................

    @Override
    public Optional<DecimalNumberSymbols> decimalNumberSymbols() {
        return this.decimalNumberSymbols;
    }

    /**
     * Returns a {@link SpreadsheetCell} with the given {@link DecimalNumberSymbols}. If the formula has a token or
     * expression they will be cleared.
     */
    public SpreadsheetCell setDecimalNumberSymbols(final Optional<DecimalNumberSymbols> decimalNumberSymbols) {
        return this.decimalNumberSymbols.equals(decimalNumberSymbols) ?
            this :
            this.replace(
                this.reference,
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                Objects.requireNonNull(decimalNumberSymbols, "decimalNumberSymbols"),
                this.formatter,
                this.locale,
                this.parser,
                this.style,
                this.validator
            );
    }

    /**
     * An optional {@link DecimalNumberSymbols} which will override the default {@link DecimalNumberSymbols}.
     */
    private final Optional<DecimalNumberSymbols> decimalNumberSymbols;

    // formatter........................................................................................................

    public Optional<SpreadsheetFormatterSelector> formatter() {
        return this.formatter;
    }

    public SpreadsheetCell setFormatter(final Optional<SpreadsheetFormatterSelector> formatter) {
        return this.formatter.equals(formatter) ?
            this :
            this.replace(
                this.reference,
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                Objects.requireNonNull(formatter, "formatter"),
                this.locale,
                this.parser,
                this.style,
                this.validator
            );
    }

    /**
     * Used to format the output of the cell's formula.
     */
    private final Optional<SpreadsheetFormatterSelector> formatter;

    // HasOptionalSpreadsheetFormatterSelector..........................................................................

    @Override
    public Optional<SpreadsheetFormatterSelector> formatterSelector() {
        return this.formatter();
    }

    // locale...........................................................................................................

    @Override
    public Optional<Locale> locale() {
        return this.locale;
    }

    public SpreadsheetCell setLocale(final Optional<Locale> locale) {
        return this.locale.equals(locale) ?
            this :
            this.replace(
                this.reference,
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                Objects.requireNonNull(locale, "locale"),
                this.parser,
                this.style,
                this.validator
            );
    }

    private final Optional<Locale> locale;

    // output ..........................................................................................................

    public Optional<TextNode> output() {
        return this.output;
    }

    public SpreadsheetCell setOutput(final Optional<TextNode> output) {
        Objects.requireNonNull(output, "output");

        final Optional<TextNode> outputRoot = output.map(TextNode::root);
        return this.output.equals(outputRoot) ?
            this :
            // all other would be setters should call #replace which also clears #output
            new SpreadsheetCell(
                this.reference,
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                outputRoot,
                this.parser,
                this.style,
                this.validator
            );
    }

    /**
     * A cached form of the cell output or formatted value after the formula is executed.
     */
    private final Optional<TextNode> output;

    // parser...........................................................................................................

    public Optional<SpreadsheetParserSelector> parser() {
        return this.parser;
    }

    /**
     * Returns a {@link SpreadsheetCell} with the given {@link SpreadsheetParserSelector}. If the formula has a token or
     * expression they will be cleared.
     */
    public SpreadsheetCell setParser(final Optional<SpreadsheetParserSelector> parser) {
        return this.parser.equals(parser) ?
            this :
            this.replace(
                this.reference,
                this.formula.setToken(SpreadsheetFormula.NO_TOKEN)
                    .setText(this.formula.text()),
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                Objects.requireNonNull(parser, "parser"),
                this.style,
                this.validator
            );
    }

    /**
     * A {@link SpreadsheetParserSelector} which will be used to parse and validate a formula
     */
    private final Optional<SpreadsheetParserSelector> parser;

    // HasOptionalSpreadsheetParserSelector.............................................................................

    @Override
    public Optional<SpreadsheetParserSelector> parserSelector() {
        return this.parser();
    }

    // style ...........................................................................................................

    public TextStyle style() {
        return this.style;
    }

    public SpreadsheetCell setStyle(final TextStyle style) {
        return this.style.equals(style) ?
            this :
            this.replace(
                this.reference,
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                this.parser,
                Objects.requireNonNull(style, "style"),
                this.validator
            );
    }

    /**
     * The cell style that is used to format the output of the formula.
     */
    private final TextStyle style;

    // HasTextStyle.....................................................................................................

    @Override
    public TextStyle textStyle() {
        return this.style;
    }

    // validator........................................................................................................

    public Optional<ValidatorSelector> validator() {
        return this.validator;
    }

    public SpreadsheetCell setValidator(final Optional<ValidatorSelector> validator) {
        return this.validator.equals(validator) ?
            this :
            this.replace(
                reference,
                this.formula,
                this.currency,
                this.currencyExchangeRater,
                this.dateTimeSymbols,
                this.decimalNumberSymbols,
                this.formatter,
                this.locale,
                this.parser,
                this.style,
                Objects.requireNonNull(validator, "validator")
            );
    }

    /**
     * An optional validator this cell.
     */
    private final Optional<ValidatorSelector> validator;

    // HasOptionalValidatorSelector.....................................................................................

    @Override
    public Optional<ValidatorSelector> validatorSelector() {
        return this.validator;
    }

    // HasValidationPromptValue.........................................................................................

    @Override
    public Optional<ValidationPromptValue> validationPromptValue() {
        return this.formula.validationPromptValue();
    }

    // HasOptionalValueType.............................................................................................

    @Override
    public Optional<ValueType> valueType() {
        return this.formula.valueType();
    }

    // replace..........................................................................................................

    /**
     * Replacing any of the properties other than output will clear ouptput
     */
    private SpreadsheetCell replace(final SpreadsheetCellReference reference,
                                    final SpreadsheetFormula formula,
                                    final Optional<Currency> currency,
                                    final Optional<CurrencyExchangeRaterSelector> currencyExchangeRater,
                                    final Optional<DateTimeSymbols> dateTimeSymbols,
                                    final Optional<DecimalNumberSymbols> decimalNumberSymbols,
                                    final Optional<SpreadsheetFormatterSelector> formatter,
                                    final Optional<Locale> locale,
                                    final Optional<SpreadsheetParserSelector> parser,
                                    final TextStyle style,
                                    final Optional<ValidatorSelector> validator) {
        return new SpreadsheetCell(
            reference,
            formula,
            currency,
            currencyExchangeRater,
            dateTimeSymbols,
            decimalNumberSymbols,
            formatter,
            locale,
            NO_OUTPUT,
            parser,
            style,
            validator
        );
    }

    // CanBeEmpty ......................................................................................................

    /**
     * A {@link SpreadsheetCell} is empty if it has no formula, no format or parse patterns and no style.
     */
    @Override
    public boolean isEmpty() {
        return this.formula.isEmpty() &&
            this.currency.isEmpty() &&
            this.currencyExchangeRater.isEmpty() &&
            this.dateTimeSymbols.isEmpty() &&
            this.decimalNumberSymbols.isEmpty() &&
            this.formatter.isEmpty() &&
            this.locale.isEmpty() &&
            this.parser.isEmpty() &&
            this.style.isEmpty() &&
            this.validator.isEmpty();
    }

    // replaceReferences................................................................................................

    /**
     * Accepts a mapper which may be used to update the {@link #reference()} and {@link SpreadsheetFormula}.
     */
    @Override
    public SpreadsheetCell replaceReferences(final Function<SpreadsheetCellReference, Optional<SpreadsheetCellReference>> mapper) {
        Objects.requireNonNull(mapper, "mapper");

        final SpreadsheetCellReference cell = this.reference();
        return this.setReference(
            mapper.apply(this.reference())
                .orElseThrow(
                    () -> new IllegalArgumentException("Mapper returned nothing for " + cell)
                )
        ).setFormula(
            this.formula()
                .replaceReferences(mapper)
        );
    }

    // Patchable.......................................................................................................

    /**
     * Patches the given {@link SpreadsheetCell}. The cell and output properties cannot be updated via a patch.
     */
    @Override
    public SpreadsheetCell patch(final JsonNode json,
                                 final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(json, "json");
        Objects.requireNonNull(context, "context");

        SpreadsheetCell patched = this;

        for (final JsonNode propertyAndValue : json.objectOrFail().children()) {
            final JsonPropertyName propertyName = propertyAndValue.name();
            switch (propertyName.value()) {
                case CURRENCY_PROPERTY_STRING:
                    patched = patched.setCurrency(
                        context.unmarshallOptional(
                            propertyAndValue,
                            Currency.class
                        )
                    );
                    break;
                case CURRENCY_EXCHANGE_RATER_PROPERTY_STRING:
                    patched = patched.setCurrencyExchangeRater(
                        context.unmarshallOptional(
                            propertyAndValue,
                            CurrencyExchangeRaterSelector.class
                        )
                    );
                    break;
                case DATE_TIME_SYMBOLS_PROPERTY_STRING:
                    patched = patched.setDateTimeSymbols(
                        context.unmarshallOptional(
                            propertyAndValue,
                            DateTimeSymbols.class
                        )
                    );
                    break;
                case DECIMAL_NUMBER_SYMBOLS_PROPERTY_STRING:
                    patched = patched.setDecimalNumberSymbols(
                        context.unmarshallOptional(
                            propertyAndValue,
                            DecimalNumberSymbols.class
                        )
                    );
                    break;
                case FORMATTER_PROPERTY_STRING:
                    patched = patched.setFormatter(
                        context.unmarshallOptional(
                            propertyAndValue,
                            SpreadsheetFormatterSelector.class
                        )
                    );
                    break;
                case FORMULA_PROPERTY_STRING:
                    patched = patched.setFormula(
                        patched.formula()
                            .patch(
                                propertyAndValue,
                                context
                            )
                    );
                    break;
                case LOCALE_PROPERTY_STRING:
                    patched = patched.setLocale(
                        context.unmarshallOptional(
                            propertyAndValue,
                            Locale.class
                        )
                    );
                    break;
                case PARSER_PROPERTY_STRING:
                    patched = patched.setParser(
                        context.unmarshallOptional(
                            propertyAndValue,
                            SpreadsheetParserSelector.class
                        )
                    );
                    break;
                case STYLE_PROPERTY_STRING:
                    patched = patched.setStyle(
                        patched.style()
                            .patch(
                                propertyAndValue,
                                context
                            )
                    );
                    break;
                case VALIDATOR_PROPERTY_STRING:
                    patched = patched.setValidator(
                        context.unmarshallOptional(
                            propertyAndValue,
                            ValidatorSelector.class
                        )
                    );
                    break;
                case REFERENCE_PROPERTY_STRING:
                case OUTPUT_PROPERTY_STRING:
                    Patchable.invalidPropertyPresent(propertyName, propertyAndValue);
                    break;
                default:
                    Patchable.unknownPropertyPresent(propertyName, propertyAndValue);
                    break;
            }
        }

        return patched;
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a {@link Currency}.
     */
    public JsonNode currencyPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            CURRENCY_PROPERTY,
            context.marshallOptional(this.currency)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a {@link CurrencyExchangeRater}.
     */
    public JsonNode currencyExchangeRaterPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            CURRENCY_EXCHANGE_RATER_PROPERTY,
            context.marshallOptional(this.currencyExchangeRater)
        );
    }
    
    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a {@link DateTimeSymbols}.
     */
    public JsonNode dateTimeSymbolsPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            DATE_TIME_SYMBOLS_PROPERTY,
            context.marshallOptional(this.dateTimeSymbols)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a {@link DecimalNumberSymbols}.
     */
    public JsonNode decimalNumberSymbolsPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            DECIMAL_NUMBER_SYMBOLS_PROPERTY,
            context.marshallOptional(this.decimalNumberSymbols)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a formatter.
     */
    public JsonNode formatterPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            FORMATTER_PROPERTY,
            context.marshallOptional(this.formatter)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)}.
     */
    public JsonNode formulaPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            FORMULA_PROPERTY,
            context.marshall(this.formula)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a {@link Locale}.
     */
    public JsonNode localePatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            LOCALE_PROPERTY,
            context.marshallOptional(this.locale)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a parse-pattern.
     */
    public JsonNode parserPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            PARSER_PROPERTY,
            context.marshallOptional(this.parser)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to
     * patch a style
     */
    public JsonNode stylePatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            STYLE_PROPERTY,
            this.style.textStylePatch(context)
        );
    }

    /**
     * Creates a {@link JsonNode} patch that may be used by {@link #patch(JsonNode, JsonNodeUnmarshallContext)} to patch
     * a {@link ValidatorSelector}.
     */
    public JsonNode validatorPatch(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return this.makePatch(
            VALIDATOR_PROPERTY,
            context.marshallOptional(this.validator)
        );
    }

    private JsonNode makePatch(final JsonPropertyName propertyName,
                               final JsonNode value) {
        return JsonNode.object()
            .set(
                propertyName,
                value
            ).setName(
                JsonPropertyName.with(
                    this.reference()
                        .toString()
                )
            );
    }

    // HasText..........................................................................................................

    /**
     * Returns a CSV record with ALL cell properties. Empty or missing properties will have empty tokens.
     * Most properties are converted to text (they implement {@link HasText#text()}, except for
     * {@link SpreadsheetFormula#valueType()} and {@link SpreadsheetCell#output()}.
     * <br>
     * This text will be used by various save history tokens to serialize a complete cell.
     */
    @Override
    public String text() {
        return this.csvStringList()
            .text();
    }

    // HasCsvStringList.................................................................................................

    @Override
    public CsvStringList csvStringList() {
        return CsvStringList.EMPTY.setElements(
            this.toStringList(SpreadsheetCell::toCsv)
        );
    }

    private static String toCsv(final Optional<?> has) {
        return has.map(
            (Object h) -> ((HasCsvStringList)h).csvStringList()
                .text()
        ).orElse("");
    }

    // HasTsvStringList.................................................................................................

    @Override
    public TsvStringList tsvStringList() {
        return TsvStringList.EMPTY.setElements(
            this.toStringList(SpreadsheetCell::toTsv)
        );
    }

    private static String toTsv(final Optional<?> has) {
        return has.map(
            (Object h) -> ((HasTsvStringList) h).tsvStringList()
                .text()
        ).orElse("");
    }

    private List<String> toStringList(final Function<Optional<?>, String> property) {
        final SpreadsheetFormula formula = this.formula;

        return Lists.of(
            this.reference()
                .text(), // cell reference
            formula.text(),
            this.currency.map(Currency::toString)
                .orElse(""),
            toText(this.currencyExchangeRater),
            property.apply(this.dateTimeSymbols),
            property.apply(this.decimalNumberSymbols),
            toText(this.formatter),
            this.locale.map(Locale::toLanguageTag)
                .orElse(""),
            toJsonText(this.output),
            toText(this.parser),
            this.style.text(),
            toText(this.validator),
            toJsonText(
                formula.value()
            ),
            toText(
                formula.valueType()
            )
        );
    }

    private static String toJsonText(final Optional<?> value) {
        String json = "";

        if (value.isPresent()) {
            final JsonNode jsonNode = MARSHALL_CONTEXT.marshallWithType(value.get());

            final StringBuilder builder = new StringBuilder();
            final Printer printer = Printers.stringBuilder(
                builder,
                LineEnding.NONE
            );

            jsonNode.printJson(
                printer.indenting(Indentation.EMPTY)
            );

            json = builder.toString();
        }

        return json;
    }

    /**
     * The {@link SpreadsheetFormula#value()} and {@link #output()} will both be marshalled to JSON
     * before being included in the CSV {@link #text()}.
     */
    private final static JsonNodeMarshallContext MARSHALL_CONTEXT = JsonNodeMarshallContexts.basic();

    /**
     * Converts the {@link Optional} holding {@link HasText} into a token or returns an empty string.
     */
    private static String toText(final Optional<? extends HasText> hasText) {
        return hasText.map(HasText::text)
            .orElse("");
    }

    // parse............................................................................................................

    /**
     * Parses the CSV text back into a {@link SpreadsheetCell}. This is the inverse of {@link #text()}.
     */
    public static SpreadsheetCell parse(final String csv) {
        Objects.requireNonNull(csv, "csv");

        final CsvStringList list = CsvStringList.parse(csv);

        final int count = list.size();
        if (14 != count) {
            throw new IllegalArgumentException("Expected 14 tokens but got " + count);
        }

        final SpreadsheetCellReference cell = SpreadsheetSelection.parseCell(
            list.get(0)
        );

        SpreadsheetFormula formula = SpreadsheetFormula.EMPTY.setText(
            list.get(1)
        );

        final Optional<Currency> currency = parseCellComponent(
            list.get(2),
            Currency::getInstance
        );

        final Optional<CurrencyExchangeRaterSelector> currencyExchangeRater = parseCellComponent(
            list.get(3),
            CurrencyExchangeRaterSelector::parse
        );

        final Optional<DateTimeSymbols> dateTimeSymbols = parseCellComponent(
            list.get(4),
            DateTimeSymbols::parse
        );

        final Optional<DecimalNumberSymbols> decimalNumberSymbols = parseCellComponent(
            list.get(5),
            DecimalNumberSymbols::parse
        );

        final Optional<SpreadsheetFormatterSelector> formatter = parseCellComponent(
            list.get(6),
            SpreadsheetFormatterSelector::parse
        );

        final Optional<Locale> locale = parseCellComponent(
            list.get(7),
            Locale::forLanguageTag
        );

        final Optional<TextNode> output = unmarshallCellComponentWithType(
            list.get(8)
        );

        final Optional<SpreadsheetParserSelector> parser = parseCellComponent(
            list.get(9),
            SpreadsheetParserSelector::parse
        );

        final TextStyle style = TextStyle.parse(
            list.get(10)
        );

        final Optional<ValidatorSelector> validator = parseCellComponent(
            list.get(11),
            ValidatorSelector::parse
        );

        final Optional<Object> value = unmarshallCellComponentWithType(
            list.get(12)
        );

        final Optional<ValueType> valueType = parseCellComponent(
            list.get(13),
            ValueType::parseOrFail
        );

        return cell.setFormula(
                formula.setValueType(valueType)
                    .setValue(value)
            ).setCurrency(currency)
            .setCurrencyExchangeRater(currencyExchangeRater)
            .setDateTimeSymbols(dateTimeSymbols)
            .setDecimalNumberSymbols(decimalNumberSymbols)
            .setFormatter(formatter).setLocale(locale)
            .setParser(parser)
            .setStyle(style)
            .setValidator(validator)
            .setOutput(output); // must be last otherwse other components will be cleared.
    }

    private static <TT> Optional<TT> parseCellComponent(final String text,
                                                        final Function<String, TT> componentParser) {
        return Optional.ofNullable(
            text.isEmpty() ?
                null :
                componentParser.apply(text)
        );
    }

    private static <TT> Optional<TT> unmarshallCellComponentWithType(final String text) {
        return Optional.ofNullable(
            text.isEmpty() ?
                null :
                UNMARSHALL_CONTEXT.unmarshallWithType(
                    JsonNode.parse(text)
                )
        );
    }

    private final static JsonNodeUnmarshallContext UNMARSHALL_CONTEXT = JsonNodeUnmarshallContexts.basic(
        ExpressionNumberKind.BIG_DECIMAL,
        (String name) -> {
            throw new UnsupportedOperationException();
        }, // CanParseEnvironmentValueName
        new CurrencyCodeLanguageTagContext() {
            @Override
            public Optional<Currency> currencyForCurrencyCode(final CurrencyCode currencyCode) {
                return Optional.ofNullable(
                    Currency.getInstance(
                        currencyCode.value())
                );
            }

            @Override
            public Optional<Locale> localeForLanguageTag(final LocaleLanguageTag languageTag) {
                return Optional.of(
                    Locale.forLanguageTag(
                        languageTag.value()
                    )
                );
            }
        },
        MathContext.UNLIMITED
    );

    // TreePrintable....................................................................................................

    @Override
    public void printTree(final IndentingPrinter printer) {
        printer.println("Cell " + this.reference());
        printer.indent();
        {
            this.formula.printTree(printer);

            this.printTreeLabel(
                "currency",
                this.currency,
                printer
            );

            this.printTreeLabel(
                "currencyExchangeRater",
                this.currencyExchangeRater,
                printer
            );

            this.printTreeLabel(
                "dateTimeSymbols",
                this.dateTimeSymbols,
                printer
            );

            this.printTreeLabel(
                "decimalNumberSymbols",
                this.decimalNumberSymbols,
                printer
            );

            this.printTreeLabel(
                "formatter",
                this.formatter,
                printer
            );

            this.printTreeLabel(
                "locale",
                this.locale,
                printer
            );

            this.printTreeLabel(
                "output",
                this.output,
                printer
            );

            this.printTreeLabel(
                "parser",
                this.parser,
                printer
            );

            final TextStyle style = this.style;
            if (style.isNotEmpty()) {
                this.printTreeLabel(
                    "style",
                    style,
                    printer
                );
            }

            this.printTreeLabel(
                "validator",
                this.validator,
                printer
            );
        }
        printer.outdent();
    }

    private void printTreeLabel(final String label,
                                final Optional<?> value,
                                final IndentingPrinter printer) {
        if (value.isPresent()) {
            this.printTreeLabel(
                label,
                value.get(),
                printer
            );
        }
    }

    private void printTreeLabel(final String label,
                                final Object value,
                                final IndentingPrinter printer) {
        printer.print(label);
        printer.println(":");

        printer.indent();
        {
            TreePrintable.printTreeOrToString(
                value,
                printer
            );
        }
        printer.outdent();
    }

    // JsonNodeContext...................................................................................................

    /**
     * Factory that creates a {@link SpreadsheetCell} parse a {@link JsonNode}.
     */
    static SpreadsheetCell unmarshall(final JsonNode jsonNode,
                                      final JsonNodeUnmarshallContext context) {
        Objects.requireNonNull(jsonNode, "jsonNode");
        Objects.requireNonNull(context, "context");

        SpreadsheetCell cell = null;

        for (final JsonNode child : jsonNode.objectOrFail().children()) {
            final JsonPropertyName name = child.name();
            if (null != cell) {
                JsonNodeUnmarshallContext.unknownPropertyPresent(name, jsonNode);
            }

            cell = unmarshallProperties(
                SpreadsheetSelection.parseCell(name.value()),
                child,
                context
            );
        }

        if (null == cell) {
            throw new JsonNodeUnmarshallException("Missing cell reference", jsonNode);
        }

        return cell;
    }

    private static SpreadsheetCell unmarshallProperties(final SpreadsheetCellReference reference,
                                                        final JsonNode node,
                                                        final JsonNodeUnmarshallContext context) {
        SpreadsheetFormula formula = SpreadsheetFormula.EMPTY;
        Optional<Currency> currency = NO_CURRENCY;
        Optional<CurrencyExchangeRaterSelector> currencyExchangeRater = NO_CURRENCY_EXCHANGE_RATER;
        Optional<DateTimeSymbols> dateTimeSymbols = NO_DATETIME_SYMBOLS;
        Optional<DecimalNumberSymbols> decimalNumberSymbols = NO_DECIMAL_NUMBER_SYMBOLS;
        Optional<SpreadsheetFormatterSelector> formatter = NO_FORMATTER;
        Optional<Locale> locale = NO_LOCALE;
        Optional<SpreadsheetParserSelector> parser = NO_PARSER;
        TextStyle style = TextStyle.EMPTY;
        Optional<ValidatorSelector> validator = NO_VALIDATOR;

        Optional<TextNode> output = NO_OUTPUT;

        for (final JsonNode child : node.objectOrFail().children()) {
            final JsonPropertyName name = child.name();
            switch (name.value()) {
                case FORMULA_PROPERTY_STRING:
                    formula = context.unmarshall(child, SpreadsheetFormula.class);
                    break;
                case CURRENCY_PROPERTY_STRING:
                    currency = context.unmarshallOptional(
                        child,
                        Currency.class
                    );
                    break;
                case CURRENCY_EXCHANGE_RATER_PROPERTY_STRING:
                    currencyExchangeRater = context.unmarshallOptional(
                        child,
                        CurrencyExchangeRaterSelector.class
                    );
                    break;
                case DATE_TIME_SYMBOLS_PROPERTY_STRING:
                    dateTimeSymbols = context.unmarshallOptional(
                        child,
                        DateTimeSymbols.class
                    );
                    break;
                case DECIMAL_NUMBER_SYMBOLS_PROPERTY_STRING:
                    decimalNumberSymbols = context.unmarshallOptional(
                        child,
                        DecimalNumberSymbols.class
                    );
                    break;
                case FORMATTER_PROPERTY_STRING:
                    formatter = context.unmarshallOptional(
                        child,
                        SpreadsheetFormatterSelector.class
                    );
                    break;
                case LOCALE_PROPERTY_STRING:
                    locale = context.unmarshallOptional(
                        child,
                        Locale.class
                    );
                    break;
                case OUTPUT_PROPERTY_STRING:
                    output = context.unmarshallOptionalWithType(child);
                    break;
                case PARSER_PROPERTY_STRING:
                    parser = context.unmarshallOptional(
                        child,
                        SpreadsheetParserSelector.class
                    );
                    break;
                case STYLE_PROPERTY_STRING:
                    style = context.unmarshall(
                        child,
                        TextStyle.class
                    );
                    break;
                case VALIDATOR_PROPERTY_STRING:
                    validator = context.unmarshallOptional(
                        child,
                        ValidatorSelector.class
                    );
                    break;
                default:
                    JsonNodeUnmarshallContext.unknownPropertyPresent(
                        name,
                        node
                    );
                    break;
            }
        }

        return new SpreadsheetCell(
            reference,
            formula,
            currency,
            currencyExchangeRater,
            dateTimeSymbols,
            decimalNumberSymbols,
            formatter,
            locale,
            output,
            parser,
            style,
            validator
        );
    }

    /**
     * <pre>
     * {
     *   "A1": {
     *     "formula": {
     *       "text": "=1+2"
     *     },
     *     "formatter": "text @",
     *     "parser": "number $0.00",
     *     "style": {
     *       "font-style": "ITALIC"
     *     }
     *   }
     * }
     * </pre>
     */
    @Override
    public JsonNode marshall(final JsonNodeMarshallContext context) {
        Objects.requireNonNull(context, "context");

        return JsonNode.object()
            .set(
                JsonPropertyName.with(
                    this.reference.toString()
                ),
                this.marshallProperties(context)
            );
    }

    private JsonNode marshallProperties(final JsonNodeMarshallContext context) {
        JsonObject object = JsonNode.object()
            .set(FORMULA_PROPERTY, context.marshall(this.formula));

        if (this.currency.isPresent()) {
            object = object.set(
                CURRENCY_PROPERTY,
                context.marshallOptional(this.currency)
            );
        }

        if (this.currencyExchangeRater.isPresent()) {
            object = object.set(
                CURRENCY_EXCHANGE_RATER_PROPERTY,
                context.marshallOptional(this.currencyExchangeRater)
            );
        }

        if (this.dateTimeSymbols.isPresent()) {
            object = object.set(
                DATE_TIME_SYMBOLS_PROPERTY,
                context.marshallOptional(this.dateTimeSymbols)
            );
        }

        if (this.decimalNumberSymbols.isPresent()) {
            object = object.set(
                DECIMAL_NUMBER_SYMBOLS_PROPERTY,
                context.marshallOptional(this.decimalNumberSymbols)
            );
        }

        if (this.formatter.isPresent()) {
            object = object.set(
                FORMATTER_PROPERTY,
                context.marshallOptional(this.formatter)
            );
        }

        if (this.locale.isPresent()) {
            object = object.set(
                LOCALE_PROPERTY,
                context.marshallOptional(this.locale)
            );
        }

        if (this.output.isPresent()) {
            object = object.set(
                OUTPUT_PROPERTY,
                context.marshallOptionalWithType(this.output)
            );
        }

        final Optional<SpreadsheetParserSelector> parser = this.parser;
        if (parser.isPresent()) {
            object = object.set(
                PARSER_PROPERTY,
                context.marshallOptional(parser)
            );
        }

        if (this.style.isNotEmpty()) {
            object = object.set(STYLE_PROPERTY, context.marshall(this.style));
        }

        if (this.validator.isPresent()) {
            object = object.set(
                VALIDATOR_PROPERTY,
                context.marshallOptional(this.validator)
            );
        }

        return object;
    }

    private final static String REFERENCE_PROPERTY_STRING = "reference";

    private final static String FORMULA_PROPERTY_STRING = "formula";

    private final static String CURRENCY_PROPERTY_STRING = "currency";

    private final static String CURRENCY_EXCHANGE_RATER_PROPERTY_STRING = "currencyExchangeRater";

    private final static String DATE_TIME_SYMBOLS_PROPERTY_STRING = "dateTimeSymbols";

    private final static String DECIMAL_NUMBER_SYMBOLS_PROPERTY_STRING = "decimalNumberSymbols";

    private final static String FORMATTER_PROPERTY_STRING = "formatter";

    private final static String LOCALE_PROPERTY_STRING = "locale";

    private final static String OUTPUT_PROPERTY_STRING = "output";

    private final static String PARSER_PROPERTY_STRING = "parser";

    private final static String STYLE_PROPERTY_STRING = "style";

    private final static String VALIDATOR_PROPERTY_STRING = "validator";

    final static JsonPropertyName REFERENCE_PROPERTY = JsonPropertyName.with(REFERENCE_PROPERTY_STRING);

    final static JsonPropertyName FORMULA_PROPERTY = JsonPropertyName.with(FORMULA_PROPERTY_STRING);

    final static JsonPropertyName CURRENCY_PROPERTY = JsonPropertyName.with(CURRENCY_PROPERTY_STRING);

    final static JsonPropertyName CURRENCY_EXCHANGE_RATER_PROPERTY = JsonPropertyName.with(CURRENCY_EXCHANGE_RATER_PROPERTY_STRING);

    final static JsonPropertyName DATE_TIME_SYMBOLS_PROPERTY = JsonPropertyName.with(DATE_TIME_SYMBOLS_PROPERTY_STRING);

    final static JsonPropertyName DECIMAL_NUMBER_SYMBOLS_PROPERTY = JsonPropertyName.with(DECIMAL_NUMBER_SYMBOLS_PROPERTY_STRING);

    final static JsonPropertyName FORMATTER_PROPERTY = JsonPropertyName.with(FORMATTER_PROPERTY_STRING);

    final static JsonPropertyName LOCALE_PROPERTY = JsonPropertyName.with(LOCALE_PROPERTY_STRING);

    final static JsonPropertyName OUTPUT_PROPERTY = JsonPropertyName.with(OUTPUT_PROPERTY_STRING);

    final static JsonPropertyName PARSER_PROPERTY = JsonPropertyName.with(PARSER_PROPERTY_STRING);

    final static JsonPropertyName STYLE_PROPERTY = JsonPropertyName.with(STYLE_PROPERTY_STRING);

    final static JsonPropertyName VALIDATOR_PROPERTY = JsonPropertyName.with(VALIDATOR_PROPERTY_STRING);

    static {
        JsonNodeContext.register(
            JsonNodeContext.computeTypeName(SpreadsheetCell.class),
            SpreadsheetCell::unmarshall,
            SpreadsheetCell::marshall,
            SpreadsheetCell.class
        );
    }

    // HashCodeEqualsDefined..........................................................................................

    @Override
    public int hashCode() {
        return Objects.hash(
            this.reference,
            this.formula,
            this.currency,
            this.currencyExchangeRater,
            this.dateTimeSymbols,
            this.decimalNumberSymbols,
            this.formatter,
            this.locale,
            this.output,
            this.parser,
            this.style,
            this.validator
        );
    }

    @Override
    public boolean equals(final Object other) {
        return this == other ||
            other instanceof SpreadsheetCell &&
                this.equals0(Cast.to(other));
    }

    private boolean equals0(final SpreadsheetCell other) {
        return this.reference.equals(other.reference()) &&
            this.formula.equals(other.formula()) &&
            this.currency.equals(other.currency) &&
            this.currencyExchangeRater.equals(other.currencyExchangeRater) &&
            this.dateTimeSymbols.equals(other.dateTimeSymbols) &&
            this.decimalNumberSymbols.equals(other.decimalNumberSymbols) &&
            this.formatter.equals(other.formatter) &&
            this.locale.equals(other.locale) &&
            this.output.equals(other.output) &&
            this.parser.equals(other.parser) &&
            this.style.equals(other.style) &&
            this.validator.equals(other.validator);
    }

    @Override
    public String toString() {
        return ToStringBuilder.buildFrom(this);
    }

    @Override
    public void buildToString(final ToStringBuilder builder) {
        builder.value(this.reference)
            .value(this.formula)
            .label("currency")
            .value(this.currency.map(Object::toString))
            .label("currencyExchangeRater")
            .value(this.currencyExchangeRater.map(Object::toString))
            .label("dateTimeSymbols")
            .value(this.dateTimeSymbols.map(Object::toString))
            .label("decimalNumberSymbols")
            .value(this.decimalNumberSymbols.map(Object::toString))
            .label("formatter")
            .value(this.formatter.map(Object::toString))
            .label("output")
            .value(this.output)
            .label("locale")
            .value(this.locale.map(Object::toString))
            .label("parser")
            .value(this.parser.map(Object::toString))
            .label("style")
            .value(this.style)
            .label("validator")
            .value(this.validator.map(Object::toString));
    }

    // CanHaveCurrencyValue.............................................................................................

    /**
     * If the {@link SpreadsheetFormula#shouldHaveCurrencyValue()} or the {@link walkingkooka.currency.CurrencyValue} is set
     * and the {@link ValueType} is not {@link ValueType#CURRENCY_VALUE}.
     */
    @Override
    public boolean shouldHaveCurrencyValue() {
        return this.formula.shouldHaveCurrencyValue() ||
            this.currency()
                .isPresent() && this.formula.valueType().isEmpty();
    }

    // HasTextNode......................................................................................................

    @Override
    public TextNode textNode() {
        return this.output()
            .orElse(null);
    }

    // HasContentType...................................................................................................

    @Override
    public Optional<MediaType> contentType() {
        return Optional.of(CONTENT_TYPE);
    }

    public final static MediaType CONTENT_TYPE = HasContentType.json(SpreadsheetCell.class);

    // HasExpression....................................................................................................

    @Override
    public Optional<Expression> expression() {
        return this.formula.expression();
    }

    // HasSpreadsheetCell...............................................................................................

    @Override
    public Optional<SpreadsheetCell> spreadsheetCell() {
        return Optional.of(this);
    }
}
