/*
 * @file      UserDataServiceListenerTest.java
 * @brief     SiriusXM testing class file for UserDataServiceListener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;
import static org.powermock.api.support.membermodification.MemberMatcher.constructorsDeclaredIn;
import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.IService;
import com.siriusxm.emma.generated.IServiceListener;

import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.UserMessageChangeServiceEvent;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.powermock.reflect.Whitebox;

/**
 * @brief Junit Test class for UserDataServiceListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({UserDataServiceListener.class, LogdogCyclic.class,LogUtility.class})
@PowerMockListener({AnnotationEnabler.class})
public class UserDataServiceListenerTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    /**
     * Member variable for keeping the IServiceListenerWeakPtr instance
     */
    @Mock
    IServiceListenerWeakPtr mWeakPtr;

    @Mock
    private LogUtility mLogUtility;


    /**
     * Member variable for keeping the IServiceListener instance
     */
    @Mock
    IServiceListener iServiceListener;

    /**
     * Member variable for keeping the IUserDataService instance
     */
    @Mock
    IUserDataService iUserDataService;

    /**
     * Member variable for keeping the UserDataServiceListener instance
     */
    UserDataServiceListener mUserDataServiceListener;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        PowerMockito.mockStatic(LogUtility.class);
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(IServiceListener.class);
        PowerMockito.mockStatic(UserMessageChangeServiceEvent.class);
        PowerMockito.mockStatic(IUserDataService.class);
        PowerMockito.suppress(constructorsDeclaredIn(IServiceListener.class));
        PowerMockito.suppress(constructorsDeclaredIn(UserMessageChangeServiceEvent.class));
        PowerMockito.suppress(methodsDeclaredIn(UserMessageChangeServiceEvent.class));
        PowerMockito.suppress(constructorsDeclaredIn(IUserDataService.class));
        PowerMockito.suppress(methodsDeclaredIn(IUserDataService.class));

        iUserDataService = mock(IUserDataService.class);
        iServiceListener = mock(IServiceListener.class);
        mUserDataServiceListener = mock(UserDataServiceListener.class);
        mUserDataServiceListener = new UserDataServiceListener(mServiceManager);

    }

    /**
     * @brief Method to test UserDataServiceListener.
     */
    @Test
    public void testUserDataServiceListener() throws Exception {
        ServiceManager manager = PowerMockito.mock(ServiceManager.class);
        Whitebox.invokeMethod(mUserDataServiceListener,"UserDataServiceListener",mServiceManager);
    }

    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdate() throws Exception {
        ServiceState serviceState = mock(ServiceState.class);
        Whitebox.invokeMethod(mUserDataServiceListener,"onServiceStateUpdate",serviceState);
        mUserDataServiceListener.onServiceStateUpdate(serviceState);
    }

    /**
     * @brief Method to test onUpdate.
     */
    @Test
    public void testOnUpdate() throws Exception {
        ServiceEvent serviceEvent = PowerMockito.mock(ServiceEvent.class);
        mUserDataServiceListener.onUpdate(serviceEvent);
    }

    /**
     * @brief Method to test registerListener.
     */
    @Test
    public void testRegisterListener() throws Exception {
        Whitebox.invokeMethod(mUserDataServiceListener,"registerListener");
        mUserDataServiceListener.registerListener();
    }

    /**
     * @brief Method to test removeListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        mUserDataServiceListener.removeListener();
    }
}

