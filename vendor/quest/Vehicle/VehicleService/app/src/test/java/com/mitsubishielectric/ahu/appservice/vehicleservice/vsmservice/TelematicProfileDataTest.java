/**
 * @file       TelematicProfileDataTest.java
 * @brief      This file contains the Junit test cases for TelematicProfileData class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Jakir Hussain
 */

package com.mitsubishielectric.ahu.appservice.vehicleservice.vsmservice;

import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;
import org.powermock.core.classloader.annotations.PrepareForTest;

/**
 * @brief Test for TelematicProfileData class.
 */
@RunWith(MockitoJUnitRunner.class)
@PrepareForTest({TelematicSettingReq.class})
public class TelematicProfileDataTest {

    /**
     * Variable to store  object of TelematicSettingReq.
     */

    private TelematicSettingReq mTelematicSettingReq;

    /**
     * Variable to store mocked object of TelematicProfileData.
     */

    private TelematicProfileData telematicProfileData;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mTelematicSettingReq = new TelematicSettingReq();
        telematicProfileData = new TelematicProfileData();
    }

    /**
     * @brief Method to test fillData() method.
     */
    @Test(expected = Exception.class)
    public void test_fillData() throws Exception {
        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.LIGHT_INTERIOR_AMBIENT_LIGHTING,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.LIGHT_AUTO_DIM_HIGH_BEAMS,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.SAFETY_BLIND_SPOT_ALERT,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.UNITS_FUEL_CONSUMPTION,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.LIGHT_CORNERING_LIGHTS,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.UNITS_DISTANCE,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.LIGHT_DAYTIME_RUNNING_LIGHTS,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.LIGHT_HEADLIGHT_SENSITIVITY,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.LIGHT_GREETING_LIGHTS,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.DOORS_PASSIVE_ENTRY,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.MIRROR_RAIN_SENSOR,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.DOORS_REMOTE_DOOR_UNLOCK,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.SDW_SETTING,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.SDW_CHIME_VOLUME,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_LOCK,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.RESET_TRIP_A,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.RESET_TRIP_B,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.DOORS_SOUND_HORN_WITH_REMOTE_START,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.DOORS_AUTO_DOOR_LOCKS,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.UNITS_TEMPERATURE,
                100);

        telematicProfileData.fillData(VsmServiceInterfaceConstants.Kind.LANGUAGE,
                100);
    }

    @Test
    public void testGetDataByte() {
        byte[] mocked_data = new byte[]{0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00, 0x00,
                0x00, 0x00, 0x00, 0x00, 0x00, 0x01};

        mTelematicSettingReq.getAmbientLightingLevel();
        mTelematicSettingReq.getAutoHighBeamEnable();
        mTelematicSettingReq.getBsdEnable();
        mTelematicSettingReq.getConsumptionUnit();
        mTelematicSettingReq.getCorneringEnable();
        mTelematicSettingReq.getDistanceUnit();
        mTelematicSettingReq.getDrlEnable();
        mTelematicSettingReq.getExternalLightSensorLevel();
        mTelematicSettingReq.getGreetingLightsEnable();
        mTelematicSettingReq.getPassiveEntry();
        mTelematicSettingReq.getRainSensorLevel();
        mTelematicSettingReq.getRemoteDoorUnlock();
        mTelematicSettingReq.getResetTripA();
        mTelematicSettingReq.getResetTripB();
        mTelematicSettingReq.getSdw();
        mTelematicSettingReq.getSdwChimeVolume();
        mTelematicSettingReq.getSoundHornLock();
        mTelematicSettingReq.getSoundHornRemoteStart();
        mTelematicSettingReq.getSpeedLockDoorEnable();
        mTelematicSettingReq.getTemperatureUnit();
        mTelematicSettingReq.getLanguage();
        byte[] result = telematicProfileData.getDataByte();
        Assert.assertNotNull( result);
    }
}