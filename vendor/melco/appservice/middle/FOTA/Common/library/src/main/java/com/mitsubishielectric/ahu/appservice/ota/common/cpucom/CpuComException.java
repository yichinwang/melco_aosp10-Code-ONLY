/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.cpucom;

public class CpuComException extends Exception {
    private int mErrorCode = 0;

    public CpuComException(String message) {
        super(message);
    }

    public CpuComException(String message, int error) {
        super(message);
        mErrorCode = error;
    }

    public int getErrorCode() {
        return mErrorCode;
    }
}
