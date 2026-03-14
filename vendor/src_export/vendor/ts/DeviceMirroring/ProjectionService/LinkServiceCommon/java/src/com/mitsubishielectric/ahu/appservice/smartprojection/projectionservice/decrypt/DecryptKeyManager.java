/////////////////////////////////////////////////////////////////
/// Copyright � 2018-2019 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file    DecryptKeyManager.java
/// @brief   The class of manager decrypt key.
/// @details The class of manager decrypt key.
/// @version 1.0
/// @author  zhangshuo
/// @date    2019-06-26
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2019-06-26              zhangshuo         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.decrypt;

import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.Context;
import android.os.Bundle;
import android.os.IBinder;
import android.os.RemoteException;
import android.os.Message;
import android.os.Handler;
import java.util.HashMap;
import java.util.Map;

import java.io.IOException;
import java.io.File;
import java.io.FileNotFoundException;
import java.nio.channels.FileChannel;
import java.io.FileInputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;

import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.AES;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.RSA;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.DECRYPT;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

public class DecryptKeyManager {
    private static final String TAG = DecryptKeyManager.class.getSimpleName();

    private static final boolean DEBUG = false;
    private static final int INIT_KEY_INSTALL_SERVICE = 1;
    private static final int RETRY_TIME = 100;
    private static final String AA_KEY_PATH = "/system/etc/devicemirror/";
    private String mRootCertPath = null;
    private String mClientCertPath = null;
    private String mPrivateKeyPath = null;
    private String mHuMode = null;
    private boolean mIsConnectToKey = false;
    private boolean mIsSetAaKey = false;
    private static DecryptKeyManager mDecryptKeyManager = null;
    private String mRootCert = null;
    private String mClientCert = null;
    private String mPrivateKey = null;
    private DecryptKeyListener mDecryptKeyListener = null;
    private static final byte[] nonce = new byte[] {
        (byte)0x27, (byte)0x19, (byte)0x45, (byte)0x8c,
        (byte)0x23, (byte)0x65, (byte)0x89, (byte)0xed,
        (byte)0x3c, (byte)0xa6, (byte)0x11, (byte)0x36,
        (byte)0x23, (byte)0xf9, (byte)0x57, (byte)0xdb};

    private DecryptKeyManager(Context context) {
        connectToEsm(context);
    }

    /**
     * Get the Decrypt Key Manager.
     */
    public static synchronized DecryptKeyManager getInstance(Context context) {
        if (mDecryptKeyManager == null) {
            mDecryptKeyManager = new DecryptKeyManager(context);
        }
        return mDecryptKeyManager;
    }

    /**
     * set HU mode.
     */
    public void setHuMode(String mode) {
        LogUtil.info(TAG, "setMode mode is : " + mode);
        mHuMode = mode;
        if (!mIsSetAaKey && mIsConnectToKey) {
            setAaCertKey();
        }
    }

    /**
     * set HU mode.
     */
    public synchronized void setAaCertKey() {
        LogUtil.info(TAG, "setAaCertKey mHuMode: " + mHuMode);
        mIsSetAaKey = true;
        new Thread() {
            public void run() {
                LogUtil.info(TAG, "setAaCertKey, handle in thread!");
                String tmpPatch = "defaultKey";
                if (mHuMode != null) {
                    tmpPatch = mHuMode;
                }
                mRootCertPath = AA_KEY_PATH + tmpPatch + "/RootCert.txt";
                mClientCertPath = AA_KEY_PATH + tmpPatch + "/ClientCert.txt";
                mPrivateKeyPath = AA_KEY_PATH + tmpPatch + "/PrivateKey.txt";
                LogUtil.info(TAG, "setKeyPath mRootCertPath: " + mRootCertPath);
                LogUtil.info(TAG, "setKeyPath mClientCertPath: " + mClientCertPath);
                LogUtil.info(TAG, "setKeyPath mClientCertPath: " + mClientCertPath);
                setClientCert(decryptFile(mClientCertPath));
                setRootCert(decryptFile(mRootCertPath));
                setPrivateKey(decryptFile(mPrivateKeyPath));
                if (mClientCert != null && mRootCert != null && mPrivateKey != null) {
                    if (mDecryptKeyListener != null) {
                        mDecryptKeyListener.decryptKeySuccess();
                    } else {
                        LogUtil.info(TAG, "mDecryptKeyListener is null");
                    }
                }
            }
        }.start();
    }

