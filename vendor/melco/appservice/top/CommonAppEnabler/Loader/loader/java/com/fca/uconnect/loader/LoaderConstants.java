/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnect.loader;

import com.fca.uconnect.managers.IAppEventManager;
import com.fca.uconnect.managers.IEVManager;
import com.fca.uconnect.managers.ISRTManager;
import com.fca.uconnect.managers.IStatusBarManager;
import com.fca.uconnect.managers.IVehicleACNManager;
import com.fca.uconnect.managers.IVehicleComfortManager;
import com.fca.uconnect.managers.IVehicleCruiseControlManager;
import com.fca.uconnect.managers.IVehicleDriveStatusManager;
import com.fca.uconnect.managers.IVehicleExtrasManager;
import com.fca.uconnect.managers.IVehicleHVACManager;
import com.fca.uconnect.managers.IVehiclePowerTrainManager;
import com.fca.uconnect.managers.IVehicleStatusManager;
import com.fca.uconnect.managers.IVehicleTripManager;
import com.fca.uconnect.managers.IVehicleInputManager;
import com.fca.uconnect.managers.IVehicleConfigManager;
import com.fca.uconnect.managers.IVehicleUnitsManager;
import com.fca.uconnect.managers.IVehicleWarningManager;
import com.fca.uconnect.managers.ITBMController;
import com.fca.uconnect.managers.IFcaSecureTimeManager;
import com.fca.uconnect.managers.IPowerModeManager;
import com.fca.uconnect.managers.IHardKeyManager;
import com.fca.uconnect.managers.IPersistFileManager;
import com.fca.uconnect.managers.IVariantInfo;
import com.fca.uconnect.managers.IProfilesManager;
import com.fca.uconnect.managers.ILockoutManager;
import com.fca.uconnect.managers.ISecureKeyManager;
import com.fca.uconnect.managers.IEventNotificationManager;
import com.fca.uconnect.managers.IFrontCameraManager;
import com.fca.uconnect.managers.ISettingsManager;
import com.fca.uconnect.managers.IAudioManager;
import com.fca.uconnect.managers.IRSEManager;
import com.fca.uconnect.managers.IUserComfortManager;
import com.fca.uconnect.managers.IUserDataManager;
import com.fca.uconnect.managers.IVoiceRecognitionManager;

/**
 * Created by Oleksandr Nikitin on 26-JUL-2019
 * <p>
 * LoaderConstants contains all constant strings of paths and names of the services.
 */
public final class LoaderConstants {

    public static final String TBM_CONTROLLER_NAME = ITBMController.class.getName();
    public static final String PKG_FCATBM_CONTROL_SERVICE = "com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice";
    public static final String CLS_FCATBM_CONTROL_SERVICE = "com.mitsubishielectric.ahu.appservice.fcatbmcontrolservice.FcaTbmControlService";

    public static final String PKG_FCA_CAR_SERVICE = "com.mitsubishielectric.ahu.appservice.fcacarservice";
    public static final String CLS_FCA_CAR_SERVICE = "com.mitsubishielectric.ahu.appservice.fcacarservice.FcaCarService";

    public static final String IEV_MANAGER = IEVManager.class.getName();
    public static final String ISRT_MANAGER = ISRTManager.class.getName();
    public static final String IVEHICLE_ACN_MANAGER = IVehicleACNManager.class.getName();
    public static final String IVEHICLE_COMFORT_MANAGER = IVehicleComfortManager.class.getName();
    public static final String IVEHICLE_CONGIG_MANAGER = IVehicleConfigManager.class.getName();
    public static final String IVEHICLE_CRUISE_CONTROL_MANAGER = IVehicleCruiseControlManager.class.getName();
    public static final String IVEHICLE_DRIVE_STATUS_MANAGER = IVehicleDriveStatusManager.class.getName();
    public static final String IVEHICLE_EXTRAS_MANAGER = IVehicleExtrasManager.class.getName();
    public static final String IVEHICLE_HVAC_MANAGER = IVehicleHVACManager.class.getName();
    public static final String IVEHICLE_INPUT_MANAGER = IVehicleInputManager.class.getName();
    public static final String IVEHICLE_POWER_TRAIN_MANAGER = IVehiclePowerTrainManager.class.getName();
    public static final String IVEHICLE_STATUS_MANAGER = IVehicleStatusManager.class.getName();
    public static final String IVEHICLE_TRIP_MANAGER = IVehicleTripManager.class.getName();
    public static final String IVEHICLE_UNITS_MANAGER = IVehicleUnitsManager.class.getName();
    public static final String IVEHICLE_WARNING_MANAGER = IVehicleWarningManager.class.getName();

    public static final String PKG_FCA_CAR_SERVICE_CONNECTED = "com.mitsubishielectric.ahu.appservice.fcacarserviceconnected";

    public static final String FCA_SECURE_TIME_MANAGER_NAME = IFcaSecureTimeManager.class.getName();
    public static final String PKG_FCA_SECURE_TIME_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_SECURE_TIME_SERVICE = "com.mitsubishielectric.ahu.appservice.fcasecuretimeservice.FcaSecureTimeService";

