/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.manageshortcuts;

import android.appwidget.AppWidgetManager;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.VehiclePowerServiceManagerHelper;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.DisposableContainer;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.LauncherServiceProxy;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.ShortcutResourceCleaner;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.MainThreadExecutor;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ItemSaver;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.restore.ShortcutRestorer;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutModeManager;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.shortcut.ShortcutsCommon;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.model.CarInMotionManager;
import com.mitsubishielectric.ahu.launcher.presentation.model.LauncherExternalInputManager;
import com.mitsubishielectric.ahu.launcher.presentation.view.base.CommonDialogFragment;
import com.mitsubishielectric.ahu.launcher.presentation.view.choosewidget.ISMServiceConnection;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.Utils;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.notification.NotificationsManager;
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

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H100_W33;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H50_W50;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com) 03.05.2019
 */

public class ManageShortcutsFragment extends CommonDialogFragment {
    public static final String TAG = ManageShortcutsFragment.class.getSimpleName();

    private static final int NO_SELECTED_POSITION = -1;
    private static final int DEFAULT_COLUMN_COUNT = 2;
    private RecyclerView mRecyclerView;
    private ManageShortcutsAdapter mShortcutsAdapter;
    private String mWidgetId;
    private WidgetSize mWidgetSize;
    private View.OnClickListener mCancelClickListener;
    private ShortcutCommon mShortcutCommon;
    private List<Shortcut> mShortcuts;
    private ShortcutResourceCleaner mShortcutResourceCleaner;
    private DisposableContainer mDisposableContainer;
    private ShortcutRestorer mShortcutRestorer;
    private boolean mUserInteractedSave = false;
    private final Utils mUtils = new Utils();
    private DragHelper mDragHelper;
    private DragShadow mDragShadow;
    private ShortcutModeManager mShortcutModeManager;
    private CarInMotionManager mCarInMotionManager;
    private final Set<Integer> mRemovedUnsynchronizedShortcutIds = new HashSet<>();
    private LauncherServiceProxy mLauncherServiceProxy;
    private ItemSaver mItemSaver;
    private ShortcutUpdatesListenerWrapper mShortcutUpdatesListener;
    private LauncherExternalInputManager mLauncherExternalInputManager;
    private final AtomicBoolean mAreUpdated = new AtomicBoolean(false);
    private ShortcutsCommon mShortcutsCommon;
    private Set<Integer> mUpdatedIds = new HashSet<>();
    private List<Integer> mShortcutIds = new ArrayList<>();
    private int mLastSelectedPosition = NO_SELECTED_POSITION;
    private final VehiclePowerServiceManagerHelper mVehiclePowerServiceManagerHelper =
            VehiclePowerServiceManagerHelper.getInstance();
    private final VehiclePowerServiceManagerHelper.VehiclePowerServiceListener mVehiclePowerServiceListener =
            this::onIgnOff;
    private ShortcutUpdatesTimeoutController mShortcutUpdatesTimeoutController;
    private MainThreadExecutor mMainThreadExecutor;
    private ISMServiceConnection mISMServiceConnection;
    private boolean mIsCarInMotion;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        GLog.d(TAG, "onCreate(); context = " + this);
        super.onCreate(savedInstanceState);
        DependencyProvider dependencyProvider = ((LauncherApp) getContext()
                .getApplicationContext()).getDependencyProvider();
        mShortcutCommon = dependencyProvider.getShortcutCommonProvider().get();
        mShortcutResourceCleaner = dependencyProvider.getShortcutResourceCleanerProvider().get();
        mShortcutRestorer = dependencyProvider.getShortcutRestorerProvider().get();
        mShortcutModeManager = dependencyProvider.getShortcutModeManagerProvider().get();
        mCarInMotionManager = CarInMotionManager.getInstance();
        mShortcutsCommon = dependencyProvider.getShortcutsCommonProvider().get();
        mLauncherServiceProxy = dependencyProvider.getLauncherServiceProxyProvider().get();
        mItemSaver = dependencyProvider.getItemSaverProvider().get();
        mShortcutUpdatesListener =
                dependencyProvider.getShortcutUpdatesListenerWrapperProvider().get();
        initExternalInputManager(dependencyProvider);
        mMainThreadExecutor = dependencyProvider.getMainThreadExecutorProvider().get();
        mVehiclePowerServiceManagerHelper.init(getContext().getApplicationContext());
        GLog.d(TAG, "mVehiclePowerServiceManagerHelper.subscribeVehiclePowerService(): " +
                mVehiclePowerServiceListener);
        mVehiclePowerServiceManagerHelper.subscribeVehiclePowerService(mVehiclePowerServiceListener);
        mShortcutUpdatesTimeoutController = dependencyProvider
                .getShortcutUpdatesTimeoutControllerProvider().get();
    }

    private void initExternalInputManager(DependencyProvider dependencyProvider) {
        mLauncherExternalInputManager = dependencyProvider.getExternalInputManagerProvider().get();
        if (getUserVisibleHint()) {
            mLauncherExternalInputManager.setBackExternalButtonCallback(this::processCancelAction);
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        GLog.d(TAG, "mVehiclePowerServiceManagerHelper.subscribeVehiclePowerService(): " +
                mVehiclePowerServiceListener);
        mVehiclePowerServiceManagerHelper.subscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    @Override
    public void onStop() {
        super.onStop();
        GLog.d(TAG, "mVehiclePowerServiceManagerHelper.unsubscribeVehiclePowerService(): " +
                mVehiclePowerServiceListener);
        mVehiclePowerServiceManagerHelper.unsubscribeVehiclePowerService(mVehiclePowerServiceListener);
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView(); context = " + this);
        mDisposableContainer = new DisposableContainer();
        View view = inflater.inflate(R.layout.fragment_manage_shortcuts, container, false);
        mIsCarInMotion = mCarInMotionManager.isCarInMotion();
        addShortcutsUpdateTimeoutListener();
        initWidgetId();
        initWidgetSize();
        getShortcuts(view);
        mISMServiceConnection = new ISMServiceConnection(getContext());
        mISMServiceConnection.setScreenStateListener(isVisible -> {
            if (mDragHelper != null && !isVisible) {
                mDragHelper.stopDrag();
            }
        });
        return view;
    }

    private void initWidgetId() {
        mWidgetId = mShortcutCommon.getWidgetId(getArguments());
        GLog.d(TAG, "initWidgetId(); mWidgetId = " + mWidgetId);
    }

    private void initWidgetSize() {
        mWidgetSize = mShortcutCommon.getWidgetSize(getArguments());
        GLog.d(TAG, "initWidgetSize(); mWidgetSize = " + mWidgetSize);
    }

    private void getShortcuts(View view) {
        GLog.d(TAG, "getShortcuts(); context = " + this);
        addOnShortcutUpdatesListener();
        CompletableFuture<Void> future = mShortcutCommon.getShortcuts(mWidgetId)
                .thenAccept(shortcuts -> {
                    GLog.d(TAG, "getShortcuts(); thenAccept(); getHost(): " + getHost());
                    Handler uiHandler = new Handler(Looper.getMainLooper());
                    boolean resPost = uiHandler.post(() -> {
                        if (isFragmentDestroying()) {
                            GLog.d(TAG, "getShortcuts(): Context is not " +
                                    "available at this moment, " +
                                    "stop init process, cause dialogfragment " +
                                    "in progress of destruction");
                            return;
                        }
                        GLog.d(TAG, "getShortcuts(); Runnable; getHost(): " + getHost() +
                                "; shortcuts = " + shortcuts);
                        mShortcutCommon.removeShortcutsByIds(
                                mRemovedUnsynchronizedShortcutIds, shortcuts);
                        mRemovedUnsynchronizedShortcutIds.clear();
                        mShortcuts = shortcuts;
                        enableEditMode(mShortcuts);
                        initializeCancelClickListener();
                        initializeCancelButton(view);
                        initializeBackButton(view);
                        initializeCloseButton(view);
                        initializeShortcutList(view);
                        initializeDoneButton(view);
                        initDragHelper(view);
                    });
                    GLog.d(TAG, "getShortcuts(); thenAccept(); result of posting Runnable: " +
                            resPost);
                });
        mDisposableContainer.add(future);
        mShortcutUpdatesTimeoutController.startCountingUpdateTimeout();
    }

    private void enableEditMode(List<Shortcut> shortcuts) {
        GLog.d(TAG, "enableEditMode()");
        mShortcutModeManager.enableEditMode(shortcuts, mCarInMotionManager.isCarInMotion());
    }

    private void initializeCancelClickListener() {
        GLog.d(TAG, "initializeCancelClickListener()");
        mCancelClickListener = v -> {
            boolean isVisible = getUserVisibleHint();
            GLog.d(TAG, "CancelClickListener called; isVisible: " + isVisible);
            if (isVisible) {
                processCancelAction();
            }
        };
    }

    private void processCancelAction() {
        GLog.d(TAG, "processCancelAction()");
        mShortcutsAdapter.cancelChanges();
        mUserInteractedSave = true;
        updateShortcutsAndDismiss();
    }

    private void updateShortcutsAndDismiss() {
        GLog.d(TAG, "updateShortcutsAndDismiss()");
        // shortcuts can be deleted and recovered with new ids so we need to update shortcuts
        mShortcutUpdatesTimeoutController.destroy();
        List<Shortcut> shortcuts = mShortcutsAdapter.getShortcuts();
        mShortcutCommon.updateShortcutsAndSave(mWidgetId, shortcuts);
        mShortcutUpdatesListener.destroy();
        mLauncherServiceProxy.unregisterOnShortcutUpdatesListener(mShortcutUpdatesListener);
        dismissAllowingStateLoss();
    }

    private void initializeCancelButton(View view) {
        GLog.d(TAG, "initializeCancelButton()");
        view.findViewById(R.id.manage_shortcuts_cancel_button)
                .setOnClickListener(mCancelClickListener);
    }

    private void initializeBackButton(View view) {
        GLog.d(TAG, "initializeBackButton()");
        View backButton = view.findViewById(R.id.manage_shortcuts_back_button);
        backButton.setOnClickListener(mCancelClickListener);
    }

    private void initializeCloseButton(View view) {
        GLog.d(TAG, "initializeCloseButton()");
        view.findViewById(R.id.manage_shortcuts_close_button)
                .setOnClickListener(mCancelClickListener);
    }

    private void initializeShortcutList(View view) {
        String logString = String.format(Locale.US, "initializeShortcutList(%s)", view);
        GLog.d(LOG_TAG, logString);

        mRecyclerView = view.findViewById(R.id.manage_shortcuts_list);

        boolean hasAlterLayout = getResources().getBoolean(R.bool.manage_shortcuts_alter_layout);
        boolean smallWidgetSize = mWidgetSize == WidgetSize.H50_W50;

        String log = String.format(Locale.US,
                "initializeShortcutList() with smallWidgetSize (%s) and alterLayout (%s)",
                smallWidgetSize, hasAlterLayout);
        GLog.d(LOG_TAG, log);

        if (smallWidgetSize && hasAlterLayout) {
            setAlternativeLayoutParams(mRecyclerView);
        }

        int spanCount = mWidgetSize == H100_W33 || mWidgetSize == H50_W50 ?
                getResources().getInteger(R.integer.shortcut_widget_span_count_small) :
                DEFAULT_COLUMN_COUNT;

        mRecyclerView.setLayoutManager(new ManageShortcutsLayoutManager(getContext(), spanCount));
        mRecyclerView.addItemDecoration(new ShortcutsItemDecoration(spanCount));

        View.OnDragListener dragListener = (dropView, event) -> {
            if (mDragHelper == null) {
                return false;
            }

            DragAndDropLocalState localState = (DragAndDropLocalState) event.getLocalState();

            if (!(localState instanceof DragAndDropLocalState)) {
                GLog.d(TAG, "localState is not an instance of DragAndDropLocalState");
                return false;
            }

            View dragView = localState.getView();

            int action = event.getAction();
            switch (action) {
                case DragEvent.ACTION_DRAG_STARTED:
                    GLog.d(TAG, "ACTION_DRAG_STARTED");
                    mDragHelper.dragStart(dragView);
                    break;
                case DragEvent.ACTION_DRAG_ENTERED:
                    GLog.d(TAG, "ACTION_DRAG_ENTERED");
                    mDragShadow.setDragShadowState(true);
                    dragView.updateDragShadow(mDragShadow);
                    break;
                case DragEvent.ACTION_DRAG_EXITED:
                    GLog.d(TAG, "ACTION_DRAG_EXITED");
                    mDragShadow.setDragShadowState(false);
                    dragView.updateDragShadow(mDragShadow);
                    break;
                case DragEvent.ACTION_DRAG_ENDED:
                    GLog.d(TAG, "ACTION_DRAG_ENDED");
                    mDragHelper.dragEnd(dragView, event.getResult());
                    break;
                case DragEvent.ACTION_DROP:
                    GLog.d(TAG, "ACTION_DROP");
                    mDragHelper.dragDrop(dragView, localState.getPosition(), dropView, event);
                    break;
                default:
                    break;
            }

            return true;
        };

        mShortcutsAdapter = new ManageShortcutsAdapter(mShortcutCommon, mShortcuts,
                mShortcutResourceCleaner, mShortcutRestorer, mWidgetSize, mWidgetId, mItemSaver,
                dragListener,
                new ManageShortcutsAdapter.Listener() {
                    @Override
                    public void onDisabledButtonClicked() {
                        GLog.d(TAG, "onDisabledButtonClicked()");
                        getNavigatorBridge().showDdcPopup(getContext());
                        processCancelAction();
                    }

                    @Override
                    public void onAddShortcutClicked(final int shortcutPosition) {
                        GLog.d(TAG, "onAddShortcutClicked(" + shortcutPosition + ")");
                        mLastSelectedPosition = shortcutPosition;
                        getNavigatorBridge().showChooseShortcut(getActivity().getSupportFragmentManager(),
                                true, mWidgetSize, mWidgetId, shortcutPosition);
                    }

                    @Override
                    public void onDisabledLongButtonClicked() {
                        GLog.d(TAG, "onDisabledLongButtonClicked()");
                        getNavigatorBridge().showDdcPopup(getContext());
                        processCancelAction();
                    }

                    @Override
                    public void onLongClick(View view) {
                        mDragShadow = new DragShadow(view);
                        DragAndDropLocalState localState =
                                new DragAndDropLocalState(view, mRecyclerView.indexOfChild(view));
                        view.startDragAndDrop(null, mDragShadow, localState, 0);
                    }
                });
        mShortcutsAdapter.setIsCarInMotion(CarInMotionManager.getInstance().isCarInMotion());

        mShortcutIds = mShortcuts.stream()
                .flatMap((Function<Shortcut, Stream<Integer>>) shortcut ->
                        Stream.of(shortcut.getId()))
                .collect(Collectors.toList());

        mUpdatedIds = mShortcutIds.stream()
                .filter(mShortcutsCommon::isShortcutUpdated)
                .collect(Collectors.toSet());

        mAreUpdated.set(mUpdatedIds.size() == mShortcutIds.size());

        updateLoadingState();

        mRecyclerView.setAdapter(mShortcutsAdapter);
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

    private void setAlternativeLayoutParams(RecyclerView shortcutsRecyclerView) {
        GLog.d(TAG, "setAlternativeLayoutParams()");
        ConstraintLayout.LayoutParams layoutParams = (ConstraintLayout.LayoutParams) shortcutsRecyclerView.getLayoutParams();
        layoutParams.topMargin = getResources().getDimensionPixelSize(R.dimen.home_manage_shortcuts_list_alter_margin_top);
        layoutParams.leftMargin = getResources().getDimensionPixelSize(R.dimen.home_manage_shortcuts_list_alter_margin_start);

        shortcutsRecyclerView.setLayoutParams(layoutParams);
    }

    private void initializeDoneButton(View view) {
        GLog.d(LOG_TAG, "initializeDoneButton()");
        view.findViewById(R.id.manage_shortcuts_done_button).setOnClickListener(v -> {
            boolean isVisible = getUserVisibleHint();
            GLog.d(LOG_TAG, "onDoneClicked(). isVisible: " + isVisible);
            if (isVisible) {
                mUserInteractedSave = true;
                updateShortcutsAndDismiss();
                NotificationsManager.getInstance().showShortcutsSavedSuccessfullyNotification();
            }
        });
    }

    private void initDragHelper(final View view) {
        GLog.d(LOG_TAG, "initDragHelper()");

        DragHelper.ActionListener actionListener = new DragHelper.ActionListener() {
            @Override
            public void swap(final int source, final int target) {
                mShortcutsAdapter.swapShortcuts(source, target);
            }

            @Override
            public void move(final int source, final int target) {
                mShortcutsAdapter.moveShortcut(source, target);
            }
        };
        DragAnimationHelper animationHelper = getAnimationHelper(view);
        mDragHelper = new DragHelper(mRecyclerView,
                mUtils,
                animationHelper,
                actionListener);
    }

    private DragAnimationHelper getAnimationHelper(final View view) {
        GLog.d(LOG_TAG, "getAnimationHelper()");

        Rect rootRect = new Rect();
        DragAnimationHelper dragAnimationHelper = new DragAnimationHelper(getContext(), rootRect);

        ConstraintLayout rootView = view.findViewById(R.id.fragment_manager_layout);
        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rootView.addView(dragAnimationHelper.getAnimatedView(), 0, layoutParams);

        rootView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                rootView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                rootRect.set(mUtils.getRectOnScreen(rootView));
            }
        });

        return dragAnimationHelper;
    }

    private boolean isFragmentDestroying() {
        return getContext() == null || isRemoving();
    }

    private void addShortcutsUpdateTimeoutListener() {
        GLog.d(TAG, "addShortcutsUpdateTimeoutListener()");
        mShortcutUpdatesTimeoutController.setTimeoutListener(() -> {
                    if (isFragmentDestroying()) {
                        GLog.d(TAG, "addShortcutsUpdateTimeoutListener(): Context is not " +
                                "available at this moment, " +
                                "stop init process, cause dialogfragment " +
                                "in progress of destruction");
                        return;
                    }
                    GLog.d(TAG, "onTimeoutExpired");
                    Handler handler = new Handler(Looper.getMainLooper());
                    handler.post(() -> {
                        List<Integer> shortcutIds = new ArrayList<>(mShortcutIds);
                        shortcutIds.removeAll(mUpdatedIds);
                        GLog.d(TAG, "non-updated ids = " + shortcutIds);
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
                    });
                }
        );
    }

    private void addOnShortcutUpdatesListener() {
        GLog.d(TAG, "addOnShortcutUpdatesListener()");
        mShortcutUpdatesListener
                .setListener(new ShortcutUpdatesListenerWrapper.ShortcutUpdatesListener() {
                    @Override
                    public void onShortcutUpdated(int id) {
                        GLog.d(TAG, String.format(Locale.US,
                                "onShortcutUpdated(); id = %d, , mShortcuts = %s",
                                id, mShortcuts));
                        if (mShortcuts != null) {
                            mShortcutCommon.notifyShortcutViewUpdated(id,
                                    mShortcutsAdapter.getShortcuts(), mShortcutsAdapter);
                        }
                        if (mShortcutIds.contains(id)) {
                            GLog.d(TAG, "onShortcutUpdated(); mShortcutIds.contains(id)");
                            mUpdatedIds.add(id);
                            process();
                        }
                    }

                    @Override
                    public void onShortcutRemoved(int id) {
                        GLog.d(TAG, String.format(Locale.US,
                                "onShortcutRemoved(); id = %d, , mShortcuts = %s",
                                id, mShortcuts));
                        if (mShortcuts != null) {
                            mShortcutsAdapter.onRemoveShortcut(id);
                        } else {
                            mRemovedUnsynchronizedShortcutIds.add(id);
                        }
                        mShortcutIds.remove(Integer.valueOf(id));
                        mUpdatedIds.remove(id);
                        processRemove();
                    }
                });
        mLauncherServiceProxy.registerOnShortcutUpdatesListener(mShortcutUpdatesListener);
    }

    private void process() {
        if (mUpdatedIds.size() == mShortcutIds.size()) {
            GLog.d(TAG, "mUpdatedIds.size() == mShortcutIds.size()");
            mAreUpdated.set(true);
            updateLoadingState();
        }
    }

    private void processRemove() {
        if (mUpdatedIds.size() == mShortcutIds.size()) {
            GLog.d(TAG, "mUpdatedIds.size() == mShortcutIds.size()");
            mAreUpdated.set(true);
            updateLoadingStateAfterRemove();
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        GLog.d(TAG, "setUserVisibleHint: " + isVisibleToUser);
        if (mLauncherExternalInputManager == null) {
            return;
        }
        if (isVisibleToUser) {
            mLauncherExternalInputManager.setBackExternalButtonCallback(this::processCancelAction);
        } else {
            if (mDragHelper != null) {
                mDragHelper.stopDrag();
            }
            mLauncherExternalInputManager.setBackExternalButtonCallback(null);
        }
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView(); context = " + this);
        super.onDestroyView();
        if (!mUserInteractedSave && mShortcutsAdapter != null) {
            GLog.d(TAG, "onDestroyView(); !mUserInteractedSave");
            mShortcutsAdapter.cancelChanges();
            mShortcutUpdatesTimeoutController.destroy();
            List<Shortcut> shortcuts = mShortcutsAdapter.getShortcuts();
            mShortcutCommon.updateShortcutsAndSave(mWidgetId, shortcuts);
        }
        mShortcutUpdatesListener.destroy();
        mLauncherServiceProxy.unregisterOnShortcutUpdatesListener(mShortcutUpdatesListener);
        getNavigatorBridge().onManagePageClosed();
        mDisposableContainer.dispose();
        if (mISMServiceConnection != null) {
            mISMServiceConnection.setScreenStateListener(null);
            mISMServiceConnection.destroy();
            mISMServiceConnection = null;
        }
    }

    @Override
    protected void carInMotionUpdateUi(boolean isCarInMotion) {
        String logString = String.format(Locale.US, "carInMotionUpdateUi(%b)", isCarInMotion);
        GLog.d(LOG_TAG, logString);

        if (isCarInMotion && mDragHelper != null && mDragHelper.isDragged()) {
            mDragHelper.stopDrag();
        }

        if (getView() != null && mShortcutsAdapter != null) {
            getView().post(() -> {
                GLog.d(TAG, "carInMotionUpdateUi(); post");
                mShortcutsAdapter.setIsCarInMotion(isCarInMotion);
                mShortcutsAdapter.notifyDataSetChanged();
            });
        }

        if (mIsCarInMotion != isCarInMotion) {
            GLog.d(TAG, String.format(Locale.US,
                    "carInMotion was changed; old state (%b), new state (%b)",
                    mIsCarInMotion, isCarInMotion));
            mIsCarInMotion = isCarInMotion;
            Handler handler = new Handler(Looper.getMainLooper());
            handler.post(() -> {
                if (mShortcuts != null && getUserVisibleHint()) {
                    GLog.d(TAG, "carInMotionUpdateUi(); mShortcuts != null");
                    mShortcutModeManager.updateCarInMotion(mShortcuts, isCarInMotion);
                }
            });
        }
    }

    private void onIgnOff(VehiclePowerServiceManagerHelper.VehiclePowerServiceState state) {
        mMainThreadExecutor.execute(() -> {
            GLog.d(TAG, "onPowerStateChange(): state = " + state);
            if (state == VehiclePowerServiceManagerHelper.VehiclePowerServiceState
                    .VPM_ON_APP_STOP && !mUserInteractedSave) {
                GLog.d(TAG, "VPM_ON_APP_STOP && !mUserInteractedSave");
                processCancelAction();
            }
        });
    }

    public void onShortcutChosen(int id) {
        GLog.d(TAG, String.format(Locale.US, "onShortcutChosen(); id = %d; position = %d",
                id, mLastSelectedPosition));

        if (id == AppWidgetManager.INVALID_APPWIDGET_ID ||
                mShortcutCommon.isShortcutBundleEmpty(id)) {
            GLog.d(TAG, "onChooseShortcut(); invalid id or empty parcel");
            return;
        }
        if (mLastSelectedPosition == NO_SELECTED_POSITION) {
            return;
        }
        Bundle bundle = mShortcutCommon.getShortcutBundle(id);
        Shortcut shortcut = new Shortcut(id, mLastSelectedPosition, bundle);
        mShortcuts.add(shortcut);
        mShortcutsAdapter.notifyItemChanged(shortcut.getPosition());
        mShortcutModeManager.updateCarInMotion(shortcut, mCarInMotionManager.isCarInMotion());
        mLastSelectedPosition = NO_SELECTED_POSITION;
    }

    @Override
    protected void finishDragAndDrop() {
        if (mRecyclerView != null) {
            mRecyclerView.cancelDragAndDrop();
        }
    }
}
