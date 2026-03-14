package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.never;

import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;

import android.graphics.Bitmap;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.*;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({android.os.Bundle.class, LogUtil.HwLog.class,Bitmap.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27)
public class TunerDiagAdapter_UnitTest {

    @Mock
    ITunerDiag iTuner = Mockito.mock(ITunerDiag.class);

    @Mock
    TunerDiagCallbackAdapter callbackAdapter = Mockito.mock(TunerDiagCallbackAdapter.class);

    @InjectMocks
    TunerDiagAdapterMock mTunerAdapter;

    public class TunerDiagAdapterMock extends TunerDiagAdapter {
        //using test
        RadioManager.BandDescriptor[] testDescriptors;
        public TunerDiagAdapterMock(ITunerDiag tuner, TunerDiagCallbackAdapter callback,
                RadioManager.BandDescriptor[] descriptors) {
            super(tuner, callback, descriptors);

            testDescriptors = descriptors;
        }

        public int getBand() {
            return RadioStandard.BAND_FM;
        }

        public RadioManager.BandDescriptor[] getBandDescriptors() {
            return testDescriptors;
        }
    };

    @Before
    public void setup() {

        int len = 5;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // �?ずFMはサポ�?��?
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS));
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // �?ずAMはサポ�?��?
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        ));
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // �?ずDABは非サポ�?��?
                null, RadioStandard.SERVICELINK_TYPE_ON // 全ての種別を強制有効
        ));

        mTunerAdapter = new TunerDiagAdapterMock(iTuner, callbackAdapter,
                bands.toArray(new RadioManager.BandDescriptor[bands.size()]));

    }

    /*
     * UnitTest_TunerDiagAdapter_1
     */

    @Test
    public void UnitTest_TunerDiagAdapter_1() {

        ITunerDiag destITuner = null;
        try {
            Field field = TunerDiagAdapterMock.class.getSuperclass().getDeclaredField("mTuner");
            field.setAccessible(true);

            destITuner = (ITunerDiag)field.get(mTunerAdapter);

        } catch (Exception ex) {
        }

        assertEquals(iTuner, destITuner);
    }

    /*
     * UnitTest_TunerDiagAdapter_2
     */

    @Test
    public void UnitTest_TunerDiagAdapter_2() {

        TunerDiagCallbackAdapter destITunerCallback = null;
        try {
            Field field = TunerDiagAdapterMock.class.getSuperclass().getDeclaredField("mCallback");
            field.setAccessible(true);

            destITunerCallback = (TunerDiagCallbackAdapter)field.get(mTunerAdapter);

        } catch (Exception ex) {
        }

        assertEquals(callbackAdapter, destITunerCallback);
    }

    /*
     * UnitTest_TunerDiagAdapter_3
     */

    @Test
    public void UnitTest_TunerDiagAdapter_3() {

        assertEquals(true, mTunerAdapter.getBandDescriptors()[0] instanceof RadioManager.FmBandDescriptor);
    }

    /*
     * UnitTest_TunerDiagAdapter_4
     */

    @Test
    @Ignore("予約設計：FM_HD")
    public void UnitTest_TunerDiagAdapter_4() {
        List<RadioManager.BandDescriptor> bands = new ArrayList<>();

        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor
                (RadioStandard.BAND_FM_HD, 87500, 10800, 100, 100, true, // �?ずFMはサポ�?��?
                        RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        bands.add(fm);
        TunerDiagAdapterMock testTunerDiagAdapter = new TunerDiagAdapterMock(iTuner, callbackAdapter,
                bands.toArray(new RadioManager.BandDescriptor[bands.size()]));

        assertEquals(true, testTunerDiagAdapter.getBandDescriptors()[0] instanceof RadioManager.FmBandDescriptor);

    }

    /*
     * UnitTest_TunerDiagAdapter_5
     */

    @Test
    public void UnitTest_TunerDiagAdapter_5() {

        assertEquals(true, mTunerAdapter.getBandDescriptors()[1] instanceof RadioManager.AmBandDescriptor);
    }

    /*
     * UnitTest_TunerDiagAdapter_6
     */

    @Test
    @Ignore("予約設計：AM_HD")
    public void UnitTest_TunerDiagAdapter_6() {

        List<RadioManager.BandDescriptor> bands = new ArrayList<>();
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor
                (RadioStandard.BAND_AM_HD, 531, 1629, 9, 9, true, false, false);

        bands.add(am);
        TunerDiagAdapterMock testTunerDiagAdapter = new TunerDiagAdapterMock(iTuner, callbackAdapter,
                bands.toArray(new RadioManager.BandDescriptor[bands.size()]));

        assertEquals(true, testTunerDiagAdapter.getBandDescriptors()[0] instanceof RadioManager.AmBandDescriptor);
    }

    /*
     * UnitTest_TunerDiagAdapter_7
     */

    @Test
    public void UnitTest_TunerDiagAdapter_7() {

        boolean result = false;
        try {
            int len = 5;
            List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);
            bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_INVALID, 0, 0, 0, 0, false,
                    null, RadioStandard.SERVICELINK_TYPE_ON // 全ての種別を強制有効
            ));
            new TunerDiagAdapterMock(iTuner, callbackAdapter,
                    bands.toArray(new RadioManager.BandDescriptor[bands.size()]));

        } catch (IllegalArgumentException ex) {
            result = true;
        }

        assertEquals(true, result);
    }

    /*
     * UnitTest_close_1
     */

    @Test
    public void UnitTest_close_1() {

        try {
            Field field = TunerDiagAdapter.class.getDeclaredField("mIsClosed");
            field.setAccessible(true);
            field.set(mTunerAdapter, true);

        } catch (Exception ex) {

        }

        try {
            mTunerAdapter.close();
        } catch(RuntimeException e) {
            assertEquals("ITuner.closed is called", e.getMessage());
        }
    }

    /*
     * UnitTest_close_2
     */

    @Test
    public void UnitTest_close_2() {

        try {
            Mockito.doNothing().when(iTuner).close();
            Mockito.doNothing().when(callbackAdapter).close();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        mTunerAdapter.close();
    }

    /*
     * UnitTest_close_3
     */

    @Test
    public void UnitTest_close_3() throws Exception {

        try {
            Field field = TunerDiagAdapter.class.getDeclaredField("mIsClosed");
            field.setAccessible(true);
            field.set(mTunerAdapter, false);

        } catch (Exception ex) {

        }

        Mockito.doThrow(new RemoteException("Exception trying to close tuner:")).when(iTuner).close();
        mTunerAdapter.close();

    }

    /*
     * UnitTest_isColsed_1
     */

    @Test
    public void UnitTest_isClosed_1() {

        boolean flg = false;
        try {
            Field field = TunerDiagAdapter.class.getDeclaredField("mIsClosed");
            field.setAccessible(true);
            field.set(mTunerAdapter, true);
            flg = mTunerAdapter.isClosed();

        } catch (Exception ex) {

        }

        assertEquals(true, flg);
    }

    /*
     * UnitTest_isColsed_2
     */

    @Test
    public void UnitTest_isClosed_2() {

        boolean flg = false;
        try {
            Field field = TunerDiagAdapter.class.getDeclaredField("mIsClosed");
            field.setAccessible(true);
            field.set(mTunerAdapter, false);
            flg = mTunerAdapter.isClosed();

        } catch (Exception ex) {

        }

        assertEquals(false, flg);
    }

    /*
     * UnitTest_startDiagEngineeringMode_1
     */


    @Test
    public void UnitTest_startDiagEngineeringMode_1() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_startDiagEngineeringMode_2
     */

    @Test
    public void UnitTest_startDiagEngineeringMode_2() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.startDiagEngineeringMode(55);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_startDiagEngineeringMode_3
     */

    @Test
    public void UnitTest_startDiagEngineeringMode_3() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).startDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_startDiagEngineeringMode_4
     */


    @Test
    public void UnitTest_startDiagEngineeringMode_4() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
