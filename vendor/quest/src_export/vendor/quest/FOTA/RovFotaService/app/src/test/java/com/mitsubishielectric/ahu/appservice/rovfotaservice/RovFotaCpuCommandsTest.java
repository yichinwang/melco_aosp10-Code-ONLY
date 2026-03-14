package com.mitsubishielectric.ahu.appservice.rovfotaservice;


import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuCommands;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief test case for RovFotaCpuCommands.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RovFotaCpuCommands.class, LogUtility.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class RovFotaCpuCommandsTest {

    /**
     * instance of RovFotaCpuCommands
     */
    private RovFotaCpuCommands mRovFotaCpuCommands;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
    }

   /**
    * @brief method to test RovFotaCpuCommands().
    */
    @Test
    public void testTbmFotaCpuCommands() throws Exception {
    }

}
