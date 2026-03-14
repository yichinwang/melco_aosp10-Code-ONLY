/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.view.View;
import android.view.ViewGroup;

public interface Adapter {

    public int getCount();
    public View getView(int position, View convertView, ViewGroup parent);
}