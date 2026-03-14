/**
 * @file        SettingsListFragment.java
 * @brief       This file contains the implementation of settings list fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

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
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.SettingListAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.decorator.VerticalSpaceItemDecoration;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief   Implementation for SettingsListFragment class.
 */
public class SettingsListFragment extends Fragment implements ISettingsListItemClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRootUpdater,
        ScrollBarFragment.ScrollFragmentInteractionListener {
    /**
     * Static final string to store name of SettingsListFragment class.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Static final int to store delay of cursor movement for tune knob.
     */
    private static final int DELAY_CURSOR_MOVE = MediaConstants.CURSOR_MOVE_DELAY;

    /**
     * Static final int to store delay for browse enter action
     */
    private static final int BROWSE_ENTER_ACTION_DELAY = MediaConstants.BROWSE_ENTER_ACTION_DELAY;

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
     * Variable to store ScrollBarFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Member for the FastScroll Recycler view to implement setting list
     */
    private FastScrollRecyclerView mSettingListRecyclerView;

    /**
     * Parent listener object of type ISettingsView
     */
    @Nullable
    private ISettingsView mParentListener;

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
     * Variable to store object of SettingListAdapter for data set and an adapter view.
     */
    private SettingListAdapter mSettingsListAdapter;

    /**
     * Variable to store array of settings list items.
     */
    private List<SettingsListItem> mSettingsListItems  = new ArrayList<>();

    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store the object of the linear layout manager.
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
    Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int cursorPosition = mSettingsListAdapter.getCursorItemPosition();
            int newCursorPosition = cursorPosition + mCurrentStepSize;
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mSettingListRecyclerView.getLayoutManager();
            if (mSettingsListItems != null && !mSettingsListItems.isEmpty()) {
                if (mCurrentStepSize > MediaConstants.SIZE_ZERO) {
                    if (newCursorPosition >= mSettingsListItems.size()) {
                        newCursorPosition = mSettingsListItems.size() - MediaConstants.SIZE_ONE;
                    }
                    while (newCursorPosition < mSettingsListItems.size()) {
                        int itemState = mSettingsListItems.get(newCursorPosition).getListItemState();
                        if (itemState == MediaConstants.SettingsListState.DISABLED) {
                            newCursorPosition++;
                        } else {
                            break;
                        }
                    }
                } else if (mCurrentStepSize < MediaConstants.SIZE_ZERO) {
                    if (newCursorPosition < MediaConstants.CONST_ZERO) {
                        newCursorPosition = MediaConstants.CONST_ZERO;
                    }
                    while (newCursorPosition >= MediaConstants.CONST_ZERO) {
                        int itemState = mSettingsListItems.get(newCursorPosition).getListItemState();
                        if (itemState == MediaConstants.SettingsListState.DISABLED) {
                            newCursorPosition--;
                        } else {
                            break;
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "mCurrentStepSize is zero");
                }
            }
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            boolean isHighlightedItemVisible = (newCursorPosition >= firstVisiblePosition
                    && newCursorPosition <= lastVisiblePosition);
            if (!isHighlightedItemVisible) {
                layoutManager.scrollToPosition(newCursorPosition);
            }
            mSettingsListAdapter.setCursorItemPosition(newCursorPosition);
            mSettingsListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);

        }
    };

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * @brief SettingsListFragment constructor
     */
    public SettingsListFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                SettingsListFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        if (getArguments() != null) {
            getArguments().clear();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        registerGlobalLayoutListener();
        Bundle bundle = getArguments();
        int tabPosition = MediaConstants.CONST_ZERO;
        if (bundle != null) {
            tabPosition = bundle.getInt(MediaConstants.BUNDLE_TAB_POSITION);
        }
        int indexForSiriusxm = MediaConstants.CONST_ZERO;
        if (tabPosition == MediaConstants.TabIndex.SETTINGS) {
            List<SettingsListItem> settingsItemList = mParentListener
                    .getAvailableSettingsListCategory();
            for (int index = MediaConstants.CONST_ZERO; index < settingsItemList.size(); index++) {
                if (settingsItemList.get(index).getListItemId() == MediaConstants
                        .SettingsCategoryId.SIRIUSXM_SETTINGS) {
                    indexForSiriusxm = index;
                    break;
                }
            }
            onClickSettingList(indexForSiriusxm);
        }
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
     * @brief Fragment life cycle method onCreateView
     * @param inflater : object of LayoutInflater
     * @param container : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        //Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_settings_list, container, false);
        mContext = view.getContext();
        mSettingListRecyclerView = view.findViewById(R.id.recycler_view_settings_list);
        mSettingListRecyclerView.setPopupBgColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_selected));
        mSettingListRecyclerView.setPopupTextColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_base));
        mSettingListRecyclerView.setThumbColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_base));
        mSettingListRecyclerView.setThumbInactiveColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_base));
        mSettingListRecyclerView.setTrackColor(MediaUtils
                .getColorResource(mContext, hmi.common.resources.R.color.color_divider));
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.WARN, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }

        if (MediaUtils.isTenPointOneP(mContext)) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mSettingListRecyclerView.setFastScrollEnabled(false);
            mSettingListRecyclerView.setVerticalScrollBarEnabled(false);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
        if (mParentListener != null) {
            mPreviousScrollPosition = mParentListener.getLastSettingsScrollPosition();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SettingsListFragment onCreateView mParentListener");
        }

        mLayoutManager = new LinearLayoutManager(getContext());
        mSettingListRecyclerView.setLayoutManager(mLayoutManager);
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.list_item_divider_height);
        mSettingListRecyclerView.addItemDecoration(new VerticalSpaceItemDecoration(spacingInPixels));

        //Create adapter by passing setting item list
        mSettingsListItems = getSettingsListItems();
        mSettingsListAdapter = new SettingListAdapter(mContext, mSettingsListItems, this);
        mSettingListRecyclerView.setAdapter(mSettingsListAdapter);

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
                if (isAdded() && mSettingsListAdapter != null) {
                    mScrollDisplacement += displacementVertical;
                    if (MediaUtils.isTenPointOneP(mContext)) {
                        mScrollDisplacement = mScroll.onScrollComplete(mSettingListRecyclerView);
                        mScroll.updateUpDownVisibility(mLayoutManager,
                                mSettingsListAdapter.getItemCount());
                    } else {
                        mSettingListRecyclerView.calculatePageCount(mSettingsListAdapter);
                        mListPageScrollerFragment.updateUpDownVisibility(mLayoutManager,
                                mSettingsListAdapter.getItemCount());
                    }

                    if (mParentListener != null) {
                        mParentListener.setLastSettingsScrollPosition(mScrollDisplacement);
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "SettingsListFragment onScrolled mParentListener");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_ON_CREAT_VIEW);
                }
            }
        };
        mSettingListRecyclerView.addOnScrollListener(mScrollListener);
        BounceViewListener bounceViewListener = BounceViewHelper.addRecyclerView(mSettingListRecyclerView, false);
        mSettingListRecyclerView.setOnTouchListener(new View.OnTouchListener() {
            /**
             * @brief Method notifies the touch event of recycler view.
             * @param view : Object of the recycler view.
             * @param event : object of MotionEvent.
             */
            @Override
            public boolean onTouch(View view, MotionEvent event) {
                int action = event.getAction();
                if (isAdded() && mSettingsListAdapter != null && action == MotionEvent.ACTION_DOWN
                        && mSettingsListAdapter.getCursorVisibility()) {
                    mSettingsListAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                }
                return bounceViewListener.onTouchView(view, event);
            }
        });

        // Vertical ScrollBar initialization.
        mOnGlobalLayoutListener = () -> {
            if (isAdded()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_ON_GLBL_LAYOUT_LSNR);
                if (MediaUtils.isTenPointOneP(mContext)) {
                    int initialPosition = mSettingListRecyclerView.computeVerticalScrollOffset();
                    if (mScrollDisplacement > 0) {
                        mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.setting_item_list_height),
                                mScrollDisplacement, mSettingListRecyclerView);
                    } else {
                        mScroll.initialize((int) mContext.getResources().getDimension(R.dimen.setting_item_list_height),
                                initialPosition, mSettingListRecyclerView);
                        mScrollDisplacement = initialPosition;
                    }
                } else {
                    mListPageScrollerFragment.initialize(mSettingListRecyclerView.getHeight());
                    mSettingListRecyclerView.calculatePageCount(mSettingsListAdapter);
                    mListPageScrollerFragment.updateUpDownVisibility(mLayoutManager,
                            mSettingsListAdapter.getItemCount());
                    int current = mSettingListRecyclerView.computeVerticalScrollOffset();
                    if (mSettingListRecyclerView.getAdapter() != null) {
                        mScrollDisplacement = current;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "adapter is null");
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "SettingsListFragment onCreateView mSettingListRecyclerViewAdapter");
                    }
                    if (mPreviousScrollPosition > MediaConstants.CONST_ZERO) {
                        setLastScrollPosition();
                        mPreviousScrollPosition = MediaConstants.CONST_ZERO;
                    }
                }
                unRegisterGlobalLayoutListener();
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_ON_CREAT_VIEW);
            }
        };
        registerGlobalLayoutListener();

        TraceLog.exitLog();
        return view;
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
            if (MediaUtils.isTenPointOneP(mContext)) {
                if (mLayoutManager.findLastVisibleItemPosition()
                        - mLayoutManager.findFirstVisibleItemPosition()
                        == mSettingListRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mSettingListRecyclerView.smoothScrollToPosition(position);
                } else {
                    mSettingListRecyclerView.scrollToPosition(position);
                }
            } else {
                mSettingListRecyclerView.stopScroll();
                mSettingListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "onScrollDone Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief settings list item click listener
     * @param settingListItemIndex : list item index
     */
    @Override
    public void onClickSettingList(int settingListItemIndex) {
        TraceLog.entryLog();
        if (isAdded() && mParentListener != null) {
            List<SettingsListItem> settingsItemList
                    = mParentListener.getAvailableSettingsListCategory();
            int itemId = settingsItemList.get(settingListItemIndex).getListItemId();
            int itemState = settingsItemList.get(settingListItemIndex).getListItemState();
            if (itemState == MediaConstants.SettingsListState.ENABLED) {
                if (!MediaUtils.isTenPointOneP(mContext)) {
                    mParentListener.switchToSettingItemFragment(itemId, SiriusXmConstants.SIRIUSXM_INVALID_POSITION,
                            R.id.linear_layout_settings_single_pane_container);
                } else {
                    mParentListener.switchToSettingItemFragment(itemId, SiriusXmConstants.SIRIUSXM_INVALID_POSITION,
                            R.id.linear_layout_settings_multi_pane_vertical_container_bottom);
                }
            } else {
                mParentListener.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "onClickSettingList Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_ON_CLICK_SETTING_LIST,
                    mScrollDisplacement);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reload settings list.
     */
    public void populateFunctionListOnSourceChange() {
        TraceLog.entryLog();
        if (isAdded()) {
            mSettingsListItems.clear();
            mSettingsListItems.addAll(getSettingsListItems());
            mSettingsListAdapter.updateSettingsList(mSettingsListItems);
            //Create adapter by passing setting item list
            mSettingsListAdapter.notifyDataSetChanged();
        } else {
            TraceLog.log(Log.WARN, TAG, "populateFunctionListOnSourceChange Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_POPULATE_FUN_LIST,
                    mScrollDisplacement);
        }
        TraceLog.exitLog();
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
            if (MediaUtils.isSeven(mContext)) {
                mSettingListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, lastScrollPosition);
            } else {
                mSettingListRecyclerView.scrollToPosition(lastScrollPosition);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "setLastScrollPosition Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_SET_LAST_SCROLL_POS,
                    mScrollDisplacement);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get list of items in the setting list
     * @return List : Array of type SettingsListItem
     */
    private List<SettingsListItem> getSettingsListItems() {
        TraceLog.entryLog();
        List<SettingsListItem> settingsItemList = null;
        if (isAdded() && mParentListener != null) {
            settingsItemList = mParentListener.getAvailableSettingsListCategory();
            if (settingsItemList != null && !settingsItemList.isEmpty()) {
                for (SettingsListItem item : settingsItemList) {
                    switch (item.getListItemId()) {
                        case MediaConstants.SettingsCategoryId.BALANCE_FADE:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_balance_fade));
                            break;
                        case MediaConstants.SettingsCategoryId.EQUALIZER:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_equalizer));
                            break;
                        case MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_speed_adjusted_volume));
                            break;
                        case MediaConstants.SettingsCategoryId.SURROUND_SOUND:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_surround_sound));
                            break;
                        case MediaConstants.SettingsCategoryId.LOUDNESS:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_loudness));
                            break;
                        case MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_aux_volume_offset));
                            break;
                        case MediaConstants.SettingsCategoryId.AUTO_PLAY:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_auto_play));
                            break;
                        case MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_radio_off_with_door));
                            break;
                        case MediaConstants.SettingsCategoryId.AUTO_ON_RADIO:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_auto_on_radio));
                            break;
                        case MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .vf_text_header_sirius_xm_setup));
                            break;
                        case MediaConstants.SettingsCategoryId.RADIO_SETTINGS:
                            item.setListItemName(getResourceString(hmi.common.resources.R.string
                                    .vf_text_settings_radio_setup));
                            break;
                        case MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT:
                            item.setListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.vf_text_volume_adjustment));
                            break;
                        default:
                            TraceLog.log(Log.WARN, TAG, "Invalid category");
                            mLogUtility.warn(MediaHmiLogIds
                                    .MEDIA_HMI_SETTINGS_LIST_FRAG_GET_SETTINGS_LIST_ITMS_INVALD_CATEGORY);
                            break;
                    }
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getSettingsListItems Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_NOT_ATTACHED_GET_SETTINGS_LIST_ITMS,
                    mScrollDisplacement);
        }
        TraceLog.exitLog();
        return settingsItemList;
    }

    /**
     * @brief  Method to get the string.
     * @param  stringId : id of the string.
     * @return string : resource name.
     */
    @NonNull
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
        TraceLog.log(Log.INFO, TAG, "SettingsList Tune Enter");
        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_ENTER_BROWSE);
        if (isAdded() && mSettingsListAdapter != null
                && mSettingListRecyclerView.getLayoutManager() != null) {
            int cursorPosition = mSettingsListAdapter.getCursorItemPosition();
            boolean isCursorVisible = mSettingsListAdapter.getCursorVisibility();
            RecyclerView.ViewHolder viewHolder = mSettingListRecyclerView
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
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call when tune knob scroll to Left
     * @param stepSize : Rotated step size of tune knob.
     */
    public void cursorMoveUpList(int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SettingsList Tune Left");
        if (isAdded() && mSettingsListAdapter != null
                && mSettingListRecyclerView.getLayoutManager() != null) {
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mSettingListRecyclerView.getLayoutManager();
            int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
            int cursorPosition;
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            if (!mSettingsListAdapter.getCursorVisibility()) {
                if (mSettingsListItems != null && !mSettingsListItems.isEmpty()) {
                    cursorPosition = lastVisiblePosition;

                    while (cursorPosition >= MediaConstants.CONST_ZERO) {
                        int itemState = mSettingsListItems.get(cursorPosition).getListItemState();
                        if (itemState == MediaConstants.SettingsListState.DISABLED) {
                            cursorPosition--;
                        } else {
                            mSettingsListAdapter.setCursorItemPosition(cursorPosition);
                            mSettingsListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                            break;
                        }
                    }
                }
            } else {
                for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                    int delayMillis = i * DELAY_CURSOR_MOVE;
                    mCurrentStepSize = MediaConstants.ITEM_INVALID;
                    mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
                }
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
        TraceLog.log(Log.INFO, TAG, "SettingsList Tune Right");
        if (isAdded() && mSettingsListAdapter != null
                && mSettingListRecyclerView.getLayoutManager() != null) {
            LinearLayoutManager layoutManager = (LinearLayoutManager)
                    mSettingListRecyclerView.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
            int cursorPosition;
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            if (!mSettingsListAdapter.getCursorVisibility()) {
                if (mSettingsListItems != null && !mSettingsListItems.isEmpty()) {
                    cursorPosition = firstVisiblePosition;

                    while (cursorPosition < mSettingsListItems.size()) {
                        int itemState = mSettingsListItems.get(cursorPosition).getListItemState();
                        if (itemState == MediaConstants.SettingsListState.DISABLED) {
                            cursorPosition++;
                        } else {
                            mSettingsListAdapter.setCursorItemPosition(cursorPosition);
                            mSettingsListAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                            break;
                        }
                    }
                }
            } else {
                for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                    int delayMillis = i * DELAY_CURSOR_MOVE;
                    mCurrentStepSize = MediaConstants.SIZE_ONE;
                    mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to notify value from SettingsListAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mSettingsListAdapter != null) {
                mSettingsListAdapter.notifyDataSetChanged();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set cursor value of SettingsListAdapter.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mSettingsListItems = getSettingsListItems();
            if (mSettingsListAdapter != null) {
                mSettingsListAdapter.setCursorItemPosition(MediaConstants.INVALID_POSITION);
                mSettingsListAdapter.updateSettingsList(mSettingsListItems);
                mSettingListRecyclerView.smoothScrollToPosition(MediaConstants.INDEX_ZERO);
            } else {
                //Create adapter by passing setting item list.
                mSettingsListAdapter = new SettingListAdapter(mContext, mSettingsListItems, this);
                mSettingListRecyclerView.setAdapter(mSettingsListAdapter);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to remove cursor visibility
     */
    public void removeCursorVisibility() {
        TraceLog.entryLog();
        if (isAdded() && mSettingsListAdapter != null) {
            if (mSettingsListAdapter.getCursorVisibility()) {
                mSettingsListAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reset position of scrollView to zero
     */
    public void scrollViewResetPosition() {
        TraceLog.entryLog();
        if (isAdded() && mSettingListRecyclerView != null) {
            mSettingListRecyclerView.scrollToPosition(0);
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
        if (mSettingListRecyclerView != null) {
            if (mScrollListener != null) {
                mSettingListRecyclerView.removeOnScrollListener(mScrollListener);
            }
        }
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroy. Called when the fragment is no longer in use.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        mFragmentLog.logOnDestroy();
        if (mParentListener instanceof SettingsSinglePaneFragment) {
            ((SettingsSinglePaneFragment) mParentListener).onRemoveSettingsListFragment();
        }
        TraceLog.exitLog();
        super.onDestroy();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        TraceLog.entryLog();
        mFragmentLog.logOnDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        mParentListener = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "registerGlobalLayoutListener"  + mIsGlobalListenerRegistered);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_RGR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mOnGlobalLayoutListener != null && mSettingListRecyclerView != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mSettingListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SetLstFrg:registerGlobalLayoutListener is_null");
            TraceLog.log(Log.WARN, TAG, "registerGlobalLayoutListener is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globallayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "unregisterGlobalLayoutListener");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR);
        if (mOnGlobalLayoutListener != null && mSettingListRecyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR_ALIVE);
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_LIST_FRAG_UN_RGR_GBL_LAYOUT_LSNR_NEW);
                mViewTreeObserver = mSettingListRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SetLstFrg:UnregisterGlobalLayoutListener is_null");
            TraceLog.log(Log.WARN, TAG, "unRegisterGlobalLayoutListener is null");
        }
        TraceLog.exitLog();
    }
}
