/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;
import static org.powermock.api.mockito.PowerMockito.when;
import static org.powermock.api.mockito.PowerMockito.whenNew;

import android.content.Context;
import android.widget.RemoteViews;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor.ACallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription.ACallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription.IACallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.PopupServiceNotificator;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription.AudioModeSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription.IAudioModeSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchonsettingreqstate.processor.AutoSwitchOnSettingReqStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription.AvailabilityStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription.IAvailabilityStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.BlackScreenReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.IBlackScreenReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor.ECallErrorStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription.ECallErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription.IECallErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor.ECallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription.ECallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription.IECallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription.EmergencyAudioStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription.IEmergencyAudioStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor.FotaUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription.FotaUpdateStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription.IFotaUpdateStateAccess;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus.FullHmiDisplayStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus.IFullHmiDisplayStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.GeolocationPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.IGeolocationPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor.HmiLastModeReadyProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor.INormalAppServicesStartListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription.HmiLastModeReadySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription.IHmiLastModeReadySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription.ISystemUiWindowsSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription.SystemUiWindowsSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.HvacPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.IHvacPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.ScreenOffInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription.IInfotainmentStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription.InfotainmentStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription.IIsmAvailabilitySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription.IsmAvailabilitySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror.LcdErrorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.ILoggingFeasibilityProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.LoggingFeasibilityProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.melcostartuppropcontrol.IMelcoStartupPropControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.melcostartuppropcontrol.MelcoStartupPropControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.IMotaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.MotaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription.IMotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription.MotaStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor.OtaLockStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription.IOtaLockStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription.OtaLockStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor.PhoneCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption.IPhoneCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption.PhoneCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor.PhoneDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription.IPhoneDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription.PhoneDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription.AbnormalDisplayTempPopupSubscription;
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
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.pwroffconfirm.processor.SystemPowerOffPopupProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription.IRadioOffDelaySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription.RadioOffDelaySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor.RearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption.IRearCameraDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption.RearCameraDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor.SecondAppPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription.ISecondAppPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription.SecondAppPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor.ShutDownTimerRequestStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription.IShutDownTimerRequestStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription.ShutDownTimerRequestStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.SharedPreferencesAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchoffdoor.processor.SwitchOffDoorStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchofftimeout.processor.SwitchOffTimeoutSettingProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.ISystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.SystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription.ISystemStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription.SystemStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription.ISystemStateTransitionFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription.SystemStateTransitionFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription.ISystemStateTransitionSecondAppPopupRequestSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription.SystemStateTransitionSecondAppPopupRequestSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription.ISystemStateTransitionTbmFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription.SystemStateTransitionTbmFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription.ISystemStateTransitionUsbMapUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription.SystemStateTransitionUsbMapUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.ITbmFotaPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.TbmFotaPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription.ITbmFotaPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription.TbmFotaPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.ITbmFotaUpdateStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.TbmFotaUpdateStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription.ITbmFotaUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription.TbmFotaUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor.UsbMapRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription.IUsbMapUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription.UsbMapUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor.VcpuUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription.IVcpuUpdateStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription.VcpuUpdateStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IsmLockProcessorVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.VehiclePowerServiceProcessor;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceErrorListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.logdogservice.LogdogLogRequestManager;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.efw.lib.vehicleconfigservice.VehicleConfigManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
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
@PrepareForTest({
    Builder.class,
    RemoteViews.class,
    PopupServiceNotificator.class,
    ICpuComServiceErrorListener.Stub.class,
    LcdErrorListener.class,
    VehicleConfigManager.class,
    VehiclePowerServiceManager.class,
    LogdogLogRequestManager.class,
    ConnectionManagerAdapter.class,
    ConnectionManagementServiceManager.class,
    ShutDownTimerRequestStatusSubscription.class,
    ECallStatusSubscription.class,
    ACallStatusSubscription.class,
    UsbMapUpdateStatusSubscription.class,
    ECallErrorStatusSubscription.class,
    SystemUiWindowsSubscription.class,
    MotaStatusSubscription.class,
    AbnormalDisplayTempPopupSubscription.class,
    SecondAppPopupStatusSubscription.class,
    TbmFotaUpdateStatusSubscription.class,
    TbmFotaPopupStatusSubscription.class,
    FullHmiDisplayStatusSubscription.class,
    SystemStateTransitionTbmFotaUpdateSubscription.class,
    SystemPowerOffStateSubscription.class,
    SystemStateTransitionFotaUpdateSubscription.class,
    HmiLastModeReadySubscription.class,
    SystemStateTransitionUsbMapUpdateSubscription.class,
    SystemStateTransitionSecondAppPopupRequestSubscription.class,
    RadioOffDelaySubscription.class,
    EmergencyAudioStatusSubscription.class,
    IsmAvailabilitySubscription.class,
    FotaUpdateStateProcessor.class,
    OtaLockStateProcessor.class,
    PhoneDisplayStateProcessor.class,
    LoggingFeasibilityProcessor.class,
    HvacPopupStatusProcessor.class,
    RearCameraDisplayState.class,
    HmiEventProcessor.class,
    SwitchOffDoorStateProcessor.class,
    AutoSwitchOnSettingReqStateProcessor.class,
    ECallStatusProcessor.class,
    ACallStatusProcessor.class,
    IsmLockProcessorVpsListener.class,
    ECallErrorStatusProcessor.class,
    UsbMapRequestProcessor.class,
    GeolocationPopupStatusProcessor.class,
    TbmFotaUpdateStatusProcessor.class,
    TbmFotaPopupStatusProcessor.class,
    MotaStatusProcessor.class,
    SecondAppPopupStatusProcessor.class,
    ShutDownTimerRequestStatusProcessor.class,
    VcpuUpdateStateProcessor.class,
    MelcoStartupPropControl.class,
    HmiLastModeReadyProcessor.class,
    VehiclePowerServiceProcessor.class
})
@SuppressStaticInitializationFor({"com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog"})
public class BuilderTest {
    @Mock private Context mContextMock;
    @Mock private RemoteViews mRemoteViewsMock;
    @Mock private ExtendedServiceManagerAdapter mExtendedServiceManagerAdapterMock;
    @Mock private ConnectionManagerAdapter mConnectionManagerAdapterMock;
    @Mock private CpuComManager mCpuComManagerMock;
    @Mock private PopupManager mPopupManagerMock;
    @Mock private ExternalInputKeyManager mExternalInputKeyManagerMock;
    @Mock private VehiclePowerServiceManager mVehiclePowerServiceManagerMock;
    @Mock private LogdogLogRequestManager mLogdogLogRequestManagerMock;
    @Mock private VehicleConfigManager mVehicleConfigManagerMock;
    @Mock private ConnectionManagementServiceManager mConnectionManagementServiceManagerMock;
    @Mock private CpuCommSubscription mCpuCommSubscriptionMock;
    @Mock private InfotainmentStateSubscription mInfontainmentStateSubscriptionMock;
    @Mock private SystemStateSubscription mSystemStateSubscriptionMock;
    @Mock private AvailabilityStateSubscription mAvailabilityStateSubscriptionMock;
    @Mock private AudioModeSubscription mAudioModeSubscriptionMock;
    @Mock private FotaUpdateStateSubscription mFotaUpdateSubscriptionMock;
    @Mock private VcpuUpdateStateSubscription mVcpuUpdateSubscriptionMock;
    @Mock private OtaLockStateSubscription mOtaLockSubscriptionMock;
    @Mock private PhoneCallStateSubscription mPhoneCallSubscriptionMock;
    @Mock private PhoneDisplayStateSubscription mPhoneDisplaySubscriptionMock;
    @Mock private RearCameraDisplayStateSubscription mRearCameraSubscriptionMock;
    @Mock private SystemPowerOffStateSubscription mSystemPowerOffStateSubscriptionMock;
    @Mock private ECallStatusSubscription mECallStatusSubscriptionMock;
    @Mock private ACallStatusSubscription mACallStatusSubscriptionMock;
    @Mock private ECallErrorStatusSubscription mECallErrorStatusSubscriptionMock;
    @Mock private SystemUiWindowsSubscription mSystemUiWindowsSubscriptionMock;
    @Mock private AbnormalDisplayTempPopupSubscription mAbnormalDisplayTempSubscriptionMock;
    @Mock private SecondAppPopupStatusSubscription mSecondAppPopupStatusSubscriptionMock;

