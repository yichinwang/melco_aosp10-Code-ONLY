/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

public abstract class Filter {

    public static interface FilterListener {
        public void onFilterComplete(int count);
    }
}