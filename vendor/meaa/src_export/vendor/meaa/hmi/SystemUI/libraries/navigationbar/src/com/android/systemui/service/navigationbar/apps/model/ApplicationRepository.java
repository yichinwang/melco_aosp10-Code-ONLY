/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.navigationbar.apps.model;

import java.util.List;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public interface ApplicationRepository {

    List<NavBarItem> getApplications(final int lineConfiguration, String vehicleModel);

    void saveApplications(List<NavBarItem> navBarItems, final int lineConfiguration);

    List<NavBarItem> getDefaultApplications(final int lineConfiguration, String vehicleModel);
}