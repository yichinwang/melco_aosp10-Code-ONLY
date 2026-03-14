/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.WorkerThread;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Module providing content information.
 *
 * <p class="japanese">Content情報を提供するモジュール。
 */
public interface ContentManager {
    FolderFileListItem.Id FOLDERFILELIST_ROOT_ID = new FolderFileListItem.Id(1L);
    CategoryListItem.Id CATEGORYLIST_ROOT_ID = new CategoryListItem.Id();

    /**
     * Register a subscription for MountListener.
     *
     * <p class="japanese">MountListenerの配信登録を行う。 <br>
     *
     * <p>After registration, notify the initial state with {@link MountListener#onMounted onMounted}.
     *
     * <p class="japanese">登録後、{@link MountListener#onMounted onMounted}で初期状態を通知する。
     *
     * @param listener destribution destination. Not {@code null}. <span class="japanese">(配信先。非{@code null}。)</span>
     * @throws NullPointerException when {@code listener} is {@code null}.
     *                              <span class="japanese">({@code listener}が{@code null}の場合)</span>
     */
    void subscribeMountListener(@NonNull MountListener listener);

    /**
     * Stop MountListener distribution.
     *
     * <p class="japanese">MountListenerの配信停止を行う。
     *
     * @param listener destribution destination. Not {@code null}. <span class="japanese">(配信先。非{@code null}。)</span>
     * @throws NullPointerException when {@code listener} is {@code null}.
     *                              <span class="japanese">({@code listener}が{@code null}の場合)</span>
     */
    void unsubscribeMountListener(@NonNull MountListener listener);

    /**
     * Register a subscription for ScanListener.
     *
     * <p class="japanese">ScanListenerの配信登録を行う。 <br>
     *
     * <p>After registration, notify the initial state with {@link ScanListener#onScanInfoUpdated onScanInfoUpdated}.
     *
     * <p class="japanese">登録後、{@link ScanListener#onScanInfoUpdated onScanInfoUpdated}で初期状態を通知する。
     *
     * @param listener destribution destination. Not {@code null}. <span class="japanese">(配信先。非{@code null}。)</span>
     * @throws NullPointerException when {@code listener} is {@code null}.
     *                              <span class="japanese">({@code listener}が{@code null}の場合)</span>
     */
    void subscribeScanListener(@NonNull ScanListener listener);

    /**
     * Stop ScanListener distribution.
     *
     *
     * <p class="japanese">ScanListenerの配信停止を行う。
     *
     * @param listener distribution destination. Not {@code null}. <span class="japanese">(配信先。非{@code null}。)</span>
     * @throws NullPointerException when {@code listener} is {@code null}.
     *                              <span class="japanese">({@code listener}が{@code null}の場合)</span>
     */
    void unsubscribeScanListener(@NonNull ScanListener listener);

    /**
     * Register a subscription for ContentListener.
     *
     * <p class="japanese">ContentListenerの配信登録を行う。 <br>
     *
     * <p>After registration, notify the initial state with {@link ContentListener#onContentUpdated onContentUpdated}.
     *
     * <p class="japanese">登録後、{@link ContentListener#onContentUpdated onContentUpdated}で初期状態を通知する。
     *
     * @param listener distribution destination. Not {@code null}. <span class="japanese">(配信先。非{@code null}。)</span>
     * @throws NullPointerException when {@code listener} is {@code null}.
     *                              <span class="japanese">({@code listener}が{@code null}の場合)</span>
     */
    void subscribeContentListener(@NonNull ContentListener listener);

    /**
     * Stop ContentListener distribution.
     *
     * <p class="japanese">ContentListenerの配信停止を行う。 <br>
     *
     * @param listener distribution destination. Not {@code null}. <span class="japanese">(配信先。非{@code null}。)</span>
     * @throws NullPointerException when {@code listener} is {@code null}.
     *                              <span class="japanese">({@code listener}が{@code null}の場合)</span>
     */
    void unsubscribeContentListener(@NonNull ContentListener listener);

