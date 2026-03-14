/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.providers;


/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode;
import com.mitsubishielectric.ahu.translationapi.model.entity.StringReport;
import com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

import static com.mitsubishielectric.ahu.translationapi.providers.TranslationManagement.MatchingType.ID_BASED;
import static com.mitsubishielectric.ahu.translationapi.providers.TranslationManagement.MatchingType.VALUE_BASED;

/**
 * Describes the operations provided by DAO layer
 */
public interface TranslationManagement {

    /**
     * Saves data collected from TextView based component to a DB
     * @param textViewInfo entity that contains information about TextView component
     * @param stringIdentifier id of the String resource which is linked to the TextView
     * @param isoCodeName the name of {@link ISOCode} that represents current locale
     */
    void addTextViewInfo(TextViewInfo textViewInfo, String stringIdentifier, String isoCodeName);

    /**
     * Saves data listed in a single row of a source file provided by Translation House (TH)
     * @param row an array of the strings that represent unique String and its related data
     */
    void addCSVRow(String[] row);

    /**
     * Provides {@link ISOCode} with a given name
     * @param name the name of an entity in a DB
     * @return instance of {@link ISOCode} associated with a given name
     * or NULL if there is no record with a given name
     */
    @Nullable
    ISOCode getIsoCodeByName(@NonNull String name);

    /**
     * Provides a list of all strings and its related data in a format acceptable by TH
     * @return {@link List} of a {@link StringReport} which represents a single row of a report
     */
    List<StringReport> getReport(@MatchingType int matchingType);

    /**
     * Clears previously collected info.
     */
    void clearData();

    @IntDef({ID_BASED, VALUE_BASED})
    @Retention(RetentionPolicy.SOURCE)
    @interface MatchingType {
        int ID_BASED = 1;
        int VALUE_BASED = 2;
    }
}
