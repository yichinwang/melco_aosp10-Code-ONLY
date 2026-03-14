/**
 * @file      AntiTheftManualRequestTest
 * @brief     test case for AntiTheftManualRequest.class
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

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;


@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
/**
 *  @brief Test class for AntiTheftManualRequest.class
 */
public class AntiTheftManualRequestTest {

    /**
     * Variable to store object of AntiTheftManualRequest
     */
    AntiTheftManualRequest antiTheftManualRequest;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(AbstractCommand.class,new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
        antiTheftManualRequest = new AntiTheftManualRequest(new int[]{0}, 0);
    }

    /**
     * @brief Method to test fillData
     */
    @Test
    public void testFilltData() throws Exception {
        Method privateMethod = antiTheftManualRequest.getClass().
                getDeclaredMethod("fillData",int.class,int.class);
        privateMethod.setAccessible(true);
        int [] info=new int[5];
        for (int i = 1; i <= 3; i++) {
            privateMethod.invoke(antiTheftManualRequest,info,i);
        }

        for (int i = 1; i <= 3; i++) {
            privateMethod.invoke(antiTheftManualRequest,null,i);
        }
    }
}