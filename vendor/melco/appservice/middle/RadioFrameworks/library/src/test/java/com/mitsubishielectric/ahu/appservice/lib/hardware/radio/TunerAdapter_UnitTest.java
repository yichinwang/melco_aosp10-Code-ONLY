package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.os.IInterface;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ITuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.TunerCallbackAdapter;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.LogUtil;

import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.booleanThat;
import static org.mockito.ArgumentMatchers.matches;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({android.os.Bundle.class, LogUtil.HwLog.class,Bitmap.class})
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
@Config(sdk = 27)
public class TunerAdapter_UnitTest {

    @Mock
    ITuner iTuner = Mockito.mock(ITuner.class);

    @Mock
    TunerCallbackAdapter callbackAdapter = Mockito.mock(TunerCallbackAdapter.class);

    @Mock
    RadioManager.VariantCoding variantCoding = Mockito.mock(RadioManager.VariantCoding.class);

    TunerAdapterMock mTunerAdapter;

    public class TunerAdapterMock extends TunerAdapter {
        public TunerAdapterMock(ITuner tuner, TunerCallbackAdapter callback,
                                RadioManager.BandDescriptor[] descriptors) {
            super(tuner, callback, descriptors);
        }

        /*public int getBand() {
            return RadioStandard.BAND_FM;
        }*/
    };

