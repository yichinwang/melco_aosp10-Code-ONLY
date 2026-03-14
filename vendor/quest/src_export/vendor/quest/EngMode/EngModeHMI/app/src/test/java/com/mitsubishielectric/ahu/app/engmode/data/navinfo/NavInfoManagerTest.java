/**
 * @file NavInfoManager.java
 * @brief Test class for NavInfoManager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Anagha PV
 * */
package com.mitsubishielectric.ahu.app.engmode.data.navinfo;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeHmiConstants;
import com.mitsubishielectric.ahu.app.engmode.data.config.VehicleCfgManager;
import com.mitsubishielectric.ahu.app.engmode.data.constant.EngModeServiceConstants;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.IRadioServiceInterface;
import com.tomtom.navinfo.INavInfoListener;
import com.tomtom.navinfo.INavInfoService;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;

/**
 * @brief Junit test class for the DdControlManager.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({NavInfoManager.class, INavInfoListener.Stub.class, ComponentName.class})
public class NavInfoManagerTest {

    /**
     * Variable to store instance of NavInfoManager .
     */
    NavInfoManager mNavInfoManager;

    /**
     * Object of mCallback .
     */
    Object mCallbackObject;

    /**
     * Variable to store instance of VehicleCfgManager .
     */
    VehicleCfgManager mVehicleCfgManager;

    /**
     * Variable to store instance of INavInfoService .
     */
    @Mock
    INavInfoService mINavInfoService;

    /**
     * Variable to store instance of ComponentName .
     */
    @Mock
    ComponentName componentName;

    /**
     * Variable to store instance of IBinder .
     */
    @Mock
    IBinder iBinder;

    /**
     * Variable to store instance of Context .
     */
    @Mock
    Context context;

    /**
     * @brief Method to be called before a test case.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.suppress(MemberMatcher.constructor(INavInfoListener.Stub.class));
        mNavInfoManager = NavInfoManager.getInstance();
        mCallbackObject = setField("mCallback");
    }

    /**
     * Method to setField
     */
    private Object setField(String fieldName) throws Exception {
        Field privateField = NavInfoManager.class.getDeclaredField(fieldName);
        privateField.setAccessible(true);
        return privateField.get(mNavInfoManager);
    }

    /**
     * Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected() throws Exception {
        when(INavInfoService.Stub.asInterface(iBinder)).thenReturn(mINavInfoService);
        mNavInfoManager.onServiceConnected(componentName, iBinder);
    }

    /**
     * Method to test onServiceConnected.
     */
    @Test
    public void test_onServiceConnected_catch() throws Exception {
        when(INavInfoService.Stub.asInterface(iBinder)).thenReturn(mINavInfoService);
        mNavInfoManager.onServiceConnected(componentName, iBinder);
        Mockito.doThrow(RemoteException.class).when(mINavInfoService).registerListener(any(INavInfoListener.class));
        mNavInfoManager.onServiceConnected(componentName, iBinder);
    }

    /**
     * Method to test onServiceDisconnected.
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        mNavInfoManager.onServiceDisconnected(componentName);
    }

    /**
     * Method to test bindNavInfoService.
     */
    @Test
    public void test_bindNavInfoService() {
        Whitebox.setInternalState(mNavInfoManager, "mVehicleCfgManager", mVehicleCfgManager);
//        when(mVehicleCfgManager.getByte(EngModeServiceConstants.VehicleConfigProxy
//                .PROXI_NAV_PRESENCE, mNavPresence)).thenReturn(1);
        Context context = mock(Context.class);
        mNavInfoManager.bindNavInfoService(context);
    }

    /**
     * Method to test onMapVersionAvailable.
     */
    @Test
    public void test_onMapVersionAvailable() throws Exception {
        Whitebox.invokeMethod(mCallbackObject, "onMapVersionAvailable", "null");

    }

    /**
     * Method to test getMapVersion.
     */
    @Test
    public void test_getMapVersion() throws Exception {
        mNavInfoManager.getMapVersion();
    }

    /**
     * Method to test unBindNavInfoService.
     */
    @Test
    public void test_unBindNavInfoService() throws Exception {
        Whitebox.setInternalState(mNavInfoManager, "mINavInfoService", mINavInfoService);
        mNavInfoManager.unBindNavInfoService(context);
    }

    /**
     * Method to test unBindNavInfoService.
     */
    @Test
    public void test_unBindNavInfoService_catch() throws Exception {
        Whitebox.setInternalState(mNavInfoManager, "mINavInfoService", mINavInfoService);
        mNavInfoManager.unBindNavInfoService(context);
        Mockito.doThrow(RemoteException.class).when(mINavInfoService).unregisterListener(any(INavInfoListener.class));
        mNavInfoManager.unBindNavInfoService(context);
    }

    /**
     * Method to test updateData.
     */
    @Test
    public void test_updateData() throws Exception {
        Whitebox.invokeMethod(mNavInfoManager, "updateData",
                EngModeHmiConstants.EngModeMainList.USB_INFORMATION_DEVICE_STATUS,
                EngModeHmiConstants.ENGMODE_STATUS_CONNECTED);

    }

}