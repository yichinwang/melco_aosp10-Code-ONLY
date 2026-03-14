/**
 * @file       TelematicInfoMessageReqDataTest.java
 * @brief      Test class for TelematicInfoMessageReqData.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit test class for the TelematicInfoMessageReqData.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TelematicInfoMessageReqData.class })
public class TelematicInfoMessageReqDataTest {

    TelematicInfoMessageReqData telematicInfoMessageReqData;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * @brief Method to check TelematicInfoMessageReqData instantiation.
     */
    @Test
    public void test_instance() throws Exception {
        TelematicInfoMessageReqData result
                = PowerMockito.mock(TelematicInfoMessageReqData.class, Mockito.CALLS_REAL_METHODS);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check getTotalFrameNumber.
     */
    @Test
    public void test_getTotalFrameNumber() throws Exception {
        TelematicInfoMessageReqData result
                = PowerMockito.mock(TelematicInfoMessageReqData.class, Mockito.CALLS_REAL_METHODS);
        result.getTotalFrameNumber();
    }

    /**
     * @brief Method to check getPhonePopupSetting.
     */
    @Test
    public void test_getgetInfoCode() throws Exception {
        TelematicInfoMessageReqData result
                = PowerMockito.mock(TelematicInfoMessageReqData.class, Mockito.CALLS_REAL_METHODS);
        result.getInfoCode();
    }

    /**
     * @brief Method to check getFrameCount.
     */
    @Test
    public void test_getCharInfoList() throws Exception {
        TelematicInfoMessageReqData result
                = PowerMockito.mock(TelematicInfoMessageReqData.class, Mockito.CALLS_REAL_METHODS);
        result.getFrameCount();
    }
    /**
     * @brief Method to check getFrameCount.
     */
    @Test
    public void test_addingExtraNullData() throws Exception {
        Whitebox.invokeMethod(telematicInfoMessageReqData,"addingExtraNullData",1);
    }
}