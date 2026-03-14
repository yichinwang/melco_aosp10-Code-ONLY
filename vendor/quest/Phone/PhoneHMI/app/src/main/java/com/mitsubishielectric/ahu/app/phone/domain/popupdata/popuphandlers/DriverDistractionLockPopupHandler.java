/**
 * @file      DriverDistractionLockPopupHandler.java
 * @brief     Handler class to show popup on driver distraction Lockout.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praseeda T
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

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.view.IDriverDistractionView;
import com.mitsubishielectric.ahu.app.phone.presentation.view.ISearchFragmentView;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Handler class to show popup on driver distraction Lockout.
 */
public class DriverDistractionLockPopupHandler extends PopupBaseHandler implements PopupHandlerListener,
        ExtPopupNotificationListener, IDriverDistractionView {

    /**
     * Popup ReceiptNumber
     */
    private static int sReceiptNumber = PhoneHmiConstants.INVALID_RECEIPT;

    /**
     * Integer value to denote receipt number.
     */
    private static List<Integer> sValidReceiptNumber = new ArrayList<>();

    /**
     * Instance of PopupManager.
     */
    private static PopupManager sPopupManager;

    /**
     * Instance of SearchFragmentView
     */
    private static ISearchFragmentView sSearchDismissListener;

    /**
     * Represents source DDL popup source
     */
    private static String sSource;

    /**
     * Variable for restriction source
     */
    private static boolean sIsRestricted = true;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Instance of IDriverDistractionPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * @brief Constructor of DriverDistractionLockPopupHandler.
     * @param context : Instance of Context.
     * @param source : called from
     *
     */
    public DriverDistractionLockPopupHandler(Context context, String source, ISearchFragmentView listener) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        sPopupManager = PopupManager.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        sSource = source;
        sSearchDismissListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Constructor of DriverDistractionLockPopupHandler.
     * @param context : Instance of Context.
     */
    public DriverDistractionLockPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        this.mContext = context;
        sPopupManager = PopupManager.getInstance();
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        sSource = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(Bundle bundle) {
        RemoteViews views;
        String displayMessage = PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants
                        .DdWarningMessage.COMMON_WARNING);
        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        int[] buttonIds;
        if (sPopupManager != null) {
            //Button close
            Intent closeIntent = sPopupManager.createIntent();
            closeIntent.setClass(mContext, DdlPopupReceiver.class);
            closeIntent.setAction(PhoneHmiConstants.ACTION_DDL_BUTTON_CLICK_CLOSE);
            //Button ok
            Intent okIntent = sPopupManager.createIntent();
            okIntent.setClass(mContext, DdlPopupReceiver.class);
            okIntent.setAction(PhoneHmiConstants.ACTION_DDL_BUTTON_CLICK_OK);
            final PendingIntent onClickPendingIntentClose = PendingIntent
                    .getBroadcast(mContext, mPendingIntentReqId,
                            closeIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mPendingIntentReqId++;
            final PendingIntent onClickPendingIntentOk = PendingIntent
                    .getBroadcast(mContext, mPendingIntentReqId,
                            okIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            mPendingIntentReqId++;
            mDriverDistractionPresenter.addDdStateChangeListener(this);
            if (mContext != null) {
                views = new RemoteViews(mContext.getPackageName(),
                        R.layout.one_button_popup);
                int screenSize = PhoneUtilities.getScreenSize(mContext);
                if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                    views.setInt(R.id.driver_line, "setBackgroundResource", PhoneHmiConstants.INITIAL_VALUE);
                }
                views.setTextViewText(R.id.text_view_message, displayMessage);
                views.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.DdWarningMessage.DD_BUTTON_OK));

                if (mPopupPresenter != null) {

                    views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntentOk);
                    views.setOnClickPendingIntent(R.id.image_view_icon_close,
                            onClickPendingIntentClose);
                    buttonIds = new int[]{R.id.button_one, R.id.image_view_icon_close};
                    reqInfo.setOperationEnabled(true);
                    reqInfo.setOperationEnabledParts(buttonIds);

                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "Null mPopupPresenter");
                }

                //Fix for the issue CACDF-43020 - Timeout added for Driver Distraction popup
                //Removed timeout for GEN3
                reqInfo.setShowPriority(PhoneHmiConstants.PAIRING_POPUP_PRIORITY)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setContent(views).setUserOperation(true).setCanceledOnTouchOutside(true)
                        .setDisplayTime(PhoneHmiConstants.POPUP_DISPLAY_TIME_DEFAULT);
                mDriverDistractionPresenter.setDdPopupDisplayStatus(true);
                sReceiptNumber = mPopupPresenter.showPopup(new PopupObject(reqInfo,
                        this, this,
                        PhoneHmiConstants.PhonePopupIds.DRIVER_DISTRACTION_LOCK_POPUP, true));
                //Register pending intents for button clicks
                sPopupManager.registerIntent(okIntent, sReceiptNumber);
                sPopupManager.registerIntent(closeIntent, sReceiptNumber);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mContext is null");
                sLogUtility.warn(PhoneHmiLogIds.DDLPOPUP_SHOW_POPUP_CONTEXT_NULL);
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "sPopupManager is null");
            sLogUtility.warn(PhoneHmiLogIds.DDLPOPUP_SHOW_POPUP_POPUP_MANAGER_NULL);
        }
        TraceLog.exitLog();
        return sReceiptNumber;
    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : represents the position.
     */
    private Point setDisplayPosition(int width, int height) {
        return new Point(width, height);
    }

    /**
     * @brief Method for populating each item in the popup listview
     * @param i : position in the listview
     * @param i1 :  receipt number of the popup
     * @param i2 :  resource id
     * @return PopupListItemViewInfo: instance of PopupListItemViewInfo will be returned.
     */
    @Override
    public PopupListItemViewInfo onListViewGetView(int i, int i1, int i2) {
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
        //Do Nothing
    }

    /**
     * @brief Method will be triggered onStateChanged of popup
     * @param displayStatus :  Popup display status
     * @param textInfo :  Text info of the popup
     * @param receiptNumber : receipt number of the popup
     */
    @Override
    public void onStateChanged(int displayStatus, int textInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " displayStatus = [" + displayStatus + "], extInfo = ["
                + textInfo + "], " + "sReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_POPUP_STATE_CHANGE_PARAM,
                new Integer[]{displayStatus, textInfo, receiptNumber});
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW
                || displayStatus == PopupConstants.DISPLAY_STATUS_REMAIN) {
            sValidReceiptNumber.add(receiptNumber);
            sReceiptNumber = receiptNumber;
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.DRIVER_DISTRACTION_LOCK_POPUP, sReceiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.DRIVER_DISTRACTION_LOCK_POPUP, sReceiptNumber);
            sReceiptNumber = PhoneHmiConstants.INVALID_POSITION;
            if (sValidReceiptNumber != null && !sValidReceiptNumber.isEmpty()
                    && sValidReceiptNumber.contains(receiptNumber)) {
                sValidReceiptNumber.remove(Integer.valueOf(receiptNumber));
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onStateChanged receiptNumber removed" + receiptNumber);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "onStateChanged receiptNumber not removed " + receiptNumber);
            }
            sReceiptCancelMap.remove(receiptNumber);
            mDriverDistractionPresenter.setDdPopupDisplayStatus(false);
            mDriverDistractionPresenter.removeDdStateChangeListener(this);
            // CACDF-136920 : Impact area issue handling in which H/K [Back] press works properly after pop up close
            mPopupPresenter.clearPairingPopupId(PhoneHmiConstants.PhonePopupIds.DRIVER_DISTRACTION_LOCK_POPUP,
                    receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
            // CACDF-67883 : To dismiss Search fragment, once DD popup is dismissed automatically.
            sLogUtility.info(PhoneHmiLogIds.DDLPOPUP_STATE_CHANGED_SOURCE,
                    sSource == null ? PhoneHmiConstants.EMPTY_SPACE : sSource);
            if (PhoneHmiConstants.DDL_POPUP_FROM_SEARCH_FRAGMENT.equals(sSource)) {
                if (sIsRestricted && sSearchDismissListener != null) {
                    sSearchDismissListener.dismissPopup();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "stateChanged:sIsRestricted is false & dismisslistener is null");
                    sLogUtility.info(PhoneHmiLogIds.DDLPOPUP_STATE_CHANGED_NOT_FROM_SRCH_FRGMNT_LISTENER_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "stateChanged:Instance not from SearchFragment");
                sLogUtility.info(PhoneHmiLogIds.DDLPOPUP_STATE_CHANGED_NOT_FROM_SRCH_FRGMNT);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneConstants.TAG, "invalid status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                actionCancel();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "not contain in static map");
            sLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_POPUP_STATE_CHANGE_NOT_CONTAIN_STATIC_MAP);
        }
        if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                actionCancel();
            }
        } else {
            TraceLog.log(Log.INFO, PhoneConstants.TAG, "not contain in local map");
            sLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_POPUP_STATE_CHANGE_NOT_CONTAIN_LOCAL_MAP);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        //Do Nothing
    }

    /**
     * @brief Method to perform cancel button click action
     */
    private static void actionCancel() {
        TraceLog.entryLog();
        if (sPopupManager != null) {
            if (sReceiptNumber != PhoneHmiConstants.INVALID_RECEIPT) {
                try {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "actionCancel source:" + sSource);
                    sLogUtility.info(PhoneHmiLogIds.DDLPOPUP_ACTION_CANCEL_SOURCE,
                            sSource == null ? PhoneHmiConstants.EMPTY_SPACE : sSource);
                    if (PhoneHmiConstants.DDL_POPUP_FROM_SEARCH_FRAGMENT.equals(sSource)) {
                        if (sIsRestricted && sSearchDismissListener != null) {
                            sSearchDismissListener.dismissPopup();
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                                    "sIsRestricted is false & dismisslistener is null");
                            sLogUtility.info(PhoneHmiLogIds.DDLPOPUP_INSTANCE_NOT_FROM_SRCH_FRGMNT_LISTENER_NULL);
                        }
                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance not from SearchFragment");
                        sLogUtility.info(PhoneHmiLogIds.DDLPOPUP_INSTANCE_NOT_FROM_SRCH_FRGMNT);
                    }
                    // Cancel popup
                    boolean returnValue = sPopupManager.cancel(sReceiptNumber, true);
                    sLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_CANCEL_RETURN, returnValue);
                    if (!returnValue) {
                        sReceiptCancelMap.put(sReceiptNumber, PhoneHmiConstants.CANCEL_POPUP);
                    }
                    TraceLog.log(PhoneHmiConstants.TAG, "return" + returnValue);
                } catch (RemoteException remoteException) {
                    // Error handling
                    TraceLog.exceptionLog(" Exception in actionCancel ", remoteException);
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "sReceiptNumber = " + sReceiptNumber);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Null Popup Manager");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: "
                    + judgementType + "   JudgementState: " + state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            sIsRestricted = true;
        } else {
            // Do nothing
            sIsRestricted = false;
            actionCancel();
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Receiver class for actions from driver distraction popup
     */
    public static class DdlPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Default constructor.
         */
        public DdlPopupReceiver() {
            //Do nothing
        }

        /**
         * @brief Overridden method to for receiving broadcast.
         * @param context : Instance of Context.
         * @param intent  : Instance of Intent.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();

            if (intent != null && intent.getAction() != null) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " onReceive: " + intent.getAction());
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " onReceive:sReceiptNumber-: " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_ON_RECEIVE, intent.getAction());
                sLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_ON_RECEIVE_RECEIPT_NUM, sReceiptNumber);
                if (sReceiptNumber == PhoneHmiConstants.INVALID_RECEIPT && sValidReceiptNumber != null
                        && !sValidReceiptNumber.isEmpty()) {
                    sReceiptNumber = sValidReceiptNumber.get(PhoneHmiConstants.DEFAULT_INDEX_ZERO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " zero index value added" + sReceiptNumber);
                    sLogUtility.info(PhoneHmiLogIds.DD_ONRECIEVE_ZERO_INDEX_VALUE_ADDED, sReceiptNumber);
                } else {
                    sLogUtility.info(PhoneHmiLogIds.DD_ONRECIEVE_VALID_RECEIPT_NUMBER);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            " DD onReceive valid receipt number");
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        " onReceive:validReceiptNumber-: " + sReceiptNumber);
                sLogUtility.info(PhoneHmiLogIds.DRIVER_DISTRACTION_ON_RECEIVE_UPDATED_RECEIPT_NUM, sReceiptNumber);
                String action = intent.getAction();
                if (PhoneHmiConstants.ACTION_DDL_BUTTON_CLICK_OK.equals(action)
                        || PhoneHmiConstants.ACTION_DDL_BUTTON_CLICK_CLOSE.equals(action)) {
                    actionCancel();
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "onReceive: invalid action");
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Null intent or Action" + intent);
            }
            TraceLog.exitLog();
        }

    }
}
