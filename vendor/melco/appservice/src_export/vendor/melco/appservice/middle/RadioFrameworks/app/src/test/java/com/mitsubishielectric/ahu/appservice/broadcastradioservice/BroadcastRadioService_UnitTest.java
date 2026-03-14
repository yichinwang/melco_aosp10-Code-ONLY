package com.mitsubishielectric.ahu.appservice.broadcastradioservice;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import javassist.*;

import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowLog;

import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.IRadioAnnouncementListenerStub;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.ITunerCallbackStub;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.ITunerDiagCallbackStub;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.extendedservicemanager.ExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.logdog.LogDogManager;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.proxy.vehiclepowermanager.VehiclePowerManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioAnnouncementListener;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioCloseHandle;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiag;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;

import android.content.Intent;
import android.app.Service;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;
import com.test.IBinderStub;
import com.test.TestUtils;

@RunWith(BroadcastRadioServiceRunner.class)
@PrepareForTest({RadioCyclicLog.class, })
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27, shadows = {ShadowHalBroadcastRadioService.class})
public class BroadcastRadioService_UnitTest {

    @BeforeClass
    public static void setup() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");
        cmEnforcePolicyAccess.setBody("{return;}");
        ccServiceImpl.writeFile("build\\classes");
        Class<?> innerClass = ccServiceImpl.toClass();
        ccServiceImpl.defrost();

