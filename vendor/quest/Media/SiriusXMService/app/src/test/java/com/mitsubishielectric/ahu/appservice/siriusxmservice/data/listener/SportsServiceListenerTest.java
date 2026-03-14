/*
 * @file      SportsServiceListenerTest.java
 * @brief     SiriusXM testing class file for SportsServiceListener.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.listener;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.IServiceListener;
import com.siriusxm.emma.generated.IServiceListenerWeakPtr;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.ServiceEvent;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceState;
import com.siriusxm.emma.generated.ServiceStatus;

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
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructorsDeclaredIn;

/**
 * @brief SiriusXM testing class file for SportsServiceListener.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({SportsServiceListener.class, LogUtility.class,ISportsService.class,
 IServiceListener.class, ServiceUtil.class,
ServiceStatus.class})
@PowerMockListener({AnnotationEnabler.class})
public class SportsServiceListenerTest {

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

    /**
     * Member variable for keeping the ISportsService instance
     */
    @Mock
    ISportsService iSportsService;

    /**
     * Member variable for keeping the IServiceListener instance
     */
    @Mock
    IServiceListener iServiceListener;

    /**
     * Member variable for keeping the instance of LogUtility.
     */
    @Mock
    LogUtility mLogUtility;

    /**
     * Member variable for keeping the SportsServiceListener instance
     */
    @InjectMocks
    SportsServiceListener mSportsServiceListener;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(LogUtility.class);
        PowerMockito.mockStatic(ISportsService.class);
        PowerMockito.suppress(constructorsDeclaredIn(IServiceListener.class));
        iSportsService = mock(ISportsService.class);
        mServiceManager = mock(ServiceManager.class);
        ServiceStatus serviceStatus = mock(ServiceStatus.class);
        TestUtils.setFieldValue("mServiceManager",mSportsServiceListener,mServiceManager);
        when(mServiceManager.getSportsService(any())).thenReturn(serviceStatus);
        when(LogUtility.getLogUtilityInstance(anyInt())).thenReturn(mLogUtility);
        PowerMockito.mockStatic(ServiceUtil.class);
    }

    /**
     * @brief Method to test SportsServiceListener.
     */
    @Test
    public void testSportsServiceListener() throws Exception {
        SportsServiceListener listener = new SportsServiceListener(mServiceManager);
    }

    /**
     * @brief Method to test onServiceStateUpdate.
     */
    @Test
    public void testOnServiceStateUpdate() throws Exception {
        mSportsServiceListener.onServiceStateUpdate(ServiceState.READY);
    }

    /**
     * @brief Method to test onUpdate.
     */
    @Test
    public void testOnUpdate() throws Exception {
        ServiceEvent serviceEvent = PowerMockito.mock(ServiceEvent.class);
        mSportsServiceListener.onUpdate(serviceEvent);
    }

    /**
     * @brief Method to test registerListener.
     */
    @Test
    public void testRegisterListener() throws Exception {
        ISportsService sportsService = mock(ISportsService.class);
        when(mServiceManager.getSportsService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        when(sportsService.addServiceListener(any())).thenReturn(mock(ServiceStatus.class));
        when(sportsService.addServiceListener(any()).isSuccessful()).thenReturn(false);
        mSportsServiceListener.registerListener();
        when(sportsService.addServiceListener(any()).isSuccessful()).thenReturn(true);
        mSportsServiceListener.registerListener();
    }

    /**
     * @brief Method to test removeListener.
     */
    @Test
    public void testRemoveListener() throws Exception {
        ISportsService sportsService = mock(ISportsService.class);
        when(mServiceManager.getSportsService(any())).thenReturn(mock(ServiceStatus.class));
        PowerMockito.mockStatic(ServiceUtil.class);
        when(ServiceUtil.getSportsService(any())).thenReturn(sportsService);
        when(sportsService.removeServiceListener(any())).thenReturn(mock(ServiceStatus.class));
        when(sportsService.removeServiceListener(any()).isSuccessful()).thenReturn(false);
        mSportsServiceListener.removeListener();
        when(sportsService.removeServiceListener(any()).isSuccessful()).thenReturn(true);
        mSportsServiceListener.removeListener();
    }
}