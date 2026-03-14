/**
 * @file      TbmFotaHmiUpdateServiceTest.java
 * @brief     Test class for SoftwareUpdateService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreejith S
 */
package com.mitsubishielectric.ahu.app.tbmfotahmi;

import static com.google.common.base.CharMatcher.any;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;

import com.mitsubishielectric.ahu.app.tbmfotahmi.common.StatusBarManager;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.TbmFotaHmiConstants;
import com.mitsubishielectric.ahu.app.tbmfotahmi.common.UserInteractionManager;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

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

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;

/**
 * @brief test class for SoftwareUpdateService.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({PopupManager.class, ExtSrvManager.class, StatusBarSupport.class,LogUtility.class})
@PowerMockIgnore({"java.lang.*", "java.library.*"})
public class TbmFotaHmiUpdateServiceTest {

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     * Instance of SoftwareUpdateReceiver.
     */
    @Mock
    TbmFotaHmiUpdateReceiver mTbmFotaHmiUpdateReceiver;

    @Mock
    Bundle bundle;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;
    @Mock
    ExtSrvManager mExtSrvManager;

    @Mock
    StatusBarManager statusBarManager;

    @Mock
    Intent mIntent;
    /**
     *
     */
    /**
     * Instance of SoftwareUpdateService.
     */
//    @InjectMocks
    TbmFotaHmiUpdateService mTbmFotaHmiUpdateService;
    TbmFotaHmiUpdateService.EsmServiceConnection esmServiceConnection;

    public TbmFotaHmiUpdateServiceTest() throws NoSuchMethodException {
    }

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = mTbmFotaHmiUpdateService.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mTbmFotaHmiUpdateService);
    }

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mTbmFotaHmiUpdateService.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mTbmFotaHmiUpdateService, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(StatusBarSupport.class);
        PowerMockito.when(ExtSrvManager.getInstance()).thenReturn(mExtSrvManager);
        PowerMockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_TBM_HMI_FUNCTION_ID)).thenReturn(mLogUtility);
        Field field = StatusBarManager.class.getDeclaredField("mContext");

        field.setAccessible(true);
        field.set(StatusBarManager.getInstance(mContext),mContext);
        mTbmFotaHmiUpdateService = new TbmFotaHmiUpdateService();
        esmServiceConnection = mTbmFotaHmiUpdateService.new EsmServiceConnection();
