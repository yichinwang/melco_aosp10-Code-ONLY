/**
 * @file        WiFiDetailsModelTest.java
 * @brief       test class for WiFiDetailsModel.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Nimitha C S
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import static android.content.Context.MODE_PRIVATE;
import static junit.framework.Assert.assertEquals;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DdServiceInterface;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.DriverDistractionInformation;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.ExternalInputKeyInterfaceServiceManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IIsmServiceListener;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IsmManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WifiClientManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @brief test class for WiFiDetailsModelTest.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({WiFiDetailsModel.class, SharedPreferences.Editor.class,ExternalInputKeyInterfaceServiceManager.class, Context.class, LogUtility.class, ExternalInputKeyManager.class})
public class WiFiDetailsModelTest {


    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    WiFiDetailsModel wiFiDetailsModel;

    /**
     * Instance of WiFiDetailsModel.
     */
    @Mock
    private IWiFiDetailsModel mWiFiDetailsModel;

    /**
     * Variable to store mock object of WiFiDetailsPresenter.
     */
    @Mock
    IWiFiDetailsPresenter mWiFiDetailsPresenter;

    /**
     * Instance of WifiClientManager.
     */
    @Mock
    private WifiClientManager mWifiClientManager;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    @Mock
    IDriverDistractionModel driverDistractionModel;

    @Mock
    ExternalInputKeyManager externalInputKeyManager;

    /**
     * Instance of DdServiceInterface.
     */
    private DdServiceInterface mDdServiceInterface;

    @Mock
    ExternalInputKeyInterfaceServiceManager externalInputKeyInterfaceServiceManager;

    @Mock
    SharedPreferences.Editor sWifiscanstatusEditor;

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = WiFiDetailsModel.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mWiFiDetailsModel);
    }


    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mWiFiDetailsModel.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mWiFiDetailsModel, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mock(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(ExternalInputKeyInterfaceServiceManager.class);
        PowerMockito.mockStatic(SharedPreferences.Editor.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        when(ExternalInputKeyInterfaceServiceManager.getInstance()).thenReturn(externalInputKeyInterfaceServiceManager);
        when(SharedPreferences.Editor.class.newInstance()).thenReturn(sWifiscanstatusEditor);
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mWiFiDetailsModel = WiFiDetailsModel.getInstance(mWiFiDetailsPresenter);
        mWifiClientManager = Mockito.mock(WifiClientManager.class);
        setPrivateField("sWifiscanstatusEditor", sWifiscanstatusEditor);
        setPrivateField("mIsmManager", mock(IsmManager.class));
        setPrivateField("mVehicleServiceInterface",mock(DdServiceInterface.class));
        setPrivateField("mWifiClientManager", mWifiClientManager);
        setPrivateField("sWifiscanstatusPreference",mock(SharedPreferences.class));
//        setPrivateField("sWifiscanstatusEditor",mContext.getSharedPreferences("2",2));
    }

    /**
     * @brief method to test initialize().
     */
    @Test
    public void test_initialize() throws Exception {
        SharedPreferences sp = mock(SharedPreferences.class);
        SharedPreferences sp2 = mock(SharedPreferences.class);

        when(mContext.getSharedPreferences("WifiScanStatusValue",MODE_PRIVATE)).thenReturn(sp);
        when(mContext.getSharedPreferences("WifiSwitchModeStatus",MODE_PRIVATE)).thenReturn(sp2);

        SharedPreferences.Editor spe = null;

        when(sp.edit()).thenReturn(spe);
        setPrivateField("sWifiscanstatusEditor",spe);
        setPrivateField("sSwitchWifiModestatusEditor",spe);
        IIsmServiceListener iIsmServiceListener = mock(IIsmServiceListener.class);
//        setPrivateField("mIIsmServiceListener",mock(IIsmServiceListener.class));

        mWiFiDetailsModel.initialize(mContext);
    }

    /**
     * @brief Test function used to enable wifi.
     */
    @Test
    public void test_enableWiFi() throws NoSuchFieldException {
        mWiFiDetailsModel.enableWiFi();
        verify(mWifiClientManager, atLeastOnce()).enableWiFi();
    }

    /**
     * @brief Test function for disable wifi.
     */
    @Test
    public void test_disableWifi() {
        mWiFiDetailsModel.disableWifi();
        verify(mWifiClientManager, atLeastOnce()).disableWiFi();
    }

    /**
     * @brief Test function used to check is wifi enabled.
     */
    @Test
    public void test_isWiFiEnabled() {
        boolean wifiEnabled = true;
        Mockito.when(mWifiClientManager.isWiFiEnabled()).thenReturn(true);
        assertEquals(wifiEnabled, mWiFiDetailsModel.isWiFiEnabled());
    }

    /**
     * @brief Test function used to start wifi scan.
     */
    @Test
    public void test_startWiFiScan() {
        mWiFiDetailsModel.startWiFiScan();
        verify(mWifiClientManager, atLeastOnce()).startWiFiScan();
    }

    /**
     * @brief Test function used to stop wifi scan.
     */
    @Test
    public void test_stopWiFiScan() {
        mWiFiDetailsModel.stopWiFiScan();
        verify(mWifiClientManager, atLeastOnce()).stopWiFiScan();
    }

    /**
     * @brief Test function used to connect wifi network with valid network name and password.
     */
    @Test
    public void test_getNetworkCredentials() {
        String ssId = "abc";
        mWiFiDetailsModel.getNetworkCredentials(ssId);
        verify(mWifiClientManager, atLeastOnce()).getNetworkCredentials(ssId);
    }

    /**
     * @brief Test function used to connect wifi network with valid network name and password.
     */
    @Test
    public void test_connectWiFiNetwork_Normal() {
        String ssId = "abc";
        String password = "123456789";
        int security = 1;
        mWiFiDetailsModel.connectWiFiNetwork(ssId, password, security);
        verify(mWifiClientManager, atLeastOnce()).connectWiFiNetwork(ssId, password, security);
    }

    /**
     * @brief Test function used to connect wifi network with valid network name and password.
     */
    @Test
    public void test_switchWiFiMode() {
        int mode = 1;
        boolean startMode= true;
    }

    /**
     * @brief Test function used to connect wifi network with empty network name.
     */
    @Test
    public void test_connectWiFiNetwork_Empty_ssId() {
        boolean wifiEnabled = true;
        String ssId = "";
        String password = "123456789";
        int security = 8;
        mWiFiDetailsModel.connectWiFiNetwork(ssId, password, security);
        verify(mWifiClientManager, atLeastOnce()).connectWiFiNetwork(ssId, password, security);
    }

    /**
     * @brief Test function used to connect wifi network with empty password.
     */
    @Test
    public void test_connectWiFiNetwork_Empty_Password() {
        boolean wifiEnabled = true;
        String ssId = "abc";
        String password = "";
        int security = 8;
        mWiFiDetailsModel.connectWiFiNetwork(ssId, password, security);
        verify(mWifiClientManager, atLeastOnce()).connectWiFiNetwork(ssId, password, security);
    }

    /**
     * @brief Test function used to forget wifi network with valid network name.
     */
    @Test
    public void test_forgetWiFiNetwork_Normal() {
        String ssId = "abc";
        mWiFiDetailsModel.forgetWiFiNetwork(ssId);
        verify(mWifiClientManager, atLeastOnce()).forgetWiFiNetwork(ssId);
    }

    /**
     * @brief Test function used to forget wifi network with empty network name.
     */
    @Test
    public void test_forgetWiFiNetwork_Empty_ssId() {
        String ssId = "";
        mWiFiDetailsModel.forgetWiFiNetwork(ssId);
        verify(mWifiClientManager, atLeastOnce()).forgetWiFiNetwork(ssId);
    }

    /**
     * @brief Test function used to fetch available wifi list.
     */
    @Test
    public void test_getAvailableWiFiList_Normal() {
        List<WiFiData> wiFiList = new ArrayList<>();
        WiFiData wiFiData = new WiFiData();
        wiFiData.setNetworkId("abc");
        wiFiData.setNetworkName("xgdfg");
        wiFiData.setNetWorkConnectionStatus(true);
        wiFiList.add(wiFiData);
        Mockito.when(mWifiClientManager.getAvailableWiFiList()).thenReturn(wiFiList);
        assertEquals(wiFiList, mWiFiDetailsModel.getAvailableWiFiList());
    }

    /**
     * @brief Test function used to fetch available wifi list with list null.
     */
    @Test
    public void test_getAvailableWiFiList_List_Null() {
        List<WiFiData> wiFiList = null;
        Mockito.when(mWifiClientManager.getAvailableWiFiList()).thenReturn(wiFiList);
        assertEquals(wiFiList, mWiFiDetailsModel.getAvailableWiFiList());
    }

    /**
     * @brief Test function used to fetch available wifi list with list empty.
     */
    @Test
    public void test_getAvailableWiFiList_List_Empty() {
        List<WiFiData> wiFiList = new ArrayList<>();
        Mockito.when(mWifiClientManager.getAvailableWiFiList()).thenReturn(wiFiList);
        assertEquals(wiFiList, mWiFiDetailsModel.getAvailableWiFiList());
    }

    /**
     * @brief Test function used to fetch available wifi list with WiFiData in list null.
     */
    @Test
    public void test_getAvailableWiFiList_WiFiData_Null() {
        List<WiFiData> wiFiList = new ArrayList<>();
        WiFiData wiFiData = null;
        wiFiList.add(wiFiData);
        Mockito.when(mWifiClientManager.getAvailableWiFiList()).thenReturn(wiFiList);
        assertEquals(wiFiList, mWiFiDetailsModel.getAvailableWiFiList());
    }

    /**
     * @brief Test function used to notify available wifi list changed with valid wifi list.
     */
    @Test
    public void test_availableWiFiListChanged() {
        List<WiFiData> wiFiList = new ArrayList<>();
        WiFiData wiFiData = new WiFiData();
        wiFiData.setNetworkId("abc");
        wiFiData.setNetworkName("xgdfg");
        wiFiData.setNetWorkConnectionStatus(true);
        wiFiList.add(wiFiData);
        mWiFiDetailsModel.availableWiFiListChanged(wiFiList);
    }

    /**
     * @brief Test function used to check software download over wifi enable Status with status false.
     */
    @Test
    public void test_isWifiScanning() {
        boolean wifiEnabledStatus = false;
        assertEquals(wifiEnabledStatus, mWiFiDetailsModel.isWifiScanning());
    }

    /**
     * @brief Test function used to check software download over wifi enable Status with status false.
     */
    @Test
    public void test_isSoftwareDownloadsOverWifiEnabled() {
        boolean wifiEnabledStatus = false;
        assertEquals(wifiEnabledStatus, mWiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled());
    }

    /**
     * @brief Test function used to set software downloads over wifi status false.
     */
    @Test
    public void test_setSoftwareDownloadsOverWifiStatus() throws NoSuchFieldException, IllegalAccessException {
        mWiFiDetailsModel.setSoftwareDownloadsOverWifiStatus(true);
    }

    /**
     * @brief Test function used to check whether wifi authenticating ongoing or not
     */
    @Test
    public void test_isAuthenticatingOngoing() throws NoSuchFieldException, IllegalAccessException {
        mWiFiDetailsModel.isAuthenticatingOngoing(false);
    }

    /**
     * @brief Test function used to notify wifi enable status changed with return false.
     */
    @Test
    public void test_onWiFiEnableStatusChanged() {
        boolean wifiEnabled = false;
        mWiFiDetailsModel.onWiFiEnableStatusChanged(wifiEnabled);
    }

    /**
     * @brief Test function used to notify wifi connection status changed with status true and
     * network name
     */
    @Test
    public void test_wiFiConnectionStatusChanged() {
        boolean connectionStatus = true;
        mWiFiDetailsModel.onWiFiEnableStatusChanged(connectionStatus);
    }

    /**
     * @brief Test function used to notify wifi scan started.
     */
    @Test
    public void test_wiFiScanStarted() {
        mWiFiDetailsModel.wiFiScanStarted();
    }

    /**
     * @brief method to test onConnectionFailure().
     */
    @Test
    public void test_onConnectionFailure() {
        mWiFiDetailsModel.onConnectionFailure();
    }



    /**
     * @brief method to test notify the exit action.
     */
    @Test
    public void test_onExitApplication() throws NoSuchFieldException,
            IllegalAccessException {
        mWiFiDetailsModel.onExitApplication();
    }

    /**
     * @brief method to test onVehicleMotionStateChanged() with mWifiDataList null.
     */
    @Test
    public void test_onVehicleMotionStateChanged_mWifiDataList_null() throws NoSuchFieldException,
            IllegalAccessException {
        HashMap<String, WiFiData> mWifiDataList = null;
        mWiFiDetailsModel.onVehicleMotionStateChanged(mWifiDataList);
    }

    /**
     * @brief method to test onVehicleMotionStateChanged() with mWifiDataList not null.
     */
    @Test
    public void test_onVehicleMotionStateChanged_mWifiDataList_notnull() throws NoSuchFieldException,
            IllegalAccessException {
        HashMap<String, WiFiData> mWifiDataList = new HashMap<>();
        WiFiData wiFiData = new WiFiData();
        wiFiData.setNetworkName("networkName");
        wiFiData.setNetWorkLevel(2);
        wiFiData.setNetworkId("NetworkId");
        mWifiDataList.put("one",wiFiData);
        mWiFiDetailsModel.onVehicleMotionStateChanged(mWifiDataList);
    }

    /**
     * @brief method to test setPropertyValue().
     */
    @Test(expected = NoSuchFieldException.class)
    public void test_setPropertyValue() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mWiFiDetailsModel.getClass().getDeclaredField("sWifiPropertyValue");
        field.setAccessible(true);
        field.set(mWiFiDetailsModel,true);
        Method method = mWiFiDetailsModel.getClass()
                .getDeclaredMethod("setPropertyValue",boolean.class);
        method.setAccessible(true);
        method.invoke(mWifiClientManager,true);
    }

    /**
     * @brief method to test getPropertyValue().
     */
    @Test(expected = NoSuchFieldException.class)
    public void test_getPropertyValue() throws NoSuchFieldException,
            IllegalAccessException, NoSuchMethodException, InvocationTargetException {
        Field field = mWiFiDetailsModel.getClass().getDeclaredField("sWifiPropertyValue");
        field.setAccessible(true);
        field.set(mWiFiDetailsModel,true);
        Method method = mWiFiDetailsModel.getClass()
                .getDeclaredMethod("getPropertyValue");
        method.setAccessible(true);
        method.invoke(mWifiClientManager);
    }

    @Test
    public void testUnBindService() throws Exception{
        mWiFiDetailsModel.unbindService(mock(Context.class));
    }

    @Test
    public void testUnBindIsmConnection() throws Exception{
        mWiFiDetailsModel.unbindIsmConnection(mock(Context.class));
    }

    @Test
    public void testRemoveUnauthorizedNetwork() throws Exception{
        mWiFiDetailsModel.removeUnauthorizednetwork();
    }

    @Test
    public void testRemoveDelayPopupHandler() throws Exception{
        mWiFiDetailsModel.removeDelayPopupHandler();
    }

    @Test
    public void testStartTimerToUserInteraction() throws Exception{
        mWiFiDetailsModel.startTimerToUserInteraction();
    }

    @Test
    public void testRescheduleTimerToUserInteraction() throws Exception{
        mWiFiDetailsModel.rescheduleTimerToUserInteraction();
    }

    @Test
    public void testCancelTimerToUserInteraction() throws Exception{
        mWiFiDetailsModel.cancelTimerToUserInteraction();
    }

    @Test
    public void testShowConnectionDelayPopup() throws Exception{
        mWiFiDetailsModel.showConnectionDelayPopUp();
    }

    @Test
    public void testDismissConnectionDelayPopup() throws Exception{
        mWiFiDetailsModel.dismissConnectionDelayPopup();
    }

    @Test
    public void testGetDriverDistractionStatus() throws Exception{
        int result = driverDistractionModel.getDriverDistractionStatus();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testIsUserTouchedOnViewIsValid_if() throws Exception{
        mWiFiDetailsModel.isUserTouchedOnViewIsValid(1);
    }
    @Test
    public void testIsUserTouchedOnViewIsValid_else() throws Exception{
        mWiFiDetailsModel.isUserTouchedOnViewIsValid(1001);
    }

    @Test
    public void testUnSubscribeHkBackBtn() throws Exception{
        mWiFiDetailsModel.unSubscribeHkBackBtn();
    }

    @Test
    public void testSubscribeHkBackBtn() throws Exception{
        mWiFiDetailsModel.subscribeHkBackBtn();
    }

    @Test
    public void testOnHkBackBtnPressed() throws Exception{
        mWiFiDetailsModel.onHkBackBtnPressed();
    }
    @Test
    public void testRequestSwitchWifiAdapters() throws Exception{
        mWiFiDetailsModel.requestSwitchWifiAdapters(mock(WifiModeInfo.class),mock(IWifiModeCallback.class));
    }
}