/**
 * @file       PhoneInfotainmentStateManagerTest.java
 * @brief      Test class for PhoneInfotainmentStateManager
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Sumesh S S
 */
package com.mitsubishielectric.ahu.appservice.phoneservice.data;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAudioModeChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemPowerOffStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.CallStateManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.callmanager.PhoneAudioManager;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceUtilities;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.recents.RecentCallsManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.hamcrest.core.Is;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @brief This class includes JUNIT testcase for PhoneInfotainmentStateManager
 *         and all its related methods
 */

public class PhoneInfotainmentStateManagerTest {
    /**
     * Instance of the IPhoneServiceManager
     */
    @Mock
    IPhoneServiceManager mPhoneServiceManager;

    /**
     * Instance of the LogUtility
     */
    @Mock
    LogUtility sLogerInstance;
    //Field mSystemState of type ESystemState - was not mocked since Mockito doesn't mock enums
    /**
     * Instance of the Context
     */
    @Mock
    Context mContext;
    /**
     * Instance of the IInfotainmentStateManagerService
     */
    @Mock
    IInfotainmentStateManagerService mInfotainmentStateManagerService;
    /**
     * Instance of the PhoneServiceUtilities
     */
    @Mock
    PhoneServiceUtilities mPhoneServiceUtilities;
    /**
     * Instance of the PhoneInfotainmentServiceConnection
     */
    @Mock
    PhoneInfotainmentStateManager.PhoneInfotainmentServiceConnection mServiceConnection;
    /**
     * Instance of the IAudioStateListener
     */
    @Mock
    IAudioStateListener mAudioStateListener;
    /**
     * Instance of the PhoneInfotainmentStateManager
     */
    PhoneInfotainmentStateManager mPhoneInfotainmentStateManager;

