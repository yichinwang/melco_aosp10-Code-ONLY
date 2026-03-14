/*
 * COPYRIGHT (C) 2018, 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.updater.mcpu;

import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.zip.CRC32;
import java.util.zip.Deflater;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Helper class to access RB update agent properties
 */
public class UAHelper {
    private static final String AGENT_PROP_RESULT_FILE_KEY = "result_file";
    private static final String AGENT_PROP_EXEC_PATH_KEY = "exec_path";

    // rb_ua configuration directory
    private static final String AGENT_CONFIG_DIR = "/vendor/etc";
    // rb_ua main configuration file
    private static final String AGENT_CONFIG_WIFI_FILE = "rb_ua.conf";
    private static final String AGENT_CONFIG_SIMPLE_FILE = "rb_ua_simple.conf";
    // Partition list
    private static final String AGENT_PARTITION_LIST_FILE = "parts.fstab";
    private static final String DELTA_FILE = "delta.mld";

    // Update agent properties object
    private static Properties mProperties;

    private static final String SIMPLE_TYPE_SUB_DIR = "simpleupdateservice";
    private static final String WIFI_TYPE_SUB_DIR = "wifiupdateservice";
    private static final String USB_TYPE_SUB_DIR = "usbupdateservice";

    // RB's Client downloads update package to the 1_delta.rdp file
    public static final String DWL_UPDATE_PACKAGE_NAME = "1_delta.rdp";

    public enum UAType {
        SIMPLE,
        WIFI,
        USB
    }

    private static UAType mUAType;

    public static void setUAType(UAType type) {
        mUAType = type;
    }

    public static UAType getUAType() {
        return mUAType;
    }

    private static void initProperties() {
        try (InputStream is = new FileInputStream(getAgentConfigPath())){
            mProperties = new Properties();
            mProperties.load(is);
        } catch (IOException | SecurityException | IllegalArgumentException e) {
            CommonLog.w(LibOtaCommonLog.LogID.UH_ACCESS_RBUA_PROPRTIES_ERROR_IS, e.toString());
            mProperties = null;
        }
    }

    /*
     * Path to the rb_ua configuration file
     */
    public static String getAgentConfigPath() {
        if (mUAType == UAType.SIMPLE) {
            return AGENT_CONFIG_DIR + File.separator + AGENT_CONFIG_SIMPLE_FILE;
        } else {
            return AGENT_CONFIG_DIR + File.separator + AGENT_CONFIG_WIFI_FILE;
        }
    }

    /*
     * Path to the rb_ua configuration file
     */
    public static String getAgentPartitionListPath() {
        return new File(AGENT_CONFIG_DIR, AGENT_PARTITION_LIST_FILE).toString();
    }

    public static String getPathToDeltaFile() {
        return new File(getUpdateDir(), DELTA_FILE).toString();
    }

    public static String getPathToResultFile() {
        return getAgentProperty(AGENT_PROP_RESULT_FILE_KEY);
    }

    public static String getUAExecPath() {
        return getAgentProperty(AGENT_PROP_EXEC_PATH_KEY);
    }

    /**
     * Update directory path where all temporary files located
     * and where update engine is launched
     *
     * @param type update agent engine type
     * @return update agent directory path, according input
     */
    public static String getUpdateDir(UAType type) {
        String result = getUAExecPath();

        switch (type) {
        case SIMPLE:
            result = result.concat(SIMPLE_TYPE_SUB_DIR);
            break;
        case WIFI:
            result = result.concat(WIFI_TYPE_SUB_DIR);
            break;
        case USB:
            result = result.concat(USB_TYPE_SUB_DIR);
            break;
        default:
            break;
        }

        return result;
    }

    /**
     * Update directory path where all temporary files located
     * and where current update engine is launched
     */
    public static String getUpdateDir() {
        return getUpdateDir(mUAType);
    }

    /**
     * Temporary file downloaded by RB Client
     */
    public static String getPathToTemporaryDwlFile() {
        String exec_path = getUAExecPath();

        switch (mUAType) {
        case SIMPLE:
            exec_path = exec_path.concat(SIMPLE_TYPE_SUB_DIR);
            break;
        case WIFI:
            exec_path = exec_path.concat(WIFI_TYPE_SUB_DIR);
            break;
        case USB:
            exec_path = exec_path.concat(USB_TYPE_SUB_DIR);
            break;
        default:
            break;
        }

        return new File(exec_path, DWL_UPDATE_PACKAGE_NAME).toString();
    }

