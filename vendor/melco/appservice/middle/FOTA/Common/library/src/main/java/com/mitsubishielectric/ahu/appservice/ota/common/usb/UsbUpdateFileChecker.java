/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.usb;

import android.text.TextUtils;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_EXTENTION;
import static com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL.SW_PN_PREFIX_REGEX;


public class UsbUpdateFileChecker {
    // Regular expression file pattern for USB system update
    public static final String USB_SYSTEM_UPDATE_FILE_REGEX = "^" + SW_PN_PREFIX_REGEX + ".*\\." + SW_PN_EXTENTION + "$";
    // Regular expression file pattern for USB maps update
    public static final String USB_MAPS_UPDATE_FILE_REGEX = ".*\\.ttpkg$";

    public static String checkUSBUpdateFile(String usbMountPath, String regExpr) {

        if (regExpr.equals(USB_SYSTEM_UPDATE_FILE_REGEX)) {
            String CANArch = getCANArchByModelCode();

            // If CANArch is empty or equals 'null' then it means ModelCode is empty (default value)
            // or not exists. Otherwise it contains architecture code.
            //
            // For the both cases we need to allow to choose SW update package
            // if and only if one SW update package is present in the USB memory
            //
            // For the first case update package file name regular expression should be equal
            // ^(FCA|STLA)_R1L.*\\.swpkg$ for the second case - ^(FCA|STLA)_R1L_CANARCH_\\.swpkg$
            if (!TextUtils.isEmpty(CANArch)) {
                regExpr = regExpr.replace(".*", "_" + CANArch + "_.*");
            }
        }
        CommonLog.d(LibOtaCommonLog.LogID.UPDATE_FILE_CHECKER, "RegExpr pattern: " + regExpr);

        Pattern updateFilePattern = Pattern.compile(regExpr, Pattern.CASE_INSENSITIVE);

        String[] filePaths = null;

        try (Stream<Path> paths = Files.walk(Paths.get(usbMountPath), 1)) {
            filePaths = paths
                    .filter(path -> Files.isRegularFile(path)
                            && updateFilePattern.matcher(path.getFileName().toString()).matches())
                    .map(Path::toString)
                    .toArray(String[]::new);
        } catch (IOException | UncheckedIOException e) {
            //  TODO: Fix me: move to usb update service logs
            CommonLog.e(LibOtaCommonLog.LogID.UNABLE_TO_READ_USB_DRIVE, e.toString());
        }

        return filePaths != null ? (filePaths.length == 1 ? filePaths[0] : null) : null;
    }

    public static void checkUSBUpdateFileNonBlock(String usbMountPath, String regExpr, IUSBUpdateFileCheckingResult callback) {
        if (usbMountPath != null) {
            new Thread(() -> callback.onUpdateFileResolved(checkUSBUpdateFile(usbMountPath, regExpr))).start();
        } else {
            callback.onUpdateFileResolved(null);
        }
    }

    private static String getCANArchByModelCode() {
        String modelCode = MelcoPL.getModelCode();
        if (modelCode == null) {
            return null;
        }

        // return empty string when mode code is empty (default value)
        String CANArch = modelCode.isEmpty()
                ? modelCode : MelcoPL.getCANArchitecture(modelCode, MelcoPL.DIAG_PNL_TBL_PATH);

        return CANArch;
    }
}
