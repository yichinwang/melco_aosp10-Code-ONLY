/**
 * @file        SettingsFragment.java
 * @brief       This file contains the implementation of settings fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISettingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.SettingsPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.RadioSettingsFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.ManageNotificationTask;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmArtistSongEmptyNotificationFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmArtistSongNotificationFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmManageNotificationsCoachingPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmSportsNotificationFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.SettingsCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.BalanceFadeValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;


/**
 * @brief Implementation for SettingsFragment class.
 */
public class SettingsSinglePaneFragment extends SettingsFragment implements
        SiriusxmArtistSongNotificationFragment.IArtistSongListener, SettingsCallback {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * String to store vehicle package name.
     */
    private static final String VEHICLE_PACKAGE_NAME = "com.mitsubishielectric.ahu.app.vehicle";

    /**
     * Int to store sxm tab index to default value.
     */
    private static int sSxmSettingsIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * Variable to store LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store active category id.
     */
    private int mActiveCategoryId;

    /**
     * Interface for Media Source Selection fragment.
     */
    private ISettingPresenter mSettingPresenter;

    /**
     * Variable to keep object of SettingsListFragment.
     */
    private SettingsListFragment mSettingsListFragment;

    /**
     * Variable to keep object of BalanceFadeSettingsFragment.
     */
    private BalanceFadeSettingsFragment mBalanceFadeSettingsFragment;

    /**
     * Variable to keep object of EqualizerSettingsFragment.
     */
    private EqualizerSettingsFragment mEqualizerSettingsFragment;

    /**
     * Variable to keep object of SpeedAdjustedVolFragment.
     */
    private SpeedAdjustedVolFragment mSpeedAdjustedVolFragment;

    /**
     * Variable to keep object of SurroundSoundFragment.
     */
    private SurroundSoundFragment mSurroundSoundFragment;

    /**
     * Variable to keep object of AuxVolumeOffsetSettingsFragment.
     */
    private AuxVolumeOffsetSettingsFragment mAuxVolumeOffsetSettingsFragment;

    /**
     * Variable to keep object of AutoPlayFragment.
     */
    private AutoPlayFragment mAutoPlayFragment;

    /**
     * Variable to keep object of RadioOffWithDoorFragment.
     */
    private RadioOffWithDoorFragment mRadioOffWithDoorFragment;

    /**
     * Variable to keep object of AutoRadioOnFragment.
     */
    private AutoRadioOnFragment mAutoRadioOnFragment;

    /**
     * Variable to keep object of LoudnessFragment
     */
    private LoudnessFragment mLoudnessFragment;
    /**
     * Variable to keep object of VolumeAdjustmentFragment
     */
    private VolumeAdjustmentFragment mVolumeAdjustmentFragment;

    /**
     * Variable to store last scroll position.
     */
    private int mLastScrollPosition;

    /**
     * Variable to keep object of SiriusxmSettingsListFragment.
     */
    private SiriusxmSettingsListFragment mSiriusxmSettingsListFragment;

    /**
     * Variable to store position of tab.
     */
    private int mPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to hold  Framelayout object.
     */
    private FrameLayout mFrameLayoutRoot;

    /**
     * Variable to keep object of SiriusxmSportsNotificationFragment.
     */
    private SiriusxmSportsNotificationFragment mSiriusxmSportsNotificationFragment;

    /**
     * Variable to keep object of SiriusxmSportsNotificationFragment.
     */
    private SiriusxmArtistSongNotificationFragment mSiriusxmArtistSongNotificationFragment;

    /**
     * Variable to keep object of SiriusxmSongEmptyNotificationFragment for eight point four inch.
     */
    private SiriusxmArtistSongEmptyNotificationFragment mSiriusxmArtistSongEmptyNotificationFragment;

    /**
     * Variable to store SiriusxmHelpAndSupportFragment.
     */
    private SiriusxmHelpAndSupportFragment mSiriusxmHelpAndSupportFragment;

    /**
     * Variable to keep object of SiriusxmNotificationFragment.
     */
    private SiriusxmNotificationFragment mSiriusxmNotificationFragment;

    /**
     * Variable to store the vehicle transition status.
     */
    private boolean mIsVehicle = false;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store context of current state object.
     */
    private Context mContext;

    /**
     * Variable to store SiriusxmManageNotificationsCoachingPopup.
     */
    private SiriusxmManageNotificationsCoachingPopup mSiriusxmManageNotificationsCoachingPopup;

    /**
     * Variable to store transition status form SSM No pLaying.
     */
    private int mTransitionStatus = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store sxm transition for multipane settings
     */
    private int mFromSxm = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store sxm notification status
     */
    private boolean mResetSettings = false;

    /**
     * Variable for keeping instance of fragment load delay handler
     */
    private Handler mViewReloadDelayHandler = new Handler();

    /**
     * Broadcast receiver to receiver sxm settings screen transition.
     */
    private BroadcastReceiver mSxmNotificationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.log(Log.INFO, TAG, "onReceive mSxmNotificationReceiver");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_SWITCH_TAB);
            mResetSettings = true;
            switchTab(MediaConstants.TabIndex.SETTINGS);
            switchToSettingItemFragment(MediaConstants.SettingsCategoryId
                    .SIRIUSXM_SETTINGS, SiriusXmConstants.SIRIUSXM_INVALID_POSITION, R.id
                    .linear_layout_settings_single_pane_container);
        }
    };

    /**
     * @brief SettingsFragment constructor
     */
    public SettingsSinglePaneFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                SettingsSinglePaneFragment.class.getSimpleName());
        mSettingPresenter = new SettingsPresenterImpl(this);
        initBaseFragment(mSettingPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param  inflater : object of LayoutInflater
     * @param  container : object of ViewGroup
     * @param  savedInstanceState : object of Bundle
     * @return View : Instance of View.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_settings_single_pane_container, container, false);
        mFrameLayoutRoot = view.findViewById(R.id.frame_layout_root_container);
        if (getContext() != null) {
            mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
            mContext = getContext();
        }
        new Handler().post(this::addSettingsListFragment);
        checkSiriusxmNotificationStatus();
        return view;
    }

    /**
     * @brief Method to update settings view
     */
    @Override
    public void updateView(boolean isRefresh) {
        TraceLog.log(Log.INFO, TAG, "updateView isRefresh : " + isRefresh);
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ADDED_UPDATE_VIEW);
            new Handler().post(this::addSettingsListFragment);
        } else {
            TraceLog.log(Log.INFO, TAG, "SettingsFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        if (mSettingsListFragment != null && isRefresh) {
            mSettingsListFragment.populateFunctionListOnSourceChange();
        }
        TraceLog.exitLog();
    }

    @Override
    public ISettingPresenter getPresenter() {
        return mSettingPresenter;
    }

    /**
     * @brief Method to check the notification status of siriusxm.
     */
    private void checkSiriusxmNotificationStatus() {
        TraceLog.entryLog();
        if (mSettingPresenter.getServiceState() == SiriusxmConstants.ServiceState.READY) {
            mSettingPresenter.getArtistSongNotificationStatus();
            mSettingPresenter.getAllNotifications();
            mSettingPresenter.getTuneStart();
            mSettingPresenter.getBlockExplicit();
            mSettingPresenter.getArtistSongNotificationStatus();
            mSettingPresenter.getSportsNotificationStatus();
        } else {
            TraceLog.log(Log.WARN, TAG, "Siriusxm service is not ready");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current source state info
     * @return SourceStateInfo : Current source state info
     */
    @Override
    public SourceStateInfo getCurrentSourceState() {
        return mSettingPresenter.getCurrentSourceState();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mContext.registerReceiver(mSxmNotificationReceiver,
                new IntentFilter(SiriusXmConstants.ACTION_POPUP_SWITCH_SCREEN_SETTINGS));
        removeCoachingPopup();
        Bundle bundle = getArguments();
        if (bundle != null) {
            int position = bundle.getInt(MediaConstants.BUNDLE_TAB_POSITION);
            if (position == MediaConstants.TabIndex.SETTINGS) {
                mPosition = MediaConstants.TabIndex.SETTINGS;
                if (MediaUtils.isSeven(mContext)) {
                    mIsVehicle = true;
                }
                addSettingsListFragment();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Bundle is null");
        }
        if (sSxmSettingsIndex != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            mIsVehicle = true;
            Handler handler = new Handler();
            handler.post(() -> {
                switchToSettingItemFragment(MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS,
                        SiriusXmConstants.SIRIUSXM_INVALID_POSITION, R.id.linear_layout_settings_single_pane_container);
                showHideMediaTab(false);
            });
            sSxmSettingsIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            if (isAdded() && getContext() != null) {
                ((MediaMainActivity) getContext()).updateAlbumArt(null);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Settings page selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPageSelected");
        // Assigning current selected fragment as settings fragment
        mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SETTINGS_FRAGMENT);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_PAGE_SELECTED);
        if (!isAdded()) {
            return;
        }
        Fragment frag = getChildFragmentManager().findFragmentById(R.id.linear_layout_settings_single_pane_container);
        if (frag != null && !(frag instanceof SettingsFragment) && getActivity() != null) {
            if (!(frag instanceof SettingsListFragment)) {
                showHideMediaTab(false);
            }
        }

        //To stop the seek when switched to settings tab in radio
        if (mSettingPresenter.getSeekProgress()) {
            mSettingPresenter.stopSeek();
        }
        //To stop fast seek when switched to settings tab in radio
        if (mSettingPresenter.getFastSeekProgress()) {
            mSettingPresenter.stopTuneScan();
        }
        // Assigning current selected fragment as settings fragment
        mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SETTINGS_FRAGMENT);
        TraceLog.exitLog();
        if (isAdded()) {
            if (MediaUtils.isSeven(mContext)) {
                if (mActiveCategoryId == MediaConstants.SettingsCategoryId.SETTINGS_LIST) {
                    setMediaTabVisibility(MediaConstants.CONST_TRUE);
                } else {
                    setMediaTabVisibility(MediaConstants.CONST_FALSE);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "getScreenSize is not SEVEN_INCH");
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            }
        }
        TraceLog.log(Log.INFO, TAG, "getCurrentSourceState() "
                + mSettingPresenter.getCurrentSourceState());
        if (mSettingPresenter.getCurrentSourceState() != null) {
            MediaLiveModelImpl.getInstance()
                    .updateStatusBar(mSettingPresenter.getCurrentSourceState());
        }
        if (sSxmSettingsIndex == MediaConstants.TabIndex.SETTINGS) {
            if (MediaUtils.isSeven(mContext)) {
                mIsVehicle = true;
            }
            switchToSettingItemFragment(MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS,
                    SiriusXmConstants.SIRIUSXM_INVALID_POSITION, R.id.linear_layout_settings_single_pane_container);
            sSxmSettingsIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        } else if (!mResetSettings) {
            addSettingsListFragment();
        } else {
            TraceLog.log(Log.WARN, TAG, " onPageSelected not handled");
        }

    }

    /**
     * @brief Settings page unselected call back.
     */
    @Override
    public void onPageUnSelected() {
        mIsVehicle = false;
        TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_PAGE_UNSELECTED);
        if (mSettingsListFragment != null) {
            mSettingsListFragment.removeCursorVisibility();
        }
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.dismissSportsLeagueFragment();
            mSiriusxmSportsNotificationFragment.onPageUnSelected();
        }
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.onPageUnSelected();
        }

        if (mSiriusxmNotificationFragment != null) {
            mSiriusxmNotificationFragment.onPageUnSelected();
        }

        if (mSiriusxmArtistSongEmptyNotificationFragment != null) {
            mSiriusxmArtistSongEmptyNotificationFragment.onPageUnSelected();
        }

        if (mSiriusxmArtistSongNotificationFragment != null) {
            mSiriusxmArtistSongNotificationFragment.onPageUnSelected();
        }

        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.onPageUnSelected();
        }

        if (isAdded()) {
            new Handler().post(this::addSettingsListFragment);
        }
        sSxmSettingsIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        mResetSettings = false;
    }

    /**
     * @brief Method to notify source change.
     * @param sourceStateInfo : Source state info.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SRC_STATE_CHNG);
        //Reload view with a delay on source change
        mViewReloadDelayHandler.removeCallbacksAndMessages(null);
        mViewReloadDelayHandler.postDelayed(() -> {
            if (isAdded()) {
                TraceLog.log(Log.INFO, TAG, "screen"
                        + mSettingPresenter.getSxmNotificationScreen());
                if (mSettingPresenter.getSxmNotificationScreen() != null
                        && mSettingPresenter.getSxmNotificationScreen()
                        .equals(SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION)) {
                    TraceLog.log(Log.INFO, TAG, "on Resume Settings");
                    switchToManageNotification(MediaConstants.ManageBtnClick.SPORTS);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                if (mSettingPresenter.getSxmNotificationScreen() != null
                        && mSettingPresenter.getSxmNotificationScreen()
                        .equals(SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION)) {
                    TraceLog.log(Log.INFO, TAG, "on Resume Settings");
                    switchToManageNotification(MediaConstants.ManageBtnClick.ARTIST);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                if (mSiriusxmSportsNotificationFragment != null
                    && mSiriusxmSportsNotificationFragment.isAdded()) {
                    TraceLog.log(Log.INFO, TAG, "Dismiss sports dialog");
                    mSiriusxmSportsNotificationFragment.dismissSportsLeagueFragment();
                }
                if (sourceStateInfo != null) {
                    int activeSourceType = sourceStateInfo.getSourceType();
                    TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                    TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange mActiveCategoryId : " + mActiveCategoryId);
                    mLogUtility.info(MediaHmiLogIds
                                    .MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE_CAT_ID,
                            new Integer[]{activeSourceType, mActiveCategoryId});
                    SourceStateInfo prevStateInfo = mSettingPresenter.getPreviousSourceInfo();
                    if (prevStateInfo != null && prevStateInfo.getSourceType() != activeSourceType) {
                        if (mActiveCategoryId == MediaConstants.SettingsCategoryId.SETTINGS_LIST) {
                            if (mSettingsListFragment != null) {
                                mSettingsListFragment.populateFunctionListOnSourceChange();
                            }
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange prevSourceInfo is null ");
                    }
                } else {
                    TraceLog.log(Log.ERROR, TAG, "currentSourceStatus is null ");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "SettingsFragment onNotifySourceStateChange sourceStateInfo");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange Fragment is not attached");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
            }
        }, MediaConstants.SRC_CHANGE_FRAG_LOAD_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune knob enter press.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.log(Log.INFO, TAG, "onTuneKnobBrowseEnter");
        if (isAdded() && isSettingsFragmentActive() && mSettingsListFragment != null
                && mActiveCategoryId == MediaConstants.SettingsCategoryId.SETTINGS_LIST) {
            mSettingsListFragment.enterBrowse();
        }
    }

    /**
     * @brief Method to notify tune knob scrolled to left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        if (isAdded() && isSettingsFragmentActive()) {
            if (mSettingsListFragment != null
                    && mActiveCategoryId == MediaConstants.SettingsCategoryId.SETTINGS_LIST) {
                mSettingsListFragment.cursorMoveUpList(stepSize);
            } else {
                SourceStateInfo sourceStateInfo = mSettingPresenter.getCurrentSourceState();
                if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    mSettingPresenter.skip(Constants.SkipDirection.PREV, stepSize);
                } else if (sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    mSettingPresenter.tuneChannelWithStep(SiriusxmConstants.HardKeyDirection.PREVIOUS, -(stepSize));
                } else if (sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_AM
                        || sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_FM) {
                    StationInfo stationInfo = mSettingPresenter.getRadioStationInfo();
                    mSettingPresenter.step(RadioConstants.Direction.DIRECTION_DOWN,
                            RadioConstants.SeekMode.SEEK_MODE_NORMAL, stationInfo.getFrequency(), stepSize);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_LEFT,
                            "Source!=radio||media||sxm: " + sourceStateInfo.getSourceType());
                }
            }
        }
    }

    /**
     * @brief Method to notify tune knob scrolled to right.
     * @param stepSize : Rotated step size of tune knob.
     */

    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        if (isAdded() && isSettingsFragmentActive()) {
            if (mSettingsListFragment != null
                    && mActiveCategoryId == MediaConstants.SettingsCategoryId.SETTINGS_LIST) {
                mSettingsListFragment.cursorMoveDownList(stepSize);
            } else {
                SourceStateInfo sourceStateInfo = mSettingPresenter.getCurrentSourceState();
                if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    mSettingPresenter.skip(Constants.SkipDirection.NEXT, stepSize);
                } else if (sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    mSettingPresenter.tuneChannelWithStep(SiriusxmConstants.HardKeyDirection.NEXT, stepSize);
                } else if (sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_AM
                        || sourceStateInfo.getSourceType() == Constants.SourceType.RADIO_FM) {
                    StationInfo stationInfo = mSettingPresenter.getRadioStationInfo();
                    mSettingPresenter.step(RadioConstants.Direction.DIRECTION_UP,
                            RadioConstants.SeekMode.SEEK_MODE_NORMAL, stationInfo.getFrequency(), stepSize);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SETTINGS_HORIZONTAL_TUNE_SCROLL_RIGHT,
                            "Source!=radio||media||sxm: " + sourceStateInfo.getSourceType());
                }
            }
        }
    }

    /**
     * @brief Method call to check if SettingsList fragment is active.
     */
    private boolean isSettingsFragmentActive() {
        return (mSettingPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SETTINGS_FRAGMENT
                && mSettingPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE);
    }

    /**
     * @brief Method to switch to desired setting screen on pressing setting list item.
     * @param itemId : Id of the settings screen to display.
     * @param clickFrom : Bundle value for sxm, it represent the navigate page is artist/sports.
     * @param layoutId : Id of the layout to set the fragment.
     */
    @Override
    public void switchToSettingItemFragment(int itemId, int clickFrom, int layoutId) {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mActiveCategoryId = itemId;
        mSettingPresenter.setSettingsActiveCategoryId(mActiveCategoryId);
        TraceLog.log(Log.INFO, TAG, "switchToSettingItemFragment mActiveCategoryId : " + mActiveCategoryId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_SWITCH_TO_SETTING_ITM_FRAG_ACTIVE_CAT_ID,
                mActiveCategoryId);
        TraceLog.log(Log.INFO, TAG, "switchToSettingItemFragment  : " + itemId);
        switch (itemId) {
            case MediaConstants.SettingsCategoryId.BALANCE_FADE:
                TraceLog.log(Log.INFO, TAG, "switchToSettingItemFragment  : "
                        + MediaConstants.SettingsCategoryId.BALANCE_FADE);
                mBalanceFadeSettingsFragment = new BalanceFadeSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mBalanceFadeSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.EQUALIZER:
                mEqualizerSettingsFragment = new EqualizerSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mEqualizerSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME:
                mSpeedAdjustedVolFragment = new SpeedAdjustedVolFragment();
                fragmentTransaction.replace(layoutId,
                        mSpeedAdjustedVolFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.SURROUND_SOUND:
                mSurroundSoundFragment = new SurroundSoundFragment();
                fragmentTransaction.replace(layoutId,
                        mSurroundSoundFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET:
                mAuxVolumeOffsetSettingsFragment = new AuxVolumeOffsetSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mAuxVolumeOffsetSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.AUTO_PLAY:
                mAutoPlayFragment = new AutoPlayFragment();
                fragmentTransaction.replace(layoutId,
                        mAutoPlayFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR:
                mRadioOffWithDoorFragment = new RadioOffWithDoorFragment();
                fragmentTransaction.replace(layoutId,
                        mRadioOffWithDoorFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.AUTO_ON_RADIO:
                mAutoRadioOnFragment = new AutoRadioOnFragment();
                fragmentTransaction.replace(layoutId,
                        mAutoRadioOnFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS:
                mSiriusxmSettingsListFragment = new SiriusxmSettingsListFragment();
                mSiriusxmSettingsListFragment.onPageSelected();
                mSiriusxmSettingsListFragment.setCallBack(this);
                ManageNotificationTask manageNotificationTask
                        = new ManageNotificationTask(fragmentTransaction, layoutId, clickFrom,
                        mSiriusxmSettingsListFragment);
                manageNotificationTask.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
                break;
            case MediaConstants.SettingsCategoryId.RADIO_SETTINGS:
                RadioSettingsFragment mRadioSettingsFragment = new RadioSettingsFragment();
                fragmentTransaction.replace(layoutId,
                        mRadioSettingsFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.LOUDNESS:
                mLoudnessFragment = new LoudnessFragment();
                fragmentTransaction.replace(layoutId,
                        mLoudnessFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            case MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT:
                mVolumeAdjustmentFragment = new VolumeAdjustmentFragment();
                fragmentTransaction.replace(layoutId,
                        mVolumeAdjustmentFragment);
                fragmentTransaction.commitAllowingStateLoss();
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "Invalid settings item selected");
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_SETTINGS_FRAG_SWITCH_TO_SETTING_ITM_FRAG_INVALD_ITM_SELECTED);
                break;
        }
        onRemoveSettingsListFragment();
        setMediaTabVisibility(MediaConstants.CONST_FALSE);
        TraceLog.exitLog();
        if (itemId != MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS) {
            showHideMediaTab();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide media tab.
     */
    private void showHideMediaTab() {
        onRemoveSettingsListFragment();
        showHideMediaTab(false);
    }

    /**
     * @brief Method to switch to previous screen when back button is selected.
     */
    @Override
    public void onBackButtonSelected() {
        TraceLog.entryLog();
        if (mIsVehicle && getActivity() != null) {
            PackageManager pm = getActivity().getPackageManager();
            Intent intent = pm.getLaunchIntentForPackage(VEHICLE_PACKAGE_NAME);
            if (intent != null) {
                startActivity(intent);
            }
            mIsVehicle = false;
        } else {
            addSettingsListFragment();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mFragmentLog.logOnPause();
        removeCoachingPopup();
        mIsVehicle = false;
        if (getArguments() != null) {
            getArguments().clear();
        }
        mContext.unregisterReceiver(mSxmNotificationReceiver);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify top activity change
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity)  {
        TraceLog.entryLog();
        if (isAdded() && topActivity != null) {
            if (!topActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)
                    && !topActivity.equalsIgnoreCase(Constants.MEDIA_ACTIVITY_NAME)) {
                setLastSettingsScrollPosition(MediaConstants.CONST_ZERO);
                new Handler().post(this::addSettingsListFragment);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief keysense volume limit changes
     * @param volumeLimitStatus : limit status
     * @param volumeLevel : volume level
     */
    @Override
    public void onNotifyKeySenseVolumeLimitChanged(int volumeLimitStatus, int volumeLevel) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT
                    && mVolumeAdjustmentFragment != null) {
                mVolumeAdjustmentFragment.updateEntertainmentVolume(volumeLimitStatus, volumeLevel);
            } else {
                TraceLog.log(Log.WARN, TAG, "Volume Adjustment category is not active");
            }
        }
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
     * @param updateStatus : update status of personal account
     * @brief Personal Account data updated
     */
    @Override
    public void onNotifyPersonalAccountUpdated(int updateStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifyPersonalAccountUpdated : " + updateStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_PA_UPDT,
                new Integer[]{updateStatus, mActiveCategoryId});
        if (isAdded()) {
            if (updateStatus == Constants.PERSONAL_ACCOUNT_CLOUD_ACC_DATA_LOADED
                    && mActiveCategoryId == MediaConstants.SettingsCategoryId.BALANCE_FADE) {
                new Handler().postDelayed(() -> updateCurrentSettingsView(mActiveCategoryId),
                        MediaConstants.REPEAT_HANDLER_DELAY);
            } else {
                updateCurrentSettingsView(mActiveCategoryId);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyPersonalAccountUpdated Fragment is not attached");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SettingsMultiPaneHorizontalFragment onNotifyPersonalAccountUpdated isAdded() false");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Balance/Fade value change.
     * @param balanceFadeData : Balance/Fade value
     */
    @Override
    public void onNotifyBalanceFadeChange(BalanceFadeValues balanceFadeData) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.BALANCE_FADE
                    && mBalanceFadeSettingsFragment != null) {
                //mBalanceFadeSettingsFragment.updateBalanceFadeSettings(balanceFadeData);
            } else {
                TraceLog.log(Log.WARN, TAG, "BALANCE_FADE category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_BALANCE_FADE_CHNG_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyBalanceFadeChange Fragment is not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Speed Adjusted Vol Setting change.
     * @param status : Speed Adjusted Vol Setting.
     */
    @Override
    public void onNotifySpeedAdjustedVolumeChange(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME
                    && mSpeedAdjustedVolFragment != null) {
                mSpeedAdjustedVolFragment.updateSpeedAdjustedVolSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "SPEED_ADJUSTED_VOLUME category is not active");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SPEED_ADJ_VOL_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySpeedAdjustedVolumeChange Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SPEED_ADJ_VOL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify Surround Sound Setting change.
     * @param status : Surround Sound Setting.
     */
    @Override
    public void onNotifySurroundSoundChange(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.SURROUND_SOUND
                    && mSurroundSoundFragment != null) {
                mSurroundSoundFragment.updateSurroundSoundSettingsStatus(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "SURROUND_SOUND category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_SURROUND_SOUND_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySurroundSoundChange Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_SURROUND_SOUND);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change for auto radio status.
     * @param status : change for auto radio status.
     */
    @Override
    public void onNotifyAutoRadioStatus(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.AUTO_ON_RADIO
                    && mAutoRadioOnFragment != null) {
                mAutoRadioOnFragment.updateAutoRadioSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "AUTO_ON_RADIO category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUTO_ON_RADIO_CAT_NOT_ACTIVE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change from radio off with door status.
     * @param status : radio off with door status.
     */
    @Override
    public void onNotifyRadioOffWithDoorStatus(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR
                    && mRadioOffWithDoorFragment != null) {
                mRadioOffWithDoorFragment.updateRadioOffWithDoorSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "RADIO_OFF_WITH_DOOR category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_RADIO_OFF_WITH_DOOR_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyRadioOffWithDoorStatus Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_RADIO_OFF_WITH_DOOR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change from auto play status.
     * @param autoPlayStatus : auto play status.
     */
    @Override
    public void onNotifyAutoPlayStatus(int autoPlayStatus) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.AUTO_PLAY
                    && mAutoPlayFragment != null) {
                mAutoPlayFragment.updateAutoPlaySettings(autoPlayStatus);
            } else {
                TraceLog.log(Log.WARN, TAG, "AUTO_PLAY category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUTOPLAY_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyAutoPlayStatus Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_AUTOPLAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify Aux Volume Offset.
     * @param auxVolOffset : Aux Volume Offset.
     */
    @Override
    public void onNotifyAuxVolumeOffsetStatus(int auxVolOffset) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET
                    && mAuxVolumeOffsetSettingsFragment != null) {
                //mAuxVolumeOffsetSettingsFragment.updateAuxVolOffsetSetting(auxVolOffset);
            } else {
                TraceLog.log(Log.WARN, TAG, "AUX_VOLUME_OFFSET category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_AUX_VOL_OFFSET_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyAuxVolumeOffsetStatus Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_AUX_VOL_OFFSET);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify equalizer status.
     * @param equalizerVal : Equalizer details.
     */
    @Override
    public void onNotifyEqualizerStatus(EqualizerValues equalizerVal) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.EQUALIZER
                    && mEqualizerSettingsFragment != null) {
                //mEqualizerSettingsFragment.updateEqualizerSettings(equalizerVal);
            } else {
                TraceLog.log(Log.WARN, TAG, "EQUALIZER category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_EQUALIZER_CAT_NOT_ACTIVE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyEqualizerStatus Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_NOT_ATTACHED_ON_NOTIFY_EQUALIZER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get last scroll position
     * @return int : last scroll position
     */
    @Override
    public int getLastSettingsScrollPosition() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mLastScrollPosition;
    }

    /**
     * @brief Method to set last scroll position
     * @param position : last scroll position
     */
    @Override
    public void setLastSettingsScrollPosition(int position) {
        TraceLog.entryLog();
        mLastScrollPosition = position;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch to the desired fragment on item click.
     * @param itemId : Id of the corresponding list item.
     * @param screenNavigation : Screen name of sxm.
     */
    @Override
    public void switchToSiriusxmSettingsItemFragment(int itemId, int screenNavigation) {
        TraceLog.entryLog();
        switch (itemId) {
            case SiriusXmConstants.SiriusxmSettingsList.MANAGE_NOTIFICATIONS:
                if (isAdded()) {
                    mTransitionStatus = MediaConstants.CONST_ZERO;
                    mSiriusxmNotificationFragment = new SiriusxmNotificationFragment();
                    Bundle bundle = new Bundle();
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "screenNavigation "
                            + screenNavigation + " itemId " + itemId);
                    bundle.putInt(SiriusXmConstants.BUNDLE_SXM_MANGE_NOTIFICATION, screenNavigation);
                    mSiriusxmNotificationFragment.setArguments(bundle);
                    mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
                    mSiriusxmNotificationFragment.onPageSelected();
                    FragmentTransaction fragmentTransaction
                            = getChildFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.linear_layout_settings_single_pane_container,
                            mSiriusxmNotificationFragment)
                            .addToBackStack(null)
                            .commitAllowingStateLoss();
                }
                break;

            case SiriusXmConstants.SiriusxmSettingsList.SIRIUSXM_HELP_SUPPORT:
                if (isAdded()) {
                    mTransitionStatus = MediaConstants.CONST_ZERO;
                    mSiriusxmHelpAndSupportFragment = new SiriusxmHelpAndSupportFragment();
                    mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_HELPSUPPORT_FRAGMENT);
                    FragmentTransaction fragmentTransaction
                            = getChildFragmentManager().beginTransaction();
                    fragmentTransaction.replace(R.id.linear_layout_settings_single_pane_container,
                            mSiriusxmHelpAndSupportFragment)
                            .addToBackStack(null)
                            .commitAllowingStateLoss();
                }
                break;

            default:
                TraceLog.log(Log.WARN, MediaConstants.TAG, "inside default case");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch the settings to corresponding notification view.
     * @param itemId : Id of the corresponding item.
     */
    @Override
    public void switchToSiriusxmNotificationItemFragment(int itemId) {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        switch (itemId) {
            case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_ARTIST_SONG_NOTIFICATION:
                List<ArtistSongAlertInfo> artistSongAlertInfoList = mSettingPresenter
                        .getArtistAndSongAlerts();
                if (artistSongAlertInfoList == null || artistSongAlertInfoList.isEmpty()) {
                    mSiriusxmArtistSongEmptyNotificationFragment =
                            new SiriusxmArtistSongEmptyNotificationFragment();
                    fragmentTransaction.add(R.id.linear_layout_settings_single_pane_container,
                            mSiriusxmArtistSongEmptyNotificationFragment);
                    fragmentTransaction.addToBackStack(null);
                    fragmentTransaction.commitAllowingStateLoss();
                } else {
                    mSiriusxmArtistSongNotificationFragment =
                            new SiriusxmArtistSongNotificationFragment();
                    mSiriusxmArtistSongNotificationFragment.onPageSelected();
                    try {
                        fragmentTransaction.add(R.id.linear_layout_settings_single_pane_container,
                                mSiriusxmArtistSongNotificationFragment);
                        fragmentTransaction.addToBackStack(null);
                        fragmentTransaction.commitAllowingStateLoss();
                    } catch (IllegalStateException exception) {
                        TraceLog.log(Log.WARN, MediaConstants.TAG,
                                "SiriusxmArtistSongNotificationFragment" + exception);
                    }
                }
                break;

            case SiriusXmConstants.SiriusxmNotificationSettings.MANAGE_SPORTS_NOTIFICATION:
                FragmentManager fragmentManager = getChildFragmentManager();
                Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_settings_single_pane_container);
                if (fragment instanceof SiriusxmSportsNotificationFragment) {
                    TraceLog.log(Log.INFO, MediaConstants.TAG,
                            "fragment instance of SiriusxmSportsNotificationFragment");
                    return;
                } else {
                    mSiriusxmSportsNotificationFragment = new SiriusxmSportsNotificationFragment();
                    mSettingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT);
                    mSiriusxmSportsNotificationFragment.onPageSelected();
                    try {
                        fragmentTransaction.add(R.id.linear_layout_settings_single_pane_container,
                                mSiriusxmSportsNotificationFragment);
                        fragmentTransaction.addToBackStack(null);
                        fragmentTransaction.commitAllowingStateLoss();
                    } catch (IllegalStateException exception) {
                        TraceLog.log(Log.WARN, MediaConstants.TAG,
                                "SiriusxmSportsNotificationFragment" + exception);
                    }
                }
                break;

            default:
                TraceLog.log(Log.WARN, MediaConstants.TAG, "inside default case");
                break;
        }

        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "getActivity() is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify loudnesso status
     * @param status : change for loudness status
     */
    @Override
    public void onNotifyLoudnessStatus(int status) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.LOUDNESS
                    && mLoudnessFragment != null) {
                mLoudnessFragment.updateLoudnessSettings(status);
            } else {
                TraceLog.log(Log.WARN, TAG, "Loudness category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_LOUDNESS_CAT_NOT_ACTIVE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify volume change status.
     * @param volumeData : volume data
     */
    @Override
    public void notifyAllVolumeLevel(VolumeData volumeData) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mActiveCategoryId == MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT
                    && mVolumeAdjustmentFragment != null) {
                mVolumeAdjustmentFragment.updateVolumeSettings(volumeData);
            } else {
                TraceLog.log(Log.WARN, TAG, "Volume Adjustment category is not active");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_ON_NOTIFY_LOUDNESS_CAT_NOT_ACTIVE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notification on settings list fragment removal.
     */
    public void onRemoveSettingsListFragment() {
        TraceLog.entryLog();
        mSettingsListFragment = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Setting List fragment.
     */
    private void addSettingsListFragment() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ACTION_BACK_BUTTON, "addSettingsListFragment single pane");
            mActiveCategoryId = MediaConstants.SettingsCategoryId.SETTINGS_LIST;
            mSettingPresenter.setSettingsActiveCategoryId(mActiveCategoryId);
            if (mSettingsListFragment == null) {
                mSettingsListFragment = new SettingsListFragment();
                Bundle bundle = getArguments();
                mSettingsListFragment.setArguments(bundle);
                mPosition = MediaConstants.INVALID_POSITION;
                FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
                fragmentTransaction.replace(R.id.linear_layout_settings_single_pane_container,
                        mSettingsListFragment);
                fragmentTransaction.commitNowAllowingStateLoss();
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Settings list fragment already added");
                mSettingsListFragment.scrollViewResetPosition();
            }
        } else {
            TraceLog.log(Log.ERROR, MediaConstants.TAG, "Settings Fragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add siriusxm manage notifications coaching text.
     */
    private void addManageNotificationCoaching(String screenName) {
        TraceLog.entryLog();
        if (!mSettingPresenter.getManageNotificationPopupStatus()) {
            mSiriusxmManageNotificationsCoachingPopup = new
                    SiriusxmManageNotificationsCoachingPopup(getContext(), screenName);
            mSiriusxmManageNotificationsCoachingPopup.showPopup(null);
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Manage notification pop up is visible");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss the notification popup.
     */
    @Override
    public void removeCoachingPopup() {
        // For future implementation.
    }

    /**
     * @brief Method to add coaching popup to the screen.
     * @param screenName : Screen Name
     */
    @Override
    public void addCoachingPopup(String screenName) {
        addManageNotificationCoaching(screenName);
    }

    /**
     * @brief This method will notify the team list having sports alert.
     * @param list : list of team having sports alerts.
     */
    @Override
    public void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> list) {
        TraceLog.entryLog();
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.onNotifyFavouriteSportsTeamList(list);
        }
    }

    /**
     * @brief This method will notify the list of team for a particular league.
     * @param list : League team list
     * @param leagueId :Id of a league
     */
    @Override
    public void onNotifySportsTeamListForLeague(int leagueId, List<SportsTeamAlertInfo> list) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.onNotifySportsTeamListForLeague(leagueId, list);
        }
    }

    /**
     * @brief This method will notify the list of leagues
     * @param list : Sports league list
     */
    @Override
    public void onNotifySportsLeagueList(List<LeagueInfo> list) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.onNotifySportsLeagueList(list);
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    @Override
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isVisible()) {
            mSiriusxmSportsNotificationFragment.onNotifyLogoUpdateEvent(logoItemType);
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "mSiriusxmSportsNotificationFragment is null");
        }
    }

    /**
     * @breif Driver Distraction restriction state changed.
     * @param judgementType : Judgement Type
     * @param judgementState : State of Driver Distraction restricted/ non restricted
     */
    @Override
    public void onNotifyParkingStatus(int judgementType, int judgementState) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.onNotifyParkingStatus(judgementType, judgementState);
        }
        if (mSiriusxmArtistSongNotificationFragment != null) {
            mSiriusxmArtistSongNotificationFragment.onNotifyParkingStatus(judgementType, judgementState);
        }
    }

    /**
     * @brief This method will receive all notification event.
     * @param  notificationStatus : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllNotificationStatus(boolean notificationStatus) {
        TraceLog.entryLog();
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.onNotifyAllNotificationStatus(notificationStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the touch listner of siriusxm notification fragment.
     */
    @Override
    public void onTouch(int mSelectedItemPosition) {
        mSiriusxmNotificationFragment.onTouch(mSelectedItemPosition);
    }

    /**
     * @brief Method to get the block explicit notification status.
     * @param status : True or false.
     */
    @Override
    public void onNotifyFamilySafe(boolean status) {
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.notifyFamilySafe(status);
        }
    }

    /**
     * @brief Method to set the tune start status.
     * @param status : True if success.
     */
    @Override
    public void onNotifyTuneStart(boolean status) {
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.notifyTuneStart(status);
        }
    }

    /**
     * @brief This method is used to navigate manage artist and song or mange sports notification.
     * @param clickFrom : It represent the navigate page is artist/sports.
     */
    @Override
    public void switchToManageNotification(int clickFrom) {
        TraceLog.entryLog();
        switchToSettingItemFragment(MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS, clickFrom,
                R.id.linear_layout_settings_single_pane_container);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify sxm screen navigation event.
     * @param screen : Screen name.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        SourceStateInfo stateInfo = mSettingPresenter.getCurrentSourceState();
        switch (screen) {
            case SiriusxmConstants.Screen.NOW_PLAYING:
            case SiriusxmConstants.Screen.DIRECT_TUNER:
            case SiriusxmConstants.Screen.LINEAR_TUNER:
            case SiriusxmConstants.Screen.RECOMMENDED:
                dismissDialog();
                break;
            case SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION:
                dismissDialog();
                if (stateInfo != null && stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    switchToManageNotification(MediaConstants.ManageBtnClick.SPORTS);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                break;
            case SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION:
                dismissDialog();
                if (stateInfo != null && stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    switchToManageNotification(MediaConstants.ManageBtnClick.ARTIST);
                    mSettingPresenter.setSxmNotificationScreen(SiriusxmConstants.Screen.NONE);
                }
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will dismiss dialog.
     */
    private void dismissDialog() {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isAdded()) {
            mSiriusxmSportsNotificationFragment.dismissSportsLeagueFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "No Dialogs added");
        }
    }

    /**
     * @brief Method to get sports notification status from Hmidata.
     * @return boolean :True or False.
     */
    @Override
    public boolean getSportsAlertStatus() {
        return mSettingPresenter.getSportsAlertStatus();
    }

    /**
     * @brief This method will receive all  artist and song notification event.
     * @param areArtistSongAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllArtistSongAlertStatus(boolean areArtistSongAlertsEnabled) {
        TraceLog.entryLog();
        if (mSiriusxmNotificationFragment != null) {
            mSiriusxmNotificationFragment.onNotifyAllArtistSongAlertStatus(areArtistSongAlertsEnabled);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will receive all sports notification event.
     * @param sportAlertsEnabled : The notification are enabled or not.
     */
    @Override
    public void onNotifyAllSportsTeamAlertStatus(boolean sportAlertsEnabled) {
        if (mSiriusxmNotificationFragment != null) {
            mSiriusxmNotificationFragment.onNotifyAllSportsTeamAlertStatus(sportAlertsEnabled);
        }
    }

    /**
     * @brief This method is called to notify support contact number.
     * @param value : String value returned from the service.
     */
    @Override
    public void onNotifyContactPhoneNumber(String value) {
        TraceLog.entryLog();
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.onNotifyContactPhoneNumber(value);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify support web address.
     * @param webAddress : Customer care web address.
     */
    @Override
    public void notifySupportWebAddress(String webAddress) {
        TraceLog.entryLog();
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.notifySupportWebAddress(webAddress);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Call status notification.
     * @param callActive : True if call is active.
     */
    @Override
    public void notifyCallStatusChanged(boolean callActive) {
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.notifyCallStatusChanged(callActive);
        }
    }

    /**
     * @brief Notify bluetooth profile status changed.
     * @param status : True if connected and false if disconnected.
     */
    @Override
    public void notifyProfileStatusChanged(boolean status) {
        if (mSiriusxmHelpAndSupportFragment != null) {
            mSiriusxmHelpAndSupportFragment.notifyProfileStatusChanged(status);
        }
    }

    /**
     * @brief This method is notified when there is change in siriusxm service state.
     * @param state : State of the service.
     */
    @Override
    public void onNotifyServiceStateReady(int state) {
        TraceLog.entryLog();
        if (state == SiriusxmConstants.ServiceState.READY && mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.notifyItemChange();
        } else {
            TraceLog.log(Log.INFO, TAG, "Siriusxm Service state is stopped");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify subscription status change.
     * @param subscriptionStatus : Subscription status change.
     *                             SubscriptionStatus[Error, Subscribed, NotSubscribed].
     */
    @Override
    public void onNotifySubscriptionStatusChange(int subscriptionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBSCRIPTION_STATUS_CHANGE, subscriptionStatus);
        if (mSiriusxmSettingsListFragment != null) {
            mSiriusxmSettingsListFragment.onNotifySubscriptionStatusChange(subscriptionStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the coaching pop up.
     */
    @Override
    public void removeCoachingPopupListener() {
        TraceLog.entryLog();
        removeCoachingPopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify remove artist and song notification list change.
     */
    @Override
    public void notifyRemoveList() {
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mSiriusxmArtistSongEmptyNotificationFragment =
                new SiriusxmArtistSongEmptyNotificationFragment();
        fragmentTransaction.replace(R.id.linear_layout_settings_single_pane_container,
                mSiriusxmArtistSongEmptyNotificationFragment);
        fragmentTransaction.addToBackStack(null);
        fragmentTransaction.commitAllowingStateLoss();
    }

    /**
     * @brief update current settings screen
     * @param activeCategoryId : current active Category Id
     */
    private void updateCurrentSettingsView(int activeCategoryId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateCurrentSettingsView mActiveCategoryId : " + activeCategoryId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW,
                activeCategoryId);
        switch (activeCategoryId) {
            case MediaConstants.SettingsCategoryId.BALANCE_FADE:
                if (mBalanceFadeSettingsFragment != null) {
                    mBalanceFadeSettingsFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "BALANCE_FADE category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.EQUALIZER:
                if (mEqualizerSettingsFragment != null) {
                    mEqualizerSettingsFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "EQUALIZER category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.SPEED_ADJUSTED_VOLUME:
                if (mSpeedAdjustedVolFragment != null) {
                    mSpeedAdjustedVolFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "SPEED_ADJUSTED_VOLUME category is not active");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.SURROUND_SOUND:
                if (mSurroundSoundFragment != null) {
                    mSurroundSoundFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "SURROUND_SOUND category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.AUX_VOLUME_OFFSET:
                if (mAuxVolumeOffsetSettingsFragment != null) {
                    mAuxVolumeOffsetSettingsFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "AUX_VOLUME_OFFSET category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.AUTO_PLAY:
                if (mAutoPlayFragment != null) {
                    mAutoPlayFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "AUTO_PLAY category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.RADIO_OFF_WITH_DOOR:
                if (mRadioOffWithDoorFragment != null) {
                    mRadioOffWithDoorFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "RADIO_OFF_WITH_DOOR category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.AUTO_ON_RADIO:
                if (mAutoRadioOnFragment != null) {
                    mAutoRadioOnFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "AUTO_ON_RADIO category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.LOUDNESS:
                if (mLoudnessFragment != null) {
                    mLoudnessFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "Loudness category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            case MediaConstants.SettingsCategoryId.VOLUME_ADJUSTMENT:
                if (mVolumeAdjustmentFragment != null) {
                    mVolumeAdjustmentFragment.updateView();
                } else {
                    TraceLog.log(Log.WARN, TAG, "Volume Adjustment category is not active");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_CAT_NOT_ACTIVE);
                }
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "Invalid settings category");
                mLogUtility.warn(MediaHmiLogIds
                        .MEDIA_HMI_SETTINGS_FRAG_UPDT_CURR_SETTING_VIEW_INVALD_ITM_SELECTED);
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the siriusxm settings index.
     * @param sxmSettingsIndex : Index of siriusxm tab.
     */
    public void setSxmSettingsIndex(int sxmSettingsIndex) {
        sSxmSettingsIndex = sxmSettingsIndex;
    }

    /**
     * @brief Call back method for getting the status of onViewCreated for Sirius settings fragment.
     */
    @Override
    public void callback() {
        onRemoveSettingsListFragment();
    }

    /**
     * @brief Method to handle Siriusxm click status.
     * @param sxmStatus : Click from SiriusXm.
     */
    @Override
    public void setFromSxmStatus(int sxmStatus) {
        mFromSxm = sxmStatus;
    }

    /**
     * @brief Method to get Siriusxm status.
     * @return Int : sxm status
     */
    @Override
    public int getFromSxmStatus() {
        return MediaConstants.DEFAULT_SHOWING_STATUS;
    }

    /**
     * @brief Method to set SiriusXM Setting page on button click.
     */
    @Override
    public void addSettingFragment() {
        addSettingsListFragment();
    }

    /**
     * @brief Method to notify sports team alert status.
     * @param position      : Selected sports team position.
     * @param alertStatus   : Sports team alert status.
     */
    @Override
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) {
        if (mSiriusxmSportsNotificationFragment != null
                && mSiriusxmSportsNotificationFragment.isVisible()) {
            mSiriusxmSportsNotificationFragment.onNotifySportsTeamAlertStatus(position, alertStatus);
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, "mSiriusxmSportsNotificationFragment is null");
        }
    }
}
