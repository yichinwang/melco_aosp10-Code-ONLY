/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service;

import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.EPMS_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_FW_VERSION_GETTER_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_GET_END_POINT_STATUS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_GET_END_POINT_STATUS_HOLDER_NULL;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_GET_FW_VERSION;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_GET_FW_VERSION_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_RETURN_END_POINT_STATUS;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_RETURN_UPDATE_REQUEST_RESULT;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_START_UPDATE;
import static com.mitsubishielectric.ahu.appservice.epm.service.log.EndPointServiceLog.LogID.EPM_START_UPDATE_HANDLER_NULL;

import android.content.Context;
import android.os.Binder;
import com.mitsubishielectric.ahu.appservice.epm.daemon.V1_0.FwVersion;
import com.mitsubishielectric.ahu.appservice.epm.service.diag.ISavedFwVersionGetter;
import com.mitsubishielectric.ahu.appservice.epm.service.endpointstatus.IEndPointStatusHolder;
import com.mitsubishielectric.ahu.appservice.epm.service.fota.IUpdateRequestHandler;
import com.mitsubishielectric.ahu.appservice.lib.epm.EEndPointStatus;
import com.mitsubishielectric.ahu.appservice.lib.epm.EFwVersionRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.EUpdateRequestResult;
import com.mitsubishielectric.ahu.appservice.lib.epm.FwVersionResponse;
import com.mitsubishielectric.ahu.appservice.lib.epm.IEndPointManagerService;
import com.mitsubishielectric.ahu.appservice.lib.epm.IUpdateResultCallback;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class EndPointManagerServiceImpl extends IEndPointManagerService.Stub {
    private Context mContext;
    private IEndPointStatusHolder mEndPointStatusHolder;
    private IUpdateRequestHandler mUpdateRequestHandler;
    private ISavedFwVersionGetter mSavedFwVersionGetter;

    public EndPointManagerServiceImpl(Context context) {
        mContext = context;
    }

    public void setEndPointStatusHolder(IEndPointStatusHolder endPointStatusHolder) {
        mEndPointStatusHolder = endPointStatusHolder;
    }

    public void setUpdateRequestHandler(IUpdateRequestHandler updateRequestHandler) {
        mUpdateRequestHandler = updateRequestHandler;
    }

    public void setSavedFwVersionGetter(ISavedFwVersionGetter savedFwVersionGetter) {
        mSavedFwVersionGetter = savedFwVersionGetter;
    }

    @Override
    public EUpdateRequestResult startUpdate(String folderPath, IUpdateResultCallback callback) {
        MLog.i(EPMS_FUNCTION_ID, EPM_START_UPDATE, getCallerInfo());

        if (mUpdateRequestHandler != null) {
            EUpdateRequestResult result = mUpdateRequestHandler.update(folderPath, callback);
            MLog.i(EPMS_FUNCTION_ID, EPM_RETURN_UPDATE_REQUEST_RESULT, result.toString());
            return result;
        } else {
            MLog.w(EPMS_FUNCTION_ID, EPM_START_UPDATE_HANDLER_NULL);
            return null;
        }
    }

    @Override
    public EEndPointStatus getEndPointStatus() {
        MLog.i(EPMS_FUNCTION_ID, EPM_GET_END_POINT_STATUS, getCallerInfo());

        if (mEndPointStatusHolder != null) {
            EEndPointStatus status = mEndPointStatusHolder.getEndPointStatus();
            MLog.i(EPMS_FUNCTION_ID, EPM_RETURN_END_POINT_STATUS, status.toString());
            return status;
        } else {
            MLog.w(EPMS_FUNCTION_ID, EPM_GET_END_POINT_STATUS_HOLDER_NULL);
            return null;
        }
    }

    @Override
    public EFwVersionRequestResult getFirmwareVersion(FwVersionResponse fwVersionResponse) {
        MLog.i(EPMS_FUNCTION_ID, EPM_GET_FW_VERSION, getCallerInfo());

        EFwVersionRequestResult requestResult = EFwVersionRequestResult.FAILURE;

        if (mSavedFwVersionGetter != null) {
            FwVersion savedFwVersion = mSavedFwVersionGetter.getFwVersion();

            if (savedFwVersion != null) {
                fwVersionResponse.setMainVersion(savedFwVersion.main);
                fwVersionResponse.setConfigurationVersion(savedFwVersion.configuration);
                requestResult = EFwVersionRequestResult.SUCCESS;
            }
        } else {
            MLog.w(EPMS_FUNCTION_ID, EPM_FW_VERSION_GETTER_NULL);
        }

        MLog.i(EPMS_FUNCTION_ID, EPM_GET_FW_VERSION_RESULT, requestResult.toString());

        return requestResult;
    }

    private String getCallerInfo() {
        return mContext.getPackageManager().getNameForUid(Binder.getCallingUid())
                + "; caller PID: "
                + Binder.getCallingPid();
    }
}
