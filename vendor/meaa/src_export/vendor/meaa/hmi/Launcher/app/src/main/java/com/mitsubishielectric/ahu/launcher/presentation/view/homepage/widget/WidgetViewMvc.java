/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.widget;

import androidx.annotation.NonNull;
import android.content.Context;
import androidx.fragment.app.Fragment;
import android.view.View;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.mvc.ObservableViewMvc;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 19.05.20
 */
public interface WidgetViewMvc extends ObservableViewMvc<WidgetViewMvc.Listener> {

    int WIDGET_POSITION_UNDEFINED = -1;

    interface Listener {
        void onEditButtonClick(@NonNull final Widget widget);

        void onDragEnter(@NonNull final View dragView,
                         @NonNull final View dropView);

        void onDrag(final View dragView);
    }

    Fragment getFragment();

    int getWidgetContentViewId();

    @NonNull
    WidgetSize getWidgetSize();

    void setWidgetSize(@NonNull WidgetSize widgetSize);

    void setWidget(@NonNull final Widget widget);

    void setFragment(@NonNull final Context context,
                     @NonNull final Fragment fragment);

    void populateView(@NonNull final View view);

    void setUserVisibleHint(final boolean isVisibleToUser);

    void updateCarInMotionUi(final boolean isCarInMotion);

    void updateTMBStatusUi(int tbmStatus);

    void setActiveState(boolean activeState);
}
