/**
 * @file      ExternalInputKeyServiceManagerTest.java
 * @brief     This class contains the Junit test case for ExternalInputKeyServiceManagerTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Arjun M R
 */

package com.mitsubishielectric.ahu.appservice.radioservice.data.externalinputkey;

import android.content.ComponentName;
import android.content.Context;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.radioservice.data.RadioServiceManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.DatabaseManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.PtyInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.db.PtyTable;
import com.mitsubishielectric.ahu.appservice.radioservice.data.preset.ProfileManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.radiobandmanager.RadioBandManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkDiagEngListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkInterface;
import com.mitsubishielectric.ahu.appservice.radioservice.data.stub.RadioFrameworkListener;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioAudioManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioCommonInfo;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.RadioObjectConverter;
import com.mitsubishielectric.ahu.appservice.radioservice.data.utils.SourceNotifications;
import com.mitsubishielectric.ahu.appservice.radioservice.data.vehiclefunction.VehicleFuncServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioManager;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioMetadata;
import com.mitsubishielectric.ahu.appservice.lib.hardware.radio.RadioTuner;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import org.mockito.ArgumentCaptor;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Junit Test class for ExternalInputKeyServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({RadioCommonInfo.class,RadioMetadata.class,
        ExternalInputKeyServiceManager.class, LogdogCyclic.class,
        LogUtility.class,
        RadioCommonInfo.class,
        ExtSrvManager.class,
        ExternalInputKeyManager.class,
        RadioInfotainmentStateManager.class,
        KeyPriorityPair.class,
        RadioTuner.Callback.class,
        VehicleFuncServiceManager.class,
        RadioAudioManager.class,
        RadioFrameworkListener.class,
        RadioFrameworkDiagEngListener.class,
        RadioServiceManager.class,
        LogUtility.class,
        RadioFrameworkInterface.class, RadioObjectConverter.class})
@PowerMockListener(AnnotationEnabler.class)
public class ExternalInputKeyServiceManagerTest {

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    private ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of IExternalInputKeyCallback.
     */
    @Mock
    private IExternalInputKeyCallback mExternalInputKeyCallback;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of Handler.
     */
    @Mock
    private Handler mHandler;

    /**
     * Member variable for keeping the instance of PtyTable.
     */
    @Mock
    private PtyTable mPtyTable;

    /**
     * Member variable for keeping the instance of PtyInfo.
     */
    @Mock
    private PtyInfo mPtyInfo;

    /**
     * Member variable for keeping the instance of RadioMetadata.
     */
    @Mock
    private RadioMetadata mRadioMetaData;

    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    private RadioCommonInfo mRadioCommonInfo;

    /**
     * Member variable for keeping the instance of ServiceConnection.
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Member variable for keeping the instance of IBinder.
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable for keeping the instance of IAvailabilityChangeListener.
     */
    @Mock
    private IAvailabilityChangeListener mAvailabilityChangeListener;

    /**
     * Member variable for keeping the instance of RadioBandManager.
     */
    @Mock
    private RadioBandManager mRadioBandManager;

    /**
     * Member variable for keeping the instance of Preset list.
     */
    @Mock
    private PresetList mPresetList;

    /**
     * Member variable for keeping the instance of mVehicleFuncServiceManager.
     */
    @Mock
    VehicleFuncServiceManager mVehicleFuncServiceManager;


    /**
     * Member variable for keeping the instance of SourceNotifications.
     */
    @Mock
    private SourceNotifications mSourceNotifications;

    /**
     * Member variable for keeping the instance of ExternalInputKeyEventListener.
     */
    @Mock
    private ExternalInputKeyEventListener mExternalInputKeyEventListener;

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<IExternalInputKeyCallback> mCallbackList;

    /**
     * Member variable for keeping the instance of StationIdInfo.
     */
    @Mock
    private StationIdInfo mStationIdInfo;

    /**
     * Member variable for keeping the instance of StationInfo.
     */
    @Mock
    private StationInfo mStationInfo;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    @Mock
    private ExternalInputKeyManager mExtKeyManager;

    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    @Mock
    private IExternalInputKeyServiceListener mExtRadioInputKeyServiceListener;

