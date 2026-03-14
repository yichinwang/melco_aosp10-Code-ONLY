/*
 * @file      FirmwareUpdate.java
 * @brief     This class is used for Firmware update APIs.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import android.util.Log;

import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.SiriusxmServiceManager;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ILogBase;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.ServiceUtil;
import com.mitsubishielectric.ahu.appservice.siriusxmservice.data.utils.SiriusServiceLogIds;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.ISMCUService;
import com.siriusxm.emma.generated.ServiceManager;
import com.siriusxm.emma.generated.StatusCode;
import com.siriusxm.emma.generated.StdVectorNativeChar;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * @brief This class is used for api's for Firmware update.
 */
public class FirmwareUpdate extends FwBase implements ILogBase {

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public FirmwareUpdate(ServiceManager serviceManager) {
        super(serviceManager);
        log("FirmwareUpdate constructor", SiriusServiceLogIds.FW_UP_CONSTRUCTOR);
    }

    /**
     * @brief This method is called to start the firmware update process.
     * @param firmwareFilePath : String file path of firmware update file.
     */
    public void requestSiriusUpdate(String firmwareFilePath) {
        TraceLog.entryLog();
        log("FW up request: " + firmwareFilePath, SiriusServiceLogIds.FW_UP_REQUEST_PATH);
        new Thread(new FirmwareUpdateRunnable(getServiceManager(), firmwareFilePath)).start();
        TraceLog.exitLog();
    }

    /**
     * @brief This class is created implementing Runnable interface to run it in different thread.
     */
    public static class FirmwareUpdateRunnable extends FwBase implements Runnable, ILogBase {

        /**
         * Buffer size.
         */
        private static final int BUFFER_SIZE = 1024;

        /**
         * COP file name starting text.
         */
        private static final String COP_FILE_NAME_START = "Gen8COPFWU";

        /**
         * CAP file name starting text.
         */
        private  static final String CAP_FILE_NAME_START = "Gen8CAPFWU";

        /**
         * Directory in which extracted files are placed.
         */
        private  static final String TEMP_FW_DIR = "tempFWPackage";

        /**
         * This string field will hold the path of firmware update zip file.
         */
        private final String mFirmwareZipFilePath;

        /**
         * Hold the path of firmware update zip file.
         */
        private final File mFirmwareDirectory;

        /**
         * @brief The constructor of firmware update runnable.
         * @param serviceManager : Service manager object of Emma.
         * @param firmwareFilePath : String file path of firmware update file.
         */
        FirmwareUpdateRunnable(ServiceManager serviceManager, String firmwareFilePath) {
            super(serviceManager);
            TraceLog.entryLog();
            mFirmwareZipFilePath = firmwareFilePath;
            String directory = SiriusxmServiceManager.getInstance().getFileDirPath();
            String extractedDirectory = directory + File.separator + TEMP_FW_DIR;
            mFirmwareDirectory = new File(extractedDirectory);
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "mFirmwareDirectory" + extractedDirectory);
            log("Firmware directory: " + extractedDirectory, SiriusServiceLogIds.FW_UP_REQUEST_PATH);
            // Delete extracted files and tempFWPackage folder if exists
            Path path = Paths.get(extractedDirectory);
            boolean status;
            if (Files.exists(path)) {
                String[] entries = mFirmwareDirectory.list();
                for (String entry : entries) {
                    File currentFile = new File(mFirmwareDirectory.getPath(), entry);
                    status = currentFile.delete();
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "File deletion status : " + status);
                    log("File deletion status : " + status, SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
                }
                status = mFirmwareDirectory.delete();
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "tempFWPackage folder deletion status : " + status);
                log("tempFWPackage folder deletion status : " + status,
                        SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
            }
            unzipFirmwareFile();
            TraceLog.exitLog();
        }

