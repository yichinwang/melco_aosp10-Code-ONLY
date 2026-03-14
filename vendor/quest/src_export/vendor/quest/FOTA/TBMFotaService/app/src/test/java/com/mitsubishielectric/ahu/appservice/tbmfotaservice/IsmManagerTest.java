package com.mitsubishielectric.ahu.appservice.tbmfotaservice;


import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ITbmFotaUpdateStatusListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.ITbmFotaCpuComServiceListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.cpucom.TbmFotaCpuComManager;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IIsmServiceListener;
import com.mitsubishielectric.ahu.appservice.tbmfotaservice.ism.IsmManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.hamcrest.core.Is;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static junit.framework.Assert.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;


/**
 * @brief test case for TBMFotaService.class
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IsmManager.class,LogUtility.class, TbmFotaCpuComManager.class, ITbmFotaCpuComServiceListener.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class IsmManagerTest {

    @Mock
    IsmManager sIsmManager;

    IsmManager ismManager;
    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    Context context;

    /**
     * instance of IIsmServiceListener
     */
    @Mock
    IIsmServiceListener mIIsmServiceListener;

    /**
     * instance of ServiceConnection
     */
    @Mock
    ServiceConnection mIsmServiceConnection;

    /**
     * instance of ISystemStateListener
     */
    @Mock
    ISystemStateListener mISystemStateListener;

    /**
     * instance of IAvailabilityChangeListener
     */
    @Mock
    IAvailabilityChangeListener mIAvailabilityChangeListener;

    @Mock
    ITbmFotaCpuComServiceListener iTbmFotaCpuComServiceListener;

    @Mock
    ComponentName componentName = mock(ComponentName.class);

    @Mock
    IBinder binder = mock(IBinder.class);

    @Mock
    TbmFotaCpuComManager mtbmFotaCpuComManager;

    private ServiceConnection serviceConnection;



    Field tbmFotaCpuComManager;
    /**
     * @brief Method to be called before a test case
     */

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = IsmManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(sIsmManager);
    }
    /**
     * @brief Method for setting private fields
     */
    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = sIsmManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(sIsmManager, value);
    }


    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
//        PowerMockito.suppress(constructor(IsmManager.class));
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(TbmFotaCpuComManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);

        when(TbmFotaCpuComManager.getInstance(any())).thenReturn(mtbmFotaCpuComManager);
//        when(TbmFotaCpuComManager.getInstance(iTbmFotaCpuComServiceListener)).thenReturn(mtbmFotaCpuComManager);
        sIsmManager = mock(IsmManager.class);
        sIsmManager = IsmManager.getInstance(null);

//        setPrivateField("sIsmManager", sIsmManager);
        setPrivateField("mLoggerInstance", mLoggerInstance);
