/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.page.interactor;


import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 01.05.20
 */
public abstract class BasePageInteractor {
    protected final GetAppPagesInteractor mGetAppPagesInteractor;
    protected final SavePagesInteractor mSavePagesInteractor;
    protected final OperationsQueue mOperationsQueue;
    protected final PageUtil mPageUtil;

    public BasePageInteractor(GetAppPagesInteractor getAppPagesInteractor,
                              SavePagesInteractor savePagesInteractor,
                              OperationsQueue operationsQueue,
                              PageUtil pageUtil) {
        mGetAppPagesInteractor = getAppPagesInteractor;
        mSavePagesInteractor = savePagesInteractor;
        mOperationsQueue = operationsQueue;
        mPageUtil = pageUtil;
    }
}
