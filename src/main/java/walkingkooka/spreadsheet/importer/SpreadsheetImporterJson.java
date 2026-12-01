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

package walkingkooka.spreadsheet.importer;

import walkingkooka.currency.provider.CurrencyExchangeRaterSelector;
import walkingkooka.datetime.DateTimeSymbols;
import walkingkooka.datetime.OptionalDateTimeSymbols;
import walkingkooka.math.DecimalNumberSymbols;
import walkingkooka.math.OptionalDecimalNumberSymbols;
import walkingkooka.net.WebEntity;
import walkingkooka.net.header.MediaType;
import walkingkooka.spreadsheet.format.provider.OptionalSpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.parser.provider.OptionalSpreadsheetParserSelector;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.reference.SpreadsheetCellReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.value.OptionalSpreadsheetValue;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.util.OptionalLocale;
import walkingkooka.validation.OptionalValueType;
import walkingkooka.validation.ValueType;
import walkingkooka.validation.provider.OptionalValidatorSelector;
import walkingkooka.validation.provider.ValidatorSelector;

import java.util.Currency;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The {@link SpreadsheetImporter} half that consumes a {@link WebEntity} holding the output of JsonSpreadsheetExporter.
 */
final class SpreadsheetImporterJson implements SpreadsheetImporter {

    /**
     * Singleton
     */
    final static SpreadsheetImporterJson INSTANCE = new SpreadsheetImporterJson();

    private SpreadsheetImporterJson() {
        super();
    }

    @Override
    public boolean canImport(final WebEntity cells,
                             final SpreadsheetImporterContext context) {
        Objects.requireNonNull(cells, "cells");
        Objects.requireNonNull(context, "context");

        final MediaType contentType = cells.contentType()
            .orElse(null);

        return SpreadsheetMediaTypes.JSON_ALL.stream()
            .anyMatch((final MediaType mediaType) -> mediaType.test(contentType));
    }

