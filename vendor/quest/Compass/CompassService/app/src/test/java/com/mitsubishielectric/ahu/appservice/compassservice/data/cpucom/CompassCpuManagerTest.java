package com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.compassservice.data.compass.CompassManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.appservice.compassservice.data.constants.CompassServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.compassserviceinterface.ICompassServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.compassservice.data.cpucom.CompassCpuCommands.CMD_COMP;
import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.whenNew;

@RunWith(PowerMockRunner.class)
@PrepareForTest({CpuComManager.class,
        CompassManager.class, CompassCpuManager.class,
        CompassCpuCmdNotification.class, CompassCpuCmdRequest.class,
        ICpuComServiceListener.class, ICpuComServiceErrorListener.class,
        VehicleCfgManager.class, VCString.class, CpuCommand.class, LogUtility.class})
public class CompassCpuManagerTest {

    /**
     * Instance of mock object of LogUtility.
     */
    @Mock
    LogUtility logUtility;

    /**
     * Instance of mock object of CompassCpuComManager.
     */
    @Mock
    CompassCpuComManager mCompassCpuComManager;

    /**
     * Instance of mock object of CompassManager.
     */
    @Mock
    CompassManager mCompassManager;

    /**
     * Instance of mock object of CompassResponseStructure.
     */
    @Mock
    CompassResponseStructure mCompassResponseStructure;

    /**
     * Instance of mock object of ICpuComServiceListener.
     */
    ICpuComServiceListener mCpuComServiceListener;

    /**
     * Instance of mock object of ICpuComServiceErrorListener.
     */
    @Mock
    ICpuComServiceErrorListener mCpuComServiceErrorListener;


    /**
     * Instance of mock object of CompassCpuManager.
     */
    CompassCpuManager compassCpuManager;

    @Mock
    CpuCommand mCpuCommand;

    Object mCpuComServiceListenerObject;

    Object mCpuComServiceErrorListenerObject;

    int value = 10;

    byte byteValue = 0x20;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        compassCpuManager = CompassCpuManager.getInstance();

