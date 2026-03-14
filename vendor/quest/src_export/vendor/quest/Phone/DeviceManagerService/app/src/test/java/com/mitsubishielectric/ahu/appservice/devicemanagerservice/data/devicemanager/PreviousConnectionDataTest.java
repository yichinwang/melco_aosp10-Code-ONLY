package com.mitsubishielectric.ahu.appservice.devicemanagerservice.data.devicemanager;


import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.lang.reflect.Field;

/**
 * @brief   Class used to test PreviousConnectionDataTest
 */
public class PreviousConnectionDataTest {

    /**
     * Instance of UserDataManager
     */
    @InjectMocks
    private PreviousConnectionData mPreviousConnectionData;

    /**
     * Device ID for testing
     */
    private String mDeviceId = "5s";


    /**
     * @brief This method will run to
     *         initialise the member variables before running test
     */
    @Before
    public void setUp(){
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Setter method to set previous device id
     */
    @Test
    public void test_setPreviousDeviceId() {
        mPreviousConnectionData.setPreviousDeviceId(mDeviceId);
    }

    /**
     * @brief Setter method to set previous connection status
     */
    @Test
    public void test_setPreviousStatus() {
        int status = 1;
        mPreviousConnectionData.setPreviousStatus(status);
    }

    /**
     * @brief Setter method to set previous profile
     */
    @Test
    public void test_setPreviousProfile() {
        int profile = 5;
        mPreviousConnectionData.setPreviousProfile(profile);

    }

    /**
     * @brief Getter method to get device id
     */
   @Test
    public void test_getPreviousDeviceId() {
        String mPreviousDeviceID = mPreviousConnectionData.getPreviousDeviceId();
    }

    /**
     * @brief Getter method to get previous profile
     */
    @Test
    public void test_getPreviousProfile() {
        mPreviousConnectionData.getPreviousProfile();
    }

    /**
     * @brief getter method to get previous connection status
     */
    @Test
    public void test_getPreviousStatus() {
        mPreviousConnectionData.getPreviousStatus();
    }

    /**
     * @brief getter method to getPreviousA2dpProfile
     */
    @Test
    public void test_getPreviousA2dpProfile() {
        mPreviousConnectionData.getPreviousA2dpProfile();
    }

    /**
     * @brief getter method to isHfpConnected
     */
    @Test
    public void test_isHfpConnected() {
        mPreviousConnectionData.isHfpConnected();
    }

    /**
     * @brief getter method to isA2dpConnected
     */
    @Test
    public void test_isA2dpConnected() {
        mPreviousConnectionData.isA2dpConnected();
    }

    /**
     * @brief getter method tosetA2dpConnected
     */
    @Test
    public void test_setA2dpConnected() {
        mPreviousConnectionData.setA2dpConnected(true);
    }

    /**
     * @brief getter method setPreviousA2dpProfile
     */
    @Test
    public void test_setPreviousA2dpProfile() {
        mPreviousConnectionData.setPreviousA2dpProfile(2);
    }

    /**
     * @brief getter method setIsHfpInQueue
     */
    @Test
    public void test_setIsHfpInQueue() {
        mPreviousConnectionData.setIsHfpInQueue(true);
    }

    /**
     * @brief getter method setHfpConnected
     */
    @Test
    public void test_setHfpConnected() {
        mPreviousConnectionData.setHfpConnected(true);
    }


    /**
     * @brief getter method setA2dpDeviceId
     */
    @Test
    public void test_setA2dpDeviceId() {
        mPreviousConnectionData.setA2dpDeviceId("deviceID");
    }

    /**
     * @brief getter method getPrvDisconnectedId
     */
    @Test
    public void test_getPrvDisconnectedId() {
        mPreviousConnectionData.getPrvDisconnectedId(DeviceConstants.PROFILE_HFP);
        mPreviousConnectionData.getPrvDisconnectedId(DeviceConstants.PROFILE_A2DP);
    }
   /**
     * @brief getter method isHfpInQueue
     */
    @Test
    public void test_isHfpInQueue() {
        mPreviousConnectionData.isHfpInQueue();
    }
   /**
     * @brief getter method isA2dpInQueue
     */
    @Test
    public void test_isA2dpInQueue() {
        mPreviousConnectionData.isA2dpInQueue();
    }

    /**
     * @brief getter method getA2dpDeviceId
     */
    @Test
    public void test_getA2dpDeviceId() throws IllegalAccessException, NoSuchFieldException {

        Field field = mPreviousConnectionData.getClass().getDeclaredField("mA2dpDeviceId");
        field.setAccessible(true);
        field.set(mPreviousConnectionData, "DeviceId");
        String result = mPreviousConnectionData.getA2dpDeviceId();
        Assert.assertEquals(result,"DeviceId");
    }

}

