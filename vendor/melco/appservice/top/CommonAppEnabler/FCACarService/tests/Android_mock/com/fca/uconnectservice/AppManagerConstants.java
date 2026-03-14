/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice;

public class AppManagerConstants {

    /**
     * ACTION_CHECK_SAM - SAM status check action. Use with intent to request SAM status
     */
    public static final String ACTION_CHECK_SAM = "com.fca.Uconnect.CommonApp.CHECK_SAM";
    /**
     * ACTION_SEND_SAM - action which is used in intent filter for receiver registration for
     * requesting SAM status
     */
    public static final String ACTION_SEND_SAM = "com.fca.Uconnect.CommonApp.SAM_STATUS";
    /**
     * EXTRA_PACKAGE_NAME - use this extra tag in intent to obtain current SAM status. It
     * provides information about who need to receive SAM status
     */
    public static final String EXTRA_PACKAGE_NAME = "com.fca.Uconnect.CommonApp.extra.PACKAGE";
    /**
     * EXTRA_SAM - use this extra tag in intent to obtain current SAM status
     */
    public static final String EXTRA_SAM = "com.fca.Uconnect.CommonApp.extra.SAM";
    /**
     * PACKAGE_APP_MANAGER - use this package to perform request SAM status
     */
    public static final String PACKAGE_APP_MANAGER = "com.fca.uconnectservice";
    /**
     * PERMISSION - A permission that a receiver must hold in order to be able to receive broadcasted information
     *
     * @deprecated set permission as {@link #PERMISSION_SAM_STATUS}
     */
    @Deprecated
    public static final String PERMISSION = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROTECT_MODE";

    /**
     * PERMISSION_SAM_STATUS - A permission that a receiver must hold in order to be able to receive broadcasted information
     */
    public static final String PERMISSION_SAM_STATUS = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROTECT_MODE";

    /**
     * ACTION_ALL_APP_SUSPENDED - An action from FCAPowerManager that notifies AppManager
     */
    public static final String ACTION_ALL_APP_SUSPENDED = "com.fca.Uconnect.CommonApp.ACTION_ALL_APP_SUSPENDED";

    /**
     * PERMISSION_ALL_APP_SUSPENDED - A permission that a receiver must hold in order to be able to receive broadcasted information
     * from FCAPowerManager
     */
    public static final String PERMISSION_ALL_APP_SUSPENDED = "com.fca.Uconnect.CommonApp.permission.PERMISSION_ALL_APP_SUSPENDED";

}
