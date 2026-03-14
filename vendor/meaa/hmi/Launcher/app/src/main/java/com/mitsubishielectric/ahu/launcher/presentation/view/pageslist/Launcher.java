/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.pageslist;

import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.google.android.material.tabs.TabLayout;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragmentActivity;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.vehicleconfig.VehicleConfig;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.DisposableContainer;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.config.LidDataManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.AddPageInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.GetAppPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.RemovePageInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.ReorderPagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.SavePagesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.SubscribePagesUpdateInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageFactory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.OnAccountInitializedListenerWrapper;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.ScreenDiagonal;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.PageRestorer;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.RestorablePage;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.HomePagesManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.LauncherExternalInputManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.LauncherStartedWithoutSurfaceFlingerLayerChecker;
import com.mitsubishielectric.ahu.launcher.presentation.model.ReorderPagesActionManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.UndoRemovePageActionManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.INavigatorBridge;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.Navigator;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.VisibleHintSettable;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.HomePagesChangeListener;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.lastpage.LastPageHelper;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.overscroll.OverScrollDecoratorHelper;
import com.mitsubishielectric.ahu.launcher.presentation.view.homepage.BaseHomePageFragment;

import com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.managepopup.ManagePagePopupHandler;
import com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.managepopup.ManagePagesViewHandler;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.WidgetShortcutsFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.ChooseShortcutFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts.ManageShortcutsFragment;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.IFeatureSetService;

import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.Lifecycle;
import androidx.viewpager.widget.ViewPager;

import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.EXTRA_TOP_TASK_PACKAGE;
import static com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport.TOP_TASK_CHANGED_ACTION;

