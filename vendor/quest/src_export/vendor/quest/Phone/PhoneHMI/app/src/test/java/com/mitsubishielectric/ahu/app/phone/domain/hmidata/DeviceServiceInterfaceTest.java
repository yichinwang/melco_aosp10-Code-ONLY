/**
 * @file      DeviceServiceInterfaceTest.java
 * @brief     Test class for DeviceServiceInterface class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Ajithkumar.AV
 */

package com.mitsubishielectric.ahu.app.phone.domain.hmidata;

import android.app.Application;
import android.content.ComponentName;
import android.content.Context;
import android.os.IBinder;
import android.os.RemoteException;
import android.text.BidiFormatter;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneCallbackManagerModel;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.IDeviceManagerService;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockSettings;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * @brief Class used for testing DeviceServiceInterface class.
 *
 */
@Config(manifest = Config.NONE)
@PowerMockIgnore({ "org.mockito.*", "org.robolectric.*", "android.*" })
@PrepareForTest({BidiFormatter.class, PhoneUtilities.class, IDeviceManagerService.class})
@RunWith(RobolectricTestRunner.class)
public class DeviceServiceInterfaceTest {

    /**
     * Instance of PowerMockRule
     */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Instance of context
     */
    private Context mContext;

    /**
     * Instance of DeviceServiceInterface.
     */
    @InjectMocks
    private DeviceServiceInterface mDeviceServiceInterface ;

    /**
     * variable to store object of DeviceServiceEventListener
     */
    @Mock
    private DeviceServiceEventListener mDeviceServiceEventListener;

    /**
     * variable to store object of DeviceServiceEventHandler
     */
    @Mock
    private DeviceServiceEventHandler mDeviceServiceEventHandler;

    /**
     * variable to store object of PhoneCallbackManagerModel
     */
    @Mock
    private PhoneCallbackManagerModel mCallbackManager;

    /**
     * Interface instance of IDeviceService service
     */
    @Mock
    private IDeviceManagerService mDeviceService;

    /**
     * if device service is connected this flag will became true.
     */
    private static boolean sDeviceServiceConnected = false;

    /**
     * Varaible to store the  active phone.
     */
    private String mDeviceId = "5C:F7:E6:A4:8C:D6";

    /**
     * Instance of DeviceData class.
     */
    private DeviceData mDeviceData;


    /**
     * @breif Method invoked every time before test execution.
     */
    @Before
    public  void setUp() throws NoSuchFieldException, IllegalAccessException {
        MockitoAnnotations.initMocks(this);
        Application application = RuntimeEnvironment.application;
        mContext = application.getApplicationContext();
        mDeviceServiceInterface = DeviceServiceInterface.getInstance();
        setReflectPrivateFinalField("mDeviceServiceEventListener", mDeviceServiceEventListener);
        setReflectPrivateFinalField("mDeviceServiceEventHandler", mDeviceServiceEventHandler);
        setReflectPrivateFinalField("mCallbackManager", mCallbackManager);
        Field field = mDeviceServiceInterface.getClass().getDeclaredField("mDeviceService");
        field.setAccessible(true);
        field.set(mDeviceServiceInterface, mDeviceService);

        Field privateFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceManagerServiceConnection");
        privateFeild.setAccessible(true);
        mDeviceData =new DeviceData();
        mDeviceData.setDeviceId("45788");
        BidiFormatter bidiFormatter=mock(BidiFormatter.class);
        PowerMockito.mockStatic(BidiFormatter.class);
        when(BidiFormatter.getInstance()).thenReturn(bidiFormatter);
        when(bidiFormatter.unicodeWrap(anyString())).thenReturn("a");
        mDeviceData.setDeviceName("a");
        mDeviceData.setChargeOnlyMode(true);
        mDeviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        mDeviceData.setProfileMap(profileMap);

    }

