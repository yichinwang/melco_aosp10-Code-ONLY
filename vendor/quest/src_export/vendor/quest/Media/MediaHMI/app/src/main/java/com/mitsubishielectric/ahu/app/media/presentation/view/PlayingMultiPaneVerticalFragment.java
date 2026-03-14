/**
 * @file        PlayingMultiPaneVerticalFragment.java
 * @brief       This file contains the implementation of playing multipane vertical view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabPlayingSinglePaneFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.media.MediaPlayingMultiPaneVerticalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.RadioPlayingMultiPaneVerticalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmPlayingSinglePaneFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.MultiPagerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for PlayingMultiPaneVerticalFragment class.
 *          This class contains the implementations for playing multipane vertical view
 */
public class PlayingMultiPaneVerticalFragment extends PlayingFragment implements IBasePager,
        MultiPagerFragment.IPageChangeListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to hold playing fragment root view to update theme.
     */
    private FrameLayout mPlayingFragmentRootView;

    /**
     * Variable to store page selected status.
     */
    private boolean mIsPageSelected;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store current source type.
     */
    private int mCurrentSourceType = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * variable to store object of MediaPlayingMultiPaneVerticalFragment
     */
    private MediaPlayingMultiPaneVerticalFragment mMediaPlayingMultiPaneVerticalFragment;

    /**
     * variable to store object of RadioPlayingMultiPaneVerticalFragment
     */
    private RadioPlayingMultiPaneVerticalFragment mRadioPlayingMultiPaneVerticalFragment;

    /**
     * variable to store object of DabPlayingMultiPaneVerticalFragment
     */
    private DabPlayingSinglePaneFragment mDabPlayingPlayingSinglePaneFragment;

    /**
     * variable to store object of SiriusxmPlayingMultiPaneVerticalFragment
     */
    private SiriusxmPlayingSinglePaneFragment mSiriusxmPlayingSinglePaneFragment;

    /**
     * Variable to store previous source state info.
     */
    private int mPreviousSource = MediaConstants.ITEM_INVALID;

    /**
     * @brief Constructor of PlayingMultiPaneVerticalFragment
     */
    public PlayingMultiPaneVerticalFragment() {
        mPlayingPresenter = new PlayingPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingMultiPaneVerticalFragment.class.getSimpleName());
        initBaseFragment(mPlayingPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater : object of LayoutInflater
     * @param container : object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View : view object
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view =  inflater.inflate(R.layout.fragment_playing_multi_pane_vertical, container, false);
        mPlayingFragmentRootView = view.findViewById(R.id.frame_layout_playing_multi_pane_vertical);
        mContext = view.getContext();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        // Update playing view .
        updateView();
        TraceLog.exitLog();
        return  view;
    }


    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_DESTROY);
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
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

    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        mFragmentLog.logOnResume();
        mScreenResolution = ScreenResolution.getInstance(getContext());
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be called when a page in the view pager start swiping.
     */
    @Override
    public void onPageSwipeInitiated() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPageSwipeInitiated");
        if (mRadioPlayingMultiPaneVerticalFragment != null && mRadioPlayingMultiPaneVerticalFragment.isAdded()) {
            mRadioPlayingMultiPaneVerticalFragment.onPageSwipeInitiated();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page selected
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mIsPageSelected = true;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED);
        // Assigning current selected fragment as playing fragment
        mPlayingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);

        if (getUserVisibleHint()) {
            setMediaTabVisibility(MediaConstants.CONST_TRUE);
        }
        if (isAdded()) {
            if (mMediaPlayingMultiPaneVerticalFragment != null && mMediaPlayingMultiPaneVerticalFragment.isAdded()) {
                mMediaPlayingMultiPaneVerticalFragment.onPageSelected();
            }
            if (mRadioPlayingMultiPaneVerticalFragment != null && mRadioPlayingMultiPaneVerticalFragment.isAdded()) {
                mRadioPlayingMultiPaneVerticalFragment.onPageSelected();
            }
            if (mDabPlayingPlayingSinglePaneFragment != null && mDabPlayingPlayingSinglePaneFragment.isAdded()) {
                mDabPlayingPlayingSinglePaneFragment.onPageSelected();
            }
            if (mSiriusxmPlayingSinglePaneFragment != null
                    && mSiriusxmPlayingSinglePaneFragment.isAdded()) {
                mSiriusxmPlayingSinglePaneFragment.onPageSelected();
            }
            TraceLog.log(Log.INFO, TAG, "getCurrentSourceState() "
                    + mPlayingPresenter.getCurrentSourceState());
            if (mPlayingPresenter.getCurrentSourceState() != null) {
                MediaLiveModelImpl.getInstance()
                        .updateStatusBar(mPlayingPresenter.getCurrentSourceState());
            }
            TraceLog.log(Log.INFO, TAG, "onPageSelected");
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageSelected Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_PAGE_SELECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is selected.
     * @param position : Position of the selected page.
     */
    public void onPageSelected(int position) {
        TraceLog.entryLog();
        mIsPageSelected = true;
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_SELECTED);
            if (mRadioPlayingMultiPaneVerticalFragment != null && mRadioPlayingMultiPaneVerticalFragment.isAdded()) {
                mRadioPlayingMultiPaneVerticalFragment.onPageSelected(position);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageSelected Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_PAGE_SELECTED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Playing page unselected
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        mIsPageSelected = false;
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onPageUnSelected");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_PAGE_UNSELECTED);
            if (mMediaPlayingMultiPaneVerticalFragment != null && mMediaPlayingMultiPaneVerticalFragment.isAdded()) {
                mMediaPlayingMultiPaneVerticalFragment.onPageUnSelected();
            }
            if (mRadioPlayingMultiPaneVerticalFragment != null && mRadioPlayingMultiPaneVerticalFragment.isAdded()) {
                mRadioPlayingMultiPaneVerticalFragment.onPageUnSelected();
            }
            if (mDabPlayingPlayingSinglePaneFragment != null && mDabPlayingPlayingSinglePaneFragment.isAdded()) {
                mDabPlayingPlayingSinglePaneFragment.onPageUnSelected();
            }
            if (mSiriusxmPlayingSinglePaneFragment != null
                    && mSiriusxmPlayingSinglePaneFragment.isAdded()) {
                mSiriusxmPlayingSinglePaneFragment.onPageUnSelected();
            }
        }
    }

    /**
     * @brief Tab state change notification.
     * @param status : status of tab state enabled/disabled.
     */
    @Override
    public void onTabStateChanged(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_TAB_STATE_CHANGED, status);
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "onTabStateChanged : status : " + status);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_TABSTATE_CHANGE, status);
            if (status) {
                mPlayingFragmentRootView.setVisibility(View.VISIBLE);
            } else {
                mPlayingFragmentRootView.setVisibility(View.GONE);
                //Switch tab to now playing if browse page is visible and tab status is disabled
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SWITCH_TO_SOURCE_TAB, mIsPageSelected);
                if (mIsPageSelected && getActivity() != null) {
                    MediaFragment mediaFragment = (MediaFragment) getActivity()
                            .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                    mediaFragment.switchTab(MediaConstants.TabIndex.SOURCE);
                } else {
                    TraceLog.log(Log.WARN, TAG, "getActivity() is null");
                }
            }
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_TAB_STATE_CHANGED);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : Source state info
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                        activeSourceType);
                //Callback for sxm source switch is also same as Media.
                if (MediaUtils.isMediaSource(sourceStateInfo.getSourceType())
                        || sourceStateInfo.getSourceType() == Constants.SourceType.SIRIUS_XM) {
                    loadPlayingMultiPaneVerticalFragment(activeSourceType);
                    mPreviousSource = activeSourceType;
                }

            } else {
                TraceLog.log(Log.WARN, TAG, "onNotifySourceStateChange currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onNotifySourceStateChange sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify source change from radio service
     * @param sourceStateInfo : Object of SourceStateInfo class
     */
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                TraceLog.log(Log.INFO, TAG, "activeSourceType : " + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_WAVE_BAND_CHNGD_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (!MediaUtils.isMediaSource(sourceStateInfo.getSourceType())) {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, activeSourceType);
                    loadPlayingMultiPaneVerticalFragment(activeSourceType);
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "onWaveBandChanged currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onWaveBandChanged sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onWaveBandChanged Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_WAVE_BAND_CHNGD);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (isAdded() && indexingStatus != null) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_INDEXING_STATUS,
                    indexingStatus.getIndexingProgress());
            MediaFragment mediaFragment = (MediaFragment) getParentFragment();
            TraceLog.log(Log.INFO, TAG, "Notified indexignstatus : " + indexingStatus.getIndexingProgress());
            if (mediaFragment != null) {
                SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
                mediaFragment.updateBrowseTab(isEnableBrowse(sourceStateInfo, indexingStatus));
            } else {
                TraceLog.log(Log.INFO, TAG, "MediaFragment not initialized");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_INDEXING_STATUS_MEDIA_FRAG_NOT_INIT);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connect
     * @param deviceConnectInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_DEVICE_CONNECTION);
        if (isAdded()) {
            SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
            if (sourceState != null && deviceConnectInfo != null) {
                int currentSource = sourceState.getSourceType();
                int connectedDevice = deviceConnectInfo.getSourceType();

                TraceLog.log(Log.INFO, TAG, "connectedDevice : " + connectedDevice);
                TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_DEV_CONN_AND_CRNT_SRC,
                        new Integer[]{connectedDevice, currentSource});
                if (connectedDevice == currentSource) {
                    loadPlayingMultiPaneVerticalFragment(currentSource);
                }
            } else {
                TraceLog.log(Log.ERROR, TAG, "currentSourceStatus or deviceConn is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "PlayingFragment onNotifyDeviceConnection sourceState");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_DEV_CONN);
        }

        TraceLog.exitLog();
    }


    /**
     * @brief Method to update playing single pane view
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ADDED_UPDATE_VIEW);
            updatePlayingMultiPaneVerticalFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "PlayingFragment updateView is not updated");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_IS_NOT_ADDED_UPDATE_VIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to load PlayingFragment based on the current source type
     * @param sourceType : source type
     */
    private void loadPlayingMultiPaneVerticalFragment(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_PLAYING_FRAGMENT, sourceType);
        updateBrowseTabVisibility(mPlayingPresenter.getIndexingStatus());
        updatePlayingTabName(sourceType);
        switch (sourceType) {
            case Constants.SourceType.BTA:
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
            case Constants.SourceType.AUX:
            case Constants.SourceType.CP_PROJECTION:
            case Constants.SourceType.AA_PROJECTION:
            case Constants.SourceType.CL_PROJECTION:
                addMediaPlayingMultiPaneVerticalFragment();
                break;
            case Constants.SourceType.RADIO_AM:
            case Constants.SourceType.RADIO_FM:
                addRadioPlayingMultiPaneVerticalFragment();
                break;

            case Constants.SourceType.SIRIUS_XM:
                addSiriusxmPlayingMultiPaneVerticalFragment();
                break;

            case Constants.SourceType.DAB:
                addDabPlayingMultiPaneVerticalFragment();
                break;

            default:
                TraceLog.log(Log.ERROR, TAG, "Source not handled : " + sourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_LOAD_SRC_NOT_HANDLED, sourceType);
                break;
        }
        mCurrentSourceType = sourceType;
        TraceLog.exitLog();
    }

    /**
     * @brief Update the playing single pane view
     */
    private void updatePlayingMultiPaneVerticalFragment() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_FRAGMENT);
        SourceStateInfo sourceState = mPlayingPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "currentSource " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_FRAG_CRNT_SRC, currentSource);
            loadPlayingMultiPaneVerticalFragment(currentSource);
        } else {
            TraceLog.log(Log.WARN, TAG, "updatePlayingMultiPaneVerticalFragment currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment updatePlayingMultiePaneVerticalFragment sourceState");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable/gray out browse tab
     * @param indexingStatus :indexing status
     */
    private void updateBrowseTabVisibility(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_BROWSE_TAB_VISIBILITY);
        // Logic for enabling BROWSE tab based on selected source
        SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
        updateBrowseTab(isEnableBrowse(sourceStateInfo, indexingStatus));
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add media playing single pane view.
     */
    private void addMediaPlayingMultiPaneVerticalFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playing_multi_pane_vertical_container);
        if (fragment instanceof MediaPlayingMultiPaneVerticalFragment) {
            mMediaPlayingMultiPaneVerticalFragment = (MediaPlayingMultiPaneVerticalFragment) fragment;
            mMediaPlayingMultiPaneVerticalFragment.updateView();
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mMediaPlayingMultiPaneVerticalFragment = new MediaPlayingMultiPaneVerticalFragment();
            fragmentTransaction.replace(R.id.linear_layout_playing_multi_pane_vertical_container,
                    mMediaPlayingMultiPaneVerticalFragment,
                    MediaPlayingMultiPaneVerticalFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add radio playing single pane view.
     */
    private void addRadioPlayingMultiPaneVerticalFragment() {
        TraceLog.entryLog();
        if (mRadioPlayingMultiPaneVerticalFragment != null) {
            mRadioPlayingMultiPaneVerticalFragment.dismissDirectTune();
        }
        if (mRadioPlayingMultiPaneVerticalFragment != null) {
            mLogUtility.info(DabHmiLogIds.PRESET_POPUP,
                    "PlayingMultiPaneVerticalFragment addRadioPlayingMultiPaneVerticalFragment");
            mRadioPlayingMultiPaneVerticalFragment.dismissPopupPreset();
        }
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playing_multi_pane_vertical_container);
        if (fragment instanceof RadioPlayingMultiPaneVerticalFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mRadioPlayingMultiPaneVerticalFragment = new RadioPlayingMultiPaneVerticalFragment();
            fragmentTransaction.replace(R.id.linear_layout_playing_multi_pane_vertical_container,
                    mRadioPlayingMultiPaneVerticalFragment,
                    RadioPlayingMultiPaneVerticalFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add sxm playing s ingle paneview.
     */
    private void addSiriusxmPlayingMultiPaneVerticalFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playing_multi_pane_vertical_container);
        if (fragment instanceof SiriusxmPlayingSinglePaneFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mSiriusxmPlayingSinglePaneFragment = new SiriusxmPlayingSinglePaneFragment();
            fragmentTransaction.replace(R.id.linear_layout_playing_multi_pane_vertical_container,
                    mSiriusxmPlayingSinglePaneFragment,
                    SiriusxmPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add media playing single pane view.
     */
    private void addDabPlayingMultiPaneVerticalFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager.findFragmentById(R.id.linear_layout_playing_multi_pane_vertical_container);
        if (fragment instanceof DabPlayingSinglePaneFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            mDabPlayingPlayingSinglePaneFragment = new DabPlayingSinglePaneFragment();
            fragmentTransaction.replace(R.id.linear_layout_playing_multi_pane_vertical_container,
                    mDabPlayingPlayingSinglePaneFragment,
                    DabPlayingSinglePaneFragment.class.getSimpleName()).commitAllowingStateLoss();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to get the playback ready status
     * @return boolean : playback ready status
     */
    private boolean isPlaybackReady(SourceStateInfo sourceState) {
        TraceLog.entryLog();
        boolean status = false;
        if (sourceState != null) {
            int currentSourceStatus = sourceState.getSourceStatus();
            TraceLog.log(Log.INFO, TAG, "currentSourceStatus: " + currentSourceStatus);

            int sourceType = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceType: " + sourceType);

            int connStatus = mPlayingPresenter.getConnectionStatus(sourceType);
            TraceLog.log(Log.INFO, TAG, "connStatus: " + connStatus);

            status = MediaUtils.getPlaybackStatus(connStatus, currentSourceStatus, sourceType);
            TraceLog.log(Log.INFO, TAG, "Current source is ready: " + status);

            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY,
                    new Integer[]{currentSourceStatus, sourceType, connStatus});
        } else {
            TraceLog.log(Log.WARN, TAG, "isPlaybackReady currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment isPlaybackReady sourceState");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, " isPlaybackReady: " + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY_STATUS, status);
        return status;
    }

    /**
     * @brief Method to get the browse tab active status
     * @param sourceState : Current source state
     * @param indexingStatus : Media indexing status
     * @return boolean : browse tab active status
     */
    private boolean isEnableBrowse(SourceStateInfo sourceState, MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        boolean status = false;
        if (sourceState != null) {
            int sourceType = sourceState.getSourceType();
            if (sourceType == Constants.SourceType.AUX || sourceType == Constants.SourceType.ALEXA) {
                status = false;
            } else {
                status = isPlaybackReady(sourceState);
                if (status && MediaUtils.isMediaSource(sourceType) && indexingStatus != null) {
                    int indexingProgress = indexingStatus.getIndexingProgress();
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLAY_MULTI_PAN_FRG_ISENABLE,
                            "indexingProgress: " + indexingProgress);
                    TraceLog.log(TAG, "sourceState = [" + sourceState + "], indexingStatus = ["
                            + indexingStatus.getIndexingProgress() + "]");
                    status = MediaUtils.getScanStatus(indexingProgress);
                } else if (mPlayingPresenter.isProjection(sourceState.getSourceType())) {
                    status = false;
                } else {
                    TraceLog.log(Log.INFO, TAG, "isEnableBrowse invalid source");
                }
            }
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLAY_MULTI_PAN_FRG_ISENABLE, "status: " + status);
        TraceLog.log(TAG, "isEnableBrowse [" + status + "]");
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "showHideFavBar :" + showHideFavBar);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_SHOW_HIDE_FAV_BAR, showHideFavBar);
            if (mMediaPlayingMultiPaneVerticalFragment != null && mMediaPlayingMultiPaneVerticalFragment.isAdded()) {
                mMediaPlayingMultiPaneVerticalFragment.showHideFavoritesBar(showHideFavBar);
            }
            if (mRadioPlayingMultiPaneVerticalFragment != null && mRadioPlayingMultiPaneVerticalFragment.isAdded()) {
                mRadioPlayingMultiPaneVerticalFragment.showHideFavoritesBar(showHideFavBar);
            }
            if (mDabPlayingPlayingSinglePaneFragment != null && mDabPlayingPlayingSinglePaneFragment.isAdded()) {
                mDabPlayingPlayingSinglePaneFragment.showHideFavoritesBar(showHideFavBar);
            }
            if (mSiriusxmPlayingSinglePaneFragment != null
                    && mSiriusxmPlayingSinglePaneFragment.isAdded()) {
                mSiriusxmPlayingSinglePaneFragment.showHideFavoritesBar(showHideFavBar);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide Tracks Popup.
     * @param visibility : visibility.
     */
    public void showHideTracksPopup(int visibility) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingMultiPaneVerticalFragment != null
                && mMediaPlayingMultiPaneVerticalFragment.isAdded()) {
            mMediaPlayingMultiPaneVerticalFragment.showHideTracksPopup(visibility);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the visibility of the tracks popup.
     * @return boolean : true or false.
     */
    public boolean isVisibleTracksPopup() {
        boolean visibility = false;
        if (isAdded() && mMediaPlayingMultiPaneVerticalFragment != null
                && mMediaPlayingMultiPaneVerticalFragment.isAdded()) {
            visibility = mMediaPlayingMultiPaneVerticalFragment.isVisibleTracksPopup();
        }
        TraceLog.exitLog();
        return visibility;
    }

    /**
     * @brief Method to set the background of the tracks info.
     * @param isVisibleInfo : boolean true/false.
     * @param isVisibleTrack : boolean true/false.
     */
    public void showHideTracksInfo(boolean isVisibleInfo, boolean isVisibleTrack) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingMultiPaneVerticalFragment != null
                && mMediaPlayingMultiPaneVerticalFragment.isAdded()) {
            mMediaPlayingMultiPaneVerticalFragment.showHideTracksInfo(isVisibleInfo, isVisibleTrack);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of the info layout.
     * @param isVisibleInfo : boolean true/false layout.
     */
    public void handleInfoPopupBackground(boolean isVisibleInfo) {
        TraceLog.entryLog();
        if (isAdded() && mMediaPlayingMultiPaneVerticalFragment != null
                && mMediaPlayingMultiPaneVerticalFragment.isAdded()) {
            mMediaPlayingMultiPaneVerticalFragment.handleInfoPopupBackground(isVisibleInfo);
        }
        TraceLog.exitLog();
    }
}
