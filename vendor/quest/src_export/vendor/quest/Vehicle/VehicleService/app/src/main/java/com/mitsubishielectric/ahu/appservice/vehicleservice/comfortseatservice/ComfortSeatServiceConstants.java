/**
 * @file ComfortSeatServiceConstants.java
 * @brief ComfortSeatServiceConstants class contains all the constants related to Comfort seat service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *     ALL RIGHTS RESERVED
 * @author Nagarjuna Sudi
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.comfortseatservice;

import androidx.annotation.IntDef;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;



/**
 * @brief ComfortSeatServiceConstants class contains all the constants related to Comfort seat service.
 */
public class ComfortSeatServiceConstants {

    /**
     * Constant defining TAG used in Logger.
     */
    public static final String COMFORT_SEAT_TAG = "COMFORT_SEAT_SERVICE";

    /**
     * Constant for default byte value FF.
     */
    public static final byte DEFAULT_BYTE_VALUE_FF = (byte) 0xFF;

    /**
     * Constant for default value.
     */
    public static final byte DEFAULT_BYTE_VALUE = 0x00;

    /**
     * Constant to hold the value of ack timeout
     */
    public static final int COMFORT_SEAT_ACK_TIMEOUT = (int) (1.5 * 1000);

    /**
     * Constant for Cmd Ignition sts position.
     */
    public static final int COMMAND_IGNITION_STS = 0;

    /**
     * Constant for Ess Eng Stat position.
     */
    public static final int ESS_ENG_STAT_POSITION = 1;

    /**
     * Constant for Stop Start Present position
     */
    public static final int SP_ST_PRSNT_POSITION = 5;

    /**
     * Constant for Engine Stst position.
     */
    public static final int ENGINE_STS_POSITION = 0;

    /**
     * Constant for Eng_Run_Stat position.
     */
    public static final int ENG_RUN_STAT_POSITION = 0;

    /**
     * Constant for ESS_ENG_ST position.
     */
    public static final int ESS_ENG_ST_POSITION = 1;

    /**
     * Constant for Propulsion system active position.
     */
    public static final int PROPULSION_SYSTEM_ACTIVE_POSITION = 0;

    /**
     * Constant for Comfort seat shortcut fail status.
     */
    public static final int COMFORT_SHORTCUT_FAIL_STATUS = -99;

    /**
     * Constant for Comfort seat shortcut fail status.
     */
    public static final int COMFORT_SHORTCUT_RETRY_DELAY = 6000;

    /**
     * Constant for Run position in Eng run stat property..
     */
    public static final int ENG_RUN_STAT_RUN_STATUS = 3;

    /**
     * Constant to hold zero index value.
     */
    public static final int INDEX_ZERO = 0;

    /**
     * Constant for press remote call back list empty.
     */
    public static final String REMOTE_CALL_BACK_LIST_EMPTY = "Remote call back list is empty.";

    /**
     * Constant for holding bundle extra.
     */
    public static final String BROADCAST_HMI_EXTRA = "data";

    /**
     * Constant for holding bundle extra.
     */
    public static final String BROADCAST_PERMISSION_COMFORT
            = "com.mitsubishielectric.ahu.appservice.vehicleservice.ACCESS_COMFORT_SERVICE_BROADCAST";

    /**
     * Constant to denote initial int value.
     */
    public static final int INITIAL_VALUE = 0;

    /**
     * Constant to denote initial int value.
     */
    public static final int DEFAULT_INITIAL_VALUE_ONE = 1;

    /**
     * Constant to denote initial int value.
     */
    public static final int INVALID_INT_VALUE = -1;

    /**
     * Constant to denote off button  mode.
     */
    public static final int STATE_OFF_MODE = 0;

    /**
     * Constant to denote high button mode.
     */
    public static final int HEIGHTS_THIRD_MODE = 3;

    /**
     * Constant for the level high.
     */
    public static final int LEVEL_HIGH = 3;

    /**
     * Constant for the level mid.
     */
    public static final int LEVEL_MID = 2;

    /**
     * Constant for the level low.
     */
    public static final int LEVEL_LOW = 1;

    /**
     * constant for Display status
     */
    public static final int DISPLAY_STATUS_SHOW = 0;
    /**
     * constant for Display status
     */
    public static final int DISPLAY_STATUS_DISPOSE = 2;

    /**
     * constant for driver distraction timeout
     */
    public static final int DRIVER_DISTRACTION_POPUP_TIMEOUT = 0;

