/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_CMG;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.LOG_KIND_PDB_SYNC;
import static com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger.log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Pair;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.Destination;
import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.MLogger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Create a SectionIndex using the letter picker table.
 *
 * <p class="japanese">レターピッカーテーブルを用いて、SectionIndexの作成を行う。
 */
class SectionIndexer {

    // レターピッカーテーブル
    private static final List<LetterPickerRecord> LETTER_PICKER_TABLE = new ArrayList<LetterPickerRecord>() {
        {
            // レターピッカーと、それに対応する文字
            add(new LetterPickerRecord("123", "0123456789"));
            add(new LetterPickerRecord("A", "AaÄäĄą"));
            add(new LetterPickerRecord("B", "Bb"));
            add(new LetterPickerRecord("C", "CcÇçĆć"));
            add(new LetterPickerRecord("D", "Dd"));
            add(new LetterPickerRecord("E", "EeĘę"));
            add(new LetterPickerRecord("F", "Ff"));
            add(new LetterPickerRecord("G", "GgĞğ"));
            add(new LetterPickerRecord("H", "Hh"));
            add(new LetterPickerRecord("I", "IiİĲĳı"));
            add(new LetterPickerRecord("J", "Jj"));
            add(new LetterPickerRecord("K", "Kk"));
            add(new LetterPickerRecord("L", "LlŁł"));
            add(new LetterPickerRecord("M", "Mm"));
            add(new LetterPickerRecord("N", "NnÑñńŃ"));
            add(new LetterPickerRecord("O", "OoóÓÖö"));
            add(new LetterPickerRecord("P", "Pp"));
            add(new LetterPickerRecord("Q", "Qq"));
            add(new LetterPickerRecord("R", "Rr"));
            add(new LetterPickerRecord("S", "SsŚśŞşßẞ"));
            add(new LetterPickerRecord("T", "Tt"));
            add(new LetterPickerRecord("U", "UuÜü"));
            add(new LetterPickerRecord("V", "Vv"));
            add(new LetterPickerRecord("W", "Ww"));
            add(new LetterPickerRecord("X", "Xx"));
            add(new LetterPickerRecord("Y", "Yy"));
            add(new LetterPickerRecord("Z", "ZzŹźŻż"));
            add(new LetterPickerRecord("А", "Аа"));
            add(new LetterPickerRecord("Б", "Бб"));
            add(new LetterPickerRecord("В", "Вв"));
            add(new LetterPickerRecord("Г", "Гг"));
            add(new LetterPickerRecord("Д", "Дд"));
            add(new LetterPickerRecord("Е", "Ее"));
            add(new LetterPickerRecord("Ё", "Ёё"));
            add(new LetterPickerRecord("Ж", "Жж"));
            add(new LetterPickerRecord("З", "Зз"));
            add(new LetterPickerRecord("И", "Ии"));
            add(new LetterPickerRecord("Й", "Йй"));
            add(new LetterPickerRecord("К", "Кк"));
            add(new LetterPickerRecord("Л", "Лл"));
            add(new LetterPickerRecord("М", "Мм"));
            add(new LetterPickerRecord("Н", "Нн"));
            add(new LetterPickerRecord("О", "Оо"));
            add(new LetterPickerRecord("П", "Пп"));
            add(new LetterPickerRecord("Р", "Рр"));
            add(new LetterPickerRecord("С", "Сс"));
            add(new LetterPickerRecord("Т", "Тт"));
            add(new LetterPickerRecord("У", "Уу"));
            add(new LetterPickerRecord("Ф", "Фф"));
            add(new LetterPickerRecord("Х", "Хх"));
            add(new LetterPickerRecord("Ц", "Цц"));
            add(new LetterPickerRecord("Ч", "Чч"));
            add(new LetterPickerRecord("Ш", "Шш"));
            add(new LetterPickerRecord("Щ", "Щщ"));
            add(new LetterPickerRecord("Ъ", "Ъъ"));
            add(new LetterPickerRecord("Ы", "Ыы"));
            add(new LetterPickerRecord("Ь", "Ьь"));
            add(new LetterPickerRecord("Э", "Ээ"));
            add(new LetterPickerRecord("Ю", "Юю"));
            add(new LetterPickerRecord("Я", "Яя"));
        }
    };

