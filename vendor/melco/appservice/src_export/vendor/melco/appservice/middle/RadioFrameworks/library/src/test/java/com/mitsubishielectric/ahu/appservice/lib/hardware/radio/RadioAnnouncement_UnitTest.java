package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.os.Parcel;
import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.Before;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.util.*;
import java.lang.reflect.*;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
public class RadioAnnouncement_UnitTest {

    @InjectMocks
    RadioAnnouncement mAnnouncement = null;

    @Before
    public void setup() {
        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        Map<String, String> vendorInfos = new HashMap<>();
        vendorInfos.put("RDS Type", "RDS");
        vendorInfos.put("Support Bands", "FM,AM,DAB");

        mAnnouncement = new RadioAnnouncement(selector, RadioAnnouncement.TYPE_RDS_PTY_ALARM, vendorInfos);
    }

    /*
     * UnitTest_RadioAnnouncement_1
     */

    @Test
    public void UnitTest_RadioAnnouncement_1() throws Exception {

        ProgramSelector selectorDest = null;
        ProgramSelector selectorSrc = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        Field field = mAnnouncement.getClass().getDeclaredField("mSelector");
        field.setAccessible(true);
        selectorDest = (ProgramSelector)field.get(mAnnouncement);

        Boolean flgEqual = selectorSrc.equals(selectorDest);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_RadioAnnouncement_2
     */

    @Test
    public void UnitTest_RadioAnnouncement_2() throws Exception {

        int type = 0;

        Field field = mAnnouncement.getClass().getDeclaredField("mType");
        field.setAccessible(true);
        type = (int)field.get(mAnnouncement);

        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_ALARM, type);
    }

    /*
     * UnitTest_RadioAnnouncement_3
     */

    @Test
    @SuppressWarnings("unchecked")
    public void UnitTest_RadioAnnouncement_3() throws Exception {

        Map<String, String> vendorInfosDest = null;
        Map<String, String> vendorInfosSrc = new HashMap<>();
        vendorInfosSrc.put("RDS Type", "RDS");
        vendorInfosSrc.put("Support Bands", "FM,AM,DAB");

        Field field = mAnnouncement.getClass().getDeclaredField("mVendorInfo");
        field.setAccessible(true);
        vendorInfosDest = (Map<String, String>)field.get(mAnnouncement);

        Boolean flgEqual = vendorInfosSrc.equals(vendorInfosDest);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_RadioAnnouncement_4
     */

    @Test
    public void UnitTest_RadioAnnouncement_4() throws Exception {

        Parcel parcel = Parcel.obtain();
        mAnnouncement.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioAnnouncement.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioAnnouncement parcelRadioAnnouncement = (RadioAnnouncement)cnst.newInstance(parcel);
        ProgramSelector selector = parcelRadioAnnouncement.getSelector();

        assertEquals(mAnnouncement.getSelector(), selector);
    }

    /*
     * UnitTest_RadioAnnouncement_5
     */

    @Test
    public void UnitTest_RadioAnnouncement_5() throws Exception {

        Parcel parcel = Parcel.obtain();
        mAnnouncement.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioAnnouncement.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioAnnouncement parcelRadioAnnouncement = (RadioAnnouncement)cnst.newInstance(parcel);
        int type = parcelRadioAnnouncement.getType();

        assertEquals(mAnnouncement.getType(), type);
    }

    /*
     * UnitTest_RadioAnnouncement_6
     */

    @Test
    public void UnitTest_RadioAnnouncement_6() throws Exception {

        Parcel parcel = Parcel.obtain();
        mAnnouncement.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioAnnouncement.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioAnnouncement parcelRadioAnnouncement = (RadioAnnouncement)cnst.newInstance(parcel);
        Map<String, String> vendorInfosDest = parcelRadioAnnouncement.getVendorInfo();

        assertEquals(mAnnouncement.getVendorInfo(), vendorInfosDest);
    }

    /*
     * UnitTest_writeToParcel_1
     */

    @Test
    public void UnitTest_writeToParcel_1() {

        Parcel parcel = Parcel.obtain();
        mAnnouncement.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioAnnouncement announcement  = RadioAnnouncement.CREATOR.createFromParcel(parcel);
        ProgramSelector selector = announcement.getSelector();

        assertEquals(mAnnouncement.getSelector() , selector);
    }

    /*
     * UnitTest_writeToParcel_2
     */

    @Test
    public void UnitTest_writeToParcel_2() {

        Parcel parcel = Parcel.obtain();
        mAnnouncement.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioAnnouncement announcement  = RadioAnnouncement.CREATOR.createFromParcel(parcel);
        int type = announcement.getType();

        assertEquals(mAnnouncement.getType(), type);
    }

    /*
     * UnitTest_writeToParcel_3
     */

    @Test
    public void UnitTest_writeToParcel_3() {

        Parcel parcel = Parcel.obtain();
        mAnnouncement.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioAnnouncement announcement  = RadioAnnouncement.CREATOR.createFromParcel(parcel);
        Map<String, String> vendorInfosDest = announcement.getVendorInfo();

        assertEquals(mAnnouncement.getVendorInfo(), vendorInfosDest);
    }

    /*
     * UnitTest_describeContents_1
     */

    @Test
    public void UnitTest_describeContents_1() {
        int contents = mAnnouncement.describeContents();

        assertEquals(0, contents);
    }

    /*
     * UnitTest_createFromParcel_1
     */

    @Test
    public void UnitTest_createFromParcel_1() {

        Parcel parcel = Parcel.obtain();
        mAnnouncement.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioAnnouncement announcement = RadioAnnouncement.CREATOR.createFromParcel(parcel);

        assertEquals(mAnnouncement.getSelector(), announcement.getSelector());
        assertEquals(mAnnouncement.getType(), announcement.getType());
        assertEquals(mAnnouncement.getVendorInfo(), announcement.getVendorInfo());
    }

    /*
     * UnitTest_newArray_1
     */

    @Test
    public void UnitTest_newArray_1() {

        int size = 1;
        RadioAnnouncement[] announcement = RadioAnnouncement.CREATOR.newArray(size);
        RadioAnnouncement[] testAnnouncement = new RadioAnnouncement[size];

        assertArrayEquals(announcement, testAnnouncement);
    }

    /*
     * UnitTest_getSelector_1
     */

    @Test
    public void UnitTest_getSelector_1() {

        ProgramSelector selectorDest = mAnnouncement.getSelector();
        ProgramSelector selectorSrc = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        Boolean flgEqual = selectorSrc.equals(selectorDest);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getType_1
     */

    @Test
    public void UnitTest_getType_1() {

        int type = mAnnouncement.getType();

        assertEquals(RadioAnnouncement.TYPE_RDS_PTY_ALARM, type);
    }

    /*
     * UnitTest_getVendorInfo_1
     */

    @Test
    public void UnitTest_getVendorInfo_1() {

        Map<String, String> vendorInfosDest = mAnnouncement.getVendorInfo();
        Map<String, String> vendorInfosSrc = new HashMap<>();
        vendorInfosSrc.put("RDS Type", "RDS");
        vendorInfosSrc.put("Support Bands", "FM,AM,DAB");

        Boolean flgEqual = vendorInfosSrc.equals(vendorInfosDest);

        assertEquals(true, flgEqual);

    }

    /*
     * UnitTest_checkType_1
     */

    @Test
    public void UnitTest_checkType_1(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_RDS_PTY_ALARM));
    }

