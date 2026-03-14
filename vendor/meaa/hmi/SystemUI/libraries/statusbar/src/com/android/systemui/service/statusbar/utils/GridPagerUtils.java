/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar.utils;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.List;

/**
 * Created by Tamara Sivtsova <tamara.sivtsova@globallogic.com>
 */

public class GridPagerUtils {
    private static final String TAG = GridPagerUtils.class.getSimpleName();

    private GridPagerUtils() {
    }

    /**
     * transform list and fill empty data
     */
    public static <T> List<T> transformAndFillEmptyData(RowDataTransform<T> orderTransform, List<T> dataList) {
        if (orderTransform == null){
            GLog.w(TAG, "RowDataTransform is null");
            throw new IllegalArgumentException("RowDataTransform must be not null");
        }

        if (dataList == null || dataList.size() == 0){
            GLog.w(TAG, "Data list is null or empty");
            throw new IllegalArgumentException("Data list must be not null or not empty");
        }

        return orderTransform.transform(dataList);
    }
}
