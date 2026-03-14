/**
 * @file        SiriusxmPopupModelImpl.java
 * @brief       Implementation of SiriusxmPopupModelImpl.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.domain.model.siriusxm;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.MediaHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiData;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiServiceInterface;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmPopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

/**
 * @brief Interface denoting for SiriusxmPopupModelImpl.
 */
public class SiriusxmPopupModelImpl implements ISiriusxmPopupModel {

    /**
     * Instance of SiriusxmHmiServiceInterface
     */
    private  SiriusxmHmiServiceInterface mSiriusxmHmiServiceInterface;

    /**
     * Instance of SiriusxmHmidata.
     */
    private SiriusxmHmiData mSiriusxmHmiData;

    /**
     * Instance of MediaHmiData.
     */
    private MediaHmiData mMediaHmiData;

    /**
     * Instance of ExtPopupReqInfo.
     */
    private ExtPopupReqInfo mReqInfo;

    /**
     * Instance of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener mPopupNotificationListener;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of HashMap.
     */
    private HashMap<Integer, Integer> mPopupStatusList = new HashMap<>();

    /**
     * @brief Constructor of SiriusxmPopupModelImpl.
     * @param siriusxmPopupPresenter : Instance of ISiriusxmPopupPresenter.
     */
    public SiriusxmPopupModelImpl(ISiriusxmPopupPresenter siriusxmPopupPresenter) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Presenter" + siriusxmPopupPresenter);
        mSiriusxmHmiData = ServiceInterfaceManager.getInstance().getSiriusHmiData();
        mMediaHmiData = ServiceInterfaceManager.getInstance().getMediaHmiData();
        mSiriusxmHmiServiceInterface = ServiceInterfaceManager.getInstance().getSiriusxmHmiServiceInterface();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of the popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status.
     */
    @Override
    public int showPopup(final int popupType, final ExtPopupReqInfo reqInfo, final
        ExtPopupNotificationListener popupNotificationListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_TYPE: " + popupType);
        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        mReqInfo = reqInfo;
        mPopupNotificationListener = popupNotificationListener;
        if (!ServiceInterfaceManager.getInstance().getPopupBindStatus()) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup service binding failed.");
        } else {
            status = handlePopUpDisplay(popupType);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        mSiriusxmHmiServiceInterface.playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        mSiriusxmHmiServiceInterface.playAlert(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mSiriusxmHmiServiceInterface.playConfirmationTone(toneType);
    }

    /**
     * @brief Method used to handle different popups.
     * @param popupType : Type of Popup to be displayed.
     * @return int : Status.
     */
    private int handlePopUpDisplay(int popupType) {
        TraceLog.entryLog();
        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        TraceLog.log(MediaConstants.TAG, "popup type: " + popupType);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_TYPE : " + popupType);
        switch (popupType) {
            case SiriusXmConstants.POPUP_TYPE_SONG_ARTIST_NOTIFICATION:
                status = show(popupType, mReqInfo, mPopupNotificationListener);
                break;

            case SiriusXmConstants.POPUP_TYPE_SXM:
                status = show(popupType, mReqInfo, mPopupNotificationListener);
                break;

            default:
                mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_MODEL_STATUS, "handlePopUpDisplay : invalid type");
                break;
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup Status: " + status);
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : status of current dismissed popup.
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber) {
        TraceLog.entryLog();
        boolean status = false;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "SxmPopupModel > dismmisPopup:" + mPopUpReceiptNumber);
        try {
            status = PopupManager.getInstance().cancel(mPopUpReceiptNumber, true);
        } catch (RemoteException exception) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "RemoteException: " + exception);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @param isShowingDistractionPopup : driver distraction popup visibility
     * @return boolean : status of current dismissed popup.
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber, boolean isShowingDistractionPopup) {
        TraceLog.entryLog();
        boolean status = false;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "SxmPopupModel > dismmisPopup:" + mPopUpReceiptNumber);
        try {
            status = PopupManager.getInstance().cancel(mPopUpReceiptNumber, true);
        } catch (RemoteException exception) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "RemoteException: " + exception);
        }
        if (isShowingDistractionPopup) {
            mSiriusxmHmiData.setDistractionPopupVisibleStatus(false);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to show the popup.
     * @param popupType : Type popup displaying.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Instance of ExtPopupNotificationListener.
     * @return int : Status of the current popup.
     */
    private int show(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "mReqInfo : " + reqInfo);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "listener : " + popupNotificationListener);
        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        try {
            status = PopupManager.getInstance().show(reqInfo, popupNotificationListener);
            mPopupStatusList.put(popupType, status);
        } catch (RemoteException exception) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "RemoteException : " + exception);
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_TYPE : " + popupType);
        return status;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        Iterator iterator = mPopupStatusList.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry pair = (Map.Entry) iterator.next();
            try {
                int popupReceiptNumber = (int) pair.getValue();
                if (popupReceiptNumber > MediaConstants.INVALID_RECEIPT_NUMBER) {
                    PopupManager.getInstance().cancel(popupReceiptNumber, true);
                }
            } catch (RemoteException exception) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "RemoteException_: " + exception);
            }
            iterator.remove();
        }
    }

    /**
     * @brief Method used to register intents for receiver.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        PopupManager.getInstance().registerIntent(intentList, popupReceiptNumber);
    }

    /**
     * @brief Method used to get the radioid.
     * @param context : Instance of context.
     * @param status : It represent the popup type is in app or out of app.
     * @param popupReceiptNumber : Variable to store popup receipt number.
     */
    @Override
    public String getRadioId(Context context, boolean status, int popupReceiptNumber) {
        return mSiriusxmHmiServiceInterface.getRadioId();
    }

    /**
     * @brief Method used to set message event feed back.
     * @param notificationAction : Variable to store notification action.
     * @param queueId : Variable to store the queue id.
     */
    @Override
    public void setUserMessageEventFeedback(int notificationAction, int popupReceiptNumber, int queueId) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "PopupModel > Feedback notificationAction= " + notificationAction);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "PopupModel > Feedback popupReceiptNumber= " + popupReceiptNumber);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "PopupMPopupModel > setUserMessageEventFeedback queueId= " + queueId);
        mSiriusxmHmiServiceInterface.setUserMessageEventFeedback(notificationAction, queueId);
        dismissPopup(popupReceiptNumber);
    }

    /**
     * @brief This method is used to handle the dynamic user button action in the notification.
     * @param notificationAction : The notification action performed.
     * @param popupReceiptNumber : Variable to store popup receipt number.
     * @param guId : Variable to store the guid.
     */
    @Override
    public void setUserMessageEventFeedbackWithGuId(int notificationAction, int popupReceiptNumber,
                                                    String guId) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "PopupModel > FeedbackWithGuId notificationAction= " + notificationAction);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                "PopupModel > FeedbackWithGuId popupReceiptNumber= " + popupReceiptNumber);
        mSiriusxmHmiServiceInterface.setUserMessageEventFeedbackWithGuId(notificationAction, guId);
        dismissPopup(popupReceiptNumber);
    }

    /**
     * @brief Method to call setCurrentMessageEventVisible Api after displaying the popup.
     * @param queueId : Variable to store the queue id.
     * @return int : Status of setCurrentMessageEventVisible Api call.
     */
    public int setCurrentMessageEventVisible(int queueId) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_POPUP_RECEIPT_NUMBER,
                "setCurrentMessageEventVisible queueId :" + queueId);
        int status = MediaConstants.ITEM_INVALID;
        if (mSiriusxmHmiServiceInterface != null) {
            status = mSiriusxmHmiServiceInterface.setCurrentMessageEventVisible(queueId);
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_POPUP_RECEIPT_NUMBER,
                "setCurrentMessageEventVisible status :" + status);
        return status;
    }

    /**
     * @brief Method to set the siriusxm manage notification coaching popup status.
     * @param status : Value to be set when pop up is visible or not.
     */
    @Override
    public void setManageNotificationPopupStatus(boolean status) {
        mSiriusxmHmiData.setManageNotificationPopupStatus(status);
    }

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    @Override
    public String getActivePhone() {
        String deviceId = "";
        if (mSiriusxmHmiServiceInterface != null) {
            deviceId = mSiriusxmHmiServiceInterface.getActivePhone();
        }
        return deviceId;
    }

    /**
     * @brief To start dialing a number.
     * @param number :  Number to be dialed.
     * @param deviceId :  Device address à deviceData.getDeviceId().
     */
    @Override
    public void dial(String number, String deviceId) {
        if (mSiriusxmHmiServiceInterface != null) {
            mSiriusxmHmiServiceInterface.dial(number, deviceId);
        }
    }

    /**
     * @brief Method to set siriusxm up sell popup status.
     * @param status : Status of siriusxm up sell popup.
     */
    @Override
    public void setUpsellPopupStatus(boolean status) {
        mSiriusxmHmiData.setUpsellPopupStatus(status);
    }

    /**
     * @brief Method to set siriusxm subscription popup status.
     * @param status : Status of siriusxm subscription popup.
     */
    @Override
    public void setSubscriptionPopupStatus(boolean status) {
        mSiriusxmHmiData.setSubscriptionPopupStatus(status);
    }

    /**
     * @brief Method to set active sxm popup receipt number.
     * @param activePopupReceiptNumber : Receipt number.
     */
    @Override
    public void setActivePopupReceiptNumber(int activePopupReceiptNumber) {
        mMediaHmiData.setActivePopupReceiptNumber(activePopupReceiptNumber);
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    @Override
    public boolean isActiveCallAvailable() {
        return mSiriusxmHmiServiceInterface.isActiveCallAvailable();
    }

    /**
     * @brief Method to set siriusxm no data popup status.
     * @param status : Status of siriusxm no data modal popup.
     */
    @Override
    public void setNoDataModalStatus(boolean status) {
        mSiriusxmHmiData.setNoDataModalStatus(status);
    }

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    @Override
    public boolean getNoDataModalStatus() {
        return mSiriusxmHmiData.getNoDataModalStatus();
    }

    /**
     * @brief Method to set siriusxm block explicit popup status.
     * @param status : Status of siriusxm block explicit popup.
     */
    public void setBlockExplicitPopupStatus(boolean status) {
        mSiriusxmHmiData.setBlockExplicitPopupStatus(status);
    }

    /**
     * @brief Method to switch to sxm settings from vehicle preset.
     * @param receiptNumber : Pop up receipt number.
     * @param context : Instance of Context.
     */
    @Override
    public void switchToSettingsFromPreset(int receiptNumber, Context context) {
        new Handler().postDelayed(() -> dismissPopup(receiptNumber),
                SiriusXmConstants.SXM_NOTIFICATION_POPUP_DELAY);
        Intent intent = new Intent(SiriusXmConstants.ACTION_POPUP_SWITCH_SCREEN_SETTINGS);
        context.sendBroadcast(intent);
    }

    /**
     * @brief Method used to update popup.
     * @param popupReceiptNumber : Type of popup.
     * @param updateInfo : Instance of ExtPopupReqInfo.
     * @return boolean : Status of the operation.
     */
    @Override
    public boolean updatePopup(int popupReceiptNumber, ExtPopupUpdateInfo updateInfo) {
        boolean status = false;
        try {
            status = PopupManager.getInstance().update(popupReceiptNumber, updateInfo);
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Remote exception :" + e);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "Update popup exception" + e.getMessage());
        }
        return status;
    }

    /**
     * @brief This method is used to remove inbox messages.
     * @param guid : Variable to store the guid.
     */
    @Override
    public void removeInboxMessage(String guid) {
        if (mSiriusxmHmiServiceInterface != null) {
            mSiriusxmHmiServiceInterface.removeInboxMessage(guid);
        }
    }

    /**
     * @brief Method to get current source
     * @return int  : currentSource
     */
    @Override
    public int getCurrentSource() {
        TraceLog.entryLog();
        int currentSource = ServiceInterfaceManager.getInstance()
                .getMediaHmiServiceInterface().getCurrentSource();
        mSiriusxmHmiData.setPreviousMediaSource(currentSource);
        TraceLog.exitLog();
        return currentSource;
    }

    /**
     * @brief Method to switch source to Sxm.
     */
    @Override
    public void switchSourceToSxm() {
        TraceLog.entryLog();
        ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .switchSource(Constants.SourceType.SIRIUS_XM);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to handle ivsm audio play complete event.
     */
    public void onNotifyIvsmAudioPlayCompleteEvent() {
        TraceLog.entryLog();
        int previousSource = mSiriusxmHmiData.getPreviousMediaSource();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_MODEL_STATUS,
                "onNotifyIvsmAudioPlayCompleteEvent perv source" + previousSource);
        if (previousSource != Constants.SourceType.NONE) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_MODEL_STATUS, "SwitchSource to prev state");
            ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                    .switchSource(previousSource);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief :Method to increment counter.
     */
    @Override
    public void incrementCounter() {
        mSiriusxmHmiData.incrementCounter();
    }

    /**
     * @brief Method to get the counter.
     * @return int : Counter length.
     */
    @Override
    public int getCounter() {
        return mSiriusxmHmiData.getCounter();
    }

    /**
     * @brief :Method to set popup visible status.
     * @param popupVisibility : Set the driver distraction popup visibility.
     */
    @Override
    public void setDistractionPopupVisibleStatus(boolean popupVisibility) {
        mSiriusxmHmiData.setDistractionPopupVisibleStatus(popupVisibility);
    }

    /**
     * @brief :Method to set popup visible status.
     * @return boolean : popup visibility status.
     */
    @Override
    public boolean getDistractionPopupVisibleStatus() {
        return mSiriusxmHmiData.getDistractionPopupVisibleStatus();
    }
}
