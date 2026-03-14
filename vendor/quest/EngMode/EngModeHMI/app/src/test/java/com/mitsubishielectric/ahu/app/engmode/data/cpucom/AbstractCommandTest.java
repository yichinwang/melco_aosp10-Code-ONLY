/**
 * @file AbstractCommand.java
 * @brief Test class for AbstractCommand.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.data.cpucom;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.Parcel;

import com.mitsubishielectric.ahu.app.engmode.common.components.Util;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit test class for the AbstractCommand.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class, Parcel.class})
public class AbstractCommandTest {

    /**
     * Variable to store instance of AbstractCommand .
     */
    AbstractCommand abstractCommand;

    /**
     * Variable to store instance of parcel.
     */
    @Mock
    Parcel parcel;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(Parcel.class);
        abstractCommand = new AbstractCommand();
    }

    /**
     * Method to test AbstractCommand.
     */
    @Test
    public void test_Constructor() {
        when(parcel.readInt()).thenReturn(1).thenReturn(1);
        when(parcel.createByteArray()).thenReturn(new byte[]{1, 2, 3});
        abstractCommand = new AbstractCommand(parcel);
    }

    /**
     * Method to test AbstractCommand.
     */
    @Test
    public void test_AbstractCommand() {
        CpuCommand command = mock(CpuCommand.class);
        abstractCommand = new AbstractCommand(command);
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


}