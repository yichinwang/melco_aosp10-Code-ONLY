/**
 * @file        SiriusxmNotificationFragment.java
 * @brief       This file contains the implementation of siriusxm manage
 *              notification settings list fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager.FragmentId.SIRIUSXM_NOTIFICATION_FRAG;

import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.FrameLayout;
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
import com.mitsubishielectric.ahu.app.media.common.utilities.IPopupLifecycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.SiriusxmSettingsListItem;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.CommonPopupPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class contains the implementation of SiriusxmNotificationFragment.
 *        It contains the various notifications associated with siriusxm.
 */
public class SiriusxmNotificationFragment extends MediaBaseFragment implements android.view.View.OnClickListener,
        ISiriusxmSettingsView, android.view.View.OnTouchListener, ScrollBarFragment
                .ScrollFragmentInteractionListener, IPopupLifecycleManager {

    /**
     * Variable to store the Recycler view to implement siriusxm setting list.
     */
    private FastScrollRecyclerView mSiriusxmNotificationListRecyclerView;

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     *  Variable to store siriusxm settings header text.
     */
    private TextView mTextNotificationHeader;

    /**
     * Variable to store object of ScrollBarFragment.
     */
    private ScrollBarFragment mScrollerFragment;

    /**
     * Variable to store application context.
     */
    private Context mContext;

    /**
     * Variable to store adapter of Siriusxm settings list.
     */
    private SiriusxmNotificationAdapter mSiriusxmNotificationAdapter;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * String array to store items of notification list.
     */
    private List<SiriusxmSettingsListItem> mNotificationItemList = new ArrayList<>();

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store lastly click item time.
     */
    private long mTimeTakenLastClick = SiriusxmConstants.ZERO_VALUE;

    /**
     * Variable to stop unwanted back button press while navigating to other screen.
     */
    private boolean mIsbackClickSuppressed;

    /**
     * Variable to hod presenter instance.
     */
    private CommonPopupPresenter mCommonPopupPresenter;

    /**
     * Variable to hold back button instance.
     */
    private RelativeLayout mBtnBackButton;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;

    /**
     * Variable to store whether HK register status.
     */
    private boolean mRegisterStatus;


    /**
     * @brief Constructor for SiriusxmNotificationFragment.
     */
    public SiriusxmNotificationFragment() {
        mCommonPopupPresenter = new CommonPopupPresenter(this);
        initBaseFragment(mCommonPopupPresenter);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;

        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "Fragment not an instance of IsettingsView");
        }
        // Empty constructor required.
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Corresponding view object.
     */
    @Nullable
    @Override
    public android.view.View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                                          @Nullable Bundle savedInstanceState) {
        android.view.View view;
        view = inflater.inflate(R.layout.fragment_siriusxm_notifications, container, false);
        mContext = view.getContext();
        //Method to set current fragment in Lifecycle manager.
        PopupLifeCycleManager.getInstance().setCurrentFragment(SIRIUSXM_NOTIFICATION_FRAG);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mSiriusxmNotificationListRecyclerView = view.findViewById(R.id
                .recycler_view_holder_siriusxm_manage_notifications);
        mTextNotificationHeader = view.findViewById(R.id.text_settings_item_title);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "Fragment not an instance of IsettingsView");
        }
        mLinearLayoutManager = new LinearLayoutManager(getActivity());
        mSiriusxmNotificationAdapter = new SiriusxmNotificationAdapter(getNotificationItemList(), this);
        mSiriusxmNotificationListRecyclerView.setLayoutManager(mLinearLayoutManager);
        mSiriusxmNotificationListRecyclerView.setOnTouchListener(this);
        FrameLayout scrollLayout = view.findViewById(R.id.frame_layout_scroll_bar_siriusxm_settings);
        mSiriusxmNotificationListRecyclerView.setAdapter(mSiriusxmNotificationAdapter);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mSiriusxmNotificationListRecyclerView, false);
        mNotificationItemList = getNotificationItemList();

        if (MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            mScrollerFragment = new ScrollBarFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar_siriusxm_settings, mScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mScrollerFragment.addScrollFragmentInteractionListener(this);

            mSiriusxmNotificationListRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                            mSiriusxmNotificationAdapter.getItemCount());
                }
            });

            if (getActivity() != null) {
                Fragment fragment = getActivity().getSupportFragmentManager()
                        .findFragmentByTag(MediaFragment.class.getSimpleName());
                if (fragment instanceof MediaFragment) {
                    ((MediaFragment) fragment).showHideMediaTab(false);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                        "getActivity() is null");
            }
        }

        mBtnBackButton = view.findViewById(R.id.relative_layout_back_button);
        if (mNotificationItemList != null) {
            SiriusxmUtils.checkAndHideScrollBar(mContext, mNotificationItemList.size(),
                    scrollLayout, mSiriusxmNotificationListRecyclerView);
        }
        mBtnBackButton.setOnClickListener(this);
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
        manageHkSubscription();
        PopupLifeCycleManager.getInstance().setCurrentFragment(SIRIUSXM_NOTIFICATION_FRAG);
        hideMediaTab();
        if (mParentListener != null) {
            mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Current Fragment: "
                    + MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
            Bundle bundle = getArguments();
            if (bundle != null) {
                int position = bundle.getInt(SiriusXmConstants.BUNDLE_SXM_MANGE_NOTIFICATION);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "position onResume" + position);
                if (position == MediaConstants.ManageBtnClick.SPORTS) {
                    PopupLifeCycleManager.getInstance().register(this);
                    switchToMangeSportsNotification();
                } else if (position == MediaConstants.ManageBtnClick.ARTIST) {
                    PopupLifeCycleManager.getInstance().register(this);
                    switchToMangeArtistAndSongNotification();
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                            "onResume :invalid position");
                }
                getArguments().clear();
            }
        }
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch manage screen of artist and song.
     */
    public void switchToMangeArtistAndSongNotification() {
        TraceLog.entryLog();
        mParentListener.switchToSiriusxmNotificationItemFragment(
                SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_ARTIST_SONG_NOTIFICATION);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch sports notification manage screen.
     */
    public void switchToMangeSportsNotification() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                "switchToMangeSportsNotification method called");
        mParentListener.switchToSiriusxmNotificationItemFragment(
                SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_SPORTS_NOTIFICATION);
        TraceLog.exitLog();
    }


    /**
     * @brief Called immediately after onCreateView.
     * @param view : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull android.view.View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mTextNotificationHeader.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string
                        .siriusxm_settings_list_manage_notification_text));
    }

    /**
     * @brief This method will receive all  artist and song notification event.
     * @param  areArtistSongAlertsEnabled : The notification are enabled or not.
     */
    public void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) {
        if (mSiriusxmNotificationAdapter != null) {
            mSiriusxmNotificationAdapter.onNotifyAllArtistSongAlertStatus(areArtistSongAlertsEnabled);
        }
    }

    /**
     * @brief This method will receive all sports notification event.
     * @param  sportAlertsEnabled : The notification are enabled or not.
     */
    public void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) {
        if (mSiriusxmNotificationAdapter != null) {
            mSiriusxmNotificationAdapter.onNotifyAllSportsTeamAlertStatus(sportAlertsEnabled);
        }
    }

    /**
     * @brief Method to get sports notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    public boolean getAllSportsAlertStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mParentListener.getAllSportsAlertStatus();
    }

    /**
     * @brief Method to get artist notification status from hmi data.
     * @return boolean : Status where the alert is enabled or disabled.
     */
    public boolean getAllArtistAlertStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mParentListener.getAllArtistAlertStatus();
    }

    /**
     * Android lifecycle onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        manageHkUnsubscription();
        TraceLog.exitLog();
    }

    /**
     * Android lifecycle onDestroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        if (mParentListener != null) {
            mParentListener.removeCoachingPopup();
        }
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
        PopupLifeCycleManager.getInstance().unRegister(this);
        mRegisterStatus = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get list of items in the siriusxm manage notification list.
     * @return List : Array of type SiriusxmSettingsListItem.
     */
    private List<SiriusxmSettingsListItem> getNotificationItemList() {
        TraceLog.entryLog();
        List<SiriusxmSettingsListItem> notificationItemList = null;
        if (isAdded()) {
            notificationItemList = mParentListener
                    .getAvailableNotificationSettings();
            if (!notificationItemList.isEmpty()) {
                for (SiriusxmSettingsListItem item : notificationItemList) {
                    switch (item.getSxmSettingsListItemId()) {
                        case SiriusXmConstants.SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.media_siriusxm_artist_and_song_notification_text));
                            break;
                        case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_ARTIST_SONG_NOTIFICATION:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string
                                            .siriusxm_settings_list_manage_artist_song_notifications));
                            break;
                        case SiriusXmConstants.SiriusxmNotificationSettings.SPORTS_NOTIFICATION:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.media_siriusxm_sports_notification_text));
                            break;
                        case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_SPORTS_NOTIFICATION:
                            item.setSxmSettingsListItemName(MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R
                                            .string.siriusxm_settings_list_manage_sports_notifications));
                            break;
                        default:
                            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                                    "getNotificationItemList :Invalid category");
                            break;
                    }
                }
            }
        }
        return notificationItemList;
    }

    /**
     * @brief click event.
     * @param view : which is indicate the click item view.
     */
    @Override
    public void onClick(android.view.View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.relative_layout_back_button && (getFragmentManager() != null)
                && !mIsbackClickSuppressed) {
            manageBackBtnPress();
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
            PopupLifeCycleManager.getInstance().unRegister(this);
            mRegisterStatus = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify siriusxm notification fragment selected.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Current Fragment : "
                    + MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "ParentListener is null ");
        }
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        hideMediaTab();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Siriusxm notification fragment unselected.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (getFragmentManager() != null && !getFragmentManager().isStateSaved()) {
            getFragmentManager().popBackStack();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To show/hide the media tab with delay.
     */
    private void hideMediaTab() {
        if (getActivity() != null) {
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                // Disable pager swipe.
                disablePagerSwipe();
            }
        } else {
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (getActivity() != null) {
                    // Disable pager swipe.
                    if (MediaUtils.isEightPointFour(mContext)
                            || MediaUtils.isTenPointOneL(mContext)) {
                        disablePagerSwipe();
                    }
                }
            }, MediaConstants.DELAY_MEDIA_TAB);
        }
    }

    /**
     * @brief Method to disable pager swipe.
     */
    private void disablePagerSwipe() {
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "disablePagerSwipe :getActivity() is null");
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        if (mParentListener != null) {
            if (mIsFirstTimeScrolled && mParentListener.getCurrentFragment()
                    == MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_TUNEKNOB_BROWSEENTER_ENTRY);
                if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                    //Item selection
                    android.view.View itemView = mLinearLayoutManager.findViewByPosition(mSelectedItemPosition);
                    RelativeLayout rootView = itemView.findViewById(R.id
                            .relative_layout_siriusxm_settings_list_item);
                    rootView.performClick();
                    rootView.setPressed(true);
                    new Handler().postDelayed(() -> rootView.setPressed(false), 100);
                }
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right action in super category fragment");
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
                // Change the selected list item position up.
                changeListItemPositionUp(stepSize);
            } else {
                // Event of scroll right.
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                        "Tune knob scroll right action not required:"
                                + mParentListener.getCurrentFragment());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (mNotificationItemList != null
                && !mNotificationItemList.isEmpty() && mSiriusxmNotificationAdapter != null) {
            if (mSelectedItemPosition < mLinearLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mLinearLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (mSelectedItemPosition > mNotificationItemList.size() - 1) {
                    mSelectedItemPosition = mNotificationItemList.size() - 1;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSiriusxmNotificationListRecyclerView.post(() -> {
                mSiriusxmNotificationListRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "list item selection not updated");
        }

    }

    /**
     * @brief Method to highlight list item in notification fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSiriusxmNotificationAdapter != null) {
            mSiriusxmNotificationAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_TUNEKNOB_LEFT_STEPSIZE, stepSize);
                changeListItemPositionDown(stepSize);
            } else {
                // Event of scroll left.
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                        "Tune knob scroll left action not required:"
                                + mParentListener.getCurrentFragment());
            }
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (mNotificationItemList != null
                && !mNotificationItemList.isEmpty() && mSiriusxmNotificationAdapter != null) {
            if (mSelectedItemPosition < mLinearLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mLinearLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mLinearLayoutManager.findLastVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = MediaConstants.CONST_ZERO;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSiriusxmNotificationListRecyclerView.post(() -> {
                mSiriusxmNotificationListRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "list item selection not updated");
        }
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    public void onTouch(int highlightPosition) {
        if (mLinearLayoutManager != null && mSiriusxmNotificationAdapter != null) {
            mSiriusxmNotificationAdapter.updateHighlight();
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "onTouch :Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief Touch event listener for recycler view.
     * @param view        : Indicate the click recycler view.
     * @param motionEvent : Motion of touch.
     * @return boolean : Status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(android.view.View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouch(mSelectedItemPosition);
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param position : Scroll bar scroll position.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        mSiriusxmNotificationListRecyclerView.stopScroll();
        mSiriusxmNotificationListRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        TraceLog.exitLog();
    }

    /**
     * @brief Implementation of SiriusxmNotificationAdapter class.
     */
    class SiriusxmNotificationAdapter extends RecyclerView.Adapter<SiriusxmNotificationAdapter
            .SiriusxmNotificationViewHolder> {
        /**
         * String array to store items of manage notifications item list.
         */
        private List<SiriusxmSettingsListItem> mSiriusxmNotificationList;

        /**
         * Variable to store Artist alert status.
         */
        private boolean mArtistAlertStatus;

        /**
         * Variable to store sports alert status.
         */
        private boolean mSportsAlertstatus;

        /**
         * Variable to store SiriusxmNotificationFragment.
         */
        private SiriusxmNotificationFragment mSiriusxmNotificationFragment;

        /**
         * Variable to store selected item position.
         */
        private int mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;

        /**
         * Variable to store a flag value to check if TuneKnob is enabled or not.
         */
        private boolean mIsTuneKnobEnabled = false;

        /**
         * @brief Constructor for SiriusxmNotificationAdapter class.
         * @param siriusxmNotificationList : Array of type SiriusxmSettingsListItem.
         */
        public SiriusxmNotificationAdapter(List<SiriusxmSettingsListItem> siriusxmNotificationList,
                                           SiriusxmNotificationFragment siriusxmNotificationFragment) {
            mSiriusxmNotificationList = ((List) ((ArrayList) siriusxmNotificationList).clone());
            if (mParentListener != null) {
                mParentListener.getSportsNotificationStatus();
                mParentListener.getArtistSongNotificationStatus();
                mSiriusxmNotificationFragment = siriusxmNotificationFragment;
                mSportsAlertstatus = mSiriusxmNotificationFragment.getAllSportsAlertStatus();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_SPORTS_ALERT_STATUS, mSportsAlertstatus);
                mArtistAlertStatus = mSiriusxmNotificationFragment.getAllArtistAlertStatus();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_ARTIST_ALERT_STATUS, mArtistAlertStatus);
            }
        }

        /**
         * @brief Called when a new siriusxm manage notification list item need to be created.
         * @param  parent : Parent view group.
         * @param  viewType : view type of the new list.
         * @return SiriusxmNotificationViewHolder : Returns a new SiriusxmNotificationViewHolder object.
         */
        @NonNull
        @Override
        public SiriusxmNotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int
                viewType) {
            android.view.View view;
            switch (viewType) {
                case SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_NORMAL:
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                            .siriusxm_setting_list_item_normal, parent, false);
                    break;

                case SiriusXmConstants.SiriusxmSettingsItemType.SETTINGS_TYPE_BUTTON:
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                            .fragment_siriusxm_settings_one_button, parent, false);
                    break;

                default:
                    view = LayoutInflater.from(parent.getContext()).inflate(R.layout
                            .siriusxm_setting_list_item_normal, parent, false);
                    break;
            }
            return new SiriusxmNotificationViewHolder(view);
        }

        /**
         * @brief Called to display the data in the siriusxm manage notifications list item.
         * @param holder : Instance of the siriusxm notifications list for the corresponding list item.
         * @param position : Position of the current list item.
         */
        @Override
        public void onBindViewHolder(@NonNull SiriusxmNotificationViewHolder holder, int position) {
            if (position > MediaConstants.INVALID_POSITION) {
                int itemId = mSiriusxmNotificationList.get(position).getSxmSettingsListItemId();
                if (itemId != MediaConstants.INVALID_POSITION) {
                    switch (itemId) {
                        case SiriusXmConstants.SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION:
                            holder.mTextViewSettingListItemsName.setText(mSiriusxmNotificationList
                                    .get(position).getSxmSettingsListItemName());
                            enableCheckBox(holder, mArtistAlertStatus);
                            break;
                        case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_ARTIST_SONG_NOTIFICATION:
                            holder.mTextViewSettingListItemsName.setText(mSiriusxmNotificationList.get(position)
                                    .getSxmSettingsListItemName());
                            break;
                        case SiriusXmConstants.SiriusxmNotificationSettings.SPORTS_NOTIFICATION:
                            holder.mTextViewSettingListItemsName.setText(mSiriusxmNotificationList.get(position)
                                    .getSxmSettingsListItemName());
                            enableCheckBox(holder, mSportsAlertstatus);
                            break;
                        case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_SPORTS_NOTIFICATION:
                            holder.mTextViewSettingListItemsName.setText(mSiriusxmNotificationList.get(position)
                                    .getSxmSettingsListItemName());
                            break;
                        default:
                            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                                    "onBindViewHolder :Inside default");
                            break;
                    }
                    // Checking selected item for highlighting items - TuneKnob
                    holder.updateTuneKnob(position, mSelectedItemPosition, mIsTuneKnobEnabled);
                }
            }
        }

        /**
         * @brief Method to enable checkbox
         * @param holder : Instance of SiriusxmNotificationViewHolder.
         * @param alertStatus : Alert status of notification
         */
        private void enableCheckBox(@NonNull SiriusxmNotificationViewHolder holder, boolean alertStatus) {
            holder.mCheckBox.setChecked(alertStatus);
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                setCheckBoxBackground(holder);
            }
            holder.enableCheckListener();
        }

        /**
         * @brief Function which returns the total list item count.
         * @return int : Returns the total list count.
         */
        @Override
        public int getItemCount() {
            return mSiriusxmNotificationList.size();
        }

        /**
         * @brief Method to set checkbox background.
         * @param holder : Instance of SiriusxmNotificationViewHolder.
         */
        private void setCheckBoxBackground(SiriusxmNotificationViewHolder holder) {
            holder.mLinearLayoutListImageContainer.setSelected(holder.mCheckBox.isChecked());
        }

        /**
         * @brief: Function returns the view type.
         * @param  position : Position of the view type.
         * @return int : View type.
         */
        @Override
        public int getItemViewType(int position) {
            int type = MediaConstants.CONST_ZERO;
            if (mSiriusxmNotificationList.get(position).getItemType() != MediaConstants.ITEM_INVALID) {
                type = mSiriusxmNotificationList.get(position).getItemType();
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Type is invalid");
            }
            return type;
        }

        /**
         * @brief This method will receive all  artist and song notification event.
         * @param  areArtistSongAlertsEnabled : The notification are enabled or not.
         */
        public void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) {
            mArtistAlertStatus = areArtistSongAlertsEnabled;
            notifyItemChanged(SiriusXmConstants.SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION);
        }

        /**
         * @brief This method will receive all sports notification event.
         * @param  sportAlertsEnabled : The notification are enabled or not.
         */
        public void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) {
            mSportsAlertstatus = sportAlertsEnabled;
            notifyItemChanged(SiriusXmConstants.SiriusxmNotificationSettings.SPORTS_NOTIFICATION);
        }

        /**
         * @brief Method for updating the selected list item.
         * @param position : selected list position.
         */
        public void updateSelectedListItem(int position) {
            mSelectedItemPosition = position;
            mIsTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
            notifyDataSetChanged();
        }

        /**
         * @brief Method for updating the highlight of list item.
         */
        public void updateHighlight() {
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                notifyItemChanged(mSelectedItemPosition);
                mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            }
        }

        /**
         * @brief This is the view holder class for siriusxm manage notifications setting list.
         */
        public class SiriusxmNotificationViewHolder extends CommonRecyclerViewHolder {

            /**
             * R1TextView to text of settings list item.
             */
            private TextView mTextViewSettingListItemsName;

            /**
             * Instance of parent relative layout.
             */
            private RelativeLayout mParentLayout;

            /**
             * Variable to store checkbox.
             */
            private CheckBox mCheckBox;

            /**
             * Variable to store LinearLayout layout.
             */
            private LinearLayout mLinearLayoutListImageContainer;

            /**
             * @brief Constructor for SiriusxmNotificationViewHolder.
             * @param itemView : variable to hold view.
             */
            public SiriusxmNotificationViewHolder(android.view.View itemView) {
                super(itemView);
                mTextViewSettingListItemsName = itemView.findViewById(R.id
                        .text_view_siriusxm_setting_item_name);
                mLinearLayoutListImageContainer = itemView.findViewById(R.id.linear_layout_siriusxm_list_image);
                mParentLayout = itemView.findViewById(R.id.relative_layout_siriusxm_settings_list_item);
                setRootView(mParentLayout);
                mParentLayout.setOnClickListener(v -> {
                    int position = getAdapterPosition();
                    mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                            "SiriusxmNotificationViewHolder position" + position);
                    if (isAdded()) {
                        if (mParentListener != null) {
                            List<SiriusxmSettingsListItem> settingsItemList = mParentListener
                                    .getAvailableNotificationSettings();
                            int itemId = settingsItemList.get(position).getSxmSettingsListItemId();
                            int itemState = settingsItemList.get(position)
                                    .getSxmSettingsListItemState();
                            if (itemState == MediaConstants.SettingsListState.ENABLED) {
                                PopupLifeCycleManager.getInstance().register(SiriusxmNotificationFragment.this);
                                mParentListener.switchToSiriusxmNotificationItemFragment(itemId);
                            }
                        }
                        // CACDF-30042 : Artists & Songs, Sports notifications options does not get
                        // enabled/disabled sometimes.
                        enableNotifications(position);
                        mIsbackClickSuppressed = true;
                        new Handler().postDelayed(() -> mIsbackClickSuppressed = false,
                                SiriusXmConstants.SIRIUSXM_CLICK_DELAY);
                    }
                });

                mCheckBox = itemView.findViewById(R.id.custom_checkbox);
                if (mCheckBox != null) {
                    mCheckBox.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.selector_r1checkbox));
                    mCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                        checkedChanged(isChecked);
                    });
                }
            }

            /**
             * brief : Method to enable artist/song, sports notification
             * @param adapterPosition : Adapter position
             */
            public void enableNotifications(int adapterPosition) {
                if ((adapterPosition == SiriusXmConstants.SiriusxmNotificationSettings.ARTIST_SONG_NOTIFICATION
                        || adapterPosition == SiriusXmConstants.SiriusxmNotificationSettings.SPORTS_NOTIFICATION)
                        && mCheckBox != null) {
                    mCheckBox.setChecked(!mCheckBox.isChecked());
                    if (MediaUtils.isEightPointFour(mContext)
                            || MediaUtils.isTenPointOneL(mContext)) {
                        mLinearLayoutListImageContainer.setSelected(mCheckBox.isChecked());
                    }
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                            "enableNotifications :item not found");
                }
            }

            /**
             * @brief Method to handle settings list items ON/OFF case.
             * @param isChecked : Variable to store checkbox is checked or not.
             */
            private void checkedChanged(boolean isChecked) {
                if (mParentListener != null) {
                    if (getAdapterPosition() == SiriusXmConstants.SiriusxmNotificationSettings
                            .ARTIST_SONG_NOTIFICATION) {
                        if (isChecked) {
                            mParentListener.enablArtistAndSongAlertAll(SiriusxmConstants
                                    .AlertNotifications.ENABLE);
                        } else {
                            mParentListener.enablArtistAndSongAlertAll(SiriusxmConstants
                                    .AlertNotifications.DISABLE);
                        }
                    } else if (getAdapterPosition() == SiriusXmConstants.SiriusxmNotificationSettings
                            .SPORTS_NOTIFICATION) {
                        if (isChecked) {
                            mParentListener.enableSportsAlert(SiriusxmConstants
                                    .AlertNotifications.ENABLE);
                        } else {
                            mParentListener.enableSportsAlert(SiriusxmConstants
                                    .AlertNotifications.DISABLE);
                        }
                    } else {
                        mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                                "checkedChanged :case not handled");
                    }
                }
            }

            /**
             * @brief Method to enable the toggle button click.
             */
            private void enableCheckListener() {
                TraceLog.entryLog();
                mCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    checkedChanged(isChecked);
                });
                TraceLog.exitLog();
            }
        }
    }

    /**
     * @brief Method to execute back btn action.
     */
    private void manageBackBtnPress() {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SETTTING_LIST);
            if (MediaUtils.isSeven(mContext)) {
                getFragmentManager().popBackStack();
            } else if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                if (SystemClock.elapsedRealtime() - mTimeTakenLastClick
                        < SiriusXmConstants.SIRIUSXM_TIMER_INTERVAL) {
                    TraceLog.log(Log.INFO, TAG, "SiriusxmNotificationFragment : return");
                    return;
                }
                mTimeTakenLastClick = SystemClock.elapsedRealtime();
                getFragmentManager().popBackStack();
                mParentListener.setFromSxmStatus(MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "mParentListener.addSettingFragment()");
                mParentListener.addSettingFragment();
            } else {
                //Sonarqube bug fix
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Screen size other than available ones");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify back btn click.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        int currentFragment = PopupLifeCycleManager.getInstance().getCurrentFragment();
        if (SIRIUSXM_NOTIFICATION_FRAG == currentFragment) {
            manageBackBtnPress();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "current fragment is not SiriusXmNotification Fragment.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when view is loaded.
     */
    @Override
    public void onViewLoaded() {
        TraceLog.entryLog();
        manageHkSubscription();
        //Method to set current fragment in Lifecycle manager.
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                PopupLifeCycleManager.FragmentId.SIRIUSXM_NOTIFICATION_FRAG);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when view is paused.
     */
    @Override
    public void onViewPaused() {
        TraceLog.entryLog();
        manageHkUnsubscription();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hard key subscription.
     */
    private void manageHkSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBtnBackButton != null
                    && mBtnBackButton.getVisibility() == android.view.View.VISIBLE) {
                mCommonPopupPresenter.subscribeHkBackBtn();
                TraceLog.log(Log.INFO, TAG, String
                        .format("subscribeHKBackBtn called from %s", this.getClass().getName()));
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, String
                        .format("subscribeHKBackBtn called from %s", this.getClass().getName()));
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                        "manageHkSubscription :mBtnBackButton is NULL");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "manageHkSubscription :Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hard key unsubscription.
     */
    private void manageHkUnsubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBtnBackButton != null
                    && mBtnBackButton.getVisibility() == android.view.View.VISIBLE) {
                mCommonPopupPresenter.unsubscribeHkBackBtn();
                TraceLog.log(Log.INFO, TAG, String
                        .format("UnSubscribeHKBackBtn called from %s", this.getClass().getName()));
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, String
                        .format("UnSubscribeHKBackBtn called from %s", this.getClass().getName()));
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                        "manageHkUnsubscription :mBtnBackButton is NULL");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SIRIUSXM_NOTIFICATION_FRAGMENT,
                    "manageHkUnsubscription :Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage screen off status.
     * @param isScreenOn : screenoff status
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "screen off" + isScreenOn);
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
                TraceLog.log(Log.INFO, TAG, "mIsHKRegistered is  " + mIsHkRegistered);
            }
        }
        TraceLog.exitLog();
    }
}