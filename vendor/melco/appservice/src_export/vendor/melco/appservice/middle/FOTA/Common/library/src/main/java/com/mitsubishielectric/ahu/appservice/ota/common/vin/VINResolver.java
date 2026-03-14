/*
 * COPYRIGHT (C) 2020  MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.vin;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;

import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComException;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.CpuNotificationTask;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import static com.mitsubishielectric.ahu.appservice.ota.common.cpucom.VcpuInfoManager.VCPU_ACTIVATION_TYPE_SWDL;
import static com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuSendCodes.VIN_REQUEST_CMD;
import static com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuSendCodes.VIN_REQUEST_SUB_CMD;
import static com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuRecvCodes.VIN_REPLY_CMD;
import static com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCpuRecvCodes.VIN_REPLY_SUB_CMD;

/**
 * Resolve VIN value using different destinations.
 * Class can be used with any update service
 */
public class VINResolver {
    // VIN storing file name is hardcoded in common space
    // in order to use VINResolver with any update type service
    public static final String VIN_FILE = "/data/vendor/ota/vin";
    public static final String VIN_REQUEST_TASK = "VIN request";
    private static VcpuInfoManager mVcpuInfoManager;

    // Try to resolve HU vin
    // Returns actual VIN value String for valid or invalid VIN
    public static VIN getVIN() {
        mVcpuInfoManager = new VcpuInfoManager(new CpuComHelper());
        if (mVcpuInfoManager.getVcpuActivationType() == VCPU_ACTIVATION_TYPE_SWDL) {
            return new VIN(null);
        }

        VIN vin = getVINFromVCPU();

        if (vin.isValid()) {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Valid VIN returned by VCPU " + vin.string());
            // If VIN is valid save it to file for further usage
            saveVINToFile(vin, false);
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Invalid VIN returned by VCPU " + vin.string());
            // If VCPU returns not valid VIN read it from file
            vin = getVINFromFile();
        }

        CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Returning VIN to client " + vin.string());
        return vin;
    }

    private static VIN getVINFromFile() {
        File vinFile = new File(VIN_FILE);
        VIN vin = new VIN(null);

        if (vinFile.exists()) {
            try (FileInputStream fis = new FileInputStream(vinFile)) {
                byte v[] = new byte[VIN.VIN_LEN];
                int readed = fis.read(v, 0, v.length);
                if (readed > 0) {
                    vin = new VIN(v);
                }
            } catch (NullPointerException | IndexOutOfBoundsException | IOException e) {
                CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Cant read VIN from file due to " + new Exception().initCause(e).getCause());
            }
        }
        return vin;
    }

    private static void saveVINToFile(VIN vin, boolean isPrivateUsage) {
        File vinFile = new File(VIN_FILE);

        try (FileOutputStream fis = new FileOutputStream(vinFile)) {
            fis.write(vin.bytes());
            vinFile.setReadable(true, isPrivateUsage);
            vinFile.setWritable(true, isPrivateUsage);
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "VIN saved to file " + vin.string());
        } catch (FileNotFoundException e) {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Cant save VIN to file due to " + new Exception().initCause(e).getCause());
        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "Cant save VIN to file due to " + new Exception().initCause(e).getCause());
        }
    }

    private static VIN getVINFromVCPU() {
        VIN vin = new VIN(null);
        CpuComHelper cpuComHelper = new CpuComHelper();
        CpuCommand sendCmd = cpuComHelper.createCpuCommand(VIN_REQUEST_CMD, VIN_REQUEST_SUB_CMD);
        CpuCommand replyCmd = cpuComHelper.createCpuCommand(VIN_REPLY_CMD, VIN_REPLY_SUB_CMD);

        CpuNotificationTask task = new CpuNotificationTask(sendCmd, replyCmd);

        try {
            CpuCommand response = cpuComHelper.doWithRetry(task, VIN_REQUEST_TASK, 0, 0);
            vin = new VIN(parseVINCommand(response));
        } catch (CpuComException e) {
            CommonLog.w(LibOtaCommonLog.LogID.GENERAL_STRING, "CpuComException " + new Exception().initCause(e).getCause());
        }
        return vin;
    }

    private static byte[] parseVINCommand(CpuCommand command) {
        byte vin[] = null;
        if (matchResponse(command)) {
            vin = command.data;
        }
        return vin;
    }

    private static boolean matchResponse(CpuCommand command) {
        return command.cmd == VIN_REPLY_CMD
                && command.subCmd == VIN_REPLY_SUB_CMD;
    }
}