    @Override
    public List<SpreadsheetImporterCellValue> doImport(final WebEntity cells,
                                                       final SpreadsheetImporterContext context) {
        Objects.requireNonNull(cells, "cells");
        Objects.requireNonNull(context, "context");

        final Function<JsonNode, SpreadsheetImporterCellValue> value;

        final MediaType contentType = cells.contentTypeOrFail();

        if (SpreadsheetMediaTypes.JSON_CELL.equals(contentType)) {
            value = (j) -> SpreadsheetImporterCellValue.cell(
                context.unmarshall(
                    JsonNode.object()
                        .appendChild(j),
                    SpreadsheetCell.class
                )
            );
        } else {
            if (SpreadsheetMediaTypes.JSON_CURRENCY.equals(contentType)) {
                value = (j) -> SpreadsheetImporterCellValue.currency(
                    cell(j),
                    context.unmarshallOptional(
                        j,
                        Currency.class
                    ).orElse(null)
                );
            } else {
                if (SpreadsheetMediaTypes.JSON_CURRENCY_EXCHANGE_RATER.equals(contentType)) {
                    value = (j) -> SpreadsheetImporterCellValue.currencyExchangeRater(
                        cell(j),
                        context.unmarshallOptional(
                            j,
                            CurrencyExchangeRaterSelector.class
                        ).orElse(null)
                    );
                } else {
                    if (SpreadsheetMediaTypes.JSON_DATE_TIME_SYMBOLS.equals(contentType)) {
                        value = (j) -> SpreadsheetImporterCellValue.dateTimeSymbols(
                            cell(j),
                            OptionalDateTimeSymbols.with(
                                context.unmarshallOptional(
                                    j,
                                    DateTimeSymbols.class
                                )
                            )
                        );
                    } else {
                        if (SpreadsheetMediaTypes.JSON_DECIMAL_NUMBER_SYMBOLS.equals(contentType)) {
                            value = (j) -> SpreadsheetImporterCellValue.decimalNumberSymbols(
                                cell(j),
                                OptionalDecimalNumberSymbols.with(
                                    context.unmarshallOptional(
                                        j,
                                        DecimalNumberSymbols.class
                                    )
                                )
                            );
                        } else {
                            if (SpreadsheetMediaTypes.JSON_FORMATTER.equals(contentType)) {
                                value = (j) -> SpreadsheetImporterCellValue.formatter(
                                    cell(j),
                                    OptionalSpreadsheetFormatterSelector.with(
                                        context.unmarshallOptional(
                                            j,
                                            SpreadsheetFormatterSelector.class
                                        )
                                    )
                                );
                            } else {
                                if (SpreadsheetMediaTypes.JSON_FORMULA.equals(contentType)) {
                                    value = (j) -> SpreadsheetImporterCellValue.formula(
                                        cell(j),
                                        SpreadsheetFormula.EMPTY.setText(
                                            j.stringOrFail()
                                        )
                                    );
                                } else {
                                    if (SpreadsheetMediaTypes.JSON_LOCALE.equals(contentType)) {
                                        value = (j) -> SpreadsheetImporterCellValue.locale(
                                            cell(j),
                                            OptionalLocale.with(
                                                context.unmarshallOptional(
                                                    j,
                                                    Locale.class
                                                )
                                            )
                                        );
                                    } else {
                                        if (SpreadsheetMediaTypes.JSON_PARSER.equals(contentType)) {
                                            value = (j) -> SpreadsheetImporterCellValue.parser(
                                                cell(j),
                                                OptionalSpreadsheetParserSelector.with(
                                                    context.unmarshallOptional(
                                                        j,
                                                        SpreadsheetParserSelector.class
                                                    )
                                                )
                                            );
                                        } else {
                                            if (SpreadsheetMediaTypes.JSON_PARSER.equals(contentType)) {
                                                value = (j) -> SpreadsheetImporterCellValue.parser(
                                                    cell(j),
                                                    OptionalSpreadsheetParserSelector.with(
                                                        context.unmarshallOptional(
                                                            j,
                                                            SpreadsheetParserSelector.class
                                                        )
                                                    )
                                                );
                                            } else {
                                                if (SpreadsheetMediaTypes.JSON_STYLE.equals(contentType)) {
                                                    value = (j) -> SpreadsheetImporterCellValue.style(
                                                        cell(j),
                                                        context.unmarshall(
                                                            j,
                                                            TextStyle.class
                                                        )
                                                    );
                                                } else {
                                                    if (SpreadsheetMediaTypes.JSON_VALIDATOR.equals(contentType)) {
                                                        value = (j) -> SpreadsheetImporterCellValue.validator(
                                                            cell(j),
                                                            OptionalValidatorSelector.with(
                                                                context.unmarshallOptional(
                                                                    j,
                                                                    ValidatorSelector.class
                                                                )
                                                            )
                                                        );
                                                    } else {
                                                        if (SpreadsheetMediaTypes.JSON_VALUE.equals(contentType)) {
                                                            value = (j) -> SpreadsheetImporterCellValue.value(
                                                                cell(j),
                                                                OptionalSpreadsheetValue.with(
                                                                    context.unmarshallOptionalWithType(j)
                                                                )
                                                            );
                                                        } else {
                                                            if (SpreadsheetMediaTypes.JSON_VALUE_TYPE.equals(contentType)) {
                                                                value = (j) -> SpreadsheetImporterCellValue.valueType(
                                                                    cell(j),
                                                                    OptionalValueType.with(
                                                                        context.unmarshallOptional(
                                                                            j,
                                                                            ValueType.class
                                                                        )
                                                                    )
                                                                );
                                                            } else {
                                                                throw new IllegalArgumentException("Unknown contentType " + contentType);
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return JsonNode.parse(
                cells.text()
            ).children()
            .stream()
            .map(value)
            .collect(Collectors.toList());
    }

    private static SpreadsheetCellReference cell(final JsonNode json) {
        return SpreadsheetSelection.parseCell(
            json.name()
                .value()
        );
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }
}
