/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.fca.ahu.lib.userdatamanagerlib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.everythingDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import android.os.Binder;
import android.os.RemoteException;

import com.fca.ahu.lib.userdatamanagerlib.UserDataManager;
import com.fca.uconnect.PropertyNotSupported;
import com.fca.uconnect.managers.IUserDataManager.BTProfile;
import com.fca.uconnect.managers.IUserDataManager.FCAIUserDataCallback;
import com.fca.uconnect.managers.IUserDataManager.PhoneCallStatus;
import com.fca.uconnect.managers.IUserDataManager.USBPortUsage;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFcaUserDataService;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback.Stub;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@RunWith(PowerMockRunner.class)
@PrepareForTest({UserDataManager.class, Binder.class})
@SuppressStaticInitializationFor({"android.os.Binder"})
public class UserDataManagerTest {

    private class FCACallbackMock implements FCAIUserDataCallback {
        public void onProjectionStatusChange(boolean isProjectionActive) {}

        public void onPowerPlugLoadChange(String plugID, float loadValue) {}

        public void onUSBPortUsageChange(String usbID, USBPortUsage usage) {}

        public void onBTDeviceStatusChange(String deviceID, BTProfile btProfile, boolean isConnected) {}

        public void onPhoneCallStatusChange(String deviceID, PhoneCallStatus phoneCallStatus) {}
    };

    @Mock private IFcaUserDataService mUserDataServiceMock;
    @Mock FCAIUserDataCallback mFcaCallbackMock;

    private UserDataManager mUserDataManager = null;

    IFCAIUserDataCallback mAidlCallback;

    private final String CAE_API_VERSION = "3.2";
    private final String AIDL_CALLBACK_VARIABLE_NAME = "mFcaUserDataCallback_aidl";
    private final String CONVERT_MAP_TO_ENUM_METHOD_NAME = "convertOrdinalMapToEnum";
    private final String FCA_CALLBACKS_VARIABLE_NAME = "mFcaUserDataCallbacks";

    @Before
    public void createManagerInstance() {
        suppress(everythingDeclaredIn(Binder.class));

        mUserDataManager = new UserDataManager(mUserDataServiceMock);
        mAidlCallback = Whitebox.getInternalState(mUserDataManager, AIDL_CALLBACK_VARIABLE_NAME);
    }

    @Test
    public void REF_19465_UT_001_constructor() {
        assertNotNull(mUserDataManager);
    }

    @Test
    public void REF_19465_UT_002_getManagerVersion() {
        String version = mUserDataManager.getManagerVersion();

        assertEquals("Wrong CAE API version.", CAE_API_VERSION, version);
    }

    @Test
    public void REF_19465_UT_003_getProjectionStatus() throws Exception {
        when(mUserDataServiceMock.getProjectionStatus()).thenReturn(true);

        assertTrue(mUserDataManager.getProjectionStatus());
    }

    @Test
    public void REF_19465_UT_004_getProjectionStatus_RemoteException() throws Exception {
        when(mUserDataServiceMock.getProjectionStatus()).thenThrow(RemoteException.class);

        assertFalse(mUserDataManager.getProjectionStatus());
    }

    @Test
    public void REF_19465_UT_005_getUSBPowerLoadStatus() throws Exception {
        Map<String, Float> expected = new HashMap<>();
        expected.put("Usb port", 0.0f);
        when(mUserDataServiceMock.getUSBPowerLoadStatus()).thenReturn(expected);

        Map<String, Float> res = mUserDataManager.getUSBPowerLoadStatus();

        assertEquals(expected, res);
    }

    @Test
    public void REF_19465_UT_006_getUSBPowerLoadStatus_RemoteException() throws Exception {
        when(mUserDataServiceMock.getUSBPowerLoadStatus()).thenThrow(RemoteException.class);

        Map res = mUserDataManager.getUSBPowerLoadStatus();

        assertTrue(res.isEmpty());
    }

