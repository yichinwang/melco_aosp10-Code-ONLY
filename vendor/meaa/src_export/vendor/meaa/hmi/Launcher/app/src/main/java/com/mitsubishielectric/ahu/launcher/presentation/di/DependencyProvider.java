/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.di;

import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.content.Context;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.AppWidgetHostProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.BackgroundThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.CategoriesLabelResolverProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ConfigManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.IdGeneratorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LauncherServiceProxyProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.LidDataManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.MainThreadExecutorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.OperationsQueueProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common.ProviderCommonProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.GetAppPagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.HomePagesHolderProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PageUtilProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.PagesUpdatedListenerWrapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page.SavePagesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore.ItemSaverProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore.PageRestorerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.restore.WidgetRestorerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutCategoryRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutModeManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutResourceCleanerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutRestorerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutUtilProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.ShortcutsCommonProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.shortcut.UpdateShortcutsInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.AppWidgetTypeMapperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.AppWidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.InsertWidgetInteractorProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.SystemWidgetManagerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.SystemWidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.VehicleWidgetTypesFilterProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetFactoryProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetResourceCleanerProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.widget.WidgetTypeRepositoryProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di.AndroidShortcutHelperProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di.AndroidShortcutMapperProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di.AndroidShortcutReaderProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di.AndroidShortcutRuleManagerProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.di.LaunchAppProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common.ActivityViewNavigationProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common.DependencyInitializerProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common.ExternalInputManagerProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.common.LastPageHelperProvider;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.account.OnAccountInitializedListenerWrapperProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget.AppWidgetTypeDataResolverProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget.GetDisabledWidgetTypesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget.SwapWidgetsInteractorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget.SystemWidgetUpdatedListenerWrapperProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.di.widget.WidgetFragmentFactoryProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.AddShortcutInteractorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.AvailableCategoriesFilterProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.GetShortcutCategoriesInteractorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.GetShortcutsInteractorProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.ShortcutCommonProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.ShortcutUpdatesListenerWrapperProvider;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.ShortcutUpdatesTimeoutControllerProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.di.TBMAppsStatusUpdatedListenerWrapperProvider;
import com.mitsubishielectric.ahu.hmi.support.systemui.ActivityViewStateInformationManager;


