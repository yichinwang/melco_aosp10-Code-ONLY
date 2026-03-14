/**
 * @file       AbstractCommandTest.java
 * @brief      Test class for AbstractCommand.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief Junit test class for the AbstractCommand.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class, Util.class})
public class AbstractCommandTest {


    AbstractCommand abstractCommand;

    @Mock
    Util util;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        abstractCommand = new AbstractCommand();
    }

    /**
     * @brief Method to check setCmd.
     */
    @Test
    public void test_setCmd() throws Exception {
        abstractCommand.setCmd(0);
    }

    /**
     * @brief Method to check getCmd.
     */
    @Test
    public void test_getCmd() throws Exception {
        abstractCommand.getCmd();
    }

    /**
     * @brief Method to check setSubCmd.
     */
    @Test
    public void test_setSubCmd() throws Exception {
        abstractCommand.setSubCmd(0);
    }

    /**
     * @brief Method to check getSubCmd.
     */
    @Test
    public void test_getSubCmd() throws Exception {
        abstractCommand.getSubCmd();
    }

    /**
     * @brief Method to check getData.
     */
    @Test
    public void test_getData() throws Exception {
        abstractCommand.getData();
    }

    /**
     * @brief Method to check setData.
     */
    @Test
    public void test_setData() throws Exception {
        byte[] data = new byte[]{0};
        abstractCommand.setData(data);
    }

    /**
     * @brief Method to check describeContents.
     */
    @Test
    public void test_describeContents() throws Exception {
        int result = abstractCommand.describeContents();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to check equals.
     */
    @Test
    public void test_equals() throws Exception {
        boolean result = abstractCommand.equals("obj");
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to check equals.
     */
    @Test
    public void test_equals_else() throws Exception {
        boolean result = abstractCommand.equals(abstractCommand);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check equals.
     */
    @Test
    public void test_equals_nullObject() throws Exception {
        boolean result = abstractCommand.equals(null);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Method to check equals.
     */
    @Test
    public void test_equals_elseIf() throws Exception {
        boolean result = abstractCommand.equals(new AbstractCommand());
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to check hashCode.
     */
    @Test
    public void test_hashCode() throws Exception {
        abstractCommand.hashCode();
    }

    @Test
    public void test_fillInfoCode() throws Exception {
        byte val = 2;
       Assert.assertArrayEquals(new byte[]{2},abstractCommand.fillInfoCode(val));
    }


    @Test
    public void test_isEmptyData() throws Exception {
        Assert.assertFalse(abstractCommand.isEmptyData("val"));
    }


    @Test
    public void test_isEmptyData_else() throws Exception {
        Assert.assertTrue(abstractCommand.isEmptyData(null));
    }


    @Test
    public void test_getFrameTime() throws Exception {
        abstractCommand.mFrameCount = 2;
        when(util.getFrameTiming(abstractCommand.mFrameCount)).thenReturn(2);
        Assert.assertEquals(2,abstractCommand.getFrameTime());
    }
}