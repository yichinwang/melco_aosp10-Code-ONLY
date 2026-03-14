/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.keyinstall;

/*
 * Class NativeMelcoKeymaster can be used by Key Key master wrapper services for access to functionality
 * of Key master wrapper
 */
final class NativeMelcoKeymaster {

    static {
        System.loadLibrary("melcokeymaster_jni");
    }

    /*
     * Crypto operations purpose which can be used by Key Master Wrapper
     */
    public enum Purpose {
        ENCRYPT,
        DECRYPT,
        SIGN,
        VERIFY
    }

    /*
     * Key Master Wrapper return code
     */
    public enum ReturnCode {
        OK,
        TOO_MANY_OPERATIONS,
        INTERNAL_KEYMASTER_ERROR,
        UNKNOWN_PURPOSE,
        INPUT_NOT_CONSUMED,
        VERIFICATION_FAILED,
        INVALID_OBJECT
    }

    /*
     * Crypto operations algorithms which can be used by Key Master Wrapper
     */
    public enum Algorithm {
        RSA,
        AES
    }

    /*
     * Result of Key Master Wrapper crypto operations begin/update/finish/abort
     */
    public final class State {
        State(long h, ReturnCode r, byte[] d) {
            handle = h;
            result = r;
            data = d;
        }

        long handle;
        ReturnCode result;
        byte[] data;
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
     * @param kblob     - Key blob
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
    public static State begin(Algorithm algorithm, byte[] kblob, Purpose purpose, byte[] nonce) {
        return n_begin(algorithm, kblob, purpose, nonce);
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
    public static State update(long handle, byte[] data) {
        return n_update(handle, data);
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
    public static State finish(long handle, byte[] signature) {
        return n_finish(handle, signature);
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
    public static State abort(long handle) {
        return n_abort(handle);
    }

    private static native State n_begin(
            Algorithm algorithm, byte[] kblob, Purpose purpose, byte[] nonce);

    private static native State n_update(long handle, byte[] data);

    private static native State n_finish(long handle, byte[] signature);

    private static native State n_abort(long handle);
}
