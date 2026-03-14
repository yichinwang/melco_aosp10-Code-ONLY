/**
 * @file        TracksPopupFragment.java
 * @brief       This file contains the implementation of tracks popup fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Pooja Hari
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseListItem;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.ITrackListPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.TrackListPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.TrackListPopupAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.HorizontalDotedProgressBar;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief   Implementation for TracksPopupFragment class.
 *          TracksPopupFragment class contains the implementations of TracksPopupFragment and
 *          also extends MediaBaseFragment class.
 */
public class TracksPopupFragment extends MediaBaseFragment implements ITrackListView, View.OnClickListener,
        IBrowseListItemClickListener, ScrollBarFragment.ScrollFragmentInteractionListener, IRootUpdater {
    /**
     * Constant value for track list item get count.
     */
    public static final int TRACK_LIST_ITEM_GET_COUNT = 1000;

    /**
     * Constant value for track list item get count.
     */
    public static final int TRACK_LIST_ITEM_GET_COUNT_IDEVICE = 100;

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Static final int to store delay of cursor movement for tune knob.
     */
    private static final int DELAY_CURSOR_MOVE = MediaConstants.CONST_TEN;
    /**
     * Static final int to store delay for browse enter action
     */
    private static final int BROWSE_ENTER_ACTION_DELAY = MediaConstants.BROWSE_ENTER_ACTION_DELAY;
    /**
     * Variable to store the list of BrowseListItem which is added to adapter
     */
    private List<BrowseListItem> mBrowseArrayList = new ArrayList<>();
    /**
     * Variable to hold track list id
     */
    private List<String> mTrackIdList = new ArrayList<>();
    /**
     * variable to hold browse list object
     */
    private BrowseList mBrowseList;
    /**
     * Layout for scroll bar.
     */
    private FrameLayout mFrameLayoutScrollBar;
    /**
     * Member for the FastScroll Recycler view to implement track list.
     */
    private FastScrollRecyclerView mTrackListRecyclerView;
    /**
     * Variable to store object of track list adapter.
     */
    private TrackListPopupAdapter mTrackListPopupAdapter;
    /**
     * Progress bar to scanning is ongoing status.
     */
    private View mProgressBar;
    /**
     * Variable to store current context.
     */
    private Context mContext;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;
    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;
    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();
    /**
     * Variable to store scroll Handler.
     */
    private Handler mScrollHandler = new Handler();
    /**
     * Variable to store TrackListAsyncTask object.
     */
    private TrackListAsyncTask mTrackListAsyncTask;
    /**
     * Variable to store changed playing song id.
     */
    private boolean mIsTrackChangedOnScrolling;
    /**
     * Variable to check user is scrolling or not.
     */
    private boolean mIsScrolling;
    /**
     * Variable to check user is tune knob scrolling or not.
     */
    private boolean mIsTuneKnobScrolling;
    /**
     * Variable to check BT now playing change event received or not.
     */
    private boolean mIsBtNowPlayingChange;
    /**
     * variable to keep the object of track list presenter.
     */
    private ITrackListPresenter mTrackListPresenter;
    /**
     * Variable to store ScrollBarFragment instance.
     */
    private ScrollBarFragment mScroll;
    /**
     * TextView to display no items.
     */
    private TextView mTextViewNoItem;
    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;
    /**
     * Variable to store current song Id
     */
    private int mCurrentSongId = MediaConstants.ITEM_INVALID;
    /**
     * Variable holds the total list item count.
     */
    private int mTotalListSize = MediaConstants.INDEX_ZERO;
    /**
     * Variable holds the initial list index.
     */
    private int mStartIndex = MediaConstants.INDEX_ZERO;
    /**
     * Variable holds the temp initial list index.
     */
    private int mTempStartIndex = MediaConstants.INDEX_ZERO;
    /**
     * Variable to sync the track list get thread
     */
    private Object mTrackListGetThreadSyncObject = new Object();
    /**
     * Variable to keep the track list get thread exit condition flag.
     */
    private boolean mTrackListGetThreadExitFlag = false;

    /**
     * Variable to keep the bta track highlight status
     */
    private int mCurrentSource;

    /**
     * Member variable to keep the unknown string resource value
     */
    private String mStringResourceUnknown;
    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;

    /**
     * Variable hold the instance of LinearLayoutManager.
     */
    private LinearLayoutManager mLayoutManager;

    /**
     * Variable to store the set current song scroll state.
     */
    private boolean mScrollToCurrentSongLock = false;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Variable to keep current scroll state.
     */
    private int mScrollState = RecyclerView.SCROLL_STATE_IDLE;

    /**
     * Variable to store the TrackListAsyncTask list.
     */
    private List<TrackListAsyncTask> mAsyncTaskArray = new ArrayList<>();

    /**
     * Variable to store total BTA track count.
     */
    private int mTotalBtTrack = MediaConstants.ITEM_INVALID;

    /**
     * Variable to store Timer object reference.
     */
    private Thread mTrackListTimerThread = new Thread(new Runnable() {
        @Override
        public void run() {
            if (mBrowseArrayList.isEmpty()) {
                String loadingString = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_list_loading_text);
                for (int listIndex = MediaConstants.CONST_ZERO; listIndex < mTotalListSize; listIndex++) {
                    BrowseListItem item = new BrowseListItem(String.valueOf(listIndex));
                    item.setListItemName(loadingString);
                    item.setItemState(MediaConstants.BrowseListItemState.DISABLED);
                    mBrowseArrayList.add(item);
                }
            }
            do {
                int itemCount = getItemCount(mTotalListSize, mStartIndex);
                TraceLog.log(Log.INFO, TAG, "Track list get timer "
                        + "mStartIndex : "
                        + mStartIndex
                        + "itemCount : "
                        + itemCount);
                mTempStartIndex = mStartIndex;
                if (itemCount > MediaConstants.CONST_ZERO) {
                    mTrackListPresenter.getCurrentTrackListItems(mStartIndex, itemCount);
                } else {
                    TraceLog.log(Log.INFO, TAG, "List fetch completed..." + itemCount);
                    mTrackListGetThreadExitFlag = true;
                    break;
                }
                boolean isIdevicePlaying = isIdevicePlaying();
                if (!isIdevicePlaying && itemCount != TRACK_LIST_ITEM_GET_COUNT) {
                    TraceLog.log(Log.INFO, TAG, "List fetch completed...");
                    mTrackListGetThreadExitFlag = true;
                    break;
                }
                if (isIdevicePlaying && itemCount != TRACK_LIST_ITEM_GET_COUNT_IDEVICE) {
                    TraceLog.log(Log.INFO, TAG, "List fetch completed for idevice...");
                    mTrackListGetThreadExitFlag = true;
                    break;
                }
                TraceLog.log(Log.INFO, TAG, "List fetch in progress...");
                if (!isIdevicePlaying) {
                    mStartIndex += TRACK_LIST_ITEM_GET_COUNT;
                } else {
                    mStartIndex += TRACK_LIST_ITEM_GET_COUNT_IDEVICE;
                }
                TraceLog.log(Log.INFO, TAG, "Track list get timer wait start...");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_FRAG_TRACK_LIST_THREAD_STATE,
                        "Tracks popup fragment wait starts" + mStartIndex);
                waitGetTrackListThread();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_FRAG_TRACK_LIST_THREAD_STATE,
                        "Tracks popup fragment wait ends");
                TraceLog.log(Log.INFO, TAG, "Track list get timer wait end...");
            } while (!mTrackListGetThreadExitFlag);
        }
    });

    /**
     * Variable to store cursor Move Runnable.
     */
    private Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int cursorPosition = mTrackListPopupAdapter.getCursorItemPosition();
            int newCursorPosition = cursorPosition + mCurrentStepSize;

            if (mCurrentStepSize == MediaConstants.SIZE_ONE) {
                if (newCursorPosition >= mBrowseArrayList.size()) {
                    newCursorPosition = mBrowseArrayList.size() - MediaConstants.SIZE_ONE;
                }
            } else if (mCurrentStepSize == MediaConstants.ITEM_INVALID) {
                if (newCursorPosition < MediaConstants.CONST_ZERO) {
                    newCursorPosition = MediaConstants.CONST_ZERO;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "newCursorPosition not updated");
            }
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mTrackListRecyclerView.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            boolean isHighlightedItemVisible = (newCursorPosition >= firstVisiblePosition
                    && newCursorPosition <= lastVisiblePosition);
            if (!isHighlightedItemVisible) {
                layoutManager.scrollToPosition(newCursorPosition);
            }
            mTrackListPopupAdapter.setCursorItemPosition(newCursorPosition);
            mTrackListPopupAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        }
    };

    /**
     * Variable to store scroll timeout runnable.
     */
    private Runnable mScrollTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_POPUP_SCROLL_RUNNABLE, mIsTrackChangedOnScrolling);
            if (mIsTrackChangedOnScrolling) {
                TrackInfo trackInfo = mTrackListPresenter.getCurrentTrackInfo();
                int currentSongId = MediaConstants.ITEM_INVALID;
                if (trackInfo != null) {
                    if (mCurrentSource != Constants.SourceType.BTA) {
                        if (trackInfo.getMediaMetaData() != null) {
                            currentSongId = trackInfo.getMediaMetaData().getAlbumId();
                        }
                    } else {
                        currentSongId = trackInfo.getCurrentTrack() - MediaConstants.INDEX_ONE;
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "TrackListFragment mScrollTimeoutRunnable trackInfo");
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_SCR_RUNN,
                        "mScrollTimeoutRunnable currentSongId" + currentSongId);
                TraceLog.log(Log.INFO, TAG, "mScrollTimeoutRunnable currentSongId"
                        + currentSongId);
                scrollToCurrentSong(currentSongId);
                mIsTrackChangedOnScrolling = MediaConstants.CONST_FALSE;
            }
            mIsScrolling = MediaConstants.CONST_FALSE;
        }
    };

    /**
     * @brief TracksPopupFragment constructor.
     */
    public TracksPopupFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                TracksPopupFragment.class.getSimpleName());
        mIsScrolling = MediaConstants.CONST_FALSE;
        mIsTuneKnobScrolling = MediaConstants.CONST_FALSE;
        mIsBtNowPlayingChange = MediaConstants.CONST_FALSE;
        mTrackListPresenter = new TrackListPresenterImpl(this);
        initBaseFragment(mTrackListPresenter);
    }

    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        mFragmentLog.logOnAttach();
        TraceLog.entryLog();
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        TraceLog.entryLog();
        mTrackListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(mGlobalLayoutListener);
        TraceLog.exitLog();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View inflatedView;
        inflatedView = inflater.inflate(R.layout.popup_media_track_list, container,
                MediaConstants.CONST_FALSE);
        mContext = inflatedView.getContext();
        mTextViewNoItem = inflatedView.findViewById(R.id.text_view_no_item);
        mTextViewNoItem.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_browse_list_no_items));
        mProgressBar = (HorizontalDotedProgressBar) inflatedView.findViewById(R.id.progress_bar_browse_list);
        mFrameLayoutScrollBar = inflatedView.findViewById(R.id.frame_layout_scroll_bar);
        mTrackListRecyclerView = inflatedView.findViewById(R.id.recycler_view_browse_list);
        mTrackListRecyclerView.setVisibility(View.INVISIBLE);
        mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
        mStringResourceUnknown = MediaUtils.getStringResource(
                mContext, hmi.common.resources.R.string.media_textview_unknown_metadata);
        updateView();
        mLayoutManager = new LinearLayoutManager(mContext);
        mTrackListRecyclerView.setLayoutManager(mLayoutManager);
        ((SimpleItemAnimator) mTrackListRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mTrackListRecyclerView, false);
        mScrollListener = new RecyclerView.OnScrollListener() {

            /**
             * @brief Method notifies the scroll displacements of recycler view.
             * @param recyclerView : Object of the recycler view.
             * @param dx : horizontal scroll displacement.
             * @param dy : vertical scroll displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (isAdded()) {
                    mDisplacement = mScroll.onScrollComplete(mTrackListRecyclerView);
                    mScroll.updateUpDownVisibility(mLayoutManager, mTrackListRecyclerView.getAdapter().getItemCount());
                }
                TraceLog.log(Log.INFO, TAG, "onScrolled mDisplacement:" + mDisplacement);
                if (!mScrollToCurrentSongLock
                        && mScrollState == RecyclerView.SCROLL_STATE_IDLE
                        && mDisplacement > MediaConstants.CONST_ZERO) {
                    mIsScrolling = MediaConstants.CONST_TRUE;
                }
                mScrollToCurrentSongLock = false;
                resetTrackListView(mScrollState);
            }

            /**
             * @brief Method notifies the scroll state changes of recycler view.
             * @param recyclerView : Object of the recycler view.
             * @param newState : new state.
             */
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                TraceLog.entryLog();
                mScrollState = newState;
                TraceLog.log(Log.INFO, TAG, "onScrolled newState:" + newState);
                resetTrackListView(newState);
                TraceLog.exitLog();
            }

        };
        mTrackListRecyclerView.addOnScrollListener(mScrollListener);

        mTrackListRecyclerView.setOnTouchListener(new View.OnTouchListener() {
            /**
             * @brief Method notifies the touch event of recycler view.
             * @param recyclerView : Object of the recycler view.
             * @param event : object of MotionEvent.
             */
            @Override
            public boolean onTouch(View recyclerView, MotionEvent event) {
                int action = event.getAction();
                if (isAdded() && mTrackListPopupAdapter != null && action == MotionEvent.ACTION_DOWN
                        && mTrackListPopupAdapter.getCursorVisibility()) {
                    mTrackListPopupAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                }
                return mBounceViewListener.onTouchView(recyclerView, event);
            }
        });

        mScroll = new ScrollBarFragment();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mScroll);
        fragmentTransaction.commitAllowingStateLoss();
        mScroll.addScrollFragmentInteractionListener(this);
        mGlobalLayoutListener = this::initializeScrollBar;
        mTrackListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(mGlobalLayoutListener);

        mTrackListRecyclerView.setVerticalScrollBarEnabled(false);
        mTrackListRecyclerView.setFastScrollEnabled(false);
        mTrackListRecyclerView.setPopupBgColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_selected));
        mTrackListRecyclerView.setPopupTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_base));
        mTrackListRecyclerView.setThumbColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_base));
        mTrackListRecyclerView.setThumbInactiveColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_base));
        mTrackListRecyclerView.setTrackColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_divider));

        mTrackListRecyclerView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                TraceLog.entryLog();
                if (mScroll != null) {
                    mScroll.updateUpDownVisibility(mLayoutManager,
                            mTrackListPopupAdapter.getItemCount());
                }
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
        return inflatedView;
    }

    /**
     * @brief Browse list item click listener.
     * @param browseListItemPosition browse list item position.
     * @param browseListItem browse list item.
     */
    @Override
    public void onClickBrowseList(int browseListItemPosition, BrowseListItem browseListItem) {
        if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
            int browseListItemState = browseListItem.getItemState();
            if (browseListItemState == MediaConstants.BrowseListItemState.DISABLED) {
                mTrackListPresenter.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
            } else {
                String browseListItemId = browseListItem.getListItemId();
                BrowseContext activeBrowseContext = new BrowseContext();
                activeBrowseContext.setCategoryType(mBrowseList.getCategoryType());
                activeBrowseContext.setItemId(browseListItemId);
                activeBrowseContext.setListType(mBrowseList.getListType());
                activeBrowseContext.setTrackList(Constants.CONST_TRUE);
                setSongToPlay(activeBrowseContext);
            }
        } else {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        }
    }

    /**
     * @brief Get Browse list item scroll position.
     * @param browseListItemScrollPosition : browse list item scroll position.
     */
    @Override
    public void getScrollPosition(int browseListItemScrollPosition) {
        //getScrollPosition is not implementd.
    }

    /**
     * @brief Method to get the status of current playing list
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList() {
        return true;
    }

    /**
     * @brief click listeners of the class.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();

        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify current.
     * @param list : cover art path information.
     */
    @Override
    public void onNotifyCurrentTrackListItems(BrowseList list) {
        TraceLog.entryLog();
        if (isAdded() && list != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_FRAG_NTFY_TRK_LIST_CHANGE, mIsBtNowPlayingChange);
            if (mCurrentSource == Constants.SourceType.BTA && mIsBtNowPlayingChange) {
                mBrowseArrayList.clear();
                mIsBtNowPlayingChange = MediaConstants.CONST_FALSE;
            }
            mTrackListAsyncTask = new TrackListAsyncTask();
            mAsyncTaskArray.add(mTrackListAsyncTask);
            mTrackListAsyncTask.execute(list);
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyCurrentTrackListItems: Is added failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify track change.
     * @param trackInfo : metadata information.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
        if (isAdded()) {
            if (mediaNowPlayingFragment != null && mediaNowPlayingFragment.isVisibleTracksPopup()) {
                mediaNowPlayingFragment.showHidePlayControls(true);
            }
            mCurrentSongId = MediaConstants.ITEM_INVALID;
            if (trackInfo != null) {
                if (mCurrentSource != Constants.SourceType.BTA) {
                    if (trackInfo.getMediaMetaData() != null) {
                        mCurrentSongId = trackInfo.getMediaMetaData().getAlbumId();
                    }
                } else {
                    mTotalBtTrack = trackInfo.getTotalTrack();
                    mCurrentSongId = trackInfo.getCurrentTrack() - MediaConstants.INDEX_ONE;
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "TracksPopupFragment onNotifyTrackChange trackInfo");
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_POP_NTFY_TRH_CNG,
                    "currentSongId" + mCurrentSongId);
            setCurrentSongId(mCurrentSongId);
            TraceLog.log(TAG, "mIsScrolling: " + mIsScrolling
                    + "mIsTuneKnobScrolling:" + mIsTuneKnobScrolling);
            if (!mIsScrolling && !mIsTuneKnobScrolling) {
                scrollToCurrentSong(mCurrentSongId);
                mIsTrackChangedOnScrolling = MediaConstants.CONST_FALSE;
                mScrollHandler.removeCallbacksAndMessages(null);
            } else {
                mIsTrackChangedOnScrolling = MediaConstants.CONST_TRUE;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyTrackChange: Is added failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify indexing status.
     * @param indexingStatus : Indexing status
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        int indexingEventTrigger = Constants.IndexingEventTrigger.INDEXING;
        if (indexingStatus != null) {
            indexingEventTrigger = indexingStatus.getIndexingEventTrigger();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "TracksPopupFragment onNotifyIndexingStatus indexingStatus");
        }
        TraceLog.log(Log.INFO, TAG, "indexingEventTrigger---> " + indexingEventTrigger);
        if (indexingEventTrigger == Constants.IndexingEventTrigger.BT_UID_CHANGE) {
            onNotifyBtNowPlayingChange();
        } else {
            dismissDialog(MediaConstants.ExitCurrentTrack.TRACK_LIST_DEFAULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify bt now playing change
     */
    @Override
    public void onNotifyBtNowPlayingChange() {
        TraceLog.entryLog();
        mIsBtNowPlayingChange = MediaConstants.CONST_TRUE;
        clearTracks();
        if (isTrackListDialogFragmentActive()) {
            mTrackListPresenter.getCurrentTrackListItems(MediaConstants.INDEX_ZERO, mTotalListSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob enter press.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        if (isAdded() && isTrackListDialogFragmentActive()
                && mTrackListRecyclerView.getLayoutManager() != null
                && mTrackListPopupAdapter != null
                && mTrackListRecyclerView.getVisibility() == View.VISIBLE) {
            enterBrowse();
        }
    }

    /**
     * @brief Method to notify tune knob scrolled to left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        if (isAdded() && isTrackListDialogFragmentActive()
                && mTrackListRecyclerView.getLayoutManager() != null
                && mTrackListPopupAdapter != null
                && mTrackListRecyclerView.getVisibility() == View.VISIBLE) {
            cursorMoveUpList(stepSize);
        }
    }

    /**
     * @brief Method to notify tune knob scrolled to right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        if (isAdded() &&  isTrackListDialogFragmentActive()
                && mTrackListRecyclerView.getLayoutManager() != null
                && mTrackListPopupAdapter != null
                && mTrackListRecyclerView.getVisibility() == View.VISIBLE) {
            cursorMoveDownList(stepSize);
        }
    }

    /**
     * @brief Method to update view
     */
    private void updateView() {
        TraceLog.entryLog();
        mCurrentSource = mTrackListPresenter.getCurrentSourceState().getSourceType();
        TrackInfo trackInfo = mTrackListPresenter.getCurrentTrackInfo();
        if (trackInfo != null) {
            if (mCurrentSource != Constants.SourceType.BTA) {
                if (trackInfo.getMediaMetaData() != null) {
                    mCurrentSongId = trackInfo.getMediaMetaData().getAlbumId();
                }
            } else {
                mTotalBtTrack = trackInfo.getTotalTrack();
                mCurrentSongId = trackInfo.getCurrentTrack() - MediaConstants.INDEX_ONE;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "TracksPopupFragment updateView trackInfo");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_POPUP_FRAG_UPDATE_VIEW_SONG_DTLS,
                "mCurrentSongId : " + mCurrentSongId + " mTotalBtTrack : " + mTotalBtTrack);
        mTotalListSize = MediaConstants.SIZE_ZERO;
        if (mCurrentSource != Constants.SourceType.BTA) {
            mTotalListSize = mTrackListPresenter.getCurrentTrackListSize();
            TraceLog.log(Log.INFO, TAG, "mTotalListSize size : " + mTotalListSize);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_FRAG_UPDATE_VIEW, mTotalListSize);
            if (mTotalListSize > MediaConstants.SIZE_ZERO) {
                startGetTrackListThread();
            } else {
                updateTrackListError();
            }
        } else {
            mTrackListPresenter.getCurrentTrackListItems(MediaConstants.INDEX_ZERO, mTotalListSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset track list view based on scroll state.
     * @param newState : scroll state.
     */
    private void resetTrackListView(int newState) {
        TraceLog.entryLog();
        mScrollHandler.removeCallbacksAndMessages(null);
        TraceLog.log(Log.INFO, TAG, "Scroll state : " + newState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_POP_FRAG_RESET_TRK_VIEW, newState);
        if (newState == RecyclerView.SCROLL_STATE_IDLE) {
            mScrollHandler.postDelayed(mScrollTimeoutRunnable, MediaConstants.TRACK_LIST_SCROLL_DELAY);
        } else {
            mIsScrolling = MediaConstants.CONST_TRUE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current song id.
     * @param currentSongId : current song id.
     */
    private void setCurrentSongId(int currentSongId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setCurrentSongId currentSongId : " + currentSongId);
        if (mTrackListPopupAdapter != null && isAdded()) {
            mTrackListPopupAdapter.setCurrentSongId(currentSongId);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll to current song.
     * @param currentSongId : current song id.
     */
    private void scrollToCurrentSong(int currentSongId) {
        TraceLog.entryLog();
        mScrollToCurrentSongLock = true;
        int index = currentSongId;
        if (mCurrentSource != Constants.SourceType.BTA) {
            index = mTrackIdList.indexOf(String.valueOf(currentSongId));
        }
        if (index != MediaConstants.ITEM_INVALID) {
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mTrackListRecyclerView.getLayoutManager();
            layoutManager.scrollToPositionWithOffset(index, MediaConstants.CONST_ZERO);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_SCR_TO_CUR_SNG,
                "currentSongId : " + currentSongId + " index :" + index);
        if (mScroll != null && mTrackListPopupAdapter != null && mTrackListRecyclerView != null) {
            int itemCount = mTrackListPopupAdapter.getItemCount();
            TraceLog.log(Log.INFO, TAG, "scrollToCurrentSong scrollOffset:" + itemCount);
            mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.layout_track_item_height),
                    mDisplacement, mTrackListRecyclerView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the browse item name.
     * @param  browseItemString : Browse string name from service.
     * @return String : string name to show in the list.
     */
    private String getBrowseItemName(String browseItemString) {
        TraceLog.entryLog();
        String listTitle = browseItemString.trim();
        String listItemString = mStringResourceUnknown;
        if (!listTitle.equals(MediaConstants.EMPTY_STRING)
                && !listTitle.equals(MediaConstants.UNKNOWN_METADATA)) {
            listItemString = listTitle;
        }
        TraceLog.exitLog();
        return listItemString;
    }

    /**
     * @brief Method to play the selected song from the list.
     * @param browseContext : browse context.
     */
    private void setSongToPlay(BrowseContext browseContext) {
        TraceLog.entryLog();
        if (browseContext != null) {
            mTrackListPresenter.playUsingContext(browseContext);
            dismissDialog(MediaConstants.ExitCurrentTrack.TRACK_LIST_PLAY);
        } else {
            TraceLog.log(Log.WARN, TAG, "browseContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close track list popup
     * @param  dismissTrigger : dismissdialog triggered from status.
     */
    private void dismissDialog(int dismissTrigger) {
        mIsBtNowPlayingChange = Constants.CONST_FALSE;
        if (mCurrentSource == Constants.SourceType.BTA) {
            if (dismissTrigger == MediaConstants.ExitCurrentTrack.TRACK_LIST_PLAY) {
                mTrackListPresenter.exitBrowseOnPlayTrack();
            } else {
                mTrackListPresenter.exitBrowse();
            }
        }
        MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
        if (mediaNowPlayingFragment != null) {
            mediaNowPlayingFragment.showHideTracksPopup(View.GONE);
            mediaNowPlayingFragment.updateTrackIconColor();
        }
    }

    /**
     * @brief Method to clear the track list.
     */
    public void clearTracks() {
        TraceLog.entryLog();
        if (isAdded()) {
            mProgressBar.setVisibility(View.VISIBLE);
            ((HorizontalDotedProgressBar) mProgressBar).startAnimation();
            mTrackListRecyclerView.setVisibility(View.GONE);
            mTextViewNoItem.setVisibility(View.GONE);
            mFrameLayoutScrollBar.setVisibility(View.GONE);
            mBrowseArrayList.clear();
            if (mTrackListPopupAdapter != null) {
                if (mCurrentSource == Constants.SourceType.BTA) {
                    mTrackListPopupAdapter.updateTrackListAdapter(mBrowseArrayList);
                }
                stopGetTrackListThread();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get browseList
     * @param browseItemList : browse items list
     */
    private boolean getList(List<BrowseItem> browseItemList, int currentSongId) {
        TraceLog.entryLog();
        boolean isCurrentTrackFound = false;
        if (browseItemList != null) {
            int lastIndex = mBrowseArrayList.size();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_POP_GET_LIST,
                    "getList currentSongId" + currentSongId + "lastIndex" + lastIndex);
            for (int index = MediaConstants.INDEX_ZERO; index < browseItemList.size(); index++) {
                BrowseListItem browseListItems = new BrowseListItem();
                browseListItems.setListItemId(String.valueOf(browseItemList.get(index).getId()));
                browseListItems.setListItemName(getBrowseItemName(browseItemList.get(index).getItemName()));
                browseListItems.setListItemNextLevelIcon(MediaConstants.CONST_FALSE);
                browseListItems.setItemState(MediaConstants.BrowseListItemState.ENABLED);
                String songId = browseItemList.get(index).getId();
                // This is for extracting track number from song id in case of MTP
                if ((songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER)
                        || songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER_FOLDER_BROWSE))
                        && !songId.contains(MediaConstants.MTP_TRACK_IDENTIFIER_UNDERSCORE)) {
                    songId = songId.replaceAll(MediaConstants.MTP_TRACK_IDENTIFIER_REGEX, "");
                }
                mTrackIdList.add(songId);
                if (mCurrentSource == Constants.SourceType.BTA) {
                    //Wait for current song to appear at first position in the list.
                    int receivedBrowseSize = browseItemList.size() + lastIndex;
                    if (currentSongId <= (lastIndex + index)) {
                        if (Math.abs(currentSongId - receivedBrowseSize) > MediaConstants.CONST_SIX
                                || receivedBrowseSize == mTotalBtTrack) {
                            isCurrentTrackFound = MediaConstants.CONST_TRUE;
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "CurrentSongId not in range");
                    }
                } else {
                    if (songId.equals(String.valueOf(currentSongId))) {
                        isCurrentTrackFound = MediaConstants.CONST_TRUE;
                    }
                }
                if (mCurrentSource == Constants.SourceType.BTA) {
                    mBrowseArrayList.add(browseListItems);
                } else {
                    int newIndex = mTempStartIndex + index;
                    if (mBrowseArrayList != null
                            && mBrowseArrayList.size() > MediaConstants.CONST_ZERO
                            && newIndex < mBrowseArrayList.size()) {
                        mBrowseArrayList.set(newIndex, browseListItems);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "mBrowseArrayList is empty");
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mBrowseList is null or fragment is not attached");
        }
        TraceLog.exitLog();
        return isCurrentTrackFound;
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param position : Scroll bar scroll position.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onScrollDone position " + position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param position : Scroll bar scroll position.
     * @param isLongPress : boolean value to indicate the up/down button press, whether it is normal/long press.
     * @param isThumbDragging : boolean value to indicate thumb scroll.
     */
    @Override
    public void onScrollDone(int position, boolean isLongPress, boolean isThumbDragging) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onScrollDone position : " + position + "isLongPress : "
                + isLongPress + "isThumbDragging : " + isThumbDragging);
        if (isAdded()) {
            if (mLayoutManager.findLastVisibleItemPosition() == mTrackListRecyclerView.getAdapter()
                    .getItemCount() - MediaConstants.CONST_ONE) {
                mTrackListRecyclerView.smoothScrollToPosition(position);
            } else {
                mLayoutManager.scrollToPositionWithOffset(position, MediaConstants.CONST_ZERO);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "TPF : Fragment is not attached");
        }
    }

    /**
     * @brief Method to initialize the scroll bar.
     */
    private void initializeScrollBar() {
        TraceLog.entryLog();
        if (isAdded() && mTrackListRecyclerView.getAdapter() != null) {
            int initialPosition = mTrackListRecyclerView.computeVerticalScrollOffset();
            if (mTrackListPopupAdapter != null) {
                if (mDisplacement > MediaConstants.CONST_ZERO) {
                    TraceLog.log("scrollOffset mDisplacement : " + mDisplacement);
                    mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.layout_track_item_height),
                            mDisplacement, mTrackListRecyclerView);
                } else {
                    TraceLog.log("scrollOffset initialPosition : " + initialPosition);
                    mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.layout_track_item_height),
                            initialPosition, mTrackListRecyclerView);
                    mDisplacement = initialPosition;
                }
            }
            mTrackListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(mGlobalLayoutListener);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob scroll to Left
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveUpList(int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseList Tune Left");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_LEFT);
        LinearLayoutManager layoutManager = (LinearLayoutManager)
                mTrackListRecyclerView.getLayoutManager();
        int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
        if (!mTrackListPopupAdapter.getCursorVisibility()) {
            mTrackListPopupAdapter.setCursorItemPosition(lastVisiblePosition);
            mTrackListPopupAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        } else {
            for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;
                mCurrentStepSize = MediaConstants.ITEM_INVALID;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        }
        mIsTuneKnobScrolling = true;
        mScrollHandler.removeCallbacksAndMessages(null);
        mScrollHandler.postDelayed(mScrollTimeoutRunnable, MediaConstants.TRACK_LIST_SCROLL_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob scroll to Right
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveDownList(int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseList Tune Right");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_RIGHT);
        LinearLayoutManager layoutManager = (LinearLayoutManager)
                mTrackListRecyclerView.getLayoutManager();
        int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
        if (!mTrackListPopupAdapter.getCursorVisibility()) {
            mTrackListPopupAdapter.setCursorItemPosition(firstVisiblePosition);
            mTrackListPopupAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        } else {
            for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;
                mCurrentStepSize = MediaConstants.CONST_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        }
        mIsTuneKnobScrolling = true;
        mScrollHandler.removeCallbacksAndMessages(null);
        mScrollHandler.postDelayed(mScrollTimeoutRunnable, MediaConstants.TRACK_LIST_SCROLL_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob enter is pressed
     */
    private void enterBrowse() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseList Tune Enter");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_ENTER_BROWSE);
        int cursorPosition = mTrackListPopupAdapter.getCursorItemPosition();
        boolean isCursorVisible = mTrackListPopupAdapter.getCursorVisibility();
        RecyclerView.ViewHolder viewHolder = mTrackListRecyclerView
                .findViewHolderForAdapterPosition(cursorPosition);
        if (cursorPosition >= MediaConstants.INDEX_ZERO && isCursorVisible && viewHolder != null) {
            View view = viewHolder.itemView;
            if (view != null) {
                dispatchTouchEventForView(MotionEvent.ACTION_DOWN, view);
                Handler handler = new Handler();
                handler.postDelayed(() -> dispatchTouchEventForView(MotionEvent.ACTION_UP,
                        view), BROWSE_ENTER_ACTION_DELAY);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Trigger touch event for view
     * @param action : Motion event action to know when action down or up
     * @param view : view on which touch is to be triggered
     */
    public void dispatchTouchEventForView(int action, View view) {
        long systemTime = SystemClock.uptimeMillis();
        float x = MediaConstants.CONST_ZERO;
        float y = MediaConstants.CONST_ZERO;
        int metaState = MediaConstants.CONST_ZERO;
        MotionEvent motionEvent = MotionEvent.obtain(systemTime, systemTime,
                action, x, y, metaState);
        view.dispatchTouchEvent(motionEvent);
    }

    /**
     * @brief  Method to update the resources and adapter of R1Views.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mTrackListPopupAdapter != null) {
            mTrackListPopupAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroyView();
        if (mTrackListRecyclerView != null) {
            mTrackListRecyclerView.setAdapter(null);
            if (mScrollListener != null) {
                mTrackListRecyclerView.removeOnScrollListener(mScrollListener);
            }
            if (mGlobalLayoutListener != null) {
                mTrackListRecyclerView.getViewTreeObserver()
                        .removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
        }
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        if (mScrollHandler != null) {
            mScrollHandler.removeCallbacksAndMessages(null);
        }
        if (mCursorMoveHandler != null) {
            mCursorMoveHandler.removeCallbacksAndMessages(null);
        }
        if (mTrackListTimerThread != null) {
            mTrackListTimerThread.interrupt();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "TracksPopupFragment onDestroy mTrackListTimerThread");
        }
        if (mTrackListAsyncTask != null) {
            //CACDF-59926 : Infinite loading for 10K songs.
            for (TrackListAsyncTask task : mAsyncTaskArray) {
                task.cancel(MediaConstants.CONST_TRUE);
            }
            mAsyncTaskArray.clear();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment onDestroy mTrackListAsyncTask");
        }
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Method call to check if track list dialog fragment is active
     */
    private boolean isTrackListDialogFragmentActive() {
        MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
        return (mTrackListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.TRACK_LIST_POPUP_DIALOG_FRAGMENT
                && mediaNowPlayingFragment != null
                && mediaNowPlayingFragment.isVisibleTracksPopup()
                && mTrackListPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE);
    }

    /**
     * @brief Method to update error when track list creation fails.
     */
    private void updateTrackListError() {
        TraceLog.entryLog();
        mProgressBar.setVisibility(View.GONE);
        ((HorizontalDotedProgressBar) mProgressBar).stopAnimation();
        mFrameLayoutScrollBar.setVisibility(View.GONE);
        mTextViewNoItem.setVisibility(View.VISIBLE);
        mFrameLayoutScrollBar.setVisibility(View.GONE);
        mTrackListRecyclerView.setVisibility(View.GONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update error when track list creation fails.
     */
    private void waitGetTrackListThread() {
        TraceLog.entryLog();
        synchronized (mTrackListGetThreadSyncObject) {
            try {
                mTrackListGetThreadSyncObject.wait();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                TraceLog.exceptionLog("doWait", e);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update error when track list creation fails.
     */
    private void notifyGetTrackListThread() {
        TraceLog.entryLog();
        synchronized (mTrackListGetThreadSyncObject) {
            mTrackListGetThreadSyncObject.notifyAll();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start track list get thread
     */
    private void startGetTrackListThread() {
        TraceLog.entryLog();
        synchronized (mTrackListGetThreadSyncObject) {
            mTrackListGetThreadExitFlag = false;
            mTrackListTimerThread.start();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop track list get thread
     */
    private void stopGetTrackListThread() {
        TraceLog.entryLog();
        mTrackListGetThreadExitFlag = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update visibility of UI components
     */
    private void updateCompVisibility() {
        TraceLog.entryLog();
        mTrackListRecyclerView.setVisibility(View.VISIBLE);
        if (mBrowseArrayList.size() > MediaConstants.CONST_FOUR) {
            mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
        } else {
            mFrameLayoutScrollBar.setVisibility(View.GONE);
        }
        mProgressBar.setVisibility(View.GONE);
        ((HorizontalDotedProgressBar) mProgressBar).stopAnimation();
        TraceLog.exitLog();
    }

    /**
     * @brief AsyncTask class to handle list loading
     */
    private class TrackListAsyncTask extends AsyncTask<BrowseList, Boolean, Void> {

        /**
         * @brief Method to perform list loading operation in background
         * @param list : browse list
         */
        @Override
        protected Void doInBackground(BrowseList... list) {
            TraceLog.entryLog();
            mBrowseList = list[0];
            if (mBrowseList != null) {
                List<BrowseItem> browseItemList = mBrowseList.getBrowseItemList();
                if (browseItemList != null) {
                    boolean isCurrentTrackFound = getList(browseItemList, mCurrentSongId);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_DO_IN_BCKGRND, isCurrentTrackFound);
                    publishProgress(isCurrentTrackFound);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "TracksPopupFragment doInBackground browseItemList");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "TracksPopupFragment doInBackground mBrowseList");
            }
            TraceLog.exitLog();
            return null;
        }

        /**
         * @brief Method to perform list display
         * @param values : params of publishProgress
         */
        @Override
        protected void onProgressUpdate(Boolean... values) {
            super.onProgressUpdate(values);
            TraceLog.entryLog();
            if (isAdded()) {
                if (mTrackIdList.size() != MediaConstants.CONST_ZERO) {
                    if (mTrackListPopupAdapter == null) {
                        mTrackListPopupAdapter = new TrackListPopupAdapter(mContext, mBrowseArrayList, mCurrentSource,
                                TracksPopupFragment.this);
                        mTrackListRecyclerView.setAdapter(mTrackListPopupAdapter);
                        setCurrentSongId(mCurrentSongId);
                    } else {
                        if (mCurrentSource == Constants.SourceType.BTA) {
                            mTrackListPopupAdapter.updateTrackListAdapter(mBrowseArrayList);
                        } else {
                            int itemCount = getItemCount(mTotalListSize, mTempStartIndex);
                            mTrackListPopupAdapter.updateTrackListAdapterForUsb(mBrowseArrayList,
                                    mTempStartIndex, mTempStartIndex + itemCount);
                        }
                    }
                    mTrackListRecyclerView.post(() -> {
                            initializeScrollBar();
                        }
                    );
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_FRAG_TRACK_LIST_THREAD_STATE,
                            "Tracks popup fragment notify all" + mCurrentSongId);
                    notifyGetTrackListThread();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_FRAG_TRACK_LIST_THREAD_STATE,
                            "Tracks popup fragment notified all" + mTotalListSize);
                    boolean isCurrentTrackFound = values[0];
                    if (isCurrentTrackFound) {
                        int recyclerviewVisibilty = mTrackListRecyclerView.getVisibility();
                        updateCompVisibility();
                        setCurrentSongId(mCurrentSongId);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_FRAG_TRACK_LIST_THREAD_STATE,
                                "mIsScrolling : " + mIsScrolling + " mIsTuneKnobScrolling : "
                                        + mIsTuneKnobScrolling + " recyclerviewVisibilty : " + recyclerviewVisibilty);
                        if ((!mIsScrolling && !mIsTuneKnobScrolling)
                                || (recyclerviewVisibilty == View.INVISIBLE
                                        || recyclerviewVisibilty == View.GONE)) {
                            scrollToCurrentSong(mCurrentSongId);
                        }
                    } else if (mTotalListSize == mTrackIdList.size()) {
                        //Set visibility if last list is received
                        updateCompVisibility();
                        stopGetTrackListThread();
                    } else {
                        TraceLog.log(Log.INFO, TAG, "UI component visibility not updated");
                    }
                } else {
                    updateCompVisibility();
                    updateTrackListError();
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get item count
     * @param size : total list size
     * @param index : index value
     */
    private int getItemCount(int size, int index) {
        TraceLog.entryLog();
        int itemCount;
        if (isIdevicePlaying()) {
            itemCount = Math.min(TRACK_LIST_ITEM_GET_COUNT_IDEVICE, Math.abs(size - index));
        } else {
            itemCount = Math.min(TRACK_LIST_ITEM_GET_COUNT, Math.abs(size - index));
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_POP_GET_ITEM_COUNT,
                "getItemCount IC:" + itemCount + "Size:" + size + "Index:" + index);
        TraceLog.exitLog();
        return itemCount;
    }

    /**
     * @brief Method to check device is idevice
     * @return : idevice playing status
     */
    private boolean isIdevicePlaying() {
        boolean status = false;
        int deviceType = mTrackListPresenter.getConnectedDeviceType(mCurrentSource);
        if (deviceType == Constants.DeviceType.IPOD
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP) {
            status = true;
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_POP_IS_IDEVICE,
                "isIdevicePlaying status: " + status + "deviceType" + deviceType);
        return status;
    }
}
