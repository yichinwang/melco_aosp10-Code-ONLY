/**
 * @file        Constants.java
 * Class used to for storing constant values for alexa adapter.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jinu J
 */

package com.mitsubishielectric.ahu.appservice.alexaadapterservice.utils;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.Arrays;

/**
 * Class used for storing constant values.
 */
public class Constants {

    /**
     * Constant log tag for alexaAdapter service.
     */
    public static final String TAG = "AlexaAdapter : Service";
    public static final String DEFAULT_METADATA_VALUE = "unknown";
    public static final String PERMISSION_MESSAGE = "Permission denied";
    public static final String EMPTY_STRING = "";
    /**
     * Variable to store the constant value of AlexaService class name.
     */
    public static final String CLASS_NAME
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice.AlexaAdapterService";

    /**
     * Variable to store the constant value for alexa app restore action.
     */
    public static final String RESTORE_APP_MANAGER_ACTION = "com.fca.Uconnect.CommonApp.RESTORE_STATUS";

    /**
     * Variable to store the constant value of restore app manager package.
     */
    public static final String RESTORE_APP_MANAGER_PACKAGE = "com.fca.uconnectservice";

    /**
     * Variable to store the constant value of restore app manager class name.
     */
    public static final String RESTORE_APP_MANAGER_CLASS_NAME = "com.fca.uconnectservice.AppManagerService";

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME = "com.mitsubishielectric.ahu"
            + ".appservice.featuresetservice";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice.FeatureSetService";

    /**
     * Variable for using alexa account link status.
     */
    public static final String ALEXA_ACCOUNT_LINKED_KEY = "KEY_ACCOUNT_LINKED";

    /**
     * Variable for using primary device change broadcast action.
     */
    public static final String ACTION_NOTIFY_ACTIVE_PHONE
            = "com.mitsubishielectric.ahu.appservice.alexaadapterservice.ACTION_NOTIFY_ACTIVE_PHONE";

    /**
     * Variable for using close alexa session action from phone.
     */
    public static final String ACTION_CLOSE_ALEXA_SESSION
            = "com.mitsubishielectric.ahu.appservice.alexaadaptermanager.CLOSE_ALEXA_SESSION";

    /**
     * Service class name used for binding with service
     */
    public static final String DEVICE_SERVICE_CLASS = "com.mitsubishielectric.ahu.appservice."
            + "devicemanagerservice.DeviceManagerService";

    /**
     * Service package name used for binding with service
     */
    public static final String DEVICE_SERVICE_PACKAGE =
            "com.mitsubishielectric.ahu.appservice.devicemanagerservice";

    /**
     * The projection activity name.
     */
    public static final String PROJECTION_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.appservice.showprojection";
    /**
     * The media activity name.
     */
    public static final String MEDIA_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.media";

    /**
     * The phone activity name.
     */
    public static final String PHONE_ACTIVITY_NAME
            = "com.mitsubishielectric.ahu.app.phone";

    /**
     * The additional bundle information key: STATUS, ON/OFF
     */
    public static final String ON = "ON";
    public static final String OFF = "OFF";
    public static final String STATUS = "STATUS";

    /**
     * The tom tom key pressed.
     */
    public static final String ACTION_TOM_KEY_PRESSED
            = "com.tomtom.r1navapp.action.VOICE_KEY_PRESSED";


    /**
     * permission to  send protected broadcast to Tom-Tom
     */
    public static final String BROADCAST_PERMISSION_PHONE_SERVICE_MELCO_APPS
            = "com.mitsubishielectric.ahu.permission.common.ACCESS_MELCO_APPS";

    /**
     * tom tom nav app package nemt
     */
    public static final String TOM_TOM_NAV_APP
            = "com.tomtom.r1navapp";

    /**
     * Constant value to store melco app permission.
     */
    public static final String PERMISSION_ACCESS_MELCO_APPS
            =  "com.mitsubishielectric.ahu.efw.common.permission.ACCESS_MELCO_APPS";

