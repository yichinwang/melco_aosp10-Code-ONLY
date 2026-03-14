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
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.appdrawer.adapters.PageAdapter;
import com.mitsubishielectric.ahu.appdrawer.controllers.ViewSortController;
import com.mitsubishielectric.ahu.appdrawer.controllers.reminder.ReminderController;
import com.mitsubishielectric.ahu.appdrawer.listeners.AdapterItemClickListener;
import com.mitsubishielectric.ahu.appdrawer.utils.BackgroundHandler;
import com.mitsubishielectric.ahu.lib.commonappdrawer.utils.GridSpacingItemDecoration;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnAllApplicationsChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnAllApplicationChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.controllers.ItemIteratorController;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;


/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */

public final class AllAppsFragment extends BaseTabFragment {
    private static final String TAG = AllAppsFragment.class.getSimpleName();
    public static final int MIN_NUMBER_CHAR_TO_SEARCH = 2;

    private PageAdapter mAppsAdapter;
    private ViewSortController mSortViewController;
    private final List<R1LApplication> mAllApplications = new ArrayList<>();
    private SearchFragmentControl mSearchFragmentControl;
    private View mNoResultsFountTextView;
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;
    private Handler mH = new Handler(Looper.getMainLooper());
    private IOnAllApplicationsChangeListener mOnAllApplicationChangeListener;
    private View mSearchView;
    private RecyclerView.AdapterDataObserver mAdapterDataObserver;
    private GridSpacingItemDecoration mDecoration;
    private ReminderController mRemindController;
    private BiConsumer<List<R1LApplication>, String> mOnAllAppChangeRemoteListener;
    private AdapterItemClickListener mItemClickListener;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            subscribeOnApplicationsChangeListener();
            mH.post(this::checkVisibleReminderView);
        };
        initOnAllApplicationChangeListener();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.apps_all_fragment, container, false);
        initRecyclerView(view, savedInstanceState);
        initReminderController(view);
        BackgroundHandler.getInstance().post(() -> {
            AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
        });
        return view;
    }

    private void subscribeOnApplicationsChangeListener() {
        if (mAppDrawerService != null) {
            try {
                mAppDrawerService.subscribeOnAllApplicationsChanged(mOnAllApplicationChangeListener);
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in subscribeOnApplicationsChangeListener()");
            }
        }
    }

    private void initOnAllApplicationChangeListener() {
        mOnAllAppChangeRemoteListener = (applications, lastModifiedItem) -> mH.post(() -> {
            GLog.v(TAG, "onAllApplicationSetChanged: " +
                    (applications == null ? null : applications.size()) +
                    ",visible=" + getUserVisibleHint());
            if (applications != null) {
                mAllApplications.clear();
                for (R1LApplication app : applications) {
                    if (app.isAppAllowedForTabAll(ApplicationSupport.PACKAGE_AA_MEDIA,
                            ApplicationSupport.PACKAGE_CP_MEDIA) && app.isAvailable()) {
                        mAllApplications.add(app);
                    }
                }
                updateAdapterDataInternal(mAllApplications, lastModifiedItem);
            }
        });
        mOnAllApplicationChangeListener = new RemoteOnAllApplicationChangeListener(
                mOnAllAppChangeRemoteListener);

    }

    @Override
    public void onDestroyView() {
        RecyclerView recyclerView = getRecyclerView();
        if (recyclerView != null) {
            recyclerView.removeItemDecoration(mDecoration);
        }

        if (mSearchView != null) {
            mSearchView.setOnClickListener(null);
        }

        mRemindController.clearView();

        unsubscribeApplicationChangeListener();
        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
        }

        super.onDestroyView();
    }

    private void unsubscribeApplicationChangeListener() {
        if (mAppDrawerService != null) {
            try {
                mAppDrawerService.unsubscribeOnAllApplicationsChanged(mOnAllApplicationChangeListener);
            } catch (RemoteException e) {
                GLog.d(TAG, "Remote exception in unsubscribeApplicationChangeListener");
            }
        }
    }

    @Override
    protected boolean isFragmentScrollable() {
        return true;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (mAppsAdapter != null) {
            mAppsAdapter.notifyDataSetChanged();
            checkVisibleReminderView();
        }

        if (mSortViewController != null && getView() != null) {
            mSortViewController.initViewSortController((ViewGroup) getView());
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        ItemIteratorController iic = getItemIteratorController();
        if (iic != null) {
            iic.unSelectAndUnsubscribe();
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
    protected int getRecyclerViewId() {
        return R.id.content_recycler_view;
    }

    protected void initRecyclerView(View view, Bundle savedInstanceState){
        super.initRecyclerView(view, savedInstanceState);
        initItemDecoration();
    }

    @Override
    protected void initAdapter(View view) {
        if (mAppsAdapter == null) {
            mAppsAdapter = new PageAdapter(new Handler(), PageAdapter.AdapterType.ALLAPPS);
            mItemClickListener = new AdapterItemClickListener(
                    getContext(), getItemIteratorController(), mAppsAdapter);
            mAppsAdapter.setClickListener(mItemClickListener);
            mAppsAdapter.setItemIteratorController(getItemIteratorController());
            mAdapterDataObserver = new RecyclerView.AdapterDataObserver() {
                @Override
                public void onChanged() {
                    super.onChanged();
                    recalculateRangeRecyclerView();
                }

                @Override
                public void onItemRangeChanged(int positionStart, int itemCount) {
                    super.onItemRangeChanged(positionStart, itemCount);
                    recalculateRangeRecyclerView();
                }
            };
            mAppsAdapter.registerAdapterDataObserver(mAdapterDataObserver);
            updateAdapterDataInternal(mAllApplications, null);
        }
        setPageAdapter(mAppsAdapter);
        if (mSortViewController == null) {
            mSortViewController = new ViewSortController((ViewGroup) view, mDisplayType,
                    mAppsAdapter);
        }
    }

    private void initItemDecoration() {
        final Resources resources = getResources();
        final int marginEnd = resources.getDimensionPixelSize(R.dimen.app_grid_item_margin_end);
        final int marginBottom = resources.getDimensionPixelSize(R.dimen.app_grid_item_margin_bottom);
        final int maxNumberOfColumns = resources.getInteger(R.integer.max_number_of_columns_for_all);
        mDecoration = new GridSpacingItemDecoration(marginEnd, marginBottom, maxNumberOfColumns);
        getRecyclerView().addItemDecoration(mDecoration);
    }

    private void checkVisibleReminderView() {
        if (mRemindController != null && isAdded()) {
            mRemindController.checkReminder(isFSSReady(mAppDrawerService));
        }
    }

    private void initReminderController(View view) {
        if (mRemindController == null) {
            mRemindController = new ReminderController(mAppsAdapter);
            mRemindController.add(ReminderController.EPresentationType.ItemsLoading);
        }
        mRemindController.setView(view);
    }

    @Override
    protected void updateAdapterDataInternal(List<R1LApplication> list, String lastItem) {
        if (list != null && mSortViewController != null) {
            list.sort(mSortViewController.sortAlphabetically());
            super.updateAdapterDataInternal(list, lastItem);
        }
        checkVisibleReminderView();
    }

    private void initSearch(@NonNull View view) {
        mNoResultsFountTextView = view.findViewById(R.id.all_apps_fragment_no_found_text_view);
        mSearchView = view.findViewById(R.id.search_edit_text);
        mSearchView.setOnClickListener(v -> mSearchFragmentControl.openSearchFragment());
    }

    public AllAppsSearchInterface getAllAppsSearchInterface() {
        return s -> {
            if (s.length() >= MIN_NUMBER_CHAR_TO_SEARCH) {
                int numberFilteredItems = mAppsAdapter.filterData(mSortViewController.getFilterByLabel(s));
                if (mNoResultsFountTextView != null) {
                    if (numberFilteredItems == 0) {
                        mNoResultsFountTextView.setVisibility(View.VISIBLE);
                    } else {
                        mNoResultsFountTextView.setVisibility(View.GONE);
                    }
                }
                recalculateRangeRecyclerView();
            } else {
                if (mNoResultsFountTextView != null) {
                    mNoResultsFountTextView.setVisibility(View.GONE);
                }
                updateAdapterDataInternal(mAllApplications, null);
            }
        };
    }

    public void setSearchFragmentControl(SearchFragmentControl searchFragmentControl) {
        mSearchFragmentControl = searchFragmentControl;
    }

    @Override
    public void onDestroy() {
        GLog.d(TAG, "onDestroy: " + this);
        mSearchFragmentControl = null;
        if (mAppsAdapter != null) {
            mAppsAdapter.unregisterAdapterDataObserver(mAdapterDataObserver);
            mAppsAdapter.setClickListener(null);
            mAppsAdapter.setItemIteratorController(null);
            mAppsAdapter = null;
        }

        if (mItemClickListener != null) {
            mItemClickListener.clear();
        }

        if (mSortViewController != null) {
            mSortViewController.onDestroy();
        }
        mOnAllAppChangeRemoteListener = null;
        mOnAppDrawerServiceReadyListener = null;
        super.onDestroy();
    }

    public interface AllAppsSearchInterface {
        void search(String s);
    }


    @Override
    protected int getMaxColumnResId() {
        return R.integer.max_number_of_columns_for_all;
    }

    @Override
    protected int getStartDistanceOffsetId() {
        return R.dimen.apps_grid_scroller_offset_start;
    }
}
