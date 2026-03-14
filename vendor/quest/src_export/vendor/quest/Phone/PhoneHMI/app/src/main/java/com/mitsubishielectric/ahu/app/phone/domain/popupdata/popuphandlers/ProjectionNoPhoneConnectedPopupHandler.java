/**
 * @file      ProjectionNoPhoneConnectedPopupHandler.java
 * @brief     Popup Handler class for showing popup when No projection
 *            devices are connected during VR short/long press.
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Fathimath Adila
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
 * @brief Popup Handler class for PU0540 popup.
 */
public class ProjectionNoPhoneConnectedPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener, IDriverDistractionView {

    /**
     * String constant to hold button action Device Manager.
     */
    private static final String ACTION_DEVICE_MANAGER = "com.mitsubishielectric.ahu.app.phone.device_manager";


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
    private static HashMap<Integer, ProjectionNoPhoneConnectedPopupHandler> sReceiptInstanceMap = new
            HashMap<>();

    /**
     * Device Details presenter instance,
     */
    private final IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Driver distraction presenter instance,
     */
    private final IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * @brief Constructor of ProjectionNoPhoneConnectedPopupHandler.
     * @param context : Instance of Context.
     */
    public ProjectionNoPhoneConnectedPopupHandler(Context context) {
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
        sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_SHOE_POPUP);
        if (mContext != null) {
            mDriverDistractionPresenter.addDdStateChangeListener(this::onDdStateChanged);
            RemoteViews views;
            views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || PhoneUtilities.getScreenSize(mContext)
                    == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                views.setInt(R.id.driver_line, "setBackgroundResource", PhoneHmiConstants.INITIAL_VALUE);
            }
            views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
            setRemoteViewButton(
                    PhoneHmiConstants.Phonebook.OK_TEXT, R.id.button_one, ACTION_DEVICE_MANAGER, views);
            setRemoteViewButton(PhoneHmiConstants.Phonebook.CLOSE_TEXT,
                    R.id.image_view_icon_close, ACTION_CLOSE, views);
            if (PhoneUtilities.getScreenSize(mContext) == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                //for screensize 10.1p remove back button
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is 10.1P");
                views.setViewVisibility(R.id.image_view_icon_back, View.INVISIBLE);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Screensize is not 10.1P");
            }
            setRemoteViewText(views);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.VrNoPhonePopup.PRIORITY).setRemovalType(PopupConstants
                    .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.VrNoPhonePopup.POPUP_DISPLAY_TIME).setContent(views)
                    .setUserOperation(true).setCanceledOnTouchOutside(true);
            reqInfo.setOperationEnabled(true);
            int[] buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabledParts(buttonIds);
            if (mPopupPresenter != null) {
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.VR_NO_PHONE_CONNECTED_POPUP, true));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.VNPC_POPUP_HANDLER_SHOW_POPUP_PRESENTER_IS_NULL);
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_RECEIPT_NO, sReceiptNumber);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.VNPC_POPUP_HANDLER_SHOW_POPUP_CONTEXT_IS_NULL);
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

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "SetText of All variants");
            sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_SET_TEXT_FOR_ALL_VARIANTS);
            remoteViews.setTextViewText(R.id.text_view_message, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.VrDeviceUnAvailable.VR_NO_PHONE_CONNECTED_TXT));
            remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DEVICE_MANAGER_SETTING_TEXT));

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.VNPC_POPUP_HANDLER_REMOTE_VIEW_TEXT_REMOTE_VIEWS_IS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map of NoPhoneConnectedPopup handler.
     * @return Map : returns a map of receipts and NoPhoneConnectedPopupHandler
     */
    public static HashMap<Integer, ProjectionNoPhoneConnectedPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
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
        sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_REMOTE_VIEW_BUTTON,
                "name" + name + "resId" + resId + "action" + action);
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        if (mContext != null) {
            onClickIntent.setClass(mContext.getApplicationContext(), ProjectionNoPhoneConnectedPopupHandler
                    .ProjectionNoPhoneConnectedPopupHandlerReceiver.class);
            onClickIntent.setAction(action);
            onClickIntent.putExtra(name, resId);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext, mPendingIntentReqId,
                    onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mPendingIntentReqId++;
            remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        } else {
            sLogUtility.info(PhoneHmiLogIds.VNPC_POPUP_REMOTE_VIEW_BUTTON_CONTEXT_NULL);
        }
        TraceLog.exitLog();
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
        sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_LISTVIEW_GETVIEW,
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
        sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.VR_NO_PHONE_CONNECTED_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            sReceiptInstanceMap.remove(receiptNumber);
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.VR_NO_PHONE_CONNECTED_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;
            sReceiptCancelMap.remove(receiptNumber);
            mPopupPresenter.clearPairingPopupId(
                    PhoneHmiConstants.PhonePopupIds.VR_NO_PHONE_CONNECTED_POPUP, receiptNumber);
            mDeviceDetailsPresenter.setSwcEventStatus(false);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneConstants.TAG, "Invalid display status");
            sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_INVALID_ID,
                    displayStatus, "Invalid display status");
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
        sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_COMPLETE_ID, receipt);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "NoPhoneConnected onPopupShowComplete  = "
                + receipt);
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
                    sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_CANCEL_POPUP, sReceiptNumber,
                            "cancelling popup = [" + sReceiptNumber + "]");
                    boolean cancelReturn = PopupManager.getInstance().cancel(sReceiptNumber, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = [" + cancelReturn + "]");
                    sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_CANCEL_RETURN, cancelReturn,
                            "cancel() return value = [" + cancelReturn + "]");
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog("cancelPopup:RemoteException", exception);
                    sLogUtility.warn(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_EXCEPTION, exception.getMessage(),
                            " " + exception);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                sLogUtility.warn(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_MANAGER_IS_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_INVALID_RECEIPT, sReceiptNumber,
                    "sReceiptNumber = " + sReceiptNumber);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 4
     * @param state : Driver Distraction state. The value may be zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PHN_HMI_DISMISS_PU540_WHEN_DD_ACTIVE, new Integer[]{judgementType, state});
        if (judgementType == PhoneConstants.JudgmentType.TYPE_4
                && state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            cancelPopup();
            //Show driver distraction popup only if event is trigerred from SWC key(Phone/Pickup/VR)
            if (mDeviceDetailsPresenter.getSwcEventStatus()) {
                DriverDistractionLockPopupHandler handler = new DriverDistractionLockPopupHandler(mContext);
                handler.showPopup(null);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "PU540 onDdStateChanged No SWC key event");
                sLogUtility.info(PhoneHmiLogIds.PROJECTION_NO_PHONE_POPUP_DD_STATE_CHANGE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief BroadcastReceiver class for Reset to default Popup.
     */
    public static class ProjectionNoPhoneConnectedPopupHandlerReceiver extends BroadcastReceiver {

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
                sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_ON_RECEIVE, intent.getAction(),
                        "intent.action = " + intent.getAction());
                String action = intent.getAction();
                switch (action) {
                    case ACTION_CLOSE:
                        cancelPopup();
                        break;
                    case ACTION_DEVICE_MANAGER:
                        handleClickDeviceManager();
                        break;
                    default:
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action : " + action);
                        sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_ON_RECEIVE_INVALID, action,
                                "Invalid action : " + action);
                        break;
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Invoked when popup is clicked yes
         */
        private void handleClickDeviceManager() {
            TraceLog.entryLog();
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                sLogUtility.info(PhoneHmiLogIds.VR_NO_PHONE_CONNECTED_POPUP_SHOW_DEVICE_MANAGER);
                PhoneFragmentPresenter.getInstance().showDeviceManager();
                cancelPopup();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
                sLogUtility.warn(PhoneHmiLogIds.VR_NO_PHONE_IS_CONNECTED_POPUP_INVALID_ID, sReceiptNumber,
                        "sReceiptNumber = " + sReceiptNumber);
            }
            TraceLog.exitLog();
        }
    }
}