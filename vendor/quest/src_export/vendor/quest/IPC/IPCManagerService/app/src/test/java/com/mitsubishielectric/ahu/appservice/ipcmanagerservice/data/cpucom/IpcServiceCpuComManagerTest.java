/**
 * @file       IpcServiceCpuComManagerTest.java
 * @brief      Test class for IpcServiceCpuComManager.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Suresh Kispotta
 */

package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.processor.MessageProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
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
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @biref Junit test class for the IpcServiceCpuComManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcServiceCpuComManager.class, CpuComManager.class, Util.class, MessageProcessor.class
        , ICpuComServiceListener.class, CpuCommand.class})
public class IpcServiceCpuComManagerTest {

    /**
     * Variable to store instance of CpuComManager.
     */
    @Mock
    CpuComManager cpuComManager;

    @Mock
    Util util;

    @Mock
    ICpuComServiceListener iCpuComServiceListener;

    @Mock
    CpuCommand cpuCommand;

    IpcServiceCpuComManager ipcServiceCpuComManager;

    @Mock
    MessageProcessor messageProcessor;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        when(util.getMessageProcessorInstance()).thenReturn(messageProcessor);
        ipcServiceCpuComManager= IpcServiceCpuComManager.getInstance();
    }

    /**
     * @brief Method to check getInstance.
     */
    @Test
    public void test_getInstance() throws Exception {
        ipcServiceCpuComManager= IpcServiceCpuComManager.getInstance();
        Assert.assertNotNull(ipcServiceCpuComManager);
    }

    /**
     * @brief Method to check byteArrayToHex.
     */
    @Test
    public void test_byteArrayToHex() throws Exception {
        byte[] bytes = new byte[]{1, 0};
        Whitebox.invokeMethod(ipcServiceCpuComManager,"byteArrayToHex", (Object) bytes);
        Whitebox.invokeMethod(ipcServiceCpuComManager,"byteArrayToHex", (Object) null);
    }

    /**
     * @brief Method to check notifyCpuComServiceBinderReceived.
     */
    @Test
    public void test_notifyBinderReceived() throws Exception {
        Whitebox.invokeMethod(ipcServiceCpuComManager,"notifyCpuComServiceBinderReceived");
    }

    @Test
    public void test_getDisplayInformation() throws Exception {
        ipcServiceCpuComManager.getDisplayInformation();
    }

    @Test
    public void test_subscribe() throws Exception {
        ipcServiceCpuComManager.subscribe(cpuCommand, iCpuComServiceListener);
    }


    @Test
    public void test_subscribe_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);
        ipcServiceCpuComManager.subscribe(cpuCommand, iCpuComServiceListener);
    }

    @Test
    public void test_setCpuComBinder() throws Exception {
        IBinder iBinder = mock(IBinder.class);
        ipcServiceCpuComManager.setCpuComBinder(iBinder);
    }

    @Test
    public void test_setCpuComBinder_else() throws Exception {
        ipcServiceCpuComManager.setCpuComBinder(null);
    }

    @Test
    public void test_subscribeList() throws Exception {
        List<CpuCommand> commandList = new ArrayList<>();
        commandList.add(cpuCommand);
        ipcServiceCpuComManager.subscribeList(commandList,iCpuComServiceListener);
    }

    @Test
    public void test_subscribeList_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);

        List<CpuCommand> commandList = new ArrayList<>();
        commandList.add(cpuCommand);
        ipcServiceCpuComManager.subscribeList(commandList,iCpuComServiceListener);
    }

    @Test
    public void test_unsubscribeList() throws Exception {
        List<CpuCommand> commandList = new ArrayList<>();
        commandList.add(cpuCommand);
        ipcServiceCpuComManager.unsubscribeList(commandList,iCpuComServiceListener);
    }

    @Test
    public void test_unsubscribeList_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);

        List<CpuCommand> commandList = new ArrayList<>();
        commandList.add(cpuCommand);
        ipcServiceCpuComManager.unsubscribeList(commandList,iCpuComServiceListener);
    }

    @Test
    public void test_subscribeError() throws Exception {
        ICpuComServiceErrorListener iCpuComServiceErrorListener = mock(ICpuComServiceErrorListener.class);
        ipcServiceCpuComManager.subscribeError(iCpuComServiceErrorListener);
    }

    @Test
    public void test_subscribeError_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);
        ICpuComServiceErrorListener iCpuComServiceErrorListener = mock(ICpuComServiceErrorListener.class);
        ipcServiceCpuComManager.subscribeError(iCpuComServiceErrorListener);
    }

    @Test
    public void test_sendCommand() throws Exception {
        when(messageProcessor.getWorkingStatus()).thenReturn(true);
        cpuCommand.cmd = VCpuCommands.CMD_TELEMATICS_REQUEST;
        cpuCommand.subCmd = VCpuCommands.SUBCMD_TELEMATIC_FD_1;
        ipcServiceCpuComManager.sendCommand(cpuCommand);
    }

    @Test
    public void test_sendCommand_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);
        ipcServiceCpuComManager.sendCommand(cpuCommand);
    }
}
