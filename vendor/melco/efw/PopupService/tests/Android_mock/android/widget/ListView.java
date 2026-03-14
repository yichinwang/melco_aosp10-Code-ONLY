/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.content.Intent;
import android.content.Context;
import android.content.ContextWrapper;

import java.util.ArrayList;

public class ListView extends AbsListView {

    @Override
    public void onGlobalLayout() {

    }

    @Override
    public void onTouchModeChanged(boolean isInTouchMode) {

    }

    @Override
    public void onFilterComplete(int count) {

    }

    @Override
    public void setRemoteViewsAdapter(Intent intent, boolean isAsync) {

    }

    @Override
    public boolean onRemoteAdapterConnected() {
        return false;
    }

    @Override
    public void onRemoteAdapterDisconnected() {

    }

    @Override
    public void deferNotifyDataSetChanged() {

    }

    @Override
    public void setAdapter(ListAdapter adapter) {

    }

    @Override
    public ListAdapter getAdapter() {
        return new ArrayAdapter(new ContextWrapper(), 0, new ArrayList());
    }
}