    @Test
    public void REF_19465_UT_007_getUSBPortUsage_RemoteException() throws Exception {
        when(mUserDataServiceMock.getUSBPortUsage()).thenThrow(RemoteException.class);

        Map res = mUserDataManager.getUSBPortUsage();

        assertTrue(res.isEmpty());
    }

    @Test
    public void REF_19465_UT_008_getUSBPortUsage_invalid_ordinal() throws Exception {
        Map<String, Integer> expected = new HashMap<>();
        expected.put("Usb port", -100);

        when(mUserDataServiceMock.getUSBPortUsage()).thenReturn(expected);

        Map res = mUserDataManager.getUSBPortUsage();

        assertNull(res);
    }

    @Test
    public void REF_19465_UT_009_getUSBPortUsage_valid_data() throws Exception {
        String DATA_TRANSFER = "DATA_TRANSFER";
        String CHARGE_ONLY = "CHARGE_ONLY";
        String UNUSED = "UNUSED";

        Map<String, Integer> input = new HashMap<>();
        input.put(DATA_TRANSFER, 0);
        input.put(CHARGE_ONLY, 1);
        input.put(UNUSED, 2);

        Map<String, USBPortUsage> expected = new HashMap<>();
        expected.put(DATA_TRANSFER, USBPortUsage.DATA_TRANSFER);
        expected.put(CHARGE_ONLY, USBPortUsage.CHARGE_ONLY);
        expected.put(UNUSED, USBPortUsage.UNUSED);

        when(mUserDataServiceMock.getUSBPortUsage()).thenReturn(input);

        Map<String, USBPortUsage> res = mUserDataManager.getUSBPortUsage();

        assertEquals(expected, res);
    }

    @Test
    public void REF_19465_UT_010_getConnectedDevices_RemoteException() throws Exception {
        when(mUserDataServiceMock.getConnectedDevices()).thenThrow(RemoteException.class);

        Map res = mUserDataManager.getConnectedDevices();

        assertTrue(res.isEmpty());
    }

    @Test
    public void REF_19465_UT_011_getConnectedDevices_invalid_ordinal() throws Exception {
        Map<String, Integer> input = new HashMap<>();
        input.put("Device ID", -100);

        when(mUserDataServiceMock.getConnectedDevices()).thenReturn(input);

        Map res = mUserDataManager.getConnectedDevices();

        assertNull(res);
    }

    @Test
    public void REF_19465_UT_012_getConnectedDevices_valid_data() throws Exception {
        String HFP = "HFP";
        String A2DP = "A2DP";
        String PBAP = "PBAP";

        Map<String, Integer> input = new HashMap<>();
        input.put(HFP, 0);
        input.put(A2DP, 1);
        input.put(PBAP, 2);

        Map<String, BTProfile> expected = new HashMap<>();
        expected.put(HFP, BTProfile.HFP);
        expected.put(A2DP, BTProfile.A2DP);
        expected.put(PBAP, BTProfile.PBAP);

        when(mUserDataServiceMock.getConnectedDevices()).thenReturn(input);

        Map<String, BTProfile> res = mUserDataManager.getConnectedDevices();

        assertEquals(expected, res);
    }

    @Test
    public void REF_19465_UT_013_getDevicePhoneCallStatus_RemoteException() throws Exception {
        when(mUserDataServiceMock.getDevicePhoneCallStatus()).thenThrow(RemoteException.class);

        Map res = mUserDataManager.getDevicePhoneCallStatus();

        assertTrue(res.isEmpty());
    }

    @Test
    public void REF_19465_UT_014_getDevicePhoneCallStatus_invalid_ordinal() throws Exception {
        Map<String, Integer> input = new HashMap<>();
        input.put("Device ID", -100);

        when(mUserDataServiceMock.getDevicePhoneCallStatus()).thenReturn(input);

        Map res = mUserDataManager.getDevicePhoneCallStatus();

        assertNull(res);
    }

