/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.translationapi.providers;

import android.content.ContentResolver;
import android.content.Context;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.translationapi.model.dao.ISOCodeDao;
import com.mitsubishielectric.ahu.translationapi.model.dao.ISOCodeDaoImpl;
import com.mitsubishielectric.ahu.translationapi.model.dao.ProductVariantDao;
import com.mitsubishielectric.ahu.translationapi.model.dao.ProductVariantDaoImpl;
import com.mitsubishielectric.ahu.translationapi.model.dao.StateDao;
import com.mitsubishielectric.ahu.translationapi.model.dao.StateDaoImpl;
import com.mitsubishielectric.ahu.translationapi.model.dao.StringInfoDao;
import com.mitsubishielectric.ahu.translationapi.model.dao.StringInfoDaoImpl;
import com.mitsubishielectric.ahu.translationapi.model.dao.TextViewInfoDao;
import com.mitsubishielectric.ahu.translationapi.model.dao.TextViewInfoDaoImpl;
import com.mitsubishielectric.ahu.translationapi.model.dao.TranslationDao;
import com.mitsubishielectric.ahu.translationapi.model.dao.TranslationDaoImpl;
import com.mitsubishielectric.ahu.translationapi.model.entity.ISOCode;
import com.mitsubishielectric.ahu.translationapi.model.entity.State;
import com.mitsubishielectric.ahu.translationapi.model.entity.StringInfo;
import com.mitsubishielectric.ahu.translationapi.model.entity.StringReport;
import com.mitsubishielectric.ahu.translationapi.model.entity.TextViewInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.mitsubishielectric.ahu.translationapi.providers.Constants.APP_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.AR_SA_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.CONTEXT_COMMENTS_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.CS_CZ_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.DE_DE_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.EN_GB_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.EN_US_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.ES_ES_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.ES_MX_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.FR_CA_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.FR_FR_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.HI_IN_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.HU_HU_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.IT_IT_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.JA_JP_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.KO_KR_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.LOCALIZATION_ID_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.NL_NL_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.PL_PL_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.PRODUCT_VARIANT_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.PT_BR_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.PT_PT_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.REFERENCE_TEXT_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.RU_RU_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.SK_SK_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.STATE_DETAIL_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.STATE_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.STRING_NAME_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TRANSLATOR_COMMENTS_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.TR_TR_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.Constants.ZH_CN_KEY;
import static com.mitsubishielectric.ahu.translationapi.providers.TranslationManagement.MatchingType.ID_BASED;
import static com.mitsubishielectric.ahu.translationapi.providers.TranslationManagement.MatchingType.VALUE_BASED;


/**
 * Created by Maksym Kukushkin (maksym.kukushkin@globallogic.com).
 */
public final class TranslationManagementImpl implements TranslationManagement {

    private final TextViewInfoDao mTextInfoProvider;
    private final StateDao mStateProvider;
    private final ProductVariantDao mProductVariantProvider;
    private final ISOCodeDao mISOCodeProvider;
    private final StringInfoDao mStringInfoProvider;
    private final TranslationDao mTranslationProvider;

    public TranslationManagementImpl(Context context) {
        this(context, null);
    }

    /**
     * Constructor with {@link ContentResolver} in params used for tests only
     * @param context {@link Context}
     * @param resolver mock of {@link ContentResolver} for tests
     */
    public TranslationManagementImpl(Context context, ContentResolver resolver) {
        mTextInfoProvider = new TextViewInfoDaoImpl(context, resolver);
        mStateProvider = new StateDaoImpl(context, resolver);
        mProductVariantProvider = new ProductVariantDaoImpl(context, resolver);
        mISOCodeProvider = new ISOCodeDaoImpl(context, resolver);
        mStringInfoProvider = new StringInfoDaoImpl(context, resolver);
        mTranslationProvider = new TranslationDaoImpl(context, resolver);
    }

    @Override
    public void addTextViewInfo(TextViewInfo textViewInfo, String stringName, String isoCodeName) {
        mTextInfoProvider.addTextViewInfoForString(textViewInfo, stringName, isoCodeName);
    }

