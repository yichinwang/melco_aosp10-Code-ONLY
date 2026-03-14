/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.DisposableContainer;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor.SubscribePagesUpdateInteractor;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.OnAccountInitializedListenerWrapper;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.page.HomePagesHolder;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutsCommon;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.INavigatorBridge;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1ImageView;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.widget.WidgetCommon;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.ShortcutsAdapter;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.ShortcutsDiffUtilCallback;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutUpdatesListenerWrapper;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutUpdatesTimeoutController;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H100_W33;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H50_W50;
import static com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ItemRestorerCommon.EXTRA_SHORTCUT_RECOVERY_MODE;

public class WidgetShortcutsFragment extends MeaaFragment {
    private static final String TAG = WidgetShortcutsFragment.class.getSimpleName();
    private ShortcutsAdapter mShortcutsAdapter;
    private String mWidgetId;
    private WidgetSize mWidgetSize;
    private RecyclerView mShortcutsRecyclerView;
    private R1ImageView mOpenManageShortcutsViewButton;
    private final CarInMotionManager.Listener mCarInMotionListener = this::carInMotionUpdateUi;
    private ShortcutCommon mShortcutCommon;
    private List<Shortcut> mShortcuts = new ArrayList<>();
    private DisposableContainer mDisposableContainer;
    private ShortcutModeManager mModeManager;
    private LauncherServiceProxy mLauncherServiceProxy;
    private ShortcutUpdatesListenerWrapper mShortcutUpdatesListener;
    private final AtomicBoolean mAreUpdated = new AtomicBoolean(false);
    private final AtomicBoolean mAfterEdit = new AtomicBoolean(false);
    private final AtomicBoolean mIsColdBoot = new AtomicBoolean(false);
    private final AtomicBoolean mIsAppStopped = new AtomicBoolean(false);
    private ShortcutsCommon mShortcutsCommon;
    private Set<Integer> mUpdatedIds = new HashSet<>();
    private List<Integer> mShortcutIds = new ArrayList<>();
    private MainThreadExecutor mMainThreadExecutor;
    private final OnManageShortcutsCloseListener mOnManageShortcutsCloseListener =
            WidgetShortcutsFragment.this::onManagePageClosed;
    private SubscribePagesUpdateInteractor mSubscribePagesUpdateInteractor;
    private final HomePagesHolder.UpdateCallback mOnPagesUpdatedCallback = this::onPagesUpdated;
    private OnAccountInitializedListenerWrapper mOnAccountInitializedListener;
    private boolean mPagesInitialized;
    private final AtomicBoolean mDataUpdateRequest = new AtomicBoolean(false);
    private ShortcutUpdatesTimeoutController mShortcutUpdatesTimeoutController;
    private ShortcutResourceCleaner mShortcutResourceCleaner;
    private INavigatorBridge mNavigatorBridge;
    private boolean mIsAccountChanged;

    @Override
    public void onCreate(Bundle savedInstance) {
        GLog.d(TAG, "onCreate()");
        super.onCreate(savedInstance);
        mMainThreadExecutor = new MainThreadExecutor();
        DependencyProvider dependencyProvider =
                ((LauncherApp) getApplicationContext()).getDependencyProvider();
        mShortcutCommon = dependencyProvider.getShortcutCommonProvider().get();
        if (getArguments() != null) {
            GLog.d(TAG, "onCreate(); getArguments() != null");
            mWidgetId = mShortcutCommon.getWidgetId(getArguments());
            mWidgetSize = mShortcutCommon.getWidgetSize(getArguments());
        }
        mDisposableContainer = new DisposableContainer();
        mOnAccountInitializedListener =
                dependencyProvider.getOnAccountInitializedListenerWrapperProvider().get();
        mShortcutsCommon = dependencyProvider.getShortcutsCommonProvider().get();
        mModeManager = dependencyProvider.getShortcutModeManagerProvider().get();
        mLauncherServiceProxy = dependencyProvider.getLauncherServiceProxyProvider().get();
        mShortcutUpdatesListener =
                dependencyProvider.getShortcutUpdatesListenerWrapperProvider().get();
        mShortcutUpdatesTimeoutController = dependencyProvider
                .getShortcutUpdatesTimeoutControllerProvider().get();
        mShortcutResourceCleaner = dependencyProvider.getShortcutResourceCleanerProvider().get();
        HomePagesHolder homePagesHolder = dependencyProvider.getHomePagesHolderProvider().get();
        mSubscribePagesUpdateInteractor = new SubscribePagesUpdateInteractor(homePagesHolder);
        mSubscribePagesUpdateInteractor.subscribeUpdate(mOnPagesUpdatedCallback);
        VehiclePowerServiceManagerHelper.getInstance()
                .subscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        GLog.d(TAG, "onCreateView()");
        return inflater.inflate(R.layout.fragment_widget_shortcuts, container, false);
    }