    @Test
    public void REF_19465_UT_015_getDevicePhoneCallStatus_valid_data() throws Exception {
        String IDLE = "IDLE";
        String ON_HOLD = "ON_HOLD";
        String WAITING = "WAITING";

        Map<String, Integer> input = new HashMap<>();
        input.put(IDLE, 0);
        input.put(ON_HOLD, 3);
        input.put(WAITING, 5);

        Map<String, PhoneCallStatus> expected = new HashMap<>();
        expected.put(IDLE, PhoneCallStatus.IDLE);
        expected.put(ON_HOLD, PhoneCallStatus.ON_HOLD);
        expected.put(WAITING, PhoneCallStatus.WAITING);

        when(mUserDataServiceMock.getDevicePhoneCallStatus()).thenReturn(input);

        Map<String, PhoneCallStatus> res = mUserDataManager.getDevicePhoneCallStatus();

        assertEquals(expected, res);
    }

    private enum UnknownEnum {
        A,
        B,
        C
    }

    @Test
    public void REF_19465_UT_016_convertOrdinalMapToEnum_unknown_enum_class() throws Exception {
        Method method = Whitebox.getMethod(UserDataManager.class, CONVERT_MAP_TO_ENUM_METHOD_NAME,
                HashMap.class, Class.class, HashMap.class);
        HashMap defVal = null;

        HashMap res = (HashMap) method.invoke(mUserDataManager,
                new HashMap<String, Integer>(), UnknownEnum.class, defVal);

        assertEquals(defVal, res);
    }

    private void verifyFcaCallbackListSize(int size) {
        Set<FCAIUserDataCallback> fcaCallbackList = Whitebox.getInternalState(mUserDataManager,
                FCA_CALLBACKS_VARIABLE_NAME);
        assertEquals(size, fcaCallbackList.size());
    }

