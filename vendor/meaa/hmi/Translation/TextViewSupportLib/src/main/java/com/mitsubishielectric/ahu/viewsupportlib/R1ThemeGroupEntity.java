/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.viewsupportlib;

import androidx.annotation.NonNull;
import android.view.View;
import android.view.ViewGroup;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
interface R1ThemeGroupEntity extends R1ThemeEntity {

    default void updateResources() {
        R1ThemeEntity.super.updateResources();
        ViewGroup viewGroup = viewGroup();
        for (int i = 0; i < viewGroup.getChildCount(); i++) {
            View view = viewGroup.getChildAt(i);
            if (view instanceof R1ThemeEntity) {
                R1ThemeEntity r1ThemeEntity = (R1ThemeEntity) view;
                r1ThemeEntity.updateResources();
            }
        }
    }

    @Override
    default View view() {
        return viewGroup();
    }

    @NonNull
    ViewGroup viewGroup();

}
