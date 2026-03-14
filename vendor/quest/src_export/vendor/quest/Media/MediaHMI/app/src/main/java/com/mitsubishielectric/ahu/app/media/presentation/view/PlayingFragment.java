/**
 * @file        PlayingFragment.java
 * @brief       This file contains the implementation of playing fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.PAGE_POSITION;

import android.os.Bundle;
import android.util.Log;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IPlayingPresenter;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Arrays;

/**
 * @brief   Implementation for PlayingFragment class.
 *          PlayingFragment class contains the implementations for showing play back information
 *          and also extends MediaBaseFragment class.
 */
public abstract class PlayingFragment extends MediaBaseFragment implements IPlayingView, IBasePager {

    /**
     * Variable for expanded info maximum height.
     */
    public static final float EXPANDED_INFO_MAX_HEIGHT = 0.770370370F;

    /**
     * Variable for expanded info maximum height.
     */
    public static final float EXPANDED_INFO_MIN_HEIGHT = 0.5296F;

    /**
     * Instance of ScreenResolution.
     */
    protected ScreenResolution mScreenResolution;

    /**
     * variable to store object of IPlayingPresenter
     */
    protected IPlayingPresenter mPlayingPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store the emergency call status.
     */
    private int mEmergencyCallStatus = Constants.EPhoneCallStatus.TERMINATED;

    /**
     * Variable to store page position.
     */
    private int mPagePosition;

    /**
     * @brief Constructor of playing fragment
     */
    public PlayingFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to show/hide favorites bar
     */
    public abstract void showHideFavoritesBar(boolean showHideFavBar);

    /**
     * @brief Method to show/hide Tracks Popup.
     */
    public abstract void showHideTracksPopup(int visibility);

    /**
     * @brief Method to check the visibility of the tracks popup.
     */
    public abstract boolean isVisibleTracksPopup();

    /**
     * @brief Method to set the background of the tracks info.
     */
    public abstract void showHideTracksInfo(boolean isVisibleInfo, boolean isVisibleTrack);

    /**
     * @brief Method to set the background of info layout.
     */
    public abstract void handleInfoPopupBackground(boolean isVisibleInfo);

    /**
     * @brief Method to update playing view
     */
    public abstract void updateView();

