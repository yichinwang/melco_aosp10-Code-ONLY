/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FOTA_CALLBACK_NOTIFY_STATUS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.FOTA_CALLBACK_REMOTE_EXCEPTION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.logException;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/** FotaCallback class implements: Storing the callback value. Notifies about a status update. */
public final class FotaCallback implements IFotaCallback, IUpdateStatusNotifier {
    private IUpdateResultCallback mUpdateResultCallback;

    public FotaCallback(IUpdateResultCallback callback) {
        mUpdateResultCallback =
                Objects.requireNonNull(
                        callback, "EPMS. FotaCallback: updateResultCallBack should not be null");
    }

    @Override
    public void registerCallback(IUpdateResultCallback callback) {
        mUpdateResultCallback = callback;
    }

    public void notifyStatus(EUpdateStatus status) {
        if (mUpdateResultCallback == null) {
            throw new IllegalStateException("IUpdateResultCallback not set");
        } else {
            try {
                mUpdateResultCallback.onUpdateFinished(status);
                MLog.i(EPMS_FUNCTION_ID, FOTA_CALLBACK_NOTIFY_STATUS, status.toString());
            } catch (RemoteException e) {
                logException(FOTA_CALLBACK_REMOTE_EXCEPTION, e);
            }
        }
    }
}
