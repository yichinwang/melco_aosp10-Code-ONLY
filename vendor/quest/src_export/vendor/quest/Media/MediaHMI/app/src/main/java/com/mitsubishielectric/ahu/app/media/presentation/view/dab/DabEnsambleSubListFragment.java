/**
 * @file        DabEnsambleSubListFragment.java
 * @brief       This file contains the implementation
 *              of the Dab fetching data and progress display fragment
 * @copyright   COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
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
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioBrowseScanPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioBrowseScanPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.DabBrowseEnsembleSubListPresenterImp;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.dab.IDabBrowseEnsembleSubListPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.IThemeRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabEnsambleSubListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioBrowseScanView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlaybackControlView;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for DabEnsambleSubListFragment class.
 *        It contains the implementation RadioBrowseScanView.
 *        required to fulfill the fragment.
 */
public class DabEnsambleSubListFragment extends MediaBaseFragment
        implements IRadioBrowseScanView, View.OnClickListener, ListPageScrollerFragment
        .ScrollFragmentInteractionListener, IRecyclerViewClickListener,
        IDabBrowseEnsembleSubListView, IRadioPlaybackControlView,
         ScrollBarFragment.ScrollFragmentInteractionListener, IRootUpdater {

    /**
     * Variable to store the constant value for full width.
     */
    private static final float FULL_WIDTH_PERCENTAGE = 0.9578F;
    /**
     * Variable to store the constant value Null.
     */
    private static final String LOG_CONSTANT_NULL = "Scroll Fragment Null";

    /**
     * Variable to store the constant value for normal width.
     */
    private static final float NORMAL_WIDTH_PERCENTAGE = 0.8594F;

    /**
     * Variable to store the list of station info.
     */
    private ArrayList<StationInfo> mDabEnsambleStationInfoArrayList = new ArrayList<>();

    /**
     * Variable to store temporary ensemble list.
     */
    private List<StationInfo> mTempEnsembleList = new ArrayList<>();

    /**
     * Variable to store object of ListPageScrollerFragment for scrolling.
     */
    private ListPageScrollerFragment mDabEnsambleSubListPageScrollerFragment;

    /**
     * Variable to store object of RecyclerView to show the Dab list.
     */
    private FastScrollRecyclerView mRecyclerViewDabEnsambleSubList;

    /**
     * Variable to store object of LinearLayout for fragment container.
     */
    private LinearLayout mLinearLayoutDabContainer;

    /**
     * Variable to store object of LinearLayout for scan label.
     */
    private LinearLayout mLinearLayoutScanning;

    /**
     * Variable to store object of R1FrameLayout.
     */
    private FrameLayout mFrameLayoutScrollBar;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    private IRadioBrowseScanPresenter mRadioBrowseScanPresenter;

    /**
     * Variable to store station info.
     */
    private StationInfo mStationInfo;

    /**
     * Variable to store object of Guideline.
     */
    private Guideline mRecyclerWidthLayoutGuide;

    /**
     * Variable to store selected item position.
     */
    private int mDabEnsambleSubListSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store IRadioBrowseStateChangeNotification.
     */
    private IRadioBrowseStateChangeNotification mDabBrowseStateChangeNotification;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable check the hardkey registered status.
     */
    private boolean mIsHardKeyButtonRegistered = false;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep Context object.
     */
    private Context mContext;

    /**
     * Variable to keep refresh list button object in 7 inch display.
     */
    private Button mRefreshListButton;

    /**
     * Variable to keep loading text view object for 7 inch.
     */
    private TextView mLoadingText;

    /**
     * Variable to store object of DabEnsambleListAdapter.
     */
    private DabEnsambleSubListAdapter mDabEnsambleSubListAdapter;

    /**
     * Variable to store object of IRadioBrowseScanPresenter.
     */
    private IDabBrowseEnsembleSubListPresenter mDabBrowseEnsembleSubListListPresenter;

    /**
     * Variable to store clicked position.
     */
    private int mEnsembleClickedPosition = RadioConstants.INVALID_VALUE;

    /**
     * Variable to store ensemble name
     */
    private String mEnsembleName;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IRadioPlaybackControlPresenter mDabPlaybackControlPresenter;

    /**
     * Variable to store status of ensemble list update.
     */
    private boolean mIsEnsembleListUpdated = false;

    /**
     * Variable to store current screen size.
     */
    private int mScreenSize;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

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
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();

    /**
     * Variable to store EnsembleInfo List object.
     **/
    private List<EnsembleInfo> mEnsembleInfoList;

    /**
     * Variable to store back button layout.
     */
    private LinearLayout mLinearLayoutBackPress;

    /**
     * Variable to store mIsUnSubscribedOnScreenOff status.
     */
    private boolean mIsUnSubscribedOnScreenOff = false;

    /**
     * Variable to store cursor Move Runnable.
     */
    private Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int prevCursorPosition = mDabEnsambleSubListAdapter.getCursorItemPosition();
            int nextCursorPosition = getNextCursorPosition(prevCursorPosition);
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mRecyclerViewDabEnsambleSubList.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            boolean isHighlightedItemVisible = (nextCursorPosition >= firstVisiblePosition
                    && nextCursorPosition <= lastVisiblePosition);
            if (!isHighlightedItemVisible) {
                layoutManager.scrollToPosition(nextCursorPosition);
            }
            updateSelectedListItem(nextCursorPosition);
            mDabEnsambleSubListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        }
    };

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if ((getContext() != null && mRecyclerViewDabEnsambleSubList != null && isAdded())
                && (MediaUtils.isTenPointOneL(getContext())
                || MediaUtils.isEightPointFour(getContext()))) {
            mScroll.initialize((int) getContext().getResources().getDimension(
                    R.dimen.dab_list_item_layout_height), mScrollDisplacement,
                    mRecyclerViewDabEnsambleSubList);
        } else {
            if (getContext() != null && mRecyclerViewDabEnsambleSubList != null
                    && mDabEnsambleSubListPageScrollerFragment != null) {
                mDabEnsambleSubListPageScrollerFragment.initialize(mRecyclerViewDabEnsambleSubList.getHeight());
            }
        }
    };

    /**
     * @brief constructor of DabEnsambleSubListFragment.
     */
    public DabEnsambleSubListFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabBrowseEnsembleSubListListPresenter = new DabBrowseEnsembleSubListPresenterImp(this);
        mRadioBrowseScanPresenter = new RadioBrowseScanPresenterImpl(this);
        mDabPlaybackControlPresenter = new RadioPlaybackControlPresenterImpl(this);
    }

    /**
     * @brief  onCreate Method
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mDabBrowseEnsembleSubListListPresenter.start();

    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater           : object of LayoutInflater.
     * @param  container          : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View               : return the View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mIsEnsembleListUpdated = false;
        mScreenSize = ScreenResolution.getInstance(getActivity()).getScreenSize();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_dab_ensamble_sub_list,
                container, false);
        mContext = view.getContext();
        Bundle bundle = getArguments();
        mEnsembleClickedPosition = bundle.getInt("position");
        mEnsembleName = bundle.getString("ensembleName");
        initializeUi(view);
        if (ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
            ((SimpleItemAnimator) mRecyclerViewDabEnsambleSubList.getItemAnimator()).setSupportsChangeAnimations(false);

            mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerViewDabEnsambleSubList, false);
            mScroll = new ScrollBarFragment();

            mScrollListener =  new RecyclerView.OnScrollListener()  {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mScrollDisplacement = mScroll.onScrollComplete(mRecyclerViewDabEnsambleSubList);
                }
            };
            mRecyclerViewDabEnsambleSubList.addOnScrollListener(mScrollListener);

            mRecyclerViewDabEnsambleSubList.setOnTouchListener(new View.OnTouchListener() {

                /**
                 * @brief Method notifies the touch event of recycler view.
                 * @param recyclerView : Object of the recycler view.
                 * @param event        : object of MotionEvent.
                 * */

                @Override
                public boolean onTouch(View recyclerView, MotionEvent event) {
                    int action = event.getAction();
                    if (isAdded() && mDabEnsambleSubListAdapter != null && action == MotionEvent.ACTION_DOWN
                            && mDabEnsambleSubListAdapter.getCursorVisibility()) {
                        mDabEnsambleSubListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                    }
                    return mBounceViewListener.onTouchView(recyclerView, event);
                }
            });


            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mRecyclerViewDabEnsambleSubList.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        /**
                         * @brief Method initializes the Common Control scroll bar component.
                         */

                        @Override
                        public void onGlobalLayout() {
                            int initialPosition = mRecyclerViewDabEnsambleSubList.computeVerticalScrollOffset();
                            if (mDabEnsambleSubListAdapter != null && isAdded()) {
                                if (mScrollDisplacement > 0) {
                                    mScroll.initialize((int) getActivity().getResources().getDimension(
                                            R.dimen.dab_list_item_layout_height), mScrollDisplacement,
                                             mRecyclerViewDabEnsambleSubList);
                                } else {
                                    mScroll.initialize((int) getActivity().getResources().getDimension(
                                            R.dimen.dab_list_item_layout_height), mScrollDisplacement,
                                             mRecyclerViewDabEnsambleSubList);
                                    mScrollDisplacement = initialPosition;
                                }
                                mRecyclerViewDabEnsambleSubList.getViewTreeObserver().removeOnGlobalLayoutListener(
                                        this);
                            }
                        }
                    });

            mRecyclerViewDabEnsambleSubList.setVerticalScrollBarEnabled(false);
            mRecyclerViewDabEnsambleSubList.setFastScrollEnabled(false);
            mRecyclerViewDabEnsambleSubList.setOnScrollChangeListener(new View.OnScrollChangeListener() {

                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    TraceLog.entryLog();
                    if (mScroll != null) {
                        mScroll.updateUpDownVisibility(mLinearLayoutManager,
                                mDabEnsambleSubListAdapter.getItemCount());
                    }
                    TraceLog.exitLog();
                }
            });

        } else {
            mDabEnsambleSubListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar, mDabEnsambleSubListPageScrollerFragment)
                    .commitAllowingStateLoss();
            mDabEnsambleSubListPageScrollerFragment.addScrollFragmentInteractionListener(this);

            mRecyclerViewDabEnsambleSubList.setOnScrollChangeListener(new View.OnScrollChangeListener() {

                /**
                 * @param view       : Object of the recycler view.
                 * @param scrollX    : new Horizontal displacement.
                 * @param scrollY    : new Vertical displacement.
                 * @param oldScrollX : old Horizontal displacement.
                 * @param oldScrollY : old Vertical displacement.
                 * @brief Method notifies the Scroll Bar that the scroll view has changed.
                 */

                @Override
                public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    TraceLog.entryLog();
                    if (isAdded() && isVisible() && mDabEnsambleSubListAdapter != null) {
                        mDabEnsambleSubListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mDabEnsambleSubListAdapter.getItemCount());
                    }
                    TraceLog.exitLog();
                }
            });
        }
        if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
            mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
            //Fetching Dab station list
            TraceLog.log(Log.INFO, TAG, "mStationInfo" + mStationInfo.toString());
        }
        mDabEnsambleSubListAdapter = new DabEnsambleSubListAdapter(getContext(),
                this, mStationInfo);
        mDabEnsambleSubListAdapter.setStationInfoArrayList(mDabEnsambleStationInfoArrayList);
        mRecyclerViewDabEnsambleSubList.setAdapter(mDabEnsambleSubListAdapter);
        showScrollButton();
        BounceViewHelper.addRecyclerView(mRecyclerViewDabEnsambleSubList);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief View click events.
     * @param view   : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_back_press) {
            onBackButtonClicked();
        } else if (viewId == R.id.button_dab_ensemble_refresh_list) {
            TraceLog.log(Log.INFO, TAG, "clicked button_dab_ensemble_refresh_list");
            TraceLog.log(Log.INFO, TAG, "clicked buttonposition: " + mEnsembleClickedPosition);
            mLogUtility.info(DabHmiLogIds.DAB_ENSEMBLE_REFRESH_CLICK_ENSEMBLE_POSITION, mEnsembleClickedPosition);
            if (mEnsembleClickedPosition != MediaConstants.INVALID_POSITION) {
                mLinearLayoutScanning.setVisibility(View.VISIBLE);
                mRefreshListButton.setVisibility(View.INVISIBLE);
                mIsEnsembleListUpdated = false;
                mLinearLayoutDabContainer.setVisibility(View.GONE);
                mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                new Handler().postDelayed(this::getFilteredStationListByEnsemble,
                        MediaConstants.REFRESH_LIST_HANDLER_DELAY);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Default method invoked");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Click event of recycler view item.
     * @param view       : object of View.
     * @param position   : Item position.
     */
    @Override
    public void onClick(View view, int position) {
        TraceLog.entryLog();
        // Tune method to play the selected station.
        TraceLog.log(Log.INFO, TAG, "Sub Ensemble List clicked Position" + position);
        int response = mDabPlaybackControlPresenter.clearFilteredStationList(RadioConstants.Band.BAND_DAB);
        TraceLog.log(Log.INFO, TAG, "Response : " + response);
        tuneStation(position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    private void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof DabBrowseFragment) {
                ((DabBrowseFragment) fragment).setMediaTabVisibility(visibility);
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
            if (nextCursorPosition >= mDabEnsambleStationInfoArrayList.size()) {
                nextCursorPosition = mDabEnsambleStationInfoArrayList.size() - MediaConstants.CONST_ONE;
            }
        } else {
            if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                if (nextCursorPosition < MediaConstants.CONST_ZERO) {
                    nextCursorPosition = MediaConstants.CONST_ZERO;
                }
            }
        }
        TraceLog.exitLog();
        return nextCursorPosition;
    }

    /**
     * @brief Tune method to play the selected station.
     * @param position : selected list item position.
     */
    private void tuneStation(int position) {
        TraceLog.entryLog();
        mRadioBrowseScanPresenter.requestRadioMuteState();
        if (!mDabEnsambleStationInfoArrayList.isEmpty() && position != MediaConstants.INVALID_POSITION) {
            mRadioBrowseScanPresenter.setSelectedSource(mDabEnsambleStationInfoArrayList
                    .get(position).getId().getBand());
            int tuneStatus = mRadioBrowseScanPresenter.tuneService(
                    mDabEnsambleStationInfoArrayList.get(position).getId());
            mRadioBrowseScanPresenter.setLowestIndexPreset(true);
            mRadioBrowseScanPresenter.setStationSelectFromBrowse(true);
            TraceLog.log(Log.INFO, TAG, "tune station status " + tuneStatus);
            // Update the position in adapter
            if (mDabEnsambleSubListAdapter != null) {
                mDabEnsambleSubListAdapter.setCurrentStationInfo(mDabEnsambleStationInfoArrayList.get(position));
            }
            if (tuneStatus == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                if (getFragmentManager() != null && (mDabBrowseStateChangeNotification != null)) {
                    // For switching to now playing screen on back press.
                    mDabBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getting frequency status is failed");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "tune list is empty ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll up and down arrow button.
     */
    private void showScrollButton() {
        TraceLog.entryLog();
        Runnable runnable = () -> {
            if (isAdded() && mDabEnsambleSubListPageScrollerFragment != null
                    && mDabEnsambleSubListAdapter != null
                    && mLinearLayoutManager != null) {
                TraceLog.log(Log.INFO, TAG, "showScrollButton() first"
                        + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() + " last :"
                        + mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mDabEnsambleSubListAdapter.getItemCount());
                if (mDabEnsambleStationInfoArrayList == null || mDabEnsambleStationInfoArrayList.isEmpty()) {
                    mDabEnsambleSubListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    setFullWidthForRecyclerView(true);
                } else if (mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() == RadioConstants.ZERO_VALUE
                        && (mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mDabEnsambleSubListAdapter.getItemCount() - RadioConstants.ONE_VALUE
                        || mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == RadioConstants.INVALID_VALUE)) {
                    mDabEnsambleSubListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                    TraceLog.log(Log.INFO, TAG, "mLinearLayoutManager is not null");
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    setFullWidthForRecyclerView(true);
                } else  {
                    mDabEnsambleSubListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                    setFullWidthForRecyclerView(false);
                    mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
                }
            } else if (isAdded() && mScroll != null
                    && mDabEnsambleSubListAdapter != null
                    && mLinearLayoutManager != null) {
                TraceLog.log(Log.INFO, TAG, "showScrollButton() first"
                        + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() + " last :"
                        + mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mDabEnsambleSubListAdapter.getItemCount());
                if (mDabEnsambleStationInfoArrayList == null || mDabEnsambleStationInfoArrayList.isEmpty()) {
                    mScroll.changeScrollUpAndDownButtonsVisibility(false);
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    setFullWidthForRecyclerView(true);
                } else if (mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() == RadioConstants.ZERO_VALUE
                        && (mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mDabEnsambleSubListAdapter.getItemCount() - RadioConstants.ONE_VALUE
                        || mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == RadioConstants.INVALID_VALUE)) {
                    mScroll.changeScrollUpAndDownButtonsVisibility(false);
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                    TraceLog.log(Log.INFO, TAG, "visible position zero");
                    setFullWidthForRecyclerView(true);
                } else  {
                    mScroll.changeScrollUpAndDownButtonsVisibility(true);
                    setFullWidthForRecyclerView(false);
                    mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, TAG, LOG_CONSTANT_NULL);
            }
        };
        new Handler().postDelayed(runnable, RadioConstants.ZERO_VALUE);
        TraceLog.exitLog();
    }


    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        if (context instanceof IThemeRootUpdater) {
            TraceLog.log(Log.INFO, TAG, "Registered theme listener");
            ((IThemeRootUpdater) context).setRootUpdater(this);
        }
        TraceLog.entryLog();
    }

    /**
     * @brief onDestroy Method
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mDabEnsambleStationInfoArrayList = new ArrayList<>();
        mDabBrowseEnsembleSubListListPresenter.stop();
    }

    /**
     * @brief Ondestroy view.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mRecyclerViewDabEnsambleSubList != null) {
            if (mScrollListener != null) {
                mRecyclerViewDabEnsambleSubList.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabEnsembleSubList onDestroyView mRecyclerViewDabEnsambleSubList");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Initialize the widgets.
     * @param view : object of View.
     */
    private void initializeUi(View view) {
        TraceLog.entryLog();
        mLinearLayoutDabContainer = view.findViewById(R.id.linear_layout_ensamble_list_container);
        mFrameLayoutScrollBar = view.findViewById(R.id.frame_layout_scroll_bar);
        mLinearLayoutBackPress = view.findViewById(R.id.linear_layout_back_press);
        mRecyclerWidthLayoutGuide = view.findViewById(R.id.guideline_vertical_divider_recycler_width);
        mLinearLayoutBackPress.setOnClickListener(DabEnsambleSubListFragment.this);
        TextView textDabTitle = view.findViewById(R.id.text_ensamble_title);
        textDabTitle.setText(mEnsembleName);
        mRefreshListButton = view.findViewById(R.id.button_dab_ensemble_refresh_list);
        mRefreshListButton.setText(MediaUtils.getStringFromResource(view.getContext(),
                    hmi.common.resources.R.string.media_dab_refresh_list));
        mRefreshListButton.setOnClickListener(this);
        mLinearLayoutScanning = view.findViewById(R.id.linear_layout_scanning);
        mLinearLayoutScanning.setVisibility(View.GONE);
        mLoadingText = view.findViewById(R.id.text_scan_msg);
        mLoadingText.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_scanning_msg));
        mRecyclerViewDabEnsambleSubList = view.findViewById(R.id.recycler_ensamble_list);
        mLinearLayoutManager = new LinearLayoutManager(getActivity());
        mRecyclerViewDabEnsambleSubList.setLayoutManager(mLinearLayoutManager);
        mFrameLayoutScrollBar.setVisibility(View.GONE);
        // Making highlighted item to zero
        mDabEnsambleSubListSelectedItemPosition = MediaConstants.INVALID_POSITION;
        setEnsembleSubList();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse preset manager.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_UPDATE_SELECTED_LIST_ITEM_POS,
                position);
        if (mDabEnsambleSubListAdapter != null) {
            mDabEnsambleSubListAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        setMediaTabVisibility(false);
        registerGlobalLayoutListener();
        manageHardKeySubscription();
        //for highlighting the current playing station.
        if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
            mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
            mDabEnsambleSubListAdapter.setCurrentStationInfo(mStationInfo);
            mDabEnsambleSubListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method.
     */
    @Override
    public void onPause() {
        super.onPause();
        manageHardKeyUnSubscription();
        unRegisterGlobalLayoutListener();
    }

    /**
     * @brief Method to be notified for HK Back Btn press.
     */
    @Override
    public void onBackButtonPressed() {
        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onHardKeyBackPress");
        onBackButtonClicked();
    }

    /**
     * @brief  Method to notify the screen off status
     * @param  isScreenOn : Screen on status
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
            if (mLinearLayoutBackPress != null && checkBackBtnVisibility(mLinearLayoutBackPress)) {
                mRadioBrowseScanPresenter.subscribeHkBackBtn();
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
            if (mLinearLayoutBackPress != null && checkBackBtnVisibility(mLinearLayoutBackPress)) {
                mRadioBrowseScanPresenter.unsubscribeHkBackBtn();
                mIsHardKeyButtonRegistered = false;
                mLogUtility.info(DabHmiLogIds.DAB_HARD_KEY_UNSUBSCRIBED, "unsubscribeHKBackBtn");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel scan while tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        setMediaTabVisibility(false);
        if (mRadioBrowseScanPresenter.getRadioStationInfo() != null) {
            mStationInfo = mRadioBrowseScanPresenter.getRadioStationInfo();
            mDabEnsambleSubListAdapter.setCurrentStationInfo(mStationInfo);
        }
        // Assigning current selected fragment as browse ensemble child fragment
        mDabBrowseEnsembleSubListListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.ENSEMBLE_CHILD_FRAGMENT);
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        mDabEnsambleSubListAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            // Disable pager swipe.
            if ((mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                    || mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR)
                    && (getActivity() != null)) {
                setMediaTabVisibility(false);
            }
        }, MediaConstants.DELAY_MEDIA_TAB);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the screen size.
     * @return int : Value corresponding to the screen size.
     */
    public int getScreenSize() {
        return ScreenResolution.getInstance(getContext()).getScreenSize();
    }

    /**
     * @brief Method for notify source change from dab service.
     * @param stateInfo : Object of SourceStateInfo class.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo stateInfo) {
        TraceLog.entryLog();
        if (stateInfo != null) {
            if (!MediaUtils.isMediaSource(stateInfo.getSourceType())) {
                handleSourceChange(stateInfo);
            } else {
                TraceLog.log(Log.INFO, TAG, "Active source is not Radio");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for handling the source update.
     * @param stateInfo : source state info.
     */
    private void handleSourceChange(SourceStateInfo stateInfo) {
        TraceLog.entryLog();
        if (stateInfo != null) {
            int activeSourceType = stateInfo.getSourceType();
            int sortMode = RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY;
            mLogUtility.info(DabHmiLogIds.DESLF_HANDLE_SOURCE_CHANGE, sortMode);
            if (getFragmentManager() != null) {
                mRadioBrowseScanPresenter.requestGetStationList(activeSourceType, RadioConstants.DEFAULT_VALUE,
                        RadioConstants.DEFAULT_VALUE, sortMode);
            }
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
        }
        mDabBrowseEnsembleSubListListPresenter.setPlayingStationIndex(stationInfo,
                mDabEnsambleSubListAdapter, mDabEnsambleStationInfoArrayList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll list item  using common control.
     * @param position : scroll the bar based on this value.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(getContext())
                || MediaUtils.isTenPointTwoFive(getContext())) {
            mRecyclerViewDabEnsambleSubList.stopScroll();
            mRecyclerViewDabEnsambleSubList.scrollBy(MediaConstants.CONST_ZERO, position);
            if (mDabEnsambleSubListAdapter != null
                    && mDabEnsambleSubListAdapter.getCursorVisibility()) {
                mDabEnsambleSubListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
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
        if (MediaUtils.isEightPointFour(getContext())
                || MediaUtils.isTenPointOneL(getContext())) {
            if (mLinearLayoutManager.findLastVisibleItemPosition()
                    == mRecyclerViewDabEnsambleSubList.getAdapter().getItemCount() - 1) {
                mRecyclerViewDabEnsambleSubList.smoothScrollToPosition(position);
            } else {
                mLinearLayoutManager.scrollToPositionWithOffset(position, 0);
            }
            if (mDabEnsambleSubListAdapter != null
                    && mDabEnsambleSubListAdapter.getCursorVisibility()) {
                mDabEnsambleSubListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.entryLog();
        mLogUtility.warn(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_KNOB_EVENT_ENTER_KEY_PRESS);
        // Checking whether the current fragment is visible or not.
        if (mDabBrowseEnsembleSubListListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.ENSEMBLE_CHILD_FRAGMENT
                && mDabEnsambleSubListAdapter != null && mDabEnsambleSubListAdapter.getCursorVisibility()) {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
            int cursorItemPosition = mDabEnsambleSubListAdapter.getCursorItemPosition();
            // Tune method to play the selected station.
            tuneStation(cursorItemPosition);
        } else {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                    + mDabBrowseEnsembleSubListListPresenter.getCurrentFragment());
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
        super.onTuneKnobScrolledRight(stepSize);
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_RIGHT_POS, stepSize);
        // Checking whether the current fragment is visible or not.
        if (mDabBrowseEnsembleSubListListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.ENSEMBLE_CHILD_FRAGMENT) {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Change the selected list item position up.
            cursorMoveDownList(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required");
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
        super.onTuneKnobScrolledLeft(stepSize);
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_SCROLL_LEFT_POS, stepSize);
        // Checking whether the current fragment is visible or not.
        if (mDabBrowseEnsembleSubListListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.ENSEMBLE_CHILD_FRAGMENT) {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in browse scan");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Change the selected list item position down.
            cursorMoveUpList(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required");
            mLogUtility.info(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveDownList(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP, stepSize);
        if (!mDabEnsambleStationInfoArrayList.isEmpty() && mDabEnsambleSubListAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            if (!mDabEnsambleSubListAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewDabEnsambleSubList.getLayoutManager();
                int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
                updateSelectedListItem(firstVisiblePosition);
                mDabEnsambleSubListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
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
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveUpList(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN, stepSize);
        if (!mDabEnsambleStationInfoArrayList.isEmpty() && mDabEnsambleSubListAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            if (!mDabEnsambleSubListAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewDabEnsambleSubList.getLayoutManager();
                int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
                updateSelectedListItem(lastVisiblePosition);
                mDabEnsambleSubListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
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
     * @brief Method to set IDabBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of IDabBrowseStateChangeNotification.
     */
    public void setDabSwitchTabListener(IRadioBrowseStateChangeNotification
                                                stateChangeNotification) {
        mDabBrowseStateChangeNotification = stateChangeNotification;
    }

    /**
     * @brief Get response from service about station list completion.
     * @param stationListScanStatus :Station list scan status value.
     */
    @Override
    public void onNotifyRequestStationListComplete(int stationListScanStatus) {
        //station list update completed
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyRequestStationLstComplete Fragment stationListScanStatus"
                + stationListScanStatus);
        mLogUtility.info(DabHmiLogIds.DAB_ENSEMBLE_SUB_LIST_COMPLETE_LIST, stationListScanStatus);
        if (stationListScanStatus == RadioConstants.RequestResult.REQUEST_RESULT_COMPLETE) {
            //update station list
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "mIsEnsembleListUpdated" + mIsEnsembleListUpdated);
            if (!mIsEnsembleListUpdated) {
                mRefreshListButton.setVisibility(View.VISIBLE);
                TraceLog.log(Log.INFO, TAG, "Partial List stationInfoList Size :" + mTempEnsembleList.size());
                mLogUtility.info(DabHmiLogIds.DAB_ENSEMBLE_SUB_LIST_UPDATE_LIST,
                        mTempEnsembleList.toString());
                mLinearLayoutScanning.setVisibility(View.GONE);
                mLinearLayoutDabContainer.setVisibility(View.VISIBLE);

                mLogUtility.info(DabHmiLogIds.NOTIFY_ENSEMBLE_TEMP_COMPLETE, mTempEnsembleList.size());
                mDabEnsambleStationInfoArrayList = mDabBrowseEnsembleSubListListPresenter
                        .updateStationList(mDabEnsambleStationInfoArrayList,
                                mTempEnsembleList, mDabEnsambleSubListAdapter,
                                mLinearLayoutDabContainer, this, mStationInfo);
                mTempEnsembleList.clear();
                mIsEnsembleListUpdated = true;
                showScrollButton();
                if (mDabEnsambleSubListAdapter != null) {
                    updateStationList();
                }
            } else {
                mTempEnsembleList.clear();
            }
            TraceLog.exitLog();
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
        if (mDabEnsambleStationInfoArrayList != null) {
            mLogUtility.info(MediaHmiLogIds.DAB_ENSAMBLE_SUBLIST_SIZE, mDabEnsambleStationInfoArrayList.size());
            mDabEnsambleSubListAdapter.setStationInfoArrayList(mDabEnsambleStationInfoArrayList);
            mDabEnsambleSubListAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.info(MediaHmiLogIds.DAB_ENSAMBLE_SUBLIST_SIZE, RadioConstants.INVALID_VALUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get the Station list from service.
     * @param stationInfoList :Station info list.
     */
    @Override
    public void onNotifyRequestStationList(List<StationInfo> stationInfoList) {
        TraceLog.entryLog();
        synchronized (this) {
            if (mTempEnsembleList != null
                    && stationInfoList != null && !stationInfoList.isEmpty()) {
                mLogUtility.info(DabHmiLogIds.NOTIFY_ENSEMBLE, stationInfoList.size());
                if (!stationInfoList.equals(mTempEnsembleList)) {
                    mTempEnsembleList.addAll(stationInfoList);
                } else {
                    TraceLog.log(Log.INFO, TAG, "StationList and TempList are same");
                }
                mLogUtility.info(DabHmiLogIds.NOTIFY_ENSEMBLE_TEMP, mTempEnsembleList.size());
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ALL_LIST_NOTIFY_ENSEMBLE_LIST_EMPTY);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to notify value from DabEnsambleSubListAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mDabEnsambleSubListAdapter != null) {
            updateStationList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setBankScrollVisibility(boolean visibility) {
        TraceLog.entryLog();
        DabBrowseMultiPaneHorizontalFragment mediaFragment = (DabBrowseMultiPaneHorizontalFragment) getParentFragment();
        if (mediaFragment != null) {
            mediaFragment.setBankScrollVisibility(visibility);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the view to full width and normal width.
     * @param fullWidth : type of width to apply
     */
    private void setFullWidthForRecyclerView(boolean fullWidth) {
        TraceLog.entryLog();
        ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams)
                mRecyclerWidthLayoutGuide.getLayoutParams();
        if (fullWidth) {
            params.guidePercent = FULL_WIDTH_PERCENTAGE;
        } else {
            params.guidePercent = NORMAL_WIDTH_PERCENTAGE;
        }
        mRecyclerWidthLayoutGuide.setLayoutParams(params);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewDabEnsambleSubList != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "DabEnsambleSubListFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW,
                        "DabEnsambleSubListFragment");
                mViewTreeObserver = mRecyclerViewDabEnsambleSubList.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabEnsambleSubListFragment SrcSltFrag:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globalLayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_RGTR_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewDabEnsambleSubList != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "DabEnsambleSubListFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "DabEnsambleSubListFragment");
                mViewTreeObserver = mRecyclerViewDabEnsambleSubList.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabEnsambleSubListFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method to get filtered station list by ensemble.
     */
    private void getFilteredStationListByEnsemble() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Total List Size" + mEnsembleInfoList.size()
                + "adapterPosition :" + mEnsembleClickedPosition);
        int responseValue = setFilteredStationListByEnsemble(
                RadioConstants.Band.BAND_DAB, mEnsembleInfoList);
        mLogUtility.info(DabHmiLogIds.DAB_ENSEMBLE_LIST_SIZE,
                "Total List Size" + mEnsembleInfoList.size()
                        + "adapterPosition :" + mEnsembleClickedPosition);
        TraceLog.log(Log.INFO, TAG, "Response" + responseValue);
        mLogUtility.info(DabHmiLogIds.DAB_ENSEMBLE_LIST_IN_STATION_LIST_FRAGMENT, responseValue);
        TraceLog.exitLog();
    }


    /**
     * @brief  Getting Ensemble of genre.
     * @param  band        : Band Id.
     * @param  ensembles   : Ensemble list.
     * @return Int         : Response value.
     */
    @Override
    public int setFilteredStationListByEnsemble(int band, List<EnsembleInfo> ensembles) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "band" + band + " ensembles" + ensembles.size());
        TraceLog.exitLog();
        return mDabBrowseEnsembleSubListListPresenter.setFilteredStationListByEnsemble(band, ensembles);
    }

    /**
     * @brief This function will be used to set
     *        the Ensemble list.
     *
     */
    private void setEnsembleSubList() {
        mEnsembleInfoList  = mDabBrowseEnsembleSubListListPresenter.getEnsembleSubList();
    }

    /**
     * Code to execute after the click of back button
     * in both hardkey and in layout
     */
    private void onBackButtonClicked() {
        if (getFragmentManager() != null) {
            // Assigning current selected fragment as browse fragment
            mDabBrowseEnsembleSubListListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
            getChildFragmentManager().popBackStack();
            mDabBrowseStateChangeNotification.popFragment(
                    RadioConstants.LastModeBrowseFragment.RADIO_DAB_ENSAMBLE_FRAGMENT, mEnsembleClickedPosition);
            // Code to hide the Top bar
            if (getContext() != null && (MediaUtils.isTenPointTwoFive(getContext())
                    || MediaUtils.isTenPointOneL(getContext())
                    || MediaUtils.isEightPointFour(getContext()))) {
                setBankScrollVisibility(true);
                setMediaTabVisibility(true);
            } else {
                setMediaTabVisibility(true);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "getFragmentManager is null");
        }
    }

    /**
     * @brief Method to check the visibility of back button.
     * @param backArrowLayout : back button.
     */
    private boolean checkBackBtnVisibility(LinearLayout backArrowLayout) {
        return backArrowLayout.getVisibility() == View.VISIBLE ? Boolean.TRUE : Boolean.FALSE;
    }
}