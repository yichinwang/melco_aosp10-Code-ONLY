/**
 * @file      PU0047PopupHandler.java
 * @brief     Popup Handler class for PU0047Popup
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu Mannath
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.graphics.Point;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ICallDetailsView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for PU0047Popup.
 */
public class PU0047PopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, ICallDetailsView {

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_NO = "com.mitsubishielectric.ahu.app.phone.no";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Instance of CallData
     */
    private static CallData sCallData;

    /**
     * Presenter instance of call details
     */
    private static ICallDetailsPresenter sCallDetailsPresenter;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of audio connection status
     */
    private static boolean sAudioConnectStatus;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Instance of ExtPopupNotificationListener
     */
    private ExtPopupNotificationListener mExtPopupNotificationListener;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * @brief Constructor of DisableComNoConnectedPopupHandler.
     * @param context : Instance of Context.
     */
    public PU0047PopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        sCallDetailsPresenter = CallDetailsPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        TraceLog.entryLog();
        if (bundle != null) {
            sCallData = bundle.getParcelable(PhoneConstants.PU0047.KEY_PU0047);
            sAudioConnectStatus = bundle.getBoolean(PhoneConstants.PU0047.AUDIO_CONNECT_STATUS);
            if (mContext != null && sReceiptNumber == PhoneHmiConstants.INVALID_RECEIPT) {
                RemoteViews views = null;
                int[] buttonIds;
                if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
                    setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.YES_TEXT, R.id.button_one,
                            ACTION_YES, views);
                    setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.NO_TEXT,
                            R.id.button_two, ACTION_NO, views);
                    setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.CLOSE_TEXT,
                            R.id.image_view_icon_close, ACTION_CLOSE, views);
                    buttonIds = new int[] {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button_full_screen);

                    setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.YES_TEXT, R.id.btn_yes,
                            ACTION_YES, views);
                    setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.NO_TEXT,
                            R.id.btn_no, ACTION_NO, views);
                    setRemoteViewButton(PhoneHmiConstants.PU0047PopupKey.CLOSE_TEXT,

                            R.id.relative_layout_close, ACTION_CLOSE, views);
                    buttonIds = new int[] {R.id.btn_yes, R.id.btn_no, R.id.relative_layout_close};

                }
                setRemoteViewText(views);
                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(PhoneHmiConstants.PU0047Popup.PRIORITY)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(PhoneHmiConstants.PU0047Popup.DISPLAY_TIME).setContent(views)
                        .setUserOperation(true).setCanceledOnTouchOutside(true);


                reqInfo.setOperationEnabled(true);
                reqInfo.setOperationEnabledParts(buttonIds);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PU0047_POPUP showPopup");
                sLogUtility.info(PhoneHmiLogIds.PU0047_SHOWPOPUP_REQUESTED);
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.PU0047_POPUP));
                sCallDetailsPresenter.addView(this);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PU0047_POPUP mContext is null ");
                sLogUtility.warn(PhoneHmiLogIds.PU0047_MCONTEXT_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PU0047_POPUP bundle is null ");
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "bundle is null ");
            sLogUtility.warn(PhoneHmiLogIds.PU0047PH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : represents the position.
     */
    private Point setDisplayPosition() {
        return new Point(PhoneHmiConstants.POPUP_WIDTH, PhoneHmiConstants.POPUP_HEIGHT);
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(@NonNull RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
            remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PU0047Popup.MESSAGE));
            remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PU0047Popup.YES));
            remoteViews.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PU0047Popup.NO));
        } else {
            remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PU0047Popup.MESSAGE));
            remoteViews.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PU0047Popup.YES));
            remoteViews.setTextViewText(R.id.btn_no, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PU0047Popup.NO));
        }
        TraceLog.exitLog();
    }

    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), PU0047PopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for get view of list
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        //DO nothing
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener for seek bar
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
        //DO nothing
    }

    /**
     * @brief Override method for state changes of popup
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.PU0047_POPUP_ONSTATECHANGED,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        //CACDF-101448 : Fix for audio state handling during PU0047 popup
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW && sCallDetailsPresenter != null
                && sCallData != null
                && sCallDetailsPresenter.getAudioState(sCallData.getDeviceId())
                == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
            sCallDetailsPresenter.disconnectAudio(sCallData.getDeviceId());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "disconnectAudio requested");
            sLogUtility.info(PhoneHmiLogIds.PU0047_ONSTATECHANGED_DISCONNECT_AUDIO_REQUESTED);
        }
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.PU0047_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE && sCallDetailsPresenter != null) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.PU0047_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sCallDetailsPresenter.removeView(this);
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus :" + displayStatus);
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup();
            }
        }
        if (sCallDetailsPresenter != null && sCallData != null) {
            sCallDetailsPresenter.setPU0047PopupReceiptNumber(sReceiptNumber, sCallData.getDeviceId());
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                sReceiptNumber = receiptNumber;
                cancelPopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        //Do nothing
    }

    /**
     * @brief Overridden function called when call status is changed
     * @param callDataList : Contains call data list
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        //Do nothing
    }

    /**
     * @brief Function used to update call duration.
     * @param callId  : Contains the active call Id
     * @param duration : Contains the call duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        //Do nothing
    }

    /**
     * @brief Function used to notify the call audio transfer changes.
     * @param deviceId : Contains the bluetooth device address
     * @param state : Contains the audio transfer status
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sAudioConnectStatus :"
                + sAudioConnectStatus);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "state :"
                + state);
        sLogUtility.info(PhoneHmiLogIds.PU0047_CALL_AUDIO_TRANSFER_AUDIO_CONNECT_STATUS, sAudioConnectStatus);
        sLogUtility.info(PhoneHmiLogIds.PU0047_CALL_AUDIO_TRANSFER_STATE, state);
        if (sCallData != null && sCallData.getDeviceId() != null
                && sCallData.getDeviceId().equals(deviceId)
                && sCallDetailsPresenter != null && state == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
            sCallDetailsPresenter.disconnectAudio(deviceId);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Audio Checking invalid case");
            sLogUtility.info(PhoneHmiLogIds.PU0047_CALL_AUDIO_TRANSFER_NULL_OBJECT_REFERENCE);
        }
        sAudioConnectStatus = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to notify the call mute status changes.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //do nothing.
    }

    /**
     * @brief The function is to remove the view.
     * @param callDataList : View class object to be removed
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        //Do nothing
    }

    /**
     * @brief Overridden function used to close PU0047 Popup
     */
    @Override
    public void closePU0047Popup() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            try {
                boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                        + sReceiptNumber + "]" + "cancel() return value = [" + cancelReturn + "]");
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("cancel exception", exception);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "closePU0047Popup:Invalid receipt number");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Cancels the popup sent from this class
     */
    private static void cancelPopup() {
        TraceLog.entryLog();
        try {
            boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
            sAudioConnectStatus = false;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                    + sReceiptNumber + "]" + "cancel() return value = [" + cancelReturn + "]");
            sLogUtility.info(PhoneHmiLogIds.PU0047_CANCEL_RETURN, cancelReturn);
            if (!cancelReturn) {
                sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
            }
        } catch (RemoteException exception) {
            TraceLog.exceptionLog("cancelPopup:RemoteException", exception);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief PU0047PopupReceiver class for PU0047Popup.
     */
    public static class PU0047PopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent.action = " + intent.getAction());
                sLogUtility.info(PhoneHmiLogIds.PU0047_ON_RECEIVE_ACTION, intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_YES:
                        handleClickYes();
                        break;
                    case ACTION_NO:
                        handleClickNo();
                        break;
                    case ACTION_CLOSE:
                        cancelPopup();
                        break;
                    default:
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.warn(PhoneHmiLogIds.PU0047_ON_RECEIVE_INVALID_ACTION, action);
                        break;
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent is null or get Action is null");
                sLogUtility.warn(PhoneHmiLogIds.PU0047PH_OR_INTENT_OR_GET_ACTION_NULL);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked no
         */
        private void handleClickNo() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                cancelPopup();
                if (sCallDetailsPresenter != null) {
                    int audioState = sCallDetailsPresenter.getAudioState(sCallData.getDeviceId());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "audioState = " + audioState);
                    sLogUtility.warn(PhoneHmiLogIds.PU0047PH_HANDLE_CLICK_NO_AUDIO_STATE, audioState);
                    if (audioState == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                        sCallDetailsPresenter.disconnectAudio(sCallData.getDeviceId());
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "audioState = " + audioState);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sCallDetailsPresenter is null");
                }

            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.warn(PhoneHmiLogIds.PU0047_HANDLE_CLICK_NO_OBJECT_REFERENCE_IS_NULL, "Invalid receipt");
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked yes
         */
        private void handleClickYes() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                if (sCallData != null && sCallDetailsPresenter != null) {
                    sLogUtility.info(PhoneHmiLogIds.PU0047_HANDLE_YES_CONNECT_AUDIO, sCallData.toString());
                    sCallDetailsPresenter.connectAudio(sCallData.getDeviceId());
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sCallData is null or sCallDetailsPresenter is null");
                    sLogUtility.info(PhoneHmiLogIds.PU0047_CALL_DATA_OR_PRESENTER_NULL);
                }
                cancelPopup();
            } else {
                sLogUtility.info(PhoneHmiLogIds.PU0047_INVALID_RECEIPT_NUMBER);
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}
