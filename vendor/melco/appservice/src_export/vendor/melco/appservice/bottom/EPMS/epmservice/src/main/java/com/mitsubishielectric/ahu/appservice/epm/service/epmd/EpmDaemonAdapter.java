/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.epmd;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmDaemon;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.IEpmdCallback;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog;
import com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/** Implement interaction with EPM daemon */
public final class EpmDaemonAdapter implements IEpmDaemonAdapter {
    private final IEpmdCallback mCallback;
    private IEpmDaemon mEpmDaemon;

    public EpmDaemonAdapter(IEpmdCallback callback) {
        this.mCallback = callback;
        connectToEpmd();
    }

    @Override
    public boolean enableEndpoint() {
        try {
            mEpmDaemon.enableEndpoint();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_ENABLE_ENDPOINT_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean disableEndpoint() {
        try {
            mEpmDaemon.disableEndpoint();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_DISABLE_ENDPOINT_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean hwReset() {
        try {
            mEpmDaemon.hwReset();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_HW_RESET_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean connect(String ifName) {
        try {
            return mEpmDaemon.connect(ifName, mCallback);
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_CONNECT_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean disconnect() {
        try {
            mEpmDaemon.disconnect();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_DISCONNECT_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean checkStartup() {
        try {
            mEpmDaemon.checkStartup();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_CHECK_STARTUP_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean startHealthCheck() {
        try {
            mEpmDaemon.startHealthCheck();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_START_HEALTH_CHECK_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean stopHealthCheck() {
        try {
            mEpmDaemon.stopHealthCheck();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_STOP_HEALTH_CHECK_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean startDiagRead() {
        try {
            mEpmDaemon.startDiagRead();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_START_DIAG_READ_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean stopDiagRead() {
        try {
            mEpmDaemon.stopDiagRead();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_STOP_DIAG_READ_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean startAudioStream() {
        try {
            mEpmDaemon.startAudioStream();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_START_AUDIO_STREAM_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean stopAudioStream() {
        try {
            mEpmDaemon.stopAudioStream();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_STOP_AUDIO_STREAM_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean startUpdate(String path) {
        try {
            mEpmDaemon.startUpdate(path);
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_START_UPDATE_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean continueUpdate() {
        try {
            mEpmDaemon.continueUpdate();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_CONTINUE_UPDATE_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean stopUpdate() {
        try {
            mEpmDaemon.stopUpdate();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_STOP_UPDATE_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean requestVersion() {
        try {
            mEpmDaemon.requestVersion();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_REQUEST_VERSION_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    @Override
    public boolean usbConnectionTimeout() {
        try {
            mEpmDaemon.usbConnectionTimeout();
            return true;
        } catch (RemoteException e) {
            logException(LogID.EPMDADAPTER_CONNECTION_TIMEOUT_REMOTE_EXCEPTION, e);
        }
        return false;
    }

    private void connectToEpmd() {
        try {
            mEpmDaemon = IEpmDaemon.getService();
        } catch (RemoteException e) {
            logException(EndPointServiceLog.LogID.EPMDADAPTER_CONNECT_TO_EPMD_REMOTE_EXCEPTION, e);
        }

        if (mEpmDaemon == null) {
            MLog.w(EPMS_FUNCTION_ID, EndPointServiceLog.LogID.EPMDADAPTER_CONNECT_TO_EPMD_NULL);
        } else {
            MLog.w(EPMS_FUNCTION_ID, EndPointServiceLog.LogID.EPMDADAPTER_CONNECT_TO_EPMD_SUCCESS);
        }
    }
}
