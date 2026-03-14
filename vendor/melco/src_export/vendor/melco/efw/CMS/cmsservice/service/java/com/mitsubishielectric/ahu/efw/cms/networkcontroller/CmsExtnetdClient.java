/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.networkcontroller;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsExtnetdClientEnum.ADD_IP_RULE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsExtnetdClientEnum.ADD_ROUTE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsExtnetdClientEnum.CONNECT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsExtnetdClientEnum.DISCONNECT;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsExtnetdClientEnum.REMOVE_IP_RULE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsExtnetdClientEnum.REMOVE_ROUTE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CmsExtnetdClientEnum.RUN_COMMAND;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.CMS_EXTNETD_CLIENT;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;

public class CmsExtnetdClient {

    private static final LogdogCMS mLog = new LogdogCMSImpl(CMS_EXTNETD_CLIENT);
    private static final int EXEC_RET_OK = 0;
    private final ICppClient mCppClient;

    public CmsExtnetdClient(@NonNull ICppClient client) {
        mCppClient = client;
    }

    /**
     * Adds route to the specified interface
     *
     * @param route - LinuxRoute structure with route data
     */
    public boolean addRoute(@Nullable LinuxRoute route) {
        boolean result = false;

        mLog.m(ADD_ROUTE, "route" + (route == null ? "null" : route.toString()));
        if (route != null) {
            result = runCommand(route.toCommand(true));
        }

        return result;
    }

    /**
     * Remove network route. Opposite method for #addRoute
     *
     * @param route - LinuxRoute structure with route data
     */
    public boolean removeRoute(@Nullable LinuxRoute route) {
        boolean result = false;

        mLog.m(REMOVE_ROUTE, "route" + (route == null ? "null" : route.toString()));
        if (route != null) {
            result = runCommand(route.toCommand(false));
        }

        return result;
    }

    /**
     * Add a new routing policy rule
     *
     * @param rule structure representing Ip rule parameters
     */
    public boolean addIpRule(@Nullable LinuxIpRule rule) {
        boolean result = false;

        mLog.m(ADD_IP_RULE, "rule" + (rule == null ? "null" : rule.toString()));
        if (rule != null) {
            result = runCommand(rule.toCommand(true));
        }

        return result;
    }

    /**
     * Delete routing policy rule. Opposite method for #addIpRule
     *
     * @param rule structure representing Ip rule parameters
     */
    public boolean removeIpRule(@Nullable LinuxIpRule rule) {
        boolean result = false;

        mLog.m(REMOVE_IP_RULE, "rule" + (rule == null ? "null" : rule.toString()));
        if (rule != null) {
            result = runCommand(rule.toCommand(false));
        }

        return result;
    }

    public boolean connect() {
        boolean result = mCppClient.callConnect();
        mLog.i(CONNECT, "Exec: " + result);
        return result;
    }

    public void disconnect() {
        mLog.m(DISCONNECT);
        mCppClient.callDisconnect();
    }

    private boolean runCommand(@NonNull String cmd) {
        boolean result = EXEC_RET_OK == mCppClient.callSendCommand(cmd);
        mLog.i(RUN_COMMAND, "Exec: " + result);
        return result;
    }
}
