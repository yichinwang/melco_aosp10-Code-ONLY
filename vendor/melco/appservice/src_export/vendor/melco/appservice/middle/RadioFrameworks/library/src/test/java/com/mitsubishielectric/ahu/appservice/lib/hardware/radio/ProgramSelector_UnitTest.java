package com.mitsubishielectric.ahu.appservice.lib.hardware.radio;

import android.annotation.NonNull;
import android.os.Parcel;

import static com.mitsubishielectric.ahu.appservice.lib.hardware.radio.ProgramSelector.*;
import static org.junit.Assert.*;
import org.junit.Test;
import org.junit.Ignore;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;
import java.lang.reflect.*;
import java.util.Arrays;

@RunWith(RobolectricTestRunner.class )
@Config(sdk = 27)
@PowerMockIgnore({ "org.mockito.*", "org.powermock.*", "org.robolectric.*", "android.os.*" })
public class ProgramSelector_UnitTest {

    public ProgramSelector mProgramSelector =
            ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_MPS);

    /*
     * UnitTest_ProgramSelector_1
     */

    @Test
    public void UnitTest_ProgramSelector_1() throws Exception {

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        int band = RadioStandard.BAND_OFF;
        Field field = selector.getClass().getDeclaredField("mBand");
        field.setAccessible(true);
        band = (int)field.get(selector);

        assertEquals(RadioStandard.BAND_FM, band);
    }

    /*
     * UnitTest_ProgramSelector_2
     */

    @Test
    public void UnitTest_ProgramSelector_2() throws Exception {

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        boolean flgEqual = false;
        ProgramSelector.Identifier classIdentifier = null;
        Field field = selector.getClass().getDeclaredField("mPrimaryId");
        field.setAccessible(true);
        classIdentifier = (ProgramSelector.Identifier)field.get(selector);
        flgEqual = identifier.equals(classIdentifier);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_ProgramSelector_3
     */

    @Test
    public void UnitTest_ProgramSelector_3() throws Exception {

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector.Identifier[] secondaryIdentifiers = createSecondaryIdentifier();
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, secondaryIdentifiers);
        boolean flgEqual = false;
        ProgramSelector.Identifier[] classIdentifiers = null;
        Field field = selector.getClass().getDeclaredField("mSecondaryIds");
        field.setAccessible(true);
        classIdentifiers = (ProgramSelector.Identifier[])field.get(selector);
        flgEqual = Arrays.equals(secondaryIdentifiers, classIdentifiers);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_ProgramSelector_4
     */

    @Test(expected=IllegalArgumentException.class)
    public void UnitTest_ProgramSelector_4(){

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector.Identifier[] secondaryIds =  new ProgramSelector.Identifier[2];
        new ProgramSelector(RadioStandard.BAND_FM, identifier, secondaryIds);
    }

    /*
     * UnitTest_getBand_1
     */

    @Test
    public void UnitTest_getBand_1(){

        ProgramSelector selector = mProgramSelector;
        int band = selector.getBand();

        assertEquals(RadioStandard.BAND_FM, band);
    }

    /*
     * UnitTest_getPrimaryId_1
     */

    @Test
    public void UnitTest_getPrimaryId_1(){

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        ProgramSelector.Identifier classIdentifier = selector.getPrimaryId();
        boolean flgEqual = identifier.equals(classIdentifier);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_getSecondaryIds_1
     */

    @Test
    public void UnitTest_getSecondaryIds_1(){

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector.Identifier[] secondaryIdentifiers = createSecondaryIdentifier();
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, secondaryIdentifiers);
        ProgramSelector.Identifier[] classIdentifiers = selector.getSecondaryIds();
        boolean flgEqual = Arrays.equals(secondaryIdentifiers, classIdentifiers);

        assertEquals(true, flgEqual);

    }

    /*
     * UnitTest_getFirstId_1
     */

    @Test
    public void UnitTest_getFirstId_1(){

        ProgramSelector selector = mProgramSelector;
        long id = selector.getFirstId(IDENTIFIER_TYPE_AMFM_FREQUENCY);

        assertEquals(87500, id);
    }

    /*
     * UnitTest_getFirstId_2
     */

    @Test(expected=IllegalArgumentException.class)
    public void UnitTest_getFirstId_2(){

        ProgramSelector selector = mProgramSelector;
        long id = selector.getFirstId(ProgramSelector.IDENTIFIER_TYPE_DAB_ENSEMBLE);
    }

    /*
     * UnitTest_getFirstId_3
     */

    @Test
    public void UnitTest_getFirstId_3(){

//        ProgramSelector selector = mProgramSelector;
//
//        Mockito.when(mTunerAdapter.step(RadioCommon.DIRECTION_UP, false, 87500, 1)).thenReturn(RadioCommon.STATUS_OK);
//        long id = selector.getFirstId(IDENTIFIER_TYPE_AMFM_FREQUENCY);
//
//        assertEquals(87500, id);
    }

    /*
     * UnitTest_createFrequencySelector_1
     */

    @Test
    public void UnitTest_createFrequencySelector_1(){

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_DAB, 0, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        assertEquals(true, selector instanceof ProgramSelector);
        assertEquals(IDENTIFIER_TYPE_DAB_FREQUENCY, selector.getPrimaryId().getType());
    }

    /*
     * UnitTest_createFrequencySelector_2
     */

    @Test
    public void UnitTest_createFrequencySelector_2(){

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);

        assertEquals(true, selector instanceof ProgramSelector);
        assertEquals(IDENTIFIER_TYPE_AMFM_FREQUENCY, selector.getPrimaryId().getType());
    }

    /*
     * UnitTest_createServiceIdSelector_1
     */

    @Test
    public void UnitTest_createServiceIdSelector_1(){

        RadioManager.ServiceId serviceId = RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector selectorSrc = ProgramSelector.createServiceIdSelector(serviceId);
        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector selectorparcel = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        boolean flgEqual = selectorparcel.equals(selectorSrc);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_toString_1
     */

    @Test
    public void UnitTest_toString_1(){

        String str = mProgramSelector.toString();
        boolean flgNotEqual = !str.equals("");

        // 空文字以外の文字列返却をOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_hashCode_1
     */

    @Test
    public void UnitTest_hashCode_1(){

        int hash = mProgramSelector.hashCode();
        boolean flgNotEqual = false;
        if(hash != 0) {
            flgNotEqual = true;
        }

        // 0でなければをOKとする
        assertEquals(true, flgNotEqual);
    }

    /*
     * UnitTest_equals_1
     */

    @Test
    public void UnitTest_equals_1(){

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        boolean flgEqual = selector.equals(selector);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_equals_2
     */

    @Test
    public void UnitTest_equals_2(){

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Object target = new Object();
        boolean flgEqual = selector.equals(target);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_3
     */

    @Test
    public void UnitTest_equals_3(){
        // TODO この試験はUnitTest_equals_2と同じため不要

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        Object target = new Object();
        boolean flgEqual = selector.equals(target);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_4
     */

    @Test
    public void UnitTest_equals_4(){

        ProgramSelector selectorparcel = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector selectorSrc = ProgramSelector.createFrequencySelector(RadioStandard.BAND_AM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        boolean flgEqual = selectorparcel.equals(selectorSrc);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_5
     */

    @Test
    public void UnitTest_equals_5(){

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector selectorparcel = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        RadioManager.ServiceId serviceId = RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_FM, 88000, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector selectorSrc = ProgramSelector.createServiceIdSelector(serviceId);
        boolean flgEqual = selectorparcel.equals(selectorSrc);

        assertEquals(false, flgEqual);
    }

    /*
     * UnitTest_equals_6
     */

    @Test
    public void UnitTest_equals_6(){

        ProgramSelector.Identifier identifier = createFrequencyIdentifier();
        ProgramSelector selectorparcel = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        RadioManager.ServiceId serviceId = RadioManager.ServiceId.createFrequencyServiceId(RadioStandard.BAND_FM, 87500, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector selectorSrc = ProgramSelector.createServiceIdSelector(serviceId);
        boolean flgEqual = selectorparcel.equals(selectorSrc);

        assertEquals(true, flgEqual);
    }

    /*
     * UnitTest_ProgramSelector_5
     */

    @Test
    public void UnitTest_ProgramSelector_5() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?>[] params = {Parcel.class};
        Constructor<ProgramSelector> constructor = ProgramSelector.class.getDeclaredConstructor(params);
        constructor.setAccessible(true);
        ProgramSelector selectorparcel = (ProgramSelector)constructor.newInstance(parcel);

        assertEquals(mProgramSelector.getBand(), selectorparcel.getBand());
    }

    /*
     * UnitTest_ProgramSelector_6
     */

    @Test
    public void UnitTest_ProgramSelector_6() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?>[] params = {Parcel.class};
        Constructor<ProgramSelector> constructor = ProgramSelector.class.getDeclaredConstructor(params);
        constructor.setAccessible(true);
        ProgramSelector selectorparcel = (ProgramSelector)constructor.newInstance(parcel);

        assertEquals(mProgramSelector.getPrimaryId(), selectorparcel.getPrimaryId());
    }

    /*
     * UnitTest_ProgramSelector_7
     */

    @Test
    public void UnitTest_ProgramSelector_7() throws Exception {

        Parcel parcel = Parcel.obtain();
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        Class<?>[] params = {Parcel.class};
        Constructor<ProgramSelector> constructor = ProgramSelector.class.getDeclaredConstructor(params);
        constructor.setAccessible(true);
        ProgramSelector selectorparcel = (ProgramSelector)constructor.newInstance(parcel);

        assertArrayEquals(mProgramSelector.getSecondaryIds(), selectorparcel.getSecondaryIds());
    }

    /*
     * UnitTest_ProgramSelector_8
     */

    @Test(expected = IllegalArgumentException.class)
    public void UnitTest_ProgramSelector_8() throws Exception {

        Parcel parcel = Parcel.obtain();
        ProgramSelector.Identifier primary =
                new ProgramSelector.Identifier(IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
        ProgramSelector.Identifier[] secondary = {null,null};
        ProgramSelector testprogramSelector = new ProgramSelector(RadioStandard.BAND_FM, primary, secondary);
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
    }

    /*
     * UnitTest_writeToParcel_1
     */

    @Test
    public void UnitTest_writeToParcel_1(){

        Parcel parcel = Parcel.obtain();
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        ProgramSelector testProgramSelector = ProgramSelector.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramSelector.getBand(), testProgramSelector.getBand());
    }

    /*
     * UnitTest_writeToParcel_2
     */

    @Test
    public void UnitTest_writeToParcel_2(){

        Parcel parcel = Parcel.obtain();
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        ProgramSelector testProgramSelector = ProgramSelector.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramSelector.getPrimaryId(), testProgramSelector.getPrimaryId());
    }

    /*
     * UnitTest_writeToParcel_3
     */

    @Test
    public void UnitTest_writeToParcel_3(){

        Parcel parcel = Parcel.obtain();
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        ProgramSelector testProgramSelector = ProgramSelector.CREATOR.createFromParcel(parcel);

        assertArrayEquals(mProgramSelector.getSecondaryIds(), testProgramSelector.getSecondaryIds());
    }

    /*
     * UnitTest_describeContents_1
     */

    @Test
    public void UnitTest_describeContents_1(){

        int contents = mProgramSelector.describeContents();
        assertEquals(0, contents);
    }

    /*
     * UnitTest_createFromParcel_1
     */

    @Test
    public void UnitTest_createFromParcel_1(){

        Parcel parcel = Parcel.obtain();
        mProgramSelector.writeToParcel(parcel, 0);
        parcel.setDataPosition(0);
        ProgramSelector testProgramSelector = ProgramSelector.CREATOR.createFromParcel(parcel);

        assertEquals(mProgramSelector, testProgramSelector);
    }

    /*
     * UnitTest_newArray_1
     */

    @Test
    public void UnitTest_newArray_1(){

        int size = 1;
        ProgramSelector[] programSelectors = ProgramSelector.CREATOR.newArray(size);
        ProgramSelector[] testprogramSelectors = new ProgramSelector[size];

        assertArrayEquals(programSelectors, testprogramSelectors);
    }

    /*
     * UnitTest_createPrimaryComponentSelector_1
     */

    @Test
    public void UnitTest_createPrimaryComponentSelector_1(){

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_DAB, 0, RadioStandard.HDRADIO_SUBCHANNEL_SPS1);
        ProgramSelector componentSelector = ProgramSelector.createPrimaryComponentSelector(selector);

        assertEquals(true, componentSelector instanceof ProgramSelector);
    }

    /*
     * UnitTest_createPrimaryComponentSelector_2
     * selctorSecondary.getBand()　== RadioStandard.BAND_FM
     */

    @Test
    public void UnitTest_createPrimaryComponentSelector_2(){

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 0, RadioStandard.HDRADIO_SUBCHANNEL_SPS1);
        ProgramSelector componentSelector = ProgramSelector.createPrimaryComponentSelector(selector);

        assertEquals(true, componentSelector == null);
    }

    /*
     * UnitTest_createPrimaryComponentSelector_3
     * selctorSecondary.getPrimaryId()　== null
     */

    @Test
    @Ignore("ProgramSelector生成の際に変数であるprimaryIdはNullチェックでエラーになるのでこの試験項目は一旦保留")
    public void UnitTest_createPrimaryComponentSelector_3(){

        ProgramSelector.Identifier identifier = null;
        ProgramSelector.Identifier identifiers = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier[] aryIdentifier ={identifiers};
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, aryIdentifier);
        ProgramSelector componentSelector = ProgramSelector.createPrimaryComponentSelector(selector);

        assertEquals(true, componentSelector == null);
    }

    /*
     * UnitTest_createPrimaryComponentSelector_4
     * selctorSecondary.getSecondaryIds()　== null
     */

    @Test
    public void UnitTest_createPrimaryComponentSelector_4(){

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_FM, identifier, null);
        ProgramSelector componentSelector = ProgramSelector.createPrimaryComponentSelector(selector);

        assertEquals(true, componentSelector == null);
    }


    /*
     * UnitTest_createPrimaryComponentSelector_5
     * selctorSecondary.getSecondaryIds().length == 0
     */

    @Test
    public void UnitTest_createPrimaryComponentSelector_5(){

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_DAB, 0, RadioStandard.HDRADIO_SUBCHANNEL_OFF);
        ProgramSelector componentSelector = ProgramSelector.createPrimaryComponentSelector(selector);

        assertEquals(true, componentSelector == null);
    }

    /**
     * UnitTest_createPrimaryComponentSelector_6
     * ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT = 0x000000001e001f10 (Primary)
     */
    @Test
    public void UnitTest_createPrimaryComponentSelector_6(){
        boolean flg = true;

        ProgramSelector selector = createFrequencySelector2(RadioStandard.BAND_DAB, 0,0x000000001e001f10);
        int band = selector.getBand();
        ProgramSelector.Identifier primaryId = selector.getPrimaryId();
        ProgramSelector.Identifier[] secondaryId = new ProgramSelector.Identifier[selector.getSecondaryIds().length];
        for (int i=0; i<selector.getSecondaryIds().length; i++) {
            secondaryId[i] = selector.getSecondaryIds()[i];
        }

        ProgramSelector componentSelector = ProgramSelector.createPrimaryComponentSelector(selector);
        //各値の比較
        if (band != componentSelector.getBand()){
            flg = false;
        }
        if (!primaryId.equals(componentSelector.getPrimaryId())){
            flg = false;
        }
        if (secondaryId.length == componentSelector.getSecondaryIds().length) {
            for (int i=0; i<componentSelector.getSecondaryIds().length; i++) {
                if (!secondaryId[i].equals(componentSelector.getSecondaryIds()[i])) {
                    flg = false;
                }
            }
        }else{
            flg = false;
        }

        assertEquals(true, flg);
    }

    /**
     * UnitTest_createPrimaryComponentSelector_7
     * ProgramSelector.IDENTIFIER_TYPE_DAB_SID_EXT = 0x000000000e001f11 (Secondary)
     */
    @Test
    public void UnitTest_createPrimaryComponentSelector_7(){
        boolean flg = true;

        //createPrimary
        ProgramSelector primarySelector = createFrequencySelector2(RadioStandard.BAND_DAB, 0,0x000000001e001f10);
        int band = primarySelector.getBand();
        ProgramSelector.Identifier primaryId = primarySelector.getPrimaryId();
        ProgramSelector.Identifier[] secondaryId = new ProgramSelector.Identifier[primarySelector.getSecondaryIds().length];
        for (int i=0; i<primarySelector.getSecondaryIds().length; i++) {
            secondaryId[i] = primarySelector.getSecondaryIds()[i];
        }

        //createSecondary
        ProgramSelector secondarySelector = createFrequencySelector2(RadioStandard.BAND_DAB, 0,0x000000000e001f11);

        ProgramSelector componentSelector = ProgramSelector.createPrimaryComponentSelector(secondarySelector);
        //各値の比較
        if (band != componentSelector.getBand()){
            flg = false;
        }
        if (!primaryId.equals(componentSelector.getPrimaryId())){
            flg = false;
        }
        if (secondaryId.length == componentSelector.getSecondaryIds().length) {
            for (int i=0; i<componentSelector.getSecondaryIds().length; i++) {
                if (!secondaryId[i].equals(componentSelector.getSecondaryIds()[i])) {
                    flg = false;
                }
            }
        }else{
            flg = false;
        }

        assertEquals(true, flg);
    }

    /*
     * UnitTest_createPrimaryComponentSelectorFromProgramInfo_1
     */

    @Test
    public void UnitTest_createPrimaryComponentSelectorFromProgramInfo_1(){

        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 0);
        ProgramSelector primaryComponentSelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(RadioStandard.BAND_DAB, physicalId, logicalId);

        assertEquals(true, primaryComponentSelector instanceof ProgramSelector);
    }

    /*
     * UnitTest_createPrimaryComponentSelectorFromProgramInfo_2
     * band != RadioStandard.BAND_DAB
     */

    @Test
    public void UnitTest_createPrimaryComponentSelectorFromProgramInfo_2(){

        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 0);
        ProgramSelector primaryComponentSelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(RadioStandard.BAND_FM, physicalId, logicalId);

        assertEquals(true, primaryComponentSelector == null);
    }

    /*
     * UnitTest_createPrimaryComponentSelectorFromProgramInfo_3
     * physicalId == null
     */

    @Test
    public void UnitTest_createPrimaryComponentSelectorFromProgramInfo_3(){

        ProgramSelector.Identifier physicalId = null;
        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 0);
        ProgramSelector primaryComponentSelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(RadioStandard.BAND_DAB, physicalId, logicalId);

        assertEquals(true, primaryComponentSelector == null);
    }

    /*
     * UnitTest_createPrimaryComponentSelectorFromProgramInfo_4
     * logicalId == null
     */

    @Test
    public void UnitTest_createPrimaryComponentSelectorFromProgramInfo_4(){

        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 0);
        ProgramSelector.Identifier logicalId = null;
        ProgramSelector primaryComponentSelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(RadioStandard.BAND_DAB, physicalId, logicalId);

        assertEquals(true, primaryComponentSelector == null);
    }

    /*
     * UnitTest_createPrimaryComponentSelectorFromProgramInfo_5
     * logicalId.getType() != IDENTIFIER_TYPE_DAB_SID_EXT
     */

    @Test
    public void UnitTest_createPrimaryComponentSelectorFromProgramInfo_5(){

        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SCID, 0);
        ProgramSelector primaryComponentSelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(RadioStandard.BAND_DAB, physicalId, logicalId);

        assertEquals(true, primaryComponentSelector instanceof ProgramSelector);
    }

    /**
     * UnitTest_createPrimaryComponentSelectorFromProgramInfo_6
     * logicalId.value = 0x000000001e001f10 (Primary)
     */
    @Test
    public void UnitTest_createPrimaryComponentSelectorFromProgramInfo_6(){
        ProgramSelector.Identifier pPhysicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier[] pLogicalId = {new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000001e001f10)};
        ProgramSelector primarySelector = new ProgramSelector(RadioStandard.BAND_DAB, pPhysicalId, pLogicalId );


        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000001e001f10);
        ProgramSelector primaryComponentSelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(RadioStandard.BAND_DAB, physicalId, logicalId);

        assertEquals(true, primaryComponentSelector.equals(primarySelector));
    }

    /**
     * UnitTest_createPrimaryComponentSelectorFromProgramInfo_7
     * logicalId.value = 0x000000000e001f11 (Secondary)
     */
    @Test
    public void UnitTest_createPrimaryComponentSelectorFromProgramInfo_7(){
        ProgramSelector.Identifier pPhysicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier[] pLogicalId = {new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 0x000000001e001f10)};
        ProgramSelector primarySelector = new ProgramSelector(RadioStandard.BAND_DAB, pPhysicalId, pLogicalId );

        ProgramSelector.Identifier physicalId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, 0);
        ProgramSelector.Identifier logicalId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SCID, 0x000000000e001f11);
        ProgramSelector primaryComponentSelector = ProgramSelector.createPrimaryComponentSelectorFromProgramInfo(RadioStandard.BAND_DAB, physicalId, logicalId);

        assertEquals(true, primaryComponentSelector.equals(primarySelector));
    }

    /*
     * UnitTest_getIdentifierTypeDabSidExtValue_1
     * mBand != RadioStandard.BAND_DAB
     */

    @Test
    public void UnitTest_getIdentifierTypeDabSidExtValue_1() throws Exception {

        ProgramSelector selector = ProgramSelector.createFrequencySelector(RadioStandard.BAND_FM, 0, RadioStandard.HDRADIO_SUBCHANNEL_SPS1);
        Method method = ProgramSelector.class.getDeclaredMethod("getIdentifierTypeDabSidExtValue");
        method.setAccessible(true);
        long ans = 0;

        assertEquals(ans, method.invoke(selector));
    }

    /*
     * UnitTest_getIdentifierTypeDabSidExtValue_2
     * mBand == RadioStandard.BAND_DAB
     */

    @Test
    public void UnitTest_getIdentifierTypeDabSidExtValue_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector selector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("getIdentifierTypeDabSidExtValue");
        method.setAccessible(true);
        long ans = primaryId.getValue();

        assertEquals(ans, method.invoke(selector));
    }

    /*
     * UnitTest_getIdentifierTypeDabSidExtValue_3
     * mBand != RadioStandard.BAND_DAB
     */

    @Test
    public void UnitTest_getIdentifierTypeDabSidExtValue_3() throws Exception {

    }

    /*
     * UnitTest_hasSecondaryComponent_1
     */

    @Test
    public void UnitTest_hasSecondaryComponent_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 268435456);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        boolean ans = programSelector.hasSecondaryComponent();

        assertEquals(true, ans);
    }

    /*
     * UnitTest_hasSecondaryComponentFromIdentifier_1
     */

    @Test
    public void UnitTest_hasSecondaryComponentFromIdentifier_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 268435456);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        boolean ans = programSelector.hasSecondaryComponentFromIdentifier(primaryId);

        assertEquals(true, ans);
    }

    /*
     * UnitTest_hasSecondaryComponentFromIdentifier_2
     */

    @Test
    public void UnitTest_hasSecondaryComponentFromIdentifier_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SCID, 268435456);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        boolean ans = programSelector.hasSecondaryComponentFromIdentifier(primaryId);

        assertEquals(false, ans);
    }

    /*
     * UnitTest_hasSecondaryComponentFromIdentifierValue_1
     */

    @Test
    public void UnitTest_hasSecondaryComponentFromIdentifierValue_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("hasSecondaryComponentFromIdentifierValue", long.class);
        method.setAccessible(true);
        boolean ans = (boolean)method.invoke(programSelector, 0x10000000);

        assertEquals(true, ans);
    }

    /*
     * UnitTest_hasSecondaryComponentFromIdentifierValue_2
     */

    @Test
    public void UnitTest_hasSecondaryComponentFromIdentifierValue_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("hasSecondaryComponentFromIdentifierValue", long.class);
        method.setAccessible(true);
        boolean ans = (boolean)method.invoke(programSelector, 0x100);

        assertEquals(false, ans);
    }

    /*
     * UnitTest_hasSecondaryComponentFromIdentifierValue_3
     */

    @Test
    public void UnitTest_hasSecondaryComponentFromIdentifierValue_3() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("hasSecondaryComponentFromIdentifierValue", long.class);
        method.setAccessible(true);
        boolean ans = (boolean)method.invoke(programSelector, 0);

        assertEquals(false, ans);
    }

    /*
     * UnitTest_getEcc_1
     */

    @Test
    public void UnitTest_getSId_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 268431360);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        long ans = programSelector.getSId();

        assertEquals(0x0FFFF, ans);
    }

    /*
     * UnitTest_getSIdFromIdentifier_1
     */

    @Test
    public void UnitTest_getSIdFromIdentifier_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 268431360);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        long ans = programSelector.getSIdFromIdentifier(primaryId);

        assertEquals(0x0FFFF, ans);
    }

    /*
     * UnitTest_getSIdFromIdentifier_2
     */

    @Test
    public void UnitTest_getSIdFromIdentifier_2() throws Exception {

        ProgramSelector.Identifier identifier = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SCID,100);
        long ans = ProgramSelector.getEccFromIdentifier(identifier);

        assertEquals(0, ans);
    }

    /*
     * UnitTest_getEccFromIdentifierValue_1
     */

    @Test
    public void UnitTest_getSIdFromIdentifierValue_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("getSIdFromIdentifierValue", long.class);
        method.setAccessible(true);
        long ans = (long)method.invoke(programSelector, 0x0FFFF000);

        assertEquals(0x0FFFF, ans);
    }

    /*
     * UnitTest_getSIdFromIdentifierValue_2
     */

    @Test
    public void UnitTest_getSIdFromIdentifierValue_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("getSIdFromIdentifierValue", long.class);
        method.setAccessible(true);
        long ans = (long)method.invoke(programSelector, 0);

        assertEquals(0, ans);
    }

    /*
     * UnitTest_getEcc_1
     */

    @Test
    public void UnitTest_getEcc_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 4080);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        long ans = programSelector.getEcc();

        assertEquals(0xFF, ans);
    }

    /*
     * UnitTest_getEccFromIdentifier_1
     */

    @Test
    public void UnitTest_getEccFromIdentifier_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 4080);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        long ans = programSelector.getEccFromIdentifier(primaryId);

        assertEquals(0xFF, ans);
    }

    /*
     * UnitTest_getEccFromIdentifier_2
     */

    @Test
    public void UnitTest_getEccFromIdentifier_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SCID, 174298);
        long ans = ProgramSelector.getEccFromIdentifier(primaryId);
        assertEquals(0, ans);
    }

    /*
     * UnitTest_getEccFromIdentifierValue_1
     */

    @Test
    public void UnitTest_getEccFromIdentifierValue_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("getEccFromIdentifierValue", long.class);
        method.setAccessible(true);
        long ans = (long)method.invoke(programSelector, 0x00000FF0);

        assertEquals(0xFF, ans);
    }

    /*
     * UnitTest_getEccFromIdentifierValue_2
     */

    @Test
    public void UnitTest_getEccFromIdentifierValue_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("getEccFromIdentifierValue", long.class);
        method.setAccessible(true);
        long ans = (long)method.invoke(programSelector, 0);

        assertEquals(0, ans);
    }

    /*
     * UnitTest_getSCIdS_1
     */

    @Test
    public void UnitTest_getSCIdS_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 15);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        long ans = programSelector.getSCIdS();

        assertEquals(0xF, ans);
    }

    /*
     * UnitTest_getSCIdSFromIdentifier_1
     */

    @Test
    public void UnitTest_getSCIdSFromIdentifier_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 15);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        long ans = programSelector.getSCIdSFromIdentifier(primaryId);

        assertEquals(0xF, ans);
    }

    /*
     * UnitTest_getSCIdSFromIdentifier_2
     */

    @Test
    public void UnitTest_getSCIdSFromIdentifier_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(ProgramSelector.IDENTIFIER_TYPE_DAB_SCID, 174298);
        long ans = ProgramSelector.getSCIdSFromIdentifier(primaryId);
        assertEquals(0, ans);
    }

    /*
     * UnitTest_getSCIdSFromIdentifierValue_1
     */

    @Test
    public void UnitTest_getSCIdSFromIdentifierValue_1() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("getSCIdSFromIdentifierValue", long.class);
        method.setAccessible(true);
        long ans = (long)method.invoke(programSelector, 0x0000000F);

        assertEquals(0xF, ans);
    }

    /*
     * UnitTest_Identifier_1
     */

    @Test
    public void UnitTest_Identifier_1() throws Exception {
        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_HD_STATION_NAME, 174298);
    }

    /*
     * UnitTest_getSCIdSFromIdentifierValue_2
     */

    @Test
    public void UnitTest_getSCIdSFromIdentifierValue_2() throws Exception {

        ProgramSelector.Identifier primaryId = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, 174298);
        ProgramSelector programSelector = new ProgramSelector(RadioStandard.BAND_DAB, primaryId, null);
        Method method = ProgramSelector.class.getDeclaredMethod("getEccFromIdentifierValue", long.class);
        method.setAccessible(true);
        long ans = (long)method.invoke(programSelector, 0);

        assertEquals(0, ans);
    }

    public static ProgramSelector.Identifier createFrequencyIdentifier() {
        return new ProgramSelector.Identifier(IDENTIFIER_TYPE_AMFM_FREQUENCY, 87500);
    }

    public static ProgramSelector.Identifier[] createSecondaryIdentifier() {

        ProgramSelector.Identifier[] secondaryIds =  new ProgramSelector.Identifier[1];
        secondaryIds[0] = new ProgramSelector.Identifier(IDENTIFIER_TYPE_RDS_PI, 0);
        return secondaryIds;
    }

    /**
     * 周波数選局用のProgramSelectorを作成
     * <p>
     * Trace tag #SRC-IF-RAD-createFrequencySelector-V01#
     * @return ProgramSelector
     * @param band          [in] Band({@link RadioStandard.Band})
     * @param frequency     [in] frequency(KHz)
     * @param selectorValue    [in] selectorValue (long)
     * <p>
     * for framework use only
     */
    public static @NonNull
    ProgramSelector createFrequencySelector2(
            @RadioStandard.Band int band, int frequency,  long selectorValue) {

        // primary識別子生成
        ProgramSelector.Identifier primary;
        ProgramSelector.Identifier value;
        if(band == RadioStandard.BAND_DAB) {
            primary = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_FREQUENCY, frequency);
            value = new ProgramSelector.Identifier(IDENTIFIER_TYPE_DAB_SID_EXT, selectorValue);
        } else {
            primary = new ProgramSelector.Identifier(IDENTIFIER_TYPE_AMFM_FREQUENCY, frequency);
            value = new ProgramSelector.Identifier(IDENTIFIER_TYPE_RDS_PI, selectorValue);
        }

        // Secondary識別子生成
        ProgramSelector.Identifier[] secondary = new ProgramSelector.Identifier[]{value};

        return new ProgramSelector(band, primary, secondary);
    }
}