    @Mock
    private ShutDownTimerRequestStatusSubscription mShutDownTimerRequestStatusSubscriptionMock;

    @Mock private UsbMapUpdateStatusSubscription mUsbMapUpdateStatusSubscriptionMock;
    @Mock private TbmFotaUpdateStatusSubscription mTbmFotaUpdateSubscriptionMock;
    @Mock private TbmFotaPopupStatusSubscription mTbmFotaPopupSubscriptionMock;
    @Mock private MotaStatusSubscription mMotaStatusSubscriptionMock;
    @Mock private FullHmiDisplayStatusSubscription mFullHmiDisplayStatusSubscriptionMock;
    @Mock private HmiLastModeReadySubscription mHmiLastModeReadySubscriptionMock;

    @Mock
    private SystemStateTransitionFotaUpdateSubscription
            mSystemStateTransitionFotaUpdateSubscriptionMock;

    @Mock
    private SystemStateTransitionTbmFotaUpdateSubscription
            mSystemStateTransitionTbmFotaUpdateSubscriptionMock;

    @Mock
    private SystemStateTransitionUsbMapUpdateSubscription
            mSystemStateTransitionUsbMapUpdateSubscriptionMock;

    @Mock private RadioOffDelaySubscription mRadioOffDelaySubscriptionMock;
    @Mock private EmergencyAudioStatusSubscription mEmergencyAudioStatusSubscriptionMock;

