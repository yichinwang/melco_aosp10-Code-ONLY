/**
 * @file      ClimatePopupProvider.java
 * @brief     This class ClimatePopupProvider to get the all the related to the pop up and view update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED.
 * @author    Suresh Kispotta
 */
package com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavModePopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.BlowerNavSpeedPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavAutoPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavDefrostPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavOffOnPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.ClimateNavTempPopupBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatOffPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvPsgTempSyncedPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempAndSeatPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusDrvTempPopUpBuilder;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempAndSeatPopUp;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.views.StatusPsgTempPopUp;

import org.junit.Assert;
import org.junit.Test;

/**
 * @brief Class to provide the driver and passenger details driver temp.
 */
public class BuilderTest {

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createDrvPsgSyncedTemp() throws Exception {
        StatusDrvPsgTempSyncedPopUp.Builder result = ClimatePopupFactory
                .Builder.createDrvPsgSyncedTemp(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createDriverPassengerTempSeat() throws Exception {
        StatusDrvPsgTempSeatPopUp.Builder result = ClimatePopupFactory
                .Builder.createDriverPassengerTempSeat(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createDriverTemSeat() throws Exception {
        StatusDrvTempAndSeatPopUpBuilder.Builder result = ClimatePopupFactory
                .Builder.createDriverTemSeat(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createPsgTemSeat() throws Exception {
        StatusPsgTempAndSeatPopUp.Builder result = ClimatePopupFactory
                .Builder.createPsgTemSeat(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createDriverPassengerTempSeatOff() throws Exception {
        StatusDrvPsgTempSeatOffPopUp.Builder result = ClimatePopupFactory
                .Builder.createDriverPassengerTempSeatOff(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createDriverTemp() throws Exception {
        StatusDrvTempPopUpBuilder.Builder result = ClimatePopupFactory
                .Builder.createDriverTemp(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createPassengerTemp() throws Exception {
        StatusPsgTempPopUp.Builder result = ClimatePopupFactory
                .Builder.createPassengerTemp(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createClimateNavOff() throws Exception {
        ClimateNavOffOnPopupBuilder.Builder result = ClimatePopupFactory
                .Builder.createClimateNavOff(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createClimateNavAuto() throws Exception {
        ClimateNavAutoPopupBuilder.Builder result = ClimatePopupFactory
                .Builder.createClimateNavAuto(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createClimateNavTemp() throws Exception {
        ClimateNavTempPopupBuilder.Builder result = ClimatePopupFactory
                .Builder.createClimateNavTemp(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createClimateNavBlowerSpeed() throws Exception {
        BlowerNavSpeedPopUpBuilder.Builder result = ClimatePopupFactory
                .Builder.createClimateNavBlowerSpeed(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createClimateNavBlowerMode() throws Exception {
        BlowerNavModePopUpBuilder.Builder result = ClimatePopupFactory
                .Builder.createClimateNavBlowerMode(null);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check the method is setting the Climate boolean value.
     * @throws Exception
     */
    @Test
    public void test_createClimateNavDefMode() throws Exception {
        ClimateNavDefrostPopupBuilder.Builder result = ClimatePopupFactory
                .Builder.createClimateNavDefMode(null);
        Assert.assertNotNull(result);
    }
}