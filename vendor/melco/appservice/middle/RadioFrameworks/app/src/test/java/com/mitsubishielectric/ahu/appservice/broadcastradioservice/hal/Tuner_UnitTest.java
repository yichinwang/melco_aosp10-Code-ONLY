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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import com.ParcelTest.ShadowParcelService;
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
@PrepareForTest({Convert.class, IMelcoTunerSession.class, android.os.Bundle.class,  LogUtil.class, RadioTunerModule.class, Bitmap.class, CyclicLogTuner.class, CyclicLogCommon.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27, shadows = {ShadowParcelService.class})

public class Tuner_UnitTest{

    @Rule
    public PowerMockRule rule = new PowerMockRule();


//    @Mock
//    IMelcoTunerSession iTuner = Mockito.mock(IMelcoTunerSession.class);
//
//    @Mock
//    TunerCallbackAdapter callbackAdapter = Mockito.mock(TunerCallbackAdapter.class);
//
//    @Mock
//    RadioManager.VariantCoding variantCoding = Mockito.mock(RadioManager.VariantCoding.class);
//
//    TunerAdapterMock mTunerAdapter;
//
//    public class TunerAdapterMock extends TunerAdapter {
//        public TunerAdapterMock(ITuner tuner, TunerCallbackAdapter callback,
//                                RadioManager.BandDescriptor[] descriptors) {
//            super(tuner, callback, descriptors);
//        }
//
//        /*public int getBand() {
//            return RadioStandard.BAND_FM;
//        }*/
//    };
//





    @Before
    public void setup() throws Exception {

        //ログ出力でエラーが発生するのでMockでログを出力を停止している
        PowerMockito.spy(CyclicLogCommon.class);
        PowerMockito.spy(LogUtil.HwLog.class);
        PowerMockito.spy(LogUtil.FwLog.class);
        PowerMockito.spy(CyclicLogTuner.class);
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiEndCommunication", anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "halApiResult", anyInt(), anyInt());
        PowerMockito.doNothing().when(CyclicLogCommon.class, "extendedFrameworkApiErrorRoute", anyInt(), anyInt());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(), any());
        PowerMockito.doNothing().when(LogUtil.FwLog.class, "d", anyInt(), any());
    }

    /*
     * UnitTest_Tuner_1
     */

    @Test
    public void UnitTest_Tuner_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        TunerCallback tunerCallback = new TunerCallback(new ITunerCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, tunerCallback);

        Field field = Tuner.class.getDeclaredField("mModule");
        field.setAccessible(true);
        assertEquals(radioTunerModule, field.get(tuner));
    }

    /*
     * UnitTest_Tuner_2
     */

    @Test
    public void UnitTest_Tuner_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        TunerCallback tunerCallback = new TunerCallback(new ITunerCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, tunerCallback);

        Field field = Tuner.class.getDeclaredField("mHwSession");
        field.setAccessible(true);
        assertEquals(melcoTunerSessionStub, field.get(tuner));
    }

    /*
     * UnitTest_Tuner_3
     */

    @Test
    public void UnitTest_Tuner_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        TunerCallback tunerCallback = new TunerCallback(new ITunerCallbackStub());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, tunerCallback);

        Field field = Tuner.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        assertEquals(tunerCallback, field.get(tuner));
    }

    /*
     * UnitTest_initialize_1
     */

    @Test
    public void UnitTest_initialize_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.initialize());
    }

    /*
     * UnitTest_initialize_2
     */

    @Test
    public void UnitTest_initialize_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);

        RadioTunerModule radioTunerModule = Mockito.mock( RadioTunerModule.class );

        Mockito.when(radioTunerModule.getProperties())
                .thenThrow(RemoteException.class);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_ERROR, tuner.initialize());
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
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        Field field = Tuner.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tuner, true);
        tuner.close();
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
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        PowerMockito.doNothing().when(CyclicLogTuner.class, "close");
        Field field = Tuner.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tuner, false);
        tuner.close();

        assertEquals(true, field.get(tuner));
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
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        Field field = Tuner.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tuner, false);

        boolean result = false;
        try {
            tuner.close();
        } catch (RemoteException e){
            result = true;
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_setAmFmRegionConfig_1
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS
        );

        t_MeAmFmRegionConfig hwConfig = new t_MeAmFmRegionConfig();
        MutableObject<t_MeAmFmBandRange> hwAm = new MutableObject<>(hwConfig.amRanges);
        MutableObject<t_MeAmFmBandRange> hwFm = new MutableObject<>(hwConfig.fmRanges);

        hwConfig.fmDeemphasis = 0;
        hwConfig.fmRds = 0;

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.bandDescriptorToHalAmFmConfig(am, fm)).thenReturn(hwConfig);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setAmFmRegionConfig", any());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.setAmFmRegionConfig(am, fm));
    }

    /*
     * UnitTest_setAmFmRegionConfig_2
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS
        );

        t_MeAmFmRegionConfig hwConfig = new t_MeAmFmRegionConfig();
        MutableObject<t_MeAmFmBandRange> hwAm = new MutableObject<>(hwConfig.amRanges);
        MutableObject<t_MeAmFmBandRange> hwFm = new MutableObject<>(hwConfig.fmRanges);

        hwConfig.fmDeemphasis = 0;
        hwConfig.fmRds = 0;

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.bandDescriptorToHalAmFmConfig(am, fm)).thenReturn(hwConfig);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setAmFmRegionConfig", any());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_BAD_VALUE, tuner.setAmFmRegionConfig(null, fm));
    }

    /*
     * UnitTest_setAmFmRegionConfig_3
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS
        );

        t_MeAmFmRegionConfig hwConfig = new t_MeAmFmRegionConfig();
        MutableObject<t_MeAmFmBandRange> hwAm = new MutableObject<>(hwConfig.amRanges);
        MutableObject<t_MeAmFmBandRange> hwFm = new MutableObject<>(hwConfig.fmRanges);

        hwConfig.fmDeemphasis = 0;
        hwConfig.fmRds = 0;

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.bandDescriptorToHalAmFmConfig(am, fm)).thenReturn(hwConfig);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setAmFmRegionConfig", any());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_BAD_VALUE, tuner.setAmFmRegionConfig(am, null));
    }

    /*
     * UnitTest_setDabRegionConfig_1
     */

    @Test
    public void UnitTest_setDabRegionConfig_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                null, RadioStandard.SERVICELINK_TYPE_ON);

        ArrayList<t_MeDabTableEntry> hwList = new ArrayList<>();
        t_MeDabTableEntry elem = new t_MeDabTableEntry();
        elem.label = "UnirTest";
        elem.frequency = 0;
        hwList.add(elem);

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.bandDescriptorToHalDabConfig(dab)).thenReturn(hwList);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setDabRegionConfig", any());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.setDabRegionConfig(dab));
    }

    /*
     * UnitTest_setDabRegionConfig_2
     */

    @Test
    public void UnitTest_setDabRegionConfig_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                null, RadioStandard.SERVICELINK_TYPE_ON);

        ArrayList<t_MeDabTableEntry> hwList = new ArrayList<>();
        t_MeDabTableEntry elem = new t_MeDabTableEntry();
        elem.label = "UnirTest";
        elem.frequency = 0;
        hwList.add(elem);

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.bandDescriptorToHalDabConfig(dab)).thenReturn(hwList);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setDabRegionConfig", any());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_BAD_VALUE, tuner.setDabRegionConfig(null));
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
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "isClosed", any(boolean.class));

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(false, tuner.isClosed());
    }

    /*
     * UnitTest_checkClosed_1
     */

    @Test
    public void UnitTest_checkClosed_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        Method method = Tuner.class.getDeclaredMethod("checkClosed");
        method.setAccessible(true);
        method.invoke(tuner);
    }

    /*
     * UnitTest_checkClosed_2
     */

    @Test(expected = IllegalStateException.class)
    public void UnitTest_checkClosed_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        Field field = Tuner.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(tuner, true);

        try {
            Method method = Tuner.class.getDeclaredMethod("checkClosed");
            method.setAccessible(true);
            method.invoke(tuner);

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
     * UnitTest_step_1
     */

    @Test
    public void UnitTest_step_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        hwId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        hwId.value = 98000;

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.directionToHal(RadioCommon.DIRECTION_UP)).thenReturn(true);
        PowerMockito.when(Convert.frequencyProgramIdentifierToHal(98000)).thenReturn(hwId);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "step", any(boolean.class),any(boolean.class),any(),anyInt());
        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.step(RadioCommon.DIRECTION_UP, false, 98000,1));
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
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        hwId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        hwId.value = 98000;

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.directionToHal(RadioCommon.DIRECTION_UP)).thenReturn(true);
        PowerMockito.when(Convert.frequencyProgramIdentifierToHal(98000)).thenReturn(hwId);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "step", any(boolean.class),any(boolean.class),any(),anyInt());

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));


        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.step(RadioCommon.DIRECTION_UP, false, 98000,1));
    }

    /*
     * UnitTest_scan_1
     */

    @Test
    public void UnitTest_scan_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(bandTypeToHal(RadioStandard.BAND_FM)).thenReturn(e_MeBand.E_ME_FM);
        PowerMockito.when(Convert.tunerScanTypeToHal(RadioCommon.TUNER_SCAN_TYPE_FORETUNER)).thenReturn(e_MeScanTuner.E_ME_SCAN_FORETUNER);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER));
    }

    /*
     * UnitTest_scan_2
     */

    @Test
    public void UnitTest_scan_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(bandTypeToHal(RadioStandard.BAND_FM)).thenReturn(e_MeBand.E_ME_FM);
        PowerMockito.when(Convert.tunerScanTypeToHal(RadioCommon.TUNER_SCAN_TYPE_FORETUNER)).thenReturn(e_MeScanTuner.E_ME_SCAN_FORETUNER);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER));
    }

    /*
     * UnitTest_seek_1
     */

    @Test
    public void UnitTest_seek_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTuner.class, "seek", any(boolean.class),any(boolean.class),any());
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        hwId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        hwId.value = 98000;

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.directionToHal(RadioCommon.DIRECTION_UP)).thenReturn(true);
        PowerMockito.when(Convert.frequencyProgramIdentifierToHal(98000)).thenReturn(hwId);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.seek(RadioCommon.DIRECTION_UP, false, 98000));
    }

    /*
     * UnitTest_seek_2
     */

    @Test
    public void UnitTest_seek_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTuner.class, "seek", any(boolean.class),any(boolean.class),any());
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramIdentifier hwId = new t_MeProgramIdentifier();
        hwId.type = e_MeIdentifierType.E_ME_AMFM_FREQUENCY;
        hwId.value = 98000;

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.directionToHal(RadioCommon.DIRECTION_UP)).thenReturn(true);
        PowerMockito.when(Convert.frequencyProgramIdentifierToHal(98000)).thenReturn(hwId);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.seek(RadioCommon.DIRECTION_UP, false, 98000));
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
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);

        t_MeProgramSelector hwSel = new t_MeProgramSelector();
        hwSel.band = bandTypeToHal(selector.getBand());
        programIdentifierToHal(hwSel.primaryId, selector.getPrimaryId());
        Arrays.stream(selector.getSecondaryIds()).map(Convert::programIdentifierToHal).
                forEachOrdered(hwSel.secondaryIds::add);

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.programSelectorToHal(selector)).thenReturn(hwSel);
        PowerMockito.when(Convert.muteTypeToHal(RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).thenReturn(e_MeAudioMuteType.E_ME_AUDIOMUTE_OFF);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "tune", any(),any(byte.class));

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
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
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);

        t_MeProgramSelector hwSel = new t_MeProgramSelector();
        hwSel.band = bandTypeToHal(selector.getBand());
        programIdentifierToHal(hwSel.primaryId, selector.getPrimaryId());
        Arrays.stream(selector.getSecondaryIds()).map(Convert::programIdentifierToHal).
                forEachOrdered(hwSel.secondaryIds::add);

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.programSelectorToHal(selector)).thenReturn(hwSel);
        PowerMockito.when(Convert.muteTypeToHal(RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).thenReturn(e_MeAudioMuteType.E_ME_AUDIOMUTE_OFF);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "tune", any(),any(byte.class));

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION_EXCEPTION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        // Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
    }

    /*
     * UnitTest_tune_3
     */

    @Test
    public void UnitTest_tune_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_BAD_VALUE, tuner.tune(null, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF));
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_1
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        PrepareConvert_tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_DAB_OTHER);

        PowerMockito.doNothing().when(CyclicLogTuner.class, "tuneInterruptAnnouncement", any());
        assertEquals(RadioCommon.STATUS_OK, tuner.tuneInterruptAnnouncement(selector, 0));
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_2
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        PrepareConvert_tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_DAB_OTHER);

        PowerMockito.doNothing().when(CyclicLogTuner.class, "tuneInterruptAnnouncement", any());
        assertEquals(RadioCommon.STATUS_BAD_VALUE, tuner.tuneInterruptAnnouncement(null, 0));
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_3
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);

        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        PrepareConvert_tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_DAB_OTHER);

        PowerMockito.doNothing().when(CyclicLogTuner.class, "tuneInterruptAnnouncement", any());
        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.tuneInterruptAnnouncement(selector, 0));
    }

    /*
     * UnitTest_cancel_1
     */

    @Test
    public void UnitTest_cancel_1() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancel", any(byte.class));
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancel_2
     */

    @Test
    public void UnitTest_cancel_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancel", any(byte.class));
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, tuner.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancel_3
     */

    @Test
    public void UnitTest_cancel_3() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancel", any(byte.class));
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancelAnnouncement_1
     */

    @Test
    public void UnitTest_cancelAnnouncement_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_AM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        PrepareConvert_tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_DAB_OTHER);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancelAnnouncement", any());

        assertEquals(RadioCommon.STATUS_OK, tuner.cancelAnnouncement(selector, 0));
    }

    /*
     * UnitTest_cancelAnnouncement_2
     */

    @Test
    public void UnitTest_cancelAnnouncement_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_AM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        PrepareConvert_tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_DAB_OTHER);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancelAnnouncement", any());

        assertEquals(RadioCommon.STATUS_BAD_VALUE, tuner.cancelAnnouncement(null, 0));
    }

    /*
     * UnitTest_cancelAnnouncement_3
     */

    @Test
    public void UnitTest_cancelAnnouncement_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_AM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        PrepareConvert_tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_DAB_OTHER);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancelAnnouncement", any());

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.cancelAnnouncement(selector, 0));
    }

    /*
     * UnitTest_getProgramInformation_1
     */

    @Test
    public void UnitTest_getProgramInformation_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();

        PrepareConvert_getProgramInformation();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getProgramInformation");
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        PowerMockito.when(Convert.programInfoFromHal(t_meProgramInfo)).thenReturn(programInfo);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStubForUnitTest(), new TunerCallback(new ITunerCallbackStub()));
        RadioManager.ProgramInfo programInfoTest = tuner.getProgramInformation();

        assertEquals(true, programInfoTest != null);
    }

    /*
     * UnitTest_getProgramInformation_2
     */

    @Test
    public void UnitTest_getProgramInformation_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();

        PrepareConvert_getProgramInformation();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getProgramInformation");
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        PowerMockito.when(Convert.programInfoFromHal(t_meProgramInfo)).thenReturn(programInfo);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_RUNTIME_EXCEPTION);
        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));
        RadioManager.ProgramInfo programInfoTest = tuner.getProgramInformation();

        assertEquals(true, (programInfoTest == null));
    }
    /*
     * UnitTest_getStationLogoImage_1
     */

    @Test
    public void UnitTest_getStationLogoImage_1() throws Exception {

        int id = 1;
        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);

        PowerMockito.doNothing().when(CyclicLogTuner.class, "getStationLogoImage", anyInt());
        PowerMockito.when(radioTunerModule.getImage(id)).thenReturn(bitmap);
        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        Bitmap testBitmap = tuner.getStationLogoImage(id);
        assertEquals(true, testBitmap instanceof Bitmap);
    }

    /*
     * UnitTest_getStationLogoImage_2
     */

    @Test
    public void UnitTest_getStationLogoImage_2() throws Exception {

        int id = 1;
        RadioTunerModule radioTunerModule = Mockito.mock(RadioTunerModule.class);
        Mockito.when(radioTunerModule.getImage(id))
                .thenThrow(IllegalArgumentException.class);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        Bitmap testBitmap = tuner.getStationLogoImage(id);
        assertEquals(true, testBitmap == null);
    }

    /*
     * UnitTest_getAlbumArtImage_1
     */

    @Test
    public void UnitTest_getAlbumArtImage_1() throws Exception {

        int id = 1;
        Bitmap bitmap = PowerMockito.mock(Bitmap.class);
        RadioTunerModule radioTunerModule = PowerMockito.mock(RadioTunerModule.class);

        PowerMockito.doNothing().when(CyclicLogTuner.class, "getStationLogoImage", anyInt());
        PowerMockito.when(radioTunerModule.getImage(id)).thenReturn(bitmap);
        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        Bitmap testBitmap = tuner.getAlbumArtImage(id);
        assertEquals(true, testBitmap instanceof Bitmap);
    }

    /*
     * UnitTest_getAlbumArtImage_2
     */

    @Test
    public void UnitTest_getAlbumArtImage_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = Mockito.mock( RadioTunerModule.class );
        Mockito.when(radioTunerModule.getImage(RadioManager.ALBUMART_INVALID_IMAGE))
                .thenThrow(IllegalArgumentException.class);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        Bitmap bitmap = tuner.getAlbumArtImage(RadioManager.ALBUMART_INVALID_IMAGE);
        boolean result = (bitmap == null);
        assertEquals(true, result);
    }

    /*
     * UnitTest_getStationList_1
     */

    @Test
    public void UnitTest_getStationList_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getStationList", anyInt(),any(byte.class),any(byte.class),any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();
        List<RadioManager.ProgramInfo> programInfos = tuner.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING);
        assertEquals(true, programInfos != null);
    }

    /*
     * UnitTest_getStationList_2
     */

    @Test
    public void UnitTest_getStationList_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getStationList", anyInt(),any(byte.class),any(byte.class),any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();
        List<RadioManager.ProgramInfo> programInfos = tuner.getStationList(null, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING);
        assertEquals(Collections.emptyList(), programInfos);
    }

    /*
     * UnitTest_getStationList_3
     */

    @Test
    public void UnitTest_getStationList_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getStationList", anyInt(),any(byte.class),any(byte.class),any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();
