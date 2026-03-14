/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.model.dao;


import com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
public interface TextViewInfoDao extends PersistentDao<TextViewInfo> {

    /**
     * Provides information about a text field that uses a string with a given id, whose width is the smallest
     * @param StringId ID of the string that the text field uses
     * @return the set of parameters of text view collected in the {@link TextViewInfo} instance
     */
    TextViewInfo getSmallestUseCaseForStringId(int StringId);

    /**
     * Provides information about a text field with the smallest width
     * that uses a string with a given text value
     * @param value text value of the String that the text field uses.
     *              Corresponds to the 'reference_text' from 'general_data.csv'
     * @return the set of parameters of text view collected in the {@link TextViewInfo} instance
     */
    TextViewInfo getSmallestUseCaseForStringValue(String value);

    /**
     * Collects information about text view
     * @param ti parameters of text view
     * @param stringName the name of the string used by text view
     * @param isoCode ISO code (locale)
     */
    void addTextViewInfoForString(TextViewInfo ti, String stringName, String isoCode);

    /**
     * Clears previously collected textView info
     */
    void clearData();
}
