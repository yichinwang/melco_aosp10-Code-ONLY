package com.mitsubishielectric.ahu.appservice.vehicleservice.data.ipcmanager;

import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.vehicleservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.vehicleservice.hvacservice.HvacServiceManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcManagerTelematicRequestInterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.Iipcmanagerserviceinterface;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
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
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;

import static org.mockito.Mockito.*;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

@RunWith(RobolectricTestRunner.class)
@PrepareForTest({HvacServiceManager.class, ScreenResolution.class, Iipcmanagerserviceinterface.Stub.class})
@PowerMockIgnore({ "org.mockito.*", "android.*","androidx.*", "org.powermock.*"})
public class IpcInterfaceManagerTest {

    @Rule
    public PowerMockRule powerMockRule = new PowerMockRule();

    IpcInterfaceManager sInstance;
    @Mock
    Context mContext;
    @Mock
    LogUtility mLogUtility;
    @Mock
    IipcManagerTelematicRequestInterface mIpcServiceCallback;
    ArrayList<IIpcInterfaceManagerListener> mIpcInterfaceManagerListeners = new ArrayList<>();
    @Mock
    HashMap<Integer, Integer> mPropertyValueMap;
    @Mock
    IipcMangerServiceListener.Stub mIpcMangerServiceListener;

    @Mock
    IIpcInterfaceManagerListener iIpcInterfaceManagerListener;

    @Mock
    Iipcmanagerserviceinterface mIpcService;

    @Mock
    TelematicSettingRequest telematicSettingRequest;

    /**
     * @param fieldName : name of the data member
     * @param value     : value of the data member
     * @brief Private Method used to initialize the data members in EtFormatter class
     */

    private void setPrivateField(String fieldName, Object value) throws Exception {
        Field privateField = sInstance.getClass().getDeclaredField(fieldName);
        privateField.setAccessible(true);
        privateField.set(sInstance, value);

    }

    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        mIpcInterfaceManagerListeners.add(iIpcInterfaceManagerListener);
        suppress(constructor(IipcMangerServiceListener.Stub.class));
        sInstance = IpcInterfaceManager.getInstance();
        setPrivateField("mIpcInterfaceManagerListeners", mIpcInterfaceManagerListeners);
        setPrivateField("mIpcServiceCallback", mIpcServiceCallback);
    }

    @Test(expected = Exception.class)
    public void testGetInstance() throws Exception {
        when(mLogUtility.getLogUtilityInstance(anyInt())).thenReturn(null);
        IpcInterfaceManager result = IpcInterfaceManager.getInstance();
        Assert.assertEquals(null, result);
    }

    @Test
    public void testSubscribeIpcListener() throws Exception {
        sInstance.subscribeIpcListener(null);
    }

    @Test
    public void testBindIpcManagerService() throws Exception {
        sInstance.bindIpcManagerService(mContext);
    }

    @Test
    public void testSetStatus() throws Exception {
        sInstance.setStatus(0, 0);
    }

    /**
     * @brief Method to test setStatus() with vehicle model DT25.
     */
    @Test
    public void test_setStatus_dT25() throws Exception {
        Util util = new Util();
        util.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                VsmServiceInterfaceConstants.VehicleModel.DT);
        util.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR,
                VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE);
        sInstance.setStatus(0, 0);
    }


    /**
     * @brief Method to test setTelematicSettingStatusRequest().
     */
    @Test
    public void test_setTelematicSettingStatusRequest() throws Exception {
        sInstance.setTelematicSettingStatusRequest(0, new byte[]{(byte) 0});
    }

    /**
     * @brief Method to test setTelematicSettingStatusRequest() with vehicle
     * model DT25.
     */
    @Test
    public void test_setTelematicSettingStatusRequest_dT25() throws Exception {
        testIpcMangerServiceListener();
        sInstance.setTelematicSettingStatusRequest(0, new byte[]{(byte) 0});
    }

    @Test
    public void testOnServiceConnected() throws Exception {
        ComponentName componentName=mock(ComponentName.class);
        IBinder mBinder=mock(IBinder.class);
        PowerMockito.mockStatic(Iipcmanagerserviceinterface.Stub.class);

        when(Iipcmanagerserviceinterface.Stub.asInterface(mBinder)).thenReturn(mIpcService);

        when(mIpcService.getBinderForTelematicRequest()).thenReturn(mIpcServiceCallback);
        sInstance.onServiceConnected(componentName, mBinder);
        sInstance.onServiceDisconnected(componentName);
    }

    /**
     * @brief Method to test onServiceDisconnected().
     */
    @Test
    public void test_onServiceDisconnected() throws Exception {
        sInstance.onServiceDisconnected(null);
    }

    @Test
    public void testIpcMangerServiceListener() throws Exception {
        Field mIpcMangerServiceListener=sInstance.getClass().getDeclaredField("mIpcMangerServiceListener");
        mIpcMangerServiceListener.setAccessible(true);
        Object obj=mIpcMangerServiceListener.get(sInstance);
        Method method=obj.getClass().getDeclaredMethod("notifyStatus",int.class,int.class);

        method.setAccessible(true);

        method.invoke(obj,2,3);

        method=obj.getClass().getDeclaredMethod("notifyAllStatus", TelematicSettingRequest.class);

        method.setAccessible(true);

        method.invoke(obj,telematicSettingRequest);
        Util util = new Util();
        util.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_VEHICLE_MODEL,
                VsmServiceInterfaceConstants.VehicleModel.DT);
        util.setPropertyValueMap(VsmServiceInterfaceConstants.Kind.PROXI_MODEL_YEAR,
                VsmServiceInterfaceConstants.ModelYear.TWENTYFIVE);

        method=obj.getClass().getDeclaredMethod("notifyStatusWithRequestRes", int.class,int.class,int.class);

        method.setAccessible(true);

        method.invoke(obj,1,1,1);
    }



    @Test
    public void testcheckCountryCode() throws Exception {
        for(int i=1;i<160;i++) {
            sInstance.checkCountryCode(i);
        }
    }
}