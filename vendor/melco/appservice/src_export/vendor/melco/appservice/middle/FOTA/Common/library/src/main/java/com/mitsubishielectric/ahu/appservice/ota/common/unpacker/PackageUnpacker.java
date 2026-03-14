/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.unpacker;

import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.ota.common.Error;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageWhiteListChecker;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.EEcuType;
import com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.MelcoCertType;
import com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SecurePackageHandler;
import com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlErrorCode;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.mitsubishielectric.ahu.appservice.ota.common.build.config.bool.Secure.IsBuildSecure;
import static com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageWhiteListChecker.DELTA_MLD;
import static com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageWhiteListChecker.ENDPOINT_FW;
import static com.mitsubishielectric.ahu.appservice.ota.common.unpacker.PackageWhiteListChecker.SIRIUS_XM;

/**
 * Update package extractor. Extracts and decrypts update files from update package.
 * For example:
 * <pre>
 *    try {
 *      PackageUnpacker packageUnpacker = PackageUnpacker(context, updateFile, storeDirectory);
 *      packageUnpacker.unpack();
 *    } catch (IOException e) {
 *    }
 * </pre>
 *
 * @author Iurii Mysan
 */
public class PackageUnpacker {

    public static final int MCPU = 1;
    public static final int VCPU = 2;
    public static final int MCPU_VCPU = 4;

    private static final int BUFFER_SIZE = 1024;
    private String mRawUpdateFileName;
    private File mStoreDirectory;
    private String mStoreDirectoryPath;
    private int mHeaderSize = 0;

    private PackageHeader mPackageHeader = new PackageHeader(mHeaderSize);
    private PackageVersionInfo mPackageVersionInfo = new PackageVersionInfo();

    public PackageUnpacker(String fileName, String storeDirectory) {
        mRawUpdateFileName = fileName;
        mStoreDirectory = new File(storeDirectory);
        mStoreDirectoryPath = storeDirectory;
    }

    /**
     * Load update package.
     *
     * @param type type of unpacked part of update package (MCPU, VCPU, MCPU_VCPU)
     * @return <code>PackageVersionInfo</code> object if unpacking was successful
     * @throws IOException if failed to open package file or read data
     */
    public PackageVersionInfo unpack(int type) throws IOException {
        String jsonData = loadJsonData(mRawUpdateFileName);
        boolean result = loadPackageHeader(jsonData);

        if (result) {
            if (updateElementPresent(PackageWhiteListChecker.MCPU_ENC, (type == VCPU))) {
                if (updateElementPresent(PackageWhiteListChecker.VCPU_ENC, (type == MCPU))) {
                    extract(type);
                } else {
                    setPackageError(Error.ERROR_UNPACK_VCPU_UPDATE_MISSED);
                }
            } else {
                setPackageError(Error.ERROR_UNPACK_MCPU_UPDATE_MISSED);
            }
        } else {
            setPackageError(Error.ERROR_UNPACK_PACKAGE_HEADER);
        }
        if (mPackageVersionInfo == null) {
            setPackageError(Error.ERROR_GENERAL_FILE_IO);
        }

        return mPackageVersionInfo;
    }

    /**
     * Load update package.
     *
     * @param fileName name of package file and path
     * @throws IOException if failed open package file
     */
    private String loadJsonData(String fileName) throws IOException {
        String jsonData = "";
        byte[] buffer = new byte[BUFFER_SIZE];
        try (InputStream inputStream = new FileInputStream(fileName)) {
            if (inputStream.available() > 0) {
                int available = inputStream.read(buffer, 0, BUFFER_SIZE);
                jsonData = new String(Arrays.copyOfRange(buffer, 0, available));
            }
        } catch (FileNotFoundException e) {
            CommonLog.w(LibOtaCommonLog.LogID.PU_OPEN_FILE_ERROR_IS, fileName, e.toString());
            throw new IOException("Unable to open file " + fileName);
        }
        return jsonData;
    }


    private boolean updateElementPresent(String type, boolean skipCheck) {
        boolean present;
        if (!skipCheck) {
            present = packageElementPresent(type);
        } else {
            present = skipCheck;
        }
        return present;
    }

