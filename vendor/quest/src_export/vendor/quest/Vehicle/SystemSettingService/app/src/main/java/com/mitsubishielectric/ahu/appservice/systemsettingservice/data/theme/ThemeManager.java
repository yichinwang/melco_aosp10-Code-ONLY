/**
 * @file ThemeManager.java
 * @brief ThemeManager provides all functionality related to themes Setting
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Oleksandr Stetsko
 */

package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.theme;

import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.entryLog;
import static com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog.exitLog;

import android.app.UiModeManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceConstant;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.constants.SystemSettingServiceLogId;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.cpucom.VehicleCpuComManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.IMeaaThemeManagerService;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.SystemSettingManager;
import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.vsmreqres.ThemeSpecialPackageVehicleSettingRequest;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import com.mitsubishielectric.ahu.thememanager.MeaaTheme;
import com.mitsubishielectric.ahu.thememanager.MeaaThemeManagerService;
import com.mitsubishielectric.ahu.thememanager.ThemeManagerServiceConnector;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 *  ThemeManager provides all functionality related to themes Setting.
 */
public final class ThemeManager implements IMeaaThemeManagerService {

    /**
     * Member variable to hold the static instance of ThemeManager.
     */
    private static ThemeManager sThemeManager;

    /**
     * Member variable to hold the context.
     */
    private Context mContext;

    /**
     * Member variable to hold the MeaTheme list.
     */
    private List<MeaaTheme> mAllThemesInTheSystem;

    /**
     * Member variable to hold the MeaTheme list By band.
     */
    private List<MeaaTheme> mAllThemesByBrand;

    /**
     * Member variable to hold the last active MeaTheme
     */
    private MeaaTheme mMeaaTheme = null;

    /**
     * Member variable to hold the MeaaTheme instance.
     */
    private MeaaTheme mActiveMeaaTheme;


    /**
     * Variable contains reference of LogUtility.
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable contains reference of MeaaThemeManagerService.
     */
    private MeaaThemeManagerService mMeaaThemeManagerService;

    /*
     * Variable contains reference of ThemeManagerServiceConnector.
     */
    private ThemeManagerServiceConnector mThemeManagerServiceConnector;

    /**
     * Member variable to store instance of VehicleCpuComManager.
     */
    private final VehicleCpuComManager mVehicleCpuComManager = VehicleCpuComManager.getInstance();

    /**
     * Member variable to store instance of SystemSettingManager.
     */
    private SystemSettingManager mSystemSettingManager = SystemSettingManager.getInstance();

    /**
     * Variable contains reference of UiModeManager.
     */
    private UiModeManager mUiModeManager;



    /**
     * Member variable to store instance of ThemeManagerServiceConnector Connection.
     */
    private final ThemeManagerServiceConnector.Connection mConnector = new ThemeManagerServiceConnector.Connection() {
        @Override
        public void onServiceConnected(MeaaThemeManagerService meaaThemeManagerService) {
            mMeaaThemeManagerService = meaaThemeManagerService;
        }

        @Override
        public void onServiceDisconnected() {
            mMeaaThemeManagerService = null;
        }
    };

