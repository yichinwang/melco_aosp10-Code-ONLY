/**
 * @file WifiClientManagerTest.java
 * @brief test class for WifiClientManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.wifi.ScanResult;
import android.net.wifi.SupplicantState;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;
import android.os.Parcel;

import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WiFiDetailsModel;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * @brief test class for WifiClientManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, WifiClientSettingsLogIds.class,
//      ConnectionManagementServiceManager.class
})
public class WifiClientManagerTest {

    @Mock
    LogUtility mLogUtility;

//    @Mock
    ConnectionManagementServiceManager cmsManager;
    /**
     * Instance of IWiFiDetailsModel.
     */
    @Mock
    private IWiFiDetailsModel mIWiFiDetailsModel;
    /**
     * Instance of WifiManager.
     */
    @Mock
    private WifiManager mWifiManager;
    /**
     * Instance of Intent.
     */
    @Mock
    private Intent mIntent;
    /**
     * Instance of Context.
     */
    @Mock
    private Context mContext;
    /**
     * Instance of WifiClientManager.
     */
    @Mock
    private WifiClientManager mWifiClientManager;
    /**
     * HashMap of Wifi Data List.
     */
    @Mock
    private HashMap<String, WiFiData> mWifiDataList;
    /**
     *List of Wifi Scan Result.
     */
    @Mock
    private List<WiFiData> mScanResultsList = new ArrayList<>();
    /**
     *List to store available wifi networks.
     */
    @Mock
    private final ArrayList<WiFiData> mWifiList = new ArrayList<>();

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception {
        Field field = WifiClientSettingsActivity.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mWifiClientManager);
    }

    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mWifiClientManager, value);
    }

    /**
     * @brief method which runs before the test begins.
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(WifiClientSettingsLogIds.class);
//        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        MockitoAnnotations.initMocks(this);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
//        when(ConnectionManagementServiceManager.getInstance()).thenReturn(cmsManager);
//        PowerMockito.suppress(methodsDeclaredIn(ConnectionManagementServiceManager.class));
//        when(mContext.getSystemService(Context.WIFI_SERVICE)).thenReturn(mWifiManager);
//        cmsManager = mock(ConnectionManagementServiceManager.class);
        mWifiClientManager = new WifiClientManager(mContext, mIWiFiDetailsModel);
        setPrivateField("mWifiManager", mock(WifiManager.class));
        setPrivateField("mLogUtility", mLogUtility);
//        setPrivateField("mCmsManager", mock(ConnectionManagementServiceManager.class));


        //testing

        Method ragisterScanIntentFilters = mWifiClientManager.getClass().getDeclaredMethod("registerScanIntentFilters");
        ragisterScanIntentFilters.setAccessible(true);
        ragisterScanIntentFilters.invoke(mWifiClientManager);
    }

    /**
     * @brief method to test isWiFiEnabled() with return value true.
     */
    @Test
    public void test_isWiFiEnabled_True() throws NoSuchFieldException, IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.isWifiEnabled()).thenReturn(true);
        Assert.assertEquals(true, mWifiClientManager.isWiFiEnabled());
    }

    /**
     * @brief method to test isWiFiEnabled() with return value false.
     */
    @Test
    public void test_isWiFiEnabled_False() throws NoSuchFieldException, IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.isWifiEnabled()).thenReturn(false);
        mWifiClientManager.isWiFiEnabled();
        Assert.assertEquals(false, mWifiClientManager.isWiFiEnabled());
    }

    /**
     * @brief method to test enableWifi() with wifi status true.
     */
    @Test
    public void test_enableWiFi_True() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mWifiManager", mWifiManager);
        mWifiClientManager.enableWiFi();
        when(mWifiManager.isWifiEnabled()).thenReturn(true);

        verify(mWifiManager, times(1)).isWifiEnabled();
    }

    /**
     * @brief method to test enableWifi() with wifi status false.
     */
    @Test
    public void test_enableWiFi_False() throws NoSuchFieldException, IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.isWifiEnabled()).thenReturn(false);
        mWifiClientManager.enableWiFi();
        verify(mWifiManager, times(1)).setWifiEnabled(true);
    }

    /**
     * @brief method to test disableWifi() with wifi status true.
     */
    @Test
    public void test_disableWiFi_True() throws NoSuchFieldException, IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.isWifiEnabled()).thenReturn(true);
        mWifiClientManager.disableWiFi();
        verify(mWifiManager, times(0)).setWifiEnabled(true);
    }

    /**
     * @brief method to test disableWifi() with wifi status false.
     */
    @Test
    public void test_disableWiFi_False() throws NoSuchFieldException, IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.isWifiEnabled()).thenReturn(false);
        mWifiClientManager.disableWiFi();
        verify(mWifiManager, times(1)).isWifiEnabled();
    }

    /**
     * @brief method to test startWifiScan() with wifiScan started true.
     */
    @Test
    public void test_startWiFiScan_True() throws NoSuchFieldException, IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.startScan()).thenReturn(true);
        mWifiClientManager.startWiFiScan();
