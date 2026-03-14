/**
 * @file        MediaBrowseListFragment.java
 * @brief       This file contains the implementation of Browse Category lists
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ABC_MODE_DEACTIVE_TIMER;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INDEX_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.KNOB_CHECK_TIMER;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.LIST_SIZE_FOR_HIDDEN_ABC_JUMP;

import android.content.Context;
import android.graphics.PorterDuff;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;

import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.IPopupLifecycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseCategoryInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MediaBrowseListPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseListDecoration;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.KeyboardDialogFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.SearchDialogFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.BrowseListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.HorizontalDotedProgressBar;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.AbcSectionIndex;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseFilter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseItem;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseList;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;



/**
 * @brief   Implementation for MediaBrowseListFragment class.
 *          BrowseCategoryListFragment class contains the available list of selected browse
 *          category.
 */
public class MediaBrowseListFragment extends MediaBaseFragment implements IMediaBrowseListView,
        IBrowseListItemClickListener, ListPageScrollerFragment.ScrollFragmentInteractionListener,
        View.OnClickListener, KeyboardDialogFragment.KeyboardChangeListener,
        SearchDialogFragment.SearchTextChangeListener, KeyboardDialogFragment.KeyboardHideListener,
        IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener, IPopupLifecycleManager {

    /**
     * Constant value for browse list item get count.
     */
    public static final int BROWSE_LIST_ITEM_GET_COUNT = 1000;

    /**
     * Constant value for browse list item get count for idevices.
     */
    public static final int BROWSE_LIST_ITEM_GET_COUNT_IPOD = 100;

    /**
     * Member variable for keeping browse list delay in milliseconds
     */
    private static final int MEDIA_BROWSE_CALLBACK_DELAY_MILLIS = 500;
    /**
     * Move scroll thump to some delta position initially.
     */
    private static final int DELTA_OFFSET = 1;
    /**
     * String to store name of tag.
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
     * String to store track name format.
     */
    private static final String TRACK_LIST_NUMBER_INFO_FORMAT = "%d%s";
    /**
     * Variable holds the start index value.
     */
    private int mStartIndex;
    /**
     * Variable holds the start index value.
     */
    private int mTempStartIndex;

    /**
     * Variable holds the total array size on each iteration.
     */
    private int mTotalArraySize = INDEX_ZERO;

    /**
     * Variable to store the list of BrowseListItem which is added to adapter
     */
    private List<BrowseListItem> mArrayList;
    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;
    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * Interface for media browse list presenter implementation.
     */
    private final MediaBrowseListPresenterImpl mMediaBrowseListPresenter;
    /**
     * Keeps the parent Media Browse fragment instance.
     */
    @Nullable
    private IMediaBrowseView mMediaBrowseViewListener;
    /**
     * TextView to display no items.
     */
    private TextView mTextViewNoItem;
    /**
     * ImageView to search an item.
     */
    private ImageView mImageViewSearch;
    /**
     * LinearLayout to search.
     */
    private LinearLayout mLinearLayoutBrowseSearch;
    /**
     * Button to abc jump.
     */
    private Button mButtonAbcJump;
    /**
     * LinearLayout to abc jump.
     */
    private LinearLayout mLinearLayoutAbcJump;
    /**
     * Constraint layout for abc search layout.
     */
    private ConstraintLayout mAbcSearchParentLayout;

    /**
     * LinearLayout to abc jump.
     */
    private LinearLayout mLinearLayoutAbcJumpContainer;
    /**
     * LinearLayout for abc jump and search.
     */
    private LinearLayout mLinearLayoutBrowseControlsContainer;
    /**
     * textView to browse title.
     */
    private TextView mTextViewTitle;
    /**
     * textView to browse title.
     */
    private TextView mTextViewPleaseWait;
    /**
     * Layout for scroll bar.
     */
    private FrameLayout mFrameLayoutScrollBar;
    /**
     * Member for the FastScroll Recycler view to implement browse list.
     */
    private FastScrollRecyclerView mBrowseListRecyclerView;
    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;
    /**
     * Image view to go back.
     */
    private ImageView mImageViewBack;
    /**
     * LinearLayout to go back.
     */
    private LinearLayout mLayoutImageViewBack;
    /**
     * variable to store object of BrowseListAdapter for data set and an adapter view.
     */
    private BrowseListAdapter mBrowseListAdapter;
    /**
     * Variable holds the total category browse list size.
     */
    private int mTotalListSize;
    /**
     * Variable holds the current browse category.
     */
    private int mCurrentCategory;
    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;
    /**
     * Variable to set the last scrolled position when user comes back to the screen.
     */
    private int mPreviousScrollPosition;
    /**
     * Keep the abcChar list returned from service.
     */
    private List<AbcSectionIndex> mAbcSectionIndexList;
    /**
     * Progress bar to scanning is ongoing status.
     */
    private View mProgressBar;
    /**
     * Layout to display search.
     */
    private RelativeLayout mScrollContainerLayout;
    /**
     * Variable to hold  RelativeLayout object.
     */
    private RelativeLayout mRelativeLayoutRoot;
    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;
    /**
     * Variable to store current context .
     */
    private Context mContext;
    /**
     * Variable to store status of all songs item.
     */
    private boolean mIsAllSongsAdded;
    /**
     * Variable to store current source type.
     */
    private int mCurrentSourceType;

    /**
     * Variable to store current device type.
     */
    private int mCurrentDeviceType;

    /**
     * Variable to store inflated view instance of Search Keyboard Fragment.
     */
    private SearchDialogFragment mSearchDialog;
    /**
     * Variable to store inflated view instance of Abc Keyboard Fragment.
     */
    private KeyboardDialogFragment mKeyboardDialog;
    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();
    /**
     * Variable to store letter popup Handler.
     */
    private Handler mLetterPopupHandler = new Handler();
    /**
     * Variable to store abc jump Handler.
     */
    private Handler mAbcJumpHandler = new Handler();
    /**
     * Variable to store keyboard type.
     */
    private int mKeyboardType = MediaConstants.MediaKeyboardType.INVALID_KEYBOARD;
    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;
    /**
     * Variable to keep the status of current playing list.
     */
    private boolean mIsCurrentPlayingList;
    /**
     * Variable to store the object of the linear layout manager.
     */
    private LinearLayoutManager mLayoutManager;
    /**
     * Variable to store touch interceptor in case touch event for recycler view.
     */
    private BounceViewListener mBounceViewListener;
    /**
     * Boolean to check current view is dialog or not.
     */
    private boolean mHasFocus = Boolean.TRUE;

    /**
     * Boolean to check Keyboard is active.
     */
    private boolean mIsKeyboardActive = Boolean.FALSE;

    /**
     * Boolean to check Driver distraction popup is active.
     */
    private boolean mIsDdPopUpActive = Boolean.FALSE;

    /**
     * Variable to store ScrollBarFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * boolean flag to identify whether notification from mtp is expected or not for updating controls.
     */
    private boolean mIsNotificationForSingleAlbumExpected = Boolean.FALSE;

    /**
     * boolean flag to block browse callback.
     */
    private boolean mBlockBrowseCallback = Boolean.TRUE;

    /**
     * boolean flag to timeOut end browse callback.
     */
    private boolean mBrowseTimeOutHandler = Boolean.FALSE;

    /**
     * Variable to store the browse list data.
     */
    private BrowseList mBtBrowseTempList;

    /**
     * boolean flag to store set song to play status
     */
    private boolean mIsSetSongToPlaySeledcted = Boolean.FALSE;

    /**
     * View for search layout
     */
    private View mSearchFrameLayout;

    /**
     * TextView for search text
     */
    private TextView mTextViewSearchTitle;

    /**
     * Variable to store object of Guideline.
     */
    private Guideline mRecyclerWidthLayoutGuide;

    /**
     * View for search layout
     */
    private View mFrameLayout;

    /**
     * string to Keep text for list title.
     */
    private String mListTitle = MediaConstants.EMPTY_STRING;
    /**
     * Variable to sync the track list get thread
     */
    private Object mBrowseListGetThreadSyncObject = new Object();
    /**
     * Variable to keep the track list get thread exit condition flag.
     */
    private boolean mBrowseListGetThreadExitFlag = false;
    /**
     * Variable to keep the track list get thread exit condition flag.
     */
    private int mAbcSearchIndex = MediaConstants.INVALID_POSITION;
    /**
     * string to Keep search String
     */
    private String mFinalSearchString;
    /**
     * string to keep update status of browse list.
     */
    private boolean mUpdateStatus;
    /**
     * String to keep resubscribe status of bt browse list.
     */
    private boolean mIsResubscribeBtBrowseList;
    /**
     * String to keep exit browse status.
     */
    private boolean mIsExitBrowse;
    /**
     * Variable to store Timer thread object reference.
     */
    private Thread mBrowseListTimerThread;

    /**
     * Variable to store LoadList AsyncTask object reference.
     */
    private LoadListItemsAsyncTask mLoadListItemsAsyncTask;

    /**
     * Variable to store object of BrowseCategoryInfo.
     */
    @Nullable
    private BrowseCategoryInfo mActiveBrowseCategoryInfo;

    /**
     * Variable to check if request to load list is made
     */
    private boolean mLoadListRequested = false;

    /**
     * Variable to store the Judgement Type.
     */
    private int mJudgementType;

    /**
     * Variable to check Fast scroll status
     */
    private boolean mIsFastScrollEnabledFromScrollBar = false;

    /**
     * Variable to check if need to block list callbacks.
     */
    private boolean mIsListCallBackBlocked = MediaConstants.CONST_FALSE;

    /**
     * Constraint layout for Search result No Item.
     */
    private ConstraintLayout mSearchResultNoItemLayout;

    /**
     * TextView to search title.
     */
    private TextView mTextViewSearch;

    /**
     * Variable to store formatted string.
     */
    private String mFormattedString;

    /**
     * Variable to store formatted string.
     */
    private boolean mIsLifecycleRegistered;

    /**
     * Variable to store browse list runnable
     */
    private Runnable mGetBrowseListRunnable = new Runnable() {
        @Override
        public void run() {
            TraceLog.log(Log.INFO, TAG, "mBrowseListGetThreadExitFlag "
                    + mBrowseListGetThreadExitFlag);
            if (mArrayList.isEmpty()) {
                String loadingString = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_list_loading_text);
                for (int listIndex = MediaConstants.CONST_ZERO; listIndex < mTotalListSize; listIndex++) {
                    BrowseListItem item = new BrowseListItem(String.valueOf(listIndex));
                    item.setListItemName(loadingString);
                    item.setItemState(MediaConstants.BrowseListItemState.DISABLED);
                    mArrayList.add(item);
                }
            }
            TraceLog.log(Log.INFO, TAG, "mGetBrowseListRunnable mArrayList " + mArrayList.size());
            do {
                int itemCount = getItemCount(mTotalListSize, mStartIndex);
                TraceLog.log(Log.INFO, TAG, "Track list get timer "
                        + "mStartIndex : " + mStartIndex
                        + "itemCount : " + itemCount);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_INDEX, "Track list get timer "
                                + "mStartIndex : " + mStartIndex
                                + "itemCount : " + itemCount);
                if (itemCount > MediaConstants.CONST_ZERO) {
                    fetchBrowseList(mStartIndex, itemCount);
                } else {
                    mBrowseListGetThreadExitFlag = true;
                    break;
                }
                boolean isIdevicePlaying = isIdevicePlaying();
                if (!isIdevicePlaying && itemCount != BROWSE_LIST_ITEM_GET_COUNT) {
                    TraceLog.log(Log.INFO, TAG, "List fetch completed...");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_COMPLETE);
                    mBrowseListGetThreadExitFlag = true;
                    break;
                }
                if (isIdevicePlaying && itemCount != BROWSE_LIST_ITEM_GET_COUNT_IPOD) {
                    TraceLog.log(Log.INFO, TAG, "List fetch completed for idevice...");
                    mBrowseListGetThreadExitFlag = true;
                    break;
                }
                TraceLog.log(Log.INFO, TAG, "List fetch in progress...");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_PROGRESS);
                if (!isIdevicePlaying) {
                    mStartIndex += BROWSE_LIST_ITEM_GET_COUNT;
                } else {
                    mStartIndex += BROWSE_LIST_ITEM_GET_COUNT_IPOD;
                }
                TraceLog.log(Log.INFO, TAG, "Track list get timer wait start...");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_START,
                        "mStartIndex" + mStartIndex);
                waitGetBrowseListThread();
                TraceLog.log(Log.INFO, TAG, "Track list get timer wait end...");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TIMER_END);
            } while (!mBrowseListGetThreadExitFlag);
        }
    };

    /**
     * Variable to store screen resolution for 10.25screen
     */
    private boolean mScreenDensityTptf = false;
    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;
    /**
     * Variable to store screen resolution for 10.1 screen
     */
    private boolean mScreenDensityTpo = false;
    /**
     * Variable to store screen resolution for 10.1 P screen
     */
    private boolean mScreenDensityTpop = false;

    /**
     * Variable to check the status of hidden-ABC-jump mode
     */
    private boolean mHiddenAbcJumpMode = false;
    /**
     * Variable to store the count of tune knob turns
     */
    private int mKnobSkipCount = 0;
    /**
     * Variable to store the tune knob rotate check timer
     */
    private Timer mKnobRotateCheckTimer = null;
    /**
     * Variable to store the hidden-ABC-jump mode timer
     */
    private Timer mAbcJumpModeActiveTimer = null;

    /**
     * Variable to store browse callback timer
     */
    private Timer mBrowseCallbackTimer = null;

    /**
     * Variable store the next abc list item index
     */
    private int mNextAbcListItemIndex = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable to store the tune knob overflow flag.
     */
    private boolean mIsScrollToContinue = false;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;

    /**
     * Variable to store cursor Move Runnable.
     */
    private Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int prevCursorPosition = mBrowseListAdapter.getCursorItemPosition();
            int nextCursorPosition = getNextCursorPosition(prevCursorPosition);
            if (!mHiddenAbcJumpMode
                    || (mIsScrollToContinue)) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mBrowseListRecyclerView.getLayoutManager();
                int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
                int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
                boolean isHighlightedItemVisible = (nextCursorPosition >= firstVisiblePosition
                        && nextCursorPosition <= lastVisiblePosition);
                if (!isHighlightedItemVisible) {
                    layoutManager.scrollToPosition(nextCursorPosition);
                }
            }
            mBrowseListAdapter.setCursorItemPosition(nextCursorPosition);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_CURSOR_POSITION,
                    "mCursorMoveRunnable nextCursorPosition " + nextCursorPosition);
            mBrowseListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        }
    };

    /**
     * Variable to store ABC JUMP Runnable.
     */
    private Runnable mAbcJumpRunnable = new Runnable() {
        @Override
        public void run() {
            mLinearLayoutAbcJump.setVisibility(View.VISIBLE);
            if (mAbcSearchParentLayout != null) {
                mAbcSearchParentLayout.setVisibility(View.VISIBLE);
            }
        }
    };

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep the object of OnWindowFocusChangeListener
     */
    private ViewTreeObserver.OnWindowFocusChangeListener mOnWindowFocusChangeListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store cancel ABC jump runnable.
     */
    private final Runnable mCancelAbcJumpRunnable = () -> {
        if (mBrowseListRecyclerView != null && isAdded()) {
            mBrowseListRecyclerView.notifyExternalFastScrollFinished(true);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_HIDEN_ABC_CANCELED);
        }
    };

    /**
     * @brief Constructor for BrowseCategoryListFragment fragment.
     */

    public MediaBrowseListFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MediaBrowseListFragment.class.getSimpleName());
        mMediaBrowseListPresenter = new MediaBrowseListPresenterImpl(this);
        initBaseFragment(mMediaBrowseListPresenter);
        mArrayList = new ArrayList<>();
        mPreviousScrollPosition = MediaConstants.INDEX_ZERO;
        mCurrentCategory = Constants.BrowseCategory.BROWSE_DEFAULT;
        mIsResubscribeBtBrowseList = MediaConstants.CONST_FALSE;
        mStartIndex = MediaConstants.CONST_ZERO;
        mTotalListSize = MediaConstants.CONST_ZERO;
        mIsAllSongsAdded = MediaConstants.CONST_FALSE;
        mCurrentSourceType = Constants.SourceType.NONE;
        mCurrentDeviceType = Constants.DeviceType.NONE;
        mIsExitBrowse = MediaConstants.CONST_FALSE;
    }

    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        mFragmentLog.logOnAttach();
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.entryLog();
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            if (mPreviousScrollPosition > MediaConstants.CONST_ZERO
                    && mCurrentSourceType != Constants.SourceType.BTA) {
                setLastScrollPosition();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screensize is either seven or TenPointTwoFive");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : current instance of view.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_media_browse_list, container,
                false);
        mContext = mInflatedView.getContext();
        mFrameLayout = mInflatedView.findViewById(R.id.fragment_browse_common_title_layout);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpo = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpop = MediaUtils.isTenPointOneP(mContext);
        if (mScreenDensityEpf || mScreenDensityTpo) {
            mRecyclerWidthLayoutGuide = mInflatedView.findViewById(R.id.guideline_horizontal_divider_recycler_width);
            mSearchFrameLayout = mInflatedView.findViewById(R.id.fragment_browse_common_search_layout);
            mTextViewSearchTitle = mInflatedView.findViewById(R.id.search_title);

        }
        if (mFrameLayout != null) {
            // Hiding browse title bar for 10.25 screen and 8.4 screen
            if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
                mFrameLayout.setVisibility(View.GONE);
                adjustRecyclerViewPosition(MediaConstants.CONST_FALSE);
            } else {
                mFrameLayout.setVisibility(View.VISIBLE);
            }
        }
        mRelativeLayoutRoot = mInflatedView.findViewById(R.id.relative_layout_root_cointainer);
        mMediaBrowseViewListener = (IMediaBrowseView) getParentFragment();
        mTextViewNoItem = mInflatedView.findViewById(R.id.text_view_no_item);
        mTextViewPleaseWait = mInflatedView.findViewById(R.id.text_please_wait_msg);
        mButtonAbcJump = mInflatedView.findViewById(R.id.button_abc_jump);
        mAbcSearchParentLayout = mInflatedView.findViewById(R.id.search_abc_text_parent_layout);
        mLinearLayoutAbcJump = mInflatedView.findViewById(R.id.linear_layout_abc_jump);
        mImageViewSearch = mInflatedView.findViewById(R.id.img_browse_search);
        mLinearLayoutBrowseSearch = mInflatedView.findViewById(R.id.linear_layout_browse_search);
        mImageViewBack = mInflatedView.findViewById(R.id.img_back_button);
        mLayoutImageViewBack = mInflatedView.findViewById(R.id.layout_media_browse_common_title_back_button);
        mTextViewTitle = mInflatedView.findViewById(R.id.browse_item_title);
        mSearchResultNoItemLayout = mInflatedView.findViewById(R.id.constraint_layout_no_items_parent);
        mTextViewSearch = mInflatedView.findViewById(R.id.text_view_item_name);

        if (mScreenDensityTptf) {
            mLinearLayoutBrowseControlsContainer = mInflatedView.findViewById(R.id.linear_layout_browse_controls);
            mLinearLayoutAbcJumpContainer = mInflatedView.findViewById(R.id.linear_layout_abc_jump_container);
        }
        if (mScreenDensityEpf || mScreenDensityTpo) {
            mProgressBar = (HorizontalDotedProgressBar) mInflatedView.findViewById(R.id.progress_bar_browse_list);
            mTextViewPleaseWait.setVisibility(View.GONE);
        } else {
            mProgressBar = (ProgressBar) mInflatedView.findViewById(R.id.progress_bar_browse_list);
        }
        mScrollContainerLayout = mInflatedView.findViewById(R.id.browse_list_scroll_view_container_layout);
        mFrameLayoutScrollBar = mInflatedView.findViewById(R.id.frame_layout_scroll_bar);
        mBrowseListRecyclerView = mInflatedView.findViewById(R.id.recycler_view_browse_list);
        int indicatorColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_master_background_quick_scroll);
        int whiteColor = MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_master_foreground_active_1);
        int thumbColor1 = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_base);
        int thumbColor2 = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_base);
        int areaColor = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_divider);
        mBrowseListRecyclerView.setPopupBgColor(indicatorColor);
        mBrowseListRecyclerView.setPopupTextColor(whiteColor);
        mBrowseListRecyclerView.setThumbColor(thumbColor1);
        mBrowseListRecyclerView.setThumbInactiveColor(thumbColor2);
        mBrowseListRecyclerView.setTrackColor(areaColor);
        mBrowseListRecyclerView.setItemAnimator(null);
        if (mMediaBrowseViewListener != null) {
            mPreviousScrollPosition = mMediaBrowseViewListener.getLastBrowseScrollPosition();
        }
        mTextViewNoItem.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_browse_list_no_items));
        mButtonAbcJump.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_abc_jump_text));
        mTextViewPleaseWait.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.home_please_wait));
        mFormattedString = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_browse_search_item_title_text);
        TextView textSearchResultNoItem = mInflatedView.findViewById(R.id.text_view_search_result_no_item);
        textSearchResultNoItem.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_browse_list_no_items));
        mLinearLayoutBrowseSearch.setOnClickListener(this);
        mLinearLayoutAbcJump.setOnClickListener(this);
        mLayoutImageViewBack.setOnClickListener(this);
        TextView clearSearchButton = mInflatedView.findViewById(R.id.text_view_item_clear_icon);
        clearSearchButton.setOnClickListener(this);

        if (getArguments() != null) {
            mUpdateStatus = getArguments().getBoolean(MediaConstants.BUNDLE_BROWSE_LIST_UPDATE_STATUS);
            mIsResubscribeBtBrowseList = getArguments()
                    .getBoolean(MediaConstants.BUNDLE_BROWSE_LIST_RESUBSCRIBE_STATUS);
            mIsExitBrowse = getArguments()
                    .getBoolean(MediaConstants.BUNDLE_BROWSE_LIST_EXIT_BROWSE_STATUS);
            TraceLog.log(Log.INFO, TAG, "mUpdateStatus :" + mUpdateStatus
                    + "mIsResubscribeBtBrowseList" + mIsResubscribeBtBrowseList + "mIsExitBrowse " + mIsExitBrowse);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_CREATE_UPDATE_STATUS,
                    "mUpdateStatus " + mUpdateStatus + "mIsExitBrowse " + mIsExitBrowse);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_CREATE_RESUB_STATUS,
                    mIsResubscribeBtBrowseList);
        }
        if (mIsExitBrowse) {
            mMediaBrowseListPresenter.exitBrowse();
        }
        //If browse update is needed in case of BTA, first showing progress bar
        // then update same browse list fragment.
        if (mUpdateStatus) {
            updateProgressBarVisibility(MediaConstants.CONST_TRUE);
            setBankScrollVisibility(true);
        } else if (mIsResubscribeBtBrowseList) {
            updateProgressBarVisibility(MediaConstants.CONST_TRUE);
            setBrowseTitle(mTextViewTitle);
        } else {
            updateBrowseList();
        }

        if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mBrowseListRecyclerView.setFastScrollEnabled(false);
            mBrowseListRecyclerView.setVerticalScrollBarEnabled(false);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }

        mLayoutManager = new LinearLayoutManager(getContext());
        mBrowseListRecyclerView.setLayoutManager(mLayoutManager);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mBrowseListRecyclerView, false);
        mOnGlobalLayoutListener = () -> {
            TraceLog.log(Log.INFO, TAG, "mOnGlobalLayoutListener received");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_ON_GLBL_LAYOUT_LSNR);
            initializeScrollBar();
        };
        registerGlobalLayoutListener();
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.list_item_divider_height);
        mBrowseListRecyclerView.addItemDecoration(new BrowseListDecoration(spacingInPixels));
        mOnWindowFocusChangeListener = hasFocus -> {
            mHasFocus = hasFocus;
            TraceLog.log(Log.INFO, TAG, "hasFocus" + hasFocus);
        };
        mInflatedView.getViewTreeObserver()
                .addOnWindowFocusChangeListener(mOnWindowFocusChangeListener);
        mJudgementType = mMediaBrowseListPresenter.getJudgementType();
        addScrollListener();
        if (isIdevicePlaying()) {
            mLinearLayoutAbcJump.setVisibility(View.GONE);
            if (mAbcSearchParentLayout != null) {
                mAbcSearchParentLayout.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        manageHkSubscription();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_ON_RESUME, mIsGlobalListenerRegistered);
        registerGlobalLayoutListener();
        TraceLog.entryLog();
    }

    /**
     * @brief Method to subscribe HK back button.
     */
    private void manageHkSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mLayoutImageViewBack != null
                    && mLayoutImageViewBack.getVisibility() == View.VISIBLE) {
                mMediaBrowseListPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HK_SUBSCRIPTION_STATUS, mIsHkRegistered);
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from MediaBrowseListFragment");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        manageHkUnsubscription();
        TraceLog.entryLog();
    }

    /**
     * @brief Method to Unsubscribe HK back button.
     */
    private void manageHkUnsubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mLayoutImageViewBack != null
                    && mLayoutImageViewBack.getVisibility() == View.VISIBLE) {
                mMediaBrowseListPresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HK_UNSUBSCRIPTION_STATUS, mIsHkRegistered);
                TraceLog.log(Log.INFO, TAG, "UnsubscribeHkBackBtn called from MediaBrowseListFragment");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mBrowseListRecyclerView != null) {
            if (mScrollListener != null) {
                mBrowseListRecyclerView.removeOnScrollListener(mScrollListener);
            }
        }
        if (mInflatedView != null) {
            mInflatedView.getViewTreeObserver()
                    .removeOnWindowFocusChangeListener(mOnWindowFocusChangeListener);
        }
        if (mMediaBrowseViewListener != null) {
            mMediaBrowseViewListener = null;
        }
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.exitLog();
    }

    /**
     * brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        mFragmentLog.logOnDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when fast scroll initiates.
     * @param isFastScrolling : status of fast scrolling
     */
    @Override
    public void onFastScrollInitiated(boolean isFastScrolling) {
        TraceLog.entryLog();
        if (isAdded()) {
            mIsFastScrollEnabledFromScrollBar = isFastScrolling;
            if (!isFastScrolling) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS, "notFastScrolling");
                if (mBrowseListRecyclerView != null) {
                    mBrowseListRecyclerView.notifyExternalFastScrollFinished(true);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when fast scroll initiated from scroll bar.
     * @param isFastScrolling : status of fast scrolling
     */
    @Override
    public void onFastScrollInitiatedFromScrollBar(boolean isFastScrolling) {
        mIsFastScrollEnabledFromScrollBar = isFastScrolling;
    }

    /**
     * @brief  Callback on page selected
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseListFragment onPageSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_PAGE_SELECTED);
        if (isAdded()) {
            if (mSearchDialog != null) {
                mSearchDialog.onPageSelected();
            }
            if (mKeyboardDialog != null) {
                mKeyboardDialog.onPageSelected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page unselected
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseListFragment onPageUnSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_PAGE_UNSELECTED);
        if (isAdded()) {
            if (mSearchDialog != null) {
                mSearchDialog.onPageUnSelected();
            }
            if (mKeyboardDialog != null) {
                mKeyboardDialog.onPageUnSelected();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To hide unsupported features such as sort, search and abc jump
     */
    public void updateListCommonControls() {
        TraceLog.entryLog();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null
                && activeBrowseCategoryInfo.getBrowseContext() != null) {
            if (activeBrowseCategoryInfo.getBrowseContext().getListType()
                    == Constants.BrowseListType.BROWSE_SEARCH) {
                mLinearLayoutBrowseSearch.setVisibility(View.GONE);
                if (mScreenDensityEpf || mScreenDensityTpo) {
                    mSearchFrameLayout.setVisibility(View.GONE);
                }
            }

            if (!isAbcJumpAvailable()) {
                if (mScreenDensityTptf) {
                    mLinearLayoutAbcJumpContainer.setVisibility(View.GONE);
                } else {
                    mLinearLayoutAbcJump.setVisibility(View.GONE);
                    if (mAbcSearchParentLayout != null) {
                        mAbcSearchParentLayout.setVisibility(View.GONE);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to wait while notification is recieved with browse list.
     */
    private void waitGetBrowseListThread() {
        synchronized (mBrowseListGetThreadSyncObject) {
            try {
                mBrowseListGetThreadSyncObject.wait();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_WAIT_THREAD);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                TraceLog.exceptionLog("doWait", e);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_WAIT_THREAD_EXCEPTION,
                        e.toString());
            }
        }
    }

    /**
     * @brief Method to update error when browse list creation fails.
     */
    private void notifyGetBrowseListThread() {
        synchronized (mBrowseListGetThreadSyncObject) {
            mBrowseListGetThreadSyncObject.notifyAll();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOTIFY_THREAD);
        }
    }

    /**
     * @brief Method to start browse list get thread
     */
    private void startGetBrowseListThread() {
        synchronized (mBrowseListGetThreadSyncObject) {
            mBrowseListGetThreadExitFlag = false;
            if (mBrowseListTimerThread == null
                    || (mBrowseListTimerThread.getState() == Thread.State.TERMINATED)) {
                mBrowseListTimerThread = new Thread(mGetBrowseListRunnable);
                mBrowseListTimerThread.start();
            } else if (mBrowseListTimerThread.getState() == Thread.State.NEW) {
                mBrowseListTimerThread.start();
            } else {
                TraceLog.log(Log.INFO, TAG, "mBrowseListTimerThread not started");
            }
        }
    }

    /**
     * @brief Method to stop browse list get thread
     */
    private void stopGetBrowseListThread() {
        mBrowseListGetThreadExitFlag = true;
        if (mLoadListItemsAsyncTask != null) {
            mLoadListItemsAsyncTask.cancel(MediaConstants.CONST_TRUE);
        }
        TraceLog.log(Log.INFO, TAG, "stopGetBrowseListThread");
    }

    /**
     * @brief Method to start block browse callback
     */
    private void startBlockBrowseCallback() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_STRT_BLK_BRW_CLBK);
        TraceLog.log(Log.INFO, TAG, "startBlockBrowseCallback--->Start");
        mBlockBrowseCallback = true;
        if (mBrowseCallbackTimer != null) {
            mBrowseCallbackTimer.cancel();
        }
        mBrowseCallbackTimer = new Timer();
        mBrowseCallbackTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                TraceLog.log(Log.INFO, TAG, "startBlockBrowseCallback--->false");
                mBlockBrowseCallback = false;
                if (mBrowseTimeOutHandler && mBtBrowseTempList != null) {
                    TraceLog.log(Log.WARN, TAG, "MediaBrowseListFragment: BT Jinu");
                    onNotifyCategoryListItems(mBtBrowseTempList);
                } else {
                    TraceLog.log(Log.WARN, TAG, "MediaBrowseListFragment: BT Jinu" + mBtBrowseTempList
                            + " mBrowseTimeOutHandler :" + mBrowseTimeOutHandler);
                }
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_BROWSE_LIST_FRAG_STRT_BLK_BRW_CLBK_VALUE, mBlockBrowseCallback);
            }
        }, MEDIA_BROWSE_CALLBACK_DELAY_MILLIS);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to stop block browse callback
     */
    private void stopBlockBrowseCallback() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_STP_BLK_BRW_CLBK);
        mBlockBrowseCallback = false;
        mBrowseTimeOutHandler = false;
        if (mBrowseCallbackTimer != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_STP_BLK_BRW_CLBK_CNCL);
            mBrowseCallbackTimer.cancel();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Setting click listeners of the class
     * @param view : Object of view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        int state = mMediaBrowseListPresenter.getJudgementState(mJudgementType);
        if (viewId == R.id.linear_layout_browse_search) {
            if (mMediaBrowseViewListener != null) {
                mMediaBrowseViewListener.setSearchKeyword(null);
            }
            if (state == Constants.JudgmentState.NOT_RESTRICTED) {
                if (!mIsKeyboardActive) {
                    mIsKeyboardActive = true;
                    registerPopupLifeCycle();
                    getSearchKeyboard();
                }
            } else {
                if (state == Constants.JudgmentState.RESTRICTED) {
                    registerPopupLifeCycle();
                    showVehicleMotionContent();
                } else {
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_SEARCH_DD_NOT_RESTRICTED);
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
                    mIsDdPopUpActive = false;
                }
            }
        } else if (viewId == R.id.linear_layout_abc_jump) {
            //Fix for CACDF-34546
            if (!mIsKeyboardActive) {
                mIsKeyboardActive = true;
                registerPopupLifeCycle();
                getAbcKeyboard();
            }
        } else if (viewId == R.id.layout_media_browse_common_title_back_button) {
            backPressed();
        } else if (viewId == R.id.text_view_item_clear_icon) {
            mSearchResultNoItemLayout.setVisibility(View.INVISIBLE);
            clearSearch();
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_INVALD_ID);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief to get Search Keyboard
     */
    private void getSearchKeyboard() {
        TraceLog.entryLog();
        String availableCharacters = Constants.CHARACTERS;
        if (mCurrentSourceType == Constants.SourceType.USB1
                || mCurrentSourceType == Constants.SourceType.USB2
                || mCurrentSourceType == Constants.SourceType.CP_PROJECTION) {
            BrowseCategoryInfo activeBrowseCategoryInfo = null;
            if (mMediaBrowseViewListener != null) {
                activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
            }
            if (activeBrowseCategoryInfo != null) {
                BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
                if (activeBrowseContext != null) {
                    // Fix for CACDF-14293
                    int categoryType = activeBrowseContext.getCategoryType();
                    if (mCurrentDeviceType == Constants.DeviceType.MSC) {
                        mMediaBrowseListPresenter.startOrStopSearch(categoryType,
                                Constants.SearchStatus.SEARCH_START, MediaConstants.EMPTY_STRING);
                    } else {
                        if (mCurrentDeviceType == Constants.DeviceType.MTP) {
                            categoryType = Constants.BrowseCategory.BROWSE_MTP_CHAR_SEARCH;
                        }
                        mMediaBrowseListPresenter.getSearchItemSize(MediaConstants.EMPTY_STRING,
                                categoryType);
                    }
                    availableCharacters = mMediaBrowseListPresenter.getSearchCharacterCandidates();
                    TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates" + availableCharacters);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaBrowseListFragment getSearchKeyboard activeBrowseContext");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment getSearchKeyboard activeBrowseCategoryInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "sourceType is not USB");
        }

        mSearchDialog = new SearchDialogFragment();
        mSearchDialog.setSearchChangeListener(this);
        Bundle args = new Bundle();
        args.putString(MediaConstants.BUNDLE_SEARCH_CHAR_CANDIDATES, availableCharacters);
        mSearchDialog.setArguments(args);
        getChildFragmentManager().beginTransaction().add(mSearchDialog,
                "search_dialog_fragment").commitAllowingStateLoss();
        // To enable available characters in speller while opening it
        if (mCurrentDeviceType == Constants.DeviceType.MTP) {
            // Call for smart search after a small delay in case of MTP
            final Handler handler = new Handler();
            handler.postDelayed(this::updateSearchKeyBoardWithAvailableCharacters,
                    MediaConstants.DELAY_FOR_SMART_SEARCH_AFTER_BROWSE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief to get ABC keyboard
     */
    private void getAbcKeyboard() {
        TraceLog.entryLog();
        mAbcSectionIndexList = mMediaBrowseListPresenter.getAvailableAbcChars();
        ArrayList<String> abcList = new ArrayList<>();
        if (mAbcSectionIndexList != null) {
            TraceLog.log(Log.INFO, TAG, "mAbcSectionIndexList " + mAbcSectionIndexList.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ABC_SEARCH_INDEX,
                    mAbcSectionIndexList.toString());
            for (int index = MediaConstants.INDEX_ZERO; index < mAbcSectionIndexList.size(); index++) {
                AbcSectionIndex sectionIndex = mAbcSectionIndexList.get(index);
                abcList.add(sectionIndex.getCharacter());
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment getAbcKeyboard mAbcSectionIndexList");
        }
        mKeyboardDialog = new KeyboardDialogFragment();
        mKeyboardDialog.setKeyboardChangeListener(this);
        mKeyboardDialog.setKeyboardHideListener(this);
        Bundle args = new Bundle();
        args.putStringArrayList((MediaStringConstants.MEDIA_TEXTVIEW_ABC_CHAR_LIST_NAME), abcList);
        mKeyboardDialog.setArguments(args);
        getChildFragmentManager().beginTransaction().add(mKeyboardDialog,
                "keyboard_dialog_fragment").commitAllowingStateLoss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param position : Scroll bar scroll position.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onScrollDone " + position);
        if (isAdded()) {
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                mBrowseListRecyclerView.stopScroll();
                mBrowseListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
                if (mBrowseListAdapter != null && mBrowseListAdapter.getCursorVisibility()) {
                    mBrowseListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onScrollDone Fragment is not added to activity");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_SCROLL_DONE);
        }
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
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                mBrowseListRecyclerView.stopScroll();
                mLayoutManager.scrollToPositionWithOffset(position, MediaConstants.CONST_ZERO);
                if (mBrowseListAdapter != null) {
                    mScroll.updateUpDownVisibility(mLayoutManager,
                            mBrowseListAdapter.getItemCount());
                    if (mBrowseListAdapter.getCursorVisibility()) {
                        mBrowseListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "MBL : Fragment is not attached");
        }
    }

    /**
     * @brief Method to notify tune knob enter press.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        if (isAdded() && isBrowseFragmentActive()
                && mBrowseListRecyclerView.getLayoutManager() != null
                && mBrowseListAdapter != null
                && mBrowseListRecyclerView.getVisibility() == View.VISIBLE) {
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
        if (isAdded() && isBrowseFragmentActive()
                && mBrowseListRecyclerView.getLayoutManager() != null
                && mBrowseListAdapter != null
                && mBrowseListRecyclerView.getVisibility() == View.VISIBLE) {
            cursorMoveUpList(stepSize);
        }
        if (mIsKeyboardActive || mIsDdPopUpActive) {
            mMediaBrowseListPresenter.skip(Constants.SkipDirection.PREV, stepSize);
        } else {
            TraceLog.log(Log.INFO, TAG, "mIsKeyboardActive false");
        }
    }

    /**
     * @brief Method to notify tune knob scrolled to right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        if (isAdded() && isBrowseFragmentActive()
                && mBrowseListRecyclerView.getLayoutManager() != null
                && mBrowseListAdapter != null
                && mBrowseListRecyclerView.getVisibility() == View.VISIBLE) {
            cursorMoveDownList(stepSize);
        }
        if (mIsKeyboardActive || mIsDdPopUpActive) {
            mMediaBrowseListPresenter.skip(Constants.SkipDirection.NEXT, stepSize);
        } else {
            TraceLog.log(Log.INFO, TAG, "mIsKeyboardActive false");
        }
    }

    /**
     * @brief Method to notify browse list.
     * @param listSize : MTP browse list size.
     */
    @Override
    public void onNotifyMtpBrowseListSize(int listSize) {
        TraceLog.entryLog();
        mTotalListSize = listSize;
        TraceLog.log(Log.INFO, TAG, "MtpBrowseListSize" + listSize);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_MTP_BROWSE_LIST_SIZE);
        if (listSize <= MediaConstants.CONST_ZERO) {
            mTextViewTitle.setText(MediaUtils.unicodeWrap(mListTitle));
            updateBrowsingListError();
        } else {
            if (mIsNotificationForSingleAlbumExpected) {
                updateControlsVisibility();
            }

            BrowseCategoryInfo activeBrowseCategoryInfo = null;
            if (mMediaBrowseViewListener != null) {
                activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
            }
            if (activeBrowseCategoryInfo != null
                && activeBrowseCategoryInfo.getBrowseContext().getCategoryType()
                    == Constants.BrowseCategory.BROWSE_ALBUM
                    && listSize == MediaConstants.CONST_ALBUM_LEN_FOR_NAV_SONGS) {
                TraceLog.log(Log.INFO, TAG, "Single Album! skipping list title." + listSize);
            } else {
                mTextViewTitle.setText(MediaUtils.unicodeWrap(mListTitle));
            }
            loadBrowseListItems(listSize);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify character candidates for seach keyboard.
     * @param characterCandidates : available character candidates.
     */
    @Override
    public void onNotifyMtpAvailableCharacterCandidates(String characterCandidates) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Notified Avail Characters are " + characterCandidates);
        if (characterCandidates != null) {
            if (mSearchDialog != null && mSearchDialog.isAdded()) {
                final Handler handler = new Handler();
                handler.post(() -> {
                    TraceLog.log(Log.INFO, TAG, "Updating Keyboard with :" + characterCandidates);
                    mSearchDialog.setAvailableCharacters(characterCandidates);
                });
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call to check if Browse fragment is active
     */
    private boolean isBrowseFragmentActive() {
        return (mMediaBrowseListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.BROWSE_FRAGMENT
                && mMediaBrowseListPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE
                && mHasFocus == Boolean.TRUE);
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
     * @brief Method call when tune knob enter is pressed
     */
    private void enterBrowse() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "MediaBrowseList Tune Enter");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_ENTER_BROWSE);
        int cursorPosition = mBrowseListAdapter.getCursorItemPosition();
        boolean isCursorVisible = mBrowseListAdapter.getCursorVisibility();
        RecyclerView.ViewHolder viewHolder = mBrowseListRecyclerView
                .findViewHolderForAdapterPosition(cursorPosition);
        if (cursorPosition >= MediaConstants.CONST_ZERO && isCursorVisible && viewHolder != null) {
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
     * @brief Method to notify when state changes.
     * @param status : status for enabling or disabling search and Abc jump button.
     */
    private void changeSearchButtonStatus(int status) {
        TraceLog.entryLog();
        if (status == Constants.JudgmentState.NOT_RESTRICTED) {
            int tintColor = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_list_item_fg_text_color_1);
            mImageViewSearch.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
            mLinearLayoutBrowseSearch.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            mLinearLayoutAbcJump.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            if (mScreenDensityEpf || mScreenDensityTpo) {
                mTextViewSearchTitle.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_list_item_fg_text_color_1));
            }
        } else {
            if (status == Constants.JudgmentState.RESTRICTED) {
                int tintColor = MediaUtils.getColorResource(mContext, hmi.common.resources.R.color.color_disabled);
                mImageViewSearch.setColorFilter(tintColor, PorterDuff.Mode.SRC_IN);
                mLinearLayoutBrowseSearch.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                mLinearLayoutAbcJump.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                if (mScreenDensityEpf || mScreenDensityTpo) {
                    mTextViewSearchTitle.setTextColor(MediaUtils.getColorResource(mContext,
                            hmi.common.resources.R.color.color_list_item_disabled_fg_text_color_1));
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_CHNG_SEARCH_ABC_BTN_STATUS_STATE_NOT_RECOGNISED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob scroll to Left
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveUpList(int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " cursorMoveUpList" + stepSize);
        if (isAbcJumpAvailable() && mArrayList != null
                && mArrayList.size() >= LIST_SIZE_FOR_HIDDEN_ABC_JUMP) {
            stepSize = getAbcJumpModeAppliedStepSize(stepSize);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_LEFT);

        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
        if (!mBrowseListAdapter.getCursorVisibility()) {
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mBrowseListRecyclerView.getLayoutManager();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_CURSOR_POSITION,
                    "cursorMoveUpList lastVisiblePosition " + lastVisiblePosition);
            mBrowseListAdapter.setCursorItemPosition(lastVisiblePosition);
            mBrowseListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);

            if (!mHiddenAbcJumpMode) {
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }
        }

        for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
            int delayMillis = i * DELAY_CURSOR_MOVE;
            mCurrentStepSize = MediaConstants.CONST_MINUS_ONE;
            mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob scroll to Right
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveDownList(int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " cursorMoveDownList" + stepSize);
        if (isAbcJumpAvailable() && mArrayList != null
                && mArrayList.size() >= LIST_SIZE_FOR_HIDDEN_ABC_JUMP) {
            stepSize = getAbcJumpModeAppliedStepSize(stepSize);
        }
        TraceLog.log(Log.INFO, TAG, "MediaBrowseList Tune Right");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_TUNE_RIGHT);

        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
        if (!mBrowseListAdapter.getCursorVisibility()) {
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mBrowseListRecyclerView.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            if (isSearchCategoryList() && firstVisiblePosition == MediaConstants.CONST_ZERO) {
                firstVisiblePosition = MediaConstants.CONST_ONE;
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_CURSOR_POSITION,
                    "cursorMoveDownList firstVisiblePosition " + firstVisiblePosition);
            mBrowseListAdapter.setCursorItemPosition(firstVisiblePosition);
            mBrowseListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
            if (!mHiddenAbcJumpMode) {
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }
        }

        for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
            int delayMillis = i * DELAY_CURSOR_MOVE;
            mCurrentStepSize = MediaConstants.CONST_ONE;
            mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current judgement state.
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */
    @Override
    public void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyDdStateChanged judgementType : "
                + judgementType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_JUDGMENT_TYPE,
                judgementType);
        TraceLog.log(Log.INFO, TAG, "onNotifyDdStateChanged state : " + restrictionState);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_RESTRICTION_STATE,
                restrictionState);
        if (judgementType ==  mJudgementType) {
            changeSearchButtonStatus(restrictionState);
            if (restrictionState == Constants.JudgmentState.RESTRICTED) {
                if (mSearchDialog != null && mSearchDialog.isAdded()) {
                    mSearchDialog.hideKeyboard();
                    mKeyboardType = MediaConstants.MediaKeyboardType.SEARCH_KEYBOARD;
                    showDdPopup(MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_STATE_NOT_RESTRICTED);
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
                mIsDdPopUpActive = false;
                if (mKeyboardType == MediaConstants.MediaKeyboardType.SEARCH_KEYBOARD && isBrowseFragmentActive()) {
                    if (!mIsKeyboardActive) {
                        mIsKeyboardActive = true;
                        getSearchKeyboard();
                    }
                } else {
                    mLogUtility.warn(MediaHmiLogIds
                            .MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_DD_STATE_CHNGD_INVALD_KEYBOARD_TYPE_CASE);
                }
                mKeyboardType = MediaConstants.MediaKeyboardType.INVALID_KEYBOARD;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Judgement type is other than 1 and 4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify top activity change
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity)  {
        TraceLog.entryLog();
        if (isAdded() && topActivity != null && mMediaBrowseViewListener != null) {
            mMediaBrowseViewListener.notifyTopActivityChange(topActivity);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the track change notification.
     * @param trackInfo : Track information.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        if (isAdded() && trackInfo != null) {
            MediaMetaData metaData = trackInfo.getMediaMetaData();
            TraceLog.log(Log.INFO, TAG, "ArrayList size : " + mArrayList.size());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_TRK_CHNG_ARRAY_LIST_SIZE,
                    mArrayList.size());
            if (mArrayList.size() != MediaConstants.CONST_ZERO && isSongsList()
                    && mBrowseListAdapter != null) {
                int currentSongId = MediaConstants.ITEM_INVALID;
                if (metaData != null) {
                    currentSongId = metaData.getAlbumId();
                    TraceLog.log(Log.INFO, TAG, "metaData SongId : " + currentSongId);
                    mBrowseListAdapter.setCurrentSongId(currentSongId);
                } else {
                    mBrowseListAdapter.setCurrentSongId(currentSongId);
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_TRK_CHNG_METADATA_SONG_ID,
                        "metaData SongId : " + currentSongId + "source" + mCurrentSourceType);
                BrowseCategoryInfo activeBrowseCategoryInfo
                        = null;
                if (mMediaBrowseViewListener != null) {
                    activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
                }
                if (activeBrowseCategoryInfo != null) {
                    BrowseContext browseContext = activeBrowseCategoryInfo.getBrowseContext();
                    if (browseContext != null) {
                        mIsCurrentPlayingList = mMediaBrowseListPresenter.isCurrentPlayingList(browseContext);
                    }
                }
                //refresh all item in the browse list on track change
                mBrowseListAdapter.notifyDataSetChanged();
                TraceLog.log(Log.INFO, TAG, "notifyDataSetChanged done");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_TRK_CHNG_DATA_SET_CHNGD,
                        "onNotifyTrackChange mIsCurrentPlayingList : " + mIsCurrentPlayingList);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment onNotifyTrackChange mBrowseListAdapter");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment onNotifyTrackChange trackInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connect.
     * @param deviceConnectionInfo : Device connection info.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            SourceStateInfo sourceState = mMediaBrowseListPresenter.getCurrentSourceState();
            if (sourceState != null && deviceConnectionInfo != null) {
                int currentSource = sourceState.getSourceType();
                int connectedDevice = deviceConnectionInfo.getSourceType();
                int connectionStatus = deviceConnectionInfo.getConnectionStatus();
                TraceLog.log(Log.INFO, TAG, "connectedDevice : " + connectedDevice);
                TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_CONN_DEV_CRNT_SRC_CONN_STATUS,
                        new Integer[]{connectedDevice, currentSource, connectionStatus});
                if ((connectedDevice == currentSource
                        && connectionStatus == Constants.ConnectionStatus.DISCONNECTED)) {
                    //Fix for crash issue while removing the iPod device CACDF-45736
                    stopGetBrowseListThread();
                    if (mSearchDialog != null && mSearchDialog.isAdded()) {
                        mSearchDialog.hideKeyboard();
                    }

                    if (mKeyboardDialog != null && mKeyboardDialog.isAdded()) {
                        mKeyboardDialog.hideKeyboard();
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment onNotifyDeviceConnection deviceConnectionInfo, sourceState");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_ON_NOTIFY_DEV_CONN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the browse list items notification.
     * @param browseData : Browse items data.
     */
    @Override
    public void onNotifyCategoryListItems(BrowseList browseData) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds
                .MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CGY_LT_ITM, "mCurrentSourceType :" + mCurrentSourceType
                + "mBlockBrowseCallback" + mBlockBrowseCallback + "mCurrentDeviceType :" + mCurrentDeviceType);
        TraceLog.log(Log.INFO, TAG, "CategoryListItems:mCurrentSourceType :" + mCurrentSourceType
                + "CategoryListItems:mBlockBrowseCallback" + mBlockBrowseCallback);
        if (mCurrentSourceType != Constants.SourceType.BTA || isSearchCategoryList()
                || (mCurrentSourceType == Constants.SourceType.BTA && !mBlockBrowseCallback)) {
            mBrowseTimeOutHandler = Constants.CONST_FALSE;
            String searchKeyword = null;
            BrowseCategoryInfo browseCategoryInfo = null;
            if (mMediaBrowseViewListener != null) {
                browseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
            }
            mIsNotificationForSingleAlbumExpected = false;
            if (browseCategoryInfo != null) {
                searchKeyword = browseCategoryInfo.getSearchString();
                TraceLog.log(Log.INFO, TAG, "intelligent searchKeyword :" + searchKeyword);
            }
            if (isAdded()) {
                if (!(mCurrentDeviceType == Constants.DeviceType.IPOD
                        || mCurrentDeviceType == Constants.DeviceType.MSC
                        || mCurrentDeviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                        || mCurrentDeviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                        || mCurrentSourceType == Constants.SourceType.BTA)
                        || checkIpodRequestReceived(browseData, browseCategoryInfo)) {
                    mFinalSearchString = searchKeyword;
                    mLoadListItemsAsyncTask = new LoadListItemsAsyncTask();
                    mLoadListItemsAsyncTask.execute(browseData);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_ON_NOTIFY_CAT_LIST_ITMS);
            }
        } else if (mCurrentSourceType == Constants.SourceType.BTA) {
            mBrowseTimeOutHandler = Constants.CONST_TRUE;
            mBtBrowseTempList = browseData;
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyCategoryListItems: Event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check requested and received browse category are same.
     * @param browseData : received browsedata
     * @param browseCategoryInfo : requsted browse category info
     * @return boolean : true if request and received are same else false
     */
    private boolean checkIpodRequestReceived(BrowseList browseData, BrowseCategoryInfo browseCategoryInfo) {
        TraceLog.entryLog();
        boolean categoryReceived = false;
        if (browseData != null && browseCategoryInfo != null) {
            BrowseContext browseContext = browseCategoryInfo.getBrowseContext();
            if (browseContext != null) {
                int requestedCategory = browseContext.getCategoryType();
                int receivedCategory = browseData.getCategoryType();
                int requestedListType = browseContext.getListType();
                int receivedListType = browseData.getListType();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_CHK_IPOD_REQ_RES,
                        "requestedCategory :" + requestedCategory + "receivedCategory :" + receivedCategory
                                + "requestedListType" + requestedListType
                                + "receivedListType" + receivedListType);
                TraceLog.log(Log.INFO, TAG, "requestedCategory " + requestedCategory
                        + "receivedCategory" + receivedCategory + "requestedListType" + requestedListType
                        + "receivedListType" + receivedListType);
                if (requestedCategory == receivedCategory) {
                    categoryReceived = receivedListType != Constants.BrowseListType.BROWSE_SEARCH
                            || requestedListType == Constants.BrowseListType.BROWSE_SEARCH;
                }
            }
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_CHK_IPOD_REQ_RCD, categoryReceived);
        TraceLog.exitLog();
        return categoryReceived;
    }

    /**
     * @brief Browse list item click listener.
     * @param browseListItemPosition browse list item position.
     * @param browseListItem browse list item.
     */
    @Override
    public void onClickBrowseList(int browseListItemPosition, BrowseListItem browseListItem) {
        TraceLog.entryLog();
        if (isAdded()) {
            String browseListItemId = browseListItem.getListItemId();
            String browseListItemName = browseListItem.getListItemName();
            TraceLog.log(Log.INFO, TAG, "browseListItemPosition:"
                    + browseListItemPosition + "browseListItemId" + browseListItemId
                    + "browseListItemName" + browseListItemName);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_BROWSE_ON_CLICK_LIST_ITM_POSITION,
                    browseListItemPosition);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_BROWSE_LIST_ITEM_ID, browseListItemId);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_BROWSE_LIST_ITEM_NAME,
                    browseListItemName);
            int browseListItemState = browseListItem.getItemState();
            if (browseListItemState == MediaConstants.BrowseListItemState.DISABLED) {
                mMediaBrowseListPresenter.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
            } else {
                // If browse item is not disabled, register in popup life cycle manager to get callbacks
                // while navigating b/n fragments or tabs to register/Unregister HKs.
                registerPopupLifeCycle();
            }
            BrowseCategoryInfo activeBrowseCategoryInfo = null;
            if (mMediaBrowseViewListener != null) {
                activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
            }
            BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(activeBrowseCategoryInfo);
            TraceLog.log(Log.INFO, TAG, "activeBrowseCategoryInfo : "
                    + browseCategoryInfo.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ACTIVE_BROWSE_CAT_INFO,
                    browseCategoryInfo.getBrowseTitle());
            BrowseContext activeBrowseContext = browseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                TraceLog.log(Log.INFO, TAG, "activeBrowseContext : " + activeBrowseContext.toString());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_CLICK_BROWSE_LIST_ACTIVE_BROWSE_CONTXT,
                        activeBrowseContext.getCategoryType());
                int categoryType = activeBrowseContext.getCategoryType();
                if (TextUtils.equals(browseListItemName, MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_browse_list_all_songs))
                        && TextUtils.equals(browseListItemId, String.valueOf(MediaConstants.ITEM_INVALID))) {
                    setAllSongsBrowse();
                } else {
                    switch (categoryType) {
                        case Constants.BrowseCategory.BROWSE_SONGS:
                        case Constants.BrowseCategory.BROWSE_FOLDER_SONG:
                        case Constants.BrowseCategory.BROWSE_MUSICRADIO:
                            if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                    != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                                activeBrowseContext.setItemId(browseListItemId);
                                setSongToPlay(activeBrowseContext);
                            } else {
                                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                            }
                            break;
                        case Constants.BrowseCategory.BROWSE_FOLDER:
                        case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                            if (browseListItem.getListItemNextLevelIcon()) {
                                if (mCurrentSourceType == Constants.SourceType.BTA) {
                                    mMediaBrowseListPresenter.exitList();
                                }
                                setNextFolderBrowse(categoryType, browseListItemId, browseListItemName,
                                        browseListItemPosition);
                            } else {
                                if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                        != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                                    activeBrowseContext.setItemId(browseListItemId);
                                    setSongToPlay(activeBrowseContext);
                                } else {
                                    MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                                }
                            }
                            break;
                        default:
                            if (mCurrentSourceType == Constants.SourceType.BTA) {
                                if (browseListItem.getListItemNextLevelIcon()) {
                                    mMediaBrowseListPresenter.exitList();
                                    setNextLevelBrowse(categoryType, browseListItemId,
                                            browseListItemName, true, browseListItemPosition);
                                } else {
                                    if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                                            != MediaConstants.KeySenseMuteStatus.MUTE_ON) {
                                        activeBrowseContext.setItemId(browseListItemId);
                                        setSongToPlay(activeBrowseContext);
                                    } else {
                                        MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                                    }
                                }
                            } else {
                                setNextLevelBrowse(categoryType, browseListItemId,
                                        browseListItemName, true, browseListItemPosition);
                            }
                            break;
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment onClickBrowseList activeBrowseContext");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onClickBrowseList Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_ON_CLICK_BROWSE_LIST);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get Browse list item scroll position.
     * @param browseListItemScrollPosition : browse list item scroll position.
     */
    @Override
    public void getScrollPosition(int browseListItemScrollPosition) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "browseListItemScrollPosition:" + browseListItemScrollPosition);
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_SCROLL_POS, browseListItemScrollPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the status of current playing list
     * @return boolean : current playing list status
     */
    @Override
    public boolean isCurrentPlayingList() {
        return mIsCurrentPlayingList;
    }

    /**
     * @brief Get Text from search dialog
     * @param textData : key pressed from search dialog
     */
    @Override
    public void onSearchTextChange(String textData) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Search String from dialog : " + textData.trim());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_TEXT_CHNG_SEARCH_STRING, textData.trim());
        updateProgressBarVisibility(MediaConstants.CONST_TRUE);
        String searchText = textData;
        if (!searchText.equals("")) {
            TraceLog.log(Log.INFO, TAG, "onSearchTextChange deviceType" + mCurrentDeviceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_TEXT_CHNG_DEV_TYPE,
                    mCurrentDeviceType);
            if (mMediaBrowseViewListener != null) {
                mMediaBrowseViewListener.setSearchKeyword(searchText);
            }
            if (mCurrentDeviceType == Constants.DeviceType.MSC) {
                BrowseCategoryInfo activeBrowseCategoryInfo = null;
                if (mMediaBrowseViewListener != null) {
                    activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
                }
                if (activeBrowseCategoryInfo != null) {
                    BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
                    if (activeBrowseContext != null) {
                        int categoryType = activeBrowseContext.getCategoryType();
                        mMediaBrowseListPresenter.startOrStopSearch(categoryType,
                                Constants.SearchStatus.SEARCH_STOP_DONE, searchText);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MediaBrowseListFragment onSearchTextChange activeBrowseContext");
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "MediaBrowseListFragment onSearchTextChange activeBrowseCategoryInfo");
                }
            }
            getSearchListSizeAndItems(searchText);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_TEXT_CHNG_EMPTY_TXT);
            if (mSearchDialog != null && mSearchDialog.isAdded()) {
                mSearchDialog.hideKeyboard();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get Text from search  keyboard
     * @param searchData : key pressed from search keyboard
     */
    @Override
    public void onSearchCharacterChange(String searchData) {
        TraceLog.entryLog();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                // Fix for CACDF-14293
                int categoryType = activeBrowseContext.getCategoryType();
                if (mCurrentDeviceType == Constants.DeviceType.MSC) {
                    mMediaBrowseListPresenter.startOrStopSearch(categoryType,
                            Constants.SearchStatus.SEARCH_CHAR_SET, searchData);
                    updateSearchKeyBoardWithAvailableCharacters();
                } else {
                    if (mCurrentDeviceType == Constants.DeviceType.MTP) {
                        categoryType = Constants.BrowseCategory.BROWSE_MTP_CHAR_SEARCH;
                    }
                    mMediaBrowseListPresenter.getSearchItemSize(searchData, categoryType);
                    if (mCurrentDeviceType != Constants.DeviceType.MTP) {
                        updateSearchKeyBoardWithAvailableCharacters();
                    } else {
                        if (mSearchDialog != null && mSearchDialog.isAdded()) {
                            mSearchDialog.setAvailableCharacters("");
                        }
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief handling hide keyboard event
     * @param isDonePressed : done press status
     */
    @Override
    public void onHideKeyboard(boolean isDonePressed) {
        TraceLog.entryLog();
        if (mIsKeyboardActive) {
            mIsKeyboardActive = false;
            TraceLog.log(Log.INFO, TAG, "deviceType:" + mCurrentDeviceType
                    + "isDonePressed:" + isDonePressed);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_HIDE_KEY_CHNG,
                    "deviceType:" + mCurrentDeviceType + "isDonePressed:" + isDonePressed);
            if (mCurrentDeviceType == Constants.DeviceType.MSC && !isDonePressed) {
                mMediaBrowseListPresenter.startOrStopSearch(Constants.BrowseCategory.BROWSE_DEFAULT,
                        Constants.SearchStatus.SEARCH_STOP_CANCEL, MediaConstants.EMPTY_STRING);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "keyboard is hidden");
        }
        TraceLog.exitLog();

    }

    /**
     * @brief handling hide keyboard event
     */
    @Override
    public void onHideKeyboard() {
        TraceLog.entryLog();
        mIsKeyboardActive = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Get Text from ABC keyboard
     * @param textData : key pressed from ABC keyboard
     */
    @Override
    public void onTextChange(String textData) {
        String abcChar = textData;
        TraceLog.log(Log.INFO, TAG, "Key pressed in dialog " + abcChar);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_TXT_CHNG_PRESSED_KEY, abcChar);
        int abcSearchItemIndex = MediaConstants.ITEM_INVALID;
        if (mAbcSectionIndexList != null) {
            for (AbcSectionIndex abcSectionIndex : mAbcSectionIndexList) {
                if (abcChar.equalsIgnoreCase(abcSectionIndex.getCharacter())) {
                    abcSearchItemIndex = abcSectionIndex.getIndex();
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, "Index of search item index" + abcSearchItemIndex);
        if (abcSearchItemIndex <= mTotalListSize && abcSearchItemIndex != MediaConstants.ITEM_INVALID) {
            mAbcSearchIndex = abcSearchItemIndex;
            if (abcSearchItemIndex > mArrayList.size()) {
                mProgressBar.setVisibility(View.VISIBLE);
                mTextViewPleaseWait.setVisibility(View.VISIBLE);
                mBrowseListRecyclerView.setVisibility(View.INVISIBLE);
            } else {
                moveToAbcJumpPosition();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "No abc jump possible");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_TXT_CHNG_NO_ABC_JUMP);
        }
    }

    /**
     * @brief Method to set last scroll position
     */
    public void setLastScrollPosition() {
        TraceLog.entryLog();
        if (isAdded()) {
            int lastScrollPosition = mPreviousScrollPosition;
            TraceLog.log(Log.INFO, TAG, "lastScrollPosition:" + lastScrollPosition);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SET_LAST_SCROLL_POS, lastScrollPosition);
            mPreviousScrollPosition = MediaConstants.CONST_ZERO;
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                mBrowseListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, lastScrollPosition);
            } else {
                mBrowseListRecyclerView.scrollToPosition(lastScrollPosition);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setLastScrollPosition Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_FAILED_TO_ADD_SET_LAST_SCROLL_POS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get the next level for Browse list category.
     * @return int : next browse category value.
     */
    private int getNextBrowseCategory(int currentCategory) {
        TraceLog.entryLog();
        int nextCategory = Constants.BrowseCategory.BROWSE_DEFAULT;
        if (mCurrentDeviceType != Constants.DeviceType.IPOD
                && mCurrentSourceType != Constants.SourceType.CP_PROJECTION) {
            switch (currentCategory) {
                case Constants.BrowseCategory.BROWSE_ARTIST:
                    nextCategory = Constants.BrowseCategory.BROWSE_ALBUM;
                    if (mCurrentSourceType == Constants.SourceType.BTA) {
                        nextCategory =  Constants.BrowseCategory.BROWSE_BTA_LEVEL;
                    }
                    break;
                case Constants.BrowseCategory.BROWSE_ALBUM:
                case Constants.BrowseCategory.BROWSE_GENRE:
                case Constants.BrowseCategory.BROWSE_PLAYLIST:
                case Constants.BrowseCategory.BROWSE_BTA_LEVEL:
                    nextCategory = Constants.BrowseCategory.BROWSE_SONGS;
                    if (mCurrentSourceType == Constants.SourceType.BTA) {
                        nextCategory =  Constants.BrowseCategory.BROWSE_BTA_LEVEL;
                    }
                    break;
                default:
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_NEXT_BROWSE_CAT_NOT_HANDLED);
                    break;
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Device type is IPOD");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_NEXT_BROWSE_CAT_DEV_TYPE_IPOD);
            switch (currentCategory) {
                case Constants.BrowseCategory.BROWSE_ARTIST:
                    nextCategory = Constants.BrowseCategory.BROWSE_ALBUM;
                    break;
                case Constants.BrowseCategory.BROWSE_ALBUM:
                case Constants.BrowseCategory.BROWSE_PLAYLIST:
                case Constants.BrowseCategory.BROWSE_PODCAST:
                case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
                    nextCategory = Constants.BrowseCategory.BROWSE_SONGS;
                    break;
                case Constants.BrowseCategory.BROWSE_GENRE:
                    nextCategory = Constants.BrowseCategory.BROWSE_ARTIST;
                    break;
                case Constants.BrowseCategory.BROWSE_COMPOSER:
                    nextCategory = Constants.BrowseCategory.BROWSE_ALBUM;
                    break;
                default:
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_NEXT_BROWSE_CAT_NOT_HANDLED);
                    break;
            }
        }
        TraceLog.log(Log.INFO, TAG, "nextCategory :" + nextCategory);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_NEXT_BROWSE_CAT, nextCategory);
        TraceLog.exitLog();
        return nextCategory;
    }

    /**
     * @brief Check if the current browse category has next level.
     * @param categoryType : category type.
     * @param itemType : item type.
     * @return boolean : next level is true or false.
     */
    private boolean hasNextLevel(int categoryType, int itemType) {
        TraceLog.entryLog();
        boolean hasNextLevel = MediaConstants.CONST_FALSE;
        switch (categoryType) {
            case Constants.BrowseCategory.BROWSE_SONGS:
            case Constants.BrowseCategory.BROWSE_FOLDER_SONG:
                hasNextLevel = MediaConstants.CONST_FALSE;
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
            case Constants.BrowseCategory.BROWSE_GENRE:
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
            case Constants.BrowseCategory.BROWSE_ARTIST:
            case Constants.BrowseCategory.BROWSE_BTA_LEVEL:
            case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
            case Constants.BrowseCategory.BROWSE_PODCAST:
                hasNextLevel = MediaConstants.CONST_TRUE;
                if (mCurrentSourceType == Constants.SourceType.BTA) {
                    if (itemType == Constants.BrowseCategory.BROWSE_SONGS) {
                        hasNextLevel = MediaConstants.CONST_FALSE;
                    }
                }
                break;
            case Constants.BrowseCategory.BROWSE_FOLDER:
            case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                if (itemType == Constants.FolderKind.FOLDERKIND_FOLDER) {
                    hasNextLevel = MediaConstants.CONST_TRUE;
                } else {
                    hasNextLevel = MediaConstants.CONST_FALSE;
                }
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "No item type");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_HAS_NEXT_LVL_NO_ITM_TYPE);
                break;
        }
        TraceLog.exitLog();
        return hasNextLevel;
    }

    /**
     * @brief Method update the browse list.
     */
    public void updateBrowseList() {
        TraceLog.entryLog();
        if (mMediaBrowseViewListener != null) {
            mActiveBrowseCategoryInfo
                    = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (mActiveBrowseCategoryInfo != null) {
            if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
                if (mActiveBrowseCategoryInfo.getBrowseLevel() > MediaConstants.CONST_ONE) {
                    mFrameLayout.setVisibility(View.VISIBLE);
                    adjustRecyclerViewPosition(MediaConstants.CONST_TRUE);
                    setBankScrollVisibility(false);
                } else {
                    mFrameLayout.setVisibility(View.GONE);
                    adjustRecyclerViewPosition(MediaConstants.CONST_FALSE);
                    setBankScrollVisibility(true);
                }
            }
        }
        setTabVisibility();
        if (mMediaBrowseViewListener != null) {
            BrowseCategoryInfo activeBrowseCategoryInfo
                    = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
            if (activeBrowseCategoryInfo != null) {
                BrowseContext browseContext = activeBrowseCategoryInfo.getBrowseContext();
                if (browseContext != null) {
                    mCurrentCategory = browseContext.getCategoryType();
                    TraceLog.log(Log.INFO, TAG, browseContext.toString());
                    mListTitle = activeBrowseCategoryInfo.getBrowseTitle();
                    mIsCurrentPlayingList = mMediaBrowseListPresenter.isCurrentPlayingList(browseContext);
                }
            }
        }
        SourceStateInfo sourceStateInfo = mMediaBrowseListPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            mCurrentSourceType = sourceStateInfo.getSourceType();
            mCurrentDeviceType = mMediaBrowseListPresenter.getConnectedDeviceType(mCurrentSourceType);
            updateView();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment updateBrowseList sourceStateInfo");
        }
        if (mCurrentDeviceType != Constants.DeviceType.MTP) {
            mTextViewTitle.setText(MediaUtils.unicodeWrap(mListTitle));
        }
        updateListCommonControls();
        TraceLog.exitLog();
    }

    /**
     * @brief Method update the browse list view.
     */
    private void updateView() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "sourceType :" + mCurrentSourceType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_VIEW_CRNT_SRC_TYPE, mCurrentSourceType);
        switch (mCurrentSourceType) {
            case Constants.SourceType.BTA:
                handleBtaBrowseListWithoutSize();
                break;
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.CP_PROJECTION:
                if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
                    MediaIndexingStatus indexingStatus = mMediaBrowseListPresenter.getIndexingStatus();
                    if (indexingStatus != null) {
                        int indexingProgress = indexingStatus.getIndexingProgress();
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_VIEW_INDEX,
                                indexingProgress);
                        if (MediaUtils.getScanStatus(indexingProgress)) {
                            TraceLog.log(Log.INFO, TAG, "Browse scan is completed");
                            handleUsbBrowseList();
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Browse scan is not completed");
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "indexing status is null");
                    }
                } else {
                    handleUsbBrowseList();
                }
                break;
            default:
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_VIEW_BROWSE_NOT_HANDLED);
                break;
        }
        // Driver Distraction search button enable disable status
        int status = mMediaBrowseListPresenter.getJudgementState(Constants.JudgmentType.TYPE_4);
        changeSearchButtonStatus(status);
        TraceLog.exitLog();
    }

    /**
     * @brief Load the browse list items based on the list size received.
     * @param listSize : browse list item size.
     */
    private void loadBrowseListItems(int listSize) {
        TraceLog.entryLog();
        updateProgressBarVisibility(MediaConstants.CONST_TRUE);
        TraceLog.log(Log.INFO, TAG, "List items size :" + listSize);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_LOAD_CRNT_LIST_SIZE, listSize);

        mArrayList.clear();

        //Create adapter by passing browse item list
        mBrowseListAdapter = new BrowseListAdapter(mContext, mArrayList, this);
        int currentSongId = Constants.INVALID_VALUE;
        mBrowseListAdapter.setCurrentSongId(currentSongId);

        if (mMediaBrowseViewListener != null) {
            BrowseCategoryInfo activeBrowseCategoryInfo
                    = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
            if (activeBrowseCategoryInfo != null
                    && activeBrowseCategoryInfo.getBrowseContext() != null) {
                int activeCategory = activeBrowseCategoryInfo.getBrowseContext().getCategoryType();
                mBrowseListAdapter.setCurrentBrowseCategory(activeCategory);
                TraceLog.log(Log.INFO, TAG, "activeCategory :" + activeCategory);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "mMediaBrowseViewListener is null");
        }
        mBrowseListRecyclerView.setAdapter(mBrowseListAdapter);
        if (mCurrentSourceType == Constants.SourceType.BTA) {
            startBlockBrowseCallback();
            fetchBrowseList(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            showHideScrollBar(mArrayList.size());
        } else {
            startGetBrowseListThread();
        }

        // No need to display letter popup for numbered list
        if (isTrackListNumberingNeeded()) {
            updateLetterPopupVisibility(false);
        } else {
            updateLetterPopupVisibility(true);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to add the scroll listener
     */
    private void addScrollListener() {
        TraceLog.entryLog();
        mScrollListener = new RecyclerView.OnScrollListener() {

            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param recyclerView : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical : Vertical displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {

                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                if (isAdded() && mBrowseListAdapter != null && mBrowseListRecyclerView != null) {
                    mBrowseListRecyclerView.calculatePageCount(mBrowseListAdapter);
                    TraceLog.log(Log.INFO, TAG, "getItemCount:" + mBrowseListAdapter.getItemCount());
                    if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                        mScrollDisplacement = recyclerView.computeVerticalScrollOffset();
                        if (mMediaBrowseViewListener != null) {
                            mMediaBrowseViewListener.setLastBrowseScrollPosition(mScrollDisplacement);
                        }
                        mBrowseListRecyclerView.calculatePageCount(mBrowseListAdapter);
                        //Updates up and down arrow with the scroll.
                        mListPageScrollerFragment.updateUpDownVisibility(mLayoutManager,
                                mBrowseListAdapter.getItemCount());
                        if (mPreviousScrollPosition > MediaConstants.CONST_ZERO
                                && mCurrentSourceType != Constants.SourceType.BTA) {
                            setLastScrollPosition();
                        }
                        String letterPopupText;
                        if (mListPageScrollerFragment != null && mIsFastScrollEnabledFromScrollBar) {
                            letterPopupText = mBrowseListAdapter.getLetterPopupText();
                            mBrowseListRecyclerView.updateLetterPopup(letterPopupText);
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS,
                                    letterPopupText);
                            TraceLog.log(Log.INFO, TAG, "update letter popup on scrolling:" + letterPopupText);
                        } else {
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS,
                                    "mListPageScrollerFragment is null, update letter popup not done:"
                                            + mIsFastScrollEnabledFromScrollBar);
                            TraceLog.log(Log.INFO, TAG, "mListPageScrollerFragment is null"
                                    + " update letter popup not done:" + mIsFastScrollEnabledFromScrollBar);
                        }
                    } else {
                        if (mScroll != null) {
                            mScrollDisplacement = mScroll.onScrollComplete(mBrowseListRecyclerView);
                            if (mMediaBrowseViewListener != null) {
                                mMediaBrowseViewListener.setLastBrowseScrollPosition(
                                        mLayoutManager.findFirstCompletelyVisibleItemPosition());
                            }
                            mBrowseListRecyclerView.calculatePageCount(mBrowseListAdapter);
                            String letterPopupText;
                            if (mIsFastScrollEnabledFromScrollBar) {
                                letterPopupText = mBrowseListAdapter.getLetterPopupText();
                                mScroll.updateLetterPopUp(letterPopupText);
                                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS,
                                        letterPopupText);
                                TraceLog.log(Log.INFO, TAG, "update letter popup on scrolling:"
                                        + letterPopupText);
                            } else {
                                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS,
                                        "mScroll is null, update letter popup not done:"
                                                + mIsFastScrollEnabledFromScrollBar);
                                TraceLog.log(Log.INFO, TAG, "mScroll is null"
                                        + " update letter popup not done:" + mIsFastScrollEnabledFromScrollBar);
                            }
                            //Updates up and down arrow with the scroll.
                            mScroll.updateUpDownVisibility(mLayoutManager,
                                    mBrowseListAdapter.getItemCount());
                            TraceLog.log(Log.INFO, TAG, "mScrollDisplacement:" + mScrollDisplacement);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "mScroll not initialized");
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                }
            }
        };
        mBrowseListRecyclerView.addOnScrollListener(mScrollListener);
        registerGlobalLayoutListener();
        mBrowseListRecyclerView.setOnTouchListener(new View.OnTouchListener() {
            /**
             * @brief Method notifies the touch event of recycler view.
             * @param view : Object of the recycler view.
             * @param event : object of MotionEvent.
             */
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                int action = event.getAction();
                if (isAdded() && mBrowseListAdapter != null && action == MotionEvent.ACTION_DOWN
                        && mBrowseListAdapter.getCursorVisibility()) {
                    mBrowseListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                }
                return mBounceViewListener.onTouchView(view, event);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * Function to initialize the scroll bar
     */
    private void initializeScrollBar() {
        TraceLog.entryLog();
        if (isAdded() && mBrowseListAdapter != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_INIT_SCROLL_BAR);
            if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
                int initialPosition = mBrowseListRecyclerView.computeVerticalScrollOffset();
                if (mScrollDisplacement > 0) {
                    mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.browse_item_list_height),
                            mScrollDisplacement, mBrowseListRecyclerView);
                    mScrollDisplacement = mScroll.getThumbPosition(mBrowseListRecyclerView);
                    mScroll.setProgressValue(DELTA_OFFSET);
                    mScroll.setProgressValue(mScrollDisplacement);
                } else {
                    mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.browse_item_list_height),
                            initialPosition, mBrowseListRecyclerView);
                    mScrollDisplacement = initialPosition;
                }
                mBrowseListRecyclerView.calculatePageCount(mBrowseListAdapter);
            } else {
                mScrollDisplacement = mBrowseListRecyclerView.computeVerticalScrollOffset();
                TraceLog.log(Log.INFO, TAG, "getHeight: " + mBrowseListRecyclerView.getHeight());
                TraceLog.log(Log.INFO, TAG, "getItemCount: " + mBrowseListAdapter.getItemCount());
                mListPageScrollerFragment.initialize(mBrowseListRecyclerView.getHeight());
                mBrowseListRecyclerView.calculatePageCount(mBrowseListAdapter);
                mListPageScrollerFragment.updateUpDownVisibility(mLayoutManager,
                        mBrowseListAdapter.getItemCount());
                mBrowseListRecyclerView.setScrollBarPageCountInitStatus(false);
            }
            unRegisterGlobalLayoutListener();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update update progress bar visibility
     * @param isVisible : progressbar visibility
     */
    private void updateProgressBarVisibility(boolean isVisible) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isVisible: " + isVisible);
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_PROGRESS_BAR_VISIBILITY, isVisible);
        if (isVisible) {
            TraceLog.log(Log.INFO, TAG, "Loading Data...");
            mProgressBar.setVisibility(View.VISIBLE);
            if (mScreenDensityEpf || mScreenDensityTpo) {
                mSearchFrameLayout.setVisibility(View.GONE);
                mTextViewPleaseWait.setVisibility(View.GONE);
            } else if (mScreenDensityTptf) {
                mLinearLayoutBrowseControlsContainer.setVisibility(View.GONE);
                mTextViewPleaseWait.setVisibility(View.VISIBLE);
            } else {
                mTextViewPleaseWait.setVisibility(View.VISIBLE);
            }
            mTextViewNoItem.setVisibility(View.INVISIBLE);
            mSearchResultNoItemLayout.setVisibility(View.INVISIBLE);
            mScrollContainerLayout.setVisibility(View.GONE);
            mBrowseListRecyclerView.setVisibility(View.GONE);
        } else {
            TraceLog.log(Log.INFO, TAG, "Loading Finished...");
            mProgressBar.setVisibility(View.GONE);
            if (mScreenDensityEpf || mScreenDensityTpo) {
                ((HorizontalDotedProgressBar) mProgressBar).stopAnimation();
                BrowseCategoryInfo activeBrowseCategoryInfo = null;
                if (mMediaBrowseViewListener != null) {
                    activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
                }
                if (activeBrowseCategoryInfo != null) {
                    if (activeBrowseCategoryInfo.getBrowseContext().getListType()
                            != Constants.BrowseListType.BROWSE_SEARCH) {
                        mSearchFrameLayout.setVisibility(View.VISIBLE);
                    }
                }
            } else if (mScreenDensityTptf) {
                mLinearLayoutBrowseControlsContainer.setVisibility(View.VISIBLE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid screen density");
            }
            mTextViewPleaseWait.setVisibility(View.GONE);
            showHideScrollBar(mArrayList.size());
            mBrowseListRecyclerView.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update error when browse list creation fails.
     */
    private void updateBrowsingListError() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "No Items in list");
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSING_LIST_ERR_NO_ITMS_IN_LIST);
        TraceLog.log(Log.INFO, TAG, "updateBrowsingListError mCurrentDeviceType : " + mCurrentDeviceType);
        if ((mCurrentSourceType == Constants.SourceType.CP_PROJECTION
                || mCurrentDeviceType == Constants.DeviceType.IPOD)
                && mSearchDialog != null && mSearchDialog.isAdded() && mSearchDialog.isVisible()) {
            TraceLog.log(Log.INFO, TAG, "Ipod search is in progress....!!!!! ");
            mProgressBar.setVisibility(View.VISIBLE);
        } else {
            mProgressBar.setVisibility(View.GONE);
            if (mScreenDensityEpf || mScreenDensityTpo) {
                ((HorizontalDotedProgressBar) mProgressBar).stopAnimation();
                mSearchFrameLayout.setVisibility(View.GONE);
            }
            mTextViewPleaseWait.setVisibility(View.GONE);
            mBrowseListRecyclerView.setVisibility(View.GONE);
            if (isSearchCategoryList()) {
                if (mMediaBrowseViewListener != null) {
                    String finalSearchString = mMediaBrowseViewListener.getSearchKeyword();
                    TraceLog.log(Log.INFO, TAG, "Searched string : " + finalSearchString);
                    mTextViewSearch.setText(String.format(mFormattedString,
                            MediaUtils.unicodeWrap(finalSearchString)));
                }
                mSearchResultNoItemLayout.setVisibility(View.VISIBLE);
            } else {
                mTextViewNoItem.setVisibility(View.VISIBLE);
            }
            mLinearLayoutAbcJump.setVisibility(View.GONE);
            if (mAbcSearchParentLayout != null) {
                mAbcSearchParentLayout.setVisibility(View.GONE);
            }
            mLinearLayoutBrowseSearch.setVisibility(View.GONE);
            mScrollContainerLayout.setVisibility(View.GONE);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to play the selected song from the list.
     * @param browseContext : browse context.
     */
    private void setSongToPlay(BrowseContext browseContext) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mIsSetSongToPlaySeledcted: " + mIsSetSongToPlaySeledcted);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SET_SONG_TO_PLAY_SELECTED,
                mIsSetSongToPlaySeledcted);
        if (browseContext != null && !mIsSetSongToPlaySeledcted) {
            mIsSetSongToPlaySeledcted = Constants.CONST_TRUE;
            TraceLog.log(Log.INFO, TAG, "browseContext: " + browseContext.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SET_SONG_TO_PLAY_BROWSE_CONTXT,
                    browseContext.getListType());
            browseContext.setTrackList(Constants.CONST_FALSE);
            mMediaBrowseListPresenter.playUsingContext(browseContext);
            if (mMediaBrowseViewListener != null) {
                mMediaBrowseViewListener.switchTabToPlaying();
            }
            if (mCurrentSourceType == Constants.SourceType.BTA && !MediaUtils.isTenPointOneP(mContext)) {
                boolean btBrowseListCompletionStatus = mMediaBrowseListPresenter.getBtBrowseListCompletionStatus();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SET_SONG_TO_PLAY_BROWSE_LT_CMP_STS,
                        btBrowseListCompletionStatus);
                if (!btBrowseListCompletionStatus) {
                    mIsListCallBackBlocked = MediaConstants.CONST_TRUE;
                    mIsResubscribeBtBrowseList = MediaConstants.CONST_TRUE;
                    stopGetBrowseListThread();
                    mArrayList.clear();
                    mBrowseListAdapter.notifyDataSetChanged();
                    updateProgressBarVisibility(MediaConstants.CONST_TRUE);
                }
                if (mMediaBrowseViewListener != null) {
                    mMediaBrowseViewListener.setBtBrowseListCompletionStatus(btBrowseListCompletionStatus);
                }
            }
            mIsSetSongToPlaySeledcted = Constants.CONST_FALSE;

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment setSongToPlay browseContext");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the next level of list for Folder browsing.
     * @param categoryType : category type.
     * @param selectedId : selected Folder id.
     * @param selectedItemName : selected folder level name.
     */
    private void setNextFolderBrowse(int categoryType, String selectedId, String selectedItemName,
                                      int browseListItemPosition) {
        TraceLog.entryLog();
        BrowseContext newBrowseContext = new BrowseContext();
        newBrowseContext.setItemId(selectedId);
        newBrowseContext.setCategoryType(categoryType);
        newBrowseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
        newBrowseContext.setMediaItemPosition(browseListItemPosition);
        BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(newBrowseContext);
        browseCategoryInfo.setBrowseTitle(selectedItemName);
        if (mMediaBrowseViewListener != null) {
            mMediaBrowseViewListener.selectCategory(browseCategoryInfo,
                    Constants.BrowsingType.FORWARD_BROWSING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the next level of list for Metadata browsing.
     * @param categoryType : active category type.
     * @param selectedId : selected browse item id.
     * @param selectedItemName : selected browse level name.
     * @param isBackTrackInfoNeeded : The information that denotes whether back track
     *                              is needed or not for the category.
     */
    private void setNextLevelBrowse(int categoryType, String selectedId,
                                    String selectedItemName,
                                    boolean isBackTrackInfoNeeded, int browseListItemPosition) {
        TraceLog.entryLog();
        BrowseContext newBrowseContext = new BrowseContext();
        newBrowseContext.setItemId(selectedId);
        newBrowseContext.setCategoryType(getNextBrowseCategory(categoryType));
        newBrowseContext.setMediaItemPosition(browseListItemPosition);
        newBrowseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
        BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(newBrowseContext);
        browseCategoryInfo.setBrowseTitle(selectedItemName);
        browseCategoryInfo.setIsBackTrackNeeded(isBackTrackInfoNeeded);

        if (mMediaBrowseViewListener != null) {
            mMediaBrowseViewListener.selectCategory(browseCategoryInfo,
                    Constants.BrowsingType.FORWARD_BROWSING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the next level of list for Album(single album) browsing.
     * @param categoryType : active category type.
     * @param selectedId : selected browse item id.
     * @param selectedItemName : selected browse level name.
     */
    private void setNextLevelBrowseWithoutBackTrack(int categoryType, String selectedId, String selectedItemName,
                                                    int browseListItemPosition) {
        TraceLog.entryLog();
        //CACDF-13431
        TraceLog.log(Log.INFO, TAG, "categoryType : " + categoryType + " selectedId " + selectedId
                + " selectedItemName " + selectedItemName);
        setNextLevelBrowse(categoryType, selectedId, selectedItemName, false, browseListItemPosition);
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            activeBrowseCategoryInfo.setBrowseTitle(selectedItemName);
            TraceLog.log(Log.INFO, TAG, "getUsbBrowseListItems: active browse category info : "
                    + activeBrowseCategoryInfo.toString());
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();

            if (activeBrowseContext != null) {
                int listSize = mMediaBrowseListPresenter.getCategoryListSize(activeBrowseContext);
                mTotalListSize = listSize;
                mListTitle = activeBrowseCategoryInfo.getBrowseTitle();
                mTextViewTitle.setText(MediaUtils.unicodeWrap(activeBrowseCategoryInfo.getBrowseTitle()));
                mIsCurrentPlayingList = mMediaBrowseListPresenter.isCurrentPlayingList(activeBrowseContext);
                if (mCurrentDeviceType != Constants.DeviceType.MTP) {
                    updateControlsVisibility();
                    loadBrowseListItems(listSize);
                } else {
                    mIsNotificationForSingleAlbumExpected = true;
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, MediaBrowseListFragment.class.getName()
                        + "setNextLevelBrowseWithoutBackTrack::activeBrowseContext is null!");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, MediaBrowseListFragment.class.getName()
                    + "setNextLevelBrowseWithoutBackTrack::activeBrowseCategoryInfo is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to update the controls visibility based on the current list length.
     */
    private void updateControlsVisibility() {
        TraceLog.entryLog();
        boolean scrollControlsVisibility  = (mTotalListSize > MediaConstants.CONST_FOUR);
        TraceLog.log(Log.INFO, TAG, "scrollControlsVisibility : "
                + scrollControlsVisibility);
        if (scrollControlsVisibility) {
            mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
            mScrollContainerLayout.setVisibility(View.VISIBLE);
            mBrowseListRecyclerView.setVisibility(View.VISIBLE);
        } else {
            if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
                mScrollContainerLayout.setVisibility(View.GONE);
            } else {
                mFrameLayoutScrollBar.setVisibility(View.GONE);
            }
        }
        mTextViewNoItem.setVisibility((mTotalListSize <= MediaConstants.CONST_ZERO) ? View.VISIBLE : View.INVISIBLE);
        if (mTotalListSize <= MediaConstants.CONST_ZERO) {
            mBrowseListRecyclerView.setVisibility(View.GONE);
        } else {
            mBrowseListRecyclerView.setVisibility(View.VISIBLE);
        }

        if (mScreenDensityTptf) {
            mLinearLayoutAbcJumpContainer.setVisibility(View.GONE);
        } else {
            mLinearLayoutAbcJump.setVisibility(View.GONE);
            if (mAbcSearchParentLayout != null) {
                mAbcSearchParentLayout.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if "All Songs" are to be added in the list.
     * @param listSize : list size.
     * @param item : browse items at zeroth index.
     * @return boolean : isAllSongs.
     */
    private boolean isAllSongsAdded(int listSize, BrowseItem item) {
        TraceLog.log(Log.INFO, TAG, "listSize: " + listSize);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_LIST_SIZE, listSize);
        boolean addAllSongs = MediaConstants.CONST_FALSE;
        BrowseCategoryInfo activeBrowseCategoryInfo
                = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            TraceLog.log(Log.INFO, TAG,
                    "isAllSongsAdded: active browse category info : "
                            + activeBrowseCategoryInfo.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_ACTIVE_BROWSE_CAT_INFO,
                    activeBrowseCategoryInfo.getBrowseTitle());
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                TraceLog.log(Log.INFO, TAG, "isAllSongsAdded: activeBrowseContext : "
                                + activeBrowseContext.toString());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_ACTIVE_BROWSE_CONTXT,
                        activeBrowseContext.getListType());
                int categoryType = activeBrowseContext.getCategoryType();
                TraceLog.log(Log.INFO, TAG, "categoryType : " + categoryType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_CAT_TYPE,
                        categoryType);
                if (mStartIndex == MediaConstants.CONST_ZERO
                        && activeBrowseContext.getListType()
                        != Constants.BrowseListType.BROWSE_SEARCH) {
                    if (categoryType == Constants.BrowseCategory.BROWSE_ALBUM
                            && listSize > MediaConstants.CONST_ONE) {
                        if (mCurrentDeviceType == Constants.DeviceType.IPOD
                                || mCurrentSourceType == Constants.SourceType.CP_PROJECTION) {
                            addAllSongs = MediaConstants.CONST_FALSE;
                        } else {
                            addAllSongs = MediaConstants.CONST_TRUE;
                        }
                    } else if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER
                            && item.getItemType() == Constants.FolderKind.FOLDERKIND_FOLDER) {
                        addAllSongs = MediaConstants.CONST_TRUE;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "All songs not added");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_NOT_ADDED);
                    }
                }
            }
        }

        // Currently MTP doesn't have all songs category
        if (mCurrentDeviceType == Constants.DeviceType.MTP) {
            addAllSongs = MediaConstants.CONST_FALSE;
        }

        TraceLog.log(Log.INFO, TAG, "addAllSongs: " + addAllSongs);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_ALL_SONGS_ADDED_ALL_SONGS, addAllSongs);
        return addAllSongs;
    }

    /**
     * @brief Method to set context to load the all song list.
     */
    private void setAllSongsBrowse() {
        TraceLog.entryLog();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            TraceLog.log(Log.INFO, TAG,
                    "getBrowseListItems: active browse category info : "
                            + activeBrowseCategoryInfo.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SET_ALL_SONGS_BROWSE_ACTIVE_BROWSE_CAT_INFO,
                    activeBrowseCategoryInfo.getBrowseTitle());
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                TraceLog.log(Log.INFO, TAG, "getBrowseListItems: activeBrowseContext : "
                                + activeBrowseContext.toString());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SET_ALL_SONGS_BROWSE_ACTIVE_BROWSE_CONTXT,
                        activeBrowseContext.getListType());
                int activeCategory = activeBrowseContext.getCategoryType();
                int nextLevel = Constants.BrowseCategory.BROWSE_DEFAULT;
                if (activeCategory == Constants.BrowseCategory.BROWSE_ALBUM) {
                    nextLevel = Constants.BrowseCategory.BROWSE_SONGS;
                } else if (activeCategory == Constants.BrowseCategory.BROWSE_FOLDER) {
                    nextLevel = Constants.BrowseCategory.BROWSE_FOLDER_SONG;
                } else {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SET_ALL_SONGS_BROWSE_DEFAULT_NXT_LVL);
                }

                if (nextLevel == Constants.BrowseCategory.BROWSE_DEFAULT) {
                    updateBrowsingListError();
                } else {
                    BrowseContext newBrowseContext = new BrowseContext();
                    newBrowseContext.setCategoryType(nextLevel);
                    newBrowseContext.setItemId(activeBrowseContext.getItemId());
                    newBrowseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
                    BrowseCategoryInfo browseCategoryInfo
                            = new BrowseCategoryInfo(newBrowseContext);
                    browseCategoryInfo.setBrowseTitle(
                            MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.media_textview_browse_list_all_songs));
                    mMediaBrowseViewListener.selectCategory(browseCategoryInfo,
                            Constants.BrowsingType.FORWARD_BROWSING);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment setAllSongsBrowse activeBrowseContext");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment setAllSongsBrowse activeBrowseCategoryInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the browse item name.
     * @param  browseItemString : Browse string name from service.
     * @return String : string name to show in the list.
     */
    private String getBrowseItemName(String browseItemString, String listItemString) {
        TraceLog.entryLog();
        String listTitle = browseItemString.trim();
        if (listTitle != null && !listTitle.equals(MediaConstants.EMPTY_STRING)
                && !listTitle.equals(MediaConstants.UNKNOWN_METADATA)) {
            listItemString = listTitle;
        }
        TraceLog.exitLog();
        return listItemString;
    }

    /**
     * @brief Method to set browse title
     * @param textView : textview
     */
    private void setBrowseTitle(TextView textView) {
        TraceLog.entryLog();
        if (mMediaBrowseViewListener != null) {
            BrowseCategoryInfo activeBrowseCategoryInfo
                    = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
            if (textView != null && activeBrowseCategoryInfo != null) {
                TraceLog.log(Log.INFO, TAG, "setBrowseTitle: category not null : ");
                BrowseContext browseContext = activeBrowseCategoryInfo.getBrowseContext();
                if (browseContext != null) {
                    mCurrentCategory = browseContext.getCategoryType();
                    TraceLog.log(Log.INFO, TAG, browseContext.toString());
                    mListTitle = activeBrowseCategoryInfo.getBrowseTitle();
                    TraceLog.log(Log.INFO, TAG, "setBrowseTitle: browse title : "
                            + mListTitle);
                    textView.setText(MediaUtils.unicodeWrap(mListTitle));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if the current list item is now playing.
     * @return boolean : is the current playing song.
     */
    private boolean isSongsList() {
        TraceLog.entryLog();
        boolean isSongsList = MediaConstants.CONST_FALSE;

        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            TraceLog.log(Log.INFO, TAG, "isSongsList: active browse category info : "
                            + activeBrowseCategoryInfo.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_SONGS_LIST_ACTIVE_BROWSE_CAT_INFO,
                    activeBrowseCategoryInfo.getBrowseTitle());
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                TraceLog.log(Log.INFO, TAG,
                        "isSongsList: activeBrowseContext : " + activeBrowseContext.toString());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_SONGS_LIST_ACTIVE_BROWSE_CONTXT,
                        activeBrowseContext.getListType());
                int activeCategory = activeBrowseContext.getCategoryType();
                if ((activeCategory == Constants.BrowseCategory.BROWSE_SONGS
                        || activeCategory == Constants.BrowseCategory.BROWSE_FOLDER
                        || activeCategory == Constants.BrowseCategory.BROWSE_FOLDER_SONG)) {
                    isSongsList = MediaConstants.CONST_TRUE;
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, "isSongsList: " + isSongsList);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_IS_SONGS_LIST, isSongsList);
        TraceLog.exitLog();
        return isSongsList;
    }

    /**
     * @brief  Method to get the string id.
     * @param  stringId : string id.
     * @return String : string value of the resource name.
     */
    private String getResourceString(int stringId) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = MediaUtils.getStringResource(mContext, stringId);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, noSuchFieldError);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Method to get search list size and item list
     * @param searchString : search string .
     */
    private void getSearchListSizeAndItems(String searchString) {
        TraceLog.entryLog();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(activeBrowseCategoryInfo);
        browseCategoryInfo.setSearchString(searchString);
        BrowseContext browseContext = browseCategoryInfo.getBrowseContext();
        if (browseContext != null) {
            if (mCurrentSourceType == Constants.SourceType.BTA) {
                mMediaBrowseListPresenter.exitList();
            } else {
                stopGetBrowseListThread();
            }
            browseContext.setListType(Constants.BrowseListType.BROWSE_SEARCH);
            browseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
            browseCategoryInfo.setBrowseContext(browseContext);
            if (mMediaBrowseViewListener != null) {
                mMediaBrowseViewListener.selectCategory(browseCategoryInfo,
                        Constants.BrowsingType.FORWARD_BROWSING);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment getSearchListSizeAndItems browseContext");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get browse list size for USB
     */
    private void handleUsbBrowseList() {
        TraceLog.entryLog();
        mProgressBar.setVisibility(View.GONE);
        if (mScreenDensityEpf || mScreenDensityTpo) {
            ((HorizontalDotedProgressBar) mProgressBar).stopAnimation();
        }
        mTextViewPleaseWait.setVisibility(View.GONE);
        TraceLog.log(Log.INFO, TAG, "usbDeviceType :" + mCurrentDeviceType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_HANDLE_USB_BROWSE_LIST_USB_DEV_TYPE,
                mCurrentDeviceType);
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            TraceLog.log(Log.INFO, TAG, "activeBrowseCategoryInfo :" + activeBrowseCategoryInfo.toString());
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                if ((mCurrentSourceType == Constants.SourceType.USB1
                        || mCurrentSourceType == Constants.SourceType.USB2)
                        && mCurrentDeviceType == Constants.DeviceType.MTP) {
                    //CACDF-10205
                    mScrollContainerLayout.setVisibility(View.GONE);
                    mProgressBar.setVisibility(View.VISIBLE);
                    mTextViewPleaseWait.setVisibility(View.VISIBLE);
                    getUsbBrowseListSize();
                } else if ((((mCurrentSourceType == Constants.SourceType.USB1
                        || mCurrentSourceType == Constants.SourceType.USB2)
                        && mCurrentDeviceType == Constants.DeviceType.IPOD)
                        || mCurrentSourceType == Constants.SourceType.CP_PROJECTION)
                        && activeBrowseContext.getListType()
                        == Constants.BrowseListType.BROWSE_SEARCH) {
                    TraceLog.log(Log.INFO, TAG, "usbDeviceType :search" + mCurrentDeviceType);
                    mLogUtility.info(MediaHmiLogIds
                                    .MEDIA_HMI_BROWSE_LIST_FRAG_HANDLE_USB_BROWSE_LIST_SEARCH_USB_DEV_TYPE,
                            mCurrentDeviceType);
                    mArrayList.clear();
                    mLoadListRequested = true;
                    mProgressBar.setVisibility(View.VISIBLE);
                    mTextViewPleaseWait.setVisibility(View.VISIBLE);
                    mScrollContainerLayout.setVisibility(View.GONE);
                    mMediaBrowseListPresenter.getSearchItemSize(
                            activeBrowseCategoryInfo.getSearchString(), activeBrowseContext.getCategoryType());
                } else {
                    getUsbBrowseListSize();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get browse list size for USB
     */
    private void getUsbBrowseListSize() {
        TraceLog.entryLog();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            TraceLog.log(Log.INFO, TAG, "activeBrowseCategoryInfo : "
                    + activeBrowseCategoryInfo.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_ACTIVE_BROWSE_CAT_INFO,
                    activeBrowseCategoryInfo.getBrowseTitle());
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                TraceLog.log(Log.INFO, TAG, "activeBrowseContext : "
                        + activeBrowseContext.toString());
                mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_ACTIVE_BROWSE_CONTXT,
                        activeBrowseContext.getListType());
                int categoryType = activeBrowseContext.getCategoryType();
                TraceLog.log(Log.INFO, TAG, "categoryType: " + categoryType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_CAT_TYPE,
                        categoryType);
                int listType = activeBrowseContext.getListType();
                TraceLog.log(Log.INFO, TAG, "listType: " + listType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE_LIST_TYPE,
                        listType);
                updateProgressBarVisibility(MediaConstants.CONST_TRUE);
                //  Moving list fetch operation to the background.
                BrowseCategoryInfo finalActiveBrowseCategoryInfo = activeBrowseCategoryInfo;
                if (MediaLiveModelImpl.getInstance().getBackgroundThreadHandler() != null) {
                    MediaLiveModelImpl.getInstance().getBackgroundThreadHandler().post(() ->
                            handleListSizeAndLoadData(finalActiveBrowseCategoryInfo, activeBrowseContext,
                            categoryType, listType));
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment getUsbBrowseListSize activeBrowseContext");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment getUsbBrowseListSize activeBrowseCategoryInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform get list size operation.
     * @param activeBrowseCategoryInfo : activeBrowseCategoryInfo
     * @param activeBrowseContext : activeBrowseContext
     * @param categoryType : categoryType.
     * @param listType : list type.
     */
    private void handleListSizeAndLoadData(final BrowseCategoryInfo activeBrowseCategoryInfo,
                                           final BrowseContext activeBrowseContext,
                                           final int categoryType, final int listType) {
        TraceLog.entryLog();
        int listSize;
        if (listType != Constants.BrowseListType.BROWSE_SEARCH) {
            if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER
                    || categoryType == Constants.BrowseCategory.BROWSE_FOLDER_SONG) {
                listSize = mMediaBrowseListPresenter.getFolderListSize(activeBrowseContext);
            } else {
                listSize = mMediaBrowseListPresenter
                        .getCategoryListSize(activeBrowseContext);
                if (listSize == MediaConstants.CONST_ALBUM_LEN_FOR_NAV_SONGS
                        && categoryType == Constants.BrowseCategory.BROWSE_ALBUM) {
                    TraceLog.log(Log.INFO, TAG, "ALBUM Size is One! Clearing Title");
                    mListTitle = "";
                }
            }
        } else {
            String searchString = activeBrowseCategoryInfo.getSearchString();
            listSize = mMediaBrowseListPresenter.getSearchItemSize(searchString, categoryType);
        }
        if (mBrowseListRecyclerView != null && isAdded()) {
            loadUsbListFromSize(categoryType, listSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load usb list size.
     * @param categoryType : category type.
     * @param listSize : list type.
     */
    private void loadUsbListFromSize(int categoryType, int listSize) {
        TraceLog.entryLog();
        mTotalListSize = listSize;
        //For updating UI thread using handler.
        mBrowseListRecyclerView.post(() -> {
            if (isAdded()) {
                mCurrentCategory = categoryType;
                TraceLog.log(Log.INFO, TAG, "List items size : " + listSize);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_GET_USB_BROWSE_LIST_SIZE, listSize);
                if (listSize <= MediaConstants.CONST_ZERO) {
                    if (mCurrentDeviceType != Constants.DeviceType.MTP) {
                        updateBrowsingListError();
                    }
                } else {
                    // In case of MTP, browse list size will receive as notification
                    if (mCurrentDeviceType != Constants.DeviceType.MTP) {
                        loadBrowseListItems(listSize);
                    }
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch the list items from service.
     * @param startIndex : start index.
     * @param count : count value.
     */
    private void fetchBrowseList(int startIndex, int count) {
        TraceLog.log(Log.INFO, TAG, "startIndex :" + startIndex + " count :" + count);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_FETCH_BROWSE_LIST_START_INDEX_AND_COUNT,
                new Integer[]{startIndex, count});
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            TraceLog.log(Log.INFO, TAG, "getUsbBrowseListItems: active browse category info : "
                            + activeBrowseCategoryInfo.toString());
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_FETCH_BROWSE_LIST_ACTIVE_BROWSE_CAT_INFO,
                    activeBrowseCategoryInfo.getBrowseTitle());
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                if (mIsResubscribeBtBrowseList) {
                    activeBrowseContext.setBrowsingType(Constants.BrowsingType.RESUBSCRIBE_BROWSE);
                }
                mIsResubscribeBtBrowseList = Constants.CONST_FALSE;
                mTempStartIndex = startIndex;
                TraceLog.log(Log.INFO, TAG, "getUsbBrowseListItems: activeBrowseContext :"
                        + activeBrowseContext.toString());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_FETCH_BROWSE_LIST_ACTIVE_BROWSE_CONTXT,
                        activeBrowseContext.getListType());
                BrowseFilter browseFilter
                        = new BrowseFilter(activeBrowseContext, startIndex, count);
                int categoryType = activeBrowseContext.getCategoryType();
                if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER
                        || categoryType == Constants.BrowseCategory.BROWSE_FOLDER_SONG) {
                    mMediaBrowseListPresenter.getFolderItems(browseFilter);
                } else {
                    mMediaBrowseListPresenter.getCategoryListItems(browseFilter);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment fetchBrowseList activeBrowseContext");
            }
        }  else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment fetchBrowseList activeBrowseCategoryInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the browse list in view when no size was given by the device.
     * @param browseList : Browse items list.
     */
    private void updateIpodBrowseListWithoutSize(List<BrowseListItem> browseList) {
        TraceLog.entryLog();
        int listIndex;
        boolean isTrackNumbered = isTrackListNumberingNeeded();
        for (listIndex = MediaConstants.CONST_ZERO; listIndex < browseList.size(); listIndex++) {
            mArrayList.add(browseList.get(listIndex));
            if (isTrackNumbered) {
                String updatedTrackName = String.format(Locale.ENGLISH,
                        TRACK_LIST_NUMBER_INFO_FORMAT, listIndex + 1,
                        ". " + MediaUtils.unicodeWrap(browseList.get(listIndex).getListItemName()));
                mArrayList.get(listIndex).setListItemName(updatedTrackName);
            } else {
                mArrayList.get(listIndex).setListItemName(MediaUtils
                        .unicodeWrap(browseList.get(listIndex).getListItemName()));
            }
        }
        TraceLog.log(Log.INFO, TAG, "mArrayList size : " + mArrayList.size());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSE_LIST_WITHOUT_SIZE_ARRAY_LIST_SIZE,
                mArrayList.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the bluetooth browse list in view when no size was given by the device.
     * @param browseList : Browse items list.
     */
    private void updateBtaBrowseListWithoutSize(List<BrowseListItem> browseList) {
        TraceLog.entryLog();
        boolean canShowTrack = false;
        int catType = 0;
        if (mMediaBrowseViewListener != null) {
            catType = mMediaBrowseViewListener.getParentBrowseCategoryType();
        }
        if (catType == Constants.BrowseCategory.BROWSE_ALBUM
                || catType == Constants.BrowseCategory.BROWSE_ARTIST) {
            if (browseList.size() > MediaConstants.CONST_ZERO) {
                BrowseListItem item = browseList.get(MediaConstants.CONST_ZERO);
                canShowTrack = !item.getListItemNextLevelIcon();
            }
        }

        int trackIndex = 0;
        if (mArrayList.size() > MediaConstants.CONST_ZERO) {
            trackIndex = mArrayList.size();
        }

        int listIndex;
        for (listIndex = MediaConstants.CONST_ZERO; listIndex < browseList.size(); listIndex++) {
            mArrayList.add(browseList.get(listIndex));
            int updateIndex = trackIndex + listIndex;
            if (canShowTrack) {
                String updatedTrackName = String.format(Locale.ENGLISH,
                        TRACK_LIST_NUMBER_INFO_FORMAT, updateIndex + 1,
                        ". " + MediaUtils.unicodeWrap(browseList.get(listIndex).getListItemName()));
                mArrayList.get(updateIndex).setListItemName(updatedTrackName);
            } else {
                mArrayList.get(updateIndex).setListItemName(MediaUtils
                        .unicodeWrap(browseList.get(listIndex).getListItemName()));
            }
        }
        TraceLog.log(Log.INFO, TAG, "mArrayList size : " + mArrayList.size());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BTA_BROWSE_LIST_WITHOUT_SIZE_ARRAY_LIST_SIZE,
                mArrayList.size());
        TraceLog.exitLog();
    }

    /**
     * @brief Handle the bta browse list for device which does not provide list size
     */
    private void handleBtaBrowseListWithoutSize() {
        TraceLog.entryLog();
        if (mScreenDensityTptf) {
            mLinearLayoutAbcJumpContainer.setVisibility(View.GONE);
        } else {
            mLinearLayoutAbcJump.setVisibility(View.GONE);
            if (mAbcSearchParentLayout != null) {
                mAbcSearchParentLayout.setVisibility(View.GONE);
            }
        }
        mLinearLayoutBrowseSearch.setVisibility(View.GONE);
        mArrayList.clear();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            BrowseContext activeBrowseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (activeBrowseContext != null) {
                int listSize = Constants.DEFAULT_INT_VALUE_ZERO;
                mTotalListSize = listSize;
                if (!mIsResubscribeBtBrowseList
                        && activeBrowseContext.getListType() == Constants.BrowseListType.BROWSE_SEARCH) {
                    mTotalListSize = mMediaBrowseListPresenter.getSearchItemSize(
                            activeBrowseCategoryInfo.getSearchString(), activeBrowseContext.getCategoryType());
                } else {
                    if (mIsResubscribeBtBrowseList) {
                        activeBrowseContext.setBrowsingType(Constants.BrowsingType.RESUBSCRIBE_BROWSE);
                    }
                    mTotalListSize = mMediaBrowseListPresenter.getCategoryListSize(activeBrowseContext);
                    mIsListCallBackBlocked = MediaConstants.CONST_FALSE;
                }
                loadBrowseListItems(listSize);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the USB browse list in view.
     * @param listItems : Browse items list.
     */
    private void updateUsbBrowseList(List<BrowseListItem> listItems, int startIndex) {
        TraceLog.log(Log.INFO, TAG, "listItems size : " + listItems.size());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST_SIZE,
                listItems.size());
        int listIndex;
        int serviceListIndex;
        if (mArrayList.size() >= listItems.size()) {
            for (listIndex = startIndex, serviceListIndex = MediaConstants.CONST_ZERO;
                 listIndex < startIndex + listItems.size(); listIndex++) {
                TraceLog.log(Log.INFO, TAG, "listIndex : " + listIndex);
                TraceLog.log(Log.INFO, TAG, "serviceListIndex : " + serviceListIndex);
                //Fix for crash issue while removing the iPod device CACDF-45736
                if (listIndex < mArrayList.size() && serviceListIndex < listItems.size()) {
                    mArrayList.set(listIndex, listItems.get(serviceListIndex));
                }
                serviceListIndex++;
            }
        }
    }

    /**
     * @brief Method to check whether track needs to be numbered in browse list
     */
    private boolean isTrackListNumberingNeeded() {
        boolean isTrackListNumbered = false;
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null
                && activeBrowseCategoryInfo.getBrowseContext() != null) {
            int activeCategory = activeBrowseCategoryInfo.getBrowseContext().getCategoryType();
            int listType = activeBrowseCategoryInfo.getBrowseContext().getListType();
            if (listType != Constants.BrowseListType.BROWSE_SEARCH
                    && ((activeCategory == Constants.BrowseCategory.BROWSE_SONGS
                    && mMediaBrowseViewListener.getParentBrowseCategoryType()
                    == Constants.BrowseCategory.BROWSE_ARTIST)
                    || (activeCategory == Constants.BrowseCategory.BROWSE_SONGS
                    && mMediaBrowseViewListener.getParentBrowseCategoryType()
                    == Constants.BrowseCategory.BROWSE_ALBUM))) {
                isTrackListNumbered = true;
            }
            String allSongs = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_browse_list_all_songs);
            if (activeBrowseCategoryInfo.getBrowseTitle().equals(allSongs)) {
                isTrackListNumbered = false;
            }
        }
        return isTrackListNumbered;
    }

    /**
     * @brief Method show popup when user tries to interact with driver distraction locked items.
     * @param message : message for popup.
     */
    private void showDdPopup(String message) {
        TraceLog.entryLog();
        mIsDdPopUpActive = true;
        mMediaBrowseListPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                .CONFIRMATION_TONE_2);
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_2);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupMessage(message);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(
                getContext(), hmi.common.resources.R.string.media_text_popup_ok)});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mIsDdPopUpActive = false;
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_ON_POPUP_TIME_OUT_ID, popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id
             * @param buttonId : button Id
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds
                        .MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_ON_BTN_SELECTED_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.DRIVER_DISTRACTION) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.SINGLE_BUTTON) {
                        TraceLog.log(Log.INFO, TAG, "OK button pressed");
                        mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_POPUP_OK_BUTTON_PRESSED);
                    }
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId
                            .DRIVER_DISTRACTION);
                    mIsDdPopUpActive = false;
                }
                TraceLog.exitLog();
            }

            @Override
            public void isVisiblePopup(boolean isPopupVisible) {
                int browseListVisibility;
                if (isPopupVisible) {
                    browseListVisibility = MediaConstants.View.DISAPPEARING;
                } else {
                    browseListVisibility = MediaConstants.View.APPEARING;
                }
                PopupLifeCycleManager.getInstance().notifyViewChange(browseListVisibility);
            }
        });
        int stateValue = mMediaBrowseListPresenter.getJudgementState(mJudgementType);
        if (stateValue == Constants.JudgmentState.RESTRICTED) {
            if (mSearchDialog != null && mSearchDialog.isAdded()) {
                mSearchDialog.hideKeyboard();
            }

            if (mKeyboardDialog != null && mKeyboardDialog.isAdded()) {
                mKeyboardDialog.hideKeyboard();
            }
        } else {
            if (stateValue != Constants.JudgmentState.NOT_RESTRICTED) {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_SHOW_DD_STATE_NOT_RECOGNISED);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify value from BrowseListAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mBrowseListAdapter != null) {
                mBrowseListAdapter.notifyDataSetChanged();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mLetterPopupHandler != null) {
            mLetterPopupHandler.removeCallbacksAndMessages(null);
        }
        if (mAbcJumpHandler != null) {
            mAbcJumpHandler.removeCallbacksAndMessages(null);
        }
        if (mSearchDialog != null && mSearchDialog.isAdded()) {
            mSearchDialog.hideKeyboard();
        }

        if (mKeyboardDialog != null && mKeyboardDialog.isAdded()) {
            mKeyboardDialog.hideKeyboard();
        }
        stopGetBrowseListThread();
        stopBlockBrowseCallback();
        unRegisterPopupLifeCycle();
    }

    /**
     * @brief Method to handle clear search result action from
     * {@link BrowseListAdapter}.
     */
    @Override
    public void clearSearch() {
        TraceLog.entryLog();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        updateProgressBarVisibility(MediaConstants.CONST_TRUE);
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeBrowseCategoryInfo != null) {
            activeBrowseCategoryInfo.setIsBackTrackNeeded(true);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment clearSearch activeBrowseCategoryInfo");
        }
        backPressed();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle back press.
     */
    private void backPressed() {
        TraceLog.entryLog();
        stopGetBrowseListThread();
        BrowseCategoryInfo activeCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (activeCategoryInfo != null) {
            int activeBrowseLevel = activeCategoryInfo.getBrowseLevel();
            //Logic to show folder partition list when back pressed from top folder list

            if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
                if (activeBrowseLevel <= MediaConstants.CONST_ONE) {
                    setBankScrollVisibility(true);
                    mFrameLayout.setVisibility(View.GONE);
                } else {
                    setBankScrollVisibility(false);
                    mFrameLayout.setVisibility(View.VISIBLE);
                }
            }
            int partitionCount = mMediaBrowseListPresenter.getRootFolderListSize();
            TraceLog.log(Log.INFO, TAG, "partitionCount" + partitionCount);

            if (mCurrentCategory == Constants.BrowseCategory.BROWSE_FOLDER
                    && partitionCount > MediaConstants.CONST_ONE
                    && activeBrowseLevel <= MediaConstants.CONST_ONE) {
                mMediaBrowseViewListener.backPressedFromTopFolder(partitionCount);
            } else {
                if (mCurrentSourceType == Constants.SourceType.BTA) {
                    if (activeBrowseLevel > MediaConstants.CONST_ONE) {
                        mMediaBrowseListPresenter.exitList();
                    }
                    BrowseContext activeBrowseContext = activeCategoryInfo.getBrowseContext();
                    if (activeBrowseContext.getListType() == Constants.BrowseListType.BROWSE_SEARCH) {
                        mMediaBrowseViewListener.clearBtaSearch();
                    } else {
                        mMediaBrowseViewListener.backPressed();
                    }
                } else {
                    mMediaBrowseViewListener.backPressed();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if the current fragment is used for search.
     * @return true if the fragment is added as a browse category item.
     */
    private boolean isSearchCategoryList() {
        TraceLog.entryLog();
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        boolean isSearchListItem = false;
        if (activeBrowseCategoryInfo != null) {
            BrowseContext browseContext = activeBrowseCategoryInfo.getBrowseContext();
            if (browseContext != null
                    && browseContext.getListType() == Constants.BrowseListType.BROWSE_SEARCH) {
                isSearchListItem = true;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment isSearchCategoryList activeBrowseCategoryInfo");
        }
        TraceLog.exitLog();
        return isSearchListItem;
    }

    /**
     * @brief Method to update keyboard visibility
     */
    public void updateKeyboardVisibility() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mSearchDialog != null && mSearchDialog.isAdded()) {
                mSearchDialog.hideKeyboard();
                mSearchDialog.dismiss();
            }
            if (mKeyboardDialog != null && mKeyboardDialog.isAdded()) {
                mKeyboardDialog.hideKeyboard();
                mKeyboardDialog.dismiss();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get available search characters service
     */
    private void updateSearchKeyBoardWithAvailableCharacters() {
        TraceLog.entryLog();
        String availableCharacters = mMediaBrowseListPresenter.getSearchCharacterCandidates();
        TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates" + availableCharacters);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_SEARCH_CHAR_CHNG_AVAILABLE_CHARS,
                availableCharacters);
        if (availableCharacters != null) {
            if (mSearchDialog != null && mSearchDialog.isAdded()) {
                mSearchDialog.setAvailableCharacters(availableCharacters);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment onSearchCharacterChange availableCharacters");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update browselist adapter with loaded data
     * @param searchKeyword : keyword for search
     */
    private void updateBrowseListAdapter(String searchKeyword) {
        mTextViewNoItem.setVisibility(View.INVISIBLE);
        mSearchResultNoItemLayout.setVisibility(View.INVISIBLE);
        int currentSongId = MediaConstants.ITEM_INVALID;
        TrackInfo trackInfo = mMediaBrowseListPresenter.getCurrentTrackInfo();
        if (isSongsList() && trackInfo != null && trackInfo.getMediaMetaData() != null) {
            currentSongId = trackInfo.getMediaMetaData().getAlbumId();
        } else {
            mLogUtility.info(MediaHmiLogIds
                    .MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST_NEED_NOT_HIGHLIGHT_CRNT_TRK);
        }
        if (mBrowseListAdapter == null) {
            mBrowseListAdapter = new BrowseListAdapter(mContext, mArrayList, this);
            mBrowseListRecyclerView.setAdapter(mBrowseListAdapter);
        } else {
            TraceLog.log(Log.INFO, TAG, "mBrowseListAdapter not null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaBrowseListFragment updateBrowseListAdapter mBrowseListAdapter");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST,
                "currentSongId" + currentSongId + "source" + mCurrentSourceType);
        mBrowseListAdapter.setCurrentSongId(currentSongId);
        mBrowseListAdapter.setSearchKeyword(searchKeyword);
        if (mCurrentSourceType == Constants.SourceType.BTA) {
            mBrowseListAdapter.updateBrowseListAdapter(mArrayList);
        } else {
            int itemCount = getItemCount(mTotalListSize, mTempStartIndex);
            mBrowseListAdapter.updateBrowseListAdapterForUsb(mArrayList, mTempStartIndex, mTempStartIndex + itemCount);
        }
        TraceLog.log(Log.INFO, TAG, "notifyDataSetChanged done itemCount" + mBrowseListAdapter.getItemCount());
        TraceLog.log(Log.INFO, TAG, "notifyDataSetChanged done mArrayList" + mArrayList.size());

        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_USB_BROWSE_LIST_DATA_SET_CHNGD);
        mBrowseListRecyclerView.post(() -> {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_UPDATE_BROWSE_LIST_ADAPTER_SCROLL_BAR);
            initializeScrollBar();
            }
        );
        showHideScrollBar(mArrayList.size());
        moveToAbcJumpPosition();
    }

    /**
     * @brief Method to jump to ABC Jump position in the list
     */
    private void moveToAbcJumpPosition() {
        TraceLog.log(Log.INFO, TAG, "mAbcSearchIndex: " + mAbcSearchIndex + " size " + mArrayList.size());
        if (mAbcSearchIndex != MediaConstants.INVALID_POSITION && mAbcSearchIndex <= mArrayList.size()) {
            TraceLog.log(Log.INFO, TAG, "ScrollToPosition: " + mAbcSearchIndex);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_TXT_CHNG_SCROLL_POS, mAbcSearchIndex);
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mBrowseListRecyclerView.getLayoutManager();
            if (layoutManager != null) {
                if (mIsAllSongsAdded) {
                    layoutManager.scrollToPositionWithOffset(
                            mAbcSearchIndex, MediaConstants.CONST_ZERO);
                } else {
                    layoutManager.scrollToPositionWithOffset(
                            mAbcSearchIndex - MediaConstants.CONST_ONE, MediaConstants.CONST_ZERO);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "layoutManager is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaBrowseListFragment onTextChange layoutManager");
            }
            if (mBrowseListAdapter != null) {
                mBrowseListAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
            }
            mAbcSearchIndex = MediaConstants.INVALID_POSITION;
        }
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setBankScrollVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (getParentFragment() instanceof MediaBrowseMultiPaneHorizontalFragment) {
            MediaBrowseMultiPaneHorizontalFragment mediaMultipaneFragment = (MediaBrowseMultiPaneHorizontalFragment)
                    getParentFragment();
            if (mediaMultipaneFragment != null) {
                mediaMultipaneFragment.showHideBankScroll(visibility);
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     */
    public void setTabVisibility() {
        TraceLog.entryLog();
        mMediaBrowseViewListener = (IMediaBrowseView) getParentFragment();
        if (mMediaBrowseViewListener != null) {
            mActiveBrowseCategoryInfo
                    = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
            if (mActiveBrowseCategoryInfo != null && getActivity() != null) {
                if (mActiveBrowseCategoryInfo.getBrowseLevel() > MediaConstants.CONST_ONE) {
                    MediaFragment mediaFragment = (MediaFragment) getActivity()
                            .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                    if (mediaFragment.getCurrentTabIndex() == MediaConstants.TabIndex.BROWSE) {
                        mediaFragment.showHideMediaTab(MediaConstants.CONST_FALSE);
                    }
                } else {
                    MediaFragment mediaFragment = (MediaFragment) getActivity()
                            .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                    mediaFragment.showHideMediaTab(MediaConstants.CONST_TRUE);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mActiveBrowseCategoryInfo or getActivity() is null "
                        + mAbcSearchIndex);
            }

        } else if (!mScreenDensityTpop && getActivity() != null) {
            MediaFragment mediaFragment = (MediaFragment) getActivity()
                    .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
            mediaFragment.showHideMediaTab(MediaConstants.CONST_FALSE);
        } else {
            TraceLog.log(Log.INFO, TAG, "setTabVisibility Invalid screen density or getActivity() is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to display dd popup and play CONF tone 2
     */
    private void showVehicleMotionContent() {
        TraceLog.entryLog();
        mMediaBrowseListPresenter.playConfirmationTone(Constants.ConfirmationToneTypes
                .CONFIRMATION_TONE_2);
        showDdPopup(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show and hide scroll bar based on list count.
     * @param listCount : list size.
     */
    private void showHideScrollBar(int listCount) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "ShowHideScrollBar listCount : " + listCount);
        if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
            if (listCount > MediaConstants.CONST_FOUR) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_WITH_SCRL_BR);
                mScrollContainerLayout.setVisibility(View.VISIBLE);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_WITHOUT_SCRL_BR);
                mScrollContainerLayout.setVisibility(View.GONE);
            }
        } else if (mScreenDensityTpop) {
            if (listCount > MediaConstants.CONST_SIX) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_WITH_SCRL_BR);
                mScrollContainerLayout.setVisibility(View.VISIBLE);
                mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_WITHOUT_SCRL_BR);
                mScrollContainerLayout.setVisibility(View.VISIBLE);
                mFrameLayoutScrollBar.setVisibility(View.GONE);
            }
        } else {
            mScrollContainerLayout.setVisibility(View.VISIBLE);
            if (listCount > MediaConstants.CONST_FOUR) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_WITH_SCRL_BR);
                mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_WITHOUT_SCRL_BR);
                mFrameLayoutScrollBar.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to activate ABC jump mode and get corrected stepSize .
     * @param stepSize : step size.
     * @return int : corrected step size
     */
    private int getAbcJumpModeAppliedStepSize(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                "stepSize_in: " + stepSize);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                "hiddenAbcMode: " + mHiddenAbcJumpMode);
        if (!mHiddenAbcJumpMode) {
            if (mKnobRotateCheckTimer == null) {
                mKnobRotateCheckTimer = new Timer();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                        "timer started");
                mKnobRotateCheckTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        mKnobSkipCount = 0;
                        mKnobRotateCheckTimer = null;
                    }
                }, KNOB_CHECK_TIMER);
            }
            mKnobSkipCount += stepSize;
            if (mKnobSkipCount >= KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC) {
                mHiddenAbcJumpMode = true;
                mAbcSectionIndexList = mMediaBrowseListPresenter.getAvailableAbcChars();
                if (mAbcSectionIndexList != null && !mAbcSectionIndexList.isEmpty()) {
                    int index = mAbcSectionIndexList.size() - 1;
                    AbcSectionIndex lastItem = mAbcSectionIndexList.get(index);
                    if (mCurrentDeviceType == Constants.DeviceType.IPOD
                            || mCurrentSourceType == Constants.SourceType.CP_PROJECTION) {
                        removeNumericAndSpecialCharacters(lastItem, MediaConstants.IPOD_NUMERIC_JUMP_KEY);
                    }
                    if (mCurrentDeviceType == Constants.DeviceType.MTP) {
                        removeNumericAndSpecialCharacters(lastItem, MediaConstants.MTP_NUMERIC_JUMP_KEY);
                        index = mAbcSectionIndexList.size() - 1;
                        if (index != MediaConstants.INVALID_POSITION) {
                            lastItem = mAbcSectionIndexList.get(index);
                            removeNumericAndSpecialCharacters(lastItem, MediaConstants.MTP_SPECIAL_CHAR_JUMP_KEY);
                        }
                    }
                }
                stepSize = mKnobSkipCount - KNOBCOUNT_THRESHOLD_TO_HIDDENABCJUMP_PER_SEC;
            }
        }
        TraceLog.log(Log.INFO, TAG, " mHiddenAbcJumpMode" + mHiddenAbcJumpMode);
        if (mHiddenAbcJumpMode) {
            if (mAbcJumpModeActiveTimer != null) {
                mAbcJumpModeActiveTimer.cancel();
            }
            mAbcJumpModeActiveTimer = new Timer();
            mAbcJumpModeActiveTimer.schedule(new TimerTask() {
                @Override
                public void run() {
                    if (mBrowseListRecyclerView != null && isAdded()) {
                        mBrowseListRecyclerView.removeCallbacks(mCancelAbcJumpRunnable);
                        mBrowseListRecyclerView.post(mCancelAbcJumpRunnable);
                    }
                    mHiddenAbcJumpMode = false;
                    mAbcJumpModeActiveTimer = null;
                    mNextAbcListItemIndex = MediaConstants.ITEM_INVALID;
                    if (mLetterPopupHandler != null) {
                        mLetterPopupHandler.post(() -> hideLetterPopup(true));
                    }
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                           "letterPopup text reset");
                }
            }, ABC_MODE_DEACTIVE_TIMER);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                "stepSize_out: " + stepSize);
        TraceLog.exitLog();
        return stepSize;
    }

    /**
     * @brief Method to sort ABC jump source index.
     * @param lastItem : last item
     * @param matcherString : matching string to compare.
     */
    private void removeNumericAndSpecialCharacters(AbcSectionIndex lastItem, String matcherString) {
        TraceLog.entryLog();
        if (lastItem != null && !TextUtils.isEmpty(lastItem.getCharacter())
                && matcherString.equals(lastItem.getCharacter()) && mAbcSectionIndexList != null) {
            mAbcSectionIndexList.remove(lastItem);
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
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                "prevCurPos: " + prevCursorPosition);
        int nextCursorPosition;
        if (mHiddenAbcJumpMode) {
            nextCursorPosition = getNextAbcModeCursorPosition(prevCursorPosition);
        } else {
            nextCursorPosition = prevCursorPosition + mCurrentStepSize;
            boolean isSearchListItem = isSearchCategoryList();
            if (mCurrentStepSize == MediaConstants.CONST_ONE) {
                if (nextCursorPosition >= mArrayList.size()) {
                    if (!isSearchListItem) {
                        nextCursorPosition = mArrayList.size() - MediaConstants.CONST_ONE;
                    } else {
                        nextCursorPosition = mArrayList.size();
                    }
                }
            } else if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                if (nextCursorPosition < MediaConstants.CONST_ZERO) {
                    nextCursorPosition = MediaConstants.CONST_ZERO;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid step size");
            }
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                "nextCurPos: " + nextCursorPosition);
        TraceLog.exitLog();
        return nextCursorPosition;
    }

    /**
     * @brief Method to get next cursor position based on ABC jump mode active state .
     * @param prevCursorPosition : previous cursor position
     * @return int : next cursor position
     */
    private int getNextAbcModeCursorPosition(int prevCursorPosition) {
        TraceLog.entryLog();
        int nextCursorPosition = prevCursorPosition;
        if (mAbcSectionIndexList != null) {
            if (mCurrentStepSize == MediaConstants.CONST_ONE) {
                if (mNextAbcListItemIndex != MediaConstants.INVALID_POSITION) {
                    mNextAbcListItemIndex++;
                } else {
                    for (int i = 0; i < mAbcSectionIndexList.size(); i++) {
                        if (mAbcSectionIndexList.get(i).getIndex() > prevCursorPosition) {
                            mNextAbcListItemIndex = i;
                            break;
                        }
                    }
                }
            } else if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                if (mNextAbcListItemIndex != MediaConstants.INVALID_POSITION) {
                    if (mNextAbcListItemIndex >= INDEX_ZERO) {
                        mNextAbcListItemIndex--;
                    }
                } else {
                    for (int i = mAbcSectionIndexList.size() - 1; i >= 0; i--) {
                        if (mAbcSectionIndexList.get(i).getIndex() < prevCursorPosition) {
                            mNextAbcListItemIndex = i;
                            break;
                        }
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid step size");
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                    "mNextAbcListItemIndex: " + mNextAbcListItemIndex);
            if (mNextAbcListItemIndex > MediaConstants.INVALID_POSITION
                    && mNextAbcListItemIndex < mAbcSectionIndexList.size()
                    && isAlphabet(mAbcSectionIndexList.get(mNextAbcListItemIndex).getCharacter())) {
                nextCursorPosition = mAbcSectionIndexList.get(mNextAbcListItemIndex).getIndex()
                        - MediaConstants.CONST_ONE;
                String letterPopupText = mAbcSectionIndexList.get(mNextAbcListItemIndex).getCharacter();
                onTextChange(letterPopupText);
                showLetterPopup(letterPopupText);
                mIsScrollToContinue = false;
            } else {
                TraceLog.log(Log.INFO, TAG, "getNextAbcModeCursorPosition");
                mIsScrollToContinue = true;
                nextCursorPosition = prevCursorPosition + mCurrentStepSize;
                if (mCurrentStepSize >= MediaConstants.CONST_ONE) {
                    if (nextCursorPosition >= mArrayList.size()) {
                        nextCursorPosition = mArrayList.size() - MediaConstants.CONST_ONE;
                    }
                } else if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                    if (nextCursorPosition < MediaConstants.CONST_ZERO) {
                        nextCursorPosition = MediaConstants.CONST_ZERO;
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid step size");
                }
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                    "mAbcSectionIndexList is null: ");
        }
        TraceLog.exitLog();
        return nextCursorPosition;
    }

    /**
     * @brief Method to check that whether abc jump feature is available or not
     * @return boolean : true or false
     */
    private boolean isAbcJumpAvailable() {
        TraceLog.entryLog();
        boolean isAbcJumpAvailable = false;
        BrowseCategoryInfo activeBrowseCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeBrowseCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }
        int activeCategory = 0;
        if (activeBrowseCategoryInfo != null) {
            activeCategory = activeBrowseCategoryInfo.getBrowseContext().getCategoryType();
        }
        String allSongs = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_browse_list_all_songs);
        SourceStateInfo sourceStateInfo = mMediaBrowseListPresenter.getCurrentSourceState();
        int currentSource = sourceStateInfo.getSourceType();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                "currentSource" + currentSource);

        if (currentSource != Constants.SourceType.BTA
                && activeBrowseCategoryInfo != null) {
            if (activeCategory == Constants.BrowseCategory.BROWSE_PLAYLIST
                    || (activeCategory == Constants.BrowseCategory.BROWSE_FOLDER_SONG
                    && activeBrowseCategoryInfo.getBrowseTitle().equals(allSongs))
                    || (activeCategory == Constants.BrowseCategory.BROWSE_SONGS
                    && activeBrowseCategoryInfo.getBrowseLevel() > MediaConstants.CONST_ONE
                    && mMediaBrowseViewListener.getParentBrowseCategoryType() != Constants.BrowseCategory.BROWSE_GENRE)
                    || (activeBrowseCategoryInfo.getBrowseContext().getListType()
                    == Constants.BrowseListType.BROWSE_SEARCH)) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDDEN_ABC_JUMP_STATUS,
                        "abcJumpNotAvailable" + activeCategory);
            } else {
                isAbcJumpAvailable = true;
            }
        }
        TraceLog.exitLog();
        return isAbcJumpAvailable;
    }

    /**
     * @brief Method to check that the given string contains only letters
     * @param sectionName : section name
     * @return boolean : true/false
     */
    private boolean isAlphabet(String sectionName) {
        TraceLog.entryLog();
        boolean isAlpha = false;
        if (sectionName != null && !TextUtils.isEmpty(sectionName)) {
            isAlpha = true;
            char[] sectionNameArray = sectionName.toCharArray();
            for (char sectionNameChar : sectionNameArray) {
                if (!Character.isLetter(sectionNameChar)) {
                    isAlpha = false;
                    break;
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, "isAlphabet" + isAlpha);
        TraceLog.exitLog();
        return isAlpha;
    }

    /**
     * @brief Method to display letter pop-up
     * @param letterPopupText : letter pop-up text
     */
    private void showLetterPopup(String letterPopupText) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_SHOW_LTR_POPUP,
                "showLetterPopup" + letterPopupText);
        TraceLog.log(Log.INFO, TAG, " letterPopupText" + letterPopupText);
        if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
            if (mScroll != null) {
                mScroll.updateLetterPopUp(letterPopupText);
            }
        } else {
            if (mListPageScrollerFragment != null) {
                mBrowseListRecyclerView.removeCallbacks(mCancelAbcJumpRunnable);
                mBrowseListRecyclerView.updateLetterPopup(letterPopupText);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide letter pop-up
     * @param isFastScrollFinished : letter pop-up text
     */
    private void hideLetterPopup(boolean isFastScrollFinished) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "hideLetterPopup isFastScrollFinished" + isFastScrollFinished);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_HIDE_LTR_POPUP, isFastScrollFinished);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
            if (mListPageScrollerFragment != null) {
                mBrowseListRecyclerView.notifyExternalFastScrollFinished(isFastScrollFinished);
            } else {
                TraceLog.log(Log.INFO, TAG, "hideLetterPopup not applicable ");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update letter pop-up visibility
     * @param visibility : letter pop-up visibility
     */
    private void updateLetterPopupVisibility(boolean visibility) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS,
                "visibility:" + visibility);
        TraceLog.log(Log.INFO, TAG, "updateLetterPopupVisibility: " + visibility);
        if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
            if (mScroll != null) {
                mScroll.enableLetterPopup(visibility);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS,
                        "mScroll is null, visibility not set");
                TraceLog.log(Log.INFO, TAG, "mScroll is null, visibility not set");
            }
        } else {
            if (mBrowseListRecyclerView != null) {
                mBrowseListRecyclerView.setLetterPopupEnabled(visibility);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_LETTER_POP_UP_STATUS,
                        "mBrowseListRecyclerView is null, visibility not set");
                TraceLog.log(Log.INFO, TAG, "mBrowseListRecyclerView is null, visibility not set");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the position of recycler view.
     * @param visibilty : visibilty of common title layout.
     */
    private void adjustRecyclerViewPosition(boolean visibilty) {
        TraceLog.entryLog();
        if (mScreenDensityEpf || mScreenDensityTpo) {
            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams)
                    mRecyclerWidthLayoutGuide.getLayoutParams();
            if (visibilty) {
                if (mScreenDensityEpf) {
                    params.guidePercent = MediaConstants.RECYCLER_VIEW_HORIZONTAL_BIAS_WITH_COMMON_LAYOUT;
                } else {
                    params.guidePercent = MediaConstants.RECYCLER_VIEW_HORIZONTAL_BIAS_WITHO_COMMON_LAYOUT_TPOL;
                }
            } else {
                if (mScreenDensityEpf) {
                    params.guidePercent = MediaConstants.RECYCLER_VIEW_HORIZONTAL_BIAS_WITHOUT_COMMON_LAYOUT;
                } else {
                    params.guidePercent = MediaConstants.RECYCLER_VIEW_HORIZONTAL_BIAS_WITHOUT_COMMON_LAYOUT_TPOL;
                }
            }
            mRecyclerWidthLayoutGuide.setLayoutParams(params);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "registerGlobalLayoutListener"  + mIsGlobalListenerRegistered);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_RGR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mOnGlobalLayoutListener != null && mBrowseListRecyclerView != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mBrowseListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MdBrwLstregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globallayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "unregisterGlobalLayoutListener");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_UN_RGR_GBL_LAYOUT_LSNR);
        if (mOnGlobalLayoutListener != null && mBrowseListRecyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_UN_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_UN_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mBrowseListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MdBrwLstr:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief AsyncTask class to handle list loading
     */
    private class LoadListItemsAsyncTask extends AsyncTask<BrowseList, Integer, Void> {
        /**
         * Variable to check to hide progressbar
         */
        private boolean mCanHideProgress;
        /**
         * Variable to save search keyword
         */
        private String mSearchKeyword;
        /**
         * Variable to save category type
         */
        private int mCategoryType;
        /**
         * Variable to save selected id
         */
        private String mSelectedId;
        /**
         * Variable to save selected item name
         */
        private String mSelectedItemName;
        /**
         * Variable to store the temp BrowseListItem list when each time list is given from service.
         */
        private List<BrowseListItem> mListItems;

        /**
         * @brief Method to perform all actions to be performed before list loading
         */
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mListItems = new ArrayList<>();
        }

        /**
         * @brief Method to perform list loading operation in background
         * @param list : browse list
         */
        @Override
        protected Void doInBackground(BrowseList... list) {
            if (!isCancelled()) {
                mCanHideProgress = true;
                BrowseList browseData = list[0];
                mSearchKeyword = mFinalSearchString;
                if (browseData != null) {
                    List<BrowseItem> browseItems = browseData.getBrowseItemList();
                    TraceLog.log(Log.INFO, TAG, "list type : " + browseData.getListType());
                    TraceLog.log(Log.INFO, TAG, "browse type: " + browseData.getCategoryType());
                    TraceLog.log(Log.INFO, TAG, "browseItems size: " + browseItems.size());
                    mLogUtility.info(MediaHmiLogIds
                                    .MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CAT_LIST_ITMS_TYPE_BROWSE_TYPE_ITM_SIZE,
                            new Integer[]{browseData.getListType(), browseData.getCategoryType(),
                                    browseData.getCategoryType(), mArrayList.size(), browseItems.size()});
                    //CACDF-13431
                    if (browseItems != null
                            && browseData.getCategoryType() == Constants.BrowseCategory.BROWSE_ALBUM
                            && browseItems.size() == MediaConstants.CONST_ALBUM_LEN_FOR_NAV_SONGS
                            && browseData.getListType() != Constants.BrowseListType.BROWSE_SEARCH
                            && browseItems.get(MediaConstants.INDEX_ZERO).getItemType()
                            != Constants.BrowseCategory.BROWSE_SONGS) {
                        mListItems.clear();
                        BrowseItem albumBrowseListItem = browseData.getBrowseItemList().get(0);

                        if (albumBrowseListItem != null) {
                            TraceLog.log(Log.INFO, TAG, "BrowseItem for album (size = 1) "
                                    + " selectID = " + albumBrowseListItem.getId()
                                    + " selectedName = " + albumBrowseListItem.getItemName());
                            if ((mCurrentSourceType != Constants.SourceType.BTA && mArrayList.size()
                                    == MediaConstants.CONST_ONE)
                                    || (mCurrentSourceType == Constants.SourceType.BTA && mArrayList.isEmpty())) {
                                mCanHideProgress = false;
                                String selectedItemId = albumBrowseListItem.getId();
                                mCategoryType = browseData.getCategoryType();
                                mSelectedId = selectedItemId;
                                mSelectedItemName = albumBrowseListItem.getItemName();
                                publishProgress(MediaConstants.BrowseProgressEvents.NEXT_LEVEL);
                            }
                        } else {
                            TraceLog.log(Log.WARN, TAG, "BrowseItem for album category is null!");
                        }

                    } else if (browseItems != null && browseItems.size() > MediaConstants.CONST_ZERO) {
                        mListItems.clear();
                        boolean isTrackNumbered = isTrackListNumberingNeeded();
                        int trackNum = mTempStartIndex;
                        String listItemString = getResourceString(hmi.common.resources.R.string
                                .media_textview_unknown_metadata);
                        for (BrowseItem item : browseItems) {
                            BrowseListItem browseListItems = new BrowseListItem();
                            browseListItems.setListItemId(String.valueOf(item.getId()));
                            String browseItemName = getBrowseItemName(item.getItemName(), listItemString);
                            if (isTrackNumbered) {
                                String updatedTrackName = String.format(Locale.ENGLISH,
                                        TRACK_LIST_NUMBER_INFO_FORMAT, trackNum + 1,
                                        ". " + MediaUtils.unicodeWrap(browseItemName));
                                browseListItems.setListItemName(updatedTrackName);
                            } else {
                                browseListItems.setListItemName(MediaUtils.unicodeWrap(browseItemName));
                            }
                            browseListItems.setListItemNextLevelIcon(
                                    hasNextLevel(browseData.getCategoryType(), item.getItemType()));
                            browseListItems.setItemType(item.getItemType());
                            browseListItems.setItemState(MediaConstants.BrowseListItemState.ENABLED);
                            mListItems.add(browseListItems);
                            trackNum++;
                        }

                        TraceLog.log(Log.INFO, TAG, "mListItems size : " + mListItems.size());
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CAT_LIST_ITMS_SIZE,
                                mListItems.size());
                        switch (mCurrentSourceType) {
                            case Constants.SourceType.BTA:
                                if (!mIsListCallBackBlocked) {
                                    publishProgress(MediaConstants.BrowseProgressEvents.HIDE_LOADING);
                                    updateBtaBrowseListWithoutSize(mListItems);
                                    publishProgress(MediaConstants.BrowseProgressEvents.UPDATE_ADAPTER);
                                } else {
                                    mArrayList.clear();
                                    mListItems.clear();
                                }
                                break;
                            case Constants.SourceType.USB1:
                            case Constants.SourceType.USB2:
                            case Constants.SourceType.CP_PROJECTION:
                                if ((mCurrentDeviceType == Constants.DeviceType.IPOD
                                        || mCurrentSourceType == Constants.SourceType.CP_PROJECTION)
                                        && browseData.getListType() == Constants.BrowseListType.BROWSE_SEARCH) {
                                    publishProgress(MediaConstants.BrowseProgressEvents.HIDE_LOADING);
                                    if (mArrayList.size() == MediaConstants.SIZE_ZERO) {
                                        updateIpodBrowseListWithoutSize(mListItems);
                                        publishProgress(MediaConstants.BrowseProgressEvents.UPDATE_ADAPTER);
                                    }
                                } else {
                                    //CACDF-10205
                                    if (mCurrentDeviceType == Constants.DeviceType.MTP) {
                                        publishProgress(MediaConstants.BrowseProgressEvents.HIDE_LOADING);
                                    }
                                    TraceLog.log(Log.INFO, TAG, "mTempStartIndex " + mTempStartIndex
                                            + " mListItems " + mListItems.size()
                                            + " mArrayList " + mArrayList.size()
                                            + " mSearchKeyword " + mSearchKeyword);
                                    updateUsbBrowseList(mListItems, mTempStartIndex);
                                    if (isAllSongsAdded(mTotalListSize,
                                            browseItems.get(MediaConstants.CONST_ZERO))) {
                                        BrowseListItem allSongsItems = new BrowseListItem();
                                        allSongsItems.setListItemId(
                                                String.valueOf(MediaConstants.ITEM_INVALID));
                                        allSongsItems.setListItemName(MediaUtils.getStringResource(
                                                mContext, hmi.common.resources.R.string
                                                        .media_textview_browse_list_all_songs));
                                        allSongsItems.setListItemNextLevelIcon(
                                                MediaConstants.CONST_TRUE);
                                        allSongsItems.setItemState(MediaConstants.BrowseListItemState.ENABLED);
                                        allSongsItems.setIsAllSong(true);
                                        mArrayList.add(MediaConstants.CONST_ZERO, allSongsItems);
                                        mIsAllSongsAdded = true;
                                    } else {
                                        mIsAllSongsAdded = false;
                                    }
                                    publishProgress(MediaConstants.BrowseProgressEvents.UPDATE_ADAPTER);
                                }
                                break;
                            default:
                                mLogUtility.info(MediaHmiLogIds
                                        .MEDIA_HMI_BROWSE_LIST_FRAG_ON_NOTIFY_CAT_LIST_ITMS_BROWSE_NOT_HANDLED);
                                break;
                        }
                    } else {
                        publishProgress(MediaConstants.BrowseProgressEvents.LIST_ERROR);
                    }
                } else {
                    publishProgress(MediaConstants.BrowseProgressEvents.LIST_ERROR);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "AsyncTask is cancelled");
            }
            return null;
        }

        /**
         * @brief Method to update UI based on progress update
         */
        @Override
        protected void onProgressUpdate(Integer... values) {
            super.onProgressUpdate(values);
            if (!isCancelled()) {
                int progress = values[0];
                TraceLog.log(Log.INFO, TAG, "progress " + progress + " mAbcSearchIndex " + mAbcSearchIndex);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_PROGRESS_UPDATE, progress);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_ON_PROGRESS_UPDATE_ABC_INDEX,
                        mAbcSearchIndex);
                if (mCanHideProgress && mAbcSearchIndex == MediaConstants.INVALID_POSITION) {
                    updateProgressBarVisibility(MediaConstants.CONST_FALSE);
                }
                switch (progress) {
                    case MediaConstants.BrowseProgressEvents.HIDE_LOADING:
                        progressUpdateHideLoading();
                        break;
                    case MediaConstants.BrowseProgressEvents.LIST_ERROR:
                        updateBrowsingListError();
                        stopGetBrowseListThread();
                        notifyGetBrowseListThread();
                        break;
                    case MediaConstants.BrowseProgressEvents.UPDATE_ADAPTER:
                        updateBrowseListAdapter(mSearchKeyword);
                        progressUpdateAdapter();
                        break;
                    case MediaConstants.BrowseProgressEvents.NEXT_LEVEL:
                        setNextLevelBrowseWithoutBackTrack(mCategoryType, mSelectedId,
                                mSelectedItemName, Constants.INDEX_ZERO);
                        break;
                    default:
                        break;
                }
            }
        }

        /**
         * @brief Async task method onPostExecute.
         */
        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            if (!isCancelled()) {
                if (isIdevicePlaying()) {
                    mTotalArraySize = mTotalArraySize + mListItems.size();
                    if (mTotalArraySize == mTotalListSize
                            && mTotalListSize != Constants.INDEX_ZERO && isAbcJumpAvailable()) {
                        mAbcJumpHandler.removeCallbacks(mAbcJumpRunnable);
                        //Delay added for getting the final abc jump array from service.
                        mAbcJumpHandler.postDelayed(mAbcJumpRunnable, MediaConstants.KEYPAD_TIMER_DELAY);
                    } else {
                        mLinearLayoutAbcJump.setVisibility(View.GONE);
                        if (mAbcSearchParentLayout != null) {
                            mAbcSearchParentLayout.setVisibility(View.GONE);
                        }
                    }
                }
            }
        }

        /**
         * @brief Method for hide loading during progress update
         */
        private void progressUpdateHideLoading() {
            if (mAbcSearchIndex == MediaConstants.INVALID_POSITION) {
                mProgressBar.setVisibility(View.GONE);
                if (mScreenDensityEpf || mScreenDensityTpo) {
                    ((HorizontalDotedProgressBar) mProgressBar).stopAnimation();
                }
                mTextViewPleaseWait.setVisibility(View.GONE);
            }
        }

        /**
         * @brief Method for update adapter during progress update
         */
        private void progressUpdateAdapter() {
            if (mCurrentSourceType != Constants.SourceType.BTA) {
                notifyGetBrowseListThread();
            }
            if (mCurrentSourceType == Constants.SourceType.BTA
                    && TextUtils.isEmpty(mSearchKeyword)) {
                mLinearLayoutBrowseSearch.setVisibility(View.VISIBLE);
            }
        }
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
            itemCount = Math.min(BROWSE_LIST_ITEM_GET_COUNT_IPOD, Math.abs(size - index));
        } else {
            itemCount = Math.min(BROWSE_LIST_ITEM_GET_COUNT, Math.abs(size - index));
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_ITM_CNT,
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
        int deviceType = mMediaBrowseListPresenter.getConnectedDeviceType(mCurrentSourceType);
        if (deviceType == Constants.DeviceType.IPOD
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP) {
            status = true;
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_IS_IDEVICE,
                "isIdevicePlaying status: " + status + "deviceType" + deviceType);
        return status;
    }

    /**
     * @brief Method for update adapter during progress update
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.log(Log.INFO, TAG, "Received back btn callback at MediaBrowseListFragment");
        TraceLog.log(Log.INFO, TAG, "isSearchCategoryList -->" + isSearchCategoryList());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_BK_BTN_CLICKED);
        BrowseCategoryInfo activeCategoryInfo = null;
        if (mMediaBrowseViewListener != null) {
            activeCategoryInfo = mMediaBrowseViewListener.getActiveBrowseCategoryInfo();
        }

        if (activeCategoryInfo != null) {
            int activeBrowseLevel = activeCategoryInfo.getBrowseLevel();
            TraceLog.log(Log.INFO, TAG, "activeBrowseLevel -->" + activeBrowseLevel);
            if (activeBrowseLevel > MediaConstants.CONST_ONE) {
                backPressed();
            }

        } else {
            TraceLog.log(Log.WARN, TAG, "activeCategoryInfo is null!");
        }
    }

    /**
     * @brief Method for notifying view is going to foreground.
     */
    @Override
    public void onViewLoaded() {
        TraceLog.entryLog();
        manageHkSubscription();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notifying view is going to background.
     */
    @Override
    public void onViewPaused() {
        TraceLog.entryLog();
        manageHkUnsubscription();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for register in popup life cycle manager
     */
    private void registerPopupLifeCycle() {
        TraceLog.entryLog();
        if (!mIsLifecycleRegistered) {
            PopupLifeCycleManager.getInstance().register(this);
            mIsLifecycleRegistered = Boolean.TRUE;
            TraceLog.log(Log.INFO, TAG, "Registered in PopupLifeCycleManager.");
        } else {
            TraceLog.log(Log.INFO, TAG, "Already Registered in PopupLifeCycleManager.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for unregister in popup life cycle manager
     */
    private void unRegisterPopupLifeCycle() {
        TraceLog.entryLog();
        if (mIsLifecycleRegistered) {
            PopupLifeCycleManager.getInstance().unRegister(this);
            mIsLifecycleRegistered = Boolean.FALSE;
            TraceLog.log(Log.INFO, TAG, "UnRegistered from PopupLifeCycleManager.");
        } else {
            TraceLog.log(Log.INFO, TAG, "Not Registered in PopupLifeCycleManager.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify screen off status.
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "screen off" + isScreenOn);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_SCRN_OFF_STATUS, isScreenOn);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_UNSUBSCRIBED_ON_SCREEN_OFF,
                mIsUnSubscribedOnScreenOff);
        if (isScreenOn) {
            // Enters here when screen is turned ON
            if (mIsUnSubscribedOnScreenOff) {
                manageHkSubscription();
                mIsUnSubscribedOnScreenOff = Boolean.FALSE;
            } else {
                TraceLog.log(Log.INFO, TAG, "Not unSubscribed on screen off");
            }
        } else {
            if (mIsHkRegistered) {
                manageHkUnsubscription();
                mIsUnSubscribedOnScreenOff = Boolean.TRUE;
            } else {
                TraceLog.log(Log.INFO, TAG, "mIsHkRegistered is  " + mIsHkRegistered);
            }
        }
        TraceLog.exitLog();
    }


}