    @Before
    public void setup() {

        // FM/AM/DABは必ず入れる
        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                null, RadioStandard.SERVICELINK_TYPE_ON // 全ての種別を強制有効
        ));


        mTunerAdapter = new TunerAdapterMock(iTuner, callbackAdapter,
                bands.toArray(new RadioManager.BandDescriptor[bands.size()]));
    }

    /*
     * UnitTest_TunerAdapter_1
     */

    @Test
    public void UnitTest_TunerAdapter_1() throws Exception {

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mTuner");
        field.setAccessible(true);

        assertEquals(iTuner, field.get(mTunerAdapter));
    }

    /*
     * UnitTest_TunerAdapter_2
     */

    @Test
    public void UnitTest_TunerAdapter_2() throws Exception {

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mCallback");
        field.setAccessible(true);

        assertEquals(callbackAdapter, field.get(mTunerAdapter));
    }

    /*
     * UnitTest_TunerAdapter_3
     */

    @Test
    public void UnitTest_TunerAdapter_3() throws Exception {

        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor
                (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, false, false);

        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor
                (RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                        RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor
                (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                        null, RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding vCoding = new RadioManager.VariantCoding(am, fm, dab);
        boolean flgEqual = false;

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mCodings");
        field.setAccessible(true);
        RadioManager.VariantCoding destCoding = (RadioManager.VariantCoding)field.get(mTunerAdapter);
        flgEqual = vCoding.equals(destCoding);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_TunerAdapter_4
     */

    @Test
    public void UnitTest_TunerAdapter_4() throws Exception {

        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor
                (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, false, false);

        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor
                (RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                        RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor
                (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                        null, RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding vCoding = new RadioManager.VariantCoding(am, fm, dab);
        boolean flgEqual = false;

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mCodings");
        field.setAccessible(true);
        RadioManager.VariantCoding destCoding = (RadioManager.VariantCoding)field.get(mTunerAdapter);
        flgEqual = vCoding.equals(destCoding);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_TunerAdapter_5
     */

    @Test
    public void UnitTest_TunerAdapter_5() throws Exception {

        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor
                (RadioStandard.BAND_AM_HD, 531, 1629, 9, 9, true, false, false);

        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor
                (RadioStandard.BAND_FM_HD, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                        RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor
                (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                        null, RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding vCoding = new RadioManager.VariantCoding(am, fm, dab);

        // FM/AM/DABは必ず入れる
        int len = 5;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM_HD, 87500, 10800, 100, 100, true,
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM_HD, 531, 1629, 9, 9, true,
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB, 0, 0, 0, 0, false,
                null, RadioStandard.SERVICELINK_TYPE_ON // 全ての種別を強制有効
        ));

        TunerAdapterMock mTunerAdapter = new TunerAdapterMock(iTuner, callbackAdapter,
                bands.toArray(new RadioManager.BandDescriptor[bands.size()]));

        boolean flgEqual = false;

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mCodings");
        field.setAccessible(true);
        RadioManager.VariantCoding destCoding = (RadioManager.VariantCoding)field.get(mTunerAdapter);
        flgEqual = vCoding.equals(destCoding);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_TunerAdapter_6
     */

    @Test
    public void UnitTest_TunerAdapter_6() throws Exception {

        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor
                (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, false, false);

        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor
                (RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                        RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor
                (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                        null, RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding vCoding = new RadioManager.VariantCoding(am, fm, dab);
        boolean flgEqual = false;

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mCodings");
        field.setAccessible(true);
        RadioManager.VariantCoding destCoding = (RadioManager.VariantCoding)field.get(mTunerAdapter);
        flgEqual = vCoding.equals(destCoding);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_TunerAdapter_7
     */

    @Test
    public void UnitTest_TunerAdapter_7() throws Exception {

        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor
                (RadioStandard.BAND_AM_HD, 531, 1629, 9, 9, true, false, false);

        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor
                (RadioStandard.BAND_FM_HD, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                        RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor
                (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                        null, RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding vCoding = new RadioManager.VariantCoding(am, fm, dab);

        // FM/AM/DABは必ず入れる
        int len = 5;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(RadioStandard.BAND_FM_HD, 87500, 10800, 100, 100, true,
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM_HD, 531, 1629, 9, 9, true,
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB, 0, 0, 0, 0, false,
                null, RadioStandard.SERVICELINK_TYPE_ON // 全ての種別を強制有効
        ));

        TunerAdapterMock mTunerAdapter = new TunerAdapterMock(iTuner, callbackAdapter,
                bands.toArray(new RadioManager.BandDescriptor[bands.size()]));

        boolean flgEqual = false;

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mCodings");
        field.setAccessible(true);
        RadioManager.VariantCoding destCoding = (RadioManager.VariantCoding)field.get(mTunerAdapter);
        flgEqual = vCoding.equals(destCoding);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_TunerAdapter_8
     */

    @Test
    public void UnitTest_TunerAdapter_8() throws Exception {

        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor
                (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, false, false);

        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor
                (RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                        RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor
                (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                        null, RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding vCoding = new RadioManager.VariantCoding(am, fm, dab);
        boolean flgEqual = false;

        Field field = TunerAdapterMock.class.getSuperclass().getDeclaredField("mCodings");
        field.setAccessible(true);
        RadioManager.VariantCoding destCoding = (RadioManager.VariantCoding)field.get(mTunerAdapter);
        flgEqual = vCoding.equals(destCoding);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_TunerAdapter_9
     */

    @Test(expected =IllegalArgumentException.class)
    public void UnitTest_TunerAdapter_9() throws Exception {

        int len = 3;
        List<RadioManager.BandDescriptor> bands = new ArrayList<>(len);

        // FMのBandDescriptor作成
        bands.add(new RadioManager.FmBandDescriptor(55, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS));
        // AMのBandDescriptor作成
        bands.add(new RadioManager.AmBandDescriptor(RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        ));
        // DABのBandDescriptor作成
        // TODO DABはDAB実装時に考えること
        bands.add(new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                null, RadioStandard.SERVICELINK_TYPE_ON // 全ての種別を強制有効
        ));

        TunerAdapterMock testTunerAdapter = new TunerAdapterMock(iTuner, callbackAdapter,
                bands.toArray(new RadioManager.BandDescriptor[bands.size()]));
    }

    /*
     * UnitTest_close_1
     */

    @Test
    public void UnitTest_close_1() throws Exception {

        Field field = TunerAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mTunerAdapter, true);

        mTunerAdapter.close();
    }


    /*
     * UnitTest_close_2
     */

    @Test
    public void UnitTest_close_2() throws Exception {
        Mockito.doThrow(new RemoteException(("ITuner.closed is called"))).when(iTuner).close();
        mTunerAdapter.close();
    }


    /*
     * UnitTest_close_3
     */

    @Test
    public void UnitTest_close_3() throws Exception {
        Field field = TunerAdapter.class.getDeclaredField("mIsClosed");
        field.setAccessible(true);
        field.set(mTunerAdapter, false);

        mTunerAdapter.close();
    }
    /*
     * UnitTest_setAmFmRegionConfig_1
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_1() throws Exception {

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        Mockito.when(iTuner.setAmFmRegionConfig(am, fm)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.setAmFmRegionConfig(am, fm));
    }

    /*
     * UnitTest_setAmFmRegionConfig_2
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_2() throws Exception {

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = null;

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        Mockito.when(iTuner.setAmFmRegionConfig(am, fm)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setAmFmRegionConfig(am, fm));
    }

    /*
     * UnitTest_setAmFmRegionConfig_3
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_3() throws Exception {

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = null;

        Mockito.when(iTuner.setAmFmRegionConfig(am, fm)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setAmFmRegionConfig(am, fm));
    }

    /*
     * UnitTest_setAmFmRegionConfig_4
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_4() throws Exception {

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        // Mockito.when(iTuner.setAmFmRegionConfig(am, fm)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setAmFmRegionConfig(am, fm);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setAmFmRegionConfig(am, fm));
    }

    /*
     * UnitTest_setAmFmRegionConfig_5
     */

    @Test
    public void UnitTest_setAmFmRegionConfig_5() throws Exception {

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        // Mockito.when(iTuner.setAmFmRegionConfig(am, fm)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).setAmFmRegionConfig(am, fm);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setAmFmRegionConfig(am, fm));
    }

    /*
     * UnitTest_setDabRegionConfig_1
     */

    @Test
    public void UnitTest_setDabRegionConfig_1() throws Exception {

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));
        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB, 174928, 293200, 1712, 1712, false, // 必ずDABは非サポート
                map, RadioStandard.SERVICELINK_TYPE_ON);

        Mockito.when(iTuner.setDabRegionConfig(dab)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.setDabRegionConfig(dab));
    }

    /*
     * UnitTest_setDabRegionConfig_2
     */

    @Test
    public void UnitTest_setDabRegionConfig_2() throws Exception {

        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = null;

        Mockito.when(iTuner.setDabRegionConfig(dab)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setDabRegionConfig(dab));
    }

    /*
     * UnitTest_setDabRegionConfig_3
     */

    @Test
    public void UnitTest_setDabRegionConfig_3() throws Exception {

        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                null, RadioStandard.SERVICELINK_TYPE_ON);

        Mockito.when(iTuner.setDabRegionConfig(dab)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setDabRegionConfig(dab));
    }

    /*
     * UnitTest_setDabRegionConfig_4
     */

    @Test
    @Ignore("非対応")
    public void UnitTest_setDabRegionConfig_4() throws Exception {

        HashMap<String, Integer> map = new HashMap<String, Integer>();

        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                map, RadioStandard.SERVICELINK_TYPE_ON);

        Mockito.when(iTuner.setDabRegionConfig(dab)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setDabRegionConfig(dab));
    }

    /*
     * UnitTest_setDabRegionConfig_5
     */

    @Test
    public void UnitTest_setDabRegionConfig_5() throws Exception {

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));
        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB, 174928, 293200, 1712, 1712, false, // 必ずDABは非サポート
                map, RadioStandard.SERVICELINK_TYPE_ON);

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setDabRegionConfig(dab);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setDabRegionConfig(dab));
    }

    /*
     * UnitTest_setDabRegionConfig_6
     */

    @Test
    public void UnitTest_setDabRegionConfig_6() throws Exception {

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));
        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(
                RadioStandard.BAND_DAB, 174928, 293200, 1712, 1712, false, // 必ずDABは非サポート
                map, RadioStandard.SERVICELINK_TYPE_ON);

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).setDabRegionConfig(dab);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setDabRegionConfig(dab));
    }

    /*
     * UnitTest_Step_1
     */

    @Test
    public void UnitTest_Step_1() throws Exception {

        Mockito.when(mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500, 1)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500));
    }

    /*
     * UnitTest_Step_2
     */

    @Test
    public void UnitTest_Step_2() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.step(55, false, 87500));//direction 無効な値
    }

    /*
     * UnitTest_Scan_1
     */

    @Test
    public void UnitTest_Scan_1() throws Exception {

        Mockito.when(iTuner.scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER));
    }

    /*
     * UnitTest_Scan_2
     */

    @Test
    public void UnitTest_Scan_2() throws Exception {

        //Mock
        Mockito.when(iTuner.scan(99, RadioCommon.TUNER_SCAN_TYPE_FORETUNER)).thenReturn(RadioCommon.STATUS_BAD_VALUE);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.scan(99, RadioCommon.TUNER_SCAN_TYPE_FORETUNER));//band 無効な値
    }

    /*
     * UnitTest_Scan_3
     */

    @Test
    public void UnitTest_Scan_3() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.scan(RadioStandard.BAND_FM, 5));//tunerScanType 無効な値
    }

    /*
     * UnitTest_Scan_4
     */

    @Test
    public void UnitTest_Scan_4() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER));
    }

    /*
     * UnitTest_Scan_5
     */

    @Test
    public void UnitTest_Scan_5() throws Exception {

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.scan(RadioStandard.BAND_FM, RadioCommon.TUNER_SCAN_TYPE_FORETUNER));
    }

    /*
     * UnitTest_seek_1
     */

    @Test
    public void UnitTest_seek_1() throws Exception {

        Mockito.when(iTuner.seek(RadioCommon.DIRECTION_UP, false, 87500)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.seek(RadioCommon.DIRECTION_UP, false, 87500));//tunerScanType 無効な値
    }

    /*
     * UnitTest_seek_2
     */

    @Test
    public void UnitTest_seek_2() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.seek(55, false, 87500));//direction 無効な値
    }

    /*
     * UnitTest_seek_3
     */

    @Test
    public void UnitTest_seek_3() throws Exception {

        Field field = TunerAdapter.class.getDeclaredField("mCodings");
        field.setAccessible(true);
        field.set(mTunerAdapter, variantCoding);

        Mockito.when(iTuner.seek(RadioCommon.DIRECTION_UP, true, 87500)).thenReturn(RadioCommon.STATUS_BAD_VALUE);
        Mockito.when(variantCoding.isSupportedSubChannel(RadioStandard.BAND_FM)).thenReturn(true);
        Mockito.when(variantCoding.isSupportedFrequency(RadioStandard.BAND_FM, 87500)).thenReturn(true);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.seek(RadioCommon.DIRECTION_UP, true, 87500));
    }

    /*
     * UnitTest_seek_4
     */

    @Test
    public void UnitTest_seek_4() throws Exception {

        Mockito.when(iTuner.seek(RadioCommon.DIRECTION_UP, false, 87500)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.seek(RadioCommon.DIRECTION_UP, false, 87500));//tunerScanType 無効な値
    }

    /*
     * UnitTest_seek_5
     */

    @Test
    public void UnitTest_seek_5() throws Exception {
        int direction = RadioCommon.DIRECTION_UP;
        boolean skipSubChannel = false;
        int startFrequencyKhz = 87500;

        Mockito.when(iTuner.seek(direction, skipSubChannel, startFrequencyKhz)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).seek(direction, skipSubChannel, startFrequencyKhz);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.seek(direction, skipSubChannel, startFrequencyKhz));//tunerScanType 無効な値
    }

    /*
     * UnitTest_seek_6
     */

    @Test
    public void UnitTest_seek_6() throws Exception {
        int direction = RadioCommon.DIRECTION_UP;
        boolean skipSubChannel = false;
        int startFrequencyKhz = 87500;

        Mockito.when(iTuner.seek(direction, skipSubChannel, startFrequencyKhz)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).seek(direction, skipSubChannel, startFrequencyKhz);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.seek(direction, skipSubChannel, startFrequencyKhz));//tunerScanType 無効な値
    }

    /*
     * UnitTest_tune_1
     */
    @Test
    public void UnitTest_tune_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Mockito.when(mTunerAdapter.tune(selector,RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.tune(RadioStandard.BAND_FM, 87500, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_tune_2
     */

    @Test
    public void UnitTest_tune_2() throws Exception {

        //Mock
        ProgramSelector selector = ProgramSelector.createFrequencySelector(55, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Mockito.when(mTunerAdapter.tune(selector,RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_BAD_VALUE);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tune(55, 87500, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));//band 無効な値
    }

    /*
     * UnitTest_tune_3
     */

    @Test
    public void UnitTest_tune_3() throws Exception {

        //Mock
        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 50, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Mockito.when(mTunerAdapter.tune(selector,RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_BAD_VALUE);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tune(RadioStandard.BAND_FM, 50, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));//frequency 無効な値
    }

    /*
     * UnitTest_tune_4
     */

    @Test
    public void UnitTest_tune_4() throws Exception {

        //Mock
        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Mockito.when(mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.tune(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_tune_5
     */

    @Test
    public void UnitTest_tune_5() throws Exception {

        //Mock
        ProgramSelector selector = ProgramSelector.createFrequencySelector(55, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Mockito.when(mTunerAdapter.tune(selector,RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_BAD_VALUE);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tune(55, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));//band 無効な値
    }

    /*
     * UnitTest_tune_6
     */

    @Test
    public void UnitTest_tune_6() throws Exception {

        //Mock
        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 1000000, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Mockito.when(mTunerAdapter.tune(selector,RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_BAD_VALUE);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tune(RadioStandard.BAND_FM, 1000000, RadioStandard.HDRADIO_SUBCHANNEL_OFF, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));//frequency 無効な値
    }

    /*
     * UnitTest_tune_7
     */

    @Test
    public void UnitTest_tune_7() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tune(RadioStandard.BAND_FM, 87500, 100, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));//subChannel 無効な値
    }

    /*
     * UnitTest_tune_8
     */

    @Test
    public void UnitTest_tune_8() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.tune(serviceId, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_tune_9
     */

    @Test
    public void UnitTest_tune_9() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        RadioManager.ServiceId serviceId2 = null;
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(iTuner.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tune(serviceId2, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_tune_10
     */

    @Test
    public void UnitTest_tune_10() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tune(selector, 5));//muteType 無効な値
    }

    /*
     * UnitTest_tune_11
     */

    @Test
    public void UnitTest_tune_11() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_tune_12
     */

    @Test
    public void UnitTest_tune_12() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_OK);

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_tune_13
     */

    @Test
    public void UnitTest_tune_13() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON)).thenReturn(RadioCommon.STATUS_OK);

        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.tune(selector, RadioCommon.MUTE_TYPE_AUDIOMUTE_ON));
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_1
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_1() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(iTuner.tuneInterruptAnnouncement(selector, 0)).thenReturn(RadioCommon.STATUS_OK);

        //assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.tuneInterruptAnnouncement(serviceId));  //LADIR1528対応
    }

    /*
     * UnitTest_cancel_1
     */

    @Test
    public void UnitTest_cancel_1() throws Exception {

        Mockito.when(iTuner.cancel(RadioManager.CANCEL_TYPE_CANCEL)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }


    /*
     * UnitTest_cancel_2
     */

    @Test
    public void UnitTest_cancel_2() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.cancel(5));//CancelType無効な値
    }

    /*
     * UnitTest_cancel_3
     */

    @Test
    public void UnitTest_cancel_3() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancel_4
     */

    @Test
    public void UnitTest_cancel_4() throws Exception {

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).cancel(RadioManager.CANCEL_TYPE_CANCEL);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.cancel(RadioManager.CANCEL_TYPE_CANCEL));
    }

    /*
     * UnitTest_cancelStep_1
     * //LADIR-1529対応
     */