    @Mock
    private SystemStateTransitionSecondAppPopupRequestSubscription
            mSystemStateTransitionSecondAppPopupRequestSubscriptionMock;

    @Mock IsmAvailabilitySubscription mIsmAvailabilitySubscriptionMock;

    @Mock private FotaUpdateStateProcessor mFotaUpdateStateProcessorMock;
    @Mock private VcpuUpdateStateProcessor mVcpuUpdateStateProcessorMock;
    @Mock private OtaLockStateProcessor mOtaLockStateProcessorMock;
    @Mock private SystemPowerOffPopupProcessor mSystemPowerOffPopupProcessorMock;
    @Mock private PhoneDisplayStateProcessor mPhoneDisplayStateProcessorMock;
    @Mock private PhoneCallStateProcessor mPhoneCallStateProcessorMock;
    @Mock private RearCameraDisplayState mRearCameraDisplayStateProcessorMock;
    @Mock private HmiEventProcessor mHmiEventProcessorMock;
    @Mock private SwitchOffTimeoutSettingProcessor mSwitchOffTimeoutSettingProcessorMock;
    @Mock private SwitchOffDoorStateProcessor mSwitchOffDoorStateProcessorMock;
    @Mock private AutoSwitchOnSettingReqStateProcessor mAutoSwitchOnSettingReqStateProcessorMock;
    @Mock private ECallStatusProcessor mECallStatusProcessorMock;
    @Mock private ECallErrorStatusProcessor mECallErrorStatusProcessorMock;
    @Mock private ACallStatusProcessor mACallStatusProcessorMock;
    @Mock private TbmFotaUpdateStatusProcessor mTbmFotaUpdateStatusProcessorMock;
    @Mock private TbmFotaPopupStatusProcessor mTbmFotaPopupStatusProcessorMock;
    @Mock private MotaStatusProcessor mMotaStatusProcessorMock;
    @Mock private UsbMapRequestProcessor mUsbMapRequestProcessorMock;
    @Mock private GeolocationPopupStatusProcessor mGeolocationPopupStatusProcessorMock;
    @Mock private HvacPopupStatusProcessor mHvacPopupStatusProcessorMock;
    @Mock private LoggingFeasibilityProcessor mLoggingFeasibilityProcessorMock;
    @Mock private SecondAppPopupStatusProcessor mSecondAppPopupStatusProcessorMock;
    @Mock private ShutDownTimerRequestStatusProcessor mShutDownTimerRequestStatusProcessorMock;
    @Mock private IsmLockProcessorVpsListener mIsmLockProcessorVpsListenerMock;
    @Mock private ScreenOffInfotainmentStateProcessor mScreenOffInfotainmentStateProcessorMock;
    @Mock private LcdErrorListener mLcdErrorListenerMock;
    @Mock private BlackScreenReceiver mBlackScreenReceiverMock;
    @Mock private MelcoStartupPropControl mMelcoStartupPropControlMock;
    @Mock private HmiLastModeReadyProcessor mNormalAppServicesStartListenerMock;
    @Mock private VehiclePowerServiceProcessor mVehiclePowerServiceProcessorMock;

    private Builder mBuilder;

