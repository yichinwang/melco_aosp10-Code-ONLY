package com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal;

import static com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.Convert.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.verifyNew;
import static org.powermock.api.mockito.PowerMockito.when;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.Assert;
import org.junit.Before;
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

import com.ParcelTest.ShadowParcelService;
import com.mitsubishielectric.ahu.appservice.broadcastradioservice.hal.proxy.logdog.CyclicLogTunerDiag;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;

import android.hardware.broadcastradio.melco.V1_0.*;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.StationList;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.CyclicLogCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;
import com.test.TestUtils;
import static org.mockito.ArgumentMatchers.*;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({Convert.class, IMelcoTunerSession.class, android.os.Bundle.class, LogUtil.class, CyclicLogTunerDiag.class, CyclicLogCommon.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27, shadows = {ShadowParcelService.class})

public class TunerDiag_UnitTest {

    @Rule
    public PowerMockRule rule = new PowerMockRule();

    @Before
    public void setup() throws Exception {

        //ログ出力でエラーが発生するのでMockでログを出力を停止している
        PowerMockito.spy(CyclicLogCommon.class);
        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.spy(LogUtil.FwLog.class);
        PowerMockito.spy(CyclicLogTunerDiag.class);
//        PowerMockito.mockStatic(Convert.class);
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiEndCommunication", anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiResult", anyInt(), anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt(), anyInt());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "d", anyInt(), any());
    }

    /*
     * UnitTest_TunerDiag_1
     */

    @Test
    public void UnitTest_TunerDiag_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //Make Tuner instance
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mModule");
        field.setAccessible(true);
        assertEquals(radioTunerModule, field.get(tunerDiag));
    }

    /*
     * UnitTest_TunerDiag_2
     */

    @Test
    public void UnitTest_TunerDiag_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //Make Tuner instance
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mHwSession");
        field.setAccessible(true);
        assertEquals(melcoTunerDiagStub, field.get(tunerDiag));
    }

    /*
     * UnitTest_TunerDiag_3
     */

    @Test
    public void UnitTest_TunerDiag_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //Make Tuner instance
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        assertEquals(tunerDiagCallback, field.get(tunerDiag));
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

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tunerDiag, true);
        tunerDiag.close();
    }

    /*
     * UnitTest_close_2
     */

    @Test
    public void UnitTest_close_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "close");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tunerDiag, false);
        tunerDiag.close();

        assertEquals(true, field.get(tunerDiag));
    }

    /*
     * UnitTest_close_3
     */

    @Test
    public void UnitTest_close_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tunerDiag,false);
        boolean result = false;
        try {
            tunerDiag.close();
        }
        catch (RemoteException e){
            result = true;
        }
        assertEquals(true,result);

    }

    /*
     * UnitTest_isClosed_1
     */

    @Test
    public void UnitTest_isClosed_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "isClosed", any(boolean.class));

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        assertEquals(false, tunerDiag.isClosed());
    }

    /*
     * UnitTest_startDiagEngineeringMode_1
     */

    @Test
    public void UnitTest_startDiagEngineeringMode_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "startDiagEngineeringMode", any(byte.class));

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.startDiagEngineeringMode(RadioManager.DIAG_MODE_OFF));
    }

    /*
     * UnitTest_startDiagEngineeringMode_2
     */

    @Test
    public void UnitTest_startDiagEngineeringMode_2() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "startDiagEngineeringMode", any(byte.class));
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.startDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE));
    }

    /*
     * UnitTest_startDiagEngineeringMode_3
     */

    @Test
    public void UnitTest_startDiagEngineeringMode_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "startDiagEngineeringMode", any(byte.class));

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tunerDiag.startDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE));
    }

    /*
     * UnitTest_endDiagEngineeringMode_1
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.endDiagEngineeringMode(RadioManager.DIAG_MODE_OFF));
    }

    /*
     * UnitTest_endDiagEngineeringMode_2
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, tunerDiag.endDiagEngineeringMode(RadioManager.DIAG_MODE_DEALERMODE));
    }

    /*
     * UnitTest_endDiagEngineeringMode_3
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_3() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "endDiagEngineeringMode", any(int.class));
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.endDiagEngineeringMode(RadioManager.DIAG_MODE_ENGINEERINGMODE));
    }

    /*
     * UnitTest_endDiagEngineeringMode_4
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_4() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "endDiagEngineeringMode", any(int.class));
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_FIRMWAREUPDATE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.endDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE));
    }

    /*
     * UnitTest_getSignalQualityFm_1
     */

    @Test
    public void UnitTest_getSignalQualityFm_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getSignalQualityFm");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagFmSignalQuality> diagFmSignalQualityList = tunerDiag.getSignalQualityFm();
        assertEquals(true, diagFmSignalQualityList != null);
    }

    /*
     * UnitTest_getSignalQualityFm_2
     */

    @Test
    public void UnitTest_getSignalQualityFm_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStubForUnitTest melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStubForUnitTest.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getSignalQualityFm");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagFmSignalQuality> diagFmSignalQualityList = tunerDiag.getSignalQualityFm();
        assertEquals(Collections.emptyList(), diagFmSignalQualityList);
    }

    /*
     * UnitTest_getSignalQualityAm_1
     */

    @Test
    public void UnitTest_getSignalQualityAm_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getSignalQualityAm");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagAmSignalQuality> diagAmSignalQualityList = tunerDiag.getSignalQualityAm();
        assertEquals(true, diagAmSignalQualityList != null);
    }

    /*
     * UnitTest_getSignalQualityAm_2
     */

    @Test
    public void UnitTest_getSignalQualityAm_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStubForUnitTest melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStubForUnitTest.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getSignalQualityAm");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagAmSignalQuality> diagAmSignalQualityList = tunerDiag.getSignalQualityAm();
        assertEquals(Collections.emptyList(), diagAmSignalQualityList);
    }

    /*
     * UnitTest_getAntennaStatus_1
     */

    @Test
    public void UnitTest_getAntennaStatus_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getAntennaStatus");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagAntennaStatus> diagAntennaStatusList = tunerDiag.getAntennaStatus();
        assertEquals(true, diagAntennaStatusList != null);
    }

    /*
     * UnitTest_getAntennaStatus_2
     */

    @Test
    public void UnitTest_getAntennaStatus_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStubForUnitTest melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStubForUnitTest.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getAntennaStatus");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagAntennaStatus> diagAntennaStatusList = tunerDiag.getAntennaStatus();
        assertEquals(Collections.emptyList(), diagAntennaStatusList);
    }

    /*
     * UnitTest_getRadioHistoricalData_1
     */

    @Test
    public void UnitTest_getRadioHistoricalData_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getRadioHistoricalData");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagHistoricalData> diagAntennaStatusList = tunerDiag.getRadioHistoricalData();
        assertEquals(true, diagAntennaStatusList != null);
    }

    /*
     * UnitTest_getRadioHistoricalData_2
     */

    @Test
    public void UnitTest_getRadioHistoricalData_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStubForUnitTest.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getRadioHistoricalData");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagHistoricalData> diagAntennaStatusList = tunerDiag.getRadioHistoricalData();
        assertEquals(Collections.emptyList(), diagAntennaStatusList);
    }

    /*
     * UnitTest_tune_1
     */

    @Test
    public void UnitTest_tune_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.tune(selector, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
    }

    /*
     * UnitTest_tune_2
     */

    @Test
    public void UnitTest_tune_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tunerDiag.tune(selector, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
    }

    /*
     * UnitTest_seek_1
     */

    @Test
    public void UnitTest_seek_1() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.seek(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_UP, false));
    }

    /*
     * UnitTest_seek_2
     */

    @Test
    public void UnitTest_seek_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tunerDiag.seek(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_UP, false));
    }

    /*
     * UnitTest_step_1
     */

    @Test
    public void UnitTest_step_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.step(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_UP, false));
    }

    /*
     * UnitTest_step_2
     */

    @Test
    public void UnitTest_step_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tunerDiag.step(RadioStandard.BAND_FM, RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_UP, false));
    }

    /*
     * UnitTest_cancel_1
     */

    @Test
    public void UnitTest_cancel_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancel_2
     */

    @Test
    public void UnitTest_cancel_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, tunerDiag.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancel_3
     */

    @Test
    public void UnitTest_cancel_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tunerDiag.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_setBand_1
     */

    @Test
    public void UnitTest_setBand_1() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "setBand", any(int.class));
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.setBand(RadioStandard.BAND_FM));
    }

    /*
     * UnitTest_setBand_2
     */

    @Test
    public void UnitTest_setBand_2() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "setBand", any(int.class));
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tunerDiag.setBand(RadioStandard.BAND_FM));
    }

    /*
     * UnitTest_getProgramInformation_1
     */

    @Test
    public void UnitTest_getProgramInformation_1() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getProgramInformation");
        PowerMockito.when(Convert.programInfoFromHal(t_meProgramInfo)).thenReturn(programInfo);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        RadioManager.ProgramInfo programInfoTest = tunerDiag.getProgramInformation();
        assertEquals(true, programInfoTest != null);
    }

    /*
     * UnitTest_getProgramInformation_2
     */

    @Test
    public void UnitTest_getProgramInformation_2() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getProgramInformation");
        PowerMockito.when(Convert.programInfoFromHal(t_meProgramInfo)).thenReturn(programInfo);

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        RadioManager.ProgramInfo programInfoTest = tunerDiag.getProgramInformation();
        assertEquals(true, programInfoTest == null);
    }

    /*
     * UnitTest_writeDevice_1
     */

    @Test
    public void UnitTest_writeDevice_1() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "writeDevice", anyInt(),any(String.class));

        int length = 5;
        String writeData = "Test";
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_OK, tunerDiag.writeDevice(length, writeData));
    }

    /*
     * UnitTest_writeDevice_2
     */

    @Test
    public void UnitTest_writeDevice_2() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "writeDevice", anyInt(),any(String.class));

        int length = 5;
        String writeData = "Test";
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tunerDiag.writeDevice(length, writeData));
    }

    /*
     * UnitTest_readDevice_1
     */

    @Test
    public void UnitTest_readDevice_1() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        int length = 5;
        String readData = "Test";
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);
        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData(RadioCommon.STATUS_OK, length, readData);

        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "readDevice", anyInt(),any(String.class));
        PowerMockito.when(Convert.deviceReadDataFromHal(e_MeResult.E_ME_OK, length, readData)).thenReturn(deviceReadData);


        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        RadioManager.DeviceReadData deviceReadDataTest = tunerDiag.readDevice(length, readData);

        assertEquals(true, deviceReadDataTest != null);
    }

    /*
     * UnitTest_readDevice_2
     */

    @Test
    public void UnitTest_readDevice_2() throws Exception {

        PowerMockito.mockStatic(Convert.class);
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        int length = 0;
        String readData = "Test";
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);
        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData(RadioCommon.STATUS_OK, length, readData);

        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "readDevice", anyInt(),any(String.class));
        PowerMockito.when(Convert.deviceReadDataFromHal(e_MeResult.E_ME_OK, length, readData)).thenReturn(deviceReadData);


        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        RadioManager.DeviceReadData deviceReadDataTest = tunerDiag.readDevice(length, readData);

        assertEquals(true, deviceReadDataTest == null);
    }

    /*
     * UnitTest_readDevice_3
     */

    @Test
    public void UnitTest_readDevice_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        int length = 5;
        String readData = "Test";
        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);
        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData(RadioCommon.STATUS_OK, length, readData);

        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "readDevice", anyInt(),any(String.class));


        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        RadioManager.DeviceReadData deviceReadDataTest = tunerDiag.readDevice(length, readData);

        assertEquals(true, deviceReadDataTest == null);
    }

    /*
     * UnitTest_checkNotUsedDiagMode_1
     */

    @Test(expected = IllegalStateException.class)
    public void UnitTest_checkNotUsedDiagMode_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        try {
            Method method = TunerDiag.class.getDeclaredMethod("checkNotUsedDiagMode");
            method.setAccessible(true);
            method.invoke(tunerDiag);

        }catch (InvocationTargetException e){
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalStateException) {
                throw (IllegalStateException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_checkNotUsedDiagMode_2
     */

    @Test
    public void UnitTest_checkNotUsedDiagMode_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_OFF);

        Method method = TunerDiag.class.getDeclaredMethod("checkNotUsedDiagMode");
        method.setAccessible(true);
        method.invoke(tunerDiag);
    }

    /*
     * UnitTest_checkUsedDiagMode_1
     */

    @Test(expected = IllegalStateException.class)
    public void UnitTest_checkUsedDiagMode_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_OFF);

        try {
            Method method = TunerDiag.class.getDeclaredMethod("checkUsedDiagMode");
            method.setAccessible(true);
            method.invoke(tunerDiag);

        }catch (InvocationTargetException e){
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalStateException) {
                throw (IllegalStateException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_checkUsedDiagMode_2
     */

    @Test
    public void UnitTest_checkUsedDiagMode_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mMode");
        field.setAccessible(true);
        field.set(tunerDiag, RadioManager.DIAG_MODE_ENGINEERINGMODE);

        try {
            Method method = TunerDiag.class.getDeclaredMethod("checkUsedDiagMode");
            method.setAccessible(true);
            method.invoke(tunerDiag);

        }catch (InvocationTargetException e){
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalStateException) {
                throw (IllegalStateException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_checkClosed_1
     */

    @Test(expected = IllegalStateException.class)
    public void UnitTest_checkClosed_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tunerDiag, true);

        try {
            Method method = TunerDiag.class.getDeclaredMethod("checkClosed");
            method.setAccessible(true);
            method.invoke(tunerDiag);

        }catch (InvocationTargetException e){
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalStateException) {
                throw (IllegalStateException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_checkClosed_2
     */

    @Test
    public void UnitTest_checkClosed_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStub();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        Field field = TunerDiag.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tunerDiag, false);

        try {
            Method method = TunerDiag.class.getDeclaredMethod("checkClosed");
            method.setAccessible(true);
            method.invoke(tunerDiag);

        }catch (InvocationTargetException e){
            //TODO: handle exception
            final Throwable throwable = e.getCause();
            if (throwable instanceof IllegalStateException) {
                throw (IllegalStateException) throwable;
            } else {
                Assert.fail();
            }
        }
    }

    /*
     * UnitTest_getSignalQualityDab_1
     */

    @Test
    public void UnitTest_getSignalQualityDab_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getSignalQualityDab");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagDabSignalQuality> diagDabSignalQualityList = tunerDiag.getSignalQualityDab();
        assertEquals(true, diagDabSignalQualityList != null);
    }

    /*
     * UnitTest_getSignalQualityDab_2
     */

    @Test
    public void UnitTest_getSignalQualityDab_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStubForUnitTest melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStubForUnitTest.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTunerDiag.class, "getSignalQualityDab");

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.DiagDabSignalQuality> diagDabSignalQualityList = tunerDiag.getSignalQualityDab();
        assertEquals(Collections.emptyList(), diagDabSignalQualityList);
    }

    /*
     * UnitTest_getTunerUseState_1
     */

    @Test
    public void UnitTest_getTunerUseState_1() throws Exception {
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.TunerUseStatus> TunerUseStateList = tunerDiag.getTunerUseState();
        assertEquals(true, TunerUseStateList != null);
    }

    /*
     * UnitTest_getTunerUseState_2
     */

    @Test
    public void UnitTest_getTunerUseState_2() throws Exception {
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStubForUnitTest.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<RadioManager.TunerUseStatus> TunerUseStateList = tunerDiag.getTunerUseState();
        assertEquals(Collections.emptyList(), TunerUseStateList);
    }

    /*
     * UnitTest_getVendorStatus_1
     */

    @Test
    public void UnitTest_getVendorStatus_1() throws Exception {
        final int VENDOR_STATUS = 1;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<String> VendorStatusList = tunerDiag.getVendorStatus(VENDOR_STATUS);
        assertEquals("vendorStatus", VendorStatusList.get(0));
    }

    /*
     * UnitTest_getVendorStatus_2
     */

    @Test
    public void UnitTest_getVendorStatus_2() throws Exception {
        final int VENDOR_STATUS = 1;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerDiagStub melcoTunerDiagStub = new IMelcoTunerDiagStubForUnitTest();
        melcoTunerDiagStub.setException(IMelcoTunerDiagStubForUnitTest.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        TunerDiagCallback tunerDiagCallback = new TunerDiagCallback(new ITunerDiagCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerDiag tunerDiag = new TunerDiag(radioTunerModule, melcoTunerDiagStub, tunerDiagCallback);

        List<String> VendorStatusList = tunerDiag.getVendorStatus(VENDOR_STATUS);
        ;
        assertEquals(Collections.emptyList(), VendorStatusList);
    }

    public class IMelcoTunerDiagStubForUnitTest extends IMelcoTunerDiagStub {
        public static final int EXCEPTION_CODE_NON_EXCEPTION = 0;
        public static final int EXCEPTION_CODE_REMOTE_EXCEPTION = 1;
        public static final int EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION = 2;
        public static final int EXCEPTION_CODE_RUNTIME_EXCEPTION = 3;
        private int mException = EXCEPTION_CODE_NON_EXCEPTION;

        public void setException(int mException) {
            this.mException = mException;
        }
        @Override
        public void getSignalQualityFM(getSignalQualityFMCallback getSignalQualityFMCallback) throws RemoteException {

            t_MeFMSignalQuality t_meFMSignalQuality = new t_MeFMSignalQuality();
            ArrayList<t_MeFMSignalQuality> t_meFMSignalQualities = new ArrayList<>();
            t_meFMSignalQualities.add(t_meFMSignalQuality);


            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                getSignalQualityFMCallback.onValues(e_MeResult.E_ME_UNKNOWN_ERROR, t_meFMSignalQualities);
            }
            else {
                getSignalQualityFMCallback.onValues(e_MeResult.E_ME_OK, t_meFMSignalQualities);
            }
        }

        @Override
        public void getSignalQualityAM(getSignalQualityAMCallback getSignalQualityAMCallback) throws RemoteException {

            t_MeAMSignalQuality t_meAMSignalQuality = new t_MeAMSignalQuality();
            ArrayList<t_MeAMSignalQuality> t_meAMSignalQualities = new ArrayList<>();
            t_meAMSignalQualities.add(t_meAMSignalQuality);

            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                getSignalQualityAMCallback.onValues(e_MeResult.E_ME_UNKNOWN_ERROR, t_meAMSignalQualities);
            }
            else {
                getSignalQualityAMCallback.onValues(e_MeResult.E_ME_OK, t_meAMSignalQualities);
            }
        }

        @Override
        public void getSignalQualityDAB(getSignalQualityDABCallback getSignalQualityDABCallback) throws RemoteException {

            t_MeDABSignalQuality t_meDABSignalQuality = new t_MeDABSignalQuality();
            ArrayList<t_MeDABSignalQuality> t_meDABSignalQualities = new ArrayList<>();
            t_meDABSignalQualities.add(t_meDABSignalQuality);

            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                getSignalQualityDABCallback.onValues(e_MeResult.E_ME_UNKNOWN_ERROR, t_meDABSignalQualities);
            }
            else {
                getSignalQualityDABCallback.onValues(e_MeResult.E_ME_OK, t_meDABSignalQualities);
            }
        }

        @Override
        public void getAntennaStatus(getAntennaStatusCallback getAntennaStatusCallback) throws RemoteException {

            t_MeAntennaStatus t_meAntennaStatus = new t_MeAntennaStatus();
            ArrayList<t_MeAntennaStatus> t_meAntennaStatuses = new ArrayList<>();
            t_meAntennaStatuses.add(t_meAntennaStatus);

            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                getAntennaStatusCallback.onValues(e_MeResult.E_ME_UNKNOWN_ERROR, t_meAntennaStatuses);
            }
            else {
                getAntennaStatusCallback.onValues(e_MeResult.E_ME_OK, t_meAntennaStatuses);
            }

        }

        @Override
        public void getRadioHistoricalData(getRadioHistoricalDataCallback getRadioHistoricalDataCallback) throws RemoteException {

            t_MeRadioHistoricalData t_meRadioHistoricalData = new t_MeRadioHistoricalData();
            ArrayList<t_MeRadioHistoricalData> t_meRadioHistoricalDatas = new ArrayList<>();
            t_meRadioHistoricalDatas.add(t_meRadioHistoricalData);

            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                getRadioHistoricalDataCallback.onValues(e_MeResult.E_ME_UNKNOWN_ERROR, t_meRadioHistoricalDatas);
            }
            else {
                getRadioHistoricalDataCallback.onValues(e_MeResult.E_ME_OK, t_meRadioHistoricalDatas);
            }
        }

        @Override
        public void getProgramInformation(getProgramInformationCallback getProgramInformationCallback) throws RemoteException {

            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                throw new RuntimeException("Failed to getProgramInformation");
            }
            t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
            getProgramInformationCallback.onValues(e_MeResult.E_ME_OK, t_meProgramInfo);
        }

        @Override
        public void deviceRead(int i, String s, deviceReadCallback deviceReadCallback) throws RemoteException {

            if(mException == EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION){
                throw new UnsupportedOperationException("Failed to deviceRead");
            }
            RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData(e_MeResult.E_ME_OK, i,  s);
            if(i != 0){
                deviceReadCallback.onValues(e_MeResult.E_ME_OK, i, s);
            }
            else{
                deviceReadCallback.onValues(e_MeResult.E_ME_OK, i, null);
            }
        }

        @Override
        public void getTunerUseState(getTunerUseStateCallback getTunerUseStateCallback){
            t_MeTunerUseStatus hwtuner = new t_MeTunerUseStatus();
            hwtuner.band = e_MeBand.E_ME_FM;
            hwtuner.type = e_MeTunerType.E_ME_MAIN_TUNER;
            hwtuner.tunerUseStatus = e_MeTunerUseStatus.E_ME_AMFMTUNER_USESTATUS_FM_PD;
            ArrayList<t_MeTunerUseStatus> hwList = new ArrayList<>();
            hwList.add(hwtuner);
            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                getTunerUseStateCallback.onValues(e_MeResult.E_ME_UNKNOWN_ERROR, hwList);
            }
            else {
                getTunerUseStateCallback.onValues(e_MeResult.E_ME_OK, hwList);
            }
        }

        @Override
        public void getVendorStatus(int i, getVendorStatusCallback getVendorStatusCallback){
            ArrayList<String> vendorStatus = new ArrayList<String>();
            String status = "vendorStatus";
            vendorStatus.add(status);
            if(mException == EXCEPTION_CODE_RUNTIME_EXCEPTION){
                getVendorStatusCallback.onValues(e_MeResult.E_ME_UNKNOWN_ERROR, vendorStatus);
            }
            else {
                getVendorStatusCallback.onValues(e_MeResult.E_ME_OK, vendorStatus);
            }
        }

    }
}