//    @Test
//    public void UnitTest_cancelStep_1() throws Exception {
//
//        Mockito.when(mTunerAdapter.cancel(RadioManager.CANCEL_TYPE_CANCEL)).thenReturn(RadioCommon.STATUS_OK);
//        //assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.cancelStep(RadioManager.CANCEL_TYPE_CANCEL));
//    }

    /*
     * UnitTest_cancelScan_1
     * //LADIR-1529対応
     */

//    @Test
//    public void UnitTest_cancelScan_1() throws Exception {
//
//        Mockito.when(mTunerAdapter.cancel(RadioManager.CANCEL_TYPE_CANCEL)).thenReturn(RadioCommon.STATUS_OK);
//        //assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.cancelScan(RadioManager.CANCEL_TYPE_CANCEL));
//    }

    /*
     * UnitTest_cancelSeek_1
     * //LADIR-1529対応
     */

//    @Test
//    public void UnitTest_cancelSeek_1() throws Exception {
//
//        Mockito.when(mTunerAdapter.cancel(RadioManager.CANCEL_TYPE_CANCEL)).thenReturn(RadioCommon.STATUS_OK);
//        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.cancelSeek(RadioManager.CANCEL_TYPE_CANCEL));
//    }


    /*
     * UnitTest_cancelAnnouncement_1
     */

    @Test
    public void UnitTest_cancelAnnouncement_1() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(iTuner.cancelAnnouncement(selector, 0)).thenReturn(RadioCommon.STATUS_OK);

        //assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.cancelAnnouncement(serviceId));     //LADIR1528対応
    }

    /*
     * UnitTest_getProgramInformation_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getProgramInformation_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.when(callbackAdapter.getCurrentProgramInfo()).thenReturn(programInfo);
        RadioManager.ProgramInfo[] programInfos = { programInfo };

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.getProgramInformation(programInfos));
    }

    /*
     * UnitTest_getProgramInformation_2
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getProgramInformation_2() throws Exception {
        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.when(callbackAdapter.getCurrentProgramInfo()).thenReturn(programInfo);
        RadioManager.ProgramInfo[] programInfos = { programInfo,  programInfo};
        RadioManager.ProgramInfo[] programInfoNull = null;

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.getProgramInformation(programInfos));//lengthが1以上の場合
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.getProgramInformation(programInfoNull));//nullの場合
    }

    /*
     * UnitTest_getProgramInformation_4
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getProgramInformation_4() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.when(iTuner.getProgramInformation()).thenReturn(null);
        Mockito.when(callbackAdapter.getCurrentProgramInfo()).thenReturn(null);
        RadioManager.ProgramInfo[] programInfos = { programInfo };

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.getProgramInformation(programInfos));
    }

    /*
     * UnitTest_getProgramInformation_5
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getProgramInformation_5() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.when(iTuner.getProgramInformation()).thenReturn(programInfo);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getProgramInformation();
        Mockito.when(callbackAdapter.getCurrentProgramInfo()).thenReturn(null);
        RadioManager.ProgramInfo[] programInfos = { programInfo };

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.getProgramInformation(programInfos));
    }

    /*
     * UnitTest_getProgramInformation_6
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getProgramInformation_6() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.when(iTuner.getProgramInformation()).thenReturn(programInfo);
        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getProgramInformation();
        Mockito.when(callbackAdapter.getCurrentProgramInfo()).thenReturn(null);
        RadioManager.ProgramInfo[] programInfos = { programInfo };

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.getProgramInformation(programInfos));
    }

    /*
     * UnitTest_getStationLogoImage_1
     */

    @Test
    public void UnitTest_getStationLogoImage_1() throws Exception {

        int id = 1;
        Bitmap bitmap = Mockito.mock(Bitmap.class);

        Mockito.when(iTuner.getStationLogoImage(id)).thenReturn(bitmap);
        Bitmap testBitmap = mTunerAdapter.getStationLogoImage(id);
        assertEquals(true, testBitmap instanceof Bitmap);
    }

    /*
     * UnitTest_getStationLogoImage_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_getStationLogoImage_2() {

        assertEquals(null, mTunerAdapter.getStationLogoImage(RadioManager.STATIONLOGO_INVALID_IMAGE));
    }

    /*
     * UnitTest_getStationLogoImage_3
     */

    @Test
    public void UnitTest_getStationLogoImage_3() throws Exception {
        int id = 1;
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getStationLogoImage(id);
        assertEquals(null, mTunerAdapter.getStationLogoImage(id));
    }

    /*
     * UnitTest_getStationLogoImage_4
     */

    @Test
    public void UnitTest_getStationLogoImage_4() throws Exception {
        int id = 1;
        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getStationLogoImage(id);
        assertEquals(null, mTunerAdapter.getStationLogoImage(id));
    }

    /*
     * UnitTest_getStationLogoImage_5
     */

    @Test
    public void UnitTest_getStationLogoImage_5() throws Exception {
        int id = 1;
        Mockito.doThrow(new UnsupportedOperationException("not supported:")).when(iTuner).getStationLogoImage(id);
        assertEquals(null, mTunerAdapter.getStationLogoImage(id));
    }

    /*
     * UnitTest_getAlbumArtImage_1
     */


    @Test
    public void UnitTest_getAlbumArtImage_1() throws Exception {

        int id = 1;
        Bitmap bitmap = Mockito.mock(Bitmap.class);

        Mockito.when(iTuner.getAlbumArtImage(id)).thenReturn(bitmap);
        Bitmap testBitmap = mTunerAdapter.getAlbumArtImage(id);

        assertEquals(true, testBitmap instanceof Bitmap);
    }

    /*
     * UnitTest_getAlbumArtImage_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_getAlbumArtImage_2() throws Exception {

        assertEquals(null, mTunerAdapter.getAlbumArtImage(RadioManager.STATIONLOGO_INVALID_IMAGE));
    }

    /*
     * UnitTest_getAlbumArtImage_3
     */

    @Test
    public void UnitTest_getAlbumArtImage_3() throws Exception {
        int id = 1;
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getAlbumArtImage(id);
        assertEquals(null, mTunerAdapter.getAlbumArtImage(id));
    }

    /*
     * UnitTest_getAlbumArtImage_4
     */

    @Test
    public void UnitTest_getAlbumArtImage_4() throws Exception {
        int id = 1;
        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getAlbumArtImage(id);
        assertEquals(null, mTunerAdapter.getAlbumArtImage(id));
    }

    /*
     * UnitTest_getAlbumArtImage_5
     */

    @Test
    public void UnitTest_getAlbumArtImage_5() throws Exception {
        int id = 1;
        Mockito.doThrow(new UnsupportedOperationException("not supported:")).when(iTuner).getAlbumArtImage(id);
        assertEquals(null, mTunerAdapter.getAlbumArtImage(id));
    }

    /*
     * UnitTest_getStationList_1
     */

    @Test
    public void UnitTest_getStationList_1() throws Exception {

        Field field = TunerAdapter.class.getDeclaredField("mCodings");
        field.setAccessible(true);
        field.set(mTunerAdapter, variantCoding);

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);
        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();

        Mockito.when(variantCoding.isSupportedBand(RadioStandard.BAND_FM)).thenReturn(true);
        Mockito.when(iTuner.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING)).thenReturn(list);

        assertEquals(list, mTunerAdapter.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING));
    }

    /*
     * UnitTest_getStationList_2
     * FWではBandの判定は行わないため空のリストを返す
     */

    @Test
    public void UnitTest_getStationList_2() throws Exception {

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();

        Mockito.when(iTuner.getStationList(filters, 55, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING)).thenReturn(list);

        assertEquals(list, mTunerAdapter.getStationList(filters, 55, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING)); //band無効な値
    }

    /*
     * UnitTest_getStationList_3
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_getStationList_3() throws Exception {

        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();
        mTunerAdapter.getStationList(filters, RadioStandard.BAND_FM, 9, RadioCommon.SORT_ORDER_ASCENDING);  //sortMode無効な値
    }

    /*
     * UnitTest_getStationList_4
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_getStationList_4() throws Exception {

        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();

        mTunerAdapter.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, 9); //orderMode無効な値
    }

    /*
     * UnitTest_getStationList_5
     */

    @Test
    public void UnitTest_getStationList_5() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();

        Mockito.when(mTunerAdapter.getStationList(anyInt(), anyInt(), anyInt(), Mockito.eq(false))).thenReturn(list);
        //assertEquals(list, mTunerAdapter.getStationList(RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING));   //LADIR1528対応
    }

    /*
     * UnitTest_getStationList_6
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getStationList_6() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);

        Mockito.when(mTunerAdapter.getStationList(Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
        assertEquals(list, mTunerAdapter.getStationList(RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, true));
    }

    /*
     * UnitTest_getStationList_7
     */

    @Test
    public void UnitTest_getStationList_7() throws Exception {

        Field field = TunerAdapter.class.getDeclaredField("mCodings");
        field.setAccessible(true);
        field.set(mTunerAdapter, variantCoding);

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);
        List<StationList.Filter> filters = new ArrayList<StationList.Filter>();

        Mockito.when(variantCoding.isSupportedBand(RadioStandard.BAND_FM)).thenReturn(true);
        Mockito.when(iTuner.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING)).thenReturn(list);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING);

        assertEquals(Collections.emptyList(), mTunerAdapter.getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING));
    }

    /*
     * UnitTest_getStationList_8
     */

    @Test
    public void UnitTest_getStationList_8() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);
