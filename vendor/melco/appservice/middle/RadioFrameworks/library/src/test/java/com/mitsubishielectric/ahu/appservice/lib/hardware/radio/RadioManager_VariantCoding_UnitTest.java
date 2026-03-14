package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import android.os.Parcel;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class RadioManager_VariantCoding_UnitTest {

    RadioManager.AmBandDescriptor mAmBandDescriptor =
            new RadioManager.AmBandDescriptor
            (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, //必ずAMはサポート
                    false, false);

    RadioManager.FmBandDescriptor mFmBandDescriptor =
            new RadioManager.FmBandDescriptor
                    (RadioStandard.BAND_FM, 87500, 108000, 100, 100, true, //必ずFMはサポート
                            RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

    RadioManager.DabBandDescriptor mDabBandDescriptor = new RadioManager.DabBandDescriptor
            (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, //必ずDABは非サポート
                    makeChannelInfo(),
                    RadioStandard.SERVICELINK_TYPE_ON);

    RadioManager.VariantCoding mVariantCoding =
            new RadioManager.VariantCoding(mAmBandDescriptor, mFmBandDescriptor, mDabBandDescriptor);

    @Mock
    RadioManager.AmBandDescriptor mockAmBandDescriptor = Mockito.mock(RadioManager.AmBandDescriptor.class);

    @Mock
    RadioManager.FmBandDescriptor mockFmBandDescriptor = Mockito.mock(RadioManager.FmBandDescriptor.class);

    @Mock
    RadioManager.DabBandDescriptor mockDabBandDescriptor = Mockito.mock(RadioManager.DabBandDescriptor.class);

    /*
     * UnitTest_VariantCoding_1
     */

    @Test
    public void UnitTest_VariantCoding_1() {

        assertEquals(mAmBandDescriptor, mVariantCoding.getAm());
    }

    /*
     * UnitTest_VariantCoding_2
     */

    @Test
    public void UnitTest_VariantCoding_2() {

        assertEquals(mFmBandDescriptor, mVariantCoding.getFm());
    }

    /*
     * UnitTest_VariantCoding_3
     */

    @Test
    public void UnitTest_VariantCoding_3() {

        assertEquals(mDabBandDescriptor, mVariantCoding.getDab());
    }

    /*
     * UnitTest_getAm_1
     */

    @Test
    public void UnitTest_getAm_1() {

        assertEquals(mAmBandDescriptor, mVariantCoding.getAm());
    }

    /*
     * UnitTest_getFm_1
     */

    @Test
    public void UnitTest_getFm_1() {

        assertEquals(mFmBandDescriptor, mVariantCoding.getFm());
    }

    /*
     * UnitTest_getDab_1
     */

    @Test
    public void UnitTest_getDab_1() {

        assertEquals(mDabBandDescriptor, mVariantCoding.getDab());
    }

    /*
     * UnitTest_isSupportedBand_1
     */

    @Test
    public void UnitTest_isSupportedBand_1() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isSupported()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedBand(RadioStandard.BAND_AM));
    }

    /*
     * UnitTest_isSupportedBand_2
     */

    @Test
    public void UnitTest_isSupportedBand_2() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isSupported()).thenReturn(true);
        Mockito.when(mockAmBandDescriptor.isHdRadioSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedBand(RadioStandard.BAND_AM_HD));
    }

    /*
     * UnitTest_isSupportedBand_3
     */

    @Test
    public void UnitTest_isSupportedBand_3() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isSupported()).thenReturn(false);

        assertEquals(false, variantCoding.isSupportedBand(RadioStandard.BAND_AM_HD));
    }

    /*
     * UnitTest_isSupportedBand_4
     */

    @Test
    public void UnitTest_isSupportedBand_4() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isSupported()).thenReturn(true);
        Mockito.when(mockAmBandDescriptor.isTiSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedBand(RadioStandard.BAND_TI));
    }

    /*
     * UnitTest_isSupportedBand_5
     */

    @Test
    public void UnitTest_isSupportedBand_5() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isSupported()).thenReturn(false);

        assertEquals(false, variantCoding.isSupportedBand(RadioStandard.BAND_TI));
    }

    /*
     * UnitTest_isSupportedBand_6
     */

    @Test
    public void UnitTest_isSupportedBand_6() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockFmBandDescriptor.isSupported()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedBand(RadioStandard.BAND_FM));
    }

    /*
     * UnitTest_isSupportedBand_7
     */

    @Test
    public void UnitTest_isSupportedBand_7() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockFmBandDescriptor.isSupported()).thenReturn(true);
        Mockito.when(mockFmBandDescriptor.isHdRadioSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedBand(RadioStandard.BAND_FM_HD));
    }

    /*
     * UnitTest_isSupportedBand_8
     */

    @Test
    public void UnitTest_isSupportedBand_8() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mDabBandDescriptor);

        Mockito.when(mockFmBandDescriptor.isSupported()).thenReturn(false);

        assertEquals(false, variantCoding.isSupportedBand(RadioStandard.BAND_FM_HD));
    }

    /*
     * UnitTest_isSupportedBand_9
     */

    @Test
    public void UnitTest_isSupportedBand_9() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
            (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockDabBandDescriptor.isSupported()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedBand(RadioStandard.BAND_DAB));
    }

    /*
     * UnitTest_isSupportedBand_10
     */

    @Test
    public void UnitTest_isSupportedBand_10() {

        assertEquals(true, mVariantCoding.isSupportedBand(RadioStandard.BAND_OFF));
    }

    /*
     * UnitTest_isSupportedBand_11
     */

    @Test
    public void UnitTest_isSupportedBand_11() {

        assertEquals(false, mVariantCoding.isSupportedBand(55));//band 無効な値
    }

    /*
     * UnitTest_isSupportedFrequency_1
     */

    @Test
    public void UnitTest_isSupportedFrequency_1() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.checkSupportedFrequency(531)).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedFrequency(RadioStandard.BAND_AM_HD, 531));
    }

    /*
     * UnitTest_isSupportedFrequency_2
     */

    @Test
    public void UnitTest_isSupportedFrequency_2() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.checkSupportedFrequency(531)).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedFrequency(RadioStandard.BAND_AM, 531));
    }

    /*
     * UnitTest_isSupportedFrequency_3
     */

    @Test
    public void UnitTest_isSupportedFrequency_3() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.checkSupportedFrequency(531)).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedFrequency(RadioStandard.BAND_TI, 531));
    }

    /*
     * UnitTest_isSupportedFrequency_4
     */

    @Test
    public void UnitTest_isSupportedFrequency_4() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockFmBandDescriptor.checkSupportedFrequency(87500)).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedFrequency(RadioStandard.BAND_FM, 87500));
    }

    /*
     * UnitTest_isSupportedFrequency_5
     */

    @Test
    public void UnitTest_isSupportedFrequency_5() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockFmBandDescriptor.checkSupportedFrequency(87500)).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedFrequency(RadioStandard.BAND_FM_HD, 87500));
    }

    /*
     * UnitTest_isSupportedFrequency_6
     */

    @Test
    public void UnitTest_isSupportedFrequency_6() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockDabBandDescriptor.checkSupportedFrequency(0)).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedFrequency(RadioStandard.BAND_DAB, 0));
    }

    /*
     * UnitTest_isSupportedFrequency_7
     */

    @Test
    public void UnitTest_isSupportedFrequency_7() {

        assertEquals(false, mVariantCoding.isSupportedFrequency(RadioStandard.BAND_OFF, 87500));
    }

    /*
     * UnitTest_isSupportedFrequency_8
     */

    @Test
    public void UnitTest_isSupportedFrequency_8() {

        assertEquals(false, mVariantCoding.isSupportedFrequency(55, 87500));//band 無効な値
    }

    /*
     * UnitTest_isSupportedSubChannel_1
     */

    @Test
    public void UnitTest_isSupportedSubChannel_1() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isHdRadioSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedSubChannel(RadioStandard.BAND_AM_HD));
    }

    /*
     * UnitTest_isSupportedSubChannel_2
     */

    @Test
    public void UnitTest_isSupportedSubChannel_2() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isHdRadioSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedSubChannel(RadioStandard.BAND_AM));
    }

    /*
     * UnitTest_isSupportedSubChannel_3
     */

    @Test
    public void UnitTest_isSupportedSubChannel_3() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockAmBandDescriptor.isHdRadioSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedSubChannel(RadioStandard.BAND_TI));
    }

    /*
     * UnitTest_isSupportedSubChannel_4
     */

    @Test
    public void UnitTest_isSupportedSubChannel_4() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockFmBandDescriptor.isHdRadioSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedSubChannel(RadioStandard.BAND_FM));
    }

    /*
     * UnitTest_isSupportedSubChannel_5
     */

    @Test
    public void UnitTest_isSupportedSubChannel_5() {

        RadioManager.VariantCoding variantCoding = new RadioManager.VariantCoding
        (mockAmBandDescriptor, mockFmBandDescriptor, mockDabBandDescriptor);

        Mockito.when(mockFmBandDescriptor.isHdRadioSupport()).thenReturn(true);

        assertEquals(true, variantCoding.isSupportedSubChannel(RadioStandard.BAND_FM_HD));
    }

    /*
     * UnitTest_isSupportedSubChannel_6
     */

    @Test
    public void UnitTest_isSupportedSubChannel_6() {

        assertEquals(false, mVariantCoding.isSupportedSubChannel(RadioStandard.BAND_DAB));
    }

    /*
     * UnitTest_isSupportedSubChannel_7
     */

    @Test
    public void UnitTest_isSupportedSubChannel_7() {

        assertEquals(false, mVariantCoding.isSupportedSubChannel(RadioStandard.BAND_OFF));
    }

    /*
     * UnitTest_isSupportedSubChannel_8
     */

    @Test
    public void UnitTest_isSupportedSubChannel_8() {

        assertEquals(false, mVariantCoding.isSupportedSubChannel(100));//band無効な値
    }

    /*
     * UnitTest_VariantCoding_4
     */

    @Test
    public void UnitTest_VariantCoding_4() throws Exception {

        Parcel parcel = Parcel.obtain();
        mVariantCoding.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.VariantCoding.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.VariantCoding parcelVariantCoding = (RadioManager.VariantCoding)cnst.newInstance(parcel);

        assertEquals(mVariantCoding.getAm(), parcelVariantCoding.getAm());
    }

    /*
     * UnitTest_VariantCoding_5
     */

    @Test
    public void UnitTest_VariantCoding_5() throws Exception {

        Parcel parcel = Parcel.obtain();
        mVariantCoding.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.VariantCoding.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.VariantCoding parcelVariantCoding = (RadioManager.VariantCoding)cnst.newInstance(parcel);

        assertEquals(mVariantCoding.getFm(), parcelVariantCoding.getFm());
    }

    /*
     * UnitTest_VariantCoding_6
     */

    @Test
    public void UnitTest_VariantCoding_6() throws Exception {

        Parcel parcel = Parcel.obtain();
        mVariantCoding.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?> cls = RadioManager.VariantCoding.class;
        Class<?>[] constructorParameterTypes = new Class[]{Parcel.class};
        Constructor<?> cnst = cls.getDeclaredConstructor(constructorParameterTypes);
        cnst.setAccessible(true);
        RadioManager.VariantCoding parcelVariantCoding = (RadioManager.VariantCoding)cnst.newInstance(parcel);

        assertEquals(mVariantCoding.getDab(), parcelVariantCoding.getDab());
    }

    /*
     * UnitTest_createFromParcel_12
     */

    @Test
    public void UnitTest_createFromParcel_12() {

        Parcel parcel = Parcel.obtain();
        mVariantCoding.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.VariantCoding variantCoding = RadioManager.VariantCoding.CREATOR.createFromParcel(parcel);
        assertEquals(mVariantCoding, variantCoding);
    }

    /*
     * UnitTest_newArray_8
     */

    @Test
    public void UnitTest_newArray_8() {

        int size = 1;
        RadioManager.VariantCoding[] variantCodings = RadioManager.VariantCoding.CREATOR.newArray(size);
        RadioManager.VariantCoding[] testVariantCoding = new RadioManager.VariantCoding[size];
        assertArrayEquals(variantCodings, testVariantCoding);
    }

    /*
     * UnitTest_writeToParcel_41
     */

    @Test
    public void UnitTest_writeToParcel_41() {

        Parcel parcel = Parcel.obtain();
        mVariantCoding.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.VariantCoding testVariantCoding =
                RadioManager.VariantCoding.CREATOR.createFromParcel(parcel);

        assertEquals(mVariantCoding.getAm(), testVariantCoding.getAm());
    }

    /*
     * UnitTest_writeToParcel_42
     */

    @Test
    public void UnitTest_writeToParcel_42() {

        Parcel parcel = Parcel.obtain();
        mVariantCoding.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.VariantCoding testVariantCoding =
                RadioManager.VariantCoding.CREATOR.createFromParcel(parcel);

        assertEquals(mVariantCoding.getFm(), testVariantCoding.getFm());
    }

    /*
     * UnitTest_writeToParcel_43
     */

    @Test
    public void UnitTest_writeToParcel_43() {

        Parcel parcel = Parcel.obtain();
        mVariantCoding.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        RadioManager.VariantCoding testVariantCoding =
                RadioManager.VariantCoding.CREATOR.createFromParcel(parcel);

        assertEquals(mVariantCoding.getDab(), testVariantCoding.getDab());
    }

    /*
     * UnitTest_describeContents_8
     */

    @Test
    public void UnitTest_describeContents_8() {

        assertEquals(0, mVariantCoding.describeContents());
    }

    /*
     * UnitTest_toString_8
     */

    @Test
    public void UnitTest_toString_8() {

        String str = mVariantCoding.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_9
     */

    @Test
    public void UnitTest_hashCode_9() {

        int hash = mVariantCoding.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_60
     */

    @Test
    public void UnitTest_equals_60() {

        mAmBandDescriptor = new RadioManager.AmBandDescriptor
            (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, //必ずAMはサポート 
            false, false);

        mFmBandDescriptor = new RadioManager.FmBandDescriptor
            (RadioStandard.BAND_FM, 87500, 108000, 100, 100, true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        mDabBandDescriptor = new RadioManager.DabBandDescriptor
            (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, //必ずDABは非サポート
            makeChannelInfo(),
            RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding variantCoding = 
            new RadioManager.VariantCoding(mAmBandDescriptor, mFmBandDescriptor, mDabBandDescriptor);

        assertEquals(true, mVariantCoding.equals(variantCoding));
    }

    /*
     * UnitTest_equals_61
     */

    @Test
    public void UnitTest_equals_61() {

        mAmBandDescriptor = new RadioManager.AmBandDescriptor
            (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, //必ずAMはサポート 
            false, false);

        mFmBandDescriptor = new RadioManager.FmBandDescriptor
            (RadioStandard.BAND_FM, 87500, 108000, 100, 100, true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        mDabBandDescriptor = new RadioManager.DabBandDescriptor
            (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, //必ずDABは非サポート
            null,
            RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding variantCoding = 
            new RadioManager.VariantCoding(mAmBandDescriptor, mFmBandDescriptor, mDabBandDescriptor);

        assertEquals(true, variantCoding.equals(variantCoding));    
    }

    /*
     * UnitTest_equals_62
     */

    @Test
    public void UnitTest_equals_62() {

        Object target = new Object();
        boolean flgEqual = mVariantCoding.equals(target);
        
        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_63
     */

    @Test
    public void UnitTest_equals_63() {

        mAmBandDescriptor = new RadioManager.AmBandDescriptor
            (RadioStandard.BAND_AM, 531, 1629, 9, 9, false, //必ずAMはサポートだがTest用でfalseに設定 
            false, false);

        mFmBandDescriptor = new RadioManager.FmBandDescriptor
            (RadioStandard.BAND_FM, 87500, 108000, 100, 100, true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        mDabBandDescriptor = new RadioManager.DabBandDescriptor
            (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, //必ずDABは非サポート
            null,
            RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding variantCoding = 
            new RadioManager.VariantCoding(mAmBandDescriptor, mFmBandDescriptor, mDabBandDescriptor);

        assertEquals(false, mVariantCoding.equals(variantCoding));    
    }

    /*
     * UnitTest_equals_64
     */

    @Test
    public void UnitTest_equals_64() {

        mAmBandDescriptor = new RadioManager.AmBandDescriptor
            (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, //必ずAMはサポート
            false, false);

        mFmBandDescriptor = new RadioManager.FmBandDescriptor
            (RadioStandard.BAND_FM, 87500, 108000, 100, 100, false, //必ずFMはサポートだがTest用にfalseを設定
            RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        mDabBandDescriptor = new RadioManager.DabBandDescriptor
            (RadioStandard.BAND_DAB, 0, 0, 0, 0, false, //必ずDABは非サポート
            null,
            RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding variantCoding = 
            new RadioManager.VariantCoding(mAmBandDescriptor, mFmBandDescriptor, mDabBandDescriptor);

        assertEquals(false, mVariantCoding.equals(variantCoding));    
    }

    /*
     * UnitTest_equals_65
     */

    @Test
    public void UnitTest_equals_65() {

        mAmBandDescriptor = new RadioManager.AmBandDescriptor
            (RadioStandard.BAND_AM, 531, 1629, 9, 9, true, //必ずAMはサポート
            false, false);

        mFmBandDescriptor = new RadioManager.FmBandDescriptor
            (RadioStandard.BAND_FM, 87500, 108000, 100, 100, true, //必ずFMはサポート
            RadioStandard.DEEMPHASIS_D50, RadioStandard.RDS_TYPE_RDS);

        mDabBandDescriptor = new RadioManager.DabBandDescriptor
            (RadioStandard.BAND_DAB, 0, 0, 0, 0, true, //必ずDABは非サポートだがTest用にtrueを設定
            null,
            RadioStandard.SERVICELINK_TYPE_ON);

        RadioManager.VariantCoding variantCoding = 
            new RadioManager.VariantCoding(mAmBandDescriptor, mFmBandDescriptor, mDabBandDescriptor);

        assertEquals(false, mVariantCoding.equals(variantCoding));    
    }

    /*
     * UnitTest_equals_170
     */

    @Test
    public void UnitTest_equals_170() {

        assertEquals(false, mVariantCoding.equals(null));
    }

    public static Map<String, Integer> makeChannelInfo(){

        HashMap<String, Integer> map = new HashMap<String, Integer>();
        map.put(" 5A", new Integer(174928));
        map.put(" 5B", new Integer(176640));
        map.put(" 5C", new Integer(178352));
        map.put(" 5D", new Integer(180064));
        map.put(" 6A", new Integer(181936));

        return map;
    }
}