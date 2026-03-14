package com.mitsubishielectric.ahu.appservice.rovfotaservice;

import android.content.Context;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief test case for ROVFotaService.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({AbstractCommand.class, LogUtility.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class AbstractCommandTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    Context context;

    /**
     * Instance of WiFiData.
     */
    @InjectMocks
    private AbstractCommand mAbstractCommand;

    /**
     * @brief method to test test_getCmd().
     */
    @Test
    public void test_getCmd() {
        mAbstractCommand.getCmd();
    }

    /**
     * @brief method to test setCmd().
     */
    @Test
    public void test_setCmd() {
        mAbstractCommand.setCmd(1);
    }

    /**
     * @brief method to test setSubCmd().
     */
    @Test
    public void test_setSubCmd() {
        mAbstractCommand.setSubCmd(1);
    }

    /**
     * @brief method to test getSubCmd().
     */
    @Test
    public void test_getSubCmd() {
        mAbstractCommand.getSubCmd();
    }

    /**
     * @brief method to test setData().
     */
    @Test
    public void test_setData() {
        mAbstractCommand.setData(new byte[1]);
    }

    /**
     * @brief method to test describeContents().
     */
    @Test
    public void testDescribeContents() {
        mAbstractCommand.describeContents();
    }

    /**
     * @brief method to test hashCode().
     */
    @Test
    public void testHashCode() {
        mAbstractCommand.hashCode();
    }

    /**
     * @brief method to test hashCode().
     */
    @Test
    public void testEqual() {
        Object obj = null;
        mAbstractCommand.equals(obj);
    }
}
