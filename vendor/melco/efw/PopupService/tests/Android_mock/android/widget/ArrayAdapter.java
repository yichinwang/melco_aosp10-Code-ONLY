/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package android.widget;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import java.util.List;

public class ArrayAdapter<T> extends BaseAdapter implements Filterable, ThemedSpinnerAdapter {

    public static int TEST_getCount_ret = 0;

    public ArrayAdapter(Context mContext, int resourceId, List<T> list) {

    }

    public View getView(int position, View convertView, ViewGroup parent) {
        return new View();
    }

    @Override
    public int getCount() {
        return TEST_getCount_ret;
    }
}