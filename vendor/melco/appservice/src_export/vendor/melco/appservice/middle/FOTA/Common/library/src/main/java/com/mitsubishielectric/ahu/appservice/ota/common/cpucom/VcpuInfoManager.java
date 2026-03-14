/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.cpucom;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog.LogID;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.CpuNotificationTask;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuRecvCodes;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuSendCodes;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class VcpuInfoManager {
    public static final int VCPU_ACTIVATION_TYPE_UNKNOWN  = 0x00;
    public static final int VCPU_ACTIVATION_TYPE_OFFICIAL = 0x01;
    public static final int VCPU_ACTIVATION_TYPE_SWDL     = 0x02;

    public static final String ENGINEERING_MODE_REQUEST_TASK = "ENGINEERING MODE REQUEST";

    private static final String VCPU_DEFAULT_VERSION = "00.00.00.00.00";

    private static final int ENG_MODE_ID_SIZE = 2;
    private static final int VCPU_MODE_SIZE = 1;
    private static final int VCPU_VERSION_SIZE = 10;

    private static final int ENG_MODE_REQUEST_RETRY_COUNT = 2;
    private static final long ENG_MODE_REQUEST_RETRY_DELAY_MSEC = 3000L; // 3 sec in milliseconds

    private CpuComHelper mCpuComHelper;

    public VcpuInfoManager(CpuComHelper cpuComHelper) {
        mCpuComHelper = cpuComHelper;
    }

    /**
     * Async request for VCPU activation type, operation is performed with {@value ENG_MODE_REQUEST_RETRY_COUNT)
     * times and timeout {@value ENG_MODE_REQUEST_RETRY_DELAY_MSEC} ms. In case of negative response,
     * {@code VCPU_ACTIVATION_TYPE_UNKNOWN} is returned
     */
    public void vcpuModeRequest(IVCPUModeListener vcpuModeListener) {
        // Report about current engineering mode
        new Thread(() -> vcpuModeListener.onVCPUModeResolved(getVcpuActivationType())).start();
    }

    /**
     * Async request for VCPU version, operation is performed with {@value ENG_MODE_REQUEST_RETRY_COUNT)
     * times and timeout {@value ENG_MODE_REQUEST_RETRY_DELAY_MSEC} ms. In case of negative response,
     * {@code VCPU_DEFAULT_VERSION} is returned
     */
    public void vcpuVersionRequest(IVcpuVersionListener vcpuVersionListener) {
        new Thread(() -> vcpuVersionListener.onVersionResolved(getVcpuVersion())).start();
    }

    /**
     * Convert VCPU mode from integer to String
     */
    public static String convertVCPUMode(int mode) {
        String s = mode + "-";
        switch(mode) {
        case VCPU_ACTIVATION_TYPE_OFFICIAL:
            s += "OFFICIAL";
            break;
        case VCPU_ACTIVATION_TYPE_SWDL:
            s += "SWDL";
            break;
        default:
            s += "UNKNOWN";
            break;
        }
        return s;
    }

    private synchronized CpuCommand engModeRequest(final short engModeRequestId) {

        CommonLog.d(LogID.VIM_ENG_MODE_REQUEST);

        CpuCommand responseCpuCommand =
                mCpuComHelper.createCpuCommand(
                        VCpuRecvCodes.ENG_MODE_RESULT_CMD, VCpuRecvCodes.ENG_MODE_RESULT_SUB_CMD);

        CpuCommand sendCpuCommand =
                mCpuComHelper.createCpuCommand(
                        VCpuSendCodes.ENG_MODE_REQUEST_CMD, VCpuSendCodes.ENG_MODE_REQUEST_SUB_CMD);

        // Format of the 0xD3 0x01 command is like below:
        // 2 bytes of the Engineering Mode ID
        // N bytes of the Request Parameter (depends on Engineering Mode ID)
        ByteBuffer bb = ByteBuffer.allocate(ENG_MODE_ID_SIZE);
        bb.putShort(engModeRequestId);

        sendCpuCommand.data = bb.array();

        CpuNotificationTask task =
                new CpuNotificationTask(
                        sendCpuCommand,
                        responseCpuCommand,
                        cpuCommand -> matchResponse(engModeRequestId, cpuCommand));

        CommonLog.d(LogID.VIM_ENG_MODE_REQUEST_PAYLOAD, Arrays.toString(bb.array()));

        CpuCommand respCommand = null;

        try {
            respCommand =
                    mCpuComHelper.doWithRetry(
                            task,
                            ENGINEERING_MODE_REQUEST_TASK,
                            ENG_MODE_REQUEST_RETRY_COUNT,
                            ENG_MODE_REQUEST_RETRY_DELAY_MSEC);
        } catch (CpuComException e) {
            CommonLog.w(LogID.VIM_ENG_MODE_REQUEST_FAILED, e.toString());
        }

        return respCommand;
    }

    boolean matchResponse(short engModeRequestId, CpuCommand responce) {
        if (responce == null || responce.data == null) {
            return false;
        }
        boolean result = false;
        short responseEngModeId = ByteBuffer.wrap(responce.data,0, 2).getShort();

        switch (engModeRequestId) {
        case VCpuSendCodes.ENG_MODE_VCPU_TYPE_REQ:
            result = responseEngModeId == engModeRequestId &&
                    responce.data.length == ENG_MODE_ID_SIZE + VCPU_MODE_SIZE;
            break;
        case VCpuSendCodes.ENG_MODE_VCPU_VERSION_REQ:
            result = responseEngModeId == engModeRequestId &&
                    responce.data.length == ENG_MODE_ID_SIZE + VCPU_VERSION_SIZE;
            break;
        }

        return result;
    }

    public int getVcpuActivationType() {
        int activationType = VCPU_ACTIVATION_TYPE_UNKNOWN;

        CpuCommand respCommand = engModeRequest(VCpuSendCodes.ENG_MODE_VCPU_TYPE_REQ);

        if (matchResponse(VCpuSendCodes.ENG_MODE_VCPU_TYPE_REQ, respCommand)) {
            // data size must be 2 + 1
            activationType = (int) respCommand.data[2];
            CommonLog.d(LogID.VIM_ENG_MODE_REPLY_CMD_PAYLOAD, Arrays.toString(respCommand.data));
        }

        return activationType;
    }

    public VCPUVersion getVcpuVersion() {
        // TODO: fix me: don't use hardcoded value
        VCPUVersion vcpuVersion = new VCPUVersion(VCPU_DEFAULT_VERSION);
        CpuCommand respCommand = engModeRequest(VCpuSendCodes.ENG_MODE_VCPU_VERSION_REQ);

        if (matchResponse(VCpuSendCodes.ENG_MODE_VCPU_VERSION_REQ, respCommand)) {
            // data size must be 2 + 10
            byte[] responseBuff = Arrays.copyOfRange(respCommand.data, 2, respCommand.data.length);
            CommonLog.d(LogID.VIM_ENG_MODE_REPLY_CMD_PAYLOAD, Arrays.toString(responseBuff));
            vcpuVersion = new VCPUVersion(responseBuff);
        }

        return vcpuVersion;
    }
}