    /**
     * Return the number of specified category list which specified item of specified Volume has under its control.
     *
     * <p class="japanese">指定Volumeの指定アイテムが配下に持つ指定カテゴリのリスト件数を返却する。<br>
     *
     * <p>When it spesifies CategoryList of the uppermost layer, specify {@link ContentManager#CATEGORYLIST_ROOT_ID}
     * to {@code categoryListItemId}.
     *
     * <p class="japanese">最上位階層のCategoryListを指定する場合、{@link ContentManager#CATEGORYLIST_ROOT_ID}を
     * {@code categoryListItemId}に指定する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * <p>Use cases are shown below.
     * <ul>
     * <li>Display listing all Artist.: {@code findCategoryListItems
     * (volumeId, CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, result of findCategoryListItemNum)}</li>
     * <li>Display listing Album which is specified Artist under its control.: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.ALBUM, 1, result of findCategoryListItemNum)}</li>
     * <li>Display listing all tracks which is specified Artist under its control.: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.SONG, 1, result of findCategoryListItemNum)}</li>
     * </ul>
     *
     * <p class="japanese">このメソッドの使用例を以下に示す。
     * <ul class="japanese">
     * <li>全Artistを一覧表示する: {@code findCategoryListItems
     * (volumeId, CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, result of findCategoryListItemNum)}</li>
     * <li>特定Artist配下のAlbum一覧表示する: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.ALBUM, 1, result of findCategoryListItemNum)}</li>
     * <li>特定Artist配下の全トラック表示する: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.SONG, 1, result of findCategoryListItemNum)}</li>
     * </ul>
     *
     * @param volumeId           which has acquisition target list. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param categoryListItemId Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @param categoryKind       Category class of acquisition target list.
     *                           It is possible to set the following parameter.
     *                           <span class="japanese">(取得対象リストのカテゴリ種別。下表のパラメータを設定可能。)</span>
     *                           <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000"
     *                           style="border-collapse: collapse">
     *                           <tr><th>Valid category<span class="japanese">(指定可能カテゴリ)
     *                           </span><th>Explanation<span class="japanese">(説明)</span></th></tr>
     *                           <tr><td>{@link CategoryKind#ALBUM}</td><td>AlbumList
     *                           <span class="japanese">(アルバムリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#ARTIST}</td><td>ArtistList
     *                           <span class="japanese">(アーティストリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#GENRE}</td><td>GenreList
     *                           <span class="japanese">(ジャンルリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#PLAYLIST}</td><td>PlayList
     *                           <span class="japanese">(プレイリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#SONG}</td><td>SongList
     *                           <span class="japanese">(ソングリスト)</span></td></tr>
     *                           </table>
     * @return the number of specified categoryList.  More 0.  <span class="japanese">(指定カテゴリリストの件数。0以上。)</span>
     * @throws IllegalArgumentException When it is impossible of transition to specified CategoryKind.
     *                                  <span class="japanese">(指定CategoryKindへの遷移が不可能な場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    int findCategoryListItemNum(@NonNull StorageVolumeInfo.Id volumeId,
                                @NonNull CategoryListItem.Id categoryListItemId,
                                @CategoryKind int categoryKind);

    /**
     * Return specified category list which specified item of specified Volume has under its control
     * as many numbers as specified number from specified start position.
     *
     * <p class="japanese">指定Volumeの指定アイテムが配下に持つ指定カテゴリのリストを、指定開始位置から指定件数分だけ返却する。<br>
     *
     * <p>When specified area exceeds list area, return only area which can return.
     *
     * <p class="japanese">指定範囲がリスト範囲を超えた場合、返却可能な範囲だけを返却する。<br>
     *
     * <p>When it specifies CateoryList of the uppermost,
     * specify {@link ContentManager#CATEGORYLIST_ROOT_ID} to {@code categoryListItemId}.
     *
     * <p class="japanese">最上位階層のCategoryListを指定する場合、
     * {@link ContentManager#CATEGORYLIST_ROOT_ID}を{@code categoryListItemId}に指定する。<br>
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * <p>Use cases are shown below.
     * <ul>
     * <li>Display listing all Artist.: {@code findCategoryListItems
     * (volumeId, CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, result of findCategoryListItemNum)}</li>
     * <li>Display listing Album which is specified Artist under its control.: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.ALBUM, 1, result of findCategoryListItemNum)}</li>
     * <li>Display listing all tracks which is specified Artist under its control.: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.SONG, 1, result of findCategoryListItemNum)}</li>
     * </ul>
     *
     * <p class="japanese">このメソッドの使用例を以下に示す。
     * <ul class="japanese">
     * <li>全Artistを一覧表示する: {@code findCategoryListItems
     * (volumeId, CATEGORYLIST_ROOT_ID, CategoryKind.ARTIST, 1, result of findCategoryListItemNum)}</li>
     * <li>特定Artist配下のAlbum一覧表示する: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.ALBUM, 1, result of findCategoryListItemNum)}</li>
     * <li>特定Artist配下の全トラック表示する: {@code findCategoryListItems
     * (volumeId, categoryId of item in theArtistList, CategoryKind.SONG, 1, result of findCategoryListItemNum)}</li>
     * </ul>
     *
     * @param volumeId           which has acquisition target list. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param categoryListItemId Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @param categoryKind       Category class of acquisition target list.
     *                           It is possible to set the following parameter.
     *                           <span class="japanese">(取得対象リストのカテゴリ種別。下表のパラメータを設定可能。)</span>
     *                           <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000"
     *                           style="border-collapse: collapse">
     *                           <tr><th>Valid Category  <span class="japanese">(指定可能カテゴリ)</span>
     *                           <th>Explanation  <span class="japanese">(説明)</span></th></tr>
     *                           <tr><td>{@link CategoryKind#ALBUM}</td><td>AlbumList
     *                           <span class="japanese">(アルバムリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#ARTIST}</td><td>ArtistList
     *                           <span class="japanese">(アーティストリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#GENRE}</td><td>GenreList
     *                           <span class="japanese">(ジャンルリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#PLAYLIST}</td><td>PlayList
     *                           <span class="japanese">(プレイリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#SONG}</td><td>SongList
     *                           <span class="japanese">(ソングリスト)</span></td></tr>
     *                           </table>
     * @param startIndex         Position to start list acquisition. {@code 1 <= startIndex}.
     *                           <span class="japanese">(リストの取得を開始する位置。{@code 1 <= startIndex}。)</span>
     * @param itemNum            the number of list acquisition. {@code 0 <= itemNum}.
     *                           <span class="japanese">(リストを取得する件数。{@code 0 <= itemNum}。)</span>
     * @return CategoryList
     * @throws IllegalArgumentException When it is impossible of transition to specified CategoryKind.
     *                                  <span class="japanese">(指定CategoryKindへの遷移が不可能な場合)</span>
     * @throws IllegalArgumentException When {@code startIndex} is less than 1.
     *                                  <span class="japanese">({@code startIndex}が1未満の場合)</span>
     * @throws IllegalArgumentException When {@code itemNum} is less than 0.
     *                                  <span class="japanese">({@code itemNum}が0未満の場合)</span>
     * @throws NullPointerException     When {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     When {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @NonNull
    List<CategoryListItem> findCategoryListItems(@NonNull StorageVolumeInfo.Id volumeId,
                                                 @NonNull CategoryListItem.Id categoryListItemId,
                                                 @CategoryKind int categoryKind,
                                                 int startIndex,
                                                 int itemNum);

    /**
     * Return {@link SectionIndex} list of specified CategoryList
     * which specified item of specified Volume has under its control.
     *
     * <p class="japanese">指定Volumeの指定アイテムが配下に持つ指定カテゴリのリストの{@link SectionIndex}のリストを返却する。
     *
     * <p>It calls that initial character is common group in the list "Section",
     * and {@link SectionIndex} means Section start position.
     *
     * <p class="japanese">リストの中で先頭文字が共通のグループをSectionと呼び、{@link SectionIndex}とはSectionの開始位置を表現するものである。
     *
     * <p>These indexes ara information for <b>Alphabetical Jump</b>.
     *
     * <p class="japanese">これらのIndexは、<b>アルファベティカルジャンプ</b>を実現するための情報である。
     *
     * <p>The letter pickers consist of Numbers(123), Alphabets and Russian Alphabets as follow.
     *
     * <ul>
     * <li>Number : '123'</li>
     * <li>Alphabet : 'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O',
     * 'P','Q','R','S','T','U','V','W','X','Y','Z'</li>
     * <li>Russian Alphabet : 'А','Б','В','Г','Д','Е','Ё','Ж','З','И','Й','К','Л','М','Н','О','П',
     * 'Р','С','Т','У','Ф','Х','Ц','Ч','Ш','Щ','Ъ','Ы','Ь','Э','Ю','Я'</li>
     * </ul>
     *
     * <p class="japanese">レターピッカーは数字とアルファベットとロシア文字で構成される。
     *
     * <p>The sort order of letter pickers follows the current locale setting.
     *
     * <p class="japanese">レターピッカーのソート順は、現在のロケール設定に従う。
     *
     * <p>This returns the {@link SectionIndex} of the last requested list
     * by {@link ContentManager#findCategoryListItems findCategoryListItems}.
     *
     * <p class="japanese>本APIは、{@link ContentManager#findCategoryListItems findCategoryListItems}で
     * 最後に要求したリストの{@link SectionIndex}を返却する.
     *
     * <p>When it specifies CateoryList of the uppermost,
     * specify {@link ContentManager#CATEGORYLIST_ROOT_ID} to {@code categoryListItemId}.
     *
     * <p class="japanese">最上位階層のCategoryListを指定する場合
     * 、{@link ContentManager#CATEGORYLIST_ROOT_ID}を{@code categoryListItemId}に指定する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId           which has acquisition target list. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param categoryListItemId Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @param categoryKind       Category class of acquisition target list.
     *                           It is possible to set the following parameter.
     *                           <span class="japanese">(取得対象リストのカテゴリ種別。下表のパラメータを設定可能。)</span><br>
     *                           <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000"
     *                           style="border-collapse: collapse">
     *                           <tr><th>Valid Category <span class="japanese">(指定可能カテゴリ)</span>
     *                           <th>Explanation <span class="japanese">(説明)
     *                           </span></th></tr>
     *                           <tr><td>{@link CategoryKind#ALBUM}
     *                           </td><td>AlbumList.
     *                           <span class="japanese">(アルバムリスト)
     *                           </span></td></tr>
     *                           <tr><td>{@link CategoryKind#ARTIST}
     *                           </td><td>ArtistList.
     *                           <span class="japanese">(アーティストリスト)
     *                           </span></td></tr>
     *                           <tr><td>{@link CategoryKind#GENRE}</td><td>GenreList.
     *                           <span class="japanese">(ジャンルリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#SONG}</td><td>SongList
     *                           <span class="japanese">(ソングリスト)</span><br>
     *                           However, when {@code categoryListItemId} is AlbumListItem,
     *                           it is impossible to specify.<br>
     *                           <span class="japanese">(但し、{@code categoryListItemId}がアルバムリストアイテムの場合、指定不可)
     *                           </span></td></tr>
     *                           </table>
     * @return SectionIndex list of Specified Category. <span class="japanese">(指定カテゴリのSectionIndexリスト)</span>
     * @throws IllegalArgumentException When it is impossible for transition to specified CategoryKind.
     *                                  <span class="japanese">(指定CategoryKindへの遷移が不可能な場合)</span>
     * @throws IllegalArgumentException When it is impossible to create SectionIndex on specified CategoryKind.
     *                                  <span class="japanese">(指定CategoryKindでのSectionIndex作成が不可能な場合)</span>
     * @throws NullPointerException     When {@code volumeId} is  {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     When {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @NonNull
    List<SectionIndex> findCategoryListSectionIndexes(@NonNull StorageVolumeInfo.Id volumeId,
                                                      @NonNull CategoryListItem.Id categoryListItemId,
                                                      @CategoryKind int categoryKind);

    /**
     * Return specified CategoryListItem FilePath of specified Volume.
     *
     * <p class="japanese">指定Volumeの指定CategoryListItemのファイルパスを返却する。<br>
     *
     * <p>It regards only {@link CategoryKind#SONG} as {@link CategoryKind} of valid item.
     *
     * <p class="japanese">指定可能なアイテムの{@link CategoryKind}は{@link CategoryKind#SONG}のみとする。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId           which has acquisition target item. Not {@code null}.
     *                           <span class="japanese">(取得対象アイテムを持つVolumeのID。非{@code null}。)</span>
     * @param categoryListItemId acquisition target item ID. Not{@code null}.
     *                           <span class="japanese">(取得対象アイテムのID。非{@code null}。)</span>
     * @return FilePath.  <span class="japanese">(ファイルパス)</span>
     * @throws IllegalArgumentException when {@link CategoryKind} of specified CategoryListItem
     *                                  is except {@link CategoryKind#SONG}.
     *                                  <span class="japanese">(指定CategoryListItemの{@link CategoryKind}が
     *                                  {@link CategoryKind#SONG}以外の場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @NonNull
    String findFilePath(@NonNull StorageVolumeInfo.Id volumeId, @NonNull CategoryListItem.Id categoryListItemId);

    /**
     * Return specified file FilePath of specified Volume.
     *
     * <p class="japanese">指定Volumeの指定Fileのファイルパスを返却する。<br>
     *
     * <p>It regards only {@link FolderFileKind#FILE} as valid item {@link FolderFileKind}.
     *
     * <p class="japanese">指定可能なアイテムの{@link FolderFileKind}は{@link FolderFileKind#FILE}のみとする。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target item. Not {@code null}.
     *                             <span class="japanese">(取得対象アイテムを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId acquisition target file ID. Not{@code null}.
     *                             <span class="japanese">(取得対象ファイルのID。非{@code null}。)</span>
     * @return FilePath.  <span class="japanese">(ファイルパス)</span>
     * @throws IllegalArgumentException when {@link FolderFileKind} of specified FolderFileListItem is
     *                                  except {@link FolderFileKind#FILE}.
     *                                  <span class="japanese">(指定FolderFileListItemの{@link FolderFileKind}が
     *                                  {@link FolderFileKind#FILE}以外の場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code folderFileListItemId} is {@code null}.
     *                                  <span class="japanese">({@code folderFileListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @NonNull
    String findFilePath(@NonNull StorageVolumeInfo.Id volumeId, @NonNull FolderFileListItem.Id folderFileListItemId);

    /**
     * Return the number FolderFileList list which specified Folder of specified Volume has under its control.
     *
     * <p class="japanese">指定Volumeの指定Folderが配下に持つFolderFileListのリスト件数を返却する。<br>
     *
     * <p>When it specifies FolderFileList which ROOT folder has under its control,
     * specify {@link ContentManager#FOLDERFILELIST_ROOT_ID} to {@code categoryListItemId}.<br>
     *
     * <p class="japanese">ROOTフォルダ配下のFolderFileListを指定する場合、{@link ContentManager#FOLDERFILELIST_ROOT_ID}を
     * {@code categoryListItemId}に指定する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent Folder ID which has acquisition target list under its control.
     *                             Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親FolderのID。非{@code null}。)</span>
     * @return the number of specified FolderFileList. More 0.  <span class="japanese">(指定FolderFileListの件数。0以上。)</span>
     * @throws IllegalArgumentException when specified FolderFileListItem is not Folder.
     *                                  <span class="japanese">(指定FolderFileListItemがFolderでない場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    int findFolderFileListItemNum(@NonNull StorageVolumeInfo.Id volumeId,
                                  @NonNull FolderFileListItem.Id folderFileListItemId);

    /**
     * Return FolderFileList which specified Folder of specified Volume has under its control
     * as many numbers as specified number from specified start position.
     *
     *
     * <p class="japanese">指定Volumeの指定Folderが配下に持つFolderFileListを、指定開始位置から指定件数分だけ返却する。<br>
     *
     * <p>When specified area exceeds list area, return only area which can return.
     *
     * <p class="japanese">指定範囲がリスト範囲を超えた場合、返却可能な範囲だけを返却する。
     *
     * <p>When it specifies FolderFileList which ROOT folder has under its control,
     * specify {@link ContentManager#FOLDERFILELIST_ROOT_ID} to {@code categoryListItemId}.
     *
     * <p class="japanese">ROOTフォルダ配下のFolderFileListを指定する場合、{@link ContentManager#FOLDERFILELIST_ROOT_ID}を
     * {@code categoryListItemId}に指定する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent Folder ID which has acquisition target list under its control.
     *                             Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親FolderのID。非{@code null}。)</span>
     * @param startIndex           position to start for list acquisition. {@code 1 <= startIndex}.
     *                             <span class="japanese">(リストの取得を開始する位置。{@code 1 <= startIndex}。)</span>
     * @param itemNum              the number of list acquisition. {@code 0 <= itemNum}.
     *                             <span class="japanese">(リストを取得する件数。{@code 0 <= itemNum}。)</span>
     * @return FolderFileList.  <span class="japanese">(FolderFileList。)</span>
     * @throws IllegalArgumentException when specified FolderFileListItem is not Folder.
     *                                  <span class="japanese">(指定FolderFileListItemがFolderではない場合)</span>
     * @throws IllegalArgumentException when {@code startIndex} is less than 1.
     *                                  <span class="japanese">({@code startIndex}が1未満の場合)</span>
     * @throws IllegalArgumentException when {@code itemNum} is less than 0.
     *                                  <span class="japanese">({@code itemNum}が0未満の場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @NonNull
    List<FolderFileListItem> findFolderFileListItems(@NonNull StorageVolumeInfo.Id volumeId,
                                                     @NonNull FolderFileListItem.Id folderFileListItemId,
                                                     int startIndex, int itemNum);

    /**
     * Return {@link SectionIndex} list of FolderFileList which specified Folder of specified Volume
     * has under its control.
     *
     * <p class="japanese">指定Volumeの指定Folderが配下に持つFolderFileListの{@link SectionIndex}のリストを返却する。<br>
     *
     * <p>It calls that initial character is common group in the list "Section",
     * and {@link SectionIndex} means Section start position.
     *
     * <p class="japanese">リストの中で先頭文字が共通のグループをSectionと呼び、{@link SectionIndex}とはSectionの開始位置を表現するものである。
     *
     * <p>These indexes ara information for <b>Alphabetical Jump</b>.
     *
     * <p class="japanese">これらのIndexは、<b>アルファベティカルジャンプ</b>を実現するための情報である。
     *
     * <p>This returns the {@link SectionIndex} of the last requested list
     * by {@link ContentManager#findFolderFileListItems findFolderFileListItems}.
     *
     * <p class="japanese>本APIは、{@link ContentManager#findFolderFileListItems findFolderFileListItems}で
     * 最後に要求したリストの{@link SectionIndex}を返却する.
     *
     * <p>When it specifies FolderFileList which ROOT folder has under its control,
     * specify {@link ContentManager#FOLDERFILELIST_ROOT_ID} to {@code categoryListItemId}.
     *
     * <p class="japanese">ROOTフォルダ配下のFolderFileListを指定する場合、{@link ContentManager#FOLDERFILELIST_ROOT_ID}を
     * {@code categoryListItemId}に指定する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent Folder ID which has acquisition target list under its control.
     *                             Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親FolderのID。非{@code null}。)</span>
     * @return SectionIndex list of specified Category.
     *     <span class="japanese">(指定カテゴリのSectionIndexリスト)</span>
     * @throws IllegalArgumentException when specified FolderFileListItem is not Folder.
     *                                  <span class="japanese">(指定FolderFileListItemがFolderではない場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @NonNull
    List<SectionIndex> findFolderFileListSectionIndexes(@NonNull StorageVolumeInfo.Id volumeId,
                                                        @NonNull FolderFileListItem.Id folderFileListItemId);

    /**
     * This method prepares to search by a keyword against the specified folderfile list
     * of the specified volume.
     *
     * <p class="japanese">指定Volumeの指定フォルダファイルリストに対して、キーワードサーチする準備を実行する。
     *
     * <p>This method must be called before executing
     * {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}.
     *
     * <p class="japanese">このメソッドは、
     * {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}を実行する前に必ず呼ぶ必要がある。
     *
     * <p>When the user no longer need to search by keyword under specified conditions,
     * call {@link ContentManager#tearDownFolderFileKeywordSearch tearDownFolderFileKeywordSearch}.
     *
     * <p class="japanese">指定した条件で検索する必要がなくなったとき、
     * 必ず{@link ContentManager#tearDownFolderFileKeywordSearch tearDownFolderFileKeywordSearch}を呼ぶこと。
     *
     * <p>This method always returns {@code null} when called before Folder is not exist in database.
     *
     * <p class="japanese">DBにFolderが存在しないタイミングでコールされた場合、必ず{@code null}を返却する。
     *
     * <p>When this method returns {@code null},
     * {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}
     * always returns an empty list.
     *
     * <p class="japanese">本メソッドが{@code null}を返却したとき、
     * {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}は必ず空リストを返却する。
     *
     * <p>When it specifies FolderFileList which ROOT folder has under its control,
     * specify {@link ContentManager#FOLDERFILELIST_ROOT_ID} to {@code FolderFileListItem.Id}.
     *
     * <p class="japanese">ROOTフォルダ配下のFolderFileListを指定する場合、{@link ContentManager#FOLDERFILELIST_ROOT_ID}を
     * {@code folderFileListItemId}に指定する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @return Token to allow KeywordSearch For FolderFile.
     * @throws IllegalArgumentException when specified FolderFileListItem is not Folder.
     *                                  <span class="japanese">(指定FolderFileListItemがFolderではない場合)</span>
     * @throws NullPointerException     when {@code folderFileListItemId} is {@code null}.
     *                                  <span class="japanese">({@code folderFileListItemId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @Nullable
    FolderFileKeywordSearchToken setUpFolderFileKeywordSearch(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId);

    /**
     * This method ends Keyword Search by FolderFile list.
     *
     * <p class="japanese">フォルダファイルリストのキーワードサーチを終了する。
     *
     * <p>After executing this, {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}
     * always returns an empty list.
     *
     * <p class="japanese">本メソッドを実行後、
     * {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}は必ず空リストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param folderFileKeywordSearchToken Token to disable to search by keywords.
     * @throws NullPointerException when {@code keywordFolderFileSearchToken} is {@code null}.
     *                              <span class="japanese">({@code keywordFolderFileSearchToken}が
     *                              {@code null}の場合])</span>
     */
    @WorkerThread
    void tearDownFolderFileKeywordSearch(@NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken);

