/**
 * @file        DabAnnouncementSettingsFragment.java
 * @brief       This file contains the implementation of the DAB browse display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Eldhose Kurien
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.annotation.SuppressLint;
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
import android.widget.Button;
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
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRadioSettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.IThemeRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.SettingsFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.SettingsMultiPaneHorizontalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabAnnouncementSettingListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioSettingsListItemCheckBoxClickListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for DabAnnouncementSettingsFragment class.
 *        It contains the implementations required to fulfill the DAB settings.
 */
@SuppressLint("ValidFragment")
public class DabAnnouncementSettingsFragment extends MediaBaseFragment implements
        IRadioSettingsListItemCheckBoxClickListener, View.OnClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener,
        ScrollBarFragment.ScrollFragmentInteractionListener, IRootUpdater {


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
     * Variable to store object of DabAnnouncementSettingListAdapter for data set and an adapter view.
     */
    private DabAnnouncementSettingListAdapter mDabSettingsListAdapter;

    /**
     * Variable to store DabAnnouncement settings list items
     */
    private List<SettingsListItem> mDabSettingsItemList = new ArrayList<>();

    /**
     * Variable to store cursor move Handler.
     */
    private final Handler mCursorMoveHandler = new Handler();

    /**
     * Variable to store Highlighter Timeout Handler.
     */
    private Handler mDabCursorTimeoutHandler = new Handler();

    /**
     * Variable holds the current step size.
     */
    private int mDabCurrentStepSize;

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;


    /**
     * Variable to store status of back button click.
     */
    private boolean mBackButtonStatus;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store IRadioSettingsView instance
     */
    @Nullable
    private IRadioSettingsView mParentListener;

    /**
     * Variable to store the object of FrameLayout.
     */
    private FrameLayout mFrameLayoutScrollBar;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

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
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if ((getContext() != null && mSettingListRecyclerView != null) && (MediaUtils.isTenPointOneL(getContext())
                || MediaUtils.isEightPointFour(getContext()))) {
            mScroll.initialize((int) getContext().getResources().getDimension(
                    R.dimen.browse_item_list_height), mScrollDisplacement,
                    mSettingListRecyclerView);
        } else {
            if (getContext() != null && mSettingListRecyclerView != null && mListPageScrollerFragment != null) {
                mListPageScrollerFragment.initialize(mSettingListRecyclerView.getHeight());
            }
        }
    };

    /**
     * Variable to store Highlighter Timeout Runnable.
     */
    Runnable mDabCursorTimeoutRunnable = () -> {
        mDabSettingsListAdapter.setCursorVisibility(false);
        mDabCursorTimeoutHandler.removeCallbacks(this.mDabCursorTimeoutRunnable);
    };

    /**
     * Variable to store cursor Move Runnable.
     */
    Runnable mDabCursorMoveRunnable = () -> {
        int cursorPosition = mDabSettingsListAdapter.getCursorItemPosition();
        int newCursorPosition = cursorPosition + mDabCurrentStepSize;
        if (mDabCurrentStepSize == MediaConstants.CONST_ONE
                && (newCursorPosition >= mDabSettingsItemList.size())) {
            newCursorPosition = mDabSettingsItemList.size() - MediaConstants.CONST_ONE;
        } else if (mDabCurrentStepSize == MediaConstants.DEFAULT_INT_VALUE_INVALID
                && (newCursorPosition < MediaConstants.CONST_ZERO)) {
            newCursorPosition = MediaConstants.CONST_ZERO;
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unHandled step size");
        }
        LinearLayoutManager layoutManager = (LinearLayoutManager)
                mSettingListRecyclerView.getLayoutManager();
        layoutManager.scrollToPosition(newCursorPosition);
        mDabSettingsListAdapter.setCursorItemPosition(newCursorPosition);
    };

    /**
     * @brief DabAnnouncementSettingsFragment constructor.
     * @param radioSettingsFragment : RadioSettingsFragment instance
     */
    public DabAnnouncementSettingsFragment(RadioSettingsFragment radioSettingsFragment) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mDabSettingsItemList.clear();
        mDabSettingsItemList.addAll(radioSettingsFragment.getDabSettingsItemList());
        TraceLog.log(Log.INFO, TAG, " DabAnnouncementSettingsFragment  : "
                + mDabSettingsItemList.get(0).getListItemState());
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
        View view = inflater.inflate(R.layout.fragment_dab_settings_list, container, false);
        mSettingListRecyclerView = view.findViewById(R.id.recycler_view_settings_list);
        mFrameLayoutScrollBar = view.findViewById(R.id.frame_layout_scroll_bar);

        mListPageScrollerFragment = new ListPageScrollerFragment();
        getChildFragmentManager().beginTransaction()
                .replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment)
                .commitAllowingStateLoss();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        mLinearLayoutManager = new LinearLayoutManager(getContext());
        mSettingListRecyclerView.setLayoutManager(mLinearLayoutManager);
        mDabSettingsListAdapter = new DabAnnouncementSettingListAdapter(mDabSettingsItemList, this);
        mSettingListRecyclerView.setAdapter(mDabSettingsListAdapter);
        showScrollButton();
        if (ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {

            ((SimpleItemAnimator) mSettingListRecyclerView.getItemAnimator()).setSupportsChangeAnimations(false);
            mBounceViewListener = BounceViewHelper.addRecyclerView(mSettingListRecyclerView, false);
            mScroll = new ScrollBarFragment();

            mSettingListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mScrollDisplacement = mScroll.onScrollComplete(mSettingListRecyclerView);

                }

            });

            mSettingListRecyclerView.setOnTouchListener(new View.OnTouchListener() {
                /**
                 * @brief Method notifies the touch event of recycler view.
                 * @param recyclerView : Object of the recycler view.
                 * @param event        : object of MotionEvent.
                 */
                @Override
                public boolean onTouch(View recyclerView, MotionEvent event) {
                    int action = event.getAction();
                    if (isAdded() && mDabSettingsListAdapter != null && action == MotionEvent.ACTION_DOWN
                            && mDabSettingsListAdapter.getCursorVisibility()) {
                        mDabSettingsListAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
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
                                if (mDabSettingsListAdapter != null && isAdded()) {
                                    if (mScrollDisplacement > 0) {
                                        mScroll.initialize((int) getActivity().getResources().getDimension(
                                                 R.dimen.browse_item_list_height), mScrollDisplacement,
                                                  mSettingListRecyclerView);
                                    } else {
                                        mScroll.initialize((int) getActivity().getResources().getDimension(
                                                R.dimen.browse_item_list_height), initialPosition,
                                                 mSettingListRecyclerView);
                                        mScrollDisplacement = initialPosition;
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
                        mScroll.updateUpDownVisibility(mLinearLayoutManager, mDabSettingsListAdapter.getItemCount());
                    }

                    TraceLog.exitLog();
                }
            });

        } else {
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
                    if (isAdded() && isVisible() && mDabSettingsListAdapter != null) {
                        mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mDabSettingsListAdapter.getItemCount());
                    }
                    TraceLog.exitLog();
                }
            });
        }
        Button selectAllButton = view.findViewById(R.id.button_select_all);
        Button deselectAllButton = view.findViewById(R.id.button_deselect_all);
        selectAllButton.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.vf_settings_radio_setup_dab_select_all));
        deselectAllButton.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.vf_settings_radio_setup_dab_de_select_all));
        selectAllButton.setOnClickListener(this);
        deselectAllButton.setOnClickListener(this);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof IRadioSettingsView) {
            mParentListener = (IRadioSettingsView) parentFragment;
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Parent is not ISettingsView");
        }
        RelativeLayout mRelativeLayoutBack = view.findViewById(R.id.relative_layout_back_button);

        setBankScrollerVisibility(false);

        mRelativeLayoutBack.setOnClickListener(view1 -> {
            mBackButtonStatus = true;
            if (mParentListener != null) {
                TraceLog.log(Log.INFO, TAG, "Settings Size :" + mDabSettingsItemList.size());
                List<SettingsListItem> mSettingsItemListTemp = new ArrayList<>();
                for (SettingsListItem settingsListItem : mDabSettingsItemList) {
                    mSettingsItemListTemp.add(settingsListItem);
                }
                mParentListener.onBackButtonSelected(mSettingsItemListTemp, false);
            }
        });
        TextView mTextViewTitle = view.findViewById(R.id.text_settings_item_title);
        mTextViewTitle.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.vf_text_settings_radio_setup_dab_categories));
        BounceViewHelper.addRecyclerView(mSettingListRecyclerView);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief settings list item checkbox click listener
     * @param settingListItemIndex : Index of the setting list item
     * @param state : Checkbox state
     */
    @Override
    public void onClickSettingListItem(int settingListItemIndex, boolean state) {
        TraceLog.entryLog();
        mDabSettingsItemList.get(settingListItemIndex).setListItemState(state
                ? MediaConstants.SettingsListState.ENABLED : MediaConstants.SettingsListState.DISABLED);
        mDabSettingsListAdapter.notifyItemChanged(settingListItemIndex);
        TraceLog.exitLog();
    }


    /**
     * @brief Contain actions for onPause state of fragment.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        if (!mBackButtonStatus && mParentListener != null) {
            List<SettingsListItem> mSettingsItemListTemp = new ArrayList<>();
            for (SettingsListItem settingsListItem : mDabSettingsItemList) {
                mSettingsItemListTemp.add(settingsListItem);
            }
            mParentListener.sendServiceResponse(mSettingsItemListTemp, false);
        }
        mBackButtonStatus = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Function for handling button click event
     * @param view : button view received click event.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.button_select_all) {
            changeSettingsListItemState(MediaConstants.SettingsListState.ENABLED);
        } else if (view.getId() == R.id.button_deselect_all) {
            changeSettingsListItemState(MediaConstants.SettingsListState.DISABLED);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unHandled click");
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
        if (mDabSettingsListAdapter != null) {
            int cursorPosition = mDabSettingsListAdapter.getCursorItemPosition();
            boolean isCursorVisible = mDabSettingsListAdapter.getCursorVisibility();

            if (cursorPosition >= MediaConstants.CONST_ZERO && isCursorVisible) {
                View view = mSettingListRecyclerView.findViewHolderForAdapterPosition(cursorPosition)
                        .itemView;
                if (view != null) {
                    dispatchTouchEventForView(MotionEvent.ACTION_DOWN, view);
                    Handler handler = new Handler();
                    handler.postDelayed(() ->
                            dispatchTouchEventForView(MotionEvent.ACTION_UP, view),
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
        int cursorPosition = mDabSettingsListAdapter.getCursorItemPosition();
        boolean isHighlightedItemVisible = (cursorPosition >= firstVisiblePosition
                && cursorPosition <= lastVisiblePosition);
        mCursorMoveHandler.removeCallbacks(mDabCursorMoveRunnable);
        if (!isHighlightedItemVisible || !mDabSettingsListAdapter.getCursorVisibility()) {
            mDabSettingsListAdapter.setCursorVisibility(true);
            layoutManager.scrollToPosition(cursorPosition);
            mDabSettingsListAdapter.setCursorItemPosition(cursorPosition);
            mDabCursorTimeoutHandler.postDelayed(mDabCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);
        } else {
            if (!mDabSettingsListAdapter.getCursorVisibility()) {
                mDabSettingsListAdapter.setCursorVisibility(true);
            }
            mDabCursorTimeoutHandler.removeCallbacks(mDabCursorTimeoutRunnable);
            mDabCursorTimeoutHandler.postDelayed(mDabCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);

            for (int i = MediaConstants.CONST_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;
                mDabCurrentStepSize = MediaConstants.DEFAULT_INT_VALUE_INVALID;
                mCursorMoveHandler.postDelayed(mDabCursorMoveRunnable, delayMillis);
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
        int cursorPosition = mDabSettingsListAdapter.getCursorItemPosition();
        int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
        boolean isHighlightedItemVisible = (cursorPosition >= firstVisiblePosition
                && cursorPosition <= lastVisiblePosition);
        mCursorMoveHandler.removeCallbacks(mDabCursorMoveRunnable);
        if (!isHighlightedItemVisible || !mDabSettingsListAdapter.getCursorVisibility()) {
            mDabSettingsListAdapter.setCursorVisibility(true);
            if (cursorPosition <= firstVisiblePosition || !isHighlightedItemVisible) {
                layoutManager.scrollToPosition(firstVisiblePosition);
                mDabSettingsListAdapter.setCursorItemPosition(firstVisiblePosition);
            } else {
                mDabSettingsListAdapter.setCursorItemPosition(cursorPosition);
            }
            mDabCursorTimeoutHandler.postDelayed(mDabCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);

        } else {
            mDabCursorTimeoutHandler.removeCallbacks(mDabCursorTimeoutRunnable);
            if (!mDabSettingsListAdapter.getCursorVisibility()) {
                mDabSettingsListAdapter.setCursorVisibility(true);
            }
            mDabCursorTimeoutHandler.postDelayed(mDabCursorTimeoutRunnable,
                    MediaConstants.TUNE_KNOB_CURSOR_TIMEOUT);

            for (int i = MediaConstants.CONST_ZERO; i < stepSize; i++) {
                int delayMillis = i * DELAY_CURSOR_MOVE;

                mDabCurrentStepSize = MediaConstants.CONST_ONE;
                mCursorMoveHandler.postDelayed(mDabCursorMoveRunnable, delayMillis);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update the UI when announcement disable click happens
     * @param announcementSettingInfoList : Announcement list.
     */
    public void setDabAnnouncementUpdateOnDisable(List<Integer> announcementSettingInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_SETTINGS_ANNOUNCEMENT_DISABLE_DAB,
                announcementSettingInfoList.toString());
        TraceLog.log(Log.INFO, TAG, "Dab announcement settings type :"
                + announcementSettingInfoList);
        if (mDabSettingsListAdapter != null) {
            mDabSettingsListAdapter.updateAdapterOnDisableDabAnnouncement(announcementSettingInfoList);
        } else {
            TraceLog.log(Log.INFO, TAG, "setDabAnnouncementUpdateOnDisable NOT VISIBLE");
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
                    && mDabSettingsListAdapter != null
                    && mLinearLayoutManager != null) {
                TraceLog.log(Log.INFO, TAG, "showScrollButton() first"
                        + mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() + " last :"
                        + mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        + " adapter " + mDabSettingsListAdapter.getItemCount());
                if (mLinearLayoutManager.findFirstCompletelyVisibleItemPosition() == RadioConstants.ZERO_VALUE
                        && mLinearLayoutManager.findLastCompletelyVisibleItemPosition()
                        == mDabSettingsListAdapter.getItemCount() - RadioConstants.ONE_VALUE) {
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
        TraceLog.entryLog();
        long systemTime = SystemClock.uptimeMillis();
        float x = MediaConstants.CONST_ZERO;
        float y = MediaConstants.CONST_ZERO;
        int metaState = MediaConstants.CONST_ZERO;
        MotionEvent motionEvent = MotionEvent.obtain(systemTime, systemTime,
                action, x, y, metaState);
        view.dispatchTouchEvent(motionEvent);
        TraceLog.exitLog();
    }

    /**
     * @brief Change check box selection state while press Select all/Deselect all button from
     *        dab announcement settings screen
     * @param status : enabled / disabled status
     */
    private void changeSettingsListItemState(int status) {
        TraceLog.entryLog();
        for (SettingsListItem settingsListItem : mDabSettingsItemList) {
            settingsListItem.setListItemState(status);
        }
        mDabSettingsListAdapter.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to notify value from SettingsListAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mDabSettingsListAdapter != null) {
            mDabSettingsListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to set the bankscroller
     * @param visibility : boolean value to recognize.
     */
    public void setBankScrollerVisibility(boolean visibility) {
        TraceLog.entryLog();

        if (getParentFragment() instanceof RadioSettingsFragment) {
            RadioSettingsFragment radioSettingsFragment = (RadioSettingsFragment)
                    getParentFragment();

            if (radioSettingsFragment.getParentFragment() instanceof SettingsFragment) {
                Fragment settingsFragment = radioSettingsFragment.getParentFragment();
                if (settingsFragment instanceof SettingsMultiPaneHorizontalFragment) {
                    SettingsMultiPaneHorizontalFragment multipaneSettingsMultiPaneFragment =
                            (SettingsMultiPaneHorizontalFragment) settingsFragment;
                    multipaneSettingsMultiPaneFragment.setBankScrollerVisibility(visibility);
                    //set the top parent layout container to full screen width
                    multipaneSettingsMultiPaneFragment.setFullScreenWidthOfSettingsList();
                    multipaneSettingsMultiPaneFragment.setMediaTabVisibility(false);
                }
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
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
                        "DabAnnouncementSettingsFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW,
                        "DabAnnouncementSettingsFragment");
                mViewTreeObserver = mSettingListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabAnnouncementSettingsFragment SrcSltFrag:registerGlobalLayoutListener is_null");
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
                        "DabAnnouncementSettingsFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "DabAnnouncementSettingsFragment");
                mViewTreeObserver = mSettingListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabAnnouncementSettingsFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }
}
