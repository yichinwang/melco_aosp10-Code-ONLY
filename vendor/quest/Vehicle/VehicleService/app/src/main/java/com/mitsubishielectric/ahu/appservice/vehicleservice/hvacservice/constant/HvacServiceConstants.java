/**
 * @file       HvacServiceConstants.java
 * @brief      HvacServiceConstants class contains all the constants related to HvacService.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.constant;

import androidx.annotation.IntDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief HvacServiceConstants class contains all the constants related to HvacService.
 */
public class HvacServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "HVAC_SERVICE";

    /**
     * Constant defining package for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.featuresetservice";

    /**
     * Constant defining class name for FeatureSetService.
     */
    public static final String FEATURE_SET_SERVICE_CLASS_NAME = ".FeatureSetService";

    /**
     * Constant defining package for Infotainment State Service.
     */
    public static final String INFOTAINMENT_STATE_SERVICE_PACKAGE_NAME =
            "com.mitsubishielectric.ahu.appservice.infotainmentstatemanager";

    /**
     * Constant for Launcher package name.
     */
    public static final String LAUNCHER_PACKAGE_NAME
            = "com.mea.meaa.launcher";

    /**
     * Constant for Climate package name.
     */
    public static final String CLIMATE_PACKAGE_NAME
            = "com.mitsubishielectric.ahu.app.climate";

    /**
     * Constant defining class name for Infotainment State Service.
     */
    public static final String INFOTAINMENT_STATE_SERVICE_CLASS_NAME = ".InfotainmentStateService";

    /**
     * Constant for Default binder type.
     */
    public static final int BINDER_DEFAULT_TYPE = 0;

    /**
     * Constant for binder type.
     */
    public static final String BINDER_TYPE = "binderType";

    /**
     * Constant for Rear Blower Preference Name.
     */
    public static final String COMFORT_PREF = "ComfortPreference";

    /**
     * Constant for Rear Blower Preference Key.
     */
    public static final String REAR_BLOWER_MD_STS = "RearBlowerModeStatus";

    /**
     * Constant for Rear Blower Preference Key.
     */
    public static final String REAR_BLOWER_LOCK_STS = "RearBlowerLockStatus";

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for Climate1 status notification size.
     */
    public static final int CLIMATE1_STATUS_NOTIFICATION_SIZE = 1;

    /**
     * Constant for Climate2 status notification size.
     */
    public static final int CLIMATE2_STATUS_NOTIFICATION_SIZE = 9;

    /**
     * Constant for Climate3 status notification size.
     */
    public static final int CLIMATE3_STATUS_NOTIFICATION_SIZE = 2;

    /**
     * Constant for RadioB7 status notification size.
     */
    public static final int RADIOB7_STATUS_NOTIFICATION_SIZE = 4;

    /**
     * Constant for Climate8 status notification size.
     */
    public static final int CLIMATE8_STATUS_NOTIFICATION_SIZE = 7;

    /**
     * Constant to hold the value of ack timeout
     */
    public static final int HVAC_ACK_TIMEOUT = (int) (1.5 * 1000);

    /**
     * Constant to hold the value of long press timeout
     */
    public static final int HVAC_LNGPRSS_TIMEOUT = (int) (0.5 * 1000);

    /**
     * Constant to hold the value of ack timeout
     */
    public static final int HVAC_TEMP_TIMEOUT = (int) 100;

    /**
     * Constant to hold the value of request timeout
     */
    public static final int HVAC_REQUEST_TIMEOUT = 30 * 1000;

    /**
     * Constant for initial value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant for Temp unit data position value.
     */
    public static final int TEMP_UNIT_DATA_POSITION = 4;

    /**
     * Constant for press status pressed.
     */
    public static final String PRESS_STATUS_PRESSED = "Press Status is pressed";

    /**
     * Constant for press status not pressed.
     */
    public static final String PRESS_STATUS_NOT_PRESSED = "Press Status is not pressed";

    /**
     * Constant for press remote call back list empty.
     */
    public static final String REMOTE_CALL_BACK_LIST_EMPTY = "Remote call back list is empty.";

    /**
     * Constant for initial value.
     */
    public static final int PRESSED = 1;

    /**
     * Constant for SNA value.
     */
    public static final int SNA = 15;

    /**
     * Constant for Driver ATC temp Preference Key.
     */
    public static final String DRV_TEMP = "DriverTemp";

    /**
     * Constant for Driver Mtc temp Preference Key.
     */
    public static final String PSG_TEMP = "PassengerTemp";

    /**
     * Constant for Rear Atc Preference Key.
     */
    public static final String REAR_LEFT = "RearLeft";

    /**
     * Constant for Rear Atc Preference Key.
     */
    public static final String REAR_RIGHT = "RearRight";


    /**
     * Constant for CpuCom related Kind
     */
    @IntDef({
            HvacServiceConstants.HvacCpuComKindConstants.WORKING_CONDITION,
            HvacServiceConstants.HvacCpuComKindConstants.CLIMATE1_SETTING_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.CLIMATE2_SETTING_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.CLIMATE3_SETTING_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.CLIMATE8_SETTING_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.RADIOB7_SETTING_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.TEMPERATURE_UNIT,
            HvacServiceConstants.HvacCpuComKindConstants.CLIMATE_BCM_SETTING_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.SYSTEM_STATE_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.HVACA1_SETTING_STATUS,
            HvacServiceConstants.HvacCpuComKindConstants.FT_HVAC_ICS_STAT_SETTING_STATUS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface HvacCpuComKindConstants {
        //Should be unique with EtCpuComKindConstants, VehicleControlServiceConstants,
        // TripCpuComKindConstants ,VsmCpuComKindConstants and ComfortSeatServiceConstants
        int WORKING_CONDITION = 101;
        int CLIMATE1_SETTING_STATUS = 102;
        int CLIMATE2_SETTING_STATUS = 103;
        int CLIMATE3_SETTING_STATUS = 104;
        int CLIMATE8_SETTING_STATUS = 105;
        int RADIOB7_SETTING_STATUS = 106;
        int TEMPERATURE_UNIT = 107;
        int CLIMATE_BCM_SETTING_STATUS = 108;
        int SYSTEM_STATE_STATUS = 109;

        int HVACA1_SETTING_STATUS = 95;
        int FT_HVAC_ICS_STAT_SETTING_STATUS = 96;
        int R_HVAC_ICS_STAT_SETTING_STATUS = 97;
    }

    @IntDef({
            SystemStateNewConstants.SLEEP,
            SystemStateNewConstants.STANDBY,
            SystemStateNewConstants.TIMED,
            SystemStateNewConstants.IDLE,
            SystemStateNewConstants.FULL,
            SystemStateNewConstants.LOGISTIC_IDLE,
            SystemStateNewConstants.BENCH,
            SystemStateNewConstants.PARTIAL,
            SystemStateNewConstants.LOGISTIC_STANDBY,
            SystemStateNewConstants.LOGISTIC_SLEEP

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SystemStateNewConstants {
        int SLEEP = 0;
        int STANDBY = 1;
        int TIMED = 2;
        int IDLE = 3;
        int FULL = 4;
        int LOGISTIC_IDLE = 5;
        int BENCH = 6;
        int PARTIAL = 7;
        int LOGISTIC_STANDBY = 8;
        int LOGISTIC_SLEEP = 9;
    }

    /*
     * Id for Climate1 data position.
     */
    @IntDef({
            Climate1DataPosition.MAX_DEF
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Climate1DataPosition {
        int MAX_DEF = 0;
    }

    /*
     * Id for Climate2 data position.
     */
    @IntDef({
            Climate2DataPosition.AC,
            Climate2DataPosition.MAX_AC,
            Climate2DataPosition.AUTO,
            Climate2DataPosition.FT_HVAC_MD_STAT,
            Climate2DataPosition.REAR_DEF,
            Climate2DataPosition.RECRIC,
            Climate2DataPosition.HVAC_POWER,
            Climate2DataPosition.FRONT_BLOWER,
            Climate2DataPosition.SYNC
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Climate2DataPosition {
        int AC = 0;
        int MAX_AC = 1;
        int AUTO = 2;
        int FT_HVAC_MD_STAT = 3;
        int REAR_DEF = 4;
        int RECRIC = 5;
        int HVAC_POWER = 6;
        int FRONT_BLOWER = 7;
        int SYNC = 8;
    }

    /*
     * Id for HVAC_A1 data position.
     */
    @IntDef({
            HvacA1DataPosition.AC_STAT,
            HvacA1DataPosition.AUTO_STAT,
            HvacA1DataPosition.EBL_STAT,
            HvacA1DataPosition.MAX_ACSTS,
            HvacA1DataPosition.RECIRC_STAT,
            HvacA1DataPosition.SYNC_STAT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface HvacA1DataPosition {
        int AC_STAT = 0;
        int AUTO_STAT = 1;
        int EBL_STAT = 2;
        int MAX_ACSTS = 3;
        int RECIRC_STAT = 4;
        int SYNC_STAT = 5;
    }

    /*
     * Id for FT_HVAC_ICS_STAT data position.
     */
    @IntDef({
            FtHvacIcsStatDataPosition.FT_DRV_ATC_TEMP,
            FtHvacIcsStatDataPosition.FT_DRV_MTC_TEMP,
            FtHvacIcsStatDataPosition.FT_HVAC_BLW_FN_SP,
            FtHvacIcsStatDataPosition.FT_HVAC_CTRL_STAT,
            FtHvacIcsStatDataPosition.FT_HVAC_MD_STAT,
            FtHvacIcsStatDataPosition.FT_PSG_ATC_TEMP,
            FtHvacIcsStatDataPosition.FT_PSG_MTC_TEMP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface FtHvacIcsStatDataPosition {
        int FT_DRV_ATC_TEMP = 0;
        int FT_DRV_MTC_TEMP = 1;
        int FT_HVAC_BLW_FN_SP = 2;
        int FT_HVAC_CTRL_STAT = 3;
        int FT_HVAC_MD_STAT = 4;
        int FT_PSG_ATC_TEMP = 5;
        int FT_PSG_MTC_TEMP = 6;
    }

    /*
     * Id for Climate3 data position.
     */
    @IntDef({
            Climate3DataPosition.DRIVER_TEMP,
            Climate3DataPosition.PASS_TEMP
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Climate3DataPosition {
        int DRIVER_TEMP = 0;
        int PASS_TEMP = 1;
    }


    /*
     * Id for Climate8 data position.
     */
    @IntDef({
            Climate8DataPosition.REAR_HVAC_CTRL_STAT,
            Climate8DataPosition.REAR_HVAC_MD_STAT,
            Climate8DataPosition.REAR_HVAC_BLW,
            Climate8DataPosition.REAR_HVAC_LEFT_TEMP,
            Climate8DataPosition.REAR_HVAC_RIGHT_TEMP,
            Climate8DataPosition.REAR_HVAC_LOCK,
            Climate8DataPosition.REAR_HVAC_AUTO_STAT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface Climate8DataPosition {
        int REAR_HVAC_CTRL_STAT = 0;
        int REAR_HVAC_MD_STAT = 1;
        int REAR_HVAC_BLW = 2;
        int REAR_HVAC_LEFT_TEMP = 3;
        int REAR_HVAC_RIGHT_TEMP = 4;
        int REAR_HVAC_LOCK = 5;
        int REAR_HVAC_AUTO_STAT = 6;
    }

    /*
     * Id for RadioB7 data position.
     */
    @IntDef({
            RadioB7DataPosition.REAR_AUTO,
            RadioB7DataPosition.REAR_HVAC,
            RadioB7DataPosition.REAR_MODE_PANEL,
            RadioB7DataPosition.REAR_MODE_FLOOR
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RadioB7DataPosition {
        int REAR_AUTO = 0;
        int REAR_HVAC = 1;
        int REAR_MODE_PANEL = 2;
        int REAR_MODE_FLOOR = 3;
    }

    /*
     * Id for Climate8 data position.
     */
    @IntDef({
            RHvacIcsStatDataPosition.REAR_HVAC_CTRL_STAT,
            RHvacIcsStatDataPosition.REAR_HVAC_BLW_FN_SP,
            RHvacIcsStatDataPosition.REAR_HVAC_MD_STAT,
            RHvacIcsStatDataPosition.REAR_ATC_TEMP,
            RHvacIcsStatDataPosition.REAR_MTC_TEMP,
            RHvacIcsStatDataPosition.REAR_HVAC_LKOUT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface RHvacIcsStatDataPosition {
        int REAR_HVAC_CTRL_STAT = 0;
        int REAR_HVAC_BLW_FN_SP = 1;
        int REAR_HVAC_MD_STAT = 2;
        int REAR_ATC_TEMP = 3;
        int REAR_MTC_TEMP = 4;
        int REAR_HVAC_LKOUT = 5;
    }

    /*
     * Id for ClimateBcm data position.
     */
    @IntDef({
            ClimateBcmDataPosition.REAR_BLOWER_DECREMENT_BTN,
            ClimateBcmDataPosition.REAR_BLOWER_INCREMENT_BTN,
            ClimateBcmDataPosition.REAR_BLOWER_STATUS,
            ClimateBcmDataPosition.REAR_BLOWER_LOCK_STATUS,
            ClimateBcmDataPosition.REAR_BLOWER_SPEED,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ClimateBcmDataPosition {
        int REAR_BLOWER_DECREMENT_BTN = 0;
        int REAR_BLOWER_INCREMENT_BTN = 1;
        int REAR_BLOWER_STATUS = 2;
        int REAR_BLOWER_LOCK_STATUS = 3;
        int REAR_BLOWER_SPEED = 4;
    }
}