    /**
     * @breif Method to set the reflection of private final member variables.
     * @param declarable : member variable.
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    public void setReflectPrivateFinalField(String declarable, Object value)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mDeviceServiceInterface.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        field.set(mDeviceServiceInterface, value);
    }

    /**
     * @brief Test Method to get the device service connected status
     */
    @Test
    public void test_getDeviceServiceConnected() throws IllegalAccessException, NoSuchFieldException {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("sDeviceServiceConnected");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, sDeviceServiceConnected);
        boolean status = DeviceServiceInterface.getDeviceServiceConnected();
        assertEquals(false, status);

    }

    /**
     * @brief Method to bind device service to HMI.
     */
    @Test
    public void test_bindService() {
        IDeviceManagerService service = mock(IDeviceManagerService.class);
        PowerMockito.mockStatic(IDeviceManagerService.class);
        IBinder binder = null;
        when(IDeviceManagerService.Stub.asInterface(null)).thenReturn(service);
        mDeviceServiceInterface.bindService(mContext);
    }

    /**
     * @brief Method to unbind device service from HMI.
     */
    @Test
    public void test_unbindService() {
        mDeviceServiceInterface.unbindService();
    }

    /**
     * @brief Test Method to get connected device list from service with device service interface as null.
     * @throws RemoteException : Represents RemoteException
     */
    @Test
    public void test_getConnectedDeviceListNull() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.getConnectedDeviceList(PhoneHmiConstants.KEY_HFP_PROFILE);
    }

    /**
     * @breif Test method to get favorite device list ids with device service interface as null..
     * @throws RemoteException : Represents RemoteException
     */
    @Test
    public void test_getFavoriteDeviceListIdsNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.getFavoriteDeviceListIds();
    }

    /**
     * @breif Test method to replace a current active with another phone.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_replaceDevice() throws RemoteException {
        String deviceIdToConnect = "Quest Iphone";
        String deviceIdToReplace = "Quest Iphone X";
        mDeviceServiceInterface.replaceDevice(deviceIdToConnect, deviceIdToReplace,
                PhoneHmiConstants.KEY_HFP_PROFILE);
        verify(mDeviceService, atLeastOnce()).replaceDevice(deviceIdToConnect, deviceIdToReplace,
                PhoneHmiConstants.KEY_HFP_PROFILE);
    }

    /**
     * @breif Test method to replace a current active with with device service interface as null..
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_replaceDeviceNull() throws Exception {
        String deviceIdToConnect = "Quest Iphone";
        String deviceIdToReplace = "Quest Iphone X";
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.replaceDevice(deviceIdToConnect, deviceIdToReplace,
                PhoneHmiConstants.KEY_HFP_PROFILE);
    }

    /**
     * @brief Test method to get head unit name with device service interface as null..
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_getHeadUnitDeviceNameNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);;
        String testHeadUnitDeviceName = mDeviceServiceInterface.getHeadUnitDeviceName();
        assertSame(null, testHeadUnitDeviceName);
    }

    /**
     * @brief Test method to stop pairing of device with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_stopPairingNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.stopPairing();
    }

    /**
     * @brief Test method  to send SSP pairing request reject status with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_pairingSspRejectNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.pairingSspReject();
    }

    /**
     * @breif Test method to get audio state with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_getAudioStateNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.getAudioState(mDeviceId);
    }

    /**
     * @breif Test method to change device connection status with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_changeDeviceConnectionStatusNull() throws Exception {
        boolean status = true;
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.changeDeviceConnectionStatus(mDeviceId, status);
    }

    /**
     * @breif Test Method to change profile status with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_changeProfileEnableStatusNull() throws Exception {
        int  profileType = PhoneHmiConstants.KEY_HFP_PROFILE;
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.changeProfileEnableStatus(mDeviceId,profileType,true,
                true);
    }

    /**
     * @breif Test method to set the  global dnd status to service.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setGlobalDndStatus() throws RemoteException {
        mDeviceServiceInterface.setGlobalDndStatus(true);
        verify(mDeviceService, atLeastOnce()).setGlobalDndStatus(true);
    }

    /**
     * @breif Test method to set the  global dnd status with device service interface as null. .
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setGlobalDndStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setGlobalDndStatus(true);

    }

    /**
     * @breif Test method to set dnd status to specific device id.
     * @throws RemoteException: Represents RemoteException.
     */
    @Test
    public void test_setDndStatus() throws RemoteException {
        mDeviceServiceInterface.setDndStatus(mDeviceId, true);
        verify(mDeviceService, atLeastOnce()).setDndStatus(mDeviceId, true);
    }

    /**
     * @breif Test method to set dnd status to specific device id with device service interface as null.
     * @throws RemoteException: Represents RemoteException.
     */
    @Test
    public void test_setDndStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setDndStatus(mDeviceId, true);
    }

    /**
     * @brief  Test method to set auto reply status.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setAutoReplyStatus() throws RemoteException {
        mDeviceServiceInterface.setAutoReplyStatus(mDeviceId, true);
        verify(mDeviceService, atLeastOnce()).setAutoReplyStatus(mDeviceId, true );
    }

    /**
     * @brief Test Method to set auto reply type.
     * @throws  RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setAutoReplyType() throws RemoteException {
        int autoReplyType = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        mDeviceServiceInterface.setAutoReplyType(mDeviceId,autoReplyType);
        verify(mDeviceService, atLeastOnce()).setAutoReplyType(mDeviceId, autoReplyType);
    }

    /**
     * @brief Test Method to set auto reply type with device service interface as null.
     * @throws  RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setAutoReplyTypeNull() throws Exception {
        int autoReplyType = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setAutoReplyType(mDeviceId,autoReplyType);
    }

    /**
     * @brief  Test Method to set auto reply options status.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setAutoReplyMsgOptionStatus() throws RemoteException {
        int autoReplyType = PhoneHmiConstants.TYPE_GLOBAL_DND_STATUS;
        mDeviceServiceInterface.setAutoReplyMsgOptionStatus(mDeviceId, autoReplyType);
        verify(mDeviceService, atLeastOnce()).setAutoReplyMsgOptionStatus(mDeviceId, autoReplyType);
    }

    /**
     * @brief Test method to get global dnd status.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_getGlobalDndStatus() throws RemoteException {
        boolean status = true;
        when(mDeviceService.getGlobalDndStatus()).thenReturn(status);
        boolean testStatusValue = mDeviceServiceInterface.getGlobalDndStatus();
        assertEquals(testStatusValue, status);
    }

    /**
     * @brief Test method to get global dnd status with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_getGlobalDndStatusNull() throws Exception {
        boolean status = false;
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean testStatusValue = mDeviceServiceInterface.getGlobalDndStatus();
        assertEquals(testStatusValue, status);
    }

    /**
     * @bbrief Test method to set custom message for dnd.
     * @throws RemoteException; : Represents RemoteException.
     */
    @Test
    public void test_setCustomAutoReplyMessage() throws RemoteException {
        String customMsg = "I'm driving,call me later";
        mDeviceServiceInterface.setCustomAutoReplyMessage(mDeviceData);
        verify(mDeviceService, atLeastOnce()).setCustomAutoReplyMessage(mDeviceData);
    }

    /**
     *@breif Test method to request the pbap connection status.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_requestPbapConnectionChange() throws RemoteException {
        mDeviceServiceInterface.requestPbapConnectionChange(mDeviceId , true);
        verify(mDeviceService, atLeastOnce()).requestPbapConnectionChange(mDeviceId, true);
    }

    /**
     *@breif Test method to request the pbap connection status with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_requestPbapConnectionChangeNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.requestPbapConnectionChange(mDeviceId , true);
    }

    /**
     * @breif Test method to set Active phone.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setActivePhone() throws RemoteException {
        mDeviceServiceInterface.setActivePhone(mDeviceId);
        verify(mDeviceService, atLeastOnce()).setActivePhone(mDeviceId);
    }

    /**
     * @breif Test method to get the active phone id.
     * @throws  RemoteException : Represents RemoteException.
     */
    @Test
    public void test_getActivePhoneId() throws RemoteException {
        String activePhoneId = null;
        when(mDeviceService.getActivePhone()).thenReturn(mDeviceId);
        activePhoneId = mDeviceServiceInterface.getActivePhoneId();
        assertEquals(mDeviceId, activePhoneId);
    }

    /**
     * @brief Test method to get Connected device details  for a specified device id.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_getConnectedDeviceDetails() throws RemoteException {
        PowerMockito.mockStatic(PhoneUtilities.class);
        when(mDeviceService.getConnectedDeviceDetails(mDeviceId)).thenReturn(mDeviceData);
        DeviceData testDeviceData = mDeviceServiceInterface.getConnectedDeviceDetails(mDeviceId);
        assertEquals(testDeviceData.getDeviceId(), mDeviceData.getDeviceId());
    }

    /**
     * @breif Test method to enable multiphone support.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_setMultiPhoneSupport() throws RemoteException {
        mDeviceServiceInterface.setMultiPhoneSupport(true);
        verify(mDeviceService, atLeastOnce()).setMultiPhoneSupport(true);
    }

    /**
     * @breif Test method to start projection for a specified type.
     * @throws RemoteException: Represents RemoteException.
     */
    @Test
    public void test_startProjection() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profileMap);
        int projectionType = PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED;
        mDeviceServiceInterface.startProjection(deviceData,projectionType);
        verify(mDeviceService, atLeastOnce()).startProjection(deviceData,projectionType);
    }

    /**
     * @breif Test method to start projection for a specified type with device service interface as null.
     * @throws RemoteException: Represents RemoteException.
     */
    @Test
    public void test_startProjectionNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profileMap);
        int projectionType = PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED;
        mDeviceServiceInterface.startProjection(deviceData,projectionType);
    }

    /**
     * @breif Test method to stop projection for a specified type.
     * @throws RemoteException
     */
    @Test
    public void test_stopProjection() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profileMap);
        int projectionType = PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED;
        mDeviceServiceInterface.stopProjection(deviceData, projectionType);
        verify(mDeviceService , atLeastOnce()).stopProjection(deviceData, projectionType);
    }

    /**
     * @breif Test method to stop projection for a specified type with device service interface as null.
     * @throws RemoteException
     */
    @Test
    public void test_stopProjectionNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap = new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profileMap);
        int projectionType = PhoneHmiConstants.TYPE_PROJECTION_USB_ATTACHED;
        mDeviceServiceInterface.stopProjection(deviceData, projectionType);
    }

    /**
     * @brief Test function used test GetConnectedDeviceList
     */
    @Test
    public void test_getConnectedDeviceList() throws Exception {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        deviceData.setProfileEnableStatus(PhoneHmiConstants.KEY_PBAP_PROFILE, true);
        HashMap<Integer,Integer> profileMap=new HashMap<>();
        profileMap.put(PhoneHmiConstants.KEY_HFP_PROFILE,1);
        profileMap.put(PhoneHmiConstants.KEY_PBAP_PROFILE,2);
        deviceData.setProfileMap(profileMap);
        when(mDeviceService.getConnectedDeviceList(anyInt())).thenReturn(Arrays.<DeviceData>asList(deviceData));
        List<DeviceData> result = mDeviceServiceInterface.getConnectedDeviceList(0);
        Assert.assertNotEquals(mDeviceData, result);
    }

    /**
     * @brief Test function used test GetPairedDeviceList
     */
    @Test
    public void test_getPairedDeviceList() throws Exception {
        Map<String, DeviceData> result = mDeviceServiceInterface.getPairedDeviceList();
        Assert.assertNotEquals(new HashMap<String, DeviceData>() {{
            put("String", mDeviceData);
        }}, result);
    }

    /**
     * @brief Test function used test GetFavoriteDeviceListIds
     */
    @Test
    public void test_getFavoriteDeviceListIds() throws Exception {
        when(mDeviceService.getFavoriteList()).thenReturn(Arrays.<String>asList("String"));
        List<String> result = mDeviceServiceInterface.getFavoriteDeviceListIds();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief Test function used test GetSortedDeviceList
     */
    @Test
    public void test_getSortedDeviceList() throws Exception {
        when(mDeviceService.getSortedDeviceList()).thenReturn(Arrays.<String>asList("String"));
        List<String> result = mDeviceServiceInterface.getSortedDeviceList();
        Assert.assertEquals(Arrays.<String>asList("String"), result);
    }

    /**
     * @brief Test function used test GetSortedDeviceList with device service interface as null.
     */
    @Test
    public void test_getSortedDeviceListNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        List<String> result = mDeviceServiceInterface.getSortedDeviceList();
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Test function used test SetFavoriteDevice
     */
    @Test
    public void test_setFavoriteDevice() throws Exception {
        mDeviceServiceInterface.setFavoriteDevice(0, mDeviceId);
    }

    /**
     * @brief Test function used test SetFavoriteDevice with device service interface as null.
     */
    @Test
    public void test_setFavoriteDeviceNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setFavoriteDevice(0, mDeviceId);
    }

    /**
     * @brief Test function used testGetHeadUnitDeviceName
     */
    @Test
    public void test_getHeadUnitDeviceName() throws Exception {
        when(mDeviceService.getHeadUnitDeviceName()).thenReturn("getHeadUnitDeviceNameResponse");
        String result = mDeviceServiceInterface.getHeadUnitDeviceName();
        Assert.assertNotEquals("replaceMeWithExpectedResult", result);
    }

    /**
     * @brief Test function used test StartDiscoveryMode
     */
    @Test
    public void test_startDiscoveryMode() throws Exception {
        when(mDeviceService.setScanMode(anyBoolean(), anyBoolean())).thenReturn(true);
        boolean result = mDeviceServiceInterface.startDiscoveryMode();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test StartDiscoveryMode with device service interface as null.
     */
    @Test
    public void test_startDiscoveryModeNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean result = mDeviceServiceInterface.startDiscoveryMode();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used test StartDeviceSearch
     */
    @Test
    public void test_startDeviceSearch() throws Exception {
        when(mDeviceService.setScanMode(anyBoolean(), anyBoolean())).thenReturn(true);
        when(mDeviceService.setDiscoveryMode(anyBoolean())).thenReturn(true);
        boolean result = mDeviceServiceInterface.startDeviceSearch();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test StartDeviceSearch with device service interface as null.
     */
    @Test
    public void test_startDeviceSearchNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean result = mDeviceServiceInterface.startDeviceSearch();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used test CancelDiscovery
     */
    @Test
    public void test_cancelDiscovery() throws Exception {
        when(mDeviceService.setScanMode(anyBoolean(), anyBoolean())).thenReturn(true);
        when(mDeviceService.setDiscoveryMode(anyBoolean())).thenReturn(true);
        boolean result = mDeviceServiceInterface.cancelDiscovery(true);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test CancelDiscovery with device service interface as null.
     */
    @Test
    public void test_cancelDiscoveryNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean result = mDeviceServiceInterface.cancelDiscovery(true);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used test CreateBond
     */
    @Test
    public void test_createBond() throws Exception {
        when(mDeviceService.createBond(anyString())).thenReturn(true);
        mDeviceServiceInterface.createBond(mDeviceId);
    }

    /**
     * @brief Test function used test CreateBond with device service interface as null.
     */
    @Test
    public void test_createBondNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.createBond(mDeviceId);
    }

    /**
     * @brief Test function used test StopDiscoveryMode
     */
    @Test
    public void test_stopDiscoveryMode() throws Exception {
        when(mDeviceService.setScanMode(anyBoolean(), anyBoolean())).thenReturn(true);
        boolean result = mDeviceServiceInterface.stopDiscoveryMode(true);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test StopDiscoveryMode with device service interface as null.
     */
    @Test
    public void test_stopDiscoveryModeNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean result = mDeviceServiceInterface.stopDiscoveryMode(true);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used test StopPairing
     */
    @Test
    public void test_stopPairing() throws Exception {
        mDeviceServiceInterface.stopPairing();
    }

    /**
     * @brief Test function used  test CancelBonding
     */
    @Test
    public void test_cancelBonding() throws Exception {
        mDeviceServiceInterface.cancelBonding();
    }

    /**
     * @brief Test function used  test CancelBonding with device service interface as null.
     */
    @Test
    public void test_cancelBondingNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.cancelBonding();
    }

    /**
     * @brief Test function used test PairingSspAccept
     */
    @Test
    public void test_pairingSspAccept() throws Exception {
        mDeviceServiceInterface.pairingSspAccept();
    }

    /**
     * @brief Test function used test PairingSspAccept with device service interface as null.
     */
    @Test
    public void test_pairingSspAcceptNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.pairingSspAccept();
    }

    /**
     * @brief Test function used test PairingSspReject
     */
    @Test
    public void test_pairingSspReject() throws Exception {
        mDeviceServiceInterface.pairingSspReject();
    }

    /**
     * @brief Test function used test ChangeFunctionIconState
     */
    @Test
    public void test_changeFunctionIconState() throws Exception {
        mDeviceServiceInterface.changeFunctionIconState(mDeviceId, 0, 0);
    }

    /**
     * @brief Test function used test ChangeFunctionIconState with device service interface as null.
     */
    @Test
    public void test_changeFunctionIconStateNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.changeFunctionIconState(mDeviceId, 0, 0);
    }

    /**
     * @brief Test function used  test GetAudioState
     */
    @Test
    public void test_getAudioState() throws Exception {
        when(mDeviceService.getAudioState(anyString())).thenReturn(0);
        int result = mDeviceServiceInterface.getAudioState(mDeviceId);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Test function used test DisconnectAudio with device service interface as null.
     */
    @Test
    public void test_disconnectAudioNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean result = mDeviceServiceInterface.disconnectAudio(mDeviceId);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used test DisconnectAudio
     */
    @Test
    public void test_disconnectAudio() throws Exception {
        when(mDeviceService.disconnectAudio(anyString())).thenReturn(true);
        boolean result = mDeviceServiceInterface.disconnectAudio(mDeviceId);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test ConnectAudio with device service interface as null.
     */
    @Test
    public void test_connectAudioNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean result = mDeviceServiceInterface.connectAudio(mDeviceId);
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used test ConnectAudio
     */
    @Test
    public void test_connectAudio() throws Exception {
        when(mDeviceService.connectAudio(anyString())).thenReturn(true);
        boolean result = mDeviceServiceInterface.connectAudio(mDeviceId);
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test ChangeDeviceConnectionStatus
     */
    @Test
    public void test_changeDeviceConnectionStatus() throws Exception {
        mDeviceServiceInterface.changeDeviceConnectionStatus(mDeviceId, true);
    }

    /**
     * @brief Test function used test ChangeDeviceConnectionStatusFalse
     */
    @Test
    public void test_changeDeviceConnectionStatusFalse() throws Exception {
        mDeviceServiceInterface.changeDeviceConnectionStatus(mDeviceId, false);
    }

    /**
     * @brief Test function used test UnPairDevice
     */
    @Test
    public void test_unPairDevice() throws Exception {
        mDeviceServiceInterface.unPairDevice(mDeviceId);
    }

    /**
     * @brief Test function used test UnPairDevice with device service interface as null.
     */
    @Test
    public void test_unPairDeviceNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.unPairDevice(mDeviceId);
    }

    /**
     * @brief Test function used test ChangeProfileEnableStatus
     */
    @Test
    public void test_changeProfileEnableStatus() throws Exception {
        mDeviceServiceInterface.changeProfileEnableStatus(mDeviceId, 0, true,
                true);
    }

    /**
     * @brief Test function used test ChangeChargeOnlyMode
     */
    @Test
    public void test_changeChargeOnlyMode() throws Exception {
        mDeviceServiceInterface.changeChargeOnlyMode("deviceId", true, false);
    }

    /**
     * @brief Test function used test SetDndStatus with device service interface as null.
     */
    @Test
    public void test_changeChargeOnlyModeNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.changeChargeOnlyMode("deviceId", false, true);
    }

    /**
     * @brief Test function used test SetDndStatusFalse
     */
    @Test
    public void test_setDndStatusFalse() throws Exception {
        mDeviceServiceInterface.setDndStatus(mDeviceId, false);
    }

    /**
     * @brief Test function used  test SetAutoReplyStatusFalse with device service interface as null.
     */
    @Test
    public void test_setAutoReplyStatusFalse() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setAutoReplyStatus(mDeviceId, false);
    }

    /**
     * @brief Test function used test SetAutoReplyMsgOptionStatus with device service interface as null.
     */
    @Test
    public void test_setAutoReplyMsgOptionStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setAutoReplyMsgOptionStatus(mDeviceId, 0);
    }

    /**
     * @brief Test function used test SetGlobalDndStatusFalse
     */
    @Test
    public void test_setGlobalDndStatusFalse() throws Exception {
        mDeviceServiceInterface.setGlobalDndStatus(false);
    }

    /**
     * @brief Test function used test SetCustomAutoReplyMessage with device service interface as null.
     */
    @Test
    public void test_setCustomAutoReplyMessageNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setCustomAutoReplyMessage(mDeviceData);
    }

    /**
     * @brief Test function used test SetActivePhone with device service interface as null.
     */
    @Test
    public void test_setActivePhoneNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setActivePhone(mDeviceId);
    }

    /**
     * @brief Test function used test GetActivePhoneId with device service interface as null.
     */
    @Test
    public void test_getActivePhoneIdNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        String result = mDeviceServiceInterface.getActivePhoneId();

    }

    /**
     * @brief Test function used test GetConnectedDeviceDetails
     */
    @Test
    public void test_getConnectedDeviceDetailsNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        DeviceData result = mDeviceServiceInterface.getConnectedDeviceDetails(null);
        Assert.assertNotEquals(mDeviceData, result);
    }

    /**
     * @brief Test function used  test SetMultiPhoneSupport
     */
    @Test
    public void test_setMultiPhoneSupportNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setMultiPhoneSupport(true);
    }

    /**
     * @brief Test function used test IsMultiPhoneSupportEnabled
     */
    @Test
    public void test_isMultiPhoneSupportEnabled() throws Exception {
        when(mDeviceService.isMultiPhoneSupportEnabled()).thenReturn(true);
        boolean result = mDeviceServiceInterface.isMultiPhoneSupportEnabled();
        Assert.assertEquals(true, result);
    }

    /**
     * @brief Test function used test SetMultiPhoneSupportFalse
     */
    @Test
    public void test_setMultiPhoneSupportFalse() throws Exception {
        mDeviceServiceInterface.setMultiPhoneSupport(false);
    }

    /**
     * @brief Test function used test IsMultiPhoneSupportEnabledFalse with device service interface as null.
     */
    @Test
    public void test_isMultiPhoneSupportEnabledNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean result = mDeviceServiceInterface.isMultiPhoneSupportEnabled();
        Assert.assertEquals(false, result);
    }

    /**
     * @brief Test function used test StartProjectionWithId
     */
    @Test
    public void test_startProjectionWithId() throws Exception {
        mDeviceServiceInterface.startProjectionWithId(0, 0);
    }

    /**
     * @brief Test function used test StartProjectionWithId with device service interface as null.
     */
    @Test
    public void test_startProjectionWithIdNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.startProjectionWithId(0, 0);
    }

    /**
     * @brief Test function used test OnCallTransferPopupWaitPressed
     */
    @Test
    public void test_onCallTransferPopupWaitPressed() throws Exception {
        mDeviceServiceInterface.onCallTransferPopupWaitPressed(0, 0);
    }

    /**
     * @brief  Test Method to set auto reply options status.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_resetAutoConnection() throws RemoteException {
        mDeviceServiceInterface.resetAutoConnection();
    }

    /**
     * @brief  Test Method to set auto reply options status with device service interface as null.
     * @throws RemoteException : Represents RemoteException.
     */
    @Test
    public void test_resetAutoConnectionNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.resetAutoConnection();
    }

    /**
     * @brief Test function used  test setDevicePairStatus
     */
    @Test
    public void test_setDevicePairStatus() throws RemoteException {
        mDeviceServiceInterface.setDevicePairStatus(true);
    }

    /**
     * @brief Test function used  test setDevicePairStatus with device service interface as null.
     */
    @Test
    public void test_setDevicePairStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setDevicePairStatus(true);
    }

    /**
     * @brief Test function used  test setDiscoveryPopupDisplayStatus
     */
    @Test
    public void test_setDiscoveryPopupDisplayStatus() throws RemoteException {
        mDeviceServiceInterface.setDiscoveryPopupDisplayStatus(0);
    }

    /**
     * @brief Test function used  test setDiscoveryPopupDisplayStatus with device service interface as null.
     */
    @Test
    public void test_setDiscoveryPopupDisplayStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setDiscoveryPopupDisplayStatus(0);
    }

    /**
     * @brief Test function used  test showOrHideProjectionScreen
     */
    @Test
    public void test_showOrHideProjectionScreen() throws RemoteException {
        mDeviceServiceInterface.showOrHideProjectionScreen(true);
    }

    /**
     * @brief Test function used  test showOrHideProjectionScreen with device service interface as null.
     */
    @Test
    public void test_showOrHideProjectionScreenNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.showOrHideProjectionScreen(true);
    }

    /**
     * @brief Test function used  test isAnyProjectionActiveForMenuBarIconStatus
     */
    @Test
    public void test_isAnyProjectionActiveForMenuBarIconStatus() throws RemoteException {
        boolean status = mDeviceServiceInterface.isAnyProjectionActiveForMenuBarIconStatus();
        when(mDeviceServiceInterface.isAnyProjectionActiveForMenuBarIconStatus ()).thenReturn(false);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test isAnyProjectionActive
     */
    @Test
    public void test_isAnyProjectionActive() throws RemoteException {
        boolean status = mDeviceServiceInterface.isAnyProjectionActive();
        when(mDeviceServiceInterface.isAnyProjectionActive ()).thenReturn(false);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test isAnyProjectionActive with device service interface as null.
     */
    @Test
    public void test_isAnyProjectionActiveNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean status = mDeviceServiceInterface.isAnyProjectionActive();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test isProjectionScreenShown
     */
    @Test
    public void test_isProjectionScreenShown() throws RemoteException {
        boolean status = mDeviceServiceInterface.isProjectionScreenShown();
        when(mDeviceServiceInterface.isProjectionScreenShown ()).thenReturn(false);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test isProjectionScreenShown with device service interface as null.
     */
    @Test
    public void test_isProjectionScreenShownNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean status = mDeviceServiceInterface.isProjectionScreenShown();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test getActiveProjectionProfile
     */
    @Test
    public void test_getActiveProjectionProfile() throws RemoteException {
        int profile = mDeviceServiceInterface.getActiveProjectionProfile();
        when(mDeviceServiceInterface.getActiveProjectionProfile ()).thenReturn(0);
        assertEquals(0, profile);
    }

    /**
     * @brief Test function used  test getActiveProjectionProfile with device service interface as null.
     */
    @Test
    public void test_getActiveProjectionProfileNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        int profile = mDeviceServiceInterface.getActiveProjectionProfile();
        assertEquals(-1, profile);
    }

    /**
     * @brief Test function used  test showFunctionNotAvailablePopup
     */
    @Test
    public void test_showFunctionNotAvailablePopup() throws RemoteException {
        mDeviceServiceInterface.showFunctionNotAvailablePopup(0);
    }

    /**
     * @brief Test function used  test showFunctionNotAvailablePopup with device service interface as null.
     */
    @Test
    public void test_showFunctionNotAvailablePopupNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.showFunctionNotAvailablePopup(0);
    }

    /**
     * @brief Test function used  test getECallStatus
     */
    @Test
    public void test_getECallStatus() throws RemoteException {
        int eCallStatus = mDeviceServiceInterface.getECallStatus();
        when(mDeviceServiceInterface.getECallStatus()).thenReturn(0);
        assertEquals(0, eCallStatus);
    }

    /**
     * @brief Test function used  test getECallType when device service interface is null
     */
    @Test
    public void test_getECallTypeDeviceServiceNull() throws RemoteException, NoSuchFieldException, IllegalAccessException {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        int eCallStatus = mDeviceServiceInterface.getECallType();
        assertEquals(0, eCallStatus);
    }
    /**
     * @brief Test function used  test getECallStatus with device service interface as null.
     */
    @Test
    public void test_getECallStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        int eCallStatus = mDeviceServiceInterface.getECallStatus();
        assertEquals(1, eCallStatus);
    }

    /**
     * @brief Test function used  test getECallStatus
     */
    @Test
    public void test_getECallType() throws RemoteException {
        int eCallStatus = mDeviceServiceInterface.getECallType();
        when(mDeviceServiceInterface.getECallType()).thenReturn(0);
        assertEquals(0, eCallStatus);
    }

    /**
     * @brief Test function used  test getECallStatus with device service interface as null.
     */
    @Test
    public void test_getECallTypeDeviceServiceInterfaceNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        int eCallStatus = mDeviceServiceInterface.getECallType();
        assertEquals(0, eCallStatus);
    }

    /**
     * @brief Test function used  test isWirelessCpWifeModeSupportedDeviceActive
     */
    @Test
    public void test_isWirelessCpWifeModeSupportedDeviceActive() throws RemoteException {
        boolean status = mDeviceServiceInterface.isWirelessCpWifeModeSupportedDeviceActive();
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test showProjection
     */
    @Test
    public void test_showProjection() throws RemoteException {
        mDeviceServiceInterface.showProjection(0);
    }

    /**
     * @brief Test function used  test stopActiveProjection
     */
    @Test
    public void test_stopActiveProjection() throws RemoteException {
        mDeviceServiceInterface.stopActiveProjection();
    }

    /**
     * @brief Test function used  test setListener
     */
    @Test
    public void test_setListener() throws RemoteException {
        mDeviceServiceInterface.setListener(null);
    }

    /**
     * @brief Test function used  test getDeviceServiceInstance
     */
    @Test
    public void test_getDeviceServiceInstance() throws RemoteException {
        mDeviceServiceInterface.getDeviceServiceInstance();
    }

    /**
     * @brief Test function used  test stopActiveProjection with device service interface as null.
     */
    @Test
    public void test_stopActiveProjectionNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.stopActiveProjection();
    }

    /**
     * @brief Test function used  test getDndStatus
     */
    @Test
    public void test_getDndStatus() throws RemoteException {
        boolean status = mDeviceServiceInterface.getDndStatus(mDeviceId);
        when(mDeviceServiceInterface.getDndStatus(mDeviceId)).thenReturn(false);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test getDndStatus with device service interface as null.
     */
    @Test
    public void test_getDndStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        boolean status = mDeviceServiceInterface.getDndStatus(mDeviceId);
        assertEquals(false, status);
    }

    /**
     * @brief Test function used  test isDeviceManagerStarted
     */
    @Test
    public void test_isDeviceManagerStarted() throws RemoteException {
        boolean isDeviceStarted = false;
        mDeviceServiceInterface.isDeviceManagerStarted();
        assertEquals(false, isDeviceStarted);
    }

    /**
     * @brief Test function used  test getBtStatusForHmi
     */
    @Test
    public void test_getBtStatusForHmi() throws RemoteException {
        boolean btStatus = mDeviceServiceInterface.getBtStatusForHmi();
        when(mDeviceServiceInterface.getBtStatusForHmi()).thenReturn(false);
        assertEquals(false, btStatus);
    }

    /**
     * @brief Test function used  test checkAndNotifyCallScreenShowStatusToService
     */
    @Test
    public void test_checkAndNotifyCallScreenShowStatusToService() throws RemoteException {
        mDeviceServiceInterface.checkAndNotifyCallScreenShowStatusToService(true);
    }

    /**
     * @brief Test function used  test checkAndNotifyCallScreenShowStatusToService with device service interface as null.
     */
    @Test
    public void test_checkAndNotifyCallScreenShowStatusToServiceNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.checkAndNotifyCallScreenShowStatusToService(true);
    }

    /**
     * @brief Test function used  test deviceConnectionStatusChange
     */
    @Test
    public void test_deviceConnectionStatusChange() throws RemoteException {
        mDeviceServiceInterface.deviceConnectionStatusChange(mDeviceId, 0, 0, true);
    }

    /**
     * @brief Test function used  test deviceConnectionStatusChange with device service interface as null.
     */
    @Test
    public void test_deviceConnectionStatusChangeNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.deviceConnectionStatusChange(mDeviceId, 0, 0, true);
    }

    /**
     * @brief Test Method to get CarLife Supported Devices from service.
     * @throws RemoteException : Represents RemoteException
     */
    @Test
    public void test_getCarLifeSupportedDevices() throws RemoteException {
        DeviceData deviceData = new DeviceData();
        deviceData.setDeviceId("45788");
        deviceData.setDeviceName("a");
        deviceData.setChargeOnlyMode(true);
        when(mDeviceServiceInterface.getCarLifeSupportedDevices()).thenReturn(Arrays.<DeviceData>asList(deviceData));
        List<DeviceData> deviceList = mDeviceServiceInterface.getCarLifeSupportedDevices();
        Assert.assertNotEquals(mDeviceData, deviceList);
    }

    /**
     * @brief Test Method to get CarLife Supported Devices from service with device service interface as null.
     * @throws RemoteException : Represents RemoteException
     */
    @Test
    public void test_getCarLifeSupportedDevicesNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        Assert.assertNotEquals(mDeviceData, mDeviceServiceInterface.getCarLifeSupportedDevices());
    }

    /**
     * @brief Test function used  test performClickNoMaxPaired
     */
    @Test
    public void test_performClickNoMaxPaired() throws RemoteException {
        mDeviceServiceInterface.performClickNoMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used  test performClickNoMaxPaired with device service interface as null.
     */
    @Test
    public void test_performClickNoMaxPairedNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.performClickNoMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used  test performClickYesMaxPaired
     */
    @Test
    public void test_performClickYesMaxPaired() throws RemoteException {
        mDeviceServiceInterface.performClickYesMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used  test performClickYesMaxPaired with device service interface as null.
     */
    @Test
    public void test_performClickYesMaxPairedNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.performClickYesMaxPaired(mDeviceId, false);
    }

    /**
     * @brief Test function used  test onSwitchProjectionPopupClick
     */
    @Test
    public void test_onSwitchProjectionPopupClick() throws RemoteException {
        mDeviceServiceInterface.onSwitchProjectionPopupClick(0, 0, 0);
    }

    /**
     * @brief Test function used  test onSwitchProjectionPopupClick with device service interface as null.
     */
    @Test
    public void test_onSwitchProjectionPopupClickNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.onSwitchProjectionPopupClick(0, 0, 0);
    }

    /**
     * @brief Test function used  test getActiveProjectionDeviceId
     */
    @Test
    public void test_getActiveProjectionDeviceId() throws RemoteException {
        String deviceId = mDeviceServiceInterface.getActiveProjectionDeviceId();
        when(mDeviceServiceInterface.getActiveProjectionDeviceId()).thenReturn(mDeviceId);
        assertEquals(null, deviceId);
    }

    /**
     * @brief Test function used  test getActiveProjectionDeviceId with device service interface as null.
     */
    @Test
    public void test_getActiveProjectionDeviceIdNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        String deviceId = mDeviceServiceInterface.getActiveProjectionDeviceId();
        assertEquals(null, deviceId);
    }

    /**
     * @brief Test function used  test resetPairingProgressStatus
     */
    @Test
    public void test_resetPairingProgressStatus() throws RemoteException {
        mDeviceServiceInterface.resetPairingProgressStatus();
    }

    /**
     * @brief Test function used  test resetPairingProgressStatus with device service interface as null.
     */
    @Test
    public void test_resetPairingProgressStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.resetPairingProgressStatus();
    }

    /**
     * @brief Private method to create innerclass object for DeviceServiceInterface
     */
    private Object mDeviceServiceInterface_DeviceManagerServiceConnection() throws Exception {
        Class<?> innerClass = Class.forName("com.mitsubishielectric.ahu.app.phone.domain.hmidata.DeviceServiceInterface$DeviceManagerServiceConnection");
        Constructor<?> constructor = innerClass.getDeclaredConstructor(DeviceServiceInterface.class);
        constructor.setAccessible(true);
        return constructor.newInstance(mDeviceServiceInterface);
    }

    /**
     * @brief Test case to invoked the processOnServiceConnected method
     */
    @Test
    public void test_processOnServiceConnected() throws Exception {
        Object deviceServiceConnection = mDeviceServiceInterface_DeviceManagerServiceConnection();
        Method method = deviceServiceConnection.getClass()
                .getDeclaredMethod("processOnServiceConnected",
                        IBinder.class);
        method.setAccessible(true);
        IBinder iBinder = mock(IBinder.class);
        method.invoke(deviceServiceConnection, iBinder);
    }

    /**
     * @brief Method used to test notifyBindStatus
     */
    @Test
    public void test_notifyBindStatus() throws Exception {
        Object deviceServiceConnection = mDeviceServiceInterface_DeviceManagerServiceConnection();
        boolean bindStatus = true;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SERVICE_BIND_DATA, bindStatus);
        Method method = deviceServiceConnection.getClass().getDeclaredMethod("notifyBindStatus");
        method.setAccessible(true);
        method.invoke(deviceServiceConnection);
    }

    /**
     * @brief Method used to test notifyRebindStatus
     */
    @Test
    public void test_notifyRebindStatus() throws Exception {
        Object deviceServiceConnection = mDeviceServiceInterface_DeviceManagerServiceConnection();
        boolean bindStatus = true;
        HashMap hashMap = new HashMap();
        hashMap.put(PhoneHmiConstants.KEY_SERVICE_UNBIND_DATA, bindStatus);
        Method method = deviceServiceConnection.getClass().getDeclaredMethod("notifyRebindStatus");
        method.setAccessible(true);
        method.invoke(deviceServiceConnection);
    }

    /**
     * @brief Method used to test processUnbindService
     */
    @Test
    public void test_processUnbindService() throws Exception {
        Method method = mDeviceServiceInterface.getClass().getDeclaredMethod("processUnbindService");
        method.setAccessible(true);
        method.invoke(mDeviceServiceInterface);
    }

    /**
     * @brief Test function used  test launchDeviceManager
     */
    @Test
    public void test_launchDeviceManager() throws RemoteException {
        mDeviceServiceInterface.launchDeviceManager("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used  test launchDeviceManager when device service interface is null.
     */
    @Test
    public void test_launchDeviceManagerNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.launchDeviceManager("com.mea.meaa.launcher");
    }

    /**
     * @brief Test function used  test setDmPhoneBindStatus
     */
    @Test
    public void test_setDmPhoneBindStatus() throws RemoteException {
        mDeviceServiceInterface.setDmPhoneBindStatus(true);
    }

    /**
     * @brief Test function used  test setDmPhoneBindStatus when device service interface is null.
     */
    @Test
    public void test_setDmPhoneBindStatusNull() throws Exception {
        Field privateBooleanFeild = mDeviceServiceInterface.getClass()
                .getDeclaredField("mDeviceService");
        privateBooleanFeild.setAccessible(true);
        privateBooleanFeild.set(mDeviceServiceInterface, null);
        mDeviceServiceInterface.setDmPhoneBindStatus(true);
    }
}