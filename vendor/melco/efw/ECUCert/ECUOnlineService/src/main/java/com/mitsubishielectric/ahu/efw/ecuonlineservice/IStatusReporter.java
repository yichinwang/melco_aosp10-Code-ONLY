/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;

interface IStatusReporter {
    /*
     * Send the status report to the server
     *
     * @param errorID the certificate processing error ID
     * @return true in case of success, false otherwise
     */
    boolean sendReport(DetailErrorCode errorID);
}