//        verify(mWifiManager, times(1)).startScan();
    }

    /**
     * @brief method to test startWifiScan()  with wifiScan started false.
     */
    @Test(expected = NullPointerException.class)
    public void test_startWiFiScan_False() throws NoSuchFieldException, IllegalAccessException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.startScan()).thenReturn(false);
        when(mIWiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled()).thenReturn(true);
        mWifiClientManager.startWiFiScan();
//        verify(mWifiManager, times(1)).startScan();
    }

    /**
     * @brief method to test onReceive() default case.
     */
    @Test
    public void test_onReceive_DefaultCase() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        when(mIntent.getAction()).thenReturn("Default");
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    /**
     * @brief method to test onReceive() scan result case.
     */
    @Test
    public void test_onReceive_ScanResultCase() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        List<ScanResult> list = new ArrayList<>();
        WifiConfiguration wifiConfiguration = Mockito.mock(WifiConfiguration.class);
        wifiConfiguration.SSID = WifiClientSettingsHmiConstants.EMPTY_STRING;
        List<WifiConfiguration> wifiConfigurationList = new ArrayList<>();
        wifiConfigurationList.add(wifiConfiguration);
        ConnectivityManager connectivityManager = Mockito.mock(ConnectivityManager.class);
        NetworkInfo wifiNetInfo = Mockito.mock(NetworkInfo.class);
        ScanResult mScanResult = Mockito.mock(ScanResult.class);
        mScanResult.capabilities = WifiClientSettingsHmiConstants.WIFI_NETWORKTYPE_WPA2;
        mScanResult.SSID = "NetworkName";
        mScanResult.BSSID = "NetworkId";
        list.add(mScanResult);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        Field field2 = mWifiClientManager.getClass().getDeclaredField("mContext");
        field2.setAccessible(true);
        field2.set(mWifiClientManager, mContext);
        when(mContext.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(connectivityManager);
        when(connectivityManager.getActiveNetworkInfo()).thenReturn(wifiNetInfo);
        when(mWifiManager.getScanResults()).thenReturn(list);
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SCAN_RESULT);
        when(mWifiManager.getConfiguredNetworks()).thenReturn(wifiConfigurationList);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    /**
     * @brief method to test onReceive() wifi status changed case.
     */
    @Test
    public void testOnReceive_WifiBroadcastReceiver_WIFI_STATE_CHANGED_mWifiStatus_true() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        List<ScanResult> list = new ArrayList<>();
        ScanResult mScanResult = Mockito.mock(ScanResult.class);
        list.add(mScanResult);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getScanResults()).thenReturn(list);
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.WIFI_STATE_CHANGED);
        when(mIntent.getIntExtra(WifiManager.EXTRA_WIFI_STATE,0)).thenReturn(WifiManager.WIFI_STATE_ENABLED);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    @Test
    public void testOnReceive_WifiBroadcastReceiver_WIFI_STATE_CHANGED_mWifiStatus_false() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        List<ScanResult> list = new ArrayList<>();
        ScanResult mScanResult = Mockito.mock(ScanResult.class);
        list.add(mScanResult);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getScanResults()).thenReturn(list);
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.WIFI_STATE_CHANGED);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }



    /**
     * @brief method to test onReceive() network state changed case.
     */
    @Test
    public void testOnReceive_WifiBroadcastReceiver_NETWORK_STATE_CHANGE() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        List<ScanResult> list = new ArrayList<>();
        ScanResult mScanResult = Mockito.mock(ScanResult.class);
        list.add(mScanResult);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getScanResults()).thenReturn(list);
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.NETWORK_STATE_CHANGE);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    /**
     * @brief method to test getAvailableWiFiList().
     */
    @Test
    public void test_getAvailableWiFiList() {
        mScanResultsList = mWifiClientManager.getAvailableWiFiList();
        assertNotNull(mScanResultsList);
    }

    /**
     * @brief method to test connectWiFiNetwork().
     */
    @Test
    public void test_connectWiFiNetwork() throws NoSuchFieldException, IllegalAccessException {
        mWifiClientManager.connectWiFiNetwork("123", "123", 2);
    }

    /**
     * @brief method to test onWiFiConnectionStatusChanged() true.
     */
    @Test(expected = NullPointerException.class)
    public void test_onWiFiConnectionStatusChanged_True() throws NoSuchFieldException,
            IllegalAccessException {
        WifiInfo mWifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getConnectionInfo()).thenReturn(mWifiInfo);
        when(mWifiInfo.getSSID()).thenReturn("123");
        mWifiClientManager.onWiFiConnectionStatusChanged("123", true);
    }

    /**
     * @brief method to test onWiFiConnectionStatusChanged() false.
     */
    @Test(expected = NullPointerException.class)
    public void test_onWiFiConnectionStatusChanged_False() throws NoSuchFieldException,
            IllegalAccessException {
        WifiInfo mWifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getConnectionInfo()).thenReturn(mWifiInfo);
        when(mWifiInfo.getSSID()).thenReturn("123");
        mWifiClientManager.onWiFiConnectionStatusChanged("13", true);
    }

    /**
     * @brief method to test onWiFiConnectionStatusChanged() list not null.
     */
    @Test(expected = NullPointerException.class)
    public void test_onWiFiConnectionStatusChanged_ListNotNull() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Object object = Mockito.mock(Object.class);
        WiFiData mWiFiData;
        WifiInfo mWifiInfo = new Mockito().mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("getWifiDataFromMap", String.class);
        method.setAccessible(true);
        mWiFiData = (WiFiData) method.invoke(mWifiClientManager, "123");
        Field field2 = mWifiClientManager.getClass().getDeclaredField("mWifiDataList");
        field2.setAccessible(true);
        field2.set(mWifiClientManager, mWifiDataList);
        when(mWifiDataList.get(object)).thenReturn(mWiFiData);
        when(mWifiManager.getConnectionInfo()).thenReturn(mWifiInfo);
        when(mWifiInfo.getSSID()).thenReturn("123");
        mWifiClientManager.onWiFiConnectionStatusChanged("13", true);
    }

    /**
     * @brief method to test forgetWiFiNetwork() null.
     */
    @Test(expected = NullPointerException.class)
    public void test_forgetWiFiNetwork_Null() throws NoSuchFieldException,
            IllegalAccessException {
        String networkName = null;
        List<WifiConfiguration> mList = new ArrayList<>();
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getConfiguredNetworks()).thenReturn(mList);
        mWifiClientManager.forgetWiFiNetwork(networkName);
    }

    /**
     * @brief method to test forgetWiFiNetwork() not null.
     */
    @Test(expected = NullPointerException.class)
    public void test_forgetWiFiNetwork_NotNull() throws NoSuchFieldException,
            IllegalAccessException {
        WifiConfiguration mWifiConfiguration = Mockito.mock(WifiConfiguration.class);
        mWifiConfiguration.SSID = "IPHONE";
        mWifiConfiguration.SSID.concat("IPHONE");
        List<WifiConfiguration> mList = new ArrayList<>();
        mList.add(mWifiConfiguration);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field.setAccessible(true);
        field.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.removeNetwork(mWifiConfiguration.networkId)).thenReturn(false);
        when(mWifiManager.getConfiguredNetworks()).thenReturn(mList);
        mWifiClientManager.forgetWiFiNetwork("IPHONE");

    }

    /**
     * @brief method to test availableWiFiListChanged().
     */
    @Test
    public void test_availableWiFiListChanged() {
        ArrayList<WiFiData> wiFiList = new ArrayList<WiFiData>();
        WiFiData wiFiData = new WiFiData();
        wiFiData.setNetworkId("abc");
        wiFiData.setNetworkName("xgdfg");
        wiFiData.setNetWorkConnectionStatus(true);
        wiFiList.add(wiFiData);
        mWifiClientManager.availableWiFiListChanged(wiFiList);
        verify(mIWiFiDetailsModel, atLeastOnce())
                .availableWiFiListChanged(wiFiList);
    }

    /**
     * @brief method to test wifiStatusChanged().
     */
    @Test
    public void test_wifiStatusChanged() {
        boolean mWifiStatus = false;
        mWifiClientManager.wifiStatusChanged();
        verify(mIWiFiDetailsModel, atLeastOnce()).onWiFiEnableStatusChanged(mWifiStatus);
    }

    /**
     * @brief method to test getWifiDataFromMap().
     */
    @Test
    public void test_getWifiDataFromMap_if() throws Exception {
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("getWifiDataFromMap", String.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, "123");
    }

    @Test
    public void test_getWifiDataFromMap_else() throws Exception {
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("getWifiDataFromMap", String.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, (Object) null);
    }

    /**
     * @brief method to test addWifiDataToMap().
     */
    @Test(expected = NullPointerException.class)
    public void test_addWifiDataToMap() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        HashMap<String, WiFiData> mWifiDataList = new HashMap<>();
        setPrivateField("mWifiDataList", mWifiDataList);
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("addWifiDataToMap", WiFiData.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, mock(WiFiData.class));
    }

    /**
     * @brief method to test onReceive() supplicant state changed case.
     */
    @Test(expected = NullPointerException.class)
    public void testOnReceive_WifiBroadcastReceiver_SUPPLICANT_STATE_CHANGED() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        SupplicantState supplicantState = Mockito.mock(SupplicantState.class);
        Parcel parcel = Mockito.mock(Parcel.class);
        parcel.writeValue(SupplicantState.COMPLETED);
        WifiInfo wifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getConnectionInfo()).thenReturn(wifiInfo);
        when(wifiInfo.getSSID()).thenReturn("");
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SUPPLICANT_STATE_CHANGED);
        when(mIntent.getParcelableExtra(WifiManager.EXTRA_NEW_STATE)).thenReturn(SupplicantState.COMPLETED);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }


    @Test
    public void testOnReceive_WifiBroadcastReceiver_DEFAULTCASE() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        SupplicantState supplicantState = Mockito.mock(SupplicantState.class);
        Parcel parcel = Mockito.mock(Parcel.class);
        parcel.writeValue(SupplicantState.COMPLETED);
        WifiInfo wifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getConnectionInfo()).thenReturn(wifiInfo);
        when(wifiInfo.getSSID()).thenReturn("");
        when(mIntent.getAction()).thenReturn(null);
        when(mIntent.getParcelableExtra(WifiManager.EXTRA_NEW_STATE)).thenReturn(SupplicantState.COMPLETED);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }
    /**
     * @brief method to test onReceive() supplicant state changed four way handshake case.
     */
    @Test(expected = NullPointerException.class)
    public void test_onReceive_SUPPLICANT_STATE_CHANGED_FOUR_WAY_HANDSHAKE() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        SupplicantState supplicantState = Mockito.mock(SupplicantState.class);
        Parcel parcel = Mockito.mock(Parcel.class);
        parcel.writeValue(SupplicantState.COMPLETED);
        WifiInfo wifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getConnectionInfo()).thenReturn(wifiInfo);
        when(wifiInfo.getSSID()).thenReturn("");
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SUPPLICANT_STATE_CHANGED);
        when(mIntent.getParcelableExtra(WifiManager.EXTRA_NEW_STATE)).thenReturn(SupplicantState.FOUR_WAY_HANDSHAKE);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    /**
     * @brief method to test onReceive() supplicant state default case.
     */
    @Test(expected = NullPointerException.class)
    public void test_onReceive_SUPPLICANT_STATE_Default() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        SupplicantState supplicantState = Mockito.mock(SupplicantState.class);
        Parcel parcel = Mockito.mock(Parcel.class);
        parcel.writeValue(SupplicantState.COMPLETED);
        WifiInfo wifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        when(mWifiManager.getConnectionInfo()).thenReturn(wifiInfo);
        when(wifiInfo.getSSID()).thenReturn("");
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SUPPLICANT_STATE_CHANGED);
        when(mIntent.getParcelableExtra(WifiManager.EXTRA_NEW_STATE)).thenReturn(SupplicantState.INACTIVE);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    /**
     * @brief method to test onReceive() supplicant state changed disconnected true case.
     */
    @Test(expected = NullPointerException.class)
    public void test_onReceive_SUPPLICANT_STATE_CHANGED_DISCONNECTED_true() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        SupplicantState supplicantState = Mockito.mock(SupplicantState.class);
        boolean mWifiAuthenticating = true;
        boolean mWifiConnectionStarted = true;
        Parcel parcel = Mockito.mock(Parcel.class);
        parcel.writeValue(SupplicantState.COMPLETED);
        WifiInfo wifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        Field field2 = mWifiClientManager.getClass().getDeclaredField("mWifiAuthenticating");
        field2.setAccessible(true);
        field2.set(mWifiClientManager, mWifiAuthenticating);
        Field field3 = mWifiClientManager.getClass().getDeclaredField("mWifiConnectionStarted");
        field3.setAccessible(true);
        field3.set(mWifiClientManager, mWifiConnectionStarted);

        when(mWifiManager.getConnectionInfo()).thenReturn(wifiInfo);
        when(wifiInfo.getSSID()).thenReturn("");
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SUPPLICANT_STATE_CHANGED);
        when(mIntent.getParcelableExtra(WifiManager.EXTRA_NEW_STATE)).thenReturn(SupplicantState.DISCONNECTED);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    /**
     * @brief method to test onReceive() supplicant state changed disconnected false case.
     */
    @Test(expected = NullPointerException.class)
    public void test_onReceive_SUPPLICANT_STATE_CHANGED_DISCONNECTED_false() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        SupplicantState supplicantState = Mockito.mock(SupplicantState.class);
        boolean mWifiAuthenticating = false;
        boolean mWifiConnectionStarted = false;
        Parcel parcel = Mockito.mock(Parcel.class);
        parcel.writeValue(SupplicantState.COMPLETED);
        WifiInfo wifiInfo = Mockito.mock(WifiInfo.class);
        Field field = mWifiClientManager.getClass().getDeclaredField("mWiFiBroadcastReceiver");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Field field1 = mWifiClientManager.getClass().getDeclaredField("mWifiManager");
        field1.setAccessible(true);
        field1.set(mWifiClientManager, mWifiManager);
        Field field2 = mWifiClientManager.getClass().getDeclaredField("mWifiAuthenticating");
        field2.setAccessible(true);
        field2.set(mWifiClientManager, mWifiAuthenticating);
        Field field3 = mWifiClientManager.getClass().getDeclaredField("mWifiConnectionStarted");
        field3.setAccessible(true);
        field3.set(mWifiClientManager, mWifiConnectionStarted);

        when(mWifiManager.getConnectionInfo()).thenReturn(wifiInfo);
        when(wifiInfo.getSSID()).thenReturn("");
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SUPPLICANT_STATE_CHANGED);
        when(mIntent.getParcelableExtra(WifiManager.EXTRA_NEW_STATE)).thenReturn(SupplicantState.DISCONNECTED);
        Method method = object.getClass()
                .getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    /**
     * @brief method to test stopWiFiScan().
     */
    @Test
    public void test_stopWiFiScan() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mWifiScanBroadcastStatus", true);
        mWifiClientManager.stopWiFiScan();
    }

    /**
     * @brief method to test removeWiFiNetwork() with network name not null.
     */
    @Test
    public void test_removeWiFiNetwork_networkName_not_null() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("removeWiFiNetwork", String.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, "<unknown ssid>");
    }

    /**
     * @brief method to test removeWiFiNetwork() with network name null.
     */
    @Test(expected = NullPointerException.class)
    public void test_removeWiFiNetwork_networkName_null() throws NoSuchMethodException,
            InvocationTargetException, IllegalAccessException {
        String networkName = null;
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("removeWiFiNetwork", String.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, networkName);
    }

    /**
     * @brief method to test sortWifiList() with wifi list not null.
     */
    @Test
    public void test_sortWifiList_wifiList_not_null() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        ArrayList<WiFiData> wifiList = new ArrayList<>();
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("sortWifiList", List.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, wifiList);
    }

    /**
     * @brief method to test getSavedNetworks().
     */
    @Test(expected = NullPointerException.class)
    public void test_getSavedNetworks() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        Method method = mWifiClientManager.getClass()
                .getDeclaredMethod("getSavedNetworks");
        method.setAccessible(true);
