/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.simpleupdateservice;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.PowerManager;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.sync.IUpdateSyncListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.MCPUUpdaterGoogle;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.MCPUUpdaterRB;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu.UAHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.VCPUUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.endpoint.EthernetEndpointUpdater;
import com.mitsubishielectric.ahu.appservice.ota.rb.engmode.EVCPUBus;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * SimpleUpdateService is a service which was developed to update V-CPU
 *
 * It starts on Intent.ACTION_MEDIA_MOUNTED and in case if USB storage device
 * contains next files: DlVC_UC1.bin, DlVC_UC2.bin, DlVC_UC3.bin the service
 * starts V-CPU update process. This service doesn't registered on ESM side,
 * so ExtSrvManager.getInstance() returns null that is why it is not allowed
 * to use MelcoPL.init() from this class.
 */
public final class SimpleUpdateService extends Service implements IUpdateListener, IUpdateSyncListener {
    public static final String USB_ROOT_PATH = "USB_ROOT_PATH";

    private final String TAG = getClass().getSimpleName();
    private static final String LDT_TRIGGER_FILE = "vcpuUpdateForSPI";
    // Google and RB backend uses same dest file
    private static final String DEST_MCPU_UPDATE_FILE_NAME = MCPUUpdaterGoogle.UPDATE_FILE;
    private static final String OTA_GOOGLE_UPDATE_FILE_NAME = "ota_update.zip";

    //
    // Update types supported
    // isUpdateTypeSupported(UpdateType) method must be used to access vars below
    //
    private boolean isVcpuSecUpdateSupported = true;
    private boolean isVcpuUpdateSupported    = true;
    private boolean isMcpuUpdateRBSupported = true;
    private boolean isMcpuUpdateGoogleSupported = true;
    private boolean isEthernetEndpointUpdateSupported = true;
    private boolean isUpdateInProgress       = false;

