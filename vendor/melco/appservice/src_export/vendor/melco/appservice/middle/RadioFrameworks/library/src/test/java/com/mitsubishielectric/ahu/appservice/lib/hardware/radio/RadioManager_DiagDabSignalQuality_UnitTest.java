package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;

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

public class RadioManager_DiagDabSignalQuality_UnitTest {

    RadioManager.DiagDabSignalQuality mDiagDabSignalQuality =
            new RadioManager.DiagDabSignalQuality(RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80, 0,0,0,0,0,0);

    /*
     * UnitTest_DiagDabSignalQuality_1
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_1() {

        assertEquals(RadioCommon.TUNER_TYPE_MAIN, mDiagDabSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_DiagDabSignalQuality_2
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_2() {

        assertEquals(174928, mDiagDabSignalQuality.getFrequency());
    }

    /*
     * UnitTest_DiagDabSignalQuality_3
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_3() {

        assertEquals(50, mDiagDabSignalQuality.getLevel());
    }

    /*
     * UnitTest_DiagDabSignalQuality_4
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_4() {

        assertEquals(70, mDiagDabSignalQuality.getSn());
    }

    /*
     * UnitTest_DiagDabSignalQuality_5
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_5() {

        assertEquals(80, mDiagDabSignalQuality.getBerSignificant());
    }

    /*
     * UnitTest_DiagDabSignalQuality_6
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_6() {

        assertEquals(0, mDiagDabSignalQuality.getBerExponent());
    }

    /*
     * UnitTest_getTypeTuner_2
     */

    @Test
    public void UnitTest_getTypeTuner_2() {

        assertEquals(RadioCommon.TUNER_TYPE_MAIN, mDiagDabSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_getFrequency_8
     */

    @Test
    public void UnitTest_getFrequency_8() {

        assertEquals(174928, mDiagDabSignalQuality.getFrequency());
    }

    /*
     * UnitTest_getLevel_3
     */

    @Test
    public void UnitTest_getLevel_3() {

        assertEquals(50, mDiagDabSignalQuality.getLevel());
    }

    /*
     * UnitTest_getSn_1
     */

    @Test
    public void UnitTest_getSn_1() {

        assertEquals(70, mDiagDabSignalQuality.getSn());
    }

    /*
     * UnitTest_getBerSignificant_1
     */

    @Test
    public void UnitTest_getBerSignificant_1() {

        assertEquals(80, mDiagDabSignalQuality.getBerSignificant());
    }

    /*
     * UnitTest_getBerExponent_1
     */

    @Test
    public void UnitTest_getBerExponent_1() {

        assertEquals(0, mDiagDabSignalQuality.getBerExponent());
    }

    /*
     * UnitTest_DiagDabSignalQuality_7
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_7() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagDabSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagDabSignalQuality parcelDiagDabSignalQuality = (RadioManager.DiagDabSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagDabSignalQuality.getTypeTuner(), parcelDiagDabSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_DiagDabSignalQuality_8
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_8() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagDabSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagDabSignalQuality parcelDiagDabSignalQuality = (RadioManager.DiagDabSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagDabSignalQuality.getFrequency(), parcelDiagDabSignalQuality.getFrequency());
    }

    /*
     * UnitTest_DiagDabSignalQuality_9
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagDabSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagDabSignalQuality parcelDiagDabSignalQuality = (RadioManager.DiagDabSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagDabSignalQuality.getLevel(), parcelDiagDabSignalQuality.getLevel());
    }

    /*
     * UnitTest_DiagDabSignalQuality_10
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagDabSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagDabSignalQuality parcelDiagDabSignalQuality = (RadioManager.DiagDabSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagDabSignalQuality.getSn(), parcelDiagDabSignalQuality.getSn());
    }

    /*
     * UnitTest_DiagDabSignalQuality_11
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagDabSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagDabSignalQuality parcelDiagDabSignalQuality = (RadioManager.DiagDabSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagDabSignalQuality.getBerSignificant(), parcelDiagDabSignalQuality.getBerSignificant());
    }

    /*
     * UnitTest_DiagDabSignalQuality_12
     */

    @Test
    public void UnitTest_DiagDabSignalQuality_12() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagDabSignalQuality.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagDabSignalQuality parcelDiagDabSignalQuality = (RadioManager.DiagDabSignalQuality)cnst.newInstance(parcel);

        assertEquals(mDiagDabSignalQuality.getBerExponent(), parcelDiagDabSignalQuality.getBerExponent());
    }

    /*
     * UnitTest_createFromParcel_20
     */

    @Test
    public void UnitTest_createFromParcel_20() {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagDabSignalQuality diagDabSignalQuality = RadioManager.DiagDabSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagDabSignalQuality, diagDabSignalQuality);
    }

    /*
     * UnitTest_newArray_15
     */