    private boolean packageElementPresent(String packageItem) {
        boolean present = false;
        for (Pair<String, Integer> element : mPackageHeader.packageMember.mMembers) {
            if (element.first.equals(packageItem)) {
                present = true;
            }
        }
        return present;
    }

    private boolean decrypt(EEcuType updateType, String secureFile, String decFile) {
        boolean result = false;
        PackageMember.PackageOffsets packageOffsets = mPackageHeader.packageMember.getOffsets(updateType);
        if (packageOffsets == null) {
            CommonLog.w(LibOtaCommonLog.LogID.PU_PARSE_PACKAGE_HEADER_ERROR_IS, "Invalid offsets");
            return false;
        }
        SwdlErrorCode status = SecurePackageHandler.decryptPackage(secureFile, decFile,
                packageOffsets.payload_offset, packageOffsets.payload_size,
                packageOffsets.FWEK_offset, packageOffsets.FWEK_size);
        if (status == SwdlErrorCode.SUCCESS) {
            result = true;
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.PU_DECRYPTION_ERROR, status.name());
        }

        return result;
    }

    private boolean verifyUpdateFile(String signatureFilePath, String certificateFilePath, MelcoCertType certType, String verifyFilePath) {
        boolean result = false;
       CommonLog.d(LibOtaCommonLog.LogID.PU_VERIFYING_PATH_SIGN_CERT_ARE,
               verifyFilePath + " using signature: " + signatureFilePath + " certificate: " + certificateFilePath);
       SwdlErrorCode status = SecurePackageHandler.verifyData(signatureFilePath, certificateFilePath, certType, verifyFilePath);

       if (status == SwdlErrorCode.SUCCESS) {
           CommonLog.i(LibOtaCommonLog.LogID.PU_VERIFICATION_SUCCESS);
           result = true;
       } else {
           CommonLog.w(LibOtaCommonLog.LogID.PU_VERIFICATION_FAILED, status.name());
       }
       return result;
    }

    private boolean fileCopy(String source, String dest, int offset, int size, EEcuType type) {
        boolean result = false;

        String fileDestName = new File(dest).getName();
        if (!PackageWhiteListChecker.isWhiteListed(fileDestName, type)) {
            CommonLog.w(LibOtaCommonLog.LogID.PU_FILE_COPY_ERROR,
                    "source: " + source + ", dest: " + dest + ", error: dest file name: " + fileDestName + " is not whitelisted");
            setPackageError(Error.ERROR_UNPACK_SIGNATURE_BYPASS);
            return false;
        }

        try (FileInputStream is = new FileInputStream(source);
            FileOutputStream os = new FileOutputStream(dest)) {
            long skipped = is.skip(offset);
            if (skipped == offset) {
                try (FileChannel sourceFile = is.getChannel();
                     FileChannel destFile = os.getChannel()) {
                    destFile.transferFrom(sourceFile, 0, size);
                    os.getFD().sync();
                    result = true;
                }
            } else {
                CommonLog.w(LibOtaCommonLog.LogID.PU_FILE_COPY_ERROR, "Skip operation is failed. "
                                                                + "offset: " + offset + ", skipped: " + skipped
                                                                + "source: " + source + ", dest: " + dest);
            }
        } catch (FileNotFoundException e) {
            CommonLog.w(LibOtaCommonLog.LogID.PU_FILE_COPY_ERROR, "source: " + source + ", dest: " + dest + ", error: " + e.toString());
        } catch (IOException e) {
            CommonLog.w(LibOtaCommonLog.LogID.PU_FILE_COPY_ERROR, "source: " + source + ", dest: " + dest + ", error: " + e.toString());
        }
        if (!result) {
            setPackageError(Error.ERROR_GENERAL_FILE_IO);
        }
        return result;
    }

    private boolean decryptMCPU() throws IOException {
        boolean result = false;
        String decMCPUFile = new File(mStoreDirectoryPath, PackageWhiteListChecker.MCPU_DEC).getPath();
        extendFilePermissions(decMCPUFile);

        CommonLog.i(LibOtaCommonLog.LogID.ENCRYPTED_MCPU_FILE_PATH, mRawUpdateFileName);
        CommonLog.i(LibOtaCommonLog.LogID.DECRYPTED_MCPU_FILE_PATH, decMCPUFile);
        result = decrypt(EEcuType.MCPU, mRawUpdateFileName, decMCPUFile);

        if (result) {
            CommonLog.i(LibOtaCommonLog.LogID.PU_MCPU_DECRYPTION_SUCCESS);
            result = parseMCPU(decMCPUFile);
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.PU_MCPU_DECRYPTION_ERROR);
            setPackageError(Error.ERROR_SECURITY_MCPU_DECRYPTION);
        }

        return result;
    }

    private boolean parseMCPU(String mcpuPackage) throws IOException {
        boolean resultDeltaMLD = false;
        String jsonData = loadJsonData(mcpuPackage);
        int index = findJson(jsonData);

        if (index != -1) {
            HeaderSection mCpuHeaderSection = new HeaderSection();
            try {
                mCpuHeaderSection.parse(new JSONObject(jsonData));
                for (Pair<String, Integer> member : mCpuHeaderSection.packageMember.mMembers) {
                    String storeName = new File(mStoreDirectory, trimName(member.first)).getPath();
                    resultDeltaMLD = fileCopy(mcpuPackage, storeName, index, member.second, EEcuType.MCPU);
                    if (!resultDeltaMLD) {
                        break;
                    }
                    index += member.second;
                }

                // Remove MCPU.dec file
                deleteTempFile(new File(mcpuPackage).getName());

                if (!resultDeltaMLD) {
                    return false;
                }

                String sigFilePath = "";
                String certFilePath = "";
                String deltaFilePath = "";

                try {
                    sigFilePath = new File(mStoreDirectory, trimName(mCpuHeaderSection.packageMember.mMembers.get(0).first)).getPath();
                    certFilePath = new File(mStoreDirectory, trimName(mCpuHeaderSection.packageMember.mMembers.get(1).first)).getPath();
                    deltaFilePath = new File(mStoreDirectory, trimName(mCpuHeaderSection.packageMember.mMembers.get(2).first)).getPath();

                    List<String> pathList = new ArrayList<>();
                    pathList.add(trimName(mCpuHeaderSection.packageMember.mMembers.get(0).first));
                    pathList.add(trimName(mCpuHeaderSection.packageMember.mMembers.get(1).first));
                    pathList.add(trimName(mCpuHeaderSection.packageMember.mMembers.get(2).first));

                    for (String path : pathList) {
                        if (!PackageWhiteListChecker.isWhiteListed(path, EEcuType.MCPU)) {
                            CommonLog.w(LibOtaCommonLog.LogID.PU_FILE_COPY_ERROR, path + " is not whitelisted");
                            setPackageError(Error.ERROR_UNPACK_SIGNATURE_BYPASS);
                            return false;
                        } else {
                            CommonLog.d(LibOtaCommonLog.LogID.PU_FILE_COPY_ERROR, path + " is whitelisted");
                        }
                    }

                    resultDeltaMLD = verifyUpdateFile(sigFilePath, certFilePath, MelcoCertType.MCPU, deltaFilePath);
                } catch (IndexOutOfBoundsException e) {
                    setPackageError(Error.ERROR_UNPACK_MCPU_FILELIST);
                    CommonLog.w(LibOtaCommonLog.LogID.PU_UNPACK_MCPU_ERROR);
                }

                // Remove MCPU signature file
                deleteTempFile(new File(sigFilePath).getName());
                // Remove MCPU certificate file
                deleteTempFile(new File(certFilePath).getName());

                if (resultDeltaMLD) {
                    jsonData = loadJsonData(deltaFilePath);
                    index = findJson(jsonData);
                    if (index != -1) {
                        jsonData = jsonData.substring(0, index);
                        FileSectionMCPU mCpuFileSection = new FileSectionMCPU();
                        mCpuFileSection.parse(new JSONObject(jsonData));
                        List<Pair<String, Integer>> members = mCpuFileSection.packageMember.mMembers;

                        int offsetSize = index;
                        Pair<String, Integer> deltaElement = members.get(0);
                        // Check MCPU update file name from the update package
                        CommonLog.i(LibOtaCommonLog.LogID.PU_MCPU_IGNORED_DELTA_ELEMENT, deltaElement.first);
                        if (!DELTA_MLD.equals(deltaElement.first)) {
                            resultDeltaMLD = PackageWhiteListChecker.isWhiteListed(deltaElement.first);
                        } else {
                            resultDeltaMLD = true;
                        }

                        String deltaMLDFilePath = new File(mStoreDirectory, trimName(DELTA_MLD)).getPath();

                        if (resultDeltaMLD) {

                            resultDeltaMLD = fileCopy(deltaFilePath, deltaMLDFilePath, offsetSize, deltaElement.second, EEcuType.MCPU);
                            offsetSize += deltaElement.second;

                            if (resultDeltaMLD) {
                                extendFilePermissions(deltaMLDFilePath);

                                for (Pair<String, Integer> member : members) {
                                    String memberName = member.first;
                                    Integer memberSize = member.second;

                                    if (SIRIUS_XM.equals(memberName) || ENDPOINT_FW.equals(memberName)) {
                                        CommonLog.i(LibOtaCommonLog.LogID.PU_MCPU_PRESENT_MEMBER, memberName);
                                        String filePath = new File(mStoreDirectory, memberName).getPath();
                                        boolean fileCopyResult = fileCopy(deltaFilePath, filePath, offsetSize, memberSize, EEcuType.MCPU);
                                        if (fileCopyResult) {
                                            offsetSize += memberSize;
                                            extendFilePermissions(filePath);
                                            if(SIRIUS_XM.equals(memberName)) {
                                                mPackageVersionInfo.isSXMUpdatePresent = true;
                                                mPackageVersionInfo.setSiriusXMFilePath(filePath);
                                            } else {
                                                mPackageVersionInfo.isEthernetEndpointUpdatePresent = true;
                                            }
                                        }
                                    } else if (DELTA_MLD.equals(memberName)) {
                                        continue;
                                    } else {
                                        CommonLog.i(LibOtaCommonLog.LogID.PU_MCPU_IGNORED_MEMBER, memberName);
                                    }
                                }
                                mPackageVersionInfo.setMCPUPackageVersion(mCpuFileSection);
                                mPackageVersionInfo.setWhatsNewInformation(mCpuFileSection);
                            }
                            deleteTempFile(new File(deltaFilePath).getName());
                        } else {
                            setPackageError(Error.ERROR_UNPACK_SIGNATURE_BYPASS);
                            resultDeltaMLD = false;
                        }
                    } else {
                        setPackageError(Error.ERROR_UNPACK_MCPU_HEADER);
                        CommonLog.w(LibOtaCommonLog.LogID.PU_UNPACK_MCPU_HEADER_ERROR);
                        resultDeltaMLD = false;
                    }
                } else {
                    setPackageError(Error.ERROR_SECURITY_MCPU_SIGNATURE);
                    CommonLog.w(LibOtaCommonLog.LogID.PU_SECURITY_MCPU_SIGNATURE_ERROR);
                }
            } catch (JSONException e) {
                setPackageError(Error.ERROR_UNPACK_MCPU_FILELIST);
                CommonLog.w(LibOtaCommonLog.LogID.PU_UNPACK_MCPU_FILELIST_ERROR_IS, e.toString());
                resultDeltaMLD = false;
            }
        }

        return resultDeltaMLD;
    }

    private boolean parseVCPU(String vcpuPackage) throws IOException {
        boolean result = false;
        InputStream inputStream;
        String jsonData = loadJsonData(vcpuPackage);
        int index = findJson(jsonData);
        if (index != -1) {
            HeaderSection mVpuHeaderSection = new HeaderSection();
            try {
                boolean fail = false;
                mVpuHeaderSection.parse(new JSONObject(jsonData));
                for (Pair<String, Integer> member : mVpuHeaderSection.packageMember.mMembers) {
                    String storeName = new File(mStoreDirectory, trimName(member.first)).getPath();
                    if (fileCopy(vcpuPackage, storeName, index, member.second, EEcuType.VCPU)) {
                        CommonLog.d(LibOtaCommonLog.LogID.PU_VCPU_COIED_BYTES_TO, member.second, storeName);
                        if (!extractVCPUFileList(storeName)) {
                            CommonLog.w(LibOtaCommonLog.LogID.PU_EXTRACT_VCPU_FILELIST_ERROR);
                            fail = true;
                            break;
                        }
                    } else {
                        fail = true;
                        break;
                    }
                    index += member.second;
                    deleteTempFile(new File(storeName).getName());
                }

                result = !fail;
            } catch (JSONException e) {
                setPackageError(Error.ERROR_UNPACK_VCPU_HEADER);
                CommonLog.w(LibOtaCommonLog.LogID.PU_PARSE_VCPU_ERROR);
                result = false;
            }
        } else {
            setPackageError(Error.ERROR_UNPACK_VCPU_HEADER);
        }

        // Remove VCPU package file
        deleteTempFile(new File(vcpuPackage).getName());

        return result;
    }

    private boolean extractVCPUFileList(String fileName) throws IOException {
        boolean result = false;
        InputStream inputStream;

        String jsonData = loadJsonData(fileName);
        int index = findJson(jsonData);
        if (index == -1) {
            setPackageError(Error.ERROR_UNPACK_VCPU_HEADER);
            CommonLog.w(LibOtaCommonLog.LogID.PU_JSON_FILE_NOT_FOUND_ERROR_IS, fileName);
        } else {
            FileSectionVCPU fileSectionVCPU = new FileSectionVCPU();
            try {
                fileSectionVCPU.parse(new JSONObject(jsonData));
                String storeName = new File(mStoreDirectory,
                        trimName(fileSectionVCPU.packageMember.mMembers.get(0).first)).getPath();

                int size = fileSectionVCPU.packageMember.mMembers.get(0).second;
                if (!fileCopy(fileName, storeName, index, size, EEcuType.VCPU)) {
                    return false;
                } else {
                    extendFilePermissions(storeName);
                }
                if (fileSectionVCPU.securitySection != null) {
                    for (Pair<String, Integer> member : fileSectionVCPU.securitySection.mMembers) {
                        size -= member.second;
                    }
                }
                String dlvcVerifyFile = new File(mStoreDirectoryPath, "DlVC_UC.ver").getPath();
                if (!fileCopy(storeName, dlvcVerifyFile, 0, size, EEcuType.VCPU)) {
                    return false;
                }

                index = size;
                if (fileSectionVCPU.securitySection != null) {
                    for (Pair<String, Integer> member : fileSectionVCPU.securitySection.mMembers) {
                        String f = new File(member.first).toPath().getFileName().toString();
                        String storeNameSec = new File(mStoreDirectoryPath, f).getPath();
                        if (!fileCopy(storeName, storeNameSec, index, member.second, EEcuType.VCPU)) {
                            return false;
                        }
                        index += member.second;
                    }

                    result = verifyUpdateFile(new File(mStoreDirectoryPath, "signature").getPath(),
                            new File(mStoreDirectoryPath, "certificate").getPath(),
                            MelcoCertType.VCPU,
                            new File(dlvcVerifyFile).getPath());
                    if (!result) {
                        if (IsBuildSecure()) {
                            setPackageError(Error.ERROR_SECURITY_VCPU_SIGNATURE);
                        } else {
                            CommonLog.w(LibOtaCommonLog.LogID.PU_SECURITY_VCPU_SIGNATURE_ERROR);
                            result = true;
                        }
                    }
                    if (result) {
                        mPackageVersionInfo.addVCPUPackageVersion(fileSectionVCPU);
                    }
                } else {
                    setPackageError(Error.ERROR_UNPACK_VCPU_HEADER);
                    CommonLog.w(LibOtaCommonLog.LogID.PU_VCPU_NO_SECURITY_SECTION_ERROR, fileName);
                }
                // Remove temp file
                deleteTempFile(new File(dlvcVerifyFile).getName());
            } catch (JSONException e) {
                setPackageError(Error.ERROR_UNPACK_VCPU_FILELIST);
                CommonLog.w(LibOtaCommonLog.LogID.PU_UNPACK_VCPU_FILELIST_ERROR_IS, e.toString());
                result = false;
            }
        }

        // Remove list of security files
        deleteTempFile(SecuritySection.SIGNATURE);
        deleteTempFile(SecuritySection.SIGNATURE_MAC);
        deleteTempFile(SecuritySection.CERTIFICATE);
        deleteTempFile(SecuritySection.CERTIFICATE_MAC);

        return result;
    }

    private boolean extract(int type) throws IOException {
        boolean result = false;
        switch (type) {
            case VCPU: {
                if (decryptVCPU()) {
                    result = true;
                }
                return result;
            }
            case MCPU: {
                if (decryptMCPU()) {
                    result = true;
                }
                return result;
            }
            case MCPU_VCPU: {
                if (decryptMCPU()) {
                    if (decryptVCPU()) {
                        result = true;
                    }
                }
                return result;
            }
            default:
                return result;
        }
    }

    private boolean decryptVCPU() throws IOException {
        boolean result = false;
        String decVCPUFile = new File(mStoreDirectoryPath, PackageWhiteListChecker.VCPU_DEC).getPath();

        CommonLog.i(LibOtaCommonLog.LogID.ENCRYPTED_VCPU_FILE_PATH, mRawUpdateFileName);
        CommonLog.i(LibOtaCommonLog.LogID.DECRYPTED_VCPU_FILE_PATH, decVCPUFile);

        result = decrypt(EEcuType.VCPU, mRawUpdateFileName, decVCPUFile);

        if (result) {
            CommonLog.i(LibOtaCommonLog.LogID.PU_VCPU_DECRYPTION_SUCCESS);
            result = parseVCPU(decVCPUFile);
        } else {
            setPackageError(Error.ERROR_SECURITY_VCPU_DECRYPTION);
            CommonLog.w(LibOtaCommonLog.LogID.PU_VCPU_DECRYPTION_ERROR);
        }

        return result;
    }

    private int findJson(String data) {
        int index = data.indexOf("}]}");
        return (index > 0 ? (index + 3) : index);
    }

    private boolean loadPackageHeader(String jsonData) {
        boolean result = false;
        int index = findJson(jsonData);

        if (index != -1) {
            mHeaderSize = index;
            mPackageHeader = new PackageHeader(mHeaderSize);
            mPackageVersionInfo = new PackageVersionInfo();
            try {
                mPackageHeader.parse(new JSONObject(jsonData.substring(0, index)));
                mPackageVersionInfo.setCommonPackageVersion(mPackageHeader);
                result = true;
            } catch (JSONException e) {
                CommonLog.w(LibOtaCommonLog.LogID.PU_PARSE_PACKAGE_HEADER_ERROR_IS, e.toString());
            }
        } else {
            CommonLog.w(LibOtaCommonLog.LogID.PU_LOAD_PACKAGE_HEADER_ERROR);
        }
        if (!result) {
            setPackageError(Error.ERROR_UNPACK_PACKAGE_HEADER);
        }
        return result;
    }

    private void setPackageError(int error) {
        if (mPackageVersionInfo == null) {
            mPackageVersionInfo = new PackageVersionInfo();
        }
        mPackageVersionInfo.packageError = error;
    }

    /**
     * Delete fileName from the OTA temporary folder
     *
     * @param fileName to delete (not a path)
     * @return <code>true</code> if the fileName is successfully deleted,
     *         <code>false</code> otherwise
     */
    private boolean deleteTempFile(String fileName) {
        boolean result = false;
        File file = new File(mStoreDirectoryPath, fileName);
        try {
            result = file.delete();
        } catch (SecurityException e) {
            CommonLog.w(LibOtaCommonLog.LogID.PU_FILE_DELETE_ERROR_IS, fileName + " with error: " + e.toString());
        }

        return result;
    }

    /**
     * Trim file name from the package header
     *
     * Remove whitespaces as well as any path name separators and references to upper directories
     */
    private String trimName(String name) {
        String trimmed = null;
        if (name != null) {
            trimmed = name.trim();
            trimmed = new File(trimmed).toPath().getFileName().toString();
        }
        return trimmed;
    }

    // Extend file permissions in order to allow 'other' processes to read and execute it
    private void extendFilePermissions(String path) {
        new File(path).setReadable(true, false);
        new File(path).setExecutable(true, false);
    }

    public static List<String> getUnpackFileNameWhitelist() {
        return PackageWhiteListChecker.UNPACK_FILE_NAME_WHITELIST;
    }
}
