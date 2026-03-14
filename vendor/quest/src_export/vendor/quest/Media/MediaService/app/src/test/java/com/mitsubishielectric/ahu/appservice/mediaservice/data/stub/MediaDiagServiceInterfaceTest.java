/**
 * @file        MediaDiagServiceInterfaceTest.java
 * @brief       This file contains the Junit test cases for MediaDiagServiceInterface class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Gokul
 */
package com.mitsubishielectric.ahu.appservice.mediaservice.data.stub;

import android.content.Context;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.mediaservice.data.MediaServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.aux.AuxManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.diag.DiagServiceManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.driverdistraction.DriverDistractionManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.factory.SourceFactory;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount.PersonalAccountListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.ExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaInfotainmentStateManager;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.MediaUtils;
import com.mitsubishielectric.ahu.appservice.mediaservice.data.utils.VehiclePowerServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.IVehiclePowerServiceListener;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.IMediaListener;
import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Class contains the JUnit test cases for MediaDiagServiceInterface class.
 * All the test cases for methods in the MediaDiagServiceInterfaceTest is included in this class.
 */
@RunWith(PowerMockRunner.class)
@PowerMockRunnerDelegate(RobolectricTestRunner.class)
@PowerMockIgnore({"org.mockito.*", "org.robolectric.*", "android.*"})
@PrepareForTest({LogUtility.class, AuxManager.class, MediaServiceManager.class, MediaDiagServiceInterface.class,
        MediaUtils.class, ICpuComServiceListener.Stub.class, SourceFactory.class, DiagServiceManager.class,
        DriverDistractionManager.class, MediaInfotainmentStateManager.class,
        IVehiclePowerServiceListener.class, IVehiclePowerServiceListener.Stub.class,
        IExternalInputKeyServiceListener.Stub.class})
@Config(manifest = Config.NONE)
public class MediaDiagServiceInterfaceTest {

    /**
     * Mock instance of Context
     */
    @Mock
    private Context mContext;
    /**
     * Mock instance of IMediaListener
     */
    @Mock
    private IMediaListener mMediaListener;

    @Rule
    public PowerMockRule mPowerMockRule = new PowerMockRule();
    /**
     * Mock instance of MediaServiceManager
     */
    @InjectMocks
    private MediaDiagServiceInterface mMediaDiagServiceInterface;
    /**
     * Mock instance of DiagServiceManager
     */
    @Mock
    DiagServiceManager mDiagManager;

    /**
     * @brief Method to initialise all object
     */
    @Before
    public void setup() throws Exception {
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(DriverDistractionManager.class);
        PowerMockito.mockStatic(MediaInfotainmentStateManager.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.class);
        PowerMockito.mockStatic(IVehiclePowerServiceListener.Stub.class);
        PowerMockito.mockStatic(IPersonalAccountListener.Stub.class);
        PowerMockito.mockStatic(PersonalAccountListener.class);
        PowerMockito.mockStatic(VehiclePowerServiceListener.class);
        PowerMockito.mockStatic(ExternalInputKeyServiceListener.class);
        PowerMockito.mockStatic(IExternalInputKeyServiceListener.Stub.class);
        suppress(constructor(IVehiclePowerServiceListener.Stub.class));
        suppress(constructor(VehiclePowerServiceListener.class));
        suppress(constructor(ExternalInputKeyServiceListener.class));
        suppress(constructor(IPersonalAccountListener.Stub.class));
        suppress(methodsDeclaredIn(IVehiclePowerServiceListener.Stub.class));
        suppress(methodsDeclaredIn(IPersonalAccountListener.Stub.class));
        MockitoAnnotations.initMocks(this);
        Field mediaServiceManagerField = mMediaDiagServiceInterface.getClass().getDeclaredField("mDiagManager");
        mediaServiceManagerField.setAccessible(true);
        mediaServiceManagerField.set(mMediaDiagServiceInterface, mDiagManager);
    }

    /**
     * @brief Testcase for test_getDeviceElapsedTime method
     */
    @Test
    public void test_getDeviceElapsedTime() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceElapsedTime(2);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryInsertions_USB1 method
     */
    @Test
    public void test_getDeviceMemoryInsertions_USB1() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryInsertions(2);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryInsertions_USB2 method
     */
    @Test
    public void test_getDeviceMemoryInsertions_USB2() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryInsertions(3);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryInsertions_AUX method
     */
    @Test
    public void test_getDeviceMemoryInsertions_AUX() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryIndexing(5);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryInsertions_BTA method
     */
    @Test
    public void test_getDeviceMemoryInsertions_BTA() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryInsertions(4);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryIndexing_USB1 method
     */
    @Test
    public void test_getDeviceMemoryIndexing_USB1() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryIndexing(2);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryIndexing_USB2 method
     */
    @Test
    public void test_getDeviceMemoryIndexing_USB2() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryIndexing(3);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryIndexing_AUX method
     */
    @Test
    public void test_getDeviceMemoryIndexing_AUX() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryIndexing(5);
    }

    /**
     * @brief Testcase for test_getDeviceMemoryIndexing_BTA method
     */
    @Test
    public void test_getDeviceMemoryIndexing_BTA() throws RemoteException {
        mMediaDiagServiceInterface.getDeviceMemoryIndexing(4);
    }

    /**
     * @brief Testcase for getUsbDeviceType method
     */
    @Test
    public void getUsbDeviceType() throws RemoteException {
        mMediaDiagServiceInterface.getUsbDeviceType(1);
    }

    /**
     * @brief Testcase for switchSource method
     */
    @Test
    public void switchSource() throws RemoteException {
        mMediaDiagServiceInterface.switchSource(1);
    }
}