//
//        Mockito.when(mTunerAdapter.getStationList((List<StationList.Filter>) Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
//        Mockito.doThrow(new IllegalArgumentException("Can't function:")).when(iTuner).getStationList(filters, RadioStandard.BAND_FM, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING);

        assertEquals(Collections.emptyList(), mTunerAdapter.getStationList(RadioStandard.BAND_FM, 100, RadioCommon.SORT_ORDER_ASCENDING, true));
    }

    /*
     * UnitTest_getStationListOnFilterByPty_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getStationListOnFilterByPty_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);

        Mockito.when(mTunerAdapter.getStationList(Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
        assertEquals(list, mTunerAdapter.getStationListOnFilterByPty(RadioStandard.BAND_FM, RadioStandard.RDS_PTY_NEWS, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, true));
    }

    /*
     * UnitTest_getStationListOnFilterByPty_2
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_getStationListOnFilterByPty_2() throws Exception {

        //ptyは不正な値
        mTunerAdapter.getStationListOnFilterByPty(RadioStandard.BAND_FM, 100, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, true);
    }

    /*
     * UnitTest_getStationListOnFilterByPty_3
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getStationListOnFilterByPty_3() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);

        Mockito.when(mTunerAdapter.getStationList(Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
        assertEquals(Collections.emptyList(), mTunerAdapter.getStationListOnFilterByPty(RadioStandard.BAND_FM, RadioStandard.RDS_PTY_NEWS, 100, RadioCommon.SORT_ORDER_ASCENDING, true));
    }

    /*
     * UnitTest_getStationListOnFilterByPty_4
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getStationListOnFilterByPty_4() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);

        Mockito.when(mTunerAdapter.getStationList(Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
        assertEquals(list, mTunerAdapter.getStationListOnFilterByPty(RadioStandard.BAND_FM, RadioStandard.RDS_PTY_NEWS, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, false));
    }

    /*
     * UnitTest_getStationListOnFilterByEnsemble_1
     */
    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getStationListOnFilterByEnsemble_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);

        Mockito.when(mTunerAdapter.getStationList(Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
        assertEquals(list, mTunerAdapter.getStationListOnFilterByEnsemble(RadioStandard.BAND_FM, 123, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, true));
    }

    /*
     * UnitTest_getStationListOnFilterByEnsemble_2
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getStationListOnFilterByEnsemble_2() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);

        Mockito.when(mTunerAdapter.getStationList(Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
        assertEquals(Collections.emptyList(), mTunerAdapter.getStationListOnFilterByEnsemble(RadioStandard.BAND_FM, 123, 100, RadioCommon.SORT_ORDER_ASCENDING, true));
    }

    /*
     * UnitTest_getStationListOnFilterByEnsemble_3
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getStationListOnFilterByEnsemble_3() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);

        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> list = new ArrayList<RadioManager.ProgramInfo>();
        list.add(programInfo);

        Mockito.when(mTunerAdapter.getStationList(Mockito.anyObject(), Mockito.eq(RadioStandard.BAND_FM), Mockito.eq(RadioCommon.SORT_MODE_FREQUENCY), Mockito.eq(RadioCommon.SORT_ORDER_ASCENDING) )).thenReturn(list);
        assertEquals(list, mTunerAdapter.getStationListOnFilterByEnsemble(RadioStandard.BAND_FM, 123, RadioCommon.SORT_MODE_FREQUENCY, RadioCommon.SORT_ORDER_ASCENDING, false));
    }

    /*
     * UnitTest_getAf_1
     */

    @Test
    public void UnitTest_getAf_1() throws Exception {

        Mockito.when(iTuner.getAf()).thenReturn(RadioStandard.AF_TYPE_ON);
        assertEquals(RadioStandard.AF_TYPE_ON, mTunerAdapter.getAf());
    }

    /*
     * UnitTest_getAf_2
     */

    @Test
    public void UnitTest_getAf_2() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getAf();
        assertEquals(RadioStandard.AF_TYPE_OFF, mTunerAdapter.getAf());
    }

    /*
     * UnitTest_getAf_3
     */

    @Test
    public void UnitTest_getAf_3() throws Exception {

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getAf();
        assertEquals(RadioStandard.AF_TYPE_OFF, mTunerAdapter.getAf());
    }

    /*
     * UnitTest_getHdRadio_1
     */

    @Test
    public void UnitTest_getHdRadio_1() throws Exception {

        Mockito.when(iTuner.getHdRadio()).thenReturn(RadioStandard.HDRADIO_TYPE_ON);
        assertEquals(RadioStandard.HDRADIO_TYPE_ON, mTunerAdapter.getHdRadio());
    }

    /*
     * UnitTest_getHdRadio_2
     */

    @Test
    public void UnitTest_getHdRadio_2() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getHdRadio();
        assertEquals(RadioStandard.HDRADIO_TYPE_OFF, mTunerAdapter.getHdRadio());
    }

    /*
     * UnitTest_getHdRadio_3
     */

    @Test
    public void UnitTest_getHdRadio_3() throws Exception {

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getHdRadio();
        assertEquals(RadioStandard.HDRADIO_TYPE_OFF, mTunerAdapter.getHdRadio());
    }

    /*
     * UnitTest_getHdRadio_4
     */

    @Test
    public void UnitTest_getHdRadio_4() throws Exception {

        Mockito.doThrow(new UnsupportedOperationException("Not Supported:")).when(iTuner).getHdRadio();
        assertEquals(RadioStandard.HDRADIO_TYPE_OFF, mTunerAdapter.getHdRadio());
    }

    /*
     * UnitTest_getServiceLink_1
     */

    @Test
    public void UnitTest_getServiceLink_1() throws Exception {

        Mockito.when(iTuner.getServiceLink()).thenReturn(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB);
        assertEquals(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB, mTunerAdapter.getServiceLink());
    }

    /*
     * UnitTest_getServiceLink_2
     */

    @Test
    public void UnitTest_getServiceLink_2() throws Exception {

        Mockito.when(iTuner.getServiceLink()).thenReturn(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getServiceLink();
        assertEquals(RadioStandard.SERVICELINK_TYPE_OFF, mTunerAdapter.getServiceLink());
    }

    /*
     * UnitTest_getServiceLink_3
     */

    @Test
    public void UnitTest_getServiceLink_3() throws Exception {

        Mockito.when(iTuner.getServiceLink()).thenReturn(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB);
        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getServiceLink();
        assertEquals(RadioStandard.SERVICELINK_TYPE_OFF, mTunerAdapter.getServiceLink());
    }

    /*
     * UnitTest_setAf_1
     */

    @Test
    public void UnitTest_setAf_1() throws Exception {

        Mockito.when(iTuner.setAf(RadioStandard.AF_TYPE_AF)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.setAf(RadioStandard.AF_TYPE_AF));
    }

    /*
     * UnitTest_setAf_2
     */

    @Test
    public void UnitTest_setAf_2() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setAf(100));//無効な値
    }

    /*
     * UnitTest_setAf_3
     */

    @Test
    public void UnitTest_setAf_3() throws Exception {

        int afMode = RadioStandard.AF_TYPE_AF;
        Mockito.when(iTuner.setAf(afMode)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setAf(afMode);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setAf(afMode));
    }

    /*
     * UnitTest_setAf_4
     */

    @Test
    public void UnitTest_setAf_4() throws Exception {

        int afMode = RadioStandard.AF_TYPE_AF;
        Mockito.when(iTuner.setAf(afMode)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).setAf(afMode);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setAf(afMode));
    }

    /*
     * UnitTest_setHdRadio_1
     */

    @Test
    public void UnitTest_setHdRadio_1() throws Exception {

        Mockito.when(iTuner.setHdRadio(RadioStandard.HDRADIO_TYPE_ON)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.setHdRadio(RadioStandard.HDRADIO_TYPE_ON));
    }

    /*
     * UnitTest_setHdRadio_2
     */

    @Test
    public void UnitTest_setHdRadio_2() throws Exception {

        //無効な値
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setHdRadio(100));
    }

    /*
     * UnitTest_setHdRadio_3
     */

    @Test
    public void UnitTest_setHdRadio_3() throws Exception {

        int hdRadioMode = RadioStandard.HDRADIO_TYPE_ON;
        Mockito.when(iTuner.setHdRadio(hdRadioMode)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setHdRadio(hdRadioMode);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setHdRadio(hdRadioMode));
    }

    /*
     * UnitTest_setHdRadio_4
     */

    @Test
    public void UnitTest_setHdRadio_4() throws Exception {

        int hdRadioMode = RadioStandard.HDRADIO_TYPE_ON;
        Mockito.when(iTuner.setHdRadio(hdRadioMode)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).setHdRadio(hdRadioMode);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setHdRadio(hdRadioMode));
    }

    /*
     * UnitTest_setServiceLink_1
     */

    @Test
    public void UnitTest_setServiceLink_1() throws Exception {

        Mockito.when(iTuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB));
    }

    /*
     * UnitTest_setServiceLink_2
     */

    @Test
    public void UnitTest_setServiceLink_2() throws Exception {

        //不正な値
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setServiceLink(100));
    }

    /*
     * UnitTest_setServiceLink_3
     */

    @Test
    public void UnitTest_setServiceLink_3() throws Exception {

        Mockito.when(iTuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB));
    }

    /*
     * UnitTest_setServiceLink_4
     */

    @Test
    public void UnitTest_setServiceLink_4() throws Exception {

        Mockito.when(iTuner.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setServiceLink(RadioStandard.SERVICELINK_TYPE_HADRLINK_DAB_DAB));
    }

    /*
     * UnitTest_getVariantCoding_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getVariantCoding_1() throws Exception {

        //AmBandDescripter
        RadioManager.AmBandDescriptor am = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM, 531, 1629, 9, 9, true, // 必ずAMはサポート
                false, // TI Support (japan only)
                false // TI Announcement Support (japan only)
        );

        //FmBandDescripter
        RadioManager.FmBandDescriptor fm = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM, 87500, 10800, 100, 100, true, // 必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        //DabBandDescripter
        RadioManager.DabBandDescriptor dab = new RadioManager.DabBandDescriptor(RadioStandard.BAND_DAB, 0, 0, 0, 0, false, // 必ずDABは非サポート
                null, RadioStandard.SERVICELINK_TYPE_ON // 全ての種別を強制有効
        );

        RadioManager.VariantCoding testVariantCoding = new RadioManager.VariantCoding(am, fm, dab);
        RadioManager.VariantCoding variantCoding = mTunerAdapter.getVariantCoding();

        assertEquals(true, testVariantCoding.equals(variantCoding));
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getBand_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.when(callbackAdapter.getCurrentProgramInfo()).thenReturn(programInfo);
        assertEquals(RadioStandard.BAND_FM, mTunerAdapter.getBand());

    }

    /*
     * UnitTest_getBand_2
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_getBand_2() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = null;

        Mockito.when(callbackAdapter.getCurrentProgramInfo()).thenReturn(programInfo);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.getBand());

    }

    /*
     * UnitTest_setBand_1
     */

    @Test
    public void UnitTest_setBand_1() throws Exception {

        Mockito.when(iTuner.setBand(RadioStandard.BAND_FM)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.setBand(RadioStandard.BAND_FM));
    }

    /*
     * UnitTest_setBand_2
     */

    @Test
    public void UnitTest_setBand_2() throws Exception {

        //Mock
        Mockito.when(iTuner.setBand(55)).thenReturn(RadioCommon.STATUS_BAD_VALUE);

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setBand(55));  //band 無効な値
    }

    /*
     * UnitTest_setBand_3
     */

    @Test
    public void UnitTest_setBand_3() throws Exception {

        int band = RadioStandard.BAND_FM;
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setBand(band);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setBand(band));
    }

    /*
     * UnitTest_setBand_4
     */

    @Test
    public void UnitTest_setBand_4() throws Exception {

        int band = RadioStandard.BAND_FM;
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).setBand(band);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setBand(band));
    }

    /*
     * UnitTest_setMetaDataFilter_1
     */

    @Test
    public void UnitTest_setMetaDataFilter_1() throws Exception {

        List<String> keys = new ArrayList<String>();
        Mockito.when(iTuner.setMetaDataFilter(keys)).thenReturn(RadioCommon.STATUS_BAD_VALUE);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setMetaDataFilter(keys));
    }

    /*
     * UnitTest_setMetaDataFilter_2
     */

    @Test
    public void UnitTest_setMetaDataFilter_2() throws Exception {

        List<String> keys = new ArrayList<String>();
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).setMetaDataFilter(keys);
        assertEquals(RadioCommon.STATUS_ERROR, mTunerAdapter.setMetaDataFilter(keys));
    }

    /*
     * UnitTest_isAntennaConnected_1
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_isAntennaConnected_1() throws Exception {

        Mockito.when(callbackAdapter.isAntennaConnected()).thenReturn(true);
        assertEquals(true, mTunerAdapter.isAntennaConnected());
    }

    /*
     * UnitTest_hasControl_1
     */

    @Test
    public void UnitTest_hasControl_1() throws Exception {

        Mockito.when(iTuner.isClosed()).thenReturn(false);
        assertEquals(true, mTunerAdapter.hasControl());
    }

    /*
     * UnitTest_hasControl_2
     */

    @Test
    public void UnitTest_hasControl_2() throws Exception {

        Mockito.when(iTuner.isClosed()).thenReturn(false);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).isClosed();
        assertEquals(false, mTunerAdapter.hasControl());
    }

    /*
     * UnitTest_hasControl_3
     */

    @Test
    public void UnitTest_hasControl_3() throws Exception {

        Mockito.when(iTuner.isClosed()).thenReturn(true);
        assertEquals(false, mTunerAdapter.hasControl());
    }

    /*
     * UnitTest_Step_5
     */

    @Test
    public void UnitTest_Step_5() throws Exception {

        Mockito.when(mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500));
    }

    /*
     * UnitTest_Step_6
     */

    @Test
    public void UnitTest_Step_6() throws Exception {

        Field field = TunerAdapter.class.getDeclaredField("mCodings");
        field.setAccessible(true);
        field.set(mTunerAdapter, variantCoding);

        Mockito.when(iTuner.step(RadioCommon.DIRECTION_UP, true, 87500, 1)).thenReturn(RadioCommon.STATUS_OK);
        Mockito.when(variantCoding.isSupportedSubChannel(RadioStandard.BAND_FM)).thenReturn(true);
        Mockito.when(variantCoding.isSupportedFrequency(RadioStandard.BAND_FM, 87500)).thenReturn(true);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.step(RadioCommon.DIRECTION_UP, true, 87500));
    }

    /*
     * UnitTest_Step_7
     */

    @Test
    public void UnitTest_Step_7() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.step(5, false, 87500, 1));//Direction無効な値
    }

    /*
     * UnitTest_Step_8
     */

    @Test
    public void UnitTest_Step_8() throws Exception {

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500, 1));//Dir
    }

    /*
     * UnitTest_Step_9
     */

    @Test
    public void UnitTest_Step_9() throws Exception {
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).step(RadioCommon.DIRECTION_UP, false, 87500, 1);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500, 1));//Dir
    }

    /*
     * UnitTest_Step_10
     */

    @Test
    public void UnitTest_Step_10() throws Exception {
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).step(RadioCommon.DIRECTION_UP, false, 87500, 1);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500, 1));//Dir
    }

    /*
     * UnitTest_setPhaseDiversity_1
     */

    @Test
    public void UnitTest_setPhaseDiversity_1() throws Exception {

        Mockito.when(iTuner.setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_ON)).thenReturn(RadioCommon.STATUS_OK);
        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_ON));
    }

    /*
     * UnitTest_setPhaseDiversity_2
     */

    @Test
    public void UnitTest_setPhaseDiversity_2() throws Exception {

        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.setPhaseDiversity(5));//RadioCommon.PhaseDiversityType無効な値
    }

    /*
     * UnitTest_setPhaseDiversity_3
     */

    @Test
    public void UnitTest_setPhaseDiversity_3() throws Exception {

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_ON);
        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_ON));
    }

    /*
     * UnitTest_setPhaseDiversity_4
     */

    @Test
    public void UnitTest_setPhaseDiversity_4() throws Exception {

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_ON);
        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.setPhaseDiversity(RadioCommon.PHASEDIVERSITY_TYPE_ON));
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_2
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_2() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(iTuner.tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.tuneInterruptAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_3
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_3() throws Exception {

        RadioManager.ServiceId serviceId = null;
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tuneInterruptAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));//RadioManager.ServiceIdがnullの場合
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_4
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_4() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.tuneInterruptAnnouncement(serviceId, 3001));//RadioAnnouncement.Typeが無効の場合
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_5
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_5() throws Exception {
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.tuneInterruptAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_tuneInterruptAnnouncement_6
     */

    @Test
    public void UnitTest_tuneInterruptAnnouncement_6() throws Exception {
        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).tuneInterruptAnnouncement(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.tuneInterruptAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_cancelAnnouncement_2
     */

    @Test
    public void UnitTest_cancelAnnouncement_2() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.when(iTuner.cancelAnnouncement(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM)).thenReturn(RadioCommon.STATUS_OK);

        assertEquals(RadioCommon.STATUS_OK, mTunerAdapter.cancelAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_cancelAnnouncement_3
     */

    @Test
    public void UnitTest_cancelAnnouncement_3() throws Exception {

        RadioManager.ServiceId serviceId = null;
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.cancelAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));//RadioManager.ServiceIdがnullの場合
    }

    /*
     * UnitTest_cancelAnnouncement_4
     */

    @Test
    public void UnitTest_cancelAnnouncement_4() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        assertEquals(RadioCommon.STATUS_BAD_VALUE, mTunerAdapter.cancelAnnouncement(serviceId, 3001));//RadioAnnouncement.Typeが無効の場合
    }

    /*
     * UnitTest_cancelAnnouncement_5
     */

    @Test
    public void UnitTest_cancelAnnouncement_5() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).cancelAnnouncement(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM);

        assertEquals(RadioCommon.STATUS_INVALID_OPERATION, mTunerAdapter.cancelAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_cancelAnnouncement_6
     */

    @Test
    public void UnitTest_cancelAnnouncement_6() throws Exception {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId(RadioStandard.BAND_FM, 0, 87500, 0, 1);
        ProgramSelector selector = ProgramSelector.createServiceIdSelector(serviceId);
        Mockito.doThrow(new RemoteException("Can't function:")).when(iTuner).cancelAnnouncement(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM);

        assertEquals(RadioCommon.STATUS_DEAD_OBJECT, mTunerAdapter.cancelAnnouncement(serviceId, RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_getLinkProgramInformation_1
     */

    @Test
    public void UnitTest_getLinkProgramInformation_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.when(iTuner.getLinkProgramInformation()).thenReturn(programInfo);
        RadioManager.ProgramInfo programInfos = mTunerAdapter.getLinkProgramInformation();

        assertEquals(true, programInfos instanceof RadioManager.ProgramInfo);

    }

    /*
     * UnitTest_getLinkProgramInformation_2
     */

    @Test
    public void UnitTest_getLinkProgramInformation_2() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getLinkProgramInformation();

        assertEquals(null, mTunerAdapter.getLinkProgramInformation());

    }

    /*
     * UnitTest_getLinkProgramInformation_3
     */

    @Test
    public void UnitTest_getLinkProgramInformation_3() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getLinkProgramInformation();

        assertEquals(null, mTunerAdapter.getLinkProgramInformation());

    }

    /*
     * UnitTest_getLinkProgramList_1
     */

    @Test
    public void UnitTest_getLinkProgramList_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> linkProgramList = new ArrayList<>();
        linkProgramList.add(programInfo);
        Mockito.when(iTuner.getLinkProgramList()).thenReturn(linkProgramList);

        assertEquals(linkProgramList, mTunerAdapter.getLinkProgramList());
    }

    /*
     * UnitTest_getLinkProgramList_2
     */

    @Test
    public void UnitTest_getLinkProgramList_2() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> linkProgramList = new ArrayList<>();
        linkProgramList.add(programInfo);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getLinkProgramList();

        assertEquals(Collections.emptyList(), mTunerAdapter.getLinkProgramList());
    }

    /*
     * UnitTest_getLinkProgramList_3
     */

    @Test
    public void UnitTest_getLinkProgramList_3() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector.Identifier mIdentifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        List<ProgramSelector.Identifier> mServiceLinkId = new ArrayList<ProgramSelector.Identifier>();
        mServiceLinkId.add(mIdentifier);
        RadioManager.ProgramInfo programInfo = new RadioManager.ProgramInfo(selector, mIdentifier, mIdentifier, mServiceLinkId, 0, 0, null, null);

        List<RadioManager.ProgramInfo> linkProgramList = new ArrayList<>();
        linkProgramList.add(programInfo);
        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getLinkProgramList();

        assertEquals(Collections.emptyList(), mTunerAdapter.getLinkProgramList());
    }

    /*
     * UnitTest_getCurrentEpgList_1
     */

    @Test
    public void UnitTest_getCurrentEpgList_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        List<RadioManager.EpgInfo> epgInfoList = new ArrayList<RadioManager.EpgInfo>();
        RadioManager.EpgList epgList = new RadioManager.EpgList(selector, epgInfoList);
        Mockito.when(iTuner.getCurrentEpgList()).thenReturn(epgList);

        assertEquals(epgList, mTunerAdapter.getCurrentEpgList());
    }

    /*
     * UnitTest_getCurrentEpgList_2
     */

    @Test
    public void UnitTest_getCurrentEpgList_2() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        List<RadioManager.EpgInfo> epgInfoList = new ArrayList<RadioManager.EpgInfo>();
        RadioManager.EpgList epgList = new RadioManager.EpgList(selector, epgInfoList);
        Mockito.doThrow(new IllegalStateException("Can't function:")).when(iTuner).getCurrentEpgList();

        assertEquals(null, mTunerAdapter.getCurrentEpgList());
    }

    /*
     * UnitTest_getCurrentEpgList_3
     */

    @Test
    public void UnitTest_getCurrentEpgList_3() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        List<RadioManager.EpgInfo> epgInfoList = new ArrayList<RadioManager.EpgInfo>();
        RadioManager.EpgList epgList = new RadioManager.EpgList(selector, epgInfoList);
        Mockito.doThrow(new RemoteException("service died:")).when(iTuner).getCurrentEpgList();

        assertEquals(null, mTunerAdapter.getCurrentEpgList());
    }

}