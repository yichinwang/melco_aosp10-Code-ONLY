/**
 * @file         RadioStationListSortCommonTest.java
 * @brief        This is the class to test ComponentLabelSort
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Richu Alexander
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.icu.text.Transliterator;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioStandard;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterfaceAutoTest.STRING_SERVICE_NAME;
import static org.mockito.Mockito.when;

/**
 * @brief Generated Junit Test class for RadioServiceManager
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        RadioStationListSortCommon.class,
        LogUtility.class,
        RadioCommonInfo.class,String.class,
        DatabaseManager.class,RadioStationListSortCommon.class,
        RadioFrameworkDiagEngListener.class,
        RadioManager.ProgramInfo.class,
        RadioAudioManager.class,Transliterator.class,
        RadioObjectConverter.class,
})
@PowerMockListener(AnnotationEnabler.class)
public class RadioStationListSortCommonTest {

    /**
     * Member variable for keeping the instance of RadioManager.ProgramInfo
     */
    @Mock
    RadioManager.ProgramInfo mInfo;

    /**
     * Member variable for keeping the instance of RadioManager.ProgramInfo
     */
    @Mock
    RadioManager.ProgramInfo mInfo2;

    /**
     * Member variable for keeping the instance of RadioManager.ServiceId
     */
    @Mock
    RadioManager.ServiceId mServiceId;

    /**
     * Member variable for keeping the instance of RadioStationListSortCommon.ComponentLabelSort
     */
    @InjectMocks
    RadioStationListSortCommon.ComponentLabelSort mComponentLabelSort;

    /**
     * Member variable for keeping the instance of RadioStationListSortCommon.ServiceNameSort
     */
    @Mock
    RadioStationListSortCommon.ServiceNameSort mJudgmentType;

    /**
     * Member variable for keeping the instance of ArrayList<RadioManager.ProgramInfo
     */
    @Mock
    ArrayList<RadioManager.ProgramInfo> mProgramInfosList;

    /**
     * Member variable for keeping the instance of Transliterator
     */
    @Mock
    Transliterator mTransliterator;

    /**
     * Member variable for keeping the instance of List<RadioStationListSortCommon.ServiceNameSort>
     */
    @Mock
    List<RadioStationListSortCommon.ServiceNameSort> mServiceNameSortList;

    /**
     * Member variable for keeping the instance of  List<RadioStationListSortCommon.ComponentLabelSort>
     */
    @Mock
    List<RadioStationListSortCommon.ComponentLabelSort> mComponentLabelSortList;

    /**
     * Member variable for keeping the instance of RadioStationListSortCommon.ComponentLabelSort
     */
    @Mock
    RadioStationListSortCommon.ComponentLabelSort componentLabelSort;

    /**
     * Member variable for keeping the instance of  RadioStationListSortCommon.ComponentLabelSort
     */
    @Mock
    RadioStationListSortCommon.ComponentLabelSort componentLabelSort1;

    /**
     * Member variable for keeping the instance of RadioStationListSortCommon.ServiceNameSort
     */
    @Mock
    RadioStationListSortCommon.ServiceNameSort mServiceNameSort;

    /**
     * Member variable for keeping the instance of RadioStationListSortCommon.ServiceNameSort
     */
    @Mock
    RadioStationListSortCommon.ServiceNameSort mServiceNameSort1;


    /**
     * Member variable for keeping the instance of RadioStationListSortCommon
     */
    @InjectMocks
    RadioStationListSortCommon mRadioStationListSortCommon;

    /**
     * Member variable for keeping the instance of  RadioStationListSortCommon.CompComponentLabel
     */
    @InjectMocks
    RadioStationListSortCommon.CompComponentLabel mCompare;

    /**
     * Member variable for keeping the instance of  RadioStationListSortCommon.CompServiceName
     */
    @InjectMocks
    RadioStationListSortCommon.CompServiceName mCompServiceName;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp() {
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
    }


    /**
     * @brief Method to test getComponentLabel
     */
    @Test
    public void test_getComponentLabel() throws Exception {
        String getComponentLabel = mComponentLabelSort.getComponentLabel();
        Assert.assertEquals(mComponentLabelSort.getComponentLabel(), getComponentLabel);

    }

   /**
     * @brief Method to test getNormalizedName
     */
    @Test
    public void test_getNormalizedName() throws Exception {
        String normalizedName = mComponentLabelSort.getNormalizedName();
        Assert.assertEquals(mComponentLabelSort.getNormalizedName(), normalizedName);

    }


    /**
     * @brief Method to test getInfo
     */
    @Test
    public void test_getInfo() throws Exception {
        PowerMockito.mockStatic(RadioManager.ProgramInfo.class);
        RadioManager.ProgramInfo programInfo = mComponentLabelSort.getInfo();
        Assert.assertEquals(programInfo, mInfo);

    }

    /**
     * @brief Method to test compare
     */
    @Test
    public void test_compare_else() throws Exception {
        String desC = "srcComponentLabel";
        String srcC = "srcComponentLabel";
        String desN = "desNormalizedName";
        String srcN = "desNormalizedName";
        PowerMockito.mockStatic(String.class);
        when(componentLabelSort.getComponentLabel()).thenReturn(desC);
        when(componentLabelSort1.getComponentLabel()).thenReturn(srcC);
        when(componentLabelSort.getNormalizedName()).thenReturn(desN);
        when(componentLabelSort1.getNormalizedName()).thenReturn(srcN);
        when(componentLabelSort.getInfo()).thenReturn(mInfo);
        when(componentLabelSort1.getInfo()).thenReturn(mInfo);
        when(mInfo.getSCIdS()).thenReturn(2);
        mCompare.compare(componentLabelSort, componentLabelSort1);
    }

    /**
     * @brief Method to test compare
     */
    @Test
    public void test_compare_else_if() throws Exception {
        String desC = "srcComponentLabel";
        String srcC = "srcComponentLabel";
        String desN = "desNormalizedName";
        String srcN = "desNormalizedName";
        PowerMockito.mockStatic(String.class);
        when(componentLabelSort.getComponentLabel()).thenReturn(desC);
        when(componentLabelSort1.getComponentLabel()).thenReturn(srcC);
        when(componentLabelSort.getNormalizedName()).thenReturn(desN);
        when(componentLabelSort1.getNormalizedName()).thenReturn(srcN);
        when(componentLabelSort.getInfo()).thenReturn(mInfo);
        when(componentLabelSort1.getInfo()).thenReturn(mInfo2);
        when(mInfo.getSCIdS()).thenReturn(2);
        when(mInfo.getSCIdS()).thenReturn(1);
        mCompare.compare(componentLabelSort, componentLabelSort1);
    }

    /**
     * @brief Method to test compare
     */
    @Test
    public void test_compare_if() throws Exception {
        String desC = "srcComponentLabel";
        String srcC = "srcComponentLabel";
        String desN = "desNormalizedName";
        String srcN = "desNormalizedName";
        PowerMockito.mockStatic(String.class);
        when(componentLabelSort.getComponentLabel()).thenReturn(desC);
        when(componentLabelSort1.getComponentLabel()).thenReturn(srcC);
        when(componentLabelSort.getNormalizedName()).thenReturn(desN);
        when(componentLabelSort1.getNormalizedName()).thenReturn(srcN);
        when(componentLabelSort.getInfo()).thenReturn(mInfo);
        when(componentLabelSort1.getInfo()).thenReturn(mInfo2);
        when(mInfo.getSCIdS()).thenReturn(1);
        when(mInfo2.getSCIdS()).thenReturn(2);
        mCompare.compare(componentLabelSort, componentLabelSort1);
    }

    /**
     * @brief Method to test mCompServiceName
     */
    @Test
    public void test_mCompServiceName_if() throws Exception {
        String desC = "srcComponentLabel";
        String srcC = "srcComponentLabel";
        String desN = "desNormalizedName";
        String srcN = "desNormalizedName";
        PowerMockito.mockStatic(String.class);
        when(mServiceNameSort.getNormalizedName()).thenReturn(desC);
        when(mServiceNameSort1.getNormalizedName()).thenReturn(srcC);
        when(mServiceNameSort.getNormalizedName()).thenReturn(desN);
        when(mServiceNameSort1.getNormalizedName()).thenReturn(srcN);
        when(mServiceNameSort.getInfo()).thenReturn(mInfo);
        when(mServiceNameSort1.getInfo()).thenReturn(mInfo2);
        when(mInfo.getSCIdS()).thenReturn(1);
        when(mInfo2.getSCIdS()).thenReturn(2);
        mCompServiceName.compare(mServiceNameSort, mServiceNameSort1);
    }

    /**
     * @brief Method to test mCompServiceName
     */
    @Test
    public void test_mCompServiceName_else_if() throws Exception {
        String desC = "srcComponentLabel";
        String srcC = "srcComponentLabel";
        String desN = "desNormalizedName";
        String srcN = "desNormalizedName";
        PowerMockito.mockStatic(String.class);
        when(mServiceNameSort.getNormalizedName()).thenReturn(desC);
        when(mServiceNameSort1.getNormalizedName()).thenReturn(srcC);
        when(mServiceNameSort.getNormalizedName()).thenReturn(desN);
        when(mServiceNameSort1.getNormalizedName()).thenReturn(srcN);
        when(mServiceNameSort.getInfo()).thenReturn(mInfo);
        when(mServiceNameSort1.getInfo()).thenReturn(mInfo2);
        when(mInfo.getSCIdS()).thenReturn(2);
        when(mInfo.getSCIdS()).thenReturn(1);
        mCompServiceName.compare(mServiceNameSort, mServiceNameSort1);
    }

    /**
     * @brief Method to test mCompServiceName
     */
    @Test
    public void test_mCompServiceName() throws Exception {
        String desC = "srcComponentLabel";
        String srcC = "srcComponentLabel";
        String desN = "desNormalizedName";
        String srcN = "desNormalizedName";
        PowerMockito.mockStatic(String.class);
        when(mServiceNameSort.getNormalizedName()).thenReturn(desC);
        when(mServiceNameSort1.getNormalizedName()).thenReturn(srcC);
        when(mServiceNameSort.getNormalizedName()).thenReturn(desN);
        when(mServiceNameSort1.getNormalizedName()).thenReturn(srcN);
        when(mServiceNameSort.getInfo()).thenReturn(mInfo);
        when(mServiceNameSort1.getInfo()).thenReturn(mInfo);
        when(mInfo.getSCIdS()).thenReturn(2);
        mCompServiceName.compare(mServiceNameSort, mServiceNameSort1);
    }

    /**
     * @brief Method to test compare
     */
    @Test
    public void test_compare_if_default_value() throws Exception {
        String desC = "";
        String srcC = "";
        String desN = "";
        String srcN = "";
        PowerMockito.mockStatic(String.class);
        when(componentLabelSort.getComponentLabel()).thenReturn(desC);
        when(componentLabelSort1.getComponentLabel()).thenReturn(srcC);
        when(componentLabelSort.getNormalizedName()).thenReturn(desN);
        when(componentLabelSort1.getNormalizedName()).thenReturn(srcN);
        when(componentLabelSort.getInfo()).thenReturn(mInfo);
        when(componentLabelSort1.getInfo()).thenReturn(mInfo2);
        when(mInfo.getSCIdS()).thenReturn(1);
        when(mInfo2.getSCIdS()).thenReturn(2);
        mCompare.compare(componentLabelSort, componentLabelSort1);
    }

    /**
     * @brief Method to test createFilteredSignalStrengthList
     */
    @Test
    public void test_createFilteredSignalStrengthList_else_case() throws Exception {
        PowerMockito.mockStatic(Transliterator.class);
        ArrayList<RadioStationListSortCommon.ServiceNameSort> newList1 = new ArrayList<>();
        newList1.add(mJudgmentType);
           PowerMockito.whenNew(ArrayList.class).withAnyArguments().thenReturn(mProgramInfosList);
        mRadioStationListSortCommon.createFilteredSignalStrengthList(mProgramInfosList, 0);
    }

    /**
     * @brief Method to test createFilteredSignalStrengthList
     */
    @Test
    public void test_createFilteredSignalStrengthList_if_case() throws Exception {
        PowerMockito.mockStatic(Transliterator.class);
        ArrayList<RadioStationListSortCommon.ServiceNameSort> newList1 = new ArrayList<>();
        newList1.add(mJudgmentType);
           PowerMockito.whenNew(ArrayList.class).withAnyArguments().thenReturn(mProgramInfosList);
        mRadioStationListSortCommon.createFilteredSignalStrengthList(mProgramInfosList, 3);
    }

    /**
     * @brief Method to test combinePrimaryAndSecondary
     */
    @Test
    public void test_combinePrimaryAndSecondary() throws Exception {
       PowerMockito.mockStatic(Transliterator.class);
        ArrayList<RadioStationListSortCommon.ServiceNameSort> newList1 = new ArrayList<>();
        newList1.add(mJudgmentType);
        ArrayList<RadioStationListSortCommon.ComponentLabelSort> newList2 = new ArrayList<>();
        newList2.add(mComponentLabelSort);
        when(mInfo.getDabSCIdSType()).thenReturn(RadioStandard.DAB_SCIDS_TYPE_PRIMARY);
        when(mInfo.getServiceName()).thenReturn(STRING_SERVICE_NAME);
        when(Transliterator.getInstance("Latin-ASCII")).thenReturn(mTransliterator);
        String s = "service_name";
        PowerMockito.whenNew(RadioManager.ProgramInfo.class).withAnyArguments().thenReturn(mInfo);
        PowerMockito.whenNew(RadioStationListSortCommon.ServiceNameSort.class).withAnyArguments().thenReturn(mJudgmentType);
        when(mInfo.getServiceName()).thenReturn(s);
        when(mTransliterator.transliterate(s)).thenReturn("service_name");
        when(mJudgmentType.getInfo()).thenReturn(mInfo);
        when(mInfo.getDabSCIdSType()).thenReturn(-1);
        when(mServiceNameSortList.size()).thenReturn(2);
        when(mComponentLabelSortList.size()).thenReturn(2);
        mRadioStationListSortCommon.combinePrimaryAndSecondary(newList1, newList2);
    }



    /**
     * @brief Method to test createFilteredServiceLinkList
     */
    @Test
    public void test_createFilteredServiceLinkList() throws Exception {
       PowerMockito.mockStatic(Transliterator.class);
        ArrayList<RadioManager.ProgramInfo> newList1 = new ArrayList<>();
        newList1.add(mInfo);
        when(mInfo.getDabSCIdSType()).thenReturn(RadioStandard.DAB_SCIDS_TYPE_PRIMARY);
        when(mInfo.getServiceName()).thenReturn(STRING_SERVICE_NAME);
        when(Transliterator.getInstance("Latin-ASCII")).thenReturn(mTransliterator);
        String s = "service_name";
        PowerMockito.whenNew(RadioManager.ProgramInfo.class).withAnyArguments().thenReturn(mInfo);
        PowerMockito.whenNew(RadioStationListSortCommon.ServiceNameSort.class).withAnyArguments().thenReturn(mJudgmentType);
        when(mInfo.getServiceName()).thenReturn(s);
        when(mTransliterator.transliterate(s)).thenReturn("service_name");
        when(mJudgmentType.getInfo()).thenReturn(mInfo);
        when(mInfo.getDabSCIdSType()).thenReturn(-1);
        when(mServiceNameSortList.size()).thenReturn(2);
        when(mComponentLabelSortList.size()).thenReturn(2);
        mRadioStationListSortCommon.createFilteredServiceLinkList(newList1);
    }

    /**
     * @brief Method to test createFilteredServiceLinkList
     */
    @Test
    public void test_createFilteredServiceLinkList_else_if_case() throws Exception {
       PowerMockito.mockStatic(Transliterator.class);
        ArrayList<RadioManager.ProgramInfo> newList1 = new ArrayList<>();
        newList1.add(mInfo);
        newList1.add(mInfo);
        newList1.add(mInfo);
        when(mInfo.getDabSCIdSType()).thenReturn(RadioStandard.DAB_SCIDS_TYPE_PRIMARY);
        when(mInfo.getServiceName()).thenReturn(STRING_SERVICE_NAME);
        when(Transliterator.getInstance("Latin-ASCII")).thenReturn(mTransliterator);
        String s = "service_name";
        PowerMockito.whenNew(RadioManager.ProgramInfo.class).withAnyArguments().thenReturn(mInfo);
        PowerMockito.whenNew(RadioStationListSortCommon.ServiceNameSort.class).withAnyArguments().thenReturn(mJudgmentType);
        when(mInfo.getServiceName()).thenReturn(s);
        when(mTransliterator.transliterate(s)).thenReturn("service_name");
        when(mJudgmentType.getInfo()).thenReturn(mInfo);
        when(mInfo.getDabSCIdSType()).thenReturn(-1);
        when(mServiceNameSortList.size()).thenReturn(2);
        when(mComponentLabelSortList.size()).thenReturn(2);
        PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);


        for(RadioManager.ProgramInfo programInfo : newList1) {
            when(programInfo.getBand()).thenReturn(1003);
            //RadioManager.ServiceId serviceId =  programInfo.getServiceId();


            PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);
            PowerMockito.whenNew(RadioManager.ProgramInfo.class).withAnyArguments().thenReturn(programInfo);


            when(programInfo.getServiceId()).thenReturn(mServiceId);
            when(mServiceId.getLogicalIdType()).thenReturn(1003);

            mRadioStationListSortCommon.createFilteredServiceLinkList(newList1);
        }
    }

    /**
     * @brief Method to test createFilteredServiceLinkList
     */
    @Test
    public void test_createFilteredServiceLinkList_else_case() throws Exception {
       PowerMockito.mockStatic(Transliterator.class);
        ArrayList<RadioManager.ProgramInfo> newList1 = new ArrayList<>();
        newList1.add(mInfo);
        when(mInfo.getDabSCIdSType()).thenReturn(RadioStandard.DAB_SCIDS_TYPE_PRIMARY);
        when(mInfo.getServiceName()).thenReturn(STRING_SERVICE_NAME);
        when(Transliterator.getInstance("Latin-ASCII")).thenReturn(mTransliterator);
        String s = "service_name";
        PowerMockito.whenNew(RadioManager.ProgramInfo.class).withAnyArguments().thenReturn(mInfo);
        PowerMockito.whenNew(RadioStationListSortCommon.ServiceNameSort.class).withAnyArguments().thenReturn(mJudgmentType);
        when(mInfo.getServiceName()).thenReturn(s);
        when(mTransliterator.transliterate(s)).thenReturn("service_name");
        when(mJudgmentType.getInfo()).thenReturn(mInfo);
        when(mInfo.getDabSCIdSType()).thenReturn(-1);
        when(mServiceNameSortList.size()).thenReturn(2);
        when(mComponentLabelSortList.size()).thenReturn(2);
        for(RadioManager.ProgramInfo programInfo : newList1)
        when(programInfo.getBand()).thenReturn(3);
        mRadioStationListSortCommon.createFilteredServiceLinkList(newList1);
    }




   /**
     * @brief Private method to create Object for  InnerClass of createInnerClassobject
     * @return Object : Returns Object of Inner class.
     * @throws Exception : Exception thrown.
     */
    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.radioservice.data.stub" +
                ".RadioStationListSortCommon$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(RadioStationListSortCommon.ServiceNameSort.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mJudgmentType);
    }

}

