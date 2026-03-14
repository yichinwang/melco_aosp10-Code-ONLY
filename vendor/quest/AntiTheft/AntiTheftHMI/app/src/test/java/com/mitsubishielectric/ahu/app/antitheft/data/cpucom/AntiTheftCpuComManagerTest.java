package com.mitsubishielectric.ahu.app.antitheft.data.cpucom;

import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.antitheft.domain.model.InfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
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

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.verifyStatic;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({AntiTheftManager.class,
        CpuComManager.class,
        TraceLog.class, ICpuComServiceListener.Stub.class,
        LogUtility.class, InfotainmentStateManager.class,
        AntiTheftCpuComManager.class, Log.class})
/**
 * @brief Test class for AntiTheftCpuComManager.class
 */
public class AntiTheftCpuComManagerTest {

    /**
     * Instance of mock object of CpuCommand.
     */
    @Mock
    private CpuCommand mCmd;
    /**
     * Instance of mock object of IBinder.
     */
    @Mock
    private IBinder mservice;
    /**
     * Instance of mock object of ICpuComServiceListener.
     */
    @Mock
    private ICpuComServiceListener mICpuComServiceListener;

    /**
     * Instance of mock object of CpuComManager.
     */
    private CpuComManager mCpuComManager;

    /**
     * Instance of mock object of ICpuComServiceErrorListener.
     */
    @Mock
    private ICpuComServiceErrorListener mICpuComServiceErrorListener;

    /**
     * Instance of mock object of AntiTheftCpuComManager.
     */
    private AntiTheftCpuComManager mAntiTheftCpuComManager;

    /**
     * Variable to hold hexa value.
     */
    private static final String RESULT_HEX_VALUE= "0A020F0B";

    /**
     * Variable to hold byte array value.
     */
    private static  byte[] BYTEARRAY_VALUE = null;

    /**
     * Variable to hold valid invocation value.
     */
    private static final int VALID_INVOCATION = 1;

    /**
     * Variable to store the object of TraceLog.
     **/
    protected TraceLog mTraceLog;


    /**
     * Variable to store the object of LogUtility.
     **/
    protected LogUtility mLogUtility;

    /**
     * Variable to store the object of LogUtility.
     **/
    protected AntiTheftManager mAntiTheftManager;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test send command to CpuComService
     */
    @Test
    public void test_sendCommand() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.sendCommand(mCmd);
    }

    /**
     * Method to test send command to CpuComService
     */
    @Test
    public void test_sendCommand_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.sendCommand(mCmd);
    }

    /**
     * Method ti test convert Byte Array to Hex
     */
    @Test
    public void test_byteArrayToHex() {
        BYTEARRAY_VALUE = new byte[] {10, 2, 15, 11};
        String actual = AntiTheftCpuComManager.byteArrayToHex(BYTEARRAY_VALUE);
        Assert.assertEquals(RESULT_HEX_VALUE, actual);
    }

    /**
     * Method to test subscribe command for CpuComService
     */
    @Test
    public void test_subscribe() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        mAntiTheftCpuComManager.subscribe(mCmd, mICpuComServiceListener);
    }

    /**
     * Method to test subscribe command for CpuComService
     */
    @Test
    public void test_subscribe_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.subscribe(mCmd, mICpuComServiceListener);
    }

    /**
     * Method to test subscribe list of command for CpuComService
     */
    @Test
    public void test_subscribeList() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.subscribeList(Arrays.<CpuCommand>asList(), mICpuComServiceListener);
    }

    /**
     * Method to test subscribe list of command for CpuComService
     */
    @Test
    public void test_subscribeList_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.subscribeList(Arrays.<CpuCommand>asList(), mICpuComServiceListener);
    }

    /**
     * Method to test subscribe error listener for CpuComService
     */
    @Test
    public void test_subscribeError() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        mAntiTheftCpuComManager.subscribeError(mICpuComServiceErrorListener);
    }

    /**
     * Method to test subscribe error listener for CpuComService
     */
    @Test
    public void test_subscribeError_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.subscribeError(mICpuComServiceErrorListener);
    }

    /**
     * Method to test unsubscribe command for CpuComService
     */
    @Test
    public void test_unsubscribe() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        mAntiTheftCpuComManager.unsubscribe(mCmd, mICpuComServiceListener);
    }

    /**
     * Method to test unsubscribe command for CpuComService
     */
    @Test
    public void test_unsubscribe_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.mockStatic(CpuComManager.class);
        mCpuComManager = mock(CpuComManager.class);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.unsubscribe(mCmd, mICpuComServiceListener);
    }

    /**
     * Method to test set binder of CpuComService
     */
    @Test
    public void test_setCpuComBinder() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(CpuComManager.class, "setBinder", IBinder.class));
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(InfotainmentStateManager.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        mAntiTheftManager = AntiTheftManager.getInstance();
        AntiTheftCpuCmdNotification antiTheftCpuCmdNotification = mock(AntiTheftCpuCmdNotification.class);
        PowerMockito.whenNew(AntiTheftCpuCmdNotification.class).withNoArguments().thenReturn(antiTheftCpuCmdNotification);
        try {

            Field field = mAntiTheftManager.getClass().getDeclaredField("mAntiTheftCpuComManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, mAntiTheftCpuComManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }

        PowerMockito.suppress(PowerMockito.method(CpuComManager.class, "getInstance"));
        AntiTheftCpuCmdRequest antiTheftCpuCmdRequest = mock(AntiTheftCpuCmdRequest.class);
        PowerMockito.whenNew(AntiTheftCpuCmdRequest.class).withNoArguments().thenReturn(antiTheftCpuCmdRequest);
        mAntiTheftCpuComManager.setCpuComBinder(mservice);
    }

    /**
     * Method to test set binder of CpuComService
     */
    @Test
    public void test_setCpuComBinder_null() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        mAntiTheftCpuComManager.setCpuComBinder(null);
    }

    /**
     * Method to verify notifyCpuComServiceBinderReceived method
     * @throws Exception
     */
    @Test
    public void test_notifyCpuComServiceBinderReceived() throws Exception {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftManager.class));
        AntiTheftCpuCmdNotification antiTheftCpuCmdNotification = mock(AntiTheftCpuCmdNotification.class);
        PowerMockito.whenNew(AntiTheftCpuCmdNotification.class).withNoArguments().thenReturn(antiTheftCpuCmdNotification);
        mAntiTheftManager = AntiTheftManager.getInstance();
        try {

            Field field = mAntiTheftManager.getClass().getDeclaredField("mAntiTheftCpuComManager");
            field.setAccessible(true);
            field.set(mAntiTheftManager, mAntiTheftCpuComManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(CpuComManager.class, "getInstance"));
        AntiTheftCpuCmdRequest antiTheftCpuCmdRequest = mock(AntiTheftCpuCmdRequest.class);
        PowerMockito.whenNew(AntiTheftCpuCmdRequest.class).withNoArguments().thenReturn(antiTheftCpuCmdRequest);
        Whitebox.invokeMethod(mAntiTheftCpuComManager, "notifyCpuComServiceBinderReceived");
    }

    /**
     * Method to verify getInstance
     */
    @Test
    public void test_getInstance() {
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftCpuComManager = AntiTheftCpuComManager.getInstance();
        Assert.assertNotNull(mAntiTheftCpuComManager);
    }
}
