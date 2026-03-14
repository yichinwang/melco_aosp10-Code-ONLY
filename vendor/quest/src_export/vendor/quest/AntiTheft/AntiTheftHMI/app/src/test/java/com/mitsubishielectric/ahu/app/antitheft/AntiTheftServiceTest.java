package com.mitsubishielectric.ahu.app.antitheft;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.app.antitheft.common.constant.AntiTheftConstants;
import com.mitsubishielectric.ahu.app.antitheft.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftCpuComManager;
import com.mitsubishielectric.ahu.app.antitheft.data.cpucom.AntiTheftManager;
import com.mitsubishielectric.ahu.app.antitheft.data.hmisupport.IHmiSupportManager;
import com.mitsubishielectric.ahu.app.antitheft.data.popup.PopupControlManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@RunWith(PowerMockRunner.class)
@PrepareForTest({ AntiTheftService.class,
        LogUtility.class,
        TraceLog.class,
        ExtSrvManager.class,
        AntiTheftManager.class,
        Log.class, AntiTheftService.AntiTheftBinder.class,
        PopupControlManager.class, Intent.class})
public class AntiTheftServiceTest {

    private int[] ints = {1, 2, 3, 4};
    /**
     * Instance of mock object of IBinder.
     */
    @Mock
    IBinder mBinder;
    /**
     * Instance of mock object of AntiTheftManager.
     */
    AntiTheftManager mAntiTheftManager;
    /**
     * Instance of mock object of AntiTheftCpuComManager.
     */
    @Mock
    AntiTheftCpuComManager mAntiTheftCpuComManager;
    /**
     * Instance of mock object of PopupControlManager.
     */
    @Mock
    PopupControlManager mPopupControlManager;
    /**
     * Instance of mock object of IHmiSupportManager.
     */
    @Mock
    IHmiSupportManager mHmiSupportManager;
    /**
     * Instance of mock object of ServiceConnection.
     */
    @Mock
    ServiceConnection mSyncConnection;
    /**
     * Instance of mock object of Intent.
     */
    @Mock
    VehicleCfgManager mVehicleCfgManager;

    @Mock
    Intent mIntent;

    @Mock
    ContextWrapper mContextWrapper;
    @Mock
    BroadcastReceiver mBroadcastReceiver;

    private AntiTheftService antiTheftService;

    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Variable to hold antitheft code value.
     */
    private static final String ANTITHEFT_CODE_VALUE= "1234";

    @Mock
    LogUtility mLogUtility;
    TraceLog mTraceLog;

    Log mLog;

