/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.lib.swdlsecurelib;

import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperAlgorithm.RSA;
import static com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperPurpose.DECRYPT;
import static com.mitsubishielectric.ahu.efw.lib.swdlsecurelib.SwdlLog.SWDL_SECURE_LIB_FUNCTION_ID;

import android.os.IBinder;
import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperReturnCode;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperServiceManager;
import com.mitsubishielectric.ahu.efw.lib.keymasterwrapperservice.KeyMasterWrapperState;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.security.KeyManagementException;
import java.util.Map;

/*
 *  KeyMasterRsaWrapper - wrapper above RSA cipher operations
 */
final class KeyMasterRsaWrapper implements ICrypto {

    private final KeyMasterWrapperServiceManager mKeyMasterWrapperServiceManager =
            connectKeyMasterWrapperService();
    private long mHandle = 0;

    @Override
    public void begin(Map<ParamType, byte[]> params)
            throws CryptoOperationException, RemoteException, KeyManagementException {
        KeyMasterWrapperState state = mKeyMasterWrapperServiceManager.begin(RSA, DECRYPT, null);
        mHandle = state.getHandle();
        KeyMasterWrapperReturnCode returnCode = state.getReturnCode();

        if (returnCode == KeyMasterWrapperReturnCode.KEYS_INSTALLATION_ERROR) {
            throw new KeyManagementException("SWDL key was not installed");
        }
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            throw new CryptoOperationException("begin failed, res = " + returnCode.toString());
        }
    }

    @Override
    public byte[] update(byte[] input, int inputOffset, int inputLen)
            throws CryptoOperationException, RemoteException {
        byte[] output = new byte[0];
        byte[] encData = new byte[inputLen];
        System.arraycopy(input, inputOffset, encData, 0, inputLen);
        KeyMasterWrapperState state = mKeyMasterWrapperServiceManager.update(mHandle, encData);
        KeyMasterWrapperReturnCode returnCode = state.getReturnCode();
        byte[] out = state.getData();
        if (out != null) {
            output = out;
        }
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            throw new CryptoOperationException("update failed, res = " + returnCode.toString());
        }
        return output;
    }

    @Override
    public int finish(byte[] data, int outputOffset)
            throws CryptoOperationException, RemoteException {
        int len = 0;
        KeyMasterWrapperState state = mKeyMasterWrapperServiceManager.finish(mHandle, null);
        KeyMasterWrapperReturnCode returnCode = state.getReturnCode();

        byte[] out = state.getData();
        if (out != null) {
            System.arraycopy(out, 0, data, 0, out.length);
            len = out.length;
        }
        if (returnCode != KeyMasterWrapperReturnCode.OK) {
            throw new CryptoOperationException("finish failed, res = " + returnCode.toString());
        }
        return len;
    }

    @Override
    public void abort() throws RemoteException {
        mKeyMasterWrapperServiceManager.abort(mHandle);
    }

    /*
     * Connect to KeyMasterWrapper Service
     *
     * @return KeyMasterWrapperServiceManager IBinder
     */
    private static KeyMasterWrapperServiceManager connectKeyMasterWrapperService() {

        KeyMasterWrapperServiceManager keyMasterWrapper = null;

        IBinder keyMasterWrapperBinder =
                ExtSrvManager.getInstance().getService(Const.KEYMASTERWRAPPER_SERVICE);

        if (null != keyMasterWrapperBinder) {
            KeyMasterWrapperServiceManager.setBinder(keyMasterWrapperBinder);
            keyMasterWrapper = KeyMasterWrapperServiceManager.getInstance();
        } else {
            MLog.e(SWDL_SECURE_LIB_FUNCTION_ID, SwdlLog.CONNECTION_TO_KEY_MASTER_WRAPPER_FAILED);
        }

        return keyMasterWrapper;
    }
}