    @Test
    public void UnitTest_newArray_15() {

        int size = 1;
        RadioManager.DiagDabSignalQuality[] diagDabSignalQualities = RadioManager.DiagDabSignalQuality.CREATOR.newArray(size);
        RadioManager.DiagDabSignalQuality[] testDiagDabSignalQualities = new RadioManager.DiagDabSignalQuality[size];

        assertArrayEquals(diagDabSignalQualities, testDiagDabSignalQualities);
    }

    /*
     * UnitTest_writeToParcel_75
     */

    @Test
    public void UnitTest_writeToParcel_75() {

        Parcel parcel = Parcel.obtain();
        parcel.setDataPosition(0);
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        RadioManager.DiagDabSignalQuality testDiagDabSignalQuality =
                RadioManager.DiagDabSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagDabSignalQuality.getTypeTuner(), testDiagDabSignalQuality.getTypeTuner());
    }

    /*
     * UnitTest_writeToParcel_76
     */

    @Test
    public void UnitTest_writeToParcel_76() {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagDabSignalQuality testDiagDabSignalQuality =
                RadioManager.DiagDabSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagDabSignalQuality.getFrequency(), testDiagDabSignalQuality.getFrequency());
    }

    /*
     * UnitTest_writeToParcel_77
     */

    @Test
    public void UnitTest_writeToParcel_77() {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagDabSignalQuality testDiagDabSignalQuality =
                RadioManager.DiagDabSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagDabSignalQuality.getLevel(), testDiagDabSignalQuality.getLevel());
    }

    /*
     * UnitTest_writeToParcel_78
     */

    @Test
    public void UnitTest_writeToParcel_78() {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagDabSignalQuality testDiagDabSignalQuality =
                RadioManager.DiagDabSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagDabSignalQuality.getSn(), testDiagDabSignalQuality.getSn());
    }

    /*
     * UnitTest_writeToParcel_79
     */

    @Test
    public void UnitTest_writeToParcel_79() {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagDabSignalQuality testDiagDabSignalQuality =
                RadioManager.DiagDabSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagDabSignalQuality.getBerSignificant(), testDiagDabSignalQuality.getBerSignificant());
    }

    /*
     * UnitTest_writeToParcel_80
     */

    @Test
    public void UnitTest_writeToParcel_80() {

        Parcel parcel = Parcel.obtain();
        mDiagDabSignalQuality.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagDabSignalQuality testDiagDabSignalQuality =
                RadioManager.DiagDabSignalQuality.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagDabSignalQuality.getBerExponent(), testDiagDabSignalQuality.getBerExponent());
    }

    /*
     * UnitTest_describeContents_15
     */

    @Test
    public void UnitTest_describeContents_15() {

        assertEquals(0, mDiagDabSignalQuality.describeContents());
    }

    /*
     * UnitTest_toString_15
     */

    @Test
    public void UnitTest_toString_15() {

        String str = mDiagDabSignalQuality.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_16
     */

    @Test
    public void UnitTest_hashCode_16() {

        int hash = mDiagDabSignalQuality.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_114
     */

    @Test
    public void UnitTest_equals_114() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,0,0,0,0,0,0);

        assertEquals(true, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_115
     */

    @Test
    public void UnitTest_equals_115() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,0,0,0,0,0,0);

        assertEquals(true, diagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_116
     */

    @Test
    public void UnitTest_equals_116() {

        Object target = new Object();
        boolean flgEqual = mDiagDabSignalQuality.equals(target);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_117
     */

    @Test
    public void UnitTest_equals_117() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_SUB, 174928, 50, 60, 70, 80,0,0,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_118
     */

    @Test
    public void UnitTest_equals_118() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 293200, 50, 60, 70, 80,0,0,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_119
     */

    @Test
    public void UnitTest_equals_119() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 0, 60, 70, 80,0,0,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_120
     */

    @Test
    public void UnitTest_equals_120() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 0, 70, 80,0,0,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_121
     */

    @Test
    public void UnitTest_equals_121() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 0, 80,0,0,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_122
     */

    @Test
    public void UnitTest_equals_122() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 0,0,0,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_183
     */

    @Test
    public void UnitTest_equals_183() {

        assertEquals(false, mDiagDabSignalQuality.equals(null));
    }

    /*
     * UnitTest_equals_184
     */

    @Test
    public void UnitTest_equals_184() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,90,0,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_185
     */

    @Test
    public void UnitTest_equals_185() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,0,1,0,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_186
     */

    @Test
    public void UnitTest_equals_186() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,0,0,1,0,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_187
     */

    @Test
    public void UnitTest_equals_187() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,0,0,0,1,0,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_188
     */

    @Test
    public void UnitTest_equals_188() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,0,0,0,0,1,0);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

    /*
     * UnitTest_equals_189
     */

    @Test
    public void UnitTest_equals_189() {

        RadioManager.DiagDabSignalQuality diagDabSignalQuality = new  RadioManager.DiagDabSignalQuality
                (RadioCommon.TUNER_TYPE_MAIN, 174928, 50, 60, 70, 80,0,0,0,0,0,1);

        assertEquals(false, mDiagDabSignalQuality.equals(diagDabSignalQuality));
    }

}