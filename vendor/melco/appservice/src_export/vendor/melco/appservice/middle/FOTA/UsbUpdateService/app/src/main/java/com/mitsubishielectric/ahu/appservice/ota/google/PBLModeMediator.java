/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google;

import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.RemoteException;
import android.os.storage.StorageManager;
import android.os.storage.StorageVolume;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ERearCameraDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EVcpuUpdateState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IInfotainmentStateManagerService;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IRearCameraDisplayStateListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IVcpuUpdateStateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.Const;
import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.LogdogAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.UpdateType;
import com.mitsubishielectric.ahu.appservice.ota.common.arbitration.ELockFile;
import com.mitsubishielectric.ahu.appservice.ota.common.bootcontrol.BootControl;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.HMIAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.hmi.IHMIListener;
import com.mitsubishielectric.ahu.appservice.ota.common.ism.ISMAdapter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.BrickCounter;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.FOTAErrorStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.SharedPersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.VersionStore;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.IUnpackListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageVersionInfo;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.IUSBEventListener;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.USBReceiver;
import com.mitsubishielectric.ahu.appservice.ota.common.usb.UsbUpdateFileChecker;
import com.mitsubishielectric.ahu.appservice.ota.common.util.LogToFilesystem;
import com.mitsubishielectric.ahu.appservice.ota.google.copy.UsbCopyServiceAdapter;
import com.mitsubishielectric.ahu.appservice.ota.google.unpack.Unpacker;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static com.mitsubishielectric.ahu.appservice.ota.common.persist.BrickCounter.BRICK_COUNTER_MAX_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.common.Error.ERR_SUCCESS;

/**
 * This is a helper class which is intended to restore VCPU firmware
 * if it was corrupted.
 * Dont try to create main Mediator class if VCPU FW is corrupted
 * or VCPU is in booloader mode.
 */
