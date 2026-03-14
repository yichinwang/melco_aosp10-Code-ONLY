/**
 * @file        RadioSettingsListFragment.java
 * @brief       This file contains the implementation of the DAB browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.annotation.SuppressLint;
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
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioSettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsListItemClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.SettingsFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.SettingsMultiPaneHorizontalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.RadioSettingListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioSettingsListItemCheckBoxClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for RadioSettingsListFragment class.
 *        It contains the implementations required to fulfill the Radio settings.
 */
@SuppressLint("ValidFragment")
public class RadioSettingsListFragment extends MediaBaseFragment implements ISettingsListItemClickListener,
        IRadioSettingsListItemCheckBoxClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Static final int to store delay of cursor movement for tune knob.
     */
    private static final int DELAY_CURSOR_MOVE = 10;

    /**
     * Static final int to store delay for browse enter action
     */
    private static final int BROWSE_ENTER_ACTION_DELAY = 200;

    /**
     * Member for the Recycler view to implement setting list
     */
    private FastScrollRecyclerView mSettingListRecyclerView;

    /**
     * Variable to store object of RadioSettingListAdapter for data set and an adapter view.
     */
    private RadioSettingListAdapter mSettingsListAdapter;

    /**
     * View is used for to get included layout.
     */
    private View mLayoutTopBar;

    /**
     * Variable to store Radio settings list items
     */
    private List<SettingsListItem> mSettingsItemList = new ArrayList<>();

    /**
     * Variable to store cursor move Handler.
     */
    private final Handler mCursorMoveHandler = new Handler();

    /**
     * Variable to store Highlighter Timeout Handler.
     */
    private final Handler mCursorTimeoutHandler = new Handler();

    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;

    /**
     * Variable to store the object of ISettingsListItemClickListener
     */
    private ISettingsListItemClickListener mSettingsListItemClickListener;

    /**
     * Variable to store IRadioSettingsView instance
     */
    @Nullable
    private IRadioSettingsView mParentListener;

    /**
     * Variable to store status of back button click.
     */
    private boolean mBackButtonStatus;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of ListPageScrollerFragment for scrolling.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to store the object of FrameLayout.
     */
    private FrameLayout mFrameLayoutScrollBar;

    /**
     * Variable to store the object of R1RelativeLayout.
     */
    private RelativeLayout mRelativeLayoutBack;

    /**
     * Application Context.
     */
    private Context mContext;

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
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;


    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if ((getContext() != null && mSettingListRecyclerView != null && isAdded())
                && (MediaUtils.isTenPointOneL(getContext())
                || MediaUtils.isEightPointFour(getContext()))) {
            mScroll.initialize((int) getContext().getResources().getDimension(
                    R.dimen.browse_item_list_height), mScrollDisplacement, mSettingListRecyclerView);
        } else {
            if (getContext() != null && mSettingListRecyclerView != null && mListPageScrollerFragment != null) {
                mListPageScrollerFragment.initialize(mSettingListRecyclerView.getHeight());
            }
        }
    };

    /**
     * Variable to store Highlighter Timeout Runnable.
     */
    Runnable mCursorTimeoutRunnable = () -> {
        mSettingsListAdapter.setCursorVisibility(false);
        mCursorTimeoutHandler.removeCallbacks(this.mCursorTimeoutRunnable);
    };

    /**
     * Variable to store cursor Move Runnable.
     */
    Runnable mCursorMoveRunnable = () -> {
        int cursorPosition = mSettingsListAdapter.getCursorItemPosition();
        int newCursorPosition = cursorPosition + mCurrentStepSize;
        if (mCurrentStepSize == MediaConstants.CONST_ONE
                && (newCursorPosition >= mSettingsItemList.size())) {
            newCursorPosition = mSettingsItemList.size() - MediaConstants.CONST_ONE;
        }  else if (mCurrentStepSize == MediaConstants.DEFAULT_INT_VALUE_INVALID
                && (newCursorPosition < MediaConstants.CONST_ZERO)) {
            newCursorPosition = MediaConstants.CONST_ZERO;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "unHandled step size");
        }
        LinearLayoutManager layoutManager = (LinearLayoutManager)
                mSettingListRecyclerView.getLayoutManager();
        layoutManager.scrollToPosition(newCursorPosition);
        mSettingsListAdapter.setCursorItemPosition(newCursorPosition);
    };

    /**
     * @brief RadioSettingsListFragment empty constructor.
     */
    public RadioSettingsListFragment() {
        // doesn't do anything special
    }

    /**
     * @brief RadioSettingsListFragment constructor.
     * @param radioSettingsFragment : RadioSettingsFragment instance
     */
    public RadioSettingsListFragment(RadioSettingsFragment radioSettingsFragment) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSettingsItemList.clear();
        mSettingsItemList.addAll(radioSettingsFragment.getRadioSettingsItemList());
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : return view.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment.
        View view = inflater.inflate(R.layout.fragment_radio_settings_list, container, false);
        mContext = view.getContext();
        mSettingListRecyclerView = view.findViewById(R.id.recycler_view_settings_list);
        mFrameLayoutScrollBar = view.findViewById(R.id.frame_layout_scroll_bar);
        mLayoutTopBar = view.findViewById(R.id.layout_top_bar);
        setBankScrollerVisibility(true);

        if (ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {

            ((SimpleItemAnimator) mSettingListRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
            mBounceViewListener = BounceViewHelper.addRecyclerView(mSettingListRecyclerView, false);
            mScroll = new ScrollBarFragment();

            mScrollListener =  new RecyclerView.OnScrollListener()  {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mScrollDisplacement = mScroll.onScrollComplete(mSettingListRecyclerView);
                }

            };
            mSettingListRecyclerView.addOnScrollListener(mScrollListener);
            mSettingListRecyclerView.setOnTouchListener(new View.OnTouchListener() {
                /**
                 * @brief Method notifies the touch event of recycler view.
                 * @param recyclerView : Object of the recycler view.
                 * @param event        : object of MotionEvent.
                 */
                @Override
                public boolean onTouch(View recyclerView, MotionEvent event) {
                    int action = event.getAction();
                    if (isAdded() && mSettingsListAdapter != null && action == MotionEvent.ACTION_DOWN
                            && mSettingsListAdapter.getCursorVisibility()) {
                        mSettingsListAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
                    }
                    return mBounceViewListener.onTouchView(recyclerView, event);
                }
            });
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mSettingListRecyclerView.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        /**
                         * @brief Method initializes the Common Control scroll bar component.
                         */
                        @Override
                        public void onGlobalLayout() {
                            if (mSettingListRecyclerView != null) {
                                int initialPosition = mSettingListRecyclerView.computeVerticalScrollOffset();
                                if (mSettingsListAdapter != null && isAdded()) {
                                    if (mScrollDisplacement > 0) {
                                        mScroll.initialize((int) getActivity().getResources().getDimension(
                                                R.dimen.browse_item_list_height), mScrollDisplacement,
                                                 mSettingListRecyclerView);
                                    } else {
                                        if (isAdded()) {
                                            mScroll.initialize((int) getActivity().getResources().getDimension(
                                                    R.dimen.browse_item_list_height), initialPosition,
                                                    mSettingListRecyclerView);
                                            mScrollDisplacement = initialPosition;
                                        }
                                    }
                                    mSettingListRecyclerView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                }
                            }
                        }
                    });

            mSettingListRecyclerView.setVerticalScrollBarEnabled(false);
            mSettingListRecyclerView.setFastScrollEnabled(false);

            mSettingListRecyclerView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    TraceLog.entryLog();
                    if (mScroll != null) {
                        mScroll.updateUpDownVisibility(mLinearLayoutManager, mSettingsListAdapter.getItemCount());
                    }

                    TraceLog.exitLog();
                }
            });

        } else {
            setBackButton();
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment)
                    .commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

            mSettingListRecyclerView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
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
                    if (isAdded() && isVisible() && mSettingsListAdapter != null) {
                        mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mSettingsListAdapter.getItemCount());
                    }
                    TraceLog.exitLog();
                }
            });
        }

        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mSettingListRecyclerView.setLayoutManager(mLinearLayoutManager);
        mSettingsListAdapter = new RadioSettingListAdapter(mContext, mSettingsItemList,
                this, this);
        mSettingListRecyclerView.setAdapter(mSettingsListAdapter);

        showScrollButton();


        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof IRadioSettingsView) {
            mParentListener = (IRadioSettingsView) parentFragment;
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Parent is not ISettingsView");
        }
        mRelativeLayoutBack = view.findViewById(R.id.relative_layout_back_button);
        mRelativeLayoutBack.setOnClickListener(viewBack -> {
            mBackButtonStatus = true;
            if (mParentListener != null) {
                List<SettingsListItem> mSettingsItemListTemp = new ArrayList<>();
                for (SettingsListItem settingsListItem : mSettingsItemList) {
                    mSettingsItemListTemp.add(settingsListItem);
                }
                mParentListener.onBackButtonSelected(mSettingsItemListTemp, true);
            }
        });
        TextView textViewTitle = view.findViewById(R.id.text_settings_item_title);
        textViewTitle.setText(MediaUtils.getStringFromResource(getContext(),
                hmi.common.resources.R.string.vf_text_settings_radio_setup));
        BounceViewHelper.addRecyclerView(mSettingListRecyclerView);

        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief settings list item click listener
     * @param settingListItemIndex : list item index
     */
    @Override
    public void onClickSettingList(int settingListItemIndex) {
        TraceLog.entryLog();
        if (mSettingsItemList.get(settingListItemIndex).getListItemState()
                == MediaConstants.SettingsListState.ENABLED) {
            mSettingsListItemClickListener.onClickSettingList(settingListItemIndex);
        } else {
            mParentListener.onClickDisableItem();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Contain actions for onPause state of fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        if (!mBackButtonStatus && mParentListener != null) {
            List<SettingsListItem> mSettingsItemListTemp = new ArrayList<>();
            for (SettingsListItem settingsListItem : mSettingsItemList) {
                mSettingsItemListTemp.add(settingsListItem);
            }
            mParentListener.sendServiceResponse(mSettingsItemListTemp, true);
        }
        mBackButtonStatus = false;
        unRegisterGlobalLayoutListener();
        TraceLog.exitLog();
    }

    /**
     * @brief settings list item checkbox click listener
     * @param settingListItemIndex : Index of the setting list item
     * @param state : Checkbox state
     */
    @Override
    public void onClickSettingListItem(int settingListItemIndex, boolean state) {
        TraceLog.entryLog();
        mSettingsItemList.get(settingListItemIndex).setListItemState(state
                ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        if (settingListItemIndex == MediaConstants.CONST_ONE
                && ServiceInterfaceManager.getInstance().getMediaHmiData().getDabPresence()) {
            mSettingsItemList.get(MediaConstants.CONST_TWO).setListItemState(state
                    ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
            mSettingsListAdapter.notifyItemChanged(MediaConstants.CONST_TWO);
        }
        mSettingsListAdapter.notifyItemChanged(settingListItemIndex);
        AsyncTask.execute(() -> {
            if (mParentListener != null) {
                List<SettingsListItem> mSettingsItemListTemp = new ArrayList<>();
                for (SettingsListItem settingsListItem : mSettingsItemList) {
                    mSettingsItemListTemp.add(settingsListItem);
                }
                mParentListener.sendServiceResponse(mSettingsItemListTemp, false);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param position : Scroll bar scroll position.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(getContext())
                || MediaUtils.isTenPointOneL(getContext())) {
            if (isAdded()) {
                if (mLinearLayoutManager.findLastVisibleItemPosition()
                        - mLinearLayoutManager.findFirstVisibleItemPosition()
                        == mSettingListRecyclerView.getAdapter().getItemCount() - 1) {
                    mSettingListRecyclerView.smoothScrollToPosition(position);
                } else {
                    mSettingListRecyclerView.scrollToPosition(position);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            }
        } else {
            mSettingListRecyclerView.stopScroll();
            mSettingListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob enter is pressed
     */
    public void enterBrowse() {
        TraceLog.entryLog();
        if (mSettingsListAdapter != null) {
            int cursorPosition = mSettingsListAdapter.getCursorItemPosition();
            boolean isCursorVisible = mSettingsListAdapter.getCursorVisibility();
            if (cursorPosition >= MediaConstants.CONST_ZERO && isCursorVisible) {
                View view = mSettingListRecyclerView.findViewHolderForAdapterPosition(cursorPosition)
                        .itemView;
                if (view != null) {
                    dispatchTouchEventForView(MotionEvent.ACTION_DOWN, view);
                    Handler handler = new Handler();
                    handler.postDelayed(() -> dispatchTouchEventForView(MotionEvent.ACTION_UP, view),
                            BROWSE_ENTER_ACTION_DELAY);
                }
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
                mSettingListRecyclerView.getLayoutManager();
        int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
        int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
        int cursorPosition = mSettingsListAdapter.getCursorItemPosition();
        boolean isHighlightedItemVisible = (cursorPosition >= firstVisiblePosition
                && cursorPosition <= lastVisiblePosition);
        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
        if (!isHighlightedItemVisible || !mSettingsListAdapter.getCursorVisibility()) {
            mSettingsListAdapter.setCursorVisibility(true);
            layoutManager.scrollToPosition(cursorPosition);
            mSettingsListAdapter.setCursorItemPosition(cursorPosition);
            mCursorTimeoutHandler.postDelayed(mCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);
        } else {
            if (!mSettingsListAdapter.getCursorVisibility()) {
                mSettingsListAdapter.setCursorVisibility(true);
            }
            mCursorTimeoutHandler.removeCallbacks(mCursorTimeoutRunnable);
            mCursorTimeoutHandler.postDelayed(mCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);

            for (int i = MediaConstants.CONST_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;
                mCurrentStepSize = MediaConstants.DEFAULT_INT_VALUE_INVALID;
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
                mSettingListRecyclerView.getLayoutManager();
        int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
        int cursorPosition = mSettingsListAdapter.getCursorItemPosition();
        int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
        boolean isHighlightedItemVisible = (cursorPosition >= firstVisiblePosition
                && cursorPosition <= lastVisiblePosition);
        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
        if (!isHighlightedItemVisible || !mSettingsListAdapter.getCursorVisibility()) {
            mSettingsListAdapter.setCursorVisibility(true);
            if (cursorPosition <= firstVisiblePosition || !isHighlightedItemVisible) {
                layoutManager.scrollToPosition(firstVisiblePosition);
                mSettingsListAdapter.setCursorItemPosition(firstVisiblePosition);
            } else {
                mSettingsListAdapter.setCursorItemPosition(cursorPosition);
            }
            mCursorTimeoutHandler.postDelayed(mCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);

        } else {
            mCursorTimeoutHandler.removeCallbacks(mCursorTimeoutRunnable);
            if (!mSettingsListAdapter.getCursorVisibility()) {
                mSettingsListAdapter.setCursorVisibility(true);
            }
            mCursorTimeoutHandler.postDelayed(mCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);

            for (int i = MediaConstants.CONST_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;

                mCurrentStepSize = MediaConstants.CONST_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * method to set ISettingsListItemClickListener
     * @param listener ISettingsListItemClickListener
     */
    public void setDabAnnouncementSettingsClickListner(ISettingsListItemClickListener listener) {
        mSettingsListItemClickListener = listener;
    }

    /**
     * @brief Method used to update the UI when announcement disable click happens
     * @param announcementSettingInfoList : Announcement list
     */
    public void setAnnouncementUpdateOnDisable(List<AnnouncementSettingInfo> announcementSettingInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_SETTINGS_ANNOUNCEMENT_DISABLE_FRAGMENT,
                announcementSettingInfoList.toString());
        TraceLog.log(Log.INFO, TAG, "setAnnouncementUpdateOnDisable type :"
                + announcementSettingInfoList.toString());
        if (mSettingsListAdapter != null) {
            TraceLog.log(Log.INFO, TAG, "setDabAnnouncementUpdateOnDisable VISIBLE");
            mSettingsListAdapter.updateAdapterOnDisableAnnouncement();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide scroll up and down arrow button.
     */
    private void showScrollButton() {
        TraceLog.entryLog();
        Runnable runnable = () -> {
            if (isAdded() && mListPageScrollerFragment != null
                    && mSettingsListAdapter != null
                    && mLinearLayoutManager != null) {
                TraceLog.log(Log.INFO, TAG, "showScrollButton() first"
                        + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() + " last :"
                        + mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mSettingsListAdapter.getItemCount());
                if (mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() == RadioConstants.ZERO_VALUE
                        && mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mSettingsListAdapter.getItemCount() - RadioConstants.ONE_VALUE) {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                    mFrameLayoutScrollBar.setVisibility(View.INVISIBLE);
                } else {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                    mFrameLayoutScrollBar.setVisibility(View.VISIBLE);
                }
            }
        };
        new Handler().postDelayed(runnable, RadioConstants.ZERO_VALUE);
        TraceLog.exitLog();
    }

    /**
     * @brief Trigger touch event for view
     * @param action : Motion event action to know when action down or up
     * @param view : view on which touch is to be triggered
     */
    private void dispatchTouchEventForView(int action, View view) {
        long systemTime = SystemClock.uptimeMillis();
        float x = MediaConstants.CONST_ZERO;
        float y = MediaConstants.CONST_ZERO;
        int metaState = MediaConstants.CONST_ZERO;
        MotionEvent motionEvent = MotionEvent.obtain(systemTime, systemTime,
                action, x, y, metaState);
        view.dispatchTouchEvent(motionEvent);
    }

    /**
     * @brief Method to notify value from RadioSettingListAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mSettingsListAdapter != null) {
            mSettingsListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set the bankscroller
     * @param visibility is used for to set the boolean values
     */
    public void setBankScrollerVisibility(boolean visibility) {
        TraceLog.entryLog();

        if (getParentFragment() instanceof RadioSettingsFragment) {
            RadioSettingsFragment radioSettingsFragment = (RadioSettingsFragment)
                    getParentFragment();

            if (radioSettingsFragment.getParentFragment() instanceof SettingsFragment) {
                SettingsFragment settingsFragment = (SettingsFragment)
                        radioSettingsFragment.getParentFragment();
                if (settingsFragment instanceof SettingsMultiPaneHorizontalFragment) {
                    SettingsMultiPaneHorizontalFragment multipaneSettingsMultiPaneFragment =
                            (SettingsMultiPaneHorizontalFragment) settingsFragment;
                    multipaneSettingsMultiPaneFragment.setBankScrollerVisibility(visibility);
                    multipaneSettingsMultiPaneFragment.setNormalScreenWidthOfSettingsList();
                    settingsFragment.setMediaTabVisibility(true);
                }
            }
        }

        TraceLog.exitLog();
    }

    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (mSettingListRecyclerView != null) {
            if (mScrollListener != null) {
                mSettingListRecyclerView.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioSettingList onDestroyView mSettingListRecyclerView");
        }
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set back button
     */
    public void setBackButton() {
        Fragment fragment = getParentFragment().getParentFragment().getChildFragmentManager()
                .findFragmentById(R.id.linear_layout_settings_single_pane_container);
        if (fragment != null && !(fragment instanceof SettingsMultiPaneHorizontalFragment)) {
            mLayoutTopBar.setVisibility(View.VISIBLE);
        } else {
            mLayoutTopBar.setVisibility(View.GONE);
        }
    }


    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        registerGlobalLayoutListener();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mSettingListRecyclerView != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "RadioSettingsListFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW,
                        "RadioSettingsListFragment");
                mViewTreeObserver = mSettingListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioSettingsListFragment SrcSltFrag:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globalLayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_RGTR_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mSettingListRecyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "RadioSettingsListFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "RadioSettingsListFragment");
                mViewTreeObserver = mSettingListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioSettingsListFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }
}