    /**
     * Return the list of items matching the specified keyword under the conditions set with one of
     * {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}.
     *
     * <p class="japanese">キーワードに合致するアイテムのリストを
     * {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}
     * で設定した条件で抽出し、返却する。
     *
     * <p>Before colling this API, be sure to call one of extract
     * {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}.
     *
     * <p class="japanese">本APIをコールする前に、必ず
     * {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}を実行すること。
     *
     * <p>Before executing {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch},
     * this method always return an empty list.
     *
     * <p class="japanese">{@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}
     * が未実行の場合、必ず空リストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param folderFileKeywordSearchToken token to allow KeywordSearch by FolderFile list.
     * @param keyword                      retrieval keyword. Not null character.
     *                                     It doesn't distinguish between capital letters and small letters.
     *                                     <span class="japanese">(検索キーワード。非空文字。大文字・小文字は区別しない。)</span>
     * @return item list which matches keyword.
     *     <span class="japanese">(keywordにマッチするアイテムのリスト)</span>
     * @throws IllegalArgumentException when specified keyword is null character.
     *                                  <span class="japanese">(指定Keywordが空文字の場合)</span>
     * @throws NullPointerException     when {@code keywordFolderFileSearchToken} is {@code null}.
     *                                  <span class="japanese">({@code keywordFolderFileSearchToken}が
     *                                  {@code null}の場合])</span>
     * @throws NullPointerException     when {@code keyword} is {@code null}.
     *                                  <span class="japanese">({@code keyword}が{@code null}の場合])</span>
     */
    @WorkerThread
    @NonNull
    List<FolderFileListItem> findFolderFileKeywordSearchList(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword);

