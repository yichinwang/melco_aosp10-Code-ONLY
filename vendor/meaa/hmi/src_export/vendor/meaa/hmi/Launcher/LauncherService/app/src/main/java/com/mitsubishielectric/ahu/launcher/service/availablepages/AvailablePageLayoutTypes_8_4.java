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
class AvailablePageLayoutTypes_8_4 implements AvailablePageLayoutTypes {

    AvailablePageLayoutTypes_8_4() {
    }

    @Override
    public PageLayoutType getLargestLayoutType() {
        return PageLayoutType.LAYOUT_50x50;
    }

    @Override
    public EnumSet<PageLayoutType> getAvailableTypes() {
        return EnumSet.of(PageLayoutType.LAYOUT_50x50);
    }
}