    // レターピッカーテーブル(韓国用)
    private static final List<LetterPickerRecord> LETTER_PICKER_TABLE_KOREA = new ArrayList<LetterPickerRecord>() {
        {
            add(new LetterPickerRecord("\u3131", "\u1100\u1101")); // ᄀᄁ
            add(new LetterPickerRecord("\u3134", "\u1102")); // ᄂ
            add(new LetterPickerRecord("\u3137", "\u1103\u1104")); // ᄃᄄ
            add(new LetterPickerRecord("\u3139", "\u1105")); // ᄅ
            add(new LetterPickerRecord("\u3141", "\u1106")); // ᄆ
            add(new LetterPickerRecord("\u3142", "\u1107\u1108")); // ᄇᄈ
            add(new LetterPickerRecord("\u3145", "\u1109\u110A")); // ᄉᄊ
            add(new LetterPickerRecord("\u3147", "\u110B")); // ᄋ
            add(new LetterPickerRecord("\u3148", "\u110C\u110D")); // ᄌᄍ
            add(new LetterPickerRecord("\u314A", "\u110E")); // ᄎ
            add(new LetterPickerRecord("\u314B", "\u110F")); // ᄏ
            add(new LetterPickerRecord("\u314C", "\u1110")); // ᄐ
            add(new LetterPickerRecord("\u314D", "\u1111")); // ᄑ
            add(new LetterPickerRecord("\u314E", "\u1112")); // ᄒ
        }
    };

    /**
     * フォルダファイルリストのSectionIndex検索.
     *
     * @param folderFileDao        フォルダファイルDAO
     * @param volumeId             StorageVolumeInfoのID
     * @param folderFileListItemId フォルダファイルリストID
     * @return folderFileTokenPair フォルダファイルトークンとインデックスリスト
     */
    @NonNull
    static Pair<FolderFileToken, List<SectionIndex>> findFolderFileToken(
        @NonNull FolderFileDao folderFileDao,
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId) {
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[SectionIndexer][DEBUG] findFolderFileToken start."));
        // レターピッカーテーブルをクリア
        clearLetterPickerTable();

        // 指定階層のフォルダファイルリストを全件読み込み
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[SectionIndexer][DEBUG] loadFolderFileListIn start."));
        List<FolderFileListItem> folderFileListItems = folderFileDao.loadFolderFileListIn(
            folderFileListItemId.getId(),
            0,
            20000);
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[SectionIndexer][DEBUG] loadFolderFileListIn end."));

        // フォルダファイルリストにファイルが存在するか判定
        final boolean isExistFile = isExistFile(folderFileListItems);

        // インデックスリスト作成
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[SectionIndexer][DEBUG] make sectionIndexes start."));
        int index = 1;
        List<SectionIndex> sectionIndexes = new ArrayList<>();
        for (FolderFileListItem folderFiledListItem : folderFileListItems) {
            if (isExistFile) {
                // ファイルのみ存在、あるいはファイルとフォルダが混在する場合
                if (FolderFileKind.FOLDER == folderFiledListItem.getFolderFileKind()) {
                    // ファイルのみ対象とするため、フォルダがあれば除外
                    index++;
                    continue;
                }
            }

            //noinspection unchecked
            SectionIndex sectionIndex = changeSectionIndex(
                LetterPickerUtility.getInitialForIndexing(folderFiledListItem), index);
            if (sectionIndex != null) {
                sectionIndexes.add(sectionIndex);
            }

            index++;
        }
        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[SectionIndexer][DEBUG] make sectionIndexes end."));

        // フォルダファイルトークン作成
        FolderFileToken folderFileToken = new FolderFileToken(volumeId, folderFileListItemId);

        MLogger.debug(log(LOG_KIND_PDB_SYNC, "[SectionIndexer][DEBUG] findFolderFileToken end."));
        // フォルダファイルトークンとインデックスリストのペア作成
        return new Pair<>(folderFileToken, sectionIndexes);
    }

    /**
     * カテゴリリストのSectionIndex検索.
     *
     * @param metaDataDao        メタデータDAO
     * @param volumeId           StorageVolumeInfoのID
     * @param categoryListItemId カテゴリリストID
     * @param categoryKind       カテゴリ種別
     * @param narrowDownType     絞り込み種別
     * @return categoryTokenPair カテゴリトークンとインデックスリスト
     */
    @NonNull
    static Pair<CategoryToken, List<SectionIndex>> findCategoryToken(
        @NonNull MetaDataDao metaDataDao,
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull CategoryListItem.Id categoryListItemId,
        @CategoryKind int categoryKind,
        @NarrowDownType int narrowDownType
    ) {
        // レターピッカーテーブルをクリア
        clearLetterPickerTable();

        // 全件リスト取得
        List<? extends MetaDataEntity> entities;
        if (isEnabledCategory(narrowDownType)) {
            entities = MetaDataDaoAccessor.getEntities(metaDataDao, categoryListItemId, narrowDownType);
        } else {
            entities = Collections.emptyList();
        }

        // インデックスリスト作成
        int index = 1;
        List<SectionIndex> sectionIndexes = new ArrayList<>();
        for (MetaDataEntity entity : entities) {
            //noinspection unchecked
            SectionIndex sectionIndex = changeSectionIndex(LetterPickerUtility.getInitialForIndexing(entity), index);
            if (sectionIndex != null) {
                sectionIndexes.add(sectionIndex);
            }

            index++;
        }

        // カテゴリトークン作成
        CategoryToken categoryToken = new CategoryToken(volumeId, categoryListItemId, categoryKind);

        // カテゴリトークンとインデックスリストのペア作成
        return new Pair<>(categoryToken, sectionIndexes);
    }