    /**
     * Return the list of candidate characters to be entered next to the specified keyword.
     *
     * <p class="japanese">指定したキーワードの次に入力する候補となる文字の一覧を返却する。
     *
     * <p>Characters to be returned is normalized and capitalized.
     *
     * <p class="japanese">返却される文字は正規化・大文字化される。
     *
     * <p>For a character that are normalized to multiple characters, return one of the those characters.
     * For example, if the title is "aß" and "a" is specified as the keyword, "S" is returned,
     * and if "S" is specified as the keyword, "s" is returned.
     *
     * <p class="japanese">多文字に正規化される文字の場合、正規化後の文字のいずれか1文字を返却する.
     * 例えば、タイトルが"aß"で、キーワードに"a"を指定した場合、"S"を返却し、キーワードに"s"を指定した場合、"S"を返却する。
     *
     * <p>If you search by specifying a character string to which one of the returned characters is added
     * after the specified keyword,
     * {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}
     * always returns 1 or more items.
     *
     * <p class="japanese">本APIが返却した文字のどれかを指定キーワードの後ろに追加した文字列で検索した場合、
     * {@link ContentManager#findFolderFileKeywordSearchList findFolderFileKeywordSearchList}は
     * 必ず1件以上のアイテムを返却する。
     *
     * <p>Before colling this API, be sure to call
     * {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}.
     *
     * <p class="japanese">本APIをコールする前に、必ず
     * {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}を実行すること。
     *
     * <p>Before executing {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch},
     * this method always return an empty list.
     *
     * <p class="japanese">{@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}
     * が未実行の場合、必ず空リストを返却する。
     *
     * <p>If the {@code keyword} is an empty string, return the all candidate characters in the list.
     *
     * <p class="japanese">{@code keyword}が空文字列の場合、リスト内の文字からキーワード検索対象文字と
     * 一致する文字のリストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param folderFileKeywordSearchToken token to allow KeywordSearch by FolderFile list.
     * @param keyword                      retrieval keyword. Not null character.
     *                                     It doesn't distinguish between capital letters and small letters.
     *                                     <span class="japanese">(検索キーワード。非空文字。大文字・小文字は区別しない。)</span>
     * @return list of character which is entered next to the specified keyword.
     *     <span class="japanese">(keywordにマッチするアイテムのリスト)</span>
     * @throws NullPointerException when {@code keywordFolderFileSearchToken} is {@code null}.
     *                              <span class="japanese">({@code keywordFolderFileSearchToken}が
     *                              {@code null}の場合])</span>
     * @throws NullPointerException when {@code keyword} is {@code null}.
     *                              <span class="japanese">({@code keyword}が{@code null}の場合])</span>
     */
    @WorkerThread
    @NonNull
    Set<String> findFolderFileKeywordSearchCharacterCandidates(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword);

