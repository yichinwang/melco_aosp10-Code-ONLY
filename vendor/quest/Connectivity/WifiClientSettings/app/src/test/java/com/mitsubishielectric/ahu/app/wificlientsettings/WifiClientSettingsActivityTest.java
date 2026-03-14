/*
package com.mitsubishielectric.ahu.app.wificlientsettings;

import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.CAMPAIGN_STATUS_CODE;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.NO_TBM;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.SCAN_RESULT;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.VEHICLE_MODEL_STATUS;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_AP_DISABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_AP_ENABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_STA_DISABLED;
import static com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants.WC_STA_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.CMS_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.IBinder;
import android.preference.PreferenceManager;

import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IIsmServiceListener;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata.IsmManager;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view.WiFiClientSettingsReceiver;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;



@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, VehiclePowerServiceManager.class, IsmManager.class, ExtSrvManager.class})
public class WifiClientSettingsActivityTest {


    */
/**
     * Instance of LogUtility.
     *//*

    @Mock
    LogUtility mLogUtility;

    @Mock
    WifiClientSettingsActivity mWifiClientSettingsActivity;

    @Mock
    IWifiModeCallback iWifiModeCallback;

    @Mock
    VehiclePowerServiceManager vehiclePowerServiceManager;

    @Mock
    IsmManager mIsmManager;

    @Mock
    ExtSrvManager extSrvManager;

    @Mock
    ServiceConnection serviceConnection;

    WifiClientSettingsActivity.Cmsserviceconnection cmsserviceconnection;

    @Mock
    SharedPreferences sharedPreferences;

    @Mock
    Context context;

    WifiClientSettingsActivity wifiClientSettingsActivitySpy;


    */
