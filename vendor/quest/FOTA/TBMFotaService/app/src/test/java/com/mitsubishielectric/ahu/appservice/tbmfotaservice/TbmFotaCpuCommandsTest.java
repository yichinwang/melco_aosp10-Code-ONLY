package com.mitsubishielectric.ahu.appservice.tbmfotaservice;


import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuCommands;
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
 * @brief test case for TbmFotaCpuCommands.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({TbmFotaCpuCommands.class, LogUtility.class,})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TbmFotaCpuCommandsTest {

    /**
     * instance of TbmFotaCpuCommands
     */
    private TbmFotaCpuCommands mTbmFotaCpuCommands;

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
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
    }

    /**
     * @brief method to test TbmFotaCpuCommands().
     */
    @Test
    public void testTbmFotaCpuCommands() throws Exception {
    }

}
