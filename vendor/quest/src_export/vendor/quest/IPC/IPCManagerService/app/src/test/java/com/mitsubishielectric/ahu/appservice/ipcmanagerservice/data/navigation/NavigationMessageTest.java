/**
 * @file       NavigationMessageTest.java
 * @brief      Test class for NavigationMessage.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the NavigationMessage.
 */
@RunWith(PowerMockRunner.class)
public class NavigationMessageTest {

    /**
     * @brief Method to check setRequestType.
     */
    @Test
    public void test_getNavigationInstance_parameter() {
        NavigationMessage mNavigationMessage =
                new NavigationMessage("N");
        mNavigationMessage.setRequestType(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        Assert.assertNotNull(mNavigationMessage);
    }

    /**
     * @brief Method to check setRequestType.
     */
    @Test
    public void test_getDirection_parameter() {
        NavigationMessage mNavigationMessage =
                new NavigationMessage("N");
        mNavigationMessage.setRequestType(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        Assert.assertEquals("N",mNavigationMessage.getmDirection());
    }

    /**
     * @brief Method check setRequestType.
     */
    @Test
    public void test_getSourceType_parameter() {
        NavigationMessage mNavigationMessage =
                new NavigationMessage("N");
        mNavigationMessage.setRequestType(IpcServiceManagerConstants.MessageDataType.NAVIGATION);
        Assert.assertEquals(IpcServiceManagerConstants.MessageDataType.NAVIGATION,
                mNavigationMessage.getRequestType());
    }
}