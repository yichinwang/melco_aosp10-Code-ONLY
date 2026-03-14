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
public class RadioManager_DiagAntennaStatus_UnitTest {

    RadioManager.DiagAntennaStatus mDiagAntennaStatus =
            new RadioManager.DiagAntennaStatus(87500, 50, 60, 70, 80);

    /*
     * UnitTest_DiagAntennaStatus_1
     */

    @Test
    public void UnitTest_DiagAntennaStatus_1() {

        assertEquals(87500, mDiagAntennaStatus.getFrequency());
    }

    /*
     * UnitTest_DiagAntennaStatus_2
     */

    @Test
    public void UnitTest_DiagAntennaStatus_2() {

        assertEquals(50, mDiagAntennaStatus.getAntenna());
    }

    /*
     * UnitTest_DiagAntennaStatus_3
     */

    @Test
    public void UnitTest_DiagAntennaStatus_3() {

        assertEquals(60, mDiagAntennaStatus.getPhantomSupplyVoltage());
    }

    /*
     * UnitTest_DiagAntennaStatus_4
     */

    @Test
    public void UnitTest_DiagAntennaStatus_4() {

        assertEquals(70, mDiagAntennaStatus.getPhantomSupplyCurrent());
    }

    /*
     * UnitTest_DiagAntennaStatus_5
     */

    @Test
    public void UnitTest_DiagAntennaStatus_5() {

        assertEquals(80, mDiagAntennaStatus.getAntennaStatus());
    }

    /*
     * UnitTest_getFrequency_1
     */

    @Test
    public void UnitTest_getFrequency_1() {

        assertEquals(87500, mDiagAntennaStatus.getFrequency());
    }

    /*
     * UnitTest_getAntenna_1
     */

    @Test
    public void UnitTest_getAntenna_1() {

        assertEquals(50, mDiagAntennaStatus.getAntenna());
    }

    /*
     * UnitTest_getPhantomSupplyVoltage_1
     */

    @Test
    public void UnitTest_getPhantomSupplyVoltage_1() {

        assertEquals(60, mDiagAntennaStatus.getPhantomSupplyVoltage());
    }

    /*
     * UnitTest_getPhantomSupplyVoltage_1
     */

    @Test
    public void UnitTest_getPhantomSupplyCurrent_1() {

        assertEquals(70, mDiagAntennaStatus.getPhantomSupplyCurrent());
    }

    /*
     * UnitTest_getAntennaStatus_1
     */

    @Test
    public void UnitTest_getAntennaStatus_1() {

        assertEquals(80, mDiagAntennaStatus.getAntennaStatus());
    }

    /*
     * UnitTest_DiagAntennaStatus_6
     */

    @Test
    public void UnitTest_DiagAntennaStatus_6() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAntennaStatus.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAntennaStatus parcelDiagAntennaStatus = (RadioManager.DiagAntennaStatus)cnst.newInstance(parcel);

