/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IFotaUpdateRequestListener;

public final class FotaTask implements Runnable {
    private final IFotaUpdateRequestListener mFotaUpdateRequestListener;
    private final String mPath;

    public FotaTask(IFotaUpdateRequestListener fotaUpdateRequestListener, String path) {
        mFotaUpdateRequestListener = fotaUpdateRequestListener;
        mPath = path;
    }

    @Override
    public void run() {
        mFotaUpdateRequestListener.onFotaUpdate(mPath);
    }
}