    @Test
    public void REF_19465_UT_017_registerUserDataCallback_null() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);

        assertFalse(mUserDataManager.registerUserDataCallback(null));
        verify(mUserDataServiceMock, times(0)).registerUserDataCallback(any());
        verifyFcaCallbackListSize(0);
    }

    @Test
    public void REF_19465_UT_018_registerUserDataCallback_RemoteException() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenThrow(RemoteException.class);

        assertFalse(mUserDataManager.registerUserDataCallback(mFcaCallbackMock));
        verify(mUserDataServiceMock, times(1)).registerUserDataCallback(mAidlCallback);
        verifyFcaCallbackListSize(0);
    }

    @Test
    public void REF_19465_UT_019_registerUserDataCallback_fail_aidl() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(false);

        assertFalse(mUserDataManager.registerUserDataCallback(mFcaCallbackMock));
        verify(mUserDataServiceMock, times(1)).registerUserDataCallback(mAidlCallback);
        verifyFcaCallbackListSize(0);
    }

    @Test
    public void REF_19465_UT_020_registerUserDataCallback_successfully() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);

        assertTrue(mUserDataManager.registerUserDataCallback(mFcaCallbackMock));
        verify(mUserDataServiceMock, times(1)).registerUserDataCallback(mAidlCallback);
        verifyFcaCallbackListSize(1);
    }

    @Test
    public void REF_19465_UT_021_registerUserDataCallback_register_the_same() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);

        assertTrue(mUserDataManager.registerUserDataCallback(mFcaCallbackMock));
        verifyFcaCallbackListSize(1);

        assertTrue(mUserDataManager.registerUserDataCallback(mFcaCallbackMock));
        verifyFcaCallbackListSize(1);
        verify(mUserDataServiceMock, times(2)).registerUserDataCallback(mAidlCallback);
    }

    @Test
    public void REF_19465_UT_022_unregisterUserDataCallback_pass_null() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        when(mUserDataServiceMock.unregisterUserDataCallback(mAidlCallback)).thenReturn(true);

        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        assertFalse(mUserDataManager.unregisterUserDataCallback(null));
        verify(mUserDataServiceMock, times(0)).unregisterUserDataCallback(any());
        verifyFcaCallbackListSize(1);
    }

    @Test
    public void REF_19465_UT_023_unregisterUserDataCallback_last() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        when(mUserDataServiceMock.unregisterUserDataCallback(mAidlCallback)).thenReturn(true);

        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        assertTrue(mUserDataManager.unregisterUserDataCallback(mFcaCallbackMock));
        verify(mUserDataServiceMock, times(1)).unregisterUserDataCallback(mAidlCallback);
        verifyFcaCallbackListSize(0);
    }

    @Test
    public void REF_19465_UT_024_unregisterUserDataCallback_not_registered() throws Exception {
        when(mUserDataServiceMock.unregisterUserDataCallback(mAidlCallback)).thenReturn(true);

        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        assertFalse(mUserDataManager.unregisterUserDataCallback(mFcaCallbackMock));
        verify(mUserDataServiceMock, times(0)).unregisterUserDataCallback(any());
        verifyFcaCallbackListSize(0);
    }

    @Test
    public void REF_19465_UT_025_unregisterUserDataCallback_not_last() throws Exception {
        FCAIUserDataCallback fcaCallbackMock1 = mock(FCACallbackMock.class);
        FCAIUserDataCallback fcaCallbackMock2 = mock(FCACallbackMock.class);

        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(fcaCallbackMock1);
        mUserDataManager.registerUserDataCallback(fcaCallbackMock2);
        when(mUserDataServiceMock.unregisterUserDataCallback(mAidlCallback)).thenReturn(true);

        assertTrue(mUserDataManager.unregisterUserDataCallback(fcaCallbackMock1));
        verify(mUserDataServiceMock, times(0)).unregisterUserDataCallback(mAidlCallback);
        verifyFcaCallbackListSize(1);
    }

    @Test
    public void REF_19465_UT_026_unregisterUserDataCallback_RemoteException() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        when(mUserDataServiceMock.unregisterUserDataCallback(mAidlCallback)).thenThrow(RemoteException.class);

        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        assertFalse(mUserDataManager.unregisterUserDataCallback(mFcaCallbackMock));
        verifyFcaCallbackListSize(1);
    }

    @Test
    public void REF_19465_UT_027_onProjectionStatusChange_valid_data() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        mAidlCallback.onProjectionStatusChange(true);
        verify(mFcaCallbackMock, times(1)).onProjectionStatusChange(true);

        mAidlCallback.onProjectionStatusChange(false);
        verify(mFcaCallbackMock, times(1)).onProjectionStatusChange(false);
    }

    @Test
    public void REF_19465_UT_028_onPowerPlugLoadChange_valid_data() throws Exception {
        String expectedStr = "Plug ID";
        float expectedFloat = 7.7f;

        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        mAidlCallback.onPowerPlugLoadChange(expectedStr, expectedFloat);
        verify(mFcaCallbackMock, times(1)).onPowerPlugLoadChange(expectedStr, expectedFloat);
    }

    @Test
    public void REF_19465_UT_029_onUSBPortUsageChange_ArrayIndexOutOfBoundsException() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        mAidlCallback.onUSBPortUsageChange("USB ID", -1);
        mAidlCallback.onUSBPortUsageChange("USB ID", 100);

        verify(mFcaCallbackMock, times(0)).onUSBPortUsageChange(any(), any());
    }

    @Test
    public void REF_19465_UT_030_onUSBPortUsageChange_valid_data() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        String expectedStr = "USB ID 1";
        int inputEnumOrdinal = 0;
        USBPortUsage expectedEnum = USBPortUsage.DATA_TRANSFER;
        mAidlCallback.onUSBPortUsageChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onUSBPortUsageChange(expectedStr, expectedEnum);

        expectedStr = "USB ID 2";
        inputEnumOrdinal = 1;
        expectedEnum = USBPortUsage.CHARGE_ONLY;
        mAidlCallback.onUSBPortUsageChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onUSBPortUsageChange(expectedStr, expectedEnum);

        expectedStr = "USB ID 3";
        inputEnumOrdinal = 2;
        expectedEnum = USBPortUsage.UNUSED;
        mAidlCallback.onUSBPortUsageChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onUSBPortUsageChange(expectedStr, expectedEnum);
    }

    @Test
    public void REF_19465_UT_031_onPhoneCallStatusChange_ArrayIndexOutOfBoundsException() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        mAidlCallback.onPhoneCallStatusChange("Device ID", -1);
        mAidlCallback.onPhoneCallStatusChange("Device ID", 100);

        verify(mFcaCallbackMock, times(0)).onUSBPortUsageChange(any(), any());
    }

    @Test
    public void REF_19465_UT_032_onPhoneCallStatusChange_valid_data() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        String expectedStr = "Device ID 1";
        int inputEnumOrdinal = 0;
        PhoneCallStatus expectedEnum = PhoneCallStatus.IDLE;
        mAidlCallback.onPhoneCallStatusChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onPhoneCallStatusChange(expectedStr, expectedEnum);

        expectedStr = "Device ID 2";
        inputEnumOrdinal = 1;
        expectedEnum = PhoneCallStatus.DIALING;
        mAidlCallback.onPhoneCallStatusChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onPhoneCallStatusChange(expectedStr, expectedEnum);

        expectedStr = "Device ID 3";
        inputEnumOrdinal = 2;
        expectedEnum = PhoneCallStatus.ACTIVE;
        mAidlCallback.onPhoneCallStatusChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onPhoneCallStatusChange(expectedStr, expectedEnum);

        expectedStr = "Device ID 4";
        inputEnumOrdinal = 3;
        expectedEnum = PhoneCallStatus.ON_HOLD;
        mAidlCallback.onPhoneCallStatusChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onPhoneCallStatusChange(expectedStr, expectedEnum);

        expectedStr = "Device ID 5";
        inputEnumOrdinal = 4;
        expectedEnum = PhoneCallStatus.RINGING;
        mAidlCallback.onPhoneCallStatusChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onPhoneCallStatusChange(expectedStr, expectedEnum);

        expectedStr = "Device ID 6";
        inputEnumOrdinal = 5;
        expectedEnum = PhoneCallStatus.WAITING;
        mAidlCallback.onPhoneCallStatusChange(expectedStr, inputEnumOrdinal);
        verify(mFcaCallbackMock, times(1)).onPhoneCallStatusChange(expectedStr, expectedEnum);
    }

    @Test
    public void REF_19465_UT_033_onBTDeviceStatusChange_ArrayIndexOutOfBoundsException() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        mAidlCallback.onBTDeviceStatusChange("Device ID", -1, true);
        mAidlCallback.onBTDeviceStatusChange("Device ID", 100, false);

        verify(mFcaCallbackMock, times(0)).onUSBPortUsageChange(any(), any());
    }

    @Test
    public void REF_19465_UT_034_onBTDeviceStatusChange_svalid_data() throws Exception {
        when(mUserDataServiceMock.registerUserDataCallback(mAidlCallback)).thenReturn(true);
        mUserDataManager.registerUserDataCallback(mFcaCallbackMock);

        String expectedStr = "Device ID 1";
        int inputEnumOrdinal = 0;
        BTProfile expectedEnum = BTProfile.HFP;
        boolean expectedBool = true;
        mAidlCallback.onBTDeviceStatusChange(expectedStr, inputEnumOrdinal, expectedBool);
        verify(mFcaCallbackMock, times(1)).onBTDeviceStatusChange(expectedStr, expectedEnum, expectedBool);

        expectedStr = "Device ID 2";
        inputEnumOrdinal = 1;
        expectedEnum = BTProfile.A2DP;
        expectedBool = false;
        mAidlCallback.onBTDeviceStatusChange(expectedStr, inputEnumOrdinal, expectedBool);
        verify(mFcaCallbackMock, times(1)).onBTDeviceStatusChange(expectedStr, expectedEnum, expectedBool);

        expectedStr = "Device ID 3";
        inputEnumOrdinal = 2;
        expectedEnum = BTProfile.PBAP;
        expectedBool = true;
        mAidlCallback.onBTDeviceStatusChange(expectedStr, inputEnumOrdinal, expectedBool);
        verify(mFcaCallbackMock, times(1)).onBTDeviceStatusChange(expectedStr, expectedEnum, expectedBool);
    }
}
