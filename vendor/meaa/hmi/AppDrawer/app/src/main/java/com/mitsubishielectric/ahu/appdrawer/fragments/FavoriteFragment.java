/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.content.res.Resources;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.PageAdapter;
import com.mitsubishielectric.ahu.appdrawer.controllers.reminder.ReminderController;
import com.mitsubishielectric.ahu.appdrawer.data.RemoteOnApplicationChangeListener;
import com.mitsubishielectric.ahu.appdrawer.dragandrop.DragAnimationHelper;
import com.mitsubishielectric.ahu.appdrawer.dragandrop.DragHelper;
import com.mitsubishielectric.ahu.appdrawer.listeners.AdapterItemClickListener;
import com.mitsubishielectric.ahu.appdrawer.utils.BackgroundHandler;
import com.mitsubishielectric.ahu.hmi.common.utils.JudgementTypeUtil;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.GridSpacingItemDecoration;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnAllApplicationChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnStateChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public final class FavoriteFragment extends BaseTabFragment {
    private static final String TAG = FavoriteFragment.class.getSimpleName();

    private static EJudgmentType JUDGMENT_TYPE;

    private IJudgmentListener mCarInMotionStateChangeListener;
    private DdControlServiceManager mDdControlServiceManager;

    private PageAdapter mAppsAdapter;
    private DragHelper mDragHelper;
    private final Utils mUtils = new Utils();
    private final List<R1LApplication> mAllApps = new CopyOnWriteArrayList<>();
    private final List<String> mFavouriteApplicationsPackageNames = new CopyOnWriteArrayList<>();
    private final Handler mH = new Handler(Looper.getMainLooper());
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;

    private IOnAllApplicationsChangeListener mOnAllApplicationChangeListener;
    private IOnApplicationsChangeListener mOnFavouriteApplicationChangeListener;
    private BiConsumer<List<String>, String> onAppStateChangeRemoteListener;
    private BiConsumer<List<R1LApplication>, String> onAllApplicationChangeRemoteListener;

    private void updateAllAppsInternal(List<R1LApplication> list, String lastModifiedItem) {
        if (list == null) {
            return;
        }

        mAllApps.clear();
        mAllApps.addAll(list.stream().filter(R1LApplication::isAvailable)
                .collect(Collectors.toList()));

        if (lastModifiedItem != null) {
            String lastModifiedItemPackage =
                    Utils.getApplicationPackageByUniqueName(mAllApps, lastModifiedItem);
            if (mFavouriteApplicationsPackageNames.contains(lastModifiedItemPackage)) {
                GLog.d(TAG, "updateAllAppsInternal: lastModifiedItemPackage = " +
                        lastModifiedItemPackage);
                updateAdapterDataInternal(buildAdapterData(), lastModifiedItem);
            }
        } else {
            updateAdapterDataInternal(buildAdapterData(), null);
        }
        checkVisibleReminderView();
    }

    private void updateFavoriteAppsInternal(List<String> list, String lastModifiedItemPackage) {
        GLog.d(TAG, "updateFavoriteAppsInternal: lastModifiedItemPackage = " +
                lastModifiedItemPackage);
        if (list == null) {
            return;
        }
        mFavouriteApplicationsPackageNames.clear();
        mFavouriteApplicationsPackageNames.addAll(list);

        String lastModifiedItemUniqueName =
                Utils.getApplicationUniqueNameByPackage(mAllApps, lastModifiedItemPackage);
        updateAdapterDataInternal(buildAdapterData(),lastModifiedItemUniqueName);
        checkVisibleReminderView();
    }

    private RecyclerView.AdapterDataObserver mObserver;
    private PlatformServicesManager.ServiceStateChangedCallback mServiceStateChangedCallback;
    private RemoteOnStateChangeListener.OnStateChangeListener mOnStateChangeListener;
    private GridSpacingItemDecoration mDecoration;
    private boolean mIsCarInMotion;
    private AdapterItemClickListener mItemClickListener;
    private ReminderController mRemindController;

    private List<R1LApplication> buildAdapterData() {
        List<R1LApplication> favoriteApps = new ArrayList<>();
        for (String favoriteAppPackage : mFavouriteApplicationsPackageNames) {
            for (R1LApplication app : mAllApps) {
                if (app.getPackageName().equals(favoriteAppPackage)) {
                    favoriteApps.add(app);
                    break;
                }
            }
        }
        return favoriteApps;
    }

    private void initReminderController(View view) {
        if (mRemindController == null) {
            mRemindController = new ReminderController(mAppsAdapter);
            mRemindController.add(ReminderController.EPresentationType.ItemsLoading);
            mRemindController.add(ReminderController.EPresentationType.NoItems);
        }
        mRemindController.setView(view);
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GLog.d(TAG, "onCreate()");
        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            subscribeOnApplicationsChangeListener();
            mH.post(this::checkVisibleReminderView);
        };
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        GLog.d(TAG, "onCreateView()");

        final View view = inflater.inflate(R.layout.favorite_fragment, container, false);
        initRecyclerView(view, savedInstanceState);
        BackgroundHandler.getInstance().post(this::subscribeListeners);
        GLog.d(TAG, "onCreateView: " + this);
        return view;
    }

    private void subscribeListeners() {
        if (mOnAppDrawerServiceReadyListener == null) {
            GLog.d(TAG, "mOnAppDrawerServiceReadyListener is not initialized, " +
                    "can't subscribe listeners");
            return;
        }

        subscribeCarInMotionStateListener();
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
    }

    private void subscribeOnApplicationsChangeListener() {
        GLog.d(TAG, "subscribeOnApplicationsChangeListener: " + mAppDrawerService);
        if (mAppDrawerService != null) {
            try {
                initOnFavoriteChangeListener();
                mAppDrawerService.subscribeOnFavouriteApplicationsChanged(mOnFavouriteApplicationChangeListener);
                initOnAllApplicationChangeListener();
                mAppDrawerService.subscribeOnAllApplicationsChanged(mOnAllApplicationChangeListener);
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in subscribeOnApplicationsChangeListener");
            }
        }
    }

    private void initOnFavoriteChangeListener() {
        onAppStateChangeRemoteListener = (packageNames, lastModifiedItemPackage) -> {
            mH.post(() -> updateFavoriteAppsInternal(packageNames, lastModifiedItemPackage));
        };
        mOnFavouriteApplicationChangeListener = new RemoteOnApplicationChangeListener(
                onAppStateChangeRemoteListener);
    }

    private void initOnAllApplicationChangeListener() {
        onAllApplicationChangeRemoteListener = (applications, lastModifiedItem) -> {
            mH.post(() -> updateAllAppsInternal(applications, lastModifiedItem));
        };
        mOnAllApplicationChangeListener = new RemoteOnAllApplicationChangeListener(
                onAllApplicationChangeRemoteListener);
    }

    private void unsubscribeOnApplicationsChangeListener() {
        GLog.d(TAG, "unsubscribeOnApplicationsChangeListener: " + mAppDrawerService);
        if (mAppDrawerService != null) {
            try {
                mAppDrawerService.unsubscribeOnAllApplicationsChanged(mOnAllApplicationChangeListener);
                mAppDrawerService.unsubscribeOnFavouriteApplicationsChanged(mOnFavouriteApplicationChangeListener);
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in unsubscribeOnApplicationsChangeListener");
            }
        }
    }

    private void initDragHelper(final View view) {
        GLog.d(TAG, "initDragHelper()");
        if (mDragHelper != null) {
            return;
        }
        DragHelper.ActionListener actionListener = new DragHelper.ActionListener() {
            @Override
            public void swap(final int source, final int target) {
                mAppsAdapter.swapItems(view, source, target);
            }

            @Override
            public void move(final int source, final int target) {
                mAppsAdapter.moveItem(view, source, target);
            }
        };
        DragAnimationHelper animationHelper = getAnimationHelper(view);
        mDragHelper = new DragHelper((GridLayoutManager) getLayoutManager(),
                mUtils,
                animationHelper,
                actionListener);
        mAppsAdapter.setDragHelper(mDragHelper);
    }

    private DragAnimationHelper getAnimationHelper(final View view) {
        GLog.d(TAG, "getAnimationHelper()");

        Rect rootRect = new Rect();
        DragAnimationHelper dragAnimationHelper = new DragAnimationHelper(getContext(), rootRect);

        ConstraintLayout rootView = view.findViewById(R.id.root_view);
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

    @Override
    public void onPause() {
        GLog.d(TAG, "onPause()");

        super.onPause();
        ItemIteratorController iic = getItemIteratorController();
        if (iic != null) {
            iic.unSelectAndUnsubscribe();
        }
        if (mAppsAdapter != null) {
            mAppsAdapter.cancelDragEvent();
        }
    }

    @Override
    public void onResume() {
        GLog.d(TAG, "onResume()");

        super.onResume();
        if (mAppsAdapter != null) {
            mAppsAdapter.notifyDataSetChanged();
            checkVisibleReminderView();
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        String logString = String.format(Locale.US, "setUserVisibleHint(%b)", isVisibleToUser);
        GLog.d(TAG, logString);

        super.setUserVisibleHint(isVisibleToUser);
        if (!isVisibleToUser) {
            ItemIteratorController iic = getItemIteratorController();
            if (iic != null) {
                iic.unSelectAndUnsubscribe();
            }
        }
    }

    @Override
    public void onDestroyView() {
        GLog.d(TAG, "onDestroyView: " + this);
        RecyclerView recyclerView = getRecyclerView();
        if (recyclerView != null) {
            recyclerView.removeItemDecoration(mDecoration);
        }
        unsubscribeCarInMotionStateListener();
        unsubscribeOnApplicationsChangeListener();
        mRemindController.clearView();

        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
        }

        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        GLog.d(TAG, "onDestroy: ");
        if (mAppsAdapter != null) {
            mAppsAdapter.unregisterAdapterDataObserver(mObserver);
            mAppsAdapter.setClickListener(null);
            mAppsAdapter.setItemIteratorController(null);
            mAppsAdapter.setDragHelper(null);
            mAppsAdapter = null;
        }

        if (mItemClickListener != null) {
            mItemClickListener.clear();
            mItemClickListener = null;
        }

        if (mDragHelper != null) {
            mDragHelper.clear();
            mDragHelper = null;
        }

        mOnStateChangeListener = null;
        mCarInMotionStateChangeListener = null;
        mServiceStateChangedCallback = null;
        onAppStateChangeRemoteListener = null;
        onAllApplicationChangeRemoteListener = null;
        mOnAppDrawerServiceReadyListener = null;

        super.onDestroy();
    }

    @Override
    protected boolean isFragmentScrollable() {
        return true;
    }

    private void populateReminderView(@NonNull View view) {
        TextView longReminderTextView = view.findViewById(R.id.fragment_long_reminder);
        String string = getResources().getString(
                hmi.common.resources.R.string.app_drawer_favorite_reminder_long);
        longReminderTextView.setText(string);
    }

    private void initItemDecoration() {
        final Resources resources = getResources();
        final int marginEnd = resources.getDimensionPixelSize(R.dimen.app_favorite_grid_item_margin_end);
        final int marginBottom = resources.getDimensionPixelSize(R.dimen.app_favorite_grid_item_margin_bottom);
        final int paddingEnd = resources.getDimensionPixelSize(R.dimen.app_favorite_grid_item_padding_end);
        final int paddingBottom = resources.getDimensionPixelSize(R.dimen.app_favorite_grid_item_padding_bottom);
        final int maxNumberOfColumns = resources.getInteger(R.integer.max_number_of_columns);
        mDecoration = new GridSpacingItemDecoration(marginEnd, marginBottom, paddingEnd,
                paddingBottom, maxNumberOfColumns);
        getRecyclerView().addItemDecoration(mDecoration);
    }

    private void initCarInMotion() {
        if (mCarInMotionStateChangeListener == null) {
            mOnStateChangeListener = eRestrictionState ->
                    onCarInMotionStateChanged(eRestrictionState == ERestrictionState.RESTRICTED);
            mCarInMotionStateChangeListener = new RemoteOnStateChangeListener(mOnStateChangeListener);
        }
    }

    private void onCarInMotionStateChanged(boolean isCarInMotion) {
        mIsCarInMotion = isCarInMotion;
        if (mAppsAdapter != null) {
            mAppsAdapter.onCarInMotionStateChanged(isCarInMotion);
        }
    }

    @Override
    protected void initAdapter(View view) {
        GLog.d(TAG, "initAdapter()");

        if (mAppsAdapter == null) {
            GLog.d(TAG, "initAdapter(): create FavoritesAdapter");
            mAppsAdapter = new PageAdapter(new Handler(), PageAdapter.AdapterType.FAVORITES);
            mItemClickListener = new AdapterItemClickListener(
                    getContext(), getItemIteratorController(), mAppsAdapter);
            mAppsAdapter.setClickListener(mItemClickListener);
            mAppsAdapter.enableReorganization(true);
            mAppsAdapter.onCarInMotionStateChanged(mIsCarInMotion);
            mAppsAdapter.setItemIteratorController(getItemIteratorController());
            mObserver = new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    recalculateRangeRecyclerView();
                }

                @Override
                public void onItemRangeChanged(int positionStart, int itemCount) {
                    recalculateRangeRecyclerView();
                }

            };
            mAppsAdapter.registerAdapterDataObserver(mObserver);
            updateAdapterDataInternal(buildAdapterData(), null);
        }
        setPageAdapter(mAppsAdapter);
    }

    @Override
    protected void initRecyclerView(View view, Bundle savedInstanceState) {
        super.initRecyclerView(view, savedInstanceState);
        initItemDecoration();
        initDragHelper(view);
        initReminderController(view);
        populateReminderView(view);
        ((SimpleItemAnimator) getRecyclerView().getItemAnimator()).setSupportsChangeAnimations(false);
    }

    private void checkVisibleReminderView() {
        //UI thread only
        GLog.d(TAG, "checkVisibleReminderView()");
        if (mRemindController != null && isAdded()) {
            mRemindController.checkReminder(isFSSReady(mAppDrawerService));
        }
    }

    private void subscribeCarInMotionStateListener() {
        GLog.d(TAG, "subscribeCarInMotionStateListener()");

        JUDGMENT_TYPE = JudgementTypeUtil.chooseJudgmentType();
        initServiceStateChangedCallback();
        PlatformServicesManager platformServicesManager = getPlatformServiceManger();
        platformServicesManager.subscribeDriverDistractionControlService(mServiceStateChangedCallback);
    }

    private PlatformServicesManager getPlatformServiceManger() {
        return PlatformServicesManagerProvider.getInstance().getPlatformServicesManager();
    }

    private void initServiceStateChangedCallback() {
        if (mServiceStateChangedCallback == null) {
            GLog.d(TAG, "mServiceStateChangedCallback");
            mServiceStateChangedCallback = binder -> {
                GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager");
                if (binder != null) {
                    DdControlServiceManager.setBinder(binder);
                    initCarInMotion();
                    try {
                        mDdControlServiceManager = DdControlServiceManager.getInstance();
                        mDdControlServiceManager.subscribe(JUDGMENT_TYPE, mCarInMotionStateChangeListener);
                        GLog.d(TAG, "Attempt to subscribe to DdControlServiceManager: success");
                    } catch (RemoteException e) {
                        GLog.d(TAG, "Failed to subscribe to DdControlServiceManager");
                    }
                }
            };
        }
    }

    private void unsubscribeCarInMotionStateListener() {
        GLog.d(TAG, "unsubscribeCarInMotionStateListener()");

        if (mDdControlServiceManager != null && mCarInMotionStateChangeListener != null) {
            try {
                mDdControlServiceManager.unsubscribe(JUDGMENT_TYPE, mCarInMotionStateChangeListener);
                GLog.d(TAG, "unsubscribeCarInMotionStateListener() => success");
                mDdControlServiceManager = null;
            } catch (RemoteException e) {
                GLog.d(TAG, "unsubscribeCarInMotionStateListener() => failed");
            }
        }
        PlatformServicesManager platformServicesManager = getPlatformServiceManger();
        platformServicesManager.unsubscribe(mServiceStateChangedCallback);
    }

    @Override
    protected int getStartDistanceOffsetId() {
        return R.dimen.apps_grid_scroller_offset_start;
    }
}