    /**
     * This method prepares to search by a keyword against all files including subfolders of
     * the specified folder of the specified volume.
     *
     * <p class="japanese">指定Volumeの指定フォルダのサブフォルダを含む全ファイルに対して、
     * キーワードサーチする準備を実行する。
     *
     * <p>This method must be called before executing
     * {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}.
     *
     * <p class="japanese">このメソッドは、
     * {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}を実行する前に必ず呼ぶ必要がある。
     *
     * <p>When the user no longer need to search by keyword under specified conditions,
     * call {@link ContentManager#tearDownAllFileKeywordSearch tearDownAllFileKeywordSearch}.
     *
     * <p class="japanese">指定した条件で検索する必要がなくなったとき、
     * 必ず{@link ContentManager#tearDownAllFileKeywordSearch tearDownAllFileKeywordSearch}を呼ぶこと。
     *
     * <p>This method always returns {@code null} when called before Folder is not exist in database.
     *
     * <p class="japanese">DBにFolderが存在しないタイミングでコールされた場合、必ず{@code null}を返却する。
     *
     * <p>When this method returns {@code null},
     * {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}
     * always returns an empty list.
     *
     * <p class="japanese">本メソッドが{@code null}を返却したとき、
     * {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}は必ず空リストを返却する。
     *
     * <p>When it specifies FolderFileList which ROOT folder has under its control,
     * specify {@link ContentManager#FOLDERFILELIST_ROOT_ID} to {@code FolderFileListItem.Id}.
     *
     * <p class="japanese">ROOTフォルダ配下のFolderFileListを指定する場合、{@link ContentManager#FOLDERFILELIST_ROOT_ID}を
     * {@code folderFileListItemId}に指定する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @return Token to allow KeywordSearch For FolderFile.
     * @throws IllegalArgumentException when specified FolderFileListItem is not Folder.
     *                                  <span class="japanese">(指定FolderFileListItemがFolderではない場合)</span>
     * @throws NullPointerException     when {@code folderFileListItemId} is {@code null}.
     *                                  <span class="japanese">({@code folderFileListItemId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @Nullable
    FolderFileKeywordSearchToken setUpAllFileKeywordSearch(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull FolderFileListItem.Id folderFileListItemId);

    /**
     * This method ends Keyword Search by all files including subfolders of the specified folder.
     *
     * <p class="japanese">指定フォルダのサブフォルダを含む全ファイルのキーワードサーチを終了する。
     *
     * <p>After executing this, {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}
     * always returns an empty list.
     *
     * <p class="japanese">本メソッドを実行後、
     * {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}は必ず空リストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param folderFileKeywordSearchToken Token to disable to search by keywords.
     * @throws NullPointerException when {@code keywordFolderFileSearchToken} is {@code null}.
     *                              <span class="japanese">({@code keywordFolderFileSearchToken}が
     *                              {@code null}の場合])</span>
     */
    @WorkerThread
    void tearDownAllFileKeywordSearch(@NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken);

    /**
     * Return the list of items matching the specified keyword under the conditions set with one of
     * {@link ContentManager#setUpFolderFileKeywordSearch setUpFolderFileKeywordSearch}.
     *
     * <p class="japanese">キーワードに合致するアイテムのリストを
     * {@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch}
     * で設定した条件で抽出し、返却する。
     *
     * <p>Before colling this API, be sure to call one of extract
     * {@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch}.
     *
     * <p class="japanese">本APIをコールする前に、必ず
     * {@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch}を実行すること。
     *
     * <p>Before executing {@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch},
     * this method always return an empty list.
     *
     * <p class="japanese">{@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch}
     * が未実行の場合、必ず空リストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param folderFileKeywordSearchToken token to allow KeywordSearch by FolderFile list.
     * @param keyword                      retrieval keyword. Not null character.
     *                                     It doesn't distinguish between capital letters and small letters.
     *                                     <span class="japanese">(検索キーワード。非空文字。大文字・小文字は区別しない。)</span>
     * @return item list which matches keyword.
     *     <span class="japanese">(keywordにマッチするアイテムのリスト)</span>
     * @throws IllegalArgumentException when specified keyword is null character.
     *                                  <span class="japanese">(指定Keywordが空文字の場合)</span>
     * @throws NullPointerException     when {@code keywordFolderFileSearchToken} is {@code null}.
     *                                  <span class="japanese">({@code keywordFolderFileSearchToken}が
     *                                  {@code null}の場合])</span>
     * @throws NullPointerException     when {@code keyword} is {@code null}.
     *                                  <span class="japanese">({@code keyword}が{@code null}の場合])</span>
     */
    @WorkerThread
    @NonNull
    List<FolderFileListItem> findAllFileKeywordSearchList(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword);

    /**
     * Return the list of candidate characters to be entered next to the specified keyword.
     *
     * <p class="japanese">指定したキーワードの次に入力する候補となる文字の一覧を返却する。
     *
     * <p>Characters to be returned is normalized and capitalized.
     *
     * <p class="japanese">返却される文字は正規化・大文字化される。
     *
     * <p>For a character that are normalized to multiple characters, return one of those characters.
     * For example, if the title is "aß" and "a" is specified as the keyword, "S" is returned,
     * and if "S" is specified as the keyword, "s" is returned.
     *
     * <p class="japanese">多文字に正規化される文字の場合、正規化後の文字のいずれか1文字を返却する.
     * 例えば、タイトルが"aß"で、キーワードに"a"を指定した場合、"S"を返却し、キーワードに"s"を指定した場合、"S"を返却する。
     *
     * <p>If you search by specifying a character string to which one of the returned characters is added
     * after the specified keyword, {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}
     * always returns 1 or more items.
     *
     * <p class="japanese">本APIが返却した文字のどれかを指定キーワードの後ろに追加した文字列で検索した場合、
     * {@link ContentManager#findAllFileKeywordSearchList findAllFileKeywordSearchList}は
     * 必ず1件以上のアイテムを返却する。
     *
     * <p>Before colling this API, be sure to call one of extract
     * {@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch}.
     *
     * <p class="japanese">本APIをコールする前に、必ず
     * {@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch}を実行すること。
     *
     * <p>Before executing {@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch},
     * this method always return an empty list.
     *
     * <p class="japanese">{@link ContentManager#setUpAllFileKeywordSearch setUpAllFileKeywordSearch}
     * が未実行の場合、必ず空リストを返却する。
     *
     * <p>If the {@code keyword} is an empty string, return the all candidate characters in the list.
     *
     * <p class="japanese">{@code keyword}が空文字列の場合、リスト内の文字からキーワード検索対象文字と
     * 一致する文字のリストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param folderFileKeywordSearchToken token to allow KeywordSearch by FolderFile list.
     * @param keyword                      retrieval keyword. Not null character.
     *                                     It doesn't distinguish between capital letters and small letters.
     *                                     <span class="japanese">(検索キーワード。非空文字。大文字・小文字は区別しない。)</span>
     * @return list of character which is entered next to the specified keyword.
     *     <span class="japanese">(keywordにマッチするアイテムのリスト)</span>
     * @throws NullPointerException when {@code keywordFolderFileSearchToken} is {@code null}.
     *                              <span class="japanese">({@code keywordFolderFileSearchToken}が
     *                              {@code null}の場合])</span>
     * @throws NullPointerException when {@code keyword} is {@code null}.
     *                              <span class="japanese">({@code keyword}が{@code null}の場合])</span>
     */
    @WorkerThread
    @NonNull
    Set<String> findAllFileKeywordSearchCharacterCandidates(
        @NonNull FolderFileKeywordSearchToken folderFileKeywordSearchToken,
        @NonNull String keyword);

