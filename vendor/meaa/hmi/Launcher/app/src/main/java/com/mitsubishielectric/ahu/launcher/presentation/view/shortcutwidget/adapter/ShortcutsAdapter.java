/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;
import com.mitsubishielectric.ahu.launcher.lib.common.domain.widget.model.WidgetSize;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.base.BaseShortcutHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.base.BaseShortcutParams;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.definedholder.DefinedShortcutHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.definedholder.DefinedShortcutParams;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.loadingholder.LoadingShortcutHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.undefinedholder.UndefineShortcutParams;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter.undefinedholder.UndefinedShortcutHolder;
import com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.common.ShortcutCommon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by artur.menchenko@globallogic.com on 10.10.18.
 */
public class ShortcutsAdapter extends RecyclerView.Adapter<BaseShortcutHolder<?>> {
    private static final String TAG = ShortcutsAdapter.class.getSimpleName();
    private final List<Shortcut> mShortcuts;
    private final ShortcutCommon mShortcutCommon;
    private WidgetSize mWidgetSize;
    private boolean mIsCarInMotion;
    private UndefinedShortcutHolder.ItemClickListener mClickListener;
    private boolean mLoadingStateEnabled;

    public ShortcutsAdapter(WidgetSize widgetSize, ShortcutCommon shortcutCommon,
                            List<Shortcut> shortcuts) {
        GLog.d(TAG, "ShortcutsAdapter()");
        mShortcutCommon = shortcutCommon;
        mShortcuts = new ArrayList<Shortcut>(shortcuts);
        mWidgetSize = widgetSize;
    }

    @NonNull
    @Override
    public BaseShortcutHolder<?> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(viewType, parent, false);
        return createViewHolderByViewType(viewType, view);
    }

    private BaseShortcutHolder<?> createViewHolderByViewType(int viewType, View view) {
        BaseShortcutHolder<?> baseShortcutHolder;
        switch (viewType) {
            case R.layout.item_shortcut_defined:
                baseShortcutHolder = new DefinedShortcutHolder(view, mWidgetSize, mShortcutCommon);
                break;
            case R.layout.item_shortcut_loading:
                baseShortcutHolder = new LoadingShortcutHolder(view, mWidgetSize);
                break;
            default:
                baseShortcutHolder = new UndefinedShortcutHolder(view, mWidgetSize, mClickListener);
        }
        return baseShortcutHolder;
    }

    @Override
    public void onBindViewHolder(@NonNull BaseShortcutHolder holder, int position) {
        BaseShortcutParams params = null;

        if (holder.getItemViewType() == R.layout.item_shortcut_undefined) {
            params = new UndefineShortcutParams(mIsCarInMotion);
        }
        if (holder.getItemViewType() == R.layout.item_shortcut_defined) {
            //noinspection OptionalGetWithoutIsPresent
            Shortcut shortcut = mShortcutCommon.findShortcutForPosition(mShortcuts, position).get();
            params = new DefinedShortcutParams(shortcut);
        }

        //noinspection unchecked
        holder.bind(params);
    }

    @Override
    public int getItemCount() {
        return mWidgetSize == WidgetSize.H100_W33 || mWidgetSize == WidgetSize.H50_W50 ?
                mShortcutCommon.getSmallShortcutsCount() :
                mShortcutCommon.getDefaultShortcutsCount();
    }

    @Override
    public int getItemViewType(int position) {
        int type;
        if (mShortcutCommon.findShortcutForPosition(mShortcuts, position).isPresent()) {
            type = mLoadingStateEnabled ? R.layout.item_shortcut_loading :
                    R.layout.item_shortcut_defined;
        } else {
            type = R.layout.item_shortcut_undefined;
        }
        return type;
    }

    public void setIsCarInMotion(boolean isCarInMotion) {
        mIsCarInMotion = isCarInMotion;
    }

    public void setData(List<Shortcut> shortcuts) {
        GLog.d(TAG, "setData(); shortcuts = " + shortcuts);
        mShortcuts.clear();
        mShortcuts.addAll(shortcuts);
    }

    public void updateWidgetSize(WidgetSize widgetSize) {
        GLog.d(TAG, "updateWidgetSize(); widgetSize = " + widgetSize);
        mWidgetSize = widgetSize;
    }

    public void setOnUndefinedShortcutClickListener(UndefinedShortcutHolder.ItemClickListener
                                                            clickListener) {
        GLog.d(TAG, "setOnUndefinedShortcutClickListener()");
        mClickListener = clickListener;
    }

    public List<Shortcut> getShortcuts() {
        GLog.d(TAG, "getShortcuts(); mShortcuts = " + mShortcuts);
        return mShortcuts;
    }

    public void setLoadingStateEnabled(boolean enabled) {
        GLog.d(TAG, String.format(Locale.US,
                "setLoadingStateEnabled(); old state [%b], new state [%b]",
                mLoadingStateEnabled, enabled));
        mLoadingStateEnabled = enabled;
    }

    public void setLoadingStateEnabledAfterRemove(boolean enabled) {
        GLog.d(TAG, String.format(Locale.US,
                "setLoadingStateEnabledAfterRemove(); old state [%b], new state [%b]",
                mLoadingStateEnabled, enabled));
        if (mLoadingStateEnabled != enabled) {
            mLoadingStateEnabled = enabled;
            notifyDataSetChanged();
        }
    }
}
