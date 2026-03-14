package com.mitsubishielectric.ahu.efw.lib.common;

import android.system.OsConstants;

public final class Error {
    public static final int ERR_FAILED = -1;
    public static final int ERR_SUCCESS;
    public static final int ERR_INVALID_PARAM;
    public static final int ERR_PERMISSION_DENIED;
    public static final int ERR_ACCESS_DENIED;
    public static final int ERR_BUSY;
    public static final int ERR_TIMEOUT;

    public Error() {
    }

    static {
        ERR_SUCCESS = OsConstants.EXIT_SUCCESS;
        ERR_INVALID_PARAM = OsConstants.EINVAL;
        ERR_PERMISSION_DENIED = OsConstants.EPERM;
        ERR_ACCESS_DENIED = OsConstants.EACCES;
        ERR_BUSY = OsConstants.EBUSY;
        ERR_TIMEOUT = OsConstants.ETIMEDOUT;
    }
}
