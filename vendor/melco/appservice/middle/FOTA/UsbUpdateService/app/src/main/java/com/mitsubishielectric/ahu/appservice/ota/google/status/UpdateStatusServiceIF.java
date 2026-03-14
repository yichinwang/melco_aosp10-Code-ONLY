/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.google.status;

public class UpdateStatusServiceIF extends IUpdateStatusService.Stub {

    private UpdateStatusServiceImpl mUpdateStatusServiceImpl;

    public UpdateStatusServiceIF(UpdateStatusServiceImpl service) {
        mUpdateStatusServiceImpl = service;
    }

    @Override
    public void subscribeListener(IUpdateStatusListener listener) {
        mUpdateStatusServiceImpl.subscribeListener(listener);
    }

    @Override
    public void requestResult() {
        mUpdateStatusServiceImpl.requestResult();
    }
}
