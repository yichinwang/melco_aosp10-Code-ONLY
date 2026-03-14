/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.test;

import static android.content.Context.BIND_AUTO_CREATE;
import static org.junit.Assert.*;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.res.AssetManager;
import android.os.IBinder;
import android.support.test.InstrumentationRegistry;
import android.support.test.runner.AndroidJUnit4;
import android.util.Log;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.MelcoCertType;
import com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SecurePackageHandler;
import com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlErrorCode;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;

/*
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class SwdlInstrumentedTest {
    private static final String TAG = "SWDLSecureLibInstrumentedTest";
    private static final String TEST_DATA_DIR_NAME = "swdlSecureLibTestAppData";
    private static final String UPDATE_PACKAGES_ROOT_DIR =
            InstrumentationRegistry.getTargetContext().getFilesDir() + "/" + TEST_DATA_DIR_NAME;
    private static final String SW_UPDATE_PACKAGE_OUT_DIR = UPDATE_PACKAGES_ROOT_DIR + "/";
    private static final String ASSET_DIR_SEC_IMAGE = "SecureImage";
    private static String ASSET_DIR_CORRUPT_PACKAGE = "CorruptSWUpdatePackage";
    private static String ASSET_DIR_CORRUPT_FWEK = "CorruptFWEK";
    private static String ASSET_DIR_WRONG_FWEK = "WrongFWEK";
    private static String ASSET_DIR_INVALID_DATA = "SWUpdateWithInvalidData";
    private static String ASSET_DIR_INVALID_SIGN = "SWUpdateWithInvalidSign";
    private static String ASSET_DIR_SIGN_WITH_WRONG_CERT = "SWUpdateSignWithWrongCert";
    private static final String PATH_TO_SECURE_IMAGE = SW_UPDATE_PACKAGE_OUT_DIR + "secimage.swpkg";
    private static final String DECRYPT_MCPU_SECURE_IMAGE =
            SW_UPDATE_PACKAGE_OUT_DIR + "mcpuupdateSW.zip";
    private static final String PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE =
            SW_UPDATE_PACKAGE_OUT_DIR + "mcpu.crt";
    private static final String PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE =
            SW_UPDATE_PACKAGE_OUT_DIR + "mcpusignature.sig";
    private static final String PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE =
            SW_UPDATE_PACKAGE_OUT_DIR + "updateSW.bin";
    private static final String WRONG_PATH_TO_FILE = "/sdcard/test/file_for_test.txt";
    private static final Context testAppContext = InstrumentationRegistry.getContext();
    private static final AssetManager am = testAppContext.getAssets();

    @BeforeClass
    public static void setup() {
        ServiceConnection serviceConnection;
        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);
        serviceConnection =
                new ServiceConnection() {
                    public void onServiceConnected(ComponentName name, IBinder binder) {
                        if (binder != null) {
                            ExtSrvManager.setBinder(binder);
                            Log.i(TAG, "Connection with ESM service was established");
                        } else {
                            throw new IllegalStateException(
                                    "Connection with ESM service was not established");
                        }
                    }

                    public void onServiceDisconnected(ComponentName name) {}
                };
        Context appContext = InstrumentationRegistry.getTargetContext();
        appContext.bindService(intent, serviceConnection, BIND_AUTO_CREATE);
    }

    @AfterClass
    public static void tearDown() {
        removeFolder(new File(UPDATE_PACKAGES_ROOT_DIR));
    }

    @Test
    public void decryptAndVerifySecImage() throws IOException {
        cpyAssetDir(ASSET_DIR_SEC_IMAGE, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2992, 0, 256));
        unzipFile(SW_UPDATE_PACKAGE_OUT_DIR, DECRYPT_MCPU_SECURE_IMAGE);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.verifyData(
                        PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE,
                        PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE,
                        MelcoCertType.MCPU,
                        PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE));
    }

    @Test
    public void decryptSWUpdateByCorruptFWEK() throws IOException {
        cpyAssetDir(ASSET_DIR_CORRUPT_FWEK, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2992, 0, 256));
    }

    @Test
    public void decryptCorruptSWUpdatePackage() throws IOException {
        cpyAssetDir(ASSET_DIR_CORRUPT_PACKAGE, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2992, 0, 256));
        unzipFile(SW_UPDATE_PACKAGE_OUT_DIR, DECRYPT_MCPU_SECURE_IMAGE);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE,
                        PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE,
                        MelcoCertType.MCPU,
                        PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE));
    }

    @Test
    public void decryptSWUpdateByWrongFWEK() throws IOException {
        cpyAssetDir(ASSET_DIR_WRONG_FWEK, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2992, 0, 256));
    }

    @Test
    public void decryptSWUpdateWithInvalidData() throws IOException {
        cpyAssetDir(ASSET_DIR_INVALID_DATA, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2992, 0, 256));
        unzipFile(SW_UPDATE_PACKAGE_OUT_DIR, DECRYPT_MCPU_SECURE_IMAGE);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE,
                        PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE,
                        MelcoCertType.MCPU,
                        PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE));
    }

    @Test
    public void decryptSWUpdateWithInvalidSign() throws IOException {
        cpyAssetDir(ASSET_DIR_INVALID_SIGN, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2992, 0, 256));
        unzipFile(SW_UPDATE_PACKAGE_OUT_DIR, DECRYPT_MCPU_SECURE_IMAGE);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE,
                        PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE,
                        MelcoCertType.MCPU,
                        PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE));
    }

    @Test
    public void decryptSWUpdateSignWithWrongCert() throws IOException {
        cpyAssetDir(ASSET_DIR_SIGN_WITH_WRONG_CERT, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 3152, 0, 256));
        unzipFile(SW_UPDATE_PACKAGE_OUT_DIR, DECRYPT_MCPU_SECURE_IMAGE);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE,
                        PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE,
                        MelcoCertType.MCPU,
                        PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE));
    }

    @Test
    public void decryptPackageWrongParam() throws IOException {
        cpyAssetDir(ASSET_DIR_SEC_IMAGE, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        WRONG_PATH_TO_FILE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2656, 0, 256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, WRONG_PATH_TO_FILE, 256, 2656, 0, 256));
    }

    @Test
    public void verifyDataWrongParam() throws IOException {
        cpyAssetDir(ASSET_DIR_INVALID_SIGN, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.SUCCESS,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 256, 2992, 0, 256));
        unzipFile(SW_UPDATE_PACKAGE_OUT_DIR, DECRYPT_MCPU_SECURE_IMAGE);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        WRONG_PATH_TO_FILE,
                        PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE,
                        MelcoCertType.MCPU,
                        PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE,
                        WRONG_PATH_TO_FILE,
                        MelcoCertType.MCPU,
                        PASS_TO_MCPU_UPDATES_FILE_FROM_SEC_IMAGE));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.verifyData(
                        PASS_TO_MCPU_SIGNATURE_FILE_FROM_SEC_IMAGE,
                        PASS_TO_MCPU_CERT_FILE_FROM_SEC_IMAGE,
                        MelcoCertType.MCPU,
                        WRONG_PATH_TO_FILE));
    }

    @Test
    public void decryptSecImageWrongOffsetAndSize() throws IOException {
        cpyAssetDir(ASSET_DIR_SEC_IMAGE, UPDATE_PACKAGES_ROOT_DIR);
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 461, 124544, 210, 256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 466, 124534, 210, 256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 466, 124544, 21, 256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 466, 124544, 210, 26));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 0, 124544, 210, 256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 465, 0, 210, 256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 466, 124544, 0, 256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE, DECRYPT_MCPU_SECURE_IMAGE, 466, 124544, 210, 0));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE,
                        DECRYPT_MCPU_SECURE_IMAGE,
                        1000000000,
                        124544,
                        210,
                        256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE,
                        DECRYPT_MCPU_SECURE_IMAGE,
                        466,
                        1000000000,
                        210,
                        256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE,
                        DECRYPT_MCPU_SECURE_IMAGE,
                        466,
                        124544,
                        1000000000,
                        256));
        assertEquals(
                SwdlErrorCode.OTHER_ERROR,
                SecurePackageHandler.decryptPackage(
                        PATH_TO_SECURE_IMAGE,
                        DECRYPT_MCPU_SECURE_IMAGE,
                        466,
                        124544,
                        210,
                        10000000));
    }

    private void unzipFile(String outDir, String pathToZipFile) throws IOException {
        ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(pathToZipFile));
        ZipEntry zipEntry;
        while ((zipEntry = zipInputStream.getNextEntry()) != null) {
            FileOutputStream fileOutputStream = new FileOutputStream(outDir + zipEntry.getName());
            for (int readByte = zipInputStream.read();
                    readByte != -1;
                    readByte = zipInputStream.read()) {
                fileOutputStream.write(readByte);
            }
            zipInputStream.closeEntry();
            fileOutputStream.close();
        }
        zipInputStream.close();
    }

    private static void cpyAssetDir(String assetDir, String absoluteDst) throws IOException {
        File newDir = new File(absoluteDst);
        if (newDir.exists() || newDir.mkdirs()) {
            String[] ls = am.list(assetDir);
            if (ls == null || ls.length == 0) {
                throw new IllegalStateException("List is empty: " + assetDir);
            }
            for (String file : ls) {
                File newFile = new File(newDir.getAbsolutePath() + "/" + file);
                if (newFile.exists() || newFile.createNewFile()) {
                    try (InputStream in = am.open(assetDir + "/" + file);
                            OutputStream out = new FileOutputStream(newFile)) {
                        cpyFile(in, out);
                    }
                } else {
                    throw new IllegalStateException(
                            "File not created: " + newFile.getAbsolutePath());
                }
            }
        } else {
            throw new IllegalStateException(
                    "Can't create directory: "
                            + newDir.getAbsolutePath()
                            + ". Please give me storage permission");
        }
    }

    private static void cpyFile(InputStream src, OutputStream dst) throws IOException {
        byte[] buf = new byte[1024];
        int len;
        while ((len = src.read(buf, 0, buf.length)) != -1) {
            dst.write(buf, 0, len);
        }
    }

    private static void removeFolder(File file) {
        if (file.isDirectory()) {
            for (File subFile : file.listFiles()) {
                removeFolder(subFile);
            }
        }
        file.delete();
    }
}
