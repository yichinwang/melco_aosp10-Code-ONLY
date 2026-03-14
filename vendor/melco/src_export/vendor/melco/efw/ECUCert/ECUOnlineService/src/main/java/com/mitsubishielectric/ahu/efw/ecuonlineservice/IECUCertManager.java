/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertChainInstallStatus;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;
import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.DetailErrorCode;

interface IECUCertManager {

    /*
     * Store ECU certificate chain to Android Key Store by key alias associated
     * with initial RSA key pair
     *
     * @return detail error id of ECU cert installation procedure
     */
    DetailErrorCode importEcuCert(CertificateChain certChain);

    /*
     * Get the ECU serial number
     *
     * @return true in case of success, false otherwise
     */
    String getSerialNumber();

    /*
     * Get ECU certificate installation status
     *
     * @return ECU certificate installation status
     */
    CertChainInstallStatus getEcuCertStatus();

    /*
     * Inform, that total retrial count is maximum
     *
     * @return true in case of success, false otherwise
     */
    boolean raiseDTC();
}