        ShadowLog.stream = System.out;
    }

    /*
     * UnitTest_getProperties_1
     */

    @Test
    public void UnitTest_getProperties_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerCallback.class};
        Method method = innerClass.getDeclaredMethod("getProperties");
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);

        }

        //Invoke
        RadioManager.ModuleProperties iTunerRet = (RadioManager.ModuleProperties) method.invoke(target);

        assertEquals(true, iTunerRet instanceof RadioManager.ModuleProperties);
    }

    /*
     * UnitTest_enforcePolicyAccess_1
     */

    @Test
    //@Ignore
    public void UnitTest_enforcePolicyAccess_1() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
    }

    /*
     * UnitTest_enforcePolicyAccess_2
     */

    @Test
    //@Ignore
    public void UnitTest_enforcePolicyAccess_2() throws Exception {
        int mode_modules = 1;

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
    }

    /*
     * UnitTest_openSession_1
     */

    @Test
    public void UnitTest_openSession_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerCallback.class};
        Method method = innerClass.getDeclaredMethod("openSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }

        //Invoke
        ITuner iTunerRet = (ITuner) method.invoke(target, new ITunerCallbackStub());

        boolean result = false;
        if (iTunerRet != null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openSession_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openSession_2() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerCallback.class};
        Method method = innerClass.getDeclaredMethod("openSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }

        //Invoke
        ITunerCallbackStub testITunerCallbackStub = null;

        try {
            ITuner iTunerRet = (ITuner) method.invoke(target, testITunerCallbackStub);
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) throwable;
            } else {
                Assert.fail();
            }

        }
    }

    /*
     * UnitTest_openSession_3
     */

    @Test(expected = UnsupportedOperationException.class)
    @Ignore("relaodRadioTunerModules()で回避しているためテスト再現不可")
    public void UnitTest_openSession_3() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        mock(ShadowHalBroadcastRadioService.class);
        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerCallback.class};
        Method method = innerClass.getDeclaredMethod("openSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)v
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }
        Field fieldModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
        fieldModuleId.setAccessible(true);
        fieldModuleId.set(broadcastRadioService, 2);

        //Invoke
        try {
            ITuner iTunerRet = (ITuner) method.invoke(target, new ITunerCallbackStub());
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof UnsupportedOperationException) {
                throw (UnsupportedOperationException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_openSession_4
     */

    @Test
    public void UnitTest_openSession_4() throws Exception {
        int mode_modules = 1;
        int mModuleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();


        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(mModuleId))
                .thenThrow(RemoteException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerCallback.class};
        Method method = innerClass.getDeclaredMethod("openSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }

        //Invoke
        ITuner iTunerRet = (ITuner) method.invoke(target, new ITunerCallbackStub());

        boolean result = false;
        if (iTunerRet == null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openSession_5
     */

    @Test
    public void UnitTest_openSession_5() throws Exception {
        int mode_modules = 1;
        int mModuleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();


        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(mModuleId))
                .thenThrow(IllegalArgumentException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerCallback.class};
        Method method = innerClass.getDeclaredMethod("openSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }

        //Invoke
        ITuner iTunerRet = (ITuner) method.invoke(target, new ITunerCallbackStub());

        boolean result = false;
        if (iTunerRet == null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openDiagSession_1
     */

    @Test
    public void UnitTest_openDiagSession_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerDiagCallback.class};
        Method method = innerClass.getDeclaredMethod("openDiagSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 0);
        }

        //Invoke
        ITunerDiag iTunerDiagRet = (ITunerDiag) method.invoke(target, new ITunerDiagCallbackStub());

        boolean result = false;
        if (iTunerDiagRet != null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openDiagSession_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_openDiagSession_2() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerDiagCallback.class};
        Method method = innerClass.getDeclaredMethod("openDiagSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
        }

        //Invoke
        ITunerDiagCallbackStub testITunerDiagCallbackStub = null;

        try {
            ITunerDiag iTunerDiagRet = (ITunerDiag) method.invoke(target, testITunerDiagCallbackStub);
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalArgumentException) {
                throw (IllegalArgumentException) throwable;
            } else {
                Assert.fail();
            }

        }
    }

    /*
     * UnitTest_openDiagSession_3
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_openDiagSession_3() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerDiagCallback.class};
        Method method = innerClass.getDeclaredMethod("openDiagSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);
        }

        //Invoke
        try {
            ITunerDiag iTunerDiagRet = (ITunerDiag) method.invoke(target, new ITunerDiagCallbackStub());
        } catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof UnsupportedOperationException) {
                throw (UnsupportedOperationException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_openDiagSession_4
     */

    @Test
    public void UnitTest_openDiagSession_4() throws Exception {
        int mode_modules = 1;
        int mModuleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(mModuleId))
                .thenThrow(RemoteException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerDiagCallback.class};
        Method method = innerClass.getDeclaredMethod("openDiagSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 0);
        }

        //Invoke
        ITunerDiag iTunerDiagRet = (ITunerDiag) method.invoke(target, new ITunerDiagCallbackStub());

        boolean result = false;
        if (iTunerDiagRet == null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_openDiagSession_5
     */

    @Test
    public void UnitTest_openDiagSession_5() throws Exception {
        int mode_modules = 1;
        int mModuleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(mModuleId))
                .thenThrow(IllegalArgumentException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Class<?>[] methodParameterTypes = new Class[]{ITunerDiagCallback.class};
        Method method = innerClass.getDeclaredMethod("openDiagSession", methodParameterTypes);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 0);
        }

        //Invoke
        ITunerDiag iTunerDiagRet = (ITunerDiag) method.invoke(target, new ITunerDiagCallbackStub());

        boolean result = false;
        if (iTunerDiagRet == null) {
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_factoryReset_1
     */

    @Test
    public void UnitTest_factoryReset_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        int methodParameterTypes = RadioManager.RESET_TYPE_FACTORY;
        Method method = innerClass.getDeclaredMethod("factoryReset", int.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        //Invoke
        assertEquals(RadioCommon.STATUS_OK, (int) method.invoke(target, methodParameterTypes));
    }

    /*
     * UnitTest_factoryReset_2
     */

    @Test
    public void UnitTest_factoryReset_2() throws Exception {

        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        int methodParameterTypes = RadioManager.RESET_TYPE_FACTORY;
        Method method = innerClass.getDeclaredMethod("factoryReset", int.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);

        }

        //Invoke
        assertEquals(RadioCommon.STATUS_UNSUPPORTED, (int) method.invoke(target, methodParameterTypes));
    }

    /*
     * UnitTest_factoryReset_3
     */

    @Test
    public void UnitTest_factoryReset_3() throws Exception {

        int mode_modules = 1;
        int moduleId = 2;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(moduleId))
                .thenThrow(IllegalArgumentException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        int methodParameterTypes = RadioManager.RESET_TYPE_FACTORY;
        Method method = innerClass.getDeclaredMethod("factoryReset", int.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);

        }

        //Invoke
        assertEquals(RadioCommon.STATUS_ERROR, (int) method.invoke(target, methodParameterTypes));
    }

    /*
     * UnitTest_setAnnouncementListener_1
     */

    @Test
    public void UnitTest_setAnnouncementListener_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("setAnnouncementListener", int[].class, IRadioAnnouncementListener.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);

        }

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        IRadioCloseHandle iRadioCloseHandle = (IRadioCloseHandle) method.invoke(target, enabledTypes, new IRadioAnnouncementListenerStub());

        //Invoke
        assertEquals(true, iRadioCloseHandle instanceof IRadioCloseHandle);
    }

    /*
     * UnitTest_setAnnouncementListener_2
     */

    @Test
    public void UnitTest_setAnnouncementListener_2() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("setAnnouncementListener", int[].class, IRadioAnnouncementListener.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);
        }

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        IRadioCloseHandle iRadioCloseHandle = (IRadioCloseHandle) method.invoke(target, enabledTypes, new IRadioAnnouncementListenerStub());

        //Invoke
        assertEquals(null, iRadioCloseHandle);
    }

    /*
     * UnitTest_setAnnouncementListener_3
     */

    @Test
    public void UnitTest_setAnnouncementListener_3() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("setAnnouncementListener", int[].class, IRadioAnnouncementListener.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);
        }

        int[] enabledTypes = null;

        boolean result = false;

        try {
            IRadioCloseHandle iRadioCloseHandle = (IRadioCloseHandle) method.invoke(target, enabledTypes, new IRadioAnnouncementListenerStub());
            fail("this code should not has been reached.");
        }catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalArgumentException) {
                result = true;
            }
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_setAnnouncementListener_4
     */

    @Test
    public void UnitTest_setAnnouncementListener_4() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("setAnnouncementListener", int[].class, IRadioAnnouncementListener.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);
        }

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};

        boolean result = false;

        try {
            IRadioCloseHandle iRadioCloseHandle = (IRadioCloseHandle) method.invoke(target, enabledTypes,null);
            fail("this code should not has been reached.");
        }catch (InvocationTargetException e) {
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalArgumentException) {
                result = true;
            }
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_setAnnouncementListener_5
     */

    @Test
    public void UnitTest_setAnnouncementListener_5() throws Exception {
        int mode_modules = 1;
        int moduleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(moduleId))
                .thenThrow(IllegalArgumentException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("setAnnouncementListener", int[].class, IRadioAnnouncementListener.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);

        }

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        IRadioCloseHandle iRadioCloseHandle = (IRadioCloseHandle) method.invoke(target, enabledTypes, new IRadioAnnouncementListenerStub());

        boolean result = false;
        if(iRadioCloseHandle == null){
            result = true;
        }

        //Invoke
        assertEquals(true, result);
    }

    /*
     * UnitTest_getAnnouncementType_1
     */

    @Test
    public void UnitTest_getAnnouncementType_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("getAnnouncementType");
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        int[] testEnabledTypes = (int[]) method.invoke(target);

        //Invoke
        assertEquals(enabledTypes[0], testEnabledTypes[0]);
    }

    /*
     * UnitTest_getAnnouncementType_2
     */

    @Test
    public void UnitTest_getAnnouncementType_2() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("getAnnouncementType");
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);
        }

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        int[] testEnabledTypes = (int[]) method.invoke(target);

        //Invoke
        assertEquals(true, testEnabledTypes.length == 0);
    }

    /*
     * UnitTest_getAnnouncementType_3
     */

    @Test
    public void UnitTest_getAnnouncementType_3() throws Exception {
        int mode_modules = 1;
        int moduleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(moduleId))
                .thenThrow(IllegalArgumentException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        Method method = innerClass.getDeclaredMethod("getAnnouncementType");
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);
            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        int[] testEnabledTypes = (int[]) method.invoke(target);
        //Invoke
        assertEquals(0, testEnabledTypes.length);
    }

    /*
     * UnitTest_onCreate_1
     */

    @Test
    @Ignore("getApplicationContextで例外が発生する")
    public void UnitTest_onCreate_1() throws Exception {

//        Intent intent = new Intent();
//        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
//        ClassPool cp = ClassPool.getDefault();
//        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
//        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

//        PowerMockito.mockStatic(ExtendedServiceManager.class);
//        PowerMockito.when(ExtendedServiceManager.getInstance()).thenReturn(null);

//        IBinder binder = broadcastRadioService.onBind(intent);
//        ExtendedServiceManager extendedServiceManager = Mockito.mock(ExtendedServiceManager.class);
//        Mockito.when(extendedServiceManager.getService(VehiclePowerManager.SERVICENAME)).thenReturn(binder);
//
//        Field field = BroadcastRadioService.class.getDeclaredField("mExtendedServiceManager");
//        field.setAccessible(true);
//        field.set(broadcastRadioService, extendedServiceManager);

        broadcastRadioService.onCreate();
    }

    /*
     * UnitTest_onBind_1
     */

    @Test
    public void UnitTest_onBind_1() throws Exception {

        Intent intent = new Intent();
        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        IBinder binder = broadcastRadioService.onBind(intent);

        assertEquals(true, binder instanceof IBinder);
    }

    /*
     * UnitTest_onBind_2
     */

    @Test
    public void UnitTest_onBind_2() throws Exception {

        Intent intent = new Intent();
        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        // Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        LogDogManager logDogManager = LogDogManager.getInstance();
        Field field = BroadcastRadioService.class.getDeclaredField("mLogDogManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, logDogManager);

        IBinder binder = broadcastRadioService.onBind(intent);

        assertEquals(true, binder instanceof IBinder);
    }

    /*
     * UnitTest_onStartCommand_1
     */

    @Test
    public void UnitTest_onStartCommand_1() throws Exception {

        Intent intent = new Intent();
        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        int result = broadcastRadioService.onStartCommand(intent, 0, 0);
        assertEquals(Service.START_STICKY, result);
    }

    /*
     * UnitTest_onStartCommand_2
     */

    @Test
    public void UnitTest_onStartCommand_2() throws Exception {

        Intent intent = new Intent();
        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        LogDogManager logDogManager = LogDogManager.getInstance();
        Field field = BroadcastRadioService.class.getDeclaredField("mLogDogManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, logDogManager);
        int result = broadcastRadioService.onStartCommand(null, 0, 0);
        assertEquals(Service.START_STICKY, result);
    }

    /*
     * UnitTest_onDestroy_1
     */

    @Test
    public void UnitTest_onDestroy_1() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        broadcastRadioService.onDestroy();
    }

    /*
     * UnitTest_onDestroy_2
     */

    @Test
    public void UnitTest_onDestroy_2() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        LogDogManager logDogManager = LogDogManager.getInstance();
        Field field = BroadcastRadioService.class.getDeclaredField("mLogDogManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, logDogManager);
        broadcastRadioService.onDestroy();
    }

    /*
     * UnitTest_onServiceConnected_1
     */

    @Test
    @Ignore("getApplicationContextで例外が発生する")
    public void UnitTest_onServiceConnected_1() throws Exception {

        IBinder binder = new IBinderStub();

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        ExtendedServiceManager extendedServiceManager = mock(ExtendedServiceManager.class);
        Mockito.when(extendedServiceManager.getService(VehiclePowerManager.SERVICENAME)).thenReturn(binder);

        try {
            Field field = BroadcastRadioService.class.getDeclaredField("mExtendedServiceManager");
            field.setAccessible(true);
            field.set(broadcastRadioService, extendedServiceManager);
        } catch (Exception ex) {
        }

        broadcastRadioService.onServiceConnected();
    }

    /*
     * UnitTest_onServiceConnected_2
     */

    @Test
    public void UnitTest_onServiceConnected_2() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        ExtendedServiceManager extendedServiceManager = mock(ExtendedServiceManager.class);
        Mockito.when(extendedServiceManager.getService(VehiclePowerManager.SERVICENAME)).thenReturn(null);
        try {
            Field field = BroadcastRadioService.class.getDeclaredField("mExtendedServiceManager");
            field.setAccessible(true);
            field.set(broadcastRadioService, extendedServiceManager);
        } catch (Exception ex) {
        }

        broadcastRadioService.onServiceConnected();
    }

    /*
     * UnitTest_onServiceConnected_3
     */

    @Test
    @Ignore("getApplicationでnullポインターが発生する")
    public void UnitTest_onServiceConnected_3() throws Exception {

        IBinder binder = new IBinderStub();

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        ExtendedServiceManager extendedServiceManager = mock(ExtendedServiceManager.class);
        Mockito.when(extendedServiceManager.getService(VehiclePowerManager.SERVICENAME)).thenReturn(binder);

        try {
            Field field = BroadcastRadioService.class.getDeclaredField("mExtendedServiceManager");
            field.setAccessible(true);
            field.set(broadcastRadioService, extendedServiceManager);
        } catch (Exception ex) {
        }

        broadcastRadioService.onServiceConnected();
    }

    /*
     * UnitTest_onServiceConnected_4
     */

    @Test
    public void UnitTest_onServiceConnected_4() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");


        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        ExtendedServiceManager extendedServiceManager = null;

        LogDogManager logDogManager = LogDogManager.getInstance();
        try {
            Field field = BroadcastRadioService.class.getDeclaredField("mLogDogManager");
            field.setAccessible(true);
            field.set(broadcastRadioService, logDogManager);
            Field field2 = BroadcastRadioService.class.getDeclaredField("mExtendedServiceManager");
            field2.setAccessible(true);
            field2.set(broadcastRadioService, extendedServiceManager);
        } catch (Exception ex) {
        }

        broadcastRadioService.onServiceConnected();
    }

    /*
     * UnitTest_onServiceDisConnected_1
     */

    @Test
    public void UnitTest_onServiceDisConnected_1() throws Exception {

        //Mock melco.BroadcastRadioService$ServiceImpl.enforcePolicyAccess (using Javassist)
        ClassPool cp = ClassPool.getDefault();
        CtClass ccServiceImpl = cp.get("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");
        CtMethod cmEnforcePolicyAccess = ccServiceImpl.getDeclaredMethod("enforcePolicyAccess");

        LogDogManager logDogManager = LogDogManager.getInstance();

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Field field = BroadcastRadioService.class.getDeclaredField("mLogDogManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, logDogManager);

        broadcastRadioService.onServiceDisconnected();

        Field field2 = BroadcastRadioService.class.getDeclaredField("mVehiclePowerManager");
        field2.setAccessible(true);
        VehiclePowerManager testVehiclePowerManager = (VehiclePowerManager) field2.get(broadcastRadioService);
        assertEquals(null, testVehiclePowerManager);
    }

    /*
     * UnitTest_setBroadcastProperties_1
     */

    @Test
    public void UnitTest_setBroadcastProperties_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        int[] methodParameterTypes = {RadioStandard.BAND_AM, RadioStandard.BAND_FM, RadioStandard.BAND_DAB};
        Method method = innerClass.getDeclaredMethod("setBroadcastProperties", int[].class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        //Invoke
        assertEquals(RadioCommon.STATUS_OK, (int) method.invoke(target, methodParameterTypes));
    }

    /*
     * UnitTest_setBroadcastProperties_2
     */

    @Test
    public void UnitTest_setBroadcastProperties_2() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        int[] methodParameterTypes = {RadioStandard.BAND_AM, RadioStandard.BAND_FM, RadioStandard.BAND_DAB};
        Method method = innerClass.getDeclaredMethod("setBroadcastProperties", int[].class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);

            //Invoke
            assertEquals(RadioCommon.STATUS_UNSUPPORTED, (int) method.invoke(target, methodParameterTypes));
        }
    }

    /*
     * UnitTest_setBroadcastProperties_3
     */

    @Test
    public void UnitTest_setBroadcastProperties_3() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        int[] methodParameterTypes = null;
        Method method = innerClass.getDeclaredMethod("setBroadcastProperties", int[].class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        //Invoke
        assertEquals(RadioCommon.STATUS_BAD_VALUE, (int) method.invoke(target, methodParameterTypes));
    }

    /*
     * UnitTest_setBroadcastProperties_4
     */

    @Test
    public void UnitTest_setBroadcastProperties_4() throws Exception {
        int mode_modules = 1;
        int moduleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(moduleId))
                .thenThrow(IllegalArgumentException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);
        int[] methodParameterTypes = {RadioStandard.BAND_AM, RadioStandard.BAND_FM, RadioStandard.BAND_DAB};
        Method method = innerClass.getDeclaredMethod("setBroadcastProperties", int[].class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        //Invoke
        assertEquals(RadioCommon.STATUS_ERROR, (int) method.invoke(target, methodParameterTypes));
    }

    /*
     * UnitTest_setTunerProperties_1
     */

    @Test
    public void UnitTest_setTunerProperties_1() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);

        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        tunerPropertiesList.add(tunerProperties);

        Method method = innerClass.getDeclaredMethod("setTunerProperties", List.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        //Invoke
        assertEquals(RadioCommon.STATUS_OK, (int) method.invoke(target, tunerPropertiesList));
    }

    /*
     * UnitTest_setTunerProperties_2
     */

    @Test
    public void UnitTest_setTunerProperties_2() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);

        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        tunerPropertiesList.add(tunerProperties);

        Method method = innerClass.getDeclaredMethod("setTunerProperties", List.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            Field field_mModuleId = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            field_mModuleId.setAccessible(true);
            field_mModuleId.set(broadcastRadioService, 2);

            //Invoke
            assertEquals(RadioCommon.STATUS_UNSUPPORTED, (int) method.invoke(target, tunerPropertiesList));
        }
    }

    /*
     * UnitTest_setTunerProperties_3
     */

    @Test
    public void UnitTest_setTunerProperties_3() throws Exception {
        int mode_modules = 1;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);

        List<RadioManager.TunerProperties> tunerPropertiesList = null;

        Method method = innerClass.getDeclaredMethod("setTunerProperties", List.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        //Invoke
        assertEquals(RadioCommon.STATUS_BAD_VALUE, (int) method.invoke(target, tunerPropertiesList));
    }

    /*
     * UnitTest_setTunerProperties_4
     */

    @Test
    public void UnitTest_setTunerProperties_4() throws Exception {
        int mode_modules = 1;
        int moduleId = 0;

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.BroadcastRadioService$ServiceImpl");

        //Make an instance of BroadcastRadioService (after using Javassist)
        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService mMelcoHal =
                Mockito.mock( com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.BroadcastRadioService.class );

        Mockito.when(mMelcoHal.hasRadioTunerModule(moduleId))
                .thenThrow(IllegalArgumentException.class);

        Field field_mMelcoHal = broadcastRadioService.getClass().getDeclaredField("mMelcoHal");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(broadcastRadioService, mMelcoHal);


        //Get the target method object
        Class<?>[] constructorParameterTypes = new Class[]{BroadcastRadioService.class};
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);
        constructor.setAccessible(true);
        Object target = constructor.newInstance(broadcastRadioService);

        List<RadioManager.TunerProperties> tunerPropertiesList = new ArrayList<>();
        RadioManager.TunerProperties tunerProperties = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN);
        tunerPropertiesList.add(tunerProperties);

        Method method = innerClass.getDeclaredMethod("setTunerProperties", List.class);
        method.setAccessible(true);

        if (mode_modules > 0) {
            //Set sample ModuleProperties (optional)
            RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
            ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
            mModules.add(moduleProperties);
            Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
            field.setAccessible(true);
            field.set(broadcastRadioService, mModules);

            //Set ModuleId
            int mModuleId = 0;
            Field id_field = broadcastRadioService.getClass().getDeclaredField("mModuleId");
            id_field.setAccessible(true);
            id_field.set(broadcastRadioService, mModuleId);
        }

        //Invoke
        assertEquals(RadioCommon.STATUS_ERROR, (int) method.invoke(target, tunerPropertiesList));
    }

    /*
     * UnitTest_onAppStart_1
     */

    @Test
    public void UnitTest_onAppStart_1() {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        broadcastRadioService.onAppStart();
    }

    /*
     * UnitTest_onAppReStart_1
     */

    @Test
    public void UnitTest_onAppReStart_1() {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        broadcastRadioService.onAppRestart();
    }

    /*
     * UnitTest_onAppReStart_2
     */

    @Test
    public void UnitTest_onAppReStart_2() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        VehiclePowerManager vehiclePowerManager = new VehiclePowerManager();

        Field field = broadcastRadioService.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, vehiclePowerManager);

        broadcastRadioService.onAppRestart();
    }

    /*
     * UnitTest_onAppReStart_3
     */

    @Test
    public void UnitTest_onAppReStart_3() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        VehiclePowerManager vehiclePowerManager = mock(VehiclePowerManager.class);
        Mockito.when(vehiclePowerManager.stopComplete()).thenReturn(RadioCommon.STATUS_OK);

        Field field = broadcastRadioService.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, vehiclePowerManager);

        broadcastRadioService.onAppRestart();
    }

    /*
     * UnitTest_onAppResume_1
     */

    @Test
    public void UnitTest_onAppResume_1() {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        broadcastRadioService.onAppResume();
    }

    /*
     * UnitTest_onAppResume_2
     */

    @Test
    public void UnitTest_onAppResume_2() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        VehiclePowerManager vehiclePowerManager = new VehiclePowerManager();

        Field field = broadcastRadioService.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, vehiclePowerManager);

        broadcastRadioService.onAppResume();
    }

    /*
     * UnitTest_onAppResume_3
     */

    @Test
    public void UnitTest_onAppResume_3() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        VehiclePowerManager vehiclePowerManager = mock(VehiclePowerManager.class);
        Mockito.when(vehiclePowerManager.stopComplete()).thenReturn(RadioCommon.STATUS_OK);

        Field field = broadcastRadioService.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, vehiclePowerManager);

        broadcastRadioService.onAppResume();
    }

    /*
     * UnitTest_onAppStop_1
     */

    @Test
    public void UnitTest_onAppStop_1() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        VehiclePowerManager vehiclePowerManager = mock(VehiclePowerManager.class);
        Mockito.when(vehiclePowerManager.stopComplete()).thenReturn(RadioCommon.STATUS_OK);

        Field field = broadcastRadioService.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, vehiclePowerManager);
        broadcastRadioService.onAppStop();
    }

    /*
     * UnitTest_onAppStop_2
     */

    @Test
    public void UnitTest_onAppStop_2() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        VehiclePowerManager vehiclePowerManager = mock(VehiclePowerManager.class);
        Mockito.when(vehiclePowerManager.stopComplete()).thenReturn(RadioCommon.STATUS_BAD_VALUE);

        Field field = broadcastRadioService.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, vehiclePowerManager);
        broadcastRadioService.onAppStop();
    }

    /*
     * UnitTest_onAppStop_3
     */

    @Test
    public void UnitTest_onAppStop_3() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        VehiclePowerManager vehiclePowerManager = null;

        Field field = broadcastRadioService.getClass().getDeclaredField("mVehiclePowerManager");
        field.setAccessible(true);
        field.set(broadcastRadioService, vehiclePowerManager);
        broadcastRadioService.onAppStop();
    }

    /*
     * UnitTest_onRegistration_1
     */

    @Test
    public void UnitTest_onRegistration_1() throws Exception {
        String fqName = "";
        String serviceName = "";
        boolean preexisting = true;

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        broadcastRadioService.onRegistration(fqName, serviceName, preexisting);
    }

    /*
     * UnitTest_onRegistration_2
     */

    @Test
    public void UnitTest_onRegistration_2() throws Exception {
        String fqName = "";
        String serviceName = "";
        boolean preexisting = false;

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();
        broadcastRadioService.onRegistration(fqName, serviceName, preexisting);
    }

    /*
     * UnitTest_relaodRadioTunerModules_1
     */

    @Test
    public void UnitTest_relaodRadioTunerModules_1() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Method method = broadcastRadioService.getClass().getDeclaredMethod("relaodRadioTunerModules");
        method.setAccessible(true);

        method.invoke(broadcastRadioService);

    }

    /*
     * UnitTest_relaodRadioTunerModules_2
     */

    @Test
    public void UnitTest_relaodRadioTunerModules_2() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Method method = broadcastRadioService.getClass().getDeclaredMethod("relaodRadioTunerModules");
        method.setAccessible(true);

        Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(broadcastRadioService, null);

        method.invoke(broadcastRadioService);

    }

    /*
     * UnitTest_checkLoadedRadioTunerModules_1
     */

    @Test
    public void UnitTest_checkLoadedRadioTunerModules_1() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Method method = broadcastRadioService.getClass().getDeclaredMethod("checkLoadedRadioTunerModules");
        method.setAccessible(true);

        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();
        ArrayList<RadioManager.ModuleProperties> mModules = new ArrayList<>();
        mModules.add(moduleProperties);

        Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(broadcastRadioService, mModules);

        method.invoke(broadcastRadioService);

    }

    /*
     * UnitTest_checkLoadedRadioTunerModules_2
     */

    @Test
    public void UnitTest_checkLoadedRadioTunerModules_2() throws Exception {

        BroadcastRadioService broadcastRadioService = new BroadcastRadioService();

        Method method = broadcastRadioService.getClass().getDeclaredMethod("checkLoadedRadioTunerModules");
        method.setAccessible(true);

        Field field = broadcastRadioService.getClass().getDeclaredField("mModules");
        field.setAccessible(true);
        field.set(broadcastRadioService, null);

        method.invoke(broadcastRadioService);

    }

}