/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.custommediascanner.contentmanager;

import androidx.annotation.NonNull;
import androidx.test.runner.AndroidJUnit4;

import android.content.Context;
import androidx.test.InstrumentationRegistry;
import android.util.Pair;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;

@RunWith(AndroidJUnit4.class)
public class IntegrationSectionIndexerTest {
    private final String DEFAULT_VOLUME_ID = "VOLUME1";
    private Locale mLocale = new Locale("en", "US");
    private final Context mContext = InstrumentationRegistry.getTargetContext();
    private ContentManagerImpl  mContentManager;
    private final StorageVolumeInfo.Id mStorageVolumeId = new StorageVolumeInfo.Id(DEFAULT_VOLUME_ID);
    private final CategoryListItem.Id mCategoryListItemId;
    private final FolderFileListItem.Id mFolderFileListItemId;

    public IntegrationSectionIndexerTest() {
        mCategoryListItemId = new CategoryListItem.Id();
        mFolderFileListItemId = new FolderFileListItem.Id(1);
    }

    /////////////////////////
    // 前提条件のDB登録処理
    /////////////////////////
    // FolderFile
    private final List<FolderFileContent> mAllFolderFileEntities = new ArrayList<FolderFileContent>() {
        {
            add(new FolderFileContent(FolderFileKind.FILE, "1-File0-0-1.mp3", 1234567, 100, "/1-File0-0-1.mp3", "")); // 2
            add(new FolderFileContent(FolderFileKind.FILE, "2-File0-0-2.mp3", 1234567, 100, "/2-File0-0-2.mp3", "")); // 3
            add(new FolderFileContent(FolderFileKind.FILE, "Ä-File0-0-3.mp3", 1234567, 100, "/Ä-File0-0-3.mp3", "")); // 4
            add(new FolderFileContent(FolderFileKind.FILE, "ä-File0-0-4.mp3", 1234567, 100, "/ä-File0-0-4.mp3", "")); // 5
            add(new FolderFileContent(FolderFileKind.FILE, "G-File0-0-5.mp3", 1234567, 100, "/G-File0-0-5.mp3", "")); // 6
            add(new FolderFileContent(FolderFileKind.FILE, "g-File0-0-6.mp3", 1234567, 100, "/g-File0-0-6.mp3", "")); // 7
            add(new FolderFileContent(FolderFileKind.FILE, "Ğ-File0-0-7.mp3", 1234567, 100, "/Ğ-File0-0-7.mp3", "")); // 8
            add(new FolderFileContent(FolderFileKind.FILE, "ğ-File0-0-8.mp3", 1234567, 100, "/ğ-File0-0-8.mp3", "")); // 9
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1", 1234567, 0, "/Folder1", "")); // 10
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2", 1234567, 0, "/Folder2", "")); // 11
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder3", 1234567, 0, "/Folder3", "")); // 12
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-1", 1234567, 0, "/Folder1/Folder1-1", "")); // 13
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder1-2", 1234567, 0, "/Folder1/Folder1-2", "")); // 14
            add(new FolderFileContent(FolderFileKind.FILE, "Ć-File1-1-1.mp3", 1234567, 100, "/Folder1/Folder1-1/Ć-File1-1-1.mp3", "")); // 15
            add(new FolderFileContent(FolderFileKind.FILE, "ć-File1-1-2.mp3", 1234567, 100, "/Folder1/Folder1-1/ć-File1-1-2.mp3", "")); // 16
            add(new FolderFileContent(FolderFileKind.FILE, "Ę-File1-1-3.mp3", 1234567, 100, "/Folder1/Folder1-1/Ę-File1-1-3.mp3", "")); // 17
            add(new FolderFileContent(FolderFileKind.FILE, "ę-File1-1-4.mp3", 1234567, 100, "/Folder1/Folder1-1/ę-File1-1-4.mp3", "")); // 18
            add(new FolderFileContent(FolderFileKind.FILE, "Ğ-File1-2-1.mp3", 1234567, 100, "/Folder1/Folder1-2/Ğ-File1-2-1.mp3", "")); // 19
            add(new FolderFileContent(FolderFileKind.FILE, "ğ-File1-2-2.mp3", 1234567, 100, "/Folder1/Folder1-2/ğ-File1-2-2.mp3", "")); // 20
            add(new FolderFileContent(FolderFileKind.FILE, "Ł-File1-2-3.mp3", 1234567, 100, "/Folder1/Folder1-2/Ł-File1-2-3.mp3", "")); // 21
            add(new FolderFileContent(FolderFileKind.FILE, "ł-File1-2-4.mp3", 1234567, 100, "/Folder1/Folder1-2/ł-File1-2-4.mp3", "")); // 22
            add(new FolderFileContent(FolderFileKind.FILE, "U-File2-0-1.mp3", 1234567, 100, "/Folder2/U-File2-0-1.mp3", "")); // 23
            add(new FolderFileContent(FolderFileKind.FILE, "u-File2-0-2.mp3", 1234567, 100, "/Folder2/u-File2-0-2.mp3", "")); // 24
            add(new FolderFileContent(FolderFileKind.FILE, "Ü-File2-0-3.mp3", 1234567, 100, "/Folder2/Ü-File2-0-3.mp3", "")); // 25
            add(new FolderFileContent(FolderFileKind.FILE, "ü-File2-0-4.mp3", 1234567, 100, "/Folder2/ü-File2-0-4.mp3", "")); // 26
            add(new FolderFileContent(FolderFileKind.FOLDER, "Folder2-1", 1234567, 0, "/Folder2/Folder2-1", "")); // 27
            add(new FolderFileContent(FolderFileKind.FILE, "Ź-File2-1-1.mp3", 1234567, 100, "/Folder2/Folder2-1/Ź-File2-1-1.mp3", "")); // 28
            add(new FolderFileContent(FolderFileKind.FILE, "ź-File2-1-2.mp3", 1234567, 100, "/Folder2/Folder2-1/ź-File2-1-2.mp3", "")); // 29
            add(new FolderFileContent(FolderFileKind.FILE, "Ż-File2-1-3.mp3", 1234567, 100, "/Folder2/Folder2-1/Ż-File2-1-3.mp3", "")); // 30
            add(new FolderFileContent(FolderFileKind.FILE, "ż-File2-1-4.mp3", 1234567, 100, "/Folder2/Folder2-1/ż-File2-1-4.mp3", "")); // 31
            add(new FolderFileContent(FolderFileKind.FILE, "А-File3-0-1.mp3", 1234567, 100, "/Folder3/А-File3-0-1.mp3", "")); // 32
            add(new FolderFileContent(FolderFileKind.FILE, "а-File3-0-2.mp3", 1234567, 100, "/Folder3/а-File3-0-2.mp3", "")); // 33
            add(new FolderFileContent(FolderFileKind.FILE, "Д-File3-0-3.mp3", 1234567, 100, "/Folder3/Д-File3-0-3.mp3", "")); // 34
            add(new FolderFileContent(FolderFileKind.FILE, "д-File3-0-4.mp3", 1234567, 100, "/Folder3/д-File3-0-4.mp3", "")); // 35
            add(new FolderFileContent(FolderFileKind.FILE, "Я-File3-0-5.mp3", 1234567, 100, "/Folder3/Я-File3-0-5.mp3", "")); // 36
            add(new FolderFileContent(FolderFileKind.FILE, "я-File3-0-6.mp3", 1234567, 100, "/Folder3/я-File3-0-6.mp3", "")); // 37
            add(new FolderFileContent(FolderFileKind.FILE, "ゃ-File3-0-7.mp3", 1234567, 100, "/Folder3/ゃ-File3-0-7.mp3", "")); // 38
            add(new FolderFileContent(FolderFileKind.FILE, "ュ-File3-0-8.mp3", 1234567, 100, "/Folder3/ュ-File3-0-8.mp3", "")); // 39
        }
    };

