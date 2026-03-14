package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.os.Parcel;

import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.proxy.logdog.RadioCyclicLog;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_FmBandDescripter_UnitTest {

    RadioManager.FmBandDescriptor mFmBandDescriptor = new RadioManager.FmBandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50,
            RadioStandard.RDS_TYPE_RDS
            );

    /*
     * UnitTest_FmBandDescriptor_1
     */

    @Test
    public void UnitTest_FmBandDescriptor_1() {

        assertEquals(RadioStandard.BAND_FM, mFmBandDescriptor.getType());
    }

    /*
     * UnitTest_FmBandDescriptor_2
     */

    @Test
    public void UnitTest_FmBandDescriptor_2() {

        assertEquals(87500, mFmBandDescriptor.getLowerLimit());
    }

    /*
     * UnitTest_FmBandDescriptor_3
     */

    @Test
    public void UnitTest_FmBandDescriptor_3() {

        assertEquals(108000, mFmBandDescriptor.getUpperLimit());
    }

    /*
     * UnitTest_FmBandDescriptor_4
     */

    @Test
    public void UnitTest_FmBandDescriptor_4() {

        assertEquals(100, mFmBandDescriptor.getSpacing());
    }

    /*
     * UnitTest_FmBandDescriptor_5
     */

    @Test
    public void UnitTest_FmBandDescriptor_5() {

        assertEquals(100, mFmBandDescriptor.getScanSpacing());
    }

    /*
     * UnitTest_FmBandDescriptor_6
     */

    @Test
    public void UnitTest_FmBandDescriptor_6() {

        assertEquals(true, mFmBandDescriptor.isSupported());
    }

    /*
     * UnitTest_FmBandDescriptor_7
     */

    @Test
    public void UnitTest_FmBandDescriptor_7() {

        assertEquals(RadioStandard.DEEMPHASIS_D50, mFmBandDescriptor.getDeemphasis());
    }

    /*
     * UnitTest_FmBandDescriptor_8
     */

    @Test
    public void UnitTest_FmBandDescriptor_8() {

        assertEquals(RadioStandard.RDS_TYPE_RDS, mFmBandDescriptor.getRdsType());
    }

    /*
     * UnitTest_getDeemphasis_1
     */

    @Test
    public void UnitTest_getDeemphasis_1() {

        assertEquals(RadioStandard.DEEMPHASIS_D50, mFmBandDescriptor.getDeemphasis());
    }

    /*
     * UnitTest_getRdsType_1
     */

    @Test
    public void UnitTest_getRdsType_1() {

        assertEquals(RadioStandard.RDS_TYPE_RDS, mFmBandDescriptor.getRdsType());
    }

    /*
     * UnitTest_isHdRadioSupport_1
     */

    @Test
    public void UnitTest_isHdRadioSupport_1() throws Exception {

        Field field = RadioManager.BandDescriptor.class.getDeclaredField("mType");
        field.setAccessible(true);
        field.set(mFmBandDescriptor, RadioStandard.BAND_FM_HD);

        assertEquals(true, mFmBandDescriptor.isHdRadioSupport());
    }

    /*
     * UnitTest_isHdRadioSupport_2
     */

    @Test
    public void UnitTest_isHdRadioSupport_2() {

        assertEquals(false, mFmBandDescriptor.isHdRadioSupport());
    }

    /*
     * UnitTest_FmBandDescriptor_9
     */

    @Test
    public void UnitTest_FmBandDescriptor_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mFmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.FmBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.FmBandDescriptor parcelFmDescripter = (RadioManager.FmBandDescriptor)cnst.newInstance(parcel);

        assertEquals(mFmBandDescriptor.getType(), parcelFmDescripter.getType());
        assertEquals(mFmBandDescriptor.getLowerLimit(), parcelFmDescripter.getLowerLimit());
        assertEquals(mFmBandDescriptor.getUpperLimit(), parcelFmDescripter.getUpperLimit());
        assertEquals(mFmBandDescriptor.getSpacing(), parcelFmDescripter.getSpacing());
        assertEquals(mFmBandDescriptor.getScanSpacing(), parcelFmDescripter.getScanSpacing());
        assertEquals(mFmBandDescriptor.isSupported(), parcelFmDescripter.isSupported());
    }

    /*
     * UnitTest_FmBandDescriptor_10
     */

    @Test
    public void UnitTest_FmBandDescriptor_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mFmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.FmBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.FmBandDescriptor parcelFmDescripter = (RadioManager.FmBandDescriptor)cnst.newInstance(parcel);

        assertEquals(mFmBandDescriptor.getDeemphasis(), parcelFmDescripter.getDeemphasis());
    }

    /*
     * UnitTest_FmBandDescriptor_11
     */

    @Test
    public void UnitTest_FmBandDescriptor_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mFmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.FmBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.FmBandDescriptor parcelFmDescripter = (RadioManager.FmBandDescriptor)cnst.newInstance(parcel);

        assertEquals(mFmBandDescriptor.getRdsType(), parcelFmDescripter.getRdsType());
    }

    /*
     * UnitTest_createFromParcel_8
     */

    @Test
    public void UnitTest_createFromParcel_8() {

        Parcel parcel = Parcel.obtain();
        mFmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.FmBandDescriptor fmBandDescriptor = RadioManager.FmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mFmBandDescriptor, fmBandDescriptor);
    }

    /*
     * UnitTest_newArray_3
     */

    @Test
    public void UnitTest_newArray_3() {

        int size = 1;
        RadioManager.FmBandDescriptor[] fmBandDescriptors = RadioManager.FmBandDescriptor.CREATOR.newArray(size);
        RadioManager.FmBandDescriptor[] testFmBandDescripter = new RadioManager.FmBandDescriptor[size];

        assertArrayEquals(fmBandDescriptors, testFmBandDescripter);
    }

    /*
     * UnitTest_writeToParcel_17
     */

    @Test
    public void UnitTest_writeToParcel_17() {

        Parcel parcel = Parcel.obtain();
        mFmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.FmBandDescriptor testFmBandDescripter =
                RadioManager.FmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mFmBandDescriptor.getType(), testFmBandDescripter.getType());
        assertEquals(mFmBandDescriptor.getLowerLimit(), testFmBandDescripter.getLowerLimit());
        assertEquals(mFmBandDescriptor.getUpperLimit(), testFmBandDescripter.getUpperLimit());
        assertEquals(mFmBandDescriptor.getSpacing(), testFmBandDescripter.getSpacing());
        assertEquals(mFmBandDescriptor.getScanSpacing(), testFmBandDescripter.getScanSpacing());
        assertEquals(mFmBandDescriptor.isSupported(), testFmBandDescripter.isSupported());
    }

    /*
     * UnitTest_writeToParcel_18
     */

    @Test
    public void UnitTest_writeToParcel_18() {

        Parcel parcel = Parcel.obtain();
        mFmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.FmBandDescriptor testFmBandDescripter =
                RadioManager.FmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mFmBandDescriptor.getDeemphasis(), testFmBandDescripter.getDeemphasis());
    }

    /*
     * UnitTest_writeToParcel_19
     */

    @Test
    public void UnitTest_writeToParcel_19() {

        Parcel parcel = Parcel.obtain();
        mFmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.FmBandDescriptor testFmBandDescripter =
                RadioManager.FmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mFmBandDescriptor.getRdsType(), testFmBandDescripter.getRdsType());
    }

    /*
     * UnitTest_describeContents_3
     */

    @Test
    public void UnitTest_describeContents_3() {

        assertEquals(0, mFmBandDescriptor.describeContents());
    }

    /*
     * UnitTest_toString_3
     */

    @Test
    public void UnitTest_toString_3() {

        String str = mFmBandDescriptor.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_4
     */

    @Test
    public void UnitTest_hashCode_4() {

        int hash = mFmBandDescriptor.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_23
     */

    @Test
    public void UnitTest_equals_23() {

        RadioManager.FmBandDescriptor fmBandDescriptor = new RadioManager.FmBandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50,
            RadioStandard.RDS_TYPE_RDS
            );

        boolean flgEqual = mFmBandDescriptor.equals(fmBandDescriptor);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_24
     */

    @Test
    public void UnitTest_equals_24() {

        RadioManager.FmBandDescriptor fmBandDescriptor = new RadioManager.FmBandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50,
            RadioStandard.RDS_TYPE_RDS
            );

        boolean flgEqual = fmBandDescriptor.equals(fmBandDescriptor);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_25
     */

    @Test
    public void UnitTest_equals_25() {

        RadioManager.FmBandDescriptor fmBandDescriptor = new RadioManager.FmBandDescriptor(
            RadioStandard.BAND_AM,
            87500, 
            108000, 
            100, 
            100, 
            true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50,
            RadioStandard.RDS_TYPE_RDS
            );

        boolean flgEqual = mFmBandDescriptor.equals(fmBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_26
     */

    @Test
    public void UnitTest_equals_26() {

        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_FM,
                87500,
                108000,
                100,
                100,
                true, //必ずFMはサポート
                false,
                false
        );
        boolean flgEqual = mFmBandDescriptor.equals(amBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_27
     */

    @Test
    public void UnitTest_equals_27() {

        RadioManager.FmBandDescriptor fmBandDescriptor = new RadioManager.FmBandDescriptor(
            RadioStandard.BAND_FM, 
            87500, 
            108000, 
            100, 
            100, 
            true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D75,
            RadioStandard.RDS_TYPE_RDS
            );

        boolean flgEqual = mFmBandDescriptor.equals(fmBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_28
     */

    @Test
    public void UnitTest_equals_28() {

        RadioManager.FmBandDescriptor fmBandDescriptor = new RadioManager.FmBandDescriptor(
            RadioStandard.BAND_FM,
            87500,
            108000,
            100,
            100,
            true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50,
            RadioStandard.RDS_TYPE_RBDS
            );

        boolean flgEqual = mFmBandDescriptor.equals(fmBandDescriptor);

        assertEquals(false, flgEqual);
    }
    /*
     * UnitTest_equals_173
     */

    @Test
    @Ignore("親クラスの処理で解決してしまうため試験不可")
    public void UnitTest_equals_173() {

        RadioManager.FmBandDescriptor fmBandDescriptor = new RadioManager.FmBandDescriptor(
                RadioStandard.BAND_FM,
                87500,
                108000,
                100,
                100,
                true, //必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        );


        TestFmBandDescriptor testFmBandDescriptor = new TestFmBandDescriptor(
                RadioStandard.BAND_FM,
                87500,
                108000,
                100,
                100,
                true, //必ずFMはサポート
                RadioStandard.DEEMPHASIS_D50,
                RadioStandard.RDS_TYPE_RDS
        );


        boolean flgEqual = fmBandDescriptor.equals(testFmBandDescriptor);

        assertEquals(false, flgEqual);
    }

    public class TestFmBandDescriptor extends RadioManager.FmBandDescriptor{
        TestFmBandDescriptor(@RadioStandard.Band int type, int lowerLimit, int upperLimit, int spacing, int scanSpacing, boolean supported,
                             @RadioStandard.Deemphasis int deemphasis, @RadioStandard.RdsType int rdsType) {
            super(type, lowerLimit, upperLimit, spacing, scanSpacing, supported, deemphasis, rdsType);

        }

    }
}

