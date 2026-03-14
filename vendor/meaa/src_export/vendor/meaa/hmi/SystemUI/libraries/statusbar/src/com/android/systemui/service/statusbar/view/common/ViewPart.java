/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.view.common;

import android.view.View;

/**
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */

public interface ViewPart {
    void initialize(View view);
    void destroy();

    default LifecycleListener getLifecycleListener() {
        return new LifecycleListener() {

        };
    }
}