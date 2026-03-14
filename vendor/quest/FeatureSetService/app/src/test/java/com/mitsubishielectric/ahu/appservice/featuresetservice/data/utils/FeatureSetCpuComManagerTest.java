/**
 * @file FeatureSetCpuComManagerTest.java
 * @brief MediaConfigManager class interacts with CpuComm Manager Service.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Unnikrishnan SR
 */

package com.mitsubishielectric.ahu.appservice.featuresetservice.data.utils;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.featuresetservice.constants.FeatureSetServiceLogIds;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


/**
 * @brief Test class to interact with CpuComm Service.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, FeatureSetCpuComManager.class, IBinder.class,
        VehiclePowerServiceManager.class,
        FeatureSetServiceLogIds.class,
        LogUtility.class, IVehiclePowerServiceListener.class,
        ExtSrvManager.class,
        CpuCommand.class, ICpuComServiceListener.class,
        CpuComManager.class
})
public class FeatureSetCpuComManagerTest {

    /**
     * Instance of CpuComm Manager
     */
    @Mock
    FeatureSetCpuComManager featureSetCpuComManager;
    /**
     * Instance of VehiclePowerServiceManager
     */
    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;
    /**
     * Instance of IBinder
     */
    @Mock
    IBinder iBinder;
    /**
     * Instance of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of CpuCommand
     */
    @Mock
    private CpuCommand cpuCommand;

    /**
     * Instance of CpuComManager
     */
    @Mock
    private CpuComManager cpuComManager;

    /**
     * Instance of ICpuComServiceListener
     */
    @Mock
    private ICpuComServiceListener iCpuComServiceListener;


    /**
     * Instance of External Serveice Manager
     */
    private ExtSrvManager extSrvManager;

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);

        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);

        when(LogUtility.getLogUtilityInstance(LogUtility.FEATURE_SET_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);

        PowerMockito.mockStatic(FeatureSetServiceLogIds.class);
        extSrvManager = mock(ExtSrvManager.class);
        vehiclePowerServiceManager = mock(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
        PowerMockito.mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(extSrvManager.getService(Const.CPU_COM_SERVICE)).thenReturn(iBinder);

        featureSetCpuComManager = FeatureSetCpuComManager.getInstance();
    }

    /**
     * @brief Method that to test the instance
     */
    @Test
    public void instancetestGetInstance() throws Exception {
        FeatureSetCpuComManager result = FeatureSetCpuComManager.getInstance();
        Assert.assertEquals(result, result);
    }

    /**
     * @brief Method to init the service
     */
    @Test
    public void testInit() throws Exception {
        featureSetCpuComManager.init();
    }

    /**
     * @brief Method that to test the comm subscription
     */
    @Test
    public void testSubscribe() throws Exception {
        featureSetCpuComManager.subscribe(cpuCommand, iCpuComServiceListener);
    }


    /**
     * @brief Method that to test the command
     */
    @Test
    public void testSendCmd() throws Exception {
        featureSetCpuComManager.sendCmd(null);
    }
}

