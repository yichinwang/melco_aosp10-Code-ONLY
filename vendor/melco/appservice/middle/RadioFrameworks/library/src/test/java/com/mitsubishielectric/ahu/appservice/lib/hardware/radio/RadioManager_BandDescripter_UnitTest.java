package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.os.Parcel;
import java.lang.reflect.Constructor;
@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_BandDescripter_UnitTest {

    RadioManager.BandDescriptor mBandDescriptor = new RadioManager.BandDescriptor(
    RadioStandard.BAND_FM,
            87500,
            108000,
            100,
            100,
            true //必ずFMはサポート
            );

    /*
     * UnitTest_BandDescriptor_1
     */

    @Test
    public void UnitTest_BandDescriptor_1() {

        assertEquals(RadioStandard.BAND_FM, mBandDescriptor.getType());
    }

    /*
     * UnitTest_BandDescriptor_2
     */

    @Test
    public void UnitTest_BandDescriptor_2() {

        assertEquals(87500, mBandDescriptor.getLowerLimit());
    }

    /*
     * UnitTest_BandDescriptor_3
     */

    @Test
    public void UnitTest_BandDescriptor_3() {

        assertEquals(108000, mBandDescriptor.getUpperLimit());
    }

    /*
     * UnitTest_BandDescriptor_4
     */

    @Test
    public void UnitTest_BandDescriptor_4() {

        assertEquals(100, mBandDescriptor.getSpacing());
    }

    /*
     * UnitTest_BandDescriptor_5
     */

    @Test
    public void UnitTest_BandDescriptor_5() {

        assertEquals(100, mBandDescriptor.getScanSpacing());
    }

    /*
     * UnitTest_BandDescriptor_6
     */

    @Test
    public void UnitTest_BandDescriptor_6() {

        assertEquals(true, mBandDescriptor.isSupported());
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    public void UnitTest_getType_1() {

        assertEquals(RadioStandard.BAND_FM, mBandDescriptor.getType());
    }

    /*
     * UnitTest_getLowerLimit_1
     */

    @Test
    public void UnitTest_getLowerLimit_1() {

        assertEquals(87500, mBandDescriptor.getLowerLimit());
    }

    /*
     * UnitTest_getUpperLimit_1
     */

    @Test
    public void UnitTest_getUpperLimit_1() {

        assertEquals(108000, mBandDescriptor.getUpperLimit());
    }

    /*
     * UnitTest_getSpacing_1
     */

    @Test
    public void UnitTest_getSpacing_1() {

        assertEquals(100, mBandDescriptor.getSpacing());
    }

    /*
     * UnitTest_getScanSpacing_1
     */

    @Test
    public void UnitTest_getScanSpacing_1() {

        assertEquals(100, mBandDescriptor.getScanSpacing());
    }

    /*
     * UnitTest_isSupported_1
     */

    @Test
    public void UnitTest_isSupported_1() {

        assertEquals(true, mBandDescriptor.isSupported());
    }

    /*
     * UnitTest_checkSupportedFrequency_1
     */

    @Test
    public void UnitTest_checkSupportedFrequency_1() {

        assertEquals(true, mBandDescriptor.checkSupportedFrequency(87500));
    }

    /*
     * UnitTest_checkSupportedFrequency_2
     */

    @Test
    public void UnitTest_checkSupportedFrequency_2() {

        assertEquals(false, mBandDescriptor.checkSupportedFrequency(87000));//最低周波数より下の値
    }

    /*
     * UnitTest_checkSupportedFrequency_3
     */

    @Test
    public void UnitTest_checkSupportedFrequency_3() {

        assertEquals(false, mBandDescriptor.checkSupportedFrequency(108001));//最高周波数より上の値
    }

    /*
     * UnitTest_checkSupportedFrequency_4
     */

    @Test
    public void UnitTest_checkSupportedFrequency_4() {

        assertEquals(false, mBandDescriptor.checkSupportedFrequency(87550));
    }

    /*
     * UnitTest_checkSupportedFrequency_5
     */

    @Test
    public void UnitTest_checkSupportedFrequency_5() {

        assertEquals(true, mBandDescriptor.checkSupportedFrequency(87700));
    }

    /*
     * UnitTest_checkSupportedFrequency_6
     */

    @Test
    public void UnitTest_checkSupportedFrequency_6() {

        assertEquals(true, mBandDescriptor.checkSupportedFrequency(108000));
    }


    /*
     * UnitTest_BandDescriptor_7
     */

    @Test
    public void UnitTest_BandDescriptor_7() throws Exception {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.BandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.BandDescriptor parcelBandDescripter = (RadioManager.BandDescriptor)cnst.newInstance(parcel);

        assertEquals(mBandDescriptor.getType(), parcelBandDescripter.getType());
    }

    /*
     * UnitTest_BandDescriptor_8
     */

    @Test
    public void UnitTest_BandDescriptor_8() throws Exception {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.BandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.BandDescriptor parcelBandDescripter = (RadioManager.BandDescriptor)cnst.newInstance(parcel);

        assertEquals(mBandDescriptor.getLowerLimit(), parcelBandDescripter.getLowerLimit());
    }

    /*
     * UnitTest_BandDescriptor_9
     */

    @Test
    public void UnitTest_BandDescriptor_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.BandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.BandDescriptor parcelBandDescripter = (RadioManager.BandDescriptor)cnst.newInstance(parcel);

        assertEquals(mBandDescriptor.getUpperLimit(), parcelBandDescripter.getUpperLimit());
    }

    /*
     * UnitTest_BandDescriptor_10
     */

    @Test
    public void UnitTest_BandDescriptor_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.BandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.BandDescriptor parcelBandDescripter = (RadioManager.BandDescriptor)cnst.newInstance(parcel);

        assertEquals(mBandDescriptor.getSpacing(), parcelBandDescripter.getSpacing());
    }

    /*
     * UnitTest_BandDescriptor_11
     */

    @Test
    public void UnitTest_BandDescriptor_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.BandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.BandDescriptor parcelBandDescripter = (RadioManager.BandDescriptor)cnst.newInstance(parcel);

        assertEquals(mBandDescriptor.getScanSpacing(), parcelBandDescripter.getScanSpacing());
    }

    /*
     * UnitTest_BandDescriptor_12
     */

    @Test
    public void UnitTest_BandDescriptor_12() throws Exception {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.BandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.BandDescriptor parcelBandDescripter = (RadioManager.BandDescriptor)cnst.newInstance(parcel);

        assertEquals(mBandDescriptor.isSupported(), parcelBandDescripter.isSupported());
    }

    /*
     * UnitTest_createFromParcel_2
     */

    @Test
    public void UnitTest_createFromParcel_2() {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor bandDescriptor = RadioManager.BandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(true, bandDescriptor instanceof RadioManager.FmBandDescriptor);
    }

    /*
     * UnitTest_createFromParcel_3
     */

    @Test
    public void UnitTest_createFromParcel_3() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
                RadioStandard.BAND_FM_HD,
                87500,
                108000,
                100,
                100,
                true //必ずFMはサポート
        );

        Parcel parcel = Parcel.obtain();
        bandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescriptor = RadioManager.BandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(true, testBandDescriptor instanceof RadioManager.FmBandDescriptor);
    }

    /*
     * UnitTest_createFromParcel_4
     */

    @Test
    public void UnitTest_createFromParcel_4() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
                RadioStandard.BAND_AM,
                520,
                1710,
                10,
                10,
                true //必ずFMはサポート
        );

        Parcel parcel = Parcel.obtain();
        bandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescriptor = RadioManager.BandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(true, testBandDescriptor instanceof RadioManager.AmBandDescriptor);
    }

    /*
     * UnitTest_createFromParcel_5
     */

    @Test
    public void UnitTest_createFromParcel_5() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
                RadioStandard.BAND_AM_HD,
                520,
                1710,
                10,
                10,
                true //必ずFMはサポート
        );

        Parcel parcel = Parcel.obtain();
        bandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescriptor = RadioManager.BandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(true, testBandDescriptor instanceof RadioManager.AmBandDescriptor);
    }

    /*
     * UnitTest_createFromParcel_6
     */

    @Test
    public void UnitTest_createFromParcel_6() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
                RadioStandard.BAND_DAB,
                0,
                0,
                0,
                0,
                false
        );

        Parcel parcel = Parcel.obtain();
        bandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescriptor = RadioManager.BandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(true, testBandDescriptor instanceof RadioManager.DabBandDescriptor);
    }

    /*
     * UnitTest_createFromParcel_7
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_createFromParcel_7() {
        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
                10004, //　不正な値
                0,
                0,
                0,
                0,
                false
        );

        Parcel parcel = Parcel.obtain();
        bandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescriptor = RadioManager.BandDescriptor.CREATOR.createFromParcel(parcel);
    }

    /*
     * UnitTest_newArray_2
     */

    @Test
    public void UnitTest_newArray_2() {

        int size = 1;
        RadioManager.BandDescriptor[] bandDescriptors = RadioManager.BandDescriptor.CREATOR.newArray(size);
        RadioManager.BandDescriptor[] testBandDescripter = new RadioManager.BandDescriptor[size];

        assertArrayEquals(bandDescriptors, testBandDescripter);
    }

    /*
     * UnitTest_writeToParcel_10
     */

    @Test
    public void UnitTest_writeToParcel_10() {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mBandDescriptor.getType(), testBandDescripter.getType());
    }

    /*
     * UnitTest_writeToParcel_11
     */

    @Test
    public void UnitTest_writeToParcel_11() {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mBandDescriptor.getLowerLimit(), testBandDescripter.getLowerLimit());
    }

    /*
     * UnitTest_writeToParcel_12
     */

    @Test
    public void UnitTest_writeToParcel_12() {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mBandDescriptor.getUpperLimit(), testBandDescripter.getUpperLimit());
    }

    /*
     * UnitTest_writeToParcel_13
     */

    @Test
    public void UnitTest_writeToParcel_13() {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mBandDescriptor.getSpacing(), testBandDescripter.getSpacing());
    }

    /*
     * UnitTest_writeToParcel_14
     */

    @Test
    public void UnitTest_writeToParcel_14() {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mBandDescriptor.getScanSpacing(), testBandDescripter.getScanSpacing());
    }

    /*
     * UnitTest_writeToParcel_15
     */

    @Test
    public void UnitTest_writeToParcel_15() {

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mBandDescriptor.isSupported(), testBandDescripter.isSupported());
    }

    /*
     * UnitTest_writeToParcel_16
     */

    @Test
    public void UnitTest_writeToParcel_16() {

        RadioManager.BandDescriptor mBandDescriptor = new RadioManager.BandDescriptor(
                RadioStandard.BAND_FM,
                87500,
                108000,
                100,
                100,
                false //必ずFMはサポート
        );

        Parcel parcel = Parcel.obtain();
        mBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.BandDescriptor testBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mBandDescriptor.isSupported(), testBandDescripter.isSupported());
    }

    /*
     * UnitTest_describeContents_2
     */

    @Test
    public void UnitTest_describeContents_2() {

        assertEquals(0, mBandDescriptor.describeContents());
    }

    /*
     * UnitTest_toString_2
     */

    @Test
    public void UnitTest_toString_2() {

        String str = mBandDescriptor.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);

    }

    /*
     * UnitTest_hashCode_2
     */

    @Test
    public void UnitTest_hashCode_2() {

        int hash = mBandDescriptor.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);

    }

    /*
     * UnitTest_hashCode_3
     */

    @Test
    public void UnitTest_hashCode_3() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            false //必ずFMはサポートだがテスト用にfaldeを設定
            );


        int hash = bandDescriptor.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);

    }

    /*
     * UnitTest_equals_13
     */

    @Test
    public void UnitTest_equals_13() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            true //必ずFMはサポート
            );

        boolean flgEqual = bandDescriptor.equals(mBandDescriptor);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_14
     */

    @Test
    public void UnitTest_equals_14() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            true //必ずFMはサポート
            );

        boolean flgEqual = bandDescriptor.equals(bandDescriptor);

        assertEquals(true, flgEqual);

    }

    /*
     * UnitTest_equals_15
     */

    @Test
    public void UnitTest_equals_15() {

        Object target = new Object();
        boolean flgEqual = mBandDescriptor.equals(target);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_16
     */

    @Test
    public void UnitTest_equals_16() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM_HD, 
            87500, 
            108000, 
            100, 
            100, 
            true //必ずFMはサポート
            );

        boolean flgEqual = bandDescriptor.equals(mBandDescriptor);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_17
     */

    @Test
    public void UnitTest_equals_17() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            89000, 
            108000, 
            100, 
            100, 
            true //必ずFMはサポート
            );

        boolean flgEqual = bandDescriptor.equals(mBandDescriptor);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_18
     */

    @Test
    public void UnitTest_equals_18() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            101000, 
            100, 
            100, 
            true //必ずFMはサポート
            );

        boolean flgEqual = bandDescriptor.equals(mBandDescriptor);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_19
     */

    @Test
    public void UnitTest_equals_19() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            50, 
            100, 
            true //必ずFMはサポート
            );

        boolean flgEqual = bandDescriptor.equals(mBandDescriptor);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_20
     */

    @Test
    public void UnitTest_equals_20() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            50, 
            true //必ずFMはサポート
            );

        boolean flgEqual = bandDescriptor.equals(mBandDescriptor);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_21
     */

    @Test
    public void UnitTest_equals_21() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            false //必ずFMはサポートだがテスト用にfalseに設定
            );

        boolean flgEqual = bandDescriptor.equals(mBandDescriptor);

        assertEquals(false, flgEqual);

    }

    /*
     * UnitTest_equals_192
     */

    @Test
    public void UnitTest_equals_192() {

        RadioManager.BandDescriptor bandDescriptor = new RadioManager.BandDescriptor(
                RadioStandard.BAND_FM,
                87500,
                108000,
                100,
                100,
                false //必ずFMはサポートだがテスト用にfalseに設定
        );

        boolean flgEqual = bandDescriptor.equals(null);

        assertEquals(false, flgEqual);

    }

    public static RadioManager.BandDescriptor getBandDescriptor() {
        return new RadioManager.BandDescriptor(
                RadioStandard.BAND_FM,
                87500,
                108000,
                100,
                100,
                true //必ずFMはサポート
        );
    }
}