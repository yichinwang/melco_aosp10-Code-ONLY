/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */

public class TwoRowDataTransform<T> extends RowDataTransform<T> {

    private static final int ROW = 2;

    public TwoRowDataTransform(int column) {
        super(ROW, column);
    }

    @Override
    protected int transformIndex(int index, int row, int column) {
        int pageCount = row * column;
        int pre = index / pageCount;
        int divisor = index % pageCount;

        int transformIndex;
        if (divisor % row == 0) {
            transformIndex = divisor / row;
        } else {
            transformIndex = column + divisor / row;
        }

        transformIndex += pre * pageCount;
        return transformIndex;
    }
}