    @Before
    public void setUp() throws Exception {
        PowerMockito.mockStatic(MLog.class);
        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(MLog.class));
        PowerMockito.suppress(
                MemberMatcher.everythingDeclaredIn(ICpuComServiceErrorListener.Stub.class));
        whenNew(InfotainmentStateSubscription.class)
                .withNoArguments()
                .thenReturn(mInfontainmentStateSubscriptionMock);
        whenNew(CpuCommSubscription.class).withAnyArguments().thenReturn(mCpuCommSubscriptionMock);
        whenNew(SystemStateSubscription.class)
                .withNoArguments()
                .thenReturn(mSystemStateSubscriptionMock);
        whenNew(AvailabilityStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mAvailabilityStateSubscriptionMock);
        whenNew(AudioModeSubscription.class)
                .withAnyArguments()
                .thenReturn(mAudioModeSubscriptionMock);
        whenNew(FotaUpdateStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mFotaUpdateSubscriptionMock);
        whenNew(VcpuUpdateStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mVcpuUpdateSubscriptionMock);
        whenNew(OtaLockStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mOtaLockSubscriptionMock);
        whenNew(PhoneCallStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mPhoneCallSubscriptionMock);
        whenNew(PhoneDisplayStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mPhoneDisplaySubscriptionMock);
        whenNew(RearCameraDisplayStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mRearCameraSubscriptionMock);
        whenNew(SystemPowerOffStateSubscription.class)
                .withAnyArguments()
                .thenReturn(mSystemPowerOffStateSubscriptionMock);
        whenNew(ECallStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mECallStatusSubscriptionMock);
        whenNew(ACallStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mACallStatusSubscriptionMock);
        whenNew(ECallErrorStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mECallErrorStatusSubscriptionMock);
        whenNew(SystemUiWindowsSubscription.class)
                .withAnyArguments()
                .thenReturn(mSystemUiWindowsSubscriptionMock);
        whenNew(AbnormalDisplayTempPopupSubscription.class)
                .withAnyArguments()
                .thenReturn(mAbnormalDisplayTempSubscriptionMock);
        whenNew(SecondAppPopupStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mSecondAppPopupStatusSubscriptionMock);
        whenNew(ShutDownTimerRequestStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mShutDownTimerRequestStatusSubscriptionMock);
        whenNew(UsbMapUpdateStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mUsbMapUpdateStatusSubscriptionMock);
        whenNew(TbmFotaUpdateStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mTbmFotaUpdateSubscriptionMock);
        whenNew(TbmFotaPopupStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mTbmFotaPopupSubscriptionMock);
        whenNew(MotaStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mMotaStatusSubscriptionMock);
        whenNew(FullHmiDisplayStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mFullHmiDisplayStatusSubscriptionMock);
        whenNew(HmiLastModeReadySubscription.class)
                .withAnyArguments()
                .thenReturn(mHmiLastModeReadySubscriptionMock);
        whenNew(SystemStateTransitionFotaUpdateSubscription.class)
                .withAnyArguments()
                .thenReturn(mSystemStateTransitionFotaUpdateSubscriptionMock);
        whenNew(SystemStateTransitionTbmFotaUpdateSubscription.class)
                .withAnyArguments()
                .thenReturn(mSystemStateTransitionTbmFotaUpdateSubscriptionMock);
        whenNew(SystemStateTransitionUsbMapUpdateSubscription.class)
                .withAnyArguments()
                .thenReturn(mSystemStateTransitionUsbMapUpdateSubscriptionMock);
        whenNew(RadioOffDelaySubscription.class)
                .withAnyArguments()
                .thenReturn(mRadioOffDelaySubscriptionMock);
        whenNew(EmergencyAudioStatusSubscription.class)
                .withAnyArguments()
                .thenReturn(mEmergencyAudioStatusSubscriptionMock);
        whenNew(SystemStateTransitionSecondAppPopupRequestSubscription.class)
                .withAnyArguments()
                .thenReturn(mSystemStateTransitionSecondAppPopupRequestSubscriptionMock);
        whenNew(IsmAvailabilitySubscription.class)
                .withAnyArguments()
                .thenReturn(mIsmAvailabilitySubscriptionMock);
        whenNew(MelcoStartupPropControl.class)
                .withAnyArguments()
                .thenReturn(mMelcoStartupPropControlMock);

        whenNew(ConnectionManagerAdapter.class)
                .withAnyArguments()
                .thenReturn(mConnectionManagerAdapterMock);

        whenNew(FotaUpdateStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mFotaUpdateStateProcessorMock);
        whenNew(VcpuUpdateStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mVcpuUpdateStateProcessorMock);
        whenNew(OtaLockStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mOtaLockStateProcessorMock);
        whenNew(SystemPowerOffPopupProcessor.class)
                .withAnyArguments()
                .thenReturn(mSystemPowerOffPopupProcessorMock);
        whenNew(PhoneDisplayStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mPhoneDisplayStateProcessorMock);
        whenNew(PhoneCallStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mPhoneCallStateProcessorMock);
        whenNew(RearCameraDisplayState.class)
                .withAnyArguments()
                .thenReturn(mRearCameraDisplayStateProcessorMock);
        whenNew(HmiEventProcessor.class).withAnyArguments().thenReturn(mHmiEventProcessorMock);
        whenNew(SwitchOffTimeoutSettingProcessor.class)
                .withAnyArguments()
                .thenReturn(mSwitchOffTimeoutSettingProcessorMock);
        whenNew(SwitchOffDoorStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mSwitchOffDoorStateProcessorMock);
        whenNew(AutoSwitchOnSettingReqStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mAutoSwitchOnSettingReqStateProcessorMock);
        whenNew(ECallStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mECallStatusProcessorMock);
        whenNew(ACallStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mACallStatusProcessorMock);
        whenNew(ECallErrorStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mECallErrorStatusProcessorMock);
        whenNew(IsmLockProcessorVpsListener.class)
                .withAnyArguments()
                .thenReturn(mIsmLockProcessorVpsListenerMock);
        whenNew(ScreenOffInfotainmentStateProcessor.class)
                .withAnyArguments()
                .thenReturn(mScreenOffInfotainmentStateProcessorMock);
        whenNew(TbmFotaUpdateStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mTbmFotaUpdateStatusProcessorMock);
        whenNew(TbmFotaPopupStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mTbmFotaPopupStatusProcessorMock);
        whenNew(MotaStatusProcessor.class).withAnyArguments().thenReturn(mMotaStatusProcessorMock);
        whenNew(UsbMapRequestProcessor.class)
                .withAnyArguments()
                .thenReturn(mUsbMapRequestProcessorMock);
        whenNew(GeolocationPopupStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mGeolocationPopupStatusProcessorMock);
        whenNew(HvacPopupStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mHvacPopupStatusProcessorMock);
        whenNew(LoggingFeasibilityProcessor.class)
                .withAnyArguments()
                .thenReturn(mLoggingFeasibilityProcessorMock);
        whenNew(SecondAppPopupStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mSecondAppPopupStatusProcessorMock);
        whenNew(ShutDownTimerRequestStatusProcessor.class)
                .withAnyArguments()
                .thenReturn(mShutDownTimerRequestStatusProcessorMock);
        whenNew(LcdErrorListener.class).withAnyArguments().thenReturn(mLcdErrorListenerMock);
        whenNew(BlackScreenReceiver.class).withAnyArguments().thenReturn(mBlackScreenReceiverMock);
        whenNew(HmiLastModeReadyProcessor.class)
                .withAnyArguments()
                .thenReturn(mNormalAppServicesStartListenerMock);
        PowerMockito.mockStatic(RemoteViews.class);
        PowerMockito.whenNew(RemoteViews.class).withAnyArguments().thenReturn(mRemoteViewsMock);

