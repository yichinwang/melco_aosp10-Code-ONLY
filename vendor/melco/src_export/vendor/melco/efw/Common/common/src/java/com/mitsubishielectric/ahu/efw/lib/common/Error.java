/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.common;

import android.system.OsConstants;

public final class Error {

    /**
     * Failed operation
     */
    public static final int ERR_FAILED = -1;

    /**
     * Successful operation
     */
    public static final int ERR_SUCCESS = OsConstants.EXIT_SUCCESS;

    /**
     * Invalid argument
     *
     * Some invalid argument was supplied.
     */
    public static final int ERR_INVALID_PARAM =  OsConstants.EINVAL;

    /**
     * Operation not permitted
     *
     * An attempt was made to perform an operation limited to processes with
     * appropriate privileges or to the owner of a file or other resources
     */
    public static final int ERR_PERMISSION_DENIED =  OsConstants.EPERM;

    /**
     * Permission denied
     *
     * An attempt was made to access a file in a
     * way forbidden by its file access permissions.
     */
    public static final int ERR_ACCESS_DENIED =  OsConstants.EACCES;

    /**
     * Device busy
     *
     * An attempt to use a system resource which was in use at the time
     * in a manner which would have conflicted with the request
     */
    public static final int ERR_BUSY =  OsConstants.EBUSY;

    /**
     * Operation timed out
     *
     * A request failed because the connected party did not properly
     * respond after a period of time.
     */
    public static final int ERR_TIMEOUT =  OsConstants.ETIMEDOUT;
}