        assertEquals(mDiagAntennaStatus.getFrequency(), parcelDiagAntennaStatus.getFrequency());
    }

    /*
     * UnitTest_DiagAntennaStatus_7
     */

    @Test
    public void UnitTest_DiagAntennaStatus_7() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAntennaStatus.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAntennaStatus parcelDiagAntennaStatus = (RadioManager.DiagAntennaStatus)cnst.newInstance(parcel);

        assertEquals(mDiagAntennaStatus.getAntenna(), parcelDiagAntennaStatus.getAntenna());
    }

    /*
     * UnitTest_DiagAntennaStatus_8
     */

    @Test
    public void UnitTest_DiagAntennaStatus_8() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAntennaStatus.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAntennaStatus parcelDiagAntennaStatus = (RadioManager.DiagAntennaStatus)cnst.newInstance(parcel);

        assertEquals(mDiagAntennaStatus.getPhantomSupplyVoltage(), parcelDiagAntennaStatus.getPhantomSupplyVoltage());
    }

    /*
     * UnitTest_DiagAntennaStatus_9
     */

    @Test
    public void UnitTest_DiagAntennaStatus_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAntennaStatus.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAntennaStatus parcelDiagAntennaStatus = (RadioManager.DiagAntennaStatus)cnst.newInstance(parcel);

        assertEquals(mDiagAntennaStatus.getPhantomSupplyCurrent(), parcelDiagAntennaStatus.getPhantomSupplyCurrent());
    }


    /*
     * UnitTest_DiagAntennaStatus_10
     */

    @Test
    public void UnitTest_DiagAntennaStatus_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DiagAntennaStatus.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DiagAntennaStatus parcelDiagAntennaStatus = (RadioManager.DiagAntennaStatus)cnst.newInstance(parcel);

        assertEquals(mDiagAntennaStatus.getAntenna(), parcelDiagAntennaStatus.getAntenna());
    }

    /*
     * UnitTest_createFromParcel_15
     */

    @Test
    public void UnitTest_createFromParcel_15() {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAntennaStatus diagAntennaStatus = RadioManager.DiagAntennaStatus.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAntennaStatus, diagAntennaStatus);
    }

    /*
     * UnitTest_newArray_11
     */

    @Test
    public void UnitTest_newArray_11() {

        int size = 1;
        RadioManager.DiagAntennaStatus[] diagAntennaStatuses = RadioManager.DiagAntennaStatus.CREATOR.newArray(size);
        RadioManager.DiagAntennaStatus[] testDiagAntennaStatuses = new RadioManager.DiagAntennaStatus[size];

        assertArrayEquals(diagAntennaStatuses, testDiagAntennaStatuses);
    }

    /*
     * UnitTest_writeToParcel_63
     */

    @Test
    public void UnitTest_writeToParcel_63() {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAntennaStatus testDiagAntennaStatus =
                RadioManager.DiagAntennaStatus.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAntennaStatus.getFrequency(), testDiagAntennaStatus.getFrequency());
    }

    /*
     * UnitTest_writeToParcel_64
     */

    @Test
    public void UnitTest_writeToParcel_64() {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAntennaStatus testDiagAntennaStatus =
                RadioManager.DiagAntennaStatus.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAntennaStatus.getAntenna(), testDiagAntennaStatus.getAntenna());
    }

    /*
     * UnitTest_writeToParcel_65
     */

    @Test
    public void UnitTest_writeToParcel_65() {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAntennaStatus testDiagAntennaStatus =
                RadioManager.DiagAntennaStatus.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAntennaStatus.getPhantomSupplyVoltage(), testDiagAntennaStatus.getPhantomSupplyVoltage());
    }

    /*
     * UnitTest_writeToParcel_66
     */

    @Test
    public void UnitTest_writeToParcel_66() {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAntennaStatus testDiagAntennaStatus =
                RadioManager.DiagAntennaStatus.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAntennaStatus.getPhantomSupplyCurrent(), testDiagAntennaStatus.getPhantomSupplyCurrent());
    }

    /*
     * UnitTest_writeToParcel_67
     */

    @Test
    public void UnitTest_writeToParcel_67() {

        Parcel parcel = Parcel.obtain();
        mDiagAntennaStatus.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DiagAntennaStatus testDiagAntennaStatus =
                RadioManager.DiagAntennaStatus.CREATOR.createFromParcel(parcel);

        assertEquals(mDiagAntennaStatus.getAntennaStatus(), testDiagAntennaStatus.getAntennaStatus());
    }

    /*
     * UnitTest_describeContents_11
     */
    @Test
    public void UnitTest_describeContents_11() {

        assertEquals(0, mDiagAntennaStatus.describeContents());
    }

    /*
     * UnitTest_toString_11
     */
    @Test
    public void UnitTest_toString_11() {

        String str = mDiagAntennaStatus.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_12
     */
    @Test
    public void UnitTest_hashCode_12() {

        int hash = mDiagAntennaStatus.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_91
     */
    @Test
    public void UnitTest_equals_91() {

        RadioManager.DiagAntennaStatus diagAntennaStatus = new RadioManager.DiagAntennaStatus
            (87500, 50, 60, 70, 80);

        assertEquals(true, mDiagAntennaStatus.equals(diagAntennaStatus));
    }

    /*
     * UnitTest_equals_92
     */
    @Test
    public void UnitTest_equals_92() {

        RadioManager.DiagAntennaStatus diagAntennaStatus = new RadioManager.DiagAntennaStatus
            (87500, 50, 60, 70, 80);

        assertEquals(true, diagAntennaStatus.equals(diagAntennaStatus));
    }

    /*
     * UnitTest_equals_93
     */
    @Test
    public void UnitTest_equals_93() {

        Object target = new Object();
        boolean flgEqual = mDiagAntennaStatus.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_94
     */
    @Test
    public void UnitTest_equals_94() {

        RadioManager.DiagAntennaStatus diagAntennaStatus = new RadioManager.DiagAntennaStatus
            (90000, 50, 60, 70, 80);

        assertEquals(false, mDiagAntennaStatus.equals(diagAntennaStatus));
    }

    /*
     * UnitTest_equals_95
     */
    @Test
    public void UnitTest_equals_95() {

        RadioManager.DiagAntennaStatus diagAntennaStatus = new RadioManager.DiagAntennaStatus
            (87500, 60, 60, 70, 80);

        assertEquals(false, mDiagAntennaStatus.equals(diagAntennaStatus));
    }

    /*
     * UnitTest_equals_96
     */
    @Test
    public void UnitTest_equals_96() {

        RadioManager.DiagAntennaStatus diagAntennaStatus = new RadioManager.DiagAntennaStatus
            (87500, 50, 100, 70, 80);

        assertEquals(false, mDiagAntennaStatus.equals(diagAntennaStatus));
    }

    /*
     * UnitTest_equals_97
     */
    @Test
    public void UnitTest_equals_97() {

        RadioManager.DiagAntennaStatus diagAntennaStatus = new RadioManager.DiagAntennaStatus
            (87500, 50, 60, 100, 80);

        assertEquals(false, mDiagAntennaStatus.equals(diagAntennaStatus));
    }

    /*
     * UnitTest_equals_98
     */
    @Test
    public void UnitTest_equals_98() {

        RadioManager.DiagAntennaStatus diagAntennaStatus = new RadioManager.DiagAntennaStatus
            (87500, 50, 60, 70, 100);

        assertEquals(false, mDiagAntennaStatus.equals(diagAntennaStatus));
    }

    /*
     * UnitTest_equals_171
     */
    @Test
    public void UnitTest_equals_171() {

        assertEquals(false, mDiagAntennaStatus.equals(null));
    }

}