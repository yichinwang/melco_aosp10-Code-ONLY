/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import androidx.annotation.NonNull;
import androidx.annotation.StringDef;

import com.mitsubishielectric.ahu.translationapi.model.entity.Persistent;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public interface PersistentDao<T extends Persistent> {
    int add(T persistent);
    int update(T persistent);
    int delete(T persistent);
    int getCount();
    T read(int id);
    @NonNull List<T> getAllRecords();
    @NonNull List<T> getAllRecordsSortedById(@Ordering String orderById);

    @StringDef({Ordering.ASCENDING, Ordering.DESCENDING})
    @Retention(RetentionPolicy.SOURCE)
    @interface Ordering {
        String DESCENDING = "DESC";
        String ASCENDING = "ASC";
    }
}
