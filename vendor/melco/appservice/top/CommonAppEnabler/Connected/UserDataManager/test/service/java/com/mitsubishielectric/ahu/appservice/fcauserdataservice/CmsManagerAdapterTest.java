/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcauserdataservice;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyFloat;
import static org.mockito.Mockito.anyInt;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.os.Binder;
import android.os.Handler;
import android.os.RemoteCallbackList;
import android.os.RemoteException;

import com.fca.uconnect.managers.IUserDataManager.USBPortUsage;
import com.mitsubishielectric.ahu.appservice.fcauserdataservice.FcaUserDataServiceLog.MLog;
import com.mitsubishielectric.ahu.appservice.fcauserdataserviceinterface.IFCAIUserDataCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@PrepareForTest({MLog.class, Binder.class, Handler.class})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@RunWith(PowerMockRunner.class)
public class CmsManagerAdapterTest {

    private static final String DEVICE_ID = "test device id";

    private static final float POWER_LOAD = 0.0f;

    @Mock Handler mHandlerMock;
    @Mock RemoteCallbackList mRemoteCallbackListMock;
    @Mock IConnectionManagementService mIConnectionManagementServiceMock;
    @Mock DeviceQuery mDeviceQueryMock;
    @Mock DeviceInformation mDeviceInformationMock;
    @Mock IFCAIUserDataCallback mIFcaIUserDataCallbackMock;

    @Captor ArgumentCaptor<IUsbPortChangeCallback> mIUsbPortChangeCallbackCaptor;

    private CmsManagerAdapter mCmsManagerAdapterInstance;

    @Before
    public void setup() {
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        mockStatic(MLog.class);

        mCmsManagerAdapterInstance = CmsManagerAdapter.getInstance();
    }

    @After
    public void resetAdapterState() {
        mCmsManagerAdapterInstance.terminateConnection();
        mCmsManagerAdapterInstance.initializeCallback(null, mRemoteCallbackListMock);
    }

    @Test
    public void REF_19464_UT_001_CmsManagerAdapter_getInstance() {
        assertNotNull(CmsManagerAdapter.getInstance());
    }

    @Test
    public void REF_19464_UT_002_CmsManagerAdapter_initializeCallback() {
        mCmsManagerAdapterInstance.initializeCallback(mHandlerMock, mRemoteCallbackListMock);
    }

    @Test
    public void REF_19464_UT_003_CmsManagerAdapter_initializeConnection_success() throws Exception {
        assertTrue(mCmsManagerAdapterInstance.
                initializeConnection(mIConnectionManagementServiceMock));
        // without initializeCallback consider the adapter uninitialized
        assertFalse(mCmsManagerAdapterInstance.isAdapterInitialized());
        verify(mIConnectionManagementServiceMock).
                registerUsbPortChangeCallback(any(IUsbPortChangeCallback.class));
    }

    @Test
    public void REF_19464_UT_004_CmsManagerAdapter_initializeConnection_adapterAlreadyInitialized()
            throws Exception {
        initializeAdapter();

        assertTrue(mCmsManagerAdapterInstance.
                initializeConnection(mIConnectionManagementServiceMock));
        assertTrue(mCmsManagerAdapterInstance.isAdapterInitialized());
        verify(mIConnectionManagementServiceMock, times(2)).
                registerUsbPortChangeCallback(any(IUsbPortChangeCallback.class));
    }

    @Test
    public void REF_19464_UT_005_CmsManagerAdapter_initializeConnection_throwRemoteException()
            throws Exception {
        doThrow(RemoteException.class).when(mIConnectionManagementServiceMock).
                registerUsbPortChangeCallback(any(IUsbPortChangeCallback.class));

        assertFalse(mCmsManagerAdapterInstance.
                initializeConnection(mIConnectionManagementServiceMock));
        assertFalse(mCmsManagerAdapterInstance.isAdapterInitialized());
        verify(mIConnectionManagementServiceMock).
                registerUsbPortChangeCallback(any(IUsbPortChangeCallback.class));
    }

    @Test
    public void REF_19464_UT_006_CmsManagerAdapter_terminateConnection_success() throws Exception {
        initializeAdapter();

        assertTrue(mCmsManagerAdapterInstance.terminateConnection());
        assertFalse(mCmsManagerAdapterInstance.isAdapterInitialized());
        verify(mIConnectionManagementServiceMock).
                unregisterUsbPortChangeCallback(any(IUsbPortChangeCallback.class));
    }

