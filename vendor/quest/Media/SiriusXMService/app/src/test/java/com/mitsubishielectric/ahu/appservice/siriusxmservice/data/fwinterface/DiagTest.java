/*
 * @file      DiagTest.java
 * @brief     SiriusXM testing class file for Diag.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth TS
 */
package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.HistoricDataTimer;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusxmSharedPreference;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.LogdogCyclic;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.AntennaStatusInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ModuleVersionInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SignalQualityInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SubscriptionInfo;

import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.siriusxm.emma.generated.Double;
import com.siriusxm.emma.generated.IAudioPlayerService;
import com.siriusxm.emma.generated.IDiagnosticsService;
import com.siriusxm.emma.generated.ISatSystemService;
import com.siriusxm.emma.generated.ISportsService;
import com.siriusxm.emma.generated.IUserDataService;
import com.siriusxm.emma.generated.Int;
import com.siriusxm.emma.generated.LibraryVersion;
import com.siriusxm.emma.generated.PlayableItemInfo;
import com.siriusxm.emma.generated.SatDiagnostics;

import com.siriusxm.emma.generated.ScalarBase;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.ServiceStatus;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.UInt;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.api.mockito.PowerMockito;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.powermock.api.mockito.PowerMockito.when;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import static org.powermock.api.mockito.PowerMockito.mock;
import static org.powermock.api.mockito.PowerMockito.whenNew;
import static org.powermock.api.support.membermodification.MemberMatcher.constructor;

import static org.powermock.api.support.membermodification.MemberMatcher.methodsDeclaredIn;

import static org.powermock.api.support.membermodification.MemberModifier.suppress;

import java.lang.reflect.Field;

/**
 * @brief SiriusXM testing class file for Diag.
 */
@RunWith(PowerMockRunner.class)
@PrepareForTest({Diag.class, LogdogCyclic.class, ServiceUtil.class,
                IAudioPlayerService.class, SiriusxmSharedPreference.class,SiriusxmServiceManager.class})
public class DiagTest {

    /**
     * Member variable for keeping the SatDiagnostics instance
     */
    @Mock
    private SatDiagnostics mSatDiagnostics;

    /**
     * Member variable for keeping the AntennaStatusInfo instance
     */
    @Mock
    private AntennaStatusInfo mAntennaStatusInfo;

    /**
     * Member variable for keeping the SignalQualityInfo instance
     */
    @Mock
    private SignalQualityInfo mSignalQualityInfo;

    /**
     * Member variable for keeping the ModuleVersionInfo instance
     */
    @Mock
    private ModuleVersionInfo mModuleVersionInfo;

    /**
     * Member variable for keeping the SubscriptionInfo instance
     */
    @Mock
    private SubscriptionInfo mSubscriptionInfo;

    /**
     * Member variable for keeping the ServiceManager instance
     */
    @Mock
    ServiceManager mServiceManager;

    @Mock
    SiriusxmSharedPreference siriusxmSharedPreference;

    @Mock
    SiriusxmServiceManager siriusxmServiceManager;

    /**
     * Member variable for keeping the Diag instance
     */
    @InjectMocks
    private Diag diag;

