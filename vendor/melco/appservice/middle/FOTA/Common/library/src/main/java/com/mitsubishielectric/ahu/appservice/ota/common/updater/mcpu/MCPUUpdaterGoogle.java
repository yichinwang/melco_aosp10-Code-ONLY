/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu;

import android.os.UpdateEngine;
import android.os.UpdateEngineCallback;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.sync.IUpdateSyncListener;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.AbstractVersion;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdateListener;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.IUpdater;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class MCPUUpdaterGoogle implements IUpdater {

    //Variants of update files
    public static final String UPDATE_FILE = "delta.mld";

    private IUpdateListener mUpdateListener;

    private IUpdateSyncListener mUpdateSyncListener;

    private UpdateEngine mUpdateEngine = new UpdateEngine();

    private final UpdateEngineCallbackImpl
            mUpdateEngineCallback = new UpdateEngineCallbackImpl(this);

    private final UpdateEngineSyncCallbackImpl
            mUpdateEngineSyncCallback = new UpdateEngineSyncCallbackImpl(this);

    private boolean isSyncInProgress = false;

    public static int MCPU_UPDATE_FAIL_REBOOT_TIMEOUT_MSEC = 30_000;

    public MCPUUpdaterGoogle(IUpdateListener updateListener, IUpdateSyncListener syncListener) {
        mUpdateListener = updateListener;
        mUpdateSyncListener = syncListener;
    }

    @Override
    public void startUpdate(AbstractVersion version) {
        startUpdateEngine(UAHelper.getUpdateDir() + "/" + UPDATE_FILE);
    }

    public void startABSync() {
        String[] partitionNames = {"xbl", "xbl_config", "tz", "hyp", "modem", "abl", "keymaster",
                "cmnlib", "cmnlib64", "devcfg", "bluetooth", "dsp", "uefisecapp", "vehicledefcfg",
                "boot", "qupfw", "dtbo", "aop", "recovery", "vbmeta", "early_services",
                "vbmeta_system", "system", "vendor"};
        new Thread(() ->{
            mUpdateEngine.bind(mUpdateEngineSyncCallback);
            try {
                isSyncInProgress = true;
                mUpdateEngine.applyPayload(
                        "sync://",
                        0,
                        0,
                        partitionNames
                );
            } catch (Exception e) {
                CommonLog.w(LibOtaCommonLog.LogID.MUG_APPLY_SYNC_ERROR,  e.toString());
            }
        }).start();
    }

    public void finishUpdate() {
    }

    private void pupulateCompletion() {
        mUpdateListener.onUpdateCompletion(EEcuType.MCPU, 0);
    }

    private void populateProgress(int percent, int phase) {
        mUpdateListener.onUpdateProgress(EEcuType.MCPU, percent, phase);
    }

    private void agentFailure(int code, String msg) {
        CommonLog.i(LibOtaCommonLog.LogID.MUG_AGENT_FAILURE_IS, code, msg);
        mUpdateListener.onUpdateError(EEcuType.MCPU, msg, code);
    }

    static class UpdateEngineSyncCallbackImpl extends UpdateEngineCallback {
        private final MCPUUpdaterGoogle mUpdater;

        public UpdateEngineSyncCallbackImpl(MCPUUpdaterGoogle updater) {
            mUpdater = updater;
        }

        @Override
        public void onStatusUpdate(int status, float percent) {
            CommonLog.i(LibOtaCommonLog.LogID.MUG_ON_STATUS_UPDATE_IS, status, percent);
            if (status == 4 || status == 5 || status == 7) {
                mUpdater.mUpdateEngine.unbind();
                mUpdater.isSyncInProgress = false;
                mUpdater.mUpdateSyncListener.onSyncFinished(status);
            }
        }

        @Override
        public void onPayloadApplicationComplete(int errorCode) {
            CommonLog.i(LibOtaCommonLog.LogID.MUG_ON_PAYLOAD_APP_COMPLETE_ERROR, errorCode);
            mUpdater.mUpdateEngine.unbind();
            mUpdater.isSyncInProgress = false;

            if (errorCode == 0) {
                mUpdater.mUpdateSyncListener.onSyncFinished(4);
            } else {
                mUpdater.mUpdateSyncListener.onSyncFinished(7);
            }
        }
    }

    /**
     * Helper class to delegate {@code update_engine} callback invocations to UpdateManager.
     */
    static class UpdateEngineCallbackImpl extends UpdateEngineCallback {
        private final MCPUUpdaterGoogle mUpdater;

        public UpdateEngineCallbackImpl(MCPUUpdaterGoogle updater) {
            mUpdater = updater;
        }

        @Override
        public void onStatusUpdate(int status, float percent) {
            CommonLog.i(LibOtaCommonLog.LogID.MUG_ON_STATUS_UPDATE_IS, status, percent);
            if (status == 3) {
                mUpdater.populateProgress((int) (100d * percent), 0);
            }
        }

        @Override
        public void onPayloadApplicationComplete(int errorCode) {
            CommonLog.i(LibOtaCommonLog.LogID.MUG_ON_PAYLOAD_APP_COMPLETE_ERROR, errorCode);
            if (errorCode == UpdateEngine.ErrorCodeConstants.SUCCESS
                    || errorCode == UpdateEngineErrorCodes.UPDATED_BUT_NOT_ACTIVE) {
                CommonLog.i(LibOtaCommonLog.LogID.MUG_UPDATE_FINISHED);
            } else if (errorCode != UpdateEngineErrorCodes.USER_CANCELLED) {
                CommonLog.i(LibOtaCommonLog.LogID.MUG_AGENT_ERROR_IS, errorCode);
                mUpdater.agentFailure(Error.ERROR_INSTALL_MCPU_BASE + errorCode, "");
                mUpdater.mUpdateEngine.unbind();
                return;
            } else {
                CommonLog.i(LibOtaCommonLog.LogID.MUG_ON_PAYLOAD_APP_COMPLETE_ERROR, "MCPU update engine returns error code" + errorCode);
            }
            mUpdater.mUpdateEngine.unbind();
            CommonLog.i(LibOtaCommonLog.LogID.MUG_UPDATE_FINISHED);
            mUpdater.pupulateCompletion();
        }
    }

    class UpdateConfig {
        public int offset;
        public int size;
        public String[] header;
    }

    private UpdateConfig genConfig(String updateFile) {
        UpdateConfig updateConfig = null;
        String payloadPropertiesFile = "payload_properties.txt";
        String coreMapFile = "care_map.pb";
        String metadataFile = "META-INF/com/android/metadata";
        String otaPropertyLine = "ota-streaming-property-files=";
        String destDir = "/data/vendor/ota/usbupdateservice";


        CommonLog.d(LibOtaCommonLog.LogID.MUG_UPDATE_FILE_IS, updateFile);
        try (ZipFile zipFile = new ZipFile(updateFile)){

            ZipEntry metadataEntry = zipFile.getEntry(metadataFile);
            ZipEntry coreMapEntry = zipFile.getEntry(coreMapFile);
            ZipEntry payloadPropertiesEntry = zipFile.getEntry(payloadPropertiesFile);

            if (coreMapEntry != null) {
                if(!isValidDestPath(destDir,destDir + File.separator + coreMapEntry.getName())){
                    CommonLog.w(LibOtaCommonLog.LogID.MUG_FILE_COPY_ERROR_IS, "Directory output path is invalid: " + coreMapEntry.getName());
                    return null;
                }
                InputStream inputStream = zipFile.getInputStream(coreMapEntry);

                CommonLog.d(LibOtaCommonLog.LogID.MUG_CORE_MAP_SIZE_IS, (int) coreMapEntry.getSize());

                try {
                    Files.copy(inputStream, Paths.get("/data/ota_package/" + coreMapFile));
                } catch (FileNotFoundException e) {
                    CommonLog.w(LibOtaCommonLog.LogID.MUG_FILE_COPY_ERROR_IS, e.toString());
                } catch (IOException e) {
                    CommonLog.w(LibOtaCommonLog.LogID.MUG_FILE_COPY_ERROR_IS, e.toString());
                }
            }

            if (payloadPropertiesEntry != null) {
                if(!isValidDestPath(destDir,destDir + File.separator + payloadPropertiesEntry.getName())){
                    CommonLog.w(LibOtaCommonLog.LogID.MUG_FILE_COPY_ERROR_IS, "Directory output path is invalid: " + payloadPropertiesEntry.getName());
                    return null;
                }
                InputStream inputStream = zipFile.getInputStream(payloadPropertiesEntry);
                CommonLog.d(LibOtaCommonLog.LogID.MUG_PAYLOAD_PROPERY_ENTRY_SIZE_IS, (int) payloadPropertiesEntry.getSize());
                byte[] buffer = new byte[1024];
                int res = inputStream.read(buffer);
                byte[] data = Arrays.copyOfRange(buffer, 0, res);
                String text = new String(data);
                String[] lines = text.split("\\r?\\n");

                if (lines.length == 4) {
                    updateConfig = new UpdateConfig();
                    updateConfig.header = new String[6];
                    int it = 0;
                    for (String line : lines) {
                        CommonLog.d(LibOtaCommonLog.LogID.MUG_ADD_LINE_TO_HEADER, line);
                        updateConfig.header[it++] = line;
                    }
                    updateConfig.header[4] = "USER_AGENT=Dalvik (something, something)";
                    updateConfig.header[5] = "NETWORK_ID=0";
                } else {
                    return null;
                }

            }

            if (metadataEntry != null && updateConfig != null) {
                if(!isValidDestPath(destDir,destDir + File.separator + metadataEntry.getName())){
                    CommonLog.w(LibOtaCommonLog.LogID.MUG_FILE_COPY_ERROR_IS, "Directory output path is invalid: " + metadataEntry.getName());
                    return null;
                }
                InputStream inputStream = zipFile.getInputStream(metadataEntry);
                CommonLog.d(LibOtaCommonLog.LogID.MUG_METADATA_ENTRY_SIZE_IS, (int) metadataEntry.getSize());
                byte[] buffer = new byte[1024];

                int res = inputStream.read(buffer);
                byte[] data = Arrays.copyOfRange(buffer, 0, res);
                String text = new String(data);
                String[] lines = text.split("\\r?\\n");

                for (String line : lines) {
                    if (line.contains(otaPropertyLine)) {
                        String s = line.substring(0, line.indexOf(","));
                        String[] ll = s.split(":");
                        if (ll.length == 3) {
                            updateConfig.offset = Integer.valueOf(ll[1]);
                            updateConfig.size = Integer.valueOf(ll[2]);
                        }
                    }
                }
            } else {
                CommonLog.d(LibOtaCommonLog.LogID.MUG_METADATA_ENTRY_NOT_FOUND);
                return null;
            }

        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.MUG_GENCONFIG_ERROR_IS, e.toString());
        }

        return updateConfig;
    }

    private boolean isValidDestPath(String targetDir, String destPathStr) {
        // solution against Zip Slip attack
        // attacker can insert in zip file
        // validate the destination path of a ZipFile entry,
        // and return true or false telling if it's valid or not.

        Path destPath           = Paths.get(destPathStr);
        Path destPathNormalized = destPath.normalize(); //remove ../../ etc.

        return destPathNormalized.toString().startsWith(targetDir + File.separator);
    }

    private void startUpdateEngine(String updateFile) {
        UpdateConfig updateConfig = genConfig(updateFile);

        if (updateConfig != null) {
            mUpdateEngine.bind(mUpdateEngineCallback);
            if (isSyncInProgress == true) {
                mUpdateEngine.cancel();
                isSyncInProgress = false;
            }

            try {
                mUpdateEngine.applyPayload(
                        "file://" + updateFile,
                        updateConfig.offset,
                        updateConfig.size,
                        updateConfig.header);
            } catch (Exception e) {
                CommonLog.w(LibOtaCommonLog.LogID.MUG_APPLY_PAYLOAD_ERROR_IS, e.toString());
                agentFailure(Error.ERROR_INSTALL_MCPU_PAYLOAD, "UpdateEngine failed to applyPayload");
            }
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.MUG_UPDATE_CONFIG_ERROR);
            agentFailure(Error.ERROR_INSTALL_MCPU_CONFIG, "Update config failed");
        }
    }
}
