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

import org.junit.jupiter.api.Test;
import walkingkooka.Cast;
import walkingkooka.InvalidCharacterException;
import walkingkooka.collect.list.Lists;
import walkingkooka.collect.set.Sets;
import walkingkooka.convert.Converters;
import walkingkooka.environment.AuditInfo;
import walkingkooka.net.header.MediaType;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.plugin.ProviderContexts;
import walkingkooka.spreadsheet.SpreadsheetContext;
import walkingkooka.spreadsheet.SpreadsheetContexts;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorAliasSet;
import walkingkooka.spreadsheet.compare.provider.SpreadsheetComparatorProviders;
import walkingkooka.spreadsheet.convert.provider.SpreadsheetConvertersConverterProviders;
import walkingkooka.spreadsheet.currency.provider.SpreadsheetCurrencyExchangeRaterProviders;
import walkingkooka.spreadsheet.engine.SpreadsheetEngines;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContexts;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterAliasSet;
import walkingkooka.spreadsheet.export.provider.SpreadsheetExporterProviders;
import walkingkooka.spreadsheet.expression.SpreadsheetExpressionFunctions;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterAliasSet;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProvider;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterProviders;
import walkingkooka.spreadsheet.format.provider.SpreadsheetFormatterSelector;
import walkingkooka.spreadsheet.formula.SpreadsheetFormula;
import walkingkooka.spreadsheet.formula.parser.SpreadsheetFormulaParserToken;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterAliasSet;
import walkingkooka.spreadsheet.importer.provider.SpreadsheetImporterProviders;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataPropertyName;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStore;
import walkingkooka.spreadsheet.meta.store.SpreadsheetMetadataStores;
import walkingkooka.spreadsheet.net.SpreadsheetMediaTypes;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserAliasSet;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserProviders;
import walkingkooka.spreadsheet.parser.provider.SpreadsheetParserSelector;
import walkingkooka.spreadsheet.provider.SpreadsheetProviders;
import walkingkooka.spreadsheet.reference.SpreadsheetSelection;
import walkingkooka.spreadsheet.store.SpreadsheetCellStore;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepositories;
import walkingkooka.spreadsheet.value.HasSpreadsheetCellTesting;
import walkingkooka.spreadsheet.value.SpreadsheetCell;
import walkingkooka.spreadsheet.value.collection.SpreadsheetCellSet;
import walkingkooka.storage.InvalidStoragePathException;
import walkingkooka.storage.StorageEnvironmentContext;
import walkingkooka.storage.StoragePath;
import walkingkooka.storage.StorageValue;
import walkingkooka.storage.StorageValueInfo;
import walkingkooka.storage.StorageWatcher;
import walkingkooka.tree.expression.Expression;
import walkingkooka.tree.expression.function.provider.ExpressionFunctionProviders;
import walkingkooka.tree.text.TextNode;
import walkingkooka.tree.text.TextStyle;
import walkingkooka.validation.form.provider.FormHandlerAliasSet;
import walkingkooka.validation.form.provider.FormHandlerProviders;
import walkingkooka.validation.provider.ValidatorAliasSet;
import walkingkooka.validation.provider.ValidatorProviders;
import walkingkooka.validation.provider.ValidatorSelector;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class SpreadsheetStorageSpreadsheetCellTest extends SpreadsheetStorageTestCase<SpreadsheetStorageSpreadsheetCell>
    implements HasSpreadsheetCellTesting {

    private final static StoragePath STORAGE_PATH = StoragePath.parse("/A1");

    private final static Number VALUE = 123;

    private final static Optional<Object> OPTIONAL_VALUE = Optional.of(VALUE);

    private final static SpreadsheetFormula SPREADSHEET_FORMULA = SpreadsheetFormula.EMPTY.setText("123")
        .setValueType(OPTIONAL_VALUE_TYPE)
        .setValue(OPTIONAL_VALUE);

    private final static SpreadsheetFormatterSelector FORMATTER_SELECTOR = SpreadsheetFormatterSelector.parse("text @");

    private final static SpreadsheetParserSelector PARSER_SELECTOR = SpreadsheetParserSelector.parse("number ###");

    private final static ValidatorSelector VALIDATOR_SELECTOR = ValidatorSelector.parse("non-null");

    private final static SpreadsheetCell UNSAVED_CELL = SPREADSHEET_CELL.setFormula(SPREADSHEET_FORMULA)
        .setFormatter(
            Optional.of(FORMATTER_SELECTOR)
        ).setParser(
            Optional.of(PARSER_SELECTOR)
        ).setValidator(
            Optional.of(VALIDATOR_SELECTOR)
        );

    private final static TextNode OUTPUT = TextNode.text("123")
        .setTextStyle(TEXT_STYLE);

    private final static Optional<TextNode> OPTIONAL_OUTPUT = Optional.of(OUTPUT);

    private final static SpreadsheetCell SAVED_CELL = UNSAVED_CELL.setFormula(SPREADSHEET_FORMULA.setToken(
            Optional.of(
                SpreadsheetFormulaParserToken.number(
                    Lists.of(
                        SpreadsheetFormulaParserToken.digits("123", "123")
                    ),
                    "123"
                )
            )
        ).setExpression(
            Optional.of(
                Expression.value(EXPRESSION_NUMBER_KIND.create(VALUE))
            )
        ).setValue(
            Optional.of("123")
        )
    ).setOutput(OPTIONAL_OUTPUT);

    @Test
    public void testCanWriteRootPath() {
        assertThrows(
            IllegalArgumentException.class,
            () -> this.createStorage()
                .canWrite(
                    StoragePath.ROOT,
                    this.createContext()
                )
        );
    }

    @Test
    public void testCanWriteInvalidCellOrLabel() {
        assertThrows(
            IllegalArgumentException.class,
            () -> this.createStorage()
                .canWrite(
                    StoragePath.parse("!invalid"),
                    this.createContext()
                )
        );
    }

    @Test
    public void testCanWriteUnknownCellReference() {
        final SpreadsheetStorageContext context = this.createContext();

        this.canWriteAndCheck(
            this.createStorage(),
            STORAGE_PATH,
            context,
            true
        );
    }

    @Test
    public void testLoadInvalidCellReferenceFails() {
        final SpreadsheetStorageContext context = this.createContext();

        final StoragePath path = StoragePath.parse("/999");

        final InvalidCharacterException thrown = assertThrows(
            InvalidCharacterException.class,
            () -> this.createStorage()
                .load(
                    path,
                    context
                )
        );
        this.getMessageAndCheck(
            thrown,
            "Invalid \"Label\" character '9' at 0"
        );
    }

    @Test
    public void testLoadMissingCell() {
        final SpreadsheetStorageContext context = this.createContext();

        this.loadAndCheck(
            this.createStorage(),
            STORAGE_PATH,
            context
        );
    }

    @Test
    public void testLoadCell() {
        this.loadCellAndCheck(
            STORAGE_PATH,
            SAVED_CELL,
            SpreadsheetMediaTypes.MEMORY_CELL
        );
    }

    @Test
    public void testLoadCellWithJsonFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.json"),
            SAVED_CELL,
            SpreadsheetMediaTypes.MEMORY_CELL
        );
    }

    @Test
    public void testLoadCellWithJsonFileExtensionWithSpreadsheetCellRange() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1:A2.json"),
            Sets.of(SAVED_CELL),
            SpreadsheetMediaTypes.MEMORY_CELL
        );
    }

    @Test
    public void testLoadCellWithCellFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.cell"),
            SAVED_CELL,
            SpreadsheetMediaTypes.MEMORY_CELL
        );
    }

    @Test
    public void testLoadCellWithCurrencyFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.currency"),
            CURRENCY,
            SpreadsheetMediaTypes.MEMORY_CURRENCY
        );
    }

    @Test
    public void testLoadCellWithCurrencyExchangeRaterFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.currencyExchangeRater"),
            CURRENCY_EXCHANGE_RATER_SELECTOR,
            SpreadsheetMediaTypes.MEMORY_CURRENCY_EXCHANGE_RATER
        );
    }

    @Test
    public void testLoadCellWithDateTimeSymbolsFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.dateTimeSymbols"),
            DATE_TIME_SYMBOLS,
            SpreadsheetMediaTypes.MEMORY_DATE_TIME_SYMBOLS
        );
    }

    @Test
    public void testLoadCellWithDecimalNumberSymbolsFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.decimalNumberSymbols"),
            DECIMAL_NUMBER_SYMBOLS,
            SpreadsheetMediaTypes.MEMORY_DECIMAL_NUMBER_SYMBOLS
        );
    }

    @Test
    public void testLoadCellWithFormatterFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.formatter"),
            FORMATTER_SELECTOR,
            SpreadsheetMediaTypes.MEMORY_FORMATTER
        );
    }

    @Test
    public void testLoadCellWithLocaleFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.locale"),
            LOCALE,
            SpreadsheetMediaTypes.MEMORY_LOCALE
        );
    }

    @Test
    public void testLoadCellWithOutputFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.output"),
            OUTPUT,
            SpreadsheetMediaTypes.MEMORY_OUTPUT
        );
    }

    @Test
    public void testLoadCellWithParserFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.parser"),
            PARSER_SELECTOR,
            SpreadsheetMediaTypes.MEMORY_PARSER
        );
    }
    
    @Test
    public void testLoadCellWithStyleFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.style"),
            TEXT_STYLE,
            SpreadsheetMediaTypes.MEMORY_STYLE
        );
    }

    @Test
    public void testLoadCellWithValidatorFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.validator"),
            VALIDATOR_SELECTOR,
            SpreadsheetMediaTypes.MEMORY_VALIDATOR
        );
    }

    @Test
    public void testLoadCellWithValueFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.value"),
            String.valueOf(VALUE),
            SpreadsheetMediaTypes.MEMORY_VALUE
        );
    }

    @Test
    public void testLoadCellWithValueTypeFileExtension() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1.valueType"),
            VALUE_TYPE,
            SpreadsheetMediaTypes.MEMORY_VALUE_TYPE
        );
    }

    @Test
    public void testLoadCellWithValueTypeFileExtensionAndSpreadsheetCellRange() {
        this.loadCellAndCheck(
            StoragePath.parse("/A1:A2.valueType"),
            Map.of(
                SpreadsheetSelection.A1,
                VALUE_TYPE
            ),
            SpreadsheetMediaTypes.MEMORY_VALUE_TYPE
        );
    }

    private void loadCellAndCheck(final StoragePath path,
                                  final Object expectedValue,
                                  final MediaType expectedMediaType) {
        this.loadCellAndCheck(
            path,
            Optional.ofNullable(expectedValue),
            expectedMediaType
        );
    }

    private void loadCellAndCheck(final StoragePath path,
                                  final Optional<Object> expectedValue,
                                  final MediaType expectedMediaType) {
        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();

        SpreadsheetEngines.basic()
            .saveCell(
                UNSAVED_CELL,
                spreadsheetContext.spreadsheetEngineContext()
            );

        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        this.loadAndCheck(
            this.createStorage(),
            path,
            storageContext,
            StorageValue.with(path)
                .setValue(
                    Cast.to(expectedValue)
                ).setContentType(
                    Optional.of(expectedMediaType)
                )
        );
    }

    @Test
    public void testLoadCellRange() {
        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();

        SpreadsheetEngines.basic()
            .saveCells(
                Sets.of(
                    SPREADSHEET_CELL,
                    DIFFERENT_SPREADSHEET_CELL
                ),
                spreadsheetContext.spreadsheetEngineContext()
            );

        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        final StoragePath path = StoragePath.parse("/A1:B2");
        final SpreadsheetCellStore cellStore = spreadsheetContext.storeRepository()
            .cells();

        this.loadAndCheck(
            this.createStorage(),
            path,
            storageContext,
            StorageValue.with(path)
                .setValue(
                    Optional.of(
                        SpreadsheetCellSet.EMPTY.concat(
                            cellStore.loadOrFail(REFERENCE)
                        ).concat(
                            cellStore.loadOrFail(DIFFERENT_REFERENCE)
                        )
                    )
                ).setContentType(
                    Optional.of(SpreadsheetMediaTypes.MEMORY_CELL)
                )
        );
    }

    @Override
    public void testSaveRootFails() {
        throw new UnsupportedOperationException();
    }

    @Test
    public void testSaveWithInvalidCellReferenceFails() {
        final InvalidStoragePathException thrown = assertThrows(
            InvalidStoragePathException.class,
            () -> this.createStorage()
                .save(
                    StorageValue.with(
                        StoragePath.parse("/999")
                    ).setValue(
                        Optional.of(
                            SpreadsheetSelection.A1.setFormula(SpreadsheetFormula.EMPTY)
                        )
                    ),
                    this.createContext()
                )
        );

        this.getMessageAndCheck(
            thrown,
            "Invalid path, must not contain selection \"/999\""
        );
    }

    @Test
    public void testSaveWithStorageValueMissingCell() {
        final SpreadsheetStorageContext context = this.createContext();

        final StoragePath path = StoragePath.ROOT;

        this.saveAndCheck(
            this.createStorage(),
            StorageValue.with(path),
            context,
            StorageValue.with(path)
                .setContentType(
                    Optional.of(SpreadsheetMediaTypes.MEMORY_CELL)
                )
        );
    }

    @Test
    public void testSave() {
        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();
        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        final SpreadsheetCell cell = SpreadsheetEngines.basic()
            .saveCell(
                SPREADSHEET_CELL,
                spreadsheetContext.spreadsheetEngineContext()
            ).cells()
            .iterator()
            .next();

        final StoragePath path = StoragePath.ROOT;

        this.saveAndCheck(
            this.createStorage(),
            StorageValue.with(path)
                .setValue(
                    Optional.of(cell)
                ),
            storageContext,
            StorageValue.with(path)
                .setValue(
                    Optional.of(
                        SpreadsheetCellSet.EMPTY.concat(
                            spreadsheetContext.storeRepository()
                                .cells()
                                .loadOrFail(cell.reference())
                        )
                    )
                ).setContentType(
                    Optional.of(SpreadsheetMediaTypes.MEMORY_CELL)
                )
        );
    }

    @Test
    public void testDelete() {
        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();

        SpreadsheetEngines.basic()
            .saveCell(
                SPREADSHEET_CELL,
                spreadsheetContext.spreadsheetEngineContext()
            );

        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        final SpreadsheetStorageSpreadsheetCell storage = this.createStorage();
        storage.delete(
            STORAGE_PATH,
            storageContext
        );

        this.loadAndCheck(
            storage,
            STORAGE_PATH,
            storageContext
        );
    }

    @Test
    public void testListWithExtraPathFails() {
        final InvalidStoragePathException thrown = assertThrows(
            InvalidStoragePathException.class,
            () -> this.createStorage()
                .list(
                    StoragePath.parse("/A1/extra"),
                    0,
                    1,
                    this.createContext()
                )
        );

        this.getMessageAndCheck(
            thrown,
            "Invalid path after selection \"/A1/extra\""
        );
    }

    @Test
    public void testListWithoutSelection() {
        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();

        SpreadsheetEngines.basic()
            .saveCells(
                Sets.of(
                    SPREADSHEET_CELL,
                    DIFFERENT_SPREADSHEET_CELL
                ),
                spreadsheetContext.spreadsheetEngineContext()
            );

        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        this.listAndCheck(
            this.createStorage(),
            StoragePath.ROOT,
            0,
            3,
            storageContext,
            StorageValueInfo.with(
                STORAGE_PATH,
                storageContext.createdAuditInfo()
            ),
            StorageValueInfo.with(
                StoragePath.parse("/B2"),
                storageContext.createdAuditInfo()
            )
        );
    }

    @Test
    public void testList() {
        final SpreadsheetCell c3 = SpreadsheetSelection.parseCell("C3")
            .setFormula(
                SpreadsheetFormula.EMPTY.setText("=3")
            );

        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();

        SpreadsheetEngines.basic()
            .saveCells(
                Sets.of(
                    SPREADSHEET_CELL,
                    DIFFERENT_SPREADSHEET_CELL,
                    c3
                ),
                spreadsheetContext.spreadsheetEngineContext()
            );

        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        final StoragePath path = StoragePath.parse("/A1:C2");

        this.listAndCheck(
            this.createStorage(),
            path,
            0,
            2,
            storageContext,
            StorageValueInfo.with(
                STORAGE_PATH,
                storageContext.createdAuditInfo()
            ),
            StorageValueInfo.with(
                StoragePath.parse("/B2"),
                storageContext.createdAuditInfo()
            )
        );
    }

    @Test
    public void testSetAuditInfoFails() {
        final SpreadsheetStorageContext storageContext = this.createContext();

        assertThrows(
            UnsupportedOperationException.class,
            () -> this.createStorage()
                .setAuditInfo(
                    StorageValueInfo.with(
                        STORAGE_PATH,
                        storageContext.createdAuditInfo()
                    ),
                    storageContext
                )
        );
    }

    @Test
    public void testAddWatcherAndSave() {
        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();
        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        final StoragePath path = StoragePath.ROOT;

        final SpreadsheetStorageSpreadsheetCell storage = this.createStorage();

        this.fired = false;

        final StorageValue savedStorageValue = StorageValue.with(STORAGE_PATH)
            .setValue(
                Optional.of(SAVED_CELL)
            ).setContentType(
                Optional.of(SpreadsheetMediaTypes.MEMORY_CELL)
            );

        storage.addWatcher(
            new StorageWatcher() {
                @Override
                public void onValueChange(final Optional<StorageValue> oldValue,
                                          final Optional<StorageValue> newValue) {
                    checkEquals(
                        Optional.empty(),
                        oldValue,
                        "oldValue"
                    );
                    checkEquals(
                        Optional.of(savedStorageValue),
                        newValue,
                        "newValue"
                    );

                    SpreadsheetStorageSpreadsheetCellTest.this.fired = true;
                }
            },
            storageContext
        );

        this.saveAndCheck(
            storage,
            StorageValue.with(path)
                .setValue(
                    Optional.of(UNSAVED_CELL)
                ),
            storageContext,
            savedStorageValue.setPath(
                StoragePath.ROOT
            )
        );

        this.checkEquals(
            true,
            this.fired,
            "fired"
        );
    }

    @Test
    public void testAddWatcherOnceAndSave() {
        final SpreadsheetContext spreadsheetContext = this.createSpreadsheetContext();
        final SpreadsheetStorageContext storageContext = this.createContext(spreadsheetContext);

        final StoragePath path = StoragePath.ROOT;

        final SpreadsheetStorageSpreadsheetCell storage = this.createStorage();

        this.fired = false;

        final StorageValue savedStorageValue = StorageValue.with(
                STORAGE_PATH
            ).setValue(
                Optional.of(SAVED_CELL)
            ).setContentType(
                Optional.of(SpreadsheetMediaTypes.MEMORY_CELL)
            );

        storage.addWatcherOnce(
            new StorageWatcher() {
                @Override
                public void onValueChange(final Optional<StorageValue> oldValue,
                                          final Optional<StorageValue> newValue) {
                    checkEquals(
                        Optional.empty(),
                        oldValue,
                        "oldValue"
                    );
                    checkEquals(
                        Optional.of(savedStorageValue),
                        newValue,
                        "newValue"
                    );

                    SpreadsheetStorageSpreadsheetCellTest.this.fired = true;
                }
            },
            storageContext
        );

        this.saveAndCheck(
            storage,
            StorageValue.with(path)
                .setValue(
                    Optional.of(UNSAVED_CELL)
                ),
            storageContext,
            savedStorageValue.setPath(StoragePath.ROOT)
        );

        this.checkEquals(
            true,
            this.fired,
            "fired"
        );

        storage.save(
            StorageValue.with(path)
                .setValue(
                    Optional.of(
                        SPREADSHEET_CELL.setFormula(
                        SpreadsheetFormula.EMPTY.setText("Different should not be seen by StoreWatcher<SpreadsheetCell>")
                    ))
                ),
            storageContext
        );
    }

    private boolean fired;

    @Override
    public SpreadsheetStorageSpreadsheetCell createStorage() {
        return SpreadsheetStorageSpreadsheetCell.INSTANCE;
    }

    @Override
    public SpreadsheetStorageContext createContext() {
        return this.createContext(
            this.createSpreadsheetContext()
        );
    }

    private SpreadsheetStorageContext createContext(final SpreadsheetContext spreadsheetContext) {
        return SpreadsheetStorageContexts.spreadsheetContext(spreadsheetContext);
    }

    private SpreadsheetContext createSpreadsheetContext() {
        final SpreadsheetId spreadsheetId = SpreadsheetId.with(1);

        final SpreadsheetMetadataStore metadataStore = SpreadsheetMetadataStores.treeMap();

        final SpreadsheetFormatterSelector formatter = SpreadsheetFormatterSelector.DEFAULT_TEXT_FORMAT;

        metadataStore.save(
            SpreadsheetMetadata.EMPTY.set(
                    SpreadsheetMetadataPropertyName.LOCALE,
                    LOCALE
                ).loadFromLocale(CURRENCY_LOCALE_CONTEXT)
                .set(
                    SpreadsheetMetadataPropertyName.AUDIT_INFO,
                    AuditInfo.create(
                        USER,
                        LocalDateTime.MIN
                    )
                ).set(
                    SpreadsheetMetadataPropertyName.STYLE,
                    TextStyle.parse("width: 100px; height: 30px")
                ).set(
                    SpreadsheetMetadataPropertyName.DATE_FORMATTER,
                    formatter
                ).set(
                    SpreadsheetMetadataPropertyName.DATE_TIME_FORMATTER,
                    formatter
                ).set(
                    SpreadsheetMetadataPropertyName.ERROR_FORMATTER,
                    formatter
                ).set(
                    SpreadsheetMetadataPropertyName.NUMBER_FORMATTER,
                    formatter
                ).set(
                    SpreadsheetMetadataPropertyName.TEXT_FORMATTER,
                    formatter
                ).set(
                    SpreadsheetMetadataPropertyName.TIME_FORMATTER,
                    formatter
                ).set(
                    SpreadsheetMetadataPropertyName.COMPARATORS,
                    SpreadsheetComparatorAliasSet.EMPTY
                ).set(
                    SpreadsheetMetadataPropertyName.CONVERTERS,
                    SpreadsheetConvertersConverterProviders.ALL.aliasSet()
                ).set(
                    SpreadsheetMetadataPropertyName.EXPORTERS,
                    SpreadsheetExporterAliasSet.EMPTY
                ).set(
                    SpreadsheetMetadataPropertyName.FORM_HANDLERS,
                    FormHandlerAliasSet.EMPTY
                ).set(
                    SpreadsheetMetadataPropertyName.FORMATTERS,
                    SpreadsheetFormatterAliasSet.parse(formatter.name().text())
                ).set(
                    SpreadsheetMetadataPropertyName.FUNCTIONS,
                    SpreadsheetExpressionFunctions.EMPTY_ALIAS_SET
                ).set(
                    SpreadsheetMetadataPropertyName.IMPORTERS,
                    SpreadsheetImporterAliasSet.EMPTY
                ).set(
                    SpreadsheetMetadataPropertyName.PARSERS,
                    SpreadsheetParserAliasSet.EMPTY
                ).set(
                    SpreadsheetMetadataPropertyName.VALIDATORS,
                    ValidatorAliasSet.EMPTY
                ).setDefaults(
                    SpreadsheetMetadata.NON_LOCALE_DEFAULTS
                )
        );

        final StorageEnvironmentContext storageEnvironmentContext = STORAGE_ENVIRONMENT_CONTEXT.cloneEnvironment();

        storageEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContext.SPREADSHEET_ID,
            spreadsheetId
        );
        storageEnvironmentContext.setEnvironmentValue(
            SpreadsheetEnvironmentContext.SERVER_URL,
            SERVER_URL
        );

        final SpreadsheetFormatterProvider spreadsheetFormatterProvider = SpreadsheetFormatterProviders.spreadsheetFormatters();

        return SpreadsheetContexts.fixedSpreadsheetId(
            MEDIA_TYPE_DETECTOR,
            SPREADSHEET_METADATA_CREATOR,
            MULTIPLIER,
            SpreadsheetEngines.basic(),
            SpreadsheetStoreRepositories.treeMap(
                metadataStore
            ), // SpreadsheetStoreRepository
            (c) -> {
                throw new UnsupportedOperationException();
            }, // HttpRouter
            CURRENCY_LOCALE_CONTEXT,
            SpreadsheetEnvironmentContexts.basic(
                SPREADSHEET_METADATA_LOADER,
                SpreadsheetStorages.treeMapStore(),
                storageEnvironmentContext
            ),
            SpreadsheetProviders.basic(
                SpreadsheetComparatorProviders.empty(),
                SpreadsheetConvertersConverterProviders.spreadsheetConverters(
                    (ProviderContext p) -> Converters.never()
                ),
                SpreadsheetCurrencyExchangeRaterProviders.spreadsheetCurrency(
                    EXPRESSION_NUMBER_KIND::parse
                ),
                SpreadsheetExporterProviders.empty(),
                ExpressionFunctionProviders.empty(
                    SpreadsheetExpressionFunctions.NAME_CASE_SENSITIVITY
                ),
                spreadsheetFormatterProvider,
                FormHandlerProviders.empty(),
                SpreadsheetImporterProviders.empty(),
                SpreadsheetParserProviders.spreadsheetParsePattern(spreadsheetFormatterProvider),
                ValidatorProviders.validators()
            ),
            ProviderContexts.fake()
        );
    }

    // class............................................................................................................

    @Override
    public Class<SpreadsheetStorageSpreadsheetCell> type() {
        return SpreadsheetStorageSpreadsheetCell.class;
    }
}
