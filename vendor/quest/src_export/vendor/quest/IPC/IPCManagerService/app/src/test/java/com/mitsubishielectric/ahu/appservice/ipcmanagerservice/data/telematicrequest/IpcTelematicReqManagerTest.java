package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.telematicrequest;


import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Message;
import android.os.RemoteCallbackList;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.Util;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.IpcServiceManagerConstants;
import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.constants.PropertyValueConstant;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCString;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IipcMangerServiceListener;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManagerConstants;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TelematicSettingRequest;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

/**
 * @breif junit test class for the IpcTelematicReqManager.java
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({IpcTelematicReqManager.class,PropertyValueConstant.class,IpcManagerFormatter.class,Util.class})
public class IpcTelematicReqManagerTest {

    IpcTelematicReqManager ipcTelematicReqManager;

    @Mock
    Context context;

    @Mock
    PropertyValueConstant propertyValueConstant;


    @Mock
    IpcManagerFormatter ipcManagerFormatter;


    @Mock
    Util util;


     HashMap<Integer, RemoteCallbackList> mCallbackHashMap= new HashMap<>();

    RemoteCallbackList<IipcMangerServiceListener> callback;

    WeakReference<RemoteCallbackList<IipcMangerServiceListener>> mCallback;


    @Mock
    IipcMangerServiceListener iipcMangerServiceListener;

    @Mock
    TelematicSettingRequest telematicSettingRequest;

    Message message;

    Map<Integer, Integer> propertyValueMap = new HashMap<>();



    /**
     * Variable to store the value of kind
     */
    int kind;

    /**
     * Variable to store the value of propertyValue
     */
    int propertyValue;


    /**
     * Method to be called before a test case
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PropertyValueConstant.class);
        when(PropertyValueConstant.getInstance()).thenReturn(propertyValueConstant);
        PowerMockito.mockStatic(Util.class);
        when(Util.getInstance()).thenReturn(util);
        whenNew(IpcManagerFormatter.class).withArguments(propertyValueConstant).thenReturn(ipcManagerFormatter);
        ipcTelematicReqManager = IpcTelematicReqManager.getInstance();
        Whitebox.setInternalState(ipcTelematicReqManager,"mContext",context);
        Whitebox.setInternalState(ipcTelematicReqManager,"mPropertyValueMap",propertyValueMap);
    }
    /**
     * Test Method for setContext()
     */
    @Test
    public void test_setContext() {
        ipcTelematicReqManager.setContext(context);
    }

    /**
     * Test Method for setContext() Null case
     */
    @Test
    public void test_setContext_null() {
        ipcTelematicReqManager.setContext(null);
    }

    /**
     * Test Method for getStatus() Null case
     */
    @Test
    public void test_getStatus() {
        int kind = IpcManagerConstants.Kind.NAVIGATION_REPETITION;
        ipcTelematicReqManager.getStatus(kind);
    }

    @Test
    public void test_setStatus() {
        kind = IpcManagerConstants.Kind.LANGUAGE;
        propertyValue = 11;
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        ipcTelematicReqManager.setStatus(kind,propertyValue);
    }


    @Test
    public void test_setStatus_2() {
        kind = IpcManagerConstants.Kind.LANGUAGE;
        propertyValue = 11;
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        when(util.getIsIgnStatusOff()).thenReturn(true);
        when(util.getIsSendRequestAfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest2AfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest3AfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest4AfterIgnOn()).thenReturn(true);
        ipcTelematicReqManager.setStatus(kind,propertyValue);
    }

    @Test
    public void test_setStatus_3() {
        kind = IpcManagerConstants.Kind.LANGUAGE;
        propertyValue = 11;
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        when(util.getIsIgnStatusOff()).thenReturn(false);
        when(util.getIsSendRequestAfterIgnOn()).thenReturn(false);
        when(util.getIsSendRequest2AfterIgnOn()).thenReturn(false);
        when(util.getIsSendRequest3AfterIgnOn()).thenReturn(false);
        when(util.getIsSendRequest4AfterIgnOn()).thenReturn(false);
        when(util.getIsCanFailed()).thenReturn(false);
        when(util.isSendOnlySignal(kind)).thenReturn(false);
        when(util.getLanguageConstantValue(propertyValue)).thenReturn(IpcManagerConstants.LanguageId.ENGLISH);
        propertyValueMap.put(IpcManagerConstants.Kind.LANGUAGE, propertyValue);
        Whitebox.setInternalState(ipcTelematicReqManager,"mPropertyValueMap",propertyValueMap);
        ipcTelematicReqManager.setStatus(kind,propertyValue);
    }

    @Test
    public void test_subscribeServiceListener() {
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        when(util.getVehicleModelName()).thenReturn(IpcServiceManagerConstants.VehicleModel.VEHICLE_DT25);
        ipcTelematicReqManager.subscribeServiceListener(iipcMangerServiceListener);
    }

    @Test
    public void test_subscribeServiceListenerNull() {
        ipcTelematicReqManager.subscribeServiceListener(null);
    }

    @Test
    public void test_unsubscribeServiceListener() {
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        ipcTelematicReqManager.unsubscribeServiceListener(iipcMangerServiceListener);
    }

    @Test
    public void test_unsubscribeServiceListenerNull() {
        ipcTelematicReqManager.unsubscribeServiceListener(null);
    }

    @Test
    public void test_subscribeIpcServiceListener() {
        int propertyKind = 5;
        mCallbackHashMap.put(5,new
                RemoteCallbackList<>());
        Whitebox.setInternalState(ipcTelematicReqManager,"mCallbackHashMap",mCallbackHashMap);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        ipcTelematicReqManager.subscribeIpcServiceListener(propertyKind,iipcMangerServiceListener);
    }

    @Test
    public void test_subscribeIpcServiceListenerElse() {
        int propertyKind = 0;
        mCallbackHashMap.put(0,new
                RemoteCallbackList<>());
        Whitebox.setInternalState(ipcTelematicReqManager,"mCallbackHashMap", (Object[]) null);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        ipcTelematicReqManager.subscribeIpcServiceListener(propertyKind,iipcMangerServiceListener);
    }

    @Test
    public void test_unsubscribeIpcServiceListener() {
        int propertyKind = 5;
        mCallbackHashMap.put(5,new
                RemoteCallbackList<>());
        Whitebox.setInternalState(ipcTelematicReqManager,"mCallbackHashMap",mCallbackHashMap);
        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        ipcTelematicReqManager.unsubscribeIpcServiceListener(propertyKind,iipcMangerServiceListener);
    }

    @Test
    public void test_setTelematicSettingStatusRequest() {

        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        when(util.getIsIgnStatusOff()).thenReturn(false);
        when(util.getIsSendRequestAfterIgnOn()).thenReturn(false);
        when(util.getIsSendRequest2AfterIgnOn()).thenReturn(false);
        when(util.getIsSendRequest3AfterIgnOn()).thenReturn(false);
        when(util.getIsSendRequest4AfterIgnOn()).thenReturn(false);
        when(util.getIsCanFailed()).thenReturn(false);
        ipcTelematicReqManager.setTelematicSettingStatusRequest(telematicSettingRequest);
    }

    @Test
    public void test_setTelematicSettingStatusRequestElse() {

        PackageManager packageManager = mock(PackageManager.class);
        when(context.getPackageManager()).thenReturn(packageManager);
        when(packageManager.getNameForUid(any(int.class))).thenReturn("0000");
        when(util.getIsIgnStatusOff()).thenReturn(true);
        when(util.getIsSendRequestAfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest2AfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest3AfterIgnOn()).thenReturn(true);
        when(util.getIsSendRequest4AfterIgnOn()).thenReturn(true);
        when(util.getIsCanFailed()).thenReturn(true);
        ipcTelematicReqManager.setTelematicSettingStatusRequest(telematicSettingRequest);
    }

    @Test
    public void test_setTelematicSettingStatusByteRequest() {
        int signalType = 10;
        ipcTelematicReqManager.setTelematicSettingStatusByteRequest(signalType,telematicSettingRequest);
    }

    @Test
    public void test_setLastReqResult() {
        int requestResult = 3;
        ipcTelematicReqManager.setLastReqResult(requestResult);
    }

}
