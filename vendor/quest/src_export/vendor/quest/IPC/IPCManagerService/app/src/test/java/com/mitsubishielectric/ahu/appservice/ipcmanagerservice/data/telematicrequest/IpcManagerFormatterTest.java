package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.comfortseat.ComfortSeatServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Timer;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyCmdConstant;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyValueConstant;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.IpcServiceCpuComManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom.VCpuCommands;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.featureset.FeatureSetServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.personalaccount.PersonalAccountServiceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.preferancemanager.SharedPreferenceManager;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.setting.SystemSettingManager;
import com.mitsubishielectric.ahu.lib.featuresetserviceinterface.FeatureSet;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ISystemSettingServiceListener.class, Util.class, SharedPreferenceManager.class, PropertyCmdConstant.class, IpcServiceCpuComManager.class
        , ComfortSeatServiceManager.class})
public class IpcManagerFormatterTest {

    /**
     * Member variable to hold the instance of IpcManagerFormatter
     */
    IpcManagerFormatter mIpcManagerFormatter;

    /**
     * Member variable to hold the instance of TelematicSettingRequest
     */
    @Mock
    TelematicSettingRequest mTelematicsSettingRequest;

    @Mock
    IpcServiceCpuComManager ipcServiceCpuComManager;

    @Mock
    FeatureSetServiceManager mFeatureSetServiceManager;

    /**
     * Member variable to hold the instance of ComfortSeatServiceManager
     */
    @Mock
    ComfortSeatServiceManager mComfortSeatServiceManager;



    /**
     * Member variable to hold the instance of PersonalAccountServiceManager
     */
    @Mock
    PersonalAccountServiceManager mPersonalAccountServiceManager;

    /**
     * Member variable to hold the instance of SystemSettingManager
     */
    @Mock
    SystemSettingManager mSystemSettingManager;

    /**
     * Member variable to hold the instance of TelematicSettingReq
     */
    @Mock
    TelematicSettingReq mTelematicSettingReq;

    /**
     * Member variable to hold the instance of TelematicIpcSetting3Request
     */
    @Mock
    TelematicIpcSetting3Request mTelematicIpcSetting3Request;

    /**
     * Member variable to hold the instance of FeatureSetServiceManager
     */
    @Mock
    FeatureSetServiceManager featureSetServiceManager;
    /**
     * Member variable to hold the instance of PropertyValueConstant
     */
    @Mock
    PropertyValueConstant mPropertyValueConstant;

    /**
     * Member variable to hold the instance of Util
     */
    @Mock
    Util mUtil;

    /**
     * Member variable to hold the instance of VehicleCfgManager
     */
    @Mock
    VehicleCfgManager mVehicleCfgManager;

    /**
     * Member variable to hold the instance of LogUtility
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable to hold the instance of Context
     */
    @Mock
    Context mContext;

    /**
     * Member variable to hold the instance of Context
     */
    @Mock
    Timer mTimer;

    /**
     * Member variable to hold the instance of Properties
     */
    @Mock
    Map<Integer, Integer> mPropertyValueMap;

    /**
     * Member variable to hold the instance of kind
     */
    @Mock
    HashMap<Integer, Integer> mSubCmdMap;

    /**
     * Member variable to hold the instance of PropertyCmdConstant
     */
    @Mock
    PropertyCmdConstant mPropertyCmdConstant;

    /**
     * Member variable to hold the instance of LoggerInstance
     */
    @Mock
    LogUtility mLoggerInstance;


    /**
     * Member variable to hold the instance of SharedPreferenceManager
     */
    @Mock
    SharedPreferenceManager mPreferanceManager;

    /**
     * Member variable to hold the instance of IIpcFormatDataChangeNotify
     */
    @Mock
    IIpcFormatDataChangeNotify mListener;

    /**
     * Member variable to hold the instance of IIpcFormatDataChangeNotify
     */
    @Mock
    ArrayList<IIpcFormatDataChangeNotify> mCallbacks;

    /**
     * Member variable to hold the instance of Object
     */
    Object mVehiclePwrServiceListenerObject;

    /**
     * Member variable to hold the instance of Object
     */
    Object mHmiTimerObject;

    /**
     * Member variable to hold the instance of Object
     */
    Object mHmiSendOnlySignalTimerObject;

    /**
     * Member variable to hold the instance of Object
     */
    Object mHmiTimerWlObject;

    /**
     * Member variable to hold the instance of Object
     */
    Object mTelematicSetup2TimerObject;

    /**
     * Member variable to hold the instance of Object
     */
    Object mTelematicSetup4TimerObject;

    /**
     * Member variable to hold the instance of Object
     */
    Object mCyclicTimerObject;

    Object mTelematicSetup3TimerObject;

    String[] mVehicleModels;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(mUtil);

        PowerMockito.mockStatic(IpcServiceCpuComManager.class);
        when(IpcServiceCpuComManager.getInstance()).thenReturn(ipcServiceCpuComManager);

        PowerMockito.mockStatic(ComfortSeatServiceManager.class);
        when(ComfortSeatServiceManager.getInstance()).thenReturn(mComfortSeatServiceManager);


        when(mUtil.isVehicleDt25()).thenReturn(true);

        mPropertyValueConstant.setCanDbcValues();

        when(mPropertyValueConstant.getPropertyValue()).thenReturn(mPropertyValueMap);

        PowerMockito.mockStatic(SharedPreferenceManager.class);
        when(SharedPreferenceManager.getInstance(mContext)).thenReturn(mPreferanceManager);

        PowerMockito.mockStatic(PropertyCmdConstant.class);
        when(PropertyCmdConstant.getInstance()).thenReturn(mPropertyCmdConstant);

        when(mPropertyCmdConstant.getPropertyValue()).thenReturn(mSubCmdMap);

        mIpcManagerFormatter = new IpcManagerFormatter(mPropertyValueConstant);

