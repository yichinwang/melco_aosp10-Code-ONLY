package com.mitsubishielectric.ahu.app.wificlientsettings.domain.hmidata;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.spy;
import static org.powermock.api.mockito.PowerMockito.when;

import android.content.Context;

import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WiFiDetailsModel;
import com.mitsubishielectric.ahu.app.wificlientsettings.domain.model.WifiClientData;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;

@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, WifiClientSettingsUtilities.class,WifiClientData.class,ExternalInputKeyManager.class, VehicleConfigManager.class, ScreenResolution.class})
public class ExternalInputKeyInterfaceServiceManagerTest {

    /**
     * Variable to store object of LogUtility
     */
    @Mock
    LogUtility mLoggerInstance;

    @Mock
    ExternalInputKeyInterfaceServiceManager mExternalInputKeyInterfaceServiceManager;

    @Mock
    VehicleConfigManager vehicleConfigManager;

    @Mock
    ExternalInputKeyManager externalInputKeyManager;


    private void setPrivateField( String fieldName, Object value ) throws NoSuchFieldException,
            IllegalAccessException {
        Field field = mExternalInputKeyInterfaceServiceManager.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(mExternalInputKeyInterfaceServiceManager, value);
    }
    /**
     * @brief Method that run before @Test method.
     */
    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ExternalInputKeyManager.class);
        PowerMockito.mockStatic(VehicleConfigManager.class);
        PowerMockito.mockStatic(ScreenResolution.class);
        PowerMockito.mockStatic(WifiClientData.class);
        PowerMockito.mockStatic(WifiClientSettingsUtilities.class);
        when(LogUtility.getLogInstance()).thenReturn(mLoggerInstance);
        when(LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID))
                .thenReturn(mLoggerInstance);
        when(VehicleConfigManager.getInstance()).thenReturn(vehicleConfigManager);
        mExternalInputKeyInterfaceServiceManager = ExternalInputKeyInterfaceServiceManager.getInstance();
    }

    @Test
    public void testSetServiceEventHandler() throws Exception{
        mExternalInputKeyInterfaceServiceManager.setServiceEventHandler();
    }

    @Test
    public void testRegisterHkBackBtn_if() throws Exception{
        Context context = mock(Context.class);
        when(WifiClientData.getVehicleModel()).thenReturn(WifiClientSettingsHmiConstants.VEHICLE_DS);
        when(WifiClientSettingsUtilities.getScreenSize(context)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        setPrivateField("mContext", context);
        setPrivateField("mSupportedVehicle",true);
        setPrivateField("mExternalInputKeyManager",mock(ExternalInputKeyManager.class));
        mExternalInputKeyInterfaceServiceManager.registerHkBackBtn();
    }
    @Test
    public void testRegisterHkBackBtn_else() throws Exception{
        Context context = mock(Context.class);
        when(WifiClientData.getVehicleModel()).thenReturn("");
        when(WifiClientSettingsUtilities.getScreenSize(context)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        setPrivateField("mContext", context);
        setPrivateField("mSupportedVehicle",true);
        setPrivateField("mExternalInputKeyManager",mock(ExternalInputKeyManager.class));
        mExternalInputKeyInterfaceServiceManager.registerHkBackBtn();
    }

    @Test
    public void testRegisterHkBackBtn_ifElse() throws Exception{
        Context context = mock(Context.class);
        when(WifiClientData.getVehicleModel()).thenReturn("");
        when(WifiClientSettingsUtilities.getScreenSize(context)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        setPrivateField("mContext", context);
        setPrivateField("mSupportedVehicle",true);
        setPrivateField("mExternalInputKeyManager",null);
        mExternalInputKeyInterfaceServiceManager.registerHkBackBtn();
    }

    @Test
    public void testUnregisterHkBackBtn_if() throws Exception{
        Context context = mock(Context.class);
        when(WifiClientData.getVehicleModel()).thenReturn(WifiClientSettingsHmiConstants.VEHICLE_DS);
        when(WifiClientSettingsUtilities.getScreenSize(context)).thenReturn(CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR);
        setPrivateField("mContext", context);
        WifiClientData.setVehicleModel(WifiClientSettingsHmiConstants.VEHICLE_DS);
        when(ScreenResolution.getInstance(context)).thenReturn(mock(ScreenResolution.class));
        setPrivateField("mExternalInputKeyManager",mock(ExternalInputKeyManager.class));
        mExternalInputKeyInterfaceServiceManager.unRegisterHkBackBtn();
    }


    @Test
    public void testUnregisterHkBackBtn_else() throws Exception{
        Context context = mock(Context.class);
        ExternalInputKeyInterfaceServiceManager externalInputKeyInterfaceServiceManagerSpy = spy(mExternalInputKeyInterfaceServiceManager);
        when(WifiClientData.getVehicleModel()).thenReturn("");
        setPrivateField("mContext", context);
        WifiClientData.setVehicleModel(WifiClientSettingsHmiConstants.VEHICLE_DS);
        when(ScreenResolution.getInstance(context)).thenReturn(mock(ScreenResolution.class));
        setPrivateField("mExternalInputKeyManager",mock(ExternalInputKeyManager.class));
        mExternalInputKeyInterfaceServiceManager.unRegisterHkBackBtn();
    }

    @Test
    public void testNotifyScreenOffStatus_if() throws Exception{
        Context context = mock(Context.class);
        when(WifiClientData.getVehicleModel()).thenReturn(WifiClientSettingsHmiConstants.VEHICLE_DS);
        setPrivateField("mRegHkBtnStatus",true);
        mExternalInputKeyInterfaceServiceManager.notifyScreenOffStatus(false);
    }
    @Test
    public void testNotifyScreenOffStatus_else() throws Exception{
        when(WifiClientData.getVehicleModel()).thenReturn(WifiClientSettingsHmiConstants.VEHICLE_DS);
        setPrivateField("mScreenOnHkUnSub",true);
        mExternalInputKeyInterfaceServiceManager.notifyScreenOffStatus(true);
    }

    @Test
    public void testOnExtServiceConnected() throws Exception{
        mExternalInputKeyInterfaceServiceManager.onExtServiceConnected(mock(Context.class));
    }

    @Test
    public void testAddMainModelNotifyListener() throws Exception{
        mExternalInputKeyInterfaceServiceManager.addMainModelNotifyListener(mock(WiFiDetailsModel.class));
    }


    @Test
    public void testIsHkSupportedVehicle_else() throws Exception{
        when(WifiClientData.getVehicleModel()).thenReturn(WifiClientSettingsHmiConstants.VEHICLE_DS);
        Method method = ExternalInputKeyInterfaceServiceManager.class.getDeclaredMethod("isHkSupportedVehicle");
        method.setAccessible(true);
        boolean result= (boolean) method.invoke(mExternalInputKeyInterfaceServiceManager);
        Assert.assertEquals(false, result);
    }

    @Test
    public void testSetHkExtRunnable_if() throws Exception{
        Method method = ExternalInputKeyInterfaceServiceManager.class.getDeclaredMethod("setHkExtRunnable", int.class, Runnable.class);
        method.setAccessible(true);
        method.invoke(mExternalInputKeyInterfaceServiceManager,1, mock(Runnable.class));
    }
    @Test
    public void testSetHkExtRunnable_else() throws Exception{
        Method method = ExternalInputKeyInterfaceServiceManager.class.getDeclaredMethod("setHkExtRunnable", int.class, Runnable.class);
        method.setAccessible(true);
        method.invoke(mExternalInputKeyInterfaceServiceManager,1, null);

    }

    @Test
    public void testRemoveHkExtRetry_if() throws Exception{
        Method method = ExternalInputKeyInterfaceServiceManager.class.getDeclaredMethod("removeHkExtRetry", int.class);
        method.setAccessible(true);
        method.invoke(mExternalInputKeyInterfaceServiceManager,1123456);
    }

    @Test
    public void testRemoveHkExtRetry_else() throws Exception{
        HashMap<Integer, Runnable> mExternalKeyRunnableWc = mock(HashMap.class);
        setPrivateField("mExternalKeyRunnableWc",mExternalKeyRunnableWc);
        when(mExternalKeyRunnableWc.get(1)).thenReturn(mock(Runnable.class));
        Method method = ExternalInputKeyInterfaceServiceManager.class.getDeclaredMethod("removeHkExtRetry", int.class);
        method.setAccessible(true);
        method.invoke(mExternalInputKeyInterfaceServiceManager,1);
    }

    @Test
    public void testRun_KeyRetryAction() throws Exception{
    }
}
