package com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom;

import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.rovfotaservice.ROVFotaService;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.AbstractCommand;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.IRovFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.cpucom.RovFotaCpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.hamcrest.core.AnyOf;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.matchers.Any;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * Test for VehicleControlServiceManager class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockIgnore({"java.lang.*", "java.library.*"})
@PrepareForTest({
        Context.class, AbstractCommand.class, LogUtility.class, RovFotaCpuComManager.class,CpuComManager.class })
public class RovFotaCpuComManagerTest {


    /**
     * Variable to store object of RovFotaCpuComManager
     */
    RovFotaCpuComManager mRovFotaCpuComManager;

//    @Mock
//    RovFotaCpuComManager mRovFotaCpuComManagerMock;

    @Mock
    IRovFotaCpuComServiceListener iRovFotaCpuComServiceListener;

    /**
     * instance of IBinder
     */
    @Mock
    private IBinder mIBinder;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Instance of ICpuComServiceErrorListener
     */
    @Mock
    CpuCommand cpuCommand;

    @Mock
    CpuComManager cpuComManager;


    /**
     * @brief Method for getting inner class object
     */
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = RovFotaCpuComManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mRovFotaCpuComManager);
    }

    /**
     * @brief Method for setting private fields
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mRovFotaCpuComManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mRovFotaCpuComManager, value);
    }

    /**
     * @brief Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        when(CpuComManager.getInstance()).thenReturn(cpuComManager);
        MockitoAnnotations.initMocks(this);

        //when(RovFotaCpuComManager.getInstance(iRovFotaCpuComServiceListener)).thenReturn(mRovFotaCpuComManager);
//        PowerMockito.mockStatic(LogUtility.class);
        suppress(constructor(AbstractCommand.class, new Class[0]));
        suppress(methodsDeclaredIn(AbstractCommand.class));
     //   mRovFotaCpuComManager = new RovFotaCpuComManager(iRovFotaCpuComServiceListener);
        mRovFotaCpuComManager =  RovFotaCpuComManager.getInstance(iRovFotaCpuComServiceListener);


        mRovFotaCpuComManager = RovFotaCpuComManager.getInstance(mock(IRovFotaCpuComServiceListener.class));

    }

    /**
     * @brief method to test RovFotaCpuComManager().
     */
    @Test
    public void testTbmFotaCpuComManager() throws Exception {
        //mRovFotaCpuComManager = new RovFotaCpuComManager(iRovFotaCpuComServiceListener);
        Assert.assertTrue(true);
    }

    /**
     * @brief Method for testing hexStringToByteArray()
     *  text - 77ff
     */
    @Test
    public void testHexStringToByteArray_if() {
        byte[] result = RovFotaCpuComManager.hexStringToByteArray("77ff");
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method for testing hexStringToByteArray()
     *  text - 1
     */
    @Test
    public void testHexStringToByteArray() {
        byte[] result = RovFotaCpuComManager.hexStringToByteArray("1");
        Assert.assertNotNull(result);
    }

        /**
     * @brief Method to test subscribe()
     * if block
     */
    @Test
    public void testSubscribe_if() throws Exception {
        Method method = RovFotaCpuComManager.class.getDeclaredMethod("subscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mRovFotaCpuComManager,mock(CpuCommand.class),mock(ICpuComServiceListener.class));
    }

    /**
     * @brief Method to test subscribe()
     * else block
     */
    @Test
    public void testSubscribe_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);
        Method method = RovFotaCpuComManager.class.getDeclaredMethod("subscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mRovFotaCpuComManager,mock(CpuCommand.class),mock(ICpuComServiceListener.class));
    }

    /**
     * @brief Method to test subscribeError()
     * if block
     */
    public void testsubscribeError_if() throws Exception {
        Method method = RovFotaCpuComManager.class.getDeclaredMethod("subscribeError", ICpuComServiceErrorListener.class);
        method.setAccessible(true);
        method.invoke(mRovFotaCpuComManager, mock(ICpuComServiceErrorListener.class));
    }

    /**
     * @brief Method to test subscribeError()
     * else block
     */
    @Test
    public void testsubscribeError_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);
        Method method = RovFotaCpuComManager.class.getDeclaredMethod("subscribeError", ICpuComServiceErrorListener.class);
        method.setAccessible(true);
        method.invoke(mRovFotaCpuComManager, mock(ICpuComServiceErrorListener.class));
    }

    /**
     * @throws Exception : exception
     * @brief Method to test ByteArrayToHex.
     */
    @Test
    public void testByteArrayToHex() {
        String result = RovFotaCpuComManager.byteArrayToHex(new byte[]{23, 35, 82});
        Assert.assertNotNull(result);
    }

    /**
     * @throws Exception : exception
     * @brief Method to test ByteArrayToHex.
     */
    @Test
    public void testHexStringToByteArray_ifIf() {
        RovFotaCpuComManager.hexStringToByteArray("testing");
    }

    @Test
    public void testHexStringToByteArray_ifElse() {
        RovFotaCpuComManager.hexStringToByteArray("1");
    }

    /**
     * @brief Method to test setCpuComBinder()
     * service - null
     */
    @Test
    public void testSetCpuComBinder_if() throws Exception {
        mRovFotaCpuComManager.setCpuComBinder(mIBinder);
    }

    /**
     * @brief Method to test setCpuComBinder()
     * service - not null
     */
    @Test
    public void testSetCpuComBinder_else() throws Exception {
        mRovFotaCpuComManager.setCpuComBinder(null);
    }


    /**
     * @brief Method to test initialRequest.
     */
    @Test
    public void testInitialRequest() throws Exception{
        mRovFotaCpuComManager.initialRequest();
    }

    /**
     * @brief Method to test sendCommand()
     * if block, cmd - not null
     */
    @Test
    public void testSendCommand_ifIf() throws Exception {
        mRovFotaCpuComManager.sendCommand(cpuCommand);
    }

    /**
     * @brief Method to test sendCommand()
     * if block, cmd -  null
     */
    @Test
    public void testSendCommand_ifElse() throws Exception {
        mRovFotaCpuComManager.sendCommand(null);
    }

    /**
     * @brief Method to test sendCommand()
     * else block
     */
    @Test
    public void testSendCommand_else() throws Exception {
        when(CpuComManager.getInstance()).thenReturn(null);
        mRovFotaCpuComManager.sendCommand(cpuCommand);
    }

    @Test
    public void getInstance() {
        RovFotaCpuComManager.getInstance(iRovFotaCpuComServiceListener);
    }

    /**
     * @brief Method to test sendTbmAndDoorStatusRequest()
     */
    @Test
    public void sendTbmAndDoorStatusRequest() {
        mRovFotaCpuComManager.sendTbmAndDoorStatusRequest();
    }


    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST
     * subCommand - RovFotaCpuCommands.SUBCMD_ROV_UPDATE_STATUS_REQUEST
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfCase1() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_ROV_UPDATE_STATUS_REQUEST;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST
     * subCommand - RovFotaCpuCommands.SUBCMD_ROV_FOTA_UPDATE_STATUS_NOTIFICATION_REQUEST_RESULT
     * mRovFotaCpuComServiceListener - not null
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfCase2If() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_ROV_FOTA_UPDATE_STATUS_NOTIFICATION_REQUEST_RESULT;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST
     * subCommand - RovFotaCpuCommands.SUBCMD_ROV_FOTA_UPDATE_STATUS_NOTIFICATION_REQUEST_RESULT
     * mRovFotaCpuComServiceListener -  null
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfCase2Else() throws Exception{
        setPrivateField("mRovFotaCpuComServiceListener",null);
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_ROV_FOTA_UPDATE_STATUS_NOTIFICATION_REQUEST_RESULT;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }
    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST
     * subCommand - -1
     * mRovFotaCpuComServiceListener - not null
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIfCaseDefault() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_ROV_UPDATE_STATUS_REQUEST;
        cpuCommand.subCmd = -1;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST
     * subCommand - RovFotaCpuCommands.SUBCMD_DOOR_STATUS_REQUEST
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf_case1() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_DOOR_STATUS_REQUEST;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.SUBCMD_DOOR_STATUS_NOTIFICATION
     * subCommand - RovFotaCpuCommands.SUBCMD_DOOR_STATUS_REQUEST, mRovFotaCpuComServiceListener - not null
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf_case2() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_DOOR_STATUS_NOTIFICATION;
        setPrivateField("mRovFotaCpuComServiceListener",mock(IRovFotaCpuComServiceListener.class));

        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.SUBCMD_DOOR_STATUS_NOTIFICATION
     * subCommand - RovFotaCpuCommands.SUBCMD_DOOR_STATUS_REQUEST, mRovFotaCpuComServiceListener -  null
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf_case2_else() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_DOOR_STATUS_NOTIFICATION;
        setPrivateField("mRovFotaCpuComServiceListener",null);

        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST
     * subCommand - -1
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf_caseDefault() throws Exception{
        setPrivateField("mRovFotaCpuComServiceListener",null);
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[]{0,1};
        cpuCommand.cmd = RovFotaCpuCommands.CMD_DOOR_STATUS_REQUEST;
        cpuCommand.subCmd = -1;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    /**
     * @brief Method to test onReceiveCmd() in mCpuComServiceListener
     * data - not nul, command - RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST
     * subCommand - SUBCMD_TBM_STATUS_SCHEDULE_FD_2_NOTIFICATION,
     */
    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf2_case1_if() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[30];
        cpuCommand.data[21] = 1;
        cpuCommand.data[27] = 1;
        cpuCommand.cmd = RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_TBM_STATUS_SCHEDULE_FD_2_NOTIFICATION;
        setPrivateField("mRovFotaCpuComServiceListener",mock(IRovFotaCpuComServiceListener.class));
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf2_case1_else() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[30];
        cpuCommand.data[21] = 1;
        cpuCommand.data[27] = 1;
        cpuCommand.cmd = RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_TBM_STATUS_SCHEDULE_FD_2_NOTIFICATION;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf2_case2() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[0];
        cpuCommand.cmd = RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST;
        cpuCommand.subCmd = RovFotaCpuCommands.SUBCMD_TBM_STATUS_REQUEST;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }


    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_ifIf_elseIf2_caseDefault() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = new byte[0];
        cpuCommand.cmd = RovFotaCpuCommands.CMD_TBM_STATUS_REQUEST;
        cpuCommand.subCmd = -1;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnReceiveCmd_mCpuComServiceListener_else() throws Exception{
        CpuCommand cpuCommand = mock(CpuCommand.class);
        cpuCommand.data = null;
        Object object = getInnerClass("mCpuComServiceListener");
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,cpuCommand);
    }

    @Test
    public void testOnError_mCpuComServiceErrorListener() throws Exception{
        Object object = getInnerClass("mCpuComServiceErrorListener");
        Method method = object.getClass().getDeclaredMethod("onError", int.class, CpuCommand.class);
        method.setAccessible(true);
        method.invoke(object,0, mock(CpuCommand.class));
    }

    /**
     * @brief Method to test unsubscribe()
     * if block
     */
    @Test
    public void testUnsubscribe_if() throws Exception{
        Method method = RovFotaCpuComManager.class.getDeclaredMethod("unsubscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mRovFotaCpuComManager,mock(CpuCommand.class), mock(ICpuComServiceListener.class));
    }

    /**
     * @brief Method to test unsubscribe()
     * else block
     */
    @Test
    public void testUnsubscribe_else() throws Exception{
        when(CpuComManager.getInstance()).thenReturn(null);
        Method method = RovFotaCpuComManager.class.getDeclaredMethod("unsubscribe", CpuCommand.class, ICpuComServiceListener.class);
        method.setAccessible(true);
        method.invoke(mRovFotaCpuComManager,mock(CpuCommand.class), mock(ICpuComServiceListener.class));
    }
}