    /**
     * @brief Private Method used to initialize the data members in PhoneInfotainmentStateManager class
     * @param   fieldName : name of the data member
     * @param   value : value of the data member
     */
    private void setPrivateField(String fieldName,Object value) throws Exception{
        Field privateField = mPhoneInfotainmentStateManager.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(mPhoneInfotainmentStateManager, value);
    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        mPhoneInfotainmentStateManager=PhoneInfotainmentStateManager.getInstance(mContext);
        setPrivateField("mInfotainmentStateManagerService",mInfotainmentStateManagerService);
        mPhoneServiceManager = mock(IPhoneServiceManager.class);

    }
    /**
     * @brief Testcase for getInstance
     */
    @Test
    public void test_getInstance() throws Exception {
        PhoneInfotainmentStateManager result = PhoneInfotainmentStateManager.getInstance(null);
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Testcase for bindInfotainmentService
     */
    @Test
    public void test_bindInfotainmentService() throws Exception {
        Field field = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mContext");
        field.setAccessible(true);
        field.set(mPhoneInfotainmentStateManager, null);
        Method method = mPhoneInfotainmentStateManager.getClass().getDeclaredMethod("bindInfotainmentService");
        method.setAccessible(true);
        method.invoke(mPhoneInfotainmentStateManager);
    }

    /**
     * @brief Testcase for setPhoneCallStateToIsm with EPhoneCallState instance null
     */
    @Test
    public void test_setPhoneCallStateToIsm_withEPhoneCallStatenull() throws Exception {
        mPhoneInfotainmentStateManager.setPhoneCallStateToIsm(null,true);
    }

    /**
     * @brief Testcase for setPhoneCallStateToIsm active EphoneCallState instance
     */
    @Test
    public void test_setPhoneCallStateToIsm_activeCallState() throws Exception {
        Field field = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mIsScreenOn");
        field.setAccessible(true);
        field.set(mPhoneInfotainmentStateManager, false);
        mPhoneInfotainmentStateManager.setPhoneCallStateToIsm(EPhoneCallState.ACTIVE, false);
    }

    /**
     * @brief Testcase for setPhoneCallStateToIsm with mPhoneServiceManager not null.
     */
    @Test
    public void test_setPhoneCallStateToIsm_withPhoneServiceManager() throws Exception {
        Field field = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mIsScreenOn");
        field.setAccessible(true);
        field.set(mPhoneInfotainmentStateManager, false);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        when(mPhoneServiceManager.isAnyProjectionActive()).thenReturn(true);
        mPhoneInfotainmentStateManager.setPhoneCallStateToIsm(EPhoneCallState.ACTIVE, false);
    }

    /**
     * @brief Testcase for setPhoneCallStateToIsm not active EphoneCallState instance
     */
    @Test
    public void test_setPhoneCallStateToIsm_notActiveCallState() throws Exception {
        Field fieldScreenOn = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mIsScreenOn");
        fieldScreenOn.setAccessible(true);
        fieldScreenOn.set(mPhoneInfotainmentStateManager, false);
        Field fieldScreenOff =  mPhoneInfotainmentStateManager.getClass().getDeclaredField("mScreenOffAfterCallEnd");
        fieldScreenOff.setAccessible(true);
        fieldScreenOff.set(mPhoneInfotainmentStateManager, true);
        mPhoneInfotainmentStateManager.setPhoneCallStateToIsm(EPhoneCallState.NOT_ACTIVE, false);
    }

    /**
     * @brief Testcase for setPhoneCallStateToIsm with unknown EphoneCallState instance.
     */
    @Test
    public void test_setPhoneCallStateToIsm_unknownCallState() throws Exception {
        mPhoneInfotainmentStateManager.setPhoneCallStateToIsm(EPhoneCallState.UNKNOWN, false);
    }

    /**
     * @brief Testcase for setPhoneDisplayStateToIsm
     */
    @Test
    public void test_setPhoneDisplayStateToIsm() throws Exception {
        mPhoneInfotainmentStateManager.setPhoneDisplayStateToIsm(EPhoneDisplayState.HIDE);
    }

    /**
     * @brief Testcase for setPhoneDisplayStateToIsm with display state same as that of
     * last updated phone display state.
     */
    @Test
    public void test_setPhoneDisplayStateToIsm_displayStateSameAsLastUpdated() throws Exception {
        setPrivateField("mLastUpdatedPhoneDisplayState", EPhoneDisplayState.SHOW);
        mPhoneInfotainmentStateManager.setPhoneDisplayStateToIsm(EPhoneDisplayState.SHOW);
    }

    /**
     * @brief Testcase for setPhoneDisplayStateToIsm with mPhoneServiceManager not null.
     *
     */
    @Test
    public void test_setPhoneDisplayStateToIsm_withPhoneServiceManager() throws Exception {
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        when(mPhoneServiceManager.isAnyProjectionActive()).thenReturn(true);
        setPrivateField("mLastUpdatedPhoneDisplayState", EPhoneDisplayState.SHOW);
        mPhoneInfotainmentStateManager.setPhoneDisplayStateToIsm(EPhoneDisplayState.SHOW);
    }

    /**
     * @brief Testcase for setPhoneDisplayStateToIsm with object of EPhoneDisplayState null
     */
    @Test
    public void test_setPhoneDisplayStateToIsm_withEPhoneDisplayStatenull() throws Exception {
        mPhoneInfotainmentStateManager.setPhoneDisplayStateToIsm(null);
    }

    /**
     * @brief Testcase for setSystemPowerOffStateChange
     */
    @Test
    public void test_setSystemPowerOffStateChange() throws Exception {
        mPhoneInfotainmentStateManager.setSystemPowerOffStateChange(EPowerOffState.NOT_POWER_OFF);
    }

    /**
     * @brief Testcase for setSystemPowerOffStateChange with object of EPowerOffState object null
     */
    @Test
    public void test_setSystemPowerOffStateChange_withEPowerOffStatenull() throws Exception {
        mPhoneInfotainmentStateManager.setSystemPowerOffStateChange(null);
    }

    /**
     * @brief Testcase for subscribeToSystemPowerOffState
     */
    @Test
    public void test_subscribeToSystemPowerOffState() throws Exception {
        ISystemPowerOffStateListener iSystemPowerOffStateListener=mock(ISystemPowerOffStateListener.class);
        mPhoneInfotainmentStateManager.subscribeToSystemPowerOffState(iSystemPowerOffStateListener);
    }

    /**
     * @brief Testcase for subscribeToSystemPowerOffState with object of ISystemPowerOffStateListener null
     */
    @Test
    public void test_subscribeToSystemPowerOffState_withISystemPowerOffStateListenerInstancenull() throws Exception {
        mPhoneInfotainmentStateManager.subscribeToSystemPowerOffState(null);
    }

    /**
     * @brief Testcase for UnSubscribeToSystemPowerOffState
     */
    @Test
    public void test_unSubscribeToSystemPowerOffState() throws Exception {
        ISystemPowerOffStateListener iSystemPowerOffStateListener=mock(ISystemPowerOffStateListener.class);
        mPhoneInfotainmentStateManager.unSubscribeToSystemPowerOffState(iSystemPowerOffStateListener);
    }

    /**
     * @brief Testcase for UnSubscribeToSystemPowerOffState with object of ISystemPowerOffStateListener null
     */
    @Test
    public void test_unSubscribeToSystemPowerOffState_withISystemPowerOffStateListenerInstancenull() throws Exception {
        mPhoneInfotainmentStateManager.unSubscribeToSystemPowerOffState(null);
    }

    /**
     * @brief Testcase for subscribeToSystemStateListener
     */
    @Test
    public void test_subscribeToSystemStateListener() throws Exception {
        ISystemStateListener iSystemStateListener=mock(ISystemStateListener.class);
        mPhoneInfotainmentStateManager.subscribeToSystemStateListener(iSystemStateListener);
    }

    /**
     * @brief Testcase for subscribeToSystemStateListener with ISystemStateListener instance null
     */
    @Test
    public void test_subscribeToSystemStateListener_withISystemStateListenerInstancenull() throws Exception {
        mPhoneInfotainmentStateManager.subscribeToSystemStateListener(null);
    }

    /**
     * @brief Testcase for UnSubscribeToSystemStateListener
     */
    @Test
    public void test_unSubscribeToSystemStateListener() throws Exception {
        ISystemStateListener iSystemStateListener=mock(ISystemStateListener.class);
        mPhoneInfotainmentStateManager.unSubscribeToSystemStateListener(iSystemStateListener);
    }

    /**
     * @brief Testcase for UnSubscribeToSystemStateListener with ISystemStateListener instance null
     */
    @Test
    public void test_unSubscribeToSystemStateListener_withISystemStateListenerInstancenull() throws Exception {
        mPhoneInfotainmentStateManager.unSubscribeToSystemStateListener(null);
    }

    /**
     * @brief Testcase for getCurrentSystemState
     */
    @Test
    public void test_getCurrentSystemState() throws Exception {
        ESystemState systemState = null;
        Field field = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mSystemState");
        field.setAccessible(true);
        field.set(mPhoneInfotainmentStateManager, systemState);
        Assert.assertNull(mPhoneInfotainmentStateManager.getCurrentSystemState());
    }

    /**
     * @brief Testcase for getCurrentSystemState with Instance of ESystemState not null
     */
    @Test
    public void test_getCurrentSystemState_withESystemStateInstanceNotNull() throws Exception {
        ESystemState systemState = ESystemState.SLEEP;
        Field field = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mSystemState");
        field.setAccessible(true);
        field.set(mPhoneInfotainmentStateManager, systemState);
        Assert.assertNotNull(mPhoneInfotainmentStateManager.getCurrentSystemState());
    }

    /**
     * @brief Testcase for getCurrentScreenStatus
     */
    @Test
    public void test_getCurrentScreenStatus() throws Exception {
        boolean result = mPhoneInfotainmentStateManager.getCurrentScreenStatus();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Testcase for isAudioModeEnabled
     */
    @Test
    public void test_isAudioModeEnabled() throws Exception {
        setPrivateField("mIsAudioModeEnabled",true);
        boolean result = mPhoneInfotainmentStateManager.isAudioModeEnabled();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Testcase for setAudioStateListener
     */
    @Test
    public void test_setAudioStateListener() throws Exception {
        mPhoneInfotainmentStateManager.setAudioStateListener(mAudioStateListener);
    }

    /**
     * @brief Testcase for setPhoneServiceManager
     */
    @Test
    public void test_setPhoneServiceManager() throws Exception {
        mPhoneInfotainmentStateManager.setPhoneServiceManager(mPhoneServiceManager);
    }

    /**
     * @brief Private method to create Object for  InnerClass of PhoneInfotainmentStateManager
     */
    private Object createInnerClassobject(String innerClassName) throws Exception
    {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneInfotainmentStateManager$"+innerClassName);
        Constructor<?> constructor = innerClass.getDeclaredConstructor(PhoneInfotainmentStateManager.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mPhoneInfotainmentStateManager);
    }

    /**
     * @brief Testcase for test doInBackground method
     */
    @Test
    public void test_onSystemPowerOffStateChange() throws Exception {
        Object systemPowerOffStateListener=createInnerClassobject("SystemPowerOffStateListener");
        Method privateMethod = null;

        privateMethod = systemPowerOffStateListener.getClass().getDeclaredMethod("onSystemPowerOffStateChange", ESystemPowerOffState.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(systemPowerOffStateListener,ESystemPowerOffState.BLOCKED);
    }

    /**
     * @brief Testcase for test doInBackground method with ESystemPowerOffState instance value 1
     */
    @Test
    public void test_onSystemPowerOffStateChange_withESystemPowerOffStateOne() throws Exception {
        Object systemPowerOffStateListener=createInnerClassobject("SystemPowerOffStateListener");
        Method privateMethod = null;

        privateMethod = systemPowerOffStateListener.getClass().getDeclaredMethod("onSystemPowerOffStateChange", ESystemPowerOffState.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(systemPowerOffStateListener,ESystemPowerOffState.NOT_BLOCKED);
    }

    /**
     * @brief Testcase for test doInBackground method
     */
    @Test
    public void test_broadcastPowerOffEvent() throws Exception {
        Object systemPowerOffStateListener=createInnerClassobject("SystemPowerOffStateListener");
        Method privateMethod = null;

        privateMethod = systemPowerOffStateListener.getClass().getDeclaredMethod("broadcastPowerOffEvent", int.class);
        privateMethod.setAccessible(true);

        Field field = PhoneInfotainmentStateManager.class.getDeclaredField("mPhoneServiceUtilities");
        field.setAccessible(true);
        field.set(mPhoneInfotainmentStateManager, null);

        privateMethod.invoke(systemPowerOffStateListener,1);
    }

    /**
     * @brief Testcase for test onSystemStateChange method
     */
    @Test
    public void test_onSystemStateChange() throws Exception {

        Object systemStateListener=createInnerClassobject("SystemStateListener");
        Method privateMethod = null;

        privateMethod = systemStateListener.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(systemStateListener,ESystemState.FULL);
    }

    /**
     * @brief Testcase for test subscribeToAvailabilityChangeListener method
     */
    @Test
    public void test_subscribeToAvailabilityChangeListener() throws Exception {
        IAvailabilityChangeListener iAvailabilityChangeListener = mock(IAvailabilityChangeListener.class);
        mPhoneInfotainmentStateManager.subscribeToAvailabilityChangeListener(iAvailabilityChangeListener);
    }

    /**
     * @brief Testcase for test subscribeToAvailabilityChangeListener method with object of IAvailabilityChangeListener null
     */
    @Test
    public void test_subscribeToAvailabilityChangeListener_withIAvailabilityChangeListenerObjectnull() throws Exception {
        mPhoneInfotainmentStateManager.subscribeToAvailabilityChangeListener(null);
    }

    /**
     * @brief Testcase for test subscribeToAudioModeChangeListener method
     */
    @Test
    public void test_subscribeToAudioModeChangeListener() throws Exception {
        IAudioModeChangeListener iAudioModeChangeListener = mock(IAudioModeChangeListener.class);
        mPhoneInfotainmentStateManager.subscribeToAudioModeChangeListener(iAudioModeChangeListener);
    }

    /**
     * @brief Testcase for test subscribeToAudioModeChangeListener method with object of IAudioModeChangeListener null
     */
    @Test
    public void test_subscribeToAudioModeChangeListener_withIAudioModeChangeListenerObjectnull() throws Exception {
        mPhoneInfotainmentStateManager.subscribeToAudioModeChangeListener(null);
    }

    /**
     * @brief Testcase for test unSubscribeToAvailabilityChangeListener method
     */
    @Test
    public void test_unSubscribeToAvailabilityChangeListener() throws Exception {

        IAvailabilityChangeListener iAvailabilityChangeListener = mock(IAvailabilityChangeListener.class);

        mPhoneInfotainmentStateManager.unSubscribeToAvailabilityChangeListener(iAvailabilityChangeListener);
    }

    /**
     * @brief Testcase for test unSubscribeToAvailabilityChangeListener method with IAvailabilityChangeListener object null
     */
    @Test
    public void test_unSubscribeToAvailabilityChangeListener_withIAvailabilityChangeListenerObjectnull() throws Exception {
        mPhoneInfotainmentStateManager.unSubscribeToAvailabilityChangeListener(null);
    }

    /**
     * @brief Testcase for test unSubscribeToAudioModeChangeListener method
     */
    @Test
    public void test_unSubscribeToAudioModeChangeListener() throws Exception {

        IAudioModeChangeListener iAudioModeChangeListener = mock(IAudioModeChangeListener.class);

        mPhoneInfotainmentStateManager.unSubscribeToAudioModeChangeListener(iAudioModeChangeListener);
    }

    /**
     * @brief Testcase for test unSubscribeToAudioModeChangeListener method with IAudioModeChangeListener object null
     */
    @Test
    public void test_unSubscribeToAudioModeChangeListener_withIAudioModeChangeListenerObjectnull() throws Exception {
        mPhoneInfotainmentStateManager.unSubscribeToAudioModeChangeListener(null);
    }

    /**
     * @brief Testcase for test getAudioMode method
     */
    @Test
    public void test_getAudioMode() throws Exception {
        Field field = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        field.setAccessible(true);
        IInfotainmentStateManagerService infotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        field.set(mPhoneInfotainmentStateManager, infotainmentStateManagerService);

        Assert.assertEquals(true, mPhoneInfotainmentStateManager.getAudioMode());
    }

    /**
     * @brief Testcase for test getAudioMode method with object of IInfotainmentStateManagerService null
     */
    @Test
    public void test_getAudioMode_withIInfotainmentStateManagerServiceInstancenull() throws Exception {
        Field field = mPhoneInfotainmentStateManager.getClass().getDeclaredField("mInfotainmentStateManagerService");
        field.setAccessible(true);
        field.set(mPhoneInfotainmentStateManager, null);
        Assert.assertEquals(true, mPhoneInfotainmentStateManager.getAudioMode());
    }

    /**
     * @brief Testcase for test onAvailabilityChange method
     */
    @Test
    public void test_onAvailabilityChange() throws Exception {
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);
        Object availabilityChangeListener=createInnerClassobject("AvailabilityChangeListener");
        Method privateMethod = null;

        privateMethod = availabilityChangeListener.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(availabilityChangeListener,EAvailabilityType.ScreenOnOff, true);
    }

    /**
     * @brief Testcase for test onAvailabilityChange method with EAvailabilityType instance value 1
     */
    @Test
    public void test_onAvailabilityChange_withEAvailabilityTypeOne() throws Exception {
        Object availabilityChangeListener=createInnerClassobject("AvailabilityChangeListener");
        Method privateMethod = null;

        privateMethod = availabilityChangeListener.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(availabilityChangeListener,EAvailabilityType.Unknown, true);
    }

    /**
     * @brief Testcase for test onAudioModeChange method with EAudioMode instance On
     */
    @Test
    public void test_onAudioModeChange_withEAudioModeOn() throws Exception {

        Object audioModeChangeListener=createInnerClassobject("AudioModeChangeListener");
        Method privateMethod = null;

        privateMethod = audioModeChangeListener.getClass().getDeclaredMethod("onAudioModeChange", EAudioMode.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(audioModeChangeListener,EAudioMode.On);
    }

    /**
     * @brief Testcase for test onAudioModeChange method with EAudioMode instance Off
     */
    @Test
    public void test_onAudioModeChange_withEAudioModeOff() throws Exception {

        Object audioModeChangeListener=createInnerClassobject("AudioModeChangeListener");
        Method privateMethod = null;

        privateMethod = audioModeChangeListener.getClass().getDeclaredMethod("onAudioModeChange", EAudioMode.class);
        privateMethod.setAccessible(true);

        privateMethod.invoke(audioModeChangeListener,EAudioMode.Off);
    }

    /**
     * @brief Testcase for test onAudioModeChange method with EAudioMode object null.
     */
    @Test
    public void test_onAudioModeChange_withEAudioModeObjectnull() throws Exception {
        Object audioModeChangeListener = createInnerClassobject("AudioModeChangeListener");
        Method privateMethod = audioModeChangeListener.getClass().getDeclaredMethod("onAudioModeChange", EAudioMode.class);
        privateMethod.setAccessible(true);

        EAudioMode mode = null;
        privateMethod.invoke(audioModeChangeListener, mode);
    }

    /**
     * @brief Testcase for test onServiceConnected method
     */
    @Test
    public void test_onServiceConnected() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneInfotainmentStateManager$PhoneInfotainmentServiceConnection");


        Object phoneInfotainmentServiceConnection = createInnerClassobject("PhoneInfotainmentServiceConnection");
        Method privateMethod = null;


        IBinder iBinder = mock(IBinder.class);

        privateMethod = phoneInfotainmentServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);

        setPrivateField("mSystemStateListener", null);
        setPrivateField("mSystemPowerOffStateListener", null);
        setPrivateField("mAvailabilityChangeListener", null);
        setPrivateField("mAudioModeChangeListener", null);
        privateMethod.invoke(phoneInfotainmentServiceConnection, null, iBinder);
    }

    /**
     * @brief Testcase for test onServiceConnected method with IBinder object null
     */
    @Test
    public void test_onServiceConnected_withIBinderObjectnull() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneInfotainmentStateManager$PhoneInfotainmentServiceConnection");


        Object phoneInfotainmentServiceConnection = createInnerClassobject("PhoneInfotainmentServiceConnection");
        Method privateMethod = null;


        IBinder iBinder = mock(IBinder.class);

        privateMethod = phoneInfotainmentServiceConnection.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        privateMethod.setAccessible(true);

        setPrivateField("mSystemStateListener", null);
        setPrivateField("mSystemPowerOffStateListener", null);
        setPrivateField("mAvailabilityChangeListener", null);
        setPrivateField("mAudioModeChangeListener", null);
        privateMethod.invoke(phoneInfotainmentServiceConnection, null, null);
    }

    /**
     * @brief Testcase for test onServiceDisConnected method
     */
    @Test
    public void test_onServiceDisConnected() throws Exception {

        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneInfotainmentStateManager$PhoneInfotainmentServiceConnection");


        Object phoneInfotainmentServiceConnection = createInnerClassobject("PhoneInfotainmentServiceConnection");
        Method privateMethod = null;


        IBinder iBinder = mock(IBinder.class);

        privateMethod = phoneInfotainmentServiceConnection.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        privateMethod.setAccessible(true);

        setPrivateField("mSystemStateListener", null);
        setPrivateField("mSystemPowerOffStateListener", null);
        setPrivateField("mAvailabilityChangeListener", null);
        setPrivateField("mAudioModeChangeListener", null);
        ComponentName componentName=mock(ComponentName.class);
        privateMethod.invoke(phoneInfotainmentServiceConnection, componentName);

    }

    /**
     * @brief Testcase for setListener method.
     */
    @Test
    public void test_setListener() throws Exception {
        mPhoneInfotainmentStateManager.setListener(mAudioStateListener);
    }

    /**
     * @brief Testcase for isAnyProjectionActive method
     */
    @Test
    public void test_isAnyProjectionActive() throws Exception {
        Field PhoneServiceManager = PhoneInfotainmentStateManager.class.getDeclaredField("mPhoneServiceManager");
        PhoneServiceManager.setAccessible(true);
        PhoneServiceManager.set(mPhoneInfotainmentStateManager, mPhoneServiceManager);
        when(mPhoneServiceManager.isAnyProjectionActive()).thenReturn(true);
        Method method = mPhoneInfotainmentStateManager.getClass().getDeclaredMethod("isAnyProjectionActive");
        method.setAccessible(true);
        method.invoke(mPhoneInfotainmentStateManager);
    }

    /**
     * @brief Testcase for isAnyProjectionActive method with phoneServiceManager null.
     */
    @Test
    public void test_isAnyProjectionActive_phoneServiceManagerNull() throws Exception {
        Method method = mPhoneInfotainmentStateManager.getClass().getDeclaredMethod("isAnyProjectionActive");
        method.setAccessible(true);
        method.invoke(mPhoneInfotainmentStateManager);
    }

    /**
     * @brief Testcase for subscribeToPhoneCallStateListener method.
     */
    @Test
    public void test_subscribeToPhoneCallStateListener() throws Exception {
        IPhoneCallStateListener listener = mock(IPhoneCallStateListener.class);
        mPhoneInfotainmentStateManager.subscribeToPhoneCallStateListener(listener);
    }

    /**
     * @brief Testcase for subscribeToPhoneCallStateListener method with IPhoneCallStateListener object null
     */
    @Test
    public void test_subscribeToPhoneCallStateListener_withIPhoneCallStateListenerObjectnull() throws Exception {
        mPhoneInfotainmentStateManager.subscribeToPhoneCallStateListener(null);
    }

    /**
     * @brief Testcase for setAudioModeStatus method.
     */
    @Test
    public void test_setAudioModeStatus() throws Exception {
        Method method = mPhoneInfotainmentStateManager.getClass()
                .getDeclaredMethod("setAudioModeStatus", EAudioMode.class);
        method.setAccessible(true);
        method.invoke(mPhoneInfotainmentStateManager, EAudioMode.On);
    }

    /**
     * @brief Testcase for setAudioModeStatus method with Audio mode off.
     */
    @Test
    public void test_setAudioModeStatus_withAudioModeOff() throws Exception {
        Method method = mPhoneInfotainmentStateManager.getClass()
                .getDeclaredMethod("setAudioModeStatus", EAudioMode.class);
        method.setAccessible(true);
        method.invoke(mPhoneInfotainmentStateManager, EAudioMode.Off);
    }

    /**
     * @brief Testcase for reSubscribe.
     */
    @Test
    public void test_reSubscribe() throws Exception {
        mPhoneInfotainmentStateManager.reSubscribe();
    }

    /**
     * @brief Testcase for reSubscribe with instance of InfotainmentStateManagerService null.
     */
    @Test
    public void test_reSubscribe_withInfotainmentStateManagerServiceNull() throws Exception {
        setPrivateField("mInfotainmentStateManagerService", null);
        mPhoneInfotainmentStateManager.reSubscribe();
    }

    /**
     * @brief Testcase for test onAvailabilityChange method with parameter IsScreenOn false
     */
    @Test
    public void test_onAvailabilityChange_parameterIsScreenOnFalse() throws Exception {
        Object availabilityChangeListener=createInnerClassobject("AvailabilityChangeListener");
        Method privateMethod = null;

        privateMethod = availabilityChangeListener.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        privateMethod.setAccessible(true);
        setPrivateField("mPhoneServiceManager", mPhoneServiceManager);

        privateMethod.invoke(availabilityChangeListener,EAvailabilityType.ScreenOnOff, false);
    }

}

