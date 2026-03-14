/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.providers;

import android.net.Uri;

public final class Constants {

    public static final int STRING_NAME_KEY = 0;
    public static final int PRODUCT_VARIANT_KEY = 1;
    public static final int LOCALIZATION_ID_KEY = 2;
    public static final int REFERENCE_TEXT_KEY = 3;
    public static final int APP_KEY = 4;
    public static final int CONTEXT_COMMENTS_KEY = 5;
    public static final int STATE_KEY = 6;
    public static final int STATE_DETAIL_KEY = 7;
    public static final int WIDTH_KEY = 8;
    public static final int HEIGHT_KEY = 9;
    public static final int FONT_SIZE_KEY = 10;
    public static final int LINE_COUNT_KEY = 11;
    public static final int FONT_NAME_KEY = 12;
    public static final int FONT_FILE_NAME_KEY = 13;
    public static final int TEXT_FIELD_ID_KEY = 14;
    public static final int TRUNCATION_OVERFLOWW_KEY = 15;
    public static final int TRANSLATOR_COMMENTS_KEY = 16;
    public static final int EN_US_KEY = 17;
    public static final int FR_CA_KEY = 18;
    public static final int ES_MX_KEY = 19;
    public static final int EN_GB_KEY = 20;
    public static final int FR_FR_KEY = 21;
    public static final int ES_ES_KEY = 22;
    public static final int DE_DE_KEY = 23;
    public static final int IT_IT_KEY = 24;
    public static final int NL_NL_KEY = 25;
    public static final int PT_PT_KEY = 26;
    public static final int PT_BR_KEY = 27;
    public static final int PL_PL_KEY = 28;
    public static final int TR_TR_KEY = 29;
    public static final int RU_RU_KEY = 30;
    public static final int ZH_CN_KEY = 31;
    public static final int KO_KR_KEY = 32;
    public static final int JA_JP_KEY = 33;
    public static final int AR_SA_KEY = 34;
    public static final int HI_IN_KEY = 35;
    public static final int CS_CZ_KEY = 36;
    public static final int SK_SK_KEY = 37;
    public static final int HU_HU_KEY = 38;

    public static final String AUTHORITY = "com.mitsubishielectric.ahu.provider.ContentProvider";
    public static final String TEXT_VIEW_INFO_PATH = "text_view_info";
    public static final String STATE_PATH = "state";
    public static final String PRODUCT_VARIANT_PATH = "product_variant";
    public static final String ISO_CODE_PATH = "iso_code";
    public static final String STRING_INFO_PATH = "string_info_code";
    public static final String TRANSLATION_PATH = "translation";
    public static final String TRANSLATION_FOR_LOCALE_PATH = "translation_for_locale";
    public static final String SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_PATH = "smallest_use_case_string_id";
    public static final String SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE_PATH = "smallest_use_case_string_value";
    public static final String TEXT_VIEW_INFO_RAW_INSERT_PATH = "text_view_info_raw_insert";

    public static final Uri TEXT_VIEW_INFO_URI = Uri.parse("content://" + AUTHORITY + "/" + TEXT_VIEW_INFO_PATH);
    public static final Uri STATE_URI = Uri.parse("content://" + AUTHORITY + "/" + STATE_PATH);
    public static final Uri PRODUCT_VARIANT_URI = Uri.parse("content://" + AUTHORITY + "/" + PRODUCT_VARIANT_PATH);
    public static final Uri ISO_CODE_URI = Uri.parse("content://" + AUTHORITY + "/" + ISO_CODE_PATH);
    public static final Uri STRING_INFO_URI = Uri.parse("content://" + AUTHORITY + "/" + STRING_INFO_PATH);
    public static final Uri TRANSLATION_URI = Uri.parse("content://" + AUTHORITY + "/" + TRANSLATION_PATH);
    public static final Uri TRANSLATION_FOR_LOCALE_URI = Uri.parse("content://" + AUTHORITY + "/" + TRANSLATION_FOR_LOCALE_PATH);
    public static final Uri SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_URI = Uri.parse("content://" + AUTHORITY + "/" + SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_ID_PATH);
    public static final Uri SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE_URI = Uri.parse("content://" + AUTHORITY + "/" + SMALLEST_TEXT_FIELD_USE_CASE_BY_STRING_VALUE_PATH);
    public static final Uri TEXT_VIEW_INFO_RAW_INSERT_URI = Uri.parse("content://" + AUTHORITY + "/" + TEXT_VIEW_INFO_RAW_INSERT_PATH);

    public static final String QUERY_LIMIT = "LIMIT";

}
