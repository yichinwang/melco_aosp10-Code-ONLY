/**
 * @file        MediaConnectionManagerTest.java
 * @brief       This file contains the Junit test cases for MediaConnectionManagerTest class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen P G
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.utils;

import android.os.IBinder;
import android.text.TextUtils;

import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP1;
import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP2;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.*;

/**
 * @brief Class contains the JUnit test cases for MediaConnectionManagerTest class.
 * All the test cases for methods in the MediaConnectionManagerTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ExtSrvManager.class,
        MediaConfigManager.class, ConnectionManagementServiceManager.class, TextUtils.class})
public class MediaConnectionManagerTest {

    /**
     * Variable for holding instance of MediaConnectionManager.
     */
    @Mock
    MediaConfigManager mMediaConfigManager;

    /**
     * Variable for holding instance of MediaConnectionManager.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Variable to store mock object of ConnectionManagementServiceManager.
     */
    @Mock
    ConnectionManagementServiceManager mConnectionManagementServiceManager;

    /**
     * Variable for holding instance of MediaConnectionManager.
     */
    MediaConnectionManager mMediaConnectionManager;

    /**
     * Variable to store mock object of xtSrvManager.
     */
    @Mock
    ExtSrvManager extSrvManager;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp() throws NoSuchFieldException {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(TextUtils.class);
        LogUtility logUtility = mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(MediaConfigManager.class);
        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        PowerMockito.when(MediaConfigManager.getInstance()).thenReturn(mMediaConfigManager);
        when(mLogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.mockStatic(ExtSrvManager.class);
        mMediaConnectionManager = MediaConnectionManager.getInstance();
        mConnectionManagementServiceManager = mock(ConnectionManagementServiceManager.class);
        FieldSetter.setField(mMediaConnectionManager,
                MediaConnectionManager.class.getDeclaredField("mCmsManager"),
                mConnectionManagementServiceManager);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder = mock(IBinder.class);
        when(extSrvManager.getService(Const.CMS_SERVICE)).thenReturn(iBinder);
        when(TextUtils.isEmpty(anyString())).thenAnswer(invocation -> {
            String str = invocation.getArgument(0);
            return str == null || str.length() == 0;
        });
        when(TextUtils.equals(anyString(), anyString())).thenAnswer(invocation -> {
            CharSequence a = invocation.getArgument(0);
            CharSequence b = invocation.getArgument(1);
            if (a == b) return true;
            int length;
            if (a != null && b != null && (length = a.length()) == b.length()) {
                if (a instanceof String && b instanceof String) {
                    return a.equals(b);
                } else {
                    for (int i = 0; i < length; i++) {
                        if (a.charAt(i) != b.charAt(i)) return false;
                    }
                    return true;
                }
            }
            return false;
        });
    }

    /**
     * @brief Method for testing getInstance method.
     */
    @Test
    public void test_getInstance() throws Exception {
        MediaConnectionManager result = MediaConnectionManager.getInstance();
        Assert.assertNotNull(null, result);
    }

    /**
     * @brief Method for testing getInstance method.
     */
    @Test()
    public void test_init() throws Exception {
        mMediaConnectionManager.init();
        when(ExtSrvManager.getInstance()).thenReturn(null);
        mMediaConnectionManager.init();
    }

    /**
     * @brief Method for testing getSourceType method.
     */
    @Test
    public void test_getSourceType() throws Exception {
        when(mMediaConfigManager.isValidUsbPort(anyInt(), anyString())).thenReturn(true);
        HashMap<String, List<String>> mPortIdListOfSource = new HashMap<>();
        ArrayList<String> stringArrayList = new ArrayList<>();
        stringArrayList.add("1");
        mPortIdListOfSource.put(USB_GROUP1, stringArrayList);
        Whitebox.setInternalState(mMediaConnectionManager, "mCmsManager", mConnectionManagementServiceManager);
        MediaHubDescriptor mediaHubDescriptor = mock(MediaHubDescriptor.class);
        List<MediaHubDescriptor> mediaHubList = new ArrayList<>();
        mediaHubList.clear();
        MediaHubDescriptor mediaHubDescriptor1
                = new MediaHubDescriptor("",
                MediaHubDescriptor.Usb.USB1, MediaHubDescriptor.Location.FRONT,
                MediaHubDescriptor.GroupMode.NORMAL, 1, 1, 1);
        MediaHubDescriptor mediaHubDescriptor2
                = new MediaHubDescriptor("",
                MediaHubDescriptor.Usb.USB2, MediaHubDescriptor.Location.FRONT,
                MediaHubDescriptor.GroupMode.NORMAL, 1, 1, 2);
        mediaHubList.add(mediaHubDescriptor1);
        mediaHubList.add(mediaHubDescriptor2);
        mediaHubList.add(mediaHubDescriptor);
        when(mConnectionManagementServiceManager.getMediaHubDescriptors()).thenReturn(mediaHubList);
        mMediaConnectionManager.getSourceType("1");
        mMediaConnectionManager.getSourceType("2");
        mediaHubList.clear();
        when(mConnectionManagementServiceManager.getMediaHubDescriptors()).thenReturn(mediaHubList);
        mMediaConnectionManager.getSourceType("1");
        DeviceInformation deviceInformation = mock(DeviceInformation.class);
        List<DeviceInformation> devicesList = new ArrayList<>();
        devicesList.clear();
        devicesList.add(deviceInformation);
        devicesList.add(deviceInformation);
        devicesList.add(deviceInformation);
        MediaHubInfoResult result = mock(MediaHubInfoResult.class);
        when(mConnectionManagementServiceManager.getMediaHubInformation()).thenReturn(result);
        when(result != null && !result.isExpectedHub()).thenReturn(false);
        DeviceQuery deviceQuery = mock(DeviceQuery.class);
        when(deviceQuery.isConnected(com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB)).thenReturn(deviceQuery);
        when(deviceQuery.matchExtra(com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM, "1")).thenReturn(deviceQuery);
        when(mConnectionManagementServiceManager.getDevicesByQuery(deviceQuery))
                .thenReturn(devicesList);
        mMediaConnectionManager.getSourceType("1");
        Whitebox.invokeMethod(mMediaConnectionManager, "getSourceTypeFromDeviceList", "1", devicesList);
        when(deviceInformation.getExtraData(com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP)).thenReturn("1");
        when(TextUtils.equals("1", USB_GROUP1)).thenReturn(true);
        Whitebox.invokeMethod(mMediaConnectionManager, "getSourceTypeFromDeviceList", "1", devicesList);
        when(deviceInformation.getExtraData(com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_GROUP)).thenReturn("2");
        when(TextUtils.equals("2", USB_GROUP2)).thenReturn(true);
        Whitebox.invokeMethod(mMediaConnectionManager, "getSourceTypeFromDeviceList", "2", devicesList);
        Whitebox.setInternalState(mMediaConnectionManager, "mCmsManager", (Object[]) null);
        mMediaConnectionManager.getSourceType("1");//        when(mediaHubList != null && !mediaHubList.isEmpty()).thenReturn(true);
    }

    /**
     * @brief Method for testing setBinder method.
     */
    @Test
    public void test_setBinder() throws Exception {
        mMediaConnectionManager.setBinder(null);
    }

    /**
     * @brief Method to test get port list.
     */
    @Test
    public void test_getPortList_CMS() {
        mMediaConnectionManager.getUsbPortIdList(USB_GROUP1);
    }

    /**
     * @brief Method to test get port list.
     */
    @Test
    public void test_getPortList_EmptyData() throws NoSuchFieldException {
        MediaHubInfoResult result = mock(MediaHubInfoResult.class);
        when(mConnectionManagementServiceManager.getMediaHubInformation()).thenReturn(result);
        HashMap<String, List<String>> mPortIdListOfSource = new HashMap<>();
        ArrayList<String> stringArrayList = new ArrayList<>();
        mPortIdListOfSource.put(USB_GROUP1, stringArrayList);
        Whitebox.setInternalState(mMediaConnectionManager, "mPortIdListOfSource", mPortIdListOfSource);
        List<String> data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP1);
        assertTrue(data.isEmpty());
    }

    /**
     * @brief Method to test get port list for TORO.
     */
    @Test
    public void test_getPortList_Toro() throws NoSuchFieldException {
        MediaHubInfoResult result = mock(MediaHubInfoResult.class);
        when(result.isExpectedHub()).thenReturn(false);
        when(result.getActualProductId()).thenReturn(Constants.HUB_PID_0117);
        when(result.getActualVendorId()).thenReturn(Constants.HUB_VID_2996);
        when(mConnectionManagementServiceManager.getMediaHubInformation()).thenReturn(result);
        HashMap<String, List<String>> mPortIdListOfSource = new HashMap<>();
        ArrayList<String> stringArrayList = new ArrayList<>();
        stringArrayList.add("3");
        stringArrayList.add("2");
        mPortIdListOfSource.put(USB_GROUP1, stringArrayList);
        Whitebox.setInternalState(mMediaConnectionManager, "mPortIdListOfSource", mPortIdListOfSource);
        List<String> data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP1);
        assertEquals(data.get(0), "3");
        data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP2);
        assertEquals(data.get(0), "2");
        data = mMediaConnectionManager.getUsbPortIdList("5");
        assertTrue(data.isEmpty());
    }

    /**
     * @brief Method to test get port list for BEV500.
     */
    @Test
    public void test_getPortList_BEV() throws NoSuchFieldException {
        MediaHubInfoResult result = mock(MediaHubInfoResult.class);
        when(result.isExpectedHub()).thenReturn(false);
        when(result.getActualProductId()).thenReturn(Constants.HUB_PID_4912);
        when(result.getActualVendorId()).thenReturn(Constants.HUB_VID_424);
        HashMap<String, List<String>> mPortIdListOfSource = new HashMap<>();
        ArrayList<String> stringArrayList = new ArrayList<>();
        stringArrayList.add("1");
        mPortIdListOfSource.put(USB_GROUP1, stringArrayList);
        Whitebox.setInternalState(mMediaConnectionManager, "mPortIdListOfSource", mPortIdListOfSource);
        when(mConnectionManagementServiceManager.getMediaHubInformation()).thenReturn(result);
        List<String> data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP1);
        assertEquals(data.get(0), "1");
        data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP2);
        assertTrue(data.isEmpty());
    }

    /**
     * @brief Method to test get port list for Compass.
     */
    @Test
    public void test_getPortList_COMPASS() throws NoSuchFieldException {
        MediaHubInfoResult result = mock(MediaHubInfoResult.class);
        when(result.isExpectedHub()).thenReturn(false);
        when(result.getActualProductId()).thenReturn(Constants.HUB_PID_14E);
        when(result.getActualVendorId()).thenReturn(Constants.HUB_VID_2996);
        HashMap<String, List<String>> mPortIdListOfSource = new HashMap<>();
        mPortIdListOfSource.put(USB_GROUP1, null);
        Whitebox.setInternalState(mMediaConnectionManager, "mPortIdListOfSource", mPortIdListOfSource);
        when(mConnectionManagementServiceManager.getMediaHubInformation()).thenReturn(result);
        List<String> data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP1);
        assertEquals(data.get(0), "3");
        assertEquals(data.get(1), "4");
        data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP2);
        assertTrue(data.isEmpty());
    }

    /**
     * @brief Method to test get port list for G.Cherrokke.
     */
    @Test
    public void test_getPortList_G_CHERROKE() throws NoSuchFieldException {
        MediaHubInfoResult result = mock(MediaHubInfoResult.class);
        when(result.isExpectedHub()).thenReturn(false);
        when(result.getActualProductId()).thenReturn(Constants.HUB_PID_4916);
        when(result.getActualVendorId()).thenReturn(Constants.HUB_VID_424);
        when(mConnectionManagementServiceManager.getMediaHubInformation()).thenReturn(result);
        HashMap<String, List<String>> mPortIdListOfSource = new HashMap<>();
        ArrayList<String> stringArrayList = new ArrayList<>();
        stringArrayList.add("2");
        stringArrayList.add("4");
        mPortIdListOfSource.put(USB_GROUP1, stringArrayList);
        List<String> stringArrayList1 = new ArrayList<>();
        stringArrayList1.add("1");
        stringArrayList1.add("3");
        mPortIdListOfSource.put(USB_GROUP2, stringArrayList1);
        Whitebox.setInternalState(mMediaConnectionManager, "mPortIdListOfSource", mPortIdListOfSource);
        List<String> data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP1);
        assertEquals(data.get(0), "2");
        assertEquals(data.get(1), "4");
        data = mMediaConnectionManager.getUsbPortIdList(USB_GROUP2);
        assertEquals(data.get(0), "1");
        assertEquals(data.get(1), "3");
        data = mMediaConnectionManager.getUsbPortIdList("5");
        assertTrue(data.isEmpty());
    }

    /**
     * @brief Method to test getCorrectedPortNo.
     */
    @Test
    public void test_getCorrectedPortNo() {
        mMediaConnectionManager.getCorrectedPortNo("");
    }
}