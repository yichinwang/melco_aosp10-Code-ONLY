/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

public final class VCpuRecvCodes {
    public static final int START_SWDL_CMD = 0x82;
    public static final int START_SWDL_SUB_CMD = 0x81;

    public static final int PREPARE_TO_MOVE_CMD = 0x82;
    public static final int PREPARE_TO_MOVE_SUB_CMD = 0x82;

    public static final int START_SW_DATA_DOWNLOAD_CMD = 0x82;
    public static final int START_SW_DATA_DOWNLOAD_SUB_CMD = 0x83;

    public static final int WRITE_SW_DATA_CMD = 0x82;
    public static final int WRITE_SW_DATA_SUB_CMD = 0x84;

    public static final int CONFIRM_THE_SCHEDULE_UPDATE_CMD = 0x82;
    public static final int CONFIRM_THE_SCHEDULE_UPDATE_SUB_CMD = 0x86;

    public static final int COMMITTING_SCHEDULE_OF_INSTALLATION_CMD = 0x82;
    public static final int COMMITTING_SCHEDULE_OF_INSTALLATION_SUB_CMD = 0x8B;

    public static final int SWDL_SECURITY_CHECK_CMD = 0x83;
    public static final int SWDL_SECURITY_CHECK_SUB_CMD = 0x81;

    public static final int RESULT_OF_SWDL_CMD = 0x82;
    public static final int RESULT_OF_SWDL_SUB_CMD = 0x8D;

    public static final int ENG_MODE_RESULT_CMD = 0xD3;
    public static final int ENG_MODE_RESULT_SUB_CMD = 0x81;

    public static final int VIN_REPLY_CMD = 0x85;
    public static final int VIN_REPLY_SUB_CMD = 0x8A;
}
