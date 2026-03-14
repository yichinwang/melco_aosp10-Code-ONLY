/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import android.annotation.SuppressLint;
import androidx.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.Destination;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

class CategoryKeywordSearcher {

    @NonNull
    private final Map<CategoryKeywordSearchToken, List<? extends MetaDataEntity>> mCategoryMap;

    /**
     * コンストラクタ.
     */
    CategoryKeywordSearcher() {
        mCategoryMap = new HashMap<>();
    }

    /**
     * キーワードサーチ対象のリストを全件メモリ上に展開する.
     * オンメモリ上のリストにアクセスするためのKeywordSearchTokenを発行する.
     *
     * @param metaDataDao        MetaDataDao
     * @param volumeId           Volume ID
     * @param categoryListItemId CategoryListItem ID
     * @param categoryKind       Category Kind
     * @return CategoryKeywordSearchToken
     * @throws IllegalArgumentException 遷移できないカテゴリを指定した場合
     */
    CategoryKeywordSearchToken setUp(
        @NonNull MetaDataDao metaDataDao,
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull CategoryListItem.Id categoryListItemId,
        @CategoryKind int categoryKind) {

        CategoryKeywordSearchToken categoryKeywordSearchToken =
            new CategoryKeywordSearchToken(volumeId, categoryListItemId, categoryKind);

        // 絞り込み条件取得
        @NarrowDownType int narrowDownType = NarrowDownAnalyzer.analyze(categoryListItemId, categoryKind);
        MLogger.debug(
            log(LOG_KIND_PDB_CMG, "[CategoryKeywordSearcher][DEBUG] setUp Narrow Down Type.")
                .i4(narrowDownType));

        // 全件リスト取得
        List<? extends MetaDataEntity> entities =
            MetaDataDaoAccessor.getEntities(metaDataDao, categoryListItemId, narrowDownType);

        // 韓国向けの場合、ハングル構築
        if (Destination.forKorea()) {
            for (MetaDataEntity entity : entities) {
                entity.constructHangulSearchString();
            }
        }

        mCategoryMap.put(categoryKeywordSearchToken, entities);

        return categoryKeywordSearchToken;
    }

    /**
     * KeywordSearchTokenで指定したオンメモリ上のリストを破棄する.
     *
     * @param categoryKeywordSearchToken CategoryKeywordSearchToken
     */
    void tearDown(@NonNull CategoryKeywordSearchToken categoryKeywordSearchToken) {
        mCategoryMap.remove(categoryKeywordSearchToken);
    }

    /**
     * キャッシュ済みの全リストを破棄する.
     */
    void tearDownAll() {
        mCategoryMap.clear();
    }

    /**
     * VolumeIDに紐づくすべてのオンメモリリストを破棄する.
     *
     * @param volumeId VolumeID
     */
    void tearDownByVolumeId(@NonNull StorageVolumeInfo.Id volumeId) {
        // Create a Iterator to EntrySet of HashMap
        Iterator<Map.Entry<CategoryKeywordSearchToken, List<? extends MetaDataEntity>>> entryIt
            = mCategoryMap.entrySet().iterator();

        // Iterate over all the elements
        while (entryIt.hasNext()) {
            Map.Entry<CategoryKeywordSearchToken, List<? extends MetaDataEntity>> entry = entryIt.next();
            // Check if Value associated with Key is 10
            if (entry.getKey().getStorageVolumeInfoId().equals(volumeId)) {
                // Remove the element
                entryIt.remove();
            }
        }
    }

    /**
     * CategoryKeywordSearchTokenで指定したリストに対して、keywordで検索をかける.
     *
     * @param categoryKeywordSearchToken CategoryKeywordSearchToken
     * @param keyword                    検索キーワード
     * @return categoryKeywordSearchItems
     */
    List<CategoryListItem> findItems(
        @NonNull CategoryKeywordSearchToken categoryKeywordSearchToken,
        @NonNull String keyword) {

        List<? extends MetaDataEntity> entities = mCategoryMap.get(categoryKeywordSearchToken);
        if (null == entities) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[CategoryKeywordSearcher][ERROR] findItems The target list is not exist"));
            return Collections.emptyList();
        }

        CategoryListItem.Id categoryListItemId = categoryKeywordSearchToken.getCategoryListItemId();
        @CategoryKind int categoryKind = categoryKeywordSearchToken.getCategoryKind();
        @NarrowDownType int narrowDownType = NarrowDownAnalyzer.analyze(categoryListItemId, categoryKind);

        @KeywordSearchUtility.SearchType int searchType = KeywordSearchUtility.judgeSearchType(keyword);
        Pattern keywordPattern = KeywordSearchUtility.buildKeywordPattern(keyword, searchType);

