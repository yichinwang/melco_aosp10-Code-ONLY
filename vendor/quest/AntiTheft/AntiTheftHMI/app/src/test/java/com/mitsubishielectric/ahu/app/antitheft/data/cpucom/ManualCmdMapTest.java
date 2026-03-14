/**
 * @file      ManualCmdMapTest
 * @brief     test case for ManualCmdMap.class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Soorya s s
 */
package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Method;
import java.util.HashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
/**
 * @brief Test class for ManualCmdMapTest.class
 */
public class ManualCmdMapTest {

    /**
     * Variable to store ManualCmdMap
     */
    HashMap<Integer, Byte> mManualMap = new HashMap<>();

    /**
     * Variable to store object of ManualCmdMap
     */
    ManualCmdMap manualCmdMap;
    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        manualCmdMap = new ManualCmdMap();
    }

    /**
     * @brief Method to test getMannualByte
     */
    @Test
    public void testgetMannualByte() throws Exception {

        mManualMap.put(0, (byte) 0x30);
        mManualMap.put(1, (byte) 0x31);

        Method privateMethod = manualCmdMap.getClass().
                getDeclaredMethod("getMannualByte",int.class,int.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(manualCmdMap,1);

    }

}