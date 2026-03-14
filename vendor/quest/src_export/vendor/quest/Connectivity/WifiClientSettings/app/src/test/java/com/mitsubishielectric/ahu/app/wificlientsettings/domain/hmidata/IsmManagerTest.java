package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import static org.powermock.api.mockito.PowerMockito.doThrow;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Binder;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.app.wificlientsettings.WifiClientSettingsActivity;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAvailabilityType;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, SharedPreferences.Editor.class,IsmManager.class})
public class IsmManagerTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    IsmManager mIsmManager;

    @Mock
    IIsmServiceListener mIIsmServiceListener = mock(IIsmServiceListener.class);

    @Mock
    Context context = mock(Context.class);

    @Mock
    SharedPreferences sharedPreferences;


    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception {
        Field field = IsmManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mIsmManager);
    }

    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mIsmManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mIsmManager, value);
    }


    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
//        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(SharedPreferences.Editor.class);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID)).thenReturn(mLoggerInstance);
//        PowerMockito.when(IsmManager.getInstance(mIIsmServiceListener, context)).thenReturn(mIsmManager);
        mIsmManager = IsmManager.getInstance(mIIsmServiceListener, context);
        mIsmManager = new IsmManager(mIIsmServiceListener, context);

        setPrivateField("mPreferences", mock(SharedPreferences.class));
        setPrivateField("mIsmStateValue", "test");
        SharedPreferences sp = mock(SharedPreferences.class);
        setPrivateField("mPreferences", sp);
        when(sp.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        setPrivateField("sContext", context);
        setPrivateField("mESystemState", ESystemState.TIMED);


//        mIsmManager.startTimerToUserInteraction();
        setPrivateField("mIsmServiceBindStatus", true);

    }

    @Test
    public void testGetInstance() throws Exception {
    }

    @Test
    public void testOnServiceConnected_mIsmConnection_ifIfIf() throws Exception {
        Binder binder = mock(Binder.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(binder)).thenReturn(mock(IInfotainmentStateManagerService.class));
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(object, mock(ComponentName.class), binder);
    }


    @Test
    public void testOnServiceConnected_mIsmConnection_exception() throws Exception {
        IInfotainmentStateManagerService iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        Binder binder = mock(Binder.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(binder)).thenReturn(iInfotainmentStateManagerService);
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);

        Mockito.doThrow(RemoteException.class).when(iInfotainmentStateManagerService).getAvailability(EAvailabilityType.UserOnOff);
        method.invoke(object, mock(ComponentName.class), binder);
    }

    @Test
    public void testOnServiceConnected_mIsmConnection_ifIfElse() throws Exception {
        Binder binder = mock(Binder.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(binder)).thenReturn(mock(IInfotainmentStateManagerService.class));
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        setPrivateField("mIAvailabilityChangeListener", null);
        method.invoke(object, mock(ComponentName.class), binder);
    }