    /**
     * Member variable for keeping the instance of RadioAudioManager.
     */
    @Mock
    private RadioAudioManager mRadioAudioManager;

    /**
     * Member variable for keeping the instance of KeyPriorityPair.
     */
    @Mock
    private KeyPriorityPair mKeyPriorityPair;

    /**
     * Member variable for keeping the instance of StationInfo.
     */
    private StationInfo mCurrentStationInfo;


    /**
     * Member variable for keeping the instance of RadioTuner.
     */
    @Mock
    private RadioTuner mRadioTuner;


    /**
     * Member variable for keeping the instance of RadioFrameworkInterface.
     */
    @Mock
    private RadioFrameworkInterface mRadioFrameworkInterface;

    /**
     * Member variable for keeping the instance of ProgramInfo.
     */
    @Mock
    private RadioManager.ProgramInfo mProgramInfo;

    /**
     * Member variable for keeping the instance of RadioFrameworkListener.
     */
    @Mock
    private RadioFrameworkListener mRadioFrameworkListener;

    /**
     * Member variable for keeping the instance of RadioFrameworkDiagEngListener.
     */
    @Mock
    private RadioFrameworkDiagEngListener mRadioFrameworkDiagEngListener;


    /**
     * Member variable for keeping the instance of RadioServiceManager.
     */
    private RadioServiceManager mRadioServiceManager;

    /**
     * Variable to store LogUtility instance.
     */
    private LogUtility mLogUtility;

    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = Mockito.mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.RADIO_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        MockitoAnnotations.initMocks(this);

        //Fix for stub issue in RadioFrameworkListener.
        PowerMockito.mockStatic(RadioFrameworkListener.class);
        when(RadioFrameworkListener.getInstance()).thenReturn(mRadioFrameworkListener);
        suppress(MemberMatcher.constructor(RadioFrameworkListener.class));

        //Fix for stub issue in RadioFrameworkDiagEngListener
        PowerMockito.mockStatic(RadioFrameworkDiagEngListener.class);
        when(RadioFrameworkDiagEngListener.getInstance()).thenReturn(mRadioFrameworkDiagEngListener);
        suppress(MemberMatcher.constructor(RadioFrameworkDiagEngListener.class));

        PowerMockito.mockStatic(RadioObjectConverter.class);
        when(RadioObjectConverter.getInstance()).thenReturn(mock(RadioObjectConverter.class));

        PowerMockito.mockStatic(RadioServiceManager.class);
        mRadioServiceManager = PowerMockito.mock(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        PowerMockito.whenNew(ExternalInputKeyEventListener.class)
                .withArguments(any(ExternalInputKeyServiceHandler.class), any(ExternalInputKeyServiceManager.class))
                .thenReturn(mExternalInputKeyEventListener);
        when(mExternalInputKeyEventListener.getExtInputKeyServiceListener()).thenReturn(mExtRadioInputKeyServiceListener);
        when(mExternalInputKeyEventListener.getInfotainmentServiceListener()).thenReturn(mAvailabilityChangeListener);

        PowerMockito.mockStatic(RadioCommonInfo.class);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);

