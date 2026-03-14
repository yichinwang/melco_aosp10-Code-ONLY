/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FirewallWrapperEnum.FIREWALL_PIN;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FirewallWrapperEnum.PIN_IP_SETTINGS;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FirewallWrapperEnum.PIN_RULESET;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.FirewallWrapperEnum.UNPIN_RULESET;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.FIREWALL_WRAPPER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_NCM_IFNAME;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISACTIVE;

import android.os.IBinder;
import android.os.RemoteException;
import android.support.annotation.NonNull;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.networkcontroller.INetworkController;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FirewallWrapper {

    private static final LogdogCMS mLog = new LogdogCMSImpl(FIREWALL_WRAPPER);

    public static final int REMOVE_NO_RULES_TO_UNSET = 1;
    public static final int REMOVE_RULES_REMOVED = 2;

    private static final int PIN_RETRY = 3;
    private static final long RETRY_WAIT = 100;

    private final ArrayMap<String, List<Integer>> mFirewallRuleCounter = new ArrayMap<>();

    private final ICmsContext mCmsContext;
    private FirewallServiceManager mFirewallWrapper;

    public FirewallWrapper(@NonNull ICmsContext context) {
        mCmsContext = context;
    }

    public void setFirewallBinder(@NonNull IBinder firewallWrapper) {
        FirewallServiceManager.setBinder(firewallWrapper);
        mFirewallWrapper = createFirewallServiceManager();
    }

    @NonNull
    protected FirewallServiceManager createFirewallServiceManager() {
        return FirewallServiceManager.getInstance();
    }

    public void firewallAct(int device, boolean pin) {
        IDeviceInfoManager manager = mCmsContext.getLocalService(IDeviceInfoManager.class);
        DeviceInformation dev = manager.getDeviceInformation(device);
        if (dev != null) {
            List<String> manageableCapabilities =
                    dev.getCapabilityStatus().entrySet().stream()
                            .filter(cap -> cap.getValue() != DISACTIVE)
                            .map(Map.Entry::getKey)
                            .collect(Collectors.toList());
            firewallAct(device, manageableCapabilities, pin);
        }
    }

    public void firewallAct(int device, @NonNull List<String> capabilities, boolean pin) {
        Map<String, String> rules = new HashMap<>();
        IDeviceInfoManager manager = mCmsContext.getLocalService(IDeviceInfoManager.class);
        IWifiManager wifiManager = mCmsContext.getLocalService(IWifiManager.class);

        DeviceInformation dev = manager.getDeviceInformation(device);
        String interfaceName = wifiManager.getApInterfaceName();
        if (dev != null) {
            for (String capability : capabilities) {
                switch (capability) {
                    case DeviceInformation.DeviceCapability.CAP_CARPLAY:
                        String ncmDev = dev.getExtraData(USB_NCM_IFNAME);
                        ncmDev = ncmDev == null ? "usb0" : cutDriverPrefix(ncmDev);
                        rules.put(FirewallServiceManager.RULE_CARPLAY, ncmDev);

                        // CMS shall setup rule for wireless CP for wired case
                        // But shall not setup wired rule for wireless case
                        rules.put(FirewallServiceManager.RULE_WIFI_CARPLAY, interfaceName);
                        break;
                    case DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY:
                        rules.put(FirewallServiceManager.RULE_WIFI_CARPLAY, interfaceName);
                        break;
                    case DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO:
                        rules.put(FirewallServiceManager.RULE_WIFI_ANDROID_AUTO, interfaceName);
                        break;
                    case DeviceInformation.DeviceCapability.CAP_ANDROIDAUTO:
                        // rules.add - Documentation for Firewall Service
                        // specified empty rules for this case
                        break;
                    case DeviceInformation.DeviceCapability.CAP_CARLIFE:
                    case DeviceInformation.DeviceCapability.CAP_WIFI_CARLIFE:
                        // rules.add - FW Service carlife rules not specified
                        break;
                    default:
                        break;
                }
            }
            if (!rules.isEmpty()) {
                firewallPin(device, pin, rules);
                pinIpSettings(pin, rules);
            }
        }
    }

    // The input parameter is needed to keep the code working in case if
    // FirewallManagerService usage will be uncommented
    @SuppressWarnings("squid:S1172")
    public int cleanUpDevice(int id) {
        int result = REMOVE_NO_RULES_TO_UNSET;
        Map<String, String> rules = new ArrayMap();
        synchronized (mFirewallRuleCounter) {
            mFirewallRuleCounter.forEach(
                    (cap, devices) -> {
                        if (devices.contains(id)) {
                            rules.put(cap, "");
                        }
                    });
        }
        if (!rules.isEmpty()) {
            firewallPin(id, false, rules);
            pinIpSettings(false, rules);
            result = REMOVE_RULES_REMOVED;
        }
        return result;
    }

    private void pinIpSettings(boolean pin, @NonNull Map<String, String> rules) {
        mLog.m(PIN_IP_SETTINGS, pin, rules.keySet());
        if (rules.containsKey(FirewallServiceManager.RULE_CARPLAY)
                || rules.containsKey(FirewallServiceManager.RULE_WIFI_CARPLAY)) {
            mLog.i(PIN_IP_SETTINGS, "Contains Rule_Carplay or Rule_WiFi_Carplay");
            INetworkController networkController =
                    mCmsContext.getLocalService(INetworkController.class);

            if (pin) {
                networkController.setIpSettings();
            } else {
                networkController.resetIpSettings();
            }
        }
    }

    private int unpinRuleset(int deviceId, @NonNull String ruleName) {
        mLog.m(UNPIN_RULESET, "d:" + deviceId + ", r:" + ruleName);
        int result = FirewallServiceManager.PIN_RET_FAIL;
        try {
            synchronized (mFirewallRuleCounter) {
                List<Integer> pinned =
                        mFirewallRuleCounter.getOrDefault(ruleName, Collections.emptyList());
                boolean dropped = pinned.remove((Integer) deviceId);

                if (dropped && pinned.isEmpty()) {
                    result =
                            mFirewallWrapper == null
                                    ? FirewallServiceManager.PIN_RET_FAIL
                                    : tryRuleset(() -> mFirewallWrapper.unpinRuleset(ruleName));
                } else {
                    result = FirewallServiceManager.PIN_RET_NOTHINGTODO;
                }
            }
        } catch (RemoteException re) {
            mLog.w(UNPIN_RULESET, re);
        } catch (Exception e) {
            mLog.w(UNPIN_RULESET, e);
        }
        mLog.i(UNPIN_RULESET, "done: " + retCodeToString(result));
        return result;
    }

    private int pinRuleset(
            int deviceId, @NonNull String ruleName, @NonNull Map<Integer, String> fwParams) {
        mLog.m(PIN_RULESET, "d:" + deviceId + ", r:" + ruleName);
        int result = FirewallServiceManager.PIN_RET_FAIL;
        try {
            synchronized (mFirewallRuleCounter) {
                List<Integer> pinned =
                        mFirewallRuleCounter.computeIfAbsent(ruleName, r -> new ArrayList<>());

                if (pinned.isEmpty()) {
                    result =
                            mFirewallWrapper == null
                                    ? FirewallServiceManager.PIN_RET_FAIL
                                    : tryRuleset(
                                            () -> mFirewallWrapper.pinRuleset(ruleName, fwParams));
                } else {
                    result = FirewallServiceManager.PIN_RET_NOTHINGTODO;
                }

                if (!pinned.contains(deviceId)) {
                    pinned.add(deviceId);
                }
            }
        } catch (RemoteException re) {
            mLog.w(PIN_RULESET, re);
        } catch (Exception e) {
            mLog.w(PIN_RULESET, e);
        }
        mLog.i(PIN_RULESET, "done: " + retCodeToString(result));
        return result;
    }

    private void firewallPin(int deviceId, boolean pin, @NonNull Map<String, String> rules) {
        String logMessage = (pin ? "" : "un") + "pinRuleset(" + rules + ")";
        mLog.m(FIREWALL_PIN, logMessage);

        if (pin) {
            for (Map.Entry<String, String> rule : rules.entrySet()) {
                Map<Integer, String> params = new ArrayMap<>();
                params.put(FirewallServiceManager.PARAM_IN_INTERFACE, rule.getValue());

                pinRuleset(deviceId, rule.getKey(), params);
            }
        } else {
            for (String rule : rules.keySet()) {
                unpinRuleset(deviceId, rule);
            }
        }
    }

    @NonNull
    private static String retCodeToString(int ret) {
        String retStr;
        switch (ret) {
            case FirewallServiceManager.PIN_RET_FAIL:
                retStr = "ERROR";
                break;
            case FirewallServiceManager.PIN_RET_OK:
                retStr = "OK";
                break;
            case FirewallServiceManager.PIN_RET_NOTHINGTODO:
                retStr = "Nothing to do";
                break;
            default:
                retStr = "Unknown ERROR";
        }
        return retStr;
    }

    private int tryRuleset(@NonNull RExConsumer sup) throws RemoteException {
        int lastErr = FirewallServiceManager.PIN_RET_FAIL;
        for (int tryCounter = PIN_RETRY; tryCounter > 0; tryCounter--) {
            try {
                lastErr = sup.accept();
                if (lastErr == FirewallServiceManager.PIN_RET_FAIL) {
                    Thread.sleep(RETRY_WAIT);
                } else {
                    break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return lastErr;
    }

    @NonNull
    private String cutDriverPrefix(@NonNull String ncmDev) {
        int semi = ncmDev.lastIndexOf(":");
        return ncmDev.substring(semi + 1);
    }

    private interface RExConsumer {
        int accept() throws RemoteException;
    }
}
