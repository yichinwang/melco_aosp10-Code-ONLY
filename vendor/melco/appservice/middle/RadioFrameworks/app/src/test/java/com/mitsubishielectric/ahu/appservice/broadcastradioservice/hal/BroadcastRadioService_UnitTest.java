package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogRadioTunerModule;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioCloseHandle;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiag;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;

import android.hardware.broadcastradio.melco.V1_0.*;
import android.hidl.manager.V1_0.IServiceManager;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@PrepareForTest({IMelcoBroadcastRadio.class, CyclicLogRadioTunerModule.class, RadioTunerModule.class, android.hidl.manager.V1_0.IServiceManager.class, CyclicLogCommon.class, LogUtil.class})

public class BroadcastRadioService_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public  void setup() throws Exception {

        //ログ出力でエラーが発生するのでMockでログを出力を停止している
        PowerMockito.spy(CyclicLogCommon.class);
        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.spy(LogUtil.FwLog.class);
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiEndCommunication", anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt(), anyInt());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "d", anyInt(), any());
    }

    BroadcastRadioService mBroadcastRadioService = new BroadcastRadioService();

    /*
     * UnitTest_listByInterface_1
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_listByInterface_1() throws Exception {

        String testFqName = "Test";
        ArrayList<String> list = new ArrayList<>();
        list.add(testFqName);
        android.hidl.manager.V1_0.IServiceManager manager = PowerMockito.mock(android.hidl.manager.V1_0.IServiceManager.class);
        PowerMockito.mockStatic(android.hidl.manager.V1_0.IServiceManager.class);
        PowerMockito.when(android.hidl.manager.V1_0.IServiceManager.getService()).thenReturn(manager);
        PowerMockito.when(manager.listByInterface(testFqName)).thenReturn(list);

        Method method = BroadcastRadioService.class.getDeclaredMethod("listByInterface", String.class);
        method.setAccessible(true);
        List<String> testList = (List<String>) method.invoke(mBroadcastRadioService, testFqName);
        assertEquals(testFqName, testList.get(0));
    }

    /*
     * UnitTest_listByInterface_2
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_listByInterface_2() throws Exception {

        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(),anyString());

        Method method = BroadcastRadioService.class.getDeclaredMethod("listByInterface", String.class);
        method.setAccessible(true);
        List<String> list = (List<String>) method.invoke(mBroadcastRadioService, "Test");
        assertEquals("Test", list.get(0));
    }

    /*
     * UnitTest_listByInterface_3
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_listByInterface_3() throws Exception {

        String testFqName = "Test";
        android.hidl.manager.V1_0.IServiceManager manager = PowerMockito.mock(android.hidl.manager.V1_0.IServiceManager.class);;
        PowerMockito.mockStatic(android.hidl.manager.V1_0.IServiceManager.class);
        PowerMockito.when(android.hidl.manager.V1_0.IServiceManager.getService()).thenReturn(manager);
        PowerMockito.when(manager.listByInterface(testFqName)).thenReturn(null);
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(),anyString());

        Method method = BroadcastRadioService.class.getDeclaredMethod("listByInterface", String.class);
        method.setAccessible(true);
        List<String> testList = (List<String>) method.invoke(mBroadcastRadioService, testFqName);
        assertEquals(Collections.emptyList(), testList);
    }

    /*
     * UnitTest_listByInterface_4
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_listByInterface_4() throws Exception {

        String testFqName = "Test";
        ArrayList<String> list = new ArrayList<>();
        list.add(testFqName);
        android.hidl.manager.V1_0.IServiceManager manager = PowerMockito.mock(android.hidl.manager.V1_0.IServiceManager.class);;
        PowerMockito.mockStatic(android.hidl.manager.V1_0.IServiceManager.class);
        PowerMockito.when(android.hidl.manager.V1_0.IServiceManager.getService()).thenReturn(manager);
        PowerMockito.when(manager.listByInterface(testFqName)).thenReturn(list);

        Mockito.when(IServiceManager.getService())
                .thenThrow(RemoteException.class);


        Method method = BroadcastRadioService.class.getDeclaredMethod("listByInterface", String.class);
        method.setAccessible(true);
        List<String> testList = (List<String>) method.invoke(mBroadcastRadioService, testFqName);
        assertEquals(Collections.emptyList(), testList);
    }

    /*
     * UnitTest_loadRadioTunerModules_1
     */

    @Test
    public void UnitTest_loadRadioTunerModules_1() throws Exception {

        int moduleId = 1;
        Collection<RadioManager.ModuleProperties> collection = mBroadcastRadioService.loadRadioTunerModules(moduleId);

        assertEquals(true, collection != null);
    }

    /*
     * UnitTest_loadRadioTunerModules_2
     */

    @Test
    public void UnitTest_loadRadioTunerModules_2() throws Exception {

        int moduleId = 1;
        String serviceName = "android.hardware.broadcastradio.melco@1.0::IMelcoBroadcastRadio";

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);


        PowerMockito.mockStatic(RadioTunerModule.class);
        PowerMockito.when(RadioTunerModule.tryLoadingRadioTunerModule(moduleId, serviceName)).thenReturn(radioTunerModule);


        Collection<RadioManager.ModuleProperties> collection = mBroadcastRadioService.loadRadioTunerModules(moduleId);

        assertEquals(1, collection.size());
    }

    /*
     * UnitTest_loadRadioTunerModules_3
     */

    @Test
    public void UnitTest_loadRadioTunerModules_3() throws Exception {

        int moduleId = 1;

        PowerMockito.spy(IServiceManager.class);
        PowerMockito.when(IServiceManager.getService()).thenReturn(null);

        Collection<RadioManager.ModuleProperties> collection = mBroadcastRadioService.loadRadioTunerModules(moduleId);

        assertEquals(true, collection != null);
    }

    /*
     * UnitTest_hasRadioTunerModule_1
     */

    @Test
    public void UnitTest_hasRadioTunerModule_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openSession", any());

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(true, mBroadcastRadioService.hasRadioTunerModule(0));
    }

    /*
     * UnitTest_hasRadioTunerModule_2
     */

    @Test
    public void UnitTest_hasRadioTunerModule_2() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openSession", any());

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(false, mBroadcastRadioService.hasRadioTunerModule(1));
    }

    /*
     * UnitTest_openSession_1
     */

    @Test
    public void UnitTest_openSession_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        ITunerCallback iTunerCallback = new ITunerCallbackStub();

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openSession", any());
        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        ITuner iTuner = mBroadcastRadioService.openSession(moduleId, iTunerCallback);
        assertEquals(true, iTuner instanceof ITuner);
    }

    /*
     * UnitTest_openSession_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openSession_2() throws Exception {

        int moduleId = 1;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        ITunerCallback iTunerCallback = new ITunerCallbackStub();

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openSession", any());

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        ITuner iTuner = mBroadcastRadioService.openSession(2, iTunerCallback);
        assertEquals(true, iTuner instanceof ITuner);
    }

    /*
     * UnitTest_openSession_5
     */

    @Test
    public void UnitTest_openSession_5() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();


        // RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        RadioTunerModule radioTunerModule = Mockito.mock( RadioTunerModule.class );


        ITunerCallback iTunerCallback = new ITunerCallbackStub();

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openSession", any());
        Map<Integer, RadioTunerModule> mModules = new HashMap<>();


        Mockito.when(radioTunerModule.openSession(iTunerCallback))
                .thenThrow(RemoteException.class);

        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        ITuner iTuner = mBroadcastRadioService.openSession(moduleId, iTunerCallback);
        assertEquals(true, (iTuner == null));
    }

    /*
     * UnitTest_openDiagSession_1
     */

    @Test
    public void UnitTest_openDiagSession_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        ITunerDiagCallback iTunerDiagCallback = new ITunerDiagCallbackStub();

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openDiagSession", any());

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        ITunerDiag iTunerDiag = mBroadcastRadioService.openDiagSession(moduleId, iTunerDiagCallback);
        assertEquals(true, iTunerDiag instanceof ITunerDiag);
    }

    /*
     * UnitTest_openDiagSession_2
     */

    @Test
    public void UnitTest_openDiagSession_2() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        ITunerDiagCallback iTunerDiagCallback = new ITunerDiagCallbackStub();

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openDiagSession", any());

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Mockito.when(radioTunerModule.openDiagSession(iTunerDiagCallback))
                .thenThrow(RemoteException.class);


        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        ITunerDiag iTunerDiag = mBroadcastRadioService.openDiagSession(moduleId, iTunerDiagCallback);
        assertEquals(true, (iTunerDiag == null));
    }

    /*
     * UnitTest_openDiagSession_3
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openDiagSession_3() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        ITunerDiagCallback iTunerDiagCallback = new ITunerDiagCallbackStub();

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openDiagSession", any());

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        ITunerDiag iTunerDiag = mBroadcastRadioService.openDiagSession(2, iTunerDiagCallback);
        assertEquals(true, iTunerDiag instanceof ITunerDiag);
    }

    /*
     * UnitTest_factoryReset_1
     */

    @Test
    public void UnitTest_factoryReset_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);
        PowerMockito.when(radioTunerModule.factoryReset(RadioManager.RESET_TYPE_FACTORY)).thenReturn(RadioCommon.STATUS_OK);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_OK, mBroadcastRadioService.factoryReset(moduleId, RadioManager.RESET_TYPE_FACTORY));
    }

    /*
     * UnitTest_factoryReset_2
     */

    @Test
    public void UnitTest_factoryReset_2() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mBroadcastRadioService.factoryReset(2, RadioManager.RESET_TYPE_FACTORY));
    }

    /*
     * UnitTest_factoryReset_3
     */

    @Test
    public void UnitTest_factoryReset_3() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);


        Mockito.when(radioTunerModule.factoryReset(RadioManager.RESET_TYPE_FACTORY))
                .thenThrow(RemoteException.class);


        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);
        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_ERROR, mBroadcastRadioService.factoryReset(moduleId, RadioManager.RESET_TYPE_FACTORY));
    }

    /*
     * UnitTest_setAnnouncementListener_1
     */

    @Test
    public void UnitTest_setAnnouncementListener_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        IRadioCloseHandle iRadioCloseHandle = mBroadcastRadioService.setAnnouncementListener(moduleId, enabledTypes,  new IRadioAnnouncementListenerStub());
        assertEquals(true, iRadioCloseHandle instanceof IRadioCloseHandle);
    }

    /*
     * UnitTest_setAnnouncementListener_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_setAnnouncementListener_2() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);
        ITunerDiagCallback iTunerDiagCallback = new ITunerDiagCallbackStub();

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        IRadioCloseHandle iRadioCloseHandle = mBroadcastRadioService.setAnnouncementListener(2, enabledTypes,  new IRadioAnnouncementListenerStub());
        assertEquals(true, iRadioCloseHandle instanceof IRadioCloseHandle);
    }

    /*
     * UnitTest_setAnnouncementListener_3
     */

    @Test
    @Ignore("IllegalStateExceptionを発生させるのは難しいからSkip")
    public void UnitTest_setAnnouncementListener_3() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        PowerMockito.spy(RadioAnnouncementTransporter.class);
        // モック化
        RadioAnnouncementTransporter radioAnnouncementTransporter = PowerMockito.mock(RadioAnnouncementTransporter.class);

        Field field2 = radioAnnouncementTransporter.getClass().getDeclaredField("mIsClosed");
        field2.setAccessible(true);
        field2.set(radioAnnouncementTransporter, true);

        // コンストラクタで返却するインスタンスを設定
        PowerMockito.whenNew(RadioAnnouncementTransporter.class).withNoArguments().thenReturn(radioAnnouncementTransporter);

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        IRadioCloseHandle iRadioCloseHandle = mBroadcastRadioService.setAnnouncementListener(moduleId, enabledTypes,  new IRadioAnnouncementListenerStub());
        assertEquals(true, iRadioCloseHandle instanceof IRadioCloseHandle);
    }

    /*
     * UnitTest_getAnnouncementType_1
     */

    @Test
    public void UnitTest_getAnnouncementType_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);
        PowerMockito.when(radioTunerModule.getAnnouncementType()).thenReturn(enabledTypes);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        int[] testEnabledTypes = mBroadcastRadioService.getAnnouncementType(moduleId);
        assertEquals(enabledTypes[0], testEnabledTypes[0]);
    }

    /*
     * UnitTest_getAnnouncementType_2
     */

    @Test
    public void UnitTest_getAnnouncementType_2() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);
        PowerMockito.when(radioTunerModule.getAnnouncementType()).thenReturn(enabledTypes);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
