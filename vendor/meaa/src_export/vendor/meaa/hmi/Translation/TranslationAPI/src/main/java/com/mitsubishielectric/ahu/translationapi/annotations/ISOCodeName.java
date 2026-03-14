package com.mitsubishielectric.ahu.translationapi.annotations;

import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.AR_SA;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.CS_CZ;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.DE_DE;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.EN_GB;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.EN_US;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.ES_MX;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.FR_CA;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.FR_FR;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.HI_IN;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.HU_HU;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.IT_IT;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.JA_JP;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.KO_KR;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.NL_NL;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.PL_PL;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.PR_BR;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.PT_PT;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.RU_RU;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.SK_SK;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.TR_TR;
import static com.mitsubishielectric.ahu.translationapi.annotations.ISOCodeName.ZN_CN;

/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com)
 */
@StringDef({EN_US, FR_CA, ES_MX, EN_GB, FR_FR, DE_DE, IT_IT, NL_NL, PT_PT, PR_BR, PL_PL, TR_TR,
        RU_RU, ZN_CN, KO_KR, JA_JP, AR_SA, HI_IN, CS_CZ, SK_SK, HU_HU})
@Retention(RetentionPolicy.SOURCE)
public @interface ISOCodeName {
    String EN_US = "en_US";
    String FR_CA = "fr_CA";
    String ES_MX = "es_MX";
    String EN_GB = "en_GB";
    String FR_FR = "fr_FR";
    String DE_DE = "de_DE";
    String IT_IT = "it_IT";
    String NL_NL = "nl_NL";
    String PT_PT = "pt_PT";
    String PR_BR = "pr_BR";
    String PL_PL = "pl_PL";
    String TR_TR = "tr_TR";
    String RU_RU = "ru_RU";
    String ZN_CN = "zh_CN";
    String KO_KR = "ko_KR";
    String JA_JP = "ja_JP";
    String AR_SA = "ar_SA";
    String HI_IN = "hi_IN";
    String CS_CZ = "cs_CZ";
    String SK_SK = "sk_SK";
    String HU_HU = "hu_HU";
}
