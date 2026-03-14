/**
 * @file      DabManagerTest.java
 * @brief     This class contains the Junit test case for DabManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Eldhose Kurien
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.utils;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PtyInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Direction.DIRECTION_DOWN;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Direction.DIRECTION_UP;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.THREE_VALUE;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.ZERO_VALUE;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief Junit Test class for SourceNotifications.
 */

@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class, LogUtility.class,
        SourceNotifications.class,
        RadioFrameworkInterface.class,
        RadioObjectConverter.class})
@PowerMockListener(AnnotationEnabler.class)
public class DabManagerTest {

    /**
     * Constant value to denote default start positin.
     */
    public static final int DEFAULT_START_POSITION = 0;

    /**
     * Constant value to denote field DAB station list.
     */
    public static final String FIELD_DAB_STATION_LIST = "mDabStationList";

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of dabStationList.
     */
    @Mock
    private List<RadioManager.ProgramInfo> mdabStationList ;

    /**
     * Member variable for keeping the instance of EnsembleInfo.
     */
    @Mock
    private List<EnsembleInfo> ensembleInfos;

    /**
     * Member variable for keeping the instance of RadioManager.ProgramInfo.
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of RadioTuner.
     */
    @Mock
    private RadioTuner mRadioTuner;

    /**
     * Member variable for keeping the instance of List<RadioManager.ProgramInfo>.
     */
    private List<RadioManager.ProgramInfo> mDabStationList;

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of DabManager.
     */
    DabManager dabManager;

    /**
     * Member variable for keeping the instance of RadioObjectConverter.
     */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;

    /**
     * Member variable for keeping the instance of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of StationIdInfo.
     */
    @Mock
    private StationIdInfo stationIdInfo;

    /**
     * Member variable for keeping the instance of PtyInfo.
     */
    @Mock
    private PtyInfo mPtyInfo;

    /**
     * @brief Method to initialize DabManager
     */
    @Before
    public void setup(){
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(RadioObjectConverter.class);
        Mockito.when(RadioObjectConverter.getInstance()).thenReturn(mRadioObjectConverter);
        dabManager = DabManager.getInstance();
        try {
            mDabStationList = new ArrayList<>();
            mDabStationList.add(mProgramInfo);
            mDabStationList.add(mProgramInfo);
            Field stepExprField = dabManager.getClass().getDeclaredField("mDabStationList");
            FieldSetter.setField(dabManager, stepExprField, mDabStationList);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Whitebox.setInternalState(dabManager, "mRadioFrameworkInterface", mRadioFrameworkInterface);
    }

    /**
     * @brief Method to test setStationList.
     */
    @Test
    public void test_setStationList(){
        mDabStationList = new ArrayList<>();
        mDabStationList.add(mProgramInfo);
        dabManager.setStationList(mDabStationList);
        Assert.assertNotNull(dabManager);

    }

    /**
     * @brief Method to test convertListForHmi_else_case.
     */
    @Test
    public void test_convertListForHmi_else_case(){
        dabManager.setStationList(null);
        Assert.assertNotNull(dabManager);

    }

    /**
     * @brief Method to test GetInstance .
     */
    @Test
    public void testGetInstance() throws Exception {
        DabManager result = DabManager.getInstance();
        Assert.assertEquals(result, dabManager);
    }

    /**
     * @brief Method to test setRadioFrameworkInterfaceInstance .
     */
    @Test
    public void test_setRadioFrameworkInterfaceInstance(){
        dabManager.setRadioFrameworkInterfaceInstance(mRadioFrameworkInterface);
    }

    /**
     * @brief Method to test GetEnsembleList.
     */
    @Test
    public void testGetEnsembleList() throws Exception {
        List<EnsembleInfo> ensembleList = new ArrayList<>();
        EnsembleInfo ensembleInfo = new EnsembleInfo();
        ensembleList.add(ensembleInfo);
        Whitebox.setInternalState(dabManager, "mDabEnsembleList", ensembleList);
        List<EnsembleInfo> result = dabManager.getEnsembleList();
        Assert.assertEquals(ensembleList.get(0).getId(),result.get(0).getId());
    }

    /**
     * @brief Method to test GetGenreList.
     */
    @Test
    public void testGetGenreList() throws Exception {

        List<PtyInfo> result = dabManager.getGenreList();
        List<PtyInfo> ptyInfoList = new ArrayList<>();
        Assert.assertEquals(ptyInfoList, result);
    }

    /**
     * @brief Method to test createGenreList.
     */
    @Test
    public void testCreateGenreList() throws Exception {
        mDabStationList = new ArrayList<>();
        mDabStationList.add(mProgramInfo);
        Mockito.when(mRadioTuner.getStationList(RadioConstants.Band.BAND_DAB,
                RadioCommon.SORT_MODE_SERVICENAME,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false)).thenReturn(mDabStationList);
        dabManager.createGenreList(mDabStationList);
    }

    /**
     * @brief Method to test createGenreList duplicate_genre.
     */
    @Test
    public void testCreateGenreList_duplicate_genre() throws Exception {
        mDabStationList = new ArrayList<>();
        mDabStationList.add(mProgramInfo);
        mDabStationList.add(mProgramInfo);
        Mockito.when(mRadioTuner.getStationList(RadioConstants.Band.BAND_DAB,
                RadioCommon.SORT_MODE_SERVICENAME,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false)).thenReturn(mDabStationList);
        mPtyInfo.setGenre(2);
        mPtyInfo.setCode(2);
        PowerMockito.whenNew(PtyInfo.class).withNoArguments().thenReturn(mPtyInfo);
        Mockito.when(mPtyInfo.getGenre()).thenReturn(2);
        dabManager.createGenreList(mDabStationList);
    }

    /**
     * @brief Method to test createEnsembleList.
     */
    @Test
    public void testCreateEnsembleList() throws Exception {
        mDabStationList = new ArrayList<>();
        mDabStationList.add(mProgramInfo);
        Mockito.when(mRadioTuner.getStationList(RadioConstants.Band.BAND_DAB,
                RadioCommon.SORT_MODE_SERVICENAME,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false)).thenReturn(mDabStationList);
        dabManager.createEnsembleList(mDabStationList);
    }

    /**
     * @brief Method to test testGetStationInfoList.
     */
    @Test
    public void testGetStationInfoList() throws Exception {
        List<StationInfo> mStationInfoList = new ArrayList<>();
        StationInfo stationInfo = new StationInfo();
        mStationInfoList.add(stationInfo);
        Field fieldContext = null;
        try {
            fieldContext = dabManager.getClass().getDeclaredField("mStationInfoList");
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        FieldSetter.setField(dabManager, fieldContext, mStationInfoList);

    List<StationInfo> result = dabManager.getStationInfoList();
        Assert.assertEquals(mStationInfoList, result);
    }

    /**
     * @brief Method to test skip station.
     */
    @Test
    public void test_skipStation_directionUp() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, new ArrayList<>());
        dabManager.skipStation(0,0,2);
    }