//        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);
        boolean result = false;
        try {

            int[] testEnabledTypes = mBroadcastRadioService.getAnnouncementType(moduleId);
        }catch (IllegalArgumentException e){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_getAnnouncementType_3
     */

    @Test
    public void UnitTest_getAnnouncementType_3() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);
        PowerMockito.when(radioTunerModule.getAnnouncementType()).thenReturn(enabledTypes);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Mockito.when(mModules.get(moduleId).getAnnouncementType()).thenThrow(new IllegalArgumentException("aild to getAnnouncementType"));

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        int[] testEnabledTypes = mBroadcastRadioService.getAnnouncementType(moduleId);
        int[] result = new int[0];
        assertEquals(testEnabledTypes.length, result.length);
    }

    /*
     * UnitTest_setBroadcastProperties_1
     */

    @Test
    public void UnitTest_setBroadcastProperties_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);
        int[] methodParameterTypes = {RadioStandard.BAND_AM, RadioStandard.BAND_FM, RadioStandard.BAND_DAB};
        PowerMockito.when(radioTunerModule.setBroadcastProperties(methodParameterTypes)).thenReturn(RadioCommon.STATUS_OK);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_OK, mBroadcastRadioService.setBroadcastProperties(moduleId, methodParameterTypes));
    }

    /*
     * UnitTest_setBroadcastProperties_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_setBroadcastProperties_2() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);
        int[] methodParameterTypes = {RadioStandard.BAND_AM, RadioStandard.BAND_FM, RadioStandard.BAND_DAB};
        PowerMockito.when(radioTunerModule.setBroadcastProperties(methodParameterTypes)).thenReturn(RadioCommon.STATUS_OK);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        int result = mBroadcastRadioService.setBroadcastProperties(2, methodParameterTypes);
    }

    /*
     * UnitTest_setBroadcastProperties_3
     */

    @Test
    public void UnitTest_setBroadcastProperties_3() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);
        int[] methodParameterTypes = {RadioStandard.BAND_AM, RadioStandard.BAND_FM, RadioStandard.BAND_DAB};
        PowerMockito.when(radioTunerModule.setBroadcastProperties(methodParameterTypes)).thenReturn(RadioCommon.STATUS_OK);

        Mockito.when(radioTunerModule.setBroadcastProperties(methodParameterTypes))
                .thenThrow(RemoteException.class);


        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_ERROR, mBroadcastRadioService.setBroadcastProperties(moduleId, methodParameterTypes));
    }

    /*
     * UnitTest_setTunerProperties_1
     */

    @Test
    public void UnitTest_setTunerProperties_1() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        PowerMockito.when(radioTunerModule.setTunerProperties(tunerPropertiesList)).thenReturn(RadioCommon.STATUS_OK);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_OK, mBroadcastRadioService.setTunerProperties(moduleId, tunerPropertiesList));
    }

    /*
     * UnitTest_setTunerProperties_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_setTunerProperties_2() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        PowerMockito.when(radioTunerModule.setTunerProperties(tunerPropertiesList)).thenReturn(RadioCommon.STATUS_OK);

        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_OK, mBroadcastRadioService.setTunerProperties(2, tunerPropertiesList));
    }

    /*
     * UnitTest_setTunerProperties_3
     */

    @Test
    public void UnitTest_setTunerProperties_3() throws Exception {

        int moduleId = 0;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);

        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        tunerPropertiesList.add(tunerProperties);

        Mockito.when(radioTunerModule.setTunerProperties(tunerPropertiesList))
                .thenThrow(RemoteException.class);


        Map<Integer, RadioTunerModule> mModules = new HashMap<>();
        mModules.put(moduleId, radioTunerModule);

        Field field = BroadcastRadioService.class.getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, mModules);

        assertEquals(RadioCommon.STATUS_ERROR, mBroadcastRadioService.setTunerProperties(moduleId, tunerPropertiesList));
    }

    /*
     * UnitTest_sendErrorStatus_1
     */

    @Test
    public void UnitTest_sendErrorStatus_1() throws Exception {
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        TunerCallback tunerCallback = new TunerCallback(new ITunerCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, tunerCallback);
        Map<Integer, Tuner> sessions = new HashMap<>();
        sessions.put(0,tuner);

        Field field = mBroadcastRadioService.getClass().getDeclaredField("mSessions");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, sessions);

        mBroadcastRadioService.sendErrorStatus(0,1);
    }

    /*
     * UnitTest_sendErrorStatus_2
     */

    @Test
    public void UnitTest_sendErrorStatus_2() throws Exception {
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        TunerCallback tunerCallback = new TunerCallback(new ITunerCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Map<Integer, Tuner> sessions = new HashMap<>();

        Field field = mBroadcastRadioService.getClass().getDeclaredField("mSessions");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, sessions);

        mBroadcastRadioService.sendErrorStatus(0,1);
    }

    /*
     * UnitTest_sendErrorStatus_3
     */

    @Test
    public void UnitTest_sendErrorStatus_3() throws Exception {
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        TunerCallback tunerCallback = new TunerCallback(new ITunerCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, tunerCallback);
        tuner.close();
        Map<Integer, Tuner> sessions = new HashMap<>();
        sessions.put(0,tuner);

        Field field = mBroadcastRadioService.getClass().getDeclaredField("mSessions");
        field.setAccessible(true);
        field.set(mBroadcastRadioService, sessions);

        mBroadcastRadioService.sendErrorStatus(0,1);
    }

}