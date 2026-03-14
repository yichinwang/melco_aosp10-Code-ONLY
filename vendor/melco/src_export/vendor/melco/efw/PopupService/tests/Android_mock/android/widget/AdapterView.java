/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.view.ViewGroup;

public abstract class AdapterView<T extends Adapter> extends ViewGroup {

    public abstract void setAdapter(T adapter);

    public abstract T getAdapter();

    public int getFirstVisiblePosition() {
        return 0;
    }

    public int getCount() {
        return 0;
    }
}