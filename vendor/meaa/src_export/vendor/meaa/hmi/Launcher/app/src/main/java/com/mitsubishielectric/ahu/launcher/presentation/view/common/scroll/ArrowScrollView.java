/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.scroll;

import androidx.recyclerview.widget.RecyclerView;
import android.widget.ImageView;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 16/03/20.
 */
public interface ArrowScrollView {

    void init(RecyclerView recyclerView);

    void useInternalScrollBar(boolean isInternalScrollBar);

    ImageView getArrowDown();

    ImageView getArrowUp();

    VerticalScrollBar getScrollBar();

    void setItemRVItemParams(int numberOfVisibleItems, int itemHeight, int itemMargin);

    void clear();

    void updateScrollVisibility(boolean isListScrolled);
}