public class PBLModeMediator implements IUpdateListener,
                                        IUnpackListener,
                                        IUSBEventListener,
                                        IHMIListener {

    private static final long WELCOME_SCREEN_WAIT_TIME_MSEC = 5000;
    private static final long USB_EJECT_WAIT_TIME_MSEC = 50;

    private final String TAG = getClass().getSimpleName();
    private HMIAdapter mHMIAdapter;
    private IUpdater mVCPUUpdater;
    private Unpacker mUnpacker;
    private USBReceiver mUSBReceiver;
    private boolean mUpdateResult;

    private Context mContext;
    private BootControl mBootControl;
    private UpdateType mUpdateType;
    private PackageVersionInfo mPackageInfo;
    private BrickCounter mBrickCounter;
    private Timer mUSBEjectTimer;
    private FOTAErrorStore mErrorStore;
    private VersionStore mVersionStore;

    // Packaged updated file name
    private String mFullPathToUSBUpdateFile = null;
    private boolean mIsVCPUUnpacked = false;
    private boolean mUsbSessionIsStarted = false;

    private boolean mUSBDetach = false;
    private LogdogAdapter mLogdogAdapter;
    private Handler mHandler;
    private final ISMAdapter  mIsmAdapter;
    private final IRearCameraDisplayStateListener mRearCameraDisplayStateListener;

    private UsbCopyServiceAdapter mUsbCopyServiceAdapter;

    private IVcpuUpdateStateListener mVcpuUpdateStateListener = new IVcpuUpdateStateListener.Stub() {
        @Override
        public void onVcpuUpdateStateChanged(EVcpuUpdateState vcpuUpdateState) throws RemoteException {

            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "ISM:onVcpuUpdateStateChanged: " + vcpuUpdateState);
            if (vcpuUpdateState == EVcpuUpdateState.ON) {
                if (isLocalVcpuUpdateAvailable()) {
                    // Install VCPU update from WifiUpdateService dir
                    UAHelper.setUAType(UAHelper.UAType.WIFI);
                    mHandler.postDelayed(() -> mVCPUUpdater.startUnattendedUpdate(
                            mVersionStore.restoreSWVersion(EEcuType.VCPU)), WELCOME_SCREEN_WAIT_TIME_MSEC);
                } else if (isRemovableUsbAvaible()) {
                    // USB drive already attached
                    // Start update after WELCOME_SCREEN_WAIT_TIME_MSEC delay
                    mHandler.postDelayed(() -> usbStorageDetected(getAttachedUsbDrive()), WELCOME_SCREEN_WAIT_TIME_MSEC);
                    // if USB was detached on copy.
                    mUSBReceiver = new USBReceiver(PBLModeMediator.this, mContext);
                } else {
                    // if USB drive is not attached. Wait for USB attach event
                    mUSBReceiver = new USBReceiver(PBLModeMediator.this, mContext);
                }
            } else {
               if (mUSBReceiver != null) {
                   mContext.unregisterReceiver(mUSBReceiver);
                   mUSBReceiver = null;
               }
            }
        }
    };

    public PBLModeMediator(Context c) {
        mContext = c;
        mBootControl = new BootControl();
        mUpdateType = UpdateType.TYPE_USB;
        mUsbCopyServiceAdapter = new UsbCopyServiceAdapter(mContext);
        mUsbCopyServiceAdapter.connect();
        mHMIAdapter = new HMIAdapter(this, mContext);
        mVCPUUpdater = new VCPUUpdater(this, mContext);
        mUnpacker = new Unpacker(this, mContext);
        mBrickCounter = new BrickCounter(new PersistentStore(mContext, mUpdateType));
        mLogdogAdapter = new LogdogAdapter();
        mHandler = new Handler(mContext.getMainLooper());
        mErrorStore = new FOTAErrorStore(SharedPersistentStore.getInstance());
        mIsmAdapter = new PblIsmAdapter();
        mRearCameraDisplayStateListener = new RearCameraDisplayStateListener();
        mVersionStore = new VersionStore(SharedPersistentStore.getInstance(), new BootControl());
    }

    /**
     * Start recovering VCPU FW immediately if USB drive attached to the HeadUnit,
     * otherwise wait for USB attach event and then start VCPU FW recovering update,
     * <p>
     * This is non-interactive update. It cannot be controlled or interrupted by user.
     *
     */
    public void startUnattendedVCPUUpdate() {
        LogToFilesystem.init();
        mBootControl.printBootControlInfo();
        if (!ELockFile.VCPU_RECOVERY_LOCK.isLocked()) {
            // Show welcome screen
            welcomeScreenToHMI();
            // Connect to ISM and wait for V-CPU update status
            mIsmAdapter.connectToISM(mContext);
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.RecoveryIsLocked);
        }
    }

    /**
     * Check removable USB drive
     *
     * @return is removable USB drive available
     */
    private boolean isRemovableUsbAvaible() {
        return getAttachedUsbDrive() != null;
    }

    /**
     * Check whether USB drive already attached to Head Unit
     *
     * @return path to USB drive or <code>null</code> otherwise
     */
    private String getAttachedUsbDrive() {
        String path = null;
        StorageManager storageManager = (StorageManager) mContext.getSystemService(Context.STORAGE_SERVICE);
        if (storageManager != null) {
            for (StorageVolume volume : storageManager.getStorageVolumes()) {
                if (volume.isRemovable()) {
                    path = volume.getPath() + File.separator;
                    break;
                }
            }
        }
        return path;
    }

    /**
     * List of the non secure files that should be available at wifiupdateservoce dir
     * to apply non secure VCPU update
     *
     * @return list of files, needed for VCPU update
     */
    private List<String> generateVcpuFilesNames() {
        final String updateDir = UAHelper.getUpdateDir(UAHelper.UAType.WIFI) + File.separator;
        return IntStream.rangeClosed(1, 3)
                .mapToObj(index -> updateDir + "DlVC_UC" + index + ".bin")
                .collect(Collectors.toList());
    }

    /**
     * Check whether required update file is available
     *
     * @param fileName
     * @return is file valid
     */
    private boolean isUpdateFileAvailable(String fileName) {
        File file = new File(fileName);
        return file.exists() && file.canRead() && !file.isDirectory() && file.length() != 0;
    }

    /**
     * Validete all required nonsecure update  files available on MCPU
     *
     * @return is files ready to update from MCPU
     */
    private boolean isLocalVcpuUpdateAvailable() {
        return generateVcpuFilesNames().stream().allMatch(this::isUpdateFileAvailable);
    }

    private void initUsbSession() {
        mIsVCPUUnpacked = false;
        mUsbSessionIsStarted = true;
        mUSBDetach = false;
    }

    /**
     * Show 'VCPU in PBL mode error' or 'Device is bricked error' popup
     */
    private void welcomeScreenToHMI() {
        if (mBrickCounter.getCount() > BRICK_COUNTER_MAX_VALUE || isLocalVcpuUpdateAvailable()) {
            errorMessageToHMI(genErrMsg(Error.ERROR_UPDATE_BRICKED_VCPU), Error.ERROR_UPDATE_BRICKED_VCPU);
        } else {
            errorMessageToHMI(genErrMsg(Error.ERROR_UPDATE_VCPU_IN_PBL_MODE), Error.ERROR_UPDATE_VCPU_IN_PBL_MODE);
        }
    }

    private String genErrMsg(int errorCode) {
        if (mErrorStore.isErrorStored()) {
             return errorCode + ": " + mErrorStore.get();
        } else {
            return Integer.toString(errorCode);
        }
    }

    // IUpdateListener interface implementation
    @Override
    public void onUpdateProgress(EEcuType type, int percent, int phase) {
        progressMessageToHMI(percent, phase);
    }

    @Override
    public void onUpdateProgress(EEcuType type, int percent) {
        progressMessageToHMI(percent, 0);
    }

    @Override
    public void onUpdateCompletion(EEcuType type, int phase) {
        if (type == EEcuType.VCPU) {
            switch (phase) {
                case VCPUUpdater.UPDATE_COMPLETE_PHASE_1:
                case VCPUUpdater.UPDATE_COMPLETE_PHASE_2:
                case VCPUUpdater.UPDATE_COMPLETE_PHASE_3:
                    break;
                case VCPUUpdater.UPDATE_COMPLETE_PHASE_FINAL: {
                    updateSWVersions(type);
                    // Reset to Initial value BrickCounter
                    mBrickCounter.resetCount();
                    if (MelcoPL.getAutoLogAfterUpdateSuccess()) {
                        mLogdogAdapter.doSnapshot("SYS_SWDL_SUCCESS");
                    }
                    completionRebootRequest(VCPUUpdater.VCPU_UPDATE_REBOOT_TIMEOUT_MSEC);
                    mUsbSessionIsStarted = false;
                    break;
                }
                default:
                    UsbOtaLog.i(OtaUsbUpdateLog.LogID.UnexpectedPhase);
                    break;
            }
        }
    }

    // Update software versions for selected ECUs
    // at vehicle config after update completion
    private void updateSWVersions(EEcuType type) {
        if (type == EEcuType.VCPU && mIsVCPUUnpacked) {
            // Update vehicle config VCPU version
            String key = MelcoPL.SW_PN_VCPU;
            VCPUVersion v = mPackageInfo.getVcpuSoftware_PN_VCPU();

            int ret = MelcoPL.writeSoftwareVersion(key, v);

            if (ret == ERR_SUCCESS) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.SWVersionUpdated, key + " updated by " + v.getDisplayableString());
            } else {
                UsbOtaLog.e(OtaUsbUpdateLog.LogID.SWVersionUpdateFailed, key + " by " + v.getDisplayableString());
            }
        }
    }

    private void completionRebootRequest(int msec) {
        MelcoPL.deleteTempSWDLArtifacts();
        if (mHMIAdapter != null) {
            Intent intent = new Intent(Const.ACTION_OTA_REBOOT_REQUEST);
            intent.addCategory(Const.CATEGORY_USB_UPDATE);
            // Required zero timeout according to the CACDF-17610
            intent.putExtra(Const.EXTRA_OTA_TIMEOUT_INT, 0 /* seconds */);
            mHMIAdapter.sendEventToHMI(intent);
            selfReboot(msec);
        }
    }

    @Override
    public void onUpdateError(EEcuType type, String message, int code) {
        mBrickCounter.addBrick();
        errorMessageToHMI(code);
        mLogdogAdapter.doSnapshot("SYS_SWDL_FAILURE");
        mUsbSessionIsStarted = false;
        selfReboot(VCPUUpdater.VCPU_UPDATE_FAIL_REBOOT_TIMEOUT_MSEC);
    }

    private void progressMessageToHMI(int progress, int phase) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.VCPUUpdateProgress, progress, phase);
        if (mHMIAdapter != null) {
            Intent intent = new Intent(Const.ACTION_OTA_PROGRESS_MSG);

            intent.addCategory(Const.CATEGORY_USB_UPDATE);
            intent.putExtra(Const.EXTRA_OTA_PROGRESS_INT, progress);
            intent.putExtra(Const.EXTRA_OTA_PHASE_INT, phase);

            // Calculate and send minutes remaining to finish update.
            // Value is based on average installation time (3 minutes).
            if (progress >= 0) {
                final int FULL_UPDATE_INSTALL_AVG_TIME_MIN = 3;

                int minRemaining = FULL_UPDATE_INSTALL_AVG_TIME_MIN - ((FULL_UPDATE_INSTALL_AVG_TIME_MIN * progress) / 100);
                intent.putExtra(Const.EXTRA_OTA_PROGRESS_MIN_INT, minRemaining);
            }
            mHMIAdapter.sendEventToHMI(intent);
        }
    }

    private void errorMessageToHMI(String message, int code) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.VCPUUpdateError, code, message);
        MelcoPL.deleteTempSWDLArtifacts();
        if (mHMIAdapter != null) {
            Intent intent = new Intent(Const.ACTION_OTA_ERROR_MSG);
            intent.addCategory(Const.CATEGORY_USB_UPDATE);
            intent.putExtra(Const.EXTRA_OTA_ERROR_INT, code);

            if (message == null || message.isEmpty()) {
                intent.putExtra(Const.EXTRA_OTA_ERROR_STRING, Integer.toString(code));
            } else {
                intent.putExtra(Const.EXTRA_OTA_ERROR_STRING, message);
            }

            mHMIAdapter.sendEventToHMI(intent);
        }
    }

    private void errorMessageToHMI(String message) {
        errorMessageToHMI(message, Error.ERROR_GENERAL);
    }

    private void errorMessageToHMI(int code) {
        errorMessageToHMI(String.valueOf(code), code);
    }

    /**
     * Reboot request.
     * requests reboot action with {@code msec} delay
     */
    private void selfReboot(int msec) {
        if (mIsmAdapter.getRearCameraDisplayState() == ERearCameraDisplayState.REAR_CAMERA_DISPLAYED) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "reboot postponed, REAR_CAMERA_DISPLAYED, waiting for camera close");
            mIsmAdapter.subscribeRearCameraDisplayState(mRearCameraDisplayStateListener);
            return;
        }

        // When self reboot needed immediately, remove delayed task
        if (msec == 0) {
            mHandler.removeCallbacksAndMessages(null);
        }
        mHandler.postDelayed(() -> mVCPUUpdater.finishUpdate(), msec);
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.GoingToReboot, msec);
    }

    // IUnpackListener interface implementation
    public void onUnpackStart() {
    }

    public void onUnpackSuccess(PackageVersionInfo packageInfo) {

        if (packageInfo == null) {
            errorMessageToHMI(Error.ERROR_GENERAL);
            // Stop update process
            return;
        } else {
            mIsVCPUUnpacked = true;
            mPackageInfo = packageInfo;
        }

        mPackageInfo.printInfo();
        // Start unattended VCPU update
        mVCPUUpdater.startUnattendedUpdate(mPackageInfo.getVcpuSoftware_PN_VCPU());
    }

    public void onUnpackError(String msg, int code) {
        errorMessageToHMI(msg, code);
        mUsbSessionIsStarted = false;
    }

    @Override
    public void onUSBAttach(String pathToUSB) {
        mUSBDetach = false;
        if (!mIsVCPUUnpacked) {
            usbStorageDetected(pathToUSB);
        }
    }

    @Override
    public void onUSBDetach() {
        mUSBDetach = true;
        // USB detached during package copy
        if (mUSBEjectTimer != null) {
            mUSBEjectTimer.cancel();
            mUSBEjectTimer = null;
            if (!mIsVCPUUnpacked) {
                errorMessageToHMI(Error.ERROR_USB_DETACHED);
            }
            mUsbSessionIsStarted = false;
        }
    }

    private synchronized void usbStorageDetected(String usbMountPath) {
        UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbStorageDetected, usbMountPath);
        if (mUsbSessionIsStarted) {
            return;
        }
        String updateFile = UsbUpdateFileChecker.checkUSBUpdateFile(usbMountPath, UsbUpdateFileChecker.USB_SYSTEM_UPDATE_FILE_REGEX);

        if (updateFile != null) {
            initUsbSession();
            mUsbCopyServiceAdapter.connect();
            mFullPathToUSBUpdateFile = updateFile;
            progressMessageToHMI(0, 0);
            int retCopy = copyUpdateFile();
            if (retCopy == Error.ERROR_OK) {
                mUsbCopyServiceAdapter.disconnect();
                mUnpacker.unpackVCPU();
            } else {
                mUSBEjectTimer = new Timer();
                mUSBEjectTimer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        mUsbCopyServiceAdapter.disconnect();
                        errorMessageToHMI(Error.ERROR_USB_COPY);
                    }
                }, USB_EJECT_WAIT_TIME_MSEC);
            }
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.StorageUpdateFileNotFound);
        }
    }

    /**
     * Copy update file from the USB drive to the board
     *
     * @throws IOException if case of failed operation
     */
    private int copyUpdateFile() {
        int ret = Error.ERROR_GENERAL;
        if (mFullPathToUSBUpdateFile != null) {
            String dstPath = UAHelper.getPathToTemporaryDwlFile();
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.CopyingUpdateFile, mFullPathToUSBUpdateFile + " -> " + dstPath);
            ret = mUsbCopyServiceAdapter.copy(mFullPathToUSBUpdateFile, dstPath);
            if (ret == Error.ERROR_OK) {
                UsbOtaLog.d(OtaUsbUpdateLog.LogID.FileWasCopied, dstPath);
            }
        } else {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UnknownPath);
        }
        return ret;
    }

   private class PblIsmAdapter extends ISMAdapter {
        @Override
        public void onIsmConnectAction(IInfotainmentStateManagerService ismService) throws RemoteException {
            ismService.subscribeVcpuUpdateState(mVcpuUpdateStateListener);
        }
    }

    private class RearCameraDisplayStateListener extends IRearCameraDisplayStateListener.Stub {
        @Override
        public void onRearCameraDisplayStateChanged(ERearCameraDisplayState eRearCameraDisplayState) {
            UsbOtaLog.d(OtaUsbUpdateLog.LogID.UsbUpdateGeneral, "onRearCameraDisplayStateChanged: " + eRearCameraDisplayState);
            mIsmAdapter.unsubscribeRearCameraDisplayState(this);
            selfReboot(0);
        }
    }
}