//        setPrivateField("mLogUtility", mLogUtility);

    }

    @Test
    public void testOnBind() throws Exception {
        setPrivateField("mBindStatus",true);
        mTbmFotaHmiUpdateService.onBind(null);
    }

    /**
     * @brief This test method initialises ConnectionPolicyManager object
     */
    @Test
    public void testOnCreate() throws Exception {

        mTbmFotaHmiUpdateService.onCreate();
    }

    /**
     * Test menthod Called by the system to notify a Service that it is no longer used and is being removed.  The
     * service should clean up any resources it holds (threads, registered
     * receivers, etc) at this point.  Upon return, there will be no more calls
     * in to this Service object and it is effectively dead.  Do not call this method directly.
     */
    @Test
    public void testOnDestroy() throws Exception {
        mTbmFotaHmiUpdateService.onDestroy();
    }

    @Test
    public void testInitFotaHmiServiceStartup_if() throws Exception{
        Method method = TbmFotaHmiUpdateService.class.getDeclaredMethod("initTbmFotaHmiServiceStartup", Intent.class);
        method.setAccessible(true);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(mTbmFotaHmiUpdateService,mIntent);

    }

    @Test(expected = NullPointerException.class)
    public void testInitFotaHmiServiceStartup_else() throws Exception{
        Method method = TbmFotaHmiUpdateService.class.getDeclaredMethod("initTbmFotaHmiServiceStartup", Intent.class);
        method.setAccessible(true);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        mIntent = null;
//        when(mTbmFotaHmiUpdateService.getApplicationContext()).thenReturn(mContext);
        method.invoke(mTbmFotaHmiUpdateService,mIntent);

    }

    @Test
    public void testBindEsmService() throws Exception{
        Method method = TbmFotaHmiUpdateService.class.getDeclaredMethod("bindEsmService", Context.class);
        method.setAccessible(true);
        Intent intentExtService = new Intent(com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE);
        intentExtService.setClassName(ESM_PACKAGE, ESM_SERVICE);
        when(mContext.bindService(intentExtService,esmServiceConnection, Context.BIND_AUTO_CREATE)).thenReturn(true);
        method.invoke(mTbmFotaHmiUpdateService, mContext);
    }

    @Test
    public void testInitiateExtSrv() throws Exception{
        Method method = TbmFotaHmiUpdateService.class.getDeclaredMethod("initiateExtSrv", IBinder.class);
        method.setAccessible(true);
        IBinder binder=mock(IBinder.class);
        method.invoke(mTbmFotaHmiUpdateService,binder);
    }

    @Test
    public void testRegisterToExtendedServiceManager_if() throws Exception{
        IBinder binder = mock(IBinder.class);
        Method method = TbmFotaHmiUpdateService.class.getDeclaredMethod("registerToExtendedServiceManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaHmiUpdateService,binder);
    }

    @Test
    public void testRegisterToExtendedServiceManager_else() throws Exception{
        IBinder binder = mock(IBinder.class);
        Method method = TbmFotaHmiUpdateService.class.getDeclaredMethod("registerToExtendedServiceManager", IBinder.class);
        method.setAccessible(true);
        binder = null;
        method.invoke(mTbmFotaHmiUpdateService,binder);
    }

    @Test
    public void testOnServiceConnected() throws Exception{
        ServiceConnection serviceConnection = mock(ServiceConnection.class);
        IBinder binder = mock(IBinder.class);
        serviceConnection.onServiceConnected(null, binder);

        esmServiceConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    @Test
    public void testOnServiceDisconnected() throws Exception{

        esmServiceConnection.onServiceDisconnected(null);
    }

    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        when(mIntent.hasExtra(ESM_SERVICE)).thenReturn(true);
        when(mIntent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(object, mock(Context.class), mIntent);
    }

    @Test
    public void testShowTbmPopup_case1() throws Exception{
        when(bundle.getInt(TbmFotaHmiConstants.TBM_STATUS)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_START);
        Method method = mTbmFotaHmiUpdateService.getClass().getDeclaredMethod("showTbmPopup", Bundle.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaHmiUpdateService, bundle, true);
    }

    @Test
    public void testShowTbmPopup_case2() throws Exception{
        when(bundle.getInt(TbmFotaHmiConstants.TBM_STATUS)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_END);
        Method method = mTbmFotaHmiUpdateService.getClass().getDeclaredMethod("showTbmPopup", Bundle.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaHmiUpdateService,bundle,true);
    }

    @Test
    public void testShowTbmPopup_case3() throws Exception{
        when(bundle.getInt(TbmFotaHmiConstants.TBM_STATUS)).thenReturn(TbmFotaHmiConstants.POPUP_TBM_UPDATE_FAIL);
        Method method = mTbmFotaHmiUpdateService.getClass().getDeclaredMethod("showTbmPopup", Bundle.class, boolean.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaHmiUpdateService, bundle,true);
    }



    @Test
    public void testStopTimer() throws Exception{
        Method method = mTbmFotaHmiUpdateService.getClass().getDeclaredMethod("stopTimer", UserInteractionManager.class);
        method.setAccessible(true);
        method.invoke(mTbmFotaHmiUpdateService,mock(UserInteractionManager.class));
    }

    @Test
    public void testShowTbmUpdateCompletePopup_if() throws Exception{
        Method method = mTbmFotaHmiUpdateService.getClass().getDeclaredMethod("showTbmUpdateCompletePopup");
        method.setAccessible(true);
        method.invoke(mTbmFotaHmiUpdateService);
    }

}