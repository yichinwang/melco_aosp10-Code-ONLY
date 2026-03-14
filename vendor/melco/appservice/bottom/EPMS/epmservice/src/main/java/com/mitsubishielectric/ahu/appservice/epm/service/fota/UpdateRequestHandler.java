/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.fota;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.URH_CHECK_UPDATE_REQUEST_STATUS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.URH_REGISTER_CALLBACK;

import com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota.IFotaTaskCreator;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;
import java.util.concurrent.Executor;

/** UpdateRequestHandler class implements FW and CFG update request. */
public final class UpdateRequestHandler implements IUpdateRequestHandler {
    private final IUpdateRequestChecker mUpdateRequestChecker;
    private final IFotaCallback mFotaCallback;
    private final Executor mExecutor;
    private final IFotaTaskCreator mTaskCreator;

    public UpdateRequestHandler(
            IUpdateRequestChecker requestChecker,
            IFotaCallback callBack,
            Executor executor,
            IFotaTaskCreator taskCreator) {
        mUpdateRequestChecker =
                Objects.requireNonNull(
                        requestChecker,
                        "EPMS. UpdateRequestHandler: updateRequestChecker should not be null");
        mFotaCallback =
                Objects.requireNonNull(
                        callBack, "EPMS. UpdateRequestHandler: fotaCallback should not be null");
        mExecutor =
                Objects.requireNonNull(
                        executor, "EPMS. UpdateRequestHandler: executor should not be null");
        mTaskCreator =
                Objects.requireNonNull(
                        taskCreator, "EPMS. UpdateRequestHandler: taskCreator should not be null");
    }

    @Override
    public EUpdateRequestResult update(String path, IUpdateResultCallback callback) {
        EUpdateRequestResult status = mUpdateRequestChecker.checkUpdateRequest(path);

        if (status == EUpdateRequestResult.NO_ERROR) {
            MLog.i(EPMS_FUNCTION_ID, URH_CHECK_UPDATE_REQUEST_STATUS, status.toString());

            mFotaCallback.registerCallback(callback);
            MLog.i(EPMS_FUNCTION_ID, URH_REGISTER_CALLBACK);

            mExecutor.execute(mTaskCreator.create(path));
        } else {
            MLog.i(EPMS_FUNCTION_ID, URH_CHECK_UPDATE_REQUEST_STATUS, status.toString());
        }

        return status;
    }
}
