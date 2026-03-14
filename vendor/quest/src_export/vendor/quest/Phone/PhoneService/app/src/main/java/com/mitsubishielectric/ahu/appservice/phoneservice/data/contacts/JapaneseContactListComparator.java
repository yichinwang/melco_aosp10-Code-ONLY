/**
 * @file        JapaneseContactListComparator.java
 * @brief       This class is used sort japanese contacts in APAC market.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      AYSHA CN
 */

package com.mitsubishielectric.ahu.appservice.phoneservice.data.contacts;

import com.mitsubishielectric.ahu.appservice.phoneservice.data.PhoneServiceConstants;
import com.mitsubishielectric.ahu.appservice.phoneservice.data.common.PhoneServiceLogIds;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.ContactEntry;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.text.Collator;
import java.text.ParseException;
import java.text.RuleBasedCollator;
import java.util.Comparator;
import java.util.Locale;

/**
 * @brief This class is used sort japanese contacts in APAC market.
 */
public class JapaneseContactListComparator implements Comparator<ContactEntry> {

    /************************************** RULES **************************************/
    // Contacts have phonetic properties as a group shall ahead of contacts without
    // phonetic properties.
    //
    // Primary sort key - Phonetic Last Name + Phonetic First name without space
    // Sort the primary sort key by gojūon order
    // Secondary sort key - Last Name + First Name without space (Sort by Unicode order)
    //
    // All other strings are sort by Unicode order
    /************************************** RULES **************************************/

    /**
     * Variable used to store the set of mRules to use in Rule based collator.
     */
    private String mRules = "& ぁ < あ < ァ < ア < ぃ < い < ィ < イ < ぅ <  う < ゥ < ウ < ぇ < え < ェ < エ "
            + "< ぉ < お < ォ < オ < か < カ < が < ガ < き < キ < ぎ < ギ < く < ク < ぐ < グ < け < ケ < げ "
            + "< ゲ < こ < コ < ご < ご < さ < サ < ざ < ザ < し < シ < じ < ジ < す < ス < ず < ズ < せ < セ < "
            + "ぜ < ゼ < そ < ソ < ぞ < ゾ < た < タ < だ < ダ < ち < チ < ぢ < ヂ < っ < ッ < つ < ツ < づ < ヅ < "
            + "て < テ < で < デ < と < ト < ど < ド < な < ナ < に < 二 < ぬ < ヌ < ね < ネ < の < ノ < は < ハ < "
            + "ば < バ < ぱ < パ < ひ < ヒ < び < ビ < ぴ < ピ < ふ < フ < ぶ < ブ < ぷ < プ < へ < ヘ < べ < ベ < "
            + " ぺ < ペ < ほ < ホ < ぼ < ボ <  ぽ < ポ < ま < マ < み < ミ < む < ム < め < メ < も < モ < ゃ < ャ "
            + "< や < ヤ < ゅ < ュ < ゆ < ユ < ょ < ョ < よ < ヨ < ら < ラ < り < リ < る < ル < れ < レ < ろ < ロ "
            + "< ゎ < ヮ < わ < ワ < を < ヲ < ん < ン ";

