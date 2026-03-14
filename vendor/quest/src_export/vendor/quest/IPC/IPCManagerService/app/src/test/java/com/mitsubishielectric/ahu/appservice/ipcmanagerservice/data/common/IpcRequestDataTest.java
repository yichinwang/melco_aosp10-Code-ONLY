/**
 * @file       IpcRequestDataTest.java
 * @brief      Test class for IpcRequestData.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation.NavigationMessage;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief  Junit test class for Abstract class. Class object for the message queue.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest(IpcRequestData.class)
public class IpcRequestDataTest {

    /**
     * @brief Method to check setRequestType.
     */
    @Test
    public void test_setRequestType_parameterZero() throws Exception {
        IpcRequestData data = new NavigationMessage("SE");
        data.setRequestType(0);

    }

    /**
     * @brief Method to check getRequestType.
     */
    @Test
    public void test_getRequestType() throws Exception {
        IpcRequestData data = new NavigationMessage("SE");
        data.getRequestType();
    }

}

