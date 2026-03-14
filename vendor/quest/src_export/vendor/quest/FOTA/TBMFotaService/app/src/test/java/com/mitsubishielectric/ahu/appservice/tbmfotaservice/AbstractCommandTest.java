package com.mitsubishielectric.ahu.appservice.tbmfotaservice;


import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class})
public class AbstractCommandTest {

    @Mock
    AbstractCommand abstractCommand;


    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = abstractCommand.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(abstractCommand);
    }

    @Before
    public void setup() throws Exception{
        MockitoAnnotations.initMocks(this);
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

    @Test
    public void test_setSubCmd() throws Exception{
        abstractCommand.setSubCmd(0);
    }

    @Test
    public void test_getSubCmd() throws Exception{
        abstractCommand.getSubCmd();
    }

    @Test
    public void test_setData() throws Exception{
        abstractCommand.setData(new byte[]{0});
    }


    @Test
    public void test_describeContents() throws Exception{
        int result = abstractCommand.describeContents();
        Assert.assertEquals(0, result);
    }

    @Test
    public void test_equals_if() throws Exception{
        boolean result = abstractCommand.equals(new  Object());
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_equals_else() throws Exception{
        boolean result = abstractCommand.equals(null);
        Assert.assertEquals(false, result);
    }

    @Test
    public void test_hashCode() throws Exception{
        int result = abstractCommand.hashCode();
        Assert.assertEquals(0,result);
    }
}