    /**
     * Constant for CpuCom related Kind
     */
    @IntDef({
        ComfortSeatServiceConstants.ComfortSeatCpuComKindConstants.WORKING_CONDITION,
        ComfortSeatCpuComKindConstants.STATUS_CSWM_NOTIFICATION,
        ComfortSeatCpuComKindConstants.STATUS_CSWM_A1_NOTIFICATION
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ComfortSeatCpuComKindConstants {
        //Should be unique with EtCpuComKindConstants, TripCpuComKindConstants,
        // VsmCpuComKindConstants, HvacServiceConstants and ComfortSeatServiceConstants
        int WORKING_CONDITION = 26;
        int STATUS_CSWM_NOTIFICATION = 27;
        int BH_BCM2_NOTIFICATION = 28;
        int STATUS_CCAN3_NOTFICATION = 29;
        int HYBRID_POWER_TRAIN1_NOTIFICATION = 30;
        int STATUS_CSWM_A1_NOTIFICATION = 80;
        int GW_C_I_10_NOTIFICATION = 81;
        int GW_C_I7_NOTIFICATION = 82;
        int GW_C_I2_NOTIFICATION = 83;
    }

    /*
     * Id for Status CSWM data position.
     */
    @IntDef({
        StatusCswmDataPosition.HEATED_SEAT_FL_STATUS,
        StatusCswmDataPosition.HEATED_SEAT_FL_FAIL_STATUS,
        StatusCswmDataPosition.HEATED_SEAT_FR_STATUS,
        StatusCswmDataPosition.HEATED_SEAT_FR_FAIL_STATUS,
        StatusCswmDataPosition.VENTED_SEAT_FL_STATUS,
        StatusCswmDataPosition.VENTED_SEAT_FL_FAIL_STATUS,
        StatusCswmDataPosition.VENTED_SEAT_FR_STATUS,
        StatusCswmDataPosition.VENTED_SEAT_FR_FAIL_STATUS,
        StatusCswmDataPosition.HEATED_STEERING_WHEEL_STATUS,
        StatusCswmDataPosition.HEATED_STEERING_WHEEL_FAIL_STATUS,
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusCswmDataPosition {
        int HEATED_SEAT_FL_STATUS = 0;
        int HEATED_SEAT_FL_FAIL_STATUS = 1;
        int HEATED_SEAT_FR_STATUS = 2;
        int HEATED_SEAT_FR_FAIL_STATUS = 3;
        int VENTED_SEAT_FL_STATUS = 4;
        int VENTED_SEAT_FL_FAIL_STATUS = 5;
        int VENTED_SEAT_FR_STATUS = 6;
        int VENTED_SEAT_FR_FAIL_STATUS = 7;
        int HEATED_STEERING_WHEEL_STATUS = 8;
        int HEATED_STEERING_WHEEL_FAIL_STATUS = 9;
    }

    /*
     * Id for Status CSWM_A1 data position.
     */
    @IntDef({
            StatusCswma1DataPosition.REMSTENBL_DCS,
            StatusCswma1DataPosition.REMSTNRMLSTENBL_DCS,
            StatusCswma1DataPosition.FL_HS_STAT,
            StatusCswma1DataPosition.FR_HS_STAT,
            StatusCswma1DataPosition.FL_VS_STAT,
            StatusCswma1DataPosition.FR_VS_STAT,
            StatusCswma1DataPosition.HSW_STAT_2,
            StatusCswma1DataPosition.HSW_STAT,

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface StatusCswma1DataPosition {
        int REMSTENBL_DCS = 0;
        int REMSTNRMLSTENBL_DCS = 1;
        int FL_HS_STAT = 2;
        int FR_HS_STAT = 3;
        int FL_VS_STAT = 4;
        int FR_VS_STAT = 5;
        int HSW_STAT_2 = 6;
        int HSW_STAT = 7;
    }

    /**
     * Constant for Hsw_Stat_2
     */
    @IntDef({
            HswStat2.OFF,
            HswStat2.HSW_LO,
            HswStat2.HSW_MED,
            HswStat2.HSW_HIGH

    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface HswStat2 {
        int OFF = 0;
        int HSW_LO = 1;
        int HSW_MED = 2;
        int HSW_HIGH = 3;
    }


    /**
     * Constant for Driver side.
     */
    @IntDef({
        DriverSide.LEFT_SIDE,
        DriverSide.RIGHT_SIDE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DriverSide {
        int LEFT_SIDE = 0;
        int RIGHT_SIDE = 1;
    }

    /**
     * Constant for Driver side in Pnet.
     */
    @IntDef({
        DriverSidePnet.LEFT_SIDE_PNET,
        DriverSidePnet.RIGHT_SIDE_PNET
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface DriverSidePnet {
        int LEFT_SIDE_PNET = 1;
        int RIGHT_SIDE_PNET = 2;
    }

    /**
     * Constant for Vehicle Model.
     */
    @StringDef({
        VehicleModel.BEV,
        VehicleModel.G_CHEROKEE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface VehicleModel {
        String BEV = "500BEV";
        String G_CHEROKEE = "G.Cherokee";
    }

    /**
     * Constant for Common proxy check.
     */
    @IntDef({
        CommonProxy.ABSENT,
        CommonProxy.PRESENT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CommonProxy {
        int ABSENT = 0;
        int PRESENT = 1;
    }

    /**
     * Constant for Propulsion system active property.
     */
    @IntDef({
        ProLsnSysAtv.NOT_ACTIVE,
        ProLsnSysAtv.ACTIVE
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface ProLsnSysAtv {
        int NOT_ACTIVE = 0;
        int ACTIVE = 1;
    }

    /**
     * Constant for Command Ignition sts property.
     */
    @IntDef({
        CmdIgnSts.INTIALIZATION,
        CmdIgnSts.IGN_LK,
        CmdIgnSts.ACC,
        CmdIgnSts.RUN,
        CmdIgnSts.START,
        CmdIgnSts.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnSts {
        int INTIALIZATION = 0;
        int IGN_LK = 1;
        int ACC = 3;
        int RUN = 4;
        int START = 5;
        int SNA = 7;
    }

    /**
     * Constant for Command Ignition sts property in Pnet
     */
    @IntDef({
        CmdIgnStsPnet.IGN_LK,
        CmdIgnStsPnet.IGN_OFF_ACC,
        CmdIgnStsPnet.IGN_RUN,
        CmdIgnStsPnet.IGN_START,
        CmdIgnStsPnet.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface CmdIgnStsPnet {
        int IGN_LK = 0;
        int IGN_OFF_ACC = 3;
        int IGN_RUN = 4;
        int IGN_START = 5;
        int SNA = 7;
    }

    /**
     * Constant for Eng Eng st property.
     */
    @IntDef({
        EssEngSt.ENS_STOPPED,
        EssEngSt.ENS_REQUEST_START,
        EssEngSt.ENS_RUNNING,
        EssEngSt.END_STOP_RUNNING,
        EssEngSt.ENS_START_PRODUCTION,
        EssEngSt.ENS_START_INHIBIT,
        EssEngSt.ENS_DISABLED,
        EssEngSt.ENS_IHB_LATCH,
        EssEngSt.ENS_STARTING,
        EssEngSt.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EssEngSt {
        int ENS_STOPPED = 1;
        int ENS_REQUEST_START = 2;
        int ENS_RUNNING = 3;
        int END_STOP_RUNNING = 4;
        int ENS_START_PRODUCTION = 5;
        int ENS_START_INHIBIT = 6;
        int ENS_DISABLED = 7;
        int ENS_IHB_LATCH = 8;
        int ENS_STARTING = 9;
        int SNA = 15;
    }

    /**
     * Constant for Ess_Eng_St
     */
    @IntDef({
        EssEngStat.ENS_STOPPED,
        EssEngStat.ENS_RQ_ST,
        EssEngStat.ENS_RUN,
        EssEngStat.ENS_STOP_PEND,
        EssEngStat.ENS_ST_PRTCT,
        EssEngStat.ENS_ST_INH,
        EssEngStat.ENS_DSBL,
        EssEngStat.ENS_IHB_LATCH,
        EssEngStat.ENS_STARTING,
        EssEngStat.KEY_START,
        EssEngStat.ENS_CHANGE_MIND,
        EssEngStat.SNA,
        EssEngStat.DEFAULT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EssEngStat {
        int ENS_STOPPED = 1;
        int ENS_RQ_ST = 2;
        int ENS_RUN = 3;
        int ENS_STOP_PEND = 4;
        int ENS_ST_PRTCT = 5;
        int ENS_ST_INH = 6;
        int ENS_DSBL = 7;
        int ENS_IHB_LATCH = 8;
        int ENS_STARTING = 9;
        int KEY_START = 10;
        int ENS_CHANGE_MIND = 11;
        int SNA = 15;
        int DEFAULT = 255;
    }

    /**
     * Constant for Command Engine sts property.
     */
    @IntDef({
        EngineSts.ENGINE_OFF,
        EngineSts.ENGINE_CRACKING,
        EngineSts.ENGINE_ON,
        EngineSts.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EngineSts {
        int ENGINE_OFF = 0;
        int ENGINE_CRACKING = 1;
        int ENGINE_ON = 2;
        int SNA = 3;
    }

    /**
     * Constant for Command Eng_Run_Stat for Pnet.
     */
    @IntDef({
        EngRunStat.STOP,
        EngRunStat.START,
        EngRunStat.IDLE_UNSTBL,
        EngRunStat.IDBL_STBL,
        EngRunStat.UNLIMITED,
        EngRunStat.LIMITED,
        EngRunStat.NDEF6,
        EngRunStat.SNA
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface EngRunStat {
        int STOP = 0;
        int START = 1;
        int IDLE_UNSTBL = 2;
        int IDBL_STBL = 3;
        int UNLIMITED = 4;
        int LIMITED = 5;
        int NDEF6 = 6;
        int SNA = 7;
    }

    /**
     * Constant fpr Command Sp_St_Prsnt for Pnet
     */
    @IntDef({
        SpStPrsnt.ABSENT,
        SpStPrsnt.PRESENT
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface SpStPrsnt {
        int ABSENT = 0;
        int PRESENT = 1;
    }

    /**
     * Constant for Hybrid type property.
     */
    @IntDef({
        HybridType.NONE,
        HybridType.BEV,
        HybridType.HEV,
        HybridType.PHEV,
        HybridType.BSG48,
        HybridType.BSG12
    })
    @Retention(RetentionPolicy.SOURCE)
    public @interface HybridType {
        int NONE = 0;
        int BEV = 1;
        int HEV = 2;
        int PHEV = 3;
        int BSG48 = 4;
        int BSG12 = 5;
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
}
