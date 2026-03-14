/* COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu;

public class UpdateFailedException extends Exception {
    private int mErrorCode = 0;

    public UpdateFailedException(String message) {
        super(message);
    }

    public UpdateFailedException(String message, int error) {
        super(message);
        mErrorCode = error;
    }

    public int getErrorCode() {
        return mErrorCode;
    }
}