    /**
     * Update content and display of shortcuts list due to new {@link WidgetSize}.
     *
     * @param widgetSize New widget size to be update of.
     */
    public final void updateWidgetSize(WidgetSize widgetSize) {
        GLog.d(TAG, String.format(Locale.US, "updateFragmentSize : from (%s) to (%s)",
                mWidgetSize, widgetSize));
        mWidgetSize = widgetSize;
        mModeManager.updateWidgetSize(mShortcutsAdapter.getShortcuts(), widgetSize);

        View widgetView = getView();
        initializeRecyclerView(widgetView, widgetSize);
        updateAdapter(widgetSize);
        mDisposableContainer.add(updateShortcutsList());
        mShortcutUpdatesTimeoutController.startCountingUpdateTimeout();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        GLog.d(TAG, "onViewCreated()");
        init(view, mWidgetSize);
    }

    private void init(@NonNull View view, WidgetSize widgetSize) {
        GLog.d(TAG, "init()");
        if (isAdded()) {
            addOnAccountInitializedListener();
            initializeOpenManageShortcutButton(view);
            GLog.d(TAG, "init(); mCarInMotionListener = " + mCarInMotionListener);
            CarInMotionManager.getInstance().add(mCarInMotionListener);
            addShortcutsUpdateTimeoutListener();
            initializeRecyclerView(view, widgetSize);
            createAndSetAdapter(widgetSize);
            addLayoutChangeListener(view);
            addOnShortcutUpdatesListener();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        GLog.d(TAG, "onResume(); mPagesInitialized = " + mPagesInitialized);
        if (mPagesInitialized) {
            CompletableFuture<Void> future = updateShortcutsList()
                    .thenRunAsync(this::updateShortcutsBundleAfterColdBoot, mMainThreadExecutor);
            mDisposableContainer.add(future);
            mShortcutUpdatesTimeoutController.startCountingUpdateTimeout();
        } else {
            mDataUpdateRequest.set(true);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        mDataUpdateRequest.set(false);
    }

    private void onPagesUpdated(List<Page> pages) {
        mPagesInitialized = true;
        GLog.d(TAG, "onPagesUpdated(); pages: " + pages.toString());
        if (mDataUpdateRequest.get() && isResumed()
                && mShortcuts != null && mShortcuts.size() == 0) {
            mDataUpdateRequest.set(false);
            CompletableFuture<Void> future = updateShortcutsList()
                    .thenRunAsync(this::updateShortcutsBundleAfterColdBoot, mMainThreadExecutor);
            mDisposableContainer.add(future);
            mShortcutUpdatesTimeoutController.startCountingUpdateTimeout();
        }
    }

    private CompletableFuture<Void> updateShortcutsList() {
        return mShortcutCommon.getShortcuts(mWidgetId)
                .thenAcceptAsync(shortcuts -> {
                    GLog.d(TAG, "shortcuts completableFuture thenAcceptAsync()");
                    GLog.d(TAG, "shortcuts loaded; shortcuts = " +
                            TextUtils.join(",", shortcuts));
                    if (isAdded()) {
                        mShortcutCommon.removeShortcutsByIds(
                                mShortcutCommon.getRemovedUnsyncedShortcutIds(), shortcuts);
                        mShortcuts.clear();
                        mShortcuts.addAll(shortcuts);

                        mShortcutsAdapter.setData(shortcuts);
                        mShortcutsAdapter.notifyDataSetChanged();
                    }
                }, mMainThreadExecutor);
    }

    private void initializeOpenManageShortcutButton(View view) {
        GLog.d(TAG, "initializeOpenManageShortcutButton()");
        mOpenManageShortcutsViewButton = view.findViewById(R.id.open_manage_shortcuts_view_button);
        mOpenManageShortcutsViewButton.setOnClickListener(v -> {
            boolean isVisible = getUserVisibleHint();
            GLog.d(TAG, "manage button click. isVisible: " + isVisible);
            if (isVisible) {
                mShortcutUpdatesTimeoutController.destroy();
                Bundle bundle = new Bundle();
                bundle.putString(WidgetCommon.KEY_EXTRA_WIDGET_ID, mWidgetId);
                bundle.putString(WidgetCommon.KEY_EXTRA_WIDGET_SIZE, mWidgetSize.name());
                mNavigatorBridge.showManageShortcuts(getActivity().getSupportFragmentManager(),
                        bundle, mOnManageShortcutsCloseListener);
            }
        });
        mOpenManageShortcutsViewButton.setOnDisabledStateClickListener(v -> {
            GLog.d(TAG, "manage button click; disabled state");
            mNavigatorBridge.showDdcPopup(getContext());
        });
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        Activity activity = getActivity();
        if (activity instanceof INavigatorBridge) {
            mNavigatorBridge = (INavigatorBridge) activity;
        }
    }

    private void onManagePageClosed() {
        if (!mIsAccountChanged) {
            GLog.d(TAG, "onManagePageClosed() mIsAppStopped: " + mIsAppStopped.get());
            mShortcutUpdatesTimeoutController.destroy();
            CompletableFuture<Void> future = mShortcutCommon.getShortcuts(mWidgetId)
                    .thenAcceptAsync(shortcuts -> {
                        GLog.d(TAG, "onManagePageClosed() shortcuts completableFuture thenAcceptAsync()");
                        GLog.d(TAG, "onManagePageClosed() shortcuts loaded; shortcuts = " +
                                TextUtils.join(",", shortcuts));
                        mShortcutsAdapter.setData(shortcuts);
                        mShortcutsAdapter.setLoadingStateEnabled(true);
                        // we should disable edit mode before checking if shortcuts are updated
                        mModeManager.disableEditMode(shortcuts, CarInMotionManager.getInstance().isCarInMotion());
                        mShortcuts.clear();
                        mShortcuts.addAll(shortcuts);
                        mAfterEdit.set(true);

                        mShortcutIds = shortcuts.stream()
                                .flatMap((Function<Shortcut, Stream<Integer>>) shortcut ->
                                        Stream.of(shortcut.getId()))
                                .collect(Collectors.toList());

                        mUpdatedIds = mShortcutIds.stream()
                                .filter(id ->
                                        !mShortcutsCommon.isShortcutInEditMode(id) &&
                                        mShortcutsCommon.isShortcutUpdated(id))
                                .collect(Collectors.toSet());

                        mAreUpdated.set(mUpdatedIds.size() == mShortcutIds.size());

                        updateLoadingState();
                    }, mMainThreadExecutor);
            mDisposableContainer.add(future);
            if (!mIsAppStopped.get()) {
                addShortcutsUpdateTimeoutListener();
                mShortcutUpdatesTimeoutController.startCountingUpdateTimeout();
            }
        }
    }

    private void updateLoadingState() {
        GLog.d(TAG, "updateLoadingState(); loadingState = " + !mAreUpdated.get());
        mShortcutsAdapter.setLoadingStateEnabled(!mAreUpdated.get());
        mShortcutsAdapter.notifyDataSetChanged();
        mAreUpdated.set(false);
    }

    private void updateLoadingStateAfterRemove() {
        GLog.d(TAG, "updateLoadingStateAfterRemove(); loadingState = " + !mAreUpdated.get());
        mShortcutsAdapter.setLoadingStateEnabledAfterRemove(!mAreUpdated.get());
        mAreUpdated.set(false);
    }

    private void carInMotionUpdateUi(boolean isCarInMotion) {
        GLog.d(TAG, "carInMotionUpdateUi(); isCarInMotion = " + isCarInMotion);
        if (getView() != null) {
            getView().post(() -> {
                GLog.d(TAG, "carInMotionUpdateUi(); post");
                mOpenManageShortcutsViewButton.setEnabled(!isCarInMotion);
                mShortcutsAdapter.setIsCarInMotion(isCarInMotion);
                mShortcutsAdapter.notifyDataSetChanged();
            });
        }
    }

    private void initializeRecyclerView(View view, WidgetSize widgetSize) {
        GLog.d(TAG, "initializeRecyclerView()");
        mShortcutsRecyclerView = view.findViewById(R.id.shortcut_recycler_view);

        int res = widgetSize == H100_W33 || widgetSize == H50_W50 ?
                R.integer.shortcut_widget_span_count_small :
                R.integer.shortcut_widget_span_count_default;

        int spanCount = getResources().getInteger(res);

        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), spanCount) {
            @Override
            public boolean canScrollVertically() {
                return false;
            }
        };
        mShortcutsRecyclerView.setLayoutManager(layoutManager);
        mShortcutsRecyclerView.setItemAnimator(null);
    }

