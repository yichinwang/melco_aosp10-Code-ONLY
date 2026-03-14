/**
 * @file      PhoneServiceTest.java
 * @brief     Test class for PhoneService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.phoneservice;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;

import com.mitsubishielectric.ahu.appservice.phoneservice.cansignal.cpucom.CanSignalCpuComManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhonePowerManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceData;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceManager;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.SystemSettingsInterfaceManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioSignalProcessingManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioSignalProcessingManagerTest;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.ServiceLog;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioMicManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioSignalProcessingService;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief This class includes JUNIT testcase for PhoneService
 *         and all its related methods
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({ExtSrvManager.class, VehicleConfigManager.class, ExternalInputKeyManager.class,
        DdControlServiceManager.class,ServiceLog.class,PhoneService.class, PhoneAudioSignalProcessingManager.class,
        CanSignalCpuComManager.class, CpuComManager.class, PhoneServiceManager.class, AudioMicManager.class,
        AudioSignalProcessingService.class, AudioModeManager.class, SystemSettingsInterfaceManager.class})
public class PhoneServiceTest {

    /**
     * instance of LogUtility
     */
    @Mock
    LogUtility mLogerInstance;

    /**
     * instance of PhoneServiceManager
     */
    @Mock
    PhoneServiceManager mPhoneServiceManager;

    /**
     * instance of PhonePowerManager
     */
    @Mock
    PhonePowerManager mPhonePowerManager;

    /**
     * instance of BroadcastReceiver
     */
    @Mock
    BroadcastReceiver mExtSrvMgnBroadcastReceiver;

    /**
     * Instance of Context.
     */
    @Mock
    private Context mContext;

     /**
     * instance of ServiceLog
     */
    @Mock
    ServiceLog mServicelog;
    /**
     * instance of PhoneService
     */
    @InjectMocks
    PhoneService mPhoneService;

    /**
     * PhoneAudioSignalProcessingManager object
     */
    @Mock
    PhoneAudioSignalProcessingManager mPhoneAudioSignalProcessingManager;

    @Mock
    Configuration mConfiguration;

    /**
     *  BroadcastReceiver object
     */
    @Mock
    BroadcastReceiver mEsmBroadcastReceiver;
    /**
     *  ServiceConnection object
     */
    @Mock
    ServiceConnection mExtSrvMgrConnection;
    /**
     * CanSignalCpuComManager object
     */
    @Mock
    CanSignalCpuComManager mCanSignalCpuComManager;

    /**
     * Vehicle power service manager member variable declaration
     */
    VehiclePowerServiceManager mVehiclePowerServiceManager;

    /**
     * CpuComManager object
     */
    @Mock
    CpuComManager mCpuComManager;

    /**
     * @brief Private Method used to initialize the data members in PhoneService class
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     */
    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = mPhoneService.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPhoneService, value);

    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PhoneAudioSignalProcessingManager.class);
        when(PhoneAudioSignalProcessingManager.getInstance()).thenReturn(mPhoneAudioSignalProcessingManager);
        PowerMockito.mockStatic(CanSignalCpuComManager.class);
        when(CanSignalCpuComManager.getInstance()).thenReturn(mCanSignalCpuComManager);
        PowerMockito.suppress(methodsDeclaredIn(CallStateManager.class));
        PowerMockito.suppress(methodsDeclaredIn(PhoneServiceManager.class));
        PowerMockito.suppress(methodsDeclaredIn(AudioMicManager.class));
        PowerMockito.suppress(methodsDeclaredIn(AudioSignalProcessingService.class));
        PowerMockito.suppress(methodsDeclaredIn(AudioModeManager.class));
        PowerMockito.mockStatic(CpuComManager.class);
        when(CpuComManager.getInstance()).thenReturn(mCpuComManager);
        suppress(constructor(ISystemSettingServiceListener.Stub.class));
        ExtSrvManager extSrvManager=mock(ExtSrvManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(DdControlServiceManager.class);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder=mock(IBinder.class);
        when(extSrvManager.getService(anyString())).thenReturn(iBinder);
        mServicelog=mock(ServiceLog.class);
        PowerMockito.whenNew(ServiceLog.class).withArguments(LogUtility.PHONE_SRV_FUNCTION_ID,PhoneService.class.getSimpleName()).thenReturn(mServicelog);
    }



    /**
     * @brief Testcase that test registerEsmFwReceiver method.
     */
    @Test
    public void test_registerEsmFwReceiver() throws Exception {
        Method privateMethod = mPhoneService.getClass().
                getDeclaredMethod("registerEsmFwReceiver");
        privateMethod.setAccessible(true);
        Context mContext = mock(Context.class);
        setPrivateField("mContext", mContext);
        BroadcastReceiver mEsmBroadcastReceiver = mock(BroadcastReceiver.class);
        setPrivateField("mEsmBroadcastReceiver", mEsmBroadcastReceiver);
        privateMethod.invoke(mPhoneService);

    }

    /**
     * @brief Testcase that test initPhoneServiceStartup method.
     */
    @Test
    public void test_initPhoneServiceStartup() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("initPhoneServiceStartup", Intent.class);
        Intent intent= mock(Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneService, intent);
    }

    /**
     * @brief Testcase that test connectToAudioSignalManager method.
     */
    @Test
    public void test_connectToAudioSignalManager() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToAudioSignalManager");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToAudioSignalManager method.
     */
    @Test
    public void test_connectToAudioSignalManager_mPhoneServiceManagerNull() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToAudioSignalManager");
        privateMethod.setAccessible(true);
        Field field = PhoneService.class.getDeclaredField("mPhoneServiceManager");
        field.setAccessible(true);
        field.set(mPhoneService, null);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToAudioSignalManager method.
     */
    @Test
    public void test_connectToAudioSignalManager_audioSignalBinderNull() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToAudioSignalManager");
        privateMethod.setAccessible(true);
        when(ExtSrvManager.getInstance().getService(
                Const.AUDIO_SIGNAL_PROCESSING_SERVICE)).thenReturn(null);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test onBind method
     */
    @Test
    public void test_onBind() throws Exception {
        IBinder result = mPhoneService.onBind(null);
        Assert.assertNull(result);
    }

    /**
     * @brief Testcase that test onDestroy method
     */
    @Test
    public void test_onDestroy() throws Exception {
        ServiceLog mServiceLog = mock(ServiceLog.class);
        setPrivateField("mServiceLog", mServiceLog);
        mPhoneService.onDestroy();
    }

    /**
     * @brief Testcase that test onStartCommand method
     */
    @Test(expected = Exception.class)
    public void test_onStartCommand() throws Exception {
        mPhoneService.onStartCommand(null, 0, 0);

    }





    /**
     * @brief Testcase that test fwServiceCrashReceiver method
     */
    @Test
    public void test_fwServiceCrashReceiver() throws Exception {
        when(mContext.getApplicationContext()).thenReturn(mContext);
        Intent intent= mock(Intent.class);
        Bundle bundle = mock(Bundle.class);
        IBinder binder = mock(IBinder.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(intent.hasExtra(Const.AUDIO_MODE_SERVICE)).thenReturn(true);
        when(intent.hasExtra(Const.CPU_COM_SERVICE)).thenReturn(true);
        when(intent.hasExtra(Const.ESM_SERVICE)).thenReturn(true);
        when(intent.hasExtra(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(true);
        when(intent.hasExtra(Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(true);
        when(intent.hasExtra(Const.AUDIO_SIGNAL_PROCESSING_SERVICE)).thenReturn(true);
        when(intent.hasExtra(Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(true);
        when(bundle.getBinder(Const.AUDIO_MODE_SERVICE)).thenReturn(binder);
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("fwServiceCrashReceiver", Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneService, intent);
    }

    /**
     * @brief Testcase that test fwServiceCrashReceiver method with intent null.
     */
    @Test
    public void test_fwServiceCrashReceiver_withIntentnull() throws Exception {
        Intent intent= null;
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("fwServiceCrashReceiver", Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneService, intent);
    }

    /**
     * @brief Testcase that test fwServiceCrashReceiver method with bundle null.
     */
    @Test
    public void test_fwServiceCrashReceiver_withBundlenull() throws Exception {
        Intent intent= mock(Intent.class);
        when(intent.getExtras()).thenReturn(null);
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("fwServiceCrashReceiver", Intent.class);
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneService, intent);
    }

    /**
     * @brief Testcase that test connectToAppSrvConnection method.
     */
    @Test
    public void test_connectToAppSrvConnection() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToAppSrvConnection");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToServicesAfterExtSrvConnection method.
     */
    @Test
    public void test_connectToServicesAfterExtSrvConnection() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToServicesAfterExtSrvConnection");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToFeatureSetService method.
     */
    @Test
    public void test_connectToFeatureSetService() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToFeatureSetService");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToSystemSettings method.
     */
    @Test
    public void test_connectToSystemSettings() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToSystemSettings");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToIsmManager method.
     */
    @Test
    public void test_connectToIsmManager() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToIsmManager");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToAudioModBinder method.
     */
    @Test
    public void test_connectToAudioModBinder() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToAudioModBinder");
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        when(ExtSrvManager.getInstance().getService(
                Const.AUDIO_MODE_SERVICE)).thenReturn(null);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToVehicleConfigManager method.
     */
    @Test
    public void test_connectToVehicleConfigManager() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToVehicleConfigManager");
        privateMethod.setAccessible(true);
        when(ExtSrvManager.getInstance().getService(
                Const.VEHICLE_CONFIG_READER_SERVICE)).thenReturn(null);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToExternalInputKeyManager method.
     */
    @Test
    public void test_connectToExternalInputKeyManager() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToExternalInputKeyManager");
        privateMethod.setAccessible(true);
        when(ExtSrvManager.getInstance().getService(
                Const.EXTERNAL_INPUT_KEY_SERVICE)).thenReturn(null);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToDdControlServiceManager method.
     */
    @Test
    public void test_connectToDdControlServiceManager() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToDdControlServiceManager");
        privateMethod.setAccessible(true);
        when(ExtSrvManager.getInstance()
                .getService(Const.DRIVER_DISTRACTION_CONTROL_SERVICE)).thenReturn(null);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test connectToCanSignalCpuManager method.
     */
    @Test
    public void test_connectToCanSignalCpuManager() throws Exception {
        Method privateMethod = mPhoneService.getClass().getDeclaredMethod("connectToCanSignalCpuManager");
        privateMethod.setAccessible(true);
        when(ExtSrvManager.getInstance().getService(
                Const.CPU_COM_SERVICE)).thenReturn(null);
        privateMethod.invoke(mPhoneService);
    }

    /**
     * @brief Testcase that test onConfigurationChanged method
     */
    @Test
    public void test_onConfigurationChanged() throws Exception {
        mPhoneService.onConfigurationChanged(mConfiguration);
    }

    /**
     * @brief Testcase that test onAppStartOperations method
     */
    @Test
    public void test_onAppStartOperations() throws Exception {
        Method privateMethod = null;
        Intent intent=mock(Intent.class);
        privateMethod = mPhoneService.getClass().getDeclaredMethod("onAppStartOperations");
        privateMethod.setAccessible(true);
        privateMethod.invoke(mPhoneService);

    }

    /**
     * @brief Private method to create Object for  InnerClass of PhoneServiceManager
     */
    private Object createInnerClassobject( String innerClassName ) throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.PhoneService$" + innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneService.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhoneService);
    }

    /**
     * @brief Testcase that test handleMessage method in OnStartCommandHandler class
     */
    @Test
    public void test_handleMessage() throws Exception {

        Object onStartCommandHandler = createInnerClassobject("OnStartCommandHandler");
        Method privateMethod = null;
        Intent intent=mock(Intent.class);
        privateMethod = onStartCommandHandler.getClass().getDeclaredMethod("handleMessage",Message.class);
        privateMethod.setAccessible(true);
        HashMap<String, PhoneServiceData> hashMap=mock(HashMap.class);
        Message msg=new Message();
        msg.what=0;
        msg.obj=hashMap;
        privateMethod.invoke(onStartCommandHandler,msg);

    }

    /**
     * @brief Testcase that test handleMessage method in OnStartCommandHandler class with type 1
     */
    @Test
    public void test_handleMessage_withType() throws Exception {
        Object onStartCommandHandler = createInnerClassobject("OnStartCommandHandler");
        Method privateMethod = null;
        Intent intent=mock(Intent.class);
        privateMethod = onStartCommandHandler.getClass().getDeclaredMethod("handleMessage",Message.class);
        privateMethod.setAccessible(true);
        HashMap<String, PhoneServiceData> hashMap=mock(HashMap.class);
        Message msg=new Message();
        msg.what=1;
        msg.obj=hashMap;
        privateMethod.invoke(onStartCommandHandler,msg);
    }

    /**
     * @brief Testcase that test handleOnStartCommandHandler method
     */
    @Test
    public void test_handleOnStartCommandHandler() throws Exception {
        Method privateMethod = null;
        privateMethod = mPhoneService.getClass().getDeclaredMethod("handleOnStartCommandHandler",HashMap.class);
        privateMethod.setAccessible(true);
        HashMap hashMap = null;
        privateMethod.invoke(mPhoneService, hashMap);
    }

    /**
     * @breif Testcase for the method unRegisterEsmFwReceiver
     */
    @Test
    public void test_unRegisterEsmFwReceiver() throws Exception {
        mPhoneService.unRegisterEsmFwReceiver();
    }

    /**
     * @breif Testcase for the method unRegisterEsmFwReceiver
     */
    @Test
    public void test_unRegisterEsmFwReceiver_with() throws Exception {
        setPrivateField("mContext", null);
        mPhoneService.unRegisterEsmFwReceiver();
    }
}
