/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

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

class FolderFileKeywordSearcher {

    @NonNull
    private final Map<FolderFileKeywordSearchToken, List<FolderFileListItem>> mFolderFileMap;

    /**
     * コンストラクタ.
     */
    FolderFileKeywordSearcher() {
        mFolderFileMap = new HashMap<>();
    }

    /**
     * キーワードサーチ対象の指定フォルダのフォルダファイルリストを全件メモリ上に展開する.
     * オンメモリ上のリストにアクセスするためのKeywordSearchTokenを発行する.
     * なお、isAllFileオプション有効化でサブフォルダを含めて展開する.
     *
     * @param folderFileDao        FolderFileDao
     * @param volumeId             Volume ID
     * @param folderFileListItemId FolderFileListItem ID
     * @param type                 include subFolders
     * @return FolderFileKeywordSearchToken
     */
    FolderFileKeywordSearchToken setUp(
        @NonNull FolderFileDao folderFileDao,
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId,
        @FolderFileKeywordSearchType int type) {

        List<FolderFileListItem> folderFileListItems;
        if (FolderFileKeywordSearchType.FOLDERFILE == type) {
            // 指定階層のフォルダファイルリストを全件読み込み
            folderFileListItems = folderFileDao.loadFolderFileListIn(
                folderFileListItemId.getId(),
                0,
                KeywordSearchUtility.MAX_LOAD_LIST_NUM);
        } else if (FolderFileKeywordSearchType.ALLSONG == type) {
            // 指定階層のサブフォルダを含むファイルリストを全件読み込み
            folderFileListItems = folderFileDao.loadAllFileListIn(
                folderFileListItemId.getId(),
                0,
                KeywordSearchUtility.MAX_LOAD_LIST_NUM);
        } else {
            MLogger.error(
                log(LOG_KIND_PDB_CMG,
                    "[FolderFileKeywordSearcher][ERROR] setUp FolderFileKeywordSearchType is unknown"));
            return null;
        }

        // KeywordSearchCategoryToken生成
        FolderFileKeywordSearchToken folderFileKeywordSearchToken =
            new FolderFileKeywordSearchToken(volumeId, folderFileListItemId, type);

        // 韓国向けの場合、ハングル構築
        if (Destination.forKorea()) {
            for (FolderFileListItem item : folderFileListItems) {
                item.constructHangulSearchString();
            }
        }

        // KeywordSearchTokenとフォルダファイルリストをキャッシュに登録
        mFolderFileMap.put(folderFileKeywordSearchToken, folderFileListItems);

        return folderFileKeywordSearchToken;
    }

    /**
     * FolderFileKeywordSearchTokenで指定したオンメモリ上のリストを破棄する.
     *
     * @param folderFileKeywordSearchToken FolderFileKeywordSearchToken
     */
    void tearDown(@NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken) {
        mFolderFileMap.remove(folderFileKeywordSearchToken);
    }

    /**
     * キャッシュ済みの全リストを破棄する.
     */
    void tearDownAll() {
        mFolderFileMap.clear();
    }

    /**
     * VolumeIDに紐づくすべてのオンメモリリストを破棄する.
     *
     * @param volumeId VolumeID
     */
    void tearDownByVolumeId(@NonNull StorageVolumeInfo.Id volumeId) {
        // Create a Iterator to EntrySet of HashMap
        Iterator<Map.Entry<FolderFileKeywordSearchToken, List<FolderFileListItem>>> entryIt
            = mFolderFileMap.entrySet().iterator();

        // Iterate over all the elements
        while (entryIt.hasNext()) {
            Map.Entry<FolderFileKeywordSearchToken, List<FolderFileListItem>> entry = entryIt.next();
            // Check if Value associated with Key is 10
            if (entry.getKey().getStorageVolumeInfoId().equals(volumeId)) {
                // Remove the element
                entryIt.remove();
            }
        }
    }

