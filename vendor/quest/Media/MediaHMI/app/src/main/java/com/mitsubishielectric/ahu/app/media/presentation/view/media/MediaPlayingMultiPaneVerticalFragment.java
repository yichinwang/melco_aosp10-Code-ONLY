/**
 * @file        MediaPlayingMultiPaneVerticalFragment.java
 * @brief       This file contains the implementation of Media playing multi pane vertical view
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.PlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingMultiPaneVerticalFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for MediaPlayingMultiPaneVerticalFragment class.
 *          This class contains the implementations for media playing multi pane vertical view
 */
public class MediaPlayingMultiPaneVerticalFragment extends MediaPlayingFragment implements IPlayingView, IBasePager {

    /**
     * variable to store object of MediaNowPlayingFragment
     */
    private MediaNowPlayingFragment mMediaNowPlayingFragment;


    /**
     * variable to store object of MediaNowPlayingFragment
     */
    private TrackListFragment mMediaTrackListFragment;

    /**
     * variable to store object of layout object
     */
    private LinearLayout mMediaTrackListFragmentLayout;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * variable to store object of IPlayingPresenter
     */
    private IPlayingPresenter mPlayingPresenter;

    /**
     * @brief Constructor of MediaPlayingMultiPaneVerticalFragment
     */
    public MediaPlayingMultiPaneVerticalFragment() {
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                PlayingMultiPaneVerticalFragment.class.getSimpleName());
        mPlayingPresenter = new PlayingPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mPlayingPresenter);

    }

    /**
     * @brief Fragment life cycle method onCreateView
     * @param inflater :           object of LayoutInflater
     * @param container :          object of ViewGroup
     * @param savedInstanceState : object of Bundle
     * @return View
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_media_playing_multi_pane_vertical, container, false);
        mMediaTrackListFragmentLayout = view
                .findViewById(R.id.linear_layout_media_playing_multi_pane_vertical_container_bottom);
        updateView();
        TraceLog.exitLog();
        return view;
    }


    /**
     * @brief Method to update playing view
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            addMediaNowPlayingFragment();
            SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
            if (sourceStateInfo != null) {
                int sourceType = sourceStateInfo.getSourceType();
                boolean isProjection = mPlayingPresenter.isProjection(sourceType);
                int projectionType = mPlayingPresenter.getProjectionType(sourceType);
                TraceLog.log(Log.INFO, TAG, "updateView :" + projectionType + " :" + isProjection);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDT_VIEW,
                        "updateView :" + projectionType + " :" + isProjection);
                if (isPlaybackReady(sourceStateInfo)) {
                    if (!isProjection || projectionType == Constants.ProjectionType.APPLE_CARPLAY) {
                        addMediaTrackListFragment();
                    } else {
                        removeTrackListFragment();
                    }
                } else {
                    removeTrackListFragment();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Source state null");
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "updateView is not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mMediaNowPlayingFragment != null
                    && mMediaNowPlayingFragment.isAdded()) {
                mMediaNowPlayingFragment.onPageSelected();
            }
            SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
            if (sourceStateInfo != null) {
                int activeSourceType = sourceStateInfo.getSourceType();
                if (activeSourceType == Constants.SourceType.BTA) {
                    if (isPlaybackReady(sourceStateInfo)) {
                        addMediaTrackListFragment();
                    } else {
                        removeTrackListFragment();
                    }
                    if (getActivity() != null) {
                        MediaFragment mediaFragment = (MediaFragment) getActivity()
                                .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                        if (mediaFragment != null) {
                            mediaFragment.showBrowseCategoryView();
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MediaPlayingMultipaneVerticalFragment onPageSelected mediaFragment");
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "getActivity() is null");
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Other sources");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Source state null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "MPMPVF is not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when a page is unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.onPageUnSelected();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide favorites bar
     * @param showHideFavBar : Flag to show/hide favorites bar
     */
    public void showHideFavoritesBar(boolean showHideFavBar) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.showHideFavoritesBar(showHideFavBar);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide Tracks Popup.
     * @param visibility : visibility.
     */
    public void showHideTracksPopup(int visibility) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null
                && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.showHideTracksPopup(visibility);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check the visibility of the tracks popup.
     * @return boolean : true or false.
     */
    public boolean isVisibleTracksPopup() {
        boolean visibility = false;
        if (isAdded() && mMediaNowPlayingFragment != null && mMediaNowPlayingFragment.isAdded()) {
            visibility = mMediaNowPlayingFragment.isVisibleTracksPopup();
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
        if (isAdded() && mMediaNowPlayingFragment != null && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.showHideTracksInfo(isVisibleInfo, isVisibleTrack);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add media playing view.
     */
    private void addMediaNowPlayingFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        Fragment fragment = fragmentManager
                .findFragmentById(R.id.linear_layout_media_playing_multi_pane_vertical_container_top);
        if (fragment instanceof MediaNowPlayingFragment) {
            return;
        } else {
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mMediaNowPlayingFragment = new MediaNowPlayingFragment();
            fragmentTransaction.replace(R.id.linear_layout_media_playing_multi_pane_vertical_container_top,
                    mMediaNowPlayingFragment,
                    MediaNowPlayingFragment.class.getSimpleName()).commitAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to add Tracklist view.
     */
    private void addMediaTrackListFragment() {
        TraceLog.entryLog();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        mMediaTrackListFragment = new TrackListFragment();
        fragmentTransaction.replace(R.id.linear_layout_media_playing_multi_pane_vertical_container_bottom,
                mMediaTrackListFragment,
                TrackListFragment.class.getSimpleName()).commitAllowingStateLoss();
        fragmentTransaction.setTransition(FragmentTransaction.TRANSIT_NONE);
        if (mMediaTrackListFragmentLayout != null) {
            mMediaTrackListFragmentLayout.setVisibility(View.VISIBLE);
        } else {
            TraceLog.log(Log.WARN, TAG, "mMediaTrackListFragmentLayout is null");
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
                TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange activeSourceType : "
                        + activeSourceType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                        activeSourceType);
                if (MediaUtils.isMediaSource(activeSourceType)) {
                    if (isPlaybackReady(sourceStateInfo)) {
                        updateView();
                    } else {
                        removeTrackListFragment();
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "onNotifySourceStateChange currentSourceStatus is null ");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaNowPlayingFragment onNotifySourceStateChange sourceStateInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NOT_ATTACHED_ON_NOTIFY_SRC_STATE_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the playback ready status
     * @param sourceState : Source state info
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
            TraceLog.log(Log.INFO, TAG, "isPlaybackReady currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment isPlaybackReady sourceState");
        }
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, TAG, " isPlaybackReady: " + status);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ISPLAYBACK_READY_STATUS, status);
        return status;
    }

    /**
     * @brief Method to get the notofication when current playlist changed.
     */
    @Override
    public void notifyCurrentPlayListChanged() {
        SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int activeSourceType = sourceStateInfo.getSourceType();
            TraceLog.log(Log.INFO, TAG, "notifyCurrentPlayListChanged activeSourceType : "
                    + activeSourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NOTIFY_SRC_STATE_CHNG_ACTIVE_SRC_TYPE,
                    activeSourceType);

            if (isPlaybackReady(sourceStateInfo)) {
                updateView();
            } else {
                removeTrackListFragment();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "notifyCurrentPlayListChanged currentSourceStatus is null ");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MediaNowPlayingFragment onNotifySourceStateChange sourceStateInfo");
        }
    }

    /**
     * @brief Default function to notify device connection status
     * @param deviceConnectionInfo : device connection info
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectionInfo) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (deviceConnectionInfo != null) {
                int connectedDevice = deviceConnectionInfo.getSourceType();
                int connectionStatus = deviceConnectionInfo.getConnectionStatus();
                TraceLog.log(Log.INFO, TAG, "connectedDevice : " + connectedDevice);
                TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
                SourceStateInfo sourceStateInfo = mPlayingPresenter.getCurrentSourceState();
                if (sourceStateInfo != null) {
                    int sourceType = sourceStateInfo.getSourceType();
                    TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection current sourceType : "
                            + sourceType);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_ON_NTFY_DEV_CONN,
                            "Source" + connectedDevice + "Status" + connectionStatus + "csource" + sourceType);
                    if (MediaUtils.isMediaSource(connectedDevice)
                            && sourceType == connectedDevice
                            && (connectionStatus == Constants.ConnectionStatus.CONNECTED
                            || connectionStatus == Constants.ConnectionStatus.DISCONNECTED)) {
                        TraceLog.log(Log.INFO, TAG, "update tracklist onNotifyDeviceConnection");
                        updateView();
                    } else {
                        TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection not handled");
                    }
                } else {
                    TraceLog.log(Log.WARN, TAG, "Source state null");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MediaFragment onNotifyDeviceConnectionChange sourceState, deviceConnectionInfo");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_MEDIA_FRAG_NOT_ATTACHED_ON_NOTIFY_DEV_CONN_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the Track List fragment
     */
    private void removeTrackListFragment() {
        TraceLog.entryLog();
        FragmentManager fragmentManager = getChildFragmentManager();
        if (mMediaTrackListFragment != null) {
            fragmentManager.beginTransaction()
                    .remove(mMediaTrackListFragment).commitNowAllowingStateLoss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of the info layout.
     * @param isVisibleInfo : boolean true/false.
     */
    public void handleInfoPopupBackground(boolean isVisibleInfo) {
        TraceLog.entryLog();
        if (isAdded() && mMediaNowPlayingFragment != null && mMediaNowPlayingFragment.isAdded()) {
            mMediaNowPlayingFragment.handleInfoPopupBackground(isVisibleInfo);
        }
        TraceLog.exitLog();
    }
}
