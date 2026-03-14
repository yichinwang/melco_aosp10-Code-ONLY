/**
 * @file EtServiceInterfaceConstants.java
 * @brief EtServiceInterfaceConstants class contains all the command related to EtService.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Jayadev Sirurmath
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.etservice.constant;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief EtServiceInterfaceConstants class contains all the command related to EtService.
 */
public final class EtServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "ET_SERVICE";

    /**
     * Constant of the position of ExternalTemperatureC BSM in BHBCM2 data.
     */
    public static final int EXT_TEMP_C_BSM = 2;

    /**
     * Constant of the position of ExternalTemperatureC LSM in BHBCM2 data.
     */
    public static final int EXT_TEMP_C_LSM = 3;

    /**
     * Constant of the position of ExternalTemperatureF BSM in BHBCM2 data.
     */
    public static final int EXT_TEMP_F_BSM = 4;

    /**
     * Constant of the position of ExternalTemperatureF LSM in BHBCM2 data.
     */
    public static final int EXT_TEMP_F_LSM = 5;

    /**
     * Constant of the position of ExternalTemperatureF BSM in AMB_TEMP_DISP data.
     */
    public static final int AMB_TEMP_DISP_EXT_TEMP_F_BSM = 0;

    /**
     * Constant of the position of ExternalTemperatureF LSM in AMB_TEMP_DISP data.
     */
    public static final int AMB_TEMP_DISP_EXT_TEMP_F_LSM = 1;

    /**
     * Constant of the position of ExternalTemperatureC BSM in AMB_TEMP_DISP data.
     */
    public static final int AMB_TEMP_DISP_EXT_TEMP_C_BSM = 2;

    /**
     * Constant of the position of ExternalTemperatureC LSM in AMB_TEMP_DISP data.
     */
    public static final int AMB_TEMP_DISP_EXT_TEMP_C_LSM = 3;

    /**
     * Constant of the position of ExternalTemperatureC BSM in BCM FD10 data.
     */
    public static final int BCM_FD10_EXT_TEMP_C_BSM = 1;

    /**
     * Constant of the position of ExternalTemperatureC LSM in BCM FD10 data.
     */
    public static final int BCM_FD10_EXT_TEMP_C_LSM = 2;

    /**
     * Constant of the position of ExternalTemperatureF BSM in BCM FD10 data.
     */
    public static final int BCM_FD10_EXT_TEMP_F_BSM = 3;

    /**
     * Constant of the position of ExternalTemperatureF LSM in BCM FD10 data.
     */
    public static final int BCM_FD10_EXT_TEMP_F_LSM = 4;

    /**
     * Constant of the position of ExternalTemperatureFailSts in BHBCM2 data.
     */
    public static final int EXT_TEMP_FAIL_STATUS = 6;

    /**
     * Constant for External Temperature minimum value.
     */
    public static final int EXT_TEMP_MINIMUM_VALUE = 0;

    /**
     * Constant for External Temperature maximum value.
     */
    public static final int EXT_TEMP_MAXIMUM_VALUE = 510;

    /**
     * Constant for External Temperature maximum value in PNet.
     */
    public static final int EXT_TEMP_MAXIMUM_VALUE_PNET = 254;

    /**
     * Constant for External Temperature minimum value in C.
     */
    public static final int EXT_TEMP_MINIMUM_VALUE_IN_C = -85;

    /**
     * Constant for External Temperature minimum value for both C and F.
     */
    public static final int ET_MINIMUM_VALUE = -40;

    /**
     * Constant for External Temperature maximum value in C.
     */
    public static final int EXT_TEMP_MAXIMUM_VALUE_IN_C = 170;

    /**
     * Constant for External Temperature maximum value for both C and F.
     */
    public static final int ET_MAXIMUM_VALUE = 210;

    /**
     * Constant for BCMFD10 External Temperature minimum value in C.
     */
    public static final int BCM_FD10_EXT_TEMP_MINIMUM_VALUE_IN_C = -40;

    /**
     * Constant for BCMFD10 External Temperature maximum value in C.
     */
    public static final int BCM_FD10_EXT_TEMP_MAXIMUM_VALUE_IN_C = 85;

    /**
     * Constant for BCMFD10 External Temperature minimum value in F.
     */
    public static final int BCM_FD10_EXT_TEMP_MINIMUM_VALUE_IN_F = -40;

    /**
     * Constant for BCMFD10 External Temperature maximum value in F.
     */
    public static final int BCM_FD10_EXT_TEMP_MAXIMUM_VALUE_IN_F = 185;

    /**
     * Constant for BCMFD10 External Temperature Faulted Value.
     */
    public static final int BCM_FD10_EXT_TEMP_FAULTED_VALUE = 510;

    /**
     * Constant for AMB_TEMP_DISP External Temperature Faulted Value.
     */
    public static final int AMB_TEMP_DISP_EXT_TEMP_FAULTED_VALUE = 254;

    /**
     * Constant for BCMFD10 External Temperature SNA Value.
     */
    public static final int BCM_FD10_EXT_TEMP_SNA_VALUE = 511;

    /**
     * Constant for External Temperature minimum value in F.
     */
    public static final int EXT_TEMP_MINIMUM_VALUE_IN_F = -121;

    /**
     * Constant for External Temperature maximum value in F.
     */
    public static final int EXT_TEMP_MAXIMUM_VALUE_IN_F = 389;

    /**
     * Constant for External Temperature fail status present.
     */
    public static final byte EXT_TEMP_FAIL_STATUS_PRESENT = 1;

    /**
     * Constant for BHBCM2 length.
     */
    public static final int BH_BCM2_DATA_LENGTH = 8;

    /**
     * Constant for AMB_TEMP_DISP length.
     */
    public static final int AMB_TEMP_DISP_DATA_LENGTH = 4;

    /**
     * Constant for BCMFD10 length.
     */
    public static final int BCM_FD10_DATA_LENGTH = 5;

    /**
     * Constant for BHBCM1 length.
     */
    public static final int BH_BCM1_DATA_LENGTH = 5;

    /**
     * Constant for CmdIgnSts position.
     */
    public static final int CMD_IGNITION_STATUS_POSITION = 0;

    /**
     * Constant for OperationModeSts position.
     */
    public static final int OPERATION_MODE_STATUS_POSITION = 0;

    /**
     * Constant for Ignition9 position.
     */
    public static final int IGNITION_STATUS_POSITION = 1;

    /**
     * Constant for SystemState position.
     */
    public static final int SYSTEM_STATE_STATUS_POSITION = 3;

    /**
     * Constant for CmdIgnSts position.
     */
    public static final int CMD_IGN_STATUS_POSITION = 0;

    /**
     * Constant for Blank Space.
     */
    public static final String BLANK_SPACE = " ";

    /**
     * Constant for Dashes.
     */
    public static final String DASHES = "--";

    /**
     * Constant for the position of Temperature unit in IPC notification.
     */
    public static final int TEMPERATURE_UNIT_DATA_POSITION = 17;

    /**
     * Constant for the value of EtService timer.
     */
    public static final int TIME_OUT_VALUE = 2500;

    /**
     * Constant for the invalid int value.
     */
    public static final int INVALID_INT_VALUE = -1;


    /**
     * Constant for the invalid int value.
     */
    public static final int EXTERNAL_TEMPERATURE_PRIORITY = 100;

    /**
     * Constant for the value of EtService timer.
     */
    public static final long TIMEOUT = (int) (500);

    /**
     * Default constructor.
     */
    private EtServiceConstants() {
        /**
         * Default constructor.
         */
    }

    /**
     * Constants for Operation mode status
     */
    @IntDef({
        OperationModeStatus.INVALID,
        OperationModeStatus.INITIALIZATION,
        OperationModeStatus.IGNITION_OFF_WITHOUT_KEY,
        OperationModeStatus.IGNITION_OFF,
        OperationModeStatus.IGNITION_ACC,
        OperationModeStatus.IGNITION_ON,
        OperationModeStatus.IGNITION_PRE_START,
        OperationModeStatus.IGNITION_START,
        OperationModeStatus.IGNITION_CRANKING,
        OperationModeStatus.IGNITION_ON_ENG_ON,
        OperationModeStatus.IGNITION_PRE_ACC,
        OperationModeStatus.IGNITION_PRE_OFF,
        OperationModeStatus.AUTOMATIC_CRANKING,
        OperationModeStatus.AUTOMATIC_STOP,
        OperationModeStatus.KEY_AUTHENTICATED,
        OperationModeStatus.NOT_USED,
        OperationModeStatus.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface OperationModeStatus {
        int INVALID = -1;
        int INITIALIZATION = 0;
        int IGNITION_OFF_WITHOUT_KEY = 1;
        int IGNITION_OFF = 2;
        int IGNITION_ACC = 3;
        int IGNITION_ON = 4;
        int IGNITION_PRE_START = 5;
        int IGNITION_START = 6;
        int IGNITION_CRANKING = 7;
        int IGNITION_ON_ENG_ON = 8;
        int IGNITION_PRE_ACC = 9;
        int IGNITION_PRE_OFF = 10;
        int AUTOMATIC_CRANKING = 11;
        int AUTOMATIC_STOP = 12;
        int KEY_AUTHENTICATED = 13;
        int NOT_USED = 14;
        int SNA = 15;
    }


    /**
     * Constants for CmdIgnSts
     */
    @IntDef({
        CmdIgnSts.INITIALIZATION,
        CmdIgnSts.IGN_LK,
        CmdIgnSts.ACC,
        CmdIgnSts.RUN,
        CmdIgnSts.START,
        CmdIgnSts.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnSts {
        int INITIALIZATION = 0;
        int IGN_LK = 1;
        int ACC = 3;
        int RUN = 4;
        int START = 5;
        int SNA = 7;
    }

    /**
     * Constants for CmdIgnSts in PNet
     */
    @IntDef({
        CmdIgnStsPNet.IGN_LK,
        CmdIgnStsPNet.IGN_OFF_ACC,
        CmdIgnStsPNet.IGN_RUN,
        CmdIgnStsPNet.IGN_START,
        CmdIgnStsPNet.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnStsPNet {
        int IGN_LK = 0;
        int IGN_OFF_ACC = 3;
        int IGN_RUN = 4;
        int IGN_START = 5;
        int SNA = 7;
    }

    /**
     * Constant for proxy Status
     */
    @IntDef({
        ProxyStatus.ABSENT,
        ProxyStatus.PRESENT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProxyStatus {
        int ABSENT = 0;
        int PRESENT = 1;
    }

    /**
     * Resource constants for strings.
     */
    @StringDef({
        ResourceConstant.UNIT_CELSIUS,
        ResourceConstant.UNIT_FAHRENHEIT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ResourceConstant {
        String UNIT_CELSIUS = "vf_text_unit_celsius";
        String UNIT_FAHRENHEIT = "vf_text_unit_fahrenheit";
        String EXT = "vf_service_ext_text";
        String DEGREE = "°";
    }

    /**
     * Constant for CpuCom related Kind
     */
    @IntDef({
        EtCpuComKindConstants.WORKING_CONDITION,
        EtCpuComKindConstants.ET_UNIT,
        EtCpuComKindConstants.ET_VALUE_C,
        EtCpuComKindConstants.ET_VALUE_F,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EtCpuComKindConstants {
        //Should be unique with TripCpuComKindConstants, VehicleControlServiceConstants,
        // HvacCpuComKindConstants,ComfortSeatServiceConstants and VsmCpuComKindConstants
        int WORKING_CONDITION = 16;
        int ET_UNIT = 17;
        int ET_VALUE_C = 18;
        int ET_VALUE_F = 19;
    }
}