    @Test
    public void REF_19464_UT_007_CmsManagerAdapter_terminateConnection_alreadyTerminated()
            throws Exception {
        assertTrue(mCmsManagerAdapterInstance.terminateConnection());
        assertFalse(mCmsManagerAdapterInstance.isAdapterInitialized());
        verify(mIConnectionManagementServiceMock, never()).
                unregisterUsbPortChangeCallback(any(IUsbPortChangeCallback.class));
    }

    @Test
    public void REF_19464_UT_008_CmsManagerAdapter_terminateConnection_throwRemoteException()
            throws Exception {
        initializeAdapter();
        doThrow(RemoteException.class).when(mIConnectionManagementServiceMock).
                unregisterUsbPortChangeCallback(any(IUsbPortChangeCallback.class));

        assertTrue(mCmsManagerAdapterInstance.terminateConnection());
        assertFalse(mCmsManagerAdapterInstance.isAdapterInitialized());
        verify(mIConnectionManagementServiceMock).
                unregisterUsbPortChangeCallback(any(IUsbPortChangeCallback.class));
    }

    @Test
    public void REF_19464_UT_009_CmsManagerAdapter_isAdapterInitialized_true() throws Exception {
        initializeAdapter();

        assertTrue(mCmsManagerAdapterInstance.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_010_CmsManagerAdapter_isAdapterInitialized_false() throws Exception {
        assertFalse(mCmsManagerAdapterInstance.isAdapterInitialized());
    }

    @Test
    public void REF_19464_UT_011_CmsManagerAdapter_getUSBPowerLoadStatus() throws Exception {
        initializeAdapter();

        HashMap<String, Float> expectedMap = new HashMap<>();
        expectedMap.put(DEVICE_ID, POWER_LOAD);

        when(mIConnectionManagementServiceMock.getUsbPowerLoadStatus()).thenReturn(expectedMap);

        assertEquals(mCmsManagerAdapterInstance.getUSBPowerLoadStatus(), expectedMap);
    }

    @Test
    public void REF_19464_UT_012_CmsManagerAdapter_getUSBPowerLoadStatus_throwRemoteException()
            throws Exception {
        initializeAdapter();

        HashMap<String, Float> expectedMap = new HashMap<>();

        doThrow(RemoteException.class).when(mIConnectionManagementServiceMock).
                getUsbPowerLoadStatus();

        assertEquals(mCmsManagerAdapterInstance.getUSBPowerLoadStatus(), expectedMap);
    }

    @Test
    public void REF_19464_UT_013_CmsManagerAdapter_getUSBPowerLoadStatus_adapterNotInit() {
        HashMap<String, Float> expectedMap = new HashMap<>();

        assertEquals(mCmsManagerAdapterInstance.getUSBPowerLoadStatus(), expectedMap);
    }

    @Test
    public void REF_19464_UT_014_CmsManagerAdapter_getUSBPortUsage_dataTransfer() throws Exception {
        initializeAdapter();

        HashMap<String, Integer> providedMap =
                createUsbPortUsageMap(Constants.USBPortUsageEnum.DATA_TRANSFER);
        HashMap<String, Integer> expectedMap =
                createUsbPortUsageMap(USBPortUsage.DATA_TRANSFER.ordinal());

        when(mIConnectionManagementServiceMock.getUSBPortUsage()).thenReturn(providedMap);

        assertEquals(mCmsManagerAdapterInstance.getUSBPortUsage(), expectedMap);
    }

    @Test
    public void REF_19464_UT_015_CmsManagerAdapter_getUSBPortUsage_chargeOnly() throws Exception {
        initializeAdapter();

        HashMap<String, Integer> providedMap =
                createUsbPortUsageMap(Constants.USBPortUsageEnum.CHARGE_ONLY);
        HashMap<String, Integer> expectedMap =
                createUsbPortUsageMap(USBPortUsage.CHARGE_ONLY.ordinal());

        when(mIConnectionManagementServiceMock.getUSBPortUsage()).thenReturn(providedMap);

        assertEquals(mCmsManagerAdapterInstance.getUSBPortUsage(), expectedMap);
    }

    @Test
    public void REF_19464_UT_016_CmsManagerAdapter_getUSBPortUsage_unused() throws Exception {
        initializeAdapter();

        HashMap<String, Integer> providedMap =
                createUsbPortUsageMap(Constants.USBPortUsageEnum.UNUSED);
        HashMap<String, Integer> expectedMap =
                createUsbPortUsageMap(USBPortUsage.UNUSED.ordinal());

        when(mIConnectionManagementServiceMock.getUSBPortUsage()).thenReturn(providedMap);

        assertEquals(mCmsManagerAdapterInstance.getUSBPortUsage(), expectedMap);
    }

    @Test
    public void REF_19464_UT_017_CmsManagerAdapter_getUSBPortUsage_throwRemoteException()
            throws Exception {
        initializeAdapter();

        HashMap<String, Integer> expectedMap = new HashMap<>();

        doThrow(RemoteException.class).when(mIConnectionManagementServiceMock).getUSBPortUsage();

        assertEquals(mCmsManagerAdapterInstance.getUSBPortUsage(), expectedMap);
    }

    @Test
    public void REF_19464_UT_018_CmsManagerAdapter_getUSBPortUsage_adapterNotInit() {
        HashMap<String, Integer> expectedMap = new HashMap<>();

        assertEquals(mCmsManagerAdapterInstance.getUSBPortUsage(), expectedMap);
    }

    @Test
    public void REF_19464_UT_019_CmsManagerAdapter_getBTAddress_success() throws Exception {
        initializeAdapter();

        List<DeviceInformation> expectedDeviceInfoList = new ArrayList<>();
        expectedDeviceInfoList.add(mDeviceInformationMock);
        final String expectedBtAdress = "00:11:22:33:FF:EE";
        setupGetDeviceQuery();
        setupGetDeviceIdByQuery(expectedDeviceInfoList, expectedBtAdress);

        assertEquals(mCmsManagerAdapterInstance.getBTAddress(), expectedBtAdress);
    }

    @Test
    public void REF_19464_UT_020_CmsManagerAdapter_getBTAddress_deviceInfoListEmpty()
            throws Exception {
        initializeAdapter();

        final String expectedBtAdress = new String();
        setupGetDeviceQuery();
        setupGetDeviceIdByQuery(new ArrayList<>(), null);

        assertEquals(mCmsManagerAdapterInstance.getBTAddress(), expectedBtAdress);
    }

    @Test
    public void REF_19464_UT_021_CmsManagerAdapter_getBTAddress_deviceInfoListNull()
            throws Exception {
        initializeAdapter();

        final String expectedBtAdress = new String();
        setupGetDeviceQuery();
        setupGetDeviceIdByQuery(null, null);

        assertEquals(mCmsManagerAdapterInstance.getBTAddress(), expectedBtAdress);
    }

    @Test
    public void REF_19464_UT_022_CmsManagerAdapter_getBTAddress_throwRemoteException()
            throws Exception {
        initializeAdapter();

        List<DeviceInformation> expectedDeviceInfoList = new ArrayList<>();
        expectedDeviceInfoList.add(mDeviceInformationMock);
        final String expectedBtAdress = new String();
        setupGetDeviceQuery();
        setupGetDeviceIdByQuery(expectedDeviceInfoList, null);

        doThrow(RemoteException.class).when(mIConnectionManagementServiceMock).
                getDevicesByQuery(any(DeviceQuery.class));

        assertEquals(mCmsManagerAdapterInstance.getBTAddress(), expectedBtAdress);
    }

    @Test
    public void REF_19464_UT_023_CmsManagerAdapter_getBTAddress_adapterNotInit() {
        final String expectedBtAdress = new String();
        assertEquals(mCmsManagerAdapterInstance.getBTAddress(), expectedBtAdress);
    }

    @Test
    public void REF_19464_UT_024_CmsManagerAdapter_onUSBPortUsageChange_success() throws Exception {
        IUsbPortChangeCallback callback = captureIUsbPortChangeCallback();

        setupHandlerPost();
        setupBroadcasting();

        callback.onUSBPortUsageChange(DEVICE_ID, Constants.USBPortUsageEnum.DATA_TRANSFER);
        verify(mIFcaIUserDataCallbackMock).
                onUSBPortUsageChange(DEVICE_ID, USBPortUsage.DATA_TRANSFER.ordinal());
    }

    @Test
    public void REF_19464_UT_025_CmsManagerAdapter_onUSBPortUsageChange_throwRemoteException()
            throws Exception {
        IUsbPortChangeCallback callback = captureIUsbPortChangeCallback();

        setupHandlerPost();
        setupBroadcasting();
        doThrow(RemoteException.class).when(mIFcaIUserDataCallbackMock).
                onUSBPortUsageChange(anyString(), anyInt());

        callback.onUSBPortUsageChange(DEVICE_ID, Constants.USBPortUsageEnum.UNUSED);
        verify(mIFcaIUserDataCallbackMock).
                onUSBPortUsageChange(DEVICE_ID, USBPortUsage.UNUSED.ordinal());
    }

    @Test
    public void REF_19464_UT_026_CmsManagerAdapter_onPowerPlugLoadChange_success()
            throws Exception {
        IUsbPortChangeCallback callback = captureIUsbPortChangeCallback();

        setupHandlerPost();
        setupBroadcasting();

        callback.onPowerPlugLoadChange(DEVICE_ID, POWER_LOAD);
        verify(mIFcaIUserDataCallbackMock).onPowerPlugLoadChange(DEVICE_ID, POWER_LOAD);
    }

    @Test
    public void REF_19464_UT_027_CmsManagerAdapter_onPowerPlugLoadChange_throwRemoteException()
            throws Exception {
        IUsbPortChangeCallback callback = captureIUsbPortChangeCallback();

        setupHandlerPost();
        setupBroadcasting();
        doThrow(RemoteException.class).when(mIFcaIUserDataCallbackMock).
                onPowerPlugLoadChange(anyString(), anyFloat());

        callback.onPowerPlugLoadChange(DEVICE_ID, POWER_LOAD);
        verify(mIFcaIUserDataCallbackMock).onPowerPlugLoadChange(DEVICE_ID, POWER_LOAD);
    }

    @Test
    public void REF_19464_UT_028_CmsManagerAdapter_getBTAddress_moreThenOneBtAdress()
            throws Exception {
        initializeAdapter();

        DeviceInformation deviceInfoMock = mock(DeviceInformation.class);
        List<DeviceInformation> expectedDeviceInfoList = new ArrayList<>();
        expectedDeviceInfoList.add(mDeviceInformationMock);
        expectedDeviceInfoList.add(deviceInfoMock);
        final String expectedBtAdress = "00:11:22:33:FF:EE";
        when(deviceInfoMock.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS)).
                thenReturn(expectedBtAdress + "2");
        setupGetDeviceQuery();
        setupGetDeviceIdByQuery(expectedDeviceInfoList, expectedBtAdress);

        assertEquals(mCmsManagerAdapterInstance.getBTAddress(), expectedBtAdress);
    }

    private void initializeAdapter() {
        mCmsManagerAdapterInstance.initializeCallback(mHandlerMock, mRemoteCallbackListMock);
        mCmsManagerAdapterInstance.initializeConnection(mIConnectionManagementServiceMock);
    }

    private HashMap<String, Integer> createUsbPortUsageMap(Integer value) {
        HashMap<String, Integer> res = new HashMap<>();
        res.put(DEVICE_ID, value);
        return res;
    }

    private void setupGetDeviceQuery() throws Exception {
        whenNew(DeviceQuery.class).withNoArguments().thenReturn(mDeviceQueryMock);

        when(mDeviceQueryMock.actCapability(anyString())).thenReturn(mDeviceQueryMock);
        when(mDeviceQueryMock.and(any(DeviceQuery.class))).thenReturn(mDeviceQueryMock);
        when(mDeviceQueryMock.hasCapability(anyString())).thenReturn(mDeviceQueryMock);
        when(mDeviceQueryMock.or(any(DeviceQuery.class))).thenReturn(mDeviceQueryMock);
    }

    private void setupGetDeviceIdByQuery(List<DeviceInformation> expectedDeviceInfoList,
            String expectedBtAdress) throws Exception {
        when(mIConnectionManagementServiceMock.getDevicesByQuery(any(DeviceQuery.class))).
                thenReturn(expectedDeviceInfoList);

        if (expectedDeviceInfoList != null && !expectedDeviceInfoList.isEmpty()) {
            when(mDeviceInformationMock.getExtraData(Constants.DeviceInfoKey.BT_ADDRESS)).
                    thenReturn(expectedBtAdress);
        }
    }

    private IUsbPortChangeCallback captureIUsbPortChangeCallback() throws Exception {
        initializeAdapter();

        verify(mIConnectionManagementServiceMock).
                registerUsbPortChangeCallback(mIUsbPortChangeCallbackCaptor.capture());
        return mIUsbPortChangeCallbackCaptor.getValue();
    }

    private void setupHandlerPost() {
        doAnswer(inv -> {
            Runnable r = (Runnable) inv.getArgument(0, Runnable.class);
            r.run();
            return null;
        }).when(mHandlerMock).post(any(Runnable.class));
    }

    private void setupBroadcasting() {
        final int numListeners = 1;

        when(mRemoteCallbackListMock.beginBroadcast()).thenReturn(numListeners);
        when(mRemoteCallbackListMock.getBroadcastItem(anyInt())).
                thenReturn(mIFcaIUserDataCallbackMock);
    }
}
