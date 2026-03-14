/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.homepage.page;

import androidx.annotation.NonNull;
import android.graphics.Bitmap;
import android.view.View;

import androidx.fragment.app.FragmentManager;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.page.model.Page;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.Widget;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.mvc.ObservableViewMvc;

import java.util.concurrent.CompletableFuture;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com) on 18.05.20
 */
public interface HomePageViewMvc extends ObservableViewMvc<HomePageViewMvc.Listener> {

    interface Listener {
        void onEditWidget(@NonNull final Widget widget);

        void onDragWidget(final int dragPosition,
                          final int dropPosition);

        void onDrag(final View dragView);
    }


    void bindPage(@NonNull final Page page);

    void setChildFragmentManager(@NonNull final FragmentManager childFragmentManager);

    void insertWidgetContent(@NonNull final Widget widget);

    void swapWidgets(final int indexLeft,
                     final int indexRight);

    void setUserVisibleHint(final boolean isVisibleToUser);

    Bitmap getHomePageContentSnapshot();

    void updateCarInMotionUi(final boolean isCarInMotion);

    void updateTMBStatusUi(int tbmStatus);

    CompletableFuture<Void> hideWidget(final int index);

    CompletableFuture<Void> showWidget(final int index);

    void swapWidgetAfterDrag(int indexLeft, int indexRight);

    void setActiveState(final int index, final boolean activeState);

    void updateWidget(@NonNull final Widget widget);
}