    /**
     * @brief The setup method which will be invoked before all test cases.
     */
    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        suppress(constructor(LogUtility.class));
        suppress(methodsDeclaredIn(LogUtility.class));
        diag = new Diag(mServiceManager);
        PowerMockito.mockStatic(ServiceUtil.class);
        PowerMockito.mockStatic(IAudioPlayerService.class);
        PowerMockito.mockStatic(SiriusxmSharedPreference.class);
        PowerMockito.mockStatic(SiriusxmServiceManager.class);
        when(SiriusxmSharedPreference.getInstance()).thenReturn(siriusxmSharedPreference);
        when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
    }

    /**
     * @brief Method to test tuneToNextChannel.
     */
    @Test
    public void testTuneToNextChannel() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = diag.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        PowerMockito.mockStatic(ServiceUtil.class);
        field.set(diag,mServiceManager);
        IAudioPlayerService audioPlayerService = Mockito.mock(IAudioPlayerService.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        Mockito.when(mServiceManager.getAudioPlayerService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getLastChannel(any())).thenReturn(mock(StatusCode.class));
        when(userDataService.getLastChannel(any()).isSuccessful()).thenReturn(true);
        when(audioPlayerService.getTuneRequest(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.getTuneRequest(any()).isSuccessful()).thenReturn(true);
        when(audioPlayerService.tune(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.tune(any()).isSuccessful()).thenReturn(true);
        diag.tuneToNextChannel(1);
        diag.tuneToNextChannel(2);
        diag.tuneToNextChannel(3);
        when(audioPlayerService.tune(any()).isSuccessful()).thenReturn(false);
        diag.tuneToNextChannel(1);
    }

    /**
     * @brief Method to test getAntennaStatusInfo.
     */
    @Test
    public void testGetAntennaStatusInfo() throws Exception {
        PowerMockito.whenNew(SatDiagnostics.class)
                .withNoArguments()
                .thenReturn(mSatDiagnostics);
        PowerMockito.whenNew(AntennaStatusInfo.class)
                .withNoArguments()
                .thenReturn(mAntennaStatusInfo);
        PowerMockito.mockStatic(ServiceUtil.class);
        when(mServiceManager.getDiagnosticsService(any())).thenReturn(mock(ServiceStatus.class));
        IDiagnosticsService iDiagnosticsService = mock(IDiagnosticsService.class);
        when(ServiceUtil.getDiagnosticsService(any())).thenReturn(iDiagnosticsService);
        when(iDiagnosticsService.getSatDiagnostics(any())).thenReturn(mock(StatusCode.class));
        when(iDiagnosticsService.getSatDiagnostics(any()).isSuccessful()).thenReturn(true);
        mAntennaStatusInfo = diag.getAntennaStatusInfo();
    }

    /**
     * @brief Method to test getSignalQualityParams.
     */
    @Test
    public void testGetSignalQualityParams() throws Exception {
        PowerMockito.whenNew(SatDiagnostics.class)
                .withNoArguments()
                .thenReturn(mSatDiagnostics);
        PowerMockito.whenNew(SignalQualityInfo.class)
                .withNoArguments()
                .thenReturn(mSignalQualityInfo);
        IDiagnosticsService diagnosticsService = mock(IDiagnosticsService.class);
        when(ServiceUtil.getDiagnosticsService(any())).thenReturn(diagnosticsService);
        when(diagnosticsService.getSatDiagnostics(any())).thenReturn(mock(StatusCode.class));
        when(diagnosticsService.getSatDiagnostics(any()).isSuccessful()).thenReturn(true);
        SignalQualityInfo result = diag.getSignalQualityParams();
    }

    /**
     * @brief Method to test getOverlaySignalQualityParams.
     */
    @Test
    public void testGetOverlaySignalQualityParams() throws Exception {
        PowerMockito.whenNew(SatDiagnostics.class)
                .withNoArguments()
                .thenReturn(mSatDiagnostics);
        PowerMockito.whenNew(SignalQualityInfo.class)
                .withNoArguments()
                .thenReturn(mSignalQualityInfo);
        IDiagnosticsService diagnosticsService = mock(IDiagnosticsService.class);
        when(ServiceUtil.getDiagnosticsService(any())).thenReturn(diagnosticsService);
        when(diagnosticsService.getSatDiagnostics(any())).thenReturn(mock(StatusCode.class));
        when(diagnosticsService.getSatDiagnostics(any()).isSuccessful()).thenReturn(true);

        SatDiagnostics satDiagnostics = mock(SatDiagnostics.class);
        when(new SatDiagnostics()).thenReturn(satDiagnostics);
        SatDiagnostics.Signal signal = mock(SatDiagnostics.Signal.class);
        when(satDiagnostics.getSignalDetails()).thenReturn(signal);
        SatDiagnostics.OverlayQuality overlayQuality = mock(SatDiagnostics.OverlayQuality.class);
        when(signal.getOverlayQuality()).thenReturn(overlayQuality);
        when(overlayQuality.getReceiverState()).thenReturn(new Int(0, false));
        SignalQualityInfo result = diag.getOverlaySignalQualityParams();
    }

    /**
     * @brief Method to test getModuleVersionInfo.
     */
    @Test
    public void testGetModuleVersionInfo() throws Exception {
        PowerMockito.whenNew(SatDiagnostics.class)
                .withNoArguments()
                .thenReturn(mSatDiagnostics);
        PowerMockito.whenNew(ModuleVersionInfo.class)
                .withNoArguments()
                .thenReturn(mModuleVersionInfo);

        IDiagnosticsService diagnosticsService = mock(IDiagnosticsService.class);
        when(ServiceUtil.getDiagnosticsService(any())).thenReturn(diagnosticsService);
        when(diagnosticsService.getSatDiagnostics(any())).thenReturn(mock(StatusCode.class));
        when(diagnosticsService.getSatDiagnostics(any()).isSuccessful()).thenReturn(true);
        ModuleVersionInfo result = diag.getModuleVersionInfo();
    }

    /**
     * @brief Method to test getSubscriptionInfo.
     */
    @Test
    public void testGetSubscriptionInfo() throws Exception {
        PowerMockito.whenNew(SatDiagnostics.class)
                .withNoArguments()
                .thenReturn(mSatDiagnostics);
        PowerMockito.whenNew(SubscriptionInfo.class)
                .withNoArguments()
                .thenReturn(mSubscriptionInfo);
        IDiagnosticsService diagnosticsService = mock(IDiagnosticsService.class);
        when(ServiceUtil.getDiagnosticsService(any())).thenReturn(diagnosticsService);
        when(diagnosticsService.getSatDiagnostics(any())).thenReturn(mock(StatusCode.class));
        when(diagnosticsService.getSatDiagnostics(any()).isSuccessful()).thenReturn(true);
        SubscriptionInfo result = diag.getSubscriptionInfo();
    }

    /**
     * @brief Method to test getSdarInformation.
     */
    @Test
    public void testGetSdarInformation() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = diag.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        PowerMockito.mockStatic(ServiceUtil.class);
        field.set(diag,mServiceManager);
        IAudioPlayerService audioPlayerService = Mockito.mock(IAudioPlayerService.class);
        IUserDataService userDataService = mock(IUserDataService.class);
        Mockito.when(mServiceManager.getAudioPlayerService(any())).thenReturn(Mockito.mock(ServiceStatus.class));
        Mockito.when(mServiceManager.getUserDataService(any())).thenReturn(mock(ServiceStatus.class));
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        when(userDataService.getLastChannel(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.getTuneRequest(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.getTuneRequest(any()).isSuccessful()).thenReturn(true);
        long result = diag.getSdarChannelNumber();
        Assert.assertEquals(0, result);
    }

    /**
     * @brief Method to test getPelletInfo.
     */
    @Test
    public void testGetPelletInfo() throws Exception {
        ISatSystemService satSystemService = mock(ISatSystemService.class);
        when(mServiceManager.getSatSystemService(any())).thenReturn(mock(ServiceStatus.class));
        when(ServiceUtil.getSatSystemService(any())).thenReturn(satSystemService);
        when(satSystemService.getPackageIndication(any())).thenReturn(mock(StatusCode.class));
        when(satSystemService.getPackageIndication(any()).isSuccessful()).thenReturn(true);
        diag.getPelletInfo();
        when(satSystemService.getPackageIndication(any()).isSuccessful()).thenReturn(false);
        diag.getPelletInfo();
    }

    /**
     * @brief Method to test getPackageIndicationValidate.
     */
    @Test
    public void testGetPackageIndicationValidate() throws Exception {
        PowerMockito.mockStatic(ServiceUtil.class);
        ISatSystemService iSatSystemService = mock(ISatSystemService.class);
        when(ServiceUtil.getSatSystemService(any())).thenReturn(iSatSystemService);
        when(mServiceManager.getSatSystemService(any())).thenReturn(mock(ServiceStatus.class));
        diag.getPackageIndicationValidate();
    }

    /**
     * @brief Method to test tuneToChannel.
     */
    @Test
    public void testtuneToChannel() throws Exception {
        IAudioPlayerService audioPlayerService = mock(IAudioPlayerService.class);
        when(ServiceUtil.getAudioPlayerService(any())).thenReturn(audioPlayerService);
        when(audioPlayerService.tune(any())).thenReturn(mock(StatusCode.class));
        when(audioPlayerService.tune(any()).isSuccessful()).thenReturn(true);
        IUserDataService iUserDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(iUserDataService);
        when(iUserDataService.getChannelByChannelNumber(any(), any())).thenReturn(mock(StatusCode.class));
        diag.tuneToChannel(1);
    }

    /**
     * @brief Method to test startSiriusXmHistoricalData.
     */
    @Test
    public void testStartSiriusXmHistoricalData() throws Exception {
        diag.startSiriusXmHistoricalData();
    }

    /**
     * @brief Method to test getSiriusXmHistoricalData.
     */
    @Test
    public void testGetSiriusXmHistoricalData() throws Exception {
        diag.getSiriusXmHistoricalData();
    }

    /**
     * @brief Method to test resetTimer.
     */
    @Test
    public void testResetTimer() throws Exception {
        diag.resetTimer();
    }

    /**
     * @brief Method to test stopHistoricalDataTimer.
     */
    @Test
    public void testStopHistoricalDataTimer() throws Exception {
        diag.stopHistoricalDataTimer();
    }

    /**
     * @brief Method to test getEngModeInformation.
     */
    @Test
    public void testGetEngModeInformation() throws Exception {
        ServiceManager mServiceManager = Mockito.mock(ServiceManager.class);
        Field field = diag.getClass().getDeclaredField("mServiceManager");
        field.setAccessible(true);
        PowerMockito.mockStatic(ServiceUtil.class);
        field.set(diag,mServiceManager);
        when(mServiceManager.getDiagnosticsService(any())).thenReturn(mock(ServiceStatus.class));
        IDiagnosticsService diagnosticsService = mock(IDiagnosticsService.class);
        when(ServiceUtil.getDiagnosticsService(any())).thenReturn(diagnosticsService);
        when(diagnosticsService.getSatDiagnostics(any())).thenReturn(mock(StatusCode.class));
        when(diagnosticsService.getSatDiagnostics(any()).isSuccessful()).thenReturn(true);
        diag.getEngModeInformation();
    }

    /**
     * @brief Method to test getSxedlVersion.
     */
    @Test
    public void testGetSxedlVersion() throws Exception {
        IUserDataService userDataService = mock(IUserDataService.class);
        when(ServiceUtil.getUserDataService(any())).thenReturn(userDataService);
        diag.getSxedlVersion();
    }

    /**
     * @brief Method to test getSubscriptionStatus.
     */
    @Test
    public void testGetSubscriptionStatus() throws Exception {
        diag.getSubscriptionStatus();
    }

    /**
     * @brief Method to test setPackageIndicationQuery.
     */
    @Test
    public void testSetPackageIndicationQuery() throws Exception {
        diag.setPackageIndicationQuery(1);
    }

    /**
     * @brief Method to test getEmmaVersion.
     */
    @Test
    public void testgetEmmaVersion() throws Exception {
        diag.getEmmaVersion();
    }

    /**
     * @brief Method to test getRadioId.
     */
    @Test
    public void testgetRadioId() throws Exception {
        diag.getRadioId();
    }

    /**
     * @brief Method to test selectRoutine.
     */@Test
    public void testSelectRoutine() throws Exception {
        diag.selectRoutine(2);
    }

    /**
     * @brief Method to test getSelectRoutineWithResult.
     */
    @Test
    public void testGetSelectRoutineWithResult() throws Exception {
        when(SiriusxmServiceManager.getInstance()).thenReturn(siriusxmServiceManager);
        diag.getSelectRoutineWithResult(2);
    }

    /**
     * @brief Method to test validatePackage.
     */
    @Test
    public void testValidatePackage() throws InterruptedException {
        diag.validatePackage();
    }

    /**
     * @brief Method to test getValidatePackageWithResult.
     */
    @Test
    public void testGetValidatePackageWithResult() throws Exception {
        diag.getValidatePackageWithResult();
    }
}