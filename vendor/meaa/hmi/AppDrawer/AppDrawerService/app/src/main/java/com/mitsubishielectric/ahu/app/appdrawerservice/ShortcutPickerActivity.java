/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.app.appdrawerservice;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.view.View;
import android.view.Window;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.appdrawerservice.adapters.ShortcutPickerAdapter;
import com.mitsubishielectric.ahu.app.appdrawerservice.data.shortcuts.ShortcutRepository;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.hmi.common.ddpopup.DDPopupServiceManager;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.JudgementTypeUtil;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper.VehiclePowerServiceListener;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Constants;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnAllApplicationChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnStateChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ShortcutProjectionHelper;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.IteratorConfig;
import com.mitsubishielectric.ahu.lib.commonappdrawer.exception.InvalidAppIntentException;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AppsGridLayoutManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AudioManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.GridSpacingItemDecoration;
import com.mitsubishielectric.ahu.verticalscroll.ScrollController;
import com.mitsubishielectric.ahu.verticalscroll.ScrollData;
import com.mitsubishielectric.ahu.verticalscroll.VerticalScrollBarListener;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

import static com.mitsubishielectric.ahu.app.appdrawerservice.ShortcutCommon.EXTRA_CHOOSE_SHORTCUT;
import static com.mitsubishielectric.ahu.lib.commonappdrawer.Constants.PACKAGE_NAME_TOGGLE_WILDCARD;

/**
 * Created by artur.menchenko@globallogic.com on 4/9/19.
 */
public class ShortcutPickerActivity extends FragmentActivity {
    private static final String TAG = ShortcutPickerActivity.class.getSimpleName();
    private static EJudgmentType JUDGMENT_TYPE;
    private final List<R1LApplication> mApps = new ArrayList<>();
    private final Handler mH = new Handler(Looper.getMainLooper());
    private final Intent mChooseShortcutIntent = new Intent();
    private ShortcutPickerAdapter mAdapter;
    private DdControlServiceManager mDdControlServiceManager;
    private IJudgmentListener mCarInMotionStateChangeListener;
    private IOnAllApplicationsChangeListener mOnAppChangeListener;
    private CompletableFuture<Void> mGetShortcutDataFuture;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private RemoteOnStateChangeListener.OnStateChangeListener mOnStateChangeListener;
    private ShortcutCommon mShortcutCommon;
    private ScrollController mScrollController;
    private RecyclerView mRecyclerView;
    private MenuBarSupport mMenuBarSupport;
    private boolean mDelayedHighlight;
    private boolean mIsBackPressed;
    private GridSpacingItemDecoration mDecoration;
    private int mCurrentUIMode;
    private DDPopupServiceManager mDDPopupServiceManager;
    private ShortcutRepository mShortcutRepository;
    private boolean mIsClickEnabled = true;
    private boolean mShortcutWasChosen;
    private ItemIteratorController mIIC;
    private String mLocale = Locale.getDefault().getLanguage();
    private final ShortcutProjectionHelper mShortcutProjectionHelper = new ShortcutProjectionHelper();

    private final VehiclePowerServiceListener mVehiclePowerServiceListener = state -> {
        GLog.d(TAG, "state = " + state);
        if (state == VehiclePowerServiceManagerHelper.VehiclePowerServiceState.VPM_ON_APP_STOP) {
            GLog.d(TAG, "onAppStop -> finish activity");
            finish();
        }
    };

    private final View.OnClickListener mFinishActivityClickListener = v -> {
        switch (v.getId()) {
            case R.id.choose_shortcut_back_view:
                performBackAction();
                break;
            case R.id.choose_shortcut_close:
                performCloseAction();
                break;
            default:
                break;
        }
    };

    private boolean mDelayedShowPopup;
    private DDPopupServiceManager.OnDDPopupServiceReadyListener onDDPopupServiceListener =
            () -> {
                if (mDelayedShowPopup) {
                    mDelayedShowPopup = false;
                    try {
                        GLog.d(TAG, "Show dd popup");
                        mDDPopupServiceManager.showDDPopup(ShortcutPickerActivity.class.getName());
                        finish();
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Could not show dd popup, RemoteException");
                    }
                }
            };

