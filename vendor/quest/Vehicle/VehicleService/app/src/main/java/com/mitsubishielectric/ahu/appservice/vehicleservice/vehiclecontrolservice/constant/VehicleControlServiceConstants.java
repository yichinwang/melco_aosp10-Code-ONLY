package com.mitsubishielectric.ahu.appservice.vehicleservice.vehiclecontrolservice.constant;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.constants.CpuComServiceConstants;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * @brief VehicleControlServiceConstants class contains all the command related to VehicleControlService.
 */
public class VehicleControlServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String TAG = "CONTROLS_SERVICE";

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant to hold the value of ack timeout (1.5sec * 1000)
     */

    public static final int CONTROL_ACK_TIMEOUT = (int) (1.5 * 1000);

    /**
     * Constant to hold the value of request timeout
     */
    public static final int CONTROL_REQUEST_TIMEOUT = 30 * 1000;

    /**
     * Constant for BodyCntrl3 status notification size.
     */
    public static final int BODY_CNTRL3_STATUS_NOTIFICATION_SIZE = 1;

    /**
     * Constant for initial value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant for initial value One.
     */
    public static final int INITIAL_VALUE_ONE = 1;

    /**
     * Constant for value Eight.
     */
    public static final int CONSTANT_VALUE_EIGHT = 8;

    /**
     * Constant for data position 3.
     */
    public static final int INDEX_TWO = 2;

    /**
     * Constant for invalid int value.
     */
    public static final int INVALID_INT_VALUE = -1;

    /**
     * Constant for press remote call back list empty.
     */
    public static final String REMOTE_CALL_BACK_LIST_EMPTY = "Remote call back list is empty.";

    /**
     * Constant of the position of Front Placard Pressure BSM in GW_B 4 status data.
     */
    public static final int GWB_4_FT_TR_PLACARD_PRESS_BSM = 0;

    /**
     * Constant of the position of Front Placard Pressure LSM in GW_B 4 status data.
     */
    public static final int GWB_4_FT_TR_PLACARD_PRESS_LSM = 1;

    /**
     * Constant of the position of Rear Placard Pressure BSM in GW_B 4 status data.
     */
    public static final int GWB_4_RR_TR_PLACARD_PRESS_BSM = 3;

    /**
     * Constant of the position of Rear Placard Pressure LSM in GW_B 4 status data.
     */
    public static final int GWB_4_RR_TR_PLACARD_PRESS_LSM = 4;

    /**
     * Constant for Placard Tire Pressure Max Value.
     */
    public static final int MAX_PLACARD_TIRE_PRESSURE = 9;

    /**
     * Constant of ec cfg value.
     */
    public static final int EC_CFG_VALUE_ONE = 1;

    /**
     * Constant of ec cfg value
     */
    public static final int EC_CFG_VALUE_TWO = 2;

    /**
     * Vehicle service shared preference.
     */
    public static final String VEHICLE_SERVICE_PREFS_FILE = "vehicle_service_prefs";

    /**
     * Vehicle service shared preference.
     */
    public static final String VEHICLE_FAVORITE_PREFS_FILE = "vehicle_favorite_prefs";

    /**
     * Vehicle service shared preference.
     */
    public static final String VEHICLE_FAVORITE_KEY = "favorite";

    /**
     * Id for Body Control3 data position.
     */
    @IntDef({
        BodyCntrl3DataPosition.EC_MIRROR_STATUS,
        BodyCntrl3DataPosition.EC_MIRROR_PNET_STATUS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface BodyCntrl3DataPosition {
        int EC_MIRROR_STATUS = 0;
        int EC_MIRROR_PNET_STATUS = 1;
    }

    /**
     * Id for GW_LIN_C_I5 data position.
     */
    @IntDef({
        GwLinCI5DataPosition.PED_EM_BRK_WARN_ACT,
        GwLinCI5DataPosition.BDL_ENBL
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface GwLinCI5DataPosition {
        int PED_EM_BRK_WARN_ACT = 0;
        int BDL_ENBL = 1;
    }

    /**
     * Id for Bed Lowering.
     */
    @IntDef({
        BedLoweringModeStatus.OFF,
        BedLoweringModeStatus.ON,
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface BedLoweringModeStatus {
        int OFF = 0;
        int ON = 1;
    }

    /**
     * Id for Body Control3 data position.
     */
    @IntDef({
        GwLinCI2DataPosition.PRESSURE_UNIT,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface GwLinCI2DataPosition {
        int PRESSURE_UNIT = 6;
    }

    /**
     * Id for Ec Mirror
     */
    @IntDef({
        CpuComServiceConstants.EcMirrorDim.DEFAULT,
        CpuComServiceConstants.EcMirrorDim.DISABLE,
        CpuComServiceConstants.EcMirrorDim.ENABLE
    })

    @Retention(RetentionPolicy.SOURCE)
    public @interface EcMirrorDim {
        byte DEFAULT = 0;
        byte DISABLE = 1;
        byte ENABLE = 2;
    }

    /**
     * Constant for CpuCom related Kind
     */
    @IntDef({
        ControlsCpuComKindConstants.WORKING_CONDITION,
        ControlsCpuComKindConstants.GW_C_I_13_SETTING_STATUS
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ControlsCpuComKindConstants {
        //Should be unique with EtCpuComKindConstants, HvacServiceConstants, TripCpuComKindConstants
        //VsmCpuComKindConstants and ComfortSeatServiceConstants
        int WORKING_CONDITION = 36;
        int BODY_CNTRL3_SETTING_STATUS = 37;
        int GW_B_1_SETTING_STATUS = 38;
        int GW_B_4_SETTING_STATUS = 39;

        int GW_C_I_13_SETTING_STATUS = 41;
    }

    /**
     * Constant for Shared Preference constant
     */
    @StringDef({
        SharedPref.POWER_SIDE_STEP_STATUS,
        SharedPref.POWER_SIDE_STEP_WORKING_CONDITION,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SharedPref {
        String POWER_SIDE_STEP_STATUS = "POWER_SIDE_STEP_STATUS";
        String POWER_SIDE_STEP_WORKING_CONDITION = "POWER_SIDE_STEP_WORKING_CONDITION";
        String THIRD_ROW_HEAD_REST = "THIRD_ROW_HEAD_REST";

    }

    /**
     * Constants for CmdIgnSts in G.Cherokee
     */
    @IntDef({
        CmdIgnStsWl.IGN_LK,
        CmdIgnStsWl.IGN_OFF_ACC,
        CmdIgnStsWl.IGN_RUN,
        CmdIgnStsWl.IGN_START,
        CmdIgnStsWl.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnStsWl {
        int IGN_LK = 1;
        int IGN_OFF_ACC = 3;
        int IGN_RUN = 4;
        int IGN_START = 5;
        int SNA = 7;
    }
}
