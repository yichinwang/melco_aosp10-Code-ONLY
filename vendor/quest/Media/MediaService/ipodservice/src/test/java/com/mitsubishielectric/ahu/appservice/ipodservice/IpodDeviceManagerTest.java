/**
 * @file      IpodDeviceManagerTest.java
 * @brief     This file contains the Junit test cases for IpodDeviceManager class.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.ipodservice;

import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;

import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.lib.ipodserviceinterface.MediaIpodDevice;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.IpodDevice;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionmanager.ipod.IpodIapManagerProxy;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;


/**
 * @brief Class contains the JUnit test cases for IpodDeviceManager class.
 * All the test cases for methods in the IpodServiceInterface is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito", "org.robolectric.*","android.*" })
@Config(manifest = Config.NONE)
@PrepareForTest({LogUtility.class,IpodDeviceManager.class,MediaIpodDevice.class, UsbDevice.class})
@PowerMockListener(AnnotationEnabler.class)
public class IpodDeviceManagerTest {

    /**
     * Instance of PowerMockRule.
    */
    @Rule
    public PowerMockRule rule = new PowerMockRule();
    /**
     * Member variable for keeping the instance of IpodDeviceManager
     */

    private IpodDeviceManager mIpodDeviceManager;

    /**
     * Member variable for keeping the instance of MediaIpodDevice.
     */
    @Mock
    private MediaIpodDevice mMediaIpodevice;

    /**
     * Member variable for keeping the instance of IpodDevice.
     */
    @Mock
    private IpodDevice mIpodDevice;

    /**
     * Member variable for keeping the instance of IpodDevice.
     */
    @Mock
    private UsbDevice mUsbDevice;

    /**
     * Member variable for keeping the instance of IipodServiceNotification.
     */
    @Mock
    private IipodServiceNotification mIipodServiceNotification;

    /**
     * Member variable for keeping the instance of IpodIapManagerProxy.
     */
    @Mock
    private IpodIapManagerProxy mIpodIapManagerProxy;

    /**
     * Member variable for keeping the instance of ipod list.
     */
    @Mock
    private List<IpodDevice> mIpodList;


    /**
     * @brief Method which initialize mocks
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        LogUtility logUtility = mock(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt()))
                .thenReturn(logUtility);
        MockitoAnnotations.initMocks(this);
        mIpodDevice=mock(IpodDevice.class);
        mUsbDevice=mock(UsbDevice.class);
        when(mIpodDevice.getUsbDevice()).thenReturn(mUsbDevice);
        mIpodIapManagerProxy=mock(IpodIapManagerProxy.class);
        mIipodServiceNotification=mock(IipodServiceNotification.class);


        mIpodDeviceManager=new IpodDeviceManager(mIipodServiceNotification,mIpodIapManagerProxy);
    }

    /**
     * @brief Method to test onIpodInitSuccess method
     */
    @Test
    public void test_onIpodInitSuccess() {
        mIpodDeviceManager.onIpodInitSuccess();
        verify(mIipodServiceNotification, Mockito.atLeastOnce()).notifyIpodInitSuccess();
    }

    /**
     * @brief Method to test onConnectStatusChanged method
     */
    @Test(expected = Exception.class)
    public void test_onConnectStatusChanged() throws Exception{
        mIpodDeviceManager.onConnectStatusChanged(Constants.ConnectionStatus.CONNECTED, mIpodDevice);
        whenNew(MediaIpodDevice.class).withNoArguments().thenReturn(mMediaIpodevice);
        verify(mIpodDeviceManager,timeout(500).times(1))
                .onConnectStatusChanged(Constants.ConnectionStatus.CONNECTED, mIpodDevice);
    }

    /**
     * @brief Method to test  onIpodEvent method
     */
    @Test
    public void test_onIpodEvent() throws Exception{
        Method privateMethod = mIpodDeviceManager.getClass().getDeclaredMethod("onIpodEvent", int.class);
        privateMethod.invoke(mIpodDeviceManager,0x0b);
    }

    /**
     * @brief Method to test getIpodDeviceList method
     */
    @Test
    public void test_getIpodDeviceList() throws Exception{
        mIpodDeviceManager.getIpodDeviceList();
        whenNew(MediaIpodDevice.class).withNoArguments().thenReturn(mMediaIpodevice);
        when(mIpodDevice.getUsbDevice()).thenReturn(mUsbDevice);
        when(mUsbDevice.getDeviceId()).thenReturn(123);
        when(mUsbDevice.getSerialNumber()).thenReturn("123");
        List<IpodDevice> mIpodDeviceList = new ArrayList<>();
        mIpodDeviceList.add(mIpodDevice);
        when(mIpodIapManagerProxy.getIpodDevices()).thenReturn(mIpodDeviceList);
    }

    /**
     * @brief Method to test getConnectionStatus method
     */
    @Test
    public void test_getConnectionStatus() {
        mIpodDeviceManager.getConnectionStatus();
        verify(mIpodIapManagerProxy,Mockito.atLeastOnce()).getIpodConnectStatus();
    }

    /**
     * @brief Method to test selectIpodSource method
     */
    @Test
    public void test_selectIpodSource() throws NoSuchFieldException, IllegalAccessException {
        List<IpodDevice> mIpodDeviceList = new ArrayList<>();
        mIpodDeviceList.add(mIpodDevice);
        when(mIpodIapManagerProxy.getIpodDevices()).thenReturn(mIpodDeviceList);
        setReflectPrivateFinalField("mIpodIapManagerProxy").set(mIpodDeviceManager, mIpodIapManagerProxy);
        Assert.assertEquals(false, mIpodDeviceManager.selectIpodSource(0));
        Assert.assertEquals(false, mIpodDeviceManager.selectIpodSource(1));
    }

    /**
     * @brief Method called when releasing an object
     */
    @After
    public void releaseObj() {
        mIpodDeviceManager = null;
    }

    /**
     * @brief Method for reflection of private final variable.
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException Handles unhandled NoSuchFieldException
     */
    private Field setReflectPrivateFinalField(String declarable)
            throws NoSuchFieldException, IllegalAccessException {
        Field field = mIpodDeviceManager.getClass().getDeclaredField(declarable);
        field.setAccessible(true);
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.set(field, field.getModifiers() & ~Modifier.FINAL);
        return field;
    }
}