    private void createAndSetAdapter(WidgetSize widgetSize) {
        GLog.d(TAG, "createAndSetAdapter(); widgetSize = " + widgetSize);
        Context context = getContext();

        mShortcutsAdapter = new ShortcutsAdapter(widgetSize, mShortcutCommon, mShortcuts);
        mShortcutsAdapter.setOnUndefinedShortcutClickListener(position -> {
            boolean isVisible = getUserVisibleHint();
            GLog.d(TAG, String.format(Locale.US,
                    "undefined shortcut listener triggered; position (%d), isVisible[%b]",
                    position, isVisible));
            if (isVisible) {
                mNavigatorBridge.showChooseShortcut(getActivity().getSupportFragmentManager(),
                        false, mWidgetSize, mWidgetId, position);
            }
        });

        mShortcutsRecyclerView.addItemDecoration(new ShortcutsItemDecoration(context, widgetSize));
        mShortcutsRecyclerView.setAdapter(mShortcutsAdapter);
    }

    private void updateAdapter(WidgetSize widgetSize) {
        GLog.i(TAG, "updateAdapter(); widgetSize = " + widgetSize);

        Context context = getContext();
        if (mShortcutsAdapter != null) {
            mShortcutsAdapter.updateWidgetSize(widgetSize);

            // prevent overlay ItemDecoration from previous widget size
            while (mShortcutsRecyclerView.getItemDecorationCount() > 0) {
                mShortcutsRecyclerView.removeItemDecorationAt(0);
            }
            mShortcutsRecyclerView.addItemDecoration(new ShortcutsItemDecoration(context, widgetSize));
            mShortcutsRecyclerView.setAdapter(mShortcutsAdapter);
        }
    }

