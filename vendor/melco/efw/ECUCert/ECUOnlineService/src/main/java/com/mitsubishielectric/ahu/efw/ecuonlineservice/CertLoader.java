/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ecuonlineservice;

import com.mitsubishielectric.ahu.efw.lib.ecucertmgr.CertificateChain;

final class CertLoader implements ICertLoader {

    private IHTTPWrapper mHttpWrapper;

    CertLoader(IHTTPWrapper httpWrapper) {
        mHttpWrapper = httpWrapper;
    }

    @Override
    public CertificateChain downloadCert(String serialNumber) {
        return mHttpWrapper.getRequest(serialNumber);
    }
}