    /**
     * @brief Default Constructor.
     */
    private ThemeManager() {
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_SRV_FUNCTION_ID);

    }

    /**
     * @brief Method to get static instance of ThemeManager.
     * @return ThemeManager : Instance of ThemeManager.
     */
    public static ThemeManager getInstance() {
        TraceLog.entryLog();
        if (sThemeManager == null) {
            synchronized (ThemeManager.class) {
                sThemeManager = new ThemeManager();
            }
        } else {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "ThemeManager instance is not null");
        }
        TraceLog.exitLog();
        return sThemeManager;
    }


    /**
     * @brief Method to Bind with overlays service through intent.
     * @param context : Context type.
     */
    public void init(Context context) {
        entryLog();
        if (mContext == null) {
            mContext = context;
            mThemeManagerServiceConnector = ThemeManagerServiceConnector.getInstance(mContext);
            mThemeManagerServiceConnector.connect(mConnector);

        } else {
            mLoggerInstance.warn(SystemSettingServiceLogId.SYS_THEME_MANAGER_ALREADY_INITIALIZED);
        }
        exitLog();
    }

    /**
     * @brief Method to enable the selected theme.
     * @param propertyValue  : Property value
     * @param vehicleModelString : Vehicle line config value
     * @param brand : brand config value
     * @param isValid : constant to denote the propertyValue passed is valid or not
     */
    @Override
    public void enableTheme(int propertyValue, String vehicleModelString,
                            int brand, int proxySpecialPackage, boolean isValid) {
        entryLog();
        if (mMeaaThemeManagerService != null) {
            TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG, "PropertyValue : " + propertyValue
                    + ", proxySpecialPackage : " + proxySpecialPackage + "isvalid"
                    + isValid + "getAllThemesForVehicleModelsize"
                    + getAllThemesForVehicleModel(vehicleModelString, brand).size());

            mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_INSTALL_THEME_PROPERTY_VALUE, propertyValue);
            boolean sIsThemeSetBySpecialPackage = false;

            if (propertyValue < getAllThemesForVehicleModel(vehicleModelString, brand).size()) {
                MeaaTheme meaaTheme = null;
                mActiveMeaaTheme = mMeaaThemeManagerService.getActiveTheme();
                TraceLog.log(Log.INFO, SystemSettingServiceConstant.TAG,
                        "Active Theme : " + mActiveMeaaTheme + ", getAllThemesForVehicleModel : "
                        + Arrays.toString(getAllThemesForVehicleModel(vehicleModelString, brand).toArray()));

                if (!isValid) {
                    if (propertyValue == SystemSettingServiceConstant.INITIAL_VALUE
                            && proxySpecialPackage > 0) {
                        for (int themeList = 0; themeList < getAllThemesForVehicleModel(
                                vehicleModelString, brand).size(); themeList++) {
                            if (getAllThemesForVehicleModel(vehicleModelString,
                                    brand).get(themeList).getVcSpecialPkgId() == proxySpecialPackage) {
                                mLoggerInstance.info(SystemSettingServiceLogId
                                        .SYS_THEME_INSTALL_THEME_SPECIAL_PKG_EQUAL);
                                sIsThemeSetBySpecialPackage = true;
                                meaaTheme = getAllThemesForVehicleModel(vehicleModelString, brand).get(themeList);
                            }
                        }
                    }
                }


                if (!sIsThemeSetBySpecialPackage) {
                    meaaTheme = getAllThemesForVehicleModel(vehicleModelString, brand).get(propertyValue);
                }

                if (!meaaTheme.equals(mActiveMeaaTheme)) {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_ENABLE_THEME_CALLED);
                    mMeaaThemeManagerService.enableTheme(meaaTheme);
                    mMeaaTheme = meaaTheme;
                    sendVcSpecialPackageTheme(meaaTheme);
                } else {
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_INSTALL_THEME_ALREADY_INITIALIZED);
                }
            }
        }
        exitLog();
    }

    /**
     * @param propertyValue : Property value
     * @brief Method to set theme mode.
     */
    @Override
    public void setThemeMode(int propertyValue) {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_ENTRY, propertyValue);
        mUiModeManager = (UiModeManager) mContext.getSystemService(Context.UI_MODE_SERVICE);
        if (mUiModeManager != null) {
            switch (propertyValue) {
                case SysInterfaceConstant.ThemeMode.DARK:
                    Settings.System.putInt(mContext.getContentResolver(), Settings.System
                            .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.OFF);
                    mUiModeManager.setNightMode(UiModeManager.MODE_NIGHT_YES);

                    break;
                case SysInterfaceConstant.ThemeMode.LIGHT:
                    Settings.System.putInt(mContext.getContentResolver(), Settings.System
                            .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.OFF);
                    mUiModeManager.setNightMode(UiModeManager.MODE_NIGHT_NO);
                    break;

                default:
                    mLoggerInstance.info(SystemSettingServiceLogId.SYS_DEFAULT_ENTRY);
                    Settings.System.putInt(mContext.getContentResolver(), Settings.System
                            .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.OFF);
                    setAutoThemeMode();
            }

            SharedPreferences sSharedPreferences = mContext
                    .getSharedPreferences(SysInterfaceConstant.SYSTEM_SETTINGS, 0);
            SharedPreferences.Editor editor = sSharedPreferences.edit();
            if (editor != null) {
                editor.putInt(SysInterfaceConstant.THEME_MODE, propertyValue);
                editor.apply();
            }
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_VALUE, mUiModeManager.getNightMode());
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_UIMODE_NULL);
        }

        checkTouchScreenBeepStatus(
                mSystemSettingManager.getStatus(VsmServiceInterfaceConstants.Kind.TOUCH_SCREEN_BEEP));

        exitLog();
    }

    /**
     * @brief Method to set auto the mode
     */
    public synchronized void setAutoThemeMode() {
        entryLog();
        int dayNightModeStatus = mSystemSettingManager.getStatus(
                SysInterfaceConstant.Kind.DAY_NIGHT_STATUS);
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_AUTO_ENTRY, dayNightModeStatus);
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_AUTO_VALUE, mUiModeManager.getNightMode());
        mUiModeManager = (UiModeManager) mContext.getSystemService(Context.UI_MODE_SERVICE);
        if (mUiModeManager != null) {
            if (dayNightModeStatus == SysInterfaceConstant.DayNightModeStatus.NIGHT) {
                if (mUiModeManager.getNightMode() != UiModeManager.MODE_NIGHT_YES) {
                    mUiModeManager.setNightMode(UiModeManager.MODE_NIGHT_YES);
                }
            } else if (dayNightModeStatus == SysInterfaceConstant.DayNightModeStatus.DAY) {
                if (mUiModeManager.getNightMode() != UiModeManager.MODE_NIGHT_NO) {
                    mUiModeManager.setNightMode(UiModeManager.MODE_NIGHT_NO);
                }
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_UIMODE_NULL);
            }
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_AUTO_VALUE, mUiModeManager.getNightMode());
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_MODE_UIMODE_NULL);
        }
        exitLog();
    }

    /**
     * @breif Method to set Touch sound
     * @param settingValue value to check whether sound need to enable or not
     */
    private void checkTouchScreenBeepStatus(int settingValue) {
        entryLog();
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_TOUCH_SCREEN_BEEP_STATUS, settingValue);
        if (settingValue == SystemSettingServiceConstant.TouchScreenBeep.OFF) {
            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.OFF);
        } else if (settingValue == SystemSettingServiceConstant.TouchScreenBeep.ON) {
            Settings.System.putInt(mContext.getContentResolver(), Settings.System
                    .SOUND_EFFECTS_ENABLED, SystemSettingServiceConstant.TouchScreenBeep.ON);

        } else {
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_TOUCH_SCREEN_BEEP_NOT_EXPECTED_VALUE);
        }
        exitLog();
    }

    private void sendVcSpecialPackageTheme(MeaaTheme theme) {
        mVehicleCpuComManager.sendCommand(new ThemeSpecialPackageVehicleSettingRequest(theme));

    }

    /**
     * @brief Method to disable the selected theme.
     * @param meaaTheme  : Instance of MeaaTheme
     */
    @Override
    public void disableTheme(MeaaTheme meaaTheme) {
        if (mMeaaThemeManagerService != null) {
            mMeaaThemeManagerService.disableTheme(meaaTheme);
        }
    }

    /**
     * @brief Method to get all the themes in system.
     * @return List<MeaaTheme> : AllThemes - AllThemeInSystem list </MeaaTheme>
     */
    @Override
    public List<MeaaTheme> getAllThemesInTheSystem() {
        if (mMeaaThemeManagerService != null) {
            if (mAllThemesInTheSystem == null) {
                mAllThemesInTheSystem = mMeaaThemeManagerService.getAllThemesInTheSystem();
            }
        }
        return new ArrayList<>(mAllThemesInTheSystem);
    }

    /**
     * @brief Method to get all the themes based on vehicle brand.
     * @param vehicleModelString : Vehicle line config value
     * @param brand : brand config value
     * @return AllThemesByBrand
     */
    @Override
    public List<MeaaTheme> getAllThemesForVehicleModel(String vehicleModelString, int brand) {
        if (mMeaaThemeManagerService != null) {
            mLoggerInstance.info(SystemSettingServiceLogId
                    .SYSTEM_SETTING_SERVICE_MEAA_THEME_MANAGER_SERVICE_NOT_NULL);
            if (mAllThemesByBrand == null) {
                mAllThemesByBrand = mMeaaThemeManagerService.getAllThemesByVehicleModel(vehicleModelString, brand);
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ALL_THEMES_BY_BRAND_NOT_NULL);
            } else {
                mLoggerInstance.info(SystemSettingServiceLogId.SYSTEM_SETTING_SERVICE_ALL_THEMES_BY_BRAND_NULL);
            }
        } else {
            mLoggerInstance.info(SystemSettingServiceLogId. SYSTEM_SETTING_SERVICE_MEAA_THEME_MANAGER_SERVICENULL);
        }
        return new ArrayList<>(mAllThemesByBrand);
    }

    /**
     * @brief Method to get the active theme
     * @return ActiveMeaaTheme
     */
    @Override
    public MeaaTheme getActiveTheme() {
        if (mMeaaThemeManagerService != null) {
            mActiveMeaaTheme = mMeaaThemeManagerService.getActiveTheme();
            if (mActiveMeaaTheme != null) {
                mLoggerInstance.info(SystemSettingServiceLogId
                        .SYSTEM_SETTING_THEME_MANAGER_GETACTIVE_THEME, mActiveMeaaTheme.getName());

            }
        }

        return mActiveMeaaTheme;
    }

    /**
     * @param theme Theme for getting special package value
     * @brief Method for getting special package value of theme
     * @return
     */
    public int getVcSpecialPackageValue(MeaaTheme theme) {
        int sVcSpecialPackage = 0;
        mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_GET_VC_SPECIAL_PACKAGE_VALUE_THEME);
        if (theme != null) {
            sVcSpecialPackage = theme.getVcSpecialPkgId();
            mLoggerInstance.info(SystemSettingServiceLogId.SYS_THEME_GET_VC_SPECIAL_PACKAGE, sVcSpecialPackage);
        }

        return sVcSpecialPackage;
    }
}