/*    @Test
    public void testOnServiceConnected_mIsmConnection_else() throws Exception {
        Binder binder = mock(Binder.class);
        when(IInfotainmentStateManagerService.Stub.asInterface(binder)).thenReturn(null);
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(object, mock(ComponentName.class), binder);
    }*/

    @Test
    public void testOnServiceDisconnected_mIsmConnection() throws Exception {
        Object object = getInnerClass("mIsmConnection");
        Method method = object.getClass().getDeclaredMethod("onServiceDisconnected", ComponentName.class);
        method.setAccessible(true);
        method.invoke(object, mock(ComponentName.class));
    }

    @Test
    public void testOnSystemStatChange_mISystemStateListener_FULL_if() throws Exception {
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        when(mIsmManager.getIsmStatePreference()).thenReturn("TIMED");
        context = mock(WifiClientSettingsActivity.class);
        method.invoke(object, ESystemState.FULL);
    }

    @Test
    public void testOnSystemStatChange_mISystemStateListener_FULL_ifIf() throws Exception {
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        when(mIsmManager.getIsmStatePreference()).thenReturn("FULL");
        method.invoke(object, ESystemState.FULL);
    }

    @Test
    public void testOnSystemStatChange_mISystemStateListener_FULL_else() throws Exception {
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        when(mIsmManager.getIsmStatePreference()).thenReturn("TIMED");
        setPrivateField("mIIsmServiceListener", null);
        method.invoke(object, ESystemState.FULL);
    }

    @Test
    public void testOnSystemStatChange_mISystemStateListener_TIMED() throws Exception {
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object, ESystemState.TIMED);
    }

    @Test
    public void testOnSystemStatChange_mISystemStateListener_STANDBY() throws Exception {
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object, ESystemState.STANDBY);
    }

    @Test
    public void testOnSystemStatChange_mISystemStateListener_NOTFULL() throws Exception {
        Object object = getInnerClass("mISystemStateListener");
        Method method = object.getClass().getDeclaredMethod("onSystemStateChange", ESystemState.class);
        method.setAccessible(true);
        method.invoke(object, ESystemState.UNKNOWN);
    }


    @Test
    public void testBindService() throws Exception {
        Intent intentInfoService = new Intent(WifiClientSettingsHmiConstants.ISM_PACKAGE_NAME);
        intentInfoService.setClassName(WifiClientSettingsHmiConstants.ISM_PACKAGE_NAME,
                WifiClientSettingsHmiConstants.ISM_SERVICE_NAME);
        setPrivateField("mIsmConnection", mock(ServiceConnection.class));
        setPrivateField("sContext",context);
        when(context.bindService(intentInfoService, mock(ServiceConnection.class), Context.BIND_AUTO_CREATE)).thenReturn(true);
        mIsmManager.bindService();
    }




    @Test
    public void testUnbindConnection() throws Exception {
        setPrivateField("mIsmServiceBindStatus", true);
        mIsmManager.unbindIsmConnection(context);
    }

    @Test
    public void testStartSubscribingToIsmSystemState_if() throws Exception {
        setPrivateField("mIsmServiceBindStatus", true);
        mIsmManager.startSubscribingToIsmSystemState();
    }

    @Test
    public void testStartSubscribingToIsmSystemState_else() throws Exception {
        setPrivateField("mIsmServiceBindStatus", false);
        mIsmManager.startSubscribingToIsmSystemState();
    }

    @Test
    public void testStartTimerToUserInteraction() throws Exception {

        IsmManager ism = mock(IsmManager.class);
        setPrivateField("sIsmManager", ism);
        when(ism.getSystemState()).thenReturn(ESystemState.TIMED);
        mIsmManager.startTimerToUserInteraction();


        IIsmServiceListener iIsmServiceListener = mock(IIsmServiceListener.class);
        setPrivateField("mIIsmServiceListener", iIsmServiceListener);
        Context mcontext = mock(Context.class);
        setPrivateField("sContext", mcontext);
        mIsmManager.startTimerToUserInteraction();
    }

    @Test
    public void testStartTimerToUserInteraction_else() throws Exception {
        IsmManager ism = mock(IsmManager.class);
        setPrivateField("sIsmManager", ism);
        when(ism.getSystemState()).thenReturn(ESystemState.FULL);
        IIsmServiceListener iIsmServiceListener = mock(IIsmServiceListener.class);
        setPrivateField("mIIsmServiceListener", iIsmServiceListener);
        Context mcontext = mock(Context.class);
        setPrivateField("sContext", mcontext);
        mIsmManager.startTimerToUserInteraction();
    }

    @Test
    public void testRescheduleTimerToUserInteraction() throws Exception {
        mIsmManager.rescheduleTimerToUserInteraction();
    }

    @Test
    public void testCancelTimerToUserInteraction_if() throws Exception {
        IsmManager ism = mock(IsmManager.class);
        setPrivateField("sIsmManager", ism);
        when(ism.getSystemState()).thenReturn(ESystemState.TIMED);
        mIsmManager.startTimerToUserInteraction();
        setPrivateField("mIsUserInteractionTimerRunning", true);
        mIsmManager.cancelTimerToUserInteraction();
    }

    @Test
    public void testCancelTimerToUserInteraction_else() throws Exception {
        mIsmManager.cancelTimerToUserInteraction();
    }

    @Test
    public void testGetIsmStatePreference() throws Exception {
        mIsmManager.getIsmStatePreference();
    }

    @Test
    public void testSetIsmStatePreference() throws Exception {
        mIsmManager.setIsmStatePreference("test");
    }

    @Test
    public void testOnAvailabilityChange_mIAvailabilityChangeListener_if() throws Exception {

        Class<?>[] obj = IsmManager.class.getDeclaredClasses();
        Log.e("dafdafdafdfsdfdsfdsfsf", "ddfd" + obj[0]);
        System.out.print(obj[0]);
        Object object = getInnerClass("mIAvailabilityChangeListener");
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        method.setAccessible(true);
        method.invoke(object, EAvailabilityType.ScreenOnOff, true);
    }

    @Test
    public void testOnAvailabilityChange_mIAvailabilityChangeListener_else() throws Exception {
        Object object = getInnerClass("mIAvailabilityChangeListener");
        Method method = object.getClass().getDeclaredMethod("onAvailabilityChange", EAvailabilityType.class, boolean.class);
        method.setAccessible(true);
        method.invoke(object, EAvailabilityType.BtWifiOnOff, true);
    }

    @Test
    public void testGetSystemState() throws Exception {
        mIsmManager.getSystemState();
    }


    @Test
    public void testRun_SubsciptionRetryThread_if() throws Exception {

        mIsmManager.startSubscribingToIsmSystemState();
        Field field_mSubscriptionRetryThread = mIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field_mSubscriptionRetryThread.setAccessible(true);

        Object object = field_mSubscriptionRetryThread.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);

        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        setPrivateField("mInfotainmentStateManagerService", mock(IInfotainmentStateManagerService.class));
        method.invoke(object);
    }

    @Test
    public void testRun_SubsciptionRetryThread_else() throws Exception {
        mIsmManager.startSubscribingToIsmSystemState();
        Field field_mSubscriptionRetryThread = mIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field_mSubscriptionRetryThread.setAccessible(true);
        Object object = field_mSubscriptionRetryThread.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        setPrivateField("mInfotainmentStateManagerService", null);

        method.invoke(object);
    }


    @Test
    public void testRun_SubsciptionRetryThread_exception() throws Exception {

        mIsmManager.startSubscribingToIsmSystemState();
        Field field_mSubscriptionRetryThread = mIsmManager.getClass().getDeclaredField("mSubscriptionRetryThread");
        field_mSubscriptionRetryThread.setAccessible(true);

        Object object = field_mSubscriptionRetryThread.get(mIsmManager);
        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);

        IInfotainmentStateManagerService infotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        setPrivateField("mESystemState", ESystemState.UNKNOWN);
        setPrivateField("mInfotainmentStateManagerService", infotainmentStateManagerService);

        Mockito.doThrow(RemoteException.class).when(infotainmentStateManagerService).subscribeSystemState(Mockito.any());
        method.invoke(object);
    }

    @Test
    public void testRun_UserInteractionTimeoutThread() throws Exception {
        IsmManager ism = mock(IsmManager.class);
        setPrivateField("sIsmManager", ism);
        when(ism.getSystemState()).thenReturn(ESystemState.TIMED);
        mIsmManager.startTimerToUserInteraction();
        Field field_mUserInteractionTimeOutThread = mIsmManager.getClass().getDeclaredField("mUserInteractionTimeOutThread");
        field_mUserInteractionTimeOutThread.setAccessible(true);
        Object object = field_mUserInteractionTimeOutThread.get(mIsmManager);

        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);

    }

    @Test
    public void testRun_UserInteractionTimeoutThread_d() throws Exception{
        IsmManager ism = mock(IsmManager.class);
        setPrivateField("sIsmManager", ism);
        when(ism.getSystemState()).thenReturn(ESystemState.TIMED);
        mIsmManager.startTimerToUserInteraction();
        when(ism.getSystemState()).thenReturn(ESystemState.FULL);

        Field field_mUserInteractionTimeOutThread = mIsmManager.getClass().getDeclaredField("mUserInteractionTimeOutThread");
        field_mUserInteractionTimeOutThread.setAccessible(true);
        Object object = field_mUserInteractionTimeOutThread.get(mIsmManager);

        Method method = object.getClass().getDeclaredMethod("run");
        method.setAccessible(true);
        method.invoke(object);

    }
}