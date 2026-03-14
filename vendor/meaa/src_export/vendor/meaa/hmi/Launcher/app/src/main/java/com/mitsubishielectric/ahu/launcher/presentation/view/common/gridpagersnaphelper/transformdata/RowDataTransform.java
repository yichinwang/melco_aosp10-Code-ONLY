/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.common.gridpagersnaphelper.transformdata;


import java.util.ArrayList;
import java.util.List;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com> on 06/05/20.
 */

public abstract class RowDataTransform<T> {

    public static final String TAG = RowDataTransform.class.getSimpleName();

    private int mRow;
    private int mColumn;

    RowDataTransform(int row, int column) {
        if (row <= 0 || column <= 0) {
            throw new IllegalArgumentException("row or column must be not null");
        }

        mRow = row;
        mColumn = column;
    }

    public List<T> transform(List<T> dataList) {
        List<T> destList = new ArrayList<>();

        int pageSize = mRow * mColumn;
        int size = dataList.size();

        int afterTransformSize;
        if (size < pageSize) {
            afterTransformSize = pageSize;
        } else if (size % pageSize == 0) {
            afterTransformSize = size;
        } else {
            afterTransformSize = (size / pageSize + 1) * pageSize;
        }

        for (int i = 0; i < afterTransformSize; i++) {
            int index = transformIndex(i, mRow, mColumn);
            if (index >= 0 && index < size) {
                destList.add(dataList.get(index));
            } else {
                destList.add(null);
            }
        }

        return destList;
    }

    protected abstract int transformIndex(int index, int row, int column);
}