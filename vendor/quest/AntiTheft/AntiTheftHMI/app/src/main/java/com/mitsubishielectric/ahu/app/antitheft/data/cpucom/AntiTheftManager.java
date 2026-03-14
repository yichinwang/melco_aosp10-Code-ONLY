/**
 * @file      AntiTheftManager.java
 * @brief     This class Manages the interaction with the V-cpu to send and receive data.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Praveen
 */

package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Point;
import android.os.Bundle;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.app.antitheft.AntiTheftMainActivity;
import com.mitsubishielectric.ahu.app.antitheft.R;
import com.mitsubishielectric.ahu.app.antitheft.common.AntiTheftLogIds;
import com.mitsubishielectric.ahu.app.antitheft.common.components.ITimerCallBack;
import com.mitsubishielectric.ahu.app.antitheft.common.components.MessageTimer;
import com.mitsubishielectric.ahu.app.antitheft.common.components.Util;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.antitheft.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.antitheft.data.hmisupport.HmiSupportManager;
import com.mitsubishielectric.ahu.app.antitheft.data.hmisupport.IHmiSupportManager;
import com.mitsubishielectric.ahu.app.antitheft.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.app.antitheft.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.app.antitheft.domain.model.AntiTheftModel;
import com.mitsubishielectric.ahu.app.antitheft.domain.model.IAntiTheftModel;
import com.mitsubishielectric.ahu.app.antitheft.domain.model.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This class Manages the interaction with the V-cpu to send and receive data.
 */
public class AntiTheftManager implements ITimerCallBack {

    /**
     * Instance of AntiTheftManager
     */
    private static AntiTheftManager sInstance;

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * Instance of IHmiSupportManager
     */
    private IHmiSupportManager mHmiSupportManager = HmiSupportManager.getInstance();

    /**
     * Instance of IHmiSupportManager
     */
    private IAntiTheftModel mAntiTheftStateListener = null;

    /**
     * Instance of AntiTheftCpuComManager
     */
    private AntiTheftCpuComManager mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();

    /**
     * Instance of AntiTheftResponseStructure
     */
    private AntiTheftResponseStructure mAntiTheftResponse;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private InfotainmentStateManager mInfotainmentStateManager
            = InfotainmentStateManager.getInstance();

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Member variable to hold the state of vcpu response processing
     */
    private boolean mProceesingCommand = false;

    /**
     * Member variable to hold the state of popup
     */
    private boolean mIsRestrictedPopup;

