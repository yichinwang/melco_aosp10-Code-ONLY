/**
 * @file        SiriusxmPopupPresenterImpl.java
 * @brief       SiriusxmPopupPresenterImpl is used to handle presenter operations.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anisha
 */

package com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm;

import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.model.siriusxm.SiriusxmPopupModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.PopupOnDismiss;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief ISiriusxmPopupPresenter is used to handle presenter operations.
 */

public class SiriusxmPopupPresenterImpl implements ISiriusxmPopupPresenter {

    /**
     * Instance of SiriusxmPopupPresenterImpl.
     */
    private static SiriusxmPopupPresenterImpl sInstance;

    /**
     * Instance of SiriusxmPopupModelImpl.
     */
    private SiriusxmPopupModelImpl mSiriusxmPopupModel;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of PopupOnDismiss;
     */
    private PopupOnDismiss mOnDismissListener;

    /**
     * Variable to store BlockExplicitModelCloseClickListener.
     */
    private BlockExplicitModelCloseClickListener mBlockExplicitModelCloseClickListener;

    /**
     * Variable to store GameScheduledModelCloseClickListener.
     */
    private GameScheduledModelCloseClickListener mGameScheduledModelCloseClickListener;

    /**
     * @brief private constructor for SiriusxmPopupPresenterImpl.
     * @param context : Instance of Context.
     */
    public SiriusxmPopupPresenterImpl(Context context) {
        mSiriusxmPopupModel = new SiriusxmPopupModelImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
    }

