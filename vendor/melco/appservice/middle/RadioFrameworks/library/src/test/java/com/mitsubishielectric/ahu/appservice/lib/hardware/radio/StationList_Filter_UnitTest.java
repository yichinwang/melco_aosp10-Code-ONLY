package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.Parcel;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.*;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class StationList_Filter_UnitTest {

    StationList.Filter mFilter =
            new StationList.Filter(StationList.FILTER_TYPE_PTYCODE, RadioStandard.RDS_PTY_SPORT);


    /*
     * UnitTest_Filter_1
     */

    @Test
    public void UnitTest_Filter_1 () throws Exception {

        int type = 0;
        Field field = mFilter.getClass().getDeclaredField("mFilterType");
        field.setAccessible(true);
        type = (int)field.get(mFilter);

        assertEquals(StationList.FILTER_TYPE_PTYCODE, type);
    }

    /*
     * UnitTest_Filter_2
     */

    @Test
    public void UnitTest_Filter_2 () throws Exception {

        long value = 0;
        Field field = mFilter.getClass().getDeclaredField("mValue");
        field.setAccessible(true);
        value = (long)field.get(mFilter);

        assertEquals(RadioStandard.RDS_PTY_SPORT, value);
    }

    /*
     * UnitTest_getFilterType_1
     */

    @Test
    public void UnitTest_getFilterType_1 () {

        int type = mFilter.getFilterType();
        assertEquals(StationList.FILTER_TYPE_PTYCODE, type);
    }

    /*
     * UnitTest_getValue_1
     */

    @Test
    public void UnitTest_getValue_1 () {

        long value = mFilter.getValue();
        assertEquals(RadioStandard.RDS_PTY_SPORT, value);
    }

    /*
     * UnitTest_Filter_3
     */

    @Test
    public void UnitTest_Filter_3 () throws Exception {

        Parcel parcel = Parcel.obtain();
        mFilter.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = StationList.Filter.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        StationList.Filter parcelFilter = (StationList.Filter)cnst.newInstance(parcel);

        assertEquals(mFilter.getFilterType(), parcelFilter.getFilterType());
    }

    /*
     * UnitTest_Filter_4
     */

    @Test
    public void UnitTest_Filter_4 () throws Exception {

        Parcel parcel = Parcel.obtain();
        mFilter.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = StationList.Filter.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        StationList.Filter parcelFilter = (StationList.Filter)cnst.newInstance(parcel);

        assertEquals(mFilter.getValue(), parcelFilter.getValue());
    }

    /*
     * UnitTest_writeToParcel_1
     */

    @Test
    public void UnitTest_writeToParcel_1 () {

        Parcel parcel = Parcel.obtain();
        mFilter.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Filter filter = StationList.Filter.CREATOR.createFromParcel(parcel);

        assertEquals(mFilter.getFilterType(), filter.getFilterType());
    }

    /*
     * UnitTest_writeToParcel_2
     */

    @Test
    public void UnitTest_writeToParcel_2 () {

        Parcel parcel = Parcel.obtain();
        mFilter.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Filter filter = StationList.Filter.CREATOR.createFromParcel(parcel);

        assertEquals(mFilter.getValue(), filter.getValue());
    }

    /*
     * UnitTest_describeContents_1
     */

    @Test
    public void UnitTest_describeContents_1 () {

        int contents = mFilter.describeContents();
        assertEquals(0, contents);
    }

    /*
     * UnitTest_createFromParcel_1
     */

    @Test
    public void UnitTest_createFromParcel_1 () {

        Parcel parcel = Parcel.obtain();
        mFilter.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        StationList.Filter filter = StationList.Filter.CREATOR.createFromParcel(parcel);

        assertEquals(true, filter instanceof StationList.Filter);
    }

    /*
     * UnitTest_newArray_1
     */

    @Test
    public void UnitTest_newArray_1 () {

        int size = 1;
        StationList.Filter[] filters = StationList.Filter.CREATOR.newArray(size);
        StationList.Filter[] testFilter = new StationList.Filter[size];

        assertArrayEquals(filters, testFilter);
    }
}