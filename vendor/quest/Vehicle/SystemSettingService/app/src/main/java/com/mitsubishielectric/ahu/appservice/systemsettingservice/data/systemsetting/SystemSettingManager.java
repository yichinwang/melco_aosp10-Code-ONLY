
/**
 * @file SystemSettingManager.java
 * @brief SystemSettingManager provides all functionality related to System Setting
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Sarita
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.log;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.IActivityManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.UiModeManager;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.database.ContentObserver;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Point;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.graphics.drawable.LayerDrawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.provider.Settings;
import android.text.format.DateFormat;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.RemoteViews;
import androidx.core.os.ConfigurationCompat;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAbnormalDisplayTempPopupStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IFullHmiDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRadioOffDelayListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.R;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.LocationTracker;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.appmanager.AppManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.audio.AudioControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cms.CmsManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyCmdConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyConstantPNet;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant.OperationModeStatus;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ipcmanager.IIpcInterfaceManagerListener;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ipcmanager.IpcInterfaceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism.IIsmBinderReceiver;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism.IIsmManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.media.MediaSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.normalrvc.NormalRvcServiceManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.PersonalAccountConnectedProfileManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.PersonalAccountManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.PersonalAccountSettingsManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.personalaccount.constant.PersonalAccountSettingConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.phone.DeviceControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.phone.PhoneControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power.IVehiclePwrBinderReceiver;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.power.VehiclePwrManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.receiver.PopupReceiver;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.sam.SamManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.secondappstatusmanager.SecondAppBroadCastManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.BatteryResetDetectiveRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.BatteryResetDetectiveResponse;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.BhBcm1StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.BhBcm1StatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.BhBcm2StatusGettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.BhBcm2StatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.CompassIpcDateTimeNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.IpcTimeRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.OutSideRtcGetResStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.OutSideRtcGetResponse;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.OutSideRtcSetRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.OutSideRtcSetResponse;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.OutsideRtcGetRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.SwcMarketChangeNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TelematicTimeDateReqNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TelematicTimeDateReqNotificationForWl;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TelematicTimeDateStatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TelematicTimeDateStatusNotificationStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TimeAndDate;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TimeAndDateForPNet;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TimeAndDateForWl;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TimeDateNotificationForPNet;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.CbcI4StatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.CbcI4StatusRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.CfgRqSettingReq;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.CfgRqSettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.DisplayModeGetRequestCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.DisplayModeGetResponseCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.DisplayModeGetResponseCommandPnet;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.DisplayModeSetRequestCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.GwC12StatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.GwLin12GettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.GwLinC12StatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.Gwc12GettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.GwcI3StatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.InteractionResponseStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.InteractionStatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.InteractionStatusRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.MainStatusNotificationRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.ManualDisplayModeBrightnessSetRequestCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.PtsChimeStatGettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.PtsChimeStatStatusNotification;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.SettingResponseStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.StatusTbmRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.StatusTbmRequestBev;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.StatusTbmRequestWl;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.TbmResetNotificationCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.TbmResetNotificationStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.TelematicServiceSetupNotificationCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.TelematicServiceSetupNotificationStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.TelematicServiceSetupRequestCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.TelematicServiceSetupRequestStructure;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.ThemeSpecialPackageVehicleSettingRequest;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.VehicleInfoMessageGetRequestCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.VehicleInfoMessageNotificationCommand;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.CpuComServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.constant.VsmServiceConstants;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.theme.ThemeManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.timezone.TimeZoneEngine;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.vsm.VsmServiceInterfaceManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.EJudgmentType;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.IJudgmentListener;
import com.mitsubishielectric.ahu.efw.lib.logdogserialclasslib.LogdogSerial;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupConstants;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupListItemViewInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.privacy.EPrivacyPopupType;
import com.mitsubishielectric.ahu.hmi.support.systemui.privacy.PrivacyListener;
import com.mitsubishielectric.ahu.hmi.support.systemui.privacy.PrivacyManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.Utils;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.PersonalAccountListenerConstants;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.SettingsListItem;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;
import com.mitsubishielectric.ahu.thememanager.MeaaTheme;

import com.android.internal.app.LocalePicker;

import java.lang.ref.WeakReference;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.TimeZone;


/**
 *  SystemSettingManager provides all functionality related to System Setting.
 */
public class SystemSettingManager implements ISystemSettingManager, IVehiclePwrBinderReceiver, IIsmBinderReceiver,
        PrivacyManager.OnInitializedListener {

    /**
     * Member variable to hold the intent for Extra Reason.
     */
    public static final String EXTRA_REASON = "android.intent.extra.REASON";

    /**
     * Member variable to hold the intent for Factory Reset.
     */
    public static final String ACTION_FACTORY_RESET = "android.intent.action.FACTORY_RESET";

    /**
     * Member variable to hold the static instance of System Setting Manager.
     */
    private static final SystemSettingManager SYSTEM_SETTING_MANAGER = new SystemSettingManager();

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    public boolean mRtcSaveTimeFlag = false;

    /**
     * variable to save reset Kind constant value.
     */
    public int mResetKind;

    /**
     * Member variable to hold the instance of Timer used to notify FUEL_SAVER_DISPLAY_IN_CLUSTER value
     */
    private FuelSaverDisplayTimer mFuelSaverDisplayTimer =
        new FuelSaverDisplayTimer(SystemSettingServiceConstant.ACK_TIMEOUT);

    /**
     * Member variable to hold the instance of Timer used to notify LANGUAGE value
     */
    private LanguageTimer mLanguageTimer =
        new LanguageTimer(SystemSettingServiceConstant.ACK_TIMEOUT);
    /**
     * String for ForceStopPackages
     */
    private String mForceStopPackages = "com.mitsubishielectric.ahu.app.personalaccount";

    /**
     * Member variable holds list of mapping data for system date and time properties.
     */
    private HashMap<Integer, Integer> mSystemDateTimeMap;

    /**
     * Member variable holds Radio setup response List.
     */
    private ArrayList<Integer> mRadioSetupResponseList = new PropertyCmdConstant()
            .radioSetupResponseConstant();
    /**
     * Constant to hold the message PopUpService.
     */
    private final String mPopUpService = "PopUpService";

    /**
     * Constant to hold the message ReceiptNumber .
     */
    private final String mReceiptValue = "ReceiptNumber";

    /**
     * Constant to hold the message remoteViews is null.
     */
    private final String mRemoteViewNull = "remoteViews is null";

    /**
     * Constant to hold the message Ignition status failed.
     */
    private final String mIgnitionStatus = "Ignition status failed";

    /**
     * mLockObj is an instance of Object.
     */
    private Object mLockObj = new Object();

    /**
     * Constant to store X position.
     */
    private final int mXPosition = 0;
    /**
     * Constant to store Y position.
     */
    private final int mYPosition = 0;

    /**
     * Constant to store mGeoLocationStatus.
     */
    private int mGeoLocationStatus = SystemSettingServiceConstant.INVALID_INT_VALUE;

    /**
     * Member variable to store Language fetch try count.
     */
    private int mGeoLocationFetchCount = SystemSettingServiceConstant.DEFAULT_INT_VALUE;

    /**
     * Member variable to store the status of Privacy listener set to Statusbar.
     */
    private boolean mIsPrivacyListenerAdded = false;

    /**
     * Member variable to store the instance to know Vehicle Time is set.
     */
    private boolean mVehicleTimeSet = false;

    /**
     * Member variable to store status of time visibility is set.
     */
    private boolean mRtcDiffTimeCalculated = false;

    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<Integer, Integer> mPropertyValueMap = PropertyValueConstant.getInstance()
            .getProprtyValue();
    /**
     * Member variable holds list of mapping data between property name and corresponding property
     * value
     */
    private HashMap<String, Integer> mAccessoryMelcoIdValue = PropertyValueConstant.getInstance()
            .getAccessoryMelcoIdMap();

    /**
     * Member variable holds list of mapping data Melco Id and Fc Id map
     */
    private HashMap<Integer, String> mMelcoFccIdValue = PropertyValueConstant.getInstance()
            .getMelcoIdFccMap();

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private final VehicleCpuComManager mVehicleCpuComManager = VehicleCpuComManager.getInstance();

    /**
     * Member variable to store instance of SamManager.
     */
    private final SamManager mSamManager = SamManager.getInstance();

    /**
     * Member variable to store instance of IIsmManager.
     */
    private final IIsmManager mIsmManager = IsmManager.getInstance();

    /**
     * mCallbackHashMap is an instance of RemoteCallbackList
     */
    private final HashMap<Integer, RemoteCallbackList> mCallbackHashMap = new HashMap<>();

    /**
     * mCallbacks is an instance of RemoteCallbackList
     */
    private final RemoteCallbackList<ISystemSettingServiceListener> mCallBack
            = new RemoteCallbackList<>();

    /**
     * Member variable holds list of mapping data between property name and corresponding sub
     * command value
     */
    private HashMap<Integer, Integer> mSubCmdMap = new PropertyCmdConstant()
            .propertyCmdMapConstant();

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehicleCfgManager mVehicleCfgManager = VehicleCfgManager.getInstance();

    /**
     * Member variable to hold the instance of VsmServiceInterfaceManager.
     */
    private VsmServiceInterfaceManager mVsmServiceInterfaceManager
            = VsmServiceInterfaceManager.getInstance();

    /**
     * Member variable to hold the instance of PopupControlManager.
     */
    private final PopupControlManager mPopupControlManager = PopupControlManager.getInstance();

    /**
     * Member variable to hold the instance of AudioControlManager.
     */
    private final AudioControlManager mAudioControlManager = AudioControlManager.getInstance();

    /**
     * Member variable to hold the instance of setting2 details.
     */
    private InteractionResponseStructure mInteractionData = new InteractionResponseStructure();

    /**
     * Member variable to hold the instance of VehicleCfgManager.
     */
    private final VehiclePwrManager mVehiclePwrManager = VehiclePwrManager.getInstance();

    /**
     * Member variable to store instance of VsmServiceManager.
     */
    private final DdControlManager mDdControlManager = DdControlManager.getInstance();

    /**
     * variable to save popup receipt id
     */
    private int mReceiptNumber = SystemSettingServiceConstant.DEFAULT_INT_VALUE;

    /**
     * variable to save popup feature id
     */
    private int mPopupFeatureId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;

    /**
     * variable to save popup id
     */
    private int mPopUpId = -1;

    /**
     * variable to save FuelSaverDisplayincluster initialValue
     */
    private int mFuelSaverinitialValue = SystemSettingServiceConstant.INVALID_INT_VALUE;

    /**
     * variable to know status of CpuCom Binder set.
     */
    private boolean mCpuComServiceBinderReceived = SystemSettingServiceConstant.DEFAULT_BOOLEAN_FALSE_VALUE;

    /**
     * instance of Util
     */
    private Util mUtil = new Util();
    /**
     * Member variable to hold the instance OutSide Rtc Get response.
     */
    private OutSideRtcGetResStructure mRtcGetResStructucture;

    /**
     * Member variable to hold the instance Telematic ServiceSetup Request Structure.
     */
    private TelematicServiceSetupRequestStructure mTelematicServiceSetupRequestStructure
            = new TelematicServiceSetupRequestStructure();

    /**
     * Member variable to hold the instance Telematic ServiceSetup Request Structure.
     */
    private TelematicServiceSetupRequestStructure mTelematicSsRestoreapp
            = new TelematicServiceSetupRequestStructure();

    /**
     * Member variable to hold the instance of Time and Date Status Notification.
     */
    private TelematicTimeDateStatusNotificationStructure mTimeDateStatus
            = new TelematicTimeDateStatusNotificationStructure();

    /**
     * Member variable to hold the instance of setting2 details.
     */
    private TimeAndDate mTimeAndDate = null;

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private boolean mIgnitionOn = false;

    /**
     * Member variable to store RTC valid status.
     */
    private boolean mRtcTimeValidFlag = false;

    /**
     * Member variable to store the instance of RTC request.
     */
    private boolean mRtcRequestSent = false;

    /**
     * Member variable to store the instance of IPC time response.
     */
    private boolean mCheckIpcResponse = false;

    /**
     * Member variable to store status of time zone offset correction needed or not.
     */
    private boolean mTimeZoneOffsetCorrectionNeeded = false;

    /**
     * Member variable to store status of IPC time is set.
     */
    private boolean mInitialDateTimeIsSet = false;

    /**
     * Member variable to store rejcetion tone not required
     */
    private boolean mNoRejectionTone  = false;


    /**
     * Member variable to store status of time visibility is set.
     */
    private boolean mInitialTimeVisibilityIsSet = false;

    /**
     * Member variable to store the instance of OUTSide RTC response.
     */
    private boolean mCheckOutSideRtcResponse = false;

    /**
     * Member variable to store the status of Geolocation popup shown.
     */
    private boolean mIsGeolocationPopupShown = false;

    /**
     * Member variable to store the Full HMI displayed status of ISM system state.
     */
    private boolean mIsFullHmiDisplayed = false;

    /**
     * Member variable to store the status of ScreenOff status.
     */
    private boolean mIsScreenOff = false;

    /**
     * Member variable to store the status of ISM system state.
     */
    private ESystemState mSystemState = ESystemState.UNKNOWN;

    /*
     * Member variable to store the status of ISM DisplayTemp Popup status.
     */
    private EDisplayTempPopupStatus mDisplayTempPopupStatus;

    /**
     * Member variable holds list of mapping data for date and time properties.
     */
    private HashMap<Integer, Integer> mDateTimeMap;

    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Member variable to hold the instance of application context
     */
    private Context mContext;

    /**
     * variable to save Telematic Kind constant value.
     */
    private int mTelematicKind;

    /**
     * Member variable to store status of gnss correction status.
     */
    private int mGnssCorrectionStatus = SystemSettingServiceConstant.GNSS_CORRECTION_IN_PROGRESS;

    /**
     * variable to save AppManager Ack value.
     */
    private int mAppManagerAck = SystemSettingServiceConstant.INVALID_INT_VALUE;
    /**
     * Instance of Location Tracker
     */
    private LocationTracker mLocaionTracker;

    /**
     * Instance of StatusBar
     */
    private PrivacyManager mPrivacyManager;

    /**
     * Member variable to hold the instance Secure time
     */
    private int[] mSecureTime;

    /**
     * Member variable to hold the instance Gps time
     */
    private int[] mGpsTime = new int[]{Util.getDefaultYear(),
        SystemSettingServiceConstant.DEFAULT_MONTH + SystemSettingServiceConstant.INITIAL_VALUE_ONE,
        SystemSettingServiceConstant.DEFAULT_DAY, SystemSettingServiceConstant.DEFAULT_HOUR,
        SystemSettingServiceConstant.DEFAULT_MINUTE, SystemSettingServiceConstant.DEFAULT_INT_VALUE};

    /**
     * Member variable holds Phone Bluetooth Settings List.
     */
    private ArrayList<Integer> mPhoneBluetoothList = new PropertyCmdConstant()
            .phoneBluetoothConstant();

    /**
     * Member variable holds Radio setup List.
     */
    private ArrayList<Integer> mRadioSetupList = new PropertyCmdConstant()
            .radioSetupConstant();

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
     * Member variable holds Radio setup request and response mapping.
     */
    private HashMap<Integer, Integer> mRadioSetupReqResMap = radioSetupConstantMap();

    /**
     * Member variable holds Audio Settings List.
     */
    private ArrayList<Integer> mAudioSettingsList = new PropertyCmdConstant()
            .audioSettingsConstant();

    /**
     * Instance of Integer array list.
     */
    private ArrayList<Integer> mFeatureListShowPopup = new ArrayList<>();

    /**
     * Instance of SystemSettingNotificationHandler.
     */
    private SystemSettingNotificationHandler mHandler = new SystemSettingNotificationHandler();

    /**
     * Member variable to hold Rejection Tone Handler.
     */
    private final Handler mRejectionToneHandler = new Handler();

    /**
     * Member variable to hold the instance of Telematic Service Setup Notification Structure.
     */

    private TelematicServiceSetupNotificationStructure mTelematicServiceSetup =
            new TelematicServiceSetupNotificationStructure();

    /**
     * Member variable to hold the instance of TBM Reset Notification Structure.
     */

    private TbmResetNotificationStructure mTbmResetnotification =
            new TbmResetNotificationStructure();

    /**
     * Member variable holds Camera Settings List.
     */
    private ArrayList<Integer> mCameraSettingsList = new PropertyCmdConstant()
            .cameraSettingsConstant();

    /**
     * Member variable to hold the instance of PersonalAccountSettingsManager.
     */
    private final PersonalAccountManager mPersonalAccountManager
            = PersonalAccountManager.getInstance();

    /**
     * Member variable to hold the instance of PersonalAccountConnectedProfileManager.
     */
    private final PersonalAccountConnectedProfileManager mPersonalAccountConnectedProfileManager
            = PersonalAccountConnectedProfileManager.getInstance();

    /**
     * Member variable to store the instance of Night Mode Status.
     */
    private int mDayNightModeStatus = SysInterfaceConstant.DayNightModeStatus.DAY;
    /**
     * Member variable to store the instance of Night Mode Status.
     */
    private int mFuelSaverDisplay = SysInterfaceConstant.CommonProxyEnabled.DISABLED;
    /**
     * Member to hold Audio Balance Settings handler reference.
     */
    private Handler mBalanceSettingHandler = new Handler();

    /**
     * Member to hold Audio Fader Settings handler reference.
     */
    private Handler mFaderSettingHandler = new Handler();

    /**
     * Member to hold Audio Balance Axis Settings handler reference.
     */
    private Handler mBalanceAxisSettingHandler = new Handler();

    /**
     * Member to hold Audio Fader Axis Settings handler reference.
     */
    private Handler mFaderAxisSettingHandler = new Handler();

    /**
     * Member to hold Audio Settings handler reference.
     */
    private Handler mAudioSettingHandler = new Handler();

    /**
     * Member to hold GPS time handler reference.
     */
    private Handler mGpsTimeHandler = new Handler();

    /**
     * Member to hold runnable reference for GPS time.
     */
    private Runnable mGpsRunnable;

    /**
     * Member to hold runnable reference for Audio Balance Settings.
     */
    private Runnable mBalanceRunnable;

    /**
     * Member to hold runnable reference for Audio Fader Settings.
     */
    private Runnable mFaderRunnable;

    /**
     * Member to hold runnable reference for Audio Balance Axis Settings.
     */
    private Runnable mBalanceAxisRunnable;

    /**
     * Member to hold runnable reference for Audio Fader Axis Settings.
     */
    private Runnable mFaderAxisRunnable;

    /**
     * Member to hold runnable reference for Audio Settings.
     */
    private Runnable mAudioRunnable;

    /**
     * Member variable to hold the instance of setting details.
     */
    private SettingResponseStructure mSettingData = new SettingResponseStructure();

    /**
     * Member variable to store the instance of Working Mode Status.
     */
    private int mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the instance of Working Status.
     */
    private int mWorkingStatusIpc = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;

    /**
     * Member variable to store the instance of Calculate secure time operation is done or not.
     */
    private boolean mCalculateSecureTimeHappened = false;

    /**
     * Member variable to hold the flag that the closed status of language update popup.
     */
    private boolean mIsIpcResponseReceived = false;

    /**
     * Member variable to hold the status of onAppStop received
     */
    private boolean mOnAppStopReceived = false;

    /**
     * Variable to store Setting Saved Popup Timeout Handler.
     */
    private Handler mSettingSavedPopupTimeoutHandler = new Handler();

    /**
     * Integer value to denote radio setup availability status.
     */
    private int mRadioSetupAvailabilityStatus = VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE;

    /**
     * Integer value to denote SiriusXM availability status.
     */
    private int mSiriusXmAvailabilityStatus = VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE;

    /**
     * Member variable to hold the instance of timezone engine.
     */
    private TimeZoneEngine mTimeZoneEngine;

    /**
     * Member variable to hold the instance of IpcInterfaceManager.
     */
    private IpcInterfaceManager mIpcInterfaceManager;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable to store instance of TimeDate SharedPrefernces.
     */
    private SharedPreferences mDateTimePref;

    /**
     * Member variable to store time format value
     */
    private boolean mIsTimeInTwelveHourFormat = false;

    /**
     * Member variable to store setContext method received or not.
     */
    private boolean mIsSetContextReceived = false;

    private int mNotRecepeitCount = 0;

    private int mNotRecepeitMaxCount = 3;

    /**
     * Member variable to hold the uri value of Development Status
     */
    private Uri mDevelopmentSettingEnabled = Settings.Global.getUriFor(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED);

    /**
     * Member variable to hold the uri value of ADB Status
     */
    private Uri mAdbEnabled = Settings.Global.getUriFor(Settings.Global.ADB_ENABLED);

    /**
     * Member variable to hold the locale
     */
    private Locale mSlocale = Locale.getDefault();

    /**
     * Member variable to hold the instance of Development Settings variables
     */
    private ContentObserver mDevelopmentSettingObserver = new ContentObserver(new Handler()) {
        @Override
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_DEV_CONTENT_OBSERVER);
            saveDevOptionDetails();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of ADB Settings variables
     */
    private ContentObserver mAdbObserver = new ContentObserver(new Handler()) {
        @Override
        public void onChange(boolean selfChange) {
            super.onChange(selfChange);
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_ADB_CONTENT_OBSERVER);
            saveDevOptionDetails();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify target battery level value
     */
    private Timer mResetApp = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT_RESET_APP) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mResetApp.stop();
            TraceLog.log(Log.INFO, "TBMGEN3", "SSM_TEST Timer Expired");
            notifyStatus(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .GEOLOCATION));
            mTelematicSsRestoreapp.setRestoreApp((byte) SystemSettingServiceConstant.DEFAULT_INT_VALUE);
            mVehicleCpuComManager.sendCommand(
                    new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));
            showTbmErrorPopup();
            exitLog();
        }
    };
    /**
     * Member variable to hold the instance of Timer to update trailer view.
     */
    private Timer mTrailerViewCheckTimer = new Timer(SystemSettingServiceConstant
            .ACK_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTrailerViewCheckTimer.stop();
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TRAILER_TYPE,
                    getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE));
            notifyStatus(VsmServiceInterfaceConstants.Kind.TRAILER_TYPE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TRAILER_TYPE));
            exitLog();
        }
    };
    /**
     * Instance of Time Notification timer
     */
    private Timer mTimeNotificationTimer = new Timer(SystemSettingServiceConstant.ONE_MIN_TO_SEC
            * SystemSettingServiceConstant.SEC_TO_MILLI_SEC) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mTimeNotificationTimer.stop();
            sendPeriodicTimeNotification();
            mTimeNotificationTimer.start();
            exitLog();
        }
    };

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
                mLoggerInstance.warn(SystemSettingServiceLogId.POPUP_LISTENER_ERROR_STATUS,
                        e.getMessage());
            }

        }
    };
    /**
     * Member variable to hold the instance of Timer to close language update popup.
     */
    private Timer mLanguagePopupDelayTimer = new Timer(SystemSettingServiceConstant
            .MIN_POPUP_CLOSE_TIME) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mLanguagePopupDelayTimer.stop();
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANG_TIMER_TIMEOUT, mIsIpcResponseReceived);
            mPopupControlManager.cancelActivePopup();
            notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE_ACK,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.LANGUAGE));
            notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.LANGUAGE));
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANG_TIMER_TIMEOUT_POPUP_REMAINS,
                    new Integer[]{mReceiptNumber, mPopupFeatureId});
            exitLog();
        }
    };

    private Timer mLanguagePopupCancelTimer = new Timer() {
        @Override
        public void onTimerStopped() {
            mLanguagePopupCancelTimer.stop();
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANG_TIMER_TIMEOUT, mIsIpcResponseReceived);
            mPopupControlManager.cancelActivePopup();
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANG_TIMER_TIMEOUT_POPUP_REMAINS,
                    new Integer[]{mReceiptNumber, mPopupFeatureId});
        }
    };

    /**
     * Member variable to hold the instance of Timer to calculate Time Adjustment
     */
    private Timer mTimeAdjustmentTimer = new Timer() {
        @Override
        public void onTimerStopped() {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_TIME_ADJUSTMENT_TIMER_STOPPED,
                    getStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS));
            mTimeAdjustmentTimer.stop();
            sendTelematicTimeDate();
            if (SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.D_UV)
                    || SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)) {
                mTimeNotificationTimer.stop();
                mTimeNotificationTimer.start();
            }
            notifyDateTime();
            if (mSecureTime != null) {
                if (mSecureTime.length == 6) {
                    mSecureTime[4] = mSecureTime[4] + SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE;
                    mSecureTime[5] = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                }
            }
            if (!checkGpsEnabled()) {
                rtcTimeCorrectionByGpsTime();
            }

            mLoggerInstance.info(SystemSettingServiceLogId.SSM_TIMER_GNSS_CORRECTION_STATUS, mGnssCorrectionStatus);
            if (mGnssCorrectionStatus == SystemSettingServiceConstant.GNSS_CORRECTION_IN_PROGRESS) {
                mGpsTimeRetryTimer.stop();
                mGpsTimeRetryTimer.setTimeOut(SystemSettingServiceConstant.GPS_TIME_RETRY_TIMEOUT);
                mGpsTimeRetryTimer.start();
                mLoggerInstance.info(SystemSettingServiceLogId.SSM_TIMER_GNSS_GPS_RETRY_TIMER_STARTED);
            }
        }
    };

    /**
     * Member variable to hold the instance of Timer to retry GPS time when GNSS time correction is needed
     */
    private Timer mGpsTimeRetryTimer = new Timer() {
        @Override
        public void onTimerStopped() {
            mGpsTimeRetryTimer.stop();
            TraceLog.log(Log.INFO, "GPS_TIME", "mGpsTimeRetryTimer onTimerStopped() "
                    + "mGnssCorrectionStatus= " + mGnssCorrectionStatus);
            if (mGnssCorrectionStatus == SystemSettingServiceConstant.GNSS_CORRECTION_IN_PROGRESS) {
                mGnssCorrectionStatus = SystemSettingServiceConstant.GNSS_CORRECTION_COMPLETED;
                TraceLog.log(Log.INFO, "GPS_TIME",
                        "mGpsTimeRetryTimer onTimerStopped() call handleGpsTime()");
                handleGpsTime();
            }
        }
    };

    /**
     * Member variable to hold the instance of Timer to retry GPS time when GNSS time correction is needed
     */
    private Timer mGeoLocationTimer = new Timer(500) {
        @Override
        public void onTimerStopped() {
            mGeoLocationTimer.stop();
            TraceLog.log(Log.INFO, "GEO_LOCATION",
                    "mGeoLocationTimer onTimerStopped() mGeoLocationStatus : " + mGeoLocationStatus
                            + " mGeoLocationFetchCount : " + mGeoLocationFetchCount);
            getGeoLocationStatusFromSharePref();
        }
    };

    /**
     * Member variable to hold the instance of RTC Timer to calculate Time Adjustment
     */
    private Timer mRtcTimeAdjustmentTimer = new Timer() {
        @Override
        public void onTimerStopped() {
            mRtcTimeAdjustmentTimer.stop();
            if (SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.D_UV)
                    || SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)) {
                mTimeNotificationTimer.stop();
                sendTelematicTimeDate();
                mTimeNotificationTimer.start();
            } else if (SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)) {
                mTimeUpdaterWl.stop();
                sendTelematicTimeDate();
                mTimeUpdaterWl.start();
            } else if (mUtil.isDT25()) {
                mTimeUpdaterDT25.stop();
                sendTelematicTimeDate();
            } else {
                TraceLog.log(Log.INFO, "DATETIME", "Vehicle Model "
                        + SystemSettingsFormatter.getInstance().getVehicleModel());
            }
        }
    };

    /**
     * Member variable to update time every second for WL
     */
    private Timer mTimeUpdaterWl = new Timer(SystemSettingServiceConstant.SEC_TO_MILLI_SEC) {
        @Override
        public void onTimerStopped() {
            mTimeUpdaterWl.stop();
            sendTelematicTimeDate();
            mTimeUpdaterWl.start();
        }
    };

    /**
     * Member variable to update time every second for DT25
     */
    private Timer mTimeUpdaterDT25 = new Timer(SystemSettingServiceConstant.SEC_TO_MILLI_SEC) {
        @Override
        public void onTimerStopped() {
            mTimeUpdaterDT25.stop();
            sendTelematicTimeDate();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to show Abnormal Display Temperature
     */
    private Timer mAbnormalDisplayTempTimer = new Timer(SystemSettingServiceConstant.ABNORMAL_TEMP_TIMER_TIMEOUT) {
        @Override
        public void onTimerStopped() {
            entryLog();
            mAbnormalDisplayTempTimer.start();
            handleAbnormalTemperaturePopup();
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify FUEL_SAVER_DISPLAY_IN_CLUSTER value
     */
    public class FuelSaverDisplayTimer extends Timer {

        boolean mIsAccountChanged;
        int mFuelSaverDisplayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        public FuelSaverDisplayTimer(long runningTime) {
            super(runningTime);
        }

        public void setAccountChangedStatus(boolean isAccountChanged) {
            this.mIsAccountChanged = isAccountChanged;
        }

        @Override
        public void onTimerStart() {
            entryLog();
            mFuelSaverDisplayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER);
            if (!mIsAccountChanged) {
                onResponseTimeOver(mFuelSaverDisplayValue,
                        VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER);
            }
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFuelSaverDisplayTimer.stop();
            if (!mIsAccountChanged) {
                playRejectionTone(mFuelSaverDisplayValue,
                        VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER);
            }
            if (mFuelSaverinitialValue != mUtil.getPropertyValueMap()
                    .get(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)) {
                notifyStatus(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                                .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER));
            }
            exitLog();
        }

    }

    /**
     * Member variable to hold the instance of Timer used to notify PAM_ALERT_MODE value
     */
    private Timer mPamAlrmMainSettingsTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mPamAlrmMainSettingsValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPamAlrmMainSettingsValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_MODE);
            onResponseTimeOver(mPamAlrmMainSettingsValue, VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPamAlrmMainSettingsTimer.stop();
            playRejectionTone(mPamAlrmMainSettingsValue,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
            exitLog();
        }
    };
    /**
     * Member variable to hold the instance of Timer used to notify PAM_ALERT_SOUND_DISPLAY_MODE value
     */
    private Timer mPamAlertSoundDiplayTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mPamAlrmSoundDisplayValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPamAlrmSoundDisplayValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_SOUND_DISPLAY_MODE);
            onResponseTimeOver(mPamAlrmSoundDisplayValue, VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_SOUND_DISPLAY_MODE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPamAlertSoundDiplayTimer.stop();
            playRejectionTone(mPamAlrmSoundDisplayValue,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE));
            exitLog();
        }
    };


    private Timer mKeySensePamAlrmMainSettingsTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mKeySensePamAlertValue = VsmServiceInterfaceConstants.INVALID_VALUE;
        boolean mRejectionToneParkSenseMain;
        @Override
        public void onTimerStart() {
            entryLog();
            mRejectionToneParkSenseMain = isRejectionToneValid();
            mKeySensePamAlertValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_MODE);
            onResponseTimeOver(mKeySensePamAlertValue, VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeySensePamAlrmMainSettingsTimer.stop();
            if (!mRejectionToneParkSenseMain) {
                playRejectionTone(mKeySensePamAlertValue,
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Timer mKeySensePamAlrmMainSettingsTimer "
                        + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE));
            }
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify PAM_ALERT_VOLUME_SOUND value
     */
    private Timer mKeySensePamAlrmSoundMainSettingsTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mKeySensePamAlertSoundValue = VsmServiceInterfaceConstants.INVALID_VALUE;
        boolean mRejectionToneParkSenseSound;
        @Override
        public void onTimerStart() {
            entryLog();
            mRejectionToneParkSenseSound = isRejectionToneValid();
            mKeySensePamAlertSoundValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND);
            onResponseTimeOver(mKeySensePamAlertSoundValue, VsmServiceInterfaceConstants.Kind
                    .KEY_SENSE_PAM_ALERT_MODE_SOUND);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeySensePamAlrmSoundMainSettingsTimer.stop();
            if (!mRejectionToneParkSenseSound) {
                playRejectionTone(mKeySensePamAlertSoundValue,
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Timer mKeySensePamAlrmSoundMainSettingsTimer "
                        + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND));

            }
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND));
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify PAM_ALERT_FRONT_VOLUME value
     */
    private Timer mPamAlrmFrontTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mPamAlrmFrontValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPamAlrmFrontValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_FRONT_VOLUME);
            onResponseTimeOver(mPamAlrmFrontValue,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPamAlrmFrontTimer.stop();
            playRejectionTone(mPamAlrmFrontValue,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME));
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify PAM_ALERT_FRONT_VOLUME value
     */
    private Timer mKeyPamAlrmFrontTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mKeyPamAlrmFrontValue = VsmServiceInterfaceConstants.INVALID_VALUE;
        boolean mRejectionToneParkSenseFront;
        @Override
        public void onTimerStart() {
            entryLog();
            mRejectionToneParkSenseFront = isRejectionToneValid();
            mKeyPamAlrmFrontValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME);
            onResponseTimeOver(mKeyPamAlrmFrontValue,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeyPamAlrmFrontTimer.stop();
            if (!mRejectionToneParkSenseFront) {
                playRejectionTone(mKeyPamAlrmFrontValue,
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME);
            } else {

                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Timer mKeyPamAlrmFrontTimer "
                        + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME));
            }
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME));
            exitLog();
        }
    };


    /**
     * Member variable to hold the instance of Timer used to notify PAM_ALERT_REAR_VOLUME value
     */
    private Timer mPamAlrmRearTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mPamAlrmRearValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mPamAlrmRearValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_REAR_VOLUME);
            onResponseTimeOver(mPamAlrmRearValue,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mPamAlrmRearTimer.stop();
            playRejectionTone(mPamAlrmRearValue,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify KEY_SENSE_PAM_ALERT_REAR_VOLUME value
     */
    private Timer mKeySensePamAlrmRearTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mKeyPamAlrmRearValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        boolean mRejectionToneParkSense;
        @Override
        public void onTimerStart() {
            entryLog();
            mRejectionToneParkSense = isRejectionToneValid();
            mKeyPamAlrmRearValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME);
            onResponseTimeOver(mKeyPamAlrmRearValue,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mKeySensePamAlrmRearTimer.stop();
            if (!mRejectionToneParkSense) {
                playRejectionTone(mKeyPamAlrmRearValue,
                        VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Timer mKeySensePamAlrmRearTimer "
                        + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME));
            }
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME));
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Timer used to notify Language
     */
    public class LanguageTimer extends Timer {
        boolean mIsAccountChanged1;
        boolean mIsUserChangedLanguage;
        int mLanguageValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        public LanguageTimer(long runningTime) {
            super(runningTime);
        }

        public void setAccountChangedStatus(boolean isAccountChanged) {
            this.mIsAccountChanged1 = isAccountChanged;
        }

        public void setLanguageChangedMode(boolean isUserChangedLanguage) {
            this.mIsUserChangedLanguage = isUserChangedLanguage;
        }

        @Override
        public void onTimerStart() {
            entryLog();
            mLanguageValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.LANGUAGE);
            if (!mIsAccountChanged1 && mIsUserChangedLanguage) {
                onResponseTimeOver(mLanguageValue, VsmServiceInterfaceConstants.Kind.LANGUAGE);
            }
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mLanguageTimer.stop();
            if (!mIsAccountChanged1 && mIsUserChangedLanguage) {
                playRejectionTone(mLanguageValue, VsmServiceInterfaceConstants.Kind.LANGUAGE);
            }
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Timer Stopped PVM "
                    + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.LANGUAGE));
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.LANGUAGE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                            .LANGUAGE));
            exitLog();
        }
    }

    /**
     * Member variable to hold the instance of Timer used to notify FORWARD_CAMERA_GUIDELINES value
     */
    private Timer mFrwdCameraGuidelinesTimer = new Timer(SystemSettingServiceConstant.ACK_TIMEOUT) {
        int mFrwdCameraGuidelinesValue = VsmServiceInterfaceConstants.INVALID_VALUE;

        @Override
        public void onTimerStart() {
            entryLog();
            mFrwdCameraGuidelinesValue = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                    .Kind.FORWARD_CAMERA_GUIDELINES);
            onResponseTimeOver(mFrwdCameraGuidelinesValue,
                    VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES);
            exitLog();
        }

        @Override
        public void onTimerStopped() {
            entryLog();
            mFrwdCameraGuidelinesTimer.stop();
            TraceLog.log(Log.INFO, "SystemSettingsManager:", "onTimerStopped(): notify camera guideline :"
                    + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES));
            playRejectionTone(mFrwdCameraGuidelinesValue,
                    VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES);
            notifyStatus(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES));
            exitLog();
        }
    };


    /**
     * Member variable to store instance of Cpu Com Service Listener.
     * Instance of RemoteCallbackList
     */
    private ICpuComServiceListener mCpuComServiceListener = new ICpuComServiceListener.Stub() {
        @Override
        public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {

            entryLog();
            AbstractCommand command = new AbstractCommand(cpuCommand);
            TraceLog.log(Log.INFO, "Vcpu command", "command" + command.getCmd() + " " + command.getSubCmd());
            if (command.getCmd() == VCpuCommands.CMD_SYSTEM_SETTING) {

                if (mUtil.isPNetArchitecture()) {
                    switch (command.getSubCmd()) {
                        case VCpuCommands.SUBCMD_CBC_I4_STATUS_NOTIFICATION:
                            checkWorkingStatusForPNet(command.getData());
                            break;

                        case VCpuCommands.SUBCMD_DISPLAY_MODE_GET_RESPONSE:
                            setDisplayModeData(command.getData());
                            break;

                        case VCpuCommands.SUBCMD_INTERACTION_STATUS_CHANGE_NOTIFICATION:
                            TraceLog.log(Log.INFO, "DATETIME", "StartUp Time Initialization"
                                    + Arrays.toString(command.data));
                            setInteractionCommand(command.getData());
                            pnetDateTimeNotification(command.getData());
                            checkWorkingStatusForBev(command.getData());
                            break;

                        default:
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "Unhandled  command" + command.getCmd() + command.getSubCmd());
                            mLoggerInstance.warn(
                                    SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_UNHANDLE_VFUN_SUB_COMMAND,
                                    command.getSubCmd());
                            break;
                    }
                } else {
                    switch (command.getSubCmd()) {

                        case VCpuCommands.SUBCMD_DISPLAY_MODE_GET_RESPONSE:
                            setDisplayModeData(command.getData());
                            break;

                        case VCpuCommands.SUBCMD_BH_BCM1_STATUS_NOTIFICATION:
                            if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {
                                if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.TORO
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.STRADA) {
                                    checkWorkingStatus(command.getData());
                                }
                            } else {
                                mLoggerInstance.warn(SystemSettingServiceLogId
                                        .SYSTEM_SETTING_BH_BCM1_PROXI_VEHICLE_MODEL_NULL);
                            }
                            break;

                        case VCpuCommands.SUBCMD_BH_BCM2_STATUS_NOTIFICATION:
                            if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {
                                if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.PROMASTER
                                        || mUtil.isDT25()) {
                                    checkWorkingStatusForWl(command.getData());
                                }
                            } else {
                                mLoggerInstance.warn(SystemSettingServiceLogId
                                        .SYSTEM_SETTING_BH_BCM2_PROXI_VEHICLE_MODEL_NULL);
                            }
                            break;

                        case VCpuCommands.SUBCMD_DATE_TIME_STATUS_NOTIFICATION:
                            receiveIpcTime(command.getData());
                            break;

                        case VCpuCommands.SUBCMD_INTERACTION_STATUS_CHANGE_NOTIFICATION:
                            setInteractionCommand(command.getData());
                            checkWorkingStatusIpc(command.getData());
                            if (mPropertyValueMap.containsKey(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)) {
                                if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.BEV
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.TIPO
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.B_UV
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                                        || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                                    checkWorkingStatusForBev(command.getData());
                                } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                                        == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE) {
                                    //wlDateTimeNotification(command.getData());

                                } else {
                                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                            "SUBCMD_INTERACTION_STATUS_CHANGE_NOTIFICATION");
                                }
                            } else {
                                mLoggerInstance.warn(SystemSettingServiceLogId
                                        .SYSTEM_SETTING_INTERACTION_STATUS_CHANGE_PROXI_VEHICLE_MODEL_NULL);
                            }
                            break;

                        default:
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "Unhandled  command" + command.getCmd() + command.getSubCmd());
                            mLoggerInstance.warn(
                                    SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_UNHANDLE_VFUN_SUB_COMMAND,
                                    command.getSubCmd());
                            break;
                    }
                }
            } else if (command.getCmd() == VCpuCommands.CMD_VEHICLE_INFO) {
                if (command.getSubCmd() == VCpuCommands.SUBCMD_DAY_NIGHT_MODE_CHANGE_NOTIFICATION) {
                    setVehicleInfoStatus(command.getData());
                }
            } else if (command.getCmd() == VCpuCommands.CMD_TIME_DATE) {
                if (command.getSubCmd() == VCpuCommands.SUBCMD_OUTSIDE_RTC_GET_RESPONSE) {
                    rtcGetResponse(command.getData());
                    TraceLog.log(Log.INFO, "DATETIME", "GET OUTSIDE_RTC RESPONSE");
                }
            } else if (command.getCmd() == VCpuCommands.CMD_VFUNC) {

                if (mUtil.isPNetArchitecture()) {
                    if (command.getSubCmd() == VCpuCommands.SUBCMD_GW_C_I3_STATUS_NOTIFICATION) {
                        setSettingCommandGwcI3StatusNotification(command.getData());
                    } else if (command.getSubCmd() == VCpuCommands.SUB_CMD_GW_C_I2_STATUS_NOTIFICATION) {
                        setSettingCommandGwcI2StatusNotification(command.getData());
                    } else if (command.getSubCmd() == VCpuCommands.SUBCMD_GW_LIN_C_I2_STATUS_NOTIFICATION) {
                        setSettingCommandGwlinCI2StatusNotification(command.getData());
                    } else if (command.getSubCmd() == VCpuCommands.SUB_CMD_PTS_CHIME_STAT_STATUS_NOTIFICATION) {
                        setSettingCommandPtsStatusNotification(command.getData());
                    } else {
                        TraceLog.log(Log.INFO, "DATETIME", "sub command " + command.getSubCmd());
                    }

                } else {
                    if (command.getSubCmd() == VCpuCommands.CMD_TBM_RESET_NOTIFICATION
                            && ((mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                            == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE)
                            || mUtil.isDT25())) {
                        setVehicleServiceSetupCommandwl(command.getData());
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "NOT EXPECTED COMMAND CMD_VFUNC");
                    }
                }
            } else if (command.getCmd() == VCpuCommands.CMD_VFUNC_SERVICE) {
                if (command.getSubCmd() == VCpuCommands.SUBCMD_BATTERY_RESET_REPLY) {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Battery Reset Reply : "
                            + command.getData()[SystemSettingServiceConstant.INITIAL_VALUE]);
                } else if (command.getSubCmd() == VCpuCommands.CMD_TELEMATIC_SERVICE_SETUP_NOTIFICATION) {
                    setVehicleServiceSetupCommand(command.getData());
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "NOT EXPECTED COMMAND CMD_VFUNC_SERVICE");
                }
            } else if (command.getCmd() == VCpuCommands.CMD_STATUS_TBM_REQUEST) {
                if (command.getSubCmd() == VCpuCommands.SUBCMD_STATUS_TBM_RESPONSE
                        || command.getSubCmd() == VCpuCommands.SUBCMD_STATUS_TBM_RESPONSE_WL) {
                    setStatusTbmCommand(command.getData());
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "NOT EXPECTED COMMAND CMD_VFUNC");
                }
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_SYS_SETTING_UNHANDLE_COMMAND,
                        command.getCmd());
            }
            exitLog();
        }
    };

    /**
     * Member variable to store instance of Cpu Com Service Error Listener.
     */
    private ICpuComServiceErrorListener mCpuComServiceErrorListener = new
            ICpuComServiceErrorListener.Stub() {
            @Override
                public void onError(int i, CpuCommand cpuCommand) throws RemoteException {
                notifyStatus(SysInterfaceConstant.Kind.UNITS_ERR, SysInterfaceConstant.INITIAL_VALUE);
            }
        };

    /**
     * @brief Callback to receive popup change events
     * @param displayStatus : Popup display status
     * @param extInfo :Ext info status

     */
    private PrivacyListener mPrivacyListener = new PrivacyListener() {
        @Override
        public void onStateChanged(int displayStatus, int extInfo) {
            TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                    "Privacylistener Geolocation popup " + "status changed : " + displayStatus);
            mLoggerInstance.info(SystemSettingServiceLogId.STATUSBAR_SUPPORT_PRIVACY_LISTENER, displayStatus);
            if (displayStatus == SystemSettingServiceConstant.StatusBarPopupDisplayStatus.DISPLAY_STATUS_REMAIN
                    || displayStatus == SystemSettingServiceConstant.StatusBarPopupDisplayStatus
                    .DISPLAY_STATUS_DISPOSE) {
                mIsmManager.geolocationPopupStatusChanged(EGeolocationPopupStatus.HIDE);
            } else if (displayStatus == SystemSettingServiceConstant.StatusBarPopupDisplayStatus
                    .DISPLAY_STATUS_SHOW && !mIsScreenOff) {
                mIsmManager.geolocationPopupStatusChanged(EGeolocationPopupStatus.SHOW);
            } else {
                TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                        "onStateChanged Geolocation popup display status show not handled "
                                + displayStatus);
            }
        }
    };

    /**
     * @brief Listener class for notifying aidl broadcast from infotainment service.
    This will notify screen off / on notifications.
     */
    private IAvailabilityChangeListener mAvailabilityChangeListener = new IAvailabilityChangeListener
            .Stub() {
        /**
         * @brief Listener method for getting screen on / off notifications.
         * @param     eAvailabilityType : Key event type.
         * @param     action : Key action.
         * @exception RemoteException : Throws when binder remote-invocation fails.
         */
        @Override
        public void onAvailabilityChange(EAvailabilityType eAvailabilityType, boolean action)
                throws RemoteException {
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.EXT_INPUT_LISTENER_AVAILABILITY_CHANGE, action);
            if (eAvailabilityType == EAvailabilityType.ScreenOnOff) {
                if (action) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.SCREEN_ON_OFF,
                            VsmServiceInterfaceConstants.ScreenStatus.ON);
                    mIsScreenOff = false;
                    TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG, "Screen is ON");
                    handleGeolocationPopup();
                } else {
                    mIsScreenOff = true;
                    TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG, "Screen is OFF");
                    notifyStatus(VsmServiceInterfaceConstants.Kind.SCREEN_ON_OFF,
                            VsmServiceInterfaceConstants.ScreenStatus.OFF);
                }
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.EXT_INPUT_KEY_HANDLER_NULL);
                TraceLog.log("External input key handler is null");

            }
            exitLog();
        }
    };

    /**
     * @brief Member variable to store instance of IAbnormalDisplayTempPopupStatus Listener
     */
    private IAbnormalDisplayTempPopupStatusListener mIAbnormalDisplayTempPopupStatusListener =
            new IAbnormalDisplayTempPopupStatusListener.Stub() {
            @Override
                public void abnormalDisplayTemperaturePopupStatusChanged(EDisplayTempPopupStatus
                eDisplayTempPopupStatus) throws RemoteException {
                entryLog();
                mDisplayTempPopupStatus = eDisplayTempPopupStatus;
                handleAbnormalTemperaturePopup();

                if (!mAbnormalDisplayTempTimer.isRunning()) {
                    mAbnormalDisplayTempTimer.start();
                }
                mLoggerInstance.info(SystemSettingServiceLogId.ISM_ABNORMAL_DISPLAY_TEMP_STATUS_CHANGED,
                            mDisplayTempPopupStatus.toString());
                exitLog();
            }
        };

    /**
     * @brief Listener class for notifying aidl broadcast from ISM service.
     *     This will notify Full HMI displayed notification.
     */
    private IFullHmiDisplayStatusListener mFullHmiDisplayStatusListener = new IFullHmiDisplayStatusListener.Stub() {
        @Override
        public void fullHmiDisplayed(boolean status) throws RemoteException {
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.ISM_FULL_DISPLAY_HMI_STATUS_CHANGED, status);
            mIsFullHmiDisplayed = status;
            handleGeolocationPopup();
            exitLog();
        }
    };

    /**
     * @brief Member variable for the instance Radio Off Delay value change listener.
     */
    private IRadioOffDelayListener mRadioOffDelayListener = new IRadioOffDelayListener
            .Stub() {
        @Override
        public void onDelayValueChange(int value) throws RemoteException {
            if (mUtil.isPNetArchitecture()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY,
                        value);
            }
        }
    };

    /**
     * @brief Listener class for notifying aidl broadcast from ISM service.
     *     This will notify Full HMI displayed notification.
     */
    private ISystemStateListener mSystemStateListener = new ISystemStateListener.Stub() {
        @Override
        public void onSystemStateChange(ESystemState eSystemState) throws RemoteException {
            mLoggerInstance.info(SystemSettingServiceLogId.ISM_SYSTEM_STATE_CHANGED, eSystemState.name());
            mSystemState = eSystemState;
            handleGeolocationPopup();
        }
    };


    /**
     * Member variable to store instance Popup Listener.
     */
    private ExtPopupNotificationListener mPopuplistener = new ExtPopupNotificationListener() {
        @Override
        public PopupListItemViewInfo onListViewGetView(int position, int receiptNumber, int resourceId) {
            return null;
        }

        @Override
        public void onStateChanged(int displayStatus, int extInfo, int receiptNumber) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "inside the pop up listner");
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_POPUP_RECEIVED_SERVICE_DETAIL,
                    new Integer[]{displayStatus, extInfo, receiptNumber, mReceiptNumber, mPopupFeatureId});
            if (displayStatus == SystemSettingServiceConstant.DISPLAY_STATUS_DISPOSE) {
                mReceiptNumber = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                mPopupFeatureId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;

                mPopupControlManager.removeIdFromMap(receiptNumber);
            }

            TraceLog.log(mPopUpService, "onStateChanged: displayStatus " + displayStatus
                    + " extInfo  " + extInfo + " receiptNumber " + receiptNumber);

        }

        @Override
        public void onSeekBarProgressChanged(int progress, int receiptNumber, int resourceId) {
            TraceLog.log(mPopUpService, "onSeekBarProgressChanged: progress " + progress
                    + " receiptNumber  " + receiptNumber + " resourceId " + resourceId);
        }
    };

    /**
     * Instance of IIpcInterfaceManagerListener.
     */
    private IIpcInterfaceManagerListener mIpcInterfaceManagerListener = new IIpcInterfaceManagerListener() {

        @Override
        public void notifyData(int kind, int value) {
            Integer[] kindValue = new Integer[]{kind, value};
            mLoggerInstance.info(SystemSettingServiceLogId.SSS_SERVICE_IPC_NOTIFY_STATUS, kindValue);
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            if (mUtil.isTelematicResponse(kind) && value != SystemSettingServiceConstant.INVALID_INT_VALUE) {
                if (kind == VsmServiceInterfaceConstants.Kind.PROXIMITY_WU) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PROXIMITY_WU, value);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PROXIMITY_WU_VALUE,
                            value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                            != VsmServiceInterfaceConstants.VehicleModel.COMPASS
                            && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                            != VsmServiceInterfaceConstants.VehicleModel.D_UV) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, value);
                        notifyStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, value);
                        notifyStatus(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER, value);
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants
                                        .Kind.DISPLAY_PHONE_REPETITION, value);
                        setDisplayPhoneRepetition(value);
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PHONE_REPETITION_VALUE,
                                value);
                    }
                } else if (kind == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN, value);
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                            value);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_NAVIGATION_REPETITION_VALUE,
                            value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                    if (mUtil.isDT25() && mUtil.isProfileSettingsFromCloud(kind)
                            && PersonalAccountConnectedProfileManager.getInstance()
                            .isFromPersonalAccountCloudProfile()) {
                        PersonalAccountConnectedProfileManager.getInstance()
                                .notifySettingValueDatabaseUpdate(kind, value);
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, value);
                        notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, value);
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                value);
                    }
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_LANGUAGE,
                            value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24) {

                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_TIME_FORMAT,
                            value);
                    if (value == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        value = VsmServiceConstants.HourModeId.HOUR_12;
                    } else if (value == SystemSettingServiceConstant.INITIAL_VALUE) {
                        value = VsmServiceConstants.HourModeId.HOUR_24;
                    } else {
                        Log.d("NOTIFYDATA", "TimeFormat NOT EXPECTED VALUE");
                    }

                    if (mUtil.isDT25() && mUtil.isProfileSettingsFromCloud(kind)
                            && PersonalAccountConnectedProfileManager.getInstance()
                            .isFromPersonalAccountCloudProfile()) {
                        PersonalAccountConnectedProfileManager.getInstance()
                                .notifySettingValueDatabaseUpdate(kind, value);
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                                value);
                        notifyStatus(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                                mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                                value);
                    }
                    mLoggerInstance.info(SystemSettingServiceLogId.SSM_NOTIFY_STATUS_CONVERTED_TIME_FORMAT,
                            value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE) {
                    mUtil.setPamAlertVolume(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                            mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                            mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PAM_ALERT_MODE,
                            mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
                } else if (kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME) {
                    int pamValue = value;
                    if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                        pamValue = mUtil.setPamAlertFrontVolume(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_FRONT_VOLUME, value);
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME, value);
                    }
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME, pamValue);
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                            pamValue);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PAM_ALERT_FRONT_VOLUME,
                            pamValue);
                } else if (kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME) {
                    int pamValue = value;
                    if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                        pamValue = mUtil.setPamAlertRearVolume(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_REAR_VOLUME, value);
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME, value);
                    }
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME, pamValue);
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                            pamValue);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PAM_ALERT_REAR_VOLUME,
                            pamValue);
                } else if (kind == VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION, value);
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION,
                            value);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_AUDIO_REPETITION,
                            value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.PHONE_REPETITION) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PHONE_REPETITION, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PHONE_REPETITION, value);
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.PHONE_REPETITION,
                            value);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PHONE_REPETITION,
                            value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.SETTING_ERR_POPUP) {
                    PopupControlManager.getInstance().cancelActivePopup();
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_SETTING_ERR_POPUP,
                            value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE, value);
                    TraceLog.log(Log.WARN, SystemSettingServiceConstant.TAG,
                            "SYSTEM_SETTING_RECEIVED_ACTIVE_PARK_MODE ");
                } else if (kind == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME, value);
                } else if (kind == VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER) {
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, value);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, value);
                    mSettingData.setFuelSaver((byte) value);
                    mPersonalAccountManager.insertDataIntoDb(
                            VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, value);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "NOTIFY DATA : " + kind);
                }
            }

        }

        @Override
        public void notifyData(int kind, byte[] value) {
            entryLog();
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_IPC_NOTIFY_ALL_STATUS_KIND, kind);
            TraceLog.log(SystemSettingServiceConstant.TAG,
                    " IPC notifyData kind " + kind + " value " + mUtil.byteArrayToHex(value));
            if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS) {
                setSettingCommand(value);
            } else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL) {
                setSettingCommandWl(value);
            }  else if (kind == IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23) {
                setSettingWl23Command(value);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "notify Telematic Data " + kind);
            }
            exitLog();
        }
    };

    /**
     * Member variable to hold the instance of Power Service
     */
    private IVehiclePowerServiceListener mVehiclePowerServiceListener = new
            IVehiclePowerServiceListener.Stub() {
            /**
             * Receive APP_START_COLDBOOT notification
             */
            @Override
                public void onAppStart() {
                entryLog();
                TraceLog.log(SystemSettingServiceConstant.TAG, "onAppStart");
                mLoggerInstance.info(SystemSettingServiceLogId.ON_APP_START);
                Log.d("VPS", "onAppStart");
                mOnAppStopReceived = false;
                mIsGeolocationPopupShown = false;
                getCpuComNotification();
                setDevOptionOnStart();
                mGnssCorrectionStatus = SystemSettingServiceConstant.GNSS_CORRECTION_IN_PROGRESS;
                handleGpsEnabled(false);
                FeatureSetServiceManager.getInstance()
                        .requestVsmFeaturesAvailability();
                handleAbnormalTemperaturePopup();

                if (mContext != null) {
                    SharedPreferences pref = mContext.getSharedPreferences(SysInterfaceConstant.SYSTEM_SETTINGS, 0);
                    if (pref != null) {
                        int sThemeMode = pref.getInt(SysInterfaceConstant.THEME_MODE,
                                SysInterfaceConstant.ThemeMode.AUTO);
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "onAppStart sThemeMode " + sThemeMode);
                        ThemeManager.getInstance().setThemeMode(sThemeMode);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "onAppStart pref null ");

                    }

                    mVsmServiceInterfaceManager.bindService(mContext);
                    DeviceControlManager.getInstance().bindService(mContext);
                    MediaSettingManager.getInstance().bindService(mContext);
                    PhoneControlManager.getInstance().bindPhoneService(mContext);
                    NormalRvcServiceManager.getInstance().bindNormalRvcService(mContext);
                    if (!mUtil.isPNetArchitecture()) {
                        mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
                        mIpcInterfaceManager.bindIpcManagerService(mContext);
                    }
                    mSamManager.resetLastSeqId();
                    mSamManager.registerSamListener();
                    mLocaionTracker.registerGnssStatus();
                    mLocaionTracker.setGpsTime(false);
                    mContext.getContentResolver().registerContentObserver(mDevelopmentSettingEnabled, false,
                            mDevelopmentSettingObserver);
                    mContext.getContentResolver().registerContentObserver(mAdbEnabled, false,
                            mAdbObserver);
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId.SYS_ON_APP_START_BIND_OTHER_SERVICE,
                            "Context is null, binding services unsuccessful");
                }

                mVehiclePwrManager.notifyStartComplete();
                AppManager.getInstance().registerSeconAppListerner();
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                        "onAppStart : " + SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY);
                notifyStatus(SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY,
                        SysInterfaceConstant.INITIAL_VALUE);
                NormalRvcServiceManager.getInstance().setConnectionStatus(true);
                if (ThemeManager.getInstance().getAllThemesForVehicleModel(SystemSettingsFormatter.getInstance()
                                .getVehicleModel(), getPropertyValueMap().get(VsmServiceInterfaceConstants
                        .Kind.PROXI_BRAND_CONFIGURATION_2)).size() > SysInterfaceConstant.INITIAL_VALUE) {
                    MeaaTheme activeTheme = ThemeManager.getInstance().getActiveTheme();
                    if (activeTheme != null) {
                        mVehicleCpuComManager.sendCommand(new ThemeSpecialPackageVehicleSettingRequest(activeTheme));
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SET_THEME_ONAPPSTART,
                                activeTheme.getName());

                    }
                }
                Log.d("SYS_APP_TIME", "onAppSatrt() mIsSetContextReceived="
                        + mIsSetContextReceived + ",mVehicleTimeSet=" + mVehicleTimeSet);
                if (mIsSetContextReceived && !mVehicleTimeSet) {
                    handleGpsState(true);
                    mIsSetContextReceived = false;
                }

                Log.d("SYS_APP", "onAppSatrt() send geolocation cmd..");
            sendGeolocationCmd();
            exitLog();
        }

            /**
             * Receive APP_RESTART notification
             */
            @Override
                public void onAppRestart() {
                entryLog();
                TraceLog.log(SystemSettingServiceConstant.TAG, "onAppRestart");
                mLoggerInstance.info(SystemSettingServiceLogId.ON_APP_RESTART);
                Log.d("VPS", "onAppRestart");
                mOnAppStopReceived = false;
                getCpuComNotification();
                mSamManager.registerSamListener();
                setDevOptionOnStart();
                mGnssCorrectionStatus = SystemSettingServiceConstant.GNSS_CORRECTION_IN_PROGRESS;
                handleGpsEnabled(false);
                FeatureSetServiceManager.getInstance()
                        .requestVsmFeaturesAvailability();
                mLocaionTracker.registerGnssStatus();
                mLocaionTracker.setGpsTime(false);
                handleAbnormalTemperaturePopup();
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                        "onAppRestart : " + SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY);
                notifyStatus(SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY,
                        SysInterfaceConstant.INITIAL_VALUE);
                mVehiclePwrManager.notifyRestartComplete();
                Log.d("SSM", "notifyRestartCompleted");
                AppManager.getInstance().registerSeconAppListerner();
                MediaSettingManager.getInstance().getAllVolumeLevel();
                if (mContext != null) {
                    SharedPreferences pref = mContext.getSharedPreferences(SysInterfaceConstant.SYSTEM_SETTINGS, 0);
                    if (pref != null) {
                        int sThemeMode = pref.getInt(SysInterfaceConstant.THEME_MODE,
                                SysInterfaceConstant.ThemeMode.AUTO);
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "onAppRestart sThemeMode " + sThemeMode);
                        ThemeManager.getInstance().setThemeMode(sThemeMode);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "onAppRestart pref null ");

                    }
                    mContext.getContentResolver().registerContentObserver(mDevelopmentSettingEnabled, true,
                            mDevelopmentSettingObserver);
                    mContext.getContentResolver().registerContentObserver(mAdbEnabled, true,
                            mAdbObserver);
                    if (ThemeManager.getInstance().getAllThemesForVehicleModel(
                            SystemSettingsFormatter.getInstance().getVehicleModel(),
                            getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                    .PROXI_BRAND_CONFIGURATION_2)).size() > SysInterfaceConstant.INITIAL_VALUE) {
                        MeaaTheme activeTheme = ThemeManager.getInstance().getActiveTheme();

                        if (activeTheme != null) {
                            mVehicleCpuComManager.sendCommand(
                                    new ThemeSpecialPackageVehicleSettingRequest(activeTheme));
                            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SET_THEME_ONRESTARTSTART,
                                    activeTheme.getName());

                        }
                    }

                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId.SYS_ON_APP_START_BIND_OTHER_SERVICE,
                            "Context is null, binding services unsuccessful");
                }
                exitLog();
            }

        /**
         * Receive APP_STOP notification
         */
        @Override
        public void onAppStop() {
            entryLog();
            TraceLog.log(SystemSettingServiceConstant.TAG, "onAppStop");
            mLoggerInstance.info(SystemSettingServiceLogId.ON_APP_STOP);
            Log.d("VPS", "onAppStop");
            mOnAppStopReceived = true;
            mCheckIpcResponse = false;
            mRtcDiffTimeCalculated = false;
            mVehicleTimeSet = false;
            mCheckOutSideRtcResponse = false;
            mInitialDateTimeIsSet = false;
            mInitialTimeVisibilityIsSet = false;
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION,
                    SystemSettingServiceConstant.INITIAL_VALUE);

            if (mGpsTimeRetryTimer.isRunning()) {
                mGpsTimeRetryTimer.stop();
                TraceLog.log(Log.INFO, "GPS_TIME", "onAppStop mGpsTimeRetryTimer cancelled");
            }

            if (!(android.os.Build.TYPE.equals("userdebug"))) {
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0);
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.ADB_ENABLED, 0);
                mLoggerInstance.info(SystemSettingServiceLogId.ON_APP_STOP,
                        "ADB enable and Developer option were 0");
            }
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                    "unsubscribeLocationUpdates : " + SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY);
            mSamManager.terminateSamListener();
            mLocaionTracker.unsubscribeLocationUpdates();
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                    "unregisterGnssStatus : " + SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY);
            mLocaionTracker.unregisterGnssStatus();
            AppManager.getInstance()
                    .setAppManagerNotificationReceivedStatus(SystemSettingServiceConstant
                            .DEFAULT_PHONE_VALUE_FALSE);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                    "unregisterSeconAppListerner : " + SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY);
            AppManager.getInstance().unregisterSeconAppListerner();
            if (mContext != null) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                        "unregisterContentObserver : " + SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY);
                mContext.getContentResolver().unregisterContentObserver(mDevelopmentSettingObserver);
                mContext.getContentResolver().unregisterContentObserver(mAdbObserver);
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYS_ON_APP_START_BIND_OTHER_SERVICE,
                        "Context is null, binding services unsuccessful");
            }
            mVehiclePwrManager.stopProcessingComplete();
            exitLog();
        }

            /**
             * Receive APP_RESUME notification
             */
            @Override
            public void onAppResume() {
                entryLog();
                TraceLog.log(SystemSettingServiceConstant.TAG, " onAppResume");
                mLoggerInstance.info(SystemSettingServiceLogId.ON_APP_RESUME);
                Log.d("VPS", "onAppResume");
                mOnAppStopReceived = false;
                mIsGeolocationPopupShown = false;
                getCpuComNotification();
                setDevOptionOnStart();
                if (!mUtil.isPNetArchitecture()) {
                    mGnssCorrectionStatus = SystemSettingServiceConstant.GNSS_CORRECTION_IN_PROGRESS;
                    handleGpsEnabled(false);
                    handleGeolocationPopup();
                    mLocaionTracker.registerGnssStatus();
                    mLocaionTracker.setGpsTime(false);
                }
                mSamManager.registerSamListener();
                handleAbnormalTemperaturePopup();
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_NOTIFY_KIND,
                        "onAppResume : " + SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY);
                notifyStatus(SysInterfaceConstant.Kind.SYSTEM_SETTING_SERVICE_READY,
                        SysInterfaceConstant.INITIAL_VALUE);
                mVehiclePwrManager.notifyResumeComplete();
                Log.d("SSM", "notifyResumeCompleted");
                AppManager.getInstance().registerSeconAppListerner();
                MediaSettingManager.getInstance().getAllVolumeLevel();
                if (mContext != null) {
                    SharedPreferences pref = mContext.getSharedPreferences(SysInterfaceConstant.SYSTEM_SETTINGS, 0);
                    if (pref != null) {
                        int sThemeMode = pref.getInt(SysInterfaceConstant.THEME_MODE,
                                SysInterfaceConstant.ThemeMode.AUTO);
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "onAppResume sThemeMode " + sThemeMode);
                        ThemeManager.getInstance().setThemeMode(sThemeMode);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "onAppResume pref null ");

                    }
                    mContext.getContentResolver().registerContentObserver(mDevelopmentSettingEnabled, false,
                            mDevelopmentSettingObserver);
                    mContext.getContentResolver().registerContentObserver(mAdbEnabled, false,
                            mAdbObserver);
                    if (ThemeManager.getInstance().getAllThemesForVehicleModel(
                            SystemSettingsFormatter.getInstance().getVehicleModel(),
                            getPropertyValueMap().get(VsmServiceInterfaceConstants
                                    .Kind.PROXI_BRAND_CONFIGURATION_2)).size() > SysInterfaceConstant.INITIAL_VALUE) {
                        MeaaTheme activeTheme = ThemeManager.getInstance().getActiveTheme();

                        if (activeTheme != null) {
                            mVehicleCpuComManager.sendCommand(
                                    new ThemeSpecialPackageVehicleSettingRequest(activeTheme));
                            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SET_THEME_ONRESUME,
                                    activeTheme.getName());
                        } else {
                            TraceLog.log(Log.INFO, "THEME_SPECIAL_PACKAGE",
                                    " Account load activeTheme null - ");
                        }
                    }
                } else {
                    mLoggerInstance.warn(SystemSettingServiceLogId.SYS_ON_APP_START_BIND_OTHER_SERVICE,
                            "Context is null, binding services unsuccessful");
                }
                exitLog();
            }
        };

    /**
     * Member variable to store instance of DDService Listener.
     */
    private IJudgmentListener mJudgmentListener = new IJudgmentListener.Stub() {
        @Override
        public void onStateChanged(EJudgmentType ejudgmentType, ERestrictionState erestrictionState)
                throws RemoteException {
            int status = (erestrictionState.equals(ERestrictionState.RESTRICTED))
                    ? VsmServiceInterfaceConstants.JudgmentState.RESTRICTED :
                    VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
            mLoggerInstance.warn(SystemSettingServiceLogId.DRIVER_DISTRACTION_JUDGEMENT, "mReceipNum:"
                    + mReceiptNumber + " mPopupFeatureId:"
                    + mPopupFeatureId + " mPopUpId:" + mPopUpId);

            if (ejudgmentType.equals(EJudgmentType.Type3)) {
                mLoggerInstance.warn(SystemSettingServiceLogId.DRIVER_DISTRACTION_JUDGEMENT3, status);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3, status);

                if (mReceiptNumber != SystemSettingServiceConstant.DEFAULT_INT_VALUE
                        && (mPopupFeatureId == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                        || mPopupFeatureId == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI)) {
                    mPopupControlManager.cancel(mReceiptNumber, false);
                    mReceiptNumber = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                    mPopupFeatureId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                }

            } else if (ejudgmentType.equals(EJudgmentType.Type4)) {
                mLoggerInstance.warn(SystemSettingServiceLogId.DRIVER_DISTRACTION_JUDGEMENT4, status);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4, status);

                if (mReceiptNumber != SystemSettingServiceConstant.DEFAULT_INT_VALUE
                        && (mPopupFeatureId == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION)) {
                    mPopupControlManager.cancel(mReceiptNumber, false);
                    mReceiptNumber = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                    mPopupFeatureId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                } else if (mReceiptNumber != SystemSettingServiceConstant.DEFAULT_INT_VALUE
                        && (mPopUpId == SystemSettingServiceConstant.PopUpId.RESTORE_APP_PROGRESS
                        || mPopUpId == SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS
                        || mPopUpId == SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS_CONFIRMATION
                        || mPopUpId == SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS_SUCCESS)) {
                    mPopupControlManager.cancel(mReceiptNumber, false);
                    mReceiptNumber = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                    mPopupFeatureId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Wrong popup...! ");
                }
            } else if (ejudgmentType.equals(EJudgmentType.Type1)) {
                mLoggerInstance.warn(SystemSettingServiceLogId.DRIVER_DISTRACTION_JUDGEMENT1, status);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                        .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1, status);

                if (mReceiptNumber != SystemSettingServiceConstant.DEFAULT_INT_VALUE
                        && (mPopupFeatureId == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION)) {
                    mPopupControlManager.cancel(mReceiptNumber, false);
                    mReceiptNumber = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                    mPopupFeatureId = SystemSettingServiceConstant.DEFAULT_INT_VALUE;
                }
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "DRIVER DISTRACTION : " + ejudgmentType);
            }

        }
    };

    /**
     * Member variable for IConnectionManagementServiceCallback.
     */
    private IConnectionManagementServiceCallback mCmsCallbak = new IConnectionManagementServiceCallback.Stub() {
        @Override
        public void onFinish(int i) throws RemoteException {

            String popUpTitle = "";
            String popUpContent = "";

            try {
                Thread.sleep(300);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                e.printStackTrace();
            }
            popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.RESET_WIFI_PROJECTION_SUCCESS_CONTENT);

            showPopup(SystemSettingServiceConstant.PopUpId.RESET_WIFI_PASSWORD_PROJECTION_SUCCESS, popUpTitle,
                    popUpContent, SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                    SystemSettingServiceConstant.POPUP_TIMEOUT, SystemSettingServiceConstant.INITIAL_VALUE);
            playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_3);


        }
    };

    /**
     * Default constructor
     */
    private SystemSettingManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);
        mIpcInterfaceManager = IpcInterfaceManager.getInstance();
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                VsmServiceInterfaceConstants.VehicleModel.TORO);
    }

    /**
     * Method to update market area to vcpu.
     * @param marketArea : marketArea.
     */
    public void updateMarketAreaConfigurationToVcpu(int marketArea) {
        entryLog();
        log(Log.INFO, SystemSettingServiceConstant.TAG, "updateMarketAreaConfigurationToVcpu"
                + marketArea);
        SwcMarketChangeNotification swcMarketChangeNotification = new SwcMarketChangeNotification();
        byte[] dataByte = new byte[1];
        switch (marketArea) {
            case VsmServiceInterfaceConstants.MarketAreaProxy.NAFTA:
                dataByte[0] = 0x00;
                break;
            case VsmServiceInterfaceConstants.MarketAreaProxy.EMEA:
                dataByte[0] = 0x01;
                break;
            case VsmServiceInterfaceConstants.MarketAreaProxy.LATAM:
                dataByte[0] = 0x02;
                break;
            case VsmServiceInterfaceConstants.MarketAreaProxy.APAC:
                dataByte[0] = 0x03;
                break;
            default:
                break;
        }
        swcMarketChangeNotification.setData(dataByte);
        if (mVehicleCfgManager != null) {
            TraceLog.log(SystemSettingServiceConstant.TAG, "sending market area to V-CPU");
            mVehicleCpuComManager.sendCommand(swcMarketChangeNotification);
        }
        exitLog();

    }

    /**
     * @return SystemSettingManager : Instance of SystemSettingManager.
     * @brief Method to get static instance of SystemSettingManager.
     */
    public static SystemSettingManager getInstance() {
        return SYSTEM_SETTING_MANAGER;
    }

    /**
     * @param systemSettingServiceListener : Instance of System Setting Service listener.
     * @brief Method to subscribe the callbacks related to Setting functions.
     */
    @Override
    public void subscribeListener(ISystemSettingServiceListener systemSettingServiceListener) {

        entryLog();
        if (systemSettingServiceListener != null) {
            mCallBack.register(systemSettingServiceListener);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_SUBSCRIBELISTNER);
        }
        exitLog();

    }

    /**
     * @param systemSettingServiceListener : Instance of vsm service listener.
     * @brief Method to unsubscribe the callbacks related to setting functions.
     */
    @Override
    public void unsubscribeListener(ISystemSettingServiceListener systemSettingServiceListener) {

        entryLog();
        if (systemSettingServiceListener != null) {
            mCallBack.unregister(systemSettingServiceListener);
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_UNSUBSCRIBELISTNER);
        }
        exitLog();
    }

    /**
     * @param propertyKind : Instance of propertyKind.
     * @param listener     : Instance of System Setting Service listener.
     * @brief Method to subscribe the callbacks related to Setting functions.
     */
    @Override
    public void subscribeSystemSettingsListener(int propertyKind,
                                                ISystemSettingServiceListener listener) {
        entryLog();
        if (propertyKind > VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {
            int hashMapKey = propertyKind;

            if (mCallbackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mCallbackHashMap.get(hashMapKey);
                remoteCallbackList.register(listener);
                mCallbackHashMap.put(hashMapKey, remoteCallbackList);
            } else {
                RemoteCallbackList<ISystemSettingServiceListener> remoteCallbackList = new
                        RemoteCallbackList<>();
                remoteCallbackList.register(listener);
                mCallbackHashMap.put(hashMapKey, remoteCallbackList);
            }

        } else {
            TraceLog.log(SystemSettingServiceConstant.TAG,
                    "Invalid Property Subscription ");
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_INVALID_PROPERTY_SUBSCRIPTION);
        }
        exitLog();
    }

    /**
     * @param propertyKind : Instance of propertyKind.
     * @param listener     : Instance of vsm service listener.
     * @brief Method to unsubscribe the callbacks related to setting functions.
     */
    @Override
    public void unsubscribeSystemSettingsListener(int propertyKind,
                                                  ISystemSettingServiceListener listener) {
        entryLog();
        if (propertyKind > VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE) {

            int hashMapKey = propertyKind;

            if (mCallbackHashMap.containsKey(hashMapKey)) {
                RemoteCallbackList remoteCallbackList = mCallbackHashMap.get(hashMapKey);
                remoteCallbackList.unregister(listener);

                int listenerNumber;
                synchronized (mLockObj) {
                    listenerNumber = remoteCallbackList.beginBroadcast();
                    remoteCallbackList.finishBroadcast();
                }

                if (listenerNumber != 0) {
                    mCallbackHashMap.put(hashMapKey, remoteCallbackList);
                } else {
                    mCallbackHashMap.remove(hashMapKey);
                }

            } else {
                TraceLog.log(SystemSettingServiceConstant.TAG,
                        "Value not Found in HashMap");
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_EMPTY_HASHMAP);

            }
        } else {
            TraceLog.log(SystemSettingServiceConstant.TAG,
                    "Invalid Property Subscription Request");
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_INVALID_PROPERTY_SUBSCRIPTION_REQUEST);

        }

        exitLog();
    }

    /**
     * @brief This interface to get the status that initial date and time is set.
     * @return boolean : Instance of propertyKind.
     */
    @Override
    public boolean getInitialDateAndTimeSetStatus() {
        entryLog();
        exitLog();
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYS_MNG_GET_INITIAL_DATE_TIME_SET_STATUS, mInitialDateTimeIsSet);
        return mInitialDateTimeIsSet;
    }

    /**
     *@brief Method to check rejection tone should play or not
     * @return boolean : noRejectionTone
     */
    public boolean isRejectionToneValid() {
        entryLog();
        exitLog();
        return mNoRejectionTone;
    }


    /**
     * @param kind          : Setting Id.
     * @param propertyValue : Setting value.
     * @brief set setting property
     */
    @Override
    public void setStatus(int kind, int propertyValue) {
        TraceLog.log(SystemSettingServiceConstant.TAG, "setStatus kind - " + kind
                + " value -" + propertyValue);
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SET_STATUS_ACCOUNT_CHANGED_STATUS,
                PersonalAccountManager.getInstance().mIsAccountChanged);
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SET_STATUS,
                new Integer[]{kind, propertyValue});
        if (mOnAppStopReceived) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SET_STATUS_ON_APP_STOP,
                    new Integer[]{kind, propertyValue});
            return;
        }

       if ((kind == VsmServiceInterfaceConstants.Kind.THEME_MODE
                || kind == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME)
               && (!mPersonalAccountManager.mIsAccountChanged)) {
            mPersonalAccountManager.setProfileChangedStatus(false);
        }

        int vehicleModel = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_MODEL);
        if (mUtil.isPNetArchitecture()) {
            if (mUtil.isCfgRequest(kind)) {
                // NB : mUtil.isCFG_Req(settingId)--->Add your kind inside isCFGRequest() method switch case
                if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                    mIsIpcResponseReceived = false;
                    mPopupFeatureId = kind;
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SHOW_LANG_PROCESSING_POPUP,
                            mIsIpcResponseReceived);

                    mVsmServiceInterfaceManager.setStatus(kind, propertyValue);
                    if (mLanguageTimer != null) {
                        mLanguageTimer.setAccountChangedStatus(
                                PersonalAccountManager.getInstance().mIsAccountChanged);
                        mLanguageTimer.setLanguageChangedMode(false);
                        mLanguageTimer.start();
                    } else {
                        mLanguageTimer = new LanguageTimer(SystemSettingServiceConstant.ACK_TIMEOUT);
                        mLanguageTimer.setAccountChangedStatus(
                                PersonalAccountManager.getInstance().mIsAccountChanged);
                        mLanguageTimer.setLanguageChangedMode(false);
                        mLanguageTimer.start();
                    }
                } else if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI) {
                    mIsIpcResponseReceived = false;
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANG_TIMER_START);
                    mLanguagePopupCancelTimer.setTimeOut(SystemSettingServiceConstant
                            .TELEMATIC_VEHICLE_SETUP_TIMEOUT_WL);
                    mLanguagePopupCancelTimer.start();
                    mPopupFeatureId = kind;
                    mSlocale = getSelectedLanguageLocale(propertyValue);
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "Locale_value :" + mSlocale);
                    if (null != mSlocale) {
                        showLangPopupBasedOnLocale(mSlocale, kind);

                    } else {
                        showPopup(SystemSettingServiceConstant.PopUpId.LANGUAGE,
                               Utils.getStringResource(mContext, SystemSettingServiceConstant
                                       .PopupConstant.LANGUAGE_TITLE), Utils.getStringResource(mContext,
                                       SystemSettingServiceConstant.PopupConstant.LANGUAGE_CONTENT),
                               SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP,
                                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_3,
                                SystemSettingServiceConstant.POPUP_TIMEOUT, kind);
                    }
                    mLoggerInstance.info(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SHOW_LANG_PROCESSING_POPUP, mIsIpcResponseReceived);
                    mVsmServiceInterfaceManager.setStatus(kind, propertyValue);
                    if (mLanguageTimer != null) {
                        mLanguageTimer.setLanguageChangedMode(true);
                        mLanguageTimer.start();
                    } else {
                        mLanguageTimer = new LanguageTimer(SystemSettingServiceConstant.ACK_TIMEOUT);
                        mLanguageTimer.setLanguageChangedMode(true);
                        mLanguageTimer.start();
                    }
                }  else if (kind == VsmServiceInterfaceConstants.Kind.KEYSENSE_PIN_STATUS_OK) {
                    mNoRejectionTone = true;
                    sendCfgRequest(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
                            SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                    sendCfgRequest(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                            SystemSettingServiceConstant.INITIAL_VALUE);
                    sendCfgRequest(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                            SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                    sendCfgRequest(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                            SystemSettingServiceConstant.INITIAL_VALUE_ONE);


                } else {
                    mNoRejectionTone = false;
                    if (kind == VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER) {
                        mFuelSaverinitialValue = propertyValue;
                    }
                    sendCfgRequest(kind, propertyValue);
                }
            } else if (kind == SysInterfaceConstant.Kind.LAST_THEME_MODE_VALUE) {
                mPropertyValueMap.put(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.NOTIFICATION_TOUCH_KEY_SCREEN_EVENT) {
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.RESET_POPUP_CANCEL) {
                mPopupControlManager.dismissResetPopup();
            } else if (kind == SysInterfaceConstant.Kind.TRAILER_LENGTH
                    || kind == SysInterfaceConstant.Kind.TRAILER_WIDTH
                    || kind == SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT
                    || kind == SysInterfaceConstant.Kind.TRAILER_TYPE) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "Trailer Surround Camera Setting Values....");
                int[] settingData = null;
                // sending inch as default  and its value is zero
                if (kind == SysInterfaceConstant.Kind.TRAILER_LENGTH) {
                    settingData = new int[]{
                        SystemSettingServiceConstant.DEFAULT_INT_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        propertyValue,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH)
                                : SystemSettingServiceConstant.INITIAL_VALUE, };
                } else if (kind == SysInterfaceConstant.Kind.TRAILER_WIDTH) {
                    settingData = new int[]{
                        SystemSettingServiceConstant.DEFAULT_INT_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        propertyValue};
                } else if (kind == SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT) {
                    settingData = new int[]{
                        SystemSettingServiceConstant.DEFAULT_INT_VALUE,
                        propertyValue,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH)
                                : SystemSettingServiceConstant.INITIAL_VALUE, };
                } else if (kind == SysInterfaceConstant.Kind.TRAILER_TYPE) {
                    settingData = new int[]{
                        SystemSettingServiceConstant.DEFAULT_INT_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH)
                                : SystemSettingServiceConstant.INITIAL_VALUE,
                        propertyValue,
                        (getStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH) != -1)
                                ? getStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH)
                                : SystemSettingServiceConstant.INITIAL_VALUE, };
                } else {
                    settingData = new int[]{
                        SystemSettingServiceConstant.DEFAULT_INT_VALUE,
                        getStatus(SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT),
                        getStatus(SysInterfaceConstant.Kind.TRAILER_LENGTH),
                        getStatus(SysInterfaceConstant.Kind.TRAILER_TYPE),
                        getStatus(SysInterfaceConstant.Kind.TRAILER_WIDTH)};
                }
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
                mTrailerViewCheckTimer.start();
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "Trailer Surround Camera Setting Values....sending array:" + Arrays.toString(settingData));
                NormalRvcServiceManager.getInstance().setTrailerSettings(settingData);
            } else if (kind == SysInterfaceConstant.Kind.TRAILER_TYPE) {
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY) {
                ArrayList<SettingsListItem> keyOffOptionsList = SystemSettingsFormatter.getInstance()
                        .getKeyOffOptionsSettings();

                for (SettingsListItem listItem : keyOffOptionsList) {
                    if (listItem.getSettingId() == VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_DELAY) {
                        int value = listItem.getSettingPossibleValues()[propertyValue];
                        mPropertyValueMap.put(kind, propertyValue);
                        mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                        if (null != mIsmManager) {
                            mIsmManager.setswitchOffTimeoutSettingValueChanged(value);
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "ROFFswitchOffTime" + value);
                        }
                    }
                }
            } else if (kind == SysInterfaceConstant.Kind.TRAILER_NOT_CONNECTED_POPUP) {
                mPopupFeatureId = kind;
                showTrailerNotConnectedPopup();
            } else if (kind == VsmServiceInterfaceConstants.Kind.SHOW_SETTING_SAVED_POPUP) {
                mPopupFeatureId = kind;
                String content = Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.PopupConstant.PROFILE_SETTING_CONFIRMATION)
                        .replace("%1$s", mPersonalAccountManager.getAccountName());
                showPopup(SystemSettingServiceConstant.PopUpId.SETTING_SAVED_POPUP, SystemSettingServiceConstant
                                .BLANK_STRING, content, SystemSettingServiceConstant.PopupType.INFORMATION_POPUP,
                        SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .SETTING_SAVED_POPUP_TIMEOUT, kind);
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SHOW_SETTING_SAVED_POPUP);
            } else if (kind == VsmServiceInterfaceConstants.Kind.THEME_MODE) {
                mPropertyValueMap.put(kind, propertyValue);
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                Log.d("setStatus", "setThemeMode_propertyValue" + propertyValue);
                ThemeManager.getInstance().setThemeMode(propertyValue);
                notifyStatus(kind, propertyValue);
            } else if ((kind == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                    || kind == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI)
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3) == VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED) {
                mPopupFeatureId = kind;
                showPopup(SystemSettingServiceConstant.PopUpId.DRIVER_DISTRACTION_1, Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.BLANK_STRING),
                        Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant.POPUP_CONTENT),
                        SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP, SystemSettingServiceConstant
                                .POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .POPUP_TIMEOUT, kind);
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);

            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) == VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED) {
                mPopupFeatureId = kind;
                showPopup(SystemSettingServiceConstant.PopUpId.DRIVER_DISTRACTION_2, Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.BLANK_STRING),
                        Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant.POPUP_CONTENT),
                        SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP, SystemSettingServiceConstant
                                .POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .DRIVER_DISTRACTION_POPUP_TIMEOUT, kind);
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1) == VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED) {
                mPopupFeatureId = kind;
                showPopup(SystemSettingServiceConstant.PopUpId.DRIVER_DISTRACTION_2, Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.BLANK_STRING),
                        Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant.POPUP_CONTENT),
                        SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP, SystemSettingServiceConstant
                                .POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .DRIVER_DISTRACTION_POPUP_TIMEOUT, kind);
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS) {
                TraceLog.log(Log.INFO, "TBMGEN3",
                        "Restore request from CommonAppEnabler " + propertyValue);

                boolean sTbmStatus = FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS);
                TraceLog.log(Log.INFO, "TBM_STATUS",
                        "RestoreApp PNet sTbmStatus " + sTbmStatus);
                if (sTbmStatus == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE) {
                    TraceLog.log(Log.INFO, "TBMGEN3",
                            "CommonAppEnabler:Sending Active signal for RestoreApp");
                    mTelematicSsRestoreapp.setRestoreApp((byte) VsmServiceInterfaceConstants
                            .DEFAULT_SETTING_VALUE_TRUE);
                    mVehicleCpuComManager.sendCommand(
                            new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));

                    notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE);

                    TraceLog.log(Log.INFO, "TBMGEN3",
                            "CommonAppEnabler:Sending Not Active signal for RestoreApp ");
                    mTelematicSsRestoreapp.setRestoreApp((byte) VsmServiceInterfaceConstants
                            .DEFAULT_SETTING_VALUE_FALSE);
                    mVehicleCpuComManager.sendCommand(
                            new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TELEMATIC_NOT_SENT);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_REQ_ACK_OK);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                }
            } else if (kind == VsmServiceInterfaceConstants.Kind.GEOLOCATION) {
                if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                        .TBM_GPS_FAIL_STATUS) == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "GET_PROPERTY" + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                    .TBM_GPS_FAIL_STATUS));
                    showGpsErrorPopup();
                } else {
                    mTelematicKind = kind;
                    int actualValue = mUtil.getActualValue(kind, propertyValue);
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "actualValue :" + actualValue);
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.PRIVACY_MODE, actualValue);
                    } else {
                        mTelematicServiceSetupRequestStructure.setPrivacyMode((byte) actualValue);
                        mVehicleCpuComManager.sendCommand(
                            new TelematicServiceSetupRequestCommand(mTelematicServiceSetupRequestStructure));
                    }
                    mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind
                            .GEOLOCATION, propertyValue);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.GEOLOCATION, propertyValue);
                    setGeolocationStatus();
                }
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SET_STATUS_RESET_RESTORE_APPS,
                        new Integer[]{kind, propertyValue});

                boolean sTbmStatus = FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS);
                TraceLog.log(Log.INFO, "TBM_STATUS", "RestoreApp Req PNet sTbmStatus : " + sTbmStatus);
                if (sTbmStatus == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE) {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TIMERSTARTED);
                    //If we are sending INACTIVE we dont need to start timer again.
                    /* mResetApp.start();*/
                    mTelematicSsRestoreapp.setRestoreApp((byte) propertyValue);
                    mVehicleCpuComManager.sendCommand(
                            new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TELEMATIC_SENT, propertyValue);

                    if (propertyValue == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        TraceLog.log(Log.INFO, "TBMGEN3",
                                "From_user:Request to AppManager " + propertyValue);
                        appManagerRestoreAppRequest();
                    }
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TELEMATIC_NOT_SENT);
                    appManagerRestoreAppRequest();
                }

            } else if (mSubCmdMap.containsKey(kind)) {
                notifyStatus(kind + VsmServiceConstants.CONSTANT_ACK_DIFFERENCE, propertyValue);
                switch (mSubCmdMap.get(kind)) {
                    case VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST:
                        if (kind == SysInterfaceConstant.Kind.DISPLAY_MODE) {
                            mVehicleCpuComManager.sendCommand(new DisplayModeSetRequestCommand(
                                    propertyValue));
                        }
                        break;
                    case VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST:
                        sendManualDisplayModeData(kind, propertyValue);
                        break;
                    default:
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SETSTATUS_UNHANDLE_SUB_CMD, mSubCmdMap.get(kind));
                        break;
                }
            } else if (isMainStatusNotificationKind(kind)) {
                if (mCpuComServiceBinderReceived) {
                    sendInteractionStatusRequest(kind, propertyValue);
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_SEND_INTERACTION_STATUS_REQ_BINDER_NOT_SET);
                    notifyStatus(kind, getStatus(kind));
                }
            } else if (isPopupValidation(kind)) {
                TraceLog.log(Log.INFO, "VALET", "SSS ValetMode status: "
                        + PersonalAccountManager.getInstance().getValetModeStatus());
                if (PersonalAccountManager.getInstance().getValetModeStatus() == SysInterfaceConstant.INITIAL_VALUE) {
                    showPopupValidation(kind);
                } else {
                    TraceLog.log(Log.INFO, "VALET", "No need to show Reset Popup");
                }
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT) {
                TraceLog.log(Log.INFO, "RRSD",
                        "checkForRestoreSettingsToDefault() called");
                checkForRestoreSettingsToDefault();
            } else if (mPhoneBluetoothList.contains(kind)) {
                DeviceControlManager.getInstance().setProperty(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA) {
                TraceLog.log(Log.INFO, "Systemsettingmanager",
                        "checkForClearPersonalAccountData() called");
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                        " checkForClearPersonalAccountData called 2844");
                checkForClearPersonalAccountData(SystemSettingServiceConstant
                        .ClearPersonalDataType.CAE_REMOTE);
            } else if (mAudioSettingsList.contains(kind)) {
                if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE) {
                    mBalanceSettingHandler.postDelayed(mBalanceRunnable = () -> {
                        MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                        mBalanceSettingHandler.removeCallbacks(mBalanceRunnable);
                    }, 0);
                } else if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE) {
                    mFaderSettingHandler.postDelayed(mFaderRunnable = () -> {
                        MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                        mFaderSettingHandler.removeCallbacks(mFaderRunnable);
                    }, 0);
                } else if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT) {
                    mFaderAxisSettingHandler.postDelayed(mBalanceAxisRunnable = () -> {
                        MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                        mFaderAxisSettingHandler.removeCallbacks(mBalanceAxisRunnable);
                    }, 0);
                } else if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT) {
                    mBalanceAxisSettingHandler.postDelayed(mFaderAxisRunnable = () -> {
                        MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                        mBalanceAxisSettingHandler.removeCallbacks(mFaderAxisRunnable);
                    }, 0);
                } else {
                    mAudioSettingHandler.postDelayed(mAudioRunnable = () -> {
                        MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                        mAudioSettingHandler.removeCallbacks(mAudioRunnable);
                    }, 0);
                }
            } else if (mCameraSettingsList.contains(kind)) {
                NormalRvcServiceManager.getInstance().setCameraStatus(kind, propertyValue);
            } else if (mDateTimeMap != null && mDateTimeMap.containsKey(kind)) {
                if (mCpuComServiceBinderReceived) {
                    TraceLog.log(Log.INFO, "TIMERESET", "kind in DT map " + kind);
                    if (mUtil.isProfileSettingsFromCloud(kind)
                            && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                        Log.d("CPA_APP ", "TIME_FORMAT_12_24 " + propertyValue);
                        mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                        mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                    } else {
                        setDateTimeValues(kind, propertyValue);
                        //notifyStatus(kind, getStatus(kind));
                    }
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_SET_DATE_TIME_VALUE_REQ_BINDER_NOT_SET);
                }
            } else if (kind == SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP) {
                if (mContext != null) {
                    if (mUtil.isProfileSettingsFromCloud(kind)
                            && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                        mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                    } else {
                        if (propertyValue == SystemSettingServiceConstant.TouchScreenBeep.OFF) {
                            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.OFF);
                        } else if (propertyValue == SystemSettingServiceConstant.TouchScreenBeep.ON) {
                            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.ON);
                        } else {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "TOUCH_SCREEN_BEEP, VALUE : " + propertyValue);
                        }
                        mPropertyValueMap.put(kind, propertyValue);
                        notifyStatus(kind, propertyValue);
                    }
                    mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                } else {
                    TraceLog.log(SystemSettingServiceConstant.TAG, "Context value is null");
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SETSTATUS_NULL_CONTEXT);
                }
            } else if (kind == SysInterfaceConstant.Kind.SHOW_TIME_IN_STATUS_BAR) {
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS) {
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS_AVAILABILITY) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_SIRIUSXM_AVAILABILITY,
                        "Value:" + propertyValue);
                mSiriusXmAvailabilityStatus = propertyValue;
            } else if (mRadioSetupList.contains(kind)) {
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ACK) {
                restoreAppsSuccess();
            } else if (kind == SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ERR) {
                restoreAppsFailed();
            } else if (mRadioSetupResponseList.contains(kind)) {
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID) {
                fccIdStatus();
            } else if (kind == SysInterfaceConstant.Kind.DEVELOPER_OPTIONS) {
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                        SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                enableDevOption(true);
                openDevOptions();
                mLoggerInstance.info(SystemSettingServiceLogId.DEVELOPER_OPTION,
                        "Dev option is enabled");
            } else if (kind == SysInterfaceConstant.Kind.ENCRYPT_IMPORT_CREDENTIALS) {
                openImportCredentials();
            } else if (kind == VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS) {
                openInstalledApps();
            } else if (kind == SysInterfaceConstant.Kind.ENCRYPT_ENCRYPT_DEVICE) {
                openEncryptDevice();
            } else if (kind == SysInterfaceConstant.TRUSTED_CREDENTIAL_START_INDEX) {
                SystemSettingsFormatter.getInstance().setTrustedCredentialsValue(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.RADIO_SET_UP_AVAILABILITY) {
                mRadioSetupAvailabilityStatus = propertyValue;
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RADIO_AVAILABILITY,
                        "Value:" + propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY) {
                mPropertyValueMap.put(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY, propertyValue);
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                        SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.ADB_ENABLED, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                enableDevOption(true);
                mLoggerInstance.info(SystemSettingServiceLogId.DEVELOPER_OPTION_AVAILABILITY,
                        "Dev option is enabled");
            } else if (kind == VsmServiceInterfaceConstants.Kind.PROXIMITY_WU) {
                mIpcInterfaceManager.setStatus(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION
                    || kind == VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER) {
                int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                        propertyValue);
                if (mUtil.isPNetArchitecture()) {
                    TraceLog.log(Log.INFO, "phoneRepetitionMenu pnet", "actualValue " + actualValue);
                    if (actualValue == VsmServiceConstants.INITIAL_VALUE) {
                        actualValue = VsmServiceConstants.INITIAL_VALUE_ONE;
                    } else if (actualValue == VsmServiceConstants.INITIAL_VALUE_ONE) {
                        actualValue = VsmServiceConstants.INITIAL_VALUE;
                    } else {
                        TraceLog.log(Log.INFO, "phoneRepetitionMenu pnet", "actualValue after" + actualValue);
                    }
                    TraceLog.log(Log.INFO, "phoneRepetitionMenu pnet", "actualValue after" + actualValue);

                    if (mUtil.isProfileSettingsFromCloud(kind)
                        && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                            .PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                                actualValue);
                        mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                    } else {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants
                                .Kind.DISPLAY_PHONE_REPETITION, actualValue);
                        notifyStatus(VsmServiceInterfaceConstants
                                .Kind.DISPLAY_PHONE_REPETITION, actualValue);
                        notifyStatus(VsmServiceInterfaceConstants
                                .Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER, actualValue);
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants
                                        .Kind.DISPLAY_PHONE_REPETITION,
                                actualValue);
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                                        .PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                                actualValue);
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PHONE_REPETITION_VALUE,
                                actualValue);
                    }
                }
            } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN
                    || kind == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
                int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                        propertyValue);
                mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                        actualValue);
            } else if (kind == SysInterfaceConstant.Kind.SECOND_APP_POPUP_STATUS) {
                Log.d("SYS_APP", "setStatus 1");
                SecondAppBroadCastManager.getInstance().sendAvailabiliyRequest(mContext,
                        propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER) {
                DeviceControlManager.getInstance().setProperty(kind, propertyValue);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Set Status Called for " + kind
                        + " propertyvalue: " + propertyValue);
                if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS) {
                    mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                    mPropertyValueMap.put(kind, propertyValue);
                    mVsmServiceInterfaceManager.setStatus(kind, propertyValue);
                    notifyStatus(kind, propertyValue);
                } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                    mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                    mPropertyValueMap.put(kind, propertyValue);
                    ThemeManager.getInstance().enableTheme(propertyValue,
                            SystemSettingsFormatter.getInstance().getVehicleModel(),
                            mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2),
                            SystemSettingServiceConstant.PROXI_SPECIAL_PACKAGE_NOT_APPLICABLE, true);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SETSTATUS_THEME,
                            new Integer[]{kind, propertyValue});
                } else {
                    if (mUtil.isProfileSettingsFromCloud(kind)
                          && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                        mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                    } else {
                        mPropertyValueMap.put(kind, propertyValue);
                        notifyStatus(kind, propertyValue);
                    }
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SET_STATUS_NOTIFY,
                            new Integer[]{kind, propertyValue});
                    mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);

                }
            }
        } else {

            if (kind == SysInterfaceConstant.Kind.RESET_POPUP_CANCEL) {
                mPopupControlManager.dismissResetPopup();
            } else if (kind == VsmServiceInterfaceConstants.Kind.THEME_MODE) {
                mPropertyValueMap.put(kind, propertyValue);
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                Log.d("setStatus nonPnet ", "setThemeMode_propertyValue" + propertyValue);
                ThemeManager.getInstance().setThemeMode(propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.SHOW_SETTING_SAVED_POPUP) {
                mPopupFeatureId = kind;
                String content = Utils.getStringResource(mContext,
                                SystemSettingServiceConstant.PopupConstant.PROFILE_SETTING_CONFIRMATION)
                        .replace("%1$s", mPersonalAccountManager.getAccountName());

                showPopup(SystemSettingServiceConstant.PopUpId.SETTING_SAVED_POPUP, SystemSettingServiceConstant
                                .BLANK_STRING, content, SystemSettingServiceConstant.PopupType.INFORMATION_POPUP,
                        SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .SETTING_SAVED_POPUP_TIMEOUT, kind);
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SHOW_SETTING_SAVED_POPUP);
            } else if ((kind == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME
                    || kind == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI)
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_3) == VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED) {
                mPopupFeatureId = kind;
                showPopup(SystemSettingServiceConstant.PopUpId.DRIVER_DISTRACTION_1, Utils.getStringResource(mContext,
                                SystemSettingServiceConstant.BLANK_STRING),
                        Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant.POPUP_CONTENT),
                        SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP, SystemSettingServiceConstant
                                .POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .POPUP_TIMEOUT, kind);
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);

            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_4) == VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED) {
                mPopupFeatureId = kind;
                showPopup(SystemSettingServiceConstant.PopUpId.DRIVER_DISTRACTION_2, Utils.getStringResource(mContext,
                                SystemSettingServiceConstant.BLANK_STRING),
                        Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant.POPUP_CONTENT),
                        SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP, SystemSettingServiceConstant
                                .POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .POPUP_TIMEOUT, kind);
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION
                    && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                    .DRIVER_DISTRACTION_JUDGEMENT_TYPE_1) == VsmServiceInterfaceConstants
                    .JudgmentState.RESTRICTED) {
                mPopupFeatureId = kind;
                showPopup(SystemSettingServiceConstant.PopUpId.DRIVER_DISTRACTION_2, Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.BLANK_STRING),
                        Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant.POPUP_CONTENT),
                        SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP, SystemSettingServiceConstant
                                .POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                .POPUP_TIMEOUT, kind);
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS) {
                boolean sTbmStatus = FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS);
                TraceLog.log(Log.INFO, "TBM_STATUS",
                        "RestoreApp 637 sTbmStatus " + sTbmStatus);
                if (sTbmStatus == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE) {
                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "CommonAppEnabler:Senting Active signal for RestoreApp WL " + propertyValue);
                        mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS,
                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "CommonAppEnabler:Senting Active signal for RestoreApp NOn-WL" + vehicleModel);
                        int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.GEOLOCATION));
                        mTelematicSsRestoreapp.setPrivacyMode((byte) actualValue);
                        mTelematicSsRestoreapp.setRestoreApp((byte) VsmServiceInterfaceConstants
                                .DEFAULT_SETTING_VALUE_TRUE);
                        mVehicleCpuComManager.sendCommand(
                                new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));
                    }

                    notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE);

                    if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "CommonAppEnabler:Senting Not Active signal for RestoreApp WL " + propertyValue);
                        mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS,
                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_FALSE);
                    } else {
                        int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                                mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.GEOLOCATION));
                        mTelematicSsRestoreapp.setPrivacyMode((byte) actualValue);
                        mTelematicSsRestoreapp.setRestoreApp((byte) VsmServiceInterfaceConstants
                                .DEFAULT_SETTING_VALUE_FALSE);
                        mVehicleCpuComManager.sendCommand(
                                new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));
                    }
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TELEMATIC_NOT_SENT);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_REQ_ACK_OK);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                }
            } else if (isTelematicKind(kind)) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "Telematic_Kind_Status :" + isTelematicKind(kind));
                if (kind == VsmServiceInterfaceConstants.Kind.GEOLOCATION) {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                            .TBM_GPS_FAIL_STATUS) == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "GET_PROPERTY" + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                                        .TBM_GPS_FAIL_STATUS));
                        showGpsErrorPopup();
                    } else {
                        mTelematicKind = kind;
                        int actualValue = mUtil.getActualValue(kind, propertyValue);
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "actualValue :" + actualValue);
                        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                                || mUtil.isDT25()) {
                            mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.PRIVACY_MODE, actualValue);
                        } else {
                            mTelematicServiceSetupRequestStructure.setPrivacyMode((byte) actualValue);
                            mVehicleCpuComManager.sendCommand(
                                    new TelematicServiceSetupRequestCommand(mTelematicServiceSetupRequestStructure));
                        }
                        mUtil.getPropertyValueMap().put(VsmServiceInterfaceConstants.Kind
                                .GEOLOCATION, propertyValue);
                        notifyStatus(VsmServiceInterfaceConstants.Kind.GEOLOCATION, propertyValue);
                        setGeolocationStatus();
                    }

                } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ) {
                    mTelematicKind = kind;
                    mPopupFeatureId = VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ;
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SET_STATUS_RESET_RESTORE_APPS,
                            new Integer[]{kind, propertyValue});
                    boolean sTbmStatus = FeatureSetServiceManager.getInstance()
                            .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS);
                    TraceLog.log(Log.INFO, "TBM_STATUS", "RestoreApp Req 637 sTbmStatus " + sTbmStatus);
                    if (sTbmStatus == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE) {
                        if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                                || mUtil.isDT25()) {
                            /*mResetApp.start();*/
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TIMERSTARTED_WL);
                            mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS,
                                    propertyValue);
                        } else {
                            /*mResetApp.start();*/
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TIMERSTARTED);

                            int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.GEOLOCATION));

                            mTelematicSsRestoreapp.setPrivacyMode((byte) actualValue);
                            mTelematicSsRestoreapp.setRestoreApp((byte) propertyValue);
                            mVehicleCpuComManager.sendCommand(
                                    new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));
                            mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TELEMATIC_SENT, propertyValue);
                        }
                        if (propertyValue == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "From_user:Request to Appmanager " + propertyValue);
                            appManagerRestoreAppRequest();
                        }
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SYS_MNG_SET_STATUS_RESET_RESTORE_APPS_TELEMATIC_NOT_SENT);
                        appManagerRestoreAppRequest();
                    }
                } else if (kind == VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER) {
                    int actualValue = mUtil.getActualValue(
                            VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER, propertyValue);
                    mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                            actualValue);
                } else {
                    mTelematicKind = kind;
                    if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE) {
                        mIsIpcResponseReceived = false;
                        mPopupFeatureId = kind;
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SHOW_LANG_PROCESSING_POPUP,
                                mIsIpcResponseReceived);
                    } else if (kind == VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI) {
                        mIsIpcResponseReceived = false;
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANG_TIMER_START);
                        if (SystemSettingsFormatter.getInstance().getVehicleModel()
                                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                                || mUtil.isDT25()) {
                            mLanguagePopupCancelTimer.setTimeOut(SystemSettingServiceConstant
                                    .TELEMATIC_VEHICLE_SETUP_TIMEOUT_WL);
                        } else {
                            mLanguagePopupCancelTimer.setTimeOut(SystemSettingServiceConstant
                                    .TELEMATIC_VEHICLE_SETUP_TIMEOUT_NON_WL);
                        }
                        mLanguagePopupCancelTimer.start();
                        mPopupFeatureId = kind;
                        mSlocale = getSelectedLanguageLocale(propertyValue);
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Locale_value :" + mSlocale);
                        if (null != mSlocale) {
                            showLangPopupBasedOnLocale(mSlocale, kind);
                        } else {
                            showPopup(SystemSettingServiceConstant.PopUpId.LANGUAGE,
                                    Utils.getStringResource(mContext, SystemSettingServiceConstant
                                            .PopupConstant.LANGUAGE_TITLE), Utils.getStringResource(mContext,
                                            SystemSettingServiceConstant.PopupConstant.LANGUAGE_CONTENT),
                                    SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP,
                                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_3,
                                    SystemSettingServiceConstant.POPUP_TIMEOUT, kind);
                        }
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SHOW_LANG_PROCESSING_POPUP, mIsIpcResponseReceived);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Other setting kind : " + kind + " value : "
                                        + propertyValue);
                    }
                    mVsmServiceInterfaceManager.setStatus(kind, propertyValue);
                }
            } else if (mSubCmdMap.containsKey(kind)) {
                notifyStatus(kind + VsmServiceConstants.CONSTANT_ACK_DIFFERENCE, propertyValue);
                switch (mSubCmdMap.get(kind)) {
                    case VCpuCommands.SUBCMD_DISPLAY_MODE_SET_REQUEST:
                        if (kind == SysInterfaceConstant.Kind.DISPLAY_MODE) {
                            mVehicleCpuComManager.sendCommand(new DisplayModeSetRequestCommand(
                                    propertyValue));
                        }
                        break;
                    case VCpuCommands.SUBCMD_MANUAL_DISPLAY_BRIGHTNESS_SET_REQUEST:
                        sendManualDisplayModeData(kind, propertyValue);
                        break;
                    default:
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SETSTATUS_UNHANDLE_SUB_CMD, mSubCmdMap.get(kind));
                        break;
                }

            } else if (isMainStatusNotificationKind(kind)) {
                if (mCpuComServiceBinderReceived) {
                    sendInteractionStatusRequest(kind, propertyValue);
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_SEND_INTERACTION_STATUS_REQ_BINDER_NOT_SET);
                    notifyStatus(kind, getStatus(kind));
                }
            } else if (isPopupValidation(kind)) {
                TraceLog.log(Log.INFO, "VALET", "SSS ValetMode status: "
                        + PersonalAccountManager.getInstance().getValetModeStatus());
                if (PersonalAccountManager.getInstance().getValetModeStatus() == SysInterfaceConstant.INITIAL_VALUE) {
                    mTelematicKind = kind;
                    showPopupValidation(kind);
                } else {
                    TraceLog.log(Log.INFO, "VALET", "No need to show Reset Popup");
                }
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT) {
                checkForRestoreSettingsToDefault();
            } else if (mPhoneBluetoothList.contains(kind)) {
                DeviceControlManager.getInstance().setProperty(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                        " checkForClearPersonalAccountData called 3296");
                checkForClearPersonalAccountData(SystemSettingServiceConstant
                        .ClearPersonalDataType.CAE_REMOTE);
            } else if (mAudioSettingsList.contains(kind)) {
                if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE) {
                    mBalanceSettingHandler.postDelayed(mBalanceRunnable = new Runnable() {
                        @Override
                        public void run() {
                            MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                            mBalanceSettingHandler.removeCallbacks(mBalanceRunnable);
                        }
                    }, 0);
                } else if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE) {
                    mFaderSettingHandler.postDelayed(mFaderRunnable = new Runnable() {
                        @Override
                        public void run() {
                            MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                            mFaderSettingHandler.removeCallbacks(mFaderRunnable);
                        }
                    }, 0);
                } else if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_FADE_AXIS_POINT) {
                    mFaderAxisSettingHandler.postDelayed(mBalanceAxisRunnable = new Runnable() {
                        @Override
                        public void run() {
                            MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                            mFaderAxisSettingHandler.removeCallbacks(mBalanceAxisRunnable);
                        }
                    }, 0);
                } else if (kind == VsmServiceInterfaceConstants.Kind.BALANCE_FADE_BALANCE_AXIS_POINT) {
                    mBalanceAxisSettingHandler.postDelayed(mFaderAxisRunnable = new Runnable() {
                        @Override
                        public void run() {
                            MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                            mBalanceAxisSettingHandler.removeCallbacks(mFaderAxisRunnable);
                        }
                    }, 0);
                } else {
                    mAudioSettingHandler.postDelayed(mAudioRunnable = () -> {
                        MediaSettingManager.getInstance().setProperty(kind, propertyValue);
                        mAudioSettingHandler.removeCallbacks(mAudioRunnable);
                    }, 0);
                }
            } else if (mCameraSettingsList.contains(kind)) {
                NormalRvcServiceManager.getInstance().setCameraStatus(kind, propertyValue);
            } else if (mDateTimeMap != null && mDateTimeMap.containsKey(kind)) {
                if (mCpuComServiceBinderReceived) {
                    setDateTimeValues(kind, propertyValue);
                    //notifyStatus(kind, getStatus(kind));
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_SET_DATE_TIME_VALUE_REQ_BINDER_NOT_SET);
                }
            } else if (kind == SysInterfaceConstant.Kind.TOUCH_SCREEN_BEEP) {
                if (mUtil.isProfileSettingsFromCloud(kind)
                        && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()
                        && mUtil.isDT25()) {
                    mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                } else {
                    if (mContext != null) {
                        if (propertyValue == SystemSettingServiceConstant.TouchScreenBeep.OFF) {
                            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.OFF);
                        } else if (propertyValue == SystemSettingServiceConstant.TouchScreenBeep.ON) {
                            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.ON);
                        } else {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "TOUCH_SCREEN_BEEP, VALUE : " + propertyValue);
                        }
                        mPropertyValueMap.put(kind, propertyValue);
                        notifyStatus(kind, propertyValue);

                    } else {
                        TraceLog.log(SystemSettingServiceConstant.TAG, "Context value is null");
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SYSTEM_SETTING_SETSTATUS_NULL_CONTEXT);
                    }
                }
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS) {
                if (mUtil.isProfileSettingsFromCloud(kind)
                        && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()
                        && mUtil.isDT25()) {
                    mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                } else {
                    mPropertyValueMap.put(kind, propertyValue);
                    notifyStatus(kind, propertyValue);
                }
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS) {
                if (mUtil.isProfileSettingsFromCloud(kind)
                        && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()
                        && mUtil.isDT25()) {
                    mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                } else {
                    mPropertyValueMap.put(kind, propertyValue);
                    notifyStatus(kind, propertyValue);
                }
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.NOTIFICATION_MISSED_CALLS_MESSAGE) {
                if (mUtil.isProfileSettingsFromCloud(kind)
                        && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()
                        && mUtil.isDT25()) {
                    mPersonalAccountConnectedProfileManager.notifySettingValueDatabaseUpdate(kind, propertyValue);
                } else {
                    mPropertyValueMap.put(kind, propertyValue);
                    notifyStatus(kind, propertyValue);
                }
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.WELCOME_ONBOARD_SOUND) {
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.SHOW_TIME_IN_STATUS_BAR) {
                mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS) {
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.SIRIUS_XM_SETTINGS_AVAILABILITY) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_SIRIUSXM_AVAILABILITY,
                        "Value:" + propertyValue);
                mSiriusXmAvailabilityStatus = propertyValue;
            } else if (mRadioSetupList.contains(kind)) {
                notifyStatus(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ACK) {
                restoreAppsSuccess();
            } else if (kind == SysInterfaceConstant.Kind.RESET_RESTORE_APPS_ERR) {
                restoreAppsFailed();
            } else if (mRadioSetupResponseList.contains(kind)) {
                mPropertyValueMap.put(kind, propertyValue);
                notifyStatus(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.SYSTEM_FCC_ID) {
                fccIdStatus();
            } else if (kind == SysInterfaceConstant.Kind.DEVELOPER_OPTIONS) {
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                        SystemSettingServiceConstant.INITIAL_VALUE_ONE);

                enableDevOption(true);
                openDevOptions();
                mLoggerInstance.info(SystemSettingServiceLogId.DEVELOPER_OPTION,
                        "Dev option is enabled");
            } else if (kind == SysInterfaceConstant.Kind.ENCRYPT_IMPORT_CREDENTIALS) {
                openImportCredentials();
            } else if (kind == VsmServiceInterfaceConstants.Kind.OPENING_LINKS_INSTALLED_APPS) {
                openInstalledApps();
            } else if (kind == SysInterfaceConstant.Kind.ENCRYPT_ENCRYPT_DEVICE) {
                openEncryptDevice();
            } else if (kind == SysInterfaceConstant.TRUSTED_CREDENTIAL_START_INDEX) {
                SystemSettingsFormatter.getInstance().setTrustedCredentialsValue(kind, propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.RADIO_SET_UP_AVAILABILITY) {
                mRadioSetupAvailabilityStatus = propertyValue;
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RADIO_AVAILABILITY,
                        "Value:" + propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY) {
                mPropertyValueMap.put(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY, propertyValue);
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                        SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                Settings.Global.putInt(mContext.getContentResolver(),
                        Settings.Global.ADB_ENABLED, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                enableDevOption(true);
                mLoggerInstance.info(SystemSettingServiceLogId.DEVELOPER_OPTION_AVAILABILITY,
                        "Dev option is enabled");
            } else if (kind == VsmServiceInterfaceConstants.Kind.PROXIMITY_WU) {
                mIpcInterfaceManager.setStatus(kind, propertyValue);
            } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION
                    || kind == VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, propertyValue);
                mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                        propertyValue);
                int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                        propertyValue);
                if (mUtil.isPNetArchitecture()) {
                    if (actualValue == VsmServiceConstants.INITIAL_VALUE) {
                        actualValue = VsmServiceConstants.INITIAL_VALUE_ONE;
                    } else if (actualValue == VsmServiceConstants.INITIAL_VALUE_ONE) {
                        actualValue = VsmServiceConstants.INITIAL_VALUE;
                    } else {
                        TraceLog.log(Log.INFO, " pnet", "actualValue after" + actualValue);
                    }
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, actualValue);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION, actualValue);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.PHONE_POP_UPS_DISPLAY_IN_CLUSTER, actualValue);
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                            actualValue);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_RECEIVED_PHONE_REPETITION_VALUE,
                            actualValue);
                } else {
                    if (mUtil.isProfileSettingsFromCloud(kind)
                            && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()
                            && mUtil.isDT25()) {
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                                        .PHONE_POP_UPS_DISPLAY_IN_CLUSTER,
                                actualValue);
                        mPersonalAccountConnectedProfileManager
                                .notifySettingValueDatabaseUpdate(kind, propertyValue);
                    } else {
                        setDisplayPhoneRepetition(propertyValue);
                    }
                    mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants
                            .Kind.DISPLAY_PHONE_REPETITION, actualValue);
                }
            } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_NAV_TURN_BY_TURN
                    || kind == VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION) {
                mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                        propertyValue);
                int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                        propertyValue);
                mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION,
                        actualValue);
            } else if (kind == SysInterfaceConstant.Kind.SECOND_APP_POPUP_STATUS) {
                Log.d("SYS_APP", "setStatus 1");
                SecondAppBroadCastManager.getInstance().sendAvailabiliyRequest(mContext,
                        propertyValue);
            } else if (kind == SysInterfaceConstant.Kind.DEVICE_MAMAGER) {
                DeviceControlManager.getInstance().setProperty(kind, propertyValue);
            } else {
                if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS) {
                    mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                    mPropertyValueMap.put(kind, propertyValue);
                    mVsmServiceInterfaceManager.setStatus(kind, propertyValue);
                    notifyStatus(kind, propertyValue);
                } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME) {
                    mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                    mPropertyValueMap.put(kind, propertyValue);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SETSTATUS_THEME_MODE,
                            new Integer[]{kind, propertyValue});
                    ThemeManager.getInstance().enableTheme(propertyValue,
                            SystemSettingsFormatter.getInstance().getVehicleModel(),
                            mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2),
                            SystemSettingServiceConstant.PROXI_SPECIAL_PACKAGE_NOT_APPLICABLE, true);
                    Log.d("setStatus", "setThemeMode" + mPropertyValueMap
                            .get(VsmServiceInterfaceConstants.Kind.THEME_MODE));
                } else {
                    mPersonalAccountManager.insertDataIntoDb(kind, propertyValue);
                    mPropertyValueMap.put(kind, propertyValue);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SET_STATUS_NOTIFY,
                            new Integer[]{kind, propertyValue});
                    notifyStatus(kind, propertyValue);

                }
            }
        }
        if (kind == VsmServiceInterfaceConstants.Kind.RESET_SHORTCUTS_CLEAR_PERSONAL_DATA) {
            mVsmServiceInterfaceManager.setStatus(kind, propertyValue);
        }
    }

    /**
     * @brief Method to return selected language as locale.
     * @param languageId : propertyValue value
     */

    private Locale getSelectedLanguageLocale(int languageId) {
        Locale locale;
        int mLanguageSet = PersonalAccountManager.getInstance().getCurrentLanguageSet();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getSelectedLanguageLocale_Languagset " + mLanguageSet + " languageId " + languageId);
        switch (languageId) {
            case VsmServiceInterfaceConstants.LanguageId.ENGLISH_US:
                locale = VsmServiceConstants.LanguageLocale.ENGLISH_US.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.FRANCAIS:
                if (mLanguageSet == VsmServiceInterfaceConstants.FIRST_INDEX) {
                    locale = VsmServiceConstants.LanguageLocale.FRENCH.getLocale();
                } else {
                    locale = VsmServiceConstants.LanguageLocale.FRANCAIS.getLocale();
                }
                break;
            case VsmServiceInterfaceConstants.LanguageId.ITALIAN:
                locale = VsmServiceConstants.LanguageLocale.ITALIAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.ESPANOL:
                if (mLanguageSet == VsmServiceInterfaceConstants.FIRST_INDEX) {
                    locale = VsmServiceConstants.LanguageLocale.SPANISH.getLocale();
                } else {
                    locale = VsmServiceConstants.LanguageLocale.ESPANOL.getLocale();
                }
                break;
            case VsmServiceInterfaceConstants.LanguageId.JAPANESE:
                locale = VsmServiceConstants.LanguageLocale.JAPANESE.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.PORTUGUES:
                locale = VsmServiceConstants.LanguageLocale.PORTUGUES.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.DUTCH:
                locale = VsmServiceConstants.LanguageLocale.DUTCH.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.DEUTSCH:
                locale = VsmServiceConstants.LanguageLocale.DEUTSCH.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.CHINESE:
                locale = VsmServiceConstants.LanguageLocale.CHINESE.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.RUSSIAN:
                locale = VsmServiceConstants.LanguageLocale.RUSSIAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.KOREAN:
                locale = VsmServiceConstants.LanguageLocale.KOREAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.ARABIC:
                locale = VsmServiceConstants.LanguageLocale.ARABIC.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.BRAZILIAN:
                locale = VsmServiceConstants.LanguageLocale.BRAZILIAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.TURKISH:
                locale = VsmServiceConstants.LanguageLocale.TURKISH.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.POLISH:
                locale = VsmServiceConstants.LanguageLocale.POLISH.getLocale();
                break;
            default:
                locale = Locale.getDefault();
                break;
        }
        return locale;
    }

    /**
    * Method to handle non-reception status.
    * @param requestType : requestType.
    * @param carModel : carModel.
    */
    public void handleNonReceptionStatus(int requestType, int carModel) {
        TraceLog.entryLog();
        //Retry count is 3.
        if (mNotRecepeitCount < mNotRecepeitMaxCount) {
            mResetApp.stop();
            mNotRecepeitCount++;
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_HANDLE_NON_RECEPTION_STATUS);
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "handleNonReceptionStatus : "
                    + requestType + ", count:" + mNotRecepeitCount);
            if (requestType == SystemSettingServiceConstant.RESTORE_APP) {
                mResetApp.start();
                boolean sTbmStatus = FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS);
                if (sTbmStatus == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE) {
                    if (carModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        mLoggerInstance.info(SystemSettingServiceLogId
                                .SYS_MNG_HANDLE_NON_RECEPTION_STATUS_RESET_TIMER_WL);
                        mIpcInterfaceManager.setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS,
                                mTelematicSsRestoreapp.getRestoreApp());
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_HANDLE_NON_RECEPTION_STATUS_RESET_TIMER);
                        mVehicleCpuComManager.sendCommand(
                                new TelematicServiceSetupRequestCommand(mTelematicSsRestoreapp));

                    }
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_MNG_HANDLE_NON_RECEPTION_STATUS_CANNODE35_ABSENT, sTbmStatus);
                }
                mTelematicKind = VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS;
            } else if (requestType == SystemSettingServiceConstant.GEOLOCATION) {
                if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_CAN_NODE_35)
                        && VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_GEOLOCATION)) {
                    //CACDF-152965: Not to start timer during onAppStop,no retry occurs at this time
                    if (!mOnAppStopReceived) {
                        mResetApp.start();
                    }
                    if (carModel == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                            || mUtil.isDT25()) {
                        mIpcInterfaceManager.setStatus(IpcManagerConstants.Kind.PRIVACY_MODE,
                                mTelematicServiceSetupRequestStructure.getPrivacyMode());
                    } else {
                        mVehicleCpuComManager.sendCommand(
                                new TelematicServiceSetupRequestCommand(mTelematicServiceSetupRequestStructure));
                    }
                    mTelematicKind = VsmServiceInterfaceConstants.Kind.GEOLOCATION;
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId
                                    .SYS_MNG_HANDLE_NON_RECEPTION_STATUS_CANNODE35_ABSENT,
                            mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_CAN_NODE_35));
                }
            } else {
                //No operation.
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Invalid request type" + requestType);
            }
        } else {
            mResetApp.stop();
            mNotRecepeitCount = 0;
            //Notify Error to SystemSettings to show popup.
            if (requestType == SystemSettingServiceConstant.RESTORE_APP) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_HANDLE_RESET_APP_COUNT_EXCEED);
                if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_CAN_NODE_35)) {
                    showTbmErrorPopup();
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "Restore app timer started for non WL not sent cannode35 absent : 2");
                }
            } else if (requestType == SystemSettingServiceConstant.GEOLOCATION) {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "GeoLocation receipt count exceeded mNotRecepeitCount : " + mNotRecepeitCount);
                if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_CAN_NODE_35)
                        && VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_GEOLOCATION)) {
                    notifyStatus(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                    .GEOLOCATION));
                    showTbmErrorPopup();
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "Geolocation timer not started due to cannode35 absent : 2");
                }
            } else {
                //No operation.
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Invalid request type"
                        + requestType);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send reset app request to app manager
     */
    private void appManagerRestoreAppRequest() {
        entryLog();
        mTelematicKind = VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ;
        showRestoreProgressPopup();
        final Messenger messenger = new Messenger(new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message message) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_APP_MANAGER_REQ_CODE,
                        message.what);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_APP_MANAGER_REQ_ACK,
                        message.arg1);

                if (message.what == SystemSettingServiceConstant.RESET_APP_REQUEST_CODE) {
                    mAppManagerAck = message.arg1;
                }

                boolean sTbmStatus = FeatureSetServiceManager.getInstance()
                        .isVsmFeatureAvailable(VsmServiceInterfaceConstants.Kind.TBM_STATUS);
                if (sTbmStatus == SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE) {
                    setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ,
                            SystemSettingServiceConstant.DEFAULT_INT_VALUE);
                    restoreAppsSuccess();
                    TraceLog.log(Log.INFO, "TBMGEN3", "RESET_RESTORE_APPS_REQ set 0");
                } else {
                    if (mAppManagerAck == SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Restore app Req success" + mAppManagerAck);

                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_REQ_ACK_OK);
                        /*notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);*/
                        mPopupControlManager.dismissResetPopup();
                        restoreAppsSuccess();
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Restore app Req failed" + mAppManagerAck);

                        /*notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ERR,
                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
  */
                        restoreAppsFailed();
                    }
                }

            }
        });
        Intent intent = new Intent(SystemSettingServiceConstant.RESET_APP_ACTION);
        intent.setPackage(SystemSettingServiceConstant.RESET_APP_PACKAGE);
        intent.putExtra(SystemSettingServiceConstant.RESET_APP_EXTRA_REQUEST_CODE,
                SystemSettingServiceConstant.RESET_APP_REQUEST_CODE);
        intent.putExtra(SystemSettingServiceConstant.RESET_APP_EXTRA_CALLBACK, messenger);
        mContext.sendBroadcast(intent);
        exitLog();
    }

    /**
     * @brief Method to show reset progress popup
     */
    private void showRestoreProgressPopup() {
        entryLog();
        mPopupControlManager.dismissResetPopup();
        int popupId = SystemSettingServiceConstant.PopUpId.RESTORE_APP_PROGRESS;

        String popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.RESTORE_APPS_PROGRESS_TITILE);
        String popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.PROGRESS_MESSAGE);
        showPopup(popupId, popUpTitle, popUpContent,
                SystemSettingServiceConstant.PopupType.PROGRESS_BAR_POPUP,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                SystemSettingServiceConstant.POPUP_TIMEOUT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        exitLog();
    }


    /**
     * @param data : Cpu command data array.
     * @brief Method to set Telematic service response data.
     */
    private void setVehicleServiceSetupCommand(byte[] data) {
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_TELEMATIC_RESPONSE, new Integer[]{
            (int) data[SystemSettingServiceConstant.VehicleSetupDataPosition.TELEMATICSETUP_ACK_POSITION],
            (int) data[SystemSettingServiceConstant.VehicleSetupDataPosition.CLEAR_PERSONAL_DATA_POSITION],
            (int) data[SystemSettingServiceConstant.VehicleSetupDataPosition.PRIVACY_MODE_POSITION],
            (int) data[SystemSettingServiceConstant.VehicleSetupDataPosition.RESTORE_APP_POSITION],
            (int) data[SystemSettingServiceConstant.VehicleSetupDataPosition.RESTORE_DEFAULT_SETTING_POSITION]});

        if (mTelematicKind != VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ
                && mTelematicKind != VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION
                && mTelematicKind != VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION) {
            if (data.length > SystemSettingServiceConstant.VehicleSetupDataPosition
                    .NON_RECEPTION_SIGNAL) {
                int mReceipt = data[SystemSettingServiceConstant.VehicleSetupDataPosition
                        .NON_RECEPTION_SIGNAL];
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RECEIPT_VALUE, mReceipt);
                int vehicleModel = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                        .Kind.PROXI_VEHICLE_MODEL);
                if (mReceipt == CpuComServiceConstants.TelematicServiceSetupAckNonReception
                        .NOT_RECEIPT) {
                    if (mTelematicKind == VsmServiceInterfaceConstants.Kind.GEOLOCATION) {
                        handleNonReceptionStatus(SystemSettingServiceConstant.GEOLOCATION,
                                vehicleModel);
                    } else if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS) {
                        handleNonReceptionStatus(SystemSettingServiceConstant.RESTORE_APP,
                                vehicleModel);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Service_Setup: mTelematicKind" + mTelematicKind);
                    }
                } else {
                    int mTelematicAck = data[SystemSettingServiceConstant.VehicleSetupDataPosition
                            .TELEMATICSETUP_ACK_POSITION];
                    int mRestoreApp = data[SystemSettingServiceConstant
                            .VehicleSetupDataPosition.RESTORE_APP_POSITION];
                    //CACDF-152965: To stop timer if Non_Reception_Signal is Receipt(0)
                    if (mResetApp.isRunning()) {
                        mResetApp.stop();
                    }
                    mNotRecepeitCount = 0;

                    TraceLog.log(Log.INFO, "TBMGEN3", "mRestoreApp CAN value: " + mRestoreApp);

                    if (mUtil.isPNetArchitecture() && mResetApp.isRunning()) {
                        mResetApp.stop();
                        if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS
                                && mRestoreApp == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                            TraceLog.log(Log.INFO, "TBMGEN3", "Restore Apps OK");
                            appManagerRestoreAppRequest();
                        } else if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ) {
                            if (mAppManagerAck == SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_REQ_ACK_OK);
                                notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                                        VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                                mPopupControlManager.dismissResetPopup();
                                restoreAppsSuccess();
                            } else {
                                TraceLog.log(Log.INFO, "TBMGEN3", "Restore Apps Req failed : "
                                        + mAppManagerAck);
                                notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ERR,
                                        VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                                restoreAppsFailed();
                            }
                        } else {
                            TraceLog.log(Log.INFO, "TBMGEN3", "Restore Apps mTelematicKind "
                                    + mTelematicKind);
                        }
                        mTelematicKind = 0;

                    } else {
                        mTelematicServiceSetup.setTelematicSetupAck((byte) mTelematicAck);
                        if (mTelematicAck != CpuComServiceConstants.TelematicServiceSetupAck.NO_ACK_REQUIRED
                                && mResetApp.isRunning()) {
                            mResetApp.stop();
                            if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS
                                    && mRestoreApp == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                                if (mTelematicAck == CpuComServiceConstants.TelematicServiceSetupAck.ACK_OK) {
                                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_ACK_OK);
                                    appManagerRestoreAppRequest();
                                } else {
                                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_ACK_NOK);
                                    showTbmErrorPopup();
                                    setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ,
                                            SystemSettingServiceConstant.DEFAULT_INT_VALUE);
                                }
                                return;
                            } else if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ) {
                                if (mTelematicAck == CpuComServiceConstants.TelematicServiceSetupAck.ACK_KO) {
                                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                            "Restore app Req Ack ok" + mTelematicAck);
                                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_REQ_ACK_OK);
                                    showTbmErrorPopup();
                                } else {
                                    if (mAppManagerAck == SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                                "Restore app Req success" + mTelematicAck);
                                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RESET_APP_REQ_ACK_OK);
                                        notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                                        mPopupControlManager.dismissResetPopup();
                                        restoreAppsSuccess();
                                    } else {
                                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                                "Restore app Req failed" + mTelematicAck);
                                        notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ERR,
                                                VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                                        restoreAppsFailed();
                                    }
                                }
                            } else {
                                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                        "Restore app Req " + mTelematicKind);
                            }
                        } else {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "Telematic ACK not required");
                        }
                        mTelematicKind = 0;

                        if (data.length > SystemSettingServiceConstant.VehicleSetupDataPosition.PRIVACY_MODE_POSITION
                                && data[SystemSettingServiceConstant.VehicleSetupDataPosition.PRIVACY_MODE_POSITION]
                                != mTelematicServiceSetup.getPrivacyMode()) {
                            mTelematicServiceSetup.setPrivacyMode(data[SystemSettingServiceConstant
                                    .VehicleSetupDataPosition
                                    .PRIVACY_MODE_POSITION]);
                            mUtil.getVehicleServicePropertyConstant(
                                    VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                                    VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                                    data[SystemSettingServiceConstant
                                            .VehicleSetupDataPosition.PRIVACY_MODE_POSITION]);
                            notifyStatus(
                                    VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                            .GEOLOCATION));


                        }
                    }
                }


            }
        }

    }


    /**
     * @brief Method to send CFG request.
     * @param kind : Setting Kind value.
     * @param value : Setting value.
     */
    private void sendCfgRequest(int kind, int value) {
        int actualValue = mUtil.getActualValue(kind, value);
        sendCfgSettingsRequest(kind, actualValue);

    }

    /**
     * @param data : Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingCommandGwcI2StatusNotification(byte[] data) {
        int mData = mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER);
        if (data.length > 2 && data[2] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {

            if (mUtil.isProfileSettingsFromCloud(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER)
                && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                mPersonalAccountConnectedProfileManager
                    .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants.Kind
                        .FUEL_SAVER_DISPLAY_IN_CLUSTER, (int) data[2]);
                mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                    .FUEL_SAVER_DISPLAY_IN_CLUSTER, (int) data[2]);
            } else {
                mUtil.getVehicleServicePropertyConstant(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        data[2]);
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_FUEL_SAVER_TIMER, mData);
                if (data[2] != mData) {
                    mFuelSaverDisplayTimer.onTimerStopped();
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "FUEL_SAVER_DISPLAY_IN_CLUSTER_Timer not stopped ");
                }
                if (!mFuelSaverDisplayTimer.isRunning()) {
                    notifyStatus(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                                    .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER));
                } else {

                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "FUEL_SAVER_DISPLAY_IN_CLUSTER_Timer not notified ");

                }
                mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                        mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants
                          .Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER));
            }

        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "FUEL_SAVER_DISPLAY_IN_CLUSTER_EXIT ");
        }
    }

    /**
     * @param data : Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingCommandGwlinCI2StatusNotification(byte[] data) {
        entryLog();
        if (data.length > 7 && data[7] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
            TraceLog.log(Log.INFO, "PAM", "Mode " + (int) data[7]);
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE, data[7]);
            if (!mPamAlrmMainSettingsTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
            } else {
                TraceLog.log(Log.INFO, "PAM", "Timer not notified");
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
        } else {
            TraceLog.log(Log.INFO, "PAM", "setSettingCommandGWLinCI2StatusNotification invalid data "
                    + (Arrays.toString(data)));
        }
        exitLog();
    }

    /**
     * @param data : Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingCommandPtsStatusNotification(byte[] data) {
        entryLog();
        TraceLog.log(Log.INFO, "PAM", "Front/Rear - " + Arrays.toString(data));
        int teenKeyPresent = getStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE);

        if (data.length > 0 && data[0] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && teenKeyPresent != SysInterfaceConstant.DEFAULT_SETTING_VALUE_TRUE) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME, data[0]);

            if (!mPamAlrmFrontTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME));
            } else {
                TraceLog.log(Log.INFO, "PAM", "Timer not notified front");
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_FRONT_VOLUME, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_FRONT_VOLUME));

        }

        if (data.length > 1 && data[1] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && teenKeyPresent != SysInterfaceConstant.DEFAULT_SETTING_VALUE_TRUE) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME, data[1]);

            if (!mPamAlrmRearTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME));
            } else {
                TraceLog.log(Log.INFO, "PAM", "Timer not notified front");
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_REAR_VOLUME, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_REAR_VOLUME));
        }
        if (data.length > 2 && data[2] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME, data[2]);

            if (!mKeyPamAlrmFrontTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME));
            } else {
                TraceLog.log(Log.INFO, "PAM", "Timer not notified front");
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .KEY_SENSE_PAM_ALERT_FRONT_VOLUME, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME));
        }
        if (data.length > 3 && data[3] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME, data[3]);

            if (!mKeySensePamAlrmRearTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME));
            } else {
                TraceLog.log(Log.INFO, "PAM", "Timer not notified front");
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .KEY_SENSE_PAM_ALERT_REAR_VOLUME, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME));
        }

        if (data.length > 4 && data[4] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && teenKeyPresent != SysInterfaceConstant.DEFAULT_SETTING_VALUE_TRUE) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.SAFETY_AND_ASSISTANCE,
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE, data[4]);

            if (!mPamAlertSoundDiplayTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE));
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_SOUND_DISPLAY_MODE, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_SOUND_DISPLAY_MODE));
        }

        if (data.length > 5 && data[5] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND, data[5]);
            if (!mKeySensePamAlrmSoundMainSettingsTimer.isRunning()) {
                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND));
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .KEY_SENSE_PAM_ALERT_MODE_SOUND, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND));
        }
        if (data.length > 6 && data[6] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
            mUtil.getVehicleServicePropertyConstant(VsmServiceInterfaceConstants.Kind.KEY_SENSE,
                    VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE, data[6]);

            if (!mKeySensePamAlrmMainSettingsTimer.isRunning()) {

                notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE,
                        mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.KEY_SENSE_PAM_ALERT_MODE));
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .KEY_SENSE_PAM_ALERT_MODE, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.KEY_SENSE_PAM_ALERT_MODE));
        }

        exitLog();
    }


    /**
     * @param data : Cpu command data array.
     * @brief Method to set TBM reset response data.
     */
    private void setVehicleServiceSetupCommandwl(byte[] data) {
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_TELEMATIC_RESPONSE, new Integer[]{
            (int) data[SystemSettingServiceConstant.TbmResetDataPosition.PRIVACY_MODE_POSITION],
            (int) data[SystemSettingServiceConstant.TbmResetDataPosition.RESTORE_APP_POSITION],
            (int) data[SystemSettingServiceConstant.TbmResetDataPosition.CLEAR_PERSONAL_DATA_POSITION],
            (int) data[SystemSettingServiceConstant.TbmResetDataPosition.RESTORE_DEFAULT_SETTING_POSITION],
            (int) data[SystemSettingServiceConstant.TbmResetDataPosition.CLEAR_PERSONAL_DATA_POSITION]});

        if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ
                || mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION
                || mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "Service_Setup: Rejected WL" + mTelematicKind);
            return;
        }
        if (data.length > SystemSettingServiceConstant.TbmResetDataPosition
                .NON_RECEPTION_SIGNAL) {
            int mReceipt = data[SystemSettingServiceConstant.TbmResetDataPosition
                    .NON_RECEPTION_SIGNAL];
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RECEIPT_VALUE, mReceipt);
            int vehicleModel = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_VEHICLE_MODEL);
            if (mReceipt == CpuComServiceConstants.TelematicServiceSetupAckNonReception
                    .NOT_RECEIPT) {
                if (mTelematicKind == VsmServiceInterfaceConstants.Kind.GEOLOCATION) {
                    handleNonReceptionStatus(SystemSettingServiceConstant.GEOLOCATION,
                            vehicleModel);
                } else if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS) {
                    handleNonReceptionStatus(SystemSettingServiceConstant.RESTORE_APP,
                            vehicleModel);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "Service_Setup: mTelematicKind " + mTelematicKind);
                }
            } else {
                int mTelematicAck = data[SystemSettingServiceConstant.TbmResetDataPosition
                        .TELEMATICSETUP_ACK_TBM_POSITION];
                if (data.length > SystemSettingServiceConstant.TbmResetDataPosition.TELEMATICSETUP_ACK_TBM_POSITION) {
                    int mRestoreApp = data[SystemSettingServiceConstant.TbmResetDataPosition
                            .RESTORE_APP_POSITION];
                    //CACDF-152965: To stop timer if Non_Reception_Signal is Receipt(0)
                    if (mResetApp.isRunning()) {
                        mResetApp.stop();
                    }
                    mNotRecepeitCount = 0;
                    mTbmResetnotification.setTelematicSetupAckTbm((byte) mTelematicAck);
                    if (mTelematicAck != CpuComServiceConstants.TelematicServiceSetupAck.NO_ACK_REQUIRED
                            && mResetApp.isRunning()) {
                        mResetApp.stop();
                        if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS
                                && mRestoreApp == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                            if (mTelematicAck == CpuComServiceConstants.TelematicServiceSetupAck.ACK_OK) {
                                appManagerRestoreAppRequest();
                            } else {
                                showTbmErrorPopup();
                                setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ,
                                        SystemSettingServiceConstant.DEFAULT_INT_VALUE);
                            }
                        } else if (mTelematicKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ) {
                            if (mTelematicAck == CpuComServiceConstants.TelematicServiceSetupAck.ACK_KO) {
                                showTbmErrorPopup();
                            } else {
                                if (mAppManagerAck == SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                                    notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ACK,
                                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                                    mPopupControlManager.dismissResetPopup();
                                    restoreAppsSuccess();
                                } else {
                                    notifyStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_ERR,
                                            VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE);
                                    restoreAppsFailed();
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "TELEMATIC SERVICE WL, VALUE : " + mTelematicKind);
                        }
                    }
                }
                mTelematicKind = 0;

                if (data.length > SystemSettingServiceConstant.TbmResetDataPosition.PRIVACY_MODE_POSITION
                        && data[SystemSettingServiceConstant.TbmResetDataPosition.PRIVACY_MODE_POSITION]
                        != mTbmResetnotification.getPrivacyMode()) {

                    mTbmResetnotification.setPrivacyMode(data[SystemSettingServiceConstant.TbmResetDataPosition
                            .PRIVACY_MODE_POSITION]);
                    mUtil.getVehicleServicePropertyConstant(
                            VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                            VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                            data[SystemSettingServiceConstant
                                    .TbmResetDataPosition.PRIVACY_MODE_POSITION]);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                            mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                                    .GEOLOCATION));
                }
            }
        }
    }


    /**
     * @brief Method to set TBM Status response data.
     * @param data : Cpu command data array.
     */
    private void setStatusTbmCommand(byte[] data) {
        entryLog();
        if (data.length > SystemSettingServiceConstant.TbmStatusDataPosition.GPSFAILSTATUS) {
            byte failStatus = data[SystemSettingServiceConstant.TbmStatusDataPosition.GPSFAILSTATUS];
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "FAIL_STATUS :" + failStatus);
            if (failStatus == CpuComServiceConstants.GeoLocationFailStatus.FAIL) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS,
                        VsmServiceConstants.GeoLocationFailStatus.FAIL);
                notifyStatus(VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS,
                        VsmServiceConstants.GeoLocationFailStatus.FAIL);
            } else if (failStatus == CpuComServiceConstants.GeoLocationFailStatus.NOT_FAIL) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS,
                        VsmServiceConstants.GeoLocationFailStatus.NOT_FAIL);
                notifyStatus(VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS,
                        VsmServiceConstants.GeoLocationFailStatus.NOT_FAIL);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "GEO LOC Fail status :" + data);
            }
        }
        exitLog();
    }

    /**
     * @param toneType : Type of tone to be played.
     * @brief This method is called to play confirmation tone based on the tone type.
     */
    public void playConfirmationTone(int toneType) {
        entryLog();
        mAudioControlManager.playConfirmationTone(toneType);
        TraceLog.log(Log.ERROR, SystemSettingServiceConstant.TAG,
                "SSS ConfirmationTone played:" + toneType);
        exitLog();
    }

    /**
     * @param settingsId : Id of the setting
     * @brief Method to show popup Validation
     */
    private void showPopupValidation(int settingsId) {
        String popUpTitle = "";
        String popUpContent = "";
        int popupId = SystemSettingServiceConstant.PopUpId.INVALID;
        int marketValue = getStatus(VsmServiceInterfaceConstants.Kind.PROXI_MARKET_AREA);
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();

        switch (settingsId) {

            case VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER:
                popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESET_APP_DRAWER_TITLE);
                popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.POPUP_RESET_APP_DRAWER_CONTENT);
                mResetKind = VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER;
                popupId = SystemSettingServiceConstant.PopUpId.RESET_APP_DRAWER;
                break;
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION:
                popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESTORE_APPS_TITLE);
                popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESTORE_APPS_CONTENT);
                mResetKind = VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION;
                popupId = SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS;
                break;
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION:
                popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESTORE_SETTING_DEFAULT_TITLE);
                popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESTORE_SETTING_DEFAULT_CONTENT);
                mResetKind = VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION;
                popupId = SystemSettingServiceConstant.PopUpId.RESET_RESTORE_SETTINGS;
                break;
            case VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION:
                popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.CLEAR_PERSONAL_DATA_TITLE);
                popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.CLEAR_PERSONAL_DATA_CONTENT);
                mResetKind = VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION;
                popupId = SystemSettingServiceConstant.PopUpId.RESET_CLEAR_PERSONAL_DATA;
                break;
            case VsmServiceInterfaceConstants.Kind.RESET_MODEM_RESET:
                popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.MODEM_RESET_TITLE);
                popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.MODEM_RESET_CONTENT);
                mResetKind = VsmServiceInterfaceConstants.Kind.RESET_MODEM_RESET;
                popupId = SystemSettingServiceConstant.PopUpId.RESET_MODEM_RESET;
                break;

            case VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION:
                popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESET_WIFI_PROJECTION_TITLE);
                popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESET_WIFI_PROJECTION_CONTENT);
                mResetKind = VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION;
                popupId = SystemSettingServiceConstant.PopUpId.RESET_WIFI_PASSWORD;
                break;

            case VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET:
                popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.RESET_FACTORY_RESET_TITLE);
                if (screenSize != CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    if (marketValue == SysInterfaceConstant.MarketAreaProxy.EMEA) {
                        popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT_MAIN)
                                + SystemSettingServiceConstant.NEWLINE
                                + SystemSettingServiceConstant.NEWLINE
                                + Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT_SUB);
                        log(Log.INFO, SystemSettingServiceConstant.TAG, "RESET_FACTORY_RESET_8.4_EMEA"
                                + popUpContent);
                    } else {
                        popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT)
                                + SystemSettingServiceConstant.NEWLINE
                                + SystemSettingServiceConstant.NEWLINE
                                + Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT_NEW);
                        log(Log.INFO, SystemSettingServiceConstant.TAG, "RESET_FACTORY_RESET_8.4"
                                + popUpContent);
                    }
                } else {
                    if (marketValue == SysInterfaceConstant.MarketAreaProxy.EMEA) {
                        popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT_MAIN)
                                + Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT_SUB);
                        log(Log.INFO, SystemSettingServiceConstant.TAG, "RESET_FACTORY_RESET_7_EMEA"
                                + popUpContent);
                    } else {
                        popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT)
                                + SystemSettingServiceConstant.NEWLINE
                                + SystemSettingServiceConstant.NEWLINE
                                + Utils.getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.RESET_FACTORY_RESET_CONTENT_NEW);
                        log(Log.INFO, SystemSettingServiceConstant.TAG, "RESET_FACTORY_RESET_7"
                                + popUpContent);
                    }
                }
                mResetKind = VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET;
                popupId = SystemSettingServiceConstant.PopUpId.RESET_FACTORY_RESET;
                break;
            default:
                TraceLog.log(SystemSettingServiceConstant.TAG, "setting id does not exist");
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_ID_NOT_EXIST_FOR_POPUP);
                break;
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "showPopup settingsId : " + settingsId + "  popUpTitle  : " + popUpTitle
                        + "popUpContent" + popUpContent);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SHOWPOPUP_SETTINGS_ID,
                settingsId);
        showPopup(popupId, popUpTitle, popUpContent,
                SystemSettingServiceConstant.PopupType.THREE_BUTTON_POPUP,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                SystemSettingServiceConstant.POPUP_TIMEOUT, settingsId);
    }

    /**
     * @brief Method to set application context and registering to CpuCom Binder Listener.
     */
    @Override
    public void setContext(Context context) {
        entryLog();
        Log.d("SYS_APP_TIME", "setContext() entry");
        this.mContext = context;
        IsmManager.getInstance().bindService(mContext);
        mIsSetContextReceived = true;
        mDateTimeMap = new PropertyCmdConstant().dateAndTimeListConstant(mContext);
        mSystemDateTimeMap = new PropertyCmdConstant().getSystemTimeDateConstant();
        mLocaionTracker = new LocationTracker(mContext);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mDateTimePref = mContext.getSharedPreferences(
                SystemSettingServiceConstant.DATE_TIME_SHARED_PREF, 0);
        StatusBarSupport.init(mContext);
        PrivacyManager.init(mContext);
        PrivacyManager.getInstance(this);
        mLoggerInstance.info(SystemSettingServiceLogId.STATUSBAR_SUPPORT_INIT_INVOKED);
        TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                "Statusbar support init invoked");
        SystemSettingsFormatter.getInstance().setContext(context);
        addPopupShowList();
        TraceLog.log(Log.INFO, "DEFAULT_TIME", "setContext() getDefaultYear : "
                + Util.getDefaultYear() + ", isIsDefualtYearSet : " + Util.isIsDefualtYearSet());
        if (Util.getDefaultYear() > 0 && Util.isIsDefualtYearSet()) {
            setDefaultDateTime();
        }
        mContext.getContentResolver().unregisterContentObserver(mDevelopmentSettingObserver);
        mContext.getContentResolver().unregisterContentObserver(mAdbObserver);
        if (!mUtil.isPNetArchitecture()) {
            mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
            mIpcInterfaceManager.bindIpcManagerService(mContext);
        }
        exitLog();
    }

    /**
     * @brief Method to initialize Time Zone.
     * @param context : context
     */
    private void initializeTimeZone(Context context) {
        new Thread(() -> {
            mTimeZoneEngine = TimeZoneEngine.initialize(context);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_TIMEZONE_INIT);
            handleGpsEnabled(false);
            if (mTimeZoneOffsetCorrectionNeeded == true) {
                handleGpsTime();
            }
        }).start();
    }

    /**
     * @brief Method to set all the feature need to show popup.
     */
    private void addPopupShowList() {
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
                .RESET_APP_DRAWER_TO_DEFAULT_ORDER);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
                .RESET_RESTORE_APPS_USER_ACTION);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
                .RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
                .RESET_CLEAR_PERSONAL_DATA_USER_ACTION);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
                .RESET_MODEM_RESET);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
                .RESET_WIFI_PASSWORD_PROJECTION);
        mFeatureListShowPopup.add(VsmServiceInterfaceConstants.Kind
                .RESET_FACTORY_RESET);
    }

    /**
     * @param kind : setting type
     * @return int : setting value
     * @brief Get setting status
     */
    @Override
    public int getStatus(int kind) {
        entryLog();
        int value = SysInterfaceConstant.INVALID_VALUE;
        if (kind == SysInterfaceConstant.Kind.SAM_STATUS) {
            value = mSamManager.getSamStatus();
            TraceLog.log(Log.INFO, "SAM", "getStatus Value " + value);
        } else if (mDateTimeMap != null && mDateTimeMap.containsKey(kind)) {
            value = getDateTimeValues(kind);
        } else if (kind == VsmServiceInterfaceConstants.Kind.DEVICE_MAMAGER
                || kind == VsmServiceInterfaceConstants.Kind.THREE_WAY_CALL_STATUS) {
            value = PhoneControlManager.getInstance().getProperty(kind);
        } else if (mPhoneBluetoothList.contains(kind)) {
            value = DeviceControlManager.getInstance().getProperty(kind);
        } else if (mAudioSettingsList.contains(kind)) {
            value = MediaSettingManager.getInstance().getProperty(kind);
        } else if (mCameraSettingsList.contains(kind)) {
            value = NormalRvcServiceManager.getInstance().getCameraStatus(kind);
        } else if (kind == SysInterfaceConstant.Kind.TRAILER_PROGRAM_STATUS) {
            value = NormalRvcServiceManager.getInstance().getTrailerSvcSettingsProgramStatus();
        } else if (kind == SysInterfaceConstant.Kind.TRAILER_CONNECTION_STATUS) {
            TraceLog.log(Log.INFO, "SystemSettingsManager:", "Kind is Trailer Connection Status");
            value = NormalRvcServiceManager.getInstance().getTrailerSvcConnectionStatus();
        } else if (kind == SysInterfaceConstant.Kind.TRAILER_LENGTH
                || kind == SysInterfaceConstant.Kind.TRAILER_WIDTH
                || kind == SysInterfaceConstant.Kind.TRAILER_CAMERA_HEIGHT
                || kind == SysInterfaceConstant.Kind.TRAILER_TYPE) {
            value = NormalRvcServiceManager.getInstance().getTrailerSettingsValue(kind);
        } else if (isTelematicKind(kind)) {
            if (kind == VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER
                    || kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE
                    || kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_SOUND_DISPLAY_MODE
                    || kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME
                    || kind == VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME
                    || kind == VsmServiceInterfaceConstants.Kind.TBM_GPS_FAIL_STATUS
                    || kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION
                    || kind == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE
                    || kind == VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME) {

                    value = mPropertyValueMap.get(kind);

            } else if (kind == VsmServiceInterfaceConstants.Kind.GEOLOCATION) {

                if (SystemSettingsFormatter.getInstance().getVehicleModel()
                        .equalsIgnoreCase(VsmServiceInterfaceConstants
                                .VehicleModelString.G_CHEROKEE) || mUtil.isDT25()) {
                    value = mUtil.getActualValue(kind, mPropertyValueMap.get(kind));
                }

            } else {
                value = mVsmServiceInterfaceManager.getStatus(kind);
            }
        } else if (mRadioSetupReqResMap.containsKey(kind)) {
            if (mPropertyValueMap.containsKey(mRadioSetupReqResMap.get(kind))) {
                value = mPropertyValueMap.get(mRadioSetupReqResMap.get(kind));
            } else {
                value = SystemSettingServiceConstant.INITIAL_VALUE;
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.WORKING_CONDITION) {
            value = mWorkingModeStatus;
        } else if (mPropertyValueMap != null && kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION
                && mPropertyValueMap.containsKey(kind)) {
            value = mPropertyValueMap.get(kind);
            if (value == SystemSettingServiceConstant.INVALID_INT_VALUE) {
                value = mPersonalAccountManager.getParticularKindValue(kind);
            }
        } else if (kind == VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE) {
            value = mVsmServiceInterfaceManager.getStatus(kind);
        } else if (mPropertyValueMap != null && mPropertyValueMap.containsKey(kind)
                && kind != VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE) {
            value = mPropertyValueMap.get(kind);
        } else if (kind == VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION) {
            //Get value form shared preference
            value = getDisplayPhoneRepetition();
            //Get value form hashmap if shared preference value is invalid
            if (value == SystemSettingServiceConstant.INVALID_INT_VALUE
                    && mPropertyValueMap != null && mPropertyValueMap.containsKey(kind)) {
                value = mPropertyValueMap.get(kind);
            }
            value = mPersonalAccountManager.getParticularKindValue(kind);
        } else if (kind == SysInterfaceConstant.Kind.DAY_NIGHT_STATUS) {
            value = mDayNightModeStatus;
        } else if (kind == SysInterfaceConstant.Kind.ENCRYPT_STORAGE_TYPE) {
            value = getStorageType();
        } else if (kind == SysInterfaceConstant.Kind.PROXI_VEHICLE_MODEL) {
            value = getVehicleModel();
        } else if (mPropertyValueMap != null && kind == SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY) {
            value = mPropertyValueMap.get(kind);
        } else if (kind == SysInterfaceConstant.Kind.SECOND_APP_PACKAGES_LIST) {
            value = AppManager.getInstance().getAppManagerNotificationReceivedStatus();
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Invalid Setting id - " + kind);
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_SETTING_ID_NOT_EXIST);
        }
        TraceLog.log(SystemSettingServiceConstant.TAG, "getStatus kind - " + kind
                + " value -" + value);
        exitLog();
        return value;
    }

    /**
     * @brief Method to request volume level.
     */
    public void getAllVolumeLevel () {
        entryLog();
        MediaSettingManager.getInstance().getAllVolumeLevel();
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
     * @brief Method to call when service connection is successfully connected to CPUComeService.
     */
    @Override
    public void onCpuComServiceBinderReceived() {
        entryLog();
        mCpuComServiceBinderReceived = SystemSettingServiceConstant.DEFAULT_BOOLEAN_TRUE_VALUE;
        mVehicleCpuComManager.subscribeList(getCmdList(), mCpuComServiceListener);
        mVehicleCpuComManager.subscribeError(mCpuComServiceErrorListener);
        sendOutsideRtcRequest();
        if (mUtil.isPNetArchitecture()) {
            mVehicleCpuComManager.sendCommand(new CbcI4StatusRequest());
            mVehicleCpuComManager.sendCommand(new Gwc12GettingRequest());
            mVehicleCpuComManager.sendCommand(new GwLin12GettingRequest());
            mVehicleCpuComManager.sendCommand(new PtsChimeStatGettingRequest());
            //send command to get the operation mode status
            mVehicleCpuComManager.sendCommand(new InteractionStatusRequest());
        } else {
            //send command to get the ignition status
            mVehicleCpuComManager.sendCommand(new BhBcm1StatusGettingRequest());
            mVehicleCpuComManager.sendCommand(new BhBcm2StatusGettingRequest());
            mVehicleCpuComManager.sendCommand(new InteractionStatusRequest());
            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.HDCC
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DT
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DS
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.RU
                    || !mUtil.isDT25()) {
                //send command to get IPC time
                mVehicleCpuComManager.sendCommand(new IpcTimeRequest());

            }
            mVehicleCpuComManager.sendCommand(new StatusTbmRequest());
        }
        exitLog();

    }

    /**
     * @brief Method to set the time in calender.
     */
    public void setVehicleTime() {
        entryLog();
        Calendar calendar = Calendar.getInstance();


        int rcvIpcYear = mTimeDateStatus.getYear();
        int rcvIpcHour = mTimeDateStatus.getHour();
        int rcvIpcMinute = mTimeDateStatus.getMinute();
        if (rcvIpcYear < SystemSettingServiceConstant.MIN_DEFAULT_YEAR) {
            rcvIpcYear = SystemSettingServiceConstant.MIN_DEFAULT_YEAR;
        } else if (rcvIpcYear > SystemSettingServiceConstant.MAX_DEFAULT_YEAR) {
            rcvIpcYear = SystemSettingServiceConstant.MAX_HU_DEFAULT_YEAR;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "SET VEHICLE TIME, VALUE : " + rcvIpcYear);
        }

        if (rcvIpcHour < SystemSettingServiceConstant.INITIAL_VALUE
                || rcvIpcHour > SystemSettingServiceConstant.MAX_24_HOUR_VALUE) {
            rcvIpcHour = calendar.get(Calendar.HOUR_OF_DAY);
        }

        if (rcvIpcMinute < SystemSettingServiceConstant.INITIAL_VALUE
                || rcvIpcMinute > SystemSettingServiceConstant.MAX_MINUTE_VALUE) {
            rcvIpcMinute = calendar.get(Calendar.MINUTE);
        }

        int rcvIpcMonth = mTimeDateStatus.getMonth() - 1;
        if (rcvIpcMonth < SystemSettingServiceConstant.INITIAL_VALUE
                || rcvIpcMonth > SystemSettingServiceConstant.MAX_CALENDER_MONTH_VALUE) {
            rcvIpcMonth = calendar.get(Calendar.MONTH);
        }

        int rcvIpcDay = mTimeDateStatus.getDay();
        if (rcvIpcDay < SystemSettingServiceConstant.INITIAL_VALUE_ONE
                || rcvIpcDay > SystemSettingServiceConstant.MAX_DAY_VALUE) {
            rcvIpcDay = calendar.get(Calendar.DATE);
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_SET_VEHICLE_TIME_IPC_TIME_VALID,
                "setVehicleTime " + rcvIpcDay + "/" + rcvIpcMonth + "/"
                        + rcvIpcYear + "/" + rcvIpcHour + "/" + rcvIpcMinute);

        calendar.set(rcvIpcYear, rcvIpcMonth, rcvIpcDay, rcvIpcHour, rcvIpcMinute);
        setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.IPC, false);
        mRtcSaveTimeFlag = true;
        mVehicleTimeSet = true;
        sendOutsideRtcRequest();
        saveCurrentTime();
        exitLog();
    }

    /**
     * @brief Method to notify date and time.
     */
    public void notifyDateTime() {
        notifyStatus(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                getDateTimeValues(SysInterfaceConstant.Kind.SET_TIME_HOURS));
    }


    /**
     *Function to send the OutsideRTC
     */
    public void sendOutsideRtcRequest() {
        entryLog();
        if (!mOnAppStopReceived) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_GET_RTC_TIME_RESPONSE_SENT);
            //send command to start listening of out side Rtc Get Request
            mVehicleCpuComManager.sendCommand(new OutsideRtcGetRequest());
        }
        exitLog();
    }

    /**
     * @brief Method to do Secure time operation.
     */
    private void calculateSecureTime() {
        entryLog();
        sendOutsideRtcRequest();
        exitLog();
    }

    /**
     * function to validate and calculate secure time
     */
    private void receiveOutsideRtcResponse() {
        entryLog();
        if (mCheckOutSideRtcResponse) {
            TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                    "OutSide RTC response received.");
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYS_RTC_RECEIVED);
            if (mRtcGetResStructucture.checkRtcValid()) {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "OutSide RTC response received and valid");
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYS_VALID_RTC_RECEIVED);

                TraceLog.log(Log.INFO, "TIMERESET", "getVehicleTimeSet " + mVehicleTimeSet);
                if (mVehicleTimeSet && mRtcSaveTimeFlag) {
                    saveRtcTime();
                }

                if (mVehicleTimeSet) {
                    TraceLog.log(Log.INFO, "TIMERESET",
                            "mVehicleTimeSet already set return from receiveoutsidertcresponse()");
                    return;
                }
                if (mSecureTime != null && mSecureTime.length == 6) {
                    TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                            "mSecureTime already set");
                } else {
                    mSecureTime = new int[]{
                            mRtcGetResStructucture.getResultYear(),
                            mRtcGetResStructucture.getMonth(),
                            mRtcGetResStructucture.getDay(),
                            mRtcGetResStructucture.getHour(),
                            mRtcGetResStructucture.getMinute(),
                    };
                    TraceLog.log(Log.INFO, "TIMERESET", "mSecureTime calculated " + Arrays.toString(mSecureTime));
                    if ((mUtil.isPNetArchitecture() || mPropertyValueMap
                            .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                            == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) && (!mRtcTimeValidFlag)) {
                        TraceLog.log(Log.INFO, "DATE_TIME", "RTC valid for the first time");
                        mRtcTimeValidFlag = true;
                        saveInitialOffset();
                    } else {
                        TraceLog.log(Log.INFO, "DATE_TIME", "RTC already valid & saveInitialOffset not done");
                    }
                }
            } else {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "OutSide RTC response received and not valid");
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYS_INVALID_RTC_RECEIVED);
            }
            handleGpsState(true);
        }
        exitLog();
    }

    /**
     * @brief This method saves Rtc time.
     */
    private void saveRtcTime() {
        entryLog();
        mRtcSaveTimeFlag = false;
        String rtcTime = mRtcGetResStructucture.getResultYear() + SystemSettingServiceConstant.DASH
                + mRtcGetResStructucture.getMonth() + SystemSettingServiceConstant.DASH
                + mRtcGetResStructucture.getDay() + SystemSettingServiceConstant.DASH
                + mRtcGetResStructucture.getHour() + SystemSettingServiceConstant.DASH
                + mRtcGetResStructucture.getMinute() + SystemSettingServiceConstant.DASH
                + mRtcGetResStructucture.getSecond();

        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RTC_TIME_SET, rtcTime);

        if (mDateTimePref != null) {
            SharedPreferences.Editor editor = mDateTimePref.edit();
            editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                    .RTC_TIME_YEAR, mRtcGetResStructucture.getResultYear());
            editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                    .RTC_TIME_MONTH, mRtcGetResStructucture.getMonth());
            editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                    .RTC_TIME_DATE, mRtcGetResStructucture.getDay());
            editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                    .RTC_TIME_HOUR, mRtcGetResStructucture.getHour());
            editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                    .RTC_TIME_MINUTE, mRtcGetResStructucture.getMinute());
            editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                    .RTC_TIME_SECONDS, mRtcGetResStructucture.getSecond());
            editor.commit();
        } else {
            Log.d("DATETIME", "saveRtcTime dateTimePref is null");
        }
        exitLog();
    }

    /**
     * @brief Method to do operation, once GPS is enabled.
     * @param isInitialCall : Is called initially
     */
    public void handleGpsEnabled(boolean isInitialCall) {
        entryLog();
        if (isInitialCall || checkGpsEnabled()) {
            mGpsTimeHandler.postDelayed(mGpsRunnable = () -> {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "Gps is enabled and making call to get GPS time.");
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYS_ENABLED_GPS);
                if (mPropertyValueMap.get(SysInterfaceConstant.Kind.PROXI_NAV_PRESENCE)
                        == SysInterfaceConstant.CommonProxy.PRESENT) {
                    mLocaionTracker.requestForGpsTime();
                    mGpsTimeHandler.removeCallbacks(mGpsRunnable);
                } else {
                    TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                            "handleGpsEnabled() PROXI is not present");
                }
            }, 0);
        } else {
            TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                    "Gps presence proxi is not enabled.");
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_HANDLE_GPS_ENABLE_GPS_DISABLED);
        }
        exitLog();
    }

    /**
     * @breif Status bar initialization.
     * @param statusBarSupport Instance object.
     */
    @Override
    public void onReady(PrivacyManager statusBarSupport) {
        mPrivacyManager = statusBarSupport;
    }

    /**
     * @brief Method to show Geolocation popup on start up.
     */
    public synchronized void handleGeolocationPopup() {
        entryLog();
        if (!mUtil.isPNetArchitecture()) {
            TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                    " mIsPrivacyListenerAdded " + isPrivacyListenerAdded());
            if (!FeatureSetServiceManager.getInstance().isFeatureSetInitialized()) {
                TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                        " FeatureSetServiceManager" + " not initialized return");
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_FEATURE_SET_NOT_INITIALIZED);
                return;
            }
            if (!isPrivacyListenerAdded()) {
                if (mPrivacyManager != null) {
                    setPrivacyListenerAddedStatus(true);
                    mPrivacyManager.addListener(mPrivacyListener);
                }

                TraceLog.log("GEO_TWICE_TRACE", "Privacylistener "
                        + " added to Status Bar");
            }

            int geoLocationPopupType = FeatureSetServiceManager.getInstance()
                    .getVsmIntFeature(VsmServiceInterfaceConstants.Kind.GEOLOCATION_POPUP);

            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_FSS_GDPR_STATUS, geoLocationPopupType);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_IS_GEOLOCATION_POPUP_SHOWN,
                    mIsGeolocationPopupShown);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_IS_FULL_HMI_DISPLAYED_STATUS, mIsFullHmiDisplayed);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_POPUP_ISM_SYSTEM_STATE, mSystemState.name());

            TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG, " Geolocation popup "
                    + "preconditions : FSS status " + geoLocationPopupType + " mIsGeolocationPopupShown "
                    + mIsGeolocationPopupShown + " mIsFullHmiDisplayed : " + mIsFullHmiDisplayed
                    + " mSystemState " + mSystemState + " mIsScreenOff : " + mIsScreenOff);
            if (mIgnitionOn) {
                mIsGeolocationPopupShown = false;
            }
            if (geoLocationPopupType != VsmServiceInterfaceConstants.INVALID_VALUE) {
                if (!mIsGeolocationPopupShown && isSystemStateValid(mSystemState, mIsFullHmiDisplayed)
                        && !mIsScreenOff) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_GEOLOCATION_NECESSARY);
                    TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                            "Geolocation popup necessary");

                    if (mPrivacyManager != null) {
                        boolean geolocationStatus = getGeoLocationStatusFromSharePref();
                        //Reset the count value again
                        mGeoLocationFetchCount = 0;
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_GEOLOCATION_STATUS, geolocationStatus);
                        TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG, "Current Geolocation"
                                + " status " + geolocationStatus + " mGeoLocationStatus : " + mGeoLocationStatus);
                        mIsGeolocationPopupShown = true;
                        mPrivacyManager.showPopupWithType(getType(geoLocationPopupType),
                                geolocationStatus);
                    }
                } else {
                    TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                            "Geolocation popup not necessary");
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_GEOLOCATION_NOT_NECESSARY);
                }
            } else {
                TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                        "Geolocation popup returned type as not required : "
                                + geoLocationPopupType);
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_GEOLOCATION_POPUP_TYPE_NOT_REQUIRED,
                        geoLocationPopupType);
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Geolocation not required for PNet");
        }
        exitLog();
    }

    /**
     * @brief Method to get the Geolocation popupType.
     */
    private EPrivacyPopupType getType(int geoLocationPopupType) {
        EPrivacyPopupType popupType = EPrivacyPopupType.NOT_DISPLAY;
        switch (geoLocationPopupType) {
            case SystemSettingServiceConstant.GeoLocationPopupType.NOT_DISPLAY:
                popupType = EPrivacyPopupType.NOT_DISPLAY;
                break;
            case SystemSettingServiceConstant.GeoLocationPopupType.SOS_FOR_332:
                popupType = EPrivacyPopupType.SOS_FOR_332;
                break;
            case SystemSettingServiceConstant.GeoLocationPopupType.SOS:
                popupType = EPrivacyPopupType.SOS;
                break;
            case SystemSettingServiceConstant.GeoLocationPopupType.SOS_WITH_HELP:
                popupType = EPrivacyPopupType.SOS_WITH_HELP;
                break;
            default:
                break;
        }
        return popupType;
    }

    private boolean getGeoLocationStatusFromSharePref() {
        SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
        int geolocationStatus = pref.getInt("GEOLOCATION_STATUS", VsmServiceInterfaceConstants.INVALID_VALUE);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "getSavedGeolocationStatus  : "
                + geolocationStatus + " mGeoLocationFetchCount : " + mGeoLocationFetchCount);
        if (mGeoLocationTimer.isRunning()) {
            mGeoLocationTimer.stop();
        }
        if (geolocationStatus == VsmServiceInterfaceConstants.INVALID_VALUE
                && mGeoLocationFetchCount < 2) {
            mGeoLocationFetchCount = mGeoLocationFetchCount + 1;
            mGeoLocationTimer.start();
        }
        mGeoLocationStatus = geolocationStatus;
        return  getSavedGeolocationStatus();
    }

    /**
     * @brief Method to get the saved Geolocation status.
     */
    private boolean getSavedGeolocationStatus() {
        if (mGeoLocationStatus == VsmServiceInterfaceConstants.INVALID_VALUE) {
            int vehicleModel = mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.PROXI_VEHICLE_MODEL);
            if (vehicleModel == VsmServiceInterfaceConstants.VehicleModel.TORO_MCA
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.B_UV
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.FASTBACK
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.COMPASS
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.D_UV
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.BEV
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.RENEGADE
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.PROMASTER
                    || vehicleModel == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                    || mUtil.isDT25()) {
                mGeoLocationStatus = VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE;
            } else {
                mGeoLocationStatus = VsmServiceInterfaceConstants.INITIAL_VALUE;
            }
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION,
                    mGeoLocationStatus);
        } else {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.GEOLOCATION, mGeoLocationStatus);
        }

        boolean status = mGeoLocationStatus == VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE;
        return status;
    }

    /**
     * @brief Method to save geolocation status
     */
    private void setGeolocationStatus() {
        entryLog();
        SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt("GEOLOCATION_STATUS", mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.GEOLOCATION));
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, " Geolocation saved to preferences local, status "
                + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.GEOLOCATION));
        editor.apply();
        exitLog();
    }

    /**
     * @brief Method to save geolocation status
     * @param systemState : Current System State from ISM service
     * @param isFullHmiDisplayed : Full HMI displayed status
     */
    private boolean isSystemStateValid(ESystemState systemState, boolean isFullHmiDisplayed) {
        entryLog();
        boolean isValid = (systemState == ESystemState.IDLE || ((systemState == ESystemState.TIMED
                || systemState == ESystemState.FULL) && isFullHmiDisplayed));
        TraceLog.log(SystemSettingServiceConstant.TAG, " isSystemStateValid , isValid " + isValid);
        exitLog();
        return isValid;
    }

    /**
     * @param kind : setting type
     * @return byte[] : setting value
     * @brief : Method to get setting status
     */
    @Override
    public byte[] getStatusInByteArray(int kind) {
        entryLog();
        byte[] value = null;
        if (mUtil.isDT25()) {
            if (kind == SysInterfaceConstant.Kind.TIME_AND_DATE_DT25) {
                value = getCurrentTimeInByte();
            }
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "getStatusInByteArray kind - " + kind);
        mLoggerInstance.info(SystemSettingServiceLogId.SSM_GET_STATUS_IN_BYTE_ARRAY, kind);
        exitLog();
        return value;
    }

    /**
     * @brief Method to do operation, once GPS is disabled.
     */
    public void setDefaultDateTime() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SETTING_DEFAULT_DATE);
        Calendar calendar = Calendar.getInstance();
        calendar.set(Util.getDefaultYear(), SystemSettingServiceConstant.DEFAULT_MONTH,
                SystemSettingServiceConstant.DEFAULT_DAY, SystemSettingServiceConstant.DEFAULT_HOUR,
                SystemSettingServiceConstant.DEFAULT_MINUTE);
        setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.DEFAULT, false);
        mVehicleTimeSet = false;
        exitLog();
    }

    /**
     * @brief Method to handle location information, on Location change Call back.
     */
    public void handleGpsTime() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SSM_HANDLE_GPS_TIME_GNSS_CORRECTION_STATUS,
                mGnssCorrectionStatus);
        if (mTimeZoneEngine != null) {
            mTimeZoneOffsetCorrectionNeeded = false;
            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.PROXI_NAV_PRESENCE)
                    == SysInterfaceConstant.CommonProxy.PRESENT) {
                if (!mLocaionTracker.getGpsTime()
                        .equals(SystemSettingServiceConstant.BLANK_STRING)) {

                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_TIME_RECEIVED);
                    String[] dateTime = mLocaionTracker.getGpsTime().split(" ");


                    if (dateTime.length < SystemSettingServiceConstant.INITIAL_VALUE_TWO) {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_TIME_DATETIME_LENGTH,
                                "Array length not satisfied: " + dateTime.length);
                        return;
                    }
                    String[] date = dateTime[SystemSettingServiceConstant.ZERO_INDEX]
                            .split("-");
                    String[] time = dateTime[SystemSettingServiceConstant.FIRST_INDEX]
                            .split(":");
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_TIME,
                            dateTime[SystemSettingServiceConstant.ZERO_INDEX]
                                    + dateTime[SystemSettingServiceConstant.FIRST_INDEX]);

                    mGpsTime = new int[]{
                            Integer.parseInt(date[0]),
                            Integer.parseInt(date[1]),
                            Integer.parseInt(date[2]),
                            Integer.parseInt(time[0]),
                            Integer.parseInt(time[1]),
                            Integer.parseInt(time[2]),
                    };

                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_LAT,
                            String.valueOf(mLocaionTracker.getLatitude()));
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_LONG,
                            String.valueOf(mLocaionTracker.getLongitude()));

                    // Get offset using time shape library by passing latitude and longitude.
                    Optional<ZoneId> zoneIds = mTimeZoneEngine.query(mLocaionTracker.getLatitude(),
                            mLocaionTracker.getLongitude());
                    if (zoneIds.isPresent()) {
                        ZoneId convertedZoneId = ZoneId.of(zoneIds.get().getId());
                        ZonedDateTime zonedDateTime = ZonedDateTime.now(convertedZoneId);
                        ZoneOffset zoneOffSet = zonedDateTime.getOffset();
                        mPropertyValueMap.put(SysInterfaceConstant.Kind.DATE_TIME_OFFSET,
                                (zoneOffSet.getTotalSeconds() * SystemSettingServiceConstant.SEC_TO_MILLI_SEC));
                        mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind.DATE_TIME_OFFSET,
                                zoneOffSet.getTotalSeconds() * SystemSettingServiceConstant.SEC_TO_MILLI_SEC);
                        PropertyValueConstant.getInstance().setDefaultValue(SysInterfaceConstant.Kind.DATE_TIME_OFFSET,
                                (zoneOffSet.getTotalSeconds() * SystemSettingServiceConstant.SEC_TO_MILLI_SEC));

                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_ZONE_OFFSET,
                                (zoneOffSet.getTotalSeconds() * SystemSettingServiceConstant.SEC_TO_MILLI_SEC));
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_TIMEZONE_IDS_NOT_PRESENT);
                    }

                    if (mGnssCorrectionStatus == SystemSettingServiceConstant.GNSS_CORRECTION_COMPLETED) {
                        mGnssCorrectionStatus = SystemSettingServiceConstant.GNSS_CORRECTION_NA;
                        if (!isGpsTimeReUpdateNeeded()) {
                            mLoggerInstance.info(SystemSettingServiceLogId.SSM_GPS_TIME_RETRY_NOT_REQUIRED);
                            return;
                        } else {
                            mLoggerInstance.info(SystemSettingServiceLogId.SSM_GPS_TIME_RETRY_REQUIRED);
                        }
                    }

                    boolean compareGpsSecureTimeStatus = compareGpsSecureTime();
                    if (compareGpsSecureTimeStatus) {
                        mSecureTime = mGpsTime;
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SYNC_WITH_GPS_STATUS,
                                getStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS));
                        timeAdjustmentCalculation((SystemSettingServiceConstant.ONE_MIN_TO_SEC - mGpsTime[5]));
                    }
                }
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.GPS_TIME_TAG,
                        "handleGpsTime() PROXI is not present");
            }
        } else {
            TraceLog.log(Log.INFO, "GPS_TIME", "handleGpsTime() mTimeZoneEngine is null return from method");
            mTimeZoneOffsetCorrectionNeeded = true;
        }
        exitLog();
    }

    private void rtcTimeCorrectionByGpsTime() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.GPS_RTC_TIME_CORRECTION);
        if (!mRtcRequestSent && mGpsTime != null) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_RTC_CORRECTION);
            mRtcRequestSent = true;
            int[] updatedTime = new int[]{
                    mGpsTime[SystemSettingServiceConstant.YEAR_INDEX],
                    mGpsTime[SystemSettingServiceConstant.MONTH_INDEX],
                    mGpsTime[SystemSettingServiceConstant.DATE_INDEX],
                    mGpsTime[SystemSettingServiceConstant.HOUR_INDEX],
                    mGpsTime[SystemSettingServiceConstant.MINUTE_INDEX]
                + SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE,
            };
            mTimeAndDate = new TimeAndDate(updatedTime, SystemSettingServiceConstant.State.NEW_SET_TIME);
            mVehicleCpuComManager.sendCommand(new OutSideRtcSetRequest(mTimeAndDate));
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_STC_TO_RTC_REQUEST_SEND);
        }
        exitLog();
    }

    /**
     * @brief Method to calculate time adjustment
     * @param seconds : Gps seconds
     */
    private void timeAdjustmentCalculation(int seconds) {
        TraceLog.entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_TIME_ADJUSTMENT_CALCULATION,
                seconds);

        //Setting Vehicle Time to Gps Time
        onTimeAdjustmentCompletion();

        if (checkGpsEnabled()) {
            TraceLog.log(Log.INFO, "GPS_TIME", "timeAdjustmentCalculation() checkGpsEnabled="
                    + checkGpsEnabled());
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_TIME_ADJUSTMENT_TIMER_STARTED);
            mTimeAdjustmentTimer.stop();
            mTimeAdjustmentTimer.setTimeOut(seconds * SystemSettingServiceConstant.SEC_TO_MILLI_SEC);
            mTimeAdjustmentTimer.start();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to execute after Time Adjustment is completed
     */
    private void onTimeAdjustmentCompletion() {
        TraceLog.entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_TIME_ADJUSTMENT_COMPLETED);
        if (!SystemSettingsFormatter.getInstance().getVehicleModel()
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                || !(mUtil.isDT25())) {
            if (checkGpsEnabled()) {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "Vehicle time is set as Gps time without offset calculation.");
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_VEHICLE_TIME_SET_AS_GPS_TIME);

                Calendar currentCalendar = Calendar.getInstance();
                if (mSecureTime != null && mSecureTime.length == 6) {
                    currentCalendar.set(mSecureTime[0], mSecureTime[1] - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                            mSecureTime[2], mSecureTime[3], mSecureTime[4], mSecureTime[5]);
                    currentCalendar.setTimeInMillis(currentCalendar.getTimeInMillis()
                            + mPropertyValueMap.get(SysInterfaceConstant.Kind.DATE_TIME_OFFSET));
                } else if (mSecureTime != null && mSecureTime.length == 5) {
                    currentCalendar.set(mSecureTime[0], mSecureTime[1] - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                            mSecureTime[2], mSecureTime[3], mSecureTime[4]);
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SECURE_TIME_SECONDS_NA);
                } else {
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "TIME ADJ, VALUE : " + mSecureTime);
                }
                setSystemTimeClock(currentCalendar, SystemSettingServiceConstant.TimeChangeReason.GPS, true);
                mLocaionTracker.setGpsTime(true);
                mVehicleTimeSet = true;
                mRtcDiffTimeCalculated = true;
                mRtcSaveTimeFlag = true;
                sendOutsideRtcRequest();
                saveCurrentTime();
                mInitialDateTimeIsSet = true;
                if ((!mInitialTimeVisibilityIsSet) && mPersonalAccountManager.checkAccountIsLoaded()) {
                    enableDisableTime();
                }

                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR, mGpsTime[0]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH, mGpsTime[1] - SystemSettingServiceConstant
                        .INITIAL_VALUE_ONE);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY, mGpsTime[2]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS, mGpsTime[3]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES, mGpsTime[4]);
                sendTelematicTimeDate();
                notifyDateTime();
            } else {
                handleGpsState(false);
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "GPS time is received, Sync with gps option is off. so gps time will not set");
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_TIME_NOT_SET);

            }
        }

        if (!mRtcRequestSent) {
            TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                    "Gps enable and Send STC to RTC request not sent.");
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_STC_TO_RTC_REQUEST_NOT_SEND);

            mRtcRequestSent = true;
            sendStcToRtc();
        } else {
            TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                    "Gps enable and Send STC to RTC request already sent.");
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_STC_TO_RTC_REQUEST_SEND);

        }

        if (SystemSettingsFormatter.getInstance().getVehicleModel()
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                || mUtil.isDT25()) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_SYNC_TIME_WITH_GPS_VALUE,
                    getStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS));
            if (checkGpsEnabled()) {

                setSecureTimeAsVehicleTime(true, SystemSettingServiceConstant
                        .TimeChangeReason.GPS);
                mLocaionTracker.setGpsTime(true);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_GL_SECURE_TIME,
                        Arrays.stream(mSecureTime).boxed().toArray(Integer[]::new));
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "wl model vehicle time setting done.");
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR, mGpsTime[0]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH, mGpsTime[1]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY, mGpsTime[2]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS, mGpsTime[3]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES, mGpsTime[4]);
                Calendar millsCalendar = Calendar.getInstance();
                millsCalendar.set(mGpsTime[0], mGpsTime[1] - SystemSettingServiceConstant
                        .INITIAL_VALUE_ONE, mGpsTime[2], mGpsTime[3], mGpsTime[4], mGpsTime[5]);
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS, millsCalendar.get(Calendar.MILLISECOND));
                sendTelematicTimeDate();
                notifyDateTime();
            } else {
                handleGpsState(false);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle GPS signal status.
     */
    public void handleGpsState(boolean gpsReceptionStatus) {
        entryLog();
        Log.d("RTC_TIME", "handleGpsState()");
        if (checkGpsEnabled() && gpsReceptionStatus) {
            handleGpsEnabled(false);
            TraceLog.log(Log.INFO, "DATETIME", "Gps enabled and time not set to default");
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_HANDLE_GPS_STATE_GPS_DISABLED);
            if (mSecureTime == null) {
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_SECURE_TIME_IS_NULL);
                if (SystemSettingsFormatter.getInstance().getVehicleModel()
                        .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                        || mUtil.isDT25()) {
                    if (!mInitialDateTimeIsSet) {
                        mInitialDateTimeIsSet = true;
                        if ((!mInitialTimeVisibilityIsSet) && mPersonalAccountManager.checkAccountIsLoaded()) {
                            enableDisableTime();
                        }
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_WL_DEFAULT_TIME_SET);
                        setDefaultDateTime();
                        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR, mGpsTime[0]);
                        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH, mGpsTime[1]);
                        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY, mGpsTime[2]);
                        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS, mGpsTime[3]);
                        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES, mGpsTime[4]);
                        mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS, mGpsTime[5]);
                        setSecureTimeAsVehicleTime(false, SystemSettingServiceConstant
                                .TimeChangeReason.RVC);
                        sendTelematicTimeDate();
                    }
                } else {
                    if (!mCheckIpcResponse) {
                        TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                                "IPC response is not valid and set default time as vehicle time");
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_IPC_RESPONSE_NOT_VALID);
                        if (!mInitialDateTimeIsSet) {
                            mInitialDateTimeIsSet = true;
                            if ((!mInitialTimeVisibilityIsSet) && mPersonalAccountManager.checkAccountIsLoaded()) {
                                enableDisableTime();
                            }
                            setDefaultDateTime();
                            sendTelematicTimeDate();
                            TraceLog.log(Log.INFO, "DEFAULT_TIME", "setDefaultDateTime()1 getDefaultYear : "
                                    + Util.getDefaultYear());
                        }
                    } else {
                        mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_DISABLED);

                    }
                }
                if ((!mRtcRequestSent) && (!mCheckIpcResponse)) {
                    TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                            "Gps disable  and Sending STC to RTC request.");
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_DISABLE_STC_RTC_REQUEST_SEND);
                    resetSharedPrefAtInvalidRtc();
                    setInitialRtc();
                    mVehicleTimeSet = true;
                    mRtcSaveTimeFlag = true;
                    sendOutsideRtcRequest();
                    saveCurrentTime();
                } else {
                    if (mCpuComServiceBinderReceived && (!mOnAppStopReceived)) {
                        mVehicleCpuComManager.sendCommand(new OutsideRtcGetRequest());
                    }
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_GPS_DISABLE_STC_RTC_REQUEST_ALREADY_SEND);
                }
            } else {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "Gps proxi disabled and secure time is not null");
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_SECURE_TIME_IS_NOT_NULL);
                if (!mCheckIpcResponse || SystemSettingsFormatter.getInstance().getVehicleModel()
                        .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                        || mUtil.isDT25()) {
                    TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                            "Gps disable , secure time is not null and IPC response is not valid");
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_GPS_DISABLE_INVALID_IPC_NOT_NULL_SECURE_TIME);

                    if ((mSecureTime[0] == 0 && mSecureTime[1] == 0 && mSecureTime[2] == 0
                            && mSecureTime[3] == 0 && mSecureTime[4] == 0)) {
                        TraceLog.log(Log.INFO, "TIMERESET", "mSecureTime values are 0");
                        mInitialDateTimeIsSet = true;
                        if ((!mInitialTimeVisibilityIsSet) && mPersonalAccountManager.checkAccountIsLoaded()) {
                            enableDisableTime();
                        }
                        setDefaultDateTime();
                        TraceLog.log(Log.INFO, "DEFAULT_TIME", "setDefaultDateTime()2 getDefaultYear : "
                                + Util.getDefaultYear());
                        if (SystemSettingsFormatter.getInstance().getVehicleModel()
                                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                                || mUtil.isDT25()) {
                            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR, mGpsTime[0]);
                            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH, mGpsTime[1]);
                            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY, mGpsTime[2]);
                            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS, mGpsTime[3]);
                            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES, mGpsTime[4]);
                            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS, mGpsTime[5]);
                            setSecureTimeAsVehicleTime(false, SystemSettingServiceConstant
                                    .TimeChangeReason.RVC);
                            sendTelematicTimeDate();
                            sendOutsideRtcRequest();
                        }
                    } else {
                        TraceLog.log(Log.INFO, "RTC_TIME", "handleGpsState() mCheckOutSideRtcResponse- "
                                + mCheckOutSideRtcResponse);
                        TraceLog.log(Log.INFO, "RTC_TIME", "handleGpsState() mRtcDiffTimeCalculated- "
                                + mRtcDiffTimeCalculated);
                        if ((!mRtcDiffTimeCalculated) && mCheckOutSideRtcResponse) {
                            rtcDiffTimeCalculation();
                            TraceLog.log(Log.INFO, "TIMERESET", "rtcDiffTimeCalculation called");
                            setSystemTimeToSecureTime();
                        }
                    }
                } else {
                    TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                            "Gps disable , secure time is not null and IPC response is valid");
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_DISABLE_SECURE_NOT_NULL_VALID_IPC);

                }
            }
        }
        exitLog();
    }


    /**
     * @brief Method to reset Time & Date Shared Preferences value.
     */
    private void resetSharedPrefAtInvalidRtc() {
        entryLog();
        if (mContext != null) {
            if (mDateTimePref != null) {
                SharedPreferences.Editor editor = mDateTimePref.edit();
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .MANUAL_TIME_SET, SystemSettingServiceConstant.DEFAULT_SETTING_VALUE);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .SYNC_TIME_WITH_GPS_STATUS, SystemSettingServiceConstant.DEFAULT_SETTING_VALUE);
                editor.putLong(SystemSettingServiceConstant.DateTimeShredPref
                        .DATE_TIME_OFFSET_INITIAL, SystemSettingServiceConstant.DEFAULT_OFFSET_VALUE);
                editor.putLong(SystemSettingServiceConstant.DateTimeShredPref
                        .DATE_TIME_OFFSET_MANUAL, SystemSettingServiceConstant.DEFAULT_OFFSET_VALUE);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_YEAR, Util.getDefaultYear());
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_MONTH, SystemSettingServiceConstant.DEFAULT_MONTH
                        + SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_DATE, SystemSettingServiceConstant.DEFAULT_DAY);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_HOUR, SystemSettingServiceConstant.DEFAULT_HOUR);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_MINUTE, SystemSettingServiceConstant.DEFAULT_MINUTE);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_SECONDS, SystemSettingServiceConstant.DEFAULT_SECOND);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_YEAR, Util.getDefaultYear());
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MONTH, SystemSettingServiceConstant.DEFAULT_MONTH);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_DATE, SystemSettingServiceConstant.DEFAULT_DAY);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_HOUR, SystemSettingServiceConstant.DEFAULT_HOUR);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MINUTE, SystemSettingServiceConstant.DEFAULT_MINUTE);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_SECONDS, SystemSettingServiceConstant.DEFAULT_SECOND);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MILLI_SECONDS, SystemSettingServiceConstant.DEFAULT_MILLISECOND);
                editor.commit();
            } else {
                Log.d("DATETIME", "resetSharedPrefAtInvalidRtc dateTimePref is null");
            }
        } else {
            TraceLog.log(Log.INFO, "DATETIME", "mContext is null, sharedPref not reset");
        }
        TraceLog.log(Log.INFO, "DATETIME", "sharedPref reset for setting Default HU & RTC time");
        exitLog();
    }

    /**
     * @brief Method to set Secure time + offset as vehicle time.
     */
    private void setSecureTimeAsVehicleTime(boolean updateTime, String timeChangeReason) {
        entryLog();
        Calendar secureCalendar = Calendar.getInstance();
        Calendar vehicleCalendar = Calendar.getInstance();

        mLoggerInstance.info(SystemSettingServiceLogId.SYS_WL_SECURE_TIME_ENTRY);
        if (SystemSettingsFormatter.getInstance().getVehicleModel()
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                || mUtil.isDT25()) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_WL_SECURE_TIME_SET);
            if (mSecureTime != null && mSecureTime.length == 6) {
                secureCalendar.set(mSecureTime[0], mSecureTime[1] - SystemSettingServiceConstant
                        .INITIAL_VALUE_ONE, mSecureTime[2], mSecureTime[3], mSecureTime[4], mSecureTime[5]);
            } else if (mSecureTime != null && mSecureTime.length == 5) {
                secureCalendar.set(mSecureTime[0], mSecureTime[1] - SystemSettingServiceConstant
                        .INITIAL_VALUE_ONE, mSecureTime[2], mSecureTime[3], mSecureTime[4]);
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_SECURE_TIME_SECONDS_NA);
            } else {
                secureCalendar.set(Util.getDefaultYear(),
                        SystemSettingServiceConstant.DEFAULT_MONTH, SystemSettingServiceConstant.DEFAULT_DAY,
                        SystemSettingServiceConstant.DEFAULT_HOUR, SystemSettingServiceConstant.DEFAULT_MINUTE,
                        SystemSettingServiceConstant.DEFAULT_INT_VALUE);
            }
            vehicleCalendar.setTimeInMillis(secureCalendar.getTimeInMillis()
                    + mPropertyValueMap.get(SysInterfaceConstant.Kind.DATE_TIME_OFFSET));

            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR,
                    vehicleCalendar.get(Calendar.YEAR));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH,
                    vehicleCalendar.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE);
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY,
                    vehicleCalendar.get(Calendar.DATE));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                    vehicleCalendar.get(Calendar.HOUR_OF_DAY));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES,
                    vehicleCalendar.get(Calendar.MINUTE));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS,
                    vehicleCalendar.get(Calendar.SECOND));

            Integer[] dateTime = new Integer[]{vehicleCalendar.get(Calendar.YEAR), vehicleCalendar.get(Calendar.YEAR),
                    vehicleCalendar.get(Calendar.MONTH), vehicleCalendar.get(Calendar.HOUR_OF_DAY),
                    vehicleCalendar.get(Calendar.MINUTE), vehicleCalendar.get(Calendar.SECOND)};

            mLoggerInstance.info(SystemSettingServiceLogId.SYS_GL_CORRECTED_DATE_TIME, dateTime);

        } else {
            secureCalendar.set(mSecureTime[0], mSecureTime[1] - SystemSettingServiceConstant
                    .INITIAL_VALUE_ONE, mSecureTime[2], mSecureTime[3], mSecureTime[4]);
            vehicleCalendar.setTimeInMillis(secureCalendar.getTimeInMillis()
                    + vehicleCalendar.getTimeZone().getRawOffset());
        }

        if (updateTime) {
            mInitialDateTimeIsSet = true;
            if ((!mInitialTimeVisibilityIsSet) && mPersonalAccountManager.checkAccountIsLoaded()) {
                enableDisableTime();
            }
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_SET_VEHICLE_TIME);
            setSystemTimeClock(vehicleCalendar, timeChangeReason, true);
            mVehicleTimeSet = true;
            mRtcDiffTimeCalculated = true;
            mRtcSaveTimeFlag = true;
            sendOutsideRtcRequest();
            saveCurrentTime();
        }
        exitLog();
    }

    /**
     * @brief Method to set the System date and time.
     * @param calendar : Time to set
     * @param reason : Reason for time change
     * @param secondAvailability : Status to know is second parameter is sent
     */
    public void setSystemTimeClock(Calendar calendar, String reason, boolean secondAvailability) {
        entryLog();
        if (calendar != null) {
            mLoggerInstance.info(SystemSettingServiceLogId.SET_SYSTEM_TIME, calendar.get(Calendar.DATE)
                    + " - " + calendar.get(Calendar.MONTH) + " - " + calendar.get(Calendar.YEAR)
                    + " " + calendar.get(Calendar.HOUR) + " : " + calendar.get(Calendar.MINUTE)
                    + " : " + calendar.get(Calendar.SECOND));
            if (mRtcTimeAdjustmentTimer.isRunning()) {
                mRtcTimeAdjustmentTimer.stop();
            }
            if (!secondAvailability) {
                //Needs to set seconds as 0 as vehicle is not providing seconds as part of CAN signal
                calendar.set(Calendar.SECOND, 0);
            } else {
                if (reason.equals(SystemSettingServiceConstant.TimeChangeReason.RVC)) {
                    mRtcTimeAdjustmentTimer.setTimeOut((SystemSettingServiceConstant.ONE_MIN_TO_SEC
                            - calendar.get(Calendar.SECOND)) * SystemSettingServiceConstant.SEC_TO_MILLI_SEC);
                    mRtcTimeAdjustmentTimer.start();
                }
            }
            AlarmManager am = (AlarmManager) mContext.getSystemService(Context.ALARM_SERVICE);

            if (calendar.get(Calendar.YEAR) < SystemSettingServiceConstant.MIN_DEFAULT_YEAR) {
                calendar.set(SystemSettingServiceConstant.MIN_DEFAULT_YEAR, SystemSettingServiceConstant.DEFAULT_MONTH,
                        SystemSettingServiceConstant.DEFAULT_DAY, SystemSettingServiceConstant.DEFAULT_HOUR,
                        SystemSettingServiceConstant.DEFAULT_MINUTE);
            } else if (calendar.get(Calendar.YEAR) > SystemSettingServiceConstant.MAX_DEFAULT_YEAR) {
                calendar.set(SystemSettingServiceConstant.MAX_DEFAULT_YEAR, SystemSettingServiceConstant.DEFAULT_MONTH,
                        SystemSettingServiceConstant.DEFAULT_DAY, SystemSettingServiceConstant.DEFAULT_HOUR,
                        SystemSettingServiceConstant.DEFAULT_MINUTE);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Invalid Condition");
            }
            am.setTime(calendar.getTimeInMillis());

            if (!reason.equals(SystemSettingServiceConstant.TimeChangeReason.DEFAULT)) {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION,
                        VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
                notifyStatus(VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION,
                        VsmServiceConstants.DEFAULT_SETTING_VALUE_TRUE);
                Log.d("NOTIFY_TIME_SETTING_COMPLETION", "Notified value True(1)");
            }
            outputTimeToSerialLog(calendar, reason);
            if (SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.D_UV)
                    || SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)) {
                mTimeNotificationTimer.stop();
                mTimeNotificationTimer.start();
            }
        }
        exitLog();
    }

    /**
     * @brief Method to log time in Serial log.
     * @param timeInMillis : Time to log
     * @param reason : Reason for time change
     */
    private void outputTimeToSerialLog(Calendar calendar, String reason) {
        entryLog();
        LogdogSerial.i(SystemSettingServiceConstant.TAG, SystemSettingServiceConstant
                .TIME_SERIAL_OUTPUT_STRING_1 + calendar.get(Calendar.DATE)
                + " - " + calendar.get(Calendar.MONTH) + " - " + calendar.get(Calendar.YEAR)
                + " " + calendar.get(Calendar.HOUR) + " : " + calendar.get(Calendar.MINUTE)
                + " : " + calendar.get(Calendar.SECOND) + SystemSettingServiceConstant
                .TIME_SERIAL_OUTPUT_STRING_2 + reason);
        exitLog();
    }

    /**
     * @param data : Data byte array of Time and date status notification.
     * @brief Method to set the Ipc Time
     */
    private void receiveIpcTime(byte[] data) {
        entryLog();
        if ((!SystemSettingsFormatter.getInstance().getVehicleModel()
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE))
                && (!SystemSettingsFormatter.getInstance().getVehicleModel()
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.D_UV))
                && (!SystemSettingsFormatter.getInstance().getVehicleModel()
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS))) {

            TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                    "IPC time received.");
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_IPC_TIME_RECEIVED);

            mTimeDateStatus = new TelematicTimeDateStatusNotificationStructure(data);
            if (mTimeDateStatus.checkIpcValid() && ((!mCheckIpcResponse)
                    || (!isHuTimeSyncWithIpc()))) {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "IPC response time is valid and setting as vehicle time.");
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_SET_VEHICLE_TIME_IPC_TIME_VALID);
                setVehicleTime();
                mInitialDateTimeIsSet = true;
                mRtcDiffTimeCalculated = true;
                mCheckIpcResponse = true;
                if ((!mInitialTimeVisibilityIsSet) && mPersonalAccountManager.checkAccountIsLoaded()) {
                    enableDisableTime();
                }
                setSystemTimeToSecureTime();
                if (!mRtcRequestSent && mIgnitionOn) {
                    TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                            "Gps disable  and Sending STC to RTC request.");
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_GPS_DISABLE_STC_RTC_REQUEST_SEND);

                    mRtcRequestSent = true;
                    sendStcToRtc();
                } else {
                    TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                            "Gps disable  and Send STC to RTC request already sent.");
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYS_GPS_DISABLE_STC_RTC_REQUEST_ALREADY_SEND);

                }
            } else {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                        "IPC response time is not valid.");
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_INVALID_IPC_RESPONSE_TIME);
                calculateSecureTime();
            }
        }

        exitLog();
    }

    /**
     * @brief Method to check IPC time is sync with HU time.
     * @return boolean : IPC time and HU time sync status
     */
    private boolean isHuTimeSyncWithIpc() {
        entryLog();
        boolean status;
        Calendar currentTime = Calendar.getInstance();
        if (currentTime.get(Calendar.HOUR_OF_DAY) == mTimeDateStatus.getHour()
                && currentTime.get(Calendar.MINUTE) == mTimeDateStatus.getMinute()
                && currentTime.get(Calendar.DATE) == mTimeDateStatus.getDay()
                && currentTime.get(Calendar.MONTH) == (mTimeDateStatus.getMonth()
                - SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE)
                && currentTime.get(Calendar.YEAR) == mTimeDateStatus.getYear()) {
            status = true;
        } else {
            status = false;
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_IS_IPC_HU_TIME_IN_SYNC, status);
        exitLog();
        return status;
    }

    /**
     * @brief Method to set the secure time into Rtc.
     */
    private void sendStcToRtc() {
        entryLog();
        if (mSecureTime != null) {
            mTimeAndDate = new TimeAndDate(mSecureTime, SystemSettingServiceConstant.State.NEW_SET_TIME);
            mVehicleCpuComManager.sendCommand(new OutSideRtcSetRequest(mTimeAndDate));
            TraceLog.log(Log.INFO, "TIMERESET", "STC not null, sending to RTC " + Arrays.toString(mSecureTime));
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_STC_TO_RTC_ERROR_STATUS);
        }
        exitLog();
    }

    /**
     * @brief Method to set the secure time into Rtc.
     */
    private void setInitialRtc() {
        entryLog();
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeZone(TimeZone.getDefault());
        int[] dateTime = new int[]{calendar.get(Calendar.YEAR), (calendar.get(Calendar.MONTH)
                + SystemSettingServiceConstant.INITIAL_VALUE_ONE), calendar.get(Calendar.DATE),
                calendar.get(Calendar.HOUR), calendar.get(Calendar.MINUTE)};
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_INITIAL_RTC_TIME_SET);
        mTimeAndDate = new TimeAndDate(dateTime, SystemSettingServiceConstant.State.INITIALIZATION);
        mVehicleCpuComManager.sendCommand(new OutSideRtcSetRequest(mTimeAndDate));
        exitLog();
    }

    /**
     * @param status : boolean value that to be set.
     * @brief Method to set the state of mRtcRequestSent
     */
    public void setRtcRequestSent(boolean status) {

        mRtcRequestSent = status;
    }

    /**
     * @param data : Data byte array of OutSide Rtc Get Response.
     * @brief Method to get the rtc Time
     */
    public void rtcGetResponse(byte[] data) {

        entryLog();
        mCheckOutSideRtcResponse = true;
        mRtcGetResStructucture = new OutSideRtcGetResStructure(data);
        receiveOutsideRtcResponse();
        exitLog();
    }

    /**
     * @brief Method to check the gps.
     * @return boolean : gps status.
     */
    public boolean checkGpsEnabled() {
        entryLog();
        boolean check = false;
        if (mPropertyValueMap.get(SysInterfaceConstant.Kind.PROXI_NAV_PRESENCE) != null
                && mLocaionTracker != null) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "GPS ENABLED "
                    + getStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS));
            if ((mPropertyValueMap.get(SysInterfaceConstant.Kind.PROXI_NAV_PRESENCE)
                    == SysInterfaceConstant.CommonProxy.PRESENT)
                    && (getStatus(VsmServiceInterfaceConstants.Kind.SYNC_TIME_WITH_GPS)
                    == SystemSettingServiceConstant.INITIAL_VALUE_ONE)) {
                check = true;
            } else {
                check = false;
            }
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_CHECK_GPS_STATUS, check);
        exitLog();
        return check;
    }

    /**
     * @param settingId : reference to Setting Id.
     * @brief Method To get the Date and time from Android System.
     */
    private int getDateTimeValues(int settingId) {
        entryLog();

        int value = SysInterfaceConstant.INVALID_VALUE;

        mDateTimeMap = new PropertyCmdConstant().dateAndTimeListConstant(mContext);
        switch (settingId) {

            case SysInterfaceConstant.Kind.SET_TIME_HOURS:
                value = mDateTimeMap.get(SysInterfaceConstant.Kind.SET_TIME_HOURS);
                break;
            case SysInterfaceConstant.Kind.SET_TIME_MINUTES:
                value = mDateTimeMap.get(SysInterfaceConstant.Kind.SET_TIME_MINUTES);
                break;
            case SysInterfaceConstant.Kind.SET_DATE_DAY:
                value = mDateTimeMap.get(SysInterfaceConstant.Kind.SET_DATE_DAY);
                break;
            case SysInterfaceConstant.Kind.SET_DATE_MONTH:
                value = mDateTimeMap.get(SysInterfaceConstant.Kind.SET_DATE_MONTH);
                ++value;
                break;
            case SysInterfaceConstant.Kind.SET_DATE_YEAR:
                value = mDateTimeMap.get(SysInterfaceConstant.Kind.SET_DATE_YEAR);
                break;
            case SysInterfaceConstant.Kind.FORMAT_12_24:
                value = mDateTimeMap.get(SysInterfaceConstant.Kind.FORMAT_12_24);
                break;
            case SysInterfaceConstant.Kind.TIME_CONVERSION:
                value = mUtil.getActualValue(SysInterfaceConstant.Kind.TIME_CONVERSION, mDateTimeMap
                        .get(SysInterfaceConstant.Kind.TIME_CONVERSION));
                break;
            case SysInterfaceConstant.Kind.SYNC_TIME_WITH_GPS:
                value = mDateTimeMap.get(SysInterfaceConstant.Kind.SYNC_TIME_WITH_GPS);
                break;
            default:
                break;
        }

        exitLog();
        return value;
    }

    /**
     * @param data : Cpu command data array.
     * @brief Method to set Display Mode data.
     */
    private void setDisplayModeData(byte[] data) {
        entryLog();
        if (data.length == VsmServiceConstants.DISPLAY_MODE_RESPONSE_DATA_LENGTH) {
            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.DISPLAY_MODE)
                    != data[VsmServiceConstants.DISPLAY_MODE_DATA_POSITION]) {
                if (mUtil.isProfileSettingsFromCloud(SysInterfaceConstant.Kind.DISPLAY_MODE)
                    && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                    mPersonalAccountConnectedProfileManager
                        .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants.Kind
                            .DISPLAY_MODE, (int) data[VsmServiceConstants.DISPLAY_MODE_DATA_POSITION]);
                } else {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.DISPLAY_MODE,
                            (int) data[VsmServiceConstants.DISPLAY_MODE_DATA_POSITION]);
                    notifyStatus(SysInterfaceConstant.Kind.DISPLAY_MODE,
                            (int) data[VsmServiceConstants.DISPLAY_MODE_DATA_POSITION]);
                }
                mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                                .DISPLAY_MODE,
                        (int) data[VsmServiceConstants.DISPLAY_MODE_DATA_POSITION]);
            }

            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF)
                    != data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_OFF_POSITION]) {
                if (mUtil.isProfileSettingsFromCloud(SysInterfaceConstant
                     .Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF)
                    && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                    mPersonalAccountConnectedProfileManager
                        .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants.Kind
                            .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                        (int) data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_OFF_POSITION]);
                } else {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                            (int) data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_OFF_POSITION]);
                    notifyStatus(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                            (int) data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_OFF_POSITION]);
                }
                mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                                .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF,
                        (int) data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_OFF_POSITION]);
            }

            if (mPropertyValueMap.get(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON)
                    != data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_ON_POSITION]) {
                if (mUtil.isProfileSettingsFromCloud(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON)
                    && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                    mPersonalAccountConnectedProfileManager
                        .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants.Kind
                        .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON, (int) data[VsmServiceConstants
                        .DISPLAY_BRIGHTNESS_HEADLIGHT_ON_POSITION]);
                } else {
                    mPropertyValueMap.put(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                            (int) data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_ON_POSITION]);
                    notifyStatus(SysInterfaceConstant.Kind.DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                            (int) data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_ON_POSITION]);
                }
                mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                                .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON,
                        (int) data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_ON_POSITION]);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_INVALID_ARRAY_LENGTH,
                    data.length);
        }

        exitLog();
    }


    /**
     * @return List of cpu command.
     * @brief Method to get list of Cpu command for the subscription of vehicle related features
     */
    private List<CpuCommand> getCmdList() {

        entryLog();

        List<CpuCommand> cmdList = new ArrayList<>();
        AbstractCommand cpucmd;

        if (mUtil.isPNetArchitecture()) {
            cpucmd = new CbcI4StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwcI3StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwC12StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new GwLinC12StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new PtsChimeStatStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new InteractionStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new OutSideRtcGetResponse();
            cmdList.add(cpucmd);

            cpucmd = new OutSideRtcSetResponse();
            cmdList.add(cpucmd);

            cpucmd = new TelematicServiceSetupNotificationCommand();
            cmdList.add(cpucmd);

            cpucmd = new DisplayModeGetResponseCommand();
            cmdList.add(cpucmd);

            cpucmd = new DisplayModeGetResponseCommandPnet();
            cmdList.add(cpucmd);

            cpucmd = new BatteryResetDetectiveResponse();
            cmdList.add(cpucmd);

            cpucmd = new VehicleInfoMessageNotificationCommand();
            cmdList.add(cpucmd);

        } else {
            cpucmd = new DisplayModeGetResponseCommand();
            cmdList.add(cpucmd);

            cpucmd = new OutSideRtcGetResponse();
            cmdList.add(cpucmd);

            cpucmd = new OutSideRtcSetResponse();
            cmdList.add(cpucmd);

            cpucmd = new BhBcm1StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new BhBcm2StatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new InteractionStatusNotification();
            cmdList.add(cpucmd);

            cpucmd = new VehicleInfoMessageNotificationCommand();
            cmdList.add(cpucmd);

            cpucmd = new BatteryResetDetectiveResponse();
            cmdList.add(cpucmd);

            cpucmd = new TelematicServiceSetupNotificationCommand();
            cmdList.add(cpucmd);

            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE || mUtil.isDT25()) {
                cpucmd = new TbmResetNotificationCommand();
                cmdList.add(cpucmd);
            }

            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.HDCC
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DT
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DS
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.RU
                    || !mUtil.isDT25()) {
                cpucmd = new TelematicTimeDateStatusNotification();
                cmdList.add(cpucmd);
            }


            cpucmd = new StatusTbmRequestBev();
            cmdList.add(cpucmd);

            cpucmd = new StatusTbmRequestWl();
            cmdList.add(cpucmd);
        }
        exitLog();

        return cmdList;

    }

    /**
     * @param settingId    : Setting Kind Id.
     * @param settingValue : Setting value.
     * @brief Method to send request to VehicleCpuComManager to set Manual Display Mode data.
     */
    public void sendManualDisplayModeData(int settingId, int settingValue) {
        entryLog();
        byte[] data = new byte[VsmServiceConstants
                .MANUAL_DISPLAY_BRIGHTNESS_REQUEST_DATA_LENGTH];
        if (settingId == SysInterfaceConstant.Kind
                .DISPLAY_BRIGHTNESS_HEADLIGHTS_ON) {
            data[VsmServiceConstants.DISPLAY_MODE_BRIGHTNESS_SET_POSITION]
                    = VsmServiceConstants.DISPLAY_MODE_HEADLIGHT_ON;
        } else if (settingId == SysInterfaceConstant.Kind
                .DISPLAY_BRIGHTNESS_HEADLIGHTS_OFF) {
            data[VsmServiceConstants.DISPLAY_MODE_BRIGHTNESS_SET_POSITION]
                    = VsmServiceConstants.DISPLAY_MODE_HEADLIGHT_OFF;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "MANUAL DISPLAY MODE, VALUE : " + settingId);
        }
        data[VsmServiceConstants.DISPLAY_BRIGHTNESS_HEADLIGHT_SET_POSITION]
                = (byte) settingValue;
        mVehicleCpuComManager.sendCommand(new ManualDisplayModeBrightnessSetRequestCommand(data));
        exitLog();
    }


    /**
     * @param settingId    : Setting Kind Id.
     * @param settingValue : Setting value.
     * @brief Method to send request to VehicleCpuComManager to set Main Status data.
     */
    public void sendInteractionStatusRequest(int settingId, int settingValue) {
        entryLog();
        byte[] data = new byte[VsmServiceConstants
                .INTERACTION_STATUS_REQUEST_DATA_LENGTH];
        switch (settingId) {

            case VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO:
                data[VsmServiceConstants.INTERACTION_STATUS_DATA_TYPE_INDEX] =
                        VsmServiceConstants.MAIN_STATUS_DATA_TYPE_AUTO_ON_RADIO;
                data[VsmServiceConstants.INTERACTION_STATUS_DATA_HIGH_INDEX] =
                        VsmServiceConstants.BYTE_VALUE_ZERO;
                data[VsmServiceConstants.INTERACTION_STATUS_DATA_LOW_INDEX] = (byte) settingValue;
                break;

            case VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR:
            case VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR:
                data[VsmServiceConstants.INTERACTION_STATUS_DATA_TYPE_INDEX] =
                        VsmServiceConstants.MAIN_STATUS_DATA_TYPE_RADIO_OFF_DELAY;
                data[VsmServiceConstants.INTERACTION_STATUS_DATA_HIGH_INDEX] =
                        VsmServiceConstants.BYTE_VALUE_ZERO;
                data[VsmServiceConstants.INTERACTION_STATUS_DATA_LOW_INDEX] = (byte) settingValue;
                break;

            default:
                break;
        }

        mVehicleCpuComManager.sendCommand(new MainStatusNotificationRequest(data));
        exitLog();
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief notifyPropertyChange
     */
    @Override
    public void notifyStatus(int settingId, int settingValue) {

        entryLog();
        TraceLog.log(Log.INFO, "notifyStatus", "settingId:" + settingId + "Value:" + settingValue);
        Bundle bundle = new Bundle();
        bundle.putInt("kind", settingId);
        bundle.putInt("value", settingValue);

        Message msg = new Message();
        msg.setData(bundle);

        if (mHandler != null) {
            mHandler.setCallbackListener(mCallBack);
            mHandler.sendMessage(msg);
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Handler is null");
        }

        RemoteCallbackList<ISystemSettingServiceListener> remoteCallbackList = mCallbackHashMap.get(settingId);

        if (remoteCallbackList != null) {
            synchronized (mLockObj) {
                int callbackNum = remoteCallbackList.beginBroadcast();
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_CALLBACK_NO, callbackNum);

                for (int iCount = 0; iCount < callbackNum; iCount++) {
                    try {
                        remoteCallbackList.getBroadcastItem(iCount).notifyStatus(settingId, settingValue);
                    } catch (RemoteException remoteException) {
                        TraceLog.log(SystemSettingServiceConstant.TAG,
                                "" + remoteException);
                        mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CALLBACK_EXCEPTION,
                                remoteException.getMessage());

                    }
                }
                remoteCallbackList.finishBroadcast();
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "remoteCallbackList is null");
        }
        exitLog();
    }

    /**
     * @param settingId    : reference to Setting Id.
     * @param settingValue : reference to Setting Value.
     * @brief Method to set the Date and time to Android System.
     */
    private void setDateTimeValues(int settingId, int settingValue) {
        entryLog();
        getDateTimeValues(settingId);
        Calendar calendar = Calendar.getInstance();
        switch (settingId) {

            case SysInterfaceConstant.Kind.SET_TIME_HOURS:
                if (DateFormat.is24HourFormat(mContext)) {
                    mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS, settingValue);
                    calendar.set(Calendar.HOUR_OF_DAY, settingValue);
                } else {
                    mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS, settingValue);
                    if (settingValue == SystemSettingServiceConstant.HOUR_12_VALUE) {
                        calendar.set(Calendar.HOUR, SystemSettingServiceConstant.DEFAULT_INT_VALUE);
                    } else {
                        calendar.set(Calendar.HOUR, settingValue);
                    }
                }
                setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.MANUAL, false);
                saveManualOffset(calendar);
                sendTelematicTimeDate();
                break;
            case SysInterfaceConstant.Kind.SET_TIME_MINUTES:
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES, settingValue);
                calendar.set(Calendar.MINUTE, settingValue);
                setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.MANUAL, false);
                saveManualOffset(calendar);
                sendTelematicTimeDate();

                break;
            case SysInterfaceConstant.Kind.SET_DATE_DAY:
                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY, settingValue);
                calendar.set(Calendar.DATE, settingValue);
                setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.MANUAL, false);
                saveManualOffset(calendar);
                sendTelematicTimeDate();

                break;
            case SysInterfaceConstant.Kind.SET_DATE_MONTH:
                Calendar tempCalendar = Calendar.getInstance();
                tempCalendar.set(Calendar.DATE, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                tempCalendar.set(Calendar.MONTH, settingValue - SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE);
                if (calendar.get(Calendar.DATE) > tempCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)) {
                    calendar.set(Calendar.DATE, tempCalendar.getActualMaximum(Calendar.DAY_OF_MONTH));
                }

                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH, settingValue
                        - SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE);
                calendar.set(Calendar.MONTH, settingValue - SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE);
                setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.MANUAL, false);
                saveManualOffset(calendar);
                sendTelematicTimeDate();
                notifyStatus(settingId, settingValue);

                break;
            case SysInterfaceConstant.Kind.SET_DATE_YEAR:
                Calendar tempCalendarYear = Calendar.getInstance();
                tempCalendarYear.set(Calendar.DATE, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                tempCalendarYear.set(Calendar.YEAR, settingValue + SystemSettingServiceConstant.DATE_RANGE);
                if (calendar.get(Calendar.DATE) > tempCalendarYear.getActualMaximum(Calendar.DAY_OF_MONTH)) {
                    calendar.set(Calendar.DATE, tempCalendarYear.getActualMaximum(Calendar.DAY_OF_MONTH));
                }

                mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR, settingValue);
                calendar.set(Calendar.YEAR, settingValue + SystemSettingServiceConstant.DATE_RANGE);
                setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.MANUAL, false);
                saveManualOffset(calendar);
                sendTelematicTimeDate();
                notifyStatus(settingId, settingValue);

                break;
            case SysInterfaceConstant.Kind.TIME_CONVERSION:
                TraceLog.log(Log.INFO, "AM/PM", "TC set Value " + settingValue);
                TraceLog.log(Log.INFO, "AM/PM", "mIsTimeInTwelveHourFormat : " + mIsTimeInTwelveHourFormat);

                if (mUtil.isPNetArchitecture() && (!mIsTimeInTwelveHourFormat)) {
                    TraceLog.log(Log.INFO, "AM/PM", "TIME_FORMAT_12_24 Status : " + getStatus(
                            VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
                    if (getStatus(VsmServiceInterfaceConstants.Kind
                            .TIME_FORMAT_12_24) == SysInterfaceConstant.INITIAL_VALUE) {
                        mIsTimeInTwelveHourFormat = true;
                        TraceLog.log(Log.INFO, "AM/PM", "mIsTimeInTwelveHourFormat set true");
                    }
                }

                if (mIsTimeInTwelveHourFormat) {
                    TraceLog.log(Log.INFO, "AM/PM",
                            "inside mIsTimeInTwelveHourFormat checking");
                    if (settingValue == SysInterfaceConstant.INITIAL_VALUE) {
                        calendar.set(Calendar.AM_PM, SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_SECOND);
                    } else {
                        calendar.set(Calendar.AM_PM, SysInterfaceConstant.DEFAULT_SETTING_VALUE_INDEX_FIRST);
                    }
                    setSystemTimeClock(calendar, SystemSettingServiceConstant.TimeChangeReason.MANUAL, false);
                    saveManualOffset(calendar);
                    sendTelematicTimeDate();
                }

                break;
            case SysInterfaceConstant.Kind.FORMAT_12_24:
                TraceLog.log(Log.INFO, "TIMERESET", "F_12_24 settingValue " + settingValue);
                if (settingValue == SysInterfaceConstant.INITIAL_VALUE) {
                    Settings.System.putString(mContext.getContentResolver(),
                            Settings.System.TIME_12_24, SysInterfaceConstant.TWELVE_HOURS);
                    mIsTimeInTwelveHourFormat = true;
                } else {
                    Settings.System.putString(mContext.getContentResolver(),
                            Settings.System.TIME_12_24,
                            SysInterfaceConstant.TWENTY_FOUR_HOURS);
                    mIsTimeInTwelveHourFormat = false;
                }
                if (mUtil.isPNetArchitecture()) {
                    mPropertyValueMap.put(settingId, settingValue);
                    mDateTimeMap.put(settingId, settingValue);
                    notifyStatus(settingId, settingValue);
                    mPersonalAccountManager.insertDataIntoDb(settingId, settingValue);
                    sendTelematicTimeDate();
                }

                break;

            case SysInterfaceConstant.Kind.SYNC_TIME_WITH_GPS:
                TraceLog.log(Log.INFO, "SYNC_TIME_WITH_GPS", "settingValue " + settingValue);
                Settings.Global.putInt(mContext.getContentResolver(), Settings.Global.AUTO_TIME, settingValue);
                mLocaionTracker.setGpsTime(false);
                mGnssCorrectionStatus = SystemSettingServiceConstant.GNSS_CORRECTION_NA;
                TraceLog.log(Log.INFO, "GPS_TIME", "SYNC_TIME_WITH_GPS mGpsTimeRetryTimer.isRunning()"
                        + mGpsTimeRetryTimer.isRunning());
                if (mGpsTimeRetryTimer.isRunning()) {
                    mGpsTimeRetryTimer.stop();
                    TraceLog.log(Log.INFO, "GPS_TIME", "SYNC_TIME_WITH_GPS mGpsTimeRetryTimer cancelled");
                }
                if (mDateTimePref != null) {
                    SharedPreferences.Editor editor = mDateTimePref.edit();
                    if (settingValue == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        handleGpsTime();
                        editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                                .MANUAL_TIME_SET, SystemSettingServiceConstant.DEFAULT_SETTING_VALUE);
                        editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                                .SYNC_TIME_WITH_GPS_STATUS, SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE);
                    } else {
                        editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                                .SYNC_TIME_WITH_GPS_STATUS, SystemSettingServiceConstant.DEFAULT_SETTING_VALUE);
                        notifyDateTime();
                    }
                    editor.commit();
                } else {
                    Log.d("DATETIME", "setDateTimeValues dateTimePref is null");
                }
                notifyStatus(settingId, settingValue);
                break;

            default:
                break;
        }
        //check is for handling time format in profiles without setting invalid time
        if (settingId != SysInterfaceConstant.Kind.FORMAT_12_24 || !mUtil.isPNetArchitecture()) {
            mVehicleTimeSet = true;
            mRtcSaveTimeFlag = true;
            sendOutsideRtcRequest();
            saveCurrentTime();
        }

        exitLog();
    }

    /**
     * @brief Method to send the time and date into the Ipc.
     */
    public void sendTelematicTimeDate() {
        TraceLog.log(Log.INFO, "DATETIME", "send Telematic TimeDate");
        entryLog();
        if (SystemSettingsFormatter.getInstance().getVehicleModel()
                .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE)
                && mGpsTime != null && mGpsTime.length == SystemSettingServiceConstant.GPS_TIME_LENGTH) {
            Calendar currentHuTime = Calendar.getInstance();
            TimeAndDateForWl mTimeDate = new TimeAndDateForWl(
                    currentHuTime.get(Calendar.YEAR),
                    (currentHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE),
                    currentHuTime.get(Calendar.DATE), currentHuTime.get(Calendar.HOUR_OF_DAY),
                    currentHuTime.get(Calendar.MINUTE));
            int gpsMilliSeconds = mGpsTime[SystemSettingServiceConstant.SECONDS_INDEX];
            mTimeDate.setGpsYearLow((byte) (mGpsTime[SystemSettingServiceConstant.YEAR_INDEX] & 0xFF));
            mTimeDate.setGpsYearHigh((byte) (mGpsTime[SystemSettingServiceConstant.YEAR_INDEX] >> 8));
            mTimeDate.setGpsMonth(mGpsTime[SystemSettingServiceConstant.MONTH_INDEX]);
            mTimeDate.setGpsday(mGpsTime[SystemSettingServiceConstant.DATE_INDEX]);
            mTimeDate.setGpsHour(mGpsTime[SystemSettingServiceConstant.HOUR_INDEX]);
            mTimeDate.setGpsMinute(mGpsTime[SystemSettingServiceConstant.MINUTE_INDEX]);
            mTimeDate.setGpsSecondHigh((byte) (gpsMilliSeconds >> 8));
            mTimeDate.setGpsSecondLow((byte) (gpsMilliSeconds & 0xFF));
            mVehicleCpuComManager.sendCommand(new TelematicTimeDateReqNotificationForWl(mTimeDate));
            TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG,
                    "wl model send telematic signal done.");

            if (!mTimeUpdaterWl.isRunning()) {
                mTimeUpdaterWl.start();
            }
        } else if (mUtil.isPNetArchitecture()) {
            Calendar currentHuTime = Calendar.getInstance();

            int currentHuTimeYear = currentHuTime.get(Calendar.YEAR);
            if (currentHuTimeYear < SystemSettingServiceConstant.MIN_DEFAULT_YEAR) {
                currentHuTimeYear = SystemSettingServiceConstant.MIN_DEFAULT_YEAR;
                setSystemTimeClock(currentHuTime, SystemSettingServiceConstant.TimeChangeReason.INVALID_YEAR, false);
            } else if (currentHuTimeYear > SystemSettingServiceConstant.MAX_DEFAULT_YEAR) {
                currentHuTimeYear = SystemSettingServiceConstant.MAX_DEFAULT_YEAR;
                setSystemTimeClock(currentHuTime, SystemSettingServiceConstant.TimeChangeReason.INVALID_YEAR, false);
            } else {
                Log.d("SystemSettings", "HU Time year : " + currentHuTimeYear);
            }

            int hourMode = SystemSettingServiceConstant.INITIAL_VALUE_ONE;
            if (getStatus(VsmServiceInterfaceConstants.Kind
                    .TIME_FORMAT_12_24) != SystemSettingServiceConstant.DEFAULT_SETTING_VALUE) {
                hourMode = SystemSettingServiceConstant.INITIAL_VALUE_TWO;
            }

            int[] dateTime = new int[]{hourMode, currentHuTimeYear, (currentHuTime.get(Calendar.MONTH)
                    + SystemSettingServiceConstant.INITIAL_VALUE_ONE), currentHuTime.get(Calendar.DATE),
                    currentHuTime.get(Calendar.HOUR_OF_DAY), currentHuTime.get(Calendar.MINUTE),
                    currentHuTime.get(Calendar.SECOND)};
            TimeAndDateForPNet mTimeAndDateForPNet = new TimeAndDateForPNet(dateTime);
            mVehicleCpuComManager.sendCommand(new TimeDateNotificationForPNet(mTimeAndDateForPNet));

            if (!mTimeUpdaterWl.isRunning()) {
                mTimeUpdaterWl.start();
            }

        } else if (mUtil.isDT25()) {
            byte[] value = getCurrentTimeInByte();
            if (mIpcInterfaceManager != null) {
                mLoggerInstance.info(SystemSettingServiceLogId.SSM_SEND_TELEMATIC_TIME_DATE_DT25);
                mIpcInterfaceManager.setTelematicSettingStatusByteRequest(
                        VsmServiceInterfaceConstants.Kind.TIME_AND_DATE_DT25,
                        SystemSettingServiceConstant.TelematicSettingRequestType.TELEMATIC_FD_1, value);
                if (mTimeUpdaterDT25.isRunning()) {
                    mTimeUpdaterDT25.stop();
                }
                mTimeUpdaterDT25.start();
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "DT25 mIpcInterfaceManager is null");
            }
        } else {

            Calendar currentHuTime = Calendar.getInstance();
            mTimeAndDate = new TimeAndDate(
                    currentHuTime.get(Calendar.YEAR),
                    (currentHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE),
                    currentHuTime.get(Calendar.DATE),
                    currentHuTime.get(Calendar.HOUR_OF_DAY),
                    currentHuTime.get(Calendar.MINUTE));

            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.HDCC
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DT
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DS
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.RU) {
                mVehicleCpuComManager.sendCommand(new TelematicTimeDateReqNotification(mTimeAndDate));
            } else if (SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.D_UV)
                    || SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.COMPASS)) {
                mVehicleCpuComManager.sendCommand(new CompassIpcDateTimeNotification(mGpsTime, mTimeAndDate));
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "Invalid Vehicle Model ");
            }
        }
        exitLog();
    }

    /**
     * @brief Method to send periodic time notification
     */
    private void sendPeriodicTimeNotification() {
        entryLog();
        Calendar currentHuTime = Calendar.getInstance();
        TimeAndDate timeAndDate = new TimeAndDate(
                currentHuTime.get(Calendar.YEAR),
                (currentHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE),
                currentHuTime.get(Calendar.DATE),
                currentHuTime.get(Calendar.HOUR_OF_DAY),
                currentHuTime.get(Calendar.MINUTE));
        mVehicleCpuComManager.sendCommand(new CompassIpcDateTimeNotification(mGpsTime, timeAndDate));
        exitLog();
    }

    /**
     * @brief This method should be called when VehicleConfigService binder is received.
     */
    @Override
    public void onVehicleConfigServiceBinderReceived() {

        VCByte gpsActive = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .GPS_PRESENCE, gpsActive);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_GPS_ACTIVE, gpsActive.value);
        if ((int) gpsActive.value == SystemSettingServiceConstant.CommonProxy.PRESENT) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_GPS_PRESENCE, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_GPS_PRESENCE, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
        }

        VCByte activeParkMode = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PROXI_FULL_AUTOMATIC_PARKING_SYSTEM, activeParkMode);
        if ((int) activeParkMode.value == SystemSettingServiceConstant.CommonProxy.PRESENT) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_FULL_AUTOMATIC_PARKING_SYSTEM, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_FULL_AUTOMATIC_PARKING_SYSTEM, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
        }

        VCByte naviActive = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .NAV_PRESENCE, naviActive);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "naviActive" + naviActive.value);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_NAVI_ACTIVE, gpsActive.value);

        if (((int) naviActive.value == SystemSettingServiceConstant.CommonProxy.PRESENT)) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_NAV_PRESENCE, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
            initializeTimeZone(mContext);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_NAV_PRESENCE, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_TIMEZONE_NOT_INIT);
            TraceLog.log(SystemSettingServiceConstant.TAG, "Time zone not initialize");
        }

        VCByte phoneRepitationMenu = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PROXI_PHONE_REPETITION_MENU, phoneRepitationMenu);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PROXI_PHONE_REPETITION_MENU,
                phoneRepitationMenu.value);
        if ((int) phoneRepitationMenu.value == SystemSettingServiceConstant.CommonProxy.PRESENT) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION_MENU, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION_MENU, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
        }

        VCByte smmdActive = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PROXI_SMMD_PRESENT, smmdActive);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PROXI_SMMD_PRESENT, smmdActive.value);
        if ((int) smmdActive.value == SystemSettingServiceConstant.CommonProxy.PRESENT) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_SMMD_PRESENT, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_SMMD_PRESENT, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
        }

        VCByte phoneRepitation = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PROXI_PHONE_REPETITION, phoneRepitation);

        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PROXI_PHONE_REPETITION,
                phoneRepitation.value);
        if ((int) phoneRepitation.value == SystemSettingServiceConstant.CommonProxy.PRESENT) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_PHONE_REPETITION, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
        }

        VCByte navRepetitionMenu = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PROXI_NAV_REPETITION_MENU, navRepetitionMenu);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_PROXI_NAV_REPETITION,
                navRepetitionMenu.value);
        if ((int) navRepetitionMenu.value == SystemSettingServiceConstant.CommonProxy.PRESENT) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_NAV_REPETITION_MENU, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_NAV_REPETITION_MENU, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
        }

        VCByte countryCode = new VCByte();
        if (new Util().isPNetArchitecture()) {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                    .PNET_COUNTRY_CODE, countryCode);
        } else {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                    .COUNTRY_CODE, countryCode);
        }

        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_COUNTRY_CODE, countryCode.value);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_COUNTRY_CODE, countryCode.value & 0xFF);

        mUtil.setMarketAreaProxiBasedOnCountryCode(countryCode.value & 0xFF);
        mUtil.setDateFormat(countryCode.value & 0xFF);
        mUtil.setDefaultTimeFormatValue();
        mUtil.updateCountryCode(countryCode.value & 0xFF);

        VCByte selecTrackTheme = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .SELEC_TRACK_THEME, selecTrackTheme);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_TRACK_THEME, selecTrackTheme.value);

        if ((int) selecTrackTheme.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .PROXI_SELEC_TRACK_THEME, VsmServiceInterfaceConstants.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .PROXI_SELEC_TRACK_THEME, VsmServiceInterfaceConstants.CommonProxy
                    .ABSENT);
        }

        VCByte selecTerrianTheme = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .SELEC_TERRAIN_THEME, selecTerrianTheme);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_TERRIAN_THEME, selecTerrianTheme.value);

        if ((int) selecTerrianTheme.value == VsmServiceInterfaceConstants.CommonProxy.PRESENT) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .PROXI_SELEC_TERRAIN_THEME, VsmServiceInterfaceConstants.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                    .PROXI_SELEC_TERRAIN_THEME, VsmServiceInterfaceConstants.CommonProxy
                    .ABSENT);
        }

        VCByte clusterDisplayType = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .CLUSTER_DISPLAY_TYPE, clusterDisplayType);
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_MANAGER_CLUSTER_DISPLAY_TYPE, clusterDisplayType.value);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_CLUSTER_DISPLAY_TYPE, (int) clusterDisplayType.value);

        VCByte additionalLanguage = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .ADDITIONAL_LANGUAGES, additionalLanguage);
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_MANAGER_ADDITIONAL_LANGUAGE, additionalLanguage.value);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_ADDITIONAL_LANGUAGES, (int) additionalLanguage.value);

        VCByte vehicleLineConfiguration = new VCByte();
        if (mUtil.isPNetArchitecture()) {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                    .PNET_PROXI_VEHICLE_LINE, vehicleLineConfiguration);
        } else {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                    .VEHICLE_LINE_CONFIGURATION, vehicleLineConfiguration);
        }

        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_CONFIGURATION_VALUE, vehicleLineConfiguration.value);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_VEHICLE_LINE_CONFIGURATION, (int) vehicleLineConfiguration.value);

        VCByte canCode24 = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .CAN_NODE_24, canCode24);
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_CAN_24_VALUE, canCode24.value);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_CAN_NODE_24, (int) canCode24.value);

        VCByte bodytype = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .BODY_TYPES, bodytype);
        mPropertyValueMap.put(SystemSettingServiceConstant
                        .PROXI_BODY_TYPE
                , (int) bodytype.value);
        VCByte pamConfiguration = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PAM_CONFIGURATION, pamConfiguration);
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_PAM_CONFIG_VALUE, pamConfiguration.value);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PAM_CONFIGURATION, (int) pamConfiguration.value);

        VCByte buildConfigValue = new VCByte();

        if (mUtil.isPNetArchitecture()) {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant
                    .Proxy.PNET_PROXI_VEHICLE_LINE, buildConfigValue);
        } else {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant
                    .Proxy.VEHICLE_LINE_CONFIGURATION, buildConfigValue);
        }

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_VEHICLE_LINE_CONFIGURATION, (int) buildConfigValue.value);

        VCByte brandByte = new VCByte();
        if (mUtil.isPNetArchitecture()) {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant
                    .Proxy.PNET_BRAND_CONFIGURATION_2, brandByte);
        } else {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant
                    .Proxy.BRAND_CONFIGURATION_2, brandByte);
        }

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "VEHICLE_BRAND_CONFIGURATION_2" + brandByte.value);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_BRAND_CONFIGURATION_2, (int) brandByte.value);


        VCByte specialPackageByte = new VCByte();
        if (mUtil.isPNetArchitecture()) {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant
                    .Proxy.PNET_PROXI_SPECIAL_PACKAGES, specialPackageByte);
        } else {
            mVehicleCfgManager.getByte(SystemSettingServiceConstant
                    .Proxy.PROXI_SPECIAL_PACKAGE_VP, specialPackageByte);
        }

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PROXI_SPECIAL_PACKAGES,
                (int) specialPackageByte.value & 0xFF);


        VCByte canNode35 = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .CAN_NODE_35, canNode35);
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_CAN_35_VALUE, canNode35.value);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_CAN_NODE_35, (int) canNode35.value);

        VCByte proximityWakeup = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PROXIMITY_WAKEUP, proximityWakeup);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "PROXI_PROXIMITY_WAKEUP" + proximityWakeup.value);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PROXIMITY_WAKEUP, (int) proximityWakeup.value);

        // Unit Set will be hidden for all car models
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS, SysInterfaceConstant
                .DisplayUntisUnit.CUSTOM);

        //GPS Presence & TimeZone initialize for PNet
        VCByte gpsPresence = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.VehicleProxy
                .GPS_PRESENCE_PNET, gpsPresence);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_MANAGER_GPS_ACTIVE, gpsPresence.value);

        if ((int) gpsPresence.value == SystemSettingServiceConstant.CommonProxy.PRESENT) {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_PNET_GPS_PRESENCE, SystemSettingServiceConstant.CommonProxy
                    .PRESENT);
        } else {
            mPropertyValueMap.put(SysInterfaceConstant.Kind
                    .PROXI_PNET_GPS_PRESENCE, SystemSettingServiceConstant.CommonProxy
                    .ABSENT);
        }

        VCByte pamSettingPnet = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_PARKSENSE_SETTING, pamSettingPnet);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_PARK_SENSE_SETTING, (int) pamSettingPnet.value);
        TraceLog.log(Log.INFO, "PAM", "main_settings Proxi:" + pamSettingPnet.value);

        VCByte pamSoundDisplaySettingPnet = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_PARKSENSE_SOUND_DISPLAY_SETTING, pamSoundDisplaySettingPnet);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_PARK_SENSE_SOUND_DISPLAY_SETTING, (int) pamSoundDisplaySettingPnet.value);
        TraceLog.log(Log.INFO, "pamSoundDisplaySettingPnet", "main_settings Proxi:" + pamSoundDisplaySettingPnet.value);


        VCByte parkSenseInKeySense = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_KEYSENSE_PARKSENSE_SETTING, parkSenseInKeySense);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_PARK_SENSE_KEYSENSE_SETTING, (int) parkSenseInKeySense.value);
        TraceLog.log(Log.INFO, "KEYSENSE_PAM", "keysense_settings Proxi:" + parkSenseInKeySense.value);


        VCByte parkSenseInKeySenseWarning = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_KEYSENSE_PARKSENSE_WARNING_SETTING, parkSenseInKeySenseWarning);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_PARK_SENSE_KEYSENSE_WARNING_SETTING, (int) parkSenseInKeySenseWarning.value);
        TraceLog.log(Log.INFO, "KEYSENSE_PAM", "keysense-warning_settings Proxi:" + parkSenseInKeySenseWarning.value);


        VCByte pamFrontVolume = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_PARKSENSE_FR_VOLUME, pamFrontVolume);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_FRONT_PARK_SENSE_VOLUME, (int) pamFrontVolume.value);
        TraceLog.log(Log.INFO, "PAM", "Front: proxi " + pamFrontVolume.value);

        VCByte parkKeySenseFrontVolume = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_KEYSENSE_PARKSENSE_FT_VOLUME, parkKeySenseFrontVolume);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_KEYSENSE_FRONT_PARK_SENSE_VOLUME, (int) parkKeySenseFrontVolume.value);
        TraceLog.log(Log.INFO, "parkKeySenseFrontVolume", "Front: proxi " + parkKeySenseFrontVolume.value);

        VCByte pamRearVolume = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_PARKSENSE_RR_VOLUME, pamRearVolume);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_REAR_PARK_SENSE_VOLUME, (int) pamRearVolume.value);
        TraceLog.log(Log.INFO, "PAM", "Rear: proxi " + pamRearVolume.value);


        VCByte parkKeySenseRearVolume = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_KEYSENSE_PARKSENSE_RR_VOLUME, parkKeySenseRearVolume);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PROXI_PNET_KEYSENSE_REAR_PARK_SENSE_VOLUME, (int) parkKeySenseRearVolume.value);
        TraceLog.log(Log.INFO, "parkKeySenseRearVolume", "Rear: proxi " + parkKeySenseRearVolume.value);

        VCByte pNetVehicleProxy = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy.PNET_PROXI_VEHICLE_LINE, pNetVehicleProxy);
        notifyPNetVehicleProxy((pNetVehicleProxy.value & 0xFF));

        VCByte tbmSecondGeneration = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_TBM_SECOND_GENERATION, tbmSecondGeneration);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "PNET_PROXI_TBM_SECOND_GENERATION" + tbmSecondGeneration.value);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PNET_PROXI_TBM_SECOND_GENERATION, (int) tbmSecondGeneration.value);

        VCByte netCfg = new VCByte();
        mVehicleCfgManager.getByte(SystemSettingServiceConstant.Proxy
                .PNET_PROXI_NETCFG_TBM, netCfg);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "PNET_PROXI_NETCFG_TBM" + netCfg.value);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind
                .PNET_PROXI_NETCFG_TBM, (int) netCfg.value);

    }

    /**
     * Method to notify Pnet vehicle line configuration
     * @param value : value read from VehicleConfig
     */
    private void notifyPNetVehicleProxy(int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "PNET_PROXI_VEHICLE_LINE " + value);
        switch (value) {
            case VsmServiceInterfaceConstants.PNetProxyVehicleLine.DT:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PNET_PROXI_VEHICLE_LINE,
                        VsmServiceInterfaceConstants.PNetProxyVehicleLine.DT);
                break;
            case VsmServiceInterfaceConstants.PNetProxyVehicleLine.DS:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PNET_PROXI_VEHICLE_LINE,
                        VsmServiceInterfaceConstants.PNetProxyVehicleLine.DS);
                break;
            case VsmServiceInterfaceConstants.PNetProxyVehicleLine.DJ:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PNET_PROXI_VEHICLE_LINE,
                        VsmServiceInterfaceConstants.PNetProxyVehicleLine.DJ);
                break;
            case VsmServiceInterfaceConstants.PNetProxyVehicleLine.D2:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PNET_PROXI_VEHICLE_LINE,
                        VsmServiceInterfaceConstants.PNetProxyVehicleLine.D2);
                break;
            case VsmServiceInterfaceConstants.PNetProxyVehicleLine.RU:
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PNET_PROXI_VEHICLE_LINE,
                        VsmServiceInterfaceConstants.PNetProxyVehicleLine.RU);
                break;
            default:
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "PNET_PROXI_VEHICLE_LINE default case" + value);
                break;

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set default unit value based on country code
     */
    public void setDefaultUnitValue() {
        entryLog();
        int unit;
        int marketValue = mPropertyValueMap.get(VsmServiceInterfaceConstants
                .Kind.PROXI_MARKET_AREA);
        int vehicleLineConfiguration = mPropertyValueMap.get(
                VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_LINE_CONFIGURATION);
        int countryCode = mPropertyValueMap.get(
                VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        switch (countryCode) {
            case VsmServiceInterfaceConstants.CountryCode.FAEROE_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.UNITED_KINGDOM:
                unit = SysInterfaceConstant.DisplayUntisUnit.IMPERIAL;
                break;
            case VsmServiceInterfaceConstants.CountryCode.PUERTO_RICO:
            case VsmServiceInterfaceConstants.CountryCode.UNITED_STATES_OF_AMERICA:
                unit = SysInterfaceConstant.DisplayUntisUnit.US;
                break;
            case VsmServiceInterfaceConstants.CountryCode.ARGENTINA:
            case VsmServiceInterfaceConstants.CountryCode.BOLIVIA:
            case VsmServiceInterfaceConstants.CountryCode.BRAZIL:
            case VsmServiceInterfaceConstants.CountryCode.COLOMBIA:
            case VsmServiceInterfaceConstants.CountryCode.COSTA_RICA:
            case VsmServiceInterfaceConstants.CountryCode.CUBA:
            case VsmServiceInterfaceConstants.CountryCode.DOMINICAN_REPUBLIC:
            case VsmServiceInterfaceConstants.CountryCode.ECUADOR:
            case VsmServiceInterfaceConstants.CountryCode.EL_SALVADOR:
            case VsmServiceInterfaceConstants.CountryCode.GUATEMALA:
            case VsmServiceInterfaceConstants.CountryCode.HAITI:
            case VsmServiceInterfaceConstants.CountryCode.HONDURAS:
            case VsmServiceInterfaceConstants.CountryCode.NICARAGUA:
            case VsmServiceInterfaceConstants.CountryCode.PANAMA:
            case VsmServiceInterfaceConstants.CountryCode.PARAGUAY:
            case VsmServiceInterfaceConstants.CountryCode.PERU:
            case VsmServiceInterfaceConstants.CountryCode.URUGUAY:
            case VsmServiceInterfaceConstants.CountryCode.VENEZUELA:
            case VsmServiceInterfaceConstants.CountryCode.BARBADOS_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.BELIZE:
            case VsmServiceInterfaceConstants.CountryCode.CHILE:
            case VsmServiceInterfaceConstants.CountryCode.GUYANA:
            case VsmServiceInterfaceConstants.CountryCode.JAMACIA:
            case VsmServiceInterfaceConstants.CountryCode.ST_THOMAS_US_VIRGIN_ISLANDS:
            case VsmServiceInterfaceConstants.CountryCode.SURINAME:
            case VsmServiceInterfaceConstants.CountryCode.TRINIDAD_TOBAGO:
                unit = SysInterfaceConstant.DisplayUntisUnit.STANDARD;
                break;
            default:
                if (marketValue == SysInterfaceConstant.MarketAreaProxy.NAFTA
                        && vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
                    unit = SysInterfaceConstant.DisplayUntisUnit.METRIC_A;
                } else if (marketValue == SysInterfaceConstant.MarketAreaProxy.LATAM
                        && vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
                    unit = SysInterfaceConstant.DisplayUntisUnit.METRIC_B;
                } else if (vehicleLineConfiguration == VsmServiceInterfaceConstants.VehicleLineConfiguration.STRADA) {
                    unit = SysInterfaceConstant.DisplayUntisUnit.METRIC_A;
                } else {
                    unit = SysInterfaceConstant.DisplayUntisUnit.METRIC;
                }
                break;
        }

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_UNITS, unit);
        exitLog();
    }

    /**
     * @param kind : Kind constant value
     * @return boolean : Status.
     * @brief Method to check kind belongs to telematic req
     */
    public boolean isTelematicKind(int kind) {
        TraceLog.entryLog();
        boolean status;
        switch (kind) {
            case SysInterfaceConstant.Kind.LANGUAGE:
            case VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI:
            case SysInterfaceConstant.Kind.PAM_ALERT_MODE:
            case SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
            case SysInterfaceConstant.Kind.PAM_ALERT_FRONT_VOLUME:
            case SysInterfaceConstant.Kind.PAM_ALERT_REAR_VOLUME:
            case SysInterfaceConstant.Kind.FORMAT_12_24:
            case SysInterfaceConstant.Kind.ACTIVE_PARK_MODE:
            case SysInterfaceConstant.Kind.ACTIVE_PARK_PROX_CHIME:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ:
            case VsmServiceInterfaceConstants.Kind.GEOLOCATION:
                status = true;
                break;
            case VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                if (mUtil.isDT25()) {
                    status = true;
                } else {
                    status = false;
                }
                break;
            default:
                status = false;
                break;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param kind : Kind constant value
     * @return boolean : Status.
     * @brief Method to check kind belongs to Main Status req
     */
    public boolean isMainStatusNotificationKind(int kind) {
        TraceLog.entryLog();
        boolean status;
        switch (kind) {
            case SysInterfaceConstant.Kind.AUTO_ON_RADIO:
            case SysInterfaceConstant.Kind.RADIO_OFF_WITH_DOOR:
            case SysInterfaceConstant.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR:
                status = true;
                break;
            default:
                status = false;
                break;
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @param popUpId       : popup Id.
     * @param title         : popup title.
     * @param content       : popup content.
     * @param popUpType     : popup type.
     * @param popUpPriority : popUp Priority.
     * @param popUpTimeout  : popUp Timeout.
     * @param settingsId    : settingsId.
     * @brief Method to create remote view and show Popup.
     */
    public int showPopup(int popUpId, String title, String content, int popUpType,
                         int popUpPriority, int popUpTimeout, int settingsId) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "showPopup  title : " + title
                        + " content : " + content + "settingsId : " + settingsId + "popUpId : " + popUpId);
        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_SERVICE_SHOW_POPUP, "settingsId:" + settingsId + " popUpId: " + popUpId
                + "popUpType:" + popUpType);
        int popUpReceiptNumber = SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER;
        mPopUpId = popUpId;
        if (popUpType == SystemSettingServiceConstant.PopupType.THREE_BUTTON_POPUP) {
            RemoteViews views;
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                views = new RemoteViews(mContext.getPackageName(), R.layout
                        .two_button_popup_with_one_message);
                views.setCharSequence(R.id.text_view_message1,
                        SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
            } else {
                String currentLanguage = String.valueOf(ConfigurationCompat
                        .getLocales(Resources.getSystem().getConfiguration()));
                if (settingsId == VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET
                        && screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        && currentLanguage.toLowerCase().contains(SystemSettingServiceConstant.PORTUGAL_STRING_VALUE)) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .two_button_popup_factory);
                    views.setCharSequence(R.id.text_view_message2,
                            SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
                } else if (settingsId == VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET
                        && screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .two_button_popup);
                    views.setTextViewTextSize(R.id.text_view_message1, TypedValue.COMPLEX_UNIT_PX,
                            mContext.getResources().getDimension(hmi.common.resources.R.dimen.text_size_40_px));
                    views.setCharSequence(R.id.text_view_message1,
                            SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
                } else {
                    views = new RemoteViews(mContext.getPackageName(), R.layout
                            .two_button_popup);
                    views.setCharSequence(R.id.text_view_message2,
                            SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
                }
            }

            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);

            if (settingsId == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION) {
                String buttonBack = Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.PopupConstant.BUTTON_BACK);
                views.setCharSequence(R.id.button_one,
                        SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonBack);
                String buttonNext = Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.PopupConstant.BUTTON_NEXT);
                views.setCharSequence(R.id.button_two,
                        SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonNext);

                final Intent onClickIntent = mPopupControlManager.createIntent();
                onClickIntent.setClass(mContext, PopupReceiver.class);
                onClickIntent.setAction(Intent.ACTION_SEND);
                onClickIntent.putExtra("popUpId", popUpId);
                onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                        SystemSettingServiceConstant.PopupAction.BUTTON_BACK);
                final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                        SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                                .FLAG_UPDATE_CURRENT);
                views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

                final Intent onClickIntent2 = mPopupControlManager.createIntent();
                onClickIntent2.setClass(mContext, PopupReceiver.class);
                onClickIntent2.setAction(Intent.ACTION_SEND);
                onClickIntent2.putExtra("popUpId", popUpId);
                onClickIntent2.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                        SystemSettingServiceConstant.PopupAction.BUTTON_NEXT);
                final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                        SystemSettingServiceConstant.CANCEL_BUTTON_REQUEST_CODE, onClickIntent2,
                        PendingIntent.FLAG_UPDATE_CURRENT);
                views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntent2);

                final Intent onClickIntent3 = mPopupControlManager.createIntent();
                onClickIntent3.setClass(mContext, PopupReceiver.class);
                onClickIntent3.setAction(Intent.ACTION_SEND);
                onClickIntent3.putExtra("popUpId", popUpId);
                onClickIntent3.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                        SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
                final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                        SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent3, PendingIntent
                                .FLAG_UPDATE_CURRENT);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popUpPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(popUpTimeout).setContent(views)
                        .setUserOperation(true);

                int[] ids = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
                reqInfo.setOperationEnabled(true);
                reqInfo.setOperationEnabledParts(ids);

                List<Intent> intentList = new ArrayList<>();
                intentList.add(onClickIntent);
                intentList.add(onClickIntent2);
                intentList.add(onClickIntent3);

                mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
                popUpReceiptNumber = mReceiptNumber;
                TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
                if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                    mPopupControlManager.registerIntent(intentList, mReceiptNumber);
                }
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_SERVICE_THREE_BUTTON_POPUP_RECEIPT_NO, mReceiptNumber);

            } else {

                if (settingsId == SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA
                        && popUpId == SystemSettingServiceConstant.PopUpId.TBM_FAILURE_ACK) {
                    String buttonOk = Utils.getStringResource(mContext,
                            SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
                    views.setCharSequence(R.id.button_one,
                            SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);
                    String buttonClose = Utils.getStringResource(mContext,
                            SystemSettingServiceConstant.PopupConstant.BUTTON_CLOSE);
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "showPopup settingsId : " + settingsId + " buttonClose  : " + buttonClose);
                    views.setCharSequence(R.id.button_two,
                            SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonClose);
                    views.setViewVisibility(R.id.image_view_icon_close, View.INVISIBLE);
                } else {
                    String buttonYes = Utils.getStringResource(mContext,
                            SystemSettingServiceConstant.PopupConstant.BUTTON_YES);
                    views.setCharSequence(R.id.button_one,
                            SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonYes);

                    String buttonCancel = Utils.getStringResource(mContext,
                            SystemSettingServiceConstant.PopupConstant.BUTTON_CANCEL);
                    views.setCharSequence(R.id.button_two,
                            SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonCancel);
                }

                final Intent onClickIntent = mPopupControlManager.createIntent();
                onClickIntent.setClass(mContext, PopupReceiver.class);
                onClickIntent.setAction(Intent.ACTION_SEND);
                onClickIntent.putExtra("popUpId", popUpId);
                onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                        SystemSettingServiceConstant.PopupAction.BUTTON_ACCEPT);
                final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                        SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                                .FLAG_UPDATE_CURRENT);
                views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);

                final Intent onClickIntent2 = mPopupControlManager.createIntent();
                onClickIntent2.setClass(mContext, PopupReceiver.class);
                onClickIntent2.setAction(Intent.ACTION_SEND);
                onClickIntent2.putExtra("popUpId", popUpId);
                onClickIntent2.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                        SystemSettingServiceConstant.PopupAction.BUTTON_CANCEL);
                final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                        SystemSettingServiceConstant.CANCEL_BUTTON_REQUEST_CODE, onClickIntent2,
                        PendingIntent.FLAG_UPDATE_CURRENT);
                views.setOnClickPendingIntent(R.id.button_two, onClickPendingIntent2);

                final Intent onClickIntent3 = mPopupControlManager.createIntent();
                onClickIntent3.setClass(mContext, PopupReceiver.class);
                onClickIntent3.putExtra("popUpId", popUpId);
                onClickIntent3.setAction(Intent.ACTION_SEND);
                onClickIntent3.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                        SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
                final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                        SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent3, PendingIntent
                                .FLAG_UPDATE_CURRENT);
                views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

                ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
                reqInfo.setShowPriority(popUpPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(popUpTimeout).setContent(views)
                        .setUserOperation(true);

                int[] ids = {R.id.button_one, R.id.button_two, R.id.image_view_icon_close};
                reqInfo.setOperationEnabled(true);
                reqInfo.setOperationEnabledParts(ids);

                if (popUpId == SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS_CONFIRMATION) {
                    views.setViewVisibility(R.id.image_view_icon_close, View.GONE);
                }

                List<Intent> intentList = new ArrayList<>();
                intentList.add(onClickIntent);
                intentList.add(onClickIntent2);
                intentList.add(onClickIntent3);

                mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
                popUpReceiptNumber = mReceiptNumber;
                TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
                if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                    mPopupControlManager.registerIntent(intentList, mReceiptNumber);
                }
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_SERVICE_THREE_BUTTON_POPUP_RECEIPT_NO, mReceiptNumber);
            }

        } else if (popUpType == SystemSettingServiceConstant.PopupType.BASIC_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup_without_close);

            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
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

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_POPUP_RECEIPT_NO, mReceiptNumber);
            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }

        } else if (popUpType == SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);
            views.setViewVisibility(R.id.text_view_title, View.VISIBLE);
            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk;
            int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
            if (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    && title ==  SystemSettingServiceConstant.BLANK_STRING) {
                views.setInt(R.id.driver_line, SystemSettingServiceConstant
                        .SET_BG_CHAR_SEQ_METHOD_NAME, VsmServiceInterfaceConstants.INITIAL_VALUE);
            }
            if (settingsId == VsmServiceInterfaceConstants.Kind.LANGUAGE_HMI && null != mSlocale) {
                Configuration config = new Configuration(mContext.getResources().getConfiguration());
                config.setLocale(mSlocale);
                buttonOk = mContext.createConfigurationContext(config)
                        .getString(hmi.common.resources.R.string.vf_service_button_string_ok);
            } else {
                buttonOk = Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
            }
            views.setCharSequence(R.id.button_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            if (settingsId == VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI
                    || settingsId == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION) {
                views.setViewVisibility(R.id.text_view_title, View.INVISIBLE);
            }
            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);


            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.setAction(Intent.ACTION_SEND);
            onClickIntent2.putExtra("popUpId", popUpId);
            onClickIntent2.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);
            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            if (isItemGreyedOut(settingsId)) {
                reqInfo.setShowPriority(popUpPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(popUpTimeout).setContent(views)
                        .setUserOperation(true)
                        .setCanceledOnTouchOutside(true);
            } else {
                reqInfo.setShowPriority(popUpPriority)
                .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);
            }

            int[] ids = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_TWO_BUTTON_POPUP_RECEIPT_NO, mReceiptNumber);

        } else if (popUpType == SystemSettingServiceConstant.PopupType.NO_BUTTON_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.no_button_popup);
            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_NO_BUTTON_POPUP_RECEIPT_NO, mReceiptNumber);

        } else if (popUpType == SystemSettingServiceConstant.PopupType.NO_BUTTON_POPUP_FULL_SCREEN) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.abnormal_temp_full_screen_popup);
            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            Point point = mPopupControlManager.setPopupPosition(0, 0);
            reqInfo.setDisplayPosition(point, true);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_NO_BUTTON_POPUP_RECEIPT_NO, mReceiptNumber);

        } else if (popUpType == SystemSettingServiceConstant.PopupType.BANNER_TYPE_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_2);
            views.setCharSequence(R.id.text_view_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_two,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            views.setViewVisibility(R.id.image_view_icon_close, View.GONE);
            int check = mContext.getResources().getIdentifier(SystemSettingServiceConstant.IC_POPUP_SUCCESS,
                    "drawable", "hmi.common.resources");
            views.setImageViewResource(R.id.image_view_icon, check);
            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);


            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] ids = {R.id.button_one};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            Point point = mPopupControlManager.setPopupPosition(0, 0);
            reqInfo.setDisplayPosition(point, true);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_BANNER_TYPE_POPUP_RECEIPT_NO, mReceiptNumber);

        } else if (popUpType == SystemSettingServiceConstant.PopupType.BANNER_TYPE_POPUP_PORTRAT) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_7);
            views.setCharSequence(R.id.text_view_message,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);
            int check = mContext.getResources().getIdentifier(SystemSettingServiceConstant.IC_POPUP_SUCCESS,
                    "drawable", "hmi.common.resources");
            views.setImageViewResource(R.id.image_view_icon, check);
            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);


            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] ids = {R.id.button_one};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            Point point = mPopupControlManager.setPopupPosition(0, 0);
            reqInfo.setDisplayPosition(point, true);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_BANNER_TYPE_POPUP_RECEIPT_NO, mReceiptNumber);

        } else if (popUpType == SystemSettingServiceConstant.PopupType.INFORMATION_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.banner_type_3);
            setRemoteViewText(views, content);
            setRemoteImageBackground(views);
            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(SystemSettingServiceConstant.SETTING_SAVED_POPUP_PRIORITY)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] buttonIds = {R.id.image_view_icon_close};

            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(buttonIds);
            reqInfo.setDisplayPosition(new Point(mXPosition, mYPosition), true);
            reqInfo.setCanceledOnTouchOutside(true);
            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);

            if ((!mUtil.isPNetArchitecture()) && (!mUtil.isDT25())) {
                mSettingSavedPopupTimeoutHandler.removeCallbacks(mSettingSavedPopupTimeoutRunnable);
                mSettingSavedPopupTimeoutHandler.postDelayed(mSettingSavedPopupTimeoutRunnable,
                        SystemSettingServiceConstant.SETTING_SAVED_POPUP_TIMEOUT);
            }

            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(onClickIntent, mReceiptNumber);
            }
        } else if (popUpType == SystemSettingServiceConstant.PopupType.BASIC_POPUP_WITH_CLOSE) {

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.one_button_popup);

            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);

            views.setViewVisibility(R.id.button_one, View.GONE);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] ids = {R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_TWO_BUTTON_POPUP_RECEIPT_NO, mReceiptNumber);

        } else if (popUpType == SystemSettingServiceConstant.PopupType.BASIC_POPUP_WITH_PROGRESS) {

            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.no_button_popup_with_doted_progress_bar);

            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);

            views.setViewVisibility(R.id.button_one, View.GONE);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] ids = {R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log(mPopUpService, mReceiptValue + mReceiptNumber);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }

        } else if (popUpType == SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP_WITH_IMAGE) {

            RemoteViews views = new RemoteViews(mContext.getPackageName(), R.layout.fcc_id_layout);
            String label = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.PopupConstant.SYS_INFO_FCC_LABEL);
            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_Label,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, label);
            views.setCharSequence(R.id.text_view_message,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
            String buttonOk = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            views.setImageViewIcon(R.id.image_view_picture,
                    getIconFromDrawable(Utils.getDrawableResource(mContext,
                            SystemSettingServiceConstant.FCC_ID_LOGO)));

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popUpId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent);


            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.setAction(Intent.ACTION_SEND);
            onClickIntent2.putExtra("popUpId", popUpId);
            onClickIntent2.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
            final PendingIntent onClickPendingIntent3 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent3);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            List<Intent> intentList = new ArrayList<>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;
            TraceLog.log("PopUpService", "ReceiptNumber " + mReceiptNumber);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_TWO_BUTTON_POPUP_RECEIPT_NO, mReceiptNumber);

        } else if (popUpType == SystemSettingServiceConstant.PopupType.PROGRESS_BAR_POPUP) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.no_button_popup_with_doted_progress_bar);
            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, title);
            views.setCharSequence(R.id.text_view_message,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, content);
            views.setViewVisibility(R.id.image_view_icon_close, View.GONE);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            mReceiptNumber = mPopupControlManager.show(popUpId, reqInfo, mPopuplistener);
            popUpReceiptNumber = mReceiptNumber;

            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_PROGRESS_BAR_POPUP_RECEIPT_NO, mReceiptNumber);

        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "SHOW POPUP, VALUE : " + popUpType);
        }
        exitLog();
        TraceLog.log(Log.INFO, "SSS", "showPopup popUpId : " + popUpId + " mReceiptNumber : " + mReceiptNumber);

        return popUpReceiptNumber;

    }

    /**
     * @brief Method to list Greyedout after Driver distraction
     * @return
     */
    public boolean isItemGreyedOut(int kind) {
        TraceLog.entryLog();
        boolean isValidSetting;
        switch (kind) {
            case VsmServiceInterfaceConstants.Kind.SOFTWARE_DOWNLOADS_OVER_WIFI :
            case VsmServiceInterfaceConstants.Kind.THEME_MODE :
            case VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME:
            case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION:
                isValidSetting = true;
                break;

            default:
                isValidSetting = false;
                break;
        }
        TraceLog.exitLog();
        return isValidSetting;
    }

    /**
     * @brief Method to set popup view text.
     * @param remoteViews : Instance of RemoteViews
     */
    private void setRemoteViewText(RemoteViews remoteViews, String content) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            remoteViews.setTextViewText(R.id.text_view_one, content);
        } else {
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, mRemoteViewNull);
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to set popup view images.
     * @param remoteViews : Instance of RemoteViews.
     */
    private void setRemoteImageBackground(RemoteViews remoteViews) {
        TraceLog.entryLog();
        if (remoteViews != null) {
            int close = mContext.getResources().getIdentifier(SystemSettingServiceConstant.IC_POPUP_CLOSE,
                    "drawable", "hmi.common.resources");
            remoteViews.setImageViewResource(R.id.image_view_icon_close, close);
            int check = mContext.getResources().getIdentifier(SystemSettingServiceConstant.IC_POPUP_SUCCESS,
                    "drawable", "hmi.common.resources");
            remoteViews.setImageViewResource(R.id.image_view_icon, check);
        } else {
            mLoggerInstance.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, mRemoteViewNull);
        }
        TraceLog.exitLog();
    }

    /**
     * @param data : Received from CpuComService.
     * @brief Method to notify the Interaction Status Notifications.
     */
    public void setInteractionCommand(byte[] data) {

        entryLog();

        if (data[17] != mInteractionData.getRadioOffWithDoor()) {
            if (mUtil.isProfileSettingsFromCloud(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR)
                    && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                mPersonalAccountConnectedProfileManager
                        .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants.Kind
                                .RADIO_OFF_WITH_DOOR, (int) data[17]);
            } else {
                mInteractionData.setRadioOffWithDoor(data[17]);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR,
                        (int) data[17]);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR,
                        (int) data[17]);
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.RADIO_OFF_WITH_DOOR, (int) data[17]);
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR, (int) data[17]);
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .RADIO_OFF_WITH_DOOR, (int) data[17]);
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .KEY_OFF_OPTIONS_RADIO_OFF_WITH_DOOR, (int) data[17]);
        }

        if (data[18] != mInteractionData.getAudioAutoOnRadio()) {

            if (mUtil.isProfileSettingsFromCloud(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO)
                && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                mPersonalAccountConnectedProfileManager
                    .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants.Kind
                        .AUTO_ON_RADIO, (int) data[18]);
            } else {
                mInteractionData.setAudioAutoOnRadio(data[18]);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO, (int) data[18]);
                notifyStatus(VsmServiceInterfaceConstants.Kind.AUTO_ON_RADIO, (int) data[18]);
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .AUTO_ON_RADIO, (int) data[18]);

        }
        exitLog();
    }

    /**
     * @brief Method to call when service connection is successfully connected to DDService.
     */
    @Override
    public void onDdServiceBinderReceived() {
        TraceLog.entryLog();
        int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
        if (countryCode == VsmServiceInterfaceConstants.CountryCode.HONG_KONG) {
            mDdControlManager.subscribe(EJudgmentType.Type1, mJudgmentListener);
        } else {
            mDdControlManager.subscribe(EJudgmentType.Type4, mJudgmentListener);
        }

        mDdControlManager.subscribe(EJudgmentType.Type3, mJudgmentListener);

        getDriverDistractionStatus();
        TraceLog.exitLog();
    }

    /**
     * @brief Get Driver Distraction Status
     */
    public void getDriverDistractionStatus() {
        TraceLog.entryLog();
        int judgmentType1 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
        int judgmentType3 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;
        int judgmentType4 = VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED;

        if (mDdControlManager != null) {
            try {
                int countryCode = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_COUNTRY_CODE);
                if (countryCode == VsmServiceInterfaceConstants.CountryCode.HONG_KONG) {
                    judgmentType1 = (mDdControlManager.getJudgementState(EJudgmentType.Type1)
                            .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                            .JudgmentState.RESTRICTED :
                            VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);

                } else {
                    judgmentType4 = (mDdControlManager.getJudgementState(EJudgmentType.Type4)
                            .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                            .JudgmentState.RESTRICTED :
                            VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);

                }
                judgmentType3 = (mDdControlManager.getJudgementState(EJudgmentType.Type3)
                        .equals(ERestrictionState.RESTRICTED) ? VsmServiceInterfaceConstants
                        .JudgmentState.RESTRICTED :
                        VsmServiceInterfaceConstants.JudgmentState.NOT_RESTRICTED);
            } catch (IllegalStateException ex) {
                mLoggerInstance.warn(SystemSettingServiceLogId.GET_DD_STATUS_REMOTE_EXCEPTION, ex.toString());
            }
        }

        mLoggerInstance.info(SystemSettingServiceLogId
                .SYSTEM_SETTING_SERVICE_DD_JUDGEMENT3, judgmentType3);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_DD_JUDGEMENT4, judgmentType4);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_DD_JUDGEMENT1, judgmentType1);

        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_3,
                judgmentType3);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_4,
                judgmentType4);
        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DRIVER_DISTRACTION_JUDGEMENT_TYPE_1,
                judgmentType1);
        TraceLog.exitLog();
    }


    /**
     * @brief Interface to notify IsmManager Binder is received.
     */
    @Override
    public void onIsmBinderReceived() {
        TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG,
                " onIsmBinderReceived mIsmManager " + mIsmManager);

        mIsmManager.subscribeScreenOff(mAvailabilityChangeListener);
        mIsmManager.subscribeFullHmiDisplayStatus(mFullHmiDisplayStatusListener);
        mIsmManager.subscribeSystemState(mSystemStateListener);
        mIsmManager.subscribeAbnormalDisplayTempPopupStatus(mIAbnormalDisplayTempPopupStatusListener);
        mIsmManager.subscribeRadioOffDelay(mRadioOffDelayListener);

        mIsFullHmiDisplayed = mIsmManager.getFullHmiDisplayStatus();
        mSystemState = mIsmManager.getSystemState();
        mLoggerInstance.info(SystemSettingServiceLogId.ISM_FULL_DISPLAY_HMI_STATUS_INITIAL,
                mIsFullHmiDisplayed);
        mLoggerInstance.info(SystemSettingServiceLogId.ISM_SYSTEM_STATE_INITIAL_STATUS, mSystemState.name());
        TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG, ("SystemState initial status : "
                + mSystemState.name()));
        TraceLog.log(SystemSettingServiceConstant.GEOLOCATION_POPUP_TAG, ("FullHMIDisplay initial status : "
                + Boolean.toString(mIsFullHmiDisplayed)));

        mDisplayTempPopupStatus = mIsmManager.getAbnormalDisplayTempPopupStatus();
        if (!mAbnormalDisplayTempTimer.isRunning()) {
            mAbnormalDisplayTempTimer.start();
        }
    }

    /**
     * @brief Method to register for VIsmManager Binder notification.
     */
    @Override
    public void registerIsmBinderReceiver() {
        mIsmManager.registerIsmBinderListener(this);
    }

    /**
     * @brief Handler class for System Setting Notification
     */
    private class SystemSettingNotificationHandler extends Handler {

        /**
         * Weak reference object
         */
        private WeakReference<RemoteCallbackList<ISystemSettingServiceListener>> mCallback;

        /**
         * @param callback : ISystemSettingServiceListener callback list.
         * @brief Method to set callback reference of list of ISystemSettingServiceListener.
         */
        public void setCallbackListener(RemoteCallbackList<ISystemSettingServiceListener> callback) {
            mCallback = new WeakReference<>(callback);
        }

        /**
         * @param msg : Instance of message bundle.
         * @breif This method executes handler specified task
         */
        @Override
        public void handleMessage(Message msg) {
            Bundle bundle = msg.getData();
            int kind = bundle.getInt("kind");
            int value = bundle.getInt("value");

            RemoteCallbackList<ISystemSettingServiceListener> callback = mCallback.get();
            if (callback != null) {
                int broadcastCount = callback.beginBroadcast();
                for (int index = 0; index < broadcastCount; index++) {
                    try {
                        callback.getBroadcastItem(index).notifyStatus(kind, value);
                    } catch (RemoteException remoteException) {
                        TraceLog.log("RemoteException" + remoteException);
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYS_CALLBACK_EXCEPTION, remoteException.getMessage());

                    } catch (IllegalStateException e) {
                        TraceLog.log("IllegalStateException: " + e);
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYS_CALLBACK_EXCEPTION, e.getMessage());
                    } catch (NullPointerException e) {
                        TraceLog.log("NullPointerException: " + e);
                        mLoggerInstance.warn(SystemSettingServiceLogId
                                .SYS_CALLBACK_EXCEPTION, e.getMessage());
                    }
                }
                callback.finishBroadcast();
            }
        }
    }

    /**
     * @param data : Data byte array of Vehicle info command.
     * @brief Method to check the Vehicle info
     */
    private void setVehicleInfoStatus(byte[] data) {
        entryLog();
        int dayNightModeStatus = data[SystemSettingServiceConstant.DAY_NIGHT_MODE_STATUS_POSITION];
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "setThemeMode setAuto dayNightModeStatus "
                + dayNightModeStatus);

        int sThemeMode = VsmServiceInterfaceConstants.INVALID_VALUE;
        SharedPreferences pref = mContext.getSharedPreferences(SysInterfaceConstant.SYSTEM_SETTINGS, 0);
        if (pref != null) {
            sThemeMode = pref.getInt(SysInterfaceConstant.THEME_MODE, SysInterfaceConstant.ThemeMode.AUTO);
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "setThemeMode setAuto sThemeMode "
                + sThemeMode);

        if (dayNightModeStatus == SystemSettingServiceConstant.DayNightStaus.ON) {
            mDayNightModeStatus = SysInterfaceConstant.DayNightModeStatus.NIGHT;
        } else if (dayNightModeStatus == SystemSettingServiceConstant.DayNightStaus.OFF) {
            mDayNightModeStatus = SysInterfaceConstant.DayNightModeStatus.DAY;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "SET VEHICLE INFO STATUS, VALUE : " + dayNightModeStatus);
        }

        if (sThemeMode == UiModeManager.MODE_NIGHT_AUTO) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "setThemeMode setAuto mDayNightModeStatus" + mDayNightModeStatus);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_NIGHT_MODE_STATUS, mDayNightModeStatus);
            mPersonalAccountManager.setProfileChangedStatus(false);

            ThemeManager.getInstance().setAutoThemeMode();

        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "setThemeMode setAuto not Auto " + dayNightModeStatus);
        }

        notifyStatus(SysInterfaceConstant.Kind.DAY_NIGHT_STATUS, mDayNightModeStatus);
        exitLog();
    }

    /**
     * @brief Interface to notify VehiclePowerServiceManager Binder is received.
     */
    @Override
    public void onVehiclePwrManagerBinderReceived() {
        entryLog();
        subscribePowerListener();
        exitLog();
    }

    /**
     * @brief Method to register for VehiclePowerServiceManager Binder notification.
     */
    @Override
    public void registerVehiclePwrManagerBinderReceiver() {
        entryLog();
        mVehiclePwrManager.registerVehiclePwrBinderListener(this);
        exitLog();
    }

    /**
     * @brief This method subscribe to the listeners of VehiclePowerManager.
     */
    private void subscribePowerListener() {
        entryLog();
        mVehiclePwrManager.subscribeService(mVehiclePowerServiceListener);
        exitLog();
    }

    /**
     * @brief This method should be called whenever the notification related to SystemSettingService
     *         data is required from CpuComService.`
     */
    private void getCpuComNotification() {
        entryLog();
        sendOutsideRtcRequest();

        if (mUtil.isPNetArchitecture()) {
            mVehicleCpuComManager.sendCommand(new GwLin12GettingRequest());
            mVehicleCpuComManager.sendCommand(new PtsChimeStatGettingRequest());
        } else {
            //send command to get the ignition status
            mVehicleCpuComManager.sendCommand(new BhBcm1StatusGettingRequest());
            mVehicleCpuComManager.sendCommand(new BhBcm2StatusGettingRequest());

            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.G_CHEROKEE
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.HDCC
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DT
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.DS
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    != VsmServiceInterfaceConstants.VehicleModel.RU
                    || !mUtil.isDT25()) {
                //send command to get IPC time
                mVehicleCpuComManager.sendCommand(new IpcTimeRequest());

            }
            mVehicleCpuComManager.sendCommand(new StatusTbmRequest());
        }
        //send command to get display mode
        mVehicleCpuComManager.sendCommand(new DisplayModeGetRequestCommand());

        mVehicleCpuComManager.sendCommand(new VehicleInfoMessageGetRequestCommand());
        mVehicleCpuComManager.sendCommand(new InteractionStatusRequest());

        exitLog();
    }

    /**
     * @param data : Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingCommand(byte[] data) {
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "setSettingCommand SSS" + Arrays.toString(data));
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        entryLog();
        if (data[SystemSettingServiceConstant.LANGUAGE_POSITION] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && data[SystemSettingServiceConstant.LANGUAGE_POSITION] != mSettingData.getLanguage()) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SHOW_LANG_CHANGE_RECEIVED,
                    data[SystemSettingServiceConstant.LANGUAGE_POSITION]);
            mIsIpcResponseReceived = true;

            if (mPersonalAccountManager.getUpdateLanguageResponseStatus()) {
                int[] languageIds = PersonalAccountManager.getInstance().getLanguageIds();
                int[] additionalLanguageIds = PersonalAccountManager.getInstance().getmAdditionalLanguageIds();
                int receivedLanguage = data[SystemSettingServiceConstant.LANGUAGE_POSITION];
                if (languageIds.length == VsmServiceInterfaceConstants.INITIAL_VALUE
                        || Arrays.stream(languageIds).anyMatch(i -> i == receivedLanguage)
                        || Arrays.stream(additionalLanguageIds).anyMatch(i -> i == receivedLanguage)) {
                    if (mLanguagePopupCancelTimer.isRunning()) {
                        mLanguagePopupCancelTimer.stop();
                        mLanguagePopupDelayTimer.start();
                    }
                    mSettingData.setLanguage(data[SystemSettingServiceConstant.LANGUAGE_POSITION]);
                    int selectedLanguage = mUtil.getVehicleServicePropertyConstantForLanguage(
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            data[SystemSettingServiceConstant.LANGUAGE_POSITION]);
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "selectedLanguage" + selectedLanguage
                                    + "data :" + SystemSettingServiceConstant.LANGUAGE_POSITION);
                    if (changeLocale(selectedLanguage)) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                                .LANGUAGE, selectedLanguage);

                        notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);

                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANGUAGE_CHANGE,
                                selectedLanguage);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "changeLocale" + selectedLanguage);
                    }
                } else {
                    if (mLanguagePopupCancelTimer.isRunning()) {
                        mLanguagePopupCancelTimer.stop();
                        mLanguagePopupDelayTimer.start();
                    }
                    byte defaultLanguageId = (byte) mPersonalAccountManager.getDefaultLanguageIds();
                    mSettingData.setLanguage(defaultLanguageId);
                    int selectedLanguage = mUtil.getVehicleServicePropertyConstantForLanguage(
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            defaultLanguageId);
                    if (changeLocale(selectedLanguage)) {
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                                .LANGUAGE, selectedLanguage);

                        notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANGUAGE_CHANGE_DEFAULT,
                                selectedLanguage);
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "changeLocale" + selectedLanguage);
                    }
                }

            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_UPDATE_LANGUAGE_RESPONSE_STATUS_FALSE);
            }
        }
        if (data[SystemSettingServiceConstant.FORMAT_12_24_POSITION] != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.FORMAT_12_24_POSITION]
                != mSettingData.getHourMode()) {
            mSettingData.setHourMode(data[SystemSettingServiceConstant.FORMAT_12_24_POSITION]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE,
                    VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, data[
                            SystemSettingServiceConstant.FORMAT_12_24_POSITION]);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, mUtil
                    .getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
            if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24)
                    == SysInterfaceConstant.INITIAL_VALUE) {
                Settings.System.putString(mContext.getContentResolver(),
                        Settings.System.TIME_12_24, SysInterfaceConstant.TWELVE_HOURS);
                mIsTimeInTwelveHourFormat = true;
            } else {
                Settings.System.putString(mContext.getContentResolver(),
                        Settings.System.TIME_12_24,
                        SysInterfaceConstant.TWENTY_FOUR_HOURS);
                mIsTimeInTwelveHourFormat = false;
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                            .TIME_FORMAT_12_24,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, mPropertyValueMap.get(
                            VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
        }
        if (data[SystemSettingServiceConstant.PAM_ALERT_MODE] != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && data[SystemSettingServiceConstant.PAM_ALERT_MODE] != mSettingData.getPamAlertMode()) {
            mSettingData.setPamAlertMode(data[SystemSettingServiceConstant.PAM_ALERT_MODE]);
            mUtil.setPamAlertVolume(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE, (int) data[
                    SystemSettingServiceConstant.PAM_ALERT_MODE]);
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE));
        }
        if (data[SystemSettingServiceConstant.PAM_ALERT_FRONT_VOLUME] != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.PAM_ALERT_FRONT_VOLUME]
                != mSettingData.getPamAlertFrontVolume()) {
            mSettingData.setPamAlertFrontVolume(data[SystemSettingServiceConstant
                    .PAM_ALERT_FRONT_VOLUME]);
            if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                mUtil.setPamAlertFrontVolume(VsmServiceInterfaceConstants
                                .Kind.PAM_ALERT_FRONT_VOLUME,
                        (int) data[SystemSettingServiceConstant.PAM_ALERT_FRONT_VOLUME]);
            } else {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                        (int) data[SystemSettingServiceConstant.PAM_ALERT_FRONT_VOLUME]);
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_FRONT_VOLUME, mPropertyValueMap.get(VsmServiceInterfaceConstants
                    .Kind.PAM_ALERT_FRONT_VOLUME));
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME));
        }
        if (data[SystemSettingServiceConstant.PAM_ALERT_REAR_VOLUME] != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.PAM_ALERT_REAR_VOLUME]
                != mSettingData.getPamAlertRearVolume()) {
            mSettingData.setPamAlertRearVolume(data[SystemSettingServiceConstant
                    .PAM_ALERT_REAR_VOLUME]);
            if (screenSize == CommonControlConstants.ScreenSize.TEN_INCH) {
                mUtil.setPamAlertRearVolume(VsmServiceInterfaceConstants.Kind
                                .PAM_ALERT_REAR_VOLUME,
                        (int) data[SystemSettingServiceConstant.PAM_ALERT_REAR_VOLUME]);
            } else {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                        (int) data[SystemSettingServiceConstant.PAM_ALERT_REAR_VOLUME]);
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                            .PAM_ALERT_REAR_VOLUME,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME));
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME));
        }


        if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                != VsmServiceInterfaceConstants.VehicleModel.COMPASS
                && mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                != VsmServiceInterfaceConstants.VehicleModel.D_UV) {
            if (data[SystemSettingServiceConstant.PHONE_REPETITION_INDEX] != SystemSettingServiceConstant
                    .DEFAULT_BYTE_VALUE_FF) {
                int actualValue = mUtil.getActualValue(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                        data[SystemSettingServiceConstant.PHONE_REPETITION_INDEX]);
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                        actualValue);
                notifyStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_PHONE_REPETITION,
                        actualValue);
            }
        }
        if (data[SystemSettingServiceConstant.AUDIO_REPETITION_INDEX] != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.AUDIO_REPETITION_INDEX]
                != mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION)) {
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION,
                    (int) data[SystemSettingServiceConstant.AUDIO_REPETITION_INDEX]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.AUDIO_REPETITION,
                    (int) data[SystemSettingServiceConstant.AUDIO_REPETITION_INDEX]);
        }

        if (data[SystemSettingServiceConstant.PHONE_REPETITION] != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.PHONE_REPETITION]
                != mSettingData.getPhoneRepetition()) {
            mSettingData.setPhoneRepetition(data[SystemSettingServiceConstant
                    .PHONE_REPETITION]);
            mPropertyValueMap.put(SysInterfaceConstant.Kind.PHONE_REPETITION,
                    (int) data[SystemSettingServiceConstant.PHONE_REPETITION]);
            mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                            .PHONE_REPETITION,
                    (int) data[SystemSettingServiceConstant.PHONE_REPETITION]);
            notifyStatus(SysInterfaceConstant.Kind.PHONE_REPETITION,
                    (int) data[SystemSettingServiceConstant.PHONE_REPETITION]);

        }

        if (data[SystemSettingServiceConstant.NAV_REPETITION] != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && (data[SystemSettingServiceConstant.NAV_REPETITION]
                != mSettingData.getNavRepetition() || data[SystemSettingServiceConstant.NAV_REPETITION]
                != mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.NAVIGATION_REPETITION))) {
            mSettingData.setNavRepetition(data[SystemSettingServiceConstant
                    .NAV_REPETITION]);
            mPropertyValueMap.put(SysInterfaceConstant.Kind.NAVIGATION_REPETITION,
                    (int) data[SystemSettingServiceConstant.NAV_REPETITION]);
            mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                            .NAVIGATION_REPETITION,
                    (int) data[SystemSettingServiceConstant.NAV_REPETITION]);
            notifyStatus(SysInterfaceConstant.Kind.DISPLAY_NAV_TURN_BY_TURN,
                    (int) data[SystemSettingServiceConstant.NAV_REPETITION]);

        }

        exitLog();
    }

    /**
     * @param data : Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingCommandWl(byte[] data) {
        entryLog();
        if (data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
                != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.LANGUAGESELECTION]
                != mSettingData.getLanguage()) {
            mIsIpcResponseReceived = true;

            if (mPersonalAccountManager.getUpdateLanguageResponseStatus()) {

                int[] languageIds = PersonalAccountManager.getInstance().getLanguageIds();
                int[] additionalLanguageIds = PersonalAccountManager.getInstance().getmAdditionalLanguageIds();
                int receivedLanguage = data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.LANGUAGESELECTION];

                if (languageIds.length == VsmServiceInterfaceConstants.INITIAL_VALUE
                        || Arrays.stream(languageIds).anyMatch(i -> i == receivedLanguage)
                        || Arrays.stream(additionalLanguageIds).anyMatch(i -> i == receivedLanguage)) {
                    if (mLanguagePopupCancelTimer.isRunning()) {
                        mLanguagePopupCancelTimer.stop();
                        mLanguagePopupDelayTimer.start();
                    }
                    mSettingData.setLanguage(data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex
                            .LANGUAGESELECTION]);
                    int selectedLanguage = mUtil.getVehicleServicePropertyConstantForLanguage(
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.LANGUAGESELECTION]);
                    if (mUtil.isDT25() && mUtil.isProfileSettingsFromCloud(VsmServiceInterfaceConstants
                            .Kind.LANGUAGE) && PersonalAccountConnectedProfileManager.getInstance()
                            .isFromPersonalAccountCloudProfile()) {
                        PersonalAccountConnectedProfileManager.getInstance()
                                .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants
                                        .Kind.LANGUAGE, selectedLanguage);
                    } else {
                        changeLocale(selectedLanguage);
                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                        notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                    }
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                            .LANGUAGE, selectedLanguage);
                } else {
                    if (mLanguagePopupCancelTimer.isRunning()) {
                        mLanguagePopupCancelTimer.stop();
                        mLanguagePopupDelayTimer.start();
                    }
                    byte defaultLanguageId = (byte) mPersonalAccountManager.getDefaultLanguageIds();
                    mSettingData.setLanguage(defaultLanguageId);
                    int selectedLanguage = mUtil.getVehicleServicePropertyConstantForLanguage(
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            defaultLanguageId);
                    changeLocale(selectedLanguage);
                    mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                    mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                            .LANGUAGE, selectedLanguage);
                    notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);

                }

            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_UPDATE_LANGUAGE_RESPONSE_STATUS_FALSE);
            }
        }
        if (data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.HOUR_MODE] != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.HOUR_MODE]
                != mSettingData.getHourMode()) {
            mSettingData.setHourMode(data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.HOUR_MODE]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.CLOCK_AND_DATE,
                    VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24,
                    data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.HOUR_MODE]);
            if (mUtil.isDT25() && mUtil.isProfileSettingsFromCloud(VsmServiceInterfaceConstants
                    .Kind.TIME_FORMAT_12_24) && PersonalAccountConnectedProfileManager.getInstance()
                    .isFromPersonalAccountCloudProfile()) {
                PersonalAccountConnectedProfileManager.getInstance()
                        .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants
                                .Kind.TIME_FORMAT_12_24, mSettingData.getHourMode());
            } else {
                mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, mUtil
                        .getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
                if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24)
                        == SysInterfaceConstant.INITIAL_VALUE) {
                    Settings.System.putString(mContext.getContentResolver(),
                            Settings.System.TIME_12_24, SysInterfaceConstant.TWELVE_HOURS);
                    mIsTimeInTwelveHourFormat = true;
                } else {
                    Settings.System.putString(mContext.getContentResolver(),
                            Settings.System.TIME_12_24,
                            SysInterfaceConstant.TWENTY_FOUR_HOURS);
                    mIsTimeInTwelveHourFormat = false;
                }
                notifyStatus(
                        VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24, mPropertyValueMap.get(
                                VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
            }
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                            .TIME_FORMAT_12_24,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.TIME_FORMAT_12_24));
        }

        if (data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]
                != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex
                .PAM_CHIME_VOLUME_FRONT]
                != mSettingData.getPamAlertFrontVolume()) {
            mSettingData.setPamAlertFrontVolume(data[SystemSettingServiceConstant
                    .PAM_ALERT_FRONT_VOLUME]);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]);
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .PAM_ALERT_FRONT_VOLUME, (int) data[SystemSettingServiceConstant
                    .IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_FRONT_VOLUME,

                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_FRONT]);

        }

        if (data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]
                != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.PAM_ALERT_REAR_VOLUME]
                != mSettingData.getPamAlertRearVolume()) {
            mSettingData.setPamAlertRearVolume(data[SystemSettingServiceConstant
                    .IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]);
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                            .PAM_ALERT_REAR_VOLUME,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.PAM_ALERT_REAR_VOLUME,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PAM_CHIME_VOLUME_REAR]);

        }

        if (data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PHONE_REPETITION]
                != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PHONE_REPETITION]
                != mSettingData.getPhoneRepetition()) {
            mSettingData.setPhoneRepetition(data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex
                    .PHONE_REPETITION]);
            mPropertyValueMap.put(SysInterfaceConstant.Kind.PHONE_REPETITION,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PHONE_REPETITION]);
            mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                            .PHONE_REPETITION,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PHONE_REPETITION]);
            notifyStatus(SysInterfaceConstant.Kind.PHONE_REPETITION,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.PHONE_REPETITION]);

        }

        //56
        if (data.length > IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
                != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]
                != mSettingData.getPamAlertMode()) {

            mSettingData.setPamAlertMode(data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]);
            mUtil.setPamAlertVolume(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    (int) data[IpcManagerConstants.IpcVehicleSettingWlIndex.REAR_BRK_ASST]);
            notifyStatus(
                    VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE,
                    mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind
                            .PAM_ALERT_MODE));
            mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                            .PAM_ALERT_MODE,
                    (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PAM_ALERT_MODE)));
        }

        //88
        if (data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]
                != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex
                .ACTIVE_PARK_MODE]
                != mSettingData.getActiveParkMode()) {
            mSettingData.setActiveParKMode(data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex
                    .ACTIVE_PARK_MODE]);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]);
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_PARK_MODE, (int) data[SystemSettingServiceConstant
                    .IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_MODE,

                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.ACTIVE_PARK_MODE]);

        }

        //89
        if (data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]
                != SystemSettingServiceConstant
                .DEFAULT_BYTE_VALUE_FF && data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex
                .ACTIVE_PARK_PROX_CHIME]
                != mSettingData.getActiveParkModeChime()) {
            mSettingData.setActiveParkModeChime(data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex
                    .ACTIVE_PARK_PROX_CHIME]);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]);
            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                    .ACTIVE_PARK_PROX_CHIME, (int) data[SystemSettingServiceConstant
                    .IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                    (int) data[SystemSettingServiceConstant.IpcVehicleSettingWlIndex.ACTIVE_PARK_PROX_CHIME]);

        }

        exitLog();
    }

    /**
     * @brief Method to notify the status
     * @param data :Received from ipcmanager
     */
    private void setSettingWl23Command(byte[] data) {
        // 27
        if (data.length > IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]
                != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]
                != mSettingData.getFuelSaver()) {
            mSettingData.setFuelSaver(data[IpcManagerConstants
                    .IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]);
            mUtil.getVehicleServicePropertyConstant(
                    VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]);
            mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind
                            .FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    data[IpcManagerConstants.IpcVehicleSettingWL23Index.FUEL_SAVER_DISPLAY]);
            notifyStatus(VsmServiceInterfaceConstants.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER,
                    mUtil.getPropertyValueMap().get(VsmServiceInterfaceConstants.Kind
                            .FUEL_SAVER_DISPLAY_IN_CLUSTER));
        }
    }


    /**
     * @param data : Received from CpuComService
     * @brief Method to notify the status
     */
    public void setSettingCommandGwcI3StatusNotification(byte[] data) {
        entryLog();

        if (data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC]
                != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF
                && data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC]
                != mSettingData.getLanguage()
                && isLanguageValid(data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC])) {

            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SHOW_LANG_CHANGE_RECEIVED,
                    data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC]);
            mIsIpcResponseReceived = true;

            if (mPersonalAccountManager.getUpdateLanguageResponseStatus()) {
                int[] languageIds = PersonalAccountManager.getInstance().getLanguageIds();
                int[] additionalLanguageIds = PersonalAccountManager.getInstance().getmAdditionalLanguageIds();

                int receivedLanguage = data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC];
                int langIdFromPnetToWl = mUtil.getPnetToWlLanguageMapping(receivedLanguage);

                if (languageIds.length == VsmServiceInterfaceConstants.INITIAL_VALUE
                        || Arrays.stream(languageIds).anyMatch(i -> i == langIdFromPnetToWl)
                        || Arrays.stream(additionalLanguageIds).anyMatch(i -> i == langIdFromPnetToWl)) {
                    if (mLanguagePopupCancelTimer.isRunning()) {
                        mLanguagePopupCancelTimer.stop();
                        mLanguagePopupDelayTimer.start();
                    }
                    if (mUtil.isProfileSettingsFromCloud(VsmServiceInterfaceConstants.Kind.LANGUAGE)
                        && mPersonalAccountConnectedProfileManager.isFromPersonalAccountCloudProfile()) {
                        int selectedLanguage = mUtil.getVehicleLanguageConstantValueForConnectedProfile(
                                VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC]);
                        mPersonalAccountConnectedProfileManager
                            .notifySettingValueDatabaseUpdate(VsmServiceInterfaceConstants.Kind
                                .LANGUAGE, selectedLanguage);
                        mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind.LANGUAGE,
                                selectedLanguage);
                    } else {
                        mSettingData.setLanguage(data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC]);
                        int selectedLanguage = mUtil.getVehicleServicePropertyConstantForLanguage(
                                VsmServiceInterfaceConstants.Kind.LANGUAGE,
                                data[SystemSettingServiceConstant.LANGUAGE_POSITION_GWC]);
                        if (changeLocaleDtHdcc(selectedLanguage)) {

                            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);

                            if (!mLanguageTimer.isRunning()) {
                                notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                        "notifyStatus afterMap: " + selectedLanguage);
                            } else {
                                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                        "Timer not notified Language fromMap :-"
                                                + mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.LANGUAGE));
                            }
                            mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                                    .LANGUAGE, selectedLanguage);

                            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANGUAGE_CHANGE,
                                    selectedLanguage);
                        } else {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "if_changeLocaleDTHDCC(selectedLanguage) " + changeLocaleDtHdcc(selectedLanguage));

                        }
                    }
                } else {
                    if (mLanguagePopupCancelTimer.isRunning()) {
                        mLanguagePopupCancelTimer.stop();
                        mLanguagePopupDelayTimer.start();
                    }
                    byte defaultLanguageId = (byte) (new Util()
                            .getDefaultLanguageToPnet(mPersonalAccountManager.getDefaultLanguageIds()));

                    TraceLog.log("Lang_Utils", "Language getDefaultLanguageIds() "
                            + mPersonalAccountManager.getDefaultLanguageIds());
                    TraceLog.log("Lang_Utils", "Language defaultLanguageId() " + defaultLanguageId);

                    mSettingData.setLanguage(defaultLanguageId);
                    int selectedLanguage = mUtil.getVehicleServicePropertyConstantForLanguage(
                            VsmServiceInterfaceConstants.Kind.LANGUAGE,
                            defaultLanguageId);
                    if (changeLocaleDtHdcc(selectedLanguage)) {

                        mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);

                        if (!mLanguageTimer.isRunning()) {
                            notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE, selectedLanguage);
                        } else {
                            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                    "Timer not notified default Language");
                        }
                        mPersonalAccountManager.insertDataIntoDb(VsmServiceInterfaceConstants.Kind
                                .LANGUAGE, selectedLanguage);

                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANGUAGE_CHANGE_DEFAULT,
                                selectedLanguage);
                    }
                }

            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_UPDATE_LANGUAGE_RESPONSE_STATUS_FALSE);
            }
        }
        exitLog();
    }

    /**
     * @param data : Data byte.
     * @brief Method to check invalid language proxi
     *  @return boolean : status
     */
    private boolean isLanguageValid(byte data) {
        Boolean status;
        List<Byte> validLanguageList = new ArrayList<>();

        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.ENGLISH);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.GERMAN);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.FRENCH);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.ITALIAN);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.SPANISH);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.JAPANESE);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.PORTUGUESE);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.DUTCH);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.MANDARRIN_CHINESE);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.RUSSIAN);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.KOREAN);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.ARABIC);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.BRAZILIAN);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.TURKISH);
        validLanguageList.add(CpuComServiceConstants.LanguageGwcI3.POLISH);

        if (validLanguageList.contains(data)) {
            status = true;
        } else {
            status = false;
        }
        return status;
    }

    /**
     *
     * @brief Method to set melcoId
     */

    private String getFccIdValue() {
        entryLog();
        String fccId = "";
        String accessoryId = SystemSettingsFormatter.getInstance().getAccessoryId();
        if (mAccessoryMelcoIdValue.containsKey(accessoryId)) {
            int melcoId = mAccessoryMelcoIdValue.get(accessoryId);
            if (mMelcoFccIdValue.containsKey(melcoId)) {
                fccId = mMelcoFccIdValue.get(melcoId);
            } else {
                fccId = Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.SYS_INFO_FCC_ID_STATUS);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_MELCO_ID,
                        melcoId);
            }
        } else {
            fccId = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.SYS_INFO_FCC_ID_STATUS);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_ACCESSORY_ID,
                    accessoryId);
        }
        return fccId;
    }

    /**
     * @brief Mthod to set language change in locale from personal account.
     */
    public void changeLocalFromPa() {
        int selectedLanguage = mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.LANGUAGE);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "changeLocalFromPA  selectedLanguage :" + selectedLanguage);
        changeLocale(selectedLanguage);
    }

    /**
     * @param languageId : Language Id.
     * @brief Method to set language changes in locale
     *  @return boolean : updateLocaleStatus
     */
    private boolean changeLocale(int languageId) {
        entryLog();
        boolean localeDefault = false;
        boolean updateLocaleStatus = false;
        int mLanguageSet = PersonalAccountManager.getInstance().getCurrentLanguageSet();
        notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE_SET, mLanguageSet);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "changeLocale_Languagset" + mLanguageSet + "languageId" + languageId);
        Log.d("PA_APP", "changeLocale : " + mLanguageSet + " languageId : " + languageId);
        if (mLanguageSet != VsmServiceInterfaceConstants.INITIAL_VALUE) {
            mPersonalAccountManager.setLanguageSetStatus(false);
            Locale locale = VsmServiceConstants.LanguageLocale.ENGLISH.getLocale();
            switch (languageId) {
                case VsmServiceInterfaceConstants.LanguageId.ITALIAN:
                    locale = VsmServiceConstants.LanguageLocale.ITALIAN.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.ENGLISH:
                    locale = VsmServiceConstants.LanguageLocale.ENGLISH.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.ESPANOL:
                    if (mLanguageSet == VsmServiceInterfaceConstants.FIRST_INDEX) {
                        locale = VsmServiceConstants.LanguageLocale.SPANISH.getLocale();
                    } else if (mLanguageSet == VsmServiceInterfaceConstants.SECOND_INDEX) {
                        locale = VsmServiceConstants.LanguageLocale.ESPANOL.getLocale();
                    } else {
                        Log.d("SystemSettings", "Language Id Index: " + mLanguageSet);
                    }
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "ESPANOL_Locale : " + locale);
                    break;
                case VsmServiceInterfaceConstants.LanguageId.FRANCAIS:
                    if (mLanguageSet == VsmServiceInterfaceConstants.FIRST_INDEX) {
                        locale = VsmServiceConstants.LanguageLocale.FRENCH.getLocale();
                    } else if (mLanguageSet == VsmServiceInterfaceConstants.SECOND_INDEX) {
                        locale = VsmServiceConstants.LanguageLocale.FRANCAIS.getLocale();
                    } else {
                        Log.d("SystemSettings", "Language Id Index: " + mLanguageSet);
                    }
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "FRANCAIS_Locale : " + locale);
                    break;
                case VsmServiceInterfaceConstants.LanguageId.PORTUGUES:
                    locale = VsmServiceConstants.LanguageLocale.PORTUGUES.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.POLISH:
                    locale = VsmServiceConstants.LanguageLocale.POLISH.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.DUTCH:
                    locale = VsmServiceConstants.LanguageLocale.DUTCH.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.DEUTSCH:
                    locale = VsmServiceConstants.LanguageLocale.DEUTSCH.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.BRAZILIAN:
                    locale = VsmServiceConstants.LanguageLocale.BRAZILIAN.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.TURKISH:
                    locale = VsmServiceConstants.LanguageLocale.TURKISH.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.MEXICAN:
                    locale = VsmServiceConstants.LanguageLocale.MEXICAN.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.ENGLISH_US:
                    locale = VsmServiceConstants.LanguageLocale.ENGLISH_US.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.CANADIAN:
                    locale = VsmServiceConstants.LanguageLocale.CANADIAN.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.RUSSIAN:
                    locale = VsmServiceConstants.LanguageLocale.RUSSIAN.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.CHINESE:
                    locale = VsmServiceConstants.LanguageLocale.CHINESE.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.JAPANESE:
                    locale = VsmServiceConstants.LanguageLocale.JAPANESE.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.KOREAN:
                    locale = VsmServiceConstants.LanguageLocale.KOREAN.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.ARABIC:
                    locale = VsmServiceConstants.LanguageLocale.ARABIC.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.CZECH:
                    locale = VsmServiceConstants.LanguageLocale.CZECH.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.SLOVAK:
                    locale = VsmServiceConstants.LanguageLocale.SLOVAK.getLocale();
                    break;
                case VsmServiceInterfaceConstants.LanguageId.HUNGARIAN:
                    locale = VsmServiceConstants.LanguageLocale.HUNGARIAN.getLocale();
                    break;
                default:
                    TraceLog.log("changeLocale INVALID");
                    localeDefault = true;
                    break;
            }
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANGUAGE_LOCALE_CHANGE,
                    languageId);
            try {
                if (!localeDefault) {
                    TraceLog.log("updateLocale" + locale);
                    LocalePicker.updateLocale(locale);
                    updateLocaleStatus = true;
                } else {
                    TraceLog.log("Language Setting :" + localeDefault);
                    updateLocaleStatus = false;
                }
            } catch (SecurityException ex) {
                TraceLog.log("LanguageSettingFailedEX:" + ex);
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_LANGUAGE_SETTING_FAILED, ex.toString());
            }
        } else {
            mPersonalAccountManager.setLanguageSetStatus(true);
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Language set recieved as INVALID");
        }
        exitLog();
        return updateLocaleStatus;
    }

    /**
     * @param languageId : Language Id.
     * @brief Method to set language changes in locale in DT/HDCC Car model
     * @return boolean : updateLocaleStatus
     */
    public boolean changeLocaleDtHdcc(int languageId) {
        entryLog();
        Locale locale = new Locale("en");
        boolean localeDefault = false;
        boolean updateLocaleStatus = false;
        int mLanguageSet = PersonalAccountManager.getInstance().getCurrentLanguageSet();

        notifyStatus(VsmServiceInterfaceConstants.Kind.LANGUAGE_SET, mLanguageSet);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "changeLocaleDTHDCC_Languagset " + mLanguageSet + " languageId " + languageId);
        switch (languageId) {
            case VsmServiceInterfaceConstants.LanguageId.ENGLISH_US:
                locale = VsmServiceConstants.LanguageLocale.ENGLISH_US.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.FRANCAIS:
                if (mLanguageSet == VsmServiceInterfaceConstants.FIRST_INDEX) {
                    locale = VsmServiceConstants.LanguageLocale.FRENCH.getLocale();
                } else {
                    locale = VsmServiceConstants.LanguageLocale.FRANCAIS.getLocale();
                }
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "FRANCAIS_Locale" + locale);
                break;
            case VsmServiceInterfaceConstants.LanguageId.ITALIAN:
                locale = VsmServiceConstants.LanguageLocale.ITALIAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.ESPANOL:
                if (mLanguageSet == VsmServiceInterfaceConstants.FIRST_INDEX) {
                    locale = VsmServiceConstants.LanguageLocale.SPANISH.getLocale();
                } else {
                    locale = VsmServiceConstants.LanguageLocale.ESPANOL.getLocale();
                }
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "ESPANOL_Locale" + locale);
                break;
            case VsmServiceInterfaceConstants.LanguageId.JAPANESE:
                locale = VsmServiceConstants.LanguageLocale.JAPANESE.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.PORTUGUES:
                locale = VsmServiceConstants.LanguageLocale.PORTUGUES.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.DUTCH:
                locale = VsmServiceConstants.LanguageLocale.DUTCH.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.DEUTSCH:
                locale = VsmServiceConstants.LanguageLocale.DEUTSCH.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.CHINESE:
                locale = VsmServiceConstants.LanguageLocale.CHINESE.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.RUSSIAN:
                locale = VsmServiceConstants.LanguageLocale.RUSSIAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.KOREAN:
                locale = VsmServiceConstants.LanguageLocale.KOREAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.ARABIC:
                locale = VsmServiceConstants.LanguageLocale.ARABIC.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.BRAZILIAN:
                locale = VsmServiceConstants.LanguageLocale.BRAZILIAN.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.TURKISH:
                locale = VsmServiceConstants.LanguageLocale.TURKISH.getLocale();
                break;
            case VsmServiceInterfaceConstants.LanguageId.POLISH:
                locale = VsmServiceConstants.LanguageLocale.POLISH.getLocale();
                break;
            default:
                TraceLog.log("changeLocale INVALID");
                localeDefault = true;
                break;
        }

        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_LANGUAGE_LOCALE_CHANGE,
                languageId);
        try {
            if (!localeDefault) {
                TraceLog.log("updateLocale" + locale);
                LocalePicker.updateLocale(locale);
                updateLocaleStatus = true;
            } else {
                TraceLog.log("Language Setting :" + localeDefault);
                updateLocaleStatus = false;
            }
        } catch (SecurityException ex) {
            TraceLog.log("LanguageSettingFailedEX:" + ex);
            mLoggerInstance.warn(SystemSettingServiceLogId
                    .SYS_LANGUAGE_SETTING_FAILED, ex.toString());
        }
        exitLog();

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "updateLocaleStatus return" + locale);
        return updateLocaleStatus;
    }

    /**
     * @param propertyValue : Selected theme Id.
     * @brief This method update the Theme id once the theme is changed`
     */
    public void updateThemeId(int propertyValue) {
        entryLog();
        mPersonalAccountManager.insertDataIntoDb(SysInterfaceConstant.Kind.DISPLAY_SET_THEME,
                propertyValue);
        mPropertyValueMap.put(SysInterfaceConstant.Kind.DISPLAY_SET_THEME, propertyValue);
        notifyStatus(VsmServiceInterfaceConstants.Kind.DISPLAY_SET_THEME, propertyValue);
        exitLog();

    }

    /**
     * @param intent : intent instance
     * @brief method to hide broadcast event
     */
    public void handleBroadcastEvent(Intent intent) {
        TraceLog.entryLog();

        String action = intent.getAction();

        if (action != null) {
            int buttonId;
            String buttonType = intent.getStringExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY);
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "checkForClearPersonalAccountData buttonType : " + buttonType);
            switch (buttonType) {
                case SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE:
                    buttonId = SystemSettingServiceConstant.PopupButtonId.BUTTON_CLOSE;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_POPUP_HANDLE_EVENT_CLOSE, buttonId);
                    TraceLog.log("Close button clicked", "" + buttonId);
                    break;
                case SystemSettingServiceConstant.PopupAction.BUTTON_OK:
                    buttonId = SystemSettingServiceConstant.PopupButtonId.BUTTON_OK;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_POPUP_HANDLE_EVENT_OK, buttonId);
                    TraceLog.log("ok button clicked", "" + buttonId);

                    break;
                case SystemSettingServiceConstant.PopupAction.BUTTON_CANCEL:
                    buttonId = SystemSettingServiceConstant.PopupButtonId.BUTTON_CANCEL;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_POPUP_HANDLE_EVENT_CANCEL, buttonId);
                    TraceLog.log("no button clicked", "" + buttonId);

                    break;
                case SystemSettingServiceConstant.PopupAction.BUTTON_ACCEPT:
                    buttonId = SystemSettingServiceConstant.PopupButtonId.BUTTON_ACCEPT;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_POPUP_HANDLE_EVENT_ACCEPT, buttonId);
                    TraceLog.log("yes button clicked", "" + buttonId);
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "checkForClearPersonalAccountData buttonId :" + buttonId + "mResetKind : " + mResetKind);

                    switch (mResetKind) {
                        case VsmServiceInterfaceConstants.Kind.RESET_WIFI_PASSWORD_PROJECTION:
                            checkForResetWifiPasswordProjection();
                            break;
                        case VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION:
                            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                                    " checkForClearPersonalAccountData called 8699");
                            checkForClearPersonalAccountData(SystemSettingServiceConstant
                                    .ClearPersonalDataType.HMI_USER_ACTION);
                            break;
                        case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION:
                            checkForRestoreSettingsToDefault();
                            break;
                        case VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION:
                            mTelematicKind = VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION;
                            notifyStatus(mResetKind, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                            setStatus(VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_REQ,
                                    SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                            break;
                        case VsmServiceInterfaceConstants.Kind.RESET_APP_DRAWER_TO_DEFAULT_ORDER:
                            notifyStatus(mResetKind, SystemSettingServiceConstant.INITIAL_VALUE_ONE);
                            checkForResetAppDrawer();
                            break;
                        case VsmServiceInterfaceConstants.Kind.RESET_FACTORY_RESET:
                            checkForFactoryReset();
                            break;
                        default:
                            mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESET_ERROR);
                            TraceLog.log("reset error");

                            break;
                    }

                    if (mResetKind != VsmServiceInterfaceConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT_USER_ACTION
                            && mResetKind != VsmServiceInterfaceConstants.Kind.RESET_CLEAR_PERSONAL_DATA_USER_ACTION) {
                        mResetKind = SystemSettingServiceConstant.INVALID_INT_VALUE;
                    }
                    break;
                case SystemSettingServiceConstant.PopupAction.BUTTON_BACK:
                    buttonId = SystemSettingServiceConstant.PopupButtonId.BUTTON_BACK;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_POPUP_HANDLE_EVENT_BUTTON_BACK, buttonId);
                    TraceLog.log("back button clicked", "" + buttonId);

                    break;
                case SystemSettingServiceConstant.PopupAction.BUTTON_NEXT:
                    buttonId = SystemSettingServiceConstant.PopupButtonId.BUTTON_NEXT;
                    mLoggerInstance.info(SystemSettingServiceLogId
                            .SYSTEM_SETTING_SERVICE_POPUP_HANDLE_EVENT_BUTTON_NEXT, buttonId);
                    TraceLog.log("next button clicked", "" + buttonId);

                    if (mResetKind == VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION) {
                        mPopupFeatureId = VsmServiceInterfaceConstants.Kind.RESET_RESTORE_APPS_USER_ACTION;
                        checkForRestoreApps();
                    }

                    break;
                default:
                    mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ERROR);
                    TraceLog.log("some errors in switch cases");

                    break;
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check for reset Restore Settings To Default.
     */
    private void checkForRestoreSettingsToDefault() {
        entryLog();
        PersonalAccountSettingsManager.getInstance().restoreToDefaultSettings();
        exitLog();
    }

    /**
     * @param clearPersonalDataType : integer type
     * @brief Method to check for reset Personal Account Data.
     */
    private void checkForClearPersonalAccountData(int clearPersonalDataType) {
        entryLog();
        PersonalAccountSettingsManager.getInstance().clearPersonalAccountData(clearPersonalDataType);
        forceStopBackgroundPackages();
        exitLog();
    }

    private void forceStopBackgroundPackages() {
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                " forceStopBackgroundPackages entry");
        ActivityManager am = (ActivityManager) mContext.getSystemService(Service.ACTIVITY_SERVICE);
        IActivityManager iActivityManager = ActivityManager.getService();
        try {
            List<ActivityManager.StackInfo> allStackInfo = iActivityManager.getAllStackInfos();
            if (allStackInfo != null) {
                if (allStackInfo.get(0).topActivity != null) {
                    String topActivityPackage = allStackInfo.get(0).topActivity.getPackageName();
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                            " topActivity package :" + topActivityPackage);
                    if (!topActivityPackage.contains(mForceStopPackages)) {
                        am.forceStopPackage(mForceStopPackages);
                        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                                 "Force Stopped Package :" + mForceStopPackages);
                    }
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                            " allStackInfo.get(0).topActivity null");
                }
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                        " allstackInfo list null or empty");
            }
        } catch (RemoteException exception) {
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_CLEAR_DATA,
                    "exception " + exception.getMessage());
        }
    }


    /**
     * @brief Method to check for reset Wifi Password Projection.
     */
    private void checkForResetWifiPasswordProjection() {
        entryLog();
        CmsManager.getInstance().resetWifiPasswordForProjection(mCmsCallbak);
        exitLog();
    }

    /**
     * @brief Method to check for reset Restore Apps.
     */
    private void checkForRestoreApps() {
        entryLog();
        int popupId = SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS_CONFIRMATION;
        String popUpTitle = "";
        String popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.RESTORE_APPS_CONFIRMATION_CONTENT);
        showPopup(popupId, popUpTitle, popUpContent,
                SystemSettingServiceConstant.PopupType.THREE_BUTTON_POPUP,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESTORE_APPS);
        exitLog();
    }


    /**
     * @brief Method to check for reset Restore Apps acknowledgement.
     */
    private void checkForRestoreAppsStatus() {
        entryLog();
        int popupId = SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS_STATUS;
        String popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.RESTORE_APPS_TITLE);
        String popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.RESTORE_APPS_STATUS_ACK);
        showPopup(popupId, popUpTitle, popUpContent,
                SystemSettingServiceConstant.PopupType.BASIC_POPUP_WITH_PROGRESS,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                SystemSettingServiceConstant.POPUP_TIMEOUT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESTORE_APPS_ACK);
        exitLog();
    }


    /**
     * @brief Method to check for reset Restore Apps is successful.
     */
    private void restoreAppsSuccess() {
        entryLog();
        int popupId = SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS_SUCCESS;
        String popUpTitle = "";
        String popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.RESTORE_APPS_SUCCESS_CONTENT);
        showPopup(popupId, popUpTitle, popUpContent,
                SystemSettingServiceConstant.PopupType.BASIC_POPUP_WITH_CLOSE,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_3, SystemSettingServiceConstant.POPUP_TIMEOUT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESTORE_APPS_SUCCESS,
                "Restore Apps Successful");
        exitLog();
    }

    /**
     * @brief Method to check for reset Restore Apps is failed.
     */
    private void restoreAppsFailed() {
        entryLog();
        int popupId = SystemSettingServiceConstant.PopUpId.RESET_RESTORE_APPS_FAILED;
        String popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.RESTORE_APPS_FAILED_TITLE);
        String popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.RESTORE_APPS_FAILED_CONTENT);
        showPopup(popupId, popUpTitle, popUpContent,
                SystemSettingServiceConstant.PopupType.BASIC_POPUP_WITH_CLOSE,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        mLoggerInstance.warn(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESET_ERROR,
                "Restore Apps Failed");
        exitLog();
    }

    /**
     * @brief Method to check for restore Reset App Drawer.
     */
    private void checkForResetAppDrawer() {
        entryLog();
        TraceLog.log(Log.INFO, "SysemSettingManager:",
                "checkForResetAppDrawer()");
        final Uri contentUri = Uri.parse(PersonalAccountSettingConstants.URI_PA);
        ContentValues contentValues = new ContentValues();
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_KEY,
                SystemSettingServiceConstant.APP_DRAWER_FAVOURITE_APPS_KEY);
        contentValues.put(PersonalAccountListenerConstants.COLUMN_DATA_VALUE,
                String.valueOf(SystemSettingServiceConstant.INVALID_INT_VALUE));

        mLoggerInstance.info(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_SETTING_VALUE,
                contentValues.toString());

        if (mContext != null) {
            int retValue = mContext.getContentResolver().update(contentUri, contentValues,
                    null, null);

            mLoggerInstance.info(SystemSettingServiceLogId.SYS_PERSONAL_ACCOUNT_UPDATE_STATUS, retValue);
        }


        int popupId = SystemSettingServiceConstant.PopUpId.RESET_APP_DRAWER_SUCCESS;
        String popUpTitle = "";
        String popUpContent = "";
        if (mContext != null) {

            popUpContent = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.RESET_APP_DRAWER_SUCCESS_CONTENT);
        }
        showPopup(popupId, popUpTitle, popUpContent,
                SystemSettingServiceConstant.PopupType.BANNER_TYPE_POPUP,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT,
                SystemSettingServiceConstant.INITIAL_VALUE);

        playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_3);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_RESET_APP_DRAWER);
        exitLog();
    }

    /**
     * @brief Method to check for reset Factory Reset.
     */
    private void checkForFactoryReset() {
        entryLog();
        Intent intent = new Intent(ACTION_FACTORY_RESET);
        intent.setPackage("android");
        intent.addFlags(Intent.FLAG_RECEIVER_FOREGROUND);
        intent.putExtra(EXTRA_REASON, "MasterClearConfirm");
        mContext.sendBroadcast(intent);
        exitLog();
    }

    /**
     * @brief Method to check for status of FCC ID.
     */
    private void fccIdStatus() {
        entryLog();
        String fccId = getFccIdValue();

        int popupId = SystemSettingServiceConstant.PopUpId.SYSTEM_INFO_FCC_ID;
        String popUpTitle = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.SYS_INFO_FCC_ID) + SystemSettingServiceConstant.COLON + fccId;
        String content = Utils.getStringResource(mContext,
                SystemSettingServiceConstant.PopupConstant.SYS_INFO_FCC_LABEL_SUB)
                + SystemSettingServiceConstant.NEWLINE
                + Utils.getStringResource(mContext,
                SystemSettingServiceConstant.PopupConstant.SYS_INFO_FCC_LABEL_SUB_1)
                + SystemSettingServiceConstant.NEWLINE
                + Utils.getStringResource(mContext,
                SystemSettingServiceConstant.PopupConstant.SYS_INFO_FCC_LABEL_SUB_2);

        showPopup(popupId, popUpTitle, content,
                SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP_WITH_IMAGE,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT,
                SystemSettingServiceConstant.INITIAL_VALUE);
        exitLog();
    }

    /**
     * @brief Method used to open Developer Options.
     */
    private void openDevOptions() {
        Intent intent = new Intent(android.provider.Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS);
        intent.putExtra("settings:set_show", true);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        mContext.startActivity(intent);

    }

    /**
     * @brief Method for enabling 'developer options' component
     */
    private void enableDevOption(boolean enableStatus) {
        TraceLog.entryLog();
        ComponentName targetName = ComponentName.unflattenFromString(mContext
                .getString(R.string.config_dev_options_module));
        //setDeveloperOptionsEnabledState(mContext, targetName, true);
        PackageManager pm = mContext.getPackageManager();
        int state = pm.getComponentEnabledSetting(targetName);
        boolean isEnabled = state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED;
        if (isEnabled != enableStatus || state == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT) {
            Log.d("state", ":" + PackageManager.COMPONENT_ENABLED_STATE_DEFAULT);
            Log.d("enabled", "enabled:" + enableStatus);
            pm.setComponentEnabledSetting(targetName, enableStatus
                            ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                            : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method used to open Encrypt Device option.
     */
    private void openEncryptDevice() {
        Intent intent = new Intent(DevicePolicyManager.ACTION_START_ENCRYPTION);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        mContext.startActivity(intent);

    }

    /**
     * @brief Method to set SAM status on start & restart.
     */
    public void setDevOptionOnStart() {
        entryLog();
        SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
        int devOptionStatus = pref.getInt("DEV_OPTN_STATUS", 0);
        int usbDebugStatus = pref.getInt("USB_DEBUG_STATUS", 0);
        mLoggerInstance.info(SystemSettingServiceLogId.DEV_OPTIONS_ON_START_STATUS,
                "devOptionStatusOnStart " + devOptionStatus);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_APP_START_ADB_ENABLE_STATUS,
                "usbDebugStatusOnStart " + usbDebugStatus);
        int samStatus = getStatus(SysInterfaceConstant.Kind.SAM_STATUS);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_SAM_STATUS_ON_START,
                "usbDebugStatusOnStart " + samStatus);

        final Handler handler = new Handler(Looper.getMainLooper());
        handler.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!mOnAppStopReceived) {
                    if (samStatus == SystemSettingServiceConstant.INITIAL_VALUE_ONE && devOptionStatus
                            == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                        Settings.Global.putInt(mContext.getContentResolver(),
                                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, devOptionStatus);
                        mPropertyValueMap.put(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY, devOptionStatus);
                        enableDevOption(true);
                    } else {
                        Settings.Global.putInt(mContext.getContentResolver(),
                                Settings.Global.DEVELOPMENT_SETTINGS_ENABLED,
                                SystemSettingServiceConstant.INITIAL_VALUE);
                        mPropertyValueMap.put(SysInterfaceConstant.Kind.DEV_OPTION_AVAILABILITY,
                                SystemSettingServiceConstant.INITIAL_VALUE);
                    }

                    if ((android.os.Build.TYPE.equals("user"))) {
                        mLoggerInstance.info(SystemSettingServiceLogId.OS_BUILD_TYPE_USER);
                        if (samStatus == SystemSettingServiceConstant.INITIAL_VALUE_ONE && usbDebugStatus
                                == SystemSettingServiceConstant.INITIAL_VALUE_ONE) {
                            Settings.Global.putInt(mContext.getContentResolver(),
                                    Settings.Global.ADB_ENABLED, devOptionStatus);
                            enableDevOption(true);
                        } else {
                            Settings.Global.putInt(mContext.getContentResolver(),
                                    Settings.Global.ADB_ENABLED, SystemSettingServiceConstant.INITIAL_VALUE);
                        }
                    }
                }
            }
        }, 4000);

        exitLog();
    }

    /**
     * @brief Method used to open Installed apps.
     */
    private void openInstalledApps() {
        entryLog();
        Intent intent = new Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (mContext != null) {
            mContext.startActivity(intent);
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "openinstalLedApps Context null ");
        }
        exitLog();
    }

    /**
     * @brief Method used to open import credentials.
     */
    private void openImportCredentials() {
        entryLog();
        Intent credentialIntent = new Intent(SystemSettingServiceConstant.CREDENTIAL_ACTION);
        credentialIntent.setClassName(SystemSettingServiceConstant.CREDENTIAL_PACKAGE_NAME,
                SystemSettingServiceConstant.CREDENTIAL_CLASS_NAME);
        mContext.startActivity(credentialIntent);
        exitLog();
    }

    /**
     * @brief Method to show Abnormal DisplayTemp Popup based on the status from ISM.
     */
    private void handleAbnormalTemperaturePopup() {
        entryLog();

        if (mAbnormalDisplayTempTimer.isRunning()) {
            final Handler handler = new Handler(Looper.getMainLooper());
            handler.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (mDisplayTempPopupStatus == EDisplayTempPopupStatus.SHOW && mIsFullHmiDisplayed) {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "EDisplayTempPopupStatus.SHOW");
                        showPopup(SystemSettingServiceConstant.PopUpId.ABNORMAL_TEMP_STATUS,
                                SystemSettingServiceConstant.BLANK_STRING, Utils.getStringResource(
                                        mContext, SystemSettingServiceConstant.PopupConstant.ABNORMAL_TEMP_CONTENT),
                                SystemSettingServiceConstant.PopupType.NO_BUTTON_POPUP_FULL_SCREEN,
                                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant
                                        .ABNORMAL_TEMP_POPUP_TIMEOUT, SystemSettingServiceConstant.INITIAL_VALUE);

                    } else if (mDisplayTempPopupStatus == EDisplayTempPopupStatus.HIDE) {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "EDisplayTempPopupStatus.HIDE");
                        mPopupControlManager.dismissAbnormalTempPopup();
                        mAbnormalDisplayTempTimer.stop();
                    } else {
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "mDisplayTempPopupStatus : not expected");
                    }
                }
            }, 500);
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "handleAbnormalTemperaturePopup timer not running"
                            + mAbnormalDisplayTempTimer.isRunning());
        }

        exitLog();
    }

    /**
     * @brief Method to check Ignition Status.
     * @param currentValue : working condition value.
     * @return boolean : status.
     */
    private boolean checkIgnitionRunning(int currentValue) {
        boolean ignitionStatus = false;
        switch (currentValue) {
            case OperationModeStatus.IGNITION_ON:
            case OperationModeStatus.IGNITION_PRE_START:
            case OperationModeStatus.IGNITION_START:
            case OperationModeStatus.IGNITION_CRANKING:
            case OperationModeStatus.IGNITION_ON_ENG_ON:
                ignitionStatus = true;
                mIgnitionOn = true;
                break;
            default:
                mCalculateSecureTimeHappened = false;
                mRtcRequestSent = false;
                mIgnitionOn = false;
                ignitionStatus = false;
                break;
        }
        return ignitionStatus;
    }

    /**
     * @brief Method to check Ignition Status.
     * @param currentValue : working condition value.
     * @return boolean : status.
     */
    private boolean checkIgnitionRunningBev(int currentValue) {
        boolean ignitionStatus = false;
        if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.BEV
                || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
            switch (currentValue) {
                case OperationModeStatus.IGNITION_ON:
                case OperationModeStatus.IGNITION_START:
                case OperationModeStatus.IGNITION_ON_ENG_ON:
                    ignitionStatus = true;
                    mIgnitionOn = true;
                    break;
                default:
                    mCalculateSecureTimeHappened = false;
                    mRtcRequestSent = false;
                    mIgnitionOn = false;
                    ignitionStatus = false;
                    break;
            }
        } else {
            switch (currentValue) {
                case OperationModeStatus.IGNITION_ON:
                case OperationModeStatus.IGNITION_PRE_START:
                case OperationModeStatus.IGNITION_START:
                case OperationModeStatus.IGNITION_CRANKING:
                case OperationModeStatus.IGNITION_ON_ENG_ON:
                    ignitionStatus = true;
                    mIgnitionOn = true;
                    break;
                default:
                    mCalculateSecureTimeHappened = false;
                    mRtcRequestSent = false;
                    mIgnitionOn = false;
                    ignitionStatus = false;
                    break;
            }
        }
        return ignitionStatus;
    }

    /**
     * @brief Method to check Ignition Status.
     * @param currentValue : working condition value.
     * @return boolean : status.
     */
    private boolean checkIgnitionRunningForWl(int currentValue) {
        boolean ignitionStatus = false;
        switch (currentValue) {
            case OperationModeStatus.IGNITION_ON:
            case OperationModeStatus.IGNITION_PRE_START:
            case OperationModeStatus.IGNITION_START:
            case OperationModeStatus.IGNITION_CRANKING:
            case OperationModeStatus.IGNITION_ON_ENG_ON:
                ignitionStatus = true;
                mIgnitionOn = true;
                break;
            case OperationModeStatus.IGNITION_OFF:
                ignitionStatus = true;
                mIgnitionOn = false;
                break;
            default:
                mCalculateSecureTimeHappened = false;
                mRtcRequestSent = false;
                mIgnitionOn = false;
                ignitionStatus = false;
                break;
        }
        return ignitionStatus;
    }

    /**
     * @brief Method to check Ignition Status for PNet.
     * @param currentValue : working condition value.
     * @return boolean : status.
     */
    private boolean checkIgnitionRunningForPNet(int currentValue) {
        boolean ignitionStatus = false;
        switch (currentValue) {
            //Other IgnSts N.A for PNet
            case OperationModeStatus.IGNITION_ON:
                ignitionStatus = true;
                mIgnitionOn = true;
                break;
            case OperationModeStatus.IGNITION_OFF:
                ignitionStatus = true;
                mIgnitionOn = false;
                break;
            default:
                mCalculateSecureTimeHappened = false;
                mRtcRequestSent = false;
                mIgnitionOn = false;
                ignitionStatus = false;
                break;
        }
        return ignitionStatus;
    }

    /**
     * @brief Method to get Settings list based on SettingId from Setting Data Source.
     * @param settingId : setting id to fetch settingList.
     * @return list : settings list.
     */
    public List<SettingsListItem> getSettingsList(int settingId) {
        return SystemSettingsFormatter.getInstance().getAvailableSettings(settingId);
    }

    /**
     * @brief Method to check the Operation Mode
     * @param data : Data byte array of BHBCM1.
     */
    private void checkWorkingStatus(byte[] data) {
        entryLog();
        int operationModeStatus = data[SystemSettingServiceConstant.OPERATION_MODE_STATUS_POSITION];
        int currentOperationModeStatus = mWorkingModeStatus;

        if (operationModeStatus == OperationModeStatus.IGNITION_OFF || operationModeStatus
                == OperationModeStatus.IGNITION_ACC || operationModeStatus == OperationModeStatus
                .IGNITION_PRE_ACC || operationModeStatus == OperationModeStatus.IGNITION_PRE_OFF) {
            mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
        } else if (operationModeStatus == OperationModeStatus.IGNITION_ON || operationModeStatus
                == OperationModeStatus.IGNITION_PRE_START || operationModeStatus
                == OperationModeStatus.IGNITION_START || operationModeStatus == OperationModeStatus
                .IGNITION_CRANKING || operationModeStatus == OperationModeStatus.IGNITION_ON_ENG_ON) {
            mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "OPERATION MODE, VALUE : " + operationModeStatus);
        }
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_PREV_WORKING_CONDITION, currentOperationModeStatus);
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_UPDATED_WORKING_CONDITION, mWorkingModeStatus);
        if (checkIgnitionRunning(operationModeStatus)) {
            if (((!mCalculateSecureTimeHappened) || (!mRtcRequestSent)) && (!isOnAppStopReceived())) {
                mCalculateSecureTimeHappened = true;
                //send command to get IPC time
                mVehicleCpuComManager.sendCommand(new IpcTimeRequest());
                handleGpsEnabled(false);
                calculateSecureTime();
            } else {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG, "calculate secure time already happened.");
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_IGN_STATUS_FAILED);
        }

        if (currentOperationModeStatus != mWorkingModeStatus) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION,
                    mWorkingModeStatus);
        }

        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode
     * @param data : Data byte array of BHBCM1.
     */
    private void checkWorkingStatusForWl(byte[] data) {
        entryLog();
        int currentOperationModeStatus = mWorkingModeStatus;
        int cmdIgnition = data[SystemSettingServiceConstant.CMD_IGNITION_STATUS_POSITION];
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "SSS checkWorkingStatusForWl 8588 : " + cmdIgnition);
        if (cmdIgnition == SystemSettingServiceConstant.CmdIgnSts.RUN) {
            mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
            mIgnitionOn = true;
        } else if (cmdIgnition != SystemSettingServiceConstant.CmdIgnSts.SNA) {
            mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
            mIgnitionOn = false;
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_OPERATION_MODE_SNA);
        }
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_PREV_WORKING_CONDITION, currentOperationModeStatus);
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_UPDATED_WORKING_CONDITION, mWorkingModeStatus);
        if (currentOperationModeStatus != mWorkingModeStatus) {
            notifyStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION,
                    mWorkingModeStatus);
        }
        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode
     * @param data : Data byte array of BHBCM1.
     */
    public void checkWorkingStatusIpc(byte[] data) {
        entryLog();
        int operationModeStatus = data[SystemSettingServiceConstant.IGNITION_STATUS_POSITION];
        mLoggerInstance.warn(SystemSettingServiceLogId.SS_MANAGER_WORKING_STATUS_FOR_IPC,
                operationModeStatus);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "operationModeStatus" + operationModeStatus);
        int currentOperationModeStatus = mWorkingStatusIpc;
        if (operationModeStatus == OperationModeStatus.IGNITION_ON
                || operationModeStatus == OperationModeStatus.IGNITION_ON_ENG_ON) {
            mWorkingStatusIpc = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
        } else {
            mWorkingStatusIpc = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "VALUE : " + operationModeStatus
                            + "currentOperationModeStatus" + currentOperationModeStatus);
        }
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "mWorkingStatusIpc" + mWorkingStatusIpc);
        mIpcInterfaceManager.setWorkingStatusForIpc(mWorkingStatusIpc);
        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode
     * @param data : Data byte array of CBC_I4.
     */
    private void checkWorkingStatusForPNet(byte[] data) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "checkWorkingStatusForPNet : " + Arrays.toString(data));
        int currentOperationModeStatus = mWorkingModeStatus;
        int cmdIgnition = data[SystemSettingServiceConstant.CMD_IGNITION_STATUS_POSITION];
        if (cmdIgnition == SystemSettingServiceConstant.CmdIgnSts.RUN) {
            mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
        } else if (cmdIgnition != SystemSettingServiceConstant.CmdIgnSts.SNA) {
            mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_OPERATION_MODE_SNA);
        }
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_PREV_WORKING_CONDITION, currentOperationModeStatus);
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_UPDATED_WORKING_CONDITION, mWorkingModeStatus);
        if (currentOperationModeStatus != mWorkingModeStatus) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "checkWorkingStatusForPNet currentOperationModeStatus != mWorkingModeStatus");
            notifyStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION,
                    mWorkingModeStatus);
        }
        if (data.length > SystemSettingServiceConstant.INITIAL_VALUE_ONE
                && data[SystemSettingServiceConstant.INITIAL_VALUE_ONE]
                != SystemSettingServiceConstant.DEFAULT_BYTE_VALUE_FF) {
            int teenKeyPrsnt = (int) data[SystemSettingServiceConstant.INITIAL_VALUE_ONE];
            notifyStatus(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE, teenKeyPrsnt);
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.KEY_SENSE_TEEN_KEY_PRESENCE, teenKeyPrsnt);
        } else {
            TraceLog.log(Log.INFO, "SSS_Key_sense", "Teen Key signal length less than 2");
        }


        exitLog();
    }

    /**
     * @brief Method to check Date and Time notification required for PNet.
     * @param data : Data byte array of BHBCM1.
     */
    private void pnetDateTimeNotification(byte[] data) {
        entryLog();
        int operationModeStatus = data[SystemSettingServiceConstant.IGNITION_STATUS_POSITION];
        int systemState = data[SystemSettingServiceConstant.CMD_SYSTEM_STATE_POSITION];
        int ismStateLoadShed = data[SystemSettingServiceConstant.CMD_ISM_STATE_LOAD_SHED_POSITION];
        TraceLog.log(Log.INFO, "DATETIME", "ismStateLoadShed: " + ismStateLoadShed);
        TraceLog.log(Log.INFO, "DATETIME", "systemState: " + systemState);
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_WL_DATE_TIME_NOTIFICATION, operationModeStatus);

        if (checkIgnitionRunningForPNet(operationModeStatus)
                || systemState == SystemSettingServiceConstant.SystemState.TIMED
                || ismStateLoadShed == SystemSettingServiceConstant.LoadShed.ON) {
            TraceLog.log(Log.INFO, "DATETIME", "Initial Conditions Met");
            if (((!mCalculateSecureTimeHappened) || (!mRtcRequestSent)) && (!isOnAppStopReceived())) {
                mCalculateSecureTimeHappened = true;
                handleGpsEnabled(false);
                calculateSecureTime();
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_WL_DATE_TIME_NOTIFICATION_SECURE_TIME_CALCULATED);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_WL_DATE_TIME_NOTIFICATION_IGN_OFF);
            mCheckIpcResponse = false;
            mRtcDiffTimeCalculated = false;
            mVehicleTimeSet = false;
            mCheckOutSideRtcResponse = false;
            mInitialDateTimeIsSet = false;
            mInitialTimeVisibilityIsSet = false;
        }
        exitLog();
    }

    /**
     * @brief Method to check Date and Time notification required for WL
     * @param data : Data byte array of BHBCM1.
     */
    private void wlDateTimeNotification(byte[] data) {
        entryLog();
        int operationModeStatus = data[SystemSettingServiceConstant.IGNITION_STATUS_POSITION];
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_WL_DATE_TIME_NOTIFICATION, operationModeStatus);
        if (checkIgnitionRunningForWl(operationModeStatus)) {
            if (((!mCalculateSecureTimeHappened) || (!mRtcRequestSent)) && (!isOnAppStopReceived())) {
                mCalculateSecureTimeHappened = true;
                //send command to get IPC time
                mVehicleCpuComManager.sendCommand(new IpcTimeRequest());
                handleGpsEnabled(true);
                calculateSecureTime();
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId
                        .SYS_WL_DATE_TIME_NOTIFICATION_SECURE_TIME_CALCULATED);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_WL_DATE_TIME_NOTIFICATION_IGN_OFF);
            mCheckIpcResponse = false;
            mRtcDiffTimeCalculated = false;
            mVehicleTimeSet = false;
            mCheckOutSideRtcResponse = false;
            mInitialDateTimeIsSet = false;
            mInitialTimeVisibilityIsSet = false;
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION,
                    SystemSettingServiceConstant.INITIAL_VALUE);
        }
        exitLog();
    }

    /**
     * @brief Method to check the Operation Mode
     * @param data : Data byte array of BHBCM1.
     */
    private void checkWorkingStatusForBev(byte[] data) {
        entryLog();
        int operationModeStatus = data[SystemSettingServiceConstant.IGNITION_STATUS_POSITION];
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "SSS interactionStatusHandling 8580 : " + operationModeStatus);
        int currentOperationModeStatus = mWorkingModeStatus;

        if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.BEV
                || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.DUCATO
                || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
            if (operationModeStatus == OperationModeStatus.IGNITION_ON || operationModeStatus
                    == OperationModeStatus.IGNITION_START || operationModeStatus
                    == OperationModeStatus.IGNITION_ON_ENG_ON) {
                mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
            } else if (operationModeStatus != OperationModeStatus.SNA) {
                mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_OPERATION_MODE_SNA);
            }
        } else if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.HDCC
                || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.DT
                || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.DS
                || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                == VsmServiceInterfaceConstants.VehicleModel.RU) {
            if (operationModeStatus == SystemSettingServiceConstant.CmdIgnSts.RUN) {
                mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
            } else if (operationModeStatus != SystemSettingServiceConstant.CmdIgnSts.SNA) {
                mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_OPERATION_MODE_SNA);
            }
        } else {
            if (operationModeStatus == OperationModeStatus.IGNITION_ON || operationModeStatus
                    == OperationModeStatus.IGNITION_START || operationModeStatus
                    == OperationModeStatus.IGNITION_ON_ENG_ON || operationModeStatus
                    == OperationModeStatus.IGNITION_PRE_START || operationModeStatus
                    == OperationModeStatus.IGNITION_CRANKING) {
                mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.VALID;
            } else if (operationModeStatus != OperationModeStatus.SNA) {
                mWorkingModeStatus = VsmServiceInterfaceConstants.WorkingConditionStatus.INVALID;
            } else {
                mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_OPERATION_MODE_SNA);
            }
        }


        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_PREV_WORKING_CONDITION, currentOperationModeStatus);
        mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_UPDATED_WORKING_CONDITION, mWorkingModeStatus);
        /*if (checkIgnitionRunningBev(operationModeStatus)) {
            if (((! mCalculateSecureTimeHappened) || (! mRtcRequestSent)) && (! isOnAppStopReceived())) {
                mCalculateSecureTimeHappened = true;
                //send command to get IPC time
                mVehicleCpuComManager.sendCommand(new IpcTimeRequest());
                handleGpsEnabled(true);
                calculateSecureTime();
            } else {
                TraceLog.log(SystemSettingServiceConstant.GPS_TIME_TAG, "calculate secure time already happened.");
            }
        } else {
            TraceLog.log(Log.WARN, SystemSettingServiceConstant.TAG, mIgnitionStatus);
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_IGN_STATUS_FAILED);
            mCheckIpcResponse = false;
            mRtcDiffTimeCalculated = false;
            mVehicleTimeSet = false;
            mCheckOutSideRtcResponse = false;
            mInitialDateTimeIsSet = false;
            mInitialTimeVisibilityIsSet = false;
            mPropertyValueMap.put(VsmServiceInterfaceConstants.Kind.NOTIFY_TIME_SETTING_COMPLETION,
                    SystemSettingServiceConstant.INITIAL_VALUE);
        }*/

        if (currentOperationModeStatus != mWorkingModeStatus) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "interactionStatusHandling currentOperationModeStatus != mWorkingModeStatus");
            notifyStatus(VsmServiceInterfaceConstants.Kind.WORKING_CONDITION,
                    mWorkingModeStatus);
        }
        exitLog();
    }

    /**
     * @brief Method to get the Radio Setup constant map.
     * @return ArrayList : list of radioSetupSettingsMap.
     */
    public HashMap<Integer, Integer> radioSetupConstantMap() {
        entryLog();
        HashMap<Integer, Integer> radioSetupSettingsMap = new HashMap<>();
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_ALARM_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_ALARM_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_REQ,
                SysInterfaceConstant.Kind.RADIO_EMERGENCY_ALARM_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_REQ,
                SysInterfaceConstant.Kind.RADIO_TRAFFIC_ANNOUNCEMENT_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_ANNOUNCEMENT_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_REQ,
                SysInterfaceConstant.Kind.RADIO_ALTERNATIVE_FREQUENCY_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_REGIONAL_REQ,
                SysInterfaceConstant.Kind.RADIO_REGIONAL_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_EVENT_ANNOUNCEMENT_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_FINANCIAL_REPORT_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_NEWS_FLASH_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_PROGRAM_INFORMATION_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_SPECIAL_EVENT_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_SPORT_REPORT_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_TRANSPORT_FLASH_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_WARNING_ANNOUNCEMENT_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_WEATHER_FLASH_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_SELECT_ALL_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_ROAD_TRAFFIC_FLASH_RES);
        radioSetupSettingsMap.put(SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_REQ,
                SysInterfaceConstant.Kind.RADIO_DAB_SLIDESHOW_RES);
        exitLog();
        return radioSetupSettingsMap;
    }

    /**
     * @brief Method to return the property value map
     */
    public HashMap<Integer, Integer> getPropertyValueMap() {
        return mPropertyValueMap;
    }

    /**
     * @brief Method to get icon from drawable.
     * @param drawable : drawable resource
     * @return Icon : for the resource.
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
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "ICON, VALUE : " + drawable);
        }
        Icon icon = null;
        if (bitmap != null) {
            icon = Icon.createWithBitmap(bitmap);
        }
        TraceLog.exitLog();
        return icon;
    }

    /**
     * @brief Method to get Storage type
     * @return in : Storage type
     */
    public int getStorageType() {
        TraceLog.entryLog();
        //NB: Implementation required to get storage Type
        TraceLog.exitLog();
        return SysInterfaceConstant.StorageType.HARDWARE_BACKED;
    }

    /**
     * @brief Method to get Vehicle Model.     * @return in : Vehicle type
     */
    public int getVehicleModel() {
        TraceLog.entryLog();
        //NB: Implementation required to get storage Type
        TraceLog.exitLog();
        int vehicleModel = mVsmServiceInterfaceManager.getStatus(VsmServiceInterfaceConstants
                .Kind.PROXI_VEHICLE_MODEL);
        return vehicleModel;
    }

    /**
     * @brief Method to enable or diabel time based on the kind SHOW_TIME_IN_STATUS_BAR.
     */
    private void enableDisableTime() {
        TraceLog.entryLog();
        mInitialTimeVisibilityIsSet = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get radio setup availability status.
     * @return int : availability status.
     */
    public int getRadioSetupAvailabilityStatus() {
        entryLog();
        exitLog();
        return mRadioSetupAvailabilityStatus;
    }

    /**
     * @brief Method to get SiriusXM availability status.
     * @return int : availability status.
     */
    public int getSiriusXmAvailabilityStatus() {
        entryLog();
        exitLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_GETSXM_AVAILSTATUS,
                "Value:" + mSiriusXmAvailabilityStatus);
        return mSiriusXmAvailabilityStatus;
    }

    /**
     * @brief Method to bind service.
     */
    public void bindService() {
        if (mContext != null) {
            mVsmServiceInterfaceManager.bindService(mContext);
            NormalRvcServiceManager.getInstance().bindNormalRvcService(mContext);
            DeviceControlManager.getInstance().bindService(mContext);
            MediaSettingManager.getInstance().bindService(mContext);
            PhoneControlManager.getInstance().bindPhoneService(mContext);
            if (!mUtil.isPNetArchitecture()) {
                mIpcInterfaceManager.subscribeIpcListener(mIpcInterfaceManagerListener);
                mIpcInterfaceManager.bindIpcManagerService(mContext);
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_ON_APP_START_BIND_OTHER_SERVICE,
                    "Context is null, binding services unsuccessful");
        }
    }

    /**
     * @breif Method to collect the screen size.
     * @return Screen size.
     */
    @Override
    public int getScreenSize() {
        entryLog();
        int screenSize = VsmServiceConstants.DEFAULT_INT_VALUE;
        if (mContext != null) {
            screenSize = ScreenResolution.getInstance(mContext.getApplicationContext()).getScreenSize();
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_SERVICE_SCREEN_SIZE, screenSize);
        exitLog();
        return screenSize;
    }

    /**
     * @brief Method to save current HU time.
     */
    @Override
    public void saveCurrentTime() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, "RTC_TIME", "saveCurrentTime");
        Calendar calendar = Calendar.getInstance();

        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_CURRENT_TIME,
                Calendar.getInstance().getTime().toString());
        if (calendar != null) {
            TraceLog.log(Log.INFO, "RTC_TIME", "saveCurrentTime 1");
            String currentTime = calendar.get(Calendar.YEAR)
                    + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.MONTH)
                    + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.DATE)
                    + SystemSettingServiceConstant.DASH + calendar.get(Calendar.HOUR)
                    + SystemSettingServiceConstant.DASH + calendar.get(Calendar.MINUTE)
                    + SystemSettingServiceConstant.DASH + calendar.get(Calendar.SECOND)
                    + SystemSettingServiceConstant.DASH + calendar.get(Calendar.MILLISECOND);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_CURRENT_TIME_SET, currentTime);

            if (mDateTimePref != null) {
                SharedPreferences.Editor editor = mDateTimePref.edit();
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_DATE, calendar.get(Calendar.DATE));
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MONTH, calendar.get(Calendar.MONTH));
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_YEAR, calendar.get(Calendar.YEAR));
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_HOUR, calendar.get(Calendar.HOUR_OF_DAY));
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MINUTE, calendar.get(Calendar.MINUTE));
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_SECONDS, calendar.get(Calendar.SECOND));
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MILLI_SECONDS, calendar.get(Calendar.MILLISECOND));
                editor.commit();
            } else {
                Log.d("DATETIME", "saveCurrentTime dateTimePref is null");
            }
        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_MNG_CURRENT_TIME_NOT_SAVED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save manual offset.
     */
    public void saveManualOffset(Calendar calendar) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG, "saveManualOffset");
        if (mRtcGetResStructucture.checkRtcValid()) {
            Calendar rtcTime = Calendar.getInstance();
            rtcTime.set(mRtcGetResStructucture.getResultYear(),
                    mRtcGetResStructucture.getMonth() - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                    mRtcGetResStructucture.getDay(), mRtcGetResStructucture.getHour(),
                    mRtcGetResStructucture.getMinute(), mRtcGetResStructucture.getSecond());

            long manualOffset = calendar.getTimeInMillis() - rtcTime.getTimeInMillis();

            Log.d("RTC_TIME", "manualOffset calculated: " + manualOffset);

            if (mDateTimePref != null) {
                SharedPreferences.Editor editor = mDateTimePref.edit();
                editor.putLong(SystemSettingServiceConstant.DateTimeShredPref
                        .DATE_TIME_OFFSET_MANUAL, manualOffset);
                editor.putInt(SystemSettingServiceConstant.DateTimeShredPref
                        .MANUAL_TIME_SET, SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE);
                editor.commit();
            } else {
                Log.d("DATETIME", "saveManualOffset dateTimePref is null");
            }

            String rtcTimeString = rtcTime.get(Calendar.YEAR) + SystemSettingServiceConstant.DASH
                    + rtcTime.get(Calendar.MONTH) + SystemSettingServiceConstant.DASH
                    + rtcTime.get(Calendar.DATE) + SystemSettingServiceConstant.DASH
                    + rtcTime.get(Calendar.HOUR) + SystemSettingServiceConstant.DASH
                    + rtcTime.get(Calendar.MINUTE) + SystemSettingServiceConstant.DASH
                    + rtcTime.get(Calendar.SECOND);
            Log.d(SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG,
                    "saveManualOffset rtcTimeString : " + rtcTimeString);

            String vehicleTimeString = calendar.get(Calendar.YEAR) + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.MONTH) + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.DATE) + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.HOUR) + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.MINUTE) + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.SECOND) + SystemSettingServiceConstant.DASH
                    + calendar.get(Calendar.MILLISECOND);
            Log.d(SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG,
                    "saveManualOffset vehicleTimeString : " + vehicleTimeString);

            TraceLog.log(Log.INFO, SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG, "saveManualOffset ManualOffset : "
                    + manualOffset);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to save intial offset.
     */
    public void saveInitialOffset() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG, "saveInitialOffset");
        Calendar savedRtcTime = Calendar.getInstance();

        if (mDateTimePref == null) {
            mDateTimePref = mContext.getSharedPreferences(
                    SystemSettingServiceConstant.DATE_TIME_SHARED_PREF, 0);
        } else {
            Log.d("DATETIME", "saveInitialOffset dateTimePref is not null");
        }
        savedRtcTime.set(mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_YEAR, mRtcGetResStructucture.getResultYear()),
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_MONTH, mRtcGetResStructucture.getMonth())
                        - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_DATE, mRtcGetResStructucture.getDay()),
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_HOUR, mRtcGetResStructucture.getHour()),
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_MINUTE, mRtcGetResStructucture.getMinute()),
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .RTC_TIME_SECONDS, mRtcGetResStructucture.getSecond()));
        savedRtcTime.set(Calendar.MILLISECOND, SystemSettingServiceConstant.DEFAULT_MILLISECOND);
        Calendar savedHuTime = Calendar.getInstance();

        savedHuTime.set(mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_YEAR, Util.getDefaultYear()),
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MONTH, SystemSettingServiceConstant.DEFAULT_MONTH),
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_DATE, SystemSettingServiceConstant.DEFAULT_DAY));
        savedHuTime.set(Calendar.HOUR_OF_DAY,
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_HOUR, SystemSettingServiceConstant.DEFAULT_HOUR));
        savedHuTime.set(Calendar.MINUTE,
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MINUTE, SystemSettingServiceConstant.DEFAULT_MINUTE));
        savedHuTime.set(Calendar.SECOND,
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_SECONDS, SystemSettingServiceConstant.DEFAULT_MINUTE));
        savedHuTime.set(Calendar.MILLISECOND,
                mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                        .CURRENT_TIME_MILLI_SECONDS, SystemSettingServiceConstant.DEFAULT_MINUTE));

        long intialOffset = savedHuTime.getTimeInMillis() - savedRtcTime.getTimeInMillis();

        Log.d("RTC_TIME", "intialOffset calculated: " + intialOffset);

        SharedPreferences.Editor editor = mDateTimePref.edit();
        editor.putLong(SystemSettingServiceConstant.DateTimeShredPref
                .DATE_TIME_OFFSET_INITIAL, intialOffset);
        editor.commit();

        String rtcTimeString = savedRtcTime.get(Calendar.YEAR) + SystemSettingServiceConstant.DASH
                + savedRtcTime.get(Calendar.MONTH) + SystemSettingServiceConstant.DASH
                + savedRtcTime.get(Calendar.DATE) + SystemSettingServiceConstant.DASH
                + savedRtcTime.get(Calendar.HOUR) + SystemSettingServiceConstant.DASH
                + savedRtcTime.get(Calendar.MINUTE) + SystemSettingServiceConstant.DASH
                + savedRtcTime.get(Calendar.SECOND);
        Log.d(SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG,
                "saveInitialOffset savedRtcTime : " + rtcTimeString);

        String vehicleTimeString = savedHuTime.get(Calendar.YEAR) + SystemSettingServiceConstant.DASH
                + savedHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.DASH
                + savedHuTime.get(Calendar.DATE) + SystemSettingServiceConstant.DASH
                + savedHuTime.get(Calendar.HOUR) + SystemSettingServiceConstant.DASH
                + savedHuTime.get(Calendar.MINUTE) + SystemSettingServiceConstant.DASH
                + savedHuTime.get(Calendar.SECOND) + SystemSettingServiceConstant.DASH
                + savedHuTime.get(Calendar.MILLISECOND);
        Log.d(SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG,
                "saveInitialOffset savedHuTime : " + vehicleTimeString);

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.DATE_TIME_OFFSET_TAG, "saveInitialOffset InitialOffset : "
                + intialOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Interface to save rtc diff time.
     */
    @Override
    public void rtcDiffTimeCalculation() {
        TraceLog.entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RTC_DIFF_TIME_CALCULATION);
        TraceLog.log(Log.INFO, "RTC_TIME", "rtcDiffTimeCalculation model:"
                + SystemSettingsFormatter.getInstance().getVehicleModel());
        if (mRtcGetResStructucture != null && mRtcGetResStructucture.getResultYear() != 0
                && mRtcGetResStructucture.getMonth() != 0 && mRtcGetResStructucture.getDay() != 0
                && (!mOnAppStopReceived) && mPropertyValueMap != null) {
            TraceLog.log(Log.INFO, "RTC_TIME", "rtcDiffTimeCalculation 1 ");
            mRtcDiffTimeCalculated = true;
            Calendar savedRtcTime = Calendar.getInstance();
            Calendar savedHuTime = Calendar.getInstance();
            Calendar defaultHuTime = Calendar.getInstance();

            if (mDateTimePref == null) {
                mDateTimePref = mContext.getSharedPreferences(
                        SystemSettingServiceConstant.DATE_TIME_SHARED_PREF, 0);
            } else {
                Log.d("DATETIME", "rtcDiffTimeCalculation dateTimePref is not null");
            }
            savedRtcTime.set(mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .RTC_TIME_YEAR, mRtcGetResStructucture.getResultYear()),
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .RTC_TIME_MONTH, mRtcGetResStructucture.getMonth())
                            - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .RTC_TIME_DATE, mRtcGetResStructucture.getDay()),
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .RTC_TIME_HOUR, mRtcGetResStructucture.getHour()),
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .RTC_TIME_MINUTE, mRtcGetResStructucture.getMinute()),
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .RTC_TIME_SECONDS, mRtcGetResStructucture.getSecond()));
            savedRtcTime.set(Calendar.MILLISECOND, SystemSettingServiceConstant.DEFAULT_MILLISECOND);

            if (mUtil.isPNetArchitecture()
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.PROMASTER || mUtil.isDT25()) {
                savedHuTime.set(mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                                .CURRENT_TIME_YEAR, Util.getDefaultYear()),
                        mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                                .CURRENT_TIME_MONTH, SystemSettingServiceConstant.DEFAULT_MONTH),
                        mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                                .CURRENT_TIME_DATE, SystemSettingServiceConstant.DEFAULT_DAY));
            } else {
                savedHuTime.set(mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .CURRENT_TIME_YEAR, SystemSettingServiceConstant.DEFAULT_YEAR),
                        mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                                .CURRENT_TIME_MONTH, SystemSettingServiceConstant.DEFAULT_MONTH),
                        mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                                .CURRENT_TIME_DATE, SystemSettingServiceConstant.DEFAULT_DAY));
            }
            savedHuTime.set(Calendar.HOUR_OF_DAY,
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .CURRENT_TIME_HOUR, SystemSettingServiceConstant.DEFAULT_HOUR));
            savedHuTime.set(Calendar.MINUTE,
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .CURRENT_TIME_MINUTE, SystemSettingServiceConstant.DEFAULT_MINUTE));
            savedHuTime.set(Calendar.SECOND,
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .CURRENT_TIME_SECONDS, SystemSettingServiceConstant.DEFAULT_MINUTE));
            savedHuTime.set(Calendar.MILLISECOND,
                    mDateTimePref.getInt(SystemSettingServiceConstant.DateTimeShredPref
                            .CURRENT_TIME_MILLI_SECONDS, SystemSettingServiceConstant.DEFAULT_MINUTE));

            if (mUtil.isPNetArchitecture()
                    || mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.PROMASTER || mUtil.isDT25()) {
                defaultHuTime.set(Util.getDefaultYear(),
                        SystemSettingServiceConstant.DEFAULT_MONTH,
                        SystemSettingServiceConstant.DEFAULT_DAY);
            } else {
                defaultHuTime.set(SystemSettingServiceConstant.DEFAULT_YEAR,
                        SystemSettingServiceConstant.DEFAULT_MONTH,
                        SystemSettingServiceConstant.DEFAULT_DAY);
            }
            defaultHuTime.set(Calendar.HOUR_OF_DAY, SystemSettingServiceConstant.DEFAULT_HOUR);
            defaultHuTime.set(Calendar.MINUTE, SystemSettingServiceConstant.DEFAULT_MINUTE);
            defaultHuTime.set(Calendar.SECOND, SystemSettingServiceConstant.DEFAULT_MINUTE);
            defaultHuTime.set(Calendar.MILLISECOND, SystemSettingServiceConstant.DEFAULT_MINUTE);

            String retrieveRtcDateTime = savedRtcTime.get(Calendar.YEAR)
                    + SystemSettingServiceConstant.DASH
                    + savedRtcTime.get(Calendar.MONTH)
                    + SystemSettingServiceConstant.DASH
                    + savedRtcTime.get(Calendar.DATE)
                    + SystemSettingServiceConstant.DASH + savedRtcTime.get(Calendar.HOUR)
                    + SystemSettingServiceConstant.DASH + savedRtcTime.get(Calendar.MINUTE)
                    + SystemSettingServiceConstant.DASH + savedRtcTime.get(Calendar.SECOND)
                    + SystemSettingServiceConstant.DASH + savedRtcTime.get(Calendar.MILLISECOND);

            String retrieveHuTime = savedHuTime.get(Calendar.YEAR)
                    + SystemSettingServiceConstant.DASH
                    + savedHuTime.get(Calendar.MONTH)
                    + SystemSettingServiceConstant.DASH
                    + savedHuTime.get(Calendar.DATE)
                    + SystemSettingServiceConstant.DASH + savedHuTime.get(Calendar.HOUR_OF_DAY)
                    + SystemSettingServiceConstant.DASH + savedHuTime.get(Calendar.MINUTE)
                    + SystemSettingServiceConstant.DASH + savedHuTime.get(Calendar.SECOND)
                    + SystemSettingServiceConstant.DASH + savedHuTime.get(Calendar.MILLISECOND);

            String defaultStringHuTime = defaultHuTime.get(Calendar.YEAR)
                    + SystemSettingServiceConstant.DASH
                    + defaultHuTime.get(Calendar.MONTH)
                    + SystemSettingServiceConstant.DASH
                    + defaultHuTime.get(Calendar.DATE)
                    + SystemSettingServiceConstant.DASH + defaultHuTime.get(Calendar.HOUR_OF_DAY)
                    + SystemSettingServiceConstant.DASH + defaultHuTime.get(Calendar.MINUTE)
                    + SystemSettingServiceConstant.DASH + defaultHuTime.get(Calendar.SECOND)
                    + SystemSettingServiceConstant.DASH + defaultHuTime.get(Calendar.MILLISECOND);

            Log.d("RTC_TIME", "rtcDiffTimeCalculation defaultStringHuTime - " + defaultStringHuTime);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RETRIEVE_RTC_TIME_DATE, retrieveRtcDateTime);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RETRIEVE_HU_TIME_DATE, retrieveHuTime);
            Log.d("RTC_TIME", "rtcDiffTimeCalculation retrieveRtcDateTime - " + retrieveRtcDateTime);
            Log.d("RTC_TIME", "rtcDiffTimeCalculation retrieveHuTime - " + retrieveHuTime);

            Calendar currentRtcTime = Calendar.getInstance();
            currentRtcTime.set(mRtcGetResStructucture.getResultYear(), mRtcGetResStructucture.getMonth()
                            - SystemSettingServiceConstant.INITIAL_VALUE_ONE, mRtcGetResStructucture.getDay(),
                    mRtcGetResStructucture.getHour(), mRtcGetResStructucture.getMinute(),
                    mRtcGetResStructucture.getSecond());
            currentRtcTime.set(Calendar.MILLISECOND, SystemSettingServiceConstant.DEFAULT_MILLISECOND);

            String currentRtcTimeString = currentRtcTime.get(Calendar.YEAR)
                    + SystemSettingServiceConstant.DASH
                    + currentRtcTime.get(Calendar.MONTH)
                    + SystemSettingServiceConstant.DASH
                    + currentRtcTime.get(Calendar.DATE)
                    + SystemSettingServiceConstant.DASH + currentRtcTime.get(Calendar.HOUR)
                    + SystemSettingServiceConstant.DASH + currentRtcTime.get(Calendar.MINUTE)
                    + SystemSettingServiceConstant.DASH + currentRtcTime.get(Calendar.SECOND)
                    + SystemSettingServiceConstant.DASH + currentRtcTime.get(Calendar.MILLISECOND);
            Log.d("RTC_TIME", "rtcDiffTimeCalculation currentRtcTimeString - " + currentRtcTimeString);

            long diffTime = currentRtcTime.getTimeInMillis() - savedRtcTime.getTimeInMillis();

            Log.d("RTC_TIME", "rtcDiffTimeCalculation diffTime - " + diffTime);

            Calendar currentHuTime = Calendar.getInstance();

            if (mUtil.isPNetArchitecture() || mPropertyValueMap
                    .get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                    == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {

                int isManualTimeSet = mDateTimePref.getInt(
                        SystemSettingServiceConstant.DateTimeShredPref.MANUAL_TIME_SET, 0);
                if (isManualTimeSet == SystemSettingServiceConstant.DEFAULT_SETTING_VALUE_ONE) {
                    long manualOffset = mDateTimePref.getLong(
                            SystemSettingServiceConstant.DateTimeShredPref.DATE_TIME_OFFSET_MANUAL, 0);
                    currentHuTime.setTimeInMillis(currentRtcTime.getTimeInMillis() + manualOffset);
                    Log.d("RTC_TIME", "rtcDiffTimeCalculation manualOffset : " + manualOffset);
                } else {
                    if (mPropertyValueMap.get(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL)
                            == VsmServiceInterfaceConstants.VehicleModel.PROMASTER) {
                        Log.d("RTC_TIME", "rtcDiffTimeCalculation Promaster");
                        int syncTimeWithGpsStatus = mDateTimePref.getInt(
                                SystemSettingServiceConstant.DateTimeShredPref.SYNC_TIME_WITH_GPS_STATUS, -1);
                        if (syncTimeWithGpsStatus == SystemSettingServiceConstant.DEFAULT_SETTING_VALUE) {
                            long manualOffset = mDateTimePref.getLong(
                                    SystemSettingServiceConstant.DateTimeShredPref.DATE_TIME_OFFSET_MANUAL, 0);
                            currentHuTime.setTimeInMillis(currentRtcTime.getTimeInMillis() + manualOffset);
                            Log.d("RTC_TIME", "rtcDiffTimeCalculation Promaster manualOffset : "
                                    + manualOffset);
                        } else {
                            long initialOffset = mDateTimePref.getLong(
                                    SystemSettingServiceConstant.DateTimeShredPref.DATE_TIME_OFFSET_INITIAL, 0);
                            currentHuTime.setTimeInMillis(currentRtcTime.getTimeInMillis() + initialOffset);
                            Log.d("RTC_TIME", "rtcDiffTimeCalculation Promaster initialOffset : "
                                    + initialOffset);
                        }
                    } else {
                        long initialOffset = mDateTimePref.getLong(
                                SystemSettingServiceConstant.DateTimeShredPref.DATE_TIME_OFFSET_INITIAL, 0);
                        currentHuTime.setTimeInMillis(currentRtcTime.getTimeInMillis() + initialOffset);
                        Log.d("RTC_TIME", "rtcDiffTimeCalculation initialOffset : "
                                + initialOffset);
                    }
                }
            } else {
                currentHuTime.setTimeInMillis(savedHuTime.getTimeInMillis() + diffTime);
            }

            setSystemTimeClock(currentHuTime, SystemSettingServiceConstant.TimeChangeReason.RVC, true);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RTC_DIFF_TIME, String.valueOf(diffTime));
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RTC_DIFF_HU_TIME,
                    String.valueOf(currentHuTime.getTimeInMillis()));

            if (!SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.B_UV)
                    && !SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.RENEGADE)
                    && !SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TORO_MCA)
                    && !SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.BEV)
                    && !SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.DUCATO)
                    && !SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.TIPO)
                    && !SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.FASTBACK)
                    && !SystemSettingsFormatter.getInstance().getVehicleModel()
                    .equalsIgnoreCase(VsmServiceInterfaceConstants.VehicleModelString.PROMASTER)) {
                sendTelematicTimeDate();
            }

            mVehicleTimeSet = true;
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "rtcDiffTimeCalculation before if - savedRtcTime - " + savedRtcTime.getTimeInMillis()
                            + " currentRtcTime - " + currentRtcTime.getTimeInMillis() + " savedHuTime - "
                            + savedHuTime.getTimeInMillis() + " defaultHuTime - "
                            + defaultHuTime.getTimeInMillis());
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RTC_SAVED_HU_TIME,
                    String.valueOf(savedHuTime.getTimeInMillis()));
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RTC_DEFAULT_HU_TIME,
                    String.valueOf(defaultHuTime.getTimeInMillis()));
            if (savedRtcTime.getTimeInMillis() == currentRtcTime.getTimeInMillis()
                    && savedHuTime.getTimeInMillis() == defaultHuTime.getTimeInMillis()) {
                Log.d("RTC_TIME", "rtcDiffTimeCalculation before saving current time");
                mRtcSaveTimeFlag = true;
                saveCurrentTime();
                sendOutsideRtcRequest();
            }
            mInitialDateTimeIsSet = true;

            String currHuTime = currentHuTime.get(Calendar.YEAR)
                    + SystemSettingServiceConstant.DASH
                    + currentHuTime.get(Calendar.MONTH)
                    + SystemSettingServiceConstant.DASH
                    + currentHuTime.get(Calendar.DATE)
                    + SystemSettingServiceConstant.DASH + currentHuTime.get(Calendar.HOUR)
                    + SystemSettingServiceConstant.DASH + currentHuTime.get(Calendar.MINUTE)
                    + SystemSettingServiceConstant.DASH + currentHuTime.get(Calendar.SECOND)
                    + SystemSettingServiceConstant.DASH + currentHuTime.get(Calendar.MILLISECOND);
            Log.d("RTC_TIME", "rtcDiffTimeCalculation currHuTime - " + currHuTime);
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_NEW_HU_TIME_DATE, currHuTime);

            if ((!mInitialTimeVisibilityIsSet)) {
                enableDisableTime();
            }

            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR, mGpsTime[0]);
            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH, mGpsTime[1]);
            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY, mGpsTime[2]);
            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS, mGpsTime[3]);
            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES, mGpsTime[4]);
            mDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS, mGpsTime[5]);
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_YEAR,
                    currentHuTime.get(Calendar.YEAR));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_MONTH,
                    currentHuTime.get(Calendar.MONTH)
                            + SystemSettingServiceConstant.INITIAL_VALUE_ONE);
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_DATE_DAY,
                    currentHuTime.get(Calendar.DATE));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_HOURS,
                    currentHuTime.get(Calendar.HOUR_OF_DAY));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_MINUTES,
                    currentHuTime.get(Calendar.MINUTE));
            mSystemDateTimeMap.put(SysInterfaceConstant.Kind.SET_TIME_SECONDS,
                    currentHuTime.get(Calendar.SECOND));
        } else {
            Log.d("RTC_TIME", "rtcDiffTimeCalculation 2");
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_RTC_DIFF_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set system time to secure time
     */
    private void setSystemTimeToSecureTime() {
        TraceLog.exitLog();
        Calendar systemTime = Calendar.getInstance();
        mSecureTime = new int[]{
                systemTime.get(Calendar.YEAR),
                systemTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                systemTime.get(Calendar.DATE),
                systemTime.get(Calendar.HOUR_OF_DAY),
                systemTime.get(Calendar.MINUTE),
        };
        TraceLog.log(Log.INFO, "TIMERESET", "setSystemTimeToSecureTime called "
                + Arrays.toString(mSecureTime));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will show setting error popup
     */
    private void showSettingErrorPopup() {
        TraceLog.entryLog();
        showPopup(SystemSettingServiceConstant.PopUpId.SETTINGS_FAILURE_ACK,
                Utils.getStringResource(mContext, SystemSettingServiceConstant
                        .PopupConstant.SETTING_ERROR_TITLE), Utils
                        .getStringResource(mContext, SystemSettingServiceConstant
                                .PopupConstant.SETTING_ERROR_CONTENT), SystemSettingServiceConstant
                        .PopupType.BASIC_POPUP, SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2,
                SystemSettingServiceConstant.POPUP_TIMEOUT, SystemSettingServiceConstant.INITIAL_VALUE);
        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will show TBM error popup
     */
    public void showTbmErrorPopup() {
        TraceLog.entryLog();
        String title = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.TBM_ERROR_NAME) + SystemSettingServiceConstant.EMPTY_CHAR_STRING_APOSTROPHE
                + Utils.getStringResource(mContext,
                SystemSettingServiceConstant.PopupConstant.TBM_ERROR_TITLE);
        String content = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.TBM_ERROR_NAME) + SystemSettingServiceConstant.EMPTY_CHAR_STRING_APOSTROPHE
                + Utils.getStringResource(mContext,
                SystemSettingServiceConstant.PopupConstant.TBM_ERROR_CONTENT);

        showPopup(SystemSettingServiceConstant.PopUpId.TBM_FAILURE_ACK, title, content,
                SystemSettingServiceConstant.PopupType.THREE_BUTTON_POPUP, SystemSettingServiceConstant
                        .POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT,
                SysInterfaceConstant.Kind.RESET_CLEAR_PERSONAL_DATA);

        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "showTbmErrorPopup  title : " + title + " content : " + content);
        //mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will show GPS error popup
     */
    public void showGpsErrorPopup() {
        TraceLog.entryLog();
        String title = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.TBM_ERROR_NAME) + SystemSettingServiceConstant.EMPTY_CHAR_STRING_APOSTROPHE
                + Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant
                .TBM_ERROR_TITLE);
        String gpsError = Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant
                .GPS_ERROR_TEXT_REQUIRE_SERVICE);

        String fuctionDisabled = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.GPS_ERROR_TEXT_FUNCTION_DISABLED);

        String plsVisit = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.WIFI_ERROR_TEXT_PLS_VISIT);

        showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.GPS_FAIL_POPUP, title,
                gpsError, fuctionDisabled, plsVisit,
                SystemSettingServiceConstant.PopupType.THREE_TEXT_ONE_BUTTON,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);

        TraceLog.exitLog();
    }

    /**
     * @brief This method will show Trailer Not Connected popup
     */
    public void showTrailerNotConnectedPopup() {
        TraceLog.entryLog();
        String title = Utils.getStringResource(mContext, SystemSettingServiceConstant
                .PopupConstant.TRAILER_NOT_CONNECTED_POPUP_TITLE);

        String text1 = Utils.getStringResource(mContext, SystemSettingServiceConstant.BLANK_STRING);

        String content = Utils.getStringResource(mContext, SystemSettingServiceConstant.PopupConstant
                .TRAILER_NOT_CONNECTED_POPUP_CONTENT);

        String text3 = Utils.getStringResource(mContext, SystemSettingServiceConstant.BLANK_STRING);

        showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.TRAILER_NOT_CONNECTED_POPUP, title,
                text1, content, text3,
                SystemSettingServiceConstant.PopupType.THREE_TEXT_ONE_BUTTON,
                SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will compare GPS and secure time
     * @return boolean : Status of comparison
     */
    private boolean compareGpsSecureTime() {
        TraceLog.entryLog();
        boolean status = true;
        if ((SystemSettingsFormatter.getInstance().getVehicleModel().equalsIgnoreCase(
                VsmServiceInterfaceConstants.VehicleModelString.G_CHEROKEE) || mUtil.isDT25())
                && mSecureTime != null) {
            Calendar secureTime = Calendar.getInstance();
            Calendar gpsTime = Calendar.getInstance();
            if (mSecureTime.length == 6) {
                secureTime.set(mSecureTime[0], mSecureTime[1] - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                        mSecureTime[2], mSecureTime[3], mSecureTime[4], mSecureTime[5]);
            } else if (mSecureTime.length == 5) {
                secureTime.set(mSecureTime[0], mSecureTime[1] - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                        mSecureTime[2], mSecureTime[3], mSecureTime[4]);
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "GPS AND SECURE TIME, VALUE : " + mSecureTime);
            }
            if (mGpsTime.length == 6) {
                gpsTime.set(mGpsTime[0], mGpsTime[1] - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                        mGpsTime[2], mGpsTime[3], mGpsTime[4], mGpsTime[5]);
            }
            if (secureTime.getTimeInMillis() == gpsTime.getTimeInMillis()) {
                status = false;
            }
        }
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_MNG_GPS_SECURE_COMPARISON, status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to Handle Error Popups for Second Party Applications .
     * @param errorCode Integer error code to Identify the Popup Message.
     */
    @Override
    public void handleSecondAppPopup(int errorCode) {
        Log.d("SYS_APP", "handleSecondAppPopup " + errorCode);
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "Error Code in handle SecondApp Popup : " + errorCode);
        if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.INITIALIZING) {
            String popupheader = SystemSettingServiceConstant.BLANK_STRING;
            String updateUnavailable = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.AOTA_UPDATE_TEXT_UNAVAILABLE);
            String tryAgain = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.AOTA_UPDATE_TEXT_TRY_AGAIN);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updateUnavailable, tryAgain, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.APKHASH_ERR) {
            String popupheader = SystemSettingServiceConstant.BLANK_STRING;
            String updateUnavailable = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.APP_VERIFICATION_FAILED);
            String tryAgain = SystemSettingServiceConstant.BLANK_STRING;
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updateUnavailable, tryAgain, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.SIGNATURE_ERR) {
            String popupheader = SystemSettingServiceConstant.BLANK_STRING;
            String updateUnavailable = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.AOTA_UPDATE_TEXT_UNAVAILABLE);
            String tryAgain = SystemSettingServiceConstant.BLANK_STRING;
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updateUnavailable, tryAgain, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.AOTA_UPDATE_ERR) {
            String popupheader = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.AOTA_UPDATE_HEADER);
            String updateUnavailable = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.AOTA_UPDATE_TEXT_UNAVAILABLE);
            String tryAgain = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.AOTA_UPDATE_TEXT_TRY_AGAIN);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updateUnavailable, tryAgain, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.TBM_UPDATE_ERR) {
            String popupheader = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.TBM_UPDATE_HEADER);
            String updating = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.TBM_UPDATE_TEXT_UPDATING);
            String estimatedTime = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.TBM_UPDATE_TEXT_ESTIMATED_TIME);
            String tbmunavailable = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.TBM_UPDATE_TEXT_UNAVAILABLE);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updating, estimatedTime, tbmunavailable,
                    SystemSettingServiceConstant.PopupType.THREE_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.WIFI_ERR) {
            String popupheader = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.WIFI_ERROR_HEADER);
            String updating = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.WIFI_ERROR_TEXT_UNAVAILABLE);
            String estimatedTime = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.WIFI_ERROR_TEXT_PLS_VISIT);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updating, estimatedTime, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.SYSTEM_ERR) {
            String popupheader = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.TBM_SYS_ERROR_HEADER);
            String updating = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.TBM_SYS_ERROR_TEXT_REQUIRE_SERVICE);
            String estimatedTime = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.WIFI_ERROR_TEXT_PLS_VISIT);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updating, estimatedTime, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.GPS_ERR) {
            String popupheader = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.GPS_ERROR_HEADER);
            String updating = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.GPS_ERROR_TEXT_REQUIRE_SERVICE);
            String estimatedTime = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.GPS_ERROR_TEXT_FUNCTION_DISABLED);
            String tbmunavailable = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.WIFI_ERROR_TEXT_PLS_VISIT);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updating, estimatedTime, tbmunavailable,
                    SystemSettingServiceConstant.PopupType.THREE_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.ECALL_ERR) {
            String popupheader = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.ECALL_ERROR_HEADER);
            String updating = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.ECALL_ERROR_TEXT_UNAVAILABLE);
            String estimatedTime = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.WIFI_ERROR_TEXT_PLS_VISIT);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updating, estimatedTime, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_NO_CLOSE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else if (errorCode == SystemSettingServiceConstant.SecondAppPopupConstant.ECALL_ACTIVE_ERR) {
            String popupheader = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.ECALL_ACTIVE_HEADER);
            String updating = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.ECALL_ACTIVE_TEXT_CALL_PROGRESS);
            String estimatedTime = Utils.getStringResource(mContext, SystemSettingServiceConstant
                    .PopupConstant.ECALL_ACTIVE_TEXT_UNAVAILABLE);
            showPopupforSecondAppError(SystemSettingServiceConstant.PopUpId.SECOND_APP_POPUP, popupheader,
                    updating, estimatedTime, SystemSettingServiceConstant.BLANK_STRING,
                    SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON,
                    SystemSettingServiceConstant.POPUP_PRIORITY_CAT_2, SystemSettingServiceConstant.POPUP_TIMEOUT);
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Error Code Unknown : "
                    + errorCode);
        }
    }

    /**
     * @brief Method to create remote view and show Popup.
     * @param popupId       : popup Id.
     * @param popupheader   : popup title.
     * @param textInfo1     : popup text information1.
     * @param textInfo2     : popup text information2.
     * @param textInfo3     : popup text information3.
     * @param popUpType     : popup Type.
     * @param popUpPriority : popUp Priority.
     * @param popUpTimeout  : popUp Timeout.
     */
    private void showPopupforSecondAppError(int popupId, String popupheader, String textInfo1,
                                            String textInfo2, String textInfo3, int popUpType,
                                            int popUpPriority, int popUpTimeout) {
        int screenSize = ScreenResolution.getInstance(mContext).getScreenSize();
        if (popUpType == SystemSettingServiceConstant.PopupType.THREE_TEXT_ONE_BUTTON) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.one_button_popup_with_three_message);

            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, popupheader);

            if (popupId == SystemSettingServiceConstant.PopUpId.GPS_FAIL_POPUP
                    && (screenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                    || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P)) {
                views.setCharSequence(R.id.text_view_message,
                        SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo1);
            } else {
                views.setCharSequence(R.id.text_view_message1,
                        SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo1);
            }
            views.setCharSequence(R.id.text_view_message2,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo2);
            views.setCharSequence(R.id.text_view_message3,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo3);
            if (popupId == SystemSettingServiceConstant.PopUpId.TRAILER_NOT_CONNECTED_POPUP) {
                views.setViewVisibility(R.id.button_one, View.GONE);
            } else {
                String buttonOk = Utils.getStringResource(mContext,
                        SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
                views.setCharSequence(R.id.button_one,
                        SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);
            }

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popupId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.setAction(Intent.ACTION_SEND);
            onClickIntent2.putExtra("popUpId", popupId);
            onClickIntent2.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            if (popupId == SystemSettingServiceConstant.PopUpId.TRAILER_NOT_CONNECTED_POPUP) {
                reqInfo.setShowPriority(popUpPriority)
                        .setRemovalType(PopupConstants.REMOVAL_TYPE_REMAIN)
                        .setDisplayTime(popUpTimeout).setContent(views)
                        .setCanceledOnTouchOutside(true)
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

            mReceiptNumber = mPopupControlManager.show(popupId, reqInfo, mPopuplistener);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mReceiptNumber);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        } else if (popUpType == SystemSettingServiceConstant.PopupType.TWO_TEXT_ONE_BUTTON) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.one_button_popup_with_two_message);

            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, popupheader);
            views.setCharSequence(R.id.text_view_message1,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo1);
            views.setCharSequence(R.id.text_view_message2,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo2);

            String buttonOk = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popupId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

            final Intent onClickIntent2 = mPopupControlManager.createIntent();
            onClickIntent2.setClass(mContext, PopupReceiver.class);
            onClickIntent2.setAction(Intent.ACTION_SEND);
            onClickIntent2.putExtra("popUpId", popupId);
            onClickIntent2.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_CLOSE);
            final PendingIntent onClickPendingIntent = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.CLOSE_BUTTON_REQUEST_CODE, onClickIntent2,
                    PendingIntent.FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.image_view_icon_close, onClickPendingIntent);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            mReceiptNumber = mPopupControlManager.show(popupId, reqInfo, mPopuplistener);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mReceiptNumber);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            intentList.add(onClickIntent2);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        } else if (popUpType == SystemSettingServiceConstant.PopupType.TWO_TEXT_NO_CLOSE_BUTTON) {
            RemoteViews views = new RemoteViews(mContext.getPackageName(),
                    R.layout.one_button_popup_with_two_message_no_close);

            views.setCharSequence(R.id.text_view_title,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, popupheader);
            views.setCharSequence(R.id.text_view_message1,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo1);
            views.setCharSequence(R.id.text_view_message2,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, textInfo2);

            String buttonOk = Utils.getStringResource(mContext,
                    SystemSettingServiceConstant.PopupConstant.BUTTON_OK);
            views.setCharSequence(R.id.button_one,
                    SystemSettingServiceConstant.SET_CHAR_SEQ_METHOD_NAME, buttonOk);

            final Intent onClickIntent = mPopupControlManager.createIntent();
            onClickIntent.setClass(mContext, PopupReceiver.class);
            onClickIntent.setAction(Intent.ACTION_SEND);
            onClickIntent.putExtra("popUpId", popupId);
            onClickIntent.putExtra(SystemSettingServiceConstant.PopupConstant.EXTRA_POPUP_ID_KEY,
                    SystemSettingServiceConstant.PopupAction.BUTTON_OK);
            final PendingIntent onClickPendingIntent2 = PendingIntent.getBroadcast(mContext,
                    SystemSettingServiceConstant.OK_BUTTON_REQUEST_CODE, onClickIntent, PendingIntent
                            .FLAG_UPDATE_CURRENT);
            views.setOnClickPendingIntent(R.id.button_one, onClickPendingIntent2);

            ExtPopupReqInfo reqInfo = new ExtPopupReqInfo();
            reqInfo.setShowPriority(popUpPriority)
                    .setRemovalType(PopupConstants.REMOVAL_TYPE_DISPOSE)
                    .setDisplayTime(popUpTimeout).setContent(views)
                    .setUserOperation(true);

            int[] ids = {R.id.button_one, R.id.image_view_icon_close};
            reqInfo.setOperationEnabled(true);
            reqInfo.setOperationEnabledParts(ids);

            mReceiptNumber = mPopupControlManager.show(popupId, reqInfo, mPopuplistener);
            mLoggerInstance.info(SystemSettingServiceLogId
                    .VEHICLE_SERVICE_INSIDE_THE_POP_UP_LISTNER, mReceiptNumber);

            List<Intent> intentList = new ArrayList<Intent>();
            intentList.add(onClickIntent);
            if (mReceiptNumber != SystemSettingServiceConstant.INVALID_RECEIPT_NUMBER) {
                mPopupControlManager.registerIntent(intentList, mReceiptNumber);
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                    "showPopupforSecondAppError popUpType : " + popUpType);
        }
    }

    /**
     * @brief Method to check is OnAppStop() is received
     * @return boolean : OnAppStop() status
     */
    public boolean isOnAppStopReceived() {
        return mOnAppStopReceived;
    }

    /**
     * @brief This method for getting value of mIsPrivacyListenerAdded
     * @return boolean : Status of mIsPrivacyListenerAdded
     */
    public boolean isPrivacyListenerAdded() {
        return mIsPrivacyListenerAdded;
    }

    /**
     * @brief This method setting value of mIsPrivacyListenerAdded
     * @param status : privacy listener added status
     */
    public void setPrivacyListenerAddedStatus(boolean status) {
        mIsPrivacyListenerAdded = status;
    }

    private void saveDevOptionDetails() {
        entryLog();
        if (!mOnAppStopReceived) {
            int devOptionStatus = Settings.Global.getInt(mContext.getContentResolver(),
                    Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0);
            int usbDebugStatus = Settings.Global.getInt(mContext.getContentResolver(),
                    Settings.Global.ADB_ENABLED, 0);

            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_APP_STOP_DEV_OPT_STATUS,
                    devOptionStatus);
            mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_APP_STOP_ADB_ENABLE_STATUS,
                    usbDebugStatus);
            SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
            SharedPreferences.Editor editor = pref.edit();
            editor.putInt("DEV_OPTN_STATUS", devOptionStatus);
            editor.putInt("USB_DEBUG_STATUS", usbDebugStatus);
            editor.commit();
        }
        exitLog();
    }

    /**
     * @brief Method to get Radio Off Delay Value value as per the kind.
     * @return int : Radio Off Delay value
     */
    public int getRadioOffDelayValue(int kind) {
        entryLog();
        int value;

        switch (kind) {
            case VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_TWENTY_MIN:
                value = SystemSettingServiceConstant.RadioOffDelayId.TWENTY_MIN;
                break;
            case VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_SIXTY_MIN:
                value = SystemSettingServiceConstant.RadioOffDelayId.SIXTY_MIN;
                break;
            case VsmServiceInterfaceConstants.KeyOfOptions.RADIO_OFF_DELAY_ONE_EIGHTY_MIN:
                value = SystemSettingServiceConstant.RadioOffDelayId.ONE_EIGHTY_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_ZERO_MIN:
                value = SystemSettingServiceConstant.RadioOffDelayId.ZERO_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_FOURTY_FIVE_SEC:
                value = SystemSettingServiceConstant.RadioOffDelayId.FOURTY_FIVE_SEC;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_FIVE_MIN:
                value = SystemSettingServiceConstant.RadioOffDelayId.FIVE_MIN;
                break;
            case VsmServiceInterfaceConstants.RadioOffDelayOptions.RADIO_OFF_DELAY_TEN_MIN:
                value = SystemSettingServiceConstant.RadioOffDelayId.TEN_MIN;
                break;
            default:
                value = SystemSettingServiceConstant.RadioOffDelayId.ZERO_MIN;
                break;
        }
        exitLog();
        return value;
    }

    /**
     * @param settingId    : Setting Id.
     * @param settingValue : Setting Value.
     * @brief Method to send CFG Request Request
     */
    private void sendCfgSettingsRequest(int settingId, int settingValue) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "startCfgRequestSetting,settingId " + settingId + "settingValue:" + settingValue);
        mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_CFG_SETTING_ID,
                new Integer[]{settingId, settingValue});
        // Start timer here
        // Create object for CFG request POJO class to fill data in each byte position
        // Create object of CFG request class that extends AbstractCommand and set values.
        // Send Command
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
     * @brief Method to open second party app
     * @param packageCode : Package code no
     */
    public void openSecondPartyApp(int packageCode) {
        entryLog();
        Log.d("SYS_APP", "openSecondPartyApp - " + packageCode);
        Handler handler = new Handler(Looper.getMainLooper());
        handler.post(new Runnable() {
            @Override
            public void run() {
                Log.d("SYS_APP", "openSecondPartyApp 1 - " + packageCode);
                String packagname = SystemSettingServiceConstant.BLANK_STRING;
                switch (packageCode) {
                    case SysInterfaceConstant.SecondAppRequestCode.AOTA_UPDATER:
                        packagname = SysInterfaceConstant.SecondAppPackage.AOTA_UPDATER;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.AOTA:
                        packagname = SysInterfaceConstant.SecondAppPackage.AOTA;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.ASSIST:
                        packagname = SysInterfaceConstant.SecondAppPackage.ASSIST;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.BATTERY_VEHICLE:
                        packagname = SysInterfaceConstant.SecondAppPackage.BATTERY_VEHICLE;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.ECO_ALGORITHM_SERVICE:
                        packagname = SysInterfaceConstant.SecondAppPackage.ECO_ALGORITHM_SERVICE;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.ECO_CACHING:
                        packagname = SysInterfaceConstant.SecondAppPackage.ECO_CACHING;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.IVA:
                        packagname = SysInterfaceConstant.SecondAppPackage.IVA;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.IVM:
                        packagname = SysInterfaceConstant.SecondAppPackage.IVM;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.PHEV:
                        packagname = SysInterfaceConstant.SecondAppPackage.PHEV;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.SOS:
                        packagname = SysInterfaceConstant.SecondAppPackage.SOS;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.TC:
                        packagname = SysInterfaceConstant.SecondAppPackage.TC;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.WIFI_HOTSTOP:
                        packagname = SysInterfaceConstant.SecondAppPackage.WIFI_HOTSTOP;
                        break;
                    case SysInterfaceConstant.SecondAppRequestCode.MHEV:
                        packagname = SysInterfaceConstant.SecondAppPackage.MHEV;
                        break;
                    default:
                        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                                "Package Name : " + packagname);
                        break;
                }
                Log.d("SYS_APP", "openSecondPartyApp packagname - " + packagname);
                if (packagname.length() > SystemSettingServiceConstant.DEFAULT_INT_VALUE) {
                    Log.d("SYS_APP", "openSecondPartyApp startActivity");
                    Intent intent = mContext.getPackageManager()
                            .getLaunchIntentForPackage(packagname);
                    mContext.startActivity(intent);
                }
            }
        });
        exitLog();
    }

    /**
     * Method to start respective cfg request setting timer
     */
    private void startCfgRequestSettingTimer(int kind) {
        entryLog();
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                "startCfgRequestSetting,Kind " + kind);
        switch (kind) {
            case SysInterfaceConstant.Kind.FUEL_SAVER_DISPLAY_IN_CLUSTER:
                if (mFuelSaverDisplayTimer != null) {
                    mFuelSaverDisplayTimer.setAccountChangedStatus(
                            PersonalAccountManager.getInstance().mIsAccountChanged);
                    mFuelSaverDisplayTimer.start();
                } else {
                    mFuelSaverDisplayTimer = new FuelSaverDisplayTimer(SystemSettingServiceConstant.ACK_TIMEOUT);
                    mFuelSaverDisplayTimer.setAccountChangedStatus(
                            PersonalAccountManager.getInstance().mIsAccountChanged);
                    mFuelSaverDisplayTimer.start();
                }
                break;
            case SysInterfaceConstant.Kind.PAM_ALERT_MODE:
                mPamAlrmMainSettingsTimer.start();
                break;
            case SysInterfaceConstant.Kind.PAM_ALERT_SOUND_DISPLAY_MODE:
                mPamAlertSoundDiplayTimer.start();
                break;
            case SysInterfaceConstant.Kind.PAM_ALERT_FRONT_VOLUME:
                mPamAlrmFrontTimer.start();
                break;
            case SysInterfaceConstant.Kind.PAM_ALERT_REAR_VOLUME:
                mPamAlrmRearTimer.start();
                break;
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE:
                mKeySensePamAlrmMainSettingsTimer.start();
                break;
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_MODE_SOUND:
                mKeySensePamAlrmSoundMainSettingsTimer.start();
                break;
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_FRONT_VOLUME:
                mKeyPamAlrmFrontTimer.start();
                break;
            case SysInterfaceConstant.Kind.KEY_SENSE_PAM_ALERT_REAR_VOLUME:
                mKeySensePamAlrmRearTimer.start();
                break;
            default:
                TraceLog.log(Log.INFO, "startCfgRequestSettingTimer", "Kind"
                        + kind);
                break;


        }
        exitLog();
    }

    /**
     * @brief : This method is used to set a timer.
     * @param settingsId :setting Id
     */
    private void startSetStatusSettingTimer(int settingsId) {
        switch (settingsId) {
            case VsmServiceInterfaceConstants.Kind.FORWARD_CAMERA_GUIDELINES:
                mFrwdCameraGuidelinesTimer.start();
                break;
            default:
                break;
        }

    }

    /**
     * @brief Method to play rejection tone
     * @param initialValue : Initial Value
     * @param kind : kind value
     */
    private void playRejectionTone(int initialValue, int kind) {
        entryLog();
        if (initialValue == mUtil.getPropertyValueMap().get(kind)) {
            playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
        }
        exitLog();
    }

    /**
     * @param vehicleTimeSet : boolean to check the vehicle time is set or not
     * @brief Method to identify the vehicle time is set or not
     */
    public void setVehicleTimeSet(boolean vehicleTimeSet) {
        mVehicleTimeSet = vehicleTimeSet;
    }

    /**
     * @param rtcDiffTimeCalculated : boolean to check the rtcDiffTimeCalculated is set or not
     * @brief Method to identify the RtcDiffTimeCalculated is set or not
     */
    public void setRtcDiffTimeCalculated(boolean rtcDiffTimeCalculated) {
        mRtcDiffTimeCalculated = rtcDiffTimeCalculated;
    }

    /**
     * @brief Method to register GNSS
     */
    public void registerGnss() {
        TraceLog.entryLog();
        if (mLocaionTracker != null) {
            mLocaionTracker.registerGnssStatus();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play rejection tone when response time is over
     * @param initialValue : Initial Value
     * @param kind : kind value
     */
    public void onResponseTimeOver(int initialValue, int kind) {
        entryLog();
        mRejectionToneHandler.postDelayed(() -> {
            if (initialValue == mUtil.getPropertyValueMap().get(kind)) {
                playConfirmationTone(AudioModeManager.CONFIRMATION_TONE_2);
            }
        }, SystemSettingServiceConstant.RESPONSE_TIME);
        exitLog();
    }

    /**
     * @brief Method to get tbm GPS fail status
     */
    public void getTbmGpsFailStatus() {
        TraceLog.entryLog();
        if (mVehicleCpuComManager != null) {
            mVehicleCpuComManager.sendCommand(new StatusTbmRequest());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get GNSS time correction status
     */
    public int getGnssTimeCorrectionStatus() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        TraceLog.log(Log.INFO, "GPS_TIME", "getGnssTimeCorrectionStatus() return mGnssCorrectionStatus="
                + mGnssCorrectionStatus);
        return mGnssCorrectionStatus;
    }

    /**
     * @brief Method to get status of corrected gps time and current hu time same or not
     * @return : return GPS time update required or not.
     */
    private boolean isGpsTimeReUpdateNeeded() {
        boolean status = false;
        try {
            String strLatestGpsTime = "LatestGPSTime";
            Calendar latestGpsTime = Calendar.getInstance();
            Calendar currentHuTime = Calendar.getInstance();
            if (mGpsTime != null && latestGpsTime != null && currentHuTime != null) {
                latestGpsTime.set(mGpsTime[0], mGpsTime[1] - SystemSettingServiceConstant.INITIAL_VALUE_ONE,
                        mGpsTime[2], mGpsTime[3], mGpsTime[4], mGpsTime[5]);
                latestGpsTime.setTimeInMillis(latestGpsTime.getTimeInMillis()
                        + mPropertyValueMap.get(SysInterfaceConstant.Kind.DATE_TIME_OFFSET));
                if (currentHuTime.get(Calendar.HOUR) != latestGpsTime.get(Calendar.HOUR)
                        || currentHuTime.get(Calendar.MINUTE) != latestGpsTime.get(Calendar.MINUTE)) {
                    status = true;
                }
            }
            String strHuTime = "strHUTime";
            mLoggerInstance.info(SystemSettingServiceLogId.SSM_GPSTIME_REUPDATE_NEEDED_STATUS, status);
            logTime(latestGpsTime, strLatestGpsTime);
            logTime(currentHuTime, strHuTime);
        } catch (NullPointerException nullPointerException) {
            TraceLog.log(Log.INFO, "GPS_TIME",
                    "Null pointer exception while logging");
        }
        return status;
    }

    /**
     * @brief Method to log the time.
     * @param calendar : Calendar.
     * @param strLogTimeType : String value
     */
    private void logTime(Calendar calendar, String strLogTimeType) {
        String currentTime = calendar.get(Calendar.YEAR)
                + SystemSettingServiceConstant.DASH
                + calendar.get(Calendar.MONTH)
                + SystemSettingServiceConstant.DASH
                + calendar.get(Calendar.DATE)
                + SystemSettingServiceConstant.DASH + calendar.get(Calendar.HOUR)
                + SystemSettingServiceConstant.DASH + calendar.get(Calendar.MINUTE)
                + SystemSettingServiceConstant.DASH + calendar.get(Calendar.SECOND)
                + SystemSettingServiceConstant.DASH + calendar.get(Calendar.MILLISECOND);
        TraceLog.log(Log.INFO, "GPS_TIME", "logTime() " + strLogTimeType + "=" + currentTime);
    }

    /**
     * @brief Method to save Phone Repetition
     */
    public void setDisplayPhoneRepetition(int value) {
        entryLog();
        SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
        SharedPreferences.Editor editor = pref.edit();
        editor.putInt("DISPLAY_PHONE_REPETITION", value);
        editor.apply();
        exitLog();
    }

    /**
     * @brief Method to get the saved Phone Repetition value.
     */
    private int getDisplayPhoneRepetition() {
        SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
        int phoneRepetition = pref.getInt("DISPLAY_PHONE_REPETITION", SystemSettingServiceConstant.INVALID_INT_VALUE);
        return phoneRepetition;
    }

    /**
     * @brief Method to set gealocation cmd after reset.
     */
    private void sendGeolocationCmd() {
        entryLog();
        if (!mUtil.isPNetArchitecture()) {
            if (VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_CAN_NODE_35)
                    && VsmServiceInterfaceConstants.CommonProxy.PRESENT == getStatus(VsmServiceInterfaceConstants
                    .Kind.PROXI_GEOLOCATION)) {
                SharedPreferences pref = mContext.getSharedPreferences("system_setting", 0);
                int geolocationStatus = pref.getInt("GEOLOCATION_STATUS", VsmServiceInterfaceConstants.INVALID_VALUE);
                if (geolocationStatus == VsmServiceInterfaceConstants.INVALID_VALUE) {
                    boolean value = getGeoLocationStatusFromSharePref();
                    //Reset the count value again
                    mGeoLocationFetchCount = 0;
                    geolocationStatus = value ? VsmServiceInterfaceConstants.DEFAULT_SETTING_VALUE_TRUE : 0;
                    TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                            "sendGeolocationCmd SP has value : " + geolocationStatus);
                    setStatus(VsmServiceInterfaceConstants.Kind.GEOLOCATION, geolocationStatus);
                }
            } else {
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "sendGeolocationCmd proxy is not available");
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "Geolocation not required for PNet");
        }
        exitLog();
    }


    /**
     * @brief Method to show language popup based on selected locale.
     * @param settingId : kind value
     * @param mlocale : locale
     */

    private void showLangPopupBasedOnLocale(Locale mlocale, int settingId) {

        TraceLog.log(Log.INFO, "LANG_POP", "Selected language's Locale:- " + mlocale.toString());

        Configuration config = new Configuration(mContext.getResources().getConfiguration());
        config.setLocale(mlocale);


        String langTitle = mContext.createConfigurationContext(config)
                .getString(hmi.common.resources.R.string.vf_service_language_title);

        String langContent = mContext.createConfigurationContext(config)
                .getString(hmi.common.resources.R.string.vf_service_language_content);

        TraceLog.log(Log.INFO, "LANG_POP", "Language Popup Title:- "
                + langTitle + "Language Popup Content:- " + langContent);


        showPopup(SystemSettingServiceConstant.PopUpId.LANGUAGE,
                langTitle, langContent,
                SystemSettingServiceConstant.PopupType.TWO_BUTTON_POPUP, SystemSettingServiceConstant
                        .POPUP_PRIORITY_CAT_3, SystemSettingServiceConstant.POPUP_TIMEOUT, settingId);
    }

    /**
     * @return byte[] : current time
     * @brief : Method to get current time in byte
     */
    private byte[] getCurrentTimeInByte() {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SSM_GET_CURRENT_TIME_IN_BYTE);
        Calendar currentHuTime = Calendar.getInstance();
        int currentHuTimeYear = currentHuTime.get(Calendar.YEAR);
        if (currentHuTimeYear < SystemSettingServiceConstant.MIN_DEFAULT_YEAR) {
            setSystemTimeClock(currentHuTime, SystemSettingServiceConstant.TimeChangeReason.INVALID_YEAR, false);
        } else if (currentHuTimeYear > SystemSettingServiceConstant.MAX_DEFAULT_YEAR) {
            setSystemTimeClock(currentHuTime, SystemSettingServiceConstant.TimeChangeReason.INVALID_YEAR, false);
        } else {
            TraceLog.log(Log.INFO, "SystemSettings", "HU Time year : " + currentHuTimeYear);
        }
        TimeAndDateForWl timeAndDate = new TimeAndDateForWl(
                currentHuTime.get(Calendar.YEAR),
                (currentHuTime.get(Calendar.MONTH) + SystemSettingServiceConstant.INITIAL_VALUE_ONE),
                currentHuTime.get(Calendar.DATE), currentHuTime.get(Calendar.HOUR_OF_DAY),
                currentHuTime.get(Calendar.MINUTE));
        byte[] value = new byte[]{
                timeAndDate.getYear1(),
                timeAndDate.getYear2(),
                timeAndDate.getYear3(),
                timeAndDate.getYear4(),
                timeAndDate.getMonth1(),
                timeAndDate.getMonth2(),
                timeAndDate.getDay1(),
                timeAndDate.getDay2(),
                timeAndDate.getHour1(),
                timeAndDate.getHour2(),
                timeAndDate.getMinute1(),
                timeAndDate.getMinute2(),
        };
        TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                " getCurrentTimeInByte :: byte value : " + Arrays.toString(value));
        exitLog();
        return value;
    }
}
