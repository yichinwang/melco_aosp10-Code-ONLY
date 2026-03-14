/**
 * @file       MessageProcessorTest.java
 * @brief      Test class for MessageProcessor.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief junit test class for the VCpuCommands.
 */
@RunWith(PowerMockRunner.class)
public class VCpuCommandsTest {

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_checkObjectCreation() {
        VCpuCommands constants =VCpuCommands.getInstance();
        Assert.assertNotNull(constants);
    }

}
