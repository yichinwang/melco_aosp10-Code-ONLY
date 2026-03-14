/**
 * @file      MediaConnectionManagerTest.java
 * @brief     This file contains the Junit test cases for MediaConnectionManagerTest class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Praveen P G
 */
package com.mitsubishielectric.ahu.appservice.mtpservice.utils;

import android.content.Context;
import android.content.res.Resources;
import android.os.IBinder;
import android.util.DisplayMetrics;

import com.mitsubishielectric.ahu.appservice.mtpservice.MtpService;
import com.mitsubishielectric.ahu.appservice.mtpservice.MtpServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubInfoResult;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.internal.util.reflection.FieldSetter;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.USB_GROUP1;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mock;

/**
 * @brief Class contains the JUnit test cases for MediaConnectionManagerTest class.
 * All the test cases for methods in the MediaConnectionManagerTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({LogUtility.class, ExtSrvManager.class,
        ConnectionManagementServiceManager.class})
public class MediaConnectionManagerTest {
    /**
     * Variable for holding instance of MediaConnectionManager.
     */
    MediaConnectionManager mMediaConnectionManager;
    /**
     * Instance of ConnectionManagementService.
     */
    @Mock
    ConnectionManagementServiceManager mCmsManager;

    /**
     * Variable to store mock object of ConnectionManagementServiceManager.
     */
    @Mock
    ConnectionManagementServiceManager mConnectionManagementServiceManager;

    /**
     * Variable to store the object of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Mock of Context class.
     */

    private Context mContext;

    /**
     * Member variable to keep list of port numbers for the source USB1
     */
    private List<String> mUsb1PortList = new ArrayList<>();

    /**
     * Member variable to keep list of port numbers for the source USB1
     */
    private List<String> mUsb2PortList = new ArrayList<>();

    /**
     * Mock of Resources class.
     */
    private Resources mResources;

    /**
     * Mock of DisplayMetrics class.
     */
    private DisplayMetrics mDisplayMatrics;

    /**
     * Variable to store mock object of xtSrvManager.
     */
    @Mock
    ExtSrvManager extSrvManager;

    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setUp()  throws Exception{
        mContext=mock(Context.class);
        mResources=mock(Resources.class);
        mDisplayMatrics=mock(DisplayMetrics.class);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = Mockito.mock(LogUtility.class);
        Whitebox.setInternalState(LogUtility.class, "sLogUtility", logUtility);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(logUtility);
        PowerMockito.mockStatic(ConnectionManagementServiceManager.class);
        when(mLogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.mockStatic(ExtSrvManager.class);
        mMediaConnectionManager  = MediaConnectionManager.getInstance();
        Whitebox.setInternalState(mMediaConnectionManager, "mCmsManager",mCmsManager);
        when(ExtSrvManager.getInstance()).thenReturn(extSrvManager);
        IBinder iBinder= Mockito.mock(IBinder.class);

        when(extSrvManager.getService(Const.CMS_SERVICE)).thenReturn(iBinder);
    }

    /**
     * @brief Method to test init method.
     * @exception Exception: Handles unhandled exception.
     */
    @Test
    public void test_init() throws Exception {
        mMediaConnectionManager.init();
        when(extSrvManager.getService(Const.CMS_SERVICE)).thenReturn(null);
        mMediaConnectionManager.init();
        when(ExtSrvManager.getInstance()).thenReturn(null);
        mMediaConnectionManager.init();
    }

    /**
     * @brief Method for testing getInstance method.
     */
    @Test
    public void test_getInstance() throws Exception {
        MediaConnectionManager result = MediaConnectionManager.getInstance();
        Assert.assertNotEquals(null, result);
    }

    /**
     * @brief Method for testing getSourceType method.
     */
    @Test
    public void test_getSourceType() throws Exception {
        mUsb1PortList = Whitebox.getInternalState(mMediaConnectionManager,"mUsb1PortList");
        mUsb1PortList.add("");
        mUsb1PortList.add("1");
        mMediaConnectionManager.getSourceType("");
        mUsb2PortList = Whitebox.getInternalState(mMediaConnectionManager,"mUsb2PortList");
        mUsb1PortList.clear();
        mUsb1PortList.add("2");
        mUsb2PortList.add("");
        mUsb2PortList.add("1");
        mMediaConnectionManager.getSourceType("");
        mUsb1PortList.clear();
        mUsb2PortList.clear();
        mUsb1PortList.add("2");
        mUsb2PortList.add("3");
        mMediaConnectionManager.getSourceType("");
        DeviceInformation deviceInfo = mock(  DeviceInformation.class);
        DeviceInformation info1 = new DeviceInformation();
        List <DeviceInformation> deviceInformations = new ArrayList<>();
        deviceInformations.add(info1);
        when(mCmsManager.getDevicesByQuery(new DeviceQuery()
                .isConnected(com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB)
                .matchExtra(com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM, ""))).thenReturn(deviceInformations);
        MediaHubInfoResult result = mock(MediaHubInfoResult.class);
        when(mCmsManager.getMediaHubInformation()).thenReturn(result);
        when(result != null && !result.isExpectedHub()).thenReturn(false);
        mMediaConnectionManager.getSourceType("");
        when(result != null && !result.isExpectedHub()).thenReturn(true);
        mMediaConnectionManager.getSourceType("");
        Whitebox.setInternalState(mMediaConnectionManager,"mCmsManager", (Object[]) null);
        mMediaConnectionManager.getSourceType("");
    }

    /**
     * @brief Method for testing getSourceTypeFromDeviceList method.
     */
    @Test
    public void test_getSourceTypeFromDeviceList() throws Exception {
        List<DeviceInformation> devicesList = new ArrayList<>();
        devicesList.add(new DeviceInformation());
        devicesList.add(new DeviceInformation());
        devicesList.add(new DeviceInformation());
            setReflectPrivateMethod_withParam("getSourceTypeFromDeviceList",
                    String.class, List.class).invoke(mMediaConnectionManager,"1",devicesList);
    }

    /**
     * @brief Method for testing getSourceTypeFromHubDescriptors method.
     */
    @Test
    public void test_getSourceTypeFromHubDescriptors() throws Exception {
        mLogUtility = LogUtility.getLogInstance();
            setReflectPrivateMethod_withParam("getSourceTypeFromHubDescriptors",
                    String.class, int.class).invoke(mMediaConnectionManager,"1", Constants.SourceType.USB1);
    }

    /**
     * @brief Method for testing getPortIdListFromActualHub method.
     */
    @Test
    public void test_getPortIdListFromActualHub() throws Exception {
        mLogUtility = LogUtility.getLogInstance();
        MediaHubInfoResult mediaHubInfoResult = mConnectionManagementServiceManager.getMediaHubInformation();
            setReflectPrivateMethod_withParam("getPortIdListFromActualHub",
                    MediaHubInfoResult.class, String.class).invoke(mMediaConnectionManager,mediaHubInfoResult,
                    String.valueOf(Constants.HubType.VID_2996_PID_0117));
    }

    /**
     * @brief Method for testing getVehicleModelOfActualHub method.
     */
    @Test
    public void test_getVehicleModelOfActualHub() throws Exception {
        mLogUtility = LogUtility.getLogInstance();
        MediaHubInfoResult mediaHubInfoResult = mConnectionManagementServiceManager.getMediaHubInformation();
            setReflectPrivateMethod_withParam("getVehicleModelOfActualHub",
                    MediaHubInfoResult.class).invoke(mMediaConnectionManager,mediaHubInfoResult);
    }

    /**
     * @brief Method for testing getSourceTypeFromPortId method.
     */
    @Test
    public void test_getSourceTypeFromPortId() throws Exception {
        mLogUtility = LogUtility.getLogInstance();
        MediaHubInfoResult mediaHubInfoResult = mConnectionManagementServiceManager.getMediaHubInformation();
            setReflectPrivateMethod_withParam("getSourceTypeFromPortId",
                    int.class,String.class,MediaHubInfoResult.class).invoke(mMediaConnectionManager,1,"1",mediaHubInfoResult);
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mMediaConnectionManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod(String name) throws NoSuchMethodException {
        Method method = mMediaConnectionManager.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private method.
     * @return object of the reflection field
     * @throws NoSuchMethodException: Handles unhandled NoSuchMethodException
     */
    public Method setReflectPrivateMethod_withParam(String name, Class<?>... parameterTypes) throws NoSuchMethodException {
        Method method = mMediaConnectionManager.getClass().getDeclaredMethod(name, parameterTypes);
        method.setAccessible(true);
        return method;
    }

    /**
     * @brief Method for reflection of private variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field setReflectPrivateField(String declarable)
            throws NoSuchFieldException {
        Field field = mMediaConnectionManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

}