    private BiConsumer<List<R1LApplication>, String> mOnAllApplicationChangeRemoteListener;
    private MenuBarSupport.OnInitializedListener mOnInitializedListener =
            new MenuBarSupport.OnInitializedListener() {
                @Override
                public void onReady(MenuBarSupport menuBarSupport) {
                    GLog.d(TAG, "mMenuBarSupport initialized");
                    mMenuBarSupport = menuBarSupport;
                    if (mDelayedHighlight) {
                        highlightMenuBarItem(Constants.PACKAGE_APP_DRAWER);
                        mDelayedHighlight = false;
                    }
                }
            };

    @Override
    @SuppressLint("InflateParams")
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GLog.d(TAG, "onCreate");
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        mShortcutCommon = ShortcutCommon.getInstance();
        mIsBackPressed = false;
        mCurrentUIMode = getResources().getConfiguration().uiMode;

        int shortcutId = getShortcutId();
        if (shortcutId == AppWidgetManager.INVALID_APPWIDGET_ID) {
            GLog.d(TAG, "onCreate(); shortcutId == AppWidgetManager.INVALID_APPWIDGET_ID");
            finish();
            return;
        }

        int initialUIMode = getInitialUIMode(shortcutId);
        GLog.d(TAG, "onCreate(); initialUIMode = " + initialUIMode);

        if (mCurrentUIMode != initialUIMode) {
            GLog.d(TAG, "mCurrentUIMode != initialUIMode; finish");
            finish();
            return;
        }
        setContentView(R.layout.shortcut_picker_layout);