        mCpuComServiceListenerObject = setField("mCpuComServiceListener");
        mCpuComServiceErrorListenerObject = setField("mCpuComServiceErrorListener");
    }

    /**
     * @brief Private Method used to initialize the data members in Util class
     */
    private Object setField(String field) throws Exception {
        Field privateField = compassCpuManager.getClass().getDeclaredField(field);
        privateField.setAccessible(true);
        return privateField.get(compassCpuManager);
    }

    /**
     * Method to test getInstance of CompassManager
     */
    @Test
    public void test_getInstance() {
        compassCpuManager = CompassCpuManager.getInstance();
        Assert.assertNotNull(compassCpuManager);
    }

    /**
     * Method to test getDegreeInDouble
     */
    @Test
    public void test_getDegreeInDouble() throws Exception {
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getDegreeInDouble", int.class);

        method.setAccessible(true);

        method.invoke(object, 0);
    }

    /**
     * Method to test getDegreeInDouble
     */
    @Test
    public void test_getDegreeInDoubles() throws Exception {
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getDegreeInDouble", int.class);

        method.setAccessible(true);

        method.invoke(object, 511);
    }

    /**
     * Method to test getDegreeInDouble else
     */
    @Test
    public void test_getDegreeInDouble_else() throws Exception {
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getDegreeInDouble", int.class);

        method.setAccessible(true);

        method.invoke(object, 512);
    }

    /**
     * Method to test getIntValue
     */
    @Test
    public void test_getIntValue() throws Exception {
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getIntValue", byte.class, byte.class);

        method.setAccessible(true);
        byte a = 00;
        byte b = 01;
        method.invoke(object, a, b);
    }

    /**
     * Method to test getStringDirection
     */
    @Test
    public void test_getStringDirection() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_N);
    }

    /**
     * Method to test getStringDirectionCMP_N_E
     */
    @Test
    public void test_getStringDirectionCMP_N_E() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_N_E);
    }

    /**
     * Method to test getStringDirectionCMP_E
     */
    @Test
    public void test_getStringDirectionCMP_E() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_E);
    }

    /**
     * Method to test getStringDirectionCMP_S_E
     */
    @Test
    public void test_getStringDirectionCMP_S_E() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_S_E);
    }

    /**
     * Method to test getStringDirection CMP_S
     */
    @Test
    public void test_getStringDirectionCMP_S() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_S);
    }

    /**
     * Method to test getStringDirectionCMP_S_W
     */
    @Test
    public void test_getStringDirectionCMP_S_W() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_S_W);
    }

    /**
     * Method to test getStringDirectionCMP_W
     */
    @Test
    public void test_getStringDirectionCMP_W() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_W);
    }

    /**
     * Method to test getStringDirectionCMP_N_W
     */
    @Test
    public void test_getStringDirectionCMP_N_W() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_N_W);
    }

    /**
     * Method to test getStringDirection_CMP_SNA
     */
    @Test
    public void test_getStringDirection_CMP_SNA() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, CompassServiceConstants.MxDirection.CMP_SNA);
    }

    /**
     * Method to test getStringDirection def
     */
    @Test
    public void test_getStringDirection_def() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("getStringDirection", int.class);
        method.setAccessible(true);
        method.invoke(object, 16);
    }

    /**
     * Method to test notifyDirectionDetails
     */
    @Test
    public void test_notifyDirectionDetails() throws Exception {
        compassCpuManager = CompassCpuManager.getInstance();

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("notifyDirectionDetails", int.class, int.class);
        method.setAccessible(true);
        method.invoke(object, 5, 5);
    }


    /**
     * Method to test onReceiveCmdCMD_IGN
     */
    @Test
    public void test_onReceiveCmdCMD_IGNs() throws Exception {
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);

        PowerMockito.mockStatic(VCString.class);
        VCString mVehicleModel = mock(VCString.class);
        Field field = compassCpuManager.getClass().getDeclaredField("mCompassCpuComManager");
        field.setAccessible(true);
        field.set(compassCpuManager, mCompassCpuComManager);
        Field field1 = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        field1.setAccessible(true);
        field1.set(compassCpuManager, mCpuComServiceListener);
        Field field2 = compassCpuManager.getClass().getDeclaredField("mCpuComServiceErrorListener");
        field2.setAccessible(true);
        field2.set(compassCpuManager, mCpuComServiceErrorListener);
        Field field3 = compassCpuManager.getClass().getDeclaredField("mCompassManager");
        field3.setAccessible(true);
        field3.set(compassCpuManager, mCompassManager);
        Field field4 = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field4.setAccessible(true);
        field4.set(mCompassManager, mVehicleModel);
        Field field5 = mCompassManager.getClass().getDeclaredField("mLogUtility");
        field5.setAccessible(true);
        field5.set(mCompassManager, logUtility);

        method.setAccessible(true);
        AbstractCommand cpucmd;
        cpucmd = new CompassCpuCmdNotification();
        cpucmd.cmd = CompassCpuCommands.CMD_COMP;
        cpucmd.subCmd = CompassCpuCommands.SUBCMD_IGN_STATUS_REQ;

        method.invoke(object, cpucmd);
    }

    /**
     * Method to test onReceiveCmd
     */
    @Test
    public void test_onReceiveCmd() throws Exception {

        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);

        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);

        PowerMockito.mockStatic(VCString.class);
        VCString mVehicleModel = mock(VCString.class);
        Field field = compassCpuManager.getClass().getDeclaredField("mCompassCpuComManager");
        field.setAccessible(true);
        field.set(compassCpuManager, mCompassCpuComManager);
        Field field1 = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        field1.setAccessible(true);
        field1.set(compassCpuManager, mCpuComServiceListener);
        Field field2 = compassCpuManager.getClass().getDeclaredField("mCpuComServiceErrorListener");
        field2.setAccessible(true);
        field2.set(compassCpuManager, mCpuComServiceErrorListener);
        Field field3 = compassCpuManager.getClass().getDeclaredField("mCompassManager");
        field3.setAccessible(true);
        field3.set(compassCpuManager, mCompassManager);
        Field field4 = mCompassManager.getClass().getDeclaredField("mVehicleModel");
        field4.setAccessible(true);
        field4.set(mCompassManager, mVehicleModel);
        Field field5 = mCompassManager.getClass().getDeclaredField("mLogUtility");
        field5.setAccessible(true);
        field5.set(mCompassManager, logUtility);

        method.setAccessible(true);
        AbstractCommand cpucmd;
        cpucmd = new CompassCpuCmdNotification();
        cpucmd.cmd = CompassCpuCommands.CMD_COMP;
        cpucmd.subCmd = CompassCpuCommands.SUBCMD_STATUS_NOTIFICATION;

        method.invoke(object, cpucmd);
    }


    /**
     * Method to test onCpuComServiceBinderReceived() method
     */
    @Test
    public void test_onCpuComServiceBinderReceived() {
        PowerMockito.suppress(MemberMatcher.constructor(CompassManager.class));
        PowerMockito.suppress(MemberMatcher.constructor(CompassCpuManager.class));
        PowerMockito.suppress(PowerMockito.constructorsDeclaredIn(CompassCpuCmdNotification.class));
        mCompassManager = CompassManager.getInstance();
        PowerMockito.mockStatic(VCString.class);
        VCString mVehicleModel = mock(VCString.class);

        compassCpuManager = CompassCpuManager.getInstance();
        List<CpuCommand> cmdList = new ArrayList<>();
        AbstractCommand cpucmd;
        cpucmd = new CompassCpuCmdNotification();
        cmdList.add(cpucmd);
        cpucmd = new IgnitionCpuCmdNotification();
        cmdList.add(cpucmd);
        mCpuComServiceListener = mock(ICpuComServiceListener.class);

        try {
            Field field = compassCpuManager.getClass().getDeclaredField("mCompassCpuComManager");
            field.setAccessible(true);
            field.set(compassCpuManager, mCompassCpuComManager);
            Field field1 = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
            field1.setAccessible(true);
            field1.set(compassCpuManager, mCpuComServiceListener);
            Field field2 = compassCpuManager.getClass().getDeclaredField("mCpuComServiceErrorListener");
            field2.setAccessible(true);
            field2.set(compassCpuManager, mCpuComServiceErrorListener);
            Field field3 = compassCpuManager.getClass().getDeclaredField("mCompassManager");
            field3.setAccessible(true);
            field3.set(compassCpuManager, mCompassManager);
            Field field4 = mCompassManager.getClass().getDeclaredField("mVehicleModel");
            field4.setAccessible(true);
            field4.set(mCompassManager, mVehicleModel);
            Field field5 = mCompassManager.getClass().getDeclaredField("mLogUtility");
            field5.setAccessible(true);
            field5.set(mCompassManager, logUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.constructorsDeclaredIn(CompassCpuCmdRequest.class));
        compassCpuManager.onCpuComServiceBinderReceived();
        verify(mCompassCpuComManager, times(1)).subscribeList(cmdList, mCpuComServiceListener);
        verify(mCompassCpuComManager, times(1)).subscribeError(mCpuComServiceErrorListener);
    }

    /**
     * Method to test byteArrayToHex() method
     */
    @Test
    public void test_byteArrayToHex() {
        String result = CompassCpuManager.byteArrayToHex(new byte[]{(byte) 0});
        Assert.assertEquals("00", result);
    }

    /**
     * Method to test byteArrayToHex() method
     */
    @Test
    public void test_byteArrayToHex_null() {
        String result = CompassCpuManager.byteArrayToHex(null);
        Assert.assertEquals("Data is Empty", result);
    }

    @Test
    public void test_onReceivecmd() throws Exception {
        // Whitebox.invokeMethod(mCpuComServiceListenerObject, "onReceiveCmd", mCpuCommand);
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);
        Method method = object.getClass().getDeclaredMethod("onReceiveCmd", CpuCommand.class);
        method.setAccessible(true);
        AbstractCommand cpucmd;
        cpucmd = new CompassCpuCmdNotification();
        cpucmd.cmd = CompassCpuCommands.CMD_COMP;
        cpucmd.subCmd = CompassCpuCommands.SUBCMD_STATUS_NOTIFICATION;
        method.invoke(object, cpucmd);
    }

    @Test
    public void test_notifyDirectiongDetails() throws Exception {
        //    Whitebox.invokeMethod(mCpuComServiceListenerObject, "notifyDirectionDetails", value, value);
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);
        Method method = object.getClass().getDeclaredMethod("notifyDirectionDetails", int.class, int.class);
        method.setAccessible(true);
        int directionStatus = 5;
        method.invoke(object, directionStatus, directionStatus);
    }

    @Test
    public void test_onError() throws Exception {
        // Whitebox.invokeMethod(mCpuComServiceErrorListenerObject, "onError", value, mCpuCommand);
        Field privateField = compassCpuManager.getClass().getDeclaredField("mCpuComServiceErrorListener");
        privateField.setAccessible(true);
        Object object = privateField.get(compassCpuManager);
        Method method = object.getClass().getDeclaredMethod("notifyDirectionDetails", int.class, CpuCommand.class);
        method.setAccessible(true);
        int directionStatus = 5;
        AbstractCommand cpucmd;
        cpucmd = new CompassCpuCmdNotification();
        cpucmd.cmd = CompassCpuCommands.CMD_COMP;
        cpucmd.subCmd = CompassCpuCommands.SUBCMD_STATUS_NOTIFICATION;
        method.invoke(object, directionStatus, cpucmd);
    }

}