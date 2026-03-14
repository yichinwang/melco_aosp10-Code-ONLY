/**
 * @file       TelematicInfoMessageTest.java
 * @brief      Test class for TelematicInfoMessage.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicmessage;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;

import org.junit.Assert;
import org.junit.Test;

/**
 * @biref Junit test class for the TelematicInfoMessage.
 */
public class TelematicInfoMessageTest {

    /**
     * @brief Method to check setRequestType.
     */
    @Test
    public void test_instance() throws Exception {
        TelematicInfoMessage result =
                new TelematicInfoMessage(0, "firstMessage",
                        "secondMessage", "thirdMessage");
        result.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to check getPhonePopupSetting.
     */
    @Test
    public void test_getInfoCode() throws Exception {
        TelematicInfoMessage result =
                new TelematicInfoMessage(0, "firstMessage",
                        "secondMessage", "thirdMessage");
        result.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        Assert.assertEquals(0, result.getInfoCode());
    }

    /**
     * @brief Method to check getFirstMessage.
     */
    @Test
    public void test_getFirstMessage() {
        TelematicInfoMessage result =
                new TelematicInfoMessage(0, "firstMessage",
                        "secondMessage", "thirdMessage");
        result.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        Assert.assertEquals("firstMessage", result.getFirstMessage());
    }

    /**
     * @brief Method to check getSecondMessage.
     */
    @Test
    public void test_getSecondMessage() {
        TelematicInfoMessage result =
                new TelematicInfoMessage(0, "firstMessage",
                        "secondMessage", "thirdMessage");
        result.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        Assert.assertEquals("secondMessage", result.getSecondMessage());
    }

    /**
     * @brief Method to check getThirdMessage.
     */
    @Test
    public void test_getThiredMessage() {
        TelematicInfoMessage result =
                new TelematicInfoMessage(0, "firstMessage",
                        "secondMessage", "thirdMessage");
        result.setRequestType(IpcServiceManagerConstants.MessageDataType.TELEMATIC_PHONE);
        Assert.assertEquals("thirdMessage", result.getThirdMessage());
    }

}
