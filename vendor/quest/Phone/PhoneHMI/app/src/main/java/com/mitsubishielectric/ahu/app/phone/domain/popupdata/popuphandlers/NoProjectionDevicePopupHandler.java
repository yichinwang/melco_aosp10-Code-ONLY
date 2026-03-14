/**
 * @file      NoProjectionDevicePopupHandler.java
 * @brief     Popup Handler class for NoProjectionDevicePopupHandler PU1274
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sameer A
 */

package com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.widget.RemoteViews;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.R;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;

import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;

import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;

import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @brief Popup Handler class for NoProjectionDevicePopupHandler PU1274
 */
public class NoProjectionDevicePopupHandler extends PopupBaseHandler
        implements ExtPopupNotificationListener, PopupHandlerListener {

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, NoProjectionDevicePopupHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * String constant to hold button action Yes.
     */
    private static final String ACTION_YES = "com.mitsubishielectric.ahu.app.phone.yes";
    /**
     * String constant to hold button action No.
     */
    private static final String ACTION_CANCEL = "com.mitsubishielectric.ahu.app.phone.cancel";
    /**
     * String constant to hold button action Close.
     */
    private static final String ACTION_CLOSE = "com.mitsubishielectric.ahu.app.phone.close";

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

    /**
     * Hashmap holding receipt number of cancel
     */
    private static HashMap<Integer, String> sReceiptCancelMap = new HashMap<>();

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable to represent the action performed.
     */
    private static String sLaunchAction;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event YES
     */
    private Intent mIntentYes;

    /**
     * Intent corresponding to popup click event NO
     */
    private Intent mIntentCancel;

    /**
     * Intent corresponding to popup click event Close
     */
    private Intent mIntentClose;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;


    /**
     * Constant to denote bundle.
     */
    private Bundle mBundle;

    /**
     * Instance of ScreenResolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public NoProjectionDevicePopupHandler(Context context, String launchAction) {
        super(context);
        TraceLog.entryLog();
        mContext = context.getApplicationContext();
        sLaunchAction = launchAction;
        mScreenResolution = ScreenResolution.getInstance(context);
        sPopupInstance = PopupManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief method to check if popup is showing
     * @return boolean : display status will be returned
     */
    public static boolean isShowing() {
        boolean isPopupShowing = false;
        if (!NoProjectionDevicePopupHandler.getReceiptInstanceMap().isEmpty()) {
            HashMap<Integer, NoProjectionDevicePopupHandler> receiptInstanceMap
                    = NoProjectionDevicePopupHandler.getReceiptInstanceMap();
            Set<Integer> receiptList = receiptInstanceMap.keySet();
            for (Integer receipt : receiptList) {
                if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
                    isPopupShowing = true;
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "no device popup not showing");
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "NoProjectionDevicePopupHandler.sReceiptInstanceMap empty");
            sLogUtility.warn(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_LOG, "instance map is empty");
        }
        sLogUtility.info(PhoneHmiLogIds.NPDPH_IS_SHOWING, isPopupShowing);
        return isPopupShowing;
    }

    /**
     * @brief Overridden method to show popup.
     * @param bundle : Instance of Bundle.
     * @return int : receipt number will be returned.
     */
    @Override
    public int showPopup(@Nullable Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;
        sLogUtility.info(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_LOG, "Show popup");
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        for (Integer receipts : receiptList) {
            dismissPopup(receipts);
        }
        if (mContext != null) {
            RemoteViews views;
            views = new RemoteViews(mContext.getPackageName(), R.layout.two_button_popup);
            setRemoteViewText(views);
            mIntentYes = setRemoteViewButton(
                    PhoneHmiConstants.ResetToDefFavorite.YES_TEXT, R.id.button_one, ACTION_YES, views);
            mIntentCancel = setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CANCEL_TEXT,
                    R.id.button_two, ACTION_CANCEL, views);
            mIntentClose = setRemoteViewButton(PhoneHmiConstants.ResetToDefFavorite.CLOSE_TEXT,
                    R.id.image_view_icon_close, ACTION_CLOSE, views);
            int screenSize = PhoneUtilities.getScreenSize(mContext);
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                views.setInt(R.id.driver_line, PhoneHmiConstants.KEY_SET_BACKGROUND_RESOURCE,
                        PhoneHmiConstants.INITIAL_VALUE);
            }
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.PopupTimeout.SWITCH_NOTIFICATION_POPUP)
                    .setContent(views)
                    .setUserOperation(true)
                    .setMinimumDisplayTime(PhoneHmiConstants.DEFAULT_INDEX_ZERO)
                    .setCanceledOnTouchOutside(true);

            reqInfo.setOperationEnabled(true);
            int[] buttonIds = new int[]{R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            reqInfo.setOperationEnabledParts(buttonIds);

            if (mPopupPresenter != null) {
                receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.NO_PROJECTION_DEVICES_POPUP));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_LOG,
                        "mPopupPresenter is null");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ReceiptNumber = " + receipt);
            sLogUtility.info(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_LOG,
                    "ReceiptNumber = " + receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_LOG,
                    "mContext is null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief Invoked when popup show method is invoked to popup service
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt      : receipt number
     * @param popupHandler : Instance of {@link NoProjectionDevicePopupHandler}
     */
    public void setReceiptNumber(int receipt, NoProjectionDevicePopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");

        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentYes, receipt);
        PopupManager.getInstance().registerIntent(mIntentCancel, receipt);
        PopupManager.getInstance().registerIntent(mIntentClose, receipt);
        TraceLog.exitLog();
    }


    /**
     * @breif Method to set remote view button
     * @param name        : Button name.
     * @param resId       : Button resource id.
     * @param action      : Action to be performed.
     * @param remoteViews : Instance of RemoteViews.
     */
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull
            RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext
                .getApplicationContext(), NoProjectionDevicePopupReceiver.class);
        onClickIntent.setAction(action);
        onClickIntent.putExtra(name, resId);
        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
        mPendingIntentReqId++;
        remoteViews.setOnClickPendingIntent(resId, onClickPendingIntent);
        TraceLog.exitLog();
        return onClickIntent;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            String profileName = PhoneHmiConstants.STRING_EMPTY;
            //Set popup text based on CP/AA icon press
            if (PhoneHmiConstants.ProjectionLaunchAction.AA_APPDRAWER.equals(sLaunchAction)
                || PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT.equals(sLaunchAction)) {
                profileName = PhoneStringConstants.AA_TEXT;
            } else if (PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT.equals(sLaunchAction)) {
                profileName = PhoneStringConstants.CP_TEXT;
            } else {
                //do nothing
            }
            String text = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES);
            String message = String.format(text, profileName);
            String subMessage = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.PHONE_NO_PROJECTION_DEVICES_SUB);
            remoteViews.setTextViewText(R.id.text_view_message1, message);
            remoteViews.setTextViewText(R.id.text_view_message2, subMessage);
            remoteViews.setTextViewText(R.id.button_one, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceUnAvailable.OK));
            remoteViews.setTextViewText(R.id.button_two, PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.AddDeviceScreen.CANCEL));
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.warn(PhoneHmiLogIds.PSNH_SRVT_REMOTE_VIEWS_NULL);
        }
        TraceLog.exitLog();

    }


    /**
     * @brief Method will be triggered onStateChanged of popup
     * @param displayStatus : display status
     * @param extInfo       : information
     * @param receiptNumber : receipt Number
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "displayStatus = [" + displayStatus + "], extInfo = ["
                + extInfo + "], " + "ReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_ON_STATE_CHANGED,
                new Integer[]{displayStatus, extInfo, receiptNumber});
        ConcurrentHashMap<Integer, String> receiptCancelMap =
                mPopupPresenter.getReceiptCancelMapList();
        if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW) {
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.NO_PROJECTION_DEVICES_POPUP, receiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
        } else if (displayStatus == PopupConstants.DISPLAY_STATUS_DISPOSE) {


            PhoneFragmentPresenter.getInstance().clearPopupId(
                    PhoneHmiConstants.PhonePopupIds.NO_PROJECTION_DEVICES_POPUP, receiptNumber);
            sReceiptInstanceMap.remove(receiptNumber);
            sReceiptCancelMap.remove(receiptNumber);
            if (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber)) {
                receiptCancelMap.remove(receiptNumber);
                mPopupPresenter.setReceiptCancelMapList(receiptCancelMap);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneConstants.TAG, "invalid status");
        }
        if (sReceiptCancelMap.containsKey(receiptNumber)
                || (receiptCancelMap != null && receiptCancelMap.containsKey(receiptNumber))) {
            if (displayStatus == PopupConstants.DISPLAY_STATUS_SHOW || displayStatus
                    == PopupConstants.DISPLAY_STATUS_REMAIN) {
                dismissPopup(receiptNumber);
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the bundle data.
     * @return Bundle : Object of bundle data.
     */
    public Bundle getBundle() {
        return mBundle;
    }

    /**
     * @brief BroadcastReceiver class for projection switch notification.
     */
    public static class NoProjectionDevicePopupReceiver extends BroadcastReceiver {

        /**
         * @param context : Context of the using class.
         * @param intent  : Intent received from the broadcast.
         * @brief Overridden method invoked when new broadcast is received.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String actionReceived = intent.getAction();
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "intent action = " + actionReceived);
                sLogUtility.info(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_LOG, "action received " + actionReceived);
                switch (actionReceived) {
                    case ACTION_CANCEL:
                    case ACTION_CLOSE:
                        dismissPopup(receipt);
                        break;

                    case ACTION_YES:
                        invokePhone(context);
                        dismissPopup(receipt);
                        break;

                    default:
                        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled action");
                        break;
                }
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to launch Phone module.
     */
    private static void invokePhone(Context context) {
        TraceLog.entryLog();
        Bundle deviceBundle = new Bundle();
        deviceBundle.putInt(PhoneHmiConstants.BUNDLE_TAB_POSITION,
                PhoneHmiConstants.TAB_ID_DEVICE);
        deviceBundle.putInt(PhoneHmiConstants.KEY_SCREEN_ID,
                PhoneHmiConstants.SCREEN_ID_ADD_DEVICE_PAGE);
        // For identifying whether the device support projection or not,
        // set profileType in deviceBundle based on the launchAction.
        if (PhoneHmiConstants.ProjectionLaunchAction.AA_APPDRAWER.equals(sLaunchAction)
                || PhoneHmiConstants.ProjectionLaunchAction.AA_SHORTCUT.equals(sLaunchAction)) {
            deviceBundle.putInt(PhoneHmiConstants.KEY_PROFILE_TYPE,
                    DeviceConstants.PROFILE_ANDROID_AUTO);
        } else if (PhoneHmiConstants.ProjectionLaunchAction.CP_SHORTCUT.equals(sLaunchAction)) {
            deviceBundle.putInt(PhoneHmiConstants.KEY_PROFILE_TYPE,
                    DeviceConstants.PROFILE_CAR_PLAY);
        } else {
            //Do nothing
        }
        sLogUtility.info(PhoneHmiLogIds.NO_PROJECTION_DEVICES_YES_CLICK);
        //FRCR-1073:Highlight APP menu When projection is active,Pressing OK button of PU1274 popup
        deviceBundle.putString(PhoneHmiConstants.KEY_LAUNCH_ACTION, sLaunchAction);
        PhoneFragmentPresenter.getInstance().highlightAppMenuBarIconForPU1274(context, sLaunchAction);
        launchActivity(context, PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE, deviceBundle);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to launch Phone MainActivity.
     * @param extra : Flag to identify source of intent
     * @param bundle : bundle instance
     */
    public static void launchActivity(Context context, String extra, Bundle bundle) {
        TraceLog.entryLog();

        //create intent to send broadcast
        Intent intent = new Intent();
        intent.setAction(PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        intent.putExtra(extra, bundle);
        createExplicitFromImplicitIntent(context, intent, bundle);

        //Invoke activity
        Intent activityIntent =  context.getPackageManager()
                .getLaunchIntentForPackage(
                        PhoneHmiConstants.TAG_PHONE_INTENT_ACTION);
        if (activityIntent != null) {
            activityIntent.putExtra(PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE, bundle);
            context.startActivity(activityIntent);
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "activityIntent is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to create explicit intent for the given implicit intent.
     * @param context : Context instance
     * @param implicitIntent : implicit intent to be converted
     * @param bundle : Instance of bundle
     */
    public static void createExplicitFromImplicitIntent(Context context, Intent implicitIntent, Bundle bundle) {
        TraceLog.entryLog();
        // Retrieve all Receivers that can match the given intent
        Intent explicitIntent;
        PackageManager pm = context.getPackageManager();
        List<ResolveInfo> resolveInfoList = pm.queryBroadcastReceivers(implicitIntent,
                PhoneHmiConstants.DEFAULT_INDEX_ZERO);

        if (resolveInfoList == null || resolveInfoList.size() != PhoneHmiConstants.CONSTANT_ONE) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No Receivers found");

        } else {
            for (ResolveInfo resolveInfo : resolveInfoList) {
                explicitIntent = new Intent();
                ComponentName componentName = new
                        ComponentName(resolveInfo.activityInfo.applicationInfo.packageName,
                        resolveInfo.activityInfo.name);
                explicitIntent.setComponent(componentName);
                explicitIntent.putExtra(PhoneHmiConstants.EXTRA_NO_PROJECTION_DEVICE, bundle);
                context.sendBroadcast(explicitIntent);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and SwitchProjectionPopupHandler
     */
    public static HashMap<Integer, NoProjectionDevicePopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Method to dismiss popup
     * @param receipt : Receipt number.
     */
    private static void dismissPopup(int receipt) {
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            TraceLog.entryLog();
            try {

                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                        + receipt + "]");
                if (sPopupInstance != null) {
                    boolean cancelReturn = sPopupInstance.cancel(receipt, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = ["
                            + cancelReturn + "]");
                    if (!cancelReturn) {
                        sReceiptCancelMap.put(receipt, PhoneHmiConstants.CANCEL_POPUP);
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Exception ", exception);
                sLogUtility.warn(PhoneHmiLogIds.NO_PROJECTION_DEVICES_POPUP_LOG,
                        "exception" + exception.getMessage(), " " + exception);
            }
            TraceLog.exitLog();
        }
    }
}