    /**
     * @brief To get the instance of SiriusxmPopupPresenterImpl.
     * @param context : Instance of Context.
     * @return SiriusxmPopupPresenterImpl : SiriusxmPopupPresenterImpl instance.
     */
    public static synchronized SiriusxmPopupPresenterImpl getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new SiriusxmPopupPresenterImpl(context);
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief This method is called to play Sound effects.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playSoundEffect(int toneType) {
        TraceLog.entryLog();
        mSiriusxmPopupModel.playSoundEffect(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    @Override
    public int getKeySenseValue() {
        return mSiriusxmPopupModel.getKeySenseValue();
    }

    /**
     * @brief This method is called to play alert tone.
     * @param toneType : Type of tone to be played.
     */
    @Override
    public void playAlert(int toneType) {
        TraceLog.entryLog();
        mSiriusxmPopupModel.playAlert(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is called to play confirmation tone.
     * @param  toneType : Type of tone to be played.
     */
    @Override
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        mSiriusxmPopupModel.playConfirmationTone(toneType);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show popup.
     * @param popupType : Type of popup.
     * @param reqInfo : Instance of ExtPopupReqInfo.
     * @param popupNotificationListener : Listener instance of the popup.
     * @return int : Status of current popup.
     */
    @Override
    public int showPopup(int popupType, ExtPopupReqInfo reqInfo, ExtPopupNotificationListener
            popupNotificationListener) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "POPUP_TYPE : " + popupType);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_SHOW_POPUP_POPUP_TYPE, popupType);

        int status = MediaConstants.DEFAULT_SHOWING_STATUS;
        if (mSiriusxmPopupModel != null) {
            status = mSiriusxmPopupModel.showPopup(popupType, reqInfo,
                    popupNotificationListener);
        }
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup Status: " + status);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_SHOW_POPUP_STATUS, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber) {
        TraceLog.entryLog();
        boolean status = dismissPopup(mPopUpReceiptNumber, true);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @param shouldNavigateToWidget : Variable which specify the app should navigate to Widget
     *                                 screen or not.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber, boolean shouldNavigateToWidget) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "DISMISS_POPUP_RECEIPT_NUMBER " + mPopUpReceiptNumber);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_POPUP_RECEIPT_NUMBER,
                "SiriusxmPopupPresenter > dismissPopup:" + mPopUpReceiptNumber);
        boolean status = false;
        if (mSiriusxmPopupModel != null) {
            status = mSiriusxmPopupModel.dismissPopup(mPopUpReceiptNumber);
            if (status) {
                if (mOnDismissListener != null) {
                    mOnDismissListener.onPopupDismiss(shouldNavigateToWidget);
                    mOnDismissListener.onPopupDismiss();
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "PopPresenter > dismissPopup invoke mOnDismissListener null");
                }
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup Status: " + status
                        + " shouldNavigateToWidget:" + shouldNavigateToWidget);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_STATUS, status);
                if (!sxmPopupApplicationType() && mBlockExplicitModelCloseClickListener != null
                        && shouldNavigateToWidget) {
                    mBlockExplicitModelCloseClickListener.onBlockExplicitModelClose(true);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "PopPresenter > dismissPopup Application is not widget");
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Application is not widget");
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_STATUS, "Popup dismiss error");
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method used to dismiss current showing popup.
     * @param mPopUpReceiptNumber : receipt number of current popup.
     * @param shouldNavigateToWidget : Variable which specify the app should navigate to Widget
     *                                 screen or not.
     * @param isShowingDistractionPopup : driver distraction popup visibility.
     * @return boolean : Status of the current dismissing popup.
     */
    @Override
    public boolean dismissPopup(int mPopUpReceiptNumber, boolean shouldNavigateToWidget,
                                boolean isShowingDistractionPopup) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "DISMISS_POPUP_RECEIPT_NUMBER " + mPopUpReceiptNumber);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_POPUP_RECEIPT_NUMBER,
                "SiriusxmPopupPresenter > dismissPopup:" + mPopUpReceiptNumber);
        boolean status = false;
        if (mSiriusxmPopupModel != null) {
            status = mSiriusxmPopupModel.dismissPopup(mPopUpReceiptNumber, isShowingDistractionPopup);
            if (status) {
                if (mOnDismissListener != null) {
                    mOnDismissListener.onPopupDismiss(shouldNavigateToWidget);
                    mOnDismissListener.onPopupDismiss();
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "PopPresenter > dismissPopup invoke mOnDismissListener null");
                }
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Popup Status: " + status
                        + " shouldNavigateToWidget:" + shouldNavigateToWidget);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_STATUS, status);
                if (!sxmPopupApplicationType() && mBlockExplicitModelCloseClickListener != null
                        && shouldNavigateToWidget) {
                    mBlockExplicitModelCloseClickListener.onBlockExplicitModelClose(true);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "PopPresenter > dismissPopup Application is not widget");
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Application is not widget");
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_POPUP_STATUS, "Popup dismiss error");
            }
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to check the application type is hmi or not.
     * @return boolean : true if hmi is application type.
     */
    private boolean sxmPopupApplicationType() {
        TraceLog.entryLog();
        int applicationType = ServiceInterfaceManager.getInstance().getMediaHmiData().getApplicationType();
        boolean isStatusBarSupported = (applicationType == MediaConstants.ApplicationType.MEDIA_HMI);
        TraceLog.log(SiriusXmConstants.XM_TAG, "sxmPopupApplicationType applicationType [" + applicationType
                + "] sxmPopupApplicationType [" + isStatusBarSupported + " ]");
        TraceLog.exitLog();
        return isStatusBarSupported;
    }

    /**
     * @brief Method to set the DismissListener.
     * @param dismissListener : Instance of PopupOnDismiss.
     */
    public void setDismissListener(PopupOnDismiss dismissListener) {
        mOnDismissListener = dismissListener;
    }

    /**
     * @brief Method to get the DismissListener.
     * @return  PopupOnDismiss : Instance of PopupOnDismiss.
     */
    @Override
    public PopupOnDismiss getDismissListener() {
        return mOnDismissListener;
    }

    /**
     * @brief Method used to dismiss all popups.
     */
    @Override
    public void dismissAllPopup() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_DISMISS_ALL_POPUP);
        mSiriusxmPopupModel.dismissAllPopup();
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to register id's of related attributes.
     * @param intentList : List containing intents.
     * @param popupReceiptNumber : Receipt number of current showing popup.
     */
    @Override
    public void registerIntent(List<Intent> intentList, int popupReceiptNumber) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_PRESENTER_REGISTER_INTENT_RECEIPT_NUMBER, popupReceiptNumber);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "REGISTER_INTENT_RECEIPT_NUMBER " + popupReceiptNumber);
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.registerIntent(intentList, popupReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the radioid.
     * @param context : Instance of context.
     * @param status : It represent the popup type is in app or out of app.
     * @param popupReceiptNumber : Variable to store popup receipt number.
     */
    @Override
    public String getRadioId(Context context, boolean status, int popupReceiptNumber) {
        return mSiriusxmPopupModel.getRadioId(context, status, popupReceiptNumber);
    }

    /**
     * @brief Method used to set message event feed back.
     * @param notificationAction : Variable to store notification action.
     * @param queueId : Variable to store the queue id.
     */
    @Override
    public void setUserMessageEventFeedback(int notificationAction, int popupReceiptNumber, int queueId) {
        if (mSiriusxmPopupModel != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                    "Presenter setUserMessageEventFeedback receipt number=" + popupReceiptNumber);
            mSiriusxmPopupModel.setUserMessageEventFeedback(notificationAction, popupReceiptNumber, queueId);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    " Presenter setUserMessageEventFeedbackWithGuId : mSiriusxmPopupModel is null ");
        }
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
        if (mSiriusxmPopupModel != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_POPUP_DISMISS_POPUP_RECEIPT_NUMBER,
                    "Presenter > FeedbackWithGuId receipt number=" + popupReceiptNumber);
            mSiriusxmPopupModel.setUserMessageEventFeedbackWithGuId(notificationAction,
                    popupReceiptNumber, guId);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Presenter setUserMessageEventFeedbackWithGuId : mSiriusxmPopupModel is null ");
        }
    }

    /**
     * @brief Method to call setCurrentMessageEventVisible Api after displaying the popup.
     * @param queueId : Variable to store the queue id.
     * @return int : Status of setCurrentMessageEventVisible Api call.
     */
    @Override
    public int setCurrentMessageEventVisible(int queueId) {
        int status = MediaConstants.ITEM_INVALID;
        if (mSiriusxmPopupModel != null) {
            status = mSiriusxmPopupModel.setCurrentMessageEventVisible(queueId);
        }
        return status;
    }

    /**
     * @brief Method to set the siriusxm manage notification coaching popup status.
     * @param status : Value to be set when pop up is visible or not.
     */
    @Override
    public void setManageNotificationPopupStatus(boolean status) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.setManageNotificationPopupStatus(status);
        }
    }

    /**
     * @brief  Method for get Active Phone.
     * @return String : Device Address.
     */
    @Override
    public String getActivePhone() {
        String deviceId = "";
        if (mSiriusxmPopupModel != null) {
            deviceId = mSiriusxmPopupModel.getActivePhone();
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
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.dial(number, deviceId);
        }
    }

    /**
     * @brief Method to set siriusxm up sell popup status.
     * @param status : Status of siriusxm up sell popup.
     */
    @Override
    public void setUpsellPopupStatus(boolean status) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.setUpsellPopupStatus(status);
        }
    }

    /**
     * @brief Method to set siriusxm subscription popup status.
     * @param status : Status of siriusxm subscription popup.
     */
    @Override
    public void setSubscriptionPopupStatus(boolean status) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.setSubscriptionPopupStatus(status);
        }
    }

    /**
     * @brief Method to set active sxm popup receipt number.
     * @param activePopupReceiptNumber : Receipt number.
     */
    @Override
    public void setActivePopupReceiptNumber(int activePopupReceiptNumber) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.setActivePopupReceiptNumber(activePopupReceiptNumber);
        }
    }

    /**
     * @brief This method returns the call is active or not.
     * @return boolean : call active or not (True/ false).
     */
    @Override
    public boolean isActiveCallAvailable() {
        return mSiriusxmPopupModel.isActiveCallAvailable();
    }

    /**
     * @brief Method to set siriusxm no data popup status.
     * @param status : Status of siriusxm no data modal popup.
     */
    @Override
    public void setNoDataModalStatus(boolean status) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.setNoDataModalStatus(status);
        }
    }

    /**
     * @brief  Method to get siriusxm no data popup status.
     * @return boolean : Status of siriusxm no data popup.
     */
    @Override
    public boolean getNoDataModalStatus() {
        boolean status = false;
        if (mSiriusxmPopupModel != null) {
            status = mSiriusxmPopupModel.getNoDataModalStatus();
        }
        return status;
    }

    /**
     * @brief Method to set siriusxm block explicit popup status.
     * @param status : Status of siriusxm block explicit popup.
     */
    public void setBlockExplicitPopupStatus(boolean status) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.setBlockExplicitPopupStatus(status);
        }
    }

    /**
     * @brief Method to switch to sxm settings from vehicle preset.
     * @param receiptNumber : Pop up receipt number.
     * @param context : Instance of Context.
     */
    @Override
    public void switchToSettingsFromPreset(int receiptNumber, Context context) {
        TraceLog.entryLog();
        switchToSettingsFromPreset(receiptNumber, context, false);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to switch to sxm settings from vehicle preset.
     * @param receiptNumber : Pop up receipt number.
     * @param mIsPopupFromWidget : Pop up from widget or not.
     * @param context : Instance of Context.
     */
    public void switchToSettingsFromPreset(int receiptNumber, Context context, boolean mIsPopupFromWidget) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "mIsPopupFromWidget " + mIsPopupFromWidget);
        if (mSiriusxmPopupModel != null) {
            if (!sxmPopupApplicationType() || mIsPopupFromWidget) {
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "Application is widget");
                if (mBlockExplicitModelCloseClickListener != null) {
                    mBlockExplicitModelCloseClickListener.onBlockExplicitModelSettingsCall();
                    ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()
                            .setFindLowestHighlightIndexStatus(true);
                    TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "onBlockExplicitModelSettingsCall called");
                }
            } else {
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                        "Application is Media, switchToSettingsFromPreset called");
                mSiriusxmPopupModel.switchToSettingsFromPreset(receiptNumber, context);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "switchToSettingsFromPreset : mSiriusxmPopupModel is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to show update popup.
     * @param popupReceiptNumber : Type of popup.
     * @param updateInfo : Instance of ExtPopupReqInfo.
     * @return int : Status of current GameScheduledModelCloseClickListenerpup.
     */
    @Override
    public boolean updatePopup(int popupReceiptNumber, ExtPopupUpdateInfo updateInfo) {
        boolean status = false;
        if (mSiriusxmPopupModel != null) {
            status = mSiriusxmPopupModel.updatePopup(popupReceiptNumber, updateInfo);
        }
        return status;
    }

    /**
     * @brief This method is used to remove inbox messages.
     * @param guid : Variable to store the guid.
     */
    @Override
    public void removeInboxMessage(String guid) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.removeInboxMessage(guid);
        }
    }

    /**
     * @brief Method used to unregister receiver.
     * @param blockExplicitModelCloseClickListener : variable to hold instance of  BlockExplicitModelCloseClickListener
     */
    @Override
    public void setBlockExplicitModelCloseClickListener(BlockExplicitModelCloseClickListener
                                                                blockExplicitModelCloseClickListener) {
        mBlockExplicitModelCloseClickListener = blockExplicitModelCloseClickListener;
    }

    /**
     * This interface is for notifying the the BlockExplicit Model Close Click.
     */
    public interface BlockExplicitModelCloseClickListener {

        /**
         * @brief Method to notify close event to parent activity.
         * @param shouldNavigateToWidget : boolean value to identify should navigate to widget or not.
         */
        void onBlockExplicitModelClose(boolean shouldNavigateToWidget);

        /**
         * @brief Method to navigate to siriusxm settings screen.
         */
        void onBlockExplicitModelSettingsCall();
    }

    /**
     * @brief Method used to unregister receiver.
     * @param gameScheduledModelCloseClickListener : variable to hold instance of  GameScheduledModelCloseClickListener
     */
    @Override
    public void setGameScheduledModelCloseClickListener(GameScheduledModelCloseClickListener
                                                                gameScheduledModelCloseClickListener) {
        mGameScheduledModelCloseClickListener = gameScheduledModelCloseClickListener;
    }

    /**
     * This interface is for notifying the the GameScheduledModel Model Close Click.
     */
    public interface GameScheduledModelCloseClickListener {

        /**
         * @brief Method to notify close event to parent activity.
         */
        void onGameScheduledModelClose();
    }

    /**
     * @brief  Method to get current source.
     * @return int : CurrentSource.
     */
    @Override
    public int getCurrentSource() {
        int currentSource = Constants.SourceType.NONE;
        if (mSiriusxmPopupModel != null) {
            currentSource = mSiriusxmPopupModel.getCurrentSource();
        }
        return currentSource;
    }

    /**
     * @brief Method to switch source to Sxm.
     */
    @Override
    public void switchSourceToSxm() {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.switchSourceToSxm();
        }
    }

    /**
     * @brief This method is used to handle ivsm audio play complete event.
     */
    @Override
    public void onNotifyIvsmAudioPlayCompleteEvent() {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.onNotifyIvsmAudioPlayCompleteEvent();
        }
    }

    /**
     * @brief Method to notify Game scheduled model is auto dismissed or not.
     */
    @Override
    public void autoDismiss() {
        TraceLog.entryLog();
        if (!sxmPopupApplicationType() && mGameScheduledModelCloseClickListener != null) {
            mGameScheduledModelCloseClickListener.onGameScheduledModelClose();
        } else {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG,
                    "game scheduled Application is not widget");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL,
                    "PopupPresenterimpl :game scheduled Application is not widget");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief :Method to increment counter.
     */
    @Override
    public void incrementCounter() {
        mSiriusxmPopupModel.incrementCounter();
    }

    /**
     * @brief Method to get the counter.
     * @return int : Counter length.
     */
    @Override
    public int getCounter() {
        return mSiriusxmPopupModel.getCounter();
    }

    /**
     * @brief :Method to set popup visible status.
     * @param popupVisibility : Set the driver distraction popup visibility.
     */
    @Override
    public void setDistractionPopupVisibleStatus(boolean popupVisibility) {
        if (mSiriusxmPopupModel != null) {
            mSiriusxmPopupModel.setDistractionPopupVisibleStatus(popupVisibility);
        }
    }

    /**
     * @brief :Method to set popup visible status.
     * @return boolean : popup visibility status.
     */
    @Override
    public boolean getDistractionPopupVisibleStatus() {
        return mSiriusxmPopupModel.getDistractionPopupVisibleStatus();
    }
}