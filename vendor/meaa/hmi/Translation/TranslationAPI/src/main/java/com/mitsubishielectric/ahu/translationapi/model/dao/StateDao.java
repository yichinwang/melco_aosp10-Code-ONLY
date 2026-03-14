/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import com.mitsubishielectric.ahu.translationapi.model.entity.State;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public interface StateDao extends PersistentDao<State> {

    /**
     * Provides a {@link State} with the given name
     * @param name the name of a particular state
     * @return an instance of {@link State}
     */
    State getStateByName(String name);

    /**
     * Provides a {@link State} with the given id
     * @param id the name of a particular state
     * @return an instance of {@link State}
     */
    State getStateById(int id);
}