    @Override
    public void addCSVRow(String[] row) {
        String stringName = row[STRING_NAME_KEY].trim();
        String referenceText = row[REFERENCE_TEXT_KEY];
        String localizationId = row[LOCALIZATION_ID_KEY];
        String app = row[APP_KEY];
        String contextComments = row[CONTEXT_COMMENTS_KEY];
        String stateName = row[STATE_KEY];
        String stateDetail = row[STATE_DETAIL_KEY];
        String translatorComments = row[TRANSLATOR_COMMENTS_KEY];

        State state = mStateProvider.getStateByName(stateName);
        int stateId = state == null ? 1 : state.getId();
        StringInfo stringInfo = new StringInfo(stringName);
        stringInfo.setReferenceText(referenceText);
        stringInfo.setLocalizationId(localizationId);
        stringInfo.setApp(app);
        stringInfo.setContextComments(contextComments);
        stringInfo.setStateDetail(stateDetail);
        stringInfo.setTranslatorComments(translatorComments);
        stringInfo.setStateId(stateId);
        int stringId = mStringInfoProvider.add(stringInfo);

        String variant = row[PRODUCT_VARIANT_KEY];
        int variantId = mProductVariantProvider.getProductVariantByName(variant).getId();
        Map<Integer, String> translations = new HashMap<>();
        translations.put(2, row[EN_US_KEY]);
        translations.put(3, row[FR_CA_KEY]);
        translations.put(4, row[ES_MX_KEY]);
        translations.put(5, row[EN_GB_KEY]);
        translations.put(6, row[FR_FR_KEY]);
        translations.put(7, row[ES_ES_KEY]);
        translations.put(8, row[DE_DE_KEY]);
        translations.put(9, row[IT_IT_KEY]);
        translations.put(10, row[NL_NL_KEY]);
        translations.put(11, row[PT_PT_KEY]);
        translations.put(12, row[PT_BR_KEY]);
        translations.put(13, row[PL_PL_KEY]);
        translations.put(14, row[TR_TR_KEY]);
        translations.put(15, row[RU_RU_KEY]);
        translations.put(16, row[ZH_CN_KEY]);
        translations.put(17, row[KO_KR_KEY]);
        translations.put(18, row[JA_JP_KEY]);
        translations.put(19, row[AR_SA_KEY]);
        translations.put(20, row[HI_IN_KEY]);
        translations.put(21, row[CS_CZ_KEY]);
        translations.put(22, row[SK_SK_KEY]);
        translations.put(23, row[HU_HU_KEY]);
        mTranslationProvider.addTranslationForString(variantId, stringId, translations);
    }

    @Nullable
    @Override
    public ISOCode getIsoCodeByName(String name) {
        return mISOCodeProvider.getISOCodeByName(name);
    }

    @Override
    public List<StringReport> getReport(@MatchingType int type) {
        List<StringReport> report = new ArrayList<>();
        List<StringInfo> stringInfos = mStringInfoProvider.getAllRecords();
        StringReport stringReport;
        TextViewInfo tvi = null;
        for (StringInfo si : stringInfos) {
            stringReport = new StringReport();
            stringReport.setStringId(si.getName());
            //TODO: add variant dependency
            stringReport.setProductVariant("7");
            stringReport.setLocalizationId(si.getLocalizationId());
            stringReport.setReferenceText(si.getReferenceText());
            stringReport.setApp(si.getApp());
            stringReport.setContextComments(si.getContextComments());
            stringReport.setState(mStateProvider.getStateById(si.getStateId()).getName());
            stringReport.setStateDetail(si.getStateDetail());
            stringReport.setTranslatorComments(si.getTranslatorComments());
            switch (type) {
                case ID_BASED:
                    tvi = mTextInfoProvider.getSmallestUseCaseForStringId(si.getId());
                    break;
                case VALUE_BASED:
                    tvi = mTextInfoProvider.getSmallestUseCaseForStringValue(si.getReferenceText());
                    break;
            }
            if (tvi != null) {
                stringReport.setTextFieldId(tvi.getTextFieldId());
                stringReport.setTruncationOverflow(tvi.getTruncationOverflow());
                stringReport.setWidth(tvi.getWidth());
                stringReport.setHeight(tvi.getHeight());
                stringReport.setFontSize(tvi.getFontSize());
                stringReport.setLineCount(tvi.getLineCount());
                stringReport.setFontFace(tvi.getFontFace());
                stringReport.setFontStyle(tvi.getFontStyle());
            }
            stringReport.addTranslations(mTranslationProvider.getTranslationsForString(si.getId()));
            report.add(stringReport);
        }
        return report;
    }

    @Override
    public void clearData() {
        mTextInfoProvider.clearData();
    }
}
