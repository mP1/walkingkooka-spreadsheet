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

package walkingkooka.spreadsheet.storage;

import walkingkooka.collect.list.ImmutableList;
import walkingkooka.net.header.MediaType;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.reference.SpreadsheetExpressionReference;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.store.SpreadsheetCellStore;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.SpreadsheetCellRange;
import walkingkooka.spreadsheet.value.SpreadsheetCellSet;
import walkingkooka.spreadsheet.value.SpreadsheetCellValueKind;
import walkingkooka.storage.Storage;
import walkingkooka.storage.StorageName;
import walkingkooka.storage.StoragePath;
import walkingkooka.storage.StorageValue;
import walkingkooka.storage.StorageValueInfo;
import walkingkooka.storage.StorageWatcher;
import walkingkooka.store.StoreWatcher;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * A {@link Storage} that maps cells to a {@link Storage}, for the current spreadsheet.
 * <pre>
 * /SpreadsheetExpressionReference
 * /A1
 * </pre>
 * for the {@link StorageValue}.
 */
final class SpreadsheetStorageSpreadsheetCell extends SpreadsheetStorage {

    /**
     * Singleton
     */
    final static SpreadsheetStorageSpreadsheetCell INSTANCE = new SpreadsheetStorageSpreadsheetCell();

    private final static Optional<MediaType> MEDIA_TYPE = Optional.of(SpreadsheetMediaTypes.MEMORY_CELL);

    private SpreadsheetStorageSpreadsheetCell() {
        super();
    }

    @Override
    boolean canWriteNonNull(final StoragePath path,
                            final SpreadsheetStorageContext context) {
        return null != toSpreadsheetExpressionReference(path);
    }

    @Override
    Optional<StorageValue> loadNonRoot(final StoragePath path,
                                       final SpreadsheetStorageContext context) {
        StorageValue storageValue = null;

        final SpreadsheetExpressionReference cellOrLabels = toSpreadsheetExpressionReference(path);

        if (null != cellOrLabels) {
            final Set<SpreadsheetCell> cells = context.loadCells(cellOrLabels);
            if (false == cells.isEmpty()) {
                // if SpreadsheetCellValueKind file extension is missing default to CELL
                final SpreadsheetCellValueKind kind = SpreadsheetCellValueKind.fromFileExtension(path.fileExtension())
                    .orElse(SpreadsheetCellValueKind.CELL);

                // paths pointing to a cell return just the value
                final Object value;

                switch((int)cellOrLabels.count()) {
                    case 0:
                        value = null;
                        break;
                    case 1:
                        value = kind.spreadsheetCellValue(
                            cells.isEmpty() ?
                                null :
                                cells.iterator()
                                    .next()
                        );
                        break;
                    default:
                        value = SpreadsheetCellValueKind.CELL == kind ?
                            cells :
                            SpreadsheetCellRange.EMPTY.setSpreadsheetCellValueKind(kind)
                                .setRange(
                                    cellOrLabels.isCellRange() ?
                                        cellOrLabels.toCellRange() :
                                        SpreadsheetSelection.ALL_CELLS
                                ).setCells(cells)
                                .value();
                        break;
                }

                storageValue = StorageValue.with(path)
                    .setValue(
                        Optional.ofNullable(value)
                    ).setContentType(
                        Optional.of(
                            SpreadsheetMediaTypes.MEMORY.setSuffix(
                                Optional.of(
                                    kind.cellValueType().getName()
                                )
                            )
                        )
                    );
            }
        }

        return Optional.ofNullable(storageValue);
    }

    private static SpreadsheetExpressionReference toSpreadsheetExpressionReference(final StoragePath path) {
        final List<StorageName> names = path.namesList();

        final SpreadsheetExpressionReference cellOrLabels;

        // SLASH A1 compute-if-necessary
        switch (names.size()) {
            case 2:
            case 3:
                cellOrLabels = parseExpressionReference(
                    names.get(1)
                );
                break;
            default:
                throw path.invalidStoragePathException("Invalid cell or label");
        }

        return cellOrLabels;
    }

