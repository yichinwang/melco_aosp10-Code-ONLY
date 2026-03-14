/**
 * @file      SoftwareUpdateServiceTest.java
 * @brief     Test class for SoftwareUpdateService
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Roney Joseph
 */
package com.mitsubishielectric.ahu.app.fotahmi;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.IBinder;

import com.mitsubishielectric.ahu.app.fotahmi.domain.model.ism.IsmManager;
import com.mitsubishielectric.ahu.app.fotahmi.presentation.presenter.SoftwareUpdatePopupPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.DdControlServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * @brief test class for SoftwareUpdateService.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, MenuBarSupport.class, VehicleConfigManager.class, ExtSrvManager.class, VehiclePowerManager.class, IsmManager.class,SoftwareUpdatePopupPresenter.class})
public class SoftwareUpdateServiceTest {

    /**
     * Instance of SoftwareUpdateReceiver.
     */
    @Mock
    SoftwareUpdateReceiver mSoftwareUpdateReceiver;

    /**
     * Instance of SoftwareUpdateService.
     */
    @Mock
    SoftwareUpdateService softwareUpdateService;

    @Mock
    SoftwareUpdatePopupPresenter softwareUpdatePopupPresenter;

    /**
     * Instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    @Mock
    Context context;

    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    VehicleConfigManager vehicleConfigManager;

    SoftwareUpdateService.EsmServiceConnection esmServiceConnection;

    /*
     * Method for getting inner class object*/
    public Object getInnerClass(String fieldName) throws Exception{
        Field field = SoftwareUpdateService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(softwareUpdateService);
    }

    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = SoftwareUpdateService.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(softwareUpdateService, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws IllegalAccessException, InstantiationException, NoSuchFieldException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(SoftwareUpdatePopupPresenter.class);
        PowerMockito.mockStatic(MenuBarSupport.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        when(LogUtility.getLogUtilityInstance(LogUtility.FOTA_HMI_FUNCTION_ID))
                .thenReturn(mLogUtility);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        when(SoftwareUpdatePopupPresenter.getInstance()).thenReturn(softwareUpdatePopupPresenter);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        softwareUpdateService = new SoftwareUpdateService();
        setPrivateField("mVehiclePowerManager",mock(VehiclePowerManager.class));
        setPrivateField("mBindStatus",true);
        setPrivateField("mEsmServiceConnection", mock(SoftwareUpdateService.EsmServiceConnection.class));
        SoftwareUpdateService.EsmServiceConnection esmServiceConnection = mock(SoftwareUpdateService.EsmServiceConnection.class);
        Intent intentExtService = new Intent(com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE);
        when(context.bindService(intentExtService,esmServiceConnection,Context.BIND_AUTO_CREATE)).thenReturn(true);
    }


    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        Intent intent = mock(Intent.class);
        when(intent.hasExtra(ESM_SERVICE)).thenReturn(true);
        method.invoke(object,mock(Context.class), intent);
    }

    @Test
    public void testOnAppStart_mVehiclePowerServiceListener() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppRestart_mVehiclePowerServiceListener() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppRestart");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppStop_mVehiclePowerServiceListener() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppStop");
        method.setAccessible(true);
        method.invoke(object);
    }

    @Test
    public void testOnAppResume_mVehiclePowerServiceListener() throws Exception{
        Object object = getInnerClass("mVehiclePowerServiceListener");
        Method method = object.getClass().getDeclaredMethod("onAppResume");
        method.setAccessible(true);
        method.invoke(object);
    }



    @Test
    public void testOnBind() throws Exception {
        IBinder result = softwareUpdateService.onBind(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief This test function is called when service starts.
     */
    @Test
    public void testOnStartCommand() throws Exception {
        int result = softwareUpdateService.onStartCommand(null, 0, 0);
        Assert.assertNotEquals(0, result);
    }

    @Test
    public void testInitFotaHmiServiceStartup() throws Exception{

        Intent intent = mock(Intent.class);
        Bundle bundle= mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        Method method = SoftwareUpdateService.class.getDeclaredMethod("initFotaHmiServiceStartup", Intent.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, intent);
    }

    /**
     * @brief This test method initialises ConnectionPolicyManager object
     */
    @Test
    public void testOnCreate() throws Exception {
        softwareUpdateService.onCreate();
    }

    @Test
    public void testInitiateExtSrv() throws Exception{
        Method method = SoftwareUpdateService.class.getDeclaredMethod("initiateExtSrv", IBinder.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, mock(IBinder.class));
    }

    @Test
    public void testConnectToVehicleConfigManager() throws Exception{
        Method method = SoftwareUpdateService.class.getDeclaredMethod("connectToVehicleConfigManager", IBinder.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, mock(IBinder.class));
    }

    /**
     * Test menthod Called by the system to notify a Service that it is no longer used and is being removed.  The
     * service should clean up any resources it holds (threads, registered
     * receivers, etc) at this point.  Upon return, there will be no more calls
     * in to this Service object and it is effectively dead.  Do not call this method directly.
     */
    @Test
    public void testOnDestroy() throws Exception {
        softwareUpdateService.onDestroy();
    }

    @Test
    public void testBindEsmService() throws Exception{
        Method method = SoftwareUpdateService.class.getDeclaredMethod("bindEsmService", Context.class);
        method.setAccessible(true);
        method.invoke(softwareUpdateService, context);
    }

    @Test
    public void testOnServiceConnected() throws Exception{
        esmServiceConnection = softwareUpdateService.new EsmServiceConnection();
        esmServiceConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }
}