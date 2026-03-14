/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import android.content.Context;
import androidx.test.InstrumentationRegistry;
import androidx.test.runner.AndroidJUnit4;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.lib.custommediascanner.CoverArtScanConfig;

import org.hamcrest.Matchers;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.nullValue;
import static org.junit.Assert.assertThat;
import static java.lang.Thread.sleep;

@SuppressWarnings({"SpellCheckingInspection", "ConstantConditions"})
@RunWith(AndroidJUnit4.class)
public class IntegrationCategoryKeywordSearchTest {
    private final KeywordSearchTestUtil mKeywordSearchTestUtil;
    private final CategoryListItem.Id mCategoryListItemId;
    private ContentManagerImpl  mContentManager;
    private final Context mContext = InstrumentationRegistry.getTargetContext();
    private final Locale mLocale = new Locale("en", "US");
    private final String DEFAULT_VOLUME_ID = "VOLUME1";
    private final String DEFAULT_KEYWORD = "ABC DEF GHI";
    private final StorageVolumeInfo.Id mStorageVolumeId = new StorageVolumeInfo.Id(DEFAULT_VOLUME_ID);

    public IntegrationCategoryKeywordSearchTest() {
        mKeywordSearchTestUtil = new KeywordSearchTestUtil();
        mCategoryListItemId = new CategoryListItem.Id();
    }

    // 事前処理
    @Before
    public void setUp() {
        // ContentManager生成
        mContentManager = new ContentManagerImpl();
        ContentManagerTestUtil.setDatabaseFactory(mContentManager, mContext, mLocale);
        ContentManagerTestUtil.setMediaContentDatabaseFactory(mContentManager, mContext, mLocale);
        mContentManager.start(mContext, mLocale);

        // Volume1追加
        String DEFAULT_VOLUME_NAME = "volume1";
        String DEFAULT_VOLUME_PATH = "/Storage/Volume1";
        mKeywordSearchTestUtil.executeScan(mContentManager, DEFAULT_VOLUME_ID, DEFAULT_VOLUME_NAME, DEFAULT_VOLUME_PATH);
    }

    // 事後処理
    @After
    public void tearDown() {
        mContentManager.stop();
    }

