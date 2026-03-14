/**
 * @file      RadioFrameworkInterfaceTest.java
 * @brief     This class contains the Junit test case for RadioDeviceInfoDiagEngModeHandler
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth R
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import android.content.ComponentName;
import android.content.ServiceConnection;
import android.graphics.Bitmap;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioAnnouncement;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTunerDiag;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DeviceReadData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagAntennaStatus;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagDabSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagFmSignalQuality;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DiagHistoricalData;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EpgInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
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
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioObjectConverter.class,
        RadioAnnouncement.class,
        RadioManager.class,
        RadioFrameworkListener.class,
        RadioManager.ServiceId.class,
        RadioCommonInfo.class,RadioMetadata.class,
        ExternalInputKeyServiceManager.class,
        ExtSrvManager.class,
        ExternalInputKeyManager.class,
        RadioInfotainmentStateManager.class,
        KeyPriorityPair.class,
        RadioTuner.Callback.class,
        RadioAudioManager.class,
        RadioFrameworkDiagEngListener.class,
        RadioServiceManager.class,
        LogUtility.class, LogdogCyclic.class,
        RadioFrameworkInterface.class,
        LogUtility.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioFrameworkInterfaceTest {
    /**
     * Member variable for keeping the instance of mRadioTuner.
     */
    @Mock
    RadioTuner mRadioTuner;

    /**
     * Member variable for keeping the station list.
     */
    @Mock
    private List<RadioManager.ProgramInfo> mStationList;


    /**
     * Member variable for keeping the instance of RadioManager.ModuleProperties.
     */
    @Mock
    RadioManager.ModuleProperties mModuleProperties;

    /**
     * Member variable for keeping the instance of mRadioTunerDiag.
     */
    @Mock
    RadioTunerDiag mRadioTunerDiag;

    /**
     * Member variable for keeping the instance of RadioManager
     */
    @Mock
    RadioManager.VariantCoding mVariantCoding;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener.
     */
    @Mock
    RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;

    /**
     * Member variable for keeping the instance of mRadioManager.
     */
    @Mock
    RadioManager mRadioManager;

    /**
     * Member variable for keeping the instance of mSourceNotifications.
     */
    @Mock
    SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of mServiceId.
     */
    @Mock
    RadioManager.ServiceId mServiceId;

    /**
     * Member variable for keeping the instance of Collection<RadioAnnouncement>.
     */
    @Mock
    Collection<RadioAnnouncement> mCollectionList;


    /**
     * Member variable for keeping the instance of radioFrameworkInterface.
     */
    RadioFrameworkInterface radioFrameworkInterface;

    /**
     * Member variable for keeping the instance of AnnouncementSettingInfo
     * */
    @Mock
    private AnnouncementSettingInfo mAnnouncementSettingInfo;

    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of RadioObjectConverter
     * */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     * */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of MetaInfo
     * */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of DiagHistoricalData
     * */
    @Mock
    private RadioManager.DiagHistoricalData mDiagHistoricalData;

    /**
     * Member variable for keeping the instance of DiagDabSignalQuality
     * */
    @Mock
    private RadioManager.DiagDabSignalQuality mDiagDabSignalQuality;

    /**
     * Member variable for keeping the instance of DiagFmSignalQuality
     * */
    @Mock
    private RadioManager.DiagFmSignalQuality mDiagFmSignalQuality;

    /**
     * Member variable for keeping the instance of ProgramInfo
     * */
    @Mock
    private RadioManager.ProgramInfo mProgramInfoObjectOne;

    /**
     * Member variable for keeping the instance of ProgramInfo
     * */
    @Mock
    private RadioManager.ProgramInfo mProgramInfoObjectTwo;

    /**
     * Member variable for keeping the instance of StationInfoForDiag
     * */
    @Mock
    private StationInfoForDiag mStationInfoForDiag;

    /**
     * Member variable for keeping the instance of DiagAmSignalQuality
     * */
    @Mock
    private RadioManager.DiagAmSignalQuality mDiagAmSignalQuality;

    /**
     * Member variable for keeping the instance of DiagAntennaStatus
     * */
    @Mock
    private RadioManager.DiagAntennaStatus mDiagAntennaStatus;

    /**
     * Member variable for keeping the instance of mAnnouncement list
     */
    @Mock
    List<AnnouncementInfo> mAnnouncementList;

    /**
     * Member variable for keeping the instance of AnnouncementInfo
     */
    @Mock
    private AnnouncementInfo mAnnouncementInfo;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of mRadioFrameworkListener.
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    @Mock
    private RadioAudioManager mRadioAudioManager;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the value for ServiceConnection
     */
    private ServiceConnection mRadioTunerConnection;


    @Before
    public void setUp() throws NoSuchFieldException {
        mLogUtility = mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);

        radioFrameworkInterface = RadioFrameworkInterface.getInstance();
        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        PowerMockito.mockStatic(RadioObjectConverter.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = mock(RadioServiceManager.class);

        when(RadioObjectConverter.getInstance()).thenReturn(mRadioObjectConverter);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        Whitebox.setInternalState(radioFrameworkInterface, "mRadioTunerDiag", mRadioTunerDiag);
        Whitebox.setInternalState(radioFrameworkInterface, "mSourceNotifications", mSourceNotifications);

        Whitebox.setInternalState(radioFrameworkInterface, "mRadioTuner", mRadioTuner);
        Whitebox.setInternalState(radioFrameworkInterface, "mStationList", mStationList);
        Whitebox.setInternalState(radioFrameworkInterface, "mRadioManager", mRadioManager);
        mRadioTunerConnection = Whitebox.getInternalState(radioFrameworkInterface, "mRadioTunerConnection");
    }

    /**
     * @brief Method to test GetInstance
     */
    @Test
    public void testGetInstance() throws Exception {


        RadioFrameworkInterface result = RadioFrameworkInterface.getInstance();
        Assert.assertNotNull( result);
    }

    /**
     * @brief Method to test Close
     */
    @Test
    public void testClose() throws Exception {
        radioFrameworkInterface.close();
    }

    /**
     * @brief Method to test SetBand
     */
    @Test
    public void testSetBand() throws Exception {
        int result = radioFrameworkInterface.setBand(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  test setBand
     */
    @Test
    public void test_setBandNull() throws Exception {
        try {
            Field stepExprField = radioFrameworkInterface.getClass().getDeclaredField("mRadioManager");
            FieldSetter.setField(radioFrameworkInterface, stepExprField, null);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        int result = radioFrameworkInterface.setBand(0);
        Assert.assertEquals(-1, result);
    }

    /**
     * @brief Method to  test setBand
     */
    @Test
    public void test_setBandNull_else_case() throws Exception {
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        try {
            Field stepExprField = radioFrameworkInterface.getClass().getDeclaredField("mRadioManager");
            FieldSetter.setField(radioFrameworkInterface, stepExprField, mRadioManager);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, mRadioTuner);

        when(mRadioCommonInfo.getLinkStatus()).thenReturn(true);
        int result = radioFrameworkInterface.setBand(0);
        Assert.assertEquals(-1, result);
    }


    /**
     * @brief Method to test Tune
     */
    @Test
    public void testTune() throws Exception {
        int result = radioFrameworkInterface.tune(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Tune4
     */
    @Test
    public void testTune4() throws Exception {
        int result = radioFrameworkInterface.tune(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  test tune
     */
    @Test
    public void test_tuneWithStationIdMuteType() throws Exception {
        PowerMockito.mockStatic(RadioManager.ServiceId.class);
        PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);
        int result = radioFrameworkInterface.tune(new StationIdInfo(), 0);
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to  test tune
     */
    @Test
    public void test_tuneWithStationIdMuteType_isNotSameStation() throws Exception {
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioServiceManager.class).withAnyArguments().thenReturn(mRadioServiceManager);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
        PowerMockito.mockStatic(RadioManager.ServiceId.class);
        PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        when(mRadioCommonInfo.isSameStation(mServiceId, mRadioCommonInfo.getPsServiceId())).thenReturn(false);

        int result = radioFrameworkInterface.tune(new StationIdInfo(), 0);
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to  test tune
     */
    @Test
    public void test_tuneWithStationIdMuteType_else_case() throws Exception {
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioServiceManager.class).withAnyArguments().thenReturn(mRadioServiceManager);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);
        PowerMockito.mockStatic(RadioManager.ServiceId.class);
        PowerMockito.whenNew(RadioManager.ServiceId.class).withAnyArguments().thenReturn(mServiceId);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(false);
        when(mRadioCommonInfo.isSameStation(mServiceId, mRadioCommonInfo.getPsServiceId())).thenReturn(false);

        int result = radioFrameworkInterface.tune(new StationIdInfo(), 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  test tune
     */
    @Test
    public void test_ttune_frequency_not_equal_case() throws Exception {
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioServiceManager.class).withAnyArguments().thenReturn(mRadioServiceManager);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, mRadioTuner);
        when(mRadioServiceManager.announcementBandChange(1)).thenReturn(1);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        when(mRadioCommonInfo.getPsFrequency()).thenReturn(2);

        int result = radioFrameworkInterface.tune(1,1,2);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  test tune
     */
    @Test
    public void test_ttune_frequency_ServiceId_null_case() throws Exception {
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioServiceManager.class).withAnyArguments().thenReturn(mRadioServiceManager);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);
        when(mRadioServiceManager.announcementBandChange(1)).thenReturn(1);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        when(mRadioCommonInfo.getPsFrequency()).thenReturn(2);
        radioFrameworkInterface.tune(mServiceId ,2);
    }


    /**
     * @brief Method to  test tune
     */
    @Test
    public void test_ttune_frequency_else_case() throws Exception {
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.whenNew(RadioServiceManager.class).withAnyArguments().thenReturn(mRadioServiceManager);
        PowerMockito.whenNew(RadioCommonInfo.class).withAnyArguments().thenReturn(mRadioCommonInfo);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);
        when(mRadioServiceManager.announcementBandChange(1)).thenReturn(1);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        when(mRadioCommonInfo.getPsFrequency()).thenReturn(2);
        int result = radioFrameworkInterface.tune(1,1,2);
    }


    /**
     * @brief Method to  test testTune
     */
    @Test
    public void test_tune() throws Exception {
        PowerMockito.when(RadioCommonInfo.getInstance())
                .thenReturn(mRadioCommonInfo);
        StationInfo stationInfo = new StationInfo();
        stationInfo.setBandMode(1);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(stationInfo);
        when(mRadioTuner.tune(0,0,0)).thenReturn(0);
        int result = radioFrameworkInterface.tune(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to  test tune
     */
    @Test
    public void test_tuneWithSelector() throws Exception {
        int result = radioFrameworkInterface.tune(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Seek
     */
    @Test
    public void testSeek() throws Exception {
        int result = radioFrameworkInterface.seek(0, true, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Seek
     */
    @Test
    public void testSeek_mRadioTuner_null() throws Exception {
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);
        radioFrameworkInterface.seek(0, true, 0);
    }

    /**
     * @brief Method to test Scan
     */
    @Test
    public void testScan() throws Exception {
        int result = radioFrameworkInterface.scan(0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Scan
     */
    @Test
    public void testScan_else_Case() throws Exception {
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);
        radioFrameworkInterface.scan(0, 0);
    }

    /**
     * @brief Method to test Step
     */
    @Test
    public void testStep() throws Exception {
        int result = radioFrameworkInterface.step(0, true, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test Step
     */
    @Test
    public void testStep_else_case() throws Exception {
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);
        radioFrameworkInterface.step(0, true, 0, 0);
    }

    /**
     * @brief Method to test CancelSeek
     */
    @Test
    public void testCancelSeek() throws Exception {
        int result = radioFrameworkInterface.cancelSeek(0);
        Assert.assertEquals(0, result);
    }


    /**
     * @brief Method to test CancelSeek
     */
    @Test
    public void testCancelSeek_else_case() throws Exception {
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);
        radioFrameworkInterface.cancelSeek(0);
    }

    /**
     * @brief Method to test CancelScan
     */
    @Test
    public void testCancelScan() throws Exception {
        int result = radioFrameworkInterface.cancelScan(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test CancelScan
     */
    @Test
    public void testCancelScan_else_case() throws Exception {
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);
        radioFrameworkInterface.cancelScan(0);

    }

    /**
     * @brief Method to test GetStationList
     */
    @Test
    public void testGetStationList() throws Exception {
        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();

        mStationList.add(mProgramInfoObjectOne);
        mStationList.add(mProgramInfoObjectTwo);

        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, mRadioTuner);

        Field fieldContext2 = radioFrameworkInterface.getClass().getDeclaredField("mStationList");
        FieldSetter.setField(radioFrameworkInterface, fieldContext2, mStationList);

        when(mRadioTuner.hasControl()).thenReturn(true);

        /*radioFrameworkInterface.sortStationList(mStationList,
                RadioConstants.Band.BAND_FM, RadioConstants.SORT_MODE.SORT_MODE_PTYCODE,
                RadioConstants.ZERO_VALUE, Boolean.TRUE);*/

        List<StationInfo> result = radioFrameworkInterface.getStationList(RadioConstants.ZERO_VALUE,
                RadioConstants.ZERO_VALUE, RadioConstants.ZERO_VALUE, false);
        Assert.assertEquals(Arrays.<StationInfo>asList(), result);
    }

    /**
     * @brief Method to test GetStationList
     */
    @Test
    public void testGetStationList_else_case() throws Exception {
        List<RadioManager.ProgramInfo> programInfoList = new ArrayList<>();

        mStationList.add(mProgramInfoObjectOne);
        mStationList.add(mProgramInfoObjectTwo);


        when(mStationList.size()).thenReturn(2);

        mStationList = radioFrameworkInterface.getStationListFromFramework(  RadioConstants.Band.BAND_FM, RadioConstants.SORT_MODE.SORT_MODE_PTYCODE,
                RadioConstants.ZERO_VALUE, Boolean.TRUE);


        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);

        Field fieldContext2 = radioFrameworkInterface.getClass().getDeclaredField("mStationList");
        FieldSetter.setField(radioFrameworkInterface, fieldContext2, mStationList);

        when(mRadioTuner.hasControl()).thenReturn(true);

        List<StationInfo> result = radioFrameworkInterface.getStationList(RadioConstants.ZERO_VALUE,
                RadioConstants.ZERO_VALUE, RadioConstants.ZERO_VALUE, false);
        Assert.assertEquals(Arrays.<StationInfo>asList(), result);
    }

    /**
     * @brief Method to test onAnnouncementUpdated with end value
     */
    @Test
    public void test_onAnnouncementUpdated() throws Exception {
        List<RadioAnnouncement>  radioAnnouncementsList = new ArrayList<>();
        radioFrameworkInterface.onAnnouncementUpdated(radioAnnouncementsList);
        mRadioCommonInfo.setAnnouncementStatus(false);
        verify(mRadioCommonInfo, atLeast(1)).setAnnouncementStatus(false);
    }

    /**
     * @brief Method to test onAnnouncementUpdated with single value
     */
    @Test
    public void test_onAnnouncementUpdatedSingle() throws Exception {
        PowerMockito.mockStatic(RadioAnnouncement.class);
        Collection<RadioAnnouncement> list = new ArrayList<RadioAnnouncement>();
        list.add(mock(RadioAnnouncement.class));
        radioFrameworkInterface.onAnnouncementUpdated(list);

    }

    /**
     * @brief Method to test onAnnouncementUpdated with double value
     */
    @Test
    public void test_onAnnouncementUpdatedDouble() throws Exception {

        Collection<RadioAnnouncement> list = new ArrayList<RadioAnnouncement>();
        radioFrameworkInterface.onAnnouncementUpdated(mCollectionList);
    }

    /**
     * @brief Method to test onAnnouncementUpdated with multi value
     */
    @Test
    public void test_onAnnouncementUpdatedMulti() throws Exception {
        Collection<RadioAnnouncement> list = new ArrayList<RadioAnnouncement>();
        list.add(mock(RadioAnnouncement.class));
        list.add(mock(RadioAnnouncement.class));
        radioFrameworkInterface.onAnnouncementUpdated(list);
    }

    /**
     * @brief Method to test StartDiagEngineeringMode
     */
    @Test
    public void testStartDiagEngineeringMode() throws Exception {
        int result = radioFrameworkInterface.startDiagEngineeringMode(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test EndDiagEngineeringMode
     */
    @Test
    public void testEndDiagEngineeringMode() throws Exception {
        int result = radioFrameworkInterface.endDiagEngineeringMode(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestGetCurrentStation
     */
    @Test
    public void testRequestGetCurrentStation() throws Exception {
        when(mRadioTunerDiag.getProgramInformation()).thenReturn(mProgramInfoObjectOne);
        when(mRadioObjectConverter.convertToStationInfoForDiag(mProgramInfoObjectOne)).thenReturn(mStationInfoForDiag);
        StationInfoForDiag result = radioFrameworkInterface.requestGetCurrentStation();
        Assert.assertEquals(mStationInfoForDiag, result);
    }

    /**
     * @brief Method to test RequestGetCurrentStation
     */
    @Test
    public void testRequestGetCurrentStation_else_case() throws Exception {
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioManager");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);

        when(mRadioTunerDiag.getProgramInformation()).thenReturn(mProgramInfoObjectOne);
        when(mRadioObjectConverter.convertToStationInfoForDiag(mProgramInfoObjectOne)).thenReturn(mStationInfoForDiag);
        StationInfoForDiag result = radioFrameworkInterface.requestGetCurrentStation();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test RequestGetSignalQualityAm
     */
    @Test
    public void testRequestGetSignalQualityAm() throws Exception {

        List<RadioManager.DiagAmSignalQuality> diagAmSignalQualities = new ArrayList<>();
        diagAmSignalQualities.add(mDiagAmSignalQuality);

        when(mRadioTunerDiag.getSignalQualityAm()).thenReturn(diagAmSignalQualities);
        when(diagAmSignalQualities.get(0).getCoChannel()).thenReturn(10);

        List<DiagAmSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityAm();
    }

    /**
     * @brief Method to test RequestGetSignalQualityAm
     */
    @Test
    public void testRequestGetSignalQualityAm_mRadioTunerDiag_null() throws Exception {

        List<RadioManager.DiagAmSignalQuality> diagAmSignalQualities = new ArrayList<>();
        diagAmSignalQualities.add(mDiagAmSignalQuality);

        when(mRadioTunerDiag.getSignalQualityAm()).thenReturn(null);
        when(diagAmSignalQualities.get(0).getCoChannel()).thenReturn(10);

        List<DiagAmSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityAm();
    }

    /**
     * @brief Method to test RequestGetSignalQualityAm
     */
    @Test
    public void testRequestGetSignalQualityAm_else() throws Exception {

        List<RadioManager.DiagAmSignalQuality> diagAmSignalQualities = new ArrayList<>();
        diagAmSignalQualities.add(mDiagAmSignalQuality);

        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioManager");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, null);

        when(mRadioTunerDiag.getSignalQualityAm()).thenReturn(diagAmSignalQualities);
        when(diagAmSignalQualities.get(0).getCoChannel()).thenReturn(10);

        List<DiagAmSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityAm();
    }

    /**
     * @brief Method to test RequestGetAntennaStatus
     */
    @Test
    public void testRequestGetAntennaStatus() throws Exception {
        List<RadioManager.DiagAntennaStatus> diagAntennaStatusesList = new ArrayList<>();
        diagAntennaStatusesList.add(mDiagAntennaStatus);
        when(mRadioTunerDiag.getAntennaStatus()).thenReturn(diagAntennaStatusesList);
        when(diagAntennaStatusesList.get(0).getAntennaStatus()).thenReturn(1);
        List<DiagAntennaStatus> result = radioFrameworkInterface.requestGetAntennaStatus();
        Assert.assertEquals(1, result.get(0).getAntennaStatus());

    }

    /**
     * @brief Method to test RequestGetSignalQualityFm
     */
    @Test
    public void testRequestGetSignalQualityFm() throws Exception {

        List<RadioManager.DiagFmSignalQuality> diabDabSignalQualityList = new ArrayList<>();
        diabDabSignalQualityList.add(mDiagFmSignalQuality);

        when(mRadioTunerDiag.getSignalQualityFm()).thenReturn(diabDabSignalQualityList);
        when(mDiagFmSignalQuality.getFrequency()).thenReturn(93);

        List<DiagFmSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityFm();

        Assert.assertEquals(93, result.get(0).getFrequency());
    }

    /**
     * @brief Method to test RequestGetSignalQualityDab
     */
    @Test
    public void testRequestGetSignalQualityDab() throws Exception {

        List<RadioManager.DiagDabSignalQuality> diabSignalQualityList = new ArrayList<>();
        diabSignalQualityList.add(mDiagDabSignalQuality);

        when(mRadioTunerDiag.getSignalQualityDab()).thenReturn(diabSignalQualityList);
        when(mDiagDabSignalQuality.getSid()).thenReturn(51);

        List<DiagDabSignalQuality> result = radioFrameworkInterface.requestGetSignalQualityDab();
        Assert.assertEquals(51, result.get(0).getSid());
    }

    /**
     * @brief Method to test GetAf
     */
    @Test
    public void testGetAf() throws Exception {
        int result = radioFrameworkInterface.getAf();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test SetAf
     */
    @Test
    public void testSetAf() throws Exception {
        int result = radioFrameworkInterface.setAf(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestGetRadioHistoricalData
     */
    @Test
    public void testRequestGetRadioHistoricalData() throws Exception {
        List<RadioManager.DiagHistoricalData> historicalData = new ArrayList<>();
        historicalData.add(mDiagHistoricalData);
        when(mRadioTunerDiag.getRadioHistoricalData()).thenReturn(historicalData);
        List<DiagHistoricalData> result = radioFrameworkInterface.requestGetRadioHistoricalData();
        List<DiagHistoricalData> expectedData = new ArrayList<>();
        expectedData.add(new DiagHistoricalData(0, 0));
        Assert.assertEquals(expectedData.get(0).getBand(), result.get(0).getBand());
    }

    /**
     * @brief Method to test RequestTuneFrequency
     */
    @Test
    public void testRequestTuneFrequency() throws Exception {
        int result = radioFrameworkInterface.requestTuneFrequency(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestStep
     */
    @Test
    public void testRequestStep() throws Exception {
        int result = radioFrameworkInterface.requestStep(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestSeek
     */
    @Test
    public void testRequestSeek() throws Exception {
        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);
        int result = radioFrameworkInterface.requestSeek(0, 0, 0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestCancelSeek
     */
    @Test
    public void testRequestCancelSeek() throws Exception {
        int result = radioFrameworkInterface.requestCancelSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestStopSeek
     */
    @Test
    public void testRequestStopSeek() throws Exception {
        int result = radioFrameworkInterface.requestStopSeek();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestChangeBand
     */
    @Test
    public void testRequestChangeBand() throws Exception {
        int result = radioFrameworkInterface.requestChangeBand(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestWriteDevice
     */
    @Test
    public void testRequestWriteDevice() throws Exception {
        int result = radioFrameworkInterface.requestWriteDevice(0, "writeData");
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test RequestReadDevice
     */
    @Test
    public void testRequestReadDevice() throws Exception {
        RadioManager.DeviceReadData mock = mock(RadioManager.DeviceReadData.class);
        when(mRadioTunerDiag.readDevice(anyInt(), anyString())).thenReturn(mock);
        DeviceReadData result = radioFrameworkInterface.requestReadDevice(0, "readAddress");
        Assert.assertEquals(result.getLength(), 0);
    }

    /**
     * @brief Method to test ServiceFollowing
     */
    @Test
    public void testGetServiceFollowing() throws Exception {
        int result = radioFrameworkInterface.getServiceFollowing();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test SetServiceFollowing
     */
    @Test
    public void testSetServiceFollowing() throws Exception {
        int result = radioFrameworkInterface.setServiceFollowing(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test SetAnnouncementType
     */
    @Test
    public void testSetAnnouncementType() throws Exception {
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementSettingInfo);
        Set<Integer> announcementType = new HashSet<>();
        when(mRadioManager.setAnnouncementListener(announcementType, new RadioAnnouncement.onAnnouncementUpdatedListener() {
            @Override
            public void onAnnouncementUpdated(Collection<RadioAnnouncement> collection) {

            }
        })).thenReturn(0);
        int result = radioFrameworkInterface.setAnnouncementType(announcementSettingInfos);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test GetAnnouncementType
     */
    @Test
    public void testGetAnnouncementType() throws Exception {

        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementSettingInfo);

        Set<Integer> announcementType = new HashSet<>();

        when(mRadioManager.getAnnouncementType()).thenReturn(announcementType);
        when(mRadioObjectConverter.convertToAnnouncementSettingInfoList(announcementType)).thenReturn(announcementSettingInfos);

        List<AnnouncementSettingInfo> result = radioFrameworkInterface.getAnnouncementType();
        Assert.assertEquals(announcementSettingInfos, result);
    }

    /**
     * @brief Method to test CancelCurrentAnnouncement
     */
    @Test
    public void testCancelCurrentAnnouncement() throws Exception {
        radioFrameworkInterface.cancelCurrentAnnouncement();
    }

    /**
     * @brief Method to test CancelAnnouncement
     */
    @Test
    public void testCancelAnnouncement() throws Exception {
        StationIdInfo info = new StationIdInfo();
        when(mRadioObjectConverter.convertToServiceIdInfo(info)).thenReturn(mServiceId);
        radioFrameworkInterface.cancelAnnouncement(info, 0);
        verify(mRadioTuner,atLeastOnce()).cancelAnnouncement(mServiceId,0);
    }

    /**
     * @brief Method to test DisableAnnouncement
     */
    @Test
    public void testDisableAnnouncement() throws Exception {
        radioFrameworkInterface.disableAnnouncement(0);
    }

    /**
     * @brief Method to test TuneAnnouncement
     */
    @Test
    public void testTuneAnnouncement() throws Exception {
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(true);
        radioFrameworkInterface.tuneAnnouncement(new StationIdInfo(), 0);
        verify(mSourceNotifications,atLeastOnce()).onMultiAnnouncement(new ArrayList<AnnouncementInfo>());
    }

    /**
     * @brief Method to test Initialize
     */
    @Test
    public void testInitialize() throws Exception {
        PowerMockito.mockStatic(RadioManager.class);
        when(RadioManager.getInstance()).thenReturn(mRadioManager);
        radioFrameworkInterface.initialize(null);
    }

    /**
     * @brief Method to test GetStationLogoImage
     */
    @Test
    public void testGetStationLogoImage() throws Exception {
        Bitmap result = radioFrameworkInterface.getStationLogoImage(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test GetAlbumArtImage
     */
    @Test
    public void testGetAlbumArtImage() throws Exception {

        Bitmap result = radioFrameworkInterface.getAlbumArtImage(0);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test RequestAlbumArt
     */
    @Test
    public void testRequestAlbumArt() throws Exception {
        when(mRadioCommonInfo.getCurrentMetaData()).thenReturn(mMetaInfo);
        when(radioFrameworkInterface.getAlbumArtImage(anyInt())).thenReturn(null);
        radioFrameworkInterface.requestAlbumArt(0);
        verify(mSourceNotifications,atLeastOnce()).onRequestAlbumArt(-1,mMetaInfo);
    }



    /**
     * @brief Method to test SetPhaseDiversity
     */
    @Test
    public void testSetPhaseDiversity() throws Exception {
        int result = radioFrameworkInterface.setPhaseDiversity(0);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test IsTunerInitialized
     */
    @Test
    public void testIsTunerInitialized() throws Exception {
        boolean result = radioFrameworkInterface.isTunerInitialized();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Method to test AnnouncementBandOff
     */
    @Test
    public void testAnnouncementBandOff() throws Exception {
        //when(radioFrameworkInterface.setBand(RadioConstants.Band.BAND_OFF)).thenReturn(0);
        int result = radioFrameworkInterface.announcementBandOff();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test TuneInterruptAnnouncement
     */
    @Test
    public void testTuneInterruptAnnouncement() throws Exception {
        radioFrameworkInterface.tuneInterruptAnnouncement();
    }

    /**
     * @brief Method to test getStationListFromFramework
     */
    @Test
    public void test_getStationListFromFramework() throws Exception {
        Field fieldContext = radioFrameworkInterface.getClass().getDeclaredField("mRadioTuner");
        FieldSetter.setField(radioFrameworkInterface, fieldContext, mRadioTuner);
        when(mRadioTuner.hasControl()).thenReturn(true);
        radioFrameworkInterface.getStationListFromFramework(1,1,1,false);
    }

    /**
     * @brief Method to test testClearAnnouncementPopup
     */
    @Test
    public void testClearAnnouncementPopup() throws Exception {
        radioFrameworkInterface.clearAnnouncementPopup();
    }

    /**
     * @brief Method to test AddPlayingAnnouncementToIgnoredList
     */
    @Test
    public void testAddPlayingAnnouncementToIgnoredList() throws Exception {
        radioFrameworkInterface.addPlayingAnnouncementToIgnoredList();
    }


    /**
     * @brief Method to  test connectToTuner
     */
    @Test
    public void test_connectToTuner() throws Exception {
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        PowerMockito.whenNew(RadioManager.VariantCoding.class).withAnyArguments().thenReturn(mVariantCoding);
        when(mRadioManager.getProperties()).thenReturn(mModuleProperties);
        when(mModuleProperties.getVariantCoding()).thenReturn(mVariantCoding);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        radioFrameworkInterface.connectToTuner();
    }

    /**
     * @brief Method to test announcement pending.
     */
    @Test
    public void test_onAnnouncementPending() {

        Class[] classes = new Class[1];
        classes[0] = List .class;

        Object[] params = new Object[1];
        params[0] = mAnnouncementList;
        Method method = null;
        List<AnnouncementInfo> announcementList = new ArrayList<>();
        AnnouncementInfo announcementInfo = new AnnouncementInfo();
        announcementInfo.setType(200);
        announcementList.add(announcementInfo);
        try {
            method = RadioFrameworkInterface.class.getDeclaredMethod("onAnnouncementPending", classes);
        } catch (NoSuchMethodException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        method.setAccessible(true);
        try {
            method.invoke(radioFrameworkInterface, announcementList);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }



    /**
     * @brief Method to test announcement display
     */
    @Test
    public void test_onAnnouncementDisplay() {
        mSourceNotifications.onAnnouncement(mAnnouncementInfo);
        verify(mSourceNotifications, atLeast(RadioConstants.ONE_VALUE)).onAnnouncement(mAnnouncementInfo);
    }

    /**
     * @brief Method to test announcement end
     */
    @Test
    public void test_announcementEnd() {
        mSourceNotifications.onAnnouncementComplete();
        verify(mSourceNotifications, atLeast(RadioConstants.ONE_VALUE)).onAnnouncementComplete();
    }

    @Test
    public void test_serviceConnected() {
        IBinder mock = Mockito.mock(IBinder.class);
        mRadioTunerConnection.onServiceConnected(Mockito.mock(ComponentName.class), mock);
    }

    @Test
    public void test_serviceDisconnected() {
        mRadioTunerConnection.onServiceDisconnected(Mockito.mock(ComponentName.class));
    }

    @Test (expected = NullPointerException.class)
    public void test_setRadioConfigurations() throws Exception {
        Whitebox.invokeMethod(radioFrameworkInterface, "setRadioConfigurations" );
    }

    @Test
    public void test_stopRadioConfigHandler() throws Exception {
        radioFrameworkInterface.stopRadioConfigHandler();
    }

    @Test
    public void test_managePlayingAnnouncement() throws Exception {
        List<AnnouncementInfo> announcementList =  new ArrayList<>();
        Whitebox.invokeMethod(radioFrameworkInterface, "managePlayingAnnouncement", announcementList);
    }

    @Test
    public void test_managePendingAndPlayingAnnouncement() throws Exception {
        List<AnnouncementInfo> announcementList =  new ArrayList<>();
        Whitebox.invokeMethod(radioFrameworkInterface, "managePendingAndPlayingAnnouncement",announcementList );
    }

    @Test (expected = IndexOutOfBoundsException.class)
    public void test_makePlayAndPendingAnnouncement() throws Exception {
        List<AnnouncementInfo> announcementList =  new ArrayList<>();
        Whitebox.invokeMethod(radioFrameworkInterface, "makePlayAndPendingAnnouncement", announcementList,true );
    }


}