    /**
     * @brief  onCreate Method
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onCreate(savedInstanceState);
        Bundle bundle = getArguments();
        if (bundle != null) {
            mPagePosition = bundle.getInt(PAGE_POSITION);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_ON_CREATE,
                PlayingFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Function to notify emergency call status
     * @param emergencyCallStatus : Status of emergecy call
     */
    @Override
    public void notifyEmergencyCallStatus(int emergencyCallStatus) {
        TraceLog.entryLog();
        mEmergencyCallStatus = emergencyCallStatus;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_NFY_EMR_CALL_STATUS, emergencyCallStatus);
        TraceLog.log(Log.INFO, TAG, "notifyEmergencyCallStatus-->" + emergencyCallStatus);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(visibility);
            } else {
                TraceLog.log(Log.WARN, TAG, "setMediaTabVisibility Parent fragment NULL");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "setMediaTabVisibility: Parent fragment NULL");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to switch multi page tab.
     * @param position : Tab position.
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_FRAG_SWITCH_TAB, position);
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            ((MediaFragment) fragment).switchTab(position);
        } else {
            TraceLog.log(Log.WARN, TAG, "switchTab Parent fragment NULL");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "switchTab: Parent fragment NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update browse tab state
     * @param isEnable : enable/disable
     */
    public void updateBrowseTab(boolean isEnable) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            ((MediaFragment) fragment).updateBrowseTab(isEnable);
        } else {
            TraceLog.log(Log.WARN, TAG, "updateBrowseTab Parent fragment NULL");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "updateBrowseTab: Parent fragment NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to enable/gray out browse tab
     * @param sourceType : current source
     */
    public void updatePlayingTabName(int sourceType) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLAYING_TAB_NAME, sourceType);
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            ((MediaFragment) fragment).updatePlayingTabName(sourceType);
        } else {
            TraceLog.log(Log.WARN, TAG, "MediaFragment not initialized");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_PLYING_FRAG_UPDATE_PLYING_TAB_NAME_MEDIA_FRAG_NOT_INIT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for switch mange notification tab.
     * @param clickFrom : It represent the current page artist/sports.
     */
    public void navigateToManageNotification(int clickFrom) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaFragment) {
            ((MediaFragment) fragment).navigateToManageNotification(clickFrom);
        } else {
            TraceLog.log(Log.WARN, TAG, "navigateToManageNotification Parent fragment NULL");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "navigateToManageNotification: Parent fragment NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to open source popup.
     */
    public void onMediaPressed() {
        TraceLog.entryLog();
        if (isAdded()) {
            MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
            mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP);
            mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.SOURCE_POPUP);
            mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
            mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.FIVE_SEC_TIMEOUT);
            mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_2);
            mEmergencyCallStatus = mPlayingPresenter.getEmergencyCallStatus();
            int screenSize = getScreenSize();

            int[] recentSourceList = mPlayingPresenter.getRecentSources(screenSize);

            int sourceCountLimit;
            if (recentSourceList != null && recentSourceList.length > MediaConstants.CONST_ZERO) {

                if (screenSize == Constants.ScreenSize.TEN_POINT_ONE) {
                    sourceCountLimit = Math.min(MediaConstants.CONST_SIX, recentSourceList.length);
                } else {
                    sourceCountLimit = Math.min(MediaConstants.CONST_FIVE, recentSourceList.length);
                }

                int[] truncatedSourceList = new int[sourceCountLimit];
                System.arraycopy(recentSourceList, MediaConstants.INDEX_ZERO, truncatedSourceList,
                        MediaConstants.INDEX_ZERO, sourceCountLimit);
                mediaPopupInfo.setRecentSourceList(truncatedSourceList);
                TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                        + "getPopupType : " + mediaPopupInfo.getPopupType());
                TraceLog.log(Log.INFO, TAG, "Recent Source list : "
                        + Arrays.toString(recentSourceList));
                TraceLog.log(Log.INFO, TAG, "Truncated Source list : "
                        + Arrays.toString(truncatedSourceList));
                MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

                    /**
                     * @param popupId : popup Id
                     * @brief Notify popup timeout
                     */
                    @Override
                    public void onPopupTimeout(int popupId) {
                        TraceLog.entryLog();
                        TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SOURCE_CONN_TIME_OUT_POPUP_TIMEOUT, popupId);
                        TraceLog.exitLog();
                    }

                    /**
                     * @param popupId  : popup Id.
                     * @param buttonId : button Id.
                     * @brief Notify popup button selected
                     */
                    @Override
                    public void onButtonSelected(int popupId, int buttonId) {
                        TraceLog.entryLog();
                        //Do nothing
                        TraceLog.exitLog();
                    }

                    /**
                     * @param popupId  : popup Id.
                     * @param buttonId : button Id.
                     * @brief Notify source popup button selected
                     */
                    @Override
                    public void onSourcePopupButtonSelected(int popupId, int buttonId, int sourceType) {
                        TraceLog.entryLog();
                        TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                        TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SOURCE_CONN_POPUP_ID_BTN_ID,
                                new Integer[]{popupId, buttonId});
                        if (popupId == MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP
                                && buttonId == MediaConstants.MediaPopupButtonId.SOURCE_BUTTON) {
                            handleSourceSwitch(sourceType);
                        }
                        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.MEDIA_SOURCE_POPUP);
                        TraceLog.exitLog();
                    }

                    /**
                     * @param sourceType : source type.
                     * @brief Method to handle source switch.
                     */
                    private void handleSourceSwitch(int sourceType) {
                        TraceLog.entryLog();
                        int projectionType = mPlayingPresenter.getProjectionType(sourceType);
                        int currentSource = mPlayingPresenter.getCurrentSourceState().getSourceType();
                        boolean isProjectionSource = mPlayingPresenter.isProjectionSupportedSource(sourceType);

                        if (isProjectionSource
                                && projectionType != Constants.ProjectionType.NONE) {
                            TraceLog.log(Log.INFO, TAG, "Invoke showProjection");
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_POPUP_ON_CLICK_SHOW_PROJECTION,
                                    sourceType);
                            performProjectionSourceAction(sourceType, currentSource);
                        } else if (sourceType == Constants.SourceType.BTA) {
                            Fragment parentFragment = getParentFragment();
                            if (parentFragment instanceof MediaFragment) {
                                ((MediaFragment) parentFragment).switchSource(sourceType);
                            }
                        } else if (sourceType != currentSource) {
                            mPlayingPresenter.switchSource(sourceType);
                        }  else {
                            performSelectedSourceAction(sourceType, isProjectionSource);
                        }
                        TraceLog.exitLog();
                    }
                });

            }
        } else {
            TraceLog.log(Log.WARN, TAG, "PlayingFragment is not updated");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "PlayingFragment onMediaPressed not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set tab position to reload fragment in view pager
     */
    @Override
    public void setPagePosition(int pagePosition) {
        TraceLog.entryLog();
        mPagePosition = pagePosition;
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_SET_PAGE_POS,
                PlayingFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get playing page position
     * @return Integer playing page position
     */
    @Override
    public int getPagePosition() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BASE_FRAGMENT_GET_PAGE_POS,
                PlayingFragment.class.getSimpleName() + mPagePosition);
        TraceLog.exitLog();
        return mPagePosition;
    }

    /**
     * @brief Method to perform selected source action.
     * @param selectedSource : selected source.
     * @param currentSource : current source.
     */
    private void performProjectionSourceAction(int selectedSource, int currentSource) {
        TraceLog.entryLog();
        int connectionStatus = mPlayingPresenter.getConnectionStatus(selectedSource);
        int projectionType = mPlayingPresenter.getProjectionType(selectedSource);
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                && (selectedSource != Constants.SourceType.USB1
                && selectedSource != Constants.SourceType.USB2)) {
            if (projectionType == Constants.ProjectionType.APPLE_CARPLAY) {
                mPlayingPresenter.showProjection();
            } else if (selectedSource == currentSource) {
                performSelectedSourceAction(selectedSource, MediaConstants.CONST_TRUE);
            } else {
                mPlayingPresenter.switchSource(selectedSource);
            }
        } else if (selectedSource != currentSource) {
            if ((selectedSource == Constants.SourceType.USB1
                    || selectedSource == Constants.SourceType.USB2)
                    && connectionStatus == Constants.ConnectionStatus.CONNECTED
                    && projectionType
                    != Constants.ProjectionType.NONE) {
                MediaLiveModelImpl.getInstance().handleFunctionNotAvailablePopup(selectedSource);
            } else if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED)  {
                mPlayingPresenter.changeAudioSource(selectedSource);
            } else {
                TraceLog.log(Log.WARN, TAG, "performActiveSourceActions : Event not handled");
            }
        } else {
            performSelectedSourceAction(selectedSource, MediaConstants.CONST_TRUE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform already selected source actions.
     * @param selectedSource : selected source.
     * @param isProjectionSource : condition to check if projection source.
     */
    private void performSelectedSourceAction(int selectedSource, boolean isProjectionSource) {
        TraceLog.entryLog();
        MediaLiveModelImpl.getInstance().handleProjectionSourcePopup(selectedSource);
        if (isProjectionSource
                && mPlayingPresenter.isLastProjectionSource(selectedSource)) {
            TraceLog.log(Log.INFO, TAG, "performSelectedSourceAction : Switching to Source : " + selectedSource);
            mPlayingPresenter.switchSource(selectedSource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief get screen size
     */
    private int getScreenSize() {
        TraceLog.entryLog();
        int screenSize = CommonControlConstants.ScreenSize.SEVEN_INCH;
        if (mScreenResolution != null) {
            screenSize = mScreenResolution.getScreenSize();
        }
        TraceLog.log(Log.INFO, TAG, "screenSize : " + screenSize);
        TraceLog.exitLog();
        return screenSize;
    }
}