    ///////////////////////////////////////////
    // テスト：リスト取得-正常系-対象カテゴリ
    ///////////////////////////////////////////
    // プレイリスト
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_001() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "playlist_m3u8_absolute_path");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("playlist_m3u8_absolute_path")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // アーティスト
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_002() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList( categoryKeywordSearchToken, "Artist1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("Artist1")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // トラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_003() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    @Test
    public void findCategoryKeywordSearchList_AllOnMemory_001() {

        CategoryKeywordSearchToken playlistToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        CategoryKeywordSearchToken artistToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        CategoryKeywordSearchToken trackToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        CategoryKeywordSearchToken albumToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);

        List<CategoryListItem> playlists = mContentManager.findCategoryKeywordSearchList(playlistToken, "playlist_m3u8_absolute_path");
        // 試験規格確認用リスト
        List<Long> playlistIds = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));
        // 結果確認
        assertThat(playlists.get(0).getTitle(), is(equalTo("playlist_m3u8_absolute_path")));
        assertThat(playlists.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(playlists.get(0).getId().getIds(), is(equalTo(playlistIds)));

        List<CategoryListItem> artists = mContentManager.findCategoryKeywordSearchList(artistToken, "Artist1");
        // 試験規格確認用リスト
        List<Long> artistIds = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));
        // 結果確認
        assertThat(artists.get(0).getTitle(), is(equalTo("Artist1")));
        assertThat(artists.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(artists.get(0).getId().getIds(), is(equalTo(artistIds)));

        List<CategoryListItem> tracks = mContentManager.findCategoryKeywordSearchList(trackToken, "ABC DEF GHI");
        // 試験規格確認用リスト
        List<Long> trackIds = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));
        // 結果確認
        assertThat(tracks.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(tracks.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(tracks.get(0).getId().getIds(), is(equalTo(trackIds)));

        List<CategoryListItem> albums = mContentManager.findCategoryKeywordSearchList(albumToken, "Album2");
        // 試験規格確認用リスト
        List<Long> albumIds = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));
        // 結果確認
        assertThat(albums.get(0).getTitle(), is(equalTo("Album2")));
        assertThat(albums.get(0).getCoverArtPath(), is(equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/VOLUME1/00000003.jpg")));
        assertThat(albums.get(0).getId().getIds(), is(equalTo(albumIds)));

        mContentManager.tearDownCategoryKeywordSearch(artistToken);
        mContentManager.tearDownCategoryKeywordSearch(trackToken);
        mContentManager.tearDownCategoryKeywordSearch(albumToken);

        mContentManager.removeVolume(DEFAULT_VOLUME_ID);
        List<CategoryListItem> nulls = mContentManager.findCategoryKeywordSearchList(playlistToken, "playlist_m3u8_absolute_path");
        assertThat(nulls, is(Collections.<CategoryListItem>emptyList()));

        mContentManager.tearDownCategoryKeywordSearch(playlistToken);
    }

    // アルバム配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_004() {

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AND and ＡＮＤ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 6L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("AND and ＡＮＤ")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // アーティスト配下のアルバム配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_005() {

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST, 4, CategoryKind.ALBUM);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "OR or ＯＲ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 4L, 7L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("OR or ＯＲ")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // アーティスト配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_006() {

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 9L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // ジャンル配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_007() {

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.GENRE);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 9L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // プレイリスト配下のトラック
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_008() {

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.PLAYLIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 9L, 9L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // アルバム
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_009() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("Album2")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/VOLUME1/00000003.jpg")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // アーティスト配下のアルバム
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_010() {

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.ARTIST);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(3L, 3L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("Album2")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/VOLUME1/00000003.jpg")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // ジャンル
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_011() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Genre2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(2L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("Genre2")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    /////////////////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-大文字/小文字の区別
    /////////////////////////////////////////////////////////////
    // 大文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_LargeSmall_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "LARGESMALL");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("LARGEsmall"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 大文字/小文字の区別-小文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_LargeSmall_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "largesmall");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("LARGEsmall"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    /////////////////////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-スペース(全角/半角)区別
    /////////////////////////////////////////////////////////////////
    // スペース(全角/半角)区別で一致-スペース(半角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE1 SPACE1 SPACE1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("SPACE1 SPACE1 SPACE1"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // スペース(全角/半角)区別で一致-スペース(全角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE2　SPACE2　SPACE2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("SPACE2　SPACE2　SPACE2"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // スペース(全角/半角)区別で一致-スペース(半角/全角)が混在する単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE3 SPACE3　SPACE3");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("SPACE3 SPACE3　SPACE3"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // スペース(全角/半角)区別で一致-スペースが連続する単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE4 　SPACE4");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("SPACE4 　SPACE4"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // スペース(全角/半角)区別で一致-半角スペース指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_005() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, " ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "ABC DEF GHI",
                "AND and ＡＮＤ",
                "Duplication Duplication",
                "JKL MNO",
                "JKL MNO JKL",
                "OR or ＯＲ",
                "SPACE1 SPACE1 SPACE1",
                "SPACE3 SPACE3　SPACE3",
                "SPACE4 　SPACE4"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // スペース(全角/半角)区別で一致-全角スペース指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_006() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "　");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "SPACE2　SPACE2　SPACE2",
                "SPACE3 SPACE3　SPACE3",
                "SPACE4 　SPACE4"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // スペース(全角/半角)区別で不一致-スペース(半角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_007() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE2 SPACE2 SPACE2");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // スペース(全角/半角)区別で不一致-スペース(全角)で囲まれた単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_008() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE1　SPACE1　SPACE1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // スペース(全角/半角)区別で不一致-スペース(半角/全角)が混在する単語を指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_Space_009() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE3　SPACE3 SPACE3");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    //////////////////////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-キーワードに予約語を含む
    //////////////////////////////////////////////////////////////////
    // and
    @Test
    public void findCategoryKeywordSearchList_SearchTest_ReservedWord_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AND and ＡＮＤ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("AND and ＡＮＤ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // or
    @Test
    public void findCategoryKeywordSearchList_SearchTest_ReservedWord_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "OR or ＯＲ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("OR or ＯＲ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    ////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-文字数
    ////////////////////////////////////////////////
    // 1文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordNum_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "J");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "JKL",
                "JKL MNO",
                "JKL MNO JKL",
                "JKL1",
                "JKL2"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 51文字指定(100Byteオーバー)
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordNum_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList(
                "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        ));

        // 結果確認
        assertThat(actualNames, is(equalTo(Collections.<String>emptyList())));
    }

    // 50文字指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordNum_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList(
                "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA"
        ));
        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    ////////////////////////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-キーワードにメタ文字を含む
    ////////////////////////////////////////////////////////////////////
    // 位置の指定
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "$¥A¥Z¥z¥B¥b");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("^$¥A¥Z¥z¥B¥b"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 任意の文字と繰り返し
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, ".*+?{n}{n,}{n,m}");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList(".*+?{n}{n,}{n,m}"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 文字クラス
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 定義済みの文字クラス
    @Test
    public void findCategoryKeywordSearchList_SearchTest_MetaWord_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "\\d¥D¥w¥W¥s¥S");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("\\d¥D¥w¥W¥s¥S"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    ////////////////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-文字種別（日本語）
    ////////////////////////////////////////////////////////////
    // ひらがな
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "あいうえお");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("あいうえお"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ(全角)
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "アイウエオ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("アイウエオ", "ｱｲｳｴｵ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ(半角)
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ｱｲｳｴｵ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("アイウエオ", "ｱｲｳｴｵ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 漢字
    @Test
    public void findCategoryKeywordSearchList_SearchTest_WordType_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "漢字");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("漢字"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    ///////////////////////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-keywordを含むデータの検索
    ///////////////////////////////////////////////////////////////////
    // 完全一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_025() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 先頭の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_026() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]", "ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 先頭の単語の頭文字一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_027() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AB");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]", "ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 先頭の単語の部分一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_028() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "BC");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("[abc][0-9a-zA-Z][^abc][a-c[x-z]][a-c&&[b-e]]", "ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 中間の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_029() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "DEF");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 中間の単語の頭文字一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_030() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "DE");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 中間の単語の部分一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_031() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "EF");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 末尾の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_032() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 末尾の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_033() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "GH");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // 末尾の単語の完全一致
    @Test
    public void findCategoryKeywordSearchList_SearchTest_034() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "HI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ABC DEF GHI"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    ////////////////////////////////////////////////////////////////////
    // テスト：リスト取得-正常系-サーチ条件-正規化したデータの一致判定
    ////////////////////////////////////////////////////////////////////
    // ラテン文字1補助-小文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "mnnop");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字1補助-小文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "mnñop");

        Set<String> chars = mContentManager.findCategoryKeywordSearchCharacterCandidates(categoryKeywordSearchToken, "n");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("mnñop", "MNÑOP"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
        assertThat(chars.contains("Ñ"), Matchers.is(true));
    }
    // ラテン文字1補助-小文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "mññop");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字1補助-大文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MNNOP");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字1補助-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_005() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MNÑOP");
        Set<String> chars = mContentManager.findCategoryKeywordSearchCharacterCandidates(categoryKeywordSearchToken, "N");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("mnñop", "MNÑOP"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
        assertThat(chars.contains("Ñ"), Matchers.is(true));
    }
    // ラテン文字1補助-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeLatin_006() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MÑÑOP");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // キリル文字-小文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "еежзии");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // キリル文字-小文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "еёжзий");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // キリル文字-小文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ёёжзий");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // キリル文字-大文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ЕЕЖЗИИ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = Collections.emptyList();

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // キリル文字-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_005() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ЕЁЖЗИЙ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // キリル文字-大文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeCyrillic_006() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ЁЁЖЗИЙ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("еёжзий", "ЕЁЖЗИЙ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字拡張Ｂ-小文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "aouaou");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字拡張Ｂ-小文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "äöüaou");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字拡張Ｂ-小文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "äöüäöü");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字拡張Ｂ-大文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AOUAOU");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字拡張Ｂ-大文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_005() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÄÖÜAOU");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // ラテン文字拡張Ｂ-大文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeUmlaut_006() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÄÖÜÄÖÜ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("äöüaou", "ÄÖÜAOU"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ-濁音①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "カキクケコ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ-濁音②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ガギグゲゴ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ-濁音③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ｶｷｸｹｺ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ-濁音④
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ｶﾞｷﾞｸﾞｹﾞｺﾞ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("ガギグゲゴ", "カキクケコ", "ｶﾞｷﾞｸﾞｹﾞｺﾞ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ-半濁音①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_005() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ハヒフヘホ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("パピプペポ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // カタカナ-半濁音②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeKatakana_006() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "パピプペポ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("パピプペポ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // Normalizerで正規化されない文字①
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AaOossSSLl");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("AaOossSSLl", "ÆæØøßẞŁł"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // Normalizerで正規化されない文字②
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_002() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÆæØøßẞŁł");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList("AaOossSSLl", "ÆæØøßẞŁł"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    // Normalizerで正規化されない文字③
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_003() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "DThdth");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 結果確認
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // Normalizerで正規化されない文字④
    @Test
    public void findCategoryKeywordSearchList_SearchTest_NormalizeSpecial_004() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ÐÞðþ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Collections.singletonList("ÐÞðþ"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }
    /////////////////////////////////////////////////
    // テスト：リスト取得-正常系-検索データのソート
    /////////////////////////////////////////////////
    @Test
    public void findCategoryKeywordSearchList_Sort_001() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "JKL");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>(Arrays.asList(
                "JKL",
                "JKL MNO",
                "JKL MNO JKL",
                "JKL1",
                "JKL2"));

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    /////////////////////////////////////////////////
    // テスト：リスト取得-正常系-最大リスト件数
    /////////////////////////////////////////////////
    @Test
    public void findCategoryKeywordSearchList_Max() {
        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "MaxListNum");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<String> actualNames = mKeywordSearchTestUtil.createCategoryTitles( items );
        List<String> names = new ArrayList<>();
        for (int i=0; i<KeywordSearchUtility.MAX_KEYWORD_SEARCH_NUM; i++) {
            names.add("MaxListNum" + String.format("%03d", i));
        }

        // 結果確認
        assertThat(actualNames, is(equalTo(names)));
    }

    ///////////////////////////////////////////////////
    // テスト：リスト取得-正常系-複数Volumeマウント時
    ///////////////////////////////////////////////////
    // Volume1指定
    @Test
    public void findCategoryKeywordSearchList_MultiVolume1() {

        // volume2生成
        mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // Volume2指定
    @Test
    public void findCategoryKeywordSearchList_MultiVolume2() {

        // volume2生成
        mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(storageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF GHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(9L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("ABC DEF GHI")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    ///////////////////////////////////////////////
    // テスト：リスト取得-正常系-スキャン中の取得
    ///////////////////////////////////////////////
    // FolderFileScan中
    @Test(expected = NullPointerException.class)
    public void findCategoryKeywordSearchList_ScanProgress_001() throws Exception {

        // 待機オブジェクト生成
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new SubscriberTestUtil()
                .mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe(mContentManager);

        // volume2生成（スキャン処理を遅延させるため、別スレッドで実行）
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
            }
        }).start();
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // FolderFileScan開始まで待機
        folderFileScanWait.await();
        folderFileContentAvailableWait.await();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(storageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);
    }

    // MetaDataスキャン中
    @Test(expected = NullPointerException.class)
    public void findCategoryKeywordSearchList_ScanProgress_002() throws Exception {

        // 待機オブジェクト生成
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new SubscriberTestUtil()
                .mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe(mContentManager);

        // volume2生成（スキャン処理を遅延させるため、別スレッドで実行）
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
            }
        }).start();
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // MetaDataScan開始まで待機
        folderFileScanWait.await();
        metaDataScanWait.await();
        metaDataContentAvailableWait.await();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(storageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);
    }

    // CoverArtScan中
    @Test
    public void findCategoryKeywordSearchList_ScanProgress_003() throws Exception {
        if (!CoverArtScanConfig.IS_COVERART_SCAN_VALID) {
            return;
        }
        // 待機オブジェクト生成
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new SubscriberTestUtil()
                .mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe(mContentManager);

        // volume2生成（スキャン処理を遅延させるため、別スレッドで実行）
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
            }
        }).start();
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // CoverArtScan開始まで待機
        folderFileScanWait.await();
        metaDataScanWait.await();
        coverArtScanWait.await();
        coverArtContentAvailableWait.await();

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(storageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("Album1")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    // スキャン完了
    @Test
    public void findCategoryKeywordSearchList_ScanProgress_004() throws Exception {

        // 待機オブジェクト生成
        CountDownLatch mountCounter = new CountDownLatch(1);
        CountDownLatch unmountCounter = new CountDownLatch(1);
        CountDownLatch initContentCounter = new CountDownLatch(3);
        CountDownLatch folderFileScanWait = new CountDownLatch(1);
        CountDownLatch folderFileContentAvailableWait = new CountDownLatch(1);
        CountDownLatch folderFileContentWait = new CountDownLatch(1);
        CountDownLatch metaDataScanWait = new CountDownLatch(1);
        CountDownLatch metaDataContentAvailableWait = new CountDownLatch(1);
        CountDownLatch metaDataContentWait = new CountDownLatch(1);
        CountDownLatch coverArtScanWait = new CountDownLatch(1);
        CountDownLatch coverArtContentAvailableWait = new CountDownLatch(1);
        CountDownLatch coverArtContentWait = new CountDownLatch(1);
        CountDownLatch scanCompleteWait = new CountDownLatch(1);
        new SubscriberTestUtil()
                .mountWait(mountCounter)
                .unmountWait(unmountCounter)
                .initContentWait(initContentCounter)
                .folderFileScanWait(folderFileScanWait)
                .folderFileContentAvailableWait(folderFileContentAvailableWait)
                .folderFileContentAllWait(folderFileContentWait)
                .metaDataScanWait(metaDataScanWait)
                .metaDataContentAvailableWait(metaDataContentAvailableWait)
                .metaDataContentWait(metaDataContentWait)
                .coverArtScanWait(coverArtScanWait)
                .coverArtContentAvailableWait(coverArtContentAvailableWait)
                .coverArtContentWait(coverArtContentWait)
                .scanCompleteWait(scanCompleteWait)
                .subscribe(mContentManager);

        // volume2生成（スキャン処理を遅延させるため、別スレッドで実行）
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Scan状態初期化
                    mContentManager.updateScanStatus("VOLUME2", ScanStatus.UNEXECUTE);
                    sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                mKeywordSearchTestUtil.executeScan(mContentManager, "VOLUME2", "volume2", "/Storage/Volume2");
            }
        }).start();
        StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id("VOLUME2");

        // スキャン完了まで待機
        folderFileScanWait.await();
        metaDataScanWait.await();
        coverArtScanWait.await();
        coverArtContentAvailableWait.await();
        scanCompleteWait.await();
        sleep(200);

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(storageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        assertThat(items.get(0).getTitle(), is(equalTo("Album1")));
        assertThat(items.get(0).getCoverArtPath(), is(equalTo("/data/user/0/com.mitsubishielectric.ahu.appservice.lib.custommediascanner.test/files/AlbumCoverArt/VOLUME2/00000001.jpg")));
        assertThat(items.get(0).getId().getIds(), is(equalTo(ids)));
    }

    //////////////////////////////
    // テスト：リスト取得-異常系
    //////////////////////////////
    // 不明
    @Test
    public void findCategoryKeywordSearchList_Error_001() {
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.UNKNOWN);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, DEFAULT_KEYWORD);
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // 作曲者
    @Test
    public void findCategoryKeywordSearchList_Error_002() {
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.COMPOSER);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, DEFAULT_KEYWORD);
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // デバイスがnull
    @SuppressWarnings("ConstantConditions")
    @Test(expected=NullPointerException.class)
    public void findCategoryKeywordSearchList_Error_003() {
        @SuppressWarnings("unused") StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("");
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(null, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, DEFAULT_KEYWORD);
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // デバイス未指定
    @Test
    public void findCategoryKeywordSearchList_Error_004() {
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("");
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(unknownStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        assertThat(categoryKeywordSearchToken, is(nullValue()));
    }
    // 不正なデバイスを指定
    @Test
    public void findCategoryKeywordSearchList_Error_005() {
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("VOLUME3");
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(unknownStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        assertThat(categoryKeywordSearchToken, is(nullValue()));
    }
    // デバイスがアンマウント
    @Test
    public void findCategoryKeywordSearchList_Error_006() {
        mContentManager.removeVolume(DEFAULT_VOLUME_ID);
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        assertThat(categoryKeywordSearchToken, is(nullValue()));
    }
    // keywordがnull
    @SuppressWarnings("ConstantConditions")
    @Test(expected=NullPointerException.class)
    public void findCategoryKeywordSearchList_Error_007() {
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, null);
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // keyword0文字
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryKeywordSearchList_Error_008() {
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "");
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    // categoryListItemIdがnull
    @SuppressWarnings("ConstantConditions")
    @Test(expected=NullPointerException.class)
    public void findCategoryKeywordSearchList_Error_009() {
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, null, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "");
        assertThat(items, is(equalTo(Collections.<CategoryListItem>emptyList())));
    }
    ////////////////////////////////////
    // テスト：ファイルパス取得-正常系
    ////////////////////////////////////
    @Test
    public void findFilePath_Track_001() {
        // 試験データ準備
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "ABC DEF JHI");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        for (CategoryListItem item : items) {
            // テスト実行
            String filePath = mContentManager.findFilePath(mStorageVolumeId, item.getId());

            // 結果確認
            assertThat(filePath, is(equalTo("/Folder1/Folder1-2/File1-2-3.mp3")));
        }
    }

    ////////////////////////////////////
    // テスト：ファイルパス取得-異常系
    ////////////////////////////////////
    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_Error_001() {
        // 試験データ準備
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Artist1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        for (CategoryListItem item : items) {
            // テスト実行
            String filePath = mContentManager.findFilePath(mStorageVolumeId, item.getId());

            // 結果確認
            assertThat(filePath, is(equalTo("")));
        }
    }
    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_Error_002() {
        // 試験データ準備
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "playlist_m3u8_absolute_path");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        for (CategoryListItem item : items) {
            // テスト実行
            String filePath = mContentManager.findFilePath(mStorageVolumeId, item.getId());

            // 結果確認
            assertThat(filePath, is(equalTo("")));
        }
    }
    @Test(expected = IllegalArgumentException.class)
    public void findFilePath_Error_003() {
        // 試験データ準備
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "Album1");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        for (CategoryListItem item : items) {
            // テスト実行
            String filePath = mContentManager.findFilePath(mStorageVolumeId, item.getId());

            // 結果確認
            assertThat(filePath, is(equalTo("")));
        }
    }

    // アーティスト先頭The抜き対応試験1
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_ArtistFirstArticle1() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "The");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        @SuppressWarnings("unused") List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        List<MetaDataContent> sortResponse = new ArrayList<MetaDataContent>(){
            {
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("Track0-0-1"). trackNumber(1).albumName("Album1").artistName("The  AAA").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("Track0-0-2"). trackNumber(2).albumName("Album1").artistName(" The AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Track0-0-3"). trackNumber(3).albumName("Album1").artistName("The AAA").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(13)).trackName("Track1-2-1").trackNumber(1).albumName("Album3").artistName("THE AAA").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(14)).trackName("Track1-2-2").trackNumber(2).albumName("Album3").artistName("the AAA").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(5)).trackName("File0-0-4").  trackNumber(0).albumName("").artistName("AAA The").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(11)).trackName("Track1-1-1").trackNumber(0).albumName("Album2").artistName("isThe AAA").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(12)).trackName("Track1-1-2").trackNumber(2).albumName("Album2").artistName("The").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("Track1-2-3").trackNumber(3).albumName("").artistName("Ｔｈｅ AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(16)).trackName("Track2-0-1").trackNumber(1).albumName("Album4").artistName("The　AAA").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(17)).trackName("Track2-0-2").trackNumber(2).albumName("Album4").artistName("The The The ").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(19)).trackName("Track2-1-1").trackNumber(1).albumName("Album5").artistName("The:AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(20)).trackName("Track2-1-2").trackNumber(2).albumName("Album5").artistName("Thear").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(22)).trackName("Track3-0-1").trackNumber(1).albumName("Album6").artistName("The ").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            }
        };

        for (int i=0;i<sortResponse.size();i++) {
            String artistName = sortResponse.get(i).getArtistName();
            assertThat(items.get(i).getTitle(), is(equalTo(artistName)));
        }
    }

    // アーティスト先頭The抜き対応試験2
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_ArtistFirstArticle2() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "AAA");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        @SuppressWarnings("unused") List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        List<MetaDataContent> sortResponse = new ArrayList<MetaDataContent>(){
            {
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("Track0-0-1") .trackNumber(1).albumName("Album1").artistName("The  AAA").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("Track0-0-2") .trackNumber(2).albumName("Album1").artistName(" The AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Track0-0-3") .trackNumber(3).albumName("Album1").artistName("The AAA").genreName("Genre3").albumArtistName("") .diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(13)).trackName("Track1-2-1").trackNumber(1).albumName("Album3").artistName("THE AAA").genreName("Genre3").albumArtistName("") .diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(14)).trackName("Track1-2-2").trackNumber(2).albumName("Album3").artistName("the AAA").genreName("Genre1").albumArtistName("") .diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(5)).trackName("File0-0-4")  .trackNumber(0).albumName("").artistName("AAA").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(11)).trackName("Track1-1-1").trackNumber(0).albumName("Album2").artistName("AAA The").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(12)).trackName("Track1-1-2").trackNumber(2).albumName("Album2").artistName("isThe AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("Track1-2-3").trackNumber(3).albumName("").artistName("Ｔｈｅ AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(16)).trackName("Track2-0-1").trackNumber(1).albumName("Album4").artistName("The　AAA").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(19)).trackName("Track2-1-1").trackNumber(1).albumName("Album5").artistName("The:AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            }
        };

        for (int i=0;i<sortResponse.size();i++) {
            String artistName = sortResponse.get(i).getArtistName();
            assertThat(items.get(i).getTitle(), is(equalTo(artistName)));
        }
    }


    // アーティスト先頭The抜き対応試験3
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_ArtistFirstArticle3() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "The AAA");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        @SuppressWarnings("unused") List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        // 結果確認
        List<MetaDataContent> sortResponse = new ArrayList<MetaDataContent>(){
            {
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("Track0-0-2") .trackNumber(2).albumName("Album1").artistName(" The AAA").genreName("Genre2").albumArtistName("") .diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Track0-0-3") .trackNumber(3).albumName("Album1").artistName("The AAA").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(13)).trackName("Track1-2-1").trackNumber(1).albumName("Album3").artistName("THE AAA").genreName("Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(14)).trackName("Track1-2-2").trackNumber(2).albumName("Album3").artistName("the AAA").genreName("Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(12)).trackName("Track1-1-2").trackNumber(2).albumName("Album2").artistName("isThe AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
                add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("Track1-2-3").trackNumber(3).albumName("").artistName("Ｔｈｅ AAA").genreName("Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            }
        };

        for (int i=0;i<sortResponse.size();i++) {
            String artistName = sortResponse.get(i).getArtistName();
            assertThat(items.get(i).getTitle(), is(equalTo(artistName)));
        }
    }

    // アーティスト先頭The抜き対応試験4
    @Test
    public void findCategoryKeywordSearchList_CategoryTest_ArtistFirstArticle4() {

        // テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "The  AAA");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // 試験規格確認用リスト
        @SuppressWarnings("unused") List<Long> ids = new ArrayList<>(Arrays.asList(1L, 0L, 0L, 0L));

        assertThat(items.get(0).getTitle(), is(equalTo("The  AAA")));
    }

    // Playlistにおけるカテゴリリスト検索との比較1
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_001() {

        // ①試験データ準備
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 60);
        // 　先頭トラック「LARGEsmall」指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 1, 1);
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(1).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "LARGEsmall");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        assertThat(items.size(), is(equalTo(tracks.size())));
        for (int i = 0; i <  items.size(); i++) {
            assertThat(items.get(i).getTitle(), is(equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), is(equalTo(tracks.get(i).getId().getIds())));
        }
    }

    // Playlistにおけるカテゴリリスト検索との比較2
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_002() {

        // ①試験データ準備
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 60);
        // 　最終トラック「アイウエオ」指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 16, 1);
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(1).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "アイウエオ");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        assertThat(items.size(), is(equalTo(tracks.size())));
        for (int i = 0; i <  items.size(); i++) {
            assertThat(items.get(i).getTitle(), is(equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), is(equalTo(tracks.get(i).getId().getIds())));
        }
    }

    // Playlistにおけるカテゴリリスト検索との比較3
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_003() {

        // ①試験データ準備
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 60);
        // 　「SPACE」に部分一致するトラックを指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(1).getId(), CategoryKind.SONG, 2, 4);
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(1).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "SPACE");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        assertThat(items.size(), is(equalTo(tracks.size())));
        for (int i = 0; i <  items.size(); i++) {
            assertThat(items.get(i).getTitle(), is(equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), is(equalTo(tracks.get(i).getId().getIds())));
        }
    }

    // Playlistにおけるカテゴリリスト検索との比較4
    @Test
    public void findCategoryKeywordSearchList_CompareCategoryListWithPlaylist_004() {

        // ①試験データ準備
        // 　Playlist検索
        List<CategoryListItem> genres = mContentManager.findCategoryListItems(mStorageVolumeId, ContentManager.CATEGORYLIST_ROOT_ID, CategoryKind.PLAYLIST, 1, 60);
        // 　// 　Playlist内のトラックがトラックID昇順に設定されていないplaylist、genres.get(24)を選択
        // 　「あいうえお」に部分一致するトラックを指定して、Playlistのトラック検索
        List<CategoryListItem> tracks = mContentManager.findCategoryListItems(mStorageVolumeId, genres.get(24).getId(), CategoryKind.SONG, 2, 1);
        // 　キーワードサーチ用のPlaylistID生成
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(genres.get(24).getId().getIds().get(0), CategoryKind.PLAYLIST);

        // ②テスト実行
        CategoryKeywordSearchToken categoryKeywordSearchToken = mContentManager.setUpCategoryKeywordSearch(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);
        List<CategoryListItem> items = mContentManager.findCategoryKeywordSearchList(categoryKeywordSearchToken, "あいうえお");
        mContentManager.tearDownCategoryKeywordSearch(categoryKeywordSearchToken);

        // ③結果確認
        // 　カテゴリリストとキーワードサーチを比較
        assertThat(items.size(), is(equalTo(tracks.size())));
        for (int i = 0; i <  items.size(); i++) {
            assertThat(items.get(i).getTitle(), is(equalTo(tracks.get(i).getTitle())));
            assertThat(items.get(i).getId().getIds(), is(equalTo(tracks.get(i).getId().getIds())));
        }
    }
}
