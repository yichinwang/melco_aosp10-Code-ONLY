/**
 * @file      SoftwareUpdateServiceTest.java
 * @brief     Test class for RovSoftwareUpdateService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Krishnendhu
 */
package com.mitsubishielectric.ahu.app.rovfotahmi;

import static com.mitsubishielectric.ahu.app.rovfotahmi.common.RovFotaHmiConstants.MSG_USER_INTERACTION_TIMER_EXPIRED;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.powermock.api.mockito.PowerMockito.doNothing;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.util.Log;

import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.mitsubishielectric.ahu.app.rovfotahmi.domain.model.RovSoftwareUpdatePopupModel;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.rovfotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.robolectric.RuntimeEnvironment;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief test class for RovSoftwareUpdateService.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, LocalBroadcastManager.class,Message.class,SoftwareUpdatePopupPresenter.class,DriverDistractionPresenter.class,RovSoftwareUpdateService.EsmServiceConnection.class,RovSoftwareUpdatePopupModel.class,Context.class, RovSoftwareUpdateService.EsmServiceConnection.class, RovSoftwareUpdateService.class, ExtSrvManager.class})
public class SoftwareUpdateServiceTest {

    @Mock
    LogUtility mLogUtility;

    @Mock
    Intent intent;

    @Mock
    Context mContext;

    @Mock
    IBinder binder;

    @Mock
    Messenger mRovFotaServiceMessenger;

    @Mock
    Message message;

    @Mock
    ExtSrvManager mExtSrvManager;


    RovSoftwareUpdateService.EsmServiceConnection esmServiceConnection;
    /**
     * Instance of RovSoftwareUpdateReceiver.
     */
    @Mock
    RovSoftwareUpdateReceiver mSoftwareUpdateReceiver;

    @Mock
    RovSoftwareUpdatePopupModel rovSoftwareUpdatePopupModel;

    @Mock
    SoftwareUpdatePopupPresenter softwareUpdatePopupPresenter;

    /**
     * Instance of RovSoftwareUpdateService.
     */


//    @InjectMocks
   private RovSoftwareUpdateService softwareUpdateService;

   @Mock
    DriverDistractionPresenter driverDistractionPresenter;


    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = RovSoftwareUpdateService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(softwareUpdateService);
    }

    /**
     * @brief Method for setting private fields
     */
    private void setPrivateField(String fieldName, Object value) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = softwareUpdateService.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(softwareUpdateService, value);
    }

    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(Context.class);
        PowerMockito.mockStatic(Message.class);
        PowerMockito.mockStatic(LocalBroadcastManager.class);
        PowerMockito.mockStatic(DriverDistractionPresenter.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupPresenter.class);
        PowerMockito.when(SoftwareUpdatePopupPresenter.getInstance()).thenReturn(softwareUpdatePopupPresenter);
        PowerMockito.when(DriverDistractionPresenter.getInstance()).thenReturn(driverDistractionPresenter);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_ROV_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        softwareUpdateService = new RovSoftwareUpdateService();
        rovSoftwareUpdatePopupModel = new RovSoftwareUpdatePopupModel();
        mSoftwareUpdateReceiver = new RovSoftwareUpdateReceiver();
        Field field1 = softwareUpdateService.getClass().getDeclaredField("mRovFotaServiceMessenger");
        field1.setAccessible(true);
        field1.set(softwareUpdateService,mRovFotaServiceMessenger);
        mContext = new RovSoftwareUpdateService();
        esmServiceConnection = softwareUpdateService.new EsmServiceConnection();