/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class DependencyProvider {
    private final AppWidgetHostProvider<AppWidgetHost> mAppWidgetHostProvider;
    private final ShortcutCommonProvider mShortcutCommonProvider;
    private final WidgetResourceCleanerProvider mWidgetResourceCleanerProvider;
    private final ShortcutResourceCleanerProvider mShortcutResourceCleanerProvider;
    private final PageFactoryProvider mPageFactoryProvider;
    private final PageRestorerProvider mPageRestorerProvider;
    private final InsertWidgetInteractorProvider mInsertWidgetInteractorProvider;
    private final SwapWidgetsInteractorProvider mSwapWidgetsInteractorProvider;
    private final WidgetFactoryProvider mWidgetFactoryProvider;
    private final WidgetTypeRepositoryProvider mWidgetTypeRepositoryProvider;
    private final AppWidgetManager mAppWidgetManager;
    private final WidgetFragmentFactoryProvider mWidgetFragmentFactoryProvider;
    private final ShortcutRestorerProvider mShortcutRestorerProvider;
    private final ShortcutModeManagerProvider mShortcutModeManagerProvider;
    private final PlatformServicesManagerProvider mPlatformServicesManagerProvider;
    private final GetDisabledWidgetTypesInteractorProvider mDisabledWidgetTypesInteractorProvider;
    private final GetShortcutCategoriesInteractorProvider mGetShortcutCategoriesInteractorProvider;
    private final AddShortcutInteractorProvider mAddShortcutInteractorProvider;
    private final DependencyInitializerProvider mDependencyInitializerProvider;
    private final LauncherServiceProxyProvider mLauncherServiceProxyProvider;
    private final ItemSaverProvider mItemSaverProvider;
    private final HomePagesHolderProvider mHomePagesHolderProvider;
    private final OnAccountInitializedListenerWrapperProvider mOnAccountInitializedListenerWrapperProvider;
    private final ShortcutUpdatesListenerWrapperProvider mShortcutUpdatesListenerWrapperProvider;
    private final SystemWidgetUpdatedListenerWrapperProvider mSystemWidgetUpdatedListenerWrapperProvider;
    private final ExternalInputManagerProvider mExternalInputManagerProvider;
    private final TBMAppsStatusUpdatedListenerWrapperProvider mTBMAppsStatusUpdatedListenerWrapperProvider;
    private final ActivityViewNavigationProvider mActivityViewNavigationProvider;
    private final AndroidShortcutReaderProvider mAndroidShortcutReaderProvider;
    private final AndroidShortcutHelperProvider mAndroidShortcutHelperProvider;
    private final AndroidShortcutRuleManagerProvider mAndroidShortcutRuleManagerProvider;
    private final ShortcutsCommonProvider mShortcutsCommonProvider;
    private final ActivityViewStateInformationManager mActivityViewStateInformationManager;
    private final OperationsQueueProvider mOperationsQueueProvider;
    private final GetAppPagesInteractorProvider mGetAppPagesInteractorProvider;
    private final SavePagesInteractorProvider mSavePagesInteractorProvider;
    private final PageUtilProvider mPageUtilProvider;
    private final LastPageHelperProvider mLastPageHelperProvider;
    private final ShortcutUpdatesTimeoutControllerProvider mShortcutUpdatesTimeoutControllerProvider;
    private final MainThreadExecutorProvider mMainThreadExecutorProvider;
    private final BackgroundThreadExecutorProvider mBackgroundThreadExecutorProvider;
    private final LidDataManagerProvider mLidDataManagerProvider;

    public DependencyProvider(Context context) {
        mAppWidgetManager = AppWidgetManager.getInstance(context);
        ProviderCommonProvider providerCommonProvider = new ProviderCommonProvider(context,
                mAppWidgetManager);
        VehicleConfigManager vehicleConfigManager = VehicleConfigManager.getInstance();
        ConfigManagerProvider configManagerProvider
                = new ConfigManagerProvider(vehicleConfigManager);
        LauncherExtServiceManager launcherExtServiceManager
                = LauncherExtServiceManager.getInstance();
        CategoriesLabelResolverProvider categoriesLabelResolverProvider =
                new CategoriesLabelResolverProvider(context, launcherExtServiceManager);
        ShortcutCategoryRepositoryProvider shortcutCategoryRepositoryProvider =
                new ShortcutCategoryRepositoryProvider(context, providerCommonProvider,
                        configManagerProvider, categoriesLabelResolverProvider);
        mAppWidgetHostProvider = new AppWidgetHostProvider<>(context);
        mLauncherServiceProxyProvider = new LauncherServiceProxyProvider(context);
        mShortcutResourceCleanerProvider
                = new ShortcutResourceCleanerProvider(mLauncherServiceProxyProvider);
        mWidgetResourceCleanerProvider =
                new WidgetResourceCleanerProvider(mShortcutResourceCleanerProvider,
                        mLauncherServiceProxyProvider);
        IdGeneratorProvider idGeneratorProvider = new IdGeneratorProvider();
        SystemWidgetManagerProvider systemWidgetManagerProvider =
                new SystemWidgetManagerProvider(mAppWidgetManager, mLauncherServiceProxyProvider);
        mWidgetFactoryProvider = new WidgetFactoryProvider(idGeneratorProvider,
                systemWidgetManagerProvider);
        mPageFactoryProvider = new PageFactoryProvider(idGeneratorProvider, mWidgetFactoryProvider);
        mPageUtilProvider = new PageUtilProvider();
        ShortcutMapperProvider shortcutMapperProvider = new ShortcutMapperProvider();
        PageMapperProvider pageMapperProvider = new PageMapperProvider(mPageFactoryProvider,
                mWidgetFactoryProvider, shortcutMapperProvider);
        mOperationsQueueProvider = new OperationsQueueProvider();
        ShortcutUtilProvider shortcutUtilProvider = new ShortcutUtilProvider();
        ShortcutRepositoryProvider shortcutRepositoryProvider =
                new ShortcutRepositoryProvider(shortcutUtilProvider);
        mMainThreadExecutorProvider = new MainThreadExecutorProvider();
        mBackgroundThreadExecutorProvider = new BackgroundThreadExecutorProvider();
        mOnAccountInitializedListenerWrapperProvider =
                new OnAccountInitializedListenerWrapperProvider(mBackgroundThreadExecutorProvider);
        PagesUpdatedListenerWrapperProvider pagesUpdatedListenerWrapperProvider =
                new PagesUpdatedListenerWrapperProvider(mMainThreadExecutorProvider);
        mHomePagesHolderProvider = new HomePagesHolderProvider(
                mOnAccountInitializedListenerWrapperProvider, pagesUpdatedListenerWrapperProvider,
                mLauncherServiceProxyProvider, pageMapperProvider);

        mSavePagesInteractorProvider = new SavePagesInteractorProvider(mHomePagesHolderProvider,
                mOperationsQueueProvider);
        mGetAppPagesInteractorProvider =
                new GetAppPagesInteractorProvider(mHomePagesHolderProvider, mOperationsQueueProvider);
        UpdateShortcutsInteractorProvider updateShortcutsInteractorProvider =
                new UpdateShortcutsInteractorProvider(mGetAppPagesInteractorProvider,
                        mSavePagesInteractorProvider, shortcutRepositoryProvider,
                        mOperationsQueueProvider);
        GetShortcutsInteractorProvider getShortcutsInteractorProvider =
                new GetShortcutsInteractorProvider(mGetAppPagesInteractorProvider,
                        shortcutRepositoryProvider, mOperationsQueueProvider);
        mShortcutModeManagerProvider = new ShortcutModeManagerProvider(mAppWidgetManager);
        LaunchAppProvider mLaunchAppProvider = new LaunchAppProvider(context);
        mAndroidShortcutReaderProvider = new AndroidShortcutReaderProvider(mLaunchAppProvider);
        mAndroidShortcutHelperProvider = new AndroidShortcutHelperProvider(context, mLaunchAppProvider);
        AndroidShortcutMapperProvider androidShortcutMapperProvider =
                new AndroidShortcutMapperProvider(mAndroidShortcutReaderProvider,
                mAndroidShortcutHelperProvider);
        mShortcutUpdatesListenerWrapperProvider =
                new ShortcutUpdatesListenerWrapperProvider(mMainThreadExecutorProvider);
        mShortcutCommonProvider = new ShortcutCommonProvider(context,
                updateShortcutsInteractorProvider, getShortcutsInteractorProvider,
                mAppWidgetManager, mLauncherServiceProxyProvider, mAndroidShortcutReaderProvider,
                mAndroidShortcutHelperProvider, mShortcutModeManagerProvider,
                mShortcutUpdatesListenerWrapperProvider);
        mAndroidShortcutRuleManagerProvider = new AndroidShortcutRuleManagerProvider(
                androidShortcutMapperProvider, mShortcutCommonProvider);
        mShortcutRestorerProvider = new ShortcutRestorerProvider(mLauncherServiceProxyProvider);
        WidgetRestorerProvider widgetRestorerProvider =
                new WidgetRestorerProvider(mLauncherServiceProxyProvider);
        mItemSaverProvider = new ItemSaverProvider(mAppWidgetManager, mAppWidgetHostProvider);
        mPageRestorerProvider = new PageRestorerProvider(widgetRestorerProvider,
                mWidgetFactoryProvider, mShortcutRestorerProvider, mItemSaverProvider);
        mInsertWidgetInteractorProvider =
                new InsertWidgetInteractorProvider(mGetAppPagesInteractorProvider,
                        mSavePagesInteractorProvider, mPageUtilProvider, mOperationsQueueProvider,
                        mWidgetResourceCleanerProvider);
        mSwapWidgetsInteractorProvider =
                new SwapWidgetsInteractorProvider(mGetAppPagesInteractorProvider,
                        mSavePagesInteractorProvider, mOperationsQueueProvider,
                        systemWidgetManagerProvider, mPageUtilProvider);
        AppWidgetTypeMapperProvider appWidgetTypeMapperProvider =
                new AppWidgetTypeMapperProvider(context);
        VehicleWidgetTypesFilterProvider vehicleWidgetTypesFilterProvider =
                new VehicleWidgetTypesFilterProvider();
        AppWidgetTypeRepositoryProvider appWidgetTypeRepositoryProvider =
                new AppWidgetTypeRepositoryProvider(appWidgetTypeMapperProvider, vehicleWidgetTypesFilterProvider);
        mPlatformServicesManagerProvider = new PlatformServicesManagerProvider(context);
        mLidDataManagerProvider = new LidDataManagerProvider(mPlatformServicesManagerProvider);
        SystemWidgetTypeRepositoryProvider systemWidgetTypeRepositoryProvider =
                new SystemWidgetTypeRepositoryProvider(providerCommonProvider,
                        configManagerProvider, mLidDataManagerProvider, context);
        mWidgetTypeRepositoryProvider =
                new WidgetTypeRepositoryProvider(appWidgetTypeRepositoryProvider,
                        systemWidgetTypeRepositoryProvider);
        AppWidgetTypeDataResolverProvider appWidgetTypeDataResolverProvider =
                new AppWidgetTypeDataResolverProvider();
        mWidgetFragmentFactoryProvider =
                new WidgetFragmentFactoryProvider(mWidgetTypeRepositoryProvider,
                        appWidgetTypeDataResolverProvider);
        mShortcutsCommonProvider = new ShortcutsCommonProvider(mAppWidgetManager);
        mDisabledWidgetTypesInteractorProvider = new GetDisabledWidgetTypesInteractorProvider(
                mGetAppPagesInteractorProvider, mWidgetTypeRepositoryProvider);
        mExternalInputManagerProvider =  new ExternalInputManagerProvider(mPlatformServicesManagerProvider);
        AvailableCategoriesFilterProvider availableCategoriesFilterProvider
                = new AvailableCategoriesFilterProvider(launcherExtServiceManager);
        mGetShortcutCategoriesInteractorProvider =
                new GetShortcutCategoriesInteractorProvider(shortcutCategoryRepositoryProvider,
                        availableCategoriesFilterProvider);
        mAddShortcutInteractorProvider = new AddShortcutInteractorProvider(
                getShortcutsInteractorProvider, updateShortcutsInteractorProvider,
                mOperationsQueueProvider);
        mDependencyInitializerProvider = new DependencyInitializerProvider(context,
                mPlatformServicesManagerProvider, mLauncherServiceProxyProvider,
                mShortcutUpdatesListenerWrapperProvider, mHomePagesHolderProvider);
        mSystemWidgetUpdatedListenerWrapperProvider =
                new SystemWidgetUpdatedListenerWrapperProvider(mMainThreadExecutorProvider);
        mTBMAppsStatusUpdatedListenerWrapperProvider =
                new TBMAppsStatusUpdatedListenerWrapperProvider(mMainThreadExecutorProvider);
        mActivityViewNavigationProvider = new ActivityViewNavigationProvider(context);

        // TODO: init only for carlines with ActivityView-based widget (Navigation)
        mActivityViewStateInformationManager = ActivityViewStateInformationManager.getInstance();
        mActivityViewStateInformationManager.init(context);
        mLastPageHelperProvider = new LastPageHelperProvider(context);
        mShortcutUpdatesTimeoutControllerProvider =
                new ShortcutUpdatesTimeoutControllerProvider(mBackgroundThreadExecutorProvider);
    }

    public AppWidgetHostProvider<AppWidgetHost> getAppWidgetHostProvider() {
        return mAppWidgetHostProvider;
    }

    public ShortcutCommonProvider getShortcutCommonProvider() {
        return mShortcutCommonProvider;
    }

    public WidgetResourceCleanerProvider getWidgetResourceCleanerProvider() {
        return mWidgetResourceCleanerProvider;
    }

    public ShortcutResourceCleanerProvider getShortcutResourceCleanerProvider() {
        return mShortcutResourceCleanerProvider;
    }

    public PageFactoryProvider getPageFactoryProvider() {
        return mPageFactoryProvider;
    }

    public PageRestorerProvider getPageRestorerProvider() {
        return mPageRestorerProvider;
    }

    public InsertWidgetInteractorProvider getInsertWidgetInteractorProvider() {
        return mInsertWidgetInteractorProvider;
    }

    public SwapWidgetsInteractorProvider getSwapWidgetsInteractorProvider() {
        return mSwapWidgetsInteractorProvider;
    }

    public WidgetFactoryProvider getWidgetFactoryProvider() {
        return mWidgetFactoryProvider;
    }

    public WidgetTypeRepositoryProvider getWidgetTypeRepositoryProvider() {
        return mWidgetTypeRepositoryProvider;
    }

    public AppWidgetManager getAppWidgetManager() {
        return mAppWidgetManager;
    }

    public WidgetFragmentFactoryProvider getWidgetFragmentFactoryProvider() {
        return mWidgetFragmentFactoryProvider;
    }

    public ShortcutRestorerProvider getShortcutRestorerProvider() {
        return mShortcutRestorerProvider;
    }

    public ShortcutModeManagerProvider getShortcutModeManagerProvider() {
        return mShortcutModeManagerProvider;
    }

    public PlatformServicesManagerProvider getPlatformServicesManagerProvider() {
        return mPlatformServicesManagerProvider;
    }

    public GetDisabledWidgetTypesInteractorProvider getDisabledWidgetTypesInteractor() {
        return mDisabledWidgetTypesInteractorProvider;
    }

    public GetShortcutCategoriesInteractorProvider getGetShortcutCategoriesInteractorProvider() {
        return mGetShortcutCategoriesInteractorProvider;
    }

    public DependencyInitializerProvider getDependencyInitializerProvider() {
        return mDependencyInitializerProvider;
    }

    public AddShortcutInteractorProvider getAddShortcutInteractorProvider() {
        return mAddShortcutInteractorProvider;
    }

    public LauncherServiceProxyProvider getLauncherServiceProxyProvider() {
        return mLauncherServiceProxyProvider;
    }

    public ItemSaverProvider getItemSaverProvider() {
        return mItemSaverProvider;
    }

    public HomePagesHolderProvider getHomePagesHolderProvider() {
        return mHomePagesHolderProvider;
    }

    public OnAccountInitializedListenerWrapperProvider getOnAccountInitializedListenerWrapperProvider() {
        return mOnAccountInitializedListenerWrapperProvider;
    }

    public ShortcutUpdatesListenerWrapperProvider getShortcutUpdatesListenerWrapperProvider() {
        return mShortcutUpdatesListenerWrapperProvider;
    }

    public SystemWidgetUpdatedListenerWrapperProvider getSystemWidgetUpdatedListenerWrapperProvider() {
        return mSystemWidgetUpdatedListenerWrapperProvider;
    }

    public ExternalInputManagerProvider getExternalInputManagerProvider() {
        return mExternalInputManagerProvider;
    }

    public TBMAppsStatusUpdatedListenerWrapperProvider getTBMAppsStatusUpdatedListenerWrapperProvider() {
        return mTBMAppsStatusUpdatedListenerWrapperProvider;
    }

    public ActivityViewNavigationProvider getActivityViewNavigationProvider() {
        return mActivityViewNavigationProvider;
    }

    public AndroidShortcutReaderProvider getAndroidShortcutReaderProvider() {
        return mAndroidShortcutReaderProvider;
    }

    public AndroidShortcutHelperProvider getAndroidShortcutHelperProvider() {
        return mAndroidShortcutHelperProvider;
    }

    public AndroidShortcutRuleManagerProvider getAndroidShortcutRuleManagerProvider() {
        return mAndroidShortcutRuleManagerProvider;
    }

    public ShortcutsCommonProvider getShortcutsCommonProvider() {
        return mShortcutsCommonProvider;
    }

    public ActivityViewStateInformationManager getActivityViewStateInformationManager() {
        return mActivityViewStateInformationManager;
    }

    public OperationsQueueProvider getOperationsQueueProvider() {
        return mOperationsQueueProvider;
    }

    public GetAppPagesInteractorProvider getGetAppPagesInteractorProvider() {
        return mGetAppPagesInteractorProvider;
    }

    public SavePagesInteractorProvider getSavePagesInteractorProvider() {
        return mSavePagesInteractorProvider;
    }

    public PageUtilProvider getPageUtilProvider() {
        return mPageUtilProvider;
    }

    public LastPageHelperProvider getLastPageHelperProvider() {
        return mLastPageHelperProvider;
    }

    public ShortcutUpdatesTimeoutControllerProvider getShortcutUpdatesTimeoutControllerProvider() {
        return mShortcutUpdatesTimeoutControllerProvider;
    }

    public MainThreadExecutorProvider getMainThreadExecutorProvider() {
        return mMainThreadExecutorProvider;
    }

    public LidDataManagerProvider getLidDataManagerProvider() {
        return mLidDataManagerProvider;
    }
}
