/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.OperationsQueue;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */
public class OperationsQueueProvider extends ProviderWeakReference<OperationsQueue> {

    public OperationsQueueProvider() {
    }

    @Override
    protected OperationsQueue create() {
        return new OperationsQueue();
    }
}
