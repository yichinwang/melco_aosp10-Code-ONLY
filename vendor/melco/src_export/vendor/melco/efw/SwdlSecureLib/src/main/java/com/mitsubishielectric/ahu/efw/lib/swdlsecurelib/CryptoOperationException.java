/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import java.security.GeneralSecurityException;

/*
 * CryptoOperationException - This exception can be used when crypto operation finish with error
 */
final class CryptoOperationException extends GeneralSecurityException {

    /*
     * Creates a CryptoOperationException with the specified cause.
     *
     * @param cause - Throwable: the cause (which is saved for later retrieval
     * by the Throwable.getCause() method). (A null value is permitted, and indicates that the
     * cause is nonexistent or unknown.)
     */
    public CryptoOperationException(Throwable cause) {
        super(cause);
    }

    /*
     * Constructs with the specified detail message
     *
     * @param errorMessage - String: the detail message.
     */
    public CryptoOperationException(String errorMessage) {
        super(errorMessage);
    }
}