    // ROOT
    private final List<FolderFileContent> mRootFolderEntities = new ArrayList<FolderFileContent>(){
        {
            add(mAllFolderFileEntities.get(0)); // 2
            add(mAllFolderFileEntities.get(1)); // 3
            add(mAllFolderFileEntities.get(2)); // 4
            add(mAllFolderFileEntities.get(3)); // 5
            add(mAllFolderFileEntities.get(4)); // 6
            add(mAllFolderFileEntities.get(5)); // 7
            add(mAllFolderFileEntities.get(6)); // 8
            add(mAllFolderFileEntities.get(7)); // 9
            add(mAllFolderFileEntities.get(8)); // 10
            add(mAllFolderFileEntities.get(9)); // 11
            add(mAllFolderFileEntities.get(10)); // 12
        }
    };

    // Folder1
    private final List<FolderFileContent> mFolder1Entities = new ArrayList<FolderFileContent>(){
        {
            add(mAllFolderFileEntities.get(11)); // 13
            add(mAllFolderFileEntities.get(12)); // 14
        }
    };

    // Folder1-1
    private final List<FolderFileContent> mFolder11Entities = new ArrayList<FolderFileContent>(){
        {
            add(mAllFolderFileEntities.get(13)); // 15
            add(mAllFolderFileEntities.get(14)); // 16
            add(mAllFolderFileEntities.get(15)); // 17
            add(mAllFolderFileEntities.get(16)); // 18
        }
    };

