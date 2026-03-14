/**
 * @file      RadioDiagnosticsInfoTest.java
 * @brief     This class contains the Junit test case for RadioDiagnosticsInfo.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Adhithya
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CapabilityInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit Test class for RadioDiagnosticsInfo.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        LogUtility.class,
        RadioDiagnosticsInfo.class
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioDiagnosticsInfoTest {

    /**
     * Member variable for keeping the instance of RadioDiagnosticsInfo.
     */
    @Mock
    RadioDiagnosticsInfo mRadioDiagnosticsInfo;

    /**
     * Member variable for keeping the instance of CapabilityInfo.
     */
    @Mock
    CapabilityInfo mCapabilityInfo;

    /**
     * @brief Method which initialize mocks.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(RadioDiagnosticsInfo.class);
        mRadioDiagnosticsInfo = new RadioDiagnosticsInfo();
    }

    /**
     * @brief Method to test getModeTypeId.
     */
    @Test
    public void test_getModeTypeId() {
        mRadioDiagnosticsInfo.getModeTypeId();
    }

    /**
     * @brief Method to test setModeTypeId.
     */
    @Test
    public void test_setModeTypeId() {
        mRadioDiagnosticsInfo.setModeTypeId("");
    }

    /**
     * @brief Method to test getModHwRev.
     */
    @Test
    public void test_getModHwRev() {
        mRadioDiagnosticsInfo.getModHwRev();
    }

    /**
     * @brief Method to test setModHwRev.
     */
    @Test
    public void test_setModHwRev() {
        mRadioDiagnosticsInfo.setModHwRev("");
    }

    /**
     * @brief Method to test getModSwRev.
     */
    @Test
    public void test_getModSwRev() {
        mRadioDiagnosticsInfo.getModSwRev();
    }

    /**
     * @brief Method to test setModSwRev.
     */
    @Test
    public void test_setModSwRev() {
        mRadioDiagnosticsInfo.setModSwRev("");
    }

    /**
     * @brief Method to test getSxiRev.
     */
    @Test
    public void test_getSxiRev() {
        mRadioDiagnosticsInfo.getSxiRev();
    }

    /**
     * @brief Method to test setSxiRev.
     */
    @Test
    public void test_setSxiRev() {
        mRadioDiagnosticsInfo.setSxiRev("");
    }

    /**
     * @brief Method to test getBbRev.
     */
    @Test
    public void test_getBbRev() {
        mRadioDiagnosticsInfo.getBbRev();
    }

    /**
     * @brief Method to test setBbRev.
     */
    @Test
    public void test_setBbRev() {
        mRadioDiagnosticsInfo.setBbRev("");
    }

    /**
     * @brief Method to test getHdecRev.
     */
    @Test
    public void test_getHdecRev() {
        mRadioDiagnosticsInfo.getHdecRev();
    }

    /**
     * @brief Method to test setHdecRev.
     */
    @Test
    public void test_setHdecRev() {
        mRadioDiagnosticsInfo.setHdecRev("");
    }

    /**
     * @brief Method to test getRfRev.
     */
    @Test
    public void test_getRfRev() {
        mRadioDiagnosticsInfo.getRfRev();
    }

    /**
     * @brief Method to test setRfRev.
     */
    @Test
    public void test_setRfRev() {
        mRadioDiagnosticsInfo.setRfRev("");
    }

    /**
     * @brief Method to test getCapabilityInfo.
     */
    @Test
    public void test_getCapabilityInfo() {
        mRadioDiagnosticsInfo.getCapabilityInfo();
    }

    /**
     * @brief Method to test setCapabilityInfo.
     */
    @Test
    public void test_setCapabilityInfo() {
        mRadioDiagnosticsInfo.setCapabilityInfo(mCapabilityInfo);
    }
}
