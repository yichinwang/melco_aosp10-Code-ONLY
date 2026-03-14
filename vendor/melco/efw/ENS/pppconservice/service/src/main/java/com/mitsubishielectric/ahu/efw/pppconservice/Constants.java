/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.pppconservice;

public final class Constants {
    public static final String TAG_PPP_SERVICE = "PppConService";
    public static final String MESSAGE_NOT_FOUND = "No Logdog message found with ID: ";

    public static final String PROP_PLUGIN_CONF_PATH = "ppp.config.userdebug.path";
    public static final String PROP_DEFAULT_CHAT_SCRIPT_PATH = "ppp.config.chat.name";
    public static final String PROP_DEFAULT_PPP_OPTIONS_PATH = "ppp.config.options.name";
    public static final String PROP_PPP_ESTABLISHMENT_TIMEOUT_MS = "ppp.op.est.timeout";
    public static final String PROP_PPP_ON_OFF_ACTION_TIMEOUT_MS = "ppp.op.action.timeout";
    public static final String PROP_PPP_MODEM_FLAG_OP_TIMEOUT_MS = "ppp.op.modem_flag.timeout";
    public static final String PROP_SYS_FS_TTY_DEV_TEMPLATE = "ppp.sysfs.dev";

    public static final int INVALID_INT_PROP_VALUE = Integer.MIN_VALUE;

    private Constants() {}
}
