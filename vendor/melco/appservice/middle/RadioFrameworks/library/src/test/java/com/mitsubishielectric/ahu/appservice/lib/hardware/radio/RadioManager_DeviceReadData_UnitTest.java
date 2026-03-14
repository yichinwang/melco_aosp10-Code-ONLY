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
public class RadioManager_DeviceReadData_UnitTest {

    RadioManager.DeviceReadData mDeviceReadData =
            new RadioManager.DeviceReadData(0, 50, "DeviceReadData");

    /*
     * UnitTest_DeviceReadData_1
     */

    @Test
    public void UnitTest_DeviceReadData_1() {

        assertEquals(0, mDeviceReadData.getResult());
    }

    /*
     * UnitTest_DeviceReadData_2
     */

    @Test
    public void UnitTest_DeviceReadData_2() {

        assertEquals(50, mDeviceReadData.getLength());
    }

    /*
     * UnitTest_DeviceReadData_3
     */

    @Test
    public void UnitTest_DeviceReadData_3() {

        assertEquals("DeviceReadData", mDeviceReadData.getReadData());
    }

    /*
     * UnitTest_getResult_1
     */

    @Test
    public void UnitTest_getResult_1() {

        assertEquals(0, mDeviceReadData.getResult());
    }

    /*
     * UnitTest_getLength_1
     */

    @Test
    public void UnitTest_getLength_1() {

        assertEquals(50, mDeviceReadData.getLength());
    }

    /*
     * UnitTest_getReadData_1
     */

    @Test
    public void UnitTest_getReadData_1() {

        assertEquals("DeviceReadData", mDeviceReadData.getReadData());
    }

    /*
     * UnitTest_DeviceReadData_4
     */

    @Test
    public void UnitTest_DeviceReadData_4() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        Class<?> cls = RadioManager.DeviceReadData.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DeviceReadData parcelDeviceReaddata = (RadioManager.DeviceReadData)cnst.newInstance(parcel);

        assertEquals(mDeviceReadData.getResult(), parcelDeviceReaddata.getResult());
    }

    /*
     * UnitTest_DeviceReadData_5
     */

    @Test
    public void UnitTest_DeviceReadData_5() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DeviceReadData.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DeviceReadData parcelDeviceReaddata = (RadioManager.DeviceReadData)cnst.newInstance(parcel);

        assertEquals(mDeviceReadData.getLength(), parcelDeviceReaddata.getLength());
    }

    /*
     * UnitTest_DeviceReadData_6
     */

    @Test
    public void UnitTest_DeviceReadData_6() throws Exception {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.DeviceReadData.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.DeviceReadData parcelDeviceReaddata = (RadioManager.DeviceReadData)cnst.newInstance(parcel);

        assertEquals(mDeviceReadData.getReadData(), parcelDeviceReaddata.getReadData());
    }

    /*
     * UnitTest_createFromParcel_17
     */

    @Test
    public void UnitTest_createFromParcel_17() {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DeviceReadData deviceReadData = RadioManager.DeviceReadData.CREATOR.createFromParcel(parcel);

        assertEquals(mDeviceReadData, deviceReadData);
    }

    /*
     * UnitTest_newArray_13
     */

    @Test
    public void UnitTest_newArray_13() {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DeviceReadData deviceReadData = RadioManager.DeviceReadData.CREATOR.createFromParcel(parcel);

        assertEquals(mDeviceReadData, deviceReadData);
    }

    /*
     * UnitTest_writeToParcel_70
     */

    @Test
    public void UnitTest_writeToParcel_70() {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        RadioManager.DeviceReadData testDeviceReadData =
                RadioManager.DeviceReadData.CREATOR.createFromParcel(parcel);

        assertEquals(mDeviceReadData.getResult(), testDeviceReadData.getResult());
    }

    /*
     * UnitTest_writeToParcel_71
     */

    @Test
    public void UnitTest_writeToParcel_71() {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DeviceReadData testDeviceReadData =
                RadioManager.DeviceReadData.CREATOR.createFromParcel(parcel);

        assertEquals(mDeviceReadData.getLength(), testDeviceReadData.getLength());
    }

    /*
     * UnitTest_writeToParcel_72
     */

    @Test
    public void UnitTest_writeToParcel_72() {

        Parcel parcel = Parcel.obtain();
        mDeviceReadData.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.DeviceReadData testDeviceReadData =
                RadioManager.DeviceReadData.CREATOR.createFromParcel(parcel);

        assertEquals(mDeviceReadData.getReadData(), testDeviceReadData.getReadData());
    }

    /*
     * UnitTest_describeContents_13
     */

    @Test
    public void UnitTest_describeContents_13() {

        assertEquals(0, mDeviceReadData.describeContents());
    }

    /*
     * UnitTest_toString_13
     */

    @Test
    public void UnitTest_toString_13() {

        String str = mDeviceReadData.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_14
     */

    @Test
    public void UnitTest_hashCode_13() {

        int hash = mDeviceReadData.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_104
     */

    @Test
    public void UnitTest_equals_104() {

        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData(0, 50, "DeviceReadData");

        assertEquals(true, mDeviceReadData.equals(deviceReadData));
    }

    /*
     * UnitTest_equals_105
     */

    @Test
    public void UnitTest_equals_105() {

        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData(0, 50, "DeviceReadData");

        assertEquals(true, deviceReadData.equals(deviceReadData));
    }

    /*
     * UnitTest_equals_106
     */

    @Test
    public void UnitTest_equals_106() {

        Object target = new Object();
        boolean flgEqual = mDeviceReadData.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_107
     */

    @Test
    public void UnitTest_equals_107() {

        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData
            (100, 50, "DeviceReadData");

        assertEquals(false, mDeviceReadData.equals(deviceReadData));
    }

    /*
     * UnitTest_equals_108
     */

    @Test
    public void UnitTest_equals_108() {

        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData
            (0, 100, "DeviceReadData");

        assertEquals(false, mDeviceReadData.equals(deviceReadData));
    }

    /*
     * UnitTest_equals_109
     */

    @Test
    public void UnitTest_equals_109() {

        RadioManager.DeviceReadData deviceReadData = new RadioManager.DeviceReadData
            (0, 50, "TestDeviceReadData");

        assertEquals(false, mDeviceReadData.equals(deviceReadData));
    }

    /*
     * UnitTest_equals_172
     */

    @Test
    public void UnitTest_equals_172() {

        assertEquals(false, mDeviceReadData.equals(null));
    }

    /*
     * UnitTest_newArray_1
     */

    @Test
    public void UnitTest_newArray_1() {
        RadioManager.DeviceReadData[] deviceReadData = RadioManager.DeviceReadData.CREATOR.newArray(1);
        assertEquals(1, deviceReadData.length);
    }

}