        List<CategoryListItem> categoryListItems = new ArrayList<>(KeywordSearchUtility.MAX_KEYWORD_SEARCH_NUM);
        for (MetaDataEntity entity : entities) {
            String target = KeywordSearchUtility.convertToSearchString(entity, searchType);
            if (!keywordPattern.matcher(target).find()) {
                continue;
            }

            // キーワードサーチ検索結果作成
            String title = entity.getName();
            CategoryListItem.Id itemId = createCategoryId(entity, categoryListItemId, narrowDownType);
            CategoryListItem item = new CategoryListItem(itemId, title, entity.getCoverArtPath());
            categoryListItems.add(item);

            // 最大件数まで取得した場合、終了
            int size = categoryListItems.size();
            if (size >= KeywordSearchUtility.MAX_KEYWORD_SEARCH_NUM) {
                MLogger.debug(log(LOG_KIND_PDB_CMG,
                    "[CategoryKeywordSearcher][DEBUG] categoryListItems reached max num."));
                break;
            }
        }

        return categoryListItems;
    }

    /**
     * Tokenで指定したリストの中で、キーワードを含むタイトルの、キーワードの次の文字を抽出する.
     *
     * @param categoryKeywordSearchToken リストを指定するToken
     * @param keyword                    検索キーワード
     * @return 検索候補文字
     */
    @NonNull
    Set<String> findCharacterCandidates(
        @NonNull CategoryKeywordSearchToken categoryKeywordSearchToken,
        @NonNull String keyword) {

        List<? extends MetaDataEntity> entities = mCategoryMap.get(categoryKeywordSearchToken);
        if (null == entities) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[CategoryKeywordSearcher][ERROR] findCharacterCandidates The target list is not exist"));
            return Collections.emptySet();
        }

        // キーワードの正規化 + 大文字化
        String normalizeKeyword = TextNormalizer.normalizeString(keyword).toUpperCase();
        // 検索候補文字格納リスト
        Set<String> candidateChars = new HashSet<>();

        for (MetaDataEntity entity : entities) {
            String title = entity.getName();
            // Nameの正規化 + 大文字化
            String normalizeTitle = TextNormalizer.normalizeString(title).toUpperCase();

            // キーワードマッチング
            int index = normalizeTitle.indexOf(normalizeKeyword);
            if (index == -1) {
                continue;
            }
            // キーワードがマッチした終端+1のインデックス
            int matchEndIndex = index + normalizeKeyword.length();
            if (matchEndIndex >= normalizeTitle.length()) {
                continue;
            }
            // 検索候補文字を格納
            candidateChars.add(normalizeTitle.substring(matchEndIndex, matchEndIndex + 1));

            // 同じタイトル中に別の箇所でマッチするか探索
            while (true) {
                index = normalizeTitle.indexOf(normalizeKeyword, index + 1);
                if (index == -1) {
                    break;
                }
                matchEndIndex = index + normalizeKeyword.length();
                if (matchEndIndex >= normalizeTitle.length()) {
                    break;
                }
                candidateChars.add(normalizeTitle.substring(matchEndIndex, matchEndIndex + 1));
            }
        }

        return candidateChars;
    }

    /**
     * Tokenで指定したリストの中で、下記キーワードサーチ対象文字と一致する文字の一覧を抽出する.
     * 　U+0000-007F    基本ラテン文字  Basic Latin
     * 　U+0400-04FF    キリール文字    Cyrillic
     *
     * @param categoryKeywordSearchToken リストを指定するToken
     * @return 検索候補文字
     */
    @NonNull
    Set<String> findCharacterCandidatesForEmpty(
        @NonNull CategoryKeywordSearchToken categoryKeywordSearchToken) {

        List<? extends MetaDataEntity> entities = mCategoryMap.get(categoryKeywordSearchToken);
        if (null == entities) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[CategoryKeywordSearcher][ERROR] findCharacterCandidates The target list is not exist"));
            return Collections.emptySet();
        }

        // 検索候補文字格納リスト
        Set<String> candidateChars = new HashSet<>();

        // ラテン文字コード
        final int latinCodeMin = 0x0000;
        final int latinCodeMax = 0x007F;
        // キリル文字コード
        final int cyrilCodeMin = 0x0400;
        final int cyrilCodeMax = 0x04FF;

        for (MetaDataEntity entity : entities) {
            String title = entity.getName();
            // Nameの正規化 + 大文字化
            String normalizeTitle = TextNormalizer.normalizeString(title).toUpperCase();

            // 一文字ずつ検索(0オリジン)
            for (int index = 0; index < normalizeTitle.length(); index++) {

                // 検索対象文字か確認
                int code = (int) normalizeTitle.charAt(index);
                if ((code >= latinCodeMin && code <= latinCodeMax) || (code >= cyrilCodeMin && code <= cyrilCodeMax)) {
                    // 検索候補文字を格納
                    candidateChars.add(String.valueOf(normalizeTitle.charAt(index)));
                }
            }
        }

        return candidateChars;
    }

    /**
     * 指定Volumeのキャッシュ済みリストを更新する.
     *
     * @param id Volume ID
     */
    void updateCachedList(@NonNull MetaDataDao metaDataDao, @NonNull StorageVolumeInfo.Id id) {
        for (Map.Entry<CategoryKeywordSearchToken, List<? extends MetaDataEntity>> entry
            : mCategoryMap.entrySet()) {
            CategoryKeywordSearchToken categoryKeywordSearchToken = entry.getKey();

            // キャッシュ済みリストの取得Volumeの一致を判定
            StorageVolumeInfo.Id cachedVolumeId = categoryKeywordSearchToken.getStorageVolumeInfoId();
            if (!cachedVolumeId.equals(id)) {
                continue;
            }

            CategoryListItem.Id categoryListItemId = categoryKeywordSearchToken.getCategoryListItemId();
            @CategoryKind int categoryKind = categoryKeywordSearchToken.getCategoryKind();

            // 絞り込み条件取得
            @NarrowDownType int narrowDownType = NarrowDownAnalyzer.analyze(categoryListItemId, categoryKind);
            MLogger.debug(
                log(LOG_KIND_PDB_CMG, "[CategoryKeywordSearcher][DEBUG] updateCachedList Narrow Down Type.")
                    .i4(narrowDownType));

            // 全件リスト取得
            List<? extends MetaDataEntity> entities =
                MetaDataDaoAccessor.getEntities(metaDataDao, categoryListItemId, narrowDownType);

            // キャシュ済みリストの更新
            mCategoryMap.put(categoryKeywordSearchToken, entities);
        }
    }

    /**
     * CategoryListItem.Id生成
     *
     * @param entity             MetaDataEntity
     * @param categoryListItemId カテゴリリストID
     * @param narrowDownType     絞り込み条件
     * @return CategoryListItem.Id
     */
    @SuppressLint("SwitchIntDef")
    @NonNull
    private CategoryListItem.Id createCategoryId(
        MetaDataEntity entity,
        @NonNull CategoryListItem.Id categoryListItemId,
        @NarrowDownType int narrowDownType) {

        // ID取得
        long id = entity.getId();
        // カテゴリリストID取得
        List<Long> ids = categoryListItemId.getIds();
        // カテゴリ取得
        List<Integer> categories = categoryListItemId.getCategories();

        // カテゴリID生成
        switch (narrowDownType) {
            case NarrowDownType.ALBUM:
                return new CategoryListItem.Id(id, CategoryKind.ALBUM);
            case NarrowDownType.ALBUM_IN_ARTIST:
                return new CategoryListItem.Id(ids.get(0), categories.get(0), id, CategoryKind.ALBUM);
            case NarrowDownType.ARTIST:
                return new CategoryListItem.Id(id, CategoryKind.ARTIST);
            case NarrowDownType.PLAYLIST:
                return new CategoryListItem.Id(id, CategoryKind.PLAYLIST);
            case NarrowDownType.TRACK:
                return new CategoryListItem.Id(id, CategoryKind.SONG);
            case NarrowDownType.TRACK_IN_ALBUM:
            case NarrowDownType.TRACK_IN_ARTIST:
            case NarrowDownType.TRACK_IN_GENRE:
            case NarrowDownType.TRACK_IN_PLAYLIST:
                return new CategoryListItem.Id(
                    ids.get(0), categories.get(0), id, CategoryKind.SONG, entity.getIndex(), CategoryKind.UNKNOWN);
            case NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST:
                return new CategoryListItem.Id(
                    ids.get(0), categories.get(0), ids.get(1), categories.get(1), id, CategoryKind.SONG);
            case NarrowDownType.GENRE:
                return new CategoryListItem.Id(id, CategoryKind.GENRE);
            case NarrowDownType.NONE:
            case NarrowDownType.UNKNOWN:
            default:
                MLogger.error(log(LOG_KIND_PDB_CMG, "[CategoryKeywordSearcher][ERROR] createCategoryId "
                    + "Impossible of transition to specified CategoryKind."));
                throw new IllegalArgumentException("Impossible of transition to specified CategoryKind");
        }
    }
}
