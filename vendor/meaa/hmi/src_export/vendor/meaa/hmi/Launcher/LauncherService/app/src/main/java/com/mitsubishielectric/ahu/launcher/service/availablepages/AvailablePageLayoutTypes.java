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
public interface AvailablePageLayoutTypes {

    /**
     * The method provides all available LayoutType options for the current screen size
     */
    EnumSet<PageLayoutType> getAvailableTypes();

    /**
     * The method provides the LayoutType for the current screen size
     * with maximum supported widgets count.
     * This is required for the use case when
     * restoring page from a larger screen size to a smaller screen
     */
    PageLayoutType getLargestLayoutType();
}
