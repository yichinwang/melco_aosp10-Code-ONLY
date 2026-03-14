package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAutoSwitchOnMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EFotaUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EHvacPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EMotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EOtaLockState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPowerOffState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESecondAppPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESelfRebootState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EShutDownTimerRequest;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESplashscreenState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffDoorMode;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESwitchOffTimeout;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaUpdateStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public class CpuCommandFactory implements ICpuCommandFactory {
    @Override
    public CpuCommand createVcpuActivationTypeCommand() {
        return new VcpuActivationTypeCommand();
    }

    @Override
    public CpuCommand createInteractionRequestCommand() {
        return new InteractionStatusRequestCommand();
    }

    @Override
    public CpuCommand createECallStatusCommand(EECallStatus eCallStatus) {
        return new ECallCommand(eCallStatus);
    }

    @Override
    public CpuCommand createECallErrorStatusCommand(EECallErrorStatus eCallErrorStatus) {
        return new ECallErrorCommand(eCallErrorStatus);
    }

    @Override
    public CpuCommand createACallStatusCommand(EACallStatus aCallStatus) {
        return new ACallCommand(aCallStatus);
    }

    @Override
    public CpuCommand createFotaUpdateStateCommand(EFotaUpdateState fotaUpdateState) {
        return new FotaUpdateCommand(fotaUpdateState);
    }

    @Override
    public CpuCommand createOtaLockStateCommand(EOtaLockState otaLockState) {
        return new OtaLockCommand(otaLockState);
    }

    @Override
    public CpuCommand createSwitchDoorCommand(ESwitchOffDoorMode switchOffDoorMode) {
        return new SwitchDoorCommand(switchOffDoorMode);
    }

    @Override
    public CpuCommand createAutoSwitchOnCommand(EAutoSwitchOnMode autoSwitchOnMode) {
        return new AutoSwitchOnCommand(autoSwitchOnMode);
    }

    @Override
    public CpuCommand createSwitchOffTimeoutCommand(ESwitchOffTimeout switchOffTimeout) {
        return new SwitchOffTimeoutCommand(switchOffTimeout);
    }

    @Override
    public CpuCommand createSwitchOffTimeoutCommand(int switchOffTimeout) {
        return new SwitchOffTimeoutCommand(switchOffTimeout);
    }

    @Override
    public CpuCommand createPhoneDisplayStateCommand(EPhoneDisplayState phoneDisplayState) {
        return new PhoneDisplayCommand(phoneDisplayState);
    }

    @Override
    public CpuCommand createPhoneCallStateCommand(EPhoneCallState phoneCallState) {
        return new PhoneCallCommand(phoneCallState);
    }

    @Override
    public CpuCommand createPowerOffStateCommand(EPowerOffState powerOffState) {
        return new PowerOffStatusCommand(powerOffState);
    }

    @Override
    public CpuCommand createSplashscreenDisplayStateCommand(
            ESplashscreenState splashScreenDisplayState) {
        return new SplashscreenDisplayCommand(splashScreenDisplayState);
    }

    @Override
    public CpuCommand createDisplayStateCommand(boolean blackScreenState) {
        return new DisplayStatusCommand(blackScreenState);
    }

    @Override
    public CpuCommand createSelfRebootStateCommand(ESelfRebootState selfRebootState) {
        return new SelfRebootCommand(selfRebootState);
    }

    @Override
    public CpuCommand createLcdErrorBacklightRequestCommand() {
        return new LcdErrorBacklightRequestCommand();
    }

    @Override
    public CpuCommand createShutdownRequestCommand(boolean isOn) {
        return new ShutdownRequestCommand(isOn);
    }

    @Override
    public CpuCommand createMainHuStatusRequestCommand() {
        return new MainHuStatusRequestCommand();
    }

    @Override
    public CpuCommand createShutdownAnimationStateCommand(boolean showHide) {
        return new ShutdownAnimationStateCommand(showHide);
    }

    @Override
    public CpuCommand createSecondAppPopupStatusCommand(
            ESecondAppPopupStatus secondAppPopupStatus) {
        return new SecondAppPopupStatusCommand(secondAppPopupStatus);
    }

    @Override
    public CpuCommand createShutDownTimerRequestStatusCommand(
            EShutDownTimerRequest shutDownTimerRequest) {
        return new ShutDownTimerRequestStatusCommand(shutDownTimerRequest);
    }

    @Override
    public CpuCommand createGeolocationPopupStatusCommand(
            EGeolocationPopupStatus geolocationPopupStatus) {
        return new GeolocationPopupStatusCommand(geolocationPopupStatus);
    }

    @Override
    public CpuCommand createShutdownCancelCompletionCommand() {
        return new ShutdownCancelCompletionCommand();
    }

    @Override
    public CpuCommand createTbmFotaUpdateCommand(ETbmFotaUpdateStatus status) {
        return new TbmFotaUpdateCommand(status);
    }

    @Override
    public CpuCommand createTbmFotaPopupCommand(ETbmFotaPopupStatus status) {
        return new TbmFotaPopupCommand(status);
    }

    @Override
    public CpuCommand createUsbMapUpdateCommand(EUsbMapUpdate status) {
        return new UsbMapUpdateCommand(status);
    }

    @Override
    public CpuCommand createMotaUpdateCommand(EMotaUpdateStatus status) {
        return new MotaUpdateCommand(status);
    }

    @Override
    public CpuCommand createHvacPopupStatusCommand(EHvacPopupStatus status) {
        return new HvacPopupStatusCommand(status);
    }

    @Override
    public CpuCommand createDoorStatusGetRequestCommand() {
        return new DoorStatusGetRequestCommand();
    }
}
