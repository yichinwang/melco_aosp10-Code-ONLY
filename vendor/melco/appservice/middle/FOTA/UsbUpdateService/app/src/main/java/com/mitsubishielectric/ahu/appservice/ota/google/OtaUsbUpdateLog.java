package com.mitsubishielectric.ahu.appservice.ota.google;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog.*;

import java.util.List;

import static java.util.Arrays.asList;

public final class OtaUsbUpdateLog {
    public static final class LogID {
        // UsbUpdateService
        public static final Integer OnStartCommandEnter          = 101;
        public static final Integer CurrentVCPUMode              = 102;
        public static final Integer OnVCPUModeRequestError       = 103;

        // Mediator
        public static final Integer CheckUpdateFileSize          = 125;
        public static final Integer InstallationRequestResult    = 126;
        public static final Integer InstallationRequestListener  = 127;
        public static final Integer HmiEventLog                  = 128;
        public static final Integer OnUsbDetachError             = 151;
        public static final Integer CopyFileError                = 152;
        public static final Integer OnUpdateError                = 157;
        public static final Integer SelfReboot                   = 158;
        public static final Integer UpdatePackageIgnored         = 159;
        public static final Integer OnUsbDetach                  = 160;
        public static final Integer UsbMountPath                 = 161;
        public static final Integer UpdateFileNotFound           = 162;
        public static final Integer ExternalStoragePermission    = 163;
        public static final Integer UpdateFileReadingIOException = 164;
        public static final Integer UpdateFileCopyingStarted     = 165;
        public static final Integer UpdateFileCopyingFinished    = 166;
        public static final Integer WrongUpdateFilePath          = 167;
        public static final Integer WhatsNewText                 = 168;
        public static final Integer OnBootCompleted              = 170;
        public static final Integer LDTVCPUUpdate                = 174;
        public static final Integer WaitingForRVCStateChange     = 175;
        public static final Integer FactoryResetRequired         = 176;
        public static final Integer LockedByWiFiInstallation     = 177;
        public static final Integer AutoUpdateIsEnabled          = 178;
        public static final Integer DisableAutoUpdate            = 179;
        public static final Integer IgnoreCancelFromHMI          = 180;

        // Unpacker
        public static final Integer SwdlException                = 251;
        public static final Integer UnpackerInitException        = 252;
        public static final Integer UnpackerIOException          = 253;

        // PBLModeMediator
        public static final Integer SWVersionUpdated             = 301;
        public static final Integer SWVersionUpdateFailed        = 302;
        public static final Integer VCPUUpdateProgress           = 303;
        public static final Integer VCPUUpdateError              = 304;
        public static final Integer GoingToReboot                = 305;
        public static final Integer UsbStorageDetected           = 306;
        public static final Integer StorageUpdateFileNotFound    = 307;
        public static final Integer CopyingUpdateFile            = 309;
        public static final Integer FileWasCopied                = 310;
        public static final Integer UnknownPath                  = 311;
        public static final Integer RecoveryIsLocked             = 312;
        public static final Integer UnexpectedPhase              = 313;

        // SystemStateProxy
        public static final Integer SystemStateProxy             = 350;

        // UpdateSync
        public static final Integer FinishRemoteException        = 401;
        public static final Integer SynchronizeIgnored           = 403;
        public static final Integer Synchronize                  = 404;
        public static final Integer ISMTimed                     = 405;
        public static final Integer UnsubSysStateRemoteException = 406;
        public static final Integer FinishSyncFromBToA           = 411;
        public static final Integer FinishSyncFromAToB           = 412;
        public static final Integer ABSlotAreDefault             = 413;
        public static final Integer SyncFromToOnVersion          = 414;
        public static final Integer SlotADefaultVersion          = 415;
        public static final Integer SlotBDefaultVersion          = 416;
        public static final Integer CompareBWithA                = 417;
        public static final Integer CompareAWithB                = 418;
        public static final Integer ISMSTANDBY                   = 419;

        // BootReceiver
        public static final Integer BootCompletedIntent          = 450;

        // AbstractState
        public static final Integer AbstractState                = 460;
        public static final Integer AbstractStateError           = 461;

        // UsbUpdateGeneral
        public static final Integer UsbUpdateGeneral             = 470;
    }

