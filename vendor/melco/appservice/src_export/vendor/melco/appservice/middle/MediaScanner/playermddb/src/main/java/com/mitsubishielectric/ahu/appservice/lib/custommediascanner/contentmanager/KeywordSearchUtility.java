/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.Destination;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.regex.Pattern;

class KeywordSearchUtility {
    static final int MAX_KEYWORD_SEARCH_NUM = 100;
    static final int MAX_LOAD_LIST_NUM = 20000;

    /**
     * サーチ条件判定.
     *
     * @param keyword キーワード
     * @return 一致/不一致
     */
    private static Pattern createPattern(String keyword) {
        // 正規表現におけるメタ文字をエスケープ
        String quote = Pattern.quote(keyword);
        // 検索パターン設定
        String pattern = ".*" + quote + ".*";
        // 正規表現をパターンにコンパイルし、正規表現エンジンを返す。
        return Pattern.compile(pattern, Pattern.CASE_INSENSITIVE);
    }

    /**
     * 仕向けと検索文字列から検索方法を決定する.
     *
     * @param keyword 検索文字列
     * @return 検索方法
     */
    @SearchType static int judgeSearchType(String keyword) {
        if (Destination.forChina()) {
            if (keyword.matches("^[a-zA-Z]+$")) {
                return SearchType.PINYIN;
            } else {
                return SearchType.NORMAL;
            }
        }

        if (Destination.forKorea()) {
            return SearchType.HANGUL;
        }

        return SearchType.NORMAL;
    }

    /**
     * 入力された検索文字列に対する、パターンを作成する.
     *
     * @param keyword    入力検索文字列
     * @param searchType 検索方法
     * @return パターン
     */
    static Pattern buildKeywordPattern(@NonNull String keyword, @SearchType int searchType) {
        if (searchType == SearchType.HANGUL) {
            return HangulSearcher.buildKeywordPattern(keyword);
        } else {
            String base = TextNormalizer.normalizeString(keyword);
            return KeywordSearchUtility.createPattern(base);
        }
    }

    /**
     * 検索対象文字列に変換.
     *
     * @param item フォルダファイル情報
     * @param type 検索方法
     * @return 検索対象文字列
     */
    static String convertToSearchString(IDisplayItem item, @SearchType int type) {
        String target = "";
        switch (type) {
            case SearchType.NORMAL:
                target = TextNormalizer.normalizeString(item.getName());
                break;
            case SearchType.PINYIN:
                // Normalizer相当の正規化はTransLiterator内で実施されるため、行っていない。
                // 独自の正規化ルールに関しては、中国向けでは入力少ないとし、処理速度を優先する。
                String pinyin = item.getPinyinInitialName();
                if (pinyin != null) {
                    target = pinyin;
                } else {
                    MLogger.error(log(LOG_KIND_PDB_CMG, "[KeywordSearcherUtility][ERROR] null pinyin string."));
                }
                break;
            case SearchType.HANGUL:
                String hangul = item.getHangulSearchString(); // ハングルはsetup時に正規化まで行っている
                if (hangul != null) {
                    target = hangul;
                } else {
                    MLogger.error(log(LOG_KIND_PDB_CMG, "[KeywordSearcherUtility][ERROR] null hangul string."));
                }
                break;
            default:
                break;
        }
        return target;
    }

    /**
     * 検索方法.
     */
    @Retention(RetentionPolicy.SOURCE)
    @IntDef({
        SearchType.NORMAL,
        SearchType.PINYIN,
        SearchType.HANGUL})
    @interface SearchType {
        int NORMAL = 0;
        int PINYIN = 1;
        int HANGUL = 2;
    }
}
