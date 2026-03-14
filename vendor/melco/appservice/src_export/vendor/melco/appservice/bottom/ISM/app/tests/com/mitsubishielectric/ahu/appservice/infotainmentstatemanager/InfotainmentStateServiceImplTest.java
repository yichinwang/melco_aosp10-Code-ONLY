/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static junit.framework.Assert.assertEquals;
import static junit.framework.Assert.assertFalse;
import static junit.framework.Assert.assertNull;
import static junit.framework.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;
import static org.powermock.api.mockito.PowerMockito.mockStatic;

import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Binder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription.IACallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription.IAudioModeSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription.IAvailabilityStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.IBlackScreenReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription.IECallErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription.IECallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription.IEmergencyAudioStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription.IFotaUpdateStateAccess;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus.IFullHmiDisplayStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.IGeolocationPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription.IHmiLastModeReadySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription.ISystemUiWindowsSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.IHvacPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription.IInfotainmentStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription.IsmAvailabilitySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.ILoggingFeasibilityProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.IMotaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription.IMotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription.IOtaLockStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption.IPhoneCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription.IPhoneDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription.IAbnormalDisplayTempPopupSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IACallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IAutoSwitchOnSettingReqStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IDeviceMirroringRunningStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IECallErrorStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IECallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IFotaUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IHmiEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IOtaLockStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IRearCameraDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISecondAppPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IShutDownTimerRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISwitchOffDoorStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISwitchOffTimeoutSettingProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemPowerOffPopupProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUsbMapStatusRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IVcpuUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription.IRadioOffDelaySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption.IRearCameraDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription.ISecondAppPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription.IShutDownTimerRequestStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.ISystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription.ISystemStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription.ISystemStateTransitionFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription.ISystemStateTransitionSecondAppPopupRequestSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription.ISystemStateTransitionTbmFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription.ISystemStateTransitionUsbMapUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.ITbmFotaPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription.ITbmFotaPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.ITbmFotaUpdateStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription.ITbmFotaUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription.IUsbMapUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription.IVcpuUpdateStateSubscription;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.api.support.membermodification.MemberMatcher;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.core.classloader.annotations.SuppressStaticInitializationFor;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
@PrepareForTest({Binder.class, IsmAvailabilitySubscription.class})
public class InfotainmentStateServiceImplTest {
    private InfotainmentStateServiceImpl mInfotainmentStateServiceImpl;

    @Mock private IDeviceMirroringRunningStateProcessor mIDeviceMirroringRunningStateProcessorMock;

    @Mock private Context mContextMock;

    @Mock private PackageManager mPackageManagerMock;

    @Mock private ISystemStateSubscription mISystemStateSubscriptionMock;

    @Mock private ISystemStateListener mISystemStateListenerMock;

    @Mock private IECallStatusSubscription mIECallStatusSubscriptionMock;

    @Mock private IECallStatusListener mIECallStatusListenerMock;

    @Mock private IACallStatusSubscription mIACallStatusSubscriptionMock;

    @Mock private IACallStatusListener mIACallStatusListenerMock;

    @Mock private IAudioModeSubscription mIAudioModeSubscriptionMock;

    @Mock private IAudioModeChangeListener mIAudioModeChangeListenerMock;

    @Mock private IAvailabilityStateSubscription mIAvailabilityStateSubscriptionMock;

    @Mock private IAvailabilityChangeListener mIAvailabilityChangeListenerMock;

    @Mock private IInfotainmentStateSubscription mIInfotainmentStateSubscriptionMock;

    @Mock private ISStateChangeListener mISStateChangeListenerMock;

    @Mock private IVcpuUpdateStateSubscription mIVcpuUpdateStateSubscriptionMock;

    @Mock private IVcpuUpdateStateListener mIVcpuUpdateStateListenerMock;

    @Mock private IOtaLockStateSubscription mIOtaLockStateSubscriptionMock;

    @Mock private IOtaLockStateListener mIOtaLockStateListenerMock;

    @Mock private IFotaUpdateStateAccess mIFotaUpdateSubscriptionMock;

    @Mock private IFotaUpdateStateListener mIFotaUpdateStateListenerMock;

    @Mock private IPhoneCallStateSubscription mIPhoneCallStateSubscriptionMock;

    @Mock private IPhoneCallStateListener mIPhoneCallStateListenerMock;

    @Mock private IPhoneDisplayStateSubscription mIPhoneDisplayStateSubscriptionMock;

    @Mock private IPhoneDisplayStateListener mIPhoneDisplayStateListenerMock;

    @Mock private IRearCameraDisplayStateSubscription mIRearCameraDisplayStateSubscriptionMock;

    @Mock private IRearCameraDisplayStateListener mIRearCameraDisplayStateListenerMock;

    @Mock private ISystemPowerOffStateSubscription mISystemPowerOffStateSubscriptionMock;

    @Mock private ISystemPowerOffStateListener mISystemPowerOffStateListenerMock;

    @Mock private IECallErrorStatusSubscription mIECallErrorStatusSubscriptionMock;

    @Mock private IECallErrorStatusListener mIECallErrorStatusListenerMock;

    @Mock private ISystemUiWindowsSubscription mISystemUiSubscriptionMock;

    @Mock private ISystemUiWindowsListener mISystemUiWindowsListenerMock;

    @Mock private IAbnormalDisplayTempPopupSubscription mAbnormalDisplayTempPopupSubscriptionMock;

    @Mock
    private IAbnormalDisplayTempPopupStatusListener mAbnormalDisplayTempPopupStatusListenerMock;

    @Mock private ITbmFotaPopupStatusSubscription mTbmFotaPopupStatusSubscriptionMock;

    @Mock private ITbmFotaPopupDisplayStatusListener mTbmFotaPopupDisplayStatusListenerMock;

    @Mock private IRadioOffDelaySubscription mRadioOffDelaySubscriptionMock;

    @Mock private IRadioOffDelayListener mRadioOffDelayListenerMock;

    @Mock private IsmAvailabilitySubscription mIsmAvailabilitySubscriptionMock;

    @Mock private IIsmServiceAvailabilityListener mIsmServiceAvailabilityListenerMock;

    @Mock private IVcpuUpdateStateProcessor mIVcpuUpdateStateProcessorMock;

    @Mock private IECallStatusProcessor mIECallStatusProcessorMock;

    @Mock private IECallErrorStatusProcessor mIECallErrorStatusProcessorMock;

    @Mock private IACallStatusProcessor mIACallStatusProcessorMock;

    @Mock private IFotaUpdateStateProcessor mIFotaUpdateStateProcessorMock;

    @Mock private ITbmFotaPopupStatusProcessor mTbmFotaPopupStatusProcessorMock;

    @Mock private IOtaLockStateProcessor mIOtaLockStateProcessorMock;

    @Mock private IPhoneCallStateProcessor mIPhoneCallStateProcessorMock;

    @Mock private ISystemPowerOffPopupProcessor mISystemPowerOffPopupProcessorMock;

    @Mock private IPhoneDisplayStateProcessor mIPhoneDisplayStateProcessorMock;

    @Mock private IRearCameraDisplayStateProcessor mIRearCameraDisplayStateProcessorMock;

    @Mock private IHmiEventReceiver mIHmiEventReceiverMock;

    @Mock private ISwitchOffTimeoutSettingProcessor mISwitchOffTimeoutSettingProcessorMock;

    @Mock private ISwitchOffDoorStateProcessor mISwitchOffDoorStateProcessorMock;

    @Mock private IAutoSwitchOnSettingReqStateProcessor mIAutoSwitchOnSettingReqStateProcessorMock;

    @Mock private IBlackScreenReceiver mIBlackScreenReceiverMock;

    @Mock private IGeolocationPopupStatusProcessor mGeolocationPopupStatusProcessorMock;

    @Mock private ILoggingFeasibilityProcessor mLoggingFeasibilityProcessorMock;

    @Mock private IFullHmiDisplayStatusSubscription mFullHmiDisplaySubscriptionMock;

    @Mock private IFullHmiDisplayStatusListener mFullHmiDisplayStatusListenerMock;

    @Mock private IHvacPopupStatusProcessor mHvacPopupStatusProcessorMock;

    @Mock private ISecondAppPopupStatusProcessor mISecondAppPopupStatusProcessorMock;

    @Mock private ISecondAppPopupStatusSubscription mISecondAppPopupStatusSubscriptionMock;

    @Mock private ISecondAppPopupStatusListener mISecondAppPopupStatusListenerMock;

    @Mock private ITbmFotaUpdateStatusSubscription mITbmFotaUpdateStatusSubscriptionMock;

    @Mock private ITbmFotaUpdateStatusProcessor mITbmFotaUpdateStatusProcessorMock;

    @Mock private ITbmFotaUpdateStatusListener mITbmFotaUpdateStatusListenerMock;

    @Mock
    private IShutDownTimerRequestStatusSubscription mIShutDownTimerRequestStatusSubscriptionMock;

    @Mock private IShutDownTimerRequestListener mIShutDownTimerRequestListenerMock;

    @Mock private IShutDownTimerRequestProcessor mIShutDownTimerRequestProcessorMock;

    @Mock private IMotaUpdateSubscription mIMotaUpdateStatusSubscriptionMock;

    @Mock private IMotaUpdateStatusListener mIMotaUpdateStatusListenerMock;

    @Mock private IMotaStatusProcessor mIMotaStatusProcessorMock;

    @Mock private IUsbMapUpdateStatusSubscription mIUsbMapUpdateStatusSubscriptionMock;

    @Mock private IUsbMapUpdateListener mIUsbMapUpdateListenerMock;

    @Mock private IUsbMapStatusRequestProcessor mIUsbMapStatusProcessorMock;

    @Mock
    private ISystemStateTransitionFotaUpdateListener mISystemStateTransitionFotaUpdateListenerMock;

    @Mock
    private ISystemStateTransitionFotaUpdateSubscription
            mISystemStateTransitionFotaUpdateSubscription;

    @Mock
    private ISystemStateTransitionTbmFotaUpdateListener
            mISystemStateTransitionTbmFotaUpdateListenerMock;

    @Mock
    private ISystemStateTransitionTbmFotaUpdateSubscription
            mISystemStateTransitionTbmFotaUpdateSubscription;

    @Mock
    private ISystemStateTransitionUsbMapUpdateListener
            mISystemStateTransitionUsbMapUpdateListenerMock;

    @Mock
    private ISystemStateTransitionUsbMapUpdateSubscription
            mISystemStateTransitionUsbMapUpdateSubscription;

    @Mock private IEmergencyAudioStatusListener mIEmergencyAudioStatusListenerMock;

    @Mock private IEmergencyAudioStatusSubscription mIEmergencyAudioStatusSubscriptionMock;

    @Mock
    private ISystemStateTransitionSecondAppPopupRequestListener
            mSystemStateTransitionSecondAppPopupRequestListenerMock;

    @Mock
    private ISystemStateTransitionSecondAppPopupRequestSubscription
            mSystemStateTransitionSecondAppPopupRequestSubscriptionMock;

    @Mock private IHmiLastModeReadyListener mHmiLastModeReadyListenerMock;
    @Mock private IHmiLastModeReadySubscription mHmiLastModeReadySubscriptionMock;

    @Before
    public void setUp() {
        mockStatic(MLog.class);
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(Binder.class));

