/**
 * @file VsmFormatter.java
 * @brief VsmFormatter provides all functionality related to vsmService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Abhilash
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.BUTTON_ACTION;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INITIAL_INDEX;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INITIAL_VALUE;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INTENT_EXTRA_POPUP_FALLBACK_ID_KEY;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INTENT_EXTRA_POPUP_ID_KEY;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.INVALID_RECEIPT_NUMBER;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.KEYSENSE_TAG;
import static com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.R;
import com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.applicationsupport.ApplicationSupportManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.audio.AudioControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyCmdConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyConstantPNet;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.IVehicleCfgServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.CpuComServiceConstants.TrailerSettingsTrailerNameDT25;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.UnitsCpuComConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.VehicleServiceLogId;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.IVehicleCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ddcontrols.IDdServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.epb.EpbPopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IIsmListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IIsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.CloudSettingItemData;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountCloudDataManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.IPopupControlListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.IVehiclePwrServiceListener;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.timeanddatecommand.OutSideRtcGetResStructure;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.timeanddatecommand.OutsideRtcGetRequest;
import com.mitsubishielectric.ahu.appservice.vehicleservice.tripservice.TripServiceManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant.VehicleControlsValue;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * @brief VsmFormatter provides all functionality related to VsmService
 */
public class VsmFormatter implements IVsmFormatter {

    /**
     * Constant to store X position.
     */
    private static final int X_POSITION = 0;

    /**
     * Constant to store Y position.
     */
    private static final int Y_POSITION = 0;

    /**
     * Member Variable to hold the value of HEXA Decimal.
     */
    private static final String HEXES = "0123456789ABCDEF";

    /**
     * Constant for Message remoteViews is null
     */
    private static final String REMOTE_VIEW_NULL = "remoteViews is null";

    /**
     * Constant for Message Invalid Telematic Kind
     */
    private static final String INVALID_TELEMATIC_KIND = "Invalid Telematic Kind ";

    /**
     * Constant for Message Invalid Cfg Kind
     */
    private static final String INVALID_CFG_KIND = "Invalid Cfg Kind ";

    /**
     * Constant for indicate thirty minutes in milliseconds
     */
    private static long sTIMEOUTLONG = 1860000;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private static HashMap<Integer, Integer> sPropertyValueMap;

    /**
     * Variable to indicate timer remaining
     */
    private static long sTimerRemaining = sTIMEOUTLONG;

    /**
     * Member variable to store the instance of list of callbacks.
     */
    private final ArrayList<IVsmFormatDataChangeNotify> mCallbacks = new
        ArrayList<>();

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the instance of Power Level Working Mode Status.
     */
    private int mPowerLevelWorkingModeStatus =
        VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the instance of Epb Working Mode Status.
     */
    private int mEpbWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Variable to indicate timer remaining
     */
    private long mTimerInterval = 1000;

    /**
     * Variable to indicate timer remaining
     */
    private long mTimerOneMinute = 60000;

    /**
     * Variable to keep key sense pin
     */
    private int mKeySensePin = 0;

    /**
     * Variable to keep key sense main Content text
     */
    private String mLockSetMainContent = null;

    /**
     * Member boolean variable to hold the ignition status change
     */
    private boolean mIsIgnitionOff;

    /*
     * Instance of Handler
     */
    private Handler mHandler = null;

    /**
     * Member boolean variable to hold status of IPC vehicle setting 2 is received
     */
    private boolean mIsIpcSetting2Received = false;

    /**
     * Member boolean variable to hold status of IPC vehicle setting 2 is received
     */
    private boolean mIsIpcSetting3Received = false;

    /**
     * Member boolean variable to hold status of IPC vehicle setting 2 is received
     */
    private boolean mIsIpcSetting4Received = false;

    /**
     * Member variable to keep rtc response status.
     */
    private boolean mIsValidSideRtcResponse = false;

    /**
     * Member variable to keep keysesne lockout timer running status.
     */
    private boolean mKeysenseTimerRunningStatus = false;

    /**
     * Member variable to keep keysesne lockout rtc status.
     */
    private boolean mKeySenseRtcElapsed = false;

    /**
     * Member variable to keep rtc time elapse status.
     */
    private boolean mIsRtcTimeElapseCalculate = false;

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private VehicleCpuComManager mVehicleCpuComManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehiclePwrManager mVehiclePwrManager;

    /**
     * Member variable to hold the instance of CountDownTimer.
     */
    private CountDownTimer mKeySenseCountDownTimer = null;

    /**
     * Member variable to hold the instance of setting2 details.
     */
    private InteractionResponseStructure mInteractionData = new InteractionResponseStructure();

    /**
     * Member variable to hold the instance of Camera Response Structure details.
     */
    private CameraResponseStructure mCameraGuideLineData = new CameraResponseStructure();

    /**
     * Member variable to hold the instance of Epb Maintenance Response Structure details.
     */
    private EpbMaintenanceResponseStructure mEpbMaintenanceResponseStructure =
        new EpbMaintenanceResponseStructure();

    /**
     * Member variable to hold the instance of setting details.
     */
    private SettingResponseStructure mSettingData = new SettingResponseStructure();

    /**
     * Member variable to hold the instance of setting details.
     */
    private SettingWlResponseStructure mSettingWlData = new SettingWlResponseStructure();

    /**
     * Member variable to hold the instance of setting details.
     */
    private SettingWl23ResponseStructure mSettingWl23Data = new SettingWl23ResponseStructure();

    /**
     * Member variable to hold the instance of setting2 details.
     */
    private Setting2ResponseStructure mSetting2Data = new Setting2ResponseStructure();

    /**
     * Member variable to hold the instance of setting3 details.
     */
    private Setting3ResponseStructure mSetting3Data = new Setting3ResponseStructure();

    /**
     * Member variable to hold the instance of VehicleSpeedInfo details.
     */
    private VehicleSpeedInfoResponseStructure mVehicleSpeedInfoData = new VehicleSpeedInfoResponseStructure();

    /**
     * Member variable to hold the instance of setting4 details.
     */
    private Setting4ResponseStructure mSetting4Data = new Setting4ResponseStructure();

    /**
     * Member variable to hold the instance of settingPNet details.
     */
    private SettingResponseStructurePNet mSettingPNetData = new SettingResponseStructurePNet();

    /**
     * Member variable to hold the instance OutSide Rtc Get response.
     */
    private OutSideRtcGetResStructure mRtcGetResStructucture;

    /**
     * Member variable to store instance of IIsmManager.
     */
    private IIsmManager mIsmManager;

    /**
     * Member variable to store instance of EpbPopupControlManager.
     */
    private EpbPopupControlManager mEpbPopupControlManager;

    /**
     * Member variable holds list of mapping data between property name and corresponding sub
     * command value
     */
    private HashMap<Integer, Integer> mSubCmdMap = new PropertyCmdConstant()
        .propertyCmdMapConstant();

    /**
     * Member variable holds list of mapping data between property name and corresponding sub
     * command value for PNET
     */
    private HashMap<Integer, Integer> mSubCmdMapPnet = new PropertyConstantPNet()
        .propertyCmdMapConstantPNet();

    /**
     * Member variable holds list of mapping data between property name and corresponding Cfg
     * feature Id.
     */
    private HashMap<Integer, Integer> mCfgFeatureIdMap = new PropertyConstantPNet()
        .propertyCfgMapConstant();

    /**
     * Member variable holds list of mapping data between property name and corresponding Cfg
     * feature Id.
     */
    private HashMap<Integer, Integer> mCfgFeatureIdUnitMap = new PropertyConstantPNet()
        .propertyCfgMapUnitConstant();

    /**
     * Member variable to hold the instance of External Temperature details.
     */
    private ExternalTempResponseStructure mETempData = new
        ExternalTempResponseStructure(new byte[8]);

    /**
     * instance of Util
     */
    private Util mUtil = new Util();

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * Member variable to store instance of VsmFormatter.
     */
    private DdControlManager mDdControlManager;

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private PopupControlManager mPopupControlManager;

    /**
     * Member variable to hold the instance of AudioControlManager.
     */
    private AudioControlManager mAudioControlManager;

    /**
     * Member variable to hold the instance of PersonalAccountSettingsManager.
     */
    private PersonalAccountSettingsManager mPersonalAccountSettingsManager;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Instance of Integer array list.
     */
    private ArrayList<Integer> mFeatureListShowPopup = new ArrayList<>();

    /**
     * variable to save popup receipt id
     */
    private int mReceiptNumber = VehicleServiceConstants.DEFAULT_INT_VALUE;

    /**
     * variable to save popup receipt id
     */
    private int mKeysenseReceiptNumber = VehicleServiceConstants.DEFAULT_INT_VALUE;
    /**
     * variable to save popup feature id
     */
    private int mPopupFeatureId = VehicleServiceConstants.DEFAULT_INT_VALUE;

    /**
     * variable to save STFA enabled fault status
     */
    private int mStfaEnabledFaultStatus = VehicleServiceConstants.DEFAULT_INT_VALUE;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable to hold Rejection Tone Handler.
     */
    private final Handler mRejectionToneHandler = new Handler();

    /**
     * Integer value to denote pending intent value.
     */
    private int mPendingIntentReqId = 0;

    /**
     * Integer value to denote key sense pin block popup receipt number.
     */
    private int mKeySensePinBlockReceiptNumber = -1;

    /**
     * Integer value to denote integer speed value.
     */
    private int mPreviousSpeed = VsmServiceInterfaceConstants.INVALID_VALUE;

    /**
     * Variable to Setting Saved Popup Timeout Handler.
     */
    private Handler mSettingSavedPopupTimeoutHandler = new Handler();

    /**
     * Member variable to hold the instance of TelematicsIpcSetting2Request
     */
    private TelematicsVehicleSetting2Request mTelematicsVehicleSetting2Request;


    /**
     * Member variable to hold the instance of TelematicsIpcSetting3Request
     */
    private TelematicsVehicleSetting3Request mTelematicIpcSetting3Request;


    /**
     * Member variable to hold the instance of TelematicsIpcSetting4Request
     */
    private TelematicsVehicleSetting4Request mTelematicIpcSetting4Request;

    /**
     * Member variable to hold the instance of RadioA4SettingRequest
     */
    private RadioA4SettingRequest mRadioA4SettingRequest;

    /**
     * Member variable to hold the instance of ApplicationSupportManager
     */

    private ApplicationSupportManager mApplicationSupportManager;

    /**
     * Member variable to hold the instance of PersonalAccountCloudDataManager.
     */
    private PersonalAccountCloudDataManager mPersonalAccountCloudDataManager;

    /**
     * Member variable to store the instance of Epb Working Mode Status.
     */
    private int mTrailerWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Variable to store Setting Saved Popup Timeout Runnable.
     */
    Runnable mSettingSavedPopupTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            mSettingSavedPopupTimeoutHandler.removeCallbacks(mSettingSavedPopupTimeoutRunnable);

            try {
                boolean ret = PopupManager.getInstance().cancel(mReceiptNumber, true);

                if (!ret) {
                    PopupControlManager.getInstance().cancelActivePopup();
                }
            } catch (RemoteException e) {
                mLoggerInstance.warn(VehicleServiceLogId.POPUP_LISTENER_ERROR_STATUS,
                    e.getMessage());
                TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, e);
            }

        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Traffic sign assist value
     */
    private Timer mTrafficSignAssistTimer = new Timer(VsmServiceConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTrafficSignAssistTimer.stop();
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Traffic sign assist value
     */
    private Timer mPowerLevelTimer = new Timer(VsmServiceConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mPowerLevelTimer.stop();
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.POWER_LEVEL));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify EPB Maintenance mode value
     */
    private Timer mEpbMaintenanceModeTimer = new Timer(VsmServiceConstants.EPB_ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            showTimeOutPopup();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Traffic sign assist value
     */
    private Timer mEvConsumption = new Timer(VsmServiceConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mEvConsumption.stop();
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify AutoUnlockDoorExit value
     */
    private Timer mAutoUnlockDoorExitTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mAutoUnlockDoorExitValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mAutoUnlockDoorExitValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_AUTO_UNLOCK_ON_EXIT);
            onResponseTimeOver(mAutoUnlockDoorExitValue, VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mAutoUnlockDoorExitTimer.stop();
            playRejectionTone(mAutoUnlockDoorExitValue, VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT);
            notifyStatus(
                IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .DOORS_AUTO_UNLOCK_ON_EXIT));
            exitLog();
        }
    };

    /**
     * @brief Method to to dismiss dialog after time out.
     */
    private Runnable mTimeOut = () -> initiateRtcRequest();

    /**
     * Member variable to hold the instance of Timer used to notify FlashLightWLock value
     */
    private Timer mFlashLightWLockTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFlashLightWLockValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mFlashLightWLockValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK);
            onResponseTimeOver(mFlashLightWLockValue, VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFlashLightWLockTimer.stop();
            playRejectionTone(mFlashLightWLockValue, VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK);
            notifyStatus(
                IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .LIGHT_FLASH_LIGHTS_WITH_LOCK));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify SoundHornWithRemoteStart value
     */
    private Timer mSoundHornWithRemoteStartTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mSoundHornWithRemoteStartValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mSoundHornWithRemoteStartValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_SOUND_HORN_WITH_REMOTE_START);
            onResponseTimeOver(mSoundHornWithRemoteStartValue,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mSoundHornWithRemoteStartTimer.stop();
            playRejectionTone(mSoundHornWithRemoteStartValue,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START);
            notifyStatus(
                IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .DOORS_SOUND_HORN_WITH_REMOTE_START));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify AutoDoorLocks value
     */
    private Timer mAutoDoorLocksTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mAutoDoorLocksValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mAutoDoorLocksValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_AUTO_DOOR_LOCKS);
            onResponseTimeOver(mAutoDoorLocksValue,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mAutoDoorLocksTimer.stop();
            playRejectionTone(mAutoDoorLocksValue,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS);
            notifyStatus(
                IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .DOORS_AUTO_DOOR_LOCKS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify SoundHornWithLock value
     */
    private Timer mSoundHornWithLockTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mSoundHornWithLockValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mSoundHornWithLockValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_SOUND_HORN_WITH_LOCK);
            onResponseTimeOver(mSoundHornWithLockValue,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mSoundHornWithLockTimer.stop();
            playRejectionTone(mSoundHornWithLockValue,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK);
            notifyStatus(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                sPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK));

            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify SoundHornLockUnlock value
     */
    private Timer mSoundHornLockUnlockTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mSoundHornLockUnlockTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                sPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK));

            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify RemoteDoorUnlock value
     */
    private Timer mRemoteDoorUnlockTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mRemoteDoorUnlockValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mRemoteDoorUnlockValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_REMOTE_DOOR_UNLOCK);
            onResponseTimeOver(mRemoteDoorUnlockValue,
                VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mRemoteDoorUnlockTimer.stop();
            playRejectionTone(mRemoteDoorUnlockValue,
                VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK);
            notifyStatus(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                sPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK));

            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Power Liftgate Alert value
     */
    private Timer mPowerLiftgateAlert = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPowerLiftGateAlert = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPowerLiftGateAlert = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_POWER_LIFT_GATE_ALERT);
            onResponseTimeOver(mPowerLiftGateAlert,
                VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPowerLiftgateAlert.stop();
            playRejectionTone(mPowerLiftGateAlert,
                VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_POWER_LIFT_GATE_ALERT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify RKEMemoryLinkEnable value
     */
    private Timer mRkeMemoryLinkEnableTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mRkeMemoryLinkEnableValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mRkeMemoryLinkEnableValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.RKE_MEMORY_LINK_ENABLE);
            onResponseTimeOver(mRkeMemoryLinkEnableValue,
                VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mRkeMemoryLinkEnableTimer.stop();
            playRejectionTone(mRkeMemoryLinkEnableValue,
                VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE);
            notifyStatus(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                sPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify PassiveEntry value
     */
    private Timer mPassiveEntryTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPassiveEntryValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPassiveEntryValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_PASSIVE_ENTRY);
            onResponseTimeOver(mPassiveEntryValue, VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPassiveEntryTimer.stop();
            playRejectionTone(mPassiveEntryValue,
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY);
            notifyStatus(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                sPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify AutoParkBrake value
     */
    private Timer mAutoParkBrakeTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mAutoParkBrakeValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mAutoParkBrakeValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.BRAKES_AUTO_PARK_BRAKE);
            onResponseTimeOver(mAutoParkBrakeValue, VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mAutoParkBrakeTimer.stop();
            playRejectionTone(mAutoParkBrakeValue, VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE);
            notifyStatus(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                sPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify HeadlightsOffDelay value
     */
    private Timer mHeadlightsOffDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mHeadlightsOffDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mHeadlightsOffDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_OFF_DELAY);
            onResponseTimeOver(mHeadlightsOffDelayValue, VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mHeadlightsOffDelayTimer.stop();
            playRejectionTone(mHeadlightsOffDelayValue, VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY);
            notifyStatus(
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .LIGHT_HEADLIGHT_OFF_DELAY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Handsfree liftgate value
     */
    private Timer mHandsfreeliftgateTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mHandsFreeLiftGate = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mHandsFreeLiftGate = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE);
            onResponseTimeOver(mHandsFreeLiftGate,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mHandsfreeliftgateTimer.stop();
            playRejectionTone(mHandsFreeLiftGate,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_HANDS_FREE_POWER_LIFT_GATE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Headlight Illumination on Approach value
     */
    private Timer mHeadlightIlluminationOnApproachDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mHeadlightsIlluminationOnApproachDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mHeadlightsIlluminationOnApproachDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH);
            onResponseTimeOver(mHeadlightsIlluminationOnApproachDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mHeadlightIlluminationOnApproachDelayTimer.stop();
            playRejectionTone(mHeadlightsIlluminationOnApproachDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH);
            notifyStatus(
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Auto Dim High Beams value
     */
    private Timer mAutoDimHighBeamsDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mAutoDimHighBeamsDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mAutoDimHighBeamsDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_AUTO_DIM_HIGH_BEAMS);
            onResponseTimeOver(mAutoDimHighBeamsDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mAutoDimHighBeamsDelayTimer.stop();
            playRejectionTone(mAutoDimHighBeamsDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_AUTO_DIM_HIGH_BEAMS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Adaptive Front Lights value
     */
    private Timer mAdaptiveFrontLightsDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mAdaptiveFrontLightsDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mAdaptiveFrontLightsDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS);
            onResponseTimeOver(mAdaptiveFrontLightsDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mAdaptiveFrontLightsDelayTimer.stop();
            playRejectionTone(mAdaptiveFrontLightsDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_ADAPTIVE_FRONT_LIGHTS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Daytime Running Lights value
     */
    private Timer mDaytimeRunningLightsDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mDaytimeRunningLightsDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mDaytimeRunningLightsDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_DAYTIME_RUNNING_LIGHTS);
            onResponseTimeOver(mDaytimeRunningLightsDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mDaytimeRunningLightsDelayTimer.stop();
            playRejectionTone(mDaytimeRunningLightsDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Rear Guidance Lights w/ Cargo Lights value
     */
    private Timer mRearCargoDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mRearCargoDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mRearCargoDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS);
            onResponseTimeOver(mRearCargoDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mRearCargoDelayTimer.stop();
            playRejectionTone(mRearCargoDelayValue, VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Signature Lightning value
     */
    private Timer mSignatureLightningDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mSignatureLightningDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mSignatureLightningDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.LIGHT_SIGNATURE_LIGHTING);
            onResponseTimeOver(mSignatureLightningDelayValue,
                    VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mSignatureLightningDelayTimer.stop();
            playRejectionTone(mSignatureLightningDelayValue, VsmServiceInterfaceConstants.Kind
                    .LIGHT_SIGNATURE_LIGHTING);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .LIGHT_SIGNATURE_LIGHTING));
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify Paddle shifter
     */
    private Timer mPaddleShiftDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPaddleShiftDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPaddleShiftDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SAFETY_PADDLE_SHIFTERS);
            onResponseTimeOver(mPaddleShiftDelayValue,
                VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPaddleShiftDelayTimer.stop();
            playRejectionTone(mPaddleShiftDelayValue, VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_PADDLE_SHIFTERS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify LdwIntensity value
     */
    private Timer mLdwIntensityTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mLdwIntensityValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mLdwIntensityValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SAFETY_LANE_SENSE_STRENGTH);
            onResponseTimeOver(mLdwIntensityValue, VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mLdwIntensityTimer.stop();
            playRejectionTone(mLdwIntensityValue, VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH);
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .SAFETY_LANE_SENSE_STRENGTH));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify LdwSensibility value
     */
    private Timer mLdwSensibilityTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mLdwSensibilityValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mLdwSensibilityValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SAFETY_LANE_SENSE_WARNING);
            onResponseTimeOver(mLdwSensibilityValue, VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mLdwSensibilityTimer.stop();
            playRejectionTone(mLdwSensibilityValue, VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING);
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .SAFETY_LANE_SENSE_WARNING));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify TyrePressureUnit value
     */
    private Timer mTyrePressureUnitTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTyrePressureValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTyrePressureValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.UNITS_PRESSURE);
            onResponseTimeOver(mTyrePressureValue, VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTyrePressureUnitTimer.stop();
            playRejectionTone(mTyrePressureValue, VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify DistanceUnit value
     */
    private Timer mDistanceTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mDistanceUnitValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mDistanceUnitValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.UNITS_DISTANCE);
            onResponseTimeOver(mDistanceUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mDistanceTimer.stop();
            playRejectionTone(mDistanceUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE);
            notifyStatus(IpcManagerConstants.Kind.UNITS_DISTANCE,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind.UNITS_DISTANCE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify TemperatureUnit value
     */
    private Timer mTemperatureTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTemperatureUnitValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTemperatureUnitValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.UNITS_TEMPERATURE);
            onResponseTimeOver(mTemperatureUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTemperatureTimer.stop();
            playRejectionTone(mTemperatureUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE);
            notifyStatus(IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind.UNITS_TEMPERATURE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify FuelConsumptionUnit value
     */
    private Timer mFuelConsumptionTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFuelConsumptionUnitValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mFuelConsumptionUnitValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.UNITS_FUEL_CONSUMPTION);
            onResponseTimeOver(mFuelConsumptionUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFuelConsumptionTimer.stop();
            playRejectionTone(mFuelConsumptionUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION);
            notifyStatus(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify PowerUnit value
     */
    private Timer mPowerTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPowerUnitValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPowerUnitValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.HP_UNITS);
            onResponseTimeOver(mPowerUnitValue, VsmServiceInterfaceConstants.Kind.HP_UNITS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPowerTimer.stop();
            playRejectionTone(mPowerUnitValue, VsmServiceInterfaceConstants.Kind.HP_UNITS);
            notifyStatus(IpcManagerConstants.Kind.HP_UNITS,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind.HP_UNITS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify TorqueUnit value
     */
    private Timer mTorqueTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTorqueValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTorqueValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.TORQUE_UNIT);
            onResponseTimeOver(mTorqueValue, VsmServiceInterfaceConstants.Kind.TORQUE_UNIT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTorqueTimer.stop();
            playRejectionTone(mTorqueValue, VsmServiceInterfaceConstants.Kind.TORQUE_UNIT);
            notifyStatus(
                IpcManagerConstants.Kind.TORQUE_UNIT,
                mUtil.getPropertyValueMap()
                    .get(IpcManagerConstants.Kind.TORQUE_UNIT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify FSFCWPlusSetting value
     */
    private Timer mFsfcwPlusSettings = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFsfcwPlusSettingsValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mFsfcwPlusSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.FORWARD_COLLISION_WARNING);
            onResponseTimeOver(mFsfcwPlusSettingsValue, VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFsfcwPlusSettings.stop();
            playRejectionTone(mFsfcwPlusSettingsValue, VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING);
            notifyStatus(
                IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .FORWARD_COLLISION_WARNING));

            if ((mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.D_UV)) {
                notifyStatus(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT));
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify FSFCWPlus Activation Mode value
     */
    private Timer mFsfcwPlusActivation = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFsfcwPlusActivationValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mFsfcwPlusActivationValue = mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY);
            onResponseTimeOver(mFsfcwPlusActivationValue,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFsfcwPlusActivation.stop();
            playRejectionTone(mFsfcwPlusActivationValue,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY);
            notifyStatus(
                IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .FORWARD_COLLISION_SENSITIVITY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify RemStNrmlStEnbl value
     */
    private Timer mRemStNrmlStEnbl = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mRemStNrmlStEnbl.stop();
            notifyStatus(
                IpcManagerConstants.Kind.AUTO_ON_COMFORT,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .AUTO_ON_COMFORT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify TSR Enable value
     */
    private Timer mTsrEnable = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTsrEnable.stop();
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .SAFETY_TRAFFIC_SIGN_ASSIST));
            exitLog();
        }
    };
    /**
     * Member variable to hold the instance of Timer used to notify EPB_MaintenanceMode value
     */
    private Timer mEpcMaintenanceMode = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mEpcMaintenanceMode.stop();
            notifyStatus(
                IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .EPB_MAINTENANCE_MODE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify EV ConsumptionUnit value
     */
    private Timer mEvConsumptionUnit = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mEvConsumptionUnit.stop();
            notifyStatus(
                IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .UNITS_EV_CONSUMPTION));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Power Level value
     */
    private Timer mPowerLevel = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mPowerLevel.stop();
            notifyStatus(
                IpcManagerConstants.Kind.POWER_LEVEL,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .POWER_LEVEL));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Tilt Side Mirrors In Reverse value
     */
    private Timer mTiltSideMirrorsInReverse = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTiltSideMirrorsInReverseValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTiltSideMirrorsInReverseValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE);
            onResponseTimeOver(mTiltSideMirrorsInReverseValue,
                VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTiltSideMirrorsInReverse.stop();
            playRejectionTone(mTiltSideMirrorsInReverseValue,
                VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify keysense forward collision
     * sensitivity value
     */
    private Timer mKeysenseFwdCSensitivitySettings = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFwdCSensitivitySettingsValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            TraceLog.log(Log.INFO, "VsmFormatter:", "FrwdCllsnSensitivity:onTimerStart()");
            mFwdCSensitivitySettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            onResponseTimeOver(mFwdCSensitivitySettingsValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.INFO, "VsmFormatter:", "FrwdCllSensitivity::onTimerStopped()");
            mKeysenseFwdCSensitivitySettings.stop();
            playRejectionTone(mFwdCSensitivitySettingsValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_FORWARD_COLLISION_SENSITIVITY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify keysense forward collision
     * warning value
     */
    private Timer mKeysenseFwdCWarningSettings = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFwdCSensitivityWarningValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            TraceLog.log(Log.WARN, "VsmFormatter:", "FrwdCllsnWarning::onTimerStart()");
            mFwdCSensitivityWarningValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.KEYSENSE_FORWARD_COLLISION_WARNING);
            onResponseTimeOver(mFwdCSensitivityWarningValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.WARN, "VsmFormatter:", "FrwdCllsnWarning::onTimerStopped()");
            mKeysenseFwdCWarningSettings.stop();
            playRejectionTone(mFwdCSensitivityWarningValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_FORWARD_COLLISION_WARNING));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify keysense blind spot alert value.
     */
    private Timer mKeysenseBlindSpotAlertSettings = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mBlindSpotalertValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            TraceLog.log(Log.WARN, "VsmFormatter:", "BlindSpot:onTimerStart()");
            mBlindSpotalertValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.KEYSENSE_BLIND_SPOT_ALERT);
            onResponseTimeOver(mBlindSpotalertValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeysenseBlindSpotAlertSettings.stop();
            playRejectionTone(mBlindSpotalertValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_BLIND_SPOT_ALERT));
            exitLog();
        }
    };
    /* Member variable to hold the instance of Timer used to notify keysense fuel popup
     *
     */
    private Timer mKeysenseFuelPopupValue = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mKeysenseFuelPopupSettingsValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mKeysenseFuelPopupSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE);
            onResponseTimeOver(mKeysenseFuelPopupSettingsValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeysenseFuelPopupValue.stop();
            playRejectionTone(mKeysenseFuelPopupSettingsValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify keysense max speed limiter
     * warning value
     */
    private Timer mKeysenseMaxSpeedLimiterSettings = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mSpeedLimiterValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            TraceLog.log(Log.WARN, "VsmFormatter:", "Speedlimiter::onTimerStart()");
            mSpeedLimiterValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED);
            onResponseTimeOver(mSpeedLimiterValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            TraceLog.log(Log.WARN, "VsmFormatter:", "Speedlimiter::onTimerStopped()");
            mKeysenseMaxSpeedLimiterSettings.stop();
            playRejectionTone(mSpeedLimiterValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED));
            exitLog();
        }
    };
    /**
     * Member variable to hold the instance of Timer used to notify keysense Earlier low fuel alert
     */
    private Timer mKeysenseFuelEarlyAlertValue = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mKeysenseFuelEarlyAlertSettingsValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mKeysenseFuelEarlyAlertSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT);
            onResponseTimeOver(mKeysenseFuelEarlyAlertSettingsValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeysenseFuelEarlyAlertValue.stop();
            playRejectionTone(mKeysenseFuelEarlyAlertSettingsValue,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_EARLIER_LOW_FUEL_ALERT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Auto folding mirror value
     */
    private Timer mAutoFold = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mAutoFold.stop();
            notifyStatus(
                IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .MIRROR_AUTO_FOLD));
            exitLog();
        }
    };


    private Timer mAutoFoldSideMirror = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mAutoFoldMirrorValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD);
            mAutoFoldMirrorValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.MIRROR_AUTO_FOLD);
            onResponseTimeOver(mAutoFoldMirrorValue,
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD);

            mAutoFoldSideMirror.stop();
            playRejectionTone(mAutoFoldMirrorValue,
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_AUTO_FOLD));
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify Speed Unit value
     */
    private Timer mSpeedUnitTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mSpeedUnitValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mSpeedUnitValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.UNITS_SPEED);
            onResponseTimeOver(mSpeedUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_SPEED);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mSpeedUnitTimer.stop();
            playRejectionTone(mSpeedUnitValue, VsmServiceInterfaceConstants.Kind.UNITS_SPEED);
            notifyStatus(IpcManagerConstants.Kind.UNITS_SPEED,
                sPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED));

            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify Drowsy_Driver_Alert value
     */
    private Timer mDrowsyDriverAlertTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mDrowsyDriverAlertTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                sPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT));

            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify AutoHold value
     */
    private Timer mAutoHoldTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mAutoHoldTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO,
                sPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Backup Cam Delay value
     */
    private Timer mBacupCamDealyTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mBacupCamDealyTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                sPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify ESave value
     */
    private Timer mEsaveTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mEsaveTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.E_SAVE,
                sPropertyValueMap.get(IpcManagerConstants.Kind.E_SAVE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Ped_EM_Brk_Warn_Act value
     */
    private Timer mPedEmBrkTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPedEmBrkValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPedEmBrkValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.PED_EM_BREAK_WARN_ACT);
            onResponseTimeOver(mPedEmBrkValue, VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPedEmBrkTimer.stop();
            playRejectionTone(mPedEmBrkValue, VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Unit Set value
     */
    private Timer mUnitSetTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mUnitSetValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mUnitSetValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.UNIT_SET);
            onResponseTimeOver(mUnitSetValue, VsmServiceInterfaceConstants.Kind.UNIT_SET);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mUnitSetTimer.stop();
            playRejectionTone(mUnitSetValue, VsmServiceInterfaceConstants.Kind.UNIT_SET);
            notifyStatus(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNIT_SET));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Act_Lane_Mgt_Req value
     */
    private Timer mActLaneMgtTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mActLaneMgtTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                sPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Act_Lane_Mgt_Strength value
     */
    private Timer mActLaneMgtStrengthTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mActLaneMgtStrengthTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                sPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify HWA_WHL_VIB value
     */
    private Timer mHwaWhlVibTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mHwaWhlVibTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.HWA_WHL_VIB,
                sPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify SVC_Delay value
     */
    private Timer mSvcDelayTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mSvcDelayTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.SVC_DELAY,
                sPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify SVC_GUIDELINES value
     */
    private Timer mSvcGuidelinesTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mSvcGuidelinesTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.SVC_GUIDELINES,
                sPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Traffic_Sign_Info value
     */
    private Timer mTrafficSignInfoTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTrafficSignInfoTimer.stop();
            notifyStatus(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                sPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify traffic sign assist warning
     * value
     */
    private Timer mTrafficWarn = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTrafficWarn.stop();
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify sign capture mode value
     */
    private Timer mSignCaptureMode = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mSignCaptureMode.stop();
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .SAFETY_INTELLIGENT_SPEED_LIMITER));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify new speed zone value
     */
    private Timer mNewSpeedZone = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mNewSpeedZone.stop();
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .SAFETY_NEW_SPEED_ZONE_INDICATION));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify E Charge Soc Range speed value
     */
    private Timer mEchargeSocRange = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mEchargeSocRange.stop();
            notifyStatus(
                IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .E_CHARGE_SOC_RANGE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Greeting Light Level value
     */
    private Timer mGreetingLightLevel = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mGreetingLightLevel.stop();
            notifyStatus(
                IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .LIGHT_GREETING_LIGHTS_LEVEL));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Atl-Mid HeadlightsOffDelay value
     */
    private Timer mLightsHeadlightOffDelayTimer = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mLightsHeadlightOffDelayTimer.stop();
            notifyStatus(
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .LIGHT_HEADLIGHT_OFF_DELAY));
            TraceLog.log(Log.WARN, "VSMIPC", "HOD notify on timeout - map value : "
                + mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Headlight with Wipers value.
     */
    private Timer mHeadlampOnWithWipers = new Timer(IpcManagerConstants.ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mHeadlampOnWithWipers.stop();
            notifyStatus(
                IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .LIGHT_HEADLIGHTS_WITH_WIPERS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Engine Off Power Delay
     */
    private Timer mKeyOffPowerDelay = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mEngineOffPowerDelay = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mEngineOffPowerDelay = mUtil.getPropertyValueMap().get(
                VsmServiceInterfaceConstants
                    .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY);
            onResponseTimeOver(mEngineOffPowerDelay, VsmServiceInterfaceConstants
                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeyOffPowerDelay.stop();
            playRejectionTone(mEngineOffPowerDelay, VsmServiceInterfaceConstants.Kind
                .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY);
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Blind Spot Alert
     */
    private Timer mBlindSpotAlert = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mBlindSpotAlertValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mBlindSpotAlertValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SAFETY_BLIND_SPOT_ALERT);
            onResponseTimeOver(mBlindSpotAlertValue, VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mBlindSpotAlert.stop();
            playRejectionTone(mBlindSpotAlertValue, VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT));
            exitLog();
        }

    };


    /**
     * Member variable to hold the instance of Timer used to notify Rear Seat Alert
     */
    private Timer mRearSeatAlert = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mRearSeatAlertValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mRearSeatAlertValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.REAR_SEAT_ALERT);
            onResponseTimeOver(mRearSeatAlertValue, VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mRearSeatAlert.stop();
            playRejectionTone(mRearSeatAlertValue, VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT);
            notifyStatus(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.REAR_SEAT_ALERT));
            exitLog();
        }

    };


    /**
     * Member variable to hold the instance of Timer used to notify Trailer Length for Blind Spot Alert
     */
    private Timer mTrailerLengthBsa = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTrailerLengthBsaValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTrailerLengthBsaValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT);
            onResponseTimeOver(mTrailerLengthBsaValue,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTrailerLengthBsa.stop();
            playRejectionTone(mTrailerLengthBsaValue,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT);
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Power Side Step
     */
    private Timer mPowerSideStep = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPowerSideStepValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPowerSideStepValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SAFETY_POWER_SIDE_STEP);
            onResponseTimeOver(mPowerSideStepValue, VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPowerSideStep.stop();
            playRejectionTone(mPowerSideStepValue, VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_POWER_SIDE_STEP));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify current Trailer
     */
    private Timer mTrailerCurrent = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTrailerCurrentValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            TraceLog.log(Log.WARN, "VsmFormatter:", "Current Trailer: onTimerStart()");
            mTrailerCurrentValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.TRAILER_SETTING_CURRENT_TRAILER);
            onResponseTimeOver(mTrailerCurrentValue, VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            mTrailerCurrent.stop();
            TraceLog.log(Log.WARN, "VsmFormatter:", "Current trailer : onTimerStopped()");
            TraceLog.log(Log.WARN, "VsmFormatter:", "onTimerStopped():: Current Trailer Value:"
                + mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                .TRAILER_SETTING_CURRENT_TRAILER));
            playRejectionTone(mTrailerCurrentValue, VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER));
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Trailer Name
     */
    private Timer mTrailerName = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTrailerNameValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTrailerNameValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.TRAILER_SETTING_TRAILER_NAME);
            onResponseTimeOver(mTrailerNameValue, VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            mTrailerName.stop();
            playRejectionTone(mTrailerNameValue, VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Trailer Braking
     */
    private Timer mTrailerBraking = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTrailerBrakingValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTrailerBrakingValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.TRAILER_SETTING_BRAKING);
            onResponseTimeOver(mTrailerBrakingValue, VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            mTrailerBraking.stop();
            playRejectionTone(mTrailerBrakingValue, VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_BRAKING));
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Rain Sensor
     */
    private Timer mRainSensorSensibility = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mRainSensorValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mRainSensorValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.MIRROR_RAIN_SENSOR);
            onResponseTimeOver(mRainSensorValue, VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mRainSensorSensibility.stop();
            playRejectionTone(mRainSensorValue, VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR);
            notifyStatus(
                IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                mUtil.getPropertyValueMap().get(IpcManagerConstants.Kind
                    .MIRROR_RAIN_SENSOR));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Passive Entry Selection.
     */
    private Timer mPassiveEntrySelectionTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPassiveEntrySelectionValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPassiveEntrySelectionValue = mUtil.getPropertyValueMap().get(
                VsmServiceInterfaceConstants
                    .Kind.DOORS_PASSIVE_ENTRY_SELECTION);
            onResponseTimeOver(mPassiveEntrySelectionValue,
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPassiveEntrySelectionTimer.stop();
            playRejectionTone(mPassiveEntrySelectionValue,
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION);
            notifyStatus(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION,
                sPropertyValueMap.get(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Headlights with Wipers.
     */
    private Timer mHeadlightsWithWipersDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mHeadlightsWithWipersDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mHeadlightsWithWipersDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_HEADLIGHTS_WITH_WIPERS);
            onResponseTimeOver(mHeadlightsWithWipersDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mHeadlightsWithWipersDelayTimer.stop();
            playRejectionTone(mHeadlightsWithWipersDelayValue,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHTS_WITH_WIPERS));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Sound Horn with Lower.
     */
    private Timer mSoundHornWithLowerDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mSoundHornWithLowerDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mSoundHornWithLowerDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SUSPENSION_SOUND_HORN_WITH_LOWER);
            onResponseTimeOver(mSoundHornWithLowerDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mSoundHornWithLowerDelayTimer.stop();
            playRejectionTone(mSoundHornWithLowerDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_SOUND_HORN_WITH_LOWER));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Flash Lights with Lower.
     */
    private Timer mFlashLightsWithLowerDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFlashLightsWithLowerDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mFlashLightsWithLowerDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER);
            onResponseTimeOver(mFlashLightsWithLowerDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFlashLightsWithLowerDelayTimer.stop();
            playRejectionTone(mFlashLightsWithLowerDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_FLASH_LIGHTS_WITH_LOWER));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Display Suspension Messages.
     */
    private Timer mDisplaySuspensionMessagesDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mDisplaySuspensionMessagesDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mDisplaySuspensionMessagesDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES);
            onResponseTimeOver(mDisplaySuspensionMessagesDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mDisplaySuspensionMessagesDelayTimer.stop();
            playRejectionTone(mDisplaySuspensionMessagesDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_DISPLAY_SUSPENSION_MESSAGES));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Aero Mode.
     */
    private Timer mAeroModeDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mAeroModeDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mAeroModeDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SUSPENSION_AERO_MODE);
            onResponseTimeOver(mAeroModeDelayValue, VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mAeroModeDelayTimer.stop();
            playRejectionTone(mAeroModeDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_AERO_MODE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Tire Jack Mode.
     */
    private Timer mTireJackModeDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTireJackModeDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTireJackModeDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SUSPENSION_TIRE_JACK_MODE);
            onResponseTimeOver(mTireJackModeDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTireJackModeDelayTimer.stop();
            playRejectionTone(mTireJackModeDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_TIRE_JACK_MODE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Transport Mode.
     */
    private Timer mTransportModeDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTransportModeDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTransportModeDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SUSPENSION_TRANSPORT_MODE);
            onResponseTimeOver(mTransportModeDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTransportModeDelayTimer.stop();
            playRejectionTone(mTransportModeDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_TRANSPORT_MODE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Wheel Alignment Mode.
     */
    private Timer mWheelAlignmentModeDelayTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mWheelAlignmentModeDelayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mWheelAlignmentModeDelayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SUSPENSION_WHEEL_ALIGNMENT);
            onResponseTimeOver(mWheelAlignmentModeDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mWheelAlignmentModeDelayTimer.stop();
            playRejectionTone(mWheelAlignmentModeDelayValue,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_WHEEL_ALIGNMENT));
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify Wheel Alignment Mode.
     */

    private Timer mPrndalDisp = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mPrndalDispValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPrndalDispValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.PRNDL_DISP);
            onResponseTimeOver(mPrndalDispValue,
                VsmServiceInterfaceConstants.Kind.PRNDL_DISP);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPrndalDisp.stop();
            playRejectionTone(mPrndalDispValue,
                VsmServiceInterfaceConstants.Kind.PRNDL_DISP);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.PRNDL_DISP,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .PRNDL_DISP));
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify Easy Exit  Seat .
     */
    private Timer mEasyExitSeatTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mEasyExitSeatValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mEasyExitSeatValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.EASY_EXIT_D);
            onResponseTimeOver(mEasyExitSeatValue, VsmServiceInterfaceConstants.Kind.EASY_EXIT_D);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mEasyExitSeatTimer.stop();
            playRejectionTone(mEasyExitSeatValue, VsmServiceInterfaceConstants.Kind.EASY_EXIT_D);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .EASY_EXIT_D));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Flashlight with sliding door .
     */
    private Timer mFlashLightWithSlidingDoorTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mFlashLightWithSlidingDoor = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mFlashLightWithSlidingDoor = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR);
            onResponseTimeOver(mFlashLightWithSlidingDoor,
                VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFlashLightWithSlidingDoorTimer.stop();
            playRejectionTone(mFlashLightWithSlidingDoor,
                VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Handsfree Sliding Door .
     */
    private Timer mHandsFreeSlidingDoor = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mHandsFreeSlidingDoorValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mHandsFreeSlidingDoorValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR);
            onResponseTimeOver(mHandsFreeSlidingDoorValue,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mHandsFreeSlidingDoor.stop();
            playRejectionTone(mHandsFreeSlidingDoorValue,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_HANDS_FREE_POWER_SLIDING_DOOR));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Sliding Door Alert .
     */
    private Timer mSlidingDoorAlert = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mSlidingDoorAlertValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mSlidingDoorAlertValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.DOORS_SLIDING_DOOR_ALERT);
            onResponseTimeOver(mSlidingDoorAlertValue,
                VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mSlidingDoorAlert.stop();
            playRejectionTone(mSlidingDoorAlertValue,
                VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SLIDING_DOOR_ALERT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Third row power lock .
     */
    private Timer mThirdRowPowerLock = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mThirdRowPowerLockValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mThirdRowPowerLockValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.THIRD_ROW_POWER_LKT);
            onResponseTimeOver(mThirdRowPowerLockValue,
                VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mThirdRowPowerLock.stop();
            playRejectionTone(mThirdRowPowerLockValue,
                VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .THIRD_ROW_POWER_LKT));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Safety hill start assist value
     */
    private Timer mHillStartAssistTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mHillStartAssistValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mHillStartAssistValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.SAFETY_HILL_START_ASSIST);
            onResponseTimeOver(mHillStartAssistValue,
                VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mHillStartAssistTimer.stop();
            playRejectionTone(mHillStartAssistValue,
                VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST);
            notifyStatus(
                IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                sPropertyValueMap.get(IpcManagerConstants.Kind
                    .SAFETY_HILL_START_ASSIST));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Tire Fill assist value
     */
    private Timer mTireFillAlertTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {
        int mTireFillAlertValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mTireFillAlertValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                .Kind.TIRE_FILL_ALERT);
            onResponseTimeOver(mTireFillAlertValue, VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mTireFillAlertTimer.stop();
            playRejectionTone(mTireFillAlertValue, VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT);
            notifyStatus(IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT));

            exitLog();
        }
    };

    private Timer mClearTpmSignalAcknowledgementTimer = new Timer(VehicleServiceConstants.ACK_TIMEOUT) {

        @Override
        public void onTimerStart() {
            entryLog();
            TraceLog.log(Log.INFO, "VsmFormatter: ",
                "mClearTpmSignalAcknowledgementTimer timer started");
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mClearTpmSignalAcknowledgementTimer.stop();
            TraceLog.log(Log.INFO, "VsmFormatter: ",
                "mClearTpmSignalAcknowledgementTimer timer stopped");
            exitLog();
        }
    };

    /**
     * Member variable to store instance of DDService Listener.
     */
    private IDdServiceListener mDdServiceListener = new IDdServiceListener() {
        @Override
        public void onJudgementValueReceived(int judgementType, int value) {
            if (judgementType == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE_VSM_3,
                    value);
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3, value);
                notifyStatus(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                    value);
                TraceLog.log(Log.INFO, "VsmFormatter:",
                    "DD judgement3" + value);
                driverDistraction();
                updateStfaViewInDrawer();
                if (mReceiptNumber != VehicleServiceConstants.DEFAULT_INT_VALUE
                    && (mPopupFeatureId == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE
                    || mPopupFeatureId == VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE
                    || mPopupFeatureId == VsmServiceInterfaceConstants.Kind.KEY_SENSE)) {
                    mPopupControlManager.cancel(mReceiptNumber, false);
                    mReceiptNumber = VehicleServiceConstants.DEFAULT_INT_VALUE;
                    mPopupFeatureId = VehicleServiceConstants.DEFAULT_INT_VALUE;
                }

            } else if (judgementType == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE_VSM_5,
                    value);
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4, value);
                notifyStatus(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
                    value);
                TraceLog.log(Log.INFO, "VsmFormatter:",
                    "DD judgement4" + value);
                driverDistraction();
            } else if (judgementType == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_DRIVERDISTRACTION_JUDGMENTTYPE1,
                    value);
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1, value);
                notifyStatus(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,
                    value);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "IDdServiceListener NOT EXPECTED VALUE : " + judgementType);
            }
        }
    };

    /**
     * Member variable to store instance of IIsm Listener.
     */
    private IIsmListener mIIsmListener = new IIsmListener() {
        @Override
        public void onIsStateChange(int kind, int state) {
            notifyStatus(kind, state);
        }
    };

    /**
     * @brief Instance of IVehicleCfgServiceListener.
     **/
    private IVehicleCfgServiceListener mVehicleCfgServiceListener = new IVehicleCfgServiceListener() {

        /**
         * @brief Interface to notify the received config value.
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(String configConstant, int value) {
            entryLog();
            exitLog();
        }

        /**
         * @brief Interface to notify the received config value.
         * @param kind : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(int kind, int value) {
            entryLog();
            sPropertyValueMap.put(kind, value);
            if (kind == VsmServiceInterfaceConstants.Kind.TRIP_AVAILABILITY) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.TRIP_AVAILABILITY,
                    value);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NOTIFY_BRAND_CONFIG,
                    value);
            } else if (kind == VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2,
                    value);
            } else if (kind == VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE,
                    value);
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "Kind VALUE : " + kind);
            }
            exitLog();
        }

        /**
         * @brief Interface to notify the received config value.
         * @param configConstant : Config constant.
         * @param value : Config value.
         */
        @Override
        public void onConfigValueReceived(String configConstant, String value) {
            entryLog();
            exitLog();
        }
    };

    /**
     * Instance of IVehicleCpuComServiceListener.
     */
    private IVehicleCpuComServiceListener mVehicleCpuComServiceListener = new IVehicleCpuComServiceListener() {
        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, boolean value) {
            entryLog();
            if (kind == VsmServiceConstants.VsmCpuComKindConstants.WORKING_CONDITION) {
                setmPreviousSpeed(VsmServiceInterfaceConstants.INVALID_VALUE);
                if (value) {
                    mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
                    mEpbWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
                    mUtil.setmIsIgnitionPopupShowing(VsmServiceInterfaceConstants.IgnOffPopUp
                            .HIDE_IGN_ON_POPUP);
                    mPopupControlManager.dismissIgnOffPopup();
                    if (mIsIgnitionOff) {
                        mIsIgnitionOff = false;
                        handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION,
                            mEpbWorkingModeStatus);
                    }
                } else {
                    mIsIgnitionOff = true;
                    mIsIpcSetting2Received = false;
                    mIsIpcSetting3Received = false;
                    mIsIpcSetting4Received = false;
                    mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
                    mEpbWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
                    closeKeySenseLockoutPopup();
                }

                SettingDataSource.getInstance().updateWorkingCondition(mWorkingModeStatus);

                int previousWorkingModeStatus = VsmServiceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION);
                if (previousWorkingModeStatus != mWorkingModeStatus) {
                    updateStfaViewInDrawer();
                }
                notifyStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION,
                    mWorkingModeStatus);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NOTIFY_WORKING_CONDITION,
                    mWorkingModeStatus);

                notifyStatus(VsmServiceInterfaceConstants.Kind.EPB_WORKING_CONDITION,
                    mEpbWorkingModeStatus);

                SettingDataSource.getInstance().updateEpbWorkingCondition(mEpbWorkingModeStatus);
                if (!mUtil.isPNetArchitecture()) {
                    sendTelematic2Req();
                    sendTelematic3Req();
                    sendTelematic4Req();
                }
            } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.POWER_LEVEL_WORKING_CONDITION) {
                if (value) {
                    mPowerLevelWorkingModeStatus =
                        VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
                } else {
                    mPowerLevelWorkingModeStatus =
                        VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
                }
                notifyStatus(VsmServiceInterfaceConstants.Kind.POWER_LEVEL_WORKING_CONDITION,
                    mPowerLevelWorkingModeStatus);
                SettingDataSource.getInstance().updatePowerLevelWorkingCondition(mPowerLevelWorkingModeStatus);
            } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.TRAILER_WORKING_CONDITION) {
                if (value) {
                    mTrailerWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
                } else {
                    mTrailerWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
                }
                int previousTrailerWorkingStatus = VsmServiceManager.getInstance()
                        .getStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION);
                if (previousTrailerWorkingStatus != mTrailerWorkingModeStatus) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_TRAILER_TIRE_PRESSURE_WORKING_CONDITION,
                            mTrailerWorkingModeStatus);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "IVehicleCpuComServiceListener notifyData kind : " + kind);
            }
            exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, int value) {
            entryLog();
            exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, String[] value) {
            entryLog();
            exitLog();
        }

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : CpuCom data.
         */
        @Override
        public void notifyData(int kind, byte[] value) {
            entryLog();
            if (kind != VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_CPUCOM_NOTIFY_ALL_STATUS_KIND,
                    kind);
            }
            if (value != null) {
                if (mUtil.isPNetArchitecture()) {
                    if (kind == VehicleControlServiceConstants.ControlsCpuComKindConstants.GW_C_I_13_SETTING_STATUS) {
                        mStfaEnabledFaultStatus = value[VsmServiceConstants.DEFAULT_SETTING_VALUE_INDEX_THIRD];
                        updateStfaViewInDrawer();
                        updateGwCI13Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.BSM_A1_STATUS) {
                        updateBlindSpotStatus(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CBC_CFG1_STATUS) {
                        updateCbcCfg1Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CBC_I1_STATUS) {
                        updateCbcI1Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CBC_I6_STATUS) {
                        updateCbcI6Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CSWM_A1_STATUS) {
                        updateCswmA1Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.DCM_D_MSG_STATUS) {
                        updateDcmDMsgStatus(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.MSM_A1_STATUS) {
                        updateMsmA1Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.PSSM_A1_STATUS) {
                        updatePowerSideStepStatus(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.RFHUB_A2_STATUS) {
                        updateRfhubA2Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I2_STATUS) {
                        updateGwLinCI2Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I3_STATUS) {
                        updateGwLinCI3Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I5_STATUS) {
                        updateGwLinCI5Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_C_I2_STATUS) {
                        updateGwcI2Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_C_I3_STATUS) {
                        updateGwcI3Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_C_I7_STATUS) {
                        updateGwcI7Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_C_I9_STATUS) {
                        updateGwcI9Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.TPM_A6_STATUS) {
                        updateTpmA6Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.FSM_A1) {
                        Log.d("VSMFormatter", "notify FSM_A1");
                        updateFsmA1Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_C1_STATUS) {
                        TraceLog.log(Log.WARN, "GW_C1_STATUS", "Speed : " + value);
                        setVehicleSpeed(value);
                        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NOTIFY_VEHICLE_SPEED,
                                "notify vehicle speed:" + mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind
                                                .VEHICLE_INFO_SPEED_VSO));
                        if (getmPreviousSpeed() == VsmServiceInterfaceConstants.INVALID_VALUE) {
                            if (mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                                >= VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                setmPreviousSpeed(VehicleServiceConstants.INITIAL_VALUE_ONE);
                                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed(1)");
                                notifyStatus(
                                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                                handleDriverDistarctionOnTirePressure();
                            } else {
                                setmPreviousSpeed(VsmServiceInterfaceConstants.INITIAL_VALUE);
                                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed(0) ");
                                notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                            }
                        } else if (getmPreviousSpeed() == VehicleServiceConstants.INITIAL_VALUE_ONE) {
                            if (mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                                >= VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed +speed>=th+previous=1 ");
                            } else {
                                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed +speed<th+previous=1 ");
                                notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                                setmPreviousSpeed(VsmServiceInterfaceConstants.INITIAL_VALUE);
                            }
                        } else if (getmPreviousSpeed() == VsmServiceInterfaceConstants.INITIAL_VALUE) {
                            if (mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                                >= VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH) {
                                TraceLog.log(Log.INFO, "VSM formatter", "setpreviousspeed +speed<th+previous=0 ");
                                notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                                    mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                                setmPreviousSpeed(VehicleServiceConstants.INITIAL_VALUE_ONE);
                                handleDriverDistarctionOnTirePressure();
                            } else {
                                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed +speed<th+previous=0 ");
                            }
                        } else {
                            TraceLog.log(Log.WARN, "VsmFormatter:", " previous speed:null" + getmPreviousSpeed());
                        }
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CBC_I4) {
                        TraceLog.log(Log.WARN, "Key_sense",
                            "Teen Key:Notification" + value[VsmServiceInterfaceConstants.FIRST_INDEX]);
                        int teenKeyPrsnt = (int) value[VsmServiceInterfaceConstants.FIRST_INDEX];
                        sPropertyValueMap.put(VsmServiceInterfaceConstants
                            .Kind.KEY_SENSE_TEEN_KEY_PRESENCE, teenKeyPrsnt);
                        notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE, teenKeyPrsnt);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.PLG_A1_STATUS) {
                        updatePlgA1Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.GW_LIN_C_I4_STATUS) {
                        updateGwLinCI4Status(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CBC_VEHICLE_STATUS) {
                        updateCbcVehicleStatus(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.CBC_VTA) {
                        updateCbcVtaStatus(value);
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "notify CpuCom Data : " + kind);
                    }
                } else {
                    if (kind == VsmServiceConstants.VsmCpuComKindConstants.INTERACTION_STATUS) {
                        setInteractionCommand(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.EPB_MAINTENANCE_MODE) {
                        extractingEpbModeData(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.VEHICLE_SPEED_INFO_STATUS) {
                        setVehicleSpeedInfoCommand(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS) {
                        setSetting2Command(value);
                        mIsIpcSetting2Received = true;
                        sendTelematic2Req();
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS) {
                        setSetting3Command(value);
                        mIsIpcSetting3Received = true;
                        sendTelematic3Req();
                    } else if (kind == VsmServiceConstants
                        .VsmCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS) {
                        setSetting4Command(value);
                        mIsIpcSetting4Received = true;
                        sendTelematic4Req();
                    } else if (kind == VehicleControlServiceConstants
                        .ControlsCpuComKindConstants.GW_B_1_SETTING_STATUS) {
                        mStfaEnabledFaultStatus = value[INITIAL_VALUE];
                        updateStfaViewInDrawer();
                    } else if (kind == VsmServiceConstants
                        .VsmCpuComKindConstants.TRAILER_LENGTH_CONNECTION_STATUS) {
                        updateTrailerLengthConnectionStatus(value);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.ADAS_FD_HMI_STATUS) {
                        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                                .BLIND_SPOT_ALERT_WARNING_POPUP, (int) value[INITIAL_INDEX]);
                    } else if (kind == VsmServiceConstants.VsmCpuComKindConstants.TPM_A6_STATUS) {
                        if (mUtil.isDT25()) {
                            updateTpmA6Status(value);
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "notify CpuCom Data : " + kind);
                    }
                }
            }
            exitLog();
        }

    };

    /**
     * Instance of IIpcInterfaceManagerListener.
     */
    private IIpcInterfaceManagerListener mIpcInterfaceManagerListener = new IIpcInterfaceManagerListener() {

        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         */
        @Override
        public void notifyData(int kind, int value) {
            entryLog();
            Integer[] kindValue = new Integer[]{kind, value};
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "VS_NOTIFY_DATA " + "KIND:" + kind
                    + "VALUE:" + value);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IPC_NOTIFY_STATUS, kindValue);
            if (mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                return;
            }
            if (value != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                    && kind != VsmServiceInterfaceConstants.Kind.SETTING_ERR_POPUP) {
                int vehicleModel = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IPC_NOTIFY_STATUS_VEHICLE_MODEL, vehicleModel);
                if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                    sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, value);
                } else if (mUtil.isTelematicResponse(kind)) {
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        if (kind != VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY) {
                            if (mUtil.isIpcVehicleSetup2Kind(kind)) {
                                if (mUtil.isWL23() || mUtil.isDT25()) {
                                    mSettingWl23Data.setData(kind, value);
                                    sPropertyValueMap.put(kind, value);
                                }
                            } else if (mUtil.isDT25() && mUtil.isIpcVehicleSetup2Kind(kind)) {
                                mSettingWl23Data.setData(kind, value);
                                sPropertyValueMap.put(kind, value);
                            } else if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER
                                    || kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME
                                    || kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING) {
                                int currentTrailer = mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER);

                                if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME) {
                                    if (value != TrailerSettingsTrailerNameDT25.GOOSE
                                            && value != TrailerSettingsTrailerNameDT25.FIFTH) {
                                        String key = VehicleServiceConstants.CURRENT_TRAILER_NAME + currentTrailer;
                                        saveTrailerValuesInSharPref(key, value, currentTrailer);
                                        mSettingWlData.setData(kind, value);
                                    }
                                } else {
                                    mSettingWlData.setData(kind, value);
                                }
                                if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                                    Util.saveTrailerCurrentValueToSharedPreference(mContext,
                                            VehicleServiceConstants.CURRENT_TRAILER,
                                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                                    .TRAILER_SETTING_CURRENT_TRAILER));
                                }
                                if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING) {
                                    String key = VehicleServiceConstants.CURRENT_TRAILER_BRAKE + currentTrailer;
                                    saveTrailerValuesInSharPref(key, value, currentTrailer);
                                }
                                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants
                                        .Kind.TRAILER_MAIN_SETTING, kind, (byte) value);
                            } else {
                                if (kind == VsmServiceInterfaceConstants.Kind.UNITS_SPEED) {
                                    ////notify TSI when Speed unit change
                                    if (value == VehicleServiceConstants.INITIAL_VALUE_ONE) {
                                        notifyStatus(
                                                VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                                                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                                        .TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23));
                                    } else if (value == VehicleServiceConstants.INITIAL_VALUE) {
                                        notifyStatus(
                                                VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                                                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                                        .TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23));
                                    } else {
                                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                                "units speed value : " + value);
                                    }

                                }
                                mSettingWlData.setData(kind, value);
                            }
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY kind excluded : " + value);
                        }
                    } else {
                        mSettingData.setData(kind, value);
                    }
                } else if (mUtil.isTelematicResponse2(kind)) {
                    mSetting2Data.setData(kind, value);
                } else if (mUtil.isTelematicResponse3(kind)) {
                    mSetting3Data.setData(kind, value);
                } else if (mUtil.isTelematicResponse4(kind)) {
                    mSetting4Data.setData(kind, value);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "Telematic response NOT EXPECTED VALUE : " + kind);
                }

                mUtil.getVehicleServicePropertyConstant(kind, (byte) value);

                if (kind == VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY) {

                    notifyStatus(VsmServiceInterfaceConstants.Kind
                            .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
                    notifyStatus(VsmServiceInterfaceConstants.Kind
                            .FORWARD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                    .FORWARD_COLLISION_SENSITIVITY));

                    insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                                    .Kind.FORWARD_COLLISION_WARNING));
                    insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
                } else if (kind == VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23) {
                    if (mUtil.isWL23() || mUtil.isDT25()) {
                        notifyStatus(kind, mUtil.getPropertyValueMap().get(kind));

                    }
                } else if (kind == VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23
                        || kind == VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23) {
                    if (mUtil.isWL23() || mUtil.isDT25()) {
                        if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .UNITS_SPEED) == VehicleServiceConstants.SpeedUnitWlId.KPH) {
                            notifyStatus(
                                    VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                                    sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                            .TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23));
                        } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .UNITS_SPEED) == VehicleServiceConstants.SpeedUnitWlId.MPH) {
                            notifyStatus(
                                    VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                                    sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                            .TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23));
                        } else {
                            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                    "WL23 speed Unit id : " + mUtil.getPropertyValueMap()
                                            .get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED));
                        }

                    }
                } else if ((mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                        || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.D_UV)
                        && (kind == VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT)) {
                    if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .FORWARD_COLLISION_WARNING) != VehicleServiceConstants.ForwardCollisionWarningId.OFF) {
                        notifyStatus(kind, mUtil.getPropertyValueMap().get(kind));
                    } else if (kind == VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY) {
                        if (!mLightsHeadlightOffDelayTimer.isRunning()) {
                            notifyStatus(kind, mUtil.getPropertyValueMap().get(kind));
                            TraceLog.log(Log.WARN, "VSMIPC", "HOD notify timer not running - map value : "
                                    + mUtil.getPropertyValueMap().get(kind));
                        }
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "kind : " + kind);
                    }
                } else if (kind == VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER && mUtil.isDT25()) {
                    sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, value);
                    insertDataToProfileDb(kind, value);
                    mSettingWl23Data.setData(kind, value);
                } else {

                    if (kind != VsmServiceInterfaceConstants.Kind.GEOLOCATION
                            && kind != VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE
                            && kind != VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME
                            && kind != VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME
                            && kind != VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE
                            && kind != VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE
                            && kind != VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND
                            && kind != VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME
                            && kind != VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME
                            && kind != VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE
                            && kind != VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME
                            && (mUtil.isDT25() && kind != VsmServiceInterfaceConstants
                            .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
                        notifyStatus(kind, mUtil.getPropertyValueMap().get(kind));
                    }

                    if (kind == VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK) {
                        notifyStatus(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                        .LIGHT_FLASH_LIGHTS_WITH_LOCK));
                    } else if (kind == VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING) {
                        notifyStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                        .SAFETY_LANE_SENSE_WARNING));
                    } else if (kind == VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH) {
                        notifyStatus(VsmServiceInterfaceConstants
                                        .Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                        .SAFETY_LANE_SENSE_STRENGTH));
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "" + " kind :" + kind);
                    }
                    if (kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME
                            || kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME
                            || kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE
                            || kind == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24
                            || kind == VsmServiceInterfaceConstants.Kind.GEOLOCATION
                            || kind == VsmServiceInterfaceConstants.Kind.RESET_TRIP_A
                            || kind == VsmServiceInterfaceConstants.Kind.RESET_TRIP_B
                            || kind == VsmServiceInterfaceConstants.Kind.LANGUAGE
                            || kind == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE
                            || kind == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME) {
                        TraceLog.log("Not required to store data in profile DB");
                    } else {
                        insertDataToProfileDb(kind, mUtil.getPropertyValueMap().get(kind));
                    }
                }
            } else if (kind == VsmServiceInterfaceConstants.Kind.SETTING_ERR_POPUP) {
                if (TripServiceManager.getInstance().isTripResetOngoing()) {
                    TripServiceManager.getInstance().notifyTelematicAck(value);
                } else {
                    notifyStatus(kind, value);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "VsmServiceInterfaceConstants NOT EXPECTED VALUE : " + kind);
            }
            exitLog();
        }


        /**
         * @brief Interface to notify data.
         * @param kind : Kind Constant
         * @param value : Telematic data.
         */
        @Override
        public void notifyData(int kind, byte[] value) {
            entryLog();
            if (value.length != 0) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IPC_NOTIFY_ALL_STATUS_KIND, kind);
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "VS_NOTIFY_DATA_ARRAY mIpcInterfaceManagerListener "
                        + "KIND:" + kind
                        + "VALUE:" + byteArrayToHex(value));
                if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS) {
                    setSettingCommand(value);
                    if (mPersonalAccountSettingsManager.getIsWaitForTelematic2Ack()) {
                        mPersonalAccountSettingsManager.sendTelematic2Request();
                        mPersonalAccountSettingsManager.startTelematic3SettingTimer();
                    }
                } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS) {
                    setSetting2Command(value);
                    TraceLog.log(Log.WARN, "VSMIPC", "setSetting2Command: notifyData IPC " + Arrays.toString(value));
                    if (mPersonalAccountSettingsManager.getIsWaitForTelematic3Ack()) {
                        mPersonalAccountSettingsManager.sendTelematic3Request();
                        mPersonalAccountSettingsManager.startTelematic4SettingTimer();
                    }
                } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL) {
                    setSettingWlCommand(value);
                    TraceLog.log(Log.INFO, "VSMIPC", "setSettingWlCommand: from IPC " + Arrays.toString(value));
                    if (mPersonalAccountSettingsManager.getIsWaitForTelematicFd1Ack()) {
                        mPersonalAccountSettingsManager.sendTelematicFd1Request();
                    }
                } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS) {
                    setSetting3Command(value);
                    TraceLog.log(Log.WARN, "VSMIPC", "setSetting3Command: from IPC " + Arrays.toString(value));
                    if (mPersonalAccountSettingsManager.getIsWaitForTelematic4Ack()) {
                        mPersonalAccountSettingsManager.sendTelematic4Request();
                    }
                } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS) {
                    setSetting4Command(value);
                } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23) {
                    if (mUtil.isWL23() || mUtil.isDT25()) {
                        setSettingWl23Command(value);
                    }
                }  else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "notify Telematic Data " + kind);
                }
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of IPopupControlListener.
     */
    private IPopupControlListener mPopupControlListener = new IPopupControlListener() {
        /**
         * @brief Interface to notify on popup state change.
         * @param displayStatus : Display status
         * @param extInfo : Exit Information
         * @param receiptNumber : Receipt Number.
         */
        @Override
        public void onPopupStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            entryLog();
            if (displayStatus == VehicleServiceConstants.DISPLAY_STATUS_DISPOSE) {
                mReceiptNumber = VehicleServiceConstants.DEFAULT_INT_VALUE;
                mPopupFeatureId = VehicleServiceConstants.DEFAULT_INT_VALUE;
            }

            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_INSIDE_ONSTATECHANGED_RECEIPT_NO, receiptNumber);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_INSIDE_ONSTATECHANGED, displayStatus);
            exitLog();
        }

    };

    /**
     * Instance of IVehiclePwrServiceListener.
     */
    private IVehiclePwrServiceListener mVehiclePwrServiceListener = new IVehiclePwrServiceListener() {
        /**
         * @brief Interface to notify App Start notification.
         */
        @Override
        public void notifyAppStart() {
            entryLog();
            TraceLog.log(Log.INFO, TAG, "VehiclePwrServiceListener  notifyAppStart received  in VsmFormatter");
            mLoggerInstance.info(VehicleServiceLogId.VSM_APP_START_RECEIVED);
            mVehiclePwrManager.notifyStartComplete();
            mVehicleCpuComManager.getVsmNotification();
            exitLog();
        }

        /**
         * @brief Interface to notify App Restart notification.
         */
        @Override
        public void notifyAppRestart() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.VSM_APP_RESTART_RECEIVED);
            mVehicleCpuComManager.getVsmNotification();
            exitLog();
        }

        /**
         * @brief Interface to notify App Stop notification.
         */
        @Override
        public void notifyAppStop() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.VSM_APP_STOP_RECEIVED);
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

        /**
         * @brief Interface to notify App Resume notification.
         */
        @Override
        public void notifyAppResume() {
            entryLog();
            mLoggerInstance.info(VehicleServiceLogId.VSM_APP_RESUME_RECEIVED);
            mVehicleCpuComManager.getVsmNotification();
            exitLog();
        }
    };

    /**
     * @brief VsmFormatter default constructor
     */
    public VsmFormatter() {
        entryLog();
        sPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();
        //initialized Vehicle Model Value which will be replaced after getting value from
        // VehicleConfigService
        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
            VsmServiceInterfaceConstants.VehicleModel.TORO);
        mPersonalAccountSettingsManager
            = PersonalAccountSettingsManager.getInstance();
        mPersonalAccountCloudDataManager
                = PersonalAccountCloudDataManager.getInstance();
        mAudioControlManager = AudioControlManager.getInstance();
        mPopupControlManager = PopupControlManager.getInstance();
        mVehicleCfgManager = VehicleCfgManager.getInstance();
        mVehiclePwrManager = VehiclePwrManager.getInstance();
        mVehicleCpuComManager = VehicleCpuComManager.getInstance();
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mIsmManager = IsmManager.getInstance();
        mDdControlManager = DdControlManager.getInstance();
        mEpbPopupControlManager = EpbPopupControlManager.getInstance();
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        exitLog();
    }

    /**
     * @brief Method to dismiss popup when driver distraction
     */
    private void driverDistraction() {
        if (mKeysenseReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            try {
                PopupManager.getInstance().cancel(mKeysenseReceiptNumber, true);
            } catch (RemoteException e) {
                TraceLog.log(Log.INFO, KEYSENSE_TAG, "Popup cancel exception " + e);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "no driverDistraction");
        }
    }

    /**
     * @brief : This method is used to handle driver distarction when delete tire pressure popup is active.
     */
    private void handleDriverDistarctionOnTirePressure() {
        TraceLog.log(Log.INFO, "VsmFormatter:",
            "handleDriverDistarctionOnTirePressure() methiod invked..");
        if (null != mPopupControlManager) {
            mPopupControlManager.dismissTrailerTirePressureCancelPopup();
        }
    }

    /**
     * @return int flag value corresponding to speed
     * @brief To get previous speed  change status
     */
    public int getmPreviousSpeed() {
        return mPreviousSpeed;
    }

    /**
     * @brief To set flag value corresponding to speed
     */
    public void setmPreviousSpeed(int mPreviousSpeed) {
        this.mPreviousSpeed = mPreviousSpeed;
    }


    /**
     * @param drawable : drawable resource
     * @return Icon : for the resource.
     * @brief Method to get icon from drawable.
     */
    public static Icon getIconFromDrawable(Drawable drawable) {
        TraceLog.entryLog();
        Bitmap bitmap = null;
        if (drawable instanceof BitmapDrawable) {
            bitmap = ((BitmapDrawable) drawable).getBitmap();
        } else if (drawable instanceof LayerDrawable) {
            LayerDrawable layerDrawable = (LayerDrawable) drawable;
            final int width = layerDrawable.getIntrinsicWidth();
            final int height = layerDrawable.getIntrinsicHeight();
            bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            layerDrawable.setBounds(0, 0, width, height);
            layerDrawable.draw(new Canvas(bitmap));
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "getIconFromDrawable NOT EXPECTED VALUE : " + drawable);
        }
        Icon icon = null;
        if (bitmap != null) {
            icon = Icon.createWithBitmap(bitmap);
        }
        TraceLog.exitLog();
        return icon;
    }

    /**
     * @param title         : popup title.
     * @param content       : popup content.
     * @param popUpType     : popup type.
     * @param popUpPriority : popUp Priority.
     * @param popUpTimeout  : popUp Timeout.
     * @brief Method to create remote view and show Popup.
     */
    public void showPopup(int popUpId, String title, String content, int popUpType, int popUpPriority,
                          int popUpTimeout) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSM_SHOW_POPUP_ID,
            popUpId);
        if (popUpType == VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP) {
            RemoteViews views;
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup_with_one_message);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup);
            }

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message1,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);

            String buttonYes = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_YES);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonYes);
            String buttonNo = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_NO);
            views.setCharSequence(R.id.button_two,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonNo);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CANCEL_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntent2);

            final Intent onClickIntent3 = mPopupControlManager.createIntent();
            onClickIntent3.setClass(mContext, PopupReceiver.class);
            onClickIntent3.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent3, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                .setDisplayTime(popUpTimeout).setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            intentList.add(onClickIntent3);

            int mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mLoggerInstance.info(VehicleServiceLogId
                .VSM_FORMAT_3_BUTTON_SHOW_POPUP_RECEIPT_NUMBER, mReceiptNumber);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }

        } else if (popUpType == VehicleServiceConstants.PopupType.BASIC_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_without_close);

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                .setDisplayTime(popUpTimeout).setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mLoggerInstance.info(VehicleServiceLogId
                .VSM_FORMAT_SHOW_POPUP_RECEIPT_NUMBER, mReceiptNumber);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }

        } else if (popUpType == VehicleServiceConstants.PopupType.IGN_OFF_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.no_button_popup);
            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(popUpTimeout).setContent(views)
                .setUserOperation(true);

            mPopupControlManager.resetIgnOffPopup();
            mPopupControlManager.show(popUpId, reqInfo);

        } else if (popUpType == VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                && title == VsmServiceConstants.BLANK_STRING) {
                views.setInt(R.id.driver_line, "setBackgroundResource", VehicleServiceConstants.INITIAL_VALUE);
            }
            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            if (popUpId == VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF) {
                onClickIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, VehicleServiceConstants
                        .PopUpId.CANCELABLE_IGN_OFF);
                onClickIntent.setAction(VehicleServiceConstants.PopupAction.BUTTON1_ACTION);
            } else {
                onClickIntent.setAction(Intent.ACTION_SEND);
            }
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            if (popUpId == VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF) {
                onClickIntent2.putExtra(INTENT_EXTRA_POPUP_ID_KEY, VehicleServiceConstants
                        .PopUpId.CANCELABLE_IGN_OFF);
                onClickIntent2.setAction(VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION);
            } else {
                onClickIntent2.setAction(Intent.ACTION_SEND);
            }
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            if (popUpId == VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF) {
                reqInfo.setShowPriority(popUpPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(popUpTimeout).setContent(views)
                        .setUserOperation(true);
            } else {
                reqInfo.setShowPriority(popUpPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                        .setDisplayTime(popUpTimeout).setContent(views)
                        .setUserOperation(true);
            }

            int[] ids = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);
            if (popUpId == VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF) {
                reqInfo.setCanceledOnTouchOutside(false);
            } else {
                reqInfo.setCanceledOnTouchOutside(true);
            }

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mReceiptNumber);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        } else if (popUpType == VehicleServiceConstants.PopupType.INFORMATION_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_3);
            setRemoteViewText(views, content);
            setRemoteImageBackground(views);
            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext.getApplicationContext(), PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                mPendingIntentReqId++, onClickIntent, PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(VehicleServiceConstants.SETTING_SAVED_POPUP_PRIORITY)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(VehicleServiceConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);

            int[] buttonIds = {R.id.image_view_icon_close};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(new Point(X_POSITION, Y_POSITION), true);
            reqInfo.setCanceledOnTouchOutside(true);
            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mSettingSavedPopupTimeoutHandler.removeCallbacks(mSettingSavedPopupTimeoutRunnable);
            mSettingSavedPopupTimeoutHandler.postDelayed(mSettingSavedPopupTimeoutRunnable,
                VehicleServiceConstants.SETTING_SAVED_POPUP_TIMEOUT);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(onClickIntent, mReceiptNumber);
            }

        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "showPopup NOT EXPECTED VALUE : " + popUpType);
        }
        exitLog();
    }

    /**
     * @param remoteViews : Instance of RemoteViews
     * @brief Method to set popup view text.
     */
    private void setRemoteViewText(RemoteViews remoteViews, String content) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            remoteViews.setTextViewText(R.id.text_view_one, content);
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, REMOTE_VIEW_NULL);
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, REMOTE_VIEW_NULL);
        }
        TraceLog.exitLog();

    }

    /**
     * @param remoteViews : Instance of RemoteViews.
     * @brief Method to set popup view images.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            int close = mContext.getResources().getIdentifier(VehicleServiceConstants.IC_POPUP_CLOSE,
                "drawable", "hmi.common.resources");
            remoteViews.setImageViewResource(R.id.image_view_icon_close, close);
            int check = mContext.getResources().getIdentifier(VehicleServiceConstants.IC_POPUP_SUCCESS,
                "drawable", "hmi.common.resources");
            remoteViews.setImageViewResource(R.id.image_view_icon, check);
        } else {
            TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, REMOTE_VIEW_NULL);
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, REMOTE_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @param toneType : Type of tone to be played.
     * @brief This method is called to play confirmation tone based on the tone type.
     */
    public void playConfirmationTone(int toneType) {
        entryLog();
        mAudioControlManager.playConfirmationTone(toneType);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "VS ConfirmationTone played:" + toneType);
        exitLog();
    }

    /**
     * @brief Method to set application context and registering to CpuCom Binder Listener.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        mContext = context;
        subscribeVehiclePwrListener();
        subscribePopupControlListener();
        subscribeCpuComListener();
        subscribeDdListener();
        subscribeVehicleCfgListener();
        registerIsmListener();

        SettingDataSource.getInstance().setPropertyValueMap(sPropertyValueMap);
        mPersonalAccountSettingsManager.addPersonalAccountListener(this);
        mPersonalAccountCloudDataManager.addPersonalAccountCloudDataListener(this);

        //TODO : need to add condition - not PNet Architecture or Vehicle Model 637MCA

        mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
        mIpcInterfaceManager.bindIpcManagerService(mContext);

        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mApplicationSupportManager = ApplicationSupportManager.getInstance();
        mApplicationSupportManager.setContext(mContext);

        addPopupShowList();
        exitLog();
    }

    /**
     * @brief Interface to subscribe for VehiclePwrManager notification.
     */
    @Override
    public void subscribeVehiclePwrListener() {
        entryLog();
        mVehiclePwrManager.subscribeVehiclePwrManager(mVehiclePwrServiceListener);
        exitLog();
    }

    /**
     * @brief Interface to subscribe for the notification related to PopupControlManager.
     */
    @Override
    public void subscribePopupControlListener() {
        entryLog();
        mPopupControlManager.subscribePopupControlListener(mPopupControlListener);
        exitLog();
    }

    /**
     * @brief This method subscribe to the listeners of VehicleCpuComService.
     */
    @Override
    public void subscribeCpuComListener() {
        entryLog();
        mVehicleCpuComManager.subscribeVehicleCpuComListener(mVehicleCpuComServiceListener);
        exitLog();
    }

    /**
     * @brief This method subscribe to the listeners of VehicleCfgManager.
     */
    @Override
    public void subscribeVehicleCfgListener() {
        entryLog();
        mVehicleCfgManager.subscribeCfgListener(mVehicleCfgServiceListener);
        exitLog();
    }

    /**
     * @brief Interface to subscribe for Dd manager notification.
     */
    @Override
    public void subscribeDdListener() {
        entryLog();
        mDdControlManager.subscribeDdListener(mDdServiceListener);
        exitLog();
    }

    /**
     * @param status new status value.
     * @brief Method to update the MaintenanceMode status if the vehicle type is
     *     G_CHEROKEE , Then it will update the value.
     */
    @Override
    public void setMaintenanceMode(int status) {

        setDataBasedOnVehicleModel(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE,
            VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);


        TraceLog.log(TAG, " Epb setMaintenanceMode : status " + status);
        sendCfgRequest(VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE, status);

        if (status == VsmServiceInterfaceConstants.FIRST_INDEX) {
            mEpbMaintenanceModeTimer.start();
        } else {
            TraceLog.log(TAG, " Epb setMaintenanceModeTimer not started ");
        }

    }

    /**
     * @brief Interface to subscribe for Dd manager notification.
     */
    public void registerIsmListener() {
        entryLog();
        mIsmManager.registerIsmListener(mIIsmListener);
        exitLog();
    }

    /**
     * @brief Method to set all the feature need to show popup.
     */
    private void addPopupShowList() {
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .RESET_APP_DRAWER_TO_DEFAULT_ORDER);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .RESET_RESTORE_APPS);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .RESET_RESTORE_SETTINGS_TO_DEFAULT);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .RESET_CLEAR_PERSONAL_DATA);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .RESET_MODEM_RESET);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .BRAKES_BRAKE_SERVICE);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .KEY_SENSE);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .DELETE_TIRE_SETTINGS);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
            .SAFETY_AND_ASSISTANCE);
    }

    /**
     * @param kind         : Kind constant of VsmService.
     * @param settingValue : Value of the kind.
     * @brief This interface notifies the change in value.
     */
    @Override
    public void notifyStatus(int kind, int settingValue) {
        mLoggerInstance.warn(VehicleServiceLogId.VEHICLE_SERVICE_NOTIFY_STATUS_VSMFORMATTER,
                new Integer[]{kind, settingValue});
        entryLog();
        for (int index = 0; index < mCallbacks.size(); index++) {
            mCallbacks.get(index).notifyStatus(kind, settingValue);
        }
        exitLog();
    }

    /**
     * @param listener : Instance of IVsmFormatDataChangeNotify.
     * @brief This interface subscribes the listener of IVsmFormatDataChangeNotify.
     */
    @Override
    public void subscribeEtFormatListener(IVsmFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.add(listener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_SUBSCRIBE_ET_FORMAT_LISTENER_NULL);
        }
        exitLog();
    }

    /**
     * @param listener : Instance of IVsmFormatDataChangeNotify.
     * @brief This interface unsubscribes the listener of IVsmFormatDataChangeNotify.
     */
    @Override
    public void unsubscribeEtFormatListener(IVsmFormatDataChangeNotify listener) {
        entryLog();
        if (listener != null) {
            mCallbacks.remove(listener);
        } else {
            mLoggerInstance.debug(VehicleServiceLogId.VEHICLE_SERVICE_UNSUBSCRIBE_ET_FORMAT_LISTENER_NULL);
        }
        exitLog();
    }

    /**
     * @param kind  : setting kind.
     * @param value : setting kind value.
     * @brief This interface is used to update setting list.
     */
    @Override
    public void updateSettingDetails(int kind, int value) {

        if (kind != VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL
                && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3
                && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1
                && kind != VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_CAN_ARCHITECTURE
                && kind != VsmServiceInterfaceConstants.Kind.COUNTRY_CODE_PNET_VEHICLE
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_ODO_UNITS_CHANGE
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_SWITCH_OFF_TIME
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_CLUSTER_DISPLAY_TYPE
                && kind != VsmServiceInterfaceConstants.Kind.PROXI_REMOTE_START) {
            sPropertyValueMap.put(kind, value);
        }
    }

    /**
     * @param data :Received from CpuComService.
     * @brief Method to notify the Interaction Status Notifications.
     */
    public void setInteractionCommand(byte[] data) {
        entryLog();
        if ((data.length > 15 && data[15] != mInteractionData.getRadioOffDelayValue()[VehicleServiceConstants
            .ZERO_INDEX]) && (data.length > 16 && (data[16] != mInteractionData
            .getRadioOffDelayValue()[VehicleServiceConstants.FIRST_INDEX]))) {
            mInteractionData.setRadioOffDelay(data);
            int interationValue = mInteractionData.getRadioOffDelay();
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_RADIO_OFF_DELAY_RECEIVED,
                interationValue);
            if (interationValue == VehicleServiceConstants.RadioOffDelayId.TWENTY_MIN
                || interationValue == VehicleServiceConstants.RadioOffDelayId.SIXTY_MIN
                || interationValue == VehicleServiceConstants.RadioOffDelayId.ONE_EIGHTY_MIN) {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_RADIO_OFF_DELAY, VehicleServiceConstants.INITIAL_VALUE);
            } else {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_RADIO_OFF_DELAY, VehicleServiceConstants.INITIAL_VALUE_ONE);
            }
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_RADIO_OFF_DELAY));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_RADIO_OFF_DELAY));
        } else {
            mInteractionData.setRadioOffDelay(data);
            int interationValue = mInteractionData.getRadioOffDelay();
            int mRadioValue = 0;
            int marketArea = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
            if (interationValue == VehicleServiceConstants.RadioOffDelayId.TWENTY_MIN
                || interationValue == VehicleServiceConstants.RadioOffDelayId.SIXTY_MIN
                || interationValue == VehicleServiceConstants.RadioOffDelayId.ONE_EIGHTY_MIN) {
                mRadioValue = VehicleServiceConstants.INITIAL_VALUE;
            } else {
                mRadioValue = VehicleServiceConstants.INITIAL_VALUE_ONE;
            }
            if (sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                .KEY_OFF_OPTIONS_RADIO_OFF_DELAY) != mRadioValue) {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_RADIO_OFF_DELAY, mRadioValue);
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                    mRadioValue);
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                    mRadioValue);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_RADIO_OFF_DELAY_RECEIVED_CHANGE,
                    mRadioValue);
            }
        }
        exitLog();

    }

    /**
     * @return TelematicSettingReq : Telematic setting request.
     * @brief Method to set the actulal value telematic setting request.
     */
    @Override
    public TelematicSettingReq getActualTelematicSettingReq() {
        entryLog();
        TelematicSettingReq telematicSettingReq = new TelematicSettingReq();

        telematicSettingReq.setAmbientLightingLevel(mSettingData.getAmbientLightingLevel());
        telematicSettingReq.setAutoHighBeamEnable(mSettingData.getAutoHighBeamEnable());

        telematicSettingReq.setBsdEnable(mSettingData.getBsdEnable());
        telematicSettingReq.setCorneringEnable(mSettingData.getCorneringEnable());
        telematicSettingReq.setDrlEnable(mSettingData.getDrlEnable());
        telematicSettingReq.setExternalLightSensorLevel(mSettingData.getExternalLightSensorLevel());
        telematicSettingReq.setGreetingLightsEnable(mSettingData.getGreetingLightsEnable());

        telematicSettingReq.setPassiveEntry(mSettingData.getPassiveEntry());
        telematicSettingReq.setRainSensorLevel(mSettingData.getRainSensorLevel());

        telematicSettingReq.setRemoteDoorUnlock(mSettingData.getRemoteDoorUnlock());
        telematicSettingReq.setResetTripB((byte) VehicleServiceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setResetTripA((byte) VehicleServiceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setSdw(mSettingData.getSdw());
        telematicSettingReq.setSdwChimeVolume(mSettingData.getSdwChimeVolume());
        telematicSettingReq.setSoundHornLock(mSettingData.getSoundHornLock());
        telematicSettingReq.setSoundHornRemoteStart(mSettingData.getSoundHornRemoteStart());
        telematicSettingReq.setSpeedLockDoorEnable(mSettingData.getSpeedLockDoorEnable());

        telematicSettingReq.setTemperatureUnit(mSettingData.getTemperatureUnit());

        telematicSettingReq.setLanguage(mSettingData.getLanguage());

        telematicSettingReq.setHourMode(mSettingData.getHourMode());

        telematicSettingReq.setmPamAlertMode(mSettingData.getPamAlertMode());
        telematicSettingReq.setmPamChimeVolumeFront(mSettingData.getPamAlertFrontVolume());
        telematicSettingReq.setPamChimeVolumeRear(mSettingData.getPamAlertRearVolume());
        telematicSettingReq.setDynamicGrid(mSettingData.getCameraDynamicGrid());


        telematicSettingReq.setGreetingLightLevel(VsmServiceConstants.DEFAULT_BYTE_VALUE_FF);
        telematicSettingReq.setAutoParkBrake(mSettingData.getAutoParkBrake());

        telematicSettingReq.setFlHsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFlVsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFrHsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFrVsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);

        int dbKindValue = mPersonalAccountSettingsManager
            .getParticularKindValue(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION);
        int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, dbKindValue);
        telematicSettingReq.setPhoneRepetition((byte) actualValue);

        int dbKindValueNav = mPersonalAccountSettingsManager
            .getParticularKindValue(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION);
        int actualValueNav = mUtil.getActualValue(
            VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION, dbKindValueNav);
        telematicSettingReq.setNavigationRepetition((byte) actualValueNav);

        exitLog();
        return telematicSettingReq;
    }

    /**
     * @return TelematicSettingReq : Telematic setting request.
     * @brief Method to set the telematic setting request.
     */
    @Override
    public TelematicSettingReq getTelematicSettingReq() {
        entryLog();
        TelematicSettingReq telematicSettingReq = new TelematicSettingReq();
        telematicSettingReq.setConsumptionUnit(mUtil.getCpuComServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION, sPropertyValueMap
                        .get(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION),
                VsmServiceInterfaceConstants.Kind.UNITS));
        telematicSettingReq.setDistanceUnit((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)));
        telematicSettingReq.setResetTripB((byte) VehicleServiceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setResetTripA((byte) VehicleServiceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setTemperatureUnit((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE)));
        telematicSettingReq.setLanguage(mUtil.getCpuComServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LANGUAGE, sPropertyValueMap
                        .get(VsmServiceInterfaceConstants.Kind.LANGUAGE),
                VsmServiceInterfaceConstants.Kind.LANGUAGE));
        telematicSettingReq.setHourMode((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24)));
        telematicSettingReq.setTyrePressureUnit((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE)));
        telematicSettingReq.setAutoOnComfort((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT)));
        telematicSettingReq.setSpeedUnit(mUtil.getCpuComServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS_SPEED, sPropertyValueMap
                        .get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED),
                VsmServiceInterfaceConstants.Kind.UNITS));

        int vehicleModel = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                || mUtil.isDT25()) {

            if (mUtil.isWL23() || mUtil.isDT25()) {
                telematicSettingReq.setFoaAlertType(mSettingWl23Data.getFoaAlertType());
            }
            if (mUtil.isDT25()) {
                telematicSettingReq.setPowerSideStep(mSettingWlData.getPowerSideStep());
                telematicSettingReq.setTrailerName(mSettingWlData.getTrailerName());
                telematicSettingReq.setTrailerBrakeType(mSettingWlData.getTrailerBrakeType());
                telematicSettingReq.setTrailerSelected(mSettingWlData.getTrailerSelected());
                telematicSettingReq.setSuspFlshLghtWithLower(mSettingWlData.getSuspFlshLghtWithLower());
                telematicSettingReq.setSuspSoundHrnWithLower(mSettingWlData.getSuspSoundHrnWithLower());
                telematicSettingReq.setSaftyTrailerBlindspot(mSettingWlData.getSaftyTrailerBlindspot());
                telematicSettingReq.setActiveParkMode(mSettingWlData.getActiveParkMode());
                telematicSettingReq.setActiveParkProxChime(mSettingWlData.getActiveParkProxChime());
            }
            telematicSettingReq.setAutoUnlockDoorExit(mSettingWlData.getAutoUnlockDoorExit());
            telematicSettingReq.setFlashLightWLock(mSettingWlData.getFlashLightWLock());
            telematicSettingReq.setHeadlightsOffDelay(mSettingWlData.getHeadlightsOffDelay());
            telematicSettingReq.setLdwIntensity(mSettingWlData.getLdwIntensity());
            telematicSettingReq.setLdwSensibility(mSettingWlData.getLdwSensibility());
            telematicSettingReq.setForwardCollisionWarning(mSettingWlData.getFsfcwPlusSetting());
            telematicSettingReq.setForwardCollisionSensitivity(mSettingWlData.getFsfcwPlusActivationMode());
            telematicSettingReq.setTrafficSignInfo(mSettingWlData.getTrafficSignInfo());
            telematicSettingReq.setRdyToDrive(mSettingWlData.getRdyToDrive());
            telematicSettingReq.setDynamicGrid(mSettingWlData.getCameraDynamicGrid());
            telematicSettingReq.setmPamAlertMode((byte) ((int) mSettingWlData.getPamAlertMode()));
            telematicSettingReq.setmPamChimeVolumeFront((byte) ((int) mSettingWlData.getPamChimeVolumeFront()));
            telematicSettingReq.setPamChimeVolumeRear((byte) ((int) mSettingWlData.getPamChimeVolumeRear()));
            telematicSettingReq.setSpeedLockDoorEnable((byte) ((int) mSettingWlData.getSpeedLockDoorEnable()));
            telematicSettingReq.setSoundHornLock((byte) ((int) mSettingWlData.getSoundHornLock()));
            telematicSettingReq.setPassiveEntry(mSettingWlData.getPassiveEntry());
            telematicSettingReq.setRemoteDoorUnlock(mSettingWlData.getRemoteDoorUnlock());
            telematicSettingReq.setSoundHornRemoteStart(mSettingWlData.getSoundHornRemoteStart());
            telematicSettingReq.setPedEmBrkWarnAct(mSettingWlData.getPedEmBrkWarnAct());
            telematicSettingReq.setSdw(mSettingWlData.getSdw());
            telematicSettingReq.setSdwChimeVolume(mSettingWlData.getSdwChimeVolume());
            telematicSettingReq.setPlgAlert(mSettingWlData.getPlgAlert());
            telematicSettingReq.setHandsfreeLiftgate(mSettingWlData.getHandsfreeLiftgate());
            telematicSettingReq.setDrlEnable(mSettingWlData.getDrlEnable());
            telematicSettingReq.setAutoHighBeamEnable(mSettingWlData.getAutoHighBeamEnable());
            telematicSettingReq.setBsdEnable(mSettingWlData.getBsdEnable());
            telematicSettingReq.setAmbientLightingLevel(mSettingWlData.getAmbientLightingLevel());
            telematicSettingReq.setCorneringEnable(mSettingWlData.getCorneringEnable());
            telematicSettingReq.setExternalLightSensorLevel(mSettingWlData.getExternalLightSensorLevel());
            telematicSettingReq.setGreetingLightsEnable(mUtil.getCpuComServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS, sPropertyValueMap
                            .get(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS),
                    VsmServiceInterfaceConstants.Kind.LIGHTS));
            telematicSettingReq.setRainSensorLevel(mSettingWlData.getRainSensorLevel());
            telematicSettingReq.setEpbMaintenanceMode(mSettingWlData.getEpbMaintenanceMode());
            telematicSettingReq.setBackupCamDelay(mSettingWlData.getBackupCamDelay());
            telematicSettingReq.setRkeMemoryLinkEnable(mSettingWlData.getRkeMemoryLinkEnable());
            telematicSettingReq.setDrowsyDriverAlert(mSettingWlData.getDrowsyDriverAlert());
            telematicSettingReq.setActLaneMgt(mSettingWlData.getActLaneMgt());
            telematicSettingReq.setActLaneMgtStrength(mSettingWlData.getActLaneMgtStrength());
            telematicSettingReq.setNewSpdZoneInd(mSettingWlData.getNewSpdZoneInd());
            telematicSettingReq.setTrafficSignWarn(mSettingWlData.getTrafficSignWarn());
            telematicSettingReq.setAutoParkBrake(mSettingWlData.getAutoParkBrake());
            telematicSettingReq.setHwaWhlVib(mSettingWlData.getHwaWhlVib());
            telematicSettingReq.setAutoFoldMirr(mSettingWlData.getAutoFoldMirr());
            telematicSettingReq.setAutoShowOffRoad(mSettingWlData.getAutoShowOffRoad());
            telematicSettingReq.setEasyExitD(mSettingWlData.getEasyExitD());
            telematicSettingReq.setFwrdCamGuidelines(mSettingWlData.getFwrdCamGuidelines());
            telematicSettingReq.setHeadlightDip(mSettingWlData.getHeadlightDip());
            telematicSettingReq.setHeadLightWipers(mSettingWlData.getHeadLightWipers());
            telematicSettingReq.setHillStartAssist(mSettingWlData.getHillStartAssist());
            telematicSettingReq.setHpUnit((byte) ((int) sPropertyValueMap
                    .get(VsmServiceInterfaceConstants.Kind.HP_UNITS)));
            telematicSettingReq.setIlluminatedApproach(mSettingWlData.getIlluminatedApproach());
            telematicSettingReq.setIntAccentLight(mSettingWlData.getIntAccentLight());
            telematicSettingReq.setMotorizedBelt(mSettingWlData.getMotorizedBelt());
            telematicSettingReq.setNavigationRepetition(mSettingWlData.getNavigationRepetition());
            telematicSettingReq.setNightVision(mSettingWlData.getNightVision());
            telematicSettingReq.setPaddleShifter(mSettingWlData.getPaddleShifter());
            telematicSettingReq.setProximityWu(mSettingWlData.getProximityWu());
            telematicSettingReq.setRearBrkAsst(mSettingWlData.getRearBrkAsst());
            telematicSettingReq.setSteerDirectLghts(mSettingWlData.getSteerDirectLghts());
            telematicSettingReq.setSteerFeel(mSettingWlData.getSteerFeel());
            telematicSettingReq.setSuspAutoEntExt(mSettingWlData.getSuspAutoEntExt());
            telematicSettingReq.setThirdRowPwRlkt(mSettingWlData.getThirdRowPwRlkt());
            telematicSettingReq.setSuspTireJack(mSettingWlData.getSuspTireJack());
            telematicSettingReq.setSuspAuxMode(mSettingWlData.getSuspAuxMode());
            telematicSettingReq.setSuspDispMessage(mSettingWlData.getSuspDispMessage());
            telematicSettingReq.setTiltMirrRev(mSettingWlData.getTiltMirrRev());
            telematicSettingReq.setTireFillAlert(mSettingWlData.getTireFillAlert());
            telematicSettingReq.setVirtualWall(mSettingWlData.getVirtualWall());
            telematicSettingReq.setWindowsWithFob(mSettingWlData.getWindowsWithFob());
            telematicSettingReq.setPlgAlert(mSettingWlData.getPlgAlert());
            telematicSettingReq.setHandsfreeLiftgate(mSettingWlData.getHandsfreeLiftgate());
        } else {
            telematicSettingReq.setAutoUnlockDoorExit(mSetting2Data.getAutoUnlockDoorExit());
            telematicSettingReq.setFlashLightWLock(mSetting2Data.getFlashLightWLock());
            telematicSettingReq.setHeadlightsOffDelay(mSetting2Data.getHeadlightsOffDelay());
            telematicSettingReq.setLdwIntensity(mSetting2Data.getLdwIntensity());
            telematicSettingReq.setLdwSensibility(mSetting2Data.getLdwSensibility());
            telematicSettingReq.setForwardCollisionWarning(mSetting2Data.getForwardCollisionWarning());
            telematicSettingReq.setForwardCollisionSensitivity(mSetting2Data.getForwardCollisionSensitivity());
            telematicSettingReq.setTrafficSignAssist(mSetting2Data.getTrafficSignAssist());
            telematicSettingReq.setDynamicGrid(mSettingData.getCameraDynamicGrid());
            telematicSettingReq.setSignCaptureModeReq((byte) ((int) sPropertyValueMap
                .get(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER)));
            telematicSettingReq.setNewSpdZoneInd(mSetting4Data.getNewSpdZoneIndReq());
            telematicSettingReq.setmPamAlertMode((byte) ((int) mSettingData.getPamAlertMode()));
            telematicSettingReq.setmPamChimeVolumeFront((byte) ((int) mSettingData.getPamAlertFrontVolume()));
            telematicSettingReq.setPamChimeVolumeRear((byte) ((int) mSettingData.getPamAlertRearVolume()));
            telematicSettingReq.setSpeedLockDoorEnable((byte) ((int) mSettingData.getSpeedLockDoorEnable()));
            telematicSettingReq.setSoundHornLock((byte) ((int) mSettingData.getSoundHornLock()));
            telematicSettingReq.setPassiveEntry(mSettingData.getPassiveEntry());
            telematicSettingReq.setRemoteDoorUnlock(mSettingData.getRemoteDoorUnlock());
            telematicSettingReq.setSoundHornRemoteStart(mSettingData.getSoundHornRemoteStart());
            telematicSettingReq.setPedEmBrkWarnAct(mSetting2Data.getPedEmBrkWarnAct());
            telematicSettingReq.setSdw(mSettingData.getSdw());
            telematicSettingReq.setSdwChimeVolume(mSettingData.getSdwChimeVolume());
            telematicSettingReq.setDrlEnable(mSettingData.getDrlEnable());
            telematicSettingReq.setAutoHighBeamEnable(mSettingData.getAutoHighBeamEnable());
            telematicSettingReq.setBsdEnable(mSettingData.getBsdEnable());
            telematicSettingReq.setAmbientLightingLevel(mSettingData.getAmbientLightingLevel());
            telematicSettingReq.setCorneringEnable(mSettingData.getCorneringEnable());
            telematicSettingReq.setExternalLightSensorLevel(mSettingData.getExternalLightSensorLevel());
            telematicSettingReq.setGreetingLightsEnable(mSettingData.getGreetingLightsEnable());
            telematicSettingReq.setGreetingLightLevel(mSetting4Data.getGreetingLightLevel());
            telematicSettingReq.setEpbMaintenanceMode(mSetting2Data.getEpbModeStatus());
            telematicSettingReq.setBackupCamDelay(mSetting2Data.getBackupCamDelay());
            telematicSettingReq.setRkeMemoryLinkEnable(mSetting2Data.getRkeMemoryLinkEnable());
            telematicSettingReq.setHandsfreeLiftgate(mSetting2Data.getHandsfreeLiftgate());
            telematicSettingReq.setDrowsyDriverAlert(mSetting3Data.getDrowsyDriverAlert());
            telematicSettingReq.setActLaneMgt(mSetting3Data.getActLaneMgt());
            telematicSettingReq.setActLaneMgtStrength(mSetting3Data.getActLaneMgtStrength());
            telematicSettingReq.setTrafficSignInfo(mSetting3Data.getTrafficSignInfo());
            telematicSettingReq.setTrailerLengthBsa(mSetting2Data.getTrailerLengthBsa());
            telematicSettingReq.setTrafficSignWarn(mSetting4Data.getTrafficSignWarn());
            telematicSettingReq.setEchargeSocRange(mSetting4Data.getEchargeSocRange());
            telematicSettingReq.setTsrEnable(mSetting2Data.getTrafficSignAssist());
            telematicSettingReq.setEvConsumptionUnit(mSetting2Data.getEvConsumptionUnit());
            telematicSettingReq.setAutoFoldMirr(mSettingData.getAutoFoldMirror());
            telematicSettingReq.setEpbModeFdbkStatus(mSetting2Data.getEpbModeFdbkStatus());
            telematicSettingReq.setRainSensorLevel(mSettingData.getRainSensorLevel());
            telematicSettingReq.setAutoParkBrake(mSettingData.getAutoParkBrake());
            telematicSettingReq.setHwaWhlVib(mSetting3Data.getHwaWhlVib());
            telematicSettingReq.setAutoHold(mSetting3Data.getAutoHold());
            telematicSettingReq.setPhoneRepetition((byte) ((int) sPropertyValueMap
                .get(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION)));
            telematicSettingReq.setNavigationRepetition((byte) ((int) sPropertyValueMap
                .get(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION)));
        }

        telematicSettingReq.setEcMirrorStatus((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.EC_MIRROR_STATUS)));
        telematicSettingReq.setCallAction((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.CALL_ACTION)));
        telematicSettingReq.setCallRequest((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.CALL_REQUEST)));
        telematicSettingReq.setClearPersonalData((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.CLEAR_PERSONAL_DATA)));
        telematicSettingReq.setEngOffPwrDelay((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)));
        telematicSettingReq.setFlHsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFlVsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFrHsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFrVsTlm((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.seteSava((byte) VsmServiceInterfaceConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setHwTlm((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.HSW_TLM)));
        telematicSettingReq.setPhoneRepetition((byte) mUtil.getActualValue(VsmServiceInterfaceConstants
                .Kind.DISPLAY_PHONE_REPETITION, (int) sPropertyValueMap
                .get(VsmServiceInterfaceConstants.Kind.PHONE_REPETITION)));
        telematicSettingReq.setPrivacyMode((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.PRIVACY_MODE)));
        telematicSettingReq.setRestoreApp((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.RESTORE_APP_WL)));
        telematicSettingReq.setRestoreDefaultSetting((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.RESTORE_DEFAULT_SETTINGS_WL)));
        telematicSettingReq.setSvcDelay((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.SVC_DELAY)));
        telematicSettingReq.setSvcGuidelines((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES)));
        telematicSettingReq.setTheftAlarmNotification((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.THEFT_ALARM_NOTIFICATION)));
        telematicSettingReq.setTorqueUnit((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT)));
        telematicSettingReq.setTrailName((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.TRAIL_NAME)));
        telematicSettingReq.setWiFi((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.WIFI)));
        telematicSettingReq.setRemStNrmlStEnbl((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT)));
        telematicSettingReq.setPowerLevel((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.POWER_LEVEL)));
        telematicSettingReq.setProfileNumber((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.PROFILE_NUMBER)));
        telematicSettingReq.setProfileSaveRecall((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.PROFILE_SAVE_RECALL)));
        telematicSettingReq.setSoundHornLockUnlock(mSetting3Data.getSoundHornLockUnlock());
        exitLog();
        return telematicSettingReq;
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting value.
     * @brief Method to set setting property.
     */
    @Override
    public void setStatus(int settingId, int settingValue) {
        entryLog();
        TraceLog.log(Log.INFO, "VsmFormatter", "setStatus(): setting ID : "
            + settingId + " values : " + settingValue);
        if (mVehiclePwrManager.onAppStopReceived()) {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_STATUS_ON_APP_STOP,
                new Integer[]{settingId, settingValue});
            return;
        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_STATUS_KIND,
            new Integer[]{settingId, settingValue});
        if (settingId == VsmServiceInterfaceConstants.Kind.SETTING_ERR_POPUP) {
            showSettingErrorPopup();
        } else if (settingId == VsmServiceInterfaceConstants.Kind.SHOW_SETTING_SAVED_POPUP) {
            mPopupFeatureId = settingId;
            String content = Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                .PROFILE_SETTING_CONFIRMATION).replace("%1$s",
                mPersonalAccountSettingsManager.getAccountName());
            showPopup(VehicleServiceConstants.PopUpId.SETTING_SAVED_POPUP, VsmServiceConstants.BLANK_STRING,
                content, VehicleServiceConstants.PopupType.INFORMATION_POPUP,
                VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.SETTING_SAVED_POPUP_TIMEOUT);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SETTING_SAVED_POPUP);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.SHOW_CANCELABLE_IGN_OFF_POPUP
                && mUtil.getmIsIgnitionPopupShowing()
                == VsmServiceInterfaceConstants.IgnOffPopUp.HIDE_IGN_ON_POPUP) {
            mPopupFeatureId = settingId;
            mLoggerInstance.info(VehicleServiceLogId.SHOW_CANCELABLE_IGN_OFF_POPUP,
                    new Integer[]{mPopupFeatureId, mUtil.getmIsIgnitionPopupShowing()});
            showPopup(VehicleServiceConstants.PopUpId.CANCELABLE_IGN_OFF, VsmServiceConstants.BLANK_STRING,
                Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                    .IGN_OFF_POPUP_CONTENT), VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT);
            mUtil.setmIsIgnitionPopupShowing(settingValue);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION) {
            showPopup(VehicleServiceConstants.PopUpId.TRAILER_TIRE_PRESSURE_DRIVER_DISTRACTION,
                Utils.getStringResource(mContext,
                    VehicleServiceConstants.BLANK_STRING),
                Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                    .POPUP_CONTENT_DATA), VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                VehicleServiceConstants.DD_POPUP_PRIORITY,
                VehicleServiceConstants.POPUP_TIMEOUT);
            playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.SHOW_IGN_OFF_POPUP) {
            mLoggerInstance.info(VehicleServiceLogId.SHOW_IGN_OFF_POPUP,
                    new Integer[]{mPopupFeatureId, mUtil.getmIsIgnitionPopupShowing()});
            if (settingValue == VsmServiceInterfaceConstants.IgnOffPopUp.HIDE_IGN_ON_POPUP) {
                mPopupControlManager.dismissIgnOffPopup();
                mPopupControlManager.resetIgnOffClosablePopup();
            } else {
                showPopup(VehicleServiceConstants.PopUpId.IGN_OFF, VsmServiceConstants.BLANK_STRING,
                    Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                        .IGN_OFF_POPUP_CONTENT), VehicleServiceConstants.PopupType
                        .IGN_OFF_POPUP, VehicleServiceConstants.POPUP_PRIORITY,
                    VsmServiceConstants.IGN_OFF_POPUP_TIMEOUT);
            }
            mUtil.setmIsIgnitionPopupShowing(settingValue);
        } else if ((settingId == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE)
            && sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
            .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3) == VsmServiceInterfaceConstants
            .JudgmentState.RESTRICTED) {
            mPopupFeatureId = settingId;
            showPopup(VehicleServiceConstants.PopUpId.BRAKE_SERVICE, VsmServiceConstants.BLANK_STRING,
                Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                    .DD_POPUP_CONTENT), VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                VehicleServiceConstants.DD_POPUP_PRIORITY,
                VehicleServiceConstants.POPUP_TIMEOUT);
            playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);

        } else if (settingId == VsmServiceInterfaceConstants.Kind.SET_UP_ALL_TIRES_DELETE_POPUP) {
            TraceLog.log(Log.WARN, "VSMFormatter:", "show Delete popup from setup all tyre");
            mPopupFeatureId = VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS;
            showDeletePopup(VehicleServiceConstants.PopUpId.SETUP_ALL_TIRE_PRESSURE_DELETE_POPUP,
                    VsmServiceConstants.BLANK_STRING,
                    Utils.getStringResource(mContext,
                            VehicleServiceConstants.PopupConstant
                                    .TIRE_PRESSURE_DELETE_CONFIRMATION_PREFIX)
                            + " " + mUtil.getCurrentTrailerString(mContext,
                            mUtil.getPropertyValueMap()
                                    .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER),
                            mUtil.getPropertyValueMap()
                                    .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME)) + " ?",
                    VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP,
                    VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT, INITIAL_VALUE);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.DELETE_TIRE_SETTINGS) {
            TraceLog.log(Log.WARN, "TPMS", "show Delete popup");
            mPopupFeatureId = settingId;
            if (null != mUtil.getPropertyValueMap()) {
                showDeletePopup(VehicleServiceConstants.PopUpId.TIRE_PRESSURE_DELETE_POPUP,
                        VsmServiceConstants.BLANK_STRING,
                        Utils.getStringResource(mContext,
                                VehicleServiceConstants.PopupConstant
                                        .TIRE_PRESSURE_DELETE_CONFIRMATION_PREFIX)
                                + " " + mUtil.getCurrentTrailerString(mContext,
                                mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER),
                                mUtil.getPropertyValueMap()
                                        .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME)) + " ?",
                        VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP,
                        VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT, INITIAL_VALUE);
                /*notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_DELETE_TIRE_POPUP,
                        VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE);*/
            } else {
                TraceLog.log(Log.INFO, "TPMS", "null property map");
            }
        } else if (settingId == VsmServiceInterfaceConstants.Kind.TRAILER_POWER_MODE_CHANGE) {
            PopupControlManager.getInstance().dismissTrailerDeletePopup();
        } else if (settingId == VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3) {
            showPopup(VehicleServiceConstants.PopUpId.POPUP_KEYSENSE, VsmServiceConstants.BLANK_STRING,
                    Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant.DD_POPUP_CONTENT),
                    VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                VehicleServiceConstants.DD_POPUP_PRIORITY,
                VehicleServiceConstants.POPUP_TIMEOUT);
            playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE) {
            mPopupFeatureId = settingId;
            showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_CONFIRM_PIN_SETUP);

        } else if (settingId == VsmServiceInterfaceConstants.Kind.KEYSENSE_PIN_SETUP) {
            mKeySensePin = settingValue;
            showKeySensePopup(VehicleServiceConstants.PopUpId.CONFIRM_KEYSENSE_POPUP);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_PIN_VALIDATION) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_REJECT_PIN_SETUP);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_INCORRECT_PIN) {
            showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_INCORRECT_PIN);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_BLOCKED) {
            showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_PIN_BLOCKED);
        } else if (settingId == VsmServiceInterfaceConstants.Kind.KEY_SENSE_RESET_PIN) {
            TraceLog.log(Log.INFO, "KeySenseReset PIN", "setStatus Pin Reset "
                + settingId);
            try {
                Util.saveValueToSharedPreference(mContext, VehicleServiceConstants.KEY_KEYSENSE_STATUS, 0);
                Util.saveValueToSharedPreference(mContext, VehicleServiceConstants.KEY_SAVE_PIN_NUMBER, 0);
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_RESET_PIN_ACK, 1);
                // Notify HMI about the change
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_RESET, 1);
            } catch (NullPointerException nullPointerException) {
                TraceLog.log(Log.INFO, "KeySenseReset PIN", "notify KeySenseReset PIN as Failed"
                    + " Value passed : 0");
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_RESET_PIN_ACK, 0);
            }
        } else if (isPopupValidation(settingId)) {
            showPopupValidation(settingId);
        } else {
            TraceLog.log(Log.INFO, "SettingId - ", "" + settingId);
        }

        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "CAN isPNet Arch - "
                + mUtil.isPNetArchitecture());
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_IS_PNET_ARCHITECTURE,
                "CAN isPNet Arch - " + mUtil.isPNetArchitecture());
        if (mUtil.isPNetArchitecture()) {
            if (settingId == VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI) {
                TraceLog.log(Log.WARN, "VsmFormatter", "Language from HMI: " + settingId + " - " + settingValue);
                settingId = VsmServiceInterfaceConstants.Kind.LANGUAGE;
            }
            if (mUtil.isCfgRequest(settingId)) {
                //Todo :-mUtil.isCFG_Req(settingId)--->Add your kind inside isCFGRequest() method switch case
                if (settingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                    TraceLog.log(Log.WARN, "VsmFormatter", "sendCfgRequest: " + settingId + " - " + settingValue);
                    if (settingValue == VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                        sendCfgSettingsRequest(settingId, VehicleServiceConstants.INVALID_VALUE);
                    } else {
                        sendCfgSettingsRequest(settingId, settingValue + 1);
                    }
                } else if (settingId == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME) {
                    sendCfgRequest(settingId, settingValue + 1);
                } else if (settingId == VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT) {
                    sendCfgRequest(settingId, settingValue);
                } else if (settingId == VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE
                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION
                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE
                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE
                    || settingId == VsmServiceInterfaceConstants.Kind.UNITS_SPEED
                    || settingId == VsmServiceInterfaceConstants.Kind.HP_UNITS
                    || settingId == VsmServiceInterfaceConstants.Kind.TORQUE_UNIT) {
                    sendCfgUnitSettingsRequest(settingId, VsmServiceConstants.THIRD_INDEX);
                    sendCfgRequest(settingId, settingValue);
                } else if (settingId != VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE) {
                    TraceLog.log(Log.INFO, "VF_Formmater_CFG", "sendCfgRequest: " + settingId + " - " + settingValue);
                    sendCfgRequest(settingId, settingValue);
                } else {
                    TraceLog.log(Log.INFO, "CFG", "sendCfgRequest: " + settingId);
                }
            } else if (settingId == VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES) {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_AXLES, settingValue);
            } else if (settingId == VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES) {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_TIRES, settingValue);
            } else if (mUtil.isRadioA4(settingId)) {
                sendRadioA4Request(settingId, settingValue);
            } else if (settingId == VsmServiceInterfaceConstants.Kind.HIDE_ALL_OPENED_POPUP) {
                mPopupControlManager.dismissTripFailedPopup();
                mPopupControlManager.dismissEpbPopup();
                mPopupControlManager.dismissTrailerTirePressureCancelPopup();
            } else if (settingId == VsmServiceInterfaceConstants.Kind.RESET_SHORTCUTS_CLEAR_PERSONAL_DATA) {
                VehicleControlsValue controlsValue = VehicleControlsValue.getInstance();
                ConcurrentHashMap<Integer, Integer> map = controlsValue.getControlValue();
                controlsValue.setControlValue(controlsValue.setDefaultValueForCustomShortcuts(map));
                notifyStatus(settingId, settingValue);
            } else {
                if (settingId == VsmServiceInterfaceConstants.Kind.LAST_MODE) {
                    mUtil.getPropertyValueMap().put(settingId, settingValue);
                    sPropertyValueMap.put(settingId, settingValue);
                    Util.saveLastModeValueToSharedPreference(mContext,
                        VsmServiceInterfaceConstants.LAST_MODE_STATUS, settingValue);
                    notifyStatus(settingId, settingValue);
                }
            }
        } else {
            if (mUtil.isDT25()) {
                if (settingId == VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES) {
                    sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_AXLES, settingValue);
                } else if (settingId == VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES) {
                    sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_TIRES, settingValue);
                } else {
                    if (mUtil.isRadioA4(settingId)) {
                        sendRadioA4Request(settingId, settingValue);
                    }
                }
            }
            if (mUtil.isTelematicRequest(settingId)) {
                if (mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                    if (VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY == settingId) {
                        settingId = VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING;
                    } else if (VsmServiceInterfaceConstants.Kind
                            .ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH == settingId) {
                        settingId = VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "settingId : " + settingId);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "Promaster is the vehicle model");
                }
                if (mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.COMPASS
                        && mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.TIPO
                        && mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                        && mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.DUCATO
                        && mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.PROMASTER
                        && !mUtil.isDT25()
                        && settingId == VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE) {
                    TelematicSettingReq telematicSettingReq = getActualTelematicSettingReq();
                    if (settingValue == VehicleServiceConstants.DistanceUnitId.KM) {
                        telematicSettingReq.setDistanceUnit(CpuComServiceConstants.DistanceUnit.KM);
                        telematicSettingReq.setConsumptionUnit(CpuComServiceConstants.ConsumptionUnit.KM_PER_LITRE);
                        mSettingData.setDistanceUnit(CpuComServiceConstants.DistanceUnit.KM);
                    } else if (settingValue == VehicleServiceConstants.DistanceUnitId.MILES) {
                        int country = mUtil.getCountry();
                        telematicSettingReq.setDistanceUnit(CpuComServiceConstants.DistanceUnit.MILES);
                        mSettingData.setDistanceUnit(CpuComServiceConstants.DistanceUnit.MILES);
                        if (mUtil.checkCountryCode(country)) {
                            telematicSettingReq.setConsumptionUnit(CpuComServiceConstants
                                .ConsumptionUnit.MILES_PER_GALLON_US);
                        } else {
                            telematicSettingReq.setConsumptionUnit(CpuComServiceConstants
                                .ConsumptionUnit.MILES_PER_GALLON_UK);
                        }

                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "UNITS_DISTANCE, VALUE :" + settingValue);
                    }

                    mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants.RequestType
                        .TELEMATIC_REQ_1, getByteArrayForTelematicRequest(telematicSettingReq));


                } else {
                    if (settingId == VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI) {
                        settingId = VsmServiceInterfaceConstants.Kind.LANGUAGE;
                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Not LANGUAGE_HMI");
                    }
                    if (VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT == settingId
                            && sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                            .BLIND_SPOT_ALERT_WARNING_POPUP)
                            == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE
                            && settingValue == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE
                            && (mUtil.isWL23() || mUtil.isDT25())) {
                        showPopup(VehicleServiceConstants.PopUpId.BLIND_SPOT_ALERT_POPUP,
                                VsmServiceConstants.BLANK_STRING, Utils.getStringResource(mContext,
                                        VehicleServiceConstants.PopupConstant.BLIND_SPOT_ALERT_POPUP_CONTENT),
                                VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                                VehicleServiceConstants.POPUP_PRIORITY,
                                VehicleServiceConstants.BLIND_SPOT_ALERT_POPUP_TIMEOUT);
                        notifyStatus(
                                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                        .SAFETY_BLIND_SPOT_ALERT));
                    } else {
                        //Checking Fuel comsumption signal send same value or not
                        if (checkandAvoidBeforeConvertSettingValue(settingId, settingValue)) {
                            setDataBasedOnVehicleModel(settingId, settingValue);
                        } else {
                            TraceLog.log(Log.WARN, "VsmFormatter", "setStatus: setting ID : "
                                    + settingId + " values : " + settingValue);

                        }
                    }
                }
            } else if (settingId == VsmServiceInterfaceConstants.Kind.SETTING_ERR_POPUP) {
                showSettingErrorPopup();
            } else if (settingId == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
                sPropertyValueMap.put(settingId, settingValue);
            } else if (settingId == VsmServiceInterfaceConstants.Kind.LAST_MODE) {
                mUtil.getPropertyValueMap().put(settingId, settingValue);
                sPropertyValueMap.put(settingId, settingValue);
                Util.saveLastModeValueToSharedPreference(mContext,
                        VsmServiceInterfaceConstants.LAST_MODE_STATUS, settingValue);
                notifyStatus(settingId, settingValue);
            } else {

                notifyStatus(settingId, settingValue);

                if (settingId == VsmServiceInterfaceConstants.Kind.BATTERY_RESET_RECEIVED) {
                    if (settingValue == VehicleServiceConstants.BATTERY_RESET) {
                        int defaultValue = PropertyValueConstant.getInstance().getTimeFormatDefaultValue();
                        int convertedDefaultValue = mUtil.getActualValue(
                            VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, defaultValue);
                        mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                            convertedDefaultValue);
                        Log.d("VSMFormatter", "BATTERY_RESET_RECEIVED defaultValue="
                            + defaultValue + "convertedDefaultValue=" + convertedDefaultValue);

                    }
                } else if ((settingId == VsmServiceInterfaceConstants.Kind.SAFETY_AUTOMATIC_EMERGENCY_BRAKING)
                    && sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) == VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED) {
                    mPopupFeatureId = settingId;
                    showPopup(VehicleServiceConstants.PopUpId.SAFETY_ASSISTANCE, VsmServiceConstants.BLANK_STRING,
                        Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant.DD_POPUP_CONTENT),
                        VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                        VehicleServiceConstants.DD_POPUP_PRIORITY,
                        VehicleServiceConstants.DRIVER_DISTRACTION_POPUP_TIMEOUT);
                    playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
                } else if (settingId == VsmServiceInterfaceConstants.Kind.HIDE_ALL_OPENED_POPUP) {
                    mPopupControlManager.dismissTripFailedPopup();
                    mPopupControlManager.dismissEpbPopup();
                    mPopupControlManager.dismissTrailerTirePressureCancelPopup();
                } else if (settingId == VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS) {
                    insertDataToProfileDb(settingId, settingValue);
                    UnitsCpuComConstants unitsConstants = new UnitsCpuComConstants();
                    TelematicSettingReq telematicSettingReq = getTelematicSettingReq();
                    switch (settingValue) {
                        case VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC:
                        case VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC_A:
                        case VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC_B:
                            if (settingValue == VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC_B) {
                                telematicSettingReq.setConsumptionUnit((byte) unitsConstants.getConsumptionValue(
                                    VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE));
                            } else {
                                telematicSettingReq.setConsumptionUnit((byte) unitsConstants.getConsumptionValue(
                                    VsmServiceInterfaceConstants.Units.FUEL_LITRE_PER_HUNDRED_KM));
                            }
                            telematicSettingReq.setDistanceUnit((byte) unitsConstants.getDistanceValue(
                                VsmServiceInterfaceConstants.Units.DISTANCE_KM));
                            telematicSettingReq.setTemperatureUnit((byte) unitsConstants.getTemperatureValue(
                                VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS));
                            telematicSettingReq.setSpeedUnit((byte) unitsConstants.getSpeedValue(
                                VsmServiceInterfaceConstants.Units.KPH));
                            if (settingValue == VsmServiceInterfaceConstants.DisplayUntisUnit.METRIC) {
                                telematicSettingReq.setTyrePressureUnit((byte) unitsConstants.getPressureValue(
                                    VsmServiceInterfaceConstants.Units.PRESSURE_BAR));
                            }
                            break;
                        case VsmServiceInterfaceConstants.DisplayUntisUnit.IMPERIAL:
                            telematicSettingReq.setConsumptionUnit((byte) unitsConstants.getConsumptionValue(
                                VsmServiceInterfaceConstants.Units.FUEL_MPG_UK));
                            telematicSettingReq.setDistanceUnit((byte) unitsConstants.getDistanceValue(
                                VsmServiceInterfaceConstants.Units.DISTANCE_MI));
                            telematicSettingReq.setTemperatureUnit((byte) unitsConstants.getTemperatureValue(
                                VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS));
                            if (sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                .PROXI_VEHICLE_LINE_CONFIGURATION) != VsmServiceInterfaceConstants
                                .VehicleLineConfiguration.STRADA) {
                                telematicSettingReq.setTyrePressureUnit((byte) unitsConstants.getPressureValue(
                                    VsmServiceInterfaceConstants.Units.PRESSURE_BAR));
                            }
                            break;
                        case VsmServiceInterfaceConstants.DisplayUntisUnit.US:
                            telematicSettingReq.setConsumptionUnit((byte) unitsConstants.getConsumptionValue(
                                VsmServiceInterfaceConstants.Units.FUEL_MPG_US));
                            telematicSettingReq.setDistanceUnit((byte) unitsConstants.getDistanceValue(
                                VsmServiceInterfaceConstants.Units.DISTANCE_MI));
                            telematicSettingReq.setTemperatureUnit((byte) unitsConstants.getTemperatureValue(
                                VsmServiceInterfaceConstants.Units.TEMPERATURE_FAHRENHEIT));
                            if (sPropertyValueMap.get(
                                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION)
                                != VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
                                telematicSettingReq.setTyrePressureUnit((byte) unitsConstants.getPressureValue(
                                    VsmServiceInterfaceConstants.Units.PRESSURE_PSI));
                            }
                            break;
                        case VsmServiceInterfaceConstants.DisplayUntisUnit.STANDARD:
                            telematicSettingReq.setConsumptionUnit((byte) unitsConstants.getConsumptionValue(
                                VsmServiceInterfaceConstants.Units.FUEL_KM_PER_LITRE));
                            telematicSettingReq.setDistanceUnit((byte) unitsConstants.getDistanceValue(
                                VsmServiceInterfaceConstants.Units.DISTANCE_KM));
                            telematicSettingReq.setTemperatureUnit((byte) unitsConstants.getTemperatureValue(
                                VsmServiceInterfaceConstants.Units.TEMPERATURE_CELSIUS));
                            telematicSettingReq.setTyrePressureUnit((byte) unitsConstants.getPressureValue(
                                VsmServiceInterfaceConstants.Units.PRESSURE_PSI));
                            break;
                        case VsmServiceInterfaceConstants.DisplayUntisUnit.CUSTOM:
                            telematicSettingReq.setConsumptionUnit((byte) unitsConstants.getConsumptionValue(
                                VsmServiceInterfaceConstants.Units.FUEL_MPG_US));
                            telematicSettingReq.setDistanceUnit((byte) unitsConstants.getDistanceValue(
                                VsmServiceInterfaceConstants.Units.DISTANCE_MI));
                            break;
                        default:
                            TraceLog.log("Does not match any setting value SettingId :" + settingId
                                + "Setting Value" + settingValue);
                            break;
                    }
                    int vehicleModel = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                        || mUtil.isDT25()) {
                        if (mUtil.isWL23()) {
                            mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                        .RequestType.TELEMATIC_REQ_1,
                                getByteArrayForTelematicRequestForWl23(telematicSettingReq));
                        } else  if (mUtil.isDT25()) {
                            mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                        .RequestType.TELEMATIC_REQ_1,
                                getByteArrayForTelematicRequestForDT25(telematicSettingReq));
                        } else {
                            mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                        .RequestType.TELEMATIC_REQ_1,
                                getByteArrayForTelematicRequestForWl(telematicSettingReq));
                        }
                    } else {
                        mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                    .RequestType.TELEMATIC_REQ_1,
                            getByteArrayForTelematicRequest(telematicSettingReq));
                        mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                .RequestType.TELEMATIC_REQ_2,
                            getByteArrayForTelematicRequest2(telematicSettingReq));
                    }
                } else {
                    if (mSubCmdMap.containsKey(settingId)) {

                        switch (mSubCmdMap.get(settingId)) {
                            case VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST:
                                if (settingId == VsmServiceInterfaceConstants.Kind.DISPLAY_MODE) {
                                    mVehicleCpuComManager.sendCommand(new DisplayModeSetRequestCommand(
                                        settingValue));
                                }
                                break;
                            case VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST:
                                sendManualDisplayModeData(settingId, settingValue);
                                break;
                            case VCpuCommands.SUBCMD_MAIN_STATUS_CHANGE_NOTIFICATION:
                                mVehicleCpuComManager.sendCommand(new MainStatusChangeNotification(settingId,
                                    settingValue));
                                break;
                            default:
                                mLoggerInstance.warn(VehicleServiceLogId
                                    .VEHICLE_SERVICE_UNHANDLE_SUB_CMD, mSubCmdMap.get(settingId));
                                break;
                        }
                    } else {
                        if (!mUtil.isDT25() && (settingId != VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES
                                || settingId != VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES
                                || !mUtil.isRadioA4(settingId))) {
                            TraceLog.log(Log.WARN, "VSMFORMATTERinsertAllDataInDb",
                                    "settingId" + settingId + "settingvalue :" + settingValue);

                            mUtil.getPropertyValueMap().put(settingId, settingValue);
                            sPropertyValueMap.put(settingId, settingValue);
                            insertDataToProfileDb(settingId, settingValue);
                            notifyStatus(settingId, settingValue);

                            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_SETTING_ID,
                                    settingId);
                            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_SETTING_VALUE,
                                    settingValue);

                            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_SETTING_ID_AFTER,
                                    mUtil.getPropertyValueMap().get(settingId));
                        }
                    }

                    if (settingId == VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL
                        && settingValue == VsmServiceInterfaceConstants.SeatBeltPull.OFF) {

                        String popUpTitle = "";
                        String popUpContent = "";
                        int value = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION);
                        mPopupFeatureId = settingId;
                        if (value == VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND) {

                            popUpTitle = Utils.getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.SEAT_BELT_PULL_TITLE);
                            popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.SEAT_BELT_PULL_CONTENT);
                            showPopup(VehicleServiceConstants.PopUpId.VALIDATION_POPUPS_SEAT_BELT, popUpTitle,
                                popUpContent, VehicleServiceConstants.PopupType.BASIC_POPUP,
                                VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT);
                        }

                    }

                    if (settingId == VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION
                        && settingValue == VsmServiceInterfaceConstants.HighwayAssist.ON) {

                        String popUpTitle = "";
                        String popUpContent = "";
                        mPopupFeatureId = settingId;

                        popUpTitle = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.HIGHWAY_ASSIST_TITLE);
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.HIGHWAY_ASSIST_CONTENT);
                        showPopup(VehicleServiceConstants.PopUpId.VALIDATION_POPUPS_STEERING_WHEEL, popUpTitle,
                            popUpContent, VehicleServiceConstants.PopupType.BASIC_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT);

                        mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND);
                        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SEAT_BELT_PULL,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_INDEX_SECOND);

                    }
                }

            }
        }
        exitLog();
    }

    private void setDataBasedOnVehicleModel(int kind, int value) {

        int vehicleModelValue = sPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        int vehicleModelYear = mUtil.getModelYear();
        switch (vehicleModelValue) {
            case VsmServiceInterfaceConstants.VehicleModel.BEV:
            case VsmServiceInterfaceConstants.VehicleModel.COMPASS:
            case VsmServiceInterfaceConstants.VehicleModel.TORO_MCA:
            case VsmServiceInterfaceConstants.VehicleModel.RENEGADE:
            case VsmServiceInterfaceConstants.VehicleModel.DUCATO:
            case VsmServiceInterfaceConstants.VehicleModel.TIPO:
            case VsmServiceInterfaceConstants.VehicleModel.B_UV:
            case VsmServiceInterfaceConstants.VehicleModel.FASTBACK:
            case VsmServiceInterfaceConstants.VehicleModel.D_UV:
            case VsmServiceInterfaceConstants.VehicleModel.PROMASTER:
                if (mSubCmdMap.containsKey(kind)) {
                    int actualValue = mUtil.getActualValue(kind, value);
                    switch (mSubCmdMap.get(kind)) {
                        case VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING_REQ:
                            if (checkandAvoidSameSettingValue(kind, actualValue)) {
                                TraceLog.log(Log.WARN, " VsmFormatter-checkandAvoid-IPC(setStatus)", "kind : "
                                    + kind + " actualValue : " + actualValue);
                                mIpcInterfaceManager.setStatus(kind, actualValue);
                            }
                            break;
                        case VCpuCommands.SUBCMD_TELEMATICS_VEHICLE_SETTING2_REQ:
                            if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.RENEGADE) {
                                notifyStatus(kind, value);
                                sendTelematicSetting2Request(kind, actualValue);
                            } else {
                                if (kind == VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY) {
                                    startTelematicSetting2Timer(kind);
                                }
                                mIpcInterfaceManager.setStatus(kind, actualValue);
                            }
                            break;
                        case VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ:
                            if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.BEV
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.TIPO
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.B_UV
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                                || vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                                notifyStatus(kind, value);
                                sendTelematicSetting3Request(kind, actualValue);
                            } else {
                                mIpcInterfaceManager.setStatus(kind, actualValue);
                            }
                            break;
                        case VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ:
                            if (vehicleModelValue == VsmServiceInterfaceConstants.VehicleModel.COMPASS) {
                                mIpcInterfaceManager.setStatus(kind, actualValue);
                            } else {
                                notifyStatus(kind, value);
                                sendTelematicSetting4Request(kind, actualValue);
                            }
                            break;
                        default:
                            break;
                    }
                }
                break;
            case VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE:
                int actualValue4 = mUtil.getActualValue(kind, value);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_GET_ACTUAL_VALUE_SETTING_ID,
                        kind);
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_GET_ACTUAL_VALUE_SETTING_VALUE,
                            value);
                mIpcInterfaceManager.setStatus(kind, actualValue4);
                break;

            case VsmServiceInterfaceConstants.VehicleModel.DT:
                if (vehicleModelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE) {
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_GET_ACTUAL_VALUE_SETTING_ID,
                            kind);
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_GET_ACTUAL_VALUE_SETTING_VALUE,
                            value);
                    int actualValue5 = mUtil.getActualValue(kind, value);

                    TraceLog.log(Log.INFO, "DT25 VsmFormatter", "kind : " + kind + " actualValue : " + actualValue5);
                    if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) {
                        if (value != VehicleServiceConstants.TRAILER_SETTING_CURRENT_INVALID) {
                            // mIpcInterfaceManager.setStatus(kind, VehicleServiceConstants.
                            // TRAILER_SETTING_CURRENT_INVALID);
                            mSettingWlData.setTrailerSelected((byte) actualValue5);
                            TelematicSettingReq telematicSettingReq  = getTelematicSettingReq();
                            int brakeValue = mUtil.getTrailerValueFromSharedPreferenceDT25(mContext,
                                    VehicleServiceConstants.CURRENT_TRAILER_BRAKE + value,
                                    VehicleServiceConstants.DEFAULT_VALUE);
                            int trailerName = mUtil.getTrailerValueFromSharedPreferenceDT25(mContext,
                                    VehicleServiceConstants.CURRENT_TRAILER_NAME + value,
                                    VehicleServiceConstants.DEFAULT_VALUE);
                            telematicSettingReq.setTrailerSelected((byte) actualValue5);
                            telematicSettingReq.setTrailerBrakeType((byte) brakeValue);
                            telematicSettingReq.setTrailerName((byte) trailerName);
                            mIpcInterfaceManager.setTelematicSettingStatusRequest(IpcManagerConstants
                                            .RequestType.TELEMATIC_REQ_1,
                                    getByteArrayForTelematicRequestForDT25(telematicSettingReq));
                        } else {
                            TraceLog.log(Log.INFO, TAG, "invalid trailer " + value);

                        }
                    } else if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME) {
                        int currentTrailer = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_CURRENT_TRAILER);
                        if (currentTrailer != VehicleServiceConstants.TRAILER_SETTING_CURRENT_INVALID) {
                            String key = VehicleServiceConstants.CURRENT_TRAILER_NAME + currentTrailer;
                            saveTrailerValuesInSharPref(key, actualValue5, currentTrailer);
                            mIpcInterfaceManager.setStatus(kind, actualValue5);
                        }
                    } else if (kind == VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING) {
                        int currentTrailer = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_CURRENT_TRAILER);
                        if (currentTrailer != VehicleServiceConstants.TRAILER_SETTING_CURRENT_INVALID) {
                            String key = VehicleServiceConstants.CURRENT_TRAILER_BRAKE + currentTrailer;
                            saveTrailerValuesInSharPref(key, actualValue5, currentTrailer);
                            mIpcInterfaceManager.setStatus(kind, actualValue5);
                        }
                    } else {
                        mIpcInterfaceManager.setStatus(kind, actualValue5);
                    }

                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, " NOT DT25");
                }
                break;

            default:
                break;
        }
    }

    /**
     * @param kind  : Setting Kind value.
     * @param value : Setting value.
     * @brief Method to send CFG request.
     */
    private void sendCfgRequest(int kind, int value) {
        TraceLog.log(Log.INFO, "VsmFormatter:", "sendCfgRequest(): Kind" + kind + "Value:" + value);
        if (mSubCmdMapPnet.containsKey(kind)) {
            int actualValue = mUtil.getActualValue(kind, value);
            if (kind == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY) {
                notifyStatus(kind, value);
            }
            sendCfgSettingsRequest(kind, actualValue);
        } else {
            TraceLog.log(Log.WARN, "Kind is not in cfg map", "Kind:" + kind);
        }
    }


    /**
     * @param kind        : Setting Kind value
     * @param actualValue : Setting value.
     * @return statusValue : boolean value true or false
     * @brief Method to check the avoid the equal value sending to IPCManager.
     */
    private boolean checkandAvoidSameSettingValue(int kind, int actualValue) {
        entryLog();
        boolean statusValue;
        int hashmapValue = sPropertyValueMap.get(kind);
        if (kind == VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY
            && actualValue == hashmapValue) {
            statusValue = false;
        } else {
            statusValue = true;
        }
        exitLog();
        return statusValue;
    }

    /**
     * @param kind  : Setting Kind value
     * @param value : Setting value.
     * @return statusValue : boolean value true or false
     * @brief Method to check the avoid the equal value sending to IPCManager.
     */
    private boolean checkandAvoidBeforeConvertSettingValue(int kind, int value) {
        entryLog();
        boolean statusValue;
        int hashmapValue = sPropertyValueMap.get(kind);
        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "setStatus(): hashmapValue : "
            + hashmapValue + " - value : " + value);

        if ((kind == VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION
            || kind == VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)
            && value == hashmapValue) {
            statusValue = false;
        } else {
            statusValue = true;
        }
        exitLog();
        return statusValue;
    }

    /**
     * @return TelematicSettingReq : Telematic2 setting request.
     * @brief Method to set the telematic2 setting request.
     */
    public TelematicSettingReq getTelemtic2SettingReq() {
        entryLog();
        TelematicSettingReq telematicSettingReq = new TelematicSettingReq();
        telematicSettingReq.setForwardCollisionSensitivity((byte) ((int) sPropertyValueMap
            .get(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY)));
        telematicSettingReq.setAutoUnlockDoorExit(mSetting2Data.getAutoUnlockDoorExit());
        telematicSettingReq.setFlashLightWLock(mSetting2Data.getFlashLightWLock());
        telematicSettingReq.setHeadlightsOffDelay(mSetting2Data.getHeadlightsOffDelay());
        telematicSettingReq.setLdwIntensity(mSetting2Data.getLdwIntensity());
        telematicSettingReq.setLdwSensibility(mSetting2Data.getLdwSensibility());
        telematicSettingReq.setTyrePressureUnit((byte) ((int) sPropertyValueMap
                .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE)));
        telematicSettingReq.setForwardCollisionWarning(mSetting2Data.getForwardCollisionWarning());
        telematicSettingReq.setForwardCollisionSensitivity(mSetting2Data.getForwardCollisionSensitivity());
        telematicSettingReq.setAutoOnComfort(mSetting2Data.getAutoOnComfort());
        telematicSettingReq.setTrafficSignAssist(mSetting2Data.getTrafficSignAssist());
        telematicSettingReq.setEpbMaintenanceMode(mSetting2Data.getEpbModeFdbkStatus());
        telematicSettingReq.setEvConsumptionUnit(mSetting2Data.getEvConsumptionUnit());
        telematicSettingReq.setPowerLevel(mSetting2Data.getPowerLevel());
        telematicSettingReq.setProfileNumber((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setProfileSaveRecall((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFlVsTlm((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setFrVsTlm((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setAutoFoldMirr((byte) ((int) sPropertyValueMap
            .get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)));
        telematicSettingReq.setBackupCamDelay(mSetting2Data.getBackupCamDelay());
        telematicSettingReq.seteSava(mSetting2Data.geteSave());
        telematicSettingReq.setPedEmBrkWarnAct(mSetting2Data.getPedEmBrkWarnAct());
        telematicSettingReq.setRkeMemoryLinkEnable(mSetting2Data.getRkeMemoryLinkEnable());
        telematicSettingReq.setTrailerLengthBsa(mSetting2Data.getTrailerLengthBsa());
        telematicSettingReq.setRainSensorLevel(mSetting2Data.getRainSensorSensibility());
        telematicSettingReq.setPassiveEntrySelection(mSetting2Data.getPassiveEntrySelection());

        exitLog();
        return telematicSettingReq;
    }

    /**
     * @return TelematicSettingReq : Telematic3 setting request.
     * @brief Method to set the telematic3 setting request.
     */
    public TelematicSettingReq getTelemtic3SettingReq() {
        entryLog();
        TelematicSettingReq telematicSettingReq = new TelematicSettingReq();

        telematicSettingReq.setSoundHornLockUnlock(mSetting3Data.getSoundHornLockUnlock());
        telematicSettingReq.setHeatedSeatFlStatus((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setHeatedSeatFrStatus((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setVentedSeatFlStatus((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setVentedSeatFrStatus((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setHeatedSteeringWheelStatus((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setSpeedUnit(mSetting3Data.getSpeed());
        telematicSettingReq.setDrowsyDriverAlert(mSetting3Data.getDrowsyDriverAlert());
        telematicSettingReq.setAutoHold(mSetting3Data.getAutoHold());
        telematicSettingReq.setActLaneMgt(mSetting3Data.getActLaneMgt());
        telematicSettingReq.setActLaneMgtStrength(mSetting3Data.getActLaneMgtStrength());
        telematicSettingReq.setReserved((byte) IpcManagerConstants.DEFAULT_INT_VALUE);
        telematicSettingReq.setHwaWhlVib(mSetting3Data.getHwaWhlVib());
        telematicSettingReq.setSvcDelay(mSetting3Data.getSvcDelay());
        telematicSettingReq.setSvcGuidelines(mSetting3Data.getSvcGuidelines());
        telematicSettingReq.setTrafficSignInfo(mSetting3Data.getTrafficSignInfo());

        exitLog();
        return telematicSettingReq;
    }

    /**
     * @return TelematicSettingReq : Telematic4 setting request.
     * @brief Method to set the telematic4 setting request.
     */
    public TelematicSettingReq getTelemtic4SettingReq() {
        entryLog();
        TelematicSettingReq telematicSettingReq = new TelematicSettingReq();

        telematicSettingReq.setTrafficSignWarn(mSetting4Data.getTrafficSignWarn());
        telematicSettingReq.setSignCaptureModeReq(mSetting4Data.getSignCaptureModeReq());
        telematicSettingReq.setNewSpdZoneInd(mSetting4Data.getNewSpdZoneIndReq());
        telematicSettingReq.setEchargeSocRange(mSetting4Data.getEchargeSocRange());
        telematicSettingReq.setGreetingLightLevel(mSetting4Data.getGreetingLightLevel());
        telematicSettingReq.setHeadLightWipers(mSetting4Data.getHeadlampOnWithWiperEnable());

        exitLog();
        return telematicSettingReq;
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send Telematic Setting 2 Request
     */
    private void sendTelematicSetting2Request(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_TELEMATIC2_REQ,
            new Integer[]{settingId, settingValue});
        startTelematicSetting2Timer(settingId);

        TelematicSettingReq telematicSettingReq = getTelemtic2SettingReq();
        int[] data = ComfortSeatServiceManager.getInstance().getComfortSeatFeatureValues();
        if (data != null) {
            telematicSettingReq.setFlVsTlm((byte) data[IpcManagerConstants
                .ComfortSeatFeatureValues.FLVSTLM]);
            telematicSettingReq.setFrVsTlm((byte) data[IpcManagerConstants
                .ComfortSeatFeatureValues.FRVSTLM]);
        }
        int[] personalAccData = mPersonalAccountSettingsManager.getPersonalAccData();
        if (personalAccData != null) {
            telematicSettingReq.setProfileNumber((byte)
                personalAccData[IpcManagerConstants.PersonalAccData.PROFILE_NUMBER]);
            telematicSettingReq.setProfileSaveRecall((byte)
                personalAccData[IpcManagerConstants.PersonalAccData.PROFILE_SAVE_RECALL]);
        }

        mTelematicsVehicleSetting2Request = new TelematicsVehicleSetting2Request(settingId,
            settingValue, telematicSettingReq);

        mVehicleCpuComManager.sendCommand(mTelematicsVehicleSetting2Request);
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send Telematic Setting 3 Request
     */
    private void sendTelematicSetting3Request(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_TELEMATIC3_REQ,
            new Integer[]{settingId, settingValue});
        startTelematicSetting3Timer(settingId);
        TelematicSettingReq telematicSettingReq = getTelemtic3SettingReq();

        mTelematicIpcSetting3Request = new TelematicsVehicleSetting3Request(settingId,
            settingValue, telematicSettingReq);

        mVehicleCpuComManager.sendCommand(mTelematicIpcSetting3Request);
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send Telematic Setting 4 Request
     */
    private void sendTelematicSetting4Request(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_TELEMATIC4_REQ,
            new Integer[]{settingId, settingValue});
        startTelematicSetting4Timer(settingId);
        TelematicSettingReq telematicSettingReq = getTelemtic4SettingReq();

        mTelematicIpcSetting4Request = new TelematicsVehicleSetting4Request(settingId,
            settingValue, telematicSettingReq);

        mVehicleCpuComManager.sendCommand(mTelematicIpcSetting4Request);
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send CFG Request Request
     */
    private void sendCfgSettingsRequest(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_TELEMATIC4_REQ,
            new Integer[]{settingId, settingValue});
        //ToDo :-Start timer here
        //ToDo Create object for CFG request POJO class to fill data in each byte position
        //ToDo Create object of CFG request class that extends AbstractCommand and set values.
        //ToDo Send Command
        startCfgRequestSettingTimer(settingId);
        CfgRqSettingReq cfgRqSettingReq = new CfgRqSettingReq();
        cfgRqSettingReq.setCfgFeature(mCfgFeatureIdMap.get(settingId).byteValue());
        if (mUtil.isCfgSetRequired(settingId)) {
            cfgRqSettingReq.setCfgStatRq(CpuComServiceConstants.CfgStatRq.CFG_SPEC);
            cfgRqSettingReq.setCfgSet((byte) settingValue);
        } else {
            cfgRqSettingReq.setCfgStatRq((byte) settingValue);
            cfgRqSettingReq.setCfgSet(CpuComServiceConstants.CfgStatRq.CFG_DEF);
        }
        CfgRqSettingRequest cfgRqSettingRequest = new CfgRqSettingRequest(cfgRqSettingReq);
        mVehicleCpuComManager.sendCommand(cfgRqSettingRequest);
        exitLog();
    }


    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send CFG Request Request
     */
    private void sendCfgUnitSettingsRequest(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_SET_TELEMATIC4_REQ,
            new Integer[]{settingId, settingValue});
        //ToDo :-Start timer here
        //ToDo Create object for CFG request POJO class to fill data in each byte position
        //ToDo Create object of CFG request class that extends AbstractCommand and set values.
        //ToDo Send Command
        startCfgRequestSettingTimer(settingId);
        CfgRqSettingReq cfgRqSettingReq = new CfgRqSettingReq();
        cfgRqSettingReq.setCfgFeature(mCfgFeatureIdUnitMap.get(settingId).byteValue());
        if (mUtil.isCfgSetRequired(settingId)) {
            cfgRqSettingReq.setCfgStatRq(CpuComServiceConstants.CfgStatRq.CFG_SPEC);
            cfgRqSettingReq.setCfgSet((byte) settingValue);
        } else {
            cfgRqSettingReq.setCfgStatRq((byte) settingValue);
            cfgRqSettingReq.setCfgSet(CpuComServiceConstants.CfgStatRq.CFG_DEF);
        }
        CfgRqSettingRequest cfgRqSettingRequest = new CfgRqSettingRequest(cfgRqSettingReq);
        mVehicleCpuComManager.sendCommand(cfgRqSettingRequest);
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send Radio_A4 Request.
     */
    private void sendRadioA4Request(int settingId, int settingValue) {
        entryLog();

        RadioA4Request radioA4Request = new RadioA4Request();
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE:
                if (mUtil.isDT25()) {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getTrailerNumForTtpm(settingValue));
                } else {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getActualValue(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER, settingValue));
                }
                break;

            case VsmServiceInterfaceConstants.Kind.CLEAR_TRLR_TPM_SETTINGS:
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.CLEAR_TRLR_TPM_SETTINGS,
                    VehicleServiceConstants.INITIAL_VALUE);
                if (settingValue == VehicleServiceConstants.INITIAL_VALUE) {
                    radioA4Request.setClearTrlrTpmSettings((byte) VehicleServiceConstants.INITIAL_VALUE);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM:
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING,
                    VehicleServiceConstants.INITIAL_VALUE_ONE);
                radioA4Request.setProgramSingleTpm((byte) settingValue);

                if (mUtil.isDT25()) {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getTrailerNumForTtpm(
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
                } else {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getActualValue(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
                }
                break;

            case VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM_RESET:
                radioA4Request.setProgramSingleTpm((byte) settingValue);
                break;

            case VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING:
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING,
                    VehicleServiceConstants.INITIAL_VALUE_ONE);
                radioA4Request.setStartTpmProgramming((byte) settingValue);
                if (settingValue == VehicleServiceConstants.INITIAL_VALUE_ONE) {
                    radioA4Request.setStopTpmProgramming((byte) VehicleServiceConstants.INITIAL_VALUE);
                }
                if (mUtil.isDT25()) {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getTrailerNumForTtpm(
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
                } else {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getActualValue(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
                }
                break;

            case VsmServiceInterfaceConstants.Kind.STOP_TPM_PROGRAMMING:
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING,
                    VehicleServiceConstants.INITIAL_VALUE);
                radioA4Request.setStopTpmProgramming((byte) settingValue);
                if (settingValue == VehicleServiceConstants.INITIAL_VALUE_ONE) {
                    radioA4Request.setStartTpmProgramming((byte) VehicleServiceConstants.INITIAL_VALUE);
                }
                break;

            case VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS:

                /*SET_NUMBER_OF_AXLES and SET_NUMBER_OF_TIRES Kinds are used to determine if target tire
                pressure is set from Setup All Tires screen or Set Target Tire Pressure screen.*/
                if (mUtil.isDT25()) {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getTrailerNumForTtpm(
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
                } else {
                    radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getActualValue(
                            VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
                }
                radioA4Request.setTrlTpmSetPressBsm((byte) (settingValue >> 8));
                radioA4Request.setTrlTpmSetPressLsm((byte) (settingValue & 0xff));
                if ((sPropertyValueMap.get(
                    VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_TIRES).byteValue() != INITIAL_VALUE)
                    && (sPropertyValueMap.get(
                    VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_AXLES).byteValue() != INITIAL_VALUE)) {
                    radioA4Request.setNumOfTrlAxles(sPropertyValueMap.get(
                        VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_AXLES).byteValue());
                    radioA4Request.setNumOfTrlTires((byte) mUtil.getActualValue(
                        VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES,
                        sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_TIRES)));
                    sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_AXLES,
                        VehicleServiceConstants.INITIAL_VALUE);
                    sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_NUMBER_OF_TIRES,
                        VehicleServiceConstants.INITIAL_VALUE);
                }
                break;

            default:
                break;
        }
        mVehicleCpuComManager.sendCommand(new RadioA4SettingRequest(radioA4Request));
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send Radio_A4 Request.
     */
    private void sendRadioA4RequestForDeleteTire(int settingId, int settingValue) {
        entryLog();
        RadioA4Request radioA4Request = new RadioA4Request();
        if (mUtil.isDT25()) {
            radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getTrailerNumForTtpm(
                    (int) sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
        } else {
            radioA4Request.setSelectedTpmTrlrNum((byte) mUtil.getActualValue(
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                    (int) sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER)));
        }
        mRadioA4SettingRequest = new RadioA4SettingRequest(settingId, settingValue, radioA4Request);
        mVehicleCpuComManager.sendCommand(mRadioA4SettingRequest);
        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED,
            VsmServiceConstants.INITIAL_VALUE);
        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES,
            VehicleServiceConstants.INITIAL_VALUE_TWO);
        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES,
            VehicleServiceConstants.INITIAL_VALUE_FOUR);

        exitLog();
    }

    /**
     * @param telematicSettingReq : telematic data.
     * @return byte[] : byte array of telematic data.
     * @brief This method used to get byte array of telematic request.
     */
    private byte[] getByteArrayForTelematicRequestForWl(TelematicSettingReq telematicSettingReq) {
        entryLog();
        byte[] vehicleSettingData = new byte[]{
            telematicSettingReq.getActLaneMgt(),
            telematicSettingReq.getActLaneMgtStrength(),
            telematicSettingReq.getAmbientLightingLevel(),
            telematicSettingReq.getAutoFoldMirr(),
            telematicSettingReq.getAutoHighBeamEnable(),
            telematicSettingReq.getAutoParkBrake(),
            telematicSettingReq.getAutoShowOffRoad(),
            telematicSettingReq.getAutoUnlockDoorExit(),
            telematicSettingReq.getBackupCamDelay(),
            telematicSettingReq.getBsdEnable(),
            telematicSettingReq.getCallAction(),
            telematicSettingReq.getCallRequest(),
            telematicSettingReq.getClearPersonalData(),
            telematicSettingReq.getConsumptionUnit(),
            telematicSettingReq.getCorneringEnable(),
            telematicSettingReq.getDistanceUnit(),
            telematicSettingReq.getDrlEnable(),
            telematicSettingReq.getDrowsyDriverAlert(),
            telematicSettingReq.getCameraDynamicGrid(),
            telematicSettingReq.getEasyExitD(),
            telematicSettingReq.getEcMirrorStatus(),
            telematicSettingReq.getEngOffPwrDelay(),
            telematicSettingReq.getEpbMaintenanceMode(),
            telematicSettingReq.getFlHsTlm(),
            telematicSettingReq.getFlVsTlm(),
            telematicSettingReq.getFlashLightWLock(),
            telematicSettingReq.getFrHsTlm(),
            telematicSettingReq.getFrVsTlm(),
            telematicSettingReq.getForwardCollisionSensitivity(),
            telematicSettingReq.getForwardCollisionWarning(),
            telematicSettingReq.getFwrdCamGuidelines(),
            telematicSettingReq.getGreetingLightsEnable(),
            telematicSettingReq.getHandsfreeLiftgate(),
            telematicSettingReq.getHeadlightDip(),
            telematicSettingReq.getHeadlightsOffDelay(),
            telematicSettingReq.getHeadLightWipers(),
            telematicSettingReq.getHillStartAssist(),
            telematicSettingReq.getHourMode(),
            telematicSettingReq.getHpUnit(),
            telematicSettingReq.getHswTlm(),
            telematicSettingReq.getHwaWhlVib(),
            telematicSettingReq.getIlluminatedApproach(),
            telematicSettingReq.getIntAccentLight(),
            telematicSettingReq.getLanguage(),
            telematicSettingReq.getLdwIntensity(),
            telematicSettingReq.getLdwSensibility(),
            telematicSettingReq.getMotorizedBelt(),
            telematicSettingReq.getNavigationRepetition(),
            telematicSettingReq.getNewSpdZoneInd(),
            telematicSettingReq.getNightVision(),
            telematicSettingReq.getPaddleShifter(),
            telematicSettingReq.getPamChimeVolumeFront(),
            telematicSettingReq.getPamChimeVolumeRear(),
            telematicSettingReq.getPassiveEntry(),
            telematicSettingReq.getPedEmBrkWarnAct(),
            telematicSettingReq.getPhoneRepetition(),
            telematicSettingReq.getPlgAlert(),
            telematicSettingReq.getPrivacyMode(),
            telematicSettingReq.getProximityWu(),
            telematicSettingReq.getRainSensorLevel(),
            telematicSettingReq.getRdyToDrive(),
            telematicSettingReq.getRearBrkAsst(),
            telematicSettingReq.getRemoteDoorUnlock(),
            telematicSettingReq.getRemStNrmlStEnbl(),
            telematicSettingReq.getRestoreApp(),
            telematicSettingReq.getRestoreDefaultSetting(),
            telematicSettingReq.getRkeMemoryLinkEnable(),
            telematicSettingReq.getSdw(),
            telematicSettingReq.getSoundHornLock(),
            telematicSettingReq.getSoundHornRemoteStart(),
            telematicSettingReq.getSpeedUnit(),
            telematicSettingReq.getSpeedLockDoorEnable(),
            telematicSettingReq.getSteerDirectLghts(),
            telematicSettingReq.getSteerFeel(),
            telematicSettingReq.getSuspAutoEntExt(),
            telematicSettingReq.getSuspAuxMode(),
            telematicSettingReq.getSuspDispMessage(),
            telematicSettingReq.getSuspTireJack(),
            telematicSettingReq.getSvcDelay(),
            telematicSettingReq.getSvcGuidelines(),
            telematicSettingReq.getTemperatureUnit(),
            telematicSettingReq.getTheftAlarmNotification(),
            telematicSettingReq.getThirdRowPwRlkt(),
            telematicSettingReq.getTiltMirrRev(),
            telematicSettingReq.getTireFillAlert(),
            telematicSettingReq.getTorqueUnit(),
            telematicSettingReq.getTrafficSignInfo(),
            telematicSettingReq.getTrafficSignWarn(),
            telematicSettingReq.getTrailName(),
            telematicSettingReq.getTyrePressureUnit(),
            telematicSettingReq.getVirtualWall(),
            telematicSettingReq.getWiFi(),
            telematicSettingReq.getWindowsWithFob(),
        };

        exitLog();
        return vehicleSettingData;
    }

    /**
     * @brief This method used to get byte array of telematic request.
     * @param  telematicSettingReq : telematic data.
     * @return byte[] : byte array of telematic data.
     */
    private byte[] getByteArrayForTelematicRequestForWl23(TelematicSettingReq telematicSettingReq) {
        entryLog();
        byte[] vehicleSettingData = new byte[]{
                telematicSettingReq.getActLaneMgt(),
                telematicSettingReq.getActLaneMgtStrength(),
                telematicSettingReq.getAmbientLightingLevel(),
                telematicSettingReq.getAutoFoldMirr(),
                telematicSettingReq.getAutoHighBeamEnable(),
                telematicSettingReq.getAutoParkBrake(),
                telematicSettingReq.getAutoShowOffRoad(),
                telematicSettingReq.getAutoUnlockDoorExit(),
                telematicSettingReq.getBackupCamDelay(),
                telematicSettingReq.getBsdEnable(),
                telematicSettingReq.getCallAction(),
                telematicSettingReq.getCallRequest(),
                telematicSettingReq.getClearPersonalData(),
                telematicSettingReq.getConsumptionUnit(),
                telematicSettingReq.getCorneringEnable(),
                telematicSettingReq.getDistanceUnit(),
                telematicSettingReq.getDrlEnable(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getCameraDynamicGrid(),
                telematicSettingReq.getEasyExitD(),
                telematicSettingReq.getEcMirrorStatus(),
                telematicSettingReq.getEngOffPwrDelay(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getFlHsTlm(),
                telematicSettingReq.getFlVsTlm(),
                telematicSettingReq.getFlashLightWLock(),
                telematicSettingReq.getFrHsTlm(),
                telematicSettingReq.getFrVsTlm(),
                telematicSettingReq.getForwardCollisionSensitivity(),
                telematicSettingReq.getForwardCollisionWarning(),
                telematicSettingReq.getFwrdCamGuidelines(),
                telematicSettingReq.getGreetingLightsEnable(),
                telematicSettingReq.getHandsfreeLiftgate(),
                telematicSettingReq.getHeadlightDip(),
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getHeadLightWipers(),
                telematicSettingReq.getHillStartAssist(),
                telematicSettingReq.getHourMode(),
                telematicSettingReq.getHpUnit(),
                telematicSettingReq.getHswTlm(),
                telematicSettingReq.getHwaWhlVib(),
                telematicSettingReq.getIlluminatedApproach(),
                telematicSettingReq.getIntAccentLight(),
                telematicSettingReq.getLanguage(),
                telematicSettingReq.getLdwIntensity(),
                telematicSettingReq.getLdwSensibility(),
                telematicSettingReq.getMotorizedBelt(),
                telematicSettingReq.getNavigationRepetition(),
                telematicSettingReq.getNewSpdZoneInd(),
                telematicSettingReq.getNightVision(),
                telematicSettingReq.getPaddleShifter(),
                telematicSettingReq.getPamChimeVolumeFront(),
                telematicSettingReq.getPamChimeVolumeRear(),
                telematicSettingReq.getPassiveEntry(),
                telematicSettingReq.getPedEmBrkWarnAct(),
                telematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getPlgAlert(),
                telematicSettingReq.getPrivacyMode(),
                telematicSettingReq.getProximityWu(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getRdyToDrive(),
                telematicSettingReq.getRearBrkAsst(),
                telematicSettingReq.getRemoteDoorUnlock(),
                telematicSettingReq.getRemStNrmlStEnbl(),
                telematicSettingReq.getRestoreApp(),
                telematicSettingReq.getRestoreDefaultSetting(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                telematicSettingReq.getSdw(),
                telematicSettingReq.getSoundHornLock(),
                telematicSettingReq.getSoundHornRemoteStart(),
                telematicSettingReq.getSpeedUnit(),
                telematicSettingReq.getSpeedLockDoorEnable(),
                telematicSettingReq.getSteerDirectLghts(),
                telematicSettingReq.getSteerFeel(),
                telematicSettingReq.getSuspAutoEntExt(),
                telematicSettingReq.getSuspAuxMode(),
                telematicSettingReq.getSuspDispMessage(),
                telematicSettingReq.getSuspTireJack(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                telematicSettingReq.getTemperatureUnit(),
                telematicSettingReq.getTheftAlarmNotification(),
                telematicSettingReq.getThirdRowPwRlkt(),
                telematicSettingReq.getTiltMirrRev(),
                telematicSettingReq.getTireFillAlert(),
                telematicSettingReq.getTorqueUnit(),
                telematicSettingReq.getTrafficSignInfo(),
                telematicSettingReq.getTrafficSignWarn(),
                telematicSettingReq.getTrailName(),
                telematicSettingReq.getTyrePressureUnit(),
                telematicSettingReq.getVirtualWall(),
                telematicSettingReq.getWiFi(),
                telematicSettingReq.getWindowsWithFob(),
                telematicSettingReq.getFoaAlertType(),
        };

        exitLog();
        return vehicleSettingData;
    }

    /**
     * @param telematicSettingReq : telematic data.
     * @return byte[] : byte array of telematic data.
     * @brief This method used to get byte array of telematic request.
     */
    private byte[] getByteArrayForTelematicRequest(TelematicSettingReq telematicSettingReq) {
        entryLog();
        byte[] telematicData = new byte[]{
            telematicSettingReq.getAmbientLightingLevel(),
            telematicSettingReq.getAutoHighBeamEnable(),
            telematicSettingReq.getBsdEnable(),
            telematicSettingReq.getConsumptionUnit(),
            telematicSettingReq.getCorneringEnable(),
            telematicSettingReq.getDistanceUnit(),
            telematicSettingReq.getDrlEnable(),
            telematicSettingReq.getExternalLightSensorLevel(),
            telematicSettingReq.getGreetingLightsEnable(),
            telematicSettingReq.getPassiveEntry(),
            telematicSettingReq.getRainSensorLevel(),
            telematicSettingReq.getRemoteDoorUnlock(),
            telematicSettingReq.getResetTripA(),
            telematicSettingReq.getResetTripB(),
            telematicSettingReq.getSdw(),
            telematicSettingReq.getSdwChimeVolume(),
            telematicSettingReq.getSoundHornLock(),
            telematicSettingReq.getSoundHornRemoteStart(),
            telematicSettingReq.getSpeedLockDoorEnable(),
            telematicSettingReq.getTemperatureUnit(),
            telematicSettingReq.getLanguage(),
            telematicSettingReq.getHourMode(),
            telematicSettingReq.getPamAlertMode(),
            telematicSettingReq.getPamChimeVolumeFront(),
            telematicSettingReq.getPamChimeVolumeRear(),
            telematicSettingReq.getCameraDynamicGrid(),
            telematicSettingReq.getGreetingLightLevel(),
            telematicSettingReq.getAutoParkBrake(),
            telematicSettingReq.getFlHsTlm(),
            telematicSettingReq.getFrHsTlm(),
            telematicSettingReq.getHswTlm(),
            telematicSettingReq.getPhoneRepetition(),
            telematicSettingReq.getNavigationRepetition()};
        exitLog();
        return telematicData;
    }

    /**
     * @brief This method used to get byte array of telematic request.
     * @param  telematicSettingReq : telematic data.
     * @return byte[] : byte array of telematic data.
     */
    @Override
    public byte[] getByteArrayForTelematicRequestForDT25(TelematicSettingReq telematicSettingReq) {
        entryLog();
        byte[] vehicleSettingData = new byte[]{
                telematicSettingReq.getActLaneMgt(),
                telematicSettingReq.getActLaneMgtStrength(),
                telematicSettingReq.getAmbientLightingLevel(),
                telematicSettingReq.getAutoFoldMirr(),
                telematicSettingReq.getAutoHighBeamEnable(),
                telematicSettingReq.getAutoParkBrake(),
                telematicSettingReq.getAutoShowOffRoad(),
                telematicSettingReq.getAutoUnlockDoorExit(),
                telematicSettingReq.getBackupCamDelay(),
                telematicSettingReq.getBsdEnable(),
                telematicSettingReq.getCallAction(),
                telematicSettingReq.getCallRequest(),
                telematicSettingReq.getClearPersonalData(),
                telematicSettingReq.getConsumptionUnit(),
                telematicSettingReq.getCorneringEnable(),
                telematicSettingReq.getDistanceUnit(),
                telematicSettingReq.getDrlEnable(),
                telematicSettingReq.getDrowsyDriverAlert(),
                telematicSettingReq.getCameraDynamicGrid(),
                telematicSettingReq.getEasyExitD(),
                telematicSettingReq.getEcMirrorStatus(),
                telematicSettingReq.getEngOffPwrDelay(),
                telematicSettingReq.getEpbMaintenanceMode(),
                telematicSettingReq.getFlHsTlm(),
                telematicSettingReq.getFlVsTlm(),
                telematicSettingReq.getFlashLightWLock(),
                telematicSettingReq.getFrHsTlm(),
                telematicSettingReq.getFrVsTlm(),
                telematicSettingReq.getForwardCollisionSensitivity(),
                telematicSettingReq.getForwardCollisionWarning(),
                telematicSettingReq.getFwrdCamGuidelines(),
                telematicSettingReq.getGreetingLightsEnable(),
                telematicSettingReq.getHandsfreeLiftgate(),
                telematicSettingReq.getHeadlightDip(),
                telematicSettingReq.getHeadlightsOffDelay(),
                telematicSettingReq.getHeadLightWipers(),
                telematicSettingReq.getHillStartAssist(),
                telematicSettingReq.getHourMode(),
                telematicSettingReq.getHpUnit(),
                telematicSettingReq.getHswTlm(),
                telematicSettingReq.getHwaWhlVib(),
                telematicSettingReq.getIlluminatedApproach(),
                telematicSettingReq.getIntAccentLight(),
                telematicSettingReq.getLanguage(),
                telematicSettingReq.getLdwIntensity(),
                telematicSettingReq.getLdwSensibility(),
                telematicSettingReq.getMotorizedBelt(),
                telematicSettingReq.getNavigationRepetition(),
                telematicSettingReq.getNewSpdZoneInd(),
                telematicSettingReq.getNightVision(),
                telematicSettingReq.getPaddleShifter(),
                telematicSettingReq.getPamChimeVolumeFront(),
                telematicSettingReq.getPamChimeVolumeRear(),
                telematicSettingReq.getPassiveEntry(),
                telematicSettingReq.getPedEmBrkWarnAct(),
                telematicSettingReq.getPhoneRepetition(),
                telematicSettingReq.getPlgAlert(),
                telematicSettingReq.getPrivacyMode(),
                telematicSettingReq.getProximityWu(),
                telematicSettingReq.getRainSensorLevel(),
                telematicSettingReq.getRdyToDrive(),
                telematicSettingReq.getRearBrkAsst(),
                telematicSettingReq.getRemoteDoorUnlock(),
                telematicSettingReq.getRemStNrmlStEnbl(),
                telematicSettingReq.getRestoreApp(),
                telematicSettingReq.getRestoreDefaultSetting(),
                telematicSettingReq.getRkeMemoryLinkEnable(),
                telematicSettingReq.getSdw(),
                telematicSettingReq.getSoundHornLock(),
                telematicSettingReq.getSoundHornRemoteStart(),
                telematicSettingReq.getSpeedUnit(),
                telematicSettingReq.getSpeedLockDoorEnable(),
                telematicSettingReq.getSteerDirectLghts(),
                telematicSettingReq.getSteerFeel(),
                telematicSettingReq.getSuspAutoEntExt(),
                telematicSettingReq.getSuspAuxMode(),
                telematicSettingReq.getSuspDispMessage(),
                telematicSettingReq.getSuspTireJack(),
                telematicSettingReq.getSvcDelay(),
                telematicSettingReq.getSvcGuidelines(),
                telematicSettingReq.getTemperatureUnit(),
                telematicSettingReq.getTheftAlarmNotification(),
                telematicSettingReq.getThirdRowPwRlkt(),
                telematicSettingReq.getTiltMirrRev(),
                telematicSettingReq.getTireFillAlert(),
                telematicSettingReq.getTorqueUnit(),
                telematicSettingReq.getTrafficSignInfo(),
                telematicSettingReq.getTrafficSignWarn(),
                telematicSettingReq.getTrailName(),
                telematicSettingReq.getTyrePressureUnit(),
                telematicSettingReq.getVirtualWall(),
                telematicSettingReq.getWiFi(),
                telematicSettingReq.getWindowsWithFob(),
                telematicSettingReq.getFoaAlertType(),
            VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF,
            VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF,
                telematicSettingReq.getActiveParkMode(),
                telematicSettingReq.getActiveParkProxChime(),
            0,
                telematicSettingReq.getPowerSideStep(),
            VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF,
                telematicSettingReq.getSuspFlshLghtWithLower(),
                telematicSettingReq.getSuspSoundHrnWithLower(),
                telematicSettingReq.getTrailerBrakeType(),
                telematicSettingReq.getTrailerName(),
                telematicSettingReq.getTrailerSelected(),
                telematicSettingReq.getSaftyTrailerBlindspot(),
        };

        exitLog();
        return vehicleSettingData;
    }

    /**
     * @param telematicSettingReq : telematic setting request.
     * @return byte[] : telematic setting2 data byte array
     * @brief Method to fill the data.
     */
    private byte[] getByteArrayForTelematicRequest2(TelematicSettingReq telematicSettingReq) {
        entryLog();
        byte[] vehicleSetting2Data = new byte[]{
            telematicSettingReq.getAutoUnlockDoorExit(),
            telematicSettingReq.getFlashLightWLock(),
            telematicSettingReq.getHeadlightsOffDelay(),
            telematicSettingReq.getLdwIntensity(),
            telematicSettingReq.getLdwSensibility(),
            telematicSettingReq.getTyrePressureUnit(),
            telematicSettingReq.getForwardCollisionWarning(),
            telematicSettingReq.getForwardCollisionSensitivity(),
            telematicSettingReq.getAutoOnComfort(),
            telematicSettingReq.getTrafficSignAssist(),
            telematicSettingReq.getEpbMaintenanceMode(),
            telematicSettingReq.getEvConsumptionUnit(),
            telematicSettingReq.getPowerLevel(),
            telematicSettingReq.getProfileNumber(),
            telematicSettingReq.getProfileSaveRecall(),
            telematicSettingReq.getFlVsTlm(),
            telematicSettingReq.getFrVsTlm(),
            telematicSettingReq.getAutoFoldMirr(),
            telematicSettingReq.getBackupCamDelay(),
            telematicSettingReq.geteSave(),
            telematicSettingReq.getPedEmBrkWarnAct(),
            telematicSettingReq.getRkeMemoryLinkEnable(),
            telematicSettingReq.getPassiveEntrySelection(),
        };
        exitLog();
        return vehicleSetting2Data;
    }

    /**
     * @param settingId    : Setting Kind Id.
     * @param settingValue : Setting value.
     * @brief Method to send request to VehicleCpuComManager to set Manual Display Mode data.
     */
    private void sendManualDisplayModeData(int settingId, int settingValue) {
        entryLog();
        byte[] data = new byte[VsmServiceConstants
            .MANUAL_DISPLAY_BRIGHTNESS_REQUEST_DATA_LENGTH];
        if (settingId == VsmServiceInterfaceConstants.Kind
            .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON) {
            data[VsmServiceConstants.DISPLAY_MODE_BRIGHTNESS_SET_POSITION]
                = VsmServiceConstants.DISPLAY_MODE_HEADLIGHT_ON;
        } else if (settingId == VsmServiceInterfaceConstants.Kind
            .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF) {
            data[VsmServiceConstants.DISPLAY_MODE_BRIGHTNESS_SET_POSITION]
                = VsmServiceConstants.DISPLAY_MODE_HEADLIGHT_OFF;
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "sendManualDisplayModeData : " + settingId);
        }
        data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_SET_POSITION]
            = (byte) settingValue;
        mVehicleCpuComManager.sendCommand(new ManualDisplayModeBrightnessSetRequestCommand(data));
        exitLog();
    }

    /**
     * @param settingId    : setting id to store in Profile Db.
     * @param settingValue : setting value to respective id to store in Db.
     * @brief Method to insert values in Profile DB using Personal Account Manager.
     */
    private void insertDataToProfileDb(int settingId, int settingValue) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_INSERT_TO_PROFILE_DB,
                "settingId :" + settingId + "settingvalue :" + settingValue);
        mPersonalAccountSettingsManager.setDataToPersonalAccountDb(settingId, settingValue);
        exitLog();
    }

    /**
     * @param propertyName : Property Name.
     * @return int : property value
     * @breif Method to get external temperature property value based on unit.
     */
    public int sendPropertyValue(int propertyName) {

        entryLog();
        int value = VsmServiceInterfaceConstants.Kind.SETTINGS_SNA;
        TelematicSettingReq telematicSettingReq = getTelematicSettingReq();
        switch (propertyName) {

            case VsmServiceInterfaceConstants.Kind.EXTERNAL_TEMP:

                if (mSettingData.getTemperatureUnit() == CpuComServiceConstants.TemperatureUnit
                    .CELSIUS) {

                    value = mETempData.getExternalTemperatureCVal();
                } else if (telematicSettingReq.getTemperatureUnit() == CpuComServiceConstants
                    .TemperatureUnit.FAHRENHEIT) {

                    value = mETempData.getExternalTemperatureFVal();
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "EXTERNAL_TEMP NOT EXPECTED VALUE");
                }
                break;

            case VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE:

                if (telematicSettingReq.getTemperatureUnit() == CpuComServiceConstants
                    .TemperatureUnit.CELSIUS) {

                    value = VsmServiceConstants.TemperatureUnitId.CELSIUS;
                } else if (telematicSettingReq.getTemperatureUnit() == CpuComServiceConstants
                    .TemperatureUnit.FAHRENHEIT) {

                    value = VsmServiceConstants.TemperatureUnitId.FAHRENHEIT;
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "UNITS_TEMPERATURE NOT EXPECTED VALUE");
                }
                break;


            default:
                value = mUtil.getPropertyValueMap().get(propertyName);

                break;

        }
        exitLog();
        return value;
    }

    /**
     * @param data Epv data value.
     * @brief Extracting data for the Epv response.
     */
    private void extractingEpbModeData(byte[] data) {
        entryLog();
        int vehicleModel = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        TraceLog.log(TAG, "vehicleModel " + vehicleModel);
        if ((vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                || mUtil.isDT25()) && data != null) {
            int epbModeStatus = mEpbMaintenanceResponseStructure.getMaintenanceModeStatus();
            int epbModeFdbkStatus = mEpbMaintenanceResponseStructure.getHmiIndication();
            /*
             * Setting the response data
             */
            mEpbMaintenanceResponseStructure.setmData(data);
            if (((epbModeStatus != mEpbMaintenanceResponseStructure.getMaintenanceModeStatus()
                && mEpbMaintenanceResponseStructure.getMaintenanceModeStatus()
                != VsmServiceInterfaceConstants.EpbMaintenanceMode.ON)
                || mEpbMaintenanceResponseStructure.getHmiIndication() > VsmServiceInterfaceConstants
                .EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED)
                && mEpbMaintenanceModeTimer.isRunning()) {
                mEpbMaintenanceModeTimer.stop();
            }
            if (epbModeStatus != mEpbMaintenanceResponseStructure.getMaintenanceModeStatus()) {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                    mEpbMaintenanceResponseStructure.getMaintenanceModeStatus());
                handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                    mEpbMaintenanceResponseStructure.getMaintenanceModeStatus());
            } else if (epbModeFdbkStatus != mEpbMaintenanceResponseStructure.getHmiIndication()) {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
                    mEpbMaintenanceResponseStructure.getMaintenanceModeStatus());
                handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
                    mEpbMaintenanceResponseStructure.getHmiIndication());
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "extractingEpbModeData NOT EXPECTED VALUE : " + epbModeStatus);
            }

        }
        exitLog();
    }

    /**
     * @brief Method to notify the status
     * @param data :Received from ipcmanager
     */
    private void setSettingWl23Command(byte[] data) {

        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.FOA_ALERT_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FOA_ALERT_TYPE]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FOA_ALERT_TYPE]
                != mSettingWl23Data.getFoaAlertType()) {
            mSettingWl23Data.setFoaAlertType(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.FOA_ALERT_TYPE]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.FOA_ALERT_TYPE]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT_WL23,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .REAR_SEAT_ALERT_WL23));
        }

        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH]
                != mSettingWl23Data.getTsiOffsetKph()) {

            mSettingWl23Data.setTsiOffsetKph(data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_KPH]);
            if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_SPEED) == VehicleServiceConstants.SpeedUnitWlId.KPH) {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "setSettingWl23Command KPH_WL23 value: "
                                + sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                .TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23));
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                        sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                .TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23));
            }

        }

        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH]
                != mSettingWl23Data.getTsiOffsetMph()) {

            mSettingWl23Data.setTsiOffsetMph(data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.TSI_OFFSET_MPH]);
            if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_SPEED) == VehicleServiceConstants.SpeedUnitWlId.MPH) {
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG,
                        "setSettingWl23Command MPH_WL23 value: "
                                + sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                .TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23));
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                        sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                .TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23));
            }
        }

        //5
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_PWRMD
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_PWRMD]
                != mSettingWl23Data.getAux1Pwrmd()) {
            mSettingWl23Data.setAux1Pwrmd(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX1_PWRMD]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_PWRMD]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_ONE_POWER_SOURCE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_ONE_POWER_SOURCE));
        }

        //6
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_PWRMD
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_PWRMD]
                != mSettingWl23Data.getAux2Pwrmd()) {
            mSettingWl23Data.setAux2Pwrmd(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX2_PWRMD]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_PWRMD]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_TWO_POWER_SOURCE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_TWO_POWER_SOURCE));
        }

        //7
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_PWRMD
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_PWRMD]
                != mSettingWl23Data.getAux3Pwrmd()) {
            mSettingWl23Data.setAux3Pwrmd(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX3_PWRMD]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_PWRMD]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_THREE_POWER_SOURCE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_THREE_POWER_SOURCE));
        }

        //8
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_PWRMD
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_PWRMD]
                != mSettingWl23Data.getAux4Pwrmd()) {
            mSettingWl23Data.setAux4Pwrmd(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX4_PWRMD]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_PWRMD]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_FOUR_POWER_SOURCE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_FOUR_POWER_SOURCE));
        }

        //9
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_PWRMD
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_PWRMD]
                != mSettingWl23Data.getAux5Pwrmd()) {
            mSettingWl23Data.setAux5Pwrmd(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX5_PWRMD]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_PWRMD]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_FIVE_POWER_SOURCE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_FIVE_POWER_SOURCE));
        }

        //10
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_PWRMD
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_PWRMD]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_PWRMD]
                != mSettingWl23Data.getAux6Pwrmd()) {
            mSettingWl23Data.setAux6Pwrmd(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX6_PWRMD]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_PWRMD]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_SIX_POWER_SOURCE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_SIX_POWER_SOURCE));
        }

        //11
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_TYPE]
                != mSettingWl23Data.getAux1Type()) {
            mSettingWl23Data.setAux1Type(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX1_TYPE]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_TYPE]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_ONE_TYPE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_ONE_TYPE));
        }

        //12
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_TYPE]
                != mSettingWl23Data.getAux2Type()) {
            mSettingWl23Data.setAux2Type(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX2_TYPE]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_TYPE]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_TWO_TYPE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_TWO_TYPE));
        }

        //13
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_TYPE]
                != mSettingWl23Data.getAux3Type()) {
            mSettingWl23Data.setAux3Type(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX3_TYPE]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_TYPE]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_THREE_TYPE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_THREE_TYPE));
        }

        //14
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_TYPE]
                != mSettingWl23Data.getAux4Type()) {
            mSettingWl23Data.setAux4Type(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX4_TYPE]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_TYPE]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_FOUR_TYPE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_FOUR_TYPE));
        }

        //15
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_TYPE]
                != mSettingWl23Data.getAux5Type()) {
            mSettingWl23Data.setAux5Type(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX5_TYPE]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_TYPE]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_FIVE_TYPE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_FIVE_TYPE));
        }

        //16
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_TYPE]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_TYPE]
                != mSettingWl23Data.getAux6Type()) {
            mSettingWl23Data.setAux6Type(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX6_TYPE]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_TYPE]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_SIX_TYPE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_SIX_TYPE));
        }

        //17
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_HLENBL
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_HLENBL]
                != mSettingWl23Data.getAux1HlEnbl()) {
            mSettingWl23Data.setAux1HlEnbl(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX1_HLENBL]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX1_HLENBL]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_ONE_RECALL_LAST_STATE));
        }

        //18
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_HLENBL
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_HLENBL]
                != mSettingWl23Data.getAux2HlEnbl()) {
            mSettingWl23Data.setAux2HlEnbl(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX2_HLENBL]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX2_HLENBL]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_TWO_RECALL_LAST_STATE));
        }

        //19
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_HLENBL
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_HLENBL]
                != mSettingWl23Data.getAux3HlEnbl()) {
            mSettingWl23Data.setAux3HlEnbl(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX3_HLENBL]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX3_HLENBL]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_THREE_RECALL_LAST_STATE));
        }

        //20
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_HLENBL
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_HLENBL]
                != mSettingWl23Data.getAux4HlEnbl()) {
            mSettingWl23Data.setAux4HlEnbl(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX4_HLENBL]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX4_HLENBL]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_FOUR_RECALL_LAST_STATE));
        }

        //21
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_HLENBL
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_HLENBL]
                != mSettingWl23Data.getAux5HlEnbl()) {
            mSettingWl23Data.setAux5HlEnbl(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX5_HLENBL]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX5_HLENBL]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_FIVE_RECALL_LAST_STATE));
        }

        //22
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_HLENBL
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_HLENBL]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_HLENBL]
                != mSettingWl23Data.getAux6HlEnbl()) {
            mSettingWl23Data.setAux5HlEnbl(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.AUX6_HLENBL]);
            mUtil.getAuxSwitchesConstantValue(
                    VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.AUX6_HLENBL]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.AUX_SIX_RECALL_LAST_STATE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .AUX_SIX_RECALL_LAST_STATE));
        }

        //23
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS]
                != mSettingWl23Data.getRearGuiLgtWithCargoLights()) {
            mSettingWl23Data.setRearGuiLgtWithCargoLights(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.LIGHTS,
                    VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.REAR_G_LGT_WITH_CARGO_LIGHTS]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS));
        }

        //27
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT]
                != mSettingWl23Data.getDefaulRideHeight()) {
            mSettingWl23Data.setDefaulRideHeight(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION,
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.DEFAULT_RIDE_HEIGHT]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_DEFAULT_RIDE_HEIGHT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .SUSPENSION_DEFAULT_RIDE_HEIGHT));
        }

        //26
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]
                != IpcManagerConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]
                != mSettingWl23Data.getFuelSaverDisplay()) {
            mSettingWl23Data.setFuelSaverDisplay(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]);
        }
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingCommand(byte[] data) {
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "setSettingCommand VSM " + Arrays.toString(data));
        entryLog();
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[0] != mSettingData.getAmbientLightingLevel()) {

            mSettingData.setAmbientLightingLevel(data[0]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                data[0]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_INTERIOR_AMBIENT_LIGHTING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_INTERIOR_AMBIENT_LIGHTING));
        }

        if (data.length > 1 && data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[1] != mSettingData.getAutoHighBeamEnable()) {

            mSettingData.setAutoHighBeamEnable(data[1]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, data[1]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_AUTO_DIM_HIGH_BEAMS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_AUTO_DIM_HIGH_BEAMS));
        }

        if (data.length > 2 && data[2] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[2] != mSettingData.getBsdEnable()) {

            mSettingData.setBsdEnable(data[2]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT, data[2]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT));
        }

        if (data.length > 4 && data[4] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[4] != mSettingData.getCorneringEnable()) {

            mSettingData.setCorneringEnable(data[4]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS, data[4]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_CORNERING_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_CORNERING_LIGHTS));

        }

        if (data.length > 5
            && data[5] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mSettingData.setDistanceUnit(data[5]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE, data[5]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE));

        }

        if (data.length > 3 && data[3] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[3] != mSettingData.getConsumptionUnit()) {

            mSettingData.setConsumptionUnit(data[3]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION, data[3]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_FUEL_CONSUMPTION));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_FUEL_CONSUMPTION));
        }

        if (data.length > 6 && data[6] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[6] != mSettingData.getDrlEnable()) {

            mSettingData.setDrlEnable(data[6]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS, VsmServiceInterfaceConstants
                    .Kind.LIGHT_DAYTIME_RUNNING_LIGHTS, data[6]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
        }

        if (data.length > 7 && data[7] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[7] != mSettingData.getExternalLightSensorLevel()) {

            mSettingData.setExternalLightSensorLevel(data[7]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS, VsmServiceInterfaceConstants
                    .Kind.LIGHT_HEADLIGHT_SENSITIVITY, data[7]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.LIGHT_HEADLIGHT_SENSITIVITY));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.LIGHT_HEADLIGHT_SENSITIVITY));

        }

        if (data.length > 8 && data[8] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[8] != mSettingData.getGreetingLightsEnable()) {

            mSettingData.setGreetingLightsEnable(data[8]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS, data[8]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_GREETING_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_GREETING_LIGHTS));
        }


        if (data.length > 9 && data[9] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[9] != mSettingData.getPassiveEntry()) {

            mSettingData.setPassiveEntry(data[9]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY, data[9]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_PASSIVE_ENTRY));
        }

        if (data.length > 10 && data[10] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[10] != mSettingData.getRainSensorLevel()) {

            mSettingData.setRainSensorLevel(data[10]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR, data[10]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_RAIN_SENSOR));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_RAIN_SENSOR));
        }

        if (data.length > 11 && data[11] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[11] != mSettingData.getRemoteDoorUnlock()) {

            mSettingData.setRemoteDoorUnlock(data[11]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK, data[11]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_REMOTE_DOOR_UNLOCK));
        }

        if (data.length > 12 && data[12] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[12] != mSettingData.getSdw()) {

            mSettingData.setSdw(data[12]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SDW_SETTING, data[12]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_SETTING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_SETTING));
        }

        if (data.length > 13 && data[13] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[13] != mSettingData.getSdwChimeVolume()) {

            mSettingData.setSdwChimeVolume(data[13]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME, data[13]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_CHIME_VOLUME));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_CHIME_VOLUME));
        }

        if (data.length > 14 && data[14] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[14] != mSettingData.getSoundHornLock()) {

            mSettingData.setSoundHornLock(data[14]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK, data[14]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SOUND_HORN_WITH_LOCK));
        }

        if (data.length > 15 && data[15] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[15] != mSettingData.getSoundHornRemoteStart()) {

            mSettingData.setSoundHornRemoteStart(data[15]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                data[15]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SOUND_HORN_WITH_REMOTE_START));
        }


        if (data.length > 16 && data[16] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[16] != mSettingData.getSpeedLockDoorEnable()) {

            mSettingData.setSpeedLockDoorEnable(data[16]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS, data[16]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_AUTO_DOOR_LOCKS));
        }

        if (data.length > 17 && data[17] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[17] != mSettingData.getTemperatureUnit()) {

            mSettingData.setTemperatureUnit(data[17]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE, data[17]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_TEMPERATURE));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_TEMPERATURE));
        }

        if (data.length > 18 && data[18] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[18] != mSettingData.getLanguage()) {
            int[] languageIds = PersonalAccountSettingsManager.getInstance().getLanguageIds();
            int[] additionalLanguageIds = PersonalAccountSettingsManager.getInstance().getmAdditionalLanguageIds();
            int receivedLanguage = data[18];

            if (languageIds.length == VsmServiceInterfaceConstants.INITIAL_VALUE
                || Arrays.stream(languageIds).anyMatch(i -> i == receivedLanguage)
                || Arrays.stream(additionalLanguageIds).anyMatch(i -> i == receivedLanguage)) {
                mSettingData.setLanguage(data[18]);
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, (int) data[18]);
            } else {
                byte defaultLanguageId = (byte) PersonalAccountSettingsManager.getInstance().getDefaultLanguageIds();
                mSettingData.setLanguage(defaultLanguageId);
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, (int) defaultLanguageId);
            }

        }

        if (data.length > 19 && data[19] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[19] != mSettingData.getHourMode()) {
            mSettingData.setHourMode(data[19]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, (int) data[19]);
        }

        if (data.length > 20 && data[20] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[20] != mSettingData.getPamAlertMode()) {
            mSettingData.setPamAlertMode(data[20]);
            mUtil.setPamAlertVolume(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE, (int) data[20]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_MODE));
        }

        if (data.length > 21 && data[21] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[21] != mSettingData.getPamAlertFrontVolume()) {
            mSettingData.setPamAlertFrontVolume(data[21]);
            if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_FRONT_VOLUME, data[21]);
            } else {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    (int) data[21]);
            }
        }

        if (data.length > 22 && data[22] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[22] != mSettingData.getPamAlertRearVolume()) {
            mSettingData.setPamAlertRearVolume(data[22]);
            if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_REAR_VOLUME, data[22]);
            } else {
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    (int) data[22]);
            }
        }

        if (data.length > 23 && data[23] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[23] != mSettingData.getPhoneRepetition()) {
            mSettingData.setPhoneRepetition(data[23]);
        }

        if (data.length > 26 && data[26] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[26] != mSettingData.getAutoParkBrake()) {
            mSettingData.setAutoParkBrake(data[26]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                (int) data[26]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .BRAKES_AUTO_PARK_BRAKE));
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .BRAKES_AUTO_PARK_BRAKE));
        }

        if (data.length > 27 && data[27] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[27] != mSettingData.getNavigationRepetition()) {
            //TODO NavigationRepetition data position need to be added
        }


        if (data.length > 28 && data[28] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            //TODO TelematicSetupACK data position need to be added
        }


        if (data.length > 29 && data[29] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[29] != mSettingData.getAutoFoldMirror()) {
            mSettingData.setAutoFoldMirror(data[29]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD, data[29]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_AUTO_FOLD));
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_AUTO_FOLD));
        }

        if (data.length > 30 && data[30] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[30] != mSettingData.getCameraDynamicGrid()) {
            mSettingData.setDynamicGrid(data[30]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
                (int) data[30]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .CAMERA_DYNAMIC_GRID));
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .CAMERA_DYNAMIC_GRID));
        }

        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    public void setETempCmd(byte[] data) {

        entryLog();
        mETempData = new ExternalTempResponseStructure(data);
        if (mSettingData.getTemperatureUnit() == CpuComServiceConstants.TemperatureUnit.CELSIUS) {

            notifyStatus(VsmServiceInterfaceConstants.Kind.EXTERNAL_TEMP, mETempData
                .getExternalTemperatureCVal());
            notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                VsmServiceConstants.TemperatureUnitId.CELSIUS);

        } else if (mSettingData.getTemperatureUnit() == CpuComServiceConstants.TemperatureUnit
            .FAHRENHEIT) {

            notifyStatus(VsmServiceInterfaceConstants.Kind.EXTERNAL_TEMP, mETempData
                .getExternalTemperatureFVal());
            notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                VsmServiceConstants.TemperatureUnitId.FAHRENHEIT);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "setETempCmd NOT EXPECTED VALUE");
        }
        exitLog();

    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSetting2Command(byte[] data) {

        entryLog();
        if (data[VsmServiceConstants.Settings2DataPosition.AUTO_UNLOCK_DOOR_EXIT_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.AUTO_UNLOCK_DOOR_EXIT_POSITION) {

            mSetting2Data.setAutoUnlockDoorExit(data[VsmServiceConstants.Settings2DataPosition
                .AUTO_UNLOCK_DOOR_EXIT_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT, data[VsmServiceConstants
                    .Settings2DataPosition.AUTO_UNLOCK_DOOR_EXIT_POSITION]);
            if (!mAutoUnlockDoorExitTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_AUTO_UNLOCK_ON_EXIT));
            }
        }

        if (data[VsmServiceConstants.Settings2DataPosition.FLASH_LIGHT_W_LOCK_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.FLASH_LIGHT_W_LOCK_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.FLASH_LIGHT_W_LOCK_POSITION]
            != mSetting2Data.getFlashLightWLock()) {

            mSetting2Data.setFlashLightWLock(data[VsmServiceConstants.Settings2DataPosition
                .FLASH_LIGHT_W_LOCK_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                data[VsmServiceConstants.Settings2DataPosition.FLASH_LIGHT_W_LOCK_POSITION]);
            if (!mFlashLightWLockTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_FLASH_LIGHTS_WITH_LOCK));
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_FLASH_LIGHTS_WITH_LOCK));
            }

            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                (int) data[VsmServiceConstants.Settings2DataPosition.FLASH_LIGHT_W_LOCK_POSITION]);
        }

        if (data[VsmServiceConstants.Settings2DataPosition.HEADLIGHTS_OFF_DELAY_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.HEADLIGHTS_OFF_DELAY_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.HEADLIGHTS_OFF_DELAY_POSITION]
            != mSetting2Data.getHeadlightsOffDelay()) {

            mSetting2Data.setHeadlightsOffDelay(data[VsmServiceConstants.Settings2DataPosition
                .HEADLIGHTS_OFF_DELAY_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                data[VsmServiceConstants.Settings2DataPosition.HEADLIGHTS_OFF_DELAY_POSITION]);

            TraceLog.log(Log.WARN, "VSMIPC", "notifyStatus LIGHT_HEADLIGHT_OFF_DELAY VALUE :- "
                + mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY));

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_OFF_DELAY));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_OFF_DELAY));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.LDW_SENSIBILITY_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.LDW_SENSIBILITY_POSITION) {
            mSetting2Data.setLdwSensibility(data[VsmServiceConstants.Settings2DataPosition.LDW_SENSIBILITY_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                data[VsmServiceConstants.Settings2DataPosition.LDW_SENSIBILITY_POSITION]);
            if (!mLdwSensibilityTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_WARNING));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_WARNING));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.LDW_INTENSITY_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.LDW_INTENSITY_POSITION) {
            mSetting2Data.setLdwIntensity(data[VsmServiceConstants.Settings2DataPosition.LDW_INTENSITY_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                data[VsmServiceConstants.Settings2DataPosition.LDW_INTENSITY_POSITION]);
            if (!mLdwIntensityTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_STRENGTH));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_STRENGTH));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.TYRE_PRESSURE_UNIT_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.TYRE_PRESSURE_UNIT_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.TYRE_PRESSURE_UNIT_POSITION]
            != mSetting2Data.getTyrePressureUnit()) {

            mSetting2Data.setTyrePressureUnit(data[VsmServiceConstants.Settings2DataPosition
                .TYRE_PRESSURE_UNIT_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                data[VsmServiceConstants.Settings2DataPosition
                    .TYRE_PRESSURE_UNIT_POSITION]);
            if (!mTyrePressureUnitTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_FDBK_VALUE, mSetting2Data.getEpbModeFdbkStatus());
        TraceLog.log(TAG, " EPB Fdbk saved value : " + mSetting2Data.getEpbModeFdbkStatus());
        if (data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_FEEDBACK_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.EPB_MODE_FEEDBACK_STATUS
            && data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_FEEDBACK_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_1F
            && data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_FEEDBACK_STATUS]
            != mSetting2Data.getEpbModeFdbkStatus()) {
            if (data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_FEEDBACK_STATUS] > VsmServiceInterfaceConstants
                .EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED
                && mEpbMaintenanceModeTimer.isRunning()) {
                mEpbMaintenanceModeTimer.stop();
            }
            mSetting2Data.setEpbModeFdbkStatus(data[VsmServiceConstants.Settings2DataPosition
                .EPB_MODE_FEEDBACK_STATUS]);
            handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
                mSetting2Data.getEpbModeFdbkStatus());

        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_SAVED_VALUE,
            mSetting2Data.getEpbModeStatus());
        TraceLog.log(TAG, " Epb mode saved value : " + mSetting2Data.getEpbModeStatus());
        if (data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS
            && data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS]
            != mSetting2Data.getEpbModeStatus()) {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_VALUE,
                data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS]);
            TraceLog.log(TAG, " EPB mode received value : "
                + data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS]);
            if (data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS] != VsmServiceInterfaceConstants
                .EpbMaintenanceMode.ON && mEpbMaintenanceModeTimer.isRunning()) {
                mEpbMaintenanceModeTimer.stop();
            }
            mSetting2Data.setEpbModeStatus(data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.BRAKES,
                VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                data[VsmServiceConstants.Settings2DataPosition.EPB_MODE_STATUS]);
            handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .EPB_MAINTENANCE_MODE_STATUS));

        }

        if (data[VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_SETTING_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_SETTING_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_SETTING_POSITION]
            != mSetting2Data.getForwardCollisionWarning()) {

            mSetting2Data.setForwardCollisionWarning(data[VsmServiceConstants.Settings2DataPosition
                .FSFC_PLUS_SETTING_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                data[VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_SETTING_POSITION]);
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                || mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING) == VehicleServiceConstants.ForwardCollisionWarningId.OFF) {
                    mUtil.getVehicleServicePropertyConstant(
                        VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                        VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                        CpuComServiceConstants.PedestrianEmgBreaking.OFF);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .PED_EM_BREAK_WARN_ACT));
                } else {
                    mSetting2Data.setPedEmBrkWarnAct(data[VsmServiceConstants.Settings2DataPosition
                        .PED_EM_BRK_WARN_ACT]);
                    if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_WARNING) != VehicleServiceConstants.ForwardCollisionWarningId.OFF) {
                        mUtil.getVehicleServicePropertyConstant(
                            VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                            VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                            data[VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT]);
                        if (!mPedEmBrkTimer.isRunning()) {
                            notifyStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                    .PED_EM_BREAK_WARN_ACT));
                        }
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                                .PED_EM_BREAK_WARN_ACT,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .PED_EM_BREAK_WARN_ACT));
                    }
                }
            }
            if (!mFsfcwPlusSettings.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_WARNING));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT
            && data[VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT]
            != mSetting2Data.getPedEmBrkWarnAct()) {

            mSetting2Data.setPedEmBrkWarnAct(data[VsmServiceConstants.Settings2DataPosition
                .PED_EM_BRK_WARN_ACT]);

            if (mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.COMPASS
                || mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                .FORWARD_COLLISION_WARNING) != VehicleServiceConstants.ForwardCollisionWarningId.OFF) {
                mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    data[VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT]);

                if (!mPedEmBrkTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .PED_EM_BREAK_WARN_ACT));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                        .PED_EM_BREAK_WARN_ACT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .PED_EM_BREAK_WARN_ACT));
            }

        }

        if (data[VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_ACTIVATION_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_ACTIVATION_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_ACTIVATION_POSITION]
            != mSetting2Data.getForwardCollisionSensitivity()) {

            mSetting2Data.setForwardCollisionSensitivity(data[VsmServiceConstants.Settings2DataPosition
                .FSFC_PLUS_ACTIVATION_POSITION]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                data[VsmServiceConstants.Settings2DataPosition.FSFC_PLUS_ACTIVATION_POSITION]);
            if (!mFsfcwPlusActivation.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
                notifyStatus(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_SENSITIVITY));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.AUTO_ON_COMFORT_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.AUTO_ON_COMFORT_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.AUTO_ON_COMFORT_POSITION]
            != mSetting2Data.getAutoOnComfort()) {

            mSetting2Data.setAutoOnComfort(data[VsmServiceConstants.Settings2DataPosition.AUTO_ON_COMFORT_POSITION]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                data[VsmServiceConstants.Settings2DataPosition.AUTO_ON_COMFORT_POSITION]);
            if (!mRemStNrmlStEnbl.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.TRAFFIC_SIGN_ASSIST_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.TRAFFIC_SIGN_ASSIST_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.TRAFFIC_SIGN_ASSIST_POSITION]
            != mSetting2Data.getTrafficSignAssist()) {

            mSetting2Data.setTrafficSignAssist(data[VsmServiceConstants.Settings2DataPosition
                .TRAFFIC_SIGN_ASSIST_POSITION]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                data[VsmServiceConstants.Settings2DataPosition.TRAFFIC_SIGN_ASSIST_POSITION]);
            if (!mTsrEnable.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.POWER_LEVEL_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.POWER_LEVEL_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.POWER_LEVEL_POSITION]
            != mSetting2Data.getPowerLevel()) {

            mSetting2Data.setPowerLevel(data[VsmServiceConstants.Settings2DataPosition.POWER_LEVEL_POSITION]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.POWER_LEVEL, data[VsmServiceConstants.Settings2DataPosition
                    .POWER_LEVEL_POSITION]);
            if (!mPowerLevelTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.POWER_LEVEL));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.POWER_LEVEL,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.POWER_LEVEL));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.EV_CONSUMPTION_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.EV_CONSUMPTION_UNIT
            && data[VsmServiceConstants.Settings2DataPosition.EV_CONSUMPTION_UNIT]
            != mSetting2Data.getEvConsumptionUnit()) {

            mSetting2Data.setEvConsumptionUnit(data[VsmServiceConstants.Settings2DataPosition.EV_CONSUMPTION_UNIT]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION, data[VsmServiceConstants
                    .Settings2DataPosition.EV_CONSUMPTION_UNIT]);
            if (!mEvConsumption.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.UNITS_EV_CONSUMPTION));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.DOORS_HANDS_FREE_POWER_LIFT_GATE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.DOORS_HANDS_FREE_POWER_LIFT_GATE
            && data[VsmServiceConstants.Settings2DataPosition.DOORS_HANDS_FREE_POWER_LIFT_GATE]
            != mSetting2Data.getHandsfreeLiftgate()) {
            mSetting2Data.setHandsfreeLiftgate(data[VsmServiceConstants
                .Settings2DataPosition.DOORS_HANDS_FREE_POWER_LIFT_GATE]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE, data[VsmServiceConstants
                    .Settings2DataPosition.DOORS_HANDS_FREE_POWER_LIFT_GATE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.RKE_MEMORY_LINK_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.RKE_MEMORY_LINK_ENABLE
            && data[VsmServiceConstants.Settings2DataPosition.RKE_MEMORY_LINK_ENABLE]
            != mSetting2Data.getRkeMemoryLinkEnable()) {
            mSetting2Data.setRkeMemoryLinkEnable(data[VsmServiceConstants.Settings2DataPosition
                .RKE_MEMORY_LINK_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                data[VsmServiceConstants.Settings2DataPosition
                    .RKE_MEMORY_LINK_ENABLE]);
            if (!mRkeMemoryLinkEnableTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.BACKUP_CAM_DELAY]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.BACKUP_CAM_DELAY
            && data[VsmServiceConstants.Settings2DataPosition.BACKUP_CAM_DELAY]
            != mSetting2Data.getBackupCamDelay()) {
            mSetting2Data.setBackupCamDelay(data[VsmServiceConstants.Settings2DataPosition
                .BACKUP_CAM_DELAY]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
                data[VsmServiceConstants.Settings2DataPosition
                    .BACKUP_CAM_DELAY]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT
            && data[VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT]
            != mSetting2Data.getPedEmBrkWarnAct()) {
            mSetting2Data.setPedEmBrkWarnAct(data[VsmServiceConstants.Settings2DataPosition
                .PED_EM_BRK_WARN_ACT]);
            if ((mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.COMPASS
                || mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.D_UV)
                || mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                .FORWARD_COLLISION_WARNING) != VehicleServiceConstants.ForwardCollisionWarningId.OFF) {
                mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    data[VsmServiceConstants.Settings2DataPosition.PED_EM_BRK_WARN_ACT]);
                if (!mPedEmBrkTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .PED_EM_BREAK_WARN_ACT));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                        .PED_EM_BREAK_WARN_ACT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .PED_EM_BREAK_WARN_ACT));
            }
        }

        if (data[VsmServiceConstants.Settings2DataPosition.TRAILER_LENGTH_BLIND_SPOT_ALERT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.TRAILER_LENGTH_BLIND_SPOT_ALERT
            && data[VsmServiceConstants.Settings2DataPosition.TRAILER_LENGTH_BLIND_SPOT_ALERT]
            != mSetting2Data.getTrailerLengthBsa()) {

            mSetting2Data.setTrailerLengthBsa(data[VsmServiceConstants.Settings2DataPosition
                .TRAILER_LENGTH_BLIND_SPOT_ALERT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                data[VsmServiceConstants.Settings2DataPosition.TRAILER_LENGTH_BLIND_SPOT_ALERT]);
            if (!mTrailerLengthBsa.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.RAIN_SENSOR_SENSIBILITY]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.RAIN_SENSOR_SENSIBILITY
            && data[VsmServiceConstants.Settings2DataPosition.RAIN_SENSOR_SENSIBILITY]
            != mSetting2Data.getRainSensorSensibility()) {

            mSetting2Data.setRainSensorSensibility(data[VsmServiceConstants.Settings2DataPosition
                .RAIN_SENSOR_SENSIBILITY]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                data[VsmServiceConstants.Settings2DataPosition.RAIN_SENSOR_SENSIBILITY]);
            if (!mRainSensorSensibility.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .MIRROR_RAIN_SENSOR));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_RAIN_SENSOR));
        }

        if (data[VsmServiceConstants.Settings2DataPosition.PASSIVE_ENTRY_SELECTION_POSITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings2DataPosition.PASSIVE_ENTRY_SELECTION_POSITION
            && data[VsmServiceConstants.Settings2DataPosition.PASSIVE_ENTRY_SELECTION_POSITION]
            != mSetting2Data.getPassiveEntrySelection()) {

            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "data PassiveEntrySelection = " + data[23]);

            mSetting2Data.setPassiveEntrySelection(data[VsmServiceConstants.Settings2DataPosition
                .PASSIVE_ENTRY_SELECTION_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                data[VsmServiceConstants.Settings2DataPosition.PASSIVE_ENTRY_SELECTION_POSITION]);
            if (!mPassiveEntrySelectionTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_PASSIVE_ENTRY_SELECTION));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY_SELECTION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_PASSIVE_ENTRY_SELECTION));
        }

        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSetting3Command(byte[] data) {
        entryLog();

        if (data[VsmServiceConstants.Settings3DataPosition.SOUND_HORN_LOCK_UNLOCK]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.SOUND_HORN_LOCK_UNLOCK
            && data[VsmServiceConstants.Settings3DataPosition.SOUND_HORN_LOCK_UNLOCK]
            != mSetting3Data.getSoundHornLockUnlock()) {

            mSetting3Data.setSoundHornLockUnlock(data[VsmServiceConstants.Settings3DataPosition
                .SOUND_HORN_LOCK_UNLOCK]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK, data[VsmServiceConstants
                    .Settings3DataPosition.SOUND_HORN_LOCK_UNLOCK]);
            if (!mSoundHornLockUnlockTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_SOUND_HORN_WITH_LOCK_UNLOCK));
            }
        }

        TraceLog.log(Log.WARN, "VSMIPC", "IPC Speed Unit received:- "
            + data[VsmServiceConstants.Settings3DataPosition.SPEED_UNIT]);

        if (data.length > VsmServiceConstants.Settings3DataPosition.SPEED_UNIT
            && data[VsmServiceConstants.Settings3DataPosition.SPEED_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mSetting3Data.setSpeed(data[VsmServiceConstants.Settings3DataPosition.SPEED_UNIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                data[VsmServiceConstants.Settings3DataPosition.SPEED_UNIT]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_SPEED));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_SPEED));
        }

        if (data[VsmServiceConstants.Settings3DataPosition.DROWSY_DRIVER_ALERT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.DROWSY_DRIVER_ALERT
            && data[VsmServiceConstants.Settings3DataPosition.DROWSY_DRIVER_ALERT]
            != mSetting3Data.getDrowsyDriverAlert()) {

            mSetting3Data.setDrowsyDriverAlert(data[VsmServiceConstants.Settings3DataPosition
                .DROWSY_DRIVER_ALERT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT, data[VsmServiceConstants
                    .Settings3DataPosition.DROWSY_DRIVER_ALERT]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DROWSY_DRIVER_ALERT));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DROWSY_DRIVER_ALERT));
        }

        if (data[VsmServiceConstants.Settings3DataPosition.AUTO_HOLD]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.AUTO_HOLD
            && data[VsmServiceConstants.Settings3DataPosition.AUTO_HOLD] != mSetting3Data.getAutoHold()) {
            mSetting3Data.setAutoHold(data[VsmServiceConstants.Settings3DataPosition.AUTO_HOLD]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.BRAKES,
                VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO, data[VsmServiceConstants
                    .Settings3DataPosition.AUTO_HOLD]);
            if (!mAutoHoldTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .BRAKES_HOLD_N_GO));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.BRAKES_HOLD_N_GO,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .BRAKES_HOLD_N_GO));
        }

        if (data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT
            && data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT] != mSetting3Data.getActLaneMgt()) {
            mSetting3Data.setActLaneMgt(data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, data[VsmServiceConstants
                    .Settings3DataPosition.ACT_LANE_MGT]);
            if (!mActLaneMgtTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT));
        }

        if (data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT_STRENGTH]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT_STRENGTH
            && data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT_STRENGTH] != mSetting3Data
            .getActLaneMgtStrength()) {
            mSetting3Data.setActLaneMgtStrength(data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT_STRENGTH]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                data[VsmServiceConstants.Settings3DataPosition.ACT_LANE_MGT_STRENGTH]);
            if (!mActLaneMgtStrengthTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH));
        }

        /*if (data[VsmServiceConstants.Settings3DataPosition.DROWSY_DRIVER_ALERT_2]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data.length > VsmServiceConstants.Settings3DataPosition.DROWSY_DRIVER_ALERT_2
                && data[VsmServiceConstants.Settings3DataPosition.DROWSY_DRIVER_ALERT_2] != mSetting3Data
                .getDrowsyDriverAlert()) {
            mSetting3Data.setDrowsyDriverAlert(data[VsmServiceConstants.Settings3DataPosition
                    .DROWSY_DRIVER_ALERT]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT, data[VsmServiceConstants
                            .Settings3DataPosition.DROWSY_DRIVER_ALERT]);
            if (!mDrowsyDriverAlertTimer.isRunning()) {
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .DROWSY_DRIVER_ALERT));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .DROWSY_DRIVER_ALERT));
        }*/

        if (data[VsmServiceConstants.Settings3DataPosition.HWA_WHL_VIB]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.HWA_WHL_VIB
            && data[VsmServiceConstants.Settings3DataPosition.HWA_WHL_VIB] != mSetting3Data
            .getHwaWhlVib()) {
            mSetting3Data.setHwaWhlVib(data[VsmServiceConstants.Settings3DataPosition
                .HWA_WHL_VIB]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION, data[VsmServiceConstants
                    .Settings3DataPosition.HWA_WHL_VIB]);
            if (!mHwaWhlVibTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .STEERING_WHEEL_VIBRATION));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .STEERING_WHEEL_VIBRATION));
        }

        if (data[VsmServiceConstants.Settings3DataPosition.SVC_DELAY]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.SVC_DELAY
            && data[VsmServiceConstants.Settings3DataPosition.SVC_DELAY] != mSetting3Data
            .getSvcDelay()) {
            mSetting3Data.setSvcDelay(data[VsmServiceConstants.Settings3DataPosition
                .SVC_DELAY]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                (int) data[VsmServiceConstants.Settings3DataPosition.SVC_DELAY]);
            if (!mSvcDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                    sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .SVC_DELAY));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SVC_DELAY));
        }

        if (data[VsmServiceConstants.Settings3DataPosition.SVC_GUIDELINES]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.SVC_GUIDELINES
            && data[VsmServiceConstants.Settings3DataPosition.SVC_GUIDELINES] != mSetting3Data
            .getSvcGuidelines()) {
            mSetting3Data.setSvcGuidelines(data[VsmServiceConstants.Settings3DataPosition
                .SVC_GUIDELINES]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                (int) data[VsmServiceConstants.Settings3DataPosition.SVC_GUIDELINES]);
            if (!mSvcGuidelinesTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                    sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .SVC_GUIDELINES));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SVC_GUIDELINES));
        }

        if (data[VsmServiceConstants.Settings3DataPosition.TRAFFIC_SIGN_INFO]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings3DataPosition.TRAFFIC_SIGN_INFO
            && data[VsmServiceConstants.Settings3DataPosition.TRAFFIC_SIGN_INFO] != mSetting3Data
            .getTrafficSignInfo()) {
            mSetting3Data.setTrafficSignInfo(data[VsmServiceConstants.Settings3DataPosition
                .TRAFFIC_SIGN_INFO]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                data[VsmServiceConstants.Settings3DataPosition.TRAFFIC_SIGN_INFO]);
            if (!mTrafficSignInfoTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION));
        }

        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingWlCommand(byte[] data) {
        entryLog();
        //0
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT]
            != mSettingWlData.getActLaneMgt()) {

            mSettingWlData.setActLaneMgt(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .ACT_LANE_MGT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.ACT_LANE_MGT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT));
        }

        //1
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]
            != mSettingWlData.getActLaneMgtStrength()) {

            mSettingWlData.setActLaneMgtStrength(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .ACT_LANE_MGT_STRENGTH]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACT_LANE_MGT_STRENGTH]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH));
        }


        //4
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL]
            != mSettingWlData.getAmbientLightingLevel()) {

            mSettingWlData.setAmbientLightingLevel(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .AMBIENT_LIGHT_ING_LEVEL]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.AMBIENT_LIGHT_ING_LEVEL]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_INTERIOR_AMBIENT_LIGHTING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_INTERIOR_AMBIENT_LIGHTING));
        }

        //5
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]
            != mSettingWlData.getAutoFoldMirr()) {

            mSettingWlData.setAutoFoldMirr(data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_FOLD_MIRR]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_AUTO_FOLD));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_AUTO_FOLD));
        }

        //6
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]
            != mSettingWlData.getAutoHighBeamEnable()) {

            mSettingWlData.setAutoHighBeamEnable(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .AUTO_HIGH_BEAM_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_HIGH_BEAM_ENABLE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_AUTO_DIM_HIGH_BEAMS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_AUTO_DIM_HIGH_BEAMS));
        }

        //7
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]
            != mSettingWlData.getAutoParkBrake()) {
            mSettingWlData.setAutoParkBrake(data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_PARK_BRAKE]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .BRAKES_AUTO_PARK_BRAKE));
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .BRAKES_AUTO_PARK_BRAKE));
        }

        //8
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD]
            != mSettingWlData.getAutoShowOffRoad()) {
            mSettingWlData.setAutoShowOffRoad(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .AUTOSHOW_OFF_RD]);

            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.DISPLAY,
                VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTOSHOW_OFF_RD]);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSMSERVICE_GET_AUTOSHOW_PROPERTY_CONSTANT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD));
            notifyStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DISPLAY_AUTOSHOW_OFF_ROAD));
        }

        //9
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]
            != mSettingWlData.getAutoUnlockDoorExit()) {

            mSettingWlData.setAutoUnlockDoorExit(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .AUTO_UNLOCK_DOOR_EXIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.AUTO_UNLOCK_DOOR_EXIT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_AUTO_UNLOCK_ON_EXIT));
        }


        //11
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]
            != mSettingWlData.getBackupCamDelay()) {
            mSettingWlData.setBackupCamDelay(data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.BACKUP_CAM_DELAY]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
                sPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.BACKUP_CAMERA_DELAY));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.BACKUP_CAMERA_DELAY,
                sPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.BACKUP_CAMERA_DELAY));
        }

        //12
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]
            != mSettingWlData.getBsdEnable()) {

            mSettingWlData.setBsdEnable(data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.BSD_ENABLE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT));
        }

        //13
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]
            != mSettingWlData.getConsumptionUnit()) {

            mSettingWlData.setConsumptionUnit(data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.CONSUM_UNIT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_FUEL_CONSUMPTION));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_FUEL_CONSUMPTION));
        }

        //14
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]
            != mSettingWlData.getCorneringEnable()) {

            mSettingWlData.setCorneringEnable(data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.CORNERING_ENABLE]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_CORNERING_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_CORNERING_LIGHTS));

        }

        //15
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]
            != mSettingWlData.getDistanceUnit()) {

            mSettingWlData.setDistanceUnit(data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.DIST_UNIT]);
            if (!mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE));
            } else {
                mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingsForDT25(
                        VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE));

        }

        //16
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
            != mSettingWlData.getDrlEnable()) {

            mSettingWlData.setDrlEnable(data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS, VsmServiceInterfaceConstants
                    .Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
        }

        //16
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]
            != mSettingWlData.getDrlEnable()) {

            mSettingWlData.setDrlEnable(data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS, VsmServiceInterfaceConstants
                    .Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.DRL_ENABLE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
        }

        //17
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]
            != mSettingWlData.getDrowsyDriverAlert()) {

            mSettingWlData.setDrowsyDriverAlert(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .DROWSY_DRIVER_ALERT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.DROWSY_DRIVER_ALERT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DROWSY_DRIVER_ALERT));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DROWSY_DRIVER_ALERT));
        }

        //18

        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]
            != mSettingWlData.getCameraDynamicGrid()) {
            mSettingWlData.setDynamicGrid(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .DYNAMIC_GRID]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.DYNAMIC_GRID]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
                sPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.CAMERA_DYNAMIC_GRID));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.CAMERA_DYNAMIC_GRID,
                sPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.CAMERA_DYNAMIC_GRID));

        }

        //19
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.EASY_EXIT_D]
            != mSettingWlData.getEasyExitD()) {

            mSettingWlData.setEasyExitD(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .EASY_EXIT_D]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                VsmServiceInterfaceConstants.Kind.EASY_EXIT_D, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.EASY_EXIT_D]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .EASY_EXIT_D));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .EASY_EXIT_D));
        }

        //20
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]
            != mSettingWlData.getEngOffPwrDelay()) {

            mSettingWlData.setEngOffPwrDelay(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .ENG_OFF_PWR_DELAY]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.ENG_OFF_PWR_DELAY]);

            mVehicleCpuComManager.sendCommand(new MainStatusChangeNotification(VsmServiceInterfaceConstants
                .Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY, mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)));

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
        }

        //21
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.EPB_MAINTENANCE_MODE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.EPB_MAINTENANCE_MODE]
            != mSettingWlData.getEpbMaintenanceMode()) {

            mSettingWlData.setEpbMaintenanceMode(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .EPB_MAINTENANCE_MODE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.BRAKES,
                VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.EPB_MAINTENANCE_MODE]);
            handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .EPB_MAINTENANCE_MODE_STATUS));

        }

        //22
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]
            != mSettingWlData.getFlashLightWLock()) {

            mSettingWlData.setFlashLightWLock(data[IpcManagerConstants.IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.FLASH_LIGHT_W_LOCK]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_FLASH_LIGHTS_WITH_LOCK));
        }

        //23
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]
            != mSettingWlData.getFsfcwPlusActivationMode()) {

            mSettingWlData.setFsfcwPlusActivationMode(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .FSFCW_PLUS_ACTIVATION_MODE]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_ACTIVATION_MODE]);
            notifyStatus(VsmServiceInterfaceConstants.Kind
                .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
            notifyStatus(VsmServiceInterfaceConstants.Kind
                .FORWARD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_SENSITIVITY));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_WARNING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
        }

        //24
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]
            != mSettingWlData.getFsfcwPlusSetting()) {

            mSettingWlData.setFsfcwPlusSetting(data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.FSFCW_PLUS_SETTING]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING));
        }

        //25

        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]
            != mSettingWlData.getFwrdCamGuidelines()) {

            mSettingWlData.setFwrdCamGuidelines(data[IpcManagerConstants
                .IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.FWRD_CAM_GUIDELINES]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                sPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.FORWARD_CAMERA_GUIDELINES));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                sPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.FORWARD_CAMERA_GUIDELINES));

        }

        //26
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]
            != mSettingWlData.getGreetingLightLevel()) {

            mSettingWlData.setGreetingLightLevel(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .GREETING_LIGHTS_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.GREETING_LIGHTS_ENABLE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_GREETING_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_GREETING_LIGHTS));
        }

        //27
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]
            != mSettingWlData.getHandsfreeLiftgate()) {

            mSettingWlData.setHandsfreeLiftgate(data[IpcManagerConstants
                .IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.HANDSFREE_LIFTGATE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_HANDS_FREE_POWER_LIFT_GATE));
        }

        //28
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_DIP
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_DIP]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_DIP]
            != mSettingWlData.getHeadlightDip()) {

            mSettingWlData.setHeadlightDip(data[IpcManagerConstants
                .IpcVehicleSettingWlIndex.HEADLIGHT_DIP]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_DIP]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_DIP));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_DIP,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_DIP));
        }

        //29
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]
            != mSettingWlData.getHeadlightsOffDelay()) {

            mSettingWlData.setHeadlightsOffDelay(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .HEADLIGHTS_OFF_DELAY]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHTS_OFF_DELAY]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_OFF_DELAY));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_OFF_DELAY));
        }

        //30
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]
            != mSettingWlData.getHeadLightWipers()) {

            mSettingWlData.setHeadLightWipers(data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.HEADLIGHT_WIPERS]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHTS_WITH_WIPERS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHTS_WITH_WIPERS));
        }

        //31
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]
            != mSettingWlData.getHillStartAssist()) {

            mSettingWlData.setHillStartAssist(data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HILL_START_ASSIST]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_HILL_START_ASSIST));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_HILL_START_ASSIST));
        }

        //32
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]
            != mSettingWlData.getHourMode()) {
            mSettingWlData.setHourMode(data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HOUR_MODE]);
        }

        //33
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]
            != mSettingWlData.getHpUnit()) {

            mSettingWlData.setHpUnit(data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HP_UNIT]);
            if (!mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.HP_UNITS,
                        sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                .HP_UNITS));
            } else {
                mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingsForDT25(
                        VsmServiceInterfaceConstants.Kind.HP_UNITS);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .HP_UNITS));
        }

        //34
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION]
            != mSettingWlData.getHwaWhlVib()) {

            mSettingWlData.setHwaWhlVib(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .HIGHWAY_ASSIST_STEERING_WHEELVIBRATION]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.HIGHWAY_ASSIST_STEERING_WHEELVIBRATION]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .STEERING_WHEEL_VIBRATION));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.STEERING_WHEEL_VIBRATION,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .STEERING_WHEEL_VIBRATION));
        }

        //35
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]
            != mSettingWlData.getIlluminatedApproach()) {
            mSettingWlData.setIlluminatedApproach(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                    .ILLUMINATED_APPROACH]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.LIGHTS,
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATED_APPROACH]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH));
        }

        //36
        /*
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATEDAPPROACH
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATEDAPPROACH]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATEDAPPROACH]
                != mSettingWlData.getIlluminatedApproach()) {
            mSettingWlData.setIlluminatedApproach(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                    .ILLUMINATEDAPPROACH]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.LIGHTS,
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.ILLUMINATEDAPPROACH]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH));
        }*/

        //37
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT]
            != mSettingWlData.getIntAccentLight()) {

            mSettingWlData.setIntAccentLight(data[IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.INT_ACCENT_LGHT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_INTERIOR_ACCENT_LIGHTING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_INTERIOR_ACCENT_LIGHTING));
        }

        //38
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.IPCPROGRAMMED) {
            //Todo
        }

        //39
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
            != mSettingWlData.getLanguage()) {

            int[] languageIds = PersonalAccountSettingsManager.getInstance().getLanguageIds();
            int[] additionalLanguageIds = PersonalAccountSettingsManager.getInstance().getmAdditionalLanguageIds();
            int receivedLanguage = data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION];

            if (languageIds.length == VsmServiceInterfaceConstants.INITIAL_VALUE
                || Arrays.stream(languageIds).anyMatch(i -> i == receivedLanguage)
                || Arrays.stream(additionalLanguageIds).anyMatch(i -> i == receivedLanguage)) {
                mSettingWlData.setLanguage(data[IpcManagerConstants.IpcVehicleSettingWlIndex.LANGUAGESELECTION]);
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, (int) data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.LANGUAGESELECTION]);
            } else {
                byte defaultLanguageId = (byte) PersonalAccountSettingsManager.getInstance().getDefaultLanguageIds();
                mSettingWlData.setLanguage(defaultLanguageId);
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, (int) defaultLanguageId);
            }

        }

        //40
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]
            != mSettingWlData.getLdwIntensity()) {

            mSettingWlData.setLdwIntensity(data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_INTENSITY]);

            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_STRENGTH));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_STRENGTH));

            notifyStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_STEERING_ASSIST_STRENGTH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_STRENGTH));
        }

        //41
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]
            != mSettingWlData.getLdwSensibility()) {

            mSettingWlData.setLdwSensibility(data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.LDW_SENSIBILITY]);

            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_WARNING));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_WARNING));

            notifyStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_SENSITIVITY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_LANE_SENSE_WARNING));
        }

        //42
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.MOTORIZED_BELT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.MOTORIZED_BELT]
            != mSettingWlData.getMotorizedBelt()) {

            mSettingWlData.setMotorizedBelt(data[IpcManagerConstants.IpcVehicleSettingWlIndex.MOTORIZED_BELT]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.MOTORIZED_BELT]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .MOTORIZED_BELT));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MOTORIZED_BELT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .MOTORIZED_BELT));
        }

        //43
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]
            != mSettingWlData.getNavigationRepetition()) {

            mSettingWlData.setNavigationRepetition(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .NAVIGATION_REPETITION]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.NAVIGATION_REPETITION]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .NAVIGATION_REPETITION));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .NAVIGATION_REPETITION));
        }

        //44
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]
            != mSettingWlData.getNewSpdZoneInd()) {

            mSettingWlData.setNewSpdZoneInd(data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.NEW_SPD_ZONE_IND]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_NEW_SPEED_ZONE_INDICATION));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_NEW_SPEED_ZONE_INDICATION));
        }

        //45
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.NIGHT_VISION
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.NIGHT_VISION]
            != mSettingWlData.getNightVision()) {

            mSettingWlData.setNightVision(data[IpcManagerConstants.IpcVehicleSettingWlIndex.NIGHT_VISION]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.NIGHT_VISION]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .NIGHT_VISION));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.NIGHT_VISION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .NIGHT_VISION));
        }

        //46
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]
            != mSettingWlData.getPaddleShifter()) {

            mSettingWlData.setPaddleShifter(data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.PADDLE_SHIFTER]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_PADDLE_SHIFTERS));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_PADDLE_SHIFTERS));
        }


        //47
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]
            != mSettingWlData.getPamChimeVolumeFront()) {
            mSettingWlData.setPamChimeVolumeFront(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .PAM_CHIME_VOLUME_FRONT]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_FRONT_VOLUME));
        }

        //48
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]
            != mSettingWlData.getPamChimeVolumeRear()) {
            mSettingWlData.setPamChimeVolumeRear(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .PAM_CHIME_VOLUME_REAR]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_REAR_VOLUME));
        }

        //49
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]
            != mSettingWlData.getPassiveEntry()) {

            mSettingWlData.setPassiveEntry(data[IpcManagerConstants.IpcVehicleSettingWlIndex.PASSIVE_ENTRY]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.PASSIVE_ENTRY]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_PASSIVE_ENTRY));
        }

        //50
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]
            != mSettingWlData.getPedEmBrkWarnAct()) {

            mSettingWlData.setPedEmBrkWarnAct(data[IpcManagerConstants.IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.PED_EM_BRK_WARN_ACT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .PED_EM_BREAK_WARN_ACT));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .PED_EM_BREAK_WARN_ACT));
        }

        //51
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]
            != mSettingWlData.getPhoneRepetition()) {

            mSettingWlData.setPhoneRepetition(data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PHONE_REPETITION,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.PHONE_REPETITION]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.PHONE_REPETITION,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .PHONE_REPETITION));
        }

        //52
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]
            != mSettingWlData.getPlgAlert()) {

            mSettingWlData.setPlgAlert(data[IpcManagerConstants.IpcVehicleSettingWlIndex.PL_GALERT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.PL_GALERT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_POWER_LIFT_GATE_ALERT));
        }

        //53
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]
            != mSettingWlData.getProximityWu()) {

            mSettingWlData.setProximityWu(data[IpcManagerConstants.IpcVehicleSettingWlIndex.PROXIMITY_WU]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU, (int) data[IpcManagerConstants
                .IpcVehicleSettingWlIndex.PROXIMITY_WU]);
        }

        //54
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]
            != mSettingWlData.getRainSensorLevel()) {

            mSettingWlData.setRainSensorLevel(data[IpcManagerConstants.IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR, data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.RAINSENSOR_LEVEL]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_RAIN_SENSOR));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_RAIN_SENSOR));
        }

        //55
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE]
            != mSettingWlData.getRdyToDrive()) {

            mSettingWlData.setRdyToDrive(data[IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.RDY_TO_DRIVE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .READY_TO_DRIVE_POP_UP));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.READY_TO_DRIVE_POP_UP,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .READY_TO_DRIVE_POP_UP));
        }

        //56
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
            != mSettingWlData.getRearBrkAsst()) {

            mSettingWlData.setRearBrkAsst(data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]);
            mUtil.setPamAlertVolume(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_MODE));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_MODE));
        }

        //57
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]
            != mSettingWlData.getRemoteDoorUnlock()) {

            mSettingWlData.setRemoteDoorUnlock(data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.REMOTE_DOOR_UNLOCK]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_REMOTE_DOOR_UNLOCK));
        }

        //58
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]
            != mSettingWlData.getRemStNrmlStEnbl()) {

            mSettingWlData.setRemStNrmlStEnbl(data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.REM_STN_RML_ST_ENBL]);
            if (mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT));
            } else {
                mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingsForDT25(
                        VsmServiceInterfaceConstants
                        .Kind.AUTO_ON_DRIVER_COMFORT);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT));
        }

        //59
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.RKE_MEMORYLINK_ENABLE]
            != mSettingWlData.getRkeMemoryLinkEnable()) {

            mSettingWlData.setRkeMemoryLinkEnable(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .RKE_MEMORYLINK_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex
                    .RKE_MEMORYLINK_ENABLE]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE));
        }

        //60
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SDW
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]
            != mSettingWlData.getSdw()) {

            mSettingWlData.setSdw(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_SETTING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_SETTING));
        }

        //60
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SDW
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]
            != mSettingWlData.getSdwChimeVolume()) {

            mSettingWlData.setSdwChimeVolume(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SDW]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_CHIME_VOLUME));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SDW_CHIME_VOLUME));
        }

        //61
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]
            != mSettingWlData.getSoundHornLock()) {

            mSettingWlData.setSoundHornLock(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_LOCK]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SOUND_HORN_WITH_LOCK));
        }

        //62
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]
            != mSettingWlData.getSoundHornRemoteStart()) {

            mSettingWlData.setSoundHornRemoteStart(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .SOUND_HORN_REMOTE_START]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SOUND_HORN_REMOTE_START]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SOUND_HORN_WITH_REMOTE_START));
        }

        //63
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]
            != mSettingWlData.getSpeedUnit()) {

            mSettingWlData.setSpeedUnit(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .SPEED_UNIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_UNIT]);
            if (!mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .UNITS_SPEED));
            } else {
                mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingsForDT25(
                        VsmServiceInterfaceConstants
                                .Kind.UNITS_SPEED);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .UNITS_SPEED));

            ////notify TSI when Speed unit change
            if (mUtil.isWL23() || mUtil.isDT25()) {
                if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_SPEED) == VehicleServiceConstants.SpeedUnitWlId.KPH) {
                    notifyStatus(
                            VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23,
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                    .TRAFFIC_SIGN_ASSIST_OFFSET_KPH_WL23));
                } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_SPEED) == VehicleServiceConstants.SpeedUnitWlId.MPH) {
                    notifyStatus(
                            VsmServiceInterfaceConstants.Kind.TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23,
                            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                    .TRAFFIC_SIGN_ASSIST_OFFSET_MPH_WL23));
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "WL23 speed Unit id : " + mUtil.getPropertyValueMap()
                                    .get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED));
                }
            }
        }

        //64
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]
            != mSettingWlData.getSpeedLockDoorEnable()) {

            mSettingWlData.setSpeedLockDoorEnable(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .SPEED_LOCK_DOOR_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SPEED_LOCK_DOOR_ENABLE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_AUTO_DOOR_LOCKS));
        }

        //65
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS]
            != mSettingWlData.getSteerDirectLghts()) {

            mSettingWlData.setSteerDirectLghts(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                .STEER_DIRECT_LGHTS]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.STEER_DIRECT_LIGHTS,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_DIRECT_LGHTS]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.STEER_DIRECT_LIGHTS,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .STEER_DIRECT_LIGHTS));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.STEER_DIRECT_LIGHTS,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .STEER_DIRECT_LIGHTS));
        }

        //66
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL]
            != mSettingWlData.getSteerFeel()) {

            mSettingWlData.setSteerFeel(data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.STEER_FEEL]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .STEER_FEEL));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.STEER_FEEL,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .STEER_FEEL));
        }

        //67
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]
            != mSettingWlData.getSuspAutoEntExt()) {

            mSettingWlData.setSuspAutoEntExt(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUTO_ENT_EXT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION));
        }

        //68
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]
            != mSettingWlData.getSuspAuxMode()) {

            mSettingWlData.setSuspAuxMode(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_AUX_MODE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_AUXILIARY_MODE));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_AUXILIARY_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_AUXILIARY_MODE));
        }

        //69
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]
            != mSettingWlData.getSuspDispMessage()) {

            mSettingWlData.setSuspDispMessage(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_DISP_MESSAGE]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_DISPLAY_SUSPENSION_MESSAGES));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_DISPLAY_SUSPENSION_MESSAGES));
        }

        //70
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]
            != mSettingWlData.getSuspTireJack()) {

            mSettingWlData.setSuspTireJack(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_TIRE_JACK]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_TIRE_JACK_MODE));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_TIRE_JACK_MODE));
        }

        //71
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]
            != mSettingWlData.getSvcDelay()) {

            mSettingWlData.setSvcDelay(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_DELAY]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SVC_DELAY));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SVC_DELAY,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SVC_DELAY));

        }

        //72
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]
            != mSettingWlData.getSvcGuidelines()) {

            mSettingWlData.setSvcGuidelines(data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.SVC_GUIDELINES]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SVC_GUIDELINES));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SVC_GUIDELINES,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SVC_GUIDELINES));
        }

        //73
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TELEMATICSETUPACK
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TELEMATICSETUPACK]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TELEMATICSETUPACK]
            != mSettingWlData.getTelematicSetupPack()) {

            mSettingWlData.setTelematicSetupPack(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TELEMATICSETUPACK]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TELEMATICSETUPACK,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TELEMATICSETUPACK]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.TELEMATICSETUPACK,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TELEMATICSETUPACK));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TELEMATICSETUPACK,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TELEMATICSETUPACK));
        }

        //74
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]
            != mSettingWlData.getTemperatureUnit()) {

            mSettingWlData.setTemperatureUnit(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.TEMP_UNIT]);
            if (mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .UNITS_TEMPERATURE));
            } else {
                mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingsForDT25(
                        VsmServiceInterfaceConstants
                                .Kind.UNITS_TEMPERATURE);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .UNITS_TEMPERATURE));
        }


        //76
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]
            != mSettingWlData.getTiltMirrRev()) {

            mSettingWlData.setTiltMirrRev(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.TILT_MIRR_REV]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE));
        }

        //77
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]
            != mSettingWlData.getTireFillAlert()) {

            mSettingWlData.setTireFillAlert(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.TIRE_FILL_ALERT]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TIRE_FILL_ALERT));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TIRE_FILL_ALERT));
        }

        //78
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]
            != mSettingWlData.getTorqueUnit()) {

            mSettingWlData.setTorqueUnit(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.TORQUE_UNIT]);
            if (!mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .TORQUE_UNIT));
            } else {
                mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingsForDT25(
                        VsmServiceInterfaceConstants
                                .Kind.TORQUE_UNIT);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TORQUE_UNIT));
        }

        //79
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]
            != mSettingWlData.getTrafficSignInfo()) {

            mSettingWlData.setTrafficSignInfo(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_INFO]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION));
        }


        //80
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]
            != mSettingWlData.getTrafficSignWarn()) {

            mSettingWlData.setTrafficSignWarn(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAFFIC_SIGN_WARN]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
        }

        //81
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]
            != mSettingWlData.getTyrePressureUnit()) {

            mSettingWlData.setTyrePressureUnit(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.UNITS,
                VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.TYREPRESS_UNIT]);
            if (!mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
            } else {
                mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingsForDT25(
                        VsmServiceInterfaceConstants
                                .Kind.UNITS_PRESSURE);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
        }

        //82
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.VIRTUAL_WALL
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.VIRTUAL_WALL]
            != mSettingWlData.getVirtualWall()) {
            mSettingWlData.setVirtualWall(data[IpcManagerConstants.IpcVehicleSettingWlIndex.VIRTUAL_WALL]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
                (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.VIRTUAL_WALL]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.VIRTUAL_WALL));

        }

        //83
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB
            && data[IpcManagerConstants.IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB]
            != mSettingWlData.getWindowsWithFob()) {

            mSettingWlData.setWindowsWithFob(data[IpcManagerConstants.IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                data[IpcManagerConstants.IpcVehicleSettingWlIndex.WINDOWS_WITH_FOB]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB));
        }

        /*if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.EPB_MODE_FEEDBACK_STATUS
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.EPB_MODE_FEEDBACK_STATUS]
                != mSettingWlData.getEpbModeFdbkStatus()) {

            mSettingWlData.setEpbModeFdbkStatus(data[IpcManagerConstants.IpcVehicleSettingWlIndex
            .EPB_MODE_FEEDBACK_STATUS]);
            handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
                    mSettingWlData.getEpbModeFdbkStatus());

        }*/

        //88
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]
                != mSettingWlData.getActiveParkMode()) {

            mSettingWlData.setActiveParkMode(data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]);
        }

        //89
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]
                != mSettingWlData.getActiveParkProxChime()) {

            mSettingWlData.setActiveParkProxChime(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                    .ACTIVE_PARK_PROX_CHIME]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]);
        }

        //90
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.POWER_SIDE_STEP
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.POWER_SIDE_STEP]
                != mSettingWlData.getPowerSideStep()) {

            mSettingWlData.setPowerSideStep(data[IpcManagerConstants.IpcVehicleSettingWlIndex.POWER_SIDE_STEP]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.POWER_SIDE_STEP]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP));
        }

        //92
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_FLSH_LGHT_LOW
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_FLSH_LGHT_LOW]
                != mSettingWlData.getSuspFlshLghtWithLower()) {

            mSettingWlData.setSuspFlshLghtWithLower(data[IpcManagerConstants.IpcVehicleSettingWlIndex
                    .SUSP_FLSH_LGHT_LOW]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION,
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_FLSH_LGHT_LOW]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER));
        }

        //93
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW]
                != mSettingWlData.getSuspSoundHrnWithLower()) {
            mSettingWlData.setSuspSoundHrnWithLower(data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION,
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.SUSP_SOUND_HRN_LOW]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER));
        }
        //do not change the order of data 96,95,94
        //96
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM
                && (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM]
                != mSettingWlData.getTrailerSelected()
                || data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM]
                != mUtil.getPropertyValueMap()
                .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER))) {

            mSettingWlData.setTrailerSelected(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NUM]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));

            Util.saveTrailerCurrentValueToSharedPreference(mContext, VehicleServiceConstants.CURRENT_TRAILER,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .TRAILER_SETTING_CURRENT_TRAILER));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
        }
        //95
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME]
                != mSettingWlData.getTrailerName()) {
            if (data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME] != TrailerSettingsTrailerNameDT25.GOOSE
                    && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME]
                    != TrailerSettingsTrailerNameDT25.FIFTH) {
                int currentTrailer = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .TRAILER_SETTING_CURRENT_TRAILER);

                mSettingWlData.setTrailerName(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME]);
                mUtil.getVehicleServicePropertyConstant(
                        VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                        VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                        data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_NAME]);

                String key = VehicleServiceConstants.CURRENT_TRAILER_NAME + currentTrailer;
                saveTrailerValuesInSharPref(key, (int) data[IpcManagerConstants
                        .IpcVehicleSettingWlIndex.TRAILER_NAME], currentTrailer);

                notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME));
            }
        }
        //94
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE]
                != mSettingWlData.getTrailerBrakeType()) {
            int currentTrailer = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER);
            mSettingWlData.setTrailerBrakeType(data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                    VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE]);

            String key = VehicleServiceConstants.CURRENT_TRAILER_BRAKE + currentTrailer;
            saveTrailerValuesInSharPref(key, (int) data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.TRAILER_BRK_TYPE], currentTrailer);

            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING));
        }
        //98
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT]
                != mSettingWlData.getSaftyTrailerBlindspot()) {
            mSettingWlData.setSaftyTrailerBlindspot(data[IpcManagerConstants
                    .IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    data[IpcManagerConstants.IpcVehicleSettingWlIndex.TRAILER_DETECTION_BLIND_SPOT]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
        }
        if (mPersonalAccountCloudDataManager.isTelematicCloudSettingTimerRunning()) {
            mPersonalAccountCloudDataManager.notifyCloudSettingChangeStatus();
        }
        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    public void setVehicleSpeedInfoCommand(byte[] data) {
        entryLog();
        if (data.length > VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_LO) {
            byte[] vehicleSpeed = new byte[]{data[VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_HI],
                data[VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_LO]};

            if (getInt(vehicleSpeed) != mVehicleSpeedInfoData.getVehicleSpeed()) {

                mVehicleSpeedInfoData.setVehicleSpeed(vehicleSpeed);
                if (mUtil.isDT25()) {
                    mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                            getInt(vehicleSpeed));
                    notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO, getInt(vehicleSpeed));
                    insertDataToProfileDb(VsmServiceInterfaceConstants
                            .Kind.VEHICLE_INFO_SPEED_VSO, getInt(vehicleSpeed));
                    handleTyrePressureOnDd();
                }

            }

            if (data[VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_UNIT]
                != mVehicleSpeedInfoData.getSpeedUnit()) {

                mVehicleSpeedInfoData.setSpeedUnit(data[VsmServiceConstants.VehicleSpeedDataPosition
                    .VEHICLE_SPEED_UNIT]);
            }

            if (data[VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_VSO_SIG_FAIL]
                != mVehicleSpeedInfoData.getVehicleSpeedVsoFail()) {

                mVehicleSpeedInfoData.setVehicleSpeedVsoFail(data[VsmServiceConstants.VehicleSpeedDataPosition
                    .VEHICLE_SPEED_VSO_SIG_FAIL]);

            }

            byte[] vehicleSpeedVsoByte = new byte[]{data[VsmServiceConstants.VehicleSpeedDataPosition
                .VEHICLE_SPEED_VSO_SIG_HI],
                data[VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_VSO_SIG_LO]};
            if (getInt(vehicleSpeedVsoByte) != mVehicleSpeedInfoData.getVehicleSpeedVso()) {
                int vehicleSpeedVsoBefore = mVehicleSpeedInfoData.getVehicleSpeedVso();
                mVehicleSpeedInfoData.setVehicleSpeedVso(vehicleSpeedVsoByte);
                mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                        getInt(vehicleSpeed));
                if (isSpeedThresholdCrossed(vehicleSpeedVsoBefore)) {
                    handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                        mVehicleSpeedInfoData.getVehicleSpeedVso());
                }
            }
        }
        exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the Vehicle Speed status
     */
    public void setVehicleSpeed(byte[] data) {
        entryLog();
        if (data.length > VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_LO) {
            byte[] vehicleSpeed = new byte[]{data[VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_HI],
                data[VsmServiceConstants.VehicleSpeedDataPosition.VEHICLE_SPEED_LO]};
            int vehicleSpeedValue = getInt(vehicleSpeed);
            mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                vehicleSpeedValue);
            notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO, vehicleSpeedValue);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO, vehicleSpeedValue);
        }
        exitLog();
    }

    /**
     * @brief Method to handle the Vehicle Speed status of tyre pressure
     */
    private void handleTyrePressureOnDd() {
        if (getmPreviousSpeed() == VsmServiceInterfaceConstants.INVALID_VALUE) {
            if (mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                    >= VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25) {
                setmPreviousSpeed(VehicleServiceConstants.INITIAL_VALUE_ONE);
                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed(1)");
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                handleDriverDistarctionOnTirePressure();
            } else {
                setmPreviousSpeed(VsmServiceInterfaceConstants.INITIAL_VALUE);
                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed(0) ");
                notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
            }
        } else if (getmPreviousSpeed() == VehicleServiceConstants.INITIAL_VALUE_ONE) {
            if (mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                    >= VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25) {
                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed +speed>=th+previous=1 ");
            } else {
                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed +speed<th+previous=1 ");
                notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                setmPreviousSpeed(VsmServiceInterfaceConstants.INITIAL_VALUE);
            }
        } else if (getmPreviousSpeed() == VsmServiceInterfaceConstants.INITIAL_VALUE) {
            if (mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO)
                    >= VehicleServiceConstants.VEHICLE_SPEED_THREE_MPH_TO_KMPH_DT25) {
                TraceLog.log(Log.INFO, "VSM formatter", "setpreviousspeed +speed<th+previous=0 ");
                notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER));
                notifyStatus(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO));
                setmPreviousSpeed(VehicleServiceConstants.INITIAL_VALUE_ONE);
                handleDriverDistarctionOnTirePressure();
            } else {
                TraceLog.log(Log.WARN, "VSM formatter", "setpreviousspeed +speed<th+previous=0 ");
            }
        } else {
            TraceLog.log(Log.WARN, "VsmFormatter:", " previous speed:null" + getmPreviousSpeed());
        }

    }

    /**
     * @param vehicleSpeedVsoBefore : Previous vehicle speed registered
     * @return boolean : whether vehicle speed threshold crossed
     * @brief Method to determine whether vehicle speed crossed threshold value
     */
    private boolean isSpeedThresholdCrossed(int vehicleSpeedVsoBefore) {
        boolean isThresholdCrossed;
        int speedUnit = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED);
        if (speedUnit == CpuComServiceConstants.VehicleSpeedUnit.MPH) {
            isThresholdCrossed = Util.speedToKph(vehicleSpeedVsoBefore) <= VsmServiceConstants.VEHICLE_CAR_MOVING
                && Util.speedToKph(mVehicleSpeedInfoData.getVehicleSpeedVso()) > VsmServiceConstants
                .VEHICLE_CAR_MOVING;
        } else {
            isThresholdCrossed = vehicleSpeedVsoBefore <= VsmServiceConstants.VEHICLE_CAR_MOVING
                && mVehicleSpeedInfoData.getVehicleSpeedVso() > VsmServiceConstants.VEHICLE_CAR_MOVING;
        }

        return isThresholdCrossed;
    }

    /**
     * @return converted int value
     * @brief Method to convert byte array to int
     */
    private int getInt(byte[] bytes) {
        return ((bytes[1] & 0XFF) | ((bytes[0] & 0XFF) << 8));
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSetting4Command(byte[] data) {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
            "setSetting4Command VSM :-" + Arrays.toString(data));
        if (data[VsmServiceConstants.Settings4DataPosition.TRAFFIC_SIGN_WARN]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings4DataPosition.TRAFFIC_SIGN_WARN
            && data[VsmServiceConstants.Settings4DataPosition.TRAFFIC_SIGN_WARN]
            != mSetting4Data.getTrafficSignWarn()) {

            mSetting4Data.setTrafficSignWarn(data[VsmServiceConstants.Settings4DataPosition
                .TRAFFIC_SIGN_WARN]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                data[VsmServiceConstants
                    .Settings4DataPosition.TRAFFIC_SIGN_WARN]);
            if (!mTrafficWarn.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_TRAFFIC_SIGN_ASSIST_WARNING));
        }

        if (data[VsmServiceConstants.Settings4DataPosition.SIGN_CAPTURE_MODE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings4DataPosition.SIGN_CAPTURE_MODE
            && data[VsmServiceConstants.Settings4DataPosition.SIGN_CAPTURE_MODE] != mSetting4Data
            .getSignCaptureModeReq()) {

            mSetting4Data.setSignCaptureModeReq(data[VsmServiceConstants.Settings4DataPosition
                .SIGN_CAPTURE_MODE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                data[VsmServiceConstants.Settings4DataPosition.SIGN_CAPTURE_MODE]);
            if (!mSignCaptureMode.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_INTELLIGENT_SPEED_LIMITER));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_INTELLIGENT_SPEED_LIMITER));
        }

        if (data[VsmServiceConstants.Settings4DataPosition.NEW_SPEED_ZONE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings4DataPosition.NEW_SPEED_ZONE
            && data[VsmServiceConstants.Settings4DataPosition.NEW_SPEED_ZONE] != mSetting4Data
            .getNewSpdZoneIndReq()) {
            mSetting4Data.setNewSpdZoneIndReq(data[VsmServiceConstants.Settings4DataPosition.NEW_SPEED_ZONE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION, data[VsmServiceConstants
                    .Settings4DataPosition.NEW_SPEED_ZONE]);
            if (!mNewSpeedZone.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_NEW_SPEED_ZONE_INDICATION));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_NEW_SPEED_ZONE_INDICATION));
        }

        if (data[VsmServiceConstants.Settings4DataPosition.E_CHARGE_SOC_RANGE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings4DataPosition.E_CHARGE_SOC_RANGE
            && data[VsmServiceConstants.Settings4DataPosition.E_CHARGE_SOC_RANGE] != mSetting4Data
            .getEchargeSocRange()) {
            mSetting4Data.setEchargeSocRange(data[VsmServiceConstants.Settings4DataPosition
                .E_CHARGE_SOC_RANGE]);

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK, data[VsmServiceConstants
                    .Settings4DataPosition.E_CHARGE_SOC_RANGE]);
            if (!mEchargeSocRange.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .E_CHARGE_SOC_RANGE));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.E_CHARGE_SOC_RANGE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .E_CHARGE_SOC_RANGE));
        }

        if (data[VsmServiceConstants.Settings4DataPosition.GREETING_LIGHT_LEVEL]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings4DataPosition.GREETING_LIGHT_LEVEL
            && data[VsmServiceConstants.Settings4DataPosition.GREETING_LIGHT_LEVEL]
            != mSetting4Data.getGreetingLightLevel()) {
            mSetting4Data.setGreetingLightLevel(data[VsmServiceConstants.Settings4DataPosition.GREETING_LIGHT_LEVEL]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL, (byte)
                    data[VsmServiceConstants.Settings4DataPosition.GREETING_LIGHT_LEVEL]);
            if (!mGreetingLightLevel.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_GREETING_LIGHTS_LEVEL));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_GREETING_LIGHTS_LEVEL));
        }

        if (data[VsmServiceConstants.Settings4DataPosition.HEADLAMP_ON_WITH_WIPER_ENABLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.Settings4DataPosition.HEADLAMP_ON_WITH_WIPER_ENABLE
            && data[VsmServiceConstants.Settings4DataPosition.HEADLAMP_ON_WITH_WIPER_ENABLE]
            != mSetting4Data.getHeadlampOnWithWiperEnable()) {
            mSetting4Data.setHeadlampOnWithWiperEnable(data[VsmServiceConstants
                .Settings4DataPosition.HEADLAMP_ON_WITH_WIPER_ENABLE]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                data[VsmServiceConstants.Settings4DataPosition.HEADLAMP_ON_WITH_WIPER_ENABLE]);
            if (!mHeadlampOnWithWipers.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHTS_WITH_WIPERS));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHTS_WITH_WIPERS));
        }

        exitLog();
    }

    /**
     * @brief Get Driver Distraction Status
     */
    public void getDriverDistractionStatus() {
        TraceLog.entryLog();
        int judgmentType3 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
        int judgmentType4 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;

        if (mDdControlManager != null) {
            try {
                judgmentType3 = (mDdControlManager.getJudgementState(EJudgmentType.Type3)
                    .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED :
                    VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
                judgmentType4 = (mDdControlManager.getJudgementState(EJudgmentType.Type4)
                    .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED :
                    VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
            } catch (IllegalStateException ex) {
                TraceLog.exceptionLog(VehicleControlServiceConstants.TAG, ex);
            }
        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_DRIVERDISTRACTION_JUDGMENTTYPE3,
            judgmentType3);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_GET_DRIVERDISTRACTION_JUDGMENTTYPE4,
            judgmentType4);

        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
            judgmentType3);
        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
            judgmentType4);
        TraceLog.exitLog();
    }

    /**
     * @param title         : popup title.
     * @param content       : popup content.
     * @param popUpType     : popup type.
     * @param popUpPriority : popUp Priority.
     * @param popUpTimeout  : popUp Timeout.
     * @brief Method to create remote view and show Epb maintenance mode related Popup.
     */
    public void showEpbPopup(int popUpId, String title, String content, int popUpType, int popUpPriority,
                             int popUpTimeout, int fallbackPopup) {
        entryLog();
        int vehicleModel = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_HANDLE_ENABLE_EPB_FDBK, vehicleModel);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_SHOW_POPUP_ID,
            popUpId);
        if (mEpbPopupControlManager.getCurrentReceiptNo() != INVALID_RECEIPT_NUMBER) {
            mPopupControlManager.cancel(mEpbPopupControlManager.getCurrentReceiptNo(), false);
        }
        if (popUpType == VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP) {
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            RemoteViews views;
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup_with_one_message);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup);
            }

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message1,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);

            String buttonYes = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_YES);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonYes);
            String buttonNo = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_NO);
            views.setCharSequence(R.id.button_two,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonNo);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent.setAction(VehicleServiceConstants.PopupAction.BUTTON1_ACTION);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent2.setAction(VehicleServiceConstants.PopupAction.BUTTON2_ACTION);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CANCEL_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntent2);

            final Intent onClickIntent3 = mPopupControlManager.createIntent();
            onClickIntent3.setClass(mContext, PopupReceiver.class);
            onClickIntent3.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent3.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent3.setAction(VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent3, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(popUpTimeout)
                .setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            intentList.add(onClickIntent3);

            int mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mEpbPopupControlManager.setCurrentReceiptNo(mReceiptNumber);

            mLoggerInstance.info(VehicleServiceLogId
                .VSM_FORMAT_3_BUTTON_SHOW_POPUP_RECEIPT_NUMBER, mReceiptNumber);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }

        } else if (popUpType == VehicleServiceConstants.PopupType.BASIC_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_without_close);

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent.setAction(VehicleServiceConstants.PopupAction.BUTTON1_ACTION);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(popUpTimeout)
                .setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mEpbPopupControlManager.setCurrentReceiptNo(mReceiptNumber);
            mLoggerInstance.info(VehicleServiceLogId
                .VSM_FORMAT_SHOW_POPUP_RECEIPT_NUMBER, mReceiptNumber);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }

        } else if (popUpType == VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP) {

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent.setAction(VehicleServiceConstants.PopupAction.BUTTON1_ACTION);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent2.setAction(VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(popUpTimeout)
                .setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mEpbPopupControlManager.setCurrentReceiptNo(mReceiptNumber);
            mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mReceiptNumber);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        } else if (popUpType == VehicleServiceConstants.PopupType.INFORMATION_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_3);

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent2.setAction(VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(VehicleServiceConstants.POPUP_TIMEOUT).setContent(views)
                .setUserOperation(true);

            int[] buttonIds = {R.id.image_view_icon_close};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mEpbPopupControlManager.setCurrentReceiptNo(mReceiptNumber);
        } else if (popUpType == VehicleServiceConstants.PopupType.INFORMATION_POPUP_WITH_CLOSE) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);

            views.setViewVisibility(R.id.button_one, View.GONE);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent2.setAction(VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(popUpTimeout).setContent(views)
                .setUserOperation(true);

            int[] buttonIds = {R.id.image_view_icon_close};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mEpbPopupControlManager.setCurrentReceiptNo(mReceiptNumber);
        } else if (popUpType == VehicleServiceConstants.PopupType.INFORMATION_POPUP_WITH_PROGRESS) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                R.layout.no_button_popup_with_doted_progress_bar);

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);

            views.setViewVisibility(R.id.text_view_message2, View.GONE);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent2.setAction(VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(popUpTimeout).setContent(views)
                .setUserOperation(true);

            int[] buttonIds = {R.id.image_view_icon_close};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mEpbPopupControlManager.setCurrentReceiptNo(mReceiptNumber);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                "showEpbPopup NOT EXPECTED VALUE : " + popUpType);
        }
        exitLog();
    }

    /**
     * @param title         : popup title.
     * @param content       : popup content.
     * @param popUpType     : popup type.
     * @param popUpPriority : popUp Priority.
     * @param popUpTimeout  : popUp Timeout.
     * @brief Method to create remote view and show Epb maintenance mode related Popup.
     */
    public void showDeletePopup(int popUpId, String title, String content, int popUpType, int popUpPriority,
                                int popUpTimeout, int fallbackPopup) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_SHOW_POPUP_ID,
            popUpId);
        if (popUpType == VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP) {
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            RemoteViews views;
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup_with_one_message);
            } else {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                    .two_button_popup);
            }

            views.setCharSequence(R.id.text_view_title,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message1,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, content);

            String buttonYes = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_YES);
            views.setCharSequence(R.id.button_one,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonYes);
            String buttonNo = Utils.getStringResource(mContext,
                VehicleServiceConstants.PopupConstant.BUTTON_NO);
            views.setCharSequence(R.id.button_two,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonNo);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent.setAction(VehicleServiceConstants.PopupAction.BUTTON1_ACTION);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent2.setAction(VehicleServiceConstants.PopupAction.BUTTON2_ACTION);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CANCEL_BUTTON_REQUEST_CODE, onClickIntent2,
                PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntent2);

            final Intent onClickIntent3 = mPopupControlManager.createIntent();
            onClickIntent3.setClass(mContext, PopupReceiver.class);
            onClickIntent3.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
            onClickIntent3.putExtra(INTENT_EXTRA_POPUP_FALLBACK_ID_KEY, fallbackPopup);
            onClickIntent3.setAction(VehicleServiceConstants.PopupAction.CLOSE_BUTTON_ACTION);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, onClickIntent3, PendingIntent
                    .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                .setDisplayTime(popUpTimeout)
                .setContent(views)
                .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            intentList.add(onClickIntent3);

            int mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
            mEpbPopupControlManager.setCurrentReceiptNo(mReceiptNumber);

            TraceLog.log(Log.WARN, "TPMS", "Delete popup mReceiptNumber " + mReceiptNumber);
            mLoggerInstance.info(VehicleServiceLogId
                .VSM_FORMAT_3_BUTTON_SHOW_POPUP_RECEIPT_NUMBER, mReceiptNumber);
            if (mReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        }
        exitLog();
    }

    /**
     * @param settingsId : Id of the setting
     * @return Boolean : Available status.
     * @brief Method to check feature need to show popup Validation
     */
    private Boolean isPopupValidation(int settingsId) {
        Boolean status = false;
        for (Integer var : mFeatureListShowPopup) {
            if (settingsId == var) {
                status = true;
            }
        }
        return status;
    }

    /**
     * @param settingsId : Id of the setting
     * @brief Method to show popup Validation
     */
    private void showPopupValidation(int settingsId) {
        if (settingsId == VsmServiceInterfaceConstants.Kind.BRAKES_BRAKE_SERVICE) {
            if (sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS)
                == VsmServiceInterfaceConstants.EpbMaintenanceMode.OFF
                    && mWorkingModeStatus == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID) {
                handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                    VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus.EPB_SERVICE_MODE_INITIAL);
            } else if (sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS)
                == VsmServiceInterfaceConstants.EpbMaintenanceMode.ON) {
                if (mUtil.isPNetArchitecture()) {
                    handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                        VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                            .EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE);
                    TraceLog.log(TAG, " Epb service popups : ALREADY PARK_BRAKE_RETRACTED ");
                } else {
                    handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                        VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                            .EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE);
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                    "BRAKES_BRAKE_SERVICE NOT EXPECTED VALUE ");
            }
        }
    }

    /**
     * @param localMap : Map with updated profile details.
     * @brief Method to update Property Value Map, on change of profile.
     */
    public void updatePropertyMapOnProfileChange(HashMap<Integer, Integer> localMap) {
        entryLog();
        sPropertyValueMap.clear();
        sPropertyValueMap = localMap;
        getDriverDistractionStatus();
        exitLog();
    }

    /**
     * Handle Delete tire pressure popup
     */
    public void handleDeleteTirePressurePopup() {
        sendRadioA4RequestForDeleteTire(VsmServiceInterfaceConstants.Kind.CLEAR_TRLR_TPM_SETTINGS,
            sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER) + 1);
        mClearTpmSignalAcknowledgementTimer.start();
    }

    /**
     * @param kind : Kind constant of VsmService.
     * @brief This method will handle EPB service mode popups
     */
    public void handleEpbServicePopups(int kind, int value) {
        entryLog();
        TraceLog.log(TAG, " handleEpbServicePopups kind : " + kind + " value : " + value);
        TraceLog.log(TAG, " handleEpbServicePopups timer status :" + mEpbMaintenanceModeTimer.isRunning());
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_TIMER_STATUS,
            mEpbMaintenanceModeTimer.isRunning());
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_POPUP_KIND, kind);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_POPUP_VALUE, value);

        if (FeatureSetServiceManager.getInstance().isVsmFeatureAvailable(VsmServiceInterfaceConstants
            .Kind.BRAKES_BRAKE_SERVICE)) {
            TraceLog.log(TAG, " Epb service popups : kind - " + kind + " value - " + value);
            String popUpTitle = Utils.getStringResource(mContext, VehicleServiceConstants
                .PopupConstant.BRAKE_SERVICE_TITLE);
            int fallbackStatusEntry = VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus
                .EPB_SERVICE_MODE_INITIAL;
            int fallbackStatusExit = VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                .EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE;

            String popUpContent;
            if (mUtil.isPNetArchitecture()) {

                TraceLog.log(TAG, " Epb service popups : getEpbModeStatus " + mSetting2Data.getEpbModeStatus());
                TraceLog.log(TAG, " Epb service popups : WORKING_CONDITION EPB VALUE "
                    + sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS));

                if ((kind == VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO
                    || (kind == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION
                    && value == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID))
                    && mSetting2Data.getEpbModeStatus() == VsmServiceInterfaceConstants.EpbMaintenanceMode.ON) {
                    TraceLog.log(TAG, " Epb service popups : WORKING_CONDITION UPDATE ");
                    TraceLog.log(TAG, " Epb service popups : PARK_BRAKE_RETRACTED IGN CHANGE ");
                    popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                        .PopupConstant.EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE);
                    showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE,
                        popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                        VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                        INITIAL_VALUE);

                } else if (kind != VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO) {
                    if (kind == VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS
                        && value == VsmServiceInterfaceConstants.EpbMaintenanceMode.ON
                        || value == VsmServiceInterfaceConstants.EpbMaintenanceMode.OFF) {

                        if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                            .EpbMaintenanceMode.ON) {
                            mEpbMaintenanceModeTimer.stop();
                            TraceLog.log(TAG, " Epb service popups : PARK_BRAKE_RETRACTED = 0/1");
                            popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE);
                            showEpbPopup(VehicleServiceConstants
                                    .PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE,
                                popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                                VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                                INITIAL_VALUE);
                        }
                        insertDataToProfileDb(kind, value);
                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus
                        .EPB_SERVICE_MODE_INITIAL) {
                        TraceLog.log(TAG, " Epb service popups : EPB_SERVICE_MODE_INITIAL = 30 ");
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ENABLE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ENABLE, popUpTitle,
                            popUpContent, VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                            INITIAL_VALUE);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus
                        .EPB_SERVICE_MODE_INITIALIZING) {
                        TraceLog.log(TAG, " Epb service popups : EPB_SERVICE_MODE_INITIALIZING = 32 ");
                        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_EPB_INITIALIZING);
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_INITIALIZING);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_INITIALIZING,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType
                                .INFORMATION_POPUP_WITH_PROGRESS, VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, VsmServiceConstants.INITIAL_VALUE);
                        if (isCheckFdbkValueIntitially()) {
                            Handler handler = new Handler(Looper.getMainLooper());
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    handleEnableEpbfdbkStatus();
                                }
                            }, 500);
                            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_EPB_INITIALIZING_TIMER_STOPPED);
                        } else {
                            mLoggerInstance.info(VehicleServiceLogId
                                .VEHICLE_SERVICE_HANDLE_ENABLE_EPB_FDBK_UNAVAILABLE);
                            TraceLog.log(TAG, " Epb service popups : EPB_FDBK_UNAVAILABLE");
                        }

                    } else if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION) {
                        TraceLog.log(TAG, " Epb service popups : ERR_VEHICLE_IN_MOTION = 5");
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_MOTION);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, fallbackStatusEntry);

                    } else if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL) {
                        TraceLog.log(TAG, " Epb service popups : ERR_VEHICLE_PARK_NEUTRAL = 8 ");
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_PARK_NEUTRAL);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, fallbackStatusEntry);

                    } else if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE) {
                        TraceLog.log(TAG, " Epb service popups : ERR_RELEASE_PARK_BRAKE = 7 ");
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, fallbackStatusEntry);

                    } else if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED) {
                        TraceLog.log(TAG, " Epb service popups : ERR_VEHICLE_BRAKE_PRESSED = 6 ");
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_BRAKE_PRESSED);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, fallbackStatusEntry);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                        .EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_SPEED_NOT_ZERO) {
                        TraceLog.log(TAG, " Epb service popups : ERR_VEHICLE_SPEED_NOT_ZERO = 9 ");
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_EXIT_ERR_VEHICLE_IN_MOTION);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, fallbackStatusExit);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                        .EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE
                        || value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                        .EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE_2) {
                        TraceLog.log(TAG, " Epb service popups : RETRACTED_ACTIVATE_PARK_BRAKE = 13/17 ");
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_PARK_BRAKE_RETRACTED);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_PARK_BRAKE_RETRACTED,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                            INITIAL_VALUE);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                        .EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION) {
                        TraceLog.log(TAG, " Epb service popups : EXIT_ERR_VEHICLE_IN_MOTION = 10 ");
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, fallbackStatusExit);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                        .EPB_EXIT_SERVICE_MODE_COMPLETE) {
                        TraceLog.log(TAG, " Epb service popups : SERVICE_MODE_COMPLETE = 14 ");
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_EXIT_COMPLETE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_COMPLETE,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, INITIAL_VALUE);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus
                        .EPB_SERVICE_MODE_NO_RESPONSE) {
                        TraceLog.log(TAG, " Epb service popups : EPB_SERVICE_MODE_NO_RESPONSE = 0 ");
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_NO_REPONSE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_NO_RESPONSE,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, fallbackStatusEntry);

                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "EPB_MAINTENANCE_FEEDBACK_MODE NOT EXPECTED VALUE : " + value);
                    }
                } else {
                    TraceLog.log(TAG, " Epb service popups : kind value : " + kind);
                }
            } else {
                if ((kind == VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO
                    || (kind == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION
                    && value == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID))
                    && sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS)
                    == VsmServiceInterfaceConstants.EpbMaintenanceMode.ON) {

                    popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                        .PopupConstant.EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE);
                    showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE,
                        popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                        VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                        INITIAL_VALUE);

                } else if (kind != VsmServiceInterfaceConstants.Kind.VEHICLE_INFO_SPEED_VSO) {
                    if (kind == VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS
                        && value == VsmServiceInterfaceConstants.EpbMaintenanceMode.ON
                        || value == VsmServiceInterfaceConstants.EpbMaintenanceMode.OFF) {

                        if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                            .EpbMaintenanceMode.ON) {
                            mEpbMaintenanceModeTimer.stop();
                            popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE);
                            showEpbPopup(VehicleServiceConstants
                                    .PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE,
                                popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                                VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                                INITIAL_VALUE);
                        }
                        insertDataToProfileDb(kind, value);
                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus
                        .EPB_SERVICE_MODE_INITIAL) {
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ENABLE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ENABLE, popUpTitle,
                            popUpContent, VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                            INITIAL_VALUE);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus
                        .EPB_SERVICE_MODE_INITIALIZING) {
                        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_EPB_INITIALIZING);
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_INITIALIZING);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_INITIALIZING,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType
                                .INFORMATION_POPUP_WITH_PROGRESS, VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.POPUP_TIMEOUT, VsmServiceConstants.INITIAL_VALUE);
                        if (isCheckFdbkValueIntitially()) {
                            Handler handler = new Handler(Looper.getMainLooper());
                            handler.postDelayed(new Runnable() {
                                @Override
                                public void run() {
                                    handleEnableEpbfdbkStatus();
                                }
                            }, 500);
                            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_EPB_INITIALIZING_TIMER_STOPPED);
                        } else {
                            mLoggerInstance.info(VehicleServiceLogId
                                .VEHICLE_SERVICE_HANDLE_ENABLE_EPB_FDBK_UNAVAILABLE);
                        }
                    } else if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION) {
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_MOTION);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants
                                .EPB_FEEDBACK_POPUP_TIMEOUT, fallbackStatusEntry);

                    } else if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL) {
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_PARK_NEUTRAL);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.EPB_FEEDBACK_POPUP_TIMEOUT, fallbackStatusEntry);

                    } else if (mEpbMaintenanceModeTimer.isRunning() && (value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE
                        || value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                        .EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE_2)) {
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_RELEASE_PARK_BRAKE,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.EPB_FEEDBACK_POPUP_TIMEOUT, fallbackStatusEntry);
                    } else if (mEpbMaintenanceModeTimer.isRunning() && value == VsmServiceInterfaceConstants
                        .EpbMaintenanceFeedbackMode.EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED) {
                        mEpbMaintenanceModeTimer.stop();
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_BRAKE_PRESSED);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.EPB_FEEDBACK_POPUP_TIMEOUT, fallbackStatusEntry);

                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                        .EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_SPEED_NOT_ZERO) {
                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_EXIT_ERR_VEHICLE_IN_MOTION);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.EPB_FEEDBACK_POPUP_TIMEOUT, fallbackStatusExit);
                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                        .EPB_EXIT_SERVICE_MODE_RETRACTED_ACTIVATE_PARK_BRAKE
                        || value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                        .EPB_EXIT_SERVICE_MODE_ERR_ACTIVATE_PARK_BRAKE_2) {

                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_PARK_BRAKE_RETRACTED);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_PARK_BRAKE_RETRACTED,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY, VehicleServiceConstants.POPUP_TIMEOUT,
                            INITIAL_VALUE);
                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                        .EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION) {

                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_EXIT_ERR_VEHICLE_IN_MOTION);
                        int popupId = VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ERR_VEHICLE_IN_MOTION;
                        if (sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                                || mUtil.isDT25()) {
                            popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.EPB_TEXT_EXIT_ERR_ACTIVATE_PARK_BRAKE);
                            popupId = VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_ACTIVATE_PARK_BRAKE;
                        }

                        showEpbPopup(popupId, popUpTitle, popUpContent,
                            VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.EPB_FEEDBACK_POPUP_TIMEOUT, fallbackStatusExit);
                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                        .EPB_EXIT_SERVICE_MODE_COMPLETE) {

                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_EXIT_COMPLETE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_EXIT_SERVICE_MODE_COMPLETE,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.EPB_FEEDBACK_POPUP_TIMEOUT, INITIAL_VALUE);
                    } else if (value == VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus
                        .EPB_SERVICE_MODE_NO_RESPONSE) {

                        popUpContent = Utils.getStringResource(mContext, VehicleServiceConstants
                            .PopupConstant.EPB_TEXT_SERVICE_MODE_ERR_NO_REPONSE);
                        showEpbPopup(VehicleServiceConstants.PopUpId.POPUP_EPB_SERVICE_MODE_ERR_NO_RESPONSE,
                            popUpTitle, popUpContent, VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                            VehicleServiceConstants.POPUP_PRIORITY,
                            VehicleServiceConstants.EPB_FEEDBACK_POPUP_TIMEOUT, fallbackStatusEntry);

                    } else {
                        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "VEHICLE_INFO_SPEED_VSO NOT EXPECTED VALUE : " + value);
                    }
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "BRAKES_BRAKE_SERVICE NOT EXPECTED VALUE : " + kind);
                }
            }
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_NOT_AVAILABLE);
            TraceLog.log(TAG, "Epb Menu not available");
        }
        exitLog();
    }

    private boolean isCheckFdbkValueIntitially() {
        boolean returnVal = false;

        int vehicleModel = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL);
        TraceLog.log(VehicleServiceConstants.TAG, "vehicle model " + vehicleModel);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_HANDLE_ENABLE_EPB_FDBK, vehicleModel);
        if ((vehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
            || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
            || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.DUCATO
            || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV
            || mUtil.isPNetArchitecture())
            && mSetting2Data.getEpbModeFdbkStatus() != INITIAL_VALUE) {
            returnVal = true;
        } else {
            returnVal = false;
        }
        return returnVal;

    }

    /**
     * @param raw : Data byte array.
     * @brief Method to print the cpu command.
     */
    public static String byteArrayToHex(byte[] raw) {
        String result = "Data is Empty";
        if (raw != null) {
            final StringBuilder hex = new StringBuilder(2 * raw.length);
            for (final byte b : raw) {
                hex.append(HEXES.charAt((b & 0xF0) >> 4))
                    .append(HEXES.charAt((b & 0x0F)));
            }
            result = hex.toString();
        }
        return result;
    }

    /**
     * @param title         : popup title.
     * @param mainContent   : popup content.
     * @param subContent    : popup content.
     * @param popUpType     : popup type.
     * @param popUpPriority : popUp Priority.
     * @param popUpTimeout  : popUp Timeout.
     */
    public void showKeySensePopup(int popUpId, String title,
                                  String mainContent, String subContent,
                                  int popUpType, int popUpPriority,
                                  int popUpTimeout) {
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_VSM_SHOW_POPUP_ID,
            new Integer[]{popUpId, popUpType, popUpPriority});

        if (popUpType == VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP) {
            showKeySenseThreeButtonPopup(popUpId, title, mainContent, subContent, popUpPriority, popUpTimeout);
        } else if (popUpType == VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP) {
            showKeySenseTwoButtonPopup(popUpId, title, mainContent, subContent, popUpPriority, popUpTimeout);
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid popupType");
        }
    }

    /**
     * @brief Method to create remote view and show Popup.
     */

    public void showKeySensePopup(int popUpType) {
        entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_SHOW_KEYSENSE_POPUP,
                popUpType);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "popUpType: " + popUpType);
        TraceLog.log(Log.INFO, "KeySenseReset", "showKeySensePopup "
            + popUpType);
        switch (popUpType) {
            case VehicleServiceConstants.PopupType.KEYPAD_POPUP:
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_SETUP_YES, VsmServiceConstants.DEFAULT_VALUE);
                break;
            case VehicleServiceConstants.PopUpId.POPUP_CONFIRM_PIN_SETUP:
                showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_CONFIRM_PIN_SETUP,
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_TITLE),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_CONFIRM_MAIN_CONTENT),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_CONFIRM_SUB_CONTENT),
                    VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP,
                    VehicleServiceConstants.PopupPriority.PRIORITY_FOUR,
                    VehicleServiceConstants.POPUP_TIMEOUT);
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_PIN_SETUP, VsmServiceConstants.DEFAULT_VALUE);
                break;
            case VehicleServiceConstants.PopUpId.CONFIRM_KEYSENSE_POPUP:
                showKeySensePopup(VehicleServiceConstants.PopUpId.CONFIRM_KEYSENSE_POPUP,
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_TITLE),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_CONFIRM_PIN_MAIN_CONTENT),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_CONFIRM_PIN_SUB_CONTENT),
                    VehicleServiceConstants.PopupType.THREE_BUTTON_POPUP,
                    VehicleServiceConstants.PopupPriority.PRIORITY_FOUR,
                    VehicleServiceConstants.POPUP_TIMEOUT);
                break;
            case VehicleServiceConstants.PopUpId.POPUP_SAVE_PIN:
                showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_SAVE_PIN,
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_TITLE),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_PIN_SAVE_CONTENT),
                    VehicleServiceConstants.EMPTY,
                    VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                    VehicleServiceConstants.PopupPriority.PRIORITY_FOUR,
                    VehicleServiceConstants.POPUP_TIMEOUT);
                Util.saveValueToSharedPreference(mContext,
                    VehicleServiceConstants.KEY_SAVE_PIN_NUMBER, mKeySensePin);
                Util.saveValueToSharedPreference(mContext,
                    VehicleServiceConstants.KEY_KEYSENSE_STATUS, 1);
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_PIN_SETUP,
                    VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
                break;
            case VehicleServiceConstants.PopUpId.POPUP_REJECT_PIN_SETUP:
                showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_REJECT_PIN_SETUP,
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_TITLE),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_ERROR_PIN_MAIN_CONTENT),
                    VehicleServiceConstants.EMPTY,
                    VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                    VehicleServiceConstants.PopupPriority.PRIORITY_FOUR,
                    VehicleServiceConstants.POPUP_TIMEOUT);
                break;
            case VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_INCORRECT_PIN:
                showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_INCORRECT_PIN,
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_TITLE),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_INCORRECT_PIN_MAIN_CONTENT),
                    Utils.getStringResource(mContext,
                        VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_INCORRECT_PIN_SUB_CONTENT),
                    VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                    VehicleServiceConstants.PopupPriority.PRIORITY_FOUR,
                    VehicleServiceConstants.POPUP_TIMEOUT);
                break;
            case VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_PIN_BLOCKED:
                showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_PIN_BLOCKED,
                    Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_TITLE),
                    Utils.getStringResource(mContext, VehicleServiceConstants.PopupConstant
                        .KEYSENSE_POPUP_INCORRECT_PIN_LOCK_MAIN_CONTENT),
                    Utils.getStringResource(mContext, VehicleServiceConstants
                        .PopupConstant.KEYSENSE_POPUP_INCORRECT_PIN_SUB_CONTENT),
                    VehicleServiceConstants.PopupType.TWO_BUTTON_POPUP,
                    VehicleServiceConstants.PopupPriority.PRIORITY_FOUR,
                    VehicleServiceConstants.POPUP_TIMEOUT);
                break;
            default:
                break;
        }
        exitLog();
    }

    /**
     * @brief This method will show EPB timeout popup
     */
    private void showTimeOutPopup() {
        mEpbMaintenanceModeTimer.stop();
        handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
            VsmServiceInterfaceConstants.EpbMaintenanceFeedbackStatus.EPB_SERVICE_MODE_NO_RESPONSE);
    }

    /**
     * @brief This method will show setting error popup
     */
    private void showSettingErrorPopup() {
        TraceLog.entryLog();
        showPopup(VehicleServiceConstants.PopUpId.SETTINGS_FAILURE_ACK,
            Utils.getStringResource(mContext, VehicleServiceConstants
                .PopupConstant.SETTING_ERROR_TITLE), Utils
                .getStringResource(mContext, VehicleServiceConstants
                    .PopupConstant.SETTING_ERROR_CONTENT), VehicleServiceConstants
                .PopupType.TWO_BUTTON_POPUP, VehicleServiceConstants.POPUP_PRIORITY,
            VehicleServiceConstants.POPUP_TIMEOUT);
        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will update STFA option in Appdrawer when STFASysEnableFault
     *     is present
     */
    private void updateStfaViewInDrawer() {
        TraceLog.entryLog();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_STFA_SYS_ENABLED_FAULT,
            mStfaEnabledFaultStatus);
        if (mStfaEnabledFaultStatus == VehicleServiceConstants.StfaSysEnabledFault.ABSENT
            && mWorkingModeStatus == VsmServiceInterfaceConstants.WorkingConditionStatus.VALID
            && sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3)
            == VehicleServiceConstants.DEFAULT_SETTING_VALUE_FALSE) {
            mApplicationSupportManager.enableApplicationsByName(VehicleServiceConstants
                .SELECTABLE_TIRE_FILL_ALERT_APP_NAME);
        } else {
            mApplicationSupportManager.disableApplicationByName(VehicleServiceConstants
                .SELECTABLE_TIRE_FILL_ALERT_APP_NAME);
        }
        TraceLog.exitLog();
    }

    /**
     * @param data Byte[] of data
     * @brief This method will update Trailer Length connection status
     */
    private void updateTrailerLengthConnectionStatus(byte[] data) {
        TraceLog.entryLog();
        sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS,
            (int) data[INITIAL_INDEX]);
        notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_LENGTH_STATUS, (int) data[INITIAL_INDEX]);
        TraceLog.exitLog();
    }

    /**
     * @param data Byte[] of data
     * @brief This method will update Blind Spot Status
     */
    private void updateBlindSpotStatus(byte[] data) {
        TraceLog.entryLog();
        int teenKeyPresent = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && teenKeyPresent != VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT, data[0]);
            if (!mBlindSpotAlert.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                        .Kind.SAFETY_BLIND_SPOT_ALERT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.SAFETY_BLIND_SPOT_ALERT));
        } else {
            TraceLog.log(Log.WARN, "Key_sense", "Blind spotTeen Key:" + teenKeyPresent);
        }

        if (data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 1) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                data[1]);
            if (!mTrailerLengthBsa.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT));
        }
        TraceLog.log("VsmFormatter", "BlidSpotData:" + data[2]);
        if (data[2] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 2) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                data[2]);
            if (!mKeysenseBlindSpotAlertSettings.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_BLIND_SPOT_ALERT));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_BLIND_SPOT_ALERT));
        }
        TraceLog.exitLog();
    }

    /**
     * @param data Byte[] of data
     * @brief This method will update Trailer CBC_CFG1 Status
     */
    private void updateCbcCfg1Status(byte[] data) {
        TraceLog.entryLog();
        if (data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > 0 && data[0] != mSetting2Data.getAutoUnlockDoorExit()) {

            mSetting2Data.setAutoUnlockDoorExit(data[0]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT, data[0]);
            if (!mAutoUnlockDoorExitTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_AUTO_UNLOCK_ON_EXIT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_AUTO_UNLOCK_ON_EXIT));
        }

        if (data.length > 1 && data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[1] != mSettingData.getDrlEnable()) {

            mSettingData.setDrlEnable(data[1]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS, VsmServiceInterfaceConstants
                    .Kind.LIGHT_DAYTIME_RUNNING_LIGHTS, data[1]);
            if (!mDaytimeRunningLightsDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_DAYTIME_RUNNING_LIGHTS));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_DAYTIME_RUNNING_LIGHTS));
        }

        if (data.length > 4 && data[2] == VehicleServiceConstants.DEFAULT_BYTE_VALUE_00
            && data[3] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS,
                VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                data[3]);
            if (!mKeyOffPowerDelay.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
            } else {
                mKeyOffPowerDelay.stop();
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
            }
            TraceLog.log(Log.INFO, "KeyOffGen3", "setswitchOffTimeoutSettingValueChanged : "
                + mUtil.getRadioOffDelayValue());
            mIsmManager.setswitchOffTimeoutSettingValueChanged(mUtil.getRadioOffDelayValue());
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY));
        }

        if (data.length > 4 && data[4] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION, VsmServiceInterfaceConstants
                    .Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER, data[4]);
            if (!mFlashLightsWithLowerDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_FLASH_LIGHTS_WITH_LOWER));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_FLASH_LIGHTS_WITH_LOWER));
        }

        if (data[5] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 5) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK, data[5]);
            if (!mFlashLightWLockTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_FLASH_LIGHTS_WITH_LOCK));
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_FLASH_LIGHTS_WITH_LOCK));
            }

            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                (int) data[5]);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_FLASH_LIGHTS_WITH_LOCK));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_FLASH_LIGHTS_WITH_LOCK));
        }

        if (data[6] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 6) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY, data[6]);
            if (!mHeadlightsOffDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHT_OFF_DELAY));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_OFF_DELAY));
        }

        if (data.length > 7 && data[7] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS, data[7]);
            if (!mHeadlightsWithWipersDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHTS_WITH_WIPERS));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHTS_WITH_WIPERS));
        }

        if (data.length > 8 && data[8] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                data[8]);
            if (!mHeadlightIlluminationOnApproachDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH));
        }

        if (data[9] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 9) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR, data[9]);
            if (!mRainSensorSensibility.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .MIRROR_RAIN_SENSOR));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_RAIN_SENSOR));
        }

        if (data.length > 10 && data[10] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS, data[10]);
            if (!mRearCargoDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_REAR_GUIDANCE_CARGO_LIGHTS));
            }
        }

        if (data.length > 11 && data[11] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK, data[11]);
            if (!mRemoteDoorUnlockTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_REMOTE_DOOR_UNLOCK));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_REMOTE_DOOR_UNLOCK));
        }

        if (data.length > 12 && data[12] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK, data[12]);
            if (!mSoundHornWithLockTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_SOUND_HORN_WITH_LOCK));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SOUND_HORN_WITH_LOCK));
        }

        if (data.length > 13 && data[13] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                data[13]);
            if (!mSoundHornWithRemoteStartTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_SOUND_HORN_WITH_REMOTE_START));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SOUND_HORN_WITH_REMOTE_START));
        }

        if (data.length > 14 && data[14] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS, data[14]);
            if (!mAutoDoorLocksTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_AUTO_DOOR_LOCKS));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_AUTO_DOOR_LOCKS));
        }

        if (data.length > 15 && data[15] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER, data[15]);
            if (!mSoundHornWithLowerDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_SOUND_HORN_WITH_LOWER));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_SOUND_HORN_WITH_LOWER));
        }

        if (data.length > 16 && data[16] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR, data[16]);
            if (!mFlashLightWithSlidingDoorTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR));
        }


        if (data.length > 17 && data[17] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR, data[17]);
            if (!mHandsFreeSlidingDoor.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_HANDS_FREE_POWER_SLIDING_DOOR));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_HANDS_FREE_POWER_SLIDING_DOOR));
        }

        if (data.length > 18 && data[18] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT, data[18]);
            if (!mSlidingDoorAlert.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_SLIDING_DOOR_ALERT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_SLIDING_DOOR_ALERT));
        }

        if (data.length > 20 && data[20] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.LIGHTS,
                    VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING, data[20]);
            if (!mSignatureLightningDelayTimer.isRunning()) {
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .LIGHT_SIGNATURE_LIGHTING));
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @param data Byte[] of data
     * @brief This method will update FSM_A1 status.
     */
    private void updateFsmA1Status(byte[] data) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "updateFsmA1Status" + data[0]);
        Log.d("VSMFormatter", "updateFsmA1Status" + data[0]);
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT, data[0]);
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "updateFsmA1Status_notify"
                + mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT));
            if (!mThirdRowPowerLock.isRunning()) {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "updateFsmA1Status_mThirdRowPowerLock.isRunning()"
                    + mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT));
                notifyStatus(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .THIRD_ROW_POWER_LKT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .THIRD_ROW_POWER_LKT));
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "exit updateFsmA1Status");
        }
    }


    /**
     * @param data Byte[] of data
     * @brief This method will update CBC_I1 status.
     */
    private void updateCbcI1Status(byte[] data) {
        TraceLog.entryLog();
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS, data[0]);
            if (!mAutoDimHighBeamsDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_AUTO_DIM_HIGH_BEAMS));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_AUTO_DIM_HIGH_BEAMS));
        }
        TraceLog.exitLog();
    }

    /**
     * @param data Byte[] of data
     * @brief This method will update CBC_I1 status.
     */
    private void updateCbcI6Status(byte[] data) {
        TraceLog.entryLog();
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS, data[0]);
            if (!mPaddleShiftDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_PADDLE_SHIFTERS));
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @param data Byte[] of data
     * @brief This method will update CSW_A1 Status
     */
    private void updateCswmA1Status(byte[] data) {
        TraceLog.entryLog();
        if (data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 1) {

            int remStEnbl = data[0];
            int remStNrmlStEnbl = data[1];
            int autoOnComfortMenu = sPropertyValueMap.get(
                    VsmServiceInterfaceConstants.Kind.PROXI_AUTO_ON_DRIVER_COMFORT_MENU);
            int autoOnDriverComfortStatus = INITIAL_VALUE;
            CloudSettingItemData cloudSettingDetails = mPersonalAccountCloudDataManager.getCloudSettingDetails();
            int previousSettingsValue = mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT);
            if (autoOnComfortMenu == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
                if (remStEnbl == CpuComServiceConstants.RemStEnbl.OFF
                        && remStNrmlStEnbl == CpuComServiceConstants.RemStNrmlStEnbl.OFF) {
                    autoOnDriverComfortStatus = VehicleServiceConstants.AutoOnComfortId.OFF;
                } else if (remStEnbl == CpuComServiceConstants.RemStEnbl.OFF
                        && remStNrmlStEnbl == CpuComServiceConstants.RemStNrmlStEnbl.ON) {
                    autoOnDriverComfortStatus = VehicleServiceConstants.AutoOnComfortId.REMOTE_START;
                } else {
                    TraceLog.log(Log.INFO, TAG,
                            "AUTO_ON_DRIVER_COMFORT VALUE :" + remStEnbl + remStNrmlStEnbl);
                }
            } else if (autoOnComfortMenu == VsmServiceConstants.DEFAULT_SETTING_VALUE_INDEX_THIRD) {
                if (remStEnbl == CpuComServiceConstants.RemStEnbl.OFF
                        && remStNrmlStEnbl == CpuComServiceConstants.RemStNrmlStEnbl.OFF) {
                    autoOnDriverComfortStatus = VehicleServiceConstants.AutoOnComfortId.OFF;
                } else if (remStEnbl == CpuComServiceConstants.RemStEnbl.ON
                        && remStNrmlStEnbl == CpuComServiceConstants.RemStNrmlStEnbl.OFF) {
                    autoOnDriverComfortStatus = VehicleServiceConstants.AutoOnComfortId.REMOTE_START;
                } else if (remStEnbl == CpuComServiceConstants.RemStEnbl.OFF
                        && remStNrmlStEnbl == CpuComServiceConstants.RemStNrmlStEnbl.ON) {
                    autoOnDriverComfortStatus = VehicleServiceConstants.AutoOnComfortId.REMOTE_NORMAL_START;
                } else {
                    TraceLog.log(Log.INFO, TAG,
                            "AUTO_ON_DRIVER_COMFORT VALUE :" + remStEnbl + remStNrmlStEnbl);
                }
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "AUTO_ON_DRIVER_COMFORT NOT AVAILABLE :" + autoOnComfortMenu);
            }

            mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                    autoOnDriverComfortStatus);

            if (!mRemStNrmlStEnbl.isRunning() && !mPersonalAccountCloudDataManager
                    .isCloudSettingTimerRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                        mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT));
            }

            if (mPersonalAccountCloudDataManager.isCloudSettingTimerRunning()) {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_CONNECTED_PROFILE_TIMER_RUNNING,
                        "updateCswmA1Status");
                if (cloudSettingDetails == null) {
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SERVICE_PERSONAL_ACCOUNT_CLOUD_SETTING_DATA_NULL, "updateCswmA1Status");
                    mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                    return;
                }
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_CONNECTED_PROFILE_AUTO_ON_COMFORT_STATUS,
                        "isTimerRunning:" + mPersonalAccountCloudDataManager.isCloudSettingTimerRunning()
                        + "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                                + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue:"
                                + previousSettingsValue + "autoOnDriverComfortStatus"
                                + autoOnDriverComfortStatus);

                if (cloudSettingDetails.getResponseKind()
                        == VsmServiceConstants.VsmCpuComKindConstants.CSWM_A1_STATUS
                        && (cloudSettingDetails.getSettingsDataPosition()
                        == 0 || cloudSettingDetails.getSettingsDataPosition() == 1)
                        && previousSettingsValue != autoOnDriverComfortStatus) {
                    cloudSettingDetails.setReponseStatus(true);
                    mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                    mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                }
            } else {
                mLoggerInstance.info(VehicleServiceLogId
                        .VEHICLE_SRV_AUTO_ON_COMFORT_CLOUD_SETTING_TIMER_NOT_RUNNING);
            }
            TraceLog.log(Log.INFO, TAG,
                    "VEHICLE_SERVICE_AUTO_ON_DRIVER_COMFORT :" + autoOnComfortMenu);
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_AUTO_ON_DRIVER_COMFORT,
                    autoOnDriverComfortStatus);
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT,
                    autoOnDriverComfortStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @param data Byte[] of data
     * @brief This method will update Tilt Mirror Reverse Status.
     */
    private void updateDcmDMsgStatus(byte[] data) {
        TraceLog.entryLog();
        if (data.length > VsmServiceConstants.INITIAL_VALUE
            && data[VsmServiceConstants.INITIAL_VALUE] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                data[VsmServiceConstants.INITIAL_VALUE]);
            if (!mTiltSideMirrorsInReverse.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE));
        }

        if (data.length > VsmServiceConstants.INITIAL_VALUE_ONE
            && data[VsmServiceConstants.INITIAL_VALUE_ONE] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.MIRRORS,
                VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                data[VsmServiceConstants.INITIAL_VALUE_ONE]);
            if (!mAutoFoldSideMirror.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .MIRROR_AUTO_FOLD));
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the MSM_A1 status
     */
    private void updateMsmA1Status(byte[] data) {
        TraceLog.entryLog();
        if (data.length > VsmServiceConstants.INITIAL_VALUE
            && data[VsmServiceConstants.INITIAL_VALUE] != sPropertyValueMap.get(
            VsmServiceInterfaceConstants.Kind.EASY_EXIT_D)) {

            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SEATS_COMFORT,
                VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                data[VsmServiceConstants.INITIAL_VALUE]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.EASY_EXIT_D));
        }

        if (data[VsmServiceConstants.INITIAL_VALUE_ONE] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > VsmServiceConstants.INITIAL_VALUE_ONE
            && data[VsmServiceConstants.INITIAL_VALUE_ONE]
            != sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE)) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                data[VsmServiceConstants.INITIAL_VALUE_ONE]);
            if (!mRkeMemoryLinkEnableTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.RKE_MEMORY_LINK_ENABLE));
        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the PSSM_A1 status
     */
    private void updatePowerSideStepStatus(byte[] data) {
        TraceLog.entryLog();
        if (data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 0) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP, data[0]);
            if (!mPowerSideStep.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                    mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP));
        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_C_I2 status
     */
    private void updateGwcI2Status(byte[] data) {
        TraceLog.entryLog();

        if (data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 0) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.LIGHTS,
                VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS, data[0]);
            if (!mAdaptiveFrontLightsDelayTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .LIGHT_ADAPTIVE_FRONT_LIGHTS));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .LIGHT_ADAPTIVE_FRONT_LIGHTS));
        }

        if (data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 1) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE, data[1]);
            if (!mAeroModeDelayTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_AERO_MODE));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_AERO_MODE));
        }

        if (data.length > 3 && data[3] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                (int) data[3]);
            if (!mHillStartAssistTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                    sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_HILL_START_ASSIST));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_HILL_START_ASSIST,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .SAFETY_HILL_START_ASSIST));
        }

        if (data.length > 4 && data[4] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                data[4]);
            if (!mTireJackModeDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_TIRE_JACK_MODE));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_TIRE_JACK_MODE));
        }

        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_C_I3_STATUS
     */
    private void updateGwcI3Status(byte[] data) {
        TraceLog.entryLog();
        if (data.length > VsmServiceConstants.GwcI3DataPosition.SUSP_DISP_MESSAGE
            && data[VsmServiceConstants.GwcI3DataPosition.SUSP_DISP_MESSAGE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                data[VsmServiceConstants.GwcI3DataPosition.SUSP_DISP_MESSAGE]);
            if (!mDisplaySuspensionMessagesDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_DISPLAY_SUSPENSION_MESSAGES));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_DISPLAY_SUSPENSION_MESSAGES));
        }
        if (data.length > VsmServiceConstants.GwcI3DataPosition.TRAILER_BRAKE_TYPE) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                data[VsmServiceConstants.GwcI3DataPosition.TRAILER_BRAKE_TYPE]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_BRAKING));
            Util.saveTrailerBrakingCurrentValueToSharedPreference(mContext, VehicleServiceConstants.CURRENT_BRAKE_TYPE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_BRAKING));
        }

        if (data.length > VsmServiceConstants.GwcI3DataPosition.TRAILER_SELECTED
            && data[VsmServiceConstants.GwcI3DataPosition.TRAILER_SELECTED]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                data[VsmServiceConstants.GwcI3DataPosition.TRAILER_SELECTED]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER));
            notifySelectedTrailerValue();
            Util.saveTrailerCurrentValueToSharedPreference(mContext, VehicleServiceConstants.CURRENT_TRAILER,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER));
        }

        if (data.length > VsmServiceConstants.GwcI3DataPosition.TRAILER_STYLE
            && data[VsmServiceConstants.GwcI3DataPosition.TRAILER_STYLE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                data[VsmServiceConstants.GwcI3DataPosition.TRAILER_STYLE]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));

            notifySelectedTrailerValue();
            Util.saveTrailerNameValueToSharedPreference(mContext, VehicleServiceConstants.TRAILER_NAME,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
        }

        if (data.length > VsmServiceConstants.GwcI3DataPosition.TRANSPORT_MODE
            && data[VsmServiceConstants.GwcI3DataPosition.TRANSPORT_MODE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                data[VsmServiceConstants.GwcI3DataPosition.TRANSPORT_MODE]);
            if (!mTransportModeDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_TRANSPORT_MODE));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_TRANSPORT_MODE));
        }

        if (data.length > VsmServiceConstants.GwcI3DataPosition.WHEEL_ALIGNMENT_MODE
            && data[VsmServiceConstants.GwcI3DataPosition.WHEEL_ALIGNMENT_MODE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SUSPENSION,
                VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                data[VsmServiceConstants.GwcI3DataPosition.WHEEL_ALIGNMENT_MODE]);
            if (!mWheelAlignmentModeDelayTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SUSPENSION_WHEEL_ALIGNMENT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .SUSPENSION_WHEEL_ALIGNMENT));
        }

        if (data.length > VsmServiceConstants.GwcI3DataPosition.CONGIG_STS
            && data[VsmServiceConstants.GwcI3DataPosition.CONGIG_STS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
                mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    data[VsmServiceConstants.GwcI3DataPosition.CONGIG_STS]);
                if (!mLdwSensibilityTimer.isRunning()) {
                    notifyStatus(
                        VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_WARNING));
            }
        }


        if (data.length > VsmServiceConstants.GwcI3DataPosition.PRNDL_DISP
            && data[VsmServiceConstants.GwcI3DataPosition.PRNDL_DISP]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                data[VsmServiceConstants.GwcI3DataPosition.PRNDL_DISP]);
            if (!mPrndalDisp.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.PRNDL_DISP,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .PRNDL_DISP));
                sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PRNDL_DISP,
                    (int) data[VsmServiceConstants.GwcI3DataPosition.PRNDL_DISP]);
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.PRNDL_DISP,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .PRNDL_DISP));
        }

        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_C_I7 status
     */
    private void updateGwcI7Status(byte[] data) {
        TraceLog.entryLog();
        int teenKeyPresent = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && teenKeyPresent != VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FCW_BRK_ON, (int) data[0]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING, data[0]);
            if (!mFsfcwPlusSettings.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_WARNING));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING));

        } else {
            TraceLog.log(Log.WARN, "Key_sense", "Teen_Key_prsnt-FORWARD_COLLISION_WARNING:" + teenKeyPresent);
        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the TpmA6 status
     */
    private void updateTpmA6Status(byte[] data) {
        TraceLog.entryLog();
        //Number_of_Trl_Axles_TTPM
        if (data.length > VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_AXLES
                    && (data[VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_AXLES] == 1
                    || data[VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_AXLES] == 2
                    || data[VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_AXLES] == 3)) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_AXLES]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.NUMBER_OF_AXLES,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_AXLES]);
        }

        //Number_of_Trl_Tires_TTPM
        if (data.length > VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_TIRES) {
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                    VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES,
                    data[VsmServiceConstants.TpmA6DataPosition.NUMBER_OF_TIRES]);
            if (mUtil.getPropertyValueMap() != null) {
                Integer settingValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                        .Kind.NUMBER_OF_TIRES);
                if (settingValue != null) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.NUMBER_OF_TIRES,
                            settingValue);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "NUMBER_OF_TIRES - settingValue null");
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                        "NUMBER_OF_TIRES - PropertyValueMap null");
            }
        }
        //TPMSensor_Programmed
        if (data.length > VsmServiceConstants.TpmA6DataPosition.TPM_SENSOR_PROGRAMMED) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TPM_SENSOR_PROGRAMMED]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PROGRAM_SINGLE_TPM,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TPM_SENSOR_PROGRAMMED]);
        }

        //TPM_Programming_Complete
        if (data.length > VsmServiceConstants.TpmA6DataPosition.TPM_PROGRAM_COMPLETED) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TPM_PROGRAM_COMPLETED]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING,
                        VehicleServiceConstants.INITIAL_VALUE);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_COMPLETE,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TPM_PROGRAM_COMPLETED]);
        }

        //TPM_Prog_Not_Complete
        if (data.length > VsmServiceConstants.TpmA6DataPosition.TPM_PROGRAM_NOT_COMPLETED) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_NOT_COMPLETE,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TPM_PROGRAM_NOT_COMPLETED]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.START_TPM_PROGRAMMING,
                        VehicleServiceConstants.INITIAL_VALUE);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TPM_PROGRAM_NOT_COMPLETE,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TPM_PROGRAM_NOT_COMPLETED]);
        }

        //TPMTrailer_Number
        if (data.length > VsmServiceConstants.TpmA6DataPosition.TRAILER_NUMBER) {
            mUtil.getVehicleServicePropertyConstant(
                        VsmServiceInterfaceConstants.Kind.TRAILER_MAIN_SETTING,
                        VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                        data[VsmServiceConstants.TpmA6DataPosition.TRAILER_NUMBER]);
            if (mUtil.getPropertyValueMap() != null) {
                Integer settingValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .TRAILER_SETTING_TRAILER_TYRE_PRESSURE);
                if (settingValue != null) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_TYRE_PRESSURE,
                                settingValue);

                    insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                                .TRAILER_SETTING_TRAILER_TYRE_PRESSURE, settingValue);
                } else {
                    TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                                "TRAILER_NUMBER - settingValue null");
                }
            } else {
                TraceLog.log(Log.INFO, VehicleServiceConstants.TAG,
                            "TRAILER_NUMBER - propertyValueMap null");
            }
        }

        //Trailer_Configured
        if (data.length > VsmServiceConstants.TpmA6DataPosition.TRAILER_CONFIGURED) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TRAILER_CONFIGURED]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_CONFIGURED,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TRAILER_CONFIGURED]);
        }

        //Trailer_Not_Configured
        if (data.length > VsmServiceConstants.TpmA6DataPosition.TRAILER_NOT_CONFIGURED) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TRAILER_NOT_CONFIGURED]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TYRE_PRESSURE_NOT_CONFIGURED,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TRAILER_NOT_CONFIGURED]);
            //$Trailer_Not_Configured$ = TRUE (0x1) message from the TTPM module,
            // HU shall reset the $Clear_Trailer_TPM_Settings$ message back to the default value of (0x0)
            if (mClearTpmSignalAcknowledgementTimer.isRunning()) {
                sendRadioA4Request(VsmServiceInterfaceConstants.Kind.CLEAR_TRLR_TPM_SETTINGS,
                            VehicleServiceConstants.INITIAL_VALUE);
            }
        }

        //TrlTPMSetPress_TTPM
        if (data.length > VsmServiceConstants.TpmA6DataPosition.TRAILER_TYRE_SET_PRESS_LSM) {
            byte[] tirePressure = new byte[]{
                        data[VsmServiceConstants.TpmA6DataPosition.TRAILER_TYRE_SET_PRESS_BSM],
                        data[VsmServiceConstants.TpmA6DataPosition.TRAILER_TYRE_SET_PRESS_LSM]};
            int tirePressureValue = getInt(tirePressure);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS_BSM,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TRAILER_TYRE_SET_PRESS_BSM]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS_LSM,
                        (int) data[VsmServiceConstants.TpmA6DataPosition.TRAILER_TYRE_SET_PRESS_LSM]);
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS, tirePressureValue);
            notifyStatus(VsmServiceInterfaceConstants.Kind.SET_TRLR_TPM_PRESS, tirePressureValue);
        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the RFHUB_A2 status
     */
    private void updateRfhubA2Status(byte[] data) {
        TraceLog.entryLog();
        if (data.length > VsmServiceConstants.INITIAL_VALUE
            && data[VsmServiceConstants.INITIAL_VALUE] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY, data[INITIAL_VALUE]);
            if (!mPassiveEntryTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_PASSIVE_ENTRY));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_PASSIVE_ENTRY));
        }

        if (data.length > 1 && data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                (int) data[1]);
            if (!mTireFillAlertTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                    sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .TIRE_FILL_ALERT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT,
                sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .TIRE_FILL_ALERT));
        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_C_I_13 status
     */
    private void updateGwCI13Status(byte[] data) {
        TraceLog.entryLog();
        if (mUtil.getVehicleModel() != VsmServiceInterfaceConstants.VehicleModel.RU) {
            if (data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 0) {

                mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH, data[0]);
                if (!mLdwIntensityTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_STRENGTH));
                }

                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_STRENGTH));
            }

            if (data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 1) {

                mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING, data[1]);
                if (!mLdwSensibilityTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_WARNING));
                }

                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_WARNING));
            }
        }

        TraceLog.exitLog();
    }

    private void updateGwcI9Status(byte[] data) {
        TraceLog.entryLog();
        if (mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
            if (data[VsmServiceConstants.GwcI9DataPosition.TORQUE_INTENSITY]
                != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
                && data.length > VsmServiceConstants.GwcI9DataPosition.TORQUE_INTENSITY) {
                mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                    data[VsmServiceConstants.GwcI9DataPosition.TORQUE_INTENSITY]);
                if (!mLdwIntensityTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .SAFETY_LANE_SENSE_STRENGTH));
                }

                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_STRENGTH,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .SAFETY_LANE_SENSE_STRENGTH));

            }

        }
        if (data.length > 1 && data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE, data[1]);
            if (!mKeysenseFuelPopupValue.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE));
        }

        if (data.length > 2 && data[2] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT, data[2]);
            if (!mKeysenseFuelEarlyAlertValue.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_EARLIER_LOW_FUEL_ALERT));
            }

            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_EARLIER_LOW_FUEL_ALERT));
        }

        TraceLog.exitLog();

    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the PLG_A1 status
     */
    private void updatePlgA1Status(byte[] data) {
        TraceLog.entryLog();

        if (data.length > VsmServiceConstants.PlgA1DataPosition.HANDS_FREE_PLG_ENB
            && data[VsmServiceConstants.PlgA1DataPosition.HANDS_FREE_PLG_ENB]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                data[VsmServiceConstants.PlgA1DataPosition.HANDS_FREE_PLG_ENB]);

            notifyStatus(
                VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_HANDS_FREE_POWER_LIFT_GATE));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_HANDS_FREE_POWER_LIFT_GATE));

        }

        if (data.length > VsmServiceConstants.PlgA1DataPosition.CSO_PLG_CHIME_ENB_DSB_STATE
            && data[VsmServiceConstants.PlgA1DataPosition.CSO_PLG_CHIME_ENB_DSB_STATE]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DOORS_AND_LOCK,
                VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                data[VsmServiceConstants.PlgA1DataPosition.CSO_PLG_CHIME_ENB_DSB_STATE]);
            if (!mPowerLiftgateAlert.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .DOORS_POWER_LIFT_GATE_ALERT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .DOORS_POWER_LIFT_GATE_ALERT));


        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the CBC VTA status
     */
    private void updateCbcVtaStatus(byte[] data) {
        TraceLog.entryLog();
        if (data.length > VsmServiceConstants.CbcVtaPosition.FOA_ON_OFF_STS
            && data[VsmServiceConstants.CbcVtaPosition.FOA_ON_OFF_STS]
            != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                data[VsmServiceConstants.CbcVtaPosition.FOA_ON_OFF_STS]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .REAR_SEAT_ALERT));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .REAR_SEAT_ALERT));

        } else {
            TraceLog.log(Log.WARN, "updateCbcVtaStatus received",
                "data invalid" + data[VsmServiceConstants.CbcVtaPosition.FOA_ON_OFF_STS]);
        }
    }


    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_LIN_C_I2_STATUS status
     */
    private void updateGwLinCI2Status(byte[] data) {
        TraceLog.entryLog();
        if (!mPersonalAccountCloudDataManager.isCloudSettingTimerRunning()) {
            if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION, data[0]);
                if (!mFuelConsumptionTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                    .UNITS_FUEL_CONSUMPTION));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION));
            }

            if (data.length > 1 && data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE, data[1]);
                if (!mDistanceTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE));

            }

            if (data.length > 2 && data[2] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.HP_UNITS, data[2]);
                if (!mPowerTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.HP_UNITS));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.HP_UNITS));

            }
            if (data.length > 3 && data[3] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data[3] <= 1) {

                mUtil.getVehicleServicePropertyConstant(
                        VsmServiceInterfaceConstants.Kind.UNITS, VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                        data[3]);
                if (!mSpeedUnitTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_SPEED));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                .UNITS_SPEED));
            }
            if (data.length > 4 && data[4] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE, data[4]);
                if (!mTemperatureTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE));
            }

            if (data.length > 5 && data[5] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.TORQUE_UNIT, data[5]);
                if (!mTorqueTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT));
            }

            if (data.length > 6 && data[6] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data[6] <= 2) {
                mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE, data[6]);
                if (!mTyrePressureUnitTimer.isRunning()) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
                }
                insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE));
            } else {
                TraceLog.log(Log.WARN, "updateGwLinCI2Status", "UNITS_PRESSURE " + data[6]);

            }
        } else {
            //do while loop added to avoid multiple return statements as it is against checkstyle rules.
            do {
                mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SRV_CONNECTED_PROFILE_TIMER_RUNNING,
                    "updateGwLinCI2Status");
                int previousSettingsValue;
                CloudSettingItemData cloudSettingDetails = mPersonalAccountCloudDataManager.getCloudSettingDetails();
                if (cloudSettingDetails == null) {
                    mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                    mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_PERSONAL_ACCOUNT_CLOUD_SETTING_DATA_NULL);
                    break;
                }
                if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

                    previousSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_FUEL_CONSUMPTION);
                    mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION, data[0]);
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_UNITS_FUEL_CONSUMPTION_STATUS,
                        "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                            + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue"
                            + previousSettingsValue + " SettingValue"
                            + mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                .UNITS_FUEL_CONSUMPTION)
                            + " CloudSettingTimerStatus"
                            + mPersonalAccountCloudDataManager.isCloudSettingTimerRunning());

                    if (cloudSettingDetails.getResponseKind() == VsmServiceConstants
                        .VsmCpuComKindConstants.GW_LIN_C_I2_STATUS
                        && cloudSettingDetails.getSettingsDataPosition() == 0
                        && previousSettingsValue != mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind
                            .UNITS_FUEL_CONSUMPTION)
                        && mPersonalAccountCloudDataManager.isCloudSettingTimerRunning()) {
                        cloudSettingDetails.setReponseStatus(true);
                        mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                        mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                            mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind
                                    .UNITS_FUEL_CONSUMPTION));
                        break;
                    }
                }

                if (data.length > 1 && data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    previousSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_DISTANCE);
                    mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE, data[1]);
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_UNITS_DISTANCE_STATUS,
                        "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                            + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue:"
                            + previousSettingsValue + " SettingValue" + mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                .UNITS_DISTANCE)
                            + " CloudSettingTimerStatus"
                            + mPersonalAccountCloudDataManager.isCloudSettingTimerRunning());
                    if (cloudSettingDetails.getResponseKind() == VsmServiceConstants
                        .VsmCpuComKindConstants.GW_LIN_C_I2_STATUS && cloudSettingDetails
                        .getSettingsDataPosition() == 1
                        && previousSettingsValue != mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE)
                        && mPersonalAccountCloudDataManager.isCloudSettingTimerRunning()) {
                        cloudSettingDetails.setReponseStatus(true);
                        mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                        mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                            mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind
                                    .UNITS_DISTANCE));
                        break;
                    }
                }

                if (data.length > 2 && data[2] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    previousSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .HP_UNITS);
                    mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.HP_UNITS, data[2]);
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_HP_UNITS_STATUS,
                        "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                            + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue:"
                            + previousSettingsValue + " SettingValue"
                            + mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                .HP_UNITS)
                            + " CloudSettingTimerStatus"
                            + mPersonalAccountCloudDataManager.isCloudSettingTimerRunning());
                    if ((cloudSettingDetails.getResponseKind() == VsmServiceConstants
                        .VsmCpuComKindConstants.GW_LIN_C_I2_STATUS && cloudSettingDetails
                        .getSettingsDataPosition() == 2
                        && previousSettingsValue != mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind
                            .HP_UNITS)
                        && mPersonalAccountCloudDataManager.isCloudSettingTimerRunning())
                    ) {
                        cloudSettingDetails.setReponseStatus(true);
                        mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                        mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.HP_UNITS,
                            mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind
                                    .HP_UNITS));
                        break;
                    }
                }
                if (data.length > 3 && data[3] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data[3] <= 1) {
                    previousSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_SPEED);
                    mUtil.getVehicleServicePropertyConstant(
                        VsmServiceInterfaceConstants.Kind.UNITS, VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                        data[3]);
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_UNITS_SPEED_STATUS,
                        "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                            + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue:"
                            + previousSettingsValue + " SettingValue"
                            + mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                .UNITS_SPEED)
                            + " CloudSettingTimerStatus"
                            + mPersonalAccountCloudDataManager.isCloudSettingTimerRunning());
                    if ((cloudSettingDetails.getResponseKind() == VsmServiceConstants
                        .VsmCpuComKindConstants.GW_LIN_C_I2_STATUS && cloudSettingDetails
                        .getSettingsDataPosition() == 3
                        && previousSettingsValue != mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind
                            .UNITS_SPEED) && mPersonalAccountCloudDataManager
                        .isCloudSettingTimerRunning())
                    ) {
                        cloudSettingDetails.setReponseStatus(true);
                        mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                        mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_SPEED,
                            mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind
                                    .UNITS_SPEED));
                        break;

                    }
                }
                if (data.length > 4 && data[4] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    previousSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_TEMPERATURE);
                    mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE, data[4]);
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_UNITS_TEMPERATURE_STATUS,
                        "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                            + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue:"
                            + previousSettingsValue + " SettingValue"
                            + mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                .UNITS_TEMPERATURE)
                            + " CloudSettingTimerStatus"
                            + mPersonalAccountCloudDataManager.isCloudSettingTimerRunning());
                    if ((cloudSettingDetails.getResponseKind() == VsmServiceConstants
                        .VsmCpuComKindConstants.GW_LIN_C_I2_STATUS && cloudSettingDetails
                        .getSettingsDataPosition() == 4 && previousSettingsValue
                        != mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_TEMPERATURE)
                        && mPersonalAccountCloudDataManager
                        .isCloudSettingTimerRunning())
                    ) {
                        cloudSettingDetails.setReponseStatus(true);
                        mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                        mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                            mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind
                                    .UNITS_TEMPERATURE));
                        break;
                    }
                }

                if (data.length > 5 && data[5] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
                    previousSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .TORQUE_UNIT);
                    mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.TORQUE_UNIT, data[5]);
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_TORQUE_UNIT_STATUS,
                        "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                            + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue:"
                            + previousSettingsValue + " SettingValue"
                            + mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind
                                .TORQUE_UNIT)
                            + " CloudSettingTimerStatus" + mPersonalAccountCloudDataManager
                            .isCloudSettingTimerRunning());
                    if (cloudSettingDetails.getResponseKind() == VsmServiceConstants
                        .VsmCpuComKindConstants.GW_LIN_C_I2_STATUS && cloudSettingDetails
                        .getSettingsDataPosition() == 5
                        && previousSettingsValue != mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind
                            .TORQUE_UNIT) && mPersonalAccountCloudDataManager
                        .isCloudSettingTimerRunning()
                    ) {
                        cloudSettingDetails.setReponseStatus(true);
                        mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                        mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.TORQUE_UNIT,
                            mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind
                                    .TORQUE_UNIT));
                        break;
                    }
                }

                if (data.length > 6 && data[6] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data[6] <= 2) {
                    previousSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNITS_PRESSURE);
                    mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.UNITS,
                        VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE, data[6]);
                    mLoggerInstance.info(VehicleServiceLogId
                            .VEHICLE_SRV_CONNECTED_PROFILE_UNITS_PRESSURE_STATUS,
                        "responseKind" + cloudSettingDetails.getResponseKind() + "dataPosition"
                            + cloudSettingDetails.getSettingsDataPosition() + "previousSettingsValue:"
                            + previousSettingsValue + " SettingValue"
                            + mUtil.getPropertyValueMap()
                            .get(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE)
                            + " CloudSettingTimerStatus"
                            + mPersonalAccountCloudDataManager.isCloudSettingTimerRunning());
                    if (cloudSettingDetails.getResponseKind() == VsmServiceConstants
                        .VsmCpuComKindConstants.GW_LIN_C_I2_STATUS && cloudSettingDetails
                        .getSettingsDataPosition() == 6
                        && previousSettingsValue != mUtil.getPropertyValueMap()
                        .get(VsmServiceInterfaceConstants.Kind
                            .UNITS_PRESSURE)
                        && mPersonalAccountCloudDataManager.isCloudSettingTimerRunning()) {
                        cloudSettingDetails.setReponseStatus(true);
                        mPersonalAccountCloudDataManager.addResponseReceivedCloudSettingDetails(cloudSettingDetails);
                        mPersonalAccountCloudDataManager.stopCloudSettingTimer();
                        insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNITS_PRESSURE,
                            mUtil.getPropertyValueMap()
                                .get(VsmServiceInterfaceConstants.Kind
                                    .UNITS_PRESSURE));
                        break;
                    }
                }
            } while (false);

        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_LIN_C_I3_STATUS status
     */
    private void updateGwLinCI3Status(byte[] data) {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, "HDCC", "BRAKES_AUTO_PARK_BRAKE " + data[0]);
        if (data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 0
            && data[0] != mSettingData.getAutoParkBrake()) {
            mSettingData.setAutoParkBrake(data[0]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.BRAKES, VsmServiceInterfaceConstants
                    .Kind.BRAKES_AUTO_PARK_BRAKE, data[0]);
            if (!mAutoParkBrakeTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .BRAKES_AUTO_PARK_BRAKE));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .BRAKES_AUTO_PARK_BRAKE));
        }

        TraceLog.log(TAG, " Epb mode CAN received value : " + data[1]);
        TraceLog.log(TAG, " Epb - getEpbModeStatus : " + mSetting2Data.getEpbModeStatus());
        if (data[1] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 1
            && data[1] != mSetting2Data.getEpbModeStatus()) {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_VALUE, data[1]);
            if (data[1] != VsmServiceInterfaceConstants.EpbMaintenanceMode.ON
                && mEpbMaintenanceModeTimer.isRunning()) {
                mEpbMaintenanceModeTimer.stop();
            }
            mSetting2Data.setEpbModeStatus(data[1]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.BRAKES,
                VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS, data[1]);
            handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_STATUS,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .EPB_MAINTENANCE_MODE_STATUS));

        }
        int teenKeyPresent = sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);
        if (data.length > 2 && data[2] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data[2] != mSettingPNetData.getFsFcwPlusActivationMode() && teenKeyPresent
            != VehicleServiceConstants.DEFAULT_SETTING_VALUE_TRUE) {

            mSettingPNetData.setFsFcwPlusActivationMode(data[2]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_SENSITIVITY, data[2]);
            if (!mFsfcwPlusActivation.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
                notifyStatus(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_SENSITIVITY, mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_SENSITIVITY));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY,
                mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind
                        .AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY));
        } else {
            TraceLog.log(Log.WARN, "Key_sense",
                "Teen Key:AUTOMATIC_EMERGENCY_BRAKING_FORWORD_COLLISION_SENSITIVITY-" + teenKeyPresent);
        }

        if (data[3] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF && data.length > 3) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FCW_STATE, (int) data[3]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING, data[3]);
            if (!mFsfcwPlusSettings.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .FORWARD_COLLISION_WARNING));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .FORWARD_COLLISION_WARNING));

        }

        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_EPB_FDBK_VALUE, mSetting2Data.getEpbModeFdbkStatus());
        TraceLog.log(TAG, " Epb Fdbk saved value : " + mSetting2Data.getEpbModeFdbkStatus());
        TraceLog.log(TAG, " Epb mode CAN text display : " + data[4]);
        if (data[4] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF
            && data.length > 4 && data[4] != mSetting2Data.getEpbModeFdbkStatus()) {
            if (data[4] > VsmServiceInterfaceConstants
                .EpbMaintenanceFeedbackModePNet.EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL
                && mEpbMaintenanceModeTimer.isRunning()) {
                mEpbMaintenanceModeTimer.stop();
            }
            mSetting2Data.setEpbModeFdbkStatus(data[4]);
            handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
                mSetting2Data.getEpbModeFdbkStatus());

        }

        TraceLog.log("VsmFormatter", "KEySenseForwardCollisionSensitivity Data:" + data[5]);
        if (data.length > 5 && data[5] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                (int) data[5]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY, data[5]);
            if (!mKeysenseFwdCSensitivitySettings.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_FORWARD_COLLISION_SENSITIVITY));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_FORWARD_COLLISION_SENSITIVITY,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_FORWARD_COLLISION_SENSITIVITY));

        }
        TraceLog.log("VsmFormatter", "KEySenseForwardCollisionWarning Data:" + data[6]);
        if (data.length > 6 && data[6] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {
            sPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                (int) data[6]);
            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING, data[6]);
            if (!mKeysenseFwdCWarningSettings.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .KEYSENSE_FORWARD_COLLISION_WARNING));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_FORWARD_COLLISION_WARNING,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_FORWARD_COLLISION_WARNING));

        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_LIN_C_I5 status
     */
    private void updateGwLinCI4Status(byte[] data) {
        TraceLog.entryLog();
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED, data[0]);
            notifyStatus(
                VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED));
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .KEYSENSE_MAXIMUM_VEHICLE_SPEED));
        }
        TraceLog.exitLog();
    }


    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the GW_LIN_C_I5 status
     */
    private void updateGwLinCI5Status(byte[] data) {
        TraceLog.entryLog();
        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT, data[0]);
            if (!mPedEmBrkTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .PED_EM_BREAK_WARN_ACT));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .PED_EM_BREAK_WARN_ACT));
        }
        TraceLog.exitLog();
    }

    /**
     * @param data :Received from CpuComService
     * @brief Method to notify the CBC Vehicle status
     */
    private void updateCbcVehicleStatus(byte[] data) {
        TraceLog.entryLog();

        TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, "UnitSet CbcVehicleStatus : "
            + Arrays.toString(data));

        if (data.length > 0 && data[0] != VehicleServiceConstants.DEFAULT_BYTE_VALUE_FF) {

            mUtil.getVehicleServicePropertyConstant(
                VsmServiceInterfaceConstants.Kind.DISPLAY,
                VsmServiceInterfaceConstants.Kind.UNIT_SET, data[0]);
            if (!mUnitSetTimer.isRunning()) {
                notifyStatus(
                    VsmServiceInterfaceConstants.Kind.UNIT_SET,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                        .UNIT_SET));
            }
            insertDataToProfileDb(VsmServiceInterfaceConstants.Kind.UNIT_SET,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.UNIT_SET));
        }

        TraceLog.exitLog();
    }

    /**
     * @param key :shared preference key
     * @param value :shared preference value
     * @param currentTrailer :current trailer value
     * @brief : This Method is used to store the  current trailer values.
     */
    private void saveTrailerValuesInSharPref(String key, int value, int currentTrailer) {
        if (currentTrailer == VsmServiceConstants.TrailerSettingsCurrentTrailer.T1) {
            mUtil.saveTrailerOneValueToSharedPreference(mContext, key, value);
        } else if (currentTrailer == VsmServiceConstants.TrailerSettingsCurrentTrailer.T2) {
            mUtil.saveTrailerTwoValueToSharedPreference(mContext, key, value);
        }  else if (currentTrailer == VsmServiceConstants.TrailerSettingsCurrentTrailer.T3) {
            mUtil.saveTrailerThreeValueToSharedPreference(mContext, key, value);
        } else if (currentTrailer == VsmServiceConstants.TrailerSettingsCurrentTrailer.T4) {
            mUtil.saveTrailerFourValueToSharedPreference(mContext, key, value);
        } else {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Invalid Trailer : " + currentTrailer);
        }
    }

    /**
     * @brief : This Method is used to notify the  current trailer.
     */
    private void notifySelectedCurrentTrailer() {
        if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T1) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER1,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER_TRAILER1));
        } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T2) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER2,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER_TRAILER2));
        } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T3) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER3,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER_TRAILER3));
        } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T4) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER_TRAILER4,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_CURRENT_TRAILER_TRAILER4));
        } else {
            TraceLog.log(Log.WARN, "VSMFormatter:", "else in  notifySelectedCurrentTrailer");
        }
    }

    /**
     * @brief : This Method is used to notify the selected trailer value.
     */
    private void notifySelectedTrailerValue() {
        if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T1) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_ONE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
            Util.saveTrailerOneValueToSharedPreference(mContext, VehicleServiceConstants.TRAILER_ONE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
        } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T2) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TWO,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
            Util.saveTrailerTwoValueToSharedPreference(mContext, VehicleServiceConstants.TRAILER_TWO,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
        } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T3) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_THREE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
            Util.saveTrailerThreeValueToSharedPreference(mContext, VehicleServiceConstants.TRAILER_THREE,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
        } else if (mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
            .TRAILER_SETTING_CURRENT_TRAILER) == VsmServiceConstants.TrailerSettingsCurrentTrailer
            .T4) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_FOUR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
            Util.saveTrailerFourValueToSharedPreference(mContext, VehicleServiceConstants.TRAILER_FOUR,
                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                    .TRAILER_SETTING_TRAILER_NAME));
        } else {
            mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_NOTIFY_CURRENT_TRAILER,
                    "else in current trailer value");
        }
    }

    /**
     * Method to start respective telematic setting2 timer
     */
    private void startTelematicSetting2Timer(int kind) {
        entryLog();
        switch (kind) {
            case IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
                mAutoUnlockDoorExitTimer.start();
                break;
            case IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                mFlashLightWLockTimer.start();
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                mLightsHeadlightOffDelayTimer.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                mLdwIntensityTimer.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                mLdwSensibilityTimer.start();
                break;
            case IpcManagerConstants.Kind.UNITS_PRESSURE:
                mTyrePressureUnitTimer.start();
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING:
                mFsfcwPlusSettings.start();
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                mFsfcwPlusActivation.start();
                break;
            case IpcManagerConstants.Kind.AUTO_ON_COMFORT:
                mRemStNrmlStEnbl.start();
                break;
            case IpcManagerConstants.Kind.TSR_ENABLE:
                mTsrEnable.start();
                break;
            case IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION:
                mEvConsumptionUnit.start();
                break;
            case IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE:
                mEpcMaintenanceMode.start();
                break;
            case IpcManagerConstants.Kind.POWER_LEVEL:
                mPowerLevel.start();
                break;
            case IpcManagerConstants.Kind.MIRROR_AUTO_FOLD:
                mAutoFold.start();
                break;
            case IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY:
                mBacupCamDealyTimer.start();
                break;
            case IpcManagerConstants.Kind.E_SAVE:
                mEsaveTimer.start();
                break;
            case IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT:
                mPedEmBrkTimer.start();
                break;
            case IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE:
                mRkeMemoryLinkEnableTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
                mTrailerLengthBsa.start();
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                mRainSensorSensibility.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST:
                mTrafficSignAssistTimer.start();
                break;
            default:
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, INVALID_TELEMATIC_KIND
                    + kind);
                break;
        }
        exitLog();
    }


    /**
     * Method to start respective telematic setting3 timer
     */
    private void startTelematicSetting3Timer(int kind) {
        entryLog();
        switch (kind) {
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK:
                mSoundHornLockUnlockTimer.start();
                break;
            case IpcManagerConstants.Kind.UNITS_SPEED:
                mSpeedUnitTimer.start();
                break;
            case IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT:
                mDrowsyDriverAlertTimer.start();
                break;
            case IpcManagerConstants.Kind.BRAKES_HOLD_N_GO:
                mAutoHoldTimer.start();
                break;
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT:
                mActLaneMgtTimer.start();
                break;
            case IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH:
                mActLaneMgtStrengthTimer.start();
                break;
            case IpcManagerConstants.Kind.HWA_WHL_VIB:
                mHwaWhlVibTimer.start();
                break;
            case IpcManagerConstants.Kind.SVC_DELAY:
                mSvcDelayTimer.start();
                break;
            case IpcManagerConstants.Kind.SVC_GUIDELINES:
                mSvcGuidelinesTimer.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION:
                mTrafficSignInfoTimer.start();
                break;
            default:
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, INVALID_TELEMATIC_KIND
                    + kind);
                break;


        }
        exitLog();
    }

    /**
     * Method to start respective telematic setting3 timer
     */
    private void startTelematicSetting4Timer(int kind) {
        entryLog();
        switch (kind) {
            case IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING:
                mTrafficWarn.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER:
                mSignCaptureMode.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION:
                mNewSpeedZone.start();
                break;
            case IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE:
                mEchargeSocRange.start();
                break;
            case IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL:
                mGreetingLightLevel.start();
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                mHeadlampOnWithWipers.start();
                break;
            default:
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, INVALID_TELEMATIC_KIND
                    + kind);
                break;


        }
        exitLog();
    }

    /**
     * Method to start respective cfg request setting timer
     */
    private void startCfgRequestSettingTimer(int kind) {
        entryLog();
        switch (kind) {
            case IpcManagerConstants.Kind.UNITS_SPEED:
                mSpeedUnitTimer.start();
                break;
            case IpcManagerConstants.Kind.UNITS_PRESSURE:
                mTyrePressureUnitTimer.start();
                break;
            case IpcManagerConstants.Kind.UNITS_DISTANCE:
                mDistanceTimer.start();
                break;
            case IpcManagerConstants.Kind.UNITS_TEMPERATURE:
                mTemperatureTimer.start();
                break;
            case IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION:
                mFuelConsumptionTimer.start();
                break;
            case IpcManagerConstants.Kind.HP_UNITS:
                mPowerTimer.start();
                break;
            case IpcManagerConstants.Kind.TORQUE_UNIT:
                mTorqueTimer.start();
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING:
                mFsfcwPlusSettings.start();
                break;
            case IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY:
                mFsfcwPlusActivation.start();
                break;
            case VsmServiceInterfaceConstants.Kind.PED_EM_BREAK_WARN_ACT:
                mPedEmBrkTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.UNIT_SET:
                mUnitSetTimer.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING:
                mLdwSensibilityTimer.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH:
                mLdwIntensityTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT:
                mTrailerLengthBsa.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT:
                mBlindSpotAlert.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_POWER_SIDE_STEP:
                mPowerSideStep.start();
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE:
                mTiltSideMirrorsInReverse.start();
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_AUTO_FOLD:
                mAutoFoldSideMirror.start();
                break;
            case VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR:
                mRainSensorSensibility.start();
                break;
            case VsmServiceInterfaceConstants.Kind.AUTO_ON_DRIVER_COMFORT:
                mRemStNrmlStEnbl.start();
                break;
            case VsmServiceInterfaceConstants.Kind.THIRD_ROW_POWER_LKT:
                mThirdRowPowerLock.start();
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY:
                mHeadlightsOffDelayTimer.start();
                break;
            case IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH:
                mHeadlightIlluminationOnApproachDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS:
                mHeadlightsWithWipersDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS:
                mAutoDimHighBeamsDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_ADAPTIVE_FRONT_LIGHTS:
                mAdaptiveFrontLightsDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS:
                mDaytimeRunningLightsDelayTimer.start();
                break;
            case IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK:
                mFlashLightWLockTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_REAR_GUIDANCE_CARGO_LIGHTS:
                mRearCargoDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_SIGNATURE_LIGHTING:
                mSignatureLightningDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SAFETY_PADDLE_SHIFTERS:
                mPaddleShiftDelayTimer.start();
                break;
            case IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT:
                mAutoUnlockDoorExitTimer.start();
                break;
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START:
                mSoundHornWithRemoteStartTimer.start();
                break;
            case IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS:
                mAutoDoorLocksTimer.start();
                break;
            case IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK:
                mSoundHornWithLockTimer.start();
                break;
            case IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK:
                mRemoteDoorUnlockTimer.start();
                break;
            case IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE:
                mRkeMemoryLinkEnableTimer.start();
                break;
            case IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY:
                mPassiveEntryTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_SLIDING_DOOR:
                mHandsFreeSlidingDoor.start();
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_SLIDING_DOOR_ALERT:
                mSlidingDoorAlert.start();
                break;
            case IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE:
                mAutoParkBrakeTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_CURRENT_TRAILER:
                mTrailerCurrent.start();
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_TRAILER_NAME:
                mTrailerName.start();
                break;
            case VsmServiceInterfaceConstants.Kind.TRAILER_SETTING_BRAKING:
                mTrailerBraking.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_SOUND_HORN_WITH_LOWER:
                mSoundHornWithLowerDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_FLASH_LIGHTS_WITH_LOWER:
                mFlashLightsWithLowerDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES:
                mDisplaySuspensionMessagesDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_AERO_MODE:
                mAeroModeDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TIRE_JACK_MODE:
                mTireJackModeDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_TRANSPORT_MODE:
                mTransportModeDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.SUSPENSION_WHEEL_ALIGNMENT:
                mWheelAlignmentModeDelayTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.PRNDL_DISP:
                mPrndalDisp.start();
                break;
            case IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST:
                mHillStartAssistTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.TIRE_FILL_ALERT:
                mTireFillAlertTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.EASY_EXIT_D:
                mEasyExitSeatTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE:
                mHandsfreeliftgateTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT:
                mPowerLiftgateAlert.start();
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_SENSITIVITY:
                mKeysenseFwdCSensitivitySettings.start();
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_FORWARD_COLLISION_WARNING:
                mKeysenseFwdCWarningSettings.start();
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_BLIND_SPOT_ALERT:
                mKeysenseBlindSpotAlertSettings.start();
                break;
            case VsmServiceInterfaceConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_SLIDING_DOOR:
                mFlashLightWithSlidingDoorTimer.start();
                break;
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY:
                mKeyOffPowerDelay.start();
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_MAXIMUM_VEHICLE_SPEED:
                mKeysenseMaxSpeedLimiterSettings.start();
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_START_UP_FUEL_LEVEL_MESSAGE:
                mKeysenseFuelPopupValue.start();
                break;
            case VsmServiceInterfaceConstants.Kind.KEYSENSE_EARLIER_LOW_FUEL_ALERT:
                mKeysenseFuelEarlyAlertValue.start();
                break;
            case VsmServiceInterfaceConstants.Kind.REAR_SEAT_ALERT:
                mRearSeatAlert.start();
                break;
            default:
                TraceLog.log(Log.WARN, VehicleServiceConstants.TAG, INVALID_CFG_KIND
                    + kind);
                break;

        }
        exitLog();
    }

    private void sendTelematic2Req() {
        entryLog();
        int modelYear = mUtil.getModelYear();
        if (mVehicleCpuComManager.getTelematic2SendReqStatus() && mIsIpcSetting2Received) {
            sendTelematicSetting2Request(VsmServiceInterfaceConstants.Kind.FORWARD_COLLISION_WARNING,
                VehicleServiceConstants.INITIAL_VALUE_THREE);
            if ((sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == (VsmServiceInterfaceConstants.VehicleModel.RENEGADE))
                && (modelYear >= VsmServiceInterfaceConstants.ModelYear.TWENTYTWO)) {
                sendTelematicSetting2Request(VsmServiceInterfaceConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                    VehicleServiceConstants.INITIAL_VALUE_ONE);
            }
            mVehicleCpuComManager.telematic2SendReqSent();
            mIsIpcSetting2Received = false;
        }
        exitLog();
    }

    /**
     * Method to send telematic setting3 request
     */
    private void sendTelematic3Req() {
        entryLog();
        if (mVehicleCpuComManager.getTelematic3SendReqStatus() && mIsIpcSetting3Received) {
            sendTelematicSetting3Request(VsmServiceInterfaceConstants.Kind.DROWSY_DRIVER_ALERT,
                VehicleServiceConstants.INITIAL_VALUE_ONE);
            mVehicleCpuComManager.telematic3SendReqSent();
            mIsIpcSetting3Received = false;
        }
        exitLog();
    }

    /**
     * Method to send telematic setting4 request
     */
    private void sendTelematic4Req() {
        entryLog();
        if (mVehicleCpuComManager.getTelematic4SendReqStatus() && mIsIpcSetting4Received) {
            sendTelematicSetting4Request(VehicleServiceConstants.INITIAL_VALUE_ONE,
                VehicleServiceConstants.INITIAL_VALUE_ONE);
            mVehicleCpuComManager.telematic4SendReqSent();
            mIsIpcSetting4Received = false;
        }
        exitLog();
    }

    /**
     * handle Enable Epbfdbk Status
     */

    public void handleEnableEpbfdbkStatus() {
        int fdbkValue = mSetting2Data.getEpbModeFdbkStatus();
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_HANDLE_ENABLE_EPB_FDBK_CURRENT_VALUE,
            fdbkValue);

        if (mUtil.isPNetArchitecture()) {
            if (fdbkValue >= VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                .EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION
                && fdbkValue <= VsmServiceInterfaceConstants.EpbMaintenanceFeedbackModePNet
                .EPB_SERVICE_MODE_ERR_VEHICLE_PARK_NEUTRAL) {
                handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
                    fdbkValue);
                TraceLog.log(TAG, "EPB FDBK_VALUE between 5 & 8 - Entry Conditions");
            }
        } else {
            if (fdbkValue >= VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                .EPB_SERVICE_MODE_ERR_VEHICLE_IN_MOTION
                && fdbkValue <= VsmServiceInterfaceConstants.EpbMaintenanceFeedbackMode
                .EPB_SERVICE_MODE_ERR_VEHICLE_BRAKE_PRESSED) {
                handleEpbServicePopups(VsmServiceInterfaceConstants.Kind.EPB_MAINTENANCE_MODE_HMI_INDICATION,
                    fdbkValue);
            }
        }

        TraceLog.log(VehicleServiceConstants.TAG, "Epb check fdbk current value"
            + fdbkValue);
        mLoggerInstance.info(VehicleServiceLogId.VEHICLE_SERVICE_HANDLE_ENABLE_EPB_FDBK_CURRENT_VALUE,
            fdbkValue);
    }

    /**
     * @param initialValue : Initial Value
     * @param kind         : kind value
     * @brief Method to play rejection tone
     */
    private void playRejectionTone(int initialValue, int kind) {
        entryLog();
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "playRejectionTone - initialValue : "
            + initialValue + " PropertyMap value : " + mUtil.getPropertyValueMap().get(kind));
        if (initialValue == mUtil.getPropertyValueMap().get(kind)) {
            playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        }
        exitLog();
    }

    /**
     * @param initialValue : Initial Value
     * @param kind         : kind value
     * @brief Method to play rejection tone
     */
    public void onResponseTimeOver(int initialValue, int kind) {
        entryLog();
        mRejectionToneHandler.postDelayed(() -> {
            TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "onResponseTimeOver - initialValue : "
                + initialValue + " PropertyMap value : " + mUtil.getPropertyValueMap().get(kind));
            if (initialValue == mUtil.getPropertyValueMap().get(kind)) {
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            }
        }, VehicleServiceConstants.RESPONSE_TIME);
        exitLog();
    }

    /**
     * @return boolean : camera availability status.
     * @brief Method to get camera tab availability status.
     */
    public boolean getCameraTabFuncAvailability() {
        entryLog();
        exitLog();
        return FeatureSetServiceManager.getInstance().isCameraTabFunctionalityAvailable(
            FeatureSet.FEATURE_CAMERA_CAM_APP.getFeatureId());
    }

    /**
     * @return boolean : camera availability status.
     * @brief Method to get camera tab availability status.
     */
    public int getControlTabAvailability() {
        entryLog();
        exitLog();
        mLoggerInstance.info(VehicleServiceLogId
                .VEHICLE_SERVICE_CONTROL_TAB_AVAILABILITY,
                "getControltabAvailability called");
        return FeatureSetServiceManager.getInstance().isControlTabAvailable();
    }

    /**
     * @brief This method will handle KeySense service mode popups
     */
    public void handleKeySenseServicePopups(int kind) {
        TraceLog.entryLog();
        mLoggerInstance.warn(VehicleServiceLogId
                .VEHICLE_SERVICE_HANDLE_KEYSENSE_SERVICE_POPUP, kind);
        TraceLog.log(Log.INFO, VehicleServiceConstants.TAG, "Kind: " + kind);
        if (sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3)
            == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED
            && sPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4)
            == VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED) {
            if (kind == VehicleServiceConstants.PopUpId.POPUP_SAVE_PIN) {
                showKeySensePopup(VehicleServiceConstants.PopUpId.POPUP_SAVE_PIN);
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_CLOSE_KEYPAD,
                    VsmServiceConstants.DEFAULT_VALUE);
            } else {
                showKeySensePopup(VehicleServiceConstants.PopupType.KEYPAD_POPUP);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show three button key sense popup
     */
    private void showKeySenseThreeButtonPopup(int popUpId, String title, String mainContent,
                                              String subContent, int popUpPriority, int popUpTimeout) {
        mLoggerInstance.info(VehicleServiceLogId.SHOW_THREE_BUTTON_POPUP_KEYSENSE,
                new Integer[]{popUpId, popUpPriority});
        RemoteViews views;
        views = new RemoteViews(mContext.getPackageName(), R.layout
            .two_button_popup);

        views.setCharSequence(R.id.text_view_title,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);

        String keySensePin = String.valueOf(mKeySensePin);

        if (keySensePin.length() == VehicleServiceConstants.DEFAULT_INT_VALUE) {
            keySensePin = VehicleServiceConstants.FOUR_ZERO_STRING_VALUE;
        } else if (keySensePin.length() == VehicleServiceConstants.INITIAL_VALUE_THREE) {
            keySensePin = VehicleServiceConstants.DEFAULT_INT_VALUE + keySensePin;
        } else if (keySensePin.length() == VehicleServiceConstants.INITIAL_VALUE_TWO) {
            keySensePin = VehicleServiceConstants.TWO_ZERO_STRING_VALUE + keySensePin;
        } else if (keySensePin.length() == VehicleServiceConstants.INITIAL_VALUE_ONE) {
            keySensePin = VehicleServiceConstants.THREE_ZERO_STRING_VALUE + keySensePin;
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid length");
        }

        if (popUpId == VehicleServiceConstants.PopUpId.CONFIRM_KEYSENSE_POPUP) {
            subContent = String.format(subContent, keySensePin);
        }

        views.setCharSequence(R.id.text_view_message1,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, mainContent);
        views.setCharSequence(R.id.text_view_message2,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, subContent);

        String buttonYes = Utils.getStringResource(mContext,
            VehicleServiceConstants.PopupConstant.BUTTON_YES);
        views.setCharSequence(R.id.button_one,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonYes);
        String buttonNo = Utils.getStringResource(mContext,
            VehicleServiceConstants.PopupConstant.BUTTON_NO);
        views.setCharSequence(R.id.button_two,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonNo);

        final Intent okIntent = mPopupControlManager.createIntent();
        okIntent.setClass(mContext, PopupReceiver.class);
        okIntent.setAction(VehicleServiceConstants.ACTION_KEYSENSE);
        okIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
        okIntent.putExtra(BUTTON_ACTION, VehicleServiceConstants.PopupButtonId.BUTTON_ID_OK);

        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, okIntent, PendingIntent
                .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

        final Intent cancelIntent = mPopupControlManager.createIntent();
        cancelIntent.setClass(mContext, PopupReceiver.class);
        cancelIntent.setAction(VehicleServiceConstants.ACTION_KEYSENSE);
        cancelIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
        cancelIntent.putExtra(BUTTON_ACTION, VehicleServiceConstants.PopupButtonId.BUTTON_ID_CLOSE);

        final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.CANCEL_BUTTON_REQUEST_CODE, cancelIntent,
            PendingIntent.FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntent2);

        final Intent closeIntent = mPopupControlManager.createIntent();
        closeIntent.setClass(mContext, PopupReceiver.class);
        closeIntent.setAction(VehicleServiceConstants.ACTION_KEYSENSE);
        closeIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
        closeIntent.putExtra(BUTTON_ACTION, VehicleServiceConstants.PopupButtonId.BUTTON_ID_CLOSE);

        final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, closeIntent, PendingIntent
                .FLAG_UPDATE_CURRENT);
        views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
        reqInfo.setShowPriority(popUpPriority)
            .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
            .setDisplayTime(popUpTimeout).setContent(views)
            .setCanceledOnTouchOutside(true)
            .setUserOperation(true);

        int[] ids = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
        reqInfo.setOperationEnabled(true);
        reqInfo.setOperationEnabledParts(ids);

        List<Intent> intentList = new ArrayList<Intent>();
        intentList.add(okIntent);
        intentList.add(cancelIntent);
        intentList.add(closeIntent);

        int mKeysenseReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
        mLoggerInstance.info(VehicleServiceLogId
            .VSM_FORMAT_3_BUTTON_SHOW_POPUP_RECEIPT_NUMBER, mKeysenseReceiptNumber);
        if (mKeysenseReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            mPopupControlManager.registerIntent(intentList, mKeysenseReceiptNumber);
        }
    }

    /**
     * @brief Method to show two button key sense popup
     */
    private void showKeySenseTwoButtonPopup(int popUpId, String title,
                                            String mainContent, String subContent,
                                            int popUpPriority, int popUpTimeout) {
        mLoggerInstance.info(VehicleServiceLogId.SHOW_TWO_BUTTON_POPUP_KEYSENSE,
                new Integer[]{popUpId, popUpPriority});
        RemoteViews viewKeySenseTwoButton = new RemoteViews(mContext.getPackageName(),
            R.layout.one_button_popup_with_two_message);

        viewKeySenseTwoButton.setCharSequence(R.id.text_view_title,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, title);

        if (popUpId == VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_PIN_BLOCKED
            && Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS)
            == VehicleServiceConstants.TIMER_RUNNNING
            && mLockSetMainContent != null) {
            viewKeySenseTwoButton.setCharSequence(R.id.text_view_message1,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, mLockSetMainContent);
        } else {
            viewKeySenseTwoButton.setCharSequence(R.id.text_view_message1,
                VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, mainContent);
        }
        viewKeySenseTwoButton.setCharSequence(R.id.text_view_message2,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, subContent);
        String buttonOk = Utils.getStringResource(mContext,
            VehicleServiceConstants.PopupConstant.KEYSENSE_POPUP_OK);
        viewKeySenseTwoButton.setCharSequence(R.id.button_one,
            VehicleServiceConstants.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

        final Intent okIntent = mPopupControlManager.createIntent();
        okIntent.setClass(mContext, PopupReceiver.class);
        okIntent.setAction(VehicleServiceConstants.ACTION_KEYSENSE);
        okIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
        okIntent.putExtra(BUTTON_ACTION, VehicleServiceConstants.PopupButtonId.BUTTON_ID_OK);

        final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.OK_BUTTON_REQUEST_CODE, okIntent, PendingIntent
                .FLAG_UPDATE_CURRENT);
        viewKeySenseTwoButton.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

        final Intent closeIntent = mPopupControlManager.createIntent();
        closeIntent.setClass(mContext, PopupReceiver.class);
        closeIntent.setAction(VehicleServiceConstants.ACTION_KEYSENSE);
        closeIntent.putExtra(INTENT_EXTRA_POPUP_ID_KEY, popUpId);
        closeIntent.putExtra(BUTTON_ACTION, VehicleServiceConstants.PopupButtonId.BUTTON_ID_CLOSE);

        final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
            VehicleServiceConstants.CLOSE_BUTTON_REQUEST_CODE, closeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT);
        viewKeySenseTwoButton.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

        ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();

        if (popUpId == VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_PIN_BLOCKED) {
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.DISPLAY_STATUS_REMAIN)
                .setDisplayTime(popUpTimeout)
                .setContent(viewKeySenseTwoButton)
                .setCanceledOnTouchOutside(true)
                .setUserOperation(true);
            initiateRtcRequest();
        } else {
            reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                .setDisplayTime(popUpTimeout)
                .setContent(viewKeySenseTwoButton)
                .setCanceledOnTouchOutside(true)
                .setUserOperation(true);
        }


        int[] ids = {R.id.button_one, R.id.image_view_icon_close};
        reqInfo.setOperationEnabled(true);
        reqInfo.setOperationEnabledParts(ids);


        mKeysenseReceiptNumber = mPopupControlManager.show(popUpId, reqInfo);
        mLoggerInstance.info(VehicleServiceLogId
            .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mKeysenseReceiptNumber);

        List<Intent> intentList = new ArrayList<Intent>();
        intentList.add(okIntent);
        intentList.add(closeIntent);
        if (mKeysenseReceiptNumber != VehicleServiceConstants.INVALID_RECEIPT_NUMBER) {
            mPopupControlManager.registerIntent(intentList, mKeysenseReceiptNumber);
            if (popUpId == VehicleServiceConstants.PopUpId.POPUP_KEYSENSE_PIN_BLOCKED) {
                mKeySensePinBlockReceiptNumber = mKeysenseReceiptNumber;
            }
        }
    }


    /**
     * @brief Method to show two button key sense popup
     */
    private void updateKeySensePinBlock(int receiptNumber, String title, String mainContent, String subContent) {
        Bundle bundle = new Bundle();
        bundle.putString(String.valueOf(R.id.text_view_title), title);
        bundle.putString(String.valueOf(R.id.text_view_message1), mainContent);
        bundle.putString(String.valueOf(R.id.text_view_message2), subContent);

        ExtPopupUpdateInfo updateTextInfo = new ExtPopupUpdateInfo();
        updateTextInfo.setDisplayStrings(bundle);
        updateTextInfo.setRestartTimer();
        try {
            boolean status = PopupManager.getInstance().update(receiptNumber, updateTextInfo);
            TraceLog.log(Log.INFO, TAG, "Status : " + status);
        } catch (RemoteException e) {
            TraceLog.log(Log.INFO, KEYSENSE_TAG, "UpdateKeySensePinBlock " + e);
        }
    }


    /**
     * @param milliseconds : milliseconds
     * @brief Method to start keysense lockout timer
     */
    private void setKeySenseTimer(long milliseconds) {
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "setKeySenseTimer ");
        if (milliseconds > sTIMEOUTLONG) {
            milliseconds = sTIMEOUTLONG;
        }
        if (mKeySenseCountDownTimer != null) {
            this.mKeySenseCountDownTimer.cancel();
            this.mKeySenseCountDownTimer = null;
        }

        final long[] timeInterval = {milliseconds};
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            @Override
            public void run() {
                mKeySenseCountDownTimer = new CountDownTimer(timeInterval[0], mTimerInterval) {

                    /**
                     * Callback fired on regular interval.
                     * @param millisUntilFinished The amount of time until finished.
                     */
                    @Override
                    public void onTick(long millisUntilFinished) {
                        timeInterval[0] = millisUntilFinished;
                        TraceLog.log(Log.INFO, KEYSENSE_TAG, "setKeySenseTimer" + " mTimerRemaining "
                            + timeInterval[0]);
                        mKeysenseTimerRunningStatus = true;
                        Util.saveValueToSharedPreference(mContext,
                            VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS,
                            VehicleServiceConstants.TIMER_RUNNNING);
                        Util.saveValueToSharedPreference(mContext,
                            VehicleServiceConstants.KEYSENSE_TIME_REMAINING, timeInterval[0]);

                        long minutesLeft = TimeUnit.MILLISECONDS.toMinutes(timeInterval[0]);

                        if (minutesLeft == 0) {
                            Util.saveValueToSharedPreference(mContext,
                                VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS,
                                VehicleServiceConstants.TIMER_STOPPED);
                            onFinish();
                        }
                        String pinBlockMainContent = Utils.getStringResource(
                            mContext, VehicleServiceConstants.PopupConstant
                                .KEYSENSE_POPUP_INCORRECT_PIN_LOCK_MAIN_CONTENT);

                        if (minutesLeft != 31) {
                            mLockSetMainContent = pinBlockMainContent.replace("30", String.valueOf(minutesLeft));
                        } else {
                            mLockSetMainContent = pinBlockMainContent;
                        }

                        updateKeySensePinBlock(mKeySensePinBlockReceiptNumber,
                            Utils.getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.KEYSENSE_POPUP_TITLE),
                            mLockSetMainContent,
                            Utils.getStringResource(mContext, VehicleServiceConstants
                                .PopupConstant.KEYSENSE_POPUP_INCORRECT_PIN_SUB_CONTENT));
                    }

                    /**
                     * Callback fired when the time is up.
                     */
                    @Override
                    public void onFinish() {
                        mKeySenseCountDownTimer.cancel();
                        mKeysenseTimerRunningStatus = false;
                        mKeySenseRtcElapsed = false;
                        Util.saveValueToSharedPreference(mContext,
                            VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS,
                            VehicleServiceConstants.TIMER_STOPPED);
                        try {
                            boolean status = PopupManager.getInstance().cancel(mKeySensePinBlockReceiptNumber, true);
                            if (!status) {
                                PopupControlManager.getInstance().cancelActivePopup();
                            }
                        } catch (RemoteException e) {
                            TraceLog.log(Log.INFO, KEYSENSE_TAG, "Popup cancel exception " + e);

                        }
                        Util.saveValueToSharedPreference(mContext,
                            VehicleServiceConstants.KEYSENSE_TIME_REMAINING, timeInterval[0]);
                        TraceLog.log(Log.INFO, KEYSENSE_TAG, "setKeySenseTimer"
                            + " KEYSENSE_LOCKOUT_RUNNING_STATUS TIMER_STOPPED "
                            + Util.getValueFromSharedPreference(mContext,
                            VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS));
                    }
                }.start();
            }
        });
    }

    /**
     * @brief Method for close keysense lockout popup while ignition off
     */
    private void closeKeySenseLockoutPopup() {
        if (mKeySensePinBlockReceiptNumber != INVALID_RECEIPT_NUMBER) {
            try {
                boolean status = PopupManager.getInstance().cancel(mKeySensePinBlockReceiptNumber, true);
                if (!status) {
                    PopupControlManager.getInstance().cancelActivePopup();
                }
            } catch (RemoteException e) {
                TraceLog.log(Log.INFO, KEYSENSE_TAG, "Popup cancel exception " + e);

            }
        }
    }

    /**
     * @return status of timer
     * @brief Method to KeySense lockout timer running status
     */
    public int getTimerRunningStatus() {
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "getTimerRunningStatus"
            + Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS));
        return Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS);
    }

    /**
     * @brief Method to keySense starTimer for lockout
     */
    @Override
    public void keySenseStartTimer() {
        TraceLog.entryLog();
        if (!mKeysenseTimerRunningStatus) {
            if (mKeySenseRtcElapsed) {
                sTimerRemaining = Util.getLongValueFromSharedPreference(mContext,
                    VehicleServiceConstants.KEYSENSE_TIME_REMAINING);
                Util.saveValueToSharedPreference(mContext,
                    VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS,
                    VehicleServiceConstants.TIMER_RUNNNING);
                TraceLog.log(Log.INFO, KEYSENSE_TAG, "keySenseStartTimer RTC " + sTimerRemaining);
                if (mKeySenseCountDownTimer != null) {
                    this.mKeySenseCountDownTimer.cancel();
                    this.mKeySenseCountDownTimer = null;
                }
                setKeySenseTimer(sTimerRemaining);

            } else if (Util.getValueFromSharedPreference(mContext,
                VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS)
                == VehicleServiceConstants.TIMER_STOPPED) {
                sTimerRemaining = sTIMEOUTLONG;
                Util.saveValueToSharedPreference(mContext,
                    VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS, VehicleServiceConstants.TIMER_RUNNNING);
                TraceLog.log(Log.INFO, KEYSENSE_TAG, "keySenseStartTimer normal " + sTimerRemaining);
                setKeySenseTimer(sTimerRemaining);
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid data");
            }
            initiateRtcRequest();
            mIsValidSideRtcResponse = false;
        }
    }

    /**
     * @brief Method to restart keySense lockout
     */
    private void keySenseRestartTimer() {
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "KeySenseRestartTimer ");
        if (!mKeysenseTimerRunningStatus) {
            Util.saveValueToSharedPreference(mContext,
                VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS, VehicleServiceConstants.TIMER_RUNNNING);
            sTimerRemaining = sTIMEOUTLONG;
            setKeySenseTimer(sTimerRemaining);
            initiateRtcRequest();
            mIsValidSideRtcResponse = false;
        }
    }


    /**
     * @brief Method to start timer
     */
    @Override
    public int comparePiN(int pin) {
        int status = VehicleServiceConstants.KeySensePinComparison.STATUS_NOT_EQUAL;
        if (pin == Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEY_SAVE_PIN_NUMBER)) {
            TraceLog.log(Log.INFO, KEYSENSE_TAG, "Pin equal " + pin);
            status = VehicleServiceConstants.KeySensePinComparison.STATUS_EQUAL;
        }
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "Pin equal status" + status);
        return status;
    }

    /**
     * @brief Method to stop timer.
     */
    private void stopRtcRequestTimer() {
        if (mHandler != null) {
            mHandler.removeCallbacks(mTimeOut);
            mHandler = null;
        } else {
            TraceLog.log(Log.INFO, KEYSENSE_TAG, "handler is null");
        }
    }

    /**
     * @brief Method to initiate RTC request
     */
    private void initiateRtcRequest() {
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "initiateRtcRequest");
        if (!mIsValidSideRtcResponse
            && mUtil.getVehicleModel() == VsmServiceInterfaceConstants.VehicleModel.RU) {
            sendOutsideRtcRequest();
            mHandler = new Handler(Looper.getMainLooper());
            mHandler.postDelayed(mTimeOut, mTimerOneMinute * mTimerInterval);
        }
    }

    /**
     * @brief Method to send the OutsideRTC
     */
    private void sendOutsideRtcRequest() {
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "sendOutsideRtcRequest");
        //send command to start listening of out side Rtc Get Request
        mVehicleCpuComManager.sendCommand(new OutsideRtcGetRequest());
    }

    /**
     * @param data : Data byte array of OutSide Rtc Get Response.
     * @brief Method to get the rtc Time
     */
    public void rtcGetResponse(byte[] data) {
        entryLog();
        mRtcGetResStructucture = new OutSideRtcGetResStructure(data);
        receiveOutsideRtcResponse();
        exitLog();
    }


    /**
     * @param data : Data byte array of OutSide Rtc Get Response.
     * @brief Method to get the rtc Time
     */
    public void batteryResetResponse(byte[] data) {
        entryLog();
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "BATTERY_RESET received ");
        if (data != null && data.length > 0) {
            byte batteryStatus = data[0];
            if (batteryStatus == VCpuCommands.BATTERY_RESET) {
                TraceLog.log(Log.INFO, KEYSENSE_TAG, "BATTERY_RESET received " + batteryStatus);
                if (Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS)
                    == VehicleServiceConstants.TIMER_RUNNNING) {
                    if (!mKeysenseTimerRunningStatus) {
                        mKeySenseCountDownTimer.cancel();
                    }
                    keySenseRestartTimer();
                }

            } else {
                TraceLog.log(Log.INFO, KEYSENSE_TAG, "BATTERY_RESET not reset " + batteryStatus);
            }
        }
        exitLog();
    }


    /**
     * @brief Method to return working mode status
     */
    @Override
    public int getWorkingModeStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mWorkingModeStatus;
    }


    /**
     * @brief Method to validate and calculate secure time
     */
    private void receiveOutsideRtcResponse() {
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "receiveOutsideRtcResponse");

        if (mRtcGetResStructucture.checkRtcValid()) {
            mIsValidSideRtcResponse = true;
            if (mHandler != null) {
                stopRtcRequestTimer();
            }
            TraceLog.log(Log.INFO, KEYSENSE_TAG, "OutSide RTC response received and valid");
            if (Util.getBooleanValueFromSharedPreference(mContext, VehicleServiceConstants.IS_RTC_TIME_SAVED)
                && !mIsIgnitionOff
                && Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS)
                == VehicleServiceConstants.TIMER_RUNNNING
                && !mKeysenseTimerRunningStatus
                && !mIsRtcTimeElapseCalculate) {
                mIsRtcTimeElapseCalculate = true;
                Calendar currentRtcTime = Calendar.getInstance();
                currentRtcTime.set(
                    mRtcGetResStructucture.getResultYear(),
                    mRtcGetResStructucture.getMonth()
                        - VehicleServiceConstants.INITIAL_VALUE_ONE,
                    mRtcGetResStructucture.getDay(),
                    mRtcGetResStructucture.getHour(),
                    mRtcGetResStructucture.getMinute(),
                    mRtcGetResStructucture.getSecond()
                );

                long sRtcTimeSaved = Util.getLongValueFromSharedPreference(
                    mContext, VehicleServiceConstants.RTC_TIME_SAVED);

                if (currentRtcTime.getTimeInMillis() > sRtcTimeSaved) {
                    mKeySenseRtcElapsed = false;
                    Util.saveValueToSharedPreference(mContext,
                        VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS, VehicleServiceConstants.TIMER_STOPPED);
                    if (mKeySenseCountDownTimer != null) {
                        mKeySenseCountDownTimer.onFinish();
                    } else {
                        TraceLog.log(Log.INFO, KEYSENSE_TAG, "CountDownTimer null");
                    }
                } else {
                    mKeySenseRtcElapsed = true;

                    Util.saveValueToSharedPreference(mContext,
                        VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS,
                        VehicleServiceConstants.TIMER_RUNNNING);

                    int currentMinutes = (int) TimeUnit.MILLISECONDS.toMinutes(currentRtcTime.getTimeInMillis());
                    int savedMinutes = (int) TimeUnit.MILLISECONDS.toMinutes(sRtcTimeSaved);
                    int remainingMinutes = savedMinutes - currentMinutes;
                    sTimerRemaining = TimeUnit.MINUTES.toMillis(remainingMinutes);

                    Util.saveValueToSharedPreference(mContext,
                        VehicleServiceConstants.KEYSENSE_TIME_REMAINING, sTimerRemaining);
                    setKeySenseTimer(sTimerRemaining);
                    TraceLog.log(Log.INFO, KEYSENSE_TAG, "OutSide RTC response remainingMinutes " + remainingMinutes);
                    TraceLog.log(Log.INFO, KEYSENSE_TAG, "OutSide RTC response mTimerRemaining " + sTimerRemaining);
                }

            }

            if (Util.getValueFromSharedPreference(mContext, VehicleServiceConstants.KEYSENSE_LOCKOUT_RUNNING_STATUS)
                == VehicleServiceConstants.TIMER_RUNNNING) {
                saveRtcTime();
            } else {
                TraceLog.log(Log.INFO, KEYSENSE_TAG, "Timer Stop");
            }
        } else {
            //KeySenseRestartTimer();
            TraceLog.log(Log.INFO, KEYSENSE_TAG, "OutSide RTC response received and not valid");
        }
    }

    /**
     * @brief Method to save Rtc time.
     */
    private void saveRtcTime() {
        TraceLog.log(Log.INFO, KEYSENSE_TAG, "saveRtcTime");
        Calendar currentRtcTime = Calendar.getInstance();
        currentRtcTime.set(
            mRtcGetResStructucture.getResultYear(),
            mRtcGetResStructucture.getMonth()
                - VehicleServiceConstants.INITIAL_VALUE_ONE,
            mRtcGetResStructucture.getDay(),
            mRtcGetResStructucture.getHour(),
            mRtcGetResStructucture.getMinute(),
            mRtcGetResStructucture.getSecond()
        );

        long sRemainingTimer = Util.getLongValueFromSharedPreference(mContext,
            VehicleServiceConstants.KEYSENSE_TIME_REMAINING);
        long sRemainingTimerWithRtC = currentRtcTime.getTimeInMillis() + sRemainingTimer;
        Util.saveValueToSharedPreference(mContext,
            VehicleServiceConstants.RTC_TIME_SAVED, sRemainingTimerWithRtC);
        Util.saveBooleanValueToSharedPreference(mContext,
            VehicleServiceConstants.IS_RTC_TIME_SAVED, true);
    }
}