/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.vehiclepageparam;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.brandpage.pageparam.PageParams;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class NoBrandPageParams implements VehicleBrandPageParams {

    @Override
    public PageParams[] createPageParams() {
        return new PageParams[]{};
    }
}