        mExternalInputKeyServiceManager= ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, mExtKeyManager);
        Field fieldContext2 = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExternalInputKeyCallbackList");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext2, mCallbackList);
        Field fieldContext3 = mExternalInputKeyServiceManager.getClass().getDeclaredField("mRadioBandManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext3, mRadioBandManager);


        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(KeyPriorityPair.class);
        PowerMockito.mockStatic(RadioTuner.Callback.class);
        suppress(MemberMatcher.constructor(RadioTuner.Callback.class));
        PowerMockito.mockStatic(RadioInfotainmentStateManager.class);
        RadioInfotainmentStateManager stateManager = mock(RadioInfotainmentStateManager.class);
        PowerMockito.whenNew(RadioInfotainmentStateManager.class).withNoArguments()
                .thenReturn(stateManager);
        PowerMockito.when(RadioInfotainmentStateManager.getInstance())
                .thenReturn(stateManager);
        PowerMockito.whenNew(KeyPriorityPair.class)
                .withNoArguments().thenReturn(mock(KeyPriorityPair.class));
        mCurrentStationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(mCurrentStationInfo);

        PowerMockito.mockStatic(RadioAudioManager.class);
        when(RadioAudioManager.getRadioAudioManagerInstance()).thenReturn(mRadioAudioManager);

        PowerMockito.mockStatic(RadioFrameworkInterface.class);
        when(RadioFrameworkInterface.getInstance()).thenReturn(mRadioFrameworkInterface);

        PowerMockito.mockStatic(VehicleFuncServiceManager.class);
        when(VehicleFuncServiceManager.getInstance()).thenReturn(mVehicleFuncServiceManager);

        PowerMockito.mockStatic(RadioServiceManager.class);
        when(RadioServiceManager.getRadioServiceManagerInstance()).thenReturn(mRadioServiceManager);

        when(mRadioTuner.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(mRadioCommonInfo.getCurrentStationInfo()).thenReturn(mCurrentStationInfo);
        when(mRadioFrameworkInterface.getLinkProgramInformation()).thenReturn(mProgramInfo);
        when(ExternalInputKeyManager.getInstance()).thenReturn(mExtKeyManager);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager", mExtKeyManager);

    }

    /**
     * @brief Method to test ExternalInputServiceManager private constructor.
     */
    @Test
    public void test_createExternalInputServiceManagerInstance() {
        ExternalInputKeyServiceManager externalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        Assert.assertNotNull(externalInputKeyServiceManager);
    }

    /**
     * Method to test onExtendedServiceConnected.
     * @throws RemoteException
     */
    @Test
    public void test_onExtendedServiceConnected() {
        ExtSrvManager extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        mExternalInputKeyServiceManager.onExtendedServiceConnected(extSrvManager);
        verify(extSrvManager, atLeastOnce()).getService(anyString());
    }

    /**
     * Method to test onExtendedServiceDisConnected.
     */
    @Test
    public void test_onExtendedServiceDisConnected() throws Exception {
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        mExternalInputKeyServiceManager.onExtendedServiceDisConnected();
    }

    /**
     * Method to test registerRadioExtKeyInputService.
     */
    @Test
    public void test_registerRadioExtKeyInputService() throws Exception {
        PowerMockito.whenNew(KeyPriorityPair.class)
                .withNoArguments()
                .thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        mExternalInputKeyServiceManager.registerRadioExtKeyInputService();
    }

    /**
     * Method to test registerRadioExtKeyInputService.
     */
    @Test
    public void test_registerRadioExtKeyInputService_Null() throws Exception {
        Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, null);
        mExternalInputKeyServiceManager.registerRadioExtKeyInputService();
        verify(mExtKeyManager,never()).subscribeKeyPress(any(KeyPriorityPair.class),
                any(IExternalInputKeyServiceListener.class));
    }

    /**
     * Method to test unRegisterRadioExtKeyInputService.
     */
    @Test
    public void test_unRegisterRadioExtKeyInputService() {
        mExternalInputKeyServiceManager.unRegisterRadioExtKeyInputService();
        verify(mExtKeyManager,atLeastOnce()).unsubscribeKeyPress(anyInt(), any(IExternalInputKeyServiceListener.class));
    }

    /**
     * Method to test unRegisterRadioExtKeyInputService.
     */
    @Test
    public void test_unRegisterRadioExtKeyInputService_Null()throws NoSuchFieldException {
        Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, null);
        mExternalInputKeyServiceManager.unRegisterRadioExtKeyInputService();
        verify(mExtKeyManager,never()).unsubscribeKeyPress(anyInt(), any(IExternalInputKeyServiceListener.class));
    }

    /**
     * @brief Method to test register the ExternalInputService callback in MediaHMI.
     */
    @Test
    public void test_registerAsyncExternalInputKeyCallBack() {
        mExternalInputKeyServiceManager
                .registerAsyncExternalInputKeyCallBack(mExternalInputKeyCallback);
        verify(mCallbackList, atLeastOnce()).register(mExternalInputKeyCallback);
    }

    /**
     * @brief Method to test unregister the ExternalInputService callback in MediaHMI.
     */
    @Test
    public void test_unregisterAsyncExternalInputKeyCallBack() {
        mExternalInputKeyServiceManager
                .unregisterAsyncExternalInputKeyCallBack(mExternalInputKeyCallback);
        verify(mCallbackList, atLeastOnce()).unregister(mExternalInputKeyCallback);
    }

    /**
     * @brief Method to test unregister the ExternalInputService callback in MediaHMI.
     */
    @Test
    public void test_unregisterAsyncExternalInputKeyCallBackNull() {
        mExternalInputKeyServiceManager.unregisterAsyncExternalInputKeyCallBack(null);
        verify(mCallbackList, atLeastOnce()).kill();
    }

    /**
     * @brief Method to test begin broadcast call with mBroadCastConnection as false.
     */
    @Test
    public void test_beginBroadcastFalse() {
        mExternalInputKeyServiceManager.beginBroadcast();
        verify(mCallbackList, atLeastOnce()).beginBroadcast();
    }

    /**
     * @brief Method to test begin broadcast call with mBroadCastConnection as true.
     */
    @Test
    public void test_beginBroadcastTrue() {
        try {
            Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mBroadCastConnection");
            FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, true);
        } catch (NoSuchFieldException exception) {
            TraceLog.exceptionLog("InstantiationException: ", exception);
        }
        mExternalInputKeyServiceManager.beginBroadcast();
        verify(mCallbackList, never()).beginBroadcast();
    }

    /**
     * @brief Method to test finish broadcast with mBroadCastConnection when true.
     */
    @Test
    public void test_finishBroadcastTrue() {
        try {
            Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mBroadCastConnection");
            FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, true);
        } catch (NoSuchFieldException exception) {
            TraceLog.exceptionLog("InstantiationException: ", exception);
        }
        mExternalInputKeyServiceManager.finishBroadcast();
        verify(mCallbackList, atLeastOnce()).finishBroadcast();
    }




    /**
     * @brief Method to test finish broadcast with mBroadCastConnection when false.
     */
    @Test
    public void test_finishBroadcastFalse() {
        mExternalInputKeyServiceManager.finishBroadcast();
    }

    /**
     * @brief Method to test isRadioSeeking().
     */
    @Test
    public void test_isRadioSeeking() {
        mExternalInputKeyServiceManager.isRadioSeeking();
        verify(mRadioCommonInfo, atLeastOnce()).getSeekProgress();
    }

    /**
     * @brief Method to test cancelSeek().
     */
    @Test
    public void test_cancelSeek() {
        mExternalInputKeyServiceManager.cancelSeek();
        verify(mRadioBandManager,atLeastOnce()).cancelSeek();
    }

    /**
     * @brief Method to test stopSeek().
     */
    @Test
    public void test_stopSeek() {
        mExternalInputKeyServiceManager.stopSeek();
        verify(mRadioBandManager,atLeastOnce()).stopSeek();
    }

    /**
     * @brief Method to test onTuneKnobScrollRight().
     */
    @Test
    public void test_onTuneKnobScrollRight() throws Exception {
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        when(RadioCommonInfo.getInstance().getBandMode()).thenReturn(1003);
        mExternalInputKeyServiceManager.onTuneKnobScrollRight(RadioConstants.AM_STEP_SIZE);

    }

    /**
     * @brief Method to test onTuneKnobScrollRight_linking().
     */
    @Test
    public void test_onTuneKnobScrollRight_linking() throws  Exception {
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        when(RadioCommonInfo.getInstance().isServiceLink()).thenReturn(true);
        when(RadioFrameworkInterface.getInstance().getLinkProgramInformation().getBand()).thenReturn(1003);
        mExternalInputKeyServiceManager.onTuneKnobScrollRight(RadioConstants.AM_STEP_SIZE);
    }


    /**
     * @brief Method to test onTuneKnobScrollRight_linking_else().
     */
    @Test
    public void test_onTuneKnobScrollRight_linking_else() throws  Exception {
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        when(RadioCommonInfo.getInstance().isServiceLink()).thenReturn(true);
        when(RadioFrameworkInterface.getInstance().getLinkProgramInformation().getBand()).thenReturn(1);
        mExternalInputKeyServiceManager.onTuneKnobScrollRight(RadioConstants.AM_STEP_SIZE);
    }
    /**
     * @brief Method to test onTuneKnobScrollRight else case.
     */
    @Test
    public void test_onTuneKnobScrollRight_else_case() throws Exception {
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.AM_LOWER_FREQUENCY);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        when(RadioCommonInfo.getInstance().getBandMode()).thenReturn(1005);
        mExternalInputKeyServiceManager.onTuneKnobScrollRight(RadioConstants.AM_STEP_SIZE);

    }

    /**
     * @brief Method to test onTuneKnobScrollLeft().
     */
    @Test
    public void test_onTuneKnobScrollLeft() throws Exception {
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(RadioCommonInfo.getInstance().getBandMode()).thenReturn(1003);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        mExternalInputKeyServiceManager.onTuneKnobScrollLeft(RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test onTuneKnobScrollLeft_linking().
     */
    @Test
    public void test_onTuneKnobScrollLeft_linking() throws Exception {
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(RadioCommonInfo.getInstance().isServiceLink()).thenReturn(true);
        when(RadioFrameworkInterface.getInstance().getLinkProgramInformation().getBand()).thenReturn(1003);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        mExternalInputKeyServiceManager.onTuneKnobScrollLeft(RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test onTuneKnobScrollLeft_linking_else().
     */
    @Test
    public void test_onTuneKnobScrollLeft_linking_else() throws Exception {
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(RadioCommonInfo.getInstance().isServiceLink()).thenReturn(true);
        when(RadioFrameworkInterface.getInstance().getLinkProgramInformation().getBand()).thenReturn(1);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        mExternalInputKeyServiceManager.onTuneKnobScrollLeft(RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test onTuneKnobScrollLeft else case.
     */
    @Test
    public void test_onTuneKnobScrollLeft_else_case() throws Exception {
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mCurrentStationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        StationInfo stationInfo = mock(StationInfo.class);
        when(mRadioBandManager.getCurrentStationInfo()).thenReturn(stationInfo);
        when(RadioCommonInfo.getInstance().getBandMode()).thenReturn(1004);
        when(stationInfo.getFrequency()).thenReturn(RadioConstants.FM_LOWER_FREQUENCY);
        mExternalInputKeyServiceManager.onTuneKnobScrollLeft(RadioConstants.AM_STEP_SIZE);
    }

    /**
     * @brief Method to test onSeekUpPressed().
     */
    @Test
    public void test_onSeekUpPressed() throws Exception {
      PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);

        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1003);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekUpPressed();

    }

    /**
     * @brief Method to test onSeekUpPressed else case.
     */
    @Test
    public void test_onSeekUpPressed_else_case() throws Exception {
      PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);

        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1003);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        when(RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()).thenReturn(false);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekUpPressed();

    }

    /**
     * @brief Method to test onSeekUpPressed else case not dab.
     */
    @Test
    public void test_onSeekUpPressed_else_case_not_DAB() throws Exception {
      PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1005);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        when(RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()).thenReturn(false);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekUpPressed();
    }

    /**
     * @brief Method to test onSeekUpPressed else case FM.
     */
    @Test
    public void test_onSeekUpPressed_else_case_FM() throws Exception {
      PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        when(RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()).thenReturn(false);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekUpPressed();

    }

    /**
     * @brief Method to test onSeekDownPressed().
     */
    @Test
    public void test_onSeekDownPressed() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1003);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekDownPressed();

    }

    /**
     * @brief Method to test onSeekDownPressed is FmLink false.
     */
    @Test
    public void test_onSeekDownPressedIsFmLinkFalse() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(false);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1003);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekDownPressed();
    }


    /**
     * @brief Method to test onSeekDownPressed else case not dab.
     */
    @Test
    public void test_onSeekDownPressed_else_case_not_DAB() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1005);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        when(RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()).thenReturn(false);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekDownPressed();

    }

    /**
     * @brief Method to test onSeekDownPressed else case FM.
     */
    @Test
    public void test_onSeekDownPressed_else_case_FM() throws Exception {
        PowerMockito.mockStatic(RadioMetadata.class);
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioCommonInfo.getInstance()).thenReturn(mRadioCommonInfo);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        when(mRadioCommonInfo.getCurrentStationInfo().isFmLink()).thenReturn(true);
        when(mRadioCommonInfo.getSourceType()).thenReturn(1);
        when(mProgramInfo.getMetadata()).thenReturn(mRadioMetaData);
        when(RadioCommonInfo.getInstance().getCurrentStationInfo().isFmLink()).thenReturn(false);
        Field vehicleModelField = DatabaseManager.class.getDeclaredField("mPtyTable");
        FieldSetter.setField(DatabaseManager.getDatabaseManagerInstance(), vehicleModelField, mPtyTable);
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(1)).thenReturn(mPtyInfo);
        when(mPtyInfo.getGenre()).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME_SHORT)).thenReturn("");
        when(mProgramInfo.getMetadata()
                .getString(RadioMetadata.METADATA_KEY_DAB_COMPONENT_LABEL_NAME)).thenReturn("");
        when(DatabaseManager.getDatabaseManagerInstance()
                .getPtyInfo(mProgramInfo.getPtyCode())).thenReturn(mPtyInfo);
        when(mRadioCommonInfo.getCurrentStationIndex(mStationInfo, RadioConstants.SEEK_UP)).thenReturn(1);
        mExternalInputKeyServiceManager.onSeekDownPressed();
    }

    /**
     * @brief Method to test onSeekUpLongPressed().
     */
    @Test
    public void test_onSeekUpLongPressed() {
        mExternalInputKeyServiceManager.onSeekUpLongPressed();
        verify(mRadioBandManager, atLeastOnce()).tuneScan(RadioConstants.Direction.DIRECTION_UP
                , RadioConstants.SeekMode.SEEK_MODE_NORMAL,false);
    }

    /**
     * @brief Method to test onSeekDownLongPressed().
     */
    @Test
    public void test_onSeekDownLongPressed() {
        mExternalInputKeyServiceManager.onSeekDownLongPressed();
        verify(mRadioBandManager, atLeastOnce()).tuneScan(RadioConstants.Direction.DIRECTION_DOWN
                , RadioConstants.SeekMode.SEEK_MODE_NORMAL,false);
    }

    /**
     * @brief Method to test onSeekDownLongPressReleased().
     */
    @Test
    public void test_onSeekUpLongPressReleased() {
        mExternalInputKeyServiceManager.onSeekUpPressed();

        verify(mRadioBandManager, atLeastOnce()).seek(RadioConstants.Direction.DIRECTION_UP
                , RadioConstants.SeekMode.SEEK_MODE_NORMAL);
    }

    /**
     * @brief Method to test onSeekDownLongPressReleased().
     */
    @Test
    public void test_onSeekDownLongPressReleased() {
        mExternalInputKeyServiceManager.onSeekDownPressed();

        verify(mRadioBandManager, atLeastOnce()).seek(RadioConstants.Direction.DIRECTION_DOWN
                , RadioConstants.SeekMode.SEEK_MODE_NORMAL);
    }

    /**
     * @brief Method to test cancelRequestScanStationList().
     */
    @Test
    public void test_cancelRequestScanStationList() throws Exception {
        PowerMockito.whenNew(RadioServiceManager.class)
                .withNoArguments()
                .thenReturn(mRadioServiceManager);
        when(RadioServiceManager.getRadioServiceManagerInstance().getVehicleModel()).thenReturn(101);
        mExternalInputKeyServiceManager.cancelRequestScanStationList();
    }

    /**
     * @brief Method to test get callback list.
     */
    @Test
    public void test_getCallbackList() {
        assertNotNull(mExternalInputKeyServiceManager.getExternalInputKeyCallbackList());
    }

    /**
     * @brief Method to test test_onRequestScanStationListCancel().
     */
    @Test
    public void test_onRequestScanStationListCancel() {
        mSourceNotifications.onRequestScanStationListCancel();
        verify(mSourceNotifications, atLeastOnce()).onRequestScanStationListCancel();
    }

    /**
     * @brief Method to test unMuteAudio().
     */
    @Test
    public void test_unMuteAudio() {
        Field fieldContext = null;
        try {
            fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mRadioAudioManager");
        } catch (NoSuchFieldException e) {
            e.printStackTrace();
        }
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, mRadioAudioManager);
        when(mRadioAudioManager.requestRadioMuteState()).thenReturn(1);
        mExternalInputKeyServiceManager.unMuteAudio();
        verify(mRadioAudioManager, atLeastOnce()).changeRadioMute(RadioConstants.RadioMuteState.MUTE_OFF);
    }

    @Test
    public void test_setContext() {
        mExternalInputKeyServiceManager.setContext(mContext);
    }


    /**
     * @brief Method called when releasing an object.
     */
    @After
    public void test_releaseObj() {
        mExternalInputKeyServiceManager = null;
    }

    /**
     * @brief Method to test test_cancelTuneScan().
     */
    @Test
    public void test_cancelTuneScan() {
        mExternalInputKeyServiceManager.cancelTuneScan();
        verify(mRadioBandManager,atLeastOnce()).cancelTuneScan();
    }

    /**
     * @brief Method to test stopTuneScan().
     */
    @Test
    public void test_stopTuneScan() {
        mExternalInputKeyServiceManager.stopTuneScan();
        verify(mRadioBandManager,atLeastOnce()).stopTuneScan();
    }

    /**
     * @brief Method to test isRadioFastSeeking().
     */
    @Test
    public void test_isRadioFastSeeking() {
        when(mRadioCommonInfo.getFastSeekProgress()).thenReturn(true);
        boolean result  = mExternalInputKeyServiceManager.isRadioFastSeeking();
        Assert.assertTrue(result);
    }

    /**
     * @brief Method to test notifyKeySensePopupStatus().
     */
    @Test
    public void test_notifyKeySensePopupStatus() {
        mExternalInputKeyServiceManager.notifyKeySensePopupStatus(RadioConstants.ONE_VALUE);
        verify(mRadioBandManager,atLeastOnce()).notifyKeySensePopupStatus(RadioConstants.ONE_VALUE);
    }

    @Test
    public void test_run_Null() throws Exception {
        PowerMockito.mockStatic(RadioServiceManager.class);
        PowerMockito.when(RadioServiceManager.getRadioServiceManagerInstance())
                .thenReturn(mRadioServiceManager);
        PowerMockito.when(mRadioServiceManager.getVehicleModel()).thenReturn(RadioConstants.VehicleLineConfiguration.WL);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mKeyHandler", mHandler);
        mExternalInputKeyServiceManager.registerRadioExtKeyInputService();
        verify(mExtKeyManager,never()).subscribeKeyPress(any(KeyPriorityPair.class),
                    any(IExternalInputKeyServiceListener.class));
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        verify(mHandler, times(8)).post(runnable.capture());
        runnable.getValue().run();
        }


    /**
     * @brief Method to test setSourceNotifications
     */
    @Test
    public void test_setSourceNotifications(){
        try {
            Field stepExprField = mExternalInputKeyServiceManager.getClass().getDeclaredField("mSourceNotifications");
            FieldSetter.setField(mExternalInputKeyServiceManager, stepExprField, mSourceNotifications);
        } catch (Exception e) {
            TraceLog.log(Log.INFO, RadioConstants.TAG, e.getMessage());;
        }
        mExternalInputKeyServiceManager.setSourceNotifications(mSourceNotifications);
    }

}

