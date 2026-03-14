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
public class RadioManager_DiagHistoricalData_UnitTest {

    RadioManager.DiagHistoricalData mDiagHistoricalData
            = new RadioManager.DiagHistoricalData(RadioStandard.BAND_FM, 50);

    /*
     * UnitTest_DiagHistoricalData_1
     */

    @Test
    public void UnitTest_DiagHistoricalData_1() {

        assertEquals(RadioStandard.BAND_FM, mDiagHistoricalData.getBand());
    }

    /*
     * UnitTest_DiagHistoricalData_2
     */

    @Test
    public void UnitTest_DiagHistoricalData_2() {

        assertEquals(50, mDiagHistoricalData.getTotalusagetime());
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    public void UnitTest_getBand_1() {

        assertEquals(RadioStandard.BAND_FM, mDiagHistoricalData.getBand());
    }

    /*
     * UnitTest_getTotalusagetime_1
     */

    @Test
    public void UnitTest_getTotalusagetime_1() {

        assertEquals(50, mDiagHistoricalData.getTotalusagetime());
    }

    /*
     * UnitTest_DiagHistoricalData_3
     */

    @Test
    public void UnitTest_DiagHistoricalData_3() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagHistoricalData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagHistoricalData.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagHistoricalData parcelDiagHistoricalData = (RadioManager.DiagHistoricalData)cnst.newInstance(parcel);

        assertEquals(mDiagHistoricalData.getBand(), parcelDiagHistoricalData.getBand());
    }

    /*
     * UnitTest_DiagHistoricalData_4
     */

    @Test
    public void UnitTest_DiagHistoricalData_4() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagHistoricalData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagHistoricalData.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagHistoricalData parcelDiagHistoricalData = (RadioManager.DiagHistoricalData)cnst.newInstance(parcel);

        assertEquals(mDiagHistoricalData.getTotalusagetime(), parcelDiagHistoricalData.getTotalusagetime());
    }

    /*
     * UnitTest_createFromParcel_16
     */

    @Test
    public void UnitTest_createFromParcel_17() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagHistoricalData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagHistoricalData diagHistoricalData = RadioManager.DiagHistoricalData.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagHistoricalData, diagHistoricalData);
    }

    /*
     * UnitTest_newArray_12
     */

    @Test
    public void UnitTest_newArray_12() {

        int size = 1;
        RadioManager.DiagHistoricalData[] diagHistoricalData = RadioManager.DiagHistoricalData.CREATOR.newArray(size);
        RadioManager.DiagHistoricalData[] testdiagHistoricalData = new RadioManager.DiagHistoricalData[size];

        assertArrayEquals(diagHistoricalData, testdiagHistoricalData);
    }

    /*
     * UnitTest_writeToParcel_68
     */

    @Test
    public void UnitTest_writeToParcel_68() {

        Parcel parcel = Parcel.obtain();
        mDiagHistoricalData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagHistoricalData testDiagHistoricalData =
                RadioManager.DiagHistoricalData.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagHistoricalData.getBand(), testDiagHistoricalData.getBand());
    }

    /*
     * UnitTest_writeToParcel_69
     */

    @Test
    public void UnitTest_writeToParcel_69() {

        Parcel parcel = Parcel.obtain();
        mDiagHistoricalData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagHistoricalData testDiagHistoricalData =
                RadioManager.DiagHistoricalData.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagHistoricalData.getTotalusagetime(), testDiagHistoricalData.getTotalusagetime());
    }

    /*
     * UnitTest_describeContents_12
     */

    @Test
    public void UnitTest_describeContents_12() {

        assertEquals(0, mDiagHistoricalData.describeContents());
    }

    /*
     * UnitTest_toString_12
     */

    @Test
    public void UnitTest_toString_12() {

        String str = mDiagHistoricalData.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_13
     */

    @Test
    public void UnitTest_hashCode_13() {

        int hash = mDiagHistoricalData.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_99
     */
    @Test
    public void UnitTest_equals_99() {

        RadioManager.DiagHistoricalData diagHistoricalData = new RadioManager.DiagHistoricalData
            (RadioStandard.BAND_FM, 50);

        assertEquals(true, mDiagHistoricalData.equals(diagHistoricalData));
    }

    /*
     * UnitTest_equals_100
     */
    @Test
    public void UnitTest_equals_100() {

        RadioManager.DiagHistoricalData diagHistoricalData = new RadioManager.DiagHistoricalData
            (RadioStandard.BAND_FM, 50);

        assertEquals(true, diagHistoricalData.equals(diagHistoricalData));
    }

    /*
     * UnitTest_equals_101
     */
    @Test
    public void UnitTest_equals_101() {

        Object target = new Object();
        boolean flgEqual = mDiagHistoricalData.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_102
     */
    @Test
    public void UnitTest_equals_102() {

        RadioManager.DiagHistoricalData diagHistoricalData = new RadioManager.DiagHistoricalData
            (RadioStandard.BAND_AM, 50);

        assertEquals(false, mDiagHistoricalData.equals(diagHistoricalData));
    }

    /*
     * UnitTest_equals_103
     */
    @Test
    public void UnitTest_equals_103() {

        RadioManager.DiagHistoricalData diagHistoricalData = new RadioManager.DiagHistoricalData
            (RadioStandard.BAND_FM, 100);

        assertEquals(false, mDiagHistoricalData.equals(diagHistoricalData));
    }

    /*
     * UnitTest_equals_175
     */
    @Test
    public void UnitTest_equals_175() {
        assertEquals(false, mDiagHistoricalData.equals(null));
    }

}