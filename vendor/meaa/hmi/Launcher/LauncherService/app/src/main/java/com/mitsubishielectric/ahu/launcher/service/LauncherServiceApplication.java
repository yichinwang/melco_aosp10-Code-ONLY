/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.service;

import android.app.Application;
import android.appwidget.AppWidgetManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.StrictMode;

import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.VehicleBrandPageParamsFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.AccountManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.AccountRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.AccountStorageProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.DeleteAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.GetAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.SaveAccountDataInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.CategoriesLabelResolverProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ConfigManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.IdGeneratorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LidDataManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.InitPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageSourceProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore.ItemSaverProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore.PageRestorerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore.WidgetRestorerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ModifyShortcutInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutModeManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutResourceCleanerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutRestorerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutUtilProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutsCommonProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.AppWidgetTypeMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.AppWidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.CleanWidgetResourcesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.SystemWidgetManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.VehicleWidgetTypesFilterProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetResourceCleanerProvider;
import com.mitsubishielectric.ahu.launcher.service.account.AccountChangeHandler;
import com.mitsubishielectric.ahu.launcher.service.di.ConfigChangeHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.LauncherServiceInterfaceProvider;
import com.mitsubishielectric.ahu.launcher.service.di.account.AccountChangeHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.account.AccountChangeNotifierProvider;
import com.mitsubishielectric.ahu.launcher.service.di.account.KeepCurrentDataResolverProvider;
import com.mitsubishielectric.ahu.launcher.service.di.lastmode.LastModeProvider;
import com.mitsubishielectric.ahu.launcher.service.di.meaawidget.MeaaWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.service.di.page.AvailablePageLayoutTypesFilterProvider;
import com.mitsubishielectric.ahu.launcher.service.di.page.DefaultPagesProviderFactoryProvider;
import com.mitsubishielectric.ahu.launcher.service.di.page.PagesProcessorProvider;
import com.mitsubishielectric.ahu.launcher.service.di.page.PagesUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.shortcut.ShortcutViewsUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.tbm.TBMAppsStatusUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.di.widget.WidgetViewsUpdateHandlerProvider;
import com.mitsubishielectric.ahu.launcher.service.meaawidget.MeaaWidgetHost;
import com.mitsubishielectric.ahu.launcher.service.shortcut.ShortcutViewsUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.tbm.TBMAppsStatusUpdateHandler;
import com.mitsubishielectric.ahu.launcher.service.widget.SystemWidgetViewsUpdateHandler;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.CategoriesLabelResolverProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ProviderCommonProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.AvailableAppsRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.Installed2ndPartyBrandPageWidgetsFilterProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.Installed2ndPartyBrandPageWidgetsRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetBrandPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutCategoryRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.SystemWidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetTypeRepositoryProvider;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class LauncherServiceApplication extends Application {
    private static final String TAG = LauncherServiceApplication.class.getSimpleName();
    private static final String USER_DEBUG = "userdebug";
    private LauncherServiceInterface mLauncherServiceInterface;
    private ConfigChangeHandler mConfigChangeHandler;

    @Override
    public void onCreate() {
        GLog.initLogdog(Logger.MEAA_HOME_FUNCTION_ID);
        GLog.d(TAG, "onCreate(); this = " + this);
        initStrictMode();
        super.onCreate();
        initializeDependencies();
    }

    private void initStrictMode() {
        GLog.d(TAG, "initStrictMode(); this = " + this);
        if (Build.TYPE.equals(USER_DEBUG)) {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build());
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
                    .detectAll()
                    .penaltyLog()
                    .build());
        }
    }

    // TODO move providers to dependency provider
    private void initializeDependencies() {
        GLog.d(TAG, "initializeDependencies()");
        ScreenDiagonal.init(this);
        MeaaWidgetHostProvider appWidgetHostProvider = new MeaaWidgetHostProvider(this);
        MeaaWidgetHost meaaWidgetHost = appWidgetHostProvider.get();
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        ProviderCommonProvider providerCommonProvider = new ProviderCommonProvider(getApplicationContext(),
                appWidgetManager);
        LauncherServiceProxyProvider launcherServiceProxyProvider =
                new LauncherServiceProxyProvider(this);
        LauncherServiceProxy launcherServiceProxy = launcherServiceProxyProvider.get();
        launcherServiceProxy.init();
        PageSourceProvider pageSourceProvider = new PageSourceProvider(this);
        ShortcutMapperProvider shortcutMapperProvider = new ShortcutMapperProvider();
        IdGeneratorProvider idGeneratorProvider = new IdGeneratorProvider();
        SystemWidgetManagerProvider systemWidgetManagerProvider =
                new SystemWidgetManagerProvider(appWidgetManager, launcherServiceProxyProvider);
        WidgetFactoryProvider widgetFactoryProvider = new WidgetFactoryProvider(idGeneratorProvider,
                systemWidgetManagerProvider);
        PageFactoryProvider pageFactoryProvider = new PageFactoryProvider(idGeneratorProvider,
                widgetFactoryProvider);
        PageMapperProvider pageMapperProvider = new PageMapperProvider(pageFactoryProvider,
                widgetFactoryProvider, shortcutMapperProvider);
        AccountStorageProvider accountStorageProvider =
                new AccountStorageProvider(this);
        AccountRepositoryProvider accountRepositoryProvider =
                new AccountRepositoryProvider(accountStorageProvider, pageMapperProvider,
                        pageSourceProvider);
        OperationsQueueProvider operationsQueueProvider = new OperationsQueueProvider();
        GetAccountDataInteractorProvider getAccountDataInteractorProvider =
                new GetAccountDataInteractorProvider(accountRepositoryProvider,
                        operationsQueueProvider);
        SaveAccountDataInteractorProvider saveAccountDataInteractorProvider =
                new SaveAccountDataInteractorProvider(accountRepositoryProvider,
                        operationsQueueProvider);
        AccountManagerProvider accountManagerProvider = new AccountManagerProvider();
        PageRepositoryProvider pageRepositoryProvider =
                new PageRepositoryProvider(getAccountDataInteractorProvider,
                        saveAccountDataInteractorProvider, accountManagerProvider);
        ShortcutUtilProvider shortcutUtilProvider = new ShortcutUtilProvider();
        MainThreadExecutorProvider mainThreadExecutorProvider = new MainThreadExecutorProvider();
        GetPagesInteractorProvider getPagesInteractorProvider =
                new GetPagesInteractorProvider(pageRepositoryProvider, operationsQueueProvider);
        WidgetRestorerProvider widgetRestorerProvider =
                new WidgetRestorerProvider(launcherServiceProxyProvider);
        ShortcutRestorerProvider shortcutRestorerProvider =
                new ShortcutRestorerProvider(launcherServiceProxyProvider);
        ItemSaverProvider itemSaverProvider = new ItemSaverProvider(appWidgetManager,
                appWidgetHostProvider);
        PageRestorerProvider pageRestorerProvider = new PageRestorerProvider(widgetRestorerProvider,
                widgetFactoryProvider, shortcutRestorerProvider, itemSaverProvider);
        InitPagesInteractorProvider initPagesInteractorProvider =
                new InitPagesInteractorProvider(pageRepositoryProvider, operationsQueueProvider);
        DeleteAccountDataInteractorProvider deleteAccountDataInteractorProvider =
                new DeleteAccountDataInteractorProvider(accountRepositoryProvider,
                        operationsQueueProvider);
        KeepCurrentDataResolverProvider keepCurrentDataResolverProvider =
                new KeepCurrentDataResolverProvider(pageRestorerProvider,
                        getAccountDataInteractorProvider, initPagesInteractorProvider,
                        mainThreadExecutorProvider);
        PlatformServicesManagerProvider platformServicesManagerProvider =
                new PlatformServicesManagerProvider(this);
        PlatformServicesManager platformServicesManager = platformServicesManagerProvider.get();
        AccountChangeNotifierProvider accountChangeNotifierProvider =
                new AccountChangeNotifierProvider(platformServicesManagerProvider,
                        mainThreadExecutorProvider);
        LauncherExtServiceManager launcherExtServiceManager =
                LauncherExtServiceManager.getInstance();
        launcherExtServiceManager.init(platformServicesManager);
        meaaWidgetHost.startListening();
        ShortcutResourceCleanerProvider shortcutResourceCleanerProvider
                = new ShortcutResourceCleanerProvider(launcherServiceProxyProvider);
        ModifyShortcutInteractorProvider modifyShortcutInteractorProvider =
                new ModifyShortcutInteractorProvider(getPagesInteractorProvider,
                        initPagesInteractorProvider, shortcutUtilProvider, operationsQueueProvider,
                        pageMapperProvider);
        ShortcutModeManagerProvider shortcutModeManagerProvider =
                new ShortcutModeManagerProvider(appWidgetManager);
        ShortcutsCommonProvider shortcutsCommonProvider =
                new ShortcutsCommonProvider(appWidgetManager);
        ShortcutViewsUpdateHandlerProvider shortcutViewsUpdateHandlerProvider =
                new ShortcutViewsUpdateHandlerProvider(appWidgetHostProvider, appWidgetManager,
                        this, shortcutResourceCleanerProvider,
                        modifyShortcutInteractorProvider, shortcutModeManagerProvider,
                        shortcutsCommonProvider);
        ShortcutViewsUpdateHandler shortcutViewsUpdateHandler
                = shortcutViewsUpdateHandlerProvider.get();
        shortcutViewsUpdateHandler.init();
        WidgetResourceCleanerProvider widgetResourceCleanerProvider =
                new WidgetResourceCleanerProvider(shortcutResourceCleanerProvider,
                        launcherServiceProxyProvider);
        VehicleConfigManager vehicleConfigManager = new VehicleConfigManager();
        ConfigManagerProvider configManagerProvider
                = new ConfigManagerProvider(vehicleConfigManager);
        AppWidgetTypeMapperProvider appWidgetTypeMapperProvider =
                new AppWidgetTypeMapperProvider(this);
        VehicleWidgetTypesFilterProvider vehicleWidgetTypesFilterProvider =
                new VehicleWidgetTypesFilterProvider();
        AppWidgetTypeRepositoryProvider appWidgetTypeRepositoryProvider =
                new AppWidgetTypeRepositoryProvider(appWidgetTypeMapperProvider,
                        vehicleWidgetTypesFilterProvider);
        DefaultPagesProviderFactoryProvider defaultPagesProviderFactoryProvider =
                new DefaultPagesProviderFactoryProvider(pageFactoryProvider,
                        widgetFactoryProvider, appWidgetTypeRepositoryProvider);
        CleanWidgetResourcesInteractorProvider cleanWidgetResourcesInteractorProvider =
                new CleanWidgetResourcesInteractorProvider(widgetResourceCleanerProvider);
        AvailablePageLayoutTypesFilterProvider availablePageLayoutTypesFilterProvider =
                new AvailablePageLayoutTypesFilterProvider(pageFactoryProvider,
                        cleanWidgetResourcesInteractorProvider);
        LidDataManagerProvider lidDataManagerProvider =
                new LidDataManagerProvider(platformServicesManagerProvider);
        SystemWidgetTypeRepositoryProvider systemWidgetTypeRepositoryProvider =
                new SystemWidgetTypeRepositoryProvider(providerCommonProvider,
                        configManagerProvider, lidDataManagerProvider, getApplicationContext());
        WidgetTypeRepositoryProvider widgetTypeRepositoryProvider =
                new WidgetTypeRepositoryProvider(appWidgetTypeRepositoryProvider,
                        systemWidgetTypeRepositoryProvider);
        CategoriesLabelResolverProvider categoriesLabelResolverProvider =
                new CategoriesLabelResolverProvider(getApplicationContext(), launcherExtServiceManager);
        ShortcutCategoryRepositoryProvider shortcutCategoryRepositoryProvider =
                new ShortcutCategoryRepositoryProvider(getApplicationContext(), providerCommonProvider,
                        configManagerProvider, categoriesLabelResolverProvider);
        Installed2ndPartyBrandPageWidgetsRepositoryProvider installed2ndPartyBrandPageWidgetsRepositoryProvider =
                new Installed2ndPartyBrandPageWidgetsRepositoryProvider(providerCommonProvider);
        Installed2ndPartyBrandPageWidgetsFilterProvider installed2ndPartyBrandPageWidgetsFilterProvider =
                new Installed2ndPartyBrandPageWidgetsFilterProvider(
                        configManagerProvider, installed2ndPartyBrandPageWidgetsRepositoryProvider);
        AvailableAppsRepositoryProvider availableAppsRepositoryProvider =
                new AvailableAppsRepositoryProvider(getApplicationContext());
        VehicleBrandPageParamsFactory vehicleBrandPageParamsFactory = new VehicleBrandPageParamsFactory(
                configManagerProvider.get());
        GetBrandPagesInteractorProvider brandPagesInteractorProvider =
                new GetBrandPagesInteractorProvider(vehicleBrandPageParamsFactory, operationsQueueProvider,
                        installed2ndPartyBrandPageWidgetsFilterProvider, availableAppsRepositoryProvider,
                        shortcutCategoryRepositoryProvider, widgetTypeRepositoryProvider,
                        pageFactoryProvider, widgetFactoryProvider,
                        appWidgetHostProvider, appWidgetManager);
        PagesProcessorProvider pagesProcessorProvider =
                new PagesProcessorProvider(defaultPagesProviderFactoryProvider,
                        initPagesInteractorProvider, availablePageLayoutTypesFilterProvider,
                        brandPagesInteractorProvider);
        WidgetViewsUpdateHandlerProvider widgetViewsUpdateHandlerProvider =
                new WidgetViewsUpdateHandlerProvider(appWidgetHostProvider, appWidgetManager,
                        this);
        SystemWidgetViewsUpdateHandler systemWidgetViewsUpdateHandler
                = widgetViewsUpdateHandlerProvider.get();
        systemWidgetViewsUpdateHandler.init();
        PagesUpdateHandlerProvider pagesUpdateHandlerProvider =
                new PagesUpdateHandlerProvider(pageRepositoryProvider, initPagesInteractorProvider,
                        getPagesInteractorProvider, pageMapperProvider, mainThreadExecutorProvider);
        AccountChangeHandlerProvider accountChangeHandlerProvider =
                new AccountChangeHandlerProvider(accountManagerProvider,
                        pagesProcessorProvider, shortcutViewsUpdateHandlerProvider,
                        accountChangeNotifierProvider, keepCurrentDataResolverProvider,
                        mainThreadExecutorProvider, widgetViewsUpdateHandlerProvider,
                        pagesUpdateHandlerProvider, getAccountDataInteractorProvider,
                        deleteAccountDataInteractorProvider);
        AccountChangeHandler accountChangeHandler = accountChangeHandlerProvider.get();
        accountChangeHandler.init();
        TBMAppsStatusUpdateHandlerProvider tbmAppsStatusUpdateHandlerProvider =
                new TBMAppsStatusUpdateHandlerProvider(this);
        TBMAppsStatusUpdateHandler tbmAppsStatusUpdateHandler = tbmAppsStatusUpdateHandlerProvider.get();
        tbmAppsStatusUpdateHandler.init();
        LastModeProvider lastModeProvider = new LastModeProvider(this, accountChangeNotifierProvider);
        LauncherServiceInterfaceProvider launcherServiceInterfaceProvider =
                new LauncherServiceInterfaceProvider(appWidgetHostProvider,
                        shortcutViewsUpdateHandlerProvider, tbmAppsStatusUpdateHandlerProvider,
                        appWidgetManager, accountChangeHandlerProvider, mainThreadExecutorProvider,
                        widgetViewsUpdateHandlerProvider, pagesUpdateHandlerProvider,
                        lastModeProvider, modifyShortcutInteractorProvider);
        mLauncherServiceInterface = launcherServiceInterfaceProvider.get();
        ConfigChangeHandlerProvider configChangeHandlerProvider =
                new ConfigChangeHandlerProvider(shortcutViewsUpdateHandlerProvider);
        mConfigChangeHandler = configChangeHandlerProvider.get();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        GLog.d(TAG, "onConfigurationChanged(); newConfig = " + newConfig);
        mConfigChangeHandler.onConfigurationChanged(newConfig);
    }

    public LauncherServiceInterface getLauncherServiceInterface() {
        return mLauncherServiceInterface;
    }
}