    /**
     * Instance of RuleBasedCollator
     */
    private RuleBasedCollator mGojuonOrderCollator = null;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * @brief Default Constructor of JapaneseContactListComparator class.
     */
    JapaneseContactListComparator() {
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.PHONE_SRV_FUNCTION_ID);
        try {
            RuleBasedCollator japaneseCollator
                    = (RuleBasedCollator) Collator.getInstance(Locale.JAPANESE);
            mGojuonOrderCollator = new RuleBasedCollator(japaneseCollator.getRules() + mRules);
        } catch (ParseException exception) {
            TraceLog.exceptionLog("JapaneseContactListComparator exception :",
                    exception);
            mLogerInstance.error(PhoneServiceLogIds.PS_JAPANESE_CONTACT_LIST_COMPARATOR_PARSE_EXCEPTION,
                    "ParseException" + exception);
        }
    }

    /**
     * @brief Overridden function of Comparator class used to sort contacts.
     * @param contactEntry1 : First contact to compare.
     * @param contactEntry2 : Second contact to compare.
     * @return int sorted list
     */
    @Override
    public int compare(ContactEntry contactEntry1, ContactEntry contactEntry2) {
        int result;
        String phoneticDisplayName = contactEntry1.getContactName().getPhoneticDisplayName();

        if (null == phoneticDisplayName) {
            phoneticDisplayName = PhoneServiceConstants.EMPTY_STRING;
        }

        String primaryKey1 = phoneticDisplayName;
        primaryKey1 = primaryKey1.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);

        phoneticDisplayName = contactEntry2.getContactName().getPhoneticDisplayName();

        if (null == phoneticDisplayName) {
            phoneticDisplayName = PhoneServiceConstants.EMPTY_STRING;
        }

        String primaryKey2 = phoneticDisplayName;
        primaryKey2 = primaryKey2.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);


        String secondaryDisplayName = contactEntry1.getContactName().getSecondaryName();


        if (null == secondaryDisplayName) {
            secondaryDisplayName = PhoneServiceConstants.EMPTY_STRING;
        }

        String secondaryKey1 = secondaryDisplayName;
        secondaryKey1 = secondaryKey1.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);

        secondaryDisplayName = contactEntry2.getContactName().getSecondaryName();

        if (null == secondaryDisplayName) {
            secondaryDisplayName = PhoneServiceConstants.EMPTY_STRING;
        }

        String secondaryKey2 = secondaryDisplayName;
        secondaryKey2 = secondaryKey2.replaceAll("\\s", PhoneServiceConstants.EMPTY_STRING);


        String s1 = primaryKey1;
        String s2 = primaryKey2;

        if (s1.isEmpty() && !s2.isEmpty()) {
            // if phonetic display name of first contact is empty and that of second contact is non-empty.
            result = PhoneServiceConstants.RETURN_VALUE_ONE;
        } else if (s2.isEmpty() && !s1.isEmpty()) {
            // if phonetic display name of first contact is not empty and that of second contact is empty.
            result = PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE;
        } else if (s1.isEmpty() && s2.isEmpty()) {
            // if phonetic display name of both the contacts is empty, secondary display name is used for sorting.
            s1 = secondaryKey1;
            s2 = secondaryKey2;
            if (s1.isEmpty() && !s2.isEmpty()) {
                // if secondary display name of first contact is empty and that of second contact is non-empty.
                result = PhoneServiceConstants.RETURN_VALUE_ONE;
            } else if (s2.isEmpty() && !s1.isEmpty()) {
                // if secondary display name of first contact is empty and that of second contact is non-empty.
                result = PhoneServiceConstants.RETURN_VALUE_NEGATIVE_ONE;
            } else if (s1.isEmpty() && s2.isEmpty()) {
                // if phonetic display name of both the contacts is empty, display name is used for sorting.
                // display name is sorted in unicode order.
                result = String.CASE_INSENSITIVE_ORDER.compare(contactEntry1.getContactName().getDisplayName(),
                        contactEntry2.getContactName().getDisplayName());
            } else {
                //unicode comparison of secondary display name
                result = String.CASE_INSENSITIVE_ORDER.compare(s1, s2);
            }
        } else {
            //phonetic compare with mGojuonOrderCollator
            result = mGojuonOrderCollator.compare(s1, s2);
            if (result == PhoneServiceConstants.COUNT_ZERO) {
                //if phonetic display name of two contacts are same then secondary display name is used for sorting.
                // secondary display name is sorted in unicode order.
                result = String.CASE_INSENSITIVE_ORDER.compare(secondaryKey1, secondaryKey2);
            }
        }
        return result;
    }
}