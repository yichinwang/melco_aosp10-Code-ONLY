/**
 * @file        SourceFactoryTest.java
 * @brief       This file contains the Junit test cases for SourceFactory class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Resmi T M
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.factory;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAudioMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.mediaservice.MediaServiceLogIds;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.ISourceBase;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.IServiceConnection;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaConfigManager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VehicleConfig;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.modules.junit4.PowerMockRunnerDelegate;
import org.powermock.modules.junit4.rule.PowerMockRule;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.Map;

import static com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants.TAG;
import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertNull;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 
 * @brief Class contains the JUnit test cases for SourceFactory class.
 * All the test cases for methods in the SourceFactory is included in this class.
 */

@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, EISState.class, EAudioMode.class, ESystemState.class, SourceFactory.class})
@Config(manifest = Config.NONE)
public class SourceFactoryTest {

    /**
     * instance of SourceFactory.
     */
    private SourceFactory mSourceFactory;

    /**
     * instance of Map.
     */
    @Mock
    private LinkedHashMap<String, ISourceBase> mClassMap;

    /**
     * Variable to store the object of LogUtility
     */
    @Mock
    private LogUtility mLogUtility;

    /**
     * Instance of Context.
     */
    @Mock
    Context mContext;

    /**
     *  Mock Instance of ServiceConnection.
     */
    @Mock
    IServiceConnection mServiceConnection;

    /**
     * Mock Instance of ServiceConnection.
     */
    @Mock
    EISState mEisState;

    /**
     * Mock Instance of EAudioMode.
     */
    @Mock
    EAudioMode mEAudioMode;
    /**
     * Mock instance of ESystemState
     */
    @Mock
    ESystemState mESystemState;

    /**
     * Variable to store the object of PowerMockRule.
     */
    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();

