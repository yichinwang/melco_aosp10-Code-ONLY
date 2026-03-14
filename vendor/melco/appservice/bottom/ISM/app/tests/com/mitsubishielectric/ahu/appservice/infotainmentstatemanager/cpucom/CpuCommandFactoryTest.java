package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import static org.hamcrest.CoreMatchers.instanceOf;
import static org.junit.Assert.*;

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
import org.junit.Before;
import org.junit.Test;

public class CpuCommandFactoryTest {
    private CpuCommandFactory uut;

    @Before
    public void setUp() {
        uut = new CpuCommandFactory();
    }

    @Test
    public void createVcpuActivationTypeCommand() {
        CpuCommand command = uut.createVcpuActivationTypeCommand();
        assertThat(command, instanceOf(VcpuActivationTypeCommand.class));
    }

    @Test
    public void createInteractionRequestCommand() {
        CpuCommand command = uut.createInteractionRequestCommand();
        assertThat(command, instanceOf(InteractionStatusRequestCommand.class));
    }

    @Test
    public void createECallCommand() {
        CpuCommand command = uut.createECallStatusCommand(EECallStatus.PRIVATE_ON);
        assertThat(command, instanceOf(ECallCommand.class));
    }

    @Test
    public void createACallCommand() {
        CpuCommand command = uut.createACallStatusCommand(EACallStatus.ON);
        assertThat(command, instanceOf(ACallCommand.class));
    }

    @Test
    public void createFotaUpdateStateCommand() {
        CpuCommand command = uut.createFotaUpdateStateCommand(EFotaUpdateState.AVAILABLE);
        assertThat(command, instanceOf(FotaUpdateCommand.class));
    }

    @Test
    public void createSwitchDoorCommand() {
        CpuCommand command = uut.createSwitchDoorCommand(ESwitchOffDoorMode.OFF);
        assertThat(command, instanceOf(SwitchDoorCommand.class));
    }

    @Test
    public void createAutoSwitchOnCommand() {
        CpuCommand command = uut.createAutoSwitchOnCommand(EAutoSwitchOnMode.RECALL_LAST);
        assertThat(command, instanceOf(AutoSwitchOnCommand.class));
    }

    @Test
    public void createSwitchOffTimeoutCommand() {
        CpuCommand command = uut.createSwitchOffTimeoutCommand(ESwitchOffTimeout.MIN00);
        assertThat(command, instanceOf(SwitchOffTimeoutCommand.class));
    }

    @Test
    public void createSwitchOffTimeoutCommandFromInt() {
        CpuCommand command = uut.createSwitchOffTimeoutCommand(10);
        assertThat(command, instanceOf(SwitchOffTimeoutCommand.class));
    }

    @Test
    public void createPhoneDisplayStateCommand() {
        CpuCommand command = uut.createPhoneDisplayStateCommand(EPhoneDisplayState.HIDE);
        assertThat(command, instanceOf(PhoneDisplayCommand.class));
    }

    @Test
    public void createPhoneCallStateCommand() {
        CpuCommand command = uut.createPhoneCallStateCommand(EPhoneCallState.ACTIVE);
        assertThat(command, instanceOf(PhoneCallCommand.class));
    }

    @Test
    public void createPowerOffStateCommand() {
        CpuCommand command = uut.createPowerOffStateCommand(EPowerOffState.NOT_POWER_OFF);
        assertThat(command, instanceOf(PowerOffStatusCommand.class));
    }

    @Test
    public void createSplashscreenDisplayStateCommand() {
        CpuCommand command =
                uut.createSplashscreenDisplayStateCommand(
                        ESplashscreenState.SPLASH_SCREEN_NOT_DISPLAYED);
        assertThat(command, instanceOf(SplashscreenDisplayCommand.class));
    }

    @Test
    public void createDisplayStateCommand() {
        CpuCommand command = uut.createDisplayStateCommand(false);
        assertThat(command, instanceOf(DisplayStatusCommand.class));
    }

    @Test
    public void createSelfRebootStateCommand() {
        CpuCommand command =
                uut.createSelfRebootStateCommand(ESelfRebootState.SELF_REBOOT_NOT_NEEDED);
        assertThat(command, instanceOf(SelfRebootCommand.class));
    }

    @Test
    public void createOtaLockStateCommand() {
        CpuCommand command = uut.createOtaLockStateCommand(EOtaLockState.OFF);
        assertThat(command, instanceOf(OtaLockCommand.class));
    }

    @Test
    public void createLcdErrorRequestCommand() {
        CpuCommand command = uut.createLcdErrorBacklightRequestCommand();
        assertThat(command, instanceOf(LcdErrorBacklightRequestCommand.class));
    }

    @Test
    public void createShutdownRequestCommand() {
        CpuCommand command = uut.createShutdownRequestCommand(true);
        assertThat(command, instanceOf(ShutdownRequestCommand.class));
    }

