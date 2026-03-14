/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice;

import android.os.IBinder;
import android.os.RemoteException;

/*
 *  KeyMasterWrapperServiceManager wrapper class of KeyMasterWrapperService
 */
public final class KeyMasterWrapperServiceManager {
    private static IKeyMasterWrapperService mService;
    private static IBinder sIBinder = null;
    private static KeyMasterWrapperServiceManager sInstance = null;

    /*
     * Constructor of KeyMasterWrapperServiceManager
     * @throws IllegalStateException if sIBinder is null or Service is not initialized or
     */
    private KeyMasterWrapperServiceManager() {
        if (sIBinder != null) {
            updateBinder(sIBinder);
        } else {
            throw new IllegalStateException("IBinder not set");
        }
    }

    private void updateBinder(IBinder iBinder) {
        mService = IKeyMasterWrapperService.Stub.asInterface(iBinder);
        if (mService == null) {
            throw new IllegalStateException(
                    "Failed to create instance of KeyMasterWrapperService, "
                            + "service is NULL, setBinder() has to be called");
        }
    }

    /*
     * This method is entry point to get instance of KeyMasterWrapperServiceManager
     *
     * @return KeyMasterWrapperServiceManager instance.
     */
    public static synchronized KeyMasterWrapperServiceManager getInstance() {
        if (sInstance == null) {
            sInstance = new KeyMasterWrapperServiceManager();
        }
        return sInstance;
    }
    /*
     * This method set binder interface to KeyMasterWrapperServiceManager.
     *
     * @param iBinder This is binder interface to KeyMasterWrapperServiceManager.
     */
    public static void setBinder(IBinder iBinder) {
        sIBinder = iBinder;
        if (sInstance != null && mService != null) {
            sInstance.updateBinder(iBinder);
        }
    }

    /*
     * Begins a cryptographic operation using the specified key. If all is well, begin() will return
     * ReturnCode::OK and create an operation handle which must be passed to subsequent calls to
     * update(), finish() or abort().
     *
     * It is critical that each call to begin() be paired with a subsequent call to finish() or
     * abort(), to allow the keymaster implementation to clean up any internal operation state.
     * Failure to do this may leak internal state space or other internal resources and may
     * eventually cause begin() to return ReturnCode::TOO_MANY_OPERATIONS when it runs out of space
     * for operations. Any result other than ReturnCode::OK from begin(), update() or finish()
     * implicitly aborts the operation, in which case abort() need not be called (and will return
     * ReturnCode::INTERNAL_KEYMASTER_ERROR if called).
     *
     * @param algorithm - operation algorithm AES/RSA
     * @param purpose   - operation purpose ENCRYPT/DECRYPT/SIGN/VERIFY
     * @param nonce     - init vector for AES decription crypto operation or null for
     *                    others operations
     *
     * @return KeyMasterWrapperState:
     *      handle - new operation handle
     *      result - resulting ReturnCode
     *      data   - nullptr, or, in case of Purpose::ENCRYPT with AES key, initialization vector
     */
    public KeyMasterWrapperState begin(
            KeyMasterWrapperAlgorithm algorithm, KeyMasterWrapperPurpose purpose, byte[] nonce)
            throws RemoteException {
        return mService.begin(algorithm, purpose, nonce);
    }

    /*
     * Provides data to, and possibly receives output from, an ongoing cryptographic operation begun
     * with begin().
     *
     * If handle is invalid, update() will return ReturnCode::INTERNAL_KEYMASTER_ERROR.
     *
     * @param handle - operation handle
     * @param data   - input data to be processed
     *
     * @return KeyMasterWrapperState:
     *      handle - The handle returned by begin()
     *      result - resulting ReturnCode
     *      data   - output data (e.g. encrypted data), this array can be empty
     */
    public KeyMasterWrapperState update(long handle, byte[] data) throws RemoteException {
        return mService.update(handle, data);
    }

    /*
     * Finalizes a cryptographic operation begun with begin() and invalidates handle.
     *
     * Signature should only be provided when finishing Purpose::VERIFY operation.
     *
     * @param handle    - operation handle
     * @param signature - The signature to be verified if the purpose specified in the begin()
     *                    call was KeyPurpose::VERIFY or null for others operations
     *
     * @return KeyMasterWrapperState:
     *      handle - same handle as handle in input parameter, would be invalidated when
     *               finish() returns
     *      result - resulting ReturnCode
     *      data   - output data (e.g. encrypted data), this array can be empty
     */
    public KeyMasterWrapperState finish(long handle, byte[] signature) throws RemoteException {
        return mService.finish(handle, signature);
    }

    /*
     * Aborts a cryptographic operation begun with begin(), freeing all internal resources and
     * invalidating handle.
     *
     * @param handle - operation handle
     *
     * @return KeyMasterWrapperState:
     *      handle - same handle as handle in input parameter, would be invalidated
     *               when abort()returns
     *      result - resulting ReturnCode
     *      data   - nullptr
     */
    public KeyMasterWrapperState abort(long handle) throws RemoteException {
        return mService.abort(handle);
    }
}
