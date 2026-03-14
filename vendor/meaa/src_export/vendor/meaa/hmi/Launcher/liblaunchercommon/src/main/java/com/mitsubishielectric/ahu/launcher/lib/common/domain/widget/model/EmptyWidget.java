/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.widgettype.DefinedWidgetType;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 08.04.20
 */
public class EmptyWidget extends AppWidget {

    EmptyWidget(String id, int widgetIndex, WidgetSize widgetSize) {
        super(id, widgetIndex, widgetSize, DefinedWidgetType.ADD_WIDGET.toString());
    }
}