    /**
     * Constant value to store alexa app permission.
     */
    public static final String PERMISSION_FCA_PERMISSION_ALEXA_APPS
            =  "com.fca.AlexaApp.permission.FCA_PERMISSION_ALEXA_APPS";

    public static final String ARGUMENT1 = "ARGUMENT1";
    public static final String ARGUMENT2 = "ARGUMENT2";
    public static final String ALEXA_WUW_VR_CONFIG = "SSE_Alexa_VR.scd";
    public static final String ALEXA_CALL_CONFIG = "SSE_Alexa_VR.scd";

    public static final int DEFAULT_INT_VALUE_ZERO = 0;
    public static final int INVALID_VALUE = -1;
    public static final int DIGIT_ZERO = 0;
    public static final int DIGIT_ONE = 1;
    public static final int DIGIT_TWO = 2;
    public static final int MODEL_YEAR_21 = 21;
    public static final int MODEL_YEAR_23 = 23;
    public static final int MODEL_YEAR_25 = 25;
    public static final int ALBUM_ART_SIZE = 1250000;

    public static final int RECORDER_SAMPLERATE = 16000;
    public static final int RECORDER_BPP = 16;
    public static final String AUDIO_RECORDER_FILE_EXT_WAV = ".wav";
    public static final String AUDIO_RECORDER_FOLDER = "AudioRecorder";
    public static final String AUDIO_RECORDER_TEMP_FILE = "record_temp.raw";

    //Audio buffer size to store 16000 samples in 1 sec  (16000 sample/sec * 2 bytes/sample)
    public static final int AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE = RECORDER_SAMPLERATE * 2;
    //Audio buffer size to store 40ms of data (32000 bytes/sec * 0.04 sec)
    public static final int AUDIO_BUFFER_MIN_SIZE_1280_SAMPLE_IN_BYTES
            = (int) (AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE * 0.04);
    //Audio buffer size to store the short buffer value of 640 samples.
    public static final int AUDIO_BUFFER_MIN_SIZE_640_SAMPLE_IN_SHORT
            = AUDIO_BUFFER_MIN_SIZE_1280_SAMPLE_IN_BYTES / 2;
    //Audio buffer size to store 10seconds of data in shared memory (32000 bytes/sec * 10 sec)
    public static final int SHM_AUDIO_BUFFER_SIZE = AUDIO_BUFFER_MIN_SIZE_16K_SAMPLE * 10;
    //Shared memory size to store audio buffer + head index + tail index
    public static final int SHM_TOTAL_BUFFER_SIZE = SHM_AUDIO_BUFFER_SIZE + 8;
    //Key position of head index in shared memory buffer
    public static final int KEY_HEAD_INDEX = SHM_AUDIO_BUFFER_SIZE;
    //Key position of tail index in shared memory buffer
    public static final int KEY_TAIL_INDEX = SHM_AUDIO_BUFFER_SIZE + 4;

    /**
     * Constant for keeping boolean false
     */
    public static final boolean CONST_FALSE = false;

    /**
     * Constant for keeping boolean true
     */
    public static final boolean CONST_TRUE = true;

    /**
     * Constant value for External Service binder time delay.
     */
    public static final long EXTERNAL_SERVICE_BINDER_HANDLER_DELAY = 1000;

    @Retention(RetentionPolicy.SOURCE)
    @StringDef(value = {MediaManagerType.MEDIA_MANAGER,
            MediaManagerType.MEDIA_MANAGER_TEST})
    public @interface MediaManagerType {
        String MEDIA_MANAGER = "MEDIA_MANAGER";
        String MEDIA_MANAGER_TEST = "MEDIA_MANAGER_TEST";
    }