    /**
     * connect to esm service.
     *
     * @context Context context.
     */
    public void connectToEsm(Context context) {
        ServiceConnection serviceConnection;
        Intent intent = new Intent();
        intent.setClassName(Const.ESM_PACKAGE, Const.ESM_SERVICE);

        serviceConnection = new ServiceConnection() {
            public void onServiceConnected(ComponentName name, IBinder binder) {
                if (binder == null) {
                    return;
                }
                ExtSrvManager.setBinder(binder);
                LogUtil.info(TAG, "Connected to ECM");
                connectToKeyInstallDiagService();
            }

            public void onServiceDisconnected(ComponentName name) {
            }
        };
        context.bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE);
    }

    private Handler mHandler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            switch (msg.what) {
                case INIT_KEY_INSTALL_SERVICE:
                    connectToKeyInstallDiagService();
                    break;
                default:
                    break;
            }
        }
    };

    /**
     * connect to Key Install DiagService.
     *
     */
    private void connectToKeyInstallDiagService() {
        if (ExtSrvManager.getInstance() == null) {
            LogUtil.info(TAG, "ExtSrvManager service is not started");
            return;
        }
        IBinder binder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
        if (binder != null) {
            KeyMasterWrapperServiceManager.setBinder(binder);
            mIsConnectToKey = true;
            if (mHuMode != null && !mIsSetAaKey) {
                setAaCertKey();
            } else {
                LogUtil.info(TAG, "DMM has not get HUMode!");
            }
            LogUtil.info(TAG, "Connected to KEYMASTERWRAPPER_SERVICE");
        } else {
            LogUtil.info(TAG, "KEYMASTERWRAPPER_SERVICE is not start retry");
            if (mHandler != null) {
                mHandler.sendEmptyMessageDelayed(INIT_KEY_INSTALL_SERVICE, RETRY_TIME);
            }
        }
    }

    /**
     * get Key Install DiagService bind.
     *
     */
    public IBinder getKeyInstallDiagService() {
        IBinder binder = ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);
        return binder;
    }

    /**
     * set Key Install DiagService bind.
     *
     */
    public void setKeyInstallDiagService(IBinder binder) {
        if (binder != null) {
            KeyMasterWrapperServiceManager.setBinder(binder);
            LogUtil.info(TAG, "Connected to KEYMASTERWRAPPER_SERVICE");
        }
    }

    /**
     * Decrypt by rsa.
     *
     * @param data need decrpt string data.
     * @return byte[].
     */
    public byte[] decryptByRsa(String data) {
        KeyMasterWrapperServiceManager keyMasterWrapperServiceManager =
                KeyMasterWrapperServiceManager.getInstance();
        long handle;
        byte[] encryptData = data.getBytes();
        byte[] decryptData = new byte[0];
        KeyMasterWrapperState state;
        KeyMasterWrapperReturnCode returnCode;

        try {
            // state = keyMasterWrapperServiceManager.begin(1, RSA, DECRYPT, null);
            state = keyMasterWrapperServiceManager.begin(RSA, DECRYPT, null);
            if (state == null) {
                LogUtil.error(TAG, "decryptByRsa state is null");
                return null;
            }
            handle = state.getHandle();
            returnCode = state.getReturnCode();
            if (returnCode != KeyMasterWrapperReturnCode.OK) {
                LogUtil.error(TAG, "decryptByRsa begin res = " + returnCode);
                return null;
            }

            state = keyMasterWrapperServiceManager.update(handle, encryptData);
            if (state == null) {
                LogUtil.error(TAG, "keyMasterWrapperServiceManager update state is null");
                return null;
            }
            returnCode = state.getReturnCode();
            if (state.getData() != null) {
                decryptData = concatenateByteArrays(encryptData, state.getData());
            }
            if (returnCode != KeyMasterWrapperReturnCode.OK) {
                LogUtil.error(TAG, "decryptByRsa update res = " + returnCode);
                keyMasterWrapperServiceManager.abort(handle);
                return null;
            }

            state = keyMasterWrapperServiceManager.finish(handle, null);
            if (state == null) {
                LogUtil.error(TAG, "keyMasterWrapperServiceManager finish state is null");
                return null;
            }
            returnCode = state.getReturnCode();
            if (state.getData() != null) {
                decryptData = concatenateByteArrays(decryptData, state.getData());
            }
            if (returnCode != KeyMasterWrapperReturnCode.OK) {
                LogUtil.error(TAG, "decryptByRsa finish res = " + returnCode);
                return null;
            }

            if (returnCode == KeyMasterWrapperReturnCode.OK) {
                LogUtil.info(TAG, "decryptByRsa success, decrypt data: "
                    + new String(decryptData));
                return decryptData;
            } else {
                LogUtil.error(TAG, "decryptByRsa fail");
                return null;
            }

        } catch (RemoteException remoteException) {
            LogUtil.error(TAG, "decryptByRsa remoteException:" + remoteException.toString());
            return null;
        }
    }

    /**
     * copy byte arrays.
     *
     * @param byte[].
     * @param byte[].
     * @return byte[].
     */
    private byte[] concatenateByteArrays(byte[] first, byte[] second) {
        byte[] result = new byte[first.length + second.length];
        System.arraycopy(first, 0, result, 0, first.length);
        System.arraycopy(second, 0, result, first.length, second.length);
        return result;
    }

    /**
     * Decrypt by rsa.
     *
     * @param encryptData need decrpt byte data.
     * @return byte[].
     */
    public byte[] decryptByAes(byte[] encryptData, byte[] nonce) {
        KeyMasterWrapperServiceManager keyMasterWrapperServiceManager =
                KeyMasterWrapperServiceManager.getInstance();

        long handle;
        byte[] decryptData = new byte[0];
        KeyMasterWrapperState state;
        KeyMasterWrapperReturnCode returnCode;
        try {
            //state = keyMasterWrapperServiceManager.begin(0, AES, DECRYPT, nonce);
            state = keyMasterWrapperServiceManager.begin(AES, DECRYPT, nonce);
            if (state == null) {
                LogUtil.error(TAG, "decryptByAes state is null");
                return null;
            }
            if (DEBUG) {
                LogUtil.debug(TAG, "decryptByAes begin state is:" + state);
            }
            handle = state.getHandle();
            returnCode = state.getReturnCode();
            if (DEBUG) {
                LogUtil.debug(TAG, "decryptByAes begin returnCode is:" + returnCode);
            }
            if (returnCode != KeyMasterWrapperReturnCode.OK) {
                LogUtil.error(TAG, "decryptByAes begin res = " + returnCode);
                return null;
            }

            state = keyMasterWrapperServiceManager.update(handle, encryptData);
            if (state == null) {
                LogUtil.error(TAG, "state is null");
                return null;
            }
            returnCode = state.getReturnCode();
            if (DEBUG) {
                LogUtil.debug(TAG, "decryptByAes update returnCode is:" + returnCode);
            }
            if (state.getData() != null) {
                decryptData = concatenateByteArrays(decryptData, state.getData());
                if (DEBUG) {
                    LogUtil.debug(TAG, "decryptByAes update decryptData is:"
                        + Arrays.toString(decryptData));
                }
            }
            if (returnCode != KeyMasterWrapperReturnCode.OK) {
                LogUtil.error(TAG, "decryptByAes update res = " + returnCode);
                keyMasterWrapperServiceManager.abort(handle);
                return null;
            }

            state = keyMasterWrapperServiceManager.finish(handle, null);
            if (state == null) {
                LogUtil.error(TAG, "state is null finish");
                return null;
            }
            returnCode = state.getReturnCode();
            if (state.getData() != null) {
                decryptData = concatenateByteArrays(decryptData, state.getData());
                if (DEBUG) {
                    LogUtil.debug(TAG, "decryptByAes finish decryptData is:"
                        + Arrays.toString(decryptData));
                }
            }
            if (returnCode != KeyMasterWrapperReturnCode.OK) {
                LogUtil.error(TAG, "decryptByAes finish res = " + returnCode);
                return null;
            }

            if (returnCode == KeyMasterWrapperReturnCode.OK) {
                LogUtil.info(TAG, "decryptByAes success");
                return decryptData;
            } else {
                LogUtil.error(TAG, "decryptByAes fail");
                return null;
            }

        } catch (RemoteException remoteException) {
            LogUtil.error(TAG, "decryptByAes remoteException:" + remoteException.toString());
            return null;
        }
    }

    /**
     * decrypt file by file name.
     *
     * @param fileName file name.
     * @return ming file content.
     */
    public String decryptFile(String fileName) {
        LogUtil.debug(TAG, "decrptFile fileName is:" + fileName);
        if (!isFileExist(fileName)) {
            LogUtil.debug(TAG, "decrptFile file is not exist");
            return null;
        }
        String cipherText = null;
        String plaintext = null;
        try {
            byte[] encryptData = readFile(fileName);
            if (DEBUG) {
                LogUtil.debug(TAG, "decrptFile encryptData is:"
                    + Arrays.toString(encryptData));
            }
            byte[] decryptData = decryptByAes(encryptData, nonce);
            if (DEBUG) {
                LogUtil.debug(TAG, "decrptFile decryptData is:"
                    + Arrays.toString(decryptData));
            }
            if (decryptData != null) {
                plaintext = new String(decryptData);
            } else {
                LogUtil.warning(TAG, "decrptFile decryptData is null");
            }
            if (DEBUG) {
                LogUtil.debug(TAG, "decrptFile ming is:" + plaintext);
            }
        } catch (IOException ioException) {
            LogUtil.warning(TAG, "decrptFile ioException:"
                + ioException.toString());
        }
        return plaintext;
    }

    /**
     * Decrypt file.
     *
     * @param fileName need decrpt file name.
     * @return file content.
     */
    public static boolean isFileExist(String fileName) {
        File file = new File(fileName);
        if (file.exists()) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * read data from file.
     *
     * @param filename.
     * @return byte[].
     * @throws IOException IOException.
     */
    private static byte[] readFile(String filename) throws IOException {
        File file = new File(filename);
        if (!file.exists()) {
            throw new FileNotFoundException(filename);
        }

        FileChannel channel = null;
        FileInputStream fs = null;
        try {
            fs = new FileInputStream(file);
            channel = fs.getChannel();
            ByteBuffer byteBuffer = ByteBuffer.allocate((int) channel.size());
            while ((channel.read(byteBuffer)) > 0) {
                // do nothing
                // System.out.println("reading");
            }
            return byteBuffer.array();
        } catch (IOException ioException) {
            ioException.printStackTrace();
            throw ioException;
        } finally {
            try {
                if (channel != null) {
                    channel.close();
                }
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
            try {
                if (fs != null) {
                    fs.close();
                }
            } catch (IOException ioException) {
                ioException.printStackTrace();
            }
        }
    }

    /**
     * Get root cert.
     *
     */
    public String getRootCert() {
        return mRootCert;
    }

    /**
     * Get client cert.
     *
     */
    public String getClientCert() {
        return mClientCert;
    }

    /**
     * Get private key.
     *
     */
    public String getPrivateKey() {
        return mPrivateKey;
    }

    /**
     * set root cert.
     *
     * @param rootCert String.
     */
    public void setRootCert(String rootCert) {
        mRootCert = rootCert;
    }

    /**
     * set client cert.
     *
     * @param clientCert String.
     */
    public void setClientCert(String clientCert) {
        mClientCert = clientCert;
    }

    /**
     * set private key.
     *
     * @param privateKey String.
     */
    public void setPrivateKey(String privateKey) {
        mPrivateKey = privateKey;
    }

    public interface DecryptKeyListener {
        void decryptKeySuccess();
    }

    public void addDecryptKeyListener(DecryptKeyListener decryptKeyListener) {
        mDecryptKeyListener = decryptKeyListener;
    }

    public void removeDecryptKeyListener() {
        mDecryptKeyListener = null;
    }

}

