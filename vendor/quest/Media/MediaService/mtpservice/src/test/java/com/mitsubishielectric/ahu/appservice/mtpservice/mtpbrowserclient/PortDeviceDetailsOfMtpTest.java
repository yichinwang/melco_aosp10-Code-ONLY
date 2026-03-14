/**
 * @file        PortDeviceDetailsOfMtp.java
 * @brief       This class is used to store device port related information of a connected device
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Gokul
 */

package com.mitsubishielectric.ahu.appservice.mtpservice.mtpbrowserclient;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.MockitoAnnotations;

/**
 *  @brief Class contains the JUnit test cases for PortDeviceDetailsOfMtpTest class.
 *  All the test cases for methods in the PortDeviceDetailsOfMtp is included in this class.
 */
public class PortDeviceDetailsOfMtpTest {

    private PortDeviceDetailsOfMtp portDeviceDetailsOfMtp;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        portDeviceDetailsOfMtp = new PortDeviceDetailsOfMtp();
    }

    /**
     * @brief Method to test getSourceType.
     */
    @Test
    public void test_getSourceType() {
        portDeviceDetailsOfMtp.setSourceType(1);
        Assert.assertEquals(1, portDeviceDetailsOfMtp.getSourceType());
    }

    /**
     * @brief Method to test getPortNumber.
     */
    @Test
    public void test_getPortNumber() {
        portDeviceDetailsOfMtp.setPortNumber("1");
        Assert.assertEquals("1", portDeviceDetailsOfMtp.getPortNumber());
    }

    /**
     * @brief Method to test getPortNumber.
     */
    @Test
    public void test_getDeviceId() {
        portDeviceDetailsOfMtp.setDeviceId("1");
        Assert.assertEquals("1", portDeviceDetailsOfMtp.getDeviceId());
    }

    /**
     * @brief Method to test isDeviceConnected.
     */
    @Test
    public void test_isDeviceConnected() {
        portDeviceDetailsOfMtp.setDeviceConnected(true);
        Assert.assertTrue(portDeviceDetailsOfMtp.isDeviceConnected());
    }

    /**
     * @brief Method to test  isDeviceConnected.
     */
    @Test
    public void test_isScanCompleted() {
        portDeviceDetailsOfMtp.setScanCompleted(true);
        Assert.assertTrue(portDeviceDetailsOfMtp.isScanCompleted());
    }

    /**
     * @brief Method to test  isPlayBackStarted.
     */
    @Test
    public void test_isPlayBackStarted() {
        portDeviceDetailsOfMtp.setPlayBackStarted(true);
        Assert.assertTrue(portDeviceDetailsOfMtp.isPlayBackStarted());
    }

    /**
     * @brief Method to test  isSubscribedForRoot.
     */
    @Test
    public void test_isSubscribedForRoot() {
        portDeviceDetailsOfMtp.setSubscribedForRoot(true);
        Assert.assertTrue(portDeviceDetailsOfMtp.isSubscribedForRoot());
    }

    /**
     * @brief Method to test  isPlayableFilesFound.
     */
    @Test
    public void test_isPlayableFilesFound() {
        portDeviceDetailsOfMtp.setPlayableFilesFound(true);
        Assert.assertTrue(portDeviceDetailsOfMtp.isPlayableFilesFound());
    }

    /**
     * @brief Method to test  isResumePlaybackFailed.
     */
    @Test
    public void test_isResumePlaybackFailed() {
        portDeviceDetailsOfMtp.setResumePlaybackFailed(true);
        Assert.assertTrue(portDeviceDetailsOfMtp.isResumePlaybackFailed());
    }

}
