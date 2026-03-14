/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.undefinedholder;

import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.presentation.navigation.Navigator;
import com.mitsubishielectric.ahu.launcher.presentation.view.common.customview.R1ConstraintLayout;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.base.BaseShortcutHolder;

/*
 * Created by Viacheslav Simenenko (viacheslav.simenenko@globallogic.com)
 */
public class UndefinedShortcutHolder extends BaseShortcutHolder<UndefineShortcutParams> {
    private static final String TAG = UndefinedShortcutHolder.class.getSimpleName();
    private final ItemClickListener mItemClickListener;

    public UndefinedShortcutHolder(View itemView, WidgetSize widgetSize,
                                   ItemClickListener itemClickListener) {
        super(itemView, widgetSize);
        mItemClickListener = itemClickListener;
    }

    @Override
    public void bind(UndefineShortcutParams params) {
        R1ConstraintLayout view = (R1ConstraintLayout) itemView;
        view.setOnDisabledStateClickListener(v -> {
            GLog.d(TAG, "Undefined shortcut disabled click; position = "
                    + getAdapterPosition());
            Navigator.getInstance().showDdcPopup(itemView.getContext());
        });

        view.setOnClickListener(v -> {
            GLog.d(TAG, "Undefined shortcut click; position = " + getAdapterPosition());
            mItemClickListener.onClick(getAdapterPosition());
        });

        itemView.setEnabled(!params.isCarInMotion());
        ViewGroup layout = (ViewGroup) itemView;
        for (int i = 0; i < layout.getChildCount(); i++) {
            View child = layout.getChildAt(i);
            child.setEnabled(!params.isCarInMotion());
        }
    }

    public interface ItemClickListener {
        void onClick(int position);
    }
}