    /*
     * UnitTest_checkType_2
     */

    @Test
    public void UnitTest_checkType_2(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_RDS_PTY_NEWS));
    }

    /*
     * UnitTest_checkType_3
     */

    @Test
    public void UnitTest_checkType_3(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_RDS_PTY_SPORTS));
    }

    /*
     * UnitTest_checkType_4
     */

    @Test
    public void UnitTest_checkType_4(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_RDS_PTY_WEATHER));
    }

    /*
     * UnitTest_checkType_5
     */

    @Test
    public void UnitTest_checkType_5(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_RDS_PTY_OTHER));
    }

    /*
     * UnitTest_checkType_6
     */

    @Test
    public void UnitTest_checkType_6(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_RDS_TRAFFIC));
    }

    /*
     * UnitTest_checkType_7
     */

    @Test
    public void UnitTest_checkType_7(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_ALARM));
    }

    /*
     * UnitTest_checkType_8
     */

    @Test
    public void UnitTest_checkType_8(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_ROAD_TRAFFIC_FLASH));
    }

    /*
     * UnitTest_checkType_9
     */

    @Test
    public void UnitTest_checkType_9(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_TRANSPORT_FLASH));
    }

    /*
     * UnitTest_checkType_10
     */

    @Test
    public void UnitTest_checkType_10(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_WARNING_AND_SERVICE));
    }

    /*
     * UnitTest_checkType_11
     */

    @Test
    public void UnitTest_checkType_11(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_NEWS_FLASH));
    }

    /*
     * UnitTest_checkType_12
     */

    @Test
    public void UnitTest_checkType_12(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_AREA_WEATHER_FLASH));
    }

    /*
     * UnitTest_checkType_13
     */

    @Test
    public void UnitTest_checkType_13(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_EVENT_ANNOUNCEMENTS));
    }

    /*
     * UnitTest_checkType_14
     */

    @Test
    public void UnitTest_checkType_14(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_SPECIAL_EVENT));
    }

    /*
     * UnitTest_checkType_15
     */

    @Test
    public void UnitTest_checkType_15(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_PROGRAM_INFORMATION));
    }

    /*
     * UnitTest_checkType_16
     */

    @Test
    public void UnitTest_checkType_16(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_SPORT_REPORT));
    }

    /*
     * UnitTest_checkType_17
     */

    @Test
    public void UnitTest_checkType_17(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_FIANANCIAL_REPORT));
    }

    /*
     * UnitTest_checkType_18
     */

    @Test
    public void UnitTest_checkType_18(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_DAB_OTHER));
    }

    /*
     * UnitTest_checkType_19
     */

    @Test
    public void UnitTest_checkType_19(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_HDRADIO_TRANSPORTATION));
    }

    /*
     * UnitTest_checkType_20
     */

    @Test
    public void UnitTest_checkType_20(){

        assertEquals(true, RadioAnnouncement.checkType(RadioAnnouncement.TYPE_AM_TRAFFIC_INFOMATION));
    }

    /*
     * UnitTest_checkType_21
     */

    @Test
    public void UnitTest_checkType_21(){

        assertEquals(false, RadioAnnouncement.checkType(3001));//RadioAnnouncement.Type無効な値
    }
}
