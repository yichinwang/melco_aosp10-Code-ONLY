/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.networkcontroller;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.NETWORK_CONTROLLER_IMPL;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.NetworkControllerImplEnum.RESET_IP_SETTINGS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.NetworkControllerImplEnum.SET_IP_SETTINGS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.NetworkControllerImplEnum.STRING_SET_TO_IP_RULE_SET;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.NetworkControllerImplEnum.STRING_SET_TO_ROUTE_SET;

import android.support.annotation.NonNull;
import android.util.ArraySet;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class NetworkControllerImpl implements INetworkController {

    private static final LogdogCMS mLog = new LogdogCMSImpl(NETWORK_CONTROLLER_IMPL);
    private final ICmsContext mContext;
    private final ICppClient mICppClient;
    private final CmsExtnetdClient mCmsExtnetdClient;
    public static final String WIRED_CARPLAY_SET_IP_RULE_LIST_KEY =
            "WIRED_CARPLAY_SET_IP_RULE_LIST";
    public static final String WIRED_CARPLAY_SET_ROUTE_LIST_KEY = "WIRED_CARPLAY_SET_ROUTE_LIST";
    public static final String WIRED_CARPLAY_RESET_IP_RULE_LIST_KEY =
            "WIRED_CARPLAY_RESET_IP_RULE_LIST";
    public static final String WIRED_CARPLAY_RESET_ROUTE_LIST_KEY =
            "WIRED_CARPLAY_RESET_ROUTE_LIST";
    public static final String IP_SETTINGS_DELIMER = ",";
    public static final int IP_RULE_SETTING_PARTS = 3;

    public static final int ROUTE_SETTING_PARTS = 7;

    private static final Set<String> WIRED_CARPLAY_SET_IP_RULE_DEFAULT_LIST =
            new HashSet<>(Collections.singletonList(",fe80::/64,254"));
    private static final Set<String> WIRED_CARPLAY_SET_ROUTE_DEFAULT_LIST = new HashSet<>();
    private static final Set<String> WIRED_CARPLAY_RESET_IP_RULE_DEFAULT_LIST =
            new HashSet<>(Collections.singletonList(",fe80::/64,254"));

    private static final Set<String> WIRED_CARPLAY_RESET_ROUTE_DEFAULT_LIST = new HashSet<>();
    //  ip -6 rule del lookup main // delete rule
    //  ip -6 rule add to fe80::/64 lookup main pref 9999 // add rule

    private enum IpRuleFieldIndex {
        IFACE(0),
        IP_PREFIX(1),
        TABLE(2);
        private final int mCode;

        IpRuleFieldIndex(int code) {
            this.mCode = code;
        }

        public int getCode() {
            return mCode;
        }
    }

    private enum RouteFieldIndex {
        IP_PREFIX(0),
        GATEWAY(1),
        IFACE(2),
        PROTO(3),
        SCOPE(4),
        TABLE(5),
        SRC(6);
        private final int mCode;

        RouteFieldIndex(int code) {
            this.mCode = code;
        }

        public int getCode() {
            return mCode;
        }
    }

    public NetworkControllerImpl(@NonNull ICmsContext context, @NonNull ICppClient client) {
        mLog.m(NETWORK_CONTROLLER_IMPL);
        mContext = context;
        mICppClient = client;
        mCmsExtnetdClient = new CmsExtnetdClient(mICppClient);
    }

    @NonNull
    private Set<LinuxIpRule> stringSetToIpRuleSet(@NonNull Set<String> stringRuleSet) {
        Set<LinuxIpRule> ruleSet = new ArraySet<>();

        for (String stringRule : stringRuleSet) {
            String[] parts = stringRule.split(IP_SETTINGS_DELIMER);

            if (parts.length != IP_RULE_SETTING_PARTS) {
                mLog.i(
                        STRING_SET_TO_IP_RULE_SET,
                        "incorrect settings format for rule: " + stringRule);
            } else {
                LinuxIpRule rule =
                        new LinuxIpRule(
                                parts[IpRuleFieldIndex.IFACE.getCode()],
                                parts[IpRuleFieldIndex.IP_PREFIX.getCode()],
                                parts[IpRuleFieldIndex.TABLE.getCode()]);
                ruleSet.add(rule);
            }
        }

        return ruleSet;
    }

    @NonNull
    private Set<LinuxRoute> stringSetToRouteSet(@NonNull Set<String> stringRouteSet) {
        Set<LinuxRoute> routeSet = new ArraySet<>();

        for (String stringRoute : stringRouteSet) {
            String[] parts = stringRoute.split(IP_SETTINGS_DELIMER);

            if (parts.length != ROUTE_SETTING_PARTS) {
                mLog.i(
                        STRING_SET_TO_ROUTE_SET,
                        "incorrect settings format for rule: " + stringRoute);
            } else {
                LinuxRoute route =
                        new LinuxRoute(
                                parts[RouteFieldIndex.IP_PREFIX.getCode()],
                                parts[RouteFieldIndex.GATEWAY.getCode()],
                                parts[RouteFieldIndex.IFACE.getCode()],
                                parts[RouteFieldIndex.PROTO.getCode()],
                                parts[RouteFieldIndex.SCOPE.getCode()],
                                parts[RouteFieldIndex.TABLE.getCode()],
                                parts[RouteFieldIndex.SRC.getCode()]);

                routeSet.add(route);
            }
        }

        return routeSet;
    }

    @Override
    public void setIpSettings() {
        mLog.m(SET_IP_SETTINGS);

        Set<String> ipRuleSet =
                mContext.getSharedPreferences()
                        .getStringSet(
                                WIRED_CARPLAY_SET_IP_RULE_LIST_KEY,
                                WIRED_CARPLAY_SET_IP_RULE_DEFAULT_LIST);
        Set<String> routeSet =
                mContext.getSharedPreferences()
                        .getStringSet(
                                WIRED_CARPLAY_SET_ROUTE_LIST_KEY,
                                WIRED_CARPLAY_SET_ROUTE_DEFAULT_LIST);

        Set<LinuxIpRule> linuxIpRuleSet = stringSetToIpRuleSet(ipRuleSet);
        Set<LinuxRoute> linuxRouteSet = stringSetToRouteSet(routeSet);

        synchronized (mCmsExtnetdClient) {
            boolean connected = mCmsExtnetdClient.connect();
            if (connected) {
                try {
                    for (LinuxIpRule rule : linuxIpRuleSet) {
                        if (!mCmsExtnetdClient.addIpRule(rule)) {
                            mLog.i(SET_IP_SETTINGS, "Unable to set rule: " + rule.toString());
                        }
                    }

                    for (LinuxRoute route : linuxRouteSet) {
                        if (!mCmsExtnetdClient.addRoute(route)) {
                            mLog.i(SET_IP_SETTINGS, "Unable to set route: " + route.toString());
                        }
                    }
                } finally {
                    mCmsExtnetdClient.disconnect();
                }
            } else {
                mLog.i(SET_IP_SETTINGS, "Unable to connect");
            }
        }
    }

    @Override
    public void resetIpSettings() {
        mLog.m(RESET_IP_SETTINGS);

        Set<String> ipRuleSet =
                mContext.getSharedPreferences()
                        .getStringSet(
                                WIRED_CARPLAY_RESET_IP_RULE_LIST_KEY,
                                WIRED_CARPLAY_RESET_IP_RULE_DEFAULT_LIST);
        Set<String> routeSet =
                mContext.getSharedPreferences()
                        .getStringSet(
                                WIRED_CARPLAY_RESET_ROUTE_LIST_KEY,
                                WIRED_CARPLAY_RESET_ROUTE_DEFAULT_LIST);

        Set<LinuxIpRule> linuxIpRuleSet = stringSetToIpRuleSet(ipRuleSet);
        Set<LinuxRoute> linuxRouteSet = stringSetToRouteSet(routeSet);

        synchronized (mCmsExtnetdClient) {
            boolean connected = mCmsExtnetdClient.connect();
            if (connected) {
                try {
                    for (LinuxIpRule rule : linuxIpRuleSet) {
                        if (!mCmsExtnetdClient.removeIpRule(rule)) {
                            mLog.i(RESET_IP_SETTINGS, "Unable to remove rule: " + rule.toString());
                        }
                    }

                    for (LinuxRoute route : linuxRouteSet) {
                        if (!mCmsExtnetdClient.removeRoute(route)) {
                            mLog.i(
                                    RESET_IP_SETTINGS,
                                    "Unable to remove route: " + route.toString());
                        }
                    }
                } finally {
                    mCmsExtnetdClient.disconnect();
                }
            } else {
                mLog.i(RESET_IP_SETTINGS, "Unable to connect");
            }
        }
    }
}
