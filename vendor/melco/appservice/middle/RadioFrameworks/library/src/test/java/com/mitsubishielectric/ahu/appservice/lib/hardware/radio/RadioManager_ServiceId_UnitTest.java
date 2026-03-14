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
public class RadioManager_ServiceId_UnitTest {

    RadioManager.ServiceId mServiceId =
            new RadioManager.ServiceId(RadioStandard.BAND_FM,
                    0,
                    ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY,
                    87500, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

    /*
     * UnitTest_ServiceId_1
     */

    @Test
    public void UnitTest_ServiceId_1() {

        assertEquals(RadioStandard.BAND_FM, mServiceId.getBand());
    }

    /*
     * UnitTest_ServiceId_2
     */

    @Test
    public void UnitTest_ServiceId_2() {

        assertEquals(0, mServiceId.getLogicalId());
    }

    /*
     * UnitTest_ServiceId_3
     */

    @Test
    public void UnitTest_ServiceId_3() {

        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, mServiceId.getLogicalIdType());
    }

    /*
     * UnitTest_ServiceId_4
     */

    @Test
    public void UnitTest_ServiceId_4() {

        assertEquals(87500, mServiceId.getPhysicalId());
    }

    /*
     * UnitTest_ServiceId_5
     */

    @Test
    public void UnitTest_ServiceId_5() {

        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, mServiceId.getPhysicalIdType());
    }

    /*
     * UnitTest_createFrequencyServiceId_1
     */

    @Test
    public void UnitTest_createFrequencyServiceId_1() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_FM, 0, 0, 87500, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_createFrequencyServiceId_2
     */

    @Test
    public void UnitTest_createFrequencyServiceId_2() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_FM_HD, 0, 0, 87500, ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_FM_HD, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_createFrequencyServiceId_3
     */

    @Test
    public void UnitTest_createFrequencyServiceId_3() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_AM, 0, 0, 87500, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_AM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_createFrequencyServiceId_4
     */

    @Test
    public void UnitTest_createFrequencyServiceId_4() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_AM_HD, 0, 0, 87500, ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_AM_HD, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_createFrequencyServiceId_5
     */

    @Test
    public void UnitTest_createFrequencyServiceId_5() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_TI, 0, 0, 16200, ProgramSelector.IDENTIFIER_TYPE_VENDOR_TI_FREQUENCY);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_TI, 16200, RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_createFrequencyServiceId_6
     */

    @Test
    public void UnitTest_createFrequencyServiceId_6() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_DAB, 0, 0, 87500, ProgramSelector.IDENTIFIER_TYPE_DAB_FREQUENCY);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_DAB, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_createFrequencyServiceId_7
     */

    @Test
    public void UnitTest_createFrequencyServiceId_7() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_INVALID, 0, ProgramSelector.IDENTIFIER_TYPE_INVALID, 87500, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_INVALID, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF));
    }

    /*
     * UnitTest_createFrequencyServiceId_8
     */

    @Test
    @SuppressWarnings("deprecation")
    public void UnitTest_createFrequencyServiceId_8() {

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
                (RadioStandard.BAND_FM_HD, -1, ProgramSelector.IDENTIFIER_TYPE_HD_SUBCHANNEL, 87500, ProgramSelector.IDENTIFIER_TYPE_HD_STATION_ID_EXT);

        assertEquals(serviceId, RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_FM_HD, 87500, RadioStandard.HDRADIO_SUBCHANNEL_SPS1));
    }

    /*
     * UnitTest_createSelectorServiceId_1
     */

    @Test
    public void UnitTest_createSelectorServiceId_1() {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier
            (ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector.Identifier[] secondaryIds = {identifier};
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, secondaryIds);

        RadioManager.ServiceId serviceId = new RadioManager.ServiceId
            (RadioStandard.BAND_FM, 87500, RadioStandard.BAND_FM, 87500, ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);

        assertEquals(serviceId, RadioManager.ServiceId.createSelectorServiceId(selector));
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    public void UnitTest_getBand_1() {

        assertEquals(RadioStandard.BAND_FM, mServiceId.getBand());
    }

    /*
     * UnitTest_getLogicalId_1
     */

    @Test
    public void UnitTest_getLogicalId_1() {

        assertEquals(0, mServiceId.getLogicalId());
    }

    /*
     * UnitTest_getLogicalIdType_1
     */

    @Test
    public void UnitTest_getLogicalIdType_1() {

        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, mServiceId.getLogicalIdType());
    }

    /*
     * UnitTest_getPhysicalId_1
     */

    @Test
    public void UnitTest_getPhysicalId_1() {

        assertEquals(87500, mServiceId.getPhysicalId());
    }

    /*
     * UnitTest_getPhysicalIdType_1
     */

    @Test
    public void UnitTest_getPhysicalIdType_1() {

        assertEquals(ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, mServiceId.getPhysicalIdType());
    }

    /*
     * UnitTest_ServiceId_6
     */

    @Test
    public void UnitTest_ServiceId_6() throws Exception {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ServiceId.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ServiceId parcelServiceId = (RadioManager.ServiceId)cnst.newInstance(parcel);

        assertEquals(mServiceId.getBand(), parcelServiceId.getBand());
    }

    /*
     * UnitTest_ServiceId_7
     */

    @Test
    public void UnitTest_ServiceId_7() throws Exception {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ServiceId.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ServiceId parcelServiceId = (RadioManager.ServiceId)cnst.newInstance(parcel);

        assertEquals(mServiceId.getLogicalId(), parcelServiceId.getLogicalId());
    }

    /*
     * UnitTest_ServiceId_8
     */

    @Test
    public void UnitTest_ServiceId_8() throws Exception {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ServiceId.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ServiceId parcelServiceId = (RadioManager.ServiceId)cnst.newInstance(parcel);

        assertEquals(mServiceId.getLogicalIdType(), parcelServiceId.getLogicalIdType());
    }

    /*
     * UnitTest_ServiceId_9
     */

    @Test
    public void UnitTest_ServiceId_9() throws Exception {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ServiceId.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ServiceId parcelServiceId = (RadioManager.ServiceId)cnst.newInstance(parcel);

        assertEquals(mServiceId.getLogicalIdType(), parcelServiceId.getLogicalIdType());
    }

    /*
     * UnitTest_ServiceId_10
     */

    @Test
    public void UnitTest_ServiceId_10() throws Exception {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.ServiceId.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.ServiceId parcelServiceId = (RadioManager.ServiceId)cnst.newInstance(parcel);

        assertEquals(mServiceId.getPhysicalId(), parcelServiceId.getPhysicalId());
    }

    /*
     * UnitTest_createFromParcel_11
     */

    @Test
    public void UnitTest_createFromParcel_11() throws Exception {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ServiceId serviceId = RadioManager.ServiceId.CREATOR.createFromParcel(parcel);

        assertEquals(mServiceId, serviceId);
    }

    /*
     * UnitTest_newArray_7
     */

    @Test
    public void UnitTest_newArray_7() {

        int size = 1;
        RadioManager.ServiceId[] serviceIds = RadioManager.ServiceId.CREATOR.newArray(size);
        RadioManager.ServiceId[] testServiceId = new RadioManager.ServiceId[size];

        assertArrayEquals(serviceIds, testServiceId);
    }

    /*
     * UnitTest_writeToParcel_35
     */

    @Test
    public void UnitTest_writeToParcel_35() {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ServiceId testServiceId =
                RadioManager.ServiceId.CREATOR.createFromParcel(parcel);

        assertEquals(mServiceId.getBand(), testServiceId.getBand());
    }

    /*
     * UnitTest_writeToParcel_36
     */

    @Test
    public void UnitTest_writeToParcel_36() {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ServiceId testServiceId =
                RadioManager.ServiceId.CREATOR.createFromParcel(parcel);

        assertEquals(mServiceId.getLogicalId(), testServiceId.getLogicalId());
    }

    /*
     * UnitTest_writeToParcel_37
     */

    @Test
    public void UnitTest_writeToParcel_37() {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ServiceId testServiceId =
                RadioManager.ServiceId.CREATOR.createFromParcel(parcel);

        assertEquals(mServiceId.getLogicalIdType(), testServiceId.getLogicalIdType());
    }

   /*
    * UnitTest_writeToParcel_38
    */

   @Test
   public void UnitTest_writeToParcel_38() {

       Parcel parcel = Parcel.obtain();
       mServiceId.writeToParcel(parcel, 0);
       parcel.setDataPosition(0);
       RadioManager.ServiceId testServiceId =
               RadioManager.ServiceId.CREATOR.createFromParcel(parcel);

       assertEquals(mServiceId.getPhysicalId(), testServiceId.getPhysicalId());
   }

   /*
    * UnitTest_writeToParcel_39
    */

    @Test
    public void UnitTest_writeToParcel_39() {

        Parcel parcel = Parcel.obtain();
        mServiceId.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.ServiceId testServiceId =
                RadioManager.ServiceId.CREATOR.createFromParcel(parcel);

        assertEquals(mServiceId.getPhysicalIdType(), testServiceId.getPhysicalIdType());
    }
 
   /*
    * UnitTest_describeContents_7
    */
    @Test
    public void UnitTest_describeContents_7() {
    
        assertEquals(0, mServiceId.describeContents());
    }

   /*
    * UnitTest_toString_7
    */
    @Test
    public void UnitTest_toString_7() {
    
        String str = mServiceId.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

   /*
    * UnitTest_hashCode_8
    */
    @Test
    public void UnitTest_hashCode_8() {
    
        int hash = mServiceId.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_51
     */
    @Test
    public void UnitTest_equals_51() {

        RadioManager.ServiceId serviceId = 
            new RadioManager.ServiceId(RadioStandard.BAND_FM, 
                0, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 
                87500, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);
        assertEquals(true, mServiceId.equals(serviceId));    
    }

    /*
     * UnitTest_equals_52
     */
    @Test
    public void UnitTest_equals_52() {

        RadioManager.ServiceId serviceId = 
            new RadioManager.ServiceId(RadioStandard.BAND_FM, 
                0, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 
                87500, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);
        assertEquals(true, serviceId.equals(serviceId));    
    }

    /*
     * UnitTest_equals_53
     */
    @Test
    public void UnitTest_equals_53() {

        Object target = new Object();
        boolean flgEqual = mServiceId.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_54
     */
    @Test
    public void UnitTest_equals_54() {

        RadioManager.ServiceId serviceId = 
            new RadioManager.ServiceId(RadioStandard.BAND_AM, 
                0, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 
                87500, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);
        assertEquals(false, mServiceId.equals(serviceId));    
    }

    /*
     * UnitTest_equals_55
     */
    @Test
    public void UnitTest_equals_55() {

        RadioManager.ServiceId serviceId = 
            new RadioManager.ServiceId(RadioStandard.BAND_FM, 
                1, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 
                87500, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);
        assertEquals(false, mServiceId.equals(serviceId));    
    }

    /*
     * UnitTest_equals_56
     */
    @Test
    public void UnitTest_equals_56() {

        RadioManager.ServiceId serviceId = 
            new RadioManager.ServiceId(RadioStandard.BAND_FM, 
                0, 
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI, 
                87500, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);
        assertEquals(false, mServiceId.equals(serviceId));    
    }

    /*
     * UnitTest_equals_57
     */
    @Test
    public void UnitTest_equals_57() {

        RadioManager.ServiceId serviceId = 
            new RadioManager.ServiceId(RadioStandard.BAND_FM, 
                0, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 
                90000, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY);
        assertEquals(false, mServiceId.equals(serviceId));    
    }

    /*
     * UnitTest_equals_58
     */
    @Test
    public void UnitTest_equals_58() {

        RadioManager.ServiceId serviceId = 
            new RadioManager.ServiceId(RadioStandard.BAND_FM, 
                0, 
                ProgramSelector.IDENTIFIER_TYPE_AMFM_FREQUENCY, 
                87500, 
                ProgramSelector.IDENTIFIER_TYPE_RDS_PI);
        assertEquals(false, mServiceId.equals(serviceId));    
    }

    /*
     * UnitTest_equals_182
     */
    @Test
    public void UnitTest_equals_182() {

        boolean flgEqual = mServiceId.equals(null);

        assertEquals(false, flgEqual);
    }


}