//        List<RadioManager.ProgramInfo> programInfos = tuner.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING);
//        assertEquals(Collections.emptyList(), programInfos != null);
        assertEquals(Collections.emptyList(), tuner.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING));
    }

    /*
     * UnitTest_getStationList_4
     */

    @Test
    public void UnitTest_getStationList_4() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getStationList", anyInt(),any(byte.class),any(byte.class),any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();
        assertEquals(Collections.emptyList(), tuner.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING));
    }

    /*
     * UnitTest_getAf_1
     */

    @Test
    public void UnitTest_getAf_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getConfigFlg", anyInt());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioStandard.AF_TYPE_ON, tuner.getAf());
    }

    /*
     * UnitTest_getAf_2
     */

    @Test
    public void UnitTest_getAf_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getConfigFlg", anyInt());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioStandard.AF_TYPE_OFF, tuner.getAf());
    }

    /*
     * UnitTest_getHdRadio_1
     */

    @Test(expected = UnsupportedOperationException.class)
    public void UnitTest_getHdRadio_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        int HdRadioType = tuner.getHdRadio();
    }

    /*
     * UnitTest_getServiceLink_1
     */

    @Test
    public void UnitTest_getServiceLink_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getConfigFlg", anyInt());
        PowerMockito.mockStatic(Convert.class);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioStandard.SERVICELINK_TYPE_ON, tuner.getServiceLink());
    }

    /*
     * UnitTest_getServiceLink_2
     */

    @Test
    public void UnitTest_getServiceLink_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getConfigFlg", anyInt());
        PowerMockito.mockStatic(Convert.class);

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioStandard.SERVICELINK_TYPE_OFF, tuner.getServiceLink());
    }

    /*
     * UnitTest_getConfigFlg_1
     */

    @Test
    public void UnitTest_getConfigFlg_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getConfigFlg", anyInt());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStubForUnitTest(), new TunerCallback(new ITunerCallbackStub()));

        Method method = Tuner.class.getDeclaredMethod("getConfigFlg", int.class);
        method.setAccessible(true);
        boolean config = (boolean)method.invoke(tuner, 0);
        assertEquals(true, config);
    }

    /*
     * UnitTest_getConfigFlg_2
     */

    @Test
    public void UnitTest_getConfigFlg_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getConfigFlg", anyInt());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStubForUnitTest(), new TunerCallback(new ITunerCallbackStub()));

        Method method = Tuner.class.getDeclaredMethod("getConfigFlg", int.class);
        method.setAccessible(true);
        boolean config = (boolean)method.invoke(tuner, 0);
        assertEquals(true, config);
    }

    /*
     * UnitTest_getConfigFlg_3
     */

    @Test
    public void UnitTest_getConfigFlg_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getConfigFlg", anyInt());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStubForUnitTest iMelcoTunerSessionStubForUnitTest = new IMelcoTunerSessionStubForUnitTest();
        iMelcoTunerSessionStubForUnitTest.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStubForUnitTest, new TunerCallback(new ITunerCallbackStub()));

        Method method = Tuner.class.getDeclaredMethod("getConfigFlg", int.class);
        method.setAccessible(true);
        boolean config = (boolean)method.invoke(tuner, 0);
        assertEquals(false, config);
    }

    /*
     * UnitTest_sendErrorStatus_1
     */

    @Test
    public void UnitTest_sendErrorStatus_1() throws Exception {

        final int ERROR_STATUS = 1;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        TunerCallback tunerCallback = new TunerCallback(new ITunerCallbackStub());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        Field field = Tuner.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        field.set(tuner, tunerCallback);

        tuner.sendErrorStatus(ERROR_STATUS);
    }

    /*
     * UnitTest_sendErrorStatus_2
     */

    @Test
    public void UnitTest_sendErrorStatus_2() throws Exception {

        final int ERROR_STATUS = 1;
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        Field field = Tuner.class.getDeclaredField("mCallback");
        field.setAccessible(true);
        field.set(tuner, null);

        tuner.sendErrorStatus(ERROR_STATUS);
    }

    /*
     * UnitTest_setAf_1
     */

    @Test
    public void UnitTest_setAf_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.setAf(RadioStandard.AF_TYPE_AF));
    }

    /*
     * UnitTest_setAf_2
     */

    @Test
    public void UnitTest_setAf_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSession mHwSession = Mockito.mock( IMelcoTunerSession.class );
        Mockito.when(mHwSession.setConfigFlag(e_MeConfigFlag.E_ME_RDS_AF, false))
                .thenThrow(RemoteException.class);


        Tuner tuner = new Tuner(radioTunerModule, mHwSession, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_ERROR, tuner.setAf(RadioStandard.AF_TYPE_OFF));
    }

    /*
     * UnitTest_setAf_3
     */

    @Test
    public void UnitTest_setAf_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.setAf(RadioStandard.AF_TYPE_REGION));
    }

    /*
     * UnitTest_setHdRadio_1
     */

    @Test
    public void UnitTest_setHdRadio_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "d", anyInt(),anyString());
        PowerMockito.doNothing().when(LogUtil.HwLog.class, "e", anyInt(),anyString());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.setHdRadio(RadioStandard.HDRADIO_TYPE_OFF));
    }

    /*
     * UnitTest_setServiceLink_1
     */

    @Test
    public void UnitTest_setServiceLink_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_OK, tuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB));
    }

    /*
     * UnitTest_setServiceLink_2
     */

    @Test
    public void UnitTest_setServiceLink_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);

        IMelcoTunerSession mHwSession = Mockito.mock( IMelcoTunerSession.class );
        Mockito.when(mHwSession.setConfigFlag(e_MeConfigFlag.E_ME_DAB_DAB_LINKING, false))
                .thenThrow(RemoteException.class);

        Tuner tuner = new Tuner(radioTunerModule, mHwSession, new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_ERROR, tuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_OFF));
    }

    /*
     * UnitTest_setServiceLink_3
     */

    @Test
    public void UnitTest_setServiceLink_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);

        IMelcoTunerSession mHwSession = Mockito.mock( IMelcoTunerSession.class );
        Mockito.when(mHwSession.setConfigFlag(e_MeConfigFlag.E_ME_DAB_FM_LINKING, true))
                .thenThrow(RemoteException.class);

        Tuner tuner = new Tuner(radioTunerModule, mHwSession, new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_ERROR, tuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_FM));
    }

    /*
     * UnitTest_setServiceLink_4
     */

    @Test
    public void UnitTest_setServiceLink_4() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);

        IMelcoTunerSession mHwSession = Mockito.mock( IMelcoTunerSession.class );
        Mockito.when(mHwSession.setConfigFlag(e_MeConfigFlag.E_ME_DAB_DAB_SOFT_LINKING, true))
                .thenThrow(RemoteException.class);

        Tuner tuner = new Tuner(radioTunerModule, mHwSession, new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_ERROR, tuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_SOFTLINK_DAB_DAB));
    }

    /*
     * UnitTest_setServiceLink_5
     */

    @Test
    public void UnitTest_setServiceLink_5() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setConfigFlag", anyInt(),any(boolean.class));
        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.resultFromHal(0)).thenReturn(RadioCommon.STATUS_OK);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_OK, tuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_SOFTRLINK_DAB_FM));
    }

    /*
     * UnitTest_setBand_1
     */

    @Test
    public void UnitTest_setBand_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setBand", anyInt());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_OK, tuner.setBand(RadioStandard.BAND_AM));
    }

    /*
     * UnitTest_setBand_2
     */

    @Test
    public void UnitTest_setBand_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setBand", anyInt());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(RadioCommon.STATUS_UNSUPPORTED, tuner.setBand(RadioStandard.BAND_AM));
    }

    /*
     * UnitTest_setMetaDataFilter_1
     */

    @Test
    public void UnitTest_setMetaDataFilter_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setMetaDataFilter", any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        List<String> keys = new ArrayList<String>();
        keys.add(RadioMetadata.METADATA_KEY_RDS_PS );

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_OK, tuner.setMetaDataFilter(keys));
    }

    /*
     * UnitTest_setMetaDataFilter_2
     */

    @Test
    public void UnitTest_setMetaDataFilter_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setMetaDataFilter", any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        List<String> keys = new ArrayList<String>();
        keys.add(RadioMetadata.METADATA_KEY_RDS_PS );

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_BAD_VALUE, tuner.setMetaDataFilter(null));
    }

    /*
     * UnitTest_setPhaseDiversity_1
     */

    @Test
    public void UnitTest_setPhaseDiversity_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setMetaDataFilter", any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        assertEquals(RadioCommon.STATUS_OK, tuner.setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_AUTO));
    }

    /*
     * UnitTest_setConfigFlag_1
     */

    @Test
    public void UnitTest_setConfigFlag_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setMetaDataFilter", any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStub(), new TunerCallback(new ITunerCallbackStub()));
        Method method = Tuner.class.getDeclaredMethod("setConfigFlag", int.class, boolean.class);
        method.setAccessible(true);
        int result = (int)method.invoke(tuner, 0, true);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_setConfigFlag_2
     */

    @Test
    public void UnitTest_setConfigFlag_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        PowerMockito.doNothing().when(CyclicLogTuner.class, "setMetaDataFilter", any());
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));
        Method method = Tuner.class.getDeclaredMethod("setConfigFlag", int.class, boolean.class);
        method.setAccessible(true);
        int result = (int)method.invoke(tuner, 0, true);

        assertEquals(RadioCommon.STATUS_ERROR, result);
    }

    /*
     * UnitTest_getLinkProgramInformation_1
     */

    @Test
    public void UnitTest_getLinkProgramInformation_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();

        PrepareConvert_getProgramInformation();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getLinkProgramInformationForResult", anyInt(), any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        PowerMockito.when(Convert.programInfoFromHal(t_meProgramInfo)).thenReturn(programInfo);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStubForUnitTest(), new TunerCallback(new ITunerCallbackStub()));
        RadioManager.ProgramInfo programInfoTest = tuner.getLinkProgramInformation();

        assertEquals(true, programInfoTest != null);
    }

    /*
     * UnitTest_getLinkProgramInformation_2
     */

    @Test
    public void UnitTest_getLinkProgramInformation_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();

        PrepareConvert_getProgramInformation();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getLinkProgramInformationForResult", anyInt(), any());
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        PowerMockito.when(Convert.programInfoFromHal(t_meProgramInfo)).thenReturn(programInfo);

        IMelcoTunerSessionStub melcoTunerSessionStub = new IMelcoTunerSessionStub();
        melcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_RUNTIME_EXCEPTION);

        Tuner tuner = new Tuner(radioTunerModule, melcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));
        RadioManager.ProgramInfo programInfoTest = tuner.getLinkProgramInformation();

        assertEquals(true, (programInfoTest == null));
    }

    /*
     * UnitTest_getLinkProgramList_1
     */

    @Test
    public void UnitTest_getLinkProgramList_1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
        ArrayList<t_MeProgramInfo> t_meProgramInfoList = new ArrayList<>();
        t_meProgramInfoList.add(t_meProgramInfo);
        t_meProgramInfoList.add(t_meProgramInfo);


        PrepareConvert_getProgramInformation();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getLinkProgramInformationForResult", anyInt(), any());

        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        programInfoList.add(programInfo);
        programInfoList.add(programInfo);

        PowerMockito.when(Convert.aryProgramInfoFromHal(t_meProgramInfoList)).thenReturn(programInfoList);

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStubForUnitTest(), new TunerCallback(new ITunerCallbackStub()));
        List<RadioManager.ProgramInfo> testProgramInfoList = tuner.getLinkProgramList();

        assertEquals(true, testProgramInfoList != null);
    }

    /*
     * UnitTest_getLinkProgramList_2
     */

    @Test
    public void UnitTest_getLinkProgramList_2() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
        ArrayList<t_MeProgramInfo> t_meProgramInfoList = new ArrayList<>();
        t_meProgramInfoList.add(t_meProgramInfo);
        t_meProgramInfoList.add(t_meProgramInfo);


        PrepareConvert_getProgramInformation();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getLinkProgramInformationForResult", anyInt(), any());

        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        programInfoList.add(programInfo);
        programInfoList.add(programInfo);

        PowerMockito.when(Convert.aryProgramInfoFromHal(t_meProgramInfoList)).thenReturn(programInfoList);

        IMelcoTunerSessionStubForUnitTest iMelcoTunerSessionStubForUnitTest = new IMelcoTunerSessionStubForUnitTest();
        iMelcoTunerSessionStubForUnitTest.setException(IMelcoTunerSessionStubForUnitTest.REMOTE_EXCEPTION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStubForUnitTest, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(Collections.emptyList(), tuner.getLinkProgramList());
    }

    /*
     * UnitTest_getLinkProgramList_3
     */

    @Test
    public void UnitTest_getLinkProgramList_3() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
        ArrayList<t_MeProgramInfo> t_meProgramInfoList = new ArrayList<>();
        t_meProgramInfoList.add(t_meProgramInfo);
        t_meProgramInfoList.add(t_meProgramInfo);


        PrepareConvert_getProgramInformation();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getLinkProgramInformationForResult", anyInt(), any());

        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();

        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        programInfoList.add(programInfo);
        programInfoList.add(programInfo);

        PowerMockito.when(Convert.aryProgramInfoFromHal(t_meProgramInfoList)).thenReturn(programInfoList);

        IMelcoTunerSessionStubForUnitTest iMelcoTunerSessionStubForUnitTest = new IMelcoTunerSessionStubForUnitTest();
        iMelcoTunerSessionStubForUnitTest.setException(IMelcoTunerSessionStubForUnitTest.UNSUPPORTED_OPERATION_EXCEPTION);

        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStubForUnitTest, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(Collections.emptyList(), tuner.getLinkProgramList());
    }

    /*
     * UnitTest_getCurrentEpgList_1
     */

