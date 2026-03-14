package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.fota;

import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IFotaUpdateRequestListener;

public final class FotaTaskCreator implements IFotaTaskCreator {
    private final IFotaUpdateRequestListener mFotaUpdateRequestListener;

    public FotaTaskCreator(IFotaUpdateRequestListener fotaUpdateRequestListener) {
        mFotaUpdateRequestListener = fotaUpdateRequestListener;
    }

    @Override
    public Runnable create(String path) {
        return new FotaTask(mFotaUpdateRequestListener, path);
    }
}
