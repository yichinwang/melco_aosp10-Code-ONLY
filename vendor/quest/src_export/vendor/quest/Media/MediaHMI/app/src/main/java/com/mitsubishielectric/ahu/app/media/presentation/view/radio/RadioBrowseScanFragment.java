/**
 * @file RadioBrowseScanFragment.java
 * @brief This file contains the implementation
 * of the radio fetching data and progress display fragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseScanPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.RadioContentLinearLayoutManager;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters.RadioBrowseScanListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for RadioBrowseScanFragment class.
 *        It contains the implementation RadioBrowseScanView required to fulfill the fragment.
 */
public class RadioBrowseScanFragment extends MediaBaseFragment
        implements IRadioBrowseScanView, View.OnClickListener, ListPageScrollerFragment
        .ScrollFragmentInteractionListener, IRecyclerViewClickListener, View.OnTouchListener, IRootUpdater,
         ScrollFragment.ScrollFragmentInteractionListener, ScrollBarFragment.ScrollFragmentInteractionListener {


    /**
     * Variable to store sort mode
     */
    private int mSortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;

    /**
     * variable to store object of ListPageScrollerFragment for scrolling.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;

    /**
     * variable to store object of FastScroll RecyclerView to show the list.
     */
    private FastScrollRecyclerView mRecyclerViewScanList;

    /**
     * variable to store object of scroll bar container.
     */
    private ConstraintLayout mScrollContainer;

    /**
     * variable to store object of RadioBrowseScanListAdapter.
     */
    private RadioBrowseScanListAdapter mAdapter;

    /**
     * variable to store object of LinearLayout for top header.
     */
    private LinearLayout mLinearLayoutTopHeader;

    /**
     * variable to store object of LinearLayout for fragment container.
     */
    private LinearLayout mLinearLayoutScanContainer;

    /**
     * Constraint layout to hold sort buttons
     */
    private ConstraintLayout mConstraintLayoutSortButtons;

    /**
     * variable to store object of LinearLayout for retry.
     */
    private RelativeLayout mRelativeLayoutRetry;

    /**
     * variable to store object of FrameLayout for progress.
     */
    private FrameLayout mFrameLayoutProgress;

    /**
     * variable to store object of RadioContentLinearLayoutManager for recyclerview.
     */
    private RadioContentLinearLayoutManager mLinearLayoutManager;

    /**
     * variable to store object of IRadioBrowseScanPresenter.
     */
    private IRadioBrowseScanPresenter mRadioBrowseScanPresenter;

    /**
     * Variable to store station info.
     */
    private StationInfo mStationInfo;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store IRadioBrowseStateChangeNotification.
     */
    private IRadioBrowseStateChangeNotification mRadioBrowseStateChangeNotification;

    /**
     * Variable to store the status of bank scroll scan button click.
     */
    private boolean mBankScrollScanClicked = MediaConstants.CONST_FALSE;

    /**
     * Variable to store is scan progress status.
     */
    private int mProgressStatus = MediaConstants.CONST_ZERO;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store bounce view listener.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to keep the object of refresh list button constraint layout
     */
    private ConstraintLayout mRefreshListConstraintLayout;

    /**
     * Variable to keep the object of refresh list button constraint layout
     */
    private ConstraintLayout mScanConatinerConstraintLayout;

    /**
     * Variable to keep refresh list button object in 7 inch display.
     */
    private Button mRefreshListButton;

    /**
     * Variable to keep object of frequency sort button.
     */
    private Button mFrequencySortButton;

    /**
     * Variable to keep object of strength sort button.
     */
    private Button mStrengthSortButton;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to identifiy whether our fragment is in onResume state or onPause state.
     */
    private boolean mIsResumed;

    /**
     * Variable to store screen resolution for 7 screen
     */
    private boolean mScreenDensitySeven = false;

    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mScreenDensityTpo = false;

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;

    /**
     * Variable to store the StationInfo list.
     */
    private List<StationInfo> mStationList = new ArrayList<>();

    /**
     * Variable to store temporary station list.
     */
    private List<StationInfo> mTempStationList = new ArrayList<>();

    /**
     * Variable to keep the object of Fragment parent layout
     */
    private LinearLayout mLinearLayoutParent;

    /**
     * Variable to keep scan abortion
     */
    private boolean mIsScanAborted = false;

    /**
     * Variable to keep the value of scan type passed as argument.
     */
    private boolean mScanType = false;

    /**
     * Variable to store the status of AM scan.
     */
    private boolean mIsAmScanned = MediaConstants.CONST_FALSE;

    /**
     * Variable to store the status of FM scan.
     */
    private boolean mIsFmScanned = MediaConstants.CONST_FALSE;

    /**
     * Variable to keep band mode.
     */
    private int mBandMode = RadioConstants.Band.BAND_FM;

    /**
     * Variable to keep fm2 presence.
     */
    private int mFm2Presence = RadioConstants.fm2Proxy.FM2_PROXY_PRESENT;

    /**
     * Variable to keep the value of height of recyclerview item.
     */
    private int mItemHeight;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;

    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();


    /**
     * Variable to store cursor Move Runnable.
     */
    private Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int prevCursorPosition = mAdapter.getCursorItemPosition();
            int nextCursorPosition = getNextCursorPosition(prevCursorPosition);
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mRecyclerViewScanList.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            boolean isHighlightedItemVisible = (nextCursorPosition >= firstVisiblePosition
                    && nextCursorPosition <= lastVisiblePosition);
            if (!isHighlightedItemVisible) {
                layoutManager.scrollToPosition(nextCursorPosition);
            }
            updateSelectedListItem(nextCursorPosition);
            mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        }
    };

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if ((mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpoP)
                && (getContext() != null && mRecyclerViewScanList != null)) {
            int initialPosition = RadioConstants.ZERO_VALUE;
            int max = mItemHeight;
            if (mDisplacement > RadioConstants.ZERO_VALUE) {
                mScroll.initialize(max, mDisplacement, mRecyclerViewScanList);
            } else {
                mScroll.initialize(max, initialPosition, mRecyclerViewScanList);
                mDisplacement = initialPosition;
            }
        } else {
            if (getContext() != null && !isRemoving()
                    && mListPageScrollerFragment != null && mRecyclerViewScanList != null) {
                mListPageScrollerFragment.initialize(mRecyclerViewScanList.getHeight());
                mRecyclerViewScanList.calculatePageCount(mAdapter);
            }
        }
    };

    /**
     * @brief constructor of RadioBrowseScanFragment.
     */
    public RadioBrowseScanFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowseScanPresenter = new RadioBrowseScanPresenterImpl(this);
        initBaseFragment(mRadioBrowseScanPresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioBrowseScanFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : return the View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();

        mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();

        mContext = getActivity().getApplicationContext();

        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpo = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpoP = MediaUtils.isTenPointOneP(mContext);

        mBandMode = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getCurrentBand();
        mFm2Presence = mRadioBrowseScanPresenter.getFm2Presence();
        mLogUtility.info(DabHmiLogIds.RADIO_SCAN_BAND, mBandMode);
        mLogUtility.info(DabHmiLogIds.RADIO_SCAN_FM2_PRESENCE, mFm2Presence);

        if (getArguments() != null) {
            mIsAmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS);
            mIsFmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS);
            mScanType = getArguments().getBoolean(MediaConstants.BUNDLE_RADIO_SCAN_TYPE);
            mBankScrollScanClicked = getArguments().getBoolean(MediaConstants.BUNDLE_SCAN_CLICK_STATUS);
            mSortMode = getArguments().getInt(MediaConstants.BUNDLE_SCAN_SORT_MODE);
            TraceLog.log(Log.INFO, TAG, "RBSF_onCreateView_mSortMode: " + mSortMode);
        } else {
            TraceLog.log(Log.INFO, TAG, "RBSF_onCreateView_getArguments() is null");
        }
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_browse_scan,
                container, false);
        initializeUi(view);

        if ((mBandMode == RadioConstants.Band.BAND_FM
                && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)
                || mBankScrollScanClicked || mScreenDensitySeven || mScreenDensityTpoP) {
            loadStationList();
        }
        mAdapter = new RadioBrowseScanListAdapter(getContext(),
                this, mFm2Presence, mStationInfo);
        mAdapter.setStationInfoArrayList(mStationList);
        mRecyclerViewScanList.setAdapter(mAdapter);
        if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpoP) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mRecyclerViewScanList.setFastScrollEnabled(false);
            mRecyclerViewScanList.setVerticalScrollBarEnabled(false);
            mRecyclerViewScanList.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mDisplacement = mScroll.onScrollComplete(mRecyclerViewScanList);
                    mScroll.updateUpDownVisibility(mLinearLayoutManager, mStationList.size());
                }
            });
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment)
                    .commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }

        mRecyclerViewScanList.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param view : Object of the recycler view.
             * @param scrollX : new Horizontal displacement.
             * @param scrollY : new Vertical displacement.
             * @param oldScrollX : old Horizontal displacement.
             * @param oldScrollY : old Vertical displacement.
             */
            @Override
            public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                TraceLog.entryLog();
                if (isAdded() && isVisible()) {
                    if (mScreenDensitySeven || mScreenDensityTptf) {
                        mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager, mAdapter.getItemCount());
                    }

                }
                TraceLog.exitLog();
            }
        });
        if (getActivity() != null) {
            mItemHeight = (int) getActivity().getResources().getDimension(R.dimen.browse_item_list_height);
        }

        mRecyclerViewScanList.addOnScrollListener(new RecyclerView.OnScrollListener() {

            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param recyclerView : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical : Vertical displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {

                if (isAdded()) {
                    super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                    mDisplacement += displacementVertical;
                    if (mScreenDensityEpf || mScreenDensityTpoP) {
                        mScroll.onScrollComplete(mRecyclerViewScanList);
                    }

                    TraceLog.log(Log.INFO, TAG, "mScrollDisplacement:" + mDisplacement);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_LOAD_SCROLL_DISPLACEMENT,
                            mDisplacement);
                    // List scrolling logic
                    if (mAdapter != null) {
                        if (mScreenDensityEpf || mScreenDensityTpo  || mScreenDensityTpoP) {
                            mScroll.updateUpDownVisibility(mLinearLayoutManager,
                                    mAdapter.getItemCount());
                        } else {
                            mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                    mAdapter.getItemCount());
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                }
            }
        });

        mRecyclerViewScanList.setOnTouchListener(RadioBrowseScanFragment.this);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        if (mProgressStatus < MediaConstants.SCAN_PROGRESS_MAX_VALUE) {
            // For cancelling radio scan process.
            mIsScanAborted = true;
            cancelScanning();
        }
        mIsResumed = false;
        super.onPause();
        unRegisterGlobalLayoutListener();
        mFragmentLog.logOnPause();
        if ((mScreenDensitySeven || mScreenDensityTpoP) && getFragmentManager() != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_POP_BACK);
            int cancel = mRadioBrowseScanPresenter.cancelRequestScanStationList();
            TraceLog.log(Log.INFO, TAG, "cancel status on cancel button click: " + cancel);
            mLogUtility.info(DabHmiLogIds.CANCEL_REQUEST_STATION_LIST_ON_PAUSE, cancel);
            getFragmentManager().popBackStack();
            if (mRadioBrowseStateChangeNotification != null) {
                mRadioBrowseStateChangeNotification.popScanFragment();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mRadioBrowseStateChangeNotification is null");
            }
            mLinearLayoutParent.setVisibility(View.INVISIBLE);

        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "getFragmentManager is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief function to get current scan state.
     */
    public boolean isCancelledScan() {
        return this.mIsScanAborted;
    }


    /**
     * @brief Widgets click event.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.relative_layout_back_press) {
            int cancel = mRadioBrowseScanPresenter.cancelRequestScanStationList();
            TraceLog.log(Log.INFO, TAG, "cancel status on back button click: " + cancel);
            if (getFragmentManager() != null) {
                // Assigning current selected fragment as browse fragment
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                getFragmentManager().popBackStack();
                if (mRadioBrowseStateChangeNotification != null) {
                    mRadioBrowseStateChangeNotification.popScanFragment();
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mRadioBrowseStateChangeNotification is null");
                }
                mLinearLayoutParent.setVisibility(View.INVISIBLE);
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "getFragmentManager is null");
            }
        } else if (viewId == R.id.button_fm_all_station_refresh_list) {
            mFrameLayoutProgress.setVisibility(View.VISIBLE);
            if (mBandMode == RadioConstants.Band.BAND_AM || (mBandMode == RadioConstants.Band.BAND_FM
                    && mFm2Presence != RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)) {
                mRelativeLayoutRetry.setVisibility(View.GONE);
            }
            if (mBandMode == RadioConstants.Band.BAND_FM
                    && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
                mRefreshListConstraintLayout.setVisibility(View.GONE);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Inside refresh Click else");
            }
            mLinearLayoutScanContainer.setVisibility(View.GONE);
            new Handler().postDelayed(this::loadStationList, MediaConstants.REFRESH_LIST_HANDLER_DELAY);
        } else if (viewId == R.id.button_retry) {
            mScanType = MediaConstants.CONST_TRUE;
            loadStationList();
        } else if (viewId == R.id.button_sort_frequency) {
            mSortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
            setSortButtonHighlight();
            loadStationList();
        } else if (viewId == R.id.button_sort_strength) {
            mSortMode = RadioConstants.SORT_MODE.SORT_MODE_SIGNALSTRENGTH;
            setSortButtonHighlight();
            loadStationList();
        } else if (viewId == R.id.btn_cancel) {
            if (mScreenDensitySeven || mScreenDensityTpoP) {
                int cancel = mRadioBrowseScanPresenter.cancelRequestScanStationList();
                TraceLog.log(Log.INFO, TAG, "cancel status on cancel button click: " + cancel);
                if (getFragmentManager() != null) {
                    mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                    getFragmentManager().popBackStack();
                    if (mRadioBrowseStateChangeNotification != null) {
                        mRadioBrowseStateChangeNotification.popScanFragment();
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "mRadioBrowseStateChangeNotification is null");
                    }
                    mLinearLayoutParent.setVisibility(View.INVISIBLE);
                    setMediaTabVisibility(MediaConstants.CONST_TRUE);
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "getFragmentManager is null");
                }
            } else {
                Fragment fragment = getParentFragment();
                if (fragment instanceof RadioBrowseMultiPaneHorizontalFragment) {
                    ((RadioBrowseMultiPaneHorizontalFragment) fragment).setBankScrollButtonSelect(
                            RadioUtils.getBankScrollButtonIndex(mContext,
                                    MediaStringConstants.RADIO_BROWSE_ALL_PRESETS, mBandMode, mFm2Presence));
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Default method invoked");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief click event of Recyclerview item.
     * @param view : object of View.
     * @param position : Item position.
     */
    @Override
    public void onClick(View view, int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_CLICK_POS, position);
        // Tune method to play the selected station.
        tuneStation(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Long click event of recyclerview item.
     * @param view : object of View.
     * @param position : Item position.
     */
    @Override
    public void onLongClick(View view, int position) {
        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onLongClick");
    }

    /**
     * @brief Touch event listener for recycler view.
     * @param  view : which is indicate the click recycler view.
     * @param  motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        int action = motionEvent.getAction();
        mLogUtility.info(DabHmiLogIds.RADIO_BROWSE_SCAN_ON_TOUCH, action);
        if (isAdded() && mAdapter != null && action == MotionEvent.ACTION_DOWN
                && mAdapter.getCursorVisibility()) {
            mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief Method to initialize the widgets.
     * @param view : object of View.
     */
    public void initializeUi(View view) {
        TraceLog.entryLog();
        mLinearLayoutParent = view.findViewById(R.id.linear_layout_browse_scan);
        mLinearLayoutTopHeader = view.findViewById(R.id.linear_layout_top_header);
        mScanConatinerConstraintLayout = view.findViewById(R.id.constraint_layout_scan_list);
        if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
            mLinearLayoutTopHeader.setVisibility(View.GONE);
        } else {
            mLinearLayoutTopHeader.setVisibility(View.VISIBLE);
        }
        mLinearLayoutScanContainer = view.findViewById(R.id.linear_layout_scan_list_container);
        mConstraintLayoutSortButtons = view.findViewById(R.id.constraint_layout_sort_buttons);
        RelativeLayout relativeLayoutBackPress = view.findViewById(R.id.relative_layout_back_press);
        relativeLayoutBackPress.setOnClickListener(RadioBrowseScanFragment.this);
        mRelativeLayoutRetry = view.findViewById(R.id.relative_layout_retry);
        Button buttonRetry = view.findViewById(R.id.button_retry);
        buttonRetry.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.media_button_retry));
        Button buttonCancel = view.findViewById(R.id.btn_cancel);
        buttonCancel.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.cancel));
        buttonCancel.setOnClickListener(RadioBrowseScanFragment.this);
        TextView textScanTitle = view.findViewById(R.id.text_scan_title);
        if (mBandMode == RadioConstants.Band.BAND_FM
                && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
            textScanTitle.setText(MediaUtils.getStringResource(view.getContext(),
                    hmi.common.resources.R.string.radio_fm_browse_scan_all_stations));
        } else {
            textScanTitle.setText(MediaUtils.getStringResource(view.getContext(),
                    hmi.common.resources.R.string.radio_amfm_textview_text_scan));
        }
        TextView textScanMsg = view.findViewById(R.id.text_scan_msg);
        textScanMsg.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_scanning_msg));
        TextView textNoStationsFound = view.findViewById(R.id.text_no_station_found);
        textNoStationsFound.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_textview_text_no_stations_found));
        mRefreshListConstraintLayout = view.findViewById(R.id.constraint_layout_fm_all_station_refresh_list);
        mRefreshListButton = view.findViewById(R.id.button_fm_all_station_refresh_list);
        mRefreshListButton.setOnClickListener(this);
        mRefreshListButton.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.media_dab_refresh_list));
        mFrequencySortButton = view.findViewById(R.id.button_sort_frequency);
        mStrengthSortButton = view.findViewById(R.id.button_sort_strength);
        mFrequencySortButton.setOnClickListener(RadioBrowseScanFragment.this);
        mStrengthSortButton.setOnClickListener(RadioBrowseScanFragment.this);
        setSortButtonVisibility();
        setSortButtonHighlight();
        if (mBandMode == RadioConstants.Band.BAND_FM
                && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
            mRefreshListConstraintLayout.setVisibility(View.VISIBLE);
        } else {
            mRefreshListConstraintLayout.setVisibility(View.GONE);
        }
        mScrollContainer = view.findViewById(R.id.constraint_layout_scroll_bar);
        mRecyclerViewScanList = view.findViewById(R.id.recycler_scan_list);
        mFrameLayoutProgress = view.findViewById(R.id.frame_layout_progress);
        mFrameLayoutProgress.setVisibility(View.GONE);
        mLinearLayoutManager = new RadioContentLinearLayoutManager(getActivity());
        mRecyclerViewScanList.setLayoutManager(mLinearLayoutManager);

        mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerViewScanList, false);
        if (mBandMode == RadioConstants.Band.BAND_AM || (mBandMode == RadioConstants.Band.BAND_FM
                && mFm2Presence != RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)) {
            mLogUtility.info(DabHmiLogIds.RADIO_SCAN_RETRY_POP_UP, "Visible");
        } else {
            mRelativeLayoutRetry.setVisibility(View.GONE);
            mLogUtility.info(DabHmiLogIds.RADIO_SCAN_RETRY_POP_UP, "GONE");
        }
        buttonRetry.setOnClickListener(RadioBrowseScanFragment.this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_ON_RESUME);
        if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
            mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
            setPlayingStationIndex(mStationInfo);
        }
        registerGlobalLayoutListener();
        if (mProgressStatus != MediaConstants.CONST_ZERO
                && mProgressStatus < MediaConstants.SCAN_PROGRESS_MAX_VALUE) {
            if (mRadioBrowseStateChangeNotification != null
                    && getFragmentManager() != null && mScreenDensitySeven) {
                // Assigning current selected fragment as browse fragment
                if (isVisible()) {
                    mRadioBrowseScanPresenter
                            .setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Fragment not visible");
                }
                getFragmentManager().popBackStack();
                if (mRadioBrowseStateChangeNotification != null) {
                    mRadioBrowseStateChangeNotification.popScanFragment();
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mRadioBrowseStateChangeNotification is null");
                }
                // Enable the tab view
                setMediaTabVisibility(MediaConstants.CONST_FALSE);
            }
        }
        mIsResumed = true;
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel scan while tab switching.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (mScreenDensitySeven) {
            setMediaTabVisibility(MediaConstants.CONST_FALSE);
        }
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_ON_PAGE_SELECTED);
        mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SCAN_FRAGMENT);
        if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
            mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
            setPlayingStationIndex(mStationInfo);
        }

        if ((mBandMode == RadioConstants.Band.BAND_AM && !mIsAmScanned)
                || (mBandMode == RadioConstants.Band.BAND_FM && !mIsFmScanned)) {
            mScanType = MediaConstants.CONST_TRUE;
        } else {
            mScanType = MediaConstants.CONST_FALSE;
        }
        loadStationList();
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio station list request.
     * @param stationList : station info list.
     */
    @Override
    public void onNotifyRequestStationList(List<StationInfo> stationList) {
        TraceLog.entryLog();
        synchronized (this) {
            if (mTempStationList != null && stationList != null && !stationList.isEmpty()) {
                mLogUtility.info(DabHmiLogIds.RADIO_SCAN_LIST_SIZE, stationList.size());
                mTempStationList.addAll(stationList);
                mLogUtility.info(DabHmiLogIds.RADIO_SCAN_LIST_SIZE_TEMP, mTempStationList.size());
            } else {
                if (stationList != null && stationList.isEmpty()) {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "station list is null or empty");
                    showRetrylayout();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method id used to notify radio scan station list complete.
     * @param stationListScanStatus : scan progress.
     */
    @Override
    public void onNotifyRequestStationListComplete(int stationListScanStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_REQUEST_STATION_LIST,
                stationListScanStatus);
        TraceLog.log(Log.INFO, TAG, "onNotifyRequestStationListComplete: "
                + stationListScanStatus);
        if (stationListScanStatus == RadioConstants.RequestResult.REQUEST_RESULT_COMPLETE) {
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_REQ_STATION_LIST);
            mFrameLayoutProgress.setVisibility(View.GONE);
            if (!mStationList.isEmpty()) {
                mStationList.clear();
            }
            if (mBandMode == RadioConstants.Band.BAND_FM
                    && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
                mRefreshListConstraintLayout.setVisibility(View.VISIBLE);
            } else {
                mRefreshListConstraintLayout.setVisibility(View.GONE);
            }

            TraceLog.log(Log.INFO, TAG, "Current band "
                    + mRadioBrowseScanPresenter.getCurrentSourceState().getSourceType());
            if (mTempStationList != null) {
                int listSize = mTempStationList.size();
                mLogUtility.info(DabHmiLogIds.RADIO_SCAN_LIST_SIZE_TEMP_COMPLETE, listSize);
                //Hiding the scroll Up/Down arrow button ,If station list size below 4.
                setScrollBarVisibility(listSize);
                if (!mTempStationList.isEmpty() && mTempStationList.get(RadioConstants.ZERO_VALUE) != null
                        && mRadioBrowseScanPresenter.getCurrentSourceState().getSourceType()
                        == mTempStationList.get(RadioConstants.ZERO_VALUE).getBandMode()) {
                    mFrameLayoutProgress.setVisibility(View.GONE);
                    if (mBandMode == RadioConstants.Band.BAND_AM || (mBandMode == RadioConstants.Band.BAND_FM
                            && mFm2Presence != RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)) {
                        mRelativeLayoutRetry.setVisibility(View.GONE);
                    }
                    mStationList.addAll(mTempStationList);
                    mLogUtility.info(DabHmiLogIds.RADIO_SCAN_LIST_SIZE_COMPLETE, mStationList.size());
                    mLinearLayoutScanContainer.setVisibility(View.VISIBLE);
                    mTempStationList.clear();
                } else {
                    mTempStationList.clear();
                    showRetrylayout();
                }
                if (mAdapter != null) {
                    updateStationList();
                    mAdapter.scrollToCurrentPlayingStation();
                }
                mLogUtility.info(MediaHmiLogIds
                        .RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_REQ_STATION_LIST_SIZE, listSize);

                if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
                    mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
                    setPlayingStationIndex(mStationInfo);
                }

            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mTempStationList");
                if (mScreenDensitySeven || mScreenDensityTpoP) {
                    // Assigning current selected fragment as browse fragment
                    if (isAdded() && getFragmentManager() != null) {
                        getFragmentManager().popBackStack();
                    }
                    if (mRadioBrowseStateChangeNotification != null) {
                        mRadioBrowseStateChangeNotification.popScanFragment();
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "mRadioBrowseStateChangeNotification is null");
                    }
                } else {
                    showRetrylayout();
                }
            }
            mIsScanAborted = false;
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "station list scan is not complete");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to update the station list
     */
    public void updateStationList() {
        TraceLog.entryLog();
        if (mStationList != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_SIZE, mStationList.size());
            mAdapter.setStationInfoArrayList(mStationList);
            mAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_LIST_SIZE, RadioConstants.INVALID_VALUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method id used to notify radio scan progress.
     * @param progress : scan progress.
     */
    @Override
    public void onNotifyScanProgress(int progress) {
        TraceLog.entryLog();
        mProgressStatus = progress;
        if (progress == MediaConstants.SCAN_PROGRESS_MAX_VALUE && mStationInfo != null) {
            if (mBandMode == RadioConstants.Band.BAND_AM) {
                mIsAmScanned = MediaConstants.CONST_TRUE;
            } else if (mBandMode == RadioConstants.Band.BAND_FM) {
                mIsFmScanned = MediaConstants.CONST_TRUE;
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid band: " + mBandMode);
            }
            Fragment fragment = getParentFragment();
            if (fragment instanceof RadioBrowseMultiPaneHorizontalFragment) {
                if (mBandMode == RadioConstants.Band.BAND_AM) {
                    ((RadioBrowseMultiPaneHorizontalFragment) fragment).setAmScannedStatus(mIsAmScanned);
                } else {
                    ((RadioBrowseMultiPaneHorizontalFragment) fragment).setFmScannedStatus(mIsFmScanned);
                }
            } else if (fragment instanceof RadioBrowseSinglePaneFragment) {
                if (mBandMode == RadioConstants.Band.BAND_AM) {
                    ((RadioBrowseSinglePaneFragment) fragment).setAmScannedStatus(mIsAmScanned);
                } else {
                    ((RadioBrowseSinglePaneFragment) fragment).setFmScannedStatus(mIsFmScanned);
                }

            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid instance");
            }
        }
        TraceLog.log(Log.INFO, TAG, "onNotifyScanProgress: " + progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Method id used to notify radio scan complete.
     * @param scanStatus : scan progress.
     */
    @Override
    public void onNotifyScanComplete(int scanStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_NOTIFY_SCAN_STATUS, scanStatus);
        TraceLog.log(Log.INFO, TAG, "onNotifyScanComplete scanStatus "
                + scanStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the station list request is completed.
     * @param result : station list request result.
     * @param listSize : station list size.
     */
    @Override
    public void onRequestScanStationListComplete(int result, int listSize) {
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_REQ_SCAN_LIST_COMPLETE_PARAMS,
                new Integer[]{result, listSize});
        TraceLog.log(Log.INFO, TAG, "result : " + result + "listSize : " + listSize);
    }

    /**
     * @brief This callback is notified when the visible stationList is updated.
     * @param listSize : new station list size.
     */
    @Override
    public void onUpdateStationList(int listSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_UPDATE_LIST_SIZE, listSize);
        TraceLog.log(Log.INFO, TAG, "onUpdateStationList: " + listSize);
        if (listSize != MediaConstants.CONST_ZERO) {
            int startIndex = RadioConstants.INDEX;
            SourceStateInfo currentSourceState =
                    mRadioBrowseScanPresenter.getCurrentSourceState();
            mRadioBrowseScanPresenter.requestGetStationList(currentSourceState
                    .getSourceType(), startIndex, listSize, mSortMode);
        } else {
            setScrollBarVisibility(listSize);
            showRetrylayout();
        }
        mScanType = MediaConstants.CONST_FALSE;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to cancel radio station scan.
     */
    @Override
    public void onRequestScanStationListCancel() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_STATION_LIST_CANCEL);
        if (isAdded()) {
            if (mScreenDensitySeven || mScreenDensityTpoP) {
                if (mRadioBrowseStateChangeNotification != null
                        && getFragmentManager() != null && mIsResumed) {
                    // Assigning current selected fragment as browse fragment
                    mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                    getFragmentManager().popBackStack();
                    mRadioBrowseStateChangeNotification.popScanFragment();
                    // Enable the tab view
                    setMediaTabVisibility(MediaConstants.CONST_TRUE);
                }
            } else {
                mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_STATION_LIST_CANCEL_NOT_SEVEN);
                int currentBand = mRadioBrowseScanPresenter.getCurrentSourceState().getSourceType();
                mRadioBrowseScanPresenter.requestGetStationList(currentBand,
                        RadioConstants.DEFAULT_VALUE, RadioConstants.DEFAULT_VALUE, mSortMode);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Fragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio station change.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mStationInfo = stationInfo;
            TraceLog.log(Log.INFO, TAG, "Station INFO changed" + stationInfo.toString());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll list item  using common control.
     * @param position : scroll the bar based on this value.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        // Variable to store current seek up/down position
        int mSeekUpDown = position;
        if (mScreenDensitySeven || mScreenDensityTptf) {
            mRecyclerViewScanList.stopScroll();
            mRecyclerViewScanList.scrollBy(MediaConstants.CONST_ZERO, mSeekUpDown);
            if (mAdapter != null && mAdapter.getCursorVisibility()) {
                mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to scroll common control.
     * @param position : scroll is done base on this value
     * @param isLongPress : boolean value to indicate the up/down button press
     * @param isThumbDragging : boolean value to indicate thumb thumb scroll
     */
    @Override
    public void onScrollDone(int position, boolean isLongPress, boolean isThumbDragging) {
        TraceLog.entryLog();
        if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpoP) {
            if (mLinearLayoutManager.findLastVisibleItemPosition()
                    == mRecyclerViewScanList.getAdapter().getItemCount() - 1) {
                mRecyclerViewScanList.smoothScrollToPosition(position);
            } else {
                mLinearLayoutManager.scrollToPositionWithOffset(position, 0);
            }
            if (mAdapter != null && mAdapter.getCursorVisibility()) {
                mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        super.onTuneKnobBrowseEnter();
        mLogUtility.warn(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_KNOB_EVENT_ENTER_KEY_PRESS);
        if (mProgressStatus < MediaConstants.SCAN_PROGRESS_MAX_VALUE && isVisible()) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioBrowseScanPresenter.showKeySenseEntertainmentPopup();
            } else {
                // For cancelling radio scan process.
                mIsScanAborted = true;
                cancelScanning();
            }
        }
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowseScanPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SCAN_FRAGMENT && mAdapter != null
                && mAdapter.getCursorVisibility()) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioBrowseScanPresenter.showKeySenseEntertainmentPopup();
            } else {
                // Event of browse enter key press.
                TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in browse scan");
                mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
                int cursorItemPosition = mAdapter.getCursorItemPosition();
                // Tune method to play the selected station.
                tuneStation(cursorItemPosition);
            }
        } else {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                    + mRadioBrowseScanPresenter.getCurrentFragment());
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        super.onTuneKnobScrolledRight(stepSize);
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_RIGHT_POS, stepSize);
        if (mProgressStatus < MediaConstants.SCAN_PROGRESS_MAX_VALUE && isVisible()) {
            // For cancelling radio scan process.
            mIsScanAborted = true;
            cancelScanning();
        }
        // Checking whether the current fragment is visible or not.
        TraceLog.log(Log.INFO, TAG, "Radio TuneKnob right Current Fragment : "
                + mRadioBrowseScanPresenter.getCurrentFragment());
        if (mRadioBrowseScanPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SCAN_FRAGMENT) {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Change the selected list item position up.
            cursorMoveDownList(stepSize);
        } else {
            // Event of scroll right.
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        super.onTuneKnobScrolledLeft(stepSize);
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_LEFT_POS, stepSize);
        if (mProgressStatus < MediaConstants.SCAN_PROGRESS_MAX_VALUE && isVisible()) {
            // For cancelling radio scan process.
            mIsScanAborted = true;
            cancelScanning();
        }
        // Checking whether the current fragment is visible or not.
        TraceLog.log(Log.INFO, TAG, "Radio TuneKnob left Current Fragment : "
                + mRadioBrowseScanPresenter.getCurrentFragment());
        if (mRadioBrowseScanPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SCAN_FRAGMENT) {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Change the selected list item position down.
            cursorMoveUpList(stepSize);
        } else {
            // Event of scroll left.
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the view.
     */
    public void updateView(int sortMode) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateView sortMode: " + sortMode);
        if (getArguments() != null) {
            mIsAmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_AM_SCAN_STATUS);
            mIsFmScanned = getArguments().getBoolean(MediaConstants.BUNDLE_FM_SCAN_STATUS);
            mScanType = getArguments().getBoolean(MediaConstants.BUNDLE_RADIO_SCAN_TYPE);
            mBankScrollScanClicked = getArguments().getBoolean(MediaConstants.BUNDLE_SCAN_CLICK_STATUS);
            mSortMode = getArguments().getInt(MediaConstants.BUNDLE_SCAN_SORT_MODE);
            TraceLog.log(Log.INFO, TAG, "isAmScanned and isFmScanned" + mIsAmScanned + mIsFmScanned);
        } else {
            TraceLog.log(Log.INFO, TAG, "updateView getArguments() == null");
        }
        mSortMode = sortMode;
        Fragment fragment = getParentFragment();
        if (fragment instanceof RadioBrowseMultiPaneHorizontalFragment) {
            if (((RadioBrowseMultiPaneHorizontalFragment) fragment).checkFragmentAvailability(MediaUtils
                    .findFragment(getActivity(), MediaFragment.class.getSimpleName()))) {
                mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SCAN_FRAGMENT);
            }
        }
        if (mBandMode == RadioConstants.Band.BAND_FM
                && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
            mScanType = MediaConstants.CONST_TRUE;
            loadStationList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load station list.
     */
    private void loadStationList() {
        TraceLog.entryLog();
        if (mBandMode == RadioConstants.Band.BAND_AM) {
            MediaUtils.setAmStationSortTypeLastMode(mSortMode);
        } else if (mBandMode == RadioConstants.Band.BAND_FM) {
            MediaUtils.setFmStationSortTypeLastMode(mSortMode);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Not a radio source");
        }
        TraceLog.log(Log.INFO, TAG, "Sort Mode" + mSortMode);
        mLogUtility.info(DabHmiLogIds.RBSF_SORT_BUTTON_VISIBILITY, mSortMode);
        if (mBandMode == RadioConstants.Band.BAND_FM
                && mRadioBrowseScanPresenter.getFm2Presence() == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
            mRecyclerViewScanList.setLetterPopupEnabled(true);
            mProgressStatus = MediaConstants.SCAN_PROGRESS_MAX_VALUE;
            mRadioBrowseScanPresenter.requestGetStationList(mBandMode,
                    RadioConstants.DEFAULT_VALUE, RadioConstants.DEFAULT_VALUE, mSortMode);
        } else {
            mRecyclerViewScanList.setLetterPopupEnabled(false);
            if (mScanType) {
                mFrameLayoutProgress.setVisibility(View.VISIBLE);
                mLinearLayoutScanContainer.setVisibility(View.GONE);
                if (mBandMode == RadioConstants.Band.BAND_AM || (mBandMode == RadioConstants.Band.BAND_FM
                        && mFm2Presence != RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)) {
                    mRelativeLayoutRetry.setVisibility(View.GONE);
                }
                mProgressStatus = MediaConstants.CONST_ZERO;
                mRadioBrowseScanPresenter.requestScanStationList(mSortMode);
            } else {
                mProgressStatus = MediaConstants.SCAN_PROGRESS_MAX_VALUE;
                mRadioBrowseScanPresenter.requestGetStationList(mBandMode,
                        RadioConstants.DEFAULT_VALUE, RadioConstants.DEFAULT_VALUE, mSortMode);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get next cursor position.
     * @param prevCursorPosition : previous cursor position
     * @return int : next cursor position
     */
    private int getNextCursorPosition(int prevCursorPosition) {
        TraceLog.entryLog();
        int nextCursorPosition = prevCursorPosition + mCurrentStepSize;
        if (mCurrentStepSize == MediaConstants.CONST_ONE) {
            if (nextCursorPosition >= mStationList.size()) {
                nextCursorPosition = mStationList.size() - MediaConstants.CONST_ONE;
            }
        } else {
            if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                if (nextCursorPosition < MediaConstants.CONST_ZERO) {
                    nextCursorPosition = MediaConstants.CONST_ZERO;
                }
            }
        }
        TraceLog.exitLog();
        mLogUtility.info(DabHmiLogIds.RADIO_BROWSE_SCAN_NEXT_CURSOR_POS, nextCursorPosition);
        return nextCursorPosition;
    }

    /**
     * @brief Method to set scroll bar visibility.
     * @param stationListSize : size of station list.
     */
    private void setScrollBarVisibility(int stationListSize) {
        TraceLog.entryLog();
        //Hiding the scroll Up/Down arrow button ,If station list size below 4.
        int marketArea = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getMarketArea();
        if (mScreenDensityTpoP) {
            if (stationListSize < MediaConstants.CONST_EIGHT) {
                updateScrollBarVisibility(MediaConstants.CONST_FALSE);
            } else {
                updateScrollBarVisibility(MediaConstants.CONST_TRUE);
            }
        } else if (mScreenDensitySeven
                && mBandMode == RadioConstants.Band.BAND_FM
                && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
            if (stationListSize >= MediaConstants.CONST_THREE
                    && marketArea == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
                updateScrollBarVisibility(MediaConstants.CONST_TRUE);
            } else if (stationListSize < MediaConstants.STATION_LIST_FOUR_ITEM_COUNT) {
                updateScrollBarVisibility(MediaConstants.CONST_FALSE);
            } else {
                updateScrollBarVisibility(MediaConstants.CONST_TRUE);
            }
        } else {
            if (stationListSize >= MediaConstants.CONST_THREE
                    && mBandMode == RadioConstants.Band.BAND_FM
                    && mFm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT
                    && marketArea == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
                updateScrollBarVisibility(MediaConstants.CONST_TRUE);
            } else if (stationListSize <= MediaConstants.STATION_LIST_FOUR_ITEM_COUNT) {
                updateScrollBarVisibility(MediaConstants.CONST_FALSE);
            } else if (!mScreenDensitySeven
                    && stationListSize == MediaConstants.STATION_LIST_FIVE_ITEM_COUNT) {
                updateScrollBarVisibility(MediaConstants.CONST_FALSE);
            } else {
                updateScrollBarVisibility(MediaConstants.CONST_TRUE);
            }
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "not mScreenDensitySeven dual tuner FM or mScreenDensityTpoP");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update scroll bar visibility based on screen size.
     * @param visibility : scroll bar visibility.
     */
    private void updateScrollBarVisibility(boolean visibility) {
        if (visibility) {
            mScrollContainer.setVisibility(View.VISIBLE);
        } else {
            mScrollContainer.setVisibility(View.GONE);
        }
        if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpoP) {
            mScroll.changeScrollUpAndDownButtonsVisibility(visibility);
        } else {
            mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(visibility);
        }
    }

    /**
     * @brief Method to set visibility of sort buttons.
     */
    private void setSortButtonVisibility() {
        TraceLog.entryLog();
        int marketArea = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getMarketArea();
        mLogUtility.info(DabHmiLogIds.RBSF_SORT_BUTTON_VISIBILITY, new Integer[]{marketArea, mBandMode});
        TraceLog.log(Log.INFO, TAG, "setSortButtonVisibility marketArea: " + marketArea);
        if ((mScreenDensitySeven || mScreenDensityTptf || mScreenDensityTpo
                || mScreenDensityEpf)
                && marketArea == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
            mConstraintLayoutSortButtons.setVisibility(View.VISIBLE);
        } else {
            mConstraintLayoutSortButtons.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    private int getKeySenseMuteStatus() {
        return mRadioBrowseScanPresenter.getKeySenseMuteStatus();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    private void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof RadioBrowseFragment) {
                ((RadioBrowseFragment) fragment).setMediaTabVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to play the selected station.
     * @param position : selected list item position.
     */
    private void tuneStation(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_STATION, position);
        mRadioBrowseScanPresenter.requestRadioMuteState();
        if (!mStationList.isEmpty() && position != MediaConstants.INVALID_POSITION) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioBrowseScanPresenter.showKeySenseEntertainmentPopup();
            } else {
                mRadioBrowseScanPresenter.setSelectedSource(mStationList
                        .get(position).getId().getBand());
                int tuneStatus = mRadioBrowseScanPresenter.tuneService(
                        mStationList.get(position).getId());
                mRadioBrowseScanPresenter.setLowestIndexPreset(true);
                mRadioBrowseScanPresenter.setStationSelectFromBrowse(true);
                TraceLog.log(Log.INFO, TAG, "tune station status " + tuneStatus);
                if (tuneStatus == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                    if (getFragmentManager() != null && mRadioBrowseStateChangeNotification != null) {
                        // For switching to now playing screen on back press.
                        mRadioBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                    }
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_GETING_FREQUENCY_STATUS);
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_STATION_INFO_ARRAY_LIST);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if current playing station is in station scan list and
     *        set highlighted index in RadioBrowseScanListAdapter to that position.
     * @param stationInfo : Object of stationInfo class.
     */
    private void setPlayingStationIndex(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null && mAdapter != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_PLAYING_FREQ,
                    stationInfo.getFrequency());
            mAdapter.setCurrentStationInfo(stationInfo);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveDownList(int stepSize) {
        TraceLog.entryLog();
        if (!mStationList.isEmpty() && mAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            mLogUtility.info(DabHmiLogIds.RADIO_BROWSE_SCAN_CURSOR_DOWN,
                    new Integer[]{stepSize, MediaUtils.booleanToInt(mAdapter.getCursorVisibility())});
            if (!mAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewScanList.getLayoutManager();
                int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
                updateSelectedListItem(firstVisiblePosition);
                mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }

            for (int index = MediaConstants.INDEX_ZERO; index < stepSize; index++) {
                int delayMillis = index * MediaConstants.CONST_TEN;
                mCurrentStepSize = MediaConstants.CONST_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationList or adapter");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob scroll to left.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveUpList(int stepSize) {
        TraceLog.entryLog();
        if (!mStationList.isEmpty() && mAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            mLogUtility.info(DabHmiLogIds.RADIO_BROWSE_SCAN_CURSOR_UP,
                    new Integer[]{stepSize, MediaUtils.booleanToInt(mAdapter.getCursorVisibility())});
            if (!mAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewScanList.getLayoutManager();
                int lastVisiblePosition = layoutManager.findLastVisibleItemPosition();
                updateSelectedListItem(lastVisiblePosition);
                mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }

            for (int index = MediaConstants.INDEX_ZERO; index < stepSize; index++) {
                int delayMillis = index * MediaConstants.CONST_TEN;
                mCurrentStepSize = MediaConstants.CONST_MINUS_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationList or adapter");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel scan process.
     */
    private void cancelScanning() {
        mRadioBrowseScanPresenter.cancelRequestScanStationList();
    }

    /**
     * @brief Method to highlight preset list item in browse preset manager.
     * @param position : position of selected item.
     */
    public void updateSelectedListItem(int position) {
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_UPDATE_SELECTED_LIST_ITEM_POS,
                position);
        if (mAdapter != null) {
            mAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to set IRadioBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of IRadioBrowseStateChangeNotification.
     */
    public void setRadioSwitchTabListener(IRadioBrowseStateChangeNotification
                                                  stateChangeNotification) {
        mRadioBrowseStateChangeNotification = stateChangeNotification;
    }

    /**
     * @brief Lifecycle method onAttach.
     * @param context : instance of application context.
     */
    @Override
    public void onAttach(Context context) {
        TraceLog.entryLog();
        super.onAttach(context);
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        super.onDestroyView();
        mContext = null;
        mFragmentLog.logOnDestroyView();
        int tabIndex = ServiceInterfaceManager.getInstance().getMediaHmiData().getTabIndex();
        if (mScreenDensitySeven && tabIndex == MediaConstants.TabIndex.BROWSE) {
            mRadioBrowseScanPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
            setMediaTabVisibility(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        mContext = null;
        mRadioBrowseStateChangeNotification = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Interface method for theme change.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_ONROOT_VIEW_UPDATE);
        if (mAdapter != null) {
            updateStationList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to show retry layout.
     */
    private void showRetrylayout() {
        TraceLog.entryLog();
        mFrameLayoutProgress.setVisibility(View.GONE);
        mLinearLayoutScanContainer.setVisibility(View.GONE);
        mLogUtility.info(DabHmiLogIds.RADIO_SCAN_RETRY_POP_UP, "showRetrylayout");
        if (mBandMode == RadioConstants.Band.BAND_AM || (mBandMode == RadioConstants.Band.BAND_FM
                && mFm2Presence != RadioConstants.fm2Proxy.FM2_PROXY_PRESENT)) {
            mRelativeLayoutRetry.setVisibility(View.VISIBLE);
            mLogUtility.info(DabHmiLogIds.RADIO_SCAN_RETRY_POP_UP, "VISIBLE");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewScanList != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE, "RadioBrowseScanFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW, "RadioBrowseScanFragment");
                mViewTreeObserver = mRecyclerViewScanList.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioBrowseScanFragment SrcSltFrag:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globalLayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_RGTR_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewScanList != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "RadioBrowseScanFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "RadioBrowseScanFragment");
                mViewTreeObserver = mRecyclerViewScanList.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioBrowseScanFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to set sort button highlight.
     */
    private void setSortButtonHighlight() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RBSF_SORT_BUTTON);
        if (mSortMode == RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY) {
            mFrequencySortButton.setSelected(true);
            mFrequencySortButton.setClickable(false);
            mStrengthSortButton.setSelected(false);
            mStrengthSortButton.setClickable(true);
        } else if (mSortMode == RadioConstants.SORT_MODE.SORT_MODE_SIGNALSTRENGTH) {
            mFrequencySortButton.setSelected(false);
            mFrequencySortButton.setClickable(true);
            mStrengthSortButton.setSelected(true);
            mStrengthSortButton.setClickable(false);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "else case for sortMode");
        }
        TraceLog.exitLog();
    }
}
