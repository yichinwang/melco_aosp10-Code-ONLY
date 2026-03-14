/**
 * @file        WiFiDataTest.java
 * @brief       test class for WiFiData.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Binet B
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;

import static junit.framework.Assert.assertEquals;

/**
 * @brief test class for WiFiData.
 */
@RunWith(PowerMockRunner.class)
public class WiFiDataTest {

    /**
     * Instance of WiFiData.
     */
    @InjectMocks
    private WiFiData mWiFiData;

    /**
     * Available network strength level.
     */
    private int mNetWorkLevel;

    /**
     * @brief method to test getNetworkName().
     */
    @Test
    public void test_getNetworkName() {
        mWiFiData.getNetworkName();
    }

    /**
     * @brief method to test setNetworkName().
     */
    @Test
    public void test_setNetworkName() {
        mWiFiData.setNetworkName("NetworkName");
    }

    /**
     * @brief method to test setNetworkName() with null value.
     */
    @Test
    public void test_setNetworkName_Null() {
        mWiFiData.setNetworkName(null);
    }

    /**
     * @brief method to test getNetWorkLevel().
     */
    @Test
    public void test_getNetWorkLevel() {
        mWiFiData.getNetWorkLevel();
    }

    /**
     * @brief method to test setNetWorkLevel().
     */
    @Test
    public void test_setNetWorkLevel() {
        mWiFiData.setNetWorkLevel(0);
    }

    /**
     * @brief method to test getNetWorkConnectionStatus() with return connection status true.
     */
    @Test
    public void test_getNetWorkConnectionStatus_true() throws NoSuchFieldException,
            IllegalAccessException {
        boolean value=true;
        Field field=mWiFiData.getClass()
                .getDeclaredField("mNetworkConnectionStatus");
        field.setAccessible(true);
        field.set(mWiFiData,value);
        assertEquals(true, mWiFiData.getNetWorkConnectionStatus());
    }

    /**
     * @brief method to test getNetWorkConnectionStatus() with return connection status false.
     */
    @Test
    public void test_getNetWorkConnectionStatus_false() {
        boolean connectionStatus = mWiFiData.getNetWorkConnectionStatus();
        assertEquals(false, connectionStatus);
    }

    /**
     * @brief method to test setNetWorkConnectionStatus() with netWorkConnectionStatus true.
     */
    @Test
    public void test_setNetWorkConnectionStatus_true() {
        boolean netWorkConnectionStatus = true;
        mWiFiData.setNetWorkConnectionStatus(netWorkConnectionStatus);
    }

    /**
     * @brief method to test setNetWorkConnectionStatus() with netWorkConnectionStatus false.
     */
    @Test
    public void test_setNetWorkConnectionStatus_false() {
        boolean netWorkConnectionStatus = false;
        mWiFiData.setNetWorkConnectionStatus(netWorkConnectionStatus);
    }

    /**
     * @brief method to test getNetworkSavedStatus() with return NetworkSavedStatus true.
     */
    @Test
    public void test_getNetworkSavedStatus_false() {
        boolean networkSavedStatus = mWiFiData.getNetworkSavedStatus();
        assertEquals(false,networkSavedStatus);
    }

    /**
     * @brief method to test getNetworkSavedStatus() with return NetworkSavedStatus false.
     */
    @Test
    public void test_getNetworkSavedStatus_true() throws NoSuchFieldException, IllegalAccessException {
        boolean value=true;
        Field field = mWiFiData.getClass()
                .getDeclaredField("mNetworkConnectionStatus");
        field.setAccessible(true);
        field.set(mWiFiData,value);
        assertEquals(true,mWiFiData.getNetWorkConnectionStatus());
    }

    /**
     * @brief method to test setNetworkSavedStatus() with networkSavedStatus true.
     */
    @Test
    public void setNetworkSavedStatus_true(){
        mWiFiData.setNetworkSavedStatus(true);
    }

    /**
     * @brief method to test setNetworkSavedStatus() with networkSavedStatus true.
     */
    @Test
    public void setNetworkSavedStatus_false() {
        mWiFiData.setNetworkSavedStatus(false);
    }

    /**
     * @brief method to test getNetworkId() with  return Network Id.
     */
    @Test
    public void getNetworkId() throws NoSuchFieldException, IllegalAccessException {
        String value="1234";
        Field field=mWiFiData.getClass()
                .getDeclaredField("mNetworkId");
        field.setAccessible(true);
        field.set(mWiFiData,value);
        assertEquals(value,mWiFiData.getNetworkId());
    }

    /**
     * @brief method to test getNetworkId() with  return Network Id null.
     */
    @Test
    public void getNetworkId_Null() {
        assertEquals(null,mWiFiData.getNetworkId());
    }

    /**
     * @brief method to test setNetworkId().
     */
    @Test
    public void setNetworkId() {
        mWiFiData.setNetworkId("NetworkId");
    }

    /**
     * @brief method to test setNetworkId() with networkId null.
     */
    @Test
    public void setNetworkId_Null() {
        mWiFiData.setNetworkId(null);
    }

    @Test
    public void testToString(){
        mWiFiData.toString();
    }

    @Test
    public void testGetNetworkSecurity() throws Exception{
        mWiFiData.setNetworkSecurity(0);
        int result = mWiFiData.getNetworkSecurity();
        Assert.assertEquals(0, result);
    }

    @Test
    public void testSetNetworkSecurity() throws Exception{
        mWiFiData.setNetworkSecurity(9);
    }
}