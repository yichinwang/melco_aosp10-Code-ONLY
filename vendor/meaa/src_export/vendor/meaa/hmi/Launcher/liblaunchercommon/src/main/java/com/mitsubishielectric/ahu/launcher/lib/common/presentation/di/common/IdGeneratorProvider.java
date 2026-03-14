/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.common;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.common.IdGenerator;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public class IdGeneratorProvider extends ProviderWeakReference<IdGenerator> {

    @Override
    protected IdGenerator create() {
        return new IdGenerator();
    }
}