//        when(mContext.bindService(intent,esmServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(m);
    }

    @Test
    public void testOnBind() throws Exception {
        Bundle bundle = mock(Bundle.class);
        intent = mock(Intent.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        softwareUpdateService.onBind(intent);
    }

    /**
     * @brief This test method initialises ConnectionPolicyManager object
     */
    @Test
    public void testOnCreate() throws Exception {
        softwareUpdateService.onCreate();
    }

    /**
     * Test menthod Called by the system to notify a Service that it is no longer used and is being removed.  The
     * service should clean up any resources it holds (threads, registered
     * receivers, etc) at this point.  Upon return, there will be no more calls
     * in to this Service object and it is effectively dead.  Do not call this method directly.
     */
    @Test
    public void testOnDestroy() throws Exception {
        setPrivateField("mSoftwareUpdateReceiver", mock(RovSoftwareUpdateReceiver.class));
        softwareUpdateService.onDestroy();
    }

    @Test
    public void testInitFotaHmiServiceStartup() throws Exception {
//        when(mContext.bindService(intent,esmServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(true);

        RovSoftwareUpdateService rovSoftwareUpdateService_spy = spy(softwareUpdateService);
        when(rovSoftwareUpdateService_spy.getApplicationContext()).thenReturn(mContext);

        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("initFotaHmiServiceStartup", Intent.class);
        method.setAccessible(true);
        method.invoke(rovSoftwareUpdateService_spy, intent);

    }
/*    @Test
    public void testInitFotaHmiServiceStartup2() throws Exception{
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("initFotaHmiServiceStartup", Intent.class);
        method.setAccessible(true);
        intent = null;
        method.invoke(softwareUpdateService,intent);
    }*/

    @Test
    public void testBindEsmService1() throws Exception {
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("bindEsmService", Context.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, mContext);
    }
/*    @Test
    public void testBindEsmService2() throws Exception{
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("bindEsmService", Context.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService,mContext);
    }*/

    @Test
    public void testInitiateExtSrv() throws Exception {
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("initiateExtSrv", IBinder.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, binder);
    }

    @Test
    public void testRegisterToExtendedServiceManager_if() throws Exception {
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("registerToExtendedServiceManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, binder);
    }

    @Test
    public void testRegisterToExtendedServiceManager_else() throws Exception {
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("registerToExtendedServiceManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, (Object) null);
    }

    @Test
    public void testChangeDisplayStatusOfPopups_if() throws Exception{
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("changeDisplayStatusOfPopups");
        method.setAccessible(true);
        method.invoke(softwareUpdateService);
    }

    @Test
    public void testChangeDisplayStatusOfPopups() throws Exception{
        when(LocalBroadcastManager.getInstance(softwareUpdateService)).thenReturn(mock(LocalBroadcastManager.class));
        Field field = rovSoftwareUpdatePopupModel.getClass().getDeclaredField("sActivityDisplayStatus");
        field.setAccessible(true);
        field.set(rovSoftwareUpdatePopupModel,true);
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("changeDisplayStatusOfPopups");
        method.setAccessible(true);
        method.invoke(softwareUpdateService);
    }

    @Test
    public void testSendFinishRequestToService() throws Exception {
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("sendFinishRequestToService");
        method.setAccessible(true);
        method.invoke(softwareUpdateService);
    }

    @Test
    public void testSystemStateChangeEventReceived_if() throws Exception{
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("systemStateChangeEventReceived", Message.class);
        method.setAccessible(true);
        when(message.getData()).thenReturn(mock(Bundle.class));
        method.invoke(softwareUpdateService,message);
    }

    @Test
    public void testSystemStateChangeEventReceived_else() throws Exception{
        Method method = RovSoftwareUpdateService.class.getDeclaredMethod("systemStateChangeEventReceived", Message.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService,message);
    }

    @Test
    public void testOnUserInteractionTimerExpired() throws Exception{
        when(Message.obtain(null,MSG_USER_INTERACTION_TIMER_EXPIRED)).thenReturn(mock(Message.class));
        softwareUpdateService.onUserInteractionTimerExpired();
    }
    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        when(intent.hasExtra(ESM_SERVICE)).thenReturn(true);
        when(intent.getExtras()).thenReturn(mock(Bundle.class));
        when(intent.getExtras().getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(object, mContext, intent);
    }


    @Test
    public void testOnServiceConnected_innerClass() throws Exception{
        esmServiceConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    @Test
    public void testOnServiceDisconnected_innerClass() throws Exception{
        esmServiceConnection.onServiceDisconnected(mock(ComponentName.class));
    }

    @Test
    public void test_evConfigEventReceived_if() throws Exception{
        Method method = softwareUpdateService.getClass().getDeclaredMethod("evConfigEventReceived", Message.class);
        method.setAccessible(true);
        when(message.getData()).thenReturn(mock(Bundle.class));
        method.invoke(softwareUpdateService,message);
    }

    @Test
    public void test_evConfigEventReceived_else() throws Exception{
        Method method = softwareUpdateService.getClass().getDeclaredMethod("evConfigEventReceived", Message.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService,message);
    }

}