//        setPrivateField("mCmsManager", mock(ConnectionManagementServiceManager.class));
        List<WifiConfiguration> wifiConfigurationList = null;
//        ConnectionManagementServiceManager connectionManagementServiceManager = ConnectionManagementServiceManager.getInstance();
//        when(connectionManagementServiceManager.getPrivilegedConfiguredNetworks()).thenReturn(wifiConfigurationList);
        method.invoke(mWifiClientManager);
    }

    /**
     * @brief method to test getNetworkCredentials().
     */
    @Test(expected = NullPointerException.class)
    public void test_getNetworkCredentials() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        List<WifiConfiguration> wifiConfigurationList = new ArrayList<>();
        WifiConfiguration wifiConfiguration = Mockito.mock(WifiConfiguration.class);
        wifiConfiguration.SSID = "";
        wifiConfigurationList.add(wifiConfiguration);
        mWifiClientManager.getNetworkCredentials("NetworkName");
    }

    /**
     * @brief method to test getNetworkCredentials() with NetworkName_null.
     */
    @Test(expected = NullPointerException.class)
    public void test_getNetworkCredentials_NetworkName_null() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        mWifiClientManager.getNetworkCredentials(null);
    }

    @Test
    public void testRequestSwitchWifiAdapters() throws Exception {
        setPrivateField("mCmsManager", null);
        mWifiClientManager.requestSwitchWifiAdapters(mock(WifiModeInfo.class), mock(IWifiModeCallback.class));
    }


    @Test
    public void testUnregisterAllReceivers() throws Exception {
        mWifiClientManager.unRegisterAllReceivers();
    }

    @Test
    public void testRegisterScanIntentFilters() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("registerScanIntentFilters");
        method.setAccessible(true);
        method.invoke(mWifiClientManager);
    }

    @Test
    public void testGetPreviousWifiDataFromMap_if() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("getPreviousWifiDataFromMap", String.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, "test");
    }

    @Test
    public void testGetPreviousWifiDataFromMap_else() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("getPreviousWifiDataFromMap", String.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, (Object) null);
    }

    @Test
    public void testResetSingleConnection() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("resetSingleConnectionStatus", String.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager, "tegeseesfsefsefresdsdAAAAAAAAst");
    }

    @Test
    public void testResetConnection() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("resetConnectionStatus");
        method.setAccessible(true);
        method.invoke(mWifiClientManager);
    }

    @Test(expected = NullPointerException.class)
    public void testFetchScannedWifiNetworks() throws Exception{
        Method method = mWifiClientManager.getClass().getDeclaredMethod("fetchScannedWifiNetworks");
        method.setAccessible(true);
        method.invoke(mWifiClientManager);
    }

    @Test(expected = NullPointerException.class)
    public void testFetchConfiguredWifiNetworks() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("fetchConfiguredWifiNetworks");
        method.setAccessible(true);
        method.invoke(mWifiClientManager);
    }

    @Test(expected = NullPointerException.class)
    public void testGetConnectedWifiData() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("getConnectedWifiData");
        method.setAccessible(true);
        method.invoke(mWifiClientManager);
    }

    @Test(expected = NullPointerException.class)
    public void testFetchWifiList() throws Exception {
        mWifiClientManager.fetchWifiList();
    }

    @Test(expected = NullPointerException.class)
    public void testRemoveUnauthorizedNetwork_if() throws Exception {
        setPrivateField("mManualAuthentication", true);
        setPrivateField("mCurrentNetwork", "ttrd");
        mWifiClientManager.removeUnauthorizednetwork();
    }

    @Test
    public void testRemoveUnauthorizedNetwork_else() throws Exception {
        mWifiClientManager.removeUnauthorizednetwork();
    }

    @Test
    public void testOnConnectionFailure() throws Exception {
        Method method = mWifiClientManager.getClass().getDeclaredMethod("onConnectionFailure");
        method.setAccessible(true);
        method.invoke(mWifiClientManager);
    }

    @Test
    public void testRun_mRunnable_ifIf() throws Exception {

        //WORKING CODE - REFERENCE
        WiFiDetailsModel wiFiDetailsModel = mock(WiFiDetailsModel.class);
        Runnable runnable = mock(Runnable.class);
        setPrivateField("mIsWifiScanning", false);
        setPrivateField("mWiFiDetailsModel", wiFiDetailsModel);
        setPrivateField("mCurrentSupplicantState", SupplicantState.SCANNING);
        when(wiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled()).thenReturn(true);
        Field field = mWifiClientManager.getClass().getDeclaredField("mRunnable");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testRun_mRunnable_ifElse() throws Exception {

        //WORKING CODE - REFERENCE
        WiFiDetailsModel wiFiDetailsModel = mock(WiFiDetailsModel.class);
        Runnable runnable = mock(Runnable.class);
        setPrivateField("mIsWifiScanning", false);
        setPrivateField("mWiFiDetailsModel", wiFiDetailsModel);
        setPrivateField("mCurrentSupplicantState", SupplicantState.INVALID);
        when(wiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled()).thenReturn(true);
        Field field = mWifiClientManager.getClass().getDeclaredField("mRunnable");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testRun_mRunnable_else() throws Exception {

        //WORKING CODE - REFERENCE
        WiFiDetailsModel wiFiDetailsModel = mock(WiFiDetailsModel.class);
        Runnable runnable = mock(Runnable.class);
        setPrivateField("mIsWifiScanning", false);

        Field field = mWifiClientManager.getClass().getDeclaredField("mRunnable");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void test_isWifiScanning() throws Exception {
        setPrivateField("mIsWifiScanning", true);
        boolean result = mWifiClientManager.isWifiScanning();
        Assert.assertEquals(true, result);
    }

    @Test
    public void testOnReceive_WifiScanBroadcastReceiver_ifIfIf() throws Exception {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiScanBroadcastReceiver");
        field.setAccessible(true);

        Object object = field.get(mWifiClientManager);
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SCAN_RESULT);
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);

        setPrivateField("mIgnoreScanResult", true);
        method.invoke(object, mContext, mIntent);
    }

    @Test(expected = NullPointerException.class)
    public void testOnReceive_WifiScanBroadcastReceiver_ifIfElse() throws Exception {
        Field field = mWifiClientManager.getClass().getDeclaredField("mWifiScanBroadcastReceiver");
        field.setAccessible(true);

        Object object = field.get(mWifiClientManager);
        when(mIntent.getAction()).thenReturn(WifiClientSettingsHmiConstants.SCAN_RESULT);
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        method.invoke(object, mContext, mIntent);
    }

    @Test
    public void testRun_mRunnable_iffdfdIf() throws Exception {

        //WORKING CODE - REFERENCE
        WiFiDetailsModel wiFiDetailsModel = mock(WiFiDetailsModel.class);
        Runnable runnable = mock(Runnable.class);
        setPrivateField("mIsWifiScanning", false);
        setPrivateField("mWiFiDetailsModel", wiFiDetailsModel);
        setPrivateField("mCurrentSupplicantState", SupplicantState.SCANNING);
        when(wiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled()).thenReturn(true);
        Field field = mWifiClientManager.getClass().getDeclaredField("mRunnable");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testRun_mShowDelayPopupRunnable() throws Exception{

        setPrivateField("mIsConnected", false);
        setPrivateField("mIsConnectionFailureCalled", false);
        setPrivateField("mManualAuthentication", true);

        Field field = mWifiClientManager.getClass().getDeclaredField("mShowDelayPopupRunnable");
        field.setAccessible(true);
        Object object = field.get(mWifiClientManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

}
