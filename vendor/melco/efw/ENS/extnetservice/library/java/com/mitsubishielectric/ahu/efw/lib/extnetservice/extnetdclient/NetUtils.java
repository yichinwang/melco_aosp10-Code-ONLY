/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient;

import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import libcore.net.InetAddressUtils;

public class NetUtils {

    private static final Logger mLog =
            new Logger(NetUtils.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);
    private static final String IP_ADDRESS_INCORRECT_MESSAGE = "IpAddress incorrect: ";

    private NetUtils() {}

    public static String validateIpAddress(String ipAddr) {
        String result = "";
        if (!TextUtils.isEmpty(ipAddr)) {
            String[] ip = ipAddr.split("/");
            InetAddress inetAddress = InetAddressUtils.parseNumericAddress(ip[0]);
            boolean prefixExist = ip.length == 2;
            if (prefixExist) {
                int prefix = Utils.getIntFromStr(ip[1], -1);
                if (inetAddress instanceof Inet4Address && prefix > 31
                        || inetAddress instanceof Inet6Address && prefix > 127) {
                    mLog.e("Prefix incorrect: " + ipAddr);
                    throw new IllegalArgumentException("Prefix incorrect: " + ipAddr);
                }
            }
            result = ipAddr;
        }
        return result;
    }

    public static String validateRoutingTableName(String table) {
        String err = "";
        // default table is main if not specified
        if (!TextUtils.isEmpty(table)) {
            // Table: local | main | default | number [1,255]
            // Should we parse /etc/iproute2/rt_tables to get actual table aliases ?
            switch (table) {
                case "local":
                case "main":
                case "default":
                    break;
                default:
                    try {
                        int val = Integer.parseInt(table);
                        if (val <= 0 || val > 255) {
                            err = "wrong table number " + table;
                        }
                    } catch (NumberFormatException e) {
                        err = "wrong table name " + table;
                    }
            }

            if (!err.isEmpty()) {
                mLog.e("Incorrect table: " + err);
                throw new IllegalArgumentException(err);
            }
        }
        return table;
    }

    public static boolean isIpv6(String ipAddr) {
        boolean res = false;
        if (!TextUtils.isEmpty(ipAddr)) {
            String[] ip = ipAddr.split("/");
            InetAddress inetAddress;
            try {
                inetAddress = InetAddressUtils.parseNumericAddress(ip[0]);
                if (inetAddress instanceof Inet6Address) {
                    res = true;
                }
            } catch (IllegalArgumentException e) {
                // Not a valid numeric IP
            }
        }
        return res;
    }
}