    public static List<LogFormat> logMessageFormats = asList(
        // UsbUpdateService
        new LogFormat(LogID.OnStartCommandEnter,
            "UsbUpdateService: OnStartCommand"),
        new LogFormat(LogID.CurrentVCPUMode,
            "UsbUpdateService: Current VCPU mode: %s",
            asList(new DisplayTypeString(128, "Mode"))),
        new LogFormat(LogID.OnVCPUModeRequestError,
            "UsbUpdateService: error has occurred on VCPU mode request"),

        // USBUpdateSM
        new LogFormat(LogID.CheckUpdateFileSize,
            "USBUpdateSM: Check update file size result: %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.InstallationRequestResult,
            "USBUpdateSM: Installation request to arbiter service, installation %s allowed",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.InstallationRequestListener,
            "USBUpdateSM: IInstallationRequestApprovalListener event: %s",
            asList(new DisplayTypeString(128, "Result"))),
        new LogFormat(LogID.HmiEventLog,
            "USBUpdateSM: Hmi event %s",
            asList(new DisplayTypeString(128, "Event"))),
        new LogFormat(LogID.OnUsbDetachError,
            "USBUpdateSM: onUSBDetach errorMessageToHMI"),
        new LogFormat(LogID.CopyFileError,
            "USBUpdateSM: Can't copy files to the board"),
        new LogFormat(LogID.OnUpdateError,
            "USBUpdateSM: OnUpdateError message: %s, code: %d",
            asList(new DisplayTypeString(128, "Message"),
                        new DisplayTypeDecInt("Error code"))),
        new LogFormat(LogID.SelfReboot,
            "USBUpdateSM: Board going to reboot after %d msecs",
            asList(new DisplayTypeDecInt("Time, ms"))),
        new LogFormat(LogID.UpdatePackageIgnored,
            "USBUpdateSM: Update package ignored"),
        new LogFormat(LogID.OnUsbDetach,
            "USBUpdateSM: OnUsbDetach()"),
        new LogFormat(LogID.UsbMountPath,
            "USBUpdateSM: USB mount path: %s",
            asList(new DisplayTypeString(128, "Path"))),
        new LogFormat(LogID.UpdateFileNotFound,
            "USBUpdateSM: USB drive doesn't contain required update file"),
        new LogFormat(LogID.ExternalStoragePermission,
            "USBUpdateSM: Not granted permission to read external storage"),
        new LogFormat(LogID.UpdateFileReadingIOException,
            "USBUpdateSM: Unable to read USB drive. %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.UpdateFileCopyingStarted,
            "USBUpdateSM: Copying update file %s",
            asList(new DisplayTypeString(128, "Files"))),
        new LogFormat(LogID.UpdateFileCopyingFinished,
            "USBUpdateSM: File %s was copied",
            asList(new DisplayTypeString(128, "File"))),
        new LogFormat(LogID.WrongUpdateFilePath,
            "USBUpdateSM: Can't copy update file, path is unknown"),
        new LogFormat(LogID.WhatsNewText,
            "USBUpdateSM: WhatsNew %s",
            asList(new DisplayTypeString(128, "Text"))),
        new LogFormat(LogID.OnBootCompleted,
            "USBUpdateSM: OnBootCompleted()"),
        new LogFormat(LogID.LDTVCPUUpdate,
            "USBUpdateSM: Use LDT for VCPU update"),
        new LogFormat(LogID.WaitingForRVCStateChange,
            "USBUpdateSM: Reboot can't be performed while rear camera surface is displayed"),
        new LogFormat(LogID.FactoryResetRequired,
            "USBUpdateSM: Reboot_RecoveryMode file detected, sending ACTION_FACTORY_RESET"),
        new LogFormat(LogID.LockedByWiFiInstallation,
            "USBUpdateSM: USB update may not be performed during WIFI installation"),
        new LogFormat(LogID.AutoUpdateIsEnabled,
            "USBUpdateSM: Auto update enabled"),
        new LogFormat(LogID.DisableAutoUpdate,
            "USBUpdateSM: Disable auto update"),
        new LogFormat(LogID.IgnoreCancelFromHMI,
            "USBUpdateSM: Auto update in progress, ignore cancel from HMI"),

        // Unpacker
        new LogFormat(LogID.SwdlException,
            "Unpacker: SecurePackageHandler init exception. %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.UnpackerInitException,
            "Unpacker: Unpacker init exception. %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.UnpackerIOException,
            "Unpacker: Unpacker IO exception. %s",
            asList(new DisplayTypeString(128, "Error"))),

        // PBLModeMediator
        new LogFormat(LogID.SWVersionUpdated,
            "PBLModeMediator: %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.SWVersionUpdateFailed,
            "PBLModeMediator: Failed to update %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.VCPUUpdateProgress,
            "PBLModeMediator: VCPU update progress = %d, phase = %d",
            asList(new DisplayTypeDecInt("Progress"),
                        new DisplayTypeDecInt("Phase"))),
        new LogFormat(LogID.VCPUUpdateError,
            "PBLModeMediator: VCPU update error = %d, %s",
            asList(new DisplayTypeDecInt("Error code"),
                        new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.GoingToReboot,
            "PBLModeMediator: Board going to reboot after %d msecs",
            asList(new DisplayTypeDecInt("Time, ms"))),
        new LogFormat(LogID.UsbStorageDetected,
            "PBLModeMediator: USB mount path - %s",
            asList(new DisplayTypeString(128, "Path"))),
        new LogFormat(LogID.StorageUpdateFileNotFound,
            "PBLModeMediator: USB drive doesn't contain required update file"),
        new LogFormat(LogID.CopyingUpdateFile,
            "PBLModeMediator: Copying update file %s",
            asList(new DisplayTypeString(128, "Files"))),
        new LogFormat(LogID.FileWasCopied,
            "PBLModeMediator: File was copied to %s",
            asList(new DisplayTypeString(128, "Destination"))),
        new LogFormat(LogID.UnknownPath,
            "PBLModeMediator: Cant copy update file, path is unknown"),
        new LogFormat(LogID.RecoveryIsLocked,
            "PBLModeMediator: V-CPU Recovery is locked by FOTA"),
        new LogFormat(LogID.UnexpectedPhase,
            "Got unexpected VCPU installation phase"),

        // SystemStateProxy
        new LogFormat(LogID.SystemStateProxy,
            "SystemStateProxy: current state %s",
            asList(new DisplayTypeString(128, "SystemState"))),

        // UpdateSync
        new LogFormat(LogID.FinishRemoteException,
            "UpdateSync: ISM fotaUpdateStateChanged remote exception %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.SynchronizeIgnored,
            "UpdateSync: synchronize() already in progresss"),
        new LogFormat(LogID.Synchronize,
            "UpdateSync: synchronize()"),
        new LogFormat(LogID.ISMTimed,
            "UpdateSync: ISM Timed callback"),
        new LogFormat(LogID.UnsubSysStateRemoteException,
            "UpdateSync: ISM unsubscribeSystemState remote exception %s",
            asList(new DisplayTypeString(128, "Error"))),
        new LogFormat(LogID.FinishSyncFromBToA,
            "UpdateSync: Finish sync from slot B to slot A on version %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.FinishSyncFromAToB,
            "UpdateSync: Finish sync from slot A to slot B on version %s",
            asList(new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.ABSlotAreDefault,
            "UpdateSync: MCPU AB slot version are default no need sync"),
        new LogFormat(LogID.SyncFromToOnVersion,
            "UpdateSync: Start sync from slot %d to slot %d to version %s",
            asList(new DisplayTypeDecInt("From slot"),
                        new DisplayTypeDecInt("To slot"),
                        new DisplayTypeString(128, "Version"))),
        new LogFormat(LogID.SlotADefaultVersion,
            "UpdateSync: Default version on slot A"),
        new LogFormat(LogID.SlotBDefaultVersion,
            "UpdateSync: Default version on slot B"),
        new LogFormat(LogID.CompareBWithA,
            "UpdateSync: Compare slot B with slot A result=%d",
            asList(new DisplayTypeDecInt("Result"))),
        new LogFormat(LogID.CompareAWithB,
            "UpdateSync: Compare slot A with slot B result=%d",
            asList(new DisplayTypeDecInt("Result"))),
        new LogFormat(LogID.ISMSTANDBY,
            "UpdateSync: ISM STANDBY callback"),

        // BootReceiver
        new LogFormat(LogID.BootCompletedIntent,
            "BootReceiver: onReceive() BootCompletedIntent"),

        // AbstractState
        new LogFormat(LogID.AbstractState,
            "AbstractState: %s",
            asList(new DisplayTypeString(128, "Message"))),
        new LogFormat(LogID.AbstractStateError,
                "AbstractState: error: %s",
                asList(new DisplayTypeString(128, "LogError"))),

            // UsbUpdateGeneral
        new LogFormat(LogID.UsbUpdateGeneral,
            "UsbUpdate: %s",
            asList(new DisplayTypeString(128, "Message")))
    );
}
