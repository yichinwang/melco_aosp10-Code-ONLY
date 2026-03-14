package com.mitsubishielectric.ahu.appservice.rovfotaservice.ism;

import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.rovfotaservice.constants.RovFotaServiceConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({IsmManager.class, LogUtility.class,IInfotainmentStateManagerService.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class IsmManagerTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    /**
     * Variable to store object of Context
     */
    @Mock
    Context context;

    /**
     * Variable to store object of IsmManager
     */
    IsmManager mIsmManager;

    /**
     * Variable to store object of IIsmServiceListener
     */
    @Mock
    IIsmServiceListener mIIsmServiceListener;

    /**
     * @brief Method for getting inner class object
     */
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = IsmManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mIsmManager);
    }

    /**
     * @brief Method for setting private fields
     */
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mIsmManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mIsmManager, value);
    }

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(IInfotainmentStateManagerService.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        mIsmManager = IsmManager.getInstance(mIIsmServiceListener);
        mIsmManager.startThirtyMinuteTimer();

        setPrivateField("mInfotainmentStateManagerService",mock(IInfotainmentStateManagerService.class));
    }

    /**
     * @brief Method for testing run() inside TimedStateTimeOutThread
     *  mESystemState - ESystemState.TIMED, mIIsmServiceListener - not null, mTimeOutThreadHandler - not null
     */
    @Test
    public void testRun_TimedStateTimeoutThread_ifIf() throws Exception{
        setPrivateField("mIsTimerRunning",false);
        mIsmManager.startThirtyMinuteTimer();
        Field field = mIsmManager.getClass().getDeclaredField("mTimedStateTimeOutThread");
        field.setAccessible(true);
        Object object = field.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        setPrivateField("mESystemState", ESystemState.TIMED);
        setPrivateField("mIIsmServiceListener", mIIsmServiceListener);
        setPrivateField("mTimeOutThreadHandler", mock(Handler.class));
        method.invoke(object);
    }

    /**
     * @brief Method for testing run() inside TimedStateTimeOutThread
     *  mESystemState - ESystemState.TIMED,  mTimeOutThreadHandler - null
     */
    @Test
    public void testRun_TimedStateTimeoutThread_ifElse() throws Exception{
        setPrivateField("mIsTimerRunning",false);
        setPrivateField("mTimeOutThreadHandler", null);
        mIsmManager.startThirtyMinuteTimer();
        Field field = mIsmManager.getClass().getDeclaredField("mTimedStateTimeOutThread");
        field.setAccessible(true);
        Object object = field.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method for testing run() inside TimedStateTimeOutThread
     *  mESystemState - ESystemState.FULL
     */
    @Test
    public void testRun_TimedStateTimeoutThread_else() throws Exception{
        setPrivateField("mESystemState", ESystemState.FULL);
        setPrivateField("mIsTimerRunning",true);
        setPrivateField("mIIsmServiceListener", null);
        mIsmManager.startThirtyMinuteTimer();
        Field field = mIsmManager.getClass().getDeclaredField("mTimedStateTimeOutThread");
        field.setAccessible(true);
        Object object = field.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method for testing isTimedState()
     */
    @Test
    public void isTimedState() {
        mIsmManager.isTimedState();
    }

    /**
     * @brief Method for testing else part of bindService()
     */
    @Test
    public void bindService() {
        mIsmManager.bindService(context);
    }

    /**
     * @brief Method for testing getUserOnOffState()
     *  mEAvailabilityStateForUserOnOff - EAvailabilityState.AVAILABLE
     */
    @Test
    public void getUserOnOffState_if() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mEAvailabilityStateForUserOnOff", EAvailabilityState.AVAILABLE);
        mIsmManager.getUserOnOffState();
    }

    /**
     * @brief Method for testing getUserOnOffState()
     *  mEAvailabilityStateForUserOnOff - EAvailabilityState.UNAVAILABLE
     */
    @Test
    public void getUserOnOffState_else() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mEAvailabilityStateForUserOnOff", EAvailabilityState.UNAVAILABLE);
        mIsmManager.getUserOnOffState();
    }

    /**
     * @brief Method for testing sendLockStatusChangeNotification()
     *  mInfotainmentStateManagerService - not null
     */
    @Test
    public void sendLockStatusChangeNotification_if() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mInfotainmentStateManagerService",mock(IInfotainmentStateManagerService.class));
        mIsmManager.sendLockStatusChangeNotification(EOtaLockState.OFF);
    }

    /**
     * @brief Method for testing sendLockStatusChangeNotification()
     *  mInfotainmentStateManagerService -  null
     */
    @Test
    public void sendLockStatusChangeNotification_else() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mInfotainmentStateManagerService",null);
        mIsmManager.sendLockStatusChangeNotification(EOtaLockState.OFF);
    }

    @Test
    public void sendLockStatusChangeNotification_catch() throws NoSuchFieldException, IllegalAccessException {
        setPrivateField("mInfotainmentStateManagerService",null);
//        mIsmManager.sendLockStatusChangeNotification(EOtaLockState.OFF);
        IsmManager ismManager = mock(IsmManager.class);
//        doThrow(RemoteException.class).when(ismManager).sendLockStatusChangeNotification(EOtaLockState.ON);
    }

    @Test
    public void onServiceConnection(){
        //ServiceConnection s = mIsmManager.getmIsmConnection();
        //s.onServiceConnected(var1, var2);
    }

    /**
     * @brief Method for testing startSubscribingToIsmSystemState()
     *  mIsIsmServiceConnected - not null
     */
    @Test
    public void startSubscribingToIsmSystemState_if() throws NoSuchFieldException, IllegalAccessException {
       setPrivateField("mIsIsmServiceConnected",true);
        mIsmManager.startSubscribingToIsmSystemState();
    }

    /**
     * @brief Method for testing startSubscribingToIsmSystemState()
     *  mIsIsmServiceConnected -  null
     */
    @Test
    public void startSubscribingToIsmSystemState_else() throws Exception {
        setPrivateField("mIsIsmServiceConnected",false);
        setPrivateField("mContext", context);
        mIsmManager.startSubscribingToIsmSystemState();
    }

    /**
     * @brief Method for testing onServiceConnected() inside mIsmConnection
     */
    @Test(expected = NullPointerException.class)
    public void testOnServiceConnected_mIsmConnection() throws Exception{
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class), mock(IBinder.class));
    }

    /**
     * @brief Method for testing onServiceDisconnected() inside mIsmConnection
     *  mInfotainmentStateManagerService - not null
     */
    @Test
    public void testOnServiceDisconnected_mIsmConnection() throws Exception{
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object,mock(ComponentName.class));
    }

    /**
     * @brief Method for testing onAvailabilityChange() inside mIAvailabilityChangeListener
     *  eAvailabilityType - UserOnOff, b - true, mEAvailabilityStateForUserOnOff - EAvailabilityState.UNAVAILABLE
     */
    @Test
    public void testOnAvailabilityChange_if_mIAvailabilityChangeListener() throws Exception{
        setPrivateField("mIIsmServiceListener", mock(IIsmServiceListener.class));
        setPrivateField("mEAvailabilityStateForUserOnOff", EAvailabilityState.UNAVAILABLE);
        Object object = getInnerClass("mIAvailabilityChangeListener");
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        method.setAccessible(true);
        method.invoke(object,EAvailabilityType.UserOnOff,true);
    }

    /**
     * @brief Method for testing onAvailabilityChange() inside mIAvailabilityChangeListener
     *  eAvailabilityType - UserOnOff, b - false
     */
    @Test
    public void testOnAvailabilityChange_else_mIAvailabilityChangeListener() throws Exception{
        Object object = getInnerClass("mIAvailabilityChangeListener");
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        method.setAccessible(true);
        method.invoke(object,EAvailabilityType.UserOnOff,false);
    }

    /**
     * @brief Method for testing onSystemStateChange() inside mISystemStateListener
     *  mIIsmServiceListener - not null, mESystemState - ESystemState.FULL
     */
    @Test
    public void testOnSystemStateChange_mISystemStateListener_firstIf() throws Exception{
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object,ESystemState.FULL);
    }

    /**
     * @brief Method for testing onSystemStateChange() inside mISystemStateListener
     *  mIIsmServiceListener - not null, mESystemState - ESystemState.TIMED
     */
    @Test
    public void testOnSystemStateChange_mISystemStateListener_firstElse() throws Exception{
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object,ESystemState.TIMED);
    }

    /**
     * @brief Method for testing onSystemStateChange() inside mISystemStateListener
     *  mIIsmServiceListener -  null, mESystemState - ESystemState.TIMED
     */
    @Test
    public void testOnSystemStateChange_mISystemStateListener_secondIf_else() throws Exception{
        setPrivateField("mIIsmServiceListener",null);
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object,ESystemState.TIMED);
    }

    /**
     * @brief Method for testing onSystemStateChange() inside mISystemStateListener
     *  mIIsmServiceListener -  not null, mESystemState - ESystemState.TIMED
     */
    @Test
    public void testOnSystemStateChange_mISystemStateListener_secondElse_if() throws Exception{
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object,ESystemState.FULL);
    }

    /**
     * @brief Method for testing onSystemStateChange() inside mISystemStateListener
     *  mIIsmServiceListener -  null, mESystemState - ESystemState.FULL
     */
    @Test
    public void testOnSystemStateChange_mISystemStateListener_secondElse_else() throws Exception{
        setPrivateField("mIIsmServiceListener",null);
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object,ESystemState.FULL);
    }

    /**
     * @brief Method for testing notifyPowerButtonPressedTbmFotaUpdate() inside mISystemStateTransnTbmFotaUpdateLstnr
     */
    @Test
    public void testNotifyPowerButtonPressedTbmFotaUpdate_mISystemStateTransnTbmFotaUpdateLstnr() throws Exception{
        setPrivateField("mIIsmServiceListener", mock(IIsmServiceListener.class));
        Object object = getInnerClass("mISystemStateTransnTbmFotaUpdateLstnr");
        Method method = object.getClass().getDeclaredMethod("notifyPowerButtonPressedTbmFotaUpdate");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method for testing onTbmFotaUpdateStatusChanged() inside mITbmFotaUpdateStatusListener
     */
    @Test
    public void testOnTbmFotaUpdateStatusChanged_mITbmFotaUpdateStatusListner() throws Exception{
        Object object = getInnerClass("mITbmFotaUpdateStatusListener");
        Method method = object.getClass().getDeclaredMethod("onTbmFotaUpdateStatusChanged", ETbmFotaUpdateStatus.class);
        method.setAccessible(true);
        method.invoke(object,ETbmFotaUpdateStatus.AVAILABLE);
    }

    /**
     * @brief Method for testing sendMainStatusChangeNotificationUserOff()
     *  mInfotainmentStateManagerService - not null
     */
    @Test
    public void testSendMainStatusChangeNotificationUserOff_if() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",mock(IInfotainmentStateManagerService.class));
        mIsmManager.sendMainStatusChangeNotificationUserOff();
    }

    /**
     * @brief Method for testing sendMainStatusChangeNotificationUserOff()
     *  mInfotainmentStateManagerService -  null
     */
    @Test
    public void testSendMainStatusChangeNotificationUserOff_else() throws Exception{
        setPrivateField("mInfotainmentStateManagerService",null);
        mIsmManager.sendMainStatusChangeNotificationUserOff();
    }

    /**
     * @brief Method for testing startThirtyMinuteTimer()
     *  mIsTimerRunning -  false
     */
    @Test
    public void testStartThirtyMinuteTimer_if() throws Exception{
        setPrivateField("mIsTimerRunning",false);
        mIsmManager.startThirtyMinuteTimer();
    }

    /**
     * @brief Method for testing startThirtyMinuteTimer()
     *  mIsTimerRunning -  true
     */
    @Test
    public void testStartThirtyMinuteTimer_else() throws Exception{
        setPrivateField("mIsTimerRunning",true);
        mIsmManager.startThirtyMinuteTimer();
    }

    /**
     * @brief Method for testing cancelThirtyMinuteTimer()
     *  mTimeOutThreadHandler -  not null
     */
    @Test
    public void testCancelThirtyMinuteTimer_if() throws Exception{
        setPrivateField("mTimeOutThreadHandler", mock(Handler.class));
        mIsmManager.cancelThirtyMinuteTimer();
    }

    /**
     * @brief Method for testing cancelThirtyMinuteTimer()
     *  mTimeOutThreadHandler -   null
     */
    @Test
    public void testCancelThirtyMinuteTimer_else() throws Exception{
        setPrivateField("mTimeOutThreadHandler",null);
        mIsmManager.cancelThirtyMinuteTimer();
    }

    /**
     * @brief Method for testing getESystemState()
     */
    @Test
    public void testGetESystemState() throws Exception{
        mIsmManager.getESystemState();
    }

    /**
     * @brief Method for testing run() inside SubscriptionRetryThread
     *  mESystemState - ESystemState.UNKNOWN, mInfotainmentStateManagerService - not null, mSubscribtionRetryHandler - not null
     */
    @Test
    public void testRun_SubscriptionRetryThread_if() throws Exception{
        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        setPrivateField("mIsIsmServiceConnected",true);
        mIsmManager.startSubscribingToIsmSystemState();
        Field field = mIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field.setAccessible(true);
        Object object = field.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }

    /**
     * @brief Method for testing run() inside SubscriptionRetryThread
     *  mESystemState - ESystemState.UNKNOWN, mInfotainmentStateManagerService -  null, mSubscribtionRetryHandler -  null
     */
    @Test
    public void testRun_SubscriptionRetryThread_else() throws Exception{
        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        setPrivateField("mIsIsmServiceConnected",true);
        setPrivateField("mInfotainmentStateManagerService", null);
        mIsmManager.startSubscribingToIsmSystemState();
        Field field = mIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field.setAccessible(true);
        Object object = field.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);
    }


}