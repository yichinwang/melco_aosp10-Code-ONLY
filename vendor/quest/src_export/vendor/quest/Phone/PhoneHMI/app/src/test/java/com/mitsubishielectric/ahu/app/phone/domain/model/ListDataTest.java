/**
 * @file ListDataTest.java
 * @brief Test class for ListData class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *         ALL RIGHTS RESERVED
 * @author Chinchu Jose A
 */

package com.mitsubishielectric.ahu.app.phone.domain.model;

import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;

import junit.framework.Assert;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief This class is used for testing ListDataTest.
 */
@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE)
public class ListDataTest {

    /**
     * Represent  list.
     */
    ListData listData = new ListData(0, "listName", 0,true);

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method used for testing SetDeviceFavorite.
     */
    @Test
    public void test_setDeviceFavorite() throws Exception {
        listData.setDeviceFavorite(0);
    }

    /**
     * @brief Method used for testing toString.
     */
    @Test
    public void test_toString() throws Exception {
        String result = listData.toString();
        Assert.assertEquals("Id : 0 T : 0 E : true N : listName", result);
    }

    /**
     * @brief Method used for testing getListItemName .
     */
    @Test
    public void test_getListItemName() throws Exception {
        listData.getListItemName();
    }

    /**
     * @brief Method used for testing setListItemName.
     */
    @Test
    public void test_setListItemName() throws Exception {
        listData.setListItemName("");
    }

    /**
     * @brief Method used for testing getDeviceData.
     */
    @Test
    public void test_getDeviceData() throws Exception {
        listData.getDeviceData();
    }

    /**
     * @brief Method used for testing getProjectionProfileType.
     */
    @Test
    public void get_projectionProfileType() throws Exception {
        listData.getProjectionProfileType();
    }

    /**
     * @brief Method used for testing getMultiPhoneStatus.
     */
    @Test
    public void test_getMultiPhoneStatus() {
        listData.getMultiPhoneStatus();
    }

    /**
     * @brief Method used for testing setMultiPhoneStatus.
     */
    @Test
    public void test_setMultiPhoneStatus() {
        listData.setMultiPhoneStatus(true);
    }

    /**
     * @brief Method used for testing setMultiPhoneStatusFalse.
     */
    @Test
    public void test_setMultiPhoneStatusFalse() {
        listData.setMultiPhoneStatus(false);
    }

    /**
     * @brief Method used for testing getDeviceFavorite.
     */
    @Test
    public void test_getDeviceFavorite() {
        listData.getDeviceFavorite();
    }

    /**
     * @brief Method used for testing setDeviceFavorite.
     */
    @Test
    public void test_setDeviceFavoriteWithFavorite() {
        listData.setDeviceFavorite(1);
    }

    /**
     * @brief Method used for testing getFavoriteTwoEnableStatus.
     */
    @Test
    public void test_getFavoriteTwoEnableStatus() {
        listData.getFavoriteTwoEnableStatus();
    }

    /**
     * @brief Method used for testing setFavoriteTwoEnableStatus .
     */
    @Test
    public void test_setFavoriteTwoEnableStatus() {
        listData.setFavoriteTwoEnableStatus(true);
    }

    /**
     * @brief Method used for testing isDeviceConnected.
     */
    @Test
    public void test_isDeviceConnected() {
        listData.isDeviceConnected();
    }

    /**
     * @brief Method used for testing setConnectionStatus.
     */
    @Test
    public void test_setConnectionStatus() {
        listData.setConnectionStatus(true);
    }

    /**
     * @brief Method used for testing isItemEnabled .
     */
    @Test
    public void test_isItemEnabled() {
        listData.isItemEnabled();
    }

    /**
     * @brief Method used for testing setItemEnabled.
     */
    @Test
    public void test_setItemEnabled() {
        listData.setItemEnabled(true);
    }

    /**
     * @brief Method used for testing getListItemType.
     */
    @Test
    public void test_getListItemType() {
        int result = listData.getListItemType();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for testing getListItemIndex.
     */
    @Test
    public void test_getListItemIndex() {
        int result = listData.getListItemIndex();
        assertEquals(0, result);
    }

    /**
     * @brief Method used for testing setListItemIndex.
     */
    @Test
    public void test_setListItemIndex() throws Exception {
        listData.setListItemIndex(0);
    }

    /**
     * @brief Method used for testing getGlobalDndStatus .
     */
    @Test
    public void test_getGlobalDndStatus() {
        boolean result = listData.getGlobalDndStatus();
        assertEquals(false, result);
    }

    /**
     * @brief Method used for testing setGlobalDndStatus.
     */
    @Test
    public void test_setGlobalDndStatus() throws Exception {
        listData.setGlobalDndStatus(true);
    }

    /**
     * @brief Method used for testing getTempFavoriteIndex.
     */
    @Test
    public void test_getTempFavoriteIndex() {
        int result = listData.getTempFavoriteIndex();
        assertEquals(0, result);

    }

    /**
     * @brief Method used for testing setTempFavoriteIndex .
     */
    @Test
    public void test_setTempFavoriteIndex() throws Exception {
        listData.setTempFavoriteIndex(0);
    }

    /**
     * @brief Method used for testing setDeviceData.
     */
    @Test
    public void test_setDeviceData() throws Exception {
        DeviceData deviceData = new DeviceData();
        listData.setDeviceData(deviceData);
    }

    /**
     * @brief Method used for testing setProjectionProfileType .
     */
    @Test
    public void test_setProjectionProfileType() throws Exception {
        listData.setProjectionProfileType(0);
    }

    /**
     * @brief Method used for testing setListItemType.
     */
    @Test
    public void test_setListItemType() throws Exception {
        listData.setListItemType(0);
    }
}

