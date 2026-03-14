/**
 * @file         RadioFrameworkDiagEngListenerTest.java
 * @brief        This is the stub class for callbacks from Radio Framework
 * @copyright    COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *               ALL RIGHTS RESERVED
 * @author       Vivek Mampilly
 */
package com.mitsubishielectric.ahu.appservice.radioservice.data.stub;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioDiagEngModeNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTunerDiag;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfoForDiag;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.TunerUseStatus;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Generated Junit Test class for RadioServiceManager
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioServiceManager.class,
        LogUtility.class,
        RadioCommonInfo.class,
        DatabaseManager.class,
        RadioFrameworkDiagEngListener.class,
        RadioAudioManager.class,
        RadioObjectConverter.class,
})
@PowerMockListener(AnnotationEnabler.class)

public class
RadioFrameworkDiagEngListenerTest {


    /**
     * Variable to store CONSTANT_ZERO.
     */
    private static final Integer CONSTANT_DEFAULT = 0;

    /**
     * Variable to store CONSTANT_ONE
     */
    private static final int CONSTANT_ONE = 1;

    /**
     * Variable to store CONSTANT_TWO
     */
    private static final int CONSTANT_TWO = 2;

    /**
     * Variable to store CONSTANT_THREE
     */
    private static final int CONSTANT_THREE = 3;

    /**
     * Variable to store CONSTANT_FOUR
     */
    private static final int CONSTANT_FOUR = 4;

    /**
     * Variable to store CONSTANT_FIVE
     */
    private static final int CONSTANT_FIVE = 5;

    /**
     * Variable to store CONSTANT_SIX
     */
    private static final int CONSTANT_SIX = 6;


    /**
     * Member variable for keeping the instance of RadioManager.ProgramInfo.
     */
    @Mock
    RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    @Mock
    SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of RadioDiagEngModeNotifications.
     */
    @Mock
    RadioDiagEngModeNotifications mRadioDiagEngModeNotifications;

    /**
     * Member variable for keeping the the instance of RadioDiagEngModeNotifications.
     */
    @Mock
    private RadioDiagEngModeNotifications mRadioEngModeNotifications;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    private RadioCommonInfo radioCommonInfo;

    /**
     * Member variable for keeping the instance of DatabaseManager.
     */
    @Mock
    private DatabaseManager mDatabaseManager;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener
     */
    @Mock
    private RadioFrameworkDiagEngListener radioFrameworkDiagEngListener;

    /**
     * Member variable for keeping the instance of RadioObjectConverter.
     */
    @Mock
    private RadioObjectConverter mRadioObjectConverter;

    /**
     * Member variable for keeping the instance of StationInfoForDiag.
     */
    @Mock
    private StationInfoForDiag mStationInfoForDiag;

    /**
     * Member variable for keeping the instance of Mock.
     */
    @Mock
    private MetaInfo mMetaInfo;

    /**
     * Member variable for keeping the instance of TunerUseStatus.
     */
    @Mock
    private RadioManager.TunerUseStatus mTunerUseStatus;

    /**
     * Member variable for keeping the instance of TunerUseStatus.
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;

    /**
     * Member variable for keeping the instance of TunerUseStatus.
     */
    @Mock
    private TunerUseStatus mFrameworkTunerUseStatus;

    /**
     * @brief  Method to setUp
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        PowerMockito.mockStatic(RadioObjectConverter.class);
        when(RadioObjectConverter.getInstance()).thenReturn(mRadioObjectConverter);
        when(mRadioObjectConverter.convertToStationInfoForDiag(mProgramInfo)).thenReturn(mStationInfoForDiag);
        when(mRadioObjectConverter.convertToRadioMetaInfo(mProgramInfo)).thenReturn(mMetaInfo);
        when(mRadioObjectConverter.convertToTunerUseStatus(mTunerUseStatus)).thenReturn(mFrameworkTunerUseStatus);

        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance())
                .thenReturn(mRadioAudioManager);


        suppress(constructor(RadioTunerDiag.Callback.class));
        suppress(methodsDeclaredIn(RadioTunerDiag.Callback.class));
        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(radioCommonInfo);
        PowerMockito.mockStatic(DatabaseManager.class);
        Mockito.when(DatabaseManager.getDatabaseManagerInstance()).thenReturn(mDatabaseManager);
        radioFrameworkDiagEngListener = RadioFrameworkDiagEngListener.getInstance();

        Field stepExprField = radioFrameworkDiagEngListener.getClass().getDeclaredField("mRadioDiagEngModeNotifications");
        FieldSetter.setField(radioFrameworkDiagEngListener, stepExprField, mRadioDiagEngModeNotifications);
        Field stepExprField2 = radioFrameworkDiagEngListener.getClass().getDeclaredField("mRadioEngModeNotifications");
        FieldSetter.setField(radioFrameworkDiagEngListener, stepExprField2, mRadioEngModeNotifications);
        Field stepExprField3 = radioFrameworkDiagEngListener.getClass().getDeclaredField("mSourceNotifications");
        FieldSetter.setField(radioFrameworkDiagEngListener, stepExprField3, mSourceNotifications);
    }

    /**
     * @brief Method to test testGetInstance
     */
    @Test
    public void test_getInstance() throws Exception {
        RadioFrameworkDiagEngListener result = RadioFrameworkDiagEngListener.getInstance();
        Assert.assertNotNull(result);
    }

    /**
     * @brief Method to test setRadioDiagEngModeNotifications
     */
    @Test
    public void test_setRadioDiagEngModeNotifications() {
        radioFrameworkDiagEngListener.setRadioDiagEngModeNotifications(mRadioDiagEngModeNotifications);
    }

    /**
     * @brief Method to test setRadioEngModeNotifications
     */
    @Test
    public void test_setRadioEngModeNotifications() {
        radioFrameworkDiagEngListener.setRadioEngModeNotifications(mRadioEngModeNotifications);
    }


    /**
     * @brief Method to test setSourceNotifications
     */
    @Test
    public void test_setSourceNotifications() {
        radioFrameworkDiagEngListener.setSourceNotifications(mSourceNotifications);
    }

    /**
     * @brief Method to test OnCurrentProgramInfoChanged TUNE
     */
    @Test
    public void test_onCurrentProgramInfoChangedTUNE() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.TUNE);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mRadioDiagEngModeNotifications, atLeastOnce()).onTuneComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test OnCurrentProgramInfoChanged STEP
     */
    @Test
    public void test_onCurrentProgramInfoChangedSTEP() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.STEP);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mRadioDiagEngModeNotifications, atLeastOnce()).onStepComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test OnCurrentProgramInfoChanged SEEK
     */
    @Test
    public void test_onCurrentProgramInfoChangedSEEK() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SEEK);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mSourceNotifications, atLeastOnce()).onCurrentStationChanged(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test OnCurrentProgramInfoChanged CANCEL_SEEK
     */
    @Test
    public void test_onCurrentProgramInfoChangedCANCELSEEK() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SEEK_CANCEL);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mSourceNotifications, atLeastOnce()).onCurrentStationChanged(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test OnCurrentProgramInfoChanged STOP_SEEK
     */
    @Test
    public void test_onCurrentProgramInfoChangedSTOPSEEK() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SEEK_STOP);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mSourceNotifications, atLeastOnce()).onCurrentStationChanged(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test OnCurrentProgramInfoChanged CHANGE_BAND
     */
    @Test
    public void test_onCurrentProgramInfoChangedCHANGEBAND() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SET_BAND);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mRadioDiagEngModeNotifications, atLeastOnce()).onChangeBandComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test OnCurrentProgramInfoChanged Default
     */
    @Test
    public void test_onCurrentProgramInfoChangedDefault() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(CONSTANT_DEFAULT);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mRadioDiagEngModeNotifications, never()).onChangeBandComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test OnCurrentProgramInfo null
     */
    @Test
    public void test_onCurrentProgramInfoNull() throws Exception {
        RadioManager.ProgramInfo programInfo = null;
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(CONSTANT_DEFAULT);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(programInfo);
        verify(mRadioDiagEngModeNotifications, never()).onChangeBandComplete(any(StationInfoForDiag.class));
    }

    /**
     * @brief Method to test test_onTunerStateChanged idle.
     */
    @Test
    public void test_onTunerStateChanged() {
        RadioAudioManager radioAudioManager = mock(RadioAudioManager.class);
        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance())
                .thenReturn(radioAudioManager);
        radioFrameworkDiagEngListener.onTunerStateChanged(RadioManager.TUNER_STATUS_IDLE);
        verify(radioAudioManager, atLeastOnce()).requestIgnoringVolumeChange(anyInt(), any(AudioModeManager.Callback.class));
    }

    /**
     * @brief Method to test test_onTunerStateChanged not idle.
     */
    @Test
    public void test_onTunerStateChanged_NotIdle() {
        RadioAudioManager radioAudioManager = mock(RadioAudioManager.class);
        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance())
                .thenReturn(radioAudioManager);
        radioFrameworkDiagEngListener.onTunerStateChanged(RadioManager.TUNER_STATUS_SEEK);
        verify(radioAudioManager, never()).requestIgnoringVolumeChange(anyInt(), any(AudioModeManager.Callback.class));
    }

    /**
     * @brief Method to test mResultIgnoringVolumeChangeCallback.
     */
    @Test
    public void test_mResultIgnoringVolumeChangeCallback() throws NoSuchFieldException, IllegalAccessException {
        Throwable throwable = mock(Throwable.class);
        //AudioModeManager.ResultIgnoringVolumeChange resultIgnoringVolumeChange = mock(AudioModeManager.ResultIgnoringVolumeChange.class);
        Field priField = radioFrameworkDiagEngListener.getClass().getDeclaredField("mResultIgnoringVolumeChangeCallback");
        priField.setAccessible(true);
        AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange> mResultIgnoringVolumeChangeCallback
                = (AudioModeManager.Callback<AudioModeManager.ResultIgnoringVolumeChange>) priField.get(radioFrameworkDiagEngListener);
        mResultIgnoringVolumeChangeCallback.onResponse(throwable, null);
    }

    /**
     * @brief Method to test OnCurrentProgramInfo null
     */
    @Test
    public void test_onCurrentProgramWithIdSetBand() throws Exception {
        when(radioCommonInfo.getFrameworkInterfaceId()).thenReturn(RadioConstants.INTERFACE_ID.SET_BAND);
        radioFrameworkDiagEngListener.onCurrentProgramInfoChanged(mProgramInfo);
        verify(mRadioDiagEngModeNotifications, atLeastOnce()).onChangeBandComplete(any(StationInfoForDiag.class));
    }


    /**
     * @brief Method to test test_onTunerStateChanged idle.
     */
    @Test
    public void test_onTunerUseStateChanged() {
        List<RadioManager.TunerUseStatus> tunerUseStatusList = new ArrayList<>();
        tunerUseStatusList.add(mTunerUseStatus);

        List<TunerUseStatus> frameworkTunerUseStatusList = new ArrayList<>();
        frameworkTunerUseStatusList.add(mFrameworkTunerUseStatus);

        radioFrameworkDiagEngListener.onTunerUseStateChanged(tunerUseStatusList);
        verify(mRadioDiagEngModeNotifications, atLeastOnce()).onTunerUseStateChanged(frameworkTunerUseStatusList);
    }

    /**
     * @brief Method to test test_onTunerStateChanged idle.
     */
    @Test
    public void test_onVendorStatusChanged() {
        radioFrameworkDiagEngListener.onVendorStatusChanged(anyInt(), ArgumentMatchers.<String>anyList());
        verify(mRadioDiagEngModeNotifications, atLeastOnce()).onVendorStatusChanged(anyInt(), ArgumentMatchers.<String>anyList());
    }
}

