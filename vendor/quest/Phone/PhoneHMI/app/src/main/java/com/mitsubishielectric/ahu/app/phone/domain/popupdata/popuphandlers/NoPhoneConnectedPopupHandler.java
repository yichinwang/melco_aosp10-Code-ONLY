/**
 * @file      NoPhoneConnectedPopupHandler.java
 * @brief     Popup Handler class for showing No phone connected popup.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Abins Shaji
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.HistoricalData;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for No phone connected popup.
 */
public class NoPhoneConnectedPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IDriverDistractionView {

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";

    /**
     * String constant to hold button action Cancel.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.phone.cancel";

    /**
     * String constant to hold button action close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * variable to store ReceiptNumber.
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, NoPhoneConnectedPopupHandler> sReceiptInstanceMap = new
            HashMap<>();

    /**
     * Variable to store call type.
     */
    private static int sCallType;

    /**
     * Variable to store Device address.
     */
    private static String sDeviceId;

    /**
     * Driver distraction presenter instance,
     */
    private final IDriverDistractionPresenter mDriverDistractionPresenter;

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
     * Driver distraction presenter instance,
     */
    private final IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Intent corresponding to popup click event YES
     */
    private Intent mIntentYes;

    /**
     * Intent corresponding to popup click event CANCEL
     */
    private Intent mIntentCancel;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * @brief Constructor of NoPhoneConnectedPopupHandler.
     * @param context : Instance of Context.
     */
    public NoPhoneConnectedPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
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
        if (mContext != null) {
            mDriverDistractionPresenter.addDdStateChangeListener(this::onDdStateChanged);

            RemoteViews views;
            int[] buttonIds;

            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");

                views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup_with_one_message);
                views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);

                mIntentYes = setRemoteViewButton(
                        PhoneHmiConstants.ResetToDefFavorite.YES_TEXT, R.id.button_one, ACTION_YES, views);
                mIntentCancel = setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CANCEL_TEXT,
                        R.id.button_two, ACTION_CANCEL, views);
                mIntentClose = setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CLOSE_TEXT,
                        R.id.image_view_icon_close, ACTION_CLOSE, views);
                buttonIds = new  int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};

            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
                views = new RemoteViews(mContext.getPackageName(), R.layout.popup_two_button_without_title);
                if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || PhoneUtilities.getScreenSize(mContext)
                        == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    views.setInt(R.id.driver_line_without_title, "setBackgroundResource",
                            PhoneHmiConstants.INITIAL_VALUE);
                }
                mIntentYes = setRemoteViewButton(
                        PhoneHmiConstants.ResetToDefFavorite.YES_TEXT, R.id.btn_yes, ACTION_YES, views);
                mIntentCancel = setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite
                                .CANCEL_TEXT, R.id.btn_cancel, ACTION_CANCEL, views);
                mIntentClose = setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CLOSE_TEXT,
                        R.id.relative_layout_close, ACTION_CLOSE, views);
                buttonIds = new int[]{R.id.btn_yes, R.id.btn_cancel, R.id.relative_layout_close};

            }

            setRemoteViewText(views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.DisableComPopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.DisableComPopup.LIST_SIZE_ZERO).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);


            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.NO_PHONE_CONNECTED_POPUP, true));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.NPCPH_SP_MPOPUP_PRSNTR_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_RECEIPT_NO, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
            //CACDF-38286 - [(Phone) (8.4)] Screen Alignment is wrong for popup PU0065
            if (bundle != null && bundle.containsKey(PhoneHmiConstants.KEY_POPUP_TYPE)) {
                HistoricalData.setHistoricalDataMap(bundle.getString(PhoneHmiConstants.KEY_POPUP_TYPE),
                        true);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "Show status of No Phone connected screen is set us true.");
                sLogUtility.info(PhoneHmiLogIds.NO_PHONE_CONNECTED_FRAGMENT_ON_RESUME_SHOW_STATUS_SCREEN_IS_SET_TRUE);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.NPCPH_SP_MCONTEXT_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {

            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of 10.1P");

                remoteViews.setTextViewText(R.id.text_view_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.NoPhoneConnectedScreen.NO_PHONE_CONNECTED_TEXT));
                remoteViews.setTextViewText(R.id.text_view_message1, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.NoPhoneConnectedScreen.NO_PAIRED_PHONE_REQUEST_TEXT));
                remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.YES));
                remoteViews.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.CANCEL));

            } else {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of other variants");

                remoteViews.setTextViewText(R.id.tv_title, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.NoPhoneConnectedScreen.NO_PHONE_CONNECTED_TEXT));
                remoteViews.setTextViewText(R.id.tv_message, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.NoPhoneConnectedScreen.NO_PAIRED_PHONE_REQUEST_TEXT));
                remoteViews.setTextViewText(R.id.btn_yes, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.YES));
                remoteViews.setTextViewText(R.id.btn_cancel, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.ResetToDefFavorite.CANCEL));
            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.NPCPH_SRVT_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map of NoPhoneConnectedPopup handler.
     * @return Map : returns a map of receipts and NoPhoneConnectedPopupHandler
     */
    public static HashMap<Integer, NoPhoneConnectedPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @breif Method to set remote view button
     * @param name : Button name.
     * @param resId : Button resource id.
     * @param action : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     * @return Intent : Returns the intent.
     */
    private Intent setRemoteViewButton(String name, int resId, String action, RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext.getApplicationContext(), NoPhoneConnectedPopupHandler
                .NoPhoneConnectedPopupHandlerReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param position : position
     * @param receiptNumber : receipt number
     * @param resourceId : resource id
     * @return PopupListItemViewInfo : return PopupListItemViewInfo
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "position = [" + position + "], sReceiptNumber = ["
                + receiptNumber + "], resourceId = [" + resourceId + "]");
        sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_LISTVIEW_GETVIEW,
                new Integer[]{position, receiptNumber, resourceId},
                "position = [" + position + "], sReceiptNumber = ["
                        + receiptNumber + "], resourceId = [" + resourceId + "]");
        TraceLog.exitLog();
        return null;
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param i : position of seekbar
     * @param i1 : seekbar first position
     * @param i2 : seekbar second position
     */
    @Override
    public void onSeekBarProgressChanged(int i, int i1, int i2) {
       // Do nothing
    }

    /**
     * @brief Override method of ExtPopupNotificationListener
     * @param displayStatus : display status
     * @param extInfo : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber},
                "displayStatus = [" + displayStatus + "], extInfo = ["
                        + extInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            mDeviceDetailsPresenter.setNoPhoneConnectedStatus(true);
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.NO_PHONE_CONNECTED_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            //CACDF-48112 - No Phone Connected is displayed after cold boot.
            // This map is used to check whether popup is showing or not.if popup is not shown,
            // then map will be empty.
            sReceiptInstanceMap.remove(receiptNumber);
            mDeviceDetailsPresenter.setNoPhoneConnectedStatus(false);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.NO_PHONE_CONNECTED_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptCancelMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(
                    PhoneHmiConstants.PhonePopupIds.NO_PHONE_CONNECTED_POPUP, receiptNumber);
            mDeviceDetailsPresenter.setSwcEventStatus(false);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Invalid display status");
            sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_INVALID_ID, displayStatus, "Invalid display status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                cancelPopup();
            }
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
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHMI_NO_PHONE_CONNECTED_COMPLETE_ID, receipt);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NoPhoneConnected onPopupShowComplete  = "
                + receipt);
        //CACDF-48112 - No Phone Connected is displayed after cold boot.
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel popup.
     */
    public static void cancelPopup() {
        TraceLog.entryLog();
        if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
            if (PopupManager.getInstance() != null) {
                try {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = [" + sReceiptNumber + "]");
                    sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_CANCEL_POPUP, sReceiptNumber,
                            "cancelling popup = [" + sReceiptNumber + "]");
                    boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
                    sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_CANCEL_RETURN, cancelReturn,
                            "cancel() return value = [" + cancelReturn + "]");
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog("cancelPopup:RemoteException", exception);
                    sLogUtility.warn(PhoneHmiLogIds.RESET_POPUP_EXCEPTION, exception.getMessage(),
                            " " + exception);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                sLogUtility.warn(PhoneHmiLogIds.NPCPH_CP_POPUP_MNGR_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_INVALID_RECEIPT, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : Driver Distraction state. The value may be zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PH_NPCPH_DD_STATS, new Integer[]{judgementType, state});
        if (judgementType == PhoneConstants.JudgmentType.TYPE_4
                && state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            cancelPopup();
            //Show driver distraction popup only if event is trigerred from SWC key(Phone/Pickup/VR)
            if (mDeviceDetailsPresenter.getSwcEventStatus()) {
                DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
                handler.showPopup(null);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PU0065 onDdStateChanged No SWC key event");
                sLogUtility.info(PhoneHmiLogIds.NO_PHONE_POPUP_DD_STATE_CHANGE);
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link NoPhoneConnectedPopupHandler}
     */
    private void setReceiptNumber(int receipt, NoPhoneConnectedPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sLogUtility.info(PhoneHmiLogIds.NO_PH_CNCTD_POPUP_RECEIPT_NO, receipt,
                "receipt = [" + receipt + "], popupHandler = [" + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Reset to default Popup.
     */
    public static class NoPhoneConnectedPopupHandlerReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_CANCEL:
                    case ACTION_CLOSE:
                        cancelPopup();
                        break;
                    case ACTION_YES:
                        handleClickYes(context);
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.RESET_POPUP_ON_RECEIVE_INVALID, action,
                                "Invalid action : " + action);
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked yes
         * @param context : Context of the using class.
         */
        private void handleClickYes(Context context) {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                // CACDF-38681 - "Would you like to pair a Phone?" popup is not displayed.
                // For 8.4 and 10.1; if user presses "yes", device list should be loaded.
                if (PhoneUtilities
                        .isEightPointFourOrTenPointOneVariant(context.getApplicationContext())) {
                    PhoneFragmentPresenter.getInstance().showDeviceManager();
                }
                IDeviceDetailsPresenter deviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
                deviceDetailsPresenter.startDiscoveryMode();
                cancelPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.warn(PhoneHmiLogIds.RESET_POPUP_RECEIPT_INVALID, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}