    @Retention(RetentionPolicy.SOURCE)
    @StringDef(value = {AlexaCustomAction.LOOP_ACTION, AlexaCustomAction.THUMBS_DOWN_ACTION,
            AlexaCustomAction.SHUFFLE_ACTION, AlexaCustomAction.THUMBS_UP_ACTION,
            AlexaCustomAction.GET_STARTED})
    public @interface AlexaCustomAction {
        String THUMBS_UP_ACTION = "THUMBS_UP_ACTION";
        String THUMBS_DOWN_ACTION = "THUMBS_DOWN_ACTION";
        String LOOP_ACTION = "LOOP_ACTION";
        String SHUFFLE_ACTION = "SHUFFLE_ACTION";
        String GET_STARTED = "GET_STARTED";
    }

    /**
     * All Vehicle Configs for media.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleProxy {
        String DEFAULT_VALUE = "Not_Applicable";
        String PROJECTION_MODE = "PROXI_PROJECTION_MODE";
        String VEHICLE_MODEL = "VEHICLE_MODEL";
        String PROXI_CAN_ARCHITECTURE = "CAN_ARCHI";
        String MODEL_YEAR = "PROXI_MODEL_YEAR";
        String PNET_PROXI_MODEL_YEAR = "PNET_PROXI_MODEL_YEAR";
        String AUDIO_REPETITION = "PROXI_AUDIO_REPETITION";
    }

    /**
     *  Sting Constants for Vehicle MOdel.
     */
    @StringDef({

            VehicleModelString.BEV,
            VehicleModelString.G_CHEROKEE,
            VehicleModelString.TORO,
            VehicleModelString.STRADA,
            VehicleModelString.TORO_MCA,
            VehicleModelString.COMPASS,
            VehicleModelString.RENEGADE,
            VehicleModelString.DUCATO,
            VehicleModelString.TIPO,
            VehicleModelString.MOBI,
            VehicleModelString.FASTBACK,
            VehicleModelString.PROMASTER,
            VehicleModelString.DT,
            VehicleModelString.HDCC,
            VehicleModelString.DUV,
            VehicleModelString.BUV,
            VehicleModelString.RU,
            VehicleModelString.DS,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModelString {
        String BEV = "500BEV";
        String G_CHEROKEE = "G.Cherokee";
        String TORO = "Toro";
        String STRADA = "Strada";
        String TORO_MCA = "Toro MCA";
        String COMPASS = "Compass";
        String RENEGADE = "Renegade";
        String DUCATO = "250";
        String TIPO = "Tipo";
        String UNKNOWN = "Unknown";
        String DUV = "598";
        String BUV = "363";
        String MOBI = "341";
        String FASTBACK = "376";
        String PROMASTER = "637MCA";
        String JUNIOR_JEEP = "516";
        String DT = "DT";
        String HDCC = "DJ/D2";
        String RU = "RU";
        String DS = "DS";
    }
    /**
     * Constants to represent vehicle power status.
     */
    @IntDef({VehiclePowerStatus.START, VehiclePowerStatus.RESTART,
            VehiclePowerStatus.RESUME, VehiclePowerStatus.STOP})
    public @interface VehiclePowerStatus {
        int START = 0;
        int RESTART = 1;
        int RESUME = 2;
        int STOP = 3;
    }

    /**
     * Constant for keeping WL_MX_DT_HDCC_RU_DS_MODELS strings.
     */
    private static final String[] WL_BASE_MODELS = new String[]{VehicleModelString.G_CHEROKEE,
        VehicleModelString.COMPASS, VehicleModelString.DUV, VehicleModelString.FASTBACK,
        VehicleModelString.DT, VehicleModelString.HDCC, VehicleModelString.RU, VehicleModelString.DS };

    /**
     * Constant for keeping BEV_DUCATO_MODELS strings.
     */
    private static final String[] BEV_BASE_MODELS = new String[]{VehicleModelString.BEV,
        VehicleModelString.DUCATO, VehicleModelString.MOBI, VehicleModelString.TIPO,
        VehicleModelString.PROMASTER };

    /**
     * Constant for keeping TORO_MCA_DUCATO_MODELS strings.
     */
    private static final String[] MCA_BASE_MODELS = new String[]{VehicleModelString.TORO_MCA,
        VehicleModelString.RENEGADE, VehicleModelString.BUV};

    /**
     * Constant for keeping GEN2_MODELS strings.
     */
    private static final String[] GEN2_BASE_MODELS = new String[]{VehicleModelString.TORO_MCA,
        VehicleModelString.RENEGADE, VehicleModelString.BEV, VehicleModelString.DUCATO,
        VehicleModelString.G_CHEROKEE, VehicleModelString.COMPASS, VehicleModelString.DUV,
        VehicleModelString.FASTBACK, VehicleModelString.TIPO, VehicleModelString.PROMASTER };

    /**
     * Constant for keeping GEN3_MODELS strings.
     */
    private static final String[] GEN3_BASE_MODELS = new String[]{VehicleModelString.DT,
        VehicleModelString.HDCC, VehicleModelString.RU, VehicleModelString.DS };

    /**
     * Constant for keeping GEN4_MODELS strings.
     */
    private static final String[] GEN4_BASE_MODELS = new String[]{VehicleModelString.DT,
        VehicleModelString.HDCC, VehicleModelString.RU };


    /**
     * Method to get wl base models.
     * @return String list of wl models strings.
     */
    public static String[] getWlBaseModels() {
        return Arrays.copyOf(WL_BASE_MODELS, WL_BASE_MODELS.length);
    }

    /**
     * Method to get wl base models.
     * @return String list of wl models strings.
     */
    public static String[] getGen4BaseModels() {
        return Arrays.copyOf(GEN4_BASE_MODELS, GEN4_BASE_MODELS.length);
    }

    /**
     * Method to get bev base models.
     * @return String list of bev base models.
     */
    public static String[] getBevBaseModels() {
        return Arrays.copyOf(BEV_BASE_MODELS, BEV_BASE_MODELS.length);
    }

    /**
     * Method to get mca base models.
     * @return String list of mca base models.
     */
    public static String[] getMcaBaseModels() {
        return Arrays.copyOf(MCA_BASE_MODELS, MCA_BASE_MODELS.length);
    }

    /**
     * Method to get gen2 base models.
     * @return String list of gen2 base models.
     */
    public static String[] getGen2BaseModels() {
        return Arrays.copyOf(GEN2_BASE_MODELS, GEN2_BASE_MODELS.length);
    }

    /**
     * Method to get gen3 base models.
     * @return String list of wl models strings.
     */
    public static String[] getGen3BaseModels() {
        return Arrays.copyOf(GEN3_BASE_MODELS, GEN3_BASE_MODELS.length);
    }

    /**
     * Market Areas from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface MarketArea {
        int NAFTA = 0;
        int EMEA  = 1;
        int LATAM = 2;
        int APAC = 3;
    }

    /**
     * ProjectionMode from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProjectionMode {
        int ABSENT = 0;
        int PRESENT  = 1;
    }


    /**
     * Audio Repetition from Vehicle config.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface AudioRepetition {
        int ABSENT = 0;
        int PRESENT  = 1;
    }

    /**
     * Audio Repetition from IPC.
     */
    @Retention(RetentionPolicy.SOURCE)
    public @interface IpcAudioRepetition {
        int ON = 0;
        int OFF  = 1;
    }

    /**
     * Constants for Can Architecture.
     */
    @IntDef({ICanArchitecture.ATL_LO,
            ICanArchitecture.ATL_MID,
            ICanArchitecture.ATL_HI,
            ICanArchitecture.P_NET})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ICanArchitecture {
        int ATL_LO = 0;
        int ATL_MID = 1;
        int ATL_HI = 2;
        int P_NET = 3;
    }

    @IntDef({AlexaAccountLinkStatus.NONE, AlexaAccountLinkStatus.LINKED, AlexaAccountLinkStatus.NOT_LINKED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AlexaAccountLinkStatus {
        int NONE = 0;
        int LINKED = 1;
        int NOT_LINKED = 2;
    }

    /**
     * Top Screen constants will be added here
     */
    @IntDef({ScreenName.HOME, ScreenName.MEDIA, ScreenName.PROJECTION,
            ScreenName.OTHERS, ScreenName.PHONE, ScreenName.NAV})
    @Retention(RetentionPolicy.SOURCE)
    public @interface ScreenName {
        int HOME = 0;
        int MEDIA = 1;
        int PROJECTION = 2;
        int OTHERS = 3;
        int PHONE = 4;
        int NAV = 5;
    }

    /**
     * Constants to handle app notification aidl events.
     */
    @IntDef({AidlAppNotifications.SHARED_MEMORY, AidlAppNotifications.OPEN_ALEXA_SESSION,
            AidlAppNotifications.CLOSE_ALEXA_SESSION, AidlAppNotifications.INTERRUPT_ALEXA_SESSION,
            AidlAppNotifications.AUDIO_SOURCE_ACTION_CHANGE, AidlAppNotifications.CAR_PLAY_CONNECTION_STATE_CHANGED,
            AidlAppNotifications.PRIMARY_PHONE_CHANGED, AidlAppNotifications.AUDIO_BUFFER_READY})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AidlAppNotifications {
        int SHARED_MEMORY = 1;
        int OPEN_ALEXA_SESSION = 2;
        int CLOSE_ALEXA_SESSION = 3;
        int INTERRUPT_ALEXA_SESSION = 4;
        int AUDIO_SOURCE_ACTION_CHANGE = 5;
        int CAR_PLAY_CONNECTION_STATE_CHANGED = 6;
        int PRIMARY_PHONE_CHANGED = 7;
        int AUDIO_BUFFER_READY = 8;
    }

    /**
     * Constants to handle media app notification aidl events.
     */
    @IntDef({AidlMediaNotifications.THUMB_DOWN_CHANGED, AidlMediaNotifications.THUMB_UP_CHANGED,
            AidlMediaNotifications.SHUFFLE_MODE_CHANGED, AidlMediaNotifications.LOOP_MODE_CHANGED,
            AidlMediaNotifications.PLAY_STATE_CHANGED, AidlMediaNotifications.AUTH_STATE_CHANGED,
            AidlMediaNotifications.CONTROLLER_CHANGED, AidlMediaNotifications.PLAYBACK_TIME_CHANGED,
            AidlMediaNotifications.ALBUM_COVER_ART_CHANGED, AidlMediaNotifications.MSP_LOGO_CHANGED,
            AidlMediaNotifications.METADATA_CHANGED})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AidlMediaNotifications {
        int THUMB_DOWN_CHANGED = 1;
        int THUMB_UP_CHANGED = 2;
        int SHUFFLE_MODE_CHANGED = 3;
        int LOOP_MODE_CHANGED = 4;
        int PLAY_STATE_CHANGED = 5;
        int AUTH_STATE_CHANGED = 6;
        int CONTROLLER_CHANGED = 7;
        int PLAYBACK_TIME_CHANGED = 8;
        int ALBUM_COVER_ART_CHANGED = 9;
        int MSP_LOGO_CHANGED = 10;
        int METADATA_CHANGED = 11;
    }

    /**
     * Constants status of alexa vr and wuw states.
     */
    @IntDef({AlexaStatus.NONE, AlexaStatus.INITIALIZING, AlexaStatus.IDLE, AlexaStatus.ALEXA_WUW,
            AlexaStatus.ALEXA_VR, AlexaStatus.ALEXA_VR_PREPARATION, AlexaStatus.IDLE_CAMERA,
            AlexaStatus.ALEXA_WUW_CAMERA, AlexaStatus.ALEXA_VR_PREPARATION_CAMERA})
    @Retention(RetentionPolicy.SOURCE)
    public @interface AlexaStatus {
        int NONE = 0;
        int INITIALIZING = 1;
        int IDLE = 2;
        int ALEXA_WUW = 3;
        int ALEXA_VR = 4;
        int ALEXA_VR_PREPARATION = 5;
        int IDLE_CAMERA = 6;
        int ALEXA_WUW_CAMERA = 7;
        int ALEXA_VR_PREPARATION_CAMERA = 8;
    }
}
