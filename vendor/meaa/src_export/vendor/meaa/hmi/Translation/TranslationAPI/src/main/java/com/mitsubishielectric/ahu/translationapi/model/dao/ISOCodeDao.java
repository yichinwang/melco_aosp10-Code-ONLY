/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName;
import com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public interface ISOCodeDao extends PersistentDao<ISOCode> {

    /**
     * Provides the {@link ISOCode} by its name
     * @param name combination of a language and a region. Must be one of the {@link ISOCodeName}
     * @return an instance of {@link ISOCode}
     */
    ISOCode getISOCodeByName(@ISOCodeName String name);
}