        /**
         * @brief Unzip an archive and extract its contents.
         */
        private void unzipFirmwareFile() {
            TraceLog.entryLog();
            byte[] buffer = new byte[BUFFER_SIZE];
            FileOutputStream fos = null;
            try (ZipInputStream zis = new ZipInputStream(new FileInputStream(mFirmwareZipFilePath))) {
                ZipEntry zipEntry = zis.getNextEntry();
                while (zipEntry != null) {
                    File newFile = newFile(mFirmwareDirectory, zipEntry);

                    if (zipEntry.isDirectory()) {
                        if (!newFile.isDirectory() && !newFile.mkdirs()) {
                            throw new IOException("Failed to create directory " + newFile);
                        }
                    } else {
                        File parent = newFile.getParentFile();
                        if (!parent.isDirectory() && !parent.mkdirs()) {
                            throw new IOException("Failed to create directory " + parent);
                        }
                        // write file content
                        fos = new FileOutputStream(newFile);
                        int len;
                        while ((len = zis.read(buffer)) > 0) {
                            fos.write(buffer, 0, len);
                        }
                    }
                    zipEntry = zis.getNextEntry();
                }
            } catch (FileNotFoundException e) {
                TraceLog.exceptionLog("unzipFirmwareFile() FileNotFoundException: ", e);
                log("FileNotFoundException: " + e.getLocalizedMessage(),
                        SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
            } catch (IOException e) {
                TraceLog.exceptionLog("unzipFirmwareFile() IOException: ", e);
                log("IOException: " + e.getLocalizedMessage(),
                        SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
            } finally {
                if (fos != null) {
                    try {
                        fos.close();
                    } catch (IOException e) {
                        TraceLog.exceptionLog("FileOutputStream not closed: ", e);
                        log("IOException: " + e.getLocalizedMessage(),
                                SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method guards against writing files to the file system outside of target folder.
         * @param destinationDir : Destination directory.
         * @param zipEntry : To represent a ZIP file entry.
         * @return destFile : Destination file name.
         * @throws IOException : Exception thrown if file out of the directory.
         */
        private File newFile(File destinationDir, ZipEntry zipEntry) throws IOException {
            TraceLog.entryLog();
            File destFile = new File(destinationDir, zipEntry.getName());
            String destDirPath = destinationDir.getCanonicalPath();
            String destFilePath = destFile.getCanonicalPath();
            if (!destFilePath.startsWith(destDirPath + File.separator)) {
                throw new IOException("Entry is outside of the target dir: " + zipEntry.getName());
            }
            TraceLog.exitLog();
            return destFile;
        }

        /**
         * @brief The run method which will run on different thread.
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            ISMCUService smcuService = ServiceUtil.getSmcuService(getServiceManager());

            // According to the SXM comment, EMMA 1.15.5 has a problem of how to
            // use "smcuService.startFirmwareUpdateService()".
            // We shall delete this API in X28 products with EMMA 1.15.5 (R1L SR22).
            // StatusCode statusCode = smcuService.startFirmwareUpdateService();
            String copFileName = findFile(COP_FILE_NAME_START, mFirmwareDirectory);
            File copFile = new File(copFileName);
            String capFileName = findFile(CAP_FILE_NAME_START, mFirmwareDirectory);
            File capFile = new File(capFileName);
            boolean bCopFileExist = copFile.exists();
            boolean bCapFileExist = capFile.exists();

            if (bCopFileExist && bCapFileExist) {
                try (InputStream isCOP = new FileInputStream(copFile);
                     InputStream isCAP = new FileInputStream(capFile)) {
                    StdVectorNativeChar firmwareCop = convertFileToEmmaObject(isCOP);
                    StdVectorNativeChar firmwareCap = convertFileToEmmaObject(isCAP);
                    StatusCode uploadStatusCop = smcuService.uploadCOP(firmwareCop);
                    StatusCode uploadStatusCap = smcuService.uploadCAP(firmwareCap);
                    if (uploadStatusCop.getMStatusCode() == StatusCode.SXM_E_OK
                            && uploadStatusCap.getMStatusCode() == StatusCode.SXM_E_OK) {
                        log("Firmware file uploaded success: COP "
                                        + uploadStatusCop.getMStatusCode() + " CAP "
                                        + uploadStatusCap.getMStatusCode(),
                                SiriusServiceLogIds.FW_UP_REQUEST_API_CALL_RESULT);

                        // Start firmware update
                        startFirmwareUpdate(smcuService);
                    }
                    if (uploadStatusCop.getMStatusCode() != StatusCode.SXM_E_OK) {
                        sendNotification(
                                SiriusxmConstants.FirmwareUpdateStatus.FILE_COP_UPLOAD_FAILED);
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "Failed to upload COP file");
                        log("Failed to upload COP file:" + uploadStatusCop.getMStatusCode(),
                                SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
                    }
                    if (uploadStatusCap.getMStatusCode() != StatusCode.SXM_E_OK) {
                        sendNotification(
                                SiriusxmConstants.FirmwareUpdateStatus.FILE_COP_UPLOAD_FAILED);
                        TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                                "Failed to upload CAP file");
                        log("Failed to upload CAP file:" + uploadStatusCap.getMStatusCode(),
                                SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
                    }
                } catch (IOException e) {
                    sendNotification(SiriusxmConstants.FirmwareUpdateStatus.FILE_IO_EXCEPTION);
                    TraceLog.exceptionLog("InputStream IOException: ", e);
                    log("IOException: " + e.getLocalizedMessage(),
                            SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
                }
            } else {
                if (!bCopFileExist) {
                    sendNotification(SiriusxmConstants.FirmwareUpdateStatus.FILE_COP_NOT_FOUND);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "COP firmware update file is not exist");
                    log("COP firmware update file is not exist " + bCopFileExist,
                            SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
                }
                if (!bCapFileExist) {
                    sendNotification(SiriusxmConstants.FirmwareUpdateStatus.FILE_CAP_NOT_FOUND);
                    TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                            "CAP firmware update file is not exist");
                    log("CAP firmware update file is not exist " + bCopFileExist,
                            SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Finds file which starts with a specific text.
         * @param name : Substring to search.
         * @param file : Directory, where to search.
         * @return filePath : String File path.
         */
        private String findFile(String name, File file) {
            TraceLog.entryLog();
            File[] list = file.listFiles();
            String filePath = null;
            if (list != null) {
                for (File fil : list) {
                    if (fil.isDirectory()) {
                        findFile(name, fil);
                    }
                    if (fil.getName().startsWith(name)) {
                        filePath = fil.getParentFile() + File.separator + fil.getName();
                    }
                }
            }
            TraceLog.exitLog();
            return filePath;
        }

        /**
         * @brief  This method is called to convert the file to Emma object.
         * @param  fwBin : Input stream object of firmware update file.
         * @return StdVectorNativeChar: Emma object for firmware update.
         * @throws IOException : Exception thrown from file input stream.
         */
        private StdVectorNativeChar convertFileToEmmaObject(InputStream fwBin) throws IOException {
            TraceLog.entryLog();
            int fileSize = fwBin.available();
            byte[] firmwareData = new byte[fileSize];
            int readBytes = fwBin.read(firmwareData);
            StdVectorNativeChar firmware = new StdVectorNativeChar();
            for (byte b : firmwareData) {
                firmware.add((char) b);
            }
            TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                    "ReadBytes: " + readBytes + " bytes, FW char size: " + firmware.size());
            log("ReadBytes: " + readBytes + " bytes, FW char size: " + firmware.size(),
                    SiriusServiceLogIds.FW_UP_REQUEST_INFO);
            TraceLog.exitLog();
            return firmware;
        }

        /**
         * @brief This method is called to start firmware update.
         * @param smcuService : SMCU service object from Emma.
         */
        private void startFirmwareUpdate(ISMCUService smcuService) {
            TraceLog.entryLog();
            StatusCode startFirmwareUpdateStatus = smcuService.startFirmwareUpdate();
            log("startFirmwareUpdate : " + startFirmwareUpdateStatus.getMStatusCode());
            if (startFirmwareUpdateStatus.getMStatusCode() == StatusCode.SXM_E_OK) {
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "startFirmwareUpdate success");
                log("startFirmwareUpdate success: " + startFirmwareUpdateStatus.getMStatusCode(),
                        SiriusServiceLogIds.FW_UP_REQUEST_API_CALL_RESULT);
            } else {
                sendNotification(SiriusxmConstants.FirmwareUpdateStatus.UPDATE_API_FAILED);
                TraceLog.log(Log.INFO, SiriusxmConstants.TAG,
                        "startFirmwareUpdate failed");
                log("Failed to startFirmwareUpdate: " + startFirmwareUpdateStatus.getMStatusCode(),
                        SiriusServiceLogIds.FW_UP_REQUEST_NOT_EXPECTED);
            }
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called to send the status to listeners.
         * @param status : Status to be notified.
         */
        private void sendNotification(@SiriusxmConstants.FirmwareUpdateStatus int status) {
            SiriusxmServiceManager.getInstance().getFwUpNotifications()
                    .onStatusUpdate(status);
        }
    }
}