        when(mPackageManagerMock.getNameForUid(anyInt())).thenReturn("Unit_test");
        when(mContextMock.getPackageManager()).thenReturn(mPackageManagerMock);
        mInfotainmentStateServiceImpl = new InfotainmentStateServiceImpl(mContextMock);
    }

    @Test
    public void lockApi() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setDeviceMirroringStateProcessor(
                mIDeviceMirroringRunningStateProcessorMock);
        mInfotainmentStateServiceImpl.setDeviceMirroringRunning(true);

        mInfotainmentStateServiceImpl.lockApiCalls(false);
        mInfotainmentStateServiceImpl.setDeviceMirroringRunning(false);

        verify(mIDeviceMirroringRunningStateProcessorMock, times(0))
                .onDeviceMirroringRunningStateChanged(true);
        verify(mIDeviceMirroringRunningStateProcessorMock, times(1))
                .onDeviceMirroringRunningStateChanged(false);
    }

    @Test
    public void ismAvailabilityOff() throws RemoteException {
        mInfotainmentStateServiceImpl.setIsmAvailabilitySubscription(
                mIsmAvailabilitySubscriptionMock);
        mInfotainmentStateServiceImpl.lockApiCalls(true);

        verify(mIsmAvailabilitySubscriptionMock).onIsmAvailabilityChanged(false);
    }

    @Test
    public void ismAvailabilityOn() throws RemoteException {
        mInfotainmentStateServiceImpl.setIsmAvailabilitySubscription(
                mIsmAvailabilitySubscriptionMock);
        mInfotainmentStateServiceImpl.lockApiCalls(false);

        verify(mIsmAvailabilitySubscriptionMock).onIsmAvailabilityChanged(true);
    }

    @Test
    public void ismAvailabilityChangedListenerNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);

        verifyNoInteractions(mIsmAvailabilitySubscriptionMock);
    }

    @Test
    public void setDeviceMirroringRunningWithIsmLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setDeviceMirroringStateProcessor(
                mIDeviceMirroringRunningStateProcessorMock);

        mInfotainmentStateServiceImpl.setDeviceMirroringRunning(true);

        verifyZeroInteractions(mIDeviceMirroringRunningStateProcessorMock);
    }

    @Test
    public void setDeviceMirroringRunningWhenProcessorIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.setDeviceMirroringRunning(true);

        verifyZeroInteractions(mIDeviceMirroringRunningStateProcessorMock);
    }

    @Test
    public void setDeviceMirroringRunningSuccessWithTrueValue() throws RemoteException {
        mInfotainmentStateServiceImpl.setDeviceMirroringStateProcessor(
                mIDeviceMirroringRunningStateProcessorMock);

        mInfotainmentStateServiceImpl.setDeviceMirroringRunning(true);

        verify(mIDeviceMirroringRunningStateProcessorMock)
                .onDeviceMirroringRunningStateChanged(true);
    }

    @Test
    public void setDeviceMirroringRunningSuccessWithFalseValue() throws RemoteException {
        mInfotainmentStateServiceImpl.setDeviceMirroringStateProcessor(
                mIDeviceMirroringRunningStateProcessorMock);

        mInfotainmentStateServiceImpl.setDeviceMirroringRunning(false);

        verify(mIDeviceMirroringRunningStateProcessorMock)
                .onDeviceMirroringRunningStateChanged(false);
    }

    @Test
    public void subscribeIsmServiceAvailabilityWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeIsmServiceAvailability(
                mIsmServiceAvailabilityListenerMock);

        verifyZeroInteractions(mIsmServiceAvailabilityListenerMock);
    }

    @Test
    public void subscribeIsmServiceAvailabilitySuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setIsmAvailabilitySubscription(
                mIsmAvailabilitySubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeIsmServiceAvailability(
                mIsmServiceAvailabilityListenerMock);

        verify(mIsmAvailabilitySubscriptionMock)
                .subscribeIsmServiceAvailability(mIsmServiceAvailabilityListenerMock);
    }

    @Test
    public void unsubscribeIsmServiceAvailabilityWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeIsmServiceAvailability(
                mIsmServiceAvailabilityListenerMock);

        verifyZeroInteractions(mIsmServiceAvailabilityListenerMock);
    }

    @Test
    public void unsubscribeIsmServiceAvailabilitySuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setIsmAvailabilitySubscription(
                mIsmAvailabilitySubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeIsmServiceAvailability(
                mIsmServiceAvailabilityListenerMock);

        verify(mIsmAvailabilitySubscriptionMock)
                .unsubscribeIsmServiceAvailability(mIsmServiceAvailabilityListenerMock);
    }

    @Test
    public void subscribeRadioOffDelayWhenApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setRadioOffDelaySubscription(mRadioOffDelaySubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeRadioOffDelay(mRadioOffDelayListenerMock);

        verifyZeroInteractions(mRadioOffDelayListenerMock);
    }

    @Test
    public void subscribeRadioOffDelayWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeRadioOffDelay(mRadioOffDelayListenerMock);

        verifyZeroInteractions(mRadioOffDelayListenerMock);
    }

    @Test
    public void subscribeRadioOffDelaySuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setRadioOffDelaySubscription(mRadioOffDelaySubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeRadioOffDelay(mRadioOffDelayListenerMock);

        verify(mRadioOffDelaySubscriptionMock).subscribeRadioOffDelay(mRadioOffDelayListenerMock);
    }

    @Test
    public void unsubscribeRadioOffDelayWhenApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setRadioOffDelaySubscription(mRadioOffDelaySubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeRadioOffDelay(mRadioOffDelayListenerMock);

        verifyZeroInteractions(mRadioOffDelayListenerMock);
    }

    @Test
    public void unsubscribeRadioOffDelayWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeRadioOffDelay(mRadioOffDelayListenerMock);

        verifyZeroInteractions(mRadioOffDelayListenerMock);
    }

    @Test
    public void unsubscribeRadioOffDelaySuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setRadioOffDelaySubscription(mRadioOffDelaySubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeRadioOffDelay(mRadioOffDelayListenerMock);

        verify(mRadioOffDelaySubscriptionMock).unsubscribeRadioOffDelay(mRadioOffDelayListenerMock);
    }

    @Test
    public void subscribeSystemStateWhenApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSystemStateSubscription(mISystemStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSystemState(mISystemStateListenerMock);
        verify(mISystemStateSubscriptionMock)
                .subscribeSystemStateWoNotification(mISystemStateListenerMock);
    }

    @Test
    public void subscribeSystemStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeSystemState(mISystemStateListenerMock);

        verifyZeroInteractions(mISystemStateSubscriptionMock);
    }

    @Test
    public void subscribeSystemStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemStateSubscription(mISystemStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSystemState(mISystemStateListenerMock);

        verify(mISystemStateSubscriptionMock).subscribeSystemState(mISystemStateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateWhenApiCallLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSystemStateSubscription(mISystemStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSystemState(mISystemStateListenerMock);

        verify(mISystemStateSubscriptionMock).unsubscribeSystemState(mISystemStateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeSystemState(mISystemStateListenerMock);

        verifyZeroInteractions(mISystemStateSubscriptionMock);
    }

    @Test
    public void unsubscribeSystemStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemStateSubscription(mISystemStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSystemState(mISystemStateListenerMock);

        verify(mISystemStateSubscriptionMock).unsubscribeSystemState(mISystemStateListenerMock);
    }

    @Test
    public void subscribeECallStatusWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setECallStatusSubscription(mIECallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeECallStatus(mIECallStatusListenerMock);

        verify(mIECallStatusSubscriptionMock)
                .subscribeECallStatusWoNotification(mIECallStatusListenerMock);
    }

    @Test
    public void subscribeECallStatusWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeECallStatus(mIECallStatusListenerMock);

        verifyZeroInteractions(mIECallStatusSubscriptionMock);
    }

    @Test
    public void subscribeECallStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallStatusSubscription(mIECallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeECallStatus(mIECallStatusListenerMock);

        verify(mIECallStatusSubscriptionMock).subscribeECallStatus(mIECallStatusListenerMock);
    }

    @Test
    public void unsubscribeECallStatusWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setECallStatusSubscription(mIECallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeECallStatus(mIECallStatusListenerMock);

        verify(mIECallStatusSubscriptionMock).unsubscribeECallStatus(mIECallStatusListenerMock);
    }

    @Test
    public void unsubscribeECallStatusWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeECallStatus(mIECallStatusListenerMock);

        verifyZeroInteractions(mIECallStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeECallStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallStatusSubscription(mIECallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeECallStatus(mIECallStatusListenerMock);

        verify(mIECallStatusSubscriptionMock).unsubscribeECallStatus(mIECallStatusListenerMock);
    }

    @Test
    public void subscribeACallStatusWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setACallStatusSubscription(mIACallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeACallStatus(mIACallStatusListenerMock);

        verify(mIACallStatusSubscriptionMock)
                .subscribeACallStatusWoNotification(mIACallStatusListenerMock);
    }

    @Test
    public void subscribeACallStatusWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeACallStatus(mIACallStatusListenerMock);

        verifyZeroInteractions(mIACallStatusSubscriptionMock);
    }

    @Test
    public void subscribeACallStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setACallStatusSubscription(mIACallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeACallStatus(mIACallStatusListenerMock);

        verify(mIACallStatusSubscriptionMock).subscribeACallStatus(mIACallStatusListenerMock);
    }

    @Test
    public void unsubscribeACallStatusWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setACallStatusSubscription(mIACallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeACallStatus(mIACallStatusListenerMock);

        verify(mIACallStatusSubscriptionMock).unsubscribeACallStatus(mIACallStatusListenerMock);
    }

    @Test
    public void unsubscribeACallStatusWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeACallStatus(mIACallStatusListenerMock);

        verifyZeroInteractions(mIACallStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeACallStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setACallStatusSubscription(mIACallStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeACallStatus(mIACallStatusListenerMock);

        verify(mIACallStatusSubscriptionMock).unsubscribeACallStatus(mIACallStatusListenerMock);
    }

    @Test
    public void subscribeAudioModeWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setAudioModeSubscription(mIAudioModeSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeAudioMode(mIAudioModeChangeListenerMock);

        verify(mIAudioModeSubscriptionMock)
                .subscribeAudioModeWoNotification(mIAudioModeChangeListenerMock);
    }

    @Test
    public void subscribeAudioModeWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeAudioMode(mIAudioModeChangeListenerMock);

        verifyZeroInteractions(mIAudioModeSubscriptionMock);
    }

    @Test
    public void subscribeAudioModeSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAudioModeSubscription(mIAudioModeSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeAudioMode(mIAudioModeChangeListenerMock);

        verify(mIAudioModeSubscriptionMock).subscribeAudioMode(mIAudioModeChangeListenerMock);
    }

    @Test
    public void unsubscribeAudioModeWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setAudioModeSubscription(mIAudioModeSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeAudioMode(mIAudioModeChangeListenerMock);

        verify(mIAudioModeSubscriptionMock).unsubscribeAudioMode(mIAudioModeChangeListenerMock);
    }

    @Test
    public void unsubscribeAudioModeWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeAudioMode(mIAudioModeChangeListenerMock);

        verifyZeroInteractions(mIAudioModeSubscriptionMock);
    }

    @Test
    public void unsubscribeAudioModeSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAudioModeSubscription(mIAudioModeSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeAudioMode(mIAudioModeChangeListenerMock);

        verify(mIAudioModeSubscriptionMock).unsubscribeAudioMode(mIAudioModeChangeListenerMock);
    }

    @Test
    public void subscribeAvailabilityWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setAvailabilityStateSubscription(
                mIAvailabilityStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeAvailability(mIAvailabilityChangeListenerMock);

        verify(mIAvailabilityStateSubscriptionMock)
                .subscribeAvailabilityWoNotification(mIAvailabilityChangeListenerMock);
    }

    @Test
    public void subscribeAvailabilityWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeAvailability(mIAvailabilityChangeListenerMock);

        verifyZeroInteractions(mIAvailabilityStateSubscriptionMock);
    }

    @Test
    public void subscribeAvailabilitySuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAvailabilityStateSubscription(
                mIAvailabilityStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeAvailability(mIAvailabilityChangeListenerMock);

        verify(mIAvailabilityStateSubscriptionMock)
                .subscribeAvailability(mIAvailabilityChangeListenerMock);
    }

    @Test
    public void unsubscribeAvailabilityWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setAvailabilityStateSubscription(
                mIAvailabilityStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeAvailability(mIAvailabilityChangeListenerMock);

        verify(mIAvailabilityStateSubscriptionMock)
                .unsubscribeAvailability(mIAvailabilityChangeListenerMock);
    }

    @Test
    public void unsubscribeAvailabilityWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeAvailability(mIAvailabilityChangeListenerMock);

        verifyZeroInteractions(mIAvailabilityStateSubscriptionMock);
    }

    @Test
    public void unsubscribeAvailabilitySuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAvailabilityStateSubscription(
                mIAvailabilityStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeAvailability(mIAvailabilityChangeListenerMock);

        verify(mIAvailabilityStateSubscriptionMock)
                .unsubscribeAvailability(mIAvailabilityChangeListenerMock);
    }

    @Test
    public void subscribeSMSStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setInfotainmentStateSubscription(
                mIInfotainmentStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSMState(mISStateChangeListenerMock);

        verify(mIInfotainmentStateSubscriptionMock)
                .subscribeISStateWoNotification(mISStateChangeListenerMock);
    }

    @Test
    public void subscribeSMSStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeSMState(mISStateChangeListenerMock);

        verifyZeroInteractions(mIInfotainmentStateSubscriptionMock);
    }

    @Test
    public void subscribeSMSStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setInfotainmentStateSubscription(
                mIInfotainmentStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSMState(mISStateChangeListenerMock);

        verify(mIInfotainmentStateSubscriptionMock).subscribeISState(mISStateChangeListenerMock);
    }

    @Test
    public void unsubscribeSMSStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setInfotainmentStateSubscription(
                mIInfotainmentStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSMState(mISStateChangeListenerMock);

        verify(mIInfotainmentStateSubscriptionMock).unsubscribeISState(mISStateChangeListenerMock);
    }

    @Test
    public void unsubscribeSMSStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeSMState(mISStateChangeListenerMock);

        verifyZeroInteractions(mIInfotainmentStateSubscriptionMock);
    }

    @Test
    public void unsubscribeSMSStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setInfotainmentStateSubscription(
                mIInfotainmentStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSMState(mISStateChangeListenerMock);

        verify(mIInfotainmentStateSubscriptionMock).unsubscribeISState(mISStateChangeListenerMock);
    }

    @Test
    public void subscribeVcpuUpdateStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setVcpuUpdateSubscription(mIVcpuUpdateStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);

        verify(mIVcpuUpdateStateSubscriptionMock)
                .subscribeVcpuUpdateStateWoNotification(mIVcpuUpdateStateListenerMock);
    }

    @Test
    public void subscribeVcpuUpdateStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);

        verifyZeroInteractions(mIVcpuUpdateStateSubscriptionMock);
    }

    @Test
    public void subscribeVcpuUpdateStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setVcpuUpdateSubscription(mIVcpuUpdateStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);

        verify(mIVcpuUpdateStateSubscriptionMock)
                .subscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);
    }

    @Test
    public void unsubscribeVcpuUpdateStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setVcpuUpdateSubscription(mIVcpuUpdateStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);

        verify(mIVcpuUpdateStateSubscriptionMock)
                .unsubscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);
    }

    @Test
    public void unsubscribeVcpuUpdateStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);

        verifyZeroInteractions(mIVcpuUpdateStateSubscriptionMock);
    }

    @Test
    public void unsubscribeVcpuUpdateStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setVcpuUpdateSubscription(mIVcpuUpdateStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);

        verify(mIVcpuUpdateStateSubscriptionMock)
                .unsubscribeVcpuUpdateState(mIVcpuUpdateStateListenerMock);
    }

    @Test
    public void subscribeOtaLockStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setOtaLockSubscription(mIOtaLockStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeOtaLockState(mIOtaLockStateListenerMock);

        verify(mIOtaLockStateSubscriptionMock)
                .subscribeOtaLockStateWoNotification(mIOtaLockStateListenerMock);
    }

    @Test
    public void subscribeOtaLockStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeOtaLockState(mIOtaLockStateListenerMock);

        verifyZeroInteractions(mIOtaLockStateSubscriptionMock);
    }

    @Test
    public void subscribeOtaLockStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setOtaLockSubscription(mIOtaLockStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeOtaLockState(mIOtaLockStateListenerMock);

        verify(mIOtaLockStateSubscriptionMock).subscribeOtaLockState(mIOtaLockStateListenerMock);
    }

    @Test
    public void unsubscribeOtaLockStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setOtaLockSubscription(mIOtaLockStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeOtaLockState(mIOtaLockStateListenerMock);

        verify(mIOtaLockStateSubscriptionMock).unsubscribeOtaLockState(mIOtaLockStateListenerMock);
    }

    @Test
    public void unsubscribeOtaLockStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeOtaLockState(mIOtaLockStateListenerMock);

        verifyZeroInteractions(mIOtaLockStateSubscriptionMock);
    }

    @Test
    public void unsubscribeOtaLockStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setOtaLockSubscription(mIOtaLockStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeOtaLockState(mIOtaLockStateListenerMock);

        verify(mIOtaLockStateSubscriptionMock).unsubscribeOtaLockState(mIOtaLockStateListenerMock);
    }

    @Test
    public void subscribeFotaUpdateStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setFotaUpdateSubscription(mIFotaUpdateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeFotaUpdateState(mIFotaUpdateStateListenerMock);

        verify(mIFotaUpdateSubscriptionMock)
                .subscribeFotaUpdateStateWoNotification(mIFotaUpdateStateListenerMock);
    }

    @Test
    public void subscribeFotaUpdateStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeFotaUpdateState(mIFotaUpdateStateListenerMock);

        verifyZeroInteractions(mIFotaUpdateSubscriptionMock);
    }

    @Test
    public void subscribeFotaUpdateStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setFotaUpdateSubscription(mIFotaUpdateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeFotaUpdateState(mIFotaUpdateStateListenerMock);

        verify(mIFotaUpdateSubscriptionMock)
                .subscribeFotaUpdateState(mIFotaUpdateStateListenerMock);
    }

    @Test
    public void unsubscribeFotaUpdateStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setFotaUpdateSubscription(mIFotaUpdateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeFotaUpdateState(mIFotaUpdateStateListenerMock);

        verify(mIFotaUpdateSubscriptionMock)
                .unsubscribeFotaUpdateState(mIFotaUpdateStateListenerMock);
    }

    @Test
    public void unsubscribeFotaUpdateStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeFotaUpdateState(mIFotaUpdateStateListenerMock);

        verifyZeroInteractions(mIFotaUpdateSubscriptionMock);
    }

    @Test
    public void unsubscribeFotaUpdateStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setFotaUpdateSubscription(mIFotaUpdateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeFotaUpdateState(mIFotaUpdateStateListenerMock);

        verify(mIFotaUpdateSubscriptionMock)
                .unsubscribeFotaUpdateState(mIFotaUpdateStateListenerMock);
    }

    @Test
    public void subscribePhoneCallStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setPhoneCallSubscription(mIPhoneCallStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribePhoneCallState(mIPhoneCallStateListenerMock);

        verify(mIPhoneCallStateSubscriptionMock)
                .subscribePhoneCallStateWoNotification(mIPhoneCallStateListenerMock);
    }

    @Test
    public void subscribePhoneCallStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribePhoneCallState(mIPhoneCallStateListenerMock);

        verifyZeroInteractions(mIPhoneCallStateSubscriptionMock);
    }

    @Test
    public void subscribePhoneCallStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneCallSubscription(mIPhoneCallStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribePhoneCallState(mIPhoneCallStateListenerMock);

        verify(mIPhoneCallStateSubscriptionMock)
                .subscribePhoneCallState(mIPhoneCallStateListenerMock);
    }

    @Test
    public void unsubscribePhoneCallStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setPhoneCallSubscription(mIPhoneCallStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribePhoneCallState(mIPhoneCallStateListenerMock);

        verify(mIPhoneCallStateSubscriptionMock)
                .unsubscribePhoneCallState(mIPhoneCallStateListenerMock);
    }

    @Test
    public void unsubscribePhoneCallStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribePhoneCallState(mIPhoneCallStateListenerMock);

        verifyZeroInteractions(mIPhoneCallStateSubscriptionMock);
    }

    @Test
    public void unsubscribePhoneCallStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneCallSubscription(mIPhoneCallStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribePhoneCallState(mIPhoneCallStateListenerMock);

        verify(mIPhoneCallStateSubscriptionMock)
                .unsubscribePhoneCallState(mIPhoneCallStateListenerMock);
    }

    @Test
    public void subscribePhoneDisplayStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setPhoneDisplaySubscription(
                mIPhoneDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);

        verify(mIPhoneDisplayStateSubscriptionMock)
                .subscribePhoneDisplayStateWoNotification(mIPhoneDisplayStateListenerMock);
    }

    @Test
    public void subscribePhoneDisplayStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);

        verifyZeroInteractions(mIPhoneDisplayStateSubscriptionMock);
    }

    @Test
    public void subscribePhoneDisplayStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneDisplaySubscription(
                mIPhoneDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);

        verify(mIPhoneDisplayStateSubscriptionMock)
                .subscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);
    }

    @Test
    public void unsubscribePhoneDisplayStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setPhoneDisplaySubscription(
                mIPhoneDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);

        verify(mIPhoneDisplayStateSubscriptionMock)
                .unsubscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);
    }

    @Test
    public void unsubscribePhoneDisplayStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);

        verifyZeroInteractions(mIPhoneDisplayStateSubscriptionMock);
    }

    @Test
    public void unsubscribePhoneDisplayStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneDisplaySubscription(
                mIPhoneDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);

        verify(mIPhoneDisplayStateSubscriptionMock)
                .unsubscribePhoneDisplayState(mIPhoneDisplayStateListenerMock);
    }

    @Test
    public void subscribeRearCameraDisplayStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setRearCameraSubscription(
                mIRearCameraDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeRearCameraDisplayState(
                mIRearCameraDisplayStateListenerMock);

        verify(mIRearCameraDisplayStateSubscriptionMock)
                .subscribeRearCameraDisplayStateWoNotification(
                        mIRearCameraDisplayStateListenerMock);
    }

    @Test
    public void subscribeRearCameraDisplayStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeRearCameraDisplayState(
                mIRearCameraDisplayStateListenerMock);

        verifyZeroInteractions(mIRearCameraDisplayStateSubscriptionMock);
    }

    @Test
    public void subscribeRearCameraDisplayStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setRearCameraSubscription(
                mIRearCameraDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeRearCameraDisplayState(
                mIRearCameraDisplayStateListenerMock);

        verify(mIRearCameraDisplayStateSubscriptionMock)
                .subscribeRearCameraDisplayState(mIRearCameraDisplayStateListenerMock);
    }

    @Test
    public void unsubscribeRearCameraDisplayStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setRearCameraSubscription(
                mIRearCameraDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeRearCameraDisplayState(
                mIRearCameraDisplayStateListenerMock);

        verify(mIRearCameraDisplayStateSubscriptionMock)
                .unsubscribeRearCameraDisplayState(mIRearCameraDisplayStateListenerMock);
    }

    @Test
    public void unsubscribeRearCameraDisplayStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeRearCameraDisplayState(
                mIRearCameraDisplayStateListenerMock);

        verifyZeroInteractions(mIRearCameraDisplayStateSubscriptionMock);
    }

    @Test
    public void unsubscribeRearCameraDisplayStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setRearCameraSubscription(
                mIRearCameraDisplayStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeRearCameraDisplayState(
                mIRearCameraDisplayStateListenerMock);

        verify(mIRearCameraDisplayStateSubscriptionMock)
                .unsubscribeRearCameraDisplayState(mIRearCameraDisplayStateListenerMock);
    }

    @Test
    public void subscribeSystemPowerOffStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSystemPowerOffStateSubscription(
                mISystemPowerOffStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSystemPowerOffState(
                mISystemPowerOffStateListenerMock);

        verify(mISystemPowerOffStateSubscriptionMock)
                .subscribeSystemPowerOffStateWoNotification(mISystemPowerOffStateListenerMock);
    }

    @Test
    public void subscribeSystemPowerOffStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeSystemPowerOffState(
                mISystemPowerOffStateListenerMock);

        verifyZeroInteractions(mISystemPowerOffStateSubscriptionMock);
    }

    @Test
    public void subscribeSystemPowerOffStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemPowerOffStateSubscription(
                mISystemPowerOffStateSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSystemPowerOffState(
                mISystemPowerOffStateListenerMock);

        verify(mISystemPowerOffStateSubscriptionMock)
                .subscribeSystemPowerOffState(mISystemPowerOffStateListenerMock);
    }

    @Test
    public void unsubscribeSystemPowerOffStateWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSystemPowerOffStateSubscription(
                mISystemPowerOffStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSystemPowerOffState(
                mISystemPowerOffStateListenerMock);

        verify(mISystemPowerOffStateSubscriptionMock)
                .unsubscribeSystemPowerOffState(mISystemPowerOffStateListenerMock);
    }

    @Test
    public void unsubscribeSystemPowerOffStateWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeSystemPowerOffState(
                mISystemPowerOffStateListenerMock);

        verifyZeroInteractions(mISystemPowerOffStateSubscriptionMock);
    }

    @Test
    public void unsubscribeSystemPowerOffStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemPowerOffStateSubscription(
                mISystemPowerOffStateSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSystemPowerOffState(
                mISystemPowerOffStateListenerMock);

        verify(mISystemPowerOffStateSubscriptionMock)
                .unsubscribeSystemPowerOffState(mISystemPowerOffStateListenerMock);
    }

    @Test
    public void subscribeECallErrorStatusWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setECallErrorStatusSubscription(
                mIECallErrorStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeECallErrorStatus(mIECallErrorStatusListenerMock);

        verify(mIECallErrorStatusSubscriptionMock)
                .subscribeECallErrorStatusWoNotification(mIECallErrorStatusListenerMock);
    }

    @Test
    public void subscribeECallErrorStatusWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeECallErrorStatus(mIECallErrorStatusListenerMock);

        verifyZeroInteractions(mIECallErrorStatusSubscriptionMock);
    }

    @Test
    public void subscribeECallErrorStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallErrorStatusSubscription(
                mIECallErrorStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeECallErrorStatus(mIECallErrorStatusListenerMock);

        verify(mIECallErrorStatusSubscriptionMock)
                .subscribeECallErrorStatus(mIECallErrorStatusListenerMock);
    }

    @Test
    public void unsubscribeECallErrorStatusWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setECallErrorStatusSubscription(
                mIECallErrorStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeECallErrorStatus(mIECallErrorStatusListenerMock);

        verify(mIECallErrorStatusSubscriptionMock)
                .unsubscribeECallErrorStatus(mIECallErrorStatusListenerMock);
    }

    @Test
    public void unsubscribeECallErrorStatusWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeECallErrorStatus(mIECallErrorStatusListenerMock);

        verifyZeroInteractions(mIECallErrorStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeECallErrorStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallErrorStatusSubscription(
                mIECallErrorStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeECallErrorStatus(mIECallErrorStatusListenerMock);

        verify(mIECallErrorStatusSubscriptionMock)
                .unsubscribeECallErrorStatus(mIECallErrorStatusListenerMock);
    }

    @Test
    public void subscribeSystemUiWindowsManagerWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSystemUiWindowsSubscription(mISystemUiSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSystemUiWindowsManager(
                mISystemUiWindowsListenerMock);

        verify(mISystemUiSubscriptionMock)
                .subscribeISystemUiWindowsWoNotification(mISystemUiWindowsListenerMock);
    }

    @Test
    public void subscribeSystemUiWindowsManagerWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeSystemUiWindowsManager(
                mISystemUiWindowsListenerMock);

        verifyZeroInteractions(mISystemUiSubscriptionMock);
    }

    @Test
    public void subscribeSystemUiWindowsManagerSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemUiWindowsSubscription(mISystemUiSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSystemUiWindowsManager(
                mISystemUiWindowsListenerMock);

        verify(mISystemUiSubscriptionMock).subscribeISystemUiWindows(mISystemUiWindowsListenerMock);
    }

    @Test
    public void unsubscribeSystemUiWindowsManagerWhenApiCallsLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSystemUiWindowsSubscription(mISystemUiSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSystemUiWindowsManager(
                mISystemUiWindowsListenerMock);

        verify(mISystemUiSubscriptionMock)
                .unsubscribeSystemUiWindows(mISystemUiWindowsListenerMock);
    }

    @Test
    public void unsubscribeSystemUiWindowsManagerWhenSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeSystemUiWindowsManager(
                mISystemUiWindowsListenerMock);

        verifyZeroInteractions(mISystemUiSubscriptionMock);
    }

    @Test
    public void unsubscribeSystemUiWindowsManagerSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemUiWindowsSubscription(mISystemUiSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSystemUiWindowsManager(
                mISystemUiWindowsListenerMock);

        verify(mISystemUiSubscriptionMock)
                .unsubscribeSystemUiWindows(mISystemUiWindowsListenerMock);
    }

    /**
     * Verifies that the function
     * InfotainmentStateServiceImpl::subscribeAbnormalDisplayTempPopupStatus() calls the function
     * subscribeAbnormalDisplayTempPopupStatus() of interface IAbnormalDisplayTempPopupSubscription
     */
    @Test
    public void subscribeAbnormalDisplayTempPopupStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAbnormalDisplayTempPopupSubscription(
                mAbnormalDisplayTempPopupSubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeAbnormalDisplayTempPopupStatus(
                mAbnormalDisplayTempPopupStatusListenerMock);

        verify(mAbnormalDisplayTempPopupSubscriptionMock, times(1))
                .subscribeAbnormalDisplayTempPopupStatus(
                        mAbnormalDisplayTempPopupStatusListenerMock);
    }

    /**
     * Verifies that the function subscribeAbnormalDisplayTempPopupStatus() is not called if
     * IAbnormalDisplayTempPopupSubscription is no initialized
     */
    @Test
    public void subscribeAbnormalDisplayTempPopupStatusNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeAbnormalDisplayTempPopupStatus(
                mAbnormalDisplayTempPopupStatusListenerMock);

        verifyZeroInteractions(mAbnormalDisplayTempPopupSubscriptionMock);
    }

    /**
     * Verifies that the function subscribeAbnormalDisplayTempPopupStatus() is not called if API
     * processing is stopped
     */
    @Test
    public void subscribeAbnormalDisplayTempPopupStatusLockedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setAbnormalDisplayTempPopupSubscription(
                mAbnormalDisplayTempPopupSubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeAbnormalDisplayTempPopupStatus(
                mAbnormalDisplayTempPopupStatusListenerMock);

        verify(mAbnormalDisplayTempPopupSubscriptionMock)
                .subscribeAbnormalDisplayTempPopupStatusWoNotification(
                        mAbnormalDisplayTempPopupStatusListenerMock);
    }

    /**
     * Verifies that the function
     * InfotainmentStateServiceImpl::unsubscribeAbnormalDisplayTempPopupStatus() calls the function
     * unsubscribeAbnormalDisplayTempPopupStatus() of interface
     * IAbnormalDisplayTempPopupSubscription
     */
    @Test
    public void unsubscribeAbnormalDisplayTempPopupStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAbnormalDisplayTempPopupSubscription(
                mAbnormalDisplayTempPopupSubscriptionMock);
        mInfotainmentStateServiceImpl.unsubscribeAbnormalDisplayTempPopupStatus(
                mAbnormalDisplayTempPopupStatusListenerMock);

        verify(mAbnormalDisplayTempPopupSubscriptionMock, times(1))
                .unsubscribeAbnormalDisplayTempPopupStatus(
                        mAbnormalDisplayTempPopupStatusListenerMock);
    }

    /**
     * Verifies that the function unsubscribeAbnormalDisplayTempPopupStatus() is not called if
     * IAbnormalDisplayTempPopupSubscription is no initialized
     */
    @Test
    public void unsubscribeAbnormalDisplayTempPopupStatusNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeAbnormalDisplayTempPopupStatus(
                mAbnormalDisplayTempPopupStatusListenerMock);

        verifyZeroInteractions(mAbnormalDisplayTempPopupSubscriptionMock);
    }

    /**
     * Verifies that the function unsubscribeAbnormalDisplayTempPopupStatus() is not called if API
     * processing is stopped
     */
    @Test
    public void unsubscribeAbnormalDisplayTempPopupStatusLockedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.unsubscribeAbnormalDisplayTempPopupStatus(
                mAbnormalDisplayTempPopupStatusListenerMock);

        verifyZeroInteractions(mAbnormalDisplayTempPopupSubscriptionMock);
    }

    @Test
    public void subscribeTbmFotaPopupStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaPopupStatusSubscription(
                mTbmFotaPopupStatusSubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeTbmFotaPopupDisplayStatus(
                mTbmFotaPopupDisplayStatusListenerMock);

        verify(mTbmFotaPopupStatusSubscriptionMock, times(1))
                .subscribeTbmFotaPopupStatus(mTbmFotaPopupDisplayStatusListenerMock);
    }

    @Test
    public void subscribeTbmFotaPopupStatusNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeTbmFotaPopupDisplayStatus(
                mTbmFotaPopupDisplayStatusListenerMock);

        verifyZeroInteractions(mTbmFotaPopupStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeTbmFotaPopupStatusLockedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.unsubscribeTbmFotaPopupDisplayStatus(
                mTbmFotaPopupDisplayStatusListenerMock);

        verifyZeroInteractions(mTbmFotaPopupStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeTbmFotaPopupStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaPopupStatusSubscription(
                mTbmFotaPopupStatusSubscriptionMock);
        mInfotainmentStateServiceImpl.unsubscribeTbmFotaPopupDisplayStatus(
                mTbmFotaPopupDisplayStatusListenerMock);

        verify(mTbmFotaPopupStatusSubscriptionMock, times(1))
                .unsubscribeTbmFotaPopupStatus(mTbmFotaPopupDisplayStatusListenerMock);
    }

    @Test
    public void unsubscribeTbmFotaPopupStatusNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeTbmFotaPopupDisplayStatus(
                mTbmFotaPopupDisplayStatusListenerMock);

        verifyZeroInteractions(mTbmFotaPopupStatusSubscriptionMock);
    }

    @Test
    public void subscribeTbmFotaPopupStatusLockedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setTbmFotaPopupStatusSubscription(
                mTbmFotaPopupStatusSubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeTbmFotaPopupDisplayStatus(
                mTbmFotaPopupDisplayStatusListenerMock);

        verify(mTbmFotaPopupStatusSubscriptionMock)
                .subscribeTbmFotaPopupStatusWoNotification(mTbmFotaPopupDisplayStatusListenerMock);
    }

    @Test
    public void subscribeSecondAppPopupStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSecondAppPopupStatusSubscription(
                mISecondAppPopupStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSecondAppPopupStatus(
                mISecondAppPopupStatusListenerMock);

        verify(mISecondAppPopupStatusSubscriptionMock)
                .subscribeSecondAppPopupStatusWoNotification(mISecondAppPopupStatusListenerMock);
    }

    @Test
    public void subscribeSecondAppPopupStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeSecondAppPopupStatus(
                mISecondAppPopupStatusListenerMock);

        verifyZeroInteractions(mISecondAppPopupStatusSubscriptionMock);
    }

    @Test
    public void subscribeSecondAppPopupStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSecondAppPopupStatusSubscription(
                mISecondAppPopupStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSecondAppPopupStatus(
                mISecondAppPopupStatusListenerMock);

        verify(mISecondAppPopupStatusSubscriptionMock)
                .subscribeSecondAppPopupStatus(mISecondAppPopupStatusListenerMock);
    }

    @Test
    public void unsubscribeSecondAppPopupStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSecondAppPopupStatusSubscription(
                mISecondAppPopupStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSecondAppPopupStatus(
                mISecondAppPopupStatusListenerMock);

        verify(mISecondAppPopupStatusSubscriptionMock)
                .unsubscribeSecondAppPopupStatus(mISecondAppPopupStatusListenerMock);
    }

    @Test
    public void unsubscribeSecondAppPopupStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeSecondAppPopupStatus(
                mISecondAppPopupStatusListenerMock);

        verifyZeroInteractions(mISecondAppPopupStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeSecondAppPopupStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSecondAppPopupStatusSubscription(
                mISecondAppPopupStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSecondAppPopupStatus(
                mISecondAppPopupStatusListenerMock);

        verify(mISecondAppPopupStatusSubscriptionMock)
                .unsubscribeSecondAppPopupStatus(mISecondAppPopupStatusListenerMock);
    }

    @Test
    public void subscribeTbmFotaUpdateStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setTbmFotaUpdateSubscription(
                mITbmFotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeTbmFotaUpdateStatus(
                mITbmFotaUpdateStatusListenerMock);

        verify(mITbmFotaUpdateStatusSubscriptionMock)
                .subscribeTbmFotaUpdateStatusWoNotification(mITbmFotaUpdateStatusListenerMock);
    }

    @Test
    public void subscribeTbmFotaUpdateStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeTbmFotaUpdateStatus(
                mITbmFotaUpdateStatusListenerMock);

        verifyZeroInteractions(mITbmFotaUpdateStatusSubscriptionMock);
    }

    @Test
    public void subscribeTbmFotaUpdateStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaUpdateSubscription(
                mITbmFotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeTbmFotaUpdateStatus(
                mITbmFotaUpdateStatusListenerMock);

        verify(mITbmFotaUpdateStatusSubscriptionMock)
                .subscribeTbmFotaUpdateStatus(mITbmFotaUpdateStatusListenerMock);
    }

    @Test
    public void unsubscribeTbmFotaUpdateStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setTbmFotaUpdateSubscription(
                mITbmFotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeTbmFotaUpdateStatus(
                mITbmFotaUpdateStatusListenerMock);

        verify(mITbmFotaUpdateStatusSubscriptionMock)
                .unsubscribeTbmFotaUpdateStatus(mITbmFotaUpdateStatusListenerMock);
    }

    @Test
    public void unsubscribeTbmFotaUpdateStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeTbmFotaUpdateStatus(
                mITbmFotaUpdateStatusListenerMock);

        verifyZeroInteractions(mITbmFotaUpdateStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeTbmFotaUpdateStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaUpdateSubscription(
                mITbmFotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeTbmFotaUpdateStatus(
                mITbmFotaUpdateStatusListenerMock);

        verify(mITbmFotaUpdateStatusSubscriptionMock)
                .unsubscribeTbmFotaUpdateStatus(mITbmFotaUpdateStatusListenerMock);
    }

    @Test
    public void subscribeShutDownTimerRequestStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setShutDownTimerRequestStatusSubscription(
                mIShutDownTimerRequestStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeShutDownTimerRequestStatus(
                mIShutDownTimerRequestListenerMock);

        verify(mIShutDownTimerRequestStatusSubscriptionMock)
                .subscribeShutDownTimerRequestStatusWoNotification(
                        mIShutDownTimerRequestListenerMock);
    }

    @Test
    public void subscribeShutDownTimerRequestStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeShutDownTimerRequestStatus(
                mIShutDownTimerRequestListenerMock);

        verifyZeroInteractions(mIShutDownTimerRequestStatusSubscriptionMock);
    }

    @Test
    public void subscribeShutDownTimerRequestStatusStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setShutDownTimerRequestStatusSubscription(
                mIShutDownTimerRequestStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeShutDownTimerRequestStatus(
                mIShutDownTimerRequestListenerMock);

        verify(mIShutDownTimerRequestStatusSubscriptionMock)
                .subscribeShutDownTimerRequestStatus(mIShutDownTimerRequestListenerMock);
    }

    @Test
    public void unsubscribeShutDownTimerRequestStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setShutDownTimerRequestStatusSubscription(
                mIShutDownTimerRequestStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeShutDownTimerRequestStatus(
                mIShutDownTimerRequestListenerMock);

        verify(mIShutDownTimerRequestStatusSubscriptionMock)
                .unsubscribeShutDownTimerRequestStatus(mIShutDownTimerRequestListenerMock);
    }

    @Test
    public void unsubscribeShutDownTimerRequestStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeShutDownTimerRequestStatus(
                mIShutDownTimerRequestListenerMock);

        verifyZeroInteractions(mIShutDownTimerRequestStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeShutDownTimerRequestStatusStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setShutDownTimerRequestStatusSubscription(
                mIShutDownTimerRequestStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeShutDownTimerRequestStatus(
                mIShutDownTimerRequestListenerMock);

        verify(mIShutDownTimerRequestStatusSubscriptionMock)
                .unsubscribeShutDownTimerRequestStatus(mIShutDownTimerRequestListenerMock);
    }

    @Test
    public void subscribeMotaUpdateStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setMotaUpdateSubscription(mIMotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeMotaStatus(mIMotaUpdateStatusListenerMock);

        verify(mIMotaUpdateStatusSubscriptionMock)
                .subscribeMotaStatusWoNotification(mIMotaUpdateStatusListenerMock);
    }

    @Test
    public void subscribeMotaUpdateStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeMotaStatus(mIMotaUpdateStatusListenerMock);

        verifyZeroInteractions(mIMotaUpdateStatusSubscriptionMock);
    }

    @Test
    public void subscribeMotaUpdateStatusStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setMotaUpdateSubscription(mIMotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeMotaStatus(mIMotaUpdateStatusListenerMock);

        verify(mIMotaUpdateStatusSubscriptionMock)
                .subscribeMotaStatus(mIMotaUpdateStatusListenerMock);
    }

    @Test
    public void unsubscribeMotaUpdateStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setMotaUpdateSubscription(mIMotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeMotaStatus(mIMotaUpdateStatusListenerMock);

        verify(mIMotaUpdateStatusSubscriptionMock)
                .unsubscribeMotaStatus(mIMotaUpdateStatusListenerMock);
    }

    @Test
    public void unsubscribeMotaUpdateStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeMotaStatus(mIMotaUpdateStatusListenerMock);

        verifyZeroInteractions(mIMotaUpdateStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeMotaUpdateStatusStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setMotaUpdateSubscription(mIMotaUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeMotaStatus(mIMotaUpdateStatusListenerMock);

        verify(mIMotaUpdateStatusSubscriptionMock)
                .unsubscribeMotaStatus(mIMotaUpdateStatusListenerMock);
    }

    @Test
    public void subscribeUsbMapUpdateStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setUsbMapUpdateStatusSubscription(
                mIUsbMapUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeUsbMapStatus(mIUsbMapUpdateListenerMock);

        verify(mIUsbMapUpdateStatusSubscriptionMock)
                .subscribeUsbMapUpdateStatusWoNotification(mIUsbMapUpdateListenerMock);
    }

    @Test
    public void subscribeUsbMapUpdateStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeUsbMapStatus(mIUsbMapUpdateListenerMock);

        verifyZeroInteractions(mIUsbMapUpdateStatusSubscriptionMock);
    }

    @Test
    public void subscribeUsbMapUpdateStatusStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setUsbMapUpdateStatusSubscription(
                mIUsbMapUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeUsbMapStatus(mIUsbMapUpdateListenerMock);

        verify(mIUsbMapUpdateStatusSubscriptionMock)
                .subscribeUsbMapUpdateStatus(mIUsbMapUpdateListenerMock);
    }

    @Test
    public void unsubscribeUsbMapUpdateStatusApiCallsLock() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setUsbMapUpdateStatusSubscription(
                mIUsbMapUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeUsbMapStatus(mIUsbMapUpdateListenerMock);

        verify(mIUsbMapUpdateStatusSubscriptionMock)
                .unsubscribeUsbMapUpdateStatus(mIUsbMapUpdateListenerMock);
    }

    @Test
    public void unsubscribeUsbMapUpdateStatusSubscriptionIsNotSet() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeUsbMapStatus(mIUsbMapUpdateListenerMock);

        verifyZeroInteractions(mIUsbMapUpdateStatusSubscriptionMock);
    }

    @Test
    public void unsubscribeUsbMapUpdateStatusStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setUsbMapUpdateStatusSubscription(
                mIUsbMapUpdateStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeUsbMapStatus(mIUsbMapUpdateListenerMock);

        verify(mIUsbMapUpdateStatusSubscriptionMock)
                .unsubscribeUsbMapUpdateStatus(mIUsbMapUpdateListenerMock);
    }

    @Test
    public void subscribeEmergencyAudioStatusListenerIsNull() {
        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(null);

        mInfotainmentStateServiceImpl.subscribeEmergencyAudioStatus(
                mIEmergencyAudioStatusListenerMock);

        verifyZeroInteractions(mIEmergencyAudioStatusSubscriptionMock);
        verifyZeroInteractions(mAbnormalDisplayTempPopupStatusListenerMock);
    }

    @Test
    public void subscribeEmergencyAudioStatusApiCallsLock() {
        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(
                mIEmergencyAudioStatusSubscriptionMock);
        mInfotainmentStateServiceImpl.lockApiCalls(true);

        mInfotainmentStateServiceImpl.subscribeEmergencyAudioStatus(
                mIEmergencyAudioStatusListenerMock);

        verify(mIEmergencyAudioStatusSubscriptionMock)
                .subscribeEmergencyAudioStatusWoNotification(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void subscribeEmergencyAudioStatus() {
        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(
                mIEmergencyAudioStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeEmergencyAudioStatus(
                mIEmergencyAudioStatusListenerMock);

        verify(mIEmergencyAudioStatusSubscriptionMock)
                .subscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void unsubscribeEmergencyAudioStatusListenerIsNull() {
        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(null);

        mInfotainmentStateServiceImpl.unsubscribeEmergencyAudioStatus(
                mIEmergencyAudioStatusListenerMock);

        verifyZeroInteractions(mIECallErrorStatusSubscriptionMock);
        verifyZeroInteractions(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void unsubscribeEmergencyAudioStatus() {
        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(
                mIEmergencyAudioStatusSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeEmergencyAudioStatus(
                mIEmergencyAudioStatusListenerMock);

        verify(mIEmergencyAudioStatusSubscriptionMock)
                .unsubscribeEmergencyAudioStatus(mIEmergencyAudioStatusListenerMock);
    }

    @Test
    public void getRadioOffDelayWhenSubscriptionIsNotSet() throws RemoteException {
        assertEquals(-1, mInfotainmentStateServiceImpl.getRadioOffDelay());
    }

    @Test
    public void getRadioOffDelaySuccess() throws RemoteException {
        final int delayValue = 123;
        mInfotainmentStateServiceImpl.setRadioOffDelaySubscription(mRadioOffDelaySubscriptionMock);

        when(mRadioOffDelaySubscriptionMock.getRadioOffDelay()).thenReturn(delayValue);
        assertEquals(delayValue, mInfotainmentStateServiceImpl.getRadioOffDelay());
        verify(mRadioOffDelaySubscriptionMock, times(1)).getRadioOffDelay();
    }

    @Test
    public void subscribeSystemStateTransitionFotaUpdateSubscriptionIsNotSet() {
        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionFotaUpdate(
                mISystemStateTransitionFotaUpdateListenerMock);

        verifyZeroInteractions(mISystemStateTransitionFotaUpdateSubscription);
        verifyZeroInteractions(mISystemStateTransitionFotaUpdateListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionFotaUpdateSubscriptionSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionFotaUpdateSubscription(
                mISystemStateTransitionFotaUpdateSubscription);

        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionFotaUpdate(
                mISystemStateTransitionFotaUpdateListenerMock);

        verify(mISystemStateTransitionFotaUpdateSubscription)
                .subscribeSystemStateTransitionFotaUpdate(
                        mISystemStateTransitionFotaUpdateListenerMock);
        verifyZeroInteractions(mISystemStateTransitionFotaUpdateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionFotaUpdateSubscriptionIsNotSet() {
        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionFotaUpdate(
                mISystemStateTransitionFotaUpdateListenerMock);

        verifyZeroInteractions(mISystemStateTransitionFotaUpdateSubscription);
        verifyZeroInteractions(mISystemStateTransitionFotaUpdateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionFotaUpdateSubscriptionSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionFotaUpdateSubscription(
                mISystemStateTransitionFotaUpdateSubscription);

        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionFotaUpdate(
                mISystemStateTransitionFotaUpdateListenerMock);

        verify(mISystemStateTransitionFotaUpdateSubscription)
                .unsubscribeSystemStateTransitionFotaUpdate(
                        mISystemStateTransitionFotaUpdateListenerMock);
        verifyZeroInteractions(mISystemStateTransitionFotaUpdateListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionTbmFotaUpdateSubscriptionIsNotSet() {
        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionTbmFotaUpdate(
                mISystemStateTransitionTbmFotaUpdateListenerMock);

        verifyZeroInteractions(mISystemStateTransitionTbmFotaUpdateSubscription);
        verifyZeroInteractions(mISystemStateTransitionTbmFotaUpdateListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionTbmFotaUpdateSubscriptionSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionTbmFotaUpdateSubscription(
                mISystemStateTransitionTbmFotaUpdateSubscription);

        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionTbmFotaUpdate(
                mISystemStateTransitionTbmFotaUpdateListenerMock);

        verify(mISystemStateTransitionTbmFotaUpdateSubscription)
                .subscribeSystemStateTransitionTbmFotaUpdate(
                        mISystemStateTransitionTbmFotaUpdateListenerMock);
        verifyZeroInteractions(mISystemStateTransitionTbmFotaUpdateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionTbmFotaUpdateSubscriptionIsNotSet() {
        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionTbmFotaUpdate(
                mISystemStateTransitionTbmFotaUpdateListenerMock);

        verifyZeroInteractions(mISystemStateTransitionTbmFotaUpdateSubscription);
        verifyZeroInteractions(mISystemStateTransitionTbmFotaUpdateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionTbmFotaUpdateSubscriptionSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionTbmFotaUpdateSubscription(
                mISystemStateTransitionTbmFotaUpdateSubscription);

        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionTbmFotaUpdate(
                mISystemStateTransitionTbmFotaUpdateListenerMock);

        verify(mISystemStateTransitionTbmFotaUpdateSubscription)
                .unsubscribeSystemStateTransitionTbmFotaUpdate(
                        mISystemStateTransitionTbmFotaUpdateListenerMock);
        verifyZeroInteractions(mISystemStateTransitionTbmFotaUpdateListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionUsbMapUpdateSubscriptionIsNotSet() {
        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionUsbMapUpdate(
                mISystemStateTransitionUsbMapUpdateListenerMock);

        verifyZeroInteractions(mISystemStateTransitionUsbMapUpdateSubscription);
        verifyZeroInteractions(mISystemStateTransitionUsbMapUpdateListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionUsbMapUpdateSubscriptionSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionUsbMapUpdateSubscription(
                mISystemStateTransitionUsbMapUpdateSubscription);

        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionUsbMapUpdate(
                mISystemStateTransitionUsbMapUpdateListenerMock);

        verify(mISystemStateTransitionUsbMapUpdateSubscription)
                .subscribeSystemStateTransitionUsbMapUpdate(
                        mISystemStateTransitionUsbMapUpdateListenerMock);
        verifyZeroInteractions(mISystemStateTransitionUsbMapUpdateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionUsbMapUpdateSubscriptionIsNotSet() {
        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionUsbMapUpdate(
                mISystemStateTransitionUsbMapUpdateListenerMock);

        verifyZeroInteractions(mISystemStateTransitionUsbMapUpdateSubscription);
        verifyZeroInteractions(mISystemStateTransitionUsbMapUpdateListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionUsbMapUpdateSubscriptionSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionUsbMapUpdateSubscription(
                mISystemStateTransitionUsbMapUpdateSubscription);

        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionUsbMapUpdate(
                mISystemStateTransitionUsbMapUpdateListenerMock);

        verify(mISystemStateTransitionUsbMapUpdateSubscription)
                .unsubscribeSystemStateTransitionUsbMapUpdate(
                        mISystemStateTransitionUsbMapUpdateListenerMock);
        verifyZeroInteractions(mISystemStateTransitionUsbMapUpdateListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionSecondAppPopupRequestSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionSecondAppPopupRequestSubscription(
                mSystemStateTransitionSecondAppPopupRequestSubscriptionMock);

        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionSecondAppPopupRequest(
                mSystemStateTransitionSecondAppPopupRequestListenerMock);

        verify(mSystemStateTransitionSecondAppPopupRequestSubscriptionMock)
                .subscribeSystemStateTransitionSecondAppPopupRequest(
                        mSystemStateTransitionSecondAppPopupRequestListenerMock);
        verifyZeroInteractions(mSystemStateTransitionSecondAppPopupRequestListenerMock);
    }

    @Test
    public void subscribeSystemStateTransitionSecondAppPopupRequestIsNotSet() {
        mInfotainmentStateServiceImpl.subscribeSystemStateTransitionSecondAppPopupRequest(
                mSystemStateTransitionSecondAppPopupRequestListenerMock);

        verify(mSystemStateTransitionSecondAppPopupRequestSubscriptionMock, times(0))
                .subscribeSystemStateTransitionSecondAppPopupRequest(
                        mSystemStateTransitionSecondAppPopupRequestListenerMock);
        verifyZeroInteractions(mSystemStateTransitionSecondAppPopupRequestListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionSecondAppPopupRequestSuccess() {
        mInfotainmentStateServiceImpl.setSystemStateTransitionSecondAppPopupRequestSubscription(
                mSystemStateTransitionSecondAppPopupRequestSubscriptionMock);

        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionSecondAppPopupRequest(
                mSystemStateTransitionSecondAppPopupRequestListenerMock);

        verify(mSystemStateTransitionSecondAppPopupRequestSubscriptionMock)
                .unsubscribeSystemStateTransitionSecondAppPopupRequest(
                        mSystemStateTransitionSecondAppPopupRequestListenerMock);
        verifyZeroInteractions(mSystemStateTransitionSecondAppPopupRequestListenerMock);
    }

    @Test
    public void unsubscribeSystemStateTransitionSecondAppPopupRequestIsNotSet() {
        mInfotainmentStateServiceImpl.unsubscribeSystemStateTransitionSecondAppPopupRequest(
                mSystemStateTransitionSecondAppPopupRequestListenerMock);

        verify(mSystemStateTransitionSecondAppPopupRequestSubscriptionMock, times(0))
                .unsubscribeSystemStateTransitionSecondAppPopupRequest(
                        mSystemStateTransitionSecondAppPopupRequestListenerMock);
        verifyZeroInteractions(mSystemStateTransitionSecondAppPopupRequestListenerMock);
    }

    @Test
    public void getECallStatusWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getECallStatus());
    }

    @Test
    public void getECAllStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallStatusSubscription(mIECallStatusSubscriptionMock);

        for (EECallStatus status : EECallStatus.values()) {
            when(mIECallStatusSubscriptionMock.getECallStatus()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getECallStatus());
        }
    }

    @Test
    public void getECallErrorStatusWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getECallErrorStatus());
    }

    @Test
    public void getECAllErrorStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallErrorStatusSubscription(
                mIECallErrorStatusSubscriptionMock);

        for (EECallErrorStatus status : EECallErrorStatus.values()) {
            when(mIECallErrorStatusSubscriptionMock.getECallErrorStatus()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getECallErrorStatus());
        }
    }

    @Test
    public void getACallStatusWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getACallStatus());
    }

    @Test
    public void getACAllStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setACallStatusSubscription(mIACallStatusSubscriptionMock);

        for (EACallStatus status : EACallStatus.values()) {
            when(mIACallStatusSubscriptionMock.getACallStatus()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getACallStatus());
        }
    }

    @Test
    public void getAudioModeWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getAudioMode());
    }

    @Test
    public void getAudioModeSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAudioModeSubscription(mIAudioModeSubscriptionMock);

        for (EAudioMode status : EAudioMode.values()) {
            when(mIAudioModeSubscriptionMock.getAudioMode()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getAudioMode());
        }
    }

    @Test
    public void getAvailabilityWhenSubscriptionIsNotSet() throws RemoteException {
        for (EAvailabilityType type : EAvailabilityType.values()) {
            assertNull(mInfotainmentStateServiceImpl.getAvailability(type));
        }
    }

    @Test
    public void getAvailabilitySuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAvailabilityStateSubscription(
                mIAvailabilityStateSubscriptionMock);

        for (EAvailabilityType type : EAvailabilityType.values()) {
            when(mIAvailabilityStateSubscriptionMock.getAvailability(type))
                    .thenReturn(EAvailabilityState.AVAILABLE);
            assertEquals(
                    EAvailabilityState.AVAILABLE,
                    mInfotainmentStateServiceImpl.getAvailability(type));
        }
    }

    @Test
    public void getFotaUpdateStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getFotaUpdateState());
    }

    @Test
    public void getFotaUpdateStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setFotaUpdateSubscription(mIFotaUpdateSubscriptionMock);

        for (EFotaUpdateState status : EFotaUpdateState.values()) {
            when(mIFotaUpdateSubscriptionMock.getFotaUpdateState()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getFotaUpdateState());
        }
    }

    @Test
    public void getOtaLockStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getOtaLockState());
    }

    @Test
    public void getOtaLockUpdateStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setOtaLockSubscription(mIOtaLockStateSubscriptionMock);

        for (EOtaLockState status : EOtaLockState.values()) {
            when(mIOtaLockStateSubscriptionMock.getOtaLockState()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getOtaLockState());
        }
    }

    @Test
    public void getVcpuUpdateStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getVcpuUpdateState());
    }

    @Test
    public void getVcpuUpdateStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setVcpuUpdateSubscription(mIVcpuUpdateStateSubscriptionMock);

        for (EVcpuUpdateState status : EVcpuUpdateState.values()) {
            when(mIVcpuUpdateStateSubscriptionMock.getVcpuUpdateState()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getVcpuUpdateState());
        }
    }

    @Test
    public void getPhoneCallStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getPhoneCallState());
    }

    @Test
    public void getPhoneCallStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneCallSubscription(mIPhoneCallStateSubscriptionMock);

        for (EPhoneCallState status : EPhoneCallState.values()) {
            when(mIPhoneCallStateSubscriptionMock.getPhoneCallState()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getPhoneCallState());
        }
    }

    @Test
    public void getPhoneDisplayStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getPhoneDisplayState());
    }

    @Test
    public void getPhoneDisplayStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneDisplaySubscription(
                mIPhoneDisplayStateSubscriptionMock);

        for (EPhoneDisplayState status : EPhoneDisplayState.values()) {
            when(mIPhoneDisplayStateSubscriptionMock.getPhoneDisplayState()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getPhoneDisplayState());
        }
    }

    @Test
    public void getRearCameraStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getRearCameraDisplayState());
    }

    @Test
    public void getRearCameraStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setRearCameraSubscription(
                mIRearCameraDisplayStateSubscriptionMock);

        for (ERearCameraDisplayState status : ERearCameraDisplayState.values()) {
            when(mIRearCameraDisplayStateSubscriptionMock.getRearCameraDisplayState())
                    .thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getRearCameraDisplayState());
        }
    }

    @Test
    public void getISSStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getSMState());
    }

    @Test
    public void getISSStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setInfotainmentStateSubscription(
                mIInfotainmentStateSubscriptionMock);

        for (EISState status : EISState.values()) {
            when(mIInfotainmentStateSubscriptionMock.getInfotainmentState()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getSMState());
        }
    }

    @Test
    public void getSystemStateWhenSubscriptionIsNotSet() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getSystemState());
    }

    @Test
    public void getSystemStateSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemStateSubscription(mISystemStateSubscriptionMock);

        for (ESystemState status : ESystemState.values()) {
            when(mISystemStateSubscriptionMock.getSystemState()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getSystemState());
        }
    }

    /**
     * Verifies that the function getAbnormalDisplayTempPopupStatus() of the interface
     * InfotainmentStateServiceImpl calls the function getAbnormalDisplayTempPopupStatus() of the
     * interface IAbnormalDisplayTempPopupSubscription.
     */
    @Test
    public void getAbnormalDisplayTempStatus_Calls_getAbnormalDisplayTempStatus()
            throws RemoteException {
        EDisplayTempPopupStatus status = EDisplayTempPopupStatus.SHOW;

        when(mAbnormalDisplayTempPopupSubscriptionMock.getAbnormalDisplayTempPopupStatus())
                .thenReturn(status);

        mInfotainmentStateServiceImpl.setAbnormalDisplayTempPopupSubscription(
                mAbnormalDisplayTempPopupSubscriptionMock);

        assertEquals(status, mInfotainmentStateServiceImpl.getAbnormalDisplayTempPopupStatus());
        verify(mAbnormalDisplayTempPopupSubscriptionMock, times(1))
                .getAbnormalDisplayTempPopupStatus();
    }

    @Test
    public void getAbnormalDisplayTempStatus_SubscriptionNotInit() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getAbnormalDisplayTempPopupStatus());
    }

    @Test
    public void getTbmFotaDisplayStatus() throws RemoteException {
        ETbmFotaPopupStatus status = ETbmFotaPopupStatus.SHOW;

        when(mTbmFotaPopupStatusSubscriptionMock.getTbmFotaPopupStatus()).thenReturn(status);

        mInfotainmentStateServiceImpl.setTbmFotaPopupStatusSubscription(
                mTbmFotaPopupStatusSubscriptionMock);

        assertEquals(status, mInfotainmentStateServiceImpl.getTbmFotaPopupDisplayStatus());
        verify(mTbmFotaPopupStatusSubscriptionMock, times(1)).getTbmFotaPopupStatus();
    }

    @Test
    public void getTbmFotaDisplayStatus_subscriptionNotInit() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getTbmFotaPopupDisplayStatus());
        verifyZeroInteractions(mTbmFotaPopupStatusSubscriptionMock);
    }

    @Test
    public void getEmergencyAudioStatusSubscriptionIsNull() {
        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(null);

        assertNull(mInfotainmentStateServiceImpl.getEmergencyAudioStatus());
    }

    @Test
    public void getEmergencyAudioStatusOFF() {
        final EmergencyAudioStatus status = EmergencyAudioStatus.OFF;

        when(mIEmergencyAudioStatusSubscriptionMock.getEmergencyAudioStatus()).thenReturn(status);

        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(
                mIEmergencyAudioStatusSubscriptionMock);

        assertEquals(status, mInfotainmentStateServiceImpl.getEmergencyAudioStatus());
    }

    @Test
    public void getEmergencyAudioStatusON() {
        final EmergencyAudioStatus status = EmergencyAudioStatus.ON;

        when(mIEmergencyAudioStatusSubscriptionMock.getEmergencyAudioStatus()).thenReturn(status);

        mInfotainmentStateServiceImpl.setEmergencyAudioStatusSubscription(
                mIEmergencyAudioStatusSubscriptionMock);

        assertEquals(status, mInfotainmentStateServiceImpl.getEmergencyAudioStatus());
    }

    @Test
    public void ECallStatusChangedWhenApiCallLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setECallStatusProcessor(mIECallStatusProcessorMock);

        for (EECallStatus status : EECallStatus.values()) {
            mInfotainmentStateServiceImpl.eCallStatusChanged(status);
        }

        verifyZeroInteractions(mIECallStatusProcessorMock);
    }

    @Test
    public void ECallStatusChangedWhenProcessorNotInit() throws RemoteException {
        for (EECallStatus status : EECallStatus.values()) {
            mInfotainmentStateServiceImpl.eCallStatusChanged(status);
        }

        verifyZeroInteractions(mIECallStatusProcessorMock);
    }

    @Test
    public void eCallStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setECallStatusProcessor(mIECallStatusProcessorMock);

        for (EECallStatus status : EECallStatus.values()) {
            mInfotainmentStateServiceImpl.eCallStatusChanged(status);
        }

        verifyZeroInteractions(mIECallStatusProcessorMock);
    }

    @Test
    public void eCallStatusChangedProcessorNotInit() throws RemoteException {
        for (EECallStatus status : EECallStatus.values()) {
            mInfotainmentStateServiceImpl.eCallStatusChanged(status);
        }

        verifyZeroInteractions(mIECallStatusProcessorMock);
    }

    @Test
    public void eCallStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallStatusProcessor(mIECallStatusProcessorMock);

        for (EECallStatus status : EECallStatus.values()) {
            mInfotainmentStateServiceImpl.eCallStatusChanged(status);
            verify(mIECallStatusProcessorMock).onECallStatusNotification(status);
        }
    }

    @Test
    public void eCallErrorStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setECallErrorStatusProcessor(mIECallErrorStatusProcessorMock);

        for (EECallErrorStatus status : EECallErrorStatus.values()) {
            mInfotainmentStateServiceImpl.eCallErrorStatusChanged(status);
        }

        verifyZeroInteractions(mIECallErrorStatusProcessorMock);
    }

    @Test
    public void eCallErrorStatusChangedProcessorNotInit() throws RemoteException {
        for (EECallErrorStatus status : EECallErrorStatus.values()) {
            mInfotainmentStateServiceImpl.eCallErrorStatusChanged(status);
        }

        verifyZeroInteractions(mIECallErrorStatusProcessorMock);
    }

    @Test
    public void eCallErrorStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setECallErrorStatusProcessor(mIECallErrorStatusProcessorMock);

        for (EECallErrorStatus status : EECallErrorStatus.values()) {
            mInfotainmentStateServiceImpl.eCallErrorStatusChanged(status);
            verify(mIECallErrorStatusProcessorMock).onECallErrorStatusNotification(status);
        }
    }

    @Test
    public void aCallStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setACallStatusProcessor(mIACallStatusProcessorMock);

        for (EACallStatus status : EACallStatus.values()) {
            mInfotainmentStateServiceImpl.aCallStatusChanged(status);
        }

        verifyZeroInteractions(mIACallStatusProcessorMock);
    }

    @Test
    public void aCallStatusChangedProcessorNotInit() throws RemoteException {
        for (EACallStatus status : EACallStatus.values()) {
            mInfotainmentStateServiceImpl.aCallStatusChanged(status);
        }

        verifyZeroInteractions(mIACallStatusProcessorMock);
    }

    @Test
    public void aCallStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setACallStatusProcessor(mIACallStatusProcessorMock);

        for (EACallStatus status : EACallStatus.values()) {
            mInfotainmentStateServiceImpl.aCallStatusChanged(status);
            verify(mIACallStatusProcessorMock).onACallStatusNotification(status);
        }
    }

    @Test
    public void fotaUpdateStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setFotaUpdateProcessor(mIFotaUpdateStateProcessorMock);

        for (EFotaUpdateState status : EFotaUpdateState.values()) {
            mInfotainmentStateServiceImpl.fotaUpdateStateChanged(status);
        }

        verifyZeroInteractions(mIFotaUpdateStateProcessorMock);
    }

    @Test
    public void fotaUpdateStatusChangedProcessorNotInit() throws RemoteException {
        for (EFotaUpdateState status : EFotaUpdateState.values()) {
            mInfotainmentStateServiceImpl.fotaUpdateStateChanged(status);
        }

        verifyZeroInteractions(mIFotaUpdateStateProcessorMock);
    }

    @Test
    public void fotaUpdateStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setFotaUpdateProcessor(mIFotaUpdateStateProcessorMock);

        for (EFotaUpdateState status : EFotaUpdateState.values()) {
            mInfotainmentStateServiceImpl.fotaUpdateStateChanged(status);
            verify(mIFotaUpdateStateProcessorMock).onFotaUpdateStateNotification(status);
        }
    }

    @Test
    public void otaLockStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setOtaLockProcessor(mIOtaLockStateProcessorMock);

        for (EOtaLockState status : EOtaLockState.values()) {
            mInfotainmentStateServiceImpl.otaLockStateChanged(status);
        }

        verifyZeroInteractions(mIOtaLockStateProcessorMock);
    }

    @Test
    public void otaLockStatusChangedProcessorNotInit() throws RemoteException {
        for (EOtaLockState status : EOtaLockState.values()) {
            mInfotainmentStateServiceImpl.otaLockStateChanged(status);
        }

        verifyZeroInteractions(mIOtaLockStateProcessorMock);
    }

    @Test
    public void otaLockStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setOtaLockProcessor(mIOtaLockStateProcessorMock);

        for (EOtaLockState status : EOtaLockState.values()) {
            mInfotainmentStateServiceImpl.otaLockStateChanged(status);
            verify(mIOtaLockStateProcessorMock).onOtaLockStateNotification(status);
        }
    }

    @Test
    public void vcpuUpdateStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setVcpuUpdateProcessor(mIVcpuUpdateStateProcessorMock);

        for (EVcpuUpdateState status : EVcpuUpdateState.values()) {
            mInfotainmentStateServiceImpl.vcpuUpdateStateChanged(status);
        }

        verifyZeroInteractions(mIVcpuUpdateStateProcessorMock);
    }

    @Test
    public void vcpuUpdateStatusChangedProcessorNotInit() throws RemoteException {
        for (EVcpuUpdateState status : EVcpuUpdateState.values()) {
            mInfotainmentStateServiceImpl.vcpuUpdateStateChanged(status);
        }

        verifyZeroInteractions(mIVcpuUpdateStateProcessorMock);
    }

    @Test
    public void vcpuUpdateStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setVcpuUpdateProcessor(mIVcpuUpdateStateProcessorMock);

        for (EVcpuUpdateState status : EVcpuUpdateState.values()) {
            mInfotainmentStateServiceImpl.vcpuUpdateStateChanged(status);
            verify(mIVcpuUpdateStateProcessorMock).onVcpuUpdateStateNotification(status);
        }
    }

    @Test
    public void phoneCallUpdateStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setPhoneCallProcessor(mIPhoneCallStateProcessorMock);

        for (EPhoneCallState status : EPhoneCallState.values()) {
            mInfotainmentStateServiceImpl.phoneCallStateChanged(status);
        }

        verifyZeroInteractions(mIPhoneCallStateProcessorMock);
    }

    @Test
    public void phoneCallUpdateStatusChangedProcessorNotInit() throws RemoteException {
        for (EPhoneCallState status : EPhoneCallState.values()) {
            mInfotainmentStateServiceImpl.phoneCallStateChanged(status);
        }

        verifyZeroInteractions(mIPhoneCallStateProcessorMock);
    }

    @Test
    public void phoneCallUpdateStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneCallProcessor(mIPhoneCallStateProcessorMock);

        for (EPhoneCallState status : EPhoneCallState.values()) {
            mInfotainmentStateServiceImpl.phoneCallStateChanged(status);
            verify(mIPhoneCallStateProcessorMock).onPhoneCallStateNotification(status);
        }
    }

    @Test
    public void systemPowerOffUpdateStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSystemPowerOffPopupProcessor(
                mISystemPowerOffPopupProcessorMock);

        for (EPowerOffState status : EPowerOffState.values()) {
            mInfotainmentStateServiceImpl.systemPowerOffStateChanged(status);
        }

        verifyZeroInteractions(mISystemPowerOffPopupProcessorMock);
    }

    @Test
    public void systemPowerOffUpdateStatusChangedProcessorNotInit() throws RemoteException {
        for (EPowerOffState status : EPowerOffState.values()) {
            mInfotainmentStateServiceImpl.systemPowerOffStateChanged(status);
        }

        verifyZeroInteractions(mISystemPowerOffPopupProcessorMock);
    }

    @Test
    public void systemPowerOffUpdateStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSystemPowerOffPopupProcessor(
                mISystemPowerOffPopupProcessorMock);

        for (EPowerOffState status : EPowerOffState.values()) {
            mInfotainmentStateServiceImpl.systemPowerOffStateChanged(status);
            verify(mISystemPowerOffPopupProcessorMock).onSystemPowerOffPopupResult(status);
        }
    }

    @Test
    public void phoneDisplayUpdateStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setPhoneDisplayProcessor(mIPhoneDisplayStateProcessorMock);

        for (EPhoneDisplayState status : EPhoneDisplayState.values()) {
            mInfotainmentStateServiceImpl.phoneDisplayStateChanged(status);
        }

        verifyZeroInteractions(mIPhoneDisplayStateProcessorMock);
    }

    @Test
    public void phoneDisplayUpdateStatusChangedProcessorNotInit() throws RemoteException {
        for (EPhoneDisplayState status : EPhoneDisplayState.values()) {
            mInfotainmentStateServiceImpl.phoneDisplayStateChanged(status);
        }

        verifyZeroInteractions(mIPhoneDisplayStateProcessorMock);
    }

    @Test
    public void phoneDisplayUpdateStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setPhoneDisplayProcessor(mIPhoneDisplayStateProcessorMock);

        for (EPhoneDisplayState status : EPhoneDisplayState.values()) {
            mInfotainmentStateServiceImpl.phoneDisplayStateChanged(status);
            verify(mIPhoneDisplayStateProcessorMock).onPhoneDisplayStateNotification(status);
        }
    }

    @Test
    public void rearCameraDisplayStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setRearCameraProcessor(mIRearCameraDisplayStateProcessorMock);

        for (ERearCameraDisplayState status : ERearCameraDisplayState.values()) {
            mInfotainmentStateServiceImpl.rearCameraDisplayStateChanged(status);
        }

        verifyZeroInteractions(mIRearCameraDisplayStateProcessorMock);
    }

    @Test
    public void rearCameraDisplayStatusChangedProcessorNotInit() throws RemoteException {
        for (ERearCameraDisplayState status : ERearCameraDisplayState.values()) {
            mInfotainmentStateServiceImpl.rearCameraDisplayStateChanged(status);
        }

        verifyZeroInteractions(mIRearCameraDisplayStateProcessorMock);
    }

    @Test
    public void setProcessorAfterRearCameraStatusChangedToDisplayed() throws RemoteException {
        mInfotainmentStateServiceImpl.rearCameraDisplayStateChanged(
                ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
        mInfotainmentStateServiceImpl.setRearCameraProcessor(mIRearCameraDisplayStateProcessorMock);
        verify(mIRearCameraDisplayStateProcessorMock)
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_DISPLAYED);
    }

    @Test
    public void setProcessorAfterRearCameraStatusChangedToNotDisplayed() throws RemoteException {
        mInfotainmentStateServiceImpl.rearCameraDisplayStateChanged(
                ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mInfotainmentStateServiceImpl.setRearCameraProcessor(mIRearCameraDisplayStateProcessorMock);
        verify(mIRearCameraDisplayStateProcessorMock)
                .onRearCameraDisplayStateChanged(ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
    }

    @Test(expected = NullPointerException.class)
    public void rearCameraDisplayStateProcessorIsNull() throws RemoteException {
        mInfotainmentStateServiceImpl.rearCameraDisplayStateChanged(
                ERearCameraDisplayState.REAR_CAMERA_NOT_DISPLAYED);
        mInfotainmentStateServiceImpl.setRearCameraProcessor(null);
    }

    @Test
    public void rearCameraDisplayStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setRearCameraProcessor(mIRearCameraDisplayStateProcessorMock);

        for (ERearCameraDisplayState status : ERearCameraDisplayState.values()) {
            mInfotainmentStateServiceImpl.rearCameraDisplayStateChanged(status);
            verify(mIRearCameraDisplayStateProcessorMock).onRearCameraDisplayStateChanged(status);
        }
    }

    @Test
    public void splashScreenDisplayEndApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.splashScreenDisplayEnd();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void splashScreenDisplayEndReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.splashScreenDisplayEnd();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void splashScreenDisplayEndSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.splashScreenDisplayEnd();

        verify(mIHmiEventReceiverMock).splashScreenDisplayEnd();
    }

    @Test
    public void startupAnimationDisplayEndApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.startupAnimationDisplayEnd();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void startupAnimationDisplayEndReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.startupAnimationDisplayEnd();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void startupAnimationDisplayEndSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.startupAnimationDisplayEnd();

        verify(mIHmiEventReceiverMock).startupAnimationDisplayEnd();
    }

    @Test
    public void blackScreenDisplayedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.blackScreenDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void blackScreenDisplayedReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.blackScreenDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void blackScreenDisplayedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.blackScreenDisplayed();

        verify(mIHmiEventReceiverMock).blackScreenIsDisplayed();
    }

    @Test
    public void blackScreenDateAndTimeDisplayedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.blackScreenDateAndTimeDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void blackScreenDateAndTimeDisplayedReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.blackScreenDateAndTimeDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void blackScreenDateAndTimeDisplayedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.blackScreenDateAndTimeDisplayed();

        verify(mIHmiEventReceiverMock).blackScreenDateAndTimeDisplayed();
    }

    @Test
    public void screenOffDisplayedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.screenOffDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void screenOffDisplayedReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.screenOffDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void screenOffDisplayedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.screenOffDisplayed();

        verify(mIHmiEventReceiverMock).screenOffDisplayed();
    }

    @Test
    public void fullHmiDisplayedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.fullHmiDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void fullHmiDisplayedReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.fullHmiDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void fullHmiDisplayedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.fullHmiDisplayed();

        verify(mIHmiEventReceiverMock).fullHmiIsDisplayed();
    }

    @Test
    public void disclaimerDisplayedApiLocked() {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.disclaimerDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void disclaimerDisplayedReceiverNotInit() {
        mInfotainmentStateServiceImpl.disclaimerDisplayed();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void disclaimerDisplayedSuccess() {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.disclaimerDisplayed();

        verify(mIHmiEventReceiverMock).disclaimerDisplayed();
    }

    @Test
    public void readyToDisplayFullHmiApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.readyToDisplayFullHmi();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void readyToDisplayFullHmiReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.readyToDisplayFullHmi();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void readyToDisplayFullHmiSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.readyToDisplayFullHmi();

        verify(mIHmiEventReceiverMock).readyToDisplayFullHmi();
    }

    @Test
    public void shutdownScreenDisplayEndApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.shutdownScreenDisplayEnd();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void shutdownScreenDisplayEndReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.shutdownScreenDisplayEnd();

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void shutdownScreenDisplayEndSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        mInfotainmentStateServiceImpl.shutdownScreenDisplayEnd();

        verify(mIHmiEventReceiverMock).shutdownScreenDisplayEnd();
    }

    @Test
    public void switchOffTimeoutSettingChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSwitchOffTimeoutSettingProcessor(
                mISwitchOffTimeoutSettingProcessorMock);

        for (ESwitchOffTimeout status : ESwitchOffTimeout.values()) {
            mInfotainmentStateServiceImpl.switchOffTimeoutSettingChanged(status);
        }

        verifyZeroInteractions(mISwitchOffTimeoutSettingProcessorMock);
    }

    @Test
    public void switchOffTimeoutSettingChangedProcessorNotInit() throws RemoteException {
        for (ESwitchOffTimeout status : ESwitchOffTimeout.values()) {
            mInfotainmentStateServiceImpl.switchOffTimeoutSettingChanged(status);
        }

        verifyZeroInteractions(mISwitchOffTimeoutSettingProcessorMock);
    }

    @Test
    public void switchOffTimeoutSettingChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSwitchOffTimeoutSettingProcessor(
                mISwitchOffTimeoutSettingProcessorMock);

        for (ESwitchOffTimeout status : ESwitchOffTimeout.values()) {
            mInfotainmentStateServiceImpl.switchOffTimeoutSettingChanged(status);
            verify(mISwitchOffTimeoutSettingProcessorMock)
                    .onSwitchOffTimeoutSettingNotification(status);
        }
    }

    /**
     * Verifies that the function switchOffTimeoutSettingValueChanged() of the interface
     * InfotainmentStateServiceImpl calls the function onSwitchOffTimeoutSettingNotification() of
     * the interface ISwitchOffTimeoutSettingProcessor.
     */
    @Test
    public void switchOffTimeoutSettingValueChanged_Calls_onSwitchOffTimeoutSettingNotification()
            throws RemoteException {
        int timeout = 100; // random value
        mInfotainmentStateServiceImpl.setSwitchOffTimeoutSettingProcessor(
                mISwitchOffTimeoutSettingProcessorMock);

        mInfotainmentStateServiceImpl.switchOffTimeoutSettingValueChanged(timeout);

        verify(mISwitchOffTimeoutSettingProcessorMock, times(1))
                .onSwitchOffTimeoutSettingNotification(timeout);
    }

    /**
     * Verifies that the function switchOffTimeoutSettingValueChanged() of the interface
     * InfotainmentStateServiceImpl is not call the function onSwitchOffTimeoutSettingNotification()
     * of the interface ISwitchOffTimeoutSettingProcessor if API processing is stopped
     */
    @Test
    public void SwitchOffTimeOutSettingValueChanged_on_Api_locked() throws RemoteException {
        int timeout = 100; // random value
        mInfotainmentStateServiceImpl.setSwitchOffTimeoutSettingProcessor(
                mISwitchOffTimeoutSettingProcessorMock);
        mInfotainmentStateServiceImpl.lockApiCalls(true);

        mInfotainmentStateServiceImpl.switchOffTimeoutSettingValueChanged(timeout);

        verifyZeroInteractions(mISwitchOffTimeoutSettingProcessorMock);
    }

    /**
     * Verifies that the function switchOffTimeoutSettingValueChanged() of the interface
     * InfotainmentStateServiceImpl is not call the function onSwitchOffTimeoutSettingNotification()
     * of the interface ISwitchOffTimeoutSettingProcessor if processor is not initialized
     */
    @Test
    public void SwitchOffTimeOutSettingValueChanged_on_Processor_Not_Init() throws RemoteException {
        int timeout = 100; // random value

        mInfotainmentStateServiceImpl.switchOffTimeoutSettingValueChanged(timeout);

        verifyZeroInteractions(mISwitchOffTimeoutSettingProcessorMock);
    }

    /**
     * Verifies that the function switchOffTimeoutSettingValueChanged of the interface
     * InfotainmentStateServiceImpl returns the same value as the function
     * onSwitchOffTimeoutSettingNotification() of the interface ISwitchOffTimeoutSettingProcessor
     */
    @Test
    public void SwitchOffTimeoutSettingValueChanged_returns_true() throws RemoteException {
        int timeout = 100; // random value
        when(mISwitchOffTimeoutSettingProcessorMock.onSwitchOffTimeoutSettingNotification(timeout))
                .thenReturn(true);
        mInfotainmentStateServiceImpl.setSwitchOffTimeoutSettingProcessor(
                mISwitchOffTimeoutSettingProcessorMock);

        boolean result = mInfotainmentStateServiceImpl.switchOffTimeoutSettingValueChanged(timeout);
        assertTrue(result);
    }

    /**
     * Verifies that the function switchOffTimeoutSettingValueChanged of the interface
     * InfotainmentStateServiceImpl returns the same value as the function
     * onSwitchOffTimeoutSettingNotification() of the interface ISwitchOffTimeoutSettingProcessor
     */
    @Test
    public void SwitchOffTimeoutSettingValueChanged_returns_false() throws RemoteException {
        int timeout = 100; // random value
        when(mISwitchOffTimeoutSettingProcessorMock.onSwitchOffTimeoutSettingNotification(timeout))
                .thenReturn(false);
        mInfotainmentStateServiceImpl.setSwitchOffTimeoutSettingProcessor(
                mISwitchOffTimeoutSettingProcessorMock);

        boolean result = mInfotainmentStateServiceImpl.switchOffTimeoutSettingValueChanged(timeout);
        assertFalse(result);
    }

    @Test
    public void switchOffDoorModeChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSwitchOffDoorStateProcessor(
                mISwitchOffDoorStateProcessorMock);

        for (ESwitchOffDoorMode status : ESwitchOffDoorMode.values()) {
            mInfotainmentStateServiceImpl.switchOffDoorModeChanged(status);
        }

        verifyZeroInteractions(mISwitchOffDoorStateProcessorMock);
    }

    @Test
    public void switchOffDoorModeChangedProcessorNotInit() throws RemoteException {
        for (ESwitchOffDoorMode status : ESwitchOffDoorMode.values()) {
            mInfotainmentStateServiceImpl.switchOffDoorModeChanged(status);
        }

        verifyZeroInteractions(mISwitchOffDoorStateProcessorMock);
    }

    @Test
    public void switchOffDoorModeChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSwitchOffDoorStateProcessor(
                mISwitchOffDoorStateProcessorMock);

        for (ESwitchOffDoorMode status : ESwitchOffDoorMode.values()) {
            mInfotainmentStateServiceImpl.switchOffDoorModeChanged(status);
            verify(mISwitchOffDoorStateProcessorMock).onSwitchOffDoorStateNotification(status);
        }
    }

    @Test
    public void autoSwitchOnModeChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setAutoSwitchOnSettingReqStateProcessor(
                mIAutoSwitchOnSettingReqStateProcessorMock);

        for (EAutoSwitchOnMode status : EAutoSwitchOnMode.values()) {
            mInfotainmentStateServiceImpl.autoSwitchOnModeChanged(status);
        }

        verifyZeroInteractions(mIAutoSwitchOnSettingReqStateProcessorMock);
    }

    @Test
    public void autoSwitchOnModeChangedProcessorNotInit() throws RemoteException {
        for (EAutoSwitchOnMode status : EAutoSwitchOnMode.values()) {
            mInfotainmentStateServiceImpl.autoSwitchOnModeChanged(status);
        }

        verifyZeroInteractions(mIAutoSwitchOnSettingReqStateProcessorMock);
    }

    @Test
    public void autoSwitchOnModeChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setAutoSwitchOnSettingReqStateProcessor(
                mIAutoSwitchOnSettingReqStateProcessorMock);

        for (EAutoSwitchOnMode status : EAutoSwitchOnMode.values()) {
            mInfotainmentStateServiceImpl.autoSwitchOnModeChanged(status);
            verify(mIAutoSwitchOnSettingReqStateProcessorMock)
                    .onAutoSwitchOnSettingReqStateNotification(status);
        }
    }

    @Test
    public void notifyBlackScreenStateApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setBlackScreenReceiver(mIBlackScreenReceiverMock);

        mInfotainmentStateServiceImpl.notifyBlackScreenState(true);

        verifyZeroInteractions(mIBlackScreenReceiverMock);
    }

    @Test
    public void notifyBlackScreenStateReceiverNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.notifyBlackScreenState(true);

        verifyZeroInteractions(mIBlackScreenReceiverMock);
    }

    @Test
    public void notifyBlackScreenStateTrueSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setBlackScreenReceiver(mIBlackScreenReceiverMock);

        mInfotainmentStateServiceImpl.notifyBlackScreenState(true);

        verify(mIBlackScreenReceiverMock).onBlackScreenStateChanged(true);
    }

    @Test
    public void notifyBlackScreenStateFalseSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setBlackScreenReceiver(mIBlackScreenReceiverMock);

        mInfotainmentStateServiceImpl.notifyBlackScreenState(false);

        verify(mIBlackScreenReceiverMock).onBlackScreenStateChanged(false);
    }

    @Test
    public void geolocationPopupStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setGeolocationPopupStatusProcessor(
                mGeolocationPopupStatusProcessorMock);

        for (EGeolocationPopupStatus status : EGeolocationPopupStatus.values()) {
            mInfotainmentStateServiceImpl.geolocationPopupStatusChanged(status);
        }

        verifyZeroInteractions(mGeolocationPopupStatusProcessorMock);
    }

    @Test
    public void geolocationPopupStatusChangedProcessorNotInit() throws RemoteException {
        for (EGeolocationPopupStatus status : EGeolocationPopupStatus.values()) {
            mInfotainmentStateServiceImpl.geolocationPopupStatusChanged(status);
        }

        verifyZeroInteractions(mGeolocationPopupStatusProcessorMock);
    }

    @Test
    public void geolocationPopupStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setGeolocationPopupStatusProcessor(
                mGeolocationPopupStatusProcessorMock);

        for (EGeolocationPopupStatus status : EGeolocationPopupStatus.values()) {
            mInfotainmentStateServiceImpl.geolocationPopupStatusChanged(status);
            verify(mGeolocationPopupStatusProcessorMock)
                    .onGeolocationPopupStatusNotification(status);
        }
    }

    @Test
    public void tbmFotaUpdateStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setTbmFotaUpdateStatusProcessor(
                mITbmFotaUpdateStatusProcessorMock);

        for (ETbmFotaUpdateStatus status : ETbmFotaUpdateStatus.values()) {
            mInfotainmentStateServiceImpl.tbmFotaUpdateStatusChanged(status);
        }

        verifyZeroInteractions(mITbmFotaUpdateStatusProcessorMock);
    }

    @Test
    public void tbmFotaUpdateStatusChangedProcessorNotInit() throws RemoteException {
        for (ETbmFotaUpdateStatus status : ETbmFotaUpdateStatus.values()) {
            mInfotainmentStateServiceImpl.tbmFotaUpdateStatusChanged(status);
        }

        verifyZeroInteractions(mITbmFotaUpdateStatusProcessorMock);
    }

    @Test
    public void tbmFotaUpdateStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaUpdateStatusProcessor(
                mITbmFotaUpdateStatusProcessorMock);

        for (ETbmFotaUpdateStatus status : ETbmFotaUpdateStatus.values()) {
            mInfotainmentStateServiceImpl.tbmFotaUpdateStatusChanged(status);
            verify(mITbmFotaUpdateStatusProcessorMock).onTbmFotaUpdateStatusNotification(status);
        }
    }

    @Test
    public void secondAppPopupStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setSecondAppPopupStatusProcessor(
                mISecondAppPopupStatusProcessorMock);

        for (ESecondAppPopupStatus status : ESecondAppPopupStatus.values()) {
            mInfotainmentStateServiceImpl.secondAppPopupStatusChanged(status);
        }

        verifyZeroInteractions(mISecondAppPopupStatusProcessorMock);
    }

    @Test
    public void secondAppPopupStatusChangedProcessorNotInit() throws RemoteException {
        for (ESecondAppPopupStatus status : ESecondAppPopupStatus.values()) {
            mInfotainmentStateServiceImpl.secondAppPopupStatusChanged(status);
        }

        verifyZeroInteractions(mISecondAppPopupStatusProcessorMock);
    }

    @Test
    public void secondAppPopupStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSecondAppPopupStatusProcessor(
                mISecondAppPopupStatusProcessorMock);

        for (ESecondAppPopupStatus status : ESecondAppPopupStatus.values()) {
            mInfotainmentStateServiceImpl.secondAppPopupStatusChanged(status);
            verify(mISecondAppPopupStatusProcessorMock).onSecondAppPopupStatusNotification(status);
        }
    }

    @Test
    public void shutDownTimerRequestChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setShutDownTimerRequestStatusProcessor(
                mIShutDownTimerRequestProcessorMock);

        for (EShutDownTimerRequest status : EShutDownTimerRequest.values()) {
            mInfotainmentStateServiceImpl.shutDownTimerRequestChanged(status);
        }

        verifyZeroInteractions(mIShutDownTimerRequestProcessorMock);
    }

    @Test
    public void shutDownTimerRequestChangedProcessorNotInit() throws RemoteException {
        for (EShutDownTimerRequest status : EShutDownTimerRequest.values()) {
            mInfotainmentStateServiceImpl.shutDownTimerRequestChanged(status);
        }

        verifyZeroInteractions(mIShutDownTimerRequestProcessorMock);
    }

    @Test
    public void shutDownTimerRequestChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setShutDownTimerRequestStatusProcessor(
                mIShutDownTimerRequestProcessorMock);

        for (EShutDownTimerRequest status : EShutDownTimerRequest.values()) {
            mInfotainmentStateServiceImpl.shutDownTimerRequestChanged(status);
            verify(mIShutDownTimerRequestProcessorMock)
                    .onShutDownTimerRequestStatusNotification(status);
        }
    }

    @Test
    public void motaUpdateStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setMotaStatusProcessor(mIMotaStatusProcessorMock);

        for (EMotaUpdateStatus status : EMotaUpdateStatus.values()) {
            mInfotainmentStateServiceImpl.motaUpdateStatusChanged(status);
        }

        verifyZeroInteractions(mIMotaStatusProcessorMock);
    }

    @Test
    public void motaUpdateStatusChangedProcessorNotInit() throws RemoteException {
        for (EMotaUpdateStatus status : EMotaUpdateStatus.values()) {
            mInfotainmentStateServiceImpl.motaUpdateStatusChanged(status);
        }

        verifyZeroInteractions(mIMotaStatusProcessorMock);
    }

    @Test
    public void motaUpdateStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setMotaStatusProcessor(mIMotaStatusProcessorMock);

        for (EMotaUpdateStatus status : EMotaUpdateStatus.values()) {
            mInfotainmentStateServiceImpl.motaUpdateStatusChanged(status);
            verify(mIMotaStatusProcessorMock).onMotaStatusNotification(status);
        }
    }

    @Test
    public void notifyUsbMapStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setUsbMapStatusRequestProcessor(mIUsbMapStatusProcessorMock);

        for (EUsbMapUpdate status : EUsbMapUpdate.values()) {
            mInfotainmentStateServiceImpl.notifyUsbMapStatus(status);
        }

        verifyZeroInteractions(mIUsbMapStatusProcessorMock);
    }

    @Test
    public void notifyUsbMapStatusChangedProcessorNotInit() throws RemoteException {
        for (EUsbMapUpdate status : EUsbMapUpdate.values()) {
            mInfotainmentStateServiceImpl.notifyUsbMapStatus(status);
        }

        verifyZeroInteractions(mIUsbMapStatusProcessorMock);
    }

    @Test
    public void notifyUsbMapStatusChangedSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setUsbMapStatusRequestProcessor(mIUsbMapStatusProcessorMock);

        for (EUsbMapUpdate status : EUsbMapUpdate.values()) {
            mInfotainmentStateServiceImpl.notifyUsbMapStatus(status);
            verify(mIUsbMapStatusProcessorMock).onUsbMapStatusRequestNotification(status);
        }
    }

    @Test
    public void getSecondAppPopupStatusSubscriptionNotInit() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getSecondAppPopupStatus());
    }

    @Test
    public void getSecondAppPopupStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setSecondAppPopupStatusSubscription(
                mISecondAppPopupStatusSubscriptionMock);

        for (ESecondAppPopupStatus status : ESecondAppPopupStatus.values()) {
            when(mISecondAppPopupStatusSubscriptionMock.getSecondAppPopupStatus())
                    .thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getSecondAppPopupStatus());
        }
    }

    @Test
    public void getShutDownTimerRequestStatusSubscriptionNotInit() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getShutDownTimerRequestStatus());
    }

    @Test
    public void getShutDownTimerRequestStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setShutDownTimerRequestStatusSubscription(
                mIShutDownTimerRequestStatusSubscriptionMock);

        for (EShutDownTimerRequest status : EShutDownTimerRequest.values()) {
            when(mIShutDownTimerRequestStatusSubscriptionMock.getShutDownTimerRequestStatus())
                    .thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getShutDownTimerRequestStatus());
        }
    }

    @Test
    public void getTbmFotaUpdateStatusSubscriptionNotInit() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getTbmFotaUpdateStatus());
    }

    @Test
    public void getTbmFotaUpdateStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaUpdateSubscription(
                mITbmFotaUpdateStatusSubscriptionMock);

        for (ETbmFotaUpdateStatus status : ETbmFotaUpdateStatus.values()) {
            when(mITbmFotaUpdateStatusSubscriptionMock.getTbmFotaUpdateStatus()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getTbmFotaUpdateStatus());
        }
    }

    @Test
    public void getMotaUpdateStatusSubscriptionNotInit() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getMotaUpdateStatus());
    }

    @Test
    public void getMotaUpdateStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setMotaUpdateSubscription(mIMotaUpdateStatusSubscriptionMock);

        for (EMotaUpdateStatus status : EMotaUpdateStatus.values()) {
            when(mIMotaUpdateStatusSubscriptionMock.getMotaLastStatus()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getMotaUpdateStatus());
        }
    }

    @Test
    public void getUsbMapStatusSubscriptionNotInit() throws RemoteException {
        assertNull(mInfotainmentStateServiceImpl.getUsbMapStatus());
    }

    @Test
    public void getUsbMapStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setUsbMapUpdateStatusSubscription(
                mIUsbMapUpdateStatusSubscriptionMock);

        for (EUsbMapUpdate status : EUsbMapUpdate.values()) {
            when(mIUsbMapUpdateStatusSubscriptionMock.getUsbMapStatus()).thenReturn(status);
            assertEquals(status, mInfotainmentStateServiceImpl.getUsbMapStatus());
        }
    }

    /**
     * Verifies that the function InfotainmentStateServiceImpl::subscribeFullHmiDisplayStatus()
     * calls the function subscribeFullHmiDisplayStatus() of interface IFullHmiDisplaySubscription
     */
    @Test
    public void subscribeFullHmiDisplaySubscriptionSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setFullHmiDisplaySubscription(
                mFullHmiDisplaySubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeFullHmiDisplayStatus(
                mFullHmiDisplayStatusListenerMock);

        verify(mFullHmiDisplaySubscriptionMock, times(1))
                .subscribeFullHmiDisplayStatus(mFullHmiDisplayStatusListenerMock);
    }

    /**
     * Verifies that the function subscribeFullHmiDisplayStatus() is not called if
     * IFullHmiDisplaySubscription is no initialized
     */
    @Test
    public void subscribeFullHmiDisplayStatusSubscriptionNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeFullHmiDisplayStatus(
                mFullHmiDisplayStatusListenerMock);

        verifyZeroInteractions(mFullHmiDisplaySubscriptionMock);
    }

    /**
     * Verifies that the function subscribeFullHmiDisplayStatus() is not called if API processing is
     * stopped
     */
    @Test
    public void subscribeFullHmiDisplayStatusLockedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setFullHmiDisplaySubscription(
                mFullHmiDisplaySubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeFullHmiDisplayStatus(
                mFullHmiDisplayStatusListenerMock);

        verify(mFullHmiDisplaySubscriptionMock)
                .subscribeFullHmiDisplayStatusWoNotification(mFullHmiDisplayStatusListenerMock);
    }

    /**
     * Verifies that the function InfotainmentStateServiceImpl::unsubscribeFullHmiDisplayStatus()
     * calls the function unsubscribeFullHmiDisplayStatus() from IFullHmiDisplaySubscription
     */
    @Test
    public void unsubscribeFullHmiDisplayStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setFullHmiDisplaySubscription(
                mFullHmiDisplaySubscriptionMock);
        mInfotainmentStateServiceImpl.unsubscribeFullHmiDisplayStatus(
                mFullHmiDisplayStatusListenerMock);

        verify(mFullHmiDisplaySubscriptionMock, times(1))
                .unsubscribeFullHmiDisplayStatus(mFullHmiDisplayStatusListenerMock);
    }

    /**
     * Verifies that the function unsubscribeFullHmiDisplayStatus() is not called if subscription is
     * not initialized
     */
    @Test
    public void unsubscribeFullHmiDisplayStatusSubscriptionNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeFullHmiDisplayStatus(
                mFullHmiDisplayStatusListenerMock);

        verifyZeroInteractions(mFullHmiDisplaySubscriptionMock);
    }

    /**
     * Verifies that the function unsubscribeFullHmiDisplayStatus() is not called if API processing
     * is stopped
     */
    @Test
    public void unsubscribeFullHmiDisplaySubscriptionLoskedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.unsubscribeFullHmiDisplayStatus(
                mFullHmiDisplayStatusListenerMock);

        verifyZeroInteractions(mFullHmiDisplaySubscriptionMock);
    }

    /**
     * Verifies that function getFullHmiDisplayStatus() calls corresponding method from
     * IFullHmiDisplaySubscription interface
     */
    @Test
    public void getFullHmiDisplayStatusSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setFullHmiDisplaySubscription(
                mFullHmiDisplaySubscriptionMock);
        when(mFullHmiDisplaySubscriptionMock.getFullHmiDisplayStatus()).thenReturn(true);
        boolean result = mInfotainmentStateServiceImpl.getFullHmiDisplayStatus();

        verify(mFullHmiDisplaySubscriptionMock, times(1)).getFullHmiDisplayStatus();
        assertTrue(result);
    }

    /**
     * Verifies that function getFullHmiDisplayStatus() is not called if subscription is not
     * initialized
     */
    @Test
    public void getFullHmiDisplayStatusWhenSubscrioptionIsNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.getFullHmiDisplayStatus();

        verifyZeroInteractions(mFullHmiDisplaySubscriptionMock);
    }

    @Test
    public void setHmiEventReceiverAfterFullHmi() throws RemoteException {
        mInfotainmentStateServiceImpl.readyToDisplayFullHmi();

        mInfotainmentStateServiceImpl.setHmiEventReceiver(mIHmiEventReceiverMock);

        verify(mIHmiEventReceiverMock).readyToDisplayFullHmi();
    }

    @Test
    public void setIHmiEventReceiverAfterFullHmiWithNullReceiver() throws RemoteException {
        mInfotainmentStateServiceImpl.readyToDisplayFullHmi();

        mInfotainmentStateServiceImpl.setHmiEventReceiver(null);

        verifyZeroInteractions(mIHmiEventReceiverMock);
    }

    @Test
    public void subscribeHmiLastModeSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiLastModeReadySubscription(
                mHmiLastModeReadySubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeHmiLastModeReady(mHmiLastModeReadyListenerMock);

        verify(mHmiLastModeReadySubscriptionMock)
                .subscribeHmiLastModeReadyStatus(mHmiLastModeReadyListenerMock);
    }

    @Test
    public void subscribeHmiLastModeNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.subscribeHmiLastModeReady(mHmiLastModeReadyListenerMock);

        verifyZeroInteractions(mHmiLastModeReadySubscriptionMock);
    }

    @Test
    public void subscribeHmiLastModeLockedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.setHmiLastModeReadySubscription(
                mHmiLastModeReadySubscriptionMock);
        mInfotainmentStateServiceImpl.subscribeHmiLastModeReady(mHmiLastModeReadyListenerMock);

        verify(mHmiLastModeReadySubscriptionMock)
                .subscribeHmiLastModeReadyStatusWoNotification(mHmiLastModeReadyListenerMock);
    }

    @Test
    public void unsubscribeHmiLastModeSuccess() throws RemoteException {
        mInfotainmentStateServiceImpl.setHmiLastModeReadySubscription(
                mHmiLastModeReadySubscriptionMock);
        mInfotainmentStateServiceImpl.unsubscribeHmiLastModeReady(mHmiLastModeReadyListenerMock);

        verify(mHmiLastModeReadySubscriptionMock)
                .unsubscribeHmiLastModeReadyStatus(mHmiLastModeReadyListenerMock);
    }

    @Test
    public void unsubscribeHmiLastModeNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.unsubscribeHmiLastModeReady(mHmiLastModeReadyListenerMock);

        verifyZeroInteractions(mHmiLastModeReadySubscriptionMock);
    }

    @Test
    public void unsubscribeHmiLastModeLockedState() throws RemoteException {
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.unsubscribeHmiLastModeReady(mHmiLastModeReadyListenerMock);

        verifyZeroInteractions(mHmiLastModeReadySubscriptionMock);
    }

    @Test
    public void loggingCombinationFeasibilityChanged() throws RemoteException {
        mInfotainmentStateServiceImpl.setLoggingFeasibilityProcessor(
                mLoggingFeasibilityProcessorMock);
        mInfotainmentStateServiceImpl.loggingCombinationFeasibilityChanged(
                ELoggingFeasibilityState.VALID);

        verify(mLoggingFeasibilityProcessorMock, times(1))
                .onLoggingFeasibilityStateChanged(ELoggingFeasibilityState.VALID);
    }

    @Test
    public void loggingCombinationFeasibilityChangedProcessorNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.loggingCombinationFeasibilityChanged(
                ELoggingFeasibilityState.VALID);

        verifyZeroInteractions(mLoggingFeasibilityProcessorMock);
    }

    @Test
    public void setProcessorAfterLoggingCombinationFeasibilityChangedToValid()
            throws RemoteException {
        mInfotainmentStateServiceImpl.loggingCombinationFeasibilityChanged(
                ELoggingFeasibilityState.VALID);

        mInfotainmentStateServiceImpl.setLoggingFeasibilityProcessor(
                mLoggingFeasibilityProcessorMock);
        verify(mLoggingFeasibilityProcessorMock)
                .onLoggingFeasibilityStateChanged(ELoggingFeasibilityState.VALID);
    }

    @Test
    public void setProcessorAfterLoggingCombinationFeasibilityChangedToNotValid()
            throws RemoteException {
        mInfotainmentStateServiceImpl.loggingCombinationFeasibilityChanged(
                ELoggingFeasibilityState.NOT_VALID);

        mInfotainmentStateServiceImpl.setLoggingFeasibilityProcessor(
                mLoggingFeasibilityProcessorMock);
        verifyZeroInteractions(mLoggingFeasibilityProcessorMock);
    }

    @Test(expected = NullPointerException.class)
    public void loggingCombinationFeasibilityProcessorIsNull() throws RemoteException {
        mInfotainmentStateServiceImpl.loggingCombinationFeasibilityChanged(
                ELoggingFeasibilityState.VALID);

        mInfotainmentStateServiceImpl.setLoggingFeasibilityProcessor(null);
    }

    @Test
    public void loggingCombinationFeasibilityChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.setLoggingFeasibilityProcessor(
                mLoggingFeasibilityProcessorMock);
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.loggingCombinationFeasibilityChanged(
                ELoggingFeasibilityState.VALID);

        verifyZeroInteractions(mLoggingFeasibilityProcessorMock);
    }

    @Test
    public void hvacPopupStatusChangedWhenIsmLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.setHvacPopupStatusProcessor(mHvacPopupStatusProcessorMock);
        mInfotainmentStateServiceImpl.lockApiCalls(true);

        mInfotainmentStateServiceImpl.hvacPopupStatusChanged(EHvacPopupStatus.SHOW);

        verifyZeroInteractions(mHvacPopupStatusProcessorMock);
    }

    @Test
    public void hvacPopupStatusChangedWhenProcessorIsNotInitialized() throws RemoteException {
        mInfotainmentStateServiceImpl.hvacPopupStatusChanged(EHvacPopupStatus.SHOW);

        verifyZeroInteractions(mHvacPopupStatusProcessorMock);
    }

    @Test
    public void hvacPopupStatusChangedSuccessCall() throws RemoteException {
        mInfotainmentStateServiceImpl.setHvacPopupStatusProcessor(mHvacPopupStatusProcessorMock);

        mInfotainmentStateServiceImpl.hvacPopupStatusChanged(EHvacPopupStatus.SHOW);

        verify(mHvacPopupStatusProcessorMock, times(1))
                .onHvacPopupStatusChanged(EHvacPopupStatus.SHOW);
    }

    @Test
    public void tbmFotaPopupDisplayStatusChanged() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaPopupStatusProcessor(
                mTbmFotaPopupStatusProcessorMock);
        mInfotainmentStateServiceImpl.tbmFotaPopupDisplayStatusChanged(ETbmFotaPopupStatus.SHOW);

        verify(mTbmFotaPopupStatusProcessorMock, times(1))
                .onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus.SHOW);
    }

    @Test
    public void tbmFotaPopupDisplayStatusChangedProcessorNotInit() throws RemoteException {
        mInfotainmentStateServiceImpl.tbmFotaPopupDisplayStatusChanged(ETbmFotaPopupStatus.SHOW);

        verifyZeroInteractions(mTbmFotaPopupStatusProcessorMock);
    }

    @Test
    public void tbmFotaPopupDisplayStatusChangedApiLocked() throws RemoteException {
        mInfotainmentStateServiceImpl.setTbmFotaPopupStatusProcessor(
                mTbmFotaPopupStatusProcessorMock);
        mInfotainmentStateServiceImpl.lockApiCalls(true);
        mInfotainmentStateServiceImpl.tbmFotaPopupDisplayStatusChanged(ETbmFotaPopupStatus.SHOW);

        verifyZeroInteractions(mTbmFotaPopupStatusProcessorMock);
    }
}
