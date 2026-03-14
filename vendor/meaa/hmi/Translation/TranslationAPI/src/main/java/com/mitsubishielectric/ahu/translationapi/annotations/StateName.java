package com.mitsubishielectric.ahu.translationapi.annotations;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import static com.mitsubishielectric.ahu.translationapi.annotations.StateName.APPROVED;
import static com.mitsubishielectric.ahu.translationapi.annotations.StateName.COMPLETED;
import static com.mitsubishielectric.ahu.translationapi.annotations.StateName.DEFINED;
import static com.mitsubishielectric.ahu.translationapi.annotations.StateName.TRANSLATED;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
@StringDef({DEFINED, APPROVED, TRANSLATED, COMPLETED})
@Retention(RetentionPolicy.SOURCE)
public @interface StateName {
    String DEFINED = "Defined";
    String APPROVED = "Approved";
    String TRANSLATED = "Translated";
    String COMPLETED = "Completed";
}
