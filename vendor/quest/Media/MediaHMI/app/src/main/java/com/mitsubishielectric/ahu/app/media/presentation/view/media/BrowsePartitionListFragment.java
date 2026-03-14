/**
 * @file        BrowsePartitionListFragment.java
 * @brief       This file contains the implementation of Browse Partition List fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Anu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.PartitionListItem;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseCategoryInfo;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.BrowsePartitionListPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowsePartitionListPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.PartitionListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief   Implementation for BrowsePartitionListFragment class.
 *          BrowsePartitionListFragment contains the base implementations required for browsing partition list.
 */
public class BrowsePartitionListFragment extends MediaBaseFragment implements IMediaBrowsePartitionListView,
        PartitionListAdapter.IPartitionListItemClickListener, View.OnClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Static final string to store name of BrowsePartitionListFragment class.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Static final int to store delay of cursor movement for tune knob.
     */
    private static final int DELAY_CURSOR_MOVE = 10;
    /**
     * Static final int to store delay for browse enter action
     */
    private static final int BROWSE_ENTER_ACTION_DELAY = 200;
    /**
     * Keeps the parent Media Browse fragment instance.
     */
    private IMediaBrowseView mMediaBrowseViewListener;
    /**
     * TextView to browse title.
     */
    private TextView mTextViewTitle;
    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;
    /**
     * Member for the Recycler view to implement partition list
     */
    private FastScrollRecyclerView mPartitionListRecyclerView;
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * Application Context.
     */
    private Context mContext;
    /**
     * Partition count.
     */
    private int mPartitionCount;
    /**
     * Variable holds the displacement value for scroll bar.
     */
    private int mScrollDisplacement;
    /**
     * Variable to set the last scrolled position when user comes back to the screen
     */
    private int mPreviousScrollPosition = MediaConstants.INDEX_ZERO;
    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;
    /**
     * Layout to display search.
     */
    private RelativeLayout mScrollContainerLayout;
    /**
     * Variable to store object of PartitionListAdapter for data set and an adapter view.
     */
    private PartitionListAdapter mPartitionListAdapter;
    /**
     * Variable to store array of partition list items.
     */
    private List<PartitionListItem> mPartitionListItems  = new ArrayList<>();
    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();
    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;
    /**
     * Variable to store ScrollBarFragment instance.
     */
    private ScrollBarFragment mScroll;
    /**
     * Variable to store IBrowsePartitionListPresenter object.
     */
    private IBrowsePartitionListPresenter mBrowsePartitionListPresenter;
    /**
     * Imageview to go back.
     */
    private ImageView mImageViewBack;
    /**
     * Layout to go back.
     */
    private LinearLayout mLayoutImageViewBack;
    /**
     * LinearLayout to abc jump.
     */
    private LinearLayout mLinearLayoutAbcJump;
    /**
     * Keeps the different types of partitions instance.
     */
    private String[] mPartitionNames = {"A", "B", "C", "D", "E", "F", "G", "H", "I", "J"};
    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store screen resolution for 10.25screen.
     */
    private boolean mScreenDensityTptf = false;
    /**
     * Variable to store screen resolution for 8.4 screen.
     */
    private boolean mScreenDensityEpf = false;
    /**
     * Variable to store screen resolution for 10.1 screen.
     */
    private boolean mScreenDensityTpo = false;

    /**
     * Variable to store screen resolution for 10.1 P screen.
     */
    private boolean mScreenDensityTpop = false;

    /**
     * Variable to store instance of LinearLayoutManager.
     */
    private LinearLayoutManager mLayoutManager;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable to store cursor Move Runnable.
     */
    private Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int cursorPosition = mPartitionListAdapter.getCursorItemPosition();
            int newCursorPosition = cursorPosition + mCurrentStepSize;

            if (mCurrentStepSize == 1) {
                if (newCursorPosition >= mPartitionListItems.size()) {
                    newCursorPosition = mPartitionListItems.size() - 1;
                }
            } else if (mCurrentStepSize == -1) {
                if (newCursorPosition < 0) {
                    newCursorPosition = 0;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "newCursorPosition not modifiedd");
            }
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mPartitionListRecyclerView.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            boolean isHighlightedItemVisible = (newCursorPosition >= firstVisiblePosition
                    && newCursorPosition <= lastVisiblePosition);
            if (!isHighlightedItemVisible) {
                layoutManager.scrollToPosition(newCursorPosition);
            }
            mPartitionListAdapter.setCursorItemPosition(newCursorPosition);
            mPartitionListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        }
    };

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mOnScrollListener;

    /**
     * @brief BrowsePartitionListFragment constructor
     */
    public BrowsePartitionListFragment() {
        mBrowsePartitionListPresenter = new BrowsePartitionListPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                BrowsePartitionListFragment.class.getSimpleName());
        initBaseFragment(mBrowsePartitionListPresenter);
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
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();

        if (MediaUtils.isEightPointFour(mContext)) {
            if (mLayoutImageViewBack != null
                    && mLayoutImageViewBack.getVisibility() == View.VISIBLE) {
                mBrowsePartitionListPresenter.subscribeHkBackBtn();
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from BrowsePartitionListFragment");
            }
        } else  {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }

        registerGlobalLayoutListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mLayoutImageViewBack != null
                    && mLayoutImageViewBack.getVisibility() == View.VISIBLE) {
                mBrowsePartitionListPresenter.unsubscribeHkBackBtn();
                TraceLog.log(Log.INFO, TAG, "UnsubscribeHKBackBtn called from BrowsePartitionListFragment");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }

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
            if (mPreviousScrollPosition > MediaConstants.CONST_ZERO) {
                setLastScrollPosition();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screensize is either seven or TenPointTwoFive");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater : object of LayoutInflater
     * @param container : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mInflatedView = inflater.inflate(R.layout.fragment_browse_partition_list, container, false);
        mContext = mInflatedView.getContext();
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpo = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpop = MediaUtils.isTenPointOneP(mContext);
        mPartitionListRecyclerView = mInflatedView.findViewById(R.id.recycler_view_partition_list);
        mTextViewTitle = mInflatedView.findViewById(R.id.browse_item_title);
        mImageViewBack = mInflatedView.findViewById(R.id.img_back_button);
        mLayoutImageViewBack = mInflatedView.findViewById(R.id.layout_media_browse_common_title_back_button);
        mScrollContainerLayout = mInflatedView.findViewById(R.id.browse_list_scroll_view_container_layout);
        View frameLayout = mInflatedView.findViewById(R.id.fragment_browse_common_title_layout);
        mLinearLayoutAbcJump = mInflatedView.findViewById(R.id.linear_layout_abc_jump);
        if (frameLayout != null) {
            // Hiding browse title bar for 10.24 screen
            if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo) {
                frameLayout.setVisibility(View.GONE);
            } else {
                frameLayout.setVisibility(View.VISIBLE);
            }
        }
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof IMediaBrowseView) {
            mMediaBrowseViewListener = (IMediaBrowseView) parentFragment;
        }
        mTextViewTitle.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_browse_category_folder));
        mLayoutImageViewBack.setOnClickListener(this);

        if (mScreenDensityTpop) {
            mLinearLayoutAbcJump.setVisibility(View.GONE);
        }

        if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mScroll.setScrollbarVisibility();
            mPartitionListRecyclerView.setFastScrollEnabled(false);
            mPartitionListRecyclerView.setVerticalScrollBarEnabled(false);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }

        mPreviousScrollPosition = mMediaBrowseViewListener.getLastBrowseScrollPosition();
        mLayoutManager = new LinearLayoutManager(getContext());
        mPartitionListRecyclerView.setLayoutManager(mLayoutManager);
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            mPartitionCount = bundle.getInt(MediaConstants.BUNDLE_PARTITION_COUNT);
        }
        if (mPartitionCount > MediaConstants.MAX_PARTITION_COUNT) {
            mPartitionCount = MediaConstants.MAX_PARTITION_COUNT;
        }
        if (mScreenDensityEpf || mScreenDensityTpo) {
            updateScrollControlsVisibility(mPartitionCount, MediaConstants.CONST_FIVE);
        } else if (mScreenDensityTpop) {
            updateScrollControlsVisibility(mPartitionCount, MediaConstants.CONST_SIX);
        } else {
            updateScrollControlsVisibility(mPartitionCount, MediaConstants.CONST_FOUR);
        }

        //Create adapter by passing setting item list
        mPartitionListItems = getPartitionListItems(mPartitionCount);
        mPartitionListAdapter = new PartitionListAdapter(mPartitionListItems, this);
        mPartitionListRecyclerView.setAdapter(mPartitionListAdapter);
        // Inflate the layout for this fragment
        // Vertical ScrollBar initialization.
        mOnGlobalLayoutListener = () -> {
            TraceLog.log(Log.INFO, TAG, "mOnGlobalLayoutListener received");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_ON_GLBL_LAYOUT_LSNR);
            initializeScrollBar();
        };
        registerGlobalLayoutListener();
        mOnScrollListener = new RecyclerView.OnScrollListener() {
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
                if (isAdded() && mPartitionListAdapter != null) {
                    if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
                        mScrollDisplacement = mScroll.onScrollComplete(mPartitionListRecyclerView);
                        mScroll.updateUpDownVisibility(mLayoutManager,
                                mPartitionListAdapter.getItemCount());
                        mMediaBrowseViewListener.setLastBrowseScrollPosition(
                                mLayoutManager.findFirstVisibleItemPosition());
                    } else {
                        mScrollDisplacement = recyclerView.computeVerticalScrollOffset();
                        mListPageScrollerFragment.updateUpDownVisibility(mLayoutManager,
                                mPartitionListAdapter.getItemCount());
                        mMediaBrowseViewListener.setLastBrowseScrollPosition(mScrollDisplacement);
                        if (mPreviousScrollPosition > MediaConstants.CONST_ZERO) {
                            setLastScrollPosition();
                            mPreviousScrollPosition = MediaConstants.CONST_ZERO;
                        }
                    }
                }
                TraceLog.log(Log.INFO, TAG, "mScrollDisplacement:" + mScrollDisplacement);
            }
        };
        mPartitionListRecyclerView.addOnScrollListener(mOnScrollListener);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mPartitionListRecyclerView, false);
        mPartitionListRecyclerView.setOnTouchListener(new View.OnTouchListener() {
            /**
             * @brief Method notifies the touch event of recycler view.
             * @param recyclerView : Object of the recycler view.
             * @param event : object of MotionEvent.
             */
            @Override
            public boolean onTouch(View recyclerView, MotionEvent event) {
                int action = event.getAction();
                if (isAdded() && mPartitionListAdapter != null && action == MotionEvent.ACTION_DOWN
                        && mPartitionListAdapter.getCursorVisibility()) {
                    mPartitionListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                }
                return mBounceViewListener.onTouchView(recyclerView, event);
            }
        });


        if (getActivity() != null) {
            MediaFragment mediaFragment = (MediaFragment) getActivity()
                    .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
            if (mediaFragment != null) {
                if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
                    mediaFragment.showHideMediaTab(MediaConstants.CONST_TRUE);
                    Fragment mediaMultipaneFragment = getParentFragment();
                    if (mediaMultipaneFragment instanceof MediaBrowseMultiPaneHorizontalFragment) {
                        ((MediaBrowseMultiPaneHorizontalFragment) mediaMultipaneFragment).showHideBankScroll(true);
                    }
                } else {
                    mediaFragment.showHideMediaTab(MediaConstants.CONST_FALSE);
                }
            }
        }

        mPartitionListRecyclerView.setPopupBgColor(MediaUtils.getColorResource(getContext(),
                hmi.common.resources.R.color.color_selected));
        mPartitionListRecyclerView.setPopupTextColor(MediaUtils.getColorResource(getContext(),
                hmi.common.resources.R.color.color_base));
        mPartitionListRecyclerView.setThumbColor(MediaUtils.getColorResource(getContext(),
                hmi.common.resources.R.color.color_base));
        mPartitionListRecyclerView.setThumbInactiveColor(MediaUtils.getColorResource(getContext(),
                hmi.common.resources.R.color.color_base));
        mPartitionListRecyclerView.setTrackColor(MediaUtils.getColorResource(getContext(),
                hmi.common.resources.R.color.color_disabled));
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Method handles the partition item click
     * @param position : item position
     */
    @Override
    public void onClickPartitionList(int position, String itemName) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mMediaBrowseViewListener != null) {
                mBrowsePartitionListPresenter.selectRootFolderItem(position);
                BrowseContext browseContext = new BrowseContext();
                browseContext.setCategoryType(Constants.BrowseCategory.BROWSE_FOLDER);
                browseContext.setItemId(String.valueOf(MediaConstants.ITEM_INVALID));
                browseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
                BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(browseContext);
                browseCategoryInfo.setBrowseTitle(itemName);
                mMediaBrowseViewListener.selectCategory(browseCategoryInfo,
                        Constants.BrowsingType.FORWARD_BROWSING);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "BrowsePartitionListFragment onClickPartitionList mMediaBrowseViewListener");
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "onClickPartitionList Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_ON_CLICK_SETTING_LIST,
                    mScrollDisplacement);
        }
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
                mPartitionListRecyclerView.stopScroll();
                mPartitionListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
            } else {
                if (mLayoutManager.findLastVisibleItemPosition()
                        - mLayoutManager.findFirstVisibleItemPosition()
                        == mPartitionListRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mPartitionListRecyclerView.smoothScrollToPosition(position);
                } else {
                    mPartitionListRecyclerView.scrollToPosition(position);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onScrollDone Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob enter press.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        if (isAdded() && mPartitionListRecyclerView.getLayoutManager() != null
                && mPartitionListAdapter != null
                && mPartitionListRecyclerView.getVisibility() == View.VISIBLE) {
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
        if (isAdded() && mPartitionListRecyclerView.getLayoutManager() != null
                && mPartitionListAdapter != null
                && mPartitionListRecyclerView.getVisibility() == View.VISIBLE) {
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
        if (isAdded() && mPartitionListRecyclerView.getLayoutManager() != null
                && mPartitionListAdapter != null
                && mPartitionListRecyclerView.getVisibility() == View.VISIBLE) {
            cursorMoveDownList(stepSize);
        }
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mPartitionListRecyclerView != null) {
            if (mOnScrollListener != null) {
                mPartitionListRecyclerView.removeOnScrollListener(mOnScrollListener);
            }
        }
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
    }

    /**
     * @brief Method to set last scroll position
     */
    public void setLastScrollPosition() {
        TraceLog.entryLog();
        if (isAdded()) {
            int lastScrollPosition = mPreviousScrollPosition;
            TraceLog.log(Log.INFO, TAG, "lastScrollPosition:" + lastScrollPosition);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_SET_LAST_SCROLL_POS,
                    lastScrollPosition);
            mPreviousScrollPosition = MediaConstants.CONST_ZERO;
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                mPartitionListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, lastScrollPosition);
            } else {
                mPartitionListRecyclerView.scrollToPosition(lastScrollPosition);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setLastScrollPosition Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_SET_LAST_SCROLL_POS,
                    mScrollDisplacement);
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
     * @brief Method call when tune knob enter is pressed
     */
    public void enterBrowse() {
        TraceLog.entryLog();
        int cursorPosition = mPartitionListAdapter.getCursorItemPosition();
        boolean isCursorVisible = mPartitionListAdapter.getCursorVisibility();
        RecyclerView.ViewHolder viewHolder = mPartitionListRecyclerView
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
     * @brief Method call when tune knob scroll to Left
     * @param stepSize : Rotated step size of tune knob.
     */
    public void cursorMoveUpList(int stepSize) {
        TraceLog.entryLog();
        LinearLayoutManager layoutManager = (LinearLayoutManager)
                mPartitionListRecyclerView.getLayoutManager();
        int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);

        if (!mPartitionListAdapter.getCursorVisibility()) {
            mPartitionListAdapter.setCursorItemPosition(lastVisiblePosition);
            mPartitionListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        } else {
            for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;
                mCurrentStepSize = -1;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob scroll to Right
     * @param stepSize : Rotated step size of tune knob.
     */
    public void cursorMoveDownList(int stepSize) {
        TraceLog.entryLog();
        LinearLayoutManager layoutManager = (LinearLayoutManager)
                mPartitionListRecyclerView.getLayoutManager();
        int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);

        if (!mPartitionListAdapter.getCursorVisibility()) {
            mPartitionListAdapter.setCursorItemPosition(firstVisiblePosition);
            mPartitionListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        } else {
            for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;
                mCurrentStepSize = 1;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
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
        if (viewId == R.id.layout_media_browse_common_title_back_button) {
            mMediaBrowseViewListener.backPressedFromPartitionList();
        } else {
            TraceLog.log(Log.INFO, TAG, "invalid id");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to update the resources and adapter of Views.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mPartitionListAdapter != null) {
            mPartitionListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to update the scroll bar visibility based on the current list length.
     * @param partitionCount : number of partitions.
     * @param  minCount : minimum count to display scroll bar.
     */
    private void updateScrollControlsVisibility(int partitionCount, int minCount) {
        if (partitionCount > minCount) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_WITH_SCRL_BR);
            mScrollContainerLayout.setVisibility(View.VISIBLE);
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_WITHOUT_SCRL_BR);
            mScrollContainerLayout.setVisibility(View.GONE);
        }
    }

    /**
     * @brief Method to get list of items in the partition list
     * @param partitionCount : number of partitions
     * @return List : Array of type PartitionListItem
     */
    private List<PartitionListItem> getPartitionListItems(int partitionCount) {
        TraceLog.entryLog();
        List<PartitionListItem> partitionItemList = null;
        if (isAdded()) {
            partitionItemList = getAvailablePartitionList(partitionCount);
            if (!partitionItemList.isEmpty()) {
                for (PartitionListItem item : partitionItemList) {
                    item.setListItemName(getResourceString(hmi.common.resources.R.string
                            .media_textview_browse_category_folder) + MediaConstants.EMPTY_SPACE_STRING
                            + mPartitionNames[item.getListItemId()]);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "getPartitionListItems Fragment is not added to activity");
        }
        TraceLog.exitLog();
        return partitionItemList;
    }

    /**
     * @brief Method to get available partition list
     * @param partitionCount : number of partitions
     * @return List : Array of type PartitionListItem
     */
    private List<PartitionListItem> getAvailablePartitionList(int partitionCount) {
        TraceLog.entryLog();
        List<PartitionListItem> partitionListItems = new ArrayList<>();
        for (int index = 0; index < partitionCount; index++) {
            partitionListItems.add(new PartitionListItem(index));
        }
        TraceLog.exitLog();
        return partitionListItems;
    }

    /**
     * @brief  Method to get the string id.
     * @param  stringId : string id.
     * @return String : resource name.
     */
    @NonNull
    private String getResourceString(int stringId) {
        TraceLog.entryLog();
        String text = MediaUtils.getStringResource(mContext, stringId);
        TraceLog.exitLog();
        return text;
    }

    /**
     * Function to initialize the scroll bar
     */
    private void initializeScrollBar() {
        TraceLog.entryLog();
        if (isAdded() && mPartitionListRecyclerView.getAdapter() != null) {
            if (mScreenDensityEpf || mScreenDensityTpo || mScreenDensityTpop) {
                int initialPosition = mPartitionListRecyclerView.computeVerticalScrollOffset();
                if (mScrollDisplacement > 0) {
                    mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.browse_item_list_height),
                            mScrollDisplacement, mPartitionListRecyclerView);
                } else {
                    mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.browse_item_list_height),
                            initialPosition, mPartitionListRecyclerView);
                    mScrollDisplacement = initialPosition;
                }
            } else {
                mListPageScrollerFragment.initialize(mPartitionListRecyclerView.getHeight());
                int current = mPartitionListRecyclerView.computeVerticalScrollOffset();
                if (mPartitionListRecyclerView.getAdapter() != null) {
                    mScrollDisplacement = current;
                } else {
                    TraceLog.log(Log.INFO, TAG, "adapter is null");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "BrowsePartitionListFragment onCreateView " + "PartitionListRecyclerViewAdapter");
                }
            }
            unRegisterGlobalLayoutListener();
        }
        TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_ON_CREAT_VIEW);
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "registerGlobalLayoutListener" + mIsGlobalListenerRegistered);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_RGR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mOnGlobalLayoutListener != null && mPartitionListRecyclerView != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mPartitionListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrwPar:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globallayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "unregisterGlobalLayoutListener");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_UN_RGR_GBL_LAYOUT_LSNR);
        if (mOnGlobalLayoutListener != null && mPartitionListRecyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_UN_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BRWS_PARTTN_UN_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mPartitionListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrwPar:UnregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify back btn press.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.log(Log.INFO, TAG, "Received back btn callback at BrowsePartitionListFragment");
        mMediaBrowseViewListener.backPressedFromPartitionList();
    }

}