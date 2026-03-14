/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

/**
 * Tool ID list, used by ExtNetdClient to select executable, which then will be called by extnetd
 */
public final class ToolId {

    /** ID for ip tool, corresponding call: "/system/bin/ip" */
    public static final int TOOL_IP = 0;

    /** ID for iptables tool, corresponding call: "/system/bin/iptables" */
    public static final int TOOL_IPTABLES = 1;

    /** ID for ppp daemon tool, corresponding call: "/system/bin/pppd" */
    public static final int TOOL_PPPD = 2;

    /** ID for kill tool, corresponding call: "/system/bin/kill" */
    public static final int TOOL_KILL = 3;

    /** ID for ioctl call representation */
    public static final int IOCTL = 4;

    /** ID for chap secrets call representation */
    public static final int SECRETS = 5;

    private ToolId() {}
}