    /**
     * @brief Method to test skip station.
     */
    @Test
    public void test_skipStation_directionDown() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, new ArrayList<>());
        dabManager.skipStation(1,0,0);
    }

    /**
     * @brief Method to test skip station direction else case.
     */
    @Test
    public void test_skipStation_directionDown_else() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, new ArrayList<>());
        dabManager.skipStation(3,0,0);
    }

    /**
     * @brief Method to test skip station direction mDabStationList_null
     */
    @Test
    public void test_skipStation_directionDown_mDabStationList_null() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, (Object[]) null);
        dabManager.skipStation(3,0,0);
    }

    /**
     * @brief Method to test skip station direction positionToSkip_less_than_zero.
     */
    @Test
    public void test_skipStation_directionDown_positionToSkip_less_than_zero() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, new ArrayList<>());
        dabManager.skipStation(1,-2,1);
    }

    /**
     * @brief Method to test skip station direction mDabStationList_notEmpty.
     */
    @Test
    public void test_skipStation_directionDown_positionToSkip_mDabStationList_notEmpty() {
        mDabStationList = new ArrayList<>();
        mDabStationList.add(mProgramInfo);
        mDabStationList.add(mProgramInfo);
        List<StationInfo> dabStationList = new ArrayList<>();
        StationInfo mStationInfo = new StationInfo();
        mStationInfo.setId(stationIdInfo);
        dabStationList.add(mStationInfo);
        StationInfo mStationInfo2 = new StationInfo();
        mStationInfo2.setId(stationIdInfo);
        dabStationList.add(mStationInfo2);
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, dabStationList);
        dabManager.skipStation(1,0,-1);
    }

    /**
     * @brief Method to test skip station direction positionToSkip_greaterthan_list.
     */
    @Test
    public void test_skipStation_directionDown_positionToSkip_greaterthan_list() {
        mDabStationList = new ArrayList<>();
        mDabStationList.add(mProgramInfo);
        mDabStationList.add(mProgramInfo);
        List<StationInfo> dabStationList = new ArrayList<>();
        StationInfo mStationInfo = new StationInfo();
        mStationInfo.setId(stationIdInfo);
        dabStationList.add(mStationInfo);
        StationInfo mStationInfo2 = new StationInfo();
        mStationInfo2.setId(stationIdInfo);
        dabStationList.add(mStationInfo2);
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, dabStationList);
        dabManager.skipStation(1,1,-2);
    }

    /**
     * @brief Method to test skip station.
     */
    @Test
    public void test_skipStation_DirectionUpWithSkipSizeThree() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, new ArrayList<>());
        dabManager.skipStation(DIRECTION_UP, DEFAULT_START_POSITION, THREE_VALUE);
    }

    /**
     * @brief Method to test skip station.
     */
    @Test
    public void test_getDabStationInfoList() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, new ArrayList<>());
        dabManager.getDabStationInfoList();
    }

    @Test
    public void test_skipStationWithEmptyDabStation() {
        Whitebox.setInternalState(dabManager, FIELD_DAB_STATION_LIST, new ArrayList<>());
        dabManager.skipStation(DIRECTION_DOWN, DEFAULT_START_POSITION, ZERO_VALUE);
    }

    /**
     * @brief Method to test filtered station list by pty..
     */
    @Test
    public void test_setFilteredStationListByPty() {

        try {
            Field stepExprField = dabManager.getClass().getDeclaredField("mRadioTuner");
            FieldSetter.setField(dabManager, stepExprField, mRadioTuner);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        try {
            Field stepExprField = dabManager.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(dabManager, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        List<RadioManager.ProgramInfo> mBrowseSublist = new ArrayList<>();
        mBrowseSublist.add(mProgramInfo);

        Mockito.when(mRadioTuner.getStationListOnFilterByPty(
                RadioConstants.Band.BAND_DAB,RadioConstants.ONE_VALUE,RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING,0,true)).
                thenReturn(mBrowseSublist);
        dabManager.setFilteredStationListByPty(RadioConstants.Band.BAND_DAB,RadioConstants.ONE_VALUE,RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING,0);

    }

    /**
     * @brief Method to test filtered station list by pty and log the list mBrowseSublist.
     */
    @Test
    public void test_setFilteredStationListByPty_log_mBrowseSublist() throws NoSuchFieldException {
        mDabStationList.add(mProgramInfo);
        mDabStationList.add(mProgramInfo);
        Field stepExprField = dabManager.getClass().getDeclaredField("mBrowseSublist");
        FieldSetter.setField(dabManager, stepExprField, mDabStationList);

        Mockito.when( mRadioFrameworkInterface.sortStationList(
                mRadioTuner.getStationListOnFilterByPty(RadioConstants.Band.BAND_DAB,
                        RadioConstants.ONE_VALUE,
                        RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false),
                RadioConstants.Band.BAND_DAB, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING,
                mRadioFrameworkInterface.isCombine(RadioConstants.Band.BAND_DAB))).
                thenReturn(mDabStationList);

        dabManager.setFilteredStationListByPty(RadioConstants.Band.BAND_DAB,
                RadioConstants.ONE_VALUE, RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, 0);

    }

    @Test
    public void test_setFilteredStationListByEnsemble() {

        try {
            Field stepExprField = dabManager.getClass().getDeclaredField("mRadioTuner");
            FieldSetter.setField(dabManager, stepExprField, mRadioTuner);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        try {
            Field stepExprField = dabManager.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(dabManager, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

        List<RadioManager.ProgramInfo> mBrowseSublist = new ArrayList<>();
        mBrowseSublist.add(mProgramInfo);

        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();
        mBrowseSublist.add(mProgramInfo);

        Mockito.when(mRadioTuner.getStationListOnFilterByEnsemble(
                RadioConstants.Band.BAND_DAB,RadioConstants.ONE_VALUE,RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING,0,true)).
                thenReturn(programInfoList);
        Mockito.when(mRadioFrameworkInterface.sortSecondaryComponentAfterPrimaryService(programInfoList)).thenReturn(mBrowseSublist);
        dabManager.setFilteredStationListByEnsemble(RadioConstants.Band.BAND_DAB,RadioConstants.ONE_VALUE,RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING,0);

    }


    @Test
    public void test_getStationInfo() {


        Method method = null;
        try {
            method = DabManager.class.getDeclaredMethod("getStationInfo", int.class);
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        method.setAccessible(true);
        try {
            method.invoke(dabManager,0);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }


    @Test
    public void test_convertListForHmi() {
        List<RadioManager.ProgramInfo> mStationList = new ArrayList<>();
        mStationList.add(mProgramInfo);
        Mockito.when(mRadioObjectConverter.convertToStationInfo(mProgramInfo)).thenReturn(mStationInfo);


        Method method = null;
        try {
            method = DabManager.class.getDeclaredMethod("convertListForHmi",List.class);
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        method.setAccessible(true);
        try {
            method.invoke(dabManager,mStationList);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    @Test
    public void test_clearFilteredStationList() {
        dabManager.clearFilteredStationList(0);
    }

    /**
     * @brief Method to test setRadioFrameworkInterfaceInstance .
     */
    @Test
    public void test_setRadioTunerInstance(){
        dabManager.setRadioTunerInstance(mRadioTuner);
    }

    /**
     * @brief Method to test setRadioFrameworkInterfaceInstance .
     */
    @Test
    public void test_setSourceNotificationInstance(){
        dabManager.setSourceNotificationInstance(mSourceNotifications);
    }

}
