/*
 * @file      FwInitializationTest.java
 * @brief     SiriusXM testing class file for FwInitialization.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import android.content.Context;
import android.content.res.Resources;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.AudioPlayerServiceListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.SportsServiceListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener.UserDataServiceListener;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.profile.ProfileManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceManagerWatcher;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmCommonInfo;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmNotifications;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.siriusxm.emma.EmmaInitialization;
import com.siriusxm.emma.generated.EventInfoType;
import com.siriusxm.emma.generated.FaultEventInfo;
import com.siriusxm.emma.generated.IServiceManagerListener;
import com.siriusxm.emma.generated.IVehicleInfo;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

import java.io.File;
import java.util.concurrent.Future;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * @brief SiriusXM testing class file for FwInitialization.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SiriusxmServiceManager.class, FwInitialization.class,
        ServiceManager.class, AudioPlayerServiceListener.class, UserDataServiceListener.class,
        SportsServiceListener.class, SiriusxmNotifications.class, SiriusxmServiceManager.class,
        ServiceState.class})
@PowerMockListener(AnnotationEnabler.class)
public class FwInitializationTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    /**
     * Member variable for keeping the IServiceManagerListener instance
     */
    @Mock
    IServiceManagerListener mServiceManagerListener;

    /**
     * Member variable for keeping the AudioPlayerServiceListener instance
     */
    @Mock
    AudioPlayerServiceListener mAudioPlayerListener;

    /**
     * Member variable for keeping the UserDataServiceListener instance
     */
    @Mock
    UserDataServiceListener mUserDataListener;

    /**
     * Member variable for keeping the ServiceManagerWatcher instance
     */
    @Mock
    ServiceManagerWatcher mServiceManagerWatcher;

    /**
     * Member variable for keeping the Context instance
     */
    @Mock
    Context mContext;

    /**
     * Member variable for keeping the SportsServiceListener instance
     */
    @Mock
    SportsServiceListener mSportsServiceListener;

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the EmmaInitialization instance
     */
    EmmaInitialization emmaInitialization;

    /**
     * Member variable for keeping the SiriusxmNotifications instance
     */
    @Mock
    SiriusxmNotifications mSiriusxmNotifications;

    /**
     * Member variable for keeping the FwInitialization instance
     */
    @InjectMocks
    FwInitialization fwInitialization;

    /**
     * Variable to store the value of FaultEventInfo
     */
    @Mock
    FaultEventInfo mFaultEventInfo;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(ServiceState.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        PowerMockito.mockStatic(FwInitialization.class);
        PowerMockito.whenNew(SiriusxmServiceManager.class).withNoArguments()
                .thenReturn(mSiriusxmServiceManager);
        when(SiriusxmServiceManager.getInstance()).thenReturn(mSiriusxmServiceManager);
        when(mSiriusxmServiceManager.getSiriusxmNotifications()).thenReturn(mSiriusxmNotifications);
        when(mContext.getFilesDir()).thenReturn(new File(""));
        fwInitialization = new FwInitialization();
        TestUtils.setFieldValue("mAudioPlayerListener",
                fwInitialization,
                mAudioPlayerListener);
        TestUtils.setFieldValue("mUserDataListener",
                fwInitialization,
                mUserDataListener);
        TestUtils.setFieldValue("mSportsServiceListener",
                fwInitialization,
                mSportsServiceListener);
    }

    /**
     * Method to test setServiceManager
     */
    @Test
    public void test_setServiceManager() throws Exception {
        fwInitialization.setServiceManager(mServiceManager);
    }

    /**
     * Method to test loadEmma
     */
    @Test
    public void test_loadEmma() throws Exception {
        when(SiriusxmServiceManager.getInstance().getProfileManager()).thenReturn(mock(ProfileManager.class));
        when(mContext.getResources()).thenReturn(mock(Resources.class));
        Whitebox.invokeMethod(fwInitialization, "loadEmma", mContext);
    }

    /**
     * Method to test registerServiceListeners
     */
    @Test
    public void test_registerServiceListeners() throws Exception {
//        Whitebox.setInternalState(fwInitialization,"mAudioPlayerListener", (Object[]) null);
        Whitebox.invokeMethod(fwInitialization, "registerServiceListeners");
    }

    /**
     * Method to test parseIntOrDefault
     */
    @Test
    public void test_parseIntOrDefault() throws Exception {
        Whitebox.invokeMethod(fwInitialization, "parseIntOrDefault", "str",1);
    }

    /**
     * Method to test getServiceManagerListener
     */
    @Test
    public void test_getServiceManagerListener() throws Exception {
        Whitebox.invokeMethod(fwInitialization, "getServiceManagerListener");
    }

    /**
     * Method to test svcRestartTimer
     */
    @Test
    public void test_svcRestartTimer() throws Exception {
        Whitebox.invokeMethod(fwInitialization, "svcRestartTimer");
    }

    /**
     * @brief Method to test onListenersReady.
     */
    @Test
    public void testOnListenersReady() throws Exception {
        fwInitialization.onListenersReady();
    }

    /**
     * Method to test initialize
     */
    @Test
    public void test_initialize() throws Exception {
        fwInitialization.initialize(mContext);
    }

    /**
     * Method to test valueToConfigs
     */
    @Test
    public void test_valueToConfigs() throws Exception {
        fwInitialization.valueToConfigs("input");
    }

    /**
     * Method to test getContext
     */
    @Test
    public void test_getContext() throws Exception {
        fwInitialization.getContext();
    }

    /**
     * Method to test handleFaultEventPlayer
     */
    @Test
    public void test_handleFaultEventPlayer() throws Exception {
        Whitebox.invokeMethod(fwInitialization, "handleFaultEventPlayer", mFaultEventInfo,"messageService");
    }

    /**
     * Method to test notifyChannelNotAvailable
     */
    @Test
    public void test_notifyChannelNotAvailable() throws Exception {
        Whitebox.invokeMethod(fwInitialization, "notifyChannelNotAvailable", mFaultEventInfo);
    }

    /**
     * Method to test shutDownEmma
     */
    @Test
    public void test_shutDownEmma() throws Exception {
        Future<Boolean> future = mock(Future.class);
        when(future.get()).thenReturn(false);
        fwInitialization.shutDownEmma();
    }

    /**
     * Method to test isVehicleLockout
     */
    @Test
    public void test_isVehicleLockout() throws Exception {
        fwInitialization.isVehicleLockout(true);
        when( PalProvider.INSTANCE.getVehicleInfo()).thenReturn(mock(DemoVehicleInfoImpl.class));
        fwInitialization.isVehicleLockout(false);
    }

    /**
     * Method to test processNextMessage
     */
    @Test
    public void test_processNextMessage() throws Exception {
        fwInitialization.processNextMessage();
    }

    /**
     * Method to test onServiceStateUpdate
     */
    @Test
    public void test_onServiceStateUpdate() throws Exception {
        ServiceState state = mock(ServiceState.class);
        fwInitialization.onServiceStateUpdate(1,state);
    }

    /**
     * Method to test checkPaIsReady
     */
    @Test
    public void test_checkPaIsReady() throws Exception {
        fwInitialization.checkPaIsReady();
    }

    /**
     * @brief Method to test onListenersStopped.
     */
    @Test
    public void testOnListenersStopped() throws Exception {
        TestUtils.setFieldValue("sServiceManager", fwInitialization, mServiceManager);
        fwInitialization.onListenersStopped();
    }

    /**
     * Method to test handleAllFaultEvents
     */
    @Test
    public void test_handleAllFaultEvents() throws Exception {
        FaultEventInfo faultEvent = mock(FaultEventInfo.class);
        when(faultEvent.type()).thenReturn(mock(EventInfoType.class));
        when(faultEvent.type().get()).thenReturn(FaultEventInfo.EventInfo.TuneFailed);
        Whitebox.invokeMethod(fwInitialization, "handleAllFaultEvents",faultEvent,"messageService");
    }

    /**
     * Method to test handleFaultEventCore
     */
    @Test
    public void test_handleFaultEventCore() throws Exception {
        FaultEventInfo faultEvent = mock(FaultEventInfo.class);
        Whitebox.invokeMethod(fwInitialization, "handleFaultEventCore", faultEvent,"messageService");
    }

}