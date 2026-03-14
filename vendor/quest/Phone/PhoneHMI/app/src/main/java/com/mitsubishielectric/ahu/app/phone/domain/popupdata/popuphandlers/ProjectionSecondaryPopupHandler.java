/**
 * @file        ProjectionSecondaryPopupHandler.java
 * @brief       Class show projection secondary popup when connected phone supports projection.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Vishnu Muraleedharan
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

import com.mitsubishielectric.ahu.app.phone.PhoneMenuBarSupport;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupBaseHandler;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupHandlerListener;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.PopupObject;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ProjectionDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.HashMap;
import java.util.Set;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Class show projection secondary popup when connected phone supports projection.
 */
public class ProjectionSecondaryPopupHandler extends PopupBaseHandler implements ExtPopupNotificationListener,
        PopupHandlerListener {

    /**
     * String constant to hold button action projection.
     */
    private static final String ACTION_PROJECTION = "com.mitsubishielectric.ahu.app.phone.launch_projection";

    /**
     * String constant to hold button action device manager.
     */
    private static final String ACTION_DEVICE_MANAGER = "com.mitsubishielectric.ahu.app.phone.device_manager";

    /**
     * Variable to denote the launch projection click
     */
    private static final String LAUNCH_PROJECTION = "launch_projection";

    /**
     * Variable to denote the device manager click
     */
    private static final String DEVICE_MANAGER = "device_manager";

    /**
     * Constant for source popup position x 8.4
     */
    private static final int POSITION_X_EPF = 0;

    /**
     * Constant for source popup position y 8.4
     */
    private static final int POSITION_Y_EPF = 562;

    /**
     * Constant for source popup position y 10.1
     */
    private static final int POSITION_Y_TPO = 880;

    /**
     * Constant for source popup position x 10.1
     */
    private static final int POSITION_X_TPO = 0;

    /**
     * Hashmap holding receipt number and bundle
     */
    private static HashMap<Integer, ProjectionSecondaryPopupHandler> sReceiptInstanceMap = new HashMap<>();

    /**
     * Represents the popup instance.
     */
    private static PopupManager sPopupInstance;

    /**
     * LogUtility Instance
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable to assign the exit info details.
     */
    private static int sExitInfoValue = PhoneHmiConstants.CONSTANT_ZERO;

    /**
     * Variable to assign the display status details.
     */
    private static int sDisplayStatusValue = PopupConstants.DISPLAY_STATUS_DISPOSE;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * Intent corresponding to popup click event for launch projection.
     */
    private Intent mIntentLaunchProjection;

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Intent corresponding to popup click event for device manager.
     */
    private Intent mIntentDeviceManager;

    /**
     * Instance of Bundle.
     */
    private Bundle mBundle = new Bundle();

    /**
     * @brief Constructor of PopupBaseHandler.
     * @param context : Instance of Context.
     */
    public ProjectionSecondaryPopupHandler(Context context) {
        super(context);
        TraceLog.entryLog();
        mContext = context;
        sPopupInstance = PopupManager.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to cancel popup if already showing.
     */
    public static void cancelPopupIfAlreadyShowing() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                "cancelPopupIfAlreadyShowing triggered");
        sLogUtility.info(PhoneHmiLogIds.PSPH_CANCEL_POPUP_TRIGGERED);
        Set<Integer> receiptList = sReceiptInstanceMap.keySet();
        for (Integer receipt : receiptList) {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "receipt:: ["
                    + receipt + "]");
            if (sPopupInstance != null) {
                boolean cancelReturn = false;
                try {
                    cancelReturn = sPopupInstance.cancel(receipt, true);
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "cancelPopupIfAlreadyShowing cancel value :: " + cancelReturn);
                } catch (RemoteException exception) {
                    TraceLog.exceptionLog("RemoteException", exception);
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "cancelPopup REMOTE_EXCEPTION :: " +  exception.getMessage());
                    sLogUtility.warn(PhoneHmiLogIds.PSPH_EXCEPTION, exception.getMessage());
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = ["
                        + cancelReturn + "]");
                sLogUtility.info(PhoneHmiLogIds.PSPH_POPUP_CANCEL_RETURN, cancelReturn);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
            }
        }
        TraceLog.entryLog();
    }

    /**
     * @brief Method used to show the popup.
     * @param bundle : Instance of {@link Bundle}
     * @return int  : receipt number.
     */
    @Override
    public int showPopup(@NonNull Bundle bundle) {
        TraceLog.entryLog();
        mBundle = bundle;
        int receipt = PhoneHmiConstants.INVALID_RECEIPT;

        if (mContext != null) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout
                    .secondary_popup_small);

            setRemoteViewText(views, bundle);
            setRemoteImageBackground(views, bundle);
            mIntentDeviceManager = setRemoteViewButton(DEVICE_MANAGER,
                    R.id.source_popup_linear_layout_two, ACTION_DEVICE_MANAGER, views);
            mIntentLaunchProjection =  setRemoteViewButton(LAUNCH_PROJECTION,
                    R.id.source_popup_linear_layout_one, ACTION_PROJECTION, views);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(PhoneHmiConstants.POPUP_CATEGORY_TWO_PRIORITY)
                    .setRemovalType(PopupConstants
                            .REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(PhoneHmiConstants.CONSTANT_TEN)
                    .setContent(views)
                    .setUserOperation(true)
                    .setCanceledOnTouchOutside(true);

            int[] buttonIds = {R.id.source_popup_linear_layout_two,
                R.id.source_popup_linear_layout_one};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            int screenSize = PhoneUtilities.getScreenSize(mContext);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "HU ScreenSize :: " + screenSize);
            Point point = null;
            //checks if screen size is 8.4 or 10.1, sets the display position.
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                point = setPopupPosition(POSITION_X_EPF, POSITION_Y_EPF);
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                point = setPopupPosition(POSITION_X_TPO, POSITION_Y_TPO);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "point" + point);
            }
            reqInfo.setDisplayPosition(point, true);

            if (mPopupPresenter != null) {
                receipt = mPopupPresenter.showPopup(new PopupObject(reqInfo, this, this,
                        PhoneHmiConstants.PhonePopupIds.PROJECTION_SECONDARY_POPUP));
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mPopupPresenter is null");
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ReceiptNumber = " + receipt);
            sLogUtility.info(PhoneHmiLogIds.PSPH_RECEIPT, receipt,
                    "ReceiptNumber = " + receipt);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mContext is null");
            sLogUtility.warn(PhoneHmiLogIds.PSPH_CONTEXT_NULL,
                    "mContext is null");
        }
        TraceLog.exitLog();
        return receipt;
    }

    /**
     * @brief  This method set popup position
     * @return Point : Object of Point
     */
    private Point setPopupPosition(int x, int y) {
        Point point = new Point();
        point.x = x;
        point.y = y;
        return point;
    }

    /**
     * @brief Method to get receipt map
     * @return Map : returns a map of receipts and ProjectionSecondaryPopupHandler
     */
    public static HashMap<Integer, ProjectionSecondaryPopupHandler> getReceiptInstanceMap() {
        return new HashMap<>(sReceiptInstanceMap);
    }

    /**
     * @brief Method to get receipt map
     * @return int : returns popup exit reason.
     */
    public static int getPopupExitReason() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "getPopupExitReason ::"
                + sExitInfoValue);
        sLogUtility.info(PhoneHmiLogIds.PSPH_POPUP_EXIT_REASON, sExitInfoValue);
        TraceLog.exitLog();
        return sExitInfoValue;
    }

    /**
     * @brief Method to get receipt map
     * @return int : returns popup display status.
     */
    public static int getPopupDisplayStatus() {
        TraceLog.entryLog();
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "sDisplayStatusValue ::"
                + sDisplayStatusValue);
        sLogUtility.info(PhoneHmiLogIds.PSPH_POPUP_DISPLAY_STATUS, sDisplayStatusValue);
        TraceLog.exitLog();
        return sDisplayStatusValue;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews, @NonNull Bundle bundle) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            String projectionText = PhoneHmiConstants.STRING_EMPTY;
            int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "setRemoteViewText profile"
                    + profile);
            sLogUtility.info(PhoneHmiLogIds.PSPH_PROFILE, profile);
            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                projectionText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .ProjectionSecondaryMessage.TEXT_ANDROID);
            } else if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                projectionText = PhoneUtilities.getResourceString(mContext, PhoneStringConstants
                        .ProjectionSecondaryMessage.TEXT_CARPLAY);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile:" + profile);
            }
            String deviceManagerText = PhoneUtilities
                    .getResourceString(mContext, PhoneStringConstants.DEVICE_MANAGER_SETTING_TEXT);
            remoteViews.setTextViewText(R.id.source_popup_device_manager_tv, deviceManagerText);
            remoteViews.setTextViewText(R.id.source_popup_projection_tv, projectionText);

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "remoteViews is null");
            sLogUtility.info(PhoneHmiLogIds.PSPH_REMOTE_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set popup view images.
     * @param remoteViews : Instance of RemoteViews.
     * @param bundle : Instance of bundle.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews, @NonNull Bundle bundle) {
        TraceLog.entryLog();
        int  projectionIcon = PhoneUtilities.DEFAULT_VALUE;
        int profile = bundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
        int screenSize = PhoneUtilities.getScreenSize(mContext);
        if (mContext != null) {

            if (profile == DeviceConstants.PROFILE_ANDROID_AUTO) {
                //CACDF-104403 : updated icon sizes as per Zeplin
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                    projectionIcon = mContext.getResources().getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO_56,
                            PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE);
                } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    projectionIcon = mContext.getResources().getIdentifier(PhoneDrawableConstants.Popup.ANDROID_AUTO,
                            PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screen_not 8.4 or10.1L");
                }

            } else if (profile == DeviceConstants.PROFILE_CAR_PLAY) {
                //CACDF-104403 : updated icon sizes as per Zeplin
                if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                    projectionIcon =  mContext.getResources()
                            .getIdentifier(PhoneDrawableConstants.Popup.CAR_PLAY_ICON_56,
                            PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE);
                } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    projectionIcon = mContext.getResources().getIdentifier(PhoneDrawableConstants.Popup.CAR_PLAY_ICON,
                            PhoneUtilities.DEFAULT_DRAWABLE, PhoneUtilities.STRING_HMI_COMMON_RESOURCE);
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "screen_not 8.4 or10.1L");
                }

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "profile" + profile);
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "context is null");
        }

        if (remoteViews != null && projectionIcon !=  PhoneUtilities.DEFAULT_VALUE) {
            remoteViews.setImageViewResource(R.id.source_popup_projection, projectionIcon);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.PROJECTION_SWITCH_NOTIFICATION_REMOTE_VIEW_NULL,
                    " remoteView or drawable is null");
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
    private Intent setRemoteViewButton(String name, int resId, String action, @NonNull
            RemoteViews remoteViews) {
        TraceLog.entryLog();
        final Intent onClickIntent = PopupManager.getInstance().createIntent();
        onClickIntent.setClass(mContext
                .getApplicationContext(), ProjectionSecondaryPopupReceiver.class);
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
     * @brief When the popup is shown, this method will be triggered.
     * @param receipt : Receipt number of popup
     */
    @Override
    public void onPopupShowComplete(int receipt) {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.PSPH_ON_POPUP_SHW_CMPLTD,
                receipt);
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            setReceiptNumber(receipt, this);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets receipt to popup instances
     * @param receipt : receipt number
     * @param popupHandler : Instance of {@link ProjectionSwitchNotificationHandler}
     */
    public void setReceiptNumber(int receipt, ProjectionSecondaryPopupHandler popupHandler) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "receipt = [" + receipt + "], popupHandler = ["
                + popupHandler + "]");
        sReceiptInstanceMap.put(receipt, popupHandler);
        PopupManager.getInstance().registerIntent(mIntentDeviceManager, receipt);
        PopupManager.getInstance().registerIntent(mIntentLaunchProjection, receipt);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to receive events from PopupManager.
     * @param displayStatus : Popup show status
     * @param extInfo : ext info value.
     * @param receiptNumber : receipt number.
     */
    @Override
    public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
        TraceLog.entryLog();
        sExitInfoValue = extInfo;
        sDisplayStatusValue = displayStatus;
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ProjectionSecondaryPopupHandler"
                + "displayStatus = [" + displayStatus + "], extInfo = ["
                + sExitInfoValue + "], " + "ReceiptNumber = [" + receiptNumber + "]");
        sLogUtility.info(PhoneHmiLogIds.PSPH_ON_STATE_CHANGED,
                new Integer[]{sDisplayStatusValue, sExitInfoValue, receiptNumber});

        //To check whether the popup close event triggered due to menu bar click.
        if (sDisplayStatusValue == PopupConstants.DISPLAY_STATUS_DISPOSE) {
            if (sExitInfoValue == PopupConstants.DISPOSE_TOUCH_OUTSIDE) {
                Timer timer = new Timer();
                TimerTask task = new TimerTask() {
                    @Override
                    public void run() {
                        sExitInfoValue = PhoneHmiConstants.CONSTANT_ZERO;
                        PhoneFragmentPresenter.getInstance().clearPopupId(
                                PhoneHmiConstants.PhonePopupIds.PROJECTION_SECONDARY_POPUP, receiptNumber);
                        sReceiptInstanceMap.remove(receiptNumber);
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                                "100 milli seconds completed...");
                        sLogUtility.info(PhoneHmiLogIds.PSPH_TIMER_COMPLETED);
                        //CACAQ-9007 : update caret icon based on phone module active status.
                        PhoneMenuBarSupport.getInstance(mContext).onActivePhoneChangedForCaretIcon();
                    }
                };
                timer.schedule(task, PhoneHmiConstants.MENU_BAR_CLICK_TIMER_DELAY);
            } else {
                PhoneFragmentPresenter.getInstance().clearPopupId(
                        PhoneHmiConstants.PhonePopupIds.PROJECTION_SECONDARY_POPUP, receiptNumber);
                sReceiptInstanceMap.remove(receiptNumber);
                //CACAQ-9007 : update caret icon based on phone module active status.
                PhoneMenuBarSupport.getInstance(mContext).onActivePhoneChangedForCaretIcon();
            }
        }

        if (sDisplayStatusValue == PopupConstants.DISPLAY_STATUS_SHOW
                || sDisplayStatusValue == PopupConstants.DISPLAY_STATUS_REMAIN) {
            ConcurrentHashMap<Integer, Integer> popupList = PhoneFragmentPresenter.getInstance().getPopupList();
            popupList.put(PhoneHmiConstants.PhonePopupIds.PROJECTION_SECONDARY_POPUP, receiptNumber);
            PhoneFragmentPresenter.getInstance().setPopupList(popupList);
            //CACAQ-9007 : update caret icon based on phone module active status.
            PhoneMenuBarSupport.getInstance(mContext).onActivePhoneChangedForCaretIcon();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss popup
     * @param receipt : Receipt number.
     */
    private void dismissPopup(int receipt) {
        if (receipt != PhoneHmiConstants.INVALID_RECEIPT) {
            TraceLog.entryLog();
            try {
                sLogUtility.info(PhoneHmiLogIds.PSPH_DISMISS_RECEIPT, receipt);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancelling popup = ["
                        + receipt + "]");
                if (sPopupInstance != null) {
                    boolean cancelReturn = sPopupInstance.cancel(receipt, true);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "cancel() return value = ["
                            + cancelReturn + "]");
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "PopupManager is null");
                }
            } catch (RemoteException exception) {
                TraceLog.exceptionLog("Exception in projection notification", exception);
                sLogUtility.warn(PhoneHmiLogIds.PSPH_EXCEPTION,
                        exception.getMessage(), " " + exception);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief BroadcastReceiver class for ProjectionSecondaryPopupReceiver.
     */
    public static class ProjectionSecondaryPopupReceiver extends BroadcastReceiver {

        /**
         * @brief Overridden method invoked when new broadcast is received.
         * @param context : Context of the using class.
         * @param intent : Intent received from the broadcast.
         */
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            if (intent != null && intent.getAction() != null) {
                String actionReceived = intent.getAction();
                int receipt = PopupManager.getInstance().getReceiptNumber(intent);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ProjectionSecondaryPopupReceiver"
                        + "intent action = " + actionReceived);
                sLogUtility.info(PhoneHmiLogIds.PSPH_ACTION, actionReceived);
                if (sReceiptInstanceMap.containsKey(receipt)) {
                    ProjectionSecondaryPopupHandler popupHandler = sReceiptInstanceMap.get(receipt);
                    switch (actionReceived) {
                        case ACTION_DEVICE_MANAGER:
                            popupHandler.handleDeviceManagerClick();
                            popupHandler.dismissPopup(receipt);
                            break;

                        case ACTION_PROJECTION:
                            popupHandler.handleProjectionClick();
                            popupHandler.dismissPopup(receipt);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "unhandled action");
                            break;
                    }
                    TraceLog.exitLog();
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "intent is null");
                }
            }
        }
    }

    /**
     * @brief Method used to handle projection click.
     */
    private void handleProjectionClick() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ProjectionSecondaryPopupReceiver"
                + "handleProjectionClick");
        sLogUtility.info(PhoneHmiLogIds.PSPH_HANDLE_PRJN_CLICK);
        int profile = mBundle.getInt(DeviceConstants.BUNDLE_PROFILE_TYPE);
        DeviceData deviceData = (DeviceData) mBundle.get(DeviceConstants.BUNDLE_DEVICE_DATA);
        if (deviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ProjectionSecondaryPopupReceiver"
                    + "DeviceData :: " + deviceData.toString());
            String deviceId = deviceData.getDeviceId();
            DeviceSettingsPresenter.getInstance(mContext).changeProfileEnableStatus(
                    deviceId, profile, true, false);
            // FRCR-1073:For AA,notifying DMM to launch projection when connected
            if (profile == PhoneHmiConstants.KEY_ANDROID_AUTO_PROFILE) {
                deviceData.setShouldLaunchProjection(true);
            }
            ProjectionDetailsPresenter.getInstance().startProjection(deviceData, profile);

        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "ProjectionSecondaryPopupReceiver"
                    + "DeviceData null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle device manager click.
     */
    private void handleDeviceManagerClick() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ProjectionSecondaryPopupReceiver"
                + "handleDeviceManagerClick");
        sLogUtility.info(PhoneHmiLogIds.PSPH_HANDLE_DEV_MNGR_CLICK);
        IPhonePresenter phonePresenter = PhoneFragmentPresenter.getInstance();
        if (mContext != null) {
            phonePresenter.setIsModuleSwitch(false);
            phonePresenter.setHighlightedModulePackageName(mContext.getPackageName());
        }
        phonePresenter.showDeviceManager();
        TraceLog.exitLog();
    }
}