        mBuilder = new Builder();
    }

    @Test
    public void getInfotainmentStateSubscriptionTest() {
        final IInfotainmentStateSubscription subscription =
                mBuilder.getInfotainmentStateSubscription();
        assertEquals(subscription, mInfontainmentStateSubscriptionMock);
    }

    @Test
    public void getSystemStateSubscription() {
        final ISystemStateSubscription subscription = mBuilder.getSystemStateSubscription();
        assertEquals(subscription, mSystemStateSubscriptionMock);
    }

    @Test
    public void getAvailabilityStateSubscription() {
        final IAvailabilityStateSubscription subscription =
                mBuilder.getAvailabilityStateSubscription();
        assertEquals(subscription, mAvailabilityStateSubscriptionMock);
    }

    @Test
    public void getAudioModeSubscription() {
        final IAudioModeSubscription subscription = mBuilder.getAudioModeSubscription();
        assertEquals(subscription, mAudioModeSubscriptionMock);
    }

    @Test
    public void getFotaUpdateSubscription() {
        final IFotaUpdateStateAccess subscription = mBuilder.getFotaUpdateSubscription();
        assertEquals(subscription, mFotaUpdateSubscriptionMock);
    }

    @Test
    public void getVcpuUpdateSubscription() {
        final IVcpuUpdateStateSubscription subscription = mBuilder.getVcpuUpdateSubscription();
        assertEquals(subscription, mVcpuUpdateSubscriptionMock);
    }

    @Test
    public void getOtaLockSubscription() {
        final IOtaLockStateSubscription subscription = mBuilder.getOtaLockSubscription();
        assertEquals(subscription, mOtaLockSubscriptionMock);
    }

    @Test
    public void getPhoneCallSubscription() {
        final IPhoneCallStateSubscription subscription = mBuilder.getPhoneCallSubscription();
        assertEquals(subscription, mPhoneCallSubscriptionMock);
    }

    @Test
    public void getPhoneDisplaySubscription() {
        final IPhoneDisplayStateSubscription subscription = mBuilder.getPhoneDisplaySubscription();
        assertEquals(subscription, mPhoneDisplaySubscriptionMock);
    }

    @Test
    public void getRearCameraSubscription() {
        final IRearCameraDisplayStateSubscription subscription =
                mBuilder.getRearCameraSubscription();
        assertEquals(subscription, mRearCameraSubscriptionMock);
    }

    @Test
    public void getSystemPowerOffStateSubscription() {
        final ISystemPowerOffStateSubscription subscription =
                mBuilder.getSystemPowerOffStateSubscription();
        assertEquals(subscription, mSystemPowerOffStateSubscriptionMock);
    }

    @Test
    public void getECallStatusSubscription() {
        final IECallStatusSubscription subscription = mBuilder.getECallStatusSubscription();
        assertEquals(subscription, mECallStatusSubscriptionMock);
    }

    @Test
    public void getACallStatusSubscription() {
        final IACallStatusSubscription subscription = mBuilder.getACallStatusSubscription();
        assertEquals(subscription, mACallStatusSubscriptionMock);
    }

    @Test
    public void getSystemUiWindowsSubscription() {
        final ISystemUiWindowsSubscription subscription = mBuilder.getSystemUiWindowsSubscription();
        assertEquals(subscription, mSystemUiWindowsSubscriptionMock);
    }

    @Test
    public void getAbnormalDisplayTemSubscription() {
        final IAbnormalDisplayTempPopupSubscription subscription =
                mBuilder.getAbnormalDisplayTemSubscription();
        assertEquals(subscription, mAbnormalDisplayTempSubscriptionMock);
    }

    @Test
    public void getECallErrorStatusSubscription() {
        final IECallErrorStatusSubscription subscription =
                mBuilder.getECallErrorStatusSubscription();
        assertEquals(subscription, mECallErrorStatusSubscriptionMock);
    }

    @Test
    public void getSecondAppPopupStatusSubscription() {
        final ISecondAppPopupStatusSubscription subscription =
                mBuilder.getSecondAppPopupStatusSubscription();
        assertEquals(subscription, mSecondAppPopupStatusSubscriptionMock);
    }

    @Test
    public void getShutDownTimerRequestStatusSubscription() {
        final IShutDownTimerRequestStatusSubscription subscription =
                mBuilder.getShutDownTimerRequestStatusSubscription();
        assertEquals(subscription, mShutDownTimerRequestStatusSubscriptionMock);
    }

    @Test
    public void getUsbMapUpdateStatusSubscription() {
        final IUsbMapUpdateStatusSubscription subscription =
                mBuilder.getUsbMapUpdateStatusSubscription();
        assertEquals(subscription, mUsbMapUpdateStatusSubscriptionMock);
    }

    @Test
    public void getTbmFotaUpdateStatusSubscription() {
        final ITbmFotaUpdateStatusSubscription subscription =
                mBuilder.getTbmFotaUpdateStatusSubscription();
        assertEquals(subscription, mTbmFotaUpdateSubscriptionMock);
    }

    @Test
    public void getTbmFotaPopupStatusSubscription() {
        final ITbmFotaPopupStatusSubscription subscription =
                mBuilder.getTbmFotaPopupStatusSubscription();
        assertEquals(subscription, mTbmFotaPopupSubscriptionMock);
    }

    @Test
    public void getMotaUpdateSubscription() {
        final IMotaUpdateSubscription subscription = mBuilder.getMotaUpdateSubscription();
        assertEquals(subscription, mMotaStatusSubscriptionMock);
    }

    @Test
    public void getFullHmiDisplayStatusSubscription() {
        final IFullHmiDisplayStatusSubscription subscription =
                mBuilder.getFullHmiDisplayStatusSubscription();
        assertEquals(subscription, mFullHmiDisplayStatusSubscriptionMock);
    }

    @Test
    public void getSystemStateTransitionFotaUpdateSubscription() {
        final ISystemStateTransitionFotaUpdateSubscription subscription =
                mBuilder.getSystemStateTransitionFotaUpdateSubscription();
        assertEquals(subscription, mSystemStateTransitionFotaUpdateSubscriptionMock);
    }

    @Test
    public void getSystemStateTransitionTbmFotaUpdateSubscription() {
        final ISystemStateTransitionTbmFotaUpdateSubscription subscription =
                mBuilder.getSystemStateTransitionTbmFotaUpdateSubscription();
        assertEquals(subscription, mSystemStateTransitionTbmFotaUpdateSubscriptionMock);
    }

    @Test
    public void getSystemStateTransitionUsbMapUpdateSubscription() {
        final ISystemStateTransitionUsbMapUpdateSubscription subscription =
                mBuilder.getSystemStateTransitionUsbMapUpdateSubscription();
        assertEquals(subscription, mSystemStateTransitionUsbMapUpdateSubscriptionMock);
    }

    @Test
    public void getHmiLastModeReadySubscription() {
        final IHmiLastModeReadySubscription subscription =
                mBuilder.getHmiLastModeReadySubscription();
        assertEquals(subscription, mHmiLastModeReadySubscriptionMock);
    }

    @Test
    public void getRadioOffDelaySubscription() {
        final IRadioOffDelaySubscription subscription = mBuilder.getRadioOffDelaySubscription();
        assertEquals(subscription, mRadioOffDelaySubscriptionMock);
    }

    @Test
    public void getEmergencyAudioSubscription() {
        final IEmergencyAudioStatusSubscription subscription =
                mBuilder.getEmergencyAudioSubscription();
        assertEquals(subscription, mEmergencyAudioStatusSubscriptionMock);
    }

    @Test
    public void getSystemStateTransitionSecondAppPopupRequestSubscription() {
        final ISystemStateTransitionSecondAppPopupRequestSubscription subscription =
                mBuilder.getSystemStateTransitionSecondAppPopupRequestSubscription();
        assertEquals(subscription, mSystemStateTransitionSecondAppPopupRequestSubscriptionMock);
    }

    @Test
    public void getIsmAvailabilitySubscription() {
        final IIsmAvailabilitySubscription subscription = mBuilder.getIsmAvailabilitySubscription();
        assertEquals(subscription, mIsmAvailabilitySubscriptionMock);
    }

    @Test
    public void getMelcoStartupPropControl() {
        build();

        final IMelcoStartupPropControl startupPropControl = mBuilder.getMelcoStartupPropControl();
        assertEquals(startupPropControl, mMelcoStartupPropControlMock);
    }

    @Test
    public void setConnectionManagerServiceManager() {
        build();

        mBuilder.setConnectionManagerServiceManager(mConnectionManagementServiceManagerMock);
        verify(mConnectionManagerAdapterMock)
                .setConnectionManager(mConnectionManagementServiceManagerMock);
    }

    @Test
    public void getIsmLockProcessorVpsListener() {
        build();
        final IsmLockProcessorVpsListener processor = mBuilder.getIsmLockProcessorVpsListener();
        assertEquals(processor, mIsmLockProcessorVpsListenerMock);
    }

    @Test
    public void getDeviceMirroringRunningStateProcessor() {
        build();
        final IDeviceMirroringRunningStateProcessor processor =
                mBuilder.getDeviceMirroringRunningStateProcessor();
        assertEquals(processor, mScreenOffInfotainmentStateProcessorMock);
    }

    @Test
    public void getFotaUpdateStateProcessor() {
        build();
        final IFotaUpdateStateProcessor processor = mBuilder.getFotaUpdateStateProcessor();
        assertEquals(processor, mFotaUpdateStateProcessorMock);
    }

    @Test
    public void getVcpuUpdateStateProcessor() {
        build();
        final IVcpuUpdateStateProcessor processor = mBuilder.getVcpuUpdateStateProcessor();
        assertEquals(processor, mVcpuUpdateStateProcessorMock);
    }

    @Test
    public void getOtaLockStateProcessor() {
        build();
        final IOtaLockStateProcessor processor = mBuilder.getOtaLockStateProcessor();
        assertEquals(processor, mOtaLockStateProcessorMock);
    }

    @Test
    public void getPhoneDisplayStateProcessor() {
        build();
        final IPhoneDisplayStateProcessor processor = mBuilder.getPhoneDisplayStateProcessor();
        assertEquals(processor, mPhoneDisplayStateProcessorMock);
    }

    @Test
    public void getPhoneCallStateProcessor() {
        build();
        final IPhoneCallStateProcessor processor = mBuilder.getPhoneCallStateProcessor();
        assertEquals(processor, mPhoneCallStateProcessorMock);
    }

    @Test
    public void getSystemPowerOffPopupProcessor() {
        build();
        final ISystemPowerOffPopupProcessor processor = mBuilder.getmSystemPowerOffPopupProcessor();
        assertEquals(processor, mSystemPowerOffPopupProcessorMock);
    }

    @Test
    public void getRearCameraDisplayStateProcessor() {
        build();
        final IRearCameraDisplayStateProcessor processor =
                mBuilder.getRearCameraDisplayStateProcessor();
        assertEquals(processor, mRearCameraDisplayStateProcessorMock);
    }

    @Test
    public void getHmiEventReceiver() {
        build();
        final IHmiEventReceiver processor = mBuilder.getHmiEventReceiver();
        assertEquals(processor, mHmiEventProcessorMock);
    }

    @Test
    public void getAutoSwitchOnSettingReqStateProcessor() {
        build();
        final IAutoSwitchOnSettingReqStateProcessor processor =
                mBuilder.getAutoSwitchOnSettingReqStateProcessor();
        assertEquals(processor, mAutoSwitchOnSettingReqStateProcessorMock);
    }

    @Test
    public void getSwitchOffDoorStateProcessor() {
        build();
        final ISwitchOffDoorStateProcessor processor = mBuilder.getSwitchOffDoorStateProcessor();
        assertEquals(processor, mSwitchOffDoorStateProcessorMock);
    }

    @Test
    public void getSwitchOffTimeoutSettingProcessor() {
        build();
        final ISwitchOffTimeoutSettingProcessor processor =
                mBuilder.getSwitchOffTimeoutSettingProcessor();
        assertEquals(processor, mSwitchOffTimeoutSettingProcessorMock);
    }

    @Test
    public void getECallStatusProcessor() {
        build();
        final IECallStatusProcessor processor = mBuilder.getECallStatusProcessor();
        assertEquals(processor, mECallStatusProcessorMock);
    }

    @Test
    public void getECallErrorStatusProcessor() {
        build();
        final IECallErrorStatusProcessor processor = mBuilder.getECallErrorStatusProcessor();
        assertEquals(processor, mECallErrorStatusProcessorMock);
    }

    @Test
    public void getACallStatusProcessor() {
        build();
        final IACallStatusProcessor processor = mBuilder.getACallStatusProcessor();
        assertEquals(processor, mACallStatusProcessorMock);
    }

    @Test
    public void getTbmFotaUpdateProcessor() {
        build();
        final ITbmFotaUpdateStatusProcessor processor = mBuilder.getTbmFotaUpdateProcessor();
        assertEquals(processor, mTbmFotaUpdateStatusProcessorMock);
    }

    @Test
    public void getTbmFotaPopupStatusProcessor() {
        build();
        final ITbmFotaPopupStatusProcessor processor = mBuilder.getTbmFotaPopupStatusProcessor();
        assertEquals(processor, mTbmFotaPopupStatusProcessorMock);
    }

    @Test
    public void getLcdErrorListener() {
        build();
        final LcdErrorListener processor = mBuilder.getLcdErrorListener();
        assertEquals(processor, mLcdErrorListenerMock);
    }

    @Test
    public void getBlackScreenReceiver() {
        build();
        final IBlackScreenReceiver processor = mBuilder.getBlackScreenReceiver();
        assertEquals(processor, mBlackScreenReceiverMock);
    }

    @Test
    public void getSecondAppPopupStatusProcessor() {
        build();
        final ISecondAppPopupStatusProcessor processor =
                mBuilder.getSecondAppPopupStatusProcessor();
        assertEquals(processor, mSecondAppPopupStatusProcessorMock);
    }

    @Test
    public void getShutDownTimerRequestStatusProcessor() {
        build();
        final IShutDownTimerRequestProcessor processor =
                mBuilder.getShutDownTimerRequestSatusProcessor();
        assertEquals(processor, mShutDownTimerRequestStatusProcessorMock);
    }

    @Test
    public void getMotaStatusProcessor() {
        build();
        final IMotaStatusProcessor processor = mBuilder.getMotaStatusProcessor();
        assertEquals(processor, mMotaStatusProcessorMock);
    }

    @Test
    public void getUsbMapStatusRequestProcessor() {
        build();
        final IUsbMapStatusRequestProcessor processor = mBuilder.getUsbMapStatusRequestProcessor();
        assertEquals(processor, mUsbMapRequestProcessorMock);
    }

    @Test
    public void getGeolocationPopupStatusProcessor() {
        build();
        final IGeolocationPopupStatusProcessor processor =
                mBuilder.getGeolocationPopupStatusProcessor();
        assertEquals(processor, mGeolocationPopupStatusProcessorMock);
    }

    @Test
    public void getLoggingFeasibilityProcessor() {
        build();
        final ILoggingFeasibilityProcessor processor = mBuilder.getLoggingFeasibilityProcessor();
        assertEquals(processor, mLoggingFeasibilityProcessorMock);
    }

    @Test
    public void getHvacPopupStatusProcessor() {
        build();
        final IHvacPopupStatusProcessor processor = mBuilder.getHvacPopupStatusProcessor();
        assertEquals(processor, mHvacPopupStatusProcessorMock);
    }

    @Test
    public void getNormalAppServicesStartListener() {
        build();
        final INormalAppServicesStartListener listener =
                mBuilder.getNormalAppServicesStartListener();
        assertEquals(listener, mNormalAppServicesStartListenerMock);
    }

    @Test
    public void getCpuCommSubscription() {
        build();
        final CpuCommSubscription subscription = mBuilder.getCpuCommSubscription();
        assertEquals(subscription, mCpuCommSubscriptionMock);
    }

    @Test
    public void subscribeToVps() throws Exception {
        whenNew(VehiclePowerServiceProcessor.class)
                .withAnyArguments()
                .thenReturn(mVehiclePowerServiceProcessorMock);
        build();
        mBuilder.subscribeToVps();
        verify(mVehiclePowerServiceProcessorMock).subscribeToVehiclePowerService();
    }

    private void build() {
        when(mExtendedServiceManagerAdapterMock.getCpuComManager()).thenReturn(mCpuComManagerMock);
        when(mExtendedServiceManagerAdapterMock.getPopupManager()).thenReturn(mPopupManagerMock);
        when(mExtendedServiceManagerAdapterMock.getVehicleConfigManager())
                .thenReturn(mVehicleConfigManagerMock);
        when(mExtendedServiceManagerAdapterMock.getExternalInputKeyManager())
                .thenReturn(mExternalInputKeyManagerMock);
        when(mExtendedServiceManagerAdapterMock.getVehiclePowerServiceManager())
                .thenReturn(mVehiclePowerServiceManagerMock);
        when(mExtendedServiceManagerAdapterMock.getLogdogLogRequestManager())
                .thenReturn(mLogdogLogRequestManagerMock);

        PowerMockito.suppress(MemberMatcher.everythingDeclaredIn(SharedPreferencesAdapter.class));

        mBuilder.setExtendedServiceManagerAdapter(mExtendedServiceManagerAdapterMock);
        mBuilder.build(mContextMock);
    }
}
