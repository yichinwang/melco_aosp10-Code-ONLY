/**
 * @file        MediaFragment.java
 * @brief       This file contains the media fragment implementation
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.PAGE_POSITION;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.PagerAdapter;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.MediaMenuBarSupportManager;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.IDispatchTouchEventListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabInfoPopupFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.notifications.NotificationCenterManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.PagerFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief   Implementation for MediaFragment class.
 *          MediaFragment contains the implementations required for MediaFragment class which
 *          extends MediaBaseFragment. MediaFragment contains objects of other fragments
 *          for loading different fragments from MediaFragment.
 */
public class MediaFragment extends MediaBaseFragment implements IMediaView, IRootUpdater,
        MultiPagerFragment.IPageChangeListener, MultiPagerFragment.IMultiPagerAddListener,
        IDispatchTouchEventListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;



    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store ActivityContext.
     */
    private Context mActivityContext;

    /**
     * Variable to check whether Media is initialized or not.
     */
    private boolean mIsMediaInitialized = MediaConstants.CONST_FALSE;

    /**
     * List of PagerFragments.
     */
    private ArrayList<PagerFragment> mPagerFragments = new ArrayList<>();

    /**
     * Array to store the list of Pager Fragments to use.
     */
    private MultiPagerFragment mMultiPagerFragment;

    /**
     * Variable to store object of IMediaPresenter interface.
     */
    private IMediaPresenter mMediaPresenter;

    /**
     * Variable to store object of PlayingSinglePaneFragment
     */
    private PlayingSinglePaneFragment mPlayingSinglePaneFragment;

    /**
     * Variable to store object of PlayingMultiPaneVerticalFragment
     */
    private PlayingMultiPaneVerticalFragment mPlayingMultiPaneVerticalFragment;

    /**
     * Variable to store instance of onResume.
     */
    private boolean mOnResume;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store object of Intent.
     */
    private Intent mIntent;

    /**
     * Variable to store SettingsFragment object.
     */
    private SettingsFragment mSettingsFragment;

    /**s
     * Variable to store BrowseFragment object.
     */
    private BrowseFragment mBrowseFragment;

    /**
     * Variable to store media initialize time out runnable.
     */
    private Handler mMediaInitTimeoutHandler = new Handler();

    /**
     * Variable to store screen resolution for 10.25screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1l screen
     */
    private boolean mScreenDensityTpol = false;

    /**
     * Variable to store screen resolution for 10.1p screen
     */
    private boolean mScreenDensityTpop = false;

    /**
     * Variable to store activity name
     */
    private String mTopActivity;

    /**
     * Variable to store the last click time of BrowseEnter button.
     */
    private long mLastClickTime = MediaConstants.CONST_ZERO;

    /**
     * Variable to store media timeout action.
     */
    private Runnable mMediaInitTimeoutAction = () -> {
        TraceLog.entryLog();
        if (!mIsMediaInitialized) {
            TraceLog.log(TAG, "Not initialized hmi");
            if (isAdded()) {
                mMediaPresenter.initialize(getContext(), MediaConstants.ApplicationType.MEDIA_HMI);
                mMediaInitTimeoutHandler.postDelayed(this.mMediaInitTimeoutAction,
                        MediaConstants.MEDIA_INITIALIZE_TIME_OUT_DELAY);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_INVOKED);
            } else {
                TraceLog.log(TAG, "Fragment not added");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ADDED);
            }
        } else {
            TraceLog.log(TAG, "HMI already initialized");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ON_MEDIA_INITIALIZE_TIMEOUT_ACTION_COMPLETED);
        }
        TraceLog.exitLog();
    };

    /**
     * Broadcast receiver to receiver sxm artist and song notification screen transition.
     */
    private BroadcastReceiver mSxmNotificationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.log(Log.INFO, TAG, "onReceive mSxmNotificationReceiver");
            switchTab(MediaConstants.TabIndex.PLAYING);
        }
    };

    /**
     * @brief Media Fragment Constructor.
     *        Initialize the different fragments, Media Presenter and MediaBaseFragment class.
     */
    public MediaFragment() {
        //Create media presenter
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMediaPresenter = new MediaPresenterImpl(this);
        initBaseFragment(mMediaPresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MediaFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : Current view instance.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View inflatedView = inflater.inflate(R.layout.fragment_media, container, false);
        mActivityContext = inflatedView.getContext();
        mContext = inflatedView.getContext().getApplicationContext();
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpol = MediaUtils.isTenPointOneL(mContext);
        mMediaPresenter.initialize(getContext(), MediaConstants.ApplicationType.MEDIA_HMI);
        mScreenDensityTpop = MediaUtils.isTenPointOneP(mContext);
        mMediaInitTimeoutHandler.postDelayed(mMediaInitTimeoutAction, MediaConstants.MEDIA_INITIALIZE_TIME_OUT_DELAY);
        if ((MediaUtils.isEightPointFour(mContext)) || MediaUtils.isTenPointOneL(mContext)) {
            Activity activity = getActivity();
            if (activity instanceof MediaMainActivity) {
                MediaMainActivity mainActivity = (MediaMainActivity) activity;
                mainActivity.registerTouchDispatchListener(this);
            }
        }
        TraceLog.exitLog();
        return inflatedView;
    }


    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        // Making onResume status as true.
        mOnResume = true;
        mMediaPresenter.setAppActiveStatus(MediaConstants.ActiveTag.ACTIVE);
        // Notify when media module in resume state.
        mMediaPresenter.onMediaResume();
        if (getCurrentTabIndex() == MediaConstants.TabIndex.PLAYING) {
            // Assigning current selected fragment as last used fragment.
            mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        }
        mIntent = MediaMainActivity.getCustomIntent();
        if (mIntent != null) {
            checkIntent(mIntent);
        }
        MediaMainActivity.setCustomIntent(null);
        mContext.registerReceiver(mSxmNotificationReceiver,
                new IntentFilter(SiriusXmConstants.ACTION_POPUP_SWITCH_SCREEN));
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        hideAllMediaPopup(true);
        mFragmentLog.logOnPause();
        // Making onResume status as false.
        mOnResume = false;
        // Notify when media module in pause state.
        mMediaPresenter.onMediaPause();
        mMediaPresenter.setAppActiveStatus(MediaConstants.ActiveTag.INACTIVE);
        mContext.unregisterReceiver(mSxmNotificationReceiver);
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.entryLog();
        //De-initialize media
        mMediaPresenter.deInitialize();
        mMediaInitTimeoutHandler.removeCallbacks(mMediaInitTimeoutAction);
        if ((MediaUtils.isEightPointFour(mContext)) || MediaUtils.isTenPointOneL(mContext)) {
            Activity activity = getActivity();
            if (activity instanceof MediaMainActivity) {
                MediaMainActivity mainActivity = (MediaMainActivity) activity;
                mainActivity.unregisterTouchDispatchListener(this);
            }
        }
        // For unRegistering Notification broadcast listener.
        NotificationCenterManager.getInstance(mContext).unRegisterReceiver();
        mActivityContext = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to check whether the media is initialized or not.
     * @param status : media initialize status(true/false).
     */
    @Override
    public void onMediaInitialize(boolean status) {
        TraceLog.entryLog();
        if (isAdded()) {
            mIsMediaInitialized = status;
            if (!mIsMediaInitialized) {
                TraceLog.log(Log.WARN, TAG, "onMediaInitialize: Media not initialized");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ON_MEDIA_INITIALIZE_NOT_INITIALIZED);
                hideNoTimeoutPopup();
                showProgressBar(MediaConstants.CONST_TRUE);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HIM_MEDIA_FRAG_ON_MEDIA_INITIALIZED);
                mMediaInitTimeoutHandler.removeCallbacks(mMediaInitTimeoutAction);
                SourceStateInfo sourceState = mMediaPresenter.getCurrentSourceState();
                handleSourceType(sourceState);
            }
            if (mIsMediaInitialized && mOnResume) {
                // Registering HMI external input key services for first time.
                mMediaPresenter.onMediaResume();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onMediaInitialize : Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_ON_MEDIA_INITIALIZE);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the source type and load the tabs accordingly
     * @param sourceState : Object of SourceStateInfo.
     */
    private void handleSourceType(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        int sourceType;
        if (MediaMainActivity.getExplicitSource() != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            sourceType = MediaMainActivity.getExplicitSource();
            switchSource(sourceType);
            sourceState.setSourceType(sourceType);
        }
        loadMediaFragment(sourceState);
        if (MediaMainActivity.getExplicitTabIndex() != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            loadAudioTab(MediaConstants.TabIndex.SETTINGS);
        }
        if (MediaMainActivity.getSxmSettingsIndex() == MediaConstants.TabIndex.SETTINGS) {
            TraceLog.log(Log.INFO, TAG, "handleSourceType sxm navigation");
            loadSxmTab(MediaConstants.TabIndex.SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide no time out popup after IGN.
     */
    private void hideNoTimeoutPopup() {
        TraceLog.entryLog();
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is selected.
     * @param position : Position of the selected page.
     */
    @Override
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "position : " + position);
        if (position == MediaConstants.TabIndex.SETTINGS
                && ServiceInterfaceManager.getInstance().getSiriusHmiData().getIsSelectedIndex()
                != MediaConstants.SettingsCategoryId.SIRIUSXM_SETTINGS) {
            mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SETTINGS_FRAGMENT);
        }
        ServiceInterfaceManager serviceInterfaceManager = ServiceInterfaceManager.getInstance();
        if (serviceInterfaceManager != null && serviceInterfaceManager.getMediaHmiData() != null) {
            serviceInterfaceManager.getMediaHmiData().setTabIndex(position);
        }
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);

        if (mPlayingSinglePaneFragment != null && mPlayingSinglePaneFragment.isAdded()) {
            mPlayingSinglePaneFragment.onPageSelected(position);
            mPlayingSinglePaneFragment.showHideTracksPopup(View.GONE);
        }
        if (mPlayingMultiPaneVerticalFragment != null && mPlayingMultiPaneVerticalFragment.isAdded()) {
            mPlayingMultiPaneVerticalFragment.onPageSelected(position);
            mPlayingMultiPaneVerticalFragment.showHideTracksPopup(View.GONE);
        }
        if (mMediaPresenter.getCurrentSourceState() != null) {
            MediaLiveModelImpl.getInstance()
                    .updateStatusBar(mMediaPresenter.getCurrentSourceState());
        }
        TraceLog.exitLog();
    }


    /**
     * @brief This method used to switch tabs.
     * @param position : position value.
     */
    @Override
    public void switchTab(int position) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (!mIsMediaInitialized) {
                TraceLog.log(Log.ERROR, TAG, "switchTab: Media not initialized");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_SWITCH_TAB_MEDIA_NOT_INITIALIZED);
            } else {
                loadSelectedTab(position);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "switchTab: Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_SWITCH_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to switch tabs after ign.
     * @param position : position value.
     */
    public void switchTabAfterIgn(int position) {
        TraceLog.entryLog();
        if (isAdded()) {
            updatePlayingTab(true);
            if (!mIsMediaInitialized) {
                TraceLog.log(Log.ERROR, TAG, "switchTab: Media not initialized");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_SWITCH_TAB_MEDIA_NOT_INITIALIZED);
            } else {
                new Handler().post(() -> {
                    if (mMultiPagerFragment != null) {
                        if (position != MediaConstants.TabIndex.BROWSE && getCurrentTabIndex() == position) {
                            showHideMediaTab(MediaConstants.CONST_TRUE);
                        }
                        if ((isSourcePopupSupported())
                                && mMediaPresenter.getTopActivity() == Constants.ScreenName.MEDIA) {
                            TraceLog.log(Log.INFO, TAG, "switchTab getTopActivity :: "
                                    + mMediaPresenter.getTopActivity());
                            setCaretIconForSelectedTab(position);
                        }
                        mMultiPagerFragment.switchTab(position);
                        showProgressBar(MediaConstants.CONST_FALSE);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_SWITCH_TAB, position);
                        TraceLog.log(TAG, "MediaFragment loadSelectedTabAfterIgn " + position);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "mMultiPagerFragment is null");
                    }
                });
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "switchTab: Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_SWITCH_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change.
     * @param sourceStateInfo : Source state info.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        // Checking fragment status.
        if (isAdded()) {
            if (sourceStateInfo != null) {
                hideAllMediaPopup(false);
                if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    switchTab(MediaConstants.TabIndex.PLAYING);
                    mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                    updatePlayingTab(true);
                    TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange value playing");
                } else if (sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    if (SiriusxmConstants.Screen.RECOMMENDED.equals(mMediaPresenter.getSxmNotificationScreen())) {
                        updateBrowseTab(true);
                        removeBackgroundImage();
                        TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange value recommended");
                        switchTab(MediaConstants.TabIndex.BROWSE);
                    } else if (SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION
                            .equals(mMediaPresenter.getSxmNotificationScreen())
                            || SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION
                            .equals(mMediaPresenter.getSxmNotificationScreen())) {
                        TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange value settings");
                        switchTab(MediaConstants.TabIndex.SETTINGS);
                    } else {
                        switchTab(MediaConstants.TabIndex.PLAYING);
                        mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                        TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange value playing");
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange event not handled ");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaFragment onNotifySourceStateChange sourceStateInfo");
            }

        } else {
            TraceLog.log(Log.ERROR, TAG, "fragment is not added");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source change from radio service
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    updatePlayingTab(true);
                    switchTab(MediaConstants.TabIndex.PLAYING);
                    if (sourceStateInfo.getSourceType() != Constants.SourceType.SIRIUS_XM) {
                        mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                    }
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "onWaveBandChanged currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "fragment is not added");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Funtion to notify the camera state
     * @param cameraState : camera State
     */
    @Override
    public void onNotifyCameraStatus(int cameraState) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_REAR_CAMERA_STATE_STATUS, cameraState);
        TraceLog.log(Log.INFO, TAG, "cameraState : " + cameraState);
        TraceLog.exitLog();
    }

    /**
     * @brief Default function to notify device connection status
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            SourceStateInfo sourceState = mMediaPresenter.getCurrentSourceState();
            if (sourceState != null && deviceConnectionInfo != null) {
                int currentSource = sourceState.getSourceType();
                int connectedSource = deviceConnectionInfo.getSourceType();
                int connectionStatus = deviceConnectionInfo.getConnectionStatus();
                TraceLog.log(Log.INFO, TAG, "connectedDevice : " + connectedSource);
                TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ON_NOTIFY_DEV_CONN_CHNG,
                        new Integer[]{connectedSource, currentSource, connectionStatus});
                if (MediaUtils.isMediaSource(connectedSource)
                        && (connectionStatus == Constants.ConnectionStatus.CONNECTED
                        || connectionStatus == Constants.ConnectionStatus.DISCONNECTED)) {
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP);
                }

                if (connectedSource == currentSource
                        && MediaUtils.isMediaSource(connectedSource)
                        && (connectionStatus == Constants.ConnectionStatus.CONNECTED
                        || connectionStatus == Constants.ConnectionStatus.DISCONNECTED)) {
                    handleHidePopupOnDeviceConnection(currentSource, connectionStatus);
                    if (connectedSource == Constants.SourceType.CP_PROJECTION
                            && connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                        if (getCurrentTabIndex() == MediaConstants.TabIndex.BROWSE) {
                            switchTab(MediaConstants.TabIndex.PLAYING);
                        }
                        updateBrowseTab(false);
                    } else if (!mMediaPresenter.isLastProjectionSource(currentSource)
                            && !isUsbDeviceConnectedAsProjection(currentSource)) {
                        switchTab(MediaConstants.TabIndex.PLAYING);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "condition not satisfied");
                    }
                    updatePlayingTab(true);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "currentSourceStatus or deviceConn is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaFragment onNotifyDeviceConnectionChange sourceState, deviceConnectionInfo");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Is added failed");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_ON_NOTIFY_DEV_CONN_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if all the popups should be hidden.
     * @param currentSource : current source.
     * @param connectionStatus : connection status.
     */
    private void handleHidePopupOnDeviceConnection(int currentSource, int connectionStatus) {
        TraceLog.entryLog();
        if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED
                && !(currentSource == Constants.SourceType.CP_PROJECTION
                || currentSource == Constants.SourceType.AA_PROJECTION
                || currentSource == Constants.SourceType.CL_PROJECTION)) {
            hideAllMediaPopup(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if the connected device is projection or not.
     * @param currentSource : source.
     * @return : true if usb device is connected as projection source.
     */
    private boolean isUsbDeviceConnectedAsProjection(int currentSource) {
        TraceLog.entryLog();
        int connectionStatus = mMediaPresenter.getConnectionStatus(currentSource);
        boolean isUsbDeviceConnected  = mMediaPresenter.isProjection(currentSource)
                && (currentSource == Constants.SourceType.USB1
                || currentSource == Constants.SourceType.USB2)
                && connectionStatus == Constants.ConnectionStatus.CONNECTED;
        TraceLog.log(TAG, "isUsbDeviceConnectedAsProjection :" + isUsbDeviceConnected);
        TraceLog.exitLog();
        return isUsbDeviceConnected;
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        super.onTuneKnobBrowseEnter();
        if (SystemClock.elapsedRealtime() - mLastClickTime
                < MediaConstants.MULTIPLE_BROWSE_ENTER_ACTION_DELAY) {
            mLogUtility.info(MediaHmiLogIds.MULTIPLE_BROWSE_ENTER_ACTION_IGNORED);
            return;
        }
        mLastClickTime = SystemClock.elapsedRealtime();
        if (isAdded() && mMediaPresenter.getCurrentFragment()
                != MediaConstants.FragmentsTag.WIDGET_SOURCE_FRAGMENT) {
            int sourceState = mMediaPresenter.getCurrentSourceState().getSourceType();
            if (getCurrentTabIndex() == MediaConstants.TabIndex.PLAYING
                    && sourceState == Constants.SourceType.SIRIUS_XM) {
                if (mMediaPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_FORYOU_FRAGMENT
                        || mMediaPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.PRESET_FRAGMENT) {
                    mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                }
            }
            int currentFragment = mMediaPresenter.getCurrentFragment();
            int settingsActiveCategoryId = mMediaPresenter.getSettingsActiveCategoryId();
            TraceLog.log(Log.INFO, TAG, "getCurrentFragment: " + currentFragment);
            // Checking whether the playing fragment is visible or not.
            if (currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT
                    || currentFragment == MediaConstants.FragmentsTag.SOURCE_FRAGMENT
                    || (currentFragment == MediaConstants.FragmentsTag.SETTINGS_FRAGMENT
                    && settingsActiveCategoryId != MediaConstants.SettingsCategoryId.SETTINGS_LIST)) {
                // Loading browse fragment.
                if (mMultiPagerFragment != null) {
                    if (mMultiPagerFragment.getTabStatus(MediaConstants.TabIndex.BROWSE)) {
                        switchTab(MediaConstants.BROWSE_TAB_POSITION);
                    } else {
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_GET_PAGE_TAB_STATUS, false);
                        TraceLog.log(Log.WARN, TAG, "getTabStatus false");
                    }
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_CURRENT_FRAGMENT, currentFragment);
                TraceLog.log(Log.WARN, TAG, "Current fragment is not playing and source fragment");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        // Updating the variable status while preset button pressed.
        TraceLog.log(Log.INFO, TAG, "onPresetButtonPressed:");
    }

    /**
     * @brief Method to get the current tab index.
     * @return int : current tab index.
     */
    public int getCurrentTabIndex() {
        TraceLog.entryLog();
        int currentPageIndex = MediaConstants.INVALID_POSITION;
        if (isAdded() && mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
            currentPageIndex = mMultiPagerFragment.getCurrentPageIndex();

            //CACAQ-9832 : Handle caret icon display during tab switch.
            if (isSourcePopupSupported()) {
                TraceLog.log(Log.INFO, TAG, "getCurrentTabIndex 8.4/10.1L");
                if (mMediaPresenter.getTopActivity() == Constants.ScreenName.MEDIA) {
                    TraceLog.log(Log.INFO, TAG, "getTopActivity :: " + mMediaPresenter.getTopActivity());
                    mLogUtility.info(MediaHmiLogIds.CURRENT_TAB_GET_TOP_ACTIVITY, mMediaPresenter.getTopActivity());
                    setCaretIconForSelectedTab(currentPageIndex);
                }
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "mMultiPagerFragment is null or not initialized");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mMultiPagerFragment is null or not initialized");
        }
        TraceLog.log(Log.INFO, TAG, "currentPageIndex : " + currentPageIndex);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_GET_CURRENT_TAB_INDEX, currentPageIndex);
        TraceLog.exitLog();
        return currentPageIndex;
    }

    /**
     * @brief Method to show or hide progress bar.
     * @param isVisible : flag to show or hide.
     */
    private void showProgressBar(boolean isVisible) {
        TraceLog.entryLog();
        Activity activity = getActivity();
        if (activity instanceof MediaMainActivity) {
            MediaMainActivity mainActivity = (MediaMainActivity) activity;
            mainActivity.showProgressBar(isVisible);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method used to update the view pager.
     */
    @Override
    public void updateViewPager() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (!mIsMediaInitialized) {
                TraceLog.log(Log.ERROR, TAG, "updateViewPager : Media not initialized");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_UPDATE_VIEW_PAGER_MEDIA_NOT_INITIALIZED);
            } else {
                Handler handler = new Handler();
                handler.post(() -> {
                    if (mMultiPagerFragment != null && isAdded()) {
                        mMultiPagerFragment.updateViewPager();
                    }
                });
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateViewPager: Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_VIEW_PAGER);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get formatted tab name
     * @param sourceType : Source type.
     */
    private String formatPlayingTabName(int sourceType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SourceType " + sourceType);
        int deviceType;
        String deviceName;
        if (sourceType == Constants.SourceType.RADIO_AM) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_textview_src_am);
        } else if (sourceType == Constants.SourceType.RADIO_FM) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_textview_src_fm);
        } else {
            deviceType = mMediaPresenter.getLastAttachedDeviceType(sourceType);
            TraceLog.log(Log.INFO, TAG, "DeviceType " + deviceType);
            deviceName = MediaUtils.getSourceNameUpdate(mContext,
                    sourceType, deviceType);
        }

        if (deviceName.contains(MediaConstants.SOURCE_NAME_AUX)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_aux_textview_src);
        } else if (deviceName.equals(MediaConstants.SOURCE_NAME_USB)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_playing_src_usb);
        } else if (deviceName.contains(MediaConstants.SOURCE_NAME_USB_ONE)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_playing_src_usb_one);
        } else if (deviceName.contains(MediaConstants.SOURCE_NAME_USB_TWO)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_playing_src_usb_two);
        } else if (deviceName.contains(MediaConstants.SOURCE_NAME_IPOD)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_playing_src_ipod);
        } else if (deviceName.contains(MediaConstants.SOURCE_NAME_ANDROID_AUTO)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_projection_button_android);
        } else if (deviceName.contains(MediaConstants.SOURCE_NAME_CARPLAY)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_playing_src_carplay);
        } else if (deviceName.contains(MediaConstants.SOURCE_NAME_CARLIFE)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_playing_src_carlife);
        } else if (deviceName.contains(MediaConstants.SOURCE_NAME_ALEXA)) {
            deviceName = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.app_drawer_content_alexa_short_name);
        } else {
            TraceLog.log(Log.INFO, TAG, "formatPlayingTabName invalid device name");
        }

        TraceLog.log(Log.INFO, TAG, "DeviceName " + deviceName);
        String tabName = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_playing_source_name);
        String formattedTabName = null;
        formattedTabName = String.format(tabName, deviceName);
        TraceLog.log(Log.INFO, TAG, "Tabname" + formattedTabName);
        TraceLog.exitLog();
        return formattedTabName;
    }

    /**
     * @brief Method to update playing tab name
     * @param sourceType : Source type.
     */
    private void setPlayingTabName(int sourceType) {
        TraceLog.entryLog();
        String tabTitle = formatPlayingTabName(sourceType);
        if (!TextUtils.isEmpty(tabTitle)) {
            if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
                mMultiPagerFragment.setTabTitleAt(MediaConstants.TabIndex.PLAYING, tabTitle);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for load media fragment.
     * @param sourceState : Source state.
     */
    private void loadMediaFragment(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        if (!mIsMediaInitialized) {
            TraceLog.log(Log.ERROR, TAG, "loadMediaFragment: Media not initialized");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_MEDIA_NOT_INITIALIZED);
        } else {
            if (sourceState != null) {
                int sourceType = sourceState.getSourceType();
                TraceLog.log(Log.INFO, TAG, "sourceType:" + sourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_SRC_TYPE, sourceType);

                Fragment fragment =
                        getFragmentManager().findFragmentById(R.id.multi_pager_container);
                if (fragment == null && mMultiPagerFragment == null) {
                    PagerFragment pagerFragment;
                    pagerFragment = new PagerFragment();
                    pagerFragment.setFragmentTabName(MediaUtils.getStringResource(
                            mContext, hmi.common.resources.R.string.media_tabview_name_source));
                    if (mScreenDensityEpf || mScreenDensityTpol) {
                        pagerFragment.setFragment(new SourceSinglePaneLargeSizeFragment());
                    } else {
                        pagerFragment.setFragment(new SourceSinglePaneSmallSizeFragment());
                    }
                    mPagerFragments.add(MediaConstants.TabIndex.SOURCE, pagerFragment);
                    TraceLog.log(Log.DEBUG, TAG, "Source tab added");
                    mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_SRC_TAB_ADDED);

                    pagerFragment = new PagerFragment();
                    if (sourceType == Constants.SourceType.SIRIUS_XM) {
                        String tabNamePrefix = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_playing_source_name);
                        String siriusSrcName = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.app_drawer_content_sirius_name);
                        String formattedName = String.format(tabNamePrefix, siriusSrcName);
                        pagerFragment.setFragmentTabName(MediaUtils.getStringResource(
                                mContext, formattedName));

                    } else {
                        pagerFragment.setFragmentTabName(formatPlayingTabName(sourceType));
                    }
                    if (mScreenDensityTpop) {
                        mPlayingMultiPaneVerticalFragment = new PlayingMultiPaneVerticalFragment();
                        pagerFragment.setFragment(mPlayingMultiPaneVerticalFragment);
                    } else {
                        mPlayingSinglePaneFragment = new PlayingSinglePaneFragment();
                        pagerFragment.setFragment(mPlayingSinglePaneFragment);
                    }

                    mPagerFragments.add(MediaConstants.TabIndex.PLAYING, pagerFragment);
                    TraceLog.log(Log.DEBUG, TAG, "Playing tab added");
                    mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_PLYING_TAB_ADDED);

                    pagerFragment = new PagerFragment();
                    pagerFragment.setFragmentTabName(MediaUtils.getStringResource(
                            mContext,
                            hmi.common.resources.R.string.media_tabview_name_browse));

                    if (mScreenDensityTptf || mScreenDensityEpf || mScreenDensityTpol) {
                        TraceLog.log(Log.DEBUG, TAG, "ScreenSize.EIGHT_POINT_FOUR "
                                + "or ScreenSize.TEN_POINT_TWO_FIVE or ScreenSize.TEN_POINT_ONE");
                        mBrowseFragment = new BrowseMultiPaneHorizontalFragment();
                        TraceLog.log(Log.DEBUG, TAG, "BrowseMultiPaneHorizontalFragment added");
                        mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPANE_BROWSE_TAB_ADDED);

                    } else if (mScreenDensityTpop) {
                        mBrowseFragment = new BrowseMultiPaneVerticalFragment();
                        TraceLog.log(Log.DEBUG, TAG, "BrowseMultiPaneVerticalFragment added");
                        mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPANE_VERTICAL_BROWSE_TAB_ADDED);
                    } else {
                        mBrowseFragment = new BrowseSinglePaneFragment();
                        TraceLog.log(Log.DEBUG, TAG, "BrowseSinglePaneFragment added");
                        mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_BROWSE_TAB_ADDED);
                    }
                    pagerFragment.setFragment(mBrowseFragment);
                    mPagerFragments.add(MediaConstants.TabIndex.BROWSE, pagerFragment);
                    pagerFragment = new PagerFragment();
                    pagerFragment.setFragmentTabName(MediaUtils.getStringResource(
                            mContext, hmi.common.resources.R.string.media_tabview_name_settings));
                    if (mScreenDensityEpf || mScreenDensityTpol || mScreenDensityTptf) {
                        mSettingsFragment = new SettingsMultiPaneHorizontalFragment();
                    } else if (mScreenDensityTpop) {
                        mSettingsFragment = new SettingsMultiPaneVerticalFragment();
                    } else {
                        mSettingsFragment = new SettingsSinglePaneFragment();
                    }
                    mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                    pagerFragment.setFragment(mSettingsFragment);
                    mPagerFragments.add(MediaConstants.TabIndex.SETTINGS, pagerFragment);
                    TraceLog.log(Log.DEBUG, TAG, "Settings tab added");
                    mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_SETTINGS_TAB_ADDED);

                    mMultiPagerFragment = new MultiPagerFragment();
                    mMultiPagerFragment.addOnPageChangeListener(this);
                    mMultiPagerFragment.setMultiPagerAddListener(this);
                    ArrayList<PagerFragment> pagerFragmentInitialList = new ArrayList<>();
                    for (int i = 0; i < mPagerFragments.size(); i++) {
                        if (i == MediaConstants.TabIndex.PLAYING) {
                            Bundle bundle = new Bundle();
                            bundle.putInt(PAGE_POSITION, MediaConstants.TabIndex.PLAYING);
                            mPagerFragments.get(MediaConstants.TabIndex.PLAYING).getFragment().setArguments(bundle);
                            pagerFragmentInitialList.add(mPagerFragments.get(MediaConstants.TabIndex.PLAYING));
                        } else {
                            InitialLoadingFragment initialLoadingFragment = new InitialLoadingFragment();
                            Bundle bundle = new Bundle();
                            bundle.putInt(PAGE_POSITION, i);
                            initialLoadingFragment.setArguments(bundle);
                            PagerFragment pager = new PagerFragment();
                            pager.setFragmentTabName(mPagerFragments.get(i).getFragmentTabName());
                            pager.setFragment(initialLoadingFragment);
                            pagerFragmentInitialList.add(pager);
                        }
                    }
                    mMultiPagerFragment.setPagerFragments(pagerFragmentInitialList);
                    try {
                        getChildFragmentManager().beginTransaction()
                                .replace(R.id.multi_pager_container, mMultiPagerFragment)
                                .commitAllowingStateLoss();
                        MediaIndexingStatus indexingStatus = mMediaPresenter.getIndexingStatus();
                        updateBrowseTab(isEnableBrowse(sourceState, indexingStatus));
                    } catch (IllegalStateException e) {
                        TraceLog.exceptionLog("MultiPagerFragment add Failed", e);
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPAGER_FRAG_ADD_FAILED);
                    }
                    // for switching to sxm settings from vehicle settings & popup screens.
                    if (mMediaPresenter.getSxmNotificationScreen() != null
                            && !mMediaPresenter.getSxmNotificationScreen().equals(SiriusxmConstants.Screen.NONE)) {
                        TraceLog.log(Log.INFO, TAG, "load fragment screen value"
                                + mMediaPresenter.getSxmNotificationScreen());
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_SOURCE_SWITCH_SXM,
                                "notificationscreen" + mMediaPresenter.getSxmNotificationScreen());
                        handleSxmScreenNavigation(mMediaPresenter.getSxmNotificationScreen());
                    } else {
                        int tabPosition = checkTabPosition();
                        TraceLog.log(Log.INFO, TAG, "inside else load fragment" + tabPosition);
                        if (tabPosition == MediaConstants.TabIndex.SETTINGS) {
                            switchTab(MediaConstants.TabIndex.SETTINGS);
                        } else {
                            // for last mode From Radio Off (deep sleep or Suspend to RAM) to Radio On
                            switchTab(MediaConstants.TabIndex.PLAYING);
                        }
                    }
                    updatePlayingTabState();
                } else {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_UPDT_ALL_FRAG_VIEW);
                    updateFragment(MediaConstants.TabIndex.PLAYING);
                    updateFragment(MediaConstants.TabIndex.SOURCE);
                    updateFragment(MediaConstants.TabIndex.BROWSE);
                    updateFragment(MediaConstants.TabIndex.SETTINGS);
                    switchTabAfterIgn(MediaConstants.TabIndex.PLAYING);
                    TraceLog.log(Log.WARN, TAG,
                            "onMediaInitialize: Media fragments already loaded");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_MEDIA_FRAG_FRAG_ALREADY_ADDED);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "MultiPagerFragment already added");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_MULTIPAGER_FRAG_ALREADY_ADDED);
            }
        }
    }

    /**
     * @brief Method to refresh the fragment after service has becomes ready.
     * @param pagerFragmentIndex : pager Fragment index.
     */
    private void updateFragment(int pagerFragmentIndex) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateFragment pagerFragmentIndex" + pagerFragmentIndex);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_UPDT_FRAG_VIEW_FRAG_INDEX, pagerFragmentIndex);
        if (mPagerFragments != null && pagerFragmentIndex < mPagerFragments.size()) {
            PagerFragment pagerFragment = mPagerFragments.get(pagerFragmentIndex);
            if (pagerFragment != null) {
                Fragment fragment = pagerFragment.getFragment();
                switch (pagerFragmentIndex) {
                    case MediaConstants.TabIndex.SOURCE:
                        if (fragment instanceof SourceFragment) {
                            ((SourceFragment) fragment).updateView();
                        }
                        break;
                    case MediaConstants.TabIndex.PLAYING:
                        if (fragment instanceof PlayingFragment) {
                            ((PlayingFragment) fragment).updateView();
                        }
                        break;
                    case MediaConstants.TabIndex.BROWSE:
                        if (fragment instanceof BrowseFragment) {
                            ((BrowseFragment) fragment).updateView();
                            if (fragment instanceof  BrowseSinglePaneFragment) {
                                ((BrowseSinglePaneFragment) fragment).setAmScannedStatus(false);
                                ((BrowseSinglePaneFragment) fragment).setFmScannedStatus(false);
                            } else if (fragment instanceof BrowseMultiPaneHorizontalFragment) {
                                ((BrowseMultiPaneHorizontalFragment) fragment).setAmScannedStatus(false);
                                ((BrowseMultiPaneHorizontalFragment) fragment).setFmScannedStatus(false);
                            } else {
                                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                        "Not instanceof BSPF and BMPHF");
                            }
                        }
                        break;
                    case MediaConstants.TabIndex.SETTINGS:
                        if (fragment instanceof SettingsFragment) {
                            ((SettingsFragment) fragment).updateView(false);
                        }
                        break;
                    default:
                        TraceLog.log(Log.INFO, TAG, "updateFragment pagerFragmentIndex not handled");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_LOAD_UPDT_FRAG_VIEW_NOT_HANDLE);
                        break;
                }
                String tabTitle = getTabTitle(pagerFragmentIndex);
                if (!TextUtils.isEmpty(tabTitle) && mMultiPagerFragment != null) {
                    mMultiPagerFragment.setTabTitleAt(pagerFragmentIndex, tabTitle);
                }
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "mPagerFragments is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaFragment updateFragment mPagerFragments");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief To enable browse tab based on selected source.
     * @param enableBrowseTab : Variable used to identify enabled or disabled state of BROWSE TAB.
     */
    public void updateBrowseTab(boolean enableBrowseTab) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "enableBrowseTab" + enableBrowseTab);
        if (isAdded()) {
            Handler handler = new Handler();
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_BROWSE_TAB, enableBrowseTab);
            handler.post(() -> {
                if (mMultiPagerFragment != null && isAdded()) {
                    mMultiPagerFragment.setTabState(MediaConstants.TabIndex.BROWSE, enableBrowseTab);
                    if (mPagerFragments != null) {
                        View view = mPagerFragments.get(MediaConstants.TabIndex.BROWSE).getFragment().getView();
                        if (view != null) {
                            if (!enableBrowseTab) {
                                view.setVisibility(View.INVISIBLE);
                            } else {
                                view.setVisibility(View.VISIBLE);
                            }
                        }
                    }

                } else {
                    TraceLog.log(Log.WARN, TAG, "updateBrowseTab MultiPagerFragment not initialized");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_UPDATE_BROWSE_TAB_MEDIA_NOT_INITIALIZED);
                }
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_BROWSE_TAB_NOT_ADDED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show Browse Category View
     */
    public void showBrowseCategoryView() {
        Fragment fragment = mPagerFragments.get(MediaConstants.TabIndex.BROWSE).getFragment();
        if (isAdded() && fragment instanceof BrowseMultiPaneVerticalFragment) {
            ((BrowseMultiPaneVerticalFragment) fragment).showBrowseCategoryView();
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment not instance of BMPVF");
        }
    }

    /**
     * @brief To enable browse tab based on selected source.
     * @param sourceType : Variable used to identify source type.
     */
    public void updatePlayingTabName(int sourceType) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(TAG, " sourceType = [" + sourceType + "]");
            Handler handler = new Handler();
            handler.post(() -> {
                if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised() && isAdded()) {
                    if (sourceType == Constants.SourceType.SIRIUS_XM) {
                        String tabNamePrefix = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_playing_source_name);
                        String siriusSrcName = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.app_drawer_content_sirius_name);
                        String formattedName = String.format(tabNamePrefix, siriusSrcName);
                        mMultiPagerFragment.setTabTitleAt(MediaConstants.TabIndex.PLAYING, formattedName);

                    } else if (sourceType == Constants.SourceType.DAB) {
                        String tabNamePrefix = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_playing_source_name);
                        String dabSrcName = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.dab_textview_label_source_type);

                        String formattedName = String.format(tabNamePrefix, dabSrcName);
                        mMultiPagerFragment.setTabTitleAt(MediaConstants.TabIndex.PLAYING, formattedName);
                    } else {
                        setPlayingTabName(sourceType);
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "updatePlayingTabName MultiPagerFragment not initialized");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_UPADATE_PLYING_TAB_NAME_MEDIA_NOT_INITIALIZED);
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To enable or disable playing tab based on selected source.
     * @param enablePlayingTab : Variable used to identify enabled or disabled state of BROWSE TAB.
     */
    public void updatePlayingTab(boolean enablePlayingTab) {
        TraceLog.entryLog();
        if (isAdded()) {
            Handler handler = new Handler();
            handler.post(() -> {
                if (mMultiPagerFragment != null && isAdded()) {
                    mMultiPagerFragment.setTabState(MediaConstants.TabIndex.PLAYING,
                            enablePlayingTab);
                } else {
                    TraceLog.log(Log.WARN, TAG, "updatePlayingTab MultiPagerFragment not initialized");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_UPDATE_PLAYING_TAB_MEDIA_NOT_INITIALIZED);
                }
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_UPDATE_PLAYING_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the playback ready status.
     * @return boolean : playback ready status.
     */
    private boolean isPlaybackReady(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        boolean status = false;
        if (sourceState != null) {
            int currentSourceStatus = sourceState.getSourceStatus();
            TraceLog.log(Log.INFO, TAG, "currentSourceStatus: " + currentSourceStatus);

            int sourceType = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceType: " + sourceType);

            int connStatus = mMediaPresenter.getConnectionStatus(sourceType);
            TraceLog.log(Log.INFO, TAG, "connStatus: " + connStatus);

            status = MediaUtils.getPlaybackStatus(connStatus, currentSourceStatus, sourceType);
            TraceLog.log(Log.INFO, TAG, "Current source is ready: " + status);

            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ISPLAYBACK_READY,
                    new Integer[]{currentSourceStatus, sourceType, connStatus});
        } else {
            TraceLog.log(Log.WARN, TAG, "isPlaybackReady currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaFragment isPlaybackReady currentSourceStatus");
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to get the browse tab active status.
     * @param sourceState : Current source state
     * @param indexingStatus : Media indexing status
     * @return boolean : browse tab active status.
     */
    private boolean isEnableBrowse(SourceStateInfo sourceState, MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        boolean status = false;
        TraceLog.log(Log.INFO, TAG, "indexingStatus" + indexingStatus);
        if (sourceState != null) {
            int sourceType = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceType: " + sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ISENABLE_BROWSE_SRC_TYPE, sourceType);
            if (sourceType == Constants.SourceType.AUX || sourceType == Constants.SourceType.ALEXA) {
                status = false;
            } else {
                status = isPlaybackReady(sourceState);
                if (status && MediaUtils.isMediaSource(sourceType) && indexingStatus != null) {
                    int indexingProgress = indexingStatus.getIndexingProgress();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ISENABLE,
                            "indexingProgress: " + indexingProgress);
                    status = MediaUtils.getScanStatus(indexingProgress);
                } else if (mMediaPresenter.isProjection(sourceState.getSourceType())) {
                    status = false;
                } else {
                    TraceLog.log(Log.INFO, TAG, "isEnableBrowse invalid source");
                }
            }
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_ISENABLE, "isEnableBrowse: " + status);
        TraceLog.log(Log.INFO, TAG, "status" + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method is to hide all media popups
     * @param isPause : true is called from pause.
     */
    private void hideAllMediaPopup(boolean isPause) {
        TraceLog.entryLog();
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.FILE_ERROR);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.FILE_READING_ERROR);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DEVICE_ERROR);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.NO_MEDIA_FILES);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BROWSE_LOADING);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP);
        if (isPause) {
            new Handler().postDelayed(() -> {
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.PROJECTION_CONNECTION);
                MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE);
            }, MediaConstants.POPUP_HIDE_DELAY_ON_PAUSE);
        } else {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.PROJECTION_CONNECTION);
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.PROJECTION_FUNC_NOT_AVAILABLE);
        }
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.PLEASE_WAIT_USB);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.PLEASE_WAIT_BTA);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.READING);
        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.DRIVER_DISTRACTION);
    }

    /**
     * @brief Method to hide track and info popup
     */
    private void hideTrackInfoPopup() {
        TraceLog.entryLog();
        if (mPlayingSinglePaneFragment != null && mPlayingSinglePaneFragment.isAdded()) {
            mPlayingSinglePaneFragment.showHideTracksPopup(View.GONE);
        }
        if (mPlayingMultiPaneVerticalFragment != null && mPlayingMultiPaneVerticalFragment.isAdded()) {
            mPlayingMultiPaneVerticalFragment.showHideTracksPopup(View.GONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide track and info popup
     */
    private void hidePopupOnMediaPress() {
        TraceLog.entryLog();
        if (mPlayingSinglePaneFragment != null && mPlayingSinglePaneFragment.isAdded()
                && mPlayingSinglePaneFragment.isVisibleTracksPopup()) {
            TraceLog.log(Log.INFO, TAG, "Hiding Tracks popup on media press...!!!");
            mPlayingSinglePaneFragment.showHideTracksInfo(MediaConstants.CONST_FALSE,
                    MediaConstants.CONST_TRUE);
        }
        if (MediaPopupManager.getInstance().isPopupVisible(MediaConstants.MediaPopupId.INFO_POPUP)) {
            TraceLog.log(Log.INFO, TAG, "Hiding info popup on media press...!!!");
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
            if (mPlayingSinglePaneFragment != null && mPlayingSinglePaneFragment.isAdded()) {
                mPlayingSinglePaneFragment.handleInfoPopupBackground(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        mMediaPresenter.setFavoriteBarVisibility(showHideFavBar);
        if (isAdded() && !mPagerFragments.isEmpty()) {
            Fragment fragment = mPagerFragments.get(MediaConstants.TabIndex.PLAYING)
                    .getFragment();
            if (fragment instanceof PlayingFragment) {
                PlayingFragment playingFragment = (PlayingFragment) fragment;
                playingFragment.showHideFavoritesBar(showHideFavBar);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set visibility of current track list popup.
     */
    public void setTracksPopupSelected() {
        TraceLog.entryLog();
        if (isAdded() && !mPagerFragments.isEmpty()) {
            Fragment fragment = mPagerFragments.get(MediaConstants.TabIndex.BROWSE)
                    .getFragment();
            if (fragment instanceof BrowseMultiPaneHorizontalFragment) {
                BrowseMultiPaneHorizontalFragment browseFragment = (BrowseMultiPaneHorizontalFragment) fragment;
                browseFragment.updateBrowseStatus(MediaConstants.CONST_TRUE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide Media tab
     * @param showHide : Flag to show/hide the tab
     */
    public void showHideMediaTab(boolean showHide) {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_SHOW_HIDE_MEDIA_TAB, showHide);
            TraceLog.log(Log.INFO, TAG, "showHideMediaTab : " + showHide);
            int mCurrentFragment = mMediaPresenter.getCurrentFragment();
            boolean mValidCurrentFragment = (mCurrentFragment == MediaConstants.FragmentsTag.SCAN_FRAGMENT
                    || mCurrentFragment == MediaConstants.FragmentsTag.PRESET_FRAGMENT
                    || mCurrentFragment == MediaConstants.FragmentsTag.GENRE_FRAGMENT
                    || mCurrentFragment == MediaConstants.FragmentsTag.GENRE_CHILD_FRAGMENT
                    || mCurrentFragment == MediaConstants.FragmentsTag.ENSEMBLE_FRAGMENT
                    || mCurrentFragment == MediaConstants.FragmentsTag.ENSEMBLE_CHILD_FRAGMENT);

            if (mMultiPagerFragment != null && isAdded()) {
                if (MediaUtils.isSeven(mContext)
                        && getCurrentTabIndex() == MediaConstants.TabIndex.BROWSE
                        && mValidCurrentFragment) {
                    mMultiPagerFragment.setMultiPagerTabVisibility(MediaConstants.CONST_FALSE);
                } else if (getCurrentTabIndex() == MediaConstants.TabIndex.PLAYING
                        && (mCurrentFragment == MediaConstants.FragmentsTag.SXM_SETTTING_LIST)) {
                    mMultiPagerFragment.setMultiPagerTabVisibility(MediaConstants.CONST_TRUE);
                } else {
                    mMultiPagerFragment.setMultiPagerTabVisibility(showHide);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle intents from other modules.
     * @param intent : instance of intents from other modules.
     */
    private void checkIntent(Intent intent) {
        TraceLog.entryLog();
        Bundle bundle = null;
        if (intent != null) {
            if (intent.hasExtra(MediaConstants.STATUS_BAR_BUNDLE)) {
                bundle = intent.getBundleExtra(MediaConstants.STATUS_BAR_BUNDLE);
                if (bundle != null) {
                    if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
                        mMultiPagerFragment.switchTab(MediaConstants.TabIndex.PLAYING);
                    }

                }  else {
                    TraceLog.log(Log.WARN, MediaConstants.TAG, "bundle is null");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "checkIntent MediaFragment checkIntent bundle is null",
                            "checkIntent: MediaFragment checkIntent bundle is null");
                }
            } else if (intent.hasExtra(MediaConstants.VEHICLE_EXTRA)) {
                TraceLog.log(Log.INFO, TAG, "VEHICLE_EXTRA check intent mediafragment");
                int tabPosition;
                bundle = intent.getBundleExtra(MediaConstants.VEHICLE_EXTRA);
                if (bundle != null) {
                    tabPosition = bundle.getInt(MediaConstants.BUNDLE_TAB_POSITION);
                    TraceLog.log(Log.INFO, TAG, "tabPosition:" + tabPosition);
                    if (mSettingsFragment != null) {
                        mSettingsFragment.setArguments(bundle);
                        if (tabPosition == MediaConstants.TabIndex.SETTINGS && mMultiPagerFragment != null) {
                            switchTab(tabPosition);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "tabPosition:else" + tabPosition);
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "mSettingsFragment is null");
                    }
                    mIntent = null;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "checkIntent invalid intent");
            }
            if (bundle != null) {
                if (mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
                    mMultiPagerFragment.switchTab(MediaConstants.TabIndex.PLAYING);
                }
            } else {
                TraceLog.log(Log.WARN, MediaConstants.TAG, "bundle is null");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaFragment checkIntent bundle is null",
                        "MediaFragment checkIntent bundle is null");
            }
        } else {
            TraceLog.log(Log.WARN, MediaConstants.TAG, " intent is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaFragment checkIntent intent is null",
                    "MediaFragment checkIntent intent is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check the tab position
     * @return int : Position of tab.
     */
    private int checkTabPosition() {
        TraceLog.entryLog();
        int tabPosition = MediaConstants.CONST_ZERO;
        if (mIntent != null && mIntent.hasExtra(MediaConstants.VEHICLE_EXTRA)) {
            Bundle bundle;
            bundle = mIntent.getBundleExtra(MediaConstants.VEHICLE_EXTRA);
            if (bundle != null) {
                tabPosition = bundle.getInt(MediaConstants.BUNDLE_TAB_POSITION);
                mSettingsFragment.setArguments(bundle);
                mIntent = null;
            }
        }
        TraceLog.exitLog();
        return tabPosition;
    }

    /**
     * @brief  Method to update the resources and adapter of R1Views.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded()) {
            Handler handler = new Handler();
            handler.post(() -> {
                if (mMultiPagerFragment != null && isAdded()) {
                    if (mPagerFragments != null) {
                        for (int i = 0; i < mPagerFragments.size(); i++) {
                            Fragment fragment = mPagerFragments.get(i).getFragment();
                            if (fragment instanceof IBasePager) {
                                ((IBasePager) fragment).setPagePosition(PagerAdapter.POSITION_NONE);
                            }
                        }
                    }
                    mMultiPagerFragment.updateViewPager();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_UPDATE_VIEW_PAGER);
                } else {
                    TraceLog.log(Log.ERROR, TAG, "onRootViewUpdate:MultiPagerFragment not initialized");
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify the projection source activated status
     * @param activeStatus : projection source activated status
     */
    @Override
    public void notifyProjectionSourceActiveStatus(boolean activeStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NTFY_PRO_ACT_STS,
                "activeStatus: " + activeStatus);
        if (isAdded() && activeStatus) {
            updatePlayingTab(true);
            switchTab(MediaConstants.TabIndex.PLAYING);
            SourceStateInfo sourceState = mMediaPresenter.getCurrentSourceState();
            if (sourceState != null) {
                if (sourceState.getSourceType() != Constants.SourceType.CP_PROJECTION) {
                    updateBrowseTab(MediaConstants.CONST_FALSE);
                } else {
                    TraceLog.log(Log.WARN, TAG, "SourceType is CP");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "sourceState is null");
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to navigate to manage artist and song notification.
     * @param clickFrom : It represent the current page artist/sports.
     */
    public void navigateToManageNotification(int clickFrom) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (getContext() != null) {
                ((MediaMainActivity) getContext()).updateAlbumArt(null);
            } else {
                TraceLog.log(Log.INFO, TAG, "Context is null");
            }
            if (mSettingsFragment != null) {
                new Handler(Looper.getMainLooper()).post(() -> mSettingsFragment.switchToManageNotification(clickFrom));
            } else {
                TraceLog.log(Log.INFO, TAG, "navigateToManageNotification:mSettingsFragment null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update status bar.
     */
    private void updateStatusBar(int milliseconds) {
        TraceLog.entryLog();
        Handler handler = new Handler();
        handler.postDelayed(() -> MediaLiveModelImpl.getInstance()
                .updateStatusBar(mMediaPresenter.getCurrentSourceState()), milliseconds);
        TraceLog.exitLog();
    }

    /**
     * @brief Updates view pager and it's title in case of locale change.
     */
    public void updateLanguage() {
        TraceLog.entryLog();
        if (isAdded() && mMultiPagerFragment != null) {
            for (int index = MediaConstants.CONST_ZERO; index < mPagerFragments.size(); index++) {
                String tabTitle = getTabTitle(index);
                if (!TextUtils.isEmpty(tabTitle)) {
                    mMultiPagerFragment.setTabTitleAt(index, tabTitle);
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_UPDATE_TAB_TITLE, tabTitle);
            }
            onRootViewUpdate();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to call playing fragment onMediaPressed method.
     */
    public void onMediaPressed() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mPlayingSinglePaneFragment != null
                    && mMultiPagerFragment.getCurrentPageIndex() ==  MediaConstants.TabIndex.PLAYING
                    && (mScreenDensityEpf || mScreenDensityTpol)) {
                hidePopupOnMediaPress();
                if (!MediaPopupManager.getInstance().isPopupVisible(MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP)) {
                    mPlayingSinglePaneFragment.onMediaPressed();
                    if (DabInfoPopupFragment.isInfoPopupShown()) {
                        mPlayingSinglePaneFragment.hideDabInfoPopup();
                    }
                } else {
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP);
                    MediaMenuBarSupportManager.getInstance(mContext).setCaretIconState(MenuBarSupport.CARET_UP);
                }
            } else {
                switchTab(MediaConstants.TabIndex.PLAYING);
                TraceLog.log(Log.INFO, TAG, "Playing Fragment is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        handleSxmScreenNavigation(screen);
    }

    /**
     * @brief Method to handle sxm screen navigation.
     * @param screen : Screen name of sxm.
     */
    private void handleSxmScreenNavigation(String screen) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "handleSxmScreenNavigation" + screen);
        mMediaPresenter.setSxmNotificationScreen(screen);
        SourceStateInfo sourceState = mMediaPresenter.getCurrentSourceState();
        TraceLog.log(Log.INFO, TAG, "sourceState handleSxmScreenNavigation"
                + sourceState.getSourceType());
        if (sourceState.getSourceType() != Constants.SourceType.SIRIUS_XM
                && !SiriusxmConstants.Screen.DIAL_PHONE.equals(mMediaPresenter.getSxmNotificationScreen())
                && !SiriusxmConstants.Screen.DISMISS.equals(mMediaPresenter.getSxmNotificationScreen())) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SOURCE_SWITCH_SXM,  "switch source to SXM");
            mMediaPresenter.switchSource(Constants.SourceType.SIRIUS_XM);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SOURCE_SWITCH_SXM,  "screen transition only");
            switch (mMediaPresenter.getSxmNotificationScreen()) {
                case SiriusxmConstants.Screen.RECOMMENDED:
                    removeBackgroundImage();
                    TraceLog.log(Log.INFO, TAG, "recommended value handleSxmScreenNavigation");
                    switchTab(MediaConstants.TabIndex.BROWSE);
                    break;
                case SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION:
                case SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION:
                    TraceLog.log(Log.INFO, TAG, "value manage teams/artist notification");
                    switchTab(MediaConstants.TabIndex.SETTINGS);
                    break;
                case SiriusxmConstants.Screen.DISMISS:
                    TraceLog.log(Log.INFO, TAG, "value Dismiss");
                    break;
                case SiriusxmConstants.Screen.DIAL_PHONE:
                    TraceLog.log(Log.INFO, TAG, "value Dial a phone");
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "playing value handleSxmScreenNavigation");
                    switchTab(MediaConstants.TabIndex.PLAYING);
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove now playing background image.
     */
    public void removeBackgroundImage() {
        TraceLog.entryLog();
        if (isAdded() && mActivityContext != null) {
            ((MediaMainActivity) mActivityContext).updateAlbumArtWithDelay(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the playing tab state.
     */
    private void updatePlayingTabState() {
        TraceLog.entryLog();
        updatePlayingTab(true);
        switchTab(MediaConstants.TabIndex.PLAYING);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch the source.
     * @param sourceType : source type.
     */
    public void switchSource(int sourceType) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mIsMediaInitialized) {
                MediaMainActivity.setExplicitSource(MediaConstants.DEFAULT_INT_VALUE_INVALID);
                SourceStateInfo sourceStateInfo = mMediaPresenter.getCurrentSourceState();
                if (sourceStateInfo != null) {
                    int btConnStatus = mMediaPresenter.getConnectionStatus(Constants.SourceType.BTA);
                    int currentSource = sourceStateInfo.getSourceType();
                    if (currentSource == sourceType
                            && sourceType == Constants.SourceType.BTA
                            && btConnStatus == Constants.ConnectionStatus.DISCONNECTED) {
                        if (mMediaPresenter.isBtPairedDeviceAvailable()) {
                            MediaUtils.launchBtDeviceManager(mContext, MediaConstants.DeviceManagerScreen.DEFAULT,
                                    false);
                        } else {
                            //get judgement status from DDControl according to judgement type.
                            int state = mMediaPresenter.getJudgementState(mMediaPresenter.getJudgementType());
                            boolean isDdStateRestricted = (state == Constants.JudgmentState.RESTRICTED);
                            if (!isDdStateRestricted) {
                                showBtConnectionPopup();
                            } else {
                                TraceLog.log(Log.WARN, TAG, "Vehicle is in motion!!!");
                            }
                        }
                    } else if (currentSource != sourceType) {
                        MediaMainActivity.setSourceSwitchIntentReceived(MediaConstants.CONST_TRUE);
                        mMediaPresenter.switchSource(sourceType);
                    } else {
                        TraceLog.log(Log.WARN, TAG, "MediaFragment switchSource: " + sourceType);
                    }
                }
            } else {
                TraceLog.log(TAG, "MediaFragment switchSource media not initialized");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaFragment switchSource media");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the current fragment.
     * @param playingFragment : Selected the currently playing fragment.
     */
    public void setCurrentFragment(int playingFragment) {
        TraceLog.log(Log.INFO, TAG, "setCurrentFragment " + playingFragment);
        mMediaPresenter.setCurrentFragment(playingFragment);
    }

    /**
     * @brief Method to load selected tab.
     * @param position : Selected tab index.
     */
    private void loadSelectedTab(int position) {
        TraceLog.entryLog();
        new Handler().post(() -> {
            if (mMultiPagerFragment != null) {
                if (position != MediaConstants.TabIndex.BROWSE && getCurrentTabIndex() == position
                        && !DabUtilities.isEpgListShown()) {
                    showHideMediaTab(MediaConstants.CONST_TRUE);
                }
                if ((isSourcePopupSupported())
                        && mMediaPresenter.getTopActivity() == Constants.ScreenName.MEDIA) {
                    TraceLog.log(Log.INFO, TAG, "switchTab getTopActivity :: "
                            + mMediaPresenter.getTopActivity());
                    setCaretIconForSelectedTab(position);
                }
                mMultiPagerFragment.switchTab(position);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_SWITCH_TAB, position);
                TraceLog.log(TAG, "MediaFragment loadSelectedTab " + position);
            } else {
                TraceLog.log(Log.WARN, TAG, "mMultiPagerFragment is null");
            }
        });

        TraceLog.exitLog();
    }

    /**
     * @brief Method to load selected tab.
     * @param position : Selected tab index.
     */
    private void loadSelectedSxmTab(int position) {
        TraceLog.entryLog();
        if (mSettingsFragment != null) {
            mSettingsFragment.setSxmSettingsIndex(position);
        }
        Handler handler = new Handler();
        handler.post(() -> {
            if (mMultiPagerFragment != null) {
                mMultiPagerFragment.switchTab(position);
                Activity activity = getActivity();
                if (activity instanceof MediaMainActivity) {
                    MediaMainActivity mainActivity = (MediaMainActivity) activity;
                    mainActivity.setVisibilityOfMediaActivityLinearLayout(View.VISIBLE);
                } else {
                    TraceLog.log(Log.WARN, TAG, "Instance not MediaMainActivity");
                }
                if ((isSourcePopupSupported())
                        && mMediaPresenter.getTopActivity() == Constants.ScreenName.MEDIA) {
                    TraceLog.log(Log.INFO, TAG, "switchTab getTopActivity :: "
                            + mMediaPresenter.getTopActivity());
                    setCaretIconForSelectedTab(position);
                }
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_SWITCH_TAB, position);
                TraceLog.log(TAG, "MediaFragment loadSelectedTab " + position);
            } else {
                TraceLog.log(Log.WARN, TAG, "mMultiPagerFragment is null");
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether screensize is 8.4/10.1L.
     * @return  boolean : true / false.
     */
    private boolean isSourcePopupSupported() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext);
    }

    /**
     * @brief Method to load audio tab.
     * @param index : Tab index.
     */
    public void loadAudioTab(int index) {
        TraceLog.entryLog();
        if (isAdded() && mIsMediaInitialized) {
            MediaMainActivity.setExplicitTabIndex(MediaConstants.DEFAULT_INT_VALUE_INVALID);
            TraceLog.log(TAG, "MediaFragment loadAudioTab media initialized");
            loadSelectedTab(index);
        } else {
            TraceLog.log(TAG, "MediaFragment loadAudioTab media not initialized");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaFragment loadAudioTab media");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load audio tab.
     * @param index : Tab index.
     */
    public void loadSxmTab(int index) {
        TraceLog.entryLog();
        if (isAdded() && mIsMediaInitialized) {
            MediaMainActivity.setSxmSettingsIndex(MediaConstants.DEFAULT_INT_VALUE_INVALID);
            TraceLog.log(TAG, "MediaFragment loadSxmTab media initialized");
            loadSelectedSxmTab(index);
        } else {
            TraceLog.log(TAG, "MediaFragment loadSxmTab media not initialized");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaFragment loadSxmTab media");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable/disable pager swipe.
     * @param status : Flag to enable/disable pager swipe.
     */
    public void enableOrDisablePagerSwipe(boolean status) {
        TraceLog.entryLog();
        if (isAdded()) {
            Handler tabEnableHandler = new Handler();
            tabEnableHandler.post(() -> {
                if (mMultiPagerFragment != null && isAdded()) {
                    mMultiPagerFragment.enableDisableMultiPagerSwipe(status);
                } else {
                    TraceLog.log(Log.WARN, TAG, "enableOrDisablePagerSwipe:mMultiPagerFragment is null");
                }
            });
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
        if (isAdded() && topActivity != null) {
            mTopActivity = topActivity;
            TraceLog.log(TAG, "notifyTopActivityChange topActivity :  " + topActivity);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_TOP_ACT_CHANGE, topActivity);
            if (!topActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)
                    && !topActivity.equalsIgnoreCase(Constants.MEDIA_ACTIVITY_NAME)) {
                // switch to playing tab if changing to any other application other than camera
                switchTab(MediaConstants.TabIndex.PLAYING);
            }

            if (!topActivity.equalsIgnoreCase(Constants.MEDIA_ACTIVITY_NAME)) {
                //Hide Track and Info popup If current activity is other than Camera
                if (!topActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)) {
                    hideTrackInfoPopup();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a multipager added.
     */
    @Override
    public void onMultiPagerAdded() {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(TAG, "onMultiPagerAdded added");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_MULTI_PAGER_ADDED);
            showProgressBar(MediaConstants.CONST_FALSE);
        }
        TraceLog.exitLog();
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
     * @brief Method to get Current Tab Index.
     * @return : currentPageIndex.
     */
    public int getCurrentTab() {
        TraceLog.entryLog();
        int currentPageIndex = MediaConstants.INVALID_POSITION;
        if (isAdded() && mMultiPagerFragment != null && mMultiPagerFragment.isInitialised()) {
            currentPageIndex = mMultiPagerFragment.getCurrentPageIndex();
        }
        TraceLog.log(Log.INFO, TAG, "getCurrentTab currentPageIndex " + currentPageIndex);
        TraceLog.exitLog();
        return currentPageIndex;
    }

    /**
     * @brief Method to set Caret Icon.
     * @param position : tab index position.
     */
    private void setCaretIconForSelectedTab(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setCaretIconForSelectedTab: position " + position);
        if (mIsMediaInitialized) {
            if (position == MediaConstants.TabIndex.PLAYING) {
                MediaMenuBarSupportManager.getInstance(mContext).setCaretIconState(MenuBarSupport.CARET_UP);
            } else {
                MediaMenuBarSupportManager.getInstance(mContext).setCaretIconState(MenuBarSupport.CARET_NONE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setCaretIconForSelectedTab: media not initialised");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within media fragment.
     * @param event :Instance of MotionEvent.
     */
    @Override
    public void dispatchTouchEvent(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded()) {
            int x = (int) event.getRawX();
            int y = (int) event.getRawY();
            TraceLog.log(Log.INFO, TAG, "dispatchTouchEvent x : " + x + " y :" + y);
            mLogUtility.info(MediaHmiLogIds.MF_DISPATCH_EVENT_X_POS, x);
            mLogUtility.info(MediaHmiLogIds.MF_DISPATCH_EVENT_Y_POS, y);
            handleSourcePopupTouchArea();
            handleInfoPopupTouchArea(event);
            handleTracksPopupTouchArea(event);
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment not attached");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within source popup.
     */
    public void handleSourcePopupTouchArea() {
        TraceLog.entryLog();
        if (isAdded() && MediaPopupManager.getInstance().isPopupVisible(
                MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP)) {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP);
            TraceLog.log(Log.INFO, TAG, "Hiding Source Popup...!!!");
            MediaMenuBarSupportManager.getInstance(mContext).setCaretIconState(MenuBarSupport.CARET_UP);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within info popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleInfoPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded() && MediaPopupManager.getInstance().isPopupVisible(MediaConstants.MediaPopupId.INFO_POPUP)) {
            TraceLog.log(Log.INFO, TAG, "Info Popup visible");
            if (mPlayingSinglePaneFragment != null && mPlayingSinglePaneFragment.isAdded()) {
                mPlayingSinglePaneFragment.handleInfoPopupTouchArea(event);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find whether touch area within tracks popup.
     * @param event :Instance of MotionEvent.
     */
    public void handleTracksPopupTouchArea(MotionEvent event) {
        TraceLog.entryLog();
        if (isAdded() && mPlayingSinglePaneFragment != null && mPlayingSinglePaneFragment.isAdded()) {
            mPlayingSinglePaneFragment.handleTracksPopupTouchArea(event);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to replace view pager fragment.
     * @param position Integer fragment position
     */
    public void replaceViewPagerFragment(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_RPLCE_FRAG_POS, position);
        new Handler().post(() -> {
            if (isAdded() && mMultiPagerFragment != null && mPagerFragments != null
                    && position < mPagerFragments.size()) {
                if (position == MediaConstants.TabIndex.BROWSE) {
                    MediaIndexingStatus indexingStatus = mMediaPresenter.getIndexingStatus();
                    SourceStateInfo sourceState = mMediaPresenter.getCurrentSourceState();
                    boolean isEnable = isEnableBrowse(sourceState, indexingStatus);
                    updateBrowseTab(isEnable);
                    mPagerFragments.get(position).setPageStatus(isEnable);
                }
                String tabTitle = getTabTitle(position);
                Bundle bundle = new Bundle();
                bundle.putInt(PAGE_POSITION, position);
                mPagerFragments.get(position).getFragment().setArguments(bundle);
                mPagerFragments.get(position).setFragmentTabName(tabTitle);
                mMultiPagerFragment.replaceFragment(position, mPagerFragments.get(position));
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set current fragment corresponding to position
     * @param pagePosition : Integer page position
     */
    public void initLoadingViewSelected(int pagePosition) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_VIEW_SELECTED, pagePosition);
        switch (pagePosition) {
            case MediaConstants.TabIndex.PLAYING:
                mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
                break;
            case MediaConstants.TabIndex.SOURCE:
                mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SOURCE_FRAGMENT);
                break;
            case MediaConstants.TabIndex.BROWSE:
                mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                break;
            case MediaConstants.TabIndex.SETTINGS:
                mMediaPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SETTINGS_FRAGMENT);
                break;
            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to update fragment title.
     * @param position : Integer fragment position.
     * @return tabTitle : tab title.
     */
    private String getTabTitle(int position) {
        TraceLog.entryLog();
        String tabTitle = "";
        switch (position) {
            case MediaConstants.TabIndex.SOURCE:
                tabTitle = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_tabview_name_source);
                break;
            case MediaConstants.TabIndex.PLAYING:
                SourceStateInfo stateInfo = mMediaPresenter.getCurrentSourceState();
                if (stateInfo != null) {
                    if (stateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                        String tabNamePrefix = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_playing_source_name);
                        String siriusSrcName = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.app_drawer_content_sirius_name);
                        tabTitle = String.format(tabNamePrefix, siriusSrcName);
                    } else if (stateInfo.getSourceType() == Constants.SourceType.DAB) {
                        String tabNamePrefix = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_playing_source_name);
                        String dabSrcName = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.dab_textview_label_source_type);

                        tabTitle = String.format(tabNamePrefix, dabSrcName);
                    } else {
                        tabTitle = formatPlayingTabName(stateInfo.getSourceType());
                    }
                }
                break;
            case MediaConstants.TabIndex.BROWSE:
                tabTitle = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_tabview_name_browse);
                break;
            case MediaConstants.TabIndex.SETTINGS:
                tabTitle = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_tabview_name_settings);
                break;
            default:
                TraceLog.log(Log.WARN, TAG, "index is not valid");
                break;
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_LANGUAGE_CHANGE_UPDATE,
                "getTabTitle tabTitle : " + tabTitle + "position : " + position);
        TraceLog.exitLog();
        return tabTitle;
    }

    /**
     * @brief Method to show Bt connection popup
     */
    private void showBtConnectionPopup() {
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.BTA_CONNECTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.TWO_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_no_bt_connected));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_pair_bt));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_popup_yes),
                MediaUtils.getStringResource(mContext, hmi.common.resources.R.string.media_text_popup_no)});
        TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                + "getPopupType : " + mediaPopupInfo.getPopupType());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_BT_CONN_POPUP, "BTA popup shown");
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_BT_CONN_POPUP, "BTA popup timeout");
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
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_BT_CONN_POPUP, "BTA popup buttonId:"
                        + buttonId);
                if (popupId == MediaConstants.MediaPopupId.BTA_CONNECTION) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.BUTTON1) {
                        MediaUtils.launchBtDeviceManager(mContext, MediaConstants.DeviceManagerScreen.DEFAULT, false);
                    } else {
                        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
                    }
                }
                TraceLog.exitLog();
            }
        });
    }
}