    /**
     * アルファベティカルジャンル対応カテゴリか判定.
     *
     * @param narrowDownType 絞り込み種別
     * @return 判定結果
     */
    static boolean isEnabledCategory(
        @NarrowDownType int narrowDownType) {

        switch (narrowDownType) {
            case NarrowDownType.ALBUM:
            case NarrowDownType.ALBUM_IN_ARTIST:
            case NarrowDownType.ARTIST:
            case NarrowDownType.GENRE:
            case NarrowDownType.TRACK:
            case NarrowDownType.TRACK_IN_GENRE:
                return true;
            case NarrowDownType.PLAYLIST:
            case NarrowDownType.TRACK_IN_ALBUM:
            case NarrowDownType.TRACK_IN_ALBUM_IN_ARTIST:
            case NarrowDownType.TRACK_IN_ARTIST:
            case NarrowDownType.TRACK_IN_PLAYLIST:
            case NarrowDownType.NONE:
            case NarrowDownType.UNKNOWN:
            default:
                MLogger.error(log(LOG_KIND_PDB_CMG,
                    "[ContentManagerImpl][ERROR] SectionIndexer narrowDownType is out of scope."));
                return false;
        }
    }

    /**
     * SectionIndexへの変換.
     * 使い方は、clearLetterPickerTableをしたあとに、ソートされたタイトルをこのメソッドに順次適用させる.
     *
     * @param initial タイトルの頭文字
     * @param index   インデックス番号
     * @return SectionIndex
     */
    private static SectionIndex changeSectionIndex(@Nullable Character initial, int index) {
        if (initial == null) {
            return null;
        }

        List<LetterPickerRecord> table = (Destination.forKorea()) ? LETTER_PICKER_TABLE_KOREA : LETTER_PICKER_TABLE;
        for (LetterPickerRecord record : table) {
            if (record.getCharacter().indexOf(initial) >= 0) {
                if (record.isReferenced()) {
                    return null;
                }
                record.setReferenced(true);
                return new SectionIndex(record.getLetterPicker(), index);
            }
        }
        return null;
    }

    /**
     * レターピッカーテーブルをクリア.
     */
    private static void clearLetterPickerTable() {
        List<LetterPickerRecord> table = (Destination.forKorea()) ? LETTER_PICKER_TABLE_KOREA : LETTER_PICKER_TABLE;
        for (LetterPickerRecord letterPickerRecord : table) {
            letterPickerRecord.setReferenced(false);
        }
    }

    /**
     * フォルダファイルリストにファイルが存在するか検索.
     */
    private static boolean isExistFile(@NonNull List<FolderFileListItem> folderFiledListItems) {
        for (FolderFileListItem folderFiledListItem : folderFiledListItems) {
            if (FolderFileKind.FILE == folderFiledListItem.getFolderFileKind()) {
                return true;
            }
        }
        return false;
    }

    // レターピッカーレコード
    private static final class LetterPickerRecord {

        // レターピッカー
        final String mLetterPicker;
        // レターピッカーに対応する文字
        final String mCharacter;
        // 参照済みフラグ
        boolean mReferenced = false;

        LetterPickerRecord(String letterPicker, String character) {
            mLetterPicker = letterPicker;
            mCharacter = character;
        }

        // レターピッカー取得
        String getLetterPicker() {
            return mLetterPicker;
        }

        // レターピッカーに対応する文字取得
        String getCharacter() {
            return mCharacter;
        }

        // 参照済みか判定
        boolean isReferenced() {
            return mReferenced;
        }

        // 参照済みフラグ設定
        void setReferenced(boolean referenced) {
            mReferenced = referenced;
        }
    }

    // レターピッカー 処理サポート
    static final class LetterPickerUtility {

        /**
         * LetterPickerのインデクシングに用いる名称(頭文字)取得.
         * Artist : Theなしの先頭文字
         * 仕向地(中国) : PINYIN表記の先頭文字
         * 仕向地(韓国) : 頭文字(ハングル文字の場合、初声の子音)
         *
         * @param item 表示アイテム
         * @return 頭文字(対象が空文字の場合 、 nullを返す)
         */
        static @Nullable Character getInitialForIndexing(@NonNull IDisplayItem item) {

            if (Destination.forChina()) {
                String pinyin = item.getPinyinInitialNameForSort();
                if (pinyin == null || pinyin.length() <= 0) {
                    return null;
                }
                return pinyin.charAt(0);
            }

            String title = item.getNameForSort();
            if (title.length() <= 0) {
                return null;
            }

            if (Destination.forKorea()) {
                String jamos = HangulSearcher.toJamos(title.substring(0, 1));

                if (jamos.length() <= 0) {
                    return null;
                }
                return jamos.charAt(0);
            }

            return title.charAt(0);
        }
    }
}
