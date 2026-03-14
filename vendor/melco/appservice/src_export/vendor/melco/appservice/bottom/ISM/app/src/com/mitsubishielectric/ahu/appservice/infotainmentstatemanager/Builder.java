/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_FW_SERVICE_REBOOT_ACTION_INTENT;

import android.content.Context;
import android.content.IntentFilter;
import android.os.RemoteCallbackList;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.abnormalstatus.processor.AbnormalStatusNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.abnormalstatus.processor.AbnormalStatusPopupControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor.ACallStatusCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor.ACallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.processor.IACallStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription.ACallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription.IACallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ConnectionManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.ILogSnapshotWriter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.LogDogSnapshotAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.PopupServiceNotificator;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.adapters.VehicleConfigAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.AntithefProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.AntitheftNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.AntitheftService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.AntitheftUserNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.IAntitheftProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.IAntitheftUserProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheftControl.AntitheftControlProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.processor.AudioModeProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription.AudioModeSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.audio.subscription.IAudioModeSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.autoswitchonsettingreqstate.processor.AutoSwitchOnSettingReqStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.PhoneDisplayHandler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.processor.AvailabilityTypeProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription.AvailabilityStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.availability.subscription.IAvailabilityStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.BlackScreenReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.IBlackScreenProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.blackscreen.IBlackScreenReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonfinish.HuStatusRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.BootDaemonStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.bootdaemonstatus.EarlySequenceVpsNotificator;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuComAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuComServiceErrorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommandFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom.CpuCommandHandler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.DoorStatusControlProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.DoorStatusNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.IDoorStatusNotificationProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor.ECallErrorStatusCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor.ECallErrorStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor.IECallErrorStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription.ECallErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription.IECallErrorStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor.ECallStatusCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor.ECallStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.processor.IECallStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription.ECallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription.IECallStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.processor.EmergencyAudioStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription.EmergencyAudioStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.emergencyaudiostatus.subscription.IEmergencyAudioStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter.CpuComResubscribeManager;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.esmadapter.ExtendedServiceManagerAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey.EikScreenOffNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.externalinputkey.ExternalInputKeyBuilder;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.processor.FotaUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fotaupdatestate.subscription.FotaUpdateStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus.FullHmiDisplayStatusController;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus.FullHmiDisplayStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.fullhmidisplaystatus.IFullHmiDisplayStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.GeolocationPopupStatusCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.GeolocationPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.IGeolocationPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.IGeolocationPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.AntitheftBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ECallErrorBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.EmergencyBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.GeolocationPopupBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.HmiBlackScreenController;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.HmiBlackScreenDecorator;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.ResumeSplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.SplashBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.TbmFotaPopupBlackScreenDisabler;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.IHmiEventListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor.HmiLastModeReadyProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.processor.INormalAppServicesStartListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription.HmiLastModeReadySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmilastmodeready.subscription.IHmiLastModeReadySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.HmiDisplayModeController;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.processor.HmiModeCommandSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription.ISystemUiWindowsSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmimodecontrol.subscription.SystemUiWindowsSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hustatusreply.HuStatusReplyProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.HvacPopupStatusCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.HvacPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.IHvacPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hvacpopup.IHvacPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IIgnitionCounter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.IgnitionCounter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ignition.storage.IIgnitionCountStorage;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.AntitheftInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.EmergencyInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.InfotainmentStateVcpuInputProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.LoadShedInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.MmiOffInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.OtaLockInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.RearViewCameraInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.ScreenOffInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.SplashScreenInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.VcpuUpdateInfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.processor.InfotainmentStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription.IInfotainmentStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription.InfotainmentStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ismavailability.subscription.IsmAvailabilitySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror.LcdErrorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror.LcdErrorLogger;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.lcderror.LcdErrorProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loadshedwirelesscontrol.LoadShedWirelessControlProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loadshedwirelesscontrol.WirelessForceOffModeControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.ILocationControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.LocationControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.LocationControlRetryDecorator;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.locationcontrol.storage.ILocationConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.ILoggingFeasibilityProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.ILoggingFeasibilityProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.loggingfeasibility.processor.LoggingFeasibilityProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.manualreset.TimerLogsAcquisitionAtManualReset;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.melcostartuppropcontrol.IMelcoStartupPropControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.melcostartuppropcontrol.MelcoStartupPropControl;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.IMotaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.IMotaStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.processor.MotaStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription.IMotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription.MotaStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.motastatus.subscription.MotaUpdateStatusSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor.IOtaLockStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor.OtaLockStateCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor.OtaLockStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.processor.OtaLockStateSaver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.storage.IOtaLockConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.otalockstate.subscription.OtaLockStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor.PhoneCallStateNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.processor.PhoneCallStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonecall.subsciption.PhoneCallStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.processor.PhoneDisplayStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription.PhoneDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription.AbnormalDisplayTempPopupSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription.IAbnormalDisplayTempPopupSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.IPowerKeyPressEventListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.PowerKeyPressEventProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IDeviceMirroringRunningStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IHmiEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISecondAppPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IShutDownTimerRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionBlockProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IUsbMapStatusRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.pwroffconfirm.processor.SystemPowerOffPopupProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.processor.RadioOffDelayProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription.IRadioOffDelaySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.radiooffdelay.subscription.RadioOffDelaySubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.processor.RearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.rearcamera.subsciption.RearCameraDisplayStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.AbnormalStatusNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.AntitheftStateReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.AntitheftUserNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.AudioModeNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.BtAndWifiNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.DoorStatusNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.EmergencyAudioStatusNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.HuStatusReplyReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.InfotainmentStateReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.InteractionStatusNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.LoadShedReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.NormalStatusNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.PhoneCallNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.PowerKeyPressEventReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.RadioOffDelayReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.RearCameraStateReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.ShutdownAnimationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.SystemStateNewReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.SystemStateTransitionBlockReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.SystemStateTransitionFotaUpdateReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.SystemStateTransitionSecondAppPopupRequestReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.SystemStateTransitionTbmFotaUpdateReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.SystemStateTransitionUsbMapUpdateReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.UserNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.VcpuActivationTypeReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.restart.FwServiceRestartBroadcastReceiver;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor.ISecondAppPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor.SecondAppPopupStatusCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.processor.SecondAppPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription.ISecondAppPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.secondapppopupstatus.subscription.SecondAppPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot.SelfRebootProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot.SelfRebootSystemStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.selfreboot.SystemUptimeProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdownanimation.ShutdownAnimationController;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdownanimation.ShutdownAnimationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor.IShutDownTimerRequestStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor.ShutDownTimerRequestStatusCpuComSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.processor.ShutDownTimerRequestStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription.IShutDownTimerRequestStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.shutdowntimer.subscription.ShutDownTimerRequestStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.splashscreencontrol.SplashscreenControlProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.startuppopuprestriction.PopupRestrictionControlProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmFsmContext;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmStateFactory;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmStateFactoryConfig;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.IsmStateMachine;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.SingleThreadExecutor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.statemachine.states.WaitLkFinish;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.IPersistentStorage;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.IgnitionCountStorage;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.LocationConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.OtaLockConfigProvider;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.storage.SharedPreferencesAdapter;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchoffdoor.processor.SwitchOffDoorStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.switchofftimeout.processor.SwitchOffTimeoutSettingProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor.ISystemStateTransitionBlockProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.processor.SystemStateTransitionBlockProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.ISystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription.SystemPowerOffStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.SystemStateNotificationProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription.ISystemStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription.SystemStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.processor.SystemStateTransitionFotaUpdateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription.ISystemStateTransitionFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription.SystemStateTransitionFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.processor.SystemStateTransitionSecondAppPopupRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription.ISystemStateTransitionSecondAppPopupRequestSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription.SystemStateTransitionSecondAppPopupRequestSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.processor.SystemStateTransitionTbmFotaUpdateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription.ISystemStateTransitionTbmFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription.SystemStateTransitionTbmFotaUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.processor.SystemStateTransitionUsbMapUpdateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription.ISystemStateTransitionUsbMapUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription.SystemStateTransitionUsbMapUpdateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.ITbmFotaPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.ITbmFotaPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.TbmFotaPopupStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.TbmFotaPopupStatusSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription.ITbmFotaPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.subscription.TbmFotaPopupStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.ITbmFotaUpdateStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.ITbmFotaUpdateStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.processor.TbmFotaUpdateStatusProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription.ITbmFotaUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription.TbmFotaUpdateStatusSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotaupdate.subscription.TbmFotaUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor.IUsbMapRequestStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor.UsbMapRequestProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription.IUsbMapUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription.UsbMapUpdateStatusSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription.UsbMapUpdateStatusSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.IVcpuActivationTypeUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.VcpuActivationTypeNotifier;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.VcpuActivationTypeProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.VcpuActivationTypeRequestSender;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuactivationtype.VcpuActivationTypeUpdateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor.IVcpuUpdateStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.processor.VcpuUpdateStateProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vcpuupdatestate.subscription.VcpuUpdateStateSubscription;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IVehiclePowerServiceStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IgnitionControlVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.InteractionStatusSubscriber;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.IsmLockProcessorVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.LocationControlVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.OtaLockProcessorVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.SelfRebootProcessorVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.ShutdownCancelCompletionVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.VehiclePowerServiceProcessor;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.vps.VpsManagerControlVpsListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.PblDecorator;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.StateInitializer;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.WirelessContext;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.wireless.WirelessStateMachine;
import com.mitsubishielectric.ahu.efw.lib.cms.ConnectionManagementServiceManager;
import com.mitsubishielectric.ahu.efw.lib.vehiclepwrmgr.VehiclePowerServiceManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Builder {
    private static final int INTERACTION_SUBSCRIPTION_COMMAND = 0x8580;
    private static final int INTERACTION_REQUEST_COMMAND = 0;
    private static final int ABNORMAL_STATUS_SUBSCRIPTION_COMMAND = 0x8584;
    private static final int NORMAL_STATUS_SUBSCRIPTION_COMMAND = 0x8585;
    private static final int ABNORMAL_STATUS_REQUEST_COMMAND = 0;
    private static final int PHONE_CALL_STATUS_SUBSCRIPTION_COMMAND = 0x8590;
    private static final int PHONE_CALL_STATUS_REQUEST_COMMAND = 0;
    private static final int SYSTEM_STATE_BLOCK_SUBSCRIPTION_COMMAND = 0x8592;
    private static final int SYSTEM_STATE_BLOCK_REQUEST_COMMAND = 0;
    private static final int HU_STATUS_REPLY_SUBSCRIPTION_COMMAND = 0x8586;
    private static final int HU_STATUS_REPLY_REQUEST_COMMAND = 0;
    private static final int ENGINEERING_MODE_SUBSCRIPTION_COMMAND = 0xD381;
    private static final int ENGINEERING_MODE_REQUEST_COMMAND = 0;
    private static final int DISPLAY_SHUTDOWN_ANIMATION_COMMAND = 0x710B;
    private static final int DISPLAY_SHUTDOWN_ANIMATION_REQUEST_COMMAND = 0;
    private static final int CANCEL_SHUTDOWN_ANIMATION_COMMAND = 0x710C;
    private static final int CANCEL_SHUTDOWN_ANIMATION_REQUEST_COMMAND = 0;
    private static final int DOOR_STATUS_SUBSCRIPTION_COMMAND = 0xF98C;
    private static final int DOOR_STATUS_REQUEST_COMMAND = 0;
    private static final int EMERGENCY_AUDIO_STATUS_SUBSCRIPTION_COMMAND = 0x8590;
    private static final int EMERGENCY_AUDIO_STATUS_REQUEST_COMMAND = 0;
    private static final int POWER_KEY_PRESS_EVENT_COMMAND = 0x1180;
    private static final int POWER_KEY_PRESS_EVENT_REQUEST_COMMAND = 0;

    private EikScreenOffNotificationReceiver mEikScreenOffNotificationReceiver;
    private ExternalInputKeyBuilder mExternalInputKeyBuilder;

    /**
     * ************************************************ Subscriptions (7)
     * ************************************************
     */
    private InfotainmentStateSubscription mInfontainmentStateSubscription =
            new InfotainmentStateSubscription();

    private SystemStateSubscription mSystemStateSubscription = new SystemStateSubscription();
    private AvailabilityStateSubscription mAvailabilityStateSubscription =
            new AvailabilityStateSubscription(new RemoteCallbackList<>());
    private AudioModeSubscription mAudioModeSubscription = new AudioModeSubscription();

    private RadioOffDelaySubscription mRadioOffDelaySubscription =
            new RadioOffDelaySubscription(new RemoteCallbackList<>());
    private FotaUpdateStateSubscription mFotaUpdateSubscription =
            new FotaUpdateStateSubscription(new RemoteCallbackList<>());
    private VcpuUpdateStateSubscription mVcpuUpdateSubscription =
            new VcpuUpdateStateSubscription(new RemoteCallbackList<>());
    private OtaLockStateSubscription mOtaLockSubscription =
            new OtaLockStateSubscription(new RemoteCallbackList<>());
    private PhoneCallStateSubscription mPhoneCallSubscription =
            new PhoneCallStateSubscription(new RemoteCallbackList<>());
    private PhoneDisplayStateSubscription mPhoneDisplaySubscription =
            new PhoneDisplayStateSubscription(new RemoteCallbackList<>());
    private RearCameraDisplayStateSubscription mRearCameraSubscription =
            new RearCameraDisplayStateSubscription(new RemoteCallbackList<>());
    private ISystemPowerOffStateSubscription mSystemPowerOffStateSubscription =
            new SystemPowerOffStateSubscription(new RemoteCallbackList<>());
    private ECallStatusSubscription mECallStatusSubscription =
            new ECallStatusSubscription(new RemoteCallbackList<>());
    private ACallStatusSubscription mACallStatusSubscription =
            new ACallStatusSubscription(new RemoteCallbackList<>());
    private ECallErrorStatusSubscription mECallErrorStatusSubscription =
            new ECallErrorStatusSubscription(new RemoteCallbackList<>());
    private SystemUiWindowsSubscription mSystemUiWindowsSubscription =
            new SystemUiWindowsSubscription(new RemoteCallbackList<>());
    private AbnormalDisplayTempPopupSubscription mAbnormalDisplayTempSubscription =
            new AbnormalDisplayTempPopupSubscription(new RemoteCallbackList<>());
    private SecondAppPopupStatusSubscription mSecondAppPopupStatusSubscription =
            new SecondAppPopupStatusSubscription(new RemoteCallbackList<>());
    private ShutDownTimerRequestStatusSubscription mShutDownTimerRequestStatusSubscription =
            new ShutDownTimerRequestStatusSubscription(new RemoteCallbackList<>());
    private UsbMapUpdateStatusSubscription mUsbMapUpdateStatusSubscription =
            new UsbMapUpdateStatusSubscription(new RemoteCallbackList<>());
    private TbmFotaUpdateStatusSubscription mTbmFotaUpdateSubscription =
            new TbmFotaUpdateStatusSubscription(new RemoteCallbackList<>());
    private TbmFotaPopupStatusSubscription mTbmFotaPopupSubscription =
            new TbmFotaPopupStatusSubscription(new RemoteCallbackList<>());
    private MotaStatusSubscription mMotaStatusSubscription =
            new MotaStatusSubscription(new RemoteCallbackList<>());
    private FullHmiDisplayStatusSubscription mFullHmiDisplayStatusSubscription =
            new FullHmiDisplayStatusSubscription(new RemoteCallbackList<>());
    private TbmFotaUpdateStatusSender mTbmFotaUpdateStatusSender;
    private TbmFotaPopupStatusSender mTbmFotaPopupStatusSender;
    private UsbMapUpdateStatusSender mUsbMapUpdateStatusSender;
    private MotaUpdateStatusSender mMotaUpdateStatusSender;
    private HmiLastModeReadySubscription mHmiLastModeReadySubscription =
            new HmiLastModeReadySubscription(new RemoteCallbackList<>());
    private SystemStateTransitionFotaUpdateSubscription
            mSystemStateTransitionFotaUpdateSubscription =
                    new SystemStateTransitionFotaUpdateSubscription(new RemoteCallbackList<>());
    private SystemStateTransitionTbmFotaUpdateSubscription
            mSystemStateTransitionTbmFotaUpdateSubscription =
                    new SystemStateTransitionTbmFotaUpdateSubscription(new RemoteCallbackList<>());
    private SystemStateTransitionUsbMapUpdateSubscription
            mSystemStateTransitionUsbMapUpdateSubscription =
                    new SystemStateTransitionUsbMapUpdateSubscription(new RemoteCallbackList<>());
    private EmergencyAudioStatusSubscription mEmergencyAudioStatusSubscription =
            new EmergencyAudioStatusSubscription(new RemoteCallbackList<>());
    private SystemStateTransitionSecondAppPopupRequestSubscription
            mSystemStateTransitionSecondAppPopupRequestSubscription =
                    new SystemStateTransitionSecondAppPopupRequestSubscription(
                            new RemoteCallbackList<>());
    private IsmAvailabilitySubscription mIsmAvailabilitySubscription =
            new IsmAvailabilitySubscription(new RemoteCallbackList<>());

    private PhoneDisplayHandler mPhoneDisplayHandler;

    public IsmAvailabilitySubscription getIsmAvailabilitySubscription() {
        return mIsmAvailabilitySubscription;
    }

    public IInfotainmentStateSubscription getInfotainmentStateSubscription() {
        return mInfontainmentStateSubscription;
    }

    public ISystemStateSubscription getSystemStateSubscription() {
        return mSystemStateSubscription;
    }

    public IAvailabilityStateSubscription getAvailabilityStateSubscription() {
        return mAvailabilityStateSubscription;
    }

    public IAudioModeSubscription getAudioModeSubscription() {
        return mAudioModeSubscription;
    }

    public IRadioOffDelaySubscription getRadioOffDelaySubscription() {
        return mRadioOffDelaySubscription;
    }

    public IDeviceMirroringRunningStateProcessor getDeviceMirroringRunningStateProcessor() {
        return mScreenOffInfotainmentStateProcessor;
    }

    public CpuCommSubscription getCpuCommSubscription() {
        return mCpuCommSubscription;
    }

    public FotaUpdateStateSubscription getFotaUpdateSubscription() {
        return mFotaUpdateSubscription;
    }

    public VcpuUpdateStateSubscription getVcpuUpdateSubscription() {
        return mVcpuUpdateSubscription;
    }

    public OtaLockStateSubscription getOtaLockSubscription() {
        return mOtaLockSubscription;
    }

    public PhoneCallStateSubscription getPhoneCallSubscription() {
        return mPhoneCallSubscription;
    }

    public PhoneDisplayStateSubscription getPhoneDisplaySubscription() {
        return mPhoneDisplaySubscription;
    }

    public RearCameraDisplayStateSubscription getRearCameraSubscription() {
        return mRearCameraSubscription;
    }

    public ISystemPowerOffStateSubscription getSystemPowerOffStateSubscription() {
        return mSystemPowerOffStateSubscription;
    }

    public IECallStatusSubscription getECallStatusSubscription() {
        return mECallStatusSubscription;
    }

    public IACallStatusSubscription getACallStatusSubscription() {
        return mACallStatusSubscription;
    }

    public ISystemUiWindowsSubscription getSystemUiWindowsSubscription() {
        return mSystemUiWindowsSubscription;
    }

    public IAbnormalDisplayTempPopupSubscription getAbnormalDisplayTemSubscription() {
        return mAbnormalDisplayTempSubscription;
    }

    public IsmLockProcessorVpsListener getIsmLockProcessorVpsListener() {
        return mIsmLockProcessorVpsListener;
    }

    public IECallErrorStatusSubscription getECallErrorStatusSubscription() {
        return mECallErrorStatusSubscription;
    }

    public ISecondAppPopupStatusSubscription getSecondAppPopupStatusSubscription() {
        return mSecondAppPopupStatusSubscription;
    }

    public IShutDownTimerRequestStatusSubscription getShutDownTimerRequestStatusSubscription() {
        return mShutDownTimerRequestStatusSubscription;
    }

    public IUsbMapUpdateStatusSubscription getUsbMapUpdateStatusSubscription() {
        return mUsbMapUpdateStatusSubscription;
    }

    public ITbmFotaUpdateStatusSubscription getTbmFotaUpdateStatusSubscription() {
        return mTbmFotaUpdateSubscription;
    }

    public ITbmFotaPopupStatusSubscription getTbmFotaPopupStatusSubscription() {
        return mTbmFotaPopupSubscription;
    }

    public IMotaUpdateSubscription getMotaUpdateSubscription() {
        return mMotaStatusSubscription;
    }

    public IFullHmiDisplayStatusSubscription getFullHmiDisplayStatusSubscription() {
        return mFullHmiDisplayStatusSubscription;
    }

    public ISystemStateTransitionFotaUpdateSubscription
            getSystemStateTransitionFotaUpdateSubscription() {
        return mSystemStateTransitionFotaUpdateSubscription;
    }

    public ISystemStateTransitionTbmFotaUpdateSubscription
            getSystemStateTransitionTbmFotaUpdateSubscription() {
        return mSystemStateTransitionTbmFotaUpdateSubscription;
    }

    public ISystemStateTransitionUsbMapUpdateSubscription
            getSystemStateTransitionUsbMapUpdateSubscription() {
        return mSystemStateTransitionUsbMapUpdateSubscription;
    }

    public IEmergencyAudioStatusSubscription getEmergencyAudioSubscription() {
        return mEmergencyAudioStatusSubscription;
    }

    public ISystemStateTransitionSecondAppPopupRequestSubscription
            getSystemStateTransitionSecondAppPopupRequestSubscription() {
        return mSystemStateTransitionSecondAppPopupRequestSubscription;
    }

    /**
     * ************************************************ external dependencies(Adapters/Notificators)
     * ************************************************
     */
    private PopupServiceNotificator mPopupServiceNotificator;

    private AbnormalStatusPopupControl mAbnormalStatusPopupControl;

    private VehicleConfigAdapter mVehicleConfigAdapter;
    private CpuComAdapter mCpuComAdapter;
    private CpuCommandFactory mCpuCommandFactory;

    private CpuCommSubscription mCpuCommSubscription;
    private IIgnitionCounter mIgnitionCounter;
    private VehiclePowerServiceProcessor mVehiclePowerServiceProcessor;

    private LcdErrorListener mLcdErrorListener;
    private BlackScreenReceiver mBlackScreenReceiver;

    private IPersistentStorage mPersistentStorage;

    private IMelcoStartupPropControl mMelcoStartupPropControl;

    /**
     * ************************************************ Providers
     * ************************************************
     */
    private ILocationConfigProvider mLocationConfigProvider;

    private IIgnitionCountStorage mIgnitionCountStorage;
    private IOtaLockConfigProvider mOtaLockConfigProvider;

    /**
     * ************************************************ Processors
     * ************************************************
     */
    private InfotainmentStateProcessor mInfotainmentStateProcessor;

    private AbnormalStatusNotificationProcessor mAbnormalStatusNotificationProcessor;
    private SystemStateNotificationProcessor mSystemStateNotificationProcessor;
    private AudioModeProcessor mAudioModeProcessor;
    private AvailabilityTypeProcessor mAvailabilityTypeProcessor;
    private FotaUpdateStateProcessor mFotaUpdateStateProcessor;
    private VcpuUpdateStateProcessor mVcpuUpdateStateProcessor;
    private OtaLockStateProcessor mOtaLockStateProcessor;
    private SystemPowerOffPopupProcessor mSystemPowerOffPopupProcessor;
    private PhoneDisplayStateProcessor mPhoneDisplayStateProcessor;
    private PhoneCallStateProcessor mPhoneCallStateProcessor;
    private PhoneCallStateNotificationProcessor mPhoneCallStateNotificationProcessor;
    private RearCameraDisplayState mRearCameraDisplayStateProcessor;
    private IHmiEventReceiver mHmiEventProcessor;
    private SwitchOffTimeoutSettingProcessor mSwitchOffTimeoutSettingProcessor;
    private SwitchOffDoorStateProcessor mSwitchOffDoorStateProcessor;
    private AutoSwitchOnSettingReqStateProcessor mAutoSwitchOnSettingReqStateProcessor;
    private ECallStatusProcessor mECallStatusProcessor;
    private ACallStatusProcessor mACallStatusProcessor;
    private LoadShedWirelessControlProcessor mLoadShedWirelessControlProcessor;
    private AntithefProcessor mAntithefProcessor;
    private AntitheftControlProcessor mAntitheftControlProcessor;
    private AntitheftNotificationProcessor mAntitheftNotificationProcessor;
    private AntitheftUserNotificationProcessor mAntitheftUserNotificationProcessor;
    private SelfRebootProcessor mSelfRebootProcessor;
    private ILocationControl mLocationControl;
    private InfotainmentStateVcpuInputProcessor mInfotainmentStateVcpuInputProcessor;
    private MmiOffInfotainmentStateProcessor mMmiOffInfotainmentStateProcessor;
    private RearViewCameraInfotainmentStateProcessor mRearViewCameraInfotainmentStateProcessor;
    private ScreenOffInfotainmentStateProcessor mScreenOffInfotainmentStateProcessor;
    private SplashScreenInfotainmentStateProcessor mSplashScreenInfotainmentStateProcessor;
    private VcpuUpdateInfotainmentStateProcessor mVcpuUpdateInfotainmentStateProcessor;
    private OtaLockInfotainmentStateProcessor mOtaLockInfotainmentStateProcessor;
    private EmergencyInfotainmentStateProcessor mEmergencyInfotainmentStateProcessor;
    private AntitheftInfotainmentStateProcessor mAntitheftInfotainmentStateProcessor;
    private SplashscreenControlProcessor mSplashscreenControlProcessor;
    private PopupRestrictionControlProcessor mPopupRestrictionControlProcessor;
    private HmiModeCommandSender mHmiModeCommandSender;
    private OtaLockStateSaver mOtaLockStateSaver;
    private OtaLockStateCpuComSender mOtaLockStateCpuComSender;
    private ECallStatusCpuComSender mECallStatusCpuComSender;
    private ACallStatusCpuComSender mACallStatusCpuComSender;
    private AntitheftService mAntitheftService;
    private HuStatusReplyProcessor mHuStatusReplyProcessor;
    private LcdErrorProcessor mLcdErrorProcessor;
    private CpuComServiceErrorListener mCpuComServiceErrorListener;
    private InteractionStatusSubscriber mInteractionRequestSender;
    private VcpuActivationTypeNotifier vcpuActivationTypeNotifier;
    private VcpuActivationTypeProcessor mVcpuActivationTypeProcessor;
    private VcpuActivationTypeRequestSender mVcpuActivationTypeRequestSender;
    private IsmLockProcessorVpsListener mIsmLockProcessorVpsListener;
    private ECallErrorStatusProcessor mECallErrorStatusProcessor;
    private ECallErrorStatusCpuComSender mECallErrorStatusCpuComSender;
    private HmiDisplayModeController mHmiDisplayModeController;
    private HmiBlackScreenController mHmiBlackScreenController;
    private HmiBlackScreenDecorator mHmiBlackScreenDecorator;
    private ShutdownAnimationController mShutdownAnimationController;
    private ShutdownAnimationProcessor mShutdownAnimationProcessor;
    private LoadShedInfotainmentStateProcessor mLoadShedInfotainmentStateProcessor;
    private SecondAppPopupStatusCpuComSender mSecondAppPopupStatusCpuComSender;
    private SecondAppPopupStatusProcessor mSecondAppPopupStatusProcessor;
    private ShutDownTimerRequestStatusProcessor mShutDownTimerRequestStatusProcessor;
    private ShutDownTimerRequestStatusCpuComSender mShutDownTimerRequestStatusCpuComSender;
    private UsbMapRequestProcessor mUsbMapRequestProcessor;
    private TbmFotaUpdateStatusProcessor mTbmFotaUpdateStatusProcessor;
    private TbmFotaPopupStatusProcessor mTbmFotaPopupStatusProcessor;
    private MotaStatusProcessor mMotaStatusProcessor;
    private LoggingFeasibilityProcessor mLoggingFeasibilityProcessor;
    private RadioOffDelayProcessor mRadioOffDelayProcessor;
    private GeolocationPopupStatusCpuComSender mGeolocationPopupCpuCommandSender;
    private GeolocationPopupStatusProcessor mGeolocationPopupStatusProcessor;
    private GeolocationPopupBlackScreenDisabler mGeolocationPopupBlackScreenDisabler;
    private ECallErrorBlackScreenDisabler mECallErrorBlackScreenDisabler;
    private FullHmiDisplayStatusController mFullHmiDisplayStatusController;
    private HvacPopupStatusProcessor mHvacPopupStatusProcessor;
    private HvacPopupStatusCpuComSender mHvacPopupStatusCpuCommandSender;
    private TbmFotaPopupBlackScreenDisabler mTbmFotaPopupBlackScreenDisabler;
    private AntitheftBlackScreenDisabler mAntitheftBlackScreenDisabler;
    private EmergencyBlackScreenDisabler mEmergencyBlackScreenDisabler;
    private SplashBlackScreenDisabler mSplashBlackScreenDisabler;
    private ResumeSplashBlackScreenDisabler mResumeSplashBlackScreenDisabler;
    private DoorStatusNotificationProcessor mDoorStatusNotificationProcessor;
    private DoorStatusControlProcessor mDoorStatusControlProcessor;
    private SystemStateTransitionFotaUpdateProcessor mSystemStateTransitionFotaUpdateProcessor;
    private SystemStateTransitionTbmFotaUpdateProcessor
            mSystemStateTransitionTbmFotaUpdateProcessor;
    private SystemStateTransitionUsbMapUpdateProcessor mSystemStateTransitionUsbMapUpdateProcessor;
    private EmergencyAudioStatusProcessor mEmergencyAudioStatusProcessor;
    private SystemStateTransitionSecondAppPopupRequestProcessor
            mSystemStateTransitionSecondAppPopupRequestProcessor;
    private EarlySequenceVpsNotificator mEarlySequenceVpsNotificator;
    private BootDaemonStatusProcessor mBootDaemonStatusProcessor;
    private IgnitionControlVpsListener mIgnitionControlVpsListener;
    private VpsManagerControlVpsListener mVpsManagerControlVpsListener;
    private PowerKeyPressEventProcessor mPowerKeyPressEventProcessor;
    private HmiLastModeReadyProcessor mHmiLastModeReadyProcessor;

    // Wireless state handling
    private ConnectionManagerAdapter mConnectionManagerAdapter;
    private PblDecorator mPblDecorator;
    private WirelessStateMachine mWirelessStateMachine;

    // LogDog Snapshot Adapter
    private ILogSnapshotWriter mLogSnapshotWriter;

    // ESM Adapter
    private ExtendedServiceManagerAdapter mExtendedServiceManagerAdapter;

    private CpuComResubscribeManager mCpuComResubscribeManager;

    private FwServiceRestartBroadcastReceiver mFwServiceRestartBroadcastReceiver;

    private IsmStateMachine mIsmStateMachine;

    public void setConnectionManagerServiceManager(
            ConnectionManagementServiceManager connectionManagementServiceManager) {
        mConnectionManagerAdapter.setConnectionManager(connectionManagementServiceManager);
    }

    public FotaUpdateStateProcessor getFotaUpdateStateProcessor() {
        return mFotaUpdateStateProcessor;
    }

    public VcpuUpdateStateProcessor getVcpuUpdateStateProcessor() {
        return mVcpuUpdateStateProcessor;
    }

    public OtaLockStateProcessor getOtaLockStateProcessor() {
        return mOtaLockStateProcessor;
    }

    public PhoneDisplayStateProcessor getPhoneDisplayStateProcessor() {
        return mPhoneDisplayStateProcessor;
    }

    public PhoneCallStateProcessor getPhoneCallStateProcessor() {
        return mPhoneCallStateProcessor;
    }

    public SystemPowerOffPopupProcessor getmSystemPowerOffPopupProcessor() {
        return mSystemPowerOffPopupProcessor;
    }

    public RearCameraDisplayState getRearCameraDisplayStateProcessor() {
        return mRearCameraDisplayStateProcessor;
    }

    public IHmiEventReceiver getHmiEventReceiver() {
        return mHmiEventProcessor;
    }

    public AutoSwitchOnSettingReqStateProcessor getAutoSwitchOnSettingReqStateProcessor() {
        return mAutoSwitchOnSettingReqStateProcessor;
    }

    public SwitchOffDoorStateProcessor getSwitchOffDoorStateProcessor() {
        return mSwitchOffDoorStateProcessor;
    }

    public SwitchOffTimeoutSettingProcessor getSwitchOffTimeoutSettingProcessor() {
        return mSwitchOffTimeoutSettingProcessor;
    }

    public ECallStatusProcessor getECallStatusProcessor() {
        return mECallStatusProcessor;
    }

    public ECallErrorStatusProcessor getECallErrorStatusProcessor() {
        return mECallErrorStatusProcessor;
    }

    public ACallStatusProcessor getACallStatusProcessor() {
        return mACallStatusProcessor;
    }

    public ITbmFotaUpdateStatusProcessor getTbmFotaUpdateProcessor() {
        return mTbmFotaUpdateStatusProcessor;
    }

    public ITbmFotaPopupStatusProcessor getTbmFotaPopupStatusProcessor() {
        return mTbmFotaPopupStatusProcessor;
    }

    public LcdErrorListener getLcdErrorListener() {
        return mLcdErrorListener;
    }

    public IBlackScreenReceiver getBlackScreenReceiver() {
        return mBlackScreenReceiver;
    }

    public ISecondAppPopupStatusProcessor getSecondAppPopupStatusProcessor() {
        return mSecondAppPopupStatusProcessor;
    }

    public IShutDownTimerRequestProcessor getShutDownTimerRequestSatusProcessor() {
        return mShutDownTimerRequestStatusProcessor;
    }

    public IMotaStatusProcessor getMotaStatusProcessor() {
        return mMotaStatusProcessor;
    }

    public IUsbMapStatusRequestProcessor getUsbMapStatusRequestProcessor() {
        return mUsbMapRequestProcessor;
    }

    public IGeolocationPopupStatusProcessor getGeolocationPopupStatusProcessor() {
        return mGeolocationPopupStatusProcessor;
    }

    public ILoggingFeasibilityProcessor getLoggingFeasibilityProcessor() {
        return mLoggingFeasibilityProcessor;
    }

    public IHvacPopupStatusProcessor getHvacPopupStatusProcessor() {
        return mHvacPopupStatusProcessor;
    }

    public INormalAppServicesStartListener getNormalAppServicesStartListener() {
        return mHmiLastModeReadyProcessor;
    }

    public IMelcoStartupPropControl getMelcoStartupPropControl() {
        return mMelcoStartupPropControl;
    }

    public void setExtendedServiceManagerAdapter(ExtendedServiceManagerAdapter esmAdapter) {
        mExtendedServiceManagerAdapter =
                Objects.requireNonNull(
                        esmAdapter,
                        "ISM.Builder.setEsmAdapter: IExtendedServiceManagerAdapter should be not null");
    }

    public IHmiLastModeReadySubscription getHmiLastModeReadySubscription() {
        return mHmiLastModeReadySubscription;
    }

    public void subscribeToVps() {
        mVehiclePowerServiceProcessor.subscribeToVehiclePowerService();
    }

    private void initFwServiceRestartBroadcastReceiver(Context context) {
        mFwServiceRestartBroadcastReceiver =
                new FwServiceRestartBroadcastReceiver(
                        Arrays.asList(
                                mExtendedServiceManagerAdapter,
                                mCpuComResubscribeManager,
                                mVehiclePowerServiceProcessor,
                                mEikScreenOffNotificationReceiver,
                                mExternalInputKeyBuilder.getExternalInputKeyControl(),
                                mConnectionManagerAdapter));
        IntentFilter filter = new IntentFilter();
        filter.addAction(ESM_FW_SERVICE_REBOOT_ACTION_INTENT);
        context.registerReceiver(mFwServiceRestartBroadcastReceiver, filter);
    }

    public void build(Context context) {
        initWirelessStateHandling();
        mCpuCommandFactory = new CpuCommandFactory();
        mCpuComServiceErrorListener = new CpuComServiceErrorListener();
        mCpuComAdapter =
                new CpuComAdapter(
                        mExtendedServiceManagerAdapter.getCpuComManager(),
                        mCpuComServiceErrorListener);

        mMelcoStartupPropControl = new MelcoStartupPropControl();

        mPopupServiceNotificator =
                new PopupServiceNotificator(
                        context, mExtendedServiceManagerAdapter.getPopupManager());
        mHmiModeCommandSender = new HmiModeCommandSender(mCpuComAdapter, mCpuCommandFactory);
        mHmiDisplayModeController =
                new HmiDisplayModeController(mSystemUiWindowsSubscription, mHmiModeCommandSender);

        mHmiBlackScreenController = new HmiBlackScreenController();
        mHmiBlackScreenDecorator = new HmiBlackScreenDecorator(mHmiBlackScreenController);

        mEmergencyBlackScreenDisabler = new EmergencyBlackScreenDisabler(mHmiBlackScreenController);
        mHmiBlackScreenController.addBlackScreenHideCondition(mEmergencyBlackScreenDisabler);

        mAbnormalStatusPopupControl =
                new AbnormalStatusPopupControl(
                        mHmiBlackScreenController, mAbnormalDisplayTempSubscription);

        mPersistentStorage = new SharedPreferencesAdapter(context);

        mVehicleConfigAdapter =
                new VehicleConfigAdapter(mExtendedServiceManagerAdapter.getVehicleConfigManager());

        mIgnitionCountStorage = new IgnitionCountStorage(mPersistentStorage);
        mIgnitionCounter = new IgnitionCounter(mIgnitionCountStorage);

        mLocationConfigProvider = new LocationConfigProvider(mPersistentStorage);
        mOtaLockConfigProvider = new OtaLockConfigProvider(mPersistentStorage);

        // Full HMI display controller
        mFullHmiDisplayStatusController =
                new FullHmiDisplayStatusController(mFullHmiDisplayStatusSubscription);

        //  AbnormalStatusNotificationProcessor:
        // PopupServiceNotificator
        mAbnormalStatusNotificationProcessor = new AbnormalStatusNotificationProcessor();
        mAbnormalStatusNotificationProcessor.addListener(mAbnormalStatusPopupControl);
        //  SystemStateNotificationProcessor
        // SystemStateSubscription, Status Bar Notificator
        mSystemStateNotificationProcessor = new SystemStateNotificationProcessor();
        mSystemStateNotificationProcessor.addListener(mSystemStateSubscription);
        //  AudioModeProcessor
        // AudioModeSubscription, AudioModeManagerAdapter
        mAudioModeProcessor = new AudioModeProcessor();
        mAudioModeProcessor.addListener(mAudioModeSubscription);

        mRadioOffDelayProcessor =
                new RadioOffDelayProcessor(Arrays.asList(mRadioOffDelaySubscription));

        // PhoneDisplayHandler
        mPhoneDisplayHandler = new PhoneDisplayHandler();

        // SelfRebootProcessor
        mSelfRebootProcessor =
                new SelfRebootProcessor(
                        mCpuComAdapter, mVehicleConfigAdapter, new SystemUptimeProvider());

        mSystemStateNotificationProcessor.addListener(
                new SelfRebootSystemStateListener(mSelfRebootProcessor));

        // externalInputKeyControl
        mExternalInputKeyBuilder =
                new ExternalInputKeyBuilder(
                        mExtendedServiceManagerAdapter.getExternalInputKeyManager());
        mSystemStateNotificationProcessor.addListener(
                mExternalInputKeyBuilder.getExternalInputKeyControl());

        // LocationControl
        mLocationControl = new LocationControlRetryDecorator(new LocationControl(context));

        //  AvailabilityTypeProcessor
        // AvailabilityStateSubscription, ConnectionManagerAdapter
        mAvailabilityTypeProcessor = new AvailabilityTypeProcessor();
        mAvailabilityTypeProcessor.addListener(mAvailabilityStateSubscription);
        mAvailabilityTypeProcessor.addListener(mPhoneDisplayHandler);
        mAvailabilityTypeProcessor.addListener(mWirelessStateMachine);
        mAvailabilityTypeProcessor.addListener(mHmiBlackScreenDecorator);

        mInfotainmentStateProcessor = new InfotainmentStateProcessor();
        mInfotainmentStateProcessor.addListener(mInfontainmentStateSubscription);
        mInfotainmentStateProcessor.addListener(mPopupServiceNotificator);
        mInfotainmentStateProcessor.addListener(mAvailabilityTypeProcessor);
        mInfotainmentStateVcpuInputProcessor =
                new InfotainmentStateVcpuInputProcessor(mInfotainmentStateProcessor);
        mMmiOffInfotainmentStateProcessor =
                new MmiOffInfotainmentStateProcessor(mInfotainmentStateProcessor);
        mRearViewCameraInfotainmentStateProcessor =
                new RearViewCameraInfotainmentStateProcessor(mInfotainmentStateProcessor);
        mScreenOffInfotainmentStateProcessor =
                new ScreenOffInfotainmentStateProcessor(
                        mInfotainmentStateProcessor, mHmiBlackScreenController);
        mSplashScreenInfotainmentStateProcessor =
                new SplashScreenInfotainmentStateProcessor(mInfotainmentStateProcessor);
        mVcpuUpdateInfotainmentStateProcessor =
                new VcpuUpdateInfotainmentStateProcessor(mInfotainmentStateProcessor);
        mOtaLockInfotainmentStateProcessor =
                new OtaLockInfotainmentStateProcessor(mInfotainmentStateProcessor);
        mEmergencyInfotainmentStateProcessor =
                new EmergencyInfotainmentStateProcessor(
                        mInfotainmentStateProcessor, mEmergencyBlackScreenDisabler);
        mAntitheftInfotainmentStateProcessor =
                new AntitheftInfotainmentStateProcessor(mInfotainmentStateProcessor);

        mSplashscreenControlProcessor =
                new SplashscreenControlProcessor(mSplashScreenInfotainmentStateProcessor);
        mPopupRestrictionControlProcessor =
                new PopupRestrictionControlProcessor(mPopupServiceNotificator);
        mAvailabilityTypeProcessor.addListener(mMmiOffInfotainmentStateProcessor);
        mAvailabilityTypeProcessor.addListener(mScreenOffInfotainmentStateProcessor);
        mPhoneDisplayHandler.setUserNotificationProcessor(mAvailabilityTypeProcessor);
        mEikScreenOffNotificationReceiver =
                new EikScreenOffNotificationReceiver(
                        mExtendedServiceManagerAdapter.getExternalInputKeyManager(),
                        mScreenOffInfotainmentStateProcessor);
        mSystemStateNotificationProcessor.addListener(mEikScreenOffNotificationReceiver);
        mInfotainmentStateProcessor.addListener(mEikScreenOffNotificationReceiver);

        // Antitheft processor
        mAntitheftService = new AntitheftService(context);
        mAntithefProcessor = new AntithefProcessor(mAudioModeProcessor, mAntitheftService);
        mSystemStateNotificationProcessor.addListener(mAntithefProcessor);
        mAntitheftBlackScreenDisabler = new AntitheftBlackScreenDisabler(mHmiBlackScreenController);
        mHmiBlackScreenController.addBlackScreenHideCondition(mAntitheftBlackScreenDisabler);
        mAntitheftControlProcessor =
                new AntitheftControlProcessor(mAntitheftInfotainmentStateProcessor);
        List<IAntitheftProcessorListener> antitheftListeners = new ArrayList<>();
        antitheftListeners.add(mAntithefProcessor);
        antitheftListeners.add(mAntitheftControlProcessor);
        mAntitheftNotificationProcessor = new AntitheftNotificationProcessor(antitheftListeners);

        // FotaUpdate processor
        mFotaUpdateStateProcessor =
                new FotaUpdateStateProcessor(mCpuComAdapter, mCpuCommandFactory);
        mFotaUpdateStateProcessor.addListener(mFotaUpdateSubscription);
        mFotaUpdateStateProcessor.addListener(mWirelessStateMachine);
        // LoggingFeasibility
        List<ILoggingFeasibilityProcessorListener> loggingFeasibilityListeners = new ArrayList<>();
        loggingFeasibilityListeners.add(mEikScreenOffNotificationReceiver);
        mLoggingFeasibilityProcessor = new LoggingFeasibilityProcessor(loggingFeasibilityListeners);
        // VcpuUpdate processor
        List<IVcpuUpdateStateProcessorListener> vcpuListeners = new ArrayList<>();
        vcpuListeners.add(mVcpuUpdateSubscription);
        vcpuListeners.add(mVcpuUpdateInfotainmentStateProcessor);
        mVcpuUpdateStateProcessor = new VcpuUpdateStateProcessor(vcpuListeners);
        // OtaLock processor
        mOtaLockStateSaver = new OtaLockStateSaver(mOtaLockConfigProvider);
        mOtaLockStateCpuComSender =
                new OtaLockStateCpuComSender(mCpuComAdapter, mCpuCommandFactory);
        List<IOtaLockStateProcessorListener> otaLockListeners = new ArrayList<>();
        otaLockListeners.add(mOtaLockSubscription);
        otaLockListeners.add(mOtaLockStateSaver);
        otaLockListeners.add(mOtaLockStateCpuComSender);
        otaLockListeners.add(mOtaLockInfotainmentStateProcessor);
        mOtaLockStateProcessor = new OtaLockStateProcessor(otaLockListeners);
        // LoadShed processor
        WirelessForceOffModeControl wirelessForceOffModeControl =
                new WirelessForceOffModeControl(mPblDecorator);
        mLoadShedWirelessControlProcessor =
                new LoadShedWirelessControlProcessor(wirelessForceOffModeControl);

        // ECall processor
        mECallStatusCpuComSender = new ECallStatusCpuComSender(mCpuComAdapter, mCpuCommandFactory);
        List<IECallStatusProcessorListener> eCallListeners = new ArrayList<>();
        eCallListeners.add(mECallStatusSubscription);
        eCallListeners.add(mECallStatusCpuComSender);
        eCallListeners.add(mEmergencyInfotainmentStateProcessor);
        eCallListeners.add(mLoadShedWirelessControlProcessor);
        mECallStatusProcessor = new ECallStatusProcessor(eCallListeners);
        // ACall processor
        mACallStatusCpuComSender = new ACallStatusCpuComSender(mCpuComAdapter, mCpuCommandFactory);
        List<IACallStatusProcessorListener> aCallListeners = new ArrayList<>();
        aCallListeners.add(mACallStatusSubscription);
        aCallListeners.add(mACallStatusCpuComSender);
        aCallListeners.add(mEmergencyInfotainmentStateProcessor);
        aCallListeners.add(mLoadShedWirelessControlProcessor);
        mACallStatusProcessor = new ACallStatusProcessor(aCallListeners);
        // SystemPowerOff processor
        mSystemPowerOffPopupProcessor =
                new SystemPowerOffPopupProcessor(mCpuComAdapter, mCpuCommandFactory);
        // PhoneCallNotification processor
        mPhoneCallStateNotificationProcessor = new PhoneCallStateNotificationProcessor();
        mPhoneCallStateNotificationProcessor.addListener(mPhoneCallSubscription);
        mPhoneCallStateNotificationProcessor.addListener(mPhoneDisplayHandler);
        mPhoneCallStateNotificationProcessor.addListener(mScreenOffInfotainmentStateProcessor);

        // PhoneCall processor
        mPhoneCallStateProcessor = new PhoneCallStateProcessor(mCpuComAdapter, mCpuCommandFactory);
        // PhoneDisplay processor
        mPhoneDisplayStateProcessor =
                new PhoneDisplayStateProcessor(mCpuComAdapter, mCpuCommandFactory);
        mPhoneDisplayStateProcessor.addListener(mPhoneDisplaySubscription);
        mPhoneDisplayStateProcessor.addListener(mPhoneDisplayHandler);

        // RearCamera processor
        mRearCameraDisplayStateProcessor = new RearCameraDisplayState();
        mRearCameraDisplayStateProcessor.addListener(mRearViewCameraInfotainmentStateProcessor);
        mRearCameraDisplayStateProcessor.addListener(mRearCameraSubscription);
        mRearCameraDisplayStateProcessor.addListener(mScreenOffInfotainmentStateProcessor);

        mSplashBlackScreenDisabler = new SplashBlackScreenDisabler(mHmiBlackScreenController);
        mHmiBlackScreenController.addBlackScreenHideCondition(mSplashBlackScreenDisabler);
        mSystemStateNotificationProcessor.addListener(mSplashBlackScreenDisabler);

        mResumeSplashBlackScreenDisabler =
                new ResumeSplashBlackScreenDisabler(mHmiBlackScreenController);
        mHmiBlackScreenController.addBlackScreenHideCondition(mResumeSplashBlackScreenDisabler);

        IsmStateFactory ismStateFactory = new IsmStateFactory();
        IsmStateFactoryConfig ismStateFactoryConfig = new IsmStateFactoryConfig(ismStateFactory);

        ismStateFactoryConfig
                .use(mHmiDisplayModeController)
                .use(mHmiBlackScreenController)
                .use(mHmiModeCommandSender)
                .use(mIgnitionCounter)
                .use(mAntitheftControlProcessor)
                .use(mSplashBlackScreenDisabler)
                .use(mResumeSplashBlackScreenDisabler)
                .use(mCpuComAdapter)
                .use(mCpuCommandFactory)
                .use(mHmiBlackScreenDecorator)
                .doConfig();

        SingleThreadExecutor threadExecutor = new SingleThreadExecutor();
        mIsmStateMachine =
                new IsmStateMachine(
                        ismStateFactory,
                        new IsmFsmContext(),
                        threadExecutor,
                        mHmiDisplayModeController);
        mIsmStateMachine.transitionTo(WaitLkFinish.class);

        mSystemStateNotificationProcessor.addListener(mIsmStateMachine);
        mHmiBlackScreenController.addBlackScreenRequestListener(mIsmStateMachine);

        List<IAntitheftUserProcessorListener> antitheftUserProcessorListeners = new ArrayList<>();
        antitheftUserProcessorListeners.add(mIsmStateMachine);
        antitheftUserProcessorListeners.add(mAntitheftBlackScreenDisabler);
        mAntitheftUserNotificationProcessor =
                new AntitheftUserNotificationProcessor(antitheftUserProcessorListeners);

        CpuCommandHandler cpuCommandHandler = new CpuCommandHandler();
        mInteractionRequestSender =
                new InteractionStatusSubscriber(
                        mCpuComAdapter,
                        mCpuCommandFactory,
                        cpuCommandHandler,
                        createInteractionStatusReceivers());
        List<IVcpuActivationTypeListener> vcpuActivationTypeListeners = new ArrayList<>();
        vcpuActivationTypeListeners.add(mSystemStateNotificationProcessor);
        vcpuActivationTypeListeners.add(mAudioModeProcessor);
        vcpuActivationTypeListeners.add(mFotaUpdateStateProcessor);
        vcpuActivationTypeListeners.add(mRearCameraDisplayStateProcessor);
        vcpuActivationTypeListeners.add(mPhoneCallStateNotificationProcessor);
        vcpuActivationTypeListeners.add(mPhoneDisplayStateProcessor);
        vcpuActivationTypeListeners.add(mVcpuUpdateStateProcessor);
        vcpuActivationTypeListeners.add(mOtaLockStateProcessor);
        vcpuActivationTypeListeners.add(mECallStatusProcessor);
        vcpuActivationTypeListeners.add(mACallStatusProcessor);
        vcpuActivationTypeListeners.add(mInfotainmentStateProcessor);
        vcpuActivationTypeListeners.add(mAvailabilityTypeProcessor);
        vcpuActivationTypeListeners.add(mPblDecorator);
        vcpuActivationTypeListeners.add(mIsmStateMachine);
        vcpuActivationTypeNotifier = new VcpuActivationTypeNotifier(vcpuActivationTypeListeners);

        mLogSnapshotWriter =
                new LogDogSnapshotAdapter(
                        mExtendedServiceManagerAdapter.getLogdogLogRequestManager());
        mHuStatusReplyProcessor = new HuStatusReplyProcessor(mLogSnapshotWriter);
        // Shutdown animation processor
        mShutdownAnimationController = new ShutdownAnimationController(mHmiDisplayModeController);
        mShutdownAnimationProcessor =
                new ShutdownAnimationProcessor(Arrays.asList(mShutdownAnimationController));

        // System State Transition FOTA Update processor
        mSystemStateTransitionFotaUpdateProcessor = new SystemStateTransitionFotaUpdateProcessor();
        mSystemStateTransitionFotaUpdateProcessor.addListener(
                mSystemStateTransitionFotaUpdateSubscription);

        // System State Transition TBM FOTA Update processor
        mSystemStateTransitionTbmFotaUpdateProcessor =
                new SystemStateTransitionTbmFotaUpdateProcessor();
        mSystemStateTransitionTbmFotaUpdateProcessor.addListener(
                mSystemStateTransitionTbmFotaUpdateSubscription);

        // System State Transition Usb Map Update processor
        mSystemStateTransitionUsbMapUpdateProcessor =
                new SystemStateTransitionUsbMapUpdateProcessor();
        mSystemStateTransitionUsbMapUpdateProcessor.addListener(
                mSystemStateTransitionUsbMapUpdateSubscription);

        IVcpuActivationTypeUpdateListener vcpuActivationTypeUpdateListener =
                new VcpuActivationTypeUpdateListener(vcpuActivationTypeNotifier);
        mVcpuActivationTypeProcessor =
                new VcpuActivationTypeProcessor(
                        Collections.singletonList(vcpuActivationTypeUpdateListener));
        mVcpuActivationTypeRequestSender =
                new VcpuActivationTypeRequestSender(
                        mCpuComAdapter, mCpuCommandFactory, mVcpuActivationTypeProcessor);

        mDoorStatusControlProcessor = new DoorStatusControlProcessor(mIsmStateMachine);
        final List<IDoorStatusNotificationProcessorListener> doorStatusListeners =
                new ArrayList<>();
        mDoorStatusNotificationProcessor = new DoorStatusNotificationProcessor(doorStatusListeners);
        mDoorStatusNotificationProcessor.subscribe(mDoorStatusControlProcessor);

        // Emergency audio status processor
        mEmergencyAudioStatusProcessor = new EmergencyAudioStatusProcessor();
        mEmergencyAudioStatusProcessor.addListener(mEmergencyAudioStatusSubscription);

        // System State Transition Second App Popup Request Processor
        mSystemStateTransitionSecondAppPopupRequestProcessor =
                new SystemStateTransitionSecondAppPopupRequestProcessor();
        mSystemStateTransitionSecondAppPopupRequestProcessor.addListener(
                mSystemStateTransitionSecondAppPopupRequestSubscription);

        // Power Key press event processor
        IPowerKeyPressEventListener timerLogsAcquisitionAtManualReset =
                new TimerLogsAcquisitionAtManualReset(mLogSnapshotWriter);
        List<IPowerKeyPressEventListener> powerKeyPressEventListeners = new ArrayList<>();
        powerKeyPressEventListeners.add(timerLogsAcquisitionAtManualReset);
        mPowerKeyPressEventProcessor = new PowerKeyPressEventProcessor(powerKeyPressEventListeners);

        registerReceivers(cpuCommandHandler);
        mCpuCommSubscription =
                new CpuCommSubscription(
                        cpuCommandHandler, mCpuComAdapter, mCpuComAdapter, mCpuCommandFactory);
        mCpuComResubscribeManager =
                new CpuComResubscribeManager(mCpuCommSubscription, mInteractionRequestSender);

        // SwitchOffDoor processor
        mSwitchOffDoorStateProcessor =
                new SwitchOffDoorStateProcessor(mCpuComAdapter, mCpuCommandFactory);
        // AutoSwitchOnSettingReq processor
        mAutoSwitchOnSettingReqStateProcessor =
                new AutoSwitchOnSettingReqStateProcessor(mCpuComAdapter, mCpuCommandFactory);

        // SwitchOffTimeoutSettingProcessor processor
        mSwitchOffTimeoutSettingProcessor =
                new SwitchOffTimeoutSettingProcessor(mCpuComAdapter, mCpuCommandFactory);

        // LCD Error processor and listener
        LcdErrorLogger lcdErrorLogger = new LcdErrorLogger();
        mLcdErrorProcessor =
                new LcdErrorProcessor(mCpuComAdapter, mCpuCommandFactory, lcdErrorLogger);
        mLcdErrorListener = new LcdErrorListener(mLcdErrorProcessor);

        createIsmHalAdapter();

        VehiclePowerServiceManager vehiclePowerServiceManager =
                mExtendedServiceManagerAdapter.getVehiclePowerServiceManager();

        // ECallError processor
        mECallErrorStatusCpuComSender =
                new ECallErrorStatusCpuComSender(mCpuComAdapter, mCpuCommandFactory);
        mECallErrorBlackScreenDisabler =
                new ECallErrorBlackScreenDisabler(mHmiBlackScreenController);
        mHmiBlackScreenController.addBlackScreenHideCondition(mECallErrorBlackScreenDisabler);
        mSystemStateNotificationProcessor.addListener(mECallErrorBlackScreenDisabler);
        List<IECallErrorStatusProcessorListener> eCallErrorListeners = new ArrayList<>();
        eCallErrorListeners.add(mECallErrorStatusSubscription);
        eCallErrorListeners.add(mECallErrorStatusCpuComSender);
        eCallErrorListeners.add(mECallErrorBlackScreenDisabler);
        mECallErrorStatusProcessor = new ECallErrorStatusProcessor(eCallErrorListeners);

        mHmiLastModeReadyProcessor =
                new HmiLastModeReadyProcessor(Arrays.asList(mHmiLastModeReadySubscription));

        mEarlySequenceVpsNotificator =
                new EarlySequenceVpsNotificator(
                        vehiclePowerServiceManager, mBootDaemonStatusProcessor);

        List<IHmiEventListener> hmiEventListeners = new ArrayList<>();
        hmiEventListeners.add(mSplashscreenControlProcessor);
        hmiEventListeners.add(mPopupRestrictionControlProcessor);
        hmiEventListeners.add(mAntitheftControlProcessor);
        hmiEventListeners.add(mHmiDisplayModeController);
        hmiEventListeners.add(mEarlySequenceVpsNotificator);
        hmiEventListeners.add(mFullHmiDisplayStatusController);
        hmiEventListeners.add(mHmiLastModeReadyProcessor);
        hmiEventListeners.add(mIsmStateMachine);
        mHmiEventProcessor = new HmiEventProcessor(hmiEventListeners, vehiclePowerServiceManager);

        List<IBlackScreenProcessor> blackScreenProcessors = new ArrayList<>();
        blackScreenProcessors.add(mScreenOffInfotainmentStateProcessor);
        mBlackScreenReceiver = new BlackScreenReceiver(blackScreenProcessors);

        mSecondAppPopupStatusCpuComSender =
                new SecondAppPopupStatusCpuComSender(mCpuComAdapter, mCpuCommandFactory);
        List<ISecondAppPopupStatusProcessorListener> popupStatusProcessorListeners =
                new ArrayList<>();
        popupStatusProcessorListeners.add(mSecondAppPopupStatusSubscription);
        popupStatusProcessorListeners.add(mSecondAppPopupStatusCpuComSender);
        mSecondAppPopupStatusProcessor =
                new SecondAppPopupStatusProcessor(popupStatusProcessorListeners);

        mShutDownTimerRequestStatusCpuComSender =
                new ShutDownTimerRequestStatusCpuComSender(mCpuComAdapter, mCpuCommandFactory);
        List<IShutDownTimerRequestStatusProcessorListener> shutDownTimerProcessorListeners =
                new ArrayList<>();
        shutDownTimerProcessorListeners.add(mShutDownTimerRequestStatusSubscription);
        shutDownTimerProcessorListeners.add(mShutDownTimerRequestStatusCpuComSender);
        mShutDownTimerRequestStatusProcessor =
                new ShutDownTimerRequestStatusProcessor(shutDownTimerProcessorListeners);

        // USB Map Update Status Change listener - Main Status Sender
        mUsbMapUpdateStatusSender =
                new UsbMapUpdateStatusSender(mCpuComAdapter, mCpuCommandFactory);

        // USB Map Update Status processor
        List<IUsbMapRequestStatusProcessorListener> usbMapListeners = new ArrayList<>();
        usbMapListeners.add(mUsbMapUpdateStatusSubscription);
        usbMapListeners.add(mUsbMapUpdateStatusSender);
        mUsbMapRequestProcessor = new UsbMapRequestProcessor(usbMapListeners);

        // TBM FOTA Update Status Change notification listener - Main Status Sender
        mTbmFotaUpdateStatusSender =
                new TbmFotaUpdateStatusSender(mCpuComAdapter, mCpuCommandFactory);

        // TbmFotaUpdate status processor
        List<ITbmFotaUpdateStatusProcessorListener> tbmFotaUpdateListeners = new ArrayList<>();
        tbmFotaUpdateListeners.add(mTbmFotaUpdateSubscription);
        tbmFotaUpdateListeners.add(mTbmFotaUpdateStatusSender);
        mTbmFotaUpdateStatusProcessor = new TbmFotaUpdateStatusProcessor(tbmFotaUpdateListeners);

        // TbmFotaPopup status processor
        mTbmFotaPopupStatusSender =
                new TbmFotaPopupStatusSender(mCpuComAdapter, mCpuCommandFactory);
        mTbmFotaPopupBlackScreenDisabler =
                new TbmFotaPopupBlackScreenDisabler(mHmiBlackScreenController);
        mHmiBlackScreenController.addBlackScreenHideCondition(mTbmFotaPopupBlackScreenDisabler);
        mSystemStateNotificationProcessor.addListener(mTbmFotaPopupBlackScreenDisabler);
        List<ITbmFotaPopupStatusProcessorListener> tbmFotaPopupListeners = new ArrayList<>();
        tbmFotaPopupListeners.add(mTbmFotaPopupSubscription);
        tbmFotaPopupListeners.add(mTbmFotaPopupStatusSender);
        tbmFotaPopupListeners.add(mTbmFotaPopupBlackScreenDisabler);
        mTbmFotaPopupStatusProcessor = new TbmFotaPopupStatusProcessor(tbmFotaPopupListeners);

        // MOTA Update Status Change listener - Main Status Sender
        mMotaUpdateStatusSender = new MotaUpdateStatusSender(mCpuComAdapter, mCpuCommandFactory);

        // MOTA update status processor
        List<IMotaStatusProcessorListener> motaListeners = new ArrayList<>();
        motaListeners.add(mMotaStatusSubscription);
        motaListeners.add(mMotaUpdateStatusSender);
        mMotaStatusProcessor = new MotaStatusProcessor(motaListeners);

        // Geolocation popup status processor
        mGeolocationPopupCpuCommandSender =
                new GeolocationPopupStatusCpuComSender(mCpuCommandFactory, mCpuComAdapter);
        mGeolocationPopupBlackScreenDisabler =
                new GeolocationPopupBlackScreenDisabler(mHmiBlackScreenController);
        mHmiBlackScreenController.addBlackScreenHideCondition(mGeolocationPopupBlackScreenDisabler);

        List<IGeolocationPopupStatusProcessorListener> geolocationPopupListeners =
                new ArrayList<>();
        geolocationPopupListeners.add(mGeolocationPopupCpuCommandSender);
        geolocationPopupListeners.add(mGeolocationPopupBlackScreenDisabler);
        mGeolocationPopupStatusProcessor =
                new GeolocationPopupStatusProcessor(geolocationPopupListeners);
        mSystemStateNotificationProcessor.addListener(mGeolocationPopupBlackScreenDisabler);

        // HVAC popup status processor
        mHvacPopupStatusCpuCommandSender =
                new HvacPopupStatusCpuComSender(mCpuCommandFactory, mCpuComAdapter);
        List<IHvacPopupStatusProcessorListener> hvacPopupStatusListeners = new ArrayList<>();
        hvacPopupStatusListeners.add(mHvacPopupStatusCpuCommandSender);
        mHvacPopupStatusProcessor = new HvacPopupStatusProcessor(hvacPopupStatusListeners);

        // VehiclePowerServiceProcessor
        mVehiclePowerServiceProcessor =
                new VehiclePowerServiceProcessor(
                        createVpsStateListeners(), vehiclePowerServiceManager);

        mBootDaemonStatusProcessor.addListener(mVcpuActivationTypeRequestSender);
        mBootDaemonStatusProcessor.addListener(mIsmLockProcessorVpsListener);
        mBootDaemonStatusProcessor.addListener(mIgnitionControlVpsListener);
        mBootDaemonStatusProcessor.addListener(mVpsManagerControlVpsListener);

        initFwServiceRestartBroadcastReceiver(context);
    }

    private void initWirelessStateHandling() {
        mConnectionManagerAdapter = new ConnectionManagerAdapter();
        mPblDecorator = new PblDecorator(mConnectionManagerAdapter);
        mWirelessStateMachine = new WirelessStateMachine(new WirelessContext());
        new StateInitializer(mWirelessStateMachine, mPblDecorator).initStates();
    }

    private ISystemStateTransitionBlockProcessor createSystemStateBlockProcessor() {
        List<ISystemStateTransitionBlockProcessorListener> systemPowerOffStateProcessorListeners =
                new ArrayList<>();
        systemPowerOffStateProcessorListeners.add(
                (ISystemStateTransitionBlockProcessorListener) mSystemPowerOffStateSubscription);
        return new SystemStateTransitionBlockProcessor(systemPowerOffStateProcessorListeners);
    }

    private List<ICpuNotificationReceiver> createInteractionStatusReceivers() {
        List<ICpuNotificationReceiver> interactionStatusReceivers = new ArrayList<>();

        InfotainmentStateReceiver infotainmentStateReceiver =
                new InfotainmentStateReceiver(mInfotainmentStateVcpuInputProcessor);
        SystemStateNewReceiver systemStateNewReceiver =
                new SystemStateNewReceiver(mSystemStateNotificationProcessor);
        AudioModeNotificationReceiver audioModeNotificationReceiver =
                new AudioModeNotificationReceiver(mAudioModeProcessor);
        UserNotificationReceiver userNotificationReceiver =
                new UserNotificationReceiver(mAvailabilityTypeProcessor);
        BtAndWifiNotificationReceiver btAndWifiNotificationReceiver =
                new BtAndWifiNotificationReceiver(mAvailabilityTypeProcessor);
        LoadShedReceiver loadShedReceiver = new LoadShedReceiver(mLoadShedWirelessControlProcessor);
        AntitheftStateReceiver antitheftStateReceiver =
                new AntitheftStateReceiver(mAntitheftNotificationProcessor);
        AntitheftUserNotificationReceiver antitheftUserNotificationReceiver =
                new AntitheftUserNotificationReceiver(mAntitheftUserNotificationProcessor);
        RadioOffDelayReceiver radioOffDelayReceiver =
                new RadioOffDelayReceiver(mRadioOffDelayProcessor);

        /* WARNING: Please do not change the order of the following receivers:
        systemStateNewReceiver, antitheftUserNotificationReceiver, userNotificationReceiver.
        - Splashscreen should be notified to SystemUI before the black screen removing.
        - SystemState should be notified to GeolocationPopupBlackScreenDisabler before
          black screen changing condition (UserOnOff) is processed by HmiBlackScreenController.
        */
        interactionStatusReceivers.add(infotainmentStateReceiver);
        interactionStatusReceivers.add(loadShedReceiver);
        interactionStatusReceivers.add(systemStateNewReceiver);
        interactionStatusReceivers.add(audioModeNotificationReceiver);
        interactionStatusReceivers.add(antitheftUserNotificationReceiver);
        interactionStatusReceivers.add(userNotificationReceiver);
        interactionStatusReceivers.add(btAndWifiNotificationReceiver);
        interactionStatusReceivers.add(antitheftStateReceiver);
        interactionStatusReceivers.add(radioOffDelayReceiver);

        return interactionStatusReceivers;
    }

    private void registerReceivers(CpuCommandHandler cpuCommandHandler) {
        // Receivers 0x8584, 0
        AbnormalStatusNotificationReceiver abnormalStatusNotificationReceiver =
                new AbnormalStatusNotificationReceiver(mAbnormalStatusNotificationProcessor);
        // Receivers 0x8585, 0
        NormalStatusNotificationReceiver normalStatusNotificationReceiver =
                new NormalStatusNotificationReceiver(mAbnormalStatusNotificationProcessor);
        // Receivers 0x8590, 0
        PhoneCallNotificationReceiver phoneCallNotificationReceiver =
                new PhoneCallNotificationReceiver(mPhoneCallStateNotificationProcessor);
        // Receiver 0x8592, 0
        SystemStateTransitionBlockReceiver systemStateBlockReceiver =
                new SystemStateTransitionBlockReceiver(createSystemStateBlockProcessor());
        // Receiver 0x8586, 0
        HuStatusReplyReceiver huStatusReplyReceiver =
                new HuStatusReplyReceiver(mHuStatusReplyProcessor);
        // Receiver 0xD381, 0
        VcpuActivationTypeReceiver vcpuActivationTypeReceiver =
                new VcpuActivationTypeReceiver(mVcpuActivationTypeProcessor);
        // Receiver 0x710B, 0
        // Receiver 0x710C, 0
        ShutdownAnimationReceiver shutdownAnimationReceiver =
                new ShutdownAnimationReceiver(mShutdownAnimationProcessor);
        // Rear Camera status receiver 0x8580, 0
        RearCameraStateReceiver rearCameraStateReceiver =
                new RearCameraStateReceiver(mRearCameraDisplayStateProcessor);
        // Door status notification receiver 0xF90C, 0
        DoorStatusNotificationReceiver doorStatusNotificationReceiver =
                new DoorStatusNotificationReceiver(mDoorStatusNotificationProcessor);

        // System State Transition FOTA Update Receiver
        SystemStateTransitionFotaUpdateReceiver systemStateTransitionFotaUpdateReceiver =
                new SystemStateTransitionFotaUpdateReceiver(
                        mSystemStateTransitionFotaUpdateProcessor);
        // System State Transition TBM FOTA Update Receiver
        SystemStateTransitionTbmFotaUpdateReceiver systemStateTransitionTbmFotaUpdateReceiver =
                new SystemStateTransitionTbmFotaUpdateReceiver(
                        mSystemStateTransitionTbmFotaUpdateProcessor);

        // System State Transition USB MAP Update Receiver
        SystemStateTransitionUsbMapUpdateReceiver systemStateTransitionUsbMapUpdateReceiver =
                new SystemStateTransitionUsbMapUpdateReceiver(
                        mSystemStateTransitionUsbMapUpdateProcessor);

        // Emergency Audio Status Receiver
        EmergencyAudioStatusNotificationReceiver emergencyAudioStatusNotificationReceiver =
                new EmergencyAudioStatusNotificationReceiver(mEmergencyAudioStatusProcessor);

        // System State Transition Second App Popup Request Receiver
        SystemStateTransitionSecondAppPopupRequestReceiver
                systemStateTransitionSecondAppPopupRequestReceiver =
                        new SystemStateTransitionSecondAppPopupRequestReceiver(
                                mSystemStateTransitionSecondAppPopupRequestProcessor);

        // Power Key Press Event Receiver
        PowerKeyPressEventReceiver powerKeyPressEventReceiver =
                new PowerKeyPressEventReceiver(mPowerKeyPressEventProcessor);

        InteractionStatusNotificationReceiver interactionStatusNotificationReceiver =
                new InteractionStatusNotificationReceiver(mVcpuActivationTypeRequestSender);

        // stack receivers in cpuCommandHandler:
        cpuCommandHandler.registerReceiver(
                ABNORMAL_STATUS_SUBSCRIPTION_COMMAND,
                ABNORMAL_STATUS_REQUEST_COMMAND,
                abnormalStatusNotificationReceiver);
        cpuCommandHandler.registerReceiver(
                NORMAL_STATUS_SUBSCRIPTION_COMMAND,
                ABNORMAL_STATUS_REQUEST_COMMAND,
                normalStatusNotificationReceiver);
        cpuCommandHandler.registerReceiver(
                PHONE_CALL_STATUS_SUBSCRIPTION_COMMAND,
                PHONE_CALL_STATUS_REQUEST_COMMAND,
                phoneCallNotificationReceiver);
        cpuCommandHandler.registerReceiver(
                SYSTEM_STATE_BLOCK_SUBSCRIPTION_COMMAND,
                SYSTEM_STATE_BLOCK_REQUEST_COMMAND,
                systemStateBlockReceiver);
        cpuCommandHandler.registerReceiver(
                HU_STATUS_REPLY_SUBSCRIPTION_COMMAND,
                HU_STATUS_REPLY_REQUEST_COMMAND,
                huStatusReplyReceiver);
        cpuCommandHandler.registerReceiver(
                ENGINEERING_MODE_SUBSCRIPTION_COMMAND,
                ENGINEERING_MODE_REQUEST_COMMAND,
                vcpuActivationTypeReceiver);
        cpuCommandHandler.registerReceiver(
                DISPLAY_SHUTDOWN_ANIMATION_COMMAND,
                DISPLAY_SHUTDOWN_ANIMATION_REQUEST_COMMAND,
                shutdownAnimationReceiver);
        cpuCommandHandler.registerReceiver(
                CANCEL_SHUTDOWN_ANIMATION_COMMAND,
                CANCEL_SHUTDOWN_ANIMATION_REQUEST_COMMAND,
                shutdownAnimationReceiver);
        cpuCommandHandler.registerReceiver(
                INTERACTION_SUBSCRIPTION_COMMAND,
                INTERACTION_REQUEST_COMMAND,
                rearCameraStateReceiver);
        cpuCommandHandler.registerReceiver(
                INTERACTION_SUBSCRIPTION_COMMAND,
                INTERACTION_REQUEST_COMMAND,
                interactionStatusNotificationReceiver);
        cpuCommandHandler.registerReceiver(
                DOOR_STATUS_SUBSCRIPTION_COMMAND,
                DOOR_STATUS_REQUEST_COMMAND,
                doorStatusNotificationReceiver);
        cpuCommandHandler.registerReceiver(
                SYSTEM_STATE_BLOCK_SUBSCRIPTION_COMMAND,
                SYSTEM_STATE_BLOCK_REQUEST_COMMAND,
                systemStateTransitionFotaUpdateReceiver);
        cpuCommandHandler.registerReceiver(
                SYSTEM_STATE_BLOCK_SUBSCRIPTION_COMMAND,
                SYSTEM_STATE_BLOCK_REQUEST_COMMAND,
                systemStateTransitionTbmFotaUpdateReceiver);
        cpuCommandHandler.registerReceiver(
                SYSTEM_STATE_BLOCK_SUBSCRIPTION_COMMAND,
                SYSTEM_STATE_BLOCK_REQUEST_COMMAND,
                systemStateTransitionUsbMapUpdateReceiver);
        cpuCommandHandler.registerReceiver(
                EMERGENCY_AUDIO_STATUS_SUBSCRIPTION_COMMAND,
                EMERGENCY_AUDIO_STATUS_REQUEST_COMMAND,
                emergencyAudioStatusNotificationReceiver);
        cpuCommandHandler.registerReceiver(
                SYSTEM_STATE_BLOCK_SUBSCRIPTION_COMMAND,
                SYSTEM_STATE_BLOCK_REQUEST_COMMAND,
                systemStateTransitionSecondAppPopupRequestReceiver);
        cpuCommandHandler.registerReceiver(
                POWER_KEY_PRESS_EVENT_COMMAND,
                POWER_KEY_PRESS_EVENT_REQUEST_COMMAND,
                powerKeyPressEventReceiver);
    }

    private List<IVehiclePowerServiceStateListener> createVpsStateListeners() {
        List<IVehiclePowerServiceStateListener> vehiclePowerServiceStateListeners =
                new ArrayList<>();
        mIgnitionControlVpsListener = new IgnitionControlVpsListener(mIgnitionCounter);
        SelfRebootProcessorVpsListener listenerSelfRebootProcessor =
                new SelfRebootProcessorVpsListener(mSelfRebootProcessor);
        mVpsManagerControlVpsListener =
                new VpsManagerControlVpsListener(
                        mExtendedServiceManagerAdapter.getVehiclePowerServiceManager(),
                        mEarlySequenceVpsNotificator);
        LocationControlVpsListener listenerLocationControl =
                new LocationControlVpsListener(mLocationControl, mLocationConfigProvider);
        OtaLockProcessorVpsListener listenerOtaLockProcessor =
                new OtaLockProcessorVpsListener(mOtaLockStateProcessor, mOtaLockConfigProvider);
        mIsmLockProcessorVpsListener = new IsmLockProcessorVpsListener(mCpuCommSubscription);
        vehiclePowerServiceStateListeners.add(mIgnitionControlVpsListener);
        mLoadShedInfotainmentStateProcessor =
                new LoadShedInfotainmentStateProcessor(mInfotainmentStateVcpuInputProcessor);
        ShutdownCancelCompletionVpsListener listenerShutdownCancelCompletion =
                new ShutdownCancelCompletionVpsListener(mCpuComAdapter, mCpuCommandFactory);
        vehiclePowerServiceStateListeners.add(mPopupRestrictionControlProcessor);
        vehiclePowerServiceStateListeners.add(mECallErrorStatusProcessor);
        vehiclePowerServiceStateListeners.add(listenerSelfRebootProcessor);
        vehiclePowerServiceStateListeners.add(listenerOtaLockProcessor);
        vehiclePowerServiceStateListeners.add(mIsmStateMachine);
        vehiclePowerServiceStateListeners.add(listenerLocationControl);
        vehiclePowerServiceStateListeners.add(mLcdErrorProcessor);
        vehiclePowerServiceStateListeners.add(mSplashscreenControlProcessor);
        vehiclePowerServiceStateListeners.add(mWirelessStateMachine);
        vehiclePowerServiceStateListeners.add(mScreenOffInfotainmentStateProcessor);
        vehiclePowerServiceStateListeners.add(mIsmLockProcessorVpsListener);
        /* mLoadShedInfotainmentStateProcessor have to be after mIsmLockProcessorVpsListener */
        vehiclePowerServiceStateListeners.add(mLoadShedInfotainmentStateProcessor);
        vehiclePowerServiceStateListeners.add(mAntitheftControlProcessor);
        vehiclePowerServiceStateListeners.add(mFullHmiDisplayStatusController);
        vehiclePowerServiceStateListeners.add(listenerShutdownCancelCompletion);
        vehiclePowerServiceStateListeners.add(mConnectionManagerAdapter);
        vehiclePowerServiceStateListeners.add(mFotaUpdateStateProcessor);
        vehiclePowerServiceStateListeners.add(mTbmFotaUpdateStatusProcessor);
        vehiclePowerServiceStateListeners.add(mUsbMapRequestProcessor);
        vehiclePowerServiceStateListeners.add(mMotaStatusProcessor);
        vehiclePowerServiceStateListeners.add(mSecondAppPopupStatusProcessor);
        vehiclePowerServiceStateListeners.add(mShutDownTimerRequestStatusProcessor);
        vehiclePowerServiceStateListeners.add(mRearCameraDisplayStateProcessor);
        vehiclePowerServiceStateListeners.add(mVpsManagerControlVpsListener);
        vehiclePowerServiceStateListeners.add(mInteractionRequestSender);

        return vehiclePowerServiceStateListeners;
    }

    private void createIsmHalAdapter() {
        HuStatusRequest huStatusRequest = new HuStatusRequest(mCpuComAdapter, mCpuCommandFactory);

        mBootDaemonStatusProcessor = new BootDaemonStatusProcessor();
        mBootDaemonStatusProcessor.addListener(mIsmStateMachine);
        mBootDaemonStatusProcessor.addListener(huStatusRequest);
        mBootDaemonStatusProcessor.addListener(mShutdownAnimationController);
        mBootDaemonStatusProcessor.addListener(mEikScreenOffNotificationReceiver);
    }
}
