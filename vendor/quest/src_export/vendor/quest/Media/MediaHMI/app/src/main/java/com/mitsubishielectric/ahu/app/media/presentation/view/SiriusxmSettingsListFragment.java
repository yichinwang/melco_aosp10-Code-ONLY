/**
 * @file        SiriusxmSettingsListFragment.java
 * @brief       This file contains the implementation of siriusxm settings list fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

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
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISiriusxmSettingsPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SiriusxmSettingsPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.SiriusxmSettingsListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmCommonViewUpdate;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.SettingsCallback;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief Implementation for SiriusxmSettingsListFragment class.
 *        SiriusxmSettingsListFragment contains the implementation
 *        all the siriusxm settings.
 */
public class SiriusxmSettingsListFragment extends MediaBaseFragment implements ListPageScrollerFragment
        .ScrollFragmentInteractionListener, ISiriusxmSettingsView, View.OnClickListener,
        ISiriusxmSettingsListItemClickListener, View.OnTouchListener,
        ScrollBarFragment.ScrollFragmentInteractionListener {
    /**
     * Variable to store the delay in handler
     */
    private static final long BLOCK_EXPLICIT_TIMER_DELAY = 200L;

    /**
     * Variable to store the Recycler view to implement siriusxm setting list.
     */
    private FastScrollRecyclerView mSiriusxmSettingListRecyclerView;

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     * Variable to store application context.
     */
    private Context mContext;

    /**
     * Variable to store siriusxm settings header text.
     */
    private TextView mTextSiriusSettingsHeader;

    /**
     * Variable to store ISiriusxmSettingsPresenter.
     */
    private ISiriusxmSettingsPresenter mSiriusxmSettingsPresenter;

    /**
     * Variable to store recycler view item scroll position.
     */
    private int mScrolledPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store adapter of Siriusxm settings list.
     */
    private SiriusxmSettingsListAdapter mSiriusxmSettingsListAdapter;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * String array to store items of setting list
     */
    private List<SiriusxmSettingsListItem> mSettingsList;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store the instance of callback.
     */
    private SettingsCallback mSettingsCallback;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store screenNavigation value.
     */
    private int mScreenNavigation = SiriusXmConstants.SIRIUSXM_INVALID_POSITION;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store global layout listener.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * @brief Constructor of SiriusxmSettingsListFragment.
     */
    public SiriusxmSettingsListFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmSettingsPresenter = new SiriusxmSettingsPresenterImpl(this);
        initBaseFragment(mSiriusxmSettingsPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Corresponding view object.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, Bundle
            savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_siriusxm_settings_list, container, false);
        mContext = view.getContext();
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        mSiriusxmSettingListRecyclerView = view.findViewById(R.id
                .recycler_view_holder_siriusxm_settings);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                    "Parent is not ISettingsView");
        }
        //Sonarqube code smell fix
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        addFragment(view);
        RelativeLayout mBackrelative = view.findViewById(R.id.relative_layout_back_button);
        mBackrelative.setOnClickListener(this);
        mTextSiriusSettingsHeader = view.findViewById(R.id.text_settings_item_title);
        mLinearLayoutManager = new LinearLayoutManager(getActivity());
        mSiriusxmSettingListRecyclerView = view.findViewById(R.id
                .recycler_view_holder_siriusxm_settings);
        mSiriusxmSettingListRecyclerView.setOnTouchListener(this);
        mSiriusxmSettingListRecyclerView.setLayoutManager(mLinearLayoutManager);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mSiriusxmSettingListRecyclerView, false);
        mSettingsList = getSettingsListItems();
        mSiriusxmSettingsListAdapter = new SiriusxmSettingsListAdapter(mSettingsList, this,
                this, mContext);
        mSiriusxmSettingListRecyclerView.setAdapter(mSiriusxmSettingsListAdapter);

        // Vertical ScrollBar initialization.
        scrollbarSettings();
        registerScrollbar();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mSiriusxmSettingListRecyclerView != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                            mSiriusxmSettingListRecyclerView);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mSiriusxmSettingListRecyclerView.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set scroll bar on view
     */
    private void scrollbarSettings() {
        // Vertical ScrollBar initialization.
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
                if ((MediaUtils.isSeven(mContext))) {
                    if (isAdded() && isVisible() && mSiriusxmSettingsListAdapter != null) {
                        mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                                        mSiriusxmSettingListRecyclerView
                                                .getLayoutManager(),
                                mSiriusxmSettingsListAdapter.getItemCount());
                    }
                } else {
                    if (isAdded()) {
                        if (mSiriusxmSettingsListAdapter != null) {
                            mScrollDisplacement = mScroll.onScrollComplete(mSiriusxmSettingListRecyclerView);
                            mScroll.updateUpDownVisibility(mLinearLayoutManager,
                                    mSiriusxmSettingsListAdapter.getItemCount());
                            mScrolledPosition = recyclerView.computeVerticalScrollOffset();
                            TraceLog.log(Log.INFO, TAG, "mScrolledPosition" + mScrolledPosition);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                    }
                }
            }
        };
        mSiriusxmSettingListRecyclerView.addOnScrollListener(mScrollListener);
    }

    /**
     * @brief Method to register scroll bar
     */
    private void registerScrollbar() {
        mGlobalLayoutListener = () -> {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mSiriusxmSettingListRecyclerView.computeVerticalScrollOffset();
                initializeScroll(initialPosition);
            } else {
                mListPageScrollerFragment.initialize(mSiriusxmSettingListRecyclerView.getHeight());
            }
            // removing OnGlobalLayoutListener to avoid continues call to this
            if (mSiriusxmSettingListRecyclerView != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                        mSiriusxmSettingListRecyclerView);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener,
                    mSiriusxmSettingListRecyclerView);
        }
    }

    /**
     * @brief  Method to initialize scroll bar
     * @param position : Initial position
     */
    private void initializeScroll(int position) {
        if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                    mScrollDisplacement, mSiriusxmSettingListRecyclerView);
        } else {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, position,
                    mSiriusxmSettingListRecyclerView);
            mScrollDisplacement = position;
        }
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view               : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        mTextSiriusSettingsHeader.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_settings_header));
        if (MediaUtils.isSeven(mContext) && mSettingsCallback != null) {
            mSettingsCallback.callback();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called in OncreateView to add fragment
      * @param view : Object of LayoutInflater.
     */

    public void addFragment(View view) {
        TraceLog.entryLog();
        RelativeLayout relativeLayout = view.findViewById(R.id.rleative_layout_back_container);
        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            relativeLayout.setVisibility(View.GONE);
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar_siriusxm_settings, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mSiriusxmSettingListRecyclerView.setFastScrollEnabled(false);
            mSiriusxmSettingListRecyclerView.setVerticalScrollBarEnabled(false);
        } else {
            relativeLayout.setVisibility(View.VISIBLE);
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar_siriusxm_settings, mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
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
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (isAdded()) {
                if (mLinearLayoutManager.findLastVisibleItemPosition()
                        - mLinearLayoutManager.findFirstVisibleItemPosition()
                        == mSiriusxmSettingListRecyclerView.getAdapter().getItemCount() - 1) {
                    mSiriusxmSettingListRecyclerView.smoothScrollToPosition(position);
                } else {
                    mSiriusxmSettingListRecyclerView.scrollToPosition(position);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                        "SettingListFragment not attached");
            }

        } else {
            mSiriusxmSettingListRecyclerView.stopScroll();
            mSiriusxmSettingListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mSiriusxmSettingsPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SETTTING_LIST);
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        Bundle bundle = getArguments();
        if (bundle != null) {
            int position = bundle.getInt(SiriusXmConstants.BUNDLE_SXM_MANGE_NOTIFICATION);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "position onResume" + position);
            mScreenNavigation = position;
            if (position == MediaConstants.ManageBtnClick.SPORTS
                    || position == MediaConstants.ManageBtnClick.ARTIST) {
                onClickSettingListItem(SiriusXmConstants.SiriusxmSettingsList.MANAGE_NOTIFICATIONS);
                getArguments().clear();
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "bundle null");
        }
        Handler handler = new Handler();
        handler.post(() -> {
            if (mContext != null) {
                ((MediaMainActivity) mContext).updateAlbumArt(null);
                ((MediaMainActivity) mContext).setVisibilityOfMediaActivityLinearLayout(View.VISIBLE);
            } else {
                TraceLog.log(Log.INFO, TAG, "onResume visibility not set");
            }
            if (isAdded() && getContext() != null) {
                ((MediaMainActivity) getContext()).updateAlbumArt(null);
            }
        });
    }

    /**
     * @brief Touch event listener for recycler view.
     * @param view        : which is indicate the click recycler view.
     * @param motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouch(mSelectedItemPosition);
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    @Override
    public void onTouch(int highlightPosition) {
        if (mLinearLayoutManager != null && mSiriusxmSettingsListAdapter != null) {
            mSiriusxmSettingsPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SETTTING_LIST);
            // Removing the highlighted position
            mSiriusxmSettingsListAdapter.updateHighlight();
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief  Method to get list of items in the siriusxm settings list.
     * @return List : Array of type SiriusxmSettingsListItem.
     */
    private List<SiriusxmSettingsListItem> getSettingsListItems() {
        TraceLog.entryLog();
        List<SiriusxmSettingsListItem> settingsItemList = null;
        if (isAdded()) {
            settingsItemList = mSiriusxmSettingsPresenter
                    .getAvailableSiriusxmSettingsListCategory();
            if (!settingsItemList.isEmpty()) {
                for (SiriusxmSettingsListItem item : settingsItemList) {
                    switch (item.getSxmSettingsListItemId()) {
                        case SiriusXmConstants.SiriusxmSettingsList.ACCOUNT_ALL_ACCESS:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.siriusxm_settings_list_account_all_access));
                            break;
                        case SiriusXmConstants.SiriusxmSettingsList.NOTIFICATIONS:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.siriusxm_settings_list_notification_text));
                            break;
                        case SiriusXmConstants.SiriusxmSettingsList.MANAGE_NOTIFICATIONS:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.siriusxm_settings_list_manage_notification_text));
                            break;
                        case SiriusXmConstants.SiriusxmSettingsList.BLOCK_EXPLICIT:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.siriusxm_settings_list_bock_explicit_text));
                            break;
                        case SiriusXmConstants.SiriusxmSettingsList.TUNE_START:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.siriusxm_settings_list_account_tune_start));
                            break;
                        case SiriusXmConstants.SiriusxmSettingsList.SIRIUSXM_HELP_SUPPORT:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.siriusxm_settings_list_account_help_and_support));
                            break;
                        default:
                            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                                    "getSettingsListItems :Invalid category");
                            break;
                    }
                }
            }
        }
        TraceLog.exitLog();
        return settingsItemList;
    }

    /**
     * @brief click event.
     * @param view : which is indicate the click item view.
     */
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.image_back_button || view.getId() == R.id.relative_layout_back_button) {
            mSiriusxmSettingsPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SETTINGS_FRAGMENT);
            mParentListener.onBackButtonSelected();
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                Fragment fragment = getParentFragment();
                if (fragment instanceof SettingsFragment) {
                    ((SettingsFragment) fragment).showHideMediaTab(true);
                }
            }
        }
    }

    /**
     * @brief Method to handle setting list function icon clicks. On clicking the settings item,
     *        it will be informed to the SettingList fragment to update the screen.
     * @param settingListItemIndex : Name of the setting list item
     */
    @Override
    public void onClickSettingListItem(int settingListItemIndex) {
        TraceLog.entryLog();
        if (isAdded()) {
            List<SiriusxmSettingsListItem> settingsItemList = mSiriusxmSettingsPresenter
                    .getAvailableSiriusxmSettingsListCategory();
            int itemId = settingsItemList.get(settingListItemIndex).getSxmSettingsListItemId();
            int itemState = settingsItemList.get(settingListItemIndex)
                    .getSxmSettingsListItemState();
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "onClickSettingListItem:" + itemId);
            if (itemState == MediaConstants.SettingsListState.ENABLED) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "screenNavigation" + mScreenNavigation);
                mParentListener.switchToSiriusxmSettingsItemFragment(itemId, mScreenNavigation);
            }
            mScreenNavigation = SiriusXmConstants.SIRIUSXM_INVALID_POSITION;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to handle the settings list items ON/OFF action.
     * @param settingListItemIndex : Index of the list item.
     * @param isChecked : True if ON or false if OFF.
     */
    @Override
    public void onListItemChecked(int settingListItemIndex, boolean isChecked) {
        TraceLog.entryLog();
        if (isAdded() && settingListItemIndex != MediaConstants.INVALID_POSITION) {
            List<SiriusxmSettingsListItem> settingsItemList = mSiriusxmSettingsPresenter
                    .getAvailableSiriusxmSettingsListCategory();
            int itemId = settingsItemList.get(settingListItemIndex).getSxmSettingsListItemId();
            int itemState = settingsItemList.get(settingListItemIndex)
                    .getSxmSettingsListItemState();
            if (itemState == MediaConstants.SettingsListState.ENABLED) {
                final Handler handler = new Handler();
                if (itemId == SiriusXmConstants.SiriusxmSettingsList.BLOCK_EXPLICIT) {
                    TraceLog.log(Log.INFO, TAG, "itemId is block exp");
                    //After 200ms api called for Block explicit.
                    handler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            new Thread(() -> {
                                TraceLog.log(Log.INFO, TAG, "Runnable thread started");
                                mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_BLOCK_EXPLICIT_THREAD_STARTED);
                                changeListItemStatus(itemId, isChecked);
                            }).start();
                        }
                    }, BLOCK_EXPLICIT_TIMER_DELAY);
                } else {
                    changeListItemStatus(itemId, isChecked);
                }
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "onListItemChecked :Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to turn ON/OFF the items in settings list.
     * @param itemId : Id of the list item
     * @param isChecked : True or false.
     */
    private void changeListItemStatus(int itemId, boolean isChecked) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_CHECK_LIST_ITEM_STATUS, isChecked);
        TraceLog.log(Log.INFO, TAG, "changeListItemStatus entered");
        switch (itemId) {
            case SiriusXmConstants.SiriusxmSettingsList.NOTIFICATIONS:
                changeNotificationsStatus(isChecked);
                break;

            case SiriusXmConstants.SiriusxmSettingsList.BLOCK_EXPLICIT:
                changeBlockExplicitStatus(isChecked);
                break;

            case SiriusXmConstants.SiriusxmSettingsList.TUNE_START:
                changeTuneStartStatus(isChecked);
                break;

            default:
                mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                        "changeListItemStatus :Invalid category");
                break;
        }
    }

    /**
     * @brief Method to set the tuner atatus
     * @param isChecked : True for ON and false for OFF.
     */
    private void changeTuneStartStatus(boolean isChecked) {
        mParentListener.setTuneStart(isChecked);
    }

    /**
     * @brief Method to set the block explicit status.
     * @param isChecked : True for ON and false for OFF.
     */
    private void changeBlockExplicitStatus(boolean isChecked) {
        TraceLog.log(Log.INFO, TAG, "changeBlockExplicitStatus entered" + isChecked);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_CHANGE_BLOCK_EXPLICIT_STATUS, isChecked);
        mParentListener.setBlockExplicit(isChecked);
    }

    /**
     * @brief Method to set the notification status.
     * @param isChecked : True for ON and false for OFF.
     */
    private void changeNotificationsStatus(boolean isChecked) {
        if (isChecked) {
            mParentListener.setAllNotifications(SiriusxmConstants.AlertNotifications.ENABLE);
        } else {
            mParentListener.setAllNotifications(SiriusxmConstants.AlertNotifications.DISABLE);
        }
    }

    /**
     * @brief  Method to get the tuner status.
     * @return boolean : Returns true or false.
     */
    public boolean getTuneStartStatus() {
        return mParentListener.getTuneStartStatus();
    }

    /**
     * @brief  Method to get the subscription status.
     * @return int : Status of the subscription
     */
    public int getSubscriptionStatus() {
        return mParentListener.getSubscriptionStatus();
    }

    /**
     * @brief  Method to get the subscription status from HMI.
     * @return int : Status of the subscription
     */
    public int getSubscriptionStatusFromHmiData() {
        return mParentListener.getSubscriptionStatusFromHmi();
    }

    /**
     * @brief  Method to get the block explicit status.
     * @return boolean : Returns true or false.
     */
    public boolean getBlockExplicitStatus() {
        return mParentListener.getBlockExplicitStatus();
    }

    /**
     * @brief  Method to get the tuner status.
     * @return int : Returns api call status.
     */
    public int getTuneStart() {
        return mParentListener.getTuneStart();
    }

    /**
     * @brief  Method to get the block explicit status.
     * @return int : Returns api call status.
     */
    public int getBlockExplicit() {
        return mParentListener.getBlockExplicit();
    }

    /**
     * @brief Method to set the block explicit status from service.
     * @param status : True if success or false if failed.
     */
    public void notifyFamilySafe(boolean status) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_BLOCK_EXPLICIT_STATUS, status);
        TraceLog.log(Log.INFO, TAG, "notifyFamilySafe" + status);
        if (mSiriusxmSettingsListAdapter != null) {
            mSiriusxmSettingsListAdapter.notifyFamilySafe(status);
        }
    }

    /**
     * @brief Method to set the tune start status.
     * @param status : True if success.
     */
    public void notifyTuneStart(boolean status) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_TUNE_START_STATUS, status);
        if (mSiriusxmSettingsListAdapter != null) {
            mSiriusxmSettingsListAdapter.notifyTuneStart(status);
        }
    }

    /**
     * @brief Method to show popup.
     */
    public void showSubscriptionModal() {
        mParentListener.showSubscriptionModal();
    }

    /**
     * @brief  This method will receive all notification event.
     * @param  notificationStatus : The notification are enabled or not.
     */
    public void onNotifyAllNotificationStatus(boolean notificationStatus) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_ALL_NOTIFICATION_STATUS, notificationStatus);
        if (mSiriusxmSettingsListAdapter != null) {
            mSiriusxmSettingsListAdapter.onNotifyAllNotificationStatus(notificationStatus);
        }
    }

    /**
     * @brief  This method will receive all notification event.
     * @param  subscriptionStatus : The subscription status.
     */
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_SUBSCRIPTION_STATUS, subscriptionStatus);
        if (mSiriusxmSettingsListAdapter != null) {
            mSiriusxmSettingsListAdapter.onNotifySubscriptionStatusChange(subscriptionStatus);
        }
    }

    /**
     * @brief  Method used to get all notifications.
     * @return int : Status of the notification.
     */
    public int getAllNotifications() {
        return mParentListener.getAllNotifications();
    }

    /**
     * @brief  Method used to set scroll postion.
     */
    public void setScrollPosition() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "setScrollPosition"
                + mScrolledPosition);
        if (mScrolledPosition != SiriusXmConstants.SIRIUSXM_INVALID_POSITION) {
            mSiriusxmSettingListRecyclerView.smoothScrollToPosition(mScrolledPosition);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set all notification status from Hmidata.
     * @return boolean :True or False.
     */
    public boolean getAllNotificationStatus() {
        return mParentListener.getAllNotificationStatus();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        if (mIsFirstTimeScrolled && mSiriusxmSettingsPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_SETTTING_LIST) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_LIST_TUNEKNOB_BROWSEENTER_ENTRY,
                    mSelectedItemPosition);
            //Item selection
            if (mSelectedItemPosition != MediaConstants.ITEM_INVALID) {
                View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
                RelativeLayout rootView = itemView.findViewById(R.id
                        .relative_layout_siriusxm_settings_list_item);
                rootView.performClick();
                rootView.setPressed(true);
                new Handler().postDelayed(() -> rootView.setPressed(false), 100);
                int type = MediaConstants.CONST_ZERO;
                if (mSettingsList.get(mSelectedItemPosition).getItemType() != MediaConstants.ITEM_INVALID) {
                    type = mSettingsList.get(mSelectedItemPosition).getItemType();
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Item type is invalid");
                }
                if (type == SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_ACCOUNT_ACCESS
                        && getSubscriptionStatus() != SiriusxmConstants.SubscriptionStatus.SUBSCRIBED) {
                    mParentListener.showSubscriptionModal();
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                            "onTuneKnobBrowseEnter :inside default method");
                }
            }
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }

        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right action in super category fragment");
        if (mSiriusxmSettingsPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SETTTING_LIST) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_LIST_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
            // Change the selected list item position up.
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "Tune knob scroll right action not required:"
                            + mSiriusxmSettingsPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (mSettingsList != null
                && !mSettingsList.isEmpty() && mSiriusxmSettingsListAdapter != null) {
            if (mSelectedItemPosition < mLinearLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mLinearLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (mSelectedItemPosition > mSettingsList.size() - 1) {
                    mSelectedItemPosition = mSettingsList.size() - 1;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_LIST_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSiriusxmSettingListRecyclerView.post(() -> {
                mSiriusxmSettingListRecyclerView.smoothScrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "list item selection not updated");
        }

    }

    /**
     * @brief Method to highlight list items of setting list fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSiriusxmSettingsListAdapter != null) {
            mSiriusxmSettingsListAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mSiriusxmSettingsPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SETTTING_LIST) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_LIST_TUNEKNOB_LEFT_STEPSIZE, stepSize);
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "Tune knob scroll left action not required:" + mSiriusxmSettingsPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (mSettingsList != null
                && !mSettingsList.isEmpty() && mSiriusxmSettingsListAdapter != null) {
            if (mSelectedItemPosition < mLinearLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mLinearLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mLinearLayoutManager.findLastVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = MediaConstants.CONST_ZERO;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_LIST_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSiriusxmSettingListRecyclerView.post(() -> {
                mSiriusxmSettingListRecyclerView.smoothScrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SETTINGS_LIST_FRAGMENT_ON_CLICK_SETTINGS,
                    "list item selection not updated");
        }
    }

    /**
     * @brief Method to notify siriusxm settings list fragment selected.
     */
    public void onPageSelected() {
        if (mSiriusxmSettingsPresenter != null) {
            mSiriusxmSettingsPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SETTTING_LIST);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Current Fragment : "
                    + MediaConstants.FragmentsTag.SXM_SETTTING_LIST);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "SiriusxmSettingsPresenter is null ");
        }
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        if (isAdded() && getContext() != null) {
            ((MediaMainActivity) getContext()).updateAlbumArt(null);
        }
    }

    /**
     * @brief Method to notify Siriusxm settings list fragment unselected.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext)) {
            if (getFragmentManager() != null) {
                getFragmentManager().popBackStack();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify the settings item when the service is connected
     */
    public void notifyItemChange() {
        TraceLog.entryLog();
        if (mSiriusxmSettingsListAdapter != null) {
            mSiriusxmSettingsListAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize the callback.
     * @param callBack : call back for Settings fragment.
     */
    public void setCallBack(SettingsCallback callBack) {
        mSettingsCallback = callBack;
    }
}