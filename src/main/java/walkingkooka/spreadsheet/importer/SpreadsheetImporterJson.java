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

import walkingkooka.net.WebEntity;
import walkingkooka.net.header.MediaType;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.value.SpreadsheetCellRange;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.tree.json.JsonNode;
import walkingkooka.tree.json.marshall.JsonNodeUnmarshallContext;

import java.util.Objects;
import java.util.function.BiFunction;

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
    public SpreadsheetCellRange doImport(final WebEntity cells,
                                         final SpreadsheetImporterContext context) {
        Objects.requireNonNull(cells, "cells");
        Objects.requireNonNull(context, "context");

        final MediaType contentType = cells.contentTypeOrFail();
        final BiFunction<JsonNode, JsonNodeUnmarshallContext, SpreadsheetCellRange> unmarshaller;

        if (SpreadsheetMediaTypes.JSON_CELL.equals(contentType)) {
            unmarshaller = SpreadsheetCellValueKind.CELL::unmarshall;
        } else {
            if (SpreadsheetMediaTypes.JSON_CURRENCY.equals(contentType)) {
                unmarshaller = SpreadsheetCellValueKind.CURRENCY::unmarshall;
            } else {
                if (SpreadsheetMediaTypes.JSON_CURRENCY_EXCHANGE_RATER.equals(contentType)) {
                    unmarshaller = SpreadsheetCellValueKind.CURRENCY_EXCHANGE_RATER::unmarshall;
                } else {
                    if (SpreadsheetMediaTypes.JSON_DATE_TIME_SYMBOLS.equals(contentType)) {
                        unmarshaller = SpreadsheetCellValueKind.DATE_TIME_SYMBOLS::unmarshall;
                    } else {
                        if (SpreadsheetMediaTypes.JSON_DECIMAL_NUMBER_SYMBOLS.equals(contentType)) {
                            unmarshaller = SpreadsheetCellValueKind.DECIMAL_NUMBER_SYMBOLS::unmarshall;
                        } else {
                            if (SpreadsheetMediaTypes.JSON_FORMATTER.equals(contentType)) {
                                unmarshaller = SpreadsheetCellValueKind.FORMATTER::unmarshall;
                            } else {
                                if (SpreadsheetMediaTypes.JSON_FORMULA.equals(contentType)) {
                                    unmarshaller = SpreadsheetCellValueKind.FORMULA::unmarshall;
                                } else {
                                    if (SpreadsheetMediaTypes.JSON_LOCALE.equals(contentType)) {
                                        unmarshaller = SpreadsheetCellValueKind.LOCALE::unmarshall;
                                    } else {
                                        if (SpreadsheetMediaTypes.JSON_PARSER.equals(contentType)) {
                                            unmarshaller = SpreadsheetCellValueKind.PARSER::unmarshall;
                                        } else {
                                            if (SpreadsheetMediaTypes.JSON_STYLE.equals(contentType)) {
                                                unmarshaller = SpreadsheetCellValueKind.STYLE::unmarshall;
                                            } else {
                                                if (SpreadsheetMediaTypes.JSON_VALIDATOR.equals(contentType)) {
                                                    unmarshaller = SpreadsheetCellValueKind.VALIDATOR::unmarshall;
                                                } else {
                                                    if (SpreadsheetMediaTypes.JSON_VALUE.equals(contentType)) {
                                                        unmarshaller = SpreadsheetCellValueKind.VALUE::unmarshall;
                                                    } else {
                                                        if (SpreadsheetMediaTypes.JSON_VALUE_TYPE.equals(contentType)) {
                                                            unmarshaller = SpreadsheetCellValueKind.VALUE_TYPE::unmarshall;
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

        return unmarshaller.apply(
            JsonNode.parse(
                cells.text()
            ),
            context
        );
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }
}
