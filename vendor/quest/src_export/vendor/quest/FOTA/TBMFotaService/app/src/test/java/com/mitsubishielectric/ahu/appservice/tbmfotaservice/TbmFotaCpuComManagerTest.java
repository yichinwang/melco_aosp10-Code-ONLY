package com.mitsubishielectric.ahu.appservice.tbmfotaservice;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuCommands;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.model.TestClass;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test for VehicleControlServiceManager class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({CpuComManager.class, CpuCommand.class,ITbmFotaCpuComServiceListener.class, ICpuComServiceListener.class,Context.class, AbstractCommand.class, LogUtility.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TbmFotaCpuComManagerTest {


    /**
     * Variable to store object of TbmFotaCpuComManager
     */
    @Mock
    TbmFotaCpuComManager mTbmFotaCpuComManager;

    @Mock
    ITbmFotaCpuComServiceListener iTbmFotaCpuComServiceListener;

    /**
     * instance of IBinder
     */
    @Mock
     IBinder mIBinder;

    @Mock
    LogUtility mLogUtility;

    ITbmFotaCpuComServiceListener mTbmFotaCpuComServiceListener;

    Field tbmFotaCpuComServiceListener_privateVariable;

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = TbmFotaCpuComManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mTbmFotaCpuComManager);
    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(CpuCommand.class);
        PowerMockito.mockStatic(ICpuComServiceListener.class);
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_SRV_FUNCTION_ID)).thenReturn(mLogUtility);
        mTbmFotaCpuComManager = TbmFotaCpuComManager.getInstance(mock(ITbmFotaCpuComServiceListener.class));
    }

    /**
     * @brief Method to test GetInstance.
     * @throws Exception : exception
     */
    @Test
    public void testGetInstance() throws Exception {
        TbmFotaCpuComManager result = mTbmFotaCpuComManager.getInstance(iTbmFotaCpuComServiceListener);
        Assert.assertNotNull(result);
    }


    /**
     * @brief Method to test ByteArrayToHex.
     * @throws Exception : exception
     */
    @Test
    public void testByteArrayToHex() throws Exception {
        mTbmFotaCpuComManager.byteArrayToHex(new byte[]{23,35,82});
    }

    @Test
    public void testInitialRequest() throws Exception {
        mTbmFotaCpuComManager.initialRequest();
    }

    @Test
    public void testSubscribe_if() throws Exception{
        when(CpuComManager.getInstance()).thenReturn(mock(CpuComManager.class));
        Method method = TbmFotaCpuComManager.class.getDeclaredMethod("subscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaCpuComManager,mock(CpuCommand.class),mock(ICpuComServiceListener.class));
    }

    @Test
    public void testSubscribe_else() throws Exception{
        Method method = TbmFotaCpuComManager.class.getDeclaredMethod("subscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaCpuComManager,mock(CpuCommand.class),mock(ICpuComServiceListener.class));
    }

    @Test
    public void testSubscribeError_if() throws Exception{
        when(CpuComManager.getInstance()).thenReturn(mock(CpuComManager.class));
        ICpuComServiceErrorListener iCpuComServiceErrorListener = mock(ICpuComServiceErrorListener.class);
        Method method = TbmFotaCpuComManager.class.getDeclaredMethod("subscribeError", ICpuComServiceErrorListener.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaCpuComManager,iCpuComServiceErrorListener);
    }

    @Test
    public void testSubscribeError_else() throws Exception{
        ICpuComServiceErrorListener iCpuComServiceErrorListener = mock(ICpuComServiceErrorListener.class);
        Method method = TbmFotaCpuComManager.class.getDeclaredMethod("subscribeError", ICpuComServiceErrorListener.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaCpuComManager,iCpuComServiceErrorListener);
    }


    @Test
    public void testSendCommand_if() throws Exception{
        when(CpuComManager.getInstance()).thenReturn(mock(CpuComManager.class));
        CpuCommand cpuCommand = mock(CpuCommand.class);
        mTbmFotaCpuComManager.sendCommand(cpuCommand);
    }

    @Test
    public void testSendCommand_if_if() throws Exception{
        when(CpuComManager.getInstance()).thenReturn(mock(CpuComManager.class));
        mTbmFotaCpuComManager.sendCommand(null);
    }
    @Test
    public void testSendCommand_else() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        mTbmFotaCpuComManager.sendCommand(cpuCommand);
    }

    @Test
    public void testSetCpuComBinder_if() throws Exception{
        mTbmFotaCpuComManager.setCpuComBinder(mock(IBinder.class));
    }

    @Test
    public void testSetCpuComBinder_else() throws Exception{
        mTbmFotaCpuComManager.setCpuComBinder(null);
    }

    @Test
    public void testUnsubscribe_if() throws Exception{
        when(CpuComManager.getInstance()).thenReturn(mock(CpuComManager.class));
        Method method = TbmFotaCpuComManager.class.getDeclaredMethod("unsubscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaCpuComManager,mock(CpuCommand.class),mock(ICpuComServiceListener.class));
    }

    @Test
    public void testUnsubscribe_else() throws Exception{
        Method method = TbmFotaCpuComManager.class.getDeclaredMethod("unsubscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaCpuComManager,mock(CpuCommand.class),mock(ICpuComServiceListener.class));
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfCase1() throws Exception{
        Object object = getInnerClass("mCpuComServiceListener");
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0};
        cpuCommand.cmd = TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = TbmFotaCpuCommands.SUBCMD_TBM_UPDATE_STATUS_REQUEST;
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfCase2_if() throws Exception{
        Object object = getInnerClass("mCpuComServiceListener");
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0};
        cpuCommand.cmd = TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = TbmFotaCpuCommands.SUBCMD_TBM_FOTA_UPDATE_STATUS_REQUEST_RESULT;
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfCase2_else() throws Exception{
        Object object = getInnerClass("mCpuComServiceListener");
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0};
        cpuCommand.cmd = TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = TbmFotaCpuCommands.SUBCMD_TBM_FOTA_UPDATE_STATUS_REQUEST_RESULT;
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        Field field = TbmFotaCpuComManager.class.getDeclaredField("mTbmFotaCpuComServiceListener");
        field.setAccessible(true);
        field.set(mTbmFotaCpuComManager,null);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfDefault() throws Exception{
        Object object = getInnerClass("mCpuComServiceListener");
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0};
        cpuCommand.cmd = TbmFotaCpuCommands.CMD_TBM_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = TbmFotaCpuCommands.SUBCMD_TBM_FOTA_ACTION_UPDATE_NOTIFICATION;
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        Field field = TbmFotaCpuComManager.class.getDeclaredField("mTbmFotaCpuComServiceListener");
        field.setAccessible(true);
        field.set(mTbmFotaCpuComManager,null);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifElse() throws Exception{
        Object object = getInnerClass("mCpuComServiceListener");
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0};
        cpuCommand.cmd = 0;
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_else() throws Exception{
        Object object = getInnerClass("mCpuComServiceListener");
        CpuCommand cpuCommand = mock(CpuCommand.class);
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }


    @Test
    public void testOnError_mCpuComServiceErrorListener() throws Exception{
        Object object = getInnerClass("mCpuComServiceErrorListener");
        Method method = object.getClass().getDeclaredMethod("onError", int.class,CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,0,mock(CpuCommand.class));
    }

}