    // Folder1-2
    private final List<FolderFileContent> mFolder12Entities = new ArrayList<FolderFileContent>(){
        {
            add(mAllFolderFileEntities.get(17)); // 19
            add(mAllFolderFileEntities.get(18)); // 20
            add(mAllFolderFileEntities.get(19)); // 21
            add(mAllFolderFileEntities.get(20)); // 22
        }
    };

    // Folder2
    private final List<FolderFileContent> mFolder2Entities = new ArrayList<FolderFileContent>(){
        {
            add(mAllFolderFileEntities.get(21)); // 23
            add(mAllFolderFileEntities.get(22)); // 24
            add(mAllFolderFileEntities.get(23)); // 25
            add(mAllFolderFileEntities.get(24)); // 26
            add(mAllFolderFileEntities.get(25)); // 27
        }
    };

    // Folder2-1
    private final List<FolderFileContent> mFolder21Entities = new ArrayList<FolderFileContent>(){
        {
            add(mAllFolderFileEntities.get(26)); // 28
            add(mAllFolderFileEntities.get(27)); // 29
            add(mAllFolderFileEntities.get(28)); // 30
            add(mAllFolderFileEntities.get(29)); // 31
        }
    };

    // Folder3
    private final List<FolderFileContent> mFolder3Entities = new ArrayList<FolderFileContent>(){
        {
            add(mAllFolderFileEntities.get(30)); // 32
            add(mAllFolderFileEntities.get(31)); // 33
            add(mAllFolderFileEntities.get(32)); // 34
            add(mAllFolderFileEntities.get(33)); // 35
            add(mAllFolderFileEntities.get(34)); // 36
            add(mAllFolderFileEntities.get(35)); // 37
            add(mAllFolderFileEntities.get(36)); // 38
            add(mAllFolderFileEntities.get(37)); // 39
        }
    };

