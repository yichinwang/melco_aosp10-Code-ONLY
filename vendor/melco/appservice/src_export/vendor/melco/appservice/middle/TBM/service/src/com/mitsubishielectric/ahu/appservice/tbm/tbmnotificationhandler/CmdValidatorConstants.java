/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBMAVC_BUILD_FOR_ARCHITECTURE;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class represented allowed cpu commands for
 * AtlMi / AtlHi / PNet notifications
 */
public final class CmdValidatorConstants {

    static final int IGNORE_DATA_LENGTH_FLAG = -1;
    private static final int TBM_CPU_CMD_ID = 0x40;
    private static final int SUB_CMD_TBM_STATUS_ATL_MI = 0x81;
    private static final int SUB_CMD_TBM_SCHEDULE_FD_2_ATL_HI = 0x82;
    private static final int SUB_CMD_TBM_FD_2_ATL_HI = 0x83;
    private static final int WIFI_CONNECTED_DEVICE_LIST_SUB_CMD_ATL_MI = 0x86;
    private static final int WIFI_ERROR_SUBCMD_ID = 0x92;
    private static final int WIFI_CONNECTED_DEVICE_LIST_SUB_CMD_ATL_HI = 0x93;
    private static final int SUB_CMD_TBM_FD_1_ATL_HI = 0x89;
    private static final int SUB_CMD_GLOB_CON = 0x94;
    private static final int SUB_CMD_GLOB_CON2 = 0x95;

    private static final int TBM_FD_1_DATA_LENGTH = 2;
    private static final int TBM_STATUS_DATA_LENGTH = 17;
    private static final int TBM_FD_2_DATA_LENGTH = 29;
    private static final int TBM_SCHEDULE_FD_2_DATA_LENGTH = 33;
    private static final int WIFI_CONNECTED_DEVICE_EXPECTED_DATA_LENGTH = 54;
    private static final int GLOB_CON_DATA_LENGTH = 10;
    private static final int GLOB_CON2_DATA_LENGTH = 4;
    private static final int EXPECTED_WIFI_ERROR_DATA_LENGTH = 1;

    private CmdValidatorConstants() {
    }

    /**
     * Contains information about cmd, subCmd and data length
     */
    public enum CommandId {
        TBM_SCHEDULE_FD_2_HI(TBM_CPU_CMD_ID, SUB_CMD_TBM_SCHEDULE_FD_2_ATL_HI,
                TBM_SCHEDULE_FD_2_DATA_LENGTH),

        TBM_FD_1_HI(TBM_CPU_CMD_ID, SUB_CMD_TBM_FD_1_ATL_HI, TBM_FD_1_DATA_LENGTH),

        TBM_FD_2_HI(TBM_CPU_CMD_ID, SUB_CMD_TBM_FD_2_ATL_HI, TBM_FD_2_DATA_LENGTH),

        TBM_STATUS_MI(TBM_CPU_CMD_ID, SUB_CMD_TBM_STATUS_ATL_MI, TBM_STATUS_DATA_LENGTH),

        ATL_MI_CONN_DEVICE_NOTIFICATION(TBM_CPU_CMD_ID,
                WIFI_CONNECTED_DEVICE_LIST_SUB_CMD_ATL_MI, IGNORE_DATA_LENGTH_FLAG),

        ATL_HI_CONN_DEVICE_NOTIFICATION(TBM_CPU_CMD_ID,
                WIFI_CONNECTED_DEVICE_LIST_SUB_CMD_ATL_HI,
                WIFI_CONNECTED_DEVICE_EXPECTED_DATA_LENGTH),

        PNET_GLOB_CON(TBM_CPU_CMD_ID, SUB_CMD_GLOB_CON, GLOB_CON_DATA_LENGTH),

        PNET_GLOB_CON2(TBM_CPU_CMD_ID, SUB_CMD_GLOB_CON2, GLOB_CON2_DATA_LENGTH),

        WIFI_ERROR_NOTIFICATION(TBM_CPU_CMD_ID, WIFI_ERROR_SUBCMD_ID,
                EXPECTED_WIFI_ERROR_DATA_LENGTH);

        public final int cmdId;
        public final int subId;
        public final int dataLength;

        CommandId(int cmd, int subCmd, int dataLength) {
            cmdId = cmd;
            subId = subCmd;
            this.dataLength = dataLength;
        }
    }

    static final List<CommandId> COMMANDS_ATL_MI = Arrays.asList(
            CommandId.TBM_STATUS_MI,
            CommandId.ATL_MI_CONN_DEVICE_NOTIFICATION);

    static final List<CommandId> COMMANDS_ATL_HI = Arrays.asList(
            CommandId.TBM_SCHEDULE_FD_2_HI,
            CommandId.TBM_FD_1_HI,
            CommandId.TBM_FD_2_HI,
            CommandId.ATL_HI_CONN_DEVICE_NOTIFICATION);

    static final List<CommandId> COMMANDS_PNET = Arrays.asList(
            CommandId.PNET_GLOB_CON,
            CommandId.PNET_GLOB_CON2,
            CommandId.ATL_MI_CONN_DEVICE_NOTIFICATION,
            CommandId.WIFI_ERROR_NOTIFICATION);

    static List<CmdValidatorConstants.CommandId> getCommandsForArchitecture(
            EArchitectureType architectureType) {
        MLog.i(TBM_FUNCTION_ID, TBMAVC_BUILD_FOR_ARCHITECTURE, architectureType.toString());
        List<CmdValidatorConstants.CommandId> result = Collections.emptyList();
        switch (architectureType) {
            case ATL_MI:
                result = COMMANDS_ATL_MI;
                break;
            case ATL_HI:
                result = COMMANDS_ATL_HI;
                break;
            case PNET:
                result = COMMANDS_PNET;
                break;
            default:
                break;
        }
        return result;
    }
}
