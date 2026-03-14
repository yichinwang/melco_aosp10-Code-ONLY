/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut;

import android.app.Activity;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Rect;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherExtServiceManager;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.interactor.AddShortcutInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.ShortcutType;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.GetShortcutCategoriesInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.shortcutcategory.ShortcutCategory;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.LauncherAudioManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.LauncherExternalInputManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.AndroidShortcutCategory;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.reader.AndroidShortcutsReader;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.rules.ShortcutRuleManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.androidshortcuts.utils.AndroidShortcutHelper;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget.ISMServiceConnection;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.ItemIteratorController;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll.KnobServiceConnection;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.chooseshortcut.adapter.ChooseShortcutAdapter;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;

import java.util.Locale;

/**
 * Created by artur.menchenko@globallogic.com on 03.10.18.
 * <p>
 * Fragment with available shortcut categories for placing on shortcut widget.
 */
public final class ChooseShortcutFragment extends CommonDialogFragment implements
        View.OnClickListener {
    public static final String TAG = ChooseShortcutFragment.class.getSimpleName();

    private static final int INVALID_PENDING_SHORTCUT_ID = -1;
    private static final String KEY_SHORTCUT_PENDING_ID = "key_shortcut_pending_id";
    private static final int GRID_LAYOUT_SPAN_COUNT = 3;

    private static final String KEY_WIDGET_ID = "key_widget_id";
    private static final String KEY_SHORTCUT_POSITION = "key_shortcut_position";

    private ChooseShortcutAdapter mChooseShortcutAdapter;
    private LauncherExtServiceManager mExtServiceManager;
    private TBMAppsStatusUpdatedListenerWrapper mTBMAppsStatusUpdatedListenerWrapper;
    private AppWidgetHost mAppWidgetHost;
    private LauncherExternalInputManager mLauncherExternalInputManager;
    private boolean mIsInEditMode;
    private WidgetSize mWidgetSize;
    private GetShortcutCategoriesInteractor mGetShortcutCategoriesInteractor;
    private String mWidgetId;
    private int mShortcutPosition;
    private int mCurrentTBMAppsStatusCode;
    private ShortcutRuleManager mShortcutRuleManager;
    private ShortcutCommon mShortcutCommon;
    private RecyclerView mRecyclerView;
    private KnobServiceConnection mKnobServiceConnection;
    private KnobServiceConnection.KnobListener mKnobListener;
    private ItemIteratorController mIteratorController;
    private ISMServiceConnection mISMServiceConnection;

    /**
     * If a shortcut id was bound to a provider but the shortcut wasn't configured by the
     * configuration activity, this id should be unbound.
     */
    private int mPendingShortcutId;
    private AddShortcutInteractor mAddShortcutInteractor;
    private LauncherServiceProxy mLauncherServiceProxy;
    private AndroidShortcutsReader mAndroidShortcutsReader;
    private AndroidShortcutHelper mAndroidShortcutHelper;

    public static Bundle createBundle(boolean editMode, int widgetSizeEnumIndex, String widgetId,
                                      int shortcutPosition) {
        GLog.d(TAG, "setArguments(); editMode = " + editMode);
        Bundle bundle = new Bundle();
        bundle.putBoolean(ShortcutModeManager.EXTRA_SHORTCUT_EDIT_MODE, editMode);
        bundle.putInt(ShortcutModeManager.EXTRA_WIDGET_SIZE, widgetSizeEnumIndex);
        bundle.putString(KEY_WIDGET_ID, widgetId);
        bundle.putInt(KEY_SHORTCUT_POSITION, shortcutPosition);
        return bundle;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        GLog.d(TAG, "onCreate()");
        super.onCreate(savedInstanceState);
        setCancelable(false);
        initDependencies();
        readDataFromArguments();
    }

    private void initDependencies() {
        GLog.d(TAG, "initDependencies()");
        mExtServiceManager = LauncherExtServiceManager.getInstance();
        DependencyProvider dependencyProvider =
                ((LauncherApp) getContext().getApplicationContext()).getDependencyProvider();
        mAppWidgetHost = dependencyProvider.getAppWidgetHostProvider().get();
        initExternalInputManager(dependencyProvider);
        mGetShortcutCategoriesInteractor =
                dependencyProvider.getGetShortcutCategoriesInteractorProvider().get();
        mAddShortcutInteractor = dependencyProvider.getAddShortcutInteractorProvider().get();
        mLauncherServiceProxy = dependencyProvider.getLauncherServiceProxyProvider().get();
        mTBMAppsStatusUpdatedListenerWrapper = dependencyProvider
                .getTBMAppsStatusUpdatedListenerWrapperProvider().get();
        mAndroidShortcutsReader = dependencyProvider.getAndroidShortcutReaderProvider().get();
        mAndroidShortcutHelper = dependencyProvider.getAndroidShortcutHelperProvider().get();
        mShortcutRuleManager = dependencyProvider.getAndroidShortcutRuleManagerProvider().get();
        mShortcutCommon = dependencyProvider.getShortcutCommonProvider().get();
    }

    private void initExternalInputManager(DependencyProvider dependencyProvider) {
        mLauncherExternalInputManager = dependencyProvider.getExternalInputManagerProvider().get();
        if (getUserVisibleHint()) {
            mLauncherExternalInputManager.setBackExternalButtonCallback(this::performCancel);
        }
    }

    private void readDataFromArguments() {
        GLog.d(TAG, "readDataFromArguments()");
        Bundle arguments = getArguments();
        mIsInEditMode = arguments.getBoolean(ShortcutModeManager.EXTRA_SHORTCUT_EDIT_MODE, false);
        int widgetSizeEnumIndex = arguments.getInt(ShortcutModeManager.EXTRA_WIDGET_SIZE,
                WidgetSize.H100_W50.ordinal());
        mWidgetSize = WidgetSize.values()[widgetSizeEnumIndex];
        mWidgetId = arguments.getString(KEY_WIDGET_ID);
        mShortcutPosition = arguments.getInt(KEY_SHORTCUT_POSITION);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView()");
        return inflater.inflate(R.layout.fragment_choose_shortcut, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onViewCreated()");
        super.onViewCreated(view, savedInstanceState);

        initializeTBMAppsStatusListener();
        initializeCloseButton(view);
        View backButton = view.findViewById(R.id.choose_shortcut_back);
        backButton.setOnClickListener(this);

        mRecyclerView = view.findViewById(R.id.choose_shortcut_list);
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), GRID_LAYOUT_SPAN_COUNT);
        mRecyclerView.setLayoutManager(layoutManager);
        mRecyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                                       RecyclerView.State state) {
                // set spaces between items
                RecyclerView.LayoutManager layoutManager = parent.getLayoutManager();
                if (layoutManager instanceof GridLayoutManager) {
                    GridLayoutManager gridLayoutManager = (GridLayoutManager) layoutManager;
                    int columnCount = gridLayoutManager.getSpanCount();
                    int itemPosition = parent.getChildAdapterPosition(view);
                    if (itemPosition >= columnCount) {
                        outRect.top = getResources()
                                .getDimensionPixelSize(R.dimen.choose_shortcut_page_vertical_space_between_items);
                    }
                    outRect.left = getResources()
                            .getDimensionPixelSize(R.dimen.choose_shortcut_page_horizontal_space_between_items);
                }
            }
        });
        initializePendingShortcutId(savedInstanceState);
        mIteratorController = new ItemIteratorController(view, mRecyclerView, getItemsIterator());
        mKnobServiceConnection = new KnobServiceConnection(getContext());
        mISMServiceConnection = new ISMServiceConnection(getContext());
        initializeAdapter();
    }

    private void initializeTBMAppsStatusListener() {
        mTBMAppsStatusUpdatedListenerWrapper.setTBMAppsStatusListener(i -> {
            GLog.d(LOG_TAG, "tbmAppsStatusListener: newCode = " + i);
            mCurrentTBMAppsStatusCode = i;
            mChooseShortcutAdapter.notifyDataSetChanged();
        });
        mCurrentTBMAppsStatusCode = mLauncherServiceProxy
                .registerOnTBMAppsStatusUpdatedListener(mTBMAppsStatusUpdatedListenerWrapper);
        GLog.d(LOG_TAG, "initializeTBMAppsStatusListener(); currentCode = " + mCurrentTBMAppsStatusCode);
    }

    @Override
    public void onResume() {
        super.onResume();
        GLog.d(TAG, "onResume()");
        initKnobListener();
        subscribeOnKnobService();
    }

    @Override
    public void onPause() {
        super.onPause();
        GLog.d(TAG, "onPause()");
        unsubscribeFromKnobService();
    }

    private void initializeCloseButton(View view) {
        GLog.d(TAG, "initializeCloseButton()");
        View closeButton = view.findViewById(R.id.choose_shortcut_close);
        if (closeButton != null) {
            GLog.d(TAG, "initializeCloseButton(); closeButton != null");
            closeButton.setOnClickListener(this);
        }
    }

    private void unsubscribeFromKnobService() {
        GLog.d(TAG, "unsubscribeFromKnobService(); mKnobListener = null");
        mKnobListener = null;
        if (mKnobServiceConnection != null) {
            mKnobServiceConnection.unsubscribe();
        }
    }

    private void subscribeOnKnobService() {
        GLog.d(TAG, "subscribeOnKnobService()");
        if (mKnobServiceConnection != null && mKnobListener != null) {
            mKnobServiceConnection.subscribe(mKnobListener);
        }
    }

    private void initKnobListener() {
        GLog.d(TAG, "initKnobListener()");
        mKnobListener = new KnobServiceConnection.KnobListener() {
            @Override
            public void onMoveRight() {
                if (mISMServiceConnection.isScreenVisible() && isResumed()) {
                    mIteratorController.moveRight();
                }
            }

            @Override
            public void onMoveLeft() {
                if (mISMServiceConnection.isScreenVisible() && isResumed()) {
                    mIteratorController.moveLeft();
                }
            }

            @Override
            public void onPressEnter() {
                if (mISMServiceConnection.isScreenVisible() && isResumed()) {
                    mIteratorController.pressEnter();
                }
            }
        };
    }

    private ItemIteratorController.SelectableItemsIterator getItemsIterator() {
        return new ItemIteratorController.SelectableItemsIterator() {
            @Override
            public int getNextIndex(int currentIndex) {
                if (mRecyclerView != null && mChooseShortcutAdapter != null) {
                    return mChooseShortcutAdapter.getNextEnabledItemIndex(currentIndex);
                }
                return ItemIteratorController.UNDEFINED;
            }

            @Override
            public int getPreviousIndex(int currentIndex) {
                if (mRecyclerView != null && mChooseShortcutAdapter != null) {
                    return mChooseShortcutAdapter.getPreviousEnabledItemIndex(currentIndex);
                }
                return ItemIteratorController.UNDEFINED;
            }
        };
    }

    @Override
    public void onClick(View v) {
        GLog.v(TAG, "onClick(); view = " + v);
        switch (v.getId()) {
            case R.id.choose_shortcut_back:
            case R.id.choose_shortcut_close:
                boolean isVisible = getUserVisibleHint();
                GLog.v(TAG, "onClick(); close or back button. isVisible: " + isVisible);
                if (isVisible) {
                    performCancel();
                }
                break;
            default:
                break;
        }
    }

    private void performCancel() {
        dismissAllowingStateLoss();
    }

    private void initializePendingShortcutId(Bundle savedInstanceState) {
        GLog.d(TAG, "initializePendingShortcutId(); savedInstanceState = "
                + savedInstanceState);
        mPendingShortcutId = INVALID_PENDING_SHORTCUT_ID;
        if (savedInstanceState != null) {
            mPendingShortcutId = savedInstanceState.getInt(KEY_SHORTCUT_PENDING_ID,
                    INVALID_PENDING_SHORTCUT_ID);
        }
    }

    private void initializeAdapter() {
        GLog.d(TAG, "initializeAdapter()");
        mChooseShortcutAdapter = new ChooseShortcutAdapter(this,
                mGetShortcutCategoriesInteractor, mExtServiceManager, mIteratorController);
        mChooseShortcutAdapter.setupWidgetShortcuts();
        mShortcutRuleManager.getShortcutsForAdd(mWidgetId).thenAccept((shortcuts) ->
                mRecyclerView.post(() -> {
                    GLog.d(TAG, "getShortcuts(); shortcuts = " + shortcuts);
                    mChooseShortcutAdapter.setupAndroidShortcuts(shortcuts);
                    mRecyclerView.setAdapter(mChooseShortcutAdapter);
                }));
    }

    public void addAndroidShortcut(AndroidShortcutCategory shortcutCategory) {
        if (shortcutCategory.isDisabled()) {
            GLog.d(TAG, String.format(Locale.US,
                    "skip shortcut click category is disabled, id = %s, name = %s",
                    shortcutCategory.getId(), shortcutCategory.getName()));
            return;
        }
        GLog.d(TAG, "addAndroidShortcut = " + shortcutCategory.getLabel());
        mPendingShortcutId = INVALID_PENDING_SHORTCUT_ID;
        Activity activity = getActivity();
        if (activity != null) {
            Shortcut shortcut = new Shortcut(shortcutCategory.getId(),
                    shortcutCategory.getComponentName().getPackageName(), mShortcutPosition);
            Bundle bundle = mShortcutCommon.getShortcutBundle(shortcut.getId());
            shortcut.setBundle(bundle);
            mAddShortcutInteractor.addShortcut(mWidgetId, shortcut)
                    .thenRunAsync(() -> {
                        GLog.d(TAG, "onChooseShortcut(); activity != null");
                        activity.setResult(Activity.RESULT_OK,
                                createResultIntent(shortcutCategory));
                        activity.finish();
                    }, new MainThreadExecutor());
        }
    }

    private Intent createResultIntent(AndroidShortcutCategory shortcutCategory) {
        return new Intent().
                putExtra(AndroidShortcutHelper.ANDROID_SHORTCUTS, shortcutCategory.getId()).
                putExtra(AndroidShortcutHelper.ANDROID_PACKAGE_SHORTCUTS,
                        shortcutCategory.getComponentName().getPackageName()).
                putExtra(AndroidShortcutHelper.ANDROID_TYPE, ShortcutType.ANDROID_SHORTCUT.mType);
    }

    public void openConfigurationActivity(ShortcutCategory shortcutCategory) {
        GLog.d(TAG, "openConfigurationActivity(); category name = " + shortcutCategory.getName());
        if (getNavigatorBridge().isLaunchShortcutsActivity()) {
            GLog.d(TAG, "openConfigurationActivity(); already active -> return");
            return;
        }

        ComponentName componentName = shortcutCategory.getComponentName();
        Bundle bundle = new Bundle();
        bundle.putBoolean(ShortcutModeManager.EXTRA_SHORTCUT_EDIT_MODE, mIsInEditMode);
        bundle.putString(ShortcutModeManager.EXTRA_WIDGET_SIZE, mWidgetSize.toString());
        bundle.putInt(ShortcutModeManager.EXTRA_THEME_MODE, getResources().getConfiguration().uiMode);
        int shortcutId = mLauncherServiceProxy.allocateIdAndBindShortcut(componentName, bundle);
        Activity activity = getActivity();
        if (activity != null) {
            GLog.d(TAG, "openConfigurationActivity(); activity != null");
            mLauncherServiceProxy.setLastModeSkippedPackage(componentName.getPackageName());
            getNavigatorBridge().setLaunchShortcutActivity(true);
            mPendingShortcutId = shortcutId;
            try {
                mAppWidgetHost.startAppWidgetConfigureActivityForResult(activity,
                        shortcutId, Intent.FLAG_ACTIVITY_NO_HISTORY,
                        ShortcutCommon.REQUEST_CREATE_SHORTCUT, null);
            } catch (ActivityNotFoundException e) {
                getNavigatorBridge().setLaunchShortcutActivity(false);
                tryUnbindShortcutId();
                GLog.d(TAG, String.format(Locale.US, "The configuration activity for" +
                        " a provider with the component %s was not found", componentName));
                mLauncherServiceProxy.setLastModeSkippedPackage(null);
            }
        }
    }

    private void tryUnbindShortcutId() {
        GLog.d(TAG, "tryUnbindShortcutId()");
        if (mPendingShortcutId != INVALID_PENDING_SHORTCUT_ID) {
            GLog.d(TAG, "tryUnbindShortcutId(); id = " + mPendingShortcutId);
            mLauncherServiceProxy.removeShortcutIdFromSystem(mPendingShortcutId);
            mPendingShortcutId = INVALID_PENDING_SHORTCUT_ID;
        }
    }

    public int getTBMAppsStatusCode() {
        return mCurrentTBMAppsStatusCode;
    }

    public void onChooseShortcut(int id) {
        GLog.d(TAG, "onChooseShortcut(); Chosen shortcut id = " + id);
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID ||
                mShortcutCommon.isShortcutBundleEmpty(id)) {
            GLog.d(TAG, "onChooseShortcut(); invalid id or empty parcel");
            tryUnbindShortcutId();
        } else {
            GLog.d(TAG, "onChooseShortcut(); valid id");
            mPendingShortcutId = INVALID_PENDING_SHORTCUT_ID;
            dismissAllowingStateLoss();
            if (!mIsInEditMode) {
                Bundle bundle = mShortcutCommon.getShortcutBundle(id);
                Shortcut shortcut = new Shortcut(id, mShortcutPosition, bundle);
                mAddShortcutInteractor.addShortcut(mWidgetId, shortcut);
            }
        }
    }

    @Override
    public void onSaveInstanceState(Bundle outState) {
        GLog.d(TAG, "onSaveInstanceState(); mPendingShortcutId = " + mPendingShortcutId);
        if (mPendingShortcutId != INVALID_PENDING_SHORTCUT_ID) {
            outState.putInt(KEY_SHORTCUT_PENDING_ID, mPendingShortcutId);
        }
        super.onSaveInstanceState(outState);
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView()");
        super.onDestroyView();
        mLauncherServiceProxy
                .unregisterOnTBMAppsStatusUpdatedListener(mTBMAppsStatusUpdatedListenerWrapper);
        mTBMAppsStatusUpdatedListenerWrapper.onDestroy();
        unsubscribeFromKnobService();
        if (mIteratorController != null) {
            mIteratorController.unselectAndUnsubscribe();
            mIteratorController = null;
        }
    }

    @Override
    public void onDestroy() {
        GLog.d(TAG, "onDestroy()");
        super.onDestroy();
        mChooseShortcutAdapter.onDestroy();
        if (mKnobServiceConnection != null) {
            mKnobServiceConnection.destroy();
            mKnobServiceConnection = null;
        }
        if (mISMServiceConnection != null) {
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
    }

    @Override
    protected void carInMotionUpdateUi(boolean isCarInMotion) {
        GLog.d(TAG, "carInMotionUpdateUi(); isCarInMotion = " + isCarInMotion);
        if (isCarInMotion) {
            if (getUserVisibleHint()) {
                GLog.d(TAG, "carInMotionUpdateUi(); show ddc");
                getNavigatorBridge().showDdcPopup(getContext().getApplicationContext());
            } else if (getNavigatorBridge().isLaunchShortcutsActivity()) {
                GLog.d(TAG, "carInMotionUpdateUi(); isLaunchShortcutsActivity() -> cancel changes");
                tryUnbindShortcutId();
            }
            getNavigatorBridge().closeAllDialogs();
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        GLog.d(TAG, "setUserVisibleHint(); isVisibleToUser = " + isVisibleToUser);
        super.setUserVisibleHint(isVisibleToUser);
        if (mLauncherExternalInputManager == null) {
            return;
        }
        if (isVisibleToUser) {
            mLauncherExternalInputManager.setBackExternalButtonCallback(this::performCancel);
        } else {
            mLauncherExternalInputManager.setBackExternalButtonCallback(null);
        }
    }
}
