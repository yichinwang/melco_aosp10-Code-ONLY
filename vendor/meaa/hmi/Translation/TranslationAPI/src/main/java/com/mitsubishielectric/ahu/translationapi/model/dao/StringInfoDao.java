/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public interface StringInfoDao extends PersistentDao<StringInfo> {

    /**
     * Provides access to a {@link StringInfo} object by its name
     * @param stringIdentifier the name of required {@link StringInfo}
     * @return an instance of {@link StringInfo} or null
     * if there are no saved objects with such identifier
     */
    @Nullable StringInfo getStringInfoByName(@NonNull String stringIdentifier);

    /**
     * Clears data related to strings and their translations
     */
    void clearData();

}