    /**
     * This method prepares to search by a keyword against the specified category list
     * under the specified CategoryListItem of the specified volume.
     *
     * <p class="japanese">指定Volumeの指定CategoryListItemの下の指定カテゴリのリストに対して、
     * キーワードサーチする準備を実行する。
     *
     * <p>This method must be called before executing
     * {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}.
     *
     * <p class="japanese">このメソッドは、
     * {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}を実行する前に必ず呼ぶ必要がある。
     *
     * <p>When the user no longer need to search by keyword under specified conditions,
     * call {@link ContentManager#tearDownCategoryKeywordSearch tearDownCategoryKeywordSearch}.
     *
     * <p class="japanese">指定した条件で検索する必要がなくなったとき、
     * 必ず{@link ContentManager#tearDownCategoryKeywordSearch tearDownCategoryKeywordSearch}を呼ぶこと。
     *
     * <p>This method always returns {@code null} when called before Meta Data is not exist in database.
     *
     * <p class="japanese">DBにMetaDataが存在しないタイミングでコールされた場合、必ず{@code null}を返却する。
     *
     * <p>When this method returns {@code null},
     * {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}
     * always returns an empty list.
     *
     * <p class="japanese">本メソッドが{@code null}を返却したとき、
     * {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}は必ず空リストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId           which has acquisition target list. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param categoryListItemId Parent item ID which has acquisition target list under its control. Not {@code null}.
     *                           <span class="japanese">(取得対象リストを配下に持つ親アイテムのID。非{@code null}。)</span>
     * @param categoryKind       Category class of acquisition target list.
     *                          It is possible to set the following parameter.
     *                           <span class="japanese">(取得対象リストのカテゴリ種別。下表のパラメータを設定可能。)</span><br>
     *                           <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000"
     *                           style="border-collapse: collapse">
     *                           <tr><th>指定可能カテゴリ<th>説明</th></tr>
     *                           <tr><td>{@link CategoryKind#ALBUM}</td><td>AlbumList
     *                           <span class="japanese">(アルバムリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#ARTIST}</td><td>ArtistList
     *                           <span class="japanese">(アーティストリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#PLAYLIST}</td><td>PlayList
     *                           <span class="japanese">(プレイリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#SONG}</td><td>SongList
     *                           <span class="japanese">(ソングリスト)</span></td></tr>
     *                           <tr><td>{@link CategoryKind#GENRE}</td><td>GenreList
     *                           <span class="japanese">(ジャンルリスト)</span></td></tr>
     *                           </table>
     * @return Token to allow KeywordSearch.
     * @throws IllegalArgumentException when specified CategoryKind is except target for KeywordSearch.
     *                                  <span class="japanese">(指定CategoryKindがキーワードサーチ対象外の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @Nullable
    CategoryKeywordSearchToken setUpCategoryKeywordSearch(
        @NonNull StorageVolumeInfo.Id volumeId,
        @NonNull CategoryListItem.Id categoryListItemId,
        @CategoryKind int categoryKind);

    /**
     * This method ends Keyword Search by Category list.
     *
     * <p class="japanese">カテゴリリストのキーワードサーチを終了する。
     *
     * <p>After executing this, {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}
     * always returns an empty list.
     *
     * <p class="japanese">本メソッドを実行後、
     * {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}は必ず空リストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param categoryKeywordSearchToken Token to disable to search by keywords.
     * @throws NullPointerException when {@code keywordCategorySearchToken} is {@code null}.
     *                              <span class="japanese">({@code keywordCategorySearchToken}が
     *                              {@code null}の場合])</span>
     */
    @WorkerThread
    void tearDownCategoryKeywordSearch(@NonNull CategoryKeywordSearchToken categoryKeywordSearchToken);

    /**
     * Return the list of items matching the specified keyword under the conditions set with one of
     * {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}.
     *
     * <p class="japanese">キーワードに合致するアイテムのリストを
     * {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}
     * で設定した条件で抽出し、返却する。
     *
     * <p>Before colling this API, be sure to call one of extract
     * {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}.
     *
     * <p class="japanese">本APIをコールする前に、必ず
     * {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}を実行すること。
     *
     * <p>Before executing {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch},
     * this method always return an empty list.
     *
     * <p class="japanese">{@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}
     * が未実行の場合、必ず空リストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param categoryKeywordSearchToken token to allow KeywordSearch by Category list.
     * @param keyword                    retrieval keyword. Not null character.
     *                                   It doesn't distinguish between capital letters and small letters.
     *                                   <span class="japanese">(検索キーワード。非空文字。大文字・小文字は区別しない。)</span>
     * @return item list which matches keyword.
     *     <span class="japanese">(keywordにマッチするアイテムのリスト)</span>
     * @throws IllegalArgumentException when specified keyword is null character.
     *                                  <span class="japanese">(指定Keywordが空文字の場合)</span>
     * @throws NullPointerException     when {@code keywordCategorySearchToken} is {@code null}.
     *                                  <span class="japanese">({@code keywordCategorySearchToken}が
     *                                  {@code null}の場合])</span>
     * @throws NullPointerException     when {@code keyword} is {@code null}.
     *                                  <span class="japanese">({@code keyword}が{@code null}の場合])</span>
     */
    @WorkerThread
    @NonNull
    List<CategoryListItem> findCategoryKeywordSearchList(
        @NonNull CategoryKeywordSearchToken categoryKeywordSearchToken,
        @NonNull String keyword);

    /**
     * Return the list of candidate characters to be entered next to the specified keyword.
     *
     * <p class="japanese">指定したキーワードの次に入力する候補となる文字の一覧を返却する。
     *
     * <p>Characters to be returned is normalized and capitalized.
     *
     * <p class="japanese">返却される文字は正規化・大文字化される。
     *
     * <p>For a character that are normalized to multiple characters, return one of the those characters.
     * For example, if the title is "aß" and "a" is specified as the keyword, "S" is returned,
     * and if "S" is specified as the keyword, "s" is returned.
     *
     * <p class="japanese">多文字に正規化される文字の場合、正規化後の文字のいずれか1文字を返却する.
     * 例えば、タイトルが"aß"で、キーワードに"a"を指定した場合、"S"を返却し、キーワードに"s"を指定した場合、"S"を返却する。
     *
     * <p>If you search by specifying a character string to which one of the returned characters is added
     * after the specified keyword, {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}
     * always returns 1 or more items.
     *
     * <p class="japanese">本APIが返却した文字のどれかを指定キーワードの後ろに追加した文字列で検索した場合、
     * {@link ContentManager#findCategoryKeywordSearchList findCategoryKeywordSearchList}は
     * 必ず1件以上のアイテムを返却する。
     *
     * <p>Before colling this API, be sure to call one of extract
     * {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}.
     *
     * <p class="japanese">本APIをコールする前に、必ず
     * {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}を実行すること。
     *
     * <p>Before executing {@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch},
     * this method always return an empty list.
     *
     * <p class="japanese">{@link ContentManager#setUpCategoryKeywordSearch setUpCategoryKeywordSearch}
     * が未実行の場合、必ず空リストを返却する。
     *
     * <p>If the {@code keyword} is an empty string, return the all candidate characters in the list.
     *
     * <p class="japanese">{@code keyword}が空文字列の場合、リスト内の文字からキーワード検索対象文字と
     * 一致する文字のリストを返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param categoryKeywordSearchToken token to allow KeywordSearch by Category list.
     * @param keyword                    retrieval keyword. Not null character.
     *                                   It doesn't distinguish between capital letters and small letters.
     *                                   <span class="japanese">(検索キーワード。非空文字。大文字・小文字は区別しない。)</span>
     * @return list of character which is entered next to the specified keyword
     *     <span class="japanese">(keywordにマッチするアイテムのリスト)</span>
     * @throws NullPointerException when {@code keywordCategorySearchToken} is {@code null}.
     *                              <span class="japanese">({@code keywordCategorySearchToken}が
     *                              {@code null}の場合])</span>
     * @throws NullPointerException when {@code keyword} is {@code null}.
     *                              <span class="japanese">({@code keyword}が{@code null}の場合])</span>
     */
    @WorkerThread
    @NonNull
    Set<String> findCategoryKeywordSearchCharacterCandidates(
        @NonNull CategoryKeywordSearchToken categoryKeywordSearchToken,
        @NonNull String keyword);

    /**
     * Return current mounting Volume list.
     *
     * <p class="japanese">現在マウントしているVolumeの一覧を返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @return mouted Volume information list.
     *     <span class="japanese">(マウント済みVolume情報の一覧)</span>
     */
    @WorkerThread
    List<StorageVolumeInfo> findMountedVolumes();