    // MetaData
    @SuppressWarnings("SpellCheckingInspection")
    private final List<MetaDataContent> mMetaDataContents = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("0track1")   .trackNumber(1).albumName("Ç-Album1").artistName("Artist1").genreName("1-Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("999track2") .trackNumber(2).albumName("Ç-Album1").artistName("Artist1").genreName("B-Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("Ğ-track3")  .trackNumber(3).albumName("Ç-Album1").artistName("Artist1").genreName("İ-Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(5)).trackName("ğ-track4")  .trackNumber(4).albumName("Ç-Album1").artistName("Artist1").genreName("Ĳ-Genre4").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(6)).trackName("Ł-track1")  .trackNumber(1).albumName("ç-Album2").artistName("Artist1").genreName("Ж-Genre5").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(7)).trackName("ł-track2")  .trackNumber(2).albumName("ç-Album2").artistName("Artist1").genreName("Ч-Genre6").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(8)).trackName("S-track3")  .trackNumber(3).albumName("ç-Album2").artistName("Artist1").genreName("Ю-Genre7").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(9)).trackName("s-track4")  .trackNumber(4).albumName("ç-Album2").artistName("Artist1").genreName("日-Genre8").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(15)).trackName("Ś-track1") .trackNumber(1).albumName("Ü-Album3").artistName("Ärtist2").genreName("1-Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(16)).trackName("ś-track2") .trackNumber(2).albumName("Ü-Album3").artistName("Ärtist2").genreName("B-Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(17)).trackName("Ş-track3") .trackNumber(3).albumName("").artistName("").genreName("").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(18)).trackName("ş-track4") .trackNumber(4).albumName("Ü-Album3").artistName("Ärtist2").genreName("Ĳ-Genre4").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(19)).trackName("ß-track1") .trackNumber(1).albumName("ü-Album4").artistName("Ärtist2").genreName("Ж-Genre5").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(20)).trackName("ẞ-track2") .trackNumber(2).albumName("ü-Album4").artistName("Ärtist2").genreName("Ч-Genre6").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(21)).trackName("Ż-track3") .trackNumber(3).albumName("ü-Album4").artistName("Ärtist2").genreName("Ю-Genre7").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(22)).trackName("ż-track4") .trackNumber(4).albumName("ü-Album4").artistName("Ärtist2").genreName("日-Genre8").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(23)).trackName("А-track1") .trackNumber(1).albumName("Ź-Album5").artistName("Ñ-Artist3").genreName("1-Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(24)).trackName("а-track2") .trackNumber(2).albumName("Ź-Album5").artistName("Ñ-Artist3").genreName("B-Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(25)).trackName("Е-track3") .trackNumber(3).albumName("Ź-Album5").artistName("Ñ-Artist3").genreName("İ-Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(26)).trackName("е-track4") .trackNumber(4).albumName("Ź-Album5").artistName("Ñ-Artist3").genreName("Ĳ-Genre4").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(28)).trackName("И-track1") .trackNumber(1).albumName("ź-Album6").artistName("Ñ-Artist3").genreName("Ж-Genre5").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(29)).trackName("и-track2") .trackNumber(2).albumName("ź-Album6").artistName("Ñ-Artist3").genreName("Ч-Genre6").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(30)).trackName("Й-track3") .trackNumber(3).albumName("ź-Album6").artistName("Ñ-Artist3").genreName("Ю-Genre7").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(31)).trackName("й-track4") .trackNumber(4).albumName("ź-Album6").artistName("Ñ-Artist3").genreName("日-Genre8").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(32)).trackName("Ш-track1") .trackNumber(1).albumName("Ё-Album7").artistName("Ś-Artist4").genreName("1-Genre1").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(33)).trackName("ш-track2") .trackNumber(2).albumName("Ё-Album7").artistName("Ś-Artist4").genreName("B-Genre2").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(34)).trackName("Щ-track3") .trackNumber(3).albumName("Ё-Album7").artistName("Ś-Artist4").genreName("İ-Genre3").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(35)).trackName("щ-track4") .trackNumber(4).albumName("Ё-Album7").artistName("Ś-Artist4").genreName("Ĳ-Genre4").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(36)).trackName("Я-track1") .trackNumber(1).albumName("ё-Album8").artistName("Ś-Artist4").genreName("Ж-Genre5").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(37)).trackName("я-track2") .trackNumber(2).albumName("ё-Album8").artistName("Ś-Artist4").genreName("Ч-Genre6").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(38)).trackName("あ-track3").trackNumber(3).albumName("ё-Album8").artistName("Ś-Artist4").genreName("Ю-Genre7").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(39)).trackName("カ-track4").trackNumber(4).albumName("ё-Album8").artistName("Ś-Artist4").genreName("日-Genre8").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
        }
    };

    // 空のMetaData
    private final List<MetaDataContent> mMetaDataContentsNoData = new ArrayList<MetaDataContent>(){
        {
        }
    };

    // アルファベティカルジャンプ対象外の文字で構成されたMetaData
    private final List<MetaDataContent> mMetaDataContentsNoIndexes = new ArrayList<MetaDataContent>(){
        {
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(2)).trackName("トラック").trackNumber(1).albumName("アルバム").artistName("アーティスト").genreName("ジャンル").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(3)).trackName("とらっく").trackNumber(2).albumName("あるばむ").artistName("あーてぃすと").genreName("じゃんる").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
            add(new MetaDataContent.Builder().folderFileListItemId(new FolderFileListItem.Id(4)).trackName("ｱｱｱ").trackNumber(3).albumName("ｲｲｲ").artistName("ｳｳｳ").genreName("ｴｴｴ").albumArtistName("").diffScanStatus(DiffScanStatus.NEW).build());
        }
    };
    
    // Playlist
    private final List<Pair<String, List<Long>>> mPlaylistContent = new ArrayList<Pair<String, List<Long>>>() {
        {
            add(new Pair<>("playlist_m3u8_absolute_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_charset_utf8_no_bom", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_file_not_exist", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_include_directory", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_include_duplicate_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L, 16L)));
            add(new Pair<>("playlist_m3u8_include_invalid_header", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_include_playlist_file", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            //noinspection SpellCheckingInspection
            add(new Pair<>("playlist_m3u8_include_symboliclink", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_include_uri", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_include_url", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
            add(new Pair<>("playlist_m3u8_order_change", Arrays.asList(
                    14L, 15L, 16L, 1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L)));
            add(new Pair<>("playlist_m3u8_relative_path", Arrays.asList(
                    1L, 2L, 3L, 4L, 5L, 6L, 7L, 8L, 9L, 10L, 11L, 12L, 13L, 14L, 15L, 16L)));
        }
    };

    // StorageVolumeDatabase Factory
    private @NonNull
    final
    StorageVolumeDatabase.Factory mStorageVolumeDatabaseFactory = new StorageVolumeDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public StorageVolumeDatabase createDatabase(String name) {
            return new StorageVolumeDatabase(mContext, mLocale,null);
        }
    };

    // MediaContentDatabase Factory
    private @NonNull
    final
    MediaContentDatabase.Factory mMediaContentDatabaseFactory = new MediaContentDatabase.Factory() {

        /**
         * create StorageVolumeDatabase.
         *
         * @return StorageVolumeDatabase
         */
        @Override
        public MediaContentDatabase createDatabase(String name) {
            return new MediaContentDatabase(mContext, mLocale, null);
        }
        @Override
        public void closeDataBase(MediaContentDatabase db) {
            db.close();
        }
    };

    ///////////////////////
    // 事前処理と事後処理
    ///////////////////////

    @Before
    public void setUp() {
        // ContentManager生成
        mContentManager = new ContentManagerImpl();
        mContentManager.setDatabaseFactory(mStorageVolumeDatabaseFactory);
        mContentManager.setMediaContentDatabaseFactory(mMediaContentDatabaseFactory);

        // Volume1追加
        String DEFAULT_VOLUME_NAME = "volume1";
        String DEFAULT_VOLUME_PATH = "/Storage/Volume1";
        executeScan(DEFAULT_VOLUME_ID, DEFAULT_VOLUME_NAME, DEFAULT_VOLUME_PATH, mMetaDataContents, mLocale);
    }

    @After
    public void tearDown() {
        mContentManager.stop();
    }

    // スキャン実行
    private void executeScan(
            final String volumeId, final String volumeName, final String mountPath, final List<MetaDataContent> metaDataContents, final Locale locale) {

        // ロケールを設定して開始
        mContentManager.start(mContext, locale);

        // Volume追加
        mContentManager.addVolume(volumeId, volumeName, MediaKind.USB, mountPath, "", "");

        // FolderFileScan開始
        mContentManager.updateScanStatus(volumeId, ScanStatus.FOLDEFFILE);
        // FolderFile生成
        mContentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(mRootFolderEntities, mountPath), false);
        mContentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(mFolder1Entities, mountPath + "/Folder1"), false);
        mContentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(mFolder11Entities, mountPath + "/Folder1/Folder1-1"), false);
        mContentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(mFolder12Entities, mountPath + "/Folder1/Folder1-2"), false);
        mContentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(mFolder2Entities, mountPath + "/Folder2"), false);
        mContentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(mFolder21Entities, mountPath + "/Folder2/Folder2-1"), false);
        mContentManager.addFolderFileContents(volumeId, updateParenPathOfFolderFileContents(mFolder3Entities, mountPath + "/Folder3"), false);

        // MetaDataScan開始
        mContentManager.updateScanStatus(volumeId, ScanStatus.METADATA);
        // MetaData生成
        mContentManager.addMetaDataContents(volumeId, metaDataContents);
        // Playlist生成
        int fileId = 0;
        for (Pair<String, List<Long>> pair :  mPlaylistContent) {
            mContentManager.addPlaylistContent(volumeId, pair.first, pair.second, fileId++, DiffScanStatus.NEW);
        }

        // CoverArtScan開始
        mContentManager.updateScanStatus(volumeId, ScanStatus.COVERART);

        // Scan完了
        mContentManager.updateScanStatus(volumeId, ScanStatus.COMPLETE);
    }

    List<FolderFileContent>  updateParenPathOfFolderFileContents(List<FolderFileContent> folderFileContents, String parentPath) {
        List<FolderFileContent> ret = new ArrayList<>();
        for (FolderFileContent c : folderFileContents) {
            ret.add(new FolderFileContent(c.getFolderFileKind(), c.getFolderFileName(), c.getModDate(), c.getFileSize(), c.getPathWithoutMountPath(), parentPath));
        }
        return ret;
    }

    ////////////////////////////////////////////////////////////////
    // テスト：フォルダファイルのセクションインデックス検索-正常系
    ////////////////////////////////////////////////////////////////
    // ルート指定
    @Test
    public void findFolderFileListSectionIndexesTest_001(){


        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(1);

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "A", "G"),
                Arrays.asList(4, 6, 8));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // 第1階層指定-Folder1
    @Test
    public void findFolderFileListSectionIndexesTest_002(){

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(10);

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("F"),
                Collections.singletonList(1));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // 第1階層指定-Folder2
    @Test
    public void findFolderFileListSectionIndexesTest_003(){

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(11);

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("U"),
                Collections.singletonList(2));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // 第1階層指定-Folder3
    @Test
    public void findFolderFileListSectionIndexesTest_004(){

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(12);

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("А", "Д", "Я"),
                Arrays.asList(1, 3, 5));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // 第2階層指定-Folder1-1
    @Test
    public void findFolderFileListSectionIndexesTest_005(){

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(13);

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("C", "E"),
                Arrays.asList(1, 3));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // 第2階層指定-Folder1-2
    @Test
    public void findFolderFileListSectionIndexesTest_006(){

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(14);

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("G", "L"),
                Arrays.asList(1, 3));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // 第2階層指定-Folder2-1
    @Test
    public void findFolderFileListSectionIndexesTest_007(){

        // 試験データ準備
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(27);

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, folderFileListItemId, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("Z"),
                Collections.singletonList(1));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    ////////////////////////////////////////////////////////////////
    // テスト：フォルダファイルのセクションインデックス検索-異常系
    ////////////////////////////////////////////////////////////////
    // デバイスがnull
    @Test(expected=NullPointerException.class)
    public void findFolderFileListSectionIndexesTest_Error_001() {

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, mFolderFileListItemId, 1, 20000);

        // テスト実行
        @SuppressWarnings("ConstantConditions") List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(null, mFolderFileListItemId);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // デバイス未指定
    @Test
    public void findFolderFileListSectionIndexesTest_Error_002() {

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, mFolderFileListItemId, 1, 20000);

        // テスト実行
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("");
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(unknownStorageVolumeId, mFolderFileListItemId);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // 不正なデバイスを指定
    @Test
    public void findFolderFileListSectionIndexesTest_Error_003() {

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, mFolderFileListItemId, 1, 20000);

        // テスト実行
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("VOLUME3");
        List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(unknownStorageVolumeId, mFolderFileListItemId);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // フォルダファイルIDがnull
    @Test(expected=NullPointerException.class)
    public void findFolderFileListSectionIndexesTest_Error_004() {

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, mFolderFileListItemId, 1, 20000);

        // テスト実行
        @SuppressWarnings("ConstantConditions") List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, null);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // ファイルID指定
    @Test(expected=IllegalArgumentException.class)
    public void findFolderFileListSectionIndexesTest_Error_005() {

        // フォルダファイルリスト取得
        mContentManager.findFolderFileListItems(mStorageVolumeId, mFolderFileListItemId, 1, 20000);

        // テスト実行
        FolderFileListItem.Id folderFileListItemId = new FolderFileListItem.Id(2);
        @SuppressWarnings("ConstantConditions") List<SectionIndex> sectionIndexes = mContentManager.findFolderFileListSectionIndexes(mStorageVolumeId, folderFileListItemId);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    ////////////////////////////////////////////////////////
    // テスト：カテゴリのセクションインデックス検索-正常系
    ////////////////////////////////////////////////////////
    // アーティスト
    @Test
    public void findCategoryListSectionIndexesTest_001(){

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.ARTIST);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("A", "N", "S"),
                Arrays.asList(1, 3, 4));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // トラック
    @Test
    public void findCategoryListSectionIndexesTest_002(){

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "G", "L", "S", "Z", "А", "Е", "И", "Й", "Ш", "Щ", "Я"),
                Arrays.asList(1, 3, 5, 7, 15, 17, 19, 21, 23, 25, 27, 29));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // ジャンル配下のトラック
    @Test
    public void findCategoryListSectionIndexesTest_003(){

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.GENRE);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("G","Е","Щ"),
                Arrays.asList(1, 2, 3));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // アルバム
    @Test
    public void findCategoryListSectionIndexesTest_004(){

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.ALBUM);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("C", "U", "Z", "Ё"),
                Arrays.asList(1, 3, 5, 7));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // アーティスト配下のアルバム
    @Test
    public void findCategoryListSectionIndexesTest_005(){

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.ARTIST);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.ALBUM);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Collections.singletonList("U"),
                Collections.singletonList(1));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // ジャンル
    @Test
    public void findCategoryListSectionIndexesTest_006(){

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.GENRE);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123","B","I","Ж","Ч","Ю"),
                Arrays.asList(1, 2, 3, 5, 6, 7));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    // カテゴリリスト取得件数が0件の場合
    @Test
    public void findCategoryListSectionIndexesTest_007(){

        // Volume2追加
        final String volumeName = "volume2";
        final String volumePath = "/Storage/Volume1";
        final String volumeID = "VOLUME2";
        final StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id(volumeID);
        executeScan(volumeID, volumeName, volumePath, mMetaDataContentsNoData, mLocale);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(storageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(storageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // カテゴリリスト取得件数が1件以上で、アルファベティカルジャンプ対象文字がない場合
    @Test
    public void findCategoryListSectionIndexesTest_008(){

        // Volume2追加
        final String volumeName = "volume2";
        final String volumePath = "/Storage/Volume1";
        final String volumeID = "VOLUME2";
        final StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id(volumeID);
        executeScan(volumeID, volumeName, volumePath, mMetaDataContentsNoIndexes, mLocale);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(storageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(storageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // ロケール（ロシア語）の場合
    @Test
    public void findCategoryListSectionIndexesTest_009(){

        mLocale = new Locale("ru", "RU");
        mContentManager.setDatabaseFactory(mStorageVolumeDatabaseFactory);
        mContentManager.setMediaContentDatabaseFactory(mMediaContentDatabaseFactory);

        // Volume2追加
        final String volumeName = "volume2";
        final String volumePath = "/Storage/Volume1";
        final String volumeID = "VOLUME2";
        final StorageVolumeInfo.Id storageVolumeId = new StorageVolumeInfo.Id(volumeID);
        //final Locale locale = new Locale("ru", "RU");
        executeScan(volumeID, volumeName, volumePath, mMetaDataContents, mLocale);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(storageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(storageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 試験規格確認用リスト
        Pair<List<String>, List<Integer>> actualSectionIndex = createSectionIndexPair(sectionIndexes);
        Pair<List<String>, List<Integer>> matcherSectionIndex = new Pair<>(
                Arrays.asList("123", "А", "Е", "И", "Й", "Ш", "Щ", "Я", "G", "L", "S", "Z"),
                Arrays.asList(1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 21, 29));

        // 結果確認
        assertThat(actualSectionIndex.first, is(equalTo(matcherSectionIndex.first)));
        assertThat(actualSectionIndex.second, is(equalTo(matcherSectionIndex.second)));
    }

    //////////////////////////////////////////////////////////////
    // テスト：カテゴリリストのセクションインデックス検索-異常系
    //////////////////////////////////////////////////////////////
    // デバイスがnull
    @Test(expected=NullPointerException.class)
    public void findCategoryListSectionIndexesTest_Error_001() {

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        @SuppressWarnings("ConstantConditions") List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(null, mCategoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // デバイス未指定
    @Test
    public void findCategoryListSectionIndexesTest_Error_002() {

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("");
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(unknownStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // 不正なデバイスを指定
    @Test
    public void findCategoryListSectionIndexesTest_Error_003() {

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        StorageVolumeInfo.Id unknownStorageVolumeId = new StorageVolumeInfo.Id("VOLUME3");
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(unknownStorageVolumeId, mCategoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // カテゴリ-カテゴリIDがnull
    @Test(expected=NullPointerException.class)
    public void findCategoryListSectionIndexesTest_Error_004() {

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        @SuppressWarnings("ConstantConditions") List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, null, CategoryKind.UNKNOWN);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // プレイリスト
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListSectionIndexesTest_Error_005(){

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.PLAYLIST);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // アルバム配下のトラック
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListSectionIndexesTest_Error_006(){

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(4, CategoryKind.ALBUM);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // アーティスト配下のアルバム配下のトラック
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListSectionIndexesTest_Error_007(){

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(2, CategoryKind.ARTIST, 4, CategoryKind.ALBUM);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // アーティスト配下のトラック
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListSectionIndexesTest_Error_008(){

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(4, CategoryKind.ARTIST);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // プレイリスト配下のトラック
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListSectionIndexesTest_Error_009(){

        // 試験データ準備
        CategoryListItem.Id categoryListItemId = new CategoryListItem.Id(3, CategoryKind.PLAYLIST);

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, categoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, categoryListItemId, CategoryKind.SONG);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // カテゴリ-作曲者
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListSectionIndexesTest_Error_010() {

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.COMPOSER);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    // カテゴリ-不明
    @Test(expected=IllegalArgumentException.class)
    public void findCategoryListSectionIndexesTest_Error_011() {

        // カテゴリ全件リスト取得
        mContentManager.findCategoryListItems(mStorageVolumeId, mCategoryListItemId, CategoryKind.SONG, 1, 20000);

        // テスト実行
        List<SectionIndex> sectionIndexes = mContentManager.findCategoryListSectionIndexes(mStorageVolumeId, mCategoryListItemId, CategoryKind.UNKNOWN);

        // 結果確認
        assertThat(sectionIndexes, is(equalTo(Collections.<SectionIndex>emptyList())));
    }

    /////////////////////////
    // テスト用共通メソッド
    /////////////////////////
    private Pair<List<String>, List<Integer>> createSectionIndexPair(List<SectionIndex> sectionIndexes) {
        List<String> sections = new ArrayList<>();
        List<Integer> indexes = new ArrayList<>();
        for (SectionIndex sectionIndex : sectionIndexes) {
            sections.add(sectionIndex.getSection());
            indexes.add(sectionIndex.getIndex());
        }

        return new Pair<>(sections, indexes);
    }
}