    @Override
    public void onSyncFinished(int status) {
        SimpleUpdateOtaLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " onSyncFinished status: " + status);
    }

    private enum UpdateType {
        VCPU_SECURE_UPDATE,
        VCPU_UPDATE,
        MCPU_UPDATE_RB,
        MCPU_UPDATE_GOOGLE,
        ETHERNET_ENDPOINT_UPDATE,
    }

    private UpdateType mUpdateType;

    private boolean mVCPUUpdateResult;
    private boolean mMCPUUpdateResult;
    private boolean mEthernetEndpointUpdateResult;
    private boolean mUseLDT;
    private String mcpuFileToUpdate;
    private String ethernetEndpointFileToUpdate;
    private String mUSBMountPath;

    private IUpdater mUpdater;
    private Handler mUiThreadHandler;

    private int mShowProgressToastTrigger;

    public class HandlerCallback implements Handler.Callback {
        static final int MCPU_PREPARATION_COMPLETE_MSG = 1;
        static final int VCPU_PREPARATION_COMPLETE_MSG = 2;
        static final int ETHERNET_ENDPOINT_PREPARATION_COMPLETE_MSG = 3;

        @Override
        public boolean handleMessage(Message msg) {
            switch (msg.what) {
                case MCPU_PREPARATION_COMPLETE_MSG:
                    showToast(R.string.mcpu_update_start_msg);
                    mUpdater.startUpdate(null);
                    return true;
                case VCPU_PREPARATION_COMPLETE_MSG:
                    showToast(R.string.vcpu_update_start_msg);
                    mUpdater.startUpdate(null, mUseLDT);
                    return true;
                case ETHERNET_ENDPOINT_PREPARATION_COMPLETE_MSG:
                    showToast(R.string.endpoint_update_start_msg);
                    mUpdater.startUpdate(null);
                    return true;
                default:
            }

            return false;
        }
    }

    @Override
    public void onCreate() {
        UAHelper.setUAType(UAHelper.UAType.SIMPLE);
        super.onCreate();
        mUiThreadHandler = new Handler(new HandlerCallback());
    }

    @Override
    public void onDestroy() {
        SimpleUpdateOtaLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " onDestroy");
        MelcoPL.disconnectEngModeService();
        MLog.terminate(MLog.LIB_OTA_COMMON_FUNCTION_ID);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
    	if (intent != null) {
            String action = intent.getStringExtra("action");

            switch (action) {
            case Intent.ACTION_MEDIA_MOUNTED:
                String usbMountPath = intent.getStringExtra(USB_ROOT_PATH);
                SimpleUpdateOtaLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Got action " + action);
                if (isUpdateInProgress) {
                    SimpleUpdateOtaLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, TAG +
                            " The update is in progress, skipped handling USB mount path: " + usbMountPath);
                    break;
                }

                onUsbStorageDetected(usbMountPath);

                break;

            case Intent.ACTION_MEDIA_UNMOUNTED:
                SimpleUpdateOtaLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Got action " + action);
                mUiThreadHandler.removeCallbacksAndMessages(null);
                mUiThreadHandler = null;
                onUsbUnmounted();
                stopSelf();
            break;
            }
    	}
        return START_STICKY;
    }

    private void onUsbUnmounted() {
        MelcoPL.deleteTempSWDLArtifacts();

        if (mVCPUUpdateResult) {
            reboot(EEcuType.VCPU);
        } else if (mMCPUUpdateResult) {
            reboot(EEcuType.MCPU);
        } else if (mEthernetEndpointUpdateResult) {
            reboot(EEcuType.ENDPOINT);
        }
    }

    private void reboot(EEcuType type) {
        // If VCPU update was successful send END_SDWL command in order to reboot HU
        if (type == EEcuType.VCPU) {
            try {
                mUpdater.finishUpdate();
            } catch (Exception e) {
                SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Finish update exception:" + e);
            }
        } else if (type == EEcuType.MCPU) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " finishupdate");
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            pm.reboot(null);
        } else if (type == EEcuType.ENDPOINT) {
            mUpdater.finishUpdate();
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " finishupdate");
            PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
            pm.reboot(null);
        }
    }

    private void onUsbStorageDetected(String usbMountPath) {
        SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " USB mount path: " + usbMountPath);
        String updateFile = checkUpdateFile(usbMountPath);

        if (updateFile.equals("")) {
            SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " USB drive doesn't contain update file");
            stopSelf();
            return;
        }

        mVCPUUpdateResult = false;
        mMCPUUpdateResult = false;
        mEthernetEndpointUpdateResult = false;
        isUpdateInProgress = true;
        mUSBMountPath = usbMountPath;
        MelcoPL.connectEngModeService(this);
        mShowProgressToastTrigger = 0;

        switch (mUpdateType) {
            case MCPU_UPDATE_RB:
            case MCPU_UPDATE_GOOGLE: {
                mcpuFileToUpdate = updateFile;
                SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " ApplyMCPUUpdate:" + mcpuFileToUpdate);
                showToast("Prepare: " + mcpuFileToUpdate);
                // Due intent conflict with UsbUpdateService we prefer to not receive HMI events
                prepareMCPUUpdate(mcpuFileToUpdate);
                break;
            }
            case VCPU_SECURE_UPDATE: {
                List<String> vcpufilesToWrite = checkVCPUUpdateFiles(usbMountPath);
                if (vcpufilesToWrite == null) {
                    SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Usb doesnt contain secure VCPU update file");
                } else {
                    SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " ApplyVCPUUpdate:" + vcpufilesToWrite.size());
                    prepareVPCUUpdate(vcpufilesToWrite);
                }
                break;
            }
            case VCPU_UPDATE: {
                List<String> vcpufilesToWrite = checkVCPUUpdateFiles(usbMountPath);
                if (vcpufilesToWrite == null) {
                    SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Usb doesnt contain VCPU update file");
                } else {
                    SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " ApplyVCPUUpdate:" + vcpufilesToWrite.size());
                    prepareVPCUUpdate(vcpufilesToWrite);
                }
                break;
            }
            case ETHERNET_ENDPOINT_UPDATE: {
                ethernetEndpointFileToUpdate = updateFile;
                SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "ApplyEthernetEndpointUpdate:" + ethernetEndpointFileToUpdate);
                showToast("Prepare: " + ethernetEndpointFileToUpdate);
                prepareEthernetEndpointUpdate(ethernetEndpointFileToUpdate);
                break;
            }

            default:
                SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Unknown update type");
                break;
        }
    }

    private void prepareMCPUUpdate(String src) {
        SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Copy files from USB");
        mUiThreadHandler.postDelayed(() -> {
            try {
                String dst = new File(UAHelper.getUpdateDir(), DEST_MCPU_UPDATE_FILE_NAME).toString();
                copyUpdateFile(src, dst);
                mUiThreadHandler.sendMessage(mUiThreadHandler.obtainMessage(HandlerCallback.MCPU_PREPARATION_COMPLETE_MSG));
            } catch (IOException e) {
                String msg = "MCPU update failed. Cant copy file from USB drive " + src;
                SimpleUpdateOtaLog.e(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + msg + " " + e);
                return;
            }
        }, 500);
    }

    private void prepareVPCUUpdate(List<String> filesToWrite) {
        SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "Copy files from USB");
        mUiThreadHandler.post( () -> {
            EVCPUBus communicationMethod = MelcoPL.getVcpuUpdateCommunicationMethod();
            if (checkIsFileExists(mUSBMountPath, LDT_TRIGGER_FILE)) {
                communicationMethod = EVCPUBus.SPI;
            }
            mUseLDT = communicationMethod != EVCPUBus.UART;
            SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "V-CPU update communication method: " + communicationMethod);

            for (String srcPath : filesToWrite) {
                String srcName = new File(srcPath).getName();
                String dstPath = new File(UAHelper.getUpdateDir(), srcName).toString();
                try {
                    copyUpdateFile(srcPath, dstPath);
                    mUiThreadHandler.sendMessage(mUiThreadHandler.obtainMessage(HandlerCallback.VCPU_PREPARATION_COMPLETE_MSG));
                } catch (IOException e) {
                    String msg = "VCPU update failed. Cant copy update file " + srcPath + " -> " + dstPath;
                    SimpleUpdateOtaLog.e(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + msg + " " + e);
                    return;
                }
            }
        });
    }

    private void prepareEthernetEndpointUpdate(String src) {
        SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "Copy files from USB");
        mUiThreadHandler.post(() -> {
            try {
                String srcName = new File(src).getName();
                String dst = new File(UAHelper.getUpdateDir(), srcName).toString();
                copyUpdateFile(src, dst);
                mUiThreadHandler.sendMessage(mUiThreadHandler.obtainMessage(HandlerCallback.ETHERNET_ENDPOINT_PREPARATION_COMPLETE_MSG));
            } catch (IOException e) {
                String msg = "Ethernet Endpoint update failed. Cant copy file from USB drive " + src;
                SimpleUpdateOtaLog.e(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + msg, e);
                return;
            }
        });
    }

    /**
     * Copy file f1 to f2
     *
     * @throws IOException if case of failed operation
     */
    private void copyUpdateFile(String f1, String f2) throws IOException {
        Path src = FileSystems.getDefault().getPath(f1);
        Path dst = FileSystems.getDefault().getPath(f2);
        SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Copying update file " + src + " -> " + dst);
        Files.copy(src, dst, StandardCopyOption.REPLACE_EXISTING);
        dst.toFile().setReadable(true, false);
        dst.toFile().setExecutable(true, false);
        SimpleUpdateOtaLog.v(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " File copied: " + dst);
    }

    /**
     * Error callback from updater
     */
    @Override
    public void onUpdateError(EEcuType type, String message, int code) {
        isUpdateInProgress = false;
        SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " onUpdateError " + type);
        MelcoPL.deleteTempSWDLArtifacts();
        if (type == EEcuType.VCPU) {
            mVCPUUpdateResult = false;
            showToast(message);
        } else if (type == EEcuType.MCPU) {
            mMCPUUpdateResult = false;
            showToast(message);
        } else if (type == EEcuType.ENDPOINT) {
            mEthernetEndpointUpdateResult = false;
            showToast(message);
        }
    }

    /**
     * Update completion callback called on update completion
     *
     * @params type ECU type which was updated
     */
    @Override
    public void onUpdateCompletion(EEcuType type, int phase) {
        isUpdateInProgress = false;
        SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " onUpdateCompletion " + type);
        if ((type == EEcuType.VCPU) && (phase == VCPUUpdater.UPDATE_COMPLETE_PHASE_FINAL)) {
            showToast(R.string.vcpu_update_complete_msg);
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " VCPU update completed");
            mVCPUUpdateResult = true;
        } else if (type == EEcuType.MCPU) {
            showToast(R.string.mcpu_update_complete_msg);
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " MCPU update completed");
            mMCPUUpdateResult = true;
        } else if (type == EEcuType.ENDPOINT) {
            showToast(R.string.endpoint_update_complete_msg);
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "ENDPOINT update completed");
            mEthernetEndpointUpdateResult = true;
        }
    }

    /**
     * Progress callback updater
     */
    @Override
    public void onUpdateProgress(EEcuType type, int progress, int phase) {
        SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Update " + type + " progress: " + progress + ", phase: " + phase);
        showProgressToast(progress);
    }

    /**
     * Progress callback updater
     */
    @Override
    public void onUpdateProgress(EEcuType type, int progress) {
        SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + " Update " + type + " progress: " + progress);
        showProgressToast(progress);
    }

    private void showProgressToast(int progress) {
        int trigger = progress % 10;
        if (trigger < mShowProgressToastTrigger) {
            showToast(String.format(Locale.getDefault(),
                    "SimpleUpdateService: progress: %d", progress));
        }
        mShowProgressToastTrigger = trigger;
    }

    private String checkUpdateFile(String usbMountPath) {
        if (isUpdateTypeSupported(UpdateType.MCPU_UPDATE_RB)
                && isUpdateFileAvailable(usbMountPath + MCPUUpdaterRB.RAW_UPDATE_FILE_NAME)) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + MCPUUpdaterRB.RAW_UPDATE_FILE_NAME + " file found");
            mUpdateType = UpdateType.MCPU_UPDATE_RB;
            mUpdater = new MCPUUpdaterRB(this);
            return usbMountPath + MCPUUpdaterRB.RAW_UPDATE_FILE_NAME;
        } else if (isUpdateTypeSupported(UpdateType.MCPU_UPDATE_GOOGLE)
                && isUpdateFileAvailable(usbMountPath + OTA_GOOGLE_UPDATE_FILE_NAME)) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + OTA_GOOGLE_UPDATE_FILE_NAME + " file found");
            mUpdateType = UpdateType.MCPU_UPDATE_GOOGLE;
            mUpdater = new MCPUUpdaterGoogle(this, this);
            return usbMountPath + OTA_GOOGLE_UPDATE_FILE_NAME;
        } else if ((isUpdateTypeSupported(UpdateType.VCPU_UPDATE)
                   || isUpdateTypeSupported(UpdateType.VCPU_SECURE_UPDATE))
                   && checkVCPUUpdateFiles(usbMountPath) != null) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "VCPU update file found");
            mUpdater = new VCPUUpdater(this, this);
            return usbMountPath;
        }  else if (isUpdateTypeSupported(UpdateType.ETHERNET_ENDPOINT_UPDATE)
                && isUpdateFileAvailable(usbMountPath + EthernetEndpointUpdater.UPDATE_FILENAME)) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + EthernetEndpointUpdater.UPDATE_FILENAME + " file found");
            mUpdateType = UpdateType.ETHERNET_ENDPOINT_UPDATE;
            mUpdater = new EthernetEndpointUpdater(this, this);
            return usbMountPath + EthernetEndpointUpdater.UPDATE_FILENAME;
        }

        SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "Update file not found");
        return "";
    }

    /**
     * Check whether unpacked dir contains VCPU update files
     *
     * @return list of updates file or null otherwise
     */
    private List<String> checkVCPUUpdateFiles(String usbMountPath) {
        boolean isVCPUSecureUpdate = true;
        boolean isVCPUNonSecureUpdate = true;

        SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "Start Check USB content");

        List<String> VCPUsecureFileNames = getSecureFilesNames(usbMountPath);
        List<String> VCPUnonSecureFileNames = getNonSecureFilesNames(usbMountPath);

        //Check that all required secure update files available
        for (String fileName : VCPUsecureFileNames) {
            if (!isUpdateFileAvailable(fileName)) {
                isVCPUSecureUpdate = false;
                SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + fileName + " not found");
                break;
            }
        }

        // Check if all required nonsecure update  files available
        for (String fileName : VCPUnonSecureFileNames) {
            if (!isUpdateFileAvailable(fileName)) {
                isVCPUNonSecureUpdate = false;
                SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + fileName + " not found");
                break;
            }
        }

        if (isVCPUSecureUpdate) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "Secure VCPU update files found!");
            mUpdateType = UpdateType.VCPU_SECURE_UPDATE;
            return VCPUsecureFileNames;
        } else if (isVCPUNonSecureUpdate) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "Nonsecure VCPU update files found!");
            mUpdateType = UpdateType.VCPU_UPDATE;
            return VCPUnonSecureFileNames;
        } else {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "Update files not found!");
            return null;
        }
    }

    // Check whether required update file is available
    private boolean isUpdateFileAvailable(String fileName) {
        File file = new File(fileName);

        if (file.length() == 0) {
            SimpleUpdateOtaLog.d(LibOtaCommonLog.LogID.GENERAL_STRING, TAG + "File size equals zero - " + file.getAbsolutePath());
        }
        return file.exists() && file.canRead() && !file.isDirectory() && file.length() != 0;
    }

    // List of the secure files that should be available at USB drive
    // to apply secure VCPU update
    private List<String> getSecureFilesNames(String usbMountPath) {
        List<String> result = new ArrayList<>();
        for (int i = 1; i < 4; i++) {
            result.add(usbMountPath + "DlVC_UC" + i + ".bin");
            result.add(usbMountPath + "Certificate" + i);
            result.add(usbMountPath + "Signature" + i);
        }

        return result;
    }

    // List of the non secure files that should be available at USB drive
    // to apply non secure VCPU update
    private List<String> getNonSecureFilesNames(String usbMountPath) {
        List<String> result = new ArrayList<>();
        for (int i = 1; i < 4; i++) {
            result.add(usbMountPath + "DlVC_UC" + i + ".bin");
        }

        return result;
    }

    /**
     * In order to call show() from the UI thread current method must be used
     * for Toasts calls from the library callbacks (or for any other Toasts)
     */
    private void showToast(String msg) {
        mUiThreadHandler.post(new Runnable() {
                public void run() {
                    Toast toast = Toast.makeText(SimpleUpdateService.this, msg, Toast.LENGTH_LONG);
                    ViewGroup group = (ViewGroup) toast.getView();
                    TextView messageTextView = (TextView) group.getChildAt(0);
                    messageTextView.setTextSize(80);
                    toast.show();
                }
            });
    }

    /**
     * In order to call show() from the UI thread current method must be used
     * for Toasts calls from the library callbacks (or for any other Toasts)
     */
    private void showToast(int id) {
        mUiThreadHandler.post(new Runnable() {
                public void run() {
                    Toast toast = Toast.makeText(SimpleUpdateService.this, id, Toast.LENGTH_LONG);
                    ViewGroup group = (ViewGroup) toast.getView();
                    TextView messageTextView = (TextView) group.getChildAt(0);
                    messageTextView.setTextSize(80);
                    toast.show();
                }
            });
    }

    private boolean isUpdateTypeSupported(UpdateType type) {
        switch (type) {
        case VCPU_SECURE_UPDATE:
            return isVcpuSecUpdateSupported;
        case VCPU_UPDATE:
            return isVcpuUpdateSupported;
        case MCPU_UPDATE_RB:
            return isMcpuUpdateRBSupported;
        case MCPU_UPDATE_GOOGLE:
            return isMcpuUpdateGoogleSupported;
        case ETHERNET_ENDPOINT_UPDATE:
            return isEthernetEndpointUpdateSupported;
        default:
            return false;
        }
    }

    private boolean checkIsFileExists(String usbMountPath, String fileName) {
        return new File(usbMountPath, fileName).exists();
    }
}