//    @Test
//    public void UnitTest_getCurrentEpgList_1() throws Exception {
//
//        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancel", any(byte.class));
//        Class<?> cls = RadioTunerModule.class;
//        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
//        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
//        cnst.setAccessible(true);
//        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());
//
////        RadioManager.EpgList epgs = new RadioManager.EpgList(null, null);
//
////        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
////        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
//        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStubForUnitTest(), new TunerCallback(new ITunerCallbackStub()));
//
//        MutableObject<ProgramSelector> hwselector = new MutableObject<>();
//        MutableObject<List<RadioManager.EpgInfo>> hwList = new MutableObject<>();
//
//        t_MeProgramSelector hwSel = new t_MeProgramSelector();
//        hwSel.band = e_MeBand.E_ME_FM;
//        hwselector.value = Convert.programSelectorFromHal(hwSel);
//        t_MeEpgInfo t_meEpgInfo = new t_MeEpgInfo();
//        List<t_MeEpgInfo> hwEpgList = new ArrayList<>();
//        hwEpgList.add(t_meEpgInfo);
//        hwList.value = Convert.aryEpgInfoFromHal(hwEpgList);
//        RadioManager.EpgList epgs = new RadioManager.EpgList(hwselector.value, hwList.value);
//
//        assertEquals(epgs, tuner.getCurrentEpgList());  ///////////////////////////////
//    }
    /*
     *   UnitTest_getCurrentEpgList_1_R1
     */
    @Test
    public void UnitTest_getCurrentEpgList_1_R1() throws Exception {

        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        PrepareConvert_getCurrentEpgList();
        PowerMockito.doNothing().when(CyclicLogTuner.class, "getCurrentEpgListForResult", any(), any());

        Tuner tuner = new Tuner(radioTunerModule, new IMelcoTunerSessionStubForUnitTest(), new TunerCallback(new ITunerCallbackStub()));
        RadioManager.EpgList epgs = tuner.getCurrentEpgList();

        assertEquals(true, epgs != null);
    }

    /*
     * UnitTest_getCurrentEpgList_2
     */

    @Test
    public void UnitTest_getCurrentEpgList_2() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancel", any(byte.class));
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_REMOTE_EXCEPTION);
        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(new RadioManager.EpgList(null, Collections.emptyList()), tuner.getCurrentEpgList());
    }

    /*
     * UnitTest_getCurrentEpgList_3
     */

    @Test
    public void UnitTest_getCurrentEpgList_3() throws Exception {

        PowerMockito.doNothing().when(CyclicLogTuner.class, "cancel", any(byte.class));
        Class<?> cls = RadioTunerModule.class;
        Class<?>[] constructorParameterTypes = new Class[]{IMelcoBroadcastRadio.class, RadioManager.ModuleProperties.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioTunerModule radioTunerModule = (RadioTunerModule)cnst.newInstance(new IMelcoBroadcastRadioStub(), TestUtils.getSampleModuleProperties());

        IMelcoTunerSessionStub iMelcoTunerSessionStub = new IMelcoTunerSessionStub();
        iMelcoTunerSessionStub.setException(IMelcoTunerSessionStub.EXCEPTION_CODE_UNSUPPORTED_OPERATION);
        Tuner tuner = new Tuner(radioTunerModule, iMelcoTunerSessionStub, new TunerCallback(new ITunerCallbackStub()));

        assertEquals(new RadioManager.EpgList(null, Collections.emptyList()), tuner.getCurrentEpgList());
    }

    private void PrepareConvert_tuneInterruptAnnouncement(ProgramSelector selector, int type) {

        t_MeAnnouncement hwAnnouncement = new t_MeAnnouncement();
        MutableObject <t_MeProgramSelector> hwSelector = new MutableObject<>(hwAnnouncement.selector);
        hwSelector.value = Convert.programSelectorToHal(selector);
        hwAnnouncement.type = Convert.announcementTypeToHal(type);

        PowerMockito.mockStatic(Convert.class);
        PowerMockito.when(Convert.announcementToHal(selector, RadioAnnouncement.TYPE_RDS_PTY_OTHER)).thenReturn(hwAnnouncement);
        PowerMockito.when(Convert.announcementToHal(selector, RadioAnnouncement.TYPE_DAB_OTHER)).thenReturn(hwAnnouncement);
        PowerMockito.when(Convert.resultFromHal(e_MeResult.E_ME_OK)).thenReturn(RadioCommon.STATUS_OK);
    }

    private void PrepareConvert_getProgramInformation() {

        PowerMockito.mockStatic(Convert.class);
        RadioManager.ProgramInfo programInfo = TestUtils.getSampleProgramInfo();
        PowerMockito.when(Convert.programInfoFromHal(null)).thenReturn(programInfo);
    }



    private void PrepareConvert_getCurrentEpgList() {

        PowerMockito.mockStatic(Convert.class);
        //create selector, EpgList
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard. BAND_DAB, 0, 0, 0, 0);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        ArrayList<RadioManager.EpgInfo> hwEpgList = new ArrayList<>();
        hwEpgList.add(TestUtils.getSampleEpginfo());

        PowerMockito.when(Convert.programSelectorFromHal(null)).thenReturn(selector);
        PowerMockito.when(Convert.aryEpgInfoFromHal(null)).thenReturn(hwEpgList);
    }


    public class IMelcoTunerSessionStubForUnitTest extends IMelcoTunerSessionStub {

        public static final int NON_EXCEPTION = 0;
        public static final int RUNTIME_EXCEPTION = 1;
        public static final int REMOTE_EXCEPTION = 2;
        public static final int UNSUPPORTED_OPERATION_EXCEPTION = 3;

        private int mException = NON_EXCEPTION;
        public void setException(int exception){
            mException = exception;
        }

        @Override
        public void getProgramInformation(getProgramInformationCallback getProgramInformationCallback) throws RemoteException {

            if(mException == RUNTIME_EXCEPTION){
                throw new RuntimeException("Hal Result is Bad value:");
            }

            t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
            getProgramInformationCallback.onValues(e_MeResult.E_ME_OK, t_meProgramInfo);
        }

        @Override
        public void isConfigFlagSet(int i, isConfigFlagSetCallback isConfigFlagSetCallback) throws RemoteException {
            if(mException == RUNTIME_EXCEPTION){
                throw new RemoteException("Hal Result is Bad value:");
            }
            super.isConfigFlagSet(i, isConfigFlagSetCallback);

            isConfigFlagSetCallback.onValues(e_MeResult.E_ME_OK, true);
        }

        @Override
        public void getLinkProgramInformation(getLinkProgramInformationCallback getLinkProgramInformationCallback) throws RemoteException {

            t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();
            getLinkProgramInformationCallback.onValues(e_MeResult.E_ME_OK, t_meProgramInfo);
        }

        @Override
        public ArrayList<t_MeProgramInfo> getLinkProgramList() throws RemoteException {
            switch (mException){
                case REMOTE_EXCEPTION:
                    throw new RemoteException("Hal Result is Bad value:");
                case UNSUPPORTED_OPERATION_EXCEPTION:
                    throw new UnsupportedOperationException("Hal Result is Bad value:");
            }
            super.getLinkProgramList();

            t_MeProgramInfo t_meProgramInfo = new t_MeProgramInfo();

            ArrayList<t_MeProgramInfo> t_meProgramInfoList = new ArrayList<>();
            t_meProgramInfoList.add(t_meProgramInfo);
            t_meProgramInfoList.add(t_meProgramInfo);
            return t_meProgramInfoList;
        }

        @Override
        public  void getCurrentEpgList(getCurrentEpgListCallback getCurrentEpgListCallback) throws  RemoteException {
            t_MeProgramSelector selector = new t_MeProgramSelector();
            ArrayList<t_MeEpgInfo> epgList = new ArrayList<>();
            selector.band = e_MeBand.E_ME_DAB;
            selector.primaryId.type = e_MeIdentifierType.E_ME_DAB_FREQUENCY;
            selector.primaryId.value = 87500;

            t_MeEpgInfo info1 = new t_MeEpgInfo();
            info1.startTime.year = 2020;
            info1.startTime.month = 7;
            info1.startTime.day = 7;
            info1.startTime.hour = 8;
            info1.startTime.minute = 0;
            info1.startTime.sec = 0;
            info1.startTime.ltoSign = 0;
            info1.startTime.ltoOffset = 4;

            info1.endTime.year = 0;
            info1.endTime.month = 0;
            info1.endTime.day = 0;
            info1.endTime.hour = 0;
            info1.endTime.minute = 0;
            info1.endTime.sec = 0;
            info1.endTime.ltoSign = 0;
            info1.endTime.ltoOffset = 0;

            info1.programShortName = "short name";
            info1.programMediumName = "medium name";
            info1.programLongName = "long name";
            info1.programDetail = null;
            info1.genre = 0;

            epgList.add(info1);

            getCurrentEpgListCallback.onValues(e_MeResult.E_ME_OK, selector, epgList);
        }
    }
}