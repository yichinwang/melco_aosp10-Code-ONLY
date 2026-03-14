/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

public final class VCpuSendCodes {
    public static final int START_SWDL_CMD = 0x82;
    public static final int START_SWDL_SUB_CMD = 0x01;

    public static final int PREPARE_TO_MOVE_CMD = 0x82;
    public static final int PREPARE_TO_MOVE_SUB_CMD = 0x02;

    public static final int START_SW_DATA_DOWNLOAD_CMD = 0x82;
    public static final int START_SW_DATA_DOWNLOAD_SUB_CMD = 0x03;

    public static final int WRITE_SW_DATA_CMD = 0x82;
    public static final int WRITE_SW_DATA_SUB_CMD = 0x04;

    public static final int CONFIRM_THE_SCHEDULE_UPDATE_CMD = 0x82;
    public static final int CONFIRM_THE_SCHEDULE_UPDATE_SUB_CMD = 0x06;

    public static final int COMMITTING_SCHEDULE_OF_INSTALLATION_CMD = 0x82;
    public static final int COMMITTING_SCHEDULE_OF_INSTALLATION_SUB_CMD = 0x0B;

    public static final int EXECUTE_SCHEDULE_UPDATE_CMD = 0x82;
    public static final int EXECUTE_SCHEDULE_UPDATE_SUB_CMD = 0x87;

    public static final int END_SW_DATA_CMD = 0x82;
    public static final int END_SW_DATA_SUB_CMD = 0x85;

    public static final int SWDL_SECURITY_CHECK_CMD = 0x83;
    public static final int SWDL_SECURITY_CHECK_SUB_CMD = 0x01;

    public static final int END_SWDL_CMD = 0x82;
    public static final int END_SWDL_SUB_CMD = 0x8F;

    public static final int SWDL_ERROR_CMD = 0x82;
    public static final int SWDL_ERROR_SUB_CMD = 0x8E;

    public static final int ENG_MODE_REQUEST_CMD = 0xD3;
    public static final int ENG_MODE_REQUEST_SUB_CMD = 0x01;

    // Engineering mode IDs list
    //
    // V-CPU activation type acquisition request
    public static final short ENG_MODE_VCPU_TYPE_REQ = 0x07;
    // V-CPU version request
    public static final short ENG_MODE_VCPU_VERSION_REQ = 0x08;
    // Engineering mode ID 0x07 response - Official S/W mode
    public static final short ENG_MODE_VCPU_TYPE_OFFICIAL_RES = 0x01;
    // Engineering mode ID 0x07 response - PBL(SWDL Mode)
    public static final short ENG_MODE_VCPU_TYPE_SWDL_RES = 0x02;

    public static final int VIN_REQUEST_CMD = 0x85;
    public static final int VIN_REQUEST_SUB_CMD = 0x0A;
}