    /**
     * Remove artifacts were created by previous launch of the RB update agent,
     * result.txt, delta.mld, etc.
     */
    public static boolean removeAgentArtifacts() {
        return removeAgentArtifacts(getPathToResultFile());
    }

    /**
     * Remove artifacts were created by previous launch of the RB update agent
     */
    public static boolean removeAgentArtifacts(String artifactPath) {
        boolean isSuccess = false;
        Path resultFile = FileSystems.getDefault().getPath(artifactPath);

        try {
            Files.deleteIfExists(resultFile);
            isSuccess = true;
        } catch (SecurityException | IOException  e) {
            CommonLog.w(LibOtaCommonLog.LogID.UH_REMOVE_TMP_ARTIFACTS_ERROR_IS, e.toString());
        }
        return isSuccess;
    }

    /**
     * Creates a zip file @{zipUpdatePath} from @{deltaPath} file that contains also partition list (parts.fstab) and
     * Redbend's agent configuration file (rb_ua.conf)
     *
     * @param deltaPath path
     * @param zipUpdatePath path
     */
    public static void makeZipUpdateFromDelta(String deltaPath, String zipUpdatePath) throws IOException {
        File zipFile = new File(zipUpdatePath);
        if (zipFile.exists()) {
            Files.delete(zipFile.toPath());
        }

        // allow update_engine read
        if (!zipFile.createNewFile()) {
            CommonLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, "Cannot create file" + zipFile);
        }
        if (!zipFile.setReadable(true, false)) {
            CommonLog.i(LibOtaCommonLog.LogID.GENERAL_STRING, "Cannot setReadable " + zipFile);
        }

        ZipOutputStream zipOutStream = new ZipOutputStream(new FileOutputStream(zipFile));
        zipOutStream.setLevel(Deflater.NO_COMPRESSION);
        zipOutStream.setMethod(ZipOutputStream.STORED);

        addFileToZip(zipOutStream, DELTA_FILE, deltaPath);
        addFileToZip(zipOutStream, AGENT_PARTITION_LIST_FILE, getAgentPartitionListPath());
        addFileToZip(zipOutStream, AGENT_CONFIG_WIFI_FILE, getAgentConfigPath());
        zipOutStream.flush();
        zipOutStream.close();
    }

    private static void addFileToZip(ZipOutputStream zipOutStream, String zipEntryName, String fileSrc) throws IOException {
        CRC32 crc32 = new CRC32();

        final int bufferSize = 1024 * 1024 * 4; // 4 MB
        try (FileInputStream inputFile = new FileInputStream(fileSrc)) {
            byte[] buffer = new byte[bufferSize];
            int byteCount;
            while ((byteCount = inputFile.read(buffer)) > -1) {
                crc32.update(buffer, 0, byteCount);
            }
        }

        try (FileInputStream inputFile = new FileInputStream(fileSrc)) {
            ZipEntry zipEntry = new ZipEntry(zipEntryName);
            zipEntry.setCrc(crc32.getValue());
            zipEntry.setSize(new File(fileSrc).length());
            zipOutStream.putNextEntry(zipEntry);
            byte[] buffer = new byte[bufferSize];
            int byteCount;
            while ((byteCount = inputFile.read(buffer)) != -1) {
                zipOutStream.write(buffer, 0, byteCount);
            }
            zipOutStream.closeEntry();
        }
    }

    /**
     * Get property of the RedBend agent configuration (rb_ua)
     */
    private static String getAgentProperty(String key) {

        if (mProperties == null) {
            initProperties();
        }
        String p = mProperties.getProperty(key);
        CommonLog.i(LibOtaCommonLog.LogID.UH_VALUE_FOR_KEY,
                "value: " + p + " returned for the key: " + key);
        return p;
    }

    /**
     * Set property for the RedBend agent configuration (rb_ua)
     */
    private static void setAgentProperty(String key, String value) {
        if (mProperties == null) {
            initProperties();
        }
        mProperties.setProperty(key, value);
        CommonLog.i(LibOtaCommonLog.LogID.UH_VALUE_FOR_KEY,
                "set value: " + value + " for the key: " + key);
    }
}
