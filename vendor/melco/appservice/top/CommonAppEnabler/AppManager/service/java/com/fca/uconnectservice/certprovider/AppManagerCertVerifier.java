/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.fca.uconnectservice.certprovider;

import static android.content.pm.PackageManager.GET_SIGNATURES;

import static com.fca.uconnectservice.log.Const.DELIMITER_TWO_COLONS;

import android.content.Context;
import android.content.pm.Signature;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.RemoteException;
import android.util.Base64;

import com.fca.uconnectservice.AppManagerService;
import com.fca.uconnectservice.log.AppManagerServiceLog;
import com.fca.uconnectservice.packagemanagerapi.PackageManagerApi;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertProviderServiceManager;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.ConfigType;
import com.mitsubishielectric.ahu.efw.lib.melcocertprovider.libcertproviderservice.CertificateVerificationStatus;

import java.io.InputStream;
import java.io.File;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.security.cert.Certificate;
import java.security.cert.CertificateEncodingException;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Objects;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class AppManagerCertVerifier {
    private final String PUBLIC_KEY = "-----BEGIN CERTIFICATE-----%n%s-----END CERTIFICATE-----";

    private final String DRM_JAR_FILE_NAME = "drm.jar";

    /**
     * AppManagerCertVerifier constructor. Context is needed for
     * PackageManager instance getting
     */
    private final Context mContext;

    public AppManagerCertVerifier() {
        mContext = AppManagerService.getContext();
    }

    public boolean isCertificateValid(File file) {
        boolean result = false;
        ArrayList<String> certificates = new ArrayList<String>();

        if (file.getName().equals(DRM_JAR_FILE_NAME)) {
            certificates = getCertificatesFromJar(file);
        }
        else {
            certificates = getCertificatesFromApk(file);
        }

        if (certificates == null || certificates.isEmpty()) {
            result = false;
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMCV_NO_CERT, file.getName());
        } else {
            CertProviderServiceManager certProvider = null;
            try {
                certProvider = new CertProviderServiceManager();
                certProvider.init(ConfigType.SECOND_PARTY);
                for (String certificate : certificates) {
                    CertificateVerificationStatus res = certProvider.
                            verifyCertificate(certificate.getBytes());
                    if (res == CertificateVerificationStatus.OK) {
                        result = true;
                        break;
                    }
                }
            } catch (RemoteException | IllegalStateException e) {
                result = false;
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMCV_CERT_READING_ISSUE,
                        file.getName() + DELIMITER_TWO_COLONS + Objects.toString(e.getMessage()));
            }
        }

        return result;
    }

    private ArrayList<String> getCertificatesFromApk(File file) {
        ArrayList<String> certificates = new ArrayList<String>();

        if (file != null && file.exists()) {
            PackageManager pm = mContext.getPackageManager();
            PackageInfo info = pm.getPackageArchiveInfo(file.getAbsolutePath(), GET_SIGNATURES);
            if (info != null) {
                Signature[] allSignatures = info.signatures;
                certificates = getCerificatesFromSignatures(allSignatures);
            } else {
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMCV_GET_CERTS_FROM_APK_NO_SIGNATURES,
                        file.getName());
            }
        } else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMCV_GET_CERTS_FROM_APK_NO_FILE);
        }
        return certificates;
    }

    private ArrayList<String> getCertificatesFromJar(File file) {

        ArrayList<String> certificates = new ArrayList<String>();

        if (file != null && file.exists()) {
            try (JarFile jarFile = new JarFile(file)) {
                for (Enumeration<JarEntry> entry = jarFile.entries(); entry.hasMoreElements(); ) {
                    JarEntry jarEntry = entry.nextElement();
                    if (jarEntry.isDirectory() || jarEntry.getName().startsWith("META-INF")) {
                        continue;
                    }
                    InputStream inStream = jarFile.getInputStream(jarEntry);
                    byte[] buffer = new byte[16384];
                    //for getCertificates it is neccessary to stream jarEntry
                    while(inStream.read(buffer) != -1);
                    Certificate[] certs = jarEntry.getCertificates();
                    if (certs != null) {
                        for (Certificate c: certs){
                            String certStr = String.format(PUBLIC_KEY,
                                    new String(Base64.encodeToString(c.getEncoded(), 0)));

                            certificates.add(certStr);
                        }
                    }
                    else {
                        MLog.w(AppManagerServiceLog.FUNC_ID,
                                AppManagerServiceLog.LOG_ID_AMCV_GET_CERTS_FROM_JAR_NO_SIGNATURES,
                                file.getName());
                    }
                }
            } catch (SecurityException | IOException | CertificateEncodingException e) {
                certificates.add("");
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMCV_GET_CERTS_FROM_JAR_EXCEPTION,
                        file.getName() + DELIMITER_TWO_COLONS + Objects.toString(e.getMessage()));
            }
        }
        else {
            MLog.w(AppManagerServiceLog.FUNC_ID,
                    AppManagerServiceLog.LOG_ID_AMCV_GET_CERTS_FROM_JAR_NO_FILE);
        }
        return certificates;
    }

    private ArrayList<String> getCerificatesFromSignatures(Signature[] signatures) {
        ArrayList<String> certificates = new ArrayList<String>();
        for (Signature s : signatures) {
            try {
                // Extract the certificate from the signature
                CertificateFactory certFactory = CertificateFactory.getInstance("X509");
                byte[] signatureBytes = s.toByteArray();
                InputStream in = new ByteArrayInputStream(signatureBytes);
                X509Certificate cert = (X509Certificate)
                        certFactory.generateCertificate(in);
                // Encode binary DER format to ASCII String
                String certStr = String.format(PUBLIC_KEY,
                        new String(Base64.encodeToString(cert.getEncoded(), 0)));
                certificates.add(certStr);

            } catch (CertificateException e) {
                certificates.add("");
                MLog.w(AppManagerServiceLog.FUNC_ID,
                        AppManagerServiceLog.LOG_ID_AMCV_CERT_EXCEPTION);
            }
        }
        return certificates;
    }

    /**
     * The method checks if application has no valid FCA signature
     * @param packageName of application to check
     * @return true if application is signed and signature is valid
     */
    public boolean isApkCertified(String packageName) {
        boolean result = false;
        // if application has no valid FCA signature it shouldn't be launched
        String launchingApkPath = new PackageManagerApi().launchingApkPath(packageName);

        if (launchingApkPath != null && !launchingApkPath.isEmpty()) {
            File launchingApkFile = new File(launchingApkPath);
            if (launchingApkFile.exists()) {
                result = isCertificateValid(launchingApkFile);
                if (result) {
                    MLog.d(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AMCV_IS_CERTIFIED, packageName);
                } else {
                    MLog.w(AppManagerServiceLog.FUNC_ID,
                            AppManagerServiceLog.LOG_ID_AMCV_IS_NOT_CERTIFIED, packageName);
                }
            }
        }

        return result;
    }
}