        mShortcutRepository = ShortcutRepository.getInstance();
        initCloseAndBackButton();
        boolean isInEditMode = readIsInEditMode(shortcutId);
        GLog.d(TAG, "onCreate(); isInEditMode = " + isInEditMode);
        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
        loadShortcutsAndShow(shortcutId, isInEditMode);
        mDDPopupServiceManager = DDPopupServiceManager.getInstance();
        mDDPopupServiceManager.init(getApplicationContext());
    }

    private void setResultWithoutIntent() {
        int resultCode = mIsBackPressed ? RESULT_OK : RESULT_CANCELED;
        GLog.i(TAG, String.format(Locale.US, "setResult(%d)", resultCode));
        setShortcutPickerActivityResult(resultCode, null);
    }

    private int getShortcutId() {
        Bundle extras = getIntent().getExtras();
        int id = AppWidgetManager.INVALID_APPWIDGET_ID;
        if (extras != null) {
            id = extras.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID,
                    AppWidgetManager.INVALID_APPWIDGET_ID);
        }
        return id;
    }

    private int getInitialUIMode(int shortcutId) {
        return mShortcutCommon.getInitialUIMode(shortcutId);
    }

    private void initCloseAndBackButton() {
        GLog.d(TAG, "initCloseAndBackButton()");
        View closeButton = findViewById(R.id.choose_shortcut_close);
        if (closeButton != null) {
            closeButton.setOnClickListener(mFinishActivityClickListener);
        }
        View backButton = findViewById(R.id.choose_shortcut_back_view);
        if (backButton != null) {
            backButton.setOnClickListener(mFinishActivityClickListener);
        }
    }

    private boolean readIsInEditMode(int shortcutId) {
        // a shortcut can be added from the edit shortcut screen, in this case we need to
        // update the shortcut view accordingly
        return mShortcutCommon.isInEditMode(shortcutId);
    }

    private void loadShortcutsAndShow(int shortcutId, boolean isInEditMode) {
        GLog.d(TAG, String.format(Locale.US, "loadShortcutsAndShow(); " +
                "shortcutId = %d, isInEditMode = %b", shortcutId, isInEditMode));
        Executor mainThreadExecutor = command -> new Handler(Looper.getMainLooper()).post(command);
        mGetShortcutDataFuture = mShortcutRepository.getSavedShortcutData()
                .thenAcceptAsync(shortcutIdToAppName -> {
                    GLog.d(TAG, "getShortcutData() map = " + shortcutIdToAppName);
                    checkCorruptedShortcut(shortcutIdToAppName);
                    initAdapter(shortcutIdToAppName, shortcutId, isInEditMode);
                    initRecyclerView();
                    initItemIteratorController(shortcutIdToAppName);
                    subscribeApplicationChangeListener(shortcutIdToAppName);
                }, mainThreadExecutor);
    }

    private void checkCorruptedShortcut(Map<Integer, String> shortcutIdToAppName) {
        ArrayList<Integer> shortcutIdsToDelete = new ArrayList<>();
        Set<Integer> idsCopy = new HashSet<>(shortcutIdToAppName.keySet());
        for (int shortcutId : idsCopy) {
            if (isCorrupted(shortcutId)) {
                GLog.d(TAG, "corrupted shortcut id: " + shortcutId);
                shortcutIdsToDelete.add(shortcutId);
                shortcutIdToAppName.remove(shortcutId);
            }
        }
        if (!shortcutIdsToDelete.isEmpty()) {
            ShortcutUpdateHandler.getInstance().deleteShortcuts(
                    shortcutIdsToDelete.stream().mapToInt(i -> i).toArray());
        }
    }

    private boolean isCorrupted(int shortcutIds) {
        AppWidgetManager appWidgetManager = AppWidgetManager.getInstance(this);
        return appWidgetManager.getAppWidgetInfo(shortcutIds) == null;
    }

    private void initAdapter(Map<Integer, String> shortcutIdToAppId, int shortcutId,
                             boolean isInEditMode) {
        GLog.d(TAG, "initAdapter()");
        mAdapter = new ShortcutPickerAdapter(this, mApps, shortcutIdToAppId,
                new ShortcutPickerAdapter.ItemClickListener() {
                    @Override
                    public void onChooseShortcutClicked(int position) {
                        GLog.d(TAG, String.format(Locale.US,
                                "onChooseShortcutClicked(%d); mIsClickEnabled = %b",
                                position, mIsClickEnabled));
                        if (mIsClickEnabled) {
                            onPickShortcut(mApps.get(position), shortcutId, isInEditMode);
                        }
                    }

                    @Override
                    public void onDisabledShortcutClicked(int position) {
                        GLog.d(TAG, "onDisabledShortcutClicked(); position = " + position);
                        AudioManager.getInstance().playRejectionTone(TAG);
                    }
                });
    }

    private void initItemIteratorController(Map<Integer, String> shortcutIdToAppName) {
        final int maxAppsForPage = getResources().getInteger(R.integer.max_columns_for_pick_activity);
        mIIC.setItemIteratorConfig(
                IteratorConfig.createShortcutIteratorConfig(mApps, shortcutIdToAppName, maxAppsForPage)
        );
        ServiceConnectionManager.getInstance().setCallback(mIIC);
        mAdapter.setItemIteratorController(mIIC);
    }

    private void initRecyclerView() {
        GLog.d(TAG, "initRecyclerView()");

        if (mRecyclerView == null) {
            GLog.d(TAG, "mRecyclerView == null");
            mRecyclerView = findViewById(R.id.choose_shortcut_list);
            mRecyclerView.setLayoutManager(createLayoutManager());
            mRecyclerView.setAdapter(mAdapter);
            View rootView = findViewById(R.id.root_view);
            mIIC = new ItemIteratorController(rootView, mRecyclerView);
            final int maxAppsForPage = getResources().getInteger(R.integer.max_apps_for_page);
            mScrollController = new ScrollController();
            ScrollData scrollData = new ScrollData.ScrollDataBuilder()
                    .setRootView(rootView)
                    .setRecyclerView(mRecyclerView)
                    .setScrollContainer(rootView.findViewById(R.id.include_tabs_scroll_layout))
                    .setVisibleItemForGrid(maxAppsForPage)
                    .setContentHide(getResources().getBoolean(R.bool.content_hide_scroll_bar))
                    .setIsTimeDelayedScrollbarVisibility(getResources().getBoolean(R.bool.time_delayed_scrollbar_visibility))
                    .setIsUseInternalScrollBar(getResources().getBoolean(hmi.common.resources.R.bool.use_internal_scroll_bar))
                    .setHeightItemWithDimens(getResources().getDimensionPixelSize(hmi.common.resources.R.dimen.app_item_height))
                    .setMarginItem(getResources().getDimensionPixelSize(hmi.common.resources.R.dimen.app_grid_item_margin_bottom))
                    .build();
            mScrollController.setVerticalScrollBarListener(new VerticalScrollBarListener() {
                @Override
                public void canNotScroll() {
                    AudioManager.getInstance().playRejectionTone(TAG);
                }

                @Override
                public void onScrollDone() {
                    AudioManager.getInstance().playConfirmationTone(TAG);
                }
            });
            mScrollController.init(scrollData);
            initItemDecoration();
        } else {
            mRecyclerView.swapAdapter(mAdapter, true);
        }
    }

    private RecyclerView.LayoutManager createLayoutManager() {
        final int gridSpanCount = getResources().getInteger(R.integer.shortcut_picker_rv_grid_span_count);
        return new AppsGridLayoutManager(getApplicationContext(), gridSpanCount);
    }

    private void initItemDecoration() {
        final Resources resources = getResources();
        final int marginEnd = resources.getDimensionPixelSize(R.dimen.item_shortcut_picker_margin_end);
        final int marginBottom = resources.getDimensionPixelSize(R.dimen.item_shortcut_picker_margin_bottom);
        final int maxNumberOfColumns = resources.getInteger(R.integer.shortcut_picker_rv_grid_span_count);
        mDecoration = new GridSpacingItemDecoration(marginEnd, marginBottom, maxNumberOfColumns);
        mRecyclerView.addItemDecoration(mDecoration);
    }

    private void onPickShortcut(R1LApplication app, int shortcutId, boolean isInEditMode) {
        GLog.d(TAG, "onPickShortcut() name = " + app.getLabel());
        try {
            mShortcutCommon.updateShortcut(app, shortcutId, isInEditMode);
        } catch (InvalidAppIntentException e) {
            mShortcutWasChosen = false;
            finish();
            return;
        }
        mShortcutWasChosen = true;
        mChooseShortcutIntent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, shortcutId);
        mShortcutRepository.saveShortcutData(shortcutId, app.getUniqueName())
                .thenRun(() -> {
                    GLog.d(TAG, "shortcut data is saved.");
                    setShortcutPickerActivityResult(Activity.RESULT_OK, mChooseShortcutIntent);
                    finish();
                });
    }

    private void setShortcutPickerActivityResult(int resultCode, Intent result) {
        GLog.d(TAG, String.format(Locale.US, "setActivityResult(%d, %s)", resultCode, result));
        setResult(resultCode, result);
    }

    private void subscribeApplicationChangeListener(Map<Integer, String> shortcutIdToAppName) {
        GLog.d(TAG, "subscribeApplicationChangeListener()");
        mOnAllApplicationChangeRemoteListener = (applications, lastModifiedItem) -> mH.post(() -> {
            GLog.v(TAG, "onAllApplicationSetChanged: " + applications);
            if (applications != null) {
                mApps.clear();
                mApps.addAll(applications
                        .stream()
                        .filter(application ->
                                !application.getUniqueName().startsWith(PACKAGE_NAME_TOGGLE_WILDCARD)
                                        && isAppEnabled(application)
                                        && application.isAvailable()
                                        && application.isAppAllowedForTabAll(
                                        ApplicationSupport.PACKAGE_AA_MEDIA,
                                        ApplicationSupport.PACKAGE_CP_MEDIA)
                                        && application.isAppAllowedForShortcuts(shortcutIdToAppName,
                                        ApplicationSupport.PACKAGE_ANDROID_AUTO,
                                        ApplicationSupport.PACKAGE_APPLE_CARPLAY))
                        .sorted(sortAlphabetically())
                        .collect(Collectors.toList()));
                mAdapter.notifyDataSetChanged();
            }
        });
        mOnAppChangeListener = new RemoteOnAllApplicationChangeListener(mOnAllApplicationChangeRemoteListener);
        GLog.d(TAG, "try to subscribeOnAllApplicationsChanged");
        AppDrawerApplicationsManager.getInstance().subscribeOnAllApplicationsChanged(mOnAppChangeListener);
    }

    private Comparator<R1LApplication> sortAlphabetically() {
        Collator collator = Collator.getInstance(Locale.getDefault());
        return (o1, o2) -> {
            if (o1 == null || getAppLabel(o1) == null) {
                return -1;
            } else if (o2 == null || getAppLabel(o2) == null) {
                return 1;
            } else {
                return collator.compare(getAppLabel(o1), getAppLabel(o2));
            }
        };
    }

    private String getAppLabel(R1LApplication application) {
        boolean isProjection = mShortcutProjectionHelper.isProjectionShortcut(application);
        return isProjection ? application.getLabel() : application.getShortLabel();
    }

    private boolean isAppEnabled(R1LApplication application) {
        if (Constants.PACKAGE_ANDROID_AUTO.equals(application.getUniqueName())) {
            return application.isShortcutEnabled();
        }
        return true;
    }

    private void subscribeCarInMotionStateListener() {
        GLog.d(TAG, "subscribeCarInMotionStateListener");
        JUDGMENT_TYPE = JudgementTypeUtil.chooseJudgmentType();
        mOnStateChangeListener = eRestrictionState -> {
            boolean isCarInMotion = eRestrictionState == ERestrictionState.RESTRICTED;
            mH.post(() -> {
                if (mAdapter != null) {
                    mAdapter.onCarInMotionStateChanged(isCarInMotion);
                }
            });
            if (isCarInMotion) {
                GLog.d(TAG, "Exiting ChooseShortcutFragment due to driver restriction.");
                mIsBackPressed = false;
                setResultWithoutIntent();
                processDriverDistraction();
            }
        };
        mCarInMotionStateChangeListener = new RemoteOnStateChangeListener(mOnStateChangeListener);
        initServiceStateChangedCallback();
        PlatformServicesManager platformServicesManager = getPlatformServiceManger();
        platformServicesManager.subscribeDriverDistractionControlService(mServiceStateChangedCallback);
    }

    private PlatformServicesManager getPlatformServiceManger() {
        return PlatformServicesManagerProvider.getInstance().getPlatformServicesManager();
    }

    private void initServiceStateChangedCallback() {
        if (mServiceStateChangedCallback != null) {
            return;
        }
        GLog.d(TAG, "init DdControlServiceManager");
        mServiceStateChangedCallback = binder -> {
            GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager");
            if (binder != null) {
                DdControlServiceManager.setBinder(binder);
                try {
                    mDdControlServiceManager = DdControlServiceManager.getInstance();
                    mDdControlServiceManager.subscribe(JUDGMENT_TYPE,
                            mCarInMotionStateChangeListener);
                    GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager: success");
                } catch (RemoteException e) {
                    GLog.d(TAG, "Failed to subscribe to DdControlServiceManager");
                }
            }
        };
    }

    private void processDriverDistraction() {
        GLog.d(TAG, "showPopupCarInMotion() called");
        AudioManager.getInstance().playRejectionToneForced(TAG);
        try {
            int result = mDDPopupServiceManager.showDDPopup(
                    ShortcutPickerActivity.class.getName());
            if (result == DDPopupServiceManager.SERVICE_NOT_READY) {
                mDelayedShowPopup = true;
                mDDPopupServiceManager.init(getApplicationContext());
                mDDPopupServiceManager.addDDPopupServiceReadyListener(onDDPopupServiceListener);
            } else {
                finish();
            }
        } catch (RemoteException w) {
            GLog.w(TAG, "Unable to showDriverDistractionPopup");
        }
    }

    private void highlightMenuBarItem(String packageName) {
        GLog.d(TAG, "highlightMenuBarItem()");
        if (mMenuBarSupport != null && mOnInitializedListener != null) {
            mMenuBarSupport.highlightMenuBarItem(packageName);
        } else {
            mDelayedHighlight = true;
        }
    }

    private void removeMenuBarItemHighlighting() {
        GLog.d(TAG, "removeMenuBarItemHighlighting() DRAWER");
        if (mMenuBarSupport != null) {
            mMenuBarSupport.removeMenuBarItemHighlighting(Constants.PACKAGE_APP_DRAWER);
        }
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        GLog.d(TAG, "onConfigurationChanged(); newConfig = " + newConfig);
        super.onConfigurationChanged(newConfig);
        int newUIMode = newConfig.uiMode;
        GLog.d(TAG, String.format(Locale.US,
                "onConfigurationChanged(); currentUIMode[%d], newUIMode[%d]",
                mCurrentUIMode, newUIMode));
        boolean uiModeChanged = newUIMode != mCurrentUIMode;
        if(newUIMode != mCurrentUIMode) {
            mCurrentUIMode = newUIMode;
        }

        boolean isLanguageChanged = !mLocale.equals(Locale.getDefault().getLanguage());
        if (isLanguageChanged){
            GLog.d(TAG, "onLanguageChanged: old locale = " + mLocale +
                    ", new locale = " + Locale.getDefault().getLanguage());
            mLocale = Locale.getDefault().getLanguage();
        }

        if (isLanguageChanged || uiModeChanged) {
            cancelShortcutSelection();
        }
    }

    private void cancelShortcutSelection() {
        mIsClickEnabled = false;
        if (mShortcutWasChosen) {
            GLog.d(TAG, "Shortcut was chosen before change UI mode");
            Intent intent = new Intent(EXTRA_CHOOSE_SHORTCUT);
            intent.putExtra(Intent.EXTRA_INTENT, mChooseShortcutIntent);
            sendBroadcast(intent);
            finish();
        } else {
            performCloseAction();
        }
    }

    @Override
    protected void onResume() {
        GLog.d(TAG, "onResume()");
        super.onResume();
        MenuBarSupport.init(getApplicationContext());
        MenuBarSupport.getInstance(mOnInitializedListener);
        ServiceConnectionManager.getInstance().subscribeBackKeyPressing(this::performBackAction);
        subscribeCarInMotionStateListener();
        highlightMenuBarItem(Constants.PACKAGE_APP_DRAWER);
    }

    private void performBackAction() {
        GLog.d(TAG, "performBackAction()");
        mIsBackPressed = true;
        setResultWithoutIntent();
        finish();
    }

    private void performCloseAction() {
        GLog.d(TAG, "performCloseAction()");
        mIsBackPressed = false;
        setResultWithoutIntent();
        finish();
    }

    @Override
    protected void onPause() {
        GLog.d(TAG, "onPause()");
        super.onPause();
        removeMenuBarItemHighlighting();
        ServiceConnectionManager.getInstance().subscribeBackKeyPressing(null);
        unsubscribeCarInMotionListener();
        if (mMenuBarSupport != null) {
            mMenuBarSupport.unregisterOnInitializedListener(mOnInitializedListener);
            mMenuBarSupport = null;
        }
    }

    @Override
    protected void onDestroy() {
        GLog.d(TAG, "onDestroy()");
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        unsubscribeApplicationChangeListener();
        if (mDDPopupServiceManager != null) {
            mDDPopupServiceManager.removeDDPopupServiceReadyListener(onDDPopupServiceListener);
            mDDPopupServiceManager = null;
        }
        if (mGetShortcutDataFuture != null) {
            mGetShortcutDataFuture.cancel(true);
        }
        if (mScrollController != null) {
            mScrollController.clear();
            mScrollController.setVerticalScrollBarListener(null);
        }
        if (mAdapter !=null) {
            mAdapter.setItemIteratorController(null);
            mAdapter = null;
        }
        if (mRecyclerView != null) {
            mRecyclerView.removeItemDecoration(mDecoration);
            mRecyclerView = null;
        }
        mOnAllApplicationChangeRemoteListener = null;
        if (mMenuBarSupport != null) {
            mMenuBarSupport.unregisterOnInitializedListener(mOnInitializedListener);
            mMenuBarSupport = null;
        }
        mIIC = null;
        ServiceConnectionManager.getInstance().setCallback(null);
        super.onDestroy();
    }

    private void unsubscribeCarInMotionListener() {
        if (mDdControlServiceManager == null) {
            return;
        }

        try {
            mDdControlServiceManager.unsubscribe(JUDGMENT_TYPE, mCarInMotionStateChangeListener);
            GLog.d(TAG, "Unsubscribe from DdControlServiceManager: success");
        } catch (RemoteException e) {
            GLog.d(TAG, "Failed to unsubscribe from DdControlServiceManager");
        }
        PlatformServicesManager platformServicesManager = getPlatformServiceManger();
        platformServicesManager.unsubscribe(mServiceStateChangedCallback);
        mOnStateChangeListener = null;
        mCarInMotionStateChangeListener = null;
    }

    private void unsubscribeApplicationChangeListener() {
        AppDrawerApplicationsManager.getInstance().unsubscribeOnAllApplicationsChanged(mOnAppChangeListener);
    }
}
