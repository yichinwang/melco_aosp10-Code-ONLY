/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;

import com.mitsubishielectric.ahu.translationapi.model.entity.Translation;

import java.util.Map;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public interface TranslationDao extends PersistentDao<Translation> {

    /**
     * Adds a translations of string with given id
     * @param variantId id of the product variant
     * @param stringId id of the string to which the translations belong
     * @param values the {@link Map} that contains the ISO code ID and string value for this locale
     * @return the number of newly created rows
     */
    int addTranslationForString(int variantId, int stringId, Map<Integer, String> values);

    /**
     * Provides all the possible translations for the string with a given id
     * @param stringId id of a particular string in the DB
     * @return {@link Map} of ISO code names and corresponding translations of the string
     */
    Map<String, String> getTranslationsForString(int stringId);
}
