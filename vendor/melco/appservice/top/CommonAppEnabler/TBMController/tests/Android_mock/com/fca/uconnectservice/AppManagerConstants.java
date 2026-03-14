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
     */
    public static final String PERMISSION = "com.fca.Uconnect.CommonApp.permission.FCA_PERMISSION_PROTECT_MODE";

}