        mVehiclePwrServiceListenerObject = setField("mVehiclePwrServiceListener");
        mHmiTimerObject = setField("mHmiTimer");
        mHmiSendOnlySignalTimerObject = setField("mHmiSendOnlySignalTimer");
        mHmiTimerWlObject = setField("mHmiTimerWl");
        mTelematicSetup2TimerObject = setField("mTelematicSetup2Timer");
        mTelematicSetup4TimerObject = setField("mTelematicSetup4Timer");
        mCyclicTimerObject = setField("mCyclicTimer");
        mTelematicSetup3TimerObject = setField("mTelematicSetup3Timer");

        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.LIST_DATA_KIND);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.setInternalState(mIpcManagerFormatter, "mLoggerInstance", mLoggerInstance);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPreferanceManager", mPreferanceManager);


        mCallbacks = new ArrayList<>();

         mVehicleModels = new String[]{IpcServiceManagerConstants.VehicleModel.BEV,
                IpcServiceManagerConstants.VehicleModel.DUCATO,
                IpcServiceManagerConstants.VehicleModel.TIPO,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_363,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_376,
                IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA,
                IpcServiceManagerConstants.VehicleModel.TORO_MCA,
                IpcServiceManagerConstants.VehicleModel.RENEGADE,
                IpcServiceManagerConstants.VehicleModel.CHEROKEE,
                IpcServiceManagerConstants.VehicleModel.MX,
                IpcServiceManagerConstants.VehicleModel.DUV598,
                IpcServiceManagerConstants.VehicleModel.PROMASTER,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25,
                IpcServiceManagerConstants.VehicleModel.INVALID
        };
        setMap();
    }

    private void setMap() {
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_DISTANCE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_SETTING)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_TEMPERATURE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LANGUAGE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TIME_FORMAT_12_24)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.EASY_EXIT_D)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HP_UNITS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HSW_TLM)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HWA_WHL_VIB)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MOTORIZED_BELT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.NAVIGATION_REPETITION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.NIGHT_VISION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PRIVACY_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PROXIMITY_WU)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PAM_ALERT_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.STEER_FEEL)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_DELAY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SVC_GUIDELINES)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.THEFT_ALARM_NOTIFICATION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TIRE_FILL_ALERT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TORQUE_UNIT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TRAIL_NAME)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.VIRTUAL_WALL)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_PRESSURE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUTO_ON_COMFORT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_LEVEL)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HEATED_SEAT_FL_STATUS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HEATED_SEAT_FR_STATUS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.VENTED_SEAT_FL_STATUS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.VENTED_SEAT_FR_STATUS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HEATED_STEERING_WHEEL_STATUS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MIRROR_AUTO_FOLD)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.E_SAVE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_INTELLIGENT_SPEED_LIMITER)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.WIFI)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FL_HS_TLM)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FL_HS_TLM)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FR_HS_TLM)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FL_VS_TLM)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FR_VS_TLM)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.EC_MIRROR_STATUS)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.CALL_ACTION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.CALL_REQUEST)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FOA_ALERT_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PWRLEV)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SPAAK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.POWER_SIDE_STEP)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.STATIC_GRID)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NAME)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TRAILER_NUMBER)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR3)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR4)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MONTH1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MONTH2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DAY1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DAY2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HOUR1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HOUR2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MINUTE1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MINUTE2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_KPH)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TSI_OFFSET_MPH)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_TYPE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_SERVICE_MODE)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.TURN_SIGNAL_VIEW)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.FUEL_SAVER_DISP)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT)).thenReturn(0);

        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK)).thenReturn(0)

        ;
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SDW_CHIME_VOLUME)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.AUDIO_REPETITION)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO)).thenReturn(0);


        when(mPropertyValueMap.get(IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.IPCPROGRAMMED)).thenReturn(0);



        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);

    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField(String field) throws Exception {
        Field privateField = mIpcManagerFormatter.getClass().getDeclaredField(field);
        privateField.setAccessible(true);
        return privateField.get(mIpcManagerFormatter);
    }

    /**
     * @brief Method to check notifyAppStart.
     */
    @Test
    public void test_notifyAppStart() throws Exception {
        when(mPreferanceManager.isStoredValuePresent()).thenReturn(true);
        Whitebox.invokeMethod(mVehiclePwrServiceListenerObject, "notifyAppStart");
    }

    /**
     * @brief Method to check notifyAppRestart.
     */
    @Test
    public void test_notifyAppRestart() throws Exception {
        when(mPreferanceManager.isStoredValuePresent()).thenReturn(true);
        Whitebox.invokeMethod(mVehiclePwrServiceListenerObject, "notifyAppRestart");
    }

    /**
     * @brief Method to check notifyAppStop.
     */
    @Test
    public void test_notifyAppStop() throws Exception {
        when(mPreferanceManager.isStoredValuePresent()).thenReturn(true);
        Whitebox.invokeMethod(mVehiclePwrServiceListenerObject, "notifyAppStop");
    }

    /**
     * @brief Method to check notifyAppResume.
     */
    @Test
    public void test_notifyAppResume() throws Exception {
        Whitebox.invokeMethod(mVehiclePwrServiceListenerObject, "notifyAppResume");
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmHmiTimer() throws Exception {
        Whitebox.invokeMethod(mHmiTimerObject, "onTimerStopped");
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
        mPropertyValueMap.put((int) IpcManagerConstants.DEFAULT_VALUE, (int) IpcManagerConstants.DEFAULT_VALUE);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.invokeMethod(mHmiTimerObject, "onTimerStopped");
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmHmiSendOnlySignalTimer() throws Exception {
        Whitebox.invokeMethod(mHmiSendOnlySignalTimerObject, "onTimerStopped");
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
        mPropertyValueMap.put((int) IpcManagerConstants.DEFAULT_VALUE, (int) IpcManagerConstants.DEFAULT_VALUE);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.invokeMethod(mHmiSendOnlySignalTimerObject, "onTimerStopped");
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmHmiTimerWl() throws Exception {
        Whitebox.invokeMethod(mHmiTimerWlObject, "onTimerStopped");
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
        mPropertyValueMap.put((int) IpcManagerConstants.DEFAULT_VALUE, (int) IpcManagerConstants.DEFAULT_VALUE);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.invokeMethod(mHmiTimerWlObject, "onTimerStopped");
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmHmiTimerWl_notDT25() {
        when(mUtil.isVehicleDt25()).thenReturn(false);
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmTelematicSetup2Timer() throws Exception {
        Whitebox.invokeMethod(mTelematicSetup2TimerObject, "onTimerStopped");
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
        mPropertyValueMap.put((int) IpcManagerConstants.DEFAULT_VALUE, (int) IpcManagerConstants.DEFAULT_VALUE);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.invokeMethod(mTelematicSetup2TimerObject, "onTimerStopped");
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmTelematicSetup4Timer() throws Exception {
        Whitebox.invokeMethod(mTelematicSetup4TimerObject, "onTimerStopped");
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
        mPropertyValueMap.put((int) IpcManagerConstants.DEFAULT_VALUE, (int) IpcManagerConstants.DEFAULT_VALUE);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.invokeMethod(mTelematicSetup4TimerObject, "onTimerStopped");
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmCyclicTimer() throws Exception {
        Whitebox.invokeMethod(mCyclicTimerObject, "onTimerStopped");
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
        Whitebox.invokeMethod(mCyclicTimerObject, "onTimerStopped");
    }

    /**
     * @brief Method to check onTimerStopped.
     */
    @Test
    public void test_onTimerStoppedmTelematicSetup3Timer() throws Exception {
        Whitebox.invokeMethod(mTelematicSetup3TimerObject, "onTimerStopped");
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicKind", IpcManagerConstants.DEFAULT_VALUE);
        Whitebox.invokeMethod(mTelematicSetup3TimerObject, "onTimerStopped");
    }

    /**
     * @brief Method to check setContext.
     */
    @Test
    public void test_setContext() {
        mIpcManagerFormatter.setContext(mContext);
    }

    /**
     * @brief Method to check getTelemticSettingReq.
     */
    @Test
    public void test_getTelemticSettingReq() {
        mIpcManagerFormatter.getTelemticSettingReq();
    }

    /**
     * @brief Method to check subscribeIpcFormatterListener.
     */
    @Test
    public void test_subscribeIpcFormatterListener() {
        mIpcManagerFormatter.subscribeIpcFormatterListener(mListener);
    }

    /**
     * @brief Method to check subscribeIpcFormatterListener.
     */
    @Test
    public void test_subscribeIpcFormatterListener_null() {
        mIpcManagerFormatter.subscribeIpcFormatterListener(null);
    }

    /**
     * @brief Method to check unsubscribeIpcFormatterListener.
     */
    @Test
    public void test_unsubscribeIpcFormatterListener() {
        mIpcManagerFormatter.unsubscribeIpcFormatterListener(mListener);
    }

    /**
     * @brief Method to check unsubscribeIpcFormatterListener.
     */
    @Test
    public void test_unsubscribeIpcFormatterListener_null() {
        mIpcManagerFormatter.unsubscribeIpcFormatterListener(null);
    }

    /**
     * @brief Method to check notifyStatus.
     */
    @Test
    public void test_notifyStatus() {
        mIpcManagerFormatter.notifyStatus(0);
    }

    /**
     * @brief Method to check notifyNavigationStatus.
     */
    @Test
    public void test_notifyNavigationStatus() {
        mIpcManagerFormatter.notifyNavigationStatus(true);
    }

    /**
     * @brief Method to check notifyWorkingStatus.
     */
    @Test
    public void test_notifyWorkingStatus() {
        mIpcManagerFormatter.notifyWorkingStatus(true);
    }

    /**
     * @brief Method to check setLastReqResult.
     */
    @Test
    public void test_setLastReqResult() {
        mIpcManagerFormatter.setLastReqResult(0);
    }

    /**
     * @brief Method to check notifyDisplayInfo.
     */
    @Test
    public void test_notifyDisplayInfo() {
        byte[] data = new byte[7];
        mIpcManagerFormatter.notifyDisplayInfo(data);
    }

    /**
     * @brief Method to check startTimer.
     */
    @Test
    public void test_startTimer() {
        mIpcManagerFormatter.startTimer();
    }


    /**
     * @brief Method to check notifyAllData.
     */
    @Test
    public void test_notifyAllData() {
        int[] kinds = {IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS_WL,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING3_STATUS,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING4_STATUS,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING2_STATUS_WL23,
                IpcManagerConstants.IpcCpuComKindConstants.IPC_VEHICLE_SETTING_STATUS,
        };
        byte[] data = new byte[100];
        when(mUtil.getIsSendRequestAfterIgnOn()).thenReturn(true);
        when(mUtil.getIsSendRequest3AfterIgnOn()).thenReturn(true);
        when(mUtil.getIsSendRequest4AfterIgnOn()).thenReturn(true);
        when(mUtil.getIsSendRequest4AfterIgnOn()).thenReturn(true);
        when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.RENEGADE);
        when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.TIPO);
        when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.BEV);
        when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUCATO);
        when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.RENEGADE_MCA);
        when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.DUV598);
        when(mUtil.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.PROMASTER);
        when(mUtil.isValidVehicleModelForDrl()).thenReturn(true);
        for (int kind : kinds) {
            when(mUtil.checkForValidValue(data, kind)).thenReturn(true);
            mIpcManagerFormatter.notifyAllData(kind, data);

        }
    }

    /**
     * @brief Method to check setTelematicSettingStatusRequest.
     */
    @Test
    public void test_setTelematicSettingStatusRequest()throws Exception {
        TelematicSettingRequest telematicSettingReq =mock(TelematicSettingRequest.class);
        when(telematicSettingReq.getTelematicData()).thenReturn(new byte[200]);
        when(telematicSettingReq.getRequestType()).thenReturn(IpcManagerConstants.RequestType.TELEMATIC_REQ_1);

        for (String vehiclemodel : mVehicleModels) {
            when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            when(mUtil.isValidForRequestedCarline(VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ,vehiclemodel)).thenReturn(true);
            when(mUtil.getIsTelematicAckReceived()).thenReturn(true);
            when(mUtil.isValidVehicleModelForDrl()).thenReturn(true);
            when(mUtil.isVehicleMx()).thenReturn(false);
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);
        }
    }

    @Test
    public void test_setTelematicSettingStatusRequest_else()throws Exception {
        TelematicSettingRequest telematicSettingReq =mock(TelematicSettingRequest.class);
        when(telematicSettingReq.getTelematicData()).thenReturn(new byte[100]);
        when(telematicSettingReq.getRequestType()).thenReturn(IpcManagerConstants.RequestType.TELEMATIC_REQ_2);

        for (String vehiclemodel : mVehicleModels) {
            when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            when(mUtil.isValidForRequestedCarline(VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ,vehiclemodel)).thenReturn(true);
            when(mUtil.getIsTelematicAckReceived()).thenReturn(true).thenReturn(false);
            when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(new int[]{1, 2, 3, 4, 5});


            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);

        }
    }


    @Test
    public void test_setTelematicSettingStatusRequest_else1()throws Exception {
        TelematicSettingRequest telematicSettingReq =mock(TelematicSettingRequest.class);
        when(telematicSettingReq.getTelematicData()).thenReturn(new byte[]{1,2,3,4,5,6});
        when(telematicSettingReq.getRequestType()).thenReturn(IpcManagerConstants.RequestType.TELEMATIC_REQ_3);

        for (String vehiclemodel : mVehicleModels) {
            when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            when(mUtil.isValidForRequestedCarline(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ,vehiclemodel)).thenReturn(true);
            when(mUtil.getIsTelematicAckReceived()).thenReturn(true).thenReturn(false);
            when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(new int[]{1, 2, 3, 4, 5});
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);

        }
    }


    @Test
    public void test_setTelematicSettingStatusRequest_else2()throws Exception {
        TelematicSettingRequest telematicSettingReq =mock(TelematicSettingRequest.class);
        when(telematicSettingReq.getTelematicData()).thenReturn(new byte[]{1,2,3,4,5,6});
        when(telematicSettingReq.getRequestType()).thenReturn(IpcManagerConstants.RequestType.TELEMATIC_REQ_4);
        for (String vehiclemodel : mVehicleModels) {
            when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            when(mUtil.isValidForRequestedCarline(VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ,vehiclemodel)).thenReturn(true);
            when(mUtil.getIsTelematicAckReceived()).thenReturn(true).thenReturn(false);
            when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(new int[]{1, 2, 3, 4, 5});
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);

        }
    }

    @Test
    public void test_setTelematicSettingStatusRequest_else3()throws Exception {
        TelematicSettingRequest telematicSettingReq =mock(TelematicSettingRequest.class);
        when(telematicSettingReq.getTelematicData()).thenReturn(new byte[]{1,2,3,4,5,6});
        when(telematicSettingReq.getRequestType()).thenReturn(IpcManagerConstants.RequestType.TELEMATIC_FD_1);
        for (String vehiclemodel : mVehicleModels) {
            when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            when(mUtil.isValidForRequestedCarline(VCpuCommands.SUBCMD_TELEMATIC_FD_1,vehiclemodel)).thenReturn(true);
            when(mUtil.getIsTelematicAckReceived()).thenReturn(true).thenReturn(false);
            when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(new int[]{1, 2, 3, 4, 5});
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);

        }
    }

    @Test
    public void test_setTelematicSettingStatusRequest_else4()throws Exception {
        TelematicSettingRequest telematicSettingReq =mock(TelematicSettingRequest.class);
        when(telematicSettingReq.getTelematicData()).thenReturn(new byte[]{1,2,3,4,5,6});
        when(telematicSettingReq.getRequestType()).thenReturn(6);
            mIpcManagerFormatter.setTelematicSettingStatusRequest(telematicSettingReq);


    }

    /**
     * @brief Method to check sendTelematicSettingRequest with no parameters.
     */
    @Test
    public void test_sendTelematicSettingRequestNoparameters() throws Exception {
        when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(new int[]{1, 2, 3, 4, 5});
        String vehiclemodel[] = {IpcServiceManagerConstants.VehicleModel.MX, IpcServiceManagerConstants.VehicleModel.RENEGADE, IpcServiceManagerConstants.VehicleModel.TORO_MCA, IpcServiceManagerConstants.VehicleModel.DUV598, IpcServiceManagerConstants.VehicleModel.CHEROKEE, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25};
        for (String i : vehiclemodel) {
            when(mUtil.getVehicleModelName()).thenReturn(i);
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSettingRequest");

        }
        int kinds[] = {IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                IpcManagerConstants.Kind.LANGUAGE,
                IpcManagerConstants.Kind.NIGHT_VISION,
        };
        for (int j : kinds) {
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSettingRequest", j, 1);

        }

    }

    /**
     * @brief Method to check sendTelematicSettingRequest.
     */
    @Test
    public void test_sendTelematicSettingRequest() throws Exception {
        when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(new int[]{1, 2, 3, 4, 5});
        String vehiclemodel[] = {IpcServiceManagerConstants.VehicleModel.MX, IpcServiceManagerConstants.VehicleModel.RENEGADE, IpcServiceManagerConstants.VehicleModel.TORO_MCA, IpcServiceManagerConstants.VehicleModel.DUV598, IpcServiceManagerConstants.VehicleModel.CHEROKEE, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25};
        for (String i : vehiclemodel) {
            when(mUtil.getVehicleModelName()).thenReturn(i);
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSettingRequest", 1, 1);

        }
        int kinds[] = {IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                IpcManagerConstants.Kind.LANGUAGE,
                IpcManagerConstants.Kind.NIGHT_VISION,
        };
        for (int j : kinds) {
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSettingRequest", j, 1);

        }

    }


    /**
     * @brief Method to check sendTelematicSettingRequestWL.
     */

    @Test
    public void test_sendTelematicSettingRequestWL() throws Exception {
        when(mUtil.isVehicleCherokee()).thenReturn(true).thenReturn(false);
        when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(new int[]{1, 2, 3, 4, 5});
        String vehiclemodel[] = {IpcServiceManagerConstants.VehicleModel.MX, IpcServiceManagerConstants.VehicleModel.RENEGADE, IpcServiceManagerConstants.VehicleModel.TORO_MCA, IpcServiceManagerConstants.VehicleModel.DUV598, IpcServiceManagerConstants.VehicleModel.CHEROKEE, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25};
        for (String i : vehiclemodel) {
            when(mUtil.getVehicleModelName()).thenReturn(i);
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSettingRequestWl", 1, 1);

        }
        int kinds[] = {IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,
                IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                IpcManagerConstants.Kind.LANGUAGE,
                IpcManagerConstants.Kind.NIGHT_VISION,
        };
        for (int j : kinds) {
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSettingRequestWl", j, 1);

        }

    }

    /**
     * @brief Method to check notifyTelematicSetupChange.
     */
    @Test
    public void test_notifyTelematicSetupChange() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "notifyTelematicSetupChange", 1, 1, 1);
    }

    /**
     * @brief Method to check notifyTelematicSetupChange.
     */
    @Test
    public void test_notifyTelematicSetupChange_else() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "notifyTelematicSetupChange", 100, 1, 1);
    }

    /**
     * @brief Method to check getDrlEnableProxiValue.
     */
    @Test
    public void test_getDrlEnableProxiValue() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "getDrlEnableProxiValue");
    }

    /**
     * @brief Method to check resetTelematicSetting4Timer.
     */
    @Test
    public void test_resetTelematicSetting4Timer() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "resetTelematicSetting4Timer");
    }

    /**
     * @brief Method to check resetTelematicSetting3Timer.
     */
    @Test
    public void test_resetTelematicSetting3Timer() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "resetTelematicSetting3Timer");
    }

    /**
     * @brief Method to check resetTelematicSetting2Timer.
     */
    @Test
    public void test_resetTelematicSetting2Timer() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "resetTelematicSetting2Timer");
    }

    /**
     * @brief Method to check resetTimer.
     */
    @Test
    public void test_resetTimer() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "resetTimer");
    }

    /**
     * @brief Method to check showSettingErrorPopup.
     */
    @Test
    public void test_showSettingErrorPopup() throws Exception {
        Whitebox.invokeMethod(mIpcManagerFormatter, "showSettingErrorPopup", 1);
    }

    /**
     * @brief Method to check setDefaultValuesForDrlEnable.
     */
    @Test
    public void test_setDefaultValuesForDrlEnable() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mUtil", mUtil);
        when(mUtil.isValidVehicleModelForDrl()).thenReturn(true);
        Whitebox.invokeMethod(mIpcManagerFormatter, "setDefaultValuesForDrlEnable");
    }


    /**
     * @brief Method to check setSettingCommandWl.
     */
    @Test
    public void test_setSettingCommand() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mIsFirstResponseRec", true);
        Whitebox.invokeMethod(mIpcManagerFormatter, "setSettingCommand",(new byte[50]));
    }
    /**
     * @brief Method to check setSettingCommandWl.
     */
    @Test
    public void test_setSettingCommandWl() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mIsFirstResponseRec", true);
        Whitebox.invokeMethod(mIpcManagerFormatter, "setSettingCommandWl", 1, (new byte[100]), 1);
    }

    /**
     * @brief Method to check sendTelematicFD1.
     */
    @Test
    public void test_sendTelematicFD1() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mSystemSettingManager", mSystemSettingManager);
        byte[] systemSettingsFeatureValues = {1, 7, 0, 1, 2, 0, 2, 3, 1, 6, 3, 2};
        when(mSystemSettingManager.getSystemSettingsFeatureValues(IpcManagerConstants.Kind.TIME_AND_DATE)).thenReturn(systemSettingsFeatureValues);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicFD1", 1, 1);
    }

    /**
     * @brief Method to check loadStoredValue.
     */
    @Test
    public void test_loadStoredValue() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mPreferanceManager", mPreferanceManager);
        Whitebox.setInternalState(mIpcManagerFormatter, "mLoggerInstance", mLoggerInstance);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        when(mPreferanceManager.isStoredValuePresent()).thenReturn(true);
        Whitebox.invokeMethod(mIpcManagerFormatter, "loadStoredValue");
    }

    /**
     * @brief Method to check sendTelematicSetting2Request.
     */
    @Test
    public void test_sendTelematicSetting2Request() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mUtil", mUtil);
        when(mUtil.getIsTelematicAckReceived()).thenReturn(true).thenReturn(false);
        when(mUtil.isSendOnlySignal(1)).thenReturn(true);
        String vehiclemodel[] = {IpcServiceManagerConstants.VehicleModel.MX, IpcServiceManagerConstants.VehicleModel.RENEGADE, IpcServiceManagerConstants.VehicleModel.TORO_MCA, IpcServiceManagerConstants.VehicleModel.DUV598, IpcServiceManagerConstants.VehicleModel.CHEROKEE, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25};
        for (String i : vehiclemodel) {
            when(mUtil.getVehicleModelName()).thenReturn(i);
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSetting2Request", 1, 1);

        }
    }

    /**
     * @brief Method to check sendTelematicSetting2Request.
     */
    @Test
    public void test_sendTelematicSetting2Requestnoparameters() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mUtil", mUtil);
        when(mUtil.getIsTelematicAckReceived()).thenReturn(true).thenReturn(false);
        when(mUtil.isSendOnlySignal(1)).thenReturn(true);
        String vehiclemodel[] = {IpcServiceManagerConstants.VehicleModel.MX, IpcServiceManagerConstants.VehicleModel.RENEGADE, IpcServiceManagerConstants.VehicleModel.TORO_MCA, IpcServiceManagerConstants.VehicleModel.DUV598, IpcServiceManagerConstants.VehicleModel.CHEROKEE, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25};
        for (String i : vehiclemodel) {
            when(mUtil.getVehicleModelName()).thenReturn(i);
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSetting2Request");

        }
    }

    /**
     * @brief Method to check setTelematicSettingStatusByteRequest.
     */
    @Test
    public void test_setTelematicSettingStatusByteRequest() throws Exception {
        int signaltype = 2604;
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicIpcSetting3Request", mTelematicIpcSetting3Request);
        when(mTelematicsSettingRequest.getRequestType()).thenReturn(5);
        when(mUtil.getIsVehicleSettingsProcessing()).thenReturn(false);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);when(mPropertyValueMap.isEmpty()).thenReturn(false);
        for (String vehiclemodel : mVehicleModels) {when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            when(mUtil.isValidForRequestedCarline(VCpuCommands.SUBCMD_TELEMATIC_FD_1, vehiclemodel)).thenReturn(true);
            Whitebox.invokeMethod(mIpcManagerFormatter, "setTelematicSettingStatusByteRequest", signaltype, mTelematicsSettingRequest);

        }

    }

    @Test
    public void test_setTelematicSettingStatusByteRequest_else() throws Exception {
        int signaltype=2604;
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);

        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicIpcSetting3Request", mTelematicIpcSetting3Request);
        when(mTelematicsSettingRequest.getRequestType()).thenReturn(5).thenReturn(6);
        when(mUtil.getIsVehicleSettingsProcessing()).thenReturn(true);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        when(mPropertyValueMap.isEmpty()).thenReturn(true);
        for (String  vehiclemodel: mVehicleModels) {
            when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            when(mUtil.isValidForRequestedCarline(VCpuCommands.SUBCMD_TELEMATIC_FD_1, vehiclemodel)).thenReturn(false);
            Whitebox.invokeMethod(mIpcManagerFormatter, "setTelematicSettingStatusByteRequest", signaltype, mTelematicsSettingRequest);

        }

    }

    /**
     * @brief Method to check sendTelematicSetting3Request1.
     */
    @Test
    public void test_sendTelematicSetting3Request1() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicIpcSetting3Request", mTelematicIpcSetting3Request);
        Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSetting3Request");
    }

    /**
     * @brief Method to check sendTelematicSetting3Request1.
     */
    @Test
    public void test_sendTelematicSetting3Request() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mTelematicIpcSetting3Request", mTelematicIpcSetting3Request);
        when(mUtil.getIsTelematicAckReceived()).thenReturn(true);
        Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSetting3Request", 1, 1);
    }

    /**
     * @brief Method to check sendTelematicSetting3Request1.
     */
    @Test
    public void test_sendTelematicSetting3Request_else() throws Exception {
        when(mUtil.getIsTelematicAckReceived()).thenReturn(false);
        Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSetting3Request", 1, 1);
    }

    /**
     * @brief Method to check sendTelematicSetting3Request1.
     */
    @Test
    public void test_updateTelematicDataWl() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        Whitebox.setInternalState(mIpcManagerFormatter, "mIsDayTimeRunningLightAvailable", true);
        when(mUtil.isValidVehicleModelForDrl()).thenReturn(true);
        when(mUtil.isVehicleMx()).thenReturn(true);
        Whitebox.invokeMethod(mIpcManagerFormatter, "updateTelematicDataWl",new byte[100]);
    }

    /**
     * @brief Method to check saveDataToPreference.
     */
    @Test
    public void test_saveDataToPreference() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mPreferanceManager", mPreferanceManager);
        Whitebox.setInternalState(mIpcManagerFormatter, "mLoggerInstance", mLoggerInstance);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
        when(mPreferanceManager.isStoredValuePresent()).thenReturn(true);
        Whitebox.invokeMethod(mIpcManagerFormatter, "saveDataToPreference");
    }

    /**
     * @brief Method to check sendTelematicRequestDT25.
     */
    @Test
    public void test_sendTelematicRequestDT25() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mSystemSettingManager", mSystemSettingManager);
        byte[] systemSettingsFeatureValues = {1, 7, 0, 1, 2, 0, 2, 3, 1, 6, 3, 2};
        when(mSystemSettingManager.getSystemSettingsFeatureValues(IpcManagerConstants.Kind.TIME_AND_DATE)).thenReturn(systemSettingsFeatureValues);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR3)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.YEAR4)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MONTH1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MONTH2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DAY1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.DAY2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HOUR1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.HOUR2)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MINUTE1)).thenReturn(0);
        when(mPropertyValueMap.get(IpcManagerConstants.Kind.MINUTE2)).thenReturn(0);
        Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);

        Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicRequestDT25");
    }

    /**
     * @brief Method to check getIpcVehicleSetup3ResPos.
     */
    @Test
    public void test_getIpcVehicleSetup3ResPos() throws Exception {
        int numbers[] = {229, 4, 226, 143, 146, 148, 233, 1350, 1351, 1418, -1};
        for (int i : numbers) {
            Whitebox.invokeMethod(mIpcManagerFormatter, "getIpcVehicleSetup3ResPos", i);
        }
    }

    /**
     * @brief Method to check setSetting3Command.
     */
    @Test
    public void test_setSetting3Command() throws Exception {
        byte numbers[] = {1, 1, 1, 1, 4, 5, 6, 7, 8, 9, 10};
        for (int i = 0; i <= 10; i++) {
            Whitebox.invokeMethod(mIpcManagerFormatter, "setSetting3Command", 3, numbers, 1);
        }
    }


    /**
     * @brief Method to check setSetting3Command.
     */
    @Test
    public void test_setSetting3Command4() throws Exception {
        byte numbers[] = {1, 1, 1, 1, 4, 5, 6, 7, 8, 9, 10};
        for (int i = 0; i <= 10; i++) {

            when(mPropertyValueMap.get(IpcManagerConstants.Kind.BRAKES_HOLD_N_GO)).thenReturn(0);
            Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
            Whitebox.invokeMethod(mIpcManagerFormatter, "setSetting3Command", 4, numbers, 1);
        }
    }


    /**
     * @brief Method to check setSetting3Command.
     */
    @Test
    public void test_updateTelematicDataDt25_A7() throws Exception {
            when(featureSetServiceManager.isFeatureAvailable(
                    FeatureSet.FEATURE_VEHICLE_DAYTIME_RUNNING_LIGHTS.getFeatureId())).thenReturn(true);
            when(mUtil.isValidVehicleModelForDrl()).thenReturn(true);
            Whitebox.invokeMethod(mIpcManagerFormatter, "updateTelematicDataDt25_A7",new byte[100]  , 1);
    }
    /**
     * @brief Method to check setSetting3Command1.
     */
    @Test
    public void test_setSetting3Command1() throws Exception {

        byte numbers[] = {4,4,4,4,4,5,6,7,8,9,10};

        for(int i=0;i<=10;i++) {
            when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)).thenReturn(0);
            Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
            Whitebox.invokeMethod(mIpcManagerFormatter, "setSetting3Command", 3, numbers, 1);
        }
    }



        @Test
        public void test_setSetting4Command () throws Exception {
            byte numbers[] = {4, 4, 4, 4, 4, 5, 6, 7, 8, 9, 10};

            for (int i = 0; i <= 10; i++) {
                when(mPropertyValueMap.get(IpcManagerConstants.Kind.UNITS_SPEED)).thenReturn(0);
                Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
                Whitebox.invokeMethod(mIpcManagerFormatter, "setSetting4Command", numbers);

            }

        }
        /**
         * @brief Method to check getIpcVehicleSetup2ResPos.
         */
        @Test
        public void test_getIpcVehicleSetup2ResPos () throws Exception {
            int numbers[] = {31, 21, 12, 70, 71, 5, 97, 98, 290, 74, 1312, 1313, 1314, 1321, 1419, 1341, 1347, 43, 79, 25, 2060, -1};
            for (int i : numbers) {
                Whitebox.invokeMethod(mIpcManagerFormatter, "getIpcVehicleSetup2ResPos", i);
            }
        }

        /**
         * @brief Method to check getSendOnlySignalValues.
         */
        @Test
        public void test_getSendOnlySignalValues () throws Exception {
            String vehiclemodel[] = {IpcServiceManagerConstants.VehicleModel.MX, IpcServiceManagerConstants.VehicleModel.RENEGADE, IpcServiceManagerConstants.VehicleModel.TORO_MCA, IpcServiceManagerConstants.VehicleModel.DUV598, IpcServiceManagerConstants.VehicleModel.CHEROKEE, IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25};
            Whitebox.setInternalState(mIpcManagerFormatter, "mComfortSeatServiceManager", mComfortSeatServiceManager);
            Whitebox.setInternalState(mIpcManagerFormatter, "mPersonalAccountServiceManager", mPersonalAccountServiceManager);
            Whitebox.setInternalState(mIpcManagerFormatter, "mSystemSettingManager", mSystemSettingManager);
            byte[] systemSettingsFeatureValues = {1, 7, 0, 1, 2, 0, 2, 3, 1, 6, 3, 2};
            when(mSystemSettingManager.getSystemSettingsFeatureValues(IpcManagerConstants.Kind.TIME_AND_DATE)).thenReturn(systemSettingsFeatureValues);
            int numbers[] = {1328, 1330, 1334, 1329, 1331, 171, 1324};
            when(mComfortSeatServiceManager.getComfortSeatFeatureValues()).thenReturn(numbers);
            for (String i : vehiclemodel) {
                Whitebox.invokeMethod(mIpcManagerFormatter, "getSendOnlySignalValues", 1, i);
            }
        }

    /**
     * @brief Method to check getPreviousTelematicRequest.
     */
        @Test
        public void test_getPreviousTelematicRequest () throws Exception {

            Whitebox.invokeMethod(mIpcManagerFormatter, "getPreviousTelematicRequest");

        }
        /**
         * @brief Method to check setSendOnlySignalValue.
         */
        @Test
        public void test_setSendOnlySignalValue () throws Exception {
            Whitebox.invokeMethod(mIpcManagerFormatter, "setSendOnlySignalValue", 171, 1);
        }

        /**
         * @brief Method to check setSendOnlySignalValue.
         */
        @Test
        public void test_setSendOnlySignalValue_else () throws Exception {
            Whitebox.invokeMethod(mIpcManagerFormatter, "setSendOnlySignalValue", 172, 1);
        }

        /**
         * @brief Method to check sendTelematicSetting4Request.
         */
        @Test
        public void test_sendTelematicSetting4Request () throws Exception {
            Whitebox.setInternalState(mIpcManagerFormatter, "mPropertyValueMap", mPropertyValueMap);
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSetting4Request", 172, 1);
        }

        /**
         * @brief Method to check sendTelematicSetting4Request.
         */
        @Test
        public void test_sendTelematicSetting4Request_else () throws Exception {
            Whitebox.setInternalState(mIpcManagerFormatter, "mUtil", mUtil);
            when(mUtil.getIsTelematicAckReceived()).thenReturn(true);
            Whitebox.invokeMethod(mIpcManagerFormatter, "sendTelematicSetting4Request", 172, 1);
        }

        /**
         * @brief Method to check updateTelematicData.
         */
        @Test
        public void test_updateTelematicData () throws Exception {
            byte[] data = new byte[]{(byte) 0xe0, 0x4f, (byte) 0xd0,
                    0x20, (byte) 0xea, 0x3a, 0x69, 0x10, (byte) 0xa2, (byte) 0xd8, 0x08, 0x00, 0x2b,
                    0x30, 0x30, (byte) 0x9d};
            Whitebox.setInternalState(mIpcManagerFormatter,"mIsDayTimeRunningLightAvailable",true);
        mPropertyValueMap.put((int) IpcManagerConstants.DEFAULT_VALUE, (int) IpcManagerConstants.DEFAULT_VALUE);

         Whitebox.setInternalState(mIpcManagerFormatter, "mUtil", mUtil);
            when(mUtil.isValidVehicleModelForDrl()).thenReturn(true);
            when(mUtil.isVehicleMx()).thenReturn(true);
            Whitebox.invokeMethod(mIpcManagerFormatter, "processCommand2BasedOnIgnValueDt25", 1, data);
        }

        /**
         * @brief Method to check updateTelematicDataDt25_B5D5.
         */
        @Test
        public void test_updateTelematicDataDt25_B5D5 () throws Exception {

        byte[] data = new byte[]{(byte) 0xe0, 0x4f, (byte) 0xd0,
                0x20, (byte) 0xea, 0x3a, 0x69, 0x10, (byte) 0xa2, (byte) 0xd8, 0x08, 0x00, 0x2b,
                0x30, 0x30, (byte) 0x9d};
        Whitebox.invokeMethod(mIpcManagerFormatter, "updateTelematicDataDt25_B5D5", data, 1);
    }

        /**
         * @brief Method to check updateTelematicDataDt25_B5D5.
         */
        @Test
        public void test_updateTelematicDataDt25_B5D5_else () throws Exception {
            byte[] data = new byte[]{(byte) 0xe0, 0x4f, (byte) 0xd0,
                    0x20, (byte) 0xea, 0x3a, 0x69, 0x10, (byte) 0xa2, (byte) 0xd8, 0x08, 0x00, 0x2b,
                    0x30, 0x30, (byte) 0x9d};
            Whitebox.setInternalState(mIpcManagerFormatter, "mUtil", mUtil);
            when(mUtil.getIsSendRequest2AfterIgnOn()).thenReturn(true);
            when(mUtil.checkForValidValue(data, 1)).thenReturn(true);
            when(mUtil.isValidKindForTelematicFD1(-1)).thenReturn(true);
            when(mUtil.getIsVehicleSettingsProcessing()).thenReturn(false);
            Whitebox.invokeMethod(mIpcManagerFormatter, "updateTelematicDataDt25_B5D5",  data,1);
        }




    /**
     * @brief Method to check processCommand2BasedOnIgnValue.
     */

    @Test
    public void test_processCommand2BasedOnIgnValue() throws Exception {
        byte[] data = new byte[]{(byte) 0xe0, 0x4f, (byte) 0xd0,
                0x20, (byte) 0xea, 0x3a, 0x69, 0x10, (byte) 0xa2, (byte) 0xd8, 0x08, 0x00, 0x2b,
                0x30, 0x30, (byte) 0x9d};
        for (String i : mVehicleModels) {
            when(mUtil.getVehicleModelName()).thenReturn(i);

        }
        when(mUtil.getIsSendRequest2AfterIgnOn()).thenReturn(true);
        when(mUtil.checkForValidValueForIpc2(data)).thenReturn(true);
        when(mUtil.isValidKindForTelematicFD1(-1)).thenReturn(true);
        when(mUtil.getIsVehicleSettingsProcessing()).thenReturn(false);

        Whitebox.invokeMethod(mIpcManagerFormatter, "processCommand2BasedOnIgnValue",1,data);


    }

    /**
     * @brief Method to check updateTelematicDataDt25_B5D5.
     */
    @Test
    public void test_updateTelematicDataDt25_B5D5_elsecase() throws Exception {
        byte[] data = new byte[]{(byte) 0xe0, 0x4f, (byte) 0xd0,
                0x20, (byte) 0xea, 0x3a, 0x69, 0x10, (byte) 0xa2, (byte) 0xd8, 0x08, 0x00, 0x2b,
                0x30, 0x30, (byte) 0x9d};
        Whitebox.setInternalState(mIpcManagerFormatter, "mUtil", mUtil);
        when(mUtil.getIsSendRequest2AfterIgnOn()).thenReturn(true);
        when(mUtil.checkForValidValue(data, 1)).thenReturn(false);
        when(mUtil.isValidKindForTelematicFD1(-1)).thenReturn(false);
        when(mUtil.getIsVehicleSettingsProcessing()).thenReturn(false);
        Whitebox.invokeMethod(mIpcManagerFormatter, "processCommand2BasedOnIgnValueDt25", 1, data);


    }

    /**
     * @brief Method to check loadStoredValue.
     */
    @Test
    public void test_loadStoredValue_null() throws Exception {
        Whitebox.setInternalState(mIpcManagerFormatter, "mPreferanceManager", (Object[]) null);
        Whitebox.setInternalState(mIpcManagerFormatter, "mContext", mContext);
        when(SharedPreferenceManager.getInstance(mContext)).thenReturn(mPreferanceManager);
        Whitebox.invokeMethod(mIpcManagerFormatter, "loadStoredValue");
    }

    /**
     * @brief Method to check setContext.
     */
    @Test
    public void test_setStatus() {
        String[] vehicleModels = {IpcServiceManagerConstants.VehicleModel.BEV,
                IpcServiceManagerConstants.VehicleModel.MX,
                IpcServiceManagerConstants.VehicleModel.TORO_MCA,
                IpcServiceManagerConstants.VehicleModel.RENEGADE,
                IpcServiceManagerConstants.VehicleModel.DUCATO,
                IpcServiceManagerConstants.VehicleModel.TIPO,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_363,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_376,
                IpcServiceManagerConstants.VehicleModel.DUV598,
                IpcServiceManagerConstants.VehicleModel.PROMASTER,
                IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25,
                IpcServiceManagerConstants.VehicleModel.INVALID,
        };
        int[] values = {VCpuCommands.SUBCMD_TELEMATICS_SETTING_REQ,
                VCpuCommands.SUBCMD_TELEMATICS_SETTING2_REQ,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING3_REQ,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ,
                VCpuCommands.SUB_CMD_TELEMATIC_VEHICLE_SETTING4_REQ,
        };

        int[] kinds = {IpcManagerConstants.Kind.SETTINGS_SNA,
                IpcManagerConstants.Kind.UNITS,
                IpcManagerConstants.Kind.UNITS_DISTANCE,
                IpcManagerConstants.Kind.UNITS_TEMPERATURE,
                IpcManagerConstants.Kind.UNITS_SPEED,
                IpcManagerConstants.Kind.UNITS_PRESSURE,

                IpcManagerConstants.Kind.UNITS_FUEL_CONSUMPTION,
                IpcManagerConstants.Kind.LIGHTS,
                IpcManagerConstants.Kind.LIGHT_CORNERING_LIGHTS,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_OFF_DELAY,
                IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS,
                IpcManagerConstants.Kind.SAFETY_NEW_SPEED_ZONE_INDICATION,
                IpcManagerConstants.Kind.SAFETY_TRAILER_LENGTH_FOR_BLIND_SPOT_ALERT,
                IpcManagerConstants.Kind.SAFETY_PADDLE_SHIFTERS,
                IpcManagerConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                IpcManagerConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                IpcManagerConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_ILLUMINATION_ON_APPROACH,
                IpcManagerConstants.Kind.LIGHT_HEADLIGHTS_WITH_WIPERS,

                IpcManagerConstants.Kind.LIGHT_HEADLIGHT_DIP,
                IpcManagerConstants.Kind.LIGHT_FLASH_LIGHTS_WITH_LOCK,

                IpcManagerConstants.Kind.MIRRORS,
                IpcManagerConstants.Kind.MIRROR_RAIN_SENSOR,
                IpcManagerConstants.Kind.MIRROR_TILT_SIDE_MIRRORS_IN_REVERSE,
                IpcManagerConstants.Kind.DOORS_AND_LOCK,
                IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                IpcManagerConstants.Kind.DOORS_AUTO_UNLOCK_ON_EXIT,
                IpcManagerConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                IpcManagerConstants.Kind.DOORS_FLASH_LIGHTS_WITH_LOCK,

                IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                IpcManagerConstants.Kind.DOORS_PASSIVE_ENTRY,
                IpcManagerConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                IpcManagerConstants.Kind.DOORS_HANDS_FREE_POWER_LIFT_GATE,
                IpcManagerConstants.Kind.DOORS_POWER_LIFT_GATE_ALERT,
                IpcManagerConstants.Kind.SUSPENSION_AUTO_ENTRY_OR_EXIT_SUSPENSION,
                IpcManagerConstants.Kind.SUSPENSION_DISPLAY_SUSPENSION_MESSAGES,
                IpcManagerConstants.Kind.SUSPENSION_TIRE_JACK_MODE,
                IpcManagerConstants.Kind.SUSPENSION_AUXILIARY_MODE,

                IpcManagerConstants.Kind.KEY_OFF_OPTIONS_WINDOWS_WITH_KEY_FOB,
                IpcManagerConstants.Kind.SAFETY_AND_ASSISTANCE,
                IpcManagerConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_STRENGTH,
                IpcManagerConstants.Kind.SAFETY_LANE_SENSE_WARNING,
                IpcManagerConstants.Kind.SAFETY_CHIME_VOLUME,
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST,
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_ASSIST_WARNING,
                IpcManagerConstants.Kind.SAFETY_HILL_START_ASSIST,
                IpcManagerConstants.Kind.FORWARD_COLLISION_WARNING,
                IpcManagerConstants.Kind.FORWARD_COLLISION_SENSITIVITY,
                IpcManagerConstants.Kind.LANGUAGE,
                IpcManagerConstants.Kind.DISPLAY_UNITS,
                IpcManagerConstants.Kind.READY_TO_DRIVE_POP_UP,
                IpcManagerConstants.Kind.CLOCK_AND_DATE,
                IpcManagerConstants.Kind.BRAKES,
                IpcManagerConstants.Kind.BRAKES_HOLD_N_GO,
                IpcManagerConstants.Kind.BRAKES_AUTO_PARK_BRAKE,
                IpcManagerConstants.Kind.RESET_RESTORE_APPS,
                IpcManagerConstants.Kind.RESET_RESTORE_SETTINGS_TO_DEFAULT,
                IpcManagerConstants.Kind.TIME_FORMAT_12_24,
                IpcManagerConstants.Kind.SDW_SETTING,
                IpcManagerConstants.Kind.SDW_CHIME_VOLUME,
                IpcManagerConstants.Kind.DISPLAY_PHONE_REPETITION,

                IpcManagerConstants.Kind.RESET_TRIP_A,
                IpcManagerConstants.Kind.RESET_TRIP_B,


                IpcManagerConstants.Kind.RADIO_OFF_WITH_DOOR,

                IpcManagerConstants.Kind.PAM_ALERT_MODE,
                IpcManagerConstants.Kind.PAM_ALERT_FRONT_VOLUME,
                IpcManagerConstants.Kind.PAM_ALERT_REAR_VOLUME,
                IpcManagerConstants.Kind.CAMERA,

                IpcManagerConstants.Kind.DROWSY_DRIVER_ALERT,
                IpcManagerConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK_UNLOCK,
                IpcManagerConstants.Kind.CAMERA_DYNAMIC_GRID,
                IpcManagerConstants.Kind.AUTO_ON_COMFORT,

                IpcManagerConstants.Kind.PROXI_COUNTRY_CODE,
                IpcManagerConstants.Kind.PROXI_MARKET_AREA,

                IpcManagerConstants.Kind.TSR_ENABLE,
                IpcManagerConstants.Kind.EPB_MAINTENANCE_MODE,
                IpcManagerConstants.Kind.UNITS_EV_CONSUMPTION,
                IpcManagerConstants.Kind.POWER_LEVEL,
                IpcManagerConstants.Kind.PROFILE_NUMBER,
                IpcManagerConstants.Kind.PROFILE_SAVE_RECALL,
                IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_LANE_MANAGEMENT,
                IpcManagerConstants.Kind.ACTIVE_LANE_MANAGEMENT_VIBRATION_STRENGTH,
                IpcManagerConstants.Kind.MIRROR_AUTO_FOLD,
                IpcManagerConstants.Kind.DISPLAY_AUTOSHOW_OFF_ROAD,
                IpcManagerConstants.Kind.BACKUP_CAMERA_DELAY,
                IpcManagerConstants.Kind.CALL_ACTION,
                IpcManagerConstants.Kind.CALL_REQUEST,
                IpcManagerConstants.Kind.CLEAR_PERSONAL_DATA,
                IpcManagerConstants.Kind.EASY_EXIT_D,
                IpcManagerConstants.Kind.EC_MIRROR_STATUS,
                IpcManagerConstants.Kind.KEY_OFF_OPTIONS_KEY_OFF_POWER_DELAY,
                IpcManagerConstants.Kind.FL_HS_TLM,
                IpcManagerConstants.Kind.FL_VS_TLM,
                IpcManagerConstants.Kind.FR_HS_TLM,
                IpcManagerConstants.Kind.FR_VS_TLM,
                IpcManagerConstants.Kind.FORWARD_CAMERA_GUIDELINES,
                IpcManagerConstants.Kind.HP_UNITS,
                IpcManagerConstants.Kind.HSW_TLM,
                IpcManagerConstants.Kind.HWA_WHL_VIB,
                IpcManagerConstants.Kind.LIGHT_INTERIOR_ACCENT_LIGHTING,
                IpcManagerConstants.Kind.MOTORIZED_BELT,
                IpcManagerConstants.Kind.NAVIGATION_REPETITION,
                IpcManagerConstants.Kind.NIGHT_VISION,
                IpcManagerConstants.Kind.PED_EM_BREAK_WARN_ACT,
                IpcManagerConstants.Kind.PRIVACY_MODE,
                IpcManagerConstants.Kind.PROXIMITY_WU,
                IpcManagerConstants.Kind.RKE_MEMORY_LINK_ENABLE,
                IpcManagerConstants.Kind.STEER_FEEL,
                IpcManagerConstants.Kind.STEER_DIRECT_LIGHTS,
                IpcManagerConstants.Kind.SVC_DELAY,
                IpcManagerConstants.Kind.SVC_GUIDELINES,
                IpcManagerConstants.Kind.THEFT_ALARM_NOTIFICATION,
                IpcManagerConstants.Kind.THIRD_ROW_POWER_LKT,
                IpcManagerConstants.Kind.TIRE_FILL_ALERT,
                IpcManagerConstants.Kind.TORQUE_UNIT,
                IpcManagerConstants.Kind.TRAIL_NAME,
                IpcManagerConstants.Kind.VIRTUAL_WALL,
                IpcManagerConstants.Kind.WIFI,
                IpcManagerConstants.Kind.AUDIO_REPETITION,
                IpcManagerConstants.Kind.EPB_MAINTENANCE_FDBK,
                IpcManagerConstants.Kind.ACTIVE_PARK_MODE,
                IpcManagerConstants.Kind.ACTIVE_PARK_PROX_CHIME,
                IpcManagerConstants.Kind.BACK_LIGHT_LEVEL,
                IpcManagerConstants.Kind.LIGHT_GREETING_LIGHTS_LEVEL,
                IpcManagerConstants.Kind.SAFETY_TRAFFIC_SIGN_INFORMATION,
                IpcManagerConstants.Kind.HEATED_SEAT_FL_STATUS,
                IpcManagerConstants.Kind.HEATED_SEAT_FR_STATUS,
                IpcManagerConstants.Kind.VENTED_SEAT_FL_STATUS,
                IpcManagerConstants.Kind.VENTED_SEAT_FR_STATUS,
                IpcManagerConstants.Kind.HEATED_STEERING_WHEEL_STATUS,
                IpcManagerConstants.Kind.E_SAVE,
                IpcManagerConstants.Kind.SETTING_ERR_POPUP,
                IpcManagerConstants.Kind.PASSIVE_ENTRY_SELECTION,

                IpcManagerConstants.Kind.SPAAK,
                IpcManagerConstants.Kind.PWRLEV,
                IpcManagerConstants.Kind.IPCPROGRAMMED,
                IpcManagerConstants.Kind.PARK_SENSE_SIGNAL_VIEW,
                IpcManagerConstants.Kind.TIME_AND_DATE,
                IpcManagerConstants.Kind.SELECTABLE_TIRE_FILL_ALERT,
                IpcManagerConstants.Kind.TSI_OFFSET_KPH,
                IpcManagerConstants.Kind.TSI_OFFSET_MPH,
                IpcManagerConstants.Kind.FOA_ALERT_TYPE,
                IpcManagerConstants.Kind.E_CHARGE_SOC_RANGE,
                IpcManagerConstants.Kind.YEAR1,
                IpcManagerConstants.Kind.YEAR2,
                IpcManagerConstants.Kind.YEAR3,
                IpcManagerConstants.Kind.YEAR4,
                IpcManagerConstants.Kind.MONTH1,
                IpcManagerConstants.Kind.MONTH2,
                IpcManagerConstants.Kind.DAY1,
                IpcManagerConstants.Kind.DAY2,
                IpcManagerConstants.Kind.HOUR1,
                IpcManagerConstants.Kind.HOUR2,
                IpcManagerConstants.Kind.MINUTE1,
                IpcManagerConstants.Kind.MINUTE2,
                IpcManagerConstants.Kind.STFA_FT_ALERT_PRESS,
                IpcManagerConstants.Kind.STFA_RR_ALERT_PRESS,

                IpcManagerConstants.Kind.TRAILER_LIGHT_CHECK,
                IpcManagerConstants.Kind.POWER_SIDE_STEP,
                IpcManagerConstants.Kind.STATIC_GRID,
                IpcManagerConstants.Kind.SUSP_FLASH_LIGHT_LOW,
                IpcManagerConstants.Kind.SUSP_SOUND_HORN_LOW,
                IpcManagerConstants.Kind.TRAILER_BRAKE_TYPE,
                IpcManagerConstants.Kind.TRAILER_NAME,
                IpcManagerConstants.Kind.TRAILER_NUMBER,
                IpcManagerConstants.Kind.REAR_GUIDANCE_LGT_WITH_CARGO_LGT,
                IpcManagerConstants.Kind.EPB_SERVICE_MODE,
                IpcManagerConstants.Kind.TURN_SIGNAL_VIEW,
                IpcManagerConstants.Kind.FUEL_SAVER_DISP,
                IpcManagerConstants.Kind.SUSP_DFLT_RIDE_HGHT,
                IpcManagerConstants.Kind.POWER_TAILGATE,
                IpcManagerConstants.Kind.REAR_GUIDANCE_LIGHT,

                IpcManagerConstants.Kind.AUX_ONE_TYPE,
                IpcManagerConstants.Kind.AUX_ONE_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_ONE_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_TWO_TYPE,
                IpcManagerConstants.Kind.AUX_TWO_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_TWO_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_THREE_TYPE,
                IpcManagerConstants.Kind.AUX_THREE_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_THREE_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_FOUR_TYPE,
                IpcManagerConstants.Kind.AUX_FOUR_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_FOUR_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_FIVE_TYPE,
                IpcManagerConstants.Kind.AUX_FIVE_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_FIVE_RECALL_LAST_STATE,
                IpcManagerConstants.Kind.AUX_SIX_TYPE,
                IpcManagerConstants.Kind.AUX_SIX_POWER_SOURCE,
                IpcManagerConstants.Kind.AUX_SIX_RECALL_LAST_STATE,};
        for (String vehiclemodel : mVehicleModels) {
       when(mUtil.getVehicleModelName()).thenReturn(vehiclemodel);
            mIpcManagerFormatter.setStatus(IpcManagerConstants.Kind.UNITS,
                    2);
        }
    }

}