    private void addLayoutChangeListener(View view) {
        GLog.d(TAG, "addLayoutChangeListener()");
        // sometimes after adding the shortcut widget to a page the recycler view has the wrong
        // width. As a result widget items have the wrong position. To show the correct position
        // of widget items is used updating of items decoration every time after changing the
        // width of the recycler view.
        view.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight,
                                        oldBottom) -> {
            if (right != oldRight) {
                mShortcutsAdapter.notifyDataSetChanged();
            }
        });
    }

    private void addOnAccountInitializedListener() {
        GLog.d(TAG, "addOnAccountInitializedListener()");
        mOnAccountInitializedListener.setListener(
                new OnAccountInitializedListenerWrapper.OnAccountInitializedListener() {
                    @Override
                    public void onAccountInitialized(boolean isInitialized) {
                        GLog.d(TAG, String.format(Locale.US,
                                "onAccountInitialized(%b)", isInitialized));
                        mIsAccountChanged = !isInitialized;
                    }

                    @Override
                    public void onAccountChanged() {
                        GLog.d(TAG, "onAccountChanged()");
                        mIsAccountChanged = true;
                        mPagesInitialized = false;
                        mShortcutCommon.clearRemovedUnsyncedShortcutIds();
                    }
                });
        mLauncherServiceProxy.registerOnAccountInitializedListener(mOnAccountInitializedListener);
    }

    private void addShortcutsUpdateTimeoutListener() {
        GLog.d(TAG, "addShortcutsUpdateTimeoutListener()");
        mShortcutUpdatesTimeoutController.setTimeoutListener(() -> {
                    GLog.d(TAG, "onTimeoutExpired");
                    if (!mNavigatorBridge.isManageShortcutsPageShown() && !mIsAppStopped.get()) {
                        Handler handler = new Handler(Looper.getMainLooper());
                        handler.post(() -> {
                            List<Integer> shortcutIds = new ArrayList<>(mShortcutIds);
                            shortcutIds.removeAll(mUpdatedIds);
                            GLog.i(TAG, "non-updated ids = " + shortcutIds);
                            if (!shortcutIds.isEmpty()) {
                                for (Integer id : shortcutIds) {
                                    mShortcutCommon.removeShortcutAndNotifyItemChanged(id,
                                            mShortcutsAdapter.getShortcuts(), mShortcutsAdapter);
                                    // make it available again for adding
                                    mShortcutResourceCleaner.clean(id);
                                    mShortcutIds.remove(id);
                                }
                                mShortcutCommon.updateShortcutsAndSave(mWidgetId,
                                        mShortcutsAdapter.getShortcuts());
                                mShortcutCommon.removeShortcutsByIds(shortcutIds, mShortcuts);
                                process();
                            }
                        });
                    }
                }
        );
    }

    private void addOnShortcutUpdatesListener() {
        GLog.d(TAG, "addOnShortcutUpdatesListener()");
        mShortcutUpdatesListener.destroy();
        mShortcutUpdatesListener.setListener(
                new ShortcutUpdatesListenerWrapper.ShortcutUpdatesListener() {
                    @Override
                    public void onShortcutUpdated(int id) {
                        List<Shortcut> adapterShortcuts = mShortcutsAdapter.getShortcuts();
                        GLog.d(TAG, String.format(Locale.US,
                                "onShortcutUpdated(%d); mShortcuts = %s, " +
                                        "mShortcutsAdapter.getShortcuts() = %s",
                                id, mShortcuts, adapterShortcuts));
                        synchronized (mShortcutsAdapter) {
                            mShortcutCommon.notifyShortcutViewUpdated(id,
                                    adapterShortcuts, mShortcutsAdapter);
                        }
                        updateShortcutBundleIfNeeded(id);
                        if (mShortcutIds.contains(id) && mAfterEdit.get()) {
                            GLog.d(TAG, "onShortcutUpdated(); mShortcutIds.contains(id)");
                            mUpdatedIds.add(id);
                            process();
                        }
                    }

                    @Override
                    public void onShortcutRemoved(int id) {
                        List<Shortcut> adapterShortcuts = mShortcutsAdapter.getShortcuts();
                        GLog.d(TAG, String.format(Locale.US,
                                "onShortcutRemoved(%d); mShortcuts = %s, " +
                                        "mShortcutsAdapter.getShortcuts() = %s",
                                id, mShortcuts, adapterShortcuts));
                        if (mShortcuts != null && !adapterShortcuts.isEmpty()) {
                            mShortcutCommon.removeShortcutAndNotifyItemChanged(id,
                                    adapterShortcuts, mShortcutsAdapter);
                            mShortcutCommon.removeShortcutById(id, mShortcuts);
                        }
                        mShortcutIds.remove(Integer.valueOf(id));
                        mUpdatedIds.remove(id);
                        processRemove();
                    }

                    @Override
                    protected void onListenerRegistered() {
                        List<Shortcut> adapterShortcuts = mShortcutsAdapter.getShortcuts();
                        GLog.d(TAG, String.format(Locale.US,
                                "onListenerRegistered(); mShortcuts = %s, " +
                                        "mShortcutsAdapter.getShortcuts() = %s",
                                mShortcuts, adapterShortcuts));
                        Set<Integer> unsyncedIds = new HashSet<>(mShortcutCommon
                                .getRemovedUnsyncedShortcutIds());
                        if (mShortcuts != null && !adapterShortcuts.isEmpty()
                                && !unsyncedIds.isEmpty()) {
                            mShortcutCommon.removeShortcutsAndNotifyItemChanged(unsyncedIds,
                                    adapterShortcuts, mShortcutsAdapter);
                            mShortcutCommon.removeShortcutsByIds(unsyncedIds, mShortcuts);
                            mShortcutIds.removeAll(unsyncedIds);
                            mUpdatedIds.removeAll(unsyncedIds);
                            process();
                        }
                    }
                });
        mLauncherServiceProxy.registerOnShortcutUpdatesListener(mShortcutUpdatesListener);
    }

    private void process() {
        if (mUpdatedIds.size() == mShortcutIds.size()) {
            GLog.d(TAG, "mUpdatedIds.size() == mShortcutIds.size()");
            mAfterEdit.set(false);
            mAreUpdated.set(true);
            updateLoadingState();
        }
    }

    private void processRemove() {
        if (mUpdatedIds.size() == mShortcutIds.size()) {
            GLog.d(TAG, "mUpdatedIds.size() == mShortcutIds.size()");
            mAfterEdit.set(false);
            mAreUpdated.set(true);
            updateLoadingStateAfterRemove();
        }
    }

    private void requestShortcutsUpdate() {
        GLog.d(TAG, "requestShortcutsUpdate(); mShortcuts: "
                + TextUtils.join(",", mShortcuts));
        List<Integer> shortcutIds = mShortcuts.stream()
                .flatMap((Function<Shortcut, Stream<Integer>>) shortcut ->
                        Stream.of(shortcut.getId()))
                .collect(Collectors.toList());
        mModeManager.requestUpdate(shortcutIds);
    }

    private void updateShortcutsBundleAfterColdBoot() {
        GLog.d(TAG, "updateShortcutsBundleAfterColdBoot(); mIsColdBoot: " +
                mIsColdBoot + ", mPagesInitialized: " + mPagesInitialized);
        if (mIsColdBoot.get() && mPagesInitialized) {
            mIsColdBoot.set(false);
            mModeManager.updateShortcutsBundle(mShortcuts, CarInMotionManager.getInstance().isCarInMotion());
        }
    }

    private void updateShortcutBundleIfNeeded(int id) {
        if (mIsAppStopped.get()) {
            return;
        }
        GLog.d(TAG, "updateShortcutBundleIfNeeded(); id: " + id);
        Bundle bundle = mShortcutCommon.getShortcutBundle(id);
        if (!bundle.getBoolean(EXTRA_SHORTCUT_RECOVERY_MODE)) {
            mShortcuts.stream()
                    .filter(shortcut -> shortcut.getId() == id)
                    .findFirst()
                    .ifPresent(shortcut -> {
                        if (shortcut.isNeedToUpdateBundle()) {
                            shortcut.setBundle(bundle);
                            shortcut.setNeedToUpdateBundle(false);
                            mLauncherServiceProxy.updateShortcutBundle(id, bundle);
                        }
                    });
        }
    }

    private final VehiclePowerServiceManagerHelper.VehiclePowerServiceListener mVehiclePowerServiceListener =
            state -> {
                GLog.d(TAG, "state = " + state);
                switch (state) {
                    case VPM_ON_APP_START:
                        mIsColdBoot.set(true);
                        mIsAppStopped.set(false);
                        break;

                    case VPM_ON_APP_RESUME:
                    case VPM_ON_APP_RESTART:
                        mIsAppStopped.set(false);
                        CompletableFuture<Void> future = updateShortcutsList()
                                .thenRunAsync(this::requestShortcutsUpdate, mMainThreadExecutor);
                        mDisposableContainer.add(future);
                        mShortcutUpdatesTimeoutController.startCountingUpdateTimeout();
                        break;

                    default:
                        mShortcutUpdatesTimeoutController.destroy();
                        mIsAppStopped.set(true);
                        mShortcutCommon.clearRemovedUnsyncedShortcutIds();
                        break;
                }
            };

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView(); context = " + this);
        super.onDestroyView();
        GLog.d(TAG, "onDestroyView(); mCarInMotionListener = " + mCarInMotionListener);
        CarInMotionManager.getInstance().remove(mCarInMotionListener);
        mDisposableContainer.dispose();
        mOnAccountInitializedListener.destroy();
        mLauncherServiceProxy.unregisterOnAccountInitializedListener(mOnAccountInitializedListener);
        mShortcutUpdatesListener.destroy();
        mLauncherServiceProxy.unregisterOnShortcutUpdatesListener(mShortcutUpdatesListener);
        if (mSubscribePagesUpdateInteractor != null) {
            mSubscribePagesUpdateInteractor.unsubscribeUpdate(mOnPagesUpdatedCallback);
        }
        VehiclePowerServiceManagerHelper.getInstance()
                .unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
        mShortcutUpdatesTimeoutController.destroy();
    }

    @Override
    public boolean isFullScreenSupported() {
        return false;
    }

    static class ShortcutsItemDecoration extends RecyclerView.ItemDecoration {
        private final Context mContext;
        private final WidgetSize mWidgetSize;
        private final int mColumnsCount;

        ShortcutsItemDecoration(Context context, WidgetSize widgetSize) {
            mContext = context;
            mWidgetSize = widgetSize;
            mColumnsCount = defineColumnsCount(widgetSize);
        }

        private int defineColumnsCount(WidgetSize widgetSize) {
            int res = widgetSize == H100_W33 || widgetSize == H50_W50 ?
                    R.integer.shortcut_widget_span_count_small :
                    R.integer.shortcut_widget_span_count_default;

            return mContext.getResources().getInteger(res);
        }

        @Override
        public void getItemOffsets(Rect outRect, View view, RecyclerView parent,
                                   RecyclerView.State state) {
            int itemPosition = ((RecyclerView.LayoutParams) view.getLayoutParams())
                    .getViewAdapterPosition();
            setItemLeftMargin(itemPosition, outRect);
            setItemTopMargin(itemPosition, outRect);
        }

        private void setItemLeftMargin(int itemPosition, Rect outRect) {
            int leftRes = itemPosition % mColumnsCount == 0 ?
                    R.dimen.widget_shortcut_first_column_margin_start :
                    R.dimen.widget_shortcut_horizontal_space_between_items;

            if (mWidgetSize == H100_W33 || mWidgetSize == H50_W50) {
                leftRes = itemPosition % mColumnsCount == 0 ?
                        R.dimen.widget_shortcut_custom_first_column_margin_start :
                        R.dimen.widget_shortcut_custom_horizontal_space_between_items;
            }

            boolean isRightToLeft = TextUtils.getLayoutDirectionFromLocale(Locale.getDefault())
                    == View.LAYOUT_DIRECTION_RTL;
            int margin = mContext.getResources().getDimensionPixelSize(leftRes);
            if (isRightToLeft) {
                outRect.right = margin;
            } else {
                outRect.left = margin;
            }
        }

        private void setItemTopMargin(int itemPosition, Rect outRect) {
            int topRes;
            if (itemPosition < mColumnsCount) {
                topRes = R.dimen.widget_shortcut_first_row_margin_top;
            } else {
                topRes = R.dimen.widget_shortcut_vertical_space_between_items;
            }
            outRect.top = mContext.getResources().getDimensionPixelSize(topRes);
        }
    }

    public interface OnManageShortcutsCloseListener {
        void onManagePageClosed();
    }
}
