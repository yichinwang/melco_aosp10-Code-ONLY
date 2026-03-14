/* COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.firewallmanager.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.FIREWALL_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_NOTHINGTODO;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.PIN_RET_OK;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_ADB_OVER_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_EQTOOL;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_EXTERNAL_LOGGING;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_NUANCE_TOOL;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_WIFI_ANDROID_AUTO;
import static com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager.RULE_WIFI_CARPLAY;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.ConditionVariable;
import android.os.IBinder;
import android.os.RemoteException;
import android.support.test.InstrumentationRegistry;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.firewallmanager.FirewallServiceManager;
import java.util.HashMap;
import java.util.Map;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class FirewallServiceManagerTest {
    private static final String TAG = "LogInstrumentedTest";

    ServiceConnection mServiceConnection;
    Context mAppContext;
    ConditionVariable mConditionVariable = new ConditionVariable();

    static final String[] nuanceRuleSet = {
        RULE_NUANCE_TOOL,
    };

    static final String[] carplayRuleSet = {
        RULE_CARPLAY,
    };

    static final String[] wifiCarplayRuleSet = {
        RULE_WIFI_CARPLAY,
    };

    static final String[] wifiAndroidAutoRuleSet = {
        RULE_WIFI_ANDROID_AUTO,
    };

    static final String[] adbOverWifiRuleSet = {
        RULE_ADB_OVER_WIFI,
    };

    static final String[] externalLoggingRuleSet = {
        RULE_EXTERNAL_LOGGING,
    };

    static final String[] eqtoolRuleSet = {
        RULE_EQTOOL,
    };

    static final String[] availableRuleSets = {
        RULE_CARPLAY,
        RULE_WIFI_CARPLAY,
        RULE_WIFI_ANDROID_AUTO,
        RULE_ADB_OVER_WIFI,
        RULE_NUANCE_TOOL,
        RULE_EXTERNAL_LOGGING,
        RULE_EQTOOL,
    };

    @Before
    public void setup() {
        Log.d(TAG, "setup");

        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        mServiceConnection =
                new ServiceConnection() {
                    @Override
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        if (binder != null) {
                            Log.i(TAG, "Connection with ESM service was established");
                            ExtSrvManager.setBinder(binder);

                            IBinder cpuBinder =
                                    ExtSrvManager.getInstance().getService(FIREWALL_SERVICE);
                            if (cpuBinder != null) {
                                Log.i(TAG, "Connection with Firewall Service was established");
                                FirewallServiceManager.setBinder(cpuBinder);
                                for (String ruleSet : availableRuleSets) {
                                    try {
                                        FirewallServiceManager.getInstance().unpinRuleset(ruleSet);
                                    } catch (RemoteException e) {
                                        Log.i(TAG, "Could not unpin " + ruleSet);
                                        e.printStackTrace();
                                    }
                                }
                                mConditionVariable.open();
                            } else {
                                throw new IllegalStateException(
                                        "Connection with Firewall Service was not established");
                            }
                        } else {
                            throw new IllegalStateException(
                                    "Connection with ESM service was not established");
                        }
                    }

                    @Override
                    public void onServiceDisconnected(ComponentName name) {}
                };
        mAppContext = InstrumentationRegistry.getTargetContext();
        mAppContext.bindService(intent, mServiceConnection, BIND_AUTO_CREATE);
        mConditionVariable.close();
        mConditionVariable.block(2000);
    }

    @After
    public void tearDown() {
        Log.d(TAG, "tearDown");
        mAppContext.unbindService(mServiceConnection);
    }

    @Test
    public void getRuleSetGoodWeather() throws Exception {
        String[] ruleSet = FirewallServiceManager.getInstance().getRuleset();
        assertThat(availableRuleSets, is(ruleSet));
    }

    @Test
    public void getActiveRuleSetEmptyGoodWeather() throws Exception {
        String[] ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));
    }

    @Test
    public void pinUnpinAdbOverWifiGoodWeather() throws Exception {
        String[] ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));

        Map<Integer, String> params = new HashMap<>();
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "softap0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");

        int pinResult =
                FirewallServiceManager.getInstance()
                        .pinRuleset(FirewallServiceManager.RULE_ADB_OVER_WIFI, params);
        assertThat(pinResult, is(PIN_RET_OK));

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(adbOverWifiRuleSet, is(ruleSet));

        int unPinResult =
                FirewallServiceManager.getInstance()
                        .unpinRuleset(FirewallServiceManager.RULE_ADB_OVER_WIFI);
        assertThat(unPinResult, is(PIN_RET_OK));

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));
    }

    @Test
    public void pinUnpinNuanceGoodWeather() throws Exception {
        String[] ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));

        Map<Integer, String> params = new HashMap<>();
        int pinResult =
                FirewallServiceManager.getInstance()
                        .pinRuleset(FirewallServiceManager.RULE_NUANCE_TOOL, params);
        assertThat(pinResult, is(PIN_RET_OK));

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(nuanceRuleSet, is(ruleSet));

        int unPinResult =
                FirewallServiceManager.getInstance()
                        .unpinRuleset(FirewallServiceManager.RULE_NUANCE_TOOL);
        assertThat(unPinResult, is(PIN_RET_OK));

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));
    }

    @Test
    public void pinUnpinCarPlayGoodWeather() throws Exception {
        String[] ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));

        Map<Integer, String> params = new HashMap<>();
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");

        int pinResult =
                FirewallServiceManager.getInstance()
                        .pinRuleset(FirewallServiceManager.RULE_CARPLAY, params);
        assertThat(pinResult, is(PIN_RET_OK));

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(carplayRuleSet, is(ruleSet));

        int unPinResult =
                FirewallServiceManager.getInstance()
                        .unpinRuleset(FirewallServiceManager.RULE_CARPLAY);
        assertThat(unPinResult, is(PIN_RET_OK));

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));
    }

    @Test
    public void pinUnpinAllGoodWeather() throws Exception {
        String[] ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));

        Map<Integer, String> params = new HashMap<>();
        params.put(
                FirewallServiceManager.PARAM_DST_ADDR_V6,
                "2001:0db8:85a3:0000:0000:8a2e:0370:7334");
        params.put(FirewallServiceManager.PARAM_DST_ADDR_V4, "172.16.2.100");
        params.put(FirewallServiceManager.PARAM_IN_INTERFACE, "usb0");
        params.put(FirewallServiceManager.PARAM_DST_PORT, "5000");
        params.put(FirewallServiceManager.PARAM_PROTOCOL, "tcp");

        for (String oneRuleSet : availableRuleSets) {
            int pinResult = FirewallServiceManager.getInstance().pinRuleset(oneRuleSet, params);
            assertThat(pinResult, is(PIN_RET_OK));
        }

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(availableRuleSets.length, is(ruleSet.length));

        for (String oneRuleSet : availableRuleSets) {
            int pinResult = FirewallServiceManager.getInstance().pinRuleset(oneRuleSet, params);
            assertThat(pinResult, is(PIN_RET_NOTHINGTODO));
        }

        for (String oneRuleSet : availableRuleSets) {
            int unPinResult = FirewallServiceManager.getInstance().unpinRuleset(oneRuleSet);
            assertThat(unPinResult, is(PIN_RET_OK));
        }

        for (String oneRuleSet : availableRuleSets) {
            int unPinResult = FirewallServiceManager.getInstance().unpinRuleset(oneRuleSet);
            assertThat(unPinResult, is(PIN_RET_NOTHINGTODO));
        }

        ruleSet = FirewallServiceManager.getInstance().getActiveRuleset();
        assertThat(new String[0], is(ruleSet));
    }
}
