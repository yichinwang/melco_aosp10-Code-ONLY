/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common;

import android.os.IBinder;
import android.os.RemoteException;
import android.os.SystemProperties;
import android.text.TextUtils;

import java.io.IOException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.Signature;
import java.security.SignatureException;
import java.security.UnrecoverableEntryException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Base64;
import java.util.Objects;

import com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr.ECUCertAliasServiceManager;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog.LogID;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * {@link MelcoSecurityPL} is a helper class, which allows to interact with {@link ECUCertAliasServiceManager}
 * and handles {@link IBinder} related stuff. Method {@link #onEcuConnectAction(ECUCertAliasServiceManager)}
 * must be defined by user, according needs/
 */
public class MelcoSecurityPL {
    private static final String TAG = "MelcoSecurityPL";
    private static final String KEYSTORE_NAME = "AndroidKeyStore";
    private static String mKeyAlias = null;

    /**
     * Method to get Key Alias
     *
     * @return String value of KeyAlias
     */
    public static String getKeyAlias() {
        if (mKeyAlias == null) {
            try {
                mKeyAlias = ECUCertAliasServiceManager.getInstance().getKeyAlias(Const.WIFI_PACKAGE);
            } catch (RemoteException e) {
                CommonLog.w(LogID.MSPL_EXCEPTION_IS, e.toString());
            }
            if (TextUtils.isEmpty(mKeyAlias)) {
                CommonLog.i(LogID.MSPL_GET_ECU_KEY_ALIAS, "is empty");
                mKeyAlias = null;
            } else {
                CommonLog.i(LogID.MSPL_GET_ECU_KEY_ALIAS, Objects.toString(mKeyAlias));
            }
        }
        return mKeyAlias;
    }

    /**
     * Getter for FCA certificates array size
     * @return int value of certificates length keystore
     */
    public static int getX509CertificateChainSize() {
        int result = 0;
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_NAME);
            keyStore.load(null);

            if (keyStore.isKeyEntry(getKeyAlias())) {
                result = keyStore.getCertificateChain(getKeyAlias()).length;
            } else  {
                CommonLog.d(LogID.MSPL_KEY_ENTRY_IS_NOT_PRESENT);
            }

        } catch (IOException | CertificateException | NoSuchAlgorithmException | KeyStoreException e) {
            CommonLog.w(LogID.MSPL_EXCEPTION_IS, e.toString());
        }

        CommonLog.d(LogID.MSPL_GET_CERTIFICATE_CHAIN_SIZE, result);

        return result;
    }

    /**
     * Getter for FCA X509Certificate
     * @return String value of certificate in Base64 format from keystore
     */
    public static String getX509Certificate(int index) {
        String result = null;

        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_NAME);
            keyStore.load(null);

            if (keyStore.isKeyEntry(getKeyAlias())) {
                Certificate certificate = keyStore.getCertificateChain(getKeyAlias())[index];
                result = Base64.getEncoder().encodeToString(certificate.getEncoded());
            } else {
                CommonLog.d(LogID.MSPL_KEY_ENTRY_IS_NOT_PRESENT);
            }
        } catch (IOException | CertificateException | NoSuchAlgorithmException | KeyStoreException e) {
            CommonLog.w(LogID.MSPL_EXCEPTION_IS, e.toString());
        }

        CommonLog.d(LogID.MSPL_GET_X509_CERTIFICATE, Objects.toString(result));

        return result;
    }

    /**
     * Method to generate signatureSHA256withRSA
     * Signature requested from keystore will be returned as Base64 str
     * @return String value of signature in Base64 format
     */
    public static String signatureSHA256withRSA(byte[] data) {
        String result = null;
        String alias = getKeyAlias();

        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_NAME);
            keyStore.load(null);

            if (keyStore.isKeyEntry(alias)) {
                KeyStore.Entry entry = keyStore.getEntry(alias, null);

                if (entry instanceof KeyStore.PrivateKeyEntry) {
                    Signature sign = Signature.getInstance("SHA256withRSA");

                    sign.initSign(((KeyStore.PrivateKeyEntry) entry).getPrivateKey());
                    sign.update(data);
                    result = Base64.getEncoder().encodeToString(sign.sign());
                }

                if (MelcoPL.isForcedUpdate()) {
                    boolean res = false;
                    if (getX509CertificateChainSize() > 0) {
                        Signature signVerify = Signature.getInstance("SHA256withRSA");
                        signVerify.initVerify(keyStore.getCertificateChain(getKeyAlias())[0]);
                        signVerify.update(data);
                        res = signVerify.verify(Base64.getDecoder().decode(result));
                    }
                    CommonLog.d(LogID.MSPL_SIGNATURE_VERIFIED, Objects.toString(res));
                }
            } else {
                CommonLog.d(LogID.MSPL_KEY_ENTRY_IS_NOT_PRESENT);
            }
        } catch (KeyStoreException | NoSuchAlgorithmException | CertificateException |
                InvalidKeyException | IOException | UnrecoverableEntryException |
                SignatureException e) {
            CommonLog.w(LogID.MSPL_EXCEPTION_IS, e.toString());
        }

        CommonLog.d(LogID.MSPL_SIGNATURE_SHA256_WITH_RSA, Objects.toString(result));

        return result;
    }

    /**
     * Method to generate digestSHA256
     * Digest requested will be returned as Base64 str
     * @return String value of digest in Base64 format
     */
    public static String digestSHA256(byte[] data) {
        String result = null;

        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            result = Base64.getEncoder().encodeToString(messageDigest.digest(data));
        } catch (NoSuchAlgorithmException e) {
            CommonLog.w(LogID.MSPL_EXCEPTION_IS, e.toString());
        }
        return result;
    }

    /**
     * Getter of Product FCA ROOTCA Code signing certificate,
     * placed directly on file system
     *
     * @return file path depending on PRODUCT_ENABLED build flag
     */
    public static String getFCACodeSigningRootCertPath() {
        String certFileName = "/vendor/security/fca_root_ca.pem";

        if (isProductEnabled()) {
            CommonLog.d(LogID.GENERAL_STRING, "Platform's certificate used for code signing: " + certFileName);
            return certFileName;
        } else {
            // TODO FIXME Current Code signing Root CA DEV cert issued by MELCO DEV instead of FCA DEV
            // So this certificate could not be used
            // return "/vendor/dev/root-certs/fca_root_ca.pem";
            return getFCACodeSigningRootCertPathFromAppResources();
        }
    }

    /**
     * Getter of the Product FCA ROOTCA Code signing certificate,
     * placed directly in application resources
     *
     * @return app relative cert path
     */
    public static String getFCACodeSigningRootCertPathFromAppResources() {
        String certFileName ="L0.DEV_FCA_ROOT_CA.pem";
        CommonLog.d(LogID.GENERAL_STRING, "App resources certificate used for code signing: " + certFileName);
        return certFileName;
    }

    /**
     * Return relative path of the corresponding keystore
     */
    public static String getFCAECUIdentityKeystorePath() {
        String certFileName ="/vendor/security/fca_id_root_ca.pem";
        String keystoreFileName = "melco2.jks";
        // Keystore file path must be same with BasicService:360 -  MelcoPL.getFilesDir()
        createAndSaveKeystore(new File(MelcoPL.getFilesDir(null), keystoreFileName),
                              new File(certFileName));
        CommonLog.d(LogID.GENERAL_STRING, "Platform's FCA ROOT CA certificate used for ECU ID: " + certFileName);
        return keystoreFileName;
    }
    /**
     * Get relative path to keystore that contains ECU Identity FCA CA certificate
     *
     * @return file path
     */
    public static String getFCAECUIdentityKeystorePathFromAppResources() {
        String keystoreName = "melcoca.bks";
        CommonLog.d(LogID.GENERAL_STRING, "App resources keystore  used for ECU ID: " + keystoreName);
        return keystoreName;
    }

    /*
     * Create and save BKS keystore on file system
     *
     * @param keystoreFile file to save keystore
     * @param certFile path to certificate to add to keystore. Can be <code>null</code>
     */
    private static KeyStore createAndSaveKeystore(File keystoreFile, File certFile) {
        KeyStore keystore = null;
        try {
            // Keystore type must be same which is used by VdmRawFactory
            keystore = KeyStore.getInstance("BKS");
            keystore.load(null, null);
            // Add certificate to keystore
            if (certFile != null) {
                CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
                FileInputStream certis = new FileInputStream(certFile);
                X509Certificate cert = (X509Certificate) certFactory.generateCertificate(certis);
                keystore.setCertificateEntry("fca_id_root_ca", cert);
            }
            // Remove keystore file if it already exists
            if (keystoreFile.exists()) {
                keystoreFile.delete();
            }
            keystoreFile.createNewFile();
            FileOutputStream fos = new FileOutputStream(keystoreFile);
            keystore.store(fos, new char[0]);
            fos.close();
        } catch (KeyStoreException | IOException | NoSuchAlgorithmException | CertificateException e) {
            CommonLog.w(LogID.MSPL_EXCEPTION_IS, e.toString());
        }
        return keystore;
    }

    /**
     * Check whether PRODUCT_ENABLED build time parameter was set.
     * This could be checked in runtime using Android property ro.vendor.build.product
     *
     * @return <code>true</code> if ro.vendor.product.enabled = true
     */
    private static boolean isProductEnabled() {
        return new Boolean(SystemProperties.get("ro.vendor.build.product"));
    }

    public static void init() {
        ExtSrvManager extSrvManager = Objects.requireNonNull(ExtSrvManager.getInstance(), "ExtSrvManager is null");
        IBinder binder = Objects.requireNonNull(extSrvManager.getService(Const.ECUCERT_SERVICE), "");
        ECUCertAliasServiceManager.setBinder(binder);
    }
}
