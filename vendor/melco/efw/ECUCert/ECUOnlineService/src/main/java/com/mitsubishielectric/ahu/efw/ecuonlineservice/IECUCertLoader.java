/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;

interface IECUCertLoader {

    /*
     * Download ECU certificate chain
     *
     * @return ECU certificate chain
     */
    CertificateChain downloadEcuCert();
}
