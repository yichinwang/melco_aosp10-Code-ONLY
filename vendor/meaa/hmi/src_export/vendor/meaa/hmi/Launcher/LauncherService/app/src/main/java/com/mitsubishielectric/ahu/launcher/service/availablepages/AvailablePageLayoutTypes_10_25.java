/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.service.availablepages;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.PageLayoutType;

import java.util.EnumSet;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 30.03.20
 */
class AvailablePageLayoutTypes_10_25 implements AvailablePageLayoutTypes {

    AvailablePageLayoutTypes_10_25() {
    }

    @Override
    public PageLayoutType getLargestLayoutType() {
        return PageLayoutType.LAYOUT_33x33x33;
    }

    @Override
    public EnumSet<PageLayoutType> getAvailableTypes() {
        return EnumSet.of(
                PageLayoutType.LAYOUT_50x50,
                PageLayoutType.LAYOUT_33x33x33);
    }
}
