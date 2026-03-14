/*
 * @file      ServiceDiagInterfaceTest.java
 * @brief     SiriusXM testing class file for ServiceDiagInterface.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.stub;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.diagnostics.SiriusxmFactoryResetManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.TestUtils;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticCallback;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ISiriusxmDiagnosticInterface;

import org.junit.Assert;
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

import static org.mockito.Mockito.*;
import static org.powermock.api.mockito.PowerMockito.when;

/**
 * @brief SiriusXM testing class file for ServiceDiagInterface.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({ISiriusxmDiagnosticInterface.Stub.class,SiriusxmServiceManager.class,SiriusxmFactoryResetManager.class})
@PowerMockListener(AnnotationEnabler.class)
public class ServiceDiagInterfaceTest {

    /**
     * Member variable for keeping the SiriusxmServiceManager instance
     */
    @Mock
    SiriusxmServiceManager mSiriusxmServiceManager;

    /**
     * Member variable for keeping the ISiriusxmDiagnosticCallback instance
     */
    @Mock
    ISiriusxmDiagnosticCallback iSiriusxmDiagnosticCallback;

    /**
     * Member variable for keeping the ServiceDiagInterface instance
     */
    ServiceDiagInterface serviceDiagInterface;

    /**
     * Member variable for keeping the ISiriusxmDiagnosticInterface instance
     */
    @Mock
    ISiriusxmDiagnosticInterface iSiriusxmDiagnosticInterface;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() throws Exception {
        MockitoAnnotations.initMocks(this);
        PowerMockito.mockStatic(SiriusxmFactoryResetManager.class);
        SiriusxmFactoryResetManager siriusxmFactoryResetManager = mock
                (SiriusxmFactoryResetManager.class);
        when(SiriusxmFactoryResetManager.getInstance()).thenReturn(siriusxmFactoryResetManager);
        serviceDiagInterface = new ServiceDiagInterface();
        TestUtils.setFieldValue("mSiriusxmServiceManager",
                serviceDiagInterface, mSiriusxmServiceManager);
    }

    /**
     * @brief Method to test registerSiriusxmDiagCallback.
     */
    @Test
    public void testRegisterSiriusxmDiagCallback() throws Exception {
        serviceDiagInterface.registerDiagnosticsCallback(iSiriusxmDiagnosticCallback);
    }

    /**
     * @brief Method to test unRegisterSiriusxmDiagCallback.
     */
    @Test
    public void testUnRegisterSiriusxmDiagCallback() throws Exception {
        serviceDiagInterface.unRegisterDiagnosticsCallback(null);
    }

    /**
     * @brief Method to test requestTuneChannel.
     */
    @Test
    public void testRequestTuneChannel() throws Exception {
        when(mSiriusxmServiceManager.tuneToNextChannel(1)).thenReturn(0);
        int result = serviceDiagInterface.tuneToNextChannel(1);
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getSdarInformation.
     */
    @Test
    public void testGetSdarInformation() throws Exception {
        when(mSiriusxmServiceManager.getSdarChannelNumber()).thenReturn(0L);
        long result = serviceDiagInterface.getSdarChannelNumber();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test asInterface.
     */
    @Test
    public void testAsInterface() throws Exception {
        ISiriusxmDiagnosticInterface result = ServiceDiagInterface.asInterface(null);
        Assert.assertEquals(null, result);
    }

    /**
     * @brief Method to test asBinder.
     */
    @Test
    public void testAsBinder() throws Exception {
        IBinder result = serviceDiagInterface.asBinder();
    }

    /**
     * @brief Method to test onTransact.
     */
    @Test
    public void testOnTransact() throws Exception {
        boolean result = serviceDiagInterface.onTransact(0, null, null, 0);
    }

    /**
     * @brief Method to test registerDiagCallback.
     */
    @Test
    public void testRegisterDiagCallback() throws Exception {
        serviceDiagInterface.registerDiagCallback(null);
    }

    /**
     * @brief Method to test unRegisterDiagCallback.
     */
    @Test
    public void testUnRegisterDiagCallback() throws Exception {
        serviceDiagInterface.unRegisterDiagCallback(null);
    }

    /**
     * @brief Method to test selectRoutine.
     */
    @Test
    public void testSelectRountine() throws Exception {
        serviceDiagInterface.selectRoutine(2);
    }

    /**
     * @brief Method to test validatePackage.
     */
    @Test
    public void testValidatePackage() throws Exception {
        serviceDiagInterface.validatePackage();
    }

    /**
     * @brief Method to test getAntennaStatusInfo.
     */
    @Test
    public void testGetAntennaStatusInfo() throws Exception {
        serviceDiagInterface.getAntennaStatusInfo();
    }

    /**
     * @brief Method to test getSignalQualityParams.
     */
    @Test
    public void testGetSignalQualityParams() throws Exception {
        serviceDiagInterface.getSignalQualityParams();
    }

    /**
     * @brief Method to test getModuleVersionInfo.
     */
    @Test
    public void testGetModuleVersionInfo() throws Exception {
        serviceDiagInterface.getModuleVersionInfo();
    }

    /**
     * @brief Method to test startEngMode.
     */
    @Test
    public void testStartEngMode() throws Exception {
        serviceDiagInterface.startEngMode();
    }

    /**
     * @brief Method to test baselineReset.
     */
    @Test
    public void testbBaselineReset() throws Exception {
        serviceDiagInterface.baselineReset();
    }

    /**
     * @brief Method to test resetIvsm.
     */
    @Test
    public void testBresetIvsm() throws Exception {
        serviceDiagInterface.resetIvsm();
    }

    /**
     * @brief Method to test getPelletInfo.
     */
    @Test
    public void testGetPelletInfo() throws Exception {
        serviceDiagInterface.getPelletInfo();
    }

    /**
     * @brief Method to test setUartConnectionEnabled.
     */
    @Test
    public void testSetUartConnectionEnabled() throws Exception {
        serviceDiagInterface.setUartConnectionEnabled(anyBoolean());
    }

    /**
     * @brief Method to test getUartConnectionEnabled.
     */
    @Test
    public void testGetUartConnectionEnabled() throws Exception {
        serviceDiagInterface.getUartConnectionEnabled();
    }

    /**
     * @brief Method to test stopEngMode.
     */
    @Test
    public void testStopEngMode() throws Exception {
        serviceDiagInterface.stopEngMode();
    }

    /**
     * @brief Method to test emma version.
     */
    @Test
    public void testGetEmmaVersion() throws Exception {
        serviceDiagInterface.getEmmaVersion();
    }

    /**
     * @brief Method to test getSubscriptionInfo.
     */
    @Test
    public void testGetSubscriptionInfo() throws Exception {
        serviceDiagInterface.getSubscriptionInfo();
    }

    /**
     * @brief Method to test getOverlaySignalQualityParams.
     */
    @Test
    public void testGetOverlaySignalQualityParams() throws Exception {
        serviceDiagInterface.getOverlaySignalQualityParams();
    }

    /**
     * @brief Method to test getSelectRoutineWithResult.
     */
    @Test
    public void testGetSelectRoutineWithResult() throws Exception {
        serviceDiagInterface.getSelectRoutineWithResult(2);
    }

    /**
     * @brief Method to test getValidatePackageWithResult.
     */
    @Test
    public void testGetValidatePackageWithResult() throws Exception {
        serviceDiagInterface.getValidatePackageWithResult();
    }

    /**
     * @brief Method to test setPackageIndicationQuery.
     */
    @Test
    public void testSetPackageIndicationQuery() {
        serviceDiagInterface.setPackageIndicationQuery(1);
    }

    /**
     * @brief Method to test getPackageIndicationValidate.
     */
    @Test
    public void testGetPackageIndicationValidate() throws Exception {
        serviceDiagInterface.getPackageIndicationValidate();
    }

    /**
     * @brief Method to test getRadioId.
     */
    @Test
    public void testGetRadioId() {
        serviceDiagInterface.getRadioId();
    }

    /**
     * @brief Method to test getSiriusXmHistoricalData.
     */
    @Test
    public void testGetSiriusXmHistoricalData() throws Exception {
        when(mSiriusxmServiceManager.getSiriusXmHistoricalData()).thenReturn(0);
        int result = serviceDiagInterface.getSiriusXmHistoricalData();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getSiriusXmHistoricalData.
     */
    @Test
    public void testTuneToChannel() throws Exception {
        when(mSiriusxmServiceManager.tuneToChannel(1)).thenReturn(0);
        int result = serviceDiagInterface.tuneToChannel(1);
        Assert.assertEquals(0, result);
    }


}