/*
     * Method for getting inner class object*//*

    public Object getInnerClass(String fieldName) throws Exception{
        Field field = WifiClientSettingsActivity.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.get(mWifiClientSettingsActivity);
    }
    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = WifiClientSettingsActivity.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mWifiClientSettingsActivity, value);
    }

    @Before
    public void setup() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(IsmManager.class);
        PowerMockito.mockStatic(ExtSrvManager.class);
        PowerMockito.mockStatic(VehiclePowerServiceManager.class);
//        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        Mockito.when(LogUtility.getLogInstance()).thenReturn(mLogUtility);
        Mockito.when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        Mockito.when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        PowerMockito.when(IsmManager.getInstance(mock(IIsmServiceListener.class), mock(Context.class))).thenReturn(mIsmManager);
        Mockito.when(VehiclePowerServiceManager.getInstance()).thenReturn(vehiclePowerServiceManager);

        mWifiClientSettingsActivity = new WifiClientSettingsActivity();
        wifiClientSettingsActivitySpy = spy(mWifiClientSettingsActivity);
        setPrivateField("mLogUtility", mLogUtility);
        setPrivateField("mIsmManager", mock(IsmManager.class));
        serviceConnection = mock(ServiceConnection.class);
        cmsserviceconnection = mWifiClientSettingsActivity.new Cmsserviceconnection();
    }

    @Test
    public void testOnAppStateChanged_mWifiModeCallback_case1() throws Exception{
        Object object = getInnerClass("mWifiModeCallback");
        Method method = object.getClass().getDeclaredMethod("onApStateChanged", int.class);
        method.setAccessible(true);
        method.invoke(object, WC_AP_DISABLED);
    }

    @Test
    public void testOnAppStateChanged_mWifiModeCallback_case2() throws Exception{
        Object object = getInnerClass("mWifiModeCallback");
        Method method = object.getClass().getDeclaredMethod("onApStateChanged", int.class);
        method.setAccessible(true);
        method.invoke(object, WC_AP_ENABLED);
    }

    @Test
    public void testOnAppStateChanged_mWifiModeCallback_caseDefault() throws Exception{
        Object object = getInnerClass("mWifiModeCallback");
        Method method = object.getClass().getDeclaredMethod("onApStateChanged", int.class);
        method.setAccessible(true);
        method.invoke(object, 0);
    }

    @Test
    public void testOnStaStateChanged_mWifiModeCallback_case1() throws Exception{
        Object object = getInnerClass("mWifiModeCallback");
        Method method = object.getClass().getDeclaredMethod("onStaStateChanged", int.class);
        method.setAccessible(true);
        method.invoke(object,WC_STA_ENABLED);

    }
    @Test
    public void testOnStaStateChanged_mWifiModeCallback() throws Exception{
        Object object = getInnerClass("mWifiModeCallback");
        Method method = object.getClass().getDeclaredMethod("onStaStateChanged", int.class);
        method.setAccessible(true);
        method.invoke(object,WC_STA_DISABLED);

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
    public void testOnReceive_mExtSrvMgnBroadcastReceiver() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        Intent intent = mock(Intent.class);
        intent.putExtras(mock(Bundle.class));
        Bundle bundle = mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        when(extSrvManager.getService(com.mitsubishielectric.ahu.efw.lib.common.Const.VEHICLE_POWER_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(object, mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver_ifIfElse() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        Intent intent = mock(Intent.class);
        intent.putExtras(mock(Bundle.class));
        Bundle bundle = mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        when(bundle.getBinder(ESM_SERVICE)).thenReturn(mock(IBinder.class));
        when(extSrvManager.getService(CMS_SERVICE)).thenReturn(mock(IBinder.class));
        method.invoke(object, mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver_ifElse() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        Intent intent = mock(Intent.class);
        intent.putExtras(mock(Bundle.class));
        Bundle bundle = mock(Bundle.class);
        when(intent.getExtras()).thenReturn(bundle);
        method.invoke(object, mock(Context.class), intent);
    }

    @Test
    public void testOnReceive_mExtSrvMgnBroadcastReceiver_else() throws Exception{
        Object object = getInnerClass("mExtSrvMgnBroadcastReceiver");
        Method method = object.getClass().getDeclaredMethod("onReceive", Context.class, Intent.class);
        method.setAccessible(true);
        Intent intent = mock(Intent.class);
        intent.putExtras(mock(Bundle.class));
        Bundle bundle = mock(Bundle.class);
        method.invoke(object, mock(Context.class), intent);
    }




    @Test
    public void testOnNewIntent_ifIf() throws Exception{
        Intent intent = mock(Intent.class);
        when(intent.getStringExtra(CAMPAIGN_STATUS_CODE)).thenReturn("notbm");
        mWifiClientSettingsActivity.onNewIntent(intent);
    }

    @Test
    public void testOnNewIntent_ifElse() throws Exception{
        Intent intent = mock(Intent.class);
        when(intent.getStringExtra(CAMPAIGN_STATUS_CODE)).thenReturn(null);
        mWifiClientSettingsActivity.onNewIntent(intent);
    }

    @Test
    public void testOnNewIntent_else() throws Exception{
        mWifiClientSettingsActivity.onNewIntent(null);
    }

    @Test
    public void testOnClose() throws Exception{
        mWifiClientSettingsActivity.onClose();
    }

    @Test
    public void testSwitchToHostMode() throws Exception{
        mWifiClientSettingsActivity.switchToHostMode();
    }

    @Test
    public void testAddBaseFragment() throws Exception{
        Method method = mWifiClientSettingsActivity.getClass().getDeclaredMethod("addBasefragment");
        method.setAccessible(true);
        method.invoke(mWifiClientSettingsActivity);
    }

    @Test
    public void testDisplayApkService() throws Exception{
        Method method = mWifiClientSettingsActivity.getClass().getDeclaredMethod("displayApkVersion");
        method.setAccessible(true);
        method.invoke(mWifiClientSettingsActivity);
    }

    @Test
    public void testBindCmsService() throws Exception{
        Method method = mWifiClientSettingsActivity.getClass().getDeclaredMethod("bindCmsservice", Context.class);
        method.setAccessible(true);

        method.invoke(mWifiClientSettingsActivity, mock(Context.class));
    }

    @Test
    public void testOnServiceConnected_CmsServiceConnection() throws Exception{
//        dmsServiceConnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
*/
/*        Method method = WifiClientSettingsActivity.Cmsserviceconnection.class.getDeclaredMethod("onServiceConnected", ComponentName.class, IBinder.class);
        method.setAccessible(true);
        method.invoke(mWifiClientSettingsActivity,mock(ComponentName.class),mock(IBinder.class));*//*

        cmsserviceconnection.onServiceConnected(mock(ComponentName.class), mock(IBinder.class));
    }

    @Test
    public void testOnServiceDisconnected_CmsServiceConnectino() throws Exception{
        cmsserviceconnection.onServiceDisconnected(mock(ComponentName.class));
    }

    @Test
    public void testRegisterToCms() throws Exception{
        Method method = mWifiClientSettingsActivity.getClass().getDeclaredMethod("registerToCms");
        method.setAccessible(true);
        when(ExtSrvManager.getInstance().getService(CMS_SERVICE)).thenReturn(null);
        method.invoke(mWifiClientSettingsActivity);
    }

    @Test
    public void testRegisterWifiExitFilters() throws Exception{
        Method method = mWifiClientSettingsActivity.getClass().getDeclaredMethod("registerWifiExitFilters");
        method.setAccessible(true);
        method.invoke(mWifiClientSettingsActivity);
    }

    @Test
    public void testUnregisterWifiExitReceiver() throws Exception{
        mWifiClientSettingsActivity.unRegisterWifiExitReceivers(mock(WiFiClientSettingsReceiver.class));

    }

    @Test
    public void testOnDestroy() throws Exception{
        mWifiClientSettingsActivity.onDestroy();
    }

    @Test
    public void testSetStatusValue() throws Exception{
        Method method = mWifiClientSettingsActivity.getClass().getDeclaredMethod("setStatusValue", boolean.class);
        method.setAccessible(true);
        SharedPreferences sharedPreferences = mock(SharedPreferences.class);
        when(PreferenceManager.getDefaultSharedPreferences(context)).thenReturn(sharedPreferences);
        when(sharedPreferences.edit()).thenReturn(mock(SharedPreferences.Editor.class));
        method.invoke(mWifiClientSettingsActivity, true);
    }

    @Test
    public void testOnPause() throws Exception{
        mWifiClientSettingsActivity.onStop();
    }

    @Test
    public void testOnStop() throws Exception{
        mWifiClientSettingsActivity.onStop();
    }

    @Test
    public void testOnResume() throws Exception{
        mWifiClientSettingsActivity.onResume();
    }

    @Test
    public void testOnStart() throws Exception{
        mWifiClientSettingsActivity.onStart();
    }

    @Test
    public void testSetVehicleValue() throws Exception{
        mWifiClientSettingsActivity.setVehicleValue("model");
    }

    @Test
    public void testGetVehicleValue() throws Exception{
        mWifiClientSettingsActivity.getVehicleValue();
    }

    @Test
    public void testOnCreate() throws Exception{

        Bundle bundle = mock(Bundle.class);
//        context = mock(Context.class);
//        when(wifiClientSettingsActivitySpy.getApplicationContext()).thenReturn(context);
//        doNothing().when(wifiClientSettingsActivitySpy).onCreate(mock(Bundle.class));
//        Whitebox.invokeMethod(mWifiClientSettingsActivity,"onCreate",bundle);
        mWifiClientSettingsActivity.onCreate(bundle);
    }

}
*/