    public static final String POWER_MODE_MANAGER_NAME = IPowerModeManager.class.getName();
    public static final String PKG_FCA_POWER_MODE_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_POWER_MODE_SERVICE = "com.mitsubishielectric.ahu.appservice.fcapowermodeservice.FcaPowerModeService";

    public static final String HARD_KEY_MANAGER_NAME = IHardKeyManager.class.getName();
    public static final String PKG_FCA_HARD_KEY_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_HARD_KEY_SERVICE = "com.mitsubishielectric.ahu.appservice.fcahardkeyservice.FcaHardKeyService";

    public static final String PERSIST_FILE_MANAGER_NAME = IPersistFileManager.class.getName();
    public static final String PKG_FCA_PERSIST_FILE_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_PERSIST_FILE_SERVICE = "com.mitsubishielectric.ahu.appservice.fcapersistfileservice.FcaPersistFileService";

    public static final String STATUSBAR_MANAGER_NAME = IStatusBarManager.class.getName();
    public static final String PKG_FCA_STATUSBAR_MANAGER = "com.android.systemui";
    public static final String CLS_FCA_STATUSBAR_MANAGER =  PKG_FCA_STATUSBAR_MANAGER + ".service.statusbar.meaastatusbarservice.SecondPartyAppService";

    public static final String VARIANT_INFO_NAME = IVariantInfo.class.getName();
    public static final String PKG_FCA_VARIANT_INFO_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_VARIANT_INFO_SERVICE = "com.mitsubishielectric.ahu.appservice.fcavariantinfoservice.FcaVariantInfoService";

    public static final String PROFILES_MANAGER_NAME = IProfilesManager.class.getName();
    public static final String PKG_FCA_PROFILE_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_PROFILE_SERVICE = "com.mitsubishielectric.ahu.appservice.fcaprofileservice.FcaProfileService";
    public static final String LOCKOUT_MANAGER_NAME = ILockoutManager.class.getName();
    public static final String PKG_FCA_LOCKOUT_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_LOCKOUT_SERVICE = "com.mitsubishielectric.ahu.appservice.fcalockoutservice.FcaLockoutService";

    public static final String SECURE_KEY_MANAGER_NAME = ISecureKeyManager.class.getName();
    public static final String PKG_FCA_SECURE_KEY_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_SECURE_KEY_SERVICE = "com.mitsubishielectric.ahu.appservice.fcasecurekeyservice.FcaSecureKeyService";

    public static final String EVENT_NOTIFICATION_MANAGER_NAME = IEventNotificationManager.class.getName();
    public static final String PKG_FCA_EVENT_NOTIFICATION_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_EVENT_NOTIFICATION_SERVICE = "com.mitsubishielectric.ahu.appservice.fcaeventnotificationservice.FcaEventNotificationService";

    public static final String FRONT_CAMERA_MANAGER_NAME = IFrontCameraManager.class.getName();
    public static final String PKG_FCA_FRONT_CAMERA_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_FRONT_CAMERA_SERVICE = "com.mitsubishielectric.ahu.appservice.fcafrontcameraservice.FcaFrontCameraService";

    public static final String SETTINGS_MANAGER_NAME = ISettingsManager.class.getName();
    public static final String PKG_FCA_SETTINGS_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_SETTINGS_SERVICE = "com.mitsubishielectric.ahu.appservice.fcasettingsservice.FcaSettingsService";

    public static final String AUDIO_MANAGER_NAME = IAudioManager.class.getName();
    public static final String PKG_FCA_AUDIO_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_AUDIO_SERVICE = "com.mitsubishielectric.ahu.appservice.fcaaudioservice.FcaAudioService";

    public static final String RSE_MANAGER_NAME = IRSEManager.class.getName();
    public static final String PKG_FCA_RSE_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_RSE_SERVICE = "com.mitsubishielectric.ahu.appservice.fcarseservice.FcaRseService";

    public static final String USER_COMFORT_MANAGER_NAME = IUserComfortManager.class.getName();
    public static final String PKG_FCA_USER_COMFORT_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_USER_COMFORT_SERVICE = "com.mitsubishielectric.ahu.appservice.fcausercomfortservice.FcaUserComfortService";

    public static final String USER_DATA_MANAGER_NAME = IUserDataManager.class.getName();
    public static final String PKG_FCA_USER_DATA_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_USER_DATA_SERVICE = "com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataService";

    public static final String VOICE_RECOGNITION_MANAGER_NAME = IVoiceRecognitionManager.class.getName();
    public static final String PKG_FCA_VOICE_RECOGNITION_SERVICE = PKG_FCA_CAR_SERVICE_CONNECTED;
    public static final String CLS_FCA_VOICE_RECOGNITION_SERVICE = "com.mitsubishielectric.ahu.appservice.fcavoicerecognitionservice.FcaVoiceRecognitionService";
}
