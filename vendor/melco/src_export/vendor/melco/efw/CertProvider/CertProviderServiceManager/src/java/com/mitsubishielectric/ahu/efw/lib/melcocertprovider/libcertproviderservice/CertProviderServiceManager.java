/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice;

import android.os.IBinder;
import android.os.RemoteException;

/*
 * CertProviderServiceManager wrapper class of CertProviderService
 */
public final class CertProviderServiceManager {
    private static ICertProviderService mService;
    private static IBinder sIBinder = null;

    private long mHandle = 0;

    /*
     * Constructor of CertProviderServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    public CertProviderServiceManager() {
        if (sIBinder != null) {
            updateBinder(sIBinder);
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    private static void updateBinder(IBinder iBinder) {
        mService = ICertProviderService.Stub.asInterface(iBinder);
        if (mService == null) {
            throw new IllegalStateException(
                    "Failed to create instance of CertProviderService, service"
                            + " is NULL, setBinder() has to be called");
        }
    }

    /*
     * This method set binder interface to CertProviderServiceManager.
     *
     * @param iBinder This is binder interface to CertProviderServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (mService != null) {
            updateBinder(iBinder);
        }
    }

    /*
     * Create and set up context
     *
     * @param configType - configuration type
     *
     * @throws IllegalStateException - if mHandle was not initialized
     * @throws RemoteException - if happen binder error
     */
    public void init(ConfigType configType) throws RemoteException, IllegalStateException {
        if (0 == mHandle) {
            if (0 == (mHandle = mService.init(configType))) {
                throw new IllegalStateException("Operation mHandle was not created");
            }
        }
    }

    /*
     * Clean up allocated resources
     */
    @Override
    protected void finalize() throws Throwable {
        if (0 != mHandle) {
            mService.finish(mHandle);
            mHandle = 0;
        }
        super.finalize();
    }

    /*
     * Verify certificate
     *
     * @param cert - certificate
     *
     * @throws RemoteException - if happen binder error
     * @throws IllegalStateException - if mHandle was not initialized
     *
     * @return error id
     */
    public CertificateVerificationStatus verifyCertificate(byte[] cert)
            throws RemoteException, IllegalStateException {
        if (0 == mHandle) {
            throw new IllegalStateException("Operation mHandle was not created");
        }
        return mService.verifyCertificate(mHandle, cert);
    }

    /*
     * Add certificate to certificate store
     *
     * @param cert - client certificate
     *
     * @throws RemoteException - if happen binder error
     * @throws IllegalStateException - if mHandle was not initialized
     *
     * @return Operation result
     */
    public boolean addCertToChain(byte[] cert) throws RemoteException, IllegalStateException {
        if (0 == mHandle) {
            throw new IllegalStateException("Operation mHandle was not created");
        }
        return mService.addCertToChain(mHandle, cert);
    }

    /*
     * Set subject name
     *
     * @param subjectName - subject name
     *
     * @throws RemoteException - if happen binder error
     * @throws IllegalStateException - if mHandle was not initialized
     *
     * @return Operation result
     */
    public boolean setSubjectName(String subjectName)
            throws RemoteException, IllegalStateException {
        if (0 == mHandle) {
            throw new IllegalStateException("Operation mHandle was not created");
        }
        return mService.setSubjectName(mHandle, subjectName);
    }
}
