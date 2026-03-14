package com.android.systemui.service.navigationbar.apps.listener;

import android.view.View;

import com.android.systemui.service.navigationbar.apps.model.NavBarItem;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public interface AppClickListener {
    void onClickByApp(View view, NavBarItem navBarItem, int adapterPosition, boolean isHomeReSelected);

    void onLongClickByApp(View view, int adapterPosition);
}
