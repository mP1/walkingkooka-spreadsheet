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

import java.util.Objects;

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

        return SpreadsheetMediaTypes.JSON.test(contentType) &&
            SpreadsheetCellValueKind.fromCellValueType(
                contentType.suffix()
                    .orElse("")
            ).isPresent();
    }

    @Override
    public SpreadsheetCellRange doImport(final WebEntity cells,
                                         final SpreadsheetImporterContext context) {
        Objects.requireNonNull(cells, "cells");
        Objects.requireNonNull(context, "context");

        final MediaType contentType = cells.contentTypeOrFail();
        if (SpreadsheetMediaTypes.JSON.test(contentType)) {

            final SpreadsheetCellValueKind spreadsheetCellValueKind = SpreadsheetCellValueKind.fromCellValueType(
                contentType.suffix()
                    .orElse("")
            ).orElse(null);

            if (null != spreadsheetCellValueKind) {
                return spreadsheetCellValueKind.unmarshall(
                    JsonNode.parse(
                        cells.text()
                    ),
                    context
                );
            }
        }

        throw new IllegalArgumentException("Unknown contentType " + contentType);
    }

    @Override
    public String toString() {
        return this.getClass().getSimpleName();
    }
}