    @Test
    public void createMainHuStatusRequestCommand() {
        CpuCommand command = uut.createMainHuStatusRequestCommand();
        assertThat(command, instanceOf(MainHuStatusRequestCommand.class));
    }

    @Test
    public void createECallErrorCommand() {
        CpuCommand command = uut.createECallErrorStatusCommand(EECallErrorStatus.ON);
        assertThat(command, instanceOf(ECallErrorCommand.class));
    }

    @Test
    public void createShutdownAnimationStateCommandShow() {
        CpuCommand command = uut.createShutdownAnimationStateCommand(true);
        assertThat(command, instanceOf(ShutdownAnimationStateCommand.class));
    }

    @Test
    public void createShutdownAnimationStateCommandHide() {
        CpuCommand command = uut.createShutdownAnimationStateCommand(false);
        assertThat(command, instanceOf(ShutdownAnimationStateCommand.class));
    }

    @Test
    public void createSecondAppPopupStatusCommand() {
        CpuCommand command = uut.createSecondAppPopupStatusCommand(ESecondAppPopupStatus.DISPLAY);
        assertThat(command, instanceOf(SecondAppPopupStatusCommand.class));
    }

    @Test
    public void createShutDownTimerRequestStatusCommand() {
        CpuCommand command =
                uut.createShutDownTimerRequestStatusCommand(EShutDownTimerRequest.NO_WAIT);
        assertThat(command, instanceOf(ShutDownTimerRequestStatusCommand.class));
    }

    @Test
    public void createGeolocatioPopupStatusCommand() {
        CpuCommand command = uut.createGeolocationPopupStatusCommand(EGeolocationPopupStatus.HIDE);
        assertThat(command, instanceOf(GeolocationPopupStatusCommand.class));
    }

    @Test
    public void createShutdownCancelCompletion() {
        CpuCommand command = uut.createShutdownCancelCompletionCommand();
        assertThat(command, instanceOf(ShutdownCancelCompletionCommand.class));
    }

    @Test
    public void createTbmFotaUpdateCommandTestAvailable() {
        CpuCommand command = uut.createTbmFotaUpdateCommand(ETbmFotaUpdateStatus.AVAILABLE);
        assertThat(command, instanceOf(TbmFotaUpdateCommand.class));
    }

    @Test
    public void createTbmFotaUpdateCommandTestNotAvailable() {
        CpuCommand command = uut.createTbmFotaUpdateCommand(ETbmFotaUpdateStatus.NOT_AVAILABLE);
        assertThat(command, instanceOf(TbmFotaUpdateCommand.class));
    }

    @Test
    public void createTbmFotaPopupShowCommandTest() {
        CpuCommand command = uut.createTbmFotaPopupCommand(ETbmFotaPopupStatus.SHOW);
        assertThat(command, instanceOf(TbmFotaPopupCommand.class));
    }

    @Test
    public void createTbmFotaPopupHideCommandTest() {
        CpuCommand command = uut.createTbmFotaPopupCommand(ETbmFotaPopupStatus.HIDE);
        assertThat(command, instanceOf(TbmFotaPopupCommand.class));
    }

    @Test
    public void createUsbMapUpdateCommandTestAvailable() {
        CpuCommand command = uut.createUsbMapUpdateCommand(EUsbMapUpdate.AVAILABLE);
        assertThat(command, instanceOf(UsbMapUpdateCommand.class));
    }

    @Test
    public void createUsbMapUpdateCommandTestNotAvailable() {
        CpuCommand command = uut.createUsbMapUpdateCommand(EUsbMapUpdate.NOT_AVAILABLE);
        assertThat(command, instanceOf(UsbMapUpdateCommand.class));
    }

    @Test
    public void createMotaUpdateCommandTestAvailable() {
        CpuCommand command = uut.createMotaUpdateCommand(EMotaUpdateStatus.AVAILABLE);
        assertThat(command, instanceOf(MotaUpdateCommand.class));
    }

    @Test
    public void createMotaUpdateCommandTestNotAvailable() {
        CpuCommand command = uut.createMotaUpdateCommand(EMotaUpdateStatus.NOT_AVAILABLE);
        assertThat(command, instanceOf(MotaUpdateCommand.class));
    }

    @Test
    public void createHvacPopupStatusCommandWithShowStatus() {
        CpuCommand command = uut.createHvacPopupStatusCommand(EHvacPopupStatus.SHOW);
        assertThat(command, instanceOf(HvacPopupStatusCommand.class));
    }

    @Test
    public void createHvacPopupStatusCommandWithHideStatus() {
        CpuCommand command = uut.createHvacPopupStatusCommand(EHvacPopupStatus.HIDE);
        assertThat(command, instanceOf(HvacPopupStatusCommand.class));
    }

    @Test
    public void createDoorStatusGetRequestCommand() {
        CpuCommand command = uut.createDoorStatusGetRequestCommand();
        assertThat(command, instanceOf(DoorStatusGetRequestCommand.class));
    }
}
