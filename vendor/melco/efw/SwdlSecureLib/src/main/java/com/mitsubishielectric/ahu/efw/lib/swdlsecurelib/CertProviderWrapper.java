/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlLog.SWDL_SECURE_LIB_FUNCTION_ID;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;

/*
 *  CertProviderWrapper - wrapper above Cert Provider Service
 */
final class CertProviderWrapper implements ICertProviderWrapper {

    private final CertProviderServiceManager mCertProviderServiceManager =
            connectToCertProviderService();

    @Override
    public void init(MelcoCertType cfgType) throws RemoteException {
        if (MelcoCertType.MCPU == cfgType) {
            mCertProviderServiceManager.init(ConfigType.FOTA_MCPU);
        } else if (MelcoCertType.VCPU == cfgType) {
            mCertProviderServiceManager.init(ConfigType.FOTA_VCPU);
        } else {
            throw new IllegalStateException();
        }
    }

    @Override
    public SwdlErrorCode verifyCertificate(byte[] cert) throws RemoteException {
        SwdlErrorCode res = SwdlErrorCode.OTHER_ERROR;
        CertificateVerificationStatus status = mCertProviderServiceManager.verifyCertificate(cert);
        if (CertificateVerificationStatus.OK == status) {
            res = SwdlErrorCode.SUCCESS;
        } else {
            if (CertificateVerificationStatus.ERR_CERT_HAS_EXPIRED == status) {
                res = SwdlErrorCode.CERT_EXPIRED;
            }
        }
        return res;
    }

    /*
     * Connect to CertProvider Service
     *
     * @return CertProviderServiceManager IBinder
     */
    private static CertProviderServiceManager connectToCertProviderService() {

        CertProviderServiceManager certProvider = null;

        IBinder certProviderBinder =
                ExtSrvManager.getInstance().getService(Const.CERTPROVIDER_SERVICE);

        if (certProviderBinder != null) {
            CertProviderServiceManager.setBinder(certProviderBinder);
            certProvider = new CertProviderServiceManager();
        } else {
            MLog.e(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.CONNECTION_TO_CERT_PROVIDER_FAILED);
        }

        return certProvider;
    }
}
