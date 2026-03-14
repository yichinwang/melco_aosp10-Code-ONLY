/* COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.example.aliasecucertdummyapp;

import static com.mitsubishielectric.ahu.efw.lib.common.Const.ECUCERT_SERVICE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_PACKAGE;
import static com.mitsubishielectric.ahu.efw.lib.common.Const.ESM_SERVICE;
import static java.nio.charset.StandardCharsets.UTF_8;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.ecucertaliasmgr.ECUCertAliasServiceManager;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import java.io.IOException;
import java.security.InvalidKeyException;
import java.security.KeyStore;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.UnrecoverableKeyException;
import java.security.cert.Certificate;
import java.security.cert.CertificateException;
import java.util.Base64;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;

public class MainActivity extends Activity {
    private static final String TAG = "TestECUCertAliasManager";

    private TextView text;
    private TextView baseText;
    private TextView encyptedText;
    private TextView decryptedText;

    private static String mKeyAlias = "";
    private ServiceConnection mESMServiceConnection;

    private String getKeyAlias() {
        if (mKeyAlias.isEmpty()) {
            try {
                Log.d(TAG, "Alias requested from ECUCertAliasServiceManager");
                mKeyAlias =
                        ECUCertAliasServiceManager.getInstance()
                                .getKeyAlias(getApplicationContext().getPackageName());
            } catch (RemoteException e) {
                Log.w(TAG, e.getMessage(), e);
                mKeyAlias = "";
            }
        } else {
            Log.d(TAG, "Returned cached alias");
        }

        return mKeyAlias;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        Button getKeyAlias = new Button(this);
        getKeyAlias.setText("getKeyAlias");
        text = new TextView(this);
        baseText = new TextView(this);
        encyptedText = new TextView(this);
        decryptedText = new TextView(this);

        getKeyAlias.setOnClickListener(
                new Button.OnClickListener() {
                    public void onClick(View v) {
                        try {
                            String alias = getKeyAlias();
                            Log.i(TAG, "Alias: " + alias);
                            if (!alias.isEmpty()) {
                                KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
                                keyStore.load(null);
                                boolean result = keyStore.isKeyEntry(alias);
                                text.setText(result ? alias + " valid" : alias + " not valid");
                                Certificate cert = keyStore.getCertificate(alias);
                                PrivateKey key = (PrivateKey) keyStore.getKey(alias, null);
                                String cipherString = "This is text to cipher";
                                baseText.setText("Base text: " + cipherString);
                                String encryptedString = encrypt(cipherString, cert);
                                encyptedText.setText("Encrypted text: " + encryptedString);
                                String decryptedString = decrypt(encryptedString, key);
                                decryptedText.setText("Decrypted text: " + decryptedString);
                                Log.i(TAG, cert.toString());
                            }
                        } catch (KeyStoreException
                                | IOException
                                | NoSuchAlgorithmException
                                | CertificateException
                                | UnrecoverableKeyException
                                | NoSuchPaddingException
                                | InvalidKeyException
                                | BadPaddingException
                                | IllegalBlockSizeException e) {
                            Log.e(TAG, e.getMessage(), e);
                        }
                    }
                });

        try {
            connectToEsmService();
        } catch (InterruptedException e) {
            Log.e(TAG, e.getMessage());
            e.printStackTrace();
        }

        layout.addView(getKeyAlias);
        layout.addView(text);
        layout.addView(baseText);
        layout.addView(encyptedText);
        layout.addView(decryptedText);
        setContentView(layout);
    }

    private void connectToECUCertAliasManager() {
        IBinder binder = ExtSrvManager.getInstance().getService(ECUCERT_SERVICE);
        if (binder != null) {
            ECUCertAliasServiceManager.setBinder(binder);
            Log.i(TAG, "Connected to ECUCertService");
        }
    }

    private String encrypt(String plainText, Certificate cert)
            throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException,
                    BadPaddingException, IllegalBlockSizeException {
        Cipher encryptCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        encryptCipher.init(Cipher.ENCRYPT_MODE, cert.getPublicKey());
        byte[] cipherText = encryptCipher.doFinal(plainText.getBytes(UTF_8));
        return Base64.getEncoder().encodeToString(cipherText);
    }

    private String decrypt(String cipherText, PrivateKey key)
            throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidKeyException,
                    BadPaddingException, IllegalBlockSizeException {
        byte[] bytes = Base64.getDecoder().decode(cipherText);
        Cipher decriptCipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        decriptCipher.init(Cipher.DECRYPT_MODE, key);
        return new String(decriptCipher.doFinal(bytes), UTF_8);
    }

    private void connectToEsmService() throws InterruptedException {
        Lock lock = new ReentrantLock();
        Condition condition = lock.newCondition();
        Intent intent = new Intent();
        intent.setClassName(ESM_PACKAGE, ESM_SERVICE);
        lock.lock();
        try {
            mESMServiceConnection =
                    new ServiceConnection() {
                        public void onServiceConnected(ComponentName name, IBinder binder) {
                            lock.lock();
                            try {
                                if (binder != null) {
                                    Log.i(TAG, "Connected to ESM");
                                    ExtSrvManager.setBinder(binder);
                                    connectToECUCertAliasManager();
                                    condition.signal();
                                }
                            } finally {
                                lock.unlock();
                            }
                        }

                        public void onServiceDisconnected(ComponentName name) {
                            Log.i(TAG, "Disconnected from ESM");
                        }
                    };
            getApplicationContext().bindService(intent, mESMServiceConnection, BIND_AUTO_CREATE);
            condition.await(1, TimeUnit.MINUTES);
        } finally {
            lock.unlock();
        }
    }
}