//        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        int result = mTunerAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_startDiagEngineeringMode_5
     */


    @Test
    public void UnitTest_startDiagEngineeringMode_5() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        int result = mTunerAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, result);
    }

    /*
     * UnitTest_startDiagEngineeringMode_6
     */


    @Test
    public void UnitTest_startDiagEngineeringMode_6() throws Exception {

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        int result = mTunerAdapter.startDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, result);
    }

    /*
     * UnitTest_endDiagEngineeringMode_1
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_1() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_endDiagEngineeringMode_2
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_2() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.endDiagEngineeringMode(55);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_endDiagEngineeringMode_3
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_3() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).endDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_FIRMWAREUPDATE);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_endDiagEngineeringMode_4
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_4() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        int result = mTunerAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, result);
    }

    /*
     * UnitTest_endDiagEngineeringMode_5
     */

    @Test
    public void UnitTest_endDiagEngineeringMode_5() throws Exception {

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);
        int result = mTunerAdapter.endDiagEngineeringMode(RadioManager.DIAG_MODE_DIAG);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, result);
    }

    /*
     * UnitTest_getSignalQualityFm_1
     */

    @Test
    public void UnitTest_getSignalQualityFm_1() {

        ArrayList<RadioManager.DiagFmSignalQuality> listStub = new ArrayList<>();
        try {
            Mockito.doReturn((List<RadioManager.DiagFmSignalQuality>)listStub).when(iTuner).getSignalQualityFm();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<RadioManager.DiagFmSignalQuality> list = mTunerAdapter.getSignalQualityFm();

        boolean flgEqual = listStub.equals(list);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getSignalQualityFm_2
     */

    @Test
    public void UnitTest_getSignalQualityFm_2() throws Exception {

        ArrayList<RadioManager.DiagFmSignalQuality> listStub = new ArrayList<>();
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getSignalQualityFm();

        assertEquals(Collections.emptyList(), mTunerAdapter.getSignalQualityFm());
    }

    /*
     * UnitTest_getSignalQualityFm_3
     */

    @Test
    public void UnitTest_getSignalQualityFm_3() throws Exception {

        ArrayList<RadioManager.DiagFmSignalQuality> listStub = new ArrayList<>();
        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getSignalQualityFm();

        assertEquals(Collections.emptyList(), mTunerAdapter.getSignalQualityFm());
    }

    /*
     * UnitTest_getSignalQualityAm_1
     */

    @Test
    public void UnitTest_getSignalQualityAm_1() {

        ArrayList<RadioManager.DiagAmSignalQuality> listStub = new ArrayList<>();
        try {
            Mockito.doReturn((List<RadioManager.DiagAmSignalQuality>)listStub).when(iTuner).getSignalQualityAm();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<RadioManager.DiagAmSignalQuality> list = mTunerAdapter.getSignalQualityAm();

        boolean flgEqual = listStub.equals(list);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getSignalQualityAm_2
     */

    @Test
    public void UnitTest_getSignalQualityAm_2() throws Exception {

        ArrayList<RadioManager.DiagAmSignalQuality> listStub = new ArrayList<>();

        List<RadioManager.DiagAmSignalQuality> list = mTunerAdapter.getSignalQualityAm();
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getSignalQualityAm();

        assertEquals(Collections.emptyList(), mTunerAdapter.getSignalQualityAm());
    }

    /*
     * UnitTest_getSignalQualityAm_3
     */

    @Test
    public void UnitTest_getSignalQualityAm_3() throws Exception {

        ArrayList<RadioManager.DiagAmSignalQuality> listStub = new ArrayList<>();

        List<RadioManager.DiagAmSignalQuality> list = mTunerAdapter.getSignalQualityAm();
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).getSignalQualityAm();

        assertEquals(Collections.emptyList(), mTunerAdapter.getSignalQualityAm());
    }

    /*
     * UnitTest_getAntennaStatus_1
     */

    @Test
    public void UnitTest_getAntennaStatus_1() {

        ArrayList<RadioManager.DiagAntennaStatus> listStub = new ArrayList<>();
        try {
            Mockito.doReturn((List<RadioManager.DiagAntennaStatus>)listStub).when(iTuner).getAntennaStatus();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<RadioManager.DiagAntennaStatus> list = mTunerAdapter.getAntennaStatus();

        boolean flgEqual = listStub.equals(list);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getAntennaStatus_2
     */

    @Test
    public void UnitTest_getAntennaStatus_2() throws Exception {

        ArrayList<RadioManager.DiagAntennaStatus> listStub = new ArrayList<>();
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getAntennaStatus();

        assertEquals(Collections.emptyList(), mTunerAdapter.getAntennaStatus());
    }

    /*
     * UnitTest_getAntennaStatus_3
     */

    @Test
    public void UnitTest_getAntennaStatus_3() throws Exception {

        ArrayList<RadioManager.DiagAntennaStatus> listStub = new ArrayList<>();

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).getAntennaStatus();
        assertEquals(Collections.emptyList(), mTunerAdapter.getAntennaStatus());
    }

    /*
     * UnitTest_getRadioHistoricalData_1
     */

    @Test
    public void UnitTest_getRadioHistoricalData_1() {

        ArrayList<RadioManager.DiagHistoricalData> listStub = new ArrayList<>();
        try {
            Mockito.doReturn((List<RadioManager.DiagHistoricalData>)listStub).when(iTuner).getRadioHistoricalData();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<RadioManager.DiagHistoricalData> list = mTunerAdapter.getRadioHistoricalData();

        boolean flgEqual = listStub.equals(list);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getRadioHistoricalData_2
     */

    @Test
    public void UnitTest_getRadioHistoricalData_2() throws Exception {

        ArrayList<RadioManager.DiagHistoricalData> listStub = new ArrayList<>();

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getRadioHistoricalData();

        assertEquals(Collections.emptyList(), mTunerAdapter.getRadioHistoricalData());
    }

    /*
     * UnitTest_getRadioHistoricalData_3
     */

    @Test
    public void UnitTest_getRadioHistoricalData_3() throws Exception {

        ArrayList<RadioManager.DiagHistoricalData> listStub = new ArrayList<>();

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).getRadioHistoricalData();

        assertEquals(Collections.emptyList(), mTunerAdapter.getRadioHistoricalData());
    }

    /*
     * UnitTest_tune_1
     */

    @Test
    public void UnitTest_tune_1() {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int frequency = 87500;
        int muteType = RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF;
        ProgramSelector selector = ProgramSelector.createFrequencySelector(band, frequency, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).tune(selector, tunerType, muteType);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.tune(band, tunerType, frequency, muteType);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_tune_2
     */

    @Test
    public void UnitTest_tune_2() {

        int band = 100; //band = 無効な値
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int frequency = 87500;
        int muteType = RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF;

        //Mock
        ProgramSelector selector = ProgramSelector.createFrequencySelector(100, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        try {
            Mockito.when(iTuner.tune(selector,RadioCommon.TUNER_TYPE_MAIN, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).thenReturn(RadioCommon.STATUS_BAD_VALUE);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        int result = mTunerAdapter.tune(band, tunerType, frequency, muteType);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_tune_3
     */

    @Test
    public void UnitTest_tune_3() {

        int band = RadioStandard.BAND_FM;
        int tunerType = 100;
        int frequency = 87500;
        int muteType = RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF;

        int result = mTunerAdapter.tune(band, tunerType, frequency, muteType);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_tune_4
     */

    @Test
    public void UnitTest_tune_4() {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int frequency = 100;    //frequency = 無効な値
        int muteType = RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF;

        //Mock
        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 100, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        try {
            Mockito.when(iTuner.tune(selector,RadioCommon.TUNER_TYPE_MAIN, RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF)).thenReturn(RadioCommon.STATUS_BAD_VALUE);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        int result = mTunerAdapter.tune(band, tunerType, frequency, muteType);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_tune_5
     */

    @Test
    public void UnitTest_tune_5() {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int frequency = 87500;
        int muteType = 100;

        int result = mTunerAdapter.tune(band, tunerType, frequency, muteType);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_tune_6
     */

    @Test
    public void UnitTest_tune_6() throws Exception {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int frequency = 87500;
        int muteType = RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF;
        ProgramSelector selector = ProgramSelector.createFrequencySelector(band, frequency, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).tune(selector, tunerType, muteType);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.tune(band, tunerType, frequency, muteType));
    }

    /*
     * UnitTest_tune_7
     */

    @Test
    public void UnitTest_tune_7() throws Exception {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int frequency = 87500;
        int muteType = RadioCommon.MUTE_TYPE_AUDIOMUTE_OFF;
        ProgramSelector selector = ProgramSelector.createFrequencySelector(band, frequency, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).tune(selector, tunerType, muteType);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.tune(band, tunerType, frequency, muteType));
    }

    /*
     * UnitTest_seek_1
     */

    @Test
    public void UnitTest_seek_1() {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).seek(band, tunerType, direction, false);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.seek(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_seek_2
     */

    @Test
    public void UnitTest_seek_2() {

        int band = 10;  //band = 無効な値
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;

        //Mock
        try {
            Mockito.when(iTuner.seek(10,RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_DOWN, false)).thenReturn(RadioCommon.STATUS_BAD_VALUE);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        int result = mTunerAdapter.seek(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_seek_3
     */

    @Test
    public void UnitTest_seek_3() {

        int band = RadioStandard.BAND_FM;
        int tunerType = 10;
        int direction = RadioCommon.DIRECTION_DOWN;

        int result = mTunerAdapter.seek(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_seek_4
     */

    @Test
    public void UnitTest_seek_4() {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = 10;

        int result = mTunerAdapter.seek(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_seek_5
     */

    @Test
    public void UnitTest_seek_5() throws Exception {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).seek(band, tunerType,direction, false);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.seek(band, tunerType, direction));
    }

    /*
     * UnitTest_seek_6
     */

    @Test
    public void UnitTest_seek_6() throws Exception {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).seek(band, tunerType,direction, false);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.seek(band, tunerType, direction));
    }

    /*
     * UnitTest_step_1
     */

    @Test
    public void UnitTest_step_1() {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).step(band, tunerType, direction, false);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.step(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_step_2
     */

    @Test
    public void UnitTest_step_2() {

        int band = 10;  //band = 無効な値
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;

        //Mock
        try {
            Mockito.when(iTuner.step(10,RadioCommon.TUNER_TYPE_MAIN, RadioCommon.DIRECTION_DOWN, false)).thenReturn(RadioCommon.STATUS_BAD_VALUE);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        int result = mTunerAdapter.step(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_step_3
     */

    @Test
    public void UnitTest_step_3() {

        int band = RadioStandard.BAND_FM;
        int tunerType = 10;
        int direction = RadioCommon.DIRECTION_DOWN;
        int result = mTunerAdapter.step(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_step_4
     */

    @Test
    public void UnitTest_step_4() {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = 10;
        int result = mTunerAdapter.step(band, tunerType, direction);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, result);
    }

    /*
     * UnitTest_step_5
     */

    @Test
    public void UnitTest_step_5() throws Exception {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).step(band, tunerType, direction, false);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.step(band, tunerType, direction));
    }

    /*
     * UnitTest_step_6
     */

    @Test
    public void UnitTest_step_6() throws Exception {

        int band = RadioStandard.BAND_FM;
        int tunerType = RadioCommon.TUNER_TYPE_MAIN;
        int direction = RadioCommon.DIRECTION_DOWN;

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).step(band, tunerType, direction, false);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.step(band, tunerType, direction));
    }

    /*
     * UnitTest_cancelSeek_1
     */

    @Test
    public void UnitTest_cancelSeek_1() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.cancelSeek();

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_cancelSeek_3
     */

    @Test
    public void UnitTest_cancelSeek_3() throws Exception {
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.cancelSeek());
    }

    /*
     * UnitTest_cancelSeek_2
     */

    @Test
    public void UnitTest_cancelSeek_2() throws Exception {
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.cancelSeek());
    }

    /*
     * UnitTest_stopSeek_1
     */

    @Test
    public void UnitTest_stopSeek_1() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.stopSeek();

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_stopSeek_2
     */

    @Test
    public void UnitTest_stopSeek_2() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_STOP);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.stopSeek());
    }

    /*
     * UnitTest_stopSeek_3
     */

    @Test
    public void UnitTest_stopSeek_3() throws Exception {

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_STOP);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.stopSeek());
    }

    /*
     * UnitTest_cancelStep_1
     */

    @Test
    public void UnitTest_cancelStep_1() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.cancelStep();

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_cancelStep_2
     */

    @Test
    public void UnitTest_cancelStep_2() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.cancelStep());
    }

    /*
     * UnitTest_cancelStep_3
     */

    @Test
    public void UnitTest_cancelStep_3() throws Exception {

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.cancelStep());
    }

    /*
     * UnitTest_stopStep_1
     */

    @Test
    public void UnitTest_stopStep_1() {

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.stopStep();

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_stopStep_2
     */

    @Test
    public void UnitTest_stopStep_2() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_STOP);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.stopStep());
    }

    /*
     * UnitTest_stopStep_3
     */

    @Test
    public void UnitTest_stopStep_3() throws Exception {

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_STOP);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.stopStep());
    }

    /*
     * UnitTest_setBand_1
     */

    @Test
    public void UnitTest_setBand_1() {

        int band = RadioStandard.BAND_FM;

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).setBand(band);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.setBand(band);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_setBand_2
     */

    @Test
    public void UnitTest_setBand_2() throws Exception {

        int band = RadioStandard.BAND_FM;

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setBand(band);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setBand(band));
    }

    /*
     * UnitTest_setBand_3
     */

    @Test
    public void UnitTest_setBand_3() throws Exception {

        int band = RadioStandard.BAND_FM;

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).setBand(band);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setBand(band));
    }

    /*
     * UnitTest_getProgramInformation_1
     */

    @Test
    public void UnitTest_getProgramInformation_1() {

        RadioManager.ProgramInfo infoStub = createStationInfo();

        try {
            Mockito.doReturn(infoStub).when(iTuner).getProgramInformation();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        RadioManager.ProgramInfo info = mTunerAdapter.getProgramInformation();
        boolean flgEqual = infoStub.equals(info);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getProgramInformation_2
     */

    @Test
    public void UnitTest_getProgramInformation_2() throws Exception {

        RadioManager.ProgramInfo programInfo = null;
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getProgramInformation();

        assertEquals(programInfo, mTunerAdapter.getProgramInformation());
    }

    /*
     * UnitTest_getProgramInformation_3
     */

    @Test
    public void UnitTest_getProgramInformation_3() throws Exception {

        RadioManager.ProgramInfo programInfo = null;
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).getProgramInformation();

        assertEquals(programInfo, mTunerAdapter.getProgramInformation());
    }

    /*
     * UnitTest_writeDevice_1
     */

    @Test
    public void UnitTest_writeDevice_1() {
        int length = 10;
        String writeData = "AAAAAAAAAA";

        try {
            Mockito.doReturn((int)RadioCommon.STATUS_OK).when(iTuner).writeDevice(length, writeData);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        int result = mTunerAdapter.writeDevice(length, writeData);

        assertEquals(RadioCommon.STATUS_OK, result);
    }

    /*
     * UnitTest_writeDevice_2
     */

    @Test
    public void UnitTest_writeDevice_2() {
        int length = -1;
        String writeData = "AAAAAAAAAA";

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.writeDevice(length, writeData));
    }

    /*
     * UnitTest_writeDevice_3
     */

    @Test
    public void UnitTest_writeDevice_3() {
        int length = 5;
        String writeData = null;

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.writeDevice(length, writeData));
    }

    /*
     * UnitTest_writeDevice_4
     */

    @Test
    public void UnitTest_writeDevice_4() throws Exception {
        int length = 10;
        String writeData = "AAAAAAAAAA";

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).writeDevice(length, writeData);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.writeDevice(length, writeData));
    }

    /*
     * UnitTest_writeDevice_5
     */

    @Test
    public void UnitTest_writeDevice_5() throws Exception {
        int length = 10;
        String writeData = "AAAAAAAAAA";

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).writeDevice(length, writeData);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.writeDevice(length, writeData));
    }

    /*
     * UnitTest_writeDevice_6
     */

    @Test
    public void UnitTest_writeDevice_6() {
        int length = 65536;
        String writeData = "AAAAAAAAAA";

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.writeDevice(length, writeData));
    }

    /*
     * UnitTest_readDevice_1
     */

    @Test
    public void UnitTest_readDevice_1() {
        int length = 10;
        String readData = "AAAAAAAAAA";
        RadioManager.DeviceReadData deviceReadDataStub = new RadioManager.DeviceReadData(
            RadioCommon.STATUS_OK, length, readData
        );

        try {
            Mockito.doReturn(deviceReadDataStub).when(iTuner).readDevice(length, readData);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        RadioManager.DeviceReadData deviceReadData = mTunerAdapter.readDevice(length, readData);
        boolean flgEqual = deviceReadDataStub.equals(deviceReadData);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_readDevice_2
     */

    @Test
    public void UnitTest_readDevice_2() {
        int length = -1;
        String readData = "AAAAAAAAAA";
        RadioManager.DeviceReadData deviceReadDataStub = new RadioManager.DeviceReadData(
                RadioCommon.STATUS_OK, length, readData
        );

        try {
            Mockito.doReturn(deviceReadDataStub).when(iTuner).readDevice(length, readData);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        boolean result = false;
        try {
            mTunerAdapter.readDevice(length, readData);
        } catch (IllegalArgumentException ex){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_readDevice_3
     */

    @Test
    public void UnitTest_readDevice_3() {
        int length = 5;
        String readData = null;
        RadioManager.DeviceReadData deviceReadDataStub = new RadioManager.DeviceReadData(
                RadioCommon.STATUS_OK, length, readData
        );

        try {
            Mockito.doReturn(deviceReadDataStub).when(iTuner).readDevice(length, readData);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        boolean result = false;
        try {
            mTunerAdapter.readDevice(length, readData);
        } catch (IllegalArgumentException ex){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_readDevice_4
     */

    @Test
    public void UnitTest_readDevice_4() throws Exception {
        int length = 10;
        String readData = "AAAAAAAAAA";
        RadioManager.DeviceReadData deviceReadDataStub = new RadioManager.DeviceReadData(
                RadioCommon.STATUS_OK, length, readData
        );

        try {
            Mockito.doReturn(deviceReadDataStub).when(iTuner).readDevice(length, readData);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).readDevice(length, readData);

        boolean result = false;

        if(mTunerAdapter.readDevice(length, readData) == null){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_readDevice_5
     */

    @Test
    public void UnitTest_readDevice_5() throws Exception {
        int length = 10;
        String readData = "AAAAAAAAAA";
        RadioManager.DeviceReadData deviceReadDataStub = new RadioManager.DeviceReadData(
                RadioCommon.STATUS_OK, length, readData
        );

        try {
            Mockito.doReturn(deviceReadDataStub).when(iTuner).readDevice(length, readData);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).readDevice(length, readData);

        boolean result = false;

        if(mTunerAdapter.readDevice(length, readData) == null){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_readDevice_6
     */

    @Test
    public void UnitTest_readDevice_6() {
        int length = 65536;
        String readData = "AAAAAAAAAA";
        RadioManager.DeviceReadData deviceReadDataStub = new RadioManager.DeviceReadData(
                RadioCommon.STATUS_OK, length, readData
        );

        try {
            Mockito.doReturn(deviceReadDataStub).when(iTuner).readDevice(length, readData);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        boolean result = false;
        try {
            mTunerAdapter.readDevice(length, readData);
        } catch (IllegalArgumentException ex){
            result = true;
        }
        assertEquals(true, result);
    }

    /*
     * UnitTest_getSignalQualityDab_1
     */

    @Test
    public void UnitTest_getSignalQualityDab_1() {

        ArrayList<RadioManager.DiagDabSignalQuality> listStub = new ArrayList<>();
        try {
            Mockito.doReturn((List<RadioManager.DiagDabSignalQuality>)listStub).when(iTuner).getSignalQualityDab();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<RadioManager.DiagDabSignalQuality> list = mTunerAdapter.getSignalQualityDab();

        boolean flgEqual = listStub.equals(list);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getSignalQualityDab_2
     */

    @Test
    public void UnitTest_getSignalQualityDab_2() throws Exception {

        ArrayList<RadioManager.DiagDabSignalQuality> listStub = new ArrayList<>();

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getSignalQualityDab();

        assertEquals(Collections.emptyList(), mTunerAdapter.getSignalQualityDab());
    }

    /*
     * UnitTest_getSignalQualityDab_3
     */

    @Test
    public void UnitTest_getSignalQualityDab_3() throws Exception {

        ArrayList<RadioManager.DiagDabSignalQuality> listStub = new ArrayList<>();

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getSignalQualityDab();

        assertEquals(Collections.emptyList(), mTunerAdapter.getSignalQualityDab());
    }

    /**
     * UnitTest_getTunerUseState_1
     */
    @Test
    public void UnitTest_getTunerUseState_1(){
        ArrayList<RadioManager.TunerUseStatus> listStub = new ArrayList<>();
        try {
            Mockito.doReturn((List<RadioManager.TunerUseStatus>)listStub).when(iTuner).getTunerUseState();
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<RadioManager.TunerUseStatus> list = mTunerAdapter.getTunerUseState();

        boolean flgEqual = listStub.equals(list);

        assertEquals(true, flgEqual);
    }

    /**
     * UnitTest_getTunerUseState_2
     */
    @Test
    public void UnitTest_getTunerUseState_2() throws Exception {
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getTunerUseState();

        assertEquals(Collections.emptyList(), mTunerAdapter.getTunerUseState());
    }

    /**
     * UnitTest_getTunerUseState_3
     */
    @Test
    public void UnitTest_getTunerUseState_3() throws Exception {
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).getTunerUseState();

        assertEquals(Collections.emptyList(), mTunerAdapter.getTunerUseState());
    }

    /**
     * UnitTest_getVendorStatus_1
     */
    @Test
    public void UnitTest_getVendorStatus_1(){
        ArrayList<String> listStub = new ArrayList<>();
        try {
            Mockito.doReturn((List<String>)listStub).when(iTuner).getVendorStatus(1);
        } catch (RemoteException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        List<String> list = mTunerAdapter.getVendorStatus(1);

        boolean flgEqual = listStub.equals(list);

        assertEquals(true, flgEqual);
    }

    /**
     * UnitTest_getVendorStatus_2
     */
    @Test
    public void UnitTest_getVendorStatus_2() throws Exception{

        int type = 1;

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getVendorStatus(type);

        assertEquals(Collections.emptyList(), mTunerAdapter.getVendorStatus(type));
    }

    /**
     * UnitTest_getVendorStatus_3
     */
    @Test
    public void UnitTest_getVendorStatus_3() throws Exception{

        int type = 1;

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getVendorStatus(type);

        assertEquals(Collections.emptyList(), mTunerAdapter.getVendorStatus(type));
    }

    public static RadioManager.ProgramInfo createStationInfo() {

        long logicalId = 0xD313;
        @ProgramSelector.IdentifierType int logicalIdType = ProgramSelector.IDENTIFIER_TYPE_RDS_PI;
        ProgramSelector.Identifier logicalIdentifier = new ProgramSelector.Identifier(logicalIdType, logicalId);

        long physicalId = 87500;
        @ProgramSelector.IdentifierType int physicalIdType = ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY;
        ProgramSelector.Identifier physicalIdentifier = new ProgramSelector.Identifier(physicalIdType, physicalId);

        ProgramSelector.Identifier[] secondaryIds =  new ProgramSelector.Identifier[1];
        secondaryIds[0] = logicalIdentifier;
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, physicalIdentifier, secondaryIds);

        ArrayList<ProgramSelector.Identifier> aryServiceLink = new ArrayList<>();
        aryServiceLink.add(new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 0xD313));
        aryServiceLink.add(new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 0xD312));
        aryServiceLink.add(new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 0xD314));

        int broadcastInfoFlags =
            RadioManager.BROADCASTINFO_FLAG_LIVE |
            RadioManager.BROADCASTINFO_FLAG_TRAFFIC_PROGRAM |
            RadioManager.BROADCASTINFO_FLAG_TUNED;

        int signalQuality = 75;

        RadioMetadata metadata = null;

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        return new RadioManager.ProgramInfo(
            selector,
            logicalIdentifier,
            physicalIdentifier,
            aryServiceLink,
            broadcastInfoFlags,
            signalQuality,
            metadata,
            vendorInfos
        );
    }
}