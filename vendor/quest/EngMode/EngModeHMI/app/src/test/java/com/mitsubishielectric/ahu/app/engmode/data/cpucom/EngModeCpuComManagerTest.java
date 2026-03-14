/**
 * @file EngModeCpuComManager.java
 * @brief Test class for EngModeCpuComManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.data.cpucom;

import static org.junit.Assert.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.os.IBinder;

import com.mitsubishielectric.ahu.app.engmode.data.EngModeServiceManager;
import com.mitsubishielectric.ahu.app.engmode.data.ddcontrols.DdControlManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DDControlDiagnosticManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.List;

@RunWith(PowerMockRunner.class)
@PrepareForTest({EngModeCpuComManager.class,CpuComManager.class})
public class EngModeCpuComManagerTest {

    /**
     * Variable to store instance of EngModeCpuComManager .
     */
    @InjectMocks
    EngModeCpuComManager mEngModeCpuComManager;

    /**
     * Variable to store instance of CpuComManager .
     */
    @Mock
    CpuComManager mCpuComManager;

    /**
     * Variable to store instance of EngModeServiceManager .
     */
    EngModeServiceManager mEngModeServiceManager;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManager);
        mEngModeCpuComManager= EngModeCpuComManager.getInstance();
    }

    /**
     * Method to test sendCommand method
     */
    @Test
    public void test_sendCommand(){
        CpuCommand cmd = mock(CpuCommand.class);
        mEngModeCpuComManager.sendCommand(cmd);
    }

    /**
     * Method to test byteArrayToHex method
     */
    @Test
    public void test_byteArrayToHex(){
        byte[] value = {1,2,3,4,5,6,7};
        mEngModeCpuComManager.byteArrayToHex(value);
    }

    /**
     * Method to test subscribe method
     */
    @Test
    public void test_subscribe(){
        CpuCommand cmd = mock(CpuCommand.class);
        ICpuComServiceListener callback = mock(ICpuComServiceListener.class);
        mEngModeCpuComManager.subscribe(cmd,callback);
    }

    /**
     * Method to test subscribeList method
     */
    @Test
    public void test_subscribeList(){
        List<CpuCommand> cmdList = mock(List.class);
        CpuCommand cmd = mock(CpuCommand.class);
        ICpuComServiceListener callback = mock(ICpuComServiceListener.class);
        mEngModeCpuComManager.subscribeList(cmdList,callback);
    }

    /**
     * Method to test subscribeError method
     */
    @Test
    public void test_subscribeError(){
        ICpuComServiceErrorListener callback = mock(ICpuComServiceErrorListener.class);
        mEngModeCpuComManager.subscribeError(callback);
    }

    /**
     * Method to test unsubscribe method
     */
    @Test
    public void test_unsubscribe(){
        CpuCommand cmd = mock(CpuCommand.class);
        ICpuComServiceListener callback = mock(ICpuComServiceListener.class);
        mEngModeCpuComManager.unsubscribe(cmd,callback);
    }

    /**
     * Method to test setCpuComBinder method
     */
    @Test
    public void test_setCpuComBinder(){
        IBinder iBinder =mock(IBinder.class);
        mEngModeServiceManager = EngModeServiceManager.getInstance();
        mEngModeCpuComManager.setCpuComBinder(iBinder);
    }

    /**
     * Method to test setCpuComBinder method
     */
    @Test
    public void test_setCpuComBinder_else(){
        IBinder iBinder =mock(IBinder.class);
        iBinder=null;
        mEngModeCpuComManager.setCpuComBinder(iBinder);
    }

    @Test
    public void test_notifyCpuComServiceBinderReceived() throws Exception{
        mEngModeServiceManager=EngModeServiceManager.getInstance();
        Whitebox.invokeMethod(mEngModeCpuComManager,"notifyCpuComServiceBinderReceived");
    }

}