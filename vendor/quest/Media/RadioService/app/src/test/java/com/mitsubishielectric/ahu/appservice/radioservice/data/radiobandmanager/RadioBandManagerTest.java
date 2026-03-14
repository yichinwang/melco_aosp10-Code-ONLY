/**
 * @file      FmManagerTest.java
 * @brief     This class contains the Junit test case for RadioBandManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Neethu O M
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager;

import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.AnnouncementType.TYPE_DAB_ALARM;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Band.BAND_FM;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Direction.DIRECTION_UP;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA;
import static com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Handler;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.IpcRadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioCommon;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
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
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Junit Test class for RadioBandManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class,
        RadioFrameworkInterface.class,
        RadioServiceManager.class,
        RadioCommonInfo.class,
        RadioAudioManager.class,
        IpcRadioServiceManager.class,
        RadioFrameworkListener.class,
        RadioFrameworkDiagEngListener.class,
        RadioBandManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class RadioBandManagerTest {

    /**
     * Constant value indiacatinf string START_TIMER
     */
    public static final String METHOD_START_TIMER = "startTimer";
    /**
     * Member variable for integer value
     */
    private static final int CONSTANT_BAND = 0;

    /**
     * Member variable for integer value
     */
    private static final int CONSTANT_INDEX = 2;

    /**
     * Constant to denote number value THREE
     */
    private static final int CONSTANT_THREE = 3;

    /**
     * Constant to denote field name value FAST_SEEK_PROGRESS
     */
    public static final String FAST_SEEK_PROGRESS_FIELD_NAME = "mFastSeekProgress";

    /**
     * Constant to denote fstring value REGION
     */
    public static final String REGION_STRING = "mRegion";

    /**
     * Constant to denote field name value AST_SEEK_TIMER
     */
    public static final String FAST_SEEK_TIMER_FIELD = "band";

    /**
     * Constant to denote string value SEEK_DIRECTION_DOWN
     */
    public static final String CONST_SEEK_DIRECTION_DOWN = "mSeekDirection";


    /**
     * Member variable for keeping the instance of mUpdateStationList.
     */
    private Method mUpdateStationList;

    private Method msplitListAndNotify;

    /**
     * Member variable for keeping the instance of mStartTimer.
     */
    private Method mStartTimer;

    /**
     * Member variable for keeping the instance of mKillTimer.
     */
    private Method mKillTimer;

    /**
     * Member variable for keeping the instance of mUpdateFmFastSeekFrequency.
     */
    private Method mUpdateFmFastSeekFrequency;

    /**
     * Member variable for keeping the instance of mUpdateFastSeekStationInfo.
     */
    private Method mUpdateFastSeekStationInfo;

    /**
     * Member variable for keeping the instance of mUpdateTunedStationInfo.
     */
    private Method mUpdateTunedStationInfo;

    /**
     * Member variable for keeping the instance of mUpdateStationList.
     */
    private Method mupdateFmFastSeekFrequency;

    /**
     * Member variable for keeping the instance of mUpdateStationList.
     */
    private Field mSeekDirection;

    /**
     * Member variable for keeping the instance of mFrequencyTraversalTimes.
     */
    private Field mFrequencyTraversalTimes;

    /**
     * Member variable for keeping the instance of mFastSeekFrequency.
     */
    private Field mFastSeekFrequency;

    /**
     * Member variable for keeping the instance of mTunedFrequency.
     */
    private Field mTunedFrequency;

    /**
     * Member variable for keeping the instance of mUpdateAmFastSeekFrequency.
     */
    private Method mUpdateAmFastSeekFrequency;

    /**
     * Constant to denote field name value FAST_SEEK_FREQUENCY
     */
    public static final String FIELD_FAST_SEEK_FREQUENCY = "mFastSeekFrequency";

    /**
     * Constant to denote field name value DIRECT_TUNE
     */
    public static final String FIELD_DIRECT_TUNE = "mIsDirectTune";

    /**
     * Constant value to denote method name UPDATE_FM_FAST_SEEK_FREQUENCY
     */
    public static final String METHOD_UPDATE_FM_FAST_SEEK_FREQUENCY = "updateFmFastSeekFrequency";

    /**
     * Constant value to denote method name value UPDATE_FAST_SEEK_STATION_INFO
     */
    public static final String METHOD_UPDATE_FAST_SEEK_STATION_INFO = "updateFastSeekStationInfo";

    /**
     * Constant value to denote method name UPDATE_AM_FAST_SEEK_FREQUENCY
     */
    public static final String METHOD_UPDATE_AM_FAST_SEEK_FREQUENCY = "updateAmFastSeekFrequency";

    /**
     * Constant value to denote field name STATION_INFO_LIST
     */
    public static final String FIELD_STATION_INFO_LIST = "mStationInfoList";

    /**
     * Constant value to denote field name STATION_INFO_LIST
     */
    public static final String CONST_STATION = "station";

    /**
     * Constant value to denote field name.
     */
    public static final String FIELD_FAST_SEEK_PROGRESS = "mFastSeekProgress";

    /**
     * Constant for keeping the 94300 value
     */
    public static final int FREQUENCY = 94300;

    /**
     * Member variable for keeping the instance of RadioBandManager
     */
    private RadioBandManager mRadioBandManger;

    /**
     * Member variable for keeping the instance of SourceNotifications
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the station details.
     */
    @Mock
    private List<StationInfo> mStationInfoList;

    /**
     * Member variable for keeping the dab station list.
     */
    @Mock
    private List<RadioManager.ProgramInfo> mDabStationList;

    /**
     * Member variable for keeping the instance of Handler
     */
    @Mock
    Handler radioHandler;


    /**
     * Member variable for keeping the instance of announcement Handler
     */
    @Mock
    Handler mRadioAnnouncementHandler;

    /**
     * Member variable for keeping the instance of StationInfo
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterface
     */
    @Mock
    private RadioFrameworkInterface sRadioFrameWorkInstance;

    /**
     * Member variable for keeping the instance of MetaInfo
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of PresetList
     */
    @Mock
    private PresetList mPresetList;

    /**
     * Member variable for keeping the instance of RadioFrameworkInterfaceStub
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameWorkInterface;

    /**
     * Member variable for keeping the instance of RadioCommonInfo
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of StationIdInfo
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instances of image info Handler.
     */
    @Mock
    private  Handler mRadioImageInfoHandler;

    /**
     * Member variable for keeping the instances of iLogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instances of RadioAudioManager.
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;
    /**
     * Member variable for keeping the instances of IpcRadioServiceManager.
     */
    @Mock
    private IpcRadioServiceManager mipcRadioServiceManager;

    /**
     * Member variable for keeping AmSettingInfo.
     */
    @Mock
    private AmSettingInfo mAmSettingInfo;

    /**
     * Member variable for keeping the insytance of TimerTask.
     */
    @Mock
    private TimerTask mTimerTask;

    /**
     * Member variable for keeping the instance of mRadioFrameworkListener.
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of RadioServiceManager class.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener.
     */
    @Mock
    private RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;

    /**
     * Member variable for keeping the instance of FmSettingInfo.
     */
    @Mock
    private FmSettingInfo mFmSettingInfo;

    /**
     * Member variable for keeping the instance of Timer.
     */
    @Mock
    private Timer mTimer;

    /**
     * Member variable for keeping the instance of Timer.
     */
    private AnnouncementSettingInfo mAnnouncementSettingInfo;

    /**
     * Member variable for keeping the instance of Timer.
     */
    @Mock
    private DabSettingInfo mDabSettingInfo;

    /**
     * Member variable for keeping the instance of fast seek progress method
     */
    private Field mFastSeekProgress;


    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setUp()  throws NoSuchFieldException, NoSuchMethodException  {
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);
        mRadioBandManger = RadioBandManager.getInstance();
        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = PowerMockito.mock(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        mUpdateStationList = RadioBandManager.class
                .getDeclaredMethod("updateStationList",int.class);
        mUpdateStationList.setAccessible(true);

        msplitListAndNotify = RadioBandManager.class.getDeclaredMethod("splitListAndNotify",List.class,int.class);
        msplitListAndNotify.setAccessible(true);

        mupdateFmFastSeekFrequency = RadioBandManager.class.getDeclaredMethod(METHOD_UPDATE_FM_FAST_SEEK_FREQUENCY, null);
        mupdateFmFastSeekFrequency.setAccessible(true);

        mUpdateFmFastSeekFrequency = RadioBandManager.class.getDeclaredMethod(METHOD_UPDATE_FM_FAST_SEEK_FREQUENCY, null);
        mUpdateFmFastSeekFrequency.setAccessible(true);

        mKillTimer = mRadioBandManger.getClass().
                getDeclaredMethod("killTimer");
        mKillTimer.setAccessible(true);

        mUpdateTunedStationInfo = mRadioBandManger.getClass().
                getDeclaredMethod("updateTunedStationInfo");
        mUpdateTunedStationInfo.setAccessible(true);

        mUpdateFastSeekStationInfo = mRadioBandManger.getClass().
                getDeclaredMethod("updateFastSeekStationInfo", int.class);
        mUpdateFastSeekStationInfo.setAccessible(true);

        mStartTimer = mRadioBandManger.getClass().
                getDeclaredMethod(METHOD_START_TIMER, int.class);
        mStartTimer.setAccessible(true);

        mSeekDirection = mRadioBandManger.getClass().
                getDeclaredField("mSeekDirection");
        mSeekDirection.setAccessible(true);

        mFrequencyTraversalTimes = mRadioBandManger.getClass().
                getDeclaredField("mBandTraversalTimes");
        mFrequencyTraversalTimes.setAccessible(true);

        mFastSeekFrequency = mRadioBandManger.getClass().
                getDeclaredField("mFastSeekFrequency");
        mFastSeekFrequency.setAccessible(true);

        mTunedFrequency = mRadioBandManger.getClass().
                getDeclaredField("mTunedFrequency");
        mTunedFrequency.setAccessible(true);

        mUpdateAmFastSeekFrequency = RadioBandManager.class.getDeclaredMethod(METHOD_UPDATE_AM_FAST_SEEK_FREQUENCY, null);
        mUpdateAmFastSeekFrequency.setAccessible(true);
        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        //Fix for stub issue in RadioFrameworkDiagEngListener
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        suppress(MemberMatcher.constructor(RadioFrameworkDiagEngListener.class));

        //Fix for stub issue in RadioFrameworkListener.
        mFastSeekProgress = mRadioBandManger.getClass().
                getDeclaredField(FIELD_FAST_SEEK_PROGRESS);

        PowerMockito.mockStatic(RadioCommonInfo.class);
        PowerMockito.mockStatic(RadioAudioManager.class);
        PowerMockito.mockStatic(IpcRadioServiceManager.class);

        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        //when(RadioCommonInfo.getInstance().getAmSettingInfo()).thenReturn(mAmSettingInfo);

        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);
        when(IpcRadioServiceManager.getInstance()).thenReturn(mipcRadioServiceManager);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(mStationInfo);
        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameWorkInterface);
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        Whitebox.setInternalState(mRadioBandManger, "mSourceNotifications", mSourceNotifications);
    }

    /**
     * @brief Method to test changeWaveBand of FM.
     */
    @Test
    public void test_changeWaveBandFm()  {
        when(mRadioCommonInfo.getFastSeekProgress()).thenReturn(true);
        when(mRadioAudioManager.isAnnouncementOngoing()).thenReturn(false);
        TestUtils.setFieldValue("mFastSeekProgress", mRadioBandManger, true);
        mRadioBandManger.changeWaveBand(BAND_FM);
    }

    /**
     * @brief Method to test changeWaveBand of FM.
     */
    @Test
    public void test_changeWaveBandFm_FastSeekProgressfalse()  {
        when(mRadioCommonInfo.getSeekProgress()).thenReturn(true);
        when(mRadioAudioManager.isAnnouncementOngoing()).thenReturn(true);
        TestUtils.setFieldValue("mFastSeekProgress", mRadioBandManger, true);
        mRadioBandManger.changeWaveBand(BAND_FM);
    }

    /**
     * @brief Method to test changeWaveBand of none
     */
    @Test
    public void test_changeWaveBandNone() {
        mRadioBandManger.changeWaveBand(RadioConstants.Band.BAND_OFF);
    }

    /**
     * @brief Method to test seek to next available station
     */
    @Test
    public void test_seekFrequencyNext() {
        PowerMockito.when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(true);
        mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL);
    }


    /**
     * @brief Method to test seek to next available station with service link.
     */
    @Test
    public void test_seekWithServiceLink() throws Exception {
        when(mStationInfo.isDabLink()).thenReturn(Boolean.TRUE);
        when(mStationInfo.isServiceLink()).thenReturn(true);
        RadioManager.ProgramInfo programInfo = mock(RadioManager.ProgramInfo.class);
        when(mRadioFrameWorkInterface.getLinkProgramInformation()).thenReturn(programInfo);
        PowerMockito.when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(false);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }

    /**
     * @brief Method to test seek to next available station with service link.
     */
    @Test
    public void test_seekWithServiceLinkElse() throws Exception {
        when(mStationInfo.isDabLink()).thenReturn(Boolean.TRUE);
        when(mStationInfo.isServiceLink()).thenReturn(true);
        PowerMockito.when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(false);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }

    /**
     * @brief Method to test seek to next available station with service link.
     */
    @Test
    public void test_seekWithOutServiceLink()  {

        TestUtils.setFieldValue("mFastSeekProgress", mRadioBandManger, true);
        PowerMockito.when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(false);
        when(mStationInfo.isServiceLink()).thenReturn(false);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }


    /**
     * @brief Method to test seek to next available station with service link.
     */
    @Test
    public void test_seekWithOutFastSeekProgress()  {

        TestUtils.setFieldValue("mFastSeekProgress", mRadioBandManger, false);
        PowerMockito.when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(false);
        when(mStationInfo.isServiceLink()).thenReturn(false);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }

    /**
     * @brief Method to test seek to next available station with service link.
     */
    @Test
    public void test_seekWithAnnouncement()  {

        TestUtils.setFieldValue("mFastSeekProgress", mRadioBandManger, false);
        PowerMockito.when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(false);
        when(RadioCommonInfo.getInstance().getAnnouncementStatus()).thenReturn(true);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }


    /**
     * @brief Method to test seek to next available station with service link.
     */
    @Test
    public void test_seekWithOutFastSeekProgressAndAnnouncement()  {

        TestUtils.setFieldValue("mFastSeekProgress", mRadioBandManger, false);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(false);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }
    /**
     * @brief Method to test seek to next available station
     */
    @Test
    public void test_seekFrequencyNext_withSeekProgressFalse() {
        PowerMockito.when(RadioCommonInfo.getInstance().getSeekProgress()).thenReturn(false);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }



    /**
     * @brief Method to call the update FmFastSeekFrequency with direction Up
     */
    @Test
    public void test_updateFmFastSeekFrequency() {
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        Whitebox.setInternalState(mRadioBandManger, FIELD_FAST_SEEK_FREQUENCY, RadioConstants.TWO_VALUE);
        try {
            mupdateFmFastSeekFrequency.invoke(mRadioBandManger);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }

    /**
     * @brief Method to call the update FmFastSeekFrequency with direction Up for direct tune.
     */
    @Test
    public void test_updateFmFastSeekFrequencyForDirectTune() {
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        Whitebox.setInternalState(mRadioBandManger, FIELD_FAST_SEEK_FREQUENCY, RadioConstants.TWO_VALUE);
        Whitebox.setInternalState(mRadioBandManger, FIELD_DIRECT_TUNE, Boolean.FALSE);

        try {
            mupdateFmFastSeekFrequency.invoke(mRadioBandManger);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL));
    }


    /**
     * @brief Method to call the update FmFastSeekFrequency with direction Up for direct tune.
     */
    @Test
    public void test_updateFmFastSeekFrequencyForNonDiriectTunesCase() {
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        when(mFmSettingInfo.getStep()).thenReturn(RadioConstants.TWO_VALUE);
        when(mFmSettingInfo.getUpperFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        Whitebox.setInternalState(mRadioBandManger, FIELD_FAST_SEEK_FREQUENCY, RadioConstants.TWO_VALUE);
        Whitebox.setInternalState(mRadioBandManger, FIELD_DIRECT_TUNE, Boolean.FALSE);
        try {
            mupdateFmFastSeekFrequency.invoke(mRadioBandManger);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
    }


    /**
     * @brief Method to call the update FmFastSeekFrequency with direction down
     */
    @Test
    public void test_updateFmFastSeekFrequencyWithDirectionDown() {
        Whitebox.setInternalState(mRadioBandManger, CONST_SEEK_DIRECTION_DOWN, RadioConstants.ONE_VALUE);
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        when(mFmSettingInfo.getUpperFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        Object result = null;
        try {
            result =  mUpdateFmFastSeekFrequency.invoke(mRadioBandManger);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        assertEquals(RadioConstants.TWO_VALUE,result);
    }

    /**
     * @brief Method to call the update FmFastSeekFrequency with direction Up for direct tune.
     */
    @Test
    public void test_updateFmFastSeekFrequencyForDirectTunewithDirectionDown() {
        Whitebox.setInternalState(mRadioBandManger, CONST_SEEK_DIRECTION_DOWN, RadioConstants.ONE_VALUE);
        Whitebox.setInternalState(mRadioBandManger, FIELD_DIRECT_TUNE, Boolean.TRUE);
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        when(mFmSettingInfo.getStep()).thenReturn(RadioConstants.ONE_VALUE);
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.INVALID_VALUE);

        Object result = null;
        try {
            result = mUpdateFmFastSeekFrequency.invoke(mRadioBandManger);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        assertEquals(RadioConstants.ONE_VALUE, result);
    }

    /**
     * @brief Method to call the update FmFastSeekFrequency with direction Up for direct tune.
     */
    @Test
    public void test_updateFmFastSeekFrequencyDirectionDownAndDirectTune() {
        Whitebox.setInternalState(mRadioBandManger, CONST_SEEK_DIRECTION_DOWN, RadioConstants.ONE_VALUE);
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        when(mFmSettingInfo.getStep()).thenReturn(RadioConstants.TWO_VALUE);
        when(mFmSettingInfo.getUpperFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        Whitebox.setInternalState(mRadioBandManger, FIELD_FAST_SEEK_FREQUENCY, RadioConstants.TWO_VALUE);
        Whitebox.setInternalState(mRadioBandManger, FIELD_DIRECT_TUNE, Boolean.FALSE);

        Object result = null;

        try {
            result =  mUpdateFmFastSeekFrequency.invoke(mRadioBandManger);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        assertEquals(RadioConstants.TWO_VALUE,result);
    }

    @Test (expected = NullPointerException.class)
    public void test_requestAlbumArt1() throws Exception {
        mRadioBandManger.requestAlbumArt(1);
    }

    /**
     * @brief Method to test requestGetStationList for AM
     */
    @Test
    public void test_requestGetStationList_am() {
        mRadioBandManger.requestGetStationList(RadioConstants.Band.BAND_AM, CONSTANT_INDEX, CONSTANT_THREE,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mSourceNotifications, times(1))
                .onRequestStationListComplete(5);
    }

    /**
     * @brief Method to test requestGetStationList for FM
     */
    @Test
    public void test_requestGetStationList_fm() {
        mRadioBandManger.requestGetStationList(RadioConstants.Band.BAND_FM, CONSTANT_INDEX, CONSTANT_THREE,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mSourceNotifications, times(1))
                .onRequestStationListComplete(5);
    }

    /**
     * @brief Method to test requestGetStationList for DAB
     */
    @Test
    public void test_requestGetStationList_dab() {
        mRadioBandManger.requestGetStationList(RadioConstants.Band.BAND_DAB, CONSTANT_INDEX, CONSTANT_THREE,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mSourceNotifications, times(1))
                .onRequestStationListComplete(5);
    }

    /**
     * @brief Method to test requestGetStationList with invalid band
     */
    @Test
    public void test_requestGetStationList_with_none() {
        mRadioBandManger.requestGetStationList(RadioConstants.Band.NONE, CONSTANT_INDEX, CONSTANT_THREE,
                RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        verify(mSourceNotifications, times(1))
                .onRequestStationListComplete(5);
    }

    /**
     * @brief Method to test setSourceNotifications
     */
    @Test
    public  void test_setSourceNotifications(){
        SourceNotifications sourceNotifications = new SourceNotifications(radioHandler, mRadioAnnouncementHandler,mRadioImageInfoHandler);
        mRadioBandManger.setSourceNotifications(sourceNotifications);
    }

    /**
     * @brief Method to test seek to previous available station
     */
    @Test
    public void test_seekFrequencyPrev() {
        TestUtils.setFieldValue("mFastSeekProgress", mRadioBandManger, true);
        TestUtils.setFieldValue("mIsBandCycleComplete", mRadioBandManger, true);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS, mRadioBandManger
                .seek(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.SeekMode.SEEK_MODE_PICODE));
    }

    /**
     * @brief Method to test seek with invalid mode
     */
    @Test
    public void test_seekFrequencyNone() {
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,  mRadioBandManger
                .seek(0, -1));
    }

    /**
     * @brief Method to test seek with invalid mode
     */
    @Test
    public void test_seekFrequencyIsBandCycleCompleteFalse() {
        TestUtils.setFieldValue("mIsBandCycleComplete", mRadioBandManger, false);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS,  mRadioBandManger
                .seek(0, -1));
    }

    /**
     * @brief Method to test getCurrentStationInfo
     */
    @Test
    public void test_getCurrentStationInfo() {
        assertEquals(mStationInfo, mRadioBandManger.getCurrentStationInfo());
    }

    /**
     * @brief Method to test getCurrentMetadata
     */
    @Test
    public void test_getCurrentMetaData()  {
        when(RadioCommonInfo.getInstance().getCurrentMetaData()).thenReturn(mMetaInfo);
        assertEquals(mMetaInfo, mRadioBandManger.getCurrentMetaData());
    }

    /**
     * @brief Method to test getCurrentMetadata
     */
    @Test
    public void test_getCurrentMetaDataNull() throws NoSuchFieldException,
            IllegalAccessException {
        when(RadioCommonInfo.getInstance().getCurrentMetaData()).thenReturn(null);
        assertEquals(null, mRadioBandManger.getCurrentMetaData());
    }

    /**
     * @brief Method to test step to next frequency of FM band
     */
    @Test
    public void test_stepNext() throws IllegalAccessException {
        TestUtils.setFieldValue("mFastSeekProgress",mRadioBandManger,true);
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioBandManger.step(DIRECTION_UP,
                        RadioConstants.SeekMode.SEEK_MODE_NORMAL,
                        RadioConstants.FM_LOWER_FREQUENCY, RadioConstants.FM_STEP_SIZE));
    }

    /**
     * @brief Method to test step to previous frequency of FM band
     */
    @Test
    public void test_stepPrev() {
        mRadioBandManger.step(RadioConstants.Direction.DIRECTION_DOWN,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, RadioConstants.FM_UPPER_FREQUENCY
                , RadioConstants.FM_STEP_SIZE);
    }

    /**
     * @brief Method to test step with none case
     */
    @Test
    public void test_stepNone() {
        Assert.assertEquals(-19,mRadioBandManger.step(0,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL, 0, RadioConstants.FM_STEP_SIZE));
    }

    /**
     * @brief Method to test cancelSeek with invalid case
     */
    @Test
    public void test_cancelSeekInvalid() {
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioBandManger.cancelSeek());
    }

    /**
     * @brief Method to test cancelSeek with valid case
     */
    @Test
    public void test_cancelSeekValid() {
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioBandManger.cancelSeek());
    }

    /**
     * @brief Method to test cancelSeek with verify case
     */
    @Test
    public void test_cancelSeekVerify() {
        Mockito.when(mRadioFrameWorkInterface.cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_CANCEL)).
                thenReturn(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
        Assert.assertEquals(0, mRadioFrameWorkInterface.
                cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_CANCEL));

    }

    /**
     * @brief Method to test stopSeek with verify case
     */
    @Test
    public void test_stopSeekVerify() {
        Mockito.when(mRadioFrameWorkInterface.cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_CANCEL)).
                thenReturn(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mRadioBandManger.stopSeek());
    }

    /**
     * @brief Method to test stopSeek with invalid case
     */
    @Test
    public void test_stopSeekInvalid() {
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioBandManger.stopSeek());
    }

    /**
     * @brief Method to test stopSeek with valid case
     */
    @Test
    public void test_stopSeekValid() {
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioBandManger.stopSeek());
    }

    /**
     * @brief Method to test requestScanStationList
     */
    @Test
    public void test_requestScanStationList() {
        Mockito.when(mRadioFrameWorkInterface.getServiceFollowing()).thenReturn(RadioConstants.TunerResult.TUNER_RESULT_FAILED);
        Assert.assertEquals(-19, mRadioBandManger.requestScanStationList());
    }

    /**
     * @brief Method to test requestScanStationList
     */
    @Test
    public void test_ScanStationListWithAnnouncement() {
        when(mRadioCommonInfo.getAnnouncementStatus()).thenReturn(Boolean.TRUE);
        assertNotNull(mRadioBandManger.requestScanStationList());

    }

    /**
     * @brief Method to test tune preset
     */
    @Test
    public void test_tunePreset() {
        Assert.assertEquals(-19, mRadioBandManger.tunePreset(mPresetList, mStationIdInfo));
    }


    /**
     * @brief Method to test tune preset
     */
    @Test
    public void test_tunePresetWithEmptyStationInfo() {
        StationIdInfo stationIdInfo = null;
        when(mPresetList.getBand()).thenReturn(RadioConstants.ONE_VALUE);
        when(mPresetList.getFrequency()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioFrameWorkInterface.tune(RadioConstants.ONE_VALUE,RadioConstants.ONE_VALUE,
                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_OFF)).thenReturn(RadioConstants.SUCCESS_VALUE);
        Assert.assertEquals(RadioConstants.DEFAULT_INT,mRadioBandManger.tunePreset(mPresetList, stationIdInfo));

    }

    /**
     * @brief Method to test tune preset
     *        list with null value
     */
    @Test
    public void test_tunePresetWithEmptyList() {
        PresetList presetList=null;
        mRadioBandManger.tunePreset(presetList, mStationIdInfo);
    }

    /**
     * @brief Method to test tuneService for FM band
     */
    @Test
    public void test_tuneStationFm() {
        mRadioBandManger.tuneService(mStationIdInfo);
    }


    /**
     * @brief Method to test tuneFrequency of FM band
     */
    @Test
    public void test_tuneFrequencyFm() {
        TestUtils.setFieldValue("mFastSeekProgress",mRadioBandManger,true);
        Mockito.when(mRadioFrameWorkInterface.tune(BAND_FM,
                RadioConstants.FM_LOWER_FREQUENCY, 0)).thenReturn(
                RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioBandManger.tuneFrequency(BAND_FM,
                        RadioConstants.FM_LOWER_FREQUENCY));
    }

    /**
     * @brief Method to test tuneFrequency with invalid parameters
     */
    @Test
    public void test_tuneFrequencyNone() {
        Mockito.when(mRadioFrameWorkInterface.tune(0, 0,
                1)).thenReturn(RadioConstants.TunerResult.TUNER_RESULT_FAILED);
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED,
                mRadioBandManger.tuneFrequency(0, 0));
    }

    /**
     * @brief Method to test requestScanStationList
     */
    @Test
    public void test_cancelRequestScanStationList() {
        assertEquals(-1,
                mRadioBandManger.cancelRequestScanStationList());
    }


    /**
     * @brief Method to test tuneScan with direction as previous and mode normal and fast
     *        seek progress true
     */
    @Test
    public void test_tuneScanPrevNormalFastSeekTrue() {
        when(mRadioCommonInfo.getInstance().getFastSeekProgress()).thenReturn(true);
        Assert.assertEquals(-1,mRadioBandManger.cancelTuneScan());
    }

    /**
     * @brief Method to test tuneScan with direction as previous and mode normal and fast
     *        seek progress false
     */
    @Test
    public void test_tuneScanPrevNormalFastSeekFalse() {
        when(mRadioCommonInfo.getInstance().getFastSeekProgress()).thenReturn(false);
        assertEquals(-1,
                mRadioBandManger.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.ScanMode.TUNESCAN_MODE_NORMAL,false));
    }

    @Test
    public void test_tuneScanPrevNormalFastSeekFalseElse() {
        when(mRadioCommonInfo.getInstance().getFastSeekProgress()).thenReturn(false);
        when(mRadioCommonInfo.getInstance().getAnnouncementStatus()).thenReturn(true);
        assertEquals(-1,
                mRadioBandManger.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.ScanMode.TUNESCAN_MODE_NORMAL,false));
    }

    /**
     * @brief Method to test tuneScan with direction as next and mode Picode
     */
    @Test
    public void test_tuneScanNextPi() {
        when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(mStationInfo);
        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        Assert.assertEquals(-19, mRadioBandManger.tuneScan(DIRECTION_UP,
                RadioConstants.ScanMode.TUNESCAN_MODE_PICODE,true));
    }

    /**
     * @brief Method to test tuneScan with direction as next and mode Picode
     */
    @Test
    public void test_tuneScanNextPiForFM() {
        when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(mStationInfo);
        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        when(mStationInfo.getBandMode()).thenReturn(BAND_FM);
        when(mStationInfo.getFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        when(mFmSettingInfo.getUpperFrequency()).thenReturn(RadioConstants.THREE_VALUE);
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioCommonInfo.getCountryCode()).thenReturn(RadioConstants.ONE_VALUE);
        mRadioCommonInfo.setCurrentRegion(REGION_VENDOR_SOUTH_AMERICA);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode()).
                thenReturn(REGION_VENDOR_SOUTH_AMERICA);
        Assert.assertEquals(-19,
                mRadioBandManger.tuneScan(DIRECTION_UP,
                        RadioConstants.ScanMode.TUNESCAN_MODE_PICODE,true));
    }

    /**
     * @brief Method to test tuneScan with direction as previous and mode Picode
     */
    @Test
    public void test_tuneScanPrevPi() {
        when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(mStationInfo);
        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        Assert.assertEquals(-19,
                mRadioBandManger.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.ScanMode.TUNESCAN_MODE_PICODE,true));
    }

    /**
     * @brief Method to test tuneScan with station id
     */
    @Test
    public void test_tuneScanWithStationData() {
        StationInfo stationInfo = new StationInfo();
        StationIdInfo stationIdInfo =new StationIdInfo();
        stationIdInfo.setBand(RadioConstants.Band.BAND_AM);
        stationIdInfo.setLogicalid(CONSTANT_THREE);
        stationIdInfo.setPhysicalid(CONSTANT_INDEX);
        stationIdInfo.setPhysicalidtype(CONSTANT_BAND);
        stationInfo.setId(stationIdInfo);
        Mockito.when(mRadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(stationInfo
        );
        RadioCommonInfo.getInstance().getFastSeekProgress();
        Assert.assertEquals(-19,
                mRadioBandManger.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                        RadioConstants.ScanMode.TUNESCAN_MODE_PICODE,true));
    }

    /**
     * @brief Method to test cancelTuneScan
     */
    @Test
    public void test_cancelTuneScan() {
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mRadioBandManger.cancelTuneScan());
    }

    /**
     * @brief Method to test stopTuneScan
     */
    @Test
    public void test_stopTuneScan() {
        assertEquals(RadioConstants.TunerResult.TUNER_RESULT_FAILED, mRadioBandManger.stopTuneScan());
    }

    /**
     * @brief Method to test seek when fast seek is running
     */
    @Test
    public void test_seekFastSeekProgress() throws Exception {
        mFastSeekProgress.setAccessible(true);
        mFastSeekProgress.set(mRadioBandManger, true);
        mRadioBandManger.seek(DIRECTION_UP,
                RadioConstants.SeekMode.SEEK_MODE_NORMAL);
    }

    /**
     * @brief Method to test tuneScan when an invalid frequency is for fast seek
     */
    @Test
    public void test_tuneScanInvalidFrequency() {
        when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(mStationInfo);
        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        mStationInfo.setFrequency(510);
        Assert.assertEquals(-19, mRadioBandManger
                .tuneScan(DIRECTION_UP,
                        RadioConstants.ScanMode.TUNESCAN_MODE_NORMAL,true));
    }

    /**
     * @brief Method to test tuneScan when an valid frequency is for fast seek
     */
    @Test
    public void test_tuneScanValidFrequency()  {
        when(RadioCommonInfo.getInstance().getCurrentStationInfo()).thenReturn(mStationInfo);
        when(mStationInfo.getId()).thenReturn(mStationIdInfo);
        mStationInfo.setFrequency(540);
        when(mRadioFrameWorkInterface.tune(RadioConstants.DEFAULT_VALUE,
                RadioConstants.MuteType.MUTE_TYPE_AUDIO_MUTE_ON, RadioConstants.DEFAULT_VALUE))
                .thenReturn(RadioConstants.TunerResult.TUNER_RESULT_SUCCESS);
        Assert.assertEquals(-19, mRadioBandManger
                .tuneScan(DIRECTION_UP,
                        RadioConstants.ScanMode.TUNESCAN_MODE_NORMAL,true));
    }

    /**
     * @brief Method to test private method startTimer().
     */
    @Test
    public void test_startTimer() throws Exception {
        Whitebox.setInternalState(mRadioBandManger, REGION_STRING, REGION_VENDOR_NORTH_AMERICA);
        mStartTimer.invoke(mRadioBandManger, 0);
    }

    /**
     * @brief Method to test private method startTimer().
     */
    @Test
    public void test_startTimerFm() throws Exception {
        when(mRadioCommonInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        Whitebox.setInternalState(mRadioBandManger, REGION_STRING, REGION_VENDOR_NORTH_AMERICA);
        mStartTimer.invoke(mRadioBandManger,RadioConstants.Band.BAND_FM);
    }

    /**
     * @brief Method to test private method startTimer().
     */
    @Test
    public void test_startTimerFmElse() throws Exception {
        when(mRadioCommonInfo.getBandMode()).thenReturn(RadioConstants.Band.BAND_FM);
        mStartTimer.invoke(mRadioBandManger,RadioConstants.Band.BAND_FM);
    }

    /**
     * @brief Method to test private method startTimer().
     */
    @Test
    public void test_startTimerElse() throws Exception {
        mStartTimer.invoke(mRadioBandManger,-1);
    }

    /**
     * @brief Method to test private method killTimer().
     */
    @Test
    public void test_killTimer() throws Exception {

        try {
            Field stepExprField = mRadioBandManger.getClass().getDeclaredField("mFastSeekTimer");
            FieldSetter.setField(mRadioBandManger, stepExprField, mTimerTask);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }
        mKillTimer.invoke(mRadioBandManger);
    }


    /**
     * @brief Method to test private method test_updateFastSeekStationInfo()
     *        with direction previous and band starting frequency range
     */
    @Test
    public void test_updateFastSeekStationInfoPrevStartFrequency() throws Exception {
        //when(RadioCommonInfo.getInstance().getAmSettingInfo().getLowerFrequency()).thenReturn(874001);
        mFrequencyTraversalTimes.set(mRadioBandManger, RadioConstants.DEFAULT_VALUE);
        mSeekDirection.set(mRadioBandManger, RadioConstants.Direction.DIRECTION_DOWN);
        mFastSeekFrequency.set(mRadioBandManger, 87400);
    }

    /**
     * @brief Method to test private method test_updateFastSeekStationInfo()
     *        with direction previous and band ending frequency range
     */
    @Test
    public void test_updateFastSeekStationInfoPrevEndFrequency() throws Exception {
        mFrequencyTraversalTimes.set(mRadioBandManger, RadioConstants.DEFAULT_VALUE);
        mSeekDirection.set(mRadioBandManger, RadioConstants.Direction.DIRECTION_DOWN);
        mFastSeekFrequency.set(mRadioBandManger, RadioConstants.FM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test private method updateFastSeekStationInfo()
     *        with direction next and band ending frequency range
     */
    @Test
    public void test_updateFastSeekStationInfoSeekNext() throws Exception {
        mFrequencyTraversalTimes.set(mRadioBandManger, RadioConstants.DEFAULT_VALUE);
        mSeekDirection.set(mRadioBandManger, DIRECTION_UP);
        mFastSeekFrequency.set(mRadioBandManger, RadioConstants.FM_UPPER_FREQUENCY);
    }

    /**
     * @brief Method to test private method updateFastSeekStationInfo()
     *        with direction next and band starting frequency range.
     */
    @Test
    public void test_updateFastSeekStationInfoNextStart() throws Exception {
        mFrequencyTraversalTimes.set(mRadioBandManger, RadioConstants.DEFAULT_VALUE);
        mSeekDirection.set(mRadioBandManger, DIRECTION_UP);
        mFastSeekFrequency.set(mRadioBandManger, RadioConstants.FM_LOWER_FREQUENCY);
    }

    /**
     * @brief Method to test private method updateFastSeekStationInfo()
     *        when the tuned frequency and fast frequency are equal
     */
    @Test
    public void test_updateFastSeekStationInfoTraversalOne() throws Exception {
        mFrequencyTraversalTimes.set(mRadioBandManger, 1);
        mSeekDirection.set(mRadioBandManger, DIRECTION_UP);
        mFastSeekFrequency.set(mRadioBandManger, FREQUENCY);
        mTunedFrequency.set(mRadioBandManger, FREQUENCY);
    }

    /**
     * @brief Method to test private method updateFastSeekStationInfo()
     *        when the two times traversal through the band completed.
     */
    @Test
    public void test_updateFastSeekStationInfoTraverse() throws Exception {
        mFrequencyTraversalTimes.set(mRadioBandManger, RadioConstants.BAND_TRAVERSAL_TIMES);
        mSeekDirection.set(mRadioBandManger, DIRECTION_UP);
        mFastSeekFrequency.set(mRadioBandManger, FREQUENCY);
        mTunedFrequency.set(mRadioBandManger, FREQUENCY);
        mUpdateFastSeekStationInfo.invoke(mRadioBandManger,RadioConstants.DEFAULT_ONE);
    }

    /**
     * @brief Method to test private method updateTunedStationInfo() with direction next
     */
    @Test
    public void test_updateTunedStationInfoSeekNext() throws Exception {
        mSeekDirection.set(mRadioBandManger, DIRECTION_UP);
        mUpdateTunedStationInfo.invoke(mRadioBandManger);
    }

    /**
     * @brief Method to test private method updateTunedStationInfo() with direction previous
     */
    @Test
    public void test_updateTunedStationInfoSeekPrev() throws Exception {
        mSeekDirection.set(mRadioBandManger, RadioConstants.Direction.DIRECTION_DOWN);
        mUpdateTunedStationInfo.invoke(mRadioBandManger);
    }

    /**
     * @brief method for test requestGetStationList with normal parameters
     */
    @Test
    public void test_requestGetStationListNormal(){
        mRadioBandManger.requestGetStationList(RadioConstants.Band.BAND_DAB,
                RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        assertNotNull(mRadioBandManger);
    }

    /**
     * @brief method for test requestGetStationList with band_FM
     */
    @Test
    public void test_requestGetStationListNormal_band_FM(){
        when(RadioServiceManager.getRadioServiceManagerInstance()
                .getFm2Presence()).thenReturn(1);
        when(RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode()).thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        mRadioBandManger.requestGetStationList(BAND_FM,
                RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        assertNotNull(mRadioBandManger);
    }

    /**
     * @brief method for test requestGetStationList with invalid_region
     */
    @Test
    public void test_requestGetStationListNormal_invalid_region(){
        when(RadioServiceManager.getRadioServiceManagerInstance()
                .getFm2Presence()).thenReturn(1);
        when(RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode()).thenReturn(1);
        mRadioBandManger.requestGetStationList(BAND_FM,
                RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        assertNotNull(mRadioBandManger);
    }

    /**
     * @brief method for test requestGetStationList with station info list null
     */
    @Test
    public void test_requestGetStationListNormal_StationInfo_null() throws NoSuchFieldException {


        when(RadioServiceManager.getRadioServiceManagerInstance()
                .getFm2Presence()).thenReturn(1);
        when(RadioCommonInfo.getInstance()
                .getRegionFromProxiCountryCode()).thenReturn(1);
        when(RadioFrameworkInterface.getInstance()).thenReturn(sRadioFrameWorkInstance);

        when(sRadioFrameWorkInstance.getStationList(BAND_FM,
                RadioCommon.SORT_MODE_SERVICENAME,
                RadioConstants.SORT_ORDER.SORT_ORDER_ASCENDING, false)).thenReturn(mStationInfoList);

        when(mStationInfoList.size()).thenReturn(222);

        mRadioBandManger.requestGetStationList(BAND_FM,
                RadioConstants.ZERO_VALUE,
                RadioConstants.ONE_VALUE, RadioConstants.SORT_MODE.SORT_MODE_FREQUENCY);
        assertNotNull(mRadioBandManger);
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable: name of the declared variable
     * @return field: Object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateField(String declarable) throws NoSuchFieldException {
        Field field = mRadioBandManger.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method to test the current band.
     */
    @Test
    public void test_getCurrentBand() {
        when(mRadioCommonInfo.getSourceType()).thenReturn(BAND_FM);
        Assert.assertEquals(BAND_FM, mRadioBandManger.getCurrentBand());
    }

    /**
     * @brief Method to test Am settings information.
     */
    @Test
    public void test_getAmSettingInfo() {
        when(mRadioCommonInfo.getAmSettingInfo()).thenReturn(mAmSettingInfo);
        Assert.assertEquals(mAmSettingInfo, mRadioBandManger.getAmSettingInfo());
    }


    /**
     * @brief Method to test FM settings information.
     */
    @Test
    public void test_getFmSettingInfo() {
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        Assert.assertEquals(mFmSettingInfo, mRadioBandManger.getFmSettingInfo());
    }

    /**
     * @brief Method to test cancellation the current announcement..
     */
    @Test
    public void test_cancelCurrentAnnouncement() {
        mRadioBandManger.cancelCurrentAnnouncement();
    }

    /**
     * @brief Method to test cancellation the cancelAnnouncement
     */
    @Test
    public void test_cancelAnnouncement() {
        mRadioBandManger.cancelAnnouncement(mStationIdInfo,TYPE_DAB_ALARM);;
    }

    /**
     * @brief Method to test selected announcement playing
     */
    @Test
    public void test_tuneAnnouncement() {
        mRadioFrameWorkInterface.tuneAnnouncement(mStationIdInfo, TYPE_DAB_ALARM);
        verify(mRadioFrameWorkInterface, atLeastOnce()).tuneAnnouncement(mStationIdInfo, TYPE_DAB_ALARM);
    }

    /**
     * @brief Method to test fast seek update
     */
    @Test
    public void test_updateFastSeekStationInfo() {
        when(mRadioCommonInfo.getBandMode()).thenReturn(BAND_FM);
        when(mRadioCommonInfo.getFmSettingInfo()).thenReturn(mFmSettingInfo);
        when(mFmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        when(mRadioCommonInfo.getCountryCode()).thenReturn(RadioConstants.TWO_VALUE);
        Whitebox.setInternalState(mRadioBandManger, FIELD_FAST_SEEK_FREQUENCY, RadioConstants.TWO_VALUE);
        try {
            mUpdateFastSeekStationInfo.invoke(mRadioBandManger,RadioConstants.DEFAULT_ONE);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test fast seek freequency update
     */
    @Test
    public void test_updateAmFastSeekFrequency() throws Exception {
        when(mRadioCommonInfo.getAmSettingInfo()).thenReturn(mAmSettingInfo);
        when(mAmSettingInfo.getLowerFrequency()).thenReturn(RadioConstants.TWO_VALUE);
        Object result = null;
        try {
            result = mUpdateAmFastSeekFrequency.invoke(mRadioBandManger);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }


    /**
     * @brief Method to test setting of AF value.
     */
    @Test
    public void test_setAf() {
        Assert.assertEquals(-2147483648, mRadioBandManger.setAf(
                RadioConstants.ONE_VALUE));
    }


    /**
     * @brief Method to test setting of AF value.
     */
    @Test
    public void test_getServiceFollowing() {
        Mockito.when(mRadioFrameWorkInterface.getServiceFollowing()).thenReturn(RadioConstants.ZERO_VALUE);
        Assert.assertEquals(-19, mRadioBandManger.getServiceFollowing());
    }


    /**
     * @brief Method to test setting of service following type.
     */
    @Test
    public void test_setServiceFollowing() {
        Mockito.when(mRadioFrameWorkInterface.setServiceFollowing(RadioConstants.ONE_VALUE)).thenReturn(RadioConstants.ZERO_VALUE);
        Assert.assertEquals(-19, mRadioBandManger.setServiceFollowing(RadioConstants.ONE_VALUE));
    }


    /**
     * @brief Method to test setting ofannouncement type.
     */
    @Test
    public void test_setAnnouncementType() {
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementSettingInfo);
        Mockito.when(mRadioFrameWorkInterface.setAnnouncementType(announcementSettingInfos)).thenReturn(RadioConstants.ZERO_VALUE);
        Assert.assertEquals(-19, mRadioBandManger.setAnnouncementType(announcementSettingInfos));
    }

    /**
     * @brief Method to test retreiving announcement type.
     */
    @Test
    public void test_getAnnouncementType() {
        List<AnnouncementSettingInfo> announcementSettingInfos = new ArrayList<>();
        announcementSettingInfos.add(mAnnouncementSettingInfo);
        Mockito.when(mRadioFrameWorkInterface.getAnnouncementType()).thenReturn(announcementSettingInfos);
        Assert.assertEquals(0, mRadioFrameWorkInterface.
                cancelSeek(RadioConstants.CancelType.CANCEL_TYPE_CANCEL));
    }

    @Test
    public void test_getAnnouncementType1() throws Exception {
        mRadioBandManger.getAnnouncementType();
    }

    /**
     * @brief Method to test retreiving announcement type.
     */
    @Test
    public void test_requestAlbumArt() {
        mRadioFrameWorkInterface.requestAlbumArt(RadioConstants.ONE_VALUE);
        verify(mRadioFrameWorkInterface,atLeastOnce()).requestAlbumArt(RadioConstants.ONE_VALUE);
    }


    /**
     * @brief Method to test settinf  phase diversity.
     */
    @Test
    public void test_setPhaseDiversity() {
        Mockito.when(mRadioFrameWorkInterface.setPhaseDiversity(RadioConstants.ONE_VALUE))
                .thenReturn(RadioConstants.ZERO_VALUE);
        Assert.assertEquals(-1, mRadioBandManger.
                setPhaseDiversity(RadioConstants.ONE_VALUE));
    }

    /**
     * @brief Method to test if tuner is initialized.
     */
    @Test
    public void test_isTunerInitialized() {
        when(mRadioFrameWorkInterface.isTunerInitialized()).thenReturn(Boolean.TRUE);
        assertEquals(Boolean.FALSE,mRadioBandManger.isTunerInitialized());
    }

    /**
     * @brief Method to test if tuner is initialized.
     */
    @Test
    public void test_getDabSettingInfo() {
        when(mRadioCommonInfo.getDabSettingInfo()).thenReturn(mDabSettingInfo);
        assertEquals(mDabSettingInfo,mRadioBandManger.getDabSettingInfo());
    }

    /**
     * @brief Method to test disable announcemnt.
     */
    @Test
    public void test_disableAnnouncement() {
        mRadioBandManger.disableAnnouncement(TYPE_DAB_ALARM);
    }

    /**
     * @brief Method to test updateStationList method for fm.
     */
    @Test
    public void test_updateStationListFm() throws Exception {
        when(mRadioServiceManager.getFm2Presence()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioCommonInfo.getCountryCode()).thenReturn(RadioConstants.CONST_SEVEN);
        mRadioCommonInfo.setCurrentRegion(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode())
                .thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioFrameWorkInterface.getStationList(RadioConstants.ONE_VALUE, RadioConstants.ONE_VALUE,
                RadioConstants.ZERO_VALUE, false)).thenReturn(mStationInfoList);
        Object result = null;
        try {
            result = mUpdateStationList.invoke(mRadioBandManger, RadioConstants.Band.BAND_FM);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test updateStationList method for fm.
     */
    @Test
    public void test_updateStationListFmSort() throws Exception {
        when(mRadioServiceManager.getFm2Presence()).thenReturn(RadioConstants.ONE_VALUE);
        when(mRadioCommonInfo.getCountryCode()).thenReturn(RadioConstants.CONST_SEVEN);
        when(mRadioCommonInfo.getRegionFromProxiCountryCode())
                .thenReturn(RadioConstants.Region.REGION_VENDOR_EUROPE);
        when(mRadioFrameWorkInterface.getDabPresence()).thenReturn(RadioConstants.ONE_VALUE);
        Object result = null;
        try {
            result = mUpdateStationList.invoke(mRadioBandManger, RadioConstants.Band.BAND_FM);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test updateStationList method for dab with combine status false.
     */
    @Test
    public void test_updateStationListDab() throws Exception {
        when(mRadioFrameWorkInterface.isCombine(RadioConstants.Band.BAND_DAB)).thenReturn(false);
        when(mRadioFrameWorkInterface.getStationListFromFramework(RadioConstants.Band.BAND_DAB,
                RadioConstants.ONE_VALUE, RadioConstants.ZERO_VALUE, false)).thenReturn(mDabStationList);
        Object result = null;
        try {
            result =  mUpdateStationList.invoke(mRadioBandManger, RadioConstants.Band.BAND_DAB);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test updateStationList method for dab with combine status true.
     */
    @Test
    public void test_updateStationListDabCombine() throws Exception {
        when(mRadioFrameWorkInterface.isCombine(RadioConstants.Band.BAND_DAB)).thenReturn(true);
        when(mRadioFrameWorkInterface.getStationListFromFramework(RadioConstants.Band.BAND_DAB,
                RadioConstants.ONE_VALUE, RadioConstants.ZERO_VALUE, true)).thenReturn(mDabStationList);
        Object result = null;
        try {
            result =  mUpdateStationList.invoke(mRadioBandManger, RadioConstants.Band.BAND_DAB);
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test updateStationList method for dab with combine status true.
     */
    @Test
    public void test_splitListAndNotify() throws Exception {
        List<StationInfo> mStationInfo = new ArrayList<>();
        Object result = null;
        try {
            result =  msplitListAndNotify.invoke(mRadioBandManger,mStationInfo,1 );
        } catch (IllegalAccessException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        } catch (InvocationTargetException e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());
        }

    }

    /**
     * @brief Method to test skipStation.
     */
    @Test
    public void test_skipStation() throws Exception {
        mRadioBandManger.skipStation(RadioConstants.ONE_VALUE,RadioConstants.ONE_VALUE,RadioConstants.ONE_VALUE);
        assertEquals(RadioConstants.DEFAULT_INT, mRadioBandManger.skipStation(RadioConstants.ONE_VALUE,RadioConstants.ONE_VALUE,RadioConstants.ONE_VALUE));
    }

    /**
     * @brief Method to test notifyKeySensePopupStatus
     */
    @Test
    public void test_notifyKeySensePopupStatus() {
        mRadioBandManger.notifyKeySensePopupStatus(RadioConstants.ONE_VALUE);
        verify(mSourceNotifications, times(1))
                .notifyKeySensePopupStatus(RadioConstants.ONE_VALUE);
    }
}
