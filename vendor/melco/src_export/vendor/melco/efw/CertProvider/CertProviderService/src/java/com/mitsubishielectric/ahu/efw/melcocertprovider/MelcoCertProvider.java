/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.melcocertprovider;

import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;

public final class MelcoCertProvider {

    private MelcoCertProvider() {
        throw new IllegalStateException("Utility class");
    }

    static {
        System.loadLibrary("melcocertprovider_jni");
    }

    /*
     * Create and set up context for verification operation
     *
     * @param configType - configuration type
     *
     * @return operation handle
     */
    public static synchronized long init(ConfigType configType) {
        return nativeInit(configType.ordinal());
    }

    /*
     * Clean up and delete context
     *
     * @param handle - operation handle
     *
     * @return operation result
     */
    public static synchronized void finish(long handle) {
        nativeFinalize(handle);
    }

    /*
     * Verify certificate
     *
     * @param handle - operation handle
     * @param cert - certificate
     *
     * @return Detail error id
     */
    public static synchronized CertificateVerificationStatus verifyCertificate(
            long handle, byte[] cert) {
        return CertificateVerificationStatus.fromInt(nativeVerifyCert(handle, cert));
    }

    /*
     * Add certificate to certificate store
     *
     * @param handle - operation handle
     * @param cert - client certificate
     *
     * @return Operation result
     */
    public static synchronized boolean addCertToChain(long handle, byte[] cert) {
        return nativeAddCertToChain(handle, cert);
    }

    /*
     * Set subject name
     *
     * @param handle - operation handle
     * @param subjectName - subject name
     *
     * @return Operation result
     */
    public static synchronized boolean setSubjectName(long handle, String subjectName) {
        return nativeSetSubjectName(handle, subjectName);
    }

    private static native long nativeInit(int configType);

    private static native void nativeFinalize(long handle);

    private static native int nativeVerifyCert(long handle, byte[] cert);

    private static native boolean nativeAddCertToChain(long handle, byte[] cert);

    private static native boolean nativeSetSubjectName(long handle, String subjectName);
}