    /**
     * @brief Method to initialize mock
     */
    @Before
    public void setup() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        mLogUtility = PowerMockito.mock(LogUtility.class);
        when(LogUtility.getLogUtilityInstance(LogUtility.MEDIA_SRV_FUNCTION_ID))
                .thenReturn(mLogUtility);
        mSourceFactory = SourceFactory.getInstance();
    }

    /**
     * @brief Method to test get instance.
     */
    @Test
    public void test_getInstance() throws Exception {
        SourceFactory sourceFactory = SourceFactory.getInstance();
        Assert.assertNotNull(sourceFactory);
    }

    /**
     * @brief Method to test initSources.
     */
    @Test
    public void test_initSources() {
        SourceFactory mSourceFactory = Mockito.spy(SourceFactory.class);
        mSourceFactory.initSources(mContext, mServiceConnection, true);
        verify(mSourceFactory, atLeastOnce()).initSources(mContext, mServiceConnection, true);
    }

    /**
     * @brief Method to test onEisStateChange.
     */
    @Test
    public void test_onEisStateChange() {
        SourceFactory mSourceFactory = Mockito.spy(SourceFactory.class);
        mSourceFactory.onEisStateChange(mEisState);
        verify(mSourceFactory, atLeastOnce()).onEisStateChange(mEisState);
    }

    /**
     * @brief Method to test onAudioModeChange.
     */
    @Test
    public void test_onAudioModeChange() {
        SourceFactory mSourceFactory = Mockito.spy(SourceFactory.class);
        mSourceFactory.onAudioModeChange(mEAudioMode);
        verify(mSourceFactory, atLeastOnce()).onAudioModeChange(mEAudioMode);
    }

    /**
     * @brief Method to test onSystemStateChange.
     */
    @Test
    public void test_onSystemStateChange() {
        SourceFactory mSourceFactory = Mockito.spy(SourceFactory.class);
        mSourceFactory.onSystemStateChange(mESystemState);
        verify(mSourceFactory, atLeastOnce()).onSystemStateChange(mESystemState);
    }

    /**
     * @brief Method to test forceStopServices.
     */
    @Test
    public void test_forceStopServices() throws Exception {
        mSourceFactory.forceStopServices();
    }

    /**
     * @brief Method to test destroySourcese.
     */
    @Test(expected = Exception.class)
    public void test_destroySources() throws Exception {
        mSourceFactory.destroySources();
    }

    /**
     * @brief Method to test getSupportServiceCount.
     */
    @Test
    public void test_getSupportServiceCount() throws Exception {
        mSourceFactory.getSupportServiceCount();
    }

    /**
     * @brief Method to test get Source Manager.
     * @exception Exception: Handles unhandled exception.
     */
    @Test
    public void test_getSourceManagerAUX() throws Exception {
        ISourceBase sourceBase = mock(ISourceBase.class);
        SourceFactory sourceFactory = Mockito.spy(mSourceFactory);
        mClassMap.put(Constants.ServiceType.USB_MSC1, sourceBase);
        sourceFactory.getSourceManager(Constants.ServiceType.AUX);
        Mockito.verify(sourceFactory, Mockito.atLeastOnce()).getSourceManager(Constants.ServiceType.AUX);
    }

    /**
     * @brief Method to test get Source Manager.
     */
    @Test
    public void test_getSourceManager() throws Exception {
        ISourceBase sourceBase = mock(ISourceBase.class);
        mClassMap.put(Constants.ServiceType.USB_MSC1, sourceBase);
        mClassMap.get(Constants.ServiceType.USB_MSC1);
        mSourceFactory.getSourceManager(Constants.ServiceType.INVALID);
        Mockito.verify(mClassMap, Mockito.atLeastOnce()).get(Constants.ServiceType.USB_MSC1);
    }

    /**
     * @brief Method to test get Source Manager.
     */
    @Test
    public void test_getSourceManager_InvalidArg() throws Exception {
        assertNull(mSourceFactory.getSourceManager("10"));
    }

    /**
     * @brief Method called when releasing object
     */
    @After
    public void releaseObj() {
        mSourceFactory = null;
    }

    /**
     * @brief Method for testing the registerAvailableServices method
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_registerAvailableServices_TC1_500_BEV() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        MediaConfigManager mediaConfigManager = MediaConfigManager.getInstance();
        VehicleConfig vehicleConfig = new VehicleConfig();
        vehicleConfig.setSiriusxmPresence(true);
        vehicleConfig.setUsbPresence(Constants.UsbPresence.USB_1);
        vehicleConfig.setAuxPresence(Constants.AuxPresence.PRESENT);
        vehicleConfig.setVehicleModel(Constants.VehicleModelString.BEV);
        getReflectPrivateField(MediaConfigManager.class, "mVehicleConfig")
                .set(mediaConfigManager, vehicleConfig);
        getReflectPrivateMethod(MediaConfigManager.class, "initUsbPorts")
                .invoke(mediaConfigManager);
        getReflectPrivateField(SourceFactory.class, "mIsServicesRegistered")
                .set(mSourceFactory, false);
        mClassMap = new LinkedHashMap<>();
        getReflectPrivateField(SourceFactory.class, "mClassMap")
                .set(mSourceFactory, mClassMap);
        long beforeTime = System.currentTimeMillis();
        mSourceFactory.registerAvailableServices();
        long afterTime = System.currentTimeMillis();
        System.out.println("Time taken for insert(ms):" + (afterTime - beforeTime));
        int serviceCount = mSourceFactory.getSupportServiceCount();
        assertEquals(mClassMap.size(), serviceCount);
        System.out.println("ServiceCount:" + serviceCount);
        System.out.println();
        beforeTime = System.currentTimeMillis();
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType:" + entry.getKey());
            System.out.println("value:" + entry.getValue());
            System.out.println();
        }
        afterTime = System.currentTimeMillis();
        System.out.println("Time taken for iterate(ms):" + (afterTime - beforeTime));
    }

    /**
     * @brief Method for testing the registerAvailableServices method
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_registerAvailableServices_TC2_TORO() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        MediaConfigManager mediaConfigManager = MediaConfigManager.getInstance();
        VehicleConfig vehicleConfig = new VehicleConfig();
        vehicleConfig.setSiriusxmPresence(true);
        vehicleConfig.setUsbPresence(Constants.UsbPresence.USB_2);
        vehicleConfig.setAuxPresence(Constants.AuxPresence.PRESENT);
        vehicleConfig.setVehicleModel(Constants.VehicleModelString.TORO);
        getReflectPrivateField(MediaConfigManager.class, "mVehicleConfig")
                .set(mediaConfigManager, vehicleConfig);
        getReflectPrivateMethod(MediaConfigManager.class, "initUsbPorts")
                .invoke(mediaConfigManager);
        getReflectPrivateField(SourceFactory.class, "mIsServicesRegistered")
                .set(mSourceFactory, false);
        mClassMap = new LinkedHashMap<>();
        getReflectPrivateField(SourceFactory.class, "mClassMap")
                .set(mSourceFactory, mClassMap);
        mSourceFactory.registerAvailableServices();
        int serviceCount = mSourceFactory.getSupportServiceCount();
        assertEquals(mClassMap.size(), serviceCount);
        System.out.println("ServiceCount:" + serviceCount);
        System.out.println();
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType:" + entry.getKey());
            System.out.println("value:" + entry.getValue());
            System.out.println();
        }
    }

    /**
     * @brief Method for testing the registerAvailableServices method
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_registerAvailableServices_TC3_TORO_MCA() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        MediaConfigManager mediaConfigManager = MediaConfigManager.getInstance();
        VehicleConfig vehicleConfig = new VehicleConfig();
        vehicleConfig.setSiriusxmPresence(true);
        vehicleConfig.setUsbPresence(Constants.UsbPresence.USB_1);
        vehicleConfig.setAuxPresence(Constants.AuxPresence.PRESENT);
        vehicleConfig.setVehicleModel(Constants.VehicleModelString.TORO_MCA);
        getReflectPrivateField(MediaConfigManager.class, "mVehicleConfig")
                .set(mediaConfigManager, vehicleConfig);
        getReflectPrivateMethod(MediaConfigManager.class, "initUsbPorts")
                .invoke(mediaConfigManager);
        getReflectPrivateField(SourceFactory.class, "mIsServicesRegistered")
                .set(mSourceFactory, false);
        mClassMap = new LinkedHashMap<>();
        getReflectPrivateField(SourceFactory.class, "mClassMap")
                .set(mSourceFactory, mClassMap);
        mSourceFactory.registerAvailableServices();
        int serviceCount = mSourceFactory.getSupportServiceCount();
        assertEquals(mClassMap.size(), serviceCount);
        System.out.println("ServiceCount:" + serviceCount);
        System.out.println();
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType:" + entry.getKey());
            System.out.println("value:" + entry.getValue());
            System.out.println();
        }
    }

    /**
     * @brief Method for testing the registerAvailableServices method
     * @throws NoSuchFieldException
     * @throws IllegalAccessException
     */
    @Test
    public void test_registerAvailableServices_TC3_G_CHEROKEE() throws NoSuchFieldException, IllegalAccessException,
            NoSuchMethodException, InvocationTargetException {
        MediaConfigManager mediaConfigManager = MediaConfigManager.getInstance();
        VehicleConfig vehicleConfig = new VehicleConfig();
        vehicleConfig.setSiriusxmPresence(true);
        vehicleConfig.setUsbPresence(Constants.UsbPresence.USB_2);
        vehicleConfig.setAuxPresence(Constants.AuxPresence.PRESENT);
        vehicleConfig.setVehicleModel(Constants.VehicleModelString.G_CHEROKEE);
        getReflectPrivateField(MediaConfigManager.class, "mVehicleConfig")
                .set(mediaConfigManager, vehicleConfig);
        getReflectPrivateMethod(MediaConfigManager.class, "initUsbPorts")
                .invoke(mediaConfigManager);
        getReflectPrivateField(SourceFactory.class, "mIsServicesRegistered")
                .set(mSourceFactory, false);
        mClassMap = new LinkedHashMap<>();
        getReflectPrivateField(SourceFactory.class, "mClassMap")
                .set(mSourceFactory, mClassMap);
        mSourceFactory.registerAvailableServices();
        int serviceCount = mSourceFactory.getSupportServiceCount();
        assertEquals(mClassMap.size(), serviceCount);
        System.out.println("ServiceCount:" + serviceCount);
        System.out.println();
        for (Map.Entry<String, ISourceBase> entry : mClassMap.entrySet()) {
            System.out.println("ServiceType:" + entry.getKey());
            System.out.println("value:" + entry.getValue());
            System.out.println();
        }
    }

    /**
     * @brief Method to test getUsbServiceCount.
     */
    @Test
    public void test_getUsbServiceCount_Usb1() throws Exception {
        int usb1Count = 1;
        getReflectPrivateField(SourceFactory.class, "mUsb1ServiceCount")
                .set(mSourceFactory, usb1Count);
        assertEquals(usb1Count, mSourceFactory.getUsbServiceCount(Constants.SourceType.USB1));
    }

    /**
     * @brief Method to test getUsbServiceCount.
     */
    @Test
    public void test_getUsbServiceCount_Usb2() throws Exception {
        int usb2Count = 4;
        getReflectPrivateField(SourceFactory.class, "mUsb2ServiceCount")
                .set(mSourceFactory, usb2Count);
        assertEquals(usb2Count, mSourceFactory.getUsbServiceCount(Constants.SourceType.USB2));
    }

    /**
     * @brief Method for reflection of private variable.
     * @param classType class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Field getReflectPrivateField(Class classType, String declarable)
            throws NoSuchFieldException {
        Field field = classType.getDeclaredField(declarable);
        field.setAccessible(true);
        return field;
    }

    /**
     * @brief Method for reflection of private methods.
     * @param classType class type variable
     * @param declarable name of the declared variable
     * @return object of the reflection field
     * @throws NoSuchFieldException: Handles unhandled NoSuchFieldException
     */
    public Method getReflectPrivateMethod(Class classType, String declarable, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Method method = classType.getDeclaredMethod(declarable, parameterTypes);
        method.setAccessible(true);
        return method;
    }
}