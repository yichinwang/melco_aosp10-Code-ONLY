package com.siriusxm.emmademo.util;

import android.database.DataSetObserver;
import android.widget.ListAdapter;

/**
 * Implements most of the boilerplate methods of ListAdapter when you've got an immutable
 * list of items.  Makes the decision that getViewTypeCount() is 1.  There are possibly
 * flaws with this type, so regard it as an attempt to remove boilerplate out of
 * MainActivity -- it's not necessarily a useful or good abstraction, per se.
 */
public abstract class EmmaImmutableListAdapter implements ListAdapter {
    @Override
    public final Object getItem(int position) { return null; }
    @Override
    public final long getItemId(int position) { return position; }
    @Override
    public final int getItemViewType(int position) { return 0; }

    @Override
    public final int getViewTypeCount() { return 1; }
    @Override
    public final boolean hasStableIds() { return true; }
    @Override
    public final boolean isEmpty() { return getCount() == 0; }
    // The data isn't changing, so there's no need to keep track of observers.
    @Override
    public final void registerDataSetObserver(DataSetObserver observer) {}
    @Override
    public final void unregisterDataSetObserver(DataSetObserver observer) {}
    @Override
    public final boolean areAllItemsEnabled() { return true; }
    @Override
    public final boolean isEnabled(int position) { return true; }
}
