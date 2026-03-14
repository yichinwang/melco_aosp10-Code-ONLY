/*
@PrepareForTestの対象にIMelcoBroadcastRadio.classを加えるとLinkageErrorになる
* */

package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import org.mockito.Mock;
import org.mockito.Mockito;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogRadioTunerModule;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.IRadioCloseHandle;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITunerDiagCallback;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.hardware.broadcastradio.melco.V1_0.*;
import android.os.RemoteException;
import android.util.MutableInt;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@RunWith(RobolectricTestRunner.class)
//@RunWith(PowerMockRunner.class)
//@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@Config(sdk = 27)
// 注意：「android.hardware.broadcastradio.melco」をIgnoreしないこと(「android.*」全体のIgnoreは不可、必要に応じてパッケージごとにIgnoreする)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@PrepareForTest({IMelcoBroadcastRadio.class, Convert.class, LogUtil.class, CyclicLogRadioTunerModule.class, Bitmap.class, BitmapFactory.class,CyclicLogCommon.class})

public class RadioTunerModule_UnitTest {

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

    public IMelcoBroadcastRadio mIMelcoBroadcastRadio = new IMelcoBroadcastRadioStubForOpenSession();

    /*
     * UnitTest_RadioTunerModule_1
     */

    @Test
    public void UnitTest_RadioTunerModule_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        Field field = RadioTunerModule.class.getDeclaredField("mService");
        field.setAccessible(true);
        assertEquals(true, field.get(radioTunerModule) instanceof IMelcoBroadcastRadio);

    }

    /*
     * UnitTest_RadioTunerModule_2
     */

    @Test
    public void UnitTest_RadioTunerModule_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        Field field = RadioTunerModule.class.getDeclaredField("mProperties");
        field.setAccessible(true);
        assertEquals(true, field.get(radioTunerModule) instanceof RadioManager.ModuleProperties);

    }

    /*
     * UnitTest_tryLoadingRadioTunerModule_1
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_tryLoadingRadioTunerModule_1() throws Exception {

        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.propertiesFromHal(anyInt(), anyString(), any(), nullable(List.class), nullable(List.class) ,nullable(t_MeAmFmRegionConfig.class), nullable(List.class))).thenReturn(moduleProperties);
        PowerMockito.mockStatic(IMelcoBroadcastRadio.class);
        PowerMockito.when(IMelcoBroadcastRadio.getService(anyString())).thenReturn(mIMelcoBroadcastRadio);

        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(),anyString());
        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "tryLoadingRadioTunerModule", any());

        RadioTunerModule radioTunerModule = RadioTunerModule.tryLoadingRadioTunerModule(2, "android.hardware.broadcastradio.melco@1.0::IMelcoBroadcastRadio");
        assertEquals(true, (radioTunerModule != null));
    }

    /*
     * UnitTest_tryLoadingRadioTunerModule_2
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_tryLoadingRadioTunerModule_2() throws Exception {

        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.propertiesFromHal(anyInt(), anyString(), any(), nullable(List.class), nullable(List.class) ,nullable(t_MeAmFmRegionConfig.class), nullable(List.class))).thenReturn(moduleProperties);
        PowerMockito.mockStatic(IMelcoBroadcastRadio.class);
        PowerMockito.when(IMelcoBroadcastRadio.getService(anyString())).thenReturn(null);

        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(),anyString());
        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "tryLoadingRadioTunerModule", any());

        RadioTunerModule radioTunerModule = RadioTunerModule.tryLoadingRadioTunerModule(2, "android.hardware.broadcastradio.melco@1.0::IMelcoBroadcastRadio");
        assertEquals(true, (radioTunerModule == null));
    }

    /*
     * UnitTest_tryLoadingRadioTunerModule_3
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_tryLoadingRadioTunerModule_3() throws Exception {

        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.propertiesFromHal(anyInt(), anyString(), any(), nullable(List.class), nullable(List.class) ,nullable(t_MeAmFmRegionConfig.class), nullable(List.class))).thenReturn(moduleProperties);
        PowerMockito.mockStatic(IMelcoBroadcastRadio.class);
        PowerMockito.when(IMelcoBroadcastRadio.getService(anyString())).thenReturn(mIMelcoBroadcastRadio);

        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(),anyString());
        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "tryLoadingRadioTunerModule", any());

        RadioManager radioManager = Mockito.mock(RadioManager.class);
        Mockito.when(radioManager.setAnnouncementListener(any(), any(), any())).thenReturn(RadioCommon.STATUS_OK);


        RadioTunerModule radioTunerModule = RadioTunerModule.tryLoadingRadioTunerModule(2, "android.hardware.broadcastradio.melco@1.0::IMelcoBroadcastRadio");
        assertEquals(true, (radioTunerModule != null));
    }

    /*
     * UnitTest_tryLoadingRadioTunerModule_8
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_tryLoadingRadioTunerModule_8() throws Exception {
        String classname = "android.hardware.broadcastradio.melco@1.0::IMelcoBroadcastRadio";

        RadioManager.ModuleProperties moduleProperties = TestUtils.getSampleModuleProperties();

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.propertiesFromHal(anyInt(), anyString(), any(), nullable(List.class), nullable(List.class) ,nullable(t_MeAmFmRegionConfig.class), nullable(List.class))).thenReturn(moduleProperties);
        PowerMockito.mockStatic(IMelcoBroadcastRadio.class);
        PowerMockito.when(IMelcoBroadcastRadio.getService(anyString())).thenReturn(mIMelcoBroadcastRadio);

        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(),anyString());
        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "tryLoadingRadioTunerModule", any());

        // IMelcoBroadcastRadio.getService(fqName);

        Mockito.when(IMelcoBroadcastRadio.getService(classname))
                .thenThrow(RemoteException.class);

        RadioTunerModule radioTunerModule = RadioTunerModule.tryLoadingRadioTunerModule(2, classname);
        assertEquals(true, (radioTunerModule == null));
    }

    /*
     * UnitTest_openSession_1
     */

    @Test
    public void UnitTest_openSession_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openSession", any());

        //Call openSession
        ITunerCallback iTunerCallback = new ITunerCallbackStub();
        Tuner tuner = radioTunerModule.openSession(iTunerCallback);;
        assertEquals(true, (tuner != null));
    }

    /*
     * UnitTest_openSession_2
     */

    @Test
    public void UnitTest_openSession_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadioStubForOpenSession im = new IMelcoBroadcastRadioStubForOpenSession();
        im.setResult(e_MeResult.E_ME_INTERNAL_ERROR);

        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance((IMelcoBroadcastRadio)im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openSession", any());

        //Call openSession
        ITunerCallback iTunerCallback = new ITunerCallbackStub();
        Tuner tuner = radioTunerModule.openSession(iTunerCallback);;
        assertEquals(true, (tuner == null));
    }

    /*
     * UnitTest_openDiagSession_1
     */

    @Test
    public void UnitTest_openDiagSession_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openDiagSession", any());

        //Call openSession
        ITunerDiagCallback iTunerDiagCallback = new ITunerDiagCallbackStub();
        TunerDiag tunerDiag = radioTunerModule.openDiagSession(iTunerDiagCallback);;
        assertEquals(true, (tunerDiag != null));
    }

    /*
     * UnitTest_openDiagSession_2
     */

    @Test
    public void UnitTest_openDiagSession_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadioStubForOpenSession im = new IMelcoBroadcastRadioStubForOpenSession();

        im.setResult(e_MeResult.E_ME_INTERNAL_ERROR);

        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance((IMelcoBroadcastRadio)im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "openDiagSession", any());

        //Call openSession
        ITunerDiagCallback iTunerDiagCallback = new ITunerDiagCallbackStub();
        TunerDiag tunerDiag = radioTunerModule.openDiagSession(iTunerDiagCallback);;
        assertEquals(true, (tunerDiag == null));
    }

    /*
     * UnitTest_factoryReset_1
     */

    @Test
    public void UnitTest_factoryReset_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "factoryReset", anyByte());

        assertEquals(RadioCommon.STATUS_OK, radioTunerModule.factoryReset(RadioManager.RESET_TYPE_FACTORY));
    }

    /*
     * UnitTest_factoryReset_2
     */

    @Test
    public void UnitTest_factoryReset_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "factoryReset", anyByte());

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.UNSUPPORTED_OPERATION_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);


        assertEquals(RadioCommon.STATUS_UNSUPPORTED, radioTunerModule.factoryReset(RadioManager.RESET_TYPE_FACTORY));
    }

    /*
     * UnitTest_factoryReset_3
     */

    @Test
    public void UnitTest_factoryReset_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "factoryReset", anyByte());

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.RUNTIME_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);


        assertEquals(RadioCommon.STATUS_ERROR, radioTunerModule.factoryReset(RadioManager.RESET_TYPE_FACTORY));
    }

    /*
     * UnitTest_setAnnouncementListener_1
     */

    @Test
    public void UnitTest_setAnnouncementListener_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "registerAnnouncementListener", any(), any());

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        IRadioCloseHandle iRadioCloseHandle = radioTunerModule.setAnnouncementListener(enabledTypes, new IRadioAnnouncementListenerStub());
        assertEquals(true, iRadioCloseHandle instanceof IRadioCloseHandle);
    }

    /*
     * UnitTest_getAnnouncementType_1
     */

    @Test
    public void UnitTest_getAnnouncementType_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "getAnnouncementType");

        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        int[] testEnabledTypes = radioTunerModule.getAnnouncementType();
        assertEquals(enabledTypes[0], testEnabledTypes[0]);
    }

    /*
     * UnitTest_getAnnouncementType_2
     */

    @Test
    public void UnitTest_getAnnouncementType_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        PowerMockito.spy(CyclicLogRadioTunerModule.class);
        PowerMockito.doNothing().when(CyclicLogRadioTunerModule.class, "getAnnouncementType");


        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.REMOTE_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);



        int[] enabledTypes = {RadioAnnouncement.TYPE_RDS_PTY_ALARM};
        int[] testEnabledTypes = radioTunerModule.getAnnouncementType();
        assertEquals(0, testEnabledTypes.length);
    }

    /*
     * UnitTest_getProperties_1
     */

    @Test
    public void UnitTest_getProperties_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        assertEquals(radioTunerModule.mProperties, radioTunerModule.getProperties());
    }

    /*
     * UnitTest_getImage_1
     */

    @Test
    public void UnitTest_getImage_1() throws Exception {

        int id = 1;
        byte[] rawImage = {1};

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        PowerMockito.mockStatic(BitmapFactory.class);
        PowerMockito.when(BitmapFactory.decodeByteArray(rawImage, 0, rawImage.length)).thenReturn(bitmap);
        Bitmap testBitmap = radioTunerModule.getImage(id);

        assertEquals(true, testBitmap instanceof Bitmap);
    }

    /*
     * UnitTest_getImage_2
     */

    @Test
    public void UnitTest_getImage_2() throws Exception {

        int id = 2;
        byte[] rawImage = {2};

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        PowerMockito.mockStatic(BitmapFactory.class);
        PowerMockito.when(BitmapFactory.decodeByteArray(rawImage, 0, rawImage.length)).thenReturn(bitmap);
        Bitmap testBitmap = radioTunerModule.getImage(id);

        assertEquals(null, testBitmap);
    }

    /*
     * UnitTest_getImage_3
     */

    @Test
    public void UnitTest_getImage_3() throws Exception {

        int id = 0;
        byte[] rawImage = {1};

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        PowerMockito.mockStatic(BitmapFactory.class);
        PowerMockito.when(BitmapFactory.decodeByteArray(rawImage, 0, rawImage.length)).thenReturn(bitmap);
        Bitmap testBitmap = radioTunerModule.getImage(id);

        assertEquals(null, testBitmap);
    }

    /*
     * UnitTest_setBroadcastProperties_1
     */

    @Test
    public void UnitTest_setBroadcastProperties_1() throws Exception {

        int[] enabledBandTypes = {RadioStandard.BAND_FM, RadioStandard.BAND_AM, RadioStandard.BAND_DAB};
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        assertEquals(RadioCommon.STATUS_OK, radioTunerModule.setBroadcastProperties(enabledBandTypes));
    }

    /*
     * UnitTest_setBroadcastProperties_2
     */

    @Test
    public void UnitTest_setBroadcastProperties_2() throws Exception {

        int[] enabledBandTypes = {RadioStandard.BAND_FM, RadioStandard.BAND_AM, RadioStandard.BAND_DAB};
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.UNSUPPORTED_OPERATION_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, radioTunerModule.setBroadcastProperties(enabledBandTypes));
    }

    /*
     * UnitTest_setBroadcastProperties_3
     */

    @Test
    public void UnitTest_setBroadcastProperties_3() throws Exception {

        int[] enabledBandTypes = {RadioStandard.BAND_FM, RadioStandard.BAND_AM, RadioStandard.BAND_DAB};
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.RUNTIME_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);

        assertEquals(RadioCommon.STATUS_ERROR, radioTunerModule.setBroadcastProperties(enabledBandTypes));
    }

    /*
     * UnitTest_setTunerProperties_1
     */

    @Test
    public void UnitTest_setTunerProperties_1() throws Exception {

        RadioManager.TunerProperties tunerPropertiesAm = new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN);
        RadioManager.TunerProperties tunerPropertiesFm = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB);
        List<RadioManager.TunerProperties> properties = new ArrayList<>();
        properties.add(tunerPropertiesAm);
        properties.add(tunerPropertiesFm);

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        assertEquals(RadioCommon.STATUS_OK, radioTunerModule.setTunerProperties(properties));
    }

    /*
     * UnitTest_setTunerProperties_2
     */

    @Test
    public void UnitTest_setTunerProperties_2() throws Exception {

        RadioManager.TunerProperties tunerPropertiesAm = new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN);
        RadioManager.TunerProperties tunerPropertiesFm = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB);
        List<RadioManager.TunerProperties> properties = new ArrayList<>();
        properties.add(tunerPropertiesAm);
        properties.add(tunerPropertiesFm);

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.UNSUPPORTED_OPERATION_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, radioTunerModule.setTunerProperties(properties));
    }

    /*
     * UnitTest_setTunerProperties_3
     */

    @Test
    public void UnitTest_setTunerProperties_3() throws Exception {

        RadioManager.TunerProperties tunerPropertiesAm = new RadioManager.TunerProperties(RadioStandard.BAND_AM, RadioCommon.TUNER_TYPE_MAIN);
        RadioManager.TunerProperties tunerPropertiesFm = new RadioManager.TunerProperties(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_SUB);
        List<RadioManager.TunerProperties> properties = new ArrayList<>();
        properties.add(tunerPropertiesAm);
        properties.add(tunerPropertiesFm);

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.RUNTIME_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);

        assertEquals(RadioCommon.STATUS_ERROR, radioTunerModule.setTunerProperties(properties));
    }

    /*
     * UnitTest_getImage_4
     */

    @Test
    public void UnitTest_getImage_4() throws Exception {

        int id = 2;
        byte[] rawImage = {2};

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.OUT_OF_MEMORY_ERROR);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);

        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        PowerMockito.mockStatic(BitmapFactory.class);
        PowerMockito.when(BitmapFactory.decodeByteArray(rawImage, 0, rawImage.length)).thenReturn(bitmap);
        Bitmap testBitmap = radioTunerModule.getImage(id);

        assertEquals(null, testBitmap);
    }

    /*
     * UnitTest_getImage_5
     */

    @Test
    public void UnitTest_getImage_5() throws Exception {

        int id = 2;
        byte[] rawImage = {2};

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ModuleProperties mp = TestUtils.getSampleModuleProperties();
        IMelcoBroadcastRadio im = new IMelcoBroadcastRadioStubForOpenSession();
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(im, mp);

        IMelcoBroadcastRadioStub iMelcoBroadcastRadioStub = new IMelcoBroadcastRadioStub();
        iMelcoBroadcastRadioStub.setException(IMelcoBroadcastRadioStub.REMOTE_EXCEPTION);

        Field field_mMelcoHal = radioTunerModule.getClass().getDeclaredField("mService");
        field_mMelcoHal.setAccessible(true);
        field_mMelcoHal.set(radioTunerModule, iMelcoBroadcastRadioStub);

        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        PowerMockito.mockStatic(BitmapFactory.class);
        PowerMockito.when(BitmapFactory.decodeByteArray(rawImage, 0, rawImage.length)).thenReturn(bitmap);
        Bitmap testBitmap = radioTunerModule.getImage(id);

        assertEquals(null, testBitmap);
    }


    public static class IMelcoBroadcastRadioStubForOpenSession extends IMelcoBroadcastRadioStub {

        private int mResult = e_MeResult.E_ME_OK;
        public void setResult(int result){
            mResult = result;
        }

        @Override
        public void openSession(IMelcoTunerCallback iMelcoTunerCallback, openSessionCallback osCallback) throws RemoteException {
            osCallback.onValues(mResult, new IMelcoTunerSessionStub());
        }

        @Override
        public void openDiagSession(IMelcoTunerDiagCallback iMelcoTunerDiagCallback, IMelcoBroadcastRadio.openDiagSessionCallback openDiagSessionCallback) throws RemoteException {
            openDiagSessionCallback.onValues(mResult, new IMelcoTunerDiagStub());
        }

        @Override
        public void registerAnnouncementListener(ArrayList<Byte> arrayList, IMelcoAnnouncementListener iMelcoAnnouncementListener, IMelcoBroadcastRadio.registerAnnouncementListenerCallback registerAnnouncementListenerCallback) throws RemoteException {
            registerAnnouncementListenerCallback.onValues(mResult, new IMelcoCloseHandleStub());
        }

        @Override
        public ArrayList<Byte> getAnnouncementType() throws RemoteException {
            ArrayList<Byte> enabledTypes = new ArrayList<>();
            enabledTypes.add(e_MeAnnouncementType.E_ME_RDS_EMERGENCY);
            return enabledTypes;
        }

        @Override
        public ArrayList<Byte> getImage(int i) throws RemoteException {

            ArrayList<Byte> rawImage = new ArrayList<>();

            if (i == 1) {
                Byte bit = 1;
                rawImage.add(bit);
                return rawImage;
            } else if(i == 2) {
                return null;
            }
            return rawImage;
        }

        @Override
        public void getAmFmRegionConfig(boolean b, IMelcoBroadcastRadio.getAmFmRegionConfigCallback getAmFmRegionConfigCallback) throws RemoteException {

            getAmFmRegionConfigCallback.onValues(mResult, null);
        }
    }
}