    /**
     * FolderFileKeywordSearchTokenで指定したリストに対して、keywordで検索をかける.
     *
     * @param folderFileKeywordSearchToken FolderFileKeywordSearchToken
     * @param keyword                      検索キーワード
     * @return folderFileKeywordSearchItems
     */
    List<FolderFileListItem> findItems(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword) {

        List<FolderFileListItem> folderFileListItems = mFolderFileMap.get(folderFileKeywordSearchToken);
        if (null == folderFileListItems) {
            MLogger.error(
                log(LOG_KIND_PDB_CMG, "[FolderFileKeywordSearcher][ERROR] findItems The target list is not exist"));
            return Collections.emptyList();
        }

        @KeywordSearchUtility.SearchType int searchType = KeywordSearchUtility.judgeSearchType(keyword);
        Pattern keywordPattern = KeywordSearchUtility.buildKeywordPattern(keyword, searchType);

        List<FolderFileListItem> folderFileKeywordSearchItems =
            new ArrayList<>(KeywordSearchUtility.MAX_KEYWORD_SEARCH_NUM);
        for (FolderFileListItem item : folderFileListItems) {
            String target = KeywordSearchUtility.convertToSearchString(item, searchType);
            if (!keywordPattern.matcher(target).find()) {
                continue;
            }

            folderFileKeywordSearchItems.add(item);

            // 最大件数まで取得した場合、終了
            int size = folderFileKeywordSearchItems.size();
            if (size >= KeywordSearchUtility.MAX_KEYWORD_SEARCH_NUM) {
                MLogger.debug(log(LOG_KIND_PDB_CMG,
                    "[FolderFileKeywordSearcher][DEBUG] folderFileKeywordSearchItems reached max num."));
                break;
            }
        }

        return folderFileKeywordSearchItems;
    }

    /**
     * Tokenで指定したリストの中で、キーワードを含むタイトルの、キーワードの次の文字を抽出する.
     *
     * @param folderFileKeywordSearchToken リストを指定するToken
     * @param keyword                      検索キーワード
     * @return 検索候補文字
     */
    @NonNull
    Set<String> findCharacterCandidates(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword) {

        List<FolderFileListItem> folderFileListItems = mFolderFileMap.get(folderFileKeywordSearchToken);
        if (null == folderFileListItems) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[FolderFileKeywordSearcher][ERROR] findCharacterCandidates The target list is not exist"));
            return Collections.emptySet();
        }

        // キーワードの正規化 + 大文字化
        String normalizeKeyword = TextNormalizer.normalizeString(keyword).toUpperCase();
        // 検索候補文字格納リスト
        Set<String> candidateChars = new HashSet<>();

        for (FolderFileListItem folderFileListItem : folderFileListItems) {
            String title = folderFileListItem.getName();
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
     * @param folderFileKeywordSearchToken リストを指定するToken
     * @return 検索候補文字
     */
    @NonNull
    Set<String> findCharacterCandidatesForEmpty(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken) {

        List<FolderFileListItem> folderFileListItems = mFolderFileMap.get(folderFileKeywordSearchToken);
        if (null == folderFileListItems) {
            MLogger.error(log(LOG_KIND_PDB_CMG,
                "[FolderFileKeywordSearcher][ERROR] findCharacterCandidates The target list is not exist"));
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

        for (FolderFileListItem folderFileListItem : folderFileListItems) {
            String title = folderFileListItem.getName();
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
    void updateCachedList(@NonNull FolderFileDao folderFileDao, @NonNull StorageVolumeInfo.Id id) {
        for (Map.Entry<FolderFileKeywordSearchToken, List<FolderFileListItem>> entry
            : mFolderFileMap.entrySet()) {
            FolderFileKeywordSearchToken folderFileKeywordSearchToken = entry.getKey();

            // キャッシュ済みリストの取得Volumeの一致を判定
            StorageVolumeInfo.Id cachedVolumeId = folderFileKeywordSearchToken.getStorageVolumeInfoId();
            if (!cachedVolumeId.equals(id)) {
                continue;
            }

            FolderFileListItem.Id folderFileListItemId = folderFileKeywordSearchToken.getFolderFileListItemId();

            List<FolderFileListItem> folderFileListItems;
            if (FolderFileKeywordSearchType.FOLDERFILE == folderFileKeywordSearchToken.getType()) {
                // 指定階層のフォルダファイルリストを全件読み込み
                folderFileListItems = folderFileDao.loadFolderFileListIn(
                    folderFileListItemId.getId(),
                    0,
                    KeywordSearchUtility.MAX_LOAD_LIST_NUM);
            } else if (FolderFileKeywordSearchType.ALLSONG == folderFileKeywordSearchToken.getType()) {
                // 指定階層のサブフォルダを含むファイルリストを全件読み込み
                folderFileListItems = folderFileDao.loadAllFileListIn(
                    folderFileListItemId.getId(),
                    0,
                    KeywordSearchUtility.MAX_LOAD_LIST_NUM);
            } else {
                MLogger.error(
                    log(LOG_KIND_PDB_CMG,
                        "[FolderFileKeywordSearcher][ERROR] setUp FolderFileKeywordSearchType is unknown"));
                continue;
            }

            // キャシュ済みリストの更新
            mFolderFileMap.put(folderFileKeywordSearchToken, folderFileListItems);
        }
    }
}