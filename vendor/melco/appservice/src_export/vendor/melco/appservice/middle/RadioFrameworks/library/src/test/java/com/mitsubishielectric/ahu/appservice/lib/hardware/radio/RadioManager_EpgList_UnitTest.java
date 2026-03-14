package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import android.os.BatteryStats;
import android.os.Parcel;
import android.util.Log;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_EpgList_UnitTest {

    ProgramSelector mSelector;
    ArrayList<RadioManager.EpgInfo> mEpglist;
    RadioManager.EpgList mEpgListCalendar = Prepare_EpgCalendar();// = Prepare_EpgCalendar();

    /*
     * UnitTest_EpgList_1
     */

    @Test
    public void UnitTest_EpgList_1() throws Exception {

        Parcel in = Parcel.obtain();
        in.writeInt(1);

        Class<?>[] param = new Class[]{Parcel.class};
        Constructor<?> constructor = RadioManager.EpgList.class.getDeclaredConstructor(param);
        constructor.setAccessible(true);
        constructor.newInstance(in);

    }

    /*
     * UnitTest_getGenre_1
     */

    @Test
    public void UnitTest_toString_1() {
        String check = "EpgList"
                + "[mSelector="     + mSelector
                + ", mEpgList="     + mEpglist
                + "]";
        assertEquals(check, mEpgListCalendar.toString() );
    }

    /*
     * UnitTest_hashCode_1
     */

    @Test
    public void UnitTest_hashCode_1() {
        assertEquals(Objects.hash(mSelector, mEpglist), mEpgListCalendar.hashCode() );
    }

    /*
     * UnitTest_writeToParcel_1
     */

    @Test
    public void UnitTest_writeToParcel_1() {
        Parcel parcel = Parcel.obtain();
        mEpgListCalendar.writeToParcel(parcel, 1);
    }

    /*
     * UnitTest_getSelector_1
     */

    @Test
    public void UnitTest_getSelector_1() {
        assertEquals(mSelector, mEpgListCalendar.getSelector() );
    }

    /*
     * UnitTest_describeContents_1
     */

    @Test
    public void UnitTest_describeContents_1() {
        assertEquals(0, mEpgListCalendar.describeContents() );
    }

    /*
     * UnitTest_equals_1
     */

    @Test
    public void UnitTest_equals_1() {
        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        mSelector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);

        mEpglist = new ArrayList<RadioManager.EpgInfo>(2);
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());


        assertEquals(true, mEpgListCalendar.equals(new RadioManager.EpgList(mSelector, mEpglist)) );
    }

    /*
     * UnitTest_equals_2
     */

    @Test
    public void UnitTest_equals_2() {
        assertEquals(true, mEpgListCalendar.equals(mEpgListCalendar) );
    }

    /*
     * UnitTest_equals_3
     */

    @Test
    public void UnitTest_equals_3() {
        assertEquals(false, mEpgListCalendar.equals(null) );
    }

    /*
     * UnitTest_equals_4
     */

    @Test
    public void UnitTest_equals_4() {
        assertEquals(false, mEpgListCalendar.equals(mSelector) );
    }

    /*
     * UnitTest_equals_5
     */

    @Test
    public void UnitTest_equals_5() {
        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87600);
        mSelector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);

        mEpglist = new ArrayList<RadioManager.EpgInfo>(3);
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());


        assertEquals(false, mEpgListCalendar.equals(new RadioManager.EpgList(mSelector, mEpglist)) );
    }

    /*
     * UnitTest_equals_6
     */

    @Test
    public void UnitTest_equals_6() {
        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        mSelector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);

        mEpglist = new ArrayList<RadioManager.EpgInfo>(3);
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());


        assertEquals(false, mEpgListCalendar.equals(new RadioManager.EpgList(mSelector, mEpglist)) );
    }

    /*
     * UnitTest_epgList_createFromParcel_1
     */

    @Test
    public void UnitTest_epgList_createFromParcel_1() {
        Parcel parcel = Parcel.obtain();
        RadioManager.EpgList epgList = RadioManager.EpgList.CREATOR.createFromParcel(parcel);
        assertEquals(true, epgList instanceof RadioManager.EpgList);
    }

    /*
     * UnitTest_epgList_newArray_1
     */

    @Test
    public void UnitTest_epgList_newArray_1() {
        RadioManager.EpgList[] epgList = RadioManager.EpgList.CREATOR.newArray(5);
        assertEquals(5, epgList.length);
    }

    /*
     * UnitTest_getGenre_1
     */

    @Test
    public void UnitTest_getEpgList_1() {
        assertEquals(mEpglist, mEpgListCalendar.getEpgList() );
    }

    public RadioManager.EpgList Prepare_EpgCalendar() {
        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        mSelector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);

        mEpglist = new ArrayList<RadioManager.EpgInfo>(2);
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());
        mEpglist.add(new RadioManager_EpgInfo_UnitTest().Prepare_EpgInfo());

        return new RadioManager.EpgList(mSelector, mEpglist);
    }


}