public final class Launcher extends MeaaFragmentActivity implements INavigatorBridge,
        BaseHomePageFragment.HomePageViewListener {

    private static final String LOG_TAG = "Launcher.MainActivity";

    private static final int FIRST_PAGE_INDEX = 0;
    private static final String BUNDLE_EXTRA_IS_HOME_RESELECTED = "IS_HOME_RESELECTED";
    private static final String CAMERA_RVC_PACKAGE = "com.mitsubishielectric.ahu.app.normalrvc";
    private static final String PA_PACKAGE = "com.mitsubishielectric.ahu.app.personalaccount";
    private HomePageAdapter mPageAdapter;
    private TabLayout mTabLayout;
    private ViewPager mViewPager;
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mProgressSubtext;
    private ManagePagesViewHandler mManagePagesViewHandler;
    private ManagePagePopupHandler mManagePagePopupHandler;
    private TabLayoutViewHandler mTabLayoutViewHandler;
    private final HomePagesManager mHomePagesManager = HomePagesManager.getInstance();
    private final UndoRemovePageActionManager.UndoRemovePageActionListener
            mUndoRemovePageActionListener = mHomePagesManager::onUndoRemovePageCurrent;
    private final ReorderPagesActionManager.ReorderPagesActionListener
            mReorderPagesActionListener = () -> Navigator.getInstance().showReorderPages(
            getSupportFragmentManager(), getCurrentHomePageFragment()
    );
    private Object mVehicleConfigBinder;
    private Object mFeatureSetBinder;
    private boolean mIsAccountInitialized;
    private boolean mArePagesInitialized;
    private boolean mIsLauncherStopped;
    private MainThreadExecutor mMainThreadExecutor;
    private DisposableContainer mDisposableContainer;
    private AddPageInteractor mAddPageInteractor;
    private RemovePageInteractor mRemovePageInteractor;
    private ReorderPagesInteractor mReorderPagesInteractor;
    private UndoRemovePageActionManager mUndoRemovePageActionManager;
    private ReorderPagesActionManager mReorderPagesActionManager;
    private PageFactory mPageFactory;
    private PlatformServicesManager mPlatformServicesManager;
    private PlatformServicesManager.ServiceStateChangedCallback mFSSCallback;
    private PlatformServicesManager.ServiceStateChangedCallback mVCCallback;
    private PageRestorer mPageRestorer;
    private RestorablePage mRestorablePage;
    private OnAccountInitializedListenerWrapper mOnAccountInitializedListener;
    private LauncherServiceProxy mLauncherServiceProxy;
    private HomePagesHolder mHomePagesHolder;
    private LastPageHelper mLastPageHelper;
    private ViewPager.SimpleOnPageChangeListener mPageChangeListener;
    private LauncherStartedWithoutSurfaceFlingerLayerChecker mSurfaceFlingerLayerChecker;
    private SubscribePagesUpdateInteractor mSubscribePagesUpdateInteractor;
    private final HomePagesHolder.PagesInitializationCallback mPagesInitializationCallback =
            this::onPagesInitialized;
    private LauncherExternalInputManager mLauncherExternalInputManager;
    private WidgetShortcutsFragment.OnManageShortcutsCloseListener mManageShortcutsCloseListener;
    private ShortcutCommon mShortcutCommon;
    private int mCurrentUIMode;
    private String mCurrentForegroundPackage;
    private LidDataManager mLidDataManager;
    private boolean mPageViewCreated;
    private boolean mShouldBeRecreated;
    private String mLocale = Locale.getDefault().getLanguage();

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        GLog.d(LOG_TAG, "onCreate(); context = " + this);
        super.onCreate(null);
        setContentView(R.layout.activity_page_list);

        getWindow().getDecorView().setOnApplyWindowInsetsListener((v, insets) ->
                insets.replaceSystemWindowInsets(0, 0, 0, 0));

        View innerContent = findViewById(R.id.inner_content);
        WindowInsets windowInsets = getWindow().getDecorView().getRootWindowInsets();
        applyMargins(innerContent, windowInsets);

        innerContent.setOnApplyWindowInsetsListener((v, insets) -> {
            applyMargins(v, insets);
            return insets.consumeStableInsets();
        });

        mCurrentUIMode = getResources().getConfiguration().uiMode;

        DependencyProvider mDependencyProvider = ((LauncherApp) getApplicationContext())
                .getDependencyProvider();

        mPlatformServicesManager = mDependencyProvider.getPlatformServicesManagerProvider().get();
        mMainThreadExecutor = new MainThreadExecutor();

        mHomePagesHolder = mDependencyProvider.getHomePagesHolderProvider().get();
        mHomePagesHolder.registerListeners();
        GetAppPagesInteractor getAppPagesInteractor =
                mDependencyProvider.getGetAppPagesInteractorProvider().get();
        SavePagesInteractor savePagesInteractor =
                mDependencyProvider.getSavePagesInteractorProvider().get();
        OperationsQueue operationsQueue = mDependencyProvider.getOperationsQueueProvider().get();
        PageUtil pageUtil = mDependencyProvider.getPageUtilProvider().get();
        mAddPageInteractor = new AddPageInteractor(getAppPagesInteractor, savePagesInteractor,
                operationsQueue, pageUtil);

        mRemovePageInteractor = new RemovePageInteractor(getAppPagesInteractor, savePagesInteractor,
                mDependencyProvider.getWidgetResourceCleanerProvider().get(),
                operationsQueue, pageUtil);
        mReorderPagesInteractor = new ReorderPagesInteractor(getAppPagesInteractor, savePagesInteractor,
                operationsQueue, pageUtil);

        mLastPageHelper = mDependencyProvider.getLastPageHelperProvider().get();

        mDisposableContainer = new DisposableContainer();

        mViewPager = findViewById(R.id.home_page_pager);
        mTabLayout = findViewById(R.id.home_tab_layout);

        OverScrollDecoratorHelper.setUpOverScroll(mViewPager);

        CarInMotionManager.getInstance().init(mPlatformServicesManager);
        mProgressBar = findViewById(R.id.home_progress);
        mProgressText = findViewById(R.id.home_progress_text);
        mProgressSubtext = findViewById(R.id.home_progress_subtext);

        mViewPager.setId(View.generateViewId());
        mViewPager.setOffscreenPageLimit(HomePagesManager.MAXIMUM_PAGES);
        mTabLayout.setupWithViewPager(mViewPager);

        mPageAdapter = new HomePageAdapter(getSupportFragmentManager(), getApplicationContext());
        mViewPager.setAdapter(mPageAdapter);

        initPageChangeListener();
        mViewPager.addOnPageChangeListener(mPageChangeListener);

        mTabLayout.addOnTabSelectedListener(createTabSelectedListener());

        mTabLayoutViewHandler = new TabLayoutViewHandler(getWindow().getDecorView());

        mUndoRemovePageActionManager = UndoRemovePageActionManager.getInstance();
        mReorderPagesActionManager = ReorderPagesActionManager.getInstance();

        mPageFactory = mDependencyProvider.getPageFactoryProvider().get();
        initSurfaceFlingerChecker();
        mLauncherExternalInputManager = mDependencyProvider.getExternalInputManagerProvider().get();
        mLauncherExternalInputManager.init();
        mLidDataManager = mDependencyProvider.getLidDataManagerProvider().get();
        mLidDataManager.init();
        mLauncherServiceProxy = mDependencyProvider.getLauncherServiceProxyProvider().get();
        mPageRestorer = mDependencyProvider.getPageRestorerProvider().get();
        subscribeOnAccountInitializedListener(mDependencyProvider);

        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
        connectToPlatformServices();
        mHomePagesManager.subscribePagesUpdate();
        subscribeOnPagesInitializedListener();
        // Initialize ShortcutCommon before shortcut widget creation
        mShortcutCommon = mDependencyProvider.getShortcutCommonProvider().get();
        mShortcutCommon.addOnShortcutUpdateListener();
        mCurrentForegroundPackage = Launcher.this.getPackageName();
        registerForegroundPackageReceiver();
        registerChooseShortcutReceiver();
    }

    private void initSurfaceFlingerChecker() {
        final IFeatureSetService fss = LauncherExtServiceManager.getInstance().getFeatureSetService();
        if (fss == null) {
            GLog.d(LOG_TAG, "initSurfaceFlingerChecker(); IFeatureSetService is null");
            return;
        }
        boolean isNaviAvailable = VehicleConfig.isNaviAvailable(fss);
        GLog.d(LOG_TAG, "initSurfaceFlingerChecker(); isNaviAvailable: " + isNaviAvailable);
        if (isNaviAvailable) {
            mSurfaceFlingerLayerChecker = new LauncherStartedWithoutSurfaceFlingerLayerChecker();
            LauncherStartedWithoutSurfaceFlingerLayerChecker.FinishApplicationCallback finishApplicationCallback =
                    Launcher.this::finishAndRemoveTask;
            mSurfaceFlingerLayerChecker.init(this, finishApplicationCallback);
        }
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        GLog.d(LOG_TAG, "onNewIntent");
        if (intent != null) {
            Bundle bundle = intent.getExtras();
            GLog.d(LOG_TAG, "bundle " + bundle);
            if (Navigator.getInstance().isAllDialogsClosed() && bundle != null
                    && intent.hasExtra(BUNDLE_EXTRA_IS_HOME_RESELECTED)
                    && Launcher.this.getPackageName().equals(mCurrentForegroundPackage)) {
                boolean isHomeReSelected = bundle.getBoolean(BUNDLE_EXTRA_IS_HOME_RESELECTED, false);
                GLog.d(LOG_TAG, "isHomeReSelected = " + isHomeReSelected);
                if (isHomeReSelected && mViewPager != null) {
                    mViewPager.setCurrentItem(FIRST_PAGE_INDEX);
                }
            } else {
                closeAllDialogs();
            }
        }
    }

    private void applyMargins(View view, WindowInsets windowInsets) {
        GLog.d(LOG_TAG, "applyMargins(); windowInsets = " + windowInsets);
        if (windowInsets != null) {
            ((ViewGroup.MarginLayoutParams) view.getLayoutParams()).setMargins(
                    windowInsets.getStableInsetLeft(),
                    windowInsets.getStableInsetTop(),
                    windowInsets.getStableInsetRight(),
                    windowInsets.getStableInsetBottom());
        }
    }

    private TabLayout.OnTabSelectedListener createTabSelectedListener() {
        return new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                String log = String.format(
                        Locale.US, "Select tab at position [%d]", tab.getPosition());
                GLog.i(LOG_TAG, log);
                mViewPager.setCurrentItem(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

            }
        };
    }

    private void subscribeOnAccountInitializedListener(DependencyProvider dependencyProvider) {
        GLog.d(LOG_TAG, "subscribeOnAccountInitializedListener()");
        mOnAccountInitializedListener =
                dependencyProvider.getOnAccountInitializedListenerWrapperProvider().get();
        mOnAccountInitializedListener.setListener(
                new OnAccountInitializedListenerWrapper.OnAccountInitializedListener() {
                    @Override
                    public void onAccountInitialized(boolean isInitialized) {
                        proceedAccountInitialized(isInitialized);
                    }

                    @Override
                    public void onAccountChanged() {
                        GLog.d(LOG_TAG, "onAccountChanged()");
                        mViewPager.setCurrentItem(FIRST_PAGE_INDEX);
                        mLastPageHelper.clearLastPageIndex();
                        mIsAccountInitialized = false;
                        mArePagesInitialized = false;
                        if (mIsLauncherStopped && isManageShortcutsPageShown()) {
                            GLog.d(LOG_TAG, "mIsLauncherStopped && isManageShortcutsPageShown()");
                            onActivityResult(ShortcutCommon.REQUEST_CREATE_SHORTCUT, 0, null);
                        }
                        Navigator.getInstance().closeAllDialogs();
                        showLoader(true);
                        mTabLayout.post(() -> mPageAdapter.clearData());
                    }
                });
        mLauncherServiceProxy.registerOnAccountInitializedListener(mOnAccountInitializedListener);
    }

    private void subscribeOnPagesInitializedListener() {
        GLog.d(LOG_TAG, "subscribeOnPagesInitializedListener()");
        mSubscribePagesUpdateInteractor = new SubscribePagesUpdateInteractor(mHomePagesHolder);
        mSubscribePagesUpdateInteractor.subscribePagesInitialization(mPagesInitializationCallback);
    }

    private ViewPager.OnPageChangeListener createEnablePageScrollListener(int newPageIndex) {
        String logString = String.format(Locale.US,
                "createEnablePageScrollListener(%d); this = %s", newPageIndex, this);
        GLog.d(LOG_TAG, logString);

        return new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {

            }

            @Override
            public void onPageScrollStateChanged(int state) {
                if (state == ViewPager.SCROLL_STATE_IDLE) {
                    mViewPager.setEnabled(true);
                    mViewPager.removeOnPageChangeListener(this);
                }
            }
        };
    }

    private void initPageChangeListener() {
        GLog.d(LOG_TAG, "initPageChangeListener()");
        if (mPageChangeListener != null) {
            return;
        }
        mPageChangeListener = new ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                mLastPageHelper.setCurrentPageIndex(position);
            }
        };
    }

    private void initializeManagePagesViewHandler() {
        GLog.d(LOG_TAG, "initializeManagePagesViewHandler(); this = " + this);

        boolean showManagePageView = getResources().getBoolean(R.bool.show_manage_pages_view);
        if (showManagePageView) {
            clearManagePagesViewHandler();
            mManagePagesViewHandler = new ManagePagesViewHandler(getWindow().getDecorView());
            mManagePagePopupHandler =
                    new ManagePagePopupHandler(getSupportFragmentManager(), this);
            mManagePagesViewHandler.setManagePopupHandler(mManagePagePopupHandler);
        }
    }

    private void connectToPlatformServices() {
        GLog.d(LOG_TAG, "connectToPlatformServices(); this = " + this);
        mVCCallback = binder -> {
            GLog.d(LOG_TAG, "VehicleConfigService onServiceStateChanged(): " + binder);
            mVehicleConfigBinder = binder;
            tryStart();
        };
        mPlatformServicesManager.subscribeVehicleConfigService(mVCCallback);

        mFSSCallback = binder -> {
            GLog.d(LOG_TAG, "FeatureSetService onServiceStateChanged(): " + binder);
            mFeatureSetBinder = binder;
            tryStart();
        };
        mPlatformServicesManager.subscribeFeatureSetService(mFSSCallback);
    }

    private void proceedAccountInitialized(boolean isInitialized) {
        GLog.d(LOG_TAG, "onAccountInitialized(): " + isInitialized + "; current:" + mIsAccountInitialized);
        if (mIsAccountInitialized == isInitialized) {
            return;
        }
        if (isInitialized) {
            mIsAccountInitialized = true;
            tryStart();
        } else {
            mIsAccountInitialized = false;
            showLoader(true);
            mDisposableContainer.dispose();
            mDisposableContainer = new DisposableContainer();
        }
    }

    private void onPagesInitialized(boolean areInitialized) {
        GLog.d(LOG_TAG, "onPagesInitialized(): " + areInitialized + "; current:" + mArePagesInitialized);
        if (mArePagesInitialized == areInitialized) {
            return;
        }
        if (areInitialized) {
            mArePagesInitialized = true;
            tryStart();
        } else {
            showLoader(true);
            mDisposableContainer.dispose();
            mDisposableContainer = new DisposableContainer();
        }
    }

    /**
     * This method ensures that all the required configurations (mVehicleConfigBinder, mFeatureSetBinder)
     * as well as PageRepository loaded.
     * At the moment the current Launcher implementation requires all this staff to be loaded before start.
     * All subsequent calls to mentioned components ensure them to be fully initialized.
     */
    private void tryStart() {
        GLog.d(LOG_TAG, "tryStart(); context = " + this);
        GLog.d(LOG_TAG, String.format(Locale.US,
                "tryStart(); \nmVehicleConfigBinder: %s, mFeatureSetBinder: %s, " +
                        "mIsAccountInitialized: %b, mArePagesInitialized: %b",
                mVehicleConfigBinder, mFeatureSetBinder, mIsAccountInitialized, mArePagesInitialized));

        boolean isServicesInitialized =
                mVehicleConfigBinder != null &&
                        mFeatureSetBinder != null &&
                        mIsAccountInitialized && mArePagesInitialized;

        GLog.d(LOG_TAG, "isServicesInitialized: " + isServicesInitialized);

        if (isServicesInitialized) {
            bindHomePagesManagerAndPages();
            mTabLayout.post(() -> {
                if (!isDestroyed()) {
                    reInitAdapter();
                    mTabLayout.setVisibility(View.GONE);
                    mIsLauncherStopped = false;
                    int lastPageIndex = mLastPageHelper.getLastPageIndex();
                    if (lastPageIndex != LastPageHelper.NO_INDEX) {
                        GLog.d(LOG_TAG, "tryStart(); set page index: " + lastPageIndex);
                        mViewPager.setCurrentItem(lastPageIndex);
                    } else {
                        GLog.d(LOG_TAG, "tryStart(); skipping set page index");
                    }
                    mLastPageHelper.clearLastPageIndex();
                }
                showLoader(false);
            });
        } else {
            showLoader(true);
        }
    }

    private void bindHomePagesManagerAndPages() {
        GLog.d(LOG_TAG, "bindHomePagesManagerAndPages(); this = " + this);

        mHomePagesManager.subscribeHomeViewPager(mViewPager);
        mHomePagesManager.setHomeFragmentChangeListener(new HomePagesChangeListenerImpl());
    }

    private void showLoader(boolean isLoading) {
        GLog.d(LOG_TAG, "setLoadingState() " + isLoading);

        mTabLayout.post(() -> {
            if (isLoading) {
                mProgressBar.setVisibility(View.VISIBLE);
                mProgressText.setVisibility(View.VISIBLE);
                mProgressSubtext.setVisibility(View.VISIBLE);
                mTabLayout.setVisibility(View.GONE);
                mViewPager.setVisibility(View.GONE);
                showManagePagesViewHandler(false);
            } else {
                mProgressBar.setVisibility(View.GONE);
                mProgressText.setVisibility(View.GONE);
                mProgressSubtext.setVisibility(View.GONE);
                mTabLayout.setVisibility(View.VISIBLE);
                mViewPager.setVisibility(View.VISIBLE);
                showManagePagesViewHandler(true);
            }
        });
    }

    private void showManagePagesViewHandler(boolean state) {
        if (mManagePagesViewHandler == null) {
            GLog.d(LOG_TAG, "showManagePagesViewHandler is null");
            return;
        }

        if (!mPageViewCreated && state) {
            GLog.d(LOG_TAG, "pageView is destroyed, ignored for state = true");
            return;
        }
        GLog.d(LOG_TAG, "showManagePagesViewHandler, state = " + state);

        if (state) {
            mManagePagesViewHandler.show();
        } else {
            mManagePagesViewHandler.hide();
        }
        //it is necessary must be called
        mTabLayout.post(() -> mTabLayout.requestLayout());
    }

    @Override
    protected void onStart() {
        GLog.d(LOG_TAG, "onStart(); this = " + this);
        super.onStart();
        if (mShouldBeRecreated) {
            return;
        }
        subscribeUndoRemovePageListener();
        subscribeReorderPageActionListener();
        if (mSurfaceFlingerLayerChecker != null) {
            mSurfaceFlingerLayerChecker.startCheck();
        }
        mIsLauncherStopped = false;
    }

    private void subscribeUndoRemovePageListener() {
        GLog.d(LOG_TAG, "subscribeUndoRemovePageListener(); this = " + this);

        if (getResources().getBoolean(R.bool.restore_current_page)) {
            mUndoRemovePageActionManager.subscribe(mUndoRemovePageActionListener);
        }
    }

    private void subscribeReorderPageActionListener() {
        mReorderPagesActionManager.subscribe(mReorderPagesActionListener);
    }

    @Override
    protected void onResume() {
        GLog.d(LOG_TAG, "onResume(); this = " + this);
        super.onResume();
        if (mShouldBeRecreated) {
            GLog.d(LOG_TAG, "onResume(); Configuration changed. Recreate activity");
            recreate();
            mShouldBeRecreated = false;
            return;
        }
        initializeManagePagesViewHandler();
        Navigator.getInstance().onResume();
    }

    @Override
    protected void onPause() {
        GLog.d(LOG_TAG, "onPause(); this = " + this);
        super.onPause();

        if (mManagePagePopupHandler != null) {
            mManagePagePopupHandler.onPause();
        }
        Navigator.getInstance().onPause();
    }

    @Override
    protected void onStop() {
        GLog.d(LOG_TAG, "onStop(); this = " + this);
        if (mSurfaceFlingerLayerChecker != null) {
            mSurfaceFlingerLayerChecker.stopCheck();
        }
        if (!isLaunchShortcutsActivity()) {
            closeAllDialogs();
        }
        super.onStop();
        unSubscribeUndoRemovePageListener();
        unSubscribeReorderPageActionListener();
        mIsLauncherStopped = true;
    }

    private void unSubscribeUndoRemovePageListener() {
        GLog.d(LOG_TAG, "unSubscribeUndoRemovePageListener(); this = " + this);

        if (getResources().getBoolean(R.bool.restore_current_page)) {
            mUndoRemovePageActionManager.unsubscribe(mUndoRemovePageActionListener);
        }
    }

    private void unSubscribeReorderPageActionListener() {
        boolean result = mReorderPagesActionManager.unsubscribe(mReorderPagesActionListener);
        GLog.d(LOG_TAG, "unSubscribeReorderPageActionListener: " + result);
    }

    @Nullable
    private BaseHomePageFragment getCurrentHomePageFragment() {
        BaseHomePageFragment homePageFragment = null;
        int currentItem = mViewPager.getCurrentItem();
        if (currentItem < mPageAdapter.getCount()) {
            homePageFragment = mPageAdapter.getItem(currentItem);
        }
        return homePageFragment;
    }

    @Override
    protected void onDestroy() {
        GLog.d(LOG_TAG, "onDestroy(); this = " + this);

        super.onDestroy();
        CarInMotionManager.getInstance().destroy();
        mDisposableContainer.dispose();
        mShortcutCommon.removeOnShortcutUpdateListener();
        mHomePagesManager.unsubscribeHomeViewPager();
        if (mPageChangeListener != null) {
            mViewPager.removeOnPageChangeListener(mPageChangeListener);
        }
        mViewPager.setAdapter(null);
        if (mPlatformServicesManager != null) {
            if (mVCCallback != null) {
                mPlatformServicesManager.unsubscribe(mVCCallback);
            }
            if (mFSSCallback != null) {
                mPlatformServicesManager.unsubscribe(mFSSCallback);
            }
        }
        mHomePagesManager.unsubscribePagesUpdate();
        mHomePagesManager.setHomeFragmentChangeListener(null);
        mOnAccountInitializedListener.destroy();
        mLauncherServiceProxy.unregisterOnAccountInitializedListener(mOnAccountInitializedListener);
        if (mSubscribePagesUpdateInteractor != null) {
            mSubscribePagesUpdateInteractor.unsubscribePagesInitialization(mPagesInitializationCallback);
        }
        mHomePagesHolder.destroy();
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        if (mSurfaceFlingerLayerChecker != null) {
            mSurfaceFlingerLayerChecker.destroy();
            mSurfaceFlingerLayerChecker = null;
        }
        mLauncherExternalInputManager.destroy();
        mLidDataManager.destroy();
        unregisterForegroundPackageReceiver();
        unregisterChooseShortcutReceiver();
        clearManagePagesViewHandler();
    }

    private void clearManagePagesViewHandler() {
        if (mManagePagesViewHandler != null) {
            mManagePagesViewHandler.onDestroy();
            mManagePagePopupHandler = null;
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        GLog.d(LOG_TAG, "onSaveInstanceState(); this = " + this);
        super.onSaveInstanceState(outState);
        // During switching between activities launcher saves the state instance.
        // Whether this state is not clear the TransactionTooLargeException is thrown.
        // To avoid such case the state must be cleaned.
        outState.clear();
    }

    private int getPageOffset() {
        boolean isManagePageAdded =
                getResources().getBoolean(R.bool.add_manage_page_to_list_of_pages);
        return isManagePageAdded ? 1 : 0;
    }

    @Override
    public void showManageShortcuts(FragmentManager fragmentManager, Bundle bundle,
                                    WidgetShortcutsFragment.OnManageShortcutsCloseListener listener) {
        mManageShortcutsCloseListener = listener;
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().showManageShortcuts(fragmentManager, bundle, homePageVisibility);
    }

    @Override
    public void onClose(CommonDialogFragment commonDialogFragment) {
        GLog.d(LOG_TAG, "onClose: " + commonDialogFragment);
        Navigator.getInstance().closeDialog(commonDialogFragment);
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().setHomePageVisibility(homePageVisibility, true);
    }

    @Override
    public void onManagePageClosed() {
        GLog.d(LOG_TAG, "onManagePageClosed");
        if (mManageShortcutsCloseListener != null) {
            mManageShortcutsCloseListener.onManagePageClosed();
            mManageShortcutsCloseListener = null;
        }
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().setHomePageVisibility(homePageVisibility, true);
    }

    @Override
    public void showDdcPopup(Context context) {
        Navigator.getInstance().showDdcPopup(context);
    }

    @Override
    public void showChooseShortcut(FragmentManager supportFragmentManager, boolean isInEditMode,
                                   WidgetSize widgetSize, String widgetId, int shortcutPosition) {
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().showChooseShortcut(supportFragmentManager, isInEditMode, widgetSize,
                widgetId, shortcutPosition, homePageVisibility);
    }

    @Override
    public boolean showChooseNewPageLayout(FragmentManager fragmentManager) {
        // For the following screen sizes choosePageLayout is not available
        if (ScreenDiagonal.getInstance() == ScreenDiagonal.L_7 ||
                ScreenDiagonal.getInstance() == ScreenDiagonal.L_8_4) {
            return false;
        }
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().showChooseNewPageLayout(fragmentManager, homePageVisibility);
        return true;
    }

    @Override
    public void showReorderPages(FragmentManager fragmentManager) {
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().showReorderPages(fragmentManager, homePageVisibility);
    }

    @Override
    public void showDeletePage(FragmentManager fragmentManager) {
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().showDeletePage(fragmentManager, homePageVisibility);
    }

    @Override
    public boolean isManageShortcutsPageShown() {
        return Navigator.getInstance().isManageShortcutsPageShown();
    }

    @Override
    public void setLaunchShortcutActivity(boolean isLaunchShortcutActivity) {
        Navigator.getInstance().setLaunchShortcutActivity(isLaunchShortcutActivity);
    }

    @Override
    public boolean isLaunchShortcutsActivity() {
        return Navigator.getInstance().isLaunchShortcutActivity();
    }

    @Override
    public void closeAllDialogs() {
        GLog.d(LOG_TAG, "closeAllDialogs");
        Navigator.getInstance().closeAllDialogs();
        VisibleHintSettable homePageVisibility = getCurrentHomePageFragment();
        Navigator.getInstance().setHomePageVisibility(homePageVisibility, true);
    }

    @Override
    public void onHomePageViewCreated() {
        GLog.d(LOG_TAG, "onHomePageViewCreated");
        mPageViewCreated = true;
        showManagePagesViewHandler(true);
    }

    @Override
    public void onHomePageViewDestroyed() {
        GLog.d(LOG_TAG, "onHomePageViewDestroyed");
    }

    private static class MainThreadExecutor implements Executor {
        private final Handler mainThreadHandler = new Handler(Looper.getMainLooper());

        @Override
        public void execute(@NonNull Runnable command) {
            mainThreadHandler.post(command);
        }
    }

    private class HomePagesChangeListenerImpl implements HomePagesChangeListener {
        @Override
        public void onAddPage(PageLayoutType layoutType) {
            mPageViewCreated = false;
            String logString = String.format(Locale.US, "onAddPage(%s)", layoutType.getName());
            GLog.d(LOG_TAG, logString);

            final int newPageIndex = mPageAdapter.getCount() - getPageOffset();
            mViewPager.setEnabled(false);
            mViewPager.addOnPageChangeListener(createEnablePageScrollListener(newPageIndex));
            Page newPage = mPageFactory.create(layoutType);
            CompletableFuture<Void> future = mAddPageInteractor
                    .add(newPage)
                    .thenAcceptAsync(pageIndex -> {
                        BaseHomePageFragment fragment = HomePageAdapter.create(getApplicationContext(),
                                pageIndex, layoutType, mHomePagesHolder);
                        mPageAdapter.addNewPage(fragment);
                        mPageAdapter.notifyDataSetChanged();
                        mViewPager.setCurrentItem(pageIndex);
                        mTabLayoutViewHandler.updatePagination();
                        mHomePagesManager.onPageCountChanged();
                    }, mMainThreadExecutor)
                    .whenComplete((aVoid, throwable) -> showLoader(false));
            mDisposableContainer.add(future);
        }

        @Override
        public void onRemovePages(List<Integer> pageIndexes) {
            String logString = String.format(Locale.US, "onRemovePages(%s)",
                    pageIndexes.toString());
            GLog.d(LOG_TAG, logString);

            CompletableFuture<Void> future = mRemovePageInteractor
                    .remove(pageIndexes)
                    .thenRunAsync(() -> {
                        mPageAdapter.removePages(pageIndexes);
                        mPageAdapter.notifyDataSetChanged();
                        mTabLayoutViewHandler.updatePagination();
                        mHomePagesManager.onPageCountChanged();
                    }, mMainThreadExecutor)
                    .whenComplete((aVoid, throwable) -> showLoader(false));
            mDisposableContainer.add(future);
        }

        @Override
        public void onRemovePageCurrent() {
            int currentPageIndex = mViewPager.getCurrentItem();

            String logString = String.format(Locale.US, "onRemovePageCurrent(%s)",
                    currentPageIndex);
            GLog.d(LOG_TAG, logString);
            if (mHomePagesManager.canPageBeRemoved()) {
                GLog.d(LOG_TAG, "Page can be removed");
                Page pageToRemove = mHomePagesManager.getPages().get(currentPageIndex);
                mRestorablePage = mPageRestorer.saveState(currentPageIndex, pageToRemove);

                CompletableFuture<Void> future = mRemovePageInteractor
                        .remove(currentPageIndex)
                        .thenRunAsync(() -> {
                            mPageAdapter.removePage(currentPageIndex);
                            mPageAdapter.notifyDataSetChanged();
                            mTabLayoutViewHandler.updatePagination();
                            mHomePagesManager.onPageCountChanged();
                        }, mMainThreadExecutor)
                        .whenComplete((aVoid, throwable) -> showLoader(false));
                mDisposableContainer.add(future);
            }
        }

        @Override
        public void onUndoRemovePageCurrent() {
            GLog.d(LOG_TAG, "onUndoRemovePageCurrent()");

            if (mRestorablePage == null) {
                return;
            }

            int pageIndex = mRestorablePage.getIndex();
            Page pageToRecover = mPageRestorer.restore(mRestorablePage);
            mRestorablePage = null;

            CompletableFuture<Void> future = mRemovePageInteractor
                    .undoRemove(pageIndex, pageToRecover)
                    .thenAcceptAsync(aVoid -> {
                        reInitAdapter();
                        mViewPager.setCurrentItem(pageIndex, true);
                        mHomePagesManager.onPageCountChanged();
                    }, mMainThreadExecutor)
                    .whenComplete((aVoid, throwable) -> showLoader(false));

            mDisposableContainer.add(future);
        }

        @Override
        public void onReorderPages(List<Integer> newIndexes) {
            String logString = String.format(Locale.US, "onReorderPages(%s)",
                    newIndexes.toString());
            GLog.d(LOG_TAG, logString);

            final int newCurrentPageIndex = getNewCurrentPageIndex(newIndexes);
            mPageAdapter.updateIndexes(newIndexes);
            mViewPager.setCurrentItem(newCurrentPageIndex);
            mTabLayoutViewHandler.updatePagination();

            CompletableFuture<Void> future = mReorderPagesInteractor
                    .reorder(newIndexes)
                    .whenComplete((aVoid, throwable) -> showLoader(false));
            mDisposableContainer.add(future);
        }
    }

    private void reInitAdapter() {
        GLog.d(LOG_TAG, "reInitAdapter");
        List<Page> pages = mHomePagesManager.getPages();
        mPageAdapter.reInitData(pages, mHomePagesHolder);
        mTabLayoutViewHandler.updatePagination();
    }

    private int getNewCurrentPageIndex(@NonNull final List<Integer> newIndexes) {
        int currentPageIndex = mHomePagesManager.getCurrentPageIndex();
        int newCurrentPageIndex = currentPageIndex;
        if (currentPageIndex < newIndexes.size()) {
            newCurrentPageIndex = newIndexes.get(currentPageIndex);
        }

        String logString = String.format(Locale.US, "getNewCurrentPageIndex: (%d -> %d)",
                currentPageIndex, newCurrentPageIndex);
        GLog.d(LOG_TAG, logString);

        return newCurrentPageIndex;
    }

    private final VehiclePowerServiceManagerHelper.VehiclePowerServiceListener mVehiclePowerServiceListener =
            state -> {
                GLog.d(LOG_TAG, "state = " + state);
                switch (state) {
                    case VPM_ON_APP_RESUME:
                    case VPM_ON_APP_RESTART:
                        mHomePagesHolder.registerListeners();
                        subscribeOnPagesInitializedListener();
                        break;
                    case VPM_ON_APP_STOP:
                        mArePagesInitialized = false;
                        mIsAccountInitialized = false;
                        mLastPageHelper.saveLastPageIndex();
                        closeAllDialogs();
                        if (mSubscribePagesUpdateInteractor != null) {
                            mSubscribePagesUpdateInteractor
                                    .unsubscribePagesInitialization(mPagesInitializationCallback);
                            mSubscribePagesUpdateInteractor = null;
                        }
                        mHomePagesHolder.destroy();
                        break;
                    default:
                        //no-op - required by SonarCube
                }
            };

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        GLog.d(LOG_TAG, "onConfigurationChanged(); newConfig = " + newConfig);
        super.onConfigurationChanged(newConfig);

        int newUIMode = newConfig.uiMode;
        GLog.d(LOG_TAG, "onConfigurationChanged(): newUIMode = " + newUIMode);
        boolean uiModeChanged = newUIMode != mCurrentUIMode;
        if (uiModeChanged) {
            GLog.d(LOG_TAG, "newUIMode != mCurrentUIMode");
            mCurrentUIMode = newUIMode;
        }

        boolean isLanguageChanged = !mLocale.equals(Locale.getDefault().getLanguage());
        if (isLanguageChanged){
            GLog.d(LOG_TAG, "onLanguageChanged: old locale = " + mLocale +
                    ", new locale = " + Locale.getDefault().getLanguage());
            mLocale = Locale.getDefault().getLanguage();
        }

        if (isLanguageChanged || uiModeChanged) {
            relaunchLauncher();
        }
    }

    private void relaunchLauncher() {
        if (getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
            recreate();
            mShouldBeRecreated = false;
        } else {
            GLog.d(LOG_TAG, "Activity is not in the resumed state. Postpone re-creation");
            mShouldBeRecreated = true;
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        GLog.d(LOG_TAG, String.format(Locale.US,
                "onActivityResult(); requestCode = %d; resultCode = %d",
                requestCode, resultCode));
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == ShortcutCommon.REQUEST_CREATE_SHORTCUT) {
            GLog.d(LOG_TAG, "onActivityResult(); REQUEST_CREATE_SHORTCUT");
            Navigator.getInstance().setLaunchShortcutActivity(false);
            int shortcutId = AppWidgetManager.INVALID_APPWIDGET_ID;
            if (data != null) {
                GLog.d(LOG_TAG, "onActivityResult(); data != null");
                shortcutId = data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID,
                        AppWidgetManager.INVALID_APPWIDGET_ID);
            }
            GLog.d(LOG_TAG, "onActivityResult(); shortcutId = " + shortcutId);
            if (resultCode == RESULT_CANCELED) {
                closeAllDialogs();
            } else {
                ChooseShortcutFragment chooseShortcutFragment = (ChooseShortcutFragment)
                        getSupportFragmentManager().findFragmentByTag(ChooseShortcutFragment.TAG);
                if (chooseShortcutFragment != null) {
                    chooseShortcutFragment.onChooseShortcut(shortcutId);
                }

                ManageShortcutsFragment manageShortcutsFragment = (ManageShortcutsFragment)
                        getSupportFragmentManager().findFragmentByTag(ManageShortcutsFragment.TAG);
                if (manageShortcutsFragment != null) {
                    manageShortcutsFragment.onShortcutChosen(shortcutId);
                }
            }
        }
    }

    private void registerChooseShortcutReceiver() {
        GLog.d(LOG_TAG, "registerChooseShortcutReceiver()");
        getApplicationContext().registerReceiver(
                mChooseShortcutReceiver, new IntentFilter(ShortcutCommon.EXTRA_CHOOSE_SHORTCUT));
    }

    private void unregisterChooseShortcutReceiver() {
        GLog.d(LOG_TAG, "unregisterChooseShortcutReceiver()");
        try {
            getApplicationContext().unregisterReceiver(mChooseShortcutReceiver);
        } catch (Exception ignored) {
        }
    }

    private final BroadcastReceiver mChooseShortcutReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null) {
                GLog.d(LOG_TAG, "onReceiveChooseShortcut; intent = " +
                        intent.getParcelableExtra(Intent.EXTRA_INTENT));
                onActivityResult(ShortcutCommon.REQUEST_CREATE_SHORTCUT, RESULT_OK,
                        intent.getParcelableExtra(Intent.EXTRA_INTENT));
            }
        }
    };

    private void registerForegroundPackageReceiver() {
        GLog.d(LOG_TAG, "registerForegroundPackageReceiver()");
        getApplicationContext().registerReceiver(
                mForegroundAppPackageBroadcastReceiver, new IntentFilter(TOP_TASK_CHANGED_ACTION));
    }

    private void unregisterForegroundPackageReceiver() {
        GLog.d(LOG_TAG, "unregisterForegroundPackageReceiver()");
        try {
            getApplicationContext().unregisterReceiver(mForegroundAppPackageBroadcastReceiver);
        } catch (Exception ignored) {
        }
        mCurrentForegroundPackage = "";
    }

    private final BroadcastReceiver mForegroundAppPackageBroadcastReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            if (intent != null && intent.getExtras() != null) {
                String previousForegroundPackage = mCurrentForegroundPackage;
                mCurrentForegroundPackage = intent.getStringExtra(EXTRA_TOP_TASK_PACKAGE);
                GLog.d(LOG_TAG, String.format(Locale.US, "onReceiveForegroundAppPackage: %s, " +
                                "previousPackage: %s, isLaunchShortcutsActivity [%b], " +
                                "isManageShortcutsPageShown [%b]",
                        mCurrentForegroundPackage, previousForegroundPackage,
                        isLaunchShortcutsActivity(), isManageShortcutsPageShown()));
                // Close all dialogs in following conditions only:
                // 1: If shortcut picker activity launched. 2: If RVC is not the foreground app.
                // 3: If RVC is not the previous foreground app.
                // 4: If launcher is not the foreground app.
                // 5: If launcher is not the previous foreground app.
                // 6: If the shortcut edition screen is open while changing the user
                if (isLaunchShortcutsActivity()
                        && !CAMERA_RVC_PACKAGE.equals(mCurrentForegroundPackage)
                        && !CAMERA_RVC_PACKAGE.equals(previousForegroundPackage)
                        && !Launcher.this.getPackageName().equals(mCurrentForegroundPackage)
                        && !Launcher.this.getPackageName().equals(previousForegroundPackage)) {
                    onActivityResult(ShortcutCommon.REQUEST_CREATE_SHORTCUT, RESULT_CANCELED, null);
                    Navigator.getInstance().clearHomeScreen(getSupportFragmentManager());
                } else if (PA_PACKAGE.equals(mCurrentForegroundPackage)
                        && isManageShortcutsPageShown()) {
                    closeAllDialogs();
                }
            }
        }
    };
}
