/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.reorderpages;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */

interface ItemTouchHelperAdapter {

    void onItemMove(int fromPosition, int toPosition);

    void onItemMoved(int fromPosition, int toPosition);
}