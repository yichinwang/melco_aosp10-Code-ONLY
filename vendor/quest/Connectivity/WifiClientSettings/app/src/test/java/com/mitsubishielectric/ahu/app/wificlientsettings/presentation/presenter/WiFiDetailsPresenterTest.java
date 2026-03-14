/**
 * @file WiFiDetailsPresenterTest.java
 * @brief test class for WiFiDetailsPresenter.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter;

import static junit.framework.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.IWiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IExternalInputKeyView;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.IWiFiDetailsView;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.WiFiDetailsFragment;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief test class for WiFiDetailsPresenter.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(LogUtility.class)
public class WiFiDetailsPresenterTest {

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mock object of WiFiDetailsPresenter.
     */
    IWiFiDetailsPresenter mIWiFiDetailsPresenter;

    /**
     *List of Wifi Details..
     */
    @Mock
    List<IWiFiDetailsView> mWifiDetailsViewList;
    @Mock
    IWiFiDetailsPresenter iWiFiDetailsPresenter;
    List<IExternalInputKeyView> mIExternalInputKeyViewList = new ArrayList<>();
    /**
     * Model instance of WiFiDetailsModel.
     */
    @Mock
    private IWiFiDetailsModel mWiFiDetailsModel;
    /**
     * instance of WiFiDetailsView.
     */
    @Mock
    private IWiFiDetailsView mWiFiDetailsView;
    /**
     * instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * @brief Test function used to get WiFi Details Presenter object.
     */
    public WiFiDetailsPresenterTest() {
        MockitoAnnotations.initMocks(this);
    }

    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = iWiFiDetailsPresenter.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(iWiFiDetailsPresenter, value);
    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        Mockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        Mockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        mIWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mWiFiDetailsModel = Mockito.mock(WiFiDetailsModel.class);
        Field privateFiled = mIWiFiDetailsPresenter.getClass()
                .getDeclaredField("mWiFiDetailsModel");
        privateFiled.setAccessible(true);
        privateFiled.set(mIWiFiDetailsPresenter, mWiFiDetailsModel);
        iWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();

    }

    @Test
    public void testUnBindService() throws Exception {
        iWiFiDetailsPresenter.unbindService(mock(Context.class));
    }

    @Test
    public void testUnBindIsmConnection() throws Exception {
        iWiFiDetailsPresenter.unbindIsmConnection(mock(Context.class));
    }

    /**
     * @brief Test function used to enable wifi.
     */
    @Test
    public void test_enableWiFi() {
        iWiFiDetailsPresenter.enableWiFi();
    }

    /**
     * @brief Test function for disable wifi.
     */
    @Test
    public void test_disableWifi() {
        iWiFiDetailsPresenter.disableWifi();
    }

    @Test
    public void testIsAuthenticationOngoing() throws Exception {
        iWiFiDetailsPresenter.isAuthenticatingOngoing(true);
    }

    /**
     * @brief Test function used to notify is wifi enabled.
     */
    @Test
    public void test_isWiFiEnabled_status_true() {
        boolean wifiEnabled = true;
        Mockito.when(mIWiFiDetailsPresenter.isWiFiEnabled()).thenReturn(true);
        assertEquals(wifiEnabled, iWiFiDetailsPresenter.isWiFiEnabled());
    }

    /**
     * @brief Test function used to notify is wifi enabled.
     */
    @Test
    public void test_isWiFiEnabled_status_false() {
        boolean wifiEnabled = false;
        Mockito.when(mIWiFiDetailsPresenter.isWiFiEnabled()).thenReturn(false);
        assertEquals(wifiEnabled, mWiFiDetailsModel.isWiFiEnabled());
    }

    /**
     * @brief Test function used to start wifi scan.
     */
    @Test
    public void test_startWiFiScan() {
        mIWiFiDetailsPresenter.startWiFiScan();
        verify(mWiFiDetailsModel, atLeastOnce()).startWiFiScan();
    }

    /**
     * @brief Test function used to stop wifi scan.
     */
    @Test
    public void test_stopWiFiScan() {
        mIWiFiDetailsPresenter.stopWiFiScan();
        verify(mWiFiDetailsModel, atLeastOnce()).stopWiFiScan();
    }

    @Test
    public void testStartTimerToUserInteracrion() throws Exception {
        mIWiFiDetailsPresenter.startTimerToUserInteraction();
    }

    @Test
    public void testRescheduleTimerToUserInteraction() throws Exception {
        mIWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
    }

    @Test
    public void testCancelTimerToUserInteraction() throws Exception {
        mIWiFiDetailsPresenter.cancelTimerToUserInteraction();
    }

    @Test
    public void testOnIsmSystemStateChangedToTimed() throws Exception {
        List<IWiFiDetailsView> mWifiListView = new ArrayList<>();
        setPrivateField("mWiFiDetailsView",mWifiListView);
        IWiFiDetailsView mIWiFiDetailsView = mock(IWiFiDetailsView.class);
        mWifiListView.add(mIWiFiDetailsView);
        mWifiListView.add(null);
        mIWiFiDetailsPresenter.onIsmSystemStateChangedtoTimed();
    }

    /**
     * @brief Test function used to connect wifi network with network name and password null.
     */
    @Test
    public void test_connectWiFiNetwork_network_name_null_password_null() {
        mIWiFiDetailsPresenter.connectWiFiNetwork(null, null, 1);
        verify(mWiFiDetailsModel, atLeastOnce()).connectWiFiNetwork(null,
                null, 1);
    }

    /**
     * @brief Test function used to connect wifi network with network name and password not null.
     */
    @Test
    public void test_connectWiFiNetwork_network_name_not_null_password_not_null() {
        mIWiFiDetailsPresenter.connectWiFiNetwork("NetworkName",
                "Password", 1);
        verify(mWiFiDetailsModel, atLeastOnce()).connectWiFiNetwork("NetworkName",
                "Password", 1);
    }

    /**
     * @brief Test function used to connect wifi network with network name and password not null.
     */
    @Test
    public void test_connectWiFiNetwork_network_name_null_password_not_null() {
        mIWiFiDetailsPresenter.connectWiFiNetwork(null, "Password", 1);
        verify(mWiFiDetailsModel, never()).connectWiFiNetwork("NetworkName",
                "Password", 1);
    }

    /**
     * @brief Test function used to connect wifi network with network name not null  and password
     * null.
     */
    @Test
    public void test_connectWiFiNetwork_network_name_not_null_password_null() {
        mIWiFiDetailsPresenter.connectWiFiNetwork("NetworkName", null, 1);
        verify(mWiFiDetailsModel, never()).connectWiFiNetwork("NetworkName",
                "Password", 1);
    }

    /**
     * @brief Test function used to forget wifi network with network name null.
     */
    @Test
    public void test_forgetWiFiNetwork_network_name_null() {
        mIWiFiDetailsPresenter.forgetWiFiNetwork(null);
        verify(mWiFiDetailsModel, atLeastOnce()).forgetWiFiNetwork(null);

    }

    /**
     * @brief Test function used to forget wifi network with network name not null.
     */
    @Test
    public void test_forgetWiFiNetwork_network_name_not_null() {
        mIWiFiDetailsPresenter.forgetWiFiNetwork("NetworkName");
        verify(mWiFiDetailsModel, atLeastOnce()).forgetWiFiNetwork("NetworkName");
    }

    /**
     * @brief Test function used to fetch available wifi list.
     */
    @Test
    public void test_getAvailableWiFiList() {
        List<WiFiData> mWifiList;
        mWifiList = mIWiFiDetailsPresenter.getAvailableWiFiList();
        assertNotNull(mWifiList);
    }

    /**
     * @brief Test function used to notify available wifi list changed with wifi list not null.
     */
    @Test
    public void test_availableWiFiListChanged_wifi_list_not_null() throws NoSuchFieldException,
            IllegalAccessException {
        List<WiFiData> mWifiList = Mockito.mock(List.class);
        List<IWiFiDetailsView> mWifiListView = new ArrayList<>();
        mWifiListView.add(mWiFiDetailsView);
        Field field = mIWiFiDetailsPresenter.getClass().getDeclaredField("mWiFiDetailsView");
        field.setAccessible(true);
        field.set(mIWiFiDetailsPresenter, mWifiListView);
        mIWiFiDetailsPresenter.availableWiFiListChanged(mWifiList);
        verify(mWiFiDetailsView, atLeastOnce()).availableWiFiListChanged(mWifiList);
    }

    /**
     * @brief Test function used to notify available wifi list changed with wifi list null.
     */
    @Test
    public void test_availableWiFiListChanged_wifi_list_null() throws IllegalAccessException,
            NoSuchFieldException {
        List<WiFiData> mWifiList = Mockito.mock(List.class);
        List<IWiFiDetailsView> mWifiListView = new ArrayList<>();
        IWiFiDetailsView mIWiFiDetailsView = null;
        mWifiListView.add(mIWiFiDetailsView);
        Field field = mIWiFiDetailsPresenter.getClass().getDeclaredField("mWiFiDetailsView");
        field.setAccessible(true);
        field.set(mIWiFiDetailsPresenter, mWifiListView);
        mIWiFiDetailsPresenter.availableWiFiListChanged(mWifiList);
        verify(mWiFiDetailsView, times(0))
                .availableWiFiListChanged(mWifiList);
    }

    /**
     * @brief Test function used to add objects to list with parameter mWifiDetailsFragment as null
     * value.
     */
    @Test
    public void test_addView_wifiDetailsView_null() {
        WiFiDetailsFragment mWifiDetailsFragment = null;
        mIWiFiDetailsPresenter.addView(mWifiDetailsFragment);
        verify(mWifiDetailsViewList, never()).add(mWifiDetailsFragment);
    }

    /**
     * @brief Test function used to add objects to list with parameter mWifiDetailsFragment as not
     * value
     * null.
     */
    @Test
    public void test_addView_wifiDetailsView_not_null() {
        List<IWiFiDetailsView> WifiDetailsView = new ArrayList<>();
        mIWiFiDetailsPresenter.addView(mWiFiDetailsView);
        verify(mWifiDetailsViewList, never()).remove(mWiFiDetailsView);
    }

    /**
     * @brief Test function used to remove objects from list with parameter mWifiDetailsFragment
     * not null value.
     */
    @Test
    public void test_removeView_wifiDetailsView_not_null() {
        List<IWiFiDetailsView> WifiDetailsView = new ArrayList<>();
        mIWiFiDetailsPresenter.removeView(mWiFiDetailsView);
        verify(mWifiDetailsViewList, never()).remove(mWiFiDetailsView);
    }

    /**
     * @brief Test function used to remove objects from list with parameter mWifiDetailsFragment as
     * null value.
     */
    @Test
    public void test_removeView_wifiDetailsView_null() {
        WiFiDetailsFragment mWifiDetailsFragment = null;
        mIWiFiDetailsPresenter.removeView(mWifiDetailsFragment);
        verify(mWifiDetailsViewList, never()).remove(mWifiDetailsFragment);
    }

    /**
     * @brief Test function used to check software downloads over wifi status with return status
     * true.
     */
    @Test
    public void test_isSoftwareDownloadsOverWifiEnabled_status_enabled() {
        boolean status = true;
        Mockito.when(mWiFiDetailsModel.isSoftwareDownloadsOverWifiEnabled()).thenReturn(true);
        assertEquals(status, mIWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled());
    }

    /**
     * @brief Test function used to check software downloads over wifi status with return status
     * false.
     */
    @Test
    public void test_isSoftwareDownloadsOverWifiEnabled_status_disabled() {
        boolean status = false;
        assertEquals(status, mIWiFiDetailsPresenter.isSoftwareDownloadsOverWifiEnabled());
        verify(mWiFiDetailsModel, atLeastOnce()).isSoftwareDownloadsOverWifiEnabled();
    }

    /**
     * @brief Test function for software downloads over wifi status true.
     */
    @Test
    public void test_setSoftwareDownloadsOverWifiStatus_status_true() {
        boolean status = true;
        mIWiFiDetailsPresenter.setSoftwareDownloadsOverWifiStatus(status);
        verify(mWiFiDetailsModel, atLeastOnce()).setSoftwareDownloadsOverWifiStatus(status);
    }

    /**
     * @brief Test function for software downloads over wifi status false.
     */
    @Test
    public void test_setSoftwareDownloadsOverWifiStatus_status_false() {
        boolean status = false;
        mIWiFiDetailsPresenter.setSoftwareDownloadsOverWifiStatus(status);
        verify(mWiFiDetailsModel, atLeastOnce()).setSoftwareDownloadsOverWifiStatus(status);
    }

    /**
     * @brief Test function used to notify wifi enable status changed with return true.
     */
    @Test
    public void test_onWiFiEnableStatusChanged_wifi_enable_status_true() throws NoSuchFieldException, IllegalAccessException {
        boolean wifiEnableStatus = true;
        mIWiFiDetailsPresenter.onWiFiEnableStatusChanged(wifiEnableStatus);
        List<IWiFiDetailsView> mWifiListView = new ArrayList<>();
        setPrivateField("mWiFiDetailsView",mWifiListView);
        IWiFiDetailsView mIWiFiDetailsView = mock(IWiFiDetailsView.class);
        mWifiListView.add(mIWiFiDetailsView);
        mWifiListView.add(null);
        iWiFiDetailsPresenter.onWiFiEnableStatusChanged(true);
    }

    /**
     * @brief Test function used to notify wifi scan started with wifi details list not null value.
     */
    @Test
    public void wiFiScanStarted_not_null() throws IllegalAccessException, NoSuchFieldException {
        List<IWiFiDetailsView> mWifiListView = new ArrayList<>();
        mWifiListView.add(mWiFiDetailsView);
        Field field = mIWiFiDetailsPresenter.getClass().getDeclaredField("mWiFiDetailsView");
        field.setAccessible(true);
        field.set(mIWiFiDetailsPresenter, mWifiListView);
        mIWiFiDetailsPresenter.wiFiScanStarted();
        verify(mWiFiDetailsView, atLeastOnce()).wiFiScanStarted();
    }

    /**
     * @brief Test function used to notify wifi scan started with wifi details list null value.
     */
    @Test
    public void wiFiScanStarted_null() throws IllegalAccessException, NoSuchFieldException {
        WiFiDetailsFragment mWiFiDetailsFragment = null;
        List<IWiFiDetailsView> mWifiListView = new ArrayList<>();
        mWifiListView.add(mWiFiDetailsFragment);
        Field field = mIWiFiDetailsPresenter.getClass().getDeclaredField("mWiFiDetailsView");
        field.setAccessible(true);
        field.set(mIWiFiDetailsPresenter, mWifiListView);
        mIWiFiDetailsPresenter.wiFiScanStarted();
        verify(mWiFiDetailsView, times(0)).wiFiScanStarted();
    }

    /**
     * @brief method to test onConnectionFailure().
     */
    @Test
    public void test_onConnectionFailure() throws NoSuchFieldException, IllegalAccessException {
        List<IWiFiDetailsView> mWiFiDetailsView = new ArrayList<>();
        IWiFiDetailsView mIWiFiDetailsView = mock(IWiFiDetailsView.class);
        mWiFiDetailsView.add(mIWiFiDetailsView);
        mWiFiDetailsView.add(null);
        Field field = mIWiFiDetailsPresenter.getClass().getDeclaredField("mWiFiDetailsView");
        field.setAccessible(true);
        field.set(mIWiFiDetailsPresenter, mWiFiDetailsView);
        mIWiFiDetailsPresenter.onConnectionFailure();
    }

    /**
     * @brief method to test onVehicleMotionStateChanged().
     */
    @Test
    public void test_onVehicleMotionStateChanged() throws NoSuchFieldException, IllegalAccessException {
        //ERestrictionState eRestrictionState = null;
        List<IWiFiDetailsView> mWiFiDetailsView = new ArrayList<>();
        IWiFiDetailsView mIWiFiDetailsView = Mockito.mock(IWiFiDetailsView.class);
        mWiFiDetailsView.add(mIWiFiDetailsView);
        mWiFiDetailsView.add(null);
        Field field = mIWiFiDetailsPresenter.getClass().getDeclaredField("mWiFiDetailsView");
        field.setAccessible(true);
        field.set(mIWiFiDetailsPresenter, mWiFiDetailsView);
        iWiFiDetailsPresenter.onVehicleMotionStateChanged(ERestrictionState.NOT_RESTRICTED);
    }

    /**
     * @brief method to test initialize().
     */
    @Test
    public void test_initialize() throws NoSuchFieldException, IllegalAccessException {
        mIWiFiDetailsPresenter.initialize(mContext);
        verify(mWiFiDetailsModel, atLeastOnce()).initialize(mContext);
    }

    /**
     * @brief method to test getNetworkCredentials().
     */
    @Test
    public void test_getNetworkCredentials() throws NoSuchFieldException, IllegalAccessException {
        iWiFiDetailsPresenter.getNetworkCredentials("NetworkName");
        verify(mWiFiDetailsModel, atLeastOnce()).getNetworkCredentials("NetworkName");
    }

    @Test
    public void testIsWifiScanning() throws Exception {
        boolean result = iWiFiDetailsPresenter.isWifiScanning();
        Assert.assertEquals(false, result);
    }

    @Test
    public void testOnExitApplication() throws Exception {
        iWiFiDetailsPresenter.onExitApplication();
    }

    @Test
    public void testRequestSwitchWifiAdapters() throws Exception {
        iWiFiDetailsPresenter.requestSwitchWifiAdapters(mock(WifiModeInfo.class), mock(IWifiModeCallback.class));
    }

    @Test
    public void testRemoveUnauthorizedNetwork() throws Exception {
        iWiFiDetailsPresenter.removeUnauthorizednetwork();
    }

    @Test
    public void testShowConnectionDelayPopup() throws Exception {
        List<IWiFiDetailsView> mWiFiDetailsView = new ArrayList<>();
        setPrivateField("mWiFiDetailsView", mWiFiDetailsView);
        mWiFiDetailsView.add(mock(IWiFiDetailsView.class));
        mWiFiDetailsView.add(null);
        iWiFiDetailsPresenter.showConnectionDelayPopUp();
    }

    @Test
    public void testDismissConnectionDelayPopup() throws Exception {
        iWiFiDetailsPresenter.dismissConnectionDelayPopup();
    }

    @Test
    public void testAddEikView_if() throws Exception {
        iWiFiDetailsPresenter.addEikView(mock(IExternalInputKeyView.class));
    }

    @Test
    public void testAddEikView_else() throws Exception {
        iWiFiDetailsPresenter.addEikView(null);
    }

    @Test
    public void testGetEikView() throws Exception {
        mIExternalInputKeyViewList.add(mock(IExternalInputKeyView.class));
        setPrivateField("mIExternalInputKeyViewList", mIExternalInputKeyViewList);
        iWiFiDetailsPresenter.getEikView();
    }

    @Test
    public void testRemoveEikView_firstIf() throws Exception {
        setPrivateField("mIExternalInputKeyViewList", mIExternalInputKeyViewList);
        iWiFiDetailsPresenter.removeEikView(mock(IExternalInputKeyView.class));
    }

    @Test
    public void testRemoveEikView_secondIf() throws Exception {
        IExternalInputKeyView iExternalInputKeyView = mock(IExternalInputKeyView.class);
        mIExternalInputKeyViewList.add(iExternalInputKeyView);
        setPrivateField("mIExternalInputKeyViewList", mIExternalInputKeyViewList);
        iWiFiDetailsPresenter.removeEikView(iExternalInputKeyView);
    }

    @Test
    public void testOnHkBackBtnPressed_if() throws Exception {
        iWiFiDetailsPresenter.onHkBackBtnPressed();
    }

    @Test
    public void testOnHkBackBtnPressed_else() throws Exception {
        IExternalInputKeyView iExternalInputKeyView = mock(IExternalInputKeyView.class);
        mIExternalInputKeyViewList.add(iExternalInputKeyView);
        setPrivateField("mIExternalInputKeyViewList", mIExternalInputKeyViewList);
        iWiFiDetailsPresenter.onHkBackBtnPressed();
    }

    @Test
    public void testSubscribeHkBackBtn() throws Exception {
        iWiFiDetailsPresenter.subscribeHkBackBtn();
    }

    @Test
    public void testRemoveDelayPopupHandler() throws Exception {
        iWiFiDetailsPresenter.removeDelayPopupHandler();
    }

    @Test
    public void testUnsubscribeHkBackBackBtn() throws Exception {
        iWiFiDetailsPresenter.unSubscribeHkBackBtn();
    }

    @Test
    public void testOnNotifyViewChange_if() throws Exception {
        iWiFiDetailsPresenter.onNotifyViewChange(1);
    }

    @Test
    public void testOnNotifyViewChange() throws Exception {
        mIExternalInputKeyViewList.add(mock(IExternalInputKeyView.class));
        setPrivateField("mIExternalInputKeyViewList", mIExternalInputKeyViewList);
        iWiFiDetailsPresenter.onNotifyViewChange(1);
    }

    @Test
    public void testIsUserTouchedOnViewIsValid() throws Exception {
        iWiFiDetailsPresenter.isUserTouchedOnViewIsValid(4);
    }
}
