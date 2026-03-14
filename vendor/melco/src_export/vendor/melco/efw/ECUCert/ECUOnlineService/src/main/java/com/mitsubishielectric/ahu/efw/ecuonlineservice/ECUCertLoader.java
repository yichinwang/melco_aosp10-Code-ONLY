/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;

final class ECUCertLoader implements IECUCertLoader {

    private IECUCertManager mEcuCertManager;
    private ICertLoader mCertLoader;

    ECUCertLoader(IECUCertManager ecuCertManager, ICertLoader certLoader) {
        mEcuCertManager = ecuCertManager;
        mCertLoader = certLoader;
    }

    @Override
    public CertificateChain downloadEcuCert() {
        return mCertLoader.downloadCert(mEcuCertManager.getSerialNumber());
    }
}
