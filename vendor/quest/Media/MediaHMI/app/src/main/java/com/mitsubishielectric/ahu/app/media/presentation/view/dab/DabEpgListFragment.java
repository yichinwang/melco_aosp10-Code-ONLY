/**
 * @file       DabEpgListFragment.java
 * @brief      This file contains implementation of Dab EPG List fragment
 * @copyright  COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Anjana S
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabEpgListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for DabEPGListFragment class.
 *        DabEPGListFragment class contains the implementations of Dab EPG List
 */
public class DabEpgListFragment extends MediaBaseFragment implements ScrollBarFragment
        .ScrollFragmentInteractionListener, ListPageScrollerFragment.ScrollFragmentInteractionListener,
        View.OnClickListener, IRadioMetadataView {

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of FastScroll RecyclerView to show the list.
     */
    private FastScrollRecyclerView mRecyclerViewEpgList;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mScreenDensityTpol = false;

    /**
     * Variable to store context
     */
    private Context mContext;

    /**
     * Variable to store time format.
     */
    private int mTimeFormat = MediaConstants.TimeFormat.TIME_FORMAT_12;

    /**
     * Instance of Fragment log
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to store object of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Constraint layout for EPG list container
     */
    private ConstraintLayout mConstraintLayoutEpgListContainer;

    /**
     * Constraint layout for no items container
     */
    private ConstraintLayout mConstraintLayoutNoItemsContainer;

    /**
     * Frame layout for scroll container
     */
    private FrameLayout mFrameLayoutScrollContainer;

    /**
     * Interface for metadata presenter implementation.
     */
    private IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * Variable to store object of DabEpgListAdapter.
     */
    private DabEpgListAdapter mEpgListAdapter;

    /**
     * Epg Info list
     */
    private List<EpgInfo> mEpgList = new ArrayList<>();

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * variable to store object of scroll bar container.
     */
    private ConstraintLayout mScrollContainer;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to keep the object of Relativelayout
     */
    private RelativeLayout mRelativeLayoutBackButton;

    /**
     * Variable check the hardkey registered status.
     */
    private boolean mIsHardKeyButtonRegistered = false;

    /**
     * Variable to store mIsUnSubscribedOnScreenOff status.
     */
    private boolean mIsUnSubscribedOnScreenOff = false;

    /**
     * @brief : DabEpgListFragment constructor
     */
    public DabEpgListFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                DabEpgListFragment.class.getSimpleName());
        mRadioMetadataPresenter = new RadioMetadataPresenterImpl(this);
        initBaseFragment(mRadioMetadataPresenter);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param container : Object of ViewGroup.
     * @param inflater  : Object of LayoutInflater.
     * @return View : View object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_dab_epg_list, container, false);
        mContext = view.getContext();
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(MediaConstants.CONST_FALSE);
            }
        }
        initViewsAndListeners(view);
        mEpgList = new ArrayList<>();
        mEpgListAdapter = new DabEpgListAdapter(mContext, mEpgList, mTimeFormat);
        mRecyclerViewEpgList.setAdapter(mEpgListAdapter);
        loadEpgList();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        super.onResume();
        manageHardKeySubscription();
        if (mGlobalLayoutListener != null) {
            mRecyclerViewEpgList.getViewTreeObserver().addOnGlobalLayoutListener(mGlobalLayoutListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mFragmentLog.logOnPause();
        manageHardKeyUnSubscription();
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroy
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        if (mGlobalLayoutListener != null) {
            mRecyclerViewEpgList.getViewTreeObserver()
                    .removeOnGlobalLayoutListener(mGlobalLayoutListener);
        }
        if (mRecyclerViewEpgList != null) {
            if (mScrollListener != null) {
                mRecyclerViewEpgList.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabEpgList onDestroyView mRecyclerViewEpgList");
        }
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle scroll operations
     * @param position : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mScreenDensityEpf || mScreenDensityTpol) {
            if (isAdded()) {
                if (mLinearLayoutManager.findLastVisibleItemPosition()
                        - mLinearLayoutManager.findFirstVisibleItemPosition()
                        == mRecyclerViewEpgList.getAdapter().getItemCount() - MediaConstants.DIGIT_ONE) {
                    mRecyclerViewEpgList.smoothScrollToPosition(position);
                } else {
                    mRecyclerViewEpgList.scrollToPosition(position);
                }
            }
        } else {
            mRecyclerViewEpgList.stopScroll();
            mRecyclerViewEpgList.scrollBy(MediaConstants.DIGIT_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to handle click event
     * @param  view : clickable view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.relative_layout_back_button) {
            onCloseFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when EPG change updated.
     * @param reason : Reason for EPG update.
     * @param serviceId : Station id of notified EPG.
     * @param epgs : Updated EPG list.
     */
    @Override
    public void onCurrentEpgChanged(int reason, StationIdInfo serviceId, List<EpgInfo> epgs) {
        TraceLog.entryLog();
        if (!mEpgList.isEmpty()) {
            mEpgList.clear();
        }
        mEpgList.addAll(epgs);
        mLogUtility.info(DabHmiLogIds.DAB_EPG_LIST_ON_CRNT_EPG_CHANGED_REASON_LIST_SIZE,
                new Integer[]{reason, epgs.size()});
        mTimeFormat = mRadioMetadataPresenter.getCurrentTimeFormat();
        if (reason == RadioConstants.EpgReason.EPG_UPDATE_REASON_EPG_INFOMATION) {
            if (mEpgListAdapter != null) {
                if (!mEpgList.isEmpty()) {
                    mConstraintLayoutEpgListContainer.setVisibility(View.VISIBLE);
                    mConstraintLayoutNoItemsContainer.setVisibility(View.GONE);
                    mEpgListAdapter.setEpgList(mEpgList);
                    mEpgListAdapter.setTimeFormat(mTimeFormat);
                    mEpgListAdapter.notifyDataSetChanged();
                    showHideScrollBar();
                } else {
                    mConstraintLayoutEpgListContainer.setVisibility(View.GONE);
                    mConstraintLayoutNoItemsContainer.setVisibility(View.VISIBLE);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mEpgListAdapter is null");
            }
        } else {
            onCloseFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to notify time format change.
     * @param timeFormat : updated time format.
     */
    @Override
    public void onTimeFormatChanged(int timeFormat) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_EPG_FRAGMNT_TIME_CHANGED, timeFormat);
        mEpgListAdapter.setTimeFormat(mTimeFormat);
        mEpgListAdapter.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close fragment.
     */
    public void onCloseFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getFragmentManager();
        if (fragmentManager != null) {
            TraceLog.log(Log.INFO, TAG, "onCloseFragment");
            mLogUtility.info(DabHmiLogIds.DAB_EPG_LIST_ON_CLOSE);
            mRadioMetadataPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
            Fragment parentFragment = getParentFragment();
            if (parentFragment instanceof DabNowPlayingFragment) {
                ((DabNowPlayingFragment) parentFragment).setEpgListVisibility(MediaConstants.CONST_FALSE);
            }
            if (fragmentManager.getBackStackEntryCount() > MediaConstants.CONST_ZERO) {
                fragmentManager.popBackStack();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialise views and listeners.
     * @param view : Instance of View class
     */
    private void initViewsAndListeners(View view) {
        TraceLog.entryLog();
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpol = MediaUtils.isTenPointOneL(mContext);
        mConstraintLayoutEpgListContainer = view.findViewById(R.id.constraint_layout_epg_list_container);
        mConstraintLayoutNoItemsContainer = view.findViewById(R.id.constraint_layout_no_items_container);
        mFrameLayoutScrollContainer = view.findViewById(R.id.frame_layout_scroll_bar);
        mScrollContainer = view.findViewById(R.id.constraint_layout_scroll_bar);
        mRecyclerViewEpgList = view.findViewById(R.id.recycler_view_epg_list);
        mLinearLayoutManager = new LinearLayoutManager(getActivity());
        mRecyclerViewEpgList.setLayoutManager(mLinearLayoutManager);
        mRelativeLayoutBackButton = view.findViewById(R.id.relative_layout_back_button);
        mRelativeLayoutBackButton.setOnClickListener(this);
        mConstraintLayoutNoItemsContainer.setVisibility(View.GONE);
        String stationName = MediaConstants.EMPTY_STRING;
        if (mRadioMetadataPresenter.getCurrentStationInfo() != null) {
            stationName = mRadioMetadataPresenter.getCurrentStationInfo().getStationName();
        }
        String nowPlaying = MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_dab_epg_title_text_now_playing);
        String hyphenwithSpace = MediaConstants.SPACE_HYPHEN_STRING;
        String epgListTitle;
        if (stationName == null || stationName.equalsIgnoreCase(MediaConstants.EMPTY_STRING)) {
            epgListTitle = nowPlaying;
        } else {
            epgListTitle = nowPlaying + hyphenwithSpace + stationName;
        }
        TextView textViewEpgListTitle = view.findViewById(R.id.text_view_epg_list_title);
        textViewEpgListTitle.setText(epgListTitle);
        if (mScreenDensityEpf || mScreenDensityTpol) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mRecyclerViewEpgList.setFastScrollEnabled(false);
            mRecyclerViewEpgList.setVerticalScrollBarEnabled(false);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar,
                    mListPageScrollerFragment).commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }

        initScrollBar();
        mScrollListener =  new RecyclerView.OnScrollListener()  {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (mScreenDensityEpf || mScreenDensityTpol) {
                    mDisplacement = mScroll.onScrollComplete(mRecyclerViewEpgList);
                    mScroll.updateUpDownVisibility(mLinearLayoutManager, mEpgListAdapter.getItemCount());
                } else {
                    mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mEpgListAdapter.getItemCount());
                }
            }
        };
        mRecyclerViewEpgList.addOnScrollListener(mScrollListener);
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to initialize scrollbar.
     */
    private void initScrollBar() {
        TraceLog.entryLog();
        if (mScreenDensityEpf || mScreenDensityTpol) {
            int itemHeight = (int) mContext.getResources().getDimension(R.dimen.epg_list_item_height);
            mGlobalLayoutListener = () -> {
                int initialPosition = mRecyclerViewEpgList.computeVerticalScrollOffset();
                if (mEpgListAdapter != null) {
                    if (mDisplacement > RadioConstants.ZERO_VALUE) {
                        mScroll.initialize(itemHeight, mDisplacement, mRecyclerViewEpgList);
                    } else {
                        mScroll.initialize(itemHeight, initialPosition, mRecyclerViewEpgList);
                        mDisplacement = initialPosition;
                    }
                }
            };
            mRecyclerViewEpgList.getViewTreeObserver()
                    .addOnGlobalLayoutListener(mGlobalLayoutListener);
        } else {
            mGlobalLayoutListener = () -> {
                if (getContext() != null && mRecyclerViewEpgList != null) {
                    mListPageScrollerFragment.initialize(mRecyclerViewEpgList.getHeight());
                }
            };
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add items to EPG list.
     */
    private void loadEpgList() {
        TraceLog.entryLog();
        if (!mEpgList.isEmpty()) {
            mEpgList.clear();
        }
        mTimeFormat = mRadioMetadataPresenter.getCurrentTimeFormat();
        List<EpgInfo> epgInfoList = mRadioMetadataPresenter.getCurrentStationEpgList();
        if (epgInfoList != null) {
            TraceLog.log(Log.INFO, TAG, "EPG list size :" + epgInfoList.size());
            TraceLog.log(Log.INFO, TAG, "EPG list : " + epgInfoList.toString());
            mLogUtility.info(DabHmiLogIds.DAB_EPG_LIST_LOG_CONSTANT, epgInfoList.toString());
            mEpgList.addAll(epgInfoList);
            mLogUtility.info(DabHmiLogIds.DAB_EPG_LIST_LOAD_EPG_LIST_SIZE, mEpgList.size());
            if (mEpgListAdapter != null) {
                mEpgListAdapter.setEpgList(mEpgList);
                mEpgListAdapter.setTimeFormat(mTimeFormat);
                mEpgListAdapter.notifyDataSetChanged();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mEpgListAdapter is null in loadEpgList");
            }
            if (!mEpgList.isEmpty()) {
                mConstraintLayoutEpgListContainer.setVisibility(View.VISIBLE);
                mConstraintLayoutNoItemsContainer.setVisibility(View.GONE);
            } else {
                mConstraintLayoutEpgListContainer.setVisibility(View.GONE);
                mConstraintLayoutNoItemsContainer.setVisibility(View.VISIBLE);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "epgInfoList is null in loadEpgList");
        }
        showHideScrollBar();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide the scroll bar.
     */
    private void showHideScrollBar() {
        TraceLog.entryLog();
        int epgListSize = mEpgList.size();
        if (mScreenDensityEpf || mScreenDensityTpol) {
            if (mScroll != null) {
                if (epgListSize > MediaConstants.INDEX_FIVE) {
                    mFrameLayoutScrollContainer.setVisibility(View.VISIBLE);
                    mScrollContainer.setVisibility(View.VISIBLE);
                } else {
                    mFrameLayoutScrollContainer.setVisibility(View.GONE);
                    mScrollContainer.setVisibility(View.GONE);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mScroll is null");
            }
        } else {
            if (mListPageScrollerFragment != null) {
                if (epgListSize > MediaConstants.INDEX_FOUR) {
                    mScrollContainer.setVisibility(View.VISIBLE);
                } else {
                    mScrollContainer.setVisibility(View.GONE);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mListPageScrollerFragment is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to be notified for HK Back Btn press.
     */
    @Override
    public void onBackButtonPressed() {
        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onHardKeyBackPress");
        onCloseFragment();
    }

    /**
     * @brief Method to notify the screen off status
     * @param isScreenOn : screen on status
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_SCREEN_OFF_ON_STATUS, isScreenOn);
        mLogUtility.info(DabHmiLogIds.DAB_HK_RECEIVER_UNSUBSCRIBED_ON_SCREEN_OFF, mIsUnSubscribedOnScreenOff);
        if (MediaUtils.isEightPointFour(mContext)) {
            if (isScreenOn) {
                if (mIsUnSubscribedOnScreenOff) {
                    manageHardKeySubscription();
                    mIsUnSubscribedOnScreenOff = Boolean.FALSE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Not unSubscribed on screen off");
                }
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "If Case Screenstatus :" + isScreenOn);
            } else {
                if (mIsHardKeyButtonRegistered) {
                    manageHardKeyUnSubscription();
                    mIsUnSubscribedOnScreenOff = Boolean.TRUE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "mIsHKRegistered is  " + mIsHardKeyButtonRegistered);
                }
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Else Case Screenstatus :" + isScreenOn);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "notifyScreenOffStatus Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to subscribe HK back button.
     */
    private void manageHardKeySubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mRelativeLayoutBackButton != null && checkBackBtnVisibility(mRelativeLayoutBackButton)) {
                mRadioMetadataPresenter.subscribeHkBackBtn();
                mIsHardKeyButtonRegistered = true;
                mLogUtility.info(DabHmiLogIds.DAB_HARD_KEY_SUBSCRIBED, "subscribeHKBackBtn");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unsubscribe HK back button.
     */
    private void manageHardKeyUnSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mRelativeLayoutBackButton != null && checkBackBtnVisibility(mRelativeLayoutBackButton)) {
                mRadioMetadataPresenter.unsubscribeHkBackBtn();
                mIsHardKeyButtonRegistered = false;
                mLogUtility.info(DabHmiLogIds.DAB_HARD_KEY_UNSUBSCRIBED, "unsubscribeHKBackBtn");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the visibility of back button.
     * @param backArrowLayout : back button.
     */
    private boolean checkBackBtnVisibility(RelativeLayout backArrowLayout) {
        return backArrowLayout.getVisibility() == View.VISIBLE ? Boolean.TRUE : Boolean.FALSE;
    }
}
