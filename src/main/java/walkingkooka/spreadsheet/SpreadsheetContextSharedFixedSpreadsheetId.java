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

package walkingkooka.spreadsheet;

import walkingkooka.ToStringBuilder;
import walkingkooka.convert.BinaryNumberConverterFunction;
import walkingkooka.currency.CurrencyLocaleContext;
import walkingkooka.net.email.EmailAddress;
import walkingkooka.net.header.MediaTypeDetector;
import walkingkooka.net.http.server.HttpHandler;
import walkingkooka.net.http.server.HttpHandlerContext;
import walkingkooka.net.http.server.HttpRequestAttribute;
import walkingkooka.plugin.ProviderContext;
import walkingkooka.route.Router;
import walkingkooka.spreadsheet.convert.SpreadsheetConverterContext;
import walkingkooka.spreadsheet.engine.SpreadsheetEngine;
import walkingkooka.spreadsheet.engine.SpreadsheetEngineContext;
import walkingkooka.spreadsheet.engine.SpreadsheetEngineContexts;
import walkingkooka.spreadsheet.engine.SpreadsheetMetadataMode;
import walkingkooka.spreadsheet.environment.SpreadsheetEnvironmentContext;
import walkingkooka.spreadsheet.meta.SpreadsheetId;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadata;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContext;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataContexts;
import walkingkooka.spreadsheet.meta.SpreadsheetMetadataCreator;
import walkingkooka.spreadsheet.provider.SpreadsheetProvider;
import walkingkooka.spreadsheet.store.repo.SpreadsheetStoreRepository;
import walkingkooka.terminal.TerminalContexts;
import walkingkooka.text.printer.IndentingPrinter;

import java.util.Locale;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * A {@link SpreadsheetContext} for a single unchanging {@link SpreadsheetId} for a single spreadsheet.
 */
final class SpreadsheetContextSharedFixedSpreadsheetId extends SpreadsheetContextShared {

    static SpreadsheetContextSharedFixedSpreadsheetId with(final MediaTypeDetector mediaTypeDetector,
                                                           final SpreadsheetMetadataCreator metadataCreator,
                                                           final BinaryNumberConverterFunction<SpreadsheetConverterContext> multiplier,
                                                           final SpreadsheetEngine spreadsheetEngine,
                                                           final SpreadsheetStoreRepository storeRepository,
                                                           final Function<SpreadsheetEngineContext, Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>>> httpRouterFactory,
                                                           final CurrencyLocaleContext currencyLocaleContext,
                                                           final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext,
                                                           final SpreadsheetProvider spreadsheetProvider,
                                                           final ProviderContext providerContext) {
        Objects.requireNonNull(mediaTypeDetector, "mediaTypeDetector");
        Objects.requireNonNull(metadataCreator, "metadataCreator");
        Objects.requireNonNull(multiplier, "multiplier");
        Objects.requireNonNull(spreadsheetEngine, "spreadsheetEngine");
        Objects.requireNonNull(storeRepository, "storeRepository");
        Objects.requireNonNull(httpRouterFactory, "httpRouterFactory");
        Objects.requireNonNull(currencyLocaleContext, "currencyLocaleContext");
        Objects.requireNonNull(spreadsheetEnvironmentContext, "spreadsheetEnvironmentContext");
        Objects.requireNonNull(spreadsheetProvider, "spreadsheetProvider");
        Objects.requireNonNull(providerContext, "providerContext");

        return new SpreadsheetContextSharedFixedSpreadsheetId(
            mediaTypeDetector,
            metadataCreator,
            multiplier,
            spreadsheetEngine,
            storeRepository,
            null, // SpreadsheetStoreRepository
            null, // SpreadsheetEngineContext will be created in ctor
            httpRouterFactory,
            null, // HttpRouter
            currencyLocaleContext,
            spreadsheetEnvironmentContext,
            spreadsheetProvider,
            providerContext
        );
    }

    private SpreadsheetContextSharedFixedSpreadsheetId(final MediaTypeDetector mediaTypeDetector,
                                                       final SpreadsheetMetadataCreator metadataCreator,
                                                       final BinaryNumberConverterFunction<SpreadsheetConverterContext> multiplier,
                                                       final SpreadsheetEngine spreadsheetEngine,
                                                       final SpreadsheetStoreRepository storeRepository,
                                                       final SpreadsheetMetadataContext spreadsheetMetadataContext,
                                                       final SpreadsheetEngineContext spreadsheetEngineContext,
                                                       final Function<SpreadsheetEngineContext, Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>>> httpRouterFactory,
                                                       final Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>> httpRouter,
                                                       final CurrencyLocaleContext currencyLocaleContext,
                                                       final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext,
                                                       final SpreadsheetProvider spreadsheetProvider,
                                                       final ProviderContext providerContext) {
        super(
            mediaTypeDetector,
            metadataCreator,
            multiplier,
            spreadsheetEngine,
            spreadsheetEngineContext,
            currencyLocaleContext,
            spreadsheetEnvironmentContext,
            spreadsheetProvider,
            providerContext
        );

        this.storeRepository = storeRepository;

        // lazy create
        this.spreadsheetMetadataContext = null != spreadsheetMetadataContext ?
            spreadsheetMetadataContext :
            SpreadsheetMetadataContexts.basic(
                new SpreadsheetMetadataCreator() {
                    @Override
                    public SpreadsheetMetadata createMetadata(final EmailAddress user,
                                                              final Optional<Locale> locale) {
                        return SpreadsheetContextSharedFixedSpreadsheetId.this.createMetadata(
                            user,
                            locale
                        );
                    }

                    @Override
                    public String toString() {
                        return "this"; // necessary to avoid StackOverflowError during #toString
                    }
                },
                storeRepository.metadatas()
            );

        this.httpRouter = httpRouter;
        this.httpRouterFactory = httpRouterFactory;
    }

