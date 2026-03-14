/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.usb;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;

import java.io.File;

public class UpdateSettings {
    private static final String LOG_TO_USB_TRIGGER_FILE = "__getSwdlLog";
    private static final String FVC_USB_TRIGGER_FILE = "__disableFormatVersionCheck";
    private static final String LDT_TRIGGER_FILE = "vcpuUpdateForSPI";
    private static final String REBOOT_RECOVERY_MODE_FILE = "Reboot_RecoveryMode";
    private static String mUSBMountPath = "";
    private static String mFullPathToUSBUpdateFile = "";

    public static void setupUSBMountPath(String usbMountPath) {
        mUSBMountPath = usbMountPath;
        mFullPathToUSBUpdateFile = UsbUpdateFileChecker.checkUSBUpdateFile(usbMountPath, UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);
    }

    public static boolean getAutoLogAfterUpdateSuccess() {
        // Default value is false
        boolean logToUSB = MelcoPL.getAutoLogAfterUpdateSuccess();

        if (checkIsFileExists(mUSBMountPath, LOG_TO_USB_TRIGGER_FILE)) {
            logToUSB = true;
        }

        return logToUSB;
    }

    public static boolean getPkgFormatVerCheck() {
        // Default value is true
        boolean formatVersionCheck = MelcoPL.getPkgFormatVerCheck();

        if (checkIsFileExists(mUSBMountPath, FVC_USB_TRIGGER_FILE)) {
            formatVersionCheck = false;
        }

        return formatVersionCheck;
    }

    public static boolean getUseLDT() {
        // Default value is false
        boolean useLDT = (MelcoPL.getVcpuUpdateCommunicationMethod() == EVCPUBus.UART) ? false : true;

        if (checkIsFileExists(mUSBMountPath, LDT_TRIGGER_FILE)) {
            useLDT = true;
        }

        return useLDT;
    }

    public static boolean isFactoryResetRequired() {
        // Default value is false, ACTION_FACTORY_RESET not required
        boolean factoryResetRequired = false;

        if (checkIsFileExists(mUSBMountPath, REBOOT_RECOVERY_MODE_FILE)) {
            factoryResetRequired = true;
        }

        return factoryResetRequired;
    }

    public static String getFullPathToUSBUpdateFile() {
        return mFullPathToUSBUpdateFile;
    }

    private static boolean checkIsFileExists(String usbMountPath, String fileName) {
        return new File(usbMountPath, fileName).exists();
    }
}