    /**
     * Return specified Volume information.
     *
     * <p class="japanese">指定Volumeの情報を返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId acquisition target Volume ID. Not {@code null}.
     *                 <span class="japanese">(取得対象のVolumeID。非{@code null}。)</span>
     * @return Volume information of specified Volume.
     *     <span class="japanese">(指定VolumeのVolume情報)</span>
     * @throws NullPointerException when {@code volumeId} is {@code null}.
     *                              <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @Nullable
    StorageVolumeInfo findVolume(@NonNull StorageVolumeInfo.Id volumeId);

    /**
     * Return specified Volume mounted status.
     *
     * <p class="japanese">指定Volumeのマウント状態を返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId acquisition target Volume ID. Not {@code null}.
     *                 <span class="japanese">(取得対象のVolumeID。非{@code null}。)</span>
     * @return specified Volume mounted status. Parameter which can be returned is as below.
     *     <span class="japanese">(指定Volumeのマウント状態。返却され得るパラメータは以下の通り。)</span>
     *     <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000" style="border-collapse: collapse">
     *     <tr><th>Parameter
     *     <span class="japanese">(パラメータ)</span><th>Explanation
     *     <span class="japanese">(説明)</span></th></tr>
     *     <tr><td>{@link MountStatus#MOUNT}</td><td>In mounting
     *     <span class="japanese">(マウント中)</span></td></tr>
     *     <tr><td>{@link MountStatus#UNMOUNT}</td><td>In unmounting
     *     <span class="japanese">(アンマウント中)</span></td></tr>
     *     </table>
     * @throws NullPointerException when {@code volumeId} is {@code null}.
     *                              <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @MountStatus
    int findMountStatus(@NonNull StorageVolumeInfo.Id volumeId);

    /**
     * Return specified Volume Scan information.
     *
     * <p class="japanese">指定VolumeのScan情報を返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId acquisition target Volume ID. Not {@code null}.
     *                 <span class="japanese">(取得対象のVolumeID。非{@code null}。)</span>
     * @return specified Volume Scan information.
     *     <span class="japanese">(指定VolumeのScan情報)</span>
     * @throws NullPointerException when {@code volumeId} is {@code null}.
     *                              <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @Nullable
    ScanInfo findScanInfo(@NonNull StorageVolumeInfo.Id volumeId);

    /**
     * Return specified Content class Content information of specified Volume.
     *
     * <p class="japanese">指定Volumeの指定Content種別のContent情報を返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId    acquisition target Volume ID. Not {@code null}.
     *                    <span class="japanese">(取得対象のVolumeID。非{@code null}。)</span>
     * @param contentKind acquisition target Content class.  It is possible to specify the following parameter.
     *                    <span class="japanese">(取得対象のContent種別。以下のパラメータを指定可能。)</span>
     *                    <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000"
     *                    style="border-collapse: collapse">
     *                    <tr><th>{@link ContentKind}<th>Explanation
     *                    <span class="japanese">(説明)</span></th></tr>
     *                    <tr><td>{@link ContentKind#FOLDERFILE}</td><td>FolderFile Content
     *                    <span class="japanese">(フォルダファイルコンテンツ)</span></td></tr>
     *                    <tr><td>{@link ContentKind#METADATA}</td><td>MetaData Content
     *                    <span class="japanese">(メタデータコンテンツ)</span></td></tr>
     *                    <tr><td>{@link ContentKind#COVERART}</td><td>CoverArt Content
     *                    <span class="japanese">(カバーアートコンテンツ)</span></td></tr>
     *                    </table>
     * @return specified Volume Content information.
     *     <span class="japanese">(指定VolumeのContent情報)</span>
     * @throws NullPointerException when {@code volumeId} is {@code null}.
     *                              <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @Nullable
    ContentInfo findContentInfo(@NonNull StorageVolumeInfo.Id volumeId, @ContentKind int contentKind);

    /**
     * Return the number of all files in the specified Folder of the specified Volume.
     *
     * <p class="japanese">指定Volumeの指定Folder配下の全Fileのリストの件数を返却する。
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent Folder ID which has acquisition target list under its control.
     *                             Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親FolderのID。非{@code null}。)</span>
     * @return the number of FileList. More 0.
     *     <span class="japanese">(指定FolderFileListの件数。0以上。)</span>
     * @throws IllegalArgumentException when specified FolderFileListItem is not Folder.
     *                                  <span class="japanese">(指定FolderFileListItemがFolderではない場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    int findFileNum(@NonNull StorageVolumeInfo.Id volumeId, @NonNull FolderFileListItem.Id folderFileListItemId);

    /**
     * Return all files list in a specified folder as many numbers as specified number from specified start position.
     *
     * <p class="japanese">指定Volumeの指定Folder配下の全Fileのリストを、指定開始位置から指定件数分だけ返却する。
     *
     * <p>The order of the list to be returned is shown in the figure below.
     *
     * <p class="japanese">返却するリストの並び順を下図に示す。
     *
     * <p><img src="./doc-files/order.png"/>
     *
     * <p>It doesn't ensure this method finishes processing during constant time.
     *
     * <p class="japanese">このメソッドは定数時間で処理を終えることを<i>保証しない</i>。
     *
     * <p>This method should only be called on a worker thread.
     *
     * <p class="japanese">この関数はワーカースレッドから呼び出す必要がある。
     *
     * @param volumeId             which has acquisition target list. Not {@code null}.
     *                             <span class="japanese">(取得対象リストを持つVolumeのID。非{@code null}。)</span>
     * @param folderFileListItemId Parent Folder ID which has acquisition target list under its control.
     *                             Not {@code null}.
     *                             <span class="japanese">(取得対象リストを配下に持つ親FolderのID。非{@code null}。)</span>
     * @param startIndex           position to start for list acquisition. {@code 1 <= startIndex}.
     *                             <span class="japanese">(リストの取得を開始する位置。{@code 1 <= startIndex}。)</span>
     * @param itemNum              the number of list acquisition. {@code 0 <= itemNum}.
     *                             <span class="japanese">(リストを取得する件数。{@code 0 <= itemNum}。)</span>
     * @return FileList.
     *     <span class="japanese">(FileList。)</span>
     * @throws IllegalArgumentException when specified FolderFileListItem is not Folder.
     *                                  <span class="japanese">(指定FolderFileListItemがFolderではない場合)</span>
     * @throws IllegalArgumentException when {@code startIndex} is less than 1.
     *                                  <span class="japanese">({@code startIndex}が1未満の場合)</span>
     * @throws IllegalArgumentException when {@code itemNum} is less than 0.
     *                                  <span class="japanese">({@code itemNum}が0未満の場合)</span>
     * @throws NullPointerException     when {@code volumeId} is {@code null}.
     *                                  <span class="japanese">({@code volumeId}が{@code null}の場合)</span>
     * @throws NullPointerException     when {@code categoryListItemId} is {@code null}.
     *                                  <span class="japanese">({@code categoryListItemId}が{@code null}の場合)</span>
     */
    @WorkerThread
    @NonNull
    List<FolderFileListItem> findFileList(@NonNull StorageVolumeInfo.Id volumeId,
                                          @NonNull FolderFileListItem.Id folderFileListItemId,
                                          int startIndex,
                                          int itemNum);

    /**
     * Set locale.
     *
     * <p>Use this when changing the language setting after startup.
     *
     * <p>After calling this API, notyfy by {@link ContentListener#onContentUpdated onContentUpdated}
     * that the contents of the Folder/File and MetaData have been changed.
     *
     * <p class="japanese">本APIコール後、{@link ContentListener#onContentUpdated onContentUpdated}にて
     * Folder/FileとMetaDataのコンテンツが更新されたことを通知する。
     *
     * @param locale locale
     */
    void setLocale(@NonNull Locale locale);

    /**
     * Interface definition for a callback to be invoked when the mount status of a volume is changed.
     *
     * <p class="japanese">Volumeのマウント状態が変更されたときに呼び出されるコールバックのインタフェース定義。
     */
    interface MountListener {
        /**
         * Notify that specified Volume mounted.
         *
         * <p class="japanese">指定Volumeがマウントしたことを通知する。
         *
         * @param volumeInfo mounted Volume information. Not {@code null}.
         *                   <span class="japanese">(マウントVolumeの情報。非{@code null}。)</span>
         */
        void onMounted(@NonNull StorageVolumeInfo volumeInfo);

        /**
         * Notify that specified Volume unmounted.
         *
         * <p class="japanese">指定Volumeがアンマウントしたことを通知する。
         *
         * @param volumeId unmounted Volume ID. Not {@code null}.
         *                 <span class="japanese">(アンマウントVolumeのID。非{@code null}。)</span>
         */
        void onUnmounted(@NonNull StorageVolumeInfo.Id volumeId);
    }

