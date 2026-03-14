/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 27.05.20
 */
public final class WidgetViewMvcFactory {

    public static WidgetViewMvc build(Widget widget) {
        return new WidgetViewMvcImpl(widget);
    }
}