    @Override
    StorageValue saveNonNull(final StorageValue value,
                             final SpreadsheetStorageContext context) {
        final StoragePath path = value.path();

        switch (path.namesList()
            .size()) {
            case 0:
            case 1:
                break;
            default:
                throw path.invalidStoragePathException("Invalid path, must not contain selection");
        }

        final SpreadsheetCellSet cells = context.convertOrFail(
            value.value()
                .orElse(SpreadsheetCellSet.EMPTY),
            SpreadsheetCellSet.class
        );

        return value.setValue(
            Optional.of(
                context.saveCells(cells)
            )
        ).setContentType(MEDIA_TYPE);
    }

    /**
     * Deletes the given cells. Note if the path contains additional components a {@link IllegalArgumentException}
     * will be thrown.
     */
    @Override
    void deleteNonNull(final StoragePath path,
                       final SpreadsheetStorageContext context) {
        final List<StorageName> names = path.namesList();
        switch (names.size()) {
            case 0:
            case 1:
                throw path.invalidStoragePathException("Invalid path missing selection");
            case 2:
                context.deleteCells(
                    parseExpressionReference(
                        names.get(1)
                    )
                );
                break;
            default:
                throw path.invalidStoragePathException("Invalid path");
        }
    }

    @Override
    List<StorageValueInfo> listNonNull(final StoragePath path,
                                       final int offset,
                                       final int count,
                                       final SpreadsheetStorageContext context) {
        final List<StorageName> names = path.namesList();

        final SpreadsheetExpressionReference cellOrLabels;

        switch (names.size()) {
            case 0:
            case 1:
                cellOrLabels = SpreadsheetSelection.ALL_CELLS;
                break;
            case 2:
                cellOrLabels = parseExpressionReference(
                    names.get(1)
                );
                break;
            default:
                throw path.invalidStoragePathException("Invalid path after selection");
        }

        return context.loadCells(cellOrLabels)
            .stream()
            .map(
                (SpreadsheetCell c) -> StorageValueInfo.with(
                    StoragePath.ROOT.append(
                        StorageName.with(c.reference().text())
                    ),
                    context.createdAuditInfo()
                )
            ).collect(ImmutableList.collector());
    }

    @Override
    void setAuditInfo0(final StorageValueInfo value,
                       final SpreadsheetStorageContext context) {
        throw new UnsupportedOperationException();
    }

    // addWatcher.......................................................................................................

    @Override
    Runnable addWatcher0(final StorageWatcher watcher,
                         final SpreadsheetStorageContext context) {
        return context.addCellWatcher(
            this.cellStoreWatcher(watcher)
        );
    }

    @Override
    Runnable addWatcherOnce0(final StorageWatcher watcher,
                             final SpreadsheetStorageContext context) {
        return context.addCellWatcherOnce(
            this.cellStoreWatcher(watcher)
        );
    }

    private StoreWatcher<SpreadsheetCell> cellStoreWatcher(final StorageWatcher watcher) {
        return new StoreWatcher<>() {
            @Override
            public void onValueChange(final Optional<SpreadsheetCell> oldValue,
                                      final Optional<SpreadsheetCell> newValue) {
                watcher.onValueChange(
                    toStorageValue(oldValue),
                    toStorageValue(newValue)
                );
            }
        };
    }

    private static Optional<StorageValue> toStorageValue(final Optional<SpreadsheetCell> cell) {
        return cell.map(
            (SpreadsheetCell c) -> StorageValue.with(
                StoragePath.parse(
                    StoragePath.SEPARATOR +
                        c.reference()
                            .text()
                )
            ).setValue(
                Optional.of(c)
            ).setContentType(MEDIA_TYPE)
        );
    }

    // helper...........................................................................................................

    private static SpreadsheetExpressionReference parseExpressionReference(final StorageName name) {
        return SpreadsheetSelection.parseExpressionReference(
            name.withoutFileExtension()
        );
    }

    // Object...........................................................................................................

    @Override
    public String toString() {
        return SpreadsheetCellStore.class.getSimpleName();
    }
}
