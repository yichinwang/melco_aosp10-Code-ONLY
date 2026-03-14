/*
 * @file      ServiceUtilTest.java
 * @brief     SiriusXM utils testing class file.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils;

import static org.mockito.ArgumentMatchers.any;
import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.support.membermodification.MemberMatcher.constructorsDeclaredIn;

import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IConversionService;
import com.siriusxm.emma.generated.IDiagnosticsService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.ServiceInfo;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.StdServiceInfoList;

import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.powermock.api.extension.listener.AnnotationEnabler;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PowerMockListener;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

/**
 * @brief Junit Test class for ServiceUtil.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ServiceUtil.class})
@PowerMockListener(AnnotationEnabler.class)
public class ServiceUtilTest {

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    /**
     * Member variable for keeping the ServiceUtil instance
     */
    @Mock
    ServiceUtil mServiceUtil;

    /**
     * Member variable for keeping the ISatSystemService instance
     */
    @Mock
    ISatSystemService mSatSystemService;

    /**
     * Member variable for keeping the IConversionService instance
     */
    @Mock
    IConversionService mConversionService;

    /**
     * @brief Method to test getServiceInfoDirectory.
     */
    @Test
    public void testListServices() throws Exception {
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        ServiceInfo serviceInfo = PowerMockito.mock(ServiceInfo.class);
        StdServiceInfoList stdServiceInfoList = PowerMockito.mock(StdServiceInfoList.class);
        stdServiceInfoList.add(serviceInfo);
        PowerMockito.whenNew(StdServiceInfoList.class).withNoArguments().thenReturn(stdServiceInfoList);
        PowerMockito.when(serviceManager.getServiceInfoDirectory(stdServiceInfoList)).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(true);
        PowerMockito.when(stdServiceInfoList.size()).thenReturn(0);
        int result = ServiceUtil.listServices(serviceManager);
        Assert.assertEquals(result, 0);
    }

    /**
     * @brief Method to test getAudioPlayerService.
     */
    @Test
    public void testGetAudioPlayerService() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        IAudioPlayerService iAudioPlayerService = PowerMockito.mock(IAudioPlayerService.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        PowerMockito.when(serviceManager.getAudioPlayerService(iAudioPlayerService)).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(true);
        PowerMockito.whenNew(IAudioPlayerService.class).withNoArguments().thenReturn(iAudioPlayerService);
        IAudioPlayerService result = ServiceUtil.getAudioPlayerService(serviceManager);
        Assert.assertEquals(iAudioPlayerService, result);
    }

    /**
     * @brief Method to test getAudioPlayerService.
     */
    @Test (expected = IllegalStateException.class)
    public void testGetAudioPlayerService_false() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        IAudioPlayerService iAudioPlayerService = PowerMockito.mock(IAudioPlayerService.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        PowerMockito.when(serviceManager.getAudioPlayerService(iAudioPlayerService)).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(false);
        PowerMockito.whenNew(IAudioPlayerService.class).withNoArguments().thenReturn(iAudioPlayerService);
            ServiceUtil.getAudioPlayerService(serviceManager);
    }

    /**
     * @brief Method to test getUserDataService.
     */
    @Test
    public void testGetUserDataService() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        IUserDataService iUserDataService = PowerMockito.mock(IUserDataService.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        PowerMockito.when(serviceManager.getUserDataService(iUserDataService)).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(true);
        PowerMockito.whenNew(IUserDataService.class).withNoArguments().thenReturn(iUserDataService);
        IUserDataService result = ServiceUtil.getUserDataService(serviceManager);
        Assert.assertEquals(iUserDataService, result);
    }

    /**
     * @brief Method to test getUserDataService.
     */
    @Test
    public void testGetUserDataService_false() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        IUserDataService iUserDataService = PowerMockito.mock(IUserDataService.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        PowerMockito.when(serviceManager.getUserDataService(iUserDataService)).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(false);
        PowerMockito.whenNew(IUserDataService.class).withNoArguments().thenReturn(iUserDataService);
        try {
            ServiceUtil.getUserDataService(serviceManager);
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getSportsService.
     */
    @Test
    public void testGetSportsService() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        ISportsService iSportsService = PowerMockito.mock(ISportsService.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        PowerMockito.when(serviceManager.getSportsService(iSportsService)).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(true);
        PowerMockito.whenNew(ISportsService.class).withNoArguments().thenReturn(iSportsService);
        ISportsService result = ServiceUtil.getSportsService(serviceManager);
        Assert.assertEquals(iSportsService, result);
    }

    /**
     * @brief Method to test getSportsService.
     */
    @Test
    public void testGetSportsService_false() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        ISportsService iSportsService = PowerMockito.mock(ISportsService.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        PowerMockito.when(serviceManager.getSportsService(iSportsService)).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(false);
        PowerMockito.whenNew(ISportsService.class).withNoArguments().thenReturn(iSportsService);
        ISportsService result = null;
        try {
            result = ServiceUtil.getSportsService(serviceManager);
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getSportsService.
     */
    @Test
    public void testgetSatSystemService_false() throws Exception {
        mSatSystemService = mock(ISatSystemService.class);
        PowerMockito.suppress(constructorsDeclaredIn(ISatSystemService.class));
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        when(serviceManager.getSatSystemService(any())).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(false);
        PowerMockito.when(serviceManager.getSatSystemService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        PowerMockito.when(serviceManager.getConversionService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        mServiceUtil.getConversionService(mServiceManager);
        ISatSystemService result = null;
        try {
            result = ServiceUtil.getSatSystemService(serviceManager);
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getConversionService.
     */
    @Test
    public void testGetConversionService() throws Exception {
        mConversionService = mock(IConversionService.class);
        PowerMockito.suppress(constructorsDeclaredIn(IConversionService.class));
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        when(serviceManager.getConversionService(any())).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(false);
        IConversionService result = null;
        try {
            result = ServiceUtil.getConversionService(serviceManager);
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

    /**
     * @brief Method to test getSportsService.
     */
    @Test
    public void testGetDiagnosticsService_false() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        ISportsService iSportsService = PowerMockito.mock(ISportsService.class);
        IDiagnosticsService iDiagnosticsService = PowerMockito.mock(IDiagnosticsService.class);
        ServiceStatus serviceStatus = PowerMockito.mock(ServiceStatus.class);
        PowerMockito.when(serviceManager.getDiagnosticsService(iDiagnosticsService)).thenReturn(serviceStatus);
        PowerMockito.when(serviceManager.getSportsService(any())).thenReturn(serviceStatus);
        PowerMockito.when(serviceStatus.isSuccessful()).thenReturn(true);
        PowerMockito.whenNew(ISportsService.class).withNoArguments().thenReturn(iSportsService);
        ISportsService result = ServiceUtil.getSportsService(serviceManager);
        Assert.assertEquals(iSportsService, result);
    }

    /**
     * @brief Method to test getSmcuService.
     */
    @Test
    public void testGetSmcuService() throws Exception {
        ServiceManager serviceManager = PowerMockito.mock(ServiceManager.class);
        Mockito.when(serviceManager.getSMCUService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        try {
            mServiceUtil.getSmcuService(serviceManager);
        } catch (IllegalStateException e) {
            e.printStackTrace();
        }
    }

}

