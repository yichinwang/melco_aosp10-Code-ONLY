/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.page;

import com.mitsubishielectric.ahu.launcher.lib.common.data.page.PageUtil;
import com.mitsubishielectric.ahu.launcher.lib.common.presentation.di.base.ProviderWeakReference;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 26.06.20
 */
public class PageUtilProvider extends ProviderWeakReference<PageUtil> {
    @Override
    protected PageUtil create() {
        return new PageUtil();
    }
}
