package com.mitsubishielectric.ahu.efw.cms.networkcontroller;

import static com.mitsubishielectric.ahu.efw.cms.networkcontroller.NetworkControllerImpl.WIRED_CARPLAY_RESET_IP_RULE_LIST_KEY;
import static com.mitsubishielectric.ahu.efw.cms.networkcontroller.NetworkControllerImpl.WIRED_CARPLAY_RESET_ROUTE_LIST_KEY;
import static com.mitsubishielectric.ahu.efw.cms.networkcontroller.NetworkControllerImpl.WIRED_CARPLAY_SET_IP_RULE_LIST_KEY;
import static com.mitsubishielectric.ahu.efw.cms.networkcontroller.NetworkControllerImpl.WIRED_CARPLAY_SET_ROUTE_LIST_KEY;

import static org.mockito.Mockito.spy;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.mocks.CppClientMock;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;

import junit.framework.TestCase;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class NetworkControllerImplTest extends TestCase {

    private final static String IP_RULE_IFACE = "eth0";
    private final static String IP_RULE_IP_PREFIX = "fc80::/64";
    private final static String IP_RULE_TABLE = "main";

    private final static String IP_RULE_INCORRECT_STR = IP_RULE_IFACE + "," +
            IP_RULE_IP_PREFIX;
    private final static String IP_RULE_CORRECT_STR = IP_RULE_INCORRECT_STR + "," + IP_RULE_TABLE;

    private final static String ROUTE_IP_PREFIX = "192.168.0.2/24";
    private final static String ROUTE_GATEWAY = "192.168.0.1";
    private final static String ROUTE_IFACE = "nonnull";
    private final static String ROUTE_PROTO = "proto";
    private final static String ROUTE_SCOPE = "global";
    private final static String ROUTE_TABLE = "table";
    private final static String ROUTE_SRC = "192.168.0.13";

    private final static String ROUTE_INCORRECT_STR = ROUTE_IP_PREFIX + ","
            + ROUTE_GATEWAY + ","
            + ROUTE_IFACE + ","
            + ROUTE_PROTO + ","
            + ROUTE_SCOPE + ","
            + ROUTE_TABLE;
    private final static String ROUTE_CORRECT_STR = ROUTE_INCORRECT_STR + "," + ROUTE_SRC;

    private NetworkControllerImpl mNetworkController;
    private CppClientMock mCppClient;
    private CmsContext mContext;

    public void testSetIpSettingsDefaultCorrect() {
        mNetworkController.setIpSettings();

        assertEquals(1, mCppClient.getCallCounter());
    }

    public void testResetIpSettingsDefaultCorrect() {
        mNetworkController.resetIpSettings();

        assertEquals(1, mCppClient.getCallCounter());
    }

    public void testSetIpSettingsCorrectIpRuleFormat() {
        setCorrectSetRuleRouteSettings();
        mNetworkController.setIpSettings();

        assertEquals(2, mCppClient.getCallCounter());

        String ipRuleStr = getCorrectLinuxIpRule().toCommand(true);
        String ipRuleExpected = mCppClient.getCommandsList().get(0);

        assertEquals(ipRuleStr, ipRuleExpected);
    }

    public void testResetIpSettingsCorrectIpRuleFormat() {
        setCorrectResetRuleRouteSettings();
        mNetworkController.resetIpSettings();

        assertEquals(2, mCppClient.getCallCounter());

        String ipRuleStr = getCorrectLinuxIpRule().toCommand(false);
        String ipRuleExpected = mCppClient.getCommandsList().get(0);

        assertEquals(ipRuleStr, ipRuleExpected);
    }

    public void testSetIpSettingsIncorrectIpRuleRouteFormat() {
        setIncorrectSetRuleRouteSettings();
        mNetworkController.setIpSettings();

        assertEquals(0, mCppClient.getCallCounter());
    }

    public void testResetIpSettingsIncorrectIpRuleRouteFormat() {
        setIncorrectResetRuleRouteSettings();
        mNetworkController.resetIpSettings();

        assertEquals(0, mCppClient.getCallCounter());
    }

    public void testSetIpSettingsCorrectRouteFormat() {
        setCorrectSetRuleRouteSettings();
        mNetworkController.setIpSettings();

        assertEquals(2, mCppClient.getCallCounter());

        String routeStr = getCorrectLinuxRoute().toCommand(true);
        String routeExpected =  mCppClient.getCommandsList().get(1);

        assertEquals(routeStr, routeExpected);
    }

    public void testResetIpSettingsCorrectRouteFormat() {
        setCorrectResetRuleRouteSettings();
        mNetworkController.resetIpSettings();

        assertEquals(2, mCppClient.getCallCounter());

        String routeStr = getCorrectLinuxRoute().toCommand(false);
        String routeExpected =  mCppClient.getCommandsList().get(1);

        assertEquals(routeStr, routeExpected);
    }

    public void testSetIpSettingsCommandExecutionError() {
        setCorrectSetRuleRouteSettings();
        mCppClient.setResultError();
        mNetworkController.setIpSettings();

        assertEquals(0, mCppClient.getCallCounter());
    }

    public void testResetIpSettingsCommandExecutionError() {
        setCorrectResetRuleRouteSettings();
        mCppClient.setResultError();
        mNetworkController.resetIpSettings();

        assertEquals(0, mCppClient.getCallCounter());
    }

    public void testSetIpSettingsSocketOpenError() {
        setCorrectSetRuleRouteSettings();
        mCppClient.setConnected(false);
        mNetworkController.setIpSettings();

        assertEquals(0, mCppClient.getCallCounter());
    }

    public void testResetIpSettingsSocketOpenError() {
        setCorrectResetRuleRouteSettings();
        mCppClient.setConnected(false);
        mNetworkController.resetIpSettings();

        assertEquals(0, mCppClient.getCallCounter());
    }

    private Set<String> getCorrectIpRuleSet() {
        return new HashSet<>(
                Collections.singletonList(IP_RULE_CORRECT_STR));
    }

    private Set<String> getIncorrectIpRuleSet() {
        return new HashSet<>(
                Collections.singletonList(IP_RULE_INCORRECT_STR));
    }

    private Set<String> getCorrectRouteSet() {
        return new HashSet<>(Collections.singletonList(ROUTE_CORRECT_STR));
    }

    private Set<String> getIncorrectRouteSet() {
        return new HashSet<>(Collections.singletonList(ROUTE_INCORRECT_STR));
    }

    private void setCorrectSetIpRuleSet() {
        Set<String> ipRuleSet = getCorrectIpRuleSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_SET_IP_RULE_LIST_KEY,
                ipRuleSet).apply();
    }

    private void setIncorrectSetIpRuleSet() {
        Set<String> ipRuleSet = getIncorrectIpRuleSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_SET_IP_RULE_LIST_KEY,
                ipRuleSet).apply();
    }

    private void setCorrectResetIpRuleSet() {
        Set<String> ipRuleSet = getCorrectIpRuleSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_RESET_IP_RULE_LIST_KEY,
                ipRuleSet).apply();
    }

    private void setIncorrectResetIpRuleSet() {
        Set<String> ipRuleSet = getIncorrectIpRuleSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_RESET_IP_RULE_LIST_KEY,
                ipRuleSet).apply();
    }

    private void setCorrectSetRouteSet() {
        Set<String> routeSet = getCorrectRouteSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_SET_ROUTE_LIST_KEY, routeSet).apply();
    }

    private void setIncorrectSetRouteSet() {
        Set<String> routeSet = getIncorrectRouteSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_SET_ROUTE_LIST_KEY, routeSet).apply();
    }

    private void setCorrectResetRouteSet() {
        Set<String> routeSet = getCorrectRouteSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_RESET_ROUTE_LIST_KEY, routeSet).apply();
    }

    private void setIncorrectResetRouteSet() {
        Set<String> routeSet = getIncorrectRouteSet();
        SharedPreferences sharedPreferences = mContext.getSharedPreferences();

        sharedPreferences.edit().putStringSet(WIRED_CARPLAY_RESET_ROUTE_LIST_KEY, routeSet).apply();
    }

    private LinuxIpRule getCorrectLinuxIpRule() {
        return new LinuxIpRule(IP_RULE_IFACE, IP_RULE_IP_PREFIX,
                IP_RULE_TABLE);
    }

    private LinuxRoute getCorrectLinuxRoute() {
        return new LinuxRoute(ROUTE_IP_PREFIX, ROUTE_GATEWAY, ROUTE_IFACE, ROUTE_PROTO,
                ROUTE_SCOPE, ROUTE_TABLE, ROUTE_SRC);
    }

    private void setCorrectSetRuleRouteSettings() {
        setCorrectSetIpRuleSet();
        setCorrectSetRouteSet();
    }

    private void setCorrectResetRuleRouteSettings() {
        setCorrectResetIpRuleSet();
        setCorrectResetRouteSet();
    }

    private void setIncorrectSetRuleRouteSettings() {
        setIncorrectSetIpRuleSet();
        setIncorrectSetRouteSet();
    }

    private void setIncorrectResetRuleRouteSettings() {
        setIncorrectResetIpRuleSet();
        setIncorrectResetRouteSet();
    }

    @Override
    protected void setUp() {
        mContext = spy(CmsContext.class);
        mCppClient = new CppClientMock();
        mNetworkController = new NetworkControllerImpl(mContext, mCppClient);
    }
}