    /**
     * Instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private final PopupControlManager mPopupControlManager = PopupControlManager.getInstance();

    /**
     * Member variable to store the instance of ExtPopupNotificationListener.
     */
    private ExtPopupNotificationListener mPopupListener = new ExtPopupNotificationListener() {
        @Override
        public PopupListItemViewInfo onListViewGetView(int i, int i1, int i2) {
            return null;
        }

        @Override
        public void onSeekBarProgressChanged(int i, int i1, int i2) {
        }

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            mLogerInstance.debug(AntiTheftLogIds
                    .ANTITHEFT_ANTITHEFTMANAGER_EXTPOPUPNOTIFICATIONLISTENER,
                    "inside onStateChanged() & receipt :" + receiptNumber
                            + "display :" + displayStatus);

            if (displayStatus == AntiTheftConstants.DISPLAY_STATUS_SHOW
                    && (mPopupControlManager.getCancelStatusFalse() > AntiTheftConstants.DEFAULT_CANCEL_STATUS_VALUE)) {
                mPopupControlManager.cancel(receiptNumber, false);
            } else if (mAntiTheftResponse != null && displayStatus == AntiTheftConstants.DISPLAY_STATUS_DISPOSE) {

                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_EXTPOPUPNOTIFICATIONLISTENER,
                        "onStateChanged() & popup is disposed of receipt number : "
                                + mPopupControlManager.getReceiptNumber());
                mPopupControlManager.setReceiptNumber(AntiTheftConstants.INVALID_RECEIPT_NUMBER);

                switch (mAntiTheftResponse.getStatus()) {
                    case AntiTheftConstants.TLM_BLOCKED_MANUAL_CODE_NG:
                        setManualInput(null, AntiTheftConstants.ResultId.OK_ID);
                        break;
                    case AntiTheftConstants.TLM_BLOCKED:
                        if (mAntiTheftResponse.getRemainingTime() > 0) {
                            launchAppDrawer();
                        }
                        break;
                    default:
                        break;
                }
            }
        }
    };

    /**
     * Listener to listen to response from CpuComService.
     */
    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
            entryLog();
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_ONRECEIVECOMMAND);
            if (cpuCommand.cmd == AntiTheftCpuCommands.CMD_ANTI) {
                if (cpuCommand.subCmd == AntiTheftCpuCommands.SUBCMD_STATUS_NOTIFICATION) {
                    mAntiTheftResponse = new AntiTheftResponseStructure(cpuCommand.data);
                    mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_ONRECEIVECOMMAND_STATUS,
                            "onReceiveCmd() Status is : " + mAntiTheftResponse.getStatus());
                    cancelTimer();
                    mProceesingCommand = true;
                    setAntiTheft();
                } else {
                    mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_ICPUCOMSERVICELISTENER_SUBCOMMAND,
                            "Unhandled sub command");
                }
            } else {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_ICPUCOMSERVICELISTENER_COMMAND,
                        "Unhandled  command" + cpuCommand.cmd);
            }
            exitLog();
        }
    };

    /**
     * Member variable to store instance of Cpu Com Service Error Listener.
     * @exception RemoteException : Throws when binder remote-invocation fails.
     */
    private ICpuComServiceErrorListener mCpuComServiceErrorListener = new
            ICpuComServiceErrorListener.Stub() {
            @Override
            public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
            }
    };

    /**
     * @brief Constructor for AntiTheftManager.
     */
    private AntiTheftManager() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ANTI_THEFT_HMI_ID);
    }

    /**
     * @brief Method to get the instance of Antitheft manager class
     * @return AntiTheftManager : Object of AntiTheftManager class
     */
    public static AntiTheftManager getInstance() {
        entryLog();
        synchronized (AntiTheftManager.class) {
            if (sInstance == null) {
                sInstance = new AntiTheftManager();
            }
        }
        exitLog();
        return sInstance;
    }

    /**
     * @brief Method to set listener
     * @param antiTheftModel : Object of AntiTheftModel
     */
    public void setAntiTheftStateListener(AntiTheftModel antiTheftModel) {
        mAntiTheftStateListener = antiTheftModel;
    }

    /**
     * @brief Method to set AntiTheft event Listener
     */
    public void setAntiTheft() {
        entryLog();

        if (mAntiTheftResponse != null) {
            checkAntiTheft(mAntiTheftResponse.getStatus(),
                    mAntiTheftResponse.getResult(),
                    mAntiTheftResponse.getRemainingTime());
        } else {
            mProceesingCommand = false;
            mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_MANAGER_NULL_RESPONSE_VCPU,
                    "NULL Response from V-CPU");
        }

        exitLog();
    }

    /**
     * @brief Showing the relavent popup according to the status
     * @param antiTheftStatusCode : antitheft status from vcpu.
     * @param result : antitheft result from vcpu.
     * @param remainingTime : remaining time until user is blocked.
     */
    private void checkAntiTheft(int antiTheftStatusCode, int result, int remainingTime) {
        entryLog();
        switch (antiTheftStatusCode) {
            case AntiTheftConstants.TLM_BLOCKED_MANUAL_CODE_NG:
                mIsRestrictedPopup = false;
                disableMenubar();
                resetAntiTheftActivity();
                showPopup(mUtil.getStringResource(mContext,
                        hmi.common.resources.R.string.antitheft_radio_locked),
                        modifiedText(mUtil.getStringResource(mContext,
                                hmi.common.resources.R.string.antitheft_blocked)));
                break;
            case AntiTheftConstants.TLM_BLOCKED_MANUAL_CODE:
                mIsRestrictedPopup = false;
                disableMenubar();
                cancelPopup();
                startAntiTheftActivity();
                break;
            case AntiTheftConstants.TLM_BLOCKED:
                disableMenubar();
                closeAntiTheftActivity();
                if (remainingTime > 0) {
                    cancelRestrictedPopup();
                    if (mPopupControlManager.getReceiptNumber() == AntiTheftConstants.INVALID_RECEIPT_NUMBER) {
                        showTlmPopup(mUtil.getStringResource(mContext,
                                hmi.common.resources.R.string.antitheft_radio_locked),
                                modifiedText(getRemainingTimeContent(remainingTime)));
                    } else {
                        updatePopup(mUtil.getStringResource(mContext,
                                hmi.common.resources.R.string.antitheft_radio_locked),
                                getRemainingTimeContent(remainingTime));
                    }

                } else if (remainingTime == 0) {
                    showRestrictedPopup(mUtil.getStringResource(mContext,
                            hmi.common.resources.R.string.antitheft_code_error),
                            mUtil.getStringResource(mContext,
                                    hmi.common.resources.R.string.antitheft_restart_system));
                } else {
                    mProceesingCommand = false;
                }
                break;
            case AntiTheftConstants.VIN_EVALUATION_KEY_OFF:
                disableMenubar();
                if (isVehicleFiat()) {
                    showRestrictedPopup(mUtil.getStringResource(mContext,
                            hmi.common.resources.R.string.antitheft_radio_locked), mUtil.getStringResource(mContext,
                            hmi.common.resources.R.string.antitheft_vin_evaluation_key_off));
                } else {
                    mProceesingCommand = false;
                }
                break;
            case AntiTheftConstants.VIN_EVALUATION_KEY_ACC:
                disableMenubar();
                if (isVehicleChrysler()) {
                    showRestrictedPopup(mUtil.getStringResource(mContext,
                            hmi.common.resources.R.string.antitheft_radio_locked), mUtil.getStringResource(mContext,
                            hmi.common.resources.R.string.antitheft_vin_evaluation_key_acc));
                } else {
                    mProceesingCommand = false;
                }
                break;
            case AntiTheftConstants.VIN_EVALUATION_TIME_OUT:
                disableMenubar();
                if (isVehicleFiat()) {
                    closeAntiTheftActivity();
                    showRestrictedPopup(mUtil.getStringResource(mContext,
                            hmi.common.resources.R.string.antitheft_code_error), mUtil.getStringResource(mContext,
                            hmi.common.resources.R.string.antitheft_vin_evaluation_time_out));
                } else {
                    mProceesingCommand = false;
                }
                break;
            case AntiTheftConstants.TLM_OPERATIVE:
            case AntiTheftConstants.NOT_STARTED:
            case AntiTheftConstants.VIN_EVALUATION_KEY_ON:
            case AntiTheftConstants.RECEIVED_VIN_STORE:
                mProceesingCommand = false;
                break;
            default:
                mProceesingCommand = false;
                mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_MODEL_SHOWPOPUP_NOSTATUS, "No status found");
                break;
        }

        exitLog();
    }

    /**
     * @brief Method to create remote view and show Popup without close button .
     * @param title : popup title.
     * @param content : popup content.
     */
    private void showTlmPopup(String title, String content) {
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.popup);
        views.setCharSequence(R.id.textview_title, UiResourceConstant.ANTITHEFT_POPUP_SETTEXT, title);
        views.setCharSequence(R.id.textview_content, UiResourceConstant.ANTITHEFT_POPUP_SETTEXT, content);
        views.setTextViewText(R.id.button_ok, (mUtil.getStringResource(mContext,
                hmi.common.resources.R.string.antitheft_button_text_ok)));
        views.setViewVisibility(R.id.button_close, View.GONE);

        final Intent onClickIntent1 = mPopupControlManager.createIntent();
        onClickIntent1.setClass(mContext, PopupReceiver.class);
        onClickIntent1.setAction(Intent.ACTION_SEND);
        final PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
                AntiTheftConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent1, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.button_ok, onClickPendingIntent1);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        reqInfo.setShowPriority(AntiTheftConstants.POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(AntiTheftConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);
        reqInfo.setDisplayPosition(setDisplayPosition(), true);
        int[] ids = {R.id.button_ok};
        reqInfo.setOperationEnabledParts(ids);

        int mReceiptNumber = mPopupControlManager.show(reqInfo, mPopupListener);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_SHOWPOPUP_RECEIPT_NUMBER,
                "Receipt number of popup: " + mReceiptNumber + "," + title + ", " + content);

        if (mReceiptNumber != AntiTheftConstants.INVALID_RECEIPT_NUMBER) {
            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent1);
            mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_SHOWPOPUP_RECEIPT_NUMBER,
                    "Receipt number of popup and it is registered with receipt For Tlm popup: "
                            + mReceiptNumber);

        }
        mProceesingCommand = false;
    }

    /**
     *@brief Method to check if vehicle line is fiat.
     */
    private boolean isVehicleFiat() {
        entryLog();
        boolean isVehicleFiat = false;
        VCByte vehicleLineConfigValue = new VCByte();
        VehicleCfgManager.getInstance().getByte(AntiTheftConstants.VehicleConfigProxy
                .VEHICLE_LINE_CONFIGURATION, vehicleLineConfigValue);
        int value = vehicleLineConfigValue.value;
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_CAR_LINE_VALUE,
                "AntiTheftManager Vehicle type" + value);
        if (value == AntiTheftConstants.BuildConfiguration2Type.FIAT) {
            isVehicleFiat = true;
        } else {
            mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_CAR_LINE_NOT_FIAT,
                    "AntiTheftManager Vehicle type is not fiat");
        }
        exitLog();
        return isVehicleFiat;
    }

    /**
     *@brief Method to check if vehicle line is chrysler.
     */
    private boolean isVehicleChrysler() {
        entryLog();
        boolean isVehicleChrysler = false;
        VCByte vehicleLineConfigValue = new VCByte();
        VehicleCfgManager.getInstance().getByte(AntiTheftConstants.VehicleConfigProxy
                .VEHICLE_LINE_CONFIGURATION, vehicleLineConfigValue);
        int value = vehicleLineConfigValue.value;
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_CAR_LINE_VALUE,
                "AntiTheftManager Vehicle type" + value);
        if (value == AntiTheftConstants.BuildConfiguration2Type.CHRYSLER) {
            isVehicleChrysler = true;
        } else {
            mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_CAR_LINE_NOT_CHRYSLER,
                    "AntiTheftManager Vehicle type is not chrysler");
        }
        exitLog();
        return isVehicleChrysler;
    }

    /**
     *@brief Method to disable Menubar except vehicle, comfort and app drawer.
     */
    public void disableMenubar() {
        entryLog();
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_DISABLE_MENU_ITEM_CALL,
                "calling API disableMenuBarItems");
        mHmiSupportManager.disableMenuBarItems();
        exitLog();
    }

    /**
     *@brief Method to enable Menubar.
     */
    public void enableMenubar() {
        entryLog();
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_ENABLE_MENU_ITEM_CALL,
                "calling API enableMenuBarItems");
        mHmiSupportManager.enableMenuBarItems();
        exitLog();
    }

    /**
     * @brief Method to launch app drawer
     */
    public void launchAppDrawer() {
        mLogerInstance.info(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_LAUNCH_APP_DRAWER,
                "launch app drawer is called.");
        PackageManager pm = mContext.getPackageManager();
        Intent launchIntent = pm.getLaunchIntentForPackage(
                AntiTheftConstants.APP_DRAWER_PACKAGE_NAME);
        launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        mContext.startActivity(launchIntent);
    }

    /**
     *@brief Method to start AntiTheft Activity.
     */
    private void startAntiTheftActivity() {
        entryLog();
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_STARTACTIVITY,
                "AntiTheftMainActivity is called");
        Intent intent = new Intent(mContext, AntiTheftMainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        mContext.startActivity(intent);
        mProceesingCommand = false;
        exitLog();
    }

    /**
     * @brief Method to construct pop-up content for blocked user with remaining time.
     * @param remainingTime : Remaining time until user is blocked.
     */
    private String getRemainingTimeContent(int remainingTime) {
        entryLog();
        String mWaitMsg = mUtil.getStringResource(mContext,
                hmi.common.resources.R.string.antitheft_blocked_attempt_wait);
        exitLog();
        return mWaitMsg.replace("%1$s", "" + remainingTime);
    }

    /**
     * @brief Method on cpu com service binder received
     */
    public void onCpuComServiceBinderReceived() {
        entryLog();

        mAntiTheftCpuComManager.subscribeList(getCmdList(), mCpuComServiceListener);
        mAntiTheftCpuComManager.subscribeError(mCpuComServiceErrorListener);
        //send command to start listening Anti theft status change
        // Sending the initial status request
        mAntiTheftCpuComManager.sendCommand(new AntiTheftCpuCmdRequest());

        exitLog();
    }

    /**
     * @brief Method to set on manual input
     * @param inputdata : array of integer for each chars
     * @param resultId : result Id of the string send
     */
    public void setManualInput(int[] inputdata, int resultId) {
        mAntiTheftCpuComManager.sendCommand(new AntiTheftManualRequest(inputdata, resultId));
        mProceesingCommand = true;
    }

    /**
     * @brief Method to set context.
     * @param context : Application context.
     */
    public void setContext(Context context) {
        entryLog();
        mScreenResolution = ScreenResolution.getInstance(context);
        mContext = context;
        exitLog();
    }

    /**
     * @brief Method to start ISMService.
     */
    public void startIsmService() {
        entryLog();
        mInfotainmentStateManager.setContext(mContext);
        mInfotainmentStateManager.bindIsmSerivce();
        exitLog();
    }

    /**
     * @brief Method to start ISMService.
     */
    public void stopIsmService() {
        entryLog();
        mInfotainmentStateManager.unBindIsmService();
        exitLog();
    }

    /**
     * @brief Method to create remote view and show Popup.
     * @param title : popup title.
     * @param content : popup content.
     */
    public void showPopup(String title, String content) {
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.popup);
        views.setCharSequence(R.id.textview_title, UiResourceConstant.ANTITHEFT_POPUP_SETTEXT, title);
        views.setCharSequence(R.id.textview_content, UiResourceConstant.ANTITHEFT_POPUP_SETTEXT, content);
        views.setTextViewText(R.id.button_ok, (mUtil.getStringResource(mContext,
                hmi.common.resources.R.string.antitheft_button_text_ok)));
        final Intent onClickIntent1 = mPopupControlManager.createIntent();
        onClickIntent1.setClass(mContext, PopupReceiver.class);
        onClickIntent1.setAction(Intent.ACTION_SEND);
        final PendingIntent onClickPendingIntent1 = PendingIntent.getBroadcast(mContext,
                AntiTheftConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent1, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.button_ok, onClickPendingIntent1);

        final Intent onClickIntent2 = mPopupControlManager.createIntent();
        onClickIntent2.setClass(mContext, PopupReceiver.class);
        onClickIntent2.setAction(Intent.ACTION_SEND);
        final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                AntiTheftConstants.OK_BUTTON_REQUEST_CODE, onClickIntent2, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        views.setViewVisibility(R.id.button_close, View.GONE);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        reqInfo.setShowPriority(AntiTheftConstants.POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(AntiTheftConstants.POPUP_TIMEOUT).setContent(views)
                    .setUserOperation(true);
        reqInfo.setDisplayPosition(setDisplayPosition(), true);
        int[] ids = {R.id.button_ok, R.id.button_close};
        reqInfo.setOperationEnabledParts(ids);

        int mReceiptNumber = mPopupControlManager.show(reqInfo, mPopupListener);
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_SHOWPOPUP_RECEIPT_NUMBER,
                "Receipt number of popup : " + mReceiptNumber + "," + title + ", " + content);

        if (mReceiptNumber != AntiTheftConstants.INVALID_RECEIPT_NUMBER) {
            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent1);
            intentList.add(onClickIntent2);
            mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_SHOWPOPUP_RECEIPT_NUMBER,
                    "Receipt number of popup and it is registered with receipt : "
                            + mReceiptNumber);

        }
        mProceesingCommand = false;
    }

    /**
     * @brief to update popup with title and content
     * @param title popup title to be updated
     * @param content popup message
     */
    private void updatePopup(String title, String content) {
        if (mPopupControlManager.getReceiptNumber() != AntiTheftConstants.INVALID_RECEIPT_NUMBER) {
            ExtPopupUpdateInfo extPopupUpdateInfo = new ExtPopupUpdateInfo();

            Bundle bundle = new Bundle();
            bundle.putString(String.valueOf(R.id.textview_title), title);
            bundle.putString(String.valueOf(R.id.textview_content), content);

            extPopupUpdateInfo.setDisplayStrings(bundle);

            boolean isContentUpdated = mPopupControlManager.update(mPopupControlManager
                    .getReceiptNumber(), extPopupUpdateInfo);
            if (isContentUpdated) {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_UPDATE_POPUP_SUCCESS,
                        "Popup updated for receipt no:"
                                + mPopupControlManager.getReceiptNumber() + title + ", " + content);
            } else {
                mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_UPDATE_POPUP_FAIL,
                        "Update fail for receipt no:"
                                + mPopupControlManager.getReceiptNumber() + title + ", " + content);
            }
        } else {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_UPDATE_POPUP_INVALID_RECIEPT_NO,
                    "Invalid popup recipt no to update" + title + ", " + content);
        }
        mProceesingCommand = false;

    }

    /**
     * @brief Method to display popup without close or OKAY button.
     * @param title : popup title.
     * @param content : popup content.
     */
    public void showRestrictedPopup(String title, String content) {

        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_SHOWRESTRICTEDPOPUP,
                "AntiTheftManager showRestrictedPopup() Method is called." + title + ", " + content);
        RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.popup);
        views.setCharSequence(R.id.textview_title, UiResourceConstant.ANTITHEFT_POPUP_SETTEXT, title);
        views.setCharSequence(R.id.textview_content, UiResourceConstant.ANTITHEFT_POPUP_SETTEXT, content);
        views.setViewVisibility(R.id.button_ok, View.GONE);
        views.setViewVisibility(R.id.button_close, View.GONE);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        reqInfo.setShowPriority(AntiTheftConstants.POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(AntiTheftConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);
        reqInfo.setDisplayPosition(setDisplayPosition(), true);
        mPopupControlManager.show(reqInfo, mPopupListener);
        mProceesingCommand = false;
        mIsRestrictedPopup = true;

    }

    /**
     * @brief Method used to set popup display position.
     * @return Point : represents the position.
     */
    private Point setDisplayPosition() {
        TraceLog.entryLog();
        int x = AntiTheftConstants.X_POSITION;
        int y = AntiTheftConstants.Y_POSITION;
        int screenSize = AntiTheftConstants.DEFAULT_VALUE_SCREEN;
        if (mScreenResolution == null) {
            TraceLog.log(Log.INFO, AntiTheftConstants.TAG, "Screen Resolution is null");
        } else {
            screenSize = mScreenResolution.getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                x = mContext.getResources().getInteger(R.integer.popup_xpos_7);
                y = mContext.getResources().getInteger(R.integer.popup_ypos_7);
            } else if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                x = mContext.getResources().getInteger(R.integer.popup_xpos_8_4);
                y = mContext.getResources().getInteger(R.integer.popup_ypos_8_4);
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                x = mContext.getResources().getInteger(R.integer.popup_xpos_10_1);
                y = mContext.getResources().getInteger(R.integer.popup_ypos_10_1);
            } else if (screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                x = mContext.getResources().getInteger(R.integer.popup_xpos_10_25);
                y = mContext.getResources().getInteger(R.integer.popup_ypos_10_25);
            } else {
                x = mContext.getResources().getInteger(R.integer.popup_xpos);
                y = mContext.getResources().getInteger(R.integer.popup_ypos);
            }
        }
        TraceLog.exitLog();
        return new Point(x, y);
    }

    /**
     * @brief Method to get the list of cpu command list
     * @return List of Cpu commands
     */
    public List<CpuCommand> getCmdList() {
        entryLog();

        List<CpuCommand> cmdList = new ArrayList<>();
        AbstractCommand cpucmd = new AntiTheftCpuCmdNotification();
        cmdList.add(cpucmd);

        exitLog();
        return cmdList;
    }

    /**
     * @brief Method to print the cpu command.
     * @param raw : Data byte array.
     */
    public static String byteArrayToHex(byte[] raw) {
        entryLog();
        String result = "Data is Empty";
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(HEXES.charAt((b & 0xF0) >> 4))
                        .append(HEXES.charAt((b & 0x0F)));
            }
            result = hex.toString();
        }
        exitLog();
        return result;
    }

    /**
     * @brief Method to start 1 second Tlate timer.
     *        Tlate timer will start on click of done button
     *        of manual input screen.
     */
    public void startTimer() {
        entryLog();
        MessageTimer.getInstance().start(1000, this);
        exitLog();
    }

    /**
     * @brief Method to cancel Tlate timer.
     *        Tlate timer will be canceled on receive command from VCPU.
     */
    public void cancelTimer() {
        entryLog();
        if (MessageTimer.getInstance().isMessageTimerRunning()) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_CANCELTIMER,
                    "AntiTheftManager cancelTimer is called.");
            MessageTimer.getInstance().cancel();
        }
        exitLog();
    }

    /**
     * @brief Method to provide current tick time.
     * @param millisLeft contains the current tick time of the MessageTimer.
     */
    @Override
    public void onTick(long millisLeft) {
        /**
         * This method is not required so implementation has not been provided yet
         */
    }

    /**
     * @brief Method get call on Tlate timer finish.
     */
    @Override
    public void onFinish() {
        entryLog();
        mAntiTheftResponse = null;
        resetAntiTheftActivity();
        showPopup(UiResourceConstant.ANTITHEFT_NO_TITLE, modifiedText(mUtil.getStringResource(mContext,
                hmi.common.resources.R.string.antitheft_checking_code)));
        exitLog();
    }

    /**
     * @brief Method to modified text
     * @param msg : popup message
     * @return String : string value of data
     */
    public String modifiedText(String msg) {
        String[] newStr = msg.split("\\s+");
        String data = newStr[0] + " ";

        for (int i = 1; i < newStr.length; i++) {
            String st = null;
            if (newStr[i].endsWith(".")) {
                st = newStr[i].substring(0, newStr[i].length() - 1);
            } else if (! newStr[i].equalsIgnoreCase("-"))  {
                st = newStr[i];
            } else {
                log(Log.DEBUG, AntiTheftConstants.TAG, "Invalid data");
            }
            if (st != null) {
                if (i != newStr.length) {
                    data = data + st + " ";
                } else {
                    data = data + st;
                }
            }
        }
        int k = data.indexOf(" ", data.indexOf(" ") + 1);
        String res = data.substring(0, k);
        String second = data.substring(k + 1);
        return (res + "\n" + second);
    }

    /**
     * @brief Method to notify AntiTheft state off.
     */
    public void notifyAntiTheftState() {
        entryLog();
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_NOTIFYSTATEOFF,
                "AntiTheftManager notifyAntiTheftState method is called.");
        closeAntiTheftActivity();
        if (mPopupControlManager.getReceiptNumber() > 0) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_NOTIFYSTATEOFF_POPUPID,
                    "AntiTheftManager notifyAntiTheftState popup id is not null.");
            cancelPopup();
        }
        mProceesingCommand = false;
        exitLog();
    }

    /**
     * @brief Method to close antitheft activity.
     */
    private void closeAntiTheftActivity() {
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_CLOSE_ACTIVITY_CALLED,
                "AntiTheftManager closeAntiTheftActivity called.");
        if (mAntiTheftStateListener != null) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_NOTIFYSTATEOFF_LISTENER,
                    "AntiTheftManager notifyAntiTheftState listener is not null.");
            mAntiTheftStateListener.notifyAntiTheftStateOff();
        }
    }

    /**
     * @brief Method to reset antitheft activity.
     */
    private void resetAntiTheftActivity() {
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_REINITIATEUI_CALLED);
        if (mAntiTheftStateListener != null) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_NOTIFYSTATEOFF_LISTENER,
                    "AntiTheftManager resetAntiTheftActivity() listener is not null.");
            mAntiTheftStateListener.reInitiateUiComponents();
        }
    }

    /**
     * @brief Method to cancel popup
     */
    public void cancelPopup() {
        if (mPopupControlManager.getReceiptNumber() > 0) {
            mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_CANCEL_POPUP,
                    "AntiTheftManager cancel popup is called.");
            mPopupControlManager.cancel(mPopupControlManager.getReceiptNumber(), false);
            mIsRestrictedPopup = false;
        }
    }

    /**
     * @brief Method to get current infotainment state
     * @return Current infotainment state
     */
    public EISState getSmsState() {
        return mInfotainmentStateManager.getSmsState();
    }

    /**
     * @brief Method to check if already some VCPU command is processing
     * @return VCPU commans processing state
     */
    public boolean isProceesingVcpuCommand() {
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_MANAGER_IS_PROCCESSING,
                "AntiTheftManager mProceesingCommand : " + mProceesingCommand);
        return mProceesingCommand;
    }

    /**
     * @brief Method to cancel restricted popup whenever
     *        any allowed application comes on top of stack
     */
    public void cancelRestrictedPopup() {
        mLogerInstance.debug(AntiTheftLogIds.ANTITHEFT_ANTITHEFTMANAGER_CANCEL_RESTRICTED_POPUP,
                "AntiTheftManager cancelRestrictedPopup() is called mIsRestrictedPopup : "
                        + mIsRestrictedPopup);
        if (mIsRestrictedPopup) {
            cancelPopup();
        }
    }
}
