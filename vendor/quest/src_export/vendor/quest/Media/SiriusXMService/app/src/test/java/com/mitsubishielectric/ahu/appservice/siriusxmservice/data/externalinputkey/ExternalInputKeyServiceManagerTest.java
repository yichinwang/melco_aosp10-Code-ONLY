/**
 * @file      ExternalInputKeyServiceManagerTest.java
 * @brief     This class contains the Junit test case for ExternalInputKeyServiceManagerTest.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Rahul H
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.externalinputkey;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.IpcSiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmAudioManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmExtendedServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCInt;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmExternalInputKeyCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.PresetList;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.siriusxm.emma.generated.Int;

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
import java.lang.reflect.Method;
import java.time.chrono.MinguoEra;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Junit Test class for ExternalInputKeyServiceManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmCommonInfo.class, LogUtility.class,
        ExtSrvManager.class,ExternalInputKeyManager.class,
        SiriusxmExtendedServiceManager.class, IVehiclePowerServiceListener.class,
        VehicleConfigManager.class, VCInt.class, IpcSiriusxmServiceManager.class,
        ExternalInputKeyServiceManager.class, LogdogCyclic.class, SiriusxmInfotainmentStateManager.class,
        LogUtility.class,
        ExtSrvManager.class,
        ExternalInputKeyManager.class,
        KeyPriorityPair.class,
        SiriusxmAudioManager.class,
        SiriusxmServiceManager.class,})
@PowerMockListener(AnnotationEnabler.class)
public class ExternalInputKeyServiceManagerTest {

    /**
     * Member variable for keeping the instance of ExternalInputKeyServiceManager.
     */
    @Mock
    private static ExternalInputKeyServiceManager mExternalInputKeyServiceManager;

    /**
     * Member variable for keeping the instance of ISiriusxmExternalInputKeyCallback.
     */
    @Mock
    private ISiriusxmExternalInputKeyCallback mSiriusxmExternalInputKeyCallback;

    /**
     * Member variable for keeping the instance of Context.
     */
    @Mock
    private Context mContext;

    /**
     * Member variable for keeping the instance of ServiceConnection
     */
    @Mock
    private ServiceConnection mImsConnection;

    /**
     * Variable to store object of ExternalInputKeyManager.
     */
    @Mock
    private ExternalInputKeyManager mExtKeyManager;


    /**
     * Member variable for keeping the instance of ServiceConnection
     */
    @Mock
    private ComponentName mComponentName;

    /**
     * Member variable for keeping the instance of IBinder
     */
    @Mock
    private IBinder mIBinder;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the instance of ExtSrvManager.
     */
    @Mock
    ExtSrvManager mExtSrvManager;

    /**
     * Member variable for keeping the instance of SiriusxmServiceManager.
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the instance of SiriusxmAudioManager.
     */
    @Mock
    SiriusxmAudioManager mSiriusxmAudioManager;

    /**
     * Member variable for keeping the instance of VehicleFuncServiceManager
     */
    @Mock
    private IpcSiriusxmServiceManager mIpcSiriusxmServiceManager;

    /**
     * Member variable for keeping the instance of VehicleConfigManager.
     */
    @Mock
    VehicleConfigManager vehicleConfigManager;

    /**
     * Member variable for keeping an int value of vehicleModel.
     */
    @Mock
    VCInt vehicleModel;

    /**
     * Member variable for keeping the instance of KeyPriorityPair.
     */
    @Mock
    private KeyPriorityPair mKeyPriorityPair;

    /**
     * Member variable for keeping the instance of Handler.
     */
    @Mock
    private Handler mHandler;


    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private final RemoteCallbackList<ISiriusxmExternalInputKeyCallback> mExternalInputKeyCallbackList
            = new RemoteCallbackList<>();

    /**
     * Member variable for keeping array of callback listeners.
     */
    @Mock
    private RemoteCallbackList<ISiriusxmExternalInputKeyCallback> mCallbackList;


    /**
     * Member variable for keeping the instance of SiriusxmCommonInfo
     */
    @Mock
    private SiriusxmCommonInfo mSiriusxmCommonInfo;

    /**
     * Member variable for keeping the instance of ExternalInputKeyEventListener.
     */
    @Mock
    private ExternalInputKeyEventListener mExternalInputKeyEventListener;

    /**
     * Variable to store object of IExternalInputKeyServiceListener.
     */
    @Mock
    private IExternalInputKeyServiceListener mExtSiriusInputKeyServiceListener;


    /**
     * Member variable for keeping the instance of IAvailabilityChangeListener.
     */
    @Mock
    private IAvailabilityChangeListener mAvailabilityChangeListener;


    /**
     * Member variable for keeping the instance of RadioCommonInfo.
     */
    @Mock
    private SiriusxmCommonInfo msiriusxmCommonInfo;



    /**
     * Member variable for keeping the instance of StationInfo.
     */
    private StationInfo mCurrentStationInfo;


    IBinder externalInputBinder;

    /**
     * Member variable for keeping the instance of ExternalInputKeyManager
     */
    @Mock
    ExternalInputKeyManager mExternalInputKeyManager;

    /**
     * @brief Method to set up for testing
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        mExtSrvManager = mock(ExtSrvManager.class);
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        mExternalInputKeyManager = mock(ExternalInputKeyManager.class);
        TestUtils.setFieldValue("mExtKeyManager", mExternalInputKeyServiceManager, mExternalInputKeyManager);
        PowerMockito.when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        PowerMockito.mockStatic(IpcSiriusxmServiceManager.class);
        Mockito.when(IpcSiriusxmServiceManager.getInstance()).thenReturn(mIpcSiriusxmServiceManager);

        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        mSiriusxmServiceManager = PowerMockito.mock(SiriusxmServiceManager.class);
        Mockito.when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);

        PowerMockito.whenNew(ExternalInputKeyEventListener.class)
                .withArguments(any(ExternalInputKeyServiceHandler.class), any(ExternalInputKeyServiceManager.class))
                .thenReturn(mExternalInputKeyEventListener);
        Mockito.when(mExternalInputKeyEventListener.getExtInputKeyServiceListener()).thenReturn(mExtSiriusInputKeyServiceListener);
        Mockito.when(mExternalInputKeyEventListener.getInfotainmentServiceListener()).thenReturn(mAvailabilityChangeListener);

        PowerMockito.mockStatic(SiriusxmCommonInfo.class);
        Mockito.when(SiriusxmCommonInfo.getInstance()).thenReturn(mSiriusxmCommonInfo);

        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();

        Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, mExtKeyManager);
        Field fieldContext2 = mExternalInputKeyServiceManager.getClass().getDeclaredField("mSiriusxmExternalInputKeyCallbackList");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext2, mCallbackList);


        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(KeyPriorityPair.class);
        PowerMockito.mockStatic(SiriusxmInfotainmentStateManager.class);
        SiriusxmInfotainmentStateManager stateManager = mock(SiriusxmInfotainmentStateManager.class);
        PowerMockito.whenNew(SiriusxmInfotainmentStateManager.class).withNoArguments()
                .thenReturn(stateManager);
        PowerMockito.when(SiriusxmInfotainmentStateManager.getInstance())
                .thenReturn(stateManager);
        PowerMockito.whenNew(KeyPriorityPair.class)
                .withNoArguments().thenReturn(mock(KeyPriorityPair.class));
        mCurrentStationInfo = mock(StationInfo.class);

        PowerMockito.mockStatic(SiriusxmAudioManager.class);
        Mockito.when(SiriusxmAudioManager.getSiriusxmAudioManagerInstance()).thenReturn(mSiriusxmAudioManager);

        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        Mockito.when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        Mockito.when(ExternalInputKeyManager.getInstance()).thenReturn(mExtKeyManager);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mExtKeyManager", mExtKeyManager);

    }

    /**
     * @brief Method to test setContext.
     */
    @Test
    public void testSetContext() {
        mExternalInputKeyServiceManager.setContext(mContext);
    }

    /**
     * @brief Method to test unMuteAudio.
     */
    @Test
    public void testUnmuteAudio() {
        Mockito.when(mSiriusxmAudioManager.requestSiriusXmMuteState()).thenReturn(1);
        mExternalInputKeyServiceManager.unMuteAudio();
        verify(mSiriusxmAudioManager, atLeastOnce()).changeSiriusXmMute(SiriusxmConstants.SiriusXmMuteState.MUTE_OFF);
    }

    /**
     * @brief Method to test isLeftRightKeySupported.
     */
    @Test
    public void testisLeftRightKeySupported() throws Exception {
        Method method = ExternalInputKeyServiceManager.class.getDeclaredMethod("isLeftRightKeySupported");
        method.setAccessible(true);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        mExternalInputKeyServiceManager = ExternalInputKeyServiceManager.getInstance();
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        vehicleModel.value = SiriusxmConstants.VehicleLineConfiguration.COMPASS_M6;
        PowerMockito.whenNew(VCInt.class).withNoArguments().thenReturn(vehicleModel);
        method.invoke(mExternalInputKeyServiceManager);
    }

    /**
     * @brief Method to test ExternalInputServiceManager private constructor.
     */
    @Test
    public void test_createExternalInputServiceManagerInstance() {
        try {
            ExternalInputKeyServiceManager.class.newInstance();
        } catch (InstantiationException exception) {
            TraceLog.exceptionLog("InstantiationException: ", exception);
        } catch (IllegalAccessException exception) {
            TraceLog.exceptionLog("IllegalAccessException: ", exception);
        }
    }

    /**
     * Method to test Service Connected in ExternalInputKeyServiceManager
     * @throws RemoteException
     */
    @Test
    public void test_serviceConnected() throws RemoteException {
        ExtSrvManager extSrvManager = PowerMockito.mock(ExtSrvManager.class);
        mExternalInputKeyServiceManager.onExtendedServiceConnected(extSrvManager);
        verify(extSrvManager, atLeastOnce()).getService(anyString());
    }

    /**
     * Method to test Service Disconnected in ExternalInputKeyServiceManager
     * @throws RemoteException
     */
    @Test
    public void test_serviceDisconnected() throws Exception {
        PowerMockito.whenNew(SiriusxmServiceManager.class)
                .withNoArguments()
                .thenReturn(mSiriusxmServiceManager);
        Mockito.when(SiriusxmServiceManager.getInstance().getVehicleModel()).thenReturn(101);
        mExternalInputKeyServiceManager.onExtendedServiceDisConnected();
    }

    @Test
    public void test_setExternalInputKeyServiceBinder() throws Exception {
        mExternalInputKeyServiceManager.setExternalInputKeyServiceBinder(externalInputBinder);
    }

    /**
     * @brief Method to test register the ExternalInputService callback in MediaHMI.
     */
    @Test
    public void test_registerAsyncExternalInputKeyCallBack() {
        mExternalInputKeyServiceManager
                .registerAsyncExternalInputKeyCallBack(mSiriusxmExternalInputKeyCallback);
        verify(mCallbackList, atLeastOnce()).register(mSiriusxmExternalInputKeyCallback);
    }

    /**
     * @brief Method to test unregister the ExternalInputService callback in MediaHMI.
     */
    @Test
    public void test_unregisterAsyncExternalInputKeyCallBack() {
        mExternalInputKeyServiceManager
                .unregisterAsyncExternalInputKeyCallBack(mSiriusxmExternalInputKeyCallback);
        verify(mCallbackList, atLeastOnce()).unregister(mSiriusxmExternalInputKeyCallback);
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
     * Method to test registerRadioExtKeyInputService.
     */
    @Test
    public void test_registerSiriusExtKeyInputService() throws Exception {
        PowerMockito.whenNew(KeyPriorityPair.class)
                .withNoArguments()
                .thenReturn(mKeyPriorityPair);
        PowerMockito.whenNew(SiriusxmServiceManager.class)
                .withNoArguments()
                .thenReturn(mSiriusxmServiceManager);
        Mockito.when(SiriusxmServiceManager.getInstance().getVehicleModel()).thenReturn(101);
        mExternalInputKeyServiceManager.registerSiriusExtKeyInputService();
    }

    /**
     * Method to test registerRadioExtKeyInputService.
     */
    @Test
    public void test_registerSiriusExtKeyInputService_Null() throws Exception {
        Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, null);
        mExternalInputKeyServiceManager.registerSiriusExtKeyInputService();
        verify(mExtKeyManager, never()).subscribeKeyPress(any(KeyPriorityPair.class),
                any(IExternalInputKeyServiceListener.class));
    }

    /**
     * Method to test unRegisterRadioExtKeyInputService.
     */
    @Test
    public void test_unRegisterSiriusExtKeyInputService() {
        mExternalInputKeyServiceManager.unRegisterSiriusExtKeyInputService();
        verify(mExtKeyManager, atLeastOnce()).unsubscribeKeyPress(anyInt(), any(IExternalInputKeyServiceListener.class));
    }


    /**
     * Method to test unRegisterRadioExtKeyInputService.
     */
    @Test
    public void test_unRegisterSiriusExtKeyInputService_Null() throws NoSuchFieldException {
        Field fieldContext = mExternalInputKeyServiceManager.getClass().getDeclaredField("mExtKeyManager");
        FieldSetter.setField(mExternalInputKeyServiceManager, fieldContext, null);
        mExternalInputKeyServiceManager.unRegisterSiriusExtKeyInputService();
        verify(mExtKeyManager, never()).unsubscribeKeyPress(anyInt(), any(IExternalInputKeyServiceListener.class));
    }

    /**
     * @brief Method to test getExternalInputKeyCallbackList.
     */
    @Test
    public void test_getExternalInputKeyCallbackList() {
        mExternalInputKeyServiceManager.getExternalInputKeyCallbackList();
    }

    /**
     * @brief Method to test getIExtendedServiceNotifications.
     */
    @Test
    public void test_getIExtendedServiceNotifications() {
        mExternalInputKeyServiceManager.getIExtendedServiceNotifications();
    }

    /**
     * @brief Method to test onSeekDownPressed().
     */
    @Test
    public void test_onSeekUpPressed() {
        mExternalInputKeyServiceManager.onSeekUpPressed();
    }

    /**
     * @brief Method to test unregister the unregisterAsyncExternalInputKey callback in MediaHMI.
     */
    @Test
    public void test_unregisterAsyncExternalInputKeyCallBack_else() {
        mExternalInputKeyServiceManager
                .unregisterAsyncExternalInputKeyCallBack(null);
        verify(mCallbackList, times(0))
                .unregister(mSiriusxmExternalInputKeyCallback);
    }


    /**
     * @brief Method to test onSeekDownPressed().
     */
    @Test
    public void test_onSeekDownPressed() {
        mExternalInputKeyServiceManager.onSeekDownPressed();
    }

    /**
     * @brief Method to test begin broadcast call with mBroadCastConnection as false.
     */
    @Test
    public void test_beginBroadcastFalse() {
        try {
            ExternalInputKeyServiceManager externalInputKeyServiceManager =
                    ExternalInputKeyServiceManager.getInstance();
            Field privateBooleanField = ExternalInputKeyServiceManager.class.
                    getDeclaredField("mBroadCastConnection");
            privateBooleanField.setAccessible(true);
            try {
                privateBooleanField.set(externalInputKeyServiceManager, true);
            } catch (IllegalAccessException exception) {
                TraceLog.exceptionLog("IllegalAccessException: ", exception);
            }
        } catch (NoSuchFieldException exception) {
            TraceLog.exceptionLog("InstantiationException: ", exception);
        }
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
        try {
            Field privateBooleanField = ExternalInputKeyServiceManager.class.
                    getDeclaredField("mBroadCastConnection");
            privateBooleanField.setAccessible(true);
            try {
                privateBooleanField.set(mExternalInputKeyServiceManager, false);
            } catch (IllegalAccessException exception) {
                TraceLog.exceptionLog("IllegalAccessException: ", exception);
            }
        } catch (NoSuchFieldException exception) {
            TraceLog.exceptionLog("InstantiationException: ", exception);
        }
        mExternalInputKeyServiceManager.finishBroadcast();
    }

    /**
     * @brief Method to test onTuneKnobScrollRight().
     */
    @Test
    public void test_onTuneKnobScrollRight() throws Exception {
        mExternalInputKeyServiceManager.onTuneKnobScrollRight(1);
    }

    /**
     * @brief Method to test onSeekUpPressed().
     */
    @Test
    public void test_onTuneKnobScrollLeft() throws Exception {
        mExternalInputKeyServiceManager.onTuneKnobScrollLeft(1);
    }

    /**
     * @brief Method to test onSeekDownPressed().
     */
    @Test
    public void test_run_Null() throws Exception {
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.when(SiriusxmServiceManager.getInstance())
                .thenReturn(mSiriusxmServiceManager);
        Whitebox.setInternalState(mExternalInputKeyServiceManager, "mKeyHandler", mHandler);
        mExternalInputKeyServiceManager.registerSiriusExtKeyInputService();
        verify(mExtKeyManager,never()).subscribeKeyPress(any(KeyPriorityPair.class),
                any(IExternalInputKeyServiceListener.class));
        ArgumentCaptor<Runnable> runnable = ArgumentCaptor.forClass(Runnable.class);
        verify(mHandler, times(6)).post(runnable.capture());
        runnable.getValue().run();
    }

    /**
     * @brief Method to test setExternalInputKeyServiceBinder().
     */
    @Test
    public void testSetExternalInputKeyServiceBinder() {
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        ExternalInputKeyManager.setBinder(mIBinder);
        mExternalInputKeyServiceManager.setExternalInputKeyServiceBinder(mIBinder);
    }

    /**
     * @brief Method to test onExtendedServiceDisConnected().
     */
    @Test
    public void testonExtendedServiceDisConnected() {
        mExternalInputKeyServiceManager.onExtendedServiceDisConnected();
    }

    /**
     * @brief Method to test OnExtendedServiceConnected.
     */
    @Test
    public void testOnExtendedServiceConnected() {
        mExternalInputKeyServiceManager.onExtendedServiceConnected(mExtSrvManager);

    }

}