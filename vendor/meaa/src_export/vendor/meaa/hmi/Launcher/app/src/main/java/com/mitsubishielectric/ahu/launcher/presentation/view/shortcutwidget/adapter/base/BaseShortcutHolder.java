/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.base;

import androidx.recyclerview.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;

import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H100_W33;
import static com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize.H50_W50;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public abstract class BaseShortcutHolder<T> extends RecyclerView.ViewHolder {

    public BaseShortcutHolder(View itemView, WidgetSize widgetSize) {
        super(itemView);
        setLayoutParams(itemView, widgetSize);
    }

    private void setLayoutParams(View view, WidgetSize widgetSize) {
        int dimenW = widgetSize == H100_W33 || widgetSize == H50_W50 ?
                R.dimen.widget_shortcut_custom_item_width :
                R.dimen.widget_shortcut_item_width;
        int dimenH = widgetSize == H100_W33 || widgetSize == H50_W50 ?
                R.dimen.widget_shortcut_custom_item_height :
                R.dimen.widget_shortcut_item_height;
        int width = view.getContext().getResources().getDimensionPixelSize(dimenW);
        int height = view.getContext().getResources().getDimensionPixelSize(dimenH);
        view.setLayoutParams(new ViewGroup.LayoutParams(width, height));
    }

    public void bind(T params) {
    }
}
