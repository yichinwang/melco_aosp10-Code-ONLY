/**
 * @file        WiFiDataTest.java
 * @brief       test class for WiFiData.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.model;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.WiFiData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupNotificationListener;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static junit.framework.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief test class for WiFiData.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({WifiClientData.class, LogUtility.class})
public class WiFiClientDataTest {

    /**
     * Instance of WiFiData.
     */
    @Mock
    private WifiClientData mWifiClientData;

    /**
     * Available network strength level.
     */
    private int mNetWorkLevel;


    @Mock
    LogUtility mLogUtility;


    @Before
    public void setup() throws Exception{
        PowerMockito.mockStatic(WifiClientData.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mWifiClientData = new WifiClientData(0, mock(ExtPopupReqInfo.class),mock(ExtPopupNotificationListener.class));
        WifiClientData wifiClientData = new WifiClientData();

    }

    /**
     * @brief method to test setErrorCode
     */
    @Test
    public void test_setErrorCode() {
        mWifiClientData.setErrorCode(100);
    }

    /**
     * @brief method to test getErrorCode
     */
    @Test
    public void test_getErrorCode() {
        mWifiClientData.getErrorCode();
    }

    /**
     * @brief method to test getErrorMessage
     */
    @Test
    public void test_getErrorMessage() {
        mWifiClientData.getErrorMessage();
    }

    /**
     * @brief method to test getmTimeRemaining
     */
    @Test
    public void test_getTimeRemaining() {
        mWifiClientData.getmTimeRemaining();
    }

    /**
     * @brief method to test setmTimeRemaining
     */
    @Test
    public void test_setmTimeRemaining() {
        mWifiClientData.setmTimeRemaining(1000);
    }

    /**
     * @brief method to test setErrorMessage
     */
    @Test
    public void test_setErrorMessage() {
        mWifiClientData.setErrorMessage("message");
    }

    /**
     * @brief method to test getPopupType
     */
    @Test
    public void test_getPopupType() {
        mWifiClientData.getPopupType();
    }

    /**
     * @brief method to test getPhase
     */
    @Test
    public void test_getPhase() {
        mWifiClientData.getPhase();
    }

    /**
     * @brief method to test getProgress
     */
    @Test
    public void test_getProgress() {
        mWifiClientData.getProgress();
    }

    /**
     * @brief method to test setPhase
     */
    @Test
    public void test_setPhase() {
        mWifiClientData.setPhase(1);
    }

    /**
     * @brief method to test setProgress
     */
    @Test
    public void test_setProgress() {
        mWifiClientData.setProgress(11);
    }

    /**
     * @brief method to test setTimeout
     */
    @Test
    public void test_setTimeout() {
        mWifiClientData.setTimeout(5);
    }

    /**
     * @brief method to test getUpdateDetails
     */
    @Test
    public void test_getUpdateDetails() {
        mWifiClientData.getUpdateDetails();
    }
    /**
     * @brief method to test getUpdateDetails
     */
    @Test
    public void test_setUpdateDetails() {
        mWifiClientData.setUpdateDetails("details");
    }

    @Test
    public void test_getPopupReqInfo() throws Exception{
        mWifiClientData.getPopupReqInfo();
    }

    @Test
    public void test_getPopupNotificationListener() throws Exception{
        mWifiClientData.getPopupNotificationListener();
    }

    @Test
    public void test_getTimeout() throws Exception{
        mWifiClientData.getTimeout();
    }

    @Test
    public void testSetCountryCode() throws Exception{
        mWifiClientData.setCountryCode(90);
    }

    @Test
    public void testGetCountryCode() throws Exception{
        WifiClientData.setCountryCode(0);
        int result = WifiClientData.getCountryCode();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetVehicleModel() throws Exception{
        WifiClientData.setVehicleModel("Model");
    }

    @Test
    public void test_getVehicleModel() throws Exception{
        WifiClientData.getVehicleModel();
    }

}