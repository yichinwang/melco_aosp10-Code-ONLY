/*
 *******************************************************************************
 *
 * UsbSecurity.java
 *
 * Copyright (c) 1999-2021 Redbend. All Rights Reserved.
 *
 *******************************************************************************
 */

package com.redbend.client;
import java.io.IOException;

import com.mitsubishielectric.ahu.appservice.ota.rb.util.Log;

import static com.redbend.client.PlanFileReader.getCommandByKeyFromPlanFile;

class UsbSecurity {
    private static final String LOG_TAG = "UsbSecurity";
    private final static String USB_SECURITY_PLAN_FILE = "usb_security";
    private final static int USB_SECURITY_ACTION_Failure = 1;

    private enum E_USB_SECURITY_FILE
    {
        E_USB_Inventory("update_by_usb.json"),
        E_USB_Report("report_by_usb.json"),
        E_USB_TreeConfig("tree_config.json"),
        E_USB_DD("_dd.json"),
        E_USB_Specific(".specific"),
        E_USB_DP(".dp"),
        E_USB_DC(".dc"),
        E_USB_Unsupported("");

        private String fileName;

        E_USB_SECURITY_FILE(String inFileName) {
            this.fileName = inFileName;
        }

        public String getFileName() {
            return this.fileName;
        }
    }

    /**
     * enum for usb secure optional actions
     */
    protected enum E_USB_SECURITY_OPERATION {
        USB_OPERATION_Secure, // for secure the file
        USB_OPERATION_UnSecure; // for unsecure the file
    }

    /*
     * This function should implement some security measures (e.g. encryption, decryption, signing, signature verification, etc.)
     * that required by the customer for secure/unsecure USB data.
     * The function gets the following parameters:
     *
     *  \param  inFileToSecurePath       The path of the file that is being secured/unsecured
     *  \param  inSecureOperation    USB_OPERATION_Secure- for secure the file, USB_OPERATION_UnSecure - for unsecure the file
     *
     *  return 0 on success, 1 on failure
     *
     * Note: OEM/Integrator should replace the following implementation (that is used only for simulation purpose)
     */
     static int handleUsbSecurity(String inFileToSecurePath, E_USB_SECURITY_OPERATION inSecureOperation) {
          // for simulation purpose only
        return getSecurityResponseUsingSimulationPlan(inFileToSecurePath);
     }


    static boolean secureFile(String filePath) {
        Log.d(LOG_TAG, "secureFile(): " + filePath);

        return true;
    }

    static boolean unsecureFile(String filePath) {
        Log.d(LOG_TAG, "unsecureFile(): " + filePath);

        return true;
    }


    static int getSecurityResponseUsingSimulationPlan(String inSecurityFilePath)  {
        Log.d(LOG_TAG, "getSecurityResponseUsingSimulationPlan()");
        String filePathSplit[] = inSecurityFilePath.split("/");
        int result = USB_SECURITY_ACTION_Failure;
        if (PlanFileReader.isPlanFileExist(USB_SECURITY_PLAN_FILE) && (filePathSplit.length > 0)) {
            try {
                String securityKey = getFileType(filePathSplit[filePathSplit.length-1]).name();
                Command command = getCommandByKeyFromPlanFile(USB_SECURITY_PLAN_FILE, securityKey);
                if (command != null)
                {
                    result = command.getValue();
                    if (result != 0 && result != 2) {
                        result = USB_SECURITY_ACTION_Failure;
                    }
                }
            }
            catch (IOException e) {
                Log.d(LOG_TAG, e.getMessage());
                e.printStackTrace();
            }
        }
        return result;
    }

    private static E_USB_SECURITY_FILE getFileType(String inFileName) {
        if (inFileName.equals(E_USB_SECURITY_FILE.E_USB_TreeConfig.getFileName())) {
            return E_USB_SECURITY_FILE.E_USB_TreeConfig;
        }
        else if (inFileName.endsWith(E_USB_SECURITY_FILE.E_USB_Inventory.getFileName())) {
            return E_USB_SECURITY_FILE.E_USB_Inventory;
        }
        else if (inFileName.endsWith(E_USB_SECURITY_FILE.E_USB_Report.getFileName())) {
            return E_USB_SECURITY_FILE.E_USB_Report;
        }
        else if (inFileName.endsWith(E_USB_SECURITY_FILE.E_USB_DD.getFileName())) {
            return E_USB_SECURITY_FILE.E_USB_DD;
        }
        else if (inFileName.endsWith(E_USB_SECURITY_FILE.E_USB_Specific.getFileName())) {
            return E_USB_SECURITY_FILE.E_USB_Specific;
        }
        else if (inFileName.endsWith(E_USB_SECURITY_FILE.E_USB_DP.getFileName())) {
            return E_USB_SECURITY_FILE.E_USB_DP;
        }
        else if (inFileName.endsWith(E_USB_SECURITY_FILE.E_USB_DC.getFileName())) {
            return E_USB_SECURITY_FILE.E_USB_DC;
        }
        else {
            Log.d(LOG_TAG, "File " + inFileName + " is not security supported!");
            return E_USB_SECURITY_FILE.E_USB_Unsupported;
        }
    }
}
