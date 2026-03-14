package com.mitsubishielectric.ahu.appservice.systemsettingservice.data.common;

import com.mitsubishielectric.ahu.appservice.systemsettingservice.data.systemsetting.timeandatecommand.TimeAndDateForPNet;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.HashMap;

import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief  This file contains the Junit test cases for TimeAndDate class.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({PropertyConstantPNet.class})

public class PropertyConstantPNetTest {

    /**
     * Member variable holds propertyCfgMap.
     */
    HashMap<Integer, Integer> mCfgMapConstant;

    /**
     * Member variable holds propertyCmdMapConstantPNet.
     */
    HashMap<Integer, Integer> mCmdMapConstantPNet;


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        mCfgMapConstant = new PropertyConstantPNet()
                .propertyCfgMapConstant();
    }

    /**
     * @brief Method to test propertyCfgMapConstant method.
     */
    @Test
    public void testPropertyCfgMapConstant() {
        mCfgMapConstant = new PropertyConstantPNet()
                .propertyCfgMapConstant();
        Assert.assertNotNull(mCfgMapConstant);
    }

    /**
     * @brief Method to test propertyCfgMapConstant method.
     */
    @Test
    public void testPropertyCmdMapConstantPNet() {
        mCmdMapConstantPNet = new PropertyConstantPNet()
                .propertyCmdMapConstantPNet();
        Assert.assertNotNull(mCmdMapConstantPNet);
    }
}