    /**
     * Interface definition for a callback to be invoked when the scan status of a volume is changed.
     *
     * <p class="japanese">VolumeのScan状態が変更されたときに呼び出されるコールバックのインタフェース定義。
     */
    interface ScanListener {
        /**
         * Notify that specified Volume Scan information was updated.
         *
         * <p class="japanese">指定VolumeのScan情報が更新されたことを通知する。
         *
         * @param volumeId which Scan information was updated. Not {@code null}.
         *                 <span class="japanese">(Scan情報が更新されたVolumeのID。非{@code null}。)</span>
         * @param scanInfo after update.
         *                 <span class="japanese">(更新後のScan情報。)</span>
         */
        void onScanInfoUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ScanInfo scanInfo);
    }

    /**
     * Interface definition for a callback to be invoked when the content registration status of a Volume is changed.
     *
     * <p class="japanese">Volumeのコンテンツ登録状況が変更されたときに呼び出されるコールバックのインタフェース定義。
     */
    interface ContentListener {
        /**
         * This notification notifies when specified Volume mounted and scanned content is updated.
         *
         * <p class="japanese">本通知は、指定Volumeのマウント時およびスキャン済みのContentが更新された時に通知する。<br>
         *
         * <p>The following behavior is expected when it is notified with {@code isExistDiscoveredContent=true}.
         * <ul>
         * <li>When it is {@code ConetentInfo#getContentKind()==FOLDERFILE},
         * it is imagined that all FolderFileList is discarded and reacqired. </li>
         * <li>When it is {@code ConetentInfo#getContentKind()==METADATA or COVERART},
         * it is imagined that all CategoryList and KeywordSearchList are discarded and recquired. </li>
         * </ul>
         *
         * <p class="japanese">{@code isExistDiscoveredContent=true}で通知された際、以下の動作を期待する。
         * <ul class="japanese">
         * <li>{@code ConetentInfo#getContentKind()==FOLDERFILE}のとき、全てのFolderFileListを破棄し再取得することを想定する。</li>
         * <li>{@code ConetentInfo#getContentKind()==METADATAまたはCOVERART}のとき、
         * 全てのCategoryListおよびKeywordSearchListを破棄し再取得することを想定する。</li>
         * </ul>
         *
         * <p>{@link ContentInfo#isExistScannedContent() isExistScannedContent()} and
         * {@link ContentInfo#isExistUnScannedContent() isExistUnScannedContent()} sometimes change from
         * {@code true} to {@code false}, or from {@code false} to {@code true} in scanning.
         *
         * <p class="japanese">{@link ContentInfo#isExistScannedContent() isExistScannedContent()}と
         * {@link ContentInfo#isExistUnScannedContent() isExistUnScannedContent()}は、
         * スキャン中に{@code true}から{@code false}または{@code false}から{@code true}へ変化することがある。
         *
         * <p>It is shown below by a combination of {@link ContentInfo#isExistScannedContent() isExistScannedContent()}
         * and {@link ContentInfo#isExistUnScannedContent() isExistUnScannedContent()}.
         *
         * <p class="japanese">{@link ContentInfo#isExistScannedContent() isExistScannedContent()}と
         * {@link ContentInfo#isExistUnScannedContent() isExistUnScannedContent()}の組み合わせで、下表の状態を表現する。
         * <table border="1" cellspacing="0" cellpadding="5" bordercolor="#000000" style="border-collapse: collapse">
         * <tr><th>Content class  (コンテンツ種別)</th></th><th>isExistHiddenContent</th>
         * <th>isExistDiscoveredContent</th><th>Explanation  (説明)</th></tr>
         * <tr><td>{@link ContentKind#FOLDERFILE}</td><td>{@code true}</td><td>{@code true}</td>
         * <td>It can acquire FolderFileList however there is a possibility
         * that acquirable FolderFile increased or decreases. <br>
         * <span class="japanese">(FolderFileListの取得が可能だが、取得可能なFolderFileが増減する可能性がある。</span></td></tr>
         * <tr><td>{@link ContentKind#FOLDERFILE}</td><td>{@code true}</td><td>{@code false}</td>
         * <td>It is impossible to acquire FolderFileList however there is a possibility to be acquirable. <br>
         * <span class="japanese">(FolderFileListの取得は不可能だが、取得可能になる可能性がある。)</span></td></tr>
         * <tr><td>{@link ContentKind#FOLDERFILE}</td><td>{@code false}</td><td>{@code true}</td>
         * <td>It is possible to acquire FolderFileList and acquirable FolderFile does not increase or decrease. <br>
         * <span class="japanese">(FolderFileListの取得が可能であり、取得可能なFolderFileが増減しない。)</span></td></tr>
         * <tr><td>{@link ContentKind#FOLDERFILE}</td><td>{@code false}</td><td>{@code false}</td>
         * <td>There is no reproducible content for specified Volume
         * and it is impossible to acquire FolderFileList. <br>
         * <span class="japanese">(指定Volumeに再生可能なコンテンツがなく、FolderFileListの取得が不可能である。)</span></td></tr>
         * <tr><td>{@link ContentKind#METADATA}</td><td>{@code true}</td><td>{@code true}</td>
         * <td>It it possible to acquire CategoryList and KeywordSearchList
         * however there is a possibility acquirable items increase or decrease. <br>
         * <span class="japanese">(CategoryListおよびKeywordSearchListの取得が可能だが、取得可能なアイテムが増減する可能性がある。)</span></td></tr>
         * <tr><td>{@link ContentKind#METADATA}</td><td>{@code true}</td><td>{@code false}</td>
         * <td>It is impossible to acquire CategoryList and KeywordSearchList
         * however there is a possibility to be acquirable. <br>
         * <span class="japanese">(CategoryListおよびKeywordSearchListの取得は不可能だが、取得可能になる可能性がある。)</span></td></tr>
         * <tr><td>{@link ContentKind#METADATA}</td><td>{@code false}</td><td>{@code true}</td>
         * <td>It is possible to acquire CategoryList and KeywordSearchList
         * and acquirable items don't increase or decrease. <br>
         * <span class="japanese">(CategoryListおよびKeywordSearchListの取得が可能であり、取得可能なアイテムが増減しない。)</span></td></tr>
         * <tr><td>{@link ContentKind#METADATA}</td><td>{@code false}</td><td>{@code false}</td>
         * <td>There is no displayable MrtaDataContent for specified Volume,
         * and it is impossible to acquire CategoryList and KeywordSearchList. <br>
         * <span class="japanese">(指定Volumeに表示可能なMetaDataContentがなく、
         * CategoryListおよびKeywordSearchListの取得が不可能である。)</span></td></tr>
         * <tr><td>{@link ContentKind#COVERART}</td><td>{@code true}</td><td>{@code true}</td>
         * <td>It is possible to acquire CoverArt however there is a possibility acquirable CoverArt increases
         * or decreases. <br>
         * <span class="japanese">(CoverArtの取得が可能だが、取得可能なCoverArtが増減する可能性がある。)</span></td></tr>
         * <tr><td>{@link ContentKind#COVERART}</td><td>{@code true}</td><td>{@code false}</td>
         * <td>It is impossible to acquire CoverArt however there is a possibility to be acquirable. <br>
         * <span class="japanese">(CoverArtの取得は不可能だが、取得可能になる可能性がある。)</span></td></tr>
         * <tr><td>{@link ContentKind#COVERART}</td><td>{@code false}</td><td>{@code true}</td>
         * <td>It is possible to acquire CoverArt and acquirable CoverArt doesn't increase or decrease. <br>
         * <span class="japanese">(CoverArtの取得が可能であり、取得可能なCoverArtが増減しない。)</span></td></tr>
         * <tr><td>{@link ContentKind#COVERART}</td><td>{@code false}</td><td>{@code false}</td>
         * <td>There is no displayable CoverArt for specified Volume and it is impossible to acquire CoverArt. <br>
         * <span class="japanese">(指定Volumeに表示可能なCoverArtがなく、CoverArtの取得が不可能である。)</span></td></tr>
         * </table>
         *
         * @param volumeId    which Content has change. Not {@code null}.
         *                    <span class="japanese">(Contentに変化があったVolumeのID。非{@code null}。)</span>
         * @param contentInfo Content information.
         *                    <span class="japanese">(コンテンツ情報。)</span>
         */
        void onContentUpdated(@NonNull StorageVolumeInfo.Id volumeId, @NonNull ContentInfo contentInfo);
    }
}
