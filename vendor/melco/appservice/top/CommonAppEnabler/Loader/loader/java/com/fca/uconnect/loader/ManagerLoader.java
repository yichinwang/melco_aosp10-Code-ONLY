package com.fca.uconnect.loader;

import android.content.Context;
import static com.fca.uconnect.loader.LoaderConstants.*;
import com.fca.uconnect.loader.ManagerLoaderLog.MLog;
import java.util.ArrayList;


/**
 * Created by Oleksandr Nikitin on 25-JUL-2019
 * <p>
 * Main class which provides interface of
 * requesting managers for 2nd party applications
 */
public class ManagerLoader implements ILoader {

    private final ArrayList<BaseLoader> mManagers = new ArrayList<BaseLoader>();

    /**
     * Constructor
     * The collection of BaseLoader is filled here.
     */
    public ManagerLoader() {
        MLog.initialize(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.logMessageFormats);
        final String[] fcaCarServiceManagers = {
            IEV_MANAGER,
            ISRT_MANAGER,
            IVEHICLE_ACN_MANAGER,
            IVEHICLE_COMFORT_MANAGER,
            IVEHICLE_CONGIG_MANAGER,
            IVEHICLE_CRUISE_CONTROL_MANAGER,
            IVEHICLE_DRIVE_STATUS_MANAGER,
            IVEHICLE_EXTRAS_MANAGER,
            IVEHICLE_HVAC_MANAGER,
            IVEHICLE_INPUT_MANAGER,
            IVEHICLE_POWER_TRAIN_MANAGER,
            IVEHICLE_STATUS_MANAGER,
            IVEHICLE_TRIP_MANAGER,
            IVEHICLE_UNITS_MANAGER,
            IVEHICLE_WARNING_MANAGER
        };
        mManagers.add(new FcaCarServiceLoader(fcaCarServiceManagers, PKG_FCA_CAR_SERVICE, CLS_FCA_CAR_SERVICE));
        mManagers.add(new TBMControllerLoader(TBM_CONTROLLER_NAME, PKG_FCATBM_CONTROL_SERVICE, CLS_FCATBM_CONTROL_SERVICE));
        mManagers.add(new FcaSecureTimeManagerLoader(FCA_SECURE_TIME_MANAGER_NAME,
                PKG_FCA_SECURE_TIME_SERVICE,
                CLS_FCA_SECURE_TIME_SERVICE));
        mManagers.add(new PowerModeManagerLoader(POWER_MODE_MANAGER_NAME,
                PKG_FCA_POWER_MODE_SERVICE,
                CLS_FCA_POWER_MODE_SERVICE));
        mManagers.add(new HardKeyManagerLoader(HARD_KEY_MANAGER_NAME,
                PKG_FCA_HARD_KEY_SERVICE,
                CLS_FCA_HARD_KEY_SERVICE));
        mManagers.add(new PersistFileManagerLoader(PERSIST_FILE_MANAGER_NAME,
                PKG_FCA_PERSIST_FILE_SERVICE,
                CLS_FCA_PERSIST_FILE_SERVICE));
        mManagers.add(new StatusBarManagerLoader(STATUSBAR_MANAGER_NAME,
                PKG_FCA_STATUSBAR_MANAGER,
                CLS_FCA_STATUSBAR_MANAGER));
        mManagers.add(new VariantInfoLoader(VARIANT_INFO_NAME,
                PKG_FCA_VARIANT_INFO_SERVICE,
                CLS_FCA_VARIANT_INFO_SERVICE));
        mManagers.add(new ProfilesManagerLoader(PROFILES_MANAGER_NAME,
                PKG_FCA_PROFILE_SERVICE,
                CLS_FCA_PROFILE_SERVICE));
        mManagers.add(new LockoutManagerLoader(LOCKOUT_MANAGER_NAME,
                PKG_FCA_LOCKOUT_SERVICE,
                CLS_FCA_LOCKOUT_SERVICE));
        mManagers.add(new SecureKeyManagerLoader(SECURE_KEY_MANAGER_NAME,
                PKG_FCA_SECURE_KEY_SERVICE,
                CLS_FCA_SECURE_KEY_SERVICE));
        mManagers.add(new EventNotificationManagerLoader(EVENT_NOTIFICATION_MANAGER_NAME,
                PKG_FCA_EVENT_NOTIFICATION_SERVICE,
                CLS_FCA_EVENT_NOTIFICATION_SERVICE));
        mManagers.add(new FrontCameraManagerLoader(FRONT_CAMERA_MANAGER_NAME,
                PKG_FCA_FRONT_CAMERA_SERVICE,
                CLS_FCA_FRONT_CAMERA_SERVICE));
        mManagers.add(new SettingsManagerLoader(SETTINGS_MANAGER_NAME,
                PKG_FCA_SETTINGS_SERVICE,
                CLS_FCA_SETTINGS_SERVICE));
        mManagers.add(new AudioManagerLoader(AUDIO_MANAGER_NAME,
                PKG_FCA_AUDIO_SERVICE, CLS_FCA_AUDIO_SERVICE));
        mManagers.add(new RseManagerLoader(RSE_MANAGER_NAME,
                PKG_FCA_RSE_SERVICE, CLS_FCA_RSE_SERVICE));
        mManagers.add(new UserComfortManagerLoader(USER_COMFORT_MANAGER_NAME,
                PKG_FCA_USER_COMFORT_SERVICE, CLS_FCA_USER_COMFORT_SERVICE));
        mManagers.add(new UserDataManagerLoader(USER_DATA_MANAGER_NAME,
                PKG_FCA_USER_DATA_SERVICE, CLS_FCA_USER_DATA_SERVICE));
        mManagers.add(new VoiceRecognitionManagerLoader(VOICE_RECOGNITION_MANAGER_NAME,
                PKG_FCA_VOICE_RECOGNITION_SERVICE, CLS_FCA_VOICE_RECOGNITION_SERVICE));
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_MANAGERLOADER_CREATED);
    }

    /**
     * The implementation of ILoader interface,
     * provides an interface of requesting manager.
     *
     * @param managerName String name of a requested manager
     * @param callback    ILoaderCallback is used for providing
     *                    the instance of the manager or failure call
     * @param context     Context is needed for binding to a service
     * @return Boolean intermediate result of checking and binding
     */
    @Override
    public boolean getManager(String managerName, ILoaderCallback callback, Context context) {
        if (context == null) {
            return false;
        }
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_GET_MANAGER, managerName );
        for (BaseLoader manager : mManagers) {
            if (manager.checkName(managerName)) {
                return manager.getManager(managerName, callback, context);
            }
        }
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_NO_MANAGER, managerName );
        return false;
    }

    /**
     * Get the version of ManagerLoader.
     *
     * @return version in MajorVer.MinorVer format
     */
    @Override
    public String getManagerVersion() {
        MLog.i(ManagerLoaderLog.FUNC_ID, ManagerLoaderLog.LOG_ID_MANAGERLOADER_VERSION,
                version);
        return version;
    }

}
