/**
 * @file SourceSelectionFragment.java
 * @brief This file contains the implementation of source selection fragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.util.Log;
import android.view.View;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.ISourceSelectionPresenter;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief Implementation for SourceSelectionFragment class.
 *        SourceFragment class contains the implementations for switching media source and it
 *        also extends MediaBaseFragment class.
 */
public abstract class SourceSelectionFragment extends MediaBaseFragment
        implements ISourceSelectionView, View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * To indicate source switch request send to service
     */
    protected boolean mIsSourceSwitchRequested = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * @brief Constructor for SourceSelection fragment.
     */
    public SourceSelectionFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief Method to update source selection view.
     */
    public abstract void updateView();

    /**
     * @brief Method to change selected source as active source
     * @param sourceType : Selected source either from source grid or fav bar.
     */
    public abstract void handleSourceSwitch(int sourceType);

    /**
     * @brief Method to get source selection presenter.
     * @return ISourceSelectionPresenter : object.
     */
    public abstract ISourceSelectionPresenter getSourcePresenter();

    /**
     * @brief Method to perform already selected source actions.
     * @param sourceType : source type.
     */
    protected void performActiveSourceActions(int sourceType) {
    }

    /**
     * @brief Method to switch multi page tab
     * @param position : tab position
     */
    public void switchTab(int position) {
        TraceLog.entryLog();
        Fragment fragment =  getParentFragment();
        if (fragment instanceof SourceFragment) {
            ((SourceFragment) fragment).switchTab(position);
        } else {
            TraceLog.log(Log.WARN, TAG, "switchTab Parent fragment NULL");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "switchTab: Parent fragment NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    public void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        Fragment fragment = getParentFragment();
        if (fragment instanceof SourceFragment) {
            ((SourceFragment) fragment).setMediaTabVisibility(visibility);
        }  else {
            TraceLog.log(Log.WARN, TAG, "setMediaTabVisibility Parent fragment NULL");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "setMediaTabVisibility: Parent fragment NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To enable browse tab based on selected source.
     * @param enableBrowseTab : Variable used to identify enabled or disabled state of BROWSE TAB.
     */
    public void updateBrowseTab(boolean enableBrowseTab) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof SourceFragment) {
                ((SourceFragment) fragment).updateBrowseTab(enableBrowseTab);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "MediaFragment not initialized");
                mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_UPDATE_BROWSE_TAB_MEDIA_FRAG_NOT_INITIALIZED);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updateBrowseTab Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_NOT_ATTACHED_UPDATE_BROWSE_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To enable or disable playing tab based on selected source.
     * @param enablePlayingTab : Variable used to identify enabled or disabled state of playing TAB.
     */
    public void updatePlayingTab(boolean enablePlayingTab) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof SourceFragment) {
                ((SourceFragment) fragment).updatePlayingTab(enablePlayingTab);
            } else {
                TraceLog.log(Log.DEBUG, TAG, "MediaFragment not initialized");
                mLogUtility.debug(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_UPDATE_PLYING_TAB_MEDIA_FRAG_NOT_INITIALIZED);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "updatePlayingTab Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_FRAG_NOT_ATTACHED_UPDATE_PLYING_TAB);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief to set Bt connection popup
     * @param context : context
     */
    public void setBtConnectionPopup(Context context) {
        TraceLog.entryLog();
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.BTA_CONNECTION);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.TWO_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(context, hmi.common.resources.R.string
                .media_text_popup_no_bt_connected));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(context, hmi.common.resources.R.string
                .media_text_popup_pair_bt));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(context,
                hmi.common.resources.R.string.media_text_popup_yes), MediaUtils.getStringResource(context,
                hmi.common.resources.R.string.media_text_popup_no), });
        TraceLog.log(Log.INFO, TAG, "getPopupId : " + mediaPopupInfo.getPopupId()
                + "getPopupType : " + mediaPopupInfo.getPopupType());
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_BT_CONNECTION_POPUP,
                new Integer[]{mediaPopupInfo.getPopupId(), mediaPopupInfo.getPopupType()});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_BT_CONNECTION_POPUP_ID, popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId  : popup Id.
             * @param buttonId : button Id.
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_SET_BT_CONNECTION_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.BTA_CONNECTION) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.BUTTON1) {
                        MediaUtils.launchBtDeviceManager(context, MediaConstants.DeviceManagerScreen.DEFAULT, false);
                    } else {
                        MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BTA_CONNECTION);
                    }
                }
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Setting Onclick listener for source grid.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (isAdded()) {
            int selectedButtonId = view.getId();
            TraceLog.log(Log.INFO, TAG, "selectedButtonId " + selectedButtonId);
            int selectedSource = Constants.SourceType.NONE;
            switch (selectedButtonId) {
                case Constants.SourceType.RADIO_FM:
                    selectedSource = Constants.SourceType.RADIO_FM;
                    break;
                case Constants.SourceType.RADIO_AM:
                    selectedSource = Constants.SourceType.RADIO_AM;
                    break;
                case Constants.SourceType.USB1:
                    selectedSource = Constants.SourceType.USB1;
                    break;
                case Constants.SourceType.USB2:
                    selectedSource = Constants.SourceType.USB2;
                    break;
                case Constants.SourceType.BTA:
                    selectedSource = Constants.SourceType.BTA;
                    break;
                case Constants.SourceType.AUX:
                    selectedSource = Constants.SourceType.AUX;
                    break;
                case Constants.SourceType.SIRIUS_XM:
                    selectedSource = Constants.SourceType.SIRIUS_XM;
                    break;
                case Constants.SourceType.CP_PROJECTION:
                    selectedSource = Constants.SourceType.CP_PROJECTION;
                    break;
                case Constants.SourceType.AA_PROJECTION:
                    selectedSource = Constants.SourceType.AA_PROJECTION;
                    break;
                case Constants.SourceType.CL_PROJECTION:
                    selectedSource = Constants.SourceType.CL_PROJECTION;
                    break;
                case Constants.SourceType.ALEXA:
                    selectedSource = Constants.SourceType.ALEXA;
                    break;
                case Constants.SourceType.DAB:
                    selectedSource = Constants.SourceType.DAB;
                    break;
                default:
                    TraceLog.log(Log.ERROR, TAG, "Click not handled");
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_NOT_HANDLED);
                    break;
            }
            TraceLog.log(Log.INFO, TAG, "selectedSource : " + selectedSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_ON_CLICK_SELECTED_SRC, selectedSource);
            handleSourceSwitch(selectedSource);
        } else {
            TraceLog.log(Log.INFO, TAG, "onClick Fragment is not attached");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_IS_NOT_ADDED_ON_CLICK);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform projection source action.
     * @param sourceType : source type.
     * @param currentSource : current source.
     */
    protected final void performProjectionSourceActions(int sourceType, int currentSource) {
        TraceLog.entryLog();
        int connectionStatus = getSourcePresenter().getConnectionStatus(sourceType);
        int projectionType = getSourcePresenter().getProjectionType(sourceType);
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED
                && (sourceType != Constants.SourceType.USB1
                && sourceType != Constants.SourceType.USB2)) {
            if (projectionType == Constants.ProjectionType.APPLE_CARPLAY) {
                getSourcePresenter().showProjection();
            } else if (sourceType == currentSource) {
                performActiveSourceActions(sourceType);
                playConfirmationTone(sourceType);
            } else {
                getSourcePresenter().switchSource(sourceType);
                mIsSourceSwitchRequested = true;
            }
        } else if (sourceType != currentSource) {
            if ((sourceType == Constants.SourceType.USB1
                    || sourceType == Constants.SourceType.USB2)
                    && connectionStatus == Constants.ConnectionStatus.CONNECTED
                    && projectionType != Constants.ProjectionType.NONE) {
                MediaLiveModelImpl.getInstance().handleFunctionNotAvailablePopup(sourceType);
                getSourcePresenter().playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
            } else if (connectionStatus == Constants.ConnectionStatus.DISCONNECTED) {
                getSourcePresenter().changeAudioSource(sourceType);
                mIsSourceSwitchRequested = true;
            } else {
                TraceLog.log(Log.WARN, TAG, "performActiveSourceActions : Event not handled");
            }
        } else {
            performActiveSourceActions(sourceType);
            playConfirmationTone(sourceType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  selectedSource : selected source which is to be played.
     */
    protected final void playConfirmationTone(int selectedSource) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "playConfirmationTone selectedSource : " + selectedSource);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_PLAY_CONFIRMATION_TONE_SELECTED_SRC,
                selectedSource);
        int connStatus = getSourcePresenter().getConnectionStatus(selectedSource);
        TraceLog.log(Log.INFO, TAG, "playConfirmationTone connection status: " + connStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_SELECTN_FRGMNT_PLAY_CONFIRMATION_TONE_CONN_STATUS, connStatus);
        if (selectedSource == Constants.SourceType.BTA && connStatus == Constants.ConnectionStatus.CONNECTED) {
            if (getSourcePresenter().getA2dpConnectionStatus(Constants.SourceType.USB1)
                    == Constants.IpodA2DpConnectionStatus.CONNECTED
                    || getSourcePresenter().getA2dpConnectionStatus(Constants.SourceType.USB2)
                    == Constants.IpodA2DpConnectionStatus.CONNECTED
                    || getSourcePresenter().getEmergencyCallStatus()
                    == Constants.EPhoneCallStatus.STARTED) {
                getSourcePresenter().playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
            }
        } else {
            if (connStatus == Constants.ConnectionStatus.DISCONNECTED
                    || (selectedSource == Constants.SourceType.ALEXA
                    && !getSourcePresenter().isAlexaLinked())) {
                //If source is greyed out/disconnected, then confirmation tone is played
                getSourcePresenter().playConfirmationTone(Constants.ConfirmationToneTypes
                        .CONFIRMATION_TONE_2);
            } else {
                TraceLog.log(Log.WARN, TAG, "playConfirmationTone source has been connected...");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to determine whether custom sound effects to be enabled or not.
     * @param favoriteSource : Source in the favorite item.
     * @param connectionStatus : Connection status of the source in favourite item
     * @return boolean : boolean indicating custom sound to be enabled or not.
     */
    public boolean shouldEnableSoundEffects(int favoriteSource, int connectionStatus) {
        boolean shouldEnableDefaultSound = MediaConstants.CONST_TRUE;
        switch (favoriteSource) {
            case Constants.SourceType.USB1:
            case Constants.SourceType.USB2:
                shouldEnableDefaultSound = configToneForProjSource(favoriteSource, connectionStatus);
                break;
            case Constants.SourceType.AUX:
                shouldEnableDefaultSound = (connectionStatus == Constants.ConnectionStatus.CONNECTED
                        ? MediaConstants.CONST_TRUE : MediaConstants.CONST_FALSE);
                break;
            case Constants.SourceType.ALEXA:
                shouldEnableDefaultSound = (getSourcePresenter().isAlexaLinked()
                        ? MediaConstants.CONST_TRUE : MediaConstants.CONST_FALSE);
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "default case not handled!");
                break;
        }
        return shouldEnableDefaultSound;
    }

    /**
     * @brief Method to set CONF 2 tone based on button state and error.
     * @param connectionStatus : Connection status of the source
     * @param usb1A2dpStatus : USB1 a2dp status
     * @param usb2A2dpStatus : USB2 a2dp status
     */
    public boolean configureBtnTone(int connectionStatus, int usb1A2dpStatus, int usb2A2dpStatus) {
        TraceLog.entryLog();
        boolean canEnableSound;
        if (usb1A2dpStatus == Constants.IpodA2DpConnectionStatus.CONNECTED
                || usb2A2dpStatus == Constants.IpodA2DpConnectionStatus.CONNECTED
                || getSourcePresenter().getEmergencyCallStatus()
                == Constants.EPhoneCallStatus.STARTED) {
            canEnableSound = MediaConstants.CONST_FALSE;
        } else {
            canEnableSound = MediaConstants.CONST_TRUE;
        }
        TraceLog.exitLog();
        return canEnableSound;
    }

    /**
     * @brief Method to set CONF 2 tone based on button state and error.
     * @param selectedSource : selected projection source
     * @param connectionStatus : Connection status of the source
     */
    private boolean configToneForProjSource(int selectedSource, int connectionStatus) {
        TraceLog.entryLog();
        boolean canEnableSound;
        int projectionType = getSourcePresenter().getProjectionType(selectedSource);
        int deviceType = getSourcePresenter().getConnectedDeviceType(selectedSource);
        if (connectionStatus == Constants.ConnectionStatus.CONNECTED) {
            if (projectionType != Constants.ProjectionType.NONE
                    && (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL
                    || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP
                    || deviceType == Constants.DeviceType.PROJECTION_WIRED_AA)) {
                canEnableSound = MediaConstants.CONST_FALSE;
            } else {
                canEnableSound = MediaConstants.CONST_TRUE;
            }
        } else {
            canEnableSound = MediaConstants.CONST_FALSE;
        }
        TraceLog.exitLog();
        return canEnableSound;
    }
}