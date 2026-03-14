/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.fragments;

import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.PageAdapter;
import com.mitsubishielectric.ahu.appdrawer.controllers.reminder.ReminderController;
import com.mitsubishielectric.ahu.appdrawer.data.RemoteOnApplicationChangeListener;
import com.mitsubishielectric.ahu.appdrawer.listeners.AdapterItemClickListener;
import com.mitsubishielectric.ahu.appdrawer.utils.BackgroundHandler;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.AppsGridLayoutManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.GridSpacingItemDecoration;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnAllApplicationChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public final class RecentFragment extends BaseTabFragment {
    private static final String TAG = RecentFragment.class.getSimpleName();

    private PageAdapter mAppsAdapter;
    private GridSpacingItemDecoration mGridSpacingItemDecoration;
    private final List<R1LApplication> mAllApplications = new CopyOnWriteArrayList<>();
    private final List<String> mRecentApplicationsPackageList = new CopyOnWriteArrayList<>();
    private final Handler mH = new Handler(Looper.getMainLooper());
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;
    private IOnAllApplicationsChangeListener mOnAllApplicationChangeListener;
    private IOnApplicationsChangeListener mOnRecentApplicationChangeListener;

    private ReminderController mRemindController;
    private BiConsumer<List<String>, String> mOnRecentAppChangeRemoteListener;
    private BiConsumer<List<R1LApplication>, String> mOnAllAppChangeRemoteListener;
    private AdapterItemClickListener mItemClickListener;

    private List<R1LApplication> buildAdapterData() {
        List<R1LApplication> recentAppsList = new ArrayList<>();
        for (String recentName : mRecentApplicationsPackageList) {
            for (R1LApplication app : mAllApplications) {
                if (app.getPackageName().equals(recentName)) {
                    recentAppsList.add(app);
                    break;
                }
            }
        }
        return recentAppsList;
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

        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            subscribeOnApplicationsChangeListener();
            mH.post(this::checkVisibleReminderView);
        };
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.recent_fragment, container, false);

        populateReminderView(view);
        initRecyclerView(view, savedInstanceState);
        initReminderController(view);

        BackgroundHandler.getInstance().post(() -> {
            AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
        });
        return view;
    }

    private void subscribeOnApplicationsChangeListener() {
        GLog.d(TAG, "subscribeOnApplicationsChangeListener");
        if (mAppDrawerService != null) {
            try {
                initRecentApplicationChangeListener();
                mAppDrawerService.subscribeOnRecentApplicationsChanged(
                        mOnRecentApplicationChangeListener);
                initAllApplicationChangeListener();
                mAppDrawerService.subscribeOnAllApplicationsChanged(
                        mOnAllApplicationChangeListener);
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in subscribeOnApplicationsChangeListener()");
            }
        }
    }

    private void initAllApplicationChangeListener() {
        mOnAllAppChangeRemoteListener = (applications, lastModifiedItem) -> mH.post(() -> {
            if (applications != null) {
                mAllApplications.clear();
                mAllApplications.addAll(applications.stream().filter(R1LApplication::isAvailable)
                        .collect(Collectors.toList()));
                if (lastModifiedItem != null) {
                    String lastModifiedItemPackage = Utils.getApplicationPackageByUniqueName(
                            mAllApplications, lastModifiedItem);
                    if (mRecentApplicationsPackageList.contains(lastModifiedItemPackage)) {
                        GLog.d(TAG, "updateAllAppsInternal: lastModifiedItemPackage = " +
                                lastModifiedItemPackage);
                        updateAdapterDataInternal(buildAdapterData(), lastModifiedItem);
                    }
                } else {
                    updateAdapterDataInternal(buildAdapterData(), null);
                }
            }
            checkVisibleReminderView();
        });
        mOnAllApplicationChangeListener = new RemoteOnAllApplicationChangeListener(
                mOnAllAppChangeRemoteListener);
    }

    private void initRecentApplicationChangeListener() {
        mOnRecentAppChangeRemoteListener = (names, lastModifiedItemPackage) -> mH.post(() -> {
            GLog.d(TAG, "onRecentAppChanged: lastModifiedItemPackage = " +
                    lastModifiedItemPackage);
            mRecentApplicationsPackageList.clear();
            mRecentApplicationsPackageList.addAll(names);

            updateAdapterDataInternal(buildAdapterData(), null);
            checkVisibleReminderView();
        });
        mOnRecentApplicationChangeListener = new RemoteOnApplicationChangeListener(
                mOnRecentAppChangeRemoteListener);
    }

    @Override
    public void onDestroyView() {
        unsubscribeOnApplicationsChangeListener();

        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
        }

        mRemindController.clearView();
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        mOnRecentAppChangeRemoteListener = null;
        mOnAllAppChangeRemoteListener = null;
        if (mItemClickListener != null) {
            mItemClickListener.clear();
        }
        mOnAppDrawerServiceReadyListener = null;
        super.onDestroy();
    }

    private void unsubscribeOnApplicationsChangeListener() {
        GLog.d(TAG, "unsubscribeOnApplicationsChangeListener");
        if (mAppDrawerService != null) {
            try {
                mAppDrawerService.unsubscribeOnRecentApplicationsChanged(
                        mOnRecentApplicationChangeListener);
                mAppDrawerService.unsubscribeOnAllApplicationsChanged(
                        mOnAllApplicationChangeListener);
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in unsubscribeOnApplicationsChangeListener()");
            }
        }
    }

    @Override
    protected boolean isFragmentScrollable() {
        return false;
    }

    @Override
    public void onPause() {
        super.onPause();
        ItemIteratorController iic = getItemIteratorController();
        if (iic != null) {
            iic.unSelectAndUnsubscribe();
        }
    }

    private void populateReminderView(@NonNull View view) {
        TextView longReminderTextView = view.findViewById(R.id.fragment_long_reminder);
        longReminderTextView.setText(view.getContext().getResources()
                .getString(hmi.common.resources.R.string.app_drawer_no_recent_apps));
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mAppsAdapter != null) {
            mAppsAdapter.notifyDataSetChanged();
            checkVisibleReminderView();
        }
    }

    protected void initRecyclerView(View view, Bundle savedInstanceState) {
        super.initRecyclerView(view, savedInstanceState);
        initItemDecoration();
        ((SimpleItemAnimator) getRecyclerView().getItemAnimator()).setSupportsChangeAnimations(false);
    }

    @Override
    protected void initLayoutManager(Bundle savedInstanceState) {
        super.initLayoutManager(savedInstanceState);
        ((AppsGridLayoutManager) getLayoutManager()).enableScroll(false);
    }

    @Override
    protected void initAdapter(View view) {
        if (mAppsAdapter == null) {
            mAppsAdapter = new PageAdapter(new Handler(), PageAdapter.AdapterType.RECENTS);
            updateAdapterDataInternal(buildAdapterData(), null);
        }
        setPageAdapter(mAppsAdapter);

        mAppsAdapter.setItemIteratorController(getItemIteratorController());

        mItemClickListener = new AdapterItemClickListener(getContext(),
                getItemIteratorController(), mAppsAdapter);
        mAppsAdapter.setClickListener(mItemClickListener);
    }

    private void initItemDecoration() {
        final Resources resources = getResources();
        final int marginEnd = resources.getDimensionPixelSize(R.dimen.app_grid_item_margin_end);
        final int marginBottom = resources.getDimensionPixelSize(R.dimen.app_grid_item_margin_bottom);
        final int maxNumberOfColumns = resources.getInteger(R.integer.max_number_of_columns);
        mGridSpacingItemDecoration = new GridSpacingItemDecoration(marginEnd, marginBottom, maxNumberOfColumns);
        getRecyclerView().addItemDecoration(mGridSpacingItemDecoration);
    }

    private void checkVisibleReminderView() {
        GLog.d(TAG, "checkVisibleReminderView: ");
        if (mRemindController != null && isAdded()) {
            mRemindController.checkReminder(isFSSReady(mAppDrawerService));
        }
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        if (!isVisibleToUser) {
            ItemIteratorController iic = getItemIteratorController();
            if (iic != null) {
                iic.unSelectAndUnsubscribe();
            }
        }
    }
    @Override
    protected int getStartDistanceOffsetId() {
        return R.dimen.apps_grid_scroller_offset_start;
    }
}
