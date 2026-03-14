/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.shortcutwidget.adapter;

import androidx.recyclerview.widget.DiffUtil;

import com.mitsubishielectric.ahu.launcher.lib.common.domain.shortcut.model.Shortcut;

import java.util.List;

/**
 * Created by Dmytro Morozov (dmytro.s.morozov@globallogic.com)
 */
public class ShortcutsDiffUtilCallback extends DiffUtil.Callback {

    private final List<Shortcut> mOldList;
    private final List<Shortcut> mNewList;

    public ShortcutsDiffUtilCallback(List<Shortcut> oldList, List<Shortcut> newList) {
        mOldList = oldList;
        mNewList = newList;
    }

    @Override
    public int getOldListSize() {
        return mOldList.size();
    }

    @Override
    public int getNewListSize() {
        return mNewList.size();
    }

    @Override
    public boolean areItemsTheSame(int oldItemPosition, int newItemPosition) {
        Shortcut oldShortcut = mOldList.get(oldItemPosition);
        Shortcut newShortcut = mNewList.get(newItemPosition);
        return oldShortcut.getPosition() == newShortcut.getPosition();
    }

    @Override
    public boolean areContentsTheSame(int oldItemPosition, int newItemPosition) {
        Shortcut oldShortcut = mOldList.get(oldItemPosition);
        Shortcut newShortcut = mNewList.get(newItemPosition);
        return oldShortcut.equals(newShortcut);
    }
}
