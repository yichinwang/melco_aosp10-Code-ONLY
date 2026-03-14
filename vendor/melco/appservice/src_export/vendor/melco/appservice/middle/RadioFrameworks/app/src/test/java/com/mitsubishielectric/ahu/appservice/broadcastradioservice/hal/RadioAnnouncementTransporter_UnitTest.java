package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import static com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.Convert.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.when;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.Ignore;
import org.mockito.Mockito;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.ParcelTest.ShadowParcelService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogRadioAnnouncementTransporter;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTuner;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTunerDiag;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioAnnouncementListener;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;

import android.graphics.Bitmap;
import android.hardware.broadcastradio.melco.V1_0.*;
import android.os.RemoteException;
import android.util.MutableInt;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.StationList;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Convert.class, IMelcoTunerSession.class, android.os.Bundle.class,  LogUtil.class, RadioTunerModule.class, Bitmap.class, CyclicLogTuner.class, CyclicLogCommon.class, CyclicLogRadioAnnouncementTransporter.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27, shadows = {ShadowParcelService.class})

public class RadioAnnouncementTransporter_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() throws Exception {

        //ログ出力でエラーが発生するのでMockでログを出力を停止している
        PowerMockito.spy(CyclicLogCommon.class);
        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.spy(LogUtil.FwLog.class);
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiEndCommunication", anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiResult", anyInt(), anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt(), anyInt());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "d", anyInt(), any());

    }

    /*
     * UnitTest_onAnnouncementUpdated_1
     */

    @Test
    public void UnitTest_onAnnouncementUpdated_1() throws Exception {

        List<RadioAnnouncement> radioAnnouncement = new ArrayList<RadioAnnouncement>();

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);

        Class<?>[] constructorParameterTypes = new Class[]{RadioAnnouncementTransporter.class};
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.RadioAnnouncementTransporter$AnnouncementWatcher");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);

        constructor.setAccessible(true);
        Object target = constructor.newInstance(radioAnnouncementTransporter);



        Method method = innerClass.getDeclaredMethod("onAnnouncementUpdated", List.class);
        method.setAccessible(true);
        method.invoke(target, radioAnnouncement);
    }

    /*
     * UnitTest_binderDied_1
     */

    @Test
    public void UnitTest_binderDied_1() throws Exception {

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);

        Class<?>[] constructorParameterTypes = new Class[]{RadioAnnouncementTransporter.class};
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.RadioAnnouncementTransporter$DeathRecipient");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);

        constructor.setAccessible(true);
        Object target = constructor.newInstance(radioAnnouncementTransporter);

        Method method = innerClass.getDeclaredMethod("binderDied");
        method.setAccessible(true);
        method.invoke(target);
    }

    /*
     * UnitTest_binderDied_2
     */

    @Test
    @Ignore("RemoteException発生できなかったため保留")
    public void UnitTest_binderDied_2() throws Exception {

//        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
//        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);

        IRadioAnnouncementListener iRadioAnnouncementListener = Mockito.mock( IRadioAnnouncementListenerStub.class );

        Mockito.when(iRadioAnnouncementListener.asBinder())
                .thenThrow(RemoteException.class);

        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);

        Class<?>[] constructorParameterTypes = new Class[]{RadioAnnouncementTransporter.class};
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.RadioAnnouncementTransporter$DeathRecipient");

        Constructor<?> constructor = innerClass.getDeclaredConstructor(constructorParameterTypes);

        constructor.setAccessible(true);
        Object target = constructor.newInstance(radioAnnouncementTransporter);

        Method method = innerClass.getDeclaredMethod("binderDied");
        method.setAccessible(true);
        method.invoke(target);
    }

    /*
     * UnitTest_onAnnouncementUpdated_1
     */

    @Test
    public void UnitTest_onAnnouncementUpdatede_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        radioAnnouncementTransporter.watchRadioTunerModule(radioTunerModule, enabledTypes);

        Method method = RadioAnnouncementTransporter.class.getDeclaredMethod("onAnnouncementUpdated");
        method.setAccessible(true);
        method.invoke(radioAnnouncementTransporter);

    }

    /*
     * UnitTest_onAnnouncementUpdated_2
     */

    @Test
    public void UnitTest_onAnnouncementUpdatede_2() throws Exception {

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);

        Field field = radioAnnouncementTransporter.getClass().getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(radioAnnouncementTransporter, true);

        Method method = RadioAnnouncementTransporter.class.getDeclaredMethod("onAnnouncementUpdated");
        method.setAccessible(true);
        method.invoke(radioAnnouncementTransporter);

    }

    /*
     * UnitTest_watchRadioTunerModule_1
     */

    @Test
    public void UnitTest_watchRadioTunerModule_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        radioAnnouncementTransporter.watchRadioTunerModule(radioTunerModule, enabledTypes);

    }

    /*
     * UnitTest_watchRadioTunerModule_2
     */

    @Test
    public void UnitTest_watchRadioTunerModule_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};

        Field field = radioAnnouncementTransporter.getClass().getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(radioAnnouncementTransporter, true);

        boolean result = false;
        try {
            radioAnnouncementTransporter.watchRadioTunerModule(radioTunerModule, enabledTypes);
        } catch (IllegalStateException e){
            result = true;
        }
        assertEquals(true, result);

    }

    /*
     * UnitTest_watchRadioTunerModule_3
     */

    @Test
    public void UnitTest_watchRadioTunerModule_3() throws Exception {

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};

        RadioTunerModule radioTunerModule =
                Mockito.mock( RadioTunerModule.class );

        Mockito.when(radioTunerModule.getProperties()).thenThrow(RemoteException.class);

        radioAnnouncementTransporter.watchRadioTunerModule(radioTunerModule, enabledTypes);

    }

    /*
     * UnitTest_close_1
     */

    @Test
    public void UnitTest_close_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new RadioTunerModule_UnitTest.IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);
        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        radioAnnouncementTransporter.watchRadioTunerModule(radioTunerModule, enabledTypes);

        radioAnnouncementTransporter.close();

    }

    /*
     * UnitTest_close_2
     */

    @Test
    public void UnitTest_close_2() throws Exception {

        IRadioAnnouncementListener iRadioAnnouncementListener = new IRadioAnnouncementListenerStub();
        RadioAnnouncementTransporter radioAnnouncementTransporter = new RadioAnnouncementTransporter(iRadioAnnouncementListener);

        Field field = radioAnnouncementTransporter.getClass().getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(radioAnnouncementTransporter, true);

        radioAnnouncementTransporter.close();

    }

}