    // storeRepository..................................................................................................

    @Override
    public SpreadsheetStoreRepository storeRepository() {
        return this.storeRepository;
    }

    private final SpreadsheetStoreRepository storeRepository;

    // SpreadsheetMetadataContextDelegator..............................................................................

    @Override
    public SpreadsheetMetadataContext spreadsheetMetadataContext() {
        return this.spreadsheetMetadataContext;
    }

    private final SpreadsheetMetadataContext spreadsheetMetadataContext;

    // SpreadsheetMetadataContextDelegator..............................................................................

    @Override
    SpreadsheetEngineContext createSpreadsheetEngineContext() {
        return SpreadsheetEngineContexts.spreadsheetContext(
            SpreadsheetMetadataMode.FORMULA,
            this, // SpreadsheetContext
            TerminalContexts.fake()
        );
    }

    // httpRouter......................................................................................................

    @Override
    public Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>> httpRouter() {
        if (null == this.httpRouter) {
            this.httpRouter = this.httpRouterFactory.apply(this.spreadsheetEngineContext());
        }
        return this.httpRouter;
    }

    /**
     * The lazy cached router for this spreadsheet.
     */
    private Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>> httpRouter;

    private final Function<SpreadsheetEngineContext, Router<HttpRequestAttribute<?>, HttpHandler<HttpHandlerContext>>> httpRouterFactory;

    // EnvironmentContext...............................................................................................

    @Override
    SpreadsheetContext replaceEnvironmentContext(final SpreadsheetEngineContext spreadsheetEngineContext,
                                                 final CurrencyLocaleContext currencyLocaleContext,
                                                 final SpreadsheetEnvironmentContext spreadsheetEnvironmentContext,
                                                 final SpreadsheetProvider spreadsheetProvider,
                                                 final ProviderContext providerContext) {
        return new SpreadsheetContextSharedFixedSpreadsheetId(
            this.mediaTypeDetector,
            this.metadataCreator,
            this.multiplier,
            this.spreadsheetEngine,
            this.storeRepository, // keep
            this.spreadsheetMetadataContext, // keep
            spreadsheetEngineContext,
            this.httpRouterFactory,
            null, // recreate HttpRouter,
            currencyLocaleContext,
            spreadsheetEnvironmentContext,
            spreadsheetProvider,
            providerContext
        );
    }

    @Override
    boolean canChangeSpreadsheetId() {
        return false;
    }

    // UsesToStringBuilder..............................................................................................

    @Override
    public void buildToString(final ToStringBuilder b) {
        b.label("mediaTypeDetector")
            .value(this.mediaTypeDetector)
            .label("metadataCreator")
            .value(this.metadataCreator)
            .label("multiplier")
            .value(this.multiplier)
            .label("storeRepository")
            .value(this.storeRepository)
            .label("spreadsheetMetadataContext")
            .value(this.spreadsheetMetadataContext)
            .label("httpRouterFactory")
            .value(this.httpRouterFactory)
            .label("currencyLocaleContext")
            .value(this.currencyLocaleContext)
            .label("spreadsheetEnvironmentContext")
            .value(this.spreadsheetEnvironmentContext)
            .label("spreadsheetProvider")
            .value(this.spreadsheetProvider)
            .label("providerContext")
            .value(this.providerContext);
    }

    // TreePrintable....................................................................................................

    @Override
    void printTreeProperties(final IndentingPrinter printer) {
        this.printTreeProperty(
            "mediaTypeDetector",
            this.mediaTypeDetector,
            printer
        );
        this.printTreeProperty(
            "metadataCreator",
            this.metadataCreator,
            printer
        );
        this.printTreeProperty(
            "multiplier",
            this.multiplier,
            printer
        );
        this.printTreeProperty(
            "storeRepository",
            this.storeRepository,
            printer
        );
        this.printTreeProperty(
            "spreadsheetMetadataContext",
            this.spreadsheetMetadataContext,
            printer
        );
        this.printTreeProperty(
            "httpRouterFactory",
            this.httpRouterFactory,
            printer
        );
        this.printTreeProperty(
            "currencyLocaleContext",
            this.currencyLocaleContext,
            printer
        );
        this.printTreeProperty(
            "spreadsheetEnvironmentContext",
            this.spreadsheetEnvironmentContext,
            printer
        );
        this.printTreeProperty(
            "spreadsheetProvider",
            this.spreadsheetProvider,
            printer
        );
        this.printTreeProperty(
            "providerContext",
            this.providerContext,
            printer
        );
    }
}
