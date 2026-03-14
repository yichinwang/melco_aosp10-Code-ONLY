package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.os.Parcel;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_AmBandDescripter_UnitTest {

    RadioManager.AmBandDescriptor mAmBandDescriptor = new RadioManager.AmBandDescriptor(
            RadioStandard.BAND_AM,
            531, 
            1629, 
            9, 
            9, 
            true, //必ずFMはサポート
            false,
            false
            );

    /*
     * UnitTest_AmBandDescriptor_1
     */

    @Test
    public void UnitTest_AmBandDescriptor_1() {

        assertEquals(RadioStandard.BAND_AM, mAmBandDescriptor.getType());
    }

    /*
     * UnitTest_AmBandDescriptor_2
     */

    @Test
    public void UnitTest_AmBandDescriptor_2() {

        assertEquals(531, mAmBandDescriptor.getLowerLimit());
    }

    /*
     * UnitTest_AmBandDescriptor_3
     */

    @Test
    public void UnitTest_AmBandDescriptor_3() {

        assertEquals(1629, mAmBandDescriptor.getUpperLimit());
    }

    /*
     * UnitTest_AmBandDescriptor_4
     */

    @Test
    public void UnitTest_AmBandDescriptor_4() {

        assertEquals(9, mAmBandDescriptor.getSpacing());
    }

    /*
     * UnitTest_AmBandDescriptor_5
     */

    @Test
    public void UnitTest_AmBandDescriptor_5() {

        assertEquals(9, mAmBandDescriptor.getScanSpacing());
    }

    /*
     * UnitTest_AmBandDescriptor_6
     */

    @Test
    public void UnitTest_AmBandDescriptor_6() {

        assertEquals(true, mAmBandDescriptor.isSupported());
    }

    /*
     * UnitTest_AmBandDescriptor_7
     */

    @Test
    public void UnitTest_AmBandDescriptor_7() {

        assertEquals(false, mAmBandDescriptor.isTiSupport());
    }

    /*
     * UnitTest_AmBandDescriptor_8
     */

    @Test
    public void UnitTest_AmBandDescriptor_8() {

        assertEquals(false, mAmBandDescriptor.isTiAnnouncementSupport());
    }

    /*
     * UnitTest_isTiSupport_1
     */

    @Test
    public void UnitTest_isTiSupport_1() {

        assertEquals(false, mAmBandDescriptor.isTiSupport());
    }

    /*
     * UnitTest_isTiAnnouncementSupport_1
     */

    @Test
    public void UnitTest_isTiAnnouncementSupport_1() {

        assertEquals(false, mAmBandDescriptor.isTiAnnouncementSupport());
    }

    /*
     * UnitTest_isHdRadioSupport_1
     */

    @Test
    public void UnitTest_isHdRadioSupport_1() throws Exception {

        Field field = RadioManager.BandDescriptor.class.getDeclaredField("mType");
        field.setAccessible(true);
        field.set(mAmBandDescriptor, RadioStandard.BAND_AM_HD);

        assertEquals(true, mAmBandDescriptor.isHdRadioSupport());
    }

    /*
     * UnitTest_isHdRadioSupport_2
     */

    @Test
    public void UnitTest_isHdRadioSupport_2() {

        assertEquals(false, mAmBandDescriptor.isHdRadioSupport());
    }

    /*
     * UnitTest_AmBandDescriptor_9
     */

    @Test
    public void UnitTest_AmBandDescriptor_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mAmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.AmBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.AmBandDescriptor parcelAmDescripter = (RadioManager.AmBandDescriptor)cnst.newInstance(parcel);

        assertEquals(mAmBandDescriptor.getType(), parcelAmDescripter.getType());
        assertEquals(mAmBandDescriptor.getLowerLimit(), parcelAmDescripter.getLowerLimit());
        assertEquals(mAmBandDescriptor.getUpperLimit(), parcelAmDescripter.getUpperLimit());
        assertEquals(mAmBandDescriptor.getSpacing(), parcelAmDescripter.getSpacing());
        assertEquals(mAmBandDescriptor.getScanSpacing(), parcelAmDescripter.getScanSpacing());
        assertEquals(mAmBandDescriptor.isSupported(), parcelAmDescripter.isSupported());
    }

    /*
     * UnitTest_AmBandDescriptor_10
     */

    @Test

    public void UnitTest_AmBandDescriptor_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mAmBandDescriptor.writeToParcel(parcel, 0);
        Class<?> cls = RadioManager.AmBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.AmBandDescriptor parcelAmDescripter = (RadioManager.AmBandDescriptor)cnst.newInstance(parcel);

        assertEquals(mAmBandDescriptor.isTiSupport(), parcelAmDescripter.isTiSupport());
    }

    /*
     * UnitTest_AmBandDescriptor_11
     */

    @Test
    public void UnitTest_AmBandDescriptor_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mAmBandDescriptor.writeToParcel(parcel, 0);
        Class<?> cls = RadioManager.AmBandDescriptor.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.AmBandDescriptor parcelAmDescripter = (RadioManager.AmBandDescriptor)cnst.newInstance(parcel);

        assertEquals(mAmBandDescriptor.isTiAnnouncementSupport(), parcelAmDescripter.isTiAnnouncementSupport());
    }

    /*
     * UnitTest_createFromParcel_9
     */

    @Test
    public void UnitTest_createFromParcel_9() {

        Parcel parcel = Parcel.obtain();
        mAmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.AmBandDescriptor amBandDescriptor = RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mAmBandDescriptor, amBandDescriptor);
    }

    /*
     * UnitTest_newArray_4
     */

    @Test
    public void UnitTest_newArray_4() {

        int size = 1;
        RadioManager.AmBandDescriptor[] amBandDescriptor = RadioManager.AmBandDescriptor.CREATOR.newArray(size);
        RadioManager.AmBandDescriptor[] testAmBandDescripter = new RadioManager.AmBandDescriptor[size];

        assertArrayEquals(amBandDescriptor, testAmBandDescripter);
    }

    /*
     * UnitTest_writeToParcel_20
     */

    @Test
    public void UnitTest_writeToParcel_20() {

        Parcel parcel = Parcel.obtain();
        mAmBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.AmBandDescriptor testAmBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(mAmBandDescriptor.getType(), testAmBandDescripter.getType());
        assertEquals(mAmBandDescriptor.getLowerLimit(), testAmBandDescripter.getLowerLimit());
        assertEquals(mAmBandDescriptor.getUpperLimit(), testAmBandDescripter.getUpperLimit());
        assertEquals(mAmBandDescriptor.getSpacing(), testAmBandDescripter.getSpacing());
        assertEquals(mAmBandDescriptor.getScanSpacing(), testAmBandDescripter.getScanSpacing());
        assertEquals(mAmBandDescriptor.isSupported(), testAmBandDescripter.isSupported());
    }
    /*
     * UnitTest_writeToParcel_21
     */

    @Test
    public void UnitTest_writeToParcel_21() {

        Parcel parcel = Parcel.obtain();

        //テスト用AmBandDescriptorを作成
        RadioManager.AmBandDescriptor amBandDescriptor =
                new RadioManager.AmBandDescriptor( RadioStandard.BAND_AM,
                        531,
                        1629,
                        9,
                        9,
                        true, //必ずFMはサポート
                        true,
                        false);
        amBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.AmBandDescriptor testAmBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(true, testAmBandDescripter.isTiSupport());
    }

    /*
     * UnitTest_writeToParcel_22
     */

    @Test
    public void UnitTest_writeToParcel_22() {

        Parcel parcel = Parcel.obtain();

        //テスト用AmBandDescriptorを作成
        RadioManager.AmBandDescriptor amBandDescriptor =
                new RadioManager.AmBandDescriptor( RadioStandard.BAND_AM,
                        531,
                        1629,
                        9,
                        9,
                        true, //必ずFMはサポート
                        false,
                        false);
        amBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.AmBandDescriptor testAmBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(false, testAmBandDescripter.isTiSupport());
    }

    /*
     * UnitTest_writeToParcel_23
     */

    @Test
    public void UnitTest_writeToParcel_23() {

        Parcel parcel = Parcel.obtain();

        //テスト用AmBandDescriptorを作成
        RadioManager.AmBandDescriptor amBandDescriptor =
                new RadioManager.AmBandDescriptor( RadioStandard.BAND_AM,
                        531,
                        1629,
                        9,
                        9,
                        true, //必ずFMはサポート
                        false,
                        true);
        amBandDescriptor.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.AmBandDescriptor testAmBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);

        assertEquals(true, testAmBandDescripter.isTiAnnouncementSupport());
    }

    /*
     * UnitTest_writeToParcel_24
     */

    @Test
    public void UnitTest_writeToParcel_24() {

        Parcel parcel = Parcel.obtain();

        //テスト用AmBandDescriptorを作成
        RadioManager.AmBandDescriptor amBandDescriptor =
                new RadioManager.AmBandDescriptor( RadioStandard.BAND_AM,
                        531,
                        1629,
                        9,
                        9,
                        true, //必ずFMはサポート
                        false,
                        false);
        amBandDescriptor.writeToParcel(parcel, 0);

        RadioManager.AmBandDescriptor testAmBandDescripter =
                RadioManager.AmBandDescriptor.CREATOR.createFromParcel(parcel);
        parcel.setDataPosition(0);

        assertEquals(false, testAmBandDescripter.isTiAnnouncementSupport());
    }

    /*
     * UnitTest_describeContents_4
     */

    @Test
    public void UnitTest_describeContents_4() {

        assertEquals(0, mAmBandDescriptor.describeContents());
    }

    /*
     * UnitTest_toString_4
     */

    @Test
    public void UnitTest_toString_4() {

        String str = mAmBandDescriptor.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_5
     */

    @Test
    public void UnitTest_hashCode_5() {

        int hash = mAmBandDescriptor.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_19
     */

    @Test
    public void UnitTest_hashCode_19() {

        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM,
                531,
                1629,
                9,
                9,
                true, //必ずFMはサポート
                true,
                true
        );

        int hash = amBandDescriptor.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_28
     */

    @Test
    public void UnitTest_equals_28() {

        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
            RadioStandard.BAND_AM, 
            531, 
            1629, 
            9, 
            9, 
            true, //必ずFMはサポート
            false,
            false
            );

        boolean flgEqual = mAmBandDescriptor.equals(amBandDescriptor);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_29
     */

    @Test
    public void UnitTest_equals_29() {

        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
            RadioStandard.BAND_AM, 
            531, 
            1629, 
            9, 
            9, 
            true, //必ずFMはサポート
            false,
            false
            );

        boolean flgEqual = amBandDescriptor.equals(amBandDescriptor);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_30
     */

    @Test
    public void UnitTest_equals_30() {

        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
            RadioStandard.BAND_AM, 
            551, 
            1629, 
            9, 
            9, 
            true, //必ずFMはサポート
            false,
            false
            );

        boolean flgEqual = mAmBandDescriptor.equals(amBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_31
     */

    @Test
    public void UnitTest_equals_31() {

        RadioManager.DabBandDescriptor dabBandDescriptor =
                new RadioManager.DabBandDescriptor(
                        RadioStandard.BAND_AM,
                        531,
                        1629,
                        9,
                        9,
                        true, //必ずFMはサポート
                        null,
                        RadioStandard.SERVICELINK_TYPE_ON
                );


        boolean flgEqual = mAmBandDescriptor.equals(dabBandDescriptor);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_32
     */

    @Test
    public void UnitTest_equals_32() {

        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
            RadioStandard.BAND_AM, 
            531, 
            1629, 
            9, 
            9, 
            true, //必ずFMはサポート
            true,
            false
            );

        boolean flgEqual = mAmBandDescriptor.equals(amBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_33
     */

    @Test
    public void UnitTest_equals_33() {

        RadioManager.AmBandDescriptor amBandDescriptor = new RadioManager.AmBandDescriptor(
                RadioStandard.BAND_AM,
                531,
                1629,
                9,
                9,
                true, //必ずFMはサポート
                false,
                true
        );

        boolean flgEqual = mAmBandDescriptor.equals(amBandDescriptor);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_34
     */

    @Test
    public void UnitTest_equals_34() {

        boolean flgEqual = mAmBandDescriptor.equals(new IllegalAccessError());

        assertEquals(false, flgEqual);
    }
}




