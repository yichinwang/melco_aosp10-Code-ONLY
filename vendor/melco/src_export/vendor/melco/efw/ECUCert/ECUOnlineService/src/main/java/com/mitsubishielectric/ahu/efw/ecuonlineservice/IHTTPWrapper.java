/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;

interface IHTTPWrapper {
    /*
     * Send GET request to the certificate server
     *
     * @param serialNumber the ECU serial number to get certificate chain for
     * @return the certificate chain in case of success, null otherwise
     */
    CertificateChain getRequest(String serialNumber);

    /*
     * Send POST request to the report server
     *
     * @param serialNumber the ECU serial number to send the report for
     * @param errorId the certificate chain processing error ID
     * @param vin the VIN
     * @return true in case of success, false otherwise
     */
    boolean postRequest(String serialNumber, DetailErrorCode errorId, String vin);
}
