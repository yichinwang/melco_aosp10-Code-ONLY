/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;

interface ICertLoader {

    /*
     * Download ECU certificate chain
     *
     * @param serialNumber - HU serial number
     *
     * @return ECU certificate chain
     */
    CertificateChain downloadCert(String serialNumber);
}