    /**
     * Method to be called before a test case
     */
    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    /**
     * Method to test binding of service
     */
    @Test
    public void test_onBind() throws Exception {
        antiTheftService = new AntiTheftService();
        PowerMockito.suppress(PowerMockito.constructor(AntiTheftService.AntiTheftBinder.class));
        try {

            Field field = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        IBinder result = antiTheftService.onBind(mIntent);
        Assert.assertNotNull(result);
    }
    /**
     * Method to test unbinding of service
     */
    @Test
    public void test_onUnbind() {
        antiTheftService = new AntiTheftService();
        try {

            Field field = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(Log.class, "v", String.class, String.class));

        boolean result = antiTheftService.onUnbind(mIntent);
        Assert.assertEquals(true, result);
    }

    /**
     * Method to check if entered anti-theft code is correct or not.
     */
    @Test
    public void test_checkEnteredCode() {
        antiTheftService = new AntiTheftService();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        mAntiTheftManager = mock(AntiTheftManager.class);
        try {
            Field field = antiTheftService.getClass().getDeclaredField("mAntiTheftManager");
            field.setAccessible(true);
            field.set(antiTheftService, mAntiTheftManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        antiTheftService.checkEnteredCode(AntiTheftConstants. AntiTheftManualId.ONE_ID, ANTITHEFT_CODE_VALUE);
        verify(mAntiTheftManager).setManualInput(ints, AntiTheftConstants. AntiTheftManualId.ONE_ID);
        //verify(mAntiTheftManager).startTimer();
    }

    /**
     * Method to verify initiateExtendedService is getting call or not.
     */
    @Test
    public void test_initiateExtendedService() throws Exception {
        antiTheftService = new AntiTheftService();

        PowerMockito.suppress(PowerMockito.method(ExtSrvManager.class, "setBinder"));
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        try {

            Field field = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Whitebox.invokeMethod(antiTheftService, "initiateExtendedService", mBinder);
    }

    /**
     * Method to verify initiateVehicleConfigReaderService method getting called or not
     */
    @Test
    public void test_initiateVehicleConfigReaderService() throws Exception {
        antiTheftService = new AntiTheftService();
        try {
            Field field = antiTheftService.getClass().getDeclaredField("mVehicleCfgManager");
            field.setAccessible(true);
            field.set(antiTheftService, mVehicleCfgManager);
            Field field1 = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));

        Whitebox.invokeMethod(antiTheftService, "initiateVehicleConfigReaderService", mBinder);
    }

    /**
     * Method to verify initiateVehicleConfigWriterService method getting called or not
     */
    @Test
    public void test_initiateVehicleConfigWriterService() throws Exception {
        antiTheftService = new AntiTheftService();
        try {
            Field field = antiTheftService.getClass().getDeclaredField("mVehicleCfgManager");
            field.setAccessible(true);
            field.set(antiTheftService, mVehicleCfgManager);
            Field field1 = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        Whitebox.invokeMethod(antiTheftService, "initiateVehicleConfigWriterService", mBinder);
    }

    /**
     * Method to verify initiateCpuComService method getting called or not
     */
    @Test
    public void test_initiateCpuComService() throws Exception {
        antiTheftService = new AntiTheftService();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        try {

            Field field = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(antiTheftService, mLogUtility);
            Field field1 = antiTheftService.getClass().getDeclaredField("mAntiTheftCpuComManager");
            field1.setAccessible(true);
            field1.set(antiTheftService, mAntiTheftCpuComManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        Whitebox.invokeMethod(antiTheftService, "initiateCpuComService", mBinder);
    }

    /**
     * Method to verify initiatePopupService method getting called or not
     */
    @Test
    public void test_initiatePopupService() throws Exception {
        antiTheftService = new AntiTheftService();
        try {

            Field field = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(antiTheftService, mLogUtility);
            Field field1 = antiTheftService.getClass().getDeclaredField("mPopupControlManager");
            field1.setAccessible(true);
            field1.set(antiTheftService, mPopupControlManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));

        Whitebox.invokeMethod(antiTheftService, "initiatePopupService", mBinder);
    }

    /**
     * Method to verify bindExtendedService method getting called or not
     */
    @Test
    public void test_bindExtendedService() throws Exception {
        antiTheftService = spy(AntiTheftService.class);
        PowerMockito.suppress(PowerMockito.method(Intent.class, "putExtra", String.class, int.class));
        PowerMockito.suppress(PowerMockito.method(ContextWrapper.class, "getApplicationContext"));
        Context context = mock(Context.class);
        PowerMockito.when(antiTheftService.getApplicationContext()).thenReturn(context);

        try {
            Field field1 = antiTheftService.getClass().getDeclaredField("mSyncConnection");
            field1.setAccessible(true);
            field1.set(antiTheftService, mSyncConnection);
            Field field = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        Whitebox.invokeMethod(antiTheftService, "bindExtendedService");

    }

    /**
     * Method to verify onCreate is getting called or not
     */
    @Test
    public void test_onCreate() {
        antiTheftService = new AntiTheftService();
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(ContextWrapper.class));
        PowerMockito.mockStatic(AntiTheftManager.class);
        AntiTheftManager antiTheftManager = mock(AntiTheftManager.class);
        when(AntiTheftManager.getInstance()).thenReturn(antiTheftManager);
        PowerMockito.suppress(PowerMockito.method(LogUtility.class, "debug", int.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(AntiTheftService.class, "bindExtendedService"));
        antiTheftService.onCreate();
    }

    /**
     * Method to verify onDestroy
     */
    @Test
    public void test_onDestroy() {
        antiTheftService = new AntiTheftService();
        mAntiTheftManager = mock(AntiTheftManager.class);
        try {

            Field field = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field.setAccessible(true);
            field.set(antiTheftService, mLogUtility);

            Field field1 = antiTheftService.getClass().getDeclaredField("mAntiTheftManager");
            field1.setAccessible(true);
            field1.set(antiTheftService, mAntiTheftManager);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.methodsDeclaredIn(ContextWrapper.class));
        antiTheftService.onDestroy();
    }

    /**
     * Method to verify onReceive
     * @throws Exception
     */
    @Test
    public void test_onReceive() throws  Exception{
        antiTheftService = new AntiTheftService();
        Context context = mock(Context.class);
        Intent intent =  mock(Intent.class);
        Field mFwRebootBroadcastReceiver = AntiTheftService.class.getDeclaredField("mFwRebootBroadcastReceiver");
        mFwRebootBroadcastReceiver.setAccessible(true);
        Object obj =  mFwRebootBroadcastReceiver.get(antiTheftService);
        Method onReceive = obj.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        onReceive.setAccessible(true);
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        onReceive.invoke(obj,context, intent);
    }

    /**
     * Method to verify onServiceConnected
     * @throws Exception
     */
    @Test
    public void test_onServiceConnected() throws  Exception{
        antiTheftService = new AntiTheftService();
        ComponentName componentName = mock(ComponentName.class);
        IBinder binder =  mock(IBinder.class);
        Field mSyncConnection = AntiTheftService.class.getDeclaredField("mSyncConnection");
        mSyncConnection.setAccessible(true);
        Object obj =  mSyncConnection.get(antiTheftService);
        Method onServiceConnected = obj.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        onServiceConnected.setAccessible(true);
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(ExtSrvManager.class, "setBinder", IBinder.class));

        try {
            Field field = antiTheftService.getClass().getDeclaredField("mExtSrvManager");
            field.setAccessible(true);
            field.set(antiTheftService, mExtSrvManager);
            Field field1 = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        onServiceConnected.invoke(obj,componentName, binder);
    }

    /**
     * Method to verify onServiceConnected
     * @throws Exception
     */
    @Test
    public void test_onServiceDisConnected() throws  Exception{
        antiTheftService = new AntiTheftService();
        ComponentName componentName = mock(ComponentName.class);
        Field mSyncConnection = AntiTheftService.class.getDeclaredField("mSyncConnection");
        mSyncConnection.setAccessible(true);
        Object obj =  mSyncConnection.get(antiTheftService);
        Method onServiceDisconnected = obj.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        onServiceDisconnected.setAccessible(true);
        PowerMockito.suppress(PowerMockito.method(TraceLog.class, "log", int.class, String.class, String.class));
        PowerMockito.suppress(PowerMockito.method(Log.class, "e", String.class, String.class));

        try {
            Field field1 = antiTheftService.getClass().getDeclaredField("mLogerInstance");
            field1.setAccessible(true);
            field1.set(antiTheftService, mLogUtility);
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        } catch (IllegalAccessException e) {
            e.printStackTrace();
        }
        onServiceDisconnected.invoke(obj,componentName);
    }
}