//        setPrivateField("mContext", mock(Context.class));
    }

    /**
     * @brief method to test bindService()
     */
    @Test
    public void testBindService() throws Exception {
        sIsmManager.bindService(context);
    }


    /**
     * @brief method to test setTbmStatusCode().
     */
    @Test
    public void testSetTbmStatusCode() {
        sIsmManager.setTbmStatusCode(0);
    }


    /**
     * @brief Testcase for GetUserOnOffState
     */
    @Test
    public void testGetUserOnOffState() throws Exception {
        sIsmManager.getUserOnOffState();
    }

    /**
     * @brief Testcase for setTbmFotaDisplayStatus
     */
    @Test
    public void testSetTbmFotaDisplayStatus_if() throws Exception {
        IInfotainmentStateManagerService iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mInfotainmentStateManagerService",iInfotainmentStateManagerService);
        sIsmManager.setTbmFotaDisplayStatus(ETbmFotaPopupStatus.SHOW);
    }

    @Test
    public void testSetTbmFotaDisplayStatus_exception() throws Exception {
        IInfotainmentStateManagerService iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).tbmFotaPopupDisplayStatusChanged(ETbmFotaPopupStatus.SHOW);
        setPrivateField("mInfotainmentStateManagerService",iInfotainmentStateManagerService);
        sIsmManager.setTbmFotaDisplayStatus(ETbmFotaPopupStatus.SHOW);
    }

    @Test
    public void testSetTbmFotaDisplayStatus_else() throws Exception {
        setPrivateField("mInfotainmentStateManagerService",null);
        sIsmManager.setTbmFotaDisplayStatus(ETbmFotaPopupStatus.SHOW);
    }


    /**
     * @brief Testcase for startSubscribingToIsmSystemState()
     * mIsmServiceIsConnected - true,
     */
    @Test
    public void testStartSubscribingToIsmSystemState_if() throws Exception{
        setPrivateField("mIsmServiceIsConnected", true);
        setPrivateField("mSubscribtionRetryHandler",mock(Handler.class));
        sIsmManager.startSubscribingToIsmSystemState();
    }

    /**
     * @brief Testcase for startSubscribingToIsmSystemState()
     * mIsmServiceIsConnected - true,
     */
    @Test
    public void testStartSubscribingToIsmSystemState_else() throws Exception{
        setPrivateField("mIsmServiceIsConnected", false);
        setPrivateField("mContext", context);
        sIsmManager.startSubscribingToIsmSystemState();
    }

    /**
     * @brief Testcase for startThirtyMinuteTimer()
     * mIsTimerRunning - false, mTimeOutThreadHandler - not nul
     */
    @Test
    public void teststartThirtyMinuteTimer_ifIf() throws Exception{
        setPrivateField("mTimeOutThreadHandler", mock(Handler.class));
        sIsmManager.startThirtyMinuteTimer();
    }

    /**
     * @brief Testcase for startThirtyMinuteTimer()
     * mIsTimerRunning - false, mTimeOutThreadHandler -  nul
     */
    @Test
    public void teststartThirtyMinuteTimer_ifElse() throws Exception{
        setPrivateField("mTimeOutThreadHandler", null);
        sIsmManager.startThirtyMinuteTimer();
    }

    /**
     * @brief Testcase for startThirtyMinuteTimer()
     * mIsTimerRunning - true
     */
    @Test
    public void teststartThirtyMinuteTimer_else() throws Exception{
        setPrivateField("mIsTimerRunning", true);
        sIsmManager.startThirtyMinuteTimer();
    }

    /**
     * @brief Testcase for cancelTimeoutThread()
     * mTimeOutThreadHandler - not null
     */

    @Test
    public void testCancelTimeoutThread_if() throws Exception{
        setPrivateField("mTimeOutThreadHandler", mock(Handler.class));
        sIsmManager.cancelTimeoutThread();
    }

    /**
     * @brief Testcase for cancelTimeoutThread()
     * mTimeOutThreadHandler -  null
     */
    @Test
    public void testCancelTimeoutThread_else() throws Exception{
        setPrivateField("mTimeOutThreadHandler", null);
        sIsmManager.cancelTimeoutThread();
    }


    /**
     * @brief Testcase for run() in TimedStateTimeOutThread
     * mESystemState -  !FULL, mIIsmServiceListener - not null, mTimeOutThreadHandler - not null
     */
    @Test
    public void testRun_TimedStateTimeOutThread_ifIf() throws Exception{
        setPrivateField("mTimeOutThreadHandler", mock(Handler.class));
        setPrivateField("mIIsmServiceListener",mIIsmServiceListener);
        sIsmManager.startThirtyMinuteTimer();
        Field field = sIsmManager.getClass().getDeclaredField("mTimedStateTimeOutThread");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Testcase for run() in TimedStateTimeOutThread
     * mESystemState -  !FULL, mIIsmServiceListener - not null, mTimeOutThreadHandler - not null
     */
    @Test
    public void testRun_TimedStateTimeOutThread_ifElse() throws Exception{
        setPrivateField("mTimeOutThreadHandler", mock(Handler.class));
        setPrivateField("mIIsmServiceListener",null);
        sIsmManager.startThirtyMinuteTimer();
        Field field = sIsmManager.getClass().getDeclaredField("mTimedStateTimeOutThread");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Testcase for run() in TimedStateTimeOutThread
     * mESystemState -  FULL
     */
    @Test
    public void testRun_TimedStateTimeOutThread_else() throws Exception{
        setPrivateField("mTimeOutThreadHandler", mock(Handler.class));
        sIsmManager.startThirtyMinuteTimer();
        Field field = sIsmManager.getClass().getDeclaredField("mTimedStateTimeOutThread");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        setPrivateField("mESystemState", ESystemState.FULL);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Testcase for onIsmOneMinuteExpired()
     * mInfotainmentStateManagerService - not null
     */
    @Test
    public void testOnIsmOneMinuteExpired_if() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mock(IInfotainmentStateManagerService.class));
        sIsmManager.onIsmOneMinuteExpired(ETbmFotaUpdateStatus.AVAILABLE);
    }

    @Test
    public void testOnIsmOneMinuteExpired_exception() throws Exception{
        IInfotainmentStateManagerService iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).tbmFotaUpdateStatusChanged(ETbmFotaUpdateStatus.AVAILABLE);

        setPrivateField("mInfotainmentStateManagerService",iInfotainmentStateManagerService);
        sIsmManager.onIsmOneMinuteExpired(ETbmFotaUpdateStatus.AVAILABLE);
    }



    /**
     * @brief Testcase for onIsmOneMinuteExpired()
     * mInfotainmentStateManagerService -  null
     */
    @Test
    public void testOnIsmOneMinuteExpired_else() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",null);
        sIsmManager.onIsmOneMinuteExpired(ETbmFotaUpdateStatus.AVAILABLE);
    }

    /**
     * @brief Testcase for run() in SubscriptionRetryThread
     * mESystemState - UNKNOWN, mInfotainmentStateManagerService - not nul
     */

    @Test
    public void testRun_SubscriptionRetryThread_if() throws Exception{
        setPrivateField("mIsmServiceIsConnected", true);
        setPrivateField("mSubscribtionRetryHandler", mock(Handler.class));
        sIsmManager.startSubscribingToIsmSystemState();
        Field field = sIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        setPrivateField("mInfotainmentStateManagerService", mock(IInfotainmentStateManagerService.class));
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testRun_SubscriptionRetryThread_exception() throws Exception{
        setPrivateField("mIsmServiceIsConnected", true);
        setPrivateField("mSubscribtionRetryHandler", mock(Handler.class));
        sIsmManager.startSubscribingToIsmSystemState();
        Field field = sIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        IInfotainmentStateManagerService iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).subscribeSystemState(any());

        setPrivateField("mInfotainmentStateManagerService",iInfotainmentStateManagerService);

        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Testcase for run() in SubscriptionRetryThread
     * mESystemState - UNKNOWN, mInfotainmentStateManagerService - not nul
     */

    @Test
    public void testRun_SubscriptionRetryThread_else() throws Exception{
        setPrivateField("mIsmServiceIsConnected", true);
        setPrivateField("mSubscribtionRetryHandler", mock(Handler.class));
        sIsmManager.startSubscribingToIsmSystemState();
        Field field = sIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        setPrivateField("mInfotainmentStateManagerService", null);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void test_onTbmFotaUpdateStatusChanged() throws Exception{
        Field field = sIsmManager.getClass().getDeclaredField("mITbmFotaUpdateStatusListener");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("onTbmFotaUpdateStatusChanged",ETbmFotaUpdateStatus.class);
        method.setAccessible(true);
        method.invoke(object,ETbmFotaUpdateStatus.AVAILABLE);
    }

    @Test
    public void test_onAvailabilityChange_ifIfIf() throws Exception{
        setPrivateField("mIIsmServiceListener",mIIsmServiceListener);
        setPrivateField("mEAvailabilityStateForUserOnOff",EAvailabilityState.UNAVAILABLE);
        setPrivateField("mTbmUpdateSatus",5);
        Field field = sIsmManager.getClass().getDeclaredField("mIAvailabilityChangeListener");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange",EAvailabilityType.class,boolean.class);
        method.setAccessible(true);
        method.invoke(object,EAvailabilityType.UserOnOff,true);
    }

    @Test
    public void test_onAvailabilityChange_ifIfElseIf() throws Exception{
        setPrivateField("mIIsmServiceListener",mIIsmServiceListener);
        setPrivateField("mESystemState",ESystemState.TIMED);
        setPrivateField("mTbmUpdateSatus",6);
        Field field = sIsmManager.getClass().getDeclaredField("mIAvailabilityChangeListener");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange",EAvailabilityType.class,boolean.class);
        method.setAccessible(true);
        method.invoke(object,EAvailabilityType.UserOnOff,true);
    }

    @Test
    public void test_onAvailabilityChange_ifElse() throws Exception{
        Field field = sIsmManager.getClass().getDeclaredField("mIAvailabilityChangeListener");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange",EAvailabilityType.class,boolean.class);
        method.setAccessible(true);
        method.invoke(object,EAvailabilityType.UserOnOff,false);
    }

    @Test
    public void test_notifyPowerButtonPressedTbmFotaUpdate_if() throws Exception{
        Field field = sIsmManager.getClass().getDeclaredField("mISystemStateTransitionTbmFotaUpdateListener");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("notifyPowerButtonPressedTbmFotaUpdate");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void test_notifyPowerButtonPressedTbmFotaUpdate_else() throws Exception{
        Whitebox.setInternalState(sIsmManager,"mIIsmServiceListener", (Object[]) null);
        Field field = sIsmManager.getClass().getDeclaredField("mISystemStateTransitionTbmFotaUpdateListener");
        field.setAccessible(true);
        Object object = field.get(sIsmManager);
        Method method = object.getClass().getDeclaredMethod("notifyPowerButtonPressedTbmFotaUpdate");
        method.setAccessible(true);
        method.invoke(object);
    }
}