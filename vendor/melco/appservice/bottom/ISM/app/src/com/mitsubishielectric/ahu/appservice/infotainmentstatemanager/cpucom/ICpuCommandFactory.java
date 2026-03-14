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

/** This interface is responsible for creation of scpecific CpuCommands */
public interface ICpuCommandFactory {
    /**
     * Creates CpuCommand to request V-CPU activation type from V-CPU
     *
     * @return CpuCommand with provided data
     */
    CpuCommand createVcpuActivationTypeCommand();
    /**
     * Creates CpuCommand to request interaction status from V-CPU
     *
     * @return CpuCommand with provided data
     */
    CpuCommand createInteractionRequestCommand();
    /**
     * Creates CpuCommand with info about switch off door status
     *
     * @param switchOffDoorMode state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createSwitchDoorCommand(ESwitchOffDoorMode switchOffDoorMode);
    /**
     * Creates CpuCommand with info about auto switch on status
     *
     * @param autoSwitchOnMode state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createAutoSwitchOnCommand(EAutoSwitchOnMode autoSwitchOnMode);
    /**
     * Creates CpuCommand with info about switch off timeout
     *
     * @param switchOffTimeout to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createSwitchOffTimeoutCommand(ESwitchOffTimeout switchOffTimeout);
    /**
     * Creates CpuCommand with info about switch off timeout based on received integer value
     *
     * @param switchOffTimeout to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createSwitchOffTimeoutCommand(int switchOffTimeout);
    /**
     * Creates CpuCommand with info about E-Call status
     *
     * @param eCallStatus status to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createECallStatusCommand(EECallStatus eCallStatus);
    /**
     * Creates CpuCommand with info about E-Call Error status
     *
     * @param eCallErrorStatus status to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createECallErrorStatusCommand(EECallErrorStatus eCallErrorStatus);
    /**
     * Creates CpuCommand with info about A-Call status
     *
     * @param aCallStatus status to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createACallStatusCommand(EACallStatus aCallStatus);
    /**
     * Creates CpuCommand with info about FOTA update state
     *
     * @param fotaUpdateState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createFotaUpdateStateCommand(EFotaUpdateState fotaUpdateState);
    /**
     * Creates CpuCommand with info about OTA lock state
     *
     * @param otaLockState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createOtaLockStateCommand(EOtaLockState otaLockState);
    /**
     * Creates CpuCommand with info about phone display state
     *
     * @param phoneDisplayState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createPhoneDisplayStateCommand(EPhoneDisplayState phoneDisplayState);
    /**
     * Creates CpuCommand with info about phone call state
     *
     * @param phoneCallState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createPhoneCallStateCommand(EPhoneCallState phoneCallState);
    /**
     * Creates CpuCommand with info about result of the "System Power Off" Popup
     *
     * @param powerOffState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createPowerOffStateCommand(EPowerOffState powerOffState);

    /**
     * Creates CpuCommand with info about splashScreen display state
     *
     * @param splashscreenDisplayState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createSplashscreenDisplayStateCommand(ESplashscreenState splashscreenDisplayState);

    /**
     * Creates CpuCommand with info about black screen display state
     *
     * @param blackScreenState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createDisplayStateCommand(boolean blackScreenState);

    /**
     * Creates CpuCommand with info about self reboot necessity
     *
     * @param selfRebootState state to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createSelfRebootStateCommand(ESelfRebootState selfRebootState);
    /**
     * Creates CpuCommand to request V-Cpu to dim brightness in case of LCD error
     *
     * @return CpuCommand
     */
    CpuCommand createLcdErrorBacklightRequestCommand();
    /**
     * Creates CpuCommand to request V-Cpu to suspend
     *
     * @return CpuCommand
     */
    CpuCommand createShutdownRequestCommand(boolean isOn);
    /**
     * Creates CpuCommand to request HU update from V-Cpu
     *
     * @return CpuCommand
     */
    CpuCommand createMainHuStatusRequestCommand();
    /**
     * Creates CpuCommand to notify V-Cpu that shutdown animation shown or hide
     *
     * @param showHide describe animation status. True - show. False - Hide
     * @return CpuCommand
     */
    CpuCommand createShutdownAnimationStateCommand(boolean showHide);
    /**
     * Creates CpuCommand with info about second app popup status change
     *
     * @param secondAppPopupStatus status to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createSecondAppPopupStatusCommand(ESecondAppPopupStatus secondAppPopupStatus);
    /**
     * Creates CpuCommand with info about second app popup status change
     *
     * @param shutDownTimerRequest status to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createShutDownTimerRequestStatusCommand(EShutDownTimerRequest shutDownTimerRequest);

    /**
     * Creates CpuCommand with info about geolocation popup status change
     *
     * @param geolocationPopupStatus status to be placed in CpuCommand
     * @return CpuCommand with provided data
     */
    CpuCommand createGeolocationPopupStatusCommand(EGeolocationPopupStatus geolocationPopupStatus);

    /**
     * Creates CpuCommand that informs VCPU about Shutdown cancel completion
     *
     * @return CpuCommand
     */
    CpuCommand createShutdownCancelCompletionCommand();

    /**
     * Creates CpuCommand that informs VCPU about TBM FOTA Update Status Change
     *
     * @param status - the current status of TBM FOTA Uptade
     * @return CpuCommand
     */
    CpuCommand createTbmFotaUpdateCommand(ETbmFotaUpdateStatus status);

    /**
     * Creates CpuCommand that informs VCPU about TBM FOTA Popup Status Change
     *
     * @param status - the current status of TBM FOTA Popup
     * @return CpuCommand
     */
    CpuCommand createTbmFotaPopupCommand(ETbmFotaPopupStatus status);

    /**
     * Creates CpuCommand that informs VCPU about USB Map Update Status Change
     *
     * @param status - the current status of USB Map Update
     * @return CpuCommand
     */
    CpuCommand createUsbMapUpdateCommand(EUsbMapUpdate status);

    /**
     * Creates CpuCommand that informs VCPU about MOTA Update Status Change
     *
     * @param status - the current status of MOTA Update
     * @return CpuCommand
     */
    CpuCommand createMotaUpdateCommand(EMotaUpdateStatus status);

    /**
     * Creates CpuCommand that informs VCPU about HVAC popup status change
     *
     * @param status - the current status of HVAC popup
     * @return CpuCommand
     */
    CpuCommand createHvacPopupStatusCommand(EHvacPopupStatus status);

    /**
     * Create CpuCommand to request the value of Door Status from V-CPU
     *
     * @return CpuCommand
     */
    CpuCommand createDoorStatusGetRequestCommand();
}
