/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

interface ItemTouchHelperViewHolder {

    /**
     * Called when the {@link androidx.recyclerview.widget.ItemTouchHelper} has completed the
     * move or swipe, and the active item state should be cleared.
     */
    void onItemClear();

    /**
     * Called when the {@link androidx.recyclerview.widget.ItemTouchHelper} for the item is
     * obtained dragged state.
     */
    void onItemDragged();
}
