/*
 * @file      SiriusxmInfotainmentStateManagerTest.java
 * @brief     SiriusxmInfotainmentStateManager testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Richu Alexander
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import android.content.ComponentName;
import android.content.Context;
import android.content.ServiceConnection;
import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IAvailabilityChangeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneCallStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VCByte;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;
import static org.powermock.api.support.membermodification.MemberModifier.suppress;

/**
 * @brief Junit Test class for SiriusxmCommonInfo.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({
        VehicleConfigManager.class, LogUtility.class, SiriusxmFactoryResetManager.class, SiriusxmServiceManager.class,
        VCByte.class, ESystemState.class, PhoneCallStateListener.class, SystemStateListener.class,
        SiriusxmInfotainmentStateManager.ISiriusxmInfotainmentStateManagerListener.class})
@PowerMockListener(AnnotationEnabler.class)
public class SiriusxmInfotainmentStateManagerTest {

    /**
     * Member variable for keeping the SiriusxmInfotainmentStateManager instance
     */
    @Mock
    SiriusxmInfotainmentStateManager.ISiriusxmInfotainmentStateManagerListener mSiriusInfotainmentStateManagerListener;

    /**
     * Member variable for keeping the Context instance
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the IAvailabilityChangeListener instance
     */
    @Mock
    IAvailabilityChangeListener availabilityChangeListener;

    /**
     * Member variable for keeping the PhoneCallStateListener instance
     */
    @Mock
    PhoneCallStateListener mPhoneCallStateListener;

    /**
     * Member variable for keeping the LogUtility instance
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the SystemStateListener instance
     */
    @Mock
    SystemStateListener mSystemStateListener;

    /**
     * Member variable for keeping the IInfotainmentStateManagerService instance
     */
    @Mock
    IInfotainmentStateManagerService iInfotainmentStateManagerService;

    /**
     * Member variable for keeping the SiriusxmInfotainmentStateManager instance
     */
    SiriusxmInfotainmentStateManager siriusxmInfotainmentStateManager;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception{
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(PhoneCallStateListener.class);
        PowerMockito.mockStatic(SystemStateListener.class);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        siriusxmInfotainmentStateManager = new SiriusxmInfotainmentStateManager();
        mSiriusInfotainmentStateManagerListener = mock(SiriusxmInfotainmentStateManager
                .ISiriusxmInfotainmentStateManagerListener.class);
        PowerMockito.mockStatic(SiriusxmInfotainmentStateManager.ISiriusxmInfotainmentStateManagerListener.class);
        suppress(constructor(IPhoneCallStateListener.Stub.class));
        suppress(constructor(PhoneCallStateListener.class));
        suppress(constructor(ISystemStateListener.Stub.class));
        suppress(constructor(SystemStateListener.class));
    }

    /**
     * @brief Method to test GetInstance.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void testGetInstance() throws Exception {
        SiriusxmInfotainmentStateManager result = SiriusxmInfotainmentStateManager.getInstance();
        Assert.assertEquals(SiriusxmInfotainmentStateManager.getInstance(), result);
    }

    /**
     * @brief Method to test Init.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void testInit() throws Exception {
        siriusxmInfotainmentStateManager.init(mContext,mSiriusInfotainmentStateManagerListener);
    }

    /**
     * @brief Method to testSubscribeAvailability.
     * @throws Exception : Exception thrown.
     */
    @Test
    public void testSubscribeAvailability() throws Exception {
        iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        TestUtils.setFieldValue("mInfotainmentStateManagerService",siriusxmInfotainmentStateManager,iInfotainmentStateManagerService);
        siriusxmInfotainmentStateManager.subscribeAvailability(availabilityChangeListener);
    }

    /**
     * @brief Method to test onSystemStateChange.
     */
    @Test
    public void testOnSystemStateChange() {
        ESystemState eSystemState = ESystemState.FULL;
        SystemStateListener.ISystemStateListener mISystemStateListener = Whitebox.getInternalState(siriusxmInfotainmentStateManager,"mISystemStateListener");
        Whitebox.setInternalState(siriusxmInfotainmentStateManager,"mLogUtility",mLogUtility);
        mISystemStateListener.onSystemStateChange(eSystemState);
    }

    /**
     * @brief Method to test onServiceConnected.
     */
    @Test
    public void testonServiceConnected() {
        ComponentName componentName = mock(ComponentName.class);
        IBinder service = mock(IBinder.class);
        ServiceConnection mIsmConnection = Whitebox.getInternalState(siriusxmInfotainmentStateManager,"mIsmConnection");
        Whitebox.setInternalState(siriusxmInfotainmentStateManager,"mLogUtility",mLogUtility);
        iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        availabilityChangeListener = mock(IAvailabilityChangeListener.class);
        mPhoneCallStateListener = mock(PhoneCallStateListener.class);
        TestUtils.setFieldValue("mPhoneCallStateListener",siriusxmInfotainmentStateManager,mPhoneCallStateListener);
        TestUtils.setFieldValue("mInfotainmentStateManagerService",siriusxmInfotainmentStateManager,iInfotainmentStateManagerService);
        TestUtils.setFieldValue("mAvailabilityChangeListener",siriusxmInfotainmentStateManager,availabilityChangeListener);
        mIsmConnection.onServiceConnected(componentName, service);
    }

    /**
     * @brief Method to test onServiceDisconnected.
     */
    @Test
    public void testOnServiceDisconnected() {
        ComponentName componentName = mock(ComponentName.class);
        ServiceConnection mIsmConnection = Whitebox.getInternalState(siriusxmInfotainmentStateManager,"mIsmConnection");
        Whitebox.setInternalState(siriusxmInfotainmentStateManager,"mLogUtility",mLogUtility);
        iInfotainmentStateManagerService = mock(IInfotainmentStateManagerService.class);
        availabilityChangeListener = mock(IAvailabilityChangeListener.class);
        mPhoneCallStateListener = mock(PhoneCallStateListener.class);
        TestUtils.setFieldValue("mPhoneCallStateListener",siriusxmInfotainmentStateManager,mPhoneCallStateListener);
        TestUtils.setFieldValue("mInfotainmentStateManagerService",siriusxmInfotainmentStateManager,iInfotainmentStateManagerService);
        TestUtils.setFieldValue("mAvailabilityChangeListener",siriusxmInfotainmentStateManager,availabilityChangeListener);
        mIsmConnection.onServiceDisconnected(componentName);
    }
}