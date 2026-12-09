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
import walkingkooka.spreadsheet.value.SpreadsheetCellRange;
import walkingkooka.text.printer.TreePrintableTesting;

import static org.junit.jupiter.api.Assertions.assertThrows;

public interface SpreadsheetImporterTesting extends TreePrintableTesting {

    default void canImportAndCheck(final SpreadsheetImporter importer,
                                   final WebEntity cells,
                                   final SpreadsheetImporterContext context,
                                   final boolean expected) {
        this.checkEquals(
            expected,
            importer.canImport(
                cells,
                context
            )
        );
    }

    // doImportAndCheck.................................................................................................

    default void doImportAndCheck(final SpreadsheetImporter importer,
                                  final WebEntity cells,
                                  final SpreadsheetImporterContext context,
                                  final SpreadsheetCellRange expected) {
        this.canImportAndCheck(
            importer,
            cells,
            context,
            true
        );

        this.checkEquals(
            expected,
            importer.doImport(
                cells,
                context
            )
        );
    }

    // doImportFails....................................................................................................

    default void doImportFails(final SpreadsheetImporter importer,
                               final WebEntity cells,
                               final SpreadsheetImporterContext context,
                               final RuntimeException expected) {
        final RuntimeException thrown = assertThrows(
            expected.getClass(),
            () -> importer.doImport(
                cells,
                context
            )
        );
        this.checkEquals(
            expected.getMessage(),
            thrown.getMessage(),
